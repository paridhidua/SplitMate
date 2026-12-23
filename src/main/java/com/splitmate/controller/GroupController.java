package com.splitmate.controller;

import com.splitmate.dto.Api.*;
import com.splitmate.service.*;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class GroupController {
    private final GroupService groups;
    private final SplitwiseService splitwise;

    public GroupController(GroupService groups,
            SplitwiseService splitwise) {
        this.groups = groups;
        this.splitwise = splitwise;
    }

    @PostMapping("/groups")
    @ResponseStatus(HttpStatus.CREATED)
    public GroupView create(Principal principal,
            @Valid @RequestBody GroupInput input) {
        return groups.create(UUID.fromString(principal.getName()), input);
    }

    @GetMapping("/groups")
    public List<GroupView> list(Principal principal) {
        return groups.list(UUID.fromString(principal.getName()));
    }

    @GetMapping("/groups/{id}")
    public GroupView get(Principal principal,
            @PathVariable UUID id) {
        return groups.get(UUID.fromString(principal.getName()), id);
    }

    @PostMapping("/groups/{id}/members")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void add(Principal principal,
            @PathVariable UUID id,
            @Valid @RequestBody MemberInput input) {
        groups.add(UUID.fromString(principal.getName()), id, input.userId());
    }

    @DeleteMapping("/groups/{id}/members/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(Principal principal,
            @PathVariable UUID id,
            @PathVariable UUID userId) {
        groups.remove(UUID.fromString(principal.getName()), id, userId);
    }

    @GetMapping("/groups/{id}/balances")
    public Statement statement(Principal principal,
            @PathVariable UUID id) {
        return splitwise.statement(UUID.fromString(principal.getName()), id);
    }

    @GetMapping("/groups/{id}/settlement-suggestions")
    public List<Transfer> suggestions(Principal principal,
            @PathVariable UUID id) {
        return splitwise.suggestions(UUID.fromString(principal.getName()), id);
    }
}
