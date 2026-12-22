package bigcraft;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.RegistryObject;

// Серые блоки пустоши
public class Gray {
    public static final RegistryObject<Block> SOIL = add("gray_soil",
        () -> new Block(BlockBehaviour.Properties.of().strength(0.6F).sound(SoundType.GRAVEL)));
    public static final RegistryObject<Block> STONE = add("gray_stone",
        () -> new Block(BlockBehaviour.Properties.of().strength(1.5F, 6F).sound(SoundType.STONE)));
    public static final RegistryObject<Block> LOG = add("gray_log",
        () -> new RotatedPillarBlock(BlockBehaviour.Properties.of().strength(2F).sound(SoundType.WOOD)));
    public static final RegistryObject<Block> LEAVES = add("gray_leaves",
        () -> new LeavesBlock(BlockBehaviour.Properties.of().strength(0.2F).sound(SoundType.GRASS).noOcclusion()));

    private static RegistryObject<Block> add(String id, java.util.function.Supplier<Block> s) {
        RegistryObject<Block> block = BigCraft.BLOCKS.register(id, s);
        BigCraft.ITEMS.register(id, () -> new BlockItem(block.get(), new Item.Properties()));
        return block;
    }

    // Вызывается из BigCraft, чтобы блоки зарегистрировались вовремя
    public static void init() { }
}
