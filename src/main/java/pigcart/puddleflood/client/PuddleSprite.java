package pigcart.puddleflood.client;

import net.minecraft.client.renderer.texture.PngSizeInfo;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;

import java.util.function.Function;

/**
 * The puddle film texture, made at load time from whatever water_still the resource packs give (so it follows the
 * pack): 1.12 water is deep saturated blue and fairly opaque, the original puddles use modern grey water tinted
 * 0x3F76E4. Recolour every frame to the modern water colour with a hint of sky, keep the ripple detail, and make it
 * much thinner (more see-through) than real water.
 */
public class PuddleSprite extends TextureAtlasSprite {
    private static final ResourceLocation WATER = new ResourceLocation("minecraft", "textures/blocks/water_still.png");
    private static final int MODERN_R = 0x3F, MODERN_G = 0x76, MODERN_B = 0xE4;
    private static final int SKY_R = 0xB4, SKY_G = 0xD2, SKY_B = 0xFF;
    static final float SKY = 0.05F, ALPHA = 0.8F;

    public PuddleSprite(String name) {
        super(name);
    }

    @Override
    public boolean hasCustomLoader(IResourceManager manager, ResourceLocation location) {
        return true;
    }

    @Override
    public boolean load(IResourceManager manager, ResourceLocation location, Function<ResourceLocation, TextureAtlasSprite> getter) {
        try (IResource size = manager.getResource(WATER); IResource frames = manager.getResource(WATER)) {
            loadSprite(PngSizeInfo.makeFromResource(size), frames.getMetadata("animation") != null);
            loadSpriteFrames(frames, net.minecraft.client.Minecraft.getMinecraft().gameSettings.mipmapLevels + 1);
        } catch (Exception e) {
            return true; // leaves the missing texture, never crashes the stitch
        }
        long sum = 0, n = 0;
        for (int[][] f : framesTextureData) for (int c : f[0]) { sum += (c >> 16 & 255) + (c >> 8 & 255); n++; }
        final float mean = Math.max(1, sum / (float) Math.max(1, n));
        for (int[][] f : framesTextureData) {
            final int[] px = f[0];
            for (int i = 0; i < px.length; i++) px[i] = recolor(px[i], mean);
        }
        return false;
    }

    /** one pixel: brightness from the source's red+green detail, modern water colour, sky mixed in, thinner alpha */
    static int recolor(int c, float mean) {
        final float f = Math.max(0.75F, Math.min(1.35F, ((c >> 16 & 255) + (c >> 8 & 255)) / mean));
        final int r = mix(MODERN_R * f, SKY_R), g = mix(MODERN_G * f, SKY_G), b = mix(MODERN_B * f, SKY_B);
        final int a = Math.round((c >>> 24) * ALPHA);
        return a << 24 | r << 16 | g << 8 | b;
    }

    private static int mix(float water, int sky) {
        return Math.min(255, Math.round(water + (sky - water) * SKY));
    }
}
