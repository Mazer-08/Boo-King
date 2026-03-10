package com.bookmyshow.userservice.repository;

import com.bookmyshow.userservice.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * UserRepository extends JpaRepository<User, Long>.
 *
 * WHY JpaRepository?
 *   Spring Data JPA generates the implementation at runtime using proxies.
 *   You get save(), findById(), findAll(), delete() etc. for FREE.
 *   No boilerplate DAO code needed.
 *
 * WHY Optional<User>?
 *   Forces the caller to handle the "user not found" case explicitly.
 *   Avoids NullPointerExceptions. Use .orElseThrow() to get the value or throw.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Spring Data JPA generates SELECT * FROM users WHERE email = ? at runtime
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}
