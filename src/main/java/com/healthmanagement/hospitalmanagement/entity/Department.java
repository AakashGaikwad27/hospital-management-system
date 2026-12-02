package com.healthmanagement.hospitalmanagement.entity;

import com.healthmanagement.hospitalmanagement.Enum.departmentstatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "department")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String departmentcode;

    @Column(nullable = false, unique = true, length = 100)
    private String departmentname;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false, length = 150)
    private String location;

    @Column(nullable = false, length = 15)
    private String contactnumber;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(nullable = false)
    private LocalDate establisheddate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private departmentstatus status;

    @OneToMany(mappedBy = "department", fetch = FetchType.LAZY)
    private List<Doctor> doctors = new ArrayList<>();

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "head_doctor_id", unique = true)
    private Doctor headDoctor;
}