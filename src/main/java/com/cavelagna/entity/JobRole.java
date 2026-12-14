package com.cavelagna.entity;

import com.cavelagna.exception.InvalidArgumentException;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

@AllArgsConstructor
@Getter
public enum JobRole {

    INTERN_BACKEND_DEVELOPER(1, "Intern Back-End Developer", "Back-End", "Intern"),
    JUNIOR_BACKEND_DEVELOPER(2, "Junior Back-End Developer", "Back-End", "Junior"),
    MID_BACKEND_DEVELOPER(3, "Mid-Level Back-End Developer", "Back-End", "Mid-Level"),
    SENIOR_BACKEND_DEVELOPER(4, "Senior Back-End Developer", "Back-End", "Senior"),
    INTERN_FRONTEND_DEVELOPER(5, "Intern Front-End Developer", "Front-End", "Intern"),
    JUNIOR_FRONTEND_DEVELOPER(6, "Junior Front-End Developer", "Front-End", "Junior"),
    MID_FRONTEND_DEVELOPER(7, "Mid-Level Front-End Developer", "Front-End", "Mid-Level"),
    SENIOR_FRONTEND_DEVELOPER(8, "Senior Front-End Developer", "Front-End", "Senior"),
    JUNIOR_FULLSTACK_DEVELOPER(9, "Junior Full Stack Developer", "Full Stack", "Junior"),
    MID_FULLSTACK_DEVELOPER(10, "Mid-Level Full Stack Developer", "Full Stack", "Mid-Level"),
    SENIOR_FULLSTACK_DEVELOPER(11, "Senior Full Stack Developer", "Full Stack", "Senior"),
    SOFTWARE_ENGINEER(12, "Software Engineer", "Software Engineering", "Mid-Level"),
    SENIOR_SOFTWARE_ENGINEER(13, "Senior Software Engineer", "Software Engineering", "Senior"),
    STAFF_ENGINEER(14, "Staff Software Engineer", "Software Engineering", "Staff"),
    SOFTWARE_ARCHITECT(15, "Software Architect", "Architecture", "Specialist"),
    TECH_LEAD(16, "Tech Lead", "Leadership", "Lead"),
    ENGINEERING_MANAGER(17, "Engineering Manager", "Management", "Manager"),
    DEVOPS_ENGINEER(18, "DevOps Engineer", "Infrastructure", "Mid-Level"),
    CLOUD_AWS_ENGINEER(19, "Cloud AWS Engineer", "Cloud", "Mid-Level"),
    DATA_ENGINEER(20, "Data Engineer", "Data", "Mid-Level"),
    QA_ENGINEER(21, "QA Engineer", "Quality Assurance", "Mid-Level"),
    SECURITY_ENGINEER(22, "Information Security Engineer", "Security", "Mid-Level"),
    IT_SUPPORT_ANALYST(23, "IT Support Analyst", "Support", "Junior");

    private final int code;
    private final String description;
    private final String department;
    private final String seniority;

    public static JobRole fromCode(int code) {
        return Arrays.stream(JobRole.values())
                .filter(role -> role.getCode() == code)
                .findFirst()
                .orElseThrow(() -> new InvalidArgumentException("Invalid job code: " + code));
    }
}