package de.pixelpetertv.blockmopchestrandomizer.randomizer;

import de.pixelpetertv.blockmopchestrandomizer.config.RandomizerConfig;
import de.pixelpetertv.blockmopchestrandomizer.state.RandomizerState;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.loot.LootTable;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;

public final class RandomizerLogic {

    private RandomizerLogic() {}

    public static void onChestOpened(PlayerEntity player, LootableContainerBlockEntity be) {
        if (player == null || be == null) return;

        // 1.21.x: PlayerEntity hat bei dir kein getWorld(), sondern getEntityWorld()
        if (!(player.getEntityWorld() instanceof ServerWorld world)) return;

        RandomizerState state = RandomizerState.get(world);
        if (!state.isEnabled() || !state.isChestLootEnabled()) return;

        if (state.getChestMode() != RandomizerState.ChestMode.SWAP_LOOTTABLES) return;

        RandomizerConfig cfg = RandomizerConfig.get();

        // 1.21.x: getLootTable() -> RegistryKey<LootTable>
        RegistryKey<LootTable> key = be.getLootTable();
        if (key == null) return;

        Identifier original = key.getValue();
        if (original == null) return;

        if (cfg.isChestOnly() && !original.getPath().startsWith("chests/")) return;

        // Build-first: hier noch kein Swap, nur Hook ohne Crash/Compile Errors
    }
}
