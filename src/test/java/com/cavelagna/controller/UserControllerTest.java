package com.cavelagna.controller;

import com.cavelagna.entity.JobRole;
import com.cavelagna.entity.User;
import com.cavelagna.exception.InvalidArgumentException;
import com.cavelagna.exception.ResourceNotFoundException;
import com.cavelagna.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static com.cavelagna.entity.JobRole.DEVOPS_ENGINEER;
import static com.cavelagna.entity.JobRole.JUNIOR_BACKEND_DEVELOPER;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private UserService userService;

    @Test
    void shouldReturn200WhenChangingJobRole() throws Exception {
        User updatedUser = new User(
                new BigDecimal("2000.00"),
                "Giovanni",
                "giovanni@email.com",
                DEVOPS_ENGINEER
        );
        when(userService.changeJobRole(1L, DEVOPS_ENGINEER)).thenReturn(updatedUser);

        String body = """
                {
                    "newJobRole": "DEVOPS_ENGINEER"
                }
                """;

        mockMvc.perform(patch("/api/users/1/job-role").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jobRole").value("DEVOPS_ENGINEER"));
    }

    @Test
    void shouldReturn404WhenUserDoesNotExist() throws Exception {
        when(userService.changeJobRole(99L, JobRole.DEVOPS_ENGINEER))
                .thenThrow(new ResourceNotFoundException("User not found."));

        String body = """
                {
                  "newJobRole": "DEVOPS_ENGINEER"
                }
                """;

        mockMvc.perform(patch("/api/users/99/job-role")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body)).andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn400WhenJobRoleIsSameAsCurrent() throws Exception {
        when(userService.changeJobRole(1L, JUNIOR_BACKEND_DEVELOPER))
                .thenThrow(new InvalidArgumentException("New job role must be different from the current job role."));

        String body = """
                {
                  "newJobRole": "JUNIOR_BACKEND_DEVELOPER"
                }
                """;

        mockMvc.perform(patch("/api/users/1/job-role")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body)).andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn400WhenPathIdIsNotPositive() throws Exception {
        mockMvc.perform(get("/api/users/0")).andExpect(status().isBadRequest());
    }
}
