package com.jsp.ecom_app.service;

import com.jsp.ecom_app.entity.Category;
import com.jsp.ecom_app.entity.Product;
import com.jsp.ecom_app.exception.BusinessRuleViolationException;
import com.jsp.ecom_app.exception.ResourceNotFoundException;
import com.jsp.ecom_app.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Transactional
@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Product addProduct(Product product) {
        validateProduct(product);
        return productRepository.save(product);
    }


    public List<Product> findByName(String name) {
        if (name == null || name.isBlank()) {
            throw new BusinessRuleViolationException("Product name must not be blank");
        }
        return productRepository.findByNameContainingIgnoreCase(name.trim());
    }


    public Product findById(Long id) {
        return getProduct(id);
    }


    public List<Product> findByCategory(Category category) {
        if (category == null) {
            throw new BusinessRuleViolationException("Product category is required");
        }
        return productRepository.findByCategory(category);
    }


    public List<Product> findAll() {
        return productRepository.findAll();
    }

    public Product updatePrice(Long id, Double price) {
        if (price == null || price <= 0) {
            throw new BusinessRuleViolationException("Price must be greater than zero");
        }
        Product product = getProduct(id);
        product.setPrice(price);
        return productRepository.save(product);
    }

    public Product increaseStock(Long id) {
        Product product = getProduct(id);
        if (product.getQuantity() == Integer.MAX_VALUE) {
            throw new BusinessRuleViolationException("Stock quantity exceeds the maximum supported value");
        }
        product.setQuantity(product.getQuantity() + 1);
        return productRepository.save(product);
    }

    public Product decreaseStock(Long id) {
        Product product = getProduct(id);
        if (product.getQuantity() <= 1) {
            throw new BusinessRuleViolationException("Product stock must remain greater than zero");
        }
        product.setQuantity(product.getQuantity() - 1);
        return productRepository.save(product);
    }

    public void deleteProduct(Long id) {
        productRepository.delete(getProduct(id));
    }

    private Product getProduct(Long id) {
        if (id == null || id <= 0) {
            throw new BusinessRuleViolationException("Product id must be greater than zero");
        }
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product"+ id));
    }

    private void validateProduct(Product product) {
        if (product == null) {
            throw new BusinessRuleViolationException("Product request body is required");
        }
        if (product.getId() != null) {
            throw new BusinessRuleViolationException("Product id must not be provided when adding a product");
        }
        if (product.getName() == null || product.getName().isBlank()) {
            throw new BusinessRuleViolationException("Product name must not be blank");
        }
        if (product.getPrice() == null || product.getPrice() <= 0) {
            throw new BusinessRuleViolationException("Price must be greater than zero");
        }
        if (product.getQuantity() == null || product.getQuantity() <= 0) {
            throw new BusinessRuleViolationException("Product stock must be greater than zero");
        }
        if (product.getCategory() == null) {
            throw new BusinessRuleViolationException("Product category is required");
        }
    }
}
