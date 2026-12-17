package pigcart.puddleflood.client;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeColorHelper;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.client.config.GuiConfig;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import pigcart.puddleflood.BlockPlacementUtil;
import pigcart.puddleflood.PuddleConfig;
import pigcart.puddleflood.PuddleFlood;
import pigcart.puddleflood.WeatherCompat;
import pigcart.puddleflood.block.PuddleBlock;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * Client side of the mod (original ClientBlockPlacementUtil + PuddleFloodClient): rain puddles are client-only blocks
 * placed on a few random heightmap spots around the player every tick while it rains, and dried on random spots when
 * it does not.
 */
@Mod.EventBusSubscriber(modid = PuddleFlood.MOD_ID, value = Side.CLIENT)
public final class ClientPuddles {
    private static int[] puddleMap;
    private static int mapW = 1, mapH = 1;
    private static boolean commandAdded;
    private static Runnable nextTick;
    public static final BlockPos.MutableBlockPos POS = new BlockPos.MutableBlockPos();

    private ClientPuddles() {
    }

    @SubscribeEvent
    public static void onModels(ModelRegistryEvent event) {
        ModelLoader.setCustomModelResourceLocation(Item.getItemFromBlock(PuddleFlood.PUDDLE_BLOCK), 0,
                new ModelResourceLocation(new ResourceLocation(PuddleFlood.MOD_ID, "puddle"), "inventory"));
        if (!commandAdded) {
            commandAdded = true;
            ClientCommandHandler.instance.registerCommand(new PuddleCommand());
        }
    }

    @SubscribeEvent
    public static void onStitch(net.minecraftforge.client.event.TextureStitchEvent.Pre event) {
        event.getMap().setTextureEntry(new PuddleSprite(PuddleFlood.MOD_ID + ":blocks/puddle"));
    }

    @SubscribeEvent
    public static void onBlockColors(ColorHandlerEvent.Block event) {
        event.getBlockColors().registerBlockColorHandler((state, world, pos, tint) ->
                world != null && pos != null ? BiomeColorHelper.getWaterColorAtPos(world, pos) : 0xFFFFFF,
                PuddleFlood.PUDDLE_BLOCK);
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        final Minecraft mc = Minecraft.getMinecraft();
        if (nextTick != null) {
            final Runnable r = nextTick;
            nextTick = null;
            r.run();
        }
        if (!mc.isGamePaused() && mc.world != null && mc.getRenderViewEntity() != null) tick(mc.world, mc.getRenderViewEntity());
    }

    public static void tick(World world, Entity camera) {
        final BlockPos here = new BlockPos(camera);
        if (WeatherCompat.isRaining(world, here)) {
            for (int i = 0; i < PuddleConfig.collectionSpeed; i++) {
                final IBlockState state = randomHeightmapPos(world, camera, POS);
                if (state != null && !(state.getBlock() instanceof PuddleBlock) && WeatherCompat.rainsHere(world, POS)
                        && WeatherCompat.isRaining(world, POS)
                        && (hasRainPuddle(world, POS) || BlockPlacementUtil.canFlood(world, POS))) {
                    place(world, POS);
                }
            }
        } else {
            for (int i = 0; i < PuddleConfig.evaporationSpeed; i++) {
                IBlockState state = randomHeightmapPos(world, camera, POS);
                if (state != null && state.getBlock() instanceof PuddleBlock) PuddleFlood.PUDDLE_BLOCK.dry(world, POS.toImmutable());
                state = randomPosition(world, camera, POS, 32);
                if (state != null && state.getBlock() instanceof PuddleBlock) PuddleFlood.PUDDLE_BLOCK.dry(world, POS.toImmutable());
            }
        }
    }

    /** client-only block set: rerender, no neighbour updates, nothing sent */
    public static void place(World world, BlockPos pos) {
        world.setBlockState(pos, PuddleFlood.PUDDLE_BLOCK.getDefaultState(), 2);
    }

    private static double triangle(Random r, double mean, double spread) {
        return mean + spread * (r.nextDouble() - r.nextDouble());
    }

