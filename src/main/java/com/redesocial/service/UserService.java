package com.redesocial.service;

import com.redesocial.dto.request.UserCreateRequest;
import com.redesocial.dto.request.UserUpdateRequest;
import com.redesocial.dto.response.PageResponse;
import com.redesocial.dto.response.UserResponse;
import com.redesocial.entity.Follow;
import com.redesocial.entity.User;
import com.redesocial.exception.BusinessException;
import com.redesocial.exception.ResourceNotFoundException;
import com.redesocial.repository.FollowRepository;
import com.redesocial.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final FollowRepository followRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       FollowRepository followRepository,
                       BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.followRepository = followRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse create(UserCreateRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new BusinessException("Username '" + request.username() + "' ja esta em uso");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new BusinessException("Email '" + request.email() + "' ja esta em uso");
        }

        User user = new User();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setBio(request.bio());
        user.setAvatarUrl(request.avatarUrl());

        user = userRepository.save(user);
        return toResponse(user);
    }

    @Transactional(readOnly = true)
    public UserResponse findById(Long id) {
        return toResponse(findUserOrThrow(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<UserResponse> findAll(Pageable pageable) {
        Page<User> page = userRepository.findAll(pageable);
        return PageResponse.from(page, this::toResponse);
    }

    @Transactional(readOnly = true)
    public PageResponse<UserResponse> search(String username, Pageable pageable) {
        Page<User> page = userRepository.findByUsernameContainingIgnoreCase(username, pageable);
        return PageResponse.from(page, this::toResponse);
    }

    @Transactional
    public UserResponse update(Long id, UserUpdateRequest request) {
        User user = findUserOrThrow(id);

        if (request.username() != null && !request.username().equals(user.getUsername())) {
            if (userRepository.existsByUsername(request.username())) {
                throw new BusinessException("Username '" + request.username() + "' ja esta em uso");
            }
            user.setUsername(request.username());
        }

        if (request.bio() != null) user.setBio(request.bio());
        if (request.avatarUrl() != null) user.setAvatarUrl(request.avatarUrl());

        return toResponse(userRepository.save(user));
    }

    @Transactional
    public void delete(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("Usuario", id);
        }
        userRepository.deleteById(id);
    }

    @Transactional
    public void follow(Long followerId, Long followingId) {
        if (followerId.equals(followingId)) {
            throw new BusinessException("Um usuario nao pode seguir a si mesmo");
        }

        User follower = findUserOrThrow(followerId);
        User following = findUserOrThrow(followingId);

        if (followRepository.existsByFollowerIdAndFollowingId(followerId, followingId)) {
            throw new BusinessException("Voce ja segue este usuario");
        }

        followRepository.save(new Follow(follower, following));
    }

    @Transactional
    public void unfollow(Long followerId, Long followingId) {
        Follow follow = followRepository
            .findByFollowerAndFollowing(
                findUserOrThrow(followerId),
                findUserOrThrow(followingId)
            )
            .orElseThrow(() -> new BusinessException("Voce nao segue este usuario"));

        followRepository.delete(follow);
    }

    @Transactional(readOnly = true)
    public PageResponse<UserResponse> findFollowers(Long userId, Pageable pageable) {
        findUserOrThrow(userId);
        Page<User> page = followRepository.findFollowersByUserId(userId, pageable);
        return PageResponse.from(page, this::toResponse);
    }

    @Transactional(readOnly = true)
    public PageResponse<UserResponse> findFollowing(Long userId, Pageable pageable) {
        findUserOrThrow(userId);
        Page<User> page = followRepository.findFollowingByUserId(userId, pageable);
        return PageResponse.from(page, this::toResponse);
    }

    // Metodo compartilhado com PostService para reutilizar o lookup com excecao padrao
    public User findUserOrThrow(Long id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Usuario", id));
    }

    private UserResponse toResponse(User user) {
        return UserResponse.from(
            user,
            userRepository.countFollowers(user.getId()),
            userRepository.countFollowing(user.getId()),
            userRepository.countPosts(user.getId())
        );
    }
}
