package com.elleined.security_question_api.pre_defined_security_question;

import com.elleined.security_question_api.exception.SecurityQuestionAPIException;
import com.elleined.security_question_api.paging.PageRequest;
import jakarta.validation.constraints.NotNull;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.UUID;

@Service
@Validated
@Transactional(readOnly = true)
public class PreDefinedSecurityQuestionService {
    private final PreDefinedSecurityQuestionRepository preDefinedSecurityQuestionRepository;
    private final PasswordEncoder passwordEncoder;

    public PreDefinedSecurityQuestionService(PreDefinedSecurityQuestionRepository preDefinedSecurityQuestionRepository,
                                             PasswordEncoder passwordEncoder) {
        this.preDefinedSecurityQuestionRepository = preDefinedSecurityQuestionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<PreDefinedSecurityQuestionDTO> getAll(UUID resourceId, @NotNull PageRequest request) {
        int offset = (request.page() - 1) * request.size();
        return preDefinedSecurityQuestionRepository.findAll(resourceId, request.size(), offset);
    }

    public int getAllTotal(UUID resourceId) {
        return preDefinedSecurityQuestionRepository.findAllTotal(resourceId);
    }

    @Transactional
    public void save(@NotNull PreDefinedSecurityQuestionRequest request) throws SecurityQuestionAPIException {
        if (preDefinedSecurityQuestionRepository.isExists(request.resourceId(), request.securityQuestionId())) {
            throw new SecurityQuestionAPIException("resource id and security question id combination already exists");
        }

        String hashedAnswer = passwordEncoder.encode(request.answer());
        if (hashedAnswer == null) {
            throw new SecurityQuestionAPIException("Something went wrong while hashing the answer");
        }

        try {
            preDefinedSecurityQuestionRepository.save(request.resourceId(), request.securityQuestionId(), hashedAnswer);
        } catch (DataIntegrityViolationException ex) {
            throw new SecurityQuestionAPIException("resource id and security question id combination already exists");
        }
    }

    @Transactional
    public void updateAnswer(@NotNull PreDefinedSecurityQuestionRequest request) throws SecurityQuestionAPIException {
        String hashedAnswer = passwordEncoder.encode(request.answer());
        if (hashedAnswer == null) {
            throw new SecurityQuestionAPIException("Something went wrong while hashing the answer");
        }

        preDefinedSecurityQuestionRepository.updateAnswer(request.resourceId(), request.securityQuestionId(), hashedAnswer);
    }

    public boolean isAnswerCorrect(@NotNull PreDefinedSecurityQuestionRequest request) {
        String fetchedAnswer = preDefinedSecurityQuestionRepository.findAnswer(request.resourceId(), request.securityQuestionId());
        if (fetchedAnswer == null) {
            return false;
        }
        return passwordEncoder.matches(request.answer(), fetchedAnswer);
    }
}
