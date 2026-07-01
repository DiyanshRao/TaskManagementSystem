package com.diyansh.taskmanagement.service;

import com.diyansh.taskmanagement.domain.Task;
import com.diyansh.taskmanagement.domain.TaskStatus;
import com.diyansh.taskmanagement.dto.CreateTaskRequest;
import com.diyansh.taskmanagement.dto.TaskResponse;
import com.diyansh.taskmanagement.dto.UpdateTaskRequest;
import com.diyansh.taskmanagement.exception.TaskNotFoundException;
import com.diyansh.taskmanagement.mapper.TaskMapper;
import com.diyansh.taskmanagement.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Default implementation of {@link TaskService}.
 */
@Service
public class TaskServiceImpl implements TaskService {

    private final TaskRepository repository;
    private final TaskMapper mapper;

    public TaskServiceImpl(TaskRepository repository, TaskMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public TaskResponse createTask(CreateTaskRequest request) {

        TaskStatus status = request.status() != null
                ? request.status()
                : TaskStatus.PENDING;

        String taskId = UUID.randomUUID().toString();

        Task task = mapper.toEntity(request, taskId, status);

        Task savedTask = repository.save(task);

        return mapper.toResponse(savedTask);
    }

    @Override
    public TaskResponse getTask(String id) {
        return mapper.toResponse(findTaskOrThrow(id));
    }

    @Override
    public TaskResponse updateTask(String id, UpdateTaskRequest request) {

        Task task = findTaskOrThrow(id);

        mapper.updateEntity(request, task);

        return mapper.toResponse(repository.save(task));
    }

    @Override
    public void deleteTask(String id) {
        findTaskOrThrow(id);

        repository.deleteById(id);
    }

    @Override
    public List<TaskResponse> getAllTasks() {

        return repository.findAll()
                .stream()
                .sorted(Comparator.comparing(Task::getDueDate))
                .map(mapper::toResponse)
                .toList();
    }

    private Task findTaskOrThrow(String id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new TaskNotFoundException(
                                "Task with id '" + id + "' not found."
                        ));
    }
}