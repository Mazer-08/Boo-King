package com.bookmyshow.userservice.dto;

import com.bookmyshow.userservice.entity.User;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * UserResponse DTO — uses the Builder Pattern.
 *
 * WHY Builder Pattern here?
 *   This class has 6 fields. Without Builder:
 *     new UserResponse(1L, "Alice", "alice@email.com", "9999", "USER", time)
 *   With Builder:
 *     UserResponse.builder().id(1L).name("Alice").email("alice@email.com").build()
 *
 *   Builder advantages:
 *   1. Named parameters — you know WHAT each value is
 *   2. Optional fields — skip fields you don't need without null placeholders
 *   3. Immutable result — builder constructs then you can't mutate it
 *   4. Open/Closed: adding a new field doesn't break existing callers
 *
 * @Builder from Lombok generates the builder automatically.
 * The static factory method `from(User)` is a convenience mapper.
 */
@Data
@Builder
public class UserResponse {

    private Long id;
    private String name;
    private String email;
    private String phone;
    private String role;
    private LocalDateTime createdAt;

    // Static factory: converts a User entity to a UserResponse DTO
    public static UserResponse from(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole().name())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
