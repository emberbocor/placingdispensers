package io.github.emberbocor.placingdispensers.placing;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.world.item.ItemStack;

/** Added to the list only while a dispenser fires. Never registered, so it is not saved or sent to clients. */
public enum PlacingDispenseBehavior implements DispenseBehavior {
    /** Tried first: places the block. */
    PLACE {
        @Override
        public DispenseResult execute(BlockSource source, ItemStack stack) {
            return BlockPlacing.place(source, stack) ? DispenseResult.success(stack) : DispenseResult.failure();
        }
    },
    /** Tried right before the item is thrown out: keeps it, with the failure click. */
    KEEP {
        @Override
        public DispenseResult execute(BlockSource source, ItemStack stack) {
            return BlockPlacing.handles(source, stack) ? DispenseResult.stoppingFailure() : DispenseResult.failure();
        }
    };

    private final MapCodec<PlacingDispenseBehavior> codec = MapCodec.unit(this);

    @Override
    public MapCodec<PlacingDispenseBehavior> codec() {
        return codec;
    }
}
