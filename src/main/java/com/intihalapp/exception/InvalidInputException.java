package com.intihalapp.exception;

import org.springframework.http.HttpStatus;

public class InvalidInputException extends BusinessException {
    public InvalidInputException(String message) {
        super(message, "INVALID_INPUT", HttpStatus.BAD_REQUEST);
    }
}
