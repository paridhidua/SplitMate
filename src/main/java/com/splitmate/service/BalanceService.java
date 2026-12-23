package com.splitmate.service;

import com.splitmate.entity.*;
import com.splitmate.repository.*;
import com.splitmate.dto.Api.*;
import java.util.*;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;
@Service
public class BalanceService {
    private final BalanceRepository balances;

    public BalanceService(BalanceRepository balances) {
        this.balances = balances;
    }

    Statement statement(Group group) {
        Map<UUID, BigDecimal> net = new HashMap<>();
        for (GroupMember member : group.getMembers()) {
            net.put(member.getUser().getId(), BigDecimal.ZERO);
        }
        List<Transfer> direct = new ArrayList<>();
        for (Balance row : balances.findByGroupId(group.getId())) {
            UUID first = row.getUser().getId();
            UUID second = row.getOtherUser().getId();
            BigDecimal amount = row.getAmount();
            net.merge(first, amount, BigDecimal::add);
            net.merge(second, amount.negate(), BigDecimal::add);
            if (amount.signum() > 0) direct.add(new Transfer(second, first, amount));
            if (amount.signum() < 0) direct.add(new Transfer(first, second, amount.negate()));
        }
        return new Statement(group.getId(), net, direct);
    }

    void post(Expense expense, boolean reverse) {
        for (ExpenseSplit split : expense.getSplits()) {
            BigDecimal amount = split.getAmountOwed();
            credit(expense.getGroup(), expense.getPaidBy(), split.getUser(), reverse ? amount.negate() : amount);
        }
    }

    void credit(Group group, User credited, User debited, BigDecimal amount) {
        int order = credited.getId().toString().compareTo(debited.getId().toString());
        if (order == 0) return;
        User first = order < 0 ? credited : debited;
        User second = order < 0 ? debited : credited;
        Balance row = balances.findByGroupAndUserAndOtherUser(group, first, second)
                .orElseGet(() -> balances.save(new Balance(group, first, second)));
        row.adjust(order < 0 ? amount : amount.negate());
    }
}
