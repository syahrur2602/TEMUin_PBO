package com.temuin.module.competition.service;

public class LombaException extends RuntimeException {

    public LombaException(String message) {
        super(message);
    }

    public LombaException(String message, Throwable cause) {
        super(message, cause);
    }
}