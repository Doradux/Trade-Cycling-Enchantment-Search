package com.doradux.tradesearchcycler;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.ConfigGuiHandler;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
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

    static void register() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, SPEC);
        ModLoadingContext.get().registerExtensionPoint(ConfigGuiHandler.ConfigGuiFactory.class,
                () -> new ConfigGuiHandler.ConfigGuiFactory((minecraft, parent) -> new SettingsScreen(parent)));
    }

    static boolean enabled() { return !SPEC.isLoaded() || ENABLED.get(); }
    static boolean startCollapsed() { return SPEC.isLoaded() && START_COLLAPSED.get(); }

    private static Component tr(String key, Object... args) {
        return new net.minecraft.network.chat.TranslatableComponent("trade_search_cycler.config." + key, args);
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
            return tr(key, new net.minecraft.network.chat.TranslatableComponent(value ? "options.on" : "options.off"));
        }

        @Override
        protected void init() {
            int x = width / 2 - 120;
            int y = height / 2 - 35;
            addRenderableWidget(new Button(x, y, 240, 20, value("enabled", enabled), button -> {
                enabled = !enabled;
                button.setMessage(value("enabled", enabled));
                collapsedButton.active = enabled;
            }));
            collapsedButton = addRenderableWidget(new Button(x, y + 24, 240, 20, value("collapsed", collapsed), button -> {
                collapsed = !collapsed;
                button.setMessage(value("collapsed", collapsed));
            }));
            collapsedButton.active = enabled;
            addRenderableWidget(new Button(x, y + 56, 240, 20, new net.minecraft.network.chat.TranslatableComponent("gui.done"), button -> {
                if (SPEC.isLoaded()) {
                    ENABLED.set(enabled);
                    START_COLLAPSED.set(collapsed);
                    SPEC.save();
                }
                onClose();
            }));
        }

        @Override
        public void render(PoseStack graphics, int mouseX, int mouseY, float partialTick) {
            renderBackground(graphics);
            GuiComponent.drawCenteredString(graphics,font, title, width / 2, height / 2 - 58, 0xFFFFFF);
            super.render(graphics, mouseX, mouseY, partialTick);
        }

        @Override
        public void onClose() { minecraft.setScreen(parent); }
    }
}
