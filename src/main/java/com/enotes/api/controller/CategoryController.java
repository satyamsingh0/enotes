package com.enotes.api.controller;

import com.enotes.api.dto.CategoryDto;
import com.enotes.api.dto.CategoryResponse;
import com.enotes.api.util.CommonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;
import com.enotes.api.service.CategoryService;

import java.util.List;
@Slf4j
@RestController
@RequestMapping("/api/v1/category")
public class CategoryController {
    @Autowired
    private CategoryService categoryService;

    @PostMapping("/save-category")
    public ResponseEntity<?> saveCategory(@RequestBody CategoryDto categoryDto){
        Boolean saveCategory = categoryService.saveCategory(categoryDto);
        if(saveCategory){
            return CommonUtil.createBuildResponseMessage("Saved Successfully",HttpStatus.CREATED);
//            return new ResponseEntity<>("Successfully saved",HttpStatus.CREATED);
        }
        else{
            return CommonUtil.createErrorResponseMessage("Error",HttpStatus.INTERNAL_SERVER_ERROR);
//            return new ResponseEntity<>("Error",HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/")
    public ResponseEntity<?> getAllCategory(){
        List<CategoryDto> categories = categoryService.getAllCategory();
        if(CollectionUtils.isEmpty(categories)){
            return ResponseEntity.noContent().build();
        }
        else{
            return CommonUtil.createBuildResponse(categories,HttpStatus.OK);
//            return new ResponseEntity<>(categories, HttpStatus.OK);
        }
    }
    @GetMapping("/active")
    public ResponseEntity<?> getActiveCategory(){
        List<CategoryResponse> categories = categoryService.getActiveCategory();
        if(CollectionUtils.isEmpty(categories)){
            return ResponseEntity.noContent().build();
        }
        else{
            return CommonUtil.createBuildResponse(categories,HttpStatus.OK);
//            return new ResponseEntity<>(categories, HttpStatus.OK);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getCategoryById(@PathVariable Integer id) throws Exception {

        CategoryDto categoryDto = categoryService.getCategoryById(id);
        if(ObjectUtils.isEmpty(categoryDto)){
            return CommonUtil.createBuildResponseMessage("Internal Server Error",HttpStatus.NOT_FOUND);
//            return new ResponseEntity<>("Internal Server Error",HttpStatus.NOT_FOUND);
        }
        return CommonUtil.createBuildResponse(categoryDto,HttpStatus.OK);
//        return new ResponseEntity<>(categoryDto,HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCategoryById(@PathVariable Integer id){
        Boolean deleted = categoryService.deleteCategory(id);
        if(deleted){
            return CommonUtil.createBuildResponseMessage("Category with ID-" + id + " deleted successfully.",HttpStatus.OK);
//            return new ResponseEntity<>("Category with ID-" + id + " deleted successfully.",HttpStatus.OK);
        }
        return CommonUtil.createErrorResponseMessage("Error",HttpStatus.INTERNAL_SERVER_ERROR);
//        return new ResponseEntity<>("Error",HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
