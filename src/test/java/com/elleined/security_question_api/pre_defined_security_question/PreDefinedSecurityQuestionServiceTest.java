package com.elleined.security_question_api.pre_defined_security_question;

import com.elleined.security_question_api.exception.SecurityQuestionAPIException;
import com.elleined.security_question_api.paging.PageRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PreDefinedSecurityQuestionServiceTest {

    @Mock
    private PreDefinedSecurityQuestionRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private PreDefinedSecurityQuestionService service;

    @Test
    void getAllAndTotalDelegateToRepositoryWithComputedOffset() {
        // Arrange
        UUID resourceId = UUID.randomUUID();
        PreDefinedSecurityQuestionDTO dto = new PreDefinedSecurityQuestionDTO(resourceId, UUID.randomUUID(), "First school?");
        when(repository.findAll(resourceId, 5, 0)).thenReturn(List.of(dto));
        when(repository.findAllTotal(resourceId)).thenReturn(1);

        // Act & Assert
        assertThat(service.getAll(resourceId, PageRequest.of(1, 5))).containsExactly(dto);
        assertThat(service.getAllTotal(resourceId)).isEqualTo(1);
    }

    @Test
    void saveThrowsWhenCombinationAlreadyExists() {
        // Arrange
        UUID resourceId = UUID.randomUUID();
        UUID questionId = UUID.randomUUID();
        PreDefinedSecurityQuestionRequest request = new PreDefinedSecurityQuestionRequest(resourceId, questionId, "secret");
        when(repository.isExists(resourceId, questionId)).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> service.save(request))
                .isInstanceOf(SecurityQuestionAPIException.class)
                .hasMessage("resource id and security question id combination already exists");

        verify(repository, never()).save(any(), any(), any());
    }

    @Test
    void saveThrowsDomainExceptionOnUniqueConstraintRace() {
        // Arrange
        UUID resourceId = UUID.randomUUID();
        UUID questionId = UUID.randomUUID();
        PreDefinedSecurityQuestionRequest request = new PreDefinedSecurityQuestionRequest(resourceId, questionId, "secret");
        when(repository.isExists(resourceId, questionId)).thenReturn(false);
        when(passwordEncoder.encode("secret")).thenReturn("$2a$12$hashedvalue");
        doThrow(new DataIntegrityViolationException("duplicate key"))
                .when(repository).save(resourceId, questionId, "$2a$12$hashedvalue");

        // Act & Assert
        assertThatThrownBy(() -> service.save(request))
                .isInstanceOf(SecurityQuestionAPIException.class)
                .hasMessage("resource id and security question id combination already exists");
    }

    @Test
    void saveHashesAnswerAndPersists() throws SecurityQuestionAPIException {
        // Arrange
        UUID resourceId = UUID.randomUUID();
        UUID questionId = UUID.randomUUID();
        PreDefinedSecurityQuestionRequest request = new PreDefinedSecurityQuestionRequest(resourceId, questionId, "secret");
        when(repository.isExists(resourceId, questionId)).thenReturn(false);
        when(passwordEncoder.encode("secret")).thenReturn("$2a$12$hashedvalue");

        // Act
        service.save(request);

        // Assert
        verify(repository).save(resourceId, questionId, "$2a$12$hashedvalue");
    }

    @Test
    void saveThrowsWhenPasswordEncoderReturnsNull() {
        // Arrange
        UUID resourceId = UUID.randomUUID();
        UUID questionId = UUID.randomUUID();
        PreDefinedSecurityQuestionRequest request = new PreDefinedSecurityQuestionRequest(resourceId, questionId, "secret");
        when(repository.isExists(resourceId, questionId)).thenReturn(false);
        when(passwordEncoder.encode("secret")).thenReturn(null);

        // Act & Assert
        assertThatThrownBy(() -> service.save(request))
                .isInstanceOf(SecurityQuestionAPIException.class)
                .hasMessage("Something went wrong while hashing the answer");
    }

    @Test
    void updateAnswerHashesAndUpdates() throws SecurityQuestionAPIException {
        // Arrange
        UUID resourceId = UUID.randomUUID();
        UUID questionId = UUID.randomUUID();
        PreDefinedSecurityQuestionRequest request = new PreDefinedSecurityQuestionRequest(resourceId, questionId, "new-secret");
        when(passwordEncoder.encode("new-secret")).thenReturn("$2a$12$newhash");

        // Act
        service.updateAnswer(request);

        // Assert
        verify(repository).updateAnswer(resourceId, questionId, "$2a$12$newhash");
    }

    @Test
    void isAnswerCorrectMatchesEncodedAnswer() {
        // Arrange
        UUID resourceId = UUID.randomUUID();
        UUID questionId = UUID.randomUUID();
        PreDefinedSecurityQuestionRequest request = new PreDefinedSecurityQuestionRequest(resourceId, questionId, "secret");
        when(repository.findAnswer(resourceId, questionId)).thenReturn("$2a$12$hash");
        when(passwordEncoder.matches("secret", "$2a$12$hash")).thenReturn(true);

        // Act
        boolean matches = service.isAnswerCorrect(request);

        // Assert
        assertThat(matches).isTrue();
    }

    @Test
    void isAnswerCorrectReturnsFalseWhenNoStoredAnswer() {
        // Arrange
        UUID resourceId = UUID.randomUUID();
        UUID questionId = UUID.randomUUID();
        PreDefinedSecurityQuestionRequest request = new PreDefinedSecurityQuestionRequest(resourceId, questionId, "secret");
        when(repository.findAnswer(resourceId, questionId)).thenReturn(null);

        // Act
        boolean matches = service.isAnswerCorrect(request);

        // Assert
        assertThat(matches).isFalse();
        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }
}
