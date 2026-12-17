package com.healthmanagement.hospitalmanagement.dto;

import com.healthmanagement.hospitalmanagement.entity.Doctor;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        builder = @Builder(disableBuilder = true),
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface DoctorMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "department", ignore = true)
    @Mapping(target = "user", ignore = true)
    Doctor toEntity(DoctorRequest request);

    @Mapping(target = "departmentId", source = "department.id")
    @Mapping(target = "departmentName", source = "department.departmentname")
    @Mapping(target = "userId", source = "user.id")
    @Mapping(
            target = "accountLinked",
            expression = "java(doctor.getUser() != null)"
    )
    DoctorResponse toResponse(Doctor doctor);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "department", ignore = true)
    @Mapping(target = "user", ignore = true)
    void updateDoctorFromRequest(
            DoctorRequest request,
            @MappingTarget Doctor doctor
    );
}