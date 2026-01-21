package de.pixelpetertv.blockmopchestrandomizer.client;

import de.pixelpetertv.blockmopchestrandomizer.net.Payloads;
import de.pixelpetertv.blockmopchestrandomizer.screen.RandomizerScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class BlockMopChestRandomizerClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        // S2C: Menü öffnen
        ClientPlayNetworking.registerGlobalReceiver(Payloads.OpenMenuS2C.ID, (payload, context) -> {
            context.client().execute(() -> {
                context.client().setScreen(new RandomizerScreen(payload.state(), payload.config()));
            });
        });

        // (Optional, falls du das Filter-Menü schon sendest)
        ClientPlayNetworking.registerGlobalReceiver(Payloads.OpenFilterMenuS2C.ID, (payload, context) -> {
            context.client().execute(() -> {
                // TODO: Wenn du später ein eigenes Filter-GUI machst, hier öffnen.
                // context.client().setScreen(new RandomizerFilterScreen(payload.config()));
            });
        });
    }
}
