package com.banking.exceptions;

public class InvalidCategoryException extends BusinessException {
    public InvalidCategoryException(String message) {
        super(422, message);
    }
}
