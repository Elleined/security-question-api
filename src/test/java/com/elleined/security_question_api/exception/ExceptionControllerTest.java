package com.elleined.security_question_api.exception;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindException;
import org.springframework.validation.ObjectError;

import java.sql.SQLException;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ExceptionControllerTest {

    private final ExceptionController exceptionController = new ExceptionController();

    @Test
    void handleSecurityQuestionAPIException_returnsBadRequestWithMessage() {
        // Arrange
        SecurityQuestionAPIException ex = new SecurityQuestionAPIException("combination already exists");

        // Act
        ResponseEntity<String> response = exceptionController.handleSecurityQuestionAPIException(ex);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isEqualTo("combination already exists");
    }

    @Test
    void handleSQLException_returnsBadRequestWithMessage() {
        // Arrange
        SQLException ex = new SQLException("database error");

        // Act
        ResponseEntity<String> response = exceptionController.handleSQLException(ex);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isEqualTo("A database error occurred");
    }

    @Test
    void handleIllegalArgumentException_returnsBadRequestWithMessage() {
        // Arrange
        IllegalArgumentException ex = new IllegalArgumentException("Page number must be greater than zero");

        // Act
        ResponseEntity<String> response = exceptionController.handleIllegalArgumentException(ex);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isEqualTo("Page number must be greater than zero");
    }

    @Test
    void handleBindException_returnsBadRequestWithErrorMessages() {
        // Arrange
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "request");
        bindingResult.addError(new ObjectError("request", "Answer is required"));
        bindingResult.addError(new ObjectError("request", "Resource id is required"));
        BindException ex = new BindException(bindingResult);

        // Act
        ResponseEntity<List<String>> response = exceptionController.handleBindException(ex);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).containsExactly("Answer is required", "Resource id is required");
    }

    @Test
    @SuppressWarnings("unchecked")
    void handleConstraintViolationException_returnsBadRequestWithPathAndMessage() {
        // Arrange
        ConstraintViolation<Object> violation = mock(ConstraintViolation.class);
        Path path = mock(Path.class);
        when(path.toString()).thenReturn("request.answer");
        when(violation.getPropertyPath()).thenReturn(path);
        when(violation.getMessage()).thenReturn("must not be blank");
        ConstraintViolationException ex = new ConstraintViolationException(Set.of(violation));

        // Act
        ResponseEntity<List<String>> response = exceptionController.handleConstraintViolationException(ex);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).containsExactly("request.answer: must not be blank");
    }
}
