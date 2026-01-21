package de.pixelpetertv.blockmopchestrandomizer.config;

import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Build-safe Config (in-memory). Save() ist erstmal "no-op", damit alles kompiliert.
 * Persistenz (JSON/Config-Datei) machen wir danach sauber.
 */
public final class RandomizerConfig {

    public enum FilterMode {
        WHITELIST,
        BLACKLIST
    }

    private static final RandomizerConfig INSTANCE = new RandomizerConfig();

    public static RandomizerConfig get() {
        return INSTANCE;
    }

    public static void save() {
        // Build-first: später persistieren wir das richtig (JSON Datei).
    }

    // Filter-Settings
    private FilterMode itemFilterMode = FilterMode.BLACKLIST;
    private final Set<String> itemFilter = new HashSet<>();

    private FilterMode lootTableFilterMode = FilterMode.BLACKLIST;
    private final Set<String> lootTableFilter = new HashSet<>();

    // Chest Swap Option: nur "chests/*"
    private boolean chestOnly = false;

    // ---------------- getters ----------------
    public FilterMode getItemFilterMode() { return itemFilterMode; }
    public Set<String> getItemFilter() { return itemFilter; }

    public FilterMode getLootTableFilterMode() { return lootTableFilterMode; }
    public Set<String> getLootTableFilter() { return lootTableFilter; }

    public boolean isChestOnly() { return chestOnly; }

    // ---------------- setters ----------------
    public void setItemMode(FilterMode mode) {
        this.itemFilterMode = (mode == null ? FilterMode.BLACKLIST : mode);
    }

    public void setItemFilter(List<String> list) {
        itemFilter.clear();
        if (list != null) itemFilter.addAll(list);
    }

    public void setLootMode(FilterMode mode) {
        this.lootTableFilterMode = (mode == null ? FilterMode.BLACKLIST : mode);
    }

    public void setLootFilter(List<String> list) {
        lootTableFilter.clear();
        if (list != null) lootTableFilter.addAll(list);
    }

    public void setChestOnly(boolean chestOnly) {
        this.chestOnly = chestOnly;
    }

    // -------------- helpers (für Logic) --------------
    public boolean isItemAllowed(Identifier id) {
        if (id == null) return false;
        String s = id.toString();
        boolean contains = itemFilter.contains(s);

        return switch (itemFilterMode) {
            case WHITELIST -> contains;
            case BLACKLIST -> !contains;
        };
    }

    public boolean isLootTableAllowed(Identifier id) {
        if (id == null) return false;
        String s = id.toString();
        boolean contains = lootTableFilter.contains(s);

        return switch (lootTableFilterMode) {
            case WHITELIST -> contains;
            case BLACKLIST -> !contains;
        };
    }

    // Convenience für Screens / Snapshots
    public List<String> itemFilterList() { return new ArrayList<>(itemFilter); }
    public List<String> lootFilterList() { return new ArrayList<>(lootTableFilter); }
}
