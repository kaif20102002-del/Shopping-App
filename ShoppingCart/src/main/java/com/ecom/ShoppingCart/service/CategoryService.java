package com.ecom.ShoppingCart.service;

import com.ecom.ShoppingCart.model.Category;
import com.ecom.ShoppingCart.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.List;

@Service
public class CategoryService {
    @Autowired
    private CategoryRepository categoryRepository;

    public Category saveCategory(Category category){
        return categoryRepository.save(category);
    }
    public Boolean existsCategory(String name){
        return categoryRepository.existsByName(name);
    }

    public List<Category> getAllCategory(){
        return categoryRepository.findAll();
    }
    public Boolean deleteCategory(int id){
        Category category = categoryRepository.findById(id).orElse(null);
        if(!ObjectUtils.isEmpty(category)){
            categoryRepository.delete(category);
            return true;
        }
        return false;

    }
    public Category getCategoryById(int id){
        Category category = categoryRepository.findById(id).orElse(null);
        return category;
    }
    public List<Category> getAllActiveCategory(){
        List<Category> categories = categoryRepository.findByIsActiveTrue();
        return categories;
    }
}
