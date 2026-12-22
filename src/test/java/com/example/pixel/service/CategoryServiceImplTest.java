package com.example.pixel.service;

import com.example.pixel.entity.Material;
import com.example.pixel.entity.MaterialCategory;
import com.example.pixel.mapper.CategoryMapper;
import com.example.pixel.mapper.MaterialMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CategoryServiceImplTest {

    private CategoryMapper categoryMapper;
    private MaterialMapper materialMapper;
    private CategoryServiceImpl service;

    @BeforeEach
    void setUp() {
        categoryMapper = mock(CategoryMapper.class);
        materialMapper = mock(MaterialMapper.class);
        service = new CategoryServiceImpl(categoryMapper, materialMapper);
    }

    @Test
    void createCategoryDelegatesAndReturnsSame() {
        MaterialCategory category = new MaterialCategory();
        service.createCategory(category);

        verify(categoryMapper).insert(category);
        assertEquals(category, service.createCategory(category));
    }

    @Test
    void updateCategoryDelegatesAndReturnsSelected() {
        MaterialCategory category = new MaterialCategory();
        category.setCategoryId(2);
        MaterialCategory selected = new MaterialCategory();
        when(categoryMapper.selectById(2)).thenReturn(selected);

        MaterialCategory result = service.updateCategory(category);

        verify(categoryMapper).update(category);
        assertEquals(selected, result);
    }

    @Test
    void deleteCategoryRejectsWhenMaterialsReferenceIt() {
        when(materialMapper.selectByCategoryId(3))
                .thenReturn(Collections.singletonList(new Material()));

        assertThrows(IllegalStateException.class, () -> service.deleteCategory(3));
    }

    @Test
    void deleteCategoryDeletesWhenNoMaterialsReferenceIt() {
        when(materialMapper.selectByCategoryId(3)).thenReturn(Collections.<Material>emptyList());

        service.deleteCategory(3);

        verify(categoryMapper).deleteById(3);
    }

    @Test
    void getCategoryByIdDelegates() {
        MaterialCategory category = new MaterialCategory();
        when(categoryMapper.selectById(4)).thenReturn(category);

        assertEquals(category, service.getCategoryById(4));
    }

    @Test
    void getAllCategoriesDelegates() {
        List<MaterialCategory> categories = Collections.emptyList();
        when(categoryMapper.selectAll()).thenReturn(categories);

        assertEquals(categories, service.getAllCategories());
    }

    @Test
    void getCategoryByNameDelegates() {
        MaterialCategory category = new MaterialCategory();
        when(categoryMapper.selectByName("tools")).thenReturn(category);

        assertEquals(category, service.getCategoryByName("tools"));
    }
}
