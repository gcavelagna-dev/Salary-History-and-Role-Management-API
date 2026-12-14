package com.cavelagna.entity;

import jakarta.persistence.*;
import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "wage_history")
@Getter
public class WageHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_wage_history_user"))
    private User user;

    @Column(name = "previous_wage", nullable = false, precision = 10, scale = 2)
    private BigDecimal previousWage;

    @Column(name = "new_wage", nullable = false, precision = 10, scale = 2)
    private BigDecimal newWage;

    @Column(name = "increase_percentage", nullable = false, precision = 6, scale = 2)
    private BigDecimal increasePercentage;

    @Column(name = "reason", nullable = false, length = 150)
    private String reason;

    @Column(name = "applied_by", nullable = false, length = 120)
    private String appliedBy;

    @Column(name = "applied_at", nullable = false, updatable = false)
    private Instant appliedAt;

    protected WageHistory(){}

    public WageHistory(User user, BigDecimal previousWage, BigDecimal newWage, BigDecimal increasePercentage, String reason, String appliedBy, Instant appliedAt){
        this.user = requireUser(user);
        this.previousWage = requireNonNegativeMoney(previousWage, "Previous wage");
        this.newWage = requirePositiveMoney(newWage, "New Wage");
        this.increasePercentage = requirePercentage(increasePercentage);
        this.reason = requireNonBlankText(reason, "Reason");
        this.appliedBy = requireNonBlankText(appliedBy, "Applied by");
        this.appliedAt = Objects.requireNonNull(appliedAt, "Applied at is required.");
    }

    public static WageHistory recordRaise(User user, BigDecimal previousWage, BigDecimal newWage, BigDecimal increasePercentage, String reason, String appliedBy){
        return new WageHistory(user, previousWage, newWage, increasePercentage, reason, appliedBy, Instant.now());
    }

    private static User requireUser(User user){
        if (user == null){
            throw new IllegalArgumentException("User is required.");
        }
        return user;
    }

    private static BigDecimal requireNonNegativeMoney(BigDecimal value, String fieldName){
        if (value == null || value.compareTo(BigDecimal.ZERO) < 0){
            throw new IllegalArgumentException(fieldName + "cannot be negative.");
        }
        return value.setScale(2, RoundingMode.HALF_EVEN);
    }

    private static BigDecimal requirePositiveMoney(BigDecimal value, String fieldName){
        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0){
            throw new IllegalArgumentException(fieldName + " must be greater than zero.");
        }
        return value.setScale(2, RoundingMode.HALF_EVEN);
    }

    private static BigDecimal requirePercentage(BigDecimal percentage){
        if (percentage == null || percentage.compareTo(BigDecimal.ZERO) <= 0){
            throw new IllegalArgumentException("Increase percentage must be greater than zero.");
        }
        return percentage.setScale(2, RoundingMode.HALF_UP);
    }

    private static String requireNonBlankText(String text, String fieldName){
        if (text == null || text.isBlank()){
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        return text.trim();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WageHistory that = (WageHistory) o;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
