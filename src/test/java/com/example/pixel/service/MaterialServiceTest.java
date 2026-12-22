package com.example.pixel.service;

import com.example.pixel.entity.Material;
import com.example.pixel.entity.MaterialCategory;
import com.example.pixel.mapper.MaterialMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MaterialServiceTest {

    private MaterialMapper materialMapper;
    private MaterialAuditCoordinator coordinator;
    private MaterialService service;

    @BeforeEach
    void setUp() {
        materialMapper = mock(MaterialMapper.class);
        coordinator = mock(MaterialAuditCoordinator.class);
        service = new MaterialService(materialMapper);
        service.setCoordinator(coordinator);
    }

    @Test
    void createMaterialWithNonEmptyFileSetsFileSize() {
        Material material = new Material();
        material.setFile(new byte[]{1, 2, 3});

        Material result = service.createMaterial(material);

        assertEquals(Long.valueOf(3L), result.getFileSize());
        verify(materialMapper).insert(material);
    }

    @Test
    void createMaterialWithEmptyFileSetsZero() {
        Material material = new Material();
        material.setFile(new byte[0]);

        Material result = service.createMaterial(material);

        assertEquals(Long.valueOf(0L), result.getFileSize());
    }

    @Test
    void createMaterialWithNullFileSetsZero() {
        Material material = new Material();

        Material result = service.createMaterial(material);

        assertEquals(Long.valueOf(0L), result.getFileSize());
    }

    @Test
    void updateMaterialRejectsMissingExisting() {
        when(materialMapper.selectById(1)).thenReturn(null);

        assertThrows(RuntimeException.class, () -> service.updateMaterial(1, new Material()));
    }

    @Test
    void updateMaterialWithFileUsesFileLength() {
        Material existing = new Material();
        existing.setAuthorId(5);
        existing.setFileSize(10L);
        when(materialMapper.selectById(1)).thenReturn(existing);

        Material material = new Material();
        material.setFile(new byte[]{1, 2});
        Material result = service.updateMaterial(1, material);

        assertEquals(Long.valueOf(2L), result.getFileSize());
        assertEquals(Integer.valueOf(5), result.getAuthorId());
        assertEquals(Integer.valueOf(1), result.getMaterialId());
        verify(materialMapper).update(material);
    }

    @Test
    void updateMaterialWithoutFileKeepsExistingFileSize() {
        Material existing = new Material();
        existing.setAuthorId(5);
        existing.setFileSize(77L);
        when(materialMapper.selectById(1)).thenReturn(existing);

        Material material = new Material();
        Material result = service.updateMaterial(1, material);

        assertEquals(Long.valueOf(77L), result.getFileSize());
    }

    @Test
    void deleteMaterialDelegates() {
        service.deleteMaterial(3);
        verify(materialMapper).deleteById(3);
    }

    @Test
    void getMaterialByIdRejectsMissing() {
        when(materialMapper.selectById(2)).thenReturn(null);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.getMaterialById(2));
        assertEquals("素材未找到", ex.getMessage());
    }

    @Test
    void getMaterialByIdSucceeds() {
        Material material = new Material();
        when(materialMapper.selectById(2)).thenReturn(material);

        assertEquals(material, service.getMaterialById(2));
    }

    @Test
    void getAllMaterialsDelegates() {
        List<Material> materials = Collections.singletonList(new Material());
        when(materialMapper.selectAll()).thenReturn(materials);

        assertEquals(materials, service.getAllMaterials());
    }

    @Test
    void getMaterialsByCategoryDelegates() {
        List<Material> materials = Collections.singletonList(new Material());
        when(materialMapper.selectByCategoryId(4)).thenReturn(materials);

        assertEquals(materials, service.getMaterialsByCategory(4));
    }

    @Test
    void updateMaterialStatusRejectsInvalidStatus() {
        assertThrows(RuntimeException.class, () -> service.updateMaterialStatus(1, "draft"));
    }

    @Test
    void updateMaterialStatusRejectsMissingMaterialAfterCoordination() {
        when(materialMapper.selectById(1)).thenReturn(null);

        assertThrows(RuntimeException.class, () -> service.updateMaterialStatus(1, "published"));
        verify(coordinator).updateMaterialStatusWithAudit(1, "published");
    }

    @Test
    void updateMaterialStatusSucceeds() {
        Material material = new Material();
        when(materialMapper.selectById(1)).thenReturn(material);

        Material result = service.updateMaterialStatus(1, "archived");

        assertEquals(material, result);
    }

    @Test
    void getAllCategoriesDelegates() {
        List<MaterialCategory> categories = Collections.singletonList(new MaterialCategory());
        when(materialMapper.selectAllCategories()).thenReturn(categories);

        assertEquals(categories, service.getAllCategories());
    }

    @Test
    void deleteMaterialsByAuthorIdDelegates() {
        service.deleteMaterialsByAuthorId(6);
        verify(materialMapper).deleteByAuthorId(6);
    }

    @Test
    void getMaterialsByAuthorDelegates() {
        List<Material> materials = Collections.singletonList(new Material());
        when(materialMapper.selectByAuthorId(6)).thenReturn(materials);

        assertEquals(materials, service.getMaterialsByAuthor(6));
    }
}
