package com.elleined.security_question_api.question;

import com.elleined.security_question_api.paging.PageRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SecurityQuestionController.class)
class SecurityQuestionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SecurityQuestionService securityQuestionService;

    @Test
    void getAllReturnsPagedQuestions() throws Exception {
        UUID id = UUID.randomUUID();
        SecurityQuestionDTO dto = new SecurityQuestionDTO(id, "What is your pet's name?");
        when(securityQuestionService.getAllTotal("pet")).thenReturn(1);
        when(securityQuestionService.getAll("pet", PageRequest.of(1, 5))).thenReturn(List.of(dto));

        mockMvc.perform(get("/security-questions")
                        .param("name", "pet")
                        .param("page", "1")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_elements").value(1))
                .andExpect(jsonPath("$.total_pages").value(1))
                .andExpect(jsonPath("$.content[0].id").value(id.toString()))
                .andExpect(jsonPath("$.content[0].name").value("What is your pet's name?"));
    }
}
