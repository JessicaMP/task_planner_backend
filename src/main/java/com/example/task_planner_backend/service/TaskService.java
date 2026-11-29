package com.example.task_planner_backend.service;

import com.example.task_planner_backend.model.Task;

import java.util.List;

public interface TaskService {

    List<Task> findAll();
    Task findById(Long id);
    Task save(Task task);
    Task update(Long id, Task task);
    Task changeStatus(Long id, Integer statusId, Integer position);
    Task deleteById(Long id);
}
