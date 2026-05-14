package com.knowledge.service;

import com.knowledge.model.Category;
import com.knowledge.storage.DataStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class CategoryService {

    @Autowired
    private DataStorage dataStorage;

    public Category createCategory(Category category) {
        category.setId(dataStorage.generateId());
        category.setCreatedAt(LocalDateTime.now());
        category.setUpdatedAt(LocalDateTime.now());
        dataStorage.getCategories().put(category.getId(), category);
        return category;
    }

    public Category updateCategory(String id, Category updated) {
        Category existing = dataStorage.getCategories().get(id);
        if (existing == null) {
            return null;
        }
        existing.setName(updated.getName());
        existing.setDescription(updated.getDescription());
        existing.setVisibleDepartments(updated.getVisibleDepartments());
        existing.setUpdatedAt(LocalDateTime.now());
        return existing;
    }

    public boolean deleteCategory(String id) {
        return dataStorage.getCategories().remove(id) != null;
    }

    public Category getCategory(String id) {
        return dataStorage.getCategories().get(id);
    }

    public List<Category> getAllCategories() {
        return new ArrayList<>(dataStorage.getCategories().values());
    }
}
