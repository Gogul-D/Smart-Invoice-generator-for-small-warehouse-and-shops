package com.smartinvoice.controller;

import com.smartinvoice.entity.Product;
import com.smartinvoice.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping("/add")
    public Product addProduct(@RequestBody Product product) {
        return productService.addProduct(
                product.getName(),
                product.getPrice(),
                product.getStock()
        );
    }

    @GetMapping("/all")
    public List<Product> getAllProducts() {
        return productService.getAllProducts();
    }

    @PutMapping("/update/{id}")
    public Product updateProduct(
            @PathVariable Long id,
            @RequestBody Product product
    ) {
        return productService.updateProduct(
                id,
                product.getPrice(),
                product.getStock()
        );
    }

    @DeleteMapping("/delete/{id}")
    public String deleteProduct(@PathVariable Long id) {
        return productService.deleteProduct(id);
    }

    // >>>>>>>>>>>>>>>>>>>>>>>>>>>>>>
    // NEW ENDPOINT - PRODUCT COUNT
    // >>>>>>>>>>>>>>>>>>>>>>>>>>>>>>
    @GetMapping("/count")
    public long countProducts() {
        return productService.countProducts();
    }
}
