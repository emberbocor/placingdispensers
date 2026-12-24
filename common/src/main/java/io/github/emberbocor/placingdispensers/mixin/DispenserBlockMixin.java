package io.github.emberbocor.placingdispensers.mixin;

import java.util.ArrayList;
import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import io.github.emberbocor.placingdispensers.placing.PlacingDispenseBehavior;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.dispenser.DropItemDispenseBehavior;
import net.minecraft.world.level.block.DispenserBlock;

// Default priority: Ranching Dispensers (900) adds its entry first, so keeping an item comes after feeding.
@Mixin(DispenserBlock.class)
public abstract class DispenserBlockMixin {
    // The given list is the shared registry value, so it is copied and never changed.
    @ModifyArg(method = "dispenseFrom", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/core/dispenser/DispenseBehavior;dispense(Ljava/lang/Iterable;Lnet/minecraft/core/dispenser/BlockSource;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/ItemStack;"))
    private Iterable<DispenseBehavior> placingdispensers$placeOrKeep(Iterable<DispenseBehavior> behaviors) {
        List<DispenseBehavior> ordered = new ArrayList<>();
        ordered.add(PlacingDispenseBehavior.PLACE);
        boolean added = false;
        for (DispenseBehavior behavior : behaviors) {
            if (!added && behavior instanceof DropItemDispenseBehavior) {
                ordered.add(PlacingDispenseBehavior.KEEP);
                added = true;
            }
            ordered.add(behavior);
        }
        return ordered;
    }
}
