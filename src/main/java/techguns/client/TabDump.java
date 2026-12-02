package techguns.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import techguns.Techguns;

/** QA: once in a world, log the Techguns creative tab contents in order, for cross-version comparison. */
@EventBusSubscriber(modid = Techguns.MODID, value = Dist.CLIENT)
public final class TabDump {
    private static boolean done;
    private TabDump() {}
    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (done || mc.player == null || mc.level == null || !Boolean.getBoolean("techguns.verificationExit")) return;
        done = true;
        var tab = Techguns.TAB.get();
        tab.buildContents(new CreativeModeTab.ItemDisplayParameters(mc.player.connection.enabledFeatures(), true, mc.level.registryAccess()));
        var ids = tab.getDisplayItems().stream().map(s -> BuiltInRegistries.ITEM.getKey(s.getItem()).getPath()).toList();
        var foreign = new java.util.ArrayList<String>();
        for (var other : BuiltInRegistries.CREATIVE_MODE_TAB) if (other != tab && other.getType() == CreativeModeTab.Type.CATEGORY) {
            other.buildContents(new CreativeModeTab.ItemDisplayParameters(mc.player.connection.enabledFeatures(), true, mc.level.registryAccess()));
            other.getDisplayItems().stream().filter(s -> Techguns.MODID.equals(BuiltInRegistries.ITEM.getKey(s.getItem()).getNamespace())).forEach(s -> foreign.add(BuiltInRegistries.CREATIVE_MODE_TAB.getKey(other) + ":" + BuiltInRegistries.ITEM.getKey(s.getItem()).getPath()));
        }
        Techguns.LOGGER.info("TECHGUNS_TAB_ITEMS {}: {}", ids.size(), String.join(",", ids));
        Techguns.LOGGER.info("TECHGUNS_TAB_FOREIGN {}: {}", foreign.size(), String.join(",", foreign));
    }
}
