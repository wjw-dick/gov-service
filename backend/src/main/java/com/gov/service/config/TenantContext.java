package com.gov.service.config;

public final class TenantContext {
    private static final ThreadLocal<Long> TENANT = new ThreadLocal<>();

    private TenantContext() {
    }

    public static void set(Long tenantId) {
        TENANT.set(tenantId);
    }

    public static Long get() {
        return TENANT.get();
    }

    public static Long getOrZero() {
        Long id = TENANT.get();
        return id == null ? 0L : id;
    }

    public static void clear() {
        TENANT.remove();
    }
}
