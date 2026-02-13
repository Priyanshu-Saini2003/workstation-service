package com.in2it.cats.workstation.exception;

public class CatsResponseNotFoundException extends CatsCustomException{
    public CatsResponseNotFoundException(Throwable cause, String errorCode, String errorMsg) {
        super(cause, errorCode, errorMsg);
    }
    public CatsResponseNotFoundException(Throwable cause, String errorCode, String errorMsg, Object[] args) {
        super(cause, errorCode, errorMsg, args);
    }
}
