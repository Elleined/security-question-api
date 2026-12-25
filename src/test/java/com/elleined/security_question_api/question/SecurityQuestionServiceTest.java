package com.elleined.security_question_api.question;

import com.elleined.security_question_api.paging.PageRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SecurityQuestionServiceTest {

    @Mock
    private SecurityQuestionRepository securityQuestionRepository;

    @InjectMocks
    private SecurityQuestionService service;

    @Test
    void getAllDelegatesToRepositoryWithComputedOffset() {
        // Arrange
        SecurityQuestionDTO dto = new SecurityQuestionDTO(UUID.randomUUID(), "What is your pet's name?");
        when(securityQuestionRepository.findAll("pet", 5, 5)).thenReturn(List.of(dto));

        // Act
        List<SecurityQuestionDTO> result = service.getAll("pet", PageRequest.of(2, 5));

        // Assert
        assertThat(result).containsExactly(dto);
        verify(securityQuestionRepository).findAll("pet", 5, 5);
    }

    @Test
    void getAllTotalDelegatesToRepository() {
        // Arrange
        when(securityQuestionRepository.findAllTotal("pet")).thenReturn(3);

        // Act
        int total = service.getAllTotal("pet");

        // Assert
        assertThat(total).isEqualTo(3);
        verify(securityQuestionRepository).findAllTotal("pet");
    }
}
