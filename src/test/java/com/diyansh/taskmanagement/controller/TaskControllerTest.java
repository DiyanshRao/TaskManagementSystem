package com.diyansh.taskmanagement.controller;

import com.diyansh.taskmanagement.dto.CreateTaskRequest;
import com.diyansh.taskmanagement.dto.TaskResponse;
import com.diyansh.taskmanagement.domain.TaskStatus;
import com.diyansh.taskmanagement.dto.UpdateTaskRequest;
import com.diyansh.taskmanagement.exception.GlobalExceptionHandler;
import com.diyansh.taskmanagement.exception.TaskNotFoundException;
import com.diyansh.taskmanagement.service.TaskService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@WebMvcTest(TaskController.class)
@Import(GlobalExceptionHandler.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private TaskService taskService;

    @Test
    void shouldCreateTaskSuccessfully() throws Exception {

        // Given

        CreateTaskRequest request = new CreateTaskRequest(
                "Learn Spring Boot",
                "Complete controller layer",
                TaskStatus.PENDING,
                LocalDate.now().plusDays(5)
        );

        TaskResponse response = new TaskResponse(
                "task-123",
                "Learn Spring Boot",
                "Complete controller layer",
                TaskStatus.PENDING,
                LocalDate.now().plusDays(5)
        );

        when(taskService.createTask(any(CreateTaskRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value("task-123"))
                .andExpect(jsonPath("$.title").value("Learn Spring Boot"))
                .andExpect(jsonPath("$.description").value("Complete controller layer"))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.dueDate")
                        .value(LocalDate.now().plusDays(5).toString()));

        verify(taskService).createTask(any(CreateTaskRequest.class));
    }

    @Test
    void shouldReturnBadRequestWhenCreateRequestIsInvalid() throws Exception {

        // Given
        CreateTaskRequest request = new CreateTaskRequest(
                "",                          // Invalid: @NotBlank
                "Complete controller layer",
                TaskStatus.PENDING,
                LocalDate.now().minusDays(1) // Invalid: @Future
        );

        // When & Then
        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Request validation failed."))
                .andExpect(jsonPath("$.validationErrors.title").exists())
                .andExpect(jsonPath("$.validationErrors.dueDate").exists());

        verifyNoInteractions(taskService);
    }

    @Test
    void shouldReturnTaskById() throws Exception {

        // Given
        String taskId = "task-123";

        TaskResponse response = new TaskResponse(
                taskId,
                "Learn Spring Boot",
                "Complete controller tests",
                TaskStatus.IN_PROGRESS,
                LocalDate.now().plusDays(5)
        );

        when(taskService.getTask(taskId))
                .thenReturn(response);

        // When & Then
        mockMvc.perform(get("/tasks/{id}", taskId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(taskId))
                .andExpect(jsonPath("$.title").value("Learn Spring Boot"))
                .andExpect(jsonPath("$.description").value("Complete controller tests"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.dueDate")
                        .value(LocalDate.now().plusDays(5).toString()));

        verify(taskService).getTask(taskId);
    }

    @Test
    void shouldReturnNotFoundWhenTaskDoesNotExist() throws Exception {

        // Given
        String taskId = "task-123";

        when(taskService.getTask(taskId))
                .thenThrow(new TaskNotFoundException(
                        "Task with id '" + taskId + "' not found."
                ));

        // When & Then
        mockMvc.perform(get("/tasks/{id}", taskId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message")
                        .value("Task with id 'task-123' not found."))
                .andExpect(jsonPath("$.path")
                        .value("/tasks/task-123"));

        verify(taskService).getTask(taskId);
    }

    @Test
    void shouldUpdateTaskSuccessfully() throws Exception {

        // Given
        String taskId = "task-123";

        UpdateTaskRequest request = new UpdateTaskRequest(
                "Updated Title",
                "Updated Description",
                TaskStatus.IN_PROGRESS,
                LocalDate.now().plusDays(10)
        );

        TaskResponse response = new TaskResponse(
                taskId,
                "Updated Title",
                "Updated Description",
                TaskStatus.IN_PROGRESS,
                LocalDate.now().plusDays(10)
        );

        when(taskService.updateTask(eq(taskId), any(UpdateTaskRequest.class)))
                .thenReturn(response);

        // When & Then
        mockMvc.perform(put("/tasks/{id}", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(taskId))
                .andExpect(jsonPath("$.title").value("Updated Title"))
                .andExpect(jsonPath("$.description").value("Updated Description"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.dueDate")
                        .value(LocalDate.now().plusDays(10).toString()));

        verify(taskService).updateTask(eq(taskId), any(UpdateTaskRequest.class));
    }

    @Test
    void shouldReturnBadRequestWhenUpdateRequestIsInvalid() throws Exception {

        UpdateTaskRequest request = new UpdateTaskRequest(
                "",
                "Updated Description",
                TaskStatus.IN_PROGRESS,
                LocalDate.now().minusDays(1)
        );

        mockMvc.perform(put("/tasks/{id}", "task-123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.validationErrors.title").exists())
                .andExpect(jsonPath("$.validationErrors.dueDate").exists());

        verifyNoInteractions(taskService);
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingNonExistingTask() throws Exception {

        String taskId = "task-123";

        UpdateTaskRequest request = new UpdateTaskRequest(
                "Updated Title",
                "Updated Description",
                TaskStatus.IN_PROGRESS,
                LocalDate.now().plusDays(5)
        );

        when(taskService.updateTask(eq(taskId), any(UpdateTaskRequest.class)))
                .thenThrow(new TaskNotFoundException(
                        "Task with id '" + taskId + "' not found."
                ));

        mockMvc.perform(put("/tasks/{id}", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message")
                        .value("Task with id 'task-123' not found."));

        verify(taskService).updateTask(eq(taskId), any(UpdateTaskRequest.class));
    }

    @Test
    void shouldDeleteTaskSuccessfully() throws Exception {

        String taskId = "task-123";

        mockMvc.perform(delete("/tasks/{id}", taskId))
                .andExpect(status().isNoContent());

        verify(taskService).deleteTask(taskId);
    }

    @Test
    void shouldReturnNotFoundWhenDeletingNonExistingTask() throws Exception {

        String taskId = "task-123";

        doThrow(new TaskNotFoundException(
                "Task with id '" + taskId + "' not found."
        )).when(taskService).deleteTask(taskId);

        mockMvc.perform(delete("/tasks/{id}", taskId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message")
                        .value("Task with id 'task-123' not found."));

        verify(taskService).deleteTask(taskId);
    }

    @Test
    void shouldReturnAllTasks() throws Exception {

        List<TaskResponse> tasks = List.of(
                new TaskResponse(
                        "1",
                        "Task One",
                        "Description One",
                        TaskStatus.PENDING,
                        LocalDate.now().plusDays(1)
                ),
                new TaskResponse(
                        "2",
                        "Task Two",
                        "Description Two",
                        TaskStatus.IN_PROGRESS,
                        LocalDate.now().plusDays(2)
                )
        );

        when(taskService.getAllTasks()).thenReturn(tasks);

        mockMvc.perform(get("/tasks"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value("1"))
                .andExpect(jsonPath("$[0].title").value("Task One"))
                .andExpect(jsonPath("$[1].id").value("2"))
                .andExpect(jsonPath("$[1].status").value("IN_PROGRESS"));

        verify(taskService).getAllTasks();
    }

    @Test
    void shouldReturnEmptyListWhenNoTasksExist() throws Exception {

        when(taskService.getAllTasks())
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/tasks"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(0));

        verify(taskService).getAllTasks();
    }
}