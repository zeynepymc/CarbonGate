package com.carbongate.common.tenant;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

/**
 * TEMPORARY development implementation: reads the company id from the {@code X-Company-Id}
 * header. When the identity module adds authentication, replace this class with a
 * {@link TenantContext} that takes the company from the authenticated JWT / API key.
 */
@Component
public class HeaderTenantContext implements TenantContext {

    public static final String HEADER = "X-Company-Id";

    private final HttpServletRequest request;

    public HeaderTenantContext(HttpServletRequest request) {
        this.request = request;
    }

    @Override
    public UUID currentCompanyId() {
        String value = request.getHeader(HEADER);
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing " + HEADER + " header");
        }
        try {
            return UUID.fromString(value.trim());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid " + HEADER + " header");
        }
    }
}
