package com.splitmate.controller;

import com.splitmate.dto.Api.*;
import com.splitmate.service.*;
import java.security.Principal;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class UserController {
    private final UserService users;
    private final SplitwiseService splitwise;

    public UserController(UserService users,
            SplitwiseService splitwise) {
        this.users = users;
        this.splitwise = splitwise;
    }

    @GetMapping("/users/me")
    public Profile me(Principal principal) {
        return users.profile(UUID.fromString(principal.getName()), UUID.fromString(principal.getName()));
    }

    @GetMapping("/users/{id}")
    public Profile profile(Principal principal,
            @PathVariable UUID id) {
        return users.profile(UUID.fromString(principal.getName()), id);
    }

    @GetMapping("/users/me/balances")
    public List<Personal> personal(Principal principal) {
        return splitwise.personal(UUID.fromString(principal.getName()));
    }
}
