package com.doradux.tradesearchcycler;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import java.util.*;

final class TradePalette {
    private final Map<Identifier, Identifier> grayTextures = new HashMap<>();
    private static final int NEUTRAL = 0x668576;
    int accent = NEUTRAL;

    void load(Villager villager) {
        accent = NEUTRAL;
        if (villager == null) return;
        try {
            var profession = villager.getVillagerData().profession().value();
            var state = BuiltInRegistries.POINT_OF_INTEREST_TYPE.listElements()
                    .filter(profession.heldJobSite())
                    .flatMap(poi -> poi.value().matchingStates().stream())
                    .min(Comparator.comparing(s -> BuiltInRegistries.BLOCK.getKey(s.getBlock()).toString()))
                    .orElse(null);
            if (state == null) return;
            var model = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(state);
            Set<TextureAtlasSprite> sprites = new LinkedHashSet<>();
            var parts = new java.util.ArrayList<net.minecraft.client.renderer.block.dispatch.BlockStateModelPart>(); model.collectParts(RandomSource.create(42), parts); for (var part : parts) {
                for (Direction side : Direction.values())
                    part.getQuads(side).forEach(q -> sprites.add(q.materialInfo().sprite()));
                part.getQuads(null).forEach(q -> sprites.add(q.materialInfo().sprite()));
            }
            if (sprites.isEmpty()) sprites.add(model.particleMaterial().sprite());
            int[] counts = new int[4096], reds = new int[4096], greens = new int[4096], blues = new int[4096];
            for (var sprite : sprites) {
                try (NativeImage img = read(sprite)) {
                    int w = Math.min(img.getWidth(), sprite.contents().width());
                    int h = Math.min(img.getHeight(), sprite.contents().height());
                    for (int y = 0; y < h; y += Math.max(1, h / 32))
                        for (int x = 0; x < w; x += Math.max(1, w / 32)) {
                            int c = img.getPixel(x, y);
                            if ((c >>> 24) < 128) continue;
                            int r = (c >>> 16) & 255, g = (c >>> 8) & 255, b = c & 255;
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
        Identifier name = sprite.contents().name();
        var location = Identifier.fromNamespaceAndPath(name.getNamespace(), "textures/" + name.getPath() + ".png");
        try (var stream = Minecraft.getInstance().getResourceManager().open(location)) {
            return NativeImage.read(stream);
        }
    }

    void renderGray(GuiGraphicsExtractor g, ItemStack stack, int x, int y) {
        try {
            Minecraft mc = Minecraft.getInstance();
            var renderState = new net.minecraft.client.renderer.item.ItemStackRenderState();
            mc.getItemModelResolver().updateForTopItem(renderState, stack, net.minecraft.world.item.ItemDisplayContext.GUI, mc.level, mc.player, 0);
            var sprite = renderState.pickParticleMaterial(RandomSource.create(42)).sprite();
            var name = sprite.contents().name();
            Identifier texture = grayTextures.get(name);
            if (texture == null && !grayTextures.containsKey(name)) {
                try (NativeImage original = read(sprite)) {
                    NativeImage gray = new NativeImage(16, 16, false);
                    int w = Math.min(original.getWidth(), sprite.contents().width());
                    int h = Math.min(original.getHeight(), sprite.contents().height());
                    for (int iy = 0; iy < 16; iy++) for (int ix = 0; ix < 16; ix++) {
                        int c = original.getPixel(ix * w / 16, iy * h / 16);
                        int v = (int) (0.2126 * ((c >>> 16) & 255) + 0.7152 * ((c >>> 8) & 255) + 0.0722 * (c & 255));
                        gray.setPixel(ix, iy, (c & 0xFF000000) | v << 16 | v << 8 | v);
                    }
                    texture = Identifier.fromNamespaceAndPath("trade_search_cycler", "gray/" + name.getNamespace() + "/" + name.getPath());
                    mc.getTextureManager().register(texture, new DynamicTexture(() -> "trade_search_gray", gray));
                } catch (Exception ignored) { }
                grayTextures.put(name, texture);
            }
            if (texture != null) {
                g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, texture, x, y, 0, 0, 16, 16, 16, 16);
                return;
            }
        } catch (RuntimeException | LinkageError ignored) { }
        g.fill(x + 2, y + 2, x + 14, y + 14, 0xFF727272);
    }

    void close() {
        for (Identifier id : grayTextures.values())
            if (id != null) Minecraft.getInstance().getTextureManager().release(id);
        grayTextures.clear();
    }
}
