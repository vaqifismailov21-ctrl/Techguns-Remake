package techguns.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import techguns.Techguns;

/** QA: once in a world, log the Techguns creative tab contents in order, for cross-version comparison. */
@Mod.EventBusSubscriber(modid = Techguns.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class TabDump {
    private static boolean done;
    private TabDump() {}
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event) {
        var mc = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || done || mc.player == null || mc.level == null || !Boolean.getBoolean("techguns.verificationExit")) return;
        done = true;
        var list = NonNullList.<ItemStack>create(); Techguns.TAB.fillItemList(list);
        var ids = list.stream().map(s -> ForgeRegistries.ITEMS.getKey(s.getItem()).getPath()).toList();
        var foreign = new java.util.ArrayList<String>();
        for (var other : CreativeModeTab.TABS) if (other != Techguns.TAB && other != CreativeModeTab.TAB_SEARCH && other != CreativeModeTab.TAB_HOTBAR && other != CreativeModeTab.TAB_INVENTORY) {
            var items = NonNullList.<ItemStack>create(); other.fillItemList(items);
            items.stream().filter(s -> Techguns.MODID.equals(ForgeRegistries.ITEMS.getKey(s.getItem()).getNamespace())).forEach(s -> foreign.add(other.getRecipeFolderName() + ":" + ForgeRegistries.ITEMS.getKey(s.getItem()).getPath()));
        }
        var search = NonNullList.<ItemStack>create(); CreativeModeTab.TAB_SEARCH.fillItemList(search);
        long searchable = search.stream().filter(s -> Techguns.MODID.equals(ForgeRegistries.ITEMS.getKey(s.getItem()).getNamespace())).count();
        Techguns.LOGGER.info("TECHGUNS_TAB_ITEMS {}: {}", ids.size(), String.join(",", ids));
        Techguns.LOGGER.info("TECHGUNS_TAB_FOREIGN {}: {}", foreign.size(), String.join(",", foreign));
        Techguns.LOGGER.info("TECHGUNS_TAB_SEARCHABLE {}", searchable);
    }
}
