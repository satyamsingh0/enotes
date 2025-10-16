package com.enotes.api.service;

import com.enotes.api.dto.CategoryDto;
import com.enotes.api.dto.CategoryResponse;
import com.enotes.api.entity.Category;
import com.enotes.api.exception.ResourceNotFoundException;

import java.util.List;

public interface CategoryService {
    public Boolean saveCategory(CategoryDto categoryDto);
    public List<CategoryDto> getAllCategory();

    List<CategoryResponse> getActiveCategory();
    public CategoryDto getCategoryById(Integer id) throws ResourceNotFoundException;

    Boolean deleteCategory(Integer id);
}
