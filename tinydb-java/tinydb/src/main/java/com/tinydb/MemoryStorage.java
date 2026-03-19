package com.tinydb;

import java.util.Map;

public class MemoryStorage implements Storage {
    private Map<String, Map<String, Object>> memory;

    @Override
    public Map<String, Map<String, Object>> read() {
        return memory;
    }

    @Override
    public void write(Map<String, Map<String, Object>> data) {
        this.memory = data;
    }
}
