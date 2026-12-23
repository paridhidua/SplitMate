package com.splitmate.strategy;

import com.splitmate.strategy.SplitStrategy.Participant;
import java.math.BigDecimal;
import java.util.*;
import org.junit.jupiter.api.Test;
import static com.splitmate.enums.SplitType.*;
import static org.assertj.core.api.Assertions.*;

class SplitTest {
    private final SplitStrategyFactory factory = new SplitStrategyFactory(List.of(
            new EqualSplitStrategy(), new PercentSplitStrategy(), new ExactSplitStrategy()));
    private final UUID a = new UUID(0,1), b = new UUID(0,2), c = new UUID(0,3);

    private Participant part(UUID id, String value) {
        return new Participant(id, value == null ? null : new BigDecimal(value));
    }

    @Test void equalBreaksTiesById() {
        var shares = factory.get(EQUAL).calculate(BigDecimal.ONE,
                List.of(part(c,null), part(b,null), part(a,null)));
        assertThat(shares).containsEntry(a,new BigDecimal("0.34"))
                .containsEntry(b,new BigDecimal("0.33")).containsEntry(c,new BigDecimal("0.33"));
    }

    @Test void percentAndExact() {
        var shares = factory.get(PERCENTAGE).calculate(new BigDecimal("1.01"),
                List.of(part(a,"25"), part(b,"75")));
        assertThat(shares).containsEntry(b,new BigDecimal("0.76"));
        assertThat(factory.get(EXACT).calculate(new BigDecimal("1.01"),
                List.of(part(a,"0.25"),part(b,"0.76")))).isEqualTo(shares);
    }

    @Test void invalid() {
        assertThatIllegalArgumentException().isThrownBy(() -> factory.get(null));
        for (String s : List.of("0","-1","0.001","2")) {
            assertThatIllegalArgumentException().isThrownBy(() ->
                    factory.get(EXACT).calculate(BigDecimal.ONE,List.of(part(a,s))));
        }
        assertThatIllegalArgumentException().isThrownBy(() ->
                factory.get(PERCENTAGE).calculate(BigDecimal.ONE,List.of(part(a,"99"))));
        assertThatIllegalArgumentException().isThrownBy(() ->
                factory.get(EQUAL).calculate(BigDecimal.ONE,List.of(part(a,null),part(a,null))));
        assertThatIllegalArgumentException().isThrownBy(() ->
                factory.get(EQUAL).calculate(new BigDecimal("0.01"),List.of(part(a,null),part(b,null))));
    }
}
