package com.splitmate.entity;

import jakarta.persistence.*;
import java.util.*;
import java.time.*;
import java.math.BigDecimal;
import com.splitmate.enums.*;

@Entity
@Table(name = "expenses")
public class Expense {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String description;

    private BigDecimal amount;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "paid_by_id")
    private User paidBy;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "group_id")
    private Group group;

    @Enumerated(EnumType.STRING)
    private SplitType splitType;

    private LocalDate expenseDate;

    @Version private long version;

    @OneToMany(mappedBy = "expense", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<ExpenseSplit> splits = new ArrayList<>();

    public void revise(String description, BigDecimal amount, SplitType type, LocalDate date) {
        this.description = description;
        this.amount = amount;
        this.splitType = type;
        this.expenseDate = date;
        revision++;
    }

    // Dirty the parent even when only the inverse collection changes.
    private long revision;

    public Expense(String description, BigDecimal amount, User paidBy, Group group, SplitType splitType, LocalDate expenseDate) {
        this.description = description;
        this.amount = amount;
        this.paidBy = paidBy;
        this.group = group;
        this.splitType = splitType;
        this.expenseDate = expenseDate;
    }

    protected Expense() {}

    public UUID getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public User getPaidBy() {
        return paidBy;
    }

    public Group getGroup() {
        return group;
    }

    public SplitType getSplitType() {
        return splitType;
    }

    public LocalDate getExpenseDate() {
        return expenseDate;
    }

    public long getVersion() {
        return version;
    }

    public List<ExpenseSplit> getSplits() {
        return splits;
    }
}
