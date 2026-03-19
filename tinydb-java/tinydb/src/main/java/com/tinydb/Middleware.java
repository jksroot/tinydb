package com.tinydb;

public class Middleware implements Storage {
    private final StorageFactory storageFactory;
    protected Storage storage;

    public interface StorageFactory {
        Storage create(Object... args);
    }

    public Middleware(StorageFactory storageFactory) {
        this.storageFactory = storageFactory;
    }

    public Middleware call(Object... args) {
        this.storage = storageFactory.create(args);
        return this;
    }

    @Override
    public java.util.Map<String, java.util.Map<String, Object>> read() {
        return storage.read();
    }

    @Override
    public void write(java.util.Map<String, java.util.Map<String, Object>> data) {
        storage.write(data);
    }

    @Override
    public void close() {
        storage.close();
    }
}
