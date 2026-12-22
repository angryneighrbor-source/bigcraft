package bigcraft;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.RegistryObject;

// Всё новое для АЭС: мобы и предметы
public class Npp {
    public static final RegistryObject<EntityType<Guard>> GUARD = BigCraft.ENTITIES.register("guard",
        () -> EntityType.Builder.<Guard>of(Guard::new, MobCategory.MONSTER).sized(0.6F, 1.95F).build("guard"));
    public static final RegistryObject<EntityType<Scientist>> SCIENTIST = BigCraft.ENTITIES.register("scientist",
        () -> EntityType.Builder.<Scientist>of(Scientist::new, MobCategory.MONSTER).sized(0.6F, 1.95F).build("scientist"));
    public static final RegistryObject<EntityType<Moth>> MOTH = BigCraft.ENTITIES.register("moth",
        () -> EntityType.Builder.<Moth>of(Moth::new, MobCategory.MONSTER).sized(1.6F, 1.8F).clientTrackingRange(8).build("moth"));
    public static final RegistryObject<Item> AK = BigCraft.ITEMS.register("ak", () -> new AkItem(new Item.Properties().durability(300)));
    public static final RegistryObject<Item> MILK = BigCraft.ITEMS.register("queen_milk", () -> new MilkItem(new Item.Properties().stacksTo(1)));

    public static void init() { }
}
