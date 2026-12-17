package com.healthmanagement.hospitalmanagement.entity;

import com.healthmanagement.hospitalmanagement.Enum.bloodgroup;
import com.healthmanagement.hospitalmanagement.Enum.gender;
import com.healthmanagement.hospitalmanagement.Enum.patientstatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "patient")
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String patientcode;

    @Column(nullable = false, length = 50)
    private String firstname;

    @Column(nullable = false, length = 50)
    private String lastname;

    @Column(nullable = false, length = 3)
    private String age;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private gender gender;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(nullable = false, unique = true)
    private Long aadhar;

    @Column(nullable = false, unique = true)
    private Long mobile;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private bloodgroup bloodgroup;

    @Column(nullable = false, length = 255)
    private String address;

    @Column(nullable = false, length = 10)
    private String emergencycontact;

    @Column(nullable = false, length = 10)
    private String admitdate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private patientstatus status;

    @OneToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(
            name = "user_id",
            unique = true,
            nullable = true,
            foreignKey = @ForeignKey(name = "fk_patient_user")
    )
    private User user;
}