package com.tinydb;

import java.util.*;
import java.util.function.Consumer;

public class Table {
    private final Storage storage;
    private final String name;
    private final LRUCache<Query, List<Document>> queryCache;
    private Integer nextId = null;
    private static final int DEFAULT_CACHE_CAPACITY = 10;

    public Table(Storage storage, String name) {
        this(storage, name, DEFAULT_CACHE_CAPACITY, false);
    }

    public Table(Storage storage, String name, int cacheSize, boolean persistEmpty) {
        this.storage = storage;
        this.name = name;
        this.queryCache = new LRUCache<>(cacheSize);
        if (persistEmpty) {
            updateTable(Map::clear);
        }
    }

    public String getName() {
        return name;
    }

    public Storage getStorage() {
        return storage;
    }

    public int insert(Map<String, Object> document) {
        if (document == null) throw new IllegalArgumentException("Document is null");
        int docId;
        if (document instanceof Document d) {
            docId = d.getDocId();
            nextId = null;
        } else {
            docId = getNextId();
        }
        updateTable(table -> {
            if (table.containsKey(String.valueOf(docId))) {
                throw new IllegalStateException("Document with ID " + docId + " already exists");
            }
            table.put(String.valueOf(docId), new HashMap<>(document));
        });
        return docId;
    }

    public List<Integer> insertMultiple(Collection<Map<String, Object>> documents) {
        List<Integer> ids = new ArrayList<>();
        updateTable(table -> {
            for (Map<String, Object> doc : documents) {
                int docId;
                if (doc instanceof Document d) {
                    docId = d.getDocId();
                    if (table.containsKey(String.valueOf(docId))) {
                        throw new IllegalStateException("Document with ID " + docId + " already exists");
                    }
                } else {
                    docId = getNextId();
                }
                ids.add(docId);
                table.put(String.valueOf(docId), new HashMap<>(doc));
            }
        });
        return ids;
    }

    public List<Document> all() {
        return new ArrayList<>(search(new Query().noop()));
    }

    public List<Document> search(Query query) {
        List<Document> cached = queryCache.get(query);
        if (cached != null) return new ArrayList<>(cached);

        Map<String, Map<String, Object>> table = readTable();
        List<Document> results = new ArrayList<>();
        for (Map.Entry<String, Map<String, Object>> entry : table.entrySet()) {
            int docId = Integer.parseInt(entry.getKey());
            Map<String, Object> doc = entry.getValue();
            if (query.test(doc)) {
                results.add(new Document(doc, docId));
            }
        }
        queryCache.put(query, new ArrayList<>(results));
        return results;
    }

    public Document get(int docId) {
        Map<String, Map<String, Object>> table = readTable();
        Map<String, Object> doc = table.get(String.valueOf(docId));
        if (doc == null) return null;
        return new Document(doc, docId);
    }

    public Document get(Query query) {
        Map<String, Map<String, Object>> table = readTable();
        for (Map.Entry<String, Map<String, Object>> entry : table.entrySet()) {
            int docId = Integer.parseInt(entry.getKey());
            if (query.test(entry.getValue())) {
                return new Document(entry.getValue(), docId);
            }
        }
        return null;
    }

    public List<Document> get(Collection<Integer> docIds) {
        Set<String> idSet = new HashSet<>();
        for (Integer id : docIds) idSet.add(String.valueOf(id));
        Map<String, Map<String, Object>> table = readTable();
        List<Document> results = new ArrayList<>();
        for (Map.Entry<String, Map<String, Object>> entry : table.entrySet()) {
            if (idSet.contains(entry.getKey())) {
                results.add(new Document(entry.getValue(), Integer.parseInt(entry.getKey())));
            }
        }
        return results;
    }

    public boolean contains(Query query) {
        return get(query) != null;
    }

    public boolean contains(int docId) {
        return get(docId) != null;
    }

    public List<Integer> update(Map<String, Object> fields, Query query) {
        return updateInternal(fields, query, null);
    }

    public List<Integer> update(Map<String, Object> fields) {
        return updateInternal(fields, null, null);
    }

    public List<Integer> update(Consumer<Map<String, Object>> updater, Query query) {
        return updateInternal(null, query, updater);
    }

