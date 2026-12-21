package bigcraft;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class TableScreen extends PanelScreen<BigTableMenu> {
    public TableScreen(BigTableMenu menu, Inventory inv, Component title) { super(menu, inv, title); }

    @Override
    protected void renderBg(GuiGraphics g, float partial, int mx, int my) {
        super.renderBg(g, partial, mx, my);
        g.drawString(font, "->", leftPos + 102, topPos + 48, 0x404040, false);
    }
}
