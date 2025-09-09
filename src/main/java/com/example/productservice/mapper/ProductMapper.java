package com.example.productservice.mapper;

import com.example.productservice.domain.Product;
import com.example.productservice.service.dto.ProductDto;
import org.springframework.stereotype.Component;
import java.util.Objects;

@Component
public class ProductMapper {
    public ProductDto toDto(Product p) {
        if (p == null) return null;
        ProductDto d = new ProductDto();
        d.setId(p.getId());
        d.setName(p.getName());
        d.setDescription(p.getDescription());
        d.setPrice(p.getPrice());
        d.setStock(p.getStock());
        return d;
    }

    public Product toEntity(ProductDto d) {
        if (d == null) return null;
        return new Product(d.getId(), d.getName(), d.getDescription(), d.getPrice(), d.getStock());
    }
}
