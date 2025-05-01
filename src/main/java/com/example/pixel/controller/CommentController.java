package com.example.pixel.controller;

import com.example.pixel.entity.Comment;
import com.example.pixel.service.CommentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/comments")
public class CommentController {

    private static final Logger logger = LoggerFactory.getLogger(CommentController.class);
    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping
    public Comment createComment(@RequestBody Comment comment) {
        // 验证评论内容
        if (comment.getContent() == null || comment.getContent().trim().isEmpty()) {
            throw new IllegalArgumentException("评论内容不能为空");
        }
        if (comment.getContent().length() > 500) {
            throw new IllegalArgumentException("评论内容不能超过500个字符");
        }
        
        // 从请求体中获取用户ID
        if (comment.getAccountId() == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        
        logger.info("创建评论 - 用户ID: {}, 素材ID: {}, 内容长度: {}", 
            comment.getAccountId(), 
            comment.getMaterialId(),
            comment.getContent().length());
        
        Comment createdComment = commentService.createComment(comment);
        
        logger.info("评论创建成功 - 评论ID: {}, 用户ID: {}, 素材ID: {}", 
            createdComment.getCommentId(),
            createdComment.getAccountId(),
            createdComment.getMaterialId());
            
        return createdComment;
    }

    @GetMapping("/{id}")
    public Comment getComment(@PathVariable Long id) {
        return commentService.getCommentById(id);
    }

    @GetMapping("/material/{materialId}")
    public List<Comment> getCommentsByMaterial(@PathVariable Long materialId) {
        return commentService.getCommentsByMaterialId(materialId);
    }

    @PutMapping("/{id}")
    public Comment updateComment(@PathVariable Long id, @RequestBody Comment comment) {
        return commentService.updateComment(id, comment);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteComment(@PathVariable Long id,
                                                @RequestParam Long currentAccountId,
                                                @RequestParam String permissions) {
        try {
            // 验证权限
            if (!commentService.hasDeletePermission(id, currentAccountId, permissions)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("没有删除评论的权限");
            }
            commentService.deleteComment(id);
            logger.info("评论删除成功 - 评论ID: {}", id);
            return ResponseEntity.ok("评论删除成功");
        } catch (Exception e) {
            logger.error("删除评论失败 - 评论ID: {}, 错误: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(e.getMessage());
        }
    }
}
