package io.github.bentianjia.commandhelper.provider;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.nbt.CompoundTag;

/**
 * Cache manager for storing NBT structures and component data to improve performance.
 */
public class CacheManager {
    private static final Map<String, CompoundTag> entityNbtCache = new ConcurrentHashMap<>();
    private static final Map<String, CompoundTag> blockEntityNbtCache = new ConcurrentHashMap<>();
    private static final int MAX_CACHE_SIZE = 100;

    /**
     * Get cached entity NBT or compute if absent.
     */
    public static CompoundTag getEntityNbt(String entityId, java.util.function.Supplier<CompoundTag> supplier) {
        return entityNbtCache.computeIfAbsent(entityId, k -> {
            if (entityNbtCache.size() >= MAX_CACHE_SIZE) {
                // Simple eviction: clear oldest entries
                entityNbtCache.clear();
            }
            return supplier.get();
        });
    }

    /**
     * Get cached block entity NBT or compute if absent.
     */
    public static CompoundTag getBlockEntityNbt(String blockId, java.util.function.Supplier<CompoundTag> supplier) {
        return blockEntityNbtCache.computeIfAbsent(blockId, k -> {
            if (blockEntityNbtCache.size() >= MAX_CACHE_SIZE) {
                blockEntityNbtCache.clear();
            }
            return supplier.get();
        });
    }

    /**
     * Clear all caches.
     */
    public static void clearAll() {
        entityNbtCache.clear();
        blockEntityNbtCache.clear();
    }
}
