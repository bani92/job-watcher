package com.financejobwatcher.collector;

public class CollectorException extends RuntimeException {
    public CollectorException(String message, Throwable cause) {
        super(message, cause);
    }

    public CollectorException(String message) {
        super(message);
    }
}

