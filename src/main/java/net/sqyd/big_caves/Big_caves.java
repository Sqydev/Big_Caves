package net.sqyd.big_caves;

import com.mojang.logging.LogUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.sqyd.big_caves.client.ClientDeepSky;
import net.sqyd.big_caves.net.DeepSkyStatePayload;
import org.slf4j.Logger;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mod(Big_caves.MODID)
public class Big_caves  {
    public static final String MODID = "big_caves";
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Map<UUID, Boolean> DEEP_SKY_STATES = new HashMap<>();

    public Big_caves(IEventBus modEventBus, ModContainer modContainer)  {
<<<<<<< HEAD
=======
        if(Config.BASAL_OPTS_THINGS.get()) {
            int terrainThreads = Math.max(2, Math.min(4, Runtime.getRuntime().availableProcessors() / 4));
            setIfAbsent("basal.terrainthreads", Integer.toString(terrainThreads));
            setIfAbsent("basal.rescanticks", "10");
            setIfAbsent("basal.nodeepsprings", "true");
            setIfAbsent("basal.noboundaryfluids", "true");
            setIfAbsent("basal.nowake", "true");
            if (Runtime.getRuntime().maxMemory() >= 6L * 1024L * 1024L * 1024L) {
                setIfAbsent("basal.nbrcache", "8192");
            }
        }

        if(FMLLoader.getDist().isClient()) {
            ClientDeepSky.init();
        }

        modEventBus.addListener(Big_caves::registerPayloads);
>>>>>>> 8b8f7a1 (Custom skybox, opts, config, and all!)
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);

        NeoForge.EVENT_BUS.register(this);
    }

<<<<<<< HEAD
=======
    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        if (!Config.REQUIRE_ON_CLIENT.get()) {
            event.registrar("1").optional().playToClient(
                    DeepSkyStatePayload.TYPE,
                    DeepSkyStatePayload.STREAM_CODEC,
                    (payload, context) -> {
                        if (FMLLoader.getDist().isClient()) {
                            ClientDeepSky.set(payload.deep());
                        }
                    }
            );
        }
        else {
            event.registrar("1").playToClient(
                    DeepSkyStatePayload.TYPE,
                    DeepSkyStatePayload.STREAM_CODEC,
                    (payload, context) -> {
                        if (FMLLoader.getDist().isClient()) {
                            ClientDeepSky.set(payload.deep());
                        }
                    }
            );
        }
    }

    private static void setIfAbsent(String key, String value) {
        if(System.getProperty(key) == null) {
            System.setProperty(key, value);
        }
    }

    private static void syncDeepSky(ServerPlayer player) {
        boolean deep = player.getY() < Config.BOOST_START_Y.get();
        Boolean previous = DEEP_SKY_STATES.put(player.getUUID(), deep);
        if((previous == null || previous != deep) && player.connection.hasChannel(DeepSkyStatePayload.TYPE)) {
            PacketDistributor.sendToPlayer(player, new DeepSkyStatePayload(deep));
        }
    }

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        ServerPlayer player = (ServerPlayer) event.getEntity();

        MinecraftServer server = player.getServer();
        if(server != null) {
            server.execute(() -> {
                if(player.isAlive() && player.connection != null) {
                    syncDeepSky(player);
                }
            });
        }
    }

    @SubscribeEvent
    public void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        DEEP_SKY_STATES.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        for(Player player : server.getPlayerList().getPlayers()) {
            syncDeepSky((ServerPlayer)player);
        }
    }

    @SubscribeEvent
    public void onServerStopped(ServerStoppedEvent event) {
        DEEP_SKY_STATES.clear();
    }

>>>>>>> 8b8f7a1 (Custom skybox, opts, config, and all!)
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event)  {
        LOGGER.info("HEY! >:)");
    }
}