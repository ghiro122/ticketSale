package com.demo.ticketSale.dto.response;

import com.demo.ticketSale.entity.enums.Role;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserResponse {

    private final Long id;
    private final String email;
    private final String fullName;
    private final Role role;
    private final Long theatreId;
}
