package com.elleined.security_question_api.user_defined_security_question;

import com.elleined.security_question_api.exception.SecurityQuestionAPIException;
import com.elleined.security_question_api.paging.PageRequest;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.UUID;

@Service
@Validated
@Transactional(readOnly = true)
public class UserDefinedSecurityQuestionService {
    private final UserDefinedSecurityQuestionRepository userDefinedSecurityQuestionRepository;
    private final PasswordEncoder passwordEncoder;

    public UserDefinedSecurityQuestionService(UserDefinedSecurityQuestionRepository userDefinedSecurityQuestionRepository,
                                              PasswordEncoder passwordEncoder) {
        this.userDefinedSecurityQuestionRepository = userDefinedSecurityQuestionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UserDefinedSecurityQuestionDTO> getAll(UUID resourceId, @NotNull PageRequest request) {
        return userDefinedSecurityQuestionRepository.findAll(resourceId, request.size(), request.offset());
    }

    public int getAllTotal(UUID resourceId) {
        return userDefinedSecurityQuestionRepository.findAllTotal(resourceId);
    }

    @Transactional
    public void save(@NotNull UserDefinedSecurityQuestionSaveRequest request) throws SecurityQuestionAPIException {
        userDefinedSecurityQuestionRepository.save(request.resourceId(), request.question(), hashAnswer(request.answer()));
    }

    @Transactional
    public void updateAnswer(@NotNull UserDefinedSecurityQuestionRequest request) throws SecurityQuestionAPIException {
        userDefinedSecurityQuestionRepository.updateAnswer(request.id(), request.resourceId(), hashAnswer(request.answer()));
    }

    public boolean isAnswerCorrect(@NotNull UserDefinedSecurityQuestionRequest request) {
        String fetchedAnswer = userDefinedSecurityQuestionRepository.findAnswer(request.id(), request.resourceId());
        if (fetchedAnswer == null) {
            return false;
        }
        return passwordEncoder.matches(request.answer(), fetchedAnswer);
    }

    private String hashAnswer(String rawAnswer) throws SecurityQuestionAPIException {
        String hashedAnswer = passwordEncoder.encode(rawAnswer);
        if (hashedAnswer == null) {
            throw new SecurityQuestionAPIException("Something went wrong while hashing the answer");
        }
        return hashedAnswer;
    }
}
