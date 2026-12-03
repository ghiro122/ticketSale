package com.demo.ticketSale.dto.mapper;

import com.demo.ticketSale.dto.response.UserResponse;
import com.demo.ticketSale.entity.AppUser;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public UserResponse toResponse(AppUser user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole())
                .theatreId(user.getTheatre() == null ? null : user.getTheatre().getId())
                .build();
    }
}
