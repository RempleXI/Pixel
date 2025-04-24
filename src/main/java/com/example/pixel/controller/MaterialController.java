package com.example.pixel.controller;


import com.example.pixel.entity.Material;
import com.example.pixel.service.MaterialService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.List;

@RestController
@RequestMapping("/api/materials")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:8080")
public class MaterialController {
    private final MaterialService materialService;

    @PostMapping("/create")
    public ResponseEntity<?> createMaterial(@RequestBody Material material, HttpSession session) {
        try {
            // 检查是否已经登录
            if (session.getAttribute("user") == null) {
                return ResponseEntity.status(403).body("未登录用户无法创建材料");
            }

            Material createdMaterial = materialService.createMaterial(material);
            return ResponseEntity.ok(createdMaterial);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{materialId}")
    public ResponseEntity<?> updateMaterial(@PathVariable int materialId, @RequestBody Material material, HttpSession session) {
        try {
            // 检查是否已经登录
            if (session.getAttribute("user") == null) {
                return ResponseEntity.status(403).body(null);
            }

            Material updatedMaterial = materialService.updateMaterial(materialId, material);
            return ResponseEntity.ok(updatedMaterial);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{materialId}")
    public ResponseEntity<?> deleteMaterial(@PathVariable int materialId, HttpSession session) {
        try {
            // 检查是否已经登录
            if (session.getAttribute("user") == null) {
                return ResponseEntity.status(403).body(null);
            }

            materialService.deleteMaterial(materialId);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{materialId}")
    public ResponseEntity<Material> getMaterialById(@PathVariable int materialId) {
        Material material = materialService.getMaterialById(materialId);
        if (material == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(material);
    }

    @GetMapping
    public ResponseEntity<List<Material>> getAllMaterials() {
        List<Material> materials = materialService.getAllMaterials();
        return ResponseEntity.ok(materials);
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<Material>> getMaterialsByCategory(@PathVariable int categoryId) {
        List<Material> materials = materialService.getMaterialsByCategoryId(categoryId);
        return ResponseEntity.ok(materials);
    }

    @GetMapping("/author/{authorId}")
    public ResponseEntity<List<Material>> getMaterialsByAuthor(@PathVariable int authorId) {
        List<Material> materials = materialService.getMaterialsByAuthorId(authorId);
        return ResponseEntity.ok(materials);
    }

    @PostMapping("/admin")
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<Material> createMaterialByAdmin(@RequestBody Material material) {
        Material createdMaterial = materialService.createMaterial(material);
        return ResponseEntity.ok(createdMaterial);
    }

    @PutMapping("/admin/{materialId}")
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<Material> updateMaterialByAdmin(@PathVariable int materialId, @RequestBody Material material) {
        Material updatedMaterial = materialService.updateMaterial(materialId, material);
        return ResponseEntity.ok(updatedMaterial);
    }

    @DeleteMapping("/admin/{materialId}")
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<Void> deleteMaterialByAdmin(@PathVariable int materialId) {
        materialService.deleteMaterial(materialId);
        return ResponseEntity.noContent().build();
    }
}
