# Bulkhead Pattern Demo — Spring Boot + Resilience4j

## Architecture

```
Client (curl / browser)
       │
       ▼
┌─────────────────────────┐
│   order-service :8080   │
│                         │
│  OrderController        │
│       │                 │
│  InventoryClient        │  ← @Bulkhead ici
│  max-concurrent: 3      │
│  max-wait: 500ms        │
└──────────┬──────────────┘
           │ RestTemplate
           ▼
┌─────────────────────────┐
│ inventory-service :8081 │
│                         │
│  Répond en 2-4 sec      │
│  (simulation lenteur)   │
└─────────────────────────┘
```

## Lancer les services

### Terminal 1 — inventory-service
```bash
cd inventory-service
mvn spring-boot:run
```

### Terminal 2 — order-service
```bash
cd order-service
mvn spring-boot:run
```

---

## Tester le Bulkhead

### Test simple (1 requête)
```bash
curl "http://localhost:8080/orders/place?productId=PROD-001"
```

### Test de saturation — lancer 10 requêtes en parallèle
```bash
for i in {1..10}; do
  curl "http://localhost:8080/orders/place?productId=PROD-00$i" &
done
wait
```

**Résultat attendu :**
- Les 3 premières requêtes → traitées normalement (stock réel)
- Les suivantes → **FALLBACK déclenché** immédiatement (Bulkhead saturé)

### Vérifier l'état du Bulkhead (Actuator)
```bash
curl http://localhost:8080/actuator/bulkheads
curl http://localhost:8080/actuator/health
```

---

## Comment fonctionne le Bulkhead ici ?

| Config                | Valeur | Signification                              |
|-----------------------|--------|--------------------------------------------|
| `max-concurrent-calls`| 3      | Max 3 appels vers inventory en même temps  |
| `max-wait-duration`   | 500ms  | Attente max avant de rejeter la requête    |

Quand un 4e appel arrive alors que 3 sont déjà en cours :
1. Il attend 500ms
2. Si aucun slot libéré → `BulkheadFullException`
3. → `fallbackCheckStock()` est appelé
4. → Réponse immédiate au client, inventory-service non surchargé ✅

---

## Résumé du pattern Bulkhead

Le pattern **Bulkhead** (cloison étanche) isole les ressources pour éviter
qu'une défaillance d'un service ne propage à tout le système.

Comme dans un navire où les compartiments étanches empêchent le naufrage
si un seul est percé, le Bulkhead limite les appels concurrents vers
un service externe pour protéger l'ensemble de l'application.
