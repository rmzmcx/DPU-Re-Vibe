package me.superckl.dpu.client;

import java.io.IOException;
import java.io.Reader;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import com.google.gson.JsonParser;

import org.lwjgl.glfw.GLFW;

import me.superckl.dpu.DPUMod;
import me.superckl.dpu.DPURegistries;
import me.superckl.dpu.common.data.ExclusionEntry;
import me.superckl.dpu.common.data.ExcludifierData;
import me.superckl.dpu.common.menu.ExcludifierMenu;
import me.superckl.dpu.common.network.DPUPayloads;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.network.PacketDistributor;

public class ExcludifierScreen extends AbstractContainerScreen<ExcludifierMenu> {

    private static final ResourceLocation BACKGROUND = ResourceLocation.fromNamespaceAndPath(DPUMod.MOD_ID,
            "textures/gui/excludifieractive.png");
    private static final int GRID_COLUMNS = 9;
    private static final int VISIBLE_ROWS = 3;
    private static final int VISIBLE_SLOTS = GRID_COLUMNS * VISIBLE_ROWS;
    private static final int TITLE_COLOR = 0x404040;
    private static final int GUIDE_WIDTH = 148;
    private static final int GUIDE_MIN_WIDTH = 120;
    private static final int GUIDE_HEIGHT = 192;
    private static final int GUIDE_TOP_OFFSET = -24;
    private static final int GUIDE_GAP = 4;
    private static final int GUIDE_PADDING = 12;
    private static final int GUIDE_SCREEN_MARGIN = 4;
    private static final int GUIDE_TITLE_GAP = 3;
    private static final int GUIDE_DIVIDER_GAP = 8;
    private static final int GUIDE_LINE_SPACING = 3;
    private static final int GUIDE_PARAGRAPH_GAP = 10;
    private static final int GUIDE_MIN_PARAGRAPH_GAP = 5;
    private static final int GUIDE_VERTICAL_PADDING = 8;
    private static final String[] GUIDE_STEPS = {"gui.dpu.guide.step1", "gui.dpu.guide.step2",
            "gui.dpu.guide.step3"};

    private final List<SearchEntry> searchIndex = new ArrayList<>();
    private final List<ItemStack> filteredSearch = new ArrayList<>();
    private final List<SelectedEntry> filteredSelected = new ArrayList<>();
    private final Map<String, String> searchAliases = new HashMap<>();
    private final Set<Integer> pendingRemovals = new LinkedHashSet<>();
    private boolean searchAliasesLoaded;
    private boolean searchIndexBuilt;
    private boolean searchMode;
    private int scrollRow;
    private int hoveredTop = -1;
    private String searchText = "";
    private ExcludifierData selectedViewData = ExcludifierData.EMPTY;
    private EditBox searchBox;
    private Button modeButton;
    private Button confirmButton;
    private int guideWidth = GUIDE_MIN_WIDTH;

    public ExcludifierScreen(final ExcludifierMenu menu, final Inventory playerInventory, final Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 195;
        this.imageHeight = 168;
    }

    @Override
    protected void init() {
        super.init();
        this.guideWidth = Math.max(GUIDE_MIN_WIDTH,
                Math.min(GUIDE_WIDTH, this.leftPos - GUIDE_GAP - GUIDE_SCREEN_MARGIN));
        if (!this.searchAllowed())
            this.searchMode = false;

        this.searchBox = new EditBox(this.font, this.leftPos + 82, this.topPos + 6, 87, 9,
                Component.translatable("gui.dpu.search_items"));
        this.searchBox.setBordered(false);
        this.searchBox.setMaxLength(50);
        this.searchBox.setTextColor(0xFFFFFF);
        this.searchBox.setValue(this.searchText);
        this.searchBox.setResponder(this::onSearchChanged);
        this.searchBox.setCanLoseFocus(false);
        this.searchBox.setVisible(true);
        this.addRenderableWidget(this.searchBox);

        this.modeButton = Button.builder(this.modeLabel(), button -> this.toggleMode())
                .bounds(this.leftPos + this.imageWidth - 65, this.topPos - 24, 65, 20)
                .build();
        this.modeButton.visible = this.searchAllowed();
        this.addRenderableWidget(this.modeButton);

        this.confirmButton = Button.builder(Component.translatable("gui.dpu.confirm_remove"), button -> this.confirmRemoval())
                .bounds(this.leftPos, this.topPos - 24, 100, 20)
                .build();
        this.addRenderableWidget(this.confirmButton);

        if (this.searchMode) {
            this.ensureSearchIndex();
            this.setFocused(this.searchBox);
        }
        this.selectedViewData = this.currentData();
        this.onSearchChanged(this.searchText);
    }

