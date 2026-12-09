package interpreter.model.adt;

import interpreter.exceptions.ADTException;

import java.util.HashMap;
import java.util.Map;

public class MyDictionary<K, V> implements IDictionary<K, V> {
    private final Map<K, V> dict = new HashMap<>();

    @Override
    public synchronized boolean isDefined(K key) {
        return dict.containsKey(key);
    }

    @Override
    public synchronized V lookup(K key) throws ADTException {
        if (!isDefined(key)) {
            throw new ADTException("Key '" + key + "' is not defined in the dictionary.");
        }
        return dict.get(key);
    }

    @Override
    public synchronized void put(K key, V value) {
        dict.put(key, value);
    }

    @Override
    public synchronized void update(K key, V value) throws ADTException {
        if (!isDefined(key)) {
            throw new ADTException("Cannot update. Key '" + key + "' is not defined.");
        }
        dict.put(key, value);
    }

    @Override
    public synchronized void remove(K key) throws ADTException {
        if (!isDefined(key)) {
            throw new ADTException("Cannot remove. Key '" + key + "' is not defined.");
        }
        dict.remove(key);
    }

    @Override
    public synchronized Map<K, V> toMap() {
        return Map.copyOf(dict);
    }

    @Override
    public synchronized IDictionary<K, V> copy() {
        MyDictionary<K, V> result = new MyDictionary<>();
        result.dict.putAll(dict);
        return result;
    }

    @Override
    public synchronized String toString() {
        return dict.toString();
    }
}