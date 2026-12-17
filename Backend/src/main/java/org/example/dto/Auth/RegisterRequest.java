package org.example.dto.Auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Pas de champ "role" : c'est le backend qui le décide, jamais le visiteur
public record RegisterRequest(
        @NotBlank @Size(max = 50) String username,
        @NotBlank @Email @Size(max = 100) String email,
        @NotBlank @Size(min = 8, max = 72) String password // BCrypt ignore ce qui dépasse 72 octets
) {
}
