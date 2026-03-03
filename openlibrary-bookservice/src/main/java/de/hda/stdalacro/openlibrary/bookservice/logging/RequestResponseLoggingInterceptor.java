package de.hda.stdalacro.openlibrary.bookservice.logging;

import io.micrometer.core.instrument.MeterRegistry;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.io.UnsupportedEncodingException;

@Slf4j
@Component
@RequiredArgsConstructor
public class RequestResponseLoggingInterceptor extends OncePerRequestFilter {

    private final MeterRegistry meterRegistry;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // Skip actuator endpoints
        if (request.getRequestURI().contains("/actuator")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Wrap request & response
        ContentCachingRequestWrapper wrappedRequest = new ContentCachingRequestWrapper(request, 0);
        ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(response);

        try {
            filterChain.doFilter(wrappedRequest, wrappedResponse);
        } finally {
            String method = request.getMethod();
            String uri = request.getRequestURI();

            // Request size
            long requestSize = wrappedRequest.getContentAsByteArray().length;
            if (requestSize > 0) {
                meterRegistry.summary("http.server.request.size.bytes",
                        "method", method,
                        "uri", uri
                ).record(requestSize);
            }

            // Response size
            long responseSize = wrappedResponse.getContentAsByteArray().length;
            if (responseSize > 0) {
                meterRegistry.summary("http.server.response.size.bytes",
                        "method", method,
                        "uri", uri
                ).record(responseSize);
            }

            // Logging bodies (optional, can be removed in prod)
            String requestBody = toStringSafe(wrappedRequest.getContentAsByteArray(), request.getCharacterEncoding());
            String responseBody = toStringSafe(wrappedResponse.getContentAsByteArray(), response.getCharacterEncoding());

            log.info("{} {} | RequestSize: {} | ResponseSize: {} | RequestBody: {} | ResponseStatus: {} | ResponseBody: {}",
                    method,
                    uri,
                    requestSize,
                    responseSize,
                    requestBody,
                    response.getStatus(),
                    responseBody
            );

            // Copy response body back to the client
            wrappedResponse.copyBodyToResponse();
        }
    }

    private String toStringSafe(byte[] buf, String encoding) {
        if (buf == null || buf.length == 0) return "";
        try {
            return new String(buf, encoding != null ? encoding : "UTF-8");
        } catch (UnsupportedEncodingException e) {
            return "[unknown]";
        }
    }
}