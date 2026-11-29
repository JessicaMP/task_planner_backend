package com.example.task_planner_backend.repository;

import com.example.task_planner_backend.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    // Tareas ordenadas por columna y luego por posición
    List<Task> findAllByOrderByStatus_SortOrderAscPositionAsc();

    // Cuántas tarjetas hay en una columna
    long countByStatus_Id(Integer statusId);
}
