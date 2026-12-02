package techguns.client;

import net.neoforged.fml.common.EventBusSubscriber;

import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import techguns.Techguns;

/**
 * Connected textures for decor and ore drill blocks.
 * CTM reads the texture metadata shipped with the mod directly.
 * For Athena and Fusion a small built-in resource pack is added, only when that mod is installed.
 */
@EventBusSubscriber(modid = Techguns.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ConnectedTexturesCompat {
    private ConnectedTexturesCompat() {}

    @SubscribeEvent
    public static void addPacks(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES) return;
        // Fusion works on the texture itself, so it also covers stairs; prefer it when both are present.
        if (ModList.get().isLoaded("fusion")) add(event, "techguns_fusion", "Techguns + Fusion");
        else if (ModList.get().isLoaded("athena")) add(event, "techguns_athena", "Techguns + Athena");
    }

    private static void add(AddPackFindersEvent event, String folder, String title) {
        event.addPackFinders(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Techguns.MODID, "resourcepacks/" + folder),
                PackType.CLIENT_RESOURCES, Component.literal(title), PackSource.BUILT_IN, true, Pack.Position.TOP);
    }
}
