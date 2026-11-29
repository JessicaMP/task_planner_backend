package com.example.task_planner_backend.model;

import jakarta.persistence.*;
import lombok.*;

@Data
@Entity
@Table(name = "priorities")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Priority {

    @Id
    private Integer id;

    @Column(nullable = false, length = 50)
    private String label;

    @Column(nullable = false, length = 20)
    private String color;
}