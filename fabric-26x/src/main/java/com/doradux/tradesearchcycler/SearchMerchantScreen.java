package com.doradux.tradesearchcycler;


import de.maxhenkel.tradecycling.gui.CycleTradesButton;
import net.minecraft.util.Util;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MerchantMenu;
import com.mojang.blaze3d.platform.InputConstants;

import java.util.ArrayList;
import java.util.List;

/** Keeps vanilla trading, slots, tooltips and Trade Cycling's original button. */
public final class SearchMerchantScreen extends MerchantScreen {
    private static final int ROWS = 4;
    private static final int INK = 0xFFEAE5DA;
    private static final int MUTED = 0xFFA3ABA7;
    private static final int ACCENT = 0xFF80D6AD;
    private final List<AbstractWidget> panelWidgets = new ArrayList<>();
    private final List<BookButton> rows = new ArrayList<>();
    private final CycleGate gate = new CycleGate();
    private List<TradeCatalog.Entry> catalog = List.of();
    private final TradePalette palette = new TradePalette();
    private Villager villager;
    private MerchantOffers lastOffers;
    private boolean catalogueInitialized, catalogueIncomplete;
    private int lastMerchantLevel = -1, lastMerchantXp = -1;
    private List<TradeCatalog.Entry> filtered = List.of();
    private TradeCatalog.Entry selected;
    private EditBox search;
    private Button previous, next, stop, toggle;
    private SearchLayout layout;
    private int offset, actualWidth, badgeY, badgeHeight;
    private boolean panelOpen, panelInitialized, running, found, panelPress;
    private String state = "idle";
    private long lastAttemptMillis;

