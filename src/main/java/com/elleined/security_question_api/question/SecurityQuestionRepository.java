package com.elleined.security_question_api.question;

import org.jspecify.annotations.Nullable;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface SecurityQuestionRepository extends CrudRepository<SecurityQuestion, UUID> {

    @Query("""
            SELECT sq.id AS id, sq.name AS name
            FROM security_question sq
            WHERE sq.name LIKE CONCAT(IFNULL(:name, ''), '%')
            ORDER BY sq.created_at DESC
            LIMIT :size
            OFFSET :offset
            """)
    List<SecurityQuestionDTO> findAll(@Param("name") @Nullable String name,
                                      @Param("size") int size,
                                      @Param("offset") int offset);

    @Query("""
            SELECT COUNT(*)
            FROM security_question sq
            WHERE sq.name LIKE CONCAT(IFNULL(:name, ''), '%')
            """)
    int findAllTotal(@Param("name") @Nullable String name);
}
