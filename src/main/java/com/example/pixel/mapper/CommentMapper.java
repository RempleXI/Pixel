package com.example.pixel.mapper;

import com.example.pixel.entity.Comment;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface CommentMapper {
    @Insert("INSERT INTO comments(content, account_id, material_id, comment_time) " +
            "VALUES(#{content}, #{accountId}, #{materialId}, #{commentTime})")
    @Options(useGeneratedKeys = true, keyProperty = "commentId")
    void insertComment(Comment comment);

    @Select("SELECT c.*, a.username as authorName FROM comments c " +
            "LEFT JOIN accounts a ON c.account_id = a.id " +
            "WHERE c.id = #{id}")
    @Results({
        @Result(property = "commentId", column = "id"),
        @Result(property = "account.username", column = "authorName")
    })
    Comment selectCommentById(Long id);

    @Select("SELECT c.*, a.username as authorName FROM comments c " +
            "LEFT JOIN accounts a ON c.account_id = a.id " +
            "WHERE c.material_id = #{materialId} " +
            "ORDER BY c.comment_time DESC")
    @Results({
        @Result(property = "commentId", column = "id"),
        @Result(property = "account.username", column = "authorName")
    })
    List<Comment> selectCommentsByMaterialId(Long materialId);

    @Update("UPDATE comments SET content = #{content} WHERE id = #{id}")
    void updateComment(Comment comment);

    @Delete("DELETE FROM comments WHERE id = #{id}")
    void deleteComment(Long id);
}
