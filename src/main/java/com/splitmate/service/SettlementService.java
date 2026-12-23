package com.splitmate.service;

import com.splitmate.entity.*;
import com.splitmate.repository.*;
import com.splitmate.dto.Api.*;
import com.splitmate.mapper.Views;
import static com.splitmate.exception.Failure.*;
import java.util.*;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.splitmate.validation.Money;
import org.springframework.data.domain.PageRequest;

@Service
public class SettlementService {
    private final GroupService groups;
    private final BalanceService balances;
    private final SettlementRepository settlements;

    public SettlementService(GroupService groups,
            BalanceService balances,
            SettlementRepository settlements) {
        this.groups = groups;
        this.balances = balances;
        this.settlements = settlements;
    }

    @Transactional
    public Receipt pay(UUID actor, UUID id, Payment input) {
        BigDecimal amount = Money.positive(input.amount());
        Group group = groups.lock(actor, id);
        if (actor.equals(input.receiver())) throw new IllegalArgumentException("Cannot pay yourself");
        User sender = groups.participant(id, actor);
        User receiver = groups.participant(id, input.receiver());
        Statement state = balances.statement(group);
        BigDecimal direct = state.direct().stream()
                .filter(t -> t.sender().equals(actor) && t.receiver().equals(input.receiver()))
                .map(Transfer::amount).findFirst().orElse(BigDecimal.ZERO);
        BigDecimal simplified = state.net().get(actor).negate().min(state.net().get(input.receiver()));
        if (amount.compareTo(direct.max(simplified)) > 0) {
            throw conflict("Payment exceeds outstanding debt");
        }
        balances.credit(group, sender, receiver, amount);
        return Views.receipt(settlements.save(new Settlement(sender, receiver, group, amount, input.note())));
    }

    @Transactional(readOnly = true)
    public History history(UUID actor, UUID id, int page, int size) {
        groups.read(actor, id);
        if (page < 0 || size < 1 || size > 100 || (long) page * size > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Invalid page or size");
        }
        var result = settlements.findByGroupIdOrderByCreatedAtDescIdAsc(id, PageRequest.of(page, size));
        return new History(result.map(Views::receipt).getContent(), page, size, result.getTotalElements());
    }
}
