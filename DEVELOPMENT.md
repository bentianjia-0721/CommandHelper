# CommandHelper Development Notes

## Build Instructions

### Prerequisites
- Java 21 or higher
- Gradle (included via wrapper)

### Build Commands
```bash
# Build the mod
./gradlew build

# Run development client
./gradlew runClient

# Clean build artifacts
./gradlew clean
```

### Output
The compiled mod JAR will be located at:
```
build/libs/commandhelper-1.0.0.jar
```

## Development Notes

### Code Structure
- `CommandHelperMod.java` - Main mod initialization
- `parser/` - Command parsing and context analysis
- `provider/` - Suggestion providers for different command types
- `mixin/` - Mixin to intercept vanilla command suggestions

### Testing Checklist
- [ ] Basic key suggestions in `/give @p diamond{`
- [ ] Value type suggestions after colon
- [ ] Recursive nested suggestions
- [ ] Entity NBT suggestions in `/summon`
- [ ] Block entity NBT in `/setblock`
- [ ] Fallback behavior for invalid entities/blocks
- [ ] Data component format correctness (1.20.5+)

### Known Limitations
- Client-side only (server console not supported)
- Some deeply nested data component structures may require hardcoded mappings
- Performance may degrade with very large NBT structures (mitigated by caching)

## Version History

### 1.0.0
- Initial release
- Support for /give, /summon, /setblock commands
- Dynamic NBT and Data Component suggestions
- Recursive nesting support
