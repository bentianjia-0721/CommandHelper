package io.github.bentianjia.commandhelper.mixin;

import com.mojang.brigadier.suggestion.Suggestions;
import io.github.bentianjia.commandhelper.parser.SuggestionContext;
import io.github.bentianjia.commandhelper.parser.SuggestionContextParser;
import io.github.bentianjia.commandhelper.provider.SuggestionProviderRegistry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.concurrent.CompletableFuture;

/**
 * Mixin to intercept command suggestions and provide custom NBT/Data Component autocomplete.
 */
@Environment(EnvType.CLIENT)
@Mixin(CommandSuggestions.class)
public class CommandSuggestorMixin {

    @Shadow
    @Final
    EditBox input;

    @Shadow
    CompletableFuture<Suggestions> pendingSuggestions;

    @Shadow
    private void showSuggestions(boolean narrateFirstSuggestion) {}

    /**
     * Intercept the updateCommandInfo method to provide custom suggestions for braces.
     */
    @Inject(method = "updateCommandInfo", at = @At("HEAD"), cancellable = true)
    private void onUpdateCommandInfo(CallbackInfo ci) {
        String inputText = this.input.getValue();
        int cursorPos = this.input.getCursorPosition();

        // Parse the context
        SuggestionContext ctx = SuggestionContextParser.parse(inputText, cursorPos);

        if (ctx.insideBraces()) {
            // Calculate the start position for suggestions
            int startPos = calculateSuggestionStartPos(inputText, cursorPos, ctx);

            // Generate custom suggestions
            CompletableFuture<Suggestions> customSuggestions =
                    SuggestionProviderRegistry.getSuggestions(ctx, inputText, startPos);

            // Apply custom suggestions
            this.pendingSuggestions = customSuggestions;
            customSuggestions.thenRun(() -> this.showSuggestions(false));

            // Cancel original vanilla logic
            ci.cancel();
        }
    }

    /**
     * Calculate the position where suggestions should start.
     */
    private int calculateSuggestionStartPos(String input, int cursorPos, SuggestionContext ctx) {
        // Find the start of the current token
        int pos = cursorPos - 1;

        while (pos >= 0) {
            char c = input.charAt(pos);
            if (c == '{' || c == ',' || c == ':' || c == '[') {
                return pos + 1;
            }
            pos--;
        }

        return ctx.braceStartPos() + 1;
    }
}
