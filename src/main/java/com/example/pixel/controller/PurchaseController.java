package com.example.pixel.controller;

import com.example.pixel.entity.Purchase;
import com.example.pixel.service.PurchaseService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/purchases")
public class PurchaseController {

    private final PurchaseService purchaseService;

    public PurchaseController(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }

    @PostMapping
    public Purchase createPurchase(@RequestBody Purchase purchase, @RequestParam String status) {
        return purchaseService.createPurchase(purchase, status);
    }

    @GetMapping("/{id}")
    public Purchase getPurchase(@PathVariable Long id) {
        return purchaseService.getPurchaseById(id);
    }

    @GetMapping("/account/{accountId}")
    public List<Purchase> getPurchasesByAccount(@PathVariable Long accountId) {
        return purchaseService.getPurchasesByAccountId(accountId);
    }

    @GetMapping("/material/{materialId}")
    public List<Purchase> getPurchasesByMaterial(@PathVariable Long materialId) {
        return purchaseService.getPurchasesByMaterialId(materialId);
    }

    @DeleteMapping("/{id}")
    public void cancelPurchase(@PathVariable Long id) {
        purchaseService.cancelPurchase(id);
    }
}
