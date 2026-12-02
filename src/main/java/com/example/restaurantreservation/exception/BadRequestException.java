package com.example.restaurantreservation.exception;

public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) { super(message); }
}
