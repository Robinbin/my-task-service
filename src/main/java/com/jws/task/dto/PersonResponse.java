package com.jws.task.dto;

import java.sql.Timestamp;
import java.time.LocalDateTime;

public record PersonResponse(Long id,
                             String personName,
                             String email,
                             String status,
                             Timestamp createdAt,
                             Timestamp updatedAt
) {
}