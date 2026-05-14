package com.progressoft.service.exception;

public class SelfTransferException extends RuntimeException {
    public SelfTransferException() {
        super("Invalid not allowed to transfer money to same account!");
    }
}
