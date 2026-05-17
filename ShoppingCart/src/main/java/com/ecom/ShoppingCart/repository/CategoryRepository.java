package com.ecom.ShoppingCart.repository;

import com.ecom.ShoppingCart.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoryRepository extends JpaRepository<Category,Integer> {
    boolean existsByName(String name);
    public List<Category> findByIsActiveTrue();
}