    private boolean searchAllowed() {
        return !DPUClientState.noCreativeSearch();
    }

    private Component modeLabel() {
        return Component.translatable(this.searchMode ? "gui.dpu.selected" : "gui.dpu.search");
    }

    private void toggleMode() {
        if (!this.searchAllowed())
            return;
        this.searchMode = !this.searchMode;
        this.pendingRemovals.clear();
        this.scrollRow = 0;
        this.hoveredTop = -1;
        this.searchBox.setVisible(true);
        if (this.searchMode) {
            this.ensureSearchIndex();
            this.setFocused(this.searchBox);
            this.onSearchChanged(this.searchBox.getValue());
        } else {
            this.searchBox.setValue("");
            this.setFocused(this.searchBox);
            this.onSearchChanged("");
        }
        this.modeButton.setMessage(this.modeLabel());
        this.updateConfirmButton();
    }

    private void ensureSearchIndex() {
        if (this.searchIndexBuilt)
            return;
        this.searchIndexBuilt = true;
        final Minecraft minecraft = Minecraft.getInstance();
        this.ensureSearchAliases(minecraft);
        final TooltipFlag flag = minecraft.options.advancedItemTooltips ? TooltipFlag.ADVANCED : TooltipFlag.NORMAL;
        for (final ItemStack shown : CreativeModeTabs.searchTab().getDisplayItems()) {
            if (shown.isEmpty() || shown.is(DPURegistries.EXCLUDIFIER.get()))
                continue;
            final ItemStack stack = shown.copyWithCount(1);
            this.searchIndex.add(new SearchEntry(stack, this.searchableText(stack, flag)));
        }
    }

    private void ensureSearchAliases(final Minecraft minecraft) {
        if (this.searchAliasesLoaded)
            return;
        this.searchAliasesLoaded = true;
        final ResourceLocation location = ResourceLocation.withDefaultNamespace("lang/zh_cn.json");
        try {
            for (final var resource : minecraft.getResourceManager().getResourceStack(location)) {
                try (Reader reader = resource.openAsReader()) {
                    final var root = JsonParser.parseReader(reader);
                    if (!root.isJsonObject())
                        continue;
                    for (final var entry : root.getAsJsonObject().entrySet())
                        if (entry.getValue().isJsonPrimitive() && entry.getValue().getAsJsonPrimitive().isString())
                            this.searchAliases.putIfAbsent(entry.getKey(), entry.getValue().getAsString());
                } catch (final IOException | RuntimeException e) {
                    DPUMod.LOGGER.warn("Unable to read Chinese search aliases from {}", resource.sourcePackId(), e);
                }
            }
        } catch (final RuntimeException e) {
            this.searchAliases.clear();
            DPUMod.LOGGER.warn("Unable to access Chinese search aliases; using the selected game language only", e);
        }
    }

    private String searchableText(final ItemStack stack, final TooltipFlag flag) {
        final Minecraft minecraft = Minecraft.getInstance();
        final StringBuilder text = new StringBuilder();
        for (final Component line : stack.getTooltipLines(Item.TooltipContext.of(minecraft.level), minecraft.player,
                flag))
            text.append(line.getString()).append('\n');
        final String alias = this.searchAliases.get(stack.getItem().getDescriptionId());
        if (alias != null)
            text.append(alias).append('\n');
        return normalizeSearch(text.toString());
    }

