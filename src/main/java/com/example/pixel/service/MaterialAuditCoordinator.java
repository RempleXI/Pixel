package com.example.pixel.service;

import com.example.pixel.entity.Audit;
import com.example.pixel.entity.Material;

import java.util.List;

public interface MaterialAuditCoordinator {
    Material createMaterialWithAudit(Material material);
    Audit updateMaterialStatusWithAudit(int materialId, String status);
    Material updateMaterial(int materialId, Material material);
    void deleteMaterial(int materialId);
    Material getMaterialById(int materialId);
    List<Material> getAllMaterials();
    List<Material> getMaterialsByCategory(int categoryId);
    
    java.util.List<com.example.pixel.entity.MaterialCategory> getAllCategories();
}
