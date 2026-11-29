package com.example.task_planner_backend.model;

import com.example.task_planner_backend.constants.PriorityMessages;
import com.example.task_planner_backend.constants.StatusMessages;
import com.example.task_planner_backend.constants.TaskMessages;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "tasks")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = TaskMessages.TITLE_REQUIRED)
    @Size(max = 150, message = TaskMessages.TITLE_MAX)
    @Column(nullable = false, length = 150)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    private LocalDate startDate;

    private LocalDate endDate;

    @Size(max = 100, message = TaskMessages.ASSIGNEE_MAX)
    @Column(length = 100)
    private String assignee;

    @Column(length = 7)
    private String colorCard;

    @Column(nullable = false)
    private Integer position;

    @NotNull(message = StatusMessages.REQUIRED)
    @ManyToOne(optional = false)
    @JoinColumn(name = "status_id")
    private Status status;

    @NotNull(message = PriorityMessages.REQUIRED)
    @ManyToOne(optional = false)
    @JoinColumn(name = "priority_id")
    private Priority priority;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
        if (position == null) position = 0;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}