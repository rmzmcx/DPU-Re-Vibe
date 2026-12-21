package me.superckl.dpu.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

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
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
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

    private final List<SearchEntry> searchIndex = new ArrayList<>();
    private final List<ItemStack> filteredSearch = new ArrayList<>();
    private boolean searchIndexBuilt;
    private boolean searchMode;
    private int scrollRow;
    private int hoveredTop = -1;
    private String searchText = "";
    private EditBox searchBox;
    private Button modeButton;

    public ExcludifierScreen(final ExcludifierMenu menu, final Inventory playerInventory, final Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 195;
        this.imageHeight = 168;
    }

    @Override
    protected void init() {
        super.init();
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
        this.searchBox.setVisible(this.searchMode);
        this.addRenderableWidget(this.searchBox);
        if (this.searchMode)
            this.setFocused(this.searchBox);

        this.modeButton = Button.builder(this.modeLabel(), button -> this.toggleMode())
                .bounds(this.leftPos + this.imageWidth - 65, this.topPos - 24, 65, 20)
                .build();
        this.modeButton.visible = this.searchAllowed();
        this.addRenderableWidget(this.modeButton);

        if (this.searchMode) {
            this.ensureSearchIndex();
            this.onSearchChanged(this.searchBox.getValue());
        } else {
            this.filteredSearch.clear();
        }
        this.scrollRow = Math.min(this.scrollRow, this.maxScroll());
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
        this.scrollRow = 0;
        this.hoveredTop = -1;
        if (this.searchMode) {
            this.ensureSearchIndex();
            this.searchBox.setVisible(true);
            this.searchBox.setCanLoseFocus(false);
            this.setFocused(this.searchBox);
            this.onSearchChanged(this.searchBox.getValue());
        } else {
            this.searchText = "";
            this.searchBox.setValue("");
            this.setFocused(null);
            this.searchBox.setVisible(false);
            this.filteredSearch.clear();
        }
        this.modeButton.setMessage(this.modeLabel());
    }

    private void ensureSearchIndex() {
        if (this.searchIndexBuilt)
            return;
        this.searchIndexBuilt = true;
        final Minecraft minecraft = Minecraft.getInstance();
        final TooltipFlag flag = minecraft.options.advancedItemTooltips ? TooltipFlag.ADVANCED : TooltipFlag.NORMAL;
        for (final ItemStack shown : CreativeModeTabs.searchTab().getDisplayItems()) {
            if (shown.isEmpty() || shown.is(DPURegistries.EXCLUDIFIER.get()))
                continue;
            final ItemStack stack = shown.copyWithCount(1);
            final StringBuilder searchable = new StringBuilder();
            for (final Component line : stack.getTooltipLines(Item.TooltipContext.of(minecraft.level), minecraft.player,
                    flag))
                searchable.append(line.getString()).append('\n');
            this.searchIndex.add(new SearchEntry(stack, searchable.toString().toLowerCase(Locale.ROOT)));
        }
    }

    private void onSearchChanged(final String text) {
        this.searchText = text;
        if (!this.searchMode)
            return;
        final String query = text.trim().toLowerCase(Locale.ROOT);
        this.filteredSearch.clear();
        for (final SearchEntry entry : this.searchIndex)
            if (query.isEmpty() || entry.searchable().contains(query))
                this.filteredSearch.add(entry.stack());
        this.scrollRow = 0;
    }

    private ExcludifierData currentData() {
        return ExcludifierData.get(this.minecraft.player.getMainHandItem());
    }

    private int maxScroll() {
        final int count = this.searchMode ? this.filteredSearch.size() : this.currentData().entries().size();
        return Math.max(0, (count + GRID_COLUMNS - 1) / GRID_COLUMNS - VISIBLE_ROWS);
    }

    private ItemStack displayedStack(final int cell) {
        if (cell < 0 || cell >= VISIBLE_SLOTS)
            return ItemStack.EMPTY;
        final int index = this.scrollRow * GRID_COLUMNS + cell;
        if (this.searchMode)
            return index < this.filteredSearch.size() ? this.filteredSearch.get(index) : ItemStack.EMPTY;
        final List<ExclusionEntry> entries = this.currentData().entries();
        return index < entries.size() ? entries.get(index).stack() : ItemStack.EMPTY;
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
        guiGraphics.blit(BACKGROUND, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
    }

    @Override
    protected void renderLabels(final GuiGraphics guiGraphics, final int mouseX, final int mouseY) {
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

            final int selectedIndex = this.searchMode ? data.indexOf(stack)
                    : this.scrollRow * GRID_COLUMNS + cell;
            if (selectedIndex >= 0 && selectedIndex < data.entries().size()) {
                if (data.entries().get(selectedIndex).delete() && DPUClientState.allowDelete()) {
                    guiGraphics.fill(x, y, x + 16, y + 16, 0x44FF0000);
                    guiGraphics.drawString(this.font, "x", x + 10, y + 8, 0xFF0000, false);
                } else if (this.searchMode) {
                    guiGraphics.fill(x, y, x + 16, y + 16, 0x3344DD44);
                }
            }
        }

        final int maxScroll = this.maxScroll();
        final int scrollY = 18 + (maxScroll == 0 ? 0 : (int) Math.round((double) this.scrollRow / maxScroll * 37.0D));
        guiGraphics.blit(BACKGROUND, 175, scrollY, 195.0F, maxScroll > 0 ? 56.0F : 71.0F, 12, 15, 256, 256);
    }

    @Override
    public void render(final GuiGraphics guiGraphics, final int mouseX, final int mouseY, final float partialTick) {
        this.scrollRow = Math.min(this.scrollRow, this.maxScroll());
        this.hoveredTop = this.findHoveredCell(mouseX, mouseY);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        if (this.hoveredTop >= 0 && this.menu.getCarried().isEmpty()) {
            final ItemStack stack = this.displayedStack(this.hoveredTop);
            if (!stack.isEmpty())
                guiGraphics.renderTooltip(this.font, stack, mouseX, mouseY);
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
                    PacketDistributor.sendToServer(new DPUPayloads.RemoveExclusion(existing));
                else
                    PacketDistributor.sendToServer(new DPUPayloads.AddExclusion(stack.copyWithCount(1), false, true));
            } else if (DPUClientState.allowDelete()) {
                if (existing >= 0)
                    PacketDistributor.sendToServer(
                            new DPUPayloads.SetDeletion(existing, !data.entries().get(existing).delete()));
                else
                    PacketDistributor.sendToServer(new DPUPayloads.AddExclusion(stack.copyWithCount(1), true, true));
            }
            return;
        }

        final int index = this.scrollRow * GRID_COLUMNS + cell;
        if (index >= data.entries().size())
            return;
        if (button == 0)
            PacketDistributor.sendToServer(new DPUPayloads.RemoveExclusion(index));
        else if (DPUClientState.allowDelete())
            PacketDistributor.sendToServer(new DPUPayloads.SetDeletion(index, !data.entries().get(index).delete()));
    }

    @Override
    protected void slotClicked(final Slot slot, final int slotId, final int mouseButton, final ClickType type) {
        if (slot != null && slot.container == this.minecraft.player.getInventory()) {
            if (type == ClickType.QUICK_MOVE) {
                final ItemStack stack = slot.getItem();
                if (!stack.isEmpty())
                    PacketDistributor.sendToServer(
                            new DPUPayloads.AddExclusion(stack.copyWithCount(1), false, false));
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
        if (this.searchMode && this.searchBox.isFocused() && this.searchBox.canConsumeInput()
                && keyCode != GLFW.GLFW_KEY_ESCAPE) {
            this.searchBox.keyPressed(keyCode, scanCode, modifiers);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseScrolled(final double mouseX, final double mouseY, final double scrollX, final double scrollY) {
        if (scrollY != 0.0D && this.maxScroll() > 0 && mouseX >= this.leftPos && mouseX < this.leftPos + this.imageWidth
                && mouseY >= this.topPos && mouseY < this.topPos + this.imageHeight) {
            this.scrollRow = Math.max(0, Math.min(this.maxScroll(), this.scrollRow - (int) Math.signum(scrollY)));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    private record SearchEntry(ItemStack stack, String searchable) {}
}
