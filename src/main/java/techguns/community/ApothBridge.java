package techguns.community;
import dev.shadowsoffire.apotheosis.adventure.loot.LootCategory;
import net.minecraft.world.entity.EquipmentSlot;
import techguns.items.guns.*;
public final class ApothBridge {
    static void register(){
        LootCategory.register(LootCategory.SWORD,"techguns_firearm",s->s.getItem() instanceof GenericGun && !(s.getItem() instanceof MiningGun),new EquipmentSlot[]{EquipmentSlot.MAINHAND});
    }
}
