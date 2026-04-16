package com.myapp.board.comment.mapper;

import com.myapp.board.comment.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CommentMapper {

    void insertComment(Comment comment);

    Comment selectCommentById(@Param("id") Long id);

    List<Comment> selectCommentsByPostId(@Param("postId") Long postId);

    void updateComment(Comment comment);

    void deleteComment(@Param("id") Long id);

    void deleteCommentsByPostId(@Param("postId") Long postId);
}