    private static String normalizeSearch(final String text) {
        try {
            final String normalized = Normalizer.normalize(text, Normalizer.Form.NFKC);
            final StringBuilder result = new StringBuilder(normalized.length());
            normalized.codePoints().forEach(codePoint -> {
                if (!Character.isWhitespace(codePoint) && !Character.isSpaceChar(codePoint))
                    result.appendCodePoint(Character.toLowerCase(codePoint));
            });
            return result.toString();
        } catch (final RuntimeException e) {
            return text.toLowerCase(Locale.ROOT).trim();
        }
    }

    private void rebuildSearchResults() {
        final String query = normalizeSearch(this.searchText);
        this.filteredSearch.clear();
        for (final SearchEntry entry : this.searchIndex)
            if (query.isEmpty() || entry.searchable().contains(query))
                this.filteredSearch.add(entry.stack());
    }

    private void rebuildSelectedResults(final ExcludifierData data) {
        final String query = normalizeSearch(this.searchText);
        final Minecraft minecraft = Minecraft.getInstance();
        final TooltipFlag flag = minecraft.options.advancedItemTooltips ? TooltipFlag.ADVANCED : TooltipFlag.NORMAL;
        this.filteredSelected.clear();
        for (int i = 0; i < data.entries().size(); i++) {
            final ExclusionEntry entry = data.entries().get(i);
            if (query.isEmpty() || this.searchableText(entry.stack(), flag).contains(query))
                this.filteredSelected.add(new SelectedEntry(i, entry.stack()));
        }
    }

    private void onSearchChanged(final String text) {
        this.searchText = text;
        this.scrollRow = 0;
        if (this.searchMode) {
            this.rebuildSearchResults();
        } else {
            this.selectedViewData = this.currentData();
            this.rebuildSelectedResults(this.selectedViewData);
        }
        this.updateConfirmButton();
    }

    private ExcludifierData currentData() {
        return ExcludifierData.get(this.minecraft.player.getMainHandItem());
    }

    private int maxScroll() {
        final int count = this.searchMode ? this.filteredSearch.size() : this.filteredSelected.size();
        return Math.max(0, (count + GRID_COLUMNS - 1) / GRID_COLUMNS - VISIBLE_ROWS);
    }

    private ItemStack displayedStack(final int cell) {
        if (cell < 0 || cell >= VISIBLE_SLOTS)
            return ItemStack.EMPTY;
        final int index = this.scrollRow * GRID_COLUMNS + cell;
        if (this.searchMode)
            return index < this.filteredSearch.size() ? this.filteredSearch.get(index) : ItemStack.EMPTY;
        return index < this.filteredSelected.size() ? this.filteredSelected.get(index).stack() : ItemStack.EMPTY;
    }

    private int selectedIndexAt(final int cell) {
        if (this.searchMode || cell < 0 || cell >= VISIBLE_SLOTS)
            return -1;
        final int position = this.scrollRow * GRID_COLUMNS + cell;
        return position < this.filteredSelected.size() ? this.filteredSelected.get(position).index() : -1;
    }

    private void updateConfirmButton() {
        if (this.confirmButton == null)
            return;
        this.confirmButton.visible = !this.searchMode;
        this.confirmButton.active = !this.searchMode && !this.pendingRemovals.isEmpty();
    }

    private void confirmRemoval() {
        if (this.searchMode || this.pendingRemovals.isEmpty())
            return;
        final int size = this.currentData().entries().size();
        final List<Integer> indices = this.pendingRemovals.stream().filter(index -> index >= 0 && index < size).toList();
        this.pendingRemovals.clear();
        this.updateConfirmButton();
        if (!indices.isEmpty())
            PacketDistributor.sendToServer(new DPUPayloads.RemoveExclusions(indices));
    }

    private void openSelectedForRemoval(final int index) {
        this.searchMode = false;
        this.searchText = "";
        this.searchBox.setValue("");
        this.filteredSearch.clear();
        this.modeButton.setMessage(this.modeLabel());
        this.setFocused(this.searchBox);
        final ExcludifierData data = this.currentData();
        this.selectedViewData = data;
        this.rebuildSelectedResults(data);
        int position = -1;
        for (int i = 0; i < this.filteredSelected.size(); i++)
            if (this.filteredSelected.get(i).index() == index) {
                position = i;
                break;
            }
        if (position < 0)
            return;
        this.scrollRow = Math.max(0, Math.min(this.maxScroll(), position / GRID_COLUMNS - 1));
        this.pendingRemovals.clear();
        this.pendingRemovals.add(index);
        this.updateConfirmButton();
    }

