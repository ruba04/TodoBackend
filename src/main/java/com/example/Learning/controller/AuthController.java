package com.example.Learning.controller;

import com.example.Learning.model.User;
import com.example.Learning.service.JwtService;
import com.example.Learning.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtService jwtService;

    @PostMapping("/register")
    public User register(@RequestBody User user) {
        return userService.registerUser(user);
    }

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody User user) {
        var existingUser = userService.loginUser(user.getEmail(), user.getPassword());
        Map<String, String> response = new HashMap<>();

        if (existingUser.isPresent()) {
            String token = jwtService.generateToken(existingUser.get().getEmail());
            response.put("token", token);
            response.put("message", "Login successful");
        } else {
            response.put("message", "Invalid credentials");
        }
        return response;
    }
}
