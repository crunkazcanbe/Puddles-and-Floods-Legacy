package pigcart.puddleflood;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.BiomeDictionary;

public class BlockPlacementUtil {

    public static boolean canFlood(World world, BlockPos pos) {
        return PuddleConfig.doFloods
                && pos.getY() == world.getSeaLevel()
                && !BiomeDictionary.hasType(world.getBiome(pos), BiomeDictionary.Type.BEACH)
                && isUnobstructedFlatSurface(world, pos);
    }

    /** pos is at or above the MOTION_BLOCKING heightmap (precipitation height in 1.12) */
    public static boolean isHighestBlock(World world, BlockPos pos) {
        return world.getPrecipitationHeight(pos).getY() <= pos.getY();
    }

    public static boolean isUnobstructedFlatSurface(World world, BlockPos pos) {
        return world.isAirBlock(pos) && isFlatSurface(world, pos);
    }

    public static boolean isFlatSurface(IBlockAccess world, BlockPos pos) {
        return isSolidSurface(world, pos.down())
                && wouldntDrainTo(world, pos.add(1, -1, 0))
                && wouldntDrainTo(world, pos.add(-1, -1, 0))
                && wouldntDrainTo(world, pos.add(0, -1, -1))
                && wouldntDrainTo(world, pos.add(0, -1, 1));
    }

    public static boolean isSolidSurface(IBlockAccess world, BlockPos pos) {
        return world.getBlockState(pos).isSideSolid(world, pos, EnumFacing.UP);
    }

    public static boolean wouldntDrainTo(IBlockAccess world, BlockPos pos) {
        final IBlockState state = world.getBlockState(pos);
        return state.isFullCube() || state.getMaterial() == Material.WATER;
    }
}
