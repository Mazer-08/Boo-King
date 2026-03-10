package com.bookmyshow.userservice.security;

import com.bookmyshow.userservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * CustomUserDetailsService — bridges Spring Security with our User entity.
 *
 * WHY NEEDED?
 *   Spring Security needs to know HOW to load a user given a username (email in our case).
 *   We tell it: "look up the user from our users table by email".
 *
 *   This is used by:
 *   1. JwtAuthFilter — to load user and verify JWT token
 *   2. Spring Security's DaoAuthenticationProvider (for form login, if used)
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));
    }
}
