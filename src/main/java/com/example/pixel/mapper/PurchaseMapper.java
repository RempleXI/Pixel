package com.example.pixel.mapper;

import com.example.pixel.entity.Purchase;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface PurchaseMapper {
    @Insert("INSERT INTO purchase(account_id, material_id, purchase_time) " +
            "VALUES(#{accountId}, #{materialId}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "purchaseId")
    void insertPurchase(Purchase purchase);

    @Select("SELECT * FROM purchase WHERE purchase_id = #{id}")
    Purchase selectPurchaseById(Long id);

    @Select("SELECT * FROM purchase WHERE account_id = #{accountId}")
    List<Purchase> selectPurchasesByAccountId(Long accountId);

    @Select("SELECT * FROM purchase WHERE material_id = #{materialId}")
    List<Purchase> selectPurchasesByMaterialId(Long materialId);

    @Delete("DELETE FROM purchase WHERE purchase_id = #{id}")
    void deletePurchase(Long id);

    @Delete("DELETE FROM purchase WHERE account_id = #{accountId}")
    void deleteByAccountId(Long accountId);
}
