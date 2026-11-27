package com.jsp.ecom_app.repository;

import com.jsp.ecom_app.entity.Product;
import com.jsp.ecom_app.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByNameContainingIgnoreCase(String name);

    List<Product> findByCategory(Category category);
}
