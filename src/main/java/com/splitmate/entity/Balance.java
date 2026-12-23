package com.splitmate.entity;

import jakarta.persistence.*;
import java.util.*;
import java.math.BigDecimal;

@Entity
@Table(name = "balances")
public class Balance {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "group_id")
    private Group group;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "other_user_id")
    private User otherUser;

    private BigDecimal amount = BigDecimal.ZERO;
    @Version private long version;

    public void adjust(BigDecimal delta) {
        amount = amount.add(delta);
    }

    public Balance(Group group, User user, User otherUser) {
        this.group = group;
        this.user = user;
        this.otherUser = otherUser;
    }

    protected Balance() {}

    public UUID getId() {
        return id;
    }

    public Group getGroup() {
        return group;
    }

    public User getUser() {
        return user;
    }

    public User getOtherUser() {
        return otherUser;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public long getVersion() {
        return version;
    }
}
