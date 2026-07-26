package net.gosmp.sync;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GoSmpSync implements ClientModInitializer {

    public static final Logger LOGGER = LoggerFactory.getLogger("gosmp-sync");

    @Override
    public void onInitializeClient() {
        LOGGER.info("[GoSMP Sync] Initializing v1.0.2");
        ModpackSyncer.syncOnStartup();

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) ->
            ScreenEvents.afterExtract(screen).register(
                (s, g, mouseX, mouseY, tickDelta) ->
                    SyncOverlay.render(g, s.width, s.height)
            )
        );

        LOGGER.info("[GoSMP Sync] Init done");
    }
}
