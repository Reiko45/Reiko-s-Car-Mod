package com.reiko.cars.client.crash;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarDamage;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.client.model.CarModel;
import com.reiko.cars.crash.Airbags;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/**
 * Airbags that have gone off: they fill faster than you can see, go soft over the next few seconds, and hang there limp until somebody
 * packs them away. How far along that is, only each player's own game knows: anything that went off before you saw it has long gone soft.
 */
public final class AirbagLook {
    private static final RenderType CLOTH = RenderType.entityCutoutNoCull(ReikoCars.id("textures/entity/airbag.png"));
    /** How long one takes to fill, stays hard, and takes to go limp, in ticks. */
    private static final float FILLS = 2.2F;
    private static final float HARD = 12.0F;
    private static final float SOFTENS = 60.0F;
    private static final int AROUND = 14;
    private static final int UP = 8;

    /** Which had gone off when it was last drawn, when that was, and when each did. */
    private static final class Seen {
        private int bags;
        private float at;
        private final float[] since = {-1000.0F, -1000.0F, -1000.0F, -1000.0F};
    }

    private static final Map<CarEntity, Seen> SEEN = new WeakHashMap<>();

    private AirbagLook() {
    }

    /** Which side windows there are, for the ones that come down over them. */
    public interface Windows {
        /** How far back the glass of window {@code window} starts and ends between {@code front} and {@code back}, how low and high it is, and how far out at its foot and its head. */
        @Nullable
        float[] between(int window, float front, float back);
    }

    /** Whether {@code car}'s have gone off yet: it's asked while it's whole, to know the moment when they do. */
    public static void watch(CarEntity car) {
        seen(car, 0.0F);
    }

    private static Seen seen(CarEntity car, float partialTick) {
        int bags = car.condition().damage().bags() & Airbags.ALL;
        Seen seen = SEEN.get(car);
        if (seen == null) {
            SEEN.put(car, seen = new Seen());
            seen.bags = bags;
        } else if (seen.bags != bags) {
            for (int i = 0; i < 4; i++) {
                if ((bags & ~seen.bags & 1 << i) != 0) {
                    // (Unless you weren't looking.)
                    seen.since[i] = car.tickCount + partialTick - (car.tickCount - seen.at > 20.0F ? 1000.0F : 0.0F);
                }
            }
            seen.bags = bags;
        }
        seen.at = car.tickCount;
        return seen;
    }

    /** Draws {@code car}'s, in its model's space. */
    public static void draw(CarEntity car, CarModel model, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, Windows windows) {
        Seen seen = seen(car, partialTick);
        float now = car.tickCount + partialTick;
        int bags = seen.bags & Airbags.fitted(car);
        if (bags == 0 || car.seatCount() == 0) {
            return;
        }
        float[][] glass = new float[2][];
        Vec3 driver = car.seatOffset(0);
        double last = driver.z;
        for (int i = 1; i < Math.min(car.seatCount(), 6); i++) {
            last = Math.min(last, car.seatOffset(i).z);
        }
        for (int side = 0; side < 2; side++) {
            if ((bags & (side == 0 ? Airbags.LEFT : Airbags.RIGHT)) != 0) {
                glass[side] = windows.between(side == 0 ? CarDamage.LEFT_WINDOW : CarDamage.RIGHT_WINDOW, (float) -driver.z - 0.14F, (float) -last + 0.4F);
            }
        }
        Cloth cloth = new Cloth(pose.last(), buffers.getBuffer(CLOTH), light, model.leftSign(), model.frontSign());
        // (A wheel's middle is about 6 pixels ahead of the hips behind it, and as far up; the dash is a little further.)
        if ((bags & Airbags.DRIVER) != 0) {
            cloth.pillow(driver.add(0.0, 0.57, 0.3), 0.31F, 0.33F, 0.22F, now - seen.since[0]);
        }
        if ((bags & Airbags.PASSENGER) != 0 && Airbags.isBeside(car)) {
            cloth.pillow(car.seatOffset(1).add(0.0, 0.58, 0.38), 0.33F, 0.34F, 0.26F, now - seen.since[1]);
        }
        for (int side = 0; side < 2; side++) {
            if (glass[side] != null) {
                // (With its door pushed in, it's further in.)
                float in = 0.1F + 0.16F * car.condition().damage().dent(side == 0 ? CarDamage.Zone.LEFT : CarDamage.Zone.RIGHT);
                cloth.curtain(side == 0 ? 1.0F : -1.0F, glass[side], in, now - seen.since[2 + side]);
            }
        }
    }

    /** How full one is after {@code age} ticks, 0 to 1 (a little over, as it snaps open), and how limp. */
    static float full(float age) {
        float t = Mth.clamp(age / FILLS, 0.0F, 1.0F);
        return t < 1.0F ? 1.08F * t * (2.0F - t) : 1.0F + 0.08F * Math.max(0.0F, 1.0F - (age - FILLS) / 3.0F);
    }

