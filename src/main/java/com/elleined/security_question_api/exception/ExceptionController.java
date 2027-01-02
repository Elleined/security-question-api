package com.elleined.security_question_api.exception;

import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.BindException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.sql.SQLException;
import java.util.Objects;
import java.util.stream.Collectors;

@RestControllerAdvice
public class ExceptionController {

    @ExceptionHandler({
            SecurityQuestionAPIException.class,
            IllegalArgumentException.class,
            BindException.class,
            ConstraintViolationException.class
    })
    public ProblemDetail handleBadRequest(Exception ex) {
        String detail = switch (ex) {
            case BindException bindException -> bindException.getBindingResult().getAllErrors().stream()
                    .map(error -> Objects.requireNonNullElse(error.getDefaultMessage(), "Validation error"))
                    .collect(Collectors.joining("; "));
            case ConstraintViolationException violationException -> violationException.getConstraintViolations().stream()
                    .map(violation -> String.format("%s: %s", violation.getPropertyPath(), violation.getMessage()))
                    .collect(Collectors.joining("; "));
            default -> Objects.requireNonNullElse(ex.getMessage(), "Bad request");
        };
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail);
    }

    @ExceptionHandler(SQLException.class)
    public ProblemDetail handleDatabaseError(SQLException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "A database error occurred");
    }
}