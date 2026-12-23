package com.splitmate.service;

import com.splitmate.entity.*;
import com.splitmate.repository.*;
import com.splitmate.dto.Api.*;
import com.splitmate.mapper.Views;
import static com.splitmate.exception.Failure.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.splitmate.strategy.SplitStrategyFactory;
import com.splitmate.validation.Money;

@Service
@Transactional(readOnly = true)
public class ExpenseService {
    private final ExpenseRepository expenses;
    private final GroupService groups;
    private final SplitStrategyFactory strategies;
    private final BalanceService balances;

    public ExpenseService(ExpenseRepository expenses,
            GroupService groups,
            SplitStrategyFactory strategies,
            BalanceService balances) {
        this.expenses = expenses;
        this.groups = groups;
        this.strategies = strategies;
        this.balances = balances;
    }

    @Transactional
    public ExpenseView create(UUID actor, UUID groupId, ExpenseInput input) {
        Group group = groups.lock(actor, groupId);
        Expense expense = new Expense(input.description(), Money.positive(input.amount()),
                groups.participant(groupId, actor), group, input.splitType(), input.expenseDate());
        expense.getSplits().addAll(calculate(expense, input));
        expenses.save(expense);
        balances.post(expense, false);
        return Views.expense(expense);
    }

    private List<ExpenseSplit> calculate(Expense expense, ExpenseInput input) {
        var shares = strategies.get(input.splitType()).calculate(input.amount(), input.participants());
        return shares.entrySet().stream().map(part -> new ExpenseSplit(expense,
                groups.participant(expense.getGroup().getId(), part.getKey()), part.getValue())).toList();
    }

    public List<ExpenseView> list(UUID actor, UUID group) {
        groups.read(actor, group);
        return expenses.findByGroupIdOrderByExpenseDateDescIdAsc(group).stream().map(Views::expense).toList();
    }

    public ExpenseView get(UUID actor, UUID id) {
        Expense expense = expenses.findById(id).orElseThrow(() -> missing());
        groups.read(actor, expense.getGroup().getId());
        return Views.expense(expense);
    }

    private Expense editable(UUID actor, UUID id, long version) {
        UUID group = expenses.groupId(id).orElseThrow(() -> missing());
        groups.lock(actor, group);
        Expense expense = expenses.findById(id).orElseThrow(() -> missing());
        if (!expense.getPaidBy().getId().equals(actor)) throw forbidden();
        if (expense.getVersion() != version) throw conflict("Stale expense version");
        return expense;
    }

    @Transactional
    public ExpenseView update(UUID actor, UUID id, long version, ExpenseInput input) {
        Expense expense = editable(actor, id, version);
        var replacement = calculate(expense, input);
        balances.post(expense, true);
        expense.getSplits().clear();
        // Delete old unique (expense,user) rows before inserting replacements.
        expenses.flush();
        expense.revise(input.description(), Money.positive(input.amount()), input.splitType(), input.expenseDate());
        expense.getSplits().addAll(replacement);
        balances.post(expense, false);
        expenses.flush();
        return Views.expense(expense);
    }

    @Transactional
    public void delete(UUID actor, UUID id, long version) {
        Expense expense = editable(actor, id, version);
        balances.post(expense, true);
        expenses.delete(expense);
    }
}
