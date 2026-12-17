package org.example.config;

import org.example.model.User;
import org.example.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class CoachPasswordInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String password;

    public CoachPasswordInitializer(UserRepository userRepository,
                                    PasswordEncoder passwordEncoder,
                                    @Value("${app.coach.email}") String email,
                                    @Value("${app.coach.password}") String password) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(String... args) {
        if (password.isBlank()) {
            return; // aucun mot de passe fourni : on ne touche à rien
        }
        User coach = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalStateException("Coach not found: " + email));

        coach.setPasswordHash(passwordEncoder.encode(password));
        userRepository.save(coach);
    }
}
