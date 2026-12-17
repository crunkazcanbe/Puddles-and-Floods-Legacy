package pigcart.puddleflood;

import net.minecraft.block.Block;
import net.minecraft.block.BlockCauldron;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pigcart.puddleflood.block.PuddleBlock;

import java.util.ArrayDeque;

/** 1.12.2 port of Puddles &amp; Floods (PigCart, MIT). */
@Mod(modid = PuddleFlood.MOD_ID, name = "Puddles & Floods Legacy", version = "1.0.0", acceptedMinecraftVersions = "[1.12.2]")
@Mod.EventBusSubscriber(modid = PuddleFlood.MOD_ID)
public class PuddleFlood {

    public static final String MOD_ID = "puddleflood";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    public static final SoundEvent STEP_SOUND_EVENT = new SoundEvent(new ResourceLocation(MOD_ID, "puddle.step"))
            .setRegistryName(MOD_ID, "puddle.step");

    public static final SoundType SOUND_TYPE = new SoundType(1.0F, 1.0F,
            STEP_SOUND_EVENT, STEP_SOUND_EVENT, STEP_SOUND_EVENT, STEP_SOUND_EVENT, STEP_SOUND_EVENT);

    public static PuddleBlock PUDDLE_BLOCK;

    /** cauldrons broken this tick, turned into puddles once the break has finished */
    private static final ArrayDeque<Object[]> PENDING = new ArrayDeque<>();

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> event) {
        PUDDLE_BLOCK = new PuddleBlock();
        event.getRegistry().register(PUDDLE_BLOCK);
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        // next to the vanilla weather blocks (snow layer) like the original
        event.getRegistry().register(new ItemBlock(PUDDLE_BLOCK).setRegistryName(PUDDLE_BLOCK.getRegistryName())
                .setTranslationKey("puddleflood.puddle").setCreativeTab(CreativeTabs.DECORATIONS));
    }

    @SubscribeEvent
    public static void registerSounds(RegistryEvent.Register<SoundEvent> event) {
        event.getRegistry().register(STEP_SOUND_EVENT);
    }

    /** splash potions leave a puddle where they land on top of a block */
    @SubscribeEvent
    public static void onPotionImpact(ProjectileImpactEvent.Throwable event) {
        if (!(event.getThrowable() instanceof EntityPotion) || !PuddleConfig.doPotionPuddles) return;
        final RayTraceResult hit = event.getRayTraceResult();
        if (hit == null || hit.typeOfHit != RayTraceResult.Type.BLOCK || hit.sideHit != EnumFacing.UP) return;
        final World world = event.getThrowable().world;
        final BlockPos pos = hit.getBlockPos().up();
        if (BlockPlacementUtil.isSolidSurface(world, pos.down()) && world.isAirBlock(pos)) {
            world.setBlockState(pos, PUDDLE_BLOCK.getDefaultState(), 3);
        }
    }

    /** a broken filled cauldron spills into a puddle */
    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent event) {
        final IBlockState state = event.getState();
        if (!PuddleConfig.doCauldronPuddles || event.getWorld().isRemote) return;
        if (state.getBlock() instanceof BlockCauldron && state.getValue(BlockCauldron.LEVEL) > 0
                && BlockPlacementUtil.isSolidSurface(event.getWorld(), event.getPos().down())) {
            PENDING.add(new Object[] {event.getWorld(), event.getPos()});
        }
    }

    @SubscribeEvent
    public static void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || PENDING.isEmpty()) return;
        for (Object[] p; (p = PENDING.poll()) != null; ) {
            final World world = (World) p[0];
            final BlockPos pos = (BlockPos) p[1];
            if (world.isAirBlock(pos)) world.setBlockState(pos, PUDDLE_BLOCK.getDefaultState(), 2);
        }
    }
}
