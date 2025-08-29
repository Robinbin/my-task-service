package com.jws.task.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PersonRequest(

        @NotBlank(message = "Person name is mandatory")
        @Size(max = 50, message = "Person name cannot exceed 50 characters") String personName,

        @NotBlank(message = "Email is mandatory")
        @Email(message = "Email should be valid")
        @Size(max = 100, message = "Email cannot exceed 100 characters")
        String email,

        @NotBlank(message = "Status is mandatory")
        @Size(max = 20, message = "Status cannot exceed 20 characters")
        String status
) {
}