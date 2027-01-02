package com.elleined.security_question_api.exception;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindException;
import org.springframework.validation.ObjectError;

import java.sql.SQLException;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ExceptionControllerTest {

    private final ExceptionController exceptionController = new ExceptionController();

    @Test
    void handleBadRequest_securityQuestionAPIException_returnsProblemDetail() {
        // Arrange
        SecurityQuestionAPIException ex = new SecurityQuestionAPIException("combination already exists");

        // Act
        ProblemDetail problem = exceptionController.handleBadRequest(ex);

        // Assert
        assertThat(problem.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(problem.getDetail()).isEqualTo("combination already exists");
    }

    @Test
    void handleBadRequest_illegalArgumentException_returnsProblemDetail() {
        // Arrange
        IllegalArgumentException ex = new IllegalArgumentException("Page number must be greater than zero");

        // Act
        ProblemDetail problem = exceptionController.handleBadRequest(ex);

        // Assert
        assertThat(problem.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(problem.getDetail()).isEqualTo("Page number must be greater than zero");
    }

    @Test
    void handleBadRequest_bindException_joinsValidationMessages() {
        // Arrange
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "request");
        bindingResult.addError(new ObjectError("request", "Answer is required"));
        bindingResult.addError(new ObjectError("request", "Resource id is required"));
        BindException ex = new BindException(bindingResult);

        // Act
        ProblemDetail problem = exceptionController.handleBadRequest(ex);

        // Assert
        assertThat(problem.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(problem.getDetail()).isEqualTo("Answer is required; Resource id is required");
    }

    @Test
    @SuppressWarnings("unchecked")
    void handleBadRequest_constraintViolationException_formatsPathAndMessage() {
        // Arrange
        ConstraintViolation<Object> violation = mock(ConstraintViolation.class);
        Path path = mock(Path.class);
        when(path.toString()).thenReturn("request.answer");
        when(violation.getPropertyPath()).thenReturn(path);
        when(violation.getMessage()).thenReturn("must not be blank");
        ConstraintViolationException ex = new ConstraintViolationException(Set.of(violation));

        // Act
        ProblemDetail problem = exceptionController.handleBadRequest(ex);

        // Assert
        assertThat(problem.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(problem.getDetail()).isEqualTo("request.answer: must not be blank");
    }

    @Test
    void handleDatabaseError_returnsInternalServerErrorWithoutLeakingSqlMessage() {
        // Arrange
        SQLException ex = new SQLException("SELECT secret_col FROM internal_table failed");

        // Act
        ProblemDetail problem = exceptionController.handleDatabaseError(ex);

        // Assert
        assertThat(problem.getStatus()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR.value());
        assertThat(problem.getDetail()).isEqualTo("A database error occurred");
    }
}
