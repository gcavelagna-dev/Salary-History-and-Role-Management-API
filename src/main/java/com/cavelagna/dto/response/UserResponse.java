package com.cavelagna.dto.response;

import com.cavelagna.entity.JobRole;
import com.cavelagna.entity.User;

import java.math.BigDecimal;

public record UserResponse(
        Long id,
        BigDecimal wage,
        String name,
        String email,
        JobRole jobRole
) {
    public static UserResponse from(User user){
        if (user == null){
            return null;
        }
        return new UserResponse(
                user.getId(),
                user.getWage(),
                user.getName(),
                user.getEmail(),
                user.getJobRole()
        );
    }
}
