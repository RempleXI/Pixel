package com.example.pixel.service;

import com.example.pixel.entity.Comment;
import com.example.pixel.mapper.CommentMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CommentServiceImplTest {

    private CommentMapper commentMapper;
    private CommentServiceImpl service;

    @BeforeEach
    void setUp() {
        commentMapper = mock(CommentMapper.class);
        service = new CommentServiceImpl(commentMapper);
    }

    private Comment commentWithContent(String content) {
        Comment comment = new Comment();
        comment.setContent(content);
        return comment;
    }

    @Test
    void createCommentRejectsNullContent() {
        Comment comment = new Comment();
        comment.setContent(null);

        assertThrows(IllegalArgumentException.class, () -> service.createComment(comment));
    }

    @Test
    void createCommentRejectsBlankContent() {
        assertThrows(IllegalArgumentException.class,
                () -> service.createComment(commentWithContent("   ")));
    }

    @Test
    void createCommentRejectsTooLongContent() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 501; i++) {
            sb.append('a');
        }
        assertThrows(IllegalArgumentException.class,
                () -> service.createComment(commentWithContent(sb.toString())));
    }

    @Test
    void createCommentSucceeds() {
        Comment comment = new Comment();
        comment.setContent("nice");
        comment.setCommentId(3);
        Comment selected = new Comment();
        selected.setCommentId(3);
        selected.setContent("nice");
        when(commentMapper.selectCommentById(3L)).thenReturn(selected);

        Comment result = service.createComment(comment);

        assertEquals(selected, result);
        verify(commentMapper).insertComment(comment);
        verify(commentMapper).selectCommentById(3L);
    }

    @Test
    void getCommentByIdRejectsMissing() {
        when(commentMapper.selectCommentById(1L)).thenReturn(null);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.getCommentById(1L));
        assertEquals("Comment not found", ex.getMessage());
    }

    @Test
    void getCommentByIdSucceeds() {
        Comment comment = new Comment();
        when(commentMapper.selectCommentById(2L)).thenReturn(comment);

        assertEquals(comment, service.getCommentById(2L));
    }

    @Test
    void getCommentsByMaterialIdDelegates() {
        List<Comment> comments = Collections.singletonList(new Comment());
        when(commentMapper.selectCommentsByMaterialId(1L)).thenReturn(comments);

        assertEquals(comments, service.getCommentsByMaterialId(1L));
    }

    @Test
    void updateCommentUpdatesExisting() {
        Comment existing = new Comment();
        existing.setContent("old");
        when(commentMapper.selectCommentById(5L)).thenReturn(existing);

        Comment request = new Comment();
        request.setContent("new");

        Comment result = service.updateComment(5L, request);

        assertEquals("new", result.getContent());
        verify(commentMapper).updateComment(existing);
    }

    @Test
    void hasDeletePermissionReturnsFalseWhenCommentNotFound() {
        when(commentMapper.selectCommentById(1L)).thenReturn(null);

        assertFalse(service.hasDeletePermission(1L, 1L, "admin"));
    }

    @Test
    void hasDeletePermissionReturnsFalseWhenMissingArguments() {
        Comment comment = new Comment();
        comment.setAccountId(1);
        when(commentMapper.selectCommentById(1L)).thenReturn(comment);

        assertFalse(service.hasDeletePermission(1L, null, "admin"));
        assertFalse(service.hasDeletePermission(1L, 1L, null));
    }

    @Test
    void hasDeletePermissionFallsBackToAdminWhenJsonInvalid() {
        Comment comment = new Comment();
        comment.setAccountId(2);
        when(commentMapper.selectCommentById(1L)).thenReturn(comment);

        assertTrue(service.hasDeletePermission(1L, 5L, "admin"));
    }

    @Test
    void hasDeletePermissionFallsBackToOwnerWhenJsonInvalid() {
        Comment comment = new Comment();
        comment.setAccountId(2);
        when(commentMapper.selectCommentById(1L)).thenReturn(comment);

        assertTrue(service.hasDeletePermission(1L, 2L, "user"));
    }

    @Test
    void hasDeletePermissionFallsBackFalseWhenJsonInvalid() {
        Comment comment = new Comment();
        comment.setAccountId(2);
        when(commentMapper.selectCommentById(1L)).thenReturn(comment);

        assertFalse(service.hasDeletePermission(1L, 9L, "user"));
    }

    @Test
    void hasDeletePermissionReturnsTrueForParsedAdmin() {
        Comment comment = new Comment();
        comment.setAccountId(2);
        when(commentMapper.selectCommentById(1L)).thenReturn(comment);

        assertTrue(service.hasDeletePermission(1L, 9L, "[\"admin\"]"));
    }

    @Test
    void hasDeletePermissionReturnsTrueForParsedOwner() {
        Comment comment = new Comment();
        comment.setAccountId(2);
        when(commentMapper.selectCommentById(1L)).thenReturn(comment);

        assertTrue(service.hasDeletePermission(1L, 2L, "[\"user\"]"));
    }

    @Test
    void hasDeletePermissionReturnsFalseForParsedNonAdminNonOwner() {
        Comment comment = new Comment();
        comment.setAccountId(2);
        when(commentMapper.selectCommentById(1L)).thenReturn(comment);

        assertFalse(service.hasDeletePermission(1L, 9L, "[\"user\"]"));
    }

    @Test
    void deleteCommentDelegates() {
        service.deleteComment(4L);
        verify(commentMapper).deleteComment(4L);
    }

    @Test
    void deleteCommentsByMaterialIdDelegates() {
        service.deleteCommentsByMaterialId(6L);
        verify(commentMapper).deleteCommentsByMaterialId(6L);
    }

    @Test
    void deleteCommentsByAccountIdDelegates() {
        service.deleteCommentsByAccountId(7L);
        verify(commentMapper).deleteCommentsByAccountId(7L);
    }

    @Test
    void hasDeletePermissionReturnsTrueWhenInvalidJsonContainsQuotedAdmin() {
        Comment comment = new Comment();
        comment.setAccountId(2);
        when(commentMapper.selectCommentById(1L)).thenReturn(comment);

        assertTrue(service.hasDeletePermission(1L, 9L, "\"admin\""));
    }
}
