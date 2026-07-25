package com.bank.bms.mapper;

import com.bank.bms.dto.CustomerDto;
import com.bank.bms.entity.Customer;
import org.springframework.stereotype.Component;

/** Maps between Customer entity and CustomerDto. */
@Component
public class CustomerMapper {

    public CustomerDto toDto(Customer c) {
        if (c == null) return null;
        return CustomerDto.builder()
                .id(c.getId())
                .firstName(c.getFirstName())
                .middleName(c.getMiddleName())
                .lastName(c.getLastName())
                .gender(c.getGender())
                .dateOfBirth(c.getDateOfBirth())
                .nationalId(c.getNationalId())
                .phone(c.getPhone())
                .email(c.getEmail())
                .address(c.getAddress())
                .city(c.getCity())
                .photo(c.getPhoto())
                .status(c.getStatus())
                .build();
    }

    public void updateEntity(Customer c, CustomerDto dto) {
        c.setFirstName(dto.getFirstName());
        c.setMiddleName(dto.getMiddleName());
        c.setLastName(dto.getLastName());
        c.setGender(dto.getGender());
        c.setDateOfBirth(dto.getDateOfBirth());
        c.setNationalId(dto.getNationalId());
        c.setPhone(dto.getPhone());
        c.setEmail(dto.getEmail());
        c.setAddress(dto.getAddress());
        c.setCity(dto.getCity());
        if (dto.getPhoto() != null && !dto.getPhoto().isBlank()) {
            c.setPhoto(dto.getPhoto());
        }
        if (dto.getStatus() != null) {
            c.setStatus(dto.getStatus());
        }
    }
}
