package com.smartinvoice.service;

import com.smartinvoice.entity.Product;
import com.smartinvoice.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public Product addProduct(String name, Double price, Integer stock) {
        Product p = Product.builder()
                .name(name)
                .price(price)
                .stock(stock)
                .createdAt(LocalDateTime.now())
                .build();
        return productRepository.save(p);
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product updateProduct(Long id, Double price, Integer stock) {
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found!"));

        p.setPrice(price);
        p.setStock(stock);

        return productRepository.save(p);
    }

    public String deleteProduct(Long id) {
        productRepository.deleteById(id);
        return "Product deleted!";
    }

    // --------------------------
    // PRODUCT COUNT (NEW)
    // --------------------------
    public long countProducts() {
        return productRepository.count();
    }
}
