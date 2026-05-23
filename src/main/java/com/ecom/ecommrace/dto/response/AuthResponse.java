package com.ecom.ecommrace.dto.response;

import com.ecom.ecommrace.utils.Role;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AuthResponse {

    private Long userId;
    private String email;
    private String fullname;
    private Role role;
    private String message;
}
