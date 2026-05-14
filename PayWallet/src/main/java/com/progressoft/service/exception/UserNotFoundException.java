package com.progressoft.service.exception;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException() {
        super("User was not found in the database!");
    }
}
