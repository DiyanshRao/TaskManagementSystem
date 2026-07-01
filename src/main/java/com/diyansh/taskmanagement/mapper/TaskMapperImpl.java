package com.diyansh.taskmanagement.mapper;


import com.diyansh.taskmanagement.domain.Task;
import com.diyansh.taskmanagement.domain.TaskStatus;
import com.diyansh.taskmanagement.dto.CreateTaskRequest;
import com.diyansh.taskmanagement.dto.TaskResponse;
import com.diyansh.taskmanagement.dto.UpdateTaskRequest;
import org.springframework.stereotype.Component;

/**
 * Default implementation of TaskMapper.
 */
@Component
public class TaskMapperImpl implements TaskMapper {

    @Override
    public Task toEntity(CreateTaskRequest request, String id, TaskStatus status) {

        return new Task(
                id,
                request.title(),
                request.description(),
                status,
                request.dueDate()
        );
    }

    @Override
    public TaskResponse toResponse(Task task) {

        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getDueDate()
        );
    }

    @Override
    public void updateEntity(UpdateTaskRequest request, Task task) {

        if (request.title() != null) {
            task.setTitle(request.title());
        }

        if (request.description() != null) {
            task.setDescription(request.description());
        }

        if (request.status() != null) {
            task.setStatus(request.status());
        }

        if (request.dueDate() != null) {
            task.setDueDate(request.dueDate());
        }
    }
}