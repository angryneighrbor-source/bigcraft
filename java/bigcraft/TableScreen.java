package bigcraft;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class TableScreen extends PanelScreen<BigTableMenu> {
    private int chosen = -1;

    public TableScreen(BigTableMenu menu, Inventory inv, Component title) { super(menu, inv, title); }

    @Override
    protected void init() {
        super.init();
        for (int n = 0; n < BigRecipes.COUNT; n++) {
            int id = n;
            addRenderableWidget(Button.builder(Component.empty(), b -> {
                chosen = id;
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
            }).bounds(leftPos - 24, topPos + n * 22, 22, 22).build());
        }
    }

    @Override
    protected void renderBg(GuiGraphics g, float partial, int mx, int my) {
        super.renderBg(g, partial, mx, my);
        g.drawString(font, "->", leftPos + 102, topPos + 48, 0x404040, false);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        super.render(g, mx, my, partial);
        for (int n = 0; n < BigRecipes.COUNT; n++) {
            ItemStack icon = BigRecipes.result(n);
            g.renderItem(icon, leftPos - 21, topPos + n * 22 + 3);
            if (mx >= leftPos - 24 && mx < leftPos - 2 && my >= topPos + n * 22 && my < topPos + n * 22 + 22) {
                g.renderTooltip(font, icon, mx, my);
            }
        }
        // полупрозрачные подсказки в пустых клетках
        if (chosen < 0) return;
        Item[] need = BigRecipes.grid(chosen, Items.DIAMOND);
        for (int i = 0; i < 16; i++) {
            if (need[i] == null || menu.getSlot(i + 1).hasItem()) continue;
            int x = leftPos + 18 + i % 4 * 18, y = topPos + 17 + i / 4 * 18;
            g.renderFakeItem(new ItemStack(need[i]), x, y);
            g.pose().pushPose();
            g.pose().translate(0, 0, 200);
            g.fill(x, y, x + 16, y + 16, 0x998B8B8B);
            g.pose().popPose();
        }
    }
}
