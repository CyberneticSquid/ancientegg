package io.github.cyberneticsquid.ancientegg.mixin;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;

@Mixin(BrushableBlockEntity.class)
public abstract class BrushableBlockEntityMixin extends BlockEntity {
    @Shadow private long coolDownEndsAtTick;
    @Shadow private ItemStack item;
    @Shadow @Nullable private ResourceLocation lootTable;
    @Shadow
    private long lootTableSeed;

    public BrushableBlockEntityMixin(BlockEntityType<?> a, BlockPos b, BlockState c) {
        super(a, b, c);
    }

    // Hopefully, injects inside the if statement that checks cooldownEndsAtTick and level
    @Inject(method = "brush", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/BrushableBlockEntity;unpackLootTable(Lnet/minecraft/world/entity/player/Player;)V"))
    private void onBrush(long gameTime, Player player, Direction direction, CallbackInfoReturnable<Boolean> cir) {
        float failureChance = 0.0f;
        if (player.getUseItem().getItem() instanceof ShovelItem) {
            failureChance += 0.07f;
            this.coolDownEndsAtTick = gameTime + 5L;
        }

        Direction facing = this.getBlockState().getValue(BlockStateProperties.FACING);
        if (direction != facing) {
            failureChance += 0.03f;
        }
        if (this.level != null && this.level.random.nextFloat() < failureChance) {
            this.item = ItemStack.EMPTY;
            this.lootTable = null;
            this.setChanged();
        }
    }

    @Inject(method = "checkReset", at = @At("HEAD"))
    private void onCheckReset(CallbackInfo ci) {
        if (this.lootTable != null && this.level != null && !this.level.isClientSide() && this.level.getServer() != null) {
            LootTable loottable = this.level.getServer().getLootData().getLootTable(this.lootTable);
            LootParams lootparams = (new LootParams.Builder((ServerLevel) this.level)).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(this.worldPosition)).create(LootContextParamSets.CHEST);
            ObjectArrayList<ItemStack> objectarraylist = loottable.getRandomItems(lootparams, this.lootTableSeed);

            this.item = !objectarraylist.isEmpty() ? objectarraylist.get(0) : ItemStack.EMPTY;
            this.lootTable = null;
            this.setChanged();
            this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 2);
        }
    }
}
