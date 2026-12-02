package techguns.client;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;

public final class GunControls {
    private static boolean migrated;
    private static KeyMapping vanilla(KeyMapping custom, Options options) {
        return custom == ClientModEvents.SHOOT ? options.keyAttack : options.keyUse;
    }
    public static KeyMapping effective(KeyMapping custom) {
        return custom.isUnbound() ? vanilla(custom, Minecraft.getInstance().options) : custom;
    }
    private static boolean clearDuplicate(KeyMapping custom, Options options) {
        KeyMapping normal = vanilla(custom, options);
        if (custom.isUnbound() || !custom.getKey().equals(normal.getKey()) ||
                custom.getKeyModifier() != normal.getKeyModifier()) return false;
        custom.setKeyModifierAndCode(custom.getDefaultKeyModifier(), InputConstants.UNKNOWN);
        return true;
    }
    public static void migrate() {
        Minecraft client = Minecraft.getInstance();
        if (migrated || client.player == null) return;
        migrated = true;
        Options options = client.options;
        boolean shoot = clearDuplicate(ClientModEvents.SHOOT, options);
        boolean aim = clearDuplicate(ClientModEvents.AIM, options);
        if (shoot || aim) {
            KeyMapping.resetMapping();
            options.save();
        }
    }
}
