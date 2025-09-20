package com.example.demo.controller;

import com.example.demo.model.Product;
import com.example.demo.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "http://localhost:3000")
public class ProductController {

    @Autowired
    private ProductRepository repo;

    /* ---------------------- CLIENT FEATURES ---------------------- */

    // GET /api/products/search?q=some-keyword
    @CrossOrigin(origins = "http://localhost:3000")
    @GetMapping("/search")
    public ResponseEntity<List<Product>> searchProducts(@RequestParam("q") String keyword) {
        try {
            List<Product> results = repo.findByNameContainingIgnoreCaseOrDetailContainingIgnoreCase(keyword, keyword);
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // GET /api/products/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        try {
            Optional<Product> optionalProduct = repo.findById(id);
            return optionalProduct.map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // GET /api/products
    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        try {
            List<Product> products = repo.findAll();
            return ResponseEntity.ok(products);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /* ---------------------- ADMIN FEATURES ---------------------- */

    // POST /api/products
    @PostMapping
    public ResponseEntity<?> create(@RequestBody Product product) {
        try {
            // Validation basique
            if (product.getName() == null || product.getName().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("{\"message\":\"Le nom du produit est requis\"}");
            }

            if (product.getPrice() < 0) {
                return ResponseEntity.badRequest().body("{\"message\":\"Le prix doit être positif\"}");
            }

            // S'assurer que l'ID n'est pas défini pour une création
            product.setId(null);

            Product savedProduct = repo.save(product);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedProduct);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"message\":\"Erreur lors de la création du produit: " + e.getMessage() + "\"}");
        }
    }

    // PUT /api/products/{id}
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Product product) {
        try {
            // Validation basique
            if (product.getName() == null || product.getName().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("{\"message\":\"Le nom du produit est requis\"}");
            }

            if (product.getPrice() < 0) {
                return ResponseEntity.badRequest().body("{\"message\":\"Le prix doit être positif\"}");
            }

            // Vérifier si le produit existe
            if (!repo.existsById(id)) {
                return ResponseEntity.notFound().build();
            }

            product.setId(id);
            Product updatedProduct = repo.save(product);
            return ResponseEntity.ok(updatedProduct);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"message\":\"Erreur lors de la mise à jour du produit: " + e.getMessage() + "\"}");
        }
    }

    // DELETE /api/products/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try {
            if (repo.existsById(id)) {
                repo.deleteById(id);
                return ResponseEntity.noContent().build();
            }
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"message\":\"Erreur lors de la suppression du produit: " + e.getMessage() + "\"}");
        }
    }
}