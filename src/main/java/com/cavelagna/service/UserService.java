package com.cavelagna.service;

import com.cavelagna.dto.request.WageHistoryRequest;
import com.cavelagna.dto.response.UserResponse;
import com.cavelagna.entity.JobRole;
import com.cavelagna.entity.WageHistory;
import com.cavelagna.exception.DuplicateResourceException;
import com.cavelagna.exception.InvalidArgumentException;
import com.cavelagna.exception.ResourceNotFoundException;
import com.cavelagna.entity.User;
import com.cavelagna.repository.UserRepository;
import com.cavelagna.repository.WageHistoryRepository;
import com.cavelagna.util.TextUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final WageHistoryRepository wageHistoryRepository;

    public UserService(UserRepository userRepository, WageHistoryRepository wageHistoryRepository) {
        this.userRepository = userRepository;
        this.wageHistoryRepository = wageHistoryRepository;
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
                user, previousWage, newWage, request.percentage(), request.reason(), request.appliedBy()
        );

        return wageHistoryRepository.save(history);
    }

    @Transactional(readOnly = true)
    public Page<WageHistory> findWageHistoryByUserId(Long userId, Pageable pageable) {
        findUserById(userId);
        return wageHistoryRepository.findUserByIdOrderByAppliedAtDesc(userId, pageable);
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
     * Temporary in-memory storage used to keep this small project lightweight.
     * <p>
     * Note: For real-world enterprise applications, relying on in-memory collections
     * is not suitable due to memory overhead, lack of persistence, and potential
     * performance bottlenecks.
     */

    @Transactional(readOnly = true)
    public Map<JobRole, List<UserResponse>> groupUsersByRole() {
        List<User> users = userRepository.findAll();

        Map<JobRole, List<UserResponse>> grouped = new EnumMap<>(JobRole.class);
        for (User user : users){
            grouped.computeIfAbsent(user.getJobRole(), role -> new ArrayList<>()).add(UserResponse.from(user));
        }
        return grouped;
    }

    @Transactional(readOnly = true)
    public Set<JobRole> findActiveRoles() {
        Set<JobRole> activeRoles = EnumSet.noneOf(JobRole.class);
        for (User user: userRepository.findAll()){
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
