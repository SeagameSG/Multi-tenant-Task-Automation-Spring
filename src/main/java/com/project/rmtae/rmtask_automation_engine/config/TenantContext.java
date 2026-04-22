package com.project.rmtae.rmtask_automation_engine.config;

import java.util.Optional;

public final class TenantContext {

    private static final ThreadLocal<String> TENANT = new ThreadLocal<>();

    private TenantContext() {
    }

    public static void setTenantId(String tenantId) {
        TENANT.set(tenantId);
    }

    public static Optional<String> getTenantId() {
        return Optional.ofNullable(TENANT.get());
    }

    public static String requireTenantId() {
        return getTenantId().orElseThrow(() -> new IllegalStateException("Missing tenant context"));
    }

    public static void clear() {
        TENANT.remove();
    }
}

