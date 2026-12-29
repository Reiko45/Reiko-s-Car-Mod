package com.reiko.cars.client.crash;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.crash.Belt;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.VillagerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.joml.Vector3f;

/** The belt across whoever's got one on: over the shoulder by the door and across the lap, the lap alone, or a racing harness's straps. */
public final class BeltLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    private static final RenderType WEB = RenderType.entityCutoutNoCull(ReikoCars.id("textures/entity/seat_belt.png"));
    private static final int BLACK = 0xFF2B2D33;
    private static final int RED = 0xFFC3282A;
    private static final int STEEL = 0xFFC6CBD2;
    private static final int BUTTON = 0xFFD8322C;
    /** How far a strap stands out from the clothes. */
    private static final float OFF = 0.32F;
    private static final float ARMOR = 1.1F;

    private BeltLayer(RenderLayerParent<T, M> renderer) {
        super(renderer);
    }

    /** Puts it on every kind of player, and on whatever else is shaped like one. */
    public static void addTo(EntityRenderersEvent.AddLayers event) {
        event.getSkins().forEach(skin -> add(event.getSkin(skin)));
        for (EntityType<?> type : event.getEntityTypes()) {
            if (event.getRenderer(type) instanceof LivingEntityRenderer<?, ?> renderer) {
                add(renderer);
            }
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void add(Object renderer) {
        if (renderer instanceof LivingEntityRenderer living && (living.getModel() instanceof HumanoidModel || living.getModel() instanceof VillagerModel)) {
            living.addLayer(new BeltLayer(living));
        }
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, T rider, float limbSwing, float limbSwingAmount, float partialTick, float age, float yaw, float pitch) {
        if (!(rider.getVehicle() instanceof CarEntity car) || rider.isInvisible() || !Belt.holds(car, rider)) {
            return;
        }
        int seat = car.seatOf(rider);
        Belt belt = Belt.at(car, seat);
        M model = getParentModel();
        ModelPart body = model instanceof HumanoidModel<?> humanoid ? humanoid.body : model instanceof VillagerModel<?> villager ? villager.root().getChild("body") : null;
        if (body == null || !body.visible) {
            return;
        }
        pose.pushPose();
        if (model.young) {
            pose.scale(0.5F, 0.5F, 0.5F);
            pose.translate(0.0F, 1.5F, 0.0F);
        }
        body.translateAndRotate(pose);
        pose.scale(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);
        float deep = (model instanceof VillagerModel ? 3.5F : 2.0F) + (rider.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof ArmorItem ? ARMOR : OFF);
        Straps straps = new Straps(pose.last(), buffers.getBuffer(WEB), light, deep);
        // (The door's on the driver's left; a model's left is +x.)
        float door = car.seatOffset(seat).x >= 0.0 ? 1.0F : -1.0F;
        if (belt == Belt.HARNESS) {
            for (float side : new float[] {-1.0F, 1.0F}) {
                straps.band(RED, 1.7F, side * 2.6F, -3.0F, 5.5F, side * 2.6F, -0.35F, 1.0F);
                straps.band(RED, 1.7F, side * 2.6F, -0.35F, 1.0F, side * 2.6F, -0.35F, -deep);
                straps.band(RED, 1.7F, side * 2.6F, -0.35F, -deep, side * 0.9F, 8.3F, -deep);
            }
            straps.lap(RED, 1.7F, 9.1F);
            straps.box(STEEL, -1.2F, 7.7F, -deep - 0.45F, 1.2F, 10.1F, -deep);
            straps.box(BUTTON, -0.55F, 8.35F, -deep - 0.7F, 0.55F, 9.45F, -deep - 0.45F);
        } else {
            if (belt == Belt.THREE_POINT) {
                straps.band(BLACK, 1.5F, door * 5.2F, -3.2F, 5.5F, door * 3.1F, -0.35F, 1.0F);
                straps.band(BLACK, 1.5F, door * 3.1F, -0.35F, 1.0F, door * 3.1F, -0.35F, -deep);
                straps.band(BLACK, 1.5F, door * 3.1F, -0.35F, -deep, -door * 3.8F, 8.7F, -deep);
            }
            straps.lap(BLACK, 1.5F, 9.1F);
            straps.box(STEEL, -door * 4.35F - 0.45F, 8.1F, -deep - 0.25F, -door * 4.35F + 0.45F, 9.9F, -deep + 0.6F);
            straps.box(BUTTON, -door * 4.35F - 0.3F, 9.3F, -deep - 0.4F, -door * 4.35F + 0.3F, 9.7F, -deep - 0.25F);
        }
        pose.popPose();
    }

    @Override
    protected ResourceLocation getTextureLocation(T rider) {
        return ReikoCars.id("textures/entity/seat_belt.png");
    }

    /** Draws straps round a chest that's {@code deep} from its middle to its front, in a model's pixels: y down, and -z the front. */
    private record Straps(PoseStack.Pose pose, VertexConsumer out, int light, float deep) {
        /** Across the lap, from one hip round to the other. */
        private void lap(int color, float wide, float y) {
            float side = 4.0F + deep - 2.0F;
            band(color, wide, side, y + 1.4F, 2.0F, side, y, -deep);
            band(color, wide, side, y, -deep, -side, y, -deep);
            band(color, wide, -side, y, -deep, -side, y + 1.4F, 2.0F);
        }

        /** A strap {@code wide} from one place to another: flat against what it's in front of, or beside, or lies on. */
        private void band(int color, float wide, float x0, float y0, float z0, float x1, float y1, float z1) {
            Vector3f along = new Vector3f(x1 - x0, y1 - y0, z1 - z0);
            float length = along.length();
            along.div(length);
            // What it lies against: the chest, unless it runs front to back, over a shoulder (x across) or down a side.
            Vector3f across = Math.abs(along.z) < 0.3F ? new Vector3f(0.0F, 0.0F, -1.0F).cross(along) : Math.abs(x0) > 3.9F && y0 > 5.0F ? new Vector3f(1.0F, 0.0F, 0.0F).cross(along)
                    : new Vector3f(1.0F, 0.0F, 0.0F);
            across.normalize(wide / 2.0F);
            Vector3f face = new Vector3f(along).cross(across).normalize();
            float v = length / 4.0F;
            corner(x0 - across.x, y0 - across.y, z0 - across.z, 0.0F, 0.0F, face, color);
            corner(x0 + across.x, y0 + across.y, z0 + across.z, 1.0F, 0.0F, face, color);
            corner(x1 + across.x, y1 + across.y, z1 + across.z, 1.0F, v, face, color);
            corner(x1 - across.x, y1 - across.y, z1 - across.z, 0.0F, v, face, color);
        }

        private void box(int color, float x0, float y0, float z0, float x1, float y1, float z1) {
            face(color, 0.0F, 0.0F, -1.0F, x0, y0, z0, x1, y0, z0, x1, y1, z0, x0, y1, z0);
            face(color, 0.0F, -1.0F, 0.0F, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1);
            face(color, 0.0F, 1.0F, 0.0F, x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1);
            face(color, -1.0F, 0.0F, 0.0F, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0);
            face(color, 1.0F, 0.0F, 0.0F, x1, y0, z0, x1, y0, z1, x1, y1, z1, x1, y1, z0);
        }

        private void face(int color, float nx, float ny, float nz, float... at) {
            Vector3f face = new Vector3f(nx, ny, nz);
            for (int i = 0; i < 4; i++) {
                corner(at[i * 3], at[i * 3 + 1], at[i * 3 + 2], 0.5F, 0.5F, face, color);
            }
        }

        private void corner(float x, float y, float z, float u, float v, Vector3f face, int color) {
            out.addVertex(pose, x, y, z).setColor(color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, face.x, face.y, face.z);
        }
    }
}
