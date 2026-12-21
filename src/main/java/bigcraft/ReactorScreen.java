package bigcraft;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class ReactorScreen extends PanelScreen<ReactorMenu> {
    public ReactorScreen(ReactorMenu menu, Inventory inv, Component title) { super(menu, inv, title); }

    @Override
    protected void renderBg(GuiGraphics g, float partial, int mx, int my) {
        super.renderBg(g, partial, mx, my);
        int heat = menu.data.get(0), cool = menu.data.get(1), type = menu.data.get(2);
        int x = leftPos + 12, y = topPos + 20;
        g.fill(x, y, x + 152, y + 12, 0xFF373737);
        int color = heat < 4000 ? 0xFF3CB043 : heat < 7500 ? 0xFFFFA500 : 0xFFE02020;
        g.fill(x + 1, y + 1, x + 1 + heat * 150 / ReactorBE.MAX, y + 11, color);
        g.drawString(font, "Нагрев: " + heat * 100 / ReactorBE.MAX + "%", x, y + 14, 0x404040, false);
        String text = cool == 0 ? "Нет охлаждения" : (type == 1 ? "Снег: " : "Вода: ") + cool / 20 + " с";
        g.drawString(font, text, x, topPos + 66, 0x404040, false);
    }
}
