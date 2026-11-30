package com.doradux.tradesearchcycler;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiComponent;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import java.util.*;

final class TradePalette {
    private final Map<ResourceLocation, ResourceLocation> grayTextures = new HashMap<>();
    private static final int NEUTRAL = 0x668576;
    int accent = NEUTRAL;

    void load(Villager villager) {
        accent = NEUTRAL;
        if (villager == null) return;
        try {
            var profession = villager.getVillagerData().getProfession();
            var state = BuiltInRegistries.POINT_OF_INTEREST_TYPE.holders()
                    .filter(profession.heldJobSite())
                    .flatMap(poi -> poi.value().matchingStates().stream())
                    .min(Comparator.comparing(s -> BuiltInRegistries.BLOCK.getKey(s.getBlock()).toString()))
                    .orElse(null);
            if (state == null) return;
            var model = Minecraft.getInstance().getBlockRenderer().getBlockModel(state);
            Set<TextureAtlasSprite> sprites = new LinkedHashSet<>();
            for (Direction side : Direction.values())
                model.getQuads(state, side, RandomSource.create(42)).forEach(q -> sprites.add(q.getSprite()));
            model.getQuads(state, null, RandomSource.create(42)).forEach(q -> sprites.add(q.getSprite()));
            if (sprites.isEmpty()) sprites.add(model.getParticleIcon());
            int[] counts = new int[4096], reds = new int[4096], greens = new int[4096], blues = new int[4096];
            for (var sprite : sprites) {
                try (NativeImage img = read(sprite)) {
                    int w = Math.min(img.getWidth(), sprite.contents().width());
                    int h = Math.min(img.getHeight(), sprite.contents().height());
                    for (int y = 0; y < h; y += Math.max(1, h / 32))
                        for (int x = 0; x < w; x += Math.max(1, w / 32)) {
                            int c = img.getPixelRGBA(x, y);
                            if ((c >>> 24) < 128) continue;
                            int r = c & 255, g = (c >>> 8) & 255, b = (c >>> 16) & 255;
                            int bin = (r >> 4) * 256 + (g >> 4) * 16 + (b >> 4);
                            counts[bin]++; reds[bin] += r; greens[bin] += g; blues[bin] += b;
                        }
                } catch (Exception ignored) { }
            }
            int best = 0;
            for (int i = 1; i < counts.length; i++) if (counts[i] > counts[best]) best = i;
            if (counts[best] > 0) accent = (reds[best] / counts[best] << 16)
                | (greens[best] / counts[best] << 8) | blues[best] / counts[best];
        } catch (RuntimeException | LinkageError ignored) { }
    }

    int color(float strength, int base) {
        int r = Math.round(((base >> 16) & 255) * (1 - strength) + ((accent >> 16) & 255) * strength);
        int g = Math.round(((base >> 8) & 255) * (1 - strength) + ((accent >> 8) & 255) * strength);
        int b = Math.round((base & 255) * (1 - strength) + (accent & 255) * strength);
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    private static NativeImage read(TextureAtlasSprite sprite) throws java.io.IOException {
        ResourceLocation name = sprite.contents().name();
        var location = new ResourceLocation(name.getNamespace(), "textures/" + name.getPath() + ".png");
        try (var stream = Minecraft.getInstance().getResourceManager().open(location)) {
            return NativeImage.read(stream);
        }
    }

    void renderGray(PoseStack g, ItemStack stack, int x, int y) {
        try {
            Minecraft mc = Minecraft.getInstance();
            var sprite = mc.getItemRenderer().getModel(stack, mc.level, mc.player, 0).getParticleIcon();
            var name = sprite.contents().name();
            ResourceLocation texture = grayTextures.get(name);
            if (texture == null && !grayTextures.containsKey(name)) {
                try (NativeImage original = read(sprite)) {
                    NativeImage gray = new NativeImage(16, 16, false);
                    int w = Math.min(original.getWidth(), sprite.contents().width());
                    int h = Math.min(original.getHeight(), sprite.contents().height());
                    for (int iy = 0; iy < 16; iy++) for (int ix = 0; ix < 16; ix++) {
                        int c = original.getPixelRGBA(ix * w / 16, iy * h / 16);
                        int v = (int) (0.2126 * (c & 255) + 0.7152 * ((c >>> 8) & 255) + 0.0722 * ((c >>> 16) & 255));
                        gray.setPixelRGBA(ix, iy, (c & 0xFF000000) | v << 16 | v << 8 | v);
                    }
                    texture = mc.getTextureManager().register("trade_search_gray", new DynamicTexture(gray));
                } catch (Exception ignored) { }
                grayTextures.put(name, texture);
            }
            if (texture != null) {
                RenderSystem.setShaderTexture(0, texture); RenderSystem.enableBlend(); GuiComponent.blit(g, x, y, 0, 0, 16, 16, 16, 16); RenderSystem.disableBlend();
                return;
            }
        } catch (RuntimeException | LinkageError ignored) { }
        GuiComponent.fill(g, x + 2, y + 2, x + 14, y + 14, 0xFF727272);
    }

    void close() {
        for (ResourceLocation id : grayTextures.values())
            if (id != null) Minecraft.getInstance().getTextureManager().release(id);
        grayTextures.clear();
    }
}
