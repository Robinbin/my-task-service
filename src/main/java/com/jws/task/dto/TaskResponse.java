package com.jws.task.dto;

public record TaskResponse(
        Long id,
        String description,
        Long priority
) {
}