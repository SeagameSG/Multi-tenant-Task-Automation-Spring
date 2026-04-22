package com.project.rmtae.rmtask_automation_engine.config;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import static org.assertj.core.api.Assertions.assertThat;

class TenantContextFilterTest {

    private final TenantContextFilter filter = new TenantContextFilter();

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
        TenantContext.clear();
    }

    @Test
    void shouldPreferTenantFromJwtOverHeader() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setServletPath("/api/workflows");
        request.addHeader("X-Tenant-Id", "tenant-from-header");
        MockHttpServletResponse response = new MockHttpServletResponse();

        Jwt jwt = Jwt.withTokenValue("token")
            .header("alg", "none")
            .claim("tenant_id", "tenant-from-jwt")
            .build();
        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken(jwt, null));

        FilterChain chain = (req, res) -> assertThat(TenantContext.requireTenantId()).isEqualTo("tenant-from-jwt");

        filter.doFilter(request, response, chain);

        assertThat(TenantContext.getTenantId()).isEmpty();
    }

    @Test
    void shouldResolveTenantFromHeaderForWebhookPath() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setServletPath("/webhooks/tenant-a/folder-a");
        request.addHeader("X-Tenant-Id", "tenant-from-header");
        MockHttpServletResponse response = new MockHttpServletResponse();

        FilterChain chain = (req, res) -> assertThat(TenantContext.requireTenantId()).isEqualTo("tenant-from-header");

        filter.doFilter(request, response, chain);

        assertThat(TenantContext.getTenantId()).isEmpty();
    }

    @Test
    void shouldIgnoreTenantHeaderOutsideWebhookPath() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setServletPath("/dashboard");
        request.addHeader("X-Tenant-Id", "tenant-from-header");
        MockHttpServletResponse response = new MockHttpServletResponse();

        FilterChain chain = (req, res) -> assertThat(TenantContext.getTenantId()).isEmpty();

        filter.doFilter(request, response, chain);

        assertThat(TenantContext.getTenantId()).isEmpty();
    }
}

