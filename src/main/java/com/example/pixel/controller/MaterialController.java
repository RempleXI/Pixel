package com.example.pixel.controller;

import com.example.pixel.entity.Audit;
import com.example.pixel.entity.Material;
import com.example.pixel.entity.MaterialCategory;
import com.example.pixel.service.CategoryService;
import com.example.pixel.service.MaterialAuditCoordinator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/materials")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:8080")
public class MaterialController {

    private final MaterialAuditCoordinator coordinator;
    private final CategoryService categoryService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Material> createMaterial(
            @RequestPart("title") String title,
            @RequestPart("authorId") String authorId,
            @RequestPart("categoryId") String categoryId,
            @RequestPart("description") String description,
            @RequestPart(value = "file", required = false) MultipartFile file) {
        
        Material material = new Material();
        material.setTitle(title);
        material.setAuthorId(Integer.parseInt(authorId));
        material.setCategoryId(Integer.parseInt(categoryId));
        material.setDescription(description);
        
        if (file != null && !file.isEmpty()) {
            try {
                material.setFile(file.getBytes());
            } catch (IOException e) {
                throw new RuntimeException("文件处理失败", e);
            }
        }
        
        return ResponseEntity.ok(coordinator.createMaterialWithAudit(material));
    }

    @PutMapping(value = "/{materialId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Material> updateMaterial(
            @PathVariable int materialId,
            @RequestPart("title") String title,
            @RequestPart("categoryId") String categoryId,
            @RequestPart("description") String description,
            @RequestPart(value = "file", required = false) MultipartFile file) {
        
        Material material = new Material();
        material.setTitle(title);
        material.setCategoryId(Integer.parseInt(categoryId));
        material.setDescription(description);
        
        if (file != null && !file.isEmpty()) {
            try {
                material.setFile(file.getBytes());
            } catch (IOException e) {
                throw new RuntimeException("文件处理失败", e);
            }
        }
        
        return ResponseEntity.ok(coordinator.updateMaterial(materialId, material));
    }

    @DeleteMapping("/{materialId}")
    public ResponseEntity<Void> deleteMaterial(@PathVariable int materialId, @RequestHeader(value = "X-Current-User", required = false) String headerUserId) {
        // 获取当前用户ID（优先使用请求头中的ID，兼容前端调试）
        String currentUserId = headerUserId != null ? headerUserId : 
            SecurityContextHolder.getContext().getAuthentication().getName();
        
        try {
            // 获取素材信息
            Material material = coordinator.getMaterialById(materialId);
            
            // 验证当前用户是否是素材创建者
            if (material.getAuthorId() != Integer.parseInt(currentUserId)) {
                System.out.println("无权操作: 素材作者ID=" + material.getAuthorId() + ", 当前用户ID=" + currentUserId);
                throw new AccessDeniedException("无权操作");
            }
            
            coordinator.deleteMaterial(materialId);
            return ResponseEntity.noContent().build();
        } catch (NumberFormatException e) {
            System.out.println("用户ID格式错误: " + currentUserId);
            throw new AccessDeniedException("无效的用户ID");
        }
    }

    @GetMapping("/{materialId}")
    public ResponseEntity<Material> getMaterialById(@PathVariable int materialId) {
        return ResponseEntity.ok(coordinator.getMaterialById(materialId));
    }

    @GetMapping
    public ResponseEntity<List<Material>> getAllMaterials(@RequestParam(required = false) Integer categoryId) {
        if (categoryId != null) {
            return ResponseEntity.ok(coordinator.getMaterialsByCategory(categoryId));
        }
        return ResponseEntity.ok(coordinator.getAllMaterials());
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<List<Material>> getAllMaterialsForAdmin() {
        return ResponseEntity.ok(coordinator.getAllMaterials());
    }

    @PostMapping("/admin")
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<Material> createMaterialByAdmin(@RequestBody Material material) {
        return ResponseEntity.ok(coordinator.createMaterialWithAudit(material));
    }

    @PutMapping("/admin/{materialId}")
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<Material> updateMaterialByAdmin(@PathVariable int materialId, @RequestBody Material material) {
        return ResponseEntity.ok(coordinator.updateMaterial(materialId, material));
    }

    @DeleteMapping("/admin/{materialId}")
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<Void> deleteMaterialByAdmin(@PathVariable int materialId) {
        coordinator.deleteMaterial(materialId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/auditor/{materialId}/status")
    @PreAuthorize("hasRole('auditor')")
    public ResponseEntity<Audit> updateMaterialStatus(@PathVariable int materialId, @RequestParam String status) {
        return ResponseEntity.ok(coordinator.updateMaterialStatusWithAudit(materialId, status));
    }

    @GetMapping("/categories")
    public ResponseEntity<List<MaterialCategory>> getAllCategories() {
        return ResponseEntity.ok(categoryService.getAllCategories());
    }

    @PostMapping("/categories")
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<MaterialCategory> createCategory(@RequestBody MaterialCategory category) {
        return ResponseEntity.ok(categoryService.createCategory(category));
    }

    @PutMapping("/categories/{categoryId}")
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<MaterialCategory> updateCategory(
            @PathVariable int categoryId, 
            @RequestBody MaterialCategory category) {
        category.setCategoryId(categoryId);
        return ResponseEntity.ok(categoryService.updateCategory(category));
    }

    @DeleteMapping("/categories/{categoryId}")
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<Void> deleteCategory(@PathVariable int categoryId) {
        categoryService.deleteCategory(categoryId);
        return ResponseEntity.noContent().build();
    }
}
