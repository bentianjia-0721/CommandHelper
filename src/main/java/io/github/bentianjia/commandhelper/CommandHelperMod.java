package io.github.bentianjia.commandhelper;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * CommandHelper Mod - Provides autocomplete suggestions for NBT/Data Component structures in commands.
 *
 * @author bentianjia
 */
public class CommandHelperMod implements ClientModInitializer {
    public static final String MOD_ID = "commandhelper";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        LOGGER.info("CommandHelper mod initialized");
    }
}
