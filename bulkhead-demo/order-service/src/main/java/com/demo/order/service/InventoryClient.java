package com.demo.order.service;

import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryClient {

    private final RestTemplate restTemplate;

    @Value("${inventory.service.url}")
    private String inventoryUrl;

    // ----------------------------------------------------------------
    // Semaphore Bulkhead
    // Limite les appels CONCURRENTS à inventoryBulkhead (max 3)
    // Si dépassé → fallback immédiat sans bloquer le thread appelant
    // ----------------------------------------------------------------
    @Bulkhead(name = "inventoryBulkhead", fallbackMethod = "fallbackCheckStock")
    public String checkStock(String productId) {
        log.info("[ORDER] Appel inventory pour produit: {}", productId);
        String url = inventoryUrl + "/inventory/stock/" + productId;
        return restTemplate.getForObject(url, String.class);
    }

    // ----------------------------------------------------------------
    // Méthode de fallback appelée quand le Bulkhead est saturé
    // Doit avoir la même signature + BulkheadFullException en paramètre
    // ----------------------------------------------------------------
    public String fallbackCheckStock(String productId, io.github.resilience4j.bulkhead.BulkheadFullException e) {
        log.warn("[ORDER] Bulkhead SATURÉ pour produit: {} → fallback déclenché", productId);
        return "FALLBACK: Stock indisponible pour " + productId + " (trop de requêtes simultanées)";
    }
}
