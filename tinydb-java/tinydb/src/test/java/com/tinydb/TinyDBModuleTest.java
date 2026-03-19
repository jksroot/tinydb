package com.tinydb;

import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

class TinyDBModuleTest {
    @Test
    void testWhere() {
        Query q = TinyDBModule.where("name").eq("John");
        assertTrue(q.test(java.util.Map.of("name", "John")));
    }

    @Test
    void testVersionConstant() {
        assertEquals(TinyDBVersion.VERSION, TinyDBModule.VERSION);
    }
}
