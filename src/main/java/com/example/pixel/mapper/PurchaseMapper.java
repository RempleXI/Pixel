package com.example.pixel.mapper;

import com.example.pixel.entity.Purchase;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface PurchaseMapper {
    @Insert("INSERT INTO purchases(account_id, material_id, purchase_date) " +
            "VALUES(#{accountId}, #{materialId}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertPurchase(Purchase purchase);

    @Select("SELECT * FROM purchases WHERE id = #{id}")
    Purchase selectPurchaseById(Long id);

    @Select("SELECT * FROM purchases WHERE account_id = #{accountId}")
    List<Purchase> selectPurchasesByAccountId(Long accountId);

    @Select("SELECT * FROM purchases WHERE material_id = #{materialId}")
    List<Purchase> selectPurchasesByMaterialId(Long materialId);

    @Delete("DELETE FROM purchases WHERE id = #{id}")
    void deletePurchase(Long id);
}
