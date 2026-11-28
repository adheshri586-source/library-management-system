package com.library.service;

import com.library.dto.BookDtos.CategoryDto;
import com.library.dto.BookDtos.CategoryRequest;
import com.library.entity.Category;
import com.library.exception.BusinessRuleException;
import com.library.exception.ResourceNotFoundException;
import com.library.repository.CategoryRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<CategoryDto> listAll() {
        return categoryRepository.findAll(Sort.by("name").ascending()).stream()
                .map(c -> new CategoryDto(c.getId(), c.getName(), c.getDescription()))
                .toList();
    }

    @Transactional
    public CategoryDto create(CategoryRequest request) {
        if (categoryRepository.existsByNameIgnoreCase(request.name().trim())) {
            throw new BusinessRuleException("Category already exists: " + request.name());
        }
        Category c = new Category();
        c.setName(request.name().trim());
        c.setDescription(request.description());
        Category saved = categoryRepository.save(c);
        return new CategoryDto(saved.getId(), saved.getName(), saved.getDescription());
    }

    @Transactional
    public CategoryDto update(Long id, CategoryRequest request) {
        Category c = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + id));
        c.setName(request.name().trim());
        c.setDescription(request.description());
        Category saved = categoryRepository.save(c);
        return new CategoryDto(saved.getId(), saved.getName(), saved.getDescription());
    }

    @Transactional
    public void delete(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new ResourceNotFoundException("Category not found: " + id);
        }
        categoryRepository.deleteById(id);
    }
}
