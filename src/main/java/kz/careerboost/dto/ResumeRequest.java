
package kz.careerboost.dto;

import jakarta.validation.constraints.NotBlank;

public record ResumeRequest(
        @NotBlank String title,
        String fullName,
        String email,
        String summary,
        String skills
) {}
