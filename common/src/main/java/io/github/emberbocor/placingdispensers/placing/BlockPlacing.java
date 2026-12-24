package io.github.emberbocor.placingdispensers.placing;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import io.github.emberbocor.placingdispensers.PlacingDispensers;
import io.github.emberbocor.placingdispensers.config.ServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.GameMasterBlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.DirectionalPlaceContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;

public final class BlockPlacing {
    private BlockPlacing() {
    }

    /** True when this dispense belongs to the mod: a dispenser and a placeable block item with the default behavior. */
    public static boolean handles(BlockSource source, ItemStack stack) {
        return blockItem(source, stack) != null;
    }

    /** Places the block like a dispensed shulker box; on success one item has been consumed. */
    public static boolean place(BlockSource source, ItemStack stack) {
        BlockItem item = blockItem(source, stack);
        if (item == null) {
            return false;
        }
        ServerLevel level = source.level();
        Direction direction = source.state().getValue(DispenserBlock.FACING);
        BlockPos pos = source.pos().relative(direction);
        // Never add to the same block in front: no double slabs, higher snow layers or longer scaffolding.
        if (level.getBlockState(pos).is(item.getBlock())) {
            return false;
        }
        Direction face = level.isEmptyBlock(pos.below()) ? direction : Direction.UP;
        try {
            return item.place(new DirectionalPlaceContext(level, pos, direction, stack, face) {
                // Vanilla asks the player here, and there is none.
                @Override
                public Direction getNearestLookingVerticalDirection() {
                    return Direction.DOWN;
                }
            }).consumesAction();
        } catch (Exception e) {
            PlacingDispensers.LOGGER.error("Error trying to place {} at {}", stack, pos, e);
            return false;
        }
    }

    @Nullable
    private static BlockItem blockItem(BlockSource source, ItemStack stack) {
        ServerConfig.Settings settings = ServerConfig.settings();
        if (!settings.enabled() || !source.state().is(Blocks.DISPENSER)) {
            return null;
        }
        // Items with their own dispenser action refer to another list. The default list already offers the item to a sulfur cube.
        Holder<List<DispenseBehavior>> behaviors = stack.get(DataComponents.DISPENSE_BEHAVIOR);
        if (behaviors == null || !behaviors.is(DispenseBehaviorIds.DEFAULT)) {
            return null;
        }
        if (stack.getItem() instanceof BlockItem item && !(item instanceof GameMasterBlockItem)
                && !settings.excludes(item.getBlock())) {
            return item;
        }
        return null;
    }
}
