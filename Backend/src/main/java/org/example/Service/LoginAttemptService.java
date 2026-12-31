package org.example.Service;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LoginAttemptService {
    private static final int MAX_FAILURES = 5;
    private static final Duration BLOCK_DURATION = Duration.ofMinutes(15);
    private record Failures(int count, Instant lastFailure){}
    private final Map<String, Failures> failuresByEmail = new ConcurrentHashMap<>();


    public boolean isBlocked(String email, Instant now) {
        Failures failures = failuresByEmail.get(normalize(email));
        return failures != null && failures.count() >= MAX_FAILURES && !isExpired(failures, now);
    }

    public void loginFailed(String email, Instant now) {
        failuresByEmail.values().removeIf(failures -> isExpired(failures, now)); // ne garde pas les vieux échecs en mémoire
        Failures previous = failuresByEmail.get(normalize(email));
        int count = previous == null ? 1 : previous.count() + 1;
        failuresByEmail.put(normalize(email), new Failures(count, now));
    }

    // Le bon mot de passe a été donné : on oublie les échecs précédents
    public void loginSucceeded(String email) {
        failuresByEmail.remove(normalize(email));
    }

    private boolean isExpired(Failures failures, Instant now) {
        return failures.lastFailure().plus(BLOCK_DURATION).isBefore(now);
    }

    // Jean@Mail.com et jean@mail.com sont le même compte
    private String normalize(String email) {
        return email == null ? "" : email.strip().toLowerCase();
    }

}
