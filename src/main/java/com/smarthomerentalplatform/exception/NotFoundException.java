package com.smarthomerentalplatform.exception;

public class NotFoundException extends ServiceException {
    public NotFoundException(ErrorInfo errorInfo) {
        super(errorInfo);
    }

    public NotFoundException(ErrorInfo errorInfo, Throwable cause) {
        super(errorInfo, cause);
    }
}
