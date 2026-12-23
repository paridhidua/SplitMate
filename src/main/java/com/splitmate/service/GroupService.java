package com.splitmate.service;

import com.splitmate.entity.*;
import com.splitmate.repository.*;
import com.splitmate.dto.Api.*;
import com.splitmate.mapper.Views;
import static com.splitmate.exception.Failure.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.splitmate.enums.Role;

@Service
@Transactional(readOnly = true)
public class GroupService {
    private final GroupRepository groups;
    private final GroupMemberRepository members;
    private final UserRepository users;
    private final BalanceRepository balances;
    private final ExpenseRepository expenses;

    public GroupService(GroupRepository groups,
            GroupMemberRepository members,
            UserRepository users,
            BalanceRepository balances,
            ExpenseRepository expenses) {
        this.groups = groups;
        this.members = members;
        this.users = users;
        this.balances = balances;
        this.expenses = expenses;
    }

    @Transactional
    public GroupView create(UUID actor, GroupInput input) {
        User owner = users.findById(actor).orElseThrow(() -> missing());
        Group group = groups.save(new Group(input.name(), input.description()));
        group.getMembers().add(members.save(new GroupMember(group, owner, Role.ADMIN)));
        return Views.group(group);
    }

    List<Group> mine(UUID actor) {
        return groups.forUser(actor);
    }

    public List<GroupView> list(UUID actor) {
        return mine(actor).stream().map(Views::group).toList();
    }

    public GroupView get(UUID actor, UUID id) {
        return Views.group(read(actor, id));
    }

    Group read(UUID actor, UUID id) {
        Group group = groups.findById(id).orElseThrow(() -> missing());
        requireMember(actor, id);
        return group;
    }

    // Called within a write transaction; keep the lock until ledger changes commit.
    Group lock(UUID actor, UUID id) {
        Group group = groups.lockById(id).orElseThrow(() -> missing());
        requireMember(actor, id);
        return group;
    }

    private GroupMember requireMember(UUID actor, UUID id) {
        return members.findByGroupIdAndUserId(id, actor).orElseThrow(() -> forbidden());
    }

    private Group admin(UUID actor, UUID id) {
        Group group = lock(actor, id);
        if (requireMember(actor, id).getRole() != Role.ADMIN) throw forbidden();
        return group;
    }

    User participant(UUID id, UUID user) {
        if (user == null) throw new IllegalArgumentException("Participant ID required");
        return members.findByGroupIdAndUserId(id, user)
                .orElseThrow(() -> new IllegalArgumentException("Participant is not a member")).getUser();
    }

    @Transactional
    public void add(UUID actor, UUID id, UUID user) {
        Group group = admin(actor, id);
        if (members.findByGroupIdAndUserId(id, user).isPresent()) throw conflict("Already a member");
        members.save(new GroupMember(group, users.findById(user).orElseThrow(() -> missing()), Role.MEMBER));
    }

    @Transactional
    public void remove(UUID actor, UUID id, UUID user) {
        admin(actor, id);
        GroupMember member = members.findByGroupIdAndUserId(id, user).orElseThrow(() -> missing());
        if (member.getRole() == Role.ADMIN) throw conflict("Cannot remove administrator");
        if (!balances.involving(id, user).isEmpty() || expenses.hasParticipant(id, user)) {
            throw conflict("Member has ledger history");
        }
        members.delete(member);
    }
}
