package de.pixelpetertv.blockmopchestrandomizer.mixin;

import net.minecraft.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;

/**
 * In 1.21.11 haben sich LootTable-Methoden/Signaturen stark geändert.
 * Wir randomizen Chest-Inventories stattdessen beim Öffnen (siehe LootableContainerBlockEntityMixin),
 * darum bleibt dieses Mixin absichtlich leer.
 */
@Mixin(LootTable.class)
public class LootTableMixin {
}
