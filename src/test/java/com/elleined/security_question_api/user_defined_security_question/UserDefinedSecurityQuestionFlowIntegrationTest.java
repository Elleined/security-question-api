package com.elleined.security_question_api.user_defined_security_question;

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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class UserDefinedSecurityQuestionFlowIntegrationTest {

    @Mock
    private UserDefinedSecurityQuestionRepository repository;

    private MockMvc mockMvc;
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder(4);
        UserDefinedSecurityQuestionService service = new UserDefinedSecurityQuestionService(repository, passwordEncoder);
        UserDefinedSecurityQuestionController controller = new UserDefinedSecurityQuestionController(service);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new ExceptionController())
                .build();
    }

    @Test
    void saveAndVerifyAnswerFlow_hashesAnswerAndRejectsWrongAnswer() throws Exception {
        // Arrange
        UUID id = UUID.randomUUID();
        UUID resourceId = UUID.randomUUID();
        String savePayload = """
                {"resource_id":"%s","question":"Favorite book?","answer":"Dune"}
                """.formatted(resourceId);

        // Act
        ResultActions saveResult = mockMvc.perform(post("/user-defined-security-questions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(savePayload));

        // Assert
        saveResult.andExpect(status().isOk());
        ArgumentCaptor<String> hashCaptor = ArgumentCaptor.forClass(String.class);
        verify(repository).save(eq(resourceId), eq("Favorite book?"), hashCaptor.capture());
        String storedHash = hashCaptor.getValue();
        assertThat(storedHash).isNotEqualTo("Dune");

        when(repository.findAnswer(eq(id), eq(resourceId))).thenReturn(storedHash);
        String wrongPayload = """
                {"id":"%s","resource_id":"%s","answer":"WrongAnswer"}
                """.formatted(id, resourceId);
        mockMvc.perform(post("/user-defined-security-questions/is-answer-correct")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(wrongPayload))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
    }

    @Test
    void updateAnswerFlow_rehashesWithNewAnswer() throws Exception {
        // Arrange
        UUID id = UUID.randomUUID();
        UUID resourceId = UUID.randomUUID();
        String updatePayload = """
                {"id":"%s","resource_id":"%s","answer":"Foundation"}
                """.formatted(id, resourceId);

        // Act
        ResultActions result = mockMvc.perform(patch("/user-defined-security-questions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(updatePayload));

        // Assert
        result.andExpect(status().isOk());
        ArgumentCaptor<String> hashCaptor = ArgumentCaptor.forClass(String.class);
        verify(repository).updateAnswer(eq(id), eq(resourceId), hashCaptor.capture());
        String updatedHash = hashCaptor.getValue();
        assertThat(passwordEncoder.matches("Foundation", updatedHash)).isTrue();
        assertThat(passwordEncoder.matches("Dune", updatedHash)).isFalse();
    }
}
