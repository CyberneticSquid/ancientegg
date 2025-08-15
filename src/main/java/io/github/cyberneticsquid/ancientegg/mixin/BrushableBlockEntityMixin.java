package io.github.cyberneticsquid.ancientegg.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;

@Mixin(BrushableBlockEntity.class)
public abstract class BrushableBlockEntityMixin extends BlockEntity {
    @Shadow private long coolDownEndsAtTick;
    @Shadow private ItemStack item;
    @Shadow @Nullable private ResourceLocation lootTable;

    public BrushableBlockEntityMixin(BlockEntityType<?> a, BlockPos b, BlockState c) {
        super(a, b, c);
    }

    // Hopefully, injects inside the if statement that checks cooldownEndsAtTick and level
    @Inject(method = "brush", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/BrushableBlockEntity;unpackLootTable(Lnet/minecraft/world/entity/player/Player;)V"))
    public void onBrush(long gameTime, Player player, Direction direction, CallbackInfoReturnable<Boolean> cir) {
        double failureChance = 0.0;
        if (player.getUseItem().getItem() instanceof ShovelItem) {
            failureChance += 0.07;
            this.coolDownEndsAtTick = gameTime + 5L;
        }

        Direction facing = this.getBlockState().getValue(BlockStateProperties.FACING);
        if (direction != facing) {
            failureChance += 0.03;
        }
        if (Math.random() < failureChance) {
            this.item = ItemStack.EMPTY;
            this.lootTable = null;
            this.setChanged();
        }
    }
}
