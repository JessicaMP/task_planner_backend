package com.example.task_planner_backend.service;

import com.example.task_planner_backend.dto.AuthRequestDTO;
import com.example.task_planner_backend.dto.AuthResponseDTO;
import com.example.task_planner_backend.dto.RegisterRequestDTO;

public interface AuthService {

    AuthResponseDTO register(RegisterRequestDTO request);
    AuthResponseDTO login(AuthRequestDTO request);
}