    private List<Integer> updateInternal(Map<String, Object> fields, Query query, Consumer<Map<String, Object>> updater) {
        List<Integer> updatedIds = new ArrayList<>();
        updateTable(table -> {
            for (String id : new ArrayList<>(table.keySet())) {
                if (query == null || query.test(table.get(id))) {
                    updatedIds.add(Integer.parseInt(id));
                    if (updater != null) {
                        updater.accept(table.get(id));
                    } else if (fields != null) {
                        table.get(id).putAll(fields);
                    }
                }
            }
        });
        return updatedIds;
    }

    public List<Integer> updateMultiple(List<UpdateSpec> updates) {
        List<Integer> updatedIds = new ArrayList<>();
        updateTable(table -> {
            for (String id : new ArrayList<>(table.keySet())) {
                for (UpdateSpec spec : updates) {
                    if (spec.query.test(table.get(id))) {
                        if (!updatedIds.contains(Integer.parseInt(id))) updatedIds.add(Integer.parseInt(id));
                        if (spec.fields != null) table.get(id).putAll(spec.fields);
                        if (spec.updater != null) spec.updater.accept(table.get(id));
                    }
                }
            }
        });
        return updatedIds;
    }

    public List<Integer> upsert(Map<String, Object> document, Query query) {
        List<Integer> updated = update(document, query);
        if (!updated.isEmpty()) return updated;
        return List.of(insert(document));
    }

    public List<Integer> remove(Query query) {
        List<Integer> removed = new ArrayList<>();
        updateTable(table -> {
            for (String id : new ArrayList<>(table.keySet())) {
                if (query.test(table.get(id))) {
                    removed.add(Integer.parseInt(id));
                    table.remove(id);
                }
            }
        });
        return removed;
    }

    public List<Integer> remove(Collection<Integer> docIds) {
        List<Integer> removed = new ArrayList<>();
        updateTable(table -> {
            for (Integer id : docIds) {
                if (table.remove(String.valueOf(id)) != null) {
                    removed.add(id);
                }
            }
        });
        return removed;
    }

    public void truncate() {
        updateTable(Map::clear);
        nextId = null;
    }

    public int count(Query query) {
        return search(query).size();
    }

    public void clearCache() {
        queryCache.clear();
    }

    public int size() {
        return readTable().size();
    }

    public Iterator<Document> iterator() {
        return all().iterator();
    }

    private Map<String, Map<String, Object>> readTable() {
        Map<String, Map<String, Object>> tables = storage.read();
        if (tables == null) return new HashMap<>();
        Map<String, Object> raw = (Map<String, Object>) (Map<?, ?>) tables.get(name);
        if (raw == null) return new HashMap<>();
        Map<String, Map<String, Object>> result = new HashMap<>();
        for (Map.Entry<String, Object> e : raw.entrySet()) {
            if (e.getValue() instanceof Map) {
                result.put(e.getKey(), (Map<String, Object>) e.getValue());
            }
        }
        return result;
    }

    private void updateTable(java.util.function.Consumer<Map<String, Map<String, Object>>> updater) {
        Map<String, Map<String, Object>> tables = storage.read();
        if (tables == null) tables = new HashMap<>();
        Map<String, Object> raw = (Map<String, Object>) (Map<?, ?>) tables.get(name);
        Map<String, Map<String, Object>> table;
        if (raw == null) {
            table = new HashMap<>();
        } else {
            table = new HashMap<>();
            for (Map.Entry<String, Object> e : raw.entrySet()) {
                if (e.getValue() instanceof Map) {
                    table.put(e.getKey(), (Map<String, Object>) e.getValue());
                }
            }
        }
        updater.accept(table);
        tables.put(name, (Map<String, Object>) (Map<?, ?>) table);
        storage.write(tables);
        clearCache();
    }

    private int getNextId() {
        if (nextId != null) {
            int id = nextId;
            nextId = id + 1;
            return id;
        }
        Map<String, Map<String, Object>> table = readTable();
        if (table.isEmpty()) {
            nextId = 2;
            return 1;
        }
        int max = table.keySet().stream().mapToInt(Integer::parseInt).max().orElse(0);
        nextId = max + 2;
        return max + 1;
    }

    public record UpdateSpec(Map<String, Object> fields, Consumer<Map<String, Object>> updater, Query query) {}
}
