package com.redesocial.service;

import com.redesocial.dto.request.PostCreateRequest;
import com.redesocial.dto.request.PostUpdateRequest;
import com.redesocial.dto.response.PageResponse;
import com.redesocial.dto.response.PostResponse;
import com.redesocial.entity.Like;
import com.redesocial.entity.Post;
import com.redesocial.entity.User;
import com.redesocial.exception.BusinessException;
import com.redesocial.exception.ResourceNotFoundException;
import com.redesocial.repository.LikeRepository;
import com.redesocial.repository.PostRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PostService {

    private final PostRepository postRepository;
    private final LikeRepository likeRepository;
    private final UserService userService;

    public PostService(PostRepository postRepository,
                       LikeRepository likeRepository,
                       UserService userService) {
        this.postRepository = postRepository;
        this.likeRepository = likeRepository;
        this.userService = userService;
    }

    @Transactional
    public PostResponse create(PostCreateRequest request) {
        User author = userService.findUserOrThrow(request.authorId());

        Post post = new Post();
        post.setContent(request.content());
        post.setImageUrl(request.imageUrl());
        post.setAuthor(author);

        return PostResponse.from(postRepository.save(post));
    }

    @Transactional(readOnly = true)
    public PostResponse findById(Long id, Long viewerId) {
        Post post = findPostOrThrow(id);
        boolean liked = viewerId != null && likeRepository.existsByUserIdAndPostId(viewerId, id);
        return PostResponse.from(post, liked);
    }

    @Transactional(readOnly = true)
    public PageResponse<PostResponse> findAll(Long viewerId, Pageable pageable) {
        Page<Post> page = postRepository.findAll(pageable);
        return PageResponse.from(page, post -> {
            boolean liked = viewerId != null && likeRepository.existsByUserIdAndPostId(viewerId, post.getId());
            return PostResponse.from(post, liked);
        });
    }

    @Transactional(readOnly = true)
    public PageResponse<PostResponse> findByUser(Long userId, Long viewerId, Pageable pageable) {
        userService.findUserOrThrow(userId);
        Page<Post> page = postRepository.findByAuthorIdOrderByCreatedAtDesc(userId, pageable);
        return PageResponse.from(page, post -> {
            boolean liked = viewerId != null && likeRepository.existsByUserIdAndPostId(viewerId, post.getId());
            return PostResponse.from(post, liked);
        });
    }

    @Transactional
    public PostResponse update(Long id, Long requesterId, PostUpdateRequest request) {
        Post post = findPostOrThrow(id);

        // Apenas o autor pode editar o proprio post
        if (!post.getAuthor().getId().equals(requesterId)) {
            throw new BusinessException("Voce nao tem permissao para editar este post");
        }

        if (request.content() != null) post.setContent(request.content());
        if (request.imageUrl() != null) post.setImageUrl(request.imageUrl());

        return PostResponse.from(postRepository.save(post));
    }

    @Transactional
    public void delete(Long id, Long requesterId) {
        Post post = findPostOrThrow(id);

        if (!post.getAuthor().getId().equals(requesterId)) {
            throw new BusinessException("Voce nao tem permissao para excluir este post");
        }

        postRepository.delete(post);
    }

    @Transactional
    public PostResponse like(Long postId, Long userId) {
        Post post = findPostOrThrow(postId);
        User user = userService.findUserOrThrow(userId);

        if (likeRepository.existsByUserIdAndPostId(userId, postId)) {
            throw new BusinessException("Voce ja curtiu este post");
        }

        likeRepository.save(new Like(user, post));
        post.incrementLikes();
        return PostResponse.from(postRepository.save(post), true);
    }

    @Transactional
    public PostResponse unlike(Long postId, Long userId) {
        Post post = findPostOrThrow(postId);

        Like like = likeRepository.findByUserIdAndPostId(userId, postId)
            .orElseThrow(() -> new BusinessException("Voce ainda nao curtiu este post"));

        likeRepository.delete(like);
        post.decrementLikes();
        return PostResponse.from(postRepository.save(post), false);
    }

    public Post findPostOrThrow(Long id) {
        return postRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Post", id));
    }
}
