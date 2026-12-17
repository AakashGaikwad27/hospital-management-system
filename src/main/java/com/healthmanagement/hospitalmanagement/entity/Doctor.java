package com.healthmanagement.hospitalmanagement.entity;

import com.healthmanagement.hospitalmanagement.Enum.doctorstatus;
import com.healthmanagement.hospitalmanagement.Enum.gender;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "doctor")
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class Doctor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String doctorcode;

    @Column(nullable = false, length = 50)
    private String firstname;

    @Column(nullable = false, length = 50)
    private String lastname;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private gender gender;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(nullable = false, unique = true, length = 10)
    private String mobile;

    @Column(nullable = false, length = 100)
    private String specialization;

    @Column(nullable = false, length = 150)
    private String qualification;

    @Column(nullable = false)
    private Integer experience;

    @Column(nullable = false, unique = true, length = 50)
    private String registrationnumber;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal consultationfee;

    @Column(length = 255)
    private String address;

    @Column(nullable = false)
    private LocalDate joiningdate;

    @Column(nullable = false)
    private boolean available = true;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private doctorstatus doctorstatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;

    @OneToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(
            name = "user_id",
            unique = true,
            nullable = true,
            foreignKey = @ForeignKey(name = "fk_doctor_user")
    )
    private User user;
}