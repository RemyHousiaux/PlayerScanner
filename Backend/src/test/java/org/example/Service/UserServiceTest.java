package org.example.Service;

import org.example.Enums.UserRole;
import org.example.Exception.ConflictException;
import org.example.dto.Auth.RegisterRequest;
import org.example.model.User;
import org.example.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private final RegisterRequest request = new RegisterRequest("Marie Dupont", "Marie@example.com", "motdepasse");

    @Test
    void registerCoach_newUser_savesCoachWithHashedPassword() {
        when(passwordEncoder.encode("motdepasse")).thenReturn("hash");

        userService.registerCoach(request);

        // Le captor récupère l'objet passé à save() pour pouvoir l'examiner
        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(saved.capture());
        assertEquals("Marie Dupont", saved.getValue().getUsername());
        assertEquals("marie@example.com", saved.getValue().getEmail());
        assertEquals("hash", saved.getValue().getPasswordHash());
        assertEquals(UserRole.COACH, saved.getValue().getRole());
    }

    @Test
    void registerCoach_emailTaken_throwsConflict() {
        when(userRepository.existsByEmailIgnoreCase("Marie@example.com")).thenReturn(true);

        assertThrows(ConflictException.class, () -> userService.registerCoach(request));

        verify(userRepository, never()).save(any());
    }
}
