package com.markethub.category.service;

import com.markethub.category.dto.CategoryRequest;
import com.markethub.category.dto.CategoryResponse;
import com.markethub.category.entity.Category;
import com.markethub.category.repository.CategoryRepository;
import com.markethub.config.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    @Transactional(readOnly = true)
    public List<CategoryResponse> findAll() {
        return categoryRepository.findAll().stream()
                .map(CategoryResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse findById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
        return CategoryResponse.fromEntity(category);
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        String name = request.getName().trim();
        String slug = buildSlug(request.getSlug(), name);

        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new IllegalStateException("Category already exists: " + name);
        }
        if (categoryRepository.existsBySlugIgnoreCase(slug)) {
            throw new IllegalStateException("Category slug already exists: " + slug);
        }

        Category parent = resolveParent(request.getParentId());
        Category category = Category.builder()
                .name(name)
                .slug(slug)
                .description(request.getDescription())
                .parent(parent)
                .build();

        return CategoryResponse.fromEntity(categoryRepository.save(category));
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));

        String name = request.getName().trim();
        String slug = buildSlug(request.getSlug(), name);

        if (!category.getName().equalsIgnoreCase(name) && categoryRepository.existsByNameIgnoreCase(name)) {
            throw new IllegalStateException("Category already exists: " + name);
        }
        if (!category.getSlug().equalsIgnoreCase(slug) && categoryRepository.existsBySlugIgnoreCase(slug)) {
            throw new IllegalStateException("Category slug already exists: " + slug);
        }

        category.setName(name);
        category.setSlug(slug);
        category.setDescription(request.getDescription());
        category.setParent(resolveParent(request.getParentId()));

        return CategoryResponse.fromEntity(categoryRepository.save(category));
    }

    @Transactional
    public void delete(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
        categoryRepository.delete(category);
    }

    private Category resolveParent(Long parentId) {
        if (parentId == null) {
            return null;
        }
        return categoryRepository.findById(parentId)
                .orElseThrow(() -> new ResourceNotFoundException("Parent category not found with id: " + parentId));
    }

    private String buildSlug(String customSlug, String fallbackName) {
        String source = (customSlug != null && !customSlug.isBlank()) ? customSlug : fallbackName;
        return source.trim().toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
    }
}
