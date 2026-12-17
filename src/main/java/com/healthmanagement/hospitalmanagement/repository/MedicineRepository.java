package com.healthmanagement.hospitalmanagement.repository;

import com.healthmanagement.hospitalmanagement.entity.*;
import com.healthmanagement.hospitalmanagement.Enum.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import jakarta.persistence.LockModeType;
import java.util.*;
public interface MedicineRepository extends JpaRepository<Medicine,Long> {
    Optional<Medicine> findByCodeIgnoreCase(String code);
    Page<Medicine> findByActiveTrue(Pageable pageable);
    Page<Medicine> findByActiveTrueAndNameContainingIgnoreCase(String name, Pageable pageable);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from Medicine m where m.id=:id")
    Optional<Medicine> findByIdForUpdate(@Param("id") Long id);
}
