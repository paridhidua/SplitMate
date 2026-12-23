package com.splitmate.dto;

import com.splitmate.enums.*;
import com.splitmate.strategy.SplitStrategy.Participant;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public final class Api {
    private Api() {}

    public record Register(@NotBlank @Size(max=100) String name,
            @NotBlank @Email @Size(max=254) String email, @NotBlank @Size(min=8,max=72) String password) {}
    public record Login(@NotBlank @Email @Size(max=254) String email, @NotBlank @Size(max=72) String password) {}
    public record Token(String accessToken, UUID userId) {}
    public record Profile(UUID id, String name, String email) {}
    public record GroupInput(@NotBlank @Size(max=120) String name, @Size(max=500) String description) {}
    public record MemberInput(@NotNull UUID userId) {}
    public record Member(UUID userId, String name, Role role, Instant joinedAt) {}
    public record GroupView(UUID id, String name, String description, Instant createdAt, List<Member> members) {}
    public record ExpenseInput(@NotBlank @Size(max=500) String description, @NotNull BigDecimal amount,
            @NotNull SplitType splitType, @NotNull LocalDate expenseDate,
            @NotEmpty @Size(max=1000) List<@NotNull Participant> participants) {}
    public record ExpenseView(UUID id, UUID groupId, UUID paidBy, String description, BigDecimal amount,
            SplitType splitType, LocalDate expenseDate, Map<UUID,BigDecimal> splits, long version) {}
    public record Transfer(UUID sender, UUID receiver, BigDecimal amount) {}
    public record Statement(UUID groupId, Map<UUID,BigDecimal> net, List<Transfer> direct) {}
    public record Personal(UUID groupId, BigDecimal net, List<Transfer> direct) {}
    public record Payment(@NotNull UUID receiver, @NotNull BigDecimal amount, @Size(max=500) String note) {}
    public record Receipt(UUID id, UUID groupId, UUID sender, UUID receiver, BigDecimal amount,
            Instant createdAt, String note) {}
    public record History(List<Receipt> items, int page, int size, long total) {}
    public record ErrorBody(int status, String message) {}
}
