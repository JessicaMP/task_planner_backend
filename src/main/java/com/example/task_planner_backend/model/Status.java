package com.example.task_planner_backend.model;


import jakarta.persistence.*;
import lombok.*;

@Data
@Entity
@Table(name = "statuses")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Status {

    @Id
    private Integer id;

    @Column(nullable = false, length = 50)
    private String label;

    @Column(nullable = false, length = 20)
    private String color;

    @Column(nullable = false)
    private Integer sortOrder;
}