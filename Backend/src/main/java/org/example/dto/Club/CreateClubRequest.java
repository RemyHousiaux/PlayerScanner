package org.example.dto.Club;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateClubRequest(@NotBlank @Size(max = 100) String name) {
}
