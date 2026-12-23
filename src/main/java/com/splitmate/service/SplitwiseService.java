package com.splitmate.service;
import org.springframework.transaction.annotation.Transactional;

import com.splitmate.dto.Api.*;
import java.util.*;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;
@Service
@Transactional(readOnly = true)
public class SplitwiseService {
    private final GroupService groups;
    private final BalanceService balances;

    public SplitwiseService(GroupService groups,
            BalanceService balances) {
        this.groups = groups;
        this.balances = balances;
    }

    public Statement statement(UUID actor, UUID id) {
        return balances.statement(groups.read(actor, id));
    }

    public List<Transfer> suggestions(UUID actor, UUID id) {
        return DebtSimplifier.simplify(statement(actor, id).net());
    }

    public List<Personal> personal(UUID actor) {
        return groups.mine(actor).stream().map(group -> {
            Statement statement = balances.statement(group);
            var direct = statement.direct().stream().filter(t ->
                    actor.equals(t.sender()) || actor.equals(t.receiver())).toList();
            return new Personal(group.getId(), statement.net().getOrDefault(actor, BigDecimal.ZERO), direct);
        }).toList();
    }
}
