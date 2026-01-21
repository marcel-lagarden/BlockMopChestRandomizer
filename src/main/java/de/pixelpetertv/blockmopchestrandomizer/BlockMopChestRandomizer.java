package de.pixelpetertv.blockmopchestrandomizer;

import com.mojang.brigadier.CommandDispatcher;
import de.pixelpetertv.blockmopchestrandomizer.net.Payloads;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;

public class BlockMopChestRandomizer implements ModInitializer {

    public static final String MODID = "blockmopchestrandomizer";

    @Override
    public void onInitialize() {
        Payloads.registerCommon();
        Payloads.registerServerReceivers();

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                registerCommands(dispatcher)
        );
    }

    private void registerCommands(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("randermizer")
                // Build-first: kein Permission-Check, weil hasPermissionLevel bei dir nicht existiert.
                // Später machen wir das sauber passend zu deiner Mapping-Version.
                .executes(ctx -> {
                    ServerPlayerEntity player = ctx.getSource().getPlayer();
                    if (player != null) {
                        Payloads.sendOpenMenu(player);
                    }
                    return 1;
                })
                .then(CommandManager.literal("filter")
                        .executes(ctx -> {
                            ServerPlayerEntity player = ctx.getSource().getPlayer();
                            if (player != null) {
                                Payloads.sendOpenFilterMenu(player);
                            }
                            return 1;
                        })
                )
        );
    }
}
