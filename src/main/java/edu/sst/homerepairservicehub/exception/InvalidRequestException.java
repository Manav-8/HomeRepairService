package edu.sst.homerepairservicehub.exception;

import java.util.Map;

public class InvalidRequestException extends RuntimeException {
    private final Map<String, String> errors;

    public InvalidRequestException(String message) {
        super(message);
        this.errors = Map.of();
    }

    public InvalidRequestException(String field, String message) {
        super(message);
        this.errors = Map.of(field, message);
    }

    public Map<String, String> getErrors() { return errors; }
}
