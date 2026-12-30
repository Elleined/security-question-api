package com.elleined.security_question_api.pre_defined_security_question;

import org.jspecify.annotations.Nullable;
import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface PreDefinedSecurityQuestionRepository extends CrudRepository<PreDefinedSecurityQuestion, UUID> {

    @Query("""
            SELECT
                pdsq.resource_id AS resource_id,
                pdsq.security_question_id AS security_question_id,
                sq.name AS security_question
            FROM pre_defined_security_question pdsq
            JOIN security_question sq ON sq.id = pdsq.security_question_id
            WHERE pdsq.resource_id = :#{#resourceId.toString()}
            ORDER BY pdsq.created_at DESC
            LIMIT :size
            OFFSET :offset
            """)
    List<PreDefinedSecurityQuestionDTO> findAll(@Param("resourceId") UUID resourceId,
                                                @Param("size") int size,
                                                @Param("offset") int offset);

    @Query("""
            SELECT COUNT(*)
            FROM pre_defined_security_question pdsq
            WHERE pdsq.resource_id = :#{#resourceId.toString()}
            """)
    int findAllTotal(@Param("resourceId") UUID resourceId);

    @Query("""
            SELECT pdsq.answer
            FROM pre_defined_security_question pdsq
            WHERE pdsq.resource_id = :#{#resourceId.toString()}
              AND pdsq.security_question_id = :#{#securityQuestionId.toString()}
            """)
    @Nullable
    String findAnswer(@Param("resourceId") UUID resourceId,
                      @Param("securityQuestionId") UUID securityQuestionId);

    @Query("""
            SELECT EXISTS (
                SELECT 1
                FROM pre_defined_security_question pdsq
                WHERE pdsq.resource_id = :#{#resourceId.toString()}
                  AND pdsq.security_question_id = :#{#securityQuestionId.toString()}
            )
            """)
    boolean isExists(@Param("resourceId") UUID resourceId,
                     @Param("securityQuestionId") UUID securityQuestionId);

    @Modifying
    @Query("""
            INSERT INTO pre_defined_security_question (id, resource_id, security_question_id, answer)
            VALUES (UUID(), :#{#resourceId.toString()}, :#{#securityQuestionId.toString()}, :answer)
            """)
    void save(@Param("resourceId") UUID resourceId,
              @Param("securityQuestionId") UUID securityQuestionId,
              @Param("answer") String answer);

    @Modifying
    @Query("""
            UPDATE pre_defined_security_question pdsq
            SET pdsq.answer = :answer
            WHERE pdsq.resource_id = :#{#resourceId.toString()}
              AND pdsq.security_question_id = :#{#securityQuestionId.toString()}
            """)
    void updateAnswer(@Param("resourceId") UUID resourceId,
                      @Param("securityQuestionId") UUID securityQuestionId,
                      @Param("answer") String answer);
}
