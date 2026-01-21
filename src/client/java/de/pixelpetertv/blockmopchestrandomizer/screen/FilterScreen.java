package de.pixelpetertv.blockmopchestrandomizer.client;

import de.pixelpetertv.blockmopchestrandomizer.config.RandomizerConfig;
import de.pixelpetertv.blockmopchestrandomizer.net.Payloads;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class FilterScreen extends Screen {

    private RandomizerConfig.FilterMode itemMode;
    private RandomizerConfig.FilterMode lootMode;
    private boolean chestOnly;

    private final List<String> itemFilter;
    private final List<String> lootFilter;

    private ButtonWidget itemModeBtn;
    private ButtonWidget lootModeBtn;
    private ButtonWidget chestOnlyBtn;

    private TextFieldWidget itemField;
    private TextFieldWidget lootField;

    public FilterScreen(Payloads.RandomizerConfigSnapshot cfg) {
        super(Text.literal("Randomizer Filter"));

        this.itemMode = cfg.itemMode();
        this.lootMode = cfg.lootMode();
        this.chestOnly = cfg.chestOnly();

        this.itemFilter = new ArrayList<>(cfg.itemFilter());
        this.lootFilter = new ArrayList<>(cfg.lootFilter());
    }

    @Override
    protected void init() {
        int w = 260;
        int x = (this.width - w) / 2;
        int y = this.height / 2 - 90;

        itemModeBtn = addDrawableChild(ButtonWidget.builder(itemModeLabel(), b -> {
            itemMode = nextFilterMode(itemMode);
            b.setMessage(itemModeLabel());
            sendConfigLive();
        }).dimensions(x, y, w, 20).build());

        itemField = new TextFieldWidget(this.textRenderer, x, y + 24, w, 20, Text.literal("Item Filter"));
        itemField.setMaxLength(32767);
        itemField.setText(String.join(", ", itemFilter));
        addDrawableChild(itemField);

        lootModeBtn = addDrawableChild(ButtonWidget.builder(lootModeLabel(), b -> {
            lootMode = nextFilterMode(lootMode);
            b.setMessage(lootModeLabel());
            sendConfigLive();
        }).dimensions(x, y + 52, w, 20).build());

        lootField = new TextFieldWidget(this.textRenderer, x, y + 76, w, 20, Text.literal("LootTable Filter"));
        lootField.setMaxLength(32767);
        lootField.setText(String.join(", ", lootFilter));
        addDrawableChild(lootField);

        chestOnlyBtn = addDrawableChild(ButtonWidget.builder(chestOnlyLabel(), b -> {
            chestOnly = !chestOnly;
            b.setMessage(chestOnlyLabel());
            sendConfigLive();
        }).dimensions(x, y + 104, w, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Apply"), b -> {
            // übernimmt Textfelder und sendet sofort
            sendConfigFromFields();
        }).dimensions(x, y + 132, w, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(x, y + 156, w, 20).build());
    }

    private void close() {
        MinecraftClient.getInstance().setScreen(null);
    }

    private RandomizerConfig.FilterMode nextFilterMode(RandomizerConfig.FilterMode current) {
        RandomizerConfig.FilterMode[] values = RandomizerConfig.FilterMode.values();
        int next = (current.ordinal() + 1) % values.length;
        return values[next];
    }

    private Text itemModeLabel() {
        return Text.literal("Item Mode: " + itemMode.name());
    }

    private Text lootModeLabel() {
        return Text.literal("Loot Mode: " + lootMode.name());
    }

    private Text chestOnlyLabel() {
        return Text.literal("ChestOnly LootTables: " + (chestOnly ? "ON" : "OFF"));
    }

    private void sendConfigLive() {
        // live senden (ohne Textfelder anzufassen)
        ClientPlayNetworking.send(new Payloads.SetConfigC2S(
                itemMode, new ArrayList<>(itemFilter),
                lootMode, new ArrayList<>(lootFilter),
                chestOnly
        ));
    }

    private void sendConfigFromFields() {
        List<String> items = parseList(itemField.getText());
        List<String> loots = parseList(lootField.getText());

        itemFilter.clear();
        itemFilter.addAll(items);

        lootFilter.clear();
        lootFilter.addAll(loots);

        ClientPlayNetworking.send(new Payloads.SetConfigC2S(
                itemMode, new ArrayList<>(itemFilter),
                lootMode, new ArrayList<>(lootFilter),
                chestOnly
        ));
    }

    private List<String> parseList(String s) {
        if (s == null || s.trim().isEmpty()) return List.of();
        return Arrays.stream(s.split(","))
                .map(String::trim)
                .filter(t -> !t.isEmpty())
                .collect(Collectors.toList());
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
