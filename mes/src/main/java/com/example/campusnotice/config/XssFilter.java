package com.example.campusnotice.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * XSS 过滤过滤器
 * 对请求参数和请求体进行 HTML 转义，防止 XSS 攻击
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 2)
public class XssFilter implements Filter {

    private static final Pattern[] XSS_PATTERNS = {
        Pattern.compile("<script[^>]*>.*?</script>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL),
        Pattern.compile("on\\w+\\s*=\\s*['\"]?[^'\"]*['\"]?", Pattern.CASE_INSENSITIVE),
        Pattern.compile("javascript\\s*:", Pattern.CASE_INSENSITIVE),
        Pattern.compile("vbscript\\s*:", Pattern.CASE_INSENSITIVE),
        Pattern.compile("eval\\s*\\(.*?\\)", Pattern.CASE_INSENSITIVE | Pattern.DOTALL),
        Pattern.compile("expression\\s*\\(.*?\\)", Pattern.CASE_INSENSITIVE | Pattern.DOTALL)
    };

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) {
        try {
            chain.doFilter(new XssRequestWrapper((HttpServletRequest) request), response);
        } catch (Exception e) {
            throw new RuntimeException("XSS 过滤异常", e);
        }
    }

    /**
     * 对字符串进行 XSS 转义（仅对 HTML 上下文，不处理 JSON）
     */
    private static String stripXss(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        String result = value;
        for (Pattern pattern : XSS_PATTERNS) {
            result = pattern.matcher(result).replaceAll("");
        }
        return result;
    }

    /**
     * 请求包装器：拦截参数和请求体进行 XSS 转义
     */
    private static class XssRequestWrapper extends HttpServletRequestWrapper {

        private String cachedBody;

        public XssRequestWrapper(HttpServletRequest request) {
            super(request);
        }

        @Override
        public String[] getParameterValues(String name) {
            String[] values = super.getParameterValues(name);
            if (values == null) {
                return null;
            }
            String[] sanitized = new String[values.length];
            for (int i = 0; i < values.length; i++) {
                sanitized[i] = stripXss(values[i]);
            }
            return sanitized;
        }

        @Override
        public String getParameter(String name) {
            String value = super.getParameter(name);
            return stripXss(value);
        }

        @Override
        public String getHeader(String name) {
            String value = super.getHeader(name);
            return stripXss(value);
        }

        @Override
        public ServletInputStream getInputStream() {
            cacheBody();
            ByteArrayInputStream byteArray = new ByteArrayInputStream(cachedBody.getBytes(StandardCharsets.UTF_8));
            return new ServletInputStream() {
                @Override
                public int read() {
                    return byteArray.read();
                }

                @Override
                public boolean isFinished() {
                    return byteArray.available() == 0;
                }

                @Override
                public boolean isReady() {
                    return true;
                }

                @Override
                public void setReadListener(ReadListener listener) {
                }
            };
        }

        @Override
        public BufferedReader getReader() {
            cacheBody();
            return new BufferedReader(new InputStreamReader(
                    new ByteArrayInputStream(cachedBody.getBytes(StandardCharsets.UTF_8)), StandardCharsets.UTF_8));
        }

        private void cacheBody() {
            if (cachedBody != null) {
                return;
            }
            try {
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(super.getInputStream(), StandardCharsets.UTF_8));
                cachedBody = reader.lines().collect(Collectors.joining("\n"));
                cachedBody = stripXss(cachedBody);
            } catch (Exception e) {
                cachedBody = "";
            }
        }
    }
}
