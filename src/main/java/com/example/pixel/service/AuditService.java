package com.example.pixel.service;

import com.example.pixel.entity.Audit;

import java.util.List;

public interface AuditService {
    Audit getAuditByMaterialId(Integer materialId);
    Audit updateAuditStatus(Integer auditId, String status);
    Audit updateAuditStatusByMaterialId(Integer materialId, String status);
    List<Audit> getAllAudits();
    void deleteAuditByMaterialId(Integer materialId);
    void deleteAuditsByAuditorId(Integer auditorId);
}
