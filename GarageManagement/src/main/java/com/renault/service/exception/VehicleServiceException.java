package com.renault.service.exception;

public class VehicleServiceException extends RuntimeException {

    private final String entityName;
    private final String errorKey;

    public VehicleServiceException(String message, String entityName, String errorKey) {
        super(message);
        this.entityName = entityName;
        this.errorKey = errorKey;
    }

    public String getEntityName() {
        return entityName;
    }

    public String getErrorKey() {
        return errorKey;
    }
}
