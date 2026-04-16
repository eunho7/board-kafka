package com.myapp.board.comment.service;

import com.myapp.board.comment.dto.response.CommentResponse;
import com.myapp.board.comment.mapper.CommentMapper;
import com.myapp.board.common.exception.BusinessException;
import com.myapp.board.common.response.BusinessErrorCode;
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
public class CommentQueryService {

    private final CommentMapper commentMapper;
    private final PostMapper postMapper;

    @Transactional(readOnly = true)
    public List<CommentResponse> getCommentsByPost(Long postId) {
        Post post = postMapper.selectPostById(postId);
        if (post == null) {
            throw new BusinessException(BusinessErrorCode.POST_NOT_FOUND);
        }
        if (post.isDeleted()) {
            throw new BusinessException(BusinessErrorCode.POST_ALREADY_DELETED);
        }

        return commentMapper.selectCommentsByPostId(postId).stream()
                .map(CommentResponse::from)
                .toList();
    }
}
