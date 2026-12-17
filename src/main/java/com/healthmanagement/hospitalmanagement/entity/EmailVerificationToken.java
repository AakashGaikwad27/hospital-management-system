package com.healthmanagement.hospitalmanagement.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "email_verification_tokens",
        indexes = {
                @Index(
                        name = "idx_verification_user_created",
                        columnList = "user_id, createdat"
                ),
                @Index(
                        name = "idx_verification_expires",
                        columnList = "expiresat"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EmailVerificationToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "user_id",
            nullable = false,
            foreignKey = @ForeignKey(
                    name = "fk_verification_token_user"
            )
    )
    private User user;

    @Column(nullable = false, unique = true, length = 64)
    private String tokenhash;

    @Column(nullable = false)
    private LocalDateTime expiresat;

    private LocalDateTime usedat;

    private LocalDateTime revokedat;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdat;

    @PrePersist
    protected void onCreate() {
        if (createdat == null) {
            createdat = LocalDateTime.now();
        }
    }

    public boolean isExpired() {
        return !expiresat.isAfter(LocalDateTime.now());
    }

    public boolean isUsed() {
        return usedat != null;
    }

    public boolean isRevoked() {
        return revokedat != null;
    }

    public boolean isValid() {
        return !isExpired() && !isUsed() && !isRevoked();
    }
}