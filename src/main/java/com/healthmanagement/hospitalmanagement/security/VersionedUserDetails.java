package com.healthmanagement.hospitalmanagement.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.Collection;

public final class VersionedUserDetails implements UserDetails, CredentialsContainer {
    private final UserDetails delegate;
    private final Long userId;
    private final long tokenVersion;

    public VersionedUserDetails(UserDetails delegate, Long userId, long tokenVersion) {
        this.delegate = delegate;
        this.userId = userId;
        this.tokenVersion = tokenVersion;
    }

    public Long getUserId() { return userId; }
    public long getTokenVersion() { return tokenVersion; }
    public Collection<? extends GrantedAuthority> getAuthorities() { return delegate.getAuthorities(); }
    public String getPassword() { return delegate.getPassword(); }
    public String getUsername() { return delegate.getUsername(); }
    public boolean isAccountNonExpired() { return delegate.isAccountNonExpired(); }
    public boolean isAccountNonLocked() { return delegate.isAccountNonLocked(); }
    public boolean isCredentialsNonExpired() { return delegate.isCredentialsNonExpired(); }
    public boolean isEnabled() { return delegate.isEnabled(); }
    public void eraseCredentials() {
        if (delegate instanceof CredentialsContainer credentials) credentials.eraseCredentials();
    }
}
