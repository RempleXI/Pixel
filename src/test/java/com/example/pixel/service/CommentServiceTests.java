package com.example.pixel.service;

import com.example.pixel.entity.Comment;
import org.junit.jupiter.api.Test;
import org.junit.platform.commons.logging.Logger;
import org.junit.platform.commons.logging.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.Sql.ExecutionPhase;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Sql(scripts = {"/sql/pixel_demo_db.sql"}, executionPhase = ExecutionPhase.BEFORE_TEST_METHOD)
@Transactional
@Rollback(false)
public class CommentServiceTests {

    @Autowired
    private CommentService commentService;

    private static final Logger logger = LoggerFactory.getLogger(CommentServiceTests.class);

    @Autowired
    private AccountService accountService;
    
    @Autowired 
    private MaterialService materialService;

    private Integer getTestAccountId() {
        return accountService.getAllAccounts().get(0).getAccountId();
    }
    
    private Integer getTestMaterialId() {
        return materialService.getAllMaterials().get(0).getMaterialId();
    }

    @Test
    public void testCreateComment() {
        Long accountId = Long.valueOf(getTestAccountId());
        Long materialId = Long.valueOf(getTestMaterialId());
        
        Comment comment = new Comment();
        comment.setContent("This is a test comment");
        comment.setAccountId(Math.toIntExact(accountId));
        comment.setMaterialId(Math.toIntExact(materialId));
        
        Comment createdComment = commentService.createComment(comment);
        
        assertNotNull(createdComment.getCommentId(), "Comment ID should not be null");
        logger.info(() -> "Created Comment: " + createdComment);
    }

    @Test
    public void testGetCommentById() {
        Long commentId = 1L;
        Comment comment = commentService.getCommentById(commentId);
        
        assertNotNull(comment, "Comment should exist for ID: " + commentId);
        logger.info(() -> "Retrieved Comment by ID: " + comment);
    }

    @Test
    public void testGetCommentsByMaterialId() {
        Long materialId = 1L;
        List<Comment> comments = commentService.getCommentsByMaterialId(materialId);
        
        assertFalse(comments.isEmpty(), "Comments list should not be empty");
        logger.info(() -> "Retrieved Comments by MaterialId: " + comments);
    }

    @Test
    public void testUpdateComment() {
        Long commentId = 1L;
        String newContent = "Updated comment content";
        
        Comment comment = new Comment();
        comment.setContent(newContent);
        
        Comment updatedComment = commentService.updateComment(commentId, comment);
        
        assertEquals(newContent, updatedComment.getContent(), "Comment content should be updated");
        logger.info(() -> "Updated Comment: " + updatedComment);
    }

    @Test
    public void testDeleteComment() {
        Long commentId = 2L;
        commentService.deleteComment(commentId);
        
        assertThrows(RuntimeException.class, () -> commentService.getCommentById(commentId), 
            "Comment should be deleted");
        logger.info(() -> "Deleted Comment by ID: " + commentId);
    }
}
