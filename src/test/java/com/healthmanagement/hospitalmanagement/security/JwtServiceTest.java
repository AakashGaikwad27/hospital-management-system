package com.healthmanagement.hospitalmanagement.security;
import org.junit.jupiter.api.*;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.security.core.userdetails.User;
import java.util.Base64;
import static org.junit.jupiter.api.Assertions.*;
class JwtServiceTest {
    JwtService jwt;
    @BeforeEach void setup() {
        jwt = new JwtService();
        ReflectionTestUtils.setField(jwt,"secretKey",Base64.getEncoder().encodeToString(new byte[32]));
        ReflectionTestUtils.setField(jwt,"jwtExpiration",3600000L);
        jwt.validateConfiguration();
    }
    VersionedUserDetails principal(long id,long version,boolean locked) {
        return new VersionedUserDetails(User.withUsername("demo@example.com").password("test").roles("PATIENT").accountLocked(locked).build(),id,version);
    }
    @Test void validToken() { var p=principal(1,0,false); assertTrue(jwt.isTokenValid(jwt.generateToken(p),p)); }
    @Test void staleVersion() { assertFalse(jwt.isTokenValid(jwt.generateToken(principal(1,0,false)),principal(1,1,false))); }
    @Test void wrongUser() { assertFalse(jwt.isTokenValid(jwt.generateToken(principal(1,0,false)),principal(2,0,false))); }
    @Test void lockedUser() { assertFalse(jwt.isTokenValid(jwt.generateToken(principal(1,0,false)),principal(1,0,true))); }
    @Test void malformedToken() { assertFalse(jwt.isTokenValid("invalid",principal(1,0,false))); }
    @Test void weakSecret() { ReflectionTestUtils.setField(jwt,"secretKey","YWJj"); assertThrows(RuntimeException.class,jwt::validateConfiguration); }
    @Test void invalidExpiration() { ReflectionTestUtils.setField(jwt,"jwtExpiration",0L); assertThrows(IllegalStateException.class,jwt::validateConfiguration); }
}
