package com.tinydb;

import java.util.List;

public class Example {
    public static void main(String[] args) {
        // from tinydb import TinyDB, Query
        // db = TinyDB("db.json")
        // db.insert({"name": "John", "age": 22})
        // User = Query()
        // print(db.search(User.age >= 18))

        TinyDB db = new TinyDB(new MemoryStorage());
        db.insert(java.util.Map.of("name", "John", "age", 22));

        Query User = Query.where("age");
        List<Document> results = db.search(User.ge(18));
        System.out.println(results);
    }
}
