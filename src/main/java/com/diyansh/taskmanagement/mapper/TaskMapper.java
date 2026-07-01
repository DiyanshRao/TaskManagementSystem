package com.diyansh.taskmanagement.mapper;


import com.diyansh.taskmanagement.domain.Task;
import com.diyansh.taskmanagement.domain.TaskStatus;
import com.diyansh.taskmanagement.dto.CreateTaskRequest;
import com.diyansh.taskmanagement.dto.TaskResponse;
import com.diyansh.taskmanagement.dto.UpdateTaskRequest;

/**
 * Converts between Task domain objects and API DTOs.
 */
public interface TaskMapper {

    /**
     * Creates a Task domain object from a create request.
     * <p>
     * The service is responsible for supplying the generated identifier
     * and the final status value.
     *
     * @param request create request
     * @param id generated identifier
     * @return mapped task
     */
    Task toEntity(CreateTaskRequest request, String id, TaskStatus status);

    /**
     * Converts a Task domain object into an API response.
     *
     * @param task domain object
     * @return response DTO
     */
    TaskResponse toResponse(Task task);

    /**
     * Applies a partial update request onto an existing Task.
     * <p>
     * Only non-null values are copied.
     *
     * @param request update request
     * @param task existing task
     */
    void updateEntity(UpdateTaskRequest request, Task task);
}