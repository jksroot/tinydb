package com.tinydb;

import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.regex.Pattern;

public class Query {
    private final List<String> path;
    private final Predicate<Map<String, Object>> testFn;
    private final Object hashVal;

    private Query(List<String> path, Predicate<Map<String, Object>> testFn, Object hashVal) {
        this.path = path;
        this.testFn = testFn;
        this.hashVal = hashVal;
    }

    public Query() {
        this.path = new ArrayList<>();
        this.testFn = v -> { throw new RuntimeException("Empty query was evaluated"); };
        this.hashVal = null;
    }

    public static Query where(String key) {
        return new Query(List.of(key), v -> false, new Object[]{"path", key});
    }

    public Query field(String key) {
        List<String> newPath = new ArrayList<>(path);
        newPath.add(key);
        return new Query(newPath, testFn, new Object[]{"path", String.join(".", newPath)});
    }

    public Query eq(Object val) {
        Object frozen = freeze(val);
        return new Query(path, v -> Objects.equals(resolve(v), val), new Object[]{"==", path, frozen});
    }

    public Query ne(Object val) {
        Object frozen = freeze(val);
        return new Query(path, v -> !Objects.equals(resolve(v), val), new Object[]{"!=", path, frozen});
    }

    public Query lt(Object val) {
        return new Query(path, v -> compare(resolve(v), val) < 0, new Object[]{"<", path, val});
    }

    public Query le(Object val) {
        return new Query(path, v -> compare(resolve(v), val) <= 0, new Object[]{"<=", path, val});
    }

    public Query gt(Object val) {
        return new Query(path, v -> compare(resolve(v), val) > 0, new Object[]{">", path, val});
    }

    public Query ge(Object val) {
        return new Query(path, v -> compare(resolve(v), val) >= 0, new Object[]{">=", path, val});
    }

    public Query exists() {
        return new Query(path, v -> resolve(v) != null, new Object[]{"exists", path});
    }

    public Query matches(String regex) {
        return new Query(path, v -> {
            Object r = resolve(v);
            return r instanceof String s && Pattern.compile(regex).matcher(s).matches();
        }, new Object[]{"matches", path, regex});
    }

    public Query search(String regex) {
        return new Query(path, v -> {
            Object r = resolve(v);
            return r instanceof String s && Pattern.compile(regex).matcher(s).find();
        }, new Object[]{"search", path, regex});
    }

    public Query test(Predicate<Object> func) {
        return new Query(path, v -> func.test(resolve(v)), new Object[]{"test", path, func});
    }

    public Query any(Query cond) {
        return new Query(path, v -> {
            Object r = resolve(v);
            if (r instanceof Collection<?> col) {
                for (Object e : col) {
                    if (e instanceof Map && cond.test((Map<String, Object>) e)) return true;
                }
            }
            return false;
        }, new Object[]{"any", path, cond.hashVal});
    }

    public Query any(Collection<?> items) {
        Object frozen = freeze(items);
        return new Query(path, v -> {
            Object r = resolve(v);
            if (r instanceof Collection<?> col) {
                for (Object e : col) if (items.contains(e)) return true;
            }
            return false;
        }, new Object[]{"any", path, frozen});
    }

    public Query all(Query cond) {
        return new Query(path, v -> {
            Object r = resolve(v);
            if (r instanceof Collection<?> col) {
                for (Object e : col) {
                    if (e instanceof Map && !cond.test((Map<String, Object>) e)) return false;
                }
                return true;
            }
            return false;
        }, new Object[]{"all", path, cond.hashVal});
    }

    public Query all(Collection<?> items) {
        Object frozen = freeze(items);
        return new Query(path, v -> {
            Object r = resolve(v);
            if (r instanceof Collection<?> col) {
                for (Object item : items) if (!col.contains(item)) return false;
                return true;
            }
            return false;
        }, new Object[]{"all", path, frozen});
    }

    public Query oneOf(Collection<?> items) {
        Object frozen = freeze(items);
        return new Query(path, v -> items.contains(resolve(v)), new Object[]{"one_of", path, frozen});
    }

    public Query fragment(Map<String, Object> doc) {
        Object frozen = freeze(doc);
        return new Query(path, v -> {
            for (Map.Entry<String, Object> e : doc.entrySet()) {
                if (!v.containsKey(e.getKey()) || !Objects.equals(v.get(e.getKey()), e.getValue())) return false;
            }
            return true;
        }, new Object[]{"fragment", frozen});
    }

    public Query noop() {
        return new Query(List.of(), v -> true, new Object[]{});
    }

    public Query map(Function<Object, Object> fn) {
        return new Query(path, v -> { throw new UnsupportedOperationException("map not fully supported"); }, null);
    }

    public boolean test(Map<String, Object> doc) {
        try {
            return testFn.test(doc);
        } catch (Exception e) {
            return false;
        }
    }

    private Object resolve(Map<String, Object> doc) {
        Object current = doc;
        for (String key : path) {
            if (current instanceof Map<?, ?> m) {
                current = m.get(key);
            } else {
                return null;
            }
        }
        return current;
    }

    private static int compare(Object a, Object b) {
        if (a instanceof Comparable ca && b instanceof Comparable) {
            return ca.compareTo(b);
        }
        return 0;
    }

    private static Object freeze(Object obj) {
        if (obj instanceof Map<?, ?> m) {
            Map<String, Object> f = new TreeMap<>();
            for (Map.Entry<?, ?> e : m.entrySet()) f.put(String.valueOf(e.getKey()), freeze(e.getValue()));
            return f;
        }
        if (obj instanceof Collection<?> c) {
            List<Object> f = new ArrayList<>();
            for (Object e : c) f.add(freeze(e));
            return f;
        }
        return obj;
    }

    public Query and(Query other) {
        return new Query(List.of(), v -> this.test(v) && other.test(v), null);
    }

    public Query or(Query other) {
        return new Query(List.of(), v -> this.test(v) || other.test(v), null);
    }

    public Query not() {
        return new Query(List.of(), v -> !this.test(v), null);
    }

    @Override
    public int hashCode() {
        return (path.toString() + (hashVal != null ? hashVal.toString() : "")).hashCode();
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Query q)) return false;
        return path.equals(q.path) && Objects.equals(hashVal, q.hashVal);
    }
}
