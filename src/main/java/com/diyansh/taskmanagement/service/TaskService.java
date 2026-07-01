package com.diyansh.taskmanagement.service;


import com.diyansh.taskmanagement.dto.CreateTaskRequest;
import com.diyansh.taskmanagement.dto.TaskResponse;
import com.diyansh.taskmanagement.dto.UpdateTaskRequest;

import java.util.List;

/**
 * Defines the business operations for managing tasks.
 */
public interface TaskService {

    /**
     * Creates a new task.
     *
     * @param request the task creation request
     * @return the created task
     */
    TaskResponse createTask(CreateTaskRequest request);

    /**
     * Retrieves a task by its unique identifier.
     *
     * @param id the task identifier
     * @return the task if found
     */
    TaskResponse getTask(String id);

    /**
     * Retrieves a task by its unique identifier.
     *
     * @param id the task identifier
     * @param request update request
     * @return TaskResponse
     */
    TaskResponse updateTask(String id, UpdateTaskRequest request);

    /**
     * Deletes an existing task.
     *
     * @param id the identifier of the task to delete
     */
    void deleteTask(String id);

    /**
     * Returns all tasks sorted by due date.
     *
     * @return list of tasks
     */
    List<TaskResponse> getAllTasks();
}