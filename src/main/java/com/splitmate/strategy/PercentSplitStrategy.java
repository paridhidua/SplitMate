package com.splitmate.strategy;

import com.splitmate.enums.SplitType;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.stereotype.Component;

@Component
public class PercentSplitStrategy implements SplitStrategy {
    @Override
    public SplitType type() {
        return SplitType.PERCENTAGE;
    }

    @Override
    public Map<UUID, BigDecimal> calculate(BigDecimal total, List<Participant> people) {
        BigDecimal denominator = BigDecimal.valueOf(100);
        return Allocation.distribute(total, people, denominator, p -> {
            BigDecimal value = p.value();
            if (value == null || value.signum() <= 0 || value.scale() > 6 || value.compareTo(denominator) > 0) {
                throw new IllegalArgumentException("Use positive percentages with at most six decimal places");
            }
            return value.setScale(6);
        });
    }
}
