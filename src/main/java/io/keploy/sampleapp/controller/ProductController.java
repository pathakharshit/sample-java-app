package io.keploy.sampleapp.controller;

import io.keploy.sampleapp.model.Product;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;

/**
 * Sample REST controller with:
 *
 * ✅ DETERMINISTIC endpoints (same response every time — will be GREEN in schema coverage):
 *   GET  /api/products          → fixed product list
 *   GET  /api/products/{id}     → fixed product by id
 *   POST /api/products          → echoes the request body (deterministic given same input)
 *   GET  /api/health            → always { status: "UP" }
 *
 * ❌ NON-DETERMINISTIC endpoints (different response every time — will be RED in schema coverage):
 *   GET  /api/products/random   → random product each call
 *   GET  /api/timestamp         → current server time
 *   GET  /api/uuid              → random UUID
 */
@RestController
@RequestMapping("/api")
@Tag(name = "Products", description = "Product management and utility endpoints")
public class ProductController {

    // Fixed product catalog — deterministic
    private static final Map<String, Product> CATALOG = new LinkedHashMap<>();

    static {
        CATALOG.put("1", new Product("1", "Laptop",   999.99, "Electronics"));
        CATALOG.put("2", new Product("2", "Mouse",     29.99, "Electronics"));
        CATALOG.put("3", new Product("3", "Desk",     249.99, "Furniture"));
        CATALOG.put("4", new Product("4", "Notebook",   4.99, "Stationery"));
    }

    // ─── DETERMINISTIC endpoints ───────────────────────────────────────────────

    @GetMapping("/health")
    @Operation(summary = "Health check — always returns UP (deterministic)")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "sample-app"));
    }

    @GetMapping("/products")
    @Operation(summary = "List all products (deterministic — fixed catalog)")
    public ResponseEntity<List<Product>> listProducts() {
        return ResponseEntity.ok(new ArrayList<>(CATALOG.values()));
    }

    @GetMapping("/products/{id}")
    @Operation(summary = "Get product by ID (deterministic — fixed catalog)")
    public ResponseEntity<?> getProduct(@PathVariable String id) {
        Product product = CATALOG.get(id);
        if (product == null) {
            return ResponseEntity.status(404)
                    .body(Map.of("error", "Product not found", "id", id));
        }
        return ResponseEntity.ok(product);
    }

    @PostMapping("/products")
    @Operation(summary = "Create a product — echoes input (deterministic given same input)")
    public ResponseEntity<Product> createProduct(@RequestBody Product product) {
        // Assign a fixed ID based on name so same input → same output
        String id = String.valueOf(Math.abs(product.getName().hashCode()) % 10000);
        product.setId(id);
        return ResponseEntity.status(201).body(product);
    }

    @DeleteMapping("/products/{id}")
    @Operation(summary = "Delete a product by ID (deterministic)")
    public ResponseEntity<Map<String, String>> deleteProduct(@PathVariable String id) {
        if (!CATALOG.containsKey(id)) {
            return ResponseEntity.status(404)
                    .body(Map.of("error", "Product not found", "id", id));
        }
        return ResponseEntity.ok(Map.of("deleted", id, "status", "success"));
    }

    // ─── NON-DETERMINISTIC endpoints ──────────────────────────────────────────

    @GetMapping("/products/random")
    @Operation(summary = "Random product — different every call (non-deterministic)")
    public ResponseEntity<Product> randomProduct() {
        List<Product> all = new ArrayList<>(CATALOG.values());
        Product random = all.get(new Random().nextInt(all.size()));
        return ResponseEntity.ok(random);
    }

    @GetMapping("/timestamp")
    @Operation(summary = "Current server timestamp — always different (non-deterministic)")
    public ResponseEntity<Map<String, Object>> timestamp() {
        return ResponseEntity.ok(Map.of(
                "timestamp", Instant.now().toString(),
                "epochMs",   System.currentTimeMillis()
        ));
    }

    @GetMapping("/uuid")
    @Operation(summary = "Generate random UUID — always different (non-deterministic)")
    public ResponseEntity<Map<String, String>> uuid() {
        return ResponseEntity.ok(Map.of("uuid", UUID.randomUUID().toString()));
    }
}
