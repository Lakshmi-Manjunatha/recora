package com.recora.observability.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.event.Level;
import org.springframework.web.filter.OncePerRequestFilter;

public class RequestLoggingFilter extends OncePerRequestFilter {

    private static final Logger log =
            LoggerFactory.getLogger(RequestLoggingFilter.class);

    private static final String MATCHING_PATTERN_ATTRIBUTE =
            "org.springframework.web.servlet.HandlerMapping.bestMatchingPattern";

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        long startTime = System.nanoTime();

        try {

            filterChain.doFilter(request, response);

            long durationMs = calculateDuration(startTime);
            int status = response.getStatus();

            log.atLevel(resolveLogLevel(status))
                    .addKeyValue("event", "HTTP_REQUEST_COMPLETED")
                    .addKeyValue("httpMethod", request.getMethod())
                    .addKeyValue("endpoint", resolveEndpoint(request))
                    .addKeyValue("httpStatus", status)
                    .addKeyValue("durationMs", durationMs)
                    .log("HTTP request completed");

        } catch (ServletException | IOException | RuntimeException exception) {

            log.atError()
                    .addKeyValue("event", "HTTP_REQUEST_FAILED")
                    .addKeyValue("httpMethod", request.getMethod())
                    .addKeyValue("endpoint", resolveEndpoint(request))
                    .addKeyValue("durationMs", calculateDuration(startTime))
                    .addKeyValue("exceptionType", exception.getClass().getSimpleName())
                    .log("HTTP request failed");

            throw exception;
        }
    }

    private long calculateDuration(long startTime) {

        return TimeUnit.NANOSECONDS.toMillis(
                System.nanoTime() - startTime);
    }

    private Level resolveLogLevel(int status) {

        if (status >= 500) {
            return Level.ERROR;
        }

        if (status >= 400) {
            return Level.WARN;
        }

        return Level.INFO;
    }

    private String resolveEndpoint(HttpServletRequest request) {

        Object pattern = request.getAttribute(MATCHING_PATTERN_ATTRIBUTE);

        return pattern != null ? pattern.toString() : "UNRESOLVED";
    }
}