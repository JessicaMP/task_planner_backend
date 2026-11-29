package com.example.task_planner_backend.controller;

import com.example.task_planner_backend.constants.PriorityMessages;
import com.example.task_planner_backend.model.Priority;
import com.example.task_planner_backend.repository.PriorityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/priorities")
@RequiredArgsConstructor
public class PriorityController {

    private final PriorityRepository priorityRepository;

    // GET /api/priorities
    @GetMapping
    public List<Priority> getAllPriorities() {
        return priorityRepository.findAll(Sort.by("id"));
    }

    // GET /api/priorities/{id}
    @GetMapping("/{id}")
    public ResponseEntity<?> getPriorityById(@PathVariable Integer id) {
        return priorityRepository.findById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", PriorityMessages.NOT_FOUND + id)));
    }
}
