package com.example.pixel.mapper;

import com.example.pixel.entity.Comment;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface CommentMapper {
    @Insert("INSERT INTO comment(content, account_id, material_id, comment_time) " +
            "VALUES(#{content}, #{accountId}, #{materialId}, #{commentTime})")
    @Options(useGeneratedKeys = true, keyProperty = "commentId")
    void insertComment(Comment comment);

    @Select("SELECT c.*, a.username as authorName, c.account_id as accountId FROM comment c " +
            "LEFT JOIN account a ON c.account_id = a.account_id " +
            "WHERE c.comment_id = #{id}")
    @Results({
        @Result(property = "commentId", column = "comment_id"),
        @Result(property = "accountId", column = "account_id"),
        @Result(property = "account.username", column = "authorName")
    })
    Comment selectCommentById(Long id);

    @Select("SELECT c.*, a.username as authorName FROM comment c " +
            "LEFT JOIN account a ON c.account_id = a.account_id " +
            "WHERE c.material_id = #{materialId} " +
            "ORDER BY c.comment_time DESC")
    @Results({
        @Result(property = "commentId", column = "comment_id"),
        @Result(property = "account.username", column = "authorName")
    })
    List<Comment> selectCommentsByMaterialId(Long materialId);

    @Update("UPDATE comment SET content = #{content} WHERE comment_id = #{id}")
    void updateComment(Comment comment);

    @Delete("DELETE FROM comment WHERE comment_id = #{id}")
    void deleteComment(Long id);

    @Delete("DELETE FROM comment WHERE material_id = #{materialId}")
    void deleteCommentsByMaterialId(Long materialId);

    @Delete("DELETE FROM comment WHERE account_id = #{accountId}")
    void deleteCommentsByAccountId(Long accountId);
}
