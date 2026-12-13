
package com.airline.reservation.controller;

import com.airline.reservation.entity.User;
import com.airline.reservation.service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // 1. Register a normal user
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody User user) {

        try {
            if (user.getName() == null || user.getName().isBlank()
                    || user.getEmail() == null || user.getEmail().isBlank()
                    || user.getPassword() == null
                    || user.getPassword().isBlank()) {

                return ResponseEntity.badRequest().body(
                        Map.of("error",
                                "Name, email and password are required!")
                );
            }

            User savedUser = userService.registerUser(user);

            return ResponseEntity.status(HttpStatus.CREATED).body(
                    Map.of(
                            "message", "User registered successfully!",
                            "userId", savedUser.getUserId()
                    )
            );

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", e.getMessage())
            );
        }
    }

    // 2. Login user or administrator
    @PostMapping("/login")
    public ResponseEntity<?> loginUser(
            @RequestBody Map<String, String> request,
            HttpServletRequest httpRequest) {

        try {
            String email = request.get("email");
            String password = request.get("password");

            if (email == null || email.isBlank()
                    || password == null || password.isBlank()) {

                return ResponseEntity.badRequest().body(
                        Map.of("error", "Email and password are required!")
                );
            }

            User user = userService.loginUser(email, password);

            // Create a session and change its ID after authentication.
            HttpSession session = httpRequest.getSession(true);
            httpRequest.changeSessionId();

            session.setAttribute("userId", user.getUserId());
            session.setAttribute("userName", user.getName());
            session.setAttribute("userEmail", user.getEmail());
            session.setAttribute("userRole", user.getRole());

            return ResponseEntity.ok(
                    Map.of(
                            "message", "Login successful!",
                            "userId", user.getUserId(),
                            "name", user.getName(),
                            "email", user.getEmail(),
                            "role", user.getRole()
                    )
            );

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("error", "Invalid email or password!")
            );
        }
    }

    // 3. Get currently logged-in user
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("error", "Please login first!")
            );
        }

        return ResponseEntity.ok(
                Map.of(
                        "userId", userId,
                        "name", session.getAttribute("userName"),
                        "email", session.getAttribute("userEmail"),
                        "role", session.getAttribute("userRole")
                )
        );
    }

    // 4. Logout and invalidate session
    @PostMapping("/logout")
    public ResponseEntity<?> logoutUser(HttpSession session) {

        session.invalidate();

        return ResponseEntity.ok(
                Map.of("message", "Logout successful!")
        );
    }

    // 5. Get all users - ADMIN ONLY
    @GetMapping
    public ResponseEntity<?> getAllUsers(HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");
        String role = (String) session.getAttribute("userRole");

        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("error", "Please login first!")
            );
        }

        if (!"ADMIN".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                    Map.of("error", "Admin privileges required!")
            );
        }

        List<User> users = userService.getAllUsers();

        List<Map<String, Object>> response = users.stream()
                .map(user -> Map.<String, Object>of(
                        "userId", user.getUserId(),
                        "name", user.getName(),
                        "email", user.getEmail(),
                        "phone", user.getPhone() == null
                                ? "" : user.getPhone(),
                        "role", user.getRole()
                ))
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }
}
