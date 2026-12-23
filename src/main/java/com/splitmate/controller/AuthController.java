package com.splitmate.controller;

import com.splitmate.dto.Api.*;
import com.splitmate.service.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AuthController {
    private final UserService users;

    public AuthController(UserService users) {
        this.users = users;
    }

    @PostMapping("/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    @io.swagger.v3.oas.annotations.security.SecurityRequirements
    public Token register(@Valid @RequestBody Register input) {
        return users.register(input);
    }

    @PostMapping("/auth/login")
    @io.swagger.v3.oas.annotations.security.SecurityRequirements
    public Token login(@Valid @RequestBody Login input) {
        return users.login(input);
    }
}
