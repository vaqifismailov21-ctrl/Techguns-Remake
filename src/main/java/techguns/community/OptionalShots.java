package techguns.community;
import net.minecraftforge.fml.ModList;
import techguns.entities.projectiles.*;
import net.minecraft.world.phys.HitResult;
public final class OptionalShots {
    private static final boolean ENABLED=ModList.get().isLoaded("apotheosis");
    public static void capture(GenericProjectile shot, EnumBulletFirePos side){
        if(ENABLED) ApotheosisShots.capture(shot,side);
    }
    public static void impact(GenericProjectile shot, HitResult hit){
        if(ENABLED) ApotheosisShots.impact(shot,hit);
    }
}
