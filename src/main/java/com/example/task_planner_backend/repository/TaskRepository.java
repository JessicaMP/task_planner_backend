package com.example.task_planner_backend.repository;

import com.example.task_planner_backend.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    // Tareas del usuario, ordenadas por columna y posición
    List<Task> findAllByUser_IdOrderByStatus_SortOrderAscPositionAsc(Long userId);

    // Una tarea, solo si pertenece al usuario
    Optional<Task> findByIdAndUser_Id(Long id, Long userId);

    // Cuántas tarjetas tiene el usuario en una columna
    long countByUser_IdAndStatus_Id(Long userId, Integer statusId);
}