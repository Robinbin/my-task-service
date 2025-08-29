package com.jws.task.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record TaskRequest(
        @NotBlank(message = "Description is mandatory")
        @Size(max = 200, message = "Description cannot exceed 200 characters")
        String description,
        Long priority,
        Long personId,
        String status,
        LocalDate dueDate
) {
}
