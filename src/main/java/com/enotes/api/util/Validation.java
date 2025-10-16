package com.enotes.api.util;

import com.enotes.api.dto.CategoryDto;
import com.enotes.api.exception.ValidationException;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class Validation {
    public void categoryValidation(CategoryDto categoryDto){

        Map<String,Object> error = new LinkedHashMap<>();

        if(ObjectUtils.isEmpty(categoryDto)){
            throw new IllegalArgumentException("Category object/JSON shouldn't be NULL or Empty.");
        }
        else{
            //validation name field
            if(ObjectUtils.isEmpty(categoryDto.getName())){
                error.put("name","name field is empty");
            }
            else{
                if(categoryDto.getName().length() > 100){
                    error.put("name","name length max 100");
                }
                if(categoryDto.getName().length() < 2){
                    error.put("name", "name length min 2");
                }
            }
            //validation description field
            if(ObjectUtils.isEmpty(categoryDto.getDescription())){
                error.put("description","description field is empty");
            }
            //validation isActive field
            if(ObjectUtils.isEmpty(categoryDto.getIsActive())){
                error.put("isActive","isActive field is empty");
            }
            else{
                if(categoryDto.getIsActive() != Boolean.TRUE.booleanValue() && categoryDto.getIsActive() != Boolean.FALSE.booleanValue()){
                    error.put("isActive","invalid value for isActive");
                }
            }
        }
        if (!error.isEmpty()){
            throw new ValidationException(error);
        }
    }
}
