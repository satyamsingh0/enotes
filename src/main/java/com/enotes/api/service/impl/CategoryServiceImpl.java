package com.enotes.api.service.impl;

import com.enotes.api.dto.CategoryDto;
import com.enotes.api.dto.CategoryResponse;
import com.enotes.api.entity.Category;
import com.enotes.api.exception.ExistingDataException;
import com.enotes.api.exception.ResourceNotFoundException;
import com.enotes.api.util.Validation;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import com.enotes.api.repository.CategoryRepository;
import com.enotes.api.service.CategoryService;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class CategoryServiceImpl implements CategoryService {
    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private ModelMapper mapper;
    @Autowired
    private Validation validation;
    @Override
    public Boolean saveCategory(CategoryDto categoryDto) {
        //Validation check
        validation.categoryValidation(categoryDto);

        //Validation to check if ti already exists
        Boolean exist = categoryRepository.existsByName(categoryDto.getName().trim());
        if(exist){
            throw new ExistingDataException("Category already exists");
        }

        Category category = mapper.map(categoryDto,Category.class);
        if(ObjectUtils.isEmpty(category.getId())){
            category.setIsDeleted(false);
//            category.setCreatedBy(1);
            category.setCreatedOn(new Date());
        }
        else{
            updateCategory(category);
        }
        Category saveCategory = categoryRepository.save(category);
        if(ObjectUtils.isEmpty(saveCategory)){
            return false;
        }
        return true;
    }

    private void updateCategory(Category category) {
        Optional<Category> findById = categoryRepository.findById(category.getId());
        if(findById.isPresent()){
            Category updateCategory = findById.get();
            category.setCreatedBy(updateCategory.getCreatedBy());
            category.setCreatedOn(updateCategory.getCreatedOn());
            category.setIsDeleted(updateCategory.getIsDeleted());

//            category.setUpdatedBy(1);
//            category.setUpdatedOn(new Date());
        }
    }

    @Override
    public List<CategoryDto> getAllCategory() {
        List<Category> categories = categoryRepository.findByIsDeletedFalse();
        List<CategoryDto> categoryDtoList = categories.stream().map(category -> mapper.map(category,CategoryDto.class)).toList();
        return categoryDtoList;
    }

    @Override
    public List<CategoryResponse> getActiveCategory() {
        List<Category> categories = categoryRepository.findByIsActiveTrueAndIsDeletedFalse();
        List<CategoryResponse> categoryResponseList = categories.stream().map(category -> mapper.map(category, CategoryResponse.class)).toList();
        return categoryResponseList;
    }

    @Override
    public CategoryDto getCategoryById(Integer id) throws ResourceNotFoundException {
        Category category = categoryRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(()-> new ResourceNotFoundException("Category with ID: " + id +" not found"));
        if(!ObjectUtils.isEmpty(category)){
            CategoryDto categoryDto = mapper.map(category,CategoryDto.class);
            return categoryDto;
        }
        return null;
    }

    @Override
    public Boolean deleteCategory(Integer id) {
        Optional<Category> findByCategory = categoryRepository.findById(id);
        if(findByCategory.isPresent()){
            Category category = findByCategory.get();
            category.setIsDeleted(true);
            categoryRepository.save(category);
            return true;
        }
//        categoryRepository.deleteById(id);
        return false;
    }
}
