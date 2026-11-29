package com.example.task_planner_backend.dto;

import com.example.task_planner_backend.constants.PriorityMessages;
import com.example.task_planner_backend.constants.StatusMessages;
import com.example.task_planner_backend.constants.TaskMessages;
import com.example.task_planner_backend.model.Priority;
import com.example.task_planner_backend.model.Status;
import com.example.task_planner_backend.model.Task;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaskDTO {

    private Long id;

    @NotBlank(message = TaskMessages.TITLE_REQUIRED)
    @Size(max = 150, message = TaskMessages.TITLE_MAX)
    private String title;

    @Size(max = 5000, message = TaskMessages.DESCRIPTION_MAX)
    private String description;

    private LocalDate startDate;

    private LocalDate endDate;

    @Size(max = 100, message = TaskMessages.ASSIGNEE_MAX)
    private String assignee;

    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = TaskMessages.COLOR_FORMAT)
    private String colorCard;

    @Min(value = 0, message = TaskMessages.POSITION_NEGATIVE)
    private Integer position;

    @NotNull(message = StatusMessages.REQUIRED)
    @Min(value = 1, message = StatusMessages.INVALID)
    private Integer statusId;

    @NotNull(message = PriorityMessages.REQUIRED)
    @Min(value = 1, message = PriorityMessages.INVALID)
    private Integer priorityId;

    @JsonIgnore
    @AssertTrue(message = TaskMessages.DATE_RANGE_INVALID)
    public boolean isDateRangeValid() {
        return startDate == null || endDate == null || !endDate.isBefore(startDate);
    }

    public static TaskDTO fromEntity(Task task) {
        return TaskDTO.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .startDate(task.getStartDate())
                .endDate(task.getEndDate())
                .assignee(task.getAssignee())
                .colorCard(task.getColorCard())
                .position(task.getPosition())
                .statusId(task.getStatus().getId())
                .priorityId(task.getPriority().getId())
                .build();
    }

    public Task toEntity() {
        return Task.builder()
                .id(id)
                .title(title)
                .description(description)
                .startDate(startDate)
                .endDate(endDate)
                .assignee(assignee)
                .colorCard(colorCard)
                .position(position)
                .status(Status.builder().id(statusId).build())
                .priority(Priority.builder().id(priorityId).build())
                .build();
    }
}