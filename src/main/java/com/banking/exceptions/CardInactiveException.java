package com.banking.exceptions;

public class CardInactiveException extends BusinessException {
    public CardInactiveException(String message) {
        super(422, message);
    }
}
