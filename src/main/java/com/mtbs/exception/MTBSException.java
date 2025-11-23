package com.mtbs.exception;

public class MTBSException extends Exception {
    public MTBSException(String message) {
        super(message);
    }

    public MTBSException(String message, Throwable cause) {
        super(message, cause);
    }
}
