package com.jobintel.fetcher.exception;

public class SourceNotFoundException extends RuntimeException{
    public SourceNotFoundException(String name) {
        super("Unknown job source: " + name);
    }
}
