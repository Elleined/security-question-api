package com.elleined.security_question_api.paging;

import com.fasterxml.jackson.annotation.JsonProperty;

public record PageRequest(@JsonProperty("page") int page,
                          @JsonProperty("size") int size) {

    public static final int MAX_SIZE = 100;

    public PageRequest {
        if (page <= 0) {
            throw new IllegalArgumentException("Page number must be greater than zero");
        }

        if (size <= 0) {
            throw new IllegalArgumentException("Page size must be greater than zero");
        }

        if (size > MAX_SIZE) {
            throw new IllegalArgumentException("Page size must not exceed " + MAX_SIZE);
        }
    }

    public int offset() {
        return (page - 1) * size;
    }

    public static PageRequest of(int page, int size) {
        return new PageRequest(page, size);
    }
}
