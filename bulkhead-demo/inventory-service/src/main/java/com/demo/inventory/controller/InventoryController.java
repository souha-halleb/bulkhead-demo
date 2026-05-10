package com.demo.inventory.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Random;

@Slf4j
@RestController
@RequestMapping("/inventory")
public class InventoryController {

    private final Random random = new Random();

    /**
     * Vérification du stock d'un produit
     * Simule un traitement lent (2-4 secondes) pour déclencher le Bulkhead
     *
     * Test: GET http://localhost:8081/inventory/stock/PROD-001
     */
    @GetMapping("/stock/{productId}")
    public Map<String, Object> getStock(@PathVariable String productId) throws InterruptedException {
        log.info("[INVENTORY] Vérification stock pour: {}", productId);

        // Simulation d'un traitement lent (2 à 4 secondes)
        int delay = 2000 + random.nextInt(2000);
        log.info("[INVENTORY] Traitement en cours... {}ms", delay);
        Thread.sleep(delay);

        int quantity = random.nextInt(100);
        log.info("[INVENTORY] Stock trouvé: {} unités pour {}", quantity, productId);

        return Map.of(
            "productId", productId,
            "quantity",  quantity,
            "status",    quantity > 0 ? "IN_STOCK" : "OUT_OF_STOCK"
        );
    }

    /**
     * Endpoint de santé simple
     */
    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "service", "inventory-service");
    }
}
