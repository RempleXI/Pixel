package com.example.pixel.service;

import com.example.pixel.entity.Purchase;
import com.example.pixel.mapper.PurchaseMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PurchaseServiceImplTest {

    private PurchaseMapper purchaseMapper;
    private PurchaseServiceImpl service;

    @BeforeEach
    void setUp() {
        purchaseMapper = mock(PurchaseMapper.class);
        service = new PurchaseServiceImpl(purchaseMapper);
    }

    @Test
    void createPurchaseRejectsMissingAccountId() {
        Purchase purchase = new Purchase();
        purchase.setMaterialId(1);

        assertThrows(IllegalArgumentException.class, () -> service.createPurchase(purchase, "published"));
    }

    @Test
    void createPurchaseRejectsNonPublishedStatus() {
        Purchase purchase = new Purchase();
        purchase.setAccountId(1);

        assertThrows(IllegalStateException.class, () -> service.createPurchase(purchase, "pending"));
    }

    @Test
    void createPurchaseSucceeds() {
        Purchase purchase = new Purchase();
        purchase.setAccountId(1);
        purchase.setMaterialId(2);

        Purchase result = service.createPurchase(purchase, "published");

        assertEquals(purchase, result);
        verify(purchaseMapper).insertPurchase(purchase);
    }

    @Test
    void getPurchaseByIdRejectsMissing() {
        when(purchaseMapper.selectPurchaseById(1L)).thenReturn(null);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.getPurchaseById(1L));
        assertEquals("Purchase not found", ex.getMessage());
    }

    @Test
    void getPurchaseByIdSucceeds() {
        Purchase purchase = new Purchase();
        when(purchaseMapper.selectPurchaseById(1L)).thenReturn(purchase);

        assertEquals(purchase, service.getPurchaseById(1L));
    }

    @Test
    void getPurchasesByAccountIdDelegates() {
        List<Purchase> purchases = Collections.singletonList(new Purchase());
        when(purchaseMapper.selectPurchasesByAccountId(1L)).thenReturn(purchases);

        assertEquals(purchases, service.getPurchasesByAccountId(1L));
    }

    @Test
    void getPurchasesByMaterialIdDelegates() {
        List<Purchase> purchases = Collections.singletonList(new Purchase());
        when(purchaseMapper.selectPurchasesByMaterialId(2L)).thenReturn(purchases);

        assertEquals(purchases, service.getPurchasesByMaterialId(2L));
    }

    @Test
    void cancelPurchaseDelegates() {
        service.cancelPurchase(3L);
        verify(purchaseMapper).deletePurchase(3L);
    }

    @Test
    void deletePurchasesByAccountIdDelegates() {
        service.deletePurchasesByAccountId(4L);
        verify(purchaseMapper).deleteByAccountId(4L);
    }
}
