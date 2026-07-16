package com.example.petshopservice.controller;

import com.example.petshopservice.dto.MapperUtil;
import com.example.petshopservice.dto.ProductDTO;
import com.example.petshopservice.model.Product;
import com.example.petshopservice.repository.ProductRepository;
import com.example.petshopservice.service.AuthServiceClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductRepository productRepository;
    private final AuthServiceClient authServiceClient;

    public ProductController(ProductRepository productRepository,
                             AuthServiceClient authServiceClient) {
        this.productRepository = productRepository;
        this.authServiceClient = authServiceClient;
    }

    @GetMapping
    public List<ProductDTO> getAll() {
        return productRepository.findAll()
                .stream()
                .map(MapperUtil::toProductDTO)
                .collect(Collectors.toList());
    }

    @PostMapping
    public ResponseEntity<?> create(
            @RequestHeader(value = "X-Session-Id", required = false) String sessionId,
            @RequestBody ProductDTO productDTO) {
        if (sessionId == null || !authServiceClient.isAuthenticated(sessionId)) {
            return ResponseEntity.status(401).body(Map.of("error", "Non autenticato"));
        }
        if (!"ROLE_OWNER".equals(authServiceClient.getRole(sessionId))) {
            return ResponseEntity.status(403).body(Map.of("error", "Accesso negato: solo OWNER può aggiungere prodotti"));
        }
        Product saved = productRepository.save(MapperUtil.toProduct(productDTO));
        return ResponseEntity.ok(MapperUtil.toProductDTO(saved));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @RequestHeader(value = "X-Session-Id", required = false) String sessionId,
            @PathVariable Integer id) {
        if (sessionId == null || !authServiceClient.isAuthenticated(sessionId)) {
            return ResponseEntity.status(401).body(Map.of("error", "Non autenticato"));
        }
        if (!"ROLE_OWNER".equals(authServiceClient.getRole(sessionId))) {
            return ResponseEntity.status(403).body(Map.of("error", "Accesso negato: solo OWNER può eliminare prodotti"));
        }
        productRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Prodotto eliminato"));
    }
}