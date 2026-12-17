package pigcart.puddleflood.mixin;

import net.minecraft.block.BlockDynamicLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pigcart.puddleflood.BlockPlacementUtil;
import pigcart.puddleflood.PuddleConfig;
import pigcart.puddleflood.PuddleFlood;

import java.util.Random;

/** flowing water that dries up leaves a puddle behind (original FlowingFluidMixin/WaterFluidMixin) */
@Mixin(BlockDynamicLiquid.class)
public abstract class MixinBlockDynamicLiquid {
    @Inject(method = "updateTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;setBlockToAir(Lnet/minecraft/util/math/BlockPos;)Z", shift = At.Shift.AFTER))
    private void puddleflood$leavePuddle(World world, BlockPos pos, IBlockState state, Random rand, CallbackInfo ci) {
        if (PuddleConfig.doFlowingWaterPuddles && state.getMaterial() == Material.WATER && world.rand.nextBoolean()
                && BlockPlacementUtil.isUnobstructedFlatSurface(world, pos)) {
            world.setBlockState(pos, PuddleFlood.PUDDLE_BLOCK.getDefaultState(), 3);
        }
    }
}
