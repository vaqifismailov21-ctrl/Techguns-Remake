package techguns.entities.projectiles;

import dev.shadowsoffire.apotheosis.adventure.affix.AffixHelper;
import dev.shadowsoffire.apotheosis.adventure.affix.effect.PotionAffix;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.registries.ForgeRegistries;
import techguns.items.guns.GenericGun;
import techguns.items.guns.MiningGun;

public final class ApotheosisShots {
    private static final String SHOT = "TechgunsApotheosisShot";
    public static void capture(GenericProjectile shot, EnumBulletFirePos side) {
        var shooter = shot.getShooter();
        if (shooter == null || shot.level().isClientSide) return;
        boolean off = shooter instanceof Player player && side != EnumBulletFirePos.CENTER
            && ((side == EnumBulletFirePos.RIGHT) != (player.getMainArm() == HumanoidArm.RIGHT));
        ItemStack gun = off ? shooter.getOffhandItem() : shooter.getMainHandItem();
        if (!(gun.getItem() instanceof GenericGun) || gun.getItem() instanceof MiningGun ||
            gun.getTag() == null || !gun.getTag().contains("affix_data",10)) return;
        var affixes = AffixHelper.getAffixes(gun);
        if (affixes.isEmpty()) return;
        var values = new double[]{1,1};
        boolean impact = false;
        for (var affix : affixes.values()) {
            if (affix.affix().get() instanceof PotionAffix) impact = true;
            affix.addModifiers(EquipmentSlot.MAINHAND, (attr, mod) -> {
                var key = ForgeRegistries.ATTRIBUTES.getKey(attr);
                if (key == null) return;
                switch (key.toString()) {
                    case "attributeslib:arrow_damage" -> values[0] += mod.getAmount();
                    case "attributeslib:arrow_velocity" -> values[1] += mod.getAmount();
                }
            });
        }
        shot.damage *= values[0];
        shot.damageMin *= values[0];
        shot.speed *= values[1];
        shot.setDeltaMovement(shot.getDeltaMovement().scale(values[1]));
        if (impact) {
            var snapshot = new ItemStack(gun.getItem());
            snapshot.getOrCreateTag().put("affix_data",gun.getTag().getCompound("affix_data").copy());
            shot.getPersistentData().put(SHOT,snapshot.save(new net.minecraft.nbt.CompoundTag()));
        }
    }
    public static void impact(GenericProjectile shot, HitResult hit) {
        if (shot.level().isClientSide || !shot.getPersistentData().contains(SHOT,10)) return;
        var gun=ItemStack.of(shot.getPersistentData().getCompound(SHOT));
        var arrow=new Arrow(shot.level(),shot.getX(),shot.getY(),shot.getZ());
        arrow.setOwner(shot.getShooter());
        for (var a : AffixHelper.getAffixes(gun).values())
            if (a.affix().get() instanceof PotionAffix) a.onArrowImpact(arrow,hit,hit.getType());
    }
}
