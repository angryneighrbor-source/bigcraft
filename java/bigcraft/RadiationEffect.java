package bigcraft;

import java.util.List;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.item.ItemStack;

public class RadiationEffect extends MobEffect {
    public RadiationEffect() { super(MobEffectCategory.HARMFUL, 0x33FF22); }

    @Override
    public List<ItemStack> getCurativeItems() { return List.of(); } // молоко не лечит
}
