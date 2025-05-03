package com.example.pixel.service;

import com.example.pixel.entity.Material;
import com.example.pixel.entity.MaterialCategory;
import com.example.pixel.mapper.CategoryMapper;
import com.example.pixel.mapper.MaterialMapper;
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

    private final MaterialMapper materialMapper;

    @Override
    public void deleteCategory(int categoryId) {
        // 检查是否有素材引用该分类
        List<Material> materials = materialMapper.selectByCategoryId(categoryId);
        if (!materials.isEmpty()) {
            throw new IllegalStateException("无法删除分类，因为有素材引用该分类");
        }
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
