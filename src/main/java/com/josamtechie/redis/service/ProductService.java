package com.josamtechie.redis.service;

import com.josamtechie.redis.entity.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductService
{
    public static final String HASH_KEY = "Product";
    private final RedisTemplate<String, Object> template;

    // ── CREATE ───────────────────────────────────────────────────────────────
    public Product createProduct(Product product)
    {
        template.opsForHash().put(HASH_KEY, product.getId(), product);
        return product;
    }

    // ── READ (all) ────────────────────────────────────────────────────────────
    public List<Object> findAll()
    {
        return template.opsForHash().values(HASH_KEY);
    }

    // ── READ (by id) ──────────────────────────────────────────────────────────
    public Product findProductById(String id)
    {
        System.out.println("called findProductById() from DB");
        return Optional.ofNullable((Product) template.opsForHash().get(HASH_KEY, id))
                .orElseThrow(() -> new NoSuchElementException("Product not found: " + id));
    }

    // ── READ (by name) ────────────────────────────────────────────────────────
    public List<Product> findByName(String name)
    {
        return template.opsForHash().values(HASH_KEY)
                .stream()
                .map(obj -> (Product) obj)
                .filter(product -> product.getName().equalsIgnoreCase(name))
                .toList();
    }

    // ── UPDATE ────────────────────────────────────────────────────────────────
    public Product updateProductById(String id, Product product)
    {
        Product existingProduct = Optional.ofNullable((Product) template.opsForHash().get(HASH_KEY, id))
                .orElseThrow(() -> new NoSuchElementException("Product not found: " + id));
        existingProduct.setName(product.getName());
        existingProduct.setQuantity(product.getQuantity());
        existingProduct.setPrice(product.getPrice());
        template.opsForHash().put(HASH_KEY, id, existingProduct);
        return existingProduct;

    }

    public String deleteProduct(String id)
    {
        // Guard: throw if not found before deleting
        findProductById(id);
        template.opsForHash().delete(HASH_KEY, id);
        return "product removed !!";
    }
}
