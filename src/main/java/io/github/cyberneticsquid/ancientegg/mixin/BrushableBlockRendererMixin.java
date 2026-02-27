package io.github.cyberneticsquid.ancientegg.mixin;

import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BrushableBlockRenderer;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;


@Mixin(BrushableBlockRenderer.class)
public abstract class BrushableBlockRendererMixin implements BlockEntityRenderer<BrushableBlockEntity> {
    // Ensure item will always be poking out
    @ModifyVariable(method = "render(Lnet/minecraft/world/level/block/entity/BrushableBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
            at = @At("STORE"), ordinal = 2)
    private int onRender1(int i) {
        return Math.max(i, 2);
    }

    @ModifyVariable(method = "render(Lnet/minecraft/world/level/block/entity/BrushableBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
            at = @At("STORE"), ordinal = 0)
    private Direction onRender2(Direction direction, BrushableBlockEntity pBlockEntity) {
        return pBlockEntity.getBlockState().getValue(BlockStateProperties.FACING);
    }
}
