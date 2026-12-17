package pigcart.puddleflood.mixin;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pigcart.puddleflood.PuddleFlood;

/** splashy footsteps on top of the ground's own step sound (combination_step_sound_blocks in the original) */
@Mixin(Entity.class)
public abstract class MixinEntity {
    @Shadow
    public World world;

    @Shadow
    public abstract void playSound(net.minecraft.util.SoundEvent sound, float volume, float pitch);

    @Inject(method = "playStepSound", at = @At("HEAD"))
    private void puddleflood$splash(BlockPos pos, Block block, CallbackInfo ci) {
        if (world.getBlockState(pos.up()).getBlock() == PuddleFlood.PUDDLE_BLOCK) {
            playSound(PuddleFlood.STEP_SOUND_EVENT, PuddleFlood.SOUND_TYPE.getVolume() * 0.15F, PuddleFlood.SOUND_TYPE.getPitch());
        }
    }
}
