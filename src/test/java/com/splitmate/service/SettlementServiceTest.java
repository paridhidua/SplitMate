package com.splitmate.service;

import com.splitmate.dto.Api.Payment;
import com.splitmate.entity.Group;
import com.splitmate.repository.SettlementRepository;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.UUID;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class SettlementServiceTest {
    @Test void rejectsSelfPaymentBeforePosting() {
        GroupService groups = mock(GroupService.class);
        BalanceService balances = mock(BalanceService.class);
        SettlementRepository repository = mock(SettlementRepository.class);
        UUID actor = UUID.randomUUID(), group = UUID.randomUUID();
        when(groups.lock(actor,group)).thenReturn(new Group("Home",null));
        var service = new SettlementService(groups,balances,repository);
        assertThatIllegalArgumentException().isThrownBy(() ->
                service.pay(actor,group,new Payment(actor,BigDecimal.ONE,null)));
        verifyNoInteractions(balances,repository);
    }
}