    private static IBlockState randomHeightmapPos(World world, Entity cam, BlockPos.MutableBlockPos out) {
        final int x = (int) Math.floor(triangle(world.rand, cam.posX, PuddleConfig.range));
        final int z = (int) Math.floor(triangle(world.rand, cam.posZ, PuddleConfig.range));
        out.setPos(x, 64, z);
        if (!world.isBlockLoaded(out)) return null;
        out.setY(world.getPrecipitationHeight(out).getY());
        return world.getBlockState(out);
    }

    private static IBlockState randomPosition(World world, Entity cam, BlockPos.MutableBlockPos out, int range) {
        out.setPos((int) Math.floor(triangle(world.rand, cam.posX, range)), (int) Math.floor(triangle(world.rand, cam.posY, range)),
                (int) Math.floor(triangle(world.rand, cam.posZ, range)));
        return world.isBlockLoaded(out) ? world.getBlockState(out) : null;
    }

    public static boolean hasRainPuddle(World world, BlockPos pos) {
        return PuddleConfig.doRainPuddles
                && BlockPlacementUtil.isHighestBlock(world, pos)
                && withinPuddleThreshold(world, pos)
                && BlockPlacementUtil.isUnobstructedFlatSurface(world, pos);
    }

    /** the puddle map (resource-pack editable) says how wet this spot gets; storms fill more of it */
    public static boolean withinPuddleThreshold(World world, BlockPos pos) {
        final int[] map = map();
        final int x = Math.abs(pos.getX() % mapW), z = Math.abs(pos.getZ() % mapH);
        final int level = map[x + z * mapW] & 255;
        return level < (WeatherCompat.isThundering(world, pos) ? PuddleConfig.stormLevel : PuddleConfig.rainLevel);
    }

    private static int[] map() {
        if (puddleMap == null) {
            try (InputStream in = Minecraft.getMinecraft().getResourceManager()
                    .getResource(new ResourceLocation(PuddleFlood.MOD_ID, "textures/puddles.png")).getInputStream()) {
                final BufferedImage img = ImageIO.read(in);
                mapW = img.getWidth();
                mapH = img.getHeight();
                puddleMap = img.getRGB(0, 0, mapW, mapH, null, 0, mapW);
            } catch (Exception e) {
                PuddleFlood.LOGGER.error("Could not read the puddle map", e);
                puddleMap = new int[] {255};
                mapW = mapH = 1;
            }
        }
        return puddleMap;
    }

    public static List<String> debugLines() {
        final Minecraft mc = Minecraft.getMinecraft();
        if (mc.world == null || mc.player == null) return Arrays.asList("no level loaded :3");
        final BlockPos p = new BlockPos(mc.player);
        return Arrays.asList(
                "Biome: " + mc.world.getBiome(p).getRegistryName(),
                "could have puddle: " + withinPuddleThreshold(mc.world, p),
                "is flat surface: " + BlockPlacementUtil.isUnobstructedFlatSurface(mc.world, p),
                "can flood here: " + BlockPlacementUtil.canFlood(mc.world, p),
                "raining here: " + WeatherCompat.isRaining(mc.world, p) + " (rain, not snow: " + WeatherCompat.rainsHere(mc.world, p) + ")",
                "Collection speed: " + PuddleConfig.collectionSpeed,
                "Evaporation speed: " + PuddleConfig.evaporationSpeed,
                "Rain level: " + PuddleConfig.rainLevel,
                "Storm level: " + PuddleConfig.stormLevel);
    }

    /** /puddleflood opens the config screen, /puddleflood debug prints what the mod sees */
    public static final class PuddleCommand extends CommandBase {
        @Override
        public String getName() {
            return PuddleFlood.MOD_ID;
        }

        @Override
        public String getUsage(ICommandSender sender) {
            return "/puddleflood [debug]";
        }

        @Override
        public int getRequiredPermissionLevel() {
            return 0;
        }

        @Override
        public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
            return true;
        }

        @Override
        public void execute(MinecraftServer server, ICommandSender sender, String[] args) {
            if (args.length > 0 && args[0].equals("debug")) {
                for (String line : debugLines()) sender.sendMessage(new TextComponentString(line));
                return;
            }
            // give minecraft a tick to close the chat screen
            nextTick = () -> Minecraft.getMinecraft().displayGuiScreen(
                    new GuiConfig(null, PuddleFlood.MOD_ID, "Puddles & Floods"));
        }
    }
}
