package com.example.pixel.controller;

import com.example.pixel.entity.Comment;
import com.example.pixel.service.CommentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CommentControllerTest {

    private CommentService commentService;
    private CommentController controller;

    @BeforeEach
    void setUp() {
        commentService = mock(CommentService.class);
        controller = new CommentController(commentService);
    }

    private Comment comment(String content, Integer accountId) {
        Comment c = new Comment();
        c.setContent(content);
        c.setAccountId(accountId);
        return c;
    }

    @Test
    void createCommentRejectsNullContent() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.createComment(comment(null, 1)));
    }

    @Test
    void createCommentRejectsBlankContent() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.createComment(comment("   ", 1)));
    }

    @Test
    void createCommentRejectsTooLongContent() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 501; i++) {
            sb.append('a');
        }
        assertThrows(IllegalArgumentException.class,
                () -> controller.createComment(comment(sb.toString(), 1)));
    }

    @Test
    void createCommentRejectsMissingAccountId() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.createComment(comment("hello", null)));
    }

    @Test
    void createCommentSucceeds() {
        Comment request = comment("hello", 1);
        Comment created = comment("hello", 1);
        created.setCommentId(2);
        when(commentService.createComment(request)).thenReturn(created);

        Comment result = controller.createComment(request);

        assertEquals(created, result);
    }

    @Test
    void getCommentDelegates() {
        Comment comment = new Comment();
        when(commentService.getCommentById(3L)).thenReturn(comment);

        assertEquals(comment, controller.getComment(3L));
    }

    @Test
    void getCommentsByMaterialDelegates() {
        List<Comment> comments = Arrays.asList(new Comment());
        when(commentService.getCommentsByMaterialId(4L)).thenReturn(comments);

        assertEquals(comments, controller.getCommentsByMaterial(4L));
    }

    @Test
    void updateCommentDelegates() {
        Comment comment = new Comment();
        when(commentService.updateComment(5L, comment)).thenReturn(comment);

        assertEquals(comment, controller.updateComment(5L, comment));
    }

    @Test
    void deleteCommentReturnsForbiddenWithoutPermission() {
        when(commentService.hasDeletePermission(1L, 2L, "user")).thenReturn(false);

        ResponseEntity<String> result = controller.deleteComment(1L, 2L, "user");

        assertEquals(HttpStatus.FORBIDDEN, result.getStatusCode());
        assertEquals("没有删除评论的权限", result.getBody());
    }

    @Test
    void deleteCommentSucceedsWithPermission() {
        when(commentService.hasDeletePermission(1L, 2L, "admin")).thenReturn(true);

        ResponseEntity<String> result = controller.deleteComment(1L, 2L, "admin");

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals("评论删除成功", result.getBody());
        verify(commentService).deleteComment(1L);
    }

    @Test
    void deleteCommentReturnsInternalServerErrorOnException() {
        doThrow(new IllegalStateException("db down"))
                .when(commentService).hasDeletePermission(1L, 2L, "admin");

        ResponseEntity<String> result = controller.deleteComment(1L, 2L, "admin");

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, result.getStatusCode());
        assertEquals("db down", result.getBody());
    }
}
