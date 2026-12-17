package com.gairola.authratelimiter.dto;


public class LoginRateStatus {

    private final boolean blocked;
    private final int retryAfter;

    public LoginRateStatus(boolean blocked, int retryAfter) {
        this.blocked = blocked;
        this.retryAfter = retryAfter;
    }

    public boolean isBlocked() {
        return blocked;
    }

    public int getRetryAfter() {
        return retryAfter;
    }
}