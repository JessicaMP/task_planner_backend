package com.example.task_planner_backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import com.example.task_planner_backend.constants.StatusMessages;
import com.example.task_planner_backend.constants.TaskMessages;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChangeStatusTaskDTO {

    @NotNull(message = StatusMessages.REQUIRED)
    @Min(value = 1, message = StatusMessages.INVALID)
    private Integer statusId;

    @Min(value = 0, message = TaskMessages.POSITION_NEGATIVE)
    private Integer position;
}