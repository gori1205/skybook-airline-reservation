
package com.airline.reservation.service;

import com.airline.reservation.entity.User;
import com.airline.reservation.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Register a new normal user
    public User registerUser(User user) {

        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new RuntimeException("Email is required!");
        }

        if (user.getPassword() == null || user.getPassword().isBlank()) {
            throw new RuntimeException("Password is required!");
        }

        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already registered!");
        }

        // Never allow public registration to create an admin.
        user.setRole("USER");

        // Encrypt password using BCrypt.
        user.setPassword(
                passwordEncoder.encode(user.getPassword())
        );

        return userRepository.save(user);
    }

    // User and Admin Login
    public User loginUser(String email, String password) {

        User user = getUserByEmail(email);

        if (password == null ||
                !passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid email or password!");
        }

        return user;
    }

    // Find user by email
    public User getUserByEmail(String email) {

        if (email == null || email.isBlank()) {
            throw new RuntimeException("Email is required!");
        }

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found!")
                );
    }

    // Get user by ID
    public User getUserById(Long userId) {

        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found!")
                );
    }

    // Get all users (must be restricted to admins at controller level)
    public List<User> getAllUsers() {

        return userRepository.findAll();
    }
    // Create administrator account
public User createAdmin(User admin) {

    if (admin.getEmail() == null || admin.getEmail().isBlank()
            || admin.getPassword() == null
            || admin.getPassword().isBlank()) {
        throw new RuntimeException("Admin email and password are required!");
    }

    if (userRepository.existsByEmail(admin.getEmail())) {
        throw new RuntimeException("Email already registered!");
    }

    admin.setRole("ADMIN");

    admin.setPassword(
            passwordEncoder.encode(admin.getPassword())
    );

    return userRepository.save(admin);
}

}
