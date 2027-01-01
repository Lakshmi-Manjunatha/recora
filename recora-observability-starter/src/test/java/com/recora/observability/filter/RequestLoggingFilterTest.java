package com.recora.observability.filter;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import java.io.IOException;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.slf4j.LoggerFactory;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class RequestLoggingFilterTest {

    private RequestLoggingFilter filter;
    private MockHttpServletRequest request;
    private MockHttpServletResponse response;
    private FilterChain filterChain;

    private Logger logger;
    private Level originalLogLevel;
    private ListAppender<ILoggingEvent> listAppender;

    private static final String MATCHING_PATTERN_ATTRIBUTE =
            "org.springframework.web.servlet.HandlerMapping.bestMatchingPattern";

    @BeforeEach
    void setUp() {

        filter = new RequestLoggingFilter();

        request = new MockHttpServletRequest(
                "GET", "/api/v1/receipts/123");

        response = new MockHttpServletResponse();

        filterChain = mock(FilterChain.class);

        logger = (Logger) LoggerFactory.getLogger(
                RequestLoggingFilter.class);

        originalLogLevel = logger.getLevel();
        logger.setLevel(Level.INFO);

        listAppender = new ListAppender<>();
        listAppender.start();

        logger.addAppender(listAppender);
    }

    @AfterEach
    void tearDown() {
        logger.detachAppender(listAppender);
        logger.setLevel(originalLogLevel);
        listAppender.stop();
    }

    @Test
    void shouldLogSuccessfulRequest() throws Exception {

        doAnswer(invocation -> {
            request.setAttribute(
                    MATCHING_PATTERN_ATTRIBUTE,
                    "/api/v1/receipts/{receiptId}");

            response.setStatus(200);
            return null;
        }).when(filterChain).doFilter(request, response);

        filter.doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);

        assertEquals(1, listAppender.list.size());

        ILoggingEvent event = listAppender.list.getFirst();

        assertEquals(Level.INFO, event.getLevel());
        assertEquals("HTTP request completed", event.getMessage());

        Map<String, Object> fields = extractFields(event);

        assertEquals("HTTP_REQUEST_COMPLETED", fields.get("event"));
        assertEquals("GET", fields.get("httpMethod"));

        assertEquals(
                "/api/v1/receipts/{receiptId}",
                fields.get("endpoint"));

        assertEquals(200, fields.get("httpStatus"));

        assertTrue(
                ((Number) fields.get("durationMs")).longValue() >= 0);
    }

    @ParameterizedTest
    @CsvSource({
            "200, INFO",
            "201, INFO",
            "204, INFO",
            "302, INFO",
            "400, WARN",
            "401, WARN",
            "403, WARN",
            "404, WARN",
            "499, WARN",
            "500, ERROR",
            "503, ERROR"
    })
    void shouldLogCorrectLevelBasedOnHttpStatus(
            int status, String expectedLevel) throws Exception {

        doAnswer(invocation -> {
            response.setStatus(status);
            return null;
        }).when(filterChain).doFilter(request, response);

        filter.doFilter(request, response, filterChain);

        assertEquals(1, listAppender.list.size());

        ILoggingEvent event = listAppender.list.getFirst();

        assertEquals(Level.toLevel(expectedLevel), event.getLevel());

        Map<String, Object> fields = extractFields(event);

        assertEquals(status, fields.get("httpStatus"));
        assertEquals("HTTP_REQUEST_COMPLETED", fields.get("event"));
    }

    @Test
    void shouldLogUnresolvedWhenEndpointPatternIsMissing()
            throws Exception {

        response.setStatus(401);

        filter.doFilter(request, response, filterChain);

        assertEquals(1, listAppender.list.size());

        Map<String, Object> fields =
                extractFields(listAppender.list.getFirst());

        assertEquals("UNRESOLVED", fields.get("endpoint"));
    }

    @Test
    void shouldLogEndpointPatternInsteadOfActualRequestUri()
            throws Exception {

        request.setAttribute(
                MATCHING_PATTERN_ATTRIBUTE,
                "/api/v1/receipts/{receiptId}");

        filter.doFilter(request, response, filterChain);

        assertEquals(1, listAppender.list.size());

        Map<String, Object> fields =
                extractFields(listAppender.list.getFirst());

        assertEquals(
                "/api/v1/receipts/{receiptId}",
                fields.get("endpoint"));

        assertNotEquals(
                request.getRequestURI(),
                fields.get("endpoint"));
    }

    @Test
    void shouldLogAndPropagateServletException() throws Exception {

        verifyExceptionLogging(new ServletException("Servlet failed"));
    }

    @Test
    void shouldLogAndPropagateIOException() throws Exception {

        verifyExceptionLogging(new IOException("IO failed"));
    }

    @Test
    void shouldLogAndPropagateRuntimeException() throws Exception {

        verifyExceptionLogging(
                new IllegalStateException("Request failed"));
    }

    private void verifyExceptionLogging(Exception exception)
            throws Exception {

        doThrow(exception)
                .when(filterChain)
                .doFilter(request, response);

        Exception thrown = assertThrows(
                exception.getClass(),
                () -> filter.doFilter(request, response, filterChain));

        assertSame(exception, thrown);

        assertEquals(1, listAppender.list.size());

        ILoggingEvent event = listAppender.list.getFirst();

        assertEquals(Level.ERROR, event.getLevel());
        assertEquals("HTTP request failed", event.getMessage());

        Map<String, Object> fields = extractFields(event);

        assertEquals("HTTP_REQUEST_FAILED", fields.get("event"));
        assertEquals("GET", fields.get("httpMethod"));

        assertEquals(
                exception.getClass().getSimpleName(),
                fields.get("exceptionType"));

        assertTrue(
                ((Number) fields.get("durationMs")).longValue() >= 0);

        assertFalse(fields.containsKey("httpStatus"));
    }

    private Map<String, Object> extractFields(ILoggingEvent event) {

        return event.getKeyValuePairs()
                .stream()
                .collect(Collectors.toMap(
                        pair -> pair.key,
                        pair -> pair.value));
    }
}
