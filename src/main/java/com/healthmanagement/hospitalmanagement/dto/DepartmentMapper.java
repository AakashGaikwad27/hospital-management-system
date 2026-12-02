package com.healthmanagement.hospitalmanagement.dto;

import com.healthmanagement.hospitalmanagement.entity.Department;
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
public interface DepartmentMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "doctors", ignore = true)
    @Mapping(target = "headDoctor", ignore = true)
    Department toEntity(DepartmentRequest request);

    @Mapping(target = "headDoctorId", source = "headDoctor.id")
    @Mapping(target = "headDoctorCode", source = "headDoctor.doctorcode")
    @Mapping(
            target = "headDoctorName",
            expression = "java(getHeadDoctorName(department.getHeadDoctor()))"
    )
    DepartmentResponse toResponse(Department department);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "doctors", ignore = true)
    @Mapping(target = "headDoctor", ignore = true)
    void updateDepartmentFromRequest(
            DepartmentRequest request,
            @MappingTarget Department department
    );

    default String getHeadDoctorName(Doctor doctor) {

        if (doctor == null) {
            return null;
        }

        return doctor.getFirstname() + " " + doctor.getLastname();
    }
}