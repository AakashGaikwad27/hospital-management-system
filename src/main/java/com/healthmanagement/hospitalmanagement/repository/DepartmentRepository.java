package com.healthmanagement.hospitalmanagement.repository;

import com.healthmanagement.hospitalmanagement.Enum.departmentstatus;
import com.healthmanagement.hospitalmanagement.entity.Department;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long> {

    Optional<Department> findByDepartmentcodeIgnoreCase(String departmentcode);

    Optional<Department> findByDepartmentnameIgnoreCase(String departmentname);

    Optional<Department> findByEmailIgnoreCase(String email);

    List<Department> findByDepartmentnameContainingIgnoreCase(
            String departmentname
    );

    List<Department> findByStatus(departmentstatus status);

    List<Department> findByLocationContainingIgnoreCase(String location);

    List<Department> findAllByOrderByDepartmentnameAsc();

    long countByStatus(departmentstatus status);

    Optional<Department> findByHeadDoctor_Id(Long doctorId);

    List<Department> findByHeadDoctorIsNull();

    List<Department> findByHeadDoctorIsNotNull();

    long countByHeadDoctorIsNull();

    long countByHeadDoctorIsNotNull();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM Department d WHERE d.id = :id")
    Optional<Department> findByIdForUpdate(@Param("id") Long id);
}