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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserDefinedSecurityQuestionServiceImplTest {

    @Mock
    private UserDefinedSecurityQuestionRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserDefinedSecurityQuestionServiceImpl service;

    @Test
    void getAllAndTotalDelegateToRepository() {
        UUID resourceId = UUID.randomUUID();
        UserDefinedSecurityQuestionDTO dto = new UserDefinedSecurityQuestionDTO(UUID.randomUUID(), resourceId, "Favorite book?");
        when(repository.findAll(resourceId, 1, 5)).thenReturn(List.of(dto));
        when(repository.findAllTotal(resourceId)).thenReturn(1);

        assertThat(service.getAll(resourceId, PageRequest.of(1, 5))).containsExactly(dto);
        assertThat(service.getAllTotal(resourceId)).isEqualTo(1);
    }

    @Test
    void saveHashesAnswerAndPersists() throws SecurityQuestionAPIException {
        UUID resourceId = UUID.randomUUID();
        UserDefinedSecurityQuestionSaveRequest request = new UserDefinedSecurityQuestionSaveRequest(resourceId, "Favorite book?", "Dune");
        when(passwordEncoder.encode("Dune")).thenReturn("$2a$12$hash");

        service.save(request);

        verify(repository).save(resourceId, "Favorite book?", "$2a$12$hash");
    }

    @Test
    void saveThrowsWhenPasswordEncoderReturnsNull() {
        UUID resourceId = UUID.randomUUID();
        UserDefinedSecurityQuestionSaveRequest request = new UserDefinedSecurityQuestionSaveRequest(resourceId, "Favorite book?", "Dune");
        when(passwordEncoder.encode("Dune")).thenReturn(null);

        assertThatThrownBy(() -> service.save(request))
                .isInstanceOf(SecurityQuestionAPIException.class)
                .hasMessage("Something went wrong while hashing the answer");
    }

    @Test
    void updateAnswerHashesAndUpdates() throws SecurityQuestionAPIException {
        UUID id = UUID.randomUUID();
        UUID resourceId = UUID.randomUUID();
        UserDefinedSecurityQuestionRequest request = new UserDefinedSecurityQuestionRequest(id, resourceId, "Foundation");
        when(passwordEncoder.encode("Foundation")).thenReturn("$2a$12$newhash");

        service.updateAnswer(request);

        verify(repository).updateAnswer(id, resourceId, "$2a$12$newhash");
    }

    @Test
    void isAnswerCorrectMatchesEncodedAnswer() {
        UUID id = UUID.randomUUID();
        UUID resourceId = UUID.randomUUID();
        UserDefinedSecurityQuestionRequest request = new UserDefinedSecurityQuestionRequest(id, resourceId, "Dune");
        when(repository.findAnswer(id, resourceId)).thenReturn("$2a$12$hash");
        when(passwordEncoder.matches("Dune", "$2a$12$hash")).thenReturn(true);

        assertThat(service.isAnswerCorrect(request)).isTrue();
    }
}
