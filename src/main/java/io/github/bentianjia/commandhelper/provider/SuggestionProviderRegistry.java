package io.github.bentianjia.commandhelper.provider;

import com.mojang.brigadier.suggestion.Suggestions;
import io.github.bentianjia.commandhelper.parser.CommandType;
import io.github.bentianjia.commandhelper.parser.SuggestionContext;

import java.util.concurrent.CompletableFuture;

/**
 * Registry for dispatching suggestion requests to appropriate providers.
 */
public class SuggestionProviderRegistry {

    /**
     * Get suggestions based on command context.
     *
     * @param ctx      the suggestion context
     * @param input    the full input string
     * @param startPos the position to start suggestions from
     * @return a future containing suggestions
     */
    public static CompletableFuture<Suggestions> getSuggestions(SuggestionContext ctx, String input, int startPos) {
        if (!ctx.insideBraces()) {
            return null;
        }

        return switch (ctx.commandType()) {
            case GIVE -> DataComponentProvider.getSuggestions(ctx, input, startPos);
            case SUMMON -> EntityNbtProvider.getSuggestions(ctx, input, startPos);
            case SETBLOCK -> BlockEntityNbtProvider.getSuggestions(ctx, input, startPos);
            case TELLRAW -> null; // let vanilla handle JSON suggestions
            case DATA, UNKNOWN -> EntityNbtProvider.getSuggestions(ctx, input, startPos);
        };
    }
}
