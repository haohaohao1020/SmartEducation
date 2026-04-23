package com.smart.education.filter;

import com.alibaba.fastjson.JSON;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;
import org.springframework.web.util.WebUtils;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
@WebFilter(filterName = "requestLogFilter", urlPatterns = "/*")
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestLogFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(RequestLogFilter.class);

    private static final String REQUEST_ID_ATTR = "REQUEST_ID";

    private static final String[] IGNORE_PATHS = {
            "/upload/",
            "/swagger-ui/",
            "/v3/api-docs",
            "/actuator/"
    };

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        if (!(request instanceof HttpServletRequest) || !(response instanceof HttpServletResponse)) {
            chain.doFilter(request, response);
            return;
        }

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String requestId = generateRequestId();
        httpRequest.setAttribute(REQUEST_ID_ATTR, requestId);

        String requestPath = httpRequest.getRequestURI();
        if (shouldIgnore(requestPath)) {
            chain.doFilter(request, response);
            return;
        }

        ContentCachingRequestWrapper wrappedRequest = new ContentCachingRequestWrapper(httpRequest);
        ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(httpResponse);

        long startTime = System.currentTimeMillis();

        try {
            logRequestStart(requestId, wrappedRequest);
            chain.doFilter(wrappedRequest, wrappedResponse);
        } catch (Exception e) {
            log.error("[{}] 处理请求异常: {}", requestId, e.getMessage(), e);
            throw e;
        } finally {
            long costTime = System.currentTimeMillis() - startTime;
            logRequestEnd(requestId, wrappedRequest, wrappedResponse, costTime);
            wrappedResponse.copyBodyToResponse();
        }
    }

    private void logRequestStart(String requestId, HttpServletRequest request) {
        String method = request.getMethod();
        String uri = request.getRequestURI();
        String clientIp = getClientIp(request);
        String userAgent = request.getHeader("User-Agent");
        String contentType = request.getContentType();

        Map<String, Object> requestInfo = new HashMap<>();
        requestInfo.put("requestId", requestId);
        requestInfo.put("method", method);
        requestInfo.put("uri", uri);
        requestInfo.put("clientIp", clientIp);
        requestInfo.put("userAgent", userAgent);
        requestInfo.put("contentType", contentType);

        Map<String, String> headers = new HashMap<>();
        Enumeration<String> headerNames = request.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            if (!"cookie".equalsIgnoreCase(headerName) && !"authorization".equalsIgnoreCase(headerName)) {
                headers.put(headerName, request.getHeader(headerName));
            }
        }
        requestInfo.put("headers", headers);

        Map<String, String[]> parameterMap = request.getParameterMap();
        if (!parameterMap.isEmpty()) {
            Map<String, Object> params = new HashMap<>();
            for (Map.Entry<String, String[]> entry : parameterMap.entrySet()) {
                String[] values = entry.getValue();
                params.put(entry.getKey(), values.length == 1 ? values[0] : values);
            }
            requestInfo.put("parameters", params);
        }

        log.info("[{}] 请求开始: {} {} 来自IP: {}", requestId, method, uri, clientIp);
        log.debug("[{}] 请求详情: {}", requestId, JSON.toJSONString(requestInfo));
    }

    private void logRequestEnd(String requestId, ContentCachingRequestWrapper request,
                                ContentCachingResponseWrapper response, long costTime) {
        String method = request.getMethod();
        String uri = request.getRequestURI();
        int status = response.getStatus();

        String requestBody = getRequestBody(request);
        String responseBody = getResponseBody(response);

        log.info("[{}] 请求结束: {} {} 状态码: {} 耗时: {}ms", requestId, method, uri, status, costTime);

        if (requestBody != null && !requestBody.isEmpty()) {
            log.debug("[{}] 请求体: {}", requestId, maskSensitiveData(requestBody));
        }

        if (responseBody != null && !responseBody.isEmpty() && responseBody.length() < 2000) {
            log.debug("[{}] 响应体: {}", requestId, responseBody);
        } else if (responseBody != null && responseBody.length() >= 2000) {
            log.debug("[{}] 响应体过长，长度: {} 字符", requestId, responseBody.length());
        }

        if (status >= 400) {
            log.warn("[{}] 请求异常 - 方法: {} URI: {} 状态码: {} 耗时: {}ms",
                    requestId, method, uri, status, costTime);
        }

        if (costTime > 3000) {
            log.warn("[{}] 请求耗时过长 - 方法: {} URI: {} 耗时: {}ms",
                    requestId, method, uri, costTime);
        }
    }

    private String getRequestBody(ContentCachingRequestWrapper request) {
        ContentCachingRequestWrapper wrapper = WebUtils.getNativeRequest(request, ContentCachingRequestWrapper.class);
        if (wrapper != null) {
            byte[] buf = wrapper.getContentAsByteArray();
            if (buf.length > 0) {
                try {
                    String payload = new String(buf, 0, buf.length, wrapper.getCharacterEncoding());
                    return payload.trim();
                } catch (UnsupportedEncodingException e) {
                    return "[unknown]";
                }
            }
        }
        return null;
    }

    private String getResponseBody(ContentCachingResponseWrapper response) {
        ContentCachingResponseWrapper wrapper = WebUtils.getNativeResponse(response, ContentCachingResponseWrapper.class);
        if (wrapper != null) {
            byte[] buf = wrapper.getContentAsByteArray();
            if (buf.length > 0) {
                try {
                    return new String(buf, 0, buf.length, wrapper.getCharacterEncoding());
                } catch (UnsupportedEncodingException e) {
                    return "[unknown]";
                }
            }
        }
        return null;
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    private String generateRequestId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }

    private boolean shouldIgnore(String path) {
        if (path == null) {
            return true;
        }
        for (String ignorePath : IGNORE_PATHS) {
            if (path.contains(ignorePath)) {
                return true;
            }
        }
        return false;
    }

    private String maskSensitiveData(String content) {
        if (content == null || content.isEmpty()) {
            return content;
        }
        String masked = content;
        masked = masked.replaceAll("\"password\"\\s*:\\s*\"[^\"]+\"", "\"password\":\"******\"");
        masked = masked.replaceAll("\"confirmPassword\"\\s*:\\s*\"[^\"]+\"", "\"confirmPassword\":\"******\"");
        masked = masked.replaceAll("\"idCard\"\\s*:\\s*\"[^\"]+\"", "\"idCard\":\"**********\"");
        masked = masked.replaceAll("\"phone\"\\s*:\\s*\"[^\"]+\"", "\"phone\":\"****\"");
        return masked;
    }
}