    private int findHoveredCell(final double mouseX, final double mouseY) {
        final int relativeX = (int) mouseX - this.leftPos - 9;
        final int relativeY = (int) mouseY - this.topPos - 18;
        if (relativeX < 0 || relativeY < 0 || relativeX >= GRID_COLUMNS * 18 || relativeY >= VISIBLE_ROWS * 18)
            return -1;
        if (relativeX % 18 >= 16 || relativeY % 18 >= 16)
            return -1;
        return relativeY / 18 * GRID_COLUMNS + relativeX / 18;
    }

    @Override
    protected void renderBg(final GuiGraphics guiGraphics, final float partialTick, final int mouseX, final int mouseY) {
        final int guideX = this.leftPos - GUIDE_GAP - this.guideWidth;
        final int guideY = this.topPos + GUIDE_TOP_OFFSET;
        TooltipRenderUtil.renderTooltipBackground(guiGraphics, guideX + 4, guideY + 4, this.guideWidth - 8,
                GUIDE_HEIGHT - 8, 0);
        guiGraphics.blit(BACKGROUND, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
    }

    private void renderGuide(final GuiGraphics guiGraphics) {
        final int guideLeft = -GUIDE_GAP - this.guideWidth;
        final int textLeft = guideLeft + GUIDE_PADDING;
        final int textWidth = this.guideWidth - GUIDE_PADDING * 2;
        final Component heading = Component.translatable("gui.dpu.guide.title");
        final List<List<FormattedCharSequence>> paragraphs = new ArrayList<>(GUIDE_STEPS.length);
        for (final String key : GUIDE_STEPS)
            paragraphs.add(this.font.split(Component.translatable(key), textWidth));

        int lineSpacing = GUIDE_LINE_SPACING;
        int paragraphGap = GUIDE_PARAGRAPH_GAP;
        final int maxHeight = GUIDE_HEIGHT - GUIDE_VERTICAL_PADDING * 2;
        int contentHeight = this.guideContentHeight(paragraphs, lineSpacing, paragraphGap);
        while (contentHeight > maxHeight && lineSpacing > 0) {
            lineSpacing--;
            contentHeight = this.guideContentHeight(paragraphs, lineSpacing, paragraphGap);
        }
        while (contentHeight > maxHeight && paragraphGap > GUIDE_MIN_PARAGRAPH_GAP) {
            paragraphGap--;
            contentHeight = this.guideContentHeight(paragraphs, lineSpacing, paragraphGap);
        }

        int y = GUIDE_TOP_OFFSET + (GUIDE_HEIGHT - contentHeight) / 2;
        final int titleX = guideLeft + (this.guideWidth - this.font.width(heading)) / 2;
        guiGraphics.drawString(this.font, heading, titleX, y, 0xFFD27D, false);
        y += this.font.lineHeight + GUIDE_TITLE_GAP;
        guiGraphics.fill(textLeft + 3, y, textLeft + textWidth, y + 1, 0xFF777B86);
        y += 1 + GUIDE_DIVIDER_GAP;
        for (int p = 0; p < paragraphs.size(); p++) {
            final List<FormattedCharSequence> lines = paragraphs.get(p);
            for (int i = 0; i < lines.size(); i++) {
                final FormattedCharSequence line = lines.get(i);
                guiGraphics.drawString(this.font, line, textLeft, y, 0xE8E8E8, false);
                if (i + 1 < lines.size())
                    y += this.font.lineHeight + lineSpacing;
            }
            if (p + 1 < paragraphs.size())
                y += this.font.lineHeight + paragraphGap;
        }
    }

    private int guideContentHeight(final List<List<FormattedCharSequence>> paragraphs, final int lineSpacing,
            final int paragraphGap) {
        int height = this.font.lineHeight + GUIDE_TITLE_GAP + 1 + GUIDE_DIVIDER_GAP;
        for (final List<FormattedCharSequence> lines : paragraphs)
            height += lines.size() * this.font.lineHeight + Math.max(0, lines.size() - 1) * lineSpacing;
        return height + Math.max(0, paragraphs.size() - 1) * paragraphGap;
    }

    @Override
    protected void renderLabels(final GuiGraphics guiGraphics, final int mouseX, final int mouseY) {
        this.renderGuide(guiGraphics);
        final Component title = Component.translatable(this.searchMode ? "gui.dpu.search_items" : "gui.dpu.selected_items");
        guiGraphics.drawString(this.font, title, 7, 6, TITLE_COLOR, false);
        guiGraphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, TITLE_COLOR, false);

        final ExcludifierData data = this.currentData();
        if (!this.searchMode && data.disabled())
            guiGraphics.drawString(this.font, Component.translatable("tooltip.dpu.excludifier.disabled"), 108, 6, 0xB00000,
                    false);

        for (int cell = 0; cell < VISIBLE_SLOTS; cell++) {
            final ItemStack stack = this.displayedStack(cell);
            if (stack.isEmpty())
                continue;
            final int x = 9 + cell % GRID_COLUMNS * 18;
            final int y = 18 + cell / GRID_COLUMNS * 18;
            if (cell == this.hoveredTop && this.menu.getCarried().isEmpty())
                guiGraphics.fill(x, y, x + 16, y + 16, 0x80FFFFFF);

            guiGraphics.renderItem(stack, x, y, cell + this.scrollRow * GRID_COLUMNS);
            guiGraphics.renderItemDecorations(this.font, stack, x, y);

            final int entryIndex = this.searchMode ? data.indexOf(stack) : this.selectedIndexAt(cell);
            final boolean pending = !this.searchMode && entryIndex >= 0 && this.pendingRemovals.contains(entryIndex);
            if (this.searchMode && entryIndex >= 0)
                guiGraphics.fill(x, y, x + 16, y + 16, 0x3344DD44);
            if (pending)
                guiGraphics.fill(x, y, x + 16, y + 16, 0x44FF0000);
        }

        final int maxScroll = this.maxScroll();
        final int scrollY = 18 + (maxScroll == 0 ? 0 : (int) Math.round((double) this.scrollRow / maxScroll * 37.0D));
        guiGraphics.blit(BACKGROUND, 175, scrollY, 195.0F, maxScroll > 0 ? 56.0F : 71.0F, 12, 15, 256, 256);
    }

