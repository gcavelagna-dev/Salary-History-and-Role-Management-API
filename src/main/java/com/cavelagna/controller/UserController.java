package com.cavelagna.controller;

import com.cavelagna.entity.JobRole;

import java.util.List;
import java.util.Map;

import com.cavelagna.dto.request.JobRoleChangeRequest;
import com.cavelagna.dto.request.UserRequest;
import com.cavelagna.dto.request.WageHistoryRequest;
import com.cavelagna.dto.response.UserResponse;
import com.cavelagna.dto.response.WageHistoryResponse;
import com.cavelagna.entity.User;
import com.cavelagna.entity.WageHistory;
import com.cavelagna.service.UserService;
import com.cavelagna.util.TextUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@Tag(name = "Users", description = "Endpoints for user management, search, pagination, and wage raises.")
@Validated
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "Create a new user", description = "Creates a user with normalized email and returns HTTP 201 with the Location header.")
    @ApiResponse(responseCode = "201", description = "User created successfully.")
    @ApiResponse(responseCode = "400", description = "Invalid input or validation error.")
    @ApiResponse(responseCode = "409", description = "Email already in use.")
    @PostMapping
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody UserRequest userRequest) {
        User created = userService.createUser(toEntity(userRequest));

        URI location = ServletUriComponentsBuilder.
                fromCurrentRequest().path("/{id}").buildAndExpand(created.getId()).toUri();

        return ResponseEntity.created(location).body(UserResponse.from(created));
    }

    @Operation(summary = "List users with pagination and optional search", description = "Returns a paginated list of users, optionally filtered by search term.")
    @ApiResponse(responseCode = "200", description = "Users page retrieved successfully.")
    @GetMapping
    public ResponseEntity<Page<UserResponse>> getUsers(
            @Parameter(description = "Optional filter by name or email", example = "Giovanni")
            @RequestParam(required = false) String search,
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        Page<UserResponse> page = userService.findUsers(search, pageable).map(UserResponse::from);
        return ResponseEntity.ok(page);

    }

    @Operation(summary = "Get user by ID", description =
            "Returns a single user by its ID or HTTP 404 if not found.")
    @ApiResponse(responseCode = "200", description = "User found.")
    @ApiResponse(responseCode = "400", description = "Invalid ID parameter.")
    @ApiResponse(responseCode = "404", description = "User not found.")
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable @Positive Long id) {
        return ResponseEntity.ok(UserResponse.from(userService.findUserById(id)));
    }

    @Operation(summary = "Group users by job role", description =
            "Returns users grouped by their current job role.")
    @GetMapping("/grouped-by-role")
    public ResponseEntity<Map<JobRole, List<UserResponse>>> groupUsersByRole() {
        Map<JobRole, List<UserResponse>> groupedUsers = userService.groupUsersByRole();
        return ResponseEntity.ok(groupedUsers);
    }

    @Operation(summary = "Get wage history by user ID", description =
            "Returns a paginated wage adjustment history for a given user ordered by most recent.")
    @ApiResponse(responseCode = "200", description = "Wage history retrieved successfully.")
    @ApiResponse(responseCode = "400", description = "Invalid user ID.")
    @ApiResponse(responseCode = "404", description = "User not found.")
    @GetMapping("/{id}/wage-history")
    public ResponseEntity<Page<WageHistoryResponse>> getWageHistoryByUserId(
            @PathVariable @Positive Long id,
            @PageableDefault(size = 10, sort = "appliedAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        Page<WageHistoryResponse> page = userService.findWageHistoryByUserId(id, pageable)
                .map(WageHistoryResponse::from);
        return ResponseEntity.ok(page);
    }


    @Operation(summary = "Update user by ID", description =
            "Updates name, email, and wage of an existing user.")
    @ApiResponse(responseCode = "200", description = "User updated successfully.")
    @ApiResponse(responseCode = "400", description = "Invalid input, validation error, or invalid ID.")
    @ApiResponse(responseCode = "404", description = "User not found.")
    @ApiResponse(responseCode = "409", description = "Email already in use.")
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(@PathVariable @Positive Long id, @Valid @RequestBody UserRequest userRequest) {
        User updated = userService.updateUser(id, toEntity(userRequest));
        return ResponseEntity.ok(UserResponse.from(updated));
    }

    @Operation(
            summary = "Apply percentage wage raise and record history", description =
            "Increases the user's wage by a positive percentage and persists a WageHistory entry.")
    @ApiResponse(responseCode = "200", description = "Wage updated and history recorded successfully.")
    @ApiResponse(responseCode = "400", description = "Invalid input, percentage, or ID.")
    @ApiResponse(responseCode = "404", description = "User not found.")
    @PutMapping("/{id}/wage-raise")
    public ResponseEntity<WageHistoryResponse> applyWageRaise(@PathVariable @Positive Long id, @Valid @RequestBody WageHistoryRequest request) {
        WageHistory history = userService.applyWageRaise(id, request);
        return ResponseEntity.ok(WageHistoryResponse.from(history));
    }

    @Operation(
            summary = "Change user job role",
            description = "Updates the user's job role to a different role without modifying the current wage."
    )
    @ApiResponse(responseCode = "200", description = "Job role updated successfully.")
    @ApiResponse(responseCode = "400", description = "Invalid input, ID, or same job role.")
    @ApiResponse(responseCode = "404", description = "User not found.")
    @PatchMapping("/{id}/job-role")
    public ResponseEntity<UserResponse> changeJobRole(@PathVariable @Positive Long id, @Valid @RequestBody JobRoleChangeRequest request) {
        User updated = userService.changeJobRole(id, request.newJobRole());
        return ResponseEntity.ok(UserResponse.from(updated));
    }

    @Operation(
            summary = "Delete user by ID", description =
            "Deletes a user by ID and returns HTTP 204 No Content.")
    @ApiResponse(responseCode = "204", description = "User deleted successfully.")
    @ApiResponse(responseCode = "404", description = "User not found.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable @Positive Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    private User toEntity(UserRequest userRequest) {
        String cleanName = userRequest.name() == null ? null : userRequest.name().trim();
        String normalizedEmail = TextUtil.normalizeEmail(userRequest.email());
        return new User(userRequest.wage(), cleanName, normalizedEmail, userRequest.jobRole());
    }

}
