package com.redesocial.controller;

import com.redesocial.dto.request.UserCreateRequest;
import com.redesocial.dto.request.UserUpdateRequest;
import com.redesocial.dto.response.PageResponse;
import com.redesocial.dto.response.UserResponse;
import com.redesocial.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<UserResponse> create(@Valid @RequestBody UserCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.findById(id));
    }

    @GetMapping
    public ResponseEntity<PageResponse<UserResponse>> findAll(
        @RequestParam(required = false) String search,
        @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        if (search != null && !search.isBlank()) {
            return ResponseEntity.ok(userService.search(search, pageable));
        }
        return ResponseEntity.ok(userService.findAll(pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> update(
        @PathVariable Long id,
        @Valid @RequestBody UserUpdateRequest request
    ) {
        return ResponseEntity.ok(userService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // --- Operacoes de follow ---

    @PostMapping("/{followerId}/follow/{followingId}")
    public ResponseEntity<Void> follow(
        @PathVariable Long followerId,
        @PathVariable Long followingId
    ) {
        userService.follow(followerId, followingId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{followerId}/unfollow/{followingId}")
    public ResponseEntity<Void> unfollow(
        @PathVariable Long followerId,
        @PathVariable Long followingId
    ) {
        userService.unfollow(followerId, followingId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/followers")
    public ResponseEntity<PageResponse<UserResponse>> followers(
        @PathVariable Long id,
        @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(userService.findFollowers(id, pageable));
    }

    @GetMapping("/{id}/following")
    public ResponseEntity<PageResponse<UserResponse>> following(
        @PathVariable Long id,
        @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(userService.findFollowing(id, pageable));
    }
}
