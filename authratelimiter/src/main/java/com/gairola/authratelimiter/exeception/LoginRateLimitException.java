package com.gairola.authratelimiter.exeception;

public class LoginRateLimitException extends RuntimeException {

    private final int retryAfter;

    public LoginRateLimitException(int retryAfter) {
        super("Too many failed login attempts. Please try again later.");
        this.retryAfter = retryAfter;
    }

    public int getRetryAfter() {
        return retryAfter;
    }
}