package com.elleined.security_question_api.user_defined_security_question;

import org.jspecify.annotations.Nullable;
import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface UserDefinedSecurityQuestionRepository extends CrudRepository<UserDefinedSecurityQuestion, UUID> {

    @Query("""
            SELECT
                udsq.id AS id,
                udsq.resource_id AS resource_id,
                udsq.question AS security_question
            FROM user_defined_security_question udsq
            WHERE udsq.resource_id = :#{#resourceId.toString()}
            ORDER BY udsq.created_at DESC
            LIMIT :size
            OFFSET :offset
            """)
    List<UserDefinedSecurityQuestionDTO> findAll(@Param("resourceId") UUID resourceId,
                                                 @Param("size") int size,
                                                 @Param("offset") int offset);

    @Query("""
            SELECT COUNT(*)
            FROM user_defined_security_question udsq
            WHERE udsq.resource_id = :#{#resourceId.toString()}
            """)
    int findAllTotal(@Param("resourceId") UUID resourceId);

    @Query("""
            SELECT udsq.answer
            FROM user_defined_security_question udsq
            WHERE udsq.id = :#{#id.toString()}
              AND udsq.resource_id = :#{#resourceId.toString()}
            """)
    @Nullable
    String findAnswer(@Param("id") UUID id,
                      @Param("resourceId") UUID resourceId);

    @Modifying
    @Query("""
            INSERT INTO user_defined_security_question (id, resource_id, question, answer)
            VALUES (UUID(), :#{#resourceId.toString()}, :question, :answer)
            """)
    void save(@Param("resourceId") UUID resourceId,
              @Param("question") String question,
              @Param("answer") String answer);

    @Modifying
    @Query("""
            UPDATE user_defined_security_question udsq
            SET udsq.answer = :answer
            WHERE udsq.id = :#{#id.toString()}
              AND udsq.resource_id = :#{#resourceId.toString()}
            """)
    void updateAnswer(@Param("id") UUID id,
                      @Param("resourceId") UUID resourceId,
                      @Param("answer") String answer);
}
