package com.cavelagna.dto.request;

import com.cavelagna.entity.JobRole;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record UserRequest(
        @Schema(description = "Full name of the user.", example = "Ana Clara")
        @NotBlank(message = "Name is required.")
        String name,

        @Schema(description = "Unique email address.", example = "ana.clara@email.com")
        @NotBlank(message = "Email is required.")
        @Email(message = "Email must be valid.")
        String email,

        @Schema(description = "Current salary.", example = "3500.00")
        @Positive(message = "Wage must be greater than zero.")
        @NotNull(message = "Wage is required.")
        BigDecimal wage,

        @Schema(description = "Job role of the user.", example = "JUNIOR_BACKEND_DEVELOPER")
        @NotNull(message = "Job role is required.")
        JobRole jobRole

) {
}
