package io.github.bentianjia.commandhelper.parser;

/**
 * Enumeration of supported command types for autocomplete.
 */
public enum CommandType {
    GIVE,
    SUMMON,
    SETBLOCK,
    DATA,
    UNKNOWN;

    /**
     * Parse command type from command name string.
     *
     * @param commandName the command name (without leading slash)
     * @return the corresponding CommandType
     */
    public static CommandType fromString(String commandName) {
        return switch (commandName.toLowerCase()) {
            case "give", "item" -> GIVE;
            case "summon" -> SUMMON;
            case "setblock" -> SETBLOCK;
            case "data" -> DATA;
            default -> UNKNOWN;
        };
    }
}
