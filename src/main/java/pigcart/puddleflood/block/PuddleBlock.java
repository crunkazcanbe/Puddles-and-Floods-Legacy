package pigcart.puddleflood.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import pigcart.puddleflood.BlockPlacementUtil;
import pigcart.puddleflood.PuddleFlood;
import pigcart.puddleflood.WeatherCompat;

import java.util.Random;

/**
 * A thin film of water on top of a block. No collision, not targetable, replaceable, dries when the rain stops.
 * Connections to neighbours are worked out at render time (getActualState) like the original updateShape.
 */
public class PuddleBlock extends Block {
    public static final PropertyBool NORTH = PropertyBool.create("north");
    public static final PropertyBool EAST = PropertyBool.create("east");
    public static final PropertyBool SOUTH = PropertyBool.create("south");
    public static final PropertyBool WEST = PropertyBool.create("west");

    /** not liquid, not solid, no movement blocking: precipitation height passes through it like MOTION_BLOCKING */
    public static final Material PUDDLE = new Material(MapColor.AIR) {
        {
            setReplaceable();
            setNoPushMobility();
        }

        @Override
        public boolean isSolid() {
            return false;
        }

        @Override
        public boolean blocksLight() {
            return false;
        }

        @Override
        public boolean blocksMovement() {
            return false;
        }
    };

    private static final AxisAlignedBB FILM = new AxisAlignedBB(0, 0, 0, 1, 0.00625, 1);

    public PuddleBlock() {
        super(PUDDLE);
        setRegistryName(PuddleFlood.MOD_ID, "puddle");
        setTranslationKey("puddleflood.puddle");
        setSoundType(PuddleFlood.SOUND_TYPE);
        setHardness(100.0F);
        setLightOpacity(0);
        setTickRandomly(true);
        setDefaultState(blockState.getBaseState().withProperty(NORTH, false).withProperty(EAST, false)
                .withProperty(SOUTH, false).withProperty(WEST, false));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, NORTH, EAST, SOUTH, WEST);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return 0;
    }

    @Override
    public IBlockState getActualState(IBlockState state, IBlockAccess world, BlockPos pos) {
        return state.withProperty(NORTH, attachesTo(pos.north(), world))
                .withProperty(SOUTH, attachesTo(pos.south(), world))
                .withProperty(WEST, attachesTo(pos.west(), world))
                .withProperty(EAST, attachesTo(pos.east(), world));
    }

    public static boolean attachesTo(BlockPos pos, IBlockAccess world) {
        final IBlockState state = world.getBlockState(pos);
        return state.getBlock() instanceof PuddleBlock
                || state.isOpaqueCube()
                || !BlockPlacementUtil.isSolidSurface(world, pos.down());
    }

    @Override
    public void neighborChanged(IBlockState state, World world, BlockPos pos, Block block, BlockPos from) {
        if (from.equals(pos.down()) && world.isAirBlock(from)) world.setBlockToAir(pos);
    }

    @Override
    public void updateTick(World world, BlockPos pos, IBlockState state, Random rand) {
        dry(world, pos);
    }

    /** random tick, server or client (client-only rain puddles are ticked by ClientPuddles) */
    public void dry(World world, BlockPos pos) {
        if (!WeatherCompat.isRaining(world, pos)) world.setBlockState(pos, net.minecraft.init.Blocks.AIR.getDefaultState(), world.isRemote ? 2 : 3);
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        return NULL_AABB;
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
        return FILM;
    }

    @Override
    public boolean canCollideCheck(IBlockState state, boolean hitIfLiquid) {
        return false;
    }

    @Override
    public boolean isPassable(IBlockAccess world, BlockPos pos) {
        return true;
    }

    @Override
    public boolean isReplaceable(IBlockAccess world, BlockPos pos) {
        return true;
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return false;
    }

    @Override
    public BlockFaceShape getBlockFaceShape(IBlockAccess world, IBlockState state, BlockPos pos, EnumFacing face) {
        return BlockFaceShape.UNDEFINED;
    }

    @Override
    public Item getItemDropped(IBlockState state, Random rand, int fortune) {
        return net.minecraft.init.Items.AIR;
    }

    @Override
    public int quantityDropped(Random random) {
        return 0;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public BlockRenderLayer getRenderLayer() {
        return BlockRenderLayer.TRANSLUCENT;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean shouldSideBeRendered(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
        return side == EnumFacing.UP || super.shouldSideBeRendered(state, world, pos, side);
    }
}
