package org.example.Service;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginAttemptServiceTest {

    private final LoginAttemptService service = new LoginAttemptService();
    private final Instant now = Instant.parse("2027-01-10T15:00:00Z");

    private void fail(String email, int times) {
        for (int i = 0; i < times; i++) {
            service.loginFailed(email, now);
        }
    }

    @Test
    void fourFailures_isNotBlocked() {
        fail("jean@mail.com", 4);

        assertFalse(service.isBlocked("jean@mail.com", now));
    }

    @Test
    void fiveFailures_isBlocked() {
        fail("jean@mail.com", 5);

        assertTrue(service.isBlocked("jean@mail.com", now));
        assertTrue(service.isBlocked(" JEAN@mail.com ", now)); // le même compte, écrit autrement
        assertFalse(service.isBlocked("marie@mail.com", now)); // les autres ne sont pas touchés
    }

    @Test
    void after15Minutes_isNotBlockedAnymore() {
        fail("jean@mail.com", 5);

        assertTrue(service.isBlocked("jean@mail.com", now.plus(Duration.ofMinutes(14))));
        assertFalse(service.isBlocked("jean@mail.com", now.plus(Duration.ofMinutes(16))));
    }

    @Test
    void success_resetsTheCount() {
        fail("jean@mail.com", 4);
        service.loginSucceeded("jean@mail.com");
        fail("jean@mail.com", 1);

        assertFalse(service.isBlocked("jean@mail.com", now));
    }
}
