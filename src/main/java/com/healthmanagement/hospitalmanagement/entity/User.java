package com.healthmanagement.hospitalmanagement.entity;

import com.healthmanagement.hospitalmanagement.Enum.role;
import com.healthmanagement.hospitalmanagement.Enum.userstatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String firstname;

    @Column(nullable = false, length = 50)
    private String lastname;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(nullable = false, length = 255)
    private String password;

    @Column(nullable = false, unique = true, length = 10)
    private String mobile;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private role role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private userstatus status = userstatus.PENDING_VERIFICATION;

    @Column(nullable = false)
    private boolean emailverified = false;

    @Column(nullable = false)
    private int failedloginattempts = 0;

    @Column(nullable = false)
    private long tokenversion = 0;

    public void invalidateTokens() {
        tokenversion = Math.incrementExact(tokenversion);
    }

    private LocalDateTime lockuntil;

    private LocalDateTime lastlogin;

    private LocalDateTime passwordchangedat;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdat;

    @Column(nullable = false)
    private LocalDateTime updatedat;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdat = now;
        updatedat = now;

        if (passwordchangedat == null) {
            passwordchangedat = now;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedat = LocalDateTime.now();
    }
}