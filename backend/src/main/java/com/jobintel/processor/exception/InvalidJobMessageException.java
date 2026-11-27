package com.jobintel.processor.exception;

public class InvalidJobMessageException extends RuntimeException {

    public InvalidJobMessageException(String message) {
        super(message);
    }

    public InvalidJobMessageException(String message, Throwable cause) {
        super(message, cause);
    }

}
