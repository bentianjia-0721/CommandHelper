package io.github.bentianjia.commandhelper.parser;

import java.util.List;

/**
 * Context information about cursor position within a command string.
 *
 * @param commandType     the type of command being executed
 * @param keyPath         the path of nested keys at cursor position
 * @param nestingDepth    the depth of brace nesting
 * @param expectingValue  true if cursor is after a colon (expecting value)
 * @param braceStartPos   position of the opening brace
 * @param insideBraces    true if cursor is inside braces
 * @param targetId        the target entity/item/block ID
 * @param cursorPos       the cursor position
 */
public record SuggestionContext(
        CommandType commandType,
        List<String> keyPath,
        int nestingDepth,
        boolean expectingValue,
        int braceStartPos,
        boolean insideBraces,
        String targetId,
        int cursorPos
) {
    /**
     * Create a context indicating cursor is not inside braces.
     */
    public static SuggestionContext notInBraces() {
        return new SuggestionContext(
                CommandType.UNKNOWN,
                List.of(),
                0,
                false,
                -1,
                false,
                "",
                -1
        );
    }
}
