package com.example.task_planner_backend.dto;

import com.example.task_planner_backend.constants.AuthMessages;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthRequestDTO {

    @NotBlank(message = AuthMessages.EMAIL_REQUIRED)
    private String email;

    @NotBlank(message = AuthMessages.PASSWORD_REQUIRED)
    private String password;
}
