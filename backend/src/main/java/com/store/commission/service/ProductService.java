package com.store.commission.service;

import com.store.commission.model.Product;
import com.store.commission.repository.InMemoryRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class ProductService {
    
    private final InMemoryRepository repository;
    
    public ProductService(InMemoryRepository repository) {
        this.repository = repository;
    }
    
    public Product createProduct(Product product) {
        product.setStatus("ACTIVE");
        return repository.saveProduct(product);
    }
    
    public Product updateProduct(Product product) {
        return repository.saveProduct(product);
    }
    
    public Optional<Product> getProductById(Long id) {
        return repository.findProductById(id);
    }
    
    public List<Product> getAllProducts() {
        return repository.findAllProducts();
    }
    
    public void deleteProduct(Long id) {
        repository.deleteProduct(id);
    }
    
    public Product setCommissionRate(Long productId, BigDecimal commissionRate) {
        Optional<Product> optProduct = repository.findProductById(productId);
        if (optProduct.isPresent()) {
            Product product = optProduct.get();
            product.setCommissionRate(commissionRate);
            return repository.saveProduct(product);
        }
        return null;
    }
}
