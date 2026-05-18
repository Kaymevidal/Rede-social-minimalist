package com.redesocial.dto.response;

import com.redesocial.entity.Post;

import java.time.LocalDateTime;

public record PostResponse(
    Long id,
    String content,
    String imageUrl,
    Long authorId,
    String authorUsername,
    String authorAvatarUrl,
    int likesCount,
    boolean likedByViewer,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public static PostResponse from(Post post, boolean likedByViewer) {
        return new PostResponse(
            post.getId(),
            post.getContent(),
            post.getImageUrl(),
            post.getAuthor().getId(),
            post.getAuthor().getUsername(),
            post.getAuthor().getAvatarUrl(),
            post.getLikesCount(),
            likedByViewer,
            post.getCreatedAt(),
            post.getUpdatedAt()
        );
    }

    // Sobrecarga sem contexto de viewer (ex: listagens publicas)
    public static PostResponse from(Post post) {
        return from(post, false);
    }
}
