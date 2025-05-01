package com.example.pixel.service;

import com.example.pixel.entity.Audit;
import com.example.pixel.entity.Material;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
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
        try {
            // Skip audit creation if not needed or handle failure gracefully
            auditService.updateAuditStatusByMaterialId(created.getMaterialId(), "pending");
        } catch (Exception e) {
            // Log error but continue with material creation
            System.err.println("Failed to create audit record: " + e.getMessage());
        }
        return created;
    }

    @Override
    public Audit updateMaterialStatusWithAudit(int materialId, String status) {
        if (!Arrays.asList("published", "archived").contains(status)) {
            throw new IllegalArgumentException("无效的状态值");
        }
        return auditService.updateAuditStatusByMaterialId(materialId, status);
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

    @Override
    public List<Material> getMaterialsByCategory(int categoryId) {
        return materialService.getMaterialsByCategory(categoryId);
    }

    @Override
    public java.util.List<com.example.pixel.entity.MaterialCategory> getAllCategories() {
        return materialService.getAllCategories();
    }
}
