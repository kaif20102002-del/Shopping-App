package com.ecom.ShoppingCart.repository;

import com.ecom.ShoppingCart.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product,Integer> {
    List<Product> findByIsActiveTrue();

    List<Product> findByCategory(String category);
}
