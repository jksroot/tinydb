package com.tinydb;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.*;
import java.nio.file.*;
import java.util.Map;

public class JSONStorage implements Storage {
    private final String path;
    private final ObjectMapper mapper;

    public JSONStorage(String path) {
        this.path = path;
        this.mapper = new ObjectMapper();
        try {
            Path p = Paths.get(path);
            if (!Files.exists(p)) {
                Files.createDirectories(p.getParent() != null ? p.getParent() : Paths.get("."));
                Files.createFile(p);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Map<String, Map<String, Object>> read() {
        try {
            File file = new File(path);
            if (!file.exists() || file.length() == 0) {
                return null;
            }
            return mapper.readValue(file, new TypeReference<>() {});
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void write(Map<String, Map<String, Object>> data) {
        try {
            mapper.writeValue(new File(path), data);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
