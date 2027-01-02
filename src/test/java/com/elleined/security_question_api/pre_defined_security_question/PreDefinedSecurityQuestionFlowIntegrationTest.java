package com.elleined.security_question_api.pre_defined_security_question;

import com.elleined.security_question_api.exception.ExceptionController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class PreDefinedSecurityQuestionFlowIntegrationTest {

    @Mock
    private PreDefinedSecurityQuestionRepository repository;

    private MockMvc mockMvc;
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder(4);
        PreDefinedSecurityQuestionService service = new PreDefinedSecurityQuestionService(repository, passwordEncoder);
        PreDefinedSecurityQuestionController controller = new PreDefinedSecurityQuestionController(service);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new ExceptionController())
                .build();
    }

    @Test
    void saveAndVerifyAnswerFlow_hashesWithBcryptAndMatchesSubmittedAnswer() throws Exception {
        // Arrange
        UUID resourceId = UUID.randomUUID();
        UUID questionId = UUID.randomUUID();
        String rawAnswer = "my-first-pet";
        when(repository.isExists(eq(resourceId), eq(questionId))).thenReturn(false);
        String payload = """
                {"resource_id":"%s","security_question_id":"%s","answer":"%s"}
                """.formatted(resourceId, questionId, rawAnswer);

        // Act
        ResultActions saveResult = mockMvc.perform(post("/predefined-security-questions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload));

        // Assert
        saveResult.andExpect(status().isOk());
        ArgumentCaptor<String> hashCaptor = ArgumentCaptor.forClass(String.class);
        verify(repository).save(eq(resourceId), eq(questionId), hashCaptor.capture());
        String storedHash = hashCaptor.getValue();
        assertThat(storedHash).isNotEqualTo(rawAnswer);
        assertThat(passwordEncoder.matches(rawAnswer, storedHash)).isTrue();

        when(repository.findAnswer(eq(resourceId), eq(questionId))).thenReturn(storedHash);
        mockMvc.perform(post("/predefined-security-questions/is-answer-correct")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @Test
    void saveFlow_duplicateCombination_returnsBadRequestAndSkipsPersistence() throws Exception {
        // Arrange
        UUID resourceId = UUID.randomUUID();
        UUID questionId = UUID.randomUUID();
        when(repository.isExists(any(UUID.class), any(UUID.class))).thenReturn(true);
        String payload = """
                {"resource_id":"%s","security_question_id":"%s","answer":"secret"}
                """.formatted(resourceId, questionId);

        // Act
        ResultActions result = mockMvc.perform(post("/predefined-security-questions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload));

        // Assert
        result.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("resource id and security question id combination already exists"));
        verify(repository, never()).save(any(UUID.class), any(UUID.class), anyString());
    }
}
