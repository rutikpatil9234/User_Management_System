package com.example.usermanagementsystem.service;

import java.time.LocalDateTime;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.usermanagementsystem.config.JwtUtil;
import com.example.usermanagementsystem.dto.LoginRequest;
import com.example.usermanagementsystem.entity.User;
import com.example.usermanagementsystem.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final RabbitTemplate rabbitTemplate;

    public String login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow();

        if(!passwordEncoder.matches(request.getPassword(), user.getPassword()))
            throw new RuntimeException("Invalid credentials");

        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        rabbitTemplate.convertAndSend("user.events",
                "User Login: " + user.getEmail());

        return jwtUtil.generateToken(user);
    }
}