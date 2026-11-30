package com.doradux.tradesearchcycler;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

/** Client-only preferences. Disabling leaves the original merchant screen untouched. */
final class ClientConfig {
    private static final ForgeConfigSpec SPEC;
    private static final ForgeConfigSpec.BooleanValue ENABLED;
    private static final ForgeConfigSpec.BooleanValue START_COLLAPSED;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        ENABLED = builder.comment("Enable the enchantment search GUI in villager trading.")
                .define("enabled", true);
        START_COLLAPSED = builder.comment("Start with only the expand button visible.")
                .define("startCollapsed", false);
        SPEC = builder.build();
    }

    static void register(FMLJavaModLoadingContext context) {
        context.registerConfig(ModConfig.Type.CLIENT, SPEC);
        context.registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory(SettingsScreen::new));
    }

    static boolean enabled() { return !SPEC.isLoaded() || ENABLED.get(); }
    static boolean startCollapsed() { return SPEC.isLoaded() && START_COLLAPSED.get(); }

    private static Component tr(String key, Object... args) {
        return Component.translatable("trade_search_cycler.config." + key, args);
    }

    private static final class SettingsScreen extends Screen {
        private final Screen parent;
        private boolean enabled = ClientConfig.enabled();
        private boolean collapsed = ClientConfig.startCollapsed();
        private Button collapsedButton;

        SettingsScreen(Screen parent) {
            super(tr("title"));
            this.parent = parent;
        }

        private Component value(String key, boolean value) {
            return tr(key, Component.translatable(value ? "options.on" : "options.off"));
        }

        @Override
        protected void init() {
            int x = width / 2 - 120;
            int y = height / 2 - 35;
            addRenderableWidget(Button.builder(value("enabled", enabled), button -> {
                enabled = !enabled;
                button.setMessage(value("enabled", enabled));
                collapsedButton.active = enabled;
            }).bounds(x, y, 240, 20).build());
            collapsedButton = addRenderableWidget(Button.builder(value("collapsed", collapsed), button -> {
                collapsed = !collapsed;
                button.setMessage(value("collapsed", collapsed));
            }).bounds(x, y + 24, 240, 20).build());
            collapsedButton.active = enabled;
            addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> {
                if (SPEC.isLoaded()) {
                    ENABLED.set(enabled);
                    START_COLLAPSED.set(collapsed);
                    SPEC.save();
                }
                onClose();
            }).bounds(x, y + 56, 240, 20).build());
        }

        @Override
        public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            extractBackground(graphics, mouseX, mouseY, partialTick);
            graphics.centeredText(font, title, width / 2, height / 2 - 58, 0xFFFFFFFF);
            super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        }

        @Override
        public void onClose() { PlatformScreen.open(minecraft, parent); }
    }
}
