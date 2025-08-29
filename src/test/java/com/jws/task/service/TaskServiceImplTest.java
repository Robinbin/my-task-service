package com.jws.task.service;

import com.jws.task.dto.TaskRequest;
import com.jws.task.dto.TaskResponse;
import com.jws.task.enumeration.TaskStatus;
import com.jws.task.mapper.TaskMapper;
import com.jws.task.model.Task;
import com.jws.task.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceImplTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private TaskMapper taskMapper;

    @InjectMocks
    private TaskService taskService;

    private Task task;
    private TaskRequest taskRequest;
    private TaskResponse taskResponse;

    @BeforeEach
    void setUp() {
        task = new Task(1L, "Test Task", 1L, "", LocalDate.now().plusDays(1));
        task.setId(1L);

        taskRequest = new TaskRequest("Test Task", 1L, 1L, "", LocalDate.now().plusDays(1));
        taskResponse = new TaskResponse(1L, "Test Task", 1L);
    }

    @Test
    void getAllTasks_ShouldReturnPageOfTasks() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<Task> taskPage = new PageImpl<>(List.of(task));

        when(taskRepository.findAll(pageable)).thenReturn(taskPage);
        when(taskMapper.toResponse(task)).thenReturn(taskResponse);

        // Act
        Page<TaskResponse> result = taskService.getAllTasks(pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(taskRepository, times(1)).findAll(pageable);
    }

    @Test
    void getTaskById_WithValidId_ShouldReturnTask() {
        // Arrange
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(taskMapper.toResponse(task)).thenReturn(taskResponse);

        // Act
        Optional<TaskResponse> result = taskService.getTaskById(1L);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(taskResponse, result.get());
        verify(taskRepository, times(1)).findById(1L);
    }

    @Test
    void getTaskById_WithInvalidId_ShouldReturnEmpty() {
        // Arrange
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        // Act
        Optional<TaskResponse> result = taskService.getTaskById(99L);

        // Assert
        assertFalse(result.isPresent());
        verify(taskRepository, times(1)).findById(99L);
    }

    @Test
    void createTask_WithValidData_ShouldCreateAndReturnTask() {
        // Arrange
        when(taskRepository.existsByDescription("Test Task")).thenReturn(false);
        when(taskMapper.toEntity(taskRequest)).thenReturn(task);
        when(taskRepository.save(task)).thenReturn(task);
        when(taskMapper.toResponse(task)).thenReturn(taskResponse);

        // Act
        TaskResponse result = taskService.createTask(taskRequest);

        // Assert
        assertNotNull(result);
        assertEquals(taskResponse, result);
        verify(taskRepository, times(1)).save(task);
    }

    @Test
    void createTask_WithDuplicateDescription_ShouldThrowException() {
        // Arrange
        when(taskRepository.existsByDescription("Test Task")).thenReturn(true);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            taskService.createTask(taskRequest);
        });

        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void updateTask_WithValidId_ShouldUpdateAndReturnTask() {
        // Arrange
        TaskRequest updateRequest = new TaskRequest("Updated Task", 2L, 1L, TaskStatus.IN_PROGRESS.name(), LocalDate.now().plusDays(1));
        Task updatedTask = new Task(1L, "Updated Task", 2L, "", LocalDate.now().plusDays(1));
        updatedTask.setId(1L);
        TaskResponse updatedResponse = new TaskResponse(1L, "Updated Task", 2L);

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(taskRepository.save(task)).thenReturn(updatedTask);
        when(taskMapper.toResponse(updatedTask)).thenReturn(updatedResponse);

        // Act
        Optional<TaskResponse> result = taskService.updateTask(1L, updateRequest);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(updatedResponse, result.get());
        verify(taskRepository, times(1)).save(task);
    }

    @Test
    void updateTask_WithOptimisticLockingFailure_ShouldThrowException() {
        // Arrange
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(taskRepository.save(task)).thenThrow(new ObjectOptimisticLockingFailureException("", new Exception()));

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> {
            taskService.updateTask(1L, taskRequest);
        });
    }

    @Test
    void deleteTask_WithValidId_ShouldReturnTrue() {
        // Arrange
        when(taskRepository.existsById(1L)).thenReturn(true);
        doNothing().when(taskRepository).deleteById(1L);

        // Act
        boolean result = taskService.deleteTask(1L);

        // Assert
        assertTrue(result);
        verify(taskRepository, times(1)).deleteById(1L);
    }

    @Test
    void getTasksByPriority_ShouldReturnTasksWithGivenPriority() {
        // Arrange
        when(taskRepository.findByPriority(1L)).thenReturn(List.of(task));
        when(taskMapper.toResponse(task)).thenReturn(taskResponse);

        // Act
        List<TaskResponse> result = taskService.getTasksByPriority(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(taskRepository, times(1)).findByPriority(1L);
    }

    @Test
    void existsByDescription_ShouldReturnTrueIfDescriptionExists() {
        // Arrange
        when(taskRepository.existsByDescription("Test Task")).thenReturn(true);

        // Act
        boolean result = taskService.existsByDescription("Test Task");

        // Assert
        assertTrue(result);
        verify(taskRepository, times(1)).existsByDescription("Test Task");
    }
}