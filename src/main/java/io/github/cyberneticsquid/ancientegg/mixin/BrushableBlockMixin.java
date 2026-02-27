package io.github.cyberneticsquid.ancientegg.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BrushableBlock;
import net.minecraft.world.level.block.Fallable;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BrushableBlock.class)
public abstract class BrushableBlockMixin extends BaseEntityBlock implements Fallable {
    @Shadow @Final private Block turnsInto;

    @Unique
    private static final DirectionProperty ancientegg$FACING = BlockStateProperties.FACING;
    @Shadow
    @Final
    private static IntegerProperty DUSTED;

    protected BrushableBlockMixin(Properties a) {
        super(a);
    }

    // Adds a FACING property to the BrushableBlock
    @Redirect(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/BrushableBlock;registerDefaultState(Lnet/minecraft/world/level/block/state/BlockState;)V"))
    private void onInit(BrushableBlock instance, BlockState blockState) {
        this.registerDefaultState(this.stateDefinition.any().setValue(DUSTED, Integer.valueOf(0)).setValue(ancientegg$FACING, Direction.UP));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DUSTED, ancientegg$FACING);
    }

    // Lose the chance at loot if stepped on without sneaking...
    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (!entity.isSteppingCarefully()) {
            level.setBlock(pos, this.turnsInto.defaultBlockState(), 3);
        }
    }

    // ...or attacked
    @Override
    public void attack(BlockState state, Level level, BlockPos pos, Player player) {
        if (!level.isClientSide) {
            level.setBlock(pos, this.turnsInto.defaultBlockState(), 3);
        }
    }
}
