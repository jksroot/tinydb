package com.tinydb;

import java.util.Map;

public class CachingMiddleware extends Middleware {
    public static final int WRITE_CACHE_SIZE = 1000;
    private Map<String, Map<String, Object>> cache;
    private int modifiedCount = 0;

    public CachingMiddleware(StorageFactory storageFactory) {
        super(storageFactory);
    }

    @Override
    public Map<String, Map<String, Object>> read() {
        if (cache == null) {
            cache = storage.read();
        }
        return cache;
    }

    @Override
    public void write(Map<String, Map<String, Object>> data) {
        cache = data;
        modifiedCount++;
        if (modifiedCount >= WRITE_CACHE_SIZE) {
            flush();
        }
    }

    public void flush() {
        if (modifiedCount > 0) {
            storage.write(cache);
            modifiedCount = 0;
        }
    }

    @Override
    public void close() {
        flush();
        storage.close();
    }
}
