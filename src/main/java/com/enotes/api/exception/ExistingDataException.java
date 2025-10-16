package com.enotes.api.exception;

public class ExistingDataException extends RuntimeException{
    public ExistingDataException(String message) {
        super(message);
    }
}
