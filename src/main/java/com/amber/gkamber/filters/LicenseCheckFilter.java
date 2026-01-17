package com.amber.gkamber.filters;

import com.amber.gkamber.services.indirectServices.LicenseService;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Set;

@Component
@Slf4j
@RequiredArgsConstructor
public class LicenseCheckFilter implements Filter {

    private final LicenseService licenseService;

    private static final Set<String> WHITELIST = Set.of(
            "/app/license/renew",
            "/app/license/status",
            "/auth/logout",
            "/swagger-ui",
            "/swagger-ui.html",
            "/v3/api-docs"
    );

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpReq = (HttpServletRequest) request;
        String path = httpReq.getRequestURI();

        // If path is whitelisted, always allow
        if (WHITELIST.stream().anyMatch(path::startsWith)) {
            chain.doFilter(request, response);
            return;
        }

        if (!licenseService.isLicenseValid()) {
            HttpServletResponse httpResp = (HttpServletResponse) response;
            httpResp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            httpResp.setContentType("application/json");
            httpResp.getWriter().write("""
                { "message": "License expired or disabled.." }
            """);

            log.info("license expired or disabled");

            return;
        }

        chain.doFilter(request, response);
    }
}
