package com.redesocial.controller;

import com.redesocial.dto.response.PageResponse;
import com.redesocial.dto.response.PostResponse;
import com.redesocial.service.FeedService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/feed")
public class FeedController {

    private final FeedService feedService;

    public FeedController(FeedService feedService) {
        this.feedService = feedService;
    }

    // Retorna o feed personalizado do usuario: posts de quem ele segue
    @GetMapping("/{userId}")
    public ResponseEntity<PageResponse<PostResponse>> getFeed(
        @PathVariable Long userId,
        @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(feedService.getFeed(userId, pageable));
    }
}
