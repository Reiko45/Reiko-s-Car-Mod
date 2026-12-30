package com.reiko.cars.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarSignals;
import com.reiko.cars.car.CarType;
import com.reiko.cars.car.WorkVehicles;
import com.reiko.cars.client.badge.BadgeArt;
import com.reiko.cars.client.badge.BadgeHands;
import com.reiko.cars.client.badge.BadgeSpots;
import com.reiko.cars.client.model.CarModel;
import com.reiko.cars.client.paint.PaintShine;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Draws a car in three passes: the paint tinted with the car's colour, then the trim and wheels (whose glass can
 * be see-through: see {@link CarGlass}), with its dirt over them (see {@link CarGrime}), then the lights, which glow
 * while the engine runs.
 */
public final class CarRenderer extends EntityRenderer<CarEntity> {
    private final CarModel model;
    private final ResourceLocation texture;
    private final CarGlass glass;
    private final CarGrime grime;
    private final CarGrime snowCover;
    private final CarWreck wreck;
    @org.jetbrains.annotations.Nullable
    private final Wipers wipers;
    /** Fog, frost and mud on its windows. */
    private final GlassFilm film;
    private final com.reiko.cars.client.care.CareLook care;
    private final Font font;
    @org.jetbrains.annotations.Nullable
    private final PlateMounts.Mount[] plates;
    /** Whether the plates are to be drawn whole, rather than their letters on panels the model has. */
    private boolean platePanels;
    @org.jetbrains.annotations.Nullable
    private final LiveryMounts.Mounts livery;
    /** Where its owner's badges go, or null if it takes none. */
    @org.jetbrains.annotations.Nullable
    private final BadgeSpots badgeSpots;
    private static final ResourceLocation WHITE = ReikoCars.id("textures/misc/white.png");

    public CarRenderer(EntityRendererProvider.Context context, CarType type, ModelLayerLocation layer) {
        super(context);
        this.model = new CarModel(context.bakeLayer(layer));
        this.texture = ReikoCars.id("textures/entity/car/" + type.id() + ".png");
        this.glass = new CarGlass(texture);
        this.grime = new CarGrime(texture, glass);
        this.snowCover = new CarGrime(texture, glass, true);
        this.wreck = new CarWreck(texture, glass, model, type, type.length);
        this.wipers = type.isLittle() || type.isMachine() ? null : new Wipers(model, glass, texture);
        this.film = new GlassFilm(texture, glass, wipers);
        this.care = new com.reiko.cars.client.care.CareLook(texture);
        this.font = context.getFont();
        this.plates = PlateMounts.of(type.id());
        this.livery = LiveryMounts.of(type.id());
        this.badgeSpots = BadgeMounts.spots(type.id(), model, plates);
        this.shadowRadius = type.width * 0.55F;
        model.shine.shape(0.0F, 1.5F - type.height / 2.0F, 0.0F, type.width, type.height, type.length);
        model.wraps = com.reiko.cars.wrap.WrapItem.takes(type) ? com.reiko.cars.client.wrap.WrapLook.readyMade(model, texture) : null;
    }

    /** One that draws {@code model}, a custom car put together from its parts, {@code length} blocks long, with its plates and badges at {@code spots}. */
    public CarRenderer(EntityRendererProvider.Context context, CarType type, float length, CarModel model, ResourceLocation texture, BadgeSpots spots) {
        super(context);
        this.model = model;
        this.texture = texture;
        this.glass = new CarGlass(texture);
        this.grime = new CarGrime(texture, glass);
        this.snowCover = new CarGrime(texture, glass, true);
        this.wreck = new CarWreck(texture, glass, model, type, length);
        this.wipers = new Wipers(model, glass, texture);
        this.film = new GlassFilm(texture, glass, wipers);
        this.care = new com.reiko.cars.client.care.CareLook(texture);
        this.font = context.getFont();
        this.plates = spots.plates();
        this.badgeSpots = spots;
        this.platePanels = true;
        this.livery = null;
        this.shadowRadius = 0.0F; // the renderer it's drawn by has one
    }

    /** Lets go of the textures it made for the car's dirt, snow and scrapes: a custom car that's changed won't need these again. */
    public void close() {
        grime.close();
        snowCover.close();
        wreck.close();
        film.close();
    }

