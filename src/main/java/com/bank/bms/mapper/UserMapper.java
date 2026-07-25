package com.bank.bms.mapper;

import com.bank.bms.dto.UserDto;
import com.bank.bms.entity.User;
import org.springframework.stereotype.Component;

/** Maps between User entity and UserDto. */
@Component
public class UserMapper {

    public UserDto toDto(User u) {
        if (u == null) return null;
        return UserDto.builder()
                .id(u.getId())
                .username(u.getUsername())
                .fullName(u.getFullName())
                .email(u.getEmail())
                .phone(u.getPhone())
                .role(u.getRole())
                .enabled(u.isEnabled())
                .build();
    }
}
