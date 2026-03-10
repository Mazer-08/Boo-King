package com.bookmyshow.userservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * RegisterRequest DTO (Data Transfer Object).
 *
 * WHY a separate DTO instead of using the entity directly?
 *   1. The User entity has fields the client should never set (e.g., id, createdAt, role).
 *   2. DTOs decouple your API contract from your DB schema. If you rename a column,
 *      you don't need to change your API.
 *   3. Validation (@NotBlank, @Email) lives on the DTO, not the entity.
 *
 * @Valid on the controller method triggers these validations automatically.
 * If any fail, Spring returns a 400 Bad Request before the method even runs.
 */
@Data
public class RegisterRequest {

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    private String phone;
}
