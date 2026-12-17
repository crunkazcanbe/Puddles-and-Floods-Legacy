package pigcart.puddleflood.mixin;

import net.minecraft.block.BlockSnow;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import pigcart.puddleflood.BlockPlacementUtil;
import pigcart.puddleflood.PuddleConfig;
import pigcart.puddleflood.PuddleFlood;

/** melting snow layers sometimes turn into a puddle */
@Mixin(BlockSnow.class)
public abstract class MixinBlockSnow {
    @Redirect(method = "updateTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;setBlockToAir(Lnet/minecraft/util/math/BlockPos;)Z"))
    private boolean puddleflood$meltToPuddle(World world, BlockPos pos) {
        if (world.rand.nextBoolean() || !PuddleConfig.doMeltingSnowPuddles) return world.setBlockToAir(pos);
        if (BlockPlacementUtil.isFlatSurface(world, pos)) {
            world.setBlockState(pos, PuddleFlood.PUDDLE_BLOCK.getDefaultState(), 3);
        }
        return false;
    }
}
