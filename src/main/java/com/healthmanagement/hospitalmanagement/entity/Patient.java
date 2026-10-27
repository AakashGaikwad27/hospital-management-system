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
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class Patient {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)


    private Long id;
    @Column(nullable = false,unique = true)
    private String patientcode;
    @Column(nullable = false)
    private String firstname;
    @Column(nullable = false)
    private String lastname;
    @Column(nullable = false,length = 20)
    private String age;
    @Enumerated(EnumType.STRING)
    private gender gender;
    @Column(nullable = false,unique = true)
    private String email;
    @Column(nullable = false,unique = true)
    private Long aadhar;
    @Column(nullable = false,unique = true)
    private Long  mobile;
    @Enumerated(EnumType.STRING)
    private bloodgroup bloodgroup;
    @Column(nullable = true)
    private String address;
    @Column(nullable = false)
    private String emergencycontact;
    @Column(nullable = false)
    private String admitdate;
    @Enumerated(EnumType.STRING)
    private patientstatus status;


}
