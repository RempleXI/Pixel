package com.example.pixel.service;

import com.example.pixel.entity.Comment;
import java.util.List;

public interface CommentService {
    Comment createComment(Comment comment);
    Comment getCommentById(Long id);
    List<Comment> getCommentsByMaterialId(Long materialId);
    Comment updateComment(Long id, Comment comment);
    void deleteComment(Long id);
    boolean hasDeletePermission(Long commentId, Long currentAccountId, String permissions);
    void deleteCommentsByMaterialId(Long materialId);
    void deleteCommentsByAccountId(Long accountId);
}
