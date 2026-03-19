package com.tinydb;

import org.junit.jupiter.api.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class TinyDBTest {
    private TinyDB db;

    @BeforeEach
    void setUp() {
        db = new TinyDB(new MemoryStorage());
    }

    @AfterEach
    void tearDown() throws Exception {
        db.close();
    }

    @Test
    void testInsert() {
        int id = db.insert(Map.of("name", "John"));
        assertEquals(1, id);
        assertEquals(1, db.size());
    }

    @Test
    void testSearch() {
        db.insert(Map.of("name", "John"));
        db.insert(Map.of("name", "Jane"));
        List<Document> results = db.search(Query.where("name").eq("John"));
        assertEquals(1, results.size());
    }

    @Test
    void testGetById() {
        int id = db.insert(Map.of("name", "John"));
        Document doc = db.get(id);
        assertEquals("John", doc.get("name"));
    }

    @Test
    void testUpdate() {
        db.insert(Map.of("name", "John", "age", 30));
        db.update(Map.of("age", 31), Query.where("name").eq("John"));
        assertEquals(31, db.get(1).get("age"));
    }

    @Test
    void testRemove() {
        db.insert(Map.of("name", "John"));
        db.remove(Query.where("name").eq("John"));
        assertEquals(0, db.size());
    }

    @Test
    void testTruncate() {
        db.insert(Map.of("name", "John"));
        db.truncate();
        assertEquals(0, db.size());
    }

    @Test
    void testTable() {
        Table t = db.table("custom");
        t.insert(Map.of("x", 1));
        assertEquals(1, t.size());
    }

    @Test
    void testDropTable() {
        db.table("t1").insert(Map.of("x", 1));
        db.dropTable("t1");
        assertFalse(db.tables().contains("t1"));
    }

    @Test
    void testDropTables() {
        db.table("t1").insert(Map.of("x", 1));
        db.dropTables();
        assertTrue(db.tables().isEmpty());
    }

    @Test
    void testIterator() {
        db.insert(Map.of("name", "John"));
        int count = 0;
        for (Document d : db) count++;
        assertEquals(1, count);
    }

    @Test
    void testContextManager() {
        try (TinyDB d = new TinyDB(new MemoryStorage())) {
            d.insert(Map.of("x", 1));
            assertTrue(d.isOpened());
        }
        // After close, it's closed
    }

    @Test
    void testToString() {
        assertNotNull(db.toString());
    }
}
