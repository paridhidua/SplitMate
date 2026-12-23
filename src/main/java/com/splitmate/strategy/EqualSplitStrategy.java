package com.splitmate.strategy;

import com.splitmate.enums.SplitType;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.stereotype.Component;

@Component
public class EqualSplitStrategy implements SplitStrategy {
    @Override
    public SplitType type() {
        return SplitType.EQUAL;
    }

    @Override
    public Map<UUID, BigDecimal> calculate(BigDecimal total, List<Participant> people) {
        BigDecimal denominator = BigDecimal.valueOf(people == null ? 0 : people.size());
        return Allocation.distribute(total, people, denominator, p -> {
            if (p.value() != null) throw new IllegalArgumentException("Omit equal split values");
            return BigDecimal.ONE;
        });
    }
}
