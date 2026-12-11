package com.example.Employee.Management.System.controller;


import com.example.Employee.Management.System.dtos.RegisterRequest;
import com.example.Employee.Management.System.dtos.UserResponse;
import com.example.Employee.Management.System.models.User;
import com.example.Employee.Management.System.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;


@CrossOrigin("http://localhost:4200")
@RestController
@RequestMapping("/user")
public class UserController
{
    private final UserService userService;
    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    public UserController(UserService userService)
    {
        this.userService = userService;
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> updateUser(@PathVariable UUID id, @RequestBody Map<String, Object> updates)
    {
        return userService.updateUser(id, updates);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public List<UserResponse> getUsers()
    {
        return userService.getAllUsers().stream().map(user -> new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getUsername(), user.getRole())).toList();
    }

    @GetMapping("/{user_id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public UserResponse getUserById(@PathVariable UUID user_id)
    {
        User user = userService.findById(user_id);
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getUsername(), user.getRole());
    }

    @PostMapping("/register")
    @PreAuthorize("hasAnyAuthority('ADMIN','MANAGER')")
    public ResponseEntity<?> createUser(@Valid @RequestBody RegisterRequest request)
    {
        String token = userService.registerUser(request);
        logger.info("JWT token generated successfully for user: {}", request.getUsername());
        return ResponseEntity.ok(Collections.singletonMap("token", token));
    }


}
