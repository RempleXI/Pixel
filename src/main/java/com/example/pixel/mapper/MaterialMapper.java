package com.example.pixel.mapper;

import com.example.pixel.entity.Material;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface MaterialMapper {

    @Insert("INSERT INTO material (title, author_id, category_id,description, file_size) VALUES (#{title}, #{authorId}, #{categoryId},#{description}, #{fileSize})")
    @Options(useGeneratedKeys = true, keyProperty = "accountId")
    int insert(Material material);

    @Update("UPDATE material SET title = #{title}, author_id = #{authorId}, description = #{description}, file_size = #{fileSize} WHERE material_id = #{materialId}")
    int update(Material material);

    @Delete("DELETE FROM material WHERE material_id = #{materialId}")
    int deleteById(int materialId);

    @Select("SELECT * FROM material WHERE material_id = #{materialId}")
    Material selectById(int materialId);

    @Select("SELECT * FROM material WHERE author_id = #{authorId}")
    List<Material> selectByAuthorId(int authorId);

    @Select("SELECT * FROM material")
    List<Material> selectAll();

    @Select("SELECT * FROM material WHERE category_id = #{categoryId}")
    List<Material> selectByCategoryId(int categoryId);

    @Select("SELECT COUNT(*) FROM material WHERE title = #{title}")
    int countByTitle(String title);
}
