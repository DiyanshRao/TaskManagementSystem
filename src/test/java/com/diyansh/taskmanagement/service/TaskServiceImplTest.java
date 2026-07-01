package com.diyansh.taskmanagement.service;


import com.diyansh.taskmanagement.domain.Task;
import com.diyansh.taskmanagement.domain.TaskStatus;
import com.diyansh.taskmanagement.dto.CreateTaskRequest;
import com.diyansh.taskmanagement.dto.TaskResponse;
import com.diyansh.taskmanagement.dto.UpdateTaskRequest;
import com.diyansh.taskmanagement.exception.TaskNotFoundException;
import com.diyansh.taskmanagement.mapper.TaskMapper;
import com.diyansh.taskmanagement.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceImplTest {

    @Mock
    private TaskRepository repository;

    @Mock
    private TaskMapper mapper;

    @InjectMocks
    private TaskServiceImpl service;

    @Test
    void shouldCreateTaskSuccessfully() {

        // Given
        CreateTaskRequest request = new CreateTaskRequest(
                "Prepare coding challenge",
                "Implement createTask()",
                TaskStatus.IN_PROGRESS,
                LocalDate.now().plusDays(7)
        );

        when(mapper.toEntity(
                any(CreateTaskRequest.class),
                anyString(),
                any(TaskStatus.class)))
                .thenAnswer(invocation -> new Task(
                        invocation.getArgument(1), // generated UUID
                        request.title(),
                        request.description(),
                        invocation.getArgument(2),
                        request.dueDate()
                ));

        when(repository.save(any(Task.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(mapper.toResponse(any(Task.class)))
                .thenAnswer(invocation -> {
                    Task task = invocation.getArgument(0);

                    return new TaskResponse(
                            task.getId(),
                            task.getTitle(),
                            task.getDescription(),
                            task.getStatus(),
                            task.getDueDate()
                    );
                });

        // When
        TaskResponse response = service.createTask(request);

        // Then
        assertNotNull(response);
        assertNotNull(response.id());
        assertFalse(response.id().isBlank());

        assertEquals(request.title(), response.title());
        assertEquals(request.description(), response.description());
        assertEquals(TaskStatus.IN_PROGRESS, response.status());
        assertEquals(request.dueDate(), response.dueDate());

        ArgumentCaptor<Task> taskCaptor = ArgumentCaptor.forClass(Task.class);

        verify(repository).save(taskCaptor.capture());

        Task persistedTask = taskCaptor.getValue();

        assertNotNull(persistedTask.getId());
        assertFalse(persistedTask.getId().isBlank());

        assertEquals(request.title(), persistedTask.getTitle());
        assertEquals(request.description(), persistedTask.getDescription());
        assertEquals(TaskStatus.IN_PROGRESS, persistedTask.getStatus());
        assertEquals(request.dueDate(), persistedTask.getDueDate());

        verify(mapper).toEntity(any(CreateTaskRequest.class), anyString(), any(TaskStatus.class));
        verify(repository).save(any(Task.class));
        verify(mapper).toResponse(any(Task.class));
    }

    @Test
    void shouldDefaultStatusToPendingWhenStatusIsOmitted() {

        CreateTaskRequest request = new CreateTaskRequest(
                "Prepare coding challenge",
                "Implement service layer",
                null,
                LocalDate.now().plusDays(7)
        );

        Task mappedTask = new Task(
                null,
                request.title(),
                request.description(),
                TaskStatus.PENDING,
                request.dueDate()
        );

        Task savedTask = new Task(
                "generated-id",
                request.title(),
                request.description(),
                TaskStatus.PENDING,
                request.dueDate()
        );

        TaskResponse expectedResponse = new TaskResponse(
                "generated-id",
                request.title(),
                request.description(),
                TaskStatus.PENDING,
                request.dueDate()
        );

        when(mapper.toEntity(any(CreateTaskRequest.class), anyString(), eq(TaskStatus.PENDING)))
                .thenReturn(mappedTask);

        when(repository.save(any(Task.class)))
                .thenReturn(savedTask);

        when(mapper.toResponse(savedTask))
                .thenReturn(expectedResponse);

        // When
        TaskResponse response = service.createTask(request);

        // Then
        assertNotNull(response);
        assertEquals(TaskStatus.PENDING, response.status());

        ArgumentCaptor<Task> taskCaptor = ArgumentCaptor.forClass(Task.class);
        verify(repository).save(taskCaptor.capture());

        Task persistedTask = taskCaptor.getValue();

        assertEquals(TaskStatus.PENDING, persistedTask.getStatus());
    }

    @Test
    void shouldPreserveExplicitStatusWhenProvided() {
        // Given
        CreateTaskRequest request = new CreateTaskRequest(
                "Prepare coding challenge",
                "Implement service layer",
                TaskStatus.IN_PROGRESS,
                LocalDate.now().plusDays(7)
        );

        Task mappedTask = new Task(
                null,
                request.title(),
                request.description(),
                TaskStatus.IN_PROGRESS,
                request.dueDate()
        );

        Task savedTask = new Task(
                "generated-id",
                request.title(),
                request.description(),
                TaskStatus.IN_PROGRESS,
                request.dueDate()
        );

        TaskResponse expectedResponse = new TaskResponse(
                "generated-id",
                request.title(),
                request.description(),
                TaskStatus.IN_PROGRESS,
                request.dueDate()
        );

        when(mapper.toEntity(
                any(CreateTaskRequest.class),
                anyString(),
                eq(TaskStatus.IN_PROGRESS)))
                .thenReturn(mappedTask);

        when(repository.save(any(Task.class)))
                .thenReturn(savedTask);

        when(mapper.toResponse(savedTask))
                .thenReturn(expectedResponse);

        // When
        TaskResponse response = service.createTask(request);

        // Then
        assertNotNull(response);
        assertEquals(TaskStatus.IN_PROGRESS, response.status());

        ArgumentCaptor<Task> taskCaptor = ArgumentCaptor.forClass(Task.class);
        verify(repository).save(taskCaptor.capture());

        Task persistedTask = taskCaptor.getValue();

        assertEquals(TaskStatus.IN_PROGRESS, persistedTask.getStatus());
        assertNotEquals(TaskStatus.PENDING, persistedTask.getStatus());
    }

    @Test
    void shouldAssignGeneratedIdentifierBeforeSavingTask() {
        // Given
        CreateTaskRequest request = new CreateTaskRequest(
                "Prepare coding challenge",
                "Implement service layer",
                TaskStatus.PENDING,
                LocalDate.now().plusDays(7)
        );

        when(mapper.toEntity(
                any(CreateTaskRequest.class),
                anyString(),
                any(TaskStatus.class)))
                .thenAnswer(invocation -> new Task(
                        invocation.getArgument(1), // generated UUID
                        request.title(),
                        request.description(),
                        invocation.getArgument(2), // resolved status
                        request.dueDate()
                ));

        when(repository.save(any(Task.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(mapper.toResponse(any(Task.class)))
                .thenAnswer(invocation -> {
                    Task task = invocation.getArgument(0);
                    return new TaskResponse(
                            task.getId(),
                            task.getTitle(),
                            task.getDescription(),
                            task.getStatus(),
                            task.getDueDate()
                    );
                });

        // When
        TaskResponse response = service.createTask(request);

        // Then
        ArgumentCaptor<Task> taskCaptor = ArgumentCaptor.forClass(Task.class);

        verify(repository).save(taskCaptor.capture());

        Task persistedTask = taskCaptor.getValue();

        assertNotNull(persistedTask.getId());
        assertFalse(persistedTask.getId().isBlank());

        // Verify the same generated ID flows through the application
        assertEquals(persistedTask.getId(), response.id());

        assertEquals(request.title(), persistedTask.getTitle());
        assertEquals(request.description(), persistedTask.getDescription());
        assertEquals(TaskStatus.PENDING, persistedTask.getStatus());
        assertEquals(request.dueDate(), persistedTask.getDueDate());

        verify(mapper).toEntity(any(CreateTaskRequest.class), anyString(), any(TaskStatus.class));
        verify(repository).save(any(Task.class));
        verify(mapper).toResponse(any(Task.class));
    }

    @Test
    void shouldReturnTaskWhenTaskExists() {
        // Given
        String taskId = "task-123";

        Task task = new Task(
                taskId,
                "Prepare coding challenge",
                "Implement getTask()",
                TaskStatus.IN_PROGRESS,
                LocalDate.now().plusDays(7)
        );

        TaskResponse expectedResponse = new TaskResponse(
                taskId,
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getDueDate()
        );

        when(repository.findById(taskId))
                .thenReturn(Optional.of(task));

        when(mapper.toResponse(task))
                .thenReturn(expectedResponse);

        // When
        TaskResponse response = service.getTask(taskId);

        // Then
        assertNotNull(response);
        assertEquals(taskId, response.id());
        assertEquals(task.getTitle(), response.title());
        assertEquals(task.getDescription(), response.description());
        assertEquals(task.getStatus(), response.status());
        assertEquals(task.getDueDate(), response.dueDate());

        verify(repository).findById(taskId);
    }

    @Test
    void shouldUpdateTaskSuccessfully() {
        // Given
        String taskId = "task-123";

        Task existingTask = new Task(
                taskId,
                "Old Title",
                "Old Description",
                TaskStatus.PENDING,
                LocalDate.now().plusDays(5)
        );

        UpdateTaskRequest request = new UpdateTaskRequest(
                "New Title",
                "New Description",
                TaskStatus.IN_PROGRESS,
                LocalDate.now().plusDays(10)
        );

        when(repository.findById(taskId))
                .thenReturn(Optional.of(existingTask));

        doAnswer(invocation -> {
            UpdateTaskRequest updateRequest = invocation.getArgument(0);
            Task task = invocation.getArgument(1);

            if (updateRequest.title() != null) {
                task.setTitle(updateRequest.title());
            }

            if (updateRequest.description() != null) {
                task.setDescription(updateRequest.description());
            }

            if (updateRequest.status() != null) {
                task.setStatus(updateRequest.status());
            }

            if (updateRequest.dueDate() != null) {
                task.setDueDate(updateRequest.dueDate());
            }

            return null;
        }).when(mapper).updateEntity(any(UpdateTaskRequest.class), any(Task.class));

        when(repository.save(any(Task.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(mapper.toResponse(any(Task.class)))
                .thenAnswer(invocation -> {
                    Task task = invocation.getArgument(0);

                    return new TaskResponse(
                            task.getId(),
                            task.getTitle(),
                            task.getDescription(),
                            task.getStatus(),
                            task.getDueDate()
                    );
                });

        // When
        TaskResponse response = service.updateTask(taskId, request);

        // Then
        assertNotNull(response);
        assertEquals("New Title", response.title());
        assertEquals("New Description", response.description());
        assertEquals(TaskStatus.IN_PROGRESS, response.status());
        assertEquals(LocalDate.now().plusDays(10), response.dueDate());

        ArgumentCaptor<Task> taskCaptor = ArgumentCaptor.forClass(Task.class);

        verify(repository).save(taskCaptor.capture());

        Task updatedTask = taskCaptor.getValue();

        assertEquals("New Title", updatedTask.getTitle());
        assertEquals("New Description", updatedTask.getDescription());
        assertEquals(TaskStatus.IN_PROGRESS, updatedTask.getStatus());
        assertEquals(LocalDate.now().plusDays(10), updatedTask.getDueDate());

        verify(repository).findById(taskId);
        verify(mapper).updateEntity(request, existingTask);
        verify(repository).save(existingTask);
        verify(mapper).toResponse(existingTask);
    }

    @Test
    void shouldThrowTaskNotFoundExceptionWhenUpdatingNonExistingTask() {
        // Given
        String taskId = "task-123";

        UpdateTaskRequest request = new UpdateTaskRequest(
                "Updated Title",
                "Updated Description",
                TaskStatus.IN_PROGRESS,
                LocalDate.now().plusDays(10)
        );

        when(repository.findById(taskId))
                .thenReturn(Optional.empty());

        // When & Then
        TaskNotFoundException exception = assertThrows(
                TaskNotFoundException.class,
                () -> service.updateTask(taskId, request)
        );

        assertEquals(
                "Task with id 'task-123' not found.",
                exception.getMessage()
        );

        verify(repository).findById(taskId);
        verify(repository, never()).save(any(Task.class));
        verifyNoInteractions(mapper);
    }

    @Test
    void shouldDeleteTaskSuccessfully() {

        // Given
        String taskId = "task-123";

        Task task = new Task(
                taskId,
                "Task",
                "Description",
                TaskStatus.PENDING,
                LocalDate.now().plusDays(5)
        );

        when(repository.findById(taskId))
                .thenReturn(Optional.of(task));

        // When
        service.deleteTask(taskId);

        // Then
        verify(repository).findById(taskId);
        verify(repository).deleteById(taskId);
    }

    @Test
    void shouldThrowTaskNotFoundExceptionWhenDeletingNonExistingTask() {

        // Given
        String taskId = "task-123";

        when(repository.findById(taskId))
                .thenReturn(Optional.empty());

        // When & Then
        assertThrows(
                TaskNotFoundException.class,
                () -> service.deleteTask(taskId)
        );

        verify(repository).findById(taskId);
        verify(repository, never()).deleteById(anyString());
    }

    @Test
    void shouldReturnEmptyListWhenNoTasksExist() {

        // Given
        when(repository.findAll())
                .thenReturn(Collections.emptyList());

        // When
        List<TaskResponse> response = service.getAllTasks();

        // Then
        assertNotNull(response);
        assertTrue(response.isEmpty());

        verify(repository).findAll();
    }

    @Test
    void shouldReturnTasksSortedByDueDate() {

        // Given
        Task task1 = new Task(
                "1",
                "Task 1",
                "",
                TaskStatus.PENDING,
                LocalDate.of(2026, 7, 10)
        );

        Task task2 = new Task(
                "2",
                "Task 2",
                "",
                TaskStatus.PENDING,
                LocalDate.of(2026, 7, 2)
        );

        Task task3 = new Task(
                "3",
                "Task 3",
                "",
                TaskStatus.PENDING,
                LocalDate.of(2026, 7, 5)
        );

        when(repository.findAll())
                .thenReturn(List.of(task1, task2, task3));

        when(mapper.toResponse(any(Task.class)))
                .thenAnswer(invocation -> {
                    Task task = invocation.getArgument(0);

                    return new TaskResponse(
                            task.getId(),
                            task.getTitle(),
                            task.getDescription(),
                            task.getStatus(),
                            task.getDueDate()
                    );
                });

        // When
        List<TaskResponse> response = service.getAllTasks();

        // Then
        assertEquals(3, response.size());

        assertEquals("2", response.get(0).id());
        assertEquals("3", response.get(1).id());
        assertEquals("1", response.get(2).id());
    }
}