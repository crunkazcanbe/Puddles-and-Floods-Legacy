package pigcart.puddleflood;

import net.minecraftforge.common.config.Config;
import net.minecraftforge.common.config.ConfigManager;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Same options and defaults as the original ConfigData. */
@Config(modid = PuddleFlood.MOD_ID, name = "puddleflood")
@Config.LangKey("puddleflood.title")
@Mod.EventBusSubscriber(modid = PuddleFlood.MOD_ID)
public class PuddleConfig {

    @Config.LangKey("puddleflood.raiseWaterHeight")
    @Config.Comment("Raise the water surface beside a puddle so the two join up")
    public static boolean raiseWaterHeight = true;

    @Config.LangKey("puddleflood.doFloods")
    @Config.Comment("Puddles join up at river/sea level so rivers flood their banks in the rain")
    public static boolean doFloods = true;
    @Config.LangKey("puddleflood.doRainPuddles")
    public static boolean doRainPuddles = true;
    @Config.LangKey("puddleflood.doDripPuddles")
    public static boolean doDripPuddles = true;
    @Config.LangKey("puddleflood.doPotionPuddles")
    public static boolean doPotionPuddles = true;
    @Config.LangKey("puddleflood.doCauldronPuddles")
    public static boolean doCauldronPuddles = true;
    @Config.LangKey("puddleflood.doFlowingWaterPuddles")
    public static boolean doFlowingWaterPuddles = true;
    @Config.LangKey("puddleflood.doMeltingSnowPuddles")
    public static boolean doMeltingSnowPuddles = true;

    @Config.LangKey("puddleflood.range")
    @Config.Comment("Blocks around the player where rain puddles collect and dry")
    @Config.RangeInt(min = 1, max = 512)
    public static int range = 128;
    @Config.LangKey("puddleflood.collectionSpeed")
    @Config.Comment("Spots tried for a new puddle each tick while it rains")
    @Config.RangeInt(min = 0, max = 256)
    public static int collectionSpeed = 4;
    @Config.LangKey("puddleflood.evaporationSpeed")
    @Config.Comment("Spots tried for drying each tick when it is not raining")
    @Config.RangeInt(min = 0, max = 256)
    public static int evaporationSpeed = 8;

    @Config.LangKey("puddleflood.rainLevel")
    @Config.Comment("Puddle coverage during rain (1-255)")
    @Config.RangeInt(min = 1, max = 255)
    @Config.SlidingOption
    public static int rainLevel = 90;
    @Config.LangKey("puddleflood.stormLevel")
    @Config.Comment("Puddle coverage during thunderstorms (1-255)")
    @Config.RangeInt(min = 1, max = 255)
    @Config.SlidingOption
    public static int stormLevel = 130;

    @SubscribeEvent
    public static void onChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
        if (PuddleFlood.MOD_ID.equals(event.getModID())) ConfigManager.sync(PuddleFlood.MOD_ID, Config.Type.INSTANCE);
    }
}
