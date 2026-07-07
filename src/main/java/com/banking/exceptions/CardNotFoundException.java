package com.banking.exceptions;

public class CardNotFoundException extends BusinessException {
    public CardNotFoundException(String message) {
        super(404, message);
    }
}
