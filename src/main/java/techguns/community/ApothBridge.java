package techguns.community;
import dev.shadowsoffire.apotheosis.Apoth;
import dev.shadowsoffire.apotheosis.loot.LootCategory;
import dev.shadowsoffire.apothic_attributes.api.ALObjects;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.RegisterEvent;
import techguns.items.guns.*;
public final class ApothBridge {
 public static final ResourceLocation ID=ResourceLocation.fromNamespaceAndPath("techguns","firearm");
 static void register(RegisterEvent e){e.register(Apoth.BuiltInRegs.LOOT_CATEGORY.key(),ID,()->new LootCategory(s->s.getItem() instanceof GenericGun && !(s.getItem() instanceof MiningGun),ALObjects.EquipmentSlotGroups.MAINHAND,100));}
}