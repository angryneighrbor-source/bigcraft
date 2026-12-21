package bigcraft;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class TableScreen extends PanelScreen<BigTableMenu> {
    private int page; // 0 - крафт, дальше рецепты

    public TableScreen(BigTableMenu menu, Inventory inv, Component title) { super(menu, inv, title); }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(Button.builder(Component.literal("Рецепты >"), b -> page = (page + 1) % 8)
            .bounds(leftPos + imageWidth + 4, topPos, 64, 20).build());
    }

    @Override
    protected void renderBg(GuiGraphics g, float partial, int mx, int my) {
        super.renderBg(g, partial, mx, my);
        g.drawString(font, "->", leftPos + 102, topPos + 48, 0x404040, false);
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (page > 0 && x >= leftPos && x < leftPos + imageWidth && y >= topPos && y < topPos + imageHeight) return true;
        return super.mouseClicked(x, y, button);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        super.render(g, mx, my, partial);
        if (page == 0) return;
        g.pose().pushPose();
        g.pose().translate(0, 0, 400);
        g.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFFC6C6C6);
        Item d = Items.DIAMOND, i = Items.IRON_INGOT, e = Items.ENDER_PEARL, o = null;
        Item h = Items.HOPPER, r = Items.REDSTONE, t = Items.TNT;
        String name;
        Item[] grid;
        ItemStack out;
        String note = "Или кожа, железо, золото, незерит";
        switch (page) {
            case 1 -> { name = "Реактор"; out = new ItemStack(BigCraft.REACTOR_ITEM.get());
                grid = new Item[]{h, r, h, o, i, t, i, o, i, i, i, o, o, o, o, o};
                note = "Пустые клетки: ещё редстоун, TNT"; }
            case 2 -> { name = "Большой жемчуг"; out = new ItemStack(BigCraft.PEARL.get());
                grid = new Item[]{o, e, e, o, e, e, e, e, e, e, e, e, o, e, e, o};
                note = ""; }
            case 3 -> { name = "Большой шлем"; out = stack("helmet");
                grid = new Item[]{d, d, d, d, d, o, o, d, o, o, o, o, o, o, o, o}; }
            case 4 -> { name = "Большой нагрудник"; out = stack("chestplate");
                grid = new Item[]{d, o, o, d, d, d, d, d, d, d, d, d, d, d, d, d}; }
            case 5 -> { name = "Большие поножи"; out = stack("leggings");
                grid = new Item[]{d, d, d, d, d, o, o, d, d, o, o, d, d, o, o, d}; }
            case 6 -> { name = "Большие ботинки"; out = stack("boots");
                grid = new Item[]{d, o, o, d, d, o, o, d, o, o, o, o, o, o, o, o}; }
            default -> { name = "Большой верстак"; out = new ItemStack(BigCraft.TABLE_ITEM.get());
                Item w = Items.OAK_PLANKS;
                grid = new Item[]{w, w, w, o, w, w, w, o, w, w, w, o, o, o, o, o};
                note = "Обычный верстак, любые доски"; }
        }
        g.drawString(font, name, leftPos + 8, topPos + 6, 0x404040, false);
        for (int n = 0; n < 16; n++) {
            int x = leftPos + 20 + n % 4 * 18, y = topPos + 24 + n / 4 * 18;
            g.fill(x, y, x + 16, y + 16, 0xFF8B8B8B);
            if (grid[n] != null) g.renderItem(new ItemStack(grid[n]), x, y);
        }
        g.drawString(font, "->", leftPos + 102, topPos + 55, 0x404040, false);
        g.renderItem(out, leftPos + 134, topPos + 51);
        g.drawString(font, note, leftPos + 8, topPos + 104, 0x404040, false);
        g.drawString(font, "Страница " + page + " из 7", leftPos + 8, topPos + 168, 0x404040, false);
        g.pose().popPose();
    }

    private static ItemStack stack(String piece) {
        return new ItemStack(BigCraft.ARMOR.get("big_diamond_" + piece).get());
    }
}
