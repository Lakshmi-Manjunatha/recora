# Recora Observability Starter

This Spring Boot starter logs HTTP requests in servlet applications and returns
the active trace ID in the `X-Trace-Id` response header. Request logging works
even when tracing is unavailable.

## Add the starter to a service

The starter targets Java 21 and uses Spring Boot 4.2.1. To build the snapshot
locally, run the following command from this directory with JDK 21 and Maven.

```sh
mvn clean install
```

This runs the tests and installs the JAR in your local Maven repository. Add
the dependency to the consuming service's `pom.xml` under `<dependencies>`.

```xml
<dependency>
    <groupId>com.recora</groupId>
    <artifactId>recora-observability-starter</artifactId>
    <version>VERSION_TO_ADD</version>
</dependency>
```

Spring Boot discovers the filters automatically in servlet applications.
The service supplies the servlet runtime. The starter brings in Actuator,
OpenTelemetry, and Micrometer Tracing. Configure trace export in the service.

## Check a request

Start the service and call a mapped endpoint. Adjust the port and path for
your application.

```sh
curl -i http://localhost:8080/receipts/42
```

If a Micrometer `Tracer` bean exists and a span is active when the trace
filter runs, the response includes a header like this one.

```http
X-Trace-Id: 4bf92f3577b34da6a3ce929d0e0e4736
```

The filter reads the current span before passing the request down the
filter chain. If the header is missing, check that the tracer is available
and that tracing starts the span before the filter runs.

## Read the request logs

A successful request might produce the following entry.

```text
INFO HTTP request completed event=HTTP_REQUEST_COMPLETED httpMethod=GET endpoint=/receipts/{id} httpStatus=200 durationMs=12
```

The `endpoint` field uses the matched Spring MVC route pattern. If no pattern
is available, the filter logs `UNRESOLVED` instead of the raw request URI.

| Filter chain outcome | Event | Level | Additional field |
| --- | --- | --- | --- |
| Returns with status below 400 | `HTTP_REQUEST_COMPLETED` | INFO | `httpStatus` |
| Returns with status 400–499 | `HTTP_REQUEST_COMPLETED` | WARN | `httpStatus` |
| Returns with status 500 or higher | `HTTP_REQUEST_COMPLETED` | ERROR | `httpStatus` |
| Throws `ServletException`, `IOException`, or `RuntimeException` | `HTTP_REQUEST_FAILED` | ERROR | `exceptionType` |

The filter rethrows exceptions after logging their simple class name.
An exception handled within Spring MVC produces a completion event if the
filter chain returns normally.
