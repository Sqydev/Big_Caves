package net.sqyd.big_caves.client;

import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class ClientDeepSky {
    private static volatile boolean deep;

    public static void init() {
        NeoForge.EVENT_BUS.addListener(ViewportEvent.ComputeFogColor.class, ClientDeepSky::onComputeFogColor);
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, ClientDeepSky::onLoggingOut);
    }

    public static void set(boolean deep) {
        ClientDeepSky.deep = deep;
    }

    public static boolean isDeep() {
        return deep;
    }

    private static void onComputeFogColor(ViewportEvent.ComputeFogColor event) {
        if(deep) {
            event.setRed(0.0F);
            event.setGreen(0.0F);
            event.setBlue(0.0F);
        }
    }

    private static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        deep = false;
    }
}
