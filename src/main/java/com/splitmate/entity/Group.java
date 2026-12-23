package com.splitmate.entity;

import jakarta.persistence.*;
import java.util.*;
import java.time.*;

@Entity
@Table(name = "expense_groups")
public class Group {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String name;

    private String description;

    private Instant createdAt = Instant.now();

    @OneToMany(mappedBy = "group")
    private List<GroupMember> members = new ArrayList<>();

    public Group(String name, String description) {
        this.name = name;
        this.description = description;
    }

    protected Group() {}

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public List<GroupMember> getMembers() {
        return members;
    }
}
