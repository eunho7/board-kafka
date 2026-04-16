package com.myapp.board.post.service;

import com.myapp.board.common.exception.BusinessException;
import com.myapp.board.common.response.BusinessErrorCode;
import com.myapp.board.kafka.producer.BoardEventProducer;
import com.myapp.board.post.dto.request.PostSearchRequest;
import com.myapp.board.post.dto.response.PostListResponse;
import com.myapp.board.post.dto.response.PostResponse;
import com.myapp.board.post.entity.Post;
import com.myapp.board.post.mapper.PostMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PostQueryService {

    private final PostMapper postMapper;
    private final BoardEventProducer boardEventProducer;

    @Transactional(readOnly = true)
    public PostListResponse getPostList(PostSearchRequest request) {
        request.validate();
        List<PostResponse> posts = postMapper.selectPostList(request).stream()
                .map(PostResponse::from)
                .toList();
        int totalCount = postMapper.countPostList(request);
        return PostListResponse.of(posts, request.getPage(), request.getSize(), totalCount);
    }

    /**
     * 게시글 상세 조회 - Kafka를 통해 조회수 비동기 증가 이벤트 발행
     */
    @Transactional(readOnly = true)
    public PostResponse getPost(Long postId) {
        Post post = postMapper.selectPostById(postId);
        if (post == null) {
            throw new BusinessException(BusinessErrorCode.POST_NOT_FOUND);
        }
        if (post.isDeleted()) {
            throw new BusinessException(BusinessErrorCode.POST_ALREADY_DELETED);
        }

        // 조회수 비동기 증가: Kafka Consumer가 처리
        boardEventProducer.publishPostViewEvent(postId);

        return PostResponse.from(post);
    }
}
