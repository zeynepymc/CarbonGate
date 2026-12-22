package com.carbongate.common.tenant;

import java.util.UUID;

/**
 * Gives the company (tenant) of the current request. Every registry query is scoped by it,
 * so one company never sees another company's records (they get 404 instead).
 *
 * <p>The identity module will provide the real implementation based on the JWT / API key.
 */
public interface TenantContext {

    UUID currentCompanyId();
}
