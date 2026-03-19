package com.tinydb;

import org.junit.jupiter.api.*;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class MiddlewareTest {

    @Test
    void testMiddlewareCallCreatesStorage() {
        Middleware middleware = new Middleware(args -> new MemoryStorage());
        middleware.call();
        middleware.write(new java.util.HashMap<>());
        assertNotNull(middleware.read());
    }

    @Test
    void testCachingMiddlewareReadWrite() {
        CachingMiddleware middleware = new CachingMiddleware(args -> new MemoryStorage());
        middleware.call();
        Map<String, Map<String, Object>> data = new HashMap<>();
        data.put("_default", new HashMap<>());
        middleware.write(data);
        assertEquals(data, middleware.read());
    }

    @Test
    void testCachingMiddlewareFlush() {
        CachingMiddleware middleware = new CachingMiddleware(args -> new MemoryStorage());
        middleware.call();
        Map<String, Map<String, Object>> data = new HashMap<>();
        data.put("_default", new HashMap<>());
        middleware.write(data);
        middleware.flush();
        assertEquals(data, middleware.read());
    }
}
