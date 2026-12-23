package com.splitmate.strategy;

import com.splitmate.enums.SplitType;
import org.springframework.stereotype.Component;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class SplitStrategyFactory {
    private final Map<SplitType, SplitStrategy> strategies;

    public SplitStrategyFactory(List<SplitStrategy> strategies) {
        this.strategies = strategies.stream().collect(
                Collectors.toUnmodifiableMap(SplitStrategy::type, Function.identity()));
    }

    public SplitStrategy get(SplitType type) {
        if (type == null || !strategies.containsKey(type)) {
            throw new IllegalArgumentException("Unknown split type");
        }
        return strategies.get(type);
    }
}
