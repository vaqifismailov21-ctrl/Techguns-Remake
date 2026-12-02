package techguns.gametest;

import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;

/** GameTestHelper.assertTrue/assertFalse and the survival mock player of 1.19.4+, for the 1.19.2 test framework. */
public final class TGAsserts {
    public static void assertTrue(GameTestHelper helper, boolean condition, String message) { if (!condition) throw new GameTestAssertException(message); }
    public static void assertFalse(GameTestHelper helper, boolean condition, String message) { if (condition) throw new GameTestAssertException(message); }
    /** GameTestHelper.makeMockSurvivalPlayer (1.19.4): a mock player that is neither spectator nor creative. */
    public static net.minecraft.world.entity.player.Player makeMockSurvivalPlayer(GameTestHelper helper) {
        return new net.minecraft.world.entity.player.Player(helper.getLevel(), net.minecraft.core.BlockPos.ZERO, 0.0F,
                new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "test-mock-player"), null) {
            @Override public boolean isSpectator() { return false; }
            @Override public boolean isCreative() { return false; }
        };
    }
    private TGAsserts() {}
}
