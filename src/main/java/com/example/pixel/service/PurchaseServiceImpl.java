package com.example.pixel.service;

import com.example.pixel.entity.Material;
import com.example.pixel.entity.Purchase;
import com.example.pixel.mapper.PurchaseMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class PurchaseServiceImpl implements PurchaseService {

    private final PurchaseMapper purchaseMapper;

    public PurchaseServiceImpl(PurchaseMapper purchaseMapper) {
        this.purchaseMapper = purchaseMapper;
    }

    @Override
    public Purchase createPurchase(Purchase purchase, String status) {
        // 验证account_id
        if (purchase.getAccountId() == null) {
            throw new IllegalArgumentException("account_id不能为空");
        }

        // 验证素材状态
        if (!"published".equals(status)) {
            throw new IllegalStateException("该素材未上架，无法购买");
        }

        purchaseMapper.insertPurchase(purchase);
        return purchase;
    }

    @Override
    public Purchase getPurchaseById(Long id) {
        Purchase purchase = purchaseMapper.selectPurchaseById(id);
        if (purchase == null) {
            throw new RuntimeException("Purchase not found");
        }
        return purchase;
    }

    @Override
    public List<Purchase> getPurchasesByAccountId(Long accountId) {
        return purchaseMapper.selectPurchasesByAccountId(accountId);
    }

    @Override
    public List<Purchase> getPurchasesByMaterialId(Long materialId) {
        return purchaseMapper.selectPurchasesByMaterialId(materialId);
    }

    @Override
    public void cancelPurchase(Long id) {
        purchaseMapper.deletePurchase(id);
    }

    @Override
    public void deletePurchasesByAccountId(Long accountId) {
        purchaseMapper.deleteByAccountId(accountId);
    }
}
