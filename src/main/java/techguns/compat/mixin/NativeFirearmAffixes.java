package techguns.compat.mixin;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import dev.shadowsoffire.apotheosis.Apoth;
import dev.shadowsoffire.apotheosis.affix.*;
import dev.shadowsoffire.apotheosis.loot.LootCategory;
import techguns.community.ApothBridge;
@Pseudo @Mixin(targets={"dev.shadowsoffire.apotheosis.affix.AttributeAffix","dev.shadowsoffire.apotheosis.affix.effect.MobEffectAffix","dev.shadowsoffire.apotheosis.affix.effect.EnchantmentAffix"},remap=false)
public abstract class NativeFirearmAffixes {
 @ModifyVariable(method="canApplyTo",at=@At("HEAD"),argsOnly=true,ordinal=0,remap=false)
 private LootCategory techguns$category(LootCategory c){
 if(!ApothBridge.ID.equals(c.getKey()))return c;
 var id=AffixRegistry.INSTANCE.getKey((Affix)(Object)this);
 if(id==null||!id.getNamespace().equals("apotheosis"))return c;
 String p=id.getPath();if(p.startsWith("ranged/mob_effect/"))return Apoth.LootCategories.BOW;
 return switch(p){case "generic/attribute/lucky","ranged/enchantment/prosperous","ranged/attribute/elven","ranged/attribute/streamlined","ranged/attribute/windswept"->Apoth.LootCategories.BOW;case "breaker/attribute/lucky"->Apoth.LootCategories.BREAKER;default->c;};
 }
}