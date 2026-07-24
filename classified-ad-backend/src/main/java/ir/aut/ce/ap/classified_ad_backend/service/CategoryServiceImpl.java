package ir.aut.ce.ap.classified_ad_backend.service;

import ir.aut.ce.ap.classified_ad_backend.dto.request.CategoryRequest;
import ir.aut.ce.ap.classified_ad_backend.dto.response.CategoryResponse;
import ir.aut.ce.ap.classified_ad_backend.entity.CategoryEntity;
import ir.aut.ce.ap.classified_ad_backend.exception.DuplicateException;
import ir.aut.ce.ap.classified_ad_backend.exception.ValidationException;
import ir.aut.ce.ap.classified_ad_backend.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryServiceImpl(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {
        if (categoryRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DuplicateException("Category with name '" + request.getName() + "' already exists");
        }

        CategoryEntity category = new CategoryEntity();
        category.setName(request.getName());
        category.setDescription(request.getDescription());

        if (request.getParentCategoryId() != null) {
            CategoryEntity parent = categoryRepository.findById(request.getParentCategoryId())
                    .orElseThrow(() -> new ValidationException("Parent category not found with id: " + request.getParentCategoryId()));
            category.setParentCategory(parent);
        }

        CategoryEntity saved = categoryRepository.save(category);
        return new CategoryResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getSubcategories(Long parentId) {
        // فرض: در CategoryRepository متدی به نام findByParentCategoryId وجود دارد
        return categoryRepository.findByParentCategoryId(parentId).stream()
                .map(CategoryResponse::new)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Long id) {
        CategoryEntity category = categoryRepository.findById(id)
                .orElseThrow(() -> new ValidationException("Category not found with id: " + id));
        return new CategoryResponse(category);
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryByName(String name) {
        CategoryEntity category = categoryRepository.findByNameIgnoreCase(name)
                .orElseThrow(() -> new ValidationException("Category not found with name: " + name));
        return new CategoryResponse(category);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(CategoryResponse::new)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public CategoryResponse updateCategory(Long id, CategoryRequest request) {
        CategoryEntity category = categoryRepository.findById(id)
                .orElseThrow(() -> new ValidationException("Category not found with id: " + id));

        if (!category.getName().equalsIgnoreCase(request.getName())
                && categoryRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DuplicateException("Category with name '" + request.getName() + "' already exists");
        }

        category.setName(request.getName());
        category.setDescription(request.getDescription());

        if (request.getParentCategoryId() != null) {
            if (request.getParentCategoryId().equals(id)) {
                throw new ValidationException("A category cannot be its own parent");
            }
            CategoryEntity parent = categoryRepository.findById(request.getParentCategoryId())
                    .orElseThrow(() -> new ValidationException("Parent category not found with id: " + request.getParentCategoryId()));
            category.setParentCategory(parent);
        } else {
            category.setParentCategory(null);
        }

        CategoryEntity updated = categoryRepository.save(category);
        return new CategoryResponse(updated);
    }

    @Override
    @Transactional
    public void deleteCategory(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new ValidationException("Category not found with id: " + id);
        }
        categoryRepository.deleteById(id);
    }
}