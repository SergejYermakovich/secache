package org.sermakovich;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class LRUCache<K, V> implements Cache<K, V> {
    private static final int SIZE_LIMIT = 100;
    private final Map<K, PriorityNode<K, V>> CACHE = new ConcurrentHashMap<>(SIZE_LIMIT);

    public static class PriorityNode<K, V> {
        public K key;
        public V value;

        PriorityNode<K, V> prev;
        PriorityNode<K, V> next;
    }

    @Override
    public void set(K key, V value) {
        CACHE.compute(key, (k, v) -> {
            if (v == null) {
                lruAddElement(v.value);
            }
            lruRemoveElement(v.value);


        });
    }

    @Override
    public Optional<V> get(K key) {
        PriorityNode<K, V> kvNode = CACHE.get(key);
        placePriorityToTail(kvNode);
        return Optional.ofNullable(kvNode.value);
    }

    @Override
    public int size() {
        return CACHE.size();
    }

    @Override
    public boolean isEmpty() {
        return CACHE.isEmpty();
    }

    private PriorityNode<K, V> lruRemoveElement(V kvNode) {
        return null;
    }


    private PriorityNode<K, V> lruAddElement(V kvNode) {
        return null;
    }

    private void placePriorityToTail(PriorityNode<K, V> kvNode) {

    }

}
