package ro.blazemc.multiplescoreboards.format;

import net.kyori.adventure.text.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * LRU cache of already formatted components. Static lines and repeated animation frames
 * skip the parser after the first conversion.
 */
public final class FormattingCache {

    private final int maxSize;
    private final Map<String, Component> values;

    public FormattingCache(int maxSize) {
        this.maxSize = Math.max(32, maxSize);
        this.values = new LinkedHashMap<>(256, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, Component> eldest) {
                return size() > FormattingCache.this.maxSize;
            }
        };
    }

    public synchronized Component get(String key) {
        return key == null ? null : values.get(key);
    }

    public synchronized void put(String key, Component component) {
        if (key == null || component == null) {
            return;
        }
        values.put(key, component);
    }

    public synchronized int size() {
        return values.size();
    }

    public synchronized void clear() {
        values.clear();
    }
}
