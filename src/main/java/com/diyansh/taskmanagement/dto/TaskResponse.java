package com.diyansh.taskmanagement.dto;

import com.diyansh.taskmanagement.domain.TaskStatus;

import java.time.LocalDate;

public record TaskResponse(
        String id,

        String title,

        String description,

        TaskStatus status,

        LocalDate dueDate
) {
}
