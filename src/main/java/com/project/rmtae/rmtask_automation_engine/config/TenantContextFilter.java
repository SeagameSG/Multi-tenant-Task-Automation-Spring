package com.project.rmtae.rmtask_automation_engine.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

@Component
public class TenantContextFilter extends OncePerRequestFilter {

    private static final String TENANT_HEADER = "X-Tenant-Id";

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            resolveTenantFromAuth().or(() -> resolveTenantFromHeader(request, shouldTrustHeader(request)))
                .ifPresent(TenantContext::setTenantId);
            filterChain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }

    private Optional<String> resolveTenantFromAuth() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            return Optional.empty();
        }
        String tenantId = jwt.getClaimAsString("tenant_id");
        return StringUtils.hasText(tenantId) ? Optional.of(tenantId) : Optional.empty();
    }

    private Optional<String> resolveTenantFromHeader(HttpServletRequest request, boolean trustHeader) {
        if (!trustHeader) {
            return Optional.empty();
        }
        String tenantId = request.getHeader(TENANT_HEADER);
        return StringUtils.hasText(tenantId) ? Optional.of(tenantId) : Optional.empty();
    }

    private boolean shouldTrustHeader(HttpServletRequest request) {
        String servletPath = request.getServletPath();
        return servletPath != null && servletPath.startsWith("/webhooks/");
    }
}

