package com.elleined.security_question_api.user_defined_security_question;

import com.elleined.security_question_api.paging.PageRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserDefinedSecurityQuestionController.class)
class UserDefinedSecurityQuestionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserDefinedSecurityQuestionService service;

    @Test
    void getAllReturnsPagedUserDefinedQuestions() throws Exception {
        UUID id = UUID.randomUUID();
        UUID resourceId = UUID.randomUUID();
        UserDefinedSecurityQuestionDTO dto = new UserDefinedSecurityQuestionDTO(id, resourceId, "Favorite book?");
        when(service.getAllTotal(resourceId)).thenReturn(1);
        when(service.getAll(resourceId, PageRequest.of(1, 5))).thenReturn(List.of(dto));

        mockMvc.perform(get("/user-defined-security-questions")
                        .param("resource_id", resourceId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_elements").value(1))
                .andExpect(jsonPath("$.content[0].id").value(id.toString()))
                .andExpect(jsonPath("$.content[0].resource_id").value(resourceId.toString()))
                .andExpect(jsonPath("$.content[0].security_question").value("Favorite book?"));
    }

    @Test
    void saveDelegatesValidRequest() throws Exception {
        UUID resourceId = UUID.randomUUID();
        String body = """
                {"resource_id":"%s","question":"Favorite book?","answer":"Dune"}
                """.formatted(resourceId);

        mockMvc.perform(post("/user-defined-security-questions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        verify(service).save(new UserDefinedSecurityQuestionSaveRequest(resourceId, "Favorite book?", "Dune"));
    }

    @Test
    void saveRejectsMissingQuestion() throws Exception {
        String body = """
                {"resource_id":"%s","question":"","answer":"Dune"}
                """.formatted(UUID.randomUUID());

        mockMvc.perform(post("/user-defined-security-questions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateAnswerDelegatesValidRequest() throws Exception {
        UUID id = UUID.randomUUID();
        UUID resourceId = UUID.randomUUID();
        String body = """
                {"id":"%s","resource_id":"%s","answer":"Foundation"}
                """.formatted(id, resourceId);

        mockMvc.perform(patch("/user-defined-security-questions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        verify(service).updateAnswer(new UserDefinedSecurityQuestionRequest(id, resourceId, "Foundation"));
    }

    @Test
    void isAnswerCorrectReturnsBoolean() throws Exception {
        UUID id = UUID.randomUUID();
        UUID resourceId = UUID.randomUUID();
        when(service.isAnswerCorrect(new UserDefinedSecurityQuestionRequest(id, resourceId, "Dune"))).thenReturn(true);
        String body = """
                {"id":"%s","resource_id":"%s","answer":"Dune"}
                """.formatted(id, resourceId);

        mockMvc.perform(post("/user-defined-security-questions/is-answer-correct")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }
}