    @Override
    public void render(final GuiGraphics guiGraphics, final int mouseX, final int mouseY, final float partialTick) {
        final ExcludifierData data = this.currentData();
        if (data != this.selectedViewData) {
            this.selectedViewData = data;
            if (!this.searchMode) {
                this.pendingRemovals.removeIf(index -> index < 0 || index >= data.entries().size());
                this.rebuildSelectedResults(data);
            }
        }
        this.scrollRow = Math.min(this.scrollRow, this.maxScroll());
        this.updateConfirmButton();
        this.hoveredTop = this.findHoveredCell(mouseX, mouseY);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        this.renderDeleteMarks(guiGraphics);
        if (this.hoveredTop >= 0 && this.menu.getCarried().isEmpty()) {
            final ItemStack stack = this.displayedStack(this.hoveredTop);
            if (!stack.isEmpty())
                guiGraphics.renderTooltip(this.font, stack, mouseX, mouseY);
        }
    }

    private void renderDeleteMarks(final GuiGraphics guiGraphics) {
        if (!DPUClientState.allowDelete())
            return;
        final ExcludifierData data = this.currentData();
        for (int cell = 0; cell < VISIBLE_SLOTS; cell++) {
            final ItemStack stack = this.displayedStack(cell);
            if (stack.isEmpty())
                continue;
            final int entryIndex = this.searchMode ? data.indexOf(stack) : this.selectedIndexAt(cell);
            if (entryIndex < 0 || entryIndex >= data.entries().size() || !data.entries().get(entryIndex).delete())
                continue;
            final int x = this.leftPos + 9 + cell % GRID_COLUMNS * 18;
            final int y = this.topPos + 18 + cell / GRID_COLUMNS * 18;
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(0.0F, 0.0F, 300.0F);
            guiGraphics.drawString(this.font, "x", x + 10, y + 8, 0xFF0000, false);
            guiGraphics.pose().popPose();
        }
    }

