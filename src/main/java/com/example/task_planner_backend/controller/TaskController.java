package com.example.task_planner_backend.controller;

import com.example.task_planner_backend.dto.ChangeStatusTaskDTO;
import com.example.task_planner_backend.dto.TaskDTO;
import com.example.task_planner_backend.exception.ResourceNotFoundException;
import com.example.task_planner_backend.model.Task;
import com.example.task_planner_backend.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    // GET /api/tasks
    @GetMapping
    public List<TaskDTO> getAllTasks() {
        return taskService.findAll().stream()
                .map(TaskDTO::fromEntity)
                .toList();
    }

    // GET /api/tasks/{id}
    @GetMapping("/{id}")
    public ResponseEntity<?> getTaskById(@PathVariable Long id) {
        try {
            Task task = taskService.findById(id);
            return ResponseEntity.ok(TaskDTO.fromEntity(task));
        } catch (ResourceNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", ex.getMessage()));
        }
    }

    // POST /api/tasks
    @PostMapping
    public ResponseEntity<?> createTask(@Valid @RequestBody TaskDTO dto) {
        try {
            dto.setId(null);
            Task created = taskService.save(dto.toEntity());
            return ResponseEntity.status(HttpStatus.CREATED).body(TaskDTO.fromEntity(created));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    // PUT /api/tasks/{id}
    @PutMapping("/{id}")
    public ResponseEntity<?> updateTask(@PathVariable Long id, @Valid @RequestBody TaskDTO dto) {
        try {
            Task updated = taskService.update(id, dto.toEntity());
            return ResponseEntity.ok(TaskDTO.fromEntity(updated));
        } catch (ResourceNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", ex.getMessage()));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    // PATCH /api/tasks/{id}/status  (mover de columna, ej: marcar como Done)
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> changeStatus(@PathVariable Long id, @Valid @RequestBody ChangeStatusTaskDTO dto) {
        try {
            Task updated = taskService.changeStatus(id, dto.getStatusId(), dto.getPosition());
            return ResponseEntity.ok(TaskDTO.fromEntity(updated));
        } catch (ResourceNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", ex.getMessage()));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    // DELETE /api/tasks/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTask(@PathVariable Long id) {
        try {
            taskService.deleteById(id);
            return ResponseEntity.noContent().build();
        } catch (ResourceNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", ex.getMessage()));
        }
    }
}