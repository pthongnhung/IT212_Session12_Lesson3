package com.example.ss12_ss03.exception;

import lombok.Getter;

@Getter
public class EkycException extends RuntimeException {
    private final String errorCode;

    public EkycException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
}
