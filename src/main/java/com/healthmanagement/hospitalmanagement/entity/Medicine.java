package com.healthmanagement.hospitalmanagement.entity;

import com.healthmanagement.hospitalmanagement.Enum.*;
import jakarta.persistence.*;
import lombok.*;
import java.time.*;
import java.util.*;
@Entity
@Table(name="medicines")
@Getter @Setter @NoArgsConstructor
public class Medicine {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false,unique=true,length=40) private String code;
    @Column(nullable=false,length=150) private String name;
    @Column(name="generic_name",nullable=false,length=150) private String genericName;
    @Column(nullable=false,length=80) private String strength;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private MedicineForm form;
    @Column(nullable=false) private boolean active=true;
    @Column(name="created_at",nullable=false,updatable=false) private LocalDateTime createdAt;
    @Column(name="updated_at",nullable=false) private LocalDateTime updatedAt;
    @Version @Column(nullable=false) private long version;
    @PrePersist void create(){ createdAt=LocalDateTime.now(ZoneId.of("Asia/Kolkata")); updatedAt=createdAt; }
    @PreUpdate void update(){ updatedAt=LocalDateTime.now(ZoneId.of("Asia/Kolkata")); }
}
