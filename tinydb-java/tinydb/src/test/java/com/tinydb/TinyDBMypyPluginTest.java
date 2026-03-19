package com.tinydb;

import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

class TinyDBMypyPluginTest {
    @Test
    void testPluginName() {
        assertEquals("TinyDBMypyPlugin", TinyDBMypyPlugin.plugin());
    }
}
