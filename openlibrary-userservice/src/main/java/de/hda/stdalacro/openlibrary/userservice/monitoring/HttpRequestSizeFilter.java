package de.hda.stdalacro.openlibrary.userservice.monitoring;

import io.micrometer.core.instrument.MeterRegistry;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class HttpRequestSizeFilter implements Filter {

    private final MeterRegistry meterRegistry;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        final HttpServletRequest httpRequest = (HttpServletRequest) request;

        final long size = httpRequest.getContentLengthLong();
        if (size > 0) {
            meterRegistry.summary("http.server.request.size.bytes",
                    "method", httpRequest.getMethod(),
                    "uri", httpRequest.getRequestURI()
            ).record(size);
        }

        chain.doFilter(request, response);
    }
}
