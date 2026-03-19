package com.tinydb;

import org.junit.jupiter.api.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class OperationsTest {

    @Test
    void testDelete() {
        Map<String, Object> doc = new HashMap<>(Map.of("a", 1, "b", 2));
        Operations.delete("a").accept(doc);
        assertFalse(doc.containsKey("a"));
    }

    @Test
    void testAdd() {
        Map<String, Object> doc = new HashMap<>(Map.of("count", 2));
        Operations.add("count", 3).accept(doc);
        assertEquals(5, doc.get("count"));
    }

    @Test
    void testSubtract() {
        Map<String, Object> doc = new HashMap<>(Map.of("count", 5));
        Operations.subtract("count", 2).accept(doc);
        assertEquals(3, doc.get("count"));
    }

    @Test
    void testSet() {
        Map<String, Object> doc = new HashMap<>(Map.of("name", "John"));
        Operations.set("name", "Jane").accept(doc);
        assertEquals("Jane", doc.get("name"));
    }

    @Test
    void testIncrement() {
        Map<String, Object> doc = new HashMap<>(Map.of("count", 1));
        Operations.increment("count").accept(doc);
        assertEquals(2, doc.get("count"));
    }

    @Test
    void testDecrement() {
        Map<String, Object> doc = new HashMap<>(Map.of("count", 2));
        Operations.decrement("count").accept(doc);
        assertEquals(1, doc.get("count"));
    }

    @Test
    void testAddNonNumeric() {
        Map<String, Object> doc = new HashMap<>(Map.of("name", "John"));
        assertThrows(IllegalArgumentException.class, () -> Operations.add("name", 1).accept(doc));
    }
}
