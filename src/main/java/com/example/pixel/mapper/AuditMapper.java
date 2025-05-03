package com.example.pixel.mapper;

import com.example.pixel.entity.Audit;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface AuditMapper {

    @Select("SELECT * FROM audit WHERE material_id = #{materialId}")
    Audit selectByMaterialId(@Param("materialId") Integer materialId);

    @Select("SELECT * FROM audit WHERE audit_id = #{auditId}")
    Audit selectById(@Param("auditId") Integer auditId);

    @Update("UPDATE audit SET status = #{status}, auditor_id = #{auditorId}, audit_time = #{auditTime} " +
            "WHERE audit_id = #{auditId}")
    void update(Audit audit);

    @Insert("INSERT INTO audit (material_id, status) VALUES (#{materialId}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "auditId")
    void insert(Audit audit);

    @Select("SELECT * FROM audit")
    List<Audit> selectAll();

    @Delete("DELETE FROM audit WHERE material_id = #{materialId}")
    void deleteByMaterialId(@Param("materialId") Integer materialId);

    @Delete("DELETE FROM audit WHERE auditor_id = #{auditorId}")
    void deleteByAuditorId(@Param("auditorId") Integer auditorId);
}
