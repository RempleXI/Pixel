package com.example.pixel.controller;

import com.example.pixel.entity.Audit;
import com.example.pixel.entity.Material;
import com.example.pixel.service.MaterialAuditCoordinator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/materials")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:8080")
public class MaterialController {

    private final MaterialAuditCoordinator coordinator;

    @PostMapping
    public ResponseEntity<Material> createMaterial(@RequestBody Material material) {
        return ResponseEntity.ok(coordinator.createMaterialWithAudit(material));
    }

    @PutMapping("/{materialId}")
    public ResponseEntity<Material> updateMaterial(@PathVariable int materialId, @RequestBody Material material) {
        return ResponseEntity.ok(coordinator.updateMaterial(materialId, material));
    }

    @DeleteMapping("/{materialId}")
    public ResponseEntity<Void> deleteMaterial(@PathVariable int materialId) {
        coordinator.deleteMaterial(materialId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{materialId}")
    public ResponseEntity<Material> getMaterialById(@PathVariable int materialId) {
        return ResponseEntity.ok(coordinator.getMaterialById(materialId));
    }

    @GetMapping
    public ResponseEntity<List<Material>> getAllMaterials() {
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
}
