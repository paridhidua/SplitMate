package com.splitmate.strategy;

import com.splitmate.enums.SplitType;
import com.splitmate.validation.Money;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.stereotype.Component;

@Component
public class ExactSplitStrategy implements SplitStrategy {
    @Override
    public SplitType type() {
        return SplitType.EXACT;
    }

    @Override
    public Map<UUID, BigDecimal> calculate(BigDecimal total, List<Participant> people) {
        BigDecimal denominator = Money.positive(total);
        return Allocation.distribute(total, people, denominator, p -> {
            return Money.positive(p.value());
        });
    }
}
