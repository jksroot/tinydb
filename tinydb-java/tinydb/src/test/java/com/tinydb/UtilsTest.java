package com.tinydb;

import org.junit.jupiter.api.*;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class UtilsTest {
    @Test
    void testFreezeMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("a", 1);
        Object frozen = Utils.freeze(map);
        assertTrue(frozen instanceof Map);
        assertThrows(UnsupportedOperationException.class, () -> {
            Map<Object, Object> frozenMap = (Map<Object, Object>) frozen;
            frozenMap.put("b", 2);
        });
    }

    @Test
    void testFreezeList() {
        List<Integer> list = new ArrayList<>(List.of(1, 2, 3));
        Object frozen = Utils.freeze(list);
        assertTrue(frozen instanceof List);
        assertThrows(UnsupportedOperationException.class, () -> {
            List<Object> frozenList = (List<Object>) frozen;
            frozenList.add(4);
        });
    }

    @Test
    void testFreezeSet() {
        Set<Integer> set = new HashSet<>(Set.of(1, 2));
        Object frozen = Utils.freeze(set);
        assertTrue(frozen instanceof Set);
        assertThrows(UnsupportedOperationException.class, () -> {
            Set<Object> frozenSet = (Set<Object>) frozen;
            frozenSet.add(3);
        });
    }

    @Test
    void testWithTypehint() {
        assertEquals(String.class, Utils.withTypehint(String.class));
    }
}