    public SearchMerchantScreen(MerchantMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    private static Component tr(String key, Object... args) {
        return Component.translatable("trade_search_cycler." + key, args);
    }

    @Override
    protected void init() {
        String query = search == null ? "" : search.getValue();
        super.init();
        actualWidth = width;
        layout = SearchLayout.of(width, imageWidth);
        if (!panelInitialized) {
            panelOpen = !layout.compact() && !ClientConfig.startCollapsed();
            panelInitialized = true;
        }
        int shift = layout.merchantX(panelOpen, width, imageWidth) - leftPos;
        leftPos += shift;
        // Vanilla offer hitboxes must move together with the inventory slots/background.
        for (var child : children()) {
            if (child instanceof AbstractWidget widget) widget.setX(widget.getX() + shift);
        }
        panelWidgets.clear();
        rows.clear();
        if (!catalogueInitialized) {
            villager = MerchantContext.consume();
            palette.load(villager);
            rebuildCatalog();
            catalogueInitialized = true;
        }
        int x = layout.panelX(), w = layout.panelWidth();
        search = new EditBox(font, x + 8, topPos + 25, w - 16, 18, tr("trade_search"));
        search.setHint(tr("trade_search"));
        search.setMaxLength(100);
        search.setTextColor(INK);
        search.setResponder(this::filter);
        addPanelWidget(search);
        for (int i = 0; i < ROWS; i++) {
            BookButton row = new BookButton(x + 6, topPos + 57 + i * 21, w - 12);
            rows.add(row);
            addPanelWidget(row);
        }
        previous = Button.builder(Component.literal("<"), button -> page(-ROWS))
                .bounds(x + 6, topPos + imageHeight - 21, 18, 15).build();
        next = Button.builder(Component.literal(">"), button -> page(ROWS))
                .bounds(x + w - 24, topPos + imageHeight - 21, 18, 15).build();
        previous.setTooltip(Tooltip.create(tr("previous")));
        next.setTooltip(Tooltip.create(tr("next")));
        addPanelWidget(previous);
        addPanelWidget(next);

        int below = height - (topPos + imageHeight + 6) - 4;
        badgeHeight = below >= 48 ? 48 : 26;
        badgeY = below >= badgeHeight ? topPos + imageHeight + 6 : Math.max(2, topPos - badgeHeight - 6);
        stop = Button.builder(tr("stop"), button -> stopSearch("cancelled"))
                .bounds(x + w - 52, badgeY + 6, 46, 16).build();
        addPanelWidget(stop);
        toggle = addWidget(Button.builder(Component.empty(), button -> togglePanel())
                .bounds(4, 4, 18, 18).build());
        positionToggle();
        search.setValue(query);
        filter(query);
    }

    private void positionToggle() {
        if (panelOpen) {
            toggle.setX(layout.panelX() + layout.panelWidth() - 22);
            toggle.setY(topPos + 4);
        } else {
            toggle.setX(leftPos >= 24 ? leftPos - 22 : 4);
            toggle.setY(leftPos >= 24 ? topPos : 4);
        }
        toggle.setMessage(Component.literal(panelOpen ? "−" : "+"));
        toggle.setTooltip(Tooltip.create(tr(panelOpen ? "collapse" : "expand")));
    }

    private void togglePanel() {
        // No invisible automatic trade cycling or keyboard focus while collapsed.
        search.setFocused(false);
        setFocused(null);
        panelOpen = !panelOpen;
        if (!panelOpen && running) stopSearch("cancelled");
        int nextX = layout.merchantX(panelOpen, actualWidth, imageWidth);
        int shift = nextX - leftPos;
        leftPos = nextX;
        for (var child : children()) {
            if (child instanceof AbstractWidget widget && widget != toggle && !panelWidgets.contains(widget)) {
                widget.setX(widget.getX() + shift);
            }
        }
        positionToggle();
        updateRows();
    }

    private <T extends AbstractWidget> T addPanelWidget(T widget) {
        panelWidgets.add(widget);
        return addWidget(widget);
    }

    private void filter(String query) {
        String needle = TradeCatalog.normalize(query);
        filtered = catalog.stream().filter(book -> book.searchText().contains(needle)).toList();
        offset = 0;
        updateRows();
    }

    private void page(int delta) {
        int max = Math.max(0, ((filtered.size() - 1) / ROWS) * ROWS);
        offset = Math.max(0, Math.min(max, offset + delta));
        updateRows();
    }

    private boolean entryLocked(TradeCatalog.Entry entry) {
        return !TradeRules.canCycle(entry.level(), menu.getTraderLevel(), menu.getTraderXp());
    }

    private void updateRows() {
        if (search == null || previous == null) return;
        search.visible = panelOpen;
        for (int i = 0; i < rows.size(); i++) {
            BookButton row = rows.get(i);
            row.book = offset + i < filtered.size() ? filtered.get(offset + i) : null;
            row.visible = panelOpen && row.book != null;
            row.active = row.visible && !entryLocked(row.book);
            row.setMessage(row.book == null ? Component.empty() : Component.literal(row.book.label()));
        }
        previous.visible = next.visible = panelOpen;
        previous.active = offset > 0;
        next.active = offset + ROWS < filtered.size();
        stop.visible = panelOpen && running;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        // 1.20.1 MerchantScreen recalculates its centre in render/renderBg instead of using leftPos.
        // Give only vanilla rendering the corresponding virtual width; restore before Forge/JEI events.
        width = imageWidth + 2 * leftPos;
        boolean overPanel = inPanel(mouseX, mouseY) || toggle.isMouseOver(mouseX, mouseY);
        try { super.extractRenderState(graphics, overPanel ? -1000 : mouseX, overPanel ? -1000 : mouseY, partialTick); }
        finally { width = actualWidth; }
        if (!panelOpen) {
            graphics.nextStratum();
            toggle.extractRenderState(graphics, mouseX, mouseY, partialTick);

            return;
        }
        graphics.nextStratum();
        int x = layout.panelX(), w = layout.panelWidth();
        frame(graphics, x, topPos, w, imageHeight);
        graphics.text(font, font.plainSubstrByWidth(tr("trade_title").getString(), w - 32),
                x + 8, topPos + 9, INK, false);
        graphics.text(font, tr("available", filtered.size()), x + 8, topPos + 47, MUTED, false);
        String page = filtered.isEmpty() ? "0 / 0"
                : (offset + 1) + "–" + Math.min(offset + ROWS, filtered.size()) + " / " + filtered.size();
        graphics.centeredText(font, page, x + w / 2, topPos + imageHeight - 17, MUTED);
        if (filtered.isEmpty()) {
            graphics.textWithWordWrap(font, tr("trade_no_results"), x + 10, topPos + 72, w - 20, MUTED);
        }
        renderBadge(graphics);
        for (AbstractWidget widget : panelWidgets) widget.extractRenderState(graphics, mouseX, mouseY, partialTick);
        toggle.extractRenderState(graphics, mouseX, mouseY, partialTick);
        for (BookButton row : rows) {
            if (row.visible && row.book != null && mouseX >= row.getX() && mouseX < row.getX() + row.getWidth()
                    && mouseY >= row.getY() && mouseY < row.getY() + row.getHeight()) {
                List<Component> details = new ArrayList<>(row.book.icon().getTooltipLines(net.minecraft.world.item.Item.TooltipContext.of(Minecraft.getInstance().level), Minecraft.getInstance().player, TooltipFlag.Default.NORMAL));
                details.add(tr("trade_cost", row.book.costA().getCount(), row.book.costA().getHoverName()));
                if (!row.book.costB().isEmpty()) details.add(tr("trade_cost", row.book.costB().getCount(), row.book.costB().getHoverName()));
                if (row.book.level() > 1) details.add(tr("trade_locked", Component.translatable("merchant.level." + row.book.level())));
                else if (row.book.level() == 0) details.add(tr("trade_unknown_level"));
                else if (entryLocked(row.book)) details.add(tr("trade_experienced"));
                else details.add(tr("trade_level_one"));
                if (row.book.icon().is(net.minecraft.world.item.Items.FILLED_MAP)) details.add(tr("trade_map_conditional"));
                graphics.setComponentTooltipForNextFrame(font, details, mouseX, mouseY);
                break;
            }
        }
        if (mouseX >= x + 8 && mouseX < x + w - 24 && mouseY >= topPos + 3 && mouseY < topPos + 22) {
            List<Component> info = new ArrayList<>();
            info.add(tr("trade_profession", getTitle()));
            if (catalogueIncomplete || !Minecraft.getInstance().hasSingleplayerServer()) info.add(tr("trade_catalogue_partial"));
            graphics.setComponentTooltipForNextFrame(font, info, mouseX, mouseY);
        }
        if (mouseX >= x && mouseX < x + w && mouseY >= badgeY && mouseY < badgeY + badgeHeight) {
            List<Component> lines = new ArrayList<>();
            if (selected != null) lines.add(Component.literal(selected.label()));
            lines.add(tr("trade_help." + state));
            graphics.setComponentTooltipForNextFrame(font, lines, mouseX, mouseY);
        }

    }

    private void renderBadge(GuiGraphicsExtractor graphics) {
        int x = layout.panelX(), w = layout.panelWidth();
        frame(graphics, x, badgeY, w, badgeHeight);
        int color = found ? ACCENT : running ? 0xFFEACD85 : MUTED;
        graphics.text(font, tr(state.equals("idle") || state.equals("found") ? "trade_state." + state : state), x + 8, badgeY + 6, color, false);
        if (badgeHeight >= 48) {
            float pulse = Math.max(0, 1f - (Util.getMillis() - lastAttemptMillis) / 220f);
            smallText(graphics, Integer.toString(gate.attempts()), x + 8, badgeY + 23, INK, 1.25f + pulse * 0.15f);
            int numberWidth = (int) (font.width(Integer.toString(gate.attempts())) * 1.4f);
            smallText(graphics, tr("attempts").getString(), x + numberWidth + 14, badgeY + 28, MUTED, 0.8f);
        } else {
            smallText(graphics, tr("count", gate.attempts()).getString(), x + 8, badgeY + 16, INK, 0.7f);
        }
        if (running) {
            int travel = w - 28;
            int position = (int) ((Util.getMillis() % 1600) / 1600.0 * travel);
            graphics.fill(x + 4, badgeY + badgeHeight - 3, x + w - 4, badgeY + badgeHeight - 2, 0xFF30463E);
            graphics.fill(x + 4 + position, badgeY + badgeHeight - 3,
                    x + 24 + position, badgeY + badgeHeight - 2, ACCENT);
        }
    }

    private void frame(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        g.fill(x + 2, y + 2, x + w + 2, y + h + 2, 0x66000000);
        g.fill(x, y, x + w, y + h, palette.color(0.13f, 0x101010));
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, palette.color(0.35f, 0x252525));
        g.fill(x + 2, y + 2, x + w - 2, y + h - 2, palette.color(0.24f, 0x191919));
        g.fill(x + 2, y + 2, x + w - 2, y + 3, palette.color(0.65f, 0x777777));
    }

