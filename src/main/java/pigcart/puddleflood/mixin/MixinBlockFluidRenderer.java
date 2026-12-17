package pigcart.puddleflood.mixin;

import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.BlockFluidRenderer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pigcart.puddleflood.PuddleConfig;
import pigcart.puddleflood.PuddleFlood;

/** raise the water corner to full height where a puddle sits beside it, so river and flood join up */
@Mixin(BlockFluidRenderer.class)
public abstract class MixinBlockFluidRenderer {
    @Inject(method = "getFluidHeight", at = @At("HEAD"), cancellable = true)
    private void puddleflood$raise(IBlockAccess world, BlockPos corner, Material material, CallbackInfoReturnable<Float> cir) {
        if (!PuddleConfig.raiseWaterHeight || material != Material.WATER) return;
        for (int j = 0; j < 4; ++j) {
            final BlockPos p = corner.add(-(j & 1), 1, -(j >> 1 & 1));
            if (world.getBlockState(p).getBlock() == PuddleFlood.PUDDLE_BLOCK) {
                cir.setReturnValue(1.0F);
                return;
            }
        }
    }
}
