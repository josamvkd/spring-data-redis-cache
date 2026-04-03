package com.josamtechie.redis.controller;

import com.josamtechie.redis.entity.Product;
import com.josamtechie.redis.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/app/v1/products")
@RequiredArgsConstructor
public class ProductController
{
    private final ProductService service;

    // POST /api/v1/products/save
    @PostMapping("/save")
    public ResponseEntity<Product> addProduct(@RequestBody Product product)
    {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createProduct(product));
    }

    // GET /api/v1/products/all
    @GetMapping("/all")
    public ResponseEntity<List<Object>> getProducts()
    {
        return ResponseEntity.ok(service.findAll());
    }

    // GET /api/v1/products/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable String id)
    {
        return ResponseEntity.ok(service.findProductById(id));
    }
    // GET /api/v1/products/name/{name}
    @GetMapping("/name/{name}")
    public ResponseEntity<List<Product>> getProductsByName(@PathVariable String name)
    {
        return ResponseEntity.ok(service.findByName(name));
    }

    // PUT /api/v1/products/update/{id}
    @PutMapping("/update/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable String id, @RequestBody Product product)
    {
        return ResponseEntity.ok(service.updateProductById(id, product));
    }

    // DELETE /api/v1/products/delete/{id}
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteProductById(@PathVariable String id)
    {
        service.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
}
