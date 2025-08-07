package com.example.VisaAndContractEmployee.ratelimiter;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class IpRateLimiter {

    private final Map<String, RequestBucket> buckets = new ConcurrentHashMap<>();
    private final int limit;
    private final long windowMillis;

    public IpRateLimiter(int limit, long windowMillis) {
        this.limit = limit;
        this.windowMillis = windowMillis;
    }

    public boolean isAllowed(String key) {
        long now = Instant.now().toEpochMilli();
        buckets.putIfAbsent(key, new RequestBucket(limit, now, 0));
        RequestBucket bucket = buckets.get(key);

        synchronized (bucket) {
            if (now - bucket.windowStart > windowMillis) {
                bucket.windowStart = now;
                bucket.requestCount = 1;
                return true;
            } else if (bucket.requestCount < limit) {
                bucket.requestCount++;
                return true;
            } else {
                return false;
            }
        }
    }

    private static class RequestBucket {
        int requestCount;
        long windowStart;
        final int limit;

        public RequestBucket(int limit, long windowStart, int requestCount) {
            this.limit = limit;
            this.windowStart = windowStart;
            this.requestCount = requestCount;
        }
    }
}
