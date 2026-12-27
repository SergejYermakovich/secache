package org.sermakovich;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class LRUCache<K, V> implements Cache<K, V> {
    private static final int DEFAULT_SIZE_LIMIT = 100;
    private final int capacity;
    private final Map<K, PriorityNode<K, V>> CACHE;


    private final PriorityNode<K, V> head;
    private final PriorityNode<K, V> tail;

    public LRUCache() {
        this(DEFAULT_SIZE_LIMIT);
    }

    public LRUCache(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than 0");
        }
        this.capacity = capacity;
        this.CACHE = new ConcurrentHashMap<>(capacity);
        this.head = new PriorityNode<>(null, null);
        this.tail = new PriorityNode<>(null, null);
        this.head.next = this.tail;
        this.tail.prev = this.head;
    }
    public static class PriorityNode<K, V> {
        public K key;
        public V value;

        PriorityNode<K, V> prev;
        PriorityNode<K, V> next;

        public PriorityNode(K key, V value) {
            this.key = key;
            this.value = value;
        }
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
