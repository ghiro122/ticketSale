package com.demo.ticketSale.exception;

public class LockExpiredException extends RuntimeException {
    public LockExpiredException(String message) {
        super(message);
    }
}
