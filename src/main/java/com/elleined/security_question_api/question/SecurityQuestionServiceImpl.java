package com.elleined.security_question_api.question;

import com.elleined.security_question_api.paging.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Service
@Validated
@Transactional
public class SecurityQuestionServiceImpl implements SecurityQuestionService {
    private final SecurityQuestionRepository securityQuestionRepository;

    public SecurityQuestionServiceImpl(SecurityQuestionRepository securityQuestionRepository) {
        this.securityQuestionRepository = securityQuestionRepository;
    }

    @Override
    public List<SecurityQuestionDTO> getAll(String name, PageRequest request) {
        return securityQuestionRepository.findAll(name, request.page(), request.size());
    }

    @Override
    public int getAllTotal(String name) {
        return securityQuestionRepository.findAllTotal(name);
    }
}
