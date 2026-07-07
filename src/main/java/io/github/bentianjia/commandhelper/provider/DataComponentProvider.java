package io.github.bentianjia.commandhelper.provider;

import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.github.bentianjia.commandhelper.parser.SuggestionContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Provider for Data Component suggestions (1.20.5+ /give command).
 */
public class DataComponentProvider {

    /**
     * Get suggestions for data components.
     */
    public static CompletableFuture<Suggestions> getSuggestions(SuggestionContext ctx, String input, int startPos) {
        if (ctx.expectingValue()) {
            return getValueTypeSuggestions(ctx, input, startPos);
        } else {
            return getKeySuggestions(ctx, input, startPos);
        }
    }

    /**
     * Get key suggestions for data components.
     */
    private static CompletableFuture<Suggestions> getKeySuggestions(SuggestionContext ctx, String input, int startPos) {
        List<String> keys = new ArrayList<>();

        if (ctx.keyPath().isEmpty()) {
            // Top-level component keys
            keys.addAll(getAllDataComponentKeys());
        } else {
            // Nested keys within a component
            keys.addAll(getNestedComponentKeys(ctx.keyPath()));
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
     * Get value type suggestions (quotes, braces, brackets).
     */
    private static CompletableFuture<Suggestions> getValueTypeSuggestions(SuggestionContext ctx, String input, int startPos) {
        List<String> suggestions = new ArrayList<>();

        // Determine value type based on the last key in path
        String lastKey = ctx.keyPath().isEmpty() ? "" : ctx.keyPath().get(ctx.keyPath().size() - 1);
        String valueType = determineValueType(lastKey);

        // Don't suggest quotes for compound or list types
        if (!valueType.equals("{") && !valueType.equals("[")) {
            suggestions.add(valueType);
        }

        SuggestionsBuilder builder = new SuggestionsBuilder(input, startPos);
        for (String suggestion : suggestions) {
            builder.suggest(suggestion);
        }

        return builder.buildFuture();
    }

    /**
     * Get all data component keys from registry.
     */
    private static List<String> getAllDataComponentKeys() {
        List<String> keys = new ArrayList<>();

        for (DataComponentType<?> type : BuiltInRegistries.DATA_COMPONENT_TYPE) {
            ResourceLocation id = BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(type);
            if (id != null) {
                keys.add(id.toString());
            }
        }

        return keys;
    }

    /**
     * Get nested keys within a data component structure.
     */
    private static List<String> getNestedComponentKeys(List<String> keyPath) {
        if (keyPath.isEmpty()) {
            return List.of();
        }

        String parentKey = keyPath.get(0);

        // Known nested structures (hardcoded for common components)
        return switch (parentKey) {
            case "minecraft:enchantments" -> {
                if (keyPath.size() == 1) {
                    yield List.of("levels", "show_in_tooltip");
                } else if (keyPath.size() == 2 && keyPath.get(1).equals("levels")) {
                    // Enchantment IDs
                    yield getAllEnchantmentIds();
                }
                yield List.of();
            }
            case "minecraft:attribute_modifiers" -> {
                if (keyPath.size() == 1) {
                    yield List.of("modifiers", "show_in_tooltip");
                }
                yield List.of();
            }
            case "minecraft:trim" -> {
                if (keyPath.size() == 1) {
                    yield List.of("material", "pattern", "show_in_tooltip");
                }
                yield List.of();
            }
            default -> List.of();
        };
    }

    /**
     * Get all enchantment IDs from registry.
     */
    private static List<String> getAllEnchantmentIds() {
        List<String> ids = new ArrayList<>();
        // Enchantment registry access changed in 1.21.4
        // Try to get enchantments through data pack registries
        try {
            ids.add("minecraft:sharpness");
            ids.add("minecraft:protection");
            ids.add("minecraft:efficiency");
            ids.add("minecraft:unbreaking");
            ids.add("minecraft:mending");
            ids.add("minecraft:fortune");
            ids.add("minecraft:looting");
            ids.add("minecraft:silk_touch");
            ids.add("minecraft:fire_aspect");
            ids.add("minecraft:knockback");
            ids.add("minecraft:smite");
            ids.add("minecraft:bane_of_arthropods");
            ids.add("minecraft:power");
            ids.add("minecraft:punch");
            ids.add("minecraft:flame");
            ids.add("minecraft:infinity");
        } catch (Exception e) {
            // Fallback to common enchantments
        }
        return ids;
    }

    /**
     * Determine the value type symbol for a given key.
     */
    private static String determineValueType(String key) {
        if (key.isEmpty()) {
            return "\"";
        }

        // Analyze key to determine value type
        if (key.contains("custom_name") || key.contains("lore") || key.contains("material") || key.contains("pattern")) {
            return "\"";
        } else if (key.equals("levels") || key.equals("modifiers") || key.contains("trim")) {
            return "{";
        } else if (key.contains("attribute_modifiers")) {
            return "{";
        }

        return "\"";  // Default to string
    }
}
