package net.sqyd.big_caves;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import org.slf4j.Logger;

@Mod(Big_caves.MODID)
public class Big_caves  {
    public static final String MODID = "big_caves";
    private static final Logger LOGGER = LogUtils.getLogger();

    public Big_caves(IEventBus modEventBus, ModContainer modContainer)  {
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);

        NeoForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event)  {
        LOGGER.info("HEY! >:)");
    }
}
