package com.elleined.security_question_api.user_defined_security_question;

import com.elleined.security_question_api.exception.SecurityQuestionAPIException;
import com.elleined.security_question_api.paging.PageRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserDefinedSecurityQuestionServiceTest {

    @Mock
    private UserDefinedSecurityQuestionRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserDefinedSecurityQuestionService service;

    @Test
    void getAllAndTotalDelegateToRepositoryWithComputedOffset() {
        // Arrange
        UUID resourceId = UUID.randomUUID();
        UserDefinedSecurityQuestionDTO dto = new UserDefinedSecurityQuestionDTO(UUID.randomUUID(), resourceId, "Favorite book?");
        when(repository.findAll(resourceId, 5, 0)).thenReturn(List.of(dto));
        when(repository.findAllTotal(resourceId)).thenReturn(1);

        // Act & Assert
        assertThat(service.getAll(resourceId, PageRequest.of(1, 5))).containsExactly(dto);
        assertThat(service.getAllTotal(resourceId)).isEqualTo(1);
    }

    @Test
    void saveHashesAnswerAndPersists() throws SecurityQuestionAPIException {
        // Arrange
        UUID resourceId = UUID.randomUUID();
        UserDefinedSecurityQuestionSaveRequest request = new UserDefinedSecurityQuestionSaveRequest(resourceId, "Favorite book?", "Dune");
        when(passwordEncoder.encode("Dune")).thenReturn("$2a$12$hash");

        // Act
        service.save(request);

        // Assert
        verify(repository).save(resourceId, "Favorite book?", "$2a$12$hash");
    }

    @Test
    void saveThrowsWhenPasswordEncoderReturnsNull() {
        // Arrange
        UUID resourceId = UUID.randomUUID();
        UserDefinedSecurityQuestionSaveRequest request = new UserDefinedSecurityQuestionSaveRequest(resourceId, "Favorite book?", "Dune");
        when(passwordEncoder.encode("Dune")).thenReturn(null);

        // Act & Assert
        assertThatThrownBy(() -> service.save(request))
                .isInstanceOf(SecurityQuestionAPIException.class)
                .hasMessage("Something went wrong while hashing the answer");
    }

    @Test
    void updateAnswerHashesAndUpdates() throws SecurityQuestionAPIException {
        // Arrange
        UUID id = UUID.randomUUID();
        UUID resourceId = UUID.randomUUID();
        UserDefinedSecurityQuestionRequest request = new UserDefinedSecurityQuestionRequest(id, resourceId, "Foundation");
        when(passwordEncoder.encode("Foundation")).thenReturn("$2a$12$newhash");

        // Act
        service.updateAnswer(request);

        // Assert
        verify(repository).updateAnswer(id, resourceId, "$2a$12$newhash");
    }

    @Test
    void isAnswerCorrectMatchesEncodedAnswer() {
        // Arrange
        UUID id = UUID.randomUUID();
        UUID resourceId = UUID.randomUUID();
        UserDefinedSecurityQuestionRequest request = new UserDefinedSecurityQuestionRequest(id, resourceId, "Dune");
        when(repository.findAnswer(id, resourceId)).thenReturn("$2a$12$hash");
        when(passwordEncoder.matches("Dune", "$2a$12$hash")).thenReturn(true);

        // Act
        boolean matches = service.isAnswerCorrect(request);

        // Assert
        assertThat(matches).isTrue();
    }

    @Test
    void isAnswerCorrectReturnsFalseWhenNoStoredAnswer() {
        // Arrange
        UUID id = UUID.randomUUID();
        UUID resourceId = UUID.randomUUID();
        UserDefinedSecurityQuestionRequest request = new UserDefinedSecurityQuestionRequest(id, resourceId, "Dune");
        when(repository.findAnswer(id, resourceId)).thenReturn(null);

        // Act
        boolean matches = service.isAnswerCorrect(request);

        // Assert
        assertThat(matches).isFalse();
        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }
}
