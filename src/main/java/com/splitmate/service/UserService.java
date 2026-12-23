package com.splitmate.service;

import com.splitmate.entity.*;
import com.splitmate.repository.*;
import com.splitmate.dto.Api.*;
import com.splitmate.mapper.Views;
import static com.splitmate.exception.Failure.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.splitmate.security.Tokens;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.nio.charset.StandardCharsets;

@Service
@Transactional(readOnly = true)
public class UserService {
    private final UserRepository users;
    private final GroupMemberRepository memberships;
    private final PasswordEncoder passwords;
    private final Tokens tokens;

    public UserService(UserRepository users,
            GroupMemberRepository memberships,
            PasswordEncoder passwords,
            Tokens tokens) {
        this.users = users;
        this.memberships = memberships;
        this.passwords = passwords;
        this.tokens = tokens;
    }

    private String email(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    private void checkLength(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Password exceeds BCrypt byte limit");
        }
    }

    @Transactional
    public Token register(Register input) {
        checkLength(input.password());
        String address = email(input.email());
        if (users.findByEmail(address).isPresent()) throw conflict("Email unavailable");
        User user = users.saveAndFlush(new User(input.name(), address, passwords.encode(input.password())));
        return new Token(tokens.issue(user.getId()), user.getId());
    }

    public Token login(Login input) {
        checkLength(input.password());
        User user = users.findByEmail(email(input.email())).orElseThrow(() -> unauthorized());
        if (!passwords.matches(input.password(), user.passwordHash())) throw unauthorized();
        return new Token(tokens.issue(user.getId()), user.getId());
    }

    public Profile profile(UUID actor, UUID target) {
        if (!actor.equals(target) && !memberships.shareGroup(actor, target)) throw forbidden();
        return Views.profile(users.findById(target).orElseThrow(() -> missing()));
    }
}
