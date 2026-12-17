package com.cavelagna.service;

import com.cavelagna.dto.request.WageHistoryRequest;
import com.cavelagna.entity.User;
import com.cavelagna.entity.WageHistory;
import com.cavelagna.exception.DuplicateResourceException;
import com.cavelagna.exception.InvalidArgumentException;
import com.cavelagna.exception.ResourceNotFoundException;
import com.cavelagna.notification.WageNotificationSender;
import com.cavelagna.repository.UserRepository;
import com.cavelagna.repository.WageHistoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static com.cavelagna.entity.JobRole.DEVOPS_ENGINEER;
import static com.cavelagna.entity.JobRole.INTERN_BACKEND_DEVELOPER;
import static com.cavelagna.entity.JobRole.JUNIOR_FULLSTACK_DEVELOPER;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private WageHistoryRepository wageHistoryRepository;

    @Mock
    private WageNotificationSender wageNotificationSender;

    @InjectMocks
    private UserService userService;

    @Test
    void shouldDeleteUserWhenIdExists() {
        User user = new User(new BigDecimal("2400.00"), "Cavelagna", "cavelagna@gmail.com", INTERN_BACKEND_DEVELOPER);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        userService.deleteUser(1L);

        verify(userRepository).findById(1L);
        verify(userRepository).delete(user);
        verifyNoMoreInteractions(userRepository, wageHistoryRepository, wageNotificationSender);
    }

    @Test
    void shouldThrowResourceNotFoundExceptionWhenDeletingNonExistentUser() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userService.deleteUser(99L));
        verify(userRepository).findById(99L);
        verify(userRepository, never()).delete(any());
        verifyNoMoreInteractions(userRepository, wageHistoryRepository, wageNotificationSender);
    }

    @Test
    void shouldCreateUserWhenDataIsValidAndEmailIsUnique() {
        User user = new User(new BigDecimal("2400.00"), "Cavelagna", "CAVELAGNA@gmail.com", INTERN_BACKEND_DEVELOPER);
        when(userRepository.existsByEmail("cavelagna@gmail.com")).thenReturn(false);
        when(userRepository.save(user)).thenReturn(user);

        User created = userService.createUser(user);

        assertEquals("cavelagna@gmail.com", created.getEmail());
        verify(userRepository).existsByEmail("cavelagna@gmail.com");
        verify(userRepository).save(user);
        verifyNoMoreInteractions(userRepository, wageHistoryRepository, wageNotificationSender);
    }

    @Test
    void shouldThrowInvalidArgumentExceptionWhenCreatingNullUser() {
        assertThrows(InvalidArgumentException.class, () -> userService.createUser(null));
        verifyNoInteractions(userRepository, wageHistoryRepository, wageNotificationSender);
    }

    @Test
    void shouldThrowDuplicateResourceExceptionWhenEmailAlreadyExists() {
        User user = new User(new BigDecimal("2500.00"), "Giovanni", "cavelagna@gmail.com", INTERN_BACKEND_DEVELOPER);
        when(userRepository.existsByEmail("cavelagna@gmail.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> userService.createUser(user));
        verify(userRepository).existsByEmail("cavelagna@gmail.com");
        verify(userRepository, never()).save(any());
        verifyNoMoreInteractions(userRepository, wageHistoryRepository, wageNotificationSender);
    }

    @Test
    void shouldThrowInvalidArgumentExceptionWhenFindingUserWithInvalidId() {
        assertThrows(InvalidArgumentException.class, () -> userService.findUserById(0L));
        verifyNoInteractions(userRepository, wageHistoryRepository, wageNotificationSender);
    }

    @Test
    void shouldReturnAllUsersWhenSearchIsNullOrBlank() {
        Pageable pageable = PageRequest.of(0, 10);
        User user = new User(new BigDecimal("2500.00"), "Giovanni", "cavelagna@gmail.com", INTERN_BACKEND_DEVELOPER);
        Page<User> expectedPage = new PageImpl<>(List.of(user), pageable, 1);

        when(userRepository.findAll(pageable)).thenReturn(expectedPage);

        Page<User> result = userService.findUsers("  ", pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals("cavelagna@gmail.com", result.getContent().get(0).getEmail());
        verify(userRepository).findAll(pageable);
        verifyNoMoreInteractions(userRepository, wageHistoryRepository, wageNotificationSender);
    }

    @Test
    void shouldFilterUsersBySearchWhenTermIsProvided() {
        Pageable pageable = PageRequest.of(0, 10);
        User user = new User(new BigDecimal("2500.00"), "Giovanni", "cavelagna@gmail.com", INTERN_BACKEND_DEVELOPER);
        Page<User> expectedPage = new PageImpl<>(List.of(user), pageable, 1);

        when(userRepository.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase("Giovanni", "Giovanni", pageable))
                .thenReturn(expectedPage);

        Page<User> result = userService.findUsers("  Giovanni  ", pageable);

        assertEquals(1, result.getTotalElements());
        verify(userRepository).findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase("Giovanni", "Giovanni", pageable);
        verifyNoMoreInteractions(userRepository, wageHistoryRepository, wageNotificationSender);
    }

    @Test
    void shouldUpdateUserWhenDataIsValidAndEmailIsAvailable() {
        User existingUser = new User(new BigDecimal("2000.00"), "Old Name", "old@email.com", JUNIOR_FULLSTACK_DEVELOPER);
        User updateData = new User(new BigDecimal("3200.00"), "New Name", "new@email.com", JUNIOR_FULLSTACK_DEVELOPER);

        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));
        when(userRepository.existsByEmail("new@email.com")).thenReturn(false);
        when(userRepository.save(existingUser)).thenReturn(existingUser);

        User updated = userService.updateUser(1L, updateData);

        assertEquals("New Name", updated.getName());
        assertEquals("new@email.com", updated.getEmail());
        assertEquals(new BigDecimal("3200.00"), updated.getWage());
        verify(userRepository).findById(1L);
        verify(userRepository).existsByEmail("new@email.com");
        verify(userRepository).save(existingUser);
        verifyNoMoreInteractions(userRepository, wageHistoryRepository, wageNotificationSender);
    }

    @Test
    void shouldThrowDuplicateResourceExceptionWhenUpdatingToAnEmailAlreadyInUse() {
        User existingUser = new User(new BigDecimal("2000.00"), "Old Name", "old@email.com", JUNIOR_FULLSTACK_DEVELOPER);
        User updateData = new User(new BigDecimal("3200.00"), "New Name", "taken@email.com", JUNIOR_FULLSTACK_DEVELOPER);

        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));
        when(userRepository.existsByEmail("taken@email.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> userService.updateUser(1L, updateData));
        verify(userRepository).findById(1L);
        verify(userRepository).existsByEmail("taken@email.com");
        verify(userRepository, never()).save(any());
        verifyNoMoreInteractions(userRepository, wageHistoryRepository, wageNotificationSender);
    }

    @Test
    void shouldApplyWageRaiseWhenUserExistsAndPercentageIsValid() {
        User user = new User(new BigDecimal("2000.00"), "Giovanni", "giovanni@email.com", INTERN_BACKEND_DEVELOPER);
        WageHistoryRequest request = new WageHistoryRequest(
                new BigDecimal("10"),
                "Promotion to Mid-Level Back-End Developer",
                "Tech Lead"
        );

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);
        when(wageHistoryRepository.save(any(WageHistory.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        WageHistory savedHistory = userService.applyWageRaise(1L, request);

        assertEquals(new BigDecimal("2200.00"), user.getWage());
        assertEquals(new BigDecimal("2000.00"), savedHistory.getPreviousWage());
        assertEquals(new BigDecimal("2200.00"), savedHistory.getNewWage());
        assertEquals(new BigDecimal("10.00"), savedHistory.getIncreasePercentage());
        assertEquals("Promotion to Mid-Level Back-End Developer", savedHistory.getReason());
        assertEquals("Tech Lead", savedHistory.getAppliedBy());

        verify(userRepository).findById(1L);
        verify(userRepository).save(user);
        verify(wageHistoryRepository).save(any(WageHistory.class));
        verify(wageNotificationSender).notifyWageRaise(eq(user), any(WageHistory.class));
        verifyNoMoreInteractions(userRepository, wageHistoryRepository, wageNotificationSender);
    }

    @Test
    void shouldKeepWageRaiseWhenNotificationFails() {
        User user = new User(new BigDecimal("2000.00"), "Giovanni", "giovanni@email.com", INTERN_BACKEND_DEVELOPER);
        WageHistoryRequest request = new WageHistoryRequest(
                new BigDecimal("10"),
                "Annual merit increase",
                "Tech Lead"
        );

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);
        when(wageHistoryRepository.save(any(WageHistory.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        doThrow(new RuntimeException("SMTP offline"))
                .when(wageNotificationSender).notifyWageRaise(eq(user), any(WageHistory.class));

        WageHistory savedHistory = userService.applyWageRaise(1L, request);

        assertEquals(new BigDecimal("2200.00"), user.getWage());
        assertEquals(new BigDecimal("2200.00"), savedHistory.getNewWage());
        verify(userRepository).findById(1L);
        verify(userRepository).save(user);
        verify(wageHistoryRepository).save(any(WageHistory.class));
        verify(wageNotificationSender).notifyWageRaise(eq(user), any(WageHistory.class));
        verifyNoMoreInteractions(userRepository, wageHistoryRepository, wageNotificationSender);
    }

    @Test
    void shouldThrowInvalidArgumentExceptionWhenApplyingNegativeWageRaise() {
        User user = new User(new BigDecimal("2000.00"), "Giovanni", "giovanni@email.com", INTERN_BACKEND_DEVELOPER);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        WageHistoryRequest request = new WageHistoryRequest(new BigDecimal("-5"), "Invalid raise", "Tech lead");

        assertThrows(InvalidArgumentException.class, () -> userService.applyWageRaise(1L, request));

        verify(userRepository).findById(1L);
        verify(userRepository, never()).save(any());
        verifyNoInteractions(wageHistoryRepository, wageNotificationSender);
    }

    @Test
    void shouldChangeJobRoleWhenUserExistsAndRoleIsValid() {
        User user = new User(new BigDecimal("2500.00"), "Giovanni", "giovanni@email.com", JUNIOR_FULLSTACK_DEVELOPER);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        User updated = userService.changeJobRole(1L, DEVOPS_ENGINEER);

        assertEquals(DEVOPS_ENGINEER, updated.getJobRole());
        verify(userRepository).findById(1L);
        verify(userRepository).save(user);
        verifyNoMoreInteractions(userRepository, wageHistoryRepository, wageNotificationSender);
    }

    @Test
    void shouldThrowInvalidArgumentExceptionWhenChangingJobRoleToSameRoleInService() {
        User user = new User(new BigDecimal("2500.00"), "Giovanni", "giovanni@email.com", JUNIOR_FULLSTACK_DEVELOPER);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        assertThrows(InvalidArgumentException.class, () -> userService.changeJobRole(1L, JUNIOR_FULLSTACK_DEVELOPER));

        verify(userRepository).findById(1L);
        verify(userRepository, never()).save(any());
        verifyNoInteractions(wageHistoryRepository, wageNotificationSender);
    }

    @Test
    void shouldThrowInvalidArgumentExceptionWhenChangingJobRoleWithNull() {
        assertThrows(InvalidArgumentException.class, () -> userService.changeJobRole(1L, null));

        verifyNoInteractions(userRepository, wageHistoryRepository, wageNotificationSender);
    }
}
