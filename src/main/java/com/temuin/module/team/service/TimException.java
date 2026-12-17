package com.temuin.module.team.service;

public class TimException extends Exception{
   public TimException(String message) {
        super(message);
    }

    public TimException(String message, Throwable cause) {
        super(message, cause);
    }  
}
