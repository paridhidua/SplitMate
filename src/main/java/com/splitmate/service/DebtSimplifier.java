package com.splitmate.service;
import java.math.BigDecimal;

import com.splitmate.dto.Api.Transfer;
import java.util.*;

public final class DebtSimplifier {
    private DebtSimplifier() {}

    private record Position(UUID id, BigDecimal amount) {}

    public static List<Transfer> simplify(Map<UUID, BigDecimal> net) {
        var order = Comparator.comparing(Position::amount).reversed()
                .thenComparing(p -> p.id().toString());
        var creditors = new PriorityQueue<>(order);
        var debtors = new PriorityQueue<>(order);
        net.forEach((id, amount) -> {
            if (amount.signum() > 0) creditors.add(new Position(id, amount));
            if (amount.signum() < 0) debtors.add(new Position(id, amount.negate()));
        });
        var result = new ArrayList<Transfer>();
        while (!creditors.isEmpty() && !debtors.isEmpty()) {
            Position debtor = debtors.remove();
            Position creditor = creditors.remove();
            BigDecimal paid = debtor.amount.min(creditor.amount);
            result.add(new Transfer(debtor.id, creditor.id, paid));
            remainder(creditors, creditor, paid);
            remainder(debtors, debtor, paid);
        }
        if (!creditors.isEmpty() || !debtors.isEmpty()) {
            throw new IllegalArgumentException("Net balances must sum to zero");
        }
        return result;
    }

    private static void remainder(Queue<Position> queue, Position position, BigDecimal paid) {
        BigDecimal left = position.amount.subtract(paid);
        if (left.signum() > 0) queue.add(new Position(position.id, left));
    }
}
