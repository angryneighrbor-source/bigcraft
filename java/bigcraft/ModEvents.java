package bigcraft;

import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;

@Mod.EventBusSubscriber(modid = "bigcraft", bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModEvents {
    @SubscribeEvent
    public static void attributes(EntityAttributeCreationEvent e) {
        e.put(BigCraft.LIMB.get(), Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.25).build());
        e.put(BigCraft.CREATURE.get(), Creature.attributes());
        e.put(Npp.GUARD.get(), Guard.attributes());
        e.put(Npp.SCIENTIST.get(), Scientist.attributes());
        e.put(Npp.MOTH.get(), Moth.attributes());
    }
}
