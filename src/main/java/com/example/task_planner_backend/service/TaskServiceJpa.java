package com.example.task_planner_backend.service;

import com.example.task_planner_backend.constants.PriorityMessages;
import com.example.task_planner_backend.constants.StatusMessages;
import com.example.task_planner_backend.constants.TaskMessages;
import com.example.task_planner_backend.constants.UserMessages;
import com.example.task_planner_backend.exception.ResourceNotFoundException;
import com.example.task_planner_backend.model.Priority;
import com.example.task_planner_backend.model.Status;
import com.example.task_planner_backend.model.Task;
import com.example.task_planner_backend.model.User;
import com.example.task_planner_backend.repository.PriorityRepository;
import com.example.task_planner_backend.repository.StatusRepository;
import com.example.task_planner_backend.repository.TaskRepository;
import com.example.task_planner_backend.repository.UserRepository;
import com.example.task_planner_backend.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskServiceJpa implements TaskService {

    private final TaskRepository taskRepository;
    private final StatusRepository statusRepository;
    private final PriorityRepository priorityRepository;
    private final UserRepository userRepository;

    @Override
    public List<Task> findAll() {
        Long userId = SecurityUtil.getCurrentUserId();
        return taskRepository.findAllByUser_IdOrderByStatus_SortOrderAscPositionAsc(userId);
    }

    @Override
    public Task findById(Long id) {
        Long userId = SecurityUtil.getCurrentUserId();
        // If the task belongs to another user, it is treated as not found
        return taskRepository.findByIdAndUser_Id(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException(TaskMessages.NOT_FOUND + id));
    }

    @Override
    public Task save(Task task) {
        task.setId(null);
        task.setStatus(findStatus(task.getStatus().getId()));
        task.setPriority(findPriority(task.getPriority().getId()));
        task.setUser(findCurrentUser());

        // If no position is sent, the card goes to the end of its column
        if (task.getPosition() == null) {
            task.setPosition(nextPosition(task.getStatus().getId()));
        }
        return taskRepository.save(task);
    }

    @Override
    public Task update(Long id, Task task) {
        Task existing = findById(id);

        existing.setTitle(task.getTitle());
        existing.setDescription(task.getDescription());
        existing.setStartDate(task.getStartDate());
        existing.setEndDate(task.getEndDate());
        existing.setAssignee(task.getAssignee());
        existing.setColorCard(task.getColorCard());
        existing.setPriority(findPriority(task.getPriority().getId()));

        Integer newStatusId = task.getStatus().getId();
        boolean columnChanged = !existing.getStatus().getId().equals(newStatusId);
        existing.setStatus(findStatus(newStatusId));

        if (task.getPosition() != null) {
            existing.setPosition(task.getPosition());
        } else if (columnChanged) {
            existing.setPosition(nextPosition(newStatusId));
        }

        return taskRepository.save(existing);
    }

    @Override
    public Task changeStatus(Long id, Integer statusId, Integer position) {
        Task existing = findById(id);
        existing.setStatus(findStatus(statusId));
        existing.setPosition(position != null ? position : nextPosition(statusId));
        return taskRepository.save(existing);
    }

    @Override
    public Task deleteById(Long id) {
        Task existing = findById(id);
        taskRepository.delete(existing);
        return existing;
    }

    // ---------- helpers ----------

    private Status findStatus(Integer statusId) {
        return statusRepository.findById(statusId)
                .orElseThrow(() -> new IllegalArgumentException(StatusMessages.NOT_FOUND + statusId));
    }

    private Priority findPriority(Integer priorityId) {
        return priorityRepository.findById(priorityId)
                .orElseThrow(() -> new IllegalArgumentException(PriorityMessages.NOT_FOUND + priorityId));
    }

    private User findCurrentUser() {
        Long userId = SecurityUtil.getCurrentUserId();
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(UserMessages.NOT_FOUND + userId));
    }

    private int nextPosition(Integer statusId) {
        Long userId = SecurityUtil.getCurrentUserId();
        return (int) taskRepository.countByUser_IdAndStatus_Id(userId, statusId);
    }
}