package com.example.task_planner_backend.service;

import com.example.task_planner_backend.constants.AuthMessages;
import com.example.task_planner_backend.dto.AuthRequestDTO;
import com.example.task_planner_backend.dto.AuthResponseDTO;
import com.example.task_planner_backend.dto.RegisterRequestDTO;
import com.example.task_planner_backend.model.Role;
import com.example.task_planner_backend.model.User;
import com.example.task_planner_backend.repository.UserRepository;
import com.example.task_planner_backend.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceJpa implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    public AuthResponseDTO register(RegisterRequestDTO request) {
        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(AuthMessages.EMAIL_ALREADY_EXISTS);
        }

        User user = User.builder()
                .name(request.getName().trim())
                .email(email)
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.USER)
                .build();

        return buildResponse(userRepository.save(user));
    }

    @Override
    public AuthResponseDTO login(AuthRequestDTO request) {
        User user = userRepository.findByEmail(request.getEmail().trim().toLowerCase())
                .orElseThrow(() -> new BadCredentialsException(AuthMessages.INVALID_CREDENTIALS));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadCredentialsException(AuthMessages.INVALID_CREDENTIALS);
        }

        return buildResponse(user);
    }

    private AuthResponseDTO buildResponse(User user) {
        String token = jwtUtil.generateToken(user.getId(), user.getEmail(), user.getRole().name());
        return new AuthResponseDTO(token, user.getId(), user.getName(), user.getEmail(), user.getRole().name());
    }
}