package bigcraft;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class BigRecipes {
    public static ItemStack find(CraftingContainer c) {
        if (shape(c, Items.ENDER_PEARL, ".##.", "####", "####", ".##.")) return new ItemStack(BigCraft.PEARL.get());
        String[] names = {"leather", "iron", "golden", "diamond", "netherite"};
        Item[] mats = {Items.LEATHER, Items.IRON_INGOT, Items.GOLD_INGOT, Items.DIAMOND, Items.NETHERITE_INGOT};
        for (int i = 0; i < names.length; i++) {
            String n = "big_" + names[i] + "_";
            if (shape(c, mats[i], "####", "#..#")) return armor(n + "helmet");
            if (shape(c, mats[i], "#..#", "####", "####", "####")) return armor(n + "chestplate");
            if (shape(c, mats[i], "####", "#..#", "#..#", "#..#")) return armor(n + "leggings");
            if (shape(c, mats[i], "#..#", "#..#")) return armor(n + "boots");
        }
        return reactor(c);
    }

    private static ItemStack armor(String id) { return new ItemStack(BigCraft.ARMOR.get(id).get()); }

    // Узор шириной 4; его можно сдвигать по высоте
    private static boolean shape(CraftingContainer c, Item item, String... rows) {
        for (int top = 0; top + rows.length <= 4; top++) {
            boolean ok = true;
            for (int y = 0; y < 4 && ok; y++) {
                for (int x = 0; x < 4 && ok; x++) {
                    boolean need = y >= top && y < top + rows.length && rows[y - top].charAt(x) == '#';
                    ItemStack s = c.getItem(x + y * 4);
                    ok = need ? s.is(item) : s.isEmpty();
                }
            }
            if (ok) return true;
        }
        return false;
    }

    // Узор 3x3 (воронка, редстоун, воронка / железо, TNT, железо / 3 железа) в любом месте поля.
    // В остальные клетки можно добавить редстоун и TNT: всего до 4 каждого.
    private static ItemStack reactor(CraftingContainer c) {
        Item h = Items.HOPPER, r = Items.REDSTONE, i = Items.IRON_INGOT;
        Item[] core = {h, r, h, i, Items.TNT, i, i, i, i};
        for (int top = 0; top <= 1; top++) {
            for (int left = 0; left <= 1; left++) {
                boolean ok = true;
                int red = 1, tnt = 1;
                for (int y = 0; y < 4; y++) {
                    for (int x = 0; x < 4; x++) {
                        ItemStack s = c.getItem(x + y * 4);
                        if (x >= left && x < left + 3 && y >= top && y < top + 3) {
                            ok &= s.is(core[(x - left) + (y - top) * 3]);
                        } else if (s.is(r)) red++;
                        else if (s.is(Items.TNT)) tnt++;
                        else ok &= s.isEmpty();
                    }
                }
                if (ok && red <= 4 && tnt <= 4) {
                    ItemStack out = new ItemStack(BigCraft.REACTOR_ITEM.get());
                    CompoundTag tag = new CompoundTag();
                    tag.putInt("power", 14 + 2 * (red + tnt));
                    out.addTagElement("BlockEntityTag", tag);
                    return out;
                }
            }
        }
        return ItemStack.EMPTY;
    }
}
