package org.sermakovich;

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
        if (key == null) {
            throw new IllegalArgumentException("Key cannot be null");
        }

        PriorityNode<K, V> existingNode = CACHE.get(key);
        if (existingNode != null) {
            existingNode.value = value;
            placePriorityToTail(existingNode);
            return;
        }

        if (CACHE.size() >= capacity) {
            PriorityNode<K, V> oldest = head.next;
            lruRemoveElement(oldest);
            CACHE.remove(oldest.key);
        }

        PriorityNode<K, V> newNode = new PriorityNode<>(key, value);
        lruAddToTail(newNode);
        CACHE.put(key, newNode);

    }

    @Override
    public Optional<V> get(K key) {
        if (key == null) {
            return Optional.empty();
        }


        PriorityNode<K, V> node = CACHE.get(key);
        if (node == null) {
            return Optional.empty();
        }
        placePriorityToTail(node);
        return Optional.ofNullable(node.value);
    }


    @Override
    public int size() {
        return CACHE.size();
    }

    @Override
    public boolean isEmpty() {
        return CACHE.isEmpty();
    }

    private void lruRemoveElement(PriorityNode<K, V> node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
    }

    private void lruAddToTail(PriorityNode<K, V> node) {
        node.prev = tail.prev;
        node.next = tail;
        tail.prev.next = node;
        tail.prev = node;
    }

    private void placePriorityToTail(PriorityNode<K, V> node) {
        lruRemoveElement(node);
        lruAddToTail(node);
    }

}
