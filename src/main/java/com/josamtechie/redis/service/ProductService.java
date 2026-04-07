package com.josamtechie.redis.service;

import com.josamtechie.redis.entity.Product;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService
{
    public static final String HASH_KEY = "Product";
    private final RedisTemplate<String, Object> template;

    // ── CREATE ───────────────────────────────────────────────────────────────
    public Product createProduct(Product product)
    {
        log.info("DB WRITE → save()");
        template.opsForHash().put(HASH_KEY, product.getId(), product);
        return product;
    }

    // ── READ (all) ────────────────────────────────────────────────────────────
    public List<Object> findAll()
    {
        log.info("DB HIT → findAll()");
        return template.opsForHash().values(HASH_KEY);
    }

    // ── READ (by id) ──────────────────────────────────────────────────────────
    //@Cacheable(key = "#id", value = HASH_KEY, unless = "result.price > 1000") // Condition based caching
    @Cacheable(key = "#id", value = HASH_KEY)
    public Product findProductById(String id)
    {
        log.info("CACHE MISS → DB HIT → findProductById({})", id);
        return Optional.ofNullable((Product) template.opsForHash().get(HASH_KEY, id))
                .orElseThrow(() -> new NoSuchElementException("Product not found: " + id));
    }

    // ── READ (by name) ────────────────────────────────────────────────────────
    public List<Product> findByName(String name)
    {
        log.info("DB HIT → findByName({})", name);
        return template.opsForHash().values(HASH_KEY)
                .stream()
                .map(obj -> (Product) obj)
                .filter(product -> product.getName().equalsIgnoreCase(name))
                .toList();
    }

    // ── UPDATE ────────────────────────────────────────────────────────────────
    @CachePut(key = "#id", value = HASH_KEY)
    public Product updateProductById(String id, Product product)
    {
        log.info("DB WRITE → updateProductById({})", id);
        Product existingProduct = Optional.ofNullable((Product) template.opsForHash().get(HASH_KEY, id))
                .orElseThrow(() -> new NoSuchElementException("Product not found: " + id));
        existingProduct.setName(product.getName());
        existingProduct.setQuantity(product.getQuantity());
        existingProduct.setPrice(product.getPrice());
        template.opsForHash().put(HASH_KEY, id, existingProduct);
        return existingProduct;

    }

    // ── DELETE ────────────────────────────────────────────────────────────────
    @CacheEvict(key = "#id", value = HASH_KEY)
    public void deleteProduct(String id)
    {
        log.info("DB DELETE + CACHE EVICT → deleteProduct({})", id);
        findProductById(id);
        template.opsForHash().delete(HASH_KEY, id);
    }
}
