package com.example.pixel.service;

import com.example.pixel.entity.Audit;
import com.example.pixel.entity.Material;
import com.example.pixel.entity.MaterialCategory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MaterialAuditCoordinatorImplTest {

    private MaterialService materialService;
    private AuditService auditService;
    private CommentService commentService;
    private MaterialAuditCoordinatorImpl coordinator;

    @BeforeEach
    void setUp() {
        materialService = mock(MaterialService.class);
        auditService = mock(AuditService.class);
        commentService = mock(CommentService.class);
        coordinator = new MaterialAuditCoordinatorImpl(auditService, commentService);
        coordinator.setMaterialService(materialService);
    }

    @Test
    void createMaterialWithAuditSucceeds() {
        Material created = new Material();
        created.setMaterialId(1);
        when(materialService.createMaterial(created)).thenReturn(created);

        Material result = coordinator.createMaterialWithAudit(created);

        assertEquals(created, result);
        verify(auditService).updateAuditStatusByMaterialId(1, "pending");
    }

    @Test
    void createMaterialWithAuditSwallowsAuditFailure() {
        Material created = new Material();
        created.setMaterialId(2);
        when(materialService.createMaterial(created)).thenReturn(created);
        doThrow(new IllegalStateException("audit down"))
                .when(auditService).updateAuditStatusByMaterialId(2, "pending");

        Material result = coordinator.createMaterialWithAudit(created);

        assertEquals(created, result);
    }

    @Test
    void updateMaterialStatusWithAuditRejectsInvalidStatus() {
        assertThrows(IllegalArgumentException.class,
                () -> coordinator.updateMaterialStatusWithAudit(1, "pending"));
    }

    @Test
    void updateMaterialStatusWithAuditSucceeds() {
        Audit audit = new Audit();
        when(auditService.updateAuditStatusByMaterialId(1, "published")).thenReturn(audit);

        assertEquals(audit, coordinator.updateMaterialStatusWithAudit(1, "published"));
    }

    @Test
    void updateMaterialSucceedsAndResetsAudit() {
        Material updated = new Material();
        updated.setMaterialId(2);
        when(materialService.updateMaterial(2, updated)).thenReturn(updated);

        Material result = coordinator.updateMaterial(2, updated);

        assertEquals(updated, result);
        verify(auditService).updateAuditStatusByMaterialId(2, "pending");
    }

    @Test
    void updateMaterialSwallowsAuditFailure() {
        Material updated = new Material();
        updated.setMaterialId(2);
        when(materialService.updateMaterial(2, updated)).thenReturn(updated);
        doThrow(new IllegalStateException("audit down"))
                .when(auditService).updateAuditStatusByMaterialId(2, "pending");

        Material result = coordinator.updateMaterial(2, updated);

        assertEquals(updated, result);
    }

    @Test
    void deleteMaterialDeletesDependencies() {
        coordinator.deleteMaterial(5);

        verify(commentService).deleteCommentsByMaterialId(5L);
        verify(auditService).deleteAuditByMaterialId(5);
        verify(materialService).deleteMaterial(5);
    }

    @Test
    void deleteMaterialRethrowsDependencyFailure() {
        doThrow(new IllegalStateException("boom"))
                .when(commentService).deleteCommentsByMaterialId(5L);

        assertThrows(IllegalStateException.class, () -> coordinator.deleteMaterial(5));
    }

    @Test
    void getMaterialByIdDelegates() {
        Material material = new Material();
        when(materialService.getMaterialById(1)).thenReturn(material);

        assertEquals(material, coordinator.getMaterialById(1));
    }

    @Test
    void getAllMaterialsDelegates() {
        List<Material> materials = Collections.singletonList(new Material());
        when(materialService.getAllMaterials()).thenReturn(materials);

        assertEquals(materials, coordinator.getAllMaterials());
    }

    @Test
    void getMaterialsByCategoryDelegates() {
        List<Material> materials = Collections.singletonList(new Material());
        when(materialService.getMaterialsByCategory(3)).thenReturn(materials);

        assertEquals(materials, coordinator.getMaterialsByCategory(3));
    }

    @Test
    void getAllCategoriesDelegates() {
        List<MaterialCategory> categories = Collections.singletonList(new MaterialCategory());
        when(materialService.getAllCategories()).thenReturn(categories);

        assertEquals(categories, coordinator.getAllCategories());
    }
}
