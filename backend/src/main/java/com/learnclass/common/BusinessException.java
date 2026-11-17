package com.learnclass.common;

import java.util.Map;

/**
 * Business-rule violation carrying an HTTP status + errorCode (+ optional fieldErrors, Spec §10.2).
 */
public class BusinessException extends RuntimeException {

    private final int status;
    private final String errorCode;
    private final Map<String, String> fieldErrors;

    public BusinessException(int status, String errorCode, String message) {
        this(status, errorCode, message, null);
    }

    public BusinessException(int status, String errorCode, String message, Map<String, String> fieldErrors) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
        this.fieldErrors = fieldErrors;
    }

    public int status() { return status; }
    public String errorCode() { return errorCode; }
    public Map<String, String> fieldErrors() { return fieldErrors; }
}
