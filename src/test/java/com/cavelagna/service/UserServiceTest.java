package com.cavelagna.service;

import com.cavelagna.entity.User;
import com.cavelagna.exception.DuplicateResourceException;
import com.cavelagna.exception.InvalidArgumentException;
import com.cavelagna.exception.ResourceNotFoundException;
import com.cavelagna.repository.UserRepository;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void shouldDeleteUserWhenIdExists() {
        User user = new User(new BigDecimal("2400.00"), "Cavelagna", "cavelagna@gmail.com");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        userService.deleteUser(1L);

        verify(userRepository).findById(1L);
        verify(userRepository).delete(user);
        verifyNoMoreInteractions(userRepository);
    }

    @Test
    void shouldThrowResourceNotFoundExceptionWhenDeletingNonExistentUser() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userService.deleteUser(99L));
        verify(userRepository, never()).delete(any());
    }

    @Test
    void shouldCreatedUserWhenDataIsValidAndEmailIsUnique() {
        User user = new User(new BigDecimal("2400.00"), "Cavelagna", "CAVELAGNA@gmail.com");
        when(userRepository.existsByEmail("cavelagna@gmail.com")).thenReturn(false);
        when(userRepository.save(user)).thenReturn(user);

        User created = userService.createUser(user);

        assertEquals("cavelagna@gmail.com", created.getEmail());
        verify(userRepository).existsByEmail("cavelagna@gmail.com");
        verify(userRepository).save(user);
        verifyNoMoreInteractions(userRepository);
    }

    @Test
    void shouldThrowInvalidArgumentExceptionWhenCreatingNullUser() {
        assertThrows(InvalidArgumentException.class, () -> userService.createUser(null));
        verifyNoInteractions(userRepository);
    }

    @Test
    void shouldThrowDuplicateResourceExceptionWhenEmailAlreadyExists() {
        User user = new User(new BigDecimal("2500.00"), "Giovanni", "cavelagna@gmail.com");
        when(userRepository.existsByEmail("cavelagna@gmail.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> userService.createUser(user));
        verify(userRepository).existsByEmail("cavelagna@gmail.com");
        verify(userRepository, never()).save(any());
        verifyNoMoreInteractions(userRepository);
    }

    @Test
    void shouldThrowInvalidArgumentExceptionWhenFindingUserWithInvalidId() {
        assertThrows(InvalidArgumentException.class, () -> userService.findUserById(0L));
        verifyNoInteractions(userRepository);
    }

    @Test
    void shouldReturnAllUsersWhenSearchIsNullOrBlank() {
        Pageable pageable = PageRequest.of(0, 10);
        User user = new User(new BigDecimal("2500.00"), "Giovanni", "cavelagna@gmail.com");
        Page<User> expectedPage = new PageImpl<>(List.of(user), pageable, 1);

        when(userRepository.findAll(pageable)).thenReturn(expectedPage);

        Page<User> result = userService.findUsers("  ", pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals("cavelagna@gmail.com", result.getContent().get(0).getEmail());
        verify(userRepository).findAll(pageable);
        verifyNoMoreInteractions(userRepository);

    }

    @Test
    void shouldFilterUsersBySearchWhenTermIsProvided() {
        Pageable pageable = PageRequest.of(0, 10);
        User user = new User(new BigDecimal("2500.00"), "Giovanni", "cavelagna@gmail.com");
        Page<User> expectedPage = new PageImpl<>(List.of(user), pageable, 1);

        when(userRepository.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase
                ("Giovanni", "Giovanni", pageable)).thenReturn(expectedPage)
        ;

        Page<User> result = userService.findUsers("  Giovanni  ", pageable);

        assertEquals(1, result.getTotalElements());
        verify(userRepository).findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase("Giovanni", "Giovanni", pageable);
        verifyNoMoreInteractions(userRepository);

    }

    @Test
    void shouldUpdateUserWhenDataIsValidAndEmailIsAvailable() {
        User existingUser = new User(new BigDecimal("2000.00"), "Old Name", "old@email.com");
        User updateData = new User(new BigDecimal("3200.00"), "New Name", "new@email.com");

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
        verifyNoMoreInteractions(userRepository);
    }

    @Test
    void shouldThrowDuplicateResourceExceptionWhenUpdatingToAnEmailAlreadyInUse() {
        User existingUser = new User(new BigDecimal("2000.00"), "Old Name", "old@email.com");
        User updateData = new User(new BigDecimal("3200.00"), "New Name", "taken@email.com");

        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));
        when(userRepository.existsByEmail("taken@email.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> userService.updateUser(1L, updateData));
        verify(userRepository).findById(1L);
        verify(userRepository).existsByEmail("taken@email.com");
        verify(userRepository, never()).save(any());
        verifyNoMoreInteractions(userRepository);

    }

    @Test
    void shouldApplyWageRaiseWhenUserExistsAndPercentageIsValid() {
        User user = new User(new BigDecimal("2000.00"), "Giovanni", "giovanni@email.com");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        User updated = userService.applyWageRaise(1L, new BigDecimal("10"));

        assertEquals(new BigDecimal("2200.00"), updated.getWage());
        verify(userRepository).findById(1L);
        verify(userRepository).save(user);
        verifyNoMoreInteractions(userRepository);
    }

    @Test
    void shouldThrowInvalidArgumentExceptionWhenApplyingNegativeWageRaise() {
        User user = new User(new BigDecimal("2000.00"), "Giovanni", "giovanni@email.com");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        assertThrows(InvalidArgumentException.class,
                () -> userService.applyWageRaise(1L, new BigDecimal("-5")));

        verify(userRepository).findById(1L);
        verify(userRepository, never()).save(any());
        verifyNoMoreInteractions(userRepository);
    }
}
