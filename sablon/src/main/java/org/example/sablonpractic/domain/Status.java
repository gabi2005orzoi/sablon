package org.example.sablonpractic.domain;

/**
 * Generic status enum - adapt for your specific use case.
 * Examples:
 * - Order: PENDING, IN_PROGRESS, COMPLETED, CANCELLED
 * - Room: AVAILABLE, OCCUPIED, MAINTENANCE
 * - User: ACTIVE, INACTIVE, BANNED
 */
public enum Status {
    PENDING,
    ACTIVE,
    COMPLETED,
    CANCELLED
}