    @Override
    public boolean mouseClicked(final double mouseX, final double mouseY, final int button) {
        this.hoveredTop = this.findHoveredCell(mouseX, mouseY);
        if (this.hoveredTop >= 0 && (button == 0 || button == 1) && this.menu.getCarried().isEmpty()) {
            this.handleGridClick(this.hoveredTop, button);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void handleGridClick(final int cell, final int button) {
        final ItemStack stack = this.displayedStack(cell);
        if (stack.isEmpty())
            return;
        final ExcludifierData data = this.currentData();
        if (this.searchMode) {
            final int existing = data.indexOf(stack);
            if (button == 0) {
                if (existing >= 0)
                    this.openSelectedForRemoval(existing);
                else
                    PacketDistributor.sendToServer(new DPUPayloads.AddExclusion(stack.copyWithCount(1), false, true));
            } else if (DPUClientState.allowDelete()) {
                if (existing >= 0)
                    PacketDistributor.sendToServer(new DPUPayloads.SetDeletion(existing,
                            !data.entries().get(existing).delete()));
                else
                    PacketDistributor.sendToServer(new DPUPayloads.AddExclusion(stack.copyWithCount(1), true, true));
            }
            return;
        }

        final int index = this.selectedIndexAt(cell);
        if (index < 0 || index >= data.entries().size())
            return;
        if (button == 0) {
            if (!this.pendingRemovals.remove(index))
                this.pendingRemovals.add(index);
            this.updateConfirmButton();
        } else if (DPUClientState.allowDelete()) {
            PacketDistributor.sendToServer(new DPUPayloads.SetDeletion(index, !data.entries().get(index).delete()));
        }
    }

    @Override
    protected void slotClicked(final Slot slot, final int slotId, final int mouseButton, final ClickType type) {
        if (slot != null && slot.container == this.minecraft.player.getInventory()) {
            if (type == ClickType.QUICK_MOVE) {
                final ItemStack stack = slot.getItem();
                if (!stack.isEmpty())
                    PacketDistributor.sendToServer(new DPUPayloads.AddExclusion(stack.copyWithCount(1), false, false));
                return;
            }
            if (type == ClickType.PICKUP && slot.getContainerSlot() == this.minecraft.player.getInventory().selected
                    && slot.getItem().is(DPURegistries.EXCLUDIFIER.get())) {
                this.onClose();
                return;
            }
        }
        super.slotClicked(slot, slotId, mouseButton, type);
    }

    @Override
    public boolean keyPressed(final int keyCode, final int scanCode, final int modifiers) {
        if (this.searchBox.isFocused() && this.searchBox.canConsumeInput() && keyCode != GLFW.GLFW_KEY_ESCAPE) {
            this.searchBox.keyPressed(keyCode, scanCode, modifiers);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(final char codePoint, final int modifiers) {
        if (this.searchBox != null && this.searchBox.isFocused())
            return this.searchBox.charTyped(codePoint, modifiers);
        return super.charTyped(codePoint, modifiers);
    }

    @Override
    public boolean mouseScrolled(final double mouseX, final double mouseY, final double scrollX, final double scrollY) {
        if (scrollY != 0.0D && this.maxScroll() > 0 && mouseX >= this.leftPos && mouseX < this.leftPos + this.imageWidth
                && mouseY >= this.topPos && mouseY < this.topPos + this.imageHeight) {
            final int nextRow = Math.max(0, Math.min(this.maxScroll(), this.scrollRow - (int) Math.signum(scrollY)));
            if (nextRow != this.scrollRow)
                this.scrollRow = nextRow;
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    private record SearchEntry(ItemStack stack, String searchable) {}
    private record SelectedEntry(int index, ItemStack stack) {}
}
