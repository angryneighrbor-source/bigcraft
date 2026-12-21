package bigcraft;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

public class BigMaterial implements ArmorMaterial {
    private final ArmorMaterial base;
    public BigMaterial(ArmorMaterial base) { this.base = base; }
    public int getDurabilityForType(ArmorItem.Type t) { return base.getDurabilityForType(t) * 2; }
    public int getDefenseForType(ArmorItem.Type t) { return Math.round(base.getDefenseForType(t) * 1.5F); }
    public int getEnchantmentValue() { return base.getEnchantmentValue(); }
    public SoundEvent getEquipSound() { return base.getEquipSound(); }
    public Ingredient getRepairIngredient() { return base.getRepairIngredient(); }
    public String getName() { return base.getName(); }
    public float getToughness() { return base.getToughness(); }
    public float getKnockbackResistance() { return base.getKnockbackResistance(); }
}
