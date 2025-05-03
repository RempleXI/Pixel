package com.example.pixel.service;

import com.example.pixel.entity.Purchase;
import java.util.List;

public interface PurchaseService {
    Purchase createPurchase(Purchase purchase, String status);
    Purchase getPurchaseById(Long id);
    List<Purchase> getPurchasesByAccountId(Long accountId);
    List<Purchase> getPurchasesByMaterialId(Long materialId);
    void cancelPurchase(Long id);
    void deletePurchasesByAccountId(Long accountId);
}
