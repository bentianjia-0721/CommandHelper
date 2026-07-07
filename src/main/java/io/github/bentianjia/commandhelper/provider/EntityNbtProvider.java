package io.github.bentianjia.commandhelper.provider;

import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.github.bentianjia.commandhelper.parser.SuggestionContext;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Provider for Entity NBT suggestions (/summon command).
 */
public class EntityNbtProvider {

    /**
     * Get suggestions for entity NBT.
     */
    public static CompletableFuture<Suggestions> getSuggestions(SuggestionContext ctx, String input, int startPos) {
        if (ctx.expectingValue()) {
            return getValueTypeSuggestions(ctx, input, startPos);
        } else {
            return getKeySuggestions(ctx, input, startPos);
        }
    }

    /**
     * Get key suggestions for entity NBT.
     */
    private static CompletableFuture<Suggestions> getKeySuggestions(SuggestionContext ctx, String input, int startPos) {
        List<String> keys = new ArrayList<>();

        if (ctx.targetId().isEmpty()) {
            keys.addAll(getFallbackKeys());
        } else {
            CompoundTag entityNbt = getEntityNBT(ctx.targetId());
            keys.addAll(getNbtKeysAtPath(entityNbt, ctx.keyPath()));

            if (keys.isEmpty()) {
                keys.addAll(getFallbackKeys());
            }
        }

        // Get the partial input being typed for filtering
        String partial = getPartialKey(input, startPos);

        SuggestionsBuilder builder = new SuggestionsBuilder(input, startPos);
        for (String key : keys) {
            // Only suggest keys that start with the partial input (case-insensitive)
            if (partial.isEmpty() || key.toLowerCase().startsWith(partial.toLowerCase())) {
                builder.suggest(key + ":");
            }
        }

        return builder.buildFuture();
    }

    /**
     * Get the partial key being typed at the cursor position.
     */
    private static String getPartialKey(String input, int startPos) {
        if (startPos >= input.length()) {
            return "";
        }

        StringBuilder partial = new StringBuilder();
        for (int i = startPos; i < input.length(); i++) {
            char c = input.charAt(i);
            if (c == ':' || c == ',' || c == '}' || c == ' ' || c == '[' || c == '{') {
                break;
            }
            partial.append(c);
        }
        return partial.toString();
    }

    /**
     * Get value type suggestions based on NBT tag type.
     */
    private static CompletableFuture<Suggestions> getValueTypeSuggestions(SuggestionContext ctx, String input, int startPos) {
        List<String> suggestions = new ArrayList<>();

        if (!ctx.targetId().isEmpty() && !ctx.keyPath().isEmpty()) {
            CompoundTag entityNbt = getEntityNBT(ctx.targetId());
            Tag tag = getTagAtPath(entityNbt, ctx.keyPath());

            if (tag != null) {
                String valueType = determineValueType(tag);
                // Don't suggest quotes for compound or list types
                if (!valueType.equals("{") && !valueType.equals("[")) {
                    suggestions.add(valueType);
                }
            }
        }

        // Default: don't suggest anything for values, let user type freely
        // Only suggest if we know it's a string type
        if (suggestions.isEmpty()) {
            // Don't suggest quote by default - only when we know it's a string
        }

        SuggestionsBuilder builder = new SuggestionsBuilder(input, startPos);
        for (String suggestion : suggestions) {
            builder.suggest(suggestion);
        }

        return builder.buildFuture();
    }

    /**
     * Get entity NBT by creating a temporary entity instance.
     */
    private static CompoundTag getEntityNBT(String entityId) {
        return CacheManager.getEntityNbt(entityId, () -> {
            try {
                ResourceLocation id = ResourceLocation.parse(entityId);
                // In 1.21.4, Registry.get() returns Optional<Holder.Reference<T>>
                var entityTypeOptional = BuiltInRegistries.ENTITY_TYPE.get(id);
                if (entityTypeOptional.isEmpty()) {
                    return new CompoundTag();
                }

                // Get the actual EntityType from the Holder
                EntityType<?> entityType = entityTypeOptional.get().value();

                if (entityType == null) {
                    return new CompoundTag();
                }

                // Get client level
                Minecraft mc = Minecraft.getInstance();
                Level level = mc.level;

                if (level == null) {
                    return new CompoundTag();
                }

                // Create temporary entity with EntitySpawnReason (1.21.4 API)
                Entity entity = entityType.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);

                if (entity == null) {
                    return new CompoundTag();
                }

                // Serialize to NBT
                CompoundTag nbt = new CompoundTag();
                entity.saveWithoutId(nbt);

                return nbt;
            } catch (Exception e) {
                return new CompoundTag();
            }
        });
    }

    /**
     * Get NBT keys at a specific path.
     */
    private static List<String> getNbtKeysAtPath(CompoundTag rootNbt, List<String> keyPath) {
        Tag current = rootNbt;

        for (String key : keyPath) {
            if (current instanceof CompoundTag compound) {
                current = compound.get(key);
            } else if (current instanceof ListTag list) {
                try {
                    int index = Integer.parseInt(key);
                    if (index >= 0 && index < list.size()) {
                        current = list.get(index);
                    } else {
                        return List.of();
                    }
                } catch (NumberFormatException e) {
                    return List.of();
                }
            } else {
                return List.of();
            }

            if (current == null) {
                return List.of();
            }
        }

        if (current instanceof CompoundTag compound) {
            return new ArrayList<>(compound.getAllKeys());
        } else if (current instanceof ListTag list) {
            List<String> indices = new ArrayList<>();
            for (int i = 0; i < list.size(); i++) {
                indices.add(String.valueOf(i));
            }
            return indices;
        }

        return List.of();
    }

    /**
     * Get the tag at a specific path.
     */
    private static Tag getTagAtPath(CompoundTag rootNbt, List<String> keyPath) {
        if (keyPath.isEmpty()) {
            return rootNbt;
        }

        Tag current = rootNbt;

        for (String key : keyPath) {
            if (current instanceof CompoundTag compound) {
                current = compound.get(key);
            } else if (current instanceof ListTag list) {
                try {
                    int index = Integer.parseInt(key);
                    if (index >= 0 && index < list.size()) {
                        current = list.get(index);
                    } else {
                        return null;
                    }
                } catch (NumberFormatException e) {
                    return null;
                }
            } else {
                return null;
            }

            if (current == null) {
                return null;
            }
        }

        return current;
    }

    /**
     * Determine value type symbol based on tag type.
     */
    private static String determineValueType(Tag tag) {
        if (tag instanceof CompoundTag) {
            return "{";
        } else if (tag instanceof ListTag) {
            return "[";
        } else if (tag instanceof StringTag) {
            return "\"";
        } else if (tag instanceof NumericTag) {
            return "";
        }
        return "\"";
    }

    /**
     * Fallback keys for unknown entities.
     */
    private static List<String> getFallbackKeys() {
        return List.of(
                "CustomName",
                "CustomNameVisible",
                "NoAI",
                "Silent",
                "Invulnerable",
                "Tags",
                "Passengers",
                "Glowing",
                "Pos",
                "Motion",
                "Rotation"
        );
    }
}
