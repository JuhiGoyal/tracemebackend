package com.traceme.service;

import com.traceme.dto.LoginRequestDTO;
import com.traceme.dto.LoginResponseDTO;
import com.traceme.entity.User;
import com.traceme.repository.UserRepository;
import com.traceme.config.JwtUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    public AuthService(UserRepository userRepo, PasswordEncoder passwordEncoder, JwtUtils jwtUtils) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils = jwtUtils;
    }

    @Transactional
    public void register(User user) {
        if (userRepo.findByUsername(user.getUsername()).isPresent()) {
            throw new RuntimeException("Username exists");
        }
        user.setPasswordHash(passwordEncoder.encode(user.getPasswordHash()));
        if (user.getRole() == null) user.setRole(User.Role.PUBLIC);
        // PUBLICs considered verified by default; others require admin verification flow (later)
        user.setVerified(user.getRole() == User.Role.PUBLIC);
        userRepo.save(user);
    }

    public LoginResponseDTO login(LoginRequestDTO req) {
        User u = userRepo.findByUsername(req.getUsername()).orElseThrow(() -> new RuntimeException("Invalid credentials"));
        if (!passwordEncoder.matches(req.getPassword(), u.getPasswordHash())) {
            throw new RuntimeException("Invalid credentials");
        }
        String token = jwtUtils.generateToken(u.getUsername());
        return new LoginResponseDTO(token);
    }
}
