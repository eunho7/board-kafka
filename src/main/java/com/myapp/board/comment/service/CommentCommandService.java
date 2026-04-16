package com.myapp.board.comment.service;

import com.myapp.board.comment.dto.request.CommentCreateRequest;
import com.myapp.board.comment.dto.request.CommentUpdateRequest;
import com.myapp.board.comment.dto.response.CommentResponse;
import com.myapp.board.comment.entity.Comment;
import com.myapp.board.comment.mapper.CommentMapper;
import com.myapp.board.common.exception.BusinessException;
import com.myapp.board.common.response.BusinessErrorCode;
import com.myapp.board.kafka.event.EventType;
import com.myapp.board.kafka.producer.BoardEventProducer;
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
public class CommentCommandService {

    private final CommentMapper commentMapper;
    private final PostMapper postMapper;
    private final BoardEventProducer boardEventProducer;

    @Transactional
    public CommentResponse createComment(Long postId, CommentCreateRequest request) {
        validateActivePost(postId);

        Comment comment = Comment.builder()
                .postId(postId)
                .content(request.getContent())
                .author(request.getAuthor())
                .build();

        commentMapper.insertComment(comment);

        boardEventProducer.publishCommentEvent(
                EventType.COMMENT_CREATED,
                comment.getId(),
                Map.of(
                        "postId", postId,
                        "author", request.getAuthor()
                )
        );

        log.info("[CommentCommandService] 댓글 생성 완료 | postId={}, commentId={}", postId, comment.getId());
        return CommentResponse.from(commentMapper.selectCommentById(comment.getId()));
    }

    @Transactional
    public CommentResponse updateComment(Long postId, Long commentId, CommentUpdateRequest request) {
        validateActivePost(postId);
        Comment comment = getActiveComment(commentId);

        if (!comment.belongsToPost(postId)) {
            throw new BusinessException(BusinessErrorCode.COMMENT_POST_MISMATCH);
        }

        Comment updatedComment = Comment.builder()
                .id(comment.getId())
                .content(request.getContent())
                .build();

        commentMapper.updateComment(updatedComment);

        boardEventProducer.publishCommentEvent(
                EventType.COMMENT_UPDATED,
                commentId,
                Map.of("postId", postId)
        );

        log.info("[CommentCommandService] 댓글 수정 완료 | commentId={}", commentId);
        return CommentResponse.from(commentMapper.selectCommentById(commentId));
    }

    @Transactional
    public void deleteComment(Long postId, Long commentId) {
        validateActivePost(postId);
        Comment comment = getActiveComment(commentId);

        if (!comment.belongsToPost(postId)) {
            throw new BusinessException(BusinessErrorCode.COMMENT_POST_MISMATCH);
        }

        commentMapper.deleteComment(commentId);

        boardEventProducer.publishCommentEvent(
                EventType.COMMENT_DELETED,
                commentId,
                Map.of("postId", postId)
        );

        log.info("[CommentCommandService] 댓글 삭제 완료 | commentId={}", commentId);
    }

    private void validateActivePost(Long postId) {
        Post post = postMapper.selectPostById(postId);
        if (post == null) {
            throw new BusinessException(BusinessErrorCode.POST_NOT_FOUND);
        }
        if (post.isDeleted()) {
            throw new BusinessException(BusinessErrorCode.POST_ALREADY_DELETED);
        }
    }

    private Comment getActiveComment(Long commentId) {
        Comment comment = commentMapper.selectCommentById(commentId);
        if (comment == null) {
            throw new BusinessException(BusinessErrorCode.COMMENT_NOT_FOUND);
        }
        if (comment.isDeleted()) {
            throw new BusinessException(BusinessErrorCode.COMMENT_ALREADY_DELETED);
        }
        return comment;
    }
}
