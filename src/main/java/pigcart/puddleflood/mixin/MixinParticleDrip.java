package pigcart.puddleflood.mixin;

import net.minecraft.block.material.Material;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleDrip;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pigcart.puddleflood.BlockPlacementUtil;
import pigcart.puddleflood.PuddleConfig;
import pigcart.puddleflood.client.ClientPuddles;

/** water drips that land on the ground start a puddle under the dripping block */
@Mixin(ParticleDrip.class)
public abstract class MixinParticleDrip extends Particle {
    @Shadow
    @Final
    private Material materialType;

    protected MixinParticleDrip(World world, double x, double y, double z) {
        super(world, x, y, z);
    }

    @Inject(method = "onUpdate", at = @At("TAIL"))
    private void puddleflood$dripPuddle(CallbackInfo ci) {
        if (PuddleConfig.doDripPuddles && this.onGround && this.materialType == Material.WATER && this.world.rand.nextBoolean()) {
            final BlockPos pos = new BlockPos(posX, posY, posZ);
            if (BlockPlacementUtil.isUnobstructedFlatSurface(this.world, pos)) ClientPuddles.place(this.world, pos);
        }
    }
}
