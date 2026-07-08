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

        // Step 1: Check if cursor is inside braces and build brace stack
        List<Integer> braceStack = new ArrayList<>();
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

            if (c == '{' || c == '[') {
                braceStack.add(i);
            } else if ((c == '}' || c == ']') && !braceStack.isEmpty()) {
                braceStack.remove(braceStack.size() - 1);
            }
        }

        if (braceStack.isEmpty()) {
            return SuggestionContext.notInBraces();
        }

        int braceStartPos = braceStack.get(braceStack.size() - 1);
        int nestingDepth = braceStack.size();

        // Step 2: Identify command type
        String commandName = extractCommandName(input);
        CommandType commandType = CommandType.fromString(commandName);

        // Step 3: Extract target ID (entity/item/block)
        String targetId = extractTargetId(input, commandType);

        // Step 4: Parse key path and determine if expecting value
        List<String> keyPath = parseKeyPath(input, braceStack);
        
        String insideBraces = input.substring(braceStartPos + 1, cursorPos);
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
     * Extract the main command name, handling /execute run.
     */
    private static String extractCommandName(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0) return "";

        String first = parts[0].replaceFirst("^/", "").toLowerCase();

        if (first.equals("execute")) {
            for (int i = 0; i < parts.length - 1; i++) {
                if (parts[i].equalsIgnoreCase("run")) {
                    return parts[i + 1].toLowerCase();
                }
            }
        }
        return first;
    }

    /**
     * Extract entity/item/block ID from command string.
     */
    private static String extractTargetId(String command, CommandType type) {
        String[] parts = command.trim().split("\\s+");
        
        int startIndex = 0;
        if (parts.length > 0 && parts[0].replaceFirst("^/", "").equalsIgnoreCase("execute")) {
            for (int i = 0; i < parts.length - 1; i++) {
                if (parts[i].equalsIgnoreCase("run")) {
                    startIndex = i + 1;
                    break;
                }
            }
        }

        return switch (type) {
            case GIVE -> {
                // /give <target> <item> [count] {
                if (parts.length >= startIndex + 3) {
                    yield parts[startIndex + 2].split("[\\{\\[]")[0].trim();
                }
                yield "";
            }
            case SUMMON -> {
                // /summon <entity> [pos] [pos] [pos] {
                if (parts.length >= startIndex + 2) {
                    yield parts[startIndex + 1].split("[\\{\\[]")[0].trim();
                }
                yield "";
            }
            case SETBLOCK -> {
                // /setblock <pos> <pos> <pos> <block> {
                if (parts.length >= startIndex + 5) {
                    yield parts[startIndex + 4].split("[\\{\\[]")[0].trim();
                }
                yield "";
            }
            default -> "";
        };
    }

    /**
     * Parse the key path from the brace stack.
     */
    private static List<String> parseKeyPath(String input, List<Integer> braceStack) {
        List<String> path = new ArrayList<>();
        for (int bracePos : braceStack) {
            String key = getKeyBeforeBrace(input, bracePos);
            if (!key.isEmpty()) {
                path.add(key);
            }
        }
        return path;
    }

    /**
     * Extract the key preceding a brace.
     * Only returns a key if there's a ':' or '=' before the brace.
     */
    private static String getKeyBeforeBrace(String input, int bracePos) {
        int pos = bracePos - 1;
        boolean foundSeparator = false;

        // Skip spaces
        while (pos >= 0 && Character.isWhitespace(input.charAt(pos))) {
            pos--;
        }

        // Check for separator
        if (pos >= 0 && (input.charAt(pos) == '=' || input.charAt(pos) == ':')) {
            foundSeparator = true;
            pos--;
        }

        if (!foundSeparator) {
            return ""; // Not a key-value pair
        }

        // Skip spaces before separator
        while (pos >= 0 && Character.isWhitespace(input.charAt(pos))) {
            pos--;
        }

        if (pos < 0) return "";

        // Read key
        int endPos = pos;
        while (pos >= 0) {
            char c = input.charAt(pos);
            if (c == ',' || c == '{' || c == '[' || Character.isWhitespace(c)) {
                break;
            }
            pos--;
        }
        
        return input.substring(pos + 1, endPos + 1).trim();
    }

    /**
     * Determine if cursor is in a position expecting a value (after a colon or equals).
     */
    private static boolean determineExpectingValue(String text) {
        String trimmed = text.trim();
        if (trimmed.isEmpty()) {
            return false;
        }

        // Check if the last non-whitespace character before cursor is a colon/equals
        int lastSeparatorPos = -1;
        int lastDelimiterPos = -1;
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

            if (c == ':' || c == '=') {
                lastSeparatorPos = i;
            } else if (c == ',' || c == '{' || c == '[') {
                lastDelimiterPos = i;
            }
        }

        // If last separator is after last delimiter, we're expecting a value
        return lastSeparatorPos > lastDelimiterPos;
    }
}
