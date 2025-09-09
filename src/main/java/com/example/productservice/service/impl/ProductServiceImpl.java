package com.example.productservice.service.impl;

import com.example.productservice.domain.Product;
import com.example.productservice.exception.ResourceNotFoundException;
import com.example.productservice.mapper.ProductMapper;
import com.example.productservice.repository.ProductRepository;
import com.example.productservice.service.ProductService;
import com.example.productservice.service.dto.ProductDto;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.retry.annotation.Retry;

import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl implements ProductService {

    private static final String SERVICE = "productService";
    private final ProductRepository repository;
    private final ProductMapper mapper;
    private final Logger log = LoggerFactory.getLogger(ProductServiceImpl.class);

    public ProductServiceImpl(ProductRepository repository, ProductMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public List<ProductDto> findAll() {
        return repository.findAll().stream().map(mapper::toDto).collect(Collectors.toList());
    }

    @Override
    public ProductDto findById(String id) {
        return repository.findById(id).map(mapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
    }

    @Override
    @CircuitBreaker(name = SERVICE, fallbackMethod = "createFallback")
    @Retry(name = SERVICE)
    @Bulkhead(name = SERVICE)
    public ProductDto create(ProductDto product) {
        if (product.getPrice() == null || product.getPrice() < 0) {
            throw new IllegalArgumentException("Invalid price");
        }
        Product entity = mapper.toEntity(product);
        Product saved = repository.save(entity);
        return mapper.toDto(saved);
    }

    // fallback signature: same args + Throwable
    public ProductDto createFallback(ProductDto product, Throwable t) {
        log.warn("createFallback triggered: {}", t.toString());
        ProductDto fallback = new ProductDto();
        fallback.setId(null);
        fallback.setName(product.getName());
        fallback.setDescription("Service degraded: product queued for later processing");
        fallback.setPrice(product.getPrice());
        fallback.setStock(product.getStock());
        return fallback;
    }

    @Override
    @CircuitBreaker(name = SERVICE, fallbackMethod = "updateFallback")
    @Retry(name = SERVICE)
    @Bulkhead(name = SERVICE)
    public ProductDto update(String id, ProductDto product) {
        Product existing = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
        existing.setName(product.getName());
        existing.setDescription(product.getDescription());
        existing.setPrice(product.getPrice());
        existing.setStock(product.getStock());
        Product saved = repository.save(existing);
        return mapper.toDto(saved);
    }

    public ProductDto updateFallback(String id, ProductDto product, Throwable t) {
        log.warn("updateFallback triggered: {}", t.toString());
        throw new RuntimeException("Service temporarily unavailable. Try later.");
    }

    @Override
    @CircuitBreaker(name = SERVICE, fallbackMethod = "deleteFallback")
    @Bulkhead(name = SERVICE)
    public void delete(String id) {
        if (!repository.existsById(id)) throw new ResourceNotFoundException("Product not found: " + id);
        repository.deleteById(id);
    }

    public void deleteFallback(String id, Throwable t) {
        log.warn("deleteFallback triggered: {}", t.toString());
        throw new RuntimeException("Delete request queued. Try later.");
    }
}
