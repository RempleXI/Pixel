package com.example.pixel.service;

import com.example.pixel.entity.Audit;
import com.example.pixel.entity.Material;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MaterialAuditCoordinatorImpl implements MaterialAuditCoordinator {

    private MaterialService materialService;
    private final AuditService auditService;

    @Autowired
    public void setMaterialService(MaterialService materialService) {
        this.materialService = materialService;
    }

    @Override
    public Material createMaterialWithAudit(Material material) {
        Material created = materialService.createMaterial(material);
        auditService.updateAuditStatusByMaterialId(created.getMaterialId(), "pending");
        return created;
    }

    @Override
    public Audit updateMaterialStatusWithAudit(int materialId, String status) {
        String auditStatus = "published".equals(status) ? "approved" : "rejected";
        return auditService.updateAuditStatusByMaterialId(materialId, auditStatus);
    }

    @Override
    public Material updateMaterial(int materialId, Material material) {
        return materialService.updateMaterial(materialId, material);
    }

    @Override
    public void deleteMaterial(int materialId) {
        materialService.deleteMaterial(materialId);
    }

    @Override
    public Material getMaterialById(int materialId) {
        return materialService.getMaterialById(materialId);
    }

    @Override
    public List<Material> getAllMaterials() {
        return materialService.getAllMaterials();
    }
}
