package bigcraft;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod("bigcraft")
public class BigCraft {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, "bigcraft");
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, "bigcraft");
    public static final DeferredRegister<BlockEntityType<?>> BES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, "bigcraft");
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, "bigcraft");
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, "bigcraft");
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "bigcraft");

    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, "bigcraft");
    public static final RegistryObject<MobEffect> RADIATION = EFFECTS.register("radiation", RadiationEffect::new);
    public static final RegistryObject<MobEffect> SLAVE = EFFECTS.register("slave", SlaveEffect::new);
    public static final RegistryObject<Block> RADIATION_BLOCK = BLOCKS.register("radiation",
        () -> new RadiationBlock(BlockBehaviour.Properties.of().instabreak().noCollission().noOcclusion().lightLevel(s -> 10)));
    public static final RegistryObject<EntityType<Limb>> LIMB = ENTITIES.register("limb",
        () -> EntityType.Builder.<Limb>of(Limb::new, MobCategory.MISC).sized(0.5F, 0.8F).build("limb"));
    public static final RegistryObject<EntityType<Creature>> CREATURE = ENTITIES.register("creature",
        () -> EntityType.Builder.<Creature>of(Creature::new, MobCategory.MONSTER).sized(0.9F, 2.2F).build("creature"));
    public static final RegistryObject<Block> TABLE = BLOCKS.register("big_table",
        () -> new BigTableBlock(BlockBehaviour.Properties.of().strength(2.5F).sound(SoundType.WOOD).noOcclusion()));
    public static final RegistryObject<Block> REACTOR = BLOCKS.register("reactor",
        () -> new ReactorBlock(BlockBehaviour.Properties.of().strength(4F).sound(SoundType.METAL)));
    public static final RegistryObject<Item> TABLE_ITEM = ITEMS.register("big_table",
        () -> new BlockItem(TABLE.get(), new Item.Properties()));
    public static final RegistryObject<Item> REACTOR_ITEM = ITEMS.register("reactor", () -> new BlockItem(REACTOR.get(), new Item.Properties()) {
        @Override
        public void appendHoverText(ItemStack stack, Level level, List<Component> tip, TooltipFlag flag) {
            CompoundTag tag = stack.getTagElement("BlockEntityTag");
            tip.add(Component.literal("Сила взрыва: " + (tag == null ? 18 : tag.getInt("power"))));
        }
    });
    public static final RegistryObject<Item> PEARL = ITEMS.register("big_pearl", () -> new BigPearlItem(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<EntityType<BigPearl>> PEARL_ENTITY = ENTITIES.register("big_pearl",
        () -> EntityType.Builder.<BigPearl>of(BigPearl::new, MobCategory.MISC).sized(0.5F, 0.5F)
            .clientTrackingRange(8).updateInterval(10).build("big_pearl"));
    public static final RegistryObject<BlockEntityType<ReactorBE>> REACTOR_BE = BES.register("reactor",
        () -> BlockEntityType.Builder.of(ReactorBE::new, REACTOR.get()).build(null));
    public static final RegistryObject<MenuType<BigTableMenu>> TABLE_MENU = MENUS.register("big_table",
        () -> new MenuType<>(BigTableMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final RegistryObject<MenuType<ReactorMenu>> REACTOR_MENU = MENUS.register("reactor",
        () -> new MenuType<>(ReactorMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final RegistryObject<Item> PLASTIC = ITEMS.register("plastic", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> SUIT = ITEMS.register("hazmat",
        () -> new DyeableArmorItem(ArmorMaterials.LEATHER, ArmorItem.Type.CHESTPLATE, new Item.Properties()) {
            @Override
            public int getColor(ItemStack s) { return 0xFFE000; }
        });
    public static final Map<String, RegistryObject<Item>> ARMOR = new LinkedHashMap<>();

    static {
        String[] names = {"leather", "iron", "golden", "diamond", "netherite"};
        ArmorMaterials[] mats = {ArmorMaterials.LEATHER, ArmorMaterials.IRON, ArmorMaterials.GOLD, ArmorMaterials.DIAMOND, ArmorMaterials.NETHERITE};
        for (int i = 0; i < names.length; i++) {
            BigMaterial material = new BigMaterial(mats[i]);
            boolean fire = mats[i] == ArmorMaterials.NETHERITE;
            boolean leather = mats[i] == ArmorMaterials.LEATHER;
            for (ArmorItem.Type type : ArmorItem.Type.values()) {
                String id = "big_" + names[i] + "_" + type.getName();
                ARMOR.put(id, ITEMS.register(id, () -> {
                    Item.Properties p = fire ? new Item.Properties().fireResistant() : new Item.Properties();
                    return leather ? new DyeableArmorItem(material, type, p) : new ArmorItem(material, type, p);
                }));
            }
        }
        TABS.register("tab", () -> CreativeModeTab.builder().title(Component.literal("Big Craft"))
            .icon(() -> new ItemStack(TABLE_ITEM.get()))
            .displayItems((params, out) -> ITEMS.getEntries().forEach(e -> out.accept(e.get()))).build());
    }

    public BigCraft() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        Gray.init();
        Npp.init();
        BLOCKS.register(bus);
        ITEMS.register(bus);
        BES.register(bus);
        MENUS.register(bus);
        ENTITIES.register(bus);
        TABS.register(bus);
        EFFECTS.register(bus);
        MinecraftForge.EVENT_BUS.addListener(BigCraft::onHurt);
    }

    // Ванильная защита обрезается на 20, поэтому каждое очко сверх 20 даёт ещё -2% урона
    private static void onHurt(LivingHurtEvent e) {
        int armor = e.getEntity().getArmorValue();
        if (armor > 20 && !e.getSource().is(DamageTypeTags.BYPASSES_ARMOR)) {
            e.setAmount(e.getAmount() * (1F - (armor - 20) * 0.02F));
        }
    }
}
