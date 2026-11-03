package com.zhousproudphoenix.hollow.client.screen;

import com.zhousproudphoenix.hollow.Hollow;
import com.zhousproudphoenix.hollow.common.menu.HollowCraftingTableMenu;
import com.zhousproudphoenix.hollow.common.crafting.HollowCraftingRecipe;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class HollowCraftingTableScreen extends AbstractContainerScreen<HollowCraftingTableMenu> {

    // Forge 1.20.1：用 new ResourceLocation(...)
    private static final ResourceLocation GUI_TEXTURE =
            new ResourceLocation(Hollow.MOD_ID,
                    "textures/gui/container/hollow_crafting_table.png");

    // 配方列表区域（相对 GUI 左上角）
    private static final int LIST_X = 74;
    private static final int LIST_Y = 14;
    private static final int LIST_W = 52;
    private static final int LIST_H = 52;
    private static final int ROW_H  = 13;
    private static final int VISIBLE_ROWS = 4;

    // 滚动条
    private static final int SCROLLBAR_W = 5;

    private int scrollOffset = 0;

    // 缓存 registryAccess，供 getResultItem 使用
    private final RegistryAccess registryAccess;

    public HollowCraftingTableScreen(HollowCraftingTableMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.registryAccess = inv.player.level().registryAccess();
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    public void containerTick() {
        super.containerTick();
        menu.clientTick();
    }

    // =========================================================
    // 背景绘制
    // =========================================================
    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        g.blit(GUI_TEXTURE, x, y, 0, 0, imageWidth, imageHeight);

        renderRecipeList(g, mouseX, mouseY);
    }

    // =========================================================
    // 配方列表
    // =========================================================
    private void renderRecipeList(GuiGraphics g, int mouseX, int mouseY) {
        List<HollowCraftingRecipe> recipes = menu.getRecipes();

        int listAbsX = leftPos + LIST_X;
        int listAbsY = topPos + LIST_Y;

        // ---- 1. 列表底板（凹陷框） ----
        g.fill(listAbsX + 1, listAbsY + 1,
                listAbsX + LIST_W - 1, listAbsY + LIST_H - 1, 0xFF3A3A3A);
        g.fill(listAbsX, listAbsY, listAbsX + LIST_W, listAbsY + 1, 0xFF202020);
        g.fill(listAbsX, listAbsY, listAbsX + 1, listAbsY + LIST_H, 0xFF202020);
        g.fill(listAbsX, listAbsY + LIST_H - 1, listAbsX + LIST_W, listAbsY + LIST_H, 0xFF8A8A8A);
        g.fill(listAbsX + LIST_W - 1, listAbsY, listAbsX + LIST_W, listAbsY + LIST_H, 0xFF8A8A8A);

        // ---- 2. 空列表提示 ----
        if (recipes.isEmpty()) {
            return;
        }

        // ---- 3. 每行按钮 ----
        int selected = menu.getClientSelected();
        int end = Math.min(scrollOffset + VISIBLE_ROWS, recipes.size());

        int btnW = LIST_W - 6;

        for (int i = scrollOffset; i < end; i++) {
            int rowY = listAbsY + 1 + (i - scrollOffset) * ROW_H;
            HollowCraftingRecipe r = recipes.get(i);

            boolean hovered = isMouseInRow(mouseX, mouseY, rowY);
            boolean isSelected = (i == selected);

            drawRowButton(g, listAbsX + 2, rowY, btnW, ROW_H - 1, isSelected, hovered);

            // ★ 用缓存的 registryAccess
            ItemStack icon = r.getResultItem(registryAccess);
            System.out.println(icon.getHoverName().getString() + " " + i);
            int iconX = listAbsX + 4;
            int iconY = rowY + (ROW_H - 1 - 16) / 2 + 1;
            g.renderItem(icon, iconX, iconY);
            g.renderItemDecorations(font, icon, iconX, iconY);
        }

        // ---- 4. 滚动条 ----
        if (recipes.size() > VISIBLE_ROWS) {
            renderScrollbar(g, listAbsX + LIST_W - SCROLLBAR_W - 1, listAbsY + 1,
                    SCROLLBAR_W, LIST_H - 2, recipes.size());
        }
    }

    // =========================================================
    // 单行按钮（内凹）
    // =========================================================
    private void drawRowButton(GuiGraphics g, int x, int y, int w, int h,
                               boolean selected, boolean hovered) {
        int bg, dark, light;

        if (selected) {
            bg    = 0xFFB9C8A0;
            dark  = 0xFF3E4A2A;
            light = 0xFFF2FFE0;
        } else if (hovered) {
            bg    = 0xFFA8B0B8;
            dark  = 0xFF404850;
            light = 0xFFE8F0F5;
        } else {
            bg    = 0xFF8B8B8B;
            dark  = 0xFF373737;
            light = 0xFFFFFFFF;
        }

        g.fill(x, y, x + w, y + 1, dark);
        g.fill(x, y, x + 1, y + h, dark);
        g.fill(x, y + h - 1, x + w, y + h, light);
        g.fill(x + w - 1, y, x + w, y + h, light);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, bg);
    }

    // =========================================================
    // 滚动条
    // =========================================================
    private void renderScrollbar(GuiGraphics g, int x, int y, int w, int h, int total) {
        g.fill(x, y, x + w, y + h, 0xFF2A2A2A);
        g.fill(x, y, x + w, y + 1, 0xFF101010);
        g.fill(x, y + h - 1, x + w, y + h, 0xFF555555);

        int maxScroll = Math.max(1, total - VISIBLE_ROWS);
        int barH = Math.max(10, h * VISIBLE_ROWS / total);
        int barY = y + (h - barH) * scrollOffset / maxScroll;

        g.fill(x, barY, x + w, barY + barH, 0xFFC6C6C6);
        g.fill(x, barY, x + w, barY + 1, 0xFFFFFFFF);
        g.fill(x, barY + barH - 1, x + w, barY + barH, 0xFF555555);
    }

    // =========================================================
    // 鼠标命中
    // =========================================================
    private boolean isMouseInRow(int mouseX, int mouseY, int rowY) {
        int listAbsX = leftPos + LIST_X;
        return mouseX >= listAbsX + 2 && mouseX < listAbsX + 2 + (LIST_W - 6)
                && mouseY >= rowY && mouseY < rowY + ROW_H - 1;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        List<HollowCraftingRecipe> recipes = menu.getRecipes();

        int listAbsX = leftPos + LIST_X;
        int listAbsY = topPos + LIST_Y;
        if (mouseX >= listAbsX && mouseX < listAbsX + LIST_W - SCROLLBAR_W
                && mouseY >= listAbsY && mouseY < listAbsY + LIST_H
                && !recipes.isEmpty()) {

            int rel = (int) ((mouseY - listAbsY - 1) / ROW_H);
            int idx = scrollOffset + rel;
            if (idx >= 0 && idx < recipes.size()) {
                menu.selectRecipe(idx);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    // =========================================================
    // 滚轮：Forge 1.20.1 只有 3 个参数！
    // =========================================================
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        List<HollowCraftingRecipe> recipes = menu.getRecipes();
        if (recipes.size() <= VISIBLE_ROWS) {
            return super.mouseScrolled(mouseX, mouseY, delta);
        }

        int listAbsX = leftPos + LIST_X;
        int listAbsY = topPos + LIST_Y;
        if (mouseX >= listAbsX && mouseX < listAbsX + LIST_W
                && mouseY >= listAbsY && mouseY < listAbsY + LIST_H) {
            scrollOffset -= (int) Math.signum(delta);
            scrollOffset = Math.max(0, Math.min(scrollOffset, recipes.size() - VISIBLE_ROWS));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    // =========================================================
    // 主渲染
    // =========================================================
    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);

        // 悬停 tooltip
        List<HollowCraftingRecipe> recipes = menu.getRecipes();
        if (!recipes.isEmpty()) {
            int listAbsX = leftPos + LIST_X;
            int listAbsY = topPos + LIST_Y;
            if (mouseX >= listAbsX + 2 && mouseX < listAbsX + LIST_W - 4
                    && mouseY >= listAbsY + 1 && mouseY < listAbsY + 1 + VISIBLE_ROWS * ROW_H) {
                int rel = (int) ((mouseY - listAbsY - 1) / ROW_H);
                int idx = scrollOffset + rel;
                if (idx >= 0 && idx < recipes.size()) {
                    g.renderTooltip(font,
                            recipes.get(idx).getResultItem(registryAccess),
                            mouseX, mouseY);
                }
            }
        }

        this.renderTooltip(g, mouseX, mouseY);
    }
}