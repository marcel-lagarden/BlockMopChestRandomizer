package de.pixelpetertv.blockmopchestrandomizer.mixin;

import de.pixelpetertv.blockmopchestrandomizer.randomizer.RandomizerLogic;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.ScreenHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LootableContainerBlockEntity.class)
public abstract class LootableContainerBlockEntityMixin {

    @Inject(method = "createMenu", at = @At("RETURN"))
    private void bmcr$afterCreateMenu(int syncId, PlayerInventory inv, PlayerEntity player,
                                     CallbackInfoReturnable<ScreenHandler> cir) {
        RandomizerLogic.onChestOpened(player, (LootableContainerBlockEntity) (Object) this);
    }
}
