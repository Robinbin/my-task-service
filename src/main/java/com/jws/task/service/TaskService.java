package com.jws.task.service;

import com.jws.task.dto.TaskRequest;
import com.jws.task.dto.TaskResponse;
import com.jws.task.mapper.TaskMapper;
import com.jws.task.model.Task;
import com.jws.task.repository.TaskRepository;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@CacheConfig(cacheNames = "tasks")
public class TaskService {

    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;

    public TaskService(TaskRepository taskRepository, TaskMapper taskMapper) {
        this.taskRepository = taskRepository;
        this.taskMapper = taskMapper;
    }

    @Transactional(readOnly = true)
    public Page<TaskResponse> getAllTasks(Pageable pageable) {
        return taskRepository.findAll(pageable)
                .map(taskMapper::toResponse);
    }

    @Transactional(readOnly = true)
    @Cacheable(key = "#id")
    public Optional<TaskResponse> getTaskById(Long id) {
        return taskRepository.findById(id)
                .map(taskMapper::toResponse);
    }

    @Transactional
    public TaskResponse createTask(TaskRequest taskRequest) {
        if (taskRepository.existsByDescription(taskRequest.description())) {
            throw new IllegalArgumentException("Task with this description already exists");
        }

        Task task = taskMapper.toEntity(taskRequest);
        Task savedTask = taskRepository.save(task);
        return taskMapper.toResponse(savedTask);
    }

    @Transactional
    @CacheEvict(key = "#id")
    public Optional<TaskResponse> updateTask(Long id, TaskRequest taskRequest) {
        try {
            return taskRepository.findById(id)
                    .map(existingTask -> {
                        taskMapper.updateEntityFromRequest(taskRequest, existingTask);
                        Task updatedTask = taskRepository.save(existingTask);
                        return taskMapper.toResponse(updatedTask);
                    });
        } catch (ObjectOptimisticLockingFailureException e) {
            throw new IllegalStateException("Task was updated by another transaction. Please try again.");
        }
    }

    @Transactional
    @CacheEvict(key = "#id")
    public boolean deleteTask(Long id) {
        if (taskRepository.existsById(id)) {
            taskRepository.deleteById(id);
            return true;
        }
        return false;
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> getTasksByPriority(Long priority) {
        return taskRepository.findByPriority(priority).stream()
                .map(taskMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<TaskResponse> searchTasks(String keyword, Pageable pageable) {
        return taskRepository.findByDescriptionContaining(keyword, pageable)
                .map(taskMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> getHighPriorityTasks(Long minPriority) {
        return taskRepository.findHighPriorityTasks(minPriority).stream()
                .map(taskMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public boolean existsByDescription(String description) {
        return taskRepository.existsByDescription(description);
    }
}