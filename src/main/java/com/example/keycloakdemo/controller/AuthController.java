package com.example.keycloakdemo.controller;

import com.example.keycloakdemo.dto.UserRequest;
import com.example.keycloakdemo.service.KeycloakUserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final KeycloakUserService userService;

    public AuthController(KeycloakUserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@RequestBody UserRequest request) {
        String result = userService.createUser(request);
        return ResponseEntity.ok(result);
    }
}
