package com.netlabproyek.backend.controller;

import com.netlabproyek.backend.dto.LoginRequest;
import com.netlabproyek.backend.dto.RegisterRequest;
import com.netlabproyek.backend.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody RegisterRequest request) {
        try {
            String responseMessage = authService.registerUser(request);
            // Mengembalikan status 201 Created jika sukses
            return new ResponseEntity<>(responseMessage, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            // Mengembalikan status 400 Bad Request jika username bentrok
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody LoginRequest request) {
        try {
            String responseMessage = authService.loginUser(request);
            // Mengembalikan status 200 OK jika sukses login
            return new ResponseEntity<>(responseMessage, HttpStatus.OK);
        } catch (RuntimeException e) {
            // Mengembalikan status 401 Unauthorized jika username/password salah
            return new ResponseEntity<>(e.getMessage(), HttpStatus.UNAUTHORIZED);
        }
    }
}