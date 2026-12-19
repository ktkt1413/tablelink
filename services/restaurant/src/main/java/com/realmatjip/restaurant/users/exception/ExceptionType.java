package com.realmatjip.restaurant.users.exception;

import org.springframework.http.HttpStatus;

public interface ExceptionType {

    HttpStatus getStatus();
    String getMessage();
}

