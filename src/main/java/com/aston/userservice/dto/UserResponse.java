package com.aston.userservice.dto;

import java.time.LocalDateTime;

/**
 * Ответ с данными пользователя. Никогда не содержит внутреннюю entity.
 */
public record UserResponse(
        Long id,
        String name,
        String email,
        Integer age,
        LocalDateTime createdAt
) {
}
