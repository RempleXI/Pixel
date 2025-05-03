package com.example.pixel.service;

import com.example.pixel.entity.Material;
import com.example.pixel.entity.MaterialCategory;
import com.example.pixel.mapper.MaterialMapper;
import com.example.pixel.service.MaterialAuditCoordinator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
public class MaterialService {

    private final MaterialMapper materialMapper;
    private MaterialAuditCoordinator coordinator;

    @Autowired
    public MaterialService(MaterialMapper materialMapper) {
        this.materialMapper = materialMapper;
    }

    @Autowired
    @Lazy
    public void setCoordinator(MaterialAuditCoordinator coordinator) {
        this.coordinator = coordinator;
    }

    public Material createMaterial(Material material) {
        material.setUploadTime(LocalDateTime.now());
        
        if (material.getFile() != null && material.getFile().length > 0) {
            material.setFileSize((long) material.getFile().length);
        } else {
            material.setFileSize(0L);
        }

        materialMapper.insert(material);
        return material;
    }

    public Material updateMaterial(int materialId, Material material) {
        Material existing = materialMapper.selectById(materialId);
        if (existing == null) {
            throw new RuntimeException("素材未找到");
        }

        material.setMaterialId(materialId);
        material.setAuthorId(existing.getAuthorId());
        material.setUploadTime(LocalDateTime.now());

        if (material.getFile() != null) {
            material.setFileSize((long) material.getFile().length);
        } else {
            material.setFileSize(existing.getFileSize());
        }

        materialMapper.update(material);
        return material;
    }

    public void deleteMaterial(int materialId) {
        materialMapper.deleteById(materialId);
    }

    public Material getMaterialById(int materialId) {
        Material material = materialMapper.selectById(materialId);
        if (material == null) {
            throw new RuntimeException("素材未找到");
        }
        return material;
    }

    public List<Material> getAllMaterials() {
        return materialMapper.selectAll();
    }

    public List<Material> getMaterialsByCategory(int categoryId) {
        return materialMapper.selectByCategoryId(categoryId);
    }

    public Material updateMaterialStatus(int materialId, String status) {
        if (!Arrays.asList("published", "archived").contains(status)) {
            throw new RuntimeException("无效的状态值");
        }
        
        coordinator.updateMaterialStatusWithAudit(materialId, status);
        
        Material material = materialMapper.selectById(materialId);
        if (material == null) {
            throw new RuntimeException("素材未找到");
        }
        return material;
    }

    public List<MaterialCategory> getAllCategories() {
        return materialMapper.selectAllCategories();
    }

    public void deleteMaterialsByAuthorId(int authorId) {
        materialMapper.deleteByAuthorId(authorId);
    }

    public List<Material> getMaterialsByAuthor(int authorId) {
        return materialMapper.selectByAuthorId(authorId);
    }
}
