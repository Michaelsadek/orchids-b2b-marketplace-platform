package com.teleport.marketplace.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@SuppressWarnings({"null"})
@Component
public class RateLimitingInterceptor implements HandlerInterceptor {
    private final Map<String, RequestCounter> limiters = new ConcurrentHashMap<>();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        RateLimit rateLimit = handlerMethod.getMethodAnnotation(RateLimit.class);

        if (rateLimit == null) {
            return true;
        }

        String clientIp = request.getRemoteAddr();
        String key = clientIp + ":" + handlerMethod.getMethod().getName();

        RequestCounter counter = limiters.computeIfAbsent(key, k -> new RequestCounter(rateLimit.windowSeconds()));

        if (counter.incrementAndGet() > rateLimit.limit()) {
            response.setStatus(429);
            response.getWriter().write("Too many requests");
            return false;
        }

        return true;
    }

    private static class RequestCounter {
        private final int windowSeconds;
        private final AtomicInteger count = new AtomicInteger(0);
        private long windowStart;

        public RequestCounter(int windowSeconds) {
            this.windowSeconds = windowSeconds;
            this.windowStart = System.currentTimeMillis();
        }

        public synchronized int incrementAndGet() {
            long now = System.currentTimeMillis();
            if (now - windowStart > windowSeconds * 1000L) {
                count.set(0);
                windowStart = now;
            }
            return count.incrementAndGet();
        }
    }
}
