package com.cavelagna.dto.request;

import com.cavelagna.entity.JobRole;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record JobRoleChangeRequest(
        @Schema(description = "New job role to assign to the user", example = "DEVOPS_ENGINEER")
        @NotNull(message = "New job role is required.")
        JobRole newJobRole
) {
}
