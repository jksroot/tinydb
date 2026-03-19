package com.tinydb;

import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

class TinyDBVersionTest {
    @Test
    void testVersion() {
        assertEquals("4.8.2", TinyDBVersion.getVersion());
    }
}
