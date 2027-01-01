package com.recora.observability.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import com.recora.observability.filter.RequestLoggingFilter;
import com.recora.observability.filter.TraceResponseFilter;
import io.micrometer.tracing.Tracer;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.core.Ordered;

class ObservabilityAutoConfigurationTest {

    private final WebApplicationContextRunner contextRunner =
            new WebApplicationContextRunner()
                    .withConfiguration(
                            AutoConfigurations.of(
                                    ObservabilityAutoConfiguration.class));

    @Test
    void shouldRegisterBothFiltersWhenTracerIsAvailable() {

        contextRunner
                .withBean(Tracer.class, () -> mock(Tracer.class))
                .run(context -> {

                    assertThat(context).hasNotFailed();

                    assertThat(context)
                            .hasBean("traceResponseFilterRegistration");

                    assertThat(context)
                            .hasBean("requestLoggingFilterRegistration");

                    FilterRegistrationBean<?> traceRegistration =
                            context.getBean(
                                    "traceResponseFilterRegistration",
                                    FilterRegistrationBean.class);

                    FilterRegistrationBean<?> loggingRegistration =
                            context.getBean(
                                    "requestLoggingFilterRegistration",
                                    FilterRegistrationBean.class);

                    assertThat(traceRegistration.getFilter())
                            .isInstanceOf(TraceResponseFilter.class);

                    assertThat(loggingRegistration.getFilter())
                            .isInstanceOf(RequestLoggingFilter.class);
                });
    }

    @Test
    void shouldRegisterOnlyRequestLoggingFilterWhenTracerIsMissing() {

        contextRunner.run(context -> {

            assertThat(context).hasNotFailed();

            assertThat(context)
                    .doesNotHaveBean("traceResponseFilterRegistration");

            assertThat(context)
                    .hasBean("requestLoggingFilterRegistration");
        });
    }

    @Test
    void shouldNotRegisterFiltersInNonWebApplication() {

        new ApplicationContextRunner()
                .withConfiguration(
                        AutoConfigurations.of(
                                ObservabilityAutoConfiguration.class))
                .withBean(Tracer.class, () -> mock(Tracer.class))
                .run(context -> {

                    assertThat(context).hasNotFailed();

                    assertThat(context)
                            .doesNotHaveBean("traceResponseFilterRegistration");

                    assertThat(context)
                            .doesNotHaveBean("requestLoggingFilterRegistration");
                });
    }

    @Test
    void shouldRegisterFiltersInCorrectOrder() {

        contextRunner
                .withBean(Tracer.class, () -> mock(Tracer.class))
                .run(context -> {

                    FilterRegistrationBean<?> traceRegistration =
                            context.getBean(
                                    "traceResponseFilterRegistration",
                                    FilterRegistrationBean.class);

                    FilterRegistrationBean<?> loggingRegistration =
                            context.getBean(
                                    "requestLoggingFilterRegistration",
                                    FilterRegistrationBean.class);

                    assertThat(traceRegistration.getOrder())
                            .isEqualTo(Ordered.HIGHEST_PRECEDENCE + 10);

                    assertThat(loggingRegistration.getOrder())
                            .isEqualTo(Ordered.HIGHEST_PRECEDENCE + 11);

                    assertThat(traceRegistration.getOrder())
                            .isLessThan(loggingRegistration.getOrder());
                });
    }

    @Test
    void shouldRegisterFiltersForAllUrlPatterns() {

        contextRunner
                .withBean(Tracer.class, () -> mock(Tracer.class))
                .run(context -> {

                    FilterRegistrationBean<?> traceRegistration =
                            context.getBean(
                                    "traceResponseFilterRegistration",
                                    FilterRegistrationBean.class);

                    FilterRegistrationBean<?> loggingRegistration =
                            context.getBean(
                                    "requestLoggingFilterRegistration",
                                    FilterRegistrationBean.class);

                    assertThat(traceRegistration.getUrlPatterns())
                            .containsExactly("/*");

                    assertThat(loggingRegistration.getUrlPatterns())
                            .containsExactly("/*");
                });
    }

    @Test
    void shouldNotOverrideCustomRequestLoggingFilterRegistration() {

        FilterRegistrationBean<RequestLoggingFilter> customRegistration =
                new FilterRegistrationBean<>(new RequestLoggingFilter());

        customRegistration.setOrder(100);

        contextRunner
                .withBean(
                        "requestLoggingFilterRegistration",
                        FilterRegistrationBean.class,
                        () -> customRegistration)
                .run(context -> {

                    assertThat(context).hasNotFailed();

                    assertThat(context.getBean(
                            "requestLoggingFilterRegistration"))
                            .isSameAs(customRegistration);
                });
    }

    @Test
    void shouldNotOverrideCustomTraceResponseFilterRegistration() {

        Tracer tracer = mock(Tracer.class);

        FilterRegistrationBean<TraceResponseFilter> customRegistration =
                new FilterRegistrationBean<>(
                        new TraceResponseFilter(tracer));

        customRegistration.setOrder(100);

        contextRunner
                .withBean(Tracer.class, () -> tracer)
                .withBean(
                        "traceResponseFilterRegistration",
                        FilterRegistrationBean.class,
                        () -> customRegistration)
                .run(context -> {

                    assertThat(context).hasNotFailed();

                    assertThat(context.getBean(
                            "traceResponseFilterRegistration"))
                            .isSameAs(customRegistration);
                });
    }
}