package techguns.radiation;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

public final class RadResistancePotion extends MobEffect implements techguns.client.ext.ClientMobEffectExtensible {
    public RadResistancePotion() { super(MobEffectCategory.BENEFICIAL, 0xff99ac2d); }
    @Override public String getDescriptionId() { return "techguns.radresistance"; }
}
