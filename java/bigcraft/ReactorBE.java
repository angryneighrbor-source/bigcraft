package bigcraft;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class ReactorBE extends BaseContainerBlockEntity {
    public static final int MAX = 10000;
    private ItemStack item = ItemStack.EMPTY;
    private int heat, cool, type, power = 18; // type: 1 снег, 2 вода

    private final ContainerData data = new ContainerData() {
        public int get(int i) { return i == 0 ? heat : i == 1 ? cool : type; }
        public void set(int i, int v) { }
        public int getCount() { return 3; }
    };

    public ReactorBE(BlockPos pos, BlockState state) { super(BigCraft.REACTOR_BE.get(), pos, state); }

    private static int coolant(ItemStack s) {
        if (s.is(Items.SNOWBALL) || s.is(Items.SNOW_BLOCK)) return 1;
        return s.is(Items.WATER_BUCKET) ? 2 : 0;
    }

    private void start(int kind) {
        type = kind;
        cool = kind == 1 ? 400 : 2400; // 20 секунд или 2 минуты
    }

    public static void tick(Level level, BlockPos pos, BlockState state, ReactorBE be) {
        if (be.cool == 0) {
            be.type = 0;
            if (be.heat > 500) be.takeCoolant(level, pos);
        }
        int change = 5; // без охлаждения взрыв через 100 секунд
        if (be.cool > 0) {
            be.cool--;
            change = be.type == 1 ? -10 : -3;
        }
        be.heat = Math.max(0, be.heat + change);
        be.setChanged();
        if (be.heat >= MAX) {
            be.item = ItemStack.EMPTY;
            level.removeBlock(pos, false);
            level.explode(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, be.power, Level.ExplosionInteraction.TNT);
            contaminate((ServerLevel) level, pos, be.power);
        }
    }

    // Зелёная радиация и синий огонь вокруг воронки взрыва
    private static void contaminate(ServerLevel level, BlockPos c, int r) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int x = -r; x <= r; x++) {
            for (int z = -r; z <= r; z++) {
                float roll = level.random.nextFloat();
                if (x * x + z * z > r * r || roll > 0.35F) continue;
                for (int y = 10; y >= -30; y--) {
                    p.set(c.getX() + x, c.getY() + y, c.getZ() + z);
                    if (!level.isLoaded(p) || level.isOutsideBuildHeight(p)) break;
                    if (!level.getBlockState(p).isAir() || !level.getBlockState(p.below()).isSolid()) continue;
                    if (roll < 0.05F) {
                        level.setBlock(p.below(), Blocks.SOUL_SOIL.defaultBlockState(), 2);
                        level.setBlock(p, Blocks.SOUL_FIRE.defaultBlockState(), 2);
                    } else {
                        level.setBlock(p, BigCraft.RADIATION_BLOCK.get().defaultBlockState(), 2);
                    }
                    break;
                }
            }
        }
    }

    private void takeCoolant(Level level, BlockPos pos) {
        int kind = coolant(item);
        if (kind > 0) {
            if (kind == 2) item = new ItemStack(Items.BUCKET);
            else item.shrink(1);
            start(kind);
            return;
        }
        for (Direction d : Direction.values()) {
            if (!(level.getBlockEntity(pos.relative(d)) instanceof HopperBlockEntity hopper)) continue;
            for (int i = 0; i < hopper.getContainerSize(); i++) {
                int k = coolant(hopper.getItem(i));
                if (k == 0) continue;
                if (k == 2) hopper.setItem(i, new ItemStack(Items.BUCKET));
                else hopper.removeItem(i, 1);
                hopper.setChanged();
                start(k);
                return;
            }
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        item = ItemStack.of(tag.getCompound("item"));
        heat = tag.getInt("heat");
        cool = tag.getInt("cool");
        type = tag.getInt("type");
        if (tag.contains("power")) power = tag.getInt("power");
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("item", item.save(new CompoundTag()));
        tag.putInt("heat", heat);
        tag.putInt("cool", cool);
        tag.putInt("type", type);
        tag.putInt("power", power);
    }

    @Override protected Component getDefaultName() { return Component.translatable("block.bigcraft.reactor"); }
    @Override protected AbstractContainerMenu createMenu(int id, Inventory inv) { return new ReactorMenu(id, inv, this, data); }
    public int getContainerSize() { return 1; }
    public boolean isEmpty() { return item.isEmpty(); }
    public ItemStack getItem(int i) { return item; }
    public ItemStack removeItem(int i, int n) { setChanged(); return item.split(n); }
    public ItemStack removeItemNoUpdate(int i) { ItemStack s = item; item = ItemStack.EMPTY; return s; }
    public void setItem(int i, ItemStack s) { item = s; setChanged(); }
    public boolean stillValid(Player p) { return Container.stillValidBlockEntity(this, p); }
    public void clearContent() { item = ItemStack.EMPTY; }
    @Override public boolean canPlaceItem(int i, ItemStack s) { return coolant(s) > 0; }
}
