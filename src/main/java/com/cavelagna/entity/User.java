package com.cavelagna.entity;

import com.cavelagna.exception.InvalidArgumentException;
import com.cavelagna.util.TextUtil;
import jakarta.persistence.*;
import lombok.Getter;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Objects;
import java.util.UUID;

import static java.math.MathContext.*;

@Entity
@Table(name = "users",
        uniqueConstraints = @UniqueConstraint(name = "uk_users_email", columnNames = "email"))
@Getter
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Transient
    private final UUID entityKey = UUID.randomUUID();

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal wage;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(name = "job_role", nullable = false, length = 50)
    private JobRole jobRole;

    protected User() {
    }

    public User(BigDecimal wage, String name, String email, JobRole jobRole) {
        setWage(wage);
        setName(name);
        setEmail(email);
        setJobRole(jobRole);
    }

    public int compareWageTo(User other) {
        Objects.requireNonNull(other, "Target user cannot be null");
        if (this.wage == null && other.wage == null) {
            return 0;
        }
        if (this.wage == null) {
            return -1;
        }
        if (other.wage == null) {
            return 1;
        }
        return this.wage.compareTo(other.wage);
    }

    public void setJobRole(JobRole jobRole) {
        if (jobRole == null) {
            throw new InvalidArgumentException("Error: Job Role cannot be empty.");
        }
        this.jobRole = jobRole;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new InvalidArgumentException("Error: The name cannot be empty.");
        }
        if (TextUtil.hasOutSpaces(name)) {
            throw new InvalidArgumentException("Error: The name cannot have spaces at the beginning or at the end.");
        }
        this.name = name;
    }

    public void setEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new InvalidArgumentException("Error: The email cannot be empty.");
        }
        if (TextUtil.hasOutSpaces(email)) {
            throw new InvalidArgumentException("Error: The email cannot have spaces at the beginning or at the end.");
        }
        if (!email.matches("(?i)^[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,}$")) {
            throw new InvalidArgumentException("Error: Invalid email format.");
        }
        this.email = TextUtil.normalizeEmail(email);
    }

    public void setWage(BigDecimal wage) {
        if (wage == null || wage.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidArgumentException("Error: The salary cannot be negative.");
        }
        this.wage = wage.setScale(2, RoundingMode.HALF_EVEN);
    }

    public void increaseWage(BigDecimal percentage) {
        if (percentage == null || percentage.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidArgumentException("Error: Raise percentage must be greater than zero.");
        }

        BigDecimal currentWage = this.wage != null ? this.wage : BigDecimal.ZERO;
        BigDecimal rate = percentage.divide(BigDecimal.valueOf(100), DECIMAL128);
        BigDecimal multiplier = BigDecimal.ONE.add(rate);
        BigDecimal newWage = currentWage.multiply(multiplier).setScale(2, RoundingMode.HALF_UP);

        if (newWage.compareTo(currentWage) <= 0) {
            throw new InvalidArgumentException("Error: Wage increase percentage is too small to change the salary.");
        }

        this.wage = newWage;
    }

    public void changeJobRole(JobRole newJobRole) {
        if (newJobRole == null) {
            throw new InvalidArgumentException("Error: Job role cannot be null.");
        }
        if (newJobRole == this.jobRole) {
            throw new InvalidArgumentException("Error: New job role must be different from the current job role.");
        }
        this.jobRole = newJobRole;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        if (this.id != null && user.id != null) {
            return Objects.equals(this.id, user.id);
        }
        return Objects.equals(this.entityKey, user.entityKey);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(entityKey);
    }

}
