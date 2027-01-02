package com.elleined.security_question_api.pre_defined_security_question;

import com.elleined.security_question_api.exception.SecurityQuestionAPIException;
import com.elleined.security_question_api.paging.PageRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PreDefinedSecurityQuestionController.class)
class PreDefinedSecurityQuestionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PreDefinedSecurityQuestionService service;

    @Test
    void getAllReturnsPagedPreDefinedQuestions() throws Exception {
        UUID resourceId = UUID.randomUUID();
        UUID questionId = UUID.randomUUID();
        PreDefinedSecurityQuestionDTO dto = new PreDefinedSecurityQuestionDTO(resourceId, questionId, "First school?");
        when(service.getAllTotal(resourceId)).thenReturn(1);
        when(service.getAll(resourceId, PageRequest.of(1, 5))).thenReturn(List.of(dto));

        mockMvc.perform(get("/predefined-security-questions")
                        .param("resource_id", resourceId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_elements").value(1))
                .andExpect(jsonPath("$.content[0].resource_id").value(resourceId.toString()))
                .andExpect(jsonPath("$.content[0].security_question_id").value(questionId.toString()))
                .andExpect(jsonPath("$.content[0].security_question").value("First school?"));
    }

    @Test
    void saveDelegatesValidRequest() throws Exception {
        UUID resourceId = UUID.randomUUID();
        UUID questionId = UUID.randomUUID();
        String body = """
                {"resource_id":"%s","security_question_id":"%s","answer":"secret"}
                """.formatted(resourceId, questionId);

        mockMvc.perform(post("/predefined-security-questions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        verify(service).save(new PreDefinedSecurityQuestionRequest(resourceId, questionId, "secret"));
    }

    @Test
    void saveRejectsBlankAnswer() throws Exception {
        String body = """
                {"resource_id":"%s","security_question_id":"%s","answer":"  "}
                """.formatted(UUID.randomUUID(), UUID.randomUUID());

        mockMvc.perform(post("/predefined-security-questions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void saveReturnsBadRequestOnDomainException() throws Exception {
        UUID resourceId = UUID.randomUUID();
        UUID questionId = UUID.randomUUID();
        doThrow(new SecurityQuestionAPIException("already exists")).when(service).save(any());
        String body = """
                {"resource_id":"%s","security_question_id":"%s","answer":"secret"}
                """.formatted(resourceId, questionId);

        mockMvc.perform(post("/predefined-security-questions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("already exists"));
    }

    @Test
    void updateAnswerDelegatesValidRequest() throws Exception {
        UUID resourceId = UUID.randomUUID();
        UUID questionId = UUID.randomUUID();
        String body = """
                {"resource_id":"%s","security_question_id":"%s","answer":"updated"}
                """.formatted(resourceId, questionId);

        mockMvc.perform(patch("/predefined-security-questions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        verify(service).updateAnswer(new PreDefinedSecurityQuestionRequest(resourceId, questionId, "updated"));
    }

    @Test
    void isAnswerCorrectReturnsBoolean() throws Exception {
        UUID resourceId = UUID.randomUUID();
        UUID questionId = UUID.randomUUID();
        when(service.isAnswerCorrect(new PreDefinedSecurityQuestionRequest(resourceId, questionId, "secret"))).thenReturn(true);
        String body = """
                {"resource_id":"%s","security_question_id":"%s","answer":"secret"}
                """.formatted(resourceId, questionId);

        mockMvc.perform(post("/predefined-security-questions/is-answer-correct")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }
}
