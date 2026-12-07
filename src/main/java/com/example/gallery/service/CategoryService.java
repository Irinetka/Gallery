package com.example.gallery.service;

import com.example.gallery.exception.DuplicateEntityException;
import com.example.gallery.exception.EntityNotFoundException;
import com.example.gallery.exception.ValidationException;
import com.example.gallery.models.Category;
import com.example.gallery.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private static final Logger log = LoggerFactory.getLogger(CategoryService.class);

    private final CategoryRepository categoryRepository;

    @Transactional
    public Category createCategory(Category category) {
        log.info("Creating category: {}", category != null ? category.getName() : null);
        validateCategory(category);
        if (categoryRepository.findById(category.getId()).isPresent()) {
            log.warn("Duplicate category id: {}", category.getId());
            throw new DuplicateEntityException("Category with id " + category.getId() + " already exists",
                    "Use another ID or update the existing category");
        }
        Category saved = categoryRepository.save(category);
        log.info("Category created successfully with id: {}", saved.getId());
        return saved;
    }

    public Optional<Category> getCategory(Long id) {
        log.debug("Getting category by id: {}", id);
        validateId(id);
        return categoryRepository.findById(id);
    }

    public List<Category> showCategories() {
        log.debug("Loading all categories");
        return categoryRepository.findAll();
    }

    @Transactional
    public Category updateCategory(Long id, Category category) {
        log.info("Updating category with id: {}", id);
        validateId(id);
        Category existing = categoryRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Category not found for update, id: {}", id);
                    return new EntityNotFoundException("Category not found",
                            "Check the category ID or create it first");
                });
        if (category.getName() != null) existing.setName(category.getName());
        Category saved = categoryRepository.save(existing);
        log.info("Category updated successfully, id: {}", id);
        return saved;
    }

    @Transactional
    public void deleteCategory(Long id) {
        log.info("Deleting category with id: {}", id);
        validateId(id);
        if (categoryRepository.findById(id).isEmpty()) {
            log.error("Category not found for deletion, id: {}", id);
            throw new EntityNotFoundException("Category not found",
                    "Nothing to delete: category with ID " + id + " does not exist");
        }
        categoryRepository.deleteById(id);
        log.info("Category deleted successfully, id: {}", id);
    }

    private void validateCategory(Category category) {
        if (category == null) {
            log.warn("Validation failed: category is null");
            throw new ValidationException("Category cannot be null",
                    "Provide a category object with id and name");
        }
        validateId(category.getId());
        if (category.getName() == null || category.getName().isBlank()) {
            log.warn("Validation failed: empty category name");
            throw new ValidationException("Category name cannot be empty",
                    "Fill the 'name' field (non-blank string)");
        }
    }

    private void validateId(Long id) {
        if (id == null || id <= 0) {
            log.warn("Validation failed: invalid id: {}", id);
            throw new ValidationException("Id must be positive",
                    "ID must be a positive number");
        }
    }
}