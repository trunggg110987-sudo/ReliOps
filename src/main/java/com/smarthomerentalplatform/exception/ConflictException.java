
package com.smarthomerentalplatform.exception;

public class ConflictException extends ServiceException {

    public ConflictException(ErrorInfo errorInfo) {
        super(errorInfo);
    }

    public ConflictException(ErrorInfo errorInfo, Throwable cause) {
        super(errorInfo, cause);
    }
}
