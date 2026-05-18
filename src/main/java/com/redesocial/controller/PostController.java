package com.redesocial.controller;

import com.redesocial.dto.request.PostCreateRequest;
import com.redesocial.dto.request.PostUpdateRequest;
import com.redesocial.dto.response.PageResponse;
import com.redesocial.dto.response.PostResponse;
import com.redesocial.service.PostService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @PostMapping
    public ResponseEntity<PostResponse> create(@Valid @RequestBody PostCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(postService.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PostResponse> findById(
        @PathVariable Long id,
        // viewerId opcional para saber se o usuario logado ja curtiu o post
        @RequestParam(required = false) Long viewerId
    ) {
        return ResponseEntity.ok(postService.findById(id, viewerId));
    }

    @GetMapping
    public ResponseEntity<PageResponse<PostResponse>> findAll(
        @RequestParam(required = false) Long viewerId,
        @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(postService.findAll(viewerId, pageable));
    }

    // Posts de um usuario especifico
    @GetMapping("/user/{userId}")
    public ResponseEntity<PageResponse<PostResponse>> findByUser(
        @PathVariable Long userId,
        @RequestParam(required = false) Long viewerId,
        @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(postService.findByUser(userId, viewerId, pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PostResponse> update(
        @PathVariable Long id,
        @RequestParam Long requesterId,
        @Valid @RequestBody PostUpdateRequest request
    ) {
        return ResponseEntity.ok(postService.update(id, requesterId, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
        @PathVariable Long id,
        @RequestParam Long requesterId
    ) {
        postService.delete(id, requesterId);
        return ResponseEntity.noContent().build();
    }

    // --- Curtidas ---

    @PostMapping("/{id}/like")
    public ResponseEntity<PostResponse> like(
        @PathVariable Long id,
        @RequestParam Long userId
    ) {
        return ResponseEntity.ok(postService.like(id, userId));
    }

    @DeleteMapping("/{id}/like")
    public ResponseEntity<PostResponse> unlike(
        @PathVariable Long id,
        @RequestParam Long userId
    ) {
        return ResponseEntity.ok(postService.unlike(id, userId));
    }
}
