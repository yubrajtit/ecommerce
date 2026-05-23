package com.ecom.ecommrace.controller;

import com.ecom.ecommrace.dto.request.LoginRequest;
import com.ecom.ecommrace.dto.request.RegisterRequest;
import com.ecom.ecommrace.dto.response.AuthResponse;
import com.ecom.ecommrace.service.UserServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AuthController {

    private final UserServiceImpl userService;
    
    @GetMapping
    public String hellow(){
        return "what happen bro";
    }


    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request){
        return ResponseEntity.ok(userService.register(request));

    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request){
        return ResponseEntity.ok(userService.login(request));
    }


}
