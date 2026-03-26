package com.bog.demo.exception;

public class TransactionExpiredException extends RuntimeException {
    public TransactionExpiredException(String message) {
        super(message);
    }
}