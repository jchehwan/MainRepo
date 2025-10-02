package com.murex.mks.interfaces.export.bosmxmlexport.core.shutdown.controller;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class AbstractRepository<K,V> implements Repository<K,V> {

    private Map<K, V> keyValuePairs;

    public AbstractRepository() {
        keyValuePairs = new ConcurrentHashMap<>();
    }

    @Override
    public V get(K key) {
        return keyValuePairs.get(key);
    }

    @Override
    public void put(K key, V value) {
        keyValuePairs.put(key, value);
    }

    @Override
    public void remove(K key) {
        keyValuePairs.remove(key);
    }

}
