package techguns.client.render.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraftforge.registries.ForgeRegistries;
import com.mojang.math.Matrix3f;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
import techguns.TGConfig;
import techguns.api.guns.GunHandType;
import techguns.items.guns.GenericGun;

import java.util.HashMap;
import java.util.Map;

/**
 * The player's arms on a gun in first person. Every gun has its own grip points on its model (the pistol grip for the
 * shooting hand, the handguard or fore-grip for the other one); the hands are put on those points after all of the
 * gun's own transforms, so they stay on the gun while it bobs, kicks and reloads. Each arm runs from the hand back
 * towards its shoulder below the camera.
 */
public final class FirstPersonGunArms {
    private static final float PX = 1F / 16F;
    /** Forearm directions in camera space. Mirror the X axis for left-handed players. */
    private static final Vector3f BACK_DIRECTION = new Vector3f(-0.28F, 0.55F, -0.79F);
    private static final Vector3f FRONT_DIRECTION = new Vector3f(0.44F, 0.43F, -0.79F);
    /** Which way the inside of each arm faces, camera space, right-handed player. */
    private static final Vector3f BACK_INSIDE = new Vector3f(-1F, 0.3F, 0F);
    private static final Vector3f FRONT_INSIDE = new Vector3f(-0.4F, -1F, 0F);
    /** Vanilla arm proportions: 3-4 px wide, 12 px long; avoid stretching 4 texture pixels to 36. */
    private static final float ARM_SCALE = 0.90F;
    private static final Map<String, float[]> GRIPS = grips();
    private static final Map<GenericGun, float[]> CACHE = new HashMap<>();

    /** Grip points in the model space of each gun renderer: back hand x,y,z then front hand x,y,z. */
    private static Map<String, float[]> grips() {
        var m = new HashMap<String, float[]>();
        m.put("handcannon",new float[]{-0.780000F,0.233000F,0.031200F,0.320000F,0.233000F,0.056300F});
        m.put("sawedoff",new float[]{-0.900000F,0.295000F,0.062500F,-0.080000F,0.208000F,0.062500F});
        m.put("revolver",new float[]{-0.357500F,0.440000F,0.062500F});
        m.put("ak47",new float[]{-0.0312F,0.3667F,0.5067F,-0.0312F,0.1267F,-1.4933F});
        m.put("m4",new float[]{-0.031300F,0.357500F,0.500000F,0.032333F,0.220000F,-0.926833F});
        m.put("thompson",new float[]{-0.200000F,0.326000F,0.062500F,0.625000F,0.170000F,0.062500F});
        m.put("pistol",new float[]{-0.136200F,0.366700F,0.633300F});
        m.put("lmg",new float[]{-0.031300F,0.357500F,0.500000F,0.036283F,0.300000F,-0.827117F});
        m.put("boltaction",new float[]{-0.600000F,0.130000F,0.115000F,0.080000F,0.145000F,0.062500F});
        m.put("flamethrower",new float[]{-0.335000F,0.320000F,0.031200F,0.760000F,0.545000F,0.031300F});
        m.put("biogun",new float[]{-0.680000F,0.510000F,0.125000F,0.340000F,0.220000F,0.201000F});
        m.put("rocketlauncher",new float[]{0.405000F,0.280000F,0.122000F,1.080000F,0.170000F,0.062500F});
        m.put("minigun",new float[]{0.312500F,0.263750F,0.000000F,0.750000F,0.263750F,0.000000F});
        m.put("combatshotgun",new float[]{-0.480000F,0.220000F,0.062500F,0.812500F,0.265625F,0.062500F});
        m.put("grimreaper",new float[]{-0.379792F,0.600000F,-0.000570F,0.420000F,0.600000F,-0.031200F});
        m.put("pdw",new float[]{-0.637279F,0.404890F,-0.080720F,0.000191F,0.625370F,0.046392F});
        m.put("as50",new float[]{-0.130000F,0.290000F,0.550000F,0.120000F,-0.100000F,-0.640000F});
        m.put("teslagun",new float[]{-0.810000F,0.420000F,-0.073800F,0.215211F,0.460000F,0.085989F});
        m.put("m4_infiltrator",new float[]{-0.031300F,0.357500F,0.500000F,0.010383F,0.220000F,-0.676217F});
        m.put("goldenrevolver",new float[]{-0.263300F,0.413300F,-0.042500F});
        m.put("pulserifle",new float[]{0.000000F,0.413000F,0.000000F});
        m.put("lasergun",new float[]{-0.250000F,0.357000F,0.062500F});
        m.put("alienblaster",new float[]{-0.136200F,0.273300F,0.626700F});
        m.put("netherblaster",new float[]{0.000000F,0.357500F,0.587500F,-0.043700F,0.357500F,-0.212500F});
        m.put("blasterrifle",new float[]{-0.110000F,0.350000F,0.280000F,0.108000F,0.080000F,-0.200000F});
        m.put("powerhammer",new float[]{-0.310000F,0.408000F,-0.073800F,0.202000F,0.344000F,0.031300F});
        m.put("aug",new float[]{-0.031200F,0.203524F,0.394449F,0.036646F,0.220000F,-0.745754F});
        m.put("sonicshotgun",new float[]{-0.385454F,0.563988F,0.062500F,1.040000F,0.388750F,0.062500F});
        m.put("chainsaw",new float[]{-0.926000F,-0.075000F,0.062500F,0.218000F,-0.696000F,-0.250000F});
        m.put("scatterbeamrifle",new float[]{-0.136200F,0.240000F,0.640000F,-0.031200F,0.170000F,-0.860000F});
        m.put("nucleardeathray",new float[]{-0.505000F,0.440000F,-0.125000F,-0.438000F,0.376000F,0.655000F});
        m.put("mac10",new float[]{-0.031200F,0.421236F,0.548371F});
        m.put("mibgun",new float[]{-0.105000F,0.626700F,0.303300F});
        m.put("scar",new float[]{-0.136200F,0.300000F,0.640000F,0.066230F,0.169987F,-0.785162F});
        m.put("vector",new float[]{-0.136300F,0.224500F,0.600000F,0.031733F,0.515500F,-0.739933F});
        m.put("guidedmissilelauncher",new float[]{0.991192F,0.480000F,-0.122976F,2.000000F,0.700000F,-0.031200F});
        m.put("miningdrill",new float[]{-0.220000F,0.357500F,0.068700F,0.250000F,0.388750F,0.031300F});
        m.put("tfg",new float[]{-0.260000F,0.357000F,0.062500F,0.580000F,0.220000F,0.062600F});
        m.put("laserpistol",new float[]{-0.136200F,0.383300F,0.633300F});
        m.put("shishkebap",new float[]{-0.074246F,0.200000F,0.114246F});
        m.put("grenadelauncher",new float[]{-6.88F,-2.24F,0.125F,5.44F,-2.72F,-0.1F});
        m.put("gaussrifle",new float[]{0.4222F,-0.3333F,0.0625F,-1.5556F,-0.4F,0.0625F});
        return m;
    }

