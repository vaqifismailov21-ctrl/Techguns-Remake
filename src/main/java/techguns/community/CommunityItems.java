package techguns.community;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.registries.*;
@EventBusSubscriber(modid="techguns",bus=EventBusSubscriber.Bus.MOD)
public final class CommunityItems {
    static final ResourceLocation ID=ResourceLocation.fromNamespaceAndPath("techguns","recruit_contract");
    @SubscribeEvent public static void register(RegisterEvent e){if(ModList.get().isLoaded("apotheosis"))ApothBridge.register(e); e.register(net.minecraft.core.registries.Registries.ITEM,ID,Recruit::new);}
    @SubscribeEvent public static void tab(BuildCreativeModeTabContentsEvent e){
        if(e.getTab()==techguns.Techguns.TAB.get())e.accept(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ID));
    }

}

