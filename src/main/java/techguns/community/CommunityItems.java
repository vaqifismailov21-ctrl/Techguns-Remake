package techguns.community;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.*;
@Mod.EventBusSubscriber(modid="techguns",bus=Mod.EventBusSubscriber.Bus.MOD)
public final class CommunityItems {
    static final ResourceLocation ID=new ResourceLocation("techguns","recruit_contract");
    @SubscribeEvent public static void register(RegisterEvent e){e.register(ForgeRegistries.Keys.ITEMS,ID,Recruit::new);}
    @SubscribeEvent public static void tab(BuildCreativeModeTabContentsEvent e){
        if(e.getTab()==techguns.Techguns.TAB.get())e.accept(()->ForgeRegistries.ITEMS.getValue(ID));
    }
    @SubscribeEvent public static void setup(FMLCommonSetupEvent e){
        if(ModList.get().isLoaded("apotheosis"))e.enqueueWork(()->ApothBridge.register());
    }
}

