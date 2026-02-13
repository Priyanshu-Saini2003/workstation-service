package com.in2it.cats.workstation.model;

public class CustomErrorResponseDTO {

    private final String errorCode;
    private final String errorMsg;
    private final String errorDescription;

    public CustomErrorResponseDTO(String errorCode, String errorMsg, String errorDescription) {
        super();
        this.errorCode = errorCode;
        this.errorMsg = errorMsg;
        this.errorDescription = errorDescription;
    }

    public String getErrorDescription() {
        return errorDescription;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getErrorMsg() {
        return errorMsg;
    }

    @Override
    public String toString() {
        return "{errorCode=" + errorCode + ", errorMsg=" + errorMsg + "}";
    }

}