    static float limp(float age) {
        float t = Mth.clamp((age - HARD) / SOFTENS, 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    /** Draws cloth in blocks from the car's middle on the ground: left, up and ahead. */
    private record Cloth(PoseStack.Pose pose, VertexConsumer out, int light, float left, float front) {
        /** A round bag out of the wheel, or the dash. */
        private void pillow(Vec3 at, float wide, float high, float deep, float age) {
            float full = Math.max(0.05F, full(age));
            float limp = limp(age);
            Vector3f[][] grid = new Vector3f[UP + 1][AROUND + 1];
            for (int j = 0; j <= UP; j++) {
                float tilt = Mth.PI * j / UP; // from the front of it (at the wheel) to the middle of what you'd see from the seat
                for (int i = 0; i <= AROUND; i++) {
                    float turn = Mth.TWO_PI * i / AROUND;
                    // (Sewn from two rounds of cloth: it bulges, with a seam round the edge.)
                    float r = (float) Math.pow(Mth.sin(tilt), 0.8);
                    float x = Mth.cos(turn) * r;
                    float y = Mth.sin(turn) * r;
                    float z = Mth.cos(tilt);
                    float pucker = 1.0F + 0.05F * Mth.cos(turn * 7.0F) * r * r;
                    // Limp, it's a rag: it hangs from the top of the wheel, folded and flat.
                    float fold = limp * (0.05F * Mth.sin(x * 9.0F + 1.0F) * (0.4F + 0.6F * Math.max(0.0F, -y)));
                    float flat = Mth.lerp(limp, 1.0F, 0.2F);
                    float narrow = Mth.lerp(limp, 1.0F, 0.78F - 0.16F * Math.max(0.0F, -y));
                    float drop = limp * (high * 0.62F + (y < 0.0F ? -y * high * 0.35F : 0.0F));
                    grid[j][i] = new Vector3f((float) at.x + x * wide * pucker * full * narrow, (float) at.y + y * high * pucker * full - drop,
                            (float) at.z + deep * (1.0F - full) + z * deep * full * flat + fold + limp * 0.05F);
                }
            }
            sheet(grid, UP, AROUND, (j, i) -> new float[] {0.5F + 0.5F * Mth.sin(Mth.PI * j / UP) * Mth.cos(Mth.TWO_PI * i / AROUND),
                    0.5F - 0.5F * Mth.sin(Mth.PI * j / UP) * Mth.sin(Mth.TWO_PI * i / AROUND)}, new Vector3f((float) at.x, grid[UP][0].y, (float) at.z + limp * 0.05F));
        }

        /** The one that drops down over the side windows, from the top of the {@code glass}, {@code in} from it: a row of cells, quilted together. */
        private void curtain(float side, float[] glass, float in, float age) {
            float full = Math.max(0.05F, full(age));
            float limp = limp(age);
            float from = -glass[1];
            float to = -glass[0];
            float top = glass[3] - 0.01F;
            float tall = Math.max(0.1F, glass[3] - glass[2]);
            float high = Math.min(0.5F, tall * 0.92F) * full * (1.0F + 0.06F * limp);
            int cells = Math.max(2, Math.round((to - from) / 0.27F));
            int across = cells * 6;
            int down = 6;
            for (int face = -1; face <= 1; face += 2) {
                Vector3f[][] grid = new Vector3f[down + 1][across + 1];
                for (int j = 0; j <= down; j++) {
                    float v = j / (float) down;
                    float x = side * (Mth.lerp(Math.min(1.0F, v * high / tall), glass[5], glass[4]) - in);
                    for (int i = 0; i <= across; i++) {
                        float u = i / (float) across;
                        float round = Mth.sin(Mth.clamp(v, 0.0F, 1.0F) * Mth.PI);
                        float bulge = 0.065F * (float) Math.sqrt(Math.abs(Mth.sin(u * cells * Mth.PI))) * (float) Math.pow(Math.max(0.0F, round), 0.6);
                        float wave = limp * 0.03F * Mth.sin(u * cells * 2.3F + 0.7F) * v;
                        // (Its foot's scalloped, cell by cell; and hangs uneven once it's empty.)
                        float foot = v * v * (0.03F * Math.abs(Mth.sin(u * cells * Mth.PI)) + limp * 0.035F * Mth.sin(u * cells * 1.7F));
                        grid[j][i] = new Vector3f(x + side * face * (bulge * full * Mth.lerp(limp, 1.0F, 0.14F) + 0.003F) + wave, top - v * high - foot, Mth.lerp(u, from, to));
                    }
                }
                sheet(grid, down, across, (j, i) -> new float[] {0.44F + 0.12F * Math.abs(i / 6.0F % 2.0F - 1.0F), 0.34F + 0.32F * j / down},
                        new Vector3f(side * (glass[4] - in) - side * face * 4.0F, top - high / 2.0F, (from + to) / 2.0F));
            }
        }

        private interface Lay {
            float[] at(int j, int i);
        }

        /** Draws a grid of cloth: rounded, so with every corner's own normal, facing away from {@code inside}. */
        private void sheet(Vector3f[][] grid, int rows, int columns, Lay lay, Vector3f inside) {
            for (int j = 0; j < rows; j++) {
                for (int i = 0; i < columns; i++) {
                    int[][] at = {{j, i}, {j, i + 1}, {j + 1, i + 1}, {j + 1, i}};
                    for (int[] c : at) {
                        Vector3f p = grid[c[0]][c[1]];
                        Vector3f across = new Vector3f(grid[c[0]][Math.min(columns, c[1] + 1)]).sub(grid[c[0]][Math.max(0, c[1] - 1)]);
                        Vector3f down = new Vector3f(grid[Math.min(rows, c[0] + 1)][c[1]]).sub(grid[Math.max(0, c[0] - 1)][c[1]]);
                        Vector3f normal = across.cross(down);
                        Vector3f away = new Vector3f(p).sub(inside);
                        if (normal.lengthSquared() < 1.0E-10F) {
                            normal.set(away);
                        }
                        if (normal.dot(away) < 0.0F) {
                            normal.negate();
                        }
                        normal.normalize();
                        float[] uv = lay.at(c[0], c[1]);
                                                out.addVertex(pose, left * p.x, 1.501F - p.y, front * p.z).setColor(0xFFFFFFFF).setUv(uv[0], uv[1]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                                .setNormal(pose, left * normal.x, -normal.y, front * normal.z);
                    }
                }
            }
        }
    }
}
