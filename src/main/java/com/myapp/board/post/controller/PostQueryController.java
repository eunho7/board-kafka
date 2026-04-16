package com.myapp.board.post.controller;

import com.myapp.board.common.response.ApiResponse;
import com.myapp.board.post.dto.request.PostSearchRequest;
import com.myapp.board.post.dto.response.PostListResponse;
import com.myapp.board.post.dto.response.PostResponse;
import com.myapp.board.post.service.PostQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostQueryController {

    private final PostQueryService postQueryService;

    /**
     * 게시글 목록 조회 (페이지네이션, 키워드 검색)
     * GET /api/posts?page=1&size=10&keyword=검색어
     */
    @GetMapping
    public ResponseEntity<ApiResponse<PostListResponse>> getPostList(
            @ModelAttribute PostSearchRequest request) {
        PostListResponse response = postQueryService.getPostList(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * 게시글 상세 조회 (조회수 비동기 증가)
     * GET /api/posts/{postId}
     */
    @GetMapping("/{postId}")
    public ResponseEntity<ApiResponse<PostResponse>> getPost(@PathVariable Long postId) {
        PostResponse response = postQueryService.getPost(postId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
