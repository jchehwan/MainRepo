package com.murex.mks.interfaces.export.bosmxmlexport.core.shutdown.controller;

public interface Repository<K,V> {

    void put(K key, V value);
    V get(K key);
    void remove(K key);

}
