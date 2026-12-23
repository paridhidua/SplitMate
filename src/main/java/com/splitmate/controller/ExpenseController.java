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
public class ExpenseController {
    private final ExpenseService expenses;

    public ExpenseController(ExpenseService expenses) {
        this.expenses = expenses;
    }

    @PostMapping("/groups/{id}/expenses")
    @ResponseStatus(HttpStatus.CREATED)
    public ExpenseView create(Principal principal,
            @PathVariable UUID id,
            @Valid @RequestBody ExpenseInput input) {
        return expenses.create(UUID.fromString(principal.getName()), id, input);
    }

    @GetMapping("/groups/{id}/expenses")
    public List<ExpenseView> list(Principal principal,
            @PathVariable UUID id) {
        return expenses.list(UUID.fromString(principal.getName()), id);
    }

    @GetMapping("/expenses/{id}")
    public ExpenseView get(Principal principal,
            @PathVariable UUID id) {
        return expenses.get(UUID.fromString(principal.getName()), id);
    }

    @PutMapping("/expenses/{id}")
    public ExpenseView update(Principal principal,
            @PathVariable UUID id,
            @RequestParam long version,
            @Valid @RequestBody ExpenseInput input) {
        return expenses.update(UUID.fromString(principal.getName()), id, version, input);
    }

    @DeleteMapping("/expenses/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(Principal principal,
            @PathVariable UUID id,
            @RequestParam long version) {
        expenses.delete(UUID.fromString(principal.getName()), id, version);
    }
}
