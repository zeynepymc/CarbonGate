package com.carbongate.registry.domain;

/** Lifecycle of a production batch. */
public enum BatchStatus {
    /** Created, no calculation yet; still editable. */
    DRAFT,
    /** At least one calculation has finished. */
    CALCULATED,
    /** Submitted to a verifier. */
    UNDER_VERIFICATION,
    /** Approved by the verifier; data is locked (changes return 409). */
    VERIFIED;

    public boolean isLocked() {
        return this == UNDER_VERIFICATION || this == VERIFIED;
    }
}
