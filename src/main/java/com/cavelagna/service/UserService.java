package com.cavelagna.service;

import com.cavelagna.dto.request.WageHistoryRequest;
import com.cavelagna.dto.response.UserResponse;
import com.cavelagna.entity.JobRole;
import com.cavelagna.entity.WageHistory;
import com.cavelagna.exception.DuplicateResourceException;
import com.cavelagna.exception.InvalidArgumentException;
import com.cavelagna.exception.ResourceNotFoundException;
import com.cavelagna.entity.User;
import com.cavelagna.notification.WageNotificationSender;
import com.cavelagna.repository.UserRepository;
import com.cavelagna.repository.WageHistoryRepository;
import com.cavelagna.util.TextUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Slf4j
@Service
public class UserService {

    private final UserRepository userRepository;
    private final WageHistoryRepository wageHistoryRepository;
    private final WageNotificationSender wageNotificationSender;

    public UserService(UserRepository userRepository, WageHistoryRepository wageHistoryRepository, WageNotificationSender wageNotificationSender) {
        this.userRepository = userRepository;
        this.wageHistoryRepository = wageHistoryRepository;
        this.wageNotificationSender = wageNotificationSender;
    }

    @Transactional
    public User createUser(User user) {
        if (user == null) {
            throw new InvalidArgumentException("Error: User cannot be null.");
        }

        String normalizedEmail = TextUtil.normalizeEmail(user.getEmail());
        user.setEmail(normalizedEmail);

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateResourceException("Error: Email already in use: " + normalizedEmail);
        }

        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public Page<User> findUsers(String search, Pageable pageable) {
        String cleanSearch = TextUtil.trimToNull(search);
        if (cleanSearch == null) {
            return userRepository.findAll(pageable);
        }
        return userRepository.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                cleanSearch,
                cleanSearch,
                pageable
        );
    }

    @Transactional(readOnly = true)
    public User findUserById(Long id) {
        if (id == null || id <= 0) {
            throw new InvalidArgumentException("Error: Invalid user ID.");
        }
        return userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Error: User not found with id " + id));
    }

    @Transactional
    public User updateUser(Long id, User updateData) {
        if (updateData == null) {
            throw new InvalidArgumentException("Error: Updated user data cannot be null.");
        }

        if (updateData.getEmail() == null || updateData.getEmail().isBlank()) {
            throw new InvalidArgumentException("Email cannot be blank.");
        }

        User existingUser = findUserById(id);
        String normalizedEmail = TextUtil.normalizeEmail(updateData.getEmail());

        if (!existingUser.getEmail().equals(normalizedEmail) && userRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateResourceException("Error: Email already in use.");
        }

        existingUser.setName(updateData.getName());
        existingUser.setEmail(normalizedEmail);
        existingUser.setWage(updateData.getWage());
        existingUser.setJobRole(updateData.getJobRole());

        return userRepository.save(existingUser);
    }

    @Transactional
    public WageHistory applyWageRaise(Long id, WageHistoryRequest request) {
        if (request == null) {
            throw new InvalidArgumentException("Error: Wage raise request cannot be null.");
        }

        User user = findUserById(id);
        BigDecimal previousWage = user.getWage();

        user.increaseWage(request.percentage());
        BigDecimal newWage = user.getWage();

        userRepository.save(user);

        WageHistory history = WageHistory.recordRaise(
                user,
                previousWage,
                newWage,
                request.percentage(),
                request.reason(),
                request.appliedBy()
        );

        WageHistory savedHistory = wageHistoryRepository.save(history);

        try {
            wageNotificationSender.notifyWageRaise(user, savedHistory);
        } catch (Exception e) {
            log.warn("Wage raise persisted for userId={}, but notification failed", user.getId(), e);
        }

        return savedHistory;
    }

    @Transactional(readOnly = true)
    public Page<WageHistory> findWageHistoryByUserId(Long userId, Pageable pageable) {
        findUserById(userId);
        return wageHistoryRepository.findByUser_IdOrderByAppliedAtDesc(userId, pageable);
    }

    @Transactional
    public User changeJobRole(Long id, JobRole newJobRole) {
        if (newJobRole == null) {
            throw new InvalidArgumentException("Error: New job role is required.");
        }

        User user = findUserById(id);
        user.changeJobRole(newJobRole);

        return userRepository.save(user);
    }

    /**
     * Groups all users by {@link JobRole} using an {@link EnumMap}.
     *
     * <p>Note: This loads all users via {@code findAll()} and aggregates them in memory,
     * which is fine for small datasets but can cause high memory usage and latency on
     * large databases compared to paginated queries or SQL/database-level aggregation.
     */

    @Transactional(readOnly = true)
    public Map<JobRole, List<UserResponse>> groupUsersByRole() {
        List<User> users = userRepository.findAll();

        Map<JobRole, List<UserResponse>> grouped = new EnumMap<>(JobRole.class);
        for (User user : users) {
            grouped.computeIfAbsent(user.getJobRole(), role -> new ArrayList<>()).add(UserResponse.from(user));
        }
        return grouped;
    }

    @Transactional(readOnly = true)
    public Set<JobRole> findActiveRoles() {
        Set<JobRole> activeRoles = EnumSet.noneOf(JobRole.class);
        for (User user : userRepository.findAll()) {
            activeRoles.add(user.getJobRole());
        }
        return activeRoles;
    }

    @Transactional
    public void deleteUser(Long id) {
        User user = findUserById(id);
        userRepository.delete(user);
    }

}
