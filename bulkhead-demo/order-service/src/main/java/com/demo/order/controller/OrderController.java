package com.demo.order.controller;

import com.demo.order.service.InventoryClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final InventoryClient inventoryClient;

    /**
     * Passer une commande → vérifie le stock via inventory-service
     * Protégé par le Bulkhead : si trop d'appels simultanés → fallback
     *
     * Test: GET http://localhost:8080/orders/place?productId=PROD-001
     */
    @GetMapping("/place")
    public Map<String, String> placeOrder(@RequestParam String productId) {
        log.info("[ORDER] Nouvelle commande pour: {}", productId);
        String stockStatus = inventoryClient.checkStock(productId);
        return Map.of(
            "orderId",     "ORD-" + System.currentTimeMillis(),
            "productId",   productId,
            "stockStatus", stockStatus
        );
    }
}
