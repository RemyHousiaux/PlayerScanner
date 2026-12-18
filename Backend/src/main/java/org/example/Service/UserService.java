package org.example.Service;

import jakarta.transaction.Transactional;
import org.example.Enums.UserRole;
import org.example.Exception.ConflictException;
import org.example.dto.Auth.RegisterRequest;
import org.example.model.User;
import org.example.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void registerCoach(RegisterRequest request) {
        // Le nom peut être partagé ; l'email doit être unique, car il sert à se connecter
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ConflictException("Un compte existe déjà avec cet email.");
        }

        String passwordHash = passwordEncoder.encode(request.password());
        userRepository.save(new User(request.username().strip(), request.email().toLowerCase(Locale.ROOT), UserRole.COACH, passwordHash));
    }
}
