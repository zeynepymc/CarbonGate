package com.carbongate.common.error;

/** Thrown when a resource does not exist or belongs to another tenant (→ 404). */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String resource, Object id) {
        super(resource + " " + id + " not found");
    }
}
