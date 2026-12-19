package com.healthmanagement.hospitalmanagement.service;

import com.healthmanagement.hospitalmanagement.Enum.role;
import com.healthmanagement.hospitalmanagement.entity.User;
import com.healthmanagement.hospitalmanagement.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BillingAuthorizationService {
    private final UserRepository users;
    public BillingAuthorizationService(UserRepository users) { this.users=users; }
    @Transactional(readOnly=true)
    public User requireBillingStaff(Long userId) {
        User user=users.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        if(user.getRole()!=role.ADMIN && user.getRole()!=role.RECEPTIONIST) throw new SecurityException("Billing staff access required");
        return user;
    }
    @Transactional(readOnly=true)
    public User requireAdministrator(Long userId) {
        User user=users.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        if(user.getRole()!=role.ADMIN) throw new SecurityException("Administrator access required");
        return user;
    }
}
