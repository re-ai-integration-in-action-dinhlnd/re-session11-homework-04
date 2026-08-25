package com.re.filter;

import io.opentelemetry.api.trace.Span;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class TraceMdcFilter extends OncePerRequestFilter {

    private static final String TRACE_ID_KEY = "trace_id";

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        
        // Trích xuất traceId từ ngữ cảnh OpenTelemetry hiện tại
        String traceId = Span.current().getSpanContext().getTraceId();
        
        try {
            // Nạp traceId vào SLF4J MDC
            if (traceId != null && !traceId.isEmpty() && !traceId.equals("00000000000000000000000000000000")) {
                MDC.put(TRACE_ID_KEY, traceId);
            }
            
            // Tiếp tục chuỗi filter và xử lý request
            filterChain.doFilter(request, response);
            
        } finally {
            // Cơ chế an toàn: Bắt buộc sử dụng khối try-finally để thực hiện MDC.clear()
            // Ngăn ngừa rò rỉ bộ nhớ và nhiễm chéo dữ liệu giữa các thread trong Tomcat Worker Threads
            MDC.remove(TRACE_ID_KEY);
        }
    }
}
