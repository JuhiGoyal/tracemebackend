package com.traceme.controller;

import com.traceme.dto.LoginRequestDTO;
import com.traceme.dto.LoginResponseDTO;
import com.traceme.entity.User;
import com.traceme.service.AuthService;
import com.traceme.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final UserRepository userRepo;

    public AuthController(AuthService authService, UserRepository userRepo) {
        this.authService = authService;
        this.userRepo = userRepo;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User dto) {
        // Expecting a User entity style JSON: username, passwordHash (raw password), email, phone, role
        // For clarity, require passwordHash to be raw password field (we encode in service)
        authService.register(dto);
        return ResponseEntity.ok("Registered");
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody LoginRequestDTO req) {
        return ResponseEntity.ok(authService.login(req));
    }
}
