package com.example.pixel.service;

import com.example.pixel.entity.Audit;
import com.example.pixel.mapper.AuditMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuditServiceImplTest {

    private AuditMapper auditMapper;
    private AuditServiceImpl service;

    @BeforeEach
    void setUp() {
        auditMapper = mock(AuditMapper.class);
        service = new AuditServiceImpl(auditMapper);
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    private void setCurrentUser(String userId) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        if (userId != null) {
            request.addHeader("X-Current-User", userId);
        }
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    @Test
    void getAuditByMaterialIdDelegates() {
        Audit audit = new Audit();
        when(auditMapper.selectByMaterialId(5)).thenReturn(audit);

        assertEquals(audit, service.getAuditByMaterialId(5));
    }

    @Test
    void updateAuditStatusRejectsInvalidStatus() {
        assertThrows(IllegalArgumentException.class, () -> service.updateAuditStatus(1, "bad"));
    }

    @Test
    void updateAuditStatusRejectsMissingHeader() {
        setCurrentUser(null);

        assertThrows(IllegalArgumentException.class, () -> service.updateAuditStatus(1, "published"));
    }

    @Test
    void updateAuditStatusRejectsMissingAudit() {
        setCurrentUser("3");
        when(auditMapper.selectById(1)).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () -> service.updateAuditStatus(1, "published"));
    }

    @Test
    void updateAuditStatusSucceeds() {
        setCurrentUser("3");
        Audit audit = new Audit();
        when(auditMapper.selectById(1)).thenReturn(audit);

        Audit result = service.updateAuditStatus(1, "published");

        assertEquals("published", result.getStatus());
        assertEquals(Integer.valueOf(3), result.getAuditorId());
        assertNotNull(result.getAuditTime());
        verify(auditMapper).update(audit);
    }

    @Test
    void getAllAuditsDelegates() {
        java.util.List<Audit> audits = java.util.Collections.emptyList();
        when(auditMapper.selectAll()).thenReturn(audits);

        assertEquals(audits, service.getAllAudits());
    }

    @Test
    void updateAuditStatusByMaterialIdRejectsInvalidStatus() {
        assertThrows(IllegalArgumentException.class,
                () -> service.updateAuditStatusByMaterialId(1, "bad"));
    }

    @Test
    void updateAuditStatusByMaterialIdCreatesThenUpdatesPending() {
        setCurrentUser(null);
        Audit created = new Audit();
        created.setMaterialId(2);
        created.setStatus("pending");
        when(auditMapper.selectByMaterialId(2)).thenReturn(null, created);

        Audit result = service.updateAuditStatusByMaterialId(2, "pending");

        assertEquals("pending", result.getStatus());
        verify(auditMapper).insert(any(Audit.class));
        verify(auditMapper).update(created);
    }

    @Test
    void updateAuditStatusByMaterialIdExistingPendingSkipsAuditor() {
        setCurrentUser(null);
        Audit existing = new Audit();
        existing.setMaterialId(2);
        existing.setStatus("pending");
        when(auditMapper.selectByMaterialId(2)).thenReturn(existing);

        Audit result = service.updateAuditStatusByMaterialId(2, "pending");

        assertEquals("pending", result.getStatus());
        verify(auditMapper).update(existing);
    }

    @Test
    void updateAuditStatusByMaterialIdPublishedWithInvalidNumberFails() {
        setCurrentUser("not-a-number");
        Audit existing = new Audit();
        existing.setMaterialId(2);
        existing.setStatus("pending");
        when(auditMapper.selectByMaterialId(2)).thenReturn(existing);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.updateAuditStatusByMaterialId(2, "published"));
        assertEquals("无效的用户ID", ex.getMessage());
    }

    @Test
    void updateAuditStatusByMaterialIdPublishedSucceeds() {
        setCurrentUser("9");
        Audit existing = new Audit();
        existing.setMaterialId(2);
        existing.setStatus("pending");
        when(auditMapper.selectByMaterialId(2)).thenReturn(existing);

        Audit result = service.updateAuditStatusByMaterialId(2, "published");

        assertEquals("published", result.getStatus());
        assertEquals(Integer.valueOf(9), result.getAuditorId());
        assertNotNull(result.getAuditTime());
        verify(auditMapper).update(existing);
    }

    @Test
    void deleteAuditByMaterialIdDelegates() {
        service.deleteAuditByMaterialId(4);
        verify(auditMapper).deleteByMaterialId(4);
    }

    @Test
    void deleteAuditsByAuditorIdDelegates() {
        service.deleteAuditsByAuditorId(8);
        verify(auditMapper).deleteByAuditorId(8);
    }
}
