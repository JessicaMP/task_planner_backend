package com.example.task_planner_backend.controller;

import com.example.task_planner_backend.constants.StatusMessages;
import com.example.task_planner_backend.model.Status;
import com.example.task_planner_backend.repository.StatusRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/statuses")
@RequiredArgsConstructor
public class StatusController {

    private final StatusRepository statusRepository;

    // GET /api/statuses
    @GetMapping
    public List<Status> getAllStatus() {
        return statusRepository.findAll(Sort.by("sortOrder"));
    }

    // GET /api/statuses/{id}
    @GetMapping("/{id}")
    public ResponseEntity<?> getStatusById(@PathVariable Integer id) {
        return statusRepository.findById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", StatusMessages.NOT_FOUND + id)));
    }
}
