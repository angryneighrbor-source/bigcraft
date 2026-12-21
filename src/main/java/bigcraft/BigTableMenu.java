package bigcraft;

import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;

public class BigTableMenu extends AbstractContainerMenu {
    private final CraftingContainer grid = new TransientCraftingContainer(this, 4, 4);
    private final ResultContainer result = new ResultContainer();
    private final ContainerLevelAccess access;
    private final Player player;

    public BigTableMenu(int id, Inventory inv) { this(id, inv, ContainerLevelAccess.NULL); }

    public BigTableMenu(int id, Inventory inv, ContainerLevelAccess access) {
        super(BigCraft.TABLE_MENU.get(), id);
        this.access = access;
        this.player = inv.player;
        addSlot(new ResultSlot(inv.player, grid, result, 0, 134, 44));
        for (int y = 0; y < 4; y++)
            for (int x = 0; x < 4; x++) addSlot(new Slot(grid, x + y * 4, 18 + x * 18, 17 + y * 18));
        for (int y = 0; y < 3; y++)
            for (int x = 0; x < 9; x++) addSlot(new Slot(inv, x + y * 9 + 9, 8 + x * 18, 102 + y * 18));
        for (int x = 0; x < 9; x++) addSlot(new Slot(inv, x, 8 + x * 18, 160));
    }

    @Override
    public void slotsChanged(Container c) {
        access.execute((level, pos) -> {
            if (level.isClientSide) return;
            ItemStack out = BigRecipes.find(grid);
            if (out.isEmpty()) {
                out = level.getServer().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                    .map(r -> r.assemble(grid, level.registryAccess())).orElse(ItemStack.EMPTY);
            }
            result.setItem(0, out);
            setRemoteSlot(0, out);
            ((ServerPlayer) player).connection.send(new ClientboundContainerSetSlotPacket(containerId, incrementStateId(), 0, out));
        });
    }

    @Override
    public void removed(Player p) {
        super.removed(p);
        access.execute((level, pos) -> clearContainer(p, grid));
    }

    @Override
    public boolean stillValid(Player p) {
        return access.evaluate((level, pos) -> level.getBlockState(pos).is(BigCraft.TABLE.get())
            && p.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64, true);
    }

    @Override
    public ItemStack quickMoveStack(Player p, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < 17) {
            if (!moveItemStackTo(stack, 17, 53, index == 0)) return ItemStack.EMPTY;
            slot.onQuickCraft(stack, copy);
        } else if (!moveItemStackTo(stack, 1, 17, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        if (stack.getCount() == copy.getCount()) return ItemStack.EMPTY;
        slot.onTake(p, stack);
        return copy;
    }
}
