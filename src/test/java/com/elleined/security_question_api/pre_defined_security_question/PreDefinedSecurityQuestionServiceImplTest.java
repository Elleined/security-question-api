package com.elleined.security_question_api.pre_defined_security_question;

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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PreDefinedSecurityQuestionServiceImplTest {

    @Mock
    private PreDefinedSecurityQuestionRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private PreDefinedSecurityQuestionServiceImpl service;

    @Test
    void getAllAndTotalDelegateToRepository() {
        UUID resourceId = UUID.randomUUID();
        PreDefinedSecurityQuestionDTO dto = new PreDefinedSecurityQuestionDTO(resourceId, UUID.randomUUID(), "First school?");
        when(repository.findAll(resourceId, 1, 5)).thenReturn(List.of(dto));
        when(repository.findAllTotal(resourceId)).thenReturn(1);

        assertThat(service.getAll(resourceId, PageRequest.of(1, 5))).containsExactly(dto);
        assertThat(service.getAllTotal(resourceId)).isEqualTo(1);
    }

    @Test
    void saveThrowsWhenCombinationAlreadyExists() {
        UUID resourceId = UUID.randomUUID();
        UUID questionId = UUID.randomUUID();
        PreDefinedSecurityQuestionRequest request = new PreDefinedSecurityQuestionRequest(resourceId, questionId, "secret");
        when(repository.isExists(resourceId, questionId)).thenReturn(true);

        assertThatThrownBy(() -> service.save(request))
                .isInstanceOf(SecurityQuestionAPIException.class)
                .hasMessage("resource id and security question id combination already exists");

        verify(repository, never()).save(any(), any(), any());
    }

    @Test
    void saveHashesAnswerAndPersists() throws SecurityQuestionAPIException {
        UUID resourceId = UUID.randomUUID();
        UUID questionId = UUID.randomUUID();
        PreDefinedSecurityQuestionRequest request = new PreDefinedSecurityQuestionRequest(resourceId, questionId, "secret");
        when(repository.isExists(resourceId, questionId)).thenReturn(false);
        when(passwordEncoder.encode("secret")).thenReturn("$2a$12$hashedvalue");

        service.save(request);

        verify(repository).save(resourceId, questionId, "$2a$12$hashedvalue");
    }

    @Test
    void saveThrowsWhenPasswordEncoderReturnsNull() {
        UUID resourceId = UUID.randomUUID();
        UUID questionId = UUID.randomUUID();
        PreDefinedSecurityQuestionRequest request = new PreDefinedSecurityQuestionRequest(resourceId, questionId, "secret");
        when(repository.isExists(resourceId, questionId)).thenReturn(false);
        when(passwordEncoder.encode("secret")).thenReturn(null);

        assertThatThrownBy(() -> service.save(request))
                .isInstanceOf(SecurityQuestionAPIException.class)
                .hasMessage("Something went wrong while hashing the answer");
    }

    @Test
    void updateAnswerHashesAndUpdates() throws SecurityQuestionAPIException {
        UUID resourceId = UUID.randomUUID();
        UUID questionId = UUID.randomUUID();
        PreDefinedSecurityQuestionRequest request = new PreDefinedSecurityQuestionRequest(resourceId, questionId, "new-secret");
        when(passwordEncoder.encode("new-secret")).thenReturn("$2a$12$newhash");

        service.updateAnswer(request);

        verify(repository).updateAnswer(resourceId, questionId, "$2a$12$newhash");
    }

    @Test
    void isAnswerCorrectMatchesEncodedAnswer() {
        UUID resourceId = UUID.randomUUID();
        UUID questionId = UUID.randomUUID();
        PreDefinedSecurityQuestionRequest request = new PreDefinedSecurityQuestionRequest(resourceId, questionId, "secret");
        when(repository.findAnswer(resourceId, questionId)).thenReturn("$2a$12$hash");
        when(passwordEncoder.matches("secret", "$2a$12$hash")).thenReturn(true);

        assertThat(service.isAnswerCorrect(request)).isTrue();
    }
}
