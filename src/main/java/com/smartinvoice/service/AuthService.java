package com.smartinvoice.service;

import com.smartinvoice.entity.Role;
import com.smartinvoice.entity.User;
import com.smartinvoice.repository.UserRepository;
import com.smartinvoice.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    // ============================
    // REGISTER USER
    // ============================
    public String register(String name, String email, String password, Role role) {

        if (userRepository.findByEmail(email).isPresent()) {
            return "Email already exists!";
        }

        User user = User.builder()
                .name(name)
                .email(email)
                .password(encoder.encode(password))
                .role(role)
                .build();

        userRepository.save(user);

        return "User registered successfully!";
    }

    // ============================
    // LOGIN + RETURN TOKEN & ROLE
    // ============================
    public Map<String, Object> login(String email, String password, Role role) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found!"));

        if (!encoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid password!");
        }

        if (user.getRole() != role) {
            throw new RuntimeException("Role mismatch!");
        }

        String token = jwtService.generateToken(email);

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("role", user.getRole().name());

        return response;
    }

}