    static float[] gripsOf(GenericGun gun) {
        return CACHE.computeIfAbsent(gun, g -> {
            var key = ForgeRegistries.ITEMS.getKey(g);
            return key == null ? null : GRIPS.get(key.getPath());
        });
    }

    /** Keep compact arms on the largest gun models; wrists still follow each model's grip points. */
    private static float armScale(GenericGun gun) {
        if (gun == techguns.TGuns.minigun.get()) return 0.86F;
        if (gun == techguns.TGuns.mac10.get()) return 0.88F;
        // Compact first-person arms around the actual handles of these two large tools.
        if (gun == techguns.TGuns.chainsaw.get() || gun == techguns.TGuns.nucleardeathray.get()) return 0.88F;
        if (gun == techguns.TGuns.lasergun.get() || gun == techguns.TGuns.tfg.get()) return 0.88F;
        return ARM_SCALE;
    }

    /** Called by the gun renderer with the pose its model was just drawn with. */
    private static Matrix4f handView = Matrix4f.createScaleMatrix(1, 1, 1);
    static void captureHandView(PoseStack pose) {
        handView = new Matrix4f(pose.last().pose());
    }
    private static Vector3f viewDirection(Vector3f vector) {
        var direction = new com.mojang.math.Vector4f(vector.x(), vector.y(), vector.z(), 0);
        direction.transform(handView);
        return new Vector3f(direction);
    }

