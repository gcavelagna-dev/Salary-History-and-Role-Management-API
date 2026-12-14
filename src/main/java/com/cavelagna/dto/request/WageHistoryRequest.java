package com.cavelagna.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record WageHistoryRequest(
        @Schema(description = "Raise percentage (e.g., 15.00 for 15%)", example = "15.00")
        @NotNull(message = "Percentage is required.")
        @Positive(message = "Percentage must be greater than zero.")
        BigDecimal percentage,

        @Schema(description = "Reason for the wage raise", example = "Promotion to Mid-Level Back-End Developer")
        @NotBlank(message = "Reason is required.")
        @Size(max = 150, message = "Reason must have at most 150 characters.")
        String reason,

        @Schema(description = "Person or identifier who applied the raise", example = "Lucas Ferreira (Tech Lead)")
        @NotBlank(message = "Applied by is required.")
        @Size(max = 120, message = "Applied by must have at most 120 characters.")
        String appliedBy
) {
}
