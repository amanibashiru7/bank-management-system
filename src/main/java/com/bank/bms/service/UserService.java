package com.bank.bms.service;

import com.bank.bms.dto.ChangePasswordDto;
import com.bank.bms.dto.UserDto;
import com.bank.bms.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {
    Page<User> findTellers(String query, Pageable pageable);
    User findById(Long id);
    User findByUsername(String username);
    User createTeller(UserDto dto);
    User updateTeller(Long id, UserDto dto);
    void deleteTeller(Long id);
    void setEnabled(Long id, boolean enabled);
    void resetPassword(Long id, String newPassword);
    void changeOwnPassword(String username, ChangePasswordDto dto);
    long countTellers();
}