    @Override
    public void render(CarEntity car, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        poseStack.pushPose();
        unmirrorInGui(poseStack);
        if (!(car instanceof com.reiko.cars.custom.CustomCar)) { // (its own renderer's seen to that)
            com.reiko.cars.client.offroad.OffRoadView.settle(car, entityYaw, partialTick, poseStack);
        }
        leanOver(poseStack, car, entityYaw, partialTick);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - entityYaw));
        float towPitch = car.towPitch(partialTick);
        if (towPitch != 0.0F) {
            poseStack.mulPose(Axis.XP.rotationDegrees(towPitch)); // nose up, on a wrecker's wheel-lift (the model faces -z here)
        }
        float hurt = car.getHurtTime() - partialTick;
        float damage = Math.max(0.0F, car.getDamage() - partialTick);
        if (hurt > 0.0F) {
            poseStack.mulPose(Axis.XP.rotationDegrees(Mth.sin(hurt) * hurt * damage / 40.0F * car.getHurtDir()));
        }
        sit(poseStack, car, partialTick);
        boolean near = near(entityRenderDispatcher, car);
        model.showDetail(near);
        boolean wrecked = wreck.setup(car, near);
        float hood = com.reiko.cars.client.custom.RestomodLook.setUp(car, model, trying == null ? car.color() : trying, partialTick, poseStack, buffers,
                inGui() ? 0.0 : Math.sqrt(entityRenderDispatcher.distanceToSqr(car)), light);
        if (car.carType() == com.reiko.cars.car.CarType.EXCAVATOR) {
            model.inCab(poseStack, () -> drawPlates(car, poseStack, buffers, light, wrecked)); // it's on its counterweight
        } else {
            drawPlates(car, poseStack, buffers, light, wrecked);
        }
        drawLivery(car, poseStack, buffers, light, wrecked, hood);
        com.reiko.cars.badge.Badges badges = badgeSpots == null ? com.reiko.cars.badge.Badges.NONE : BadgeHands.on(car);
        drawBadge(badges, poseStack, buffers, light, wrecked, near);
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.translate(0.0F, -1.501F, 0.0F);
        if (wrecked) {
            wreck.pose(new org.joml.Matrix4f(poseStack.last().pose()));
        }

        model.drop(car, partialTick);
        model.pose(car.wheelAngle(partialTick), car.steerAngle(partialTick));
        model.poseRear(car.rearWheelAngle(partialTick));
        model.poseWork(car.bedTilt(partialTick) * WorkVehicles.TIP_DEGREES * Mth.DEG_TO_RAD, car.drumSpin(partialTick));
        model.poseScreed(car.paving() ? 1.5F : 0.0F);
        if (car.carType().isFireTruck()) {
            float out = car.ladderOut(partialTick);
            model.poseLadder(com.reiko.cars.fire.FireLadder.swing(out), com.reiko.cars.fire.FireLadder.extension(out, car.ladderHeight()));
        }
        model.poseMachine(car, partialTick);
        int overlay = OverlayTexture.NO_OVERLAY;
        RenderType solid = RenderType.entityCutoutNoCull(texture);
        // Crash damage (see CarWreck): every pass bends the model the same way, all but the wheels.
        int paint = trying == null ? car.color() : trying;
        PaintShine shine = model.shine;
        glass.measure(shine);
        shine.begin(poseStack.last(), light);
        shine.polished(trying != null ? null : com.reiko.cars.client.care.Glow.of(car, model, poseStack.last()));
        model.renderPaint(poseStack, bent(wrecked, shine.paint(buffers.getBuffer(solid)), CarWreck.SOLID), light, overlay, paint);
        boolean shines = near && PaintShine.isOn();
        // Over the paint (unless that's what's being chosen), a wrap a player's drawn; and on that, whatever lies on the paint.
        MultiBufferSource onTop = trying != null ? buffers : com.reiko.cars.client.wrap.WrapLook.draw(car, model, partialTick, poseStack, buffers, shines, light, overlay,
                consumer -> bent(wrecked, consumer, CarWreck.SOLID));
        com.reiko.cars.client.stripe.StripeLook.draw(car, model, inGui() ? 0.0 : entityRenderDispatcher.distanceToSqr(car), poseStack, buffers, light, overlay,
                consumer -> bent(wrecked, consumer, CarWreck.SOLID));
        glass.measure(shine);
        for (PaintShine.Coat coat : PaintShine.Coat.ALL) {
            if (shines && (model.wears(coat, paint) || shine.isPolished(coat))) {
                model.renderPaint(poseStack, bent(wrecked, shine.coat(coat, buffers.getBuffer(coat.type)), CarWreck.SOLID), light, overlay, paint);
            }
        }
        model.renderLivery(poseStack, painted -> bent(wrecked, onTop.getBuffer(RenderType.entityCutoutNoCull(painted)), CarWreck.SOLID), light, overlay);
        glass.draw(buffers, solid, consumer -> model.renderTrim(poseStack, bent(wrecked, consumer, CarWreck.SOLID), consumer, light, overlay));
        for (PaintShine.Coat coat : PaintShine.Coat.ALL) {
            if (shines) {
                model.renderWheelCoat(coat, poseStack, buffers, light, overlay);
            }
        }
        if (badges.wheels() != null && near) {
            drawCaps(badges.wheels(), badges.level(), poseStack, buffers, light);
        }
        if (near && wrecked && wreck.damage().bags() != 0) {
            com.reiko.cars.client.crash.AirbagLook.draw(car, model, partialTick, poseStack, buffers, light, (window, front, back) -> {
                WindowPanes.Pane pane = wreck.panes(consumer -> {
                    model.renderBody(poseStack, consumer, light, overlay, CarWreck.PAINTWORK);
                    model.renderTrim(poseStack, consumer, CarWreck.SINK, light, overlay);
                }).side(window, front, back);
                return pane == null ? null : new float[] {pane.s0, pane.s1, pane.h0, pane.h1, pane.foot, pane.head};
            });
        } else if (near) {
            com.reiko.cars.client.crash.AirbagLook.watch(car);
        }
        if (wrecked) {
            // Its scrapes, and its cracked and shattered windows.
            wreck.drawOverlays(onTop, consumer -> {
                model.renderBody(poseStack, consumer, light, overlay, CarWreck.PAINTWORK);
                model.renderTrim(poseStack, consumer, CarWreck.SINK, light, overlay);
            });
        }
        if (near && trying == null) {
            // Wax drying on it, or rain standing on it in beads.
            care.draw(car, model, partialTick, poseStack, onTop, light, overlay,
                    consumer -> model.renderPaint(poseStack, bent(wrecked, consumer, CarWreck.SOLID), light, overlay, paint));
        }
        float dirt = car.dirt();
        if (dirt > 0.0F) {
            // Its dirt, over the paint and trim.
            grime.draw(dirt, car.tall(), new org.joml.Matrix4f(poseStack.last().pose()), onTop, consumer -> {
                model.renderBody(poseStack, bent(wrecked, consumer, CarWreck.SOLID), light, overlay, 0xFFFFFFFF);
                model.renderTrim(poseStack, bent(wrecked, consumer, CarWreck.SOLID), consumer, light, overlay);
            });
        }
        float snow = car.snow();
        if (snow > 0.0F) {
            // Snow on its roof, hood and trunk (off the glass while the engine runs: the wipers and heater see to that).
            snowCover.draw(snow, car.tall(), new org.joml.Matrix4f(poseStack.last().pose()), onTop, car.isEngineRunning(), consumer -> {
                model.renderBody(poseStack, bent(wrecked, consumer, CarWreck.SOLID), light, overlay, 0xFFFFFFFF);
                model.renderTrim(poseStack, bent(wrecked, consumer, CarWreck.SOLID), consumer, light, overlay);
            });
        }
        if (car.machineLoad() > 0) {
            MachineLoads.drawHeap(car, model, poseStack, buffers, light);
        }
        if (near) {
            ChainLook.draw(car, model, poseStack, buffers, light);
        }
        if (near && !(wrecked && wreck.damage().roof() > 0.02F)) {
            film.draw(car, new org.joml.Matrix4f(poseStack.last().pose()), buffers, consumer -> model.renderTrim(poseStack, bent(wrecked, consumer, CarWreck.SOLID), CarWreck.SINK, light, overlay));
        }
        if (wipers != null && !(wrecked && wreck.damage().roof() > 0.02F)) { // (they'd hang in the air where the windshield was)
            wipers.render(car, partialTick, poseStack, buffers, light);
        }
        boolean lit = car.isEngineRunning() || car.lightsFlashing() || (car.alarmOn() && CarSignals.blinkOn(car));
        if (lit) {
            model.renderLights(poseStack, bent(wrecked, buffers.getBuffer(RenderType.entityTranslucentEmissive(texture)), CarWreck.LAMPS_LIT),
                    LightTexture.FULL_BRIGHT, overlay);
            if (wrecked && wreck.heldLamps()) {
                // The smashed ones, dark.
                glass.draw(buffers, solid, consumer -> wreck.replayLamps(consumer, light));
            }
        } else {
            glass.draw(buffers, solid, consumer -> model.renderLights(poseStack, bent(wrecked, consumer, CarWreck.LAMPS_OFF), light, overlay));
        }
        for (boolean left : new boolean[] {true, false}) {
            if (CarSignals.lit(car, left)) {
                model.renderSignal(left, poseStack, bent(wrecked, buffers.getBuffer(RenderType.entityTranslucentEmissive(texture)), CarWreck.SIGNAL),
                        LightTexture.FULL_BRIGHT, overlay);
            }
        }
        model.renderLamps(car, partialTick, poseStack, buffers, texture, glass, consumer -> bent(wrecked, consumer, CarWreck.LAMPS_OFF), consumer -> bent(wrecked, consumer, CarWreck.SIGNAL),
                light, overlay);
        model.renderGlow(car, partialTick, poseStack, buffers, texture, light, overlay);
        model.renderFlashers(car, partialTick, poseStack, buffers, texture, consumer -> bent(wrecked, consumer, CarWreck.PLAIN), light, overlay);
        if (model.hasBeacons()) {
            // With the siren on (or the paver paving, or a bus's doors open), the two sets of beacons flash in turn, a few times a second.
            boolean firstOn = (car.level().getGameTime() + car.getId()) / 4 % 2 == 0;
            for (boolean first : new boolean[] {true, false}) {
                boolean flashing = (car.sirenOn() || car.paving() || car.warnsNow() || car.machine() != null && car.machine().working() && car.isEngineRunning()) && first == firstOn;
                if (flashing) {
                    model.renderBeacons(first, poseStack, bent(wrecked, buffers.getBuffer(RenderType.entityTranslucentEmissive(texture)), CarWreck.PLAIN),
                            LightTexture.FULL_BRIGHT, overlay);
                } else {
                    glass.draw(buffers, solid, consumer -> model.renderBeacons(first, poseStack, bent(wrecked, consumer, CarWreck.PLAIN), light, overlay));
                }
            }
        }
        poseStack.popPose();
        if (car.carType().isCrane()) {
            MachineLoads.drawHook(car, partialTick, poseStack, buffers);
        }
        if (car.waterCapacity() > 0) {
            FireHoseLines.draw(car, partialTick, poseStack, buffers);
        }
        if (car.isImpounded()) {
            // An IMPOUNDED sign over a car held at an impound lot.
            poseStack.pushPose();
            if (car.hasCustomName()) {
                poseStack.translate(0.0F, 0.3F, 0.0F);
            }
            renderNameTag(car, Component.translatable("impound.reikocars.sign").withStyle(net.minecraft.ChatFormatting.YELLOW), poseStack, buffers, light,
                    partialTick);
            poseStack.popPose();
        } else if (car.isForSale()) {
            // A FOR SALE sign with the price floats over it, above its name if it has one.
            poseStack.pushPose();
            if (car.hasCustomName()) {
                poseStack.translate(0.0F, 0.3F, 0.0F);
            }
            long price = car.salePrice();
            Component sign = price == 0 ? Component.translatable("sale.reikocars.sign_free")
                    : Component.translatable("sale.reikocars.sign", com.reiko.economy.api.EconomyApi.get().format(price));
            renderNameTag(car, sign.copy().withStyle(net.minecraft.ChatFormatting.GOLD), poseStack, buffers, light, partialTick);
            poseStack.popPose();
        }
        super.render(car, entityYaw, partialTick, poseStack, buffers, light);
    }

    /** {@code consumer}, bent by the crash damage (and whatever else {@code mode} does: see {@link CarWreck}) if the car has any. */
    private com.mojang.blaze3d.vertex.VertexConsumer bent(boolean wrecked, com.mojang.blaze3d.vertex.VertexConsumer consumer, int mode) {
        return wrecked ? wreck.bend(consumer, mode) : consumer;
    }

    /** The paint to draw a car in instead of its own, while a screen shows what it'd look like; or null. */
    @org.jetbrains.annotations.Nullable
    private static Integer trying;

    /**
     * Draws {@code car} on a screen in {@code paint}: about (cx, cy), {@code width} from end to end, turned to {@code yaw} degrees and seen
     * a little from above.
     */
    public static void preview(net.minecraft.client.gui.GuiGraphics graphics, CarEntity car, int paint, float cx, float cy, float width, float yaw) {
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(cx, cy, 150.0F);
        float scale = width / Math.max(2.4F, Math.max(car.length() * 0.94F, car.tall() * 1.9F));
        pose.scale(scale, scale, -scale);
        pose.mulPose(Axis.ZP.rotation((float) Math.PI));
        pose.mulPose(Axis.XP.rotationDegrees(-22.0F));
        pose.translate(0.0F, -car.tall() * 0.5F, 0.0F);
        com.mojang.blaze3d.platform.Lighting.setupForEntityInInventory();
        trying = paint;
        try {
            net.minecraft.client.Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(car).render(car, yaw, 1.0F, pose, graphics.bufferSource(),
                    net.minecraft.client.renderer.LightTexture.FULL_BRIGHT);
            graphics.flush();
        } finally {
            trying = null;
        }
        com.mojang.blaze3d.platform.Lighting.setupFor3DItems();
        pose.popPose();
    }

    /** How near (in blocks) a vehicle's small parts are drawn: past this they're about a pixel on the screen. */
    private static final double DETAIL_DISTANCE = 48.0;

    /** Whether to draw {@code entity}'s small parts: when it's near, or on a screen. */
    static boolean near(net.minecraft.client.renderer.entity.EntityRenderDispatcher dispatcher, net.minecraft.world.entity.Entity entity) {
        return dispatcher.distanceToSqr(entity) < DETAIL_DISTANCE * DETAIL_DISTANCE || inGui();
    }

    /** Whether what's being drawn is on a screen, not in the world: its projection is flat. */
    private static boolean inGui() {
        org.joml.Matrix4f projection = com.mojang.blaze3d.systems.RenderSystem.getProjectionMatrix();
        return projection.m33() == 1.0F && projection.m23() == 0.0F;
    }

    /**
     * Patchouli's entity pages (the Car Manual's 3D views) draw an entity mirrored: a screen's axes are left-handed,
     * and unlike the inventory's view of the player it doesn't flip z to make up for it, so the lettering on a
     * vehicle's sides would read backwards there. Drawn that way (flat, unflipped), turns the vehicle the right way
     * round. In the world, and wherever an entity is drawn as the inventory draws it, this changes nothing.
     */
    public static void unmirrorInGui(PoseStack poseStack) {
        if (inGui() && poseStack.last().pose().determinant() > 0.0F) {
            poseStack.scale(-1.0F, 1.0F, 1.0F);
        }
    }

    /**
     * Writes the car's plate number on its plate panels. The pose here has the model's pixels at (x, y, z) / 16, the
     * front toward -z; the back plate is read from behind (+z), the front one from in front.
     */
    private void drawPlates(CarEntity car, PoseStack poseStack, MultiBufferSource buffers, int light, boolean wrecked) {
        String number = car.plate();
        if (plates == null || number.isEmpty()) {
            return;
        }
        boolean old = car instanceof com.reiko.cars.custom.CustomCar custom && custom.past() == com.reiko.cars.custom.Past.WRECK;
        for (int i = 0; i < plates.length; i++) {
            PlateMounts.Mount mount = plates[i];
            if (mount == null) {
                continue;
            }
            boolean back = i == 1;
            poseStack.pushPose();
            poseStack.translate(0.0F, mount.y() / 16.0F, (mount.z() + (back ? 0.01F : -0.01F)) / 16.0F);
            if (wrecked) {
                // Moved and turned with the bumper it's on (this pose has the model's x and y turned over).
                Vector3f shift = wreck.displacement(0.0F, 1.501F - mount.y() / 16.0F, mount.z() / 16.0F, new Vector3f());
                float half = mount.width() / 32.0F;
                float one = wreck.displacement(-half, 1.501F - mount.y() / 16.0F, mount.z() / 16.0F, new Vector3f()).z;
                float other = wreck.displacement(half, 1.501F - mount.y() / 16.0F, mount.z() / 16.0F, new Vector3f()).z;
                float ends = (one + other) / 2.0F;
                poseStack.translate(-shift.x, -shift.y, back ? Math.max(shift.z, ends) + 0.012F : Math.min(shift.z, ends) - 0.012F);
                poseStack.mulPose(Axis.YP.rotation((float) Math.atan2(other - one, half * 2.0F)));
            }
            if (!back) {
                poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            }
            if (platePanels) {
                com.mojang.blaze3d.vertex.VertexConsumer panel = buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE));
                float w = mount.width() / 32.0F;
                float h = mount.height() / 32.0F;
                quad(panel, poseStack.last(), -w - 0.016F, -h - 0.016F, 0.0F, w + 0.016F, -h - 0.016F, 0.0F, w + 0.016F, h + 0.016F, 0.0F,
                        -w - 0.016F, h + 0.016F, 0.0F, 0xFF2B2E33, light, 0.0F, 0.0F, 1.0F);
                quad(panel, poseStack.last(), -w, -h, 0.004F, w, -h, 0.004F, w, h, 0.004F, -w, h, 0.004F, old ? 0xFFA88F6E : 0xFFEDEFE9, light, 0.0F, 0.0F, 1.0F);
                poseStack.translate(0.0F, 0.0F, 0.006F);
            }
            com.reiko.cars.badge.Badge badge = badgeSpots == null ? null : BadgeHands.on(car).plates();
            float width = mount.width();
            if (badge != null) {
                // The badge at its left, and the number in what's left.
                float half = Math.min(mount.height() * 0.3F, width * 0.15F);
                poseStack.pushPose();
                poseStack.translate((half - width / 2.0F + 0.35F) / 16.0F, 0.0F, 0.001F);
                BadgeArt.draw(poseStack, buffers, BadgeArt.bare(badge), half / 16.0F, 0.0F, light);
                poseStack.popPose();
                poseStack.translate((half + 0.1F) / 16.0F, 0.0F, 0.0F);
                width -= half * 2.0F + 0.2F;
            }
            writePlate(poseStack, buffers, number, width, mount.width(), mount.height(), light);
            poseStack.popPose();
        }
    }

    /**
     * The car's livery, in the same pose as the plates: stripes along the top of the bodywork, and its race number on a
     * white roundel on each door. On a crashed car they're bent with the panels they're painted on.
     */
    private void drawLivery(CarEntity car, PoseStack poseStack, MultiBufferSource buffers, int light, boolean wrecked, float hood) {
        com.reiko.cars.tuning.Livery paint = car.livery();
        if (livery == null || paint.isPlain()) {
            return;
        }
        net.minecraft.world.item.DyeColor stripes = paint.stripeColor();
        if (stripes != null && livery.stripes().length > 0) {
            com.mojang.blaze3d.vertex.VertexConsumer consumer = buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE));
            PoseStack.Pose pose = poseStack.last();
            int color = 0xFF000000 | stripes.getTextureDiffuseColor();
            float[] runs = livery.stripes();
            for (int i = 0; i + 5 < runs.length; i += 6) {
                float middle = (runs[i] + runs[i + 3]) / 2.0F;
                com.reiko.cars.custom.FrameKind frame = hood <= 0.0F ? null : car.restomod().frame();
                boolean open = frame != null && middle < frame.cowl && middle > frame.lip - 0.5F; // (it's painted on the hood, and goes up with it)
                int pieces = wrecked ? Mth.ceil((runs[i + 3] - runs[i]) / 3.0F) : 1;
                for (int k = 0; k < pieces; k++) {
                    float from = (float) k / pieces;
                    float to = (float) (k + 1) / pieces;
                    for (float side : new float[] {1.0F, -1.0F}) {
                        Vector3f a = onBody(side * 1.5F, Mth.lerp(from, runs[i + 1], runs[i + 4]), Mth.lerp(from, runs[i], runs[i + 3]), wrecked);
                        Vector3f b = onBody(side * 1.5F, Mth.lerp(to, runs[i + 1], runs[i + 4]), Mth.lerp(to, runs[i], runs[i + 3]), wrecked);
                        Vector3f c = onBody(side * 3.5F, Mth.lerp(to, runs[i + 2], runs[i + 5]), Mth.lerp(to, runs[i], runs[i + 3]), wrecked);
                        Vector3f d = onBody(side * 3.5F, Mth.lerp(from, runs[i + 2], runs[i + 5]), Mth.lerp(from, runs[i], runs[i + 3]), wrecked);
                        for (Vector3f corner : open ? new Vector3f[] {a, b, c, d} : new Vector3f[0]) {
                            corner.sub(0.0F, frame.belt / 16.0F, frame.cowl / 16.0F).rotateX(hood).add(0.0F, frame.belt / 16.0F, frame.cowl / 16.0F);
                        }
                        quad(consumer, pose, a.x, a.y, a.z, b.x, b.y, b.z, c.x, c.y, c.z, d.x, d.y, d.z, color, light, 0.0F, 1.0F, 0.0F);
                    }
                }
            }
        }
        float[] door = livery.door();
        if (paint.number() > 0 && door != null) {
            String number = Integer.toString(paint.number());
            float size = door[3] / 16.0F;
            for (int side : new int[] {1, -1}) {
                poseStack.pushPose();
                poseStack.translate(side * (door[0] / 16.0F + 0.006F), door[1] / 16.0F, door[2] / 16.0F);
                if (wrecked) {
                    Vector3f shift = wreck.displacement(-side * door[0] / 16.0F, 1.501F - door[1] / 16.0F, door[2] / 16.0F, new Vector3f());
                    poseStack.translate(-shift.x, -shift.y, shift.z);
                }
                poseStack.mulPose(Axis.YP.rotationDegrees(90.0F * side));
                // Now the door faces +z here: a black-edged white roundel, and the number on it.
                com.mojang.blaze3d.vertex.VertexConsumer consumer = buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE));
                PoseStack.Pose pose = poseStack.last();
                float outer = size / 2.0F + 0.3F / 16.0F;
                float inner = size / 2.0F;
                quad(consumer, pose, -outer, -outer, 0.0F, outer, -outer, 0.0F, outer, outer, 0.0F, -outer, outer, 0.0F, 0xFF1A1A1A, light, 0, 0, 1);
                quad(consumer, pose, -inner, -inner, 0.001F, inner, -inner, 0.001F, inner, inner, 0.001F, -inner, inner, 0.001F, 0xFFF4F4F0, light,
                        0, 0, 1);
                float textWidth = Math.max(1, font.width(number) - 1);
                float sy = door[3] * 0.6F / 16.0F / 7.0F;
                float sx = Math.min(sy, door[3] * 0.8F / 16.0F / textWidth);
                poseStack.translate(0.0F, 0.0F, 0.002F);
                poseStack.scale(sx, -sy, sy);
                font.drawInBatch(number, -textWidth / 2.0F, -3.5F, 0xFF111111, false, poseStack.last().pose(), buffers, Font.DisplayMode.POLYGON_OFFSET,
                        0, light);
                poseStack.popPose();
            }
        }
    }

    /** The badge on its grille, or on both sides of a motorcycle's tank, in the same pose as the plates. */
    private void drawBadge(com.reiko.cars.badge.Badges badges, PoseStack poseStack, MultiBufferSource buffers, int light, boolean wrecked, boolean near) {
        if (badges.grille() == null || badgeSpots.nose() == null) {
            return;
        }
        float[] nose = badgeSpots.nose();
        float half = nose[3] / 32.0F * NOSE_SIZES[badges.size()];
        for (float side : badgeSpots.isTank() ? new float[] {1.0F, -1.0F} : new float[] {0.0F}) {
            poseStack.pushPose();
            poseStack.translate(side * nose[0] / 16.0F, nose[1] / 16.0F, nose[2] / 16.0F);
            if (wrecked) {
                Vector3f shift = wreck.displacement(-side * nose[0] / 16.0F, 1.501F - nose[1] / 16.0F, nose[2] / 16.0F, new Vector3f());
                poseStack.translate(-shift.x, -shift.y, shift.z);
            }
            poseStack.mulPose(Axis.YP.rotationDegrees(side == 0.0F ? 180.0F : 90.0F * side));
            poseStack.translate(0.0F, 0.0F, 0.002F);
            BadgeArt.draw(poseStack, buffers, BadgeArt.bare(badges.grille()), half, near ? 0.3F / 16.0F : 0.0F, light);
            poseStack.popPose();
        }
    }

    /** How big each size of badge on a grille is, for how big it'd usually be. */
    private static final float[] NOSE_SIZES = {0.7F, 1.0F, 1.4F};

    /** A cap with the badge on it on the middle of each wheel, in the model's own pose. */
    private void drawCaps(com.reiko.cars.badge.Badge badge, boolean level, PoseStack poseStack, MultiBufferSource buffers, int light) {
        ResourceLocation picture = BadgeArt.cap(badge);
        model.atHubs(poseStack, level, (wheel, side) -> {
            float[] cap = badgeSpots.caps()[wheel];
            if (cap != null) {
                poseStack.translate(side * (cap[3] + 0.05F) / 16.0F, 0.0F, 0.0F);
                poseStack.mulPose(Axis.YP.rotationDegrees(90.0F * side));
                poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
                BadgeArt.draw(poseStack, buffers, picture, cap[4] / 16.0F, 0.25F / 16.0F, light);
            }
        });
    }

    /** Where badges go on it, or null if it takes none. */
    @org.jetbrains.annotations.Nullable
    public BadgeSpots badgeSpots() {
        return badgeSpots;
    }

    /** A point on top of the bodywork (in model pixels) in blocks, just off the paint, moved with any dent there. */
    private Vector3f onBody(float x, float y, float z, boolean wrecked) {
        Vector3f at = new Vector3f(x / 16.0F, y / 16.0F + 0.004F, z / 16.0F);
        if (wrecked) {
            Vector3f shift = wreck.displacement(-at.x, 1.501F - at.y, at.z, new Vector3f());
            at.add(-shift.x, -shift.y + 0.008F, shift.z);
        }
        return at;
    }

    private static void quad(com.mojang.blaze3d.vertex.VertexConsumer consumer, PoseStack.Pose pose, float x0, float y0, float z0, float x1,
                             float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, int color, int light, float nx,
                             float ny, float nz) {
        float[][] corners = {{x0, y0, z0, 0, 0}, {x1, y1, z1, 0, 1}, {x2, y2, z2, 1, 1}, {x3, y3, z3, 1, 0}};
        for (float[] c : corners) {
            consumer.addVertex(pose, c[0], c[1], c[2]).setColor(color).setUv(c[3], c[4]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                    .setNormal(pose, nx, ny, nz);
        }
    }

    /** Plate letters: tall and narrow, like the real thing. A motorcycle's small plate takes them on two lines. */
    private void writePlate(PoseStack poseStack, MultiBufferSource buffers, String number, float width, float plate, float height, int light) {
        int space = number.indexOf(' ');
        if (plate < 5.0F && space > 0) {
            float lineHeight = height * 0.36F;
            line(poseStack, buffers, number.substring(0, space), width, lineHeight, height * 0.22F, light);
            line(poseStack, buffers, number.substring(space + 1), width, lineHeight, -height * 0.22F, light);
        } else {
            line(poseStack, buffers, number, width, height * 0.6F, 0.0F, light);
        }
    }

    private void line(PoseStack poseStack, MultiBufferSource buffers, String text, float width, float capHeight, float up, int light) {
        float textWidth = Math.max(1, font.width(text) - 1);
        float sy = capHeight / 16.0F / 7.0F;
        float sx = Math.min(sy * 0.9F, (width - 0.8F) / 16.0F / textWidth);
        poseStack.pushPose();
        poseStack.translate(0.0F, up / 16.0F, 0.0F);
        poseStack.scale(sx, -sy, sy);
        font.drawInBatch(text, -textWidth / 2.0F, -3.5F, 0xFF1E2A6E, false, poseStack.last().pose(), buffers, Font.DisplayMode.POLYGON_OFFSET, 0, light);
        poseStack.popPose();
    }

    /** Tips the pose, whose origin is {@code rider}, the way {@link #leanOver} does what they're on. */
    public static void leanWith(PoseStack pose, CarEntity car, net.minecraft.world.entity.Entity rider, float partialTick) {
        // The pose's origin is the rider; move to the bike's, lean, and come back.
        double dx = Mth.lerp(partialTick, car.xo, car.getX()) - Mth.lerp(partialTick, rider.xo, rider.getX());
        double dy = Mth.lerp(partialTick, car.yo, car.getY()) - Mth.lerp(partialTick, rider.yo, rider.getY());
        double dz = Mth.lerp(partialTick, car.zo, car.getZ()) - Mth.lerp(partialTick, rider.zo, rider.getZ());
        pose.translate(dx, dy, dz);
        leanOver(pose, car, car.getViewYRot(partialTick), partialTick);
        pose.translate(-dx, -dy, -dz);
    }

    /**
     * Tips the pose over by a motorcycle's lean, about the line where its wheels touch the ground (the pose's origin
     * is the bike's position, on the ground), so it leans into turns; and back, about where its back wheel does, when it's up on
     * that. Its riders are tipped over the same way.
     */
    private static void leanOver(PoseStack poseStack, CarEntity car, float yaw, float partialTick) {
        float lean = car.lean(partialTick);
        if (lean != 0.0F) {
            float radians = yaw * Mth.DEG_TO_RAD;
            poseStack.mulPose(new Quaternionf().rotationAxis(lean * Mth.DEG_TO_RAD, -Mth.sin(radians), 0.0F, Mth.cos(radians)));
        }
        float up = car.wheelie(partialTick);
        if (up != 0.0F) {
            float sin = Mth.sin(yaw * Mth.DEG_TO_RAD);
            float cos = Mth.cos(yaw * Mth.DEG_TO_RAD);
            double back = car.rearWheel();
            poseStack.translate(sin * back, 0.0, -cos * back);
            poseStack.mulPose(new Quaternionf().rotationAxis(up * Mth.DEG_TO_RAD, -cos, 0.0F, -sin));
            poseStack.translate(-sin * back, 0.0, cos * back);
        }
    }

    /**
     * Raises, drops and leans a custom car's body as its driver's set it on its air suspension or hydraulics, in the pose with the
     * model's pixels at (x, y, z) / 16. (Its wheels stay where they are: see CustomCarModel.)
     */
    static void sit(PoseStack poseStack, CarEntity car, float partialTick) {
        org.joml.Matrix4f body = car instanceof com.reiko.cars.custom.CustomCar custom ? custom.stance().body(partialTick) : null;
        if (body != null) {
            poseStack.scale(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);
            poseStack.mulPose(body);
            poseStack.scale(16.0F, 16.0F, 16.0F);
        }
    }

    /** A fire truck stays drawn while someone near it has a hose out, for their hose and its jet. */
    @Override
    public boolean shouldRender(CarEntity car, net.minecraft.client.renderer.culling.Frustum frustum, double camX, double camY, double camZ) {
        return super.shouldRender(car, frustum, camX, camY, camZ) || car.waterCapacity() > 0 && FireHoseLines.anyHoseNear(car);
    }

    @Override
    public ResourceLocation getTextureLocation(CarEntity car) {
        return texture;
    }
}
