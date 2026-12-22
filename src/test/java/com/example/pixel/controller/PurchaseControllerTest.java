package com.example.pixel.controller;

import com.example.pixel.entity.Purchase;
import com.example.pixel.service.PurchaseService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PurchaseControllerTest {

    private PurchaseService purchaseService;
    private PurchaseController controller;

    @BeforeEach
    void setUp() {
        purchaseService = mock(PurchaseService.class);
        controller = new PurchaseController(purchaseService);
    }

    @Test
    void createPurchaseDelegates() {
        Purchase purchase = new Purchase();
        when(purchaseService.createPurchase(purchase, "published")).thenReturn(purchase);

        assertEquals(purchase, controller.createPurchase(purchase, "published"));
    }

    @Test
    void getPurchaseDelegates() {
        Purchase purchase = new Purchase();
        when(purchaseService.getPurchaseById(1L)).thenReturn(purchase);

        assertEquals(purchase, controller.getPurchase(1L));
    }

    @Test
    void getPurchasesByAccountDelegates() {
        List<Purchase> purchases = Arrays.asList(new Purchase());
        when(purchaseService.getPurchasesByAccountId(1L)).thenReturn(purchases);

        assertEquals(purchases, controller.getPurchasesByAccount(1L));
    }

    @Test
    void getPurchasesByMaterialDelegates() {
        List<Purchase> purchases = Arrays.asList(new Purchase());
        when(purchaseService.getPurchasesByMaterialId(1L)).thenReturn(purchases);

        assertEquals(purchases, controller.getPurchasesByMaterial(1L));
    }

    @Test
    void cancelPurchaseDelegates() {
        controller.cancelPurchase(2L);
        verify(purchaseService).cancelPurchase(2L);
    }
}
