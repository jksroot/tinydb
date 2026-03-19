package com.tinydb;

import java.util.HashMap;
import java.util.Map;

public class Document extends HashMap<String, Object> {
    private final int docId;

    public Document(Map<String, Object> map, int docId) {
        super(map);
        this.docId = docId;
    }

    public int getDocId() {
        return docId;
    }
}
