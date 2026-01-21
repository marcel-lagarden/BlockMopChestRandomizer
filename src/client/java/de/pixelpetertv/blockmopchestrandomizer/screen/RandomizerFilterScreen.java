package de.pixelpetertv.blockmopchestrandomizer.client.screen;

import de.pixelpetertv.blockmopchestrandomizer.config.RandomizerConfig;
import de.pixelpetertv.blockmopchestrandomizer.config.RandomizerConfig.FilterMode;
import de.pixelpetertv.blockmopchestrandomizer.net.Payloads;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/**
 * /randomizer filter
 * - Tab: Items / LootTables
 * - Mode: OFF / WHITELIST / BLACKLIST
 * - Add/Remove/Clear per Textfeld
 * - LootTables: zusätzl. "Only Chest LootTables"
 * - Done -> sendet Config an Server
 */
public class RandomizerFilterScreen extends Screen {
    private enum Tab { ITEMS, LOOT }

    private final Payloads.OpenFilterMenuS2C snapshot;

    private Tab tab = Tab.ITEMS;

    private FilterMode itemMode;
    private final List<String> itemFilter;

    private FilterMode lootMode;
    private final List<String> lootFilter;
    private boolean chestOnly;

    private ButtonWidget btnTabItems;
    private ButtonWidget btnTabLoot;
    private ButtonWidget btnMode;
    private ButtonWidget btnChestOnly;

    private TextFieldWidget input;
    private ButtonWidget btnAdd;
    private ButtonWidget btnRemove;
    private ButtonWidget btnClear;

    public RandomizerFilterScreen(Payloads.OpenFilterMenuS2C snapshot) {
        super(Text.literal("Randomizer Filter"));
        this.snapshot = snapshot;

        this.itemMode = snapshot.config().itemMode();
        this.itemFilter = new ArrayList<>(snapshot.config().itemFilter());

        this.lootMode = snapshot.config().lootMode();
        this.lootFilter = new ArrayList<>(snapshot.config().lootFilter());
        this.chestOnly = snapshot.config().chestOnly();
    }

    @Override
    protected void init() {
        int panelW = 260;
        int x = (width - panelW) / 2;
        int y = (height - 200) / 2;

        btnTabItems = ButtonWidget.builder(Text.literal("Items"), b -> {
            tab = Tab.ITEMS;
            refreshLabels();
        }).dimensions(x, y, panelW / 2 - 2, 20).build();

        btnTabLoot = ButtonWidget.builder(Text.literal("LootTables"), b -> {
            tab = Tab.LOOT;
            refreshLabels();
        }).dimensions(x + panelW / 2 + 2, y, panelW / 2 - 2, 20).build();

        btnMode = ButtonWidget.builder(Text.literal(""), b -> {
            if (tab == Tab.ITEMS) itemMode = cycleMode(itemMode);
            else lootMode = cycleMode(lootMode);
            refreshLabels();
        }).dimensions(x, y += 26, panelW, 20).build();

        btnChestOnly = ButtonWidget.builder(Text.literal(""), b -> {
            chestOnly = !chestOnly;
            refreshLabels();
        }).dimensions(x, y += 24, panelW, 20).build();

        input = new TextFieldWidget(textRenderer, x, y += 28, panelW, 20, Text.literal("id"));
        input.setMaxLength(200);

        btnAdd = ButtonWidget.builder(Text.literal("Add"), b -> {
            String v = norm(input.getText());
            if (!v.isBlank()) {
                currentList().add(v);
                dedupe(currentList());
                input.setText("");
                refreshLabels();
            }
        }).dimensions(x, y += 24, panelW / 3 - 2, 20).build();

        btnRemove = ButtonWidget.builder(Text.literal("Remove"), b -> {
            String v = norm(input.getText());
            if (!v.isBlank()) {
                currentList().removeIf(s -> s.equalsIgnoreCase(v));
                input.setText("");
                refreshLabels();
            }
        }).dimensions(x + panelW / 3 + 2, y, panelW / 3 - 2, 20).build();

        btnClear = ButtonWidget.builder(Text.literal("Clear"), b -> {
            currentList().clear();
            refreshLabels();
        }).dimensions(x + (panelW / 3) * 2 + 4, y, panelW / 3 - 2, 20).build();

        var btnDone = ButtonWidget.builder(Text.literal("Done"), b -> {
            var cfgSnap = new Payloads.RandomizerConfigSnapshot(
                    itemMode,
                    new ArrayList<>(itemFilter),
                    lootMode,
                    new ArrayList<>(lootFilter),
                    chestOnly
            );
            Payloads.sendSetConfig(cfgSnap);
            MinecraftClient.getInstance().setScreen(null);
        }).dimensions(x, y += 32, panelW, 20).build();

        addDrawableChild(btnTabItems);
        addDrawableChild(btnTabLoot);
        addDrawableChild(btnMode);
        addDrawableChild(btnChestOnly);

        addDrawableChild(input);
        addDrawableChild(btnAdd);
        addDrawableChild(btnRemove);
        addDrawableChild(btnClear);

        addDrawableChild(btnDone);

        refreshLabels();
    }

    private void refreshLabels() {
        btnTabItems.active = (tab != Tab.ITEMS);
        btnTabLoot.active = (tab != Tab.LOOT);

        if (tab == Tab.ITEMS) {
            btnMode.setMessage(Text.literal("Item Filter Mode: " + itemMode));
            btnChestOnly.visible = false;
            btnChestOnly.active = false;
        } else {
            btnMode.setMessage(Text.literal("LootTable Filter Mode: " + lootMode));
            btnChestOnly.visible = true;
            btnChestOnly.active = true;
            btnChestOnly.setMessage(Text.literal("Only Chest LootTables: " + (chestOnly ? "ON" : "OFF")));
        }
    }

    private List<String> currentList() {
        return (tab == Tab.ITEMS) ? itemFilter : lootFilter;
    }

    private static FilterMode cycleMode(FilterMode m) {
        return switch (m) {
            case OFF -> FilterMode.WHITELIST;
            case WHITELIST -> FilterMode.BLACKLIST;
            case BLACKLIST -> FilterMode.OFF;
        };
    }

    private static void dedupe(List<String> list) {
        for (int i = 0; i < list.size(); i++) {
            String a = list.get(i).toLowerCase();
            for (int j = list.size() - 1; j > i; j--) {
                if (list.get(j).toLowerCase().equals(a)) list.remove(j);
            }
        }
    }

    private static String norm(String s) {
        if (s == null) return "";
        s = s.trim().toLowerCase();
        if (s.isBlank()) return "";
        if (!s.contains(":")) s = "minecraft:" + s;
        return s;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context);

        int titleY = (height / 2) - 110;
        context.drawCenteredTextWithShadow(textRenderer, "Randomizer Filter", width / 2, titleY, 0xFFFFFF);

        List<String> list = currentList();
        String info = (tab == Tab.ITEMS ? "Items: " : "LootTables: ") + list.size() + " entries";
        context.drawCenteredTextWithShadow(textRenderer, info, width / 2, titleY + 12, 0xAAAAAA);

        // Vorschau (max 3 Zeilen)
        int px = (width - 260) / 2;
        int py = titleY + 28;
        int maxLines = 3;
        String preview = String.join(", ", list);
        var lines = textRenderer.wrapLines(Text.literal(preview.isBlank() ? "(empty)" : preview), 260);
        for (int i = 0; i < Math.min(maxLines, lines.size()); i++) {
            context.drawTextWithShadow(textRenderer, lines.get(i), px, py + i * (textRenderer.fontHeight + 2), 0xDDDDDD);
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
