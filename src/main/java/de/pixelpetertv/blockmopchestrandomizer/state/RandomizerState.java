package de.pixelpetertv.blockmopchestrandomizer.state;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Build-safe State (ohne PersistentState/NBT), damit dein Projekt erstmal wieder sauber kompiliert.
 * Persistenz bauen wir danach korrekt ein.
 */
public final class RandomizerState {

    public enum ChestMode {
        RANDOM_ITEMS,
        SWAP_LOOTTABLES
    }

    private static final WeakHashMap<MinecraftServer, RandomizerState> BY_SERVER = new WeakHashMap<>();

    public static RandomizerState get(ServerWorld world) {
        MinecraftServer server = world.getServer();
        return BY_SERVER.computeIfAbsent(server, s -> new RandomizerState());
    }

    private boolean enabled = true;
    private boolean blockDropsEnabled = true;
    private boolean mobDropsEnabled = true;
    private boolean chestLootEnabled = true;
    private ChestMode chestMode = ChestMode.RANDOM_ITEMS;

    // Mappings (in-memory)
    private final Map<Identifier, Identifier> itemMap = new HashMap<>();
    private final Map<Identifier, Identifier> lootTableMap = new HashMap<>();

    // ----------------- getters -----------------
    public boolean isEnabled() { return enabled; }
    public boolean isBlockDropsEnabled() { return blockDropsEnabled; }
    public boolean isMobDropsEnabled() { return mobDropsEnabled; }
    public boolean isChestLootEnabled() { return chestLootEnabled; }
    public ChestMode getChestMode() { return chestMode; }

    public Map<Identifier, Identifier> getItemMap() { return itemMap; }
    public Map<Identifier, Identifier> getLootTableMap() { return lootTableMap; }

    // ----------------- setters -----------------
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public void setBlockDrops(boolean v) { this.blockDropsEnabled = v; }
    public void setMobDrops(boolean v) { this.mobDropsEnabled = v; }
    public void setChestLoot(boolean v) { this.chestLootEnabled = v; }
    public void setChestMode(ChestMode mode) { this.chestMode = mode == null ? ChestMode.RANDOM_ITEMS : mode; }

    // ----------------- actions -----------------
    public void resetMappings() {
        itemMap.clear();
        lootTableMap.clear();
    }
}
