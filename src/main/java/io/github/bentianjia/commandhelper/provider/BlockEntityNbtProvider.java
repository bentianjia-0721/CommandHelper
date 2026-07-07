package io.github.bentianjia.commandhelper.provider;

import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.github.bentianjia.commandhelper.parser.SuggestionContext;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Provider for Block Entity NBT suggestions (/setblock command).
 */
public class BlockEntityNbtProvider {

    /**
     * Get suggestions for block entity NBT.
     */
    public static CompletableFuture<Suggestions> getSuggestions(SuggestionContext ctx, String input, int startPos) {
        if (ctx.expectingValue()) {
            return getValueTypeSuggestions(ctx, input, startPos);
        } else {
            return getKeySuggestions(ctx, input, startPos);
        }
    }

    /**
     * Get key suggestions for block entity NBT.
     */
    private static CompletableFuture<Suggestions> getKeySuggestions(SuggestionContext ctx, String input, int startPos) {
        List<String> keys = new ArrayList<>();

        if (ctx.targetId().isEmpty()) {
            keys.addAll(getFallbackKeys());
        } else {
            CompoundTag blockEntityNbt = getBlockEntityNBT(ctx.targetId());
            keys.addAll(blockEntityNbt.getAllKeys());

            if (keys.isEmpty()) {
                keys.addAll(getFallbackKeys());
            }
        }

        SuggestionsBuilder builder = new SuggestionsBuilder(input, startPos);
        for (String key : keys) {
            builder.suggest(key + ":");
        }

        return builder.buildFuture();
    }

    /**
     * Get value type suggestions.
     */
    private static CompletableFuture<Suggestions> getValueTypeSuggestions(SuggestionContext ctx, String input, int startPos) {
        SuggestionsBuilder builder = new SuggestionsBuilder(input, startPos);
        builder.suggest("\"");
        return builder.buildFuture();
    }

    /**
     * Get block entity NBT by creating a temporary block entity.
     */
    private static CompoundTag getBlockEntityNBT(String blockId) {
        return CacheManager.getBlockEntityNbt(blockId, () -> {
            try {
                ResourceLocation id = ResourceLocation.parse(blockId);
                // In 1.21.4, Registry.get() returns Optional<Holder.Reference<T>>
                var blockOptional = BuiltInRegistries.BLOCK.get(id);
                if (blockOptional.isEmpty()) {
                    return new CompoundTag();
                }

                // Get the actual Block from the Holder
                Block block = blockOptional.get().value();

                if (block == null) {
                    return new CompoundTag();
                }

                BlockState state = block.defaultBlockState();
                BlockPos dummyPos = BlockPos.ZERO;

                if (block instanceof EntityBlock entityBlock) {
                    BlockEntity be = entityBlock.newBlockEntity(dummyPos, state);
                    if (be != null) {
                        // Get HolderLookup.Provider from current level
                        Minecraft mc = Minecraft.getInstance();
                        if (mc.level != null) {
                            return be.saveWithoutMetadata(mc.level.registryAccess());
                        } else {
                            // Fallback: return empty NBT if no level available
                            return new CompoundTag();
                        }
                    }
                }

                return new CompoundTag();
            } catch (Exception e) {
                return new CompoundTag();
            }
        });
    }

    /**
     * Fallback keys for unknown blocks.
     */
    private static List<String> getFallbackKeys() {
        return List.of(
                "id",
                "CustomName",
                "Items",
                "Lock"
        );
    }
}
