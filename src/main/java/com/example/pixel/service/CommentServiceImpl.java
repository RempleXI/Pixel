package com.example.pixel.service;

import com.example.pixel.entity.Comment;
import com.example.pixel.mapper.CommentMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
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
        try {
            // 获取评论信息
            Comment comment = getCommentById(commentId);
            System.out.println("验证评论权限 - 评论ID: " + commentId + ", 评论所有者ID: " + comment.getAccountId() + ", 当前用户ID: " + currentAccountId);
            
            if (currentAccountId == null || permissions == null) {
                System.out.println("权限验证失败 - 缺少必要参数");
                return false;
            }
            
            // 解析权限列表
            List<String> permissionList;
            try {
                permissionList = new ObjectMapper().readValue(permissions, new TypeReference<List<String>>() {});
            } catch (Exception e) {
                System.out.println("权限解析异常 - 使用字符串匹配: " + permissions);
                boolean isAdmin = permissions.contains("\"admin\"") || permissions.contains("admin");
                boolean isOwner = getCommentById(commentId).getAccountId().equals(currentAccountId.intValue());
                System.out.println("直接匹配结果 - 是管理员: " + isAdmin + ", 是所有者: " + isOwner);
                return isAdmin || isOwner;
            }
            
            boolean isAdmin = permissionList.contains("admin");
            boolean isOwner = comment.getAccountId().equals(currentAccountId.intValue());
            
            System.out.println("权限验证结果 - 是管理员: " + isAdmin + ", 是所有者: " + isOwner);
            return isAdmin || isOwner;
        } catch (Exception e) {
            System.out.println("权限验证异常: " + e.getMessage());
            return false;
        }
    }

    @Override
    public void deleteComment(Long id) {
        commentMapper.deleteComment(id);
    }

    @Override
    public void deleteCommentsByMaterialId(Long materialId) {
        commentMapper.deleteCommentsByMaterialId(materialId);
    }

    @Override
    public void deleteCommentsByAccountId(Long accountId) {
        commentMapper.deleteCommentsByAccountId(accountId);
    }
}
