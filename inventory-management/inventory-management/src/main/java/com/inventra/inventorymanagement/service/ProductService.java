package com.inventra.inventorymanagement.service;

import com.inventra.inventorymanagement.model.Product;
import com.inventra.inventorymanagement.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> getAllProduct() {
        return productRepository.findAll();
    }

    public Product addProduct(Product equipment) {
        return productRepository.save(equipment);
    }

    public Product updateProduct(Long id, Product updatedEquipment) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        product.setName(updatedEquipment.getName());
        product.setCategory(updatedEquipment.getCategory());
        product.setQuantity(updatedEquipment.getQuantity());
        product.setPrice(updatedEquipment.getPrice());
        return productRepository.save(product);
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }
}

