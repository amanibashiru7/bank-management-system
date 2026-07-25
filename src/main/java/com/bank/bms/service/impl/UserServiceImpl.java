package com.bank.bms.service.impl;

import com.bank.bms.dto.ChangePasswordDto;
import com.bank.bms.dto.UserDto;
import com.bank.bms.entity.Role;
import com.bank.bms.entity.User;
import com.bank.bms.exception.BusinessException;
import com.bank.bms.exception.ResourceNotFoundException;
import com.bank.bms.repository.UserRepository;
import com.bank.bms.service.ActivityLogService;
import com.bank.bms.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ActivityLogService activityLogService;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder,
                           ActivityLogService activityLogService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.activityLogService = activityLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<User> findTellers(String query, Pageable pageable) {
        if (query != null && !query.isBlank()) {
            return userRepository
                    .findByRoleAndFullNameContainingIgnoreCaseOrRoleAndUsernameContainingIgnoreCase(
                            Role.TELLER, query, Role.TELLER, query, pageable);
        }
        return userRepository.findByRole(Role.TELLER, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
    }

    @Override
    public User createTeller(UserDto dto) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new BusinessException("Username already exists: " + dto.getUsername());
        }
        if (dto.getPassword() == null || dto.getPassword().isBlank()) {
            throw new BusinessException("Password is required for a new teller");
        }
        User user = User.builder()
                .username(dto.getUsername())
                .password(passwordEncoder.encode(dto.getPassword()))
                .fullName(dto.getFullName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .role(Role.TELLER)
                .enabled(true)
                .build();
        User saved = userRepository.save(user);
        activityLogService.log("admin", "CREATE_TELLER", "Created teller " + saved.getUsername());
        return saved;
    }

    @Override
    public User updateTeller(Long id, UserDto dto) {
        User user = findById(id);
        user.setFullName(dto.getFullName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        User saved = userRepository.save(user);
        activityLogService.log("admin", "UPDATE_TELLER", "Updated teller " + saved.getUsername());
        return saved;
    }

    @Override
    public void deleteTeller(Long id) {
        User user = findById(id);
        if (user.getRole() == Role.ADMIN) {
            throw new BusinessException("Admin user cannot be deleted");
        }
        userRepository.delete(user);
        activityLogService.log("admin", "DELETE_TELLER", "Deleted teller " + user.getUsername());
    }

    @Override
    public void setEnabled(Long id, boolean enabled) {
        User user = findById(id);
        user.setEnabled(enabled);
        userRepository.save(user);
        activityLogService.log("admin", enabled ? "ACTIVATE_TELLER" : "DEACTIVATE_TELLER",
                "Teller " + user.getUsername());
    }

    @Override
    public void resetPassword(Long id, String newPassword) {
        if (newPassword == null || newPassword.length() < 6) {
            throw new BusinessException("Password must be at least 6 characters");
        }
        User user = findById(id);
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        activityLogService.log("admin", "RESET_PASSWORD", "Reset password for " + user.getUsername());
    }

    @Override
    public void changeOwnPassword(String username, ChangePasswordDto dto) {
        User user = findByUsername(username);
        if (!passwordEncoder.matches(dto.getCurrentPassword(), user.getPassword())) {
            throw new BusinessException("Current password is incorrect");
        }
        if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
            throw new BusinessException("New password and confirmation do not match");
        }
        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userRepository.save(user);
        activityLogService.log(username, "CHANGE_PASSWORD", "User changed own password");
    }

    @Override
    @Transactional(readOnly = true)
    public long countTellers() {
        return userRepository.countByRole(Role.TELLER);
    }
}
