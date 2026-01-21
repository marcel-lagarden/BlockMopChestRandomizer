package de.pixelpetertv.blockmopchestrandomizer.screen;

import de.pixelpetertv.blockmopchestrandomizer.net.Payloads;
import de.pixelpetertv.blockmopchestrandomizer.state.RandomizerState;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/**
 * /randomizer GUI (schlank):
 * Block on/off
 * Mop(Mob) on/off
 * Chest on/off
 * Chest Mode (cycle)
 * Reset Randomizer
 * Done (schließt nur)
 *
 * Live toggles: jede Änderung wird sofort zum Server geschickt.
 */
public class RandomizerScreen extends Screen {

    private boolean blockDrops;
    private boolean mobDrops;
    private boolean chestLoot;
    private RandomizerState.ChestMode chestMode;

    // Optional: wir bekommen config mit, nutzen sie hier aber bewusst NICHT (Filter kommt später in /randomizer filter)
    @SuppressWarnings("unused")
    private final Payloads.RandomizerConfigSnapshot config;

    private ButtonWidget btnBlock;
    private ButtonWidget btnMob;
    private ButtonWidget btnChest;
    private ButtonWidget btnChestMode;
    private ButtonWidget btnReset;

    public RandomizerScreen(Payloads.RandomizerStateSnapshot state, Payloads.RandomizerConfigSnapshot config) {
        super(Text.literal("Rendermizer"));
        this.config = config;

        this.blockDrops = state.blockDrops();
        this.mobDrops = state.mobDrops();
        this.chestLoot = state.chestLoot();
        this.chestMode = state.chestMode();
    }

    @Override
    protected void init() {
        int panelW = 220;
        int x = (this.width - panelW) / 2;
        int y = (this.height - (20 * 6 + 8 * 5)) / 2; // 6 buttons, 5 gaps

        btnBlock = this.addDrawableChild(ButtonWidget.builder(labelToggle("Block", blockDrops), b -> {
            blockDrops = !blockDrops;
            btnBlock.setMessage(labelToggle("Block", blockDrops));
            sendState(false);
        }).dimensions(x, y, panelW, 20).build());

        y += 28;
        btnMob = this.addDrawableChild(ButtonWidget.builder(labelToggle("Mop", mobDrops), b -> {
            mobDrops = !mobDrops;
            btnMob.setMessage(labelToggle("Mop", mobDrops));
            sendState(false);
        }).dimensions(x, y, panelW, 20).build());

        y += 28;
        btnChest = this.addDrawableChild(ButtonWidget.builder(labelToggle("Chest", chestLoot), b -> {
            chestLoot = !chestLoot;
            btnChest.setMessage(labelToggle("Chest", chestLoot));
            sendState(false);
        }).dimensions(x, y, panelW, 20).build());

        y += 28;
        btnChestMode = this.addDrawableChild(ButtonWidget.builder(labelChestMode(chestMode), b -> {
            chestMode = nextMode(chestMode);
            btnChestMode.setMessage(labelChestMode(chestMode));
            sendState(false);
        }).dimensions(x, y, panelW, 20).build());

        y += 28;
        btnReset = this.addDrawableChild(ButtonWidget.builder(Text.literal("Reset Randomizer"), b -> {
            // Reset sofort serverseitig auslösen (Mappings + Seed usw.)
            sendState(true);
        }).dimensions(x, y, panelW, 20).build());

        y += 28;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> {
            MinecraftClient.getInstance().setScreen(null);
        }).dimensions(x, y, panelW, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context);

        int titleY = (this.height / 2) - 90;
        context.drawCenteredTextWithShadow(this.textRenderer, "Rendermizer", this.width / 2, titleY, 0xFFFFFF);

        super.render(context, mouseX, mouseY, delta);
    }

    private void sendState(boolean reset) {
        ClientPlayNetworking.send(new Payloads.SetStateC2S(
                blockDrops,
                mobDrops,
                chestLoot,
                chestMode,
                reset
        ));
    }

    private static Text labelToggle(String name, boolean enabled) {
        return Text.literal(name + ": " + (enabled ? "ON" : "OFF"));
    }

    private static Text labelChestMode(RandomizerState.ChestMode mode) {
        String nice = (mode == RandomizerState.ChestMode.SWAP_LOOTTABLES) ? "Swap LootTables" : "Randomize Items";
        return Text.literal("Chest Mode: " + nice);
    }

    private static RandomizerState.ChestMode nextMode(RandomizerState.ChestMode current) {
        return (current == RandomizerState.ChestMode.RANDOMIZE_ITEMS)
                ? RandomizerState.ChestMode.SWAP_LOOTTABLES
                : RandomizerState.ChestMode.RANDOMIZE_ITEMS;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
