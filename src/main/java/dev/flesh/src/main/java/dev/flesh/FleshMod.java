package dev.flesh;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(FleshMod.MODID)
public class FleshMod {
    public static final String MODID = "flesh";
    public static final Logger LOGGER = LoggerFactory.getLogger(MODID);

    public FleshMod(IEventBus modEventBus) {
        LOGGER.info("Flesh mod is loading");
    }
}
