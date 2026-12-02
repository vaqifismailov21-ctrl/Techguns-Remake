package techguns.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

/**
 * QA worlds on 1.19.2: take the registries the vanilla "Create World" screen loads (builtin + datapack worldgen, so
 * Techguns structures and their tags resolve), then create a superflat world from that same registry access.
 * Using RegistryAccess.builtinCopy() directly gives the server registries that lack datapack content.
 */
public final class QaWorld {
    private QaWorld() {}
    public static void createFlat(Minecraft mc, String name, LevelSettings settings, long seed) {
        CreateWorldScreen.openFresh(mc, null);
        if (!(mc.screen instanceof CreateWorldScreen screen)) throw new IllegalStateException("Create World screen did not open");
        var registries = screen.worldGenSettingsComponent.registryHolder();
        var generator = registries.registryOrThrow(net.minecraft.core.Registry.WORLD_PRESET_REGISTRY).getHolderOrThrow(WorldPresets.FLAT).value().createWorldGenSettings(seed, false, false);
        mc.createWorldOpenFlows().createFreshLevel(name, settings, registries, generator);
    }
}
