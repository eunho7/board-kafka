package com.myapp.board.post.mapper;

import com.myapp.board.post.dto.request.PostSearchRequest;
import com.myapp.board.post.entity.Post;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PostMapper {

    void insertPost(Post post);

    Post selectPostById(@Param("id") Long id);

    List<Post> selectPostList(PostSearchRequest request);

    int countPostList(PostSearchRequest request);

    void updatePost(Post post);

    void deletePost(@Param("id") Long id);

    void incrementViewCount(@Param("id") Long id);
}
