package com.myapp.board.comment.controller;

import com.myapp.board.comment.dto.response.CommentResponse;
import com.myapp.board.comment.service.CommentQueryService;
import com.myapp.board.common.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/posts/{postId}/comments")
@RequiredArgsConstructor
public class CommentQueryController {

    private final CommentQueryService commentQueryService;

    /**
     * 게시글별 댓글 목록 조회
     * GET /api/posts/{postId}/comments
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<CommentResponse>>> getCommentsByPost(
            @PathVariable Long postId) {
        List<CommentResponse> response = commentQueryService.getCommentsByPost(postId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
