package com.redesocial.dto.response;

import com.redesocial.entity.User;

import java.time.LocalDateTime;

public record UserResponse(
    Long id,
    String username,
    String email,
    String bio,
    String avatarUrl,
    long followersCount,
    long followingCount,
    long postsCount,
    LocalDateTime createdAt
) {
    // Construtor de conveniencia para mapear a entidade sem precisar de um mapper externo
    public static UserResponse from(User user, long followersCount, long followingCount, long postsCount) {
        return new UserResponse(
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.getBio(),
            user.getAvatarUrl(),
            followersCount,
            followingCount,
            postsCount,
            user.getCreatedAt()
        );
    }
}
