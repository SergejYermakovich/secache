package org.sermakovich;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.locks.ReentrantLock;

public class LRUCache<K, V> implements Cache<K, V> {
    private static final int DEFAULT_SIZE_LIMIT = 100;
    private final int capacity;
    private final Map<K, PriorityNode<K, V>> cache;
    private final ReentrantLock lock = new ReentrantLock();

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
        this.cache = new HashMap<>(capacity);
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

        lock.lock();
        try {
            PriorityNode<K, V> existingNode = cache.get(key);
            if (existingNode != null) {
                existingNode.value = value;
                placePriorityToHead(existingNode);
                return;
            }

            if (cache.size() >= capacity) {
                PriorityNode<K, V> oldest = tail.prev;
                lruRemoveElement(oldest);
                cache.remove(oldest.key);
            }

            PriorityNode<K, V> newNode = new PriorityNode<>(key, value);
            lruAddToHead(newNode);
            cache.put(key, newNode);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public Optional<V> get(K key) {
        if (key == null) {
            return Optional.empty();
        }

        lock.lock();
        try {
            PriorityNode<K, V> node = cache.get(key);
            if (node == null) {
                return Optional.empty();
            }
            placePriorityToHead(node);
            return Optional.ofNullable(node.value);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public int size() {
        lock.lock();
        try {
            return cache.size();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public boolean isEmpty() {
        lock.lock();
        try {
            return cache.isEmpty();
        } finally {
            lock.unlock();
        }
    }

    private void lruRemoveElement(PriorityNode<K, V> node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
    }


    private void lruAddToHead(PriorityNode<K, V> node) {
        node.next = head.next;
        node.prev = head;
        head.next.prev = node;
        head.next = node;
    }

    private void placePriorityToHead(PriorityNode<K, V> node) {
        lruRemoveElement(node);
        lruAddToHead(node);
    }
}
