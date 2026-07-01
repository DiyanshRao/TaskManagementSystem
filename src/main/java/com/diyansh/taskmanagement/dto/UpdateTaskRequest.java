package com.diyansh.taskmanagement.dto;

import com.diyansh.taskmanagement.domain.TaskStatus;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

public record UpdateTaskRequest(

        @NotBlank(message = "Title must not be blank")
        String title,

        String description,

        TaskStatus status,

        @Future(message = "Due date must be in the future")
        LocalDate dueDate
) {
}
