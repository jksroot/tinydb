package com.tinydb;

import org.junit.jupiter.api.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class TableTest {
    private Table table;

    @BeforeEach
    void setUp() {
        table = new Table(new MemoryStorage(), "test");
    }

    @Test
    void testInsert() {
        int id = table.insert(Map.of("name", "John"));
        assertEquals(1, id);
        assertEquals(1, table.size());
    }

    @Test
    void testInsertMultiple() {
        List<Integer> ids = table.insertMultiple(List.of(
            Map.of("name", "A"),
            Map.of("name", "B")
        ));
        assertEquals(2, ids.size());
        assertEquals(2, table.size());
    }

    @Test
    void testAll() {
        table.insert(Map.of("name", "John"));
        table.insert(Map.of("name", "Jane"));
        assertEquals(2, table.all().size());
    }

    @Test
    void testSearch() {
        table.insert(Map.of("name", "John", "age", 30));
        table.insert(Map.of("name", "Jane", "age", 25));
        List<Document> results = table.search(Query.where("age").gt(25));
        assertEquals(1, results.size());
        assertEquals("John", results.get(0).get("name"));
    }

    @Test
    void testGetById() {
        int id = table.insert(Map.of("name", "John"));
        Document doc = table.get(id);
        assertEquals("John", doc.get("name"));
        assertEquals(id, doc.getDocId());
    }

    @Test
    void testGetByQuery() {
        table.insert(Map.of("name", "John"));
        Document doc = table.get(Query.where("name").eq("John"));
        assertNotNull(doc);
        assertEquals("John", doc.get("name"));
    }

    @Test
    void testGetMultiple() {
        int id1 = table.insert(Map.of("name", "A"));
        int id2 = table.insert(Map.of("name", "B"));
        List<Document> docs = table.get(List.of(id1, id2));
        assertEquals(2, docs.size());
    }

    @Test
    void testContains() {
        int id = table.insert(Map.of("name", "John"));
        assertTrue(table.contains(id));
        assertTrue(table.contains(Query.where("name").eq("John")));
        assertFalse(table.contains(999));
    }

    @Test
    void testUpdate() {
        int id = table.insert(Map.of("name", "John", "age", 30));
        table.update(Map.of("age", 31), Query.where("name").eq("John"));
        assertEquals(31, table.get(id).get("age"));
    }

    @Test
    void testUpdateAll() {
        table.insert(Map.of("status", "active"));
        table.insert(Map.of("status", "active"));
        table.update(Map.of("status", "inactive"));
        assertEquals(2, table.search(Query.where("status").eq("inactive")).size());
    }

    @Test
    void testUpsert() {
        table.upsert(Map.of("name", "John"), Query.where("name").eq("John"));
        assertEquals(1, table.size());
        table.upsert(Map.of("name", "John", "age", 30), Query.where("name").eq("John"));
        assertEquals(1, table.size());
        assertEquals(30, table.get(1).get("age"));
    }

    @Test
    void testRemoveByQuery() {
        table.insert(Map.of("name", "John"));
        table.insert(Map.of("name", "Jane"));
        table.remove(Query.where("name").eq("John"));
        assertEquals(1, table.size());
    }

    @Test
    void testRemoveByIds() {
        int id = table.insert(Map.of("name", "John"));
        table.remove(List.of(id));
        assertEquals(0, table.size());
    }

    @Test
    void testTruncate() {
        table.insert(Map.of("name", "John"));
        table.insert(Map.of("name", "Jane"));
        table.truncate();
        assertEquals(0, table.size());
    }

    @Test
    void testCount() {
        table.insert(Map.of("active", true));
        table.insert(Map.of("active", true));
        table.insert(Map.of("active", false));
        assertEquals(2, table.count(Query.where("active").eq(true)));
    }

    @Test
    void testCache() {
        table.insert(Map.of("name", "John"));
        Query q = Query.where("name").eq("John");
        table.search(q);
        table.search(q); // cached
        table.clearCache();
        // Just verify no error
        assertTrue(table.search(q).size() > 0);
    }

    @Test
    void testIterator() {
        table.insert(Map.of("name", "John"));
        int count = 0;
        for (Iterator<Document> it = table.iterator(); it.hasNext(); ) {
            it.next();
            count++;
        }
        assertEquals(1, count);
    }
}
