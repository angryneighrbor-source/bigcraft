package bigcraft;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

public abstract class PanelScreen<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> {
    public PanelScreen(T menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageHeight = 184;
        inventoryLabelY = 91;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partial, int mx, int my) {
        g.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFFC6C6C6);
        for (Slot s : menu.slots) {
            int x = leftPos + s.x, y = topPos + s.y;
            g.fill(x - 1, y - 1, x + 17, y + 17, 0xFFFFFFFF);
            g.fill(x - 1, y - 1, x + 16, y + 16, 0xFF373737);
            g.fill(x, y, x + 16, y + 16, 0xFF8B8B8B);
        }
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        renderBackground(g);
        super.render(g, mx, my, partial);
        renderTooltip(g, mx, my);
    }
}
