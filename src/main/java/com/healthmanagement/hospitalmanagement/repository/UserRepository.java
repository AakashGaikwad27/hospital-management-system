package com.healthmanagement.hospitalmanagement.repository;

import com.healthmanagement.hospitalmanagement.Enum.role;
import com.healthmanagement.hospitalmanagement.Enum.userstatus;
import com.healthmanagement.hospitalmanagement.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);

    Optional<User> findByMobile(String mobile);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByMobile(String mobile);

    boolean existsByRole(role role);

    List<User> findByRole(role role);

    List<User> findByStatus(userstatus status);

    List<User> findByRoleAndStatus(role role, userstatus status);

    long countByRole(role role);

    long countByStatus(userstatus status);

    long countByEmailverifiedTrue();

    long countByEmailverifiedFalse();
}