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

    // Track the last input to detect when user selects a suggestion
    private String lastInput = "";
    private int lastCursorPos = 0;

    /**
     * Intercept the updateCommandInfo method to provide custom suggestions for braces.
     */
    @Inject(method = "updateCommandInfo", at = @At("TAIL"))
    private void onUpdateCommandInfo(CallbackInfo ci) {
        String inputText = this.input.getValue();
        int cursorPos = this.input.getCursorPosition();

        // Parse the context
        SuggestionContext ctx = SuggestionContextParser.parse(inputText, cursorPos);

        if (ctx.insideBraces()) {
            // Check if user just selected a completion (text changed but cursor only moved forward)
            boolean justSelectedCompletion = detectCompletionSelection(inputText, cursorPos);

            // Calculate the start position for suggestions
            int startPos = calculateSuggestionStartPos(inputText, cursorPos, ctx);

            // Generate custom suggestions
            CompletableFuture<Suggestions> customSuggestions =
                    SuggestionProviderRegistry.getSuggestions(ctx, inputText, startPos);

            // Apply custom suggestions if provided
            if (customSuggestions != null) {
                this.pendingSuggestions = customSuggestions;

                // If user just selected a completion, auto-trigger suggestions after a brief delay
                if (justSelectedCompletion) {
                    customSuggestions.thenRun(() -> {
                        // Small delay to let Minecraft process the selection
                        try {
                            Thread.sleep(10);
                        } catch (InterruptedException e) {
                            // Ignore
                        }
                        this.showSuggestions(false);
                    });
                } else {
                    customSuggestions.thenRun(() -> this.showSuggestions(false));
                }
            }

            // Update tracking
            lastInput = inputText;
            lastCursorPos = cursorPos;
        } else {
            // Update tracking even when not in braces
            lastInput = inputText;
            lastCursorPos = cursorPos;
        }
    }

    /**
     * Detect if the user just selected a completion suggestion.
     * This happens when:
     * 1. The input text changed (not just cursor movement)
     * 2. The new text is longer than the old text
     * 3. The cursor moved forward
     */
    private boolean detectCompletionSelection(String currentInput, int currentCursorPos) {
        if (lastInput.isEmpty()) {
            return false;
        }

        // Input text changed and got longer
        boolean textIncreased = currentInput.length() > lastInput.length();

        // Cursor moved forward
        boolean cursorMovedForward = currentCursorPos > lastCursorPos;

        // The new text starts with the old text (suggestion was appended)
        boolean isAppend = currentInput.startsWith(lastInput.substring(0, Math.min(lastInput.length(), lastCursorPos)));

        return textIncreased && cursorMovedForward && isAppend;
    }

    /**
     * Calculate the position where suggestions should start.
     * This determines what text the user has already typed, so Minecraft can filter suggestions.
     */
    private int calculateSuggestionStartPos(String input, int cursorPos, SuggestionContext ctx) {
        // Find the start of the current token by looking backwards from cursor
        int pos = cursorPos - 1;

        // Skip backwards until we hit a delimiter
        while (pos >= 0) {
            char c = input.charAt(pos);
            // Delimiters that mark the start of a new token
            if (c == '{' || c == ',' || c == ':' || c == '[' || c == '=' || Character.isWhitespace(c)) {
                // Return the position after the delimiter
                return pos + 1;
            }
            pos--;
        }

        // Fallback: start of the braces
        return ctx.braceStartPos() + 1;
    }
}
