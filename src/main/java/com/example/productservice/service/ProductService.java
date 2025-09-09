package com.example.productservice.service;

import com.example.productservice.service.dto.ProductDto;
import java.util.List;

public interface ProductService {
    List<ProductDto> findAll();
    ProductDto findById(String id);
    ProductDto create(ProductDto product);
    ProductDto update(String id, ProductDto product);
    void delete(String id);
}
