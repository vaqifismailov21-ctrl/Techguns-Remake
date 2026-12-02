package techguns.entities.projectiles;
import dev.shadowsoffire.apotheosis.affix.AffixHelper;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.HitResult;
import techguns.items.guns.*;
public final class ApotheosisShots {
 private static final String KEY="TechgunsApotheosisShot";
 public static void capture(GenericProjectile shot, EnumBulletFirePos side){
  var owner=shot.getShooter(); if(owner==null||shot.level().isClientSide)return;
  boolean off=owner instanceof Player p && side!=EnumBulletFirePos.CENTER && ((side==EnumBulletFirePos.RIGHT)!=(p.getMainArm()==HumanoidArm.RIGHT));
  var gun=off?owner.getOffhandItem():owner.getMainHandItem();
  if(!(gun.getItem() instanceof GenericGun)||gun.getItem() instanceof MiningGun||AffixHelper.getAffixes(gun).isEmpty())return;
  double[] multiplier={1,1};
  gun.forEachModifier(EquipmentSlot.MAINHAND,(attr,mod)->{
   var id=attr.unwrapKey().orElseThrow().location().toString();
   if(id.equals("apothic_attributes:arrow_damage"))multiplier[0]*=1+mod.amount();
   if(id.equals("apothic_attributes:arrow_velocity"))multiplier[1]*=1+mod.amount();
  });
  shot.damage*=multiplier[0];shot.damageMin*=multiplier[0];shot.speed*=multiplier[1];shot.setDeltaMovement(shot.getDeltaMovement().scale(multiplier[1]));
  shot.getPersistentData().put(KEY,gun.copyWithCount(1).save(shot.registryAccess()));
 }
 public static void impact(GenericProjectile shot,HitResult hit){
  if(shot.level().isClientSide||!shot.getPersistentData().contains(KEY))return;
  var stack=ItemStack.parseOptional(shot.registryAccess(),shot.getPersistentData().getCompound(KEY));
  var arrow=new Arrow(shot.level(),shot.getX(),shot.getY(),shot.getZ(),new ItemStack(Items.ARROW),stack);
  arrow.setOwner(shot.getShooter());
  AffixHelper.streamAffixes(stack).forEach(a->a.onProjectileImpact(arrow,hit,hit.getType()));
 }
}