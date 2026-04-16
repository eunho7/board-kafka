package com.myapp.board.post.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class PostListResponse {

    private List<PostResponse> posts;
    private int page;
    private int size;
    private int totalCount;
    private int totalPages;

    public static PostListResponse of(List<PostResponse> posts, int page, int size, int totalCount) {
        int totalPages = (int) Math.ceil((double) totalCount / size);
        return PostListResponse.builder()
                .posts(posts)
                .page(page)
                .size(size)
                .totalCount(totalCount)
                .totalPages(totalPages)
                .build();
    }
}
