package com.healthmanagement.hospitalmanagement.service;
import org.junit.jupiter.api.Test;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
class LoginRateLimitServiceTest {
    @Test void blocksExcessRequests() { var limiter=new LoginRateLimitService(); for(int i=0;i<30;i++) assertTrue(limiter.allowRequest("source")); assertFalse(limiter.allowRequest("source")); assertTrue(limiter.allowRequest("other")); }
    @Test void rejectsMissingSource() { assertFalse(new LoginRateLimitService().allowRequest(null)); }
    @Test void windowExpires() {
        var clock=new Clock() {
            Instant now=Instant.EPOCH;
            public ZoneId getZone(){return ZoneOffset.UTC;}
            public Clock withZone(ZoneId zone){return this;}
            public Instant instant(){return now;}
        };
        var limiter=new LoginRateLimitService(clock);
        for(int i=0;i<30;i++) assertTrue(limiter.allowRequest("source"));
        assertFalse(limiter.allowRequest("source"));
        clock.now=clock.now.plusSeconds(60);
        assertTrue(limiter.allowRequest("source"));
    }
}
