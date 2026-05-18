package com.redesocial.repository;

import com.redesocial.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {

    // Posts de um usuario especifico, mais recentes primeiro
    Page<Post> findByAuthorIdOrderByCreatedAtDesc(Long authorId, Pageable pageable);

    // Feed: posts de todos os usuarios que o viewer segue
    @Query("""
        SELECT p FROM Post p
        JOIN FETCH p.author
        WHERE p.author IN (
            SELECT f.following FROM Follow f WHERE f.follower.id = :viewerId
        )
        ORDER BY p.createdAt DESC
        """)
    Page<Post> findFeedByFollowedUsers(@Param("viewerId") Long viewerId, Pageable pageable);

    // Verifica se um usuario ja curtiu um post especifico
    @Query("SELECT COUNT(l) > 0 FROM Like l WHERE l.user.id = :userId AND l.post.id = :postId")
    boolean existsLikeByUserAndPost(@Param("userId") Long userId, @Param("postId") Long postId);
}
