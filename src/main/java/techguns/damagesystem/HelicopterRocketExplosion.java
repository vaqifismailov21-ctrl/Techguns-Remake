package techguns.damagesystem;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public final class HelicopterRocketExplosion extends TGExplosion {
    public HelicopterRocketExplosion(Level world, Entity owner, Entity rocket, double damage) {
        super(world, owner, rocket, rocket.getX(), rocket.getY(), rocket.getZ(), damage, 0, 2, 6, 0);
    }

    @Override
    protected double damageAt(double distance) {
        if (distance <= primaryRadius) return primaryDamage;
        if (distance >= secondaryRadius) return 0;
        return primaryDamage * (secondaryRadius - distance) / (secondaryRadius - primaryRadius);
    }
}
