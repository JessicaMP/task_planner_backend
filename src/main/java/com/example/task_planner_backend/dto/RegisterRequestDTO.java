package com.example.task_planner_backend.dto;

import com.example.task_planner_backend.constants.AuthMessages;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequestDTO {

    @NotBlank(message = AuthMessages.NAME_REQUIRED)
    @Size(max = 100, message = AuthMessages.NAME_MAX)
    private String name;

    @NotBlank(message = AuthMessages.EMAIL_REQUIRED)
    @Email(message = AuthMessages.EMAIL_INVALID)
    private String email;

    @NotBlank(message = AuthMessages.PASSWORD_REQUIRED)
    @Size(min = 6, message = AuthMessages.PASSWORD_MIN)
    private String password;
}
