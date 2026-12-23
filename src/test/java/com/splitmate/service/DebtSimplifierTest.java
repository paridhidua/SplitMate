package com.splitmate.service;

import com.splitmate.dto.Api.Transfer;
import java.math.BigDecimal;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class DebtSimplifierTest {
    @Test void matchesLargestFirstAndBreaksTiesByUuid() {
        UUID a = new UUID(0,1), b = new UUID(0,2), c = new UUID(0,3), d = new UUID(0,4);
        var ten = BigDecimal.TEN;
        var net = Map.of(a, ten, b, ten, c, ten.add(ten).negate(), d, BigDecimal.ZERO);
        assertThat(DebtSimplifier.simplify(net)).containsExactly(
                new Transfer(c,a,ten), new Transfer(c,b,ten));
        assertThat(DebtSimplifier.simplify(Map.of(a, BigDecimal.ZERO))).isEmpty();
        assertThatIllegalArgumentException().isThrownBy(() -> DebtSimplifier.simplify(Map.of(a,ten)));
    }
}
