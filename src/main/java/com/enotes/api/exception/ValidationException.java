package com.enotes.api.exception;

import java.util.LinkedHashMap;
import java.util.Map;

public class ValidationException extends RuntimeException{
    private Map<String,Object> error = new LinkedHashMap<>();

    public ValidationException(Map<String, Object> error) {
        super("Validation Failed");
        this.error = error;
    }

    public Map<String, Object> getErrors(){
        return error;
    }
}
