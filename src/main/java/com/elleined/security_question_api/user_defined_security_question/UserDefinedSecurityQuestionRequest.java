package com.elleined.security_question_api.user_defined_security_question;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record UserDefinedSecurityQuestionRequest(
        @JsonProperty("id")
        @NotNull(message = "Id is required")
        UUID id,

        @JsonProperty("resource_id")
        @NotNull(message = "Resource id is required")
        UUID resourceId,

        @JsonProperty("answer")
        @NotBlank(message = "Answer is required")
        String answer
) {
}
