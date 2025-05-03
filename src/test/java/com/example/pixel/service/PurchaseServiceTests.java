package com.example.pixel.service;

import com.example.pixel.entity.Purchase;
import org.junit.jupiter.api.Test;
import org.junit.platform.commons.logging.Logger;
import org.junit.platform.commons.logging.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.Sql.ExecutionPhase;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Sql(scripts = {"/sql/pixel_demo_db.sql"}, executionPhase = ExecutionPhase.BEFORE_TEST_METHOD)
@Transactional
@Rollback(false)
public class PurchaseServiceTests {

    @Autowired
    private PurchaseService purchaseService;

    private static final Logger logger = LoggerFactory.getLogger(PurchaseServiceTests.class);

    @Test
    public void testCreatePurchase() {
        Purchase purchase = new Purchase();
        purchase.setAccountId(1);
        purchase.setMaterialId(1);

        String status="pending";
        Purchase createdPurchase = purchaseService.createPurchase(purchase, status);
        
        assertNotNull(createdPurchase.getPurchaseId(), "Purchase ID should not be null");
        logger.info(() -> "Created Purchase: " + createdPurchase);
    }

    @Test
    public void testGetPurchaseById() {
        Long purchaseId = 1L;
        Purchase purchase = purchaseService.getPurchaseById(purchaseId);
        
        assertNotNull(purchase, "Purchase should exist for ID: " + purchaseId);
        logger.info(() -> "Retrieved Purchase by ID: " + purchase);
    }

    @Test
    public void testGetPurchasesByAccountId() {
        Long accountId = 1L;
        List<Purchase> purchases = purchaseService.getPurchasesByAccountId(accountId);
        
        assertFalse(purchases.isEmpty(), "Purchases list should not be empty");
        logger.info(() -> "Retrieved Purchases by AccountId: " + purchases);
    }

    @Test
    public void testGetPurchasesByMaterialId() {
        Long materialId = 1L;
        List<Purchase> purchases = purchaseService.getPurchasesByMaterialId(materialId);
        
        assertFalse(purchases.isEmpty(), "Purchases list should not be empty");
        logger.info(() -> "Retrieved Purchases by MaterialId: " + purchases);
    }

    @Test
    public void testCancelPurchase() {
        Long purchaseId = 2L;
        purchaseService.cancelPurchase(purchaseId);
        
        assertThrows(RuntimeException.class, () -> purchaseService.getPurchaseById(purchaseId), 
            "Purchase should be cancelled");
        logger.info(() -> "Cancelled Purchase by ID: " + purchaseId);
    }
}
