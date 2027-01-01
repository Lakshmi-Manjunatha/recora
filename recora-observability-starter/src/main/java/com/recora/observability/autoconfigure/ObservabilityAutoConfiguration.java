package com.recora.observability.autoconfigure;

import com.recora.observability.filter.RequestLoggingFilter;
import com.recora.observability.filter.TraceResponseFilter;
import io.micrometer.tracing.Tracer;
import jakarta.servlet.DispatcherType;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;

@AutoConfiguration(
        afterName = "org.springframework.boot.micrometer.tracing"
                + ".opentelemetry.autoconfigure"
                + ".OpenTelemetryTracingAutoConfiguration")
@ConditionalOnWebApplication(
        type = ConditionalOnWebApplication.Type.SERVLET)
public class ObservabilityAutoConfiguration {

    @Bean
    @ConditionalOnBean(Tracer.class)
    @ConditionalOnMissingBean(name = "traceResponseFilterRegistration")
    public FilterRegistrationBean<TraceResponseFilter>
    traceResponseFilterRegistration(Tracer tracer) {

        FilterRegistrationBean<TraceResponseFilter> registration =
                new FilterRegistrationBean<>();

        registration.setFilter(new TraceResponseFilter(tracer));
        registration.setName("traceResponseFilter");
        registration.addUrlPatterns("/*");
        registration.setDispatcherTypes(DispatcherType.REQUEST);
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE + 10);

        return registration;
    }

    @Bean
    @ConditionalOnMissingBean(name = "requestLoggingFilterRegistration")
    public FilterRegistrationBean<RequestLoggingFilter>
    requestLoggingFilterRegistration() {

        FilterRegistrationBean<RequestLoggingFilter> registration =
                new FilterRegistrationBean<>();

        registration.setFilter(new RequestLoggingFilter());
        registration.setName("requestLoggingFilter");
        registration.addUrlPatterns("/*");
        registration.setDispatcherTypes(DispatcherType.REQUEST);
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE + 11);

        return registration;
    }
}