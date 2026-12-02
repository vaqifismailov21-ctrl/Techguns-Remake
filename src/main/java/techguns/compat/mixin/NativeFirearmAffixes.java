package techguns.compat.mixin;
import shadows.apotheosis.adventure.affix.Affix;
import shadows.apotheosis.adventure.loot.LootCategory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Pseudo
@Mixin(targets={"shadows.apotheosis.adventure.affix.AttributeAffix","shadows.apotheosis.adventure.affix.effect.PotionAffix"},remap=false)
public abstract class NativeFirearmAffixes {
    @ModifyVariable(method="canApplyTo",at=@At("HEAD"),argsOnly=true,ordinal=0,remap=false)
    private LootCategory techguns$category(LootCategory category){
        if(!"techguns_firearm".equals(category.getName())) return category;
        var id=((Affix)(Object)this).getId();
        if(id==null || !id.getNamespace().equals("apotheosis")) return category;
        String path=id.getPath();
        if(path.startsWith("ranged/mob_effect/")) return LootCategory.BOW;
        return switch(path){
            case "ranged/attribute/elven","ranged/attribute/streamlined","ranged/attribute/windswept" -> LootCategory.BOW;
            case "breaker/attribute/lucky" -> LootCategory.PICKAXE;
            default -> category;
        };
    }
}
