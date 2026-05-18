package com.redesocial.service;

import com.redesocial.dto.response.PageResponse;
import com.redesocial.dto.response.PostResponse;
import com.redesocial.repository.LikeRepository;
import com.redesocial.repository.PostRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FeedService {

    private final PostRepository postRepository;
    private final LikeRepository likeRepository;
    private final UserService userService;

    public FeedService(PostRepository postRepository,
                       LikeRepository likeRepository,
                       UserService userService) {
        this.postRepository = postRepository;
        this.likeRepository = likeRepository;
        this.userService = userService;
    }

    /**
     * Retorna os posts dos usuarios seguidos pelo viewer, em ordem cronologica inversa.
     * Modelo pull: consulta ao vivo com paginacao — adequado para volumes moderados de dados.
     * Para escala alta, considerar pre-computacao do feed (modelo push/fanout).
     */
    @Transactional(readOnly = true)
    public PageResponse<PostResponse> getFeed(Long viewerId, Pageable pageable) {
        userService.findUserOrThrow(viewerId);

        return PageResponse.from(
            postRepository.findFeedByFollowedUsers(viewerId, pageable),
            post -> {
                boolean liked = likeRepository.existsByUserIdAndPostId(viewerId, post.getId());
                return PostResponse.from(post, liked);
            }
        );
    }
}
