package com.bookmyshow.userservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * CHECKPOINT: What you should understand after Phase 1
 * - Concept 1: Spring Security Filter Chain — every request passes JwtAuthFilter
 *   BEFORE reaching the controller. Authentication is cross-cutting concern.
 * - Concept 2: JWT is STATELESS — the server stores NO session. The token itself
 *   contains all needed info (userId, role, expiry). Server just validates the signature.
 * - Concept 3: Builder Pattern on UserResponse — compare:
 *     new UserResponse(id, name, email, phone, role, createdAt)  // confusing, order matters
 *   vs
 *     UserResponse.builder().name("X").email("Y").build()        // clear, order doesn't matter
 * - Concept 4: BCrypt is a one-way hash. You can VERIFY a password but never DECRYPT it.
 *   This means even if the DB is leaked, passwords are safe.
 * - Try this: Remove @Transactional from UserService.register() and throw a RuntimeException
 *   halfway through. Check if the user was partially saved to the DB.
 */
@SpringBootApplication
public class UserServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
    }
}
