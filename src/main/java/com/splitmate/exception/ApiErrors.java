package com.splitmate.exception;

import com.splitmate.dto.Api.ErrorBody;
import org.springframework.dao.*;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class ApiErrors {
    @ExceptionHandler(Failure.class)
    ResponseEntity<ErrorBody> domain(Failure error) {
        return ResponseEntity.status(error.status).body(new ErrorBody(error.status.value(), error.getMessage()));
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    ErrorBody malformed() {
        return new ErrorBody(400, "Invalid request fields or parameters");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    ErrorBody invalid(IllegalArgumentException error) {
        return new ErrorBody(400, error.getMessage());
    }

    @ExceptionHandler({DataIntegrityViolationException.class, ConcurrencyFailureException.class})
    @ResponseStatus(HttpStatus.CONFLICT)
    ErrorBody conflict() {
        return new ErrorBody(409, "Conflicting data or concurrent change");
    }
}
