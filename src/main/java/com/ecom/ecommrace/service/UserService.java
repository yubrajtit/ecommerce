package com.ecom.ecommrace.service;

import com.ecom.ecommrace.dto.request.LoginRequest;
import com.ecom.ecommrace.dto.request.RegisterRequest;
import com.ecom.ecommrace.dto.response.AuthResponse;
import com.ecom.ecommrace.entity.User;

public interface UserService {

    AuthResponse register(RegisterRequest request);
    User getCurrentUser();
    AuthResponse getCurrentUserInfo();
    AuthResponse login(LoginRequest request);
}
