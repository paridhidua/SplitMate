package com.splitmate.mapper;

import com.splitmate.dto.Api.*;
import com.splitmate.entity.*;
import java.util.stream.Collectors;

public final class Views {
    private Views() {}

    public static Profile profile(User u) {
        return new Profile(u.getId(), u.getName(), u.getEmail());
    }

    public static GroupView group(Group g) {
        var members = g.getMembers().stream().map(m -> new Member(m.getUser().getId(),
                m.getUser().getName(), m.getRole(), m.getJoinedAt())).toList();
        return new GroupView(g.getId(), g.getName(), g.getDescription(), g.getCreatedAt(), members);
    }

    public static ExpenseView expense(Expense e) {
        var amounts = e.getSplits().stream().collect(Collectors.toMap(
                s -> s.getUser().getId(), ExpenseSplit::getAmountOwed));
        return new ExpenseView(e.getId(), e.getGroup().getId(), e.getPaidBy().getId(),
                e.getDescription(), e.getAmount(), e.getSplitType(), e.getExpenseDate(), amounts, e.getVersion());
    }

    public static Receipt receipt(Settlement s) {
        return new Receipt(s.getId(), s.getGroup().getId(), s.getSender().getId(),
                s.getReceiver().getId(), s.getAmount(), s.getCreatedAt(), s.getNote());
    }
}
