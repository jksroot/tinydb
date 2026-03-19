package com.tinydb;

/**
 * Convenience exports mirroring tinydb.__init__
 */
public final class TinyDBModule {
    private TinyDBModule() {}

    public static final String VERSION = TinyDBVersion.VERSION;

    public static Query where(String key) {
        return Query.where(key);
    }
}
