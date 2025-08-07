package com.example.VisaAndContractEmployee.fillter;

import com.example.VisaAndContractEmployee.ratelimiter.IpRateLimiter;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class RateLimitingFilter implements Filter {

    private final IpRateLimiter rateLimiter = new IpRateLimiter(5, 10_000);

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        String ip = ((HttpServletRequest) request).getRemoteAddr();

        if (!rateLimiter.isAllowed(ip)) {
            HttpServletResponse httpResp = (HttpServletResponse) response;
            httpResp.setStatus(429);
            httpResp.getWriter().write("Too many requests - try again later.");
            return;
        }

        chain.doFilter(request, response);
    }
}
