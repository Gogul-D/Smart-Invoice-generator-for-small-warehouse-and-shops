package com.smartinvoice.controller;

import com.smartinvoice.entity.Role;
import com.smartinvoice.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;   // ✅ IMPORTANT: add this import

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public String register(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam Role role
    ) {
        return authService.register(name, email, password, role);
    }
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> req) {
        String email = req.get("email");
        String password = req.get("password");
        String role = req.get("role");

        return authService.login(email, password, Role.valueOf(role));
    }


}
