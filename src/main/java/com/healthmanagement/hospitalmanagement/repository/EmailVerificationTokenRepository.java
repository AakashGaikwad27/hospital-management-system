package com.healthmanagement.hospitalmanagement.repository;

import com.healthmanagement.hospitalmanagement.entity.EmailVerificationToken;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface EmailVerificationTokenRepository
        extends JpaRepository<EmailVerificationToken, Long> {

    Optional<EmailVerificationToken> findByTokenhash(String tokenhash);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT t FROM EmailVerificationToken t
            WHERE t.tokenhash = :tokenhash
            """)
    Optional<EmailVerificationToken> findByTokenhashForUpdate(
            @Param("tokenhash") String tokenhash
    );

    Optional<EmailVerificationToken>
    findFirstByUser_IdOrderByCreatedatDesc(Long userId);

    long countByUser_IdAndCreatedatAfter(
            Long userId,
            LocalDateTime createdat
    );
    @Query("SELECT t.user.id FROM EmailVerificationToken t WHERE t.tokenhash = :tokenhash")
    Optional<Long> findUserIdByTokenhash(
            @Param("tokenhash") String tokenhash);

    @Query("""
            SELECT t FROM EmailVerificationToken t
            WHERE t.user.id = :userId
            AND t.usedat IS NULL
            AND t.revokedat IS NULL
            AND t.expiresat > :now
            """)
    List<EmailVerificationToken> findActiveTokensByUserId(
            @Param("userId") Long userId,
            @Param("now") LocalDateTime now
    );

    Optional<EmailVerificationToken>
    findFirstByUser_IdAndUsedatIsNotNullOrderByUsedatDesc(
            Long userId
    );

    List<EmailVerificationToken> findByUser_Id(Long userId);

    boolean existsByTokenhash(String tokenhash);
}