    static void render(GenericGun gun, boolean leftHandContext, PoseStack pose, MultiBufferSource buffers, int light, float fire, float reload) {
        if (!TGConfig.cl_firstPersonArms) return;
        var game = Minecraft.getInstance();
        AbstractClientPlayer player = game.player;
        if (player == null || player.isInvisible() || !game.options.getCameraType().isFirstPerson()) return;
        float[] grip = gripsOf(gun);
        if (grip == null) return;
        HumanoidArm main = player.getMainArm();
        // the gun in the off hand (dual wielding) gets no arms of its own drawn twice
        boolean mainHandGun = leftHandContext == (main == HumanoidArm.LEFT);
        if (!mainHandGun) return;
        float o = main == HumanoidArm.RIGHT ? 1 : -1;
        boolean slim = "slim".equals(player.getModelName());
        float scale = armScale(gun);
        Matrix4f model = new Matrix4f(pose.last().pose());
        var skin = player.getSkinTextureLocation();
        arm(buffers, skin, light, slim, main == HumanoidArm.RIGHT, transform(model, new Vector3f(grip[0], grip[1], grip[2])),
                mirror(BACK_DIRECTION, o), inside(BACK_INSIDE, o),
                player.isModelPartShown(main == HumanoidArm.RIGHT ? PlayerModelPart.RIGHT_SLEEVE : PlayerModelPart.LEFT_SLEEVE), scale);
        boolean twoHanded = gun != techguns.TGuns.mac10.get() && gun.getGunHandType() != GunHandType.ONE_HANDED && grip.length >= 6 && player.getOffhandItem().isEmpty();
        if (twoHanded) {
            float foreX = grip[3];
            // the pump of the combat shotgun slides back after each shot and at the end of a reload; the hand rides on it
            if (gun == techguns.TGuns.combatshotgun.get()) foreX -= 0.8F * pumpProgress(fire, reload);
            Vector3f fore = transform(model, new Vector3f(foreX, grip[4], grip[5]));
            // Combat Shotgun uses shells and a moving pump; there is no removable magazine.
            arm(buffers, skin, light, slim, main != HumanoidArm.RIGHT, fore,
                    mirror(FRONT_DIRECTION, o), inside(FRONT_INSIDE, o),
                    player.isModelPartShown(main == HumanoidArm.RIGHT ? PlayerModelPart.LEFT_SLEEVE : PlayerModelPart.RIGHT_SLEEVE), scale);
        }
    }


    /** Same pump travel as the combat shotgun model. */
    private static float pumpProgress(float fire, float reload) {
        float pump = 0;
        if (fire >= 0.65F && fire <= 0.95F) pump = (fire - 0.65F) * 3.333333F;
        else if (reload >= 0.9F) pump = (reload - 0.9F) * 10F;
        return pump > 0.5F ? 1 - pump : pump;
    }

    private static Vector3f mirror(Vector3f v, float o) { return new Vector3f(v.x() * o, v.y(), v.z()); }
    /** The arm's +x is its inside for the right arm and its outside for the left one, so mirroring flips y and z. */
    private static Vector3f inside(Vector3f v, float o) { return o > 0 ? v.copy() : new Vector3f(v.x(), -v.y(), -v.z()); }

    private static void arm(MultiBufferSource buffers, net.minecraft.resources.ResourceLocation skin, int light, boolean slim, boolean right,
                            Vector3f hand, Vector3f direction, Vector3f insideHint, boolean sleeve, float armScale) {
        Vector3f down = viewDirection(direction);
        insideHint = viewDirection(insideHint);
        if (down.dot(down) < 1e-6F) return;
        down.normalize();
        Vector3f ex = insideHint.copy(); Vector3f projection=down.copy(); projection.mul(insideHint.dot(down)); ex.sub(projection);
        if (ex.dot(ex) < 1e-6F) return;
        ex.normalize();
        Vector3f ez = ex.copy(); ez.cross(down);
        Matrix4f m=new Matrix4f();
        m.load(java.nio.FloatBuffer.wrap(new float[]{ex.x(),ex.y(),ex.z(),0,down.x(),down.y(),down.z(),0,ez.x(),ez.y(),ez.z(),0,hand.x(),hand.y(),hand.z(),1}));
        float width = slim ? 3 : 4;
        float x0 = right ? (slim ? -2 : -3) : -1;
        float centre = x0 + width / 2;
        // Scale based on the particular weapon, and stop the forearm short of the camera.
        float upperLength = 4F;
        m.multiply(Matrix4f.createScaleMatrix(armScale,armScale,armScale)); m.multiplyWithTranslation(-centre * PX, -9.5F * PX, 0);
        Matrix3f normal = new Matrix3f(); normal.load(java.nio.FloatBuffer.wrap(new float[]{ex.x(), ex.y(), ex.z(), down.x(), down.y(), down.z(), ez.x(), ez.y(), ez.z()}));
        int u = right ? 40 : 32, v = right ? 16 : 48;
        draw(buffers.getBuffer(RenderType.entityCutoutNoCull(skin)), m, normal, light, x0, width, u, v, 0F, upperLength);
        if (sleeve) draw(buffers.getBuffer(RenderType.entityTranslucent(skin)), m, normal, light, x0, width, right ? 40 : 48, right ? 32 : 48, 0.25F, upperLength);
    }

    /** Keep the wrist and 8px forearm untouched. Fill the gap to the shoulder with
     * actual short cubes textured in repeated 4px strips instead of stretching one strip. */
    private static void draw(VertexConsumer out, Matrix4f m, Matrix3f n, int light, float x0, float w,
                             int u, int v, float grow, float upperLength) {
        box(out, m, n, light, x0 - grow, 2, -2 - grow, x0 + w + grow, 10 + grow, 2 + grow, u, v, w, 4, 12, true);
        float drawn = 0F;
        while (drawn < upperLength - 0.001F) {
            float segment = Math.min(4F, upperLength - drawn);
            float top = 2F - drawn;
            box(out, m, n, light, x0 - grow, top - segment, -2 - grow,
                    x0 + w + grow, top, 2 + grow, u, v, w, 0, segment, false);
            drawn += segment;
        }
        // A closed shoulder end prevents the exposed hollow opening seen at some angles.
        float end = 2F - upperLength;
        quad(out, m, n, light, 0, -1, 0,
                x0 - grow, end, 2 + grow, x0 + w + grow, end, 2 + grow,
                x0 + w + grow, end, -2 - grow, x0 - grow, end, -2 - grow,
                u + 4, v, u + 4 + w, v + 4);
    }

    /** Minecraft cube texture layout; vs0..vs1 picks which rows of the arm's side texture span this box. */
    private static void box(VertexConsumer out, Matrix4f m, Matrix3f n, int light, float x0, float y0, float z0, float x1, float y1, float z1,
                            int u, int v, float w, float vs0, float vs1, boolean hand) {
        float d = 4;
        float f0 = u, f1 = u + d, f2 = u + d + w, f3 = u + d + w + w, f4 = u + d + w + d, f5 = u + d + w + d + w;
        float s0 = v + d + vs0, s1 = v + d + vs1;
        quad(out, m, n, light, 1, 0, 0, x1, y0, z0, x1, y0, z1, x1, y1, z1, x1, y1, z0, f2, s0, f4, s1);
        quad(out, m, n, light, -1, 0, 0, x0, y0, z1, x0, y0, z0, x0, y1, z0, x0, y1, z1, f0, s0, f1, s1);
        quad(out, m, n, light, 0, 0, -1, x0, y0, z0, x1, y0, z0, x1, y1, z0, x0, y1, z0, f1, s0, f2, s1);
        quad(out, m, n, light, 0, 0, 1, x1, y0, z1, x0, y0, z1, x0, y1, z1, x1, y1, z1, f4, s0, f5, s1);
        if (hand) quad(out, m, n, light, 0, 1, 0, x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1, f2, v, f3, v + d);
    }

    private static void quad(VertexConsumer out, Matrix4f m, Matrix3f n, int light, float nx, float ny, float nz,
                             float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx, float dy, float dz,
                             float u0, float v0, float u1, float v1) {
        vertex(out, m, n, light, nx, ny, nz, ax, ay, az, u0, v0);
        vertex(out, m, n, light, nx, ny, nz, bx, by, bz, u1, v0);
        vertex(out, m, n, light, nx, ny, nz, cx, cy, cz, u1, v1);
        vertex(out, m, n, light, nx, ny, nz, dx, dy, dz, u0, v1);
    }

    private static void vertex(VertexConsumer out, Matrix4f m, Matrix3f n, int light, float nx, float ny, float nz, float x, float y, float z, float u, float v) {
        out.vertex(m, x * PX, y * PX, z * PX).color(255, 255, 255, 255).uv(u / 64F, v / 64F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(n, nx, ny, nz).endVertex();
    }

    private static Vector3f transform(Matrix4f matrix, Vector3f position) {
        var p=new com.mojang.math.Vector4f(position.x(),position.y(),position.z(),1);
        p.transform(matrix);
        return new Vector3f(p);
    }
    private static Vector3f interpolate(Vector3f from, Vector3f to, float t) {
        var result=from.copy(); result.lerp(to,t); return result;
    }
    private FirstPersonGunArms() {}
}
