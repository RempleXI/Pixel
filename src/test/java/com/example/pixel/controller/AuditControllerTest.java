package com.example.pixel.controller;

import com.example.pixel.entity.Audit;
import com.example.pixel.service.AuditService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AuditControllerTest {

    private AuditService auditService;
    private AuditController controller;

    @BeforeEach
    void setUp() {
        auditService = mock(AuditService.class);
        controller = new AuditController(auditService);
    }

    @Test
    void getAuditByMaterialIdDelegates() {
        Audit audit = new Audit();
        when(auditService.getAuditByMaterialId(2)).thenReturn(audit);

        ResponseEntity<Audit> result = controller.getAuditByMaterialId(2);

        assertEquals(audit, result.getBody());
    }

    @Test
    void updateAuditStatusDelegates() {
        Audit audit = new Audit();
        when(auditService.updateAuditStatus(3, "published")).thenReturn(audit);

        ResponseEntity<Audit> result = controller.updateAuditStatus(3, "published");

        assertEquals(audit, result.getBody());
    }

    @Test
    void getAllAuditsDelegates() {
        List<Audit> audits = Arrays.asList(new Audit());
        when(auditService.getAllAudits()).thenReturn(audits);

        assertEquals(audits, controller.getAllAudits().getBody());
    }
}
