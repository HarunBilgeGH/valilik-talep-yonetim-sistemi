package com.staj.talepyonetimi.web;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.stereotype.Component;
import java.io.IOException;

@Component
public class ApiFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        var http = (HttpServletRequest) request;
        var result = (HttpServletResponse) response;
        result.setHeader("Cache-Control", "no-store");
        result.setHeader("X-Frame-Options", "DENY");
        if (!"GET".equals(http.getMethod()) && !"web".equals(http.getHeader("X-Talep"))) {
            result.sendError(403);
            return;
        }
        chain.doFilter(request, response);
    }
}