    private void smallText(GuiGraphicsExtractor g, String text, int x, int y, int color, float scale) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(scale, scale);
        g.text(font, text, 0, 0, color, false);
        g.pose().popMatrix();
    }

    public boolean handleSearchKey(KeyEvent event) {
        int key = event.key();
        if (search == null || !panelOpen || !search.isFocused()) return false;
        if (key == InputConstants.KEY_ESCAPE) {
            search.setFocused(false);
            setFocused(null);
            return true;
        }
        if (key == InputConstants.KEY_RETURN || key == InputConstants.KEY_NUMPADENTER) {
            filtered.stream().skip(offset).limit(ROWS).filter(e -> !entryLocked(e)).findFirst().ifPresent(this::select);
            return true;
        }
        if (key == InputConstants.KEY_DOWN || key == InputConstants.KEY_PAGEDOWN) { page(ROWS); return true; }
        if (key == InputConstants.KEY_UP || key == InputConstants.KEY_PAGEUP) { page(-ROWS); return true; }
        if (key == InputConstants.KEY_TAB) {
            search.setFocused(false);
            if (!rows.isEmpty() && rows.get(0).visible) setFocused(rows.get(0));
            return true;
        }
        // EditBox returns false for printable key-downs (characters arrive separately).
        // Still consume them: otherwise E closes the menu, Q drops and number keys move items.
        search.keyPressed(event);
        return true;
    }

    boolean handleSearchCharacter(CharacterEvent event) {
        if (search == null || !panelOpen || !search.isFocused()) return false;
        search.charTyped(event);
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        return handleSearchKey(event) || super.keyPressed(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        return handleSearchCharacter(event) || super.charTyped(event);
    }

    private boolean inPanel(double x, double y) {
        return panelOpen && x >= layout.panelX() && x < layout.panelX() + layout.panelWidth()
                && ((y >= topPos && y < topPos + imageHeight) || (y >= badgeY && y < badgeY + badgeHeight));
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double x = event.x(), y = event.y();
        if (toggle.isMouseOver(x, y)) {
            panelPress = true;
            toggle.mouseClicked(event, doubleClick);
            return true;
        }
        panelPress = inPanel(x, y);
        if (panelPress) {
            for (AbstractWidget widget : panelWidgets) {
                if (widget.mouseClicked(event, doubleClick)) {
                    setFocused(widget);
                    return true;
                }
            }
            search.setFocused(false);
            setFocused(null);
            return true; // Never drop a carried stack through the catalogue's background.
        }
        search.setFocused(false);
        width = imageWidth + 2 * leftPos;
        try { return super.mouseClicked(event, doubleClick); }
        finally { width = actualWidth; }
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (panelPress) {
            panelPress = false;
            toggle.mouseReleased(event);
            for (AbstractWidget widget : panelWidgets) widget.mouseReleased(event);
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (panelPress) {
            if (search.isFocused()) search.mouseDragged(event, dx, dy);
            return true;
        }
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double horizontal, double delta) {
        if (inPanel(x, y)) {
            if (delta != 0) page(delta > 0 ? -ROWS : ROWS);
            return true;
        }
        return super.mouseScrolled(x, y, horizontal, delta);
    }

    private void rebuildCatalog() {
        var result = TradeCatalog.build(villager, menu.getOffers());
        catalog = result.entries();
        catalogueIncomplete = result.incomplete();
        lastOffers = menu.getOffers();
    }

    private void select(TradeCatalog.Entry book) {
        if (entryLocked(book)) return;
        if (book.book() != null && !BookCatalog.tradeable(book.book())) {
            rebuildCatalog();
            filter(search.getValue());
            return;
        }
        selected = book;
        found = false;
        running = true;
        state = "searching";
        gate.restartCount();
        search.setFocused(false);
        setFocused(null);
        updateSearch();
        updateRows();
    }

    @Override
    protected void containerTick() {
        super.containerTick();

        if (catalogueInitialized && lastOffers != menu.getOffers()) {
            catalog = TradeCatalog.withObserved(catalog, menu.getOffers());
            lastOffers = menu.getOffers();
            String needle = TradeCatalog.normalize(search.getValue());
            filtered = catalog.stream().filter(e -> e.searchText().contains(needle)).toList();
            offset = Math.min(offset, Math.max(0, ((filtered.size() - 1) / ROWS) * ROWS));
            updateRows();
        }
        if (lastMerchantLevel != menu.getTraderLevel() || lastMerchantXp != menu.getTraderXp()) {
            lastMerchantLevel = menu.getTraderLevel();
            lastMerchantXp = menu.getTraderXp();
            updateRows();
        }
        if (running) {
            gate.tick();
            updateSearch();
        }
    }

    private void updateSearch() {
        if (!running || selected == null) return;
        var offers = menu.getOffers();
        if (entryLocked(selected) || (selected.book() != null && !BookCatalog.tradeable(selected.book()))) { stopSearch("unavailable"); return; }
        if (gate.pending(offers)) {
            if (gate.timedOut(offers)) {
                gate.expire();
                stopSearch("timeout");
            }
            return;
        }
        if (TradeCatalog.contains(offers, selected)) {
            found = true;
            stopSearch("found");
            return;
        }
        // Trade Cycling disallows experienced/non-villager merchants and active trade inputs.
        if (!CycleTradesButton.canCycle(menu) || menu.getSlot(0).hasItem() || menu.getSlot(1).hasItem()) {
            state = "blocked";
            return;
        }
        state = "searching";
        if (gate.ready(offers)) {
            PlatformCycling.send();
            gate.sent(offers);
            lastAttemptMillis = Util.getMillis();
        }
    }

    private void stopSearch(String reason) {
        running = false;
        state = reason;
        updateRows();
    }

    @Override
    public void removed() {
        running = false;
        palette.close();
        super.removed();
    }

    private final class BookButton extends AbstractButton {
        private TradeCatalog.Entry book;
        BookButton(int x, int y, int width) { super(x, y, width, 20, Component.empty()); }
        @Override public void onPress(InputWithModifiers input) { if (book != null) select(book); }
        @Override protected void updateWidgetNarration(NarrationElementOutput output) { defaultButtonNarrationText(output); }
        @Override public void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
            if (book == null) return;
            boolean chosen = selected != null && selected.id().equals(book.id());
            int background = entryLocked(book) ? 0xFF323232 : isHoveredOrFocused() ? palette.color(0.48f, 0x3A3A3A) : chosen ? palette.color(0.40f, 0x343434) : palette.color(0.26f, 0x252525);
            g.fill(getX(), getY(), getX() + getWidth(), getY() + getHeight(), background);
            if (chosen) g.fill(getX(), getY(), getX() + 2, getY() + getHeight(), ACCENT);
            if (entryLocked(book)) palette.renderGray(g, book.icon(), getX() + 3, getY() + 2);
            else g.item(book.icon(), getX() + 3, getY() + 2);
            String title = font.plainSubstrByWidth(book.label(), getWidth() - (entryLocked(book) ? 40 : 28));
            if (!title.equals(book.label())) title = font.plainSubstrByWidth(book.label(), getWidth() - (entryLocked(book) ? 47 : 35)) + "…";
            g.text(font, title, getX() + 23, getY() + 2, entryLocked(book) ? 0xFFB1B1B1 : chosen ? ACCENT : INK, false);
            String detail = book.level() == 0 ? tr("trade_unknown_short").getString() : Component.translatable("merchant.level." + book.level()).getString() + " | " + book.modName();
            String source = font.plainSubstrByWidth(detail, (int) ((getWidth() - (entryLocked(book) ? 39 : 27)) / 0.65f));
            smallText(g, source, getX() + 23, getY() + 12, MUTED, 0.65f);
            if (entryLocked(book)) {
                int lx = getX() + getWidth() - 11, ly = getY() + 5;
                g.fill(lx + 2, ly, lx + 6, ly + 1, 0xFFB0B0B0);
                g.fill(lx + 1, ly + 1, lx + 2, ly + 5, 0xFFB0B0B0);
                g.fill(lx + 6, ly + 1, lx + 7, ly + 5, 0xFFB0B0B0);
                g.fill(lx, ly + 4, lx + 8, ly + 10, 0xFFB0B0B0);
                g.fill(lx + 3, ly + 6, lx + 5, ly + 9, 0xFF424242);
            }
        }
    }
}
