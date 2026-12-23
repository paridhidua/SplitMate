package com.splitmate.exception;

import org.springframework.http.HttpStatus;

public class Failure extends RuntimeException {
    public final HttpStatus status;

    private Failure(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public static Failure missing() {
        return new Failure(HttpStatus.NOT_FOUND, "Resource not found");
    }

    public static Failure forbidden() {
        return new Failure(HttpStatus.FORBIDDEN, "Access denied");
    }

    public static Failure conflict(String message) {
        return new Failure(HttpStatus.CONFLICT, message);
    }

    public static Failure unauthorized() {
        return new Failure(HttpStatus.UNAUTHORIZED, "Invalid credentials");
    }
}
