package com.myapp.board.post.controller;

import com.myapp.board.common.response.ApiResponse;
import com.myapp.board.post.dto.request.PostCreateRequest;
import com.myapp.board.post.dto.request.PostUpdateRequest;
import com.myapp.board.post.dto.response.PostResponse;
import com.myapp.board.post.service.PostCommandService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostCommandController {

    private final PostCommandService postCommandService;

    /**
     * 게시글 등록
     * POST /api/posts
     */
    @PostMapping
    public ResponseEntity<ApiResponse<PostResponse>> createPost(
            @Valid @RequestBody PostCreateRequest request) {
        PostResponse response = postCommandService.createPost(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(response));
    }

    /**
     * 게시글 수정
     * PUT /api/posts/{postId}
     */
    @PutMapping("/{postId}")
    public ResponseEntity<ApiResponse<PostResponse>> updatePost(
            @PathVariable Long postId,
            @Valid @RequestBody PostUpdateRequest request) {
        PostResponse response = postCommandService.updatePost(postId, request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * 게시글 삭제
     * DELETE /api/posts/{postId}
     */
    @DeleteMapping("/{postId}")
    public ResponseEntity<ApiResponse<Void>> deletePost(@PathVariable Long postId) {
        postCommandService.deletePost(postId);
        return ResponseEntity.ok(ApiResponse.success());
    }
}
