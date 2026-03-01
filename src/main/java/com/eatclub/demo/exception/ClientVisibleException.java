package com.eatclub.demo.exception;

public class ClientVisibleException extends RuntimeException {

    public ClientVisibleException(String message) {
        super(message);
    }

    public ClientVisibleException(String message, Throwable cause) {
        super(message, cause);
    }
}
