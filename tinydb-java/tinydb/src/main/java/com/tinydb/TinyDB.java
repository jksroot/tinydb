package com.tinydb;

import java.util.*;

public class TinyDB implements AutoCloseable, Iterable<Document> {
    private final Storage storage;
    private final Map<String, Table> tables = new HashMap<>();
    private boolean opened = true;

    public static final String DEFAULT_TABLE_NAME = "_default";

    public TinyDB(String path) {
        this(new JSONStorage(path));
    }

    public TinyDB(Storage storage) {
        this.storage = storage;
    }

    public Table table(String name) {
        if (tables.containsKey(name)) return tables.get(name);
        Table t = new Table(storage, name);
        tables.put(name, t);
        return t;
    }

    public Set<String> tables() {
        Map<String, Map<String, Object>> data = storage.read();
        if (data == null) return Set.of();
        return data.keySet();
    }

    public void dropTables() {
        storage.write(new HashMap<>());
        tables.clear();
    }

    public void dropTable(String name) {
        if (tables.containsKey(name)) tables.remove(name);
        Map<String, Map<String, Object>> data = storage.read();
        if (data == null) return;
        if (!data.containsKey(name)) return;
        data.remove(name);
        storage.write(data);
    }

    public Storage getStorage() {
        return storage;
    }

    @Override
    public void close() {
        opened = false;
        storage.close();
    }

    public boolean isOpened() {
        return opened;
    }

    // Delegate to default table
    public int insert(Map<String, Object> doc) {
        return table(DEFAULT_TABLE_NAME).insert(doc);
    }

    public List<Document> search(Query query) {
        return table(DEFAULT_TABLE_NAME).search(query);
    }

    public Document get(int docId) {
        return table(DEFAULT_TABLE_NAME).get(docId);
    }

    public List<Integer> update(Map<String, Object> fields, Query query) {
        return table(DEFAULT_TABLE_NAME).update(fields, query);
    }

    public List<Integer> remove(Query query) {
        return table(DEFAULT_TABLE_NAME).remove(query);
    }

    public void truncate() {
        table(DEFAULT_TABLE_NAME).truncate();
    }

    public int size() {
        return table(DEFAULT_TABLE_NAME).size();
    }

    @Override
    public Iterator<Document> iterator() {
        return table(DEFAULT_TABLE_NAME).iterator();
    }

    @Override
    public String toString() {
        return "<TinyDB tables=" + tables() + ">";
    }
}
