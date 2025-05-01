package com.example.pixel.service;

import com.example.pixel.entity.Audit;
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
public class AuditServiceTests {

    @Autowired
    private AuditService auditService;

    private static final Logger logger = LoggerFactory.getLogger(AuditServiceTests.class);

    @Test
    public void testGetAuditByMaterialId() {
        Integer materialId = 1;
        Audit audit = auditService.getAuditByMaterialId(materialId);
        
        assertNotNull(audit, "Audit should exist for materialId: " + materialId);
        logger.info(() -> "Retrieved Audit by MaterialId: " + audit);
    }

    @Test
    public void testUpdateAuditStatus() {
        Integer auditId = 1;
        String newStatus = "published";
        
        Audit updatedAudit = auditService.updateAuditStatus(auditId, newStatus);
        
        assertEquals(newStatus, updatedAudit.getStatus(), "Audit status should be updated");
        logger.info(() -> "Updated Audit Status: " + updatedAudit);
    }

    @Test
    public void testGetAllAudits() {
        List<Audit> audits = auditService.getAllAudits();
        
        assertFalse(audits.isEmpty(), "Audits list should not be empty");
        logger.info(() -> "Retrieved All Audits: " + audits);
    }

    @Test
    public void testUpdateAuditStatusByMaterialId() {
        Integer materialId = 2;
        String newStatus = "published";
        
        Audit updatedAudit = auditService.updateAuditStatusByMaterialId(materialId, newStatus);
        
        assertEquals(newStatus, updatedAudit.getStatus(), "Audit status should be updated");
        logger.info(() -> "Updated Audit Status by MaterialId: " + updatedAudit);
    }
}
