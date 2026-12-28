package com.reiko.cars.client.model;

import java.util.EnumSet;
import java.util.Set;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.core.Direction;

/**
 * Bulldozer: the same model as {@code blockbench/bulldozer.bbmodel}. Both are written, with the texture
 * {@code textures/entity/car/bulldozer.png}, by {@code tools/models/build.py bulldozer}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link CarModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class BulldozerModel {
    private static final Set<Direction> D = EnumSet.of(Direction.DOWN);
    private static final Set<Direction> N = EnumSet.of(Direction.NORTH);
    private static final Set<Direction> NEDU = EnumSet.of(Direction.NORTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NS = EnumSet.of(Direction.NORTH, Direction.SOUTH);
    private static final Set<Direction> NSDU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NSE = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.EAST);
    private static final Set<Direction> NSED = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NSEDU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NSEU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.UP);
    private static final Set<Direction> NSW = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST);
    private static final Set<Direction> NSWD = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.DOWN);
    private static final Set<Direction> NSWDU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NSWE = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> NSWED = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NSWEU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> NSWU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.UP);
    private static final Set<Direction> NWDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWED = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NWEDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SDU = EnumSet.of(Direction.SOUTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWED = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> SWEDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> WEDU = EnumSet.of(Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);

    private BulldozerModel() {
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        trackLTop(root);
        trackLBottom(root);
        trackLFront(root);
        trackLBack(root);
        trim(root);
        trim2(root);
        wheelFl(root);
        wheelRl(root);
        body(root);
        body2(root);
        trackRTop(root);
        trackRBottom(root);
        trackRFront(root);
        trackRBack(root);
        wheelFr(root);
        wheelRr(root);
        lights(root);
        signalL(root);
        signalR(root);
        beaconA(root);
        beaconB(root);
        blade(root);
        bladePaint(root);
        cylA(root);
        rodA(root);
        return LayerDefinition.create(mesh, 512, 256);
    }

    private static void trackLTop(PartDefinition root) {
        PartDefinition track_l_top = root.addOrReplaceChild("track_l_top", CubeListBuilder.create()
            .texOffs(228, 130).addBox(-5.6F, -7.35F, 22.75F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(-5.6F, -8.0F, 23.5F, 11.2F, 0.7F, 0.8F, NSWED)
            .texOffs(228, 130).addBox(-5.6F, -7.35F, 17.75F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(-5.6F, -8.0F, 18.5F, 11.2F, 0.7F, 0.8F, NSWED)
            .texOffs(228, 130).addBox(-5.6F, -7.35F, 12.75F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(-5.6F, -8.0F, 13.5F, 11.2F, 0.7F, 0.8F, NSWED)
            .texOffs(228, 130).addBox(-5.6F, -7.35F, 7.75F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(-5.6F, -8.0F, 8.5F, 11.2F, 0.7F, 0.8F, NSWED)
            .texOffs(228, 130).addBox(-5.6F, -7.35F, 2.75F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(-5.6F, -8.0F, 3.5F, 11.2F, 0.7F, 0.8F, NSWED)
            .texOffs(228, 130).addBox(-5.6F, -7.35F, -2.25F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(-5.6F, -8.0F, -1.5F, 11.2F, 0.7F, 0.8F, NSWED)
            .texOffs(228, 130).addBox(-5.6F, -7.35F, -7.25F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(-5.6F, -8.0F, -6.5F, 11.2F, 0.7F, 0.8F, NSWED)
            .texOffs(228, 130).addBox(-5.6F, -7.35F, -12.25F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(-5.6F, -8.0F, -11.5F, 11.2F, 0.7F, 0.8F, NSWED)
            .texOffs(228, 130).addBox(-5.6F, -7.35F, -17.25F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(-5.6F, -8.0F, -16.5F, 11.2F, 0.7F, 0.8F, NSWED)
            .texOffs(228, 130).addBox(-5.6F, -7.35F, -22.25F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(-5.6F, -8.0F, -21.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offset(17.4F, 16.0F, 0.0F));
        track_l_top.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(64, 152).addBox(15.1F, -26.9F, -14.55F, 4.6F, 3.8F, 0.85F, SWEDU)
            .texOffs(64, 152).addBox(15.1F, -21.9F, -14.55F, 4.6F, 3.8F, 0.85F, SWEDU)
            .texOffs(64, 152).addBox(15.1F, -16.9F, -14.55F, 4.6F, 3.8F, 0.85F, SWEDU)
            .texOffs(64, 152).addBox(15.1F, -11.9F, -14.55F, 4.6F, 3.8F, 0.85F, SWEDU)
            .texOffs(64, 152).addBox(15.1F, -6.9F, -14.55F, 4.6F, 3.8F, 0.85F, SWEDU)
            .texOffs(64, 152).addBox(15.1F, -1.9F, -14.55F, 4.6F, 3.8F, 0.85F, SWEDU)
            .texOffs(64, 152).addBox(15.1F, 3.1F, -14.55F, 4.6F, 3.8F, 0.85F, SWEDU)
            .texOffs(64, 152).addBox(15.1F, 8.1F, -14.55F, 4.6F, 3.8F, 0.85F, SWEDU)
            .texOffs(64, 152).addBox(15.1F, 13.1F, -14.55F, 4.6F, 3.8F, 0.85F, SWEDU)
            .texOffs(64, 152).addBox(15.1F, 18.1F, -14.55F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(-17.4F, 8.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
    }

    private static void trackLBottom(PartDefinition root) {
        PartDefinition track_l_bottom = root.addOrReplaceChild("track_l_bottom", CubeListBuilder.create(), PartPose.offset(17.4F, 16.0F, 0.0F));
        track_l_bottom.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(228, 130).addBox(11.8F, 0.65F, -27.25F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(11.8F, 0.0F, -26.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(-17.4F, 8.0F, -50.0F, -3.1416F, 0.0F, 0.0F));
        track_l_bottom.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(64, 152).addBox(15.1F, 23.1F, 1.45F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(-17.4F, 8.0F, -50.0F, 1.5708F, 0.0F, 0.0F));
        track_l_bottom.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(228, 130).addBox(11.8F, 0.65F, -22.25F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(11.8F, 0.0F, -21.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(-17.4F, 8.0F, -40.0F, -3.1416F, 0.0F, 0.0F));
        track_l_bottom.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(64, 152).addBox(15.1F, 18.1F, 1.45F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(-17.4F, 8.0F, -40.0F, 1.5708F, 0.0F, 0.0F));
        track_l_bottom.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(228, 130).addBox(11.8F, 0.65F, -17.25F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(11.8F, 0.0F, -16.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(-17.4F, 8.0F, -30.0F, -3.1416F, 0.0F, 0.0F));
        track_l_bottom.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(64, 152).addBox(15.1F, 13.1F, 1.45F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(-17.4F, 8.0F, -30.0F, 1.5708F, 0.0F, 0.0F));
        track_l_bottom.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(228, 130).addBox(11.8F, 0.65F, -12.25F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(11.8F, 0.0F, -11.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(-17.4F, 8.0F, -20.0F, -3.1416F, 0.0F, 0.0F));
        track_l_bottom.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(64, 152).addBox(15.1F, 8.1F, 1.45F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(-17.4F, 8.0F, -20.0F, 1.5708F, 0.0F, 0.0F));
        track_l_bottom.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(228, 130).addBox(11.8F, 0.65F, -7.25F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(11.8F, 0.0F, -6.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(-17.4F, 8.0F, -10.0F, -3.1416F, 0.0F, 0.0F));
        track_l_bottom.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(64, 152).addBox(15.1F, 3.1F, 1.45F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(-17.4F, 8.0F, -10.0F, 1.5708F, 0.0F, 0.0F));
        track_l_bottom.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(228, 130).addBox(11.8F, 0.65F, -2.25F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(11.8F, 0.0F, -1.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(-17.4F, 8.0F, 0.0F, -3.1416F, 0.0F, 0.0F));
        track_l_bottom.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(64, 152).addBox(15.1F, -1.9F, 1.45F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(-17.4F, 8.0F, 0.0F, 1.5708F, 0.0F, 0.0F));
        track_l_bottom.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(228, 130).addBox(11.8F, 0.65F, 2.75F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(11.8F, 0.0F, 3.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(-17.4F, 8.0F, 10.0F, -3.1416F, 0.0F, 0.0F));
        track_l_bottom.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(64, 152).addBox(15.1F, -6.9F, 1.45F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(-17.4F, 8.0F, 10.0F, 1.5708F, 0.0F, 0.0F));
        track_l_bottom.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(228, 130).addBox(11.8F, 0.65F, 7.75F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(11.8F, 0.0F, 8.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(-17.4F, 8.0F, 20.0F, -3.1416F, 0.0F, 0.0F));
        track_l_bottom.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(64, 152).addBox(15.1F, -11.9F, 1.45F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(-17.4F, 8.0F, 20.0F, 1.5708F, 0.0F, 0.0F));
        track_l_bottom.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(228, 130).addBox(11.8F, 0.65F, 12.75F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(11.8F, 0.0F, 13.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(-17.4F, 8.0F, 30.0F, -3.1416F, 0.0F, 0.0F));
        track_l_bottom.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(64, 152).addBox(15.1F, -16.9F, 1.45F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(-17.4F, 8.0F, 30.0F, 1.5708F, 0.0F, 0.0F));
        track_l_bottom.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(228, 130).addBox(11.8F, 0.65F, 17.75F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(11.8F, 0.0F, 18.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(-17.4F, 8.0F, 40.0F, -3.1416F, 0.0F, 0.0F));
        track_l_bottom.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(64, 152).addBox(15.1F, -21.9F, 1.45F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(-17.4F, 8.0F, 40.0F, 1.5708F, 0.0F, 0.0F));
    }

    private static void trackLFront(PartDefinition root) {
        PartDefinition track_l_front = root.addOrReplaceChild("track_l_front", CubeListBuilder.create()
            .texOffs(228, 130).addBox(-5.6F, -7.35F, -2.25F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(-5.6F, -8.0F, -1.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offset(17.4F, 16.0F, -25.0F));
        track_l_front.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(64, 152).addBox(15.1F, 23.1F, -14.55F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(-17.4F, 8.0F, 25.0F, -1.5708F, 0.0F, 0.0F));
        track_l_front.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(228, 130).addBox(11.8F, -15.35F, -27.25F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(11.8F, -16.0F, -26.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(-17.4F, -8.2225F, 24.9277F, 0.6283F, 0.0F, 0.0F));
        track_l_front.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(64, 152).addBox(15.1F, 23.1F, -14.55F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(-17.4F, -8.2225F, 24.9277F, -0.9425F, 0.0F, 0.0F));
        track_l_front.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(228, 130).addBox(11.8F, -15.35F, -27.25F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(11.8F, -16.0F, -26.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(-17.4F, -21.3043F, 15.3339F, 1.2566F, 0.0F, 0.0F));
        track_l_front.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(64, 152).addBox(15.1F, 23.1F, -14.55F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(-17.4F, -21.3043F, 15.3339F, -0.3142F, 0.0F, 0.0F));
        track_l_front.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(228, 130).addBox(11.8F, -15.35F, -27.25F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(11.8F, -16.0F, -26.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(-17.4F, -26.2485F, -0.117F, 1.885F, 0.0F, 0.0F));
        track_l_front.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(64, 152).addBox(15.1F, 23.1F, -14.55F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(-17.4F, -26.2485F, -0.117F, 0.3142F, 0.0F, 0.0F));
        track_l_front.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(228, 130).addBox(11.8F, -15.35F, -27.25F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(11.8F, -16.0F, -26.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(-17.4F, -21.1668F, -15.5231F, 2.5133F, 0.0F, 0.0F));
        track_l_front.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(64, 152).addBox(15.1F, 23.1F, -14.55F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(-17.4F, -21.1668F, -15.5231F, 0.9425F, 0.0F, 0.0F));
    }

    private static void trackLBack(PartDefinition root) {
        PartDefinition track_l_back = root.addOrReplaceChild("track_l_back", CubeListBuilder.create(), PartPose.offset(17.4F, 16.0F, 25.0F));
        track_l_back.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(228, 130).addBox(11.8F, -15.35F, 22.75F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(11.8F, -16.0F, 23.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(-17.4F, -8.0F, 25.0F, -3.1416F, 0.0F, 0.0F));
        track_l_back.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(64, 152).addBox(15.1F, -26.9F, -14.55F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(-17.4F, -8.0F, 25.0F, 1.5708F, 0.0F, 0.0F));
        track_l_back.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(228, 130).addBox(11.8F, -15.35F, 22.75F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(11.8F, -16.0F, 23.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(-17.4F, -21.1668F, 15.5231F, -2.5133F, 0.0F, 0.0F));
        track_l_back.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(64, 152).addBox(15.1F, -26.9F, -14.55F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(-17.4F, -21.1668F, 15.5231F, 2.1991F, 0.0F, 0.0F));
        track_l_back.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(228, 130).addBox(11.8F, -15.35F, 22.75F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(11.8F, -16.0F, 23.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(-17.4F, -26.2485F, 0.117F, -1.885F, 0.0F, 0.0F));
        track_l_back.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(64, 152).addBox(15.1F, -26.9F, -14.55F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(-17.4F, -26.2485F, 0.117F, 2.8274F, 0.0F, 0.0F));
        track_l_back.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(228, 130).addBox(11.8F, -15.35F, 22.75F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(11.8F, -16.0F, 23.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(-17.4F, -21.3043F, -15.3339F, -1.2566F, 0.0F, 0.0F));
        track_l_back.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(64, 152).addBox(15.1F, -26.9F, -14.55F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(-17.4F, -21.3043F, -15.3339F, -2.8274F, 0.0F, 0.0F));
        track_l_back.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(228, 130).addBox(11.8F, -15.35F, 22.75F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(11.8F, -16.0F, 23.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(-17.4F, -8.2225F, -24.9277F, -0.6283F, 0.0F, 0.0F));
        track_l_back.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(64, 152).addBox(15.1F, -26.9F, -14.55F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(-17.4F, -8.2225F, -24.9277F, -2.1991F, 0.0F, 0.0F));
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(192, 86).addBox(12.7F, -9.4F, -24.0F, 9.4F, 2.8F, 5.4F, CubeDeformation.NONE)
            .texOffs(222, 86).addBox(-22.1F, -9.4F, -24.0F, 9.4F, 2.8F, 5.4F, CubeDeformation.NONE)
            .texOffs(414, 65).addBox(0.0F, -23.25F, -32.5F, 8.6F, 9.25F, 0.9F, NSEU)
            .texOffs(434, 65).addBox(0.0F, -32.6F, -32.5F, 8.6F, 9.35F, 0.9F, NSED)
            .texOffs(454, 65).addBox(-8.6F, -23.25F, -32.5F, 8.6F, 9.25F, 0.9F, NSWU)
            .texOffs(474, 65).addBox(-8.6F, -32.6F, -32.5F, 8.6F, 9.35F, 0.9F, NSWD)
            .texOffs(204, 156).addBox(11.2F, -34.0F, -30.6F, 1.6F, 3.2F, 1.4F, CubeDeformation.NONE)
            .texOffs(0, 136).addBox(10.1F, -38.1F, -31.3F, 4.6F, 4.8F, 1.1F, CubeDeformation.NONE)
            .texOffs(211, 156).addBox(-12.8F, -34.0F, -30.6F, 1.6F, 3.2F, 1.4F, CubeDeformation.NONE)
            .texOffs(12, 136).addBox(-14.7F, -38.1F, -31.3F, 4.6F, 4.8F, 1.1F, CubeDeformation.NONE)
            .texOffs(47, 189).addBox(-11.4F, -20.4F, 31.3F, 22.8F, 2.2F, 0.6F, CubeDeformation.NONE)
            .texOffs(24, 136).addBox(8.1F, -32.3F, 31.0F, 4.2F, 4.6F, 0.9F, CubeDeformation.NONE)
            .texOffs(90, 201).addBox(8.4F, -30.0F, 31.4F, 3.6F, 2.0F, 0.9F, SWEDU)
            .texOffs(35, 136).addBox(-12.3F, -32.3F, 31.0F, 4.2F, 4.6F, 0.9F, CubeDeformation.NONE)
            .texOffs(110, 201).addBox(-12.0F, -30.0F, 31.4F, 3.6F, 2.0F, 0.9F, SWEDU)
            .texOffs(144, 181).addBox(-3.4F, -23.9F, 31.6F, 6.8F, 3.4F, 0.3F, CubeDeformation.NONE)
            .texOffs(187, 184).addBox(-3.0F, -23.5F, 31.7F, 6.0F, 2.6F, 0.4F, SWEDU)
            .texOffs(75, 152).addBox(8.2F, -56.4F, -0.5F, 3.6F, 2.8F, 1.4F, CubeDeformation.NONE)
            .texOffs(86, 152).addBox(8.2F, -56.4F, 23.1F, 3.6F, 2.8F, 1.4F, CubeDeformation.NONE)
            .texOffs(97, 152).addBox(-11.8F, -56.4F, -0.5F, 3.6F, 2.8F, 1.4F, CubeDeformation.NONE)
            .texOffs(108, 156).addBox(-11.8F, -56.4F, 23.1F, 3.6F, 2.8F, 1.4F, CubeDeformation.NONE)
            .texOffs(0, 55).addBox(0.0F, -32.4F, 0.4F, 11.4F, 7.8F, 2.2F, NSEDU)
            .texOffs(28, 55).addBox(-11.4F, -32.4F, 0.4F, 11.4F, 7.8F, 2.2F, NSDU)
            .texOffs(444, 135).addBox(-4.6F, -35.2F, 1.6F, 9.2F, 4.2F, 1.0F, NSWED)
            .texOffs(392, 65).addBox(-2.8F, -30.8F, 10.4F, 5.6F, 5.8F, 5.0F, NSWED)
            .texOffs(459, 54).addBox(-10.0F, -15.6F, 30.6F, 20.0F, 6.6F, 3.8F, CubeDeformation.NONE)
            .texOffs(446, 22).addBox(9.7F, -17.4F, 39.2F, 1.8F, 13.8F, 3.2F, CubeDeformation.NONE)
            .texOffs(154, 24).addBox(-0.9F, -17.4F, 39.2F, 1.8F, 13.8F, 3.2F, CubeDeformation.NONE)
            .texOffs(165, 24).addBox(-11.5F, -17.4F, 39.2F, 1.8F, 13.8F, 3.2F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(424, 22).addBox(12.4F, 8.25F, -14.5F, 10.0F, 16.75F, 0.6F, NSWEU)
            .texOffs(228, 23).addBox(12.4F, -8.25F, -14.5F, 10.0F, 16.5F, 0.6F, NSWE)
            .texOffs(250, 23).addBox(12.4F, -25.0F, -14.5F, 10.0F, 16.75F, 0.6F, NSWED)
            .texOffs(272, 23).addBox(12.4F, 8.25F, -2.1F, 10.0F, 16.75F, 0.6F, NSWEU)
            .texOffs(294, 23).addBox(12.4F, -8.25F, -2.1F, 10.0F, 16.5F, 0.6F, NSWE)
            .texOffs(0, 24).addBox(12.4F, -25.0F, -2.1F, 10.0F, 16.75F, 0.6F, NSWED)
            .texOffs(22, 24).addBox(-22.4F, 8.25F, -14.5F, 10.0F, 16.75F, 0.6F, NSWEU)
            .texOffs(44, 24).addBox(-22.4F, -8.25F, -14.5F, 10.0F, 16.5F, 0.6F, NSWE)
            .texOffs(66, 24).addBox(-22.4F, -25.0F, -14.5F, 10.0F, 16.75F, 0.6F, NSWED)
            .texOffs(88, 24).addBox(-22.4F, 8.25F, -2.1F, 10.0F, 16.75F, 0.6F, NSWEU)
            .texOffs(110, 24).addBox(-22.4F, -8.25F, -2.1F, 10.0F, 16.5F, 0.6F, NSWE)
            .texOffs(132, 24).addBox(-22.4F, -25.0F, -2.1F, 10.0F, 16.75F, 0.6F, NSWED)
            .texOffs(0, 0).addBox(0.0F, 4.0F, -12.6F, 11.4F, 16.0F, 7.6F, NSEU)
            .texOffs(38, 0).addBox(0.0F, -12.0F, -12.6F, 11.4F, 16.0F, 7.6F, NSE)
            .texOffs(76, 0).addBox(0.0F, -28.0F, -12.6F, 11.4F, 16.0F, 7.6F, NSED)
            .texOffs(114, 0).addBox(-11.4F, 4.0F, -12.6F, 11.4F, 16.0F, 7.6F, NSWU)
            .texOffs(152, 0).addBox(-11.4F, -12.0F, -12.6F, 11.4F, 16.0F, 7.6F, NSW)
            .texOffs(190, 0).addBox(-11.4F, -28.0F, -12.6F, 11.4F, 16.0F, 7.6F, NSWD)
            .texOffs(40, 42).addBox(14.2F, -10.25F, -25.8F, 8.4F, 12.25F, 0.6F, NSWEU)
            .texOffs(58, 42).addBox(14.2F, -22.6F, -25.8F, 8.4F, 12.35F, 0.6F, NSWED)
            .texOffs(76, 42).addBox(-22.6F, -10.25F, -25.8F, 8.4F, 12.25F, 0.6F, NSWEU)
            .texOffs(94, 42).addBox(-22.6F, -22.6F, -25.8F, 8.4F, 12.35F, 0.6F, NSWED)
            .texOffs(150, 156).addBox(7.8F, -20.6F, -55.1F, 3.2F, 3.2F, 1.1F, CubeDeformation.NONE)
            .texOffs(159, 156).addBox(-11.0F, -20.6F, -55.1F, 3.2F, 3.2F, 1.1F, CubeDeformation.NONE)
            .texOffs(309, 53).addBox(0.0F, -12.25F, -25.0F, 12.1F, 11.25F, 0.6F, NSE)
            .texOffs(335, 53).addBox(0.0F, -23.6F, -25.0F, 12.1F, 11.35F, 0.6F, NSE)
            .texOffs(361, 53).addBox(-12.1F, -12.25F, -25.0F, 12.1F, 11.25F, 0.6F, NS)
            .texOffs(387, 53).addBox(-12.1F, -23.6F, -25.0F, 12.1F, 11.35F, 0.6F, NS)
            .texOffs(465, 135).addBox(-3.5F, -14.7F, -31.4F, 7.0F, 5.2F, 0.8F, WEDU)
            .texOffs(199, 75).addBox(4.2F, -16.2F, -36.3F, 2.2F, 8.8F, 0.7F, NWEDU)
            .texOffs(480, 76).addBox(-6.4F, -16.2F, -36.3F, 2.2F, 8.8F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(100, 55).addBox(-1.2929F, -5.0F, -6.5F, 2.5859F, 10.0F, 0.6F, NSWDU), PartPose.offsetAndRotation(17.4F, -8.0F, -25.0F, -3.1416F, -1.3744F, 1.5708F));
        trim.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(202, 64).addBox(-1.2929F, -5.0F, -6.5F, 2.5859F, 10.0F, 0.6F, NSDU), PartPose.offsetAndRotation(17.4F, -8.0F, -25.0F, -3.1416F, -0.9817F, 1.5708F));
        trim.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(494, 65).addBox(-1.2929F, -5.0F, -6.5F, 2.5859F, 10.0F, 0.6F, NSWDU), PartPose.offsetAndRotation(17.4F, -8.0F, -25.0F, -3.1416F, -0.589F, 1.5708F));
        trim.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(501, 65).addBox(-1.2929F, -5.0F, -6.5F, 2.5859F, 10.0F, 0.6F, NSWDU), PartPose.offsetAndRotation(17.4F, -8.0F, -25.0F, -3.1416F, -0.1963F, 1.5708F));
        trim.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(0, 66).addBox(-1.2929F, -5.0F, -6.5F, 2.5859F, 10.0F, 0.6F, NSWDU), PartPose.offsetAndRotation(17.4F, -8.0F, -25.0F, -3.1416F, 0.1963F, 1.5708F));
        trim.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(7, 66).addBox(-1.2929F, -5.0F, -6.5F, 2.5859F, 10.0F, 0.6F, NSWDU), PartPose.offsetAndRotation(17.4F, -8.0F, -25.0F, -3.1416F, 0.589F, 1.5708F));
        trim.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(14, 66).addBox(-1.2929F, -5.0F, -6.5F, 2.5859F, 10.0F, 0.6F, NSWDU), PartPose.offsetAndRotation(17.4F, -8.0F, -25.0F, -3.1416F, 0.9817F, 1.5708F));
        trim.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(21, 66).addBox(-1.2929F, -5.0F, -6.5F, 2.5859F, 10.0F, 0.6F, NSEDU), PartPose.offsetAndRotation(17.4F, -8.0F, -25.0F, -3.1416F, 1.3744F, 1.5708F));
        trim.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(28, 66).addBox(-1.2929F, -5.0F, -6.5F, 2.5859F, 10.0F, 0.6F, NSWDU), PartPose.offsetAndRotation(17.4F, -8.0F, 25.0F, 0.0F, 1.3744F, -1.5708F));
        trim.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(35, 66).addBox(-1.2929F, -5.0F, -6.5F, 2.5859F, 10.0F, 0.6F, NSDU), PartPose.offsetAndRotation(17.4F, -8.0F, 25.0F, 0.0F, 0.9817F, -1.5708F));
        trim.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(42, 66).addBox(-1.2929F, -5.0F, -6.5F, 2.5859F, 10.0F, 0.6F, NSWDU), PartPose.offsetAndRotation(17.4F, -8.0F, 25.0F, 0.0F, 0.589F, -1.5708F));
        trim.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(49, 66).addBox(-1.2929F, -5.0F, -6.5F, 2.5859F, 10.0F, 0.6F, NSWDU), PartPose.offsetAndRotation(17.4F, -8.0F, 25.0F, 0.0F, 0.1963F, -1.5708F));
        trim.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(56, 66).addBox(-1.2929F, -5.0F, -6.5F, 2.5859F, 10.0F, 0.6F, NSWDU), PartPose.offsetAndRotation(17.4F, -8.0F, 25.0F, 0.0F, -0.1963F, -1.5708F));
        trim.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(63, 66).addBox(-1.2929F, -5.0F, -6.5F, 2.5859F, 10.0F, 0.6F, NSWDU), PartPose.offsetAndRotation(17.4F, -8.0F, 25.0F, 0.0F, -0.589F, -1.5708F));
        trim.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(70, 66).addBox(-1.2929F, -5.0F, -6.5F, 2.5859F, 10.0F, 0.6F, NSWDU), PartPose.offsetAndRotation(17.4F, -8.0F, 25.0F, 0.0F, -0.9817F, -1.5708F));
        trim.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(77, 66).addBox(-1.2929F, -5.0F, -6.5F, 2.5859F, 10.0F, 0.6F, NSEDU), PartPose.offsetAndRotation(17.4F, -8.0F, 25.0F, 0.0F, -1.3744F, -1.5708F));
        trim.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(481, 191).addBox(-14.0F, -9.4F, -21.6F, 14.0F, 2.6F, 0.3F, NSWDU)
            .texOffs(316, 192).addBox(0.0F, -9.4F, -21.6F, 14.0F, 2.6F, 0.3F, NSEDU)
            .texOffs(345, 192).addBox(-14.0F, -9.4F, 21.3F, 14.0F, 2.6F, 0.3F, NSWDU)
            .texOffs(374, 192).addBox(0.0F, -9.4F, 21.3F, 14.0F, 2.6F, 0.3F, NSEDU)
            .texOffs(176, 24).addBox(-25.4F, -30.6F, -10.1F, 8.0F, 12.6F, 0.7F, CubeDeformation.NONE)
            .texOffs(194, 38).addBox(-14.8F, -30.6F, -10.1F, 7.6F, 12.6F, 0.7F, CubeDeformation.NONE)
            .texOffs(194, 24).addBox(-25.4F, -30.6F, 9.4F, 8.0F, 12.6F, 0.7F, CubeDeformation.NONE)
            .texOffs(211, 38).addBox(-14.8F, -30.6F, 9.4F, 7.6F, 12.6F, 0.7F, CubeDeformation.NONE)
            .texOffs(403, 192).addBox(0.0F, -21.0F, -23.4F, 11.0F, 1.8F, 0.45F, NSWDU)
            .texOffs(426, 194).addBox(11.0F, -21.0F, -23.4F, 11.0F, 1.8F, 0.45F, NSEDU)
            .texOffs(396, 198).addBox(12.4F, -24.0F, -23.6F, 6.0F, 2.4F, 0.6F, CubeDeformation.NONE)
            .texOffs(449, 194).addBox(0.0F, -21.0F, 23.0F, 11.0F, 1.8F, 0.45F, NSWDU)
            .texOffs(472, 194).addBox(11.0F, -21.0F, 23.0F, 11.0F, 1.8F, 0.45F, NSEDU)
            .texOffs(410, 200).addBox(12.4F, -24.0F, 23.0F, 6.0F, 2.4F, 0.6F, CubeDeformation.NONE)
            .texOffs(159, 181).addBox(8.8F, -33.55F, -3.8F, 5.9F, 2.35F, 1.0F, NSWED)
            .texOffs(173, 181).addBox(8.8F, -33.55F, 2.8F, 5.9F, 2.35F, 1.0F, NSWED)
            .texOffs(0, 42).addBox(8.0F, -35.6F, -6.3F, 8.0F, 10.6F, 2.0F, NSWE)
            .texOffs(20, 42).addBox(8.0F, -35.6F, 4.3F, 8.0F, 10.6F, 2.0F, NSWE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(488, 160).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.4F, -3.6F, -16.4F, -2.7489F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(480, 164).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.4F, -3.6F, -16.4F, -1.9635F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(260, 168).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.4F, -3.6F, -16.4F, -1.1781F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(281, 168).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.4F, -3.6F, -16.4F, -0.3927F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(323, 168).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.4F, -3.6F, -16.4F, 1.1781F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(344, 168).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.4F, -3.6F, -16.4F, 1.9635F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(365, 168).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.4F, -3.6F, -16.4F, 2.7489F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(0, 185).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(21.7F, -3.6F, -16.4F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(8, 185).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(13.1F, -3.6F, -16.4F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(386, 168).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.4F, -3.6F, -8.2F, -2.7489F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(407, 168).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.4F, -3.6F, -8.2F, -1.9635F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(428, 168).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.4F, -3.6F, -8.2F, -1.1781F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(449, 168).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.4F, -3.6F, -8.2F, -0.3927F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(491, 168).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.4F, -3.6F, -8.2F, 1.1781F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(0, 169).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.4F, -3.6F, -8.2F, 1.9635F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(21, 169).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.4F, -3.6F, -8.2F, 2.7489F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(16, 185).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(21.7F, -3.6F, -8.2F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(24, 185).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(13.1F, -3.6F, -8.2F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(42, 169).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.4F, -3.6F, 0.0F, -2.7489F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(63, 169).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.4F, -3.6F, 0.0F, -1.9635F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(84, 169).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.4F, -3.6F, 0.0F, -1.1781F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(105, 169).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.4F, -3.6F, 0.0F, -0.3927F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(147, 169).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.4F, -3.6F, 0.0F, 1.1781F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(168, 169).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.4F, -3.6F, 0.0F, 1.9635F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(189, 172).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.4F, -3.6F, 0.0F, 2.7489F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(32, 185).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(21.7F, -3.6F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(40, 185).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(13.1F, -3.6F, 0.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(210, 172).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.4F, -3.6F, 8.2F, -2.7489F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(231, 172).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.4F, -3.6F, 8.2F, -1.9635F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(252, 172).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.4F, -3.6F, 8.2F, -1.1781F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(273, 172).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.4F, -3.6F, 8.2F, -0.3927F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(315, 172).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.4F, -3.6F, 8.2F, 1.1781F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(336, 172).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.4F, -3.6F, 8.2F, 1.9635F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(357, 172).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.4F, -3.6F, 8.2F, 2.7489F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(48, 185).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(21.7F, -3.6F, 8.2F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(56, 185).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(13.1F, -3.6F, 8.2F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(378, 172).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.4F, -3.6F, 16.4F, -2.7489F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(399, 172).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.4F, -3.6F, 16.4F, -1.9635F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(420, 172).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.4F, -3.6F, 16.4F, -1.1781F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(441, 172).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.4F, -3.6F, 16.4F, -0.3927F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(483, 172).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.4F, -3.6F, 16.4F, 1.1781F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(0, 173).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.4F, -3.6F, 16.4F, 1.9635F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(21, 173).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.4F, -3.6F, 16.4F, 2.7489F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(64, 185).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(21.7F, -3.6F, 16.4F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(72, 185).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(13.1F, -3.6F, 16.4F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(506, 200).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(21.4F, -12.4F, -8.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(465, 203).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(13.4F, -12.4F, -8.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(471, 203).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(21.4F, -12.4F, 8.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(477, 203).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(13.4F, -12.4F, 8.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(84, 66).addBox(-1.2929F, -5.0F, -6.5F, 2.5859F, 10.0F, 0.6F, NSWDU), PartPose.offsetAndRotation(-17.4F, -8.0F, -25.0F, -3.1416F, -1.3744F, 1.5708F));
        trim.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(91, 66).addBox(-1.2929F, -5.0F, -6.5F, 2.5859F, 10.0F, 0.6F, NSDU), PartPose.offsetAndRotation(-17.4F, -8.0F, -25.0F, -3.1416F, -0.9817F, 1.5708F));
        trim.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(98, 66).addBox(-1.2929F, -5.0F, -6.5F, 2.5859F, 10.0F, 0.6F, NSWDU), PartPose.offsetAndRotation(-17.4F, -8.0F, -25.0F, -3.1416F, -0.589F, 1.5708F));
        trim.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(105, 66).addBox(-1.2929F, -5.0F, -6.5F, 2.5859F, 10.0F, 0.6F, NSWDU), PartPose.offsetAndRotation(-17.4F, -8.0F, -25.0F, -3.1416F, -0.1963F, 1.5708F));
        trim.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(112, 66).addBox(-1.2929F, -5.0F, -6.5F, 2.5859F, 10.0F, 0.6F, NSWDU), PartPose.offsetAndRotation(-17.4F, -8.0F, -25.0F, -3.1416F, 0.1963F, 1.5708F));
        trim.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(119, 66).addBox(-1.2929F, -5.0F, -6.5F, 2.5859F, 10.0F, 0.6F, NSWDU), PartPose.offsetAndRotation(-17.4F, -8.0F, -25.0F, -3.1416F, 0.589F, 1.5708F));
        trim.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(126, 66).addBox(-1.2929F, -5.0F, -6.5F, 2.5859F, 10.0F, 0.6F, NSWDU), PartPose.offsetAndRotation(-17.4F, -8.0F, -25.0F, -3.1416F, 0.9817F, 1.5708F));
        trim.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(133, 66).addBox(-1.2929F, -5.0F, -6.5F, 2.5859F, 10.0F, 0.6F, NSEDU), PartPose.offsetAndRotation(-17.4F, -8.0F, -25.0F, -3.1416F, 1.3744F, 1.5708F));
        trim.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(140, 66).addBox(-1.2929F, -5.0F, -6.5F, 2.5859F, 10.0F, 0.6F, NSWDU), PartPose.offsetAndRotation(-17.4F, -8.0F, 25.0F, 0.0F, 1.3744F, -1.5708F));
        trim.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(147, 66).addBox(-1.2929F, -5.0F, -6.5F, 2.5859F, 10.0F, 0.6F, NSDU), PartPose.offsetAndRotation(-17.4F, -8.0F, 25.0F, 0.0F, 0.9817F, -1.5708F));
        trim.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(209, 66).addBox(-1.2929F, -5.0F, -6.5F, 2.5859F, 10.0F, 0.6F, NSWDU), PartPose.offsetAndRotation(-17.4F, -8.0F, 25.0F, 0.0F, 0.589F, -1.5708F));
        trim.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(216, 66).addBox(-1.2929F, -5.0F, -6.5F, 2.5859F, 10.0F, 0.6F, NSWDU), PartPose.offsetAndRotation(-17.4F, -8.0F, 25.0F, 0.0F, 0.1963F, -1.5708F));
        trim.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(223, 66).addBox(-1.2929F, -5.0F, -6.5F, 2.5859F, 10.0F, 0.6F, NSWDU), PartPose.offsetAndRotation(-17.4F, -8.0F, 25.0F, 0.0F, -0.1963F, -1.5708F));
        trim.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(230, 66).addBox(-1.2929F, -5.0F, -6.5F, 2.5859F, 10.0F, 0.6F, NSWD), PartPose.offsetAndRotation(-17.4F, -8.0F, 25.0F, 0.0F, -0.589F, -1.5708F));
        trim.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(237, 66).addBox(-1.2929F, -5.0F, -6.5F, 2.5859F, 10.0F, 0.6F, NSWDU), PartPose.offsetAndRotation(-17.4F, -8.0F, 25.0F, 0.0F, -0.9817F, -1.5708F));
        trim.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(244, 66).addBox(-1.2929F, -5.0F, -6.5F, 2.5859F, 10.0F, 0.6F, NSEDU), PartPose.offsetAndRotation(-17.4F, -8.0F, 25.0F, 0.0F, -1.3744F, -1.5708F));
        trim.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(42, 173).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.4F, -3.6F, -16.4F, -2.7489F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(63, 173).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.4F, -3.6F, -16.4F, -1.9635F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(84, 173).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.4F, -3.6F, -16.4F, -1.1781F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(105, 173).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.4F, -3.6F, -16.4F, -0.3927F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(147, 173).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.4F, -3.6F, -16.4F, 1.1781F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(168, 173).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.4F, -3.6F, -16.4F, 1.9635F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(189, 176).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.4F, -3.6F, -16.4F, 2.7489F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(80, 185).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-13.1F, -3.6F, -16.4F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(88, 185).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-21.7F, -3.6F, -16.4F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(210, 176).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.4F, -3.6F, -8.2F, -2.7489F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(231, 176).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.4F, -3.6F, -8.2F, -1.9635F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(252, 176).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.4F, -3.6F, -8.2F, -1.1781F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(273, 176).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.4F, -3.6F, -8.2F, -0.3927F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(315, 176).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.4F, -3.6F, -8.2F, 1.1781F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(336, 176).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.4F, -3.6F, -8.2F, 1.9635F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(357, 176).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.4F, -3.6F, -8.2F, 2.7489F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(96, 185).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-13.1F, -3.6F, -8.2F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(104, 185).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-21.7F, -3.6F, -8.2F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(378, 176).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.4F, -3.6F, 0.0F, -2.7489F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(399, 176).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.4F, -3.6F, 0.0F, -1.9635F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(420, 176).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.4F, -3.6F, 0.0F, -1.1781F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(441, 176).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.4F, -3.6F, 0.0F, -0.3927F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(483, 176).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.4F, -3.6F, 0.0F, 1.1781F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(0, 177).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.4F, -3.6F, 0.0F, 1.9635F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(21, 177).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.4F, -3.6F, 0.0F, 2.7489F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(112, 185).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-13.1F, -3.6F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(120, 185).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-21.7F, -3.6F, 0.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(42, 177).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.4F, -3.6F, 8.2F, -2.7489F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(63, 177).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.4F, -3.6F, 8.2F, -1.9635F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(84, 177).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.4F, -3.6F, 8.2F, -1.1781F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(105, 177).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.4F, -3.6F, 8.2F, -0.3927F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(147, 177).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.4F, -3.6F, 8.2F, 1.1781F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(168, 177).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.4F, -3.6F, 8.2F, 1.9635F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(189, 180).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.4F, -3.6F, 8.2F, 2.7489F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(128, 185).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-13.1F, -3.6F, 8.2F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(136, 185).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-21.7F, -3.6F, 8.2F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(210, 180).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.4F, -3.6F, 16.4F, -2.7489F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(231, 180).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.4F, -3.6F, 16.4F, -1.9635F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(252, 180).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.4F, -3.6F, 16.4F, -1.1781F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(273, 180).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.4F, -3.6F, 16.4F, -0.3927F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(315, 180).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.4F, -3.6F, 16.4F, 1.1781F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(336, 180).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.4F, -3.6F, 16.4F, 1.9635F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(357, 180).addBox(-4.3F, -1.9F, -0.787F, 8.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.4F, -3.6F, 16.4F, 2.7489F, 0.0F, -3.1416F));
    }

    private static void trim2(PartDefinition root) {
        PartDefinition trim = root.getChild("trim");
        trim.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(144, 185).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-13.1F, -3.6F, 16.4F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(152, 185).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-21.7F, -3.6F, 16.4F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(483, 203).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-13.4F, -12.4F, -8.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(489, 203).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-21.4F, -12.4F, -8.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(495, 203).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-13.4F, -12.4F, 8.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(501, 203).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-21.4F, -12.4F, 8.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(244, 111).addBox(-2.508F, -1.6F, -1.6F, 5.016F, 3.2F, 3.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(10.7F, -35.0F, -22.0F, -3.1416F, 0.0F, 2.7315F));
        trim.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(261, 111).addBox(-2.508F, -1.6F, -1.6F, 5.016F, 3.2F, 3.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.7F, -35.0F, -22.0F, 0.0F, 0.0F, 0.4101F));
        trim.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(378, 180).addBox(-3.85F, -1.9F, -0.6173F, 7.7F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(-7.5F, -39.95F, -17.0F, -1.2566F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(396, 180).addBox(-3.85F, -1.9F, -0.6173F, 7.7F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(-7.5F, -39.95F, -17.0F, -0.6283F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(414, 180).addBox(-3.85F, -1.9F, -0.6173F, 7.7F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(-7.5F, -39.95F, -17.0F, 0.0F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(432, 180).addBox(-3.85F, -1.9F, -0.6173F, 7.7F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(-7.5F, -39.95F, -17.0F, 0.6283F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(450, 180).addBox(-3.85F, -1.9F, -0.6173F, 7.7F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(-7.5F, -39.95F, -17.0F, 1.2566F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(468, 180).addBox(-3.85F, -1.9F, -0.6173F, 7.7F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(-7.5F, -39.95F, -17.0F, 1.885F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(486, 180).addBox(-3.85F, -1.9F, -0.6173F, 7.7F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(-7.5F, -39.95F, -17.0F, 2.5133F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(0, 181).addBox(-3.85F, -1.9F, -0.6173F, 7.7F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(-7.5F, -39.95F, -17.0F, 3.1416F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(18, 181).addBox(-3.85F, -1.9F, -0.6173F, 7.7F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(-7.5F, -39.95F, -17.0F, -2.5133F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(36, 181).addBox(-3.85F, -1.9F, -0.6173F, 7.7F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(-7.5F, -39.95F, -17.0F, -1.885F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(160, 185).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-7.5F, -36.1F, -17.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(168, 185).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-7.5F, -43.8F, -17.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(460, 218).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-7.5F, -43.8F, -17.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(464, 218).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-7.5F, -51.0F, -17.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(0, 204).addBox(-1.1F, -0.1F, -0.2F, 2.2F, 2.4F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(-7.5F, -51.0F, -16.0F, -1.0821F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(507, 203).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(5.4F, -36.0F, -15.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(242, 184).addBox(-1.6F, -2.3F, -0.7473F, 3.2F, 2.3F, 1.4946F, D), PartPose.offsetAndRotation(5.4F, -41.6F, -15.0F, -1.2566F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(252, 184).addBox(-1.6F, -2.3F, -0.7473F, 3.2F, 2.3F, 1.4946F, D), PartPose.offsetAndRotation(5.4F, -41.6F, -15.0F, -0.6283F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(262, 184).addBox(-1.6F, -2.3F, -0.7473F, 3.2F, 2.3F, 1.4946F, D), PartPose.offsetAndRotation(5.4F, -41.6F, -15.0F, 0.0F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(272, 184).addBox(-1.6F, -2.3F, -0.7473F, 3.2F, 2.3F, 1.4946F, D), PartPose.offsetAndRotation(5.4F, -41.6F, -15.0F, 0.6283F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(282, 184).addBox(-1.6F, -2.3F, -0.7473F, 3.2F, 2.3F, 1.4946F, D), PartPose.offsetAndRotation(5.4F, -41.6F, -15.0F, 1.2566F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(292, 184).addBox(-1.6F, -2.3F, -0.7473F, 3.2F, 2.3F, 1.4946F, D), PartPose.offsetAndRotation(5.4F, -41.6F, -15.0F, 1.885F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(302, 184).addBox(-1.6F, -2.3F, -0.7473F, 3.2F, 2.3F, 1.4946F, D), PartPose.offsetAndRotation(5.4F, -41.6F, -15.0F, 2.5133F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(312, 184).addBox(-1.6F, -2.3F, -0.7473F, 3.2F, 2.3F, 1.4946F, D), PartPose.offsetAndRotation(5.4F, -41.6F, -15.0F, 3.1416F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(322, 184).addBox(-1.6F, -2.3F, -0.7473F, 3.2F, 2.3F, 1.4946F, D), PartPose.offsetAndRotation(5.4F, -41.6F, -15.0F, -2.5133F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(332, 184).addBox(-1.6F, -2.3F, -0.7473F, 3.2F, 2.3F, 1.4946F, D), PartPose.offsetAndRotation(5.4F, -41.6F, -15.0F, -1.885F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(130, 156).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(5.4F, -40.0F, -15.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(140, 156).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(5.4F, -43.2F, -15.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(240, 188).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(-7.0F, -36.6F, 27.6F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(247, 188).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(-7.0F, -38.0F, 27.6F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(488, 156).addBox(-6.0F, -2.0F, 0.0F, 12.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -26.0F, 31.72F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(228, 0).addBox(-12.2167F, -14.3374F, 0.0F, 24.2F, 22.0062F, 0.0F, N), PartPose.offsetAndRotation(11.7914F, -37.656F, 12.0167F, -0.0238F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(277, 0).addBox(-11.9833F, -14.3374F, 0.0F, 24.2F, 22.0062F, 0.0F, N), PartPose.offsetAndRotation(-11.7914F, -37.656F, 12.0167F, -0.0238F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(273, 41).addBox(-9.0074F, -5.8922F, 0.0F, 17.9859F, 12.2835F, 0.0F, N), PartPose.offsetAndRotation(11.9465F, -41.6452F, 8.102F, 1.5708F, -0.0577F, -1.5946F));
        trim.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(465, 41).addBox(-8.9785F, -5.8922F, 0.0F, 17.9859F, 12.2835F, 0.0F, N), PartPose.offsetAndRotation(-11.9465F, -41.6452F, 8.102F, 1.5708F, 0.0577F, 1.5946F));
        trim.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(442, 214).addBox(-8.8525F, -0.8F, 0.0F, 17.705F, 1.6F, 0.0F, N), PartPose.offsetAndRotation(12.2664F, -41.6529F, 14.804F, -1.5708F, 0.0F, 1.547F));
        trim.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(0, 215).addBox(-8.8525F, -0.8F, 0.0F, 17.705F, 1.6F, 0.0F, N), PartPose.offsetAndRotation(-12.2664F, -41.6529F, 14.804F, 1.5708F, 0.0F, 1.5946F));
        trim.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(326, 0).addBox(-11.6F, -10.5171F, 0.0F, 23.2F, 21.0343F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -41.4932F, 0.5198F, -0.0571F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(373, 0).addBox(-11.6F, -10.503F, 0.0F, 23.2F, 21.006F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -41.4971F, 23.63F, 3.1178F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(420, 0).addBox(-11.4F, -10.55F, 0.0F, 22.8F, 21.1F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -51.65F, 12.25F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(207, 141).addBox(-11.6F, -0.45F, -1.8F, 23.2F, 0.9F, 3.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -53.05F, 0.0F, 0.1047F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(120, 136).addBox(-1.2F, -2.5F, -0.5F, 2.4F, 5.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(15.1F, -44.1F, -0.9F, 0.0F, -0.1396F, 0.0F));
        trim.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(127, 136).addBox(-1.2F, -2.5F, -0.5F, 2.4F, 5.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-15.1F, -44.1F, -0.9F, 0.0F, 0.1396F, 0.0F));
        trim.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(486, 76).addBox(-3.7F, -3.35F, -0.7F, 7.4F, 6.7F, 1.4F, NWEDU), PartPose.offsetAndRotation(0.0F, -32.1F, 11.85F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(176, 38).addBox(-3.6F, -44.0F, 14.3F, 7.2F, 11.6F, 1.4F, NSWE)
            .texOffs(251, 66).addBox(2.8F, -42.0F, 13.5F, 1.0F, 8.4F, 2.0F, NWED)
            .texOffs(257, 66).addBox(-3.8F, -42.0F, 13.5F, 1.0F, 8.4F, 2.0F, NSWED)
            .texOffs(52, 152).addBox(-2.1F, -48.3F, 14.1F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -3.7851F, -6.4129F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(306, 188).addBox(-1.0F, -1.7F, -0.3F, 2.0F, 3.4F, 0.6F, NSWEU), PartPose.offsetAndRotation(1.9F, -25.9F, 1.7F, -1.9897F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(312, 188).addBox(-1.0F, -1.7F, -0.3F, 2.0F, 3.4F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-1.9F, -25.9F, 1.7F, -1.9897F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(119, 156).addBox(-11.6F, -40.6F, 1.1F, 4.4F, 3.6F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(1.9717F, -0.5196F, 2.9646F, 0.2094F, 0.4887F, 0.0F));
        trim.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(111, 151).addBox(-4.9406F, -1.2F, -1.2F, 9.8813F, 2.4F, 2.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(5.0F, -18.1F, 35.4F, -1.5708F, 0.9435F, -1.5708F));
        trim.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(136, 151).addBox(-4.9406F, -1.2F, -1.2F, 9.8813F, 2.4F, 2.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(-5.0F, -18.1F, 35.4F, -1.5708F, 0.9435F, -1.5708F));
        trim.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(90, 136).addBox(-1.7F, -1.8F, -0.7F, 3.4F, 3.6F, 1.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(10.6F, -3.2F, 39.7F, 1.5708F, -1.0821F, -1.5708F));
        trim.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(100, 136).addBox(-1.7F, -1.8F, -0.7F, 3.4F, 3.6F, 1.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -3.2F, 39.7F, 1.5708F, -1.0821F, -1.5708F));
        trim.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(110, 136).addBox(-1.7F, -1.8F, -0.7F, 3.4F, 3.6F, 1.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.6F, -3.2F, 39.7F, 1.5708F, -1.0821F, -1.5708F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(326, 22).addBox(-0.5F, -32.6F, -32.8F, 1.0F, 18.6F, 0.6F, NWEDU)
            .texOffs(486, 200).addBox(10.4F, -34.66F, -31.7F, 4.0F, 1.06F, 0.9F, NWEDU)
            .texOffs(496, 200).addBox(-14.4F, -34.66F, -31.7F, 4.0F, 1.06F, 0.9F, NWEDU)
            .texOffs(510, 10).addBox(12.32F, -31.8F, 0.82F, 0.2F, 7.0F, 0.36F, CubeDeformation.NONE)
            .texOffs(510, 18).addBox(12.32F, -31.8F, 14.524F, 0.2F, 7.0F, 0.36F, CubeDeformation.NONE)
            .texOffs(149, 204).addBox(12.25F, -29.3F, 14.404F, 0.7F, 1.8F, 1.0F, CubeDeformation.NONE)
            .texOffs(153, 204).addBox(12.25F, -48.9F, 14.404F, 0.7F, 1.8F, 1.0F, CubeDeformation.NONE)
            .texOffs(509, 26).addBox(-12.52F, -31.8F, 0.82F, 0.2F, 7.0F, 0.36F, SWED)
            .texOffs(509, 34).addBox(-12.52F, -31.8F, 14.524F, 0.2F, 7.0F, 0.36F, CubeDeformation.NONE)
            .texOffs(445, 218).addBox(-13.6F, -28.35F, 2.15F, 1.4F, 0.7F, 0.7F, CubeDeformation.NONE)
            .texOffs(450, 218).addBox(-13.6F, -46.35F, 2.15F, 1.4F, 0.7F, 0.7F, CubeDeformation.NONE)
            .texOffs(157, 204).addBox(-12.95F, -29.3F, 14.404F, 0.7F, 1.8F, 1.0F, CubeDeformation.NONE)
            .texOffs(161, 204).addBox(-12.95F, -48.9F, 14.404F, 0.7F, 1.8F, 1.0F, NSWDU)
            .texOffs(455, 218).addBox(-7.62F, -32.2F, -0.7F, 1.6F, 1.2F, 0.6F, CubeDeformation.NONE), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(0, 195).addBox(-4.0F, -1.4F, -0.5799F, 8.0F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(17.4F, -12.4F, -8.0F, -2.7489F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(19, 195).addBox(-4.0F, -1.4F, -0.5799F, 8.0F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(17.4F, -12.4F, -8.0F, -1.9635F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(38, 195).addBox(-4.0F, -1.4F, -0.5799F, 8.0F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(17.4F, -12.4F, -8.0F, -1.1781F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(57, 195).addBox(-4.0F, -1.4F, -0.5799F, 8.0F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(17.4F, -12.4F, -8.0F, -0.3927F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(76, 195).addBox(-4.0F, -1.4F, -0.5799F, 8.0F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(17.4F, -12.4F, -8.0F, 0.3927F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(95, 195).addBox(-4.0F, -1.4F, -0.5799F, 8.0F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(17.4F, -12.4F, -8.0F, 1.1781F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(114, 195).addBox(-4.0F, -1.4F, -0.5799F, 8.0F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(17.4F, -12.4F, -8.0F, 1.9635F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(133, 195).addBox(-4.0F, -1.4F, -0.5799F, 8.0F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(17.4F, -12.4F, -8.0F, 2.7489F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(152, 195).addBox(-4.0F, -1.4F, -0.5799F, 8.0F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(17.4F, -12.4F, 8.0F, -2.7489F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(171, 195).addBox(-4.0F, -1.4F, -0.5799F, 8.0F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(17.4F, -12.4F, 8.0F, -1.9635F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(190, 195).addBox(-4.0F, -1.4F, -0.5799F, 8.0F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(17.4F, -12.4F, 8.0F, -1.1781F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(209, 195).addBox(-4.0F, -1.4F, -0.5799F, 8.0F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(17.4F, -12.4F, 8.0F, -0.3927F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(228, 195).addBox(-4.0F, -1.4F, -0.5799F, 8.0F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(17.4F, -12.4F, 8.0F, 0.3927F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(247, 195).addBox(-4.0F, -1.4F, -0.5799F, 8.0F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(17.4F, -12.4F, 8.0F, 1.1781F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(266, 195).addBox(-4.0F, -1.4F, -0.5799F, 8.0F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(17.4F, -12.4F, 8.0F, 1.9635F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(285, 195).addBox(-4.0F, -1.4F, -0.5799F, 8.0F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(17.4F, -12.4F, 8.0F, 2.7489F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(304, 195).addBox(-4.0F, -1.4F, -0.5799F, 8.0F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(-17.4F, -12.4F, -8.0F, -2.7489F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(323, 195).addBox(-4.0F, -1.4F, -0.5799F, 8.0F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(-17.4F, -12.4F, -8.0F, -1.9635F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(342, 195).addBox(-4.0F, -1.4F, -0.5799F, 8.0F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(-17.4F, -12.4F, -8.0F, -1.1781F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(361, 195).addBox(-4.0F, -1.4F, -0.5799F, 8.0F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(-17.4F, -12.4F, -8.0F, -0.3927F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(380, 195).addBox(-4.0F, -1.4F, -0.5799F, 8.0F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(-17.4F, -12.4F, -8.0F, 0.3927F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(399, 195).addBox(-4.0F, -1.4F, -0.5799F, 8.0F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(-17.4F, -12.4F, -8.0F, 1.1781F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(418, 197).addBox(-4.0F, -1.4F, -0.5799F, 8.0F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(-17.4F, -12.4F, -8.0F, 1.9635F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(437, 197).addBox(-4.0F, -1.4F, -0.5799F, 8.0F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(-17.4F, -12.4F, -8.0F, 2.7489F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(456, 197).addBox(-4.0F, -1.4F, -0.5799F, 8.0F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(-17.4F, -12.4F, 8.0F, -2.7489F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(475, 197).addBox(-4.0F, -1.4F, -0.5799F, 8.0F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(-17.4F, -12.4F, 8.0F, -1.9635F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(0, 198).addBox(-4.0F, -1.4F, -0.5799F, 8.0F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(-17.4F, -12.4F, 8.0F, -1.1781F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(19, 198).addBox(-4.0F, -1.4F, -0.5799F, 8.0F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(-17.4F, -12.4F, 8.0F, -0.3927F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(38, 198).addBox(-4.0F, -1.4F, -0.5799F, 8.0F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(-17.4F, -12.4F, 8.0F, 0.3927F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(57, 198).addBox(-4.0F, -1.4F, -0.5799F, 8.0F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(-17.4F, -12.4F, 8.0F, 1.1781F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(76, 198).addBox(-4.0F, -1.4F, -0.5799F, 8.0F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(-17.4F, -12.4F, 8.0F, 1.9635F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(95, 198).addBox(-4.0F, -1.4F, -0.5799F, 8.0F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(-17.4F, -12.4F, 8.0F, 2.7489F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(296, 216).addBox(-3.6F, -0.95F, -0.3935F, 7.2F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-7.5F, -47.4F, -17.0F, -1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(312, 216).addBox(-3.6F, -0.95F, -0.3935F, 7.2F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-7.5F, -47.4F, -17.0F, -0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(328, 216).addBox(-3.6F, -0.95F, -0.3935F, 7.2F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-7.5F, -47.4F, -17.0F, 0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(344, 216).addBox(-3.6F, -0.95F, -0.3935F, 7.2F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-7.5F, -47.4F, -17.0F, 1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(360, 216).addBox(-3.6F, -0.95F, -0.3935F, 7.2F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-7.5F, -47.4F, -17.0F, 1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(376, 216).addBox(-3.6F, -0.95F, -0.3935F, 7.2F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-7.5F, -47.4F, -17.0F, 2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(392, 216).addBox(-3.6F, -0.95F, -0.3935F, 7.2F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-7.5F, -47.4F, -17.0F, -2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(408, 216).addBox(-3.6F, -0.95F, -0.3935F, 7.2F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-7.5F, -47.4F, -17.0F, -1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(0, 201).addBox(-2.0F, -1.2F, -0.4971F, 4.0F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(5.4F, -38.0F, -15.0F, -1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(10, 201).addBox(-2.0F, -1.2F, -0.4971F, 4.0F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(5.4F, -38.0F, -15.0F, -0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(20, 201).addBox(-2.0F, -1.2F, -0.4971F, 4.0F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(5.4F, -38.0F, -15.0F, 0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(30, 201).addBox(-2.0F, -1.2F, -0.4971F, 4.0F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(5.4F, -38.0F, -15.0F, 1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(40, 201).addBox(-2.0F, -1.2F, -0.4971F, 4.0F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(5.4F, -38.0F, -15.0F, 1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(50, 201).addBox(-2.0F, -1.2F, -0.4971F, 4.0F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(5.4F, -38.0F, -15.0F, 2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(60, 201).addBox(-2.0F, -1.2F, -0.4971F, 4.0F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(5.4F, -38.0F, -15.0F, -2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(70, 201).addBox(-2.0F, -1.2F, -0.4971F, 4.0F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(5.4F, -38.0F, -15.0F, -1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(70, 216).addBox(-6.3396F, -0.42F, -0.42F, 12.6791F, 0.84F, 0.84F, CubeDeformation.NONE), PartPose.offsetAndRotation(21.7F, -31.7F, -1.5F, -1.5708F, 0.0158F, 1.4601F));
        trim_detail.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(13, 217).addBox(-2.7092F, -0.42F, -0.42F, 5.4185F, 0.84F, 0.84F, CubeDeformation.NONE), PartPose.offsetAndRotation(18.5F, -39.0F, -1.1F, 0.0443F, 0.111F, 0.3805F));
        trim_detail.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(98, 216).addBox(-6.3396F, -0.42F, -0.42F, 12.6791F, 0.84F, 0.84F, CubeDeformation.NONE), PartPose.offsetAndRotation(-21.7F, -31.7F, -1.5F, -1.5708F, 0.0158F, 1.6815F));
        trim_detail.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(26, 217).addBox(-2.7092F, -0.42F, -0.42F, 5.4185F, 0.84F, 0.84F, CubeDeformation.NONE), PartPose.offsetAndRotation(-18.5F, -39.0F, -1.1F, 3.0973F, 0.111F, 2.7611F));
        trim_detail.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(47, 204).addBox(-0.4874F, -1.5F, -0.7F, 0.9748F, 1.5F, 1.4F, D), PartPose.offsetAndRotation(-7.0F, -37.3F, 27.6F, -1.5708F, 0.3142F, 0.0F));
        trim_detail.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(52, 204).addBox(-0.4874F, -1.5F, -0.7F, 0.9748F, 1.5F, 1.4F, D), PartPose.offsetAndRotation(-7.0F, -37.3F, 27.6F, -1.5708F, 0.9425F, 0.0F));
        trim_detail.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(57, 204).addBox(-0.4874F, -1.5F, -0.7F, 0.9748F, 1.5F, 1.4F, D), PartPose.offsetAndRotation(-7.0F, -37.3F, 27.6F, -1.5708F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(62, 204).addBox(-0.4874F, -1.5F, -0.7F, 0.9748F, 1.5F, 1.4F, D), PartPose.offsetAndRotation(-7.0F, -37.3F, 27.6F, 1.5708F, 0.9425F, 3.1416F));
        trim_detail.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(67, 204).addBox(-0.4874F, -1.5F, -0.7F, 0.9748F, 1.5F, 1.4F, D), PartPose.offsetAndRotation(-7.0F, -37.3F, 27.6F, 1.5708F, 0.3142F, 3.1416F));
        trim_detail.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(72, 204).addBox(-0.4874F, -1.5F, -0.7F, 0.9748F, 1.5F, 1.4F, D), PartPose.offsetAndRotation(-7.0F, -37.3F, 27.6F, 1.5708F, -0.3142F, -3.1416F));
        trim_detail.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(77, 204).addBox(-0.4874F, -1.5F, -0.7F, 0.9748F, 1.5F, 1.4F, D), PartPose.offsetAndRotation(-7.0F, -37.3F, 27.6F, 1.5708F, -0.9425F, -3.1416F));
        trim_detail.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(82, 204).addBox(-0.4874F, -1.5F, -0.7F, 0.9748F, 1.5F, 1.4F, D), PartPose.offsetAndRotation(-7.0F, -37.3F, 27.6F, -1.5708F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(87, 204).addBox(-0.4874F, -1.5F, -0.7F, 0.9748F, 1.5F, 1.4F, D), PartPose.offsetAndRotation(-7.0F, -37.3F, 27.6F, -1.5708F, -0.9425F, 0.0F));
        trim_detail.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(92, 204).addBox(-0.4874F, -1.5F, -0.7F, 0.9748F, 1.5F, 1.4F, D), PartPose.offsetAndRotation(-7.0F, -37.3F, 27.6F, -1.5708F, -0.3142F, 0.0F));
        trim_detail.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(368, 214).addBox(-8.6669F, -0.56F, -0.36F, 17.3338F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.927F, -41.6228F, 2.5794F, -1.5708F, 0.0577F, 1.547F));
        trim_detail.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(405, 214).addBox(-8.6669F, -0.56F, -0.36F, 17.3338F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(-11.927F, -41.6228F, 2.5794F, -1.5708F, 0.0577F, 1.5946F));
        trim_detail.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(478, 214).addBox(-7.9537F, -0.56F, -0.36F, 15.9073F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.91F, -42.3376F, 21.6701F, -1.5708F, 0.0189F, -1.5946F));
        trim_detail.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(36, 215).addBox(-7.9537F, -0.56F, -0.36F, 15.9073F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(-11.91F, -42.3376F, 21.6701F, -1.5708F, 0.0189F, -1.547F));
        trim_detail.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(135, 212).addBox(-10.5201F, -0.42F, -0.3F, 21.0402F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.5502F, -41.4857F, 0.75F, -1.5708F, 0.0571F, 1.547F));
        trim_detail.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(179, 212).addBox(-10.5201F, -0.42F, -0.3F, 21.0402F, 0.84F, 0.6F, NSWDU), PartPose.offsetAndRotation(-11.5502F, -41.4857F, 0.75F, -1.5708F, 0.0571F, 1.5946F));
        trim_detail.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(223, 212).addBox(-10.506F, -0.42F, -0.3F, 21.0119F, 0.84F, 0.6F, SWDU), PartPose.offsetAndRotation(11.5502F, -41.4857F, 23.4F, -1.5708F, -0.0238F, 1.547F));
        trim_detail.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(267, 212).addBox(-10.5059F, -0.42F, -0.3F, 21.0119F, 0.84F, 0.6F, NWDU), PartPose.offsetAndRotation(-11.5502F, -41.4857F, 23.4F, -1.5708F, -0.0238F, 1.5946F));
        trim_detail.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(436, 210).addBox(-10.5201F, -0.24F, -0.5F, 21.0402F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(10.95F, -41.5F, 0.4F, -1.5708F, 0.0571F, 1.547F));
        trim_detail.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(0, 211).addBox(-10.5201F, -0.24F, -0.5F, 21.0402F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.95F, -41.5F, 0.4F, -1.5708F, 0.0571F, 1.5946F));
        trim_detail.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(45, 211).addBox(-10.506F, -0.24F, -0.5F, 21.0119F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(10.95F, -41.5F, 23.75F, -1.5708F, -0.0238F, 1.547F));
        trim_detail.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(90, 212).addBox(-10.506F, -0.24F, -0.5F, 21.0119F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.95F, -41.5F, 23.75F, -1.5708F, -0.0238F, 1.5946F));
        trim_detail.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(421, 218).addBox(11.604F, -30.1F, -13.05F, 2.3F, 1.1F, 0.7F, CubeDeformation.NONE)
            .texOffs(428, 218).addBox(11.604F, -30.1F, 12.35F, 2.3F, 1.1F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(292, 214).addBox(-9.0025F, -0.4F, -0.4F, 18.005F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(13.45F, -37.0F, 2.55F, -1.5708F, 0.0167F, 1.5541F));
        trim_detail.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(435, 218).addBox(-0.7F, -0.35F, -0.35F, 1.4F, 0.7F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(12.9F, -28.0F, 2.5F, -3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(440, 218).addBox(-0.7F, -0.35F, -0.35F, 1.4F, 0.7F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(12.9F, -46.0F, 2.5F, -3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(330, 214).addBox(-9.0025F, -0.4F, -0.4F, 18.005F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(-13.45F, -37.0F, 2.55F, -1.5708F, 0.0167F, 1.5875F));
        trim_detail.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(17, 220).addBox(-4.4996F, -0.22F, -0.22F, 8.9992F, 0.44F, 0.44F, NSWDU), PartPose.offsetAndRotation(-2.79F, -33.6F, -0.375F, 3.1333F, 0.0167F, 2.6809F));
        trim_detail.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(375, 218).addBox(-1.4765F, -0.3F, -0.3F, 2.953F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(13.6F, -46.5F, -0.1F, 2.9466F, -0.4939F, -2.7468F));
        trim_detail.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(383, 218).addBox(-1.4765F, -0.3F, -0.3F, 2.953F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(-13.6F, -46.5F, -0.1F, 0.195F, -0.4939F, -0.3948F));
        trim_detail.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(456, 216).addBox(-2.8F, -44.7F, 14.5F, 5.6F, 0.7F, 1.1F, NSWED)
            .texOffs(510, 218).addBox(0.9F, -46.0F, 14.9F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(15, 219).addBox(-1.3F, -46.0F, 14.9F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(510, 0).addBox(3.5F, -44.5F, 15.7F, 0.8F, 9.5F, 0.15F, NSWED), PartPose.offsetAndRotation(0.0F, -3.7851F, -6.4129F, -0.2094F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(165, 204).addBox(4.6F, -9.3F, -36.6F, 1.4F, 1.8F, 0.4F, NWEDU)
            .texOffs(169, 204).addBox(-6.0F, -9.3F, -36.6F, 1.4F, 1.8F, 0.4F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(67, 220).addBox(-1.3F, -0.25F, -0.25F, 2.6F, 0.5F, 0.5F, NSDU), PartPose.offsetAndRotation(5.3F, -37.4803F, 8.6257F, -1.5708F, 0.1745F, 1.5708F));
        trim_detail.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(30, 204).addBox(4.6F, -40.1F, 7.7F, 1.4F, 1.5F, 1.4F, CubeDeformation.NONE)
            .texOffs(36, 204).addBox(-6.0F, -40.1F, 7.7F, 1.4F, 1.5F, 1.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -2.0086F, -6.1584F, -0.1745F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(74, 220).addBox(-1.3F, -0.25F, -0.25F, 2.6F, 0.5F, 0.5F, NSDU), PartPose.offsetAndRotation(-5.3F, -37.4803F, 8.6257F, -1.5708F, 0.1745F, 1.5708F));
        trim_detail.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(150, 216).addBox(-5.5F, -0.4F, -0.4F, 11.0F, 0.8F, 0.8F, NSWDU), PartPose.offsetAndRotation(-9.4F, -31.5F, 1.4F, -1.5708F, 0.0F, 1.5708F));
    }

    private static void wheelFl(PartDefinition root) {
        PartDefinition wheel_fl = root.addOrReplaceChild("wheel_fl", CubeListBuilder.create(), PartPose.offset(17.4F, 16.0F, -25.0F));
        wheel_fl.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(0, 87).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.9172F, 0.0F, 3.1416F));
        wheel_fl.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(21, 87).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.4684F, 0.0F, 3.1416F));
        wheel_fl.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(42, 87).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.0196F, 0.0F, 3.1416F));
        wheel_fl.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(152, 94).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 3.1416F));
        wheel_fl.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(310, 94).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.122F, 0.0F, 3.1416F));
        wheel_fl.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(331, 94).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.6732F, 0.0F, 3.1416F));
        wheel_fl.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(352, 94).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.2244F, 0.0F, 3.1416F));
        wheel_fl.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(373, 94).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.2244F, 0.0F, -3.1416F));
        wheel_fl.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(394, 94).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6732F, 0.0F, -3.1416F));
        wheel_fl.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(415, 94).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.122F, 0.0F, -3.1416F));
        wheel_fl.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(436, 94).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, -3.1416F));
        wheel_fl.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(457, 94).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.0196F, 0.0F, -3.1416F));
        wheel_fl.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(478, 94).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.4684F, 0.0F, -3.1416F));
        wheel_fl.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(0, 95).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.9172F, 0.0F, -3.1416F));
        wheel_fl.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(413, 53).addBox(-5.75F, -5.75F, 0.0F, 11.5F, 11.5F, 0.0F, N), PartPose.offsetAndRotation(3.8F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(436, 53).addBox(-5.75F, -5.75F, 0.0F, 11.5F, 11.5F, 0.0F, N), PartPose.offsetAndRotation(-3.8F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(56, 55).addBox(-5.5F, -5.5F, 0.0F, 11.0F, 11.0F, 0.0F, N), PartPose.offsetAndRotation(3.85F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(78, 55).addBox(-5.5F, -5.5F, 0.0F, 11.0F, 11.0F, 0.0F, N), PartPose.offsetAndRotation(-3.85F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
    }

    private static void wheelRl(PartDefinition root) {
        PartDefinition wheel_rl = root.addOrReplaceChild("wheel_rl", CubeListBuilder.create()
            .texOffs(280, 201).addBox(-1.3F, -6.5F, -0.75F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offset(17.4F, 16.0F, 25.0F));
        wheel_rl.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(21, 95).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.9172F, 0.0F, 3.1416F));
        wheel_rl.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(42, 95).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.4684F, 0.0F, 3.1416F));
        wheel_rl.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(63, 95).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.0196F, 0.0F, 3.1416F));
        wheel_rl.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(84, 95).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 3.1416F));
        wheel_rl.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(105, 95).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.122F, 0.0F, 3.1416F));
        wheel_rl.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(126, 95).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.6732F, 0.0F, 3.1416F));
        wheel_rl.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(173, 95).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.2244F, 0.0F, 3.1416F));
        wheel_rl.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(194, 95).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.2244F, 0.0F, -3.1416F));
        wheel_rl.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(215, 95).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6732F, 0.0F, -3.1416F));
        wheel_rl.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(236, 95).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.122F, 0.0F, -3.1416F));
        wheel_rl.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(257, 95).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, -3.1416F));
        wheel_rl.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(278, 95).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.0196F, 0.0F, -3.1416F));
        wheel_rl.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(147, 102).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.4684F, 0.0F, -3.1416F));
        wheel_rl.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(299, 102).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.9172F, 0.0F, -3.1416F));
        wheel_rl.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(112, 54).addBox(-5.75F, -5.75F, 0.0F, 11.5F, 11.5F, 0.0F, N), PartPose.offsetAndRotation(3.8F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(135, 54).addBox(-5.75F, -5.75F, 0.0F, 11.5F, 11.5F, 0.0F, N), PartPose.offsetAndRotation(-3.8F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(158, 64).addBox(-5.5F, -5.5F, 0.0F, 11.0F, 11.0F, 0.0F, N), PartPose.offsetAndRotation(3.85F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(180, 64).addBox(-5.5F, -5.5F, 0.0F, 11.0F, 11.0F, 0.0F, N), PartPose.offsetAndRotation(-3.85F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(280, 201).addBox(16.1F, -14.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(-17.4F, -5.5718F, -25.6506F, -0.5236F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(280, 201).addBox(16.1F, -14.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(-17.4F, -17.6506F, -19.4282F, -1.0472F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(280, 201).addBox(16.1F, -14.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(-17.4F, -25.0F, -8.0F, -1.5708F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(280, 201).addBox(16.1F, -14.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(-17.4F, -25.6506F, 5.5718F, -2.0944F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(280, 201).addBox(16.1F, -14.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(-17.4F, -19.4282F, 17.6506F, -2.618F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(280, 201).addBox(16.1F, -14.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(-17.4F, -8.0F, 25.0F, -3.1416F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(280, 201).addBox(16.1F, -14.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(-17.4F, 5.5718F, 25.6506F, 2.618F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(280, 201).addBox(16.1F, -14.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(-17.4F, 17.6506F, 19.4282F, 2.0944F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(280, 201).addBox(16.1F, -14.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(-17.4F, 25.0F, 8.0F, 1.5708F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(280, 201).addBox(16.1F, -14.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(-17.4F, 25.6506F, -5.5718F, 1.0472F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(280, 201).addBox(16.1F, -14.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(-17.4F, 19.4282F, -17.6506F, 0.5236F, 0.0F, 0.0F));
    }

    private static void body(PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(466, 21).addBox(-10.6F, -31.8F, -32.0F, 21.2F, 19.2F, 0.0F, N)
            .texOffs(94, 189).addBox(-10.6F, -34.2F, -32.0F, 21.2F, 2.4F, 0.0F, N)
            .texOffs(486, 117).addBox(11.0F, -24.0F, -3.0F, 10.8F, 5.6F, 0.0F, N)
            .texOffs(486, 129).addBox(-21.8F, -24.0F, -3.0F, 10.8F, 5.6F, 0.0F, N)
            .texOffs(330, 22).addBox(-11.6F, -35.0F, 24.0F, 23.2F, 18.0F, 0.0F, N)
            .texOffs(0, 77).addBox(0.0F, -14.6F, 38.6F, 14.6F, 5.2F, 4.4F, NSEDU)
            .texOffs(39, 77).addBox(-14.6F, -14.6F, 38.6F, 14.6F, 5.2F, 4.4F, NSWDU), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(134, 136).addBox(-18.2F, -2.1F, 0.0F, 36.4F, 4.2F, 0.0F, N), PartPose.offsetAndRotation(13.4F, -7.7F, 0.0F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(13, 152).addBox(-3.2F, -2.1F, 0.0F, 6.4F, 4.2F, 0.0F, N), PartPose.offsetAndRotation(17.4F, -7.7F, 19.0F, -3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(207, 136).addBox(-18.2F, -2.1F, 0.0F, 36.4F, 4.2F, 0.0F, N), PartPose.offsetAndRotation(21.4F, -7.7F, 0.0F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(399, 110).addBox(-18.36F, -3.36F, 0.0F, 36.72F, 6.72F, 0.0F, N), PartPose.offsetAndRotation(17.4F, -10.6F, 0.0F, -1.5708F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(280, 136).addBox(-18.2F, -2.1F, 0.0F, 36.4F, 4.2F, 0.0F, N), PartPose.offsetAndRotation(-21.4F, -7.7F, 0.0F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(39, 152).addBox(-3.2F, -2.1F, 0.0F, 6.4F, 4.2F, 0.0F, N), PartPose.offsetAndRotation(-17.4F, -7.7F, 19.0F, -3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(134, 141).addBox(-18.2F, -2.1F, 0.0F, 36.4F, 4.2F, 0.0F, N), PartPose.offsetAndRotation(-13.4F, -7.7F, 0.0F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(0, 111).addBox(-18.36F, -3.36F, 0.0F, 36.72F, 6.72F, 0.0F, N), PartPose.offsetAndRotation(-17.4F, -10.6F, 0.0F, -1.5708F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(387, 146).addBox(-10.2F, -2.3022F, 0.0F, 20.4F, 4.6043F, 0.0F, N), PartPose.offsetAndRotation(-10.7F, -22.2F, -29.7F, -1.5273F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(428, 146).addBox(-10.2F, -2.3022F, 0.0F, 20.4F, 4.6043F, 0.0F, N), PartPose.offsetAndRotation(10.7F, -22.2F, -29.7F, 1.5273F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(446, 200).addBox(-2.4509F, -1.3354F, 0.0F, 4.9017F, 2.6708F, 0.0F, N), PartPose.offsetAndRotation(-10.1F, -33.3F, -29.7F, 0.7807F, 1.4342F, 1.249F));
        body.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(456, 200).addBox(-2.4509F, -1.3354F, 0.0F, 4.9017F, 2.6708F, 0.0F, N), PartPose.offsetAndRotation(10.1F, -33.3F, -29.7F, 0.7807F, -1.4342F, -1.249F));
        body.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(466, 200).addBox(-2.3475F, -1.3414F, 0.0F, 4.695F, 2.6828F, 0.0F, N), PartPose.offsetAndRotation(-8.3F, -35.1F, -29.7F, 0.1406F, 1.4342F, 1.249F));
        body.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(476, 200).addBox(-2.3475F, -1.3414F, 0.0F, 4.695F, 2.6828F, 0.0F, N), PartPose.offsetAndRotation(8.3F, -35.1F, -29.7F, 0.1406F, -1.4342F, -1.249F));
        body.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(481, 151).addBox(-3.6374F, -2.3199F, 0.0F, 7.225F, 4.6409F, 0.0F, N), PartPose.offsetAndRotation(-3.55F, -36.0F, -29.7F, -1.4398F, 0.0002F, -0.0843F));
        body.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(496, 151).addBox(-3.5876F, -2.3199F, 0.0F, 7.225F, 4.6409F, 0.0F, N), PartPose.offsetAndRotation(3.55F, -36.0F, -29.7F, -1.4398F, -0.0002F, 0.0843F));
        body.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(396, 76).addBox(-10.2834F, -4.6002F, 0.0F, 20.9333F, 9.2002F, 0.0F, N), PartPose.offsetAndRotation(-9.6333F, -22.2833F, -22.4F, -1.5635F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(438, 76).addBox(-10.2833F, -4.6002F, 0.0F, 20.9333F, 9.2002F, 0.0F, N), PartPose.offsetAndRotation(9.6333F, -22.2833F, -22.4F, 1.5635F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(114, 198).addBox(-4.7058F, -1.3385F, 0.0F, 9.4114F, 2.6771F, 0.0F, N), PartPose.offsetAndRotation(-9.0333F, -33.7667F, -22.4F, 1.0151F, 1.4909F, 1.4801F));
        body.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(133, 198).addBox(-4.7057F, -1.3385F, 0.0F, 9.4114F, 2.6771F, 0.0F, N), PartPose.offsetAndRotation(9.0333F, -33.7667F, -22.4F, 1.0151F, -1.4909F, -1.4801F));
        body.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(152, 198).addBox(-4.6537F, -1.341F, 0.0F, 9.3074F, 2.6821F, 0.0F, N), PartPose.offsetAndRotation(-7.2333F, -35.5667F, -22.4F, 0.3719F, 1.4909F, 1.4801F));
        body.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(171, 198).addBox(-4.6537F, -1.341F, 0.0F, 9.3074F, 2.6821F, 0.0F, N), PartPose.offsetAndRotation(7.2333F, -35.5667F, -22.4F, 0.3719F, -1.4909F, -1.4801F));
        body.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(107, 111).addBox(-4.6165F, -3.0647F, 0.0F, 9.2333F, 6.0963F, 0.0F, N), PartPose.offsetAndRotation(-3.0167F, -36.4667F, -22.4F, 0.0085F, 1.4913F, 1.4802F));
        body.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(126, 111).addBox(-4.6168F, -3.0647F, 0.0F, 9.2333F, 6.0963F, 0.0F, N), PartPose.offsetAndRotation(3.0167F, -36.4667F, -22.4F, 0.0085F, -1.4913F, -1.4802F));
        body.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(308, 76).addBox(-10.65F, -4.6001F, 0.0F, 21.6667F, 9.2002F, 0.0F, N), PartPose.offsetAndRotation(-9.7F, -22.65F, -13.2F, -1.5635F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(352, 76).addBox(-10.65F, -4.6001F, 0.0F, 21.6667F, 9.2002F, 0.0F, N), PartPose.offsetAndRotation(9.7F, -22.65F, -13.2F, 1.5635F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(190, 198).addBox(-4.7057F, -1.3386F, 0.0F, 9.4114F, 2.6771F, 0.0F, N), PartPose.offsetAndRotation(-9.1F, -34.5F, -13.2F, 1.0151F, 1.4909F, 1.4801F));
        body.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(209, 198).addBox(-4.7057F, -1.3386F, 0.0F, 9.4114F, 2.6771F, 0.0F, N), PartPose.offsetAndRotation(9.1F, -34.5F, -13.2F, 1.0151F, -1.4909F, -1.4801F));
        body.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(228, 198).addBox(-4.6537F, -1.3411F, 0.0F, 9.3074F, 2.6821F, 0.0F, N), PartPose.offsetAndRotation(-7.3F, -36.3F, -13.2F, 0.3719F, 1.4909F, 1.4801F));
        body.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(247, 198).addBox(-4.6537F, -1.3411F, 0.0F, 9.3074F, 2.6821F, 0.0F, N), PartPose.offsetAndRotation(7.3F, -36.3F, -13.2F, 0.3719F, -1.4909F, -1.4801F));
        body.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(168, 111).addBox(-4.6163F, -3.0979F, 0.0F, 9.2328F, 6.1626F, 0.0F, N), PartPose.offsetAndRotation(-3.05F, -37.2F, -13.2F, 0.0074F, 1.4913F, 1.4802F));
        body.addOrReplaceChild("r394", CubeListBuilder.create()
            .texOffs(187, 111).addBox(-4.6165F, -3.0979F, 0.0F, 9.2328F, 6.1626F, 0.0F, N), PartPose.offsetAndRotation(3.05F, -37.2F, -13.2F, 0.0074F, -1.4913F, -1.4802F));
        body.addOrReplaceChild("r395", CubeListBuilder.create()
            .texOffs(154, 75).addBox(-11.0166F, -4.6001F, 0.0F, 22.4F, 9.2002F, 0.0F, N), PartPose.offsetAndRotation(-9.7667F, -23.0167F, -4.0F, -1.5635F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r396", CubeListBuilder.create()
            .texOffs(263, 76).addBox(-11.0167F, -4.6001F, 0.0F, 22.4F, 9.2002F, 0.0F, N), PartPose.offsetAndRotation(9.7667F, -23.0167F, -4.0F, 1.5635F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r397", CubeListBuilder.create()
            .texOffs(266, 198).addBox(-4.7057F, -1.3386F, 0.0F, 9.4114F, 2.6771F, 0.0F, N), PartPose.offsetAndRotation(-9.1667F, -35.2333F, -4.0F, 1.0151F, 1.4909F, 1.4801F));
        body.addOrReplaceChild("r398", CubeListBuilder.create()
            .texOffs(285, 198).addBox(-4.7058F, -1.3386F, 0.0F, 9.4114F, 2.6771F, 0.0F, N), PartPose.offsetAndRotation(9.1667F, -35.2333F, -4.0F, 1.0151F, -1.4909F, -1.4801F));
        body.addOrReplaceChild("r399", CubeListBuilder.create()
            .texOffs(304, 198).addBox(-4.6537F, -1.3411F, 0.0F, 9.3074F, 2.6821F, 0.0F, N), PartPose.offsetAndRotation(-7.3667F, -37.0333F, -4.0F, 0.3719F, 1.4909F, 1.4801F));
        body.addOrReplaceChild("r400", CubeListBuilder.create()
            .texOffs(323, 198).addBox(-4.6537F, -1.3411F, 0.0F, 9.3074F, 2.6821F, 0.0F, N), PartPose.offsetAndRotation(7.3667F, -37.0333F, -4.0F, 0.3719F, -1.4909F, -1.4801F));
        body.addOrReplaceChild("r401", CubeListBuilder.create()
            .texOffs(206, 111).addBox(-4.6161F, -3.1311F, 0.0F, 9.2323F, 6.229F, 0.0F, N), PartPose.offsetAndRotation(-3.0833F, -37.9333F, -4.0F, 0.0063F, 1.4913F, 1.4802F));
        body.addOrReplaceChild("r402", CubeListBuilder.create()
            .texOffs(225, 111).addBox(-4.6162F, -3.1311F, 0.0F, 9.2323F, 6.229F, 0.0F, N), PartPose.offsetAndRotation(3.0833F, -37.9333F, -4.0F, 0.0063F, -1.4913F, -1.4802F));
        body.addOrReplaceChild("r403", CubeListBuilder.create()
            .texOffs(174, 216).addBox(-5.4F, -0.8964F, 0.0F, 10.8F, 1.7929F, 0.0F, N), PartPose.offsetAndRotation(16.4F, -24.7F, -2.44F, -0.6747F, 0.0F, 0.0F));
        body.addOrReplaceChild("r404", CubeListBuilder.create()
            .texOffs(39, 217).addBox(-2.8F, -0.9899F, 0.0F, 5.6F, 1.9799F, 0.0F, N), PartPose.offsetAndRotation(10.3F, -21.2F, -2.3F, 0.7854F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r405", CubeListBuilder.create()
            .texOffs(117, 204).addBox(-0.9899F, -1.057F, 0.0F, 1.9799F, 2.114F, 0.0F, N), PartPose.offsetAndRotation(10.86F, -24.7F, -1.74F, -0.847F, 0.7854F, 0.0F));
        body.addOrReplaceChild("r406", CubeListBuilder.create()
            .texOffs(432, 117).addBox(-12.1F, -2.8F, 0.0F, 24.2F, 5.6F, 0.0F, N), PartPose.offsetAndRotation(9.6F, -21.2F, 10.5F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r407", CubeListBuilder.create()
            .texOffs(240, 210).addBox(-12.1F, -0.8964F, 0.0F, 24.2F, 1.7929F, 0.0F, N), PartPose.offsetAndRotation(10.16F, -24.7F, 10.5F, -0.6747F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r408", CubeListBuilder.create()
            .texOffs(51, 217).addBox(-2.8F, -0.9899F, 0.0F, 5.6F, 1.9799F, 0.0F, N), PartPose.offsetAndRotation(10.3F, -21.2F, 23.3F, 2.3562F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r409", CubeListBuilder.create()
            .texOffs(121, 204).addBox(-0.9899F, -1.057F, 0.0F, 1.9799F, 2.114F, 0.0F, N), PartPose.offsetAndRotation(10.86F, -24.7F, 22.74F, 2.2946F, 0.7854F, 3.1416F));
        body.addOrReplaceChild("r410", CubeListBuilder.create()
            .texOffs(486, 123).addBox(-5.4F, -2.8F, 0.0F, 10.8F, 5.6F, 0.0F, N), PartPose.offsetAndRotation(16.4F, -21.2F, 24.0F, -3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r411", CubeListBuilder.create()
            .texOffs(196, 216).addBox(-5.4F, -0.8964F, 0.0F, 10.8F, 1.7929F, 0.0F, N), PartPose.offsetAndRotation(16.4F, -24.7F, 23.44F, 2.4669F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r412", CubeListBuilder.create()
            .texOffs(63, 218).addBox(-2.8F, -0.9899F, 0.0F, 5.6F, 1.9799F, 0.0F, N), PartPose.offsetAndRotation(22.5F, -21.2F, 23.3F, -2.3562F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r413", CubeListBuilder.create()
            .texOffs(125, 204).addBox(-0.9899F, -1.057F, 0.0F, 1.9799F, 2.114F, 0.0F, N), PartPose.offsetAndRotation(21.94F, -24.7F, 22.74F, 2.2946F, -0.7854F, 3.1416F));
        body.addOrReplaceChild("r414", CubeListBuilder.create()
            .texOffs(0, 118).addBox(-12.1F, -2.8F, 0.0F, 24.2F, 5.6F, 0.0F, N), PartPose.offsetAndRotation(23.2F, -21.2F, 10.5F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r415", CubeListBuilder.create()
            .texOffs(289, 210).addBox(-12.1F, -0.8964F, 0.0F, 24.2F, 1.7929F, 0.0F, N), PartPose.offsetAndRotation(22.64F, -24.7F, 10.5F, -0.6747F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r416", CubeListBuilder.create()
            .texOffs(75, 218).addBox(-2.8F, -0.9899F, 0.0F, 5.6F, 1.9799F, 0.0F, N), PartPose.offsetAndRotation(22.5F, -21.2F, -2.3F, -0.7854F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r417", CubeListBuilder.create()
            .texOffs(129, 204).addBox(-0.9899F, -1.057F, 0.0F, 1.9799F, 2.114F, 0.0F, N), PartPose.offsetAndRotation(21.94F, -24.7F, -1.74F, -0.847F, -0.7854F, 0.0F));
        body.addOrReplaceChild("r418", CubeListBuilder.create()
            .texOffs(112, 42).addBox(-12.38F, -5.68F, 0.0F, 24.76F, 11.36F, 0.0F, N), PartPose.offsetAndRotation(16.4F, -25.4F, 10.5F, -1.5708F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r419", CubeListBuilder.create()
            .texOffs(322, 130).addBox(-6.8F, -2.8862F, 0.0F, 13.6F, 5.7723F, 0.06F, NS), PartPose.offsetAndRotation(16.4F, -17.9F, -5.8F, -1.3258F, 0.0F, 0.0F));
        body.addOrReplaceChild("r420", CubeListBuilder.create()
            .texOffs(218, 216).addBox(-5.4F, -0.8964F, 0.0F, 10.8F, 1.7929F, 0.0F, N), PartPose.offsetAndRotation(-16.4F, -24.7F, -2.44F, -0.6747F, 0.0F, 0.0F));
        body.addOrReplaceChild("r421", CubeListBuilder.create()
            .texOffs(87, 218).addBox(-2.8F, -0.9899F, 0.0F, 5.6F, 1.9799F, 0.0F, N), PartPose.offsetAndRotation(-22.5F, -21.2F, -2.3F, 0.7854F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r422", CubeListBuilder.create()
            .texOffs(133, 204).addBox(-0.9899F, -1.057F, 0.0F, 1.9799F, 2.114F, 0.0F, N), PartPose.offsetAndRotation(-21.94F, -24.7F, -1.74F, -0.847F, 0.7854F, 0.0F));
        body.addOrReplaceChild("r423", CubeListBuilder.create()
            .texOffs(49, 118).addBox(-12.1F, -2.8F, 0.0F, 24.2F, 5.6F, 0.0F, N), PartPose.offsetAndRotation(-23.2F, -21.2F, 10.5F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r424", CubeListBuilder.create()
            .texOffs(338, 210).addBox(-12.1F, -0.8964F, 0.0F, 24.2F, 1.7929F, 0.0F, N), PartPose.offsetAndRotation(-22.64F, -24.7F, 10.5F, -0.6747F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r425", CubeListBuilder.create()
            .texOffs(99, 218).addBox(-2.8F, -0.9899F, 0.0F, 5.6F, 1.9799F, 0.0F, N), PartPose.offsetAndRotation(-22.5F, -21.2F, 23.3F, 2.3562F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r426", CubeListBuilder.create()
            .texOffs(137, 204).addBox(-0.9899F, -1.057F, 0.0F, 1.9799F, 2.114F, 0.0F, N), PartPose.offsetAndRotation(-21.94F, -24.7F, 22.74F, 2.2946F, 0.7854F, -3.1416F));
        body.addOrReplaceChild("r427", CubeListBuilder.create()
            .texOffs(378, 130).addBox(-5.4F, -2.8F, 0.0F, 10.8F, 5.6F, 0.0F, N), PartPose.offsetAndRotation(-16.4F, -21.2F, 24.0F, -3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r428", CubeListBuilder.create()
            .texOffs(240, 216).addBox(-5.4F, -0.8964F, 0.0F, 10.8F, 1.7929F, 0.0F, N), PartPose.offsetAndRotation(-16.4F, -24.7F, 23.44F, 2.4669F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r429", CubeListBuilder.create()
            .texOffs(111, 218).addBox(-2.8F, -0.9899F, 0.0F, 5.6F, 1.9799F, 0.0F, N), PartPose.offsetAndRotation(-10.3F, -21.2F, 23.3F, -2.3562F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r430", CubeListBuilder.create()
            .texOffs(141, 204).addBox(-0.9899F, -1.057F, 0.0F, 1.9799F, 2.114F, 0.0F, N), PartPose.offsetAndRotation(-10.86F, -24.7F, 22.74F, 2.2946F, -0.7854F, -3.1416F));
        body.addOrReplaceChild("r431", CubeListBuilder.create()
            .texOffs(98, 118).addBox(-12.1F, -2.8F, 0.0F, 24.2F, 5.6F, 0.0F, N), PartPose.offsetAndRotation(-9.6F, -21.2F, 10.5F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r432", CubeListBuilder.create()
            .texOffs(387, 210).addBox(-12.1F, -0.8964F, 0.0F, 24.2F, 1.7929F, 0.0F, N), PartPose.offsetAndRotation(-10.16F, -24.7F, 10.5F, -0.6747F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r433", CubeListBuilder.create()
            .texOffs(123, 218).addBox(-2.8F, -0.9899F, 0.0F, 5.6F, 1.9799F, 0.0F, N), PartPose.offsetAndRotation(-10.3F, -21.2F, -2.3F, -0.7854F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r434", CubeListBuilder.create()
            .texOffs(145, 204).addBox(-0.9899F, -1.057F, 0.0F, 1.9799F, 2.114F, 0.0F, N), PartPose.offsetAndRotation(-10.86F, -24.7F, -1.74F, -0.847F, -0.7854F, 0.0F));
        body.addOrReplaceChild("r435", CubeListBuilder.create()
            .texOffs(162, 52).addBox(-12.38F, -5.68F, 0.0F, 24.76F, 11.36F, 0.0F, N), PartPose.offsetAndRotation(-16.4F, -25.4F, 10.5F, -1.5708F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r436", CubeListBuilder.create()
            .texOffs(350, 130).addBox(-6.8F, -2.8862F, 0.0F, 13.6F, 5.7723F, 0.06F, NS), PartPose.offsetAndRotation(-16.4F, -17.9F, -5.8F, -1.3258F, 0.0F, 0.0F));
        body.addOrReplaceChild("r437", CubeListBuilder.create()
            .texOffs(438, 188).addBox(-11.6F, -1.2806F, 0.0F, 23.2F, 2.5612F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -36.0F, 24.8F, -0.6747F, 0.0F, 0.0F));
        body.addOrReplaceChild("r438", CubeListBuilder.create()
            .texOffs(172, 192).addBox(-9.0F, -1.4142F, 0.0F, 18.0F, 2.8284F, 0.0F, N), PartPose.offsetAndRotation(-12.6F, -26.0F, 25.0F, 0.7854F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r439", CubeListBuilder.create()
            .texOffs(282, 188).addBox(-1.4142F, -1.51F, 0.0F, 2.8284F, 3.0199F, 0.0F, N), PartPose.offsetAndRotation(-11.8F, -36.0F, 25.8F, -0.847F, 0.7854F, 0.0F));
        body.addOrReplaceChild("r440", CubeListBuilder.create()
            .texOffs(48, 165).addBox(-9.0F, -1.8F, 0.0F, 18.0F, 3.6F, 0.0F, N), PartPose.offsetAndRotation(-13.6F, -26.0F, 27.8F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r441", CubeListBuilder.create()
            .texOffs(289, 201).addBox(-1.8F, -1.2806F, 0.0F, 3.6F, 2.5612F, 0.0F, N), PartPose.offsetAndRotation(-12.8F, -36.0F, 27.8F, -0.6747F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r442", CubeListBuilder.create()
            .texOffs(208, 192).addBox(-9.0F, -1.4142F, 0.0F, 18.0F, 2.8284F, 0.0F, N), PartPose.offsetAndRotation(-12.6F, -26.0F, 30.6F, 2.3562F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r443", CubeListBuilder.create()
            .texOffs(288, 188).addBox(-1.4142F, -1.51F, 0.0F, 2.8284F, 3.0199F, 0.0F, N), PartPose.offsetAndRotation(-11.8F, -36.0F, 29.8F, 2.2946F, 0.7854F, 3.1416F));
        body.addOrReplaceChild("r444", CubeListBuilder.create()
            .texOffs(377, 22).addBox(-11.6F, -9.0F, 0.0F, 23.2F, 18.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -26.0F, 31.6F, -3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r445", CubeListBuilder.create()
            .texOffs(0, 189).addBox(-11.6F, -1.2806F, 0.0F, 23.2F, 2.5612F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -36.0F, 30.8F, 2.4669F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r446", CubeListBuilder.create()
            .texOffs(244, 192).addBox(-9.0F, -1.4142F, 0.0F, 18.0F, 2.8284F, 0.0F, N), PartPose.offsetAndRotation(12.6F, -26.0F, 30.6F, -2.3562F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r447", CubeListBuilder.create()
            .texOffs(294, 188).addBox(-1.4142F, -1.51F, 0.0F, 2.8284F, 3.0199F, 0.0F, N), PartPose.offsetAndRotation(11.8F, -36.0F, 29.8F, 2.2946F, -0.7854F, 3.1416F));
        body.addOrReplaceChild("r448", CubeListBuilder.create()
            .texOffs(84, 165).addBox(-9.0F, -1.8F, 0.0F, 18.0F, 3.6F, 0.0F, N), PartPose.offsetAndRotation(13.6F, -26.0F, 27.8F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r449", CubeListBuilder.create()
            .texOffs(297, 201).addBox(-1.8F, -1.2806F, 0.0F, 3.6F, 2.5612F, 0.0F, N), PartPose.offsetAndRotation(12.8F, -36.0F, 27.8F, -0.6747F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r450", CubeListBuilder.create()
            .texOffs(280, 192).addBox(-9.0F, -1.4142F, 0.0F, 18.0F, 2.8284F, 0.0F, N), PartPose.offsetAndRotation(12.6F, -26.0F, 25.0F, -0.7854F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r451", CubeListBuilder.create()
            .texOffs(300, 188).addBox(-1.4142F, -1.51F, 0.0F, 2.8284F, 3.0199F, 0.0F, N), PartPose.offsetAndRotation(11.8F, -36.0F, 25.8F, -0.847F, -0.7854F, 0.0F));
        body.addOrReplaceChild("r452", CubeListBuilder.create()
            .texOffs(261, 141).addBox(-12.0F, -2.2F, 0.0F, 24.0F, 4.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -37.0F, 27.8F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r453", CubeListBuilder.create()
            .texOffs(410, 86).addBox(-11.95F, -3.55F, 0.0F, 23.6F, 7.1F, 0.0F, N), PartPose.offsetAndRotation(12.4F, -27.55F, 12.35F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r454", CubeListBuilder.create()
            .texOffs(458, 86).addBox(-11.65F, -3.55F, 0.0F, 23.6F, 7.1F, 0.0F, N), PartPose.offsetAndRotation(-12.4F, -27.55F, 12.35F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r455", CubeListBuilder.create()
            .texOffs(310, 86).addBox(-12.4F, -3.585F, 0.0F, 24.8F, 7.1701F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -27.55F, 0.3F, 0.1399F, 0.0F, 0.0F));
        body.addOrReplaceChild("r456", CubeListBuilder.create()
            .texOffs(360, 86).addBox(-12.4F, -3.55F, 0.0F, 24.8F, 7.1F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -27.55F, 24.0F, -3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r457", CubeListBuilder.create()
            .texOffs(330, 40).addBox(-9.0025F, -5.12F, 0.0F, 22.0062F, 12.1F, 0.0F, N), PartPose.offsetAndRotation(12.2095F, -39.0F, 4.92F, 1.5708F, 0.0F, -1.5946F));
        body.addOrReplaceChild("r458", CubeListBuilder.create()
            .texOffs(375, 40).addBox(-13.0037F, -5.12F, 0.0F, 22.0062F, 12.1F, 0.0F, N), PartPose.offsetAndRotation(-12.2095F, -39.0F, 4.92F, 1.5708F, 0.0F, 1.5946F));
        body.addOrReplaceChild("r459", CubeListBuilder.create()
            .texOffs(420, 40).addBox(-13.0037F, -4.98F, 0.0F, 22.0062F, 12.1F, 0.0F, N), PartPose.offsetAndRotation(12.2095F, -39.0F, 19.02F, -1.5708F, 0.0F, 1.547F));
        body.addOrReplaceChild("r460", CubeListBuilder.create()
            .texOffs(228, 41).addBox(-9.0026F, -4.98F, 0.0F, 22.0062F, 12.1F, 0.0F, N), PartPose.offsetAndRotation(-12.2095F, -39.0F, 19.02F, -1.5708F, 0.0F, -1.547F));
        body.addOrReplaceChild("r461", CubeListBuilder.create()
            .texOffs(0, 213).addBox(-10.5171F, -0.75F, 0.0F, 21.0343F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(11.65F, -41.5F, 0.4F, 0.0F, 0.0571F, 1.5708F));
        body.addOrReplaceChild("r462", CubeListBuilder.create()
            .texOffs(43, 213).addBox(-10.5171F, -0.75F, 0.0F, 21.0343F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-11.65F, -41.5F, 0.4F, 0.0F, 0.0571F, 1.5708F));
        body.addOrReplaceChild("r463", CubeListBuilder.create()
            .texOffs(86, 214).addBox(-10.503F, -0.75F, 0.0F, 21.006F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(11.65F, -41.5F, 23.75F, -3.1416F, -0.0238F, 1.5708F));
        body.addOrReplaceChild("r464", CubeListBuilder.create()
            .texOffs(129, 214).addBox(-10.503F, -0.75F, 0.0F, 21.006F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-11.65F, -41.5F, 23.75F, -3.1416F, -0.0238F, 1.5708F));
        body.addOrReplaceChild("r465", CubeListBuilder.create()
            .texOffs(494, 197).addBox(-4.325F, -1.2728F, 0.0F, 8.65F, 2.5456F, 0.0F, N), PartPose.offsetAndRotation(-11.0F, -52.9F, 7.925F, -0.7854F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r466", CubeListBuilder.create()
            .texOffs(342, 198).addBox(-4.325F, -1.2728F, 0.0F, 8.65F, 2.5456F, 0.0F, N), PartPose.offsetAndRotation(11.0F, -52.9F, 7.925F, -0.7854F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r467", CubeListBuilder.create()
            .texOffs(54, 181).addBox(-4.325F, -1.5297F, 0.0F, 8.65F, 3.0594F, 0.0F, N), PartPose.offsetAndRotation(-8.6F, -54.1F, 7.925F, -1.3734F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r468", CubeListBuilder.create()
            .texOffs(72, 181).addBox(-4.325F, -1.5297F, 0.0F, 8.65F, 3.0594F, 0.0F, N), PartPose.offsetAndRotation(8.6F, -54.1F, 7.925F, -1.7682F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r469", CubeListBuilder.create()
            .texOffs(252, 86).addBox(-7.1F, -4.325F, 0.0F, 14.2F, 8.65F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -54.4F, 7.925F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r470", CubeListBuilder.create()
            .texOffs(360, 198).addBox(-4.325F, -1.2728F, 0.0F, 8.65F, 2.5456F, 0.0F, N), PartPose.offsetAndRotation(-11.0F, -52.9F, 16.575F, -0.7854F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r471", CubeListBuilder.create()
            .texOffs(378, 198).addBox(-4.325F, -1.2728F, 0.0F, 8.65F, 2.5456F, 0.0F, N), PartPose.offsetAndRotation(11.0F, -52.9F, 16.575F, -0.7854F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r472", CubeListBuilder.create()
            .texOffs(90, 181).addBox(-4.325F, -1.5297F, 0.0F, 8.65F, 3.0594F, 0.0F, N), PartPose.offsetAndRotation(-8.6F, -54.1F, 16.575F, -1.3734F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r473", CubeListBuilder.create()
            .texOffs(108, 181).addBox(-4.325F, -1.5297F, 0.0F, 8.65F, 3.0594F, 0.0F, N), PartPose.offsetAndRotation(8.6F, -54.1F, 16.575F, -1.7682F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r474", CubeListBuilder.create()
            .texOffs(281, 86).addBox(-7.1F, -4.325F, 0.0F, 14.2F, 8.65F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -54.4F, 16.575F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r475", CubeListBuilder.create()
            .texOffs(432, 164).addBox(-11.9F, -1.7692F, 0.0F, 23.8F, 3.5384F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -53.2F, 2.3F, -0.8254F, 0.0F, 0.0F));
        body.addOrReplaceChild("r476", CubeListBuilder.create()
            .texOffs(343, 218).addBox(-1.8322F, -0.6063F, 0.0F, 3.6387F, 1.8189F, 0.0F, N), PartPose.offsetAndRotation(11.3F, -52.6F, 2.7333F, 1.5708F, -0.796F, -2.3562F));
        body.addOrReplaceChild("r477", CubeListBuilder.create()
            .texOffs(135, 218).addBox(-2.8732F, -1.012F, 0.0F, 5.9632F, 1.5179F, 0.0F, N), PartPose.offsetAndRotation(9.7F, -53.4F, 2.7333F, -1.0118F, 0.4512F, 0.4636F));
        body.addOrReplaceChild("r478", CubeListBuilder.create()
            .texOffs(351, 218).addBox(-1.8065F, -0.6063F, 0.0F, 3.6387F, 1.8189F, 0.0F, N), PartPose.offsetAndRotation(-11.3F, -52.6F, 2.7333F, 1.5708F, 0.796F, 2.3562F));
        body.addOrReplaceChild("r479", CubeListBuilder.create()
            .texOffs(147, 218).addBox(-3.0901F, -1.012F, 0.0F, 5.9632F, 1.5179F, 0.0F, N), PartPose.offsetAndRotation(-9.7F, -53.4F, 2.7333F, -1.0118F, -0.4512F, -0.4636F));
        body.addOrReplaceChild("r480", CubeListBuilder.create()
            .texOffs(0, 165).addBox(-11.9F, -1.7692F, 0.0F, 23.8F, 3.5384F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -53.2F, 22.2F, 2.3162F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r481", CubeListBuilder.create()
            .texOffs(359, 218).addBox(-1.8065F, -0.6063F, 0.0F, 3.6387F, 1.8189F, 0.0F, N), PartPose.offsetAndRotation(11.3F, -52.6F, 21.7667F, -1.5708F, -0.796F, 0.7854F));
        body.addOrReplaceChild("r482", CubeListBuilder.create()
            .texOffs(159, 218).addBox(-3.0901F, -1.012F, 0.0F, 5.9632F, 1.5179F, 0.0F, N), PartPose.offsetAndRotation(9.7F, -53.4F, 21.7667F, 2.1298F, 0.4512F, -2.6779F));
        body.addOrReplaceChild("r483", CubeListBuilder.create()
            .texOffs(367, 218).addBox(-1.8322F, -0.6063F, 0.0F, 3.6387F, 1.8189F, 0.0F, N), PartPose.offsetAndRotation(-11.3F, -52.6F, 21.7667F, -1.5708F, 0.796F, -0.7854F));
        body.addOrReplaceChild("r484", CubeListBuilder.create()
            .texOffs(171, 218).addBox(-2.8732F, -1.012F, 0.0F, 5.9632F, 1.5179F, 0.0F, N), PartPose.offsetAndRotation(-9.7F, -53.4F, 21.7667F, 2.1298F, -0.4512F, 2.6779F));
        body.addOrReplaceChild("r485", CubeListBuilder.create()
            .texOffs(400, 135).addBox(33.6F, -12.6F, -9.8F, 8.4F, 3.0F, 2.4F, NSDU)
            .texOffs(422, 135).addBox(33.6F, -12.6F, 7.4F, 8.4F, 3.0F, 2.4F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(254, 214).addBox(-9.4F, -35.4F, -32.0F, 18.8F, 1.2F, 0.0F, N)
            .texOffs(17, 219).addBox(-7.0F, -36.0F, -32.0F, 14.0F, 0.6F, 0.0F, N), PartPose.ZERO);
        body_detail.addOrReplaceChild("r486", CubeListBuilder.create()
            .texOffs(470, 216).addBox(-3.2F, -0.5122F, 0.0F, 6.4F, 1.0245F, 0.0F, N), PartPose.offsetAndRotation(17.4F, -10.2F, -18.68F, -0.6747F, 0.0F, 0.0F));
        body_detail.addOrReplaceChild("r487", CubeListBuilder.create()
            .texOffs(271, 218).addBox(-2.1F, -0.5657F, 0.0F, 4.2F, 1.1314F, 0.0F, N), PartPose.offsetAndRotation(13.8F, -7.7F, -18.6F, 0.7854F, 0.0F, 1.5708F));
        body_detail.addOrReplaceChild("r488", CubeListBuilder.create()
            .texOffs(509, 216).addBox(-0.5657F, -0.604F, 0.0F, 1.1314F, 1.208F, 0.0F, N), PartPose.offsetAndRotation(14.12F, -10.2F, -18.28F, -0.847F, 0.7854F, 0.0F));
        body_detail.addOrReplaceChild("r489", CubeListBuilder.create()
            .texOffs(173, 204).addBox(-18.2F, -0.5122F, 0.0F, 36.4F, 1.0245F, 0.0F, N), PartPose.offsetAndRotation(13.72F, -10.2F, 0.0F, -0.6747F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r490", CubeListBuilder.create()
            .texOffs(280, 218).addBox(-2.1F, -0.5657F, 0.0F, 4.2F, 1.1314F, 0.0F, N), PartPose.offsetAndRotation(13.8F, -7.7F, 18.6F, 2.3562F, 0.0F, 1.5708F));
        body_detail.addOrReplaceChild("r491", CubeListBuilder.create()
            .texOffs(468, 218).addBox(-0.5657F, -0.604F, 0.0F, 1.1314F, 1.208F, 0.0F, N), PartPose.offsetAndRotation(14.12F, -10.2F, 18.28F, 2.2946F, 0.7854F, 3.1416F));
        body_detail.addOrReplaceChild("r492", CubeListBuilder.create()
            .texOffs(483, 216).addBox(-3.2F, -0.5122F, 0.0F, 6.4F, 1.0245F, 0.0F, N), PartPose.offsetAndRotation(17.4F, -10.2F, 18.68F, 2.4669F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r493", CubeListBuilder.create()
            .texOffs(289, 218).addBox(-2.1F, -0.5657F, 0.0F, 4.2F, 1.1314F, 0.0F, N), PartPose.offsetAndRotation(21.0F, -7.7F, 18.6F, -2.3562F, 0.0F, 1.5708F));
        body_detail.addOrReplaceChild("r494", CubeListBuilder.create()
            .texOffs(471, 218).addBox(-0.5657F, -0.604F, 0.0F, 1.1314F, 1.208F, 0.0F, N), PartPose.offsetAndRotation(20.68F, -10.2F, 18.28F, 2.2946F, -0.7854F, -3.1416F));
        body_detail.addOrReplaceChild("r495", CubeListBuilder.create()
            .texOffs(246, 204).addBox(-18.2F, -0.5122F, 0.0F, 36.4F, 1.0245F, 0.0F, N), PartPose.offsetAndRotation(21.08F, -10.2F, 0.0F, -0.6747F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r496", CubeListBuilder.create()
            .texOffs(298, 218).addBox(-2.1F, -0.5657F, 0.0F, 4.2F, 1.1314F, 0.0F, N), PartPose.offsetAndRotation(21.0F, -7.7F, -18.6F, -0.7854F, 0.0F, 1.5708F));
        body_detail.addOrReplaceChild("r497", CubeListBuilder.create()
            .texOffs(474, 218).addBox(-0.5657F, -0.604F, 0.0F, 1.1314F, 1.208F, 0.0F, N), PartPose.offsetAndRotation(20.68F, -10.2F, -18.28F, -0.847F, -0.7854F, 0.0F));
        body_detail.addOrReplaceChild("r498", CubeListBuilder.create()
            .texOffs(496, 216).addBox(-3.2F, -0.5122F, 0.0F, 6.4F, 1.0245F, 0.0F, N), PartPose.offsetAndRotation(-17.4F, -10.2F, -18.68F, -0.6747F, 0.0F, 0.0F));
        body_detail.addOrReplaceChild("r499", CubeListBuilder.create()
            .texOffs(307, 218).addBox(-2.1F, -0.5657F, 0.0F, 4.2F, 1.1314F, 0.0F, N), PartPose.offsetAndRotation(-21.0F, -7.7F, -18.6F, 0.7854F, 0.0F, 1.5708F));
        body_detail.addOrReplaceChild("r500", CubeListBuilder.create()
            .texOffs(477, 218).addBox(-0.5657F, -0.604F, 0.0F, 1.1314F, 1.208F, 0.0F, N), PartPose.offsetAndRotation(-20.68F, -10.2F, -18.28F, -0.847F, 0.7854F, 0.0F));
        body_detail.addOrReplaceChild("r501", CubeListBuilder.create()
            .texOffs(319, 204).addBox(-18.2F, -0.5122F, 0.0F, 36.4F, 1.0245F, 0.0F, N), PartPose.offsetAndRotation(-21.08F, -10.2F, 0.0F, -0.6747F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r502", CubeListBuilder.create()
            .texOffs(316, 218).addBox(-2.1F, -0.5657F, 0.0F, 4.2F, 1.1314F, 0.0F, N), PartPose.offsetAndRotation(-21.0F, -7.7F, 18.6F, 2.3562F, 0.0F, 1.5708F));
        body_detail.addOrReplaceChild("r503", CubeListBuilder.create()
            .texOffs(480, 218).addBox(-0.5657F, -0.604F, 0.0F, 1.1314F, 1.208F, 0.0F, N), PartPose.offsetAndRotation(-20.68F, -10.2F, 18.28F, 2.2946F, 0.7854F, 3.1416F));
        body_detail.addOrReplaceChild("r504", CubeListBuilder.create()
            .texOffs(0, 217).addBox(-3.2F, -0.5122F, 0.0F, 6.4F, 1.0245F, 0.0F, N), PartPose.offsetAndRotation(-17.4F, -10.2F, 18.68F, 2.4669F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r505", CubeListBuilder.create()
            .texOffs(325, 218).addBox(-2.1F, -0.5657F, 0.0F, 4.2F, 1.1314F, 0.0F, N), PartPose.offsetAndRotation(-13.8F, -7.7F, 18.6F, -2.3562F, 0.0F, 1.5708F));
        body_detail.addOrReplaceChild("r506", CubeListBuilder.create()
            .texOffs(483, 218).addBox(-0.5657F, -0.604F, 0.0F, 1.1314F, 1.208F, 0.0F, N), PartPose.offsetAndRotation(-14.12F, -10.2F, 18.28F, 2.2946F, -0.7854F, -3.1416F));
        body_detail.addOrReplaceChild("r507", CubeListBuilder.create()
            .texOffs(173, 206).addBox(-18.2F, -0.5122F, 0.0F, 36.4F, 1.0245F, 0.0F, N), PartPose.offsetAndRotation(-13.72F, -10.2F, 0.0F, -0.6747F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r508", CubeListBuilder.create()
            .texOffs(334, 218).addBox(-2.1F, -0.5657F, 0.0F, 4.2F, 1.1314F, 0.0F, N), PartPose.offsetAndRotation(-13.8F, -7.7F, -18.6F, -0.7854F, 0.0F, 1.5708F));
        body_detail.addOrReplaceChild("r509", CubeListBuilder.create()
            .texOffs(486, 218).addBox(-0.5657F, -0.604F, 0.0F, 1.1314F, 1.208F, 0.0F, N), PartPose.offsetAndRotation(-14.12F, -10.2F, -18.28F, -0.847F, -0.7854F, 0.0F));
        body_detail.addOrReplaceChild("r510", CubeListBuilder.create()
            .texOffs(172, 214).addBox(-10.25F, -0.6325F, 0.0F, 20.4F, 1.2649F, 0.0F, N), PartPose.offsetAndRotation(-10.2F, -22.15F, -27.2F, -0.3217F, 0.0F, 1.5708F));
        body_detail.addOrReplaceChild("r511", CubeListBuilder.create()
            .texOffs(213, 214).addBox(-10.25F, -0.6325F, 0.0F, 20.4F, 1.2649F, 0.0F, N), PartPose.offsetAndRotation(10.2F, -22.15F, -27.2F, 0.3217F, 0.0F, 1.5708F));
        body_detail.addOrReplaceChild("r512", CubeListBuilder.create()
            .texOffs(407, 218).addBox(-1.5205F, -0.6148F, 0.0F, 3.0411F, 1.2296F, 0.0F, N), PartPose.offsetAndRotation(-9.6F, -33.5F, -27.2F, 0.3313F, 0.0F, -1.1071F));
        body_detail.addOrReplaceChild("r513", CubeListBuilder.create()
            .texOffs(414, 218).addBox(-1.5205F, -0.6148F, 0.0F, 3.0411F, 1.2296F, 0.0F, N), PartPose.offsetAndRotation(9.6F, -33.5F, -27.2F, 0.3313F, 0.0F, 1.1071F));
        body_detail.addOrReplaceChild("r514", CubeListBuilder.create()
            .texOffs(51, 220).addBox(-1.8336F, -0.4099F, 0.0F, 3.6672F, 0.8198F, 0.0F, N), PartPose.offsetAndRotation(-7.8F, -35.3F, -27.2F, 2.6319F, 0.0F, 2.6779F));
        body_detail.addOrReplaceChild("r515", CubeListBuilder.create()
            .texOffs(59, 220).addBox(-1.8336F, -0.4099F, 0.0F, 3.6672F, 0.8198F, 0.0F, N), PartPose.offsetAndRotation(7.8F, -35.3F, -27.2F, 2.6319F, 0.0F, -2.6779F));
        body_detail.addOrReplaceChild("r516", CubeListBuilder.create()
            .texOffs(45, 219).addBox(-3.3217F, -0.2356F, 0.0F, 7.2248F, 0.4979F, 0.0F, N), PartPose.offsetAndRotation(-3.3F, -36.2F, -27.2F, 2.1357F, 0.0034F, 3.0531F));
        body_detail.addOrReplaceChild("r517", CubeListBuilder.create()
            .texOffs(36, 220).addBox(-3.9031F, -0.2356F, 0.0F, 7.2248F, 0.4979F, 0.0F, N), PartPose.offsetAndRotation(3.3F, -36.2F, -27.2F, 2.1357F, -0.0034F, -3.0531F));
        body_detail.addOrReplaceChild("r518", CubeListBuilder.create()
            .texOffs(262, 216).addBox(-3.5072F, -0.5F, -0.5F, 7.0144F, 1.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(12.05F, -27.5F, 0.375F, -1.5708F, -0.0642F, 1.5708F));
        body_detail.addOrReplaceChild("r519", CubeListBuilder.create()
            .texOffs(279, 216).addBox(-3.5072F, -0.5F, -0.5F, 7.0144F, 1.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-12.05F, -27.5F, 0.375F, -1.5708F, -0.0642F, 1.5708F));
        body_detail.addOrReplaceChild("r520", CubeListBuilder.create()
            .texOffs(311, 212).addBox(-10.5201F, -0.3F, -0.3F, 21.0402F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.97F, -41.5F, 0.4F, -1.5708F, 0.0571F, 1.547F));
        body_detail.addOrReplaceChild("r521", CubeListBuilder.create()
            .texOffs(355, 212).addBox(-10.5201F, -0.3F, -0.3F, 21.0402F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-11.97F, -41.5F, 0.4F, -1.5708F, 0.0571F, 1.5946F));
    }

    private static void body2(PartDefinition root) {
        PartDefinition body_detail = root.getChild("body").getChild("detail");
        body_detail.addOrReplaceChild("r522", CubeListBuilder.create()
            .texOffs(399, 212).addBox(-10.506F, -0.3F, -0.3F, 21.0119F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.97F, -41.5F, 23.75F, -1.5708F, -0.0238F, 1.547F));
        body_detail.addOrReplaceChild("r523", CubeListBuilder.create()
            .texOffs(443, 212).addBox(-10.506F, -0.3F, -0.3F, 21.0119F, 0.6F, 0.6F, NSWED), PartPose.offsetAndRotation(-11.97F, -41.5F, 23.75F, -1.5708F, -0.0238F, 1.5946F));
    }

    private static void trackRTop(PartDefinition root) {
        PartDefinition track_r_top = root.addOrReplaceChild("track_r_top", CubeListBuilder.create()
            .texOffs(228, 130).addBox(-5.6F, -7.35F, 22.75F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(-5.6F, -8.0F, 23.5F, 11.2F, 0.7F, 0.8F, NSWED)
            .texOffs(228, 130).addBox(-5.6F, -7.35F, 17.75F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(-5.6F, -8.0F, 18.5F, 11.2F, 0.7F, 0.8F, NSWED)
            .texOffs(228, 130).addBox(-5.6F, -7.35F, 12.75F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(-5.6F, -8.0F, 13.5F, 11.2F, 0.7F, 0.8F, NSWED)
            .texOffs(228, 130).addBox(-5.6F, -7.35F, 7.75F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(-5.6F, -8.0F, 8.5F, 11.2F, 0.7F, 0.8F, NSWED)
            .texOffs(228, 130).addBox(-5.6F, -7.35F, 2.75F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(-5.6F, -8.0F, 3.5F, 11.2F, 0.7F, 0.8F, NSWED)
            .texOffs(228, 130).addBox(-5.6F, -7.35F, -2.25F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(-5.6F, -8.0F, -1.5F, 11.2F, 0.7F, 0.8F, NSWED)
            .texOffs(228, 130).addBox(-5.6F, -7.35F, -7.25F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(-5.6F, -8.0F, -6.5F, 11.2F, 0.7F, 0.8F, NSWED)
            .texOffs(228, 130).addBox(-5.6F, -7.35F, -12.25F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(-5.6F, -8.0F, -11.5F, 11.2F, 0.7F, 0.8F, NSWED)
            .texOffs(228, 130).addBox(-5.6F, -7.35F, -17.25F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(-5.6F, -8.0F, -16.5F, 11.2F, 0.7F, 0.8F, NSWED)
            .texOffs(228, 130).addBox(-5.6F, -7.35F, -22.25F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(-5.6F, -8.0F, -21.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offset(-17.4F, 16.0F, 0.0F));
        track_r_top.addOrReplaceChild("r524", CubeListBuilder.create()
            .texOffs(64, 152).addBox(-19.7F, -26.9F, -14.55F, 4.6F, 3.8F, 0.85F, SWEDU)
            .texOffs(64, 152).addBox(-19.7F, -21.9F, -14.55F, 4.6F, 3.8F, 0.85F, SWEDU)
            .texOffs(64, 152).addBox(-19.7F, -16.9F, -14.55F, 4.6F, 3.8F, 0.85F, SWEDU)
            .texOffs(64, 152).addBox(-19.7F, -11.9F, -14.55F, 4.6F, 3.8F, 0.85F, SWEDU)
            .texOffs(64, 152).addBox(-19.7F, -6.9F, -14.55F, 4.6F, 3.8F, 0.85F, SWEDU)
            .texOffs(64, 152).addBox(-19.7F, -1.9F, -14.55F, 4.6F, 3.8F, 0.85F, SWEDU)
            .texOffs(64, 152).addBox(-19.7F, 3.1F, -14.55F, 4.6F, 3.8F, 0.85F, SWEDU)
            .texOffs(64, 152).addBox(-19.7F, 8.1F, -14.55F, 4.6F, 3.8F, 0.85F, SWEDU)
            .texOffs(64, 152).addBox(-19.7F, 13.1F, -14.55F, 4.6F, 3.8F, 0.85F, SWEDU)
            .texOffs(64, 152).addBox(-19.7F, 18.1F, -14.55F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(17.4F, 8.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
    }

    private static void trackRBottom(PartDefinition root) {
        PartDefinition track_r_bottom = root.addOrReplaceChild("track_r_bottom", CubeListBuilder.create(), PartPose.offset(-17.4F, 16.0F, 0.0F));
        track_r_bottom.addOrReplaceChild("r525", CubeListBuilder.create()
            .texOffs(228, 130).addBox(-23.0F, 0.65F, -27.25F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(-23.0F, 0.0F, -26.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(17.4F, 8.0F, -50.0F, -3.1416F, 0.0F, 0.0F));
        track_r_bottom.addOrReplaceChild("r526", CubeListBuilder.create()
            .texOffs(64, 152).addBox(-19.7F, 23.1F, 1.45F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(17.4F, 8.0F, -50.0F, 1.5708F, 0.0F, 0.0F));
        track_r_bottom.addOrReplaceChild("r527", CubeListBuilder.create()
            .texOffs(228, 130).addBox(-23.0F, 0.65F, -22.25F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(-23.0F, 0.0F, -21.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(17.4F, 8.0F, -40.0F, -3.1416F, 0.0F, 0.0F));
        track_r_bottom.addOrReplaceChild("r528", CubeListBuilder.create()
            .texOffs(64, 152).addBox(-19.7F, 18.1F, 1.45F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(17.4F, 8.0F, -40.0F, 1.5708F, 0.0F, 0.0F));
        track_r_bottom.addOrReplaceChild("r529", CubeListBuilder.create()
            .texOffs(228, 130).addBox(-23.0F, 0.65F, -17.25F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(-23.0F, 0.0F, -16.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(17.4F, 8.0F, -30.0F, -3.1416F, 0.0F, 0.0F));
        track_r_bottom.addOrReplaceChild("r530", CubeListBuilder.create()
            .texOffs(64, 152).addBox(-19.7F, 13.1F, 1.45F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(17.4F, 8.0F, -30.0F, 1.5708F, 0.0F, 0.0F));
        track_r_bottom.addOrReplaceChild("r531", CubeListBuilder.create()
            .texOffs(228, 130).addBox(-23.0F, 0.65F, -12.25F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(-23.0F, 0.0F, -11.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(17.4F, 8.0F, -20.0F, -3.1416F, 0.0F, 0.0F));
        track_r_bottom.addOrReplaceChild("r532", CubeListBuilder.create()
            .texOffs(64, 152).addBox(-19.7F, 8.1F, 1.45F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(17.4F, 8.0F, -20.0F, 1.5708F, 0.0F, 0.0F));
        track_r_bottom.addOrReplaceChild("r533", CubeListBuilder.create()
            .texOffs(228, 130).addBox(-23.0F, 0.65F, -7.25F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(-23.0F, 0.0F, -6.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(17.4F, 8.0F, -10.0F, -3.1416F, 0.0F, 0.0F));
        track_r_bottom.addOrReplaceChild("r534", CubeListBuilder.create()
            .texOffs(64, 152).addBox(-19.7F, 3.1F, 1.45F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(17.4F, 8.0F, -10.0F, 1.5708F, 0.0F, 0.0F));
        track_r_bottom.addOrReplaceChild("r535", CubeListBuilder.create()
            .texOffs(228, 130).addBox(-23.0F, 0.65F, -2.25F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(-23.0F, 0.0F, -1.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(17.4F, 8.0F, 0.0F, -3.1416F, 0.0F, 0.0F));
        track_r_bottom.addOrReplaceChild("r536", CubeListBuilder.create()
            .texOffs(64, 152).addBox(-19.7F, -1.9F, 1.45F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(17.4F, 8.0F, 0.0F, 1.5708F, 0.0F, 0.0F));
        track_r_bottom.addOrReplaceChild("r537", CubeListBuilder.create()
            .texOffs(228, 130).addBox(-23.0F, 0.65F, 2.75F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(-23.0F, 0.0F, 3.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(17.4F, 8.0F, 10.0F, -3.1416F, 0.0F, 0.0F));
        track_r_bottom.addOrReplaceChild("r538", CubeListBuilder.create()
            .texOffs(64, 152).addBox(-19.7F, -6.9F, 1.45F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(17.4F, 8.0F, 10.0F, 1.5708F, 0.0F, 0.0F));
        track_r_bottom.addOrReplaceChild("r539", CubeListBuilder.create()
            .texOffs(228, 130).addBox(-23.0F, 0.65F, 7.75F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(-23.0F, 0.0F, 8.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(17.4F, 8.0F, 20.0F, -3.1416F, 0.0F, 0.0F));
        track_r_bottom.addOrReplaceChild("r540", CubeListBuilder.create()
            .texOffs(64, 152).addBox(-19.7F, -11.9F, 1.45F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(17.4F, 8.0F, 20.0F, 1.5708F, 0.0F, 0.0F));
        track_r_bottom.addOrReplaceChild("r541", CubeListBuilder.create()
            .texOffs(228, 130).addBox(-23.0F, 0.65F, 12.75F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(-23.0F, 0.0F, 13.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(17.4F, 8.0F, 30.0F, -3.1416F, 0.0F, 0.0F));
        track_r_bottom.addOrReplaceChild("r542", CubeListBuilder.create()
            .texOffs(64, 152).addBox(-19.7F, -16.9F, 1.45F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(17.4F, 8.0F, 30.0F, 1.5708F, 0.0F, 0.0F));
        track_r_bottom.addOrReplaceChild("r543", CubeListBuilder.create()
            .texOffs(228, 130).addBox(-23.0F, 0.65F, 17.75F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(-23.0F, 0.0F, 18.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(17.4F, 8.0F, 40.0F, -3.1416F, 0.0F, 0.0F));
        track_r_bottom.addOrReplaceChild("r544", CubeListBuilder.create()
            .texOffs(64, 152).addBox(-19.7F, -21.9F, 1.45F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(17.4F, 8.0F, 40.0F, 1.5708F, 0.0F, 0.0F));
    }

    private static void trackRFront(PartDefinition root) {
        PartDefinition track_r_front = root.addOrReplaceChild("track_r_front", CubeListBuilder.create()
            .texOffs(228, 130).addBox(-5.6F, -7.35F, -2.25F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(-5.6F, -8.0F, -1.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offset(-17.4F, 16.0F, -25.0F));
        track_r_front.addOrReplaceChild("r545", CubeListBuilder.create()
            .texOffs(64, 152).addBox(-19.7F, 23.1F, -14.55F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(17.4F, 8.0F, 25.0F, -1.5708F, 0.0F, 0.0F));
        track_r_front.addOrReplaceChild("r546", CubeListBuilder.create()
            .texOffs(228, 130).addBox(-23.0F, -15.35F, -27.25F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(-23.0F, -16.0F, -26.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(17.4F, -8.2225F, 24.9277F, 0.6283F, 0.0F, 0.0F));
        track_r_front.addOrReplaceChild("r547", CubeListBuilder.create()
            .texOffs(64, 152).addBox(-19.7F, 23.1F, -14.55F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(17.4F, -8.2225F, 24.9277F, -0.9425F, 0.0F, 0.0F));
        track_r_front.addOrReplaceChild("r548", CubeListBuilder.create()
            .texOffs(228, 130).addBox(-23.0F, -15.35F, -27.25F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(-23.0F, -16.0F, -26.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(17.4F, -21.3043F, 15.3339F, 1.2566F, 0.0F, 0.0F));
        track_r_front.addOrReplaceChild("r549", CubeListBuilder.create()
            .texOffs(64, 152).addBox(-19.7F, 23.1F, -14.55F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(17.4F, -21.3043F, 15.3339F, -0.3142F, 0.0F, 0.0F));
        track_r_front.addOrReplaceChild("r550", CubeListBuilder.create()
            .texOffs(228, 130).addBox(-23.0F, -15.35F, -27.25F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(-23.0F, -16.0F, -26.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(17.4F, -26.2485F, -0.117F, 1.885F, 0.0F, 0.0F));
        track_r_front.addOrReplaceChild("r551", CubeListBuilder.create()
            .texOffs(64, 152).addBox(-19.7F, 23.1F, -14.55F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(17.4F, -26.2485F, -0.117F, 0.3142F, 0.0F, 0.0F));
        track_r_front.addOrReplaceChild("r552", CubeListBuilder.create()
            .texOffs(228, 130).addBox(-23.0F, -15.35F, -27.25F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(-23.0F, -16.0F, -26.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(17.4F, -21.1668F, -15.5231F, 2.5133F, 0.0F, 0.0F));
        track_r_front.addOrReplaceChild("r553", CubeListBuilder.create()
            .texOffs(64, 152).addBox(-19.7F, 23.1F, -14.55F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(17.4F, -21.1668F, -15.5231F, 0.9425F, 0.0F, 0.0F));
    }

    private static void trackRBack(PartDefinition root) {
        PartDefinition track_r_back = root.addOrReplaceChild("track_r_back", CubeListBuilder.create(), PartPose.offset(-17.4F, 16.0F, 25.0F));
        track_r_back.addOrReplaceChild("r554", CubeListBuilder.create()
            .texOffs(228, 130).addBox(-23.0F, -15.35F, 22.75F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(-23.0F, -16.0F, 23.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(17.4F, -8.0F, 25.0F, -3.1416F, 0.0F, 0.0F));
        track_r_back.addOrReplaceChild("r555", CubeListBuilder.create()
            .texOffs(64, 152).addBox(-19.7F, -26.9F, -14.55F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(17.4F, -8.0F, 25.0F, 1.5708F, 0.0F, 0.0F));
        track_r_back.addOrReplaceChild("r556", CubeListBuilder.create()
            .texOffs(228, 130).addBox(-23.0F, -15.35F, 22.75F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(-23.0F, -16.0F, 23.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(17.4F, -21.1668F, 15.5231F, -2.5133F, 0.0F, 0.0F));
        track_r_back.addOrReplaceChild("r557", CubeListBuilder.create()
            .texOffs(64, 152).addBox(-19.7F, -26.9F, -14.55F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(17.4F, -21.1668F, 15.5231F, 2.1991F, 0.0F, 0.0F));
        track_r_back.addOrReplaceChild("r558", CubeListBuilder.create()
            .texOffs(228, 130).addBox(-23.0F, -15.35F, 22.75F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(-23.0F, -16.0F, 23.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(17.4F, -26.2485F, 0.117F, -1.885F, 0.0F, 0.0F));
        track_r_back.addOrReplaceChild("r559", CubeListBuilder.create()
            .texOffs(64, 152).addBox(-19.7F, -26.9F, -14.55F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(17.4F, -26.2485F, 0.117F, 2.8274F, 0.0F, 0.0F));
        track_r_back.addOrReplaceChild("r560", CubeListBuilder.create()
            .texOffs(228, 130).addBox(-23.0F, -15.35F, 22.75F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(-23.0F, -16.0F, 23.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(17.4F, -21.3043F, -15.3339F, -1.2566F, 0.0F, 0.0F));
        track_r_back.addOrReplaceChild("r561", CubeListBuilder.create()
            .texOffs(64, 152).addBox(-19.7F, -26.9F, -14.55F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(17.4F, -21.3043F, -15.3339F, -2.8274F, 0.0F, 0.0F));
        track_r_back.addOrReplaceChild("r562", CubeListBuilder.create()
            .texOffs(228, 130).addBox(-23.0F, -15.35F, 22.75F, 11.2F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(126, 216).addBox(-23.0F, -16.0F, 23.5F, 11.2F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(17.4F, -8.2225F, -24.9277F, -0.6283F, 0.0F, 0.0F));
        track_r_back.addOrReplaceChild("r563", CubeListBuilder.create()
            .texOffs(64, 152).addBox(-19.7F, -26.9F, -14.55F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(17.4F, -8.2225F, -24.9277F, -2.1991F, 0.0F, 0.0F));
    }

    private static void wheelFr(PartDefinition root) {
        PartDefinition wheel_fr = root.addOrReplaceChild("wheel_fr", CubeListBuilder.create(), PartPose.offset(-17.4F, 16.0F, -25.0F));
        wheel_fr.addOrReplaceChild("r564", CubeListBuilder.create()
            .texOffs(320, 102).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.9172F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r565", CubeListBuilder.create()
            .texOffs(341, 102).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.4684F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r566", CubeListBuilder.create()
            .texOffs(362, 102).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.0196F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r567", CubeListBuilder.create()
            .texOffs(383, 102).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r568", CubeListBuilder.create()
            .texOffs(404, 102).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.122F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r569", CubeListBuilder.create()
            .texOffs(425, 102).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.6732F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r570", CubeListBuilder.create()
            .texOffs(446, 102).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.2244F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r571", CubeListBuilder.create()
            .texOffs(467, 102).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.2244F, 0.0F, -3.1416F));
        wheel_fr.addOrReplaceChild("r572", CubeListBuilder.create()
            .texOffs(488, 102).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6732F, 0.0F, -3.1416F));
        wheel_fr.addOrReplaceChild("r573", CubeListBuilder.create()
            .texOffs(0, 103).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.122F, 0.0F, -3.1416F));
        wheel_fr.addOrReplaceChild("r574", CubeListBuilder.create()
            .texOffs(21, 103).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, -3.1416F));
        wheel_fr.addOrReplaceChild("r575", CubeListBuilder.create()
            .texOffs(42, 103).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.0196F, 0.0F, -3.1416F));
        wheel_fr.addOrReplaceChild("r576", CubeListBuilder.create()
            .texOffs(63, 103).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.4684F, 0.0F, -3.1416F));
        wheel_fr.addOrReplaceChild("r577", CubeListBuilder.create()
            .texOffs(84, 103).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.9172F, 0.0F, -3.1416F));
        wheel_fr.addOrReplaceChild("r578", CubeListBuilder.create()
            .texOffs(212, 54).addBox(-5.75F, -5.75F, 0.0F, 11.5F, 11.5F, 0.0F, N), PartPose.offsetAndRotation(3.8F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r579", CubeListBuilder.create()
            .texOffs(235, 54).addBox(-5.75F, -5.75F, 0.0F, 11.5F, 11.5F, 0.0F, N), PartPose.offsetAndRotation(-3.8F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r580", CubeListBuilder.create()
            .texOffs(304, 65).addBox(-5.5F, -5.5F, 0.0F, 11.0F, 11.0F, 0.0F, N), PartPose.offsetAndRotation(3.85F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r581", CubeListBuilder.create()
            .texOffs(326, 65).addBox(-5.5F, -5.5F, 0.0F, 11.0F, 11.0F, 0.0F, N), PartPose.offsetAndRotation(-3.85F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
    }

    private static void wheelRr(PartDefinition root) {
        PartDefinition wheel_rr = root.addOrReplaceChild("wheel_rr", CubeListBuilder.create()
            .texOffs(280, 201).addBox(-1.3F, -6.5F, -0.75F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offset(-17.4F, 16.0F, 25.0F));
        wheel_rr.addOrReplaceChild("r582", CubeListBuilder.create()
            .texOffs(105, 103).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.9172F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r583", CubeListBuilder.create()
            .texOffs(126, 103).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.4684F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r584", CubeListBuilder.create()
            .texOffs(168, 103).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.0196F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r585", CubeListBuilder.create()
            .texOffs(189, 103).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r586", CubeListBuilder.create()
            .texOffs(210, 103).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.122F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r587", CubeListBuilder.create()
            .texOffs(231, 103).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.6732F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r588", CubeListBuilder.create()
            .texOffs(252, 103).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.2244F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r589", CubeListBuilder.create()
            .texOffs(273, 103).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.2244F, 0.0F, -3.1416F));
        wheel_rr.addOrReplaceChild("r590", CubeListBuilder.create()
            .texOffs(147, 110).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6732F, 0.0F, -3.1416F));
        wheel_rr.addOrReplaceChild("r591", CubeListBuilder.create()
            .texOffs(294, 110).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.122F, 0.0F, -3.1416F));
        wheel_rr.addOrReplaceChild("r592", CubeListBuilder.create()
            .texOffs(315, 110).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, -3.1416F));
        wheel_rr.addOrReplaceChild("r593", CubeListBuilder.create()
            .texOffs(336, 110).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.0196F, 0.0F, -3.1416F));
        wheel_rr.addOrReplaceChild("r594", CubeListBuilder.create()
            .texOffs(357, 110).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.4684F, 0.0F, -3.1416F));
        wheel_rr.addOrReplaceChild("r595", CubeListBuilder.create()
            .texOffs(378, 110).addBox(-3.8F, -5.4F, -1.2325F, 7.6F, 5.4F, 2.465F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.9172F, 0.0F, -3.1416F));
        wheel_rr.addOrReplaceChild("r596", CubeListBuilder.create()
            .texOffs(258, 54).addBox(-5.75F, -5.75F, 0.0F, 11.5F, 11.5F, 0.0F, N), PartPose.offsetAndRotation(3.8F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r597", CubeListBuilder.create()
            .texOffs(281, 54).addBox(-5.75F, -5.75F, 0.0F, 11.5F, 11.5F, 0.0F, N), PartPose.offsetAndRotation(-3.8F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r598", CubeListBuilder.create()
            .texOffs(348, 65).addBox(-5.5F, -5.5F, 0.0F, 11.0F, 11.0F, 0.0F, N), PartPose.offsetAndRotation(3.85F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r599", CubeListBuilder.create()
            .texOffs(370, 65).addBox(-5.5F, -5.5F, 0.0F, 11.0F, 11.0F, 0.0F, N), PartPose.offsetAndRotation(-3.85F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r600", CubeListBuilder.create()
            .texOffs(280, 201).addBox(-18.7F, -14.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(17.4F, -5.5718F, -25.6506F, -0.5236F, 0.0F, 0.0F));
        wheel_rr.addOrReplaceChild("r601", CubeListBuilder.create()
            .texOffs(280, 201).addBox(-18.7F, -14.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(17.4F, -17.6506F, -19.4282F, -1.0472F, 0.0F, 0.0F));
        wheel_rr.addOrReplaceChild("r602", CubeListBuilder.create()
            .texOffs(280, 201).addBox(-18.7F, -14.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(17.4F, -25.0F, -8.0F, -1.5708F, 0.0F, 0.0F));
        wheel_rr.addOrReplaceChild("r603", CubeListBuilder.create()
            .texOffs(280, 201).addBox(-18.7F, -14.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(17.4F, -25.6506F, 5.5718F, -2.0944F, 0.0F, 0.0F));
        wheel_rr.addOrReplaceChild("r604", CubeListBuilder.create()
            .texOffs(280, 201).addBox(-18.7F, -14.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(17.4F, -19.4282F, 17.6506F, -2.618F, 0.0F, 0.0F));
        wheel_rr.addOrReplaceChild("r605", CubeListBuilder.create()
            .texOffs(280, 201).addBox(-18.7F, -14.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(17.4F, -8.0F, 25.0F, -3.1416F, 0.0F, 0.0F));
        wheel_rr.addOrReplaceChild("r606", CubeListBuilder.create()
            .texOffs(280, 201).addBox(-18.7F, -14.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(17.4F, 5.5718F, 25.6506F, 2.618F, 0.0F, 0.0F));
        wheel_rr.addOrReplaceChild("r607", CubeListBuilder.create()
            .texOffs(280, 201).addBox(-18.7F, -14.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(17.4F, 17.6506F, 19.4282F, 2.0944F, 0.0F, 0.0F));
        wheel_rr.addOrReplaceChild("r608", CubeListBuilder.create()
            .texOffs(280, 201).addBox(-18.7F, -14.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(17.4F, 25.0F, 8.0F, 1.5708F, 0.0F, 0.0F));
        wheel_rr.addOrReplaceChild("r609", CubeListBuilder.create()
            .texOffs(280, 201).addBox(-18.7F, -14.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(17.4F, 25.6506F, -5.5718F, 1.0472F, 0.0F, 0.0F));
        wheel_rr.addOrReplaceChild("r610", CubeListBuilder.create()
            .texOffs(280, 201).addBox(-18.7F, -14.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(17.4F, 19.4282F, -17.6506F, 0.5236F, 0.0F, 0.0F));
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create()
            .texOffs(222, 184).addBox(10.4F, -37.8F, -31.7F, 4.0F, 2.94F, 0.9F, NWEDU)
            .texOffs(232, 184).addBox(-14.4F, -37.8F, -31.7F, 4.0F, 2.94F, 0.9F, NWEDU)
            .texOffs(80, 201).addBox(8.4F, -32.0F, 31.4F, 3.6F, 1.8F, 0.9F, SWEDU)
            .texOffs(100, 201).addBox(-12.0F, -32.0F, 31.4F, 3.6F, 1.8F, 0.9F, SWEDU)
            .texOffs(305, 201).addBox(8.5F, -56.1F, -0.65F, 3.0F, 2.2F, 0.7F, NWEDU)
            .texOffs(313, 201).addBox(8.5F, -56.1F, 23.95F, 3.0F, 2.2F, 0.7F, SWEDU)
            .texOffs(321, 201).addBox(-11.5F, -56.1F, -0.65F, 3.0F, 2.2F, 0.7F, NWEDU)
            .texOffs(329, 201).addBox(-11.5F, -56.1F, 23.95F, 3.0F, 2.2F, 0.7F, SWEDU)
            .texOffs(126, 181).addBox(-4.2F, -34.8F, 2.4F, 8.4F, 3.4F, 0.6F, SWED), PartPose.offset(0.0F, 24.0F, 0.0F));
        lights.addOrReplaceChild("r611", CubeListBuilder.create()
            .texOffs(502, 184).addBox(-11.3F, -40.3F, 1.6F, 3.8F, 3.0F, 0.4F, SWEDU), PartPose.offsetAndRotation(1.9717F, -0.5196F, 2.9646F, 0.2094F, 0.4887F, 0.0F));
    }

    private static void signalL(PartDefinition root) {
        root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(424, 200).addBox(10.27F, -34.79F, -31.83F, 4.26F, 1.32F, 1.16F, CubeDeformation.NONE)
            .texOffs(200, 184).addBox(8.27F, -30.13F, 31.27F, 3.86F, 2.26F, 1.16F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void signalR(PartDefinition root) {
        root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(435, 200).addBox(-14.53F, -34.79F, -31.83F, 4.26F, 1.32F, 1.16F, CubeDeformation.NONE)
            .texOffs(211, 184).addBox(-12.13F, -30.13F, 31.27F, 3.86F, 2.26F, 1.16F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void beaconA(PartDefinition root) {
        PartDefinition beacon_a = root.addOrReplaceChild("beacon_a", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        beacon_a.addOrReplaceChild("r612", CubeListBuilder.create()
            .texOffs(337, 201).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(9.4F, -56.45F, 19.0F, -1.1781F, 0.0F, 1.5708F));
        beacon_a.addOrReplaceChild("r613", CubeListBuilder.create()
            .texOffs(345, 201).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(9.4F, -56.45F, 19.0F, -0.3927F, 0.0F, 1.5708F));
        beacon_a.addOrReplaceChild("r614", CubeListBuilder.create()
            .texOffs(353, 201).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(9.4F, -56.45F, 19.0F, 0.3927F, 0.0F, 1.5708F));
        beacon_a.addOrReplaceChild("r615", CubeListBuilder.create()
            .texOffs(361, 201).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(9.4F, -56.45F, 19.0F, 1.1781F, 0.0F, 1.5708F));
        beacon_a.addOrReplaceChild("r616", CubeListBuilder.create()
            .texOffs(369, 201).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(9.4F, -56.45F, 19.0F, 1.9635F, 0.0F, 1.5708F));
        beacon_a.addOrReplaceChild("r617", CubeListBuilder.create()
            .texOffs(377, 201).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(9.4F, -56.45F, 19.0F, 2.7489F, 0.0F, 1.5708F));
        beacon_a.addOrReplaceChild("r618", CubeListBuilder.create()
            .texOffs(385, 201).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(9.4F, -56.45F, 19.0F, -2.7489F, 0.0F, 1.5708F));
        beacon_a.addOrReplaceChild("r619", CubeListBuilder.create()
            .texOffs(393, 201).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(9.4F, -56.45F, 19.0F, -1.9635F, 0.0F, 1.5708F));
        beacon_a.addOrReplaceChild("r620", CubeListBuilder.create()
            .texOffs(6, 204).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(9.4F, -55.1F, 19.0F, 1.5708F, 0.0F, 0.0F));
        beacon_a.addOrReplaceChild("r621", CubeListBuilder.create()
            .texOffs(12, 204).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(9.4F, -57.8F, 19.0F, -1.5708F, 0.0F, 0.0F));
    }

    private static void beaconB(PartDefinition root) {
        PartDefinition beacon_b = root.addOrReplaceChild("beacon_b", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        beacon_b.addOrReplaceChild("r622", CubeListBuilder.create()
            .texOffs(401, 201).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-9.4F, -56.45F, 19.0F, -1.1781F, 0.0F, 1.5708F));
        beacon_b.addOrReplaceChild("r623", CubeListBuilder.create()
            .texOffs(409, 203).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-9.4F, -56.45F, 19.0F, -0.3927F, 0.0F, 1.5708F));
        beacon_b.addOrReplaceChild("r624", CubeListBuilder.create()
            .texOffs(417, 203).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-9.4F, -56.45F, 19.0F, 0.3927F, 0.0F, 1.5708F));
        beacon_b.addOrReplaceChild("r625", CubeListBuilder.create()
            .texOffs(425, 203).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-9.4F, -56.45F, 19.0F, 1.1781F, 0.0F, 1.5708F));
        beacon_b.addOrReplaceChild("r626", CubeListBuilder.create()
            .texOffs(433, 203).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-9.4F, -56.45F, 19.0F, 1.9635F, 0.0F, 1.5708F));
        beacon_b.addOrReplaceChild("r627", CubeListBuilder.create()
            .texOffs(441, 203).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-9.4F, -56.45F, 19.0F, 2.7489F, 0.0F, 1.5708F));
        beacon_b.addOrReplaceChild("r628", CubeListBuilder.create()
            .texOffs(449, 203).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-9.4F, -56.45F, 19.0F, -2.7489F, 0.0F, 1.5708F));
        beacon_b.addOrReplaceChild("r629", CubeListBuilder.create()
            .texOffs(457, 203).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-9.4F, -56.45F, 19.0F, -1.9635F, 0.0F, 1.5708F));
        beacon_b.addOrReplaceChild("r630", CubeListBuilder.create()
            .texOffs(18, 204).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-9.4F, -55.1F, 19.0F, 1.5708F, 0.0F, 0.0F));
        beacon_b.addOrReplaceChild("r631", CubeListBuilder.create()
            .texOffs(24, 204).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-9.4F, -57.8F, 19.0F, -1.5708F, 0.0F, 0.0F));
    }

    private static void blade(PartDefinition root) {
        PartDefinition blade = root.addOrReplaceChild("blade", CubeListBuilder.create()
            .texOffs(469, 146).addBox(16.0F, 7.6F, -47.2F, 15.9F, 2.4F, 2.2F, NSEDU)
            .texOffs(0, 147).addBox(0.0F, 7.6F, -47.2F, 16.0F, 2.4F, 2.2F, NSDU)
            .texOffs(37, 147).addBox(-16.0F, 7.6F, -47.2F, 16.0F, 2.4F, 2.2F, NSDU)
            .texOffs(74, 147).addBox(-31.9F, 7.6F, -47.2F, 15.9F, 2.4F, 2.2F, NSWDU)
            .texOffs(412, 117).addBox(28.6F, 5.2F, -47.8F, 3.2F, 4.8F, 1.8F, CubeDeformation.NONE)
            .texOffs(422, 117).addBox(-31.8F, 5.2F, -47.8F, 3.2F, 4.8F, 1.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 14.0F, 2.0F, -0.2884F, 0.0F, 0.0F));
        blade.addOrReplaceChild("r632", CubeListBuilder.create()
            .texOffs(161, 151).addBox(-3.0F, -2.6F, -0.8448F, 6.0F, 2.6F, 1.6896F, D), PartPose.offsetAndRotation(25.0F, 0.0F, 0.0F, -2.8274F, 0.0F, 3.1416F));
        blade.addOrReplaceChild("r633", CubeListBuilder.create()
            .texOffs(177, 151).addBox(-3.0F, -2.6F, -0.8448F, 6.0F, 2.6F, 1.6896F, D), PartPose.offsetAndRotation(25.0F, 0.0F, 0.0F, -2.1991F, 0.0F, 3.1416F));
        blade.addOrReplaceChild("r634", CubeListBuilder.create()
            .texOffs(193, 151).addBox(-3.0F, -2.6F, -0.8448F, 6.0F, 2.6F, 1.6896F, D), PartPose.offsetAndRotation(25.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 3.1416F));
        blade.addOrReplaceChild("r635", CubeListBuilder.create()
            .texOffs(209, 151).addBox(-3.0F, -2.6F, -0.8448F, 6.0F, 2.6F, 1.6896F, D), PartPose.offsetAndRotation(25.0F, 0.0F, 0.0F, -0.9425F, 0.0F, 3.1416F));
        blade.addOrReplaceChild("r636", CubeListBuilder.create()
            .texOffs(225, 151).addBox(-3.0F, -2.6F, -0.8448F, 6.0F, 2.6F, 1.6896F, D), PartPose.offsetAndRotation(25.0F, 0.0F, 0.0F, -0.3142F, 0.0F, 3.1416F));
        blade.addOrReplaceChild("r637", CubeListBuilder.create()
            .texOffs(241, 151).addBox(-3.0F, -2.6F, -0.8448F, 6.0F, 2.6F, 1.6896F, D), PartPose.offsetAndRotation(25.0F, 0.0F, 0.0F, 0.3142F, 0.0F, -3.1416F));
        blade.addOrReplaceChild("r638", CubeListBuilder.create()
            .texOffs(257, 151).addBox(-3.0F, -2.6F, -0.8448F, 6.0F, 2.6F, 1.6896F, D), PartPose.offsetAndRotation(25.0F, 0.0F, 0.0F, 0.9425F, 0.0F, -3.1416F));
        blade.addOrReplaceChild("r639", CubeListBuilder.create()
            .texOffs(273, 151).addBox(-3.0F, -2.6F, -0.8448F, 6.0F, 2.6F, 1.6896F, D), PartPose.offsetAndRotation(25.0F, 0.0F, 0.0F, 1.5708F, 0.0F, -3.1416F));
        blade.addOrReplaceChild("r640", CubeListBuilder.create()
            .texOffs(289, 151).addBox(-3.0F, -2.6F, -0.8448F, 6.0F, 2.6F, 1.6896F, D), PartPose.offsetAndRotation(25.0F, 0.0F, 0.0F, 2.1991F, 0.0F, -3.1416F));
        blade.addOrReplaceChild("r641", CubeListBuilder.create()
            .texOffs(305, 151).addBox(-3.0F, -2.6F, -0.8448F, 6.0F, 2.6F, 1.6896F, D), PartPose.offsetAndRotation(25.0F, 0.0F, 0.0F, 2.8274F, 0.0F, -3.1416F));
        blade.addOrReplaceChild("r642", CubeListBuilder.create()
            .texOffs(46, 136).addBox(-2.75F, -2.75F, 0.0F, 5.5F, 5.5F, 0.0F, N), PartPose.offsetAndRotation(22.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        blade.addOrReplaceChild("r643", CubeListBuilder.create()
            .texOffs(57, 136).addBox(-2.75F, -2.75F, 0.0F, 5.5F, 5.5F, 0.0F, N), PartPose.offsetAndRotation(28.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        blade.addOrReplaceChild("r644", CubeListBuilder.create()
            .texOffs(353, 136).addBox(-10.096F, -1.1F, -1.1F, 20.1921F, 2.2F, 2.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(25.7F, -6.2F, -33.7F, -1.5708F, -1.2898F, 1.5708F));
        blade.addOrReplaceChild("r645", CubeListBuilder.create()
            .texOffs(260, 130).addBox(-6.2362F, -1.5F, -1.5F, 12.4724F, 3.0F, 3.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(25.7F, -5.1F, -30.0F, -1.5708F, -1.2947F, 1.5708F));
        blade.addOrReplaceChild("r646", CubeListBuilder.create()
            .texOffs(321, 151).addBox(-3.0F, -2.6F, -0.8448F, 6.0F, 2.6F, 1.6896F, D), PartPose.offsetAndRotation(-25.0F, 0.0F, 0.0F, -2.8274F, 0.0F, 3.1416F));
        blade.addOrReplaceChild("r647", CubeListBuilder.create()
            .texOffs(337, 151).addBox(-3.0F, -2.6F, -0.8448F, 6.0F, 2.6F, 1.6896F, D), PartPose.offsetAndRotation(-25.0F, 0.0F, 0.0F, -2.1991F, 0.0F, 3.1416F));
        blade.addOrReplaceChild("r648", CubeListBuilder.create()
            .texOffs(353, 151).addBox(-3.0F, -2.6F, -0.8448F, 6.0F, 2.6F, 1.6896F, D), PartPose.offsetAndRotation(-25.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 3.1416F));
        blade.addOrReplaceChild("r649", CubeListBuilder.create()
            .texOffs(369, 151).addBox(-3.0F, -2.6F, -0.8448F, 6.0F, 2.6F, 1.6896F, D), PartPose.offsetAndRotation(-25.0F, 0.0F, 0.0F, -0.9425F, 0.0F, 3.1416F));
        blade.addOrReplaceChild("r650", CubeListBuilder.create()
            .texOffs(385, 151).addBox(-3.0F, -2.6F, -0.8448F, 6.0F, 2.6F, 1.6896F, D), PartPose.offsetAndRotation(-25.0F, 0.0F, 0.0F, -0.3142F, 0.0F, 3.1416F));
        blade.addOrReplaceChild("r651", CubeListBuilder.create()
            .texOffs(401, 151).addBox(-3.0F, -2.6F, -0.8448F, 6.0F, 2.6F, 1.6896F, D), PartPose.offsetAndRotation(-25.0F, 0.0F, 0.0F, 0.3142F, 0.0F, -3.1416F));
        blade.addOrReplaceChild("r652", CubeListBuilder.create()
            .texOffs(417, 151).addBox(-3.0F, -2.6F, -0.8448F, 6.0F, 2.6F, 1.6896F, D), PartPose.offsetAndRotation(-25.0F, 0.0F, 0.0F, 0.9425F, 0.0F, -3.1416F));
        blade.addOrReplaceChild("r653", CubeListBuilder.create()
            .texOffs(433, 151).addBox(-3.0F, -2.6F, -0.8448F, 6.0F, 2.6F, 1.6896F, D), PartPose.offsetAndRotation(-25.0F, 0.0F, 0.0F, 1.5708F, 0.0F, -3.1416F));
        blade.addOrReplaceChild("r654", CubeListBuilder.create()
            .texOffs(449, 151).addBox(-3.0F, -2.6F, -0.8448F, 6.0F, 2.6F, 1.6896F, D), PartPose.offsetAndRotation(-25.0F, 0.0F, 0.0F, 2.1991F, 0.0F, -3.1416F));
        blade.addOrReplaceChild("r655", CubeListBuilder.create()
            .texOffs(465, 151).addBox(-3.0F, -2.6F, -0.8448F, 6.0F, 2.6F, 1.6896F, D), PartPose.offsetAndRotation(-25.0F, 0.0F, 0.0F, 2.8274F, 0.0F, -3.1416F));
        blade.addOrReplaceChild("r656", CubeListBuilder.create()
            .texOffs(68, 136).addBox(-2.75F, -2.75F, 0.0F, 5.5F, 5.5F, 0.0F, N), PartPose.offsetAndRotation(-22.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        blade.addOrReplaceChild("r657", CubeListBuilder.create()
            .texOffs(79, 136).addBox(-2.75F, -2.75F, 0.0F, 5.5F, 5.5F, 0.0F, N), PartPose.offsetAndRotation(-28.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        blade.addOrReplaceChild("r658", CubeListBuilder.create()
            .texOffs(309, 141).addBox(-10.096F, -1.1F, -1.1F, 20.1921F, 2.2F, 2.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(-25.7F, -6.2F, -33.7F, -1.5708F, -1.2898F, 1.5708F));
        blade.addOrReplaceChild("r659", CubeListBuilder.create()
            .texOffs(291, 130).addBox(-6.2362F, -1.5F, -1.5F, 12.4724F, 3.0F, 3.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-25.7F, -5.1F, -30.0F, -1.5708F, -1.2947F, 1.5708F));
        PartDefinition blade_detail = blade.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(489, 218).addBox(28.1F, 8.3F, -47.45F, 1.0F, 0.9F, 0.35F, NWDU)
            .texOffs(492, 218).addBox(22.9F, 8.3F, -47.45F, 1.0F, 0.9F, 0.35F, NWEDU)
            .texOffs(495, 218).addBox(17.7F, 8.3F, -47.45F, 1.0F, 0.9F, 0.35F, NWEDU)
            .texOffs(498, 218).addBox(12.5F, 8.3F, -47.45F, 1.0F, 0.9F, 0.35F, NWEDU)
            .texOffs(501, 218).addBox(7.3F, 8.3F, -47.45F, 1.0F, 0.9F, 0.35F, NWEDU)
            .texOffs(504, 218).addBox(2.1F, 8.3F, -47.45F, 1.0F, 0.9F, 0.35F, NWEDU)
            .texOffs(507, 218).addBox(-3.1F, 8.3F, -47.45F, 1.0F, 0.9F, 0.35F, NWEDU)
            .texOffs(0, 219).addBox(-8.3F, 8.3F, -47.45F, 1.0F, 0.9F, 0.35F, NWEDU)
            .texOffs(3, 219).addBox(-13.5F, 8.3F, -47.45F, 1.0F, 0.9F, 0.35F, NWEDU)
            .texOffs(6, 219).addBox(-18.7F, 8.3F, -47.45F, 1.0F, 0.9F, 0.35F, NWEDU)
            .texOffs(9, 219).addBox(-23.9F, 8.3F, -47.45F, 1.0F, 0.9F, 0.35F, NWEDU)
            .texOffs(12, 219).addBox(-29.1F, 8.3F, -47.45F, 1.0F, 0.9F, 0.35F, NEDU), PartPose.ZERO);
        blade_detail.addOrReplaceChild("r660", CubeListBuilder.create()
            .texOffs(183, 218).addBox(-2.5379F, -0.6037F, 0.0F, 5.0759F, 1.2075F, 0.0F, N), PartPose.offsetAndRotation(31.6F, 8.0F, -44.925F, 1.5708F, -0.4636F, -1.5708F));
        blade_detail.addOrReplaceChild("r661", CubeListBuilder.create()
            .texOffs(194, 218).addBox(-2.6819F, -0.6619F, 0.0F, 5.3638F, 1.3238F, 0.0F, N), PartPose.offsetAndRotation(31.6F, 3.5F, -43.425F, 1.5708F, -0.1974F, -1.5708F));
        blade_detail.addOrReplaceChild("r662", CubeListBuilder.create()
            .texOffs(205, 218).addBox(-2.529F, -0.6745F, 0.0F, 5.058F, 1.3489F, 0.0F, N), PartPose.offsetAndRotation(31.6F, -1.5F, -43.025F, -1.5708F, -0.04F, 1.5708F));
        blade_detail.addOrReplaceChild("r663", CubeListBuilder.create()
            .texOffs(216, 218).addBox(-2.6569F, -0.6375F, 0.0F, 5.3138F, 1.2751F, 0.0F, N), PartPose.offsetAndRotation(31.6F, -6.3F, -43.925F, -1.5708F, -0.3347F, 1.5708F));
        blade_detail.addOrReplaceChild("r664", CubeListBuilder.create()
            .texOffs(391, 218).addBox(-1.8166F, -0.5616F, 0.0F, 3.6333F, 1.1233F, 0.0F, N), PartPose.offsetAndRotation(31.6F, -9.8F, -45.525F, -1.5708F, -0.588F, 1.5708F));
        blade_detail.addOrReplaceChild("r665", CubeListBuilder.create()
            .texOffs(227, 218).addBox(-2.5379F, -0.6037F, 0.0F, 5.0759F, 1.2075F, 0.0F, N), PartPose.offsetAndRotation(-31.6F, 8.0F, -44.925F, 1.5708F, 0.4636F, 1.5708F));
        blade_detail.addOrReplaceChild("r666", CubeListBuilder.create()
            .texOffs(238, 218).addBox(-2.6819F, -0.6619F, 0.0F, 5.3638F, 1.3238F, 0.0F, N), PartPose.offsetAndRotation(-31.6F, 3.5F, -43.425F, 1.5708F, 0.1974F, 1.5708F));
        blade_detail.addOrReplaceChild("r667", CubeListBuilder.create()
            .texOffs(249, 218).addBox(-2.529F, -0.6745F, 0.0F, 5.058F, 1.3489F, 0.0F, N), PartPose.offsetAndRotation(-31.6F, -1.5F, -43.025F, -1.5708F, 0.04F, -1.5708F));
        blade_detail.addOrReplaceChild("r668", CubeListBuilder.create()
            .texOffs(260, 218).addBox(-2.6569F, -0.6375F, 0.0F, 5.3138F, 1.2751F, 0.0F, N), PartPose.offsetAndRotation(-31.6F, -6.3F, -43.925F, -1.5708F, 0.3347F, -1.5708F));
        blade_detail.addOrReplaceChild("r669", CubeListBuilder.create()
            .texOffs(399, 218).addBox(-1.8166F, -0.5616F, 0.0F, 3.6333F, 1.1233F, 0.0F, N), PartPose.offsetAndRotation(-31.6F, -9.8F, -45.525F, -1.5708F, 0.588F, -1.5708F));
    }

    private static void bladePaint(PartDefinition root) {
        PartDefinition blade_paint = root.addOrReplaceChild("blade_paint", CubeListBuilder.create()
            .texOffs(120, 165).addBox(15.75F, -11.8F, -47.2F, 15.85F, 1.6F, 1.6F, NSEDU)
            .texOffs(155, 165).addBox(0.0F, -11.8F, -47.2F, 15.75F, 1.6F, 1.6F, NSDU)
            .texOffs(190, 168).addBox(-15.75F, -11.8F, -47.2F, 15.75F, 1.6F, 1.6F, NSDU)
            .texOffs(225, 168).addBox(-31.6F, -11.8F, -47.2F, 15.85F, 1.6F, 1.6F, NSWDU)
            .texOffs(258, 124).addBox(15.25F, 5.5F, -43.4F, 15.35F, 2.2F, 3.4F, NSEDU)
            .texOffs(296, 124).addBox(0.0F, 5.5F, -43.4F, 15.25F, 2.2F, 3.4F, NSDU)
            .texOffs(334, 124).addBox(-15.25F, 5.5F, -43.4F, 15.25F, 2.2F, 3.4F, NSDU)
            .texOffs(372, 124).addBox(-30.6F, 5.5F, -43.4F, 15.35F, 2.2F, 3.4F, NSWDU)
            .texOffs(410, 129).addBox(15.25F, -2.3F, -43.4F, 15.35F, 2.2F, 3.4F, NSEDU)
            .texOffs(448, 129).addBox(0.0F, -2.3F, -43.4F, 15.25F, 2.2F, 3.4F, SDU)
            .texOffs(0, 130).addBox(-15.25F, -2.3F, -43.4F, 15.25F, 2.2F, 3.4F, SDU)
            .texOffs(38, 130).addBox(-30.6F, -2.3F, -43.4F, 15.35F, 2.2F, 3.4F, NSWDU)
            .texOffs(76, 130).addBox(15.25F, -9.1F, -43.4F, 15.35F, 2.2F, 3.4F, NSEDU)
            .texOffs(114, 130).addBox(0.0F, -9.1F, -43.4F, 15.25F, 2.2F, 3.4F, NSDU)
            .texOffs(152, 130).addBox(-15.25F, -9.1F, -43.4F, 15.25F, 2.2F, 3.4F, NSDU)
            .texOffs(190, 130).addBox(-30.6F, -9.1F, -43.4F, 15.35F, 2.2F, 3.4F, NSWDU)
            .texOffs(466, 0).addBox(17.2F, -9.0F, -43.6F, 1.6F, 17.0F, 3.4F, CubeDeformation.NONE)
            .texOffs(477, 0).addBox(5.2F, -9.0F, -43.6F, 1.6F, 17.0F, 3.4F, CubeDeformation.NONE)
            .texOffs(488, 0).addBox(-6.8F, -9.0F, -43.6F, 1.6F, 17.0F, 3.4F, CubeDeformation.NONE)
            .texOffs(499, 0).addBox(-18.8F, -9.0F, -43.6F, 1.6F, 17.0F, 3.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 14.0F, 2.0F, -0.2884F, 0.0F, 0.0F));
        blade_paint.addOrReplaceChild("r670", CubeListBuilder.create()
            .texOffs(78, 77).addBox(-41.4F, -12.4F, -27.4F, 15.15F, 4.6F, 3.4F, NSWDU)
            .texOffs(78, 86).addBox(-26.25F, -12.4F, -27.4F, 15.0F, 4.6F, 3.4F, NSDU)
            .texOffs(116, 77).addBox(-11.25F, -12.4F, -27.4F, 15.25F, 4.6F, 3.4F, NSEDU)
            .texOffs(481, 135).addBox(-23.4F, -15.0F, -26.9F, 4.4F, 3.0F, 2.4F, NSWED)
            .texOffs(205, 77).addBox(-41.4F, -12.4F, 24.0F, 15.15F, 4.6F, 3.4F, NSWDU)
            .texOffs(115, 86).addBox(-26.25F, -12.4F, 24.0F, 15.0F, 4.6F, 3.4F, NSDU)
            .texOffs(154, 85).addBox(-11.25F, -12.4F, 24.0F, 15.25F, 4.6F, 3.4F, NSEDU)
            .texOffs(495, 135).addBox(-23.4F, -15.0F, 24.5F, 4.4F, 3.0F, 2.4F, NSWED)
            .texOffs(278, 111).addBox(-41.0F, -18.0F, -13.6F, 4.4F, 4.4F, 2.0F, CubeDeformation.NONE)
            .texOffs(399, 117).addBox(-41.0F, -18.0F, 11.6F, 4.4F, 4.4F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 10.0F, -2.0F, 0.0F, -1.5708F, 0.0F));
        blade_paint.addOrReplaceChild("r671", CubeListBuilder.create()
            .texOffs(354, 141).addBox(-10.5334F, -2.2361F, 0.0F, 21.0667F, 4.4721F, 0.0F, N), PartPose.offsetAndRotation(21.0667F, 8.0F, -45.6F, -0.4636F, 0.0F, 0.0F));
        blade_paint.addOrReplaceChild("r672", CubeListBuilder.create()
            .texOffs(397, 141).addBox(-10.5334F, -2.2361F, 0.0F, 21.0667F, 4.4721F, 0.0F, N), PartPose.offsetAndRotation(21.0667F, 8.0F, -44.3F, -2.6779F, 0.0F, -3.1416F));
        blade_paint.addOrReplaceChild("r673", CubeListBuilder.create()
            .texOffs(440, 141).addBox(-10.5333F, -2.2361F, 0.0F, 21.0667F, 4.4721F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 8.0F, -45.6F, -0.4636F, 0.0F, 0.0F));
        blade_paint.addOrReplaceChild("r674", CubeListBuilder.create()
            .texOffs(0, 142).addBox(-10.5333F, -2.2361F, 0.0F, 21.0667F, 4.4721F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 8.0F, -44.3F, -2.6779F, 0.0F, -3.1416F));
        blade_paint.addOrReplaceChild("r675", CubeListBuilder.create()
            .texOffs(43, 142).addBox(-10.5333F, -2.2361F, 0.0F, 21.0667F, 4.4721F, 0.0F, N), PartPose.offsetAndRotation(-21.0667F, 8.0F, -45.6F, -0.4636F, 0.0F, 0.0F));
        blade_paint.addOrReplaceChild("r676", CubeListBuilder.create()
            .texOffs(86, 142).addBox(-10.5333F, -2.2361F, 0.0F, 21.0667F, 4.4721F, 0.0F, N), PartPose.offsetAndRotation(-21.0667F, 8.0F, -44.3F, -2.6779F, 0.0F, -3.1416F));
        blade_paint.addOrReplaceChild("r677", CubeListBuilder.create()
            .texOffs(147, 118).addBox(-10.5334F, -2.5495F, 0.0F, 21.0667F, 5.099F, 0.0F, N), PartPose.offsetAndRotation(21.0667F, 3.5F, -44.1F, -0.1974F, 0.0F, 0.0F));
        blade_paint.addOrReplaceChild("r678", CubeListBuilder.create()
            .texOffs(190, 118).addBox(-10.5334F, -2.5495F, 0.0F, 21.0667F, 5.099F, 0.0F, N), PartPose.offsetAndRotation(21.0667F, 3.5F, -42.8F, -2.9442F, 0.0F, -3.1416F));
        blade_paint.addOrReplaceChild("r679", CubeListBuilder.create()
            .texOffs(233, 118).addBox(-10.5333F, -2.5495F, 0.0F, 21.0667F, 5.099F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 3.5F, -44.1F, -0.1974F, 0.0F, 0.0F));
        blade_paint.addOrReplaceChild("r680", CubeListBuilder.create()
            .texOffs(276, 118).addBox(-10.5333F, -2.5495F, 0.0F, 21.0667F, 5.099F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 3.5F, -42.8F, -2.9442F, 0.0F, -3.1416F));
        blade_paint.addOrReplaceChild("r681", CubeListBuilder.create()
            .texOffs(319, 118).addBox(-10.5333F, -2.5495F, 0.0F, 21.0667F, 5.099F, 0.0F, N), PartPose.offsetAndRotation(-21.0667F, 3.5F, -44.1F, -0.1974F, 0.0F, 0.0F));
        blade_paint.addOrReplaceChild("r682", CubeListBuilder.create()
            .texOffs(432, 123).addBox(-10.5333F, -2.5495F, 0.0F, 21.0667F, 5.099F, 0.0F, N), PartPose.offsetAndRotation(-21.0667F, 3.5F, -42.8F, -2.9442F, 0.0F, -3.1416F));
        blade_paint.addOrReplaceChild("r683", CubeListBuilder.create()
            .texOffs(0, 124).addBox(-10.5334F, -2.502F, 0.0F, 21.0667F, 5.004F, 0.0F, N), PartPose.offsetAndRotation(21.0667F, -1.5F, -43.7F, 0.04F, 0.0F, 0.0F));
        blade_paint.addOrReplaceChild("r684", CubeListBuilder.create()
            .texOffs(43, 124).addBox(-10.5334F, -2.502F, 0.0F, 21.0667F, 5.004F, 0.0F, N), PartPose.offsetAndRotation(21.0667F, -1.5F, -42.4F, 3.1016F, 0.0F, 3.1416F));
        blade_paint.addOrReplaceChild("r685", CubeListBuilder.create()
            .texOffs(86, 124).addBox(-10.5333F, -2.502F, 0.0F, 21.0667F, 5.004F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -1.5F, -43.7F, 0.04F, 0.0F, 0.0F));
        blade_paint.addOrReplaceChild("r686", CubeListBuilder.create()
            .texOffs(129, 124).addBox(-10.5333F, -2.502F, 0.0F, 21.0667F, 5.004F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -1.5F, -42.4F, 3.1016F, 0.0F, 3.1416F));
        blade_paint.addOrReplaceChild("r687", CubeListBuilder.create()
            .texOffs(172, 124).addBox(-10.5333F, -2.502F, 0.0F, 21.0667F, 5.004F, 0.0F, N), PartPose.offsetAndRotation(-21.0667F, -1.5F, -43.7F, 0.04F, 0.0F, 0.0F));
        blade_paint.addOrReplaceChild("r688", CubeListBuilder.create()
            .texOffs(215, 124).addBox(-10.5333F, -2.502F, 0.0F, 21.0667F, 5.004F, 0.0F, N), PartPose.offsetAndRotation(-21.0667F, -1.5F, -42.4F, 3.1016F, 0.0F, 3.1416F));
        blade_paint.addOrReplaceChild("r689", CubeListBuilder.create()
            .texOffs(129, 146).addBox(-10.5334F, -2.4352F, 0.0F, 21.0667F, 4.8703F, 0.0F, N), PartPose.offsetAndRotation(21.0667F, -6.3F, -44.6F, 0.3347F, 0.0F, 0.0F));
        blade_paint.addOrReplaceChild("r690", CubeListBuilder.create()
            .texOffs(172, 146).addBox(-10.5334F, -2.4352F, 0.0F, 21.0667F, 4.8703F, 0.0F, N), PartPose.offsetAndRotation(21.0667F, -6.3F, -43.3F, 2.8069F, 0.0F, 3.1416F));
        blade_paint.addOrReplaceChild("r691", CubeListBuilder.create()
            .texOffs(215, 146).addBox(-10.5333F, -2.4352F, 0.0F, 21.0667F, 4.8703F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -6.3F, -44.6F, 0.3347F, 0.0F, 0.0F));
        blade_paint.addOrReplaceChild("r692", CubeListBuilder.create()
            .texOffs(258, 146).addBox(-10.5333F, -2.4352F, 0.0F, 21.0667F, 4.8703F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -6.3F, -43.3F, 2.8069F, 0.0F, 3.1416F));
        blade_paint.addOrReplaceChild("r693", CubeListBuilder.create()
            .texOffs(301, 146).addBox(-10.5333F, -2.4352F, 0.0F, 21.0667F, 4.8703F, 0.0F, N), PartPose.offsetAndRotation(-21.0667F, -6.3F, -44.6F, 0.3347F, 0.0F, 0.0F));
        blade_paint.addOrReplaceChild("r694", CubeListBuilder.create()
            .texOffs(344, 146).addBox(-10.5333F, -2.4352F, 0.0F, 21.0667F, 4.8703F, 0.0F, N), PartPose.offsetAndRotation(-21.0667F, -6.3F, -43.3F, 2.8069F, 0.0F, 3.1416F));
        blade_paint.addOrReplaceChild("r695", CubeListBuilder.create()
            .texOffs(137, 189).addBox(-10.5334F, -1.4422F, 0.0F, 21.0667F, 2.8844F, 0.0F, N), PartPose.offsetAndRotation(21.0667F, -9.8F, -46.2F, 0.588F, 0.0F, 0.0F));
        blade_paint.addOrReplaceChild("r696", CubeListBuilder.create()
            .texOffs(438, 191).addBox(-10.5334F, -1.4422F, 0.0F, 21.0667F, 2.8844F, 0.0F, N), PartPose.offsetAndRotation(21.0667F, -9.8F, -44.9F, 2.5536F, 0.0F, 3.1416F));
        blade_paint.addOrReplaceChild("r697", CubeListBuilder.create()
            .texOffs(0, 192).addBox(-10.5333F, -1.4422F, 0.0F, 21.0667F, 2.8844F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -9.8F, -46.2F, 0.588F, 0.0F, 0.0F));
        blade_paint.addOrReplaceChild("r698", CubeListBuilder.create()
            .texOffs(43, 192).addBox(-10.5333F, -1.4422F, 0.0F, 21.0667F, 2.8844F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -9.8F, -44.9F, 2.5536F, 0.0F, 3.1416F));
        blade_paint.addOrReplaceChild("r699", CubeListBuilder.create()
            .texOffs(86, 192).addBox(-10.5333F, -1.4422F, 0.0F, 21.0667F, 2.8844F, 0.0F, N), PartPose.offsetAndRotation(-21.0667F, -9.8F, -46.2F, 0.588F, 0.0F, 0.0F));
        blade_paint.addOrReplaceChild("r700", CubeListBuilder.create()
            .texOffs(129, 192).addBox(-10.5333F, -1.4422F, 0.0F, 21.0667F, 2.8844F, 0.0F, N), PartPose.offsetAndRotation(-21.0667F, -9.8F, -44.9F, 2.5536F, 0.0F, 3.1416F));
    }

    private static void cylA(PartDefinition root) {
        PartDefinition cyl_a = root.addOrReplaceChild("cyl_a", CubeListBuilder.create()
            .texOffs(177, 156).addBox(10.35F, -2.25F, -11.2F, 4.5F, 4.5F, 0.0F, N)
            .texOffs(195, 156).addBox(-14.85F, -2.25F, -11.2F, 4.5F, 4.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -12.0F, -22.0F, 0.6119F, 0.0F, 0.0F));
        cyl_a.addOrReplaceChild("r701", CubeListBuilder.create()
            .texOffs(218, 156).addBox(-12.75F, -1.8F, -0.5849F, 25.5F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(12.6F, 0.0F, 1.75F, 0.3142F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r702", CubeListBuilder.create()
            .texOffs(272, 156).addBox(-12.75F, -1.8F, -0.5849F, 25.5F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(12.6F, 0.0F, 1.75F, 0.9425F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r703", CubeListBuilder.create()
            .texOffs(326, 156).addBox(-12.75F, -1.8F, -0.5849F, 25.5F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(12.6F, 0.0F, 1.75F, 1.5708F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r704", CubeListBuilder.create()
            .texOffs(380, 156).addBox(-12.75F, -1.8F, -0.5849F, 25.5F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(12.6F, 0.0F, 1.75F, 2.1991F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r705", CubeListBuilder.create()
            .texOffs(434, 156).addBox(-12.75F, -1.8F, -0.5849F, 25.5F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(12.6F, 0.0F, 1.75F, 2.8274F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r706", CubeListBuilder.create()
            .texOffs(0, 157).addBox(-12.75F, -1.8F, -0.5849F, 25.5F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(12.6F, 0.0F, 1.75F, -2.8274F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r707", CubeListBuilder.create()
            .texOffs(54, 157).addBox(-12.75F, -1.8F, -0.5849F, 25.5F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(12.6F, 0.0F, 1.75F, -2.1991F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r708", CubeListBuilder.create()
            .texOffs(218, 160).addBox(-12.75F, -1.8F, -0.5849F, 25.5F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(12.6F, 0.0F, 1.75F, -1.5708F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r709", CubeListBuilder.create()
            .texOffs(272, 160).addBox(-12.75F, -1.8F, -0.5849F, 25.5F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(12.6F, 0.0F, 1.75F, -0.9425F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r710", CubeListBuilder.create()
            .texOffs(326, 160).addBox(-12.75F, -1.8F, -0.5849F, 25.5F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(12.6F, 0.0F, 1.75F, -0.3142F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r711", CubeListBuilder.create()
            .texOffs(176, 185).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(12.6F, 0.0F, 14.5F, 3.1416F, 0.0F, 3.1416F));
        cyl_a.addOrReplaceChild("r712", CubeListBuilder.create()
            .texOffs(318, 188).addBox(-0.6986F, -2.15F, -0.8F, 1.3972F, 2.15F, 1.6F, D), PartPose.offsetAndRotation(12.6F, 0.0F, -10.4F, 0.0F, 0.0F, 0.3142F));
        cyl_a.addOrReplaceChild("r713", CubeListBuilder.create()
            .texOffs(324, 188).addBox(-0.6986F, -2.15F, -0.8F, 1.3972F, 2.15F, 1.6F, D), PartPose.offsetAndRotation(12.6F, 0.0F, -10.4F, 0.0F, 0.0F, 0.9425F));
        cyl_a.addOrReplaceChild("r714", CubeListBuilder.create()
            .texOffs(330, 188).addBox(-0.6986F, -2.15F, -0.8F, 1.3972F, 2.15F, 1.6F, D), PartPose.offsetAndRotation(12.6F, 0.0F, -10.4F, 0.0F, 0.0F, 1.5708F));
        cyl_a.addOrReplaceChild("r715", CubeListBuilder.create()
            .texOffs(336, 188).addBox(-0.6986F, -2.15F, -0.8F, 1.3972F, 2.15F, 1.6F, D), PartPose.offsetAndRotation(12.6F, 0.0F, -10.4F, 0.0F, 0.0F, 2.1991F));
        cyl_a.addOrReplaceChild("r716", CubeListBuilder.create()
            .texOffs(342, 188).addBox(-0.6986F, -2.15F, -0.8F, 1.3972F, 2.15F, 1.6F, D), PartPose.offsetAndRotation(12.6F, 0.0F, -10.4F, 0.0F, 0.0F, 2.8274F));
        cyl_a.addOrReplaceChild("r717", CubeListBuilder.create()
            .texOffs(348, 188).addBox(-0.6986F, -2.15F, -0.8F, 1.3972F, 2.15F, 1.6F, D), PartPose.offsetAndRotation(12.6F, 0.0F, -10.4F, 0.0F, 0.0F, -2.8274F));
        cyl_a.addOrReplaceChild("r718", CubeListBuilder.create()
            .texOffs(354, 188).addBox(-0.6986F, -2.15F, -0.8F, 1.3972F, 2.15F, 1.6F, D), PartPose.offsetAndRotation(12.6F, 0.0F, -10.4F, 0.0F, 0.0F, -2.1991F));
        cyl_a.addOrReplaceChild("r719", CubeListBuilder.create()
            .texOffs(360, 188).addBox(-0.6986F, -2.15F, -0.8F, 1.3972F, 2.15F, 1.6F, D), PartPose.offsetAndRotation(12.6F, 0.0F, -10.4F, 0.0F, 0.0F, -1.5708F));
        cyl_a.addOrReplaceChild("r720", CubeListBuilder.create()
            .texOffs(366, 188).addBox(-0.6986F, -2.15F, -0.8F, 1.3972F, 2.15F, 1.6F, D), PartPose.offsetAndRotation(12.6F, 0.0F, -10.4F, 0.0F, 0.0F, -0.9425F));
        cyl_a.addOrReplaceChild("r721", CubeListBuilder.create()
            .texOffs(372, 188).addBox(-0.6986F, -2.15F, -0.8F, 1.3972F, 2.15F, 1.6F, D), PartPose.offsetAndRotation(12.6F, 0.0F, -10.4F, 0.0F, 0.0F, -0.3142F));
        cyl_a.addOrReplaceChild("r722", CubeListBuilder.create()
            .texOffs(168, 156).addBox(-2.25F, -2.25F, 0.0F, 4.5F, 4.5F, 0.0F, N), PartPose.offsetAndRotation(12.6F, 0.0F, -9.6F, 3.1416F, 0.0F, 3.1416F));
        cyl_a.addOrReplaceChild("r723", CubeListBuilder.create()
            .texOffs(342, 184).addBox(-1.62F, -1.71F, -0.7083F, 3.24F, 1.71F, 1.4166F, D), PartPose.offsetAndRotation(12.6F, 0.0F, 0.0F, -2.7489F, 0.0F, 3.1416F));
        cyl_a.addOrReplaceChild("r724", CubeListBuilder.create()
            .texOffs(362, 184).addBox(-1.62F, -1.71F, -0.7083F, 3.24F, 1.71F, 1.4166F, D), PartPose.offsetAndRotation(12.6F, 0.0F, 0.0F, -1.1781F, 0.0F, 3.1416F));
        cyl_a.addOrReplaceChild("r725", CubeListBuilder.create()
            .texOffs(372, 184).addBox(-1.62F, -1.71F, -0.7083F, 3.24F, 1.71F, 1.4166F, D), PartPose.offsetAndRotation(12.6F, 0.0F, 0.0F, -0.3927F, 0.0F, 3.1416F));
        cyl_a.addOrReplaceChild("r726", CubeListBuilder.create()
            .texOffs(382, 184).addBox(-1.62F, -1.71F, -0.7083F, 3.24F, 1.71F, 1.4166F, D), PartPose.offsetAndRotation(12.6F, 0.0F, 0.0F, 0.3927F, 0.0F, -3.1416F));
        cyl_a.addOrReplaceChild("r727", CubeListBuilder.create()
            .texOffs(402, 184).addBox(-1.62F, -1.71F, -0.7083F, 3.24F, 1.71F, 1.4166F, D), PartPose.offsetAndRotation(12.6F, 0.0F, 0.0F, 1.9635F, 0.0F, -3.1416F));
        cyl_a.addOrReplaceChild("r728", CubeListBuilder.create()
            .texOffs(412, 184).addBox(-1.62F, -1.71F, -0.7083F, 3.24F, 1.71F, 1.4166F, D), PartPose.offsetAndRotation(12.6F, 0.0F, 0.0F, 2.7489F, 0.0F, -3.1416F));
        cyl_a.addOrReplaceChild("r729", CubeListBuilder.create()
            .texOffs(192, 188).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(14.22F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r730", CubeListBuilder.create()
            .texOffs(200, 188).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(10.98F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r731", CubeListBuilder.create()
            .texOffs(424, 216).addBox(-3.5F, -0.28F, -0.28F, 7.0F, 0.56F, 0.56F, CubeDeformation.NONE), PartPose.offsetAndRotation(12.6F, -2.3F, -5.5F, 0.0F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r732", CubeListBuilder.create()
            .texOffs(380, 160).addBox(-12.75F, -1.8F, -0.5849F, 25.5F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, 1.75F, 0.3142F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r733", CubeListBuilder.create()
            .texOffs(434, 160).addBox(-12.75F, -1.8F, -0.5849F, 25.5F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, 1.75F, 0.9425F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r734", CubeListBuilder.create()
            .texOffs(0, 161).addBox(-12.75F, -1.8F, -0.5849F, 25.5F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, 1.75F, 1.5708F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r735", CubeListBuilder.create()
            .texOffs(54, 161).addBox(-12.75F, -1.8F, -0.5849F, 25.5F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, 1.75F, 2.1991F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r736", CubeListBuilder.create()
            .texOffs(108, 161).addBox(-12.75F, -1.8F, -0.5849F, 25.5F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, 1.75F, 2.8274F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r737", CubeListBuilder.create()
            .texOffs(162, 161).addBox(-12.75F, -1.8F, -0.5849F, 25.5F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, 1.75F, -2.8274F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r738", CubeListBuilder.create()
            .texOffs(216, 164).addBox(-12.75F, -1.8F, -0.5849F, 25.5F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, 1.75F, -2.1991F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r739", CubeListBuilder.create()
            .texOffs(270, 164).addBox(-12.75F, -1.8F, -0.5849F, 25.5F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, 1.75F, -1.5708F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r740", CubeListBuilder.create()
            .texOffs(324, 164).addBox(-12.75F, -1.8F, -0.5849F, 25.5F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, 1.75F, -0.9425F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r741", CubeListBuilder.create()
            .texOffs(378, 164).addBox(-12.75F, -1.8F, -0.5849F, 25.5F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, 1.75F, -0.3142F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r742", CubeListBuilder.create()
            .texOffs(208, 188).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-12.6F, 0.0F, 14.5F, 3.1416F, 0.0F, 3.1416F));
        cyl_a.addOrReplaceChild("r743", CubeListBuilder.create()
            .texOffs(378, 188).addBox(-0.6986F, -2.15F, -0.8F, 1.3972F, 2.15F, 1.6F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, -10.4F, 0.0F, 0.0F, 0.3142F));
        cyl_a.addOrReplaceChild("r744", CubeListBuilder.create()
            .texOffs(384, 188).addBox(-0.6986F, -2.15F, -0.8F, 1.3972F, 2.15F, 1.6F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, -10.4F, 0.0F, 0.0F, 0.9425F));
        cyl_a.addOrReplaceChild("r745", CubeListBuilder.create()
            .texOffs(390, 188).addBox(-0.6986F, -2.15F, -0.8F, 1.3972F, 2.15F, 1.6F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, -10.4F, 0.0F, 0.0F, 1.5708F));
        cyl_a.addOrReplaceChild("r746", CubeListBuilder.create()
            .texOffs(396, 188).addBox(-0.6986F, -2.15F, -0.8F, 1.3972F, 2.15F, 1.6F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, -10.4F, 0.0F, 0.0F, 2.1991F));
        cyl_a.addOrReplaceChild("r747", CubeListBuilder.create()
            .texOffs(402, 188).addBox(-0.6986F, -2.15F, -0.8F, 1.3972F, 2.15F, 1.6F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, -10.4F, 0.0F, 0.0F, 2.8274F));
        cyl_a.addOrReplaceChild("r748", CubeListBuilder.create()
            .texOffs(408, 188).addBox(-0.6986F, -2.15F, -0.8F, 1.3972F, 2.15F, 1.6F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, -10.4F, 0.0F, 0.0F, -2.8274F));
        cyl_a.addOrReplaceChild("r749", CubeListBuilder.create()
            .texOffs(414, 188).addBox(-0.6986F, -2.15F, -0.8F, 1.3972F, 2.15F, 1.6F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, -10.4F, 0.0F, 0.0F, -2.1991F));
        cyl_a.addOrReplaceChild("r750", CubeListBuilder.create()
            .texOffs(420, 188).addBox(-0.6986F, -2.15F, -0.8F, 1.3972F, 2.15F, 1.6F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, -10.4F, 0.0F, 0.0F, -1.5708F));
        cyl_a.addOrReplaceChild("r751", CubeListBuilder.create()
            .texOffs(426, 188).addBox(-0.6986F, -2.15F, -0.8F, 1.3972F, 2.15F, 1.6F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, -10.4F, 0.0F, 0.0F, -0.9425F));
        cyl_a.addOrReplaceChild("r752", CubeListBuilder.create()
            .texOffs(432, 188).addBox(-0.6986F, -2.15F, -0.8F, 1.3972F, 2.15F, 1.6F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, -10.4F, 0.0F, 0.0F, -0.3142F));
        cyl_a.addOrReplaceChild("r753", CubeListBuilder.create()
            .texOffs(186, 156).addBox(-2.25F, -2.25F, 0.0F, 4.5F, 4.5F, 0.0F, N), PartPose.offsetAndRotation(-12.6F, 0.0F, -9.6F, 3.1416F, 0.0F, 3.1416F));
        cyl_a.addOrReplaceChild("r754", CubeListBuilder.create()
            .texOffs(422, 184).addBox(-1.62F, -1.71F, -0.7083F, 3.24F, 1.71F, 1.4166F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, 0.0F, -2.7489F, 0.0F, 3.1416F));
        cyl_a.addOrReplaceChild("r755", CubeListBuilder.create()
            .texOffs(442, 184).addBox(-1.62F, -1.71F, -0.7083F, 3.24F, 1.71F, 1.4166F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, 0.0F, -1.1781F, 0.0F, 3.1416F));
        cyl_a.addOrReplaceChild("r756", CubeListBuilder.create()
            .texOffs(452, 184).addBox(-1.62F, -1.71F, -0.7083F, 3.24F, 1.71F, 1.4166F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, 0.0F, -0.3927F, 0.0F, 3.1416F));
        cyl_a.addOrReplaceChild("r757", CubeListBuilder.create()
            .texOffs(462, 184).addBox(-1.62F, -1.71F, -0.7083F, 3.24F, 1.71F, 1.4166F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, 0.0F, 0.3927F, 0.0F, -3.1416F));
        cyl_a.addOrReplaceChild("r758", CubeListBuilder.create()
            .texOffs(482, 184).addBox(-1.62F, -1.71F, -0.7083F, 3.24F, 1.71F, 1.4166F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, 0.0F, 1.9635F, 0.0F, -3.1416F));
        cyl_a.addOrReplaceChild("r759", CubeListBuilder.create()
            .texOffs(492, 184).addBox(-1.62F, -1.71F, -0.7083F, 3.24F, 1.71F, 1.4166F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, 0.0F, 2.7489F, 0.0F, -3.1416F));
        cyl_a.addOrReplaceChild("r760", CubeListBuilder.create()
            .texOffs(224, 188).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-10.98F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r761", CubeListBuilder.create()
            .texOffs(232, 188).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-14.22F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r762", CubeListBuilder.create()
            .texOffs(440, 216).addBox(-3.5F, -0.28F, -0.28F, 7.0F, 0.56F, 0.56F, CubeDeformation.NONE), PartPose.offsetAndRotation(-12.6F, -2.3F, -5.5F, 0.0F, -1.5708F, 0.0F));
    }

    private static void rodA(PartDefinition root) {
        PartDefinition rod_a = root.addOrReplaceChild("rod_a", CubeListBuilder.create()
            .texOffs(102, 204).addBox(11.35F, -1.25F, -29.5F, 2.5F, 2.5F, 0.0F, N)
            .texOffs(112, 204).addBox(-13.85F, -1.25F, -29.5F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -3.1299F, -34.641F, -2.5297F, 0.0F, 0.0F));
        rod_a.addOrReplaceChild("r763", CubeListBuilder.create()
            .texOffs(246, 206).addBox(-14.45F, -0.99F, -0.4101F, 28.9F, 0.99F, 0.8201F, D), PartPose.offsetAndRotation(12.6F, 0.0F, -15.05F, 0.3927F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r764", CubeListBuilder.create()
            .texOffs(306, 206).addBox(-14.45F, -0.99F, -0.4101F, 28.9F, 0.99F, 0.8201F, D), PartPose.offsetAndRotation(12.6F, 0.0F, -15.05F, 1.1781F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r765", CubeListBuilder.create()
            .texOffs(366, 206).addBox(-14.45F, -0.99F, -0.4101F, 28.9F, 0.99F, 0.8201F, D), PartPose.offsetAndRotation(12.6F, 0.0F, -15.05F, 1.9635F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r766", CubeListBuilder.create()
            .texOffs(426, 206).addBox(-14.45F, -0.99F, -0.4101F, 28.9F, 0.99F, 0.8201F, D), PartPose.offsetAndRotation(12.6F, 0.0F, -15.05F, 2.7489F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r767", CubeListBuilder.create()
            .texOffs(0, 207).addBox(-14.45F, -0.99F, -0.4101F, 28.9F, 0.99F, 0.8201F, D), PartPose.offsetAndRotation(12.6F, 0.0F, -15.05F, -2.7489F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r768", CubeListBuilder.create()
            .texOffs(60, 207).addBox(-14.45F, -0.99F, -0.4101F, 28.9F, 0.99F, 0.8201F, D), PartPose.offsetAndRotation(12.6F, 0.0F, -15.05F, -1.9635F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r769", CubeListBuilder.create()
            .texOffs(120, 208).addBox(-14.45F, -0.99F, -0.4101F, 28.9F, 0.99F, 0.8201F, D), PartPose.offsetAndRotation(12.6F, 0.0F, -15.05F, -1.1781F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r770", CubeListBuilder.create()
            .texOffs(180, 208).addBox(-14.45F, -0.99F, -0.4101F, 28.9F, 0.99F, 0.8201F, D), PartPose.offsetAndRotation(12.6F, 0.0F, -15.05F, -0.3927F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r771", CubeListBuilder.create()
            .texOffs(97, 204).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(12.6F, 0.0F, -0.6F, 3.1416F, 0.0F, 3.1416F));
        rod_a.addOrReplaceChild("r772", CubeListBuilder.create()
            .texOffs(120, 201).addBox(-1.62F, -1.53F, -0.6338F, 3.24F, 1.53F, 1.2675F, D), PartPose.offsetAndRotation(12.6F, 0.0F, 0.0F, -2.7489F, 0.0F, 3.1416F));
        rod_a.addOrReplaceChild("r773", CubeListBuilder.create()
            .texOffs(130, 201).addBox(-1.62F, -1.53F, -0.6338F, 3.24F, 1.53F, 1.2675F, D), PartPose.offsetAndRotation(12.6F, 0.0F, 0.0F, -1.9635F, 0.0F, 3.1416F));
        rod_a.addOrReplaceChild("r774", CubeListBuilder.create()
            .texOffs(140, 201).addBox(-1.62F, -1.53F, -0.6338F, 3.24F, 1.53F, 1.2675F, D), PartPose.offsetAndRotation(12.6F, 0.0F, 0.0F, -1.1781F, 0.0F, 3.1416F));
        rod_a.addOrReplaceChild("r775", CubeListBuilder.create()
            .texOffs(150, 201).addBox(-1.62F, -1.53F, -0.6338F, 3.24F, 1.53F, 1.2675F, D), PartPose.offsetAndRotation(12.6F, 0.0F, 0.0F, -0.3927F, 0.0F, 3.1416F));
        rod_a.addOrReplaceChild("r776", CubeListBuilder.create()
            .texOffs(160, 201).addBox(-1.62F, -1.53F, -0.6338F, 3.24F, 1.53F, 1.2675F, D), PartPose.offsetAndRotation(12.6F, 0.0F, 0.0F, 0.3927F, 0.0F, -3.1416F));
        rod_a.addOrReplaceChild("r777", CubeListBuilder.create()
            .texOffs(170, 201).addBox(-1.62F, -1.53F, -0.6338F, 3.24F, 1.53F, 1.2675F, D), PartPose.offsetAndRotation(12.6F, 0.0F, 0.0F, 1.1781F, 0.0F, -3.1416F));
        rod_a.addOrReplaceChild("r778", CubeListBuilder.create()
            .texOffs(180, 201).addBox(-1.62F, -1.53F, -0.6338F, 3.24F, 1.53F, 1.2675F, D), PartPose.offsetAndRotation(12.6F, 0.0F, 0.0F, 1.9635F, 0.0F, -3.1416F));
        rod_a.addOrReplaceChild("r779", CubeListBuilder.create()
            .texOffs(190, 201).addBox(-1.62F, -1.53F, -0.6338F, 3.24F, 1.53F, 1.2675F, D), PartPose.offsetAndRotation(12.6F, 0.0F, 0.0F, 2.7489F, 0.0F, -3.1416F));
        rod_a.addOrReplaceChild("r780", CubeListBuilder.create()
            .texOffs(254, 188).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(14.22F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r781", CubeListBuilder.create()
            .texOffs(261, 188).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(10.98F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r782", CubeListBuilder.create()
            .texOffs(240, 208).addBox(-14.45F, -0.99F, -0.4101F, 28.9F, 0.99F, 0.8201F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, -15.05F, 0.3927F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r783", CubeListBuilder.create()
            .texOffs(300, 208).addBox(-14.45F, -0.99F, -0.4101F, 28.9F, 0.99F, 0.8201F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, -15.05F, 1.1781F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r784", CubeListBuilder.create()
            .texOffs(360, 208).addBox(-14.45F, -0.99F, -0.4101F, 28.9F, 0.99F, 0.8201F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, -15.05F, 1.9635F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r785", CubeListBuilder.create()
            .texOffs(420, 208).addBox(-14.45F, -0.99F, -0.4101F, 28.9F, 0.99F, 0.8201F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, -15.05F, 2.7489F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r786", CubeListBuilder.create()
            .texOffs(0, 209).addBox(-14.45F, -0.99F, -0.4101F, 28.9F, 0.99F, 0.8201F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, -15.05F, -2.7489F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r787", CubeListBuilder.create()
            .texOffs(60, 209).addBox(-14.45F, -0.99F, -0.4101F, 28.9F, 0.99F, 0.8201F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, -15.05F, -1.9635F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r788", CubeListBuilder.create()
            .texOffs(120, 210).addBox(-14.45F, -0.99F, -0.4101F, 28.9F, 0.99F, 0.8201F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, -15.05F, -1.1781F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r789", CubeListBuilder.create()
            .texOffs(180, 210).addBox(-14.45F, -0.99F, -0.4101F, 28.9F, 0.99F, 0.8201F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, -15.05F, -0.3927F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r790", CubeListBuilder.create()
            .texOffs(107, 204).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-12.6F, 0.0F, -0.6F, 3.1416F, 0.0F, 3.1416F));
        rod_a.addOrReplaceChild("r791", CubeListBuilder.create()
            .texOffs(200, 201).addBox(-1.62F, -1.53F, -0.6338F, 3.24F, 1.53F, 1.2675F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, 0.0F, -2.7489F, 0.0F, 3.1416F));
        rod_a.addOrReplaceChild("r792", CubeListBuilder.create()
            .texOffs(210, 201).addBox(-1.62F, -1.53F, -0.6338F, 3.24F, 1.53F, 1.2675F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, 0.0F, -1.9635F, 0.0F, 3.1416F));
        rod_a.addOrReplaceChild("r793", CubeListBuilder.create()
            .texOffs(220, 201).addBox(-1.62F, -1.53F, -0.6338F, 3.24F, 1.53F, 1.2675F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, 0.0F, -1.1781F, 0.0F, 3.1416F));
        rod_a.addOrReplaceChild("r794", CubeListBuilder.create()
            .texOffs(230, 201).addBox(-1.62F, -1.53F, -0.6338F, 3.24F, 1.53F, 1.2675F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, 0.0F, -0.3927F, 0.0F, 3.1416F));
        rod_a.addOrReplaceChild("r795", CubeListBuilder.create()
            .texOffs(240, 201).addBox(-1.62F, -1.53F, -0.6338F, 3.24F, 1.53F, 1.2675F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, 0.0F, 0.3927F, 0.0F, -3.1416F));
        rod_a.addOrReplaceChild("r796", CubeListBuilder.create()
            .texOffs(250, 201).addBox(-1.62F, -1.53F, -0.6338F, 3.24F, 1.53F, 1.2675F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, 0.0F, 1.1781F, 0.0F, -3.1416F));
        rod_a.addOrReplaceChild("r797", CubeListBuilder.create()
            .texOffs(260, 201).addBox(-1.62F, -1.53F, -0.6338F, 3.24F, 1.53F, 1.2675F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, 0.0F, 1.9635F, 0.0F, -3.1416F));
        rod_a.addOrReplaceChild("r798", CubeListBuilder.create()
            .texOffs(270, 201).addBox(-1.62F, -1.53F, -0.6338F, 3.24F, 1.53F, 1.2675F, D), PartPose.offsetAndRotation(-12.6F, 0.0F, 0.0F, 2.7489F, 0.0F, -3.1416F));
        rod_a.addOrReplaceChild("r799", CubeListBuilder.create()
            .texOffs(268, 188).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(-10.98F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r800", CubeListBuilder.create()
            .texOffs(275, 188).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(-14.22F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
    }
}
