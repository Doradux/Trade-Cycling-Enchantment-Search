package com.doradux.tradesearchcycler;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.AtomicMoveNotSupportedException;
import java.util.Properties;
import org.slf4j.LoggerFactory;

/** Client-only preferences. Disabling leaves the original merchant screen untouched. */
public final class ClientConfig {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir()
            .resolve("trade_search_cycler.properties");
    private static final Properties PROPERTIES = new Properties();
    static {
        if (Files.isRegularFile(FILE)) {
            try (var input = Files.newInputStream(FILE)) {
                PROPERTIES.load(input);
            } catch (IOException | IllegalArgumentException e) {
                LoggerFactory.getLogger("trade_search_cycler").warn("Could not load client settings", e);
            }
        }
    }

    public static boolean enabled() { return Boolean.parseBoolean(PROPERTIES.getProperty("enabled", "true")); }
    static boolean startCollapsed() { return Boolean.parseBoolean(PROPERTIES.getProperty("startCollapsed", "false")); }

    private static boolean save(boolean enabled, boolean collapsed) {
        var next = new Properties();
        next.setProperty("enabled", Boolean.toString(enabled));
        next.setProperty("startCollapsed", Boolean.toString(collapsed));
        try {
            Files.createDirectories(FILE.getParent());
            Path tmp = Files.createTempFile(FILE.getParent(), "trade_search_cycler", ".tmp");
            try {
                try (var output = Files.newOutputStream(tmp)) {
                    next.store(output, "Trade Cycling: Enchantment Search client settings");
                }
                try { Files.move(tmp, FILE, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING); }
                catch (AtomicMoveNotSupportedException e) {
                    Files.move(tmp, FILE, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally { Files.deleteIfExists(tmp); }
            PROPERTIES.putAll(next);
            return true;
        } catch (IOException e) {
            LoggerFactory.getLogger("trade_search_cycler").warn("Could not save client settings", e);
            return false;
        }
    }

    static Screen settings(Screen parent) { return new SettingsScreen(parent); }

    private static Component tr(String key, Object... args) {
        return new net.minecraft.network.chat.TranslatableComponent("trade_search_cycler.config." + key, args);
    }

    private static final class SettingsScreen extends Screen {
        private final Screen parent;
        private boolean enabled = ClientConfig.enabled();
        private boolean collapsed = ClientConfig.startCollapsed();
        private Button collapsedButton;
        private boolean saveFailed;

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
                saveFailed = !save(enabled, collapsed);
                if (!saveFailed) onClose();
            }));
        }

        @Override
        public void render(PoseStack graphics, int mouseX, int mouseY, float partialTick) {
            renderBackground(graphics);
            GuiComponent.drawCenteredString(graphics, font, title, width / 2, height / 2 - 58, 0xFFFFFF);
            super.render(graphics, mouseX, mouseY, partialTick);
            if (saveFailed) GuiComponent.drawCenteredString(graphics, font, tr("save_failed"), width / 2, height / 2 + 45, 0xFF5555);
        }

        @Override
        public void onClose() { minecraft.setScreen(parent); }
    }
}
