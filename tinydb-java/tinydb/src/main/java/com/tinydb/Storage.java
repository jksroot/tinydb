package com.tinydb;

import java.util.Map;

public interface Storage {
    Map<String, Map<String, Object>> read();
    void write(Map<String, Map<String, Object>> data);
    default void close() {}
}
