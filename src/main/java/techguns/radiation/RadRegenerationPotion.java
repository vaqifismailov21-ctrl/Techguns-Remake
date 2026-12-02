package techguns.radiation;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import techguns.capabilities.TGExtendedPlayer;

public final class RadRegenerationPotion extends MobEffect implements techguns.client.ext.ClientMobEffectExtensible {
    public RadRegenerationPotion() { super(MobEffectCategory.BENEFICIAL, 0xffa2000); }
    @Override public String getDescriptionId() { return "techguns.radregeneration"; }
    @Override public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) { return duration % 20 == 0; }
    @Override public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity instanceof Player player) TGExtendedPlayer.get(player).addRadiation(-(amplifier + 1));
            return true;
    }
}
