package com.tablelink.backoffice.onboarding.domain.exception;

public class InvalidApplicationStatusException extends RuntimeException {

    public InvalidApplicationStatusException(String message) {
        super(message);
    }
}