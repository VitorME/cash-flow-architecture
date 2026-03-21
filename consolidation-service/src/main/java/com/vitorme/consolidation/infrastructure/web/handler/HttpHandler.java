package com.vitorme.consolidation.infrastructure.web.handler;

import java.io.IOException;
import java.util.UUID;

import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingResponseWrapper;

import com.vitorme.consolidation.infrastructure.web.util.IHttpLogUtils;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@Order(1)
public class HttpHandler extends OncePerRequestFilter implements IHttpLogUtils {

    private static final String HEADER_POWERED_BY = "X-Powered-By";
    private static final String VALUE_POWERED_BY = "VitorME";

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull FilterChain filterChain) throws ServletException, IOException {
        long duration = System.currentTimeMillis();
        reviewRequest(request);
        logReceived(request);

        ContentCachingResponseWrapper responseCache = new ContentCachingResponseWrapper(response);
        filterChain.doFilter(request, responseCache);
        reviewResponse(request, responseCache);
        responseCache.copyBodyToResponse();

        duration = System.currentTimeMillis() - duration;
        logReturn(request, response, duration);
        this.clear(request, response);
    }

    protected void reviewRequest(HttpServletRequest request) {
        var reqId = request.getHeader(HEADER_REQUEST_ID);
        if (reqId == null) {
            reqId = UUID.randomUUID().toString().toUpperCase();
        }
        request.setAttribute(HEADER_REQUEST_ID, reqId);
        MDC.put("requestId", reqId);
    }

    protected void reviewResponse(HttpServletRequest request, HttpServletResponse response) {
        response.setHeader(HEADER_REQUEST_ID, getRequestId(request));
        response.setHeader(HEADER_POWERED_BY, VALUE_POWERED_BY);
    }

    protected void clear(HttpServletRequest request, HttpServletResponse response) {
        MDC.clear();
    }

}
