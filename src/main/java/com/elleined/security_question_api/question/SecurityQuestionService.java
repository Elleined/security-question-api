package com.elleined.security_question_api.question;

import com.elleined.security_question_api.paging.PageRequest;
import jakarta.validation.constraints.NotNull;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Service
@Validated
@Transactional(readOnly = true)
public class SecurityQuestionService {
    private final SecurityQuestionRepository securityQuestionRepository;

    public SecurityQuestionService(SecurityQuestionRepository securityQuestionRepository) {
        this.securityQuestionRepository = securityQuestionRepository;
    }

    public List<SecurityQuestionDTO> getAll(@Nullable String name, @NotNull PageRequest request) {
        int offset = (request.page() - 1) * request.size();
        return securityQuestionRepository.findAll(name, request.size(), offset);
    }

    public int getAllTotal(@Nullable String name) {
        return securityQuestionRepository.findAllTotal(name);
    }
}
