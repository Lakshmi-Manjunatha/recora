package com.recora.observability.filter;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import io.micrometer.tracing.Span;
import io.micrometer.tracing.TraceContext;
import io.micrometer.tracing.Tracer;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

@ExtendWith(MockitoExtension.class)
class TraceResponseFilterTest {

    private static final String TRACE_ID =
            "803b448a0489f84084905d3093480352";

    @Mock private Tracer tracer;

    @Mock private Span span;

    @Mock private TraceContext traceContext;

    @Mock private FilterChain filterChain;

    private TraceResponseFilter filter;
    private MockHttpServletRequest request;
    private MockHttpServletResponse response;

    @BeforeEach
    void setUp() {
        filter = new TraceResponseFilter(tracer);
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
    }

    @Test
    void shouldAddTraceIdHeaderWhenActiveSpanExists() throws Exception {

        when(tracer.currentSpan()).thenReturn(span);
        when(span.context()).thenReturn(traceContext);
        when(traceContext.traceId()).thenReturn(TRACE_ID);

        filter.doFilter(request, response, filterChain);

        assertEquals(
                TRACE_ID,
                response.getHeader(TraceResponseFilter.TRACE_ID_HEADER));

        verify(filterChain).doFilter(request, response);
    }

    @Test
    void shouldNotAddTraceIdHeaderWhenActiveSpanDoesNotExist()
            throws Exception {

        when(tracer.currentSpan()).thenReturn(null);

        filter.doFilter(request, response, filterChain);

        assertNull(
                response.getHeader(TraceResponseFilter.TRACE_ID_HEADER));

        verify(filterChain).doFilter(request, response);
    }

    @Test
    void shouldSetTraceIdHeaderBeforeContinuingFilterChain()
            throws Exception {

        when(tracer.currentSpan()).thenReturn(span);
        when(span.context()).thenReturn(traceContext);
        when(traceContext.traceId()).thenReturn(TRACE_ID);

        doAnswer(
                invocation -> {
                    assertEquals(
                            TRACE_ID,
                            response.getHeader(
                                    TraceResponseFilter.TRACE_ID_HEADER));
                    return null;
                })
                .when(filterChain)
                .doFilter(request, response);

        filter.doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
    }

    @Test
    void shouldPropagateExceptionFromFilterChain() throws Exception {

        when(tracer.currentSpan()).thenReturn(span);
        when(span.context()).thenReturn(traceContext);
        when(traceContext.traceId()).thenReturn(TRACE_ID);

        ServletException expectedException =
                new ServletException("Request processing failed");

        doThrow(expectedException)
                .when(filterChain)
                .doFilter(request, response);

        ServletException actualException =
                assertThrows(
                        ServletException.class,
                        () -> filter.doFilter(request, response, filterChain));

        assertSame(expectedException, actualException);

        assertEquals(
                TRACE_ID,
                response.getHeader(TraceResponseFilter.TRACE_ID_HEADER));

        verify(filterChain).doFilter(request, response);
    }
}
