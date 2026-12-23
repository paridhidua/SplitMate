package com.splitmate.integration;

import com.splitmate.dto.Api.*;
import com.splitmate.enums.SplitType;
import com.splitmate.service.*;
import com.splitmate.strategy.SplitStrategy.Participant;
import com.splitmate.exception.Failure;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Supplier;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;
import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class LedgerTest {
    @Autowired UserService users;
    @Autowired GroupService groups;
    @Autowired ExpenseService expenses;
    @Autowired SettlementService payments;
    @Autowired SplitwiseService facade;
    @Autowired TransactionTemplate tx;
    private UUID a, b, c, group;

    @BeforeAll void accounts() {
        a = register("a");
        b = register("b");
        c = register("c");
    }

    private UUID register(String name) {
        return users.register(new Register(name, name + "@example.org", "test-pass")).userId();
    }

    @BeforeEach void setup() {
        group = groups.create(a, new GroupInput("House", null)).id();
        groups.add(a, group, b);
        groups.add(a, group, c);
    }

    private ExpenseInput bill(UUID debtor, String value) {
        return new ExpenseInput("Dinner", new BigDecimal(value), SplitType.EQUAL,
                LocalDate.now(), List.of(new Participant(debtor, null)));
    }

    private BigDecimal net(UUID member) {
        return facade.statement(a, group).net().get(member);
    }

    @Test void chainCanBeSettledWithoutDirectDebt() {
        expenses.create(a, group, bill(b,"10"));
        expenses.create(b, group, bill(c,"10"));
        assertThat(net(b)).isZero();
        assertThat(facade.suggestions(a,group)).containsExactly(new Transfer(c,a,new BigDecimal("10.00")));
        payments.pay(c,group,new Payment(a,BigDecimal.TEN,null));
        assertThat(facade.suggestions(a,group)).isEmpty();
        assertThat(payments.history(a,group,0,1).total()).isOne();
    }

    @Test void rollbackIncludesFlushedRows() {
        assertThatThrownBy(() -> tx.executeWithoutResult(status -> {
            expenses.create(a, group, bill(b,"10"));
            payments.pay(b, group, new Payment(a, BigDecimal.ONE, null));
            assertThat(payments.history(a,group,0,10).total()).isOne();
            assertThat(net(a)).isEqualByComparingTo("9");
            throw new IllegalStateException("abort");
        })).isInstanceOf(IllegalStateException.class).hasMessage("abort");
        assertThat(expenses.list(a,group)).isEmpty();
        assertThat(payments.history(a,group,0,10).items()).isEmpty();
        assertThat(net(a)).isZero();
    }

    private long race(Supplier<?> action) throws Exception {
        var start = new CyclicBarrier(2);
        Callable<Boolean> worker = () -> {
            start.await(10,TimeUnit.SECONDS);
            try {
                action.get();
                return true;
            } catch (Failure ex) {
                assertThat(ex.status.value()).isEqualTo(409);
                return false;
            }
        };
        try (var pool = Executors.newFixedThreadPool(2)) {
            var first = pool.submit(worker);
            var second = pool.submit(worker);
            return List.of(first.get(30,TimeUnit.SECONDS), second.get(30,TimeUnit.SECONDS))
                    .stream().filter(Boolean::booleanValue).count();
        }
    }

    @Test void noLostFirstInsertOrDoublePayment() throws Exception {
        assertThat(race(() -> expenses.create(a, group, bill(b,"5")))).isEqualTo(2);
        assertThat(net(a)).isEqualByComparingTo("10");
        assertThat(race(() -> payments.pay(b,group,new Payment(a,BigDecimal.TEN,null)))).isOne();
        assertThat(net(a)).isZero();
        assertThat(payments.history(b,group,0,20).total()).isOne();
    }

    @Test void staleEditsCannotBothWin() throws Exception {
        var e = expenses.create(a,group,bill(b,"6"));
        assertThat(race(() -> expenses.update(a,e.id(),e.version(),bill(c,"6")))).isOne();
        assertThat(net(b)).isZero();
        assertThat(net(c)).isEqualByComparingTo("-6");
        var changed = expenses.get(a,e.id());
        assertThat(changed.version()).isGreaterThan(e.version());
        expenses.delete(a,e.id(),changed.version());
        assertThat(net(a)).isZero();
    }
}
