package com.example.pixel.controller;

import com.example.pixel.entity.MaterialCategory;
import com.example.pixel.service.CategoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CategoryControllerTest {

    private CategoryService categoryService;
    private CategoryController controller;

    @BeforeEach
    void setUp() {
        categoryService = mock(CategoryService.class);
        controller = new CategoryController(categoryService);
    }

    @Test
    void createCategoryDelegates() {
        MaterialCategory category = new MaterialCategory();
        when(categoryService.createCategory(category)).thenReturn(category);

        ResponseEntity<MaterialCategory> result = controller.createCategory(category);

        assertEquals(category, result.getBody());
    }

    @Test
    void updateCategorySetsIdAndDelegates() {
        MaterialCategory category = new MaterialCategory();
        MaterialCategory updated = new MaterialCategory();
        when(categoryService.updateCategory(category)).thenReturn(updated);

        ResponseEntity<MaterialCategory> result = controller.updateCategory(2, category);

        assertEquals(Integer.valueOf(2), category.getCategoryId());
        assertEquals(updated, result.getBody());
    }

    @Test
    void deleteCategoryDelegates() {
        ResponseEntity<Void> result = controller.deleteCategory(3);

        assertEquals(HttpStatus.NO_CONTENT, result.getStatusCode());
        verify(categoryService).deleteCategory(3);
    }

    @Test
    void getCategoryByIdDelegates() {
        MaterialCategory category = new MaterialCategory();
        when(categoryService.getCategoryById(4)).thenReturn(category);

        assertEquals(category, controller.getCategoryById(4).getBody());
    }

    @Test
    void getAllCategoriesDelegates() {
        List<MaterialCategory> categories = Arrays.asList(new MaterialCategory());
        when(categoryService.getAllCategories()).thenReturn(categories);

        assertEquals(categories, controller.getAllCategories().getBody());
    }

    @Test
    void getCategoryByNameDelegates() {
        MaterialCategory category = new MaterialCategory();
        when(categoryService.getCategoryByName("tools")).thenReturn(category);

        assertEquals(category, controller.getCategoryByName("tools").getBody());
    }
}
