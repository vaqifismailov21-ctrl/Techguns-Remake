package techguns.gametest;

import java.lang.reflect.Field;
import net.minecraft.gametest.framework.GameTestServer;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.storage.PrimaryLevelData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import techguns.Techguns;

/**
 * Game test server only. NeoForge 1.21.1 runs game tests in vanilla's test world, created with structures switched off
 * (GameTestServer.WORLD_OPTIONS); the 1.20.1 Forge build ran them in a normal world with structures on. The structure
 * tests check real generation and /locate, so the test world gets structure generation back before its levels load.
 * Nothing changes on any other server or client.
 */
@EventBusSubscriber(modid = Techguns.MODID)
public final class GameTestWorldOptions {
    @SubscribeEvent public static void beforeLevelsLoad(ServerAboutToStartEvent event) {
        if (!(event.getServer() instanceof GameTestServer) || !(event.getServer().getWorldData() instanceof PrimaryLevelData data)) return;
        try {
            for (Field field : PrimaryLevelData.class.getDeclaredFields()) {
                if (field.getType() != WorldOptions.class) continue;
                field.setAccessible(true);
                field.set(data, ((WorldOptions) field.get(data)).withStructures(true));
            }
            Techguns.LOGGER.info("TECHGUNS_GAMETEST_WORLD: structure generation on: {}", data.worldGenOptions().generateStructures());
        } catch (ReflectiveOperationException | RuntimeException e) {
            Techguns.LOGGER.error("TECHGUNS_GAMETEST_WORLD: could not switch structure generation on", e);
        }
    }
    private GameTestWorldOptions() {}
}
