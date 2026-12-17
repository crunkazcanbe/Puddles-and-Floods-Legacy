package pigcart.puddleflood.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.play.server.SPacketBlockChange;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pigcart.puddleflood.BlockPlacementUtil;
import pigcart.puddleflood.PuddleFlood;

/** the server does not know about client-only puddles: keep them when it says "air", drop them when their floor goes */
@Mixin(NetHandlerPlayClient.class)
public abstract class MixinNetHandlerPlayClient {
    @Inject(method = "handleBlockChange", cancellable = true,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/network/PacketThreadUtil;checkThreadAndEnqueue(Lnet/minecraft/network/Packet;Lnet/minecraft/network/INetHandler;Lnet/minecraft/util/IThreadListener;)V", shift = At.Shift.AFTER))
    private void puddleflood$keepPuddle(SPacketBlockChange packet, CallbackInfo ci) {
        final World world = Minecraft.getMinecraft().world;
        if (world != null && packet.getBlockState().getBlock() == net.minecraft.init.Blocks.AIR
                && world.getBlockState(packet.getBlockPosition()).getBlock() == PuddleFlood.PUDDLE_BLOCK) {
            ci.cancel();
        }
    }

    @Inject(method = "handleBlockChange", at = @At("TAIL"))
    private void puddleflood$dropFloating(SPacketBlockChange packet, CallbackInfo ci) {
        final World world = Minecraft.getMinecraft().world;
        if (world == null) return;
        final BlockPos above = packet.getBlockPosition().up();
        if (world.getBlockState(above).getBlock() == PuddleFlood.PUDDLE_BLOCK
                && !BlockPlacementUtil.isSolidSurface(world, packet.getBlockPosition())) {
            world.setBlockState(above, net.minecraft.init.Blocks.AIR.getDefaultState(), 2);
        }
    }
}
