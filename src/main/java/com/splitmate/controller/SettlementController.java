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
public class SettlementController {
    private final SettlementService settlements;

    public SettlementController(SettlementService settlements) {
        this.settlements = settlements;
    }

    @PostMapping("/groups/{id}/settlements")
    @ResponseStatus(HttpStatus.CREATED)
    public Receipt pay(Principal principal,
            @PathVariable UUID id,
            @Valid @RequestBody Payment input) {
        return settlements.pay(UUID.fromString(principal.getName()), id, input);
    }

    @GetMapping("/groups/{id}/settlements")
    public History history(Principal principal,
            @PathVariable UUID id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return settlements.history(UUID.fromString(principal.getName()), id, page, size);
    }
}
