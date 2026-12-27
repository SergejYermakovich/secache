package org.sermakovich;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class LRUCacheTest {

    @Test
    void baseTest() {
        Cache<Integer, String> cache = new LRUCache<>(3);
        cache.set(1, "one");
        cache.set(2, "two");
        cache.set(3, "three");
        cache.set(1, "one");
        cache.set(1, "one");


        assertThat(cache.get(1).equals("one"));
        assertThat(!cache.get(2).isPresent());
        assertThat(!cache.get(3).isPresent());
    }
}
