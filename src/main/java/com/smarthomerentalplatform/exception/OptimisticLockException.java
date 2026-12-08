package com.smarthomerentalplatform.exception;

public class OptimisticLockException extends ServiceException {
    public OptimisticLockException(ErrorInfo errorInfo) {
        super(errorInfo);
    }
}
