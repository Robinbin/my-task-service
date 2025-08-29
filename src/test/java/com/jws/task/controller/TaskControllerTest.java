package com.jws.task.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jws.task.dto.TaskRequest;
import com.jws.task.enumeration.TaskStatus;
import com.jws.task.model.Task;
import com.jws.task.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDate;

import static com.jws.task.enumeration.TaskStatus.*;
import static com.jws.task.enumeration.TaskStatus.PENDING;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@ActiveProfiles("test")
@Transactional
class TaskControllerTest {

    @Container
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0")
            .withDatabaseName("testdb")
            .withUsername("testuser")
            .withPassword("testpass")
            .withInitScript("init.sql");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", mysql::getJdbcUrl);
        registry.add("spring.datasource.username", mysql::getUsername);
        registry.add("spring.datasource.password", mysql::getPassword);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private Task task;

    @BeforeEach
    void setUp() {
        taskRepository.deleteAll();

        task = new Task(1L, "Test Task", 1L, "", LocalDate.now().plusDays(1));
        task = taskRepository.save(task);
    }

    @Test
    @WithMockUser(roles = "USER")
    void getAllTasks_ShouldReturnTasks() throws Exception {
        mockMvc.perform(get("/api/v1/tasks")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sortBy", "id"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].description", is("Test Task")));
    }

    @Test
    @WithMockUser(roles = "USER")
    void getTaskById_WithValidId_ShouldReturnTask() throws Exception {
        mockMvc.perform(get("/api/v1/tasks/{id}", task.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(task.getId().intValue())))
                .andExpect(jsonPath("$.description", is("Test Task")))
                .andExpect(jsonPath("$.priority", is(1)));
    }

    @Test
    @WithMockUser(roles = "USER")
    void getTaskById_WithInvalidId_ShouldReturnNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/tasks/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createTask_WithValidData_ShouldCreateTask() throws Exception {
        TaskRequest taskRequest = new TaskRequest("New Task", 2L, 1L, PENDING.name(), LocalDate.now().plusDays(2));

        mockMvc.perform(post("/api/v1/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(taskRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description", is("New Task")))
                .andExpect(jsonPath("$.priority", is(2)));
    }

    @Test
    @WithMockUser(roles = "USER")
    void createTask_WithoutAdminRole_ShouldReturnForbidden() throws Exception {
        TaskRequest taskRequest = new TaskRequest("New Task", 2L, 1L, IN_PROGRESS.name(), LocalDate.now().plusDays(2));

        mockMvc.perform(post("/api/v1/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(taskRequest)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "USER")
    void updateTask_WithValidId_ShouldUpdateTask() throws Exception {
        TaskRequest updateRequest = new TaskRequest("Updated Task", 3L, 1L, COMPLETED.name(), LocalDate.now().plusDays(3));

        mockMvc.perform(put("/api/v1/tasks/{id}", task.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description", is("Updated Task")))
                .andExpect(jsonPath("$.priority", is(3)));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteTask_WithValidId_ShouldDeleteTask() throws Exception {
        mockMvc.perform(delete("/api/v1/tasks/{id}", task.getId()))
                .andExpect(status().isOk());

        // Verify the task was deleted
        mockMvc.perform(get("/api/v1/tasks/{id}", task.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "USER")
    void getTasksByPriority_ShouldReturnFilteredTasks() throws Exception {
        // Create another task with different priority
        Task highPriorityTask = new Task(1L, "High Priority Task", 5L, CANCELLED.name(), LocalDate.now().plusDays(1));
        taskRepository.save(highPriorityTask);

        mockMvc.perform(get("/api/v1/tasks/priority/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].description", is("High Priority Task")));
    }

    @Test
    @WithMockUser(roles = "USER")
    void searchTasks_ShouldReturnMatchingTasks() throws Exception {
        mockMvc.perform(get("/api/v1/tasks/search")
                        .param("keyword", "Test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].description", is("Test Task")));
    }

    @Test
    @WithMockUser(roles = "USER")
    void getHighPriorityTasks_ShouldReturnHighPriorityTasks() throws Exception {
        // Create a high priority task
        Task highPriorityTask = new Task(1L, "High Priority Task", 6L, IN_PROGRESS.name(), LocalDate.now().plusDays(1));
        taskRepository.save(highPriorityTask);

        mockMvc.perform(get("/api/v1/tasks/high-priority")
                        .param("minPriority", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].description", is("High Priority Task")));
    }
}