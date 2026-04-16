package com.myapp.board.post.service;

import com.myapp.board.comment.mapper.CommentMapper;
import com.myapp.board.common.exception.BusinessException;
import com.myapp.board.common.response.BusinessErrorCode;
import com.myapp.board.kafka.event.EventType;
import com.myapp.board.kafka.producer.BoardEventProducer;
import com.myapp.board.post.dto.request.PostCreateRequest;
import com.myapp.board.post.dto.request.PostUpdateRequest;
import com.myapp.board.post.dto.response.PostResponse;
import com.myapp.board.post.entity.Post;
import com.myapp.board.post.mapper.PostMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class PostCommandService {

    private final PostMapper postMapper;
    private final CommentMapper commentMapper;
    private final BoardEventProducer boardEventProducer;

    @Transactional
    public PostResponse createPost(PostCreateRequest request) {
        Post post = Post.builder()
                .title(request.getTitle())
                .content(request.getContent())
                .author(request.getAuthor())
                .build();

        postMapper.insertPost(post);

        boardEventProducer.publishPostEvent(
                EventType.POST_CREATED,
                post.getId(),
                Map.of(
                        "title", post.getTitle(),
                        "author", post.getAuthor()
                )
        );

        log.info("[PostCommandService] 게시글 생성 완료 | postId={}", post.getId());
        return PostResponse.from(postMapper.selectPostById(post.getId()));
    }

    @Transactional
    public PostResponse updatePost(Long postId, PostUpdateRequest request) {
        Post post = getActivePost(postId);

        Post updatedPost = Post.builder()
                .id(post.getId())
                .title(request.getTitle())
                .content(request.getContent())
                .build();

        postMapper.updatePost(updatedPost);

        boardEventProducer.publishPostEvent(
                EventType.POST_UPDATED,
                postId,
                Map.of(
                        "title", request.getTitle()
                )
        );

        log.info("[PostCommandService] 게시글 수정 완료 | postId={}", postId);
        return PostResponse.from(postMapper.selectPostById(postId));
    }

    @Transactional
    public void deletePost(Long postId) {
        Post post = getActivePost(postId);

        commentMapper.deleteCommentsByPostId(postId);
        postMapper.deletePost(postId);

        boardEventProducer.publishPostEvent(
                EventType.POST_DELETED,
                postId,
                Map.of("postId", postId)
        );

        log.info("[PostCommandService] 게시글 삭제 완료 | postId={}", postId);
    }

    private Post getActivePost(Long postId) {
        Post post = postMapper.selectPostById(postId);
        if (post == null) {
            throw new BusinessException(BusinessErrorCode.POST_NOT_FOUND);
        }
        if (post.isDeleted()) {
            throw new BusinessException(BusinessErrorCode.POST_ALREADY_DELETED);
        }
        return post;
    }
}
