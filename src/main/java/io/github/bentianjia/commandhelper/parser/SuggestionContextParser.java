package io.github.bentianjia.commandhelper.parser;

import java.util.*;

/**
 * Parser for analyzing command context and determining cursor position semantics.
 */
public class SuggestionContextParser {

    /**
     * Parse the command string and cursor position to determine context.
     *
     * @param input     the full command string
     * @param cursorPos the cursor position
     * @return the suggestion context
     */
    public static SuggestionContext parse(String input, int cursorPos) {
        if (input == null || input.isEmpty() || cursorPos < 0) {
            return SuggestionContext.notInBraces();
        }

        // Step 1: Check if cursor is inside braces
        Deque<Integer> braceStack = new ArrayDeque<>();
        boolean inString = false;
        char stringDelimiter = 0;

        for (int i = 0; i < cursorPos && i < input.length(); i++) {
            char c = input.charAt(i);

            // Handle string literals (skip braces inside strings)
            if ((c == '"' || c == '\'') && (i == 0 || input.charAt(i - 1) != '\\')) {
                if (!inString) {
                    inString = true;
                    stringDelimiter = c;
                } else if (c == stringDelimiter) {
                    inString = false;
                }
                continue;
            }

            if (inString) continue;

            if (c == '{') {
                braceStack.push(i);
            } else if (c == '}' && !braceStack.isEmpty()) {
                braceStack.pop();
            }
        }

        if (braceStack.isEmpty()) {
            return SuggestionContext.notInBraces();
        }

        int braceStartPos = braceStack.peek();
        int nestingDepth = braceStack.size();

        // Step 2: Identify command type
        String[] parts = input.split("\\s+");
        if (parts.length == 0) {
            return SuggestionContext.notInBraces();
        }

        String commandName = parts[0].replaceFirst("^/", "").toLowerCase();
        CommandType commandType = CommandType.fromString(commandName);

        // Step 3: Extract target ID (entity/item/block)
        String targetId = extractTargetId(input, commandType);

        // Step 4: Parse key path and determine if expecting value
        String insideBraces = input.substring(braceStartPos + 1, cursorPos);
        List<String> keyPath = parseKeyPath(insideBraces);
        boolean expectingValue = determineExpectingValue(insideBraces);

        return new SuggestionContext(
                commandType,
                keyPath,
                nestingDepth,
                expectingValue,
                braceStartPos,
                true,
                targetId,
                cursorPos
        );
    }

    /**
     * Extract entity/item/block ID from command string.
     */
    private static String extractTargetId(String command, CommandType type) {
        String[] parts = command.split("\\s+");

        return switch (type) {
            case GIVE -> {
                // /give <target> <item> [count] {
                if (parts.length >= 3) {
                    yield parts[2].split("[\\{\\[]")[0].trim();
                }
                yield "";
            }
            case SUMMON -> {
                // /summon <entity> [pos] [pos] [pos] {
                if (parts.length >= 2) {
                    yield parts[1].split("[\\{\\[]")[0].trim();
                }
                yield "";
            }
            case SETBLOCK -> {
                // /setblock <pos> <pos> <pos> <block> {
                if (parts.length >= 5) {
                    yield parts[4].split("[\\{\\[]")[0].trim();
                }
                yield "";
            }
            default -> "";
        };
    }

    /**
     * Parse the key path from the text inside braces.
     * Example: "custom_name:\"abc\",enchantments:{levels:{" -> ["enchantments", "levels"]
     */
    private static List<String> parseKeyPath(String text) {
        List<String> path = new ArrayList<>();
        StringBuilder currentKey = new StringBuilder();
        int depth = 0;
        boolean inString = false;
        char stringDelimiter = 0;

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);

            // Handle string literals
            if ((c == '"' || c == '\'') && (i == 0 || text.charAt(i - 1) != '\\')) {
                if (!inString) {
                    inString = true;
                    stringDelimiter = c;
                } else if (c == stringDelimiter) {
                    inString = false;
                }
                continue;
            }

            if (inString) continue;

            if (c == '{') {
                // Found a nested brace - save current key if exists
                String key = currentKey.toString().replaceAll(":.*", "").trim();
                if (!key.isEmpty()) {
                    path.add(key);
                }
                currentKey.setLength(0);
                depth++;
            } else if (c == '}') {
                depth--;
                currentKey.setLength(0);
            } else if (c == ',' && depth == 0) {
                // Reset for next key-value pair
                currentKey.setLength(0);
            } else if (depth == 0) {
                currentKey.append(c);
            }
        }

        return path;
    }

    /**
     * Determine if cursor is in a position expecting a value (after a colon).
     */
    private static boolean determineExpectingValue(String text) {
        String trimmed = text.trim();
        if (trimmed.isEmpty()) {
            return false;
        }

        // Check if the last non-whitespace character before cursor is a colon
        int lastColonPos = -1;
        int lastCommaOrBracePos = -1;
        boolean inString = false;
        char stringDelimiter = 0;

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);

            if ((c == '"' || c == '\'') && (i == 0 || text.charAt(i - 1) != '\\')) {
                if (!inString) {
                    inString = true;
                    stringDelimiter = c;
                } else if (c == stringDelimiter) {
                    inString = false;
                }
                continue;
            }

            if (inString) continue;

            if (c == ':') {
                lastColonPos = i;
            } else if (c == ',' || c == '{' || c == '[') {
                lastCommaOrBracePos = i;
            }
        }

        // If last colon is after last comma/brace, we're expecting a value
        return lastColonPos > lastCommaOrBracePos;
    }
}
