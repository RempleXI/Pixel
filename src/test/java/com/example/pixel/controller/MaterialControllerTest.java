package com.example.pixel.controller;

import com.example.pixel.entity.Audit;
import com.example.pixel.entity.Material;
import com.example.pixel.entity.MaterialCategory;
import com.example.pixel.service.CategoryService;
import com.example.pixel.service.MaterialAuditCoordinator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MaterialControllerTest {

    private MaterialAuditCoordinator coordinator;
    private CategoryService categoryService;
    private MaterialController controller;

    @BeforeEach
    void setUp() {
        coordinator = mock(MaterialAuditCoordinator.class);
        categoryService = mock(CategoryService.class);
        controller = new MaterialController(coordinator, categoryService);
    }

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void createMaterialWithoutFileDelegates() {
        Material created = new Material();
        when(coordinator.createMaterialWithAudit(any(Material.class))).thenReturn(created);

        ResponseEntity<Material> result = controller.createMaterial(
                "Title", "1", "2", "Desc", null);

        assertEquals(created, result.getBody());
        verify(coordinator).createMaterialWithAudit(any(Material.class));
    }

    @Test
    void createMaterialWithFileReadsBytes() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "a.bin",
                "application/octet-stream", new byte[]{1, 2, 3});
        Material created = new Material();
        when(coordinator.createMaterialWithAudit(any(Material.class))).thenReturn(created);

        ResponseEntity<Material> result = controller.createMaterial(
                "Title", "1", "2", "Desc", file);

        assertEquals(created, result.getBody());
        verify(coordinator).createMaterialWithAudit(any(Material.class));
    }

    @Test
    void createMaterialWithEmptyFileReadsNoBytes() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "empty.bin",
                "application/octet-stream", new byte[0]);
        Material created = new Material();
        when(coordinator.createMaterialWithAudit(any(Material.class))).thenReturn(created);

        ResponseEntity<Material> result = controller.createMaterial(
                "Title", "1", "2", "Desc", file);

        assertEquals(created, result.getBody());
    }

    @Test
    void createMaterialThrowsWhenFileReadFails() throws Exception {
        MockMultipartFile file = mock(MockMultipartFile.class);
        when(file.isEmpty()).thenReturn(false);
        when(file.getBytes()).thenThrow(new IOException("read fail"));

        assertThrows(RuntimeException.class,
                () -> controller.createMaterial("Title", "1", "2", "Desc", file));
    }

    @Test
    void updateMaterialWithoutFileDelegates() {
        Material updated = new Material();
        when(coordinator.updateMaterial(any(Integer.class), any(Material.class))).thenReturn(updated);

        ResponseEntity<Material> result = controller.updateMaterial(
                3, "Title", "2", "Desc", null);

        assertEquals(updated, result.getBody());
    }

    @Test
    void updateMaterialWithFileReadsBytes() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "a.bin",
                "application/octet-stream", new byte[]{1, 2});
        Material updated = new Material();
        when(coordinator.updateMaterial(any(Integer.class), any(Material.class))).thenReturn(updated);

        ResponseEntity<Material> result = controller.updateMaterial(
                3, "Title", "2", "Desc", file);

        assertEquals(updated, result.getBody());
    }

    @Test
    void updateMaterialThrowsWhenFileReadFails() throws Exception {
        MockMultipartFile file = mock(MockMultipartFile.class);
        when(file.isEmpty()).thenReturn(false);
        when(file.getBytes()).thenThrow(new IOException("read fail"));

        assertThrows(RuntimeException.class,
                () -> controller.updateMaterial(3, "Title", "2", "Desc", file));
    }

    @Test
    void deleteMaterialByOwnerSucceeds() {
        Material material = new Material();
        material.setAuthorId(5);
        when(coordinator.getMaterialById(1)).thenReturn(material);

        ResponseEntity<Void> result = controller.deleteMaterial(1, "5");

        assertEquals(HttpStatus.NO_CONTENT, result.getStatusCode());
        verify(coordinator).deleteMaterial(1);
    }

    @Test
    void deleteMaterialByNonOwnerThrows() {
        Material material = new Material();
        material.setAuthorId(5);
        when(coordinator.getMaterialById(1)).thenReturn(material);

        assertThrows(AccessDeniedException.class, () -> controller.deleteMaterial(1, "6"));
    }

    @Test
    void deleteMaterialUsesAuthenticationNameWhenHeaderMissing() {
        Material material = new Material();
        material.setAuthorId(7);
        when(coordinator.getMaterialById(1)).thenReturn(material);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("7", "pass"));

        ResponseEntity<Void> result = controller.deleteMaterial(1, null);

        assertEquals(HttpStatus.NO_CONTENT, result.getStatusCode());
    }

    @Test
    void deleteMaterialWithInvalidUserIdThrows() {
        Material material = new Material();
        material.setAuthorId(5);
        when(coordinator.getMaterialById(1)).thenReturn(material);

        assertThrows(AccessDeniedException.class, () -> controller.deleteMaterial(1, "abc"));
    }

    @Test
    void getMaterialByIdDelegates() {
        Material material = new Material();
        when(coordinator.getMaterialById(1)).thenReturn(material);

        assertEquals(material, controller.getMaterialById(1).getBody());
    }

    @Test
    void getAllMaterialsWithoutCategoryDelegates() {
        List<Material> materials = Arrays.asList(new Material());
        when(coordinator.getAllMaterials()).thenReturn(materials);

        assertEquals(materials, controller.getAllMaterials(null).getBody());
    }

    @Test
    void getAllMaterialsWithCategoryDelegates() {
        List<Material> materials = Arrays.asList(new Material());
        when(coordinator.getMaterialsByCategory(2)).thenReturn(materials);

        assertEquals(materials, controller.getAllMaterials(2).getBody());
    }

    @Test
    void getAllMaterialsForAdminDelegates() {
        List<Material> materials = Arrays.asList(new Material());
        when(coordinator.getAllMaterials()).thenReturn(materials);

        assertEquals(materials, controller.getAllMaterialsForAdmin().getBody());
    }

    @Test
    void createMaterialByAdminDelegates() {
        Material material = new Material();
        when(coordinator.createMaterialWithAudit(material)).thenReturn(material);

        assertEquals(material, controller.createMaterialByAdmin(material).getBody());
    }

    @Test
    void updateMaterialByAdminDelegates() {
        Material material = new Material();
        when(coordinator.updateMaterial(2, material)).thenReturn(material);

        assertEquals(material, controller.updateMaterialByAdmin(2, material).getBody());
    }

    @Test
    void deleteMaterialByAdminDelegates() {
        ResponseEntity<Void> result = controller.deleteMaterialByAdmin(2);

        assertEquals(HttpStatus.NO_CONTENT, result.getStatusCode());
        verify(coordinator).deleteMaterial(2);
    }

    @Test
    void updateMaterialStatusDelegates() {
        Audit audit = new Audit();
        when(coordinator.updateMaterialStatusWithAudit(1, "published")).thenReturn(audit);

        assertEquals(audit, controller.updateMaterialStatus(1, "published").getBody());
    }

    @Test
    void getAllCategoriesInMaterialEndpointDelegates() {
        List<MaterialCategory> categories = Arrays.asList(new MaterialCategory());
        when(categoryService.getAllCategories()).thenReturn(categories);

        assertEquals(categories, controller.getAllCategories().getBody());
    }

    @Test
    void createCategoryInMaterialEndpointDelegates() {
        MaterialCategory category = new MaterialCategory();
        when(categoryService.createCategory(category)).thenReturn(category);

        assertEquals(category, controller.createCategory(category).getBody());
    }

    @Test
    void updateCategoryInMaterialEndpointSetsId() {
        MaterialCategory category = new MaterialCategory();
        MaterialCategory updated = new MaterialCategory();
        when(categoryService.updateCategory(category)).thenReturn(updated);

        assertEquals(updated, controller.updateCategory(4, category).getBody());
        assertEquals(Integer.valueOf(4), category.getCategoryId());
    }

    @Test
    void deleteCategoryInMaterialEndpointDelegates() {
        ResponseEntity<Void> result = controller.deleteCategory(4);

        assertEquals(HttpStatus.NO_CONTENT, result.getStatusCode());
        verify(categoryService).deleteCategory(4);
    }

    @Test
    void updateMaterialWithEmptyFileReadsNoBytes() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "empty.bin",
                "application/octet-stream", new byte[0]);
        Material updated = new Material();
        when(coordinator.updateMaterial(any(Integer.class), any(Material.class))).thenReturn(updated);

        ResponseEntity<Material> result = controller.updateMaterial(
                3, "Title", "2", "Desc", file);

        assertEquals(updated, result.getBody());
    }
}
