package com.example.bookstore;

import com.example.bookstore.Dtos.RoleRequest;
import com.example.bookstore.Dtos.UserResponse;
import com.example.bookstore.Entities.AppUser;
import com.example.bookstore.Repositories.UserRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/** ADMIN-only user management (access rule is configured in {@link SecurityConfig}). */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository users;

    public UserController(UserRepository users) {
        this.users = users;
    }

    @GetMapping
    public List<UserResponse> list() {
        return users.findAll().stream().map(UserController::toResponse).toList();
    }

    @PutMapping("/{id}/role")
    public UserResponse setRole(@PathVariable Long id, @Valid @RequestBody RoleRequest request) {
        AppUser user = users.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        user.role = request.role();
        return toResponse(users.save(user));
    }

    private static UserResponse toResponse(AppUser u) {
        return new UserResponse(u.id, u.email, u.role);
    }
}
