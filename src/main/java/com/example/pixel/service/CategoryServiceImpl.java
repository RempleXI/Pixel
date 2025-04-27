package com.example.pixel.service;

import com.example.pixel.entity.MaterialCategory;
import com.example.pixel.mapper.CategoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;

    @Override
    public MaterialCategory createCategory(MaterialCategory category) {
        categoryMapper.insert(category);
        return category;
    }

    @Override
    public MaterialCategory updateCategory(MaterialCategory category) {
        categoryMapper.update(category);
        return categoryMapper.selectById(category.getCategoryId());
    }

    @Override
    public void deleteCategory(int categoryId) {
        categoryMapper.deleteById(categoryId);
    }

    @Override
    public MaterialCategory getCategoryById(int categoryId) {
        return categoryMapper.selectById(categoryId);
    }

    @Override
    public List<MaterialCategory> getAllCategories() {
        return categoryMapper.selectAll();
    }

    @Override
    public MaterialCategory getCategoryByName(String categoryName) {
        return categoryMapper.selectByName(categoryName);
    }
}
