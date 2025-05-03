package com.example.pixel.service;

import com.example.pixel.entity.Purchase;
import com.example.pixel.mapper.PurchaseMapper;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class PurchaseServiceImpl implements PurchaseService {

    private final PurchaseMapper purchaseMapper;

    public PurchaseServiceImpl(PurchaseMapper purchaseMapper) {
        this.purchaseMapper = purchaseMapper;
    }

    @Override
    public Purchase createPurchase(Purchase purchase) {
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
