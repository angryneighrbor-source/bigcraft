package bigcraft;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class ReactorMenu extends AbstractContainerMenu {
    private final Container box;
    public final ContainerData data;

    public ReactorMenu(int id, Inventory inv) { this(id, inv, new SimpleContainer(1), new SimpleContainerData(3)); }

    public ReactorMenu(int id, Inventory inv, Container box, ContainerData data) {
        super(BigCraft.REACTOR_MENU.get(), id);
        this.box = box;
        this.data = data;
        addSlot(new Slot(box, 0, 80, 44) {
            @Override
            public boolean mayPlace(ItemStack s) {
                return s.is(Items.SNOWBALL) || s.is(Items.SNOW_BLOCK) || s.is(Items.WATER_BUCKET);
            }
        });
        for (int y = 0; y < 3; y++)
            for (int x = 0; x < 9; x++) addSlot(new Slot(inv, x + y * 9 + 9, 8 + x * 18, 102 + y * 18));
        for (int x = 0; x < 9; x++) addSlot(new Slot(inv, x, 8 + x * 18, 160));
        addDataSlots(data);
    }

    @Override
    public boolean stillValid(Player p) { return box.stillValid(p); }

    @Override
    public ItemStack quickMoveStack(Player p, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index == 0) {
            if (!moveItemStackTo(stack, 1, 37, true)) return ItemStack.EMPTY;
        } else if (!slots.get(0).mayPlace(stack) || !moveItemStackTo(stack, 0, 1, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        return copy;
    }
}
