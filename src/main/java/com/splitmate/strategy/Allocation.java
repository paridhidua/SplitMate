package com.splitmate.strategy;

import com.splitmate.validation.Money;
import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import static com.splitmate.strategy.SplitStrategy.Participant;

final class Allocation {
    private Allocation() {}

    private record Remainder(UUID id, BigDecimal fraction) {}

    // Integer paisa division avoids approximation even for repeating quotas.
    static Map<UUID, BigDecimal> distribute(BigDecimal total, List<Participant> people,
            BigDecimal denominator, Function<Participant, BigDecimal> weight) {
        BigDecimal paisa = Money.positive(total).movePointRight(2);
        if (people == null || people.isEmpty()) {
            throw new IllegalArgumentException("Select at least one participant");
        }
        var shares = new LinkedHashMap<UUID, BigDecimal>();
        var fractions = new ArrayList<Remainder>();
        BigDecimal sum = BigDecimal.ZERO;
        BigDecimal remaining = paisa;
        for (Participant person : people) {
            if (person == null || person.userId() == null || shares.containsKey(person.userId())) {
                throw new IllegalArgumentException("Provide distinct participant IDs");
            }
            BigDecimal part = weight.apply(person);
            sum = sum.add(part);
            BigDecimal[] quota = paisa.multiply(part).divideAndRemainder(denominator);
            shares.put(person.userId(), quota[0].movePointLeft(2).setScale(2));
            fractions.add(new Remainder(person.userId(), quota[1]));
            remaining = remaining.subtract(quota[0]);
        }
        if (sum.compareTo(denominator) != 0) {
            throw new IllegalArgumentException("Shares must total the expense or percentages must total 100");
        }
        fractions.sort(Comparator.comparing(Remainder::fraction).reversed()
                .thenComparing(r -> r.id().toString()));
        for (int i = 0; i < remaining.intValueExact(); i++) {
            shares.merge(fractions.get(i).id(), new BigDecimal("0.01"), BigDecimal::add);
        }
        shares.values().forEach(Money::positive);
        return shares;
    }
}
