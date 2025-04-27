package com.example.pixel.mapper;

import com.example.pixel.entity.MaterialCategory;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CategoryMapper {
    @Insert("INSERT INTO material_category (category_name, tags) VALUES (#{categoryName}, #{tags})")
    @Options(useGeneratedKeys = true, keyProperty = "categoryId")
    void insert(MaterialCategory category);

    @Update("UPDATE material_category SET category_name=#{categoryName}, tags=#{tags} WHERE category_id=#{categoryId}")
    void update(MaterialCategory category);

    @Delete("DELETE FROM material_category WHERE category_id=#{categoryId}")
    void deleteById(int categoryId);

    @Select("SELECT * FROM material_category WHERE category_id=#{categoryId}")
    MaterialCategory selectById(int categoryId);

    @Select("SELECT * FROM material_category")
    List<MaterialCategory> selectAll();

    @Select("SELECT * FROM material_category WHERE category_name=#{categoryName}")
    MaterialCategory selectByName(String categoryName);
}
