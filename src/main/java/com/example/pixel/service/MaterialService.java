package com.example.pixel.service;



import com.example.pixel.entity.Material;
import com.example.pixel.mapper.MaterialMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MaterialService {

    private final MaterialMapper materialMapper;

    public Material createMaterial(Material material) {
        //检查是否存在同名的素材
        if (isMaterialExists(material.getTitle())){
            throw new RuntimeException(String.format("标题为 %s 的素材已存在", material.getTitle()));
        }

        if (material.getAuthorId()==null){
            throw new RuntimeException("作者ID未提供");
        }

        material.setUploadTime(LocalDateTime.now());

        int result = materialMapper.insert(material);
        if (result <= 0) {
            throw new RuntimeException("新建素材失败");
        }
        return material;
    }

    public Material updateMaterial(int materialId,Material material) {
        Material materialFromDb = materialMapper.selectById(materialId);
        if (materialFromDb == null) {
            throw new RuntimeException(String.format("素材 %d 不存在", materialId));
        }



        if (materialFromDb.getAuthorId()==null){
            throw new RuntimeException("作者ID未提供");
        }

        materialFromDb.setUploadTime(LocalDateTime.now());

        materialFromDb.setTitle(material.getTitle());
        materialFromDb.setAuthorId(material.getAuthorId());
        materialFromDb.setDescription(material.getDescription());
        materialFromDb.setFileSize(material.getFileSize());

        int result = materialMapper.update(materialFromDb);
        if (result <= 0) {
            throw new RuntimeException("更新素材失败");
        }

        return materialFromDb;
    }

    public void deleteMaterial(int materialId) {
        int result = materialMapper.deleteById(materialId);
        if (result <= 0) {
            throw new RuntimeException(String.format("删除素材 %d 失败", materialId));
        }
    }

    public Material getMaterialById(int materialId) {
        Material material = materialMapper.selectById(materialId);
        if (material == null) {
            throw new RuntimeException(String.format("素材 %d 不存在", materialId));
        }
        return material;
    }

    public List<Material> getAllMaterials() {
        return materialMapper.selectAll();
    }

    public List<Material> getMaterialsByAuthorId(int authorId) {
    return materialMapper.selectByAuthorId(authorId);
}


    private boolean isMaterialExists(String title) {
        return materialMapper.countByTitle(title) > 0;
    }


    public List<Material> getMaterialsByCategoryId(int categoryId) {
        return materialMapper.selectAll().stream()
                .filter(material -> material.getMaterialCategory().getCategoryId() == categoryId)
                .collect(Collectors.toList());
    }
}
