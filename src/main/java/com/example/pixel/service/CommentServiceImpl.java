package com.example.pixel.service;

import com.example.pixel.entity.Comment;
import com.example.pixel.mapper.CommentMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CommentServiceImpl implements CommentService {

    private final CommentMapper commentMapper;

    public CommentServiceImpl(CommentMapper commentMapper) {
        this.commentMapper = commentMapper;
    }

    @Override
    public Comment createComment(Comment comment) {
        // 验证评论内容
        if (comment.getContent() == null || comment.getContent().trim().isEmpty()) {
            throw new IllegalArgumentException("评论内容不能为空");
        }
        if (comment.getContent().length() > 500) {
            throw new IllegalArgumentException("评论内容不能超过500个字符");
        }
        
        // 设置创建时间
        comment.setCommentTime(LocalDateTime.now());
        
        // 插入评论
        commentMapper.insertComment(comment);
        return commentMapper.selectCommentById(Long.valueOf(comment.getCommentId()));
    }

    @Override
    public Comment getCommentById(Long id) {
        Comment comment = commentMapper.selectCommentById(id);
        if (comment == null) {
            throw new RuntimeException("Comment not found");
        }
        return comment;
    }

    @Override
    public List<Comment> getCommentsByMaterialId(Long materialId) {
        return commentMapper.selectCommentsByMaterialId(materialId);
    }

    @Override
    public Comment updateComment(Long id, Comment comment) {
        Comment existingComment = getCommentById(id);
        existingComment.setContent(comment.getContent());
        commentMapper.updateComment(existingComment);
        return existingComment;
    }

    @Override
    public boolean hasDeletePermission(Long commentId, Long currentAccountId, String permissions) {
        // 获取评论信息
        Comment comment = getCommentById(commentId);
        
        if (currentAccountId == null || permissions == null) {
            return false;
        }
        
        boolean isAdmin = permissions.contains("admin");
        
        // 检查是否为管理员或评论作者
        return isAdmin || comment.getAccountId().equals(currentAccountId);
    }

    @Override
    public void deleteComment(Long id) {
        commentMapper.deleteComment(id);
    }
}
