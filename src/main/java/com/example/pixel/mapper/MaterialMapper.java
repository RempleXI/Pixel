package com.example.pixel.mapper;

import com.example.pixel.entity.Material;
import com.example.pixel.entity.MaterialCategory;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface MaterialMapper {

    @Insert("INSERT INTO material (title, author_id, category_id, description, file_size, upload_time) " +
            "VALUES (#{title}, #{authorId}, #{categoryId}, #{description}, #{fileSize}, #{uploadTime})")
    @Options(useGeneratedKeys = true, keyProperty = "materialId")
    void insert(Material material);

    @Update("UPDATE material SET title=#{title}, category_id=#{categoryId}, description=#{description}, " +
            "file_size=#{fileSize} WHERE material_id=#{materialId}")
    void update(Material material);

    @Delete("DELETE FROM material WHERE material_id=#{materialId}")
    void deleteById(int materialId);

    @Select("SELECT * FROM material WHERE material_id=#{materialId}")
    Material selectById(int materialId);

    @Select("SELECT * FROM material")
    List<Material> selectAll();

    @Select("SELECT * FROM material_category")
    List<MaterialCategory> selectAllCategories();
}
