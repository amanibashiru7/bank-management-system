package com.bank.bms.dto;

import com.bank.bms.entity.Role;
import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDto {

    private Long id;

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 60, message = "Username must be 3-60 characters")
    private String username;

    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    @NotBlank(message = "Full name is required")
    private String fullName;

    @Email(message = "Invalid email address")
    private String email;

    @Pattern(regexp = "^$|^[0-9+\\-\\s]{7,20}$", message = "Invalid phone number")
    private String phone;

    private Role role;

    private boolean enabled = true;
}
