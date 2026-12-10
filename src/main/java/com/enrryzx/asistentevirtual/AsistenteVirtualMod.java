package com.enrryzx.asistentevirtual;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AsistenteVirtualMod implements ModInitializer {
    public static final String MOD_ID = "asistente_virtual";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Asistente Virtual inicializado.");
    }
}
