package com.example.pixel.service;

import com.example.pixel.entity.MaterialCategory;
import java.util.List;

public interface CategoryService {
    MaterialCategory createCategory(MaterialCategory category);
    MaterialCategory updateCategory(MaterialCategory category);
    void deleteCategory(int categoryId);
    MaterialCategory getCategoryById(int categoryId);
    List<MaterialCategory> getAllCategories();
    MaterialCategory getCategoryByName(String categoryName);
}
