package com.example.demo.controller;

import com.example.demo.model.product;
import com.example.demo.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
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
    @GetMapping("/search")
    public ResponseEntity<List<product>> searchProducts(@RequestParam("q") String keyword) {
        List<product> results = repo.findByNameContainingIgnoreCaseOrDetailContainingIgnoreCase(keyword, keyword);
        return ResponseEntity.ok(results);
    }

    // GET /api/products/{id}
    @GetMapping("/{id}")
    public ResponseEntity<product> getProductById(@PathVariable Long id) {
        Optional<product> optionalProduct = repo.findById(id);
        return optionalProduct.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // GET /api/products
    @GetMapping
    public List<product> getAllProducts() {
        return repo.findAll();
    }

    /* ---------------------- ADMIN FEATURES ---------------------- */

    // POST /api/products
    @PostMapping
    public product create(@RequestBody product product) {
        return repo.save(product);
    }

    // PUT /api/products/{id}
    @PutMapping("/{id}")
    public product update(@PathVariable Long id, @RequestBody product product) {
        product.setId(id);
        return repo.save(product);
    }

    // DELETE /api/products/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (repo.existsById(id)) {
            repo.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
