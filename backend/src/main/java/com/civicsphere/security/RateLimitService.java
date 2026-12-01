package com.civicsphere.security;

import com.civicsphere.common.exception.ApiException;
import com.civicsphere.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@RequiredArgsConstructor
public class RateLimitService {
    private final UserRepository userRepository;
    private final ConcurrentHashMap<String, AtomicInteger> counters = new ConcurrentHashMap<>();

    public void check(HttpServletRequest request, String username) {
        String key = username + ":" + request.getRemoteAddr();
        var counter = counters.computeIfAbsent(key, k -> new AtomicInteger());
        if (counter.incrementAndGet() > 300) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "API rate limit exceeded");
        }
    }

    public void reset(String username) {
        counters.keySet().removeIf(k -> k.startsWith(username + ":"));
    }
}
