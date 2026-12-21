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

    // Воронки в верхних углах, 1-4 редстоуна, 1-4 TNT, всё остальное железо
    private static ItemStack reactor(CraftingContainer c) {
        if (!c.getItem(0).is(Items.HOPPER) || !c.getItem(3).is(Items.HOPPER)) return ItemStack.EMPTY;
        int red = 0, tnt = 0;
        for (int i = 0; i < 16; i++) {
            if (i == 0 || i == 3) continue;
            ItemStack s = c.getItem(i);
            if (s.is(Items.REDSTONE)) red++;
            else if (s.is(Items.TNT)) tnt++;
            else if (!s.is(Items.IRON_INGOT)) return ItemStack.EMPTY;
        }
        if (red < 1 || red > 4 || tnt < 1 || tnt > 4) return ItemStack.EMPTY;
        ItemStack out = new ItemStack(BigCraft.REACTOR_ITEM.get());
        CompoundTag tag = new CompoundTag();
        tag.putInt("power", 4 + 2 * (red + tnt));
        out.addTagElement("BlockEntityTag", tag);
        return out;
    }
}
