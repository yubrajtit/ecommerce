package com.ecom.ecommrace.service;

import com.ecom.ecommrace.dto.request.LoginRequest;
import com.ecom.ecommrace.dto.request.RegisterRequest;
import com.ecom.ecommrace.dto.response.AuthResponse;
import com.ecom.ecommrace.entity.User;
import com.ecom.ecommrace.repository.UserRepository;
import com.ecom.ecommrace.utils.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;



    @Override
    public AuthResponse register(RegisterRequest request) {


        User user = new User();
        user.setEmail(request.getEmail());
        user.setFullName(request.getFullName());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.USER);
        User savedUser = userRepository.save(user);


        return AuthResponse.builder()
                .userId(savedUser.getId())
                .fullname(savedUser.getFullName())
                .email(savedUser.getEmail())
                .role(savedUser.getRole())
                .message("User Register Successfully")
                .build();


    }


    @Override
    public User getCurrentUser() {
        return null;
    }

    @Override
    public AuthResponse getCurrentUserInfo() {
        return null;
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        // Find user by email
        User user = userRepository.findByEmail(request.getEmail())
                .orElse(null);

        // Check if user exists and password matches
        if (user != null && passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return AuthResponse.builder()
                    .message("Login successful")
                    .email(user.getEmail())
                    .build();
        } else {
            return AuthResponse.builder()
                    .message("Invalid email or password")
                    .build();
        }
    }

}



