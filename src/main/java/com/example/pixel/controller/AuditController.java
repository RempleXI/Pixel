package com.example.pixel.controller;

import com.example.pixel.entity.Audit;
import com.example.pixel.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/audits")
@RequiredArgsConstructor
public class AuditController {

    private final AuditService auditService;

    @GetMapping("/material/{materialId}")
    public ResponseEntity<Audit> getAuditByMaterialId(@PathVariable Integer materialId) {
        return ResponseEntity.ok(auditService.getAuditByMaterialId(materialId));
    }

    @PutMapping("/{auditId}/status")
    @PreAuthorize("hasRole('auditor')")
    public ResponseEntity<Audit> updateAuditStatus(
            @PathVariable Integer auditId,
            @RequestParam String status) {
        return ResponseEntity.ok(auditService.updateAuditStatus(auditId, status));
    }

    @GetMapping
    @PreAuthorize("hasRole('auditor')")
    public ResponseEntity<List<Audit>> getAllAudits() {
        return ResponseEntity.ok(auditService.getAllAudits());
    }
}
