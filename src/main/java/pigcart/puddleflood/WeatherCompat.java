package pigcart.puddleflood;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.fml.common.Loader;

import java.lang.reflect.Method;

/**
 * Rain as the weather mods in the pack see it (soft compat, reflection only):
 * vanilla rain, Weather2 Remastered local storms, Better Weather local fronts, Serene Seasons temperature.
 */
public final class WeatherCompat {
    private static Method w2Precip, bwRain, bwThunder, ssTemp;
    private static boolean init;

    private WeatherCompat() {
    }

    private static void init() {
        if (init) return;
        init = true;
        try {
            if (Loader.isModLoaded("weather2remaster")) w2Precip = Class.forName("net.mrbt0907.weather2.api.WeatherAPI")
                    .getMethod("isPrecipitatingAt", World.class, BlockPos.class);
        } catch (Throwable t) {
            PuddleFlood.LOGGER.warn("Weather2 compat off: {}", t.toString());
        }
        try {
            if (Loader.isModLoaded("better_weather")) {
                final Class<?> api = Class.forName("paulevs.betterweather.api.WeatherAPI");
                bwRain = api.getMethod("isRaining", World.class, int.class, int.class, int.class);
                bwThunder = api.getMethod("isThundering", World.class, int.class, int.class, int.class);
            }
        } catch (Throwable t) {
            PuddleFlood.LOGGER.warn("Better Weather compat off: {}", t.toString());
        }
        try {
            if (Loader.isModLoaded("sereneseasons")) ssTemp = Class.forName("sereneseasons.season.SeasonASMHelper")
                    .getMethod("getFloatTemperature", World.class, Biome.class, BlockPos.class);
        } catch (Throwable t) {
            PuddleFlood.LOGGER.warn("Serene Seasons compat off: {}", t.toString());
        }
    }

    private static boolean call(Method m, Object... args) {
        if (m == null) return false;
        try {
            return (Boolean) m.invoke(null, args);
        } catch (Throwable t) {
            return false;
        }
    }

    /** it is raining (or storming) around pos, roof or not */
    public static boolean isRaining(World world, BlockPos pos) {
        init();
        return world.isRaining()
                || call(w2Precip, world, pos)
                || call(bwRain, world, pos.getX(), pos.getY(), pos.getZ());
    }

    public static boolean isThundering(World world, BlockPos pos) {
        init();
        return world.isThundering() || call(bwThunder, world, pos.getX(), pos.getY(), pos.getZ());
    }

    /** the biome gets rain, not snow, at pos (seasons included) */
    public static boolean rainsHere(World world, BlockPos pos) {
        init();
        final Biome biome = world.getBiome(pos);
        if (!biome.canRain()) return false;
        float t = biome.getTemperature(pos);
        if (ssTemp != null) {
            try {
                t = (Float) ssTemp.invoke(null, world, biome, pos);
            } catch (Throwable ignored) {
            }
        }
        return t >= 0.15F;
    }
}
