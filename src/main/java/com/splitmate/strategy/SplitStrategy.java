package com.splitmate.strategy;

import com.splitmate.enums.SplitType;
import java.math.BigDecimal;
import java.util.*;

public interface SplitStrategy {
    // value is omitted for equal, percentage points for percentage, INR for exact.
    record Participant(UUID userId, BigDecimal value) {}

    SplitType type();
    Map<UUID, BigDecimal> calculate(BigDecimal total, List<Participant> participants);
}
