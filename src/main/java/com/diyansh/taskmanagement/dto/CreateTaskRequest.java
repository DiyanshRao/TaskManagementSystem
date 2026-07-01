package com.diyansh.taskmanagement.dto;

import com.diyansh.taskmanagement.domain.TaskStatus;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record CreateTaskRequest(
        @NotBlank(message = "Title must not be blank")
        String title,

        String description,

        TaskStatus status,

        @NotNull(message = "Due date is required")
        @Future(message = "Due date must be in the future")
        LocalDate dueDate) {
}
