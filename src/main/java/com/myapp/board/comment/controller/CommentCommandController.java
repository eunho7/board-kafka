package com.myapp.board.comment.controller;

import com.myapp.board.comment.dto.request.CommentCreateRequest;
import com.myapp.board.comment.dto.request.CommentUpdateRequest;
import com.myapp.board.comment.dto.response.CommentResponse;
import com.myapp.board.comment.service.CommentCommandService;
import com.myapp.board.common.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts/{postId}/comments")
@RequiredArgsConstructor
public class CommentCommandController {

    private final CommentCommandService commentCommandService;

    /**
     * 댓글 등록
     * POST /api/posts/{postId}/comments
     */
    @PostMapping
    public ResponseEntity<ApiResponse<CommentResponse>> createComment(
            @PathVariable Long postId,
            @Valid @RequestBody CommentCreateRequest request) {
        CommentResponse response = commentCommandService.createComment(postId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(response));
    }

    /**
     * 댓글 수정
     * PUT /api/posts/{postId}/comments/{commentId}
     */
    @PutMapping("/{commentId}")
    public ResponseEntity<ApiResponse<CommentResponse>> updateComment(
            @PathVariable Long postId,
            @PathVariable Long commentId,
            @Valid @RequestBody CommentUpdateRequest request) {
        CommentResponse response = commentCommandService.updateComment(postId, commentId, request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * 댓글 삭제
     * DELETE /api/posts/{postId}/comments/{commentId}
     */
    @DeleteMapping("/{commentId}")
    public ResponseEntity<ApiResponse<Void>> deleteComment(
            @PathVariable Long postId,
            @PathVariable Long commentId) {
        commentCommandService.deleteComment(postId, commentId);
        return ResponseEntity.ok(ApiResponse.success());
    }
}
