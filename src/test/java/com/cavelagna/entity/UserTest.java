package com.cavelagna.entity;

import com.cavelagna.exception.InvalidArgumentException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static com.cavelagna.entity.JobRole.DEVOPS_ENGINEER;
import static com.cavelagna.entity.JobRole.INTERN_BACKEND_DEVELOPER;
import static com.cavelagna.entity.JobRole.JUNIOR_BACKEND_DEVELOPER;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserTest {

    @Test
    void shouldCreateUserAndNormalizeEmailAndScaleWage() {
        User user = new User(
                new BigDecimal("2500.5"),
                "Giovanni",
                "GIOVANNI@EMAIL.COM",
                INTERN_BACKEND_DEVELOPER
        );

        assertEquals("Giovanni", user.getName());
        assertEquals("giovanni@email.com", user.getEmail());
        assertEquals(new BigDecimal("2500.50"), user.getWage());
        assertEquals(INTERN_BACKEND_DEVELOPER, user.getJobRole());
    }

    @Test
    void shouldAllowZeroWage() {
        User user = new User(
                BigDecimal.ZERO,
                "Giovanni",
                "giovanni@email.com",
                INTERN_BACKEND_DEVELOPER
        );

        assertEquals(new BigDecimal("0.00"), user.getWage());
    }

    @Test
    void shouldThrowInvalidArgumentExceptionWhenNameHasOuterSpaces() {
        assertThrows(
                InvalidArgumentException.class,
                () -> new User(
                        new BigDecimal("2500.00"),
                        " Giovanni ",
                        "giovanni@email.com",
                        INTERN_BACKEND_DEVELOPER
                )
        );
    }

    @Test
    void shouldThrowInvalidArgumentExceptionWhenEmailFormatIsInvalid() {
        assertThrows(
                InvalidArgumentException.class,
                () -> new User(
                        new BigDecimal("2500.00"),
                        "Giovanni",
                        "invalid-email",
                        INTERN_BACKEND_DEVELOPER
                )
        );
    }

    @Test
    void shouldThrowInvalidArgumentExceptionWhenWageIsNegative() {
        assertThrows(
                InvalidArgumentException.class,
                () -> new User(
                        new BigDecimal("-100.00"),
                        "Giovanni",
                        "giovanni@email.com",
                        INTERN_BACKEND_DEVELOPER
                )
        );
    }

    @Test
    void shouldThrowInvalidArgumentExceptionWhenJobRoleIsNull() {
        assertThrows(
                InvalidArgumentException.class, () -> new User(
                        new BigDecimal("2000.00"),
                        "Giovanni",
                        "giovanni@email.com",
                        null
                )
        );
    }

    @Test
    void shouldIncreaseWageByPercentageWithTwoDecimalPlaces() {
        User user = new User(new BigDecimal("2000.00"), "Giovanni", "giovanni@email.com", INTERN_BACKEND_DEVELOPER
        );

        user.increaseWage(new BigDecimal("12.5"));

        assertEquals(new BigDecimal("2250.00"), user.getWage());
    }

    @Test
    void shouldThrowInvalidArgumentExceptionWhenIncreasePercentageIsNegative() {
        User user = new User(
                new BigDecimal("2000.00"),
                "Giovanni",
                "giovanni@email.com",
                INTERN_BACKEND_DEVELOPER
        );

        assertThrows(InvalidArgumentException.class, () -> user.increaseWage(new BigDecimal("-10")));
    }

    @Test
    void shouldThrowInvalidArgumentExceptionWhenIncreasePercentageDoesNotChangeWage() {
        User user = new User(
                new BigDecimal("2000.00"),
                "Giovanni",
                "giovanni@email.com",
                INTERN_BACKEND_DEVELOPER
        );

        assertThrows(InvalidArgumentException.class, () -> user.increaseWage(new BigDecimal("0.0001")));
    }

    @Test
    void shouldCompareWagesBetweenTwoUsers() {
        User junior = new User(
                new BigDecimal("2000.00"),
                "Junior",
                "junior@email.com",
                INTERN_BACKEND_DEVELOPER
        );
        User senior = new User(
                new BigDecimal("5000.00"),
                "Senior",
                "senior@email.com",
                JUNIOR_BACKEND_DEVELOPER
        );
        User anotherJunior = new User(
                new BigDecimal("2000.00"),
                "Other",
                "other@email.com",
                INTERN_BACKEND_DEVELOPER
        );

        assertTrue(junior.compareWageTo(senior) < 0);
        assertTrue(senior.compareWageTo(junior) > 0);
        assertEquals(0, junior.compareWageTo(anotherJunior));
    }

    @Test
    void shouldChangeJobRoleWhenNewRoleIsDifferent() {
        User user = new User(
                new BigDecimal("2500.00"),
                "Giovanni",
                "giovanni@email.com",
                JUNIOR_BACKEND_DEVELOPER
        );

        user.changeJobRole(DEVOPS_ENGINEER);

        assertEquals(DEVOPS_ENGINEER, user.getJobRole());
    }

    @Test
    void shouldThrowInvalidArgumentExceptionWhenChangingToSameJobRole() {
        User user = new User(
                new BigDecimal("2500.00"),
                "Giovanni",
                "giovanni@email.com",
                JUNIOR_BACKEND_DEVELOPER
        );

        assertThrows(
                InvalidArgumentException.class,
                () -> user.changeJobRole(JUNIOR_BACKEND_DEVELOPER)
        );
        assertEquals(JUNIOR_BACKEND_DEVELOPER, user.getJobRole());
    }

    @Test
    void shouldThrowInvalidArgumentExceptionWhenChangingJobRoleToNull() {
        User user = new User(
                new BigDecimal("2500.00"),
                "Giovanni",
                "giovanni@email.com",
                JUNIOR_BACKEND_DEVELOPER
        );

        assertThrows(
                InvalidArgumentException.class,
                () -> user.changeJobRole(null)
        );
    }
}
