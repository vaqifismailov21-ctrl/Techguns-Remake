package techguns.client;

import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraftforge.resource.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import techguns.Techguns;

/**
 * Connected textures for decor and ore drill blocks.
 * CTM reads the texture metadata shipped with the mod directly.
 * For Athena and Fusion a small built-in resource pack is added, only when that mod is installed.
 */
@Mod.EventBusSubscriber(modid = Techguns.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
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
        var file = ModList.get().getModFileById(Techguns.MODID).getFile();
        var path = file.findResource("resourcepacks/" + folder);
        String id = Techguns.MODID + ":" + folder;
        event.addRepositorySource((consumer, constructor) -> {
            Pack pack = Pack.create(id, true, () -> new PathPackResources(id, path), constructor, Pack.Position.TOP, PackSource.BUILT_IN);
            if (pack != null) consumer.accept(pack);
        });
    }
}
