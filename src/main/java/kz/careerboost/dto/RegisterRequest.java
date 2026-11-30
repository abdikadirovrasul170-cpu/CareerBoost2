package kz.careerboost.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import kz.careerboost.model.Role;

public record RegisterRequest(
    @Email @NotBlank String email,
    @Size(min=8) String password,
    Role role
) {}
