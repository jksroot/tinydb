package com.tinydb;

import org.junit.jupiter.api.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class QueryTest {

    @Test
    void testEq() {
        Query q = Query.where("name").eq("John");
        assertTrue(q.test(Map.of("name", "John")));
        assertFalse(q.test(Map.of("name", "Jane")));
    }

    @Test
    void testNe() {
        Query q = Query.where("age").ne(30);
        assertTrue(q.test(Map.of("age", 25)));
        assertFalse(q.test(Map.of("age", 30)));
    }

    @Test
    void testLt() {
        Query q = Query.where("age").lt(30);
        assertTrue(q.test(Map.of("age", 25)));
        assertFalse(q.test(Map.of("age", 30)));
        assertFalse(q.test(Map.of("age", 35)));
    }

    @Test
    void testLe() {
        Query q = Query.where("age").le(30);
        assertTrue(q.test(Map.of("age", 25)));
        assertTrue(q.test(Map.of("age", 30)));
        assertFalse(q.test(Map.of("age", 35)));
    }

    @Test
    void testGt() {
        Query q = Query.where("age").gt(30);
        assertFalse(q.test(Map.of("age", 25)));
        assertFalse(q.test(Map.of("age", 30)));
        assertTrue(q.test(Map.of("age", 35)));
    }

    @Test
    void testGe() {
        Query q = Query.where("age").ge(30);
        assertFalse(q.test(Map.of("age", 25)));
        assertTrue(q.test(Map.of("age", 30)));
        assertTrue(q.test(Map.of("age", 35)));
    }

    @Test
    void testExists() {
        Query q = Query.where("email").exists();
        assertTrue(q.test(Map.of("email", "a@b.com")));
        assertFalse(q.test(Map.of("name", "John")));
    }

    @Test
    void testMatches() {
        Query q = Query.where("code").matches("^[A-Z]{3}$");
        assertTrue(q.test(Map.of("code", "ABC")));
        assertFalse(q.test(Map.of("code", "AB")));
        assertFalse(q.test(Map.of("code", "abc")));
    }

    @Test
    void testSearch() {
        Query q = Query.where("text").search("world");
        assertTrue(q.test(Map.of("text", "hello world")));
        assertFalse(q.test(Map.of("text", "hello")));
    }

    @Test
    void testCustomTest() {
        Query q = Query.where("val").test(v -> v instanceof Integer i && i > 100);
        assertTrue(q.test(Map.of("val", 150)));
        assertFalse(q.test(Map.of("val", 50)));
    }

    @Test
    void testNestedField() {
        Query q = Query.where("user").field("name").eq("John");
        Map<String, Object> doc = Map.of("user", Map.of("name", "John"));
        assertTrue(q.test(doc));
    }

    @Test
    void testAnd() {
        Query q = Query.where("a").eq(1).and(Query.where("b").eq(2));
        assertTrue(q.test(Map.of("a", 1, "b", 2)));
        assertFalse(q.test(Map.of("a", 1, "b", 3)));
    }

    @Test
    void testOr() {
        Query q = Query.where("a").eq(1).or(Query.where("b").eq(2));
        assertTrue(q.test(Map.of("a", 1, "b", 3)));
        assertTrue(q.test(Map.of("a", 3, "b", 2)));
        assertFalse(q.test(Map.of("a", 3, "b", 3)));
    }

    @Test
    void testNot() {
        Query q = Query.where("a").eq(1).not();
        assertFalse(q.test(Map.of("a", 1)));
        assertTrue(q.test(Map.of("a", 2)));
    }

    @Test
    void testOneOf() {
        Query q = Query.where("status").oneOf(List.of("active", "pending"));
        assertTrue(q.test(Map.of("status", "active")));
        assertFalse(q.test(Map.of("status", "deleted")));
    }

    @Test
    void testFragment() {
        Query q = Query.where("x").fragment(Map.of("a", 1, "b", 2));
        assertTrue(q.test(Map.of("a", 1, "b", 2, "c", 3)));
        assertFalse(q.test(Map.of("a", 1, "b", 3)));
    }

    @Test
    void testNoop() {
        Query q = new Query().noop();
        assertTrue(q.test(Map.of()));
    }

    @Test
    void testEqualsAndHashCode() {
        Query q1 = Query.where("name").eq("John");
        Query q2 = Query.where("name").eq("John");
        assertEquals(q1, q2);
        assertEquals(q1.hashCode(), q2.hashCode());
    }
}
