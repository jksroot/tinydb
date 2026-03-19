package com.tinydb;

import java.util.*;

public final class Utils {
    private Utils() {}

    public static Object freeze(Object obj) {
        if (obj instanceof Map<?, ?> map) {
            Map<Object, Object> frozen = new LinkedHashMap<>();
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                frozen.put(entry.getKey(), freeze(entry.getValue()));
            }
            return Collections.unmodifiableMap(frozen);
        }
        if (obj instanceof List<?> list) {
            List<Object> frozen = new ArrayList<>();
            for (Object item : list) {
                frozen.add(freeze(item));
            }
            return Collections.unmodifiableList(frozen);
        }
        if (obj instanceof Set<?> set) {
            Set<Object> frozen = new HashSet<>();
            for (Object item : set) {
                frozen.add(freeze(item));
            }
            return Collections.unmodifiableSet(frozen);
        }
        return obj;
    }

    public static <T> Class<T> withTypehint(Class<T> baseClass) {
        return baseClass;
    }
}
