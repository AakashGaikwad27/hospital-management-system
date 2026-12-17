package com.healthmanagement.hospitalmanagement.security;

import com.healthmanagement.hospitalmanagement.Enum.userstatus;
import com.healthmanagement.hospitalmanagement.entity.User;
import com.healthmanagement.hospitalmanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        User user = userRepository.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found"));

        boolean enabled =
                user.getStatus() == userstatus.ACTIVE
                        && user.isEmailverified();

        boolean accountNonLocked =
                user.getStatus() != userstatus.LOCKED
                        && (user.getLockuntil() == null
                        || !user.getLockuntil().isAfter(LocalDateTime.now()));

        UserDetails details = org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .roles(user.getRole().name())
                .disabled(!enabled)
                .accountLocked(!accountNonLocked)
                .accountExpired(false)
                .credentialsExpired(false)
                .build();

        return new VersionedUserDetails(details, user.getId(), user.getTokenversion());
    }
}