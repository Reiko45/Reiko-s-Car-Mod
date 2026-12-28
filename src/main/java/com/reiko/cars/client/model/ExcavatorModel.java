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
 * Excavator: the same model as {@code blockbench/excavator.bbmodel}. Both are written, with the texture
 * {@code textures/entity/car/excavator.png}, by {@code tools/models/build.py excavator}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link CarModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class ExcavatorModel {
    private static final Set<Direction> D = EnumSet.of(Direction.DOWN);
    private static final Set<Direction> N = EnumSet.of(Direction.NORTH);
    private static final Set<Direction> NDU = EnumSet.of(Direction.NORTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NEDU = EnumSet.of(Direction.NORTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NEU = EnumSet.of(Direction.NORTH, Direction.EAST, Direction.UP);
    private static final Set<Direction> NS = EnumSet.of(Direction.NORTH, Direction.SOUTH);
    private static final Set<Direction> NSD = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.DOWN);
    private static final Set<Direction> NSDU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NSE = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.EAST);
    private static final Set<Direction> NSED = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NSEDU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NSEU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.UP);
    private static final Set<Direction> NSU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.UP);
    private static final Set<Direction> NSW = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST);
    private static final Set<Direction> NSWD = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.DOWN);
    private static final Set<Direction> NSWDU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NSWE = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> NSWED = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NSWEU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> NSWU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.UP);
    private static final Set<Direction> NU = EnumSet.of(Direction.NORTH, Direction.UP);
    private static final Set<Direction> NW = EnumSet.of(Direction.NORTH, Direction.WEST);
    private static final Set<Direction> NWDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWED = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NWEDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWEU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> SEDU = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWD = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN);
    private static final Set<Direction> SWDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWEDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> U = EnumSet.of(Direction.UP);

    private ExcavatorModel() {
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        trackLTop(root);
        trackLBottom(root);
        trackLFront(root);
        trackLBack(root);
        under(root);
        under2(root);
        wheelFl(root);
        wheelRl(root);
        underPaint(root);
        trackRTop(root);
        trackRBottom(root);
        trackRFront(root);
        trackRBack(root);
        wheelFr(root);
        wheelRr(root);
        trim(root);
        trim2(root);
        body(root);
        lights(root);
        signalL(root);
        signalR(root);
        beaconA(root);
        beaconB(root);
        boom(root);
        boomPaint(root);
        stick(root);
        stickPaint(root);
        bucket(root);
        bucketPaint(root);
        cylA(root);
        rodA(root);
        cylB(root);
        rodB(root);
        cylC(root);
        rodC(root);
        return LayerDefinition.create(mesh, 512, 512);
    }

    private static void trackLTop(PartDefinition root) {
        PartDefinition track_l_top = root.addOrReplaceChild("track_l_top", CubeListBuilder.create()
            .texOffs(235, 151).addBox(-5.2F, -6.35F, 22.75F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(-5.2F, -7.0F, 23.5F, 10.4F, 0.7F, 0.8F, NSWED)
            .texOffs(235, 151).addBox(-5.2F, -6.35F, 17.75F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(-5.2F, -7.0F, 18.5F, 10.4F, 0.7F, 0.8F, NSWED)
            .texOffs(235, 151).addBox(-5.2F, -6.35F, 12.75F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(-5.2F, -7.0F, 13.5F, 10.4F, 0.7F, 0.8F, NSWED)
            .texOffs(235, 151).addBox(-5.2F, -6.35F, 7.75F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(-5.2F, -7.0F, 8.5F, 10.4F, 0.7F, 0.8F, NSWED)
            .texOffs(235, 151).addBox(-5.2F, -6.35F, 2.75F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(-5.2F, -7.0F, 3.5F, 10.4F, 0.7F, 0.8F, NSWED)
            .texOffs(235, 151).addBox(-5.2F, -6.35F, -2.25F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(-5.2F, -7.0F, -1.5F, 10.4F, 0.7F, 0.8F, NSWED)
            .texOffs(235, 151).addBox(-5.2F, -6.35F, -7.25F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(-5.2F, -7.0F, -6.5F, 10.4F, 0.7F, 0.8F, NSWED)
            .texOffs(235, 151).addBox(-5.2F, -6.35F, -12.25F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(-5.2F, -7.0F, -11.5F, 10.4F, 0.7F, 0.8F, NSWED)
            .texOffs(235, 151).addBox(-5.2F, -6.35F, -17.25F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(-5.2F, -7.0F, -16.5F, 10.4F, 0.7F, 0.8F, NSWED)
            .texOffs(235, 151).addBox(-5.2F, -6.35F, -22.25F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(-5.2F, -7.0F, -21.5F, 10.4F, 0.7F, 0.8F, NSWED), PartPose.offset(17.6F, 17.0F, 0.0F));
        track_l_top.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(36, 173).addBox(15.3F, -26.9F, -12.55F, 4.6F, 3.8F, 0.85F, SWEDU)
            .texOffs(36, 173).addBox(15.3F, -21.9F, -12.55F, 4.6F, 3.8F, 0.85F, SWEDU)
            .texOffs(36, 173).addBox(15.3F, -16.9F, -12.55F, 4.6F, 3.8F, 0.85F, SWEDU)
            .texOffs(36, 173).addBox(15.3F, -11.9F, -12.55F, 4.6F, 3.8F, 0.85F, SWEDU)
            .texOffs(36, 173).addBox(15.3F, -6.9F, -12.55F, 4.6F, 3.8F, 0.85F, SWEDU)
            .texOffs(36, 173).addBox(15.3F, -1.9F, -12.55F, 4.6F, 3.8F, 0.85F, SWEDU)
            .texOffs(36, 173).addBox(15.3F, 3.1F, -12.55F, 4.6F, 3.8F, 0.85F, SWEDU)
            .texOffs(36, 173).addBox(15.3F, 8.1F, -12.55F, 4.6F, 3.8F, 0.85F, SWEDU)
            .texOffs(36, 173).addBox(15.3F, 13.1F, -12.55F, 4.6F, 3.8F, 0.85F, SWEDU)
            .texOffs(36, 173).addBox(15.3F, 18.1F, -12.55F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(-17.6F, 7.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
    }

    private static void trackLBottom(PartDefinition root) {
        PartDefinition track_l_bottom = root.addOrReplaceChild("track_l_bottom", CubeListBuilder.create(), PartPose.offset(17.6F, 17.0F, 0.0F));
        track_l_bottom.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(235, 151).addBox(12.4F, 0.65F, -27.25F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(12.4F, 0.0F, -26.5F, 10.4F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(-17.6F, 7.0F, -50.0F, -3.1416F, 0.0F, 0.0F));
        track_l_bottom.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(36, 173).addBox(15.3F, 23.1F, 1.45F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(-17.6F, 7.0F, -50.0F, 1.5708F, 0.0F, 0.0F));
        track_l_bottom.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(235, 151).addBox(12.4F, 0.65F, -22.25F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(12.4F, 0.0F, -21.5F, 10.4F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(-17.6F, 7.0F, -40.0F, -3.1416F, 0.0F, 0.0F));
        track_l_bottom.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(36, 173).addBox(15.3F, 18.1F, 1.45F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(-17.6F, 7.0F, -40.0F, 1.5708F, 0.0F, 0.0F));
        track_l_bottom.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(235, 151).addBox(12.4F, 0.65F, -17.25F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(12.4F, 0.0F, -16.5F, 10.4F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(-17.6F, 7.0F, -30.0F, -3.1416F, 0.0F, 0.0F));
        track_l_bottom.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(36, 173).addBox(15.3F, 13.1F, 1.45F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(-17.6F, 7.0F, -30.0F, 1.5708F, 0.0F, 0.0F));
        track_l_bottom.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(235, 151).addBox(12.4F, 0.65F, -12.25F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(12.4F, 0.0F, -11.5F, 10.4F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(-17.6F, 7.0F, -20.0F, -3.1416F, 0.0F, 0.0F));
        track_l_bottom.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(36, 173).addBox(15.3F, 8.1F, 1.45F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(-17.6F, 7.0F, -20.0F, 1.5708F, 0.0F, 0.0F));
        track_l_bottom.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(235, 151).addBox(12.4F, 0.65F, -7.25F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(12.4F, 0.0F, -6.5F, 10.4F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(-17.6F, 7.0F, -10.0F, -3.1416F, 0.0F, 0.0F));
        track_l_bottom.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(36, 173).addBox(15.3F, 3.1F, 1.45F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(-17.6F, 7.0F, -10.0F, 1.5708F, 0.0F, 0.0F));
        track_l_bottom.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(235, 151).addBox(12.4F, 0.65F, -2.25F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(12.4F, 0.0F, -1.5F, 10.4F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(-17.6F, 7.0F, 0.0F, -3.1416F, 0.0F, 0.0F));
        track_l_bottom.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(36, 173).addBox(15.3F, -1.9F, 1.45F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(-17.6F, 7.0F, 0.0F, 1.5708F, 0.0F, 0.0F));
        track_l_bottom.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(235, 151).addBox(12.4F, 0.65F, 2.75F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(12.4F, 0.0F, 3.5F, 10.4F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(-17.6F, 7.0F, 10.0F, -3.1416F, 0.0F, 0.0F));
        track_l_bottom.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(36, 173).addBox(15.3F, -6.9F, 1.45F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(-17.6F, 7.0F, 10.0F, 1.5708F, 0.0F, 0.0F));
        track_l_bottom.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(235, 151).addBox(12.4F, 0.65F, 7.75F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(12.4F, 0.0F, 8.5F, 10.4F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(-17.6F, 7.0F, 20.0F, -3.1416F, 0.0F, 0.0F));
        track_l_bottom.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(36, 173).addBox(15.3F, -11.9F, 1.45F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(-17.6F, 7.0F, 20.0F, 1.5708F, 0.0F, 0.0F));
        track_l_bottom.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(235, 151).addBox(12.4F, 0.65F, 12.75F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(12.4F, 0.0F, 13.5F, 10.4F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(-17.6F, 7.0F, 30.0F, -3.1416F, 0.0F, 0.0F));
        track_l_bottom.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(36, 173).addBox(15.3F, -16.9F, 1.45F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(-17.6F, 7.0F, 30.0F, 1.5708F, 0.0F, 0.0F));
        track_l_bottom.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(235, 151).addBox(12.4F, 0.65F, 17.75F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(12.4F, 0.0F, 18.5F, 10.4F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(-17.6F, 7.0F, 40.0F, -3.1416F, 0.0F, 0.0F));
        track_l_bottom.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(36, 173).addBox(15.3F, -21.9F, 1.45F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(-17.6F, 7.0F, 40.0F, 1.5708F, 0.0F, 0.0F));
    }

    private static void trackLFront(PartDefinition root) {
        PartDefinition track_l_front = root.addOrReplaceChild("track_l_front", CubeListBuilder.create()
            .texOffs(235, 151).addBox(-5.2F, -6.35F, -2.25F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(-5.2F, -7.0F, -1.5F, 10.4F, 0.7F, 0.8F, NSWED)
            .texOffs(36, 173).addBox(-2.3F, -1.9F, -5.55F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offset(17.6F, 17.0F, -25.0F));
        track_l_front.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(36, 173).addBox(15.3F, 23.1F, -12.55F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(-17.6F, 7.0F, 25.0F, -1.5708F, 0.0F, 0.0F));
        track_l_front.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(235, 151).addBox(12.4F, -13.35F, -27.25F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(12.4F, -14.0F, -26.5F, 10.4F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(-17.6F, -12.7279F, 22.6274F, 0.7854F, 0.0F, 0.0F));
        track_l_front.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(36, 173).addBox(15.3F, 23.1F, -12.55F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(-17.6F, -12.7279F, 22.6274F, -0.7854F, 0.0F, 0.0F));
        track_l_front.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(235, 151).addBox(12.4F, -13.35F, -27.25F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(12.4F, -14.0F, -26.5F, 10.4F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(-17.6F, -25.0F, 7.0F, 1.5708F, 0.0F, 0.0F));
        track_l_front.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(235, 151).addBox(12.4F, -13.35F, -27.25F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(12.4F, -14.0F, -26.5F, 10.4F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(-17.6F, -22.6274F, -12.7279F, 2.3562F, 0.0F, 0.0F));
        track_l_front.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(36, 173).addBox(15.3F, 23.1F, -12.55F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(-17.6F, -22.6274F, -12.7279F, 0.7854F, 0.0F, 0.0F));
    }

    private static void trackLBack(PartDefinition root) {
        PartDefinition track_l_back = root.addOrReplaceChild("track_l_back", CubeListBuilder.create(), PartPose.offset(17.6F, 17.0F, 25.0F));
        track_l_back.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(235, 151).addBox(12.4F, -13.35F, 22.75F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(12.4F, -14.0F, 23.5F, 10.4F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(-17.6F, -7.0F, 25.0F, -3.1416F, 0.0F, 0.0F));
        track_l_back.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(36, 173).addBox(15.3F, -26.9F, -12.55F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(-17.6F, -7.0F, 25.0F, 1.5708F, 0.0F, 0.0F));
        track_l_back.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(235, 151).addBox(12.4F, -13.35F, 22.75F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(12.4F, -14.0F, 23.5F, 10.4F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(-17.6F, -22.6274F, 12.7279F, -2.3562F, 0.0F, 0.0F));
        track_l_back.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(36, 173).addBox(15.3F, -26.9F, -12.55F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(-17.6F, -22.6274F, 12.7279F, 2.3562F, 0.0F, 0.0F));
        track_l_back.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(235, 151).addBox(12.4F, -13.35F, 22.75F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(12.4F, -14.0F, 23.5F, 10.4F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(-17.6F, -25.0F, -7.0F, -1.5708F, 0.0F, 0.0F));
        track_l_back.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(36, 173).addBox(15.3F, -26.9F, -12.55F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(-17.6F, -25.0F, -7.0F, -3.1416F, 0.0F, 0.0F));
        track_l_back.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(235, 151).addBox(12.4F, -13.35F, 22.75F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(12.4F, -14.0F, 23.5F, 10.4F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(-17.6F, -12.7279F, -22.6274F, -0.7854F, 0.0F, 0.0F));
        track_l_back.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(36, 173).addBox(15.3F, -26.9F, -12.55F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(-17.6F, -12.7279F, -22.6274F, -2.3562F, 0.0F, 0.0F));
    }

    private static void under(PartDefinition root) {
        PartDefinition under = root.addOrReplaceChild("under", CubeListBuilder.create()
            .texOffs(298, 122).addBox(13.3F, -8.4F, -24.0F, 8.6F, 2.8F, 4.6F, CubeDeformation.NONE)
            .texOffs(325, 122).addBox(-21.9F, -8.4F, -24.0F, 8.6F, 2.8F, 4.6F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        under.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(489, 19).addBox(13.0F, 8.25F, -12.5F, 9.2F, 16.75F, 0.6F, NSWEU)
            .texOffs(288, 20).addBox(13.0F, -8.25F, -12.5F, 9.2F, 16.5F, 0.6F, NSWE)
            .texOffs(244, 22).addBox(13.0F, -25.0F, -12.5F, 9.2F, 16.75F, 0.6F, NSWED)
            .texOffs(264, 22).addBox(13.0F, 8.25F, -2.1F, 9.2F, 16.75F, 0.6F, NSWEU)
            .texOffs(106, 24).addBox(13.0F, -8.25F, -2.1F, 9.2F, 16.5F, 0.6F, NSWE)
            .texOffs(126, 24).addBox(13.0F, -25.0F, -2.1F, 9.2F, 16.75F, 0.6F, NSWED)
            .texOffs(146, 24).addBox(-22.2F, 8.25F, -12.5F, 9.2F, 16.75F, 0.6F, NSWEU)
            .texOffs(166, 24).addBox(-22.2F, -8.25F, -12.5F, 9.2F, 16.5F, 0.6F, NSWE)
            .texOffs(0, 25).addBox(-22.2F, -25.0F, -12.5F, 9.2F, 16.75F, 0.6F, NSWED)
            .texOffs(20, 25).addBox(-22.2F, 8.25F, -2.1F, 9.2F, 16.75F, 0.6F, NSWEU)
            .texOffs(40, 25).addBox(-22.2F, -8.25F, -2.1F, 9.2F, 16.5F, 0.6F, NSWE)
            .texOffs(60, 25).addBox(-22.2F, -25.0F, -2.1F, 9.2F, 16.75F, 0.6F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        under.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(504, 94).addBox(-1.094F, -4.6F, -5.5F, 2.188F, 9.2F, 0.6F, NSWDU), PartPose.offsetAndRotation(17.6F, -7.0F, -25.0F, -3.1416F, -1.3744F, 1.5708F));
        under.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(393, 95).addBox(-1.094F, -4.6F, -5.5F, 2.188F, 9.2F, 0.6F, NSDU), PartPose.offsetAndRotation(17.6F, -7.0F, -25.0F, -3.1416F, -0.9817F, 1.5708F));
        under.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(300, 104).addBox(-1.094F, -4.6F, -5.5F, 2.188F, 9.2F, 0.6F, NSWDU), PartPose.offsetAndRotation(17.6F, -7.0F, -25.0F, -3.1416F, -0.589F, 1.5708F));
        under.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(306, 104).addBox(-1.094F, -4.6F, -5.5F, 2.188F, 9.2F, 0.6F, NSWDU), PartPose.offsetAndRotation(17.6F, -7.0F, -25.0F, -3.1416F, -0.1963F, 1.5708F));
        under.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(399, 104).addBox(-1.094F, -4.6F, -5.5F, 2.188F, 9.2F, 0.6F, NSWDU), PartPose.offsetAndRotation(17.6F, -7.0F, -25.0F, -3.1416F, 0.1963F, 1.5708F));
        under.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(405, 104).addBox(-1.094F, -4.6F, -5.5F, 2.188F, 9.2F, 0.6F, NSWDU), PartPose.offsetAndRotation(17.6F, -7.0F, -25.0F, -3.1416F, 0.589F, 1.5708F));
        under.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(411, 104).addBox(-1.094F, -4.6F, -5.5F, 2.188F, 9.2F, 0.6F, NSWDU), PartPose.offsetAndRotation(17.6F, -7.0F, -25.0F, -3.1416F, 0.9817F, 1.5708F));
        under.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(417, 104).addBox(-1.094F, -4.6F, -5.5F, 2.188F, 9.2F, 0.6F, NSEDU), PartPose.offsetAndRotation(17.6F, -7.0F, -25.0F, -3.1416F, 1.3744F, 1.5708F));
        under.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(475, 104).addBox(-1.094F, -4.6F, -5.5F, 2.188F, 9.2F, 0.6F, NSWDU), PartPose.offsetAndRotation(17.6F, -7.0F, 25.0F, 0.0F, 1.3744F, -1.5708F));
        under.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(481, 104).addBox(-1.094F, -4.6F, -5.5F, 2.188F, 9.2F, 0.6F, NSDU), PartPose.offsetAndRotation(17.6F, -7.0F, 25.0F, 0.0F, 0.9817F, -1.5708F));
        under.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(487, 104).addBox(-1.094F, -4.6F, -5.5F, 2.188F, 9.2F, 0.6F, NSWDU), PartPose.offsetAndRotation(17.6F, -7.0F, 25.0F, 0.0F, 0.589F, -1.5708F));
        under.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(493, 104).addBox(-1.094F, -4.6F, -5.5F, 2.188F, 9.2F, 0.6F, NSWDU), PartPose.offsetAndRotation(17.6F, -7.0F, 25.0F, 0.0F, 0.1963F, -1.5708F));
        under.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(499, 104).addBox(-1.094F, -4.6F, -5.5F, 2.188F, 9.2F, 0.6F, NSWDU), PartPose.offsetAndRotation(17.6F, -7.0F, 25.0F, 0.0F, -0.1963F, -1.5708F));
        under.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(505, 104).addBox(-1.094F, -4.6F, -5.5F, 2.188F, 9.2F, 0.6F, NSWDU), PartPose.offsetAndRotation(17.6F, -7.0F, 25.0F, 0.0F, -0.589F, -1.5708F));
        under.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-1.094F, -4.6F, -5.5F, 2.188F, 9.2F, 0.6F, NSWDU), PartPose.offsetAndRotation(17.6F, -7.0F, 25.0F, 0.0F, -0.9817F, -1.5708F));
        under.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(6, 105).addBox(-1.094F, -4.6F, -5.5F, 2.188F, 9.2F, 0.6F, NSEDU), PartPose.offsetAndRotation(17.6F, -7.0F, 25.0F, 0.0F, -1.3744F, -1.5708F));
        under.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(64, 235).addBox(-15.0F, -8.4F, -21.4F, 15.0F, 2.6F, 0.3F, NSWDU)
            .texOffs(95, 235).addBox(0.0F, -8.4F, -21.4F, 15.0F, 2.6F, 0.3F, NSEDU)
            .texOffs(126, 235).addBox(-15.0F, -8.4F, 21.1F, 15.0F, 2.6F, 0.3F, NSWDU)
            .texOffs(157, 235).addBox(0.0F, -8.4F, 21.1F, 15.0F, 2.6F, 0.3F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        under.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(382, 198).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.6F, -3.6F, -17.4F, -2.7489F, 0.0F, 3.1416F));
        under.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(401, 198).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.6F, -3.6F, -17.4F, -1.9635F, 0.0F, 3.1416F));
        under.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(420, 198).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.6F, -3.6F, -17.4F, -1.1781F, 0.0F, 3.1416F));
        under.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(439, 198).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.6F, -3.6F, -17.4F, -0.3927F, 0.0F, 3.1416F));
        under.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(477, 198).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.6F, -3.6F, -17.4F, 1.1781F, 0.0F, -3.1416F));
        under.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(0, 202).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.6F, -3.6F, -17.4F, 1.9635F, 0.0F, -3.1416F));
        under.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(19, 202).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.6F, -3.6F, -17.4F, 2.7489F, 0.0F, -3.1416F));
        under.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(219, 218).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(21.5F, -3.6F, -17.4F, 0.0F, -1.5708F, 0.0F));
        under.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(227, 218).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(13.7F, -3.6F, -17.4F, 0.0F, 1.5708F, 0.0F));
        under.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(38, 202).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.6F, -3.6F, -8.7F, -2.7489F, 0.0F, 3.1416F));
        under.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(57, 202).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.6F, -3.6F, -8.7F, -1.9635F, 0.0F, 3.1416F));
        under.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(76, 202).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.6F, -3.6F, -8.7F, -1.1781F, 0.0F, 3.1416F));
        under.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(95, 202).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.6F, -3.6F, -8.7F, -0.3927F, 0.0F, 3.1416F));
        under.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(133, 202).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.6F, -3.6F, -8.7F, 1.1781F, 0.0F, -3.1416F));
        under.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(152, 202).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.6F, -3.6F, -8.7F, 1.9635F, 0.0F, -3.1416F));
        under.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(171, 202).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.6F, -3.6F, -8.7F, 2.7489F, 0.0F, -3.1416F));
        under.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(235, 218).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(21.5F, -3.6F, -8.7F, 0.0F, -1.5708F, 0.0F));
        under.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(243, 218).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(13.7F, -3.6F, -8.7F, 0.0F, 1.5708F, 0.0F));
        under.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(190, 202).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.6F, -3.6F, 0.0F, -2.7489F, 0.0F, 3.1416F));
        under.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(209, 202).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.6F, -3.6F, 0.0F, -1.9635F, 0.0F, 3.1416F));
        under.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(228, 202).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.6F, -3.6F, 0.0F, -1.1781F, 0.0F, 3.1416F));
        under.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(247, 202).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.6F, -3.6F, 0.0F, -0.3927F, 0.0F, 3.1416F));
        under.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(285, 202).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.6F, -3.6F, 0.0F, 1.1781F, 0.0F, -3.1416F));
        under.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(304, 202).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.6F, -3.6F, 0.0F, 1.9635F, 0.0F, -3.1416F));
        under.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(323, 202).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.6F, -3.6F, 0.0F, 2.7489F, 0.0F, -3.1416F));
        under.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(251, 218).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(21.5F, -3.6F, 0.0F, 0.0F, -1.5708F, 0.0F));
        under.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(259, 218).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(13.7F, -3.6F, 0.0F, 0.0F, 1.5708F, 0.0F));
        under.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(342, 202).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.6F, -3.6F, 8.7F, -2.7489F, 0.0F, 3.1416F));
        under.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(361, 202).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.6F, -3.6F, 8.7F, -1.9635F, 0.0F, 3.1416F));
        under.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(380, 202).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.6F, -3.6F, 8.7F, -1.1781F, 0.0F, 3.1416F));
        under.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(399, 202).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.6F, -3.6F, 8.7F, -0.3927F, 0.0F, 3.1416F));
        under.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(437, 202).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.6F, -3.6F, 8.7F, 1.1781F, 0.0F, -3.1416F));
        under.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(456, 202).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.6F, -3.6F, 8.7F, 1.9635F, 0.0F, -3.1416F));
        under.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(475, 202).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.6F, -3.6F, 8.7F, 2.7489F, 0.0F, -3.1416F));
        under.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(267, 218).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(21.5F, -3.6F, 8.7F, 0.0F, -1.5708F, 0.0F));
        under.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(275, 218).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(13.7F, -3.6F, 8.7F, 0.0F, 1.5708F, 0.0F));
        under.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(0, 206).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.6F, -3.6F, 17.4F, -2.7489F, 0.0F, 3.1416F));
        under.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(19, 206).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.6F, -3.6F, 17.4F, -1.9635F, 0.0F, 3.1416F));
        under.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(38, 206).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.6F, -3.6F, 17.4F, -1.1781F, 0.0F, 3.1416F));
        under.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(57, 206).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.6F, -3.6F, 17.4F, -0.3927F, 0.0F, 3.1416F));
        under.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(95, 206).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.6F, -3.6F, 17.4F, 1.1781F, 0.0F, -3.1416F));
        under.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(114, 206).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.6F, -3.6F, 17.4F, 1.9635F, 0.0F, -3.1416F));
        under.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(133, 206).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(17.6F, -3.6F, 17.4F, 2.7489F, 0.0F, -3.1416F));
        under.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(283, 218).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(21.5F, -3.6F, 17.4F, 0.0F, -1.5708F, 0.0F));
        under.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(291, 218).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(13.7F, -3.6F, 17.4F, 0.0F, 1.5708F, 0.0F));
        under.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(468, 252).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(21.2F, -10.4F, -8.0F, 0.0F, -1.5708F, 0.0F));
        under.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(474, 252).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(14.0F, -10.4F, -8.0F, 0.0F, 1.5708F, 0.0F));
        under.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(480, 252).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(21.2F, -10.4F, 8.0F, 0.0F, -1.5708F, 0.0F));
        under.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(486, 252).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(14.0F, -10.4F, 8.0F, 0.0F, 1.5708F, 0.0F));
        under.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(12, 105).addBox(-1.094F, -4.6F, -5.5F, 2.188F, 9.2F, 0.6F, NSWDU), PartPose.offsetAndRotation(-17.6F, -7.0F, -25.0F, -3.1416F, -1.3744F, 1.5708F));
        under.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(18, 105).addBox(-1.094F, -4.6F, -5.5F, 2.188F, 9.2F, 0.6F, NSDU), PartPose.offsetAndRotation(-17.6F, -7.0F, -25.0F, -3.1416F, -0.9817F, 1.5708F));
        under.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(24, 105).addBox(-1.094F, -4.6F, -5.5F, 2.188F, 9.2F, 0.6F, NSWDU), PartPose.offsetAndRotation(-17.6F, -7.0F, -25.0F, -3.1416F, -0.589F, 1.5708F));
        under.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(30, 105).addBox(-1.094F, -4.6F, -5.5F, 2.188F, 9.2F, 0.6F, NSWDU), PartPose.offsetAndRotation(-17.6F, -7.0F, -25.0F, -3.1416F, -0.1963F, 1.5708F));
        under.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(36, 105).addBox(-1.094F, -4.6F, -5.5F, 2.188F, 9.2F, 0.6F, NSWDU), PartPose.offsetAndRotation(-17.6F, -7.0F, -25.0F, -3.1416F, 0.1963F, 1.5708F));
        under.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(42, 105).addBox(-1.094F, -4.6F, -5.5F, 2.188F, 9.2F, 0.6F, NSWDU), PartPose.offsetAndRotation(-17.6F, -7.0F, -25.0F, -3.1416F, 0.589F, 1.5708F));
        under.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(48, 105).addBox(-1.094F, -4.6F, -5.5F, 2.188F, 9.2F, 0.6F, NSWDU), PartPose.offsetAndRotation(-17.6F, -7.0F, -25.0F, -3.1416F, 0.9817F, 1.5708F));
        under.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(54, 105).addBox(-1.094F, -4.6F, -5.5F, 2.188F, 9.2F, 0.6F, NSEDU), PartPose.offsetAndRotation(-17.6F, -7.0F, -25.0F, -3.1416F, 1.3744F, 1.5708F));
        under.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(60, 105).addBox(-1.094F, -4.6F, -5.5F, 2.188F, 9.2F, 0.6F, NSWDU), PartPose.offsetAndRotation(-17.6F, -7.0F, 25.0F, 0.0F, 1.3744F, -1.5708F));
        under.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(66, 105).addBox(-1.094F, -4.6F, -5.5F, 2.188F, 9.2F, 0.6F, NSDU), PartPose.offsetAndRotation(-17.6F, -7.0F, 25.0F, 0.0F, 0.9817F, -1.5708F));
        under.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(72, 105).addBox(-1.094F, -4.6F, -5.5F, 2.188F, 9.2F, 0.6F, NSWDU), PartPose.offsetAndRotation(-17.6F, -7.0F, 25.0F, 0.0F, 0.589F, -1.5708F));
        under.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(78, 105).addBox(-1.094F, -4.6F, -5.5F, 2.188F, 9.2F, 0.6F, NSWDU), PartPose.offsetAndRotation(-17.6F, -7.0F, 25.0F, 0.0F, 0.1963F, -1.5708F));
        under.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(84, 105).addBox(-1.094F, -4.6F, -5.5F, 2.188F, 9.2F, 0.6F, NSWDU), PartPose.offsetAndRotation(-17.6F, -7.0F, 25.0F, 0.0F, -0.1963F, -1.5708F));
        under.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(90, 105).addBox(-1.094F, -4.6F, -5.5F, 2.188F, 9.2F, 0.6F, NSWDU), PartPose.offsetAndRotation(-17.6F, -7.0F, 25.0F, 0.0F, -0.589F, -1.5708F));
        under.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(96, 105).addBox(-1.094F, -4.6F, -5.5F, 2.188F, 9.2F, 0.6F, NSWDU), PartPose.offsetAndRotation(-17.6F, -7.0F, 25.0F, 0.0F, -0.9817F, -1.5708F));
        under.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(102, 105).addBox(-1.094F, -4.6F, -5.5F, 2.188F, 9.2F, 0.6F, NSEDU), PartPose.offsetAndRotation(-17.6F, -7.0F, 25.0F, 0.0F, -1.3744F, -1.5708F));
        under.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(152, 206).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.6F, -3.6F, -17.4F, -2.7489F, 0.0F, 3.1416F));
        under.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(171, 206).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.6F, -3.6F, -17.4F, -1.9635F, 0.0F, 3.1416F));
        under.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(190, 206).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.6F, -3.6F, -17.4F, -1.1781F, 0.0F, 3.1416F));
        under.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(209, 206).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.6F, -3.6F, -17.4F, -0.3927F, 0.0F, 3.1416F));
        under.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(247, 206).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.6F, -3.6F, -17.4F, 1.1781F, 0.0F, -3.1416F));
        under.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(266, 206).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.6F, -3.6F, -17.4F, 1.9635F, 0.0F, -3.1416F));
        under.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(285, 206).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.6F, -3.6F, -17.4F, 2.7489F, 0.0F, -3.1416F));
        under.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(299, 218).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-13.7F, -3.6F, -17.4F, 0.0F, -1.5708F, 0.0F));
        under.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(307, 218).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-21.5F, -3.6F, -17.4F, 0.0F, 1.5708F, 0.0F));
        under.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(304, 206).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.6F, -3.6F, -8.7F, -2.7489F, 0.0F, 3.1416F));
        under.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(323, 206).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.6F, -3.6F, -8.7F, -1.9635F, 0.0F, 3.1416F));
        under.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(342, 206).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.6F, -3.6F, -8.7F, -1.1781F, 0.0F, 3.1416F));
        under.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(361, 206).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.6F, -3.6F, -8.7F, -0.3927F, 0.0F, 3.1416F));
        under.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(399, 206).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.6F, -3.6F, -8.7F, 1.1781F, 0.0F, -3.1416F));
        under.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(418, 206).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.6F, -3.6F, -8.7F, 1.9635F, 0.0F, -3.1416F));
        under.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(437, 206).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.6F, -3.6F, -8.7F, 2.7489F, 0.0F, -3.1416F));
        under.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(315, 218).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-13.7F, -3.6F, -8.7F, 0.0F, -1.5708F, 0.0F));
        under.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(323, 218).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-21.5F, -3.6F, -8.7F, 0.0F, 1.5708F, 0.0F));
        under.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(456, 206).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.6F, -3.6F, 0.0F, -2.7489F, 0.0F, 3.1416F));
        under.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(475, 206).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.6F, -3.6F, 0.0F, -1.9635F, 0.0F, 3.1416F));
        under.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(0, 210).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.6F, -3.6F, 0.0F, -1.1781F, 0.0F, 3.1416F));
        under.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(19, 210).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.6F, -3.6F, 0.0F, -0.3927F, 0.0F, 3.1416F));
        under.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(57, 210).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.6F, -3.6F, 0.0F, 1.1781F, 0.0F, -3.1416F));
        under.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(76, 210).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.6F, -3.6F, 0.0F, 1.9635F, 0.0F, -3.1416F));
        under.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(95, 210).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.6F, -3.6F, 0.0F, 2.7489F, 0.0F, -3.1416F));
        under.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(331, 218).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-13.7F, -3.6F, 0.0F, 0.0F, -1.5708F, 0.0F));
        under.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(339, 218).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-21.5F, -3.6F, 0.0F, 0.0F, 1.5708F, 0.0F));
        under.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(114, 210).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.6F, -3.6F, 8.7F, -2.7489F, 0.0F, 3.1416F));
        under.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(133, 210).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.6F, -3.6F, 8.7F, -1.9635F, 0.0F, 3.1416F));
        under.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(152, 210).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.6F, -3.6F, 8.7F, -1.1781F, 0.0F, 3.1416F));
        under.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(171, 210).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.6F, -3.6F, 8.7F, -0.3927F, 0.0F, 3.1416F));
        under.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(209, 210).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.6F, -3.6F, 8.7F, 1.1781F, 0.0F, -3.1416F));
        under.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(228, 210).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.6F, -3.6F, 8.7F, 1.9635F, 0.0F, -3.1416F));
        under.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(247, 210).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.6F, -3.6F, 8.7F, 2.7489F, 0.0F, -3.1416F));
        under.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(347, 218).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-13.7F, -3.6F, 8.7F, 0.0F, -1.5708F, 0.0F));
        under.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(355, 218).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-21.5F, -3.6F, 8.7F, 0.0F, 1.5708F, 0.0F));
        under.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(266, 210).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.6F, -3.6F, 17.4F, -2.7489F, 0.0F, 3.1416F));
        under.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(285, 210).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.6F, -3.6F, 17.4F, -1.9635F, 0.0F, 3.1416F));
        under.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(304, 210).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.6F, -3.6F, 17.4F, -1.1781F, 0.0F, 3.1416F));
        under.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(323, 210).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.6F, -3.6F, 17.4F, -0.3927F, 0.0F, 3.1416F));
        under.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(361, 210).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.6F, -3.6F, 17.4F, 1.1781F, 0.0F, -3.1416F));
        under.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(380, 210).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.6F, -3.6F, 17.4F, 1.9635F, 0.0F, -3.1416F));
        under.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(399, 210).addBox(-3.9F, -1.9F, -0.787F, 7.8F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-17.6F, -3.6F, 17.4F, 2.7489F, 0.0F, -3.1416F));
        under.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(363, 218).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-13.7F, -3.6F, 17.4F, 0.0F, -1.5708F, 0.0F));
        under.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(371, 218).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-21.5F, -3.6F, 17.4F, 0.0F, 1.5708F, 0.0F));
        under.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(492, 252).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-14.0F, -10.4F, -8.0F, 0.0F, -1.5708F, 0.0F));
        under.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(498, 252).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-21.2F, -10.4F, -8.0F, 0.0F, 1.5708F, 0.0F));
        under.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(504, 252).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-14.0F, -10.4F, 8.0F, 0.0F, -1.5708F, 0.0F));
        under.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(0, 253).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-21.2F, -10.4F, 8.0F, 0.0F, 1.5708F, 0.0F));
        under.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(170, 42).addBox(-1.6789F, -10.6F, -1.7F, 3.3578F, 10.6F, 3.4F, D), PartPose.offsetAndRotation(0.0F, -12.7F, 0.0F, -1.5708F, 0.1571F, 0.0F));
        under.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(56, 43).addBox(-1.6789F, -10.6F, -1.7F, 3.3578F, 10.6F, 3.4F, D), PartPose.offsetAndRotation(0.0F, -12.7F, 0.0F, -1.5708F, 0.4712F, 0.0F));
        under.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(487, 52).addBox(-1.6789F, -10.6F, -1.7F, 3.3578F, 10.6F, 3.4F, D), PartPose.offsetAndRotation(0.0F, -12.7F, 0.0F, -1.5708F, 0.7854F, 0.0F));
        under.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(370, 53).addBox(-1.6789F, -10.6F, -1.7F, 3.3578F, 10.6F, 3.4F, D), PartPose.offsetAndRotation(0.0F, -12.7F, 0.0F, -1.5708F, 1.0996F, 0.0F));
        under.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(384, 53).addBox(-1.6789F, -10.6F, -1.7F, 3.3578F, 10.6F, 3.4F, D), PartPose.offsetAndRotation(0.0F, -12.7F, 0.0F, -1.5708F, 1.4137F, 0.0F));
        under.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(272, 54).addBox(-1.6789F, -10.6F, -1.7F, 3.3578F, 10.6F, 3.4F, D), PartPose.offsetAndRotation(0.0F, -12.7F, 0.0F, 1.5708F, 1.4137F, 3.1416F));
        under.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(286, 54).addBox(-1.6789F, -10.6F, -1.7F, 3.3578F, 10.6F, 3.4F, D), PartPose.offsetAndRotation(0.0F, -12.7F, 0.0F, 1.5708F, 1.0996F, 3.1416F));
        under.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(300, 54).addBox(-1.6789F, -10.6F, -1.7F, 3.3578F, 10.6F, 3.4F, D), PartPose.offsetAndRotation(0.0F, -12.7F, 0.0F, 1.5708F, 0.7854F, 3.1416F));
        under.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(314, 54).addBox(-1.6789F, -10.6F, -1.7F, 3.3578F, 10.6F, 3.4F, D), PartPose.offsetAndRotation(0.0F, -12.7F, 0.0F, 1.5708F, 0.4712F, 3.1416F));
        under.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(328, 54).addBox(-1.6789F, -10.6F, -1.7F, 3.3578F, 10.6F, 3.4F, D), PartPose.offsetAndRotation(0.0F, -12.7F, 0.0F, 1.5708F, 0.1571F, 3.1416F));
        under.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(342, 54).addBox(-1.6789F, -10.6F, -1.7F, 3.3578F, 10.6F, 3.4F, D), PartPose.offsetAndRotation(0.0F, -12.7F, 0.0F, 1.5708F, -0.1571F, -3.1416F));
        under.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(356, 54).addBox(-1.6789F, -10.6F, -1.7F, 3.3578F, 10.6F, 3.4F, D), PartPose.offsetAndRotation(0.0F, -12.7F, 0.0F, 1.5708F, -0.4712F, -3.1416F));
        under.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(398, 54).addBox(-1.6789F, -10.6F, -1.7F, 3.3578F, 10.6F, 3.4F, D), PartPose.offsetAndRotation(0.0F, -12.7F, 0.0F, 1.5708F, -0.7854F, -3.1416F));
        under.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(412, 54).addBox(-1.6789F, -10.6F, -1.7F, 3.3578F, 10.6F, 3.4F, D), PartPose.offsetAndRotation(0.0F, -12.7F, 0.0F, 1.5708F, -1.0996F, -3.1416F));
        under.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(426, 54).addBox(-1.6789F, -10.6F, -1.7F, 3.3578F, 10.6F, 3.4F, D), PartPose.offsetAndRotation(0.0F, -12.7F, 0.0F, 1.5708F, -1.4137F, -3.1416F));
        under.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(440, 54).addBox(-1.6789F, -10.6F, -1.7F, 3.3578F, 10.6F, 3.4F, D), PartPose.offsetAndRotation(0.0F, -12.7F, 0.0F, -1.5708F, -1.4137F, 0.0F));
        under.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(454, 54).addBox(-1.6789F, -10.6F, -1.7F, 3.3578F, 10.6F, 3.4F, D), PartPose.offsetAndRotation(0.0F, -12.7F, 0.0F, -1.5708F, -1.0996F, 0.0F));
        under.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(468, 54).addBox(-1.6789F, -10.6F, -1.7F, 3.3578F, 10.6F, 3.4F, D), PartPose.offsetAndRotation(0.0F, -12.7F, 0.0F, -1.5708F, -0.7854F, 0.0F));
        under.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(184, 56).addBox(-1.6789F, -10.6F, -1.7F, 3.3578F, 10.6F, 3.4F, D), PartPose.offsetAndRotation(0.0F, -12.7F, 0.0F, -1.5708F, -0.4712F, 0.0F));
        under.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(198, 56).addBox(-1.6789F, -10.6F, -1.7F, 3.3578F, 10.6F, 3.4F, D), PartPose.offsetAndRotation(0.0F, -12.7F, 0.0F, -1.5708F, -0.1571F, 0.0F));
        under.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(200, 0).addBox(-11.0F, -11.0F, 0.0F, 22.0F, 22.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -11.0F, 0.0F, 1.5708F, 0.0F, 0.0F));
        under.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(244, 0).addBox(-11.0F, -11.0F, 0.0F, 22.0F, 22.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -14.4F, 0.0F, -1.5708F, 0.0F, 0.0F));
        under.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(168, 70).addBox(-1.7739F, -11.2F, -0.6F, 3.5478F, 11.2F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -12.6F, 0.0F, -1.5708F, 0.1571F, 0.0F));
        under.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(178, 71).addBox(-1.7739F, -11.2F, -0.6F, 3.5478F, 11.2F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -12.6F, 0.0F, -1.5708F, 0.4712F, 0.0F));
    }

    private static void under2(PartDefinition root) {
        PartDefinition under = root.getChild("under");
        under.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(188, 71).addBox(-1.7739F, -11.2F, -0.6F, 3.5478F, 11.2F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -12.6F, 0.0F, -1.5708F, 0.7854F, 0.0F));
        under.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(198, 71).addBox(-1.7739F, -11.2F, -0.6F, 3.5478F, 11.2F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -12.6F, 0.0F, -1.5708F, 1.0996F, 0.0F));
        under.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(0, 72).addBox(-1.7739F, -11.2F, -0.6F, 3.5478F, 11.2F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -12.6F, 0.0F, -1.5708F, 1.4137F, 0.0F));
        under.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(10, 72).addBox(-1.7739F, -11.2F, -0.6F, 3.5478F, 11.2F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -12.6F, 0.0F, 1.5708F, 1.4137F, 3.1416F));
        under.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(20, 72).addBox(-1.7739F, -11.2F, -0.6F, 3.5478F, 11.2F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -12.6F, 0.0F, 1.5708F, 1.0996F, 3.1416F));
        under.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(30, 72).addBox(-1.7739F, -11.2F, -0.6F, 3.5478F, 11.2F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -12.6F, 0.0F, 1.5708F, 0.7854F, 3.1416F));
        under.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(40, 72).addBox(-1.7739F, -11.2F, -0.6F, 3.5478F, 11.2F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -12.6F, 0.0F, 1.5708F, 0.4712F, 3.1416F));
        under.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(50, 72).addBox(-1.7739F, -11.2F, -0.6F, 3.5478F, 11.2F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -12.6F, 0.0F, 1.5708F, 0.1571F, 3.1416F));
        under.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(482, 81).addBox(-1.7739F, -11.2F, -0.6F, 3.5478F, 11.2F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -12.6F, 0.0F, 1.5708F, -0.1571F, -3.1416F));
        under.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(492, 81).addBox(-1.7739F, -11.2F, -0.6F, 3.5478F, 11.2F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -12.6F, 0.0F, 1.5708F, -0.4712F, -3.1416F));
        under.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(502, 81).addBox(-1.7739F, -11.2F, -0.6F, 3.5478F, 11.2F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -12.6F, 0.0F, 1.5708F, -0.7854F, -3.1416F));
        under.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(329, 82).addBox(-1.7739F, -11.2F, -0.6F, 3.5478F, 11.2F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -12.6F, 0.0F, 1.5708F, -1.0996F, -3.1416F));
        under.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(339, 82).addBox(-1.7739F, -11.2F, -0.6F, 3.5478F, 11.2F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -12.6F, 0.0F, 1.5708F, -1.4137F, -3.1416F));
        under.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(349, 82).addBox(-1.7739F, -11.2F, -0.6F, 3.5478F, 11.2F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -12.6F, 0.0F, -1.5708F, -1.4137F, 0.0F));
        under.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(359, 82).addBox(-1.7739F, -11.2F, -0.6F, 3.5478F, 11.2F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -12.6F, 0.0F, -1.5708F, -1.0996F, 0.0F));
        under.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(369, 82).addBox(-1.7739F, -11.2F, -0.6F, 3.5478F, 11.2F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -12.6F, 0.0F, -1.5708F, -0.7854F, 0.0F));
        under.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(379, 82).addBox(-1.7739F, -11.2F, -0.6F, 3.5478F, 11.2F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -12.6F, 0.0F, -1.5708F, -0.4712F, 0.0F));
        under.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(389, 82).addBox(-1.7739F, -11.2F, -0.6F, 3.5478F, 11.2F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -12.6F, 0.0F, -1.5708F, -0.1571F, 0.0F));
        under.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(106, 0).addBox(-11.75F, -11.75F, 0.0F, 23.5F, 23.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -12.0F, 0.0F, 1.5708F, 0.0F, 0.0F));
        under.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(153, 0).addBox(-11.75F, -11.75F, 0.0F, 23.5F, 23.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -13.2F, 0.0F, -1.5708F, 0.0F, 0.0F));
        PartDefinition under_detail = under.addOrReplaceChild("detail", CubeListBuilder.create(), PartPose.ZERO);
        under_detail.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(36, 244).addBox(-3.6F, -1.4F, -0.5799F, 7.2F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(17.6F, -10.4F, -8.0F, -2.7489F, 0.0F, 3.1416F));
        under_detail.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(53, 244).addBox(-3.6F, -1.4F, -0.5799F, 7.2F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(17.6F, -10.4F, -8.0F, -1.9635F, 0.0F, 3.1416F));
        under_detail.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(70, 244).addBox(-3.6F, -1.4F, -0.5799F, 7.2F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(17.6F, -10.4F, -8.0F, -1.1781F, 0.0F, 3.1416F));
        under_detail.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(87, 244).addBox(-3.6F, -1.4F, -0.5799F, 7.2F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(17.6F, -10.4F, -8.0F, -0.3927F, 0.0F, 3.1416F));
        under_detail.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(104, 244).addBox(-3.6F, -1.4F, -0.5799F, 7.2F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(17.6F, -10.4F, -8.0F, 0.3927F, 0.0F, -3.1416F));
        under_detail.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(121, 244).addBox(-3.6F, -1.4F, -0.5799F, 7.2F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(17.6F, -10.4F, -8.0F, 1.1781F, 0.0F, -3.1416F));
        under_detail.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(138, 244).addBox(-3.6F, -1.4F, -0.5799F, 7.2F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(17.6F, -10.4F, -8.0F, 1.9635F, 0.0F, -3.1416F));
        under_detail.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(155, 244).addBox(-3.6F, -1.4F, -0.5799F, 7.2F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(17.6F, -10.4F, -8.0F, 2.7489F, 0.0F, -3.1416F));
        under_detail.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(172, 244).addBox(-3.6F, -1.4F, -0.5799F, 7.2F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(17.6F, -10.4F, 8.0F, -2.7489F, 0.0F, 3.1416F));
        under_detail.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(189, 244).addBox(-3.6F, -1.4F, -0.5799F, 7.2F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(17.6F, -10.4F, 8.0F, -1.9635F, 0.0F, 3.1416F));
        under_detail.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(206, 246).addBox(-3.6F, -1.4F, -0.5799F, 7.2F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(17.6F, -10.4F, 8.0F, -1.1781F, 0.0F, 3.1416F));
        under_detail.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(223, 246).addBox(-3.6F, -1.4F, -0.5799F, 7.2F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(17.6F, -10.4F, 8.0F, -0.3927F, 0.0F, 3.1416F));
        under_detail.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(240, 246).addBox(-3.6F, -1.4F, -0.5799F, 7.2F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(17.6F, -10.4F, 8.0F, 0.3927F, 0.0F, -3.1416F));
        under_detail.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(257, 246).addBox(-3.6F, -1.4F, -0.5799F, 7.2F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(17.6F, -10.4F, 8.0F, 1.1781F, 0.0F, -3.1416F));
        under_detail.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(274, 246).addBox(-3.6F, -1.4F, -0.5799F, 7.2F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(17.6F, -10.4F, 8.0F, 1.9635F, 0.0F, -3.1416F));
        under_detail.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(291, 246).addBox(-3.6F, -1.4F, -0.5799F, 7.2F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(17.6F, -10.4F, 8.0F, 2.7489F, 0.0F, -3.1416F));
        under_detail.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(308, 246).addBox(-3.6F, -1.4F, -0.5799F, 7.2F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(-17.6F, -10.4F, -8.0F, -2.7489F, 0.0F, 3.1416F));
        under_detail.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(325, 246).addBox(-3.6F, -1.4F, -0.5799F, 7.2F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(-17.6F, -10.4F, -8.0F, -1.9635F, 0.0F, 3.1416F));
        under_detail.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(342, 246).addBox(-3.6F, -1.4F, -0.5799F, 7.2F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(-17.6F, -10.4F, -8.0F, -1.1781F, 0.0F, 3.1416F));
        under_detail.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(359, 246).addBox(-3.6F, -1.4F, -0.5799F, 7.2F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(-17.6F, -10.4F, -8.0F, -0.3927F, 0.0F, 3.1416F));
        under_detail.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(376, 246).addBox(-3.6F, -1.4F, -0.5799F, 7.2F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(-17.6F, -10.4F, -8.0F, 0.3927F, 0.0F, -3.1416F));
        under_detail.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(393, 246).addBox(-3.6F, -1.4F, -0.5799F, 7.2F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(-17.6F, -10.4F, -8.0F, 1.1781F, 0.0F, -3.1416F));
        under_detail.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(410, 246).addBox(-3.6F, -1.4F, -0.5799F, 7.2F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(-17.6F, -10.4F, -8.0F, 1.9635F, 0.0F, -3.1416F));
        under_detail.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(427, 246).addBox(-3.6F, -1.4F, -0.5799F, 7.2F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(-17.6F, -10.4F, -8.0F, 2.7489F, 0.0F, -3.1416F));
        under_detail.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(444, 246).addBox(-3.6F, -1.4F, -0.5799F, 7.2F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(-17.6F, -10.4F, 8.0F, -2.7489F, 0.0F, 3.1416F));
        under_detail.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(461, 246).addBox(-3.6F, -1.4F, -0.5799F, 7.2F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(-17.6F, -10.4F, 8.0F, -1.9635F, 0.0F, 3.1416F));
        under_detail.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(478, 246).addBox(-3.6F, -1.4F, -0.5799F, 7.2F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(-17.6F, -10.4F, 8.0F, -1.1781F, 0.0F, 3.1416F));
        under_detail.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(495, 246).addBox(-3.6F, -1.4F, -0.5799F, 7.2F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(-17.6F, -10.4F, 8.0F, -0.3927F, 0.0F, 3.1416F));
        under_detail.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(0, 247).addBox(-3.6F, -1.4F, -0.5799F, 7.2F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(-17.6F, -10.4F, 8.0F, 0.3927F, 0.0F, -3.1416F));
        under_detail.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(17, 247).addBox(-3.6F, -1.4F, -0.5799F, 7.2F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(-17.6F, -10.4F, 8.0F, 1.1781F, 0.0F, -3.1416F));
        under_detail.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(34, 247).addBox(-3.6F, -1.4F, -0.5799F, 7.2F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(-17.6F, -10.4F, 8.0F, 1.9635F, 0.0F, -3.1416F));
        under_detail.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(51, 247).addBox(-3.6F, -1.4F, -0.5799F, 7.2F, 1.4F, 1.1598F, D), PartPose.offsetAndRotation(-17.6F, -10.4F, 8.0F, 2.7489F, 0.0F, -3.1416F));
        under_detail.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(21, 178).addBox(12.0F, 12.0F, -13.4F, 1.2F, 4.0F, 0.8F, CubeDeformation.NONE)
            .texOffs(25, 178).addBox(12.0F, -16.0F, -13.4F, 1.2F, 4.0F, 0.8F, CubeDeformation.NONE)
            .texOffs(29, 178).addBox(-13.2F, 12.0F, -13.4F, 1.2F, 4.0F, 0.8F, CubeDeformation.NONE)
            .texOffs(33, 178).addBox(-13.2F, -16.0F, -13.4F, 1.2F, 4.0F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
    }

    private static void wheelFl(PartDefinition root) {
        PartDefinition wheel_fl = root.addOrReplaceChild("wheel_fl", CubeListBuilder.create(), PartPose.offset(17.6F, 17.0F, -25.0F));
        wheel_fl.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(241, 130).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.9172F, 0.0F, 3.1416F));
        wheel_fl.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(259, 130).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.4684F, 0.0F, 3.1416F));
        wheel_fl.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(277, 130).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.0196F, 0.0F, 3.1416F));
        wheel_fl.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(295, 130).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 3.1416F));
        wheel_fl.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(313, 130).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.122F, 0.0F, 3.1416F));
        wheel_fl.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(331, 130).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.6732F, 0.0F, 3.1416F));
        wheel_fl.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(349, 130).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.2244F, 0.0F, 3.1416F));
        wheel_fl.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(367, 136).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.2244F, 0.0F, -3.1416F));
        wheel_fl.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(385, 136).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6732F, 0.0F, -3.1416F));
        wheel_fl.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(403, 136).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.122F, 0.0F, -3.1416F));
        wheel_fl.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(421, 136).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, -3.1416F));
        wheel_fl.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(439, 136).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.0196F, 0.0F, -3.1416F));
        wheel_fl.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(457, 136).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.4684F, 0.0F, -3.1416F));
        wheel_fl.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(475, 136).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.9172F, 0.0F, -3.1416F));
        wheel_fl.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(179, 95).addBox(-4.75F, -4.75F, 0.0F, 9.5F, 9.5F, 0.0F, N), PartPose.offsetAndRotation(3.4F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(198, 95).addBox(-4.75F, -4.75F, 0.0F, 9.5F, 9.5F, 0.0F, N), PartPose.offsetAndRotation(-3.4F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(423, 113).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(3.45F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(441, 113).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(-3.45F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
    }

    private static void wheelRl(PartDefinition root) {
        PartDefinition wheel_rl = root.addOrReplaceChild("wheel_rl", CubeListBuilder.create()
            .texOffs(243, 252).addBox(-1.3F, -5.5F, -0.75F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offset(17.6F, 17.0F, 25.0F));
        wheel_rl.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(493, 136).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.9172F, 0.0F, 3.1416F));
        wheel_rl.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(0, 137).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.4684F, 0.0F, 3.1416F));
        wheel_rl.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(18, 137).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.0196F, 0.0F, 3.1416F));
        wheel_rl.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(36, 137).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 3.1416F));
        wheel_rl.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(54, 137).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.122F, 0.0F, 3.1416F));
        wheel_rl.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(72, 137).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.6732F, 0.0F, 3.1416F));
        wheel_rl.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(90, 137).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.2244F, 0.0F, 3.1416F));
        wheel_rl.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(108, 137).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.2244F, 0.0F, -3.1416F));
        wheel_rl.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(126, 137).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6732F, 0.0F, -3.1416F));
        wheel_rl.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(144, 137).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.122F, 0.0F, -3.1416F));
        wheel_rl.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(162, 137).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, -3.1416F));
        wheel_rl.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(180, 137).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.0196F, 0.0F, -3.1416F));
        wheel_rl.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(198, 137).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.4684F, 0.0F, -3.1416F));
        wheel_rl.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(216, 137).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.9172F, 0.0F, -3.1416F));
        wheel_rl.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(217, 95).addBox(-4.75F, -4.75F, 0.0F, 9.5F, 9.5F, 0.0F, N), PartPose.offsetAndRotation(3.4F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(317, 95).addBox(-4.75F, -4.75F, 0.0F, 9.5F, 9.5F, 0.0F, N), PartPose.offsetAndRotation(-3.4F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(120, 114).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(3.45F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(138, 114).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(-3.45F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(243, 252).addBox(16.3F, -12.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(-17.6F, -6.4378F, -25.1506F, -0.5236F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(243, 252).addBox(16.3F, -12.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(-17.6F, -18.1506F, -18.5622F, -1.0472F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(243, 252).addBox(16.3F, -12.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(-17.6F, -25.0F, -7.0F, -1.5708F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(243, 252).addBox(16.3F, -12.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(-17.6F, -25.1506F, 6.4378F, -2.0944F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(243, 252).addBox(16.3F, -12.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(-17.6F, -18.5622F, 18.1506F, -2.618F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(243, 252).addBox(16.3F, -12.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(-17.6F, -7.0F, 25.0F, -3.1416F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(243, 252).addBox(16.3F, -12.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(-17.6F, 6.4378F, 25.1506F, 2.618F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(243, 252).addBox(16.3F, -12.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(-17.6F, 18.1506F, 18.5622F, 2.0944F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(243, 252).addBox(16.3F, -12.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(-17.6F, 25.0F, 7.0F, 1.5708F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(243, 252).addBox(16.3F, -12.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(-17.6F, 25.1506F, -6.4378F, 1.0472F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(243, 252).addBox(16.3F, -12.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(-17.6F, 18.5622F, -18.1506F, 0.5236F, 0.0F, 0.0F));
    }

    private static void underPaint(PartDefinition root) {
        PartDefinition under_paint = root.addOrReplaceChild("under_paint", CubeListBuilder.create()
            .texOffs(481, 172).addBox(14.8F, -8.8F, -19.75F, 5.6F, 4.2F, 0.0F, N)
            .texOffs(0, 173).addBox(-20.4F, -8.8F, -19.75F, 5.6F, 4.2F, 0.0F, N)
            .texOffs(201, 168).addBox(-7.0F, -9.6F, -11.0F, 14.0F, 4.6F, 0.0F, N), PartPose.offset(0.0F, 24.0F, 0.0F));
        under_paint.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(403, 162).addBox(-18.95F, -2.1F, 0.0F, 37.9F, 4.2F, 0.0F, N), PartPose.offsetAndRotation(14.0F, -6.7F, 0.0F, 0.0F, 1.5708F, 0.0F));
        under_paint.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(493, 172).addBox(-2.8F, -2.1F, 0.0F, 5.6F, 4.2F, 0.0F, N), PartPose.offsetAndRotation(17.6F, -6.7F, 19.75F, -3.1416F, 0.0F, 3.1416F));
        under_paint.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(0, 163).addBox(-18.95F, -2.1F, 0.0F, 37.9F, 4.2F, 0.0F, N), PartPose.offsetAndRotation(21.2F, -6.7F, 0.0F, 0.0F, -1.5708F, 0.0F));
        under_paint.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(348, 150).addBox(-19.11F, -2.96F, 0.0F, 38.22F, 5.92F, 0.0F, N), PartPose.offsetAndRotation(17.6F, -9.6F, 0.0F, -1.5708F, 1.5708F, 0.0F));
        under_paint.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(76, 163).addBox(-18.95F, -2.1F, 0.0F, 37.9F, 4.2F, 0.0F, N), PartPose.offsetAndRotation(-21.2F, -6.7F, 0.0F, 0.0F, 1.5708F, 0.0F));
        under_paint.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(12, 173).addBox(-2.8F, -2.1F, 0.0F, 5.6F, 4.2F, 0.0F, N), PartPose.offsetAndRotation(-17.6F, -6.7F, 19.75F, -3.1416F, 0.0F, 3.1416F));
        under_paint.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(152, 163).addBox(-18.95F, -2.1F, 0.0F, 37.9F, 4.2F, 0.0F, N), PartPose.offsetAndRotation(-14.0F, -6.7F, 0.0F, 0.0F, -1.5708F, 0.0F));
        under_paint.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(425, 150).addBox(-19.11F, -2.96F, 0.0F, 38.22F, 5.92F, 0.0F, N), PartPose.offsetAndRotation(-17.6F, -9.6F, 0.0F, -1.5708F, 1.5708F, 0.0F));
        under_paint.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(424, 237).addBox(-7.0F, -1.2806F, 0.0F, 14.0F, 2.5612F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -10.6F, -10.2F, -0.6747F, 0.0F, 0.0F));
        under_paint.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(502, 249).addBox(-2.3F, -1.4142F, 0.0F, 4.6F, 2.8284F, 0.0F, N), PartPose.offsetAndRotation(-8.0F, -7.3F, -10.0F, 0.7854F, 0.0F, 1.5708F));
        under_paint.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(282, 222).addBox(-1.4142F, -1.51F, 0.0F, 2.8284F, 3.0199F, 0.0F, N), PartPose.offsetAndRotation(-7.2F, -10.6F, -9.2F, -0.847F, 0.7854F, 0.0F));
        under_paint.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(293, 163).addBox(-9.0F, -2.3F, 0.0F, 18.0F, 4.6F, 0.0F, N), PartPose.offsetAndRotation(-9.0F, -7.3F, 0.0F, 0.0F, 1.5708F, 0.0F));
        under_paint.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(92, 232).addBox(-9.0F, -1.2806F, 0.0F, 18.0F, 2.5612F, 0.0F, N), PartPose.offsetAndRotation(-8.2F, -10.6F, 0.0F, -0.6747F, 1.5708F, 0.0F));
        under_paint.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(33, 250).addBox(-2.3F, -1.4142F, 0.0F, 4.6F, 2.8284F, 0.0F, N), PartPose.offsetAndRotation(-8.0F, -7.3F, 10.0F, 2.3562F, 0.0F, 1.5708F));
        under_paint.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(288, 222).addBox(-1.4142F, -1.51F, 0.0F, 2.8284F, 3.0199F, 0.0F, N), PartPose.offsetAndRotation(-7.2F, -10.6F, 9.2F, 2.2946F, 0.7854F, 3.1416F));
        under_paint.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(229, 168).addBox(-7.0F, -2.3F, 0.0F, 14.0F, 4.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -7.3F, 11.0F, -3.1416F, 0.0F, 3.1416F));
        under_paint.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(452, 237).addBox(-7.0F, -1.2806F, 0.0F, 14.0F, 2.5612F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -10.6F, 10.2F, 2.4669F, 0.0F, 3.1416F));
        under_paint.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(43, 250).addBox(-2.3F, -1.4142F, 0.0F, 4.6F, 2.8284F, 0.0F, N), PartPose.offsetAndRotation(8.0F, -7.3F, 10.0F, -2.3562F, 0.0F, 1.5708F));
        under_paint.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(294, 222).addBox(-1.4142F, -1.51F, 0.0F, 2.8284F, 3.0199F, 0.0F, N), PartPose.offsetAndRotation(7.2F, -10.6F, 9.2F, 2.2946F, -0.7854F, -3.1416F));
        under_paint.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(403, 167).addBox(-9.0F, -2.3F, 0.0F, 18.0F, 4.6F, 0.0F, N), PartPose.offsetAndRotation(9.0F, -7.3F, 0.0F, 0.0F, -1.5708F, 0.0F));
        under_paint.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(128, 232).addBox(-9.0F, -1.2806F, 0.0F, 18.0F, 2.5612F, 0.0F, N), PartPose.offsetAndRotation(8.2F, -10.6F, 0.0F, -0.6747F, -1.5708F, 0.0F));
        under_paint.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(53, 250).addBox(-2.3F, -1.4142F, 0.0F, 4.6F, 2.8284F, 0.0F, N), PartPose.offsetAndRotation(8.0F, -7.3F, -10.0F, -0.7854F, 0.0F, 1.5708F));
        under_paint.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(300, 222).addBox(-1.4142F, -1.51F, 0.0F, 2.8284F, 3.0199F, 0.0F, N), PartPose.offsetAndRotation(7.2F, -10.6F, -9.2F, -0.847F, -0.7854F, 0.0F));
        under_paint.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(370, 38).addBox(-9.4F, -7.4F, 0.0F, 18.8F, 14.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -11.6F, 0.0F, -1.5708F, 1.5708F, 0.0F));
        under_paint.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(200, 22).addBox(-11.0F, -9.0F, 0.0F, 22.0F, 18.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -5.0F, 0.0F, 1.5708F, 1.5708F, 0.0F));
        under_paint.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(0, 85).addBox(-5.4939F, -2.2F, -2.6F, 10.9877F, 4.4F, 5.2F, NSWDU), PartPose.offsetAndRotation(10.7F, -7.7F, -9.45F, 3.0819F, -0.8289F, -3.0607F));
        under_paint.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(442, 93).addBox(-5.4939F, -2.2F, -2.6F, 10.9877F, 4.4F, 5.2F, NSWDU), PartPose.offsetAndRotation(10.7F, -7.7F, 9.45F, -3.0819F, 0.8289F, -3.0607F));
        under_paint.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(251, 94).addBox(-5.4939F, -2.2F, -2.6F, 10.9877F, 4.4F, 5.2F, NSWDU), PartPose.offsetAndRotation(-10.7F, -7.7F, -9.45F, 0.0597F, -0.8289F, -0.0809F));
        under_paint.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(284, 94).addBox(-5.4939F, -2.2F, -2.6F, 10.9877F, 4.4F, 5.2F, NSWDU), PartPose.offsetAndRotation(-10.7F, -7.7F, 9.45F, -0.0597F, 0.8289F, -0.0809F));
        PartDefinition under_paint_detail = under_paint.addOrReplaceChild("detail", CubeListBuilder.create(), PartPose.ZERO);
        under_paint_detail.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(372, 271).addBox(-2.8F, -0.5122F, 0.0F, 5.6F, 1.0245F, 0.0F, N), PartPose.offsetAndRotation(17.6F, -9.2F, -19.43F, -0.6747F, 0.0F, 0.0F));
        under_paint_detail.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(250, 273).addBox(-2.1F, -0.5657F, 0.0F, 4.2F, 1.1314F, 0.0F, N), PartPose.offsetAndRotation(14.4F, -6.7F, -19.35F, 0.7854F, 0.0F, 1.5708F));
        under_paint_detail.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(416, 273).addBox(-0.5657F, -0.604F, 0.0F, 1.1314F, 1.208F, 0.0F, N), PartPose.offsetAndRotation(14.72F, -9.2F, -19.03F, -0.847F, 0.7854F, 0.0F));
        under_paint_detail.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(81, 256).addBox(-18.95F, -0.5122F, 0.0F, 37.9F, 1.0245F, 0.0F, N), PartPose.offsetAndRotation(14.32F, -9.2F, 0.0F, -0.6747F, 1.5708F, 0.0F));
        under_paint_detail.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(259, 273).addBox(-2.1F, -0.5657F, 0.0F, 4.2F, 1.1314F, 0.0F, N), PartPose.offsetAndRotation(14.4F, -6.7F, 19.35F, 2.3562F, 0.0F, 1.5708F));
        under_paint_detail.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(419, 273).addBox(-0.5657F, -0.604F, 0.0F, 1.1314F, 1.208F, 0.0F, N), PartPose.offsetAndRotation(14.72F, -9.2F, 19.03F, 2.2946F, 0.7854F, -3.1416F));
        under_paint_detail.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(384, 271).addBox(-2.8F, -0.5122F, 0.0F, 5.6F, 1.0245F, 0.0F, N), PartPose.offsetAndRotation(17.6F, -9.2F, 19.43F, 2.4669F, 0.0F, 3.1416F));
        under_paint_detail.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(268, 273).addBox(-2.1F, -0.5657F, 0.0F, 4.2F, 1.1314F, 0.0F, N), PartPose.offsetAndRotation(20.8F, -6.7F, 19.35F, -2.3562F, 0.0F, 1.5708F));
        under_paint_detail.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(422, 273).addBox(-0.5657F, -0.604F, 0.0F, 1.1314F, 1.208F, 0.0F, N), PartPose.offsetAndRotation(20.48F, -9.2F, 19.03F, 2.2946F, -0.7854F, 3.1416F));
        under_paint_detail.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(352, 257).addBox(-18.95F, -0.5122F, 0.0F, 37.9F, 1.0245F, 0.0F, N), PartPose.offsetAndRotation(20.88F, -9.2F, 0.0F, -0.6747F, -1.5708F, 0.0F));
        under_paint_detail.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(277, 273).addBox(-2.1F, -0.5657F, 0.0F, 4.2F, 1.1314F, 0.0F, N), PartPose.offsetAndRotation(20.8F, -6.7F, -19.35F, -0.7854F, 0.0F, 1.5708F));
        under_paint_detail.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(425, 273).addBox(-0.5657F, -0.604F, 0.0F, 1.1314F, 1.208F, 0.0F, N), PartPose.offsetAndRotation(20.48F, -9.2F, -19.03F, -0.847F, -0.7854F, 0.0F));
        under_paint_detail.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(396, 271).addBox(-2.8F, -0.5122F, 0.0F, 5.6F, 1.0245F, 0.0F, N), PartPose.offsetAndRotation(-17.6F, -9.2F, -19.43F, -0.6747F, 0.0F, 0.0F));
        under_paint_detail.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(286, 273).addBox(-2.1F, -0.5657F, 0.0F, 4.2F, 1.1314F, 0.0F, N), PartPose.offsetAndRotation(-20.8F, -6.7F, -19.35F, 0.7854F, 0.0F, 1.5708F));
        under_paint_detail.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(428, 273).addBox(-0.5657F, -0.604F, 0.0F, 1.1314F, 1.208F, 0.0F, N), PartPose.offsetAndRotation(-20.48F, -9.2F, -19.03F, -0.847F, 0.7854F, 0.0F));
        under_paint_detail.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(428, 257).addBox(-18.95F, -0.5122F, 0.0F, 37.9F, 1.0245F, 0.0F, N), PartPose.offsetAndRotation(-20.88F, -9.2F, 0.0F, -0.6747F, 1.5708F, 0.0F));
        under_paint_detail.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(295, 273).addBox(-2.1F, -0.5657F, 0.0F, 4.2F, 1.1314F, 0.0F, N), PartPose.offsetAndRotation(-20.8F, -6.7F, 19.35F, 2.3562F, 0.0F, 1.5708F));
        under_paint_detail.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(431, 273).addBox(-0.5657F, -0.604F, 0.0F, 1.1314F, 1.208F, 0.0F, N), PartPose.offsetAndRotation(-20.48F, -9.2F, 19.03F, 2.2946F, 0.7854F, -3.1416F));
        under_paint_detail.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(408, 271).addBox(-2.8F, -0.5122F, 0.0F, 5.6F, 1.0245F, 0.0F, N), PartPose.offsetAndRotation(-17.6F, -9.2F, 19.43F, 2.4669F, 0.0F, 3.1416F));
        under_paint_detail.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(304, 273).addBox(-2.1F, -0.5657F, 0.0F, 4.2F, 1.1314F, 0.0F, N), PartPose.offsetAndRotation(-14.4F, -6.7F, 19.35F, -2.3562F, 0.0F, 1.5708F));
        under_paint_detail.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(434, 273).addBox(-0.5657F, -0.604F, 0.0F, 1.1314F, 1.208F, 0.0F, N), PartPose.offsetAndRotation(-14.72F, -9.2F, 19.03F, 2.2946F, -0.7854F, 3.1416F));
        under_paint_detail.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(0, 258).addBox(-18.95F, -0.5122F, 0.0F, 37.9F, 1.0245F, 0.0F, N), PartPose.offsetAndRotation(-14.32F, -9.2F, 0.0F, -0.6747F, -1.5708F, 0.0F));
        under_paint_detail.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(313, 273).addBox(-2.1F, -0.5657F, 0.0F, 4.2F, 1.1314F, 0.0F, N), PartPose.offsetAndRotation(-14.4F, -6.7F, -19.35F, -0.7854F, 0.0F, 1.5708F));
        under_paint_detail.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(437, 273).addBox(-0.5657F, -0.604F, 0.0F, 1.1314F, 1.208F, 0.0F, N), PartPose.offsetAndRotation(-14.72F, -9.2F, -19.03F, -0.847F, -0.7854F, 0.0F));
    }

    private static void trackRTop(PartDefinition root) {
        PartDefinition track_r_top = root.addOrReplaceChild("track_r_top", CubeListBuilder.create()
            .texOffs(235, 151).addBox(-5.2F, -6.35F, 22.75F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(-5.2F, -7.0F, 23.5F, 10.4F, 0.7F, 0.8F, NSWED)
            .texOffs(235, 151).addBox(-5.2F, -6.35F, 17.75F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(-5.2F, -7.0F, 18.5F, 10.4F, 0.7F, 0.8F, NSWED)
            .texOffs(235, 151).addBox(-5.2F, -6.35F, 12.75F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(-5.2F, -7.0F, 13.5F, 10.4F, 0.7F, 0.8F, NSWED)
            .texOffs(235, 151).addBox(-5.2F, -6.35F, 7.75F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(-5.2F, -7.0F, 8.5F, 10.4F, 0.7F, 0.8F, NSWED)
            .texOffs(235, 151).addBox(-5.2F, -6.35F, 2.75F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(-5.2F, -7.0F, 3.5F, 10.4F, 0.7F, 0.8F, NSWED)
            .texOffs(235, 151).addBox(-5.2F, -6.35F, -2.25F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(-5.2F, -7.0F, -1.5F, 10.4F, 0.7F, 0.8F, NSWED)
            .texOffs(235, 151).addBox(-5.2F, -6.35F, -7.25F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(-5.2F, -7.0F, -6.5F, 10.4F, 0.7F, 0.8F, NSWED)
            .texOffs(235, 151).addBox(-5.2F, -6.35F, -12.25F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(-5.2F, -7.0F, -11.5F, 10.4F, 0.7F, 0.8F, NSWED)
            .texOffs(235, 151).addBox(-5.2F, -6.35F, -17.25F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(-5.2F, -7.0F, -16.5F, 10.4F, 0.7F, 0.8F, NSWED)
            .texOffs(235, 151).addBox(-5.2F, -6.35F, -22.25F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(-5.2F, -7.0F, -21.5F, 10.4F, 0.7F, 0.8F, NSWED), PartPose.offset(-17.6F, 17.0F, 0.0F));
        track_r_top.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(36, 173).addBox(-19.9F, -26.9F, -12.55F, 4.6F, 3.8F, 0.85F, SWEDU)
            .texOffs(36, 173).addBox(-19.9F, -21.9F, -12.55F, 4.6F, 3.8F, 0.85F, SWEDU)
            .texOffs(36, 173).addBox(-19.9F, -16.9F, -12.55F, 4.6F, 3.8F, 0.85F, SWEDU)
            .texOffs(36, 173).addBox(-19.9F, -11.9F, -12.55F, 4.6F, 3.8F, 0.85F, SWEDU)
            .texOffs(36, 173).addBox(-19.9F, -6.9F, -12.55F, 4.6F, 3.8F, 0.85F, SWEDU)
            .texOffs(36, 173).addBox(-19.9F, -1.9F, -12.55F, 4.6F, 3.8F, 0.85F, SWEDU)
            .texOffs(36, 173).addBox(-19.9F, 3.1F, -12.55F, 4.6F, 3.8F, 0.85F, SWEDU)
            .texOffs(36, 173).addBox(-19.9F, 8.1F, -12.55F, 4.6F, 3.8F, 0.85F, SWEDU)
            .texOffs(36, 173).addBox(-19.9F, 13.1F, -12.55F, 4.6F, 3.8F, 0.85F, SWEDU)
            .texOffs(36, 173).addBox(-19.9F, 18.1F, -12.55F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(17.6F, 7.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
    }

    private static void trackRBottom(PartDefinition root) {
        PartDefinition track_r_bottom = root.addOrReplaceChild("track_r_bottom", CubeListBuilder.create(), PartPose.offset(-17.6F, 17.0F, 0.0F));
        track_r_bottom.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(235, 151).addBox(-22.8F, 0.65F, -27.25F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(-22.8F, 0.0F, -26.5F, 10.4F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(17.6F, 7.0F, -50.0F, -3.1416F, 0.0F, 0.0F));
        track_r_bottom.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(36, 173).addBox(-19.9F, 23.1F, 1.45F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(17.6F, 7.0F, -50.0F, 1.5708F, 0.0F, 0.0F));
        track_r_bottom.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(235, 151).addBox(-22.8F, 0.65F, -22.25F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(-22.8F, 0.0F, -21.5F, 10.4F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(17.6F, 7.0F, -40.0F, -3.1416F, 0.0F, 0.0F));
        track_r_bottom.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(36, 173).addBox(-19.9F, 18.1F, 1.45F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(17.6F, 7.0F, -40.0F, 1.5708F, 0.0F, 0.0F));
        track_r_bottom.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(235, 151).addBox(-22.8F, 0.65F, -17.25F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(-22.8F, 0.0F, -16.5F, 10.4F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(17.6F, 7.0F, -30.0F, -3.1416F, 0.0F, 0.0F));
        track_r_bottom.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(36, 173).addBox(-19.9F, 13.1F, 1.45F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(17.6F, 7.0F, -30.0F, 1.5708F, 0.0F, 0.0F));
        track_r_bottom.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(235, 151).addBox(-22.8F, 0.65F, -12.25F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(-22.8F, 0.0F, -11.5F, 10.4F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(17.6F, 7.0F, -20.0F, -3.1416F, 0.0F, 0.0F));
        track_r_bottom.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(36, 173).addBox(-19.9F, 8.1F, 1.45F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(17.6F, 7.0F, -20.0F, 1.5708F, 0.0F, 0.0F));
        track_r_bottom.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(235, 151).addBox(-22.8F, 0.65F, -7.25F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(-22.8F, 0.0F, -6.5F, 10.4F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(17.6F, 7.0F, -10.0F, -3.1416F, 0.0F, 0.0F));
        track_r_bottom.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(36, 173).addBox(-19.9F, 3.1F, 1.45F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(17.6F, 7.0F, -10.0F, 1.5708F, 0.0F, 0.0F));
        track_r_bottom.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(235, 151).addBox(-22.8F, 0.65F, -2.25F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(-22.8F, 0.0F, -1.5F, 10.4F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(17.6F, 7.0F, 0.0F, -3.1416F, 0.0F, 0.0F));
        track_r_bottom.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(36, 173).addBox(-19.9F, -1.9F, 1.45F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(17.6F, 7.0F, 0.0F, 1.5708F, 0.0F, 0.0F));
        track_r_bottom.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(235, 151).addBox(-22.8F, 0.65F, 2.75F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(-22.8F, 0.0F, 3.5F, 10.4F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(17.6F, 7.0F, 10.0F, -3.1416F, 0.0F, 0.0F));
        track_r_bottom.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(36, 173).addBox(-19.9F, -6.9F, 1.45F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(17.6F, 7.0F, 10.0F, 1.5708F, 0.0F, 0.0F));
        track_r_bottom.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(235, 151).addBox(-22.8F, 0.65F, 7.75F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(-22.8F, 0.0F, 8.5F, 10.4F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(17.6F, 7.0F, 20.0F, -3.1416F, 0.0F, 0.0F));
        track_r_bottom.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(36, 173).addBox(-19.9F, -11.9F, 1.45F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(17.6F, 7.0F, 20.0F, 1.5708F, 0.0F, 0.0F));
        track_r_bottom.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(235, 151).addBox(-22.8F, 0.65F, 12.75F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(-22.8F, 0.0F, 13.5F, 10.4F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(17.6F, 7.0F, 30.0F, -3.1416F, 0.0F, 0.0F));
        track_r_bottom.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(36, 173).addBox(-19.9F, -16.9F, 1.45F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(17.6F, 7.0F, 30.0F, 1.5708F, 0.0F, 0.0F));
        track_r_bottom.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(235, 151).addBox(-22.8F, 0.65F, 17.75F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(-22.8F, 0.0F, 18.5F, 10.4F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(17.6F, 7.0F, 40.0F, -3.1416F, 0.0F, 0.0F));
        track_r_bottom.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(36, 173).addBox(-19.9F, -21.9F, 1.45F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(17.6F, 7.0F, 40.0F, 1.5708F, 0.0F, 0.0F));
    }

    private static void trackRFront(PartDefinition root) {
        PartDefinition track_r_front = root.addOrReplaceChild("track_r_front", CubeListBuilder.create()
            .texOffs(235, 151).addBox(-5.2F, -6.35F, -2.25F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(-5.2F, -7.0F, -1.5F, 10.4F, 0.7F, 0.8F, NSWED)
            .texOffs(36, 173).addBox(-2.3F, -1.9F, -5.55F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offset(-17.6F, 17.0F, -25.0F));
        track_r_front.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(36, 173).addBox(-19.9F, 23.1F, -12.55F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(17.6F, 7.0F, 25.0F, -1.5708F, 0.0F, 0.0F));
        track_r_front.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(235, 151).addBox(-22.8F, -13.35F, -27.25F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(-22.8F, -14.0F, -26.5F, 10.4F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(17.6F, -12.7279F, 22.6274F, 0.7854F, 0.0F, 0.0F));
        track_r_front.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(36, 173).addBox(-19.9F, 23.1F, -12.55F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(17.6F, -12.7279F, 22.6274F, -0.7854F, 0.0F, 0.0F));
        track_r_front.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(235, 151).addBox(-22.8F, -13.35F, -27.25F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(-22.8F, -14.0F, -26.5F, 10.4F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(17.6F, -25.0F, 7.0F, 1.5708F, 0.0F, 0.0F));
        track_r_front.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(235, 151).addBox(-22.8F, -13.35F, -27.25F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(-22.8F, -14.0F, -26.5F, 10.4F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(17.6F, -22.6274F, -12.7279F, 2.3562F, 0.0F, 0.0F));
        track_r_front.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(36, 173).addBox(-19.9F, 23.1F, -12.55F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(17.6F, -22.6274F, -12.7279F, 0.7854F, 0.0F, 0.0F));
    }

    private static void trackRBack(PartDefinition root) {
        PartDefinition track_r_back = root.addOrReplaceChild("track_r_back", CubeListBuilder.create(), PartPose.offset(-17.6F, 17.0F, 25.0F));
        track_r_back.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(235, 151).addBox(-22.8F, -13.35F, 22.75F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(-22.8F, -14.0F, 23.5F, 10.4F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(17.6F, -7.0F, 25.0F, -3.1416F, 0.0F, 0.0F));
        track_r_back.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(36, 173).addBox(-19.9F, -26.9F, -12.55F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(17.6F, -7.0F, 25.0F, 1.5708F, 0.0F, 0.0F));
        track_r_back.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(235, 151).addBox(-22.8F, -13.35F, 22.75F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(-22.8F, -14.0F, 23.5F, 10.4F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(17.6F, -22.6274F, 12.7279F, -2.3562F, 0.0F, 0.0F));
        track_r_back.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(36, 173).addBox(-19.9F, -26.9F, -12.55F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(17.6F, -22.6274F, 12.7279F, 2.3562F, 0.0F, 0.0F));
        track_r_back.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(235, 151).addBox(-22.8F, -13.35F, 22.75F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(-22.8F, -14.0F, 23.5F, 10.4F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(17.6F, -25.0F, -7.0F, -1.5708F, 0.0F, 0.0F));
        track_r_back.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(36, 173).addBox(-19.9F, -26.9F, -12.55F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(17.6F, -25.0F, -7.0F, -3.1416F, 0.0F, 0.0F));
        track_r_back.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(235, 151).addBox(-22.8F, -13.35F, 22.75F, 10.4F, 0.85F, 4.5F, CubeDeformation.NONE)
            .texOffs(324, 269).addBox(-22.8F, -14.0F, 23.5F, 10.4F, 0.7F, 0.8F, NSWED), PartPose.offsetAndRotation(17.6F, -12.7279F, -22.6274F, -0.7854F, 0.0F, 0.0F));
        track_r_back.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(36, 173).addBox(-19.9F, -26.9F, -12.55F, 4.6F, 3.8F, 0.85F, SWEDU), PartPose.offsetAndRotation(17.6F, -12.7279F, -22.6274F, -2.3562F, 0.0F, 0.0F));
    }

    private static void wheelFr(PartDefinition root) {
        PartDefinition wheel_fr = root.addOrReplaceChild("wheel_fr", CubeListBuilder.create(), PartPose.offset(-17.6F, 17.0F, -25.0F));
        wheel_fr.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(234, 137).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.9172F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(252, 137).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.4684F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(270, 137).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.0196F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(288, 137).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(306, 137).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.122F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(324, 137).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.6732F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(342, 137).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.2244F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(360, 143).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.2244F, 0.0F, -3.1416F));
        wheel_fr.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(378, 143).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6732F, 0.0F, -3.1416F));
        wheel_fr.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(396, 143).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.122F, 0.0F, -3.1416F));
        wheel_fr.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(414, 143).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, -3.1416F));
        wheel_fr.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(432, 143).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.0196F, 0.0F, -3.1416F));
        wheel_fr.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(450, 143).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.4684F, 0.0F, -3.1416F));
        wheel_fr.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(468, 143).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.9172F, 0.0F, -3.1416F));
        wheel_fr.addOrReplaceChild("r394", CubeListBuilder.create()
            .texOffs(336, 95).addBox(-4.75F, -4.75F, 0.0F, 9.5F, 9.5F, 0.0F, N), PartPose.offsetAndRotation(3.4F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r395", CubeListBuilder.create()
            .texOffs(355, 95).addBox(-4.75F, -4.75F, 0.0F, 9.5F, 9.5F, 0.0F, N), PartPose.offsetAndRotation(-3.4F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r396", CubeListBuilder.create()
            .texOffs(156, 114).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(3.45F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r397", CubeListBuilder.create()
            .texOffs(174, 114).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(-3.45F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
    }

    private static void wheelRr(PartDefinition root) {
        PartDefinition wheel_rr = root.addOrReplaceChild("wheel_rr", CubeListBuilder.create()
            .texOffs(243, 252).addBox(-1.3F, -5.5F, -0.75F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offset(-17.6F, 17.0F, 25.0F));
        wheel_rr.addOrReplaceChild("r398", CubeListBuilder.create()
            .texOffs(486, 143).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.9172F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r399", CubeListBuilder.create()
            .texOffs(0, 144).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.4684F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r400", CubeListBuilder.create()
            .texOffs(18, 144).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.0196F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r401", CubeListBuilder.create()
            .texOffs(36, 144).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r402", CubeListBuilder.create()
            .texOffs(54, 144).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.122F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r403", CubeListBuilder.create()
            .texOffs(72, 144).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.6732F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r404", CubeListBuilder.create()
            .texOffs(90, 144).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.2244F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r405", CubeListBuilder.create()
            .texOffs(108, 144).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.2244F, 0.0F, -3.1416F));
        wheel_rr.addOrReplaceChild("r406", CubeListBuilder.create()
            .texOffs(126, 144).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6732F, 0.0F, -3.1416F));
        wheel_rr.addOrReplaceChild("r407", CubeListBuilder.create()
            .texOffs(144, 144).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.122F, 0.0F, -3.1416F));
        wheel_rr.addOrReplaceChild("r408", CubeListBuilder.create()
            .texOffs(162, 144).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, -3.1416F));
        wheel_rr.addOrReplaceChild("r409", CubeListBuilder.create()
            .texOffs(180, 144).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.0196F, 0.0F, -3.1416F));
        wheel_rr.addOrReplaceChild("r410", CubeListBuilder.create()
            .texOffs(198, 144).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.4684F, 0.0F, -3.1416F));
        wheel_rr.addOrReplaceChild("r411", CubeListBuilder.create()
            .texOffs(216, 144).addBox(-3.4F, -4.4F, -1.0043F, 6.8F, 4.4F, 2.0085F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.9172F, 0.0F, -3.1416F));
        wheel_rr.addOrReplaceChild("r412", CubeListBuilder.create()
            .texOffs(374, 95).addBox(-4.75F, -4.75F, 0.0F, 9.5F, 9.5F, 0.0F, N), PartPose.offsetAndRotation(3.4F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r413", CubeListBuilder.create()
            .texOffs(428, 103).addBox(-4.75F, -4.75F, 0.0F, 9.5F, 9.5F, 0.0F, N), PartPose.offsetAndRotation(-3.4F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r414", CubeListBuilder.create()
            .texOffs(192, 114).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(3.45F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r415", CubeListBuilder.create()
            .texOffs(210, 114).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(-3.45F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r416", CubeListBuilder.create()
            .texOffs(243, 252).addBox(-18.9F, -12.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(17.6F, -6.4378F, -25.1506F, -0.5236F, 0.0F, 0.0F));
        wheel_rr.addOrReplaceChild("r417", CubeListBuilder.create()
            .texOffs(243, 252).addBox(-18.9F, -12.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(17.6F, -18.1506F, -18.5622F, -1.0472F, 0.0F, 0.0F));
        wheel_rr.addOrReplaceChild("r418", CubeListBuilder.create()
            .texOffs(243, 252).addBox(-18.9F, -12.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(17.6F, -25.0F, -7.0F, -1.5708F, 0.0F, 0.0F));
        wheel_rr.addOrReplaceChild("r419", CubeListBuilder.create()
            .texOffs(243, 252).addBox(-18.9F, -12.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(17.6F, -25.1506F, 6.4378F, -2.0944F, 0.0F, 0.0F));
        wheel_rr.addOrReplaceChild("r420", CubeListBuilder.create()
            .texOffs(243, 252).addBox(-18.9F, -12.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(17.6F, -18.5622F, 18.1506F, -2.618F, 0.0F, 0.0F));
        wheel_rr.addOrReplaceChild("r421", CubeListBuilder.create()
            .texOffs(243, 252).addBox(-18.9F, -12.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(17.6F, -7.0F, 25.0F, -3.1416F, 0.0F, 0.0F));
        wheel_rr.addOrReplaceChild("r422", CubeListBuilder.create()
            .texOffs(243, 252).addBox(-18.9F, -12.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(17.6F, 6.4378F, 25.1506F, 2.618F, 0.0F, 0.0F));
        wheel_rr.addOrReplaceChild("r423", CubeListBuilder.create()
            .texOffs(243, 252).addBox(-18.9F, -12.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(17.6F, 18.1506F, 18.5622F, 2.0944F, 0.0F, 0.0F));
        wheel_rr.addOrReplaceChild("r424", CubeListBuilder.create()
            .texOffs(243, 252).addBox(-18.9F, -12.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(17.6F, 25.0F, 7.0F, 1.5708F, 0.0F, 0.0F));
        wheel_rr.addOrReplaceChild("r425", CubeListBuilder.create()
            .texOffs(243, 252).addBox(-18.9F, -12.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(17.6F, 25.1506F, -6.4378F, 1.0472F, 0.0F, 0.0F));
        wheel_rr.addOrReplaceChild("r426", CubeListBuilder.create()
            .texOffs(243, 252).addBox(-18.9F, -12.5F, 24.25F, 2.6F, 1.3F, 1.5F, NSWED), PartPose.offsetAndRotation(17.6F, 18.5622F, -18.1506F, 0.5236F, 0.0F, 0.0F));
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(307, 228).addBox(-11.0F, -17.0F, 32.2F, 22.0F, 2.4F, 0.6F, CubeDeformation.NONE)
            .texOffs(496, 198).addBox(-3.4F, -21.6F, 32.5F, 6.8F, 3.4F, 0.3F, SWEDU)
            .texOffs(437, 210).addBox(-3.0F, -21.2F, 32.6F, 6.0F, 2.6F, 0.4F, SWEDU)
            .texOffs(80, 25).addBox(19.3F, -31.6F, 10.0F, 0.55F, 12.0F, 4.0F, CubeDeformation.NONE)
            .texOffs(90, 25).addBox(-19.9F, -31.6F, 10.0F, 0.55F, 12.0F, 4.0F, CubeDeformation.NONE)
            .texOffs(47, 173).addBox(9.1F, -21.9F, 31.9F, 4.2F, 3.6F, 0.9F, CubeDeformation.NONE)
            .texOffs(58, 173).addBox(-13.3F, -21.9F, 31.9F, 4.2F, 3.6F, 0.9F, CubeDeformation.NONE)
            .texOffs(276, 198).addBox(-17.8F, -28.7F, -16.4F, 9.2F, 0.5F, 3.4F, CubeDeformation.NONE)
            .texOffs(308, 240).addBox(-17.8F, -22.4F, -18.8F, 9.4F, 0.8F, 1.6F, NWEDU)
            .texOffs(270, 214).addBox(-16.0F, -35.4F, -5.6F, 4.0F, 2.4F, 1.2F, CubeDeformation.NONE)
            .texOffs(69, 173).addBox(15.3F, -50.6F, -19.3F, 3.6F, 2.8F, 1.4F, CubeDeformation.NONE)
            .texOffs(80, 173).addBox(15.3F, -50.6F, 6.5F, 3.6F, 2.8F, 1.4F, CubeDeformation.NONE)
            .texOffs(91, 173).addBox(5.5F, -50.6F, -19.3F, 3.6F, 2.8F, 1.4F, CubeDeformation.NONE)
            .texOffs(102, 173).addBox(5.5F, -50.6F, 6.5F, 3.6F, 2.8F, 1.4F, CubeDeformation.NONE)
            .texOffs(144, 71).addBox(8.2F, -25.8F, 2.4F, 5.6F, 7.8F, 5.0F, NW), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r427", CubeListBuilder.create()
            .texOffs(312, 0).addBox(6.5F, 3.25F, -17.0F, 13.1F, 15.75F, 2.6F, NSEU)
            .texOffs(344, 0).addBox(6.5F, -12.25F, -17.0F, 13.1F, 15.5F, 2.6F, NSE)
            .texOffs(376, 0).addBox(6.5F, -28.0F, -17.0F, 13.1F, 15.75F, 2.6F, NSED)
            .texOffs(408, 0).addBox(-6.5F, 3.25F, -17.0F, 13.0F, 15.75F, 2.6F, NSU)
            .texOffs(440, 0).addBox(-6.5F, -12.25F, -17.0F, 13.0F, 15.5F, 2.6F, NS)
            .texOffs(472, 0).addBox(-6.5F, -28.0F, -17.0F, 13.0F, 15.75F, 2.6F, NSD)
            .texOffs(312, 19).addBox(-19.6F, 3.25F, -17.0F, 13.1F, 15.75F, 2.6F, NSWU)
            .texOffs(344, 19).addBox(-19.6F, -12.25F, -17.0F, 13.1F, 15.5F, 2.6F, NSW)
            .texOffs(376, 19).addBox(-19.6F, -28.0F, -17.0F, 13.1F, 15.75F, 2.6F, NSWD)
            .texOffs(228, 114).addBox(4.0F, -20.0F, -37.0F, 8.0F, 8.0F, 0.8F, CubeDeformation.NONE)
            .texOffs(375, 173).addBox(14.9F, -4.0F, -49.1F, 3.2F, 3.2F, 1.1F, CubeDeformation.NONE)
            .texOffs(384, 173).addBox(6.3F, -4.0F, -49.1F, 3.2F, 3.2F, 1.1F, CubeDeformation.NONE)
            .texOffs(114, 71).addBox(5.2F, 5.5F, -18.0F, 14.0F, 12.3F, 0.6F, NU)
            .texOffs(482, 67).addBox(5.2F, -7.0F, -18.0F, 14.0F, 12.5F, 0.6F, N)
            .texOffs(195, 157).addBox(7.5F, -6.7F, -26.4F, 7.0F, 5.2F, 0.8F, U)
            .texOffs(108, 105).addBox(15.2F, -8.2F, -31.3F, 2.2F, 8.8F, 0.7F, CubeDeformation.NONE)
            .texOffs(114, 105).addBox(4.6F, -8.2F, -31.3F, 2.2F, 8.8F, 0.7F, NWEU)
            .texOffs(288, 0).addBox(-4.6F, 6.0F, -19.6F, 9.2F, 17.0F, 2.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r428", CubeListBuilder.create()
            .texOffs(188, 235).addBox(-17.0F, -16.6F, -19.8F, 14.5F, 1.8F, 0.4F, NWDU)
            .texOffs(218, 235).addBox(-2.5F, -16.6F, -19.8F, 14.5F, 1.8F, 0.4F, NEDU)
            .texOffs(248, 237).addBox(-17.0F, -16.6F, 19.4F, 14.5F, 1.8F, 0.4F, SWDU)
            .texOffs(278, 237).addBox(-2.5F, -16.6F, 19.4F, 14.5F, 1.8F, 0.4F, SEDU)
            .texOffs(168, 57).addBox(16.2F, -31.6F, -19.85F, 5.4F, 12.0F, 0.55F, CubeDeformation.NONE)
            .texOffs(470, 69).addBox(16.2F, -31.6F, 19.35F, 5.4F, 12.0F, 0.55F, CubeDeformation.NONE)
            .texOffs(283, 144).addBox(-14.6F, -26.4F, 19.4F, 6.6F, 6.4F, 0.45F, SWEDU)
            .texOffs(60, 253).addBox(-2.6F, -23.0F, 19.4F, 2.2F, 2.0F, 0.45F, SWEDU)
            .texOffs(494, 202).addBox(0.8F, -28.55F, -14.8F, 5.9F, 2.35F, 1.0F, SWD)
            .texOffs(494, 206).addBox(0.8F, -28.55F, -8.2F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(487, 37).addBox(0.0F, -30.6F, -17.3F, 8.0F, 12.6F, 2.0F, NSWEU)
            .texOffs(36, 43).addBox(0.0F, -30.6F, -6.7F, 8.0F, 12.6F, 2.0F, NSW), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r429", CubeListBuilder.create()
            .texOffs(166, 151).addBox(-9.0F, -3.0F, 0.0F, 18.0F, 6.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -25.6F, 32.5F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r430", CubeListBuilder.create()
            .texOffs(450, 210).addBox(-2.45F, -1.9F, -0.6173F, 4.9F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(-12.4F, -38.15F, 17.0F, -1.2566F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r431", CubeListBuilder.create()
            .texOffs(463, 210).addBox(-2.45F, -1.9F, -0.6173F, 4.9F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(-12.4F, -38.15F, 17.0F, -0.6283F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r432", CubeListBuilder.create()
            .texOffs(476, 210).addBox(-2.45F, -1.9F, -0.6173F, 4.9F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(-12.4F, -38.15F, 17.0F, 0.0F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r433", CubeListBuilder.create()
            .texOffs(489, 210).addBox(-2.45F, -1.9F, -0.6173F, 4.9F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(-12.4F, -38.15F, 17.0F, 0.6283F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r434", CubeListBuilder.create()
            .texOffs(0, 214).addBox(-2.45F, -1.9F, -0.6173F, 4.9F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(-12.4F, -38.15F, 17.0F, 1.2566F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r435", CubeListBuilder.create()
            .texOffs(13, 214).addBox(-2.45F, -1.9F, -0.6173F, 4.9F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(-12.4F, -38.15F, 17.0F, 1.885F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r436", CubeListBuilder.create()
            .texOffs(26, 214).addBox(-2.45F, -1.9F, -0.6173F, 4.9F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(-12.4F, -38.15F, 17.0F, 2.5133F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r437", CubeListBuilder.create()
            .texOffs(39, 214).addBox(-2.45F, -1.9F, -0.6173F, 4.9F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(-12.4F, -38.15F, 17.0F, 3.1416F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r438", CubeListBuilder.create()
            .texOffs(52, 214).addBox(-2.45F, -1.9F, -0.6173F, 4.9F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(-12.4F, -38.15F, 17.0F, -2.5133F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r439", CubeListBuilder.create()
            .texOffs(65, 214).addBox(-2.45F, -1.9F, -0.6173F, 4.9F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(-12.4F, -38.15F, 17.0F, -1.885F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r440", CubeListBuilder.create()
            .texOffs(379, 218).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-12.4F, -35.7F, 17.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r441", CubeListBuilder.create()
            .texOffs(387, 218).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-12.4F, -40.6F, 17.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r442", CubeListBuilder.create()
            .texOffs(408, 273).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-12.4F, -40.6F, 17.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r443", CubeListBuilder.create()
            .texOffs(412, 273).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-12.4F, -45.0F, 17.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r444", CubeListBuilder.create()
            .texOffs(6, 253).addBox(-1.1F, -0.1F, -0.2F, 2.2F, 2.4F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(-12.4F, -45.0F, 18.0F, -1.0821F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r445", CubeListBuilder.create()
            .texOffs(285, 173).addBox(-0.7148F, -2.2F, -1.3F, 1.4296F, 2.2F, 2.6F, D), PartPose.offsetAndRotation(-6.0F, -37.3F, 17.0F, -1.5708F, 0.3142F, 0.0F));
        trim.addOrReplaceChild("r446", CubeListBuilder.create()
            .texOffs(294, 173).addBox(-0.7148F, -2.2F, -1.3F, 1.4296F, 2.2F, 2.6F, D), PartPose.offsetAndRotation(-6.0F, -37.3F, 17.0F, -1.5708F, 0.9425F, 0.0F));
        trim.addOrReplaceChild("r447", CubeListBuilder.create()
            .texOffs(303, 173).addBox(-0.7148F, -2.2F, -1.3F, 1.4296F, 2.2F, 2.6F, D), PartPose.offsetAndRotation(-6.0F, -37.3F, 17.0F, -1.5708F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r448", CubeListBuilder.create()
            .texOffs(312, 173).addBox(-0.7148F, -2.2F, -1.3F, 1.4296F, 2.2F, 2.6F, D), PartPose.offsetAndRotation(-6.0F, -37.3F, 17.0F, 1.5708F, 0.9425F, 3.1416F));
        trim.addOrReplaceChild("r449", CubeListBuilder.create()
            .texOffs(321, 173).addBox(-0.7148F, -2.2F, -1.3F, 1.4296F, 2.2F, 2.6F, D), PartPose.offsetAndRotation(-6.0F, -37.3F, 17.0F, 1.5708F, 0.3142F, 3.1416F));
        trim.addOrReplaceChild("r450", CubeListBuilder.create()
            .texOffs(330, 173).addBox(-0.7148F, -2.2F, -1.3F, 1.4296F, 2.2F, 2.6F, D), PartPose.offsetAndRotation(-6.0F, -37.3F, 17.0F, 1.5708F, -0.3142F, -3.1416F));
        trim.addOrReplaceChild("r451", CubeListBuilder.create()
            .texOffs(339, 173).addBox(-0.7148F, -2.2F, -1.3F, 1.4296F, 2.2F, 2.6F, D), PartPose.offsetAndRotation(-6.0F, -37.3F, 17.0F, 1.5708F, -0.9425F, -3.1416F));
        trim.addOrReplaceChild("r452", CubeListBuilder.create()
            .texOffs(348, 173).addBox(-0.7148F, -2.2F, -1.3F, 1.4296F, 2.2F, 2.6F, D), PartPose.offsetAndRotation(-6.0F, -37.3F, 17.0F, -1.5708F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r453", CubeListBuilder.create()
            .texOffs(357, 173).addBox(-0.7148F, -2.2F, -1.3F, 1.4296F, 2.2F, 2.6F, D), PartPose.offsetAndRotation(-6.0F, -37.3F, 17.0F, -1.5708F, -0.9425F, 0.0F));
        trim.addOrReplaceChild("r454", CubeListBuilder.create()
            .texOffs(366, 173).addBox(-0.7148F, -2.2F, -1.3F, 1.4296F, 2.2F, 2.6F, D), PartPose.offsetAndRotation(-6.0F, -37.3F, 17.0F, -1.5708F, -0.3142F, 0.0F));
        trim.addOrReplaceChild("r455", CubeListBuilder.create()
            .texOffs(145, 173).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(-6.0F, -38.6F, 17.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r456", CubeListBuilder.create()
            .texOffs(23, 222).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(-13.0F, -29.4F, -11.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r457", CubeListBuilder.create()
            .texOffs(37, 222).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(-13.0F, -33.9F, 1.6F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r458", CubeListBuilder.create()
            .texOffs(338, 144).addBox(-1.7F, -2.3F, -0.7F, 3.4F, 4.6F, 1.4F, CubeDeformation.NONE)
            .texOffs(505, 172).addBox(-1.4F, -2.05F, -1.1F, 2.8F, 4.05F, 0.4F, NWEDU)
            .texOffs(456, 177).addBox(-1.45F, -2.05F, 0.7F, 2.9F, 4.1F, 0.12F, SWEDU), PartPose.offsetAndRotation(-21.8F, -31.9F, -16.0F, 0.0F, 0.1571F, 0.0F));
        trim.addOrReplaceChild("r459", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-13.3166F, -15.8037F, 0.0F, 26.4F, 24.2056F, 0.0F, N), PartPose.offsetAndRotation(18.8906F, -30.3903F, -5.6833F, -0.0215F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r460", CubeListBuilder.create()
            .texOffs(53, 0).addBox(-13.0834F, -15.8037F, 0.0F, 26.4F, 24.2056F, 0.0F, N), PartPose.offsetAndRotation(5.5094F, -30.3903F, -5.6833F, -0.0215F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r461", CubeListBuilder.create()
            .texOffs(261, 69).addBox(-8.3807F, -6.571F, 0.0F, 16.7301F, 13.6411F, 0.0F, N), PartPose.offsetAndRotation(19.008F, -36.5457F, -10.016F, 1.5708F, -0.0628F, -1.5923F));
        trim.addOrReplaceChild("r462", CubeListBuilder.create()
            .texOffs(295, 69).addBox(-8.3494F, -6.571F, 0.0F, 16.7301F, 13.6411F, 0.0F, N), PartPose.offsetAndRotation(5.392F, -36.5457F, -10.016F, 1.5708F, 0.0628F, 1.5923F));
        trim.addOrReplaceChild("r463", CubeListBuilder.create()
            .texOffs(35, 115).addBox(-8.0191F, -3.6403F, 0.0F, 16.041F, 7.4307F, 0.0F, N), PartPose.offsetAndRotation(19.008F, -36.5457F, 1.809F, -1.5708F, -0.0189F, 1.5492F));
        trim.addOrReplaceChild("r464", CubeListBuilder.create()
            .texOffs(68, 115).addBox(-8.022F, -3.6403F, 0.0F, 16.041F, 7.4307F, 0.0F, N), PartPose.offsetAndRotation(5.392F, -36.5457F, 1.809F, -1.5708F, 0.0189F, -1.5492F));
        trim.addOrReplaceChild("r465", CubeListBuilder.create()
            .texOffs(316, 267).addBox(-8.1518F, -0.8F, 0.0F, 16.3038F, 1.6F, 0.0F, N), PartPose.offsetAndRotation(19.3279F, -36.5526F, -2.632F, -1.5708F, 0.0F, 1.5492F));
        trim.addOrReplaceChild("r466", CubeListBuilder.create()
            .texOffs(349, 267).addBox(-8.1519F, -0.8F, 0.0F, 16.3038F, 1.6F, 0.0F, N), PartPose.offsetAndRotation(5.0721F, -36.5526F, -2.632F, 1.5708F, 0.0F, 1.5923F));
        trim.addOrReplaceChild("r467", CubeListBuilder.create()
            .texOffs(329, 69).addBox(-11.7527F, -6.2486F, 0.0F, 23.4946F, 12.997F, 0.0F, N), PartPose.offsetAndRotation(12.2F, -34.5938F, -18.2802F, -0.0011F, -0.0517F, -1.5492F));
        trim.addOrReplaceChild("r468", CubeListBuilder.create()
            .texOffs(376, 69).addBox(-11.7293F, -6.2486F, 0.0F, 23.4693F, 12.997F, 0.0F, N), PartPose.offsetAndRotation(12.2F, -34.5974F, 7.03F, 3.1411F, -0.0215F, 1.5923F));
        trim.addOrReplaceChild("r469", CubeListBuilder.create()
            .texOffs(423, 69).addBox(-11.65F, -6.3F, 0.0F, 23.3F, 12.6F, 0.0F, N), PartPose.offsetAndRotation(12.2F, -45.85F, -5.45F, 1.5708F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r470", CubeListBuilder.create()
            .texOffs(70, 168).addBox(-6.5F, -0.45F, -1.8F, 13.0F, 0.9F, 3.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(12.2F, -47.25F, -18.8F, 0.1047F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r471", CubeListBuilder.create()
            .texOffs(389, 162).addBox(-1.2F, -2.5F, -0.5F, 2.4F, 5.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(22.2F, -38.3F, -19.7F, 0.0F, -0.1396F, 0.0F));
        trim.addOrReplaceChild("r472", CubeListBuilder.create()
            .texOffs(396, 162).addBox(-1.2F, -2.5F, -0.5F, 2.4F, 5.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(2.2F, -38.3F, -19.7F, 0.0F, 0.1396F, 0.0F));
        trim.addOrReplaceChild("r473", CubeListBuilder.create()
            .texOffs(246, 114).addBox(-3.7F, -3.35F, -0.7F, 7.4F, 6.7F, 1.4F, NU), PartPose.offsetAndRotation(11.0F, -27.1F, 3.85F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r474", CubeListBuilder.create()
            .texOffs(49, 58).addBox(7.4F, -39.0F, 6.3F, 7.2F, 11.6F, 1.4F, NSWE)
            .texOffs(463, 82).addBox(13.8F, -37.0F, 5.5F, 1.0F, 8.4F, 2.0F, NWED)
            .texOffs(469, 82).addBox(7.2F, -37.0F, 5.5F, 1.0F, 8.4F, 2.0F, CubeDeformation.NONE)
            .texOffs(24, 173).addBox(8.9F, -43.3F, 6.1F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -2.0126F, -5.5482F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r475", CubeListBuilder.create()
            .texOffs(306, 222).addBox(-1.0F, -1.7F, -0.3F, 2.0F, 3.4F, 0.6F, NWEU), PartPose.offsetAndRotation(12.9F, -18.9F, -6.3F, -1.9897F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r476", CubeListBuilder.create()
            .texOffs(312, 222).addBox(-1.0F, -1.7F, -0.3F, 2.0F, 3.4F, 0.6F, NEU), PartPose.offsetAndRotation(9.1F, -18.9F, -6.3F, -1.9897F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r477", CubeListBuilder.create()
            .texOffs(113, 173).addBox(3.8F, -35.6F, -6.9F, 4.4F, 3.6F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(6.96F, -2.0736F, 8.1858F, 0.2094F, 0.4887F, 0.0F));
        trim.addOrReplaceChild("r478", CubeListBuilder.create()
            .texOffs(480, 237).addBox(-6.4F, -1.7F, -0.4555F, 12.8F, 1.7F, 0.911F, D), PartPose.offsetAndRotation(0.0F, -29.0F, -12.0F, -2.8798F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r479", CubeListBuilder.create()
            .texOffs(0, 238).addBox(-6.4F, -1.7F, -0.4555F, 12.8F, 1.7F, 0.911F, D), PartPose.offsetAndRotation(0.0F, -29.0F, -12.0F, -2.3562F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r480", CubeListBuilder.create()
            .texOffs(28, 238).addBox(-6.4F, -1.7F, -0.4555F, 12.8F, 1.7F, 0.911F, D), PartPose.offsetAndRotation(0.0F, -29.0F, -12.0F, -1.8326F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r481", CubeListBuilder.create()
            .texOffs(56, 238).addBox(-6.4F, -1.7F, -0.4555F, 12.8F, 1.7F, 0.911F, D), PartPose.offsetAndRotation(0.0F, -29.0F, -12.0F, -1.309F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r482", CubeListBuilder.create()
            .texOffs(84, 238).addBox(-6.4F, -1.7F, -0.4555F, 12.8F, 1.7F, 0.911F, D), PartPose.offsetAndRotation(0.0F, -29.0F, -12.0F, -0.7854F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r483", CubeListBuilder.create()
            .texOffs(112, 238).addBox(-6.4F, -1.7F, -0.4555F, 12.8F, 1.7F, 0.911F, D), PartPose.offsetAndRotation(0.0F, -29.0F, -12.0F, -0.2618F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r484", CubeListBuilder.create()
            .texOffs(140, 238).addBox(-6.4F, -1.7F, -0.4555F, 12.8F, 1.7F, 0.911F, D), PartPose.offsetAndRotation(0.0F, -29.0F, -12.0F, 0.2618F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r485", CubeListBuilder.create()
            .texOffs(168, 238).addBox(-6.4F, -1.7F, -0.4555F, 12.8F, 1.7F, 0.911F, D), PartPose.offsetAndRotation(0.0F, -29.0F, -12.0F, 0.7854F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r486", CubeListBuilder.create()
            .texOffs(196, 238).addBox(-6.4F, -1.7F, -0.4555F, 12.8F, 1.7F, 0.911F, D), PartPose.offsetAndRotation(0.0F, -29.0F, -12.0F, 1.309F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r487", CubeListBuilder.create()
            .texOffs(224, 240).addBox(-6.4F, -1.7F, -0.4555F, 12.8F, 1.7F, 0.911F, D), PartPose.offsetAndRotation(0.0F, -29.0F, -12.0F, 1.8326F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r488", CubeListBuilder.create()
            .texOffs(252, 240).addBox(-6.4F, -1.7F, -0.4555F, 12.8F, 1.7F, 0.911F, D), PartPose.offsetAndRotation(0.0F, -29.0F, -12.0F, 2.3562F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r489", CubeListBuilder.create()
            .texOffs(280, 240).addBox(-6.4F, -1.7F, -0.4555F, 12.8F, 1.7F, 0.911F, D), PartPose.offsetAndRotation(0.0F, -29.0F, -12.0F, 2.8798F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r490", CubeListBuilder.create()
            .texOffs(395, 218).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(6.4F, -29.0F, -12.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r491", CubeListBuilder.create()
            .texOffs(403, 218).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-6.4F, -29.0F, -12.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r492", CubeListBuilder.create()
            .texOffs(256, 255).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(7.6F, -22.5F, -21.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r493", CubeListBuilder.create()
            .texOffs(261, 255).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-7.6F, -22.5F, -21.0F, 0.0F, 1.5708F, 0.0F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(133, 250).addBox(9.4F, -20.05F, 32.3F, 3.6F, 1.45F, 0.9F, SWEDU)
            .texOffs(153, 250).addBox(-13.0F, -20.05F, 32.3F, 3.6F, 1.45F, 0.9F, SWEDU)
            .texOffs(504, 143).addBox(19.42F, -23.8F, -17.98F, 0.2F, 6.0F, 0.36F, CubeDeformation.NONE)
            .texOffs(506, 143).addBox(19.42F, -23.8F, -2.912F, 0.2F, 6.0F, 0.36F, CubeDeformation.NONE)
            .texOffs(336, 255).addBox(19.35F, -21.3F, -3.032F, 0.7F, 1.8F, 1.0F, CubeDeformation.NONE)
            .texOffs(340, 255).addBox(19.35F, -43.1F, -3.032F, 0.7F, 1.8F, 1.0F, CubeDeformation.NONE)
            .texOffs(403, 273).addBox(7.385F, -24.2F, -19.5F, 1.6F, 1.2F, 0.6F, CubeDeformation.NONE)
            .texOffs(507, 218).addBox(12.2F, -31.6F, -8.5F, 1.2F, 2.4F, 1.1F, CubeDeformation.NONE)
            .texOffs(318, 222).addBox(8.6F, -31.6F, -8.5F, 1.2F, 2.4F, 1.1F, CubeDeformation.NONE), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r494", CubeListBuilder.create()
            .texOffs(142, 272).addBox(-2.2F, -0.95F, -0.3935F, 4.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-12.4F, -42.8F, 17.0F, -1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r495", CubeListBuilder.create()
            .texOffs(153, 272).addBox(-2.2F, -0.95F, -0.3935F, 4.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-12.4F, -42.8F, 17.0F, -0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r496", CubeListBuilder.create()
            .texOffs(164, 272).addBox(-2.2F, -0.95F, -0.3935F, 4.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-12.4F, -42.8F, 17.0F, 0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r497", CubeListBuilder.create()
            .texOffs(175, 272).addBox(-2.2F, -0.95F, -0.3935F, 4.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-12.4F, -42.8F, 17.0F, 1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r498", CubeListBuilder.create()
            .texOffs(186, 273).addBox(-2.2F, -0.95F, -0.3935F, 4.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-12.4F, -42.8F, 17.0F, 1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r499", CubeListBuilder.create()
            .texOffs(197, 273).addBox(-2.2F, -0.95F, -0.3935F, 4.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-12.4F, -42.8F, 17.0F, 2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r500", CubeListBuilder.create()
            .texOffs(208, 273).addBox(-2.2F, -0.95F, -0.3935F, 4.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-12.4F, -42.8F, 17.0F, -2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r501", CubeListBuilder.create()
            .texOffs(219, 273).addBox(-2.2F, -0.95F, -0.3935F, 4.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-12.4F, -42.8F, 17.0F, -1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r502", CubeListBuilder.create()
            .texOffs(420, 271).addBox(-2.5F, -0.42F, -0.42F, 5.0F, 0.84F, 0.84F, CubeDeformation.NONE), PartPose.offsetAndRotation(-18.6F, -38.5F, 9.6F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r503", CubeListBuilder.create()
            .texOffs(432, 271).addBox(-2.5F, -0.42F, -0.42F, 5.0F, 0.84F, 0.84F, CubeDeformation.NONE), PartPose.offsetAndRotation(-18.6F, -38.5F, 21.8F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r504", CubeListBuilder.create()
            .texOffs(444, 271).addBox(-2.5F, -0.42F, -0.42F, 5.0F, 0.84F, 0.84F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -38.5F, 21.8F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r505", CubeListBuilder.create()
            .texOffs(220, 269).addBox(-6.1F, -0.38F, -0.38F, 12.2F, 0.76F, 0.76F, NSDU), PartPose.offsetAndRotation(-18.6F, -38.5F, 15.7F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r506", CubeListBuilder.create()
            .texOffs(170, 266).addBox(-9.3F, -0.38F, -0.38F, 18.6F, 0.76F, 0.76F, NSDU), PartPose.offsetAndRotation(-9.3F, -38.5F, 21.8F, -3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r507", CubeListBuilder.create()
            .texOffs(246, 269).addBox(-6.1F, -0.38F, -0.38F, 12.2F, 0.76F, 0.76F, CubeDeformation.NONE), PartPose.offsetAndRotation(-18.6F, -41.0F, 15.7F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r508", CubeListBuilder.create()
            .texOffs(209, 267).addBox(-9.3F, -0.38F, -0.38F, 18.6F, 0.76F, 0.76F, CubeDeformation.NONE), PartPose.offsetAndRotation(-9.3F, -41.0F, 21.8F, -3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r509", CubeListBuilder.create()
            .texOffs(156, 253).addBox(-0.4874F, -1.5F, -0.6F, 0.9748F, 1.5F, 1.2F, D), PartPose.offsetAndRotation(-13.0F, -28.8F, -11.0F, -1.5708F, 0.3142F, 0.0F));
        trim_detail.addOrReplaceChild("r510", CubeListBuilder.create()
            .texOffs(161, 253).addBox(-0.4874F, -1.5F, -0.6F, 0.9748F, 1.5F, 1.2F, D), PartPose.offsetAndRotation(-13.0F, -28.8F, -11.0F, -1.5708F, 0.9425F, 0.0F));
        trim_detail.addOrReplaceChild("r511", CubeListBuilder.create()
            .texOffs(166, 253).addBox(-0.4874F, -1.5F, -0.6F, 0.9748F, 1.5F, 1.2F, D), PartPose.offsetAndRotation(-13.0F, -28.8F, -11.0F, -1.5708F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r512", CubeListBuilder.create()
            .texOffs(171, 253).addBox(-0.4874F, -1.5F, -0.6F, 0.9748F, 1.5F, 1.2F, D), PartPose.offsetAndRotation(-13.0F, -28.8F, -11.0F, 1.5708F, 0.9425F, 3.1416F));
        trim_detail.addOrReplaceChild("r513", CubeListBuilder.create()
            .texOffs(176, 253).addBox(-0.4874F, -1.5F, -0.6F, 0.9748F, 1.5F, 1.2F, D), PartPose.offsetAndRotation(-13.0F, -28.8F, -11.0F, 1.5708F, 0.3142F, 3.1416F));
        trim_detail.addOrReplaceChild("r514", CubeListBuilder.create()
            .texOffs(181, 253).addBox(-0.4874F, -1.5F, -0.6F, 0.9748F, 1.5F, 1.2F, D), PartPose.offsetAndRotation(-13.0F, -28.8F, -11.0F, 1.5708F, -0.3142F, -3.1416F));
        trim_detail.addOrReplaceChild("r515", CubeListBuilder.create()
            .texOffs(186, 253).addBox(-0.4874F, -1.5F, -0.6F, 0.9748F, 1.5F, 1.2F, D), PartPose.offsetAndRotation(-13.0F, -28.8F, -11.0F, 1.5708F, -0.9425F, -3.1416F));
        trim_detail.addOrReplaceChild("r516", CubeListBuilder.create()
            .texOffs(191, 255).addBox(-0.4874F, -1.5F, -0.6F, 0.9748F, 1.5F, 1.2F, D), PartPose.offsetAndRotation(-13.0F, -28.8F, -11.0F, -1.5708F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r517", CubeListBuilder.create()
            .texOffs(196, 255).addBox(-0.4874F, -1.5F, -0.6F, 0.9748F, 1.5F, 1.2F, D), PartPose.offsetAndRotation(-13.0F, -28.8F, -11.0F, -1.5708F, -0.9425F, 0.0F));
        trim_detail.addOrReplaceChild("r518", CubeListBuilder.create()
            .texOffs(201, 255).addBox(-0.4874F, -1.5F, -0.6F, 0.9748F, 1.5F, 1.2F, D), PartPose.offsetAndRotation(-13.0F, -28.8F, -11.0F, -1.5708F, -0.3142F, 0.0F));
        trim_detail.addOrReplaceChild("r519", CubeListBuilder.create()
            .texOffs(206, 255).addBox(-0.4874F, -1.5F, -0.55F, 0.9748F, 1.5F, 1.1F, D), PartPose.offsetAndRotation(-13.0F, -33.35F, 1.6F, -1.5708F, 0.3142F, 0.0F));
        trim_detail.addOrReplaceChild("r520", CubeListBuilder.create()
            .texOffs(211, 255).addBox(-0.4874F, -1.5F, -0.55F, 0.9748F, 1.5F, 1.1F, D), PartPose.offsetAndRotation(-13.0F, -33.35F, 1.6F, -1.5708F, 0.9425F, 0.0F));
        trim_detail.addOrReplaceChild("r521", CubeListBuilder.create()
            .texOffs(216, 255).addBox(-0.4874F, -1.5F, -0.55F, 0.9748F, 1.5F, 1.1F, D), PartPose.offsetAndRotation(-13.0F, -33.35F, 1.6F, -1.5708F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r522", CubeListBuilder.create()
            .texOffs(221, 255).addBox(-0.4874F, -1.5F, -0.55F, 0.9748F, 1.5F, 1.1F, D), PartPose.offsetAndRotation(-13.0F, -33.35F, 1.6F, 1.5708F, 0.9425F, 3.1416F));
        trim_detail.addOrReplaceChild("r523", CubeListBuilder.create()
            .texOffs(226, 255).addBox(-0.4874F, -1.5F, -0.55F, 0.9748F, 1.5F, 1.1F, D), PartPose.offsetAndRotation(-13.0F, -33.35F, 1.6F, 1.5708F, 0.3142F, 3.1416F));
        trim_detail.addOrReplaceChild("r524", CubeListBuilder.create()
            .texOffs(231, 255).addBox(-0.4874F, -1.5F, -0.55F, 0.9748F, 1.5F, 1.1F, D), PartPose.offsetAndRotation(-13.0F, -33.35F, 1.6F, 1.5708F, -0.3142F, -3.1416F));
        trim_detail.addOrReplaceChild("r525", CubeListBuilder.create()
            .texOffs(236, 255).addBox(-0.4874F, -1.5F, -0.55F, 0.9748F, 1.5F, 1.1F, D), PartPose.offsetAndRotation(-13.0F, -33.35F, 1.6F, 1.5708F, -0.9425F, -3.1416F));
        trim_detail.addOrReplaceChild("r526", CubeListBuilder.create()
            .texOffs(241, 255).addBox(-0.4874F, -1.5F, -0.55F, 0.9748F, 1.5F, 1.1F, D), PartPose.offsetAndRotation(-13.0F, -33.35F, 1.6F, -1.5708F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r527", CubeListBuilder.create()
            .texOffs(246, 255).addBox(-0.4874F, -1.5F, -0.55F, 0.9748F, 1.5F, 1.1F, D), PartPose.offsetAndRotation(-13.0F, -33.35F, 1.6F, -1.5708F, -0.9425F, 0.0F));
        trim_detail.addOrReplaceChild("r528", CubeListBuilder.create()
            .texOffs(251, 255).addBox(-0.4874F, -1.5F, -0.55F, 0.9748F, 1.5F, 1.1F, D), PartPose.offsetAndRotation(-13.0F, -33.35F, 1.6F, -1.5708F, -0.3142F, 0.0F));
        trim_detail.addOrReplaceChild("r529", CubeListBuilder.create()
            .texOffs(108, 270).addBox(-3.5F, -0.42F, -0.42F, 7.0F, 0.84F, 0.84F, CubeDeformation.NONE), PartPose.offsetAndRotation(-18.4F, -31.9F, -16.4F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r530", CubeListBuilder.create()
            .texOffs(124, 270).addBox(-3.5F, -0.42F, -0.42F, 7.0F, 0.84F, 0.84F, CubeDeformation.NONE), PartPose.offsetAndRotation(-18.4F, -31.9F, -6.4F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r531", CubeListBuilder.create()
            .texOffs(393, 269).addBox(-5.0F, -0.38F, -0.38F, 10.0F, 0.76F, 0.76F, NSDU), PartPose.offsetAndRotation(-18.4F, -31.9F, -11.4F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r532", CubeListBuilder.create()
            .texOffs(415, 269).addBox(-5.0F, -0.38F, -0.38F, 10.0F, 0.76F, 0.76F, CubeDeformation.NONE), PartPose.offsetAndRotation(-18.4F, -35.4F, -11.4F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r533", CubeListBuilder.create()
            .texOffs(387, 273).addBox(-0.745F, -0.35F, -0.55F, 1.49F, 0.7F, 1.1F, NSEDU), PartPose.offsetAndRotation(-19.7F, -31.25F, -15.95F, 0.024F, 0.0672F, 0.343F));
        trim_detail.addOrReplaceChild("r534", CubeListBuilder.create()
            .texOffs(477, 263).addBox(-7.9675F, -0.56F, -0.36F, 15.9351F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(18.9885F, -36.5214F, -16.2207F, -1.5708F, 0.0628F, 1.5492F));
        trim_detail.addOrReplaceChild("r535", CubeListBuilder.create()
            .texOffs(477, 265).addBox(-7.9676F, -0.56F, -0.36F, 15.9351F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(5.4115F, -36.5214F, -16.2207F, -1.5708F, 0.0628F, 1.5923F));
        trim_detail.addOrReplaceChild("r536", CubeListBuilder.create()
            .texOffs(248, 267).addBox(-7.9533F, -0.56F, -0.36F, 15.9065F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(18.9882F, -36.5381F, 5.0701F, -1.5708F, 0.0189F, -1.5923F));
        trim_detail.addOrReplaceChild("r537", CubeListBuilder.create()
            .texOffs(282, 267).addBox(-7.9532F, -0.56F, -0.36F, 15.9065F, 1.12F, 0.72F, NSEDU), PartPose.offsetAndRotation(5.4118F, -36.5381F, 5.0701F, -1.5708F, 0.0189F, -1.5492F));
        trim_detail.addOrReplaceChild("r538", CubeListBuilder.create()
            .texOffs(419, 263).addBox(-11.6182F, -0.42F, -0.3F, 23.2364F, 0.84F, 0.6F, SWEDU), PartPose.offsetAndRotation(18.6501F, -34.5871F, -18.05F, -1.5708F, 0.0517F, 1.5492F));
        trim_detail.addOrReplaceChild("r539", CubeListBuilder.create()
            .texOffs(0, 264).addBox(-11.6182F, -0.42F, -0.3F, 23.2364F, 0.84F, 0.6F, NWDU), PartPose.offsetAndRotation(5.7499F, -34.5871F, -18.05F, -1.5708F, 0.0517F, 1.5923F));
        trim_detail.addOrReplaceChild("r540", CubeListBuilder.create()
            .texOffs(48, 264).addBox(-11.6053F, -0.42F, -0.3F, 23.2108F, 0.84F, 0.6F, NSWDU), PartPose.offsetAndRotation(18.6501F, -34.5871F, 6.8F, -1.5708F, -0.0215F, 1.5492F));
        trim_detail.addOrReplaceChild("r541", CubeListBuilder.create()
            .texOffs(96, 264).addBox(-11.6054F, -0.42F, -0.3F, 23.2108F, 0.84F, 0.6F, NSWDU), PartPose.offsetAndRotation(5.7499F, -34.5871F, 6.8F, -1.5708F, -0.0215F, 1.5923F));
        trim_detail.addOrReplaceChild("r542", CubeListBuilder.create()
            .texOffs(223, 262).addBox(-11.6182F, -0.24F, -0.5F, 23.2364F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(18.05F, -34.6F, -18.4F, -1.5708F, 0.0517F, 1.5492F));
        trim_detail.addOrReplaceChild("r543", CubeListBuilder.create()
            .texOffs(272, 263).addBox(-11.6182F, -0.24F, -0.5F, 23.2364F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(6.35F, -34.6F, -18.4F, -1.5708F, 0.0517F, 1.5923F));
        trim_detail.addOrReplaceChild("r544", CubeListBuilder.create()
            .texOffs(321, 263).addBox(-11.6054F, -0.24F, -0.5F, 23.2108F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(18.05F, -34.6F, 7.15F, -1.5708F, -0.0215F, 1.5492F));
        trim_detail.addOrReplaceChild("r545", CubeListBuilder.create()
            .texOffs(370, 263).addBox(-11.6054F, -0.24F, -0.5F, 23.2108F, 0.48F, 1.0F, NSWDU), PartPose.offsetAndRotation(6.35F, -34.6F, 7.15F, -1.5708F, -0.0215F, 1.5923F));
        trim_detail.addOrReplaceChild("r546", CubeListBuilder.create()
            .texOffs(380, 273).addBox(-5.832F, -22.1F, -20.15F, 2.3F, 1.1F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r547", CubeListBuilder.create()
            .texOffs(47, 266).addBox(-10.1022F, -0.4F, -0.4F, 20.2045F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(20.55F, -30.1F, -16.25F, -1.5708F, 0.0148F, 1.5559F));
        trim_detail.addOrReplaceChild("r548", CubeListBuilder.create()
            .texOffs(393, 273).addBox(-0.7F, -0.35F, -0.35F, 1.4F, 0.7F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(20.0F, -20.0F, -16.3F, -3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r549", CubeListBuilder.create()
            .texOffs(398, 273).addBox(-0.7F, -0.35F, -0.35F, 1.4F, 0.7F, 0.7F, NSWDU), PartPose.offsetAndRotation(20.0F, -40.2F, -16.3F, -3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r550", CubeListBuilder.create()
            .texOffs(114, 276).addBox(-3.1039F, -0.22F, -0.22F, 6.2079F, 0.44F, 0.44F, NSWDU), PartPose.offsetAndRotation(10.5575F, -25.6F, -19.175F, 3.1212F, 0.0242F, 2.4412F));
        trim_detail.addOrReplaceChild("r551", CubeListBuilder.create()
            .texOffs(364, 273).addBox(-1.4765F, -0.3F, -0.3F, 2.953F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(20.7F, -40.7F, -18.9F, 2.9466F, -0.4939F, -2.7468F));
        trim_detail.addOrReplaceChild("r552", CubeListBuilder.create()
            .texOffs(372, 273).addBox(-1.4765F, -0.3F, -0.3F, 2.953F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(3.7F, -40.7F, -18.9F, 0.195F, -0.4939F, -0.3948F));
        trim_detail.addOrReplaceChild("r553", CubeListBuilder.create()
            .texOffs(358, 271).addBox(8.2F, -39.7F, 6.5F, 5.6F, 0.7F, 1.1F, NSWED)
            .texOffs(440, 273).addBox(11.9F, -41.0F, 6.9F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(442, 273).addBox(9.7F, -41.0F, 6.9F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(312, 104).addBox(14.5F, -39.5F, 7.7F, 0.8F, 9.5F, 0.15F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -2.0126F, -5.5482F, -0.2094F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r554", CubeListBuilder.create()
            .texOffs(344, 255).addBox(15.6F, -1.3F, -31.6F, 1.4F, 1.8F, 0.4F, NWEDU)
            .texOffs(348, 255).addBox(5.0F, -1.3F, -31.6F, 1.4F, 1.8F, 0.4F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r555", CubeListBuilder.create()
            .texOffs(160, 276).addBox(-1.3F, -0.25F, -0.25F, 2.6F, 0.5F, 0.5F, NSDU), PartPose.offsetAndRotation(16.3F, -32.4803F, 0.6257F, -1.5708F, 0.1745F, 1.5708F));
        trim_detail.addOrReplaceChild("r556", CubeListBuilder.create()
            .texOffs(90, 253).addBox(15.6F, -35.1F, -0.3F, 1.4F, 1.5F, 1.4F, CubeDeformation.NONE)
            .texOffs(96, 253).addBox(5.0F, -35.1F, -0.3F, 1.4F, 1.5F, 1.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -0.5435F, -5.4117F, -0.1745F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r557", CubeListBuilder.create()
            .texOffs(167, 276).addBox(-1.3F, -0.25F, -0.25F, 2.6F, 0.5F, 0.5F, NSDU), PartPose.offsetAndRotation(5.7F, -32.4803F, 0.6257F, -1.5708F, 0.1745F, 1.5708F));
        trim_detail.addOrReplaceChild("r558", CubeListBuilder.create()
            .texOffs(192, 269).addBox(-6.5F, -0.4F, -0.4F, 13.0F, 0.8F, 0.8F, NSWDU), PartPose.offsetAndRotation(6.0F, -25.5F, -6.6F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r559", CubeListBuilder.create()
            .texOffs(347, 269).addBox(-5.361F, -0.32F, -0.32F, 10.7219F, 0.64F, 0.64F, NSDU), PartPose.offsetAndRotation(12.7F, -24.3F, -8.8F, -1.5708F, 0.1498F, 1.5897F));
    }

    private static void trim2(PartDefinition root) {
        PartDefinition trim_detail = root.getChild("trim").getChild("detail");
        trim_detail.addOrReplaceChild("r560", CubeListBuilder.create()
            .texOffs(370, 269).addBox(-5.361F, -0.32F, -0.32F, 10.7219F, 0.64F, 0.64F, NSDU), PartPose.offsetAndRotation(9.3F, -24.3F, -8.8F, -1.5708F, 0.1498F, 1.5519F));
        trim_detail.addOrReplaceChild("r561", CubeListBuilder.create()
            .texOffs(382, 267).addBox(-7.6F, -1.2F, -0.3899F, 15.2F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -22.5F, -21.0F, -2.8274F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r562", CubeListBuilder.create()
            .texOffs(414, 267).addBox(-7.6F, -1.2F, -0.3899F, 15.2F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -22.5F, -21.0F, -2.1991F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r563", CubeListBuilder.create()
            .texOffs(446, 267).addBox(-7.6F, -1.2F, -0.3899F, 15.2F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -22.5F, -21.0F, -1.5708F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r564", CubeListBuilder.create()
            .texOffs(478, 267).addBox(-7.6F, -1.2F, -0.3899F, 15.2F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -22.5F, -21.0F, -0.9425F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r565", CubeListBuilder.create()
            .texOffs(0, 268).addBox(-7.6F, -1.2F, -0.3899F, 15.2F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -22.5F, -21.0F, -0.3142F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r566", CubeListBuilder.create()
            .texOffs(32, 268).addBox(-7.6F, -1.2F, -0.3899F, 15.2F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -22.5F, -21.0F, 0.3142F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r567", CubeListBuilder.create()
            .texOffs(64, 268).addBox(-7.6F, -1.2F, -0.3899F, 15.2F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -22.5F, -21.0F, 0.9425F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r568", CubeListBuilder.create()
            .texOffs(96, 268).addBox(-7.6F, -1.2F, -0.3899F, 15.2F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -22.5F, -21.0F, 1.5708F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r569", CubeListBuilder.create()
            .texOffs(128, 268).addBox(-7.6F, -1.2F, -0.3899F, 15.2F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -22.5F, -21.0F, 2.1991F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r570", CubeListBuilder.create()
            .texOffs(160, 268).addBox(-7.6F, -1.2F, -0.3899F, 15.2F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -22.5F, -21.0F, 2.8274F, 0.0F, -3.1416F));
    }

    private static void body(PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(408, 37).addBox(-19.6F, -33.0F, 8.6F, 39.2F, 16.2F, 0.0F, N)
            .texOffs(433, 255).addBox(-19.6F, -35.0F, 8.6F, 39.2F, 2.0F, 0.0F, N)
            .texOffs(408, 19).addBox(-20.2F, -32.0F, 22.6F, 40.4F, 17.2F, 0.0F, N)
            .texOffs(0, 256).addBox(-20.2F, -33.8F, 22.6F, 40.4F, 1.8F, 0.0F, N)
            .texOffs(447, 103).addBox(-17.8F, -26.6F, -17.4F, 9.4F, 9.6F, 0.0F, N), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r571", CubeListBuilder.create()
            .texOffs(477, 122).addBox(-8.1F, -3.5F, 0.0F, 16.2F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(-19.6F, -24.9F, 12.1F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r572", CubeListBuilder.create()
            .texOffs(262, 123).addBox(-8.1F, -3.5F, 0.0F, 16.2F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(19.6F, -24.9F, 12.1F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r573", CubeListBuilder.create()
            .texOffs(85, 247).addBox(-3.5F, -1.118F, 0.0F, 7.0F, 2.2361F, 0.0F, N), PartPose.offsetAndRotation(-19.1F, -34.0F, 12.1F, -0.4636F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r574", CubeListBuilder.create()
            .texOffs(99, 247).addBox(-3.5F, -1.118F, 0.0F, 7.0F, 2.2361F, 0.0F, N), PartPose.offsetAndRotation(19.1F, -34.0F, 12.1F, -0.4636F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r575", CubeListBuilder.create()
            .texOffs(113, 247).addBox(-3.5F, -1.3F, 0.0F, 7.0F, 2.6F, 0.0F, N), PartPose.offsetAndRotation(-17.4F, -35.5F, 12.1F, -1.176F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r576", CubeListBuilder.create()
            .texOffs(127, 247).addBox(-3.5F, -1.3F, 0.0F, 7.0F, 2.6F, 0.0F, N), PartPose.offsetAndRotation(17.4F, -35.5F, 12.1F, -1.176F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r577", CubeListBuilder.create()
            .texOffs(373, 129).addBox(-8.1025F, -3.5F, 0.0F, 16.2049F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(-8.1F, -36.2F, 12.1F, -1.5708F, 0.0F, -0.0247F));
        body.addOrReplaceChild("r578", CubeListBuilder.create()
            .texOffs(406, 129).addBox(-8.1025F, -3.5F, 0.0F, 16.2049F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(8.1F, -36.2F, 12.1F, -1.5708F, 0.0F, 0.0247F));
        body.addOrReplaceChild("r579", CubeListBuilder.create()
            .texOffs(439, 129).addBox(-8.1F, -3.5F, 0.0F, 16.2F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(-19.6F, -24.9F, 19.1F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r580", CubeListBuilder.create()
            .texOffs(472, 129).addBox(-8.1F, -3.5F, 0.0F, 16.2F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(19.6F, -24.9F, 19.1F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r581", CubeListBuilder.create()
            .texOffs(141, 247).addBox(-3.5F, -1.118F, 0.0F, 7.0F, 2.2361F, 0.0F, N), PartPose.offsetAndRotation(-19.1F, -34.0F, 19.1F, -0.4636F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r582", CubeListBuilder.create()
            .texOffs(155, 247).addBox(-3.5F, -1.118F, 0.0F, 7.0F, 2.2361F, 0.0F, N), PartPose.offsetAndRotation(19.1F, -34.0F, 19.1F, -0.4636F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r583", CubeListBuilder.create()
            .texOffs(169, 247).addBox(-3.5F, -1.3F, 0.0F, 7.0F, 2.6F, 0.0F, N), PartPose.offsetAndRotation(-17.4F, -35.5F, 19.1F, -1.176F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r584", CubeListBuilder.create()
            .texOffs(183, 247).addBox(-3.5F, -1.3F, 0.0F, 7.0F, 2.6F, 0.0F, N), PartPose.offsetAndRotation(17.4F, -35.5F, 19.1F, -1.176F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r585", CubeListBuilder.create()
            .texOffs(0, 130).addBox(-8.1025F, -3.5F, 0.0F, 16.2049F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(-8.1F, -36.2F, 19.1F, -1.5708F, 0.0F, -0.0247F));
        body.addOrReplaceChild("r586", CubeListBuilder.create()
            .texOffs(33, 130).addBox(-8.1025F, -3.5F, 0.0F, 16.2049F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(8.1F, -36.2F, 19.1F, -1.5708F, 0.0F, 0.0247F));
        body.addOrReplaceChild("r587", CubeListBuilder.create()
            .texOffs(230, 273).addBox(-2.2543F, -0.7797F, 0.0F, 4.5087F, 1.5594F, 0.0F, N), PartPose.offsetAndRotation(-19.5F, -14.2F, 24.8F, -2.4489F, 1.4801F, 3.1416F));
        body.addOrReplaceChild("r588", CubeListBuilder.create()
            .texOffs(240, 273).addBox(-2.2543F, -0.7797F, 0.0F, 4.5087F, 1.5594F, 0.0F, N), PartPose.offsetAndRotation(19.5F, -14.2F, 24.8F, -2.4489F, -1.4801F, -3.1416F));
        body.addOrReplaceChild("r589", CubeListBuilder.create()
            .texOffs(439, 167).addBox(-8.6F, -2.2091F, 0.0F, 17.2F, 4.4181F, 0.0F, N), PartPose.offsetAndRotation(-20.0F, -23.4F, 24.8F, 1.6615F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r590", CubeListBuilder.create()
            .texOffs(474, 167).addBox(-8.6F, -2.2091F, 0.0F, 17.2F, 4.4181F, 0.0F, N), PartPose.offsetAndRotation(20.0F, -23.4F, 24.8F, -1.6615F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r591", CubeListBuilder.create()
            .texOffs(63, 250).addBox(-2.2815F, -1.202F, 0.0F, 4.563F, 2.404F, 0.0F, N), PartPose.offsetAndRotation(-19.2F, -32.9F, 24.8F, 2.417F, 1.4801F, -3.1416F));
        body.addOrReplaceChild("r592", CubeListBuilder.create()
            .texOffs(73, 250).addBox(-2.2815F, -1.202F, 0.0F, 4.563F, 2.404F, 0.0F, N), PartPose.offsetAndRotation(19.2F, -32.9F, 24.8F, 2.417F, -1.4801F, 3.1416F));
        body.addOrReplaceChild("r593", CubeListBuilder.create()
            .texOffs(83, 250).addBox(-2.3177F, -1.2602F, 0.0F, 4.6354F, 2.5205F, 0.0F, N), PartPose.offsetAndRotation(-17.2F, -34.2F, 24.8F, -1.8938F, -1.4801F, 0.0F));
        body.addOrReplaceChild("r594", CubeListBuilder.create()
            .texOffs(93, 250).addBox(-2.3177F, -1.2602F, 0.0F, 4.6354F, 2.5205F, 0.0F, N), PartPose.offsetAndRotation(17.2F, -34.2F, 24.8F, -1.8938F, 1.4801F, 0.0F));
        body.addOrReplaceChild("r595", CubeListBuilder.create()
            .texOffs(228, 163).addBox(-16.2F, -2.2F, 0.0F, 32.4F, 4.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -34.6F, 24.8F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r596", CubeListBuilder.create()
            .texOffs(322, 273).addBox(-2.246F, -0.7519F, 0.0F, 4.4921F, 1.5038F, 0.0F, N), PartPose.offsetAndRotation(-18.2F, -14.4F, 28.7F, -2.7F, 0.9891F, 2.9617F));
        body.addOrReplaceChild("r597", CubeListBuilder.create()
            .texOffs(331, 273).addBox(-2.246F, -0.7519F, 0.0F, 4.4921F, 1.5038F, 0.0F, N), PartPose.offsetAndRotation(18.2F, -14.4F, 28.7F, -2.7F, -0.9891F, -2.9617F));
        body.addOrReplaceChild("r598", CubeListBuilder.create()
            .texOffs(0, 168).addBox(-8.6F, -2.0248F, 0.0F, 17.2F, 4.0497F, 0.0F, N), PartPose.offsetAndRotation(-18.7F, -23.4F, 28.7F, 2.1451F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r599", CubeListBuilder.create()
            .texOffs(35, 168).addBox(-8.6F, -2.0248F, 0.0F, 17.2F, 4.0497F, 0.0F, N), PartPose.offsetAndRotation(18.7F, -23.4F, 28.7F, -2.1451F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r600", CubeListBuilder.create()
            .texOffs(103, 250).addBox(-2.3787F, -1.154F, 0.0F, 4.7575F, 2.3079F, 0.0F, N), PartPose.offsetAndRotation(-17.9F, -32.7F, 28.7F, 2.6711F, 0.9891F, -2.9617F));
        body.addOrReplaceChild("r601", CubeListBuilder.create()
            .texOffs(113, 250).addBox(-2.3787F, -1.154F, 0.0F, 4.7575F, 2.3079F, 0.0F, N), PartPose.offsetAndRotation(17.9F, -32.7F, 28.7F, 2.6711F, -0.9891F, 2.9617F));
        body.addOrReplaceChild("r602", CubeListBuilder.create()
            .texOffs(491, 249).addBox(-2.6441F, -1.1084F, 0.0F, 5.2883F, 2.2168F, 0.0F, N), PartPose.offsetAndRotation(-15.9F, -34.0F, 28.7F, 2.1516F, 0.9891F, -2.9617F));
        body.addOrReplaceChild("r603", CubeListBuilder.create()
            .texOffs(0, 250).addBox(-2.6441F, -1.1084F, 0.0F, 5.2883F, 2.2168F, 0.0F, N), PartPose.offsetAndRotation(15.9F, -34.0F, 28.7F, 2.1516F, -0.9891F, 2.9617F));
        body.addOrReplaceChild("r604", CubeListBuilder.create()
            .texOffs(132, 190).addBox(-15.8F, -1.7117F, 0.0F, 31.6F, 3.4234F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -34.4F, 28.7F, -1.6879F, 0.0F, 0.0F));
        body.addOrReplaceChild("r605", CubeListBuilder.create()
            .texOffs(104, 168).addBox(-8.25F, -2.3259F, 0.0F, 16.4F, 4.6519F, 0.0F, N), PartPose.offsetAndRotation(-15.5F, -23.35F, 31.4F, 2.6972F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r606", CubeListBuilder.create()
            .texOffs(137, 168).addBox(-8.25F, -2.3259F, 0.0F, 16.4F, 4.6519F, 0.0F, N), PartPose.offsetAndRotation(15.5F, -23.35F, 31.4F, -2.6972F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r607", CubeListBuilder.create()
            .texOffs(467, 249).addBox(-2.8961F, -1.0875F, 0.0F, 5.7922F, 2.175F, 0.0F, N), PartPose.offsetAndRotation(-14.7F, -32.0F, 31.4F, 2.9195F, 0.4338F, -2.9078F));
        body.addOrReplaceChild("r608", CubeListBuilder.create()
            .texOffs(479, 249).addBox(-2.8961F, -1.0875F, 0.0F, 5.7922F, 2.175F, 0.0F, N), PartPose.offsetAndRotation(14.7F, -32.0F, 31.4F, 2.9195F, -0.4338F, 2.9078F));
        body.addOrReplaceChild("r609", CubeListBuilder.create()
            .texOffs(330, 271).addBox(-3.3542F, -0.8056F, 0.0F, 6.7085F, 1.6113F, 0.0F, N), PartPose.offsetAndRotation(-12.7F, -33.3F, 31.4F, 2.5463F, 0.4338F, -2.9078F));
        body.addOrReplaceChild("r610", CubeListBuilder.create()
            .texOffs(344, 271).addBox(-3.3542F, -0.8056F, 0.0F, 6.7085F, 1.6113F, 0.0F, N), PartPose.offsetAndRotation(12.7F, -33.3F, 31.4F, 2.5463F, -0.4338F, 2.9078F));
        body.addOrReplaceChild("r611", CubeListBuilder.create()
            .texOffs(252, 226).addBox(-13.6F, -1.118F, 0.0F, 27.2F, 2.2361F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -33.7F, 31.4F, 2.0344F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r612", CubeListBuilder.create()
            .texOffs(80, 42).addBox(-13.4F, -7.3F, 0.0F, 26.8F, 14.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -23.3F, 32.4F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r613", CubeListBuilder.create()
            .texOffs(169, 262).addBox(-13.4F, -0.9F, 0.0F, 26.8F, 1.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -31.5F, 32.4F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r614", CubeListBuilder.create()
            .texOffs(420, 243).addBox(-4.7F, -1.1526F, 0.0F, 9.4F, 2.3051F, 0.0F, N), PartPose.offsetAndRotation(-13.1F, -27.5F, -16.68F, -0.6747F, 0.0F, 0.0F));
        body.addOrReplaceChild("r615", CubeListBuilder.create()
            .texOffs(330, 240).addBox(-4.8F, -1.2728F, 0.0F, 9.6F, 2.5456F, 0.0F, N), PartPose.offsetAndRotation(-18.7F, -21.8F, -16.5F, 0.7854F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r616", CubeListBuilder.create()
            .texOffs(12, 253).addBox(-1.2728F, -1.359F, 0.0F, 2.5456F, 2.7179F, 0.0F, N), PartPose.offsetAndRotation(-17.98F, -27.5F, -15.78F, -0.847F, 0.7854F, 0.0F));
        body.addOrReplaceChild("r617", CubeListBuilder.create()
            .texOffs(255, 104).addBox(-4.4F, -4.8F, 0.0F, 8.8F, 9.6F, 0.0F, N), PartPose.offsetAndRotation(-19.6F, -21.8F, -11.2F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r618", CubeListBuilder.create()
            .texOffs(0, 244).addBox(-4.4F, -1.1526F, 0.0F, 8.8F, 2.3051F, 0.0F, N), PartPose.offsetAndRotation(-18.88F, -27.5F, -11.2F, -0.6747F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r619", CubeListBuilder.create()
            .texOffs(350, 240).addBox(-4.8F, -1.2728F, 0.0F, 9.6F, 2.5456F, 0.0F, N), PartPose.offsetAndRotation(-18.7F, -21.8F, -5.9F, 2.3562F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r620", CubeListBuilder.create()
            .texOffs(18, 253).addBox(-1.2728F, -1.359F, 0.0F, 2.5456F, 2.7179F, 0.0F, N), PartPose.offsetAndRotation(-17.98F, -27.5F, -6.62F, 2.2946F, 0.7854F, 3.1416F));
        body.addOrReplaceChild("r621", CubeListBuilder.create()
            .texOffs(439, 243).addBox(-4.7F, -1.1526F, 0.0F, 9.4F, 2.3051F, 0.0F, N), PartPose.offsetAndRotation(-13.1F, -27.5F, -5.72F, 2.4669F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r622", CubeListBuilder.create()
            .texOffs(370, 240).addBox(-4.8F, -1.2728F, 0.0F, 9.6F, 2.5456F, 0.0F, N), PartPose.offsetAndRotation(-7.5F, -21.8F, -5.9F, -2.3562F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r623", CubeListBuilder.create()
            .texOffs(24, 253).addBox(-1.2728F, -1.359F, 0.0F, 2.5456F, 2.7179F, 0.0F, N), PartPose.offsetAndRotation(-8.22F, -27.5F, -6.62F, 2.2946F, -0.7854F, -3.1416F));
        body.addOrReplaceChild("r624", CubeListBuilder.create()
            .texOffs(273, 104).addBox(-4.4F, -4.8F, 0.0F, 8.8F, 9.6F, 0.0F, N), PartPose.offsetAndRotation(-6.6F, -21.8F, -11.2F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r625", CubeListBuilder.create()
            .texOffs(18, 244).addBox(-4.4F, -1.1526F, 0.0F, 8.8F, 2.3051F, 0.0F, N), PartPose.offsetAndRotation(-7.32F, -27.5F, -11.2F, -0.6747F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r626", CubeListBuilder.create()
            .texOffs(390, 240).addBox(-4.8F, -1.2728F, 0.0F, 9.6F, 2.5456F, 0.0F, N), PartPose.offsetAndRotation(-7.5F, -21.8F, -16.5F, -0.7854F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r627", CubeListBuilder.create()
            .texOffs(30, 253).addBox(-1.2728F, -1.359F, 0.0F, 2.5456F, 2.7179F, 0.0F, N), PartPose.offsetAndRotation(-8.22F, -27.5F, -15.78F, -0.847F, -0.7854F, 0.0F));
        body.addOrReplaceChild("r628", CubeListBuilder.create()
            .texOffs(158, 95).addBox(-5.06F, -4.76F, 0.0F, 10.12F, 9.52F, 0.0F, N), PartPose.offsetAndRotation(-13.1F, -28.4F, -11.2F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r629", CubeListBuilder.create()
            .texOffs(399, 94).addBox(-7.1F, -4.7F, 0.0F, 14.2F, 9.4F, 0.0F, N), PartPose.offsetAndRotation(-13.1F, -24.1F, -5.0F, 0.0F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r630", CubeListBuilder.create()
            .texOffs(458, 243).addBox(-4.7F, -1.1526F, 0.0F, 9.4F, 2.3051F, 0.0F, N), PartPose.offsetAndRotation(-13.1F, -32.1F, -4.28F, -0.6747F, 0.0F, 0.0F));
        body.addOrReplaceChild("r631", CubeListBuilder.create()
            .texOffs(308, 237).addBox(-7.1F, -1.2728F, 0.0F, 14.2F, 2.5456F, 0.0F, N), PartPose.offsetAndRotation(-18.7F, -24.1F, -4.1F, 0.7854F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r632", CubeListBuilder.create()
            .texOffs(36, 253).addBox(-1.2728F, -1.359F, 0.0F, 2.5456F, 2.7179F, 0.0F, N), PartPose.offsetAndRotation(-17.98F, -32.1F, -3.38F, -0.847F, 0.7854F, 0.0F));
        body.addOrReplaceChild("r633", CubeListBuilder.create()
            .texOffs(475, 94).addBox(-7.1F, -5.0F, 0.0F, 14.2F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-19.6F, -24.1F, 1.8F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r634", CubeListBuilder.create()
            .texOffs(410, 240).addBox(-5.0F, -1.1526F, 0.0F, 10.0F, 2.3051F, 0.0F, N), PartPose.offsetAndRotation(-18.88F, -32.1F, 1.8F, -0.6747F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r635", CubeListBuilder.create()
            .texOffs(337, 237).addBox(-7.1F, -1.2728F, 0.0F, 14.2F, 2.5456F, 0.0F, N), PartPose.offsetAndRotation(-18.7F, -24.1F, 7.7F, 2.3562F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r636", CubeListBuilder.create()
            .texOffs(42, 253).addBox(-1.2728F, -1.359F, 0.0F, 2.5456F, 2.7179F, 0.0F, N), PartPose.offsetAndRotation(-17.98F, -32.1F, 6.98F, 2.2946F, 0.7854F, -3.1416F));
        body.addOrReplaceChild("r637", CubeListBuilder.create()
            .texOffs(0, 95).addBox(-7.1F, -4.7F, 0.0F, 14.2F, 9.4F, 0.0F, N), PartPose.offsetAndRotation(-13.1F, -24.1F, 8.6F, -3.1416F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r638", CubeListBuilder.create()
            .texOffs(477, 243).addBox(-4.7F, -1.1526F, 0.0F, 9.4F, 2.3051F, 0.0F, N), PartPose.offsetAndRotation(-13.1F, -32.1F, 7.88F, 2.4669F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r639", CubeListBuilder.create()
            .texOffs(366, 237).addBox(-7.1F, -1.2728F, 0.0F, 14.2F, 2.5456F, 0.0F, N), PartPose.offsetAndRotation(-7.5F, -24.1F, 7.7F, -2.3562F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r640", CubeListBuilder.create()
            .texOffs(48, 253).addBox(-1.2728F, -1.359F, 0.0F, 2.5456F, 2.7179F, 0.0F, N), PartPose.offsetAndRotation(-8.22F, -32.1F, 6.98F, 2.2946F, -0.7854F, -3.1416F));
        body.addOrReplaceChild("r641", CubeListBuilder.create()
            .texOffs(29, 95).addBox(-7.1F, -5.0F, 0.0F, 14.2F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-6.6F, -24.1F, 1.8F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r642", CubeListBuilder.create()
            .texOffs(430, 240).addBox(-5.0F, -1.1526F, 0.0F, 10.0F, 2.3051F, 0.0F, N), PartPose.offsetAndRotation(-7.32F, -32.1F, 1.8F, -0.6747F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r643", CubeListBuilder.create()
            .texOffs(395, 237).addBox(-7.1F, -1.2728F, 0.0F, 14.2F, 2.5456F, 0.0F, N), PartPose.offsetAndRotation(-7.5F, -24.1F, -4.1F, -0.7854F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r644", CubeListBuilder.create()
            .texOffs(54, 253).addBox(-1.2728F, -1.359F, 0.0F, 2.5456F, 2.7179F, 0.0F, N), PartPose.offsetAndRotation(-8.22F, -32.1F, -3.38F, -0.847F, -0.7854F, 0.0F));
        body.addOrReplaceChild("r645", CubeListBuilder.create()
            .texOffs(442, 82).addBox(-5.06F, -5.36F, 0.0F, 10.12F, 10.72F, 0.0F, N), PartPose.offsetAndRotation(-13.1F, -33.0F, 1.8F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r646", CubeListBuilder.create()
            .texOffs(373, 122).addBox(-13.05F, -3.05F, 0.0F, 25.8F, 6.1F, 0.0F, N), PartPose.offsetAndRotation(19.5F, -20.05F, -5.35F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r647", CubeListBuilder.create()
            .texOffs(425, 122).addBox(-12.75F, -3.05F, 0.0F, 25.8F, 6.1F, 0.0F, N), PartPose.offsetAndRotation(4.9F, -20.05F, -5.35F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r648", CubeListBuilder.create()
            .texOffs(160, 130).addBox(-7.3F, -3.0907F, 0.0F, 14.6F, 6.1814F, 0.0F, N), PartPose.offsetAndRotation(12.2F, -20.05F, -18.5F, 0.1625F, 0.0F, 0.0F));
        body.addOrReplaceChild("r649", CubeListBuilder.create()
            .texOffs(190, 130).addBox(-7.3F, -3.05F, 0.0F, 14.6F, 6.1F, 0.0F, N), PartPose.offsetAndRotation(12.2F, -20.05F, 7.4F, -3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r650", CubeListBuilder.create()
            .texOffs(212, 56).addBox(-14.3233F, -7.64F, 0.0F, 24.2056F, 13.2F, 0.0F, N), PartPose.offsetAndRotation(19.3086F, -31.88F, -13.44F, -1.5708F, 0.0F, 1.5492F));
        body.addOrReplaceChild("r651", CubeListBuilder.create()
            .texOffs(70, 57).addBox(-9.8823F, -7.64F, 0.0F, 24.2056F, 13.2F, 0.0F, N), PartPose.offsetAndRotation(5.0914F, -31.88F, -13.44F, -1.5708F, 0.0F, -1.5492F));
        body.addOrReplaceChild("r652", CubeListBuilder.create()
            .texOffs(119, 57).addBox(-9.8823F, -7.78F, 0.0F, 24.2056F, 13.2F, 0.0F, N), PartPose.offsetAndRotation(19.3086F, -31.88F, 1.98F, 1.5708F, 0.0F, -1.5923F));
        body.addOrReplaceChild("r653", CubeListBuilder.create()
            .texOffs(0, 58).addBox(-14.3233F, -7.78F, 0.0F, 24.2056F, 13.2F, 0.0F, N), PartPose.offsetAndRotation(5.0914F, -31.88F, 1.98F, 1.5708F, 0.0F, 1.5923F));
        body.addOrReplaceChild("r654", CubeListBuilder.create()
            .texOffs(336, 265).addBox(-11.6155F, -0.75F, 0.0F, 23.231F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(18.75F, -34.6F, -18.4F, 0.0F, 0.0517F, 1.5708F));
        body.addOrReplaceChild("r655", CubeListBuilder.create()
            .texOffs(383, 265).addBox(-11.6155F, -0.75F, 0.0F, 23.231F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(5.65F, -34.6F, -18.4F, 0.0F, 0.0517F, 1.5708F));
        body.addOrReplaceChild("r656", CubeListBuilder.create()
            .texOffs(430, 265).addBox(-11.6027F, -0.75F, 0.0F, 23.2054F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(18.75F, -34.6F, 7.15F, -3.1416F, -0.0215F, 1.5708F));
        body.addOrReplaceChild("r657", CubeListBuilder.create()
            .texOffs(0, 266).addBox(-11.6027F, -0.75F, 0.0F, 23.2054F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(5.65F, -34.6F, 7.15F, -3.1416F, -0.0215F, 1.5708F));
        body.addOrReplaceChild("r658", CubeListBuilder.create()
            .texOffs(450, 240).addBox(-4.875F, -1.2209F, 0.0F, 9.75F, 2.4418F, 0.0F, N), PartPose.offsetAndRotation(6.3F, -47.025F, -10.325F, -0.8288F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r659", CubeListBuilder.create()
            .texOffs(470, 240).addBox(-4.875F, -1.2209F, 0.0F, 9.75F, 2.4418F, 0.0F, N), PartPose.offsetAndRotation(18.1F, -47.025F, -10.325F, -0.8288F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r660", CubeListBuilder.create()
            .texOffs(490, 190).addBox(-4.875F, -1.525F, 0.0F, 9.75F, 3.05F, 0.0F, N), PartPose.offsetAndRotation(8.7F, -48.125F, -10.325F, -1.3895F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r661", CubeListBuilder.create()
            .texOffs(490, 194).addBox(-4.875F, -1.525F, 0.0F, 9.75F, 3.05F, 0.0F, N), PartPose.offsetAndRotation(15.7F, -48.125F, -10.325F, -1.7521F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r662", CubeListBuilder.create()
            .texOffs(302, 198).addBox(-4.875F, -2.0F, 0.0F, 9.75F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(12.2F, -48.4F, -10.325F, -1.5708F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r663", CubeListBuilder.create()
            .texOffs(490, 240).addBox(-4.875F, -1.2209F, 0.0F, 9.75F, 2.4418F, 0.0F, N), PartPose.offsetAndRotation(6.3F, -47.025F, -0.575F, -0.8288F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r664", CubeListBuilder.create()
            .texOffs(0, 241).addBox(-4.875F, -1.2209F, 0.0F, 9.75F, 2.4418F, 0.0F, N), PartPose.offsetAndRotation(18.1F, -47.025F, -0.575F, -0.8288F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r665", CubeListBuilder.create()
            .texOffs(322, 198).addBox(-4.875F, -1.525F, 0.0F, 9.75F, 3.05F, 0.0F, N), PartPose.offsetAndRotation(8.7F, -48.125F, -0.575F, -1.3895F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r666", CubeListBuilder.create()
            .texOffs(342, 198).addBox(-4.875F, -1.525F, 0.0F, 9.75F, 3.05F, 0.0F, N), PartPose.offsetAndRotation(15.7F, -48.125F, -0.575F, -1.7521F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r667", CubeListBuilder.create()
            .texOffs(362, 198).addBox(-4.875F, -2.0F, 0.0F, 9.75F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(12.2F, -48.4F, -0.575F, -1.5708F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r668", CubeListBuilder.create()
            .texOffs(220, 198).addBox(-6.8F, -1.7029F, 0.0F, 13.6F, 3.4059F, 0.0F, N), PartPose.offsetAndRotation(12.2F, -47.3F, -16.5F, -0.8685F, 0.0F, 0.0F));
        body.addOrReplaceChild("r669", CubeListBuilder.create()
            .texOffs(504, 271).addBox(-1.8207F, -0.5933F, 0.0F, 3.5669F, 1.7799F, 0.0F, N), PartPose.offsetAndRotation(18.4F, -46.75F, -16.0667F, 1.5708F, -0.8168F, -2.3996F));
        body.addOrReplaceChild("r670", CubeListBuilder.create()
            .texOffs(456, 271).addBox(-2.8459F, -1.004F, 0.0F, 5.8856F, 1.506F, 0.0F, N), PartPose.offsetAndRotation(16.8F, -47.4833F, -16.0667F, -1.0495F, 0.4576F, 0.4298F));
        body.addOrReplaceChild("r671", CubeListBuilder.create()
            .texOffs(340, 273).addBox(-1.7462F, -0.5933F, 0.0F, 3.5669F, 1.7799F, 0.0F, N), PartPose.offsetAndRotation(6.0F, -46.75F, -16.0667F, 1.5708F, 0.8168F, 2.3996F));
        body.addOrReplaceChild("r672", CubeListBuilder.create()
            .texOffs(468, 271).addBox(-3.0396F, -1.004F, 0.0F, 5.8856F, 1.506F, 0.0F, N), PartPose.offsetAndRotation(7.6F, -47.4833F, -16.0667F, -1.0495F, -0.4576F, -0.4298F));
        body.addOrReplaceChild("r673", CubeListBuilder.create()
            .texOffs(248, 198).addBox(-6.8F, -1.7029F, 0.0F, 13.6F, 3.4059F, 0.0F, N), PartPose.offsetAndRotation(12.2F, -47.3F, 5.6F, 2.2731F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r674", CubeListBuilder.create()
            .texOffs(348, 273).addBox(-1.7462F, -0.5933F, 0.0F, 3.5669F, 1.7799F, 0.0F, N), PartPose.offsetAndRotation(18.4F, -46.75F, 5.1667F, -1.5708F, -0.8168F, 0.7419F));
        body.addOrReplaceChild("r675", CubeListBuilder.create()
            .texOffs(480, 271).addBox(-3.0396F, -1.004F, 0.0F, 5.8856F, 1.506F, 0.0F, N), PartPose.offsetAndRotation(16.8F, -47.4833F, 5.1667F, 2.0921F, 0.4576F, -2.7118F));
        body.addOrReplaceChild("r676", CubeListBuilder.create()
            .texOffs(356, 273).addBox(-1.8207F, -0.5933F, 0.0F, 3.5669F, 1.7799F, 0.0F, N), PartPose.offsetAndRotation(6.0F, -46.75F, 5.1667F, -1.5708F, 0.8168F, -0.7419F));
        body.addOrReplaceChild("r677", CubeListBuilder.create()
            .texOffs(492, 271).addBox(-2.8459F, -1.004F, 0.0F, 5.8856F, 1.506F, 0.0F, N), PartPose.offsetAndRotation(7.6F, -47.4833F, 5.1667F, 2.0921F, -0.4576F, 2.7118F));
        body.addOrReplaceChild("r678", CubeListBuilder.create()
            .texOffs(284, 38).addBox(-9.2857F, -8.1429F, 0.0F, 21.4F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(5.4F, -24.8571F, -14.1143F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r679", CubeListBuilder.create()
            .texOffs(327, 38).addBox(-12.1143F, -8.1429F, 0.0F, 21.4F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(4.5F, -24.8571F, -14.1143F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r680", CubeListBuilder.create()
            .texOffs(186, 40).addBox(-12.1143F, -8.1429F, 0.0F, 21.4F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-5.4F, -24.8571F, -14.1143F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r681", CubeListBuilder.create()
            .texOffs(229, 40).addBox(-9.2857F, -8.1429F, 0.0F, 21.4F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-4.5F, -24.8571F, -14.1143F, 0.0F, -1.5708F, 0.0F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(0, 274).addBox(-18.6F, -36.0F, 8.6F, 37.2F, 1.0F, 0.0F, N)
            .texOffs(444, 273).addBox(-16.2F, -36.4F, 8.6F, 32.4F, 0.4F, 0.0F, N)
            .texOffs(352, 255).addBox(-20.2F, -14.8F, 22.6F, 40.4F, 1.2F, 0.0F, N)
            .texOffs(75, 274).addBox(-18.6F, -34.6F, 22.6F, 37.2F, 0.8F, 0.0F, N), PartPose.ZERO);
        body_detail.addOrReplaceChild("r682", CubeListBuilder.create()
            .texOffs(120, 272).addBox(-2.7033F, -0.7016F, 0.0F, 5.4066F, 1.4032F, 0.0F, N), PartPose.offsetAndRotation(-15.0F, -15.0F, 31.4F, -2.9107F, 0.4375F, 2.9534F));
        body_detail.addOrReplaceChild("r683", CubeListBuilder.create()
            .texOffs(131, 272).addBox(-2.7033F, -0.7016F, 0.0F, 5.4066F, 1.4032F, 0.0F, N), PartPose.offsetAndRotation(15.0F, -15.0F, 31.4F, -2.9107F, -0.4375F, -2.9534F));
        body_detail.addOrReplaceChild("r684", CubeListBuilder.create()
            .texOffs(115, 262).addBox(-13.4F, -0.6F, 0.0F, 26.8F, 1.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -15.4F, 32.4F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r685", CubeListBuilder.create()
            .texOffs(49, 275).addBox(-11.8F, -0.4F, 0.0F, 23.6F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -32.8F, 32.4F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r686", CubeListBuilder.create()
            .texOffs(300, 271).addBox(-3.0084F, -0.5F, -0.5F, 6.0169F, 1.0F, 1.0F, NSWDU), PartPose.offsetAndRotation(19.15F, -20.0F, -18.425F, -1.5708F, -0.0749F, 1.5708F));
        body_detail.addOrReplaceChild("r687", CubeListBuilder.create()
            .texOffs(315, 271).addBox(-3.0084F, -0.5F, -0.5F, 6.0169F, 1.0F, 1.0F, NDU), PartPose.offsetAndRotation(5.25F, -20.0F, -18.425F, -1.5708F, -0.0749F, 1.5708F));
        body_detail.addOrReplaceChild("r688", CubeListBuilder.create()
            .texOffs(144, 264).addBox(-11.6182F, -0.3F, -0.3F, 23.2364F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(19.07F, -34.6F, -18.4F, -1.5708F, 0.0517F, 1.5492F));
        body_detail.addOrReplaceChild("r689", CubeListBuilder.create()
            .texOffs(192, 264).addBox(-11.6182F, -0.3F, -0.3F, 23.2364F, 0.6F, 0.6F, NSWEU), PartPose.offsetAndRotation(5.33F, -34.6F, -18.4F, -1.5708F, 0.0517F, 1.5923F));
        body_detail.addOrReplaceChild("r690", CubeListBuilder.create()
            .texOffs(240, 265).addBox(-11.6054F, -0.3F, -0.3F, 23.2108F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(19.07F, -34.6F, 7.15F, -1.5708F, -0.0215F, 1.5492F));
        body_detail.addOrReplaceChild("r691", CubeListBuilder.create()
            .texOffs(288, 265).addBox(-11.6054F, -0.3F, -0.3F, 23.2108F, 0.6F, 0.6F, NSWDU), PartPose.offsetAndRotation(5.33F, -34.6F, 7.15F, -1.5708F, -0.0215F, 1.5923F));
        body_detail.addOrReplaceChild("r692", CubeListBuilder.create()
            .texOffs(455, 275).addBox(-6.5069F, -0.45F, 0.0F, 13.0138F, 0.9F, 0.0F, N), PartPose.offsetAndRotation(4.95F, -28.5F, -18.7F, 0.0F, -0.8071F, -1.5708F));
        body_detail.addOrReplaceChild("r693", CubeListBuilder.create()
            .texOffs(128, 276).addBox(-2.0F, -0.45F, 0.0F, 4.0F, 0.9F, 0.0F, N), PartPose.offsetAndRotation(4.95F, -22.0F, -23.4F, 0.0F, 0.0F, -1.5708F));
        body_detail.addOrReplaceChild("r694", CubeListBuilder.create()
            .texOffs(136, 276).addBox(-2.0F, -0.45F, 0.0F, 4.0F, 0.9F, 0.0F, N), PartPose.offsetAndRotation(4.95F, -33.0F, -12.0F, -1.5708F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r695", CubeListBuilder.create()
            .texOffs(482, 275).addBox(-6.5069F, -0.45F, 0.0F, 13.0138F, 0.9F, 0.0F, N), PartPose.offsetAndRotation(-4.95F, -28.5F, -18.7F, 0.0F, -0.8071F, -1.5708F));
        body_detail.addOrReplaceChild("r696", CubeListBuilder.create()
            .texOffs(144, 276).addBox(-2.0F, -0.45F, 0.0F, 4.0F, 0.9F, 0.0F, N), PartPose.offsetAndRotation(-4.95F, -22.0F, -23.4F, 0.0F, 0.0F, -1.5708F));
        body_detail.addOrReplaceChild("r697", CubeListBuilder.create()
            .texOffs(152, 276).addBox(-2.0F, -0.45F, 0.0F, 4.0F, 0.9F, 0.0F, N), PartPose.offsetAndRotation(-4.95F, -33.0F, -12.0F, -1.5708F, 1.5708F, 0.0F));
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create()
            .texOffs(252, 252).addBox(-15.7F, -35.1F, -6.0F, 3.4F, 1.8F, 0.6F, NWEDU)
            .texOffs(260, 252).addBox(15.6F, -50.3F, -19.45F, 3.0F, 2.2F, 0.7F, NWEDU)
            .texOffs(268, 252).addBox(15.6F, -50.3F, 7.35F, 3.0F, 2.2F, 0.7F, SWEDU)
            .texOffs(276, 252).addBox(5.8F, -50.3F, -19.45F, 3.0F, 2.2F, 0.7F, NWEDU)
            .texOffs(284, 252).addBox(5.8F, -50.3F, 7.35F, 3.0F, 2.2F, 0.7F, SWEDU), PartPose.offset(0.0F, 24.0F, 0.0F));
        lights.addOrReplaceChild("r698", CubeListBuilder.create()
            .texOffs(201, 218).addBox(4.1F, -35.3F, -6.4F, 3.8F, 3.0F, 0.4F, SWEDU), PartPose.offsetAndRotation(6.96F, -2.0736F, 8.1858F, 0.2094F, 0.4887F, 0.0F));
        lights.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(123, 250).addBox(9.4F, -21.6F, 32.3F, 3.6F, 1.35F, 0.9F, SWEDU)
            .texOffs(143, 250).addBox(-13.0F, -21.6F, 32.3F, 3.6F, 1.35F, 0.9F, SWEDU), PartPose.ZERO);
    }

    private static void signalL(PartDefinition root) {
        root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(11, 250).addBox(9.27F, -20.18F, 32.17F, 3.86F, 1.71F, 1.16F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void signalR(PartDefinition root) {
        root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(22, 250).addBox(-13.13F, -20.18F, 32.17F, 3.86F, 1.71F, 1.16F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void beaconA(PartDefinition root) {
        PartDefinition beacon_a = root.addOrReplaceChild("beacon_a", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        beacon_a.addOrReplaceChild("r699", CubeListBuilder.create()
            .texOffs(292, 252).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(16.5F, -50.45F, 2.4F, -1.1781F, 0.0F, 1.5708F));
        beacon_a.addOrReplaceChild("r700", CubeListBuilder.create()
            .texOffs(300, 252).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(16.5F, -50.45F, 2.4F, -0.3927F, 0.0F, 1.5708F));
        beacon_a.addOrReplaceChild("r701", CubeListBuilder.create()
            .texOffs(308, 252).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(16.5F, -50.45F, 2.4F, 0.3927F, 0.0F, 1.5708F));
        beacon_a.addOrReplaceChild("r702", CubeListBuilder.create()
            .texOffs(316, 252).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(16.5F, -50.45F, 2.4F, 1.1781F, 0.0F, 1.5708F));
        beacon_a.addOrReplaceChild("r703", CubeListBuilder.create()
            .texOffs(324, 252).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(16.5F, -50.45F, 2.4F, 1.9635F, 0.0F, 1.5708F));
        beacon_a.addOrReplaceChild("r704", CubeListBuilder.create()
            .texOffs(332, 252).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(16.5F, -50.45F, 2.4F, 2.7489F, 0.0F, 1.5708F));
        beacon_a.addOrReplaceChild("r705", CubeListBuilder.create()
            .texOffs(340, 252).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(16.5F, -50.45F, 2.4F, -2.7489F, 0.0F, 1.5708F));
        beacon_a.addOrReplaceChild("r706", CubeListBuilder.create()
            .texOffs(348, 252).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(16.5F, -50.45F, 2.4F, -1.9635F, 0.0F, 1.5708F));
        beacon_a.addOrReplaceChild("r707", CubeListBuilder.create()
            .texOffs(66, 253).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(16.5F, -49.1F, 2.4F, 1.5708F, 0.0F, 0.0F));
        beacon_a.addOrReplaceChild("r708", CubeListBuilder.create()
            .texOffs(72, 253).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(16.5F, -51.8F, 2.4F, -1.5708F, 0.0F, 0.0F));
    }

    private static void beaconB(PartDefinition root) {
        PartDefinition beacon_b = root.addOrReplaceChild("beacon_b", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        beacon_b.addOrReplaceChild("r709", CubeListBuilder.create()
            .texOffs(356, 252).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(7.9F, -50.45F, 2.4F, -1.1781F, 0.0F, 1.5708F));
        beacon_b.addOrReplaceChild("r710", CubeListBuilder.create()
            .texOffs(364, 252).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(7.9F, -50.45F, 2.4F, -0.3927F, 0.0F, 1.5708F));
        beacon_b.addOrReplaceChild("r711", CubeListBuilder.create()
            .texOffs(372, 252).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(7.9F, -50.45F, 2.4F, 0.3927F, 0.0F, 1.5708F));
        beacon_b.addOrReplaceChild("r712", CubeListBuilder.create()
            .texOffs(380, 252).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(7.9F, -50.45F, 2.4F, 1.1781F, 0.0F, 1.5708F));
        beacon_b.addOrReplaceChild("r713", CubeListBuilder.create()
            .texOffs(388, 252).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(7.9F, -50.45F, 2.4F, 1.9635F, 0.0F, 1.5708F));
        beacon_b.addOrReplaceChild("r714", CubeListBuilder.create()
            .texOffs(396, 252).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(7.9F, -50.45F, 2.4F, 2.7489F, 0.0F, 1.5708F));
        beacon_b.addOrReplaceChild("r715", CubeListBuilder.create()
            .texOffs(404, 252).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(7.9F, -50.45F, 2.4F, -2.7489F, 0.0F, 1.5708F));
        beacon_b.addOrReplaceChild("r716", CubeListBuilder.create()
            .texOffs(412, 252).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(7.9F, -50.45F, 2.4F, -1.9635F, 0.0F, 1.5708F));
        beacon_b.addOrReplaceChild("r717", CubeListBuilder.create()
            .texOffs(78, 253).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(7.9F, -49.1F, 2.4F, 1.5708F, 0.0F, 0.0F));
        beacon_b.addOrReplaceChild("r718", CubeListBuilder.create()
            .texOffs(84, 253).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(7.9F, -51.8F, 2.4F, -1.5708F, 0.0F, 0.0F));
    }

    private static void boom(PartDefinition root) {
        PartDefinition boom = root.addOrReplaceChild("boom", CubeListBuilder.create()
            .texOffs(393, 173).addBox(1.6F, -16.2F, -51.6F, 2.8F, 2.8F, 1.6F, CubeDeformation.NONE)
            .texOffs(126, 253).addBox(1.9F, -15.9F, -51.9F, 2.2F, 2.2F, 0.5F, NWEDU), PartPose.offsetAndRotation(0.0F, -5.0F, -12.0F, -0.6831F, 0.0F, 0.0F));
        boom.addOrReplaceChild("r719", CubeListBuilder.create()
            .texOffs(49, 151).addBox(-10.0F, -3.0F, 0.0F, 20.0F, 6.0F, 0.0F, N), PartPose.offsetAndRotation(4.05F, -6.0F, -23.0F, -1.5708F, -1.2043F, 1.5708F));
        boom.addOrReplaceChild("r720", CubeListBuilder.create()
            .texOffs(89, 151).addBox(-10.0F, -3.0F, 0.0F, 20.0F, 6.0F, 0.0F, N), PartPose.offsetAndRotation(-4.05F, -6.0F, -23.0F, -1.5708F, 1.2043F, -1.5708F));
        boom.addOrReplaceChild("r721", CubeListBuilder.create()
            .texOffs(102, 253).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(7.4F, 1.5F, -35.0F, 0.0F, -1.5708F, 0.0F));
        boom.addOrReplaceChild("r722", CubeListBuilder.create()
            .texOffs(108, 253).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-7.4F, 1.5F, -35.0F, 0.0F, 1.5708F, 0.0F));
        boom.addOrReplaceChild("r723", CubeListBuilder.create()
            .texOffs(114, 253).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(2.6F, -18.0F, -40.0F, 0.0F, -1.5708F, 0.0F));
        boom.addOrReplaceChild("r724", CubeListBuilder.create()
            .texOffs(120, 253).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-2.6F, -18.0F, -40.0F, 0.0F, 1.5708F, 0.0F));
        boom.addOrReplaceChild("r725", CubeListBuilder.create()
            .texOffs(20, 241).addBox(-4.4F, -1.5F, -0.4874F, 8.8F, 1.5F, 0.9748F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -78.0F, -2.8274F, 0.0F, 3.1416F));
        boom.addOrReplaceChild("r726", CubeListBuilder.create()
            .texOffs(40, 241).addBox(-4.4F, -1.5F, -0.4874F, 8.8F, 1.5F, 0.9748F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -78.0F, -2.1991F, 0.0F, 3.1416F));
        boom.addOrReplaceChild("r727", CubeListBuilder.create()
            .texOffs(60, 241).addBox(-4.4F, -1.5F, -0.4874F, 8.8F, 1.5F, 0.9748F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -78.0F, -1.5708F, 0.0F, 3.1416F));
        boom.addOrReplaceChild("r728", CubeListBuilder.create()
            .texOffs(80, 241).addBox(-4.4F, -1.5F, -0.4874F, 8.8F, 1.5F, 0.9748F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -78.0F, -0.9425F, 0.0F, 3.1416F));
        boom.addOrReplaceChild("r729", CubeListBuilder.create()
            .texOffs(100, 241).addBox(-4.4F, -1.5F, -0.4874F, 8.8F, 1.5F, 0.9748F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -78.0F, -0.3142F, 0.0F, 3.1416F));
        boom.addOrReplaceChild("r730", CubeListBuilder.create()
            .texOffs(120, 241).addBox(-4.4F, -1.5F, -0.4874F, 8.8F, 1.5F, 0.9748F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -78.0F, 0.3142F, 0.0F, -3.1416F));
        boom.addOrReplaceChild("r731", CubeListBuilder.create()
            .texOffs(140, 241).addBox(-4.4F, -1.5F, -0.4874F, 8.8F, 1.5F, 0.9748F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -78.0F, 0.9425F, 0.0F, -3.1416F));
        boom.addOrReplaceChild("r732", CubeListBuilder.create()
            .texOffs(160, 241).addBox(-4.4F, -1.5F, -0.4874F, 8.8F, 1.5F, 0.9748F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -78.0F, 1.5708F, 0.0F, -3.1416F));
        boom.addOrReplaceChild("r733", CubeListBuilder.create()
            .texOffs(180, 241).addBox(-4.4F, -1.5F, -0.4874F, 8.8F, 1.5F, 0.9748F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -78.0F, 2.1991F, 0.0F, -3.1416F));
        boom.addOrReplaceChild("r734", CubeListBuilder.create()
            .texOffs(200, 241).addBox(-4.4F, -1.5F, -0.4874F, 8.8F, 1.5F, 0.9748F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -78.0F, 2.8274F, 0.0F, -3.1416F));
        boom.addOrReplaceChild("r735", CubeListBuilder.create()
            .texOffs(44, 222).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(4.4F, 0.0F, -78.0F, 0.0F, -1.5708F, 0.0F));
        boom.addOrReplaceChild("r736", CubeListBuilder.create()
            .texOffs(51, 222).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(-4.4F, 0.0F, -78.0F, 0.0F, 1.5708F, 0.0F));
        PartDefinition boom_detail = boom.addOrReplaceChild("detail", CubeListBuilder.create(), PartPose.ZERO);
        boom_detail.addOrReplaceChild("r737", CubeListBuilder.create()
            .texOffs(320, 261).addBox(-14.6751F, -0.45F, -0.45F, 29.3503F, 0.9F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(2.6F, -12.2F, -20.0F, -1.5708F, -1.2663F, 1.5708F));
        boom_detail.addOrReplaceChild("r738", CubeListBuilder.create()
            .texOffs(272, 269).addBox(-6.0133F, -0.45F, -0.45F, 12.0266F, 0.9F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(2.6F, -16.2F, -40.0F, 1.5708F, -1.5042F, -1.5708F));
        boom_detail.addOrReplaceChild("r739", CubeListBuilder.create()
            .texOffs(134, 260).addBox(-14.9349F, -0.45F, -0.45F, 29.8697F, 0.9F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(2.3F, -10.6F, -60.0F, 1.5503F, -1.2151F, -1.5516F));
        boom_detail.addOrReplaceChild("r740", CubeListBuilder.create()
            .texOffs(381, 261).addBox(-14.6751F, -0.45F, -0.45F, 29.3503F, 0.9F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(-2.6F, -12.2F, -20.0F, -1.5708F, -1.2663F, 1.5708F));
        boom_detail.addOrReplaceChild("r741", CubeListBuilder.create()
            .texOffs(298, 269).addBox(-6.0133F, -0.45F, -0.45F, 12.0266F, 0.9F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(-2.6F, -16.2F, -40.0F, 1.5708F, -1.5042F, -1.5708F));
        boom_detail.addOrReplaceChild("r742", CubeListBuilder.create()
            .texOffs(196, 260).addBox(-14.9349F, -0.45F, -0.45F, 29.8697F, 0.9F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(-2.3F, -10.6F, -60.0F, 1.5913F, -1.2151F, -1.59F));
        boom_detail.addOrReplaceChild("r743", CubeListBuilder.create()
            .texOffs(234, 232).addBox(-7.4F, -1.3F, -0.4224F, 14.8F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, 1.5F, -35.0F, -2.8274F, 0.0F, 3.1416F));
        boom_detail.addOrReplaceChild("r744", CubeListBuilder.create()
            .texOffs(266, 234).addBox(-7.4F, -1.3F, -0.4224F, 14.8F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, 1.5F, -35.0F, -2.1991F, 0.0F, 3.1416F));
        boom_detail.addOrReplaceChild("r745", CubeListBuilder.create()
            .texOffs(298, 234).addBox(-7.4F, -1.3F, -0.4224F, 14.8F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, 1.5F, -35.0F, -1.5708F, 0.0F, 3.1416F));
        boom_detail.addOrReplaceChild("r746", CubeListBuilder.create()
            .texOffs(330, 234).addBox(-7.4F, -1.3F, -0.4224F, 14.8F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, 1.5F, -35.0F, -0.9425F, 0.0F, 3.1416F));
        boom_detail.addOrReplaceChild("r747", CubeListBuilder.create()
            .texOffs(362, 234).addBox(-7.4F, -1.3F, -0.4224F, 14.8F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, 1.5F, -35.0F, -0.3142F, 0.0F, 3.1416F));
        boom_detail.addOrReplaceChild("r748", CubeListBuilder.create()
            .texOffs(394, 234).addBox(-7.4F, -1.3F, -0.4224F, 14.8F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, 1.5F, -35.0F, 0.3142F, 0.0F, -3.1416F));
        boom_detail.addOrReplaceChild("r749", CubeListBuilder.create()
            .texOffs(426, 234).addBox(-7.4F, -1.3F, -0.4224F, 14.8F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, 1.5F, -35.0F, 0.9425F, 0.0F, -3.1416F));
        boom_detail.addOrReplaceChild("r750", CubeListBuilder.create()
            .texOffs(458, 234).addBox(-7.4F, -1.3F, -0.4224F, 14.8F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, 1.5F, -35.0F, 1.5708F, 0.0F, -3.1416F));
        boom_detail.addOrReplaceChild("r751", CubeListBuilder.create()
            .texOffs(0, 235).addBox(-7.4F, -1.3F, -0.4224F, 14.8F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, 1.5F, -35.0F, 2.1991F, 0.0F, -3.1416F));
        boom_detail.addOrReplaceChild("r752", CubeListBuilder.create()
            .texOffs(32, 235).addBox(-7.4F, -1.3F, -0.4224F, 14.8F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, 1.5F, -35.0F, 2.8274F, 0.0F, -3.1416F));
        boom_detail.addOrReplaceChild("r753", CubeListBuilder.create()
            .texOffs(337, 249).addBox(-2.6F, -1.3F, -0.4224F, 5.2F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, -18.0F, -40.0F, -2.8274F, 0.0F, 3.1416F));
        boom_detail.addOrReplaceChild("r754", CubeListBuilder.create()
            .texOffs(350, 249).addBox(-2.6F, -1.3F, -0.4224F, 5.2F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, -18.0F, -40.0F, -2.1991F, 0.0F, 3.1416F));
        boom_detail.addOrReplaceChild("r755", CubeListBuilder.create()
            .texOffs(363, 249).addBox(-2.6F, -1.3F, -0.4224F, 5.2F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, -18.0F, -40.0F, -1.5708F, 0.0F, 3.1416F));
        boom_detail.addOrReplaceChild("r756", CubeListBuilder.create()
            .texOffs(376, 249).addBox(-2.6F, -1.3F, -0.4224F, 5.2F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, -18.0F, -40.0F, -0.9425F, 0.0F, 3.1416F));
        boom_detail.addOrReplaceChild("r757", CubeListBuilder.create()
            .texOffs(389, 249).addBox(-2.6F, -1.3F, -0.4224F, 5.2F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, -18.0F, -40.0F, -0.3142F, 0.0F, 3.1416F));
        boom_detail.addOrReplaceChild("r758", CubeListBuilder.create()
            .texOffs(402, 249).addBox(-2.6F, -1.3F, -0.4224F, 5.2F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, -18.0F, -40.0F, 0.3142F, 0.0F, -3.1416F));
        boom_detail.addOrReplaceChild("r759", CubeListBuilder.create()
            .texOffs(415, 249).addBox(-2.6F, -1.3F, -0.4224F, 5.2F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, -18.0F, -40.0F, 0.9425F, 0.0F, -3.1416F));
        boom_detail.addOrReplaceChild("r760", CubeListBuilder.create()
            .texOffs(428, 249).addBox(-2.6F, -1.3F, -0.4224F, 5.2F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, -18.0F, -40.0F, 1.5708F, 0.0F, -3.1416F));
        boom_detail.addOrReplaceChild("r761", CubeListBuilder.create()
            .texOffs(441, 249).addBox(-2.6F, -1.3F, -0.4224F, 5.2F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, -18.0F, -40.0F, 2.1991F, 0.0F, -3.1416F));
        boom_detail.addOrReplaceChild("r762", CubeListBuilder.create()
            .texOffs(454, 249).addBox(-2.6F, -1.3F, -0.4224F, 5.2F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, -18.0F, -40.0F, 2.8274F, 0.0F, -3.1416F));
    }

    private static void boomPaint(PartDefinition root) {
        PartDefinition boom_paint = root.addOrReplaceChild("boom_paint", CubeListBuilder.create()
            .texOffs(326, 144).addBox(-3.0F, -3.3F, -75.0F, 6.0F, 6.7F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -5.0F, -12.0F, -0.6831F, 0.0F, 0.0F));
        boom_paint.addOrReplaceChild("r763", CubeListBuilder.create()
            .texOffs(110, 84).addBox(-10.4872F, -3.9458F, 0.0F, 20.1863F, 10.0524F, 0.0F, N), PartPose.offsetAndRotation(4.1F, -1.6F, -5.5F, -1.5365F, -1.2209F, 1.5385F));
        boom_paint.addOrReplaceChild("r764", CubeListBuilder.create()
            .texOffs(151, 84).addBox(-9.6992F, -3.9458F, 0.0F, 20.1863F, 10.0524F, 0.0F, N), PartPose.offsetAndRotation(-4.1F, -1.6F, -5.5F, -1.5365F, 1.2209F, -1.5385F));
        boom_paint.addOrReplaceChild("r765", CubeListBuilder.create()
            .texOffs(40, 123).addBox(-9.0858F, -3.5998F, 0.0F, 18.1694F, 6.9996F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -6.5F, -5.5F, -3.1113F, 1.2209F, -1.5385F));
        boom_paint.addOrReplaceChild("r766", CubeListBuilder.create()
            .texOffs(120, 105).addBox(-8.5862F, -4.0997F, 0.0F, 17.17F, 8.3994F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 2.6F, -5.5F, 0.1238F, 1.4762F, -1.4464F));
        boom_paint.addOrReplaceChild("r767", CubeListBuilder.create()
            .texOffs(212, 70).addBox(-11.7696F, -5.7215F, 0.0F, 23.1478F, 12.6827F, 0.0F, N), PartPose.offsetAndRotation(3.9F, -5.9F, -23.5F, -1.5359F, -1.2648F, 1.5375F));
        boom_paint.addOrReplaceChild("r768", CubeListBuilder.create()
            .texOffs(67, 71).addBox(-11.3782F, -5.7215F, 0.0F, 23.1478F, 12.6827F, 0.0F, N), PartPose.offsetAndRotation(-3.9F, -5.9F, -23.5F, -1.5359F, 1.2648F, -1.5375F));
        boom_paint.addOrReplaceChild("r769", CubeListBuilder.create()
            .texOffs(0, 123).addBox(-9.9951F, -3.3998F, 0.0F, 19.9881F, 6.5997F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -12.6F, -23.5F, -3.1098F, 1.2648F, -1.5375F));
        boom_paint.addOrReplaceChild("r770", CubeListBuilder.create()
            .texOffs(298, 114).addBox(-9.6918F, -3.8998F, 0.0F, 19.3816F, 7.9996F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 0.1F, -23.5F, 0.0578F, 1.3934F, -1.512F));
        boom_paint.addOrReplaceChild("r771", CubeListBuilder.create()
            .texOffs(58, 95).addBox(-6.5F, -5.0F, 0.0F, 13.5F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(3.8F, -8.6F, -38.0F, -1.5708F, 0.0F, 1.5708F));
        boom_paint.addOrReplaceChild("r772", CubeListBuilder.create()
            .texOffs(85, 95).addBox(-6.5F, -5.0F, 0.0F, 13.5F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-3.8F, -8.6F, -38.0F, 1.5708F, 0.0F, 1.5708F));
        boom_paint.addOrReplaceChild("r773", CubeListBuilder.create()
            .texOffs(220, 130).addBox(-5.001F, -3.1F, 0.0F, 10.002F, 6.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -15.7F, -38.0F, -3.1416F, -1.5508F, 1.5708F));
        boom_paint.addOrReplaceChild("r774", CubeListBuilder.create()
            .texOffs(352, 122).addBox(-5.0359F, -3.8F, 0.0F, 10.0717F, 7.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -2.2F, -38.0F, 0.0F, -1.4514F, 1.5708F));
        boom_paint.addOrReplaceChild("r775", CubeListBuilder.create()
            .texOffs(399, 82).addBox(-10.1803F, -4.8854F, 0.0F, 21.0114F, 11.5559F, 0.0F, N), PartPose.offsetAndRotation(3.6F, -6.8F, -51.5F, 1.5022F, -1.2204F, -1.5064F));
        boom_paint.addOrReplaceChild("r776", CubeListBuilder.create()
            .texOffs(208, 83).addBox(-10.8311F, -4.8854F, 0.0F, 21.0114F, 11.5559F, 0.0F, N), PartPose.offsetAndRotation(-3.6F, -6.8F, -51.5F, 1.5022F, 1.2204F, 1.5064F));
        boom_paint.addOrReplaceChild("r777", CubeListBuilder.create()
            .texOffs(77, 123).addBox(-9.114F, -3.2992F, 0.0F, 18.2191F, 6.1985F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -12.7F, -51.5F, -0.0605F, 1.2204F, 1.5064F));
        boom_paint.addOrReplaceChild("r778", CubeListBuilder.create()
            .texOffs(0, 115).addBox(-8.6705F, -3.599F, 0.0F, 17.3316F, 7.5979F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -1.6F, -51.5F, 2.9781F, 1.4286F, 1.4056F));
        boom_paint.addOrReplaceChild("r779", CubeListBuilder.create()
            .texOffs(337, 114).addBox(-9.0221F, -3.5602F, 0.0F, 18.3589F, 7.9635F, 0.0F, N), PartPose.offsetAndRotation(3.2F, -2.3F, -67.5F, 1.4947F, -1.2127F, -1.4995F));
        boom_paint.addOrReplaceChild("r780", CubeListBuilder.create()
            .texOffs(374, 114).addBox(-9.3368F, -3.5602F, 0.0F, 18.3589F, 7.9635F, 0.0F, N), PartPose.offsetAndRotation(-3.2F, -2.3F, -67.5F, 1.4947F, 1.2127F, 1.4995F));
        boom_paint.addOrReplaceChild("r781", CubeListBuilder.create()
            .texOffs(202, 151).addBox(-8.0706F, -2.8991F, 0.0F, 16.1311F, 5.3983F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -6.8F, -67.5F, -0.0668F, 1.2127F, 1.4995F));
        boom_paint.addOrReplaceChild("r782", CubeListBuilder.create()
            .texOffs(66, 130).addBox(-7.8222F, -3.1989F, 0.0F, 15.6341F, 6.7977F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 1.5F, -67.5F, 3.0399F, 1.3214F, 1.4659F));
        boom_paint.addOrReplaceChild("r783", CubeListBuilder.create()
            .texOffs(234, 144).addBox(-4.2F, -3.05F, 0.0F, 8.4F, 6.1F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 0.35F, 3.0F, -3.1416F, 0.0F, -3.1416F));
        boom_paint.addOrReplaceChild("r784", CubeListBuilder.create()
            .texOffs(423, 156).addBox(-4.3F, -3.9F, -1.045F, 8.6F, 3.9F, 2.09F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.8798F, 0.0F, 3.1416F));
        boom_paint.addOrReplaceChild("r785", CubeListBuilder.create()
            .texOffs(445, 156).addBox(-4.3F, -3.9F, -1.045F, 8.6F, 3.9F, 2.09F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.3562F, 0.0F, 3.1416F));
        boom_paint.addOrReplaceChild("r786", CubeListBuilder.create()
            .texOffs(467, 156).addBox(-4.3F, -3.9F, -1.045F, 8.6F, 3.9F, 2.09F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.8326F, 0.0F, 3.1416F));
        boom_paint.addOrReplaceChild("r787", CubeListBuilder.create()
            .texOffs(489, 156).addBox(-4.3F, -3.9F, -1.045F, 8.6F, 3.9F, 2.09F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.309F, 0.0F, 3.1416F));
        boom_paint.addOrReplaceChild("r788", CubeListBuilder.create()
            .texOffs(0, 157).addBox(-4.3F, -3.9F, -1.045F, 8.6F, 3.9F, 2.09F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.7854F, 0.0F, 3.1416F));
        boom_paint.addOrReplaceChild("r789", CubeListBuilder.create()
            .texOffs(22, 157).addBox(-4.3F, -3.9F, -1.045F, 8.6F, 3.9F, 2.09F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.2618F, 0.0F, 3.1416F));
        boom_paint.addOrReplaceChild("r790", CubeListBuilder.create()
            .texOffs(44, 157).addBox(-4.3F, -3.9F, -1.045F, 8.6F, 3.9F, 2.09F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.2618F, 0.0F, -3.1416F));
        boom_paint.addOrReplaceChild("r791", CubeListBuilder.create()
            .texOffs(66, 157).addBox(-4.3F, -3.9F, -1.045F, 8.6F, 3.9F, 2.09F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, -3.1416F));
        boom_paint.addOrReplaceChild("r792", CubeListBuilder.create()
            .texOffs(88, 157).addBox(-4.3F, -3.9F, -1.045F, 8.6F, 3.9F, 2.09F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.309F, 0.0F, -3.1416F));
        boom_paint.addOrReplaceChild("r793", CubeListBuilder.create()
            .texOffs(110, 157).addBox(-4.3F, -3.9F, -1.045F, 8.6F, 3.9F, 2.09F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.8326F, 0.0F, -3.1416F));
        boom_paint.addOrReplaceChild("r794", CubeListBuilder.create()
            .texOffs(132, 157).addBox(-4.3F, -3.9F, -1.045F, 8.6F, 3.9F, 2.09F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.3562F, 0.0F, -3.1416F));
        boom_paint.addOrReplaceChild("r795", CubeListBuilder.create()
            .texOffs(154, 157).addBox(-4.3F, -3.9F, -1.045F, 8.6F, 3.9F, 2.09F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.8798F, 0.0F, -3.1416F));
        boom_paint.addOrReplaceChild("r796", CubeListBuilder.create()
            .texOffs(264, 114).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(4.3F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        boom_paint.addOrReplaceChild("r797", CubeListBuilder.create()
            .texOffs(281, 114).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(-4.3F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        boom_paint.addOrReplaceChild("r798", CubeListBuilder.create()
            .texOffs(211, 157).addBox(-2.2F, -3.4F, -0.911F, 4.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -78.0F, -2.8798F, 0.0F, 3.1416F));
        boom_paint.addOrReplaceChild("r799", CubeListBuilder.create()
            .texOffs(224, 157).addBox(-2.2F, -3.4F, -0.911F, 4.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -78.0F, -2.3562F, 0.0F, 3.1416F));
        boom_paint.addOrReplaceChild("r800", CubeListBuilder.create()
            .texOffs(263, 157).addBox(-2.2F, -3.4F, -0.911F, 4.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -78.0F, -0.7854F, 0.0F, 3.1416F));
        boom_paint.addOrReplaceChild("r801", CubeListBuilder.create()
            .texOffs(276, 157).addBox(-2.2F, -3.4F, -0.911F, 4.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -78.0F, -0.2618F, 0.0F, 3.1416F));
        boom_paint.addOrReplaceChild("r802", CubeListBuilder.create()
            .texOffs(289, 157).addBox(-2.2F, -3.4F, -0.911F, 4.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -78.0F, 0.2618F, 0.0F, -3.1416F));
        boom_paint.addOrReplaceChild("r803", CubeListBuilder.create()
            .texOffs(302, 157).addBox(-2.2F, -3.4F, -0.911F, 4.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -78.0F, 0.7854F, 0.0F, -3.1416F));
        boom_paint.addOrReplaceChild("r804", CubeListBuilder.create()
            .texOffs(315, 157).addBox(-2.2F, -3.4F, -0.911F, 4.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -78.0F, 1.309F, 0.0F, -3.1416F));
        boom_paint.addOrReplaceChild("r805", CubeListBuilder.create()
            .texOffs(328, 157).addBox(-2.2F, -3.4F, -0.911F, 4.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -78.0F, 1.8326F, 0.0F, -3.1416F));
        boom_paint.addOrReplaceChild("r806", CubeListBuilder.create()
            .texOffs(341, 162).addBox(-2.2F, -3.4F, -0.911F, 4.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -78.0F, 2.3562F, 0.0F, -3.1416F));
        boom_paint.addOrReplaceChild("r807", CubeListBuilder.create()
            .texOffs(354, 162).addBox(-2.2F, -3.4F, -0.911F, 4.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -78.0F, 2.8798F, 0.0F, -3.1416F));
        boom_paint.addOrReplaceChild("r808", CubeListBuilder.create()
            .texOffs(496, 114).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(2.2F, 0.0F, -78.0F, 0.0F, -1.5708F, 0.0F));
        boom_paint.addOrReplaceChild("r809", CubeListBuilder.create()
            .texOffs(101, 115).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(-2.2F, 0.0F, -78.0F, 0.0F, 1.5708F, 0.0F));
        boom_paint.addOrReplaceChild("r810", CubeListBuilder.create()
            .texOffs(207, 105).addBox(-5.51F, -3.6444F, 0.0F, 12.3433F, 8.2F, 0.0F, N), PartPose.offsetAndRotation(3.6F, -0.56F, -75.88F, 1.5708F, -1.3521F, -1.5708F));
        boom_paint.addOrReplaceChild("r811", CubeListBuilder.create()
            .texOffs(314, 105).addBox(-5.51F, -3.6444F, 0.0F, 12.3433F, 8.2F, 0.0F, N), PartPose.offsetAndRotation(2.4F, -0.56F, -75.88F, 1.5708F, -1.3521F, -1.5708F));
        boom_paint.addOrReplaceChild("r812", CubeListBuilder.create()
            .texOffs(373, 156).addBox(-6.1348F, -2.6667F, 0.0F, 12.015F, 5.2135F, 0.0F, N), PartPose.offsetAndRotation(1.9F, -17.05F, -40.0F, 1.5708F, -1.5208F, -1.5708F));
        boom_paint.addOrReplaceChild("r813", CubeListBuilder.create()
            .texOffs(251, 144).addBox(-4.1673F, -3.232F, 0.0F, 7.6236F, 6.6215F, 0.0F, N), PartPose.offsetAndRotation(4.0F, -0.05F, -35.1F, -1.5708F, -1.492F, 1.5708F));
        boom_paint.addOrReplaceChild("r814", CubeListBuilder.create()
            .texOffs(339, 105).addBox(-6.8333F, -3.6444F, 0.0F, 12.3433F, 8.2F, 0.0F, N), PartPose.offsetAndRotation(-3.6F, -0.56F, -75.88F, 1.5708F, 1.3521F, 1.5708F));
        boom_paint.addOrReplaceChild("r815", CubeListBuilder.create()
            .texOffs(364, 105).addBox(-6.8333F, -3.6444F, 0.0F, 12.3433F, 8.2F, 0.0F, N), PartPose.offsetAndRotation(-2.4F, -0.56F, -75.88F, 1.5708F, 1.3521F, 1.5708F));
        boom_paint.addOrReplaceChild("r816", CubeListBuilder.create()
            .texOffs(398, 156).addBox(-5.8802F, -2.6667F, 0.0F, 12.015F, 5.2135F, 0.0F, N), PartPose.offsetAndRotation(-1.9F, -17.05F, -40.0F, 1.5708F, 1.5208F, 1.5708F));
        boom_paint.addOrReplaceChild("r817", CubeListBuilder.create()
            .texOffs(267, 144).addBox(-3.4564F, -3.232F, 0.0F, 7.6236F, 6.6215F, 0.0F, N), PartPose.offsetAndRotation(-4.0F, -0.05F, -35.1F, -1.5708F, 1.492F, -1.5708F));
        PartDefinition boom_paint_detail = boom_paint.addOrReplaceChild("detail", CubeListBuilder.create(), PartPose.ZERO);
        boom_paint_detail.addOrReplaceChild("r818", CubeListBuilder.create()
            .texOffs(179, 275).addBox(-9.172F, -0.4792F, 0.0F, 18.344F, 0.9585F, 0.0F, N), PartPose.offsetAndRotation(3.75F, -6.15F, -5.5F, -2.3552F, -1.2209F, 1.5385F));
        boom_paint_detail.addOrReplaceChild("r819", CubeListBuilder.create()
            .texOffs(216, 275).addBox(-9.172F, -0.4792F, 0.0F, 18.344F, 0.9585F, 0.0F, N), PartPose.offsetAndRotation(-3.75F, -6.15F, -5.5F, -2.3552F, 1.2209F, -1.5385F));
        boom_paint_detail.addOrReplaceChild("r820", CubeListBuilder.create()
            .texOffs(97, 275).addBox(-10.0718F, -0.4828F, 0.0F, 20.1437F, 0.9657F, 0.0F, N), PartPose.offsetAndRotation(3.55F, -12.25F, -23.5F, -2.3466F, -1.2648F, 1.5375F));
        boom_paint_detail.addOrReplaceChild("r821", CubeListBuilder.create()
            .texOffs(138, 275).addBox(-10.0718F, -0.4828F, 0.0F, 20.1437F, 0.9657F, 0.0F, N), PartPose.offsetAndRotation(-3.55F, -12.25F, -23.5F, -2.3466F, 1.2648F, -1.5375F));
        boom_paint_detail.addOrReplaceChild("r822", CubeListBuilder.create()
            .texOffs(0, 276).addBox(-5.008F, -0.4949F, 0.0F, 10.016F, 0.9899F, 0.0F, N), PartPose.offsetAndRotation(3.45F, -15.35F, -38.0F, -2.3563F, -1.5508F, 1.5708F));
        boom_paint_detail.addOrReplaceChild("r823", CubeListBuilder.create()
            .texOffs(21, 276).addBox(-5.008F, -0.4949F, 0.0F, 10.016F, 0.9899F, 0.0F, N), PartPose.offsetAndRotation(-3.45F, -15.35F, -38.0F, -2.3563F, 1.5508F, -1.5708F));
        boom_paint_detail.addOrReplaceChild("r824", CubeListBuilder.create()
            .texOffs(253, 275).addBox(-9.162F, -0.4821F, 0.0F, 18.324F, 0.9642F, 0.0F, N), PartPose.offsetAndRotation(3.25F, -12.35F, -51.5F, 0.69F, -1.2204F, -1.5064F));
        boom_paint_detail.addOrReplaceChild("r825", CubeListBuilder.create()
            .texOffs(290, 275).addBox(-9.162F, -0.4821F, 0.0F, 18.324F, 0.9642F, 0.0F, N), PartPose.offsetAndRotation(-3.25F, -12.35F, -51.5F, 0.69F, 1.2204F, 1.5064F));
        boom_paint_detail.addOrReplaceChild("r826", CubeListBuilder.create()
            .texOffs(327, 275).addBox(-8.1218F, -0.4818F, 0.0F, 16.2435F, 0.9635F, 0.0F, N), PartPose.offsetAndRotation(2.85F, -6.45F, -67.5F, 0.6818F, -1.2127F, -1.4995F));
        boom_paint_detail.addOrReplaceChild("r827", CubeListBuilder.create()
            .texOffs(360, 275).addBox(-8.1218F, -0.4818F, 0.0F, 16.2435F, 0.9635F, 0.0F, N), PartPose.offsetAndRotation(-2.85F, -6.45F, -67.5F, 0.6818F, 1.2127F, 1.4995F));
    }

    private static void stick(PartDefinition root) {
        PartDefinition stick = root.addOrReplaceChild("stick", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -54.2366F, -72.4959F, 1.3502F, 0.0F, 0.0F));
        stick.addOrReplaceChild("r828", CubeListBuilder.create()
            .texOffs(132, 253).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(3.0F, -4.5F, 9.0F, 0.0F, -1.5708F, 0.0F));
        stick.addOrReplaceChild("r829", CubeListBuilder.create()
            .texOffs(138, 253).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-3.0F, -4.5F, 9.0F, 0.0F, 1.5708F, 0.0F));
        stick.addOrReplaceChild("r830", CubeListBuilder.create()
            .texOffs(266, 255).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(2.4F, -7.5F, -6.0F, 0.0F, -1.5708F, 0.0F));
        stick.addOrReplaceChild("r831", CubeListBuilder.create()
            .texOffs(271, 255).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-2.4F, -7.5F, -6.0F, 0.0F, 1.5708F, 0.0F));
        stick.addOrReplaceChild("r832", CubeListBuilder.create()
            .texOffs(144, 253).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(4.4F, 0.0F, -48.0F, 0.0F, -1.5708F, 0.0F));
        stick.addOrReplaceChild("r833", CubeListBuilder.create()
            .texOffs(150, 253).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-4.4F, 0.0F, -48.0F, 0.0F, 1.5708F, 0.0F));
        PartDefinition stick_detail = stick.addOrReplaceChild("detail", CubeListBuilder.create(), PartPose.ZERO);
        stick_detail.addOrReplaceChild("r834", CubeListBuilder.create()
            .texOffs(442, 261).addBox(-14.0357F, -0.4F, -0.4F, 28.0713F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(1.6F, -6.4F, -16.0F, 1.5708F, -1.4995F, -1.5708F));
        stick_detail.addOrReplaceChild("r835", CubeListBuilder.create()
            .texOffs(0, 262).addBox(-14.0357F, -0.4F, -0.4F, 28.0713F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(-1.6F, -6.4F, -16.0F, 1.5708F, -1.4995F, -1.5708F));
        stick_detail.addOrReplaceChild("r836", CubeListBuilder.create()
            .texOffs(197, 249).addBox(-3.0F, -1.3F, -0.4224F, 6.0F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, -4.5F, 9.0F, -2.8274F, 0.0F, 3.1416F));
        stick_detail.addOrReplaceChild("r837", CubeListBuilder.create()
            .texOffs(211, 249).addBox(-3.0F, -1.3F, -0.4224F, 6.0F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, -4.5F, 9.0F, -2.1991F, 0.0F, 3.1416F));
        stick_detail.addOrReplaceChild("r838", CubeListBuilder.create()
            .texOffs(225, 249).addBox(-3.0F, -1.3F, -0.4224F, 6.0F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, -4.5F, 9.0F, -1.5708F, 0.0F, 3.1416F));
        stick_detail.addOrReplaceChild("r839", CubeListBuilder.create()
            .texOffs(239, 249).addBox(-3.0F, -1.3F, -0.4224F, 6.0F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, -4.5F, 9.0F, -0.9425F, 0.0F, 3.1416F));
        stick_detail.addOrReplaceChild("r840", CubeListBuilder.create()
            .texOffs(253, 249).addBox(-3.0F, -1.3F, -0.4224F, 6.0F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, -4.5F, 9.0F, -0.3142F, 0.0F, 3.1416F));
        stick_detail.addOrReplaceChild("r841", CubeListBuilder.create()
            .texOffs(267, 249).addBox(-3.0F, -1.3F, -0.4224F, 6.0F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, -4.5F, 9.0F, 0.3142F, 0.0F, -3.1416F));
        stick_detail.addOrReplaceChild("r842", CubeListBuilder.create()
            .texOffs(281, 249).addBox(-3.0F, -1.3F, -0.4224F, 6.0F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, -4.5F, 9.0F, 0.9425F, 0.0F, -3.1416F));
        stick_detail.addOrReplaceChild("r843", CubeListBuilder.create()
            .texOffs(295, 249).addBox(-3.0F, -1.3F, -0.4224F, 6.0F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, -4.5F, 9.0F, 1.5708F, 0.0F, -3.1416F));
        stick_detail.addOrReplaceChild("r844", CubeListBuilder.create()
            .texOffs(309, 249).addBox(-3.0F, -1.3F, -0.4224F, 6.0F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, -4.5F, 9.0F, 2.1991F, 0.0F, -3.1416F));
        stick_detail.addOrReplaceChild("r845", CubeListBuilder.create()
            .texOffs(323, 249).addBox(-3.0F, -1.3F, -0.4224F, 6.0F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, -4.5F, 9.0F, 2.8274F, 0.0F, -3.1416F));
        stick_detail.addOrReplaceChild("r846", CubeListBuilder.create()
            .texOffs(0, 272).addBox(-2.4F, -1.2F, -0.39F, 4.8F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -7.5F, -6.0F, -2.8274F, 0.0F, 3.1416F));
        stick_detail.addOrReplaceChild("r847", CubeListBuilder.create()
            .texOffs(12, 272).addBox(-2.4F, -1.2F, -0.39F, 4.8F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -7.5F, -6.0F, -2.1991F, 0.0F, 3.1416F));
        stick_detail.addOrReplaceChild("r848", CubeListBuilder.create()
            .texOffs(24, 272).addBox(-2.4F, -1.2F, -0.39F, 4.8F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -7.5F, -6.0F, -1.5708F, 0.0F, 3.1416F));
        stick_detail.addOrReplaceChild("r849", CubeListBuilder.create()
            .texOffs(36, 272).addBox(-2.4F, -1.2F, -0.39F, 4.8F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -7.5F, -6.0F, -0.9425F, 0.0F, 3.1416F));
        stick_detail.addOrReplaceChild("r850", CubeListBuilder.create()
            .texOffs(48, 272).addBox(-2.4F, -1.2F, -0.39F, 4.8F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -7.5F, -6.0F, -0.3142F, 0.0F, 3.1416F));
        stick_detail.addOrReplaceChild("r851", CubeListBuilder.create()
            .texOffs(60, 272).addBox(-2.4F, -1.2F, -0.39F, 4.8F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -7.5F, -6.0F, 0.3142F, 0.0F, -3.1416F));
        stick_detail.addOrReplaceChild("r852", CubeListBuilder.create()
            .texOffs(72, 272).addBox(-2.4F, -1.2F, -0.39F, 4.8F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -7.5F, -6.0F, 0.9425F, 0.0F, -3.1416F));
        stick_detail.addOrReplaceChild("r853", CubeListBuilder.create()
            .texOffs(84, 272).addBox(-2.4F, -1.2F, -0.39F, 4.8F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -7.5F, -6.0F, 1.5708F, 0.0F, -3.1416F));
        stick_detail.addOrReplaceChild("r854", CubeListBuilder.create()
            .texOffs(96, 272).addBox(-2.4F, -1.2F, -0.39F, 4.8F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -7.5F, -6.0F, 2.1991F, 0.0F, -3.1416F));
        stick_detail.addOrReplaceChild("r855", CubeListBuilder.create()
            .texOffs(108, 272).addBox(-2.4F, -1.2F, -0.39F, 4.8F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -7.5F, -6.0F, 2.8274F, 0.0F, -3.1416F));
        stick_detail.addOrReplaceChild("r856", CubeListBuilder.create()
            .texOffs(220, 243).addBox(-4.4F, -1.3F, -0.4224F, 8.8F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -48.0F, -2.8274F, 0.0F, 3.1416F));
        stick_detail.addOrReplaceChild("r857", CubeListBuilder.create()
            .texOffs(240, 243).addBox(-4.4F, -1.3F, -0.4224F, 8.8F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -48.0F, -2.1991F, 0.0F, 3.1416F));
        stick_detail.addOrReplaceChild("r858", CubeListBuilder.create()
            .texOffs(260, 243).addBox(-4.4F, -1.3F, -0.4224F, 8.8F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -48.0F, -1.5708F, 0.0F, 3.1416F));
        stick_detail.addOrReplaceChild("r859", CubeListBuilder.create()
            .texOffs(280, 243).addBox(-4.4F, -1.3F, -0.4224F, 8.8F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -48.0F, -0.9425F, 0.0F, 3.1416F));
        stick_detail.addOrReplaceChild("r860", CubeListBuilder.create()
            .texOffs(300, 243).addBox(-4.4F, -1.3F, -0.4224F, 8.8F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -48.0F, -0.3142F, 0.0F, 3.1416F));
        stick_detail.addOrReplaceChild("r861", CubeListBuilder.create()
            .texOffs(320, 243).addBox(-4.4F, -1.3F, -0.4224F, 8.8F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -48.0F, 0.3142F, 0.0F, -3.1416F));
        stick_detail.addOrReplaceChild("r862", CubeListBuilder.create()
            .texOffs(340, 243).addBox(-4.4F, -1.3F, -0.4224F, 8.8F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -48.0F, 0.9425F, 0.0F, -3.1416F));
        stick_detail.addOrReplaceChild("r863", CubeListBuilder.create()
            .texOffs(360, 243).addBox(-4.4F, -1.3F, -0.4224F, 8.8F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -48.0F, 1.5708F, 0.0F, -3.1416F));
        stick_detail.addOrReplaceChild("r864", CubeListBuilder.create()
            .texOffs(380, 243).addBox(-4.4F, -1.3F, -0.4224F, 8.8F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -48.0F, 2.1991F, 0.0F, -3.1416F));
        stick_detail.addOrReplaceChild("r865", CubeListBuilder.create()
            .texOffs(400, 243).addBox(-4.4F, -1.3F, -0.4224F, 8.8F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -48.0F, 2.8274F, 0.0F, -3.1416F));
    }

    private static void stickPaint(PartDefinition root) {
        PartDefinition stick_paint = root.addOrReplaceChild("stick_paint", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -54.2366F, -72.4959F, 1.3502F, 0.0F, 0.0F));
        stick_paint.addOrReplaceChild("r866", CubeListBuilder.create()
            .texOffs(155, 105).addBox(-7.7563F, -5.4632F, 0.0F, 12.9705F, 8.1019F, 0.0F, N), PartPose.offsetAndRotation(2.2F, -2.55F, 7.0F, 1.5708F, -0.838F, -1.5708F));
        stick_paint.addOrReplaceChild("r867", CubeListBuilder.create()
            .texOffs(181, 105).addBox(-5.2142F, -5.4632F, 0.0F, 12.9705F, 8.1019F, 0.0F, N), PartPose.offsetAndRotation(-2.2F, -2.55F, 7.0F, 1.5708F, 0.838F, 1.5708F));
        stick_paint.addOrReplaceChild("r868", CubeListBuilder.create()
            .texOffs(68, 247).addBox(-4.005F, -1.5F, 0.0F, 8.01F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -6.8F, 7.0F, -3.1416F, -1.5208F, 1.5708F));
        stick_paint.addOrReplaceChild("r869", CubeListBuilder.create()
            .texOffs(303, 168).addBox(-5.3814F, -2.2F, 0.0F, 10.7629F, 4.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 1.0F, 7.0F, 3.1416F, -0.838F, -1.5708F));
        stick_paint.addOrReplaceChild("r870", CubeListBuilder.create()
            .texOffs(112, 95).addBox(-5.75F, -4.5044F, 0.0F, 11.1F, 9.0089F, 0.0F, N), PartPose.offsetAndRotation(2.4F, -0.55F, -1.5F, -1.6152F, 0.0F, 1.5708F));
        stick_paint.addOrReplaceChild("r871", CubeListBuilder.create()
            .texOffs(135, 95).addBox(-5.75F, -4.5044F, 0.0F, 11.1F, 9.0089F, 0.0F, N), PartPose.offsetAndRotation(-2.4F, -0.55F, -1.5F, 1.6152F, 0.0F, 1.5708F));
        stick_paint.addOrReplaceChild("r872", CubeListBuilder.create()
            .texOffs(418, 210).addBox(-4.6071F, -1.6983F, 0.0F, 9.1966F, 3.7963F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -6.5F, -1.5F, -0.3781F, -1.4517F, -1.1903F));
        stick_paint.addOrReplaceChild("r873", CubeListBuilder.create()
            .texOffs(176, 157).addBox(-4.6121F, -2.7972F, 0.0F, 9.2064F, 5.1949F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 4.7F, -1.5F, 2.0349F, -1.5211F, -0.4636F));
        stick_paint.addOrReplaceChild("r874", CubeListBuilder.create()
            .texOffs(251, 83).addBox(-12.232F, -4.2381F, 0.0F, 24.5837F, 10.0717F, 0.0F, N), PartPose.offsetAndRotation(2.55F, -0.15F, -18.0F, 1.5151F, -1.4958F, -1.5153F));
        stick_paint.addOrReplaceChild("r875", CubeListBuilder.create()
            .texOffs(60, 84).addBox(-12.3517F, -4.2381F, 0.0F, 24.5837F, 10.0717F, 0.0F, N), PartPose.offsetAndRotation(-2.55F, -0.15F, -18.0F, 1.5151F, 1.4958F, 1.5153F));
        stick_paint.addOrReplaceChild("r876", CubeListBuilder.create()
            .texOffs(462, 182).addBox(-12.0415F, -1.95F, 0.0F, 24.0826F, 3.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -5.1F, -18.0F, -0.0553F, 1.4958F, 1.5153F));
        stick_paint.addOrReplaceChild("r877", CubeListBuilder.create()
            .texOffs(0, 151).addBox(-12.0311F, -2.55F, 0.0F, 24.0618F, 5.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 4.1F, -18.0F, 0.0712F, 1.5124F, -1.4995F));
        stick_paint.addOrReplaceChild("r878", CubeListBuilder.create()
            .texOffs(98, 130).addBox(-7.6769F, -3.0931F, 0.0F, 15.4004F, 6.8847F, 0.0F, N), PartPose.offsetAndRotation(2.4F, 0.1F, -37.5F, 1.373F, -1.5029F, -1.3734F));
        stick_paint.addOrReplaceChild("r879", CubeListBuilder.create()
            .texOffs(129, 130).addBox(-7.7235F, -3.0931F, 0.0F, 15.4004F, 6.8847F, 0.0F, N), PartPose.offsetAndRotation(-2.4F, 0.1F, -37.5F, 1.373F, 1.5029F, 1.3734F));
        stick_paint.addOrReplaceChild("r880", CubeListBuilder.create()
            .texOffs(189, 198).addBox(-7.5399F, -1.8998F, 0.0F, 15.0772F, 3.5997F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -3.7F, -37.5F, -0.197F, 1.5029F, 1.3734F));
        stick_paint.addOrReplaceChild("r881", CubeListBuilder.create()
            .texOffs(170, 168).addBox(-7.5353F, -2.3998F, 0.0F, 15.068F, 4.9996F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 3.2F, -37.5F, 0.4635F, 1.541F, -1.1071F));
        stick_paint.addOrReplaceChild("r882", CubeListBuilder.create()
            .texOffs(210, 218).addBox(-2.2F, -1.65F, 0.0F, 4.4F, 3.3F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -4.25F, 11.0F, -3.1416F, 0.0F, -3.1416F));
        stick_paint.addOrReplaceChild("r883", CubeListBuilder.create()
            .texOffs(124, 173).addBox(-2.75F, -2.3F, 0.0F, 5.5F, 4.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 0.25F, -45.0F, 0.0F, 0.0F, -1.5708F));
        stick_paint.addOrReplaceChild("r884", CubeListBuilder.create()
            .texOffs(325, 168).addBox(-2.3F, -3.2F, -0.8575F, 4.6F, 3.2F, 1.7149F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -48.0F, -2.8798F, 0.0F, 3.1416F));
        stick_paint.addOrReplaceChild("r885", CubeListBuilder.create()
            .texOffs(338, 168).addBox(-2.3F, -3.2F, -0.8575F, 4.6F, 3.2F, 1.7149F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -48.0F, -2.3562F, 0.0F, 3.1416F));
        stick_paint.addOrReplaceChild("r886", CubeListBuilder.create()
            .texOffs(351, 168).addBox(-2.3F, -3.2F, -0.8575F, 4.6F, 3.2F, 1.7149F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -48.0F, -1.8326F, 0.0F, 3.1416F));
        stick_paint.addOrReplaceChild("r887", CubeListBuilder.create()
            .texOffs(364, 168).addBox(-2.3F, -3.2F, -0.8575F, 4.6F, 3.2F, 1.7149F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -48.0F, -1.309F, 0.0F, 3.1416F));
        stick_paint.addOrReplaceChild("r888", CubeListBuilder.create()
            .texOffs(377, 168).addBox(-2.3F, -3.2F, -0.8575F, 4.6F, 3.2F, 1.7149F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -48.0F, -0.7854F, 0.0F, 3.1416F));
        stick_paint.addOrReplaceChild("r889", CubeListBuilder.create()
            .texOffs(390, 168).addBox(-2.3F, -3.2F, -0.8575F, 4.6F, 3.2F, 1.7149F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -48.0F, -0.2618F, 0.0F, 3.1416F));
        stick_paint.addOrReplaceChild("r890", CubeListBuilder.create()
            .texOffs(403, 172).addBox(-2.3F, -3.2F, -0.8575F, 4.6F, 3.2F, 1.7149F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -48.0F, 0.2618F, 0.0F, -3.1416F));
        stick_paint.addOrReplaceChild("r891", CubeListBuilder.create()
            .texOffs(416, 172).addBox(-2.3F, -3.2F, -0.8575F, 4.6F, 3.2F, 1.7149F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -48.0F, 0.7854F, 0.0F, -3.1416F));
        stick_paint.addOrReplaceChild("r892", CubeListBuilder.create()
            .texOffs(429, 172).addBox(-2.3F, -3.2F, -0.8575F, 4.6F, 3.2F, 1.7149F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -48.0F, 1.309F, 0.0F, -3.1416F));
        stick_paint.addOrReplaceChild("r893", CubeListBuilder.create()
            .texOffs(442, 172).addBox(-2.3F, -3.2F, -0.8575F, 4.6F, 3.2F, 1.7149F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -48.0F, 1.8326F, 0.0F, -3.1416F));
        stick_paint.addOrReplaceChild("r894", CubeListBuilder.create()
            .texOffs(455, 172).addBox(-2.3F, -3.2F, -0.8575F, 4.6F, 3.2F, 1.7149F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -48.0F, 2.3562F, 0.0F, -3.1416F));
        stick_paint.addOrReplaceChild("r895", CubeListBuilder.create()
            .texOffs(468, 172).addBox(-2.3F, -3.2F, -0.8575F, 4.6F, 3.2F, 1.7149F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -48.0F, 2.8798F, 0.0F, -3.1416F));
        stick_paint.addOrReplaceChild("r896", CubeListBuilder.create()
            .texOffs(298, 144).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(2.3F, 0.0F, -48.0F, 0.0F, -1.5708F, 0.0F));
        stick_paint.addOrReplaceChild("r897", CubeListBuilder.create()
            .texOffs(312, 144).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(-2.3F, 0.0F, -48.0F, 0.0F, 1.5708F, 0.0F));
        stick_paint.addOrReplaceChild("r898", CubeListBuilder.create()
            .texOffs(257, 168).addBox(-5.7262F, -2.0732F, 0.0F, 11.0073F, 4.0664F, 0.0F, N), PartPose.offsetAndRotation(1.8F, -7.4F, -6.35F, 1.5708F, -1.5344F, -1.5708F));
        stick_paint.addOrReplaceChild("r899", CubeListBuilder.create()
            .texOffs(280, 168).addBox(-5.2811F, -2.0732F, 0.0F, 11.0073F, 4.0664F, 0.0F, N), PartPose.offsetAndRotation(-1.8F, -7.4F, -6.35F, 1.5708F, 1.5344F, 1.5708F));
        PartDefinition stick_paint_detail = stick_paint.addOrReplaceChild("detail", CubeListBuilder.create(), PartPose.ZERO);
        stick_paint_detail.addOrReplaceChild("r900", CubeListBuilder.create()
            .texOffs(80, 276).addBox(-4.0225F, -0.4946F, 0.0F, 8.045F, 0.9893F, 0.0F, N), PartPose.offsetAndRotation(1.85F, -6.45F, 7.0F, -2.3568F, -1.5208F, 1.5708F));
        stick_paint_detail.addOrReplaceChild("r901", CubeListBuilder.create()
            .texOffs(97, 276).addBox(-4.0225F, -0.4946F, 0.0F, 8.045F, 0.9893F, 0.0F, N), PartPose.offsetAndRotation(-1.85F, -6.45F, 7.0F, -2.3568F, 1.5208F, -1.5708F));
        stick_paint_detail.addOrReplaceChild("r902", CubeListBuilder.create()
            .texOffs(42, 276).addBox(-4.5862F, -0.492F, 0.0F, 9.1723F, 0.984F, 0.0F, N), PartPose.offsetAndRotation(2.05F, -6.15F, -1.5F, 1.1633F, -1.4517F, -1.9513F));
        stick_paint_detail.addOrReplaceChild("r903", CubeListBuilder.create()
            .texOffs(61, 276).addBox(-4.5862F, -0.492F, 0.0F, 9.1723F, 0.984F, 0.0F, N), PartPose.offsetAndRotation(-2.05F, -6.15F, -1.5F, 1.1633F, 1.4517F, 1.9513F));
        stick_paint_detail.addOrReplaceChild("r904", CubeListBuilder.create()
            .texOffs(444, 274).addBox(-12.0585F, -0.4943F, 0.0F, 24.1171F, 0.9887F, 0.0F, N), PartPose.offsetAndRotation(2.2F, -4.75F, -18.0F, 0.7285F, -1.4958F, -1.5153F));
        stick_paint_detail.addOrReplaceChild("r905", CubeListBuilder.create()
            .texOffs(0, 275).addBox(-12.0585F, -0.4943F, 0.0F, 24.1171F, 0.9887F, 0.0F, N), PartPose.offsetAndRotation(-2.2F, -4.75F, -18.0F, 0.7285F, 1.4958F, 1.5153F));
        stick_paint_detail.addOrReplaceChild("r906", CubeListBuilder.create()
            .texOffs(393, 275).addBox(-7.5359F, -0.4946F, 0.0F, 15.0719F, 0.9892F, 0.0F, N), PartPose.offsetAndRotation(2.05F, -3.35F, -37.5F, 0.5869F, -1.5029F, -1.3734F));
        stick_paint_detail.addOrReplaceChild("r907", CubeListBuilder.create()
            .texOffs(424, 275).addBox(-7.5359F, -0.4946F, 0.0F, 15.0719F, 0.9892F, 0.0F, N), PartPose.offsetAndRotation(-2.05F, -3.35F, -37.5F, 0.5869F, 1.5029F, 1.3734F));
    }

    private static void bucket(PartDefinition root) {
        PartDefinition bucket = root.addOrReplaceChild("bucket", CubeListBuilder.create()
            .texOffs(466, 103).addBox(8.5F, -2.0F, -18.4F, 1.0F, 6.4F, 3.4F, CubeDeformation.NONE)
            .texOffs(291, 104).addBox(-9.5F, -2.0F, -18.4F, 1.0F, 6.4F, 3.4F, CubeDeformation.NONE)
            .texOffs(147, 198).addBox(-9.2F, 1.4F, -18.2F, 18.4F, 1.2F, 2.4F, NSDU), PartPose.offsetAndRotation(0.0F, -7.4F, -83.0F, 3.2289F, 0.0F, 0.0F));
        bucket.addOrReplaceChild("r908", CubeListBuilder.create()
            .texOffs(164, 232).addBox(-8.8278F, -1.5366F, 0.0F, 17.207F, 2.8384F, 0.0F, N), PartPose.offsetAndRotation(9.12F, 3.35F, -8.65F, -1.5708F, -1.227F, 1.5708F));
        bucket.addOrReplaceChild("r909", CubeListBuilder.create()
            .texOffs(199, 232).addBox(-8.3792F, -1.5366F, 0.0F, 17.207F, 2.8384F, 0.0F, N), PartPose.offsetAndRotation(-9.12F, 3.35F, -8.65F, -1.5708F, 1.227F, -1.5708F));
        bucket.addOrReplaceChild("r910", CubeListBuilder.create()
            .texOffs(155, 173).addBox(6.6F, -30.4F, -102.6F, 2.0F, 2.0F, 3.0F, CubeDeformation.NONE)
            .texOffs(165, 173).addBox(2.8F, -30.4F, -102.6F, 2.0F, 2.0F, 3.0F, CubeDeformation.NONE)
            .texOffs(175, 173).addBox(-1.0F, -30.4F, -102.6F, 2.0F, 2.0F, 3.0F, CubeDeformation.NONE)
            .texOffs(185, 173).addBox(-4.8F, -30.4F, -102.6F, 2.0F, 2.0F, 3.0F, CubeDeformation.NONE)
            .texOffs(195, 173).addBox(-8.6F, -30.4F, -102.6F, 2.0F, 2.0F, 3.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 6.1894F, 87.1243F, 0.2443F, 0.0F, 0.0F));
        bucket.addOrReplaceChild("r911", CubeListBuilder.create()
            .texOffs(276, 255).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(3.6F, -7.0F, 1.0F, 0.0F, -1.5708F, 0.0F));
        bucket.addOrReplaceChild("r912", CubeListBuilder.create()
            .texOffs(281, 255).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-3.6F, -7.0F, 1.0F, 0.0F, 1.5708F, 0.0F));
        bucket.addOrReplaceChild("r913", CubeListBuilder.create()
            .texOffs(286, 255).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(4.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        bucket.addOrReplaceChild("r914", CubeListBuilder.create()
            .texOffs(291, 255).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-4.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        PartDefinition bucket_detail = bucket.addOrReplaceChild("detail", CubeListBuilder.create(), PartPose.ZERO);
        bucket_detail.addOrReplaceChild("r915", CubeListBuilder.create()
            .texOffs(420, 252).addBox(-89.0F, -39.45F, -5.1F, 3.0F, 1.2F, 1.0F, CubeDeformation.NONE)
            .texOffs(428, 252).addBox(-95.0F, -40.85F, -5.1F, 3.0F, 1.2F, 1.0F, CubeDeformation.NONE)
            .texOffs(436, 252).addBox(-100.6F, -38.89F, -5.1F, 3.0F, 1.2F, 1.0F, CubeDeformation.NONE)
            .texOffs(444, 252).addBox(-89.0F, -39.45F, 4.1F, 3.0F, 1.2F, 1.0F, CubeDeformation.NONE)
            .texOffs(452, 252).addBox(-95.0F, -40.85F, 4.1F, 3.0F, 1.2F, 1.0F, CubeDeformation.NONE)
            .texOffs(460, 252).addBox(-100.6F, -38.89F, 4.1F, 3.0F, 1.2F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 31.4F, 83.0F, 0.0F, -1.5708F, 0.0F));
        bucket_detail.addOrReplaceChild("r916", CubeListBuilder.create()
            .texOffs(323, 222).addBox(6.95F, 102.4F, -29.9F, 1.3F, 2.6F, 1.1F, NSWEU)
            .texOffs(328, 222).addBox(3.15F, 102.4F, -29.9F, 1.3F, 2.6F, 1.1F, NSWEU)
            .texOffs(333, 222).addBox(-0.65F, 102.4F, -29.9F, 1.3F, 2.6F, 1.1F, NSWEU)
            .texOffs(338, 222).addBox(-4.45F, 102.4F, -29.9F, 1.3F, 2.6F, 1.1F, NSWEU)
            .texOffs(343, 222).addBox(-8.25F, 102.4F, -29.9F, 1.3F, 2.6F, 1.1F, NSWEU), PartPose.offsetAndRotation(0.0F, 6.1894F, 87.1243F, -1.3265F, 0.0F, 0.0F));
        bucket_detail.addOrReplaceChild("r917", CubeListBuilder.create()
            .texOffs(140, 270).addBox(-3.6F, -1.2F, -0.3899F, 7.2F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -7.0F, 1.0F, -2.8274F, 0.0F, 3.1416F));
        bucket_detail.addOrReplaceChild("r918", CubeListBuilder.create()
            .texOffs(156, 270).addBox(-3.6F, -1.2F, -0.3899F, 7.2F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -7.0F, 1.0F, -2.1991F, 0.0F, 3.1416F));
        bucket_detail.addOrReplaceChild("r919", CubeListBuilder.create()
            .texOffs(172, 270).addBox(-3.6F, -1.2F, -0.3899F, 7.2F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -7.0F, 1.0F, -1.5708F, 0.0F, 3.1416F));
        bucket_detail.addOrReplaceChild("r920", CubeListBuilder.create()
            .texOffs(188, 271).addBox(-3.6F, -1.2F, -0.3899F, 7.2F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -7.0F, 1.0F, -0.9425F, 0.0F, 3.1416F));
        bucket_detail.addOrReplaceChild("r921", CubeListBuilder.create()
            .texOffs(204, 271).addBox(-3.6F, -1.2F, -0.3899F, 7.2F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -7.0F, 1.0F, -0.3142F, 0.0F, 3.1416F));
        bucket_detail.addOrReplaceChild("r922", CubeListBuilder.create()
            .texOffs(220, 271).addBox(-3.6F, -1.2F, -0.3899F, 7.2F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -7.0F, 1.0F, 0.3142F, 0.0F, -3.1416F));
        bucket_detail.addOrReplaceChild("r923", CubeListBuilder.create()
            .texOffs(236, 271).addBox(-3.6F, -1.2F, -0.3899F, 7.2F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -7.0F, 1.0F, 0.9425F, 0.0F, -3.1416F));
        bucket_detail.addOrReplaceChild("r924", CubeListBuilder.create()
            .texOffs(252, 271).addBox(-3.6F, -1.2F, -0.3899F, 7.2F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -7.0F, 1.0F, 1.5708F, 0.0F, -3.1416F));
        bucket_detail.addOrReplaceChild("r925", CubeListBuilder.create()
            .texOffs(268, 271).addBox(-3.6F, -1.2F, -0.3899F, 7.2F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -7.0F, 1.0F, 2.1991F, 0.0F, -3.1416F));
        bucket_detail.addOrReplaceChild("r926", CubeListBuilder.create()
            .texOffs(284, 271).addBox(-3.6F, -1.2F, -0.3899F, 7.2F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -7.0F, 1.0F, 2.8274F, 0.0F, -3.1416F));
        bucket_detail.addOrReplaceChild("r927", CubeListBuilder.create()
            .texOffs(437, 269).addBox(-4.0F, -1.2F, -0.3899F, 8.0F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.8274F, 0.0F, 3.1416F));
        bucket_detail.addOrReplaceChild("r928", CubeListBuilder.create()
            .texOffs(455, 269).addBox(-4.0F, -1.2F, -0.3899F, 8.0F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.1991F, 0.0F, 3.1416F));
        bucket_detail.addOrReplaceChild("r929", CubeListBuilder.create()
            .texOffs(473, 269).addBox(-4.0F, -1.2F, -0.3899F, 8.0F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 3.1416F));
        bucket_detail.addOrReplaceChild("r930", CubeListBuilder.create()
            .texOffs(491, 269).addBox(-4.0F, -1.2F, -0.3899F, 8.0F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.9425F, 0.0F, 3.1416F));
        bucket_detail.addOrReplaceChild("r931", CubeListBuilder.create()
            .texOffs(0, 270).addBox(-4.0F, -1.2F, -0.3899F, 8.0F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3142F, 0.0F, 3.1416F));
        bucket_detail.addOrReplaceChild("r932", CubeListBuilder.create()
            .texOffs(18, 270).addBox(-4.0F, -1.2F, -0.3899F, 8.0F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3142F, 0.0F, -3.1416F));
        bucket_detail.addOrReplaceChild("r933", CubeListBuilder.create()
            .texOffs(36, 270).addBox(-4.0F, -1.2F, -0.3899F, 8.0F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.9425F, 0.0F, -3.1416F));
        bucket_detail.addOrReplaceChild("r934", CubeListBuilder.create()
            .texOffs(54, 270).addBox(-4.0F, -1.2F, -0.3899F, 8.0F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, -3.1416F));
        bucket_detail.addOrReplaceChild("r935", CubeListBuilder.create()
            .texOffs(72, 270).addBox(-4.0F, -1.2F, -0.3899F, 8.0F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.1991F, 0.0F, -3.1416F));
        bucket_detail.addOrReplaceChild("r936", CubeListBuilder.create()
            .texOffs(90, 270).addBox(-4.0F, -1.2F, -0.3899F, 8.0F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.8274F, 0.0F, -3.1416F));
    }

    private static void bucketPaint(PartDefinition root) {
        PartDefinition bucket_paint = root.addOrReplaceChild("bucket_paint", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -7.4F, -83.0F, 3.2289F, 0.0F, 0.0F));
        bucket_paint.addOrReplaceChild("r937", CubeListBuilder.create()
            .texOffs(114, 123).addBox(-9.0F, -3.2757F, 0.0F, 18.0F, 6.5513F, 0.06F, NS), PartPose.offsetAndRotation(0.0F, 4.2F, -0.3F, -2.9262F, 0.0F, -3.1416F));
        bucket_paint.addOrReplaceChild("r938", CubeListBuilder.create()
            .texOffs(151, 123).addBox(-9.0F, -3.2388F, 0.0F, 18.0F, 6.4777F, 0.06F, NS), PartPose.offsetAndRotation(0.0F, -2.2F, -0.1F, 2.9866F, 0.0F, 3.1416F));
        bucket_paint.addOrReplaceChild("r939", CubeListBuilder.create()
            .texOffs(129, 151).addBox(-9.0F, -2.6907F, 0.0F, 18.0F, 5.3814F, 0.06F, NS), PartPose.offsetAndRotation(0.0F, -7.2F, -2.6F, 2.3036F, 0.0F, 3.1416F));
        bucket_paint.addOrReplaceChild("r940", CubeListBuilder.create()
            .texOffs(188, 123).addBox(-9.0F, -3.0017F, 0.0F, 18.0F, 6.0033F, 0.06F, NS), PartPose.offsetAndRotation(0.0F, -9.1F, -7.6F, -1.6041F, 0.0F, 0.0F));
        bucket_paint.addOrReplaceChild("r941", CubeListBuilder.create()
            .texOffs(225, 123).addBox(-9.0F, -3.0F, 0.0F, 18.0F, 6.0F, 0.06F, NS), PartPose.offsetAndRotation(0.0F, -7.4F, -13.0F, -0.9273F, 0.0F, 0.0F));
        bucket_paint.addOrReplaceChild("r942", CubeListBuilder.create()
            .texOffs(459, 114).addBox(-9.0F, -3.7363F, 0.0F, 18.0F, 7.4726F, 0.06F, NS), PartPose.offsetAndRotation(0.0F, -2.0F, -16.4F, -0.2709F, 0.0F, 0.0F));
        bucket_paint.addOrReplaceChild("r943", CubeListBuilder.create()
            .texOffs(134, 42).addBox(-8.845F, -6.7088F, 0.0F, 17.9105F, 14.2612F, 0.06F, NS), PartPose.offsetAndRotation(9.0F, -2.7429F, -7.0286F, -1.5708F, -1.2309F, 1.5708F));
        bucket_paint.addOrReplaceChild("r944", CubeListBuilder.create()
            .texOffs(265, 151).addBox(-6.6118F, -2.6696F, 0.0F, 13.2809F, 5.9064F, 0.0F, N), PartPose.offsetAndRotation(3.2F, -2.9667F, 1.1333F, -1.5708F, -0.1031F, 1.5708F));
        bucket_paint.addOrReplaceChild("r945", CubeListBuilder.create()
            .texOffs(292, 151).addBox(-6.669F, -2.6696F, 0.0F, 13.2809F, 5.9064F, 0.0F, N), PartPose.offsetAndRotation(2.5F, -2.9667F, 1.1333F, -1.5708F, 0.1031F, -1.5708F));
        bucket_paint.addOrReplaceChild("r946", CubeListBuilder.create()
            .texOffs(0, 43).addBox(-9.0654F, -6.7088F, 0.0F, 17.9105F, 14.2612F, 0.06F, NS), PartPose.offsetAndRotation(-9.0F, -2.7429F, -7.0286F, -1.5708F, 1.2309F, -1.5708F));
        bucket_paint.addOrReplaceChild("r947", CubeListBuilder.create()
            .texOffs(319, 151).addBox(-6.669F, -2.6696F, 0.0F, 13.2809F, 5.9064F, 0.0F, N), PartPose.offsetAndRotation(-3.2F, -2.9667F, 1.1333F, -1.5708F, 0.1031F, -1.5708F));
        bucket_paint.addOrReplaceChild("r948", CubeListBuilder.create()
            .texOffs(346, 156).addBox(-6.6118F, -2.6696F, 0.0F, 13.2809F, 5.9064F, 0.0F, N), PartPose.offsetAndRotation(-2.5F, -2.9667F, 1.1333F, -1.5708F, -0.1031F, 1.5708F));
    }

    private static void cylA(PartDefinition root) {
        PartDefinition cyl_a = root.addOrReplaceChild("cyl_a", CubeListBuilder.create()
            .texOffs(411, 177).addBox(4.05F, -2.25F, -23.0F, 4.5F, 4.5F, 0.0F, N)
            .texOffs(215, 173).addBox(3.8F, -2.5F, -23.2F, 5.0F, 5.0F, 0.0F, N)
            .texOffs(429, 177).addBox(-8.55F, -2.25F, -23.0F, 4.5F, 4.5F, 0.0F, N)
            .texOffs(235, 173).addBox(-8.8F, -2.5F, -23.2F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 1.5F, -21.0F, -0.9627F, 0.0F, 0.0F));
        cyl_a.addOrReplaceChild("r949", CubeListBuilder.create()
            .texOffs(462, 186).addBox(-11.5F, -2.0F, -0.6498F, 23.0F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(6.3F, 0.0F, -11.5F, 0.3142F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r950", CubeListBuilder.create()
            .texOffs(196, 190).addBox(-11.5F, -2.0F, -0.6498F, 23.0F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(6.3F, 0.0F, -11.5F, 0.9425F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r951", CubeListBuilder.create()
            .texOffs(245, 190).addBox(-11.5F, -2.0F, -0.6498F, 23.0F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(6.3F, 0.0F, -11.5F, 1.5708F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r952", CubeListBuilder.create()
            .texOffs(294, 190).addBox(-11.5F, -2.0F, -0.6498F, 23.0F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(6.3F, 0.0F, -11.5F, 2.1991F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r953", CubeListBuilder.create()
            .texOffs(343, 190).addBox(-11.5F, -2.0F, -0.6498F, 23.0F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(6.3F, 0.0F, -11.5F, 2.8274F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r954", CubeListBuilder.create()
            .texOffs(392, 190).addBox(-11.5F, -2.0F, -0.6498F, 23.0F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(6.3F, 0.0F, -11.5F, -2.8274F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r955", CubeListBuilder.create()
            .texOffs(441, 190).addBox(-11.5F, -2.0F, -0.6498F, 23.0F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(6.3F, 0.0F, -11.5F, -2.1991F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r956", CubeListBuilder.create()
            .texOffs(0, 194).addBox(-11.5F, -2.0F, -0.6498F, 23.0F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(6.3F, 0.0F, -11.5F, -1.5708F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r957", CubeListBuilder.create()
            .texOffs(49, 194).addBox(-11.5F, -2.0F, -0.6498F, 23.0F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(6.3F, 0.0F, -11.5F, -0.9425F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r958", CubeListBuilder.create()
            .texOffs(98, 194).addBox(-11.5F, -2.0F, -0.6498F, 23.0F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(6.3F, 0.0F, -11.5F, -0.3142F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r959", CubeListBuilder.create()
            .texOffs(402, 177).addBox(-2.25F, -2.25F, 0.0F, 4.5F, 4.5F, 0.0F, N), PartPose.offsetAndRotation(6.3F, 0.0F, 0.0F, 3.1416F, 0.0F, 3.1416F));
        cyl_a.addOrReplaceChild("r960", CubeListBuilder.create()
            .texOffs(58, 222).addBox(-0.7636F, -2.35F, -0.8F, 1.5271F, 2.35F, 1.6F, D), PartPose.offsetAndRotation(6.3F, 0.0F, -22.4F, 0.0F, 0.0F, 0.3142F));
        cyl_a.addOrReplaceChild("r961", CubeListBuilder.create()
            .texOffs(65, 222).addBox(-0.7636F, -2.35F, -0.8F, 1.5271F, 2.35F, 1.6F, D), PartPose.offsetAndRotation(6.3F, 0.0F, -22.4F, 0.0F, 0.0F, 0.9425F));
        cyl_a.addOrReplaceChild("r962", CubeListBuilder.create()
            .texOffs(72, 222).addBox(-0.7636F, -2.35F, -0.8F, 1.5271F, 2.35F, 1.6F, D), PartPose.offsetAndRotation(6.3F, 0.0F, -22.4F, 0.0F, 0.0F, 1.5708F));
        cyl_a.addOrReplaceChild("r963", CubeListBuilder.create()
            .texOffs(79, 222).addBox(-0.7636F, -2.35F, -0.8F, 1.5271F, 2.35F, 1.6F, D), PartPose.offsetAndRotation(6.3F, 0.0F, -22.4F, 0.0F, 0.0F, 2.1991F));
        cyl_a.addOrReplaceChild("r964", CubeListBuilder.create()
            .texOffs(86, 222).addBox(-0.7636F, -2.35F, -0.8F, 1.5271F, 2.35F, 1.6F, D), PartPose.offsetAndRotation(6.3F, 0.0F, -22.4F, 0.0F, 0.0F, 2.8274F));
        cyl_a.addOrReplaceChild("r965", CubeListBuilder.create()
            .texOffs(93, 222).addBox(-0.7636F, -2.35F, -0.8F, 1.5271F, 2.35F, 1.6F, D), PartPose.offsetAndRotation(6.3F, 0.0F, -22.4F, 0.0F, 0.0F, -2.8274F));
        cyl_a.addOrReplaceChild("r966", CubeListBuilder.create()
            .texOffs(100, 222).addBox(-0.7636F, -2.35F, -0.8F, 1.5271F, 2.35F, 1.6F, D), PartPose.offsetAndRotation(6.3F, 0.0F, -22.4F, 0.0F, 0.0F, -2.1991F));
        cyl_a.addOrReplaceChild("r967", CubeListBuilder.create()
            .texOffs(107, 222).addBox(-0.7636F, -2.35F, -0.8F, 1.5271F, 2.35F, 1.6F, D), PartPose.offsetAndRotation(6.3F, 0.0F, -22.4F, 0.0F, 0.0F, -1.5708F));
        cyl_a.addOrReplaceChild("r968", CubeListBuilder.create()
            .texOffs(114, 222).addBox(-0.7636F, -2.35F, -0.8F, 1.5271F, 2.35F, 1.6F, D), PartPose.offsetAndRotation(6.3F, 0.0F, -22.4F, 0.0F, 0.0F, -0.9425F));
        cyl_a.addOrReplaceChild("r969", CubeListBuilder.create()
            .texOffs(121, 222).addBox(-0.7636F, -2.35F, -0.8F, 1.5271F, 2.35F, 1.6F, D), PartPose.offsetAndRotation(6.3F, 0.0F, -22.4F, 0.0F, 0.0F, -0.3142F));
        cyl_a.addOrReplaceChild("r970", CubeListBuilder.create()
            .texOffs(205, 173).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(6.3F, 0.0F, -21.6F, 3.1416F, 0.0F, 3.1416F));
        cyl_a.addOrReplaceChild("r971", CubeListBuilder.create()
            .texOffs(281, 214).addBox(-1.8F, -1.9F, -0.787F, 3.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(6.3F, 0.0F, 0.0F, -2.7489F, 0.0F, 3.1416F));
        cyl_a.addOrReplaceChild("r972", CubeListBuilder.create()
            .texOffs(292, 214).addBox(-1.8F, -1.9F, -0.787F, 3.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(6.3F, 0.0F, 0.0F, -1.9635F, 0.0F, 3.1416F));
        cyl_a.addOrReplaceChild("r973", CubeListBuilder.create()
            .texOffs(303, 214).addBox(-1.8F, -1.9F, -0.787F, 3.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(6.3F, 0.0F, 0.0F, -1.1781F, 0.0F, 3.1416F));
        cyl_a.addOrReplaceChild("r974", CubeListBuilder.create()
            .texOffs(314, 214).addBox(-1.8F, -1.9F, -0.787F, 3.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(6.3F, 0.0F, 0.0F, -0.3927F, 0.0F, 3.1416F));
        cyl_a.addOrReplaceChild("r975", CubeListBuilder.create()
            .texOffs(325, 214).addBox(-1.8F, -1.9F, -0.787F, 3.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(6.3F, 0.0F, 0.0F, 0.3927F, 0.0F, -3.1416F));
        cyl_a.addOrReplaceChild("r976", CubeListBuilder.create()
            .texOffs(336, 214).addBox(-1.8F, -1.9F, -0.787F, 3.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(6.3F, 0.0F, 0.0F, 1.1781F, 0.0F, -3.1416F));
        cyl_a.addOrReplaceChild("r977", CubeListBuilder.create()
            .texOffs(347, 214).addBox(-1.8F, -1.9F, -0.787F, 3.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(6.3F, 0.0F, 0.0F, 1.9635F, 0.0F, -3.1416F));
        cyl_a.addOrReplaceChild("r978", CubeListBuilder.create()
            .texOffs(358, 214).addBox(-1.8F, -1.9F, -0.787F, 3.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(6.3F, 0.0F, 0.0F, 2.7489F, 0.0F, -3.1416F));
        cyl_a.addOrReplaceChild("r979", CubeListBuilder.create()
            .texOffs(411, 218).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(8.1F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r980", CubeListBuilder.create()
            .texOffs(419, 218).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(4.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r981", CubeListBuilder.create()
            .texOffs(90, 266).addBox(-9.5F, -0.28F, -0.28F, 19.0F, 0.56F, 0.56F, CubeDeformation.NONE), PartPose.offsetAndRotation(6.3F, -2.5F, -11.5F, 0.0F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r982", CubeListBuilder.create()
            .texOffs(147, 194).addBox(-11.5F, -2.0F, -0.6498F, 23.0F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, -11.5F, 0.3142F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r983", CubeListBuilder.create()
            .texOffs(196, 194).addBox(-11.5F, -2.0F, -0.6498F, 23.0F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, -11.5F, 0.9425F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r984", CubeListBuilder.create()
            .texOffs(245, 194).addBox(-11.5F, -2.0F, -0.6498F, 23.0F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, -11.5F, 1.5708F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r985", CubeListBuilder.create()
            .texOffs(294, 194).addBox(-11.5F, -2.0F, -0.6498F, 23.0F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, -11.5F, 2.1991F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r986", CubeListBuilder.create()
            .texOffs(343, 194).addBox(-11.5F, -2.0F, -0.6498F, 23.0F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, -11.5F, 2.8274F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r987", CubeListBuilder.create()
            .texOffs(392, 194).addBox(-11.5F, -2.0F, -0.6498F, 23.0F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, -11.5F, -2.8274F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r988", CubeListBuilder.create()
            .texOffs(441, 194).addBox(-11.5F, -2.0F, -0.6498F, 23.0F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, -11.5F, -2.1991F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r989", CubeListBuilder.create()
            .texOffs(0, 198).addBox(-11.5F, -2.0F, -0.6498F, 23.0F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, -11.5F, -1.5708F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r990", CubeListBuilder.create()
            .texOffs(49, 198).addBox(-11.5F, -2.0F, -0.6498F, 23.0F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, -11.5F, -0.9425F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r991", CubeListBuilder.create()
            .texOffs(98, 198).addBox(-11.5F, -2.0F, -0.6498F, 23.0F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, -11.5F, -0.3142F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r992", CubeListBuilder.create()
            .texOffs(420, 177).addBox(-2.25F, -2.25F, 0.0F, 4.5F, 4.5F, 0.0F, N), PartPose.offsetAndRotation(-6.3F, 0.0F, 0.0F, 3.1416F, 0.0F, 3.1416F));
        cyl_a.addOrReplaceChild("r993", CubeListBuilder.create()
            .texOffs(128, 222).addBox(-0.7636F, -2.35F, -0.8F, 1.5271F, 2.35F, 1.6F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, -22.4F, 0.0F, 0.0F, 0.3142F));
        cyl_a.addOrReplaceChild("r994", CubeListBuilder.create()
            .texOffs(135, 222).addBox(-0.7636F, -2.35F, -0.8F, 1.5271F, 2.35F, 1.6F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, -22.4F, 0.0F, 0.0F, 0.9425F));
        cyl_a.addOrReplaceChild("r995", CubeListBuilder.create()
            .texOffs(142, 222).addBox(-0.7636F, -2.35F, -0.8F, 1.5271F, 2.35F, 1.6F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, -22.4F, 0.0F, 0.0F, 1.5708F));
        cyl_a.addOrReplaceChild("r996", CubeListBuilder.create()
            .texOffs(149, 222).addBox(-0.7636F, -2.35F, -0.8F, 1.5271F, 2.35F, 1.6F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, -22.4F, 0.0F, 0.0F, 2.1991F));
        cyl_a.addOrReplaceChild("r997", CubeListBuilder.create()
            .texOffs(156, 222).addBox(-0.7636F, -2.35F, -0.8F, 1.5271F, 2.35F, 1.6F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, -22.4F, 0.0F, 0.0F, 2.8274F));
        cyl_a.addOrReplaceChild("r998", CubeListBuilder.create()
            .texOffs(163, 222).addBox(-0.7636F, -2.35F, -0.8F, 1.5271F, 2.35F, 1.6F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, -22.4F, 0.0F, 0.0F, -2.8274F));
        cyl_a.addOrReplaceChild("r999", CubeListBuilder.create()
            .texOffs(170, 222).addBox(-0.7636F, -2.35F, -0.8F, 1.5271F, 2.35F, 1.6F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, -22.4F, 0.0F, 0.0F, -2.1991F));
        cyl_a.addOrReplaceChild("r1000", CubeListBuilder.create()
            .texOffs(177, 222).addBox(-0.7636F, -2.35F, -0.8F, 1.5271F, 2.35F, 1.6F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, -22.4F, 0.0F, 0.0F, -1.5708F));
        cyl_a.addOrReplaceChild("r1001", CubeListBuilder.create()
            .texOffs(184, 222).addBox(-0.7636F, -2.35F, -0.8F, 1.5271F, 2.35F, 1.6F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, -22.4F, 0.0F, 0.0F, -0.9425F));
        cyl_a.addOrReplaceChild("r1002", CubeListBuilder.create()
            .texOffs(191, 222).addBox(-0.7636F, -2.35F, -0.8F, 1.5271F, 2.35F, 1.6F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, -22.4F, 0.0F, 0.0F, -0.3142F));
        cyl_a.addOrReplaceChild("r1003", CubeListBuilder.create()
            .texOffs(225, 173).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(-6.3F, 0.0F, -21.6F, 3.1416F, 0.0F, 3.1416F));
        cyl_a.addOrReplaceChild("r1004", CubeListBuilder.create()
            .texOffs(457, 214).addBox(-1.8F, -1.9F, -0.787F, 3.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, 0.0F, -2.7489F, 0.0F, 3.1416F));
        cyl_a.addOrReplaceChild("r1005", CubeListBuilder.create()
            .texOffs(468, 214).addBox(-1.8F, -1.9F, -0.787F, 3.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, 0.0F, -1.9635F, 0.0F, 3.1416F));
        cyl_a.addOrReplaceChild("r1006", CubeListBuilder.create()
            .texOffs(479, 214).addBox(-1.8F, -1.9F, -0.787F, 3.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, 0.0F, -1.1781F, 0.0F, 3.1416F));
        cyl_a.addOrReplaceChild("r1007", CubeListBuilder.create()
            .texOffs(490, 214).addBox(-1.8F, -1.9F, -0.787F, 3.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, 0.0F, -0.3927F, 0.0F, 3.1416F));
        cyl_a.addOrReplaceChild("r1008", CubeListBuilder.create()
            .texOffs(501, 214).addBox(-1.8F, -1.9F, -0.787F, 3.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, 0.0F, 0.3927F, 0.0F, -3.1416F));
        cyl_a.addOrReplaceChild("r1009", CubeListBuilder.create()
            .texOffs(0, 218).addBox(-1.8F, -1.9F, -0.787F, 3.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, 0.0F, 1.1781F, 0.0F, -3.1416F));
        cyl_a.addOrReplaceChild("r1010", CubeListBuilder.create()
            .texOffs(11, 218).addBox(-1.8F, -1.9F, -0.787F, 3.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, 0.0F, 1.9635F, 0.0F, -3.1416F));
        cyl_a.addOrReplaceChild("r1011", CubeListBuilder.create()
            .texOffs(22, 218).addBox(-1.8F, -1.9F, -0.787F, 3.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, 0.0F, 2.7489F, 0.0F, -3.1416F));
        cyl_a.addOrReplaceChild("r1012", CubeListBuilder.create()
            .texOffs(443, 218).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-4.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r1013", CubeListBuilder.create()
            .texOffs(451, 218).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-8.1F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r1014", CubeListBuilder.create()
            .texOffs(130, 266).addBox(-9.5F, -0.28F, -0.28F, 19.0F, 0.56F, 0.56F, CubeDeformation.NONE), PartPose.offsetAndRotation(-6.3F, -2.5F, -11.5F, 0.0F, -1.5708F, 0.0F));
    }

    private static void rodA(PartDefinition root) {
        PartDefinition rod_a = root.addOrReplaceChild("rod_a", CubeListBuilder.create()
            .texOffs(301, 255).addBox(5.05F, -1.25F, -22.5F, 2.5F, 2.5F, 0.0F, N)
            .texOffs(311, 255).addBox(-7.55F, -1.25F, -22.5F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -25.93F, -40.0925F, -4.1043F, 0.0F, 0.0F));
        rod_a.addOrReplaceChild("r1015", CubeListBuilder.create()
            .texOffs(353, 228).addBox(-10.95F, -1.1F, -0.4556F, 21.9F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(6.3F, 0.0F, -11.55F, 0.3927F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r1016", CubeListBuilder.create()
            .texOffs(399, 228).addBox(-10.95F, -1.1F, -0.4556F, 21.9F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(6.3F, 0.0F, -11.55F, 1.1781F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r1017", CubeListBuilder.create()
            .texOffs(445, 228).addBox(-10.95F, -1.1F, -0.4556F, 21.9F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(6.3F, 0.0F, -11.55F, 1.9635F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r1018", CubeListBuilder.create()
            .texOffs(0, 229).addBox(-10.95F, -1.1F, -0.4556F, 21.9F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(6.3F, 0.0F, -11.55F, 2.7489F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r1019", CubeListBuilder.create()
            .texOffs(46, 229).addBox(-10.95F, -1.1F, -0.4556F, 21.9F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(6.3F, 0.0F, -11.55F, -2.7489F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r1020", CubeListBuilder.create()
            .texOffs(92, 229).addBox(-10.95F, -1.1F, -0.4556F, 21.9F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(6.3F, 0.0F, -11.55F, -1.9635F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r1021", CubeListBuilder.create()
            .texOffs(138, 229).addBox(-10.95F, -1.1F, -0.4556F, 21.9F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(6.3F, 0.0F, -11.55F, -1.1781F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r1022", CubeListBuilder.create()
            .texOffs(184, 229).addBox(-10.95F, -1.1F, -0.4556F, 21.9F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(6.3F, 0.0F, -11.55F, -0.3927F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r1023", CubeListBuilder.create()
            .texOffs(296, 255).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(6.3F, 0.0F, -0.6F, 3.1416F, 0.0F, 3.1416F));
        rod_a.addOrReplaceChild("r1024", CubeListBuilder.create()
            .texOffs(369, 214).addBox(-1.8F, -1.7F, -0.7041F, 3.6F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(6.3F, 0.0F, 0.0F, -2.7489F, 0.0F, 3.1416F));
        rod_a.addOrReplaceChild("r1025", CubeListBuilder.create()
            .texOffs(380, 214).addBox(-1.8F, -1.7F, -0.7041F, 3.6F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(6.3F, 0.0F, 0.0F, -1.9635F, 0.0F, 3.1416F));
        rod_a.addOrReplaceChild("r1026", CubeListBuilder.create()
            .texOffs(391, 214).addBox(-1.8F, -1.7F, -0.7041F, 3.6F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(6.3F, 0.0F, 0.0F, -1.1781F, 0.0F, 3.1416F));
        rod_a.addOrReplaceChild("r1027", CubeListBuilder.create()
            .texOffs(402, 214).addBox(-1.8F, -1.7F, -0.7041F, 3.6F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(6.3F, 0.0F, 0.0F, -0.3927F, 0.0F, 3.1416F));
        rod_a.addOrReplaceChild("r1028", CubeListBuilder.create()
            .texOffs(413, 214).addBox(-1.8F, -1.7F, -0.7041F, 3.6F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(6.3F, 0.0F, 0.0F, 0.3927F, 0.0F, -3.1416F));
        rod_a.addOrReplaceChild("r1029", CubeListBuilder.create()
            .texOffs(424, 214).addBox(-1.8F, -1.7F, -0.7041F, 3.6F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(6.3F, 0.0F, 0.0F, 1.1781F, 0.0F, -3.1416F));
        rod_a.addOrReplaceChild("r1030", CubeListBuilder.create()
            .texOffs(435, 214).addBox(-1.8F, -1.7F, -0.7041F, 3.6F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(6.3F, 0.0F, 0.0F, 1.9635F, 0.0F, -3.1416F));
        rod_a.addOrReplaceChild("r1031", CubeListBuilder.create()
            .texOffs(446, 214).addBox(-1.8F, -1.7F, -0.7041F, 3.6F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(6.3F, 0.0F, 0.0F, 2.7489F, 0.0F, -3.1416F));
        rod_a.addOrReplaceChild("r1032", CubeListBuilder.create()
            .texOffs(427, 218).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(8.1F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r1033", CubeListBuilder.create()
            .texOffs(435, 218).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(4.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r1034", CubeListBuilder.create()
            .texOffs(230, 229).addBox(-10.95F, -1.1F, -0.4556F, 21.9F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, -11.55F, 0.3927F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r1035", CubeListBuilder.create()
            .texOffs(276, 231).addBox(-10.95F, -1.1F, -0.4556F, 21.9F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, -11.55F, 1.1781F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r1036", CubeListBuilder.create()
            .texOffs(322, 231).addBox(-10.95F, -1.1F, -0.4556F, 21.9F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, -11.55F, 1.9635F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r1037", CubeListBuilder.create()
            .texOffs(368, 231).addBox(-10.95F, -1.1F, -0.4556F, 21.9F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, -11.55F, 2.7489F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r1038", CubeListBuilder.create()
            .texOffs(414, 231).addBox(-10.95F, -1.1F, -0.4556F, 21.9F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, -11.55F, -2.7489F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r1039", CubeListBuilder.create()
            .texOffs(460, 231).addBox(-10.95F, -1.1F, -0.4556F, 21.9F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, -11.55F, -1.9635F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r1040", CubeListBuilder.create()
            .texOffs(0, 232).addBox(-10.95F, -1.1F, -0.4556F, 21.9F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, -11.55F, -1.1781F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r1041", CubeListBuilder.create()
            .texOffs(46, 232).addBox(-10.95F, -1.1F, -0.4556F, 21.9F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, -11.55F, -0.3927F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r1042", CubeListBuilder.create()
            .texOffs(306, 255).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-6.3F, 0.0F, -0.6F, 3.1416F, 0.0F, 3.1416F));
        rod_a.addOrReplaceChild("r1043", CubeListBuilder.create()
            .texOffs(33, 218).addBox(-1.8F, -1.7F, -0.7041F, 3.6F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, 0.0F, -2.7489F, 0.0F, 3.1416F));
        rod_a.addOrReplaceChild("r1044", CubeListBuilder.create()
            .texOffs(44, 218).addBox(-1.8F, -1.7F, -0.7041F, 3.6F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, 0.0F, -1.9635F, 0.0F, 3.1416F));
        rod_a.addOrReplaceChild("r1045", CubeListBuilder.create()
            .texOffs(55, 218).addBox(-1.8F, -1.7F, -0.7041F, 3.6F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, 0.0F, -1.1781F, 0.0F, 3.1416F));
        rod_a.addOrReplaceChild("r1046", CubeListBuilder.create()
            .texOffs(66, 218).addBox(-1.8F, -1.7F, -0.7041F, 3.6F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, 0.0F, -0.3927F, 0.0F, 3.1416F));
        rod_a.addOrReplaceChild("r1047", CubeListBuilder.create()
            .texOffs(77, 218).addBox(-1.8F, -1.7F, -0.7041F, 3.6F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, 0.0F, 0.3927F, 0.0F, -3.1416F));
        rod_a.addOrReplaceChild("r1048", CubeListBuilder.create()
            .texOffs(88, 218).addBox(-1.8F, -1.7F, -0.7041F, 3.6F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, 0.0F, 1.1781F, 0.0F, -3.1416F));
        rod_a.addOrReplaceChild("r1049", CubeListBuilder.create()
            .texOffs(99, 218).addBox(-1.8F, -1.7F, -0.7041F, 3.6F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, 0.0F, 1.9635F, 0.0F, -3.1416F));
        rod_a.addOrReplaceChild("r1050", CubeListBuilder.create()
            .texOffs(110, 218).addBox(-1.8F, -1.7F, -0.7041F, 3.6F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(-6.3F, 0.0F, 0.0F, 2.7489F, 0.0F, -3.1416F));
        rod_a.addOrReplaceChild("r1051", CubeListBuilder.create()
            .texOffs(459, 218).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-4.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r1052", CubeListBuilder.create()
            .texOffs(467, 218).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-8.1F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
    }

    private static void cylB(PartDefinition root) {
        PartDefinition cyl_b = root.addOrReplaceChild("cyl_b", CubeListBuilder.create()
            .texOffs(378, 162).addBox(-2.75F, -2.75F, -31.7F, 5.5F, 5.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -44.2101F, -31.6613F, -0.4291F, 0.0F, 0.0F));
        cyl_b.addOrReplaceChild("r1053", CubeListBuilder.create()
            .texOffs(392, 182).addBox(-15.75F, -2.2F, -0.7148F, 31.5F, 2.2F, 1.4296F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -15.75F, 0.3142F, -1.5708F, 0.0F));
        cyl_b.addOrReplaceChild("r1054", CubeListBuilder.create()
            .texOffs(0, 186).addBox(-15.75F, -2.2F, -0.7148F, 31.5F, 2.2F, 1.4296F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -15.75F, 0.9425F, -1.5708F, 0.0F));
        cyl_b.addOrReplaceChild("r1055", CubeListBuilder.create()
            .texOffs(66, 186).addBox(-15.75F, -2.2F, -0.7148F, 31.5F, 2.2F, 1.4296F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -15.75F, 1.5708F, -1.5708F, 0.0F));
        cyl_b.addOrReplaceChild("r1056", CubeListBuilder.create()
            .texOffs(132, 186).addBox(-15.75F, -2.2F, -0.7148F, 31.5F, 2.2F, 1.4296F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -15.75F, 2.1991F, -1.5708F, 0.0F));
        cyl_b.addOrReplaceChild("r1057", CubeListBuilder.create()
            .texOffs(198, 186).addBox(-15.75F, -2.2F, -0.7148F, 31.5F, 2.2F, 1.4296F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -15.75F, 2.8274F, -1.5708F, 0.0F));
        cyl_b.addOrReplaceChild("r1058", CubeListBuilder.create()
            .texOffs(264, 186).addBox(-15.75F, -2.2F, -0.7148F, 31.5F, 2.2F, 1.4296F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -15.75F, -2.8274F, -1.5708F, 0.0F));
        cyl_b.addOrReplaceChild("r1059", CubeListBuilder.create()
            .texOffs(330, 186).addBox(-15.75F, -2.2F, -0.7148F, 31.5F, 2.2F, 1.4296F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -15.75F, -2.1991F, -1.5708F, 0.0F));
        cyl_b.addOrReplaceChild("r1060", CubeListBuilder.create()
            .texOffs(396, 186).addBox(-15.75F, -2.2F, -0.7148F, 31.5F, 2.2F, 1.4296F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -15.75F, -1.5708F, -1.5708F, 0.0F));
        cyl_b.addOrReplaceChild("r1061", CubeListBuilder.create()
            .texOffs(0, 190).addBox(-15.75F, -2.2F, -0.7148F, 31.5F, 2.2F, 1.4296F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -15.75F, -0.9425F, -1.5708F, 0.0F));
        cyl_b.addOrReplaceChild("r1062", CubeListBuilder.create()
            .texOffs(66, 190).addBox(-15.75F, -2.2F, -0.7148F, 31.5F, 2.2F, 1.4296F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -15.75F, -0.3142F, -1.5708F, 0.0F));
        cyl_b.addOrReplaceChild("r1063", CubeListBuilder.create()
            .texOffs(245, 173).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.0F, 3.1416F));
        cyl_b.addOrReplaceChild("r1064", CubeListBuilder.create()
            .texOffs(463, 177).addBox(-0.8285F, -2.55F, -0.8F, 1.6571F, 2.55F, 1.6F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -30.9F, 0.0F, 0.0F, 0.3142F));
        cyl_b.addOrReplaceChild("r1065", CubeListBuilder.create()
            .texOffs(470, 177).addBox(-0.8285F, -2.55F, -0.8F, 1.6571F, 2.55F, 1.6F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -30.9F, 0.0F, 0.0F, 0.9425F));
        cyl_b.addOrReplaceChild("r1066", CubeListBuilder.create()
            .texOffs(477, 177).addBox(-0.8285F, -2.55F, -0.8F, 1.6571F, 2.55F, 1.6F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -30.9F, 0.0F, 0.0F, 1.5708F));
        cyl_b.addOrReplaceChild("r1067", CubeListBuilder.create()
            .texOffs(484, 177).addBox(-0.8285F, -2.55F, -0.8F, 1.6571F, 2.55F, 1.6F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -30.9F, 0.0F, 0.0F, 2.1991F));
        cyl_b.addOrReplaceChild("r1068", CubeListBuilder.create()
            .texOffs(491, 177).addBox(-0.8285F, -2.55F, -0.8F, 1.6571F, 2.55F, 1.6F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -30.9F, 0.0F, 0.0F, 2.8274F));
        cyl_b.addOrReplaceChild("r1069", CubeListBuilder.create()
            .texOffs(498, 177).addBox(-0.8285F, -2.55F, -0.8F, 1.6571F, 2.55F, 1.6F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -30.9F, 0.0F, 0.0F, -2.8274F));
        cyl_b.addOrReplaceChild("r1070", CubeListBuilder.create()
            .texOffs(505, 177).addBox(-0.8285F, -2.55F, -0.8F, 1.6571F, 2.55F, 1.6F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -30.9F, 0.0F, 0.0F, -2.1991F));
        cyl_b.addOrReplaceChild("r1071", CubeListBuilder.create()
            .texOffs(0, 178).addBox(-0.8285F, -2.55F, -0.8F, 1.6571F, 2.55F, 1.6F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -30.9F, 0.0F, 0.0F, -1.5708F));
        cyl_b.addOrReplaceChild("r1072", CubeListBuilder.create()
            .texOffs(7, 178).addBox(-0.8285F, -2.55F, -0.8F, 1.6571F, 2.55F, 1.6F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -30.9F, 0.0F, 0.0F, -0.9425F));
        cyl_b.addOrReplaceChild("r1073", CubeListBuilder.create()
            .texOffs(14, 178).addBox(-0.8285F, -2.55F, -0.8F, 1.6571F, 2.55F, 1.6F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -30.9F, 0.0F, 0.0F, -0.3142F));
        cyl_b.addOrReplaceChild("r1074", CubeListBuilder.create()
            .texOffs(367, 162).addBox(-2.75F, -2.75F, 0.0F, 5.5F, 5.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 0.0F, -30.1F, 3.1416F, 0.0F, 3.1416F));
        cyl_b.addOrReplaceChild("r1075", CubeListBuilder.create()
            .texOffs(78, 214).addBox(-1.98F, -2.09F, -0.8657F, 3.96F, 2.09F, 1.7314F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.7489F, 0.0F, 3.1416F));
        cyl_b.addOrReplaceChild("r1076", CubeListBuilder.create()
            .texOffs(90, 214).addBox(-1.98F, -2.09F, -0.8657F, 3.96F, 2.09F, 1.7314F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.9635F, 0.0F, 3.1416F));
        cyl_b.addOrReplaceChild("r1077", CubeListBuilder.create()
            .texOffs(102, 214).addBox(-1.98F, -2.09F, -0.8657F, 3.96F, 2.09F, 1.7314F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.1781F, 0.0F, 3.1416F));
        cyl_b.addOrReplaceChild("r1078", CubeListBuilder.create()
            .texOffs(114, 214).addBox(-1.98F, -2.09F, -0.8657F, 3.96F, 2.09F, 1.7314F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3927F, 0.0F, 3.1416F));
        cyl_b.addOrReplaceChild("r1079", CubeListBuilder.create()
            .texOffs(126, 214).addBox(-1.98F, -2.09F, -0.8657F, 3.96F, 2.09F, 1.7314F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3927F, 0.0F, -3.1416F));
        cyl_b.addOrReplaceChild("r1080", CubeListBuilder.create()
            .texOffs(138, 214).addBox(-1.98F, -2.09F, -0.8657F, 3.96F, 2.09F, 1.7314F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.1781F, 0.0F, -3.1416F));
        cyl_b.addOrReplaceChild("r1081", CubeListBuilder.create()
            .texOffs(150, 214).addBox(-1.98F, -2.09F, -0.8657F, 3.96F, 2.09F, 1.7314F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.9635F, 0.0F, -3.1416F));
        cyl_b.addOrReplaceChild("r1082", CubeListBuilder.create()
            .texOffs(162, 214).addBox(-1.98F, -2.09F, -0.8657F, 3.96F, 2.09F, 1.7314F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.7489F, 0.0F, -3.1416F));
        cyl_b.addOrReplaceChild("r1083", CubeListBuilder.create()
            .texOffs(438, 177).addBox(-2.25F, -2.25F, 0.0F, 4.5F, 4.5F, 0.0F, N), PartPose.offsetAndRotation(1.98F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        cyl_b.addOrReplaceChild("r1084", CubeListBuilder.create()
            .texOffs(447, 177).addBox(-2.25F, -2.25F, 0.0F, 4.5F, 4.5F, 0.0F, N), PartPose.offsetAndRotation(-1.98F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        cyl_b.addOrReplaceChild("r1085", CubeListBuilder.create()
            .texOffs(58, 262).addBox(-13.75F, -0.28F, -0.28F, 27.5F, 0.56F, 0.56F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -2.7F, -15.75F, 0.0F, -1.5708F, 0.0F));
    }

    private static void rodB(PartDefinition root) {
        PartDefinition rod_b = root.addOrReplaceChild("rod_b", CubeListBuilder.create()
            .texOffs(321, 255).addBox(-1.25F, -1.25F, -31.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -64.0032F, -74.9174F, -3.5707F, 0.0F, 0.0F));
        rod_b.addOrReplaceChild("r1086", CubeListBuilder.create()
            .texOffs(348, 222).addBox(-15.2F, -1.21F, -0.5012F, 30.4F, 1.21F, 1.0024F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -15.8F, 0.3927F, -1.5708F, 0.0F));
        rod_b.addOrReplaceChild("r1087", CubeListBuilder.create()
            .texOffs(411, 222).addBox(-15.2F, -1.21F, -0.5012F, 30.4F, 1.21F, 1.0024F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -15.8F, 1.1781F, -1.5708F, 0.0F));
        rod_b.addOrReplaceChild("r1088", CubeListBuilder.create()
            .texOffs(348, 225).addBox(-15.2F, -1.21F, -0.5012F, 30.4F, 1.21F, 1.0024F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -15.8F, 1.9635F, -1.5708F, 0.0F));
        rod_b.addOrReplaceChild("r1089", CubeListBuilder.create()
            .texOffs(411, 225).addBox(-15.2F, -1.21F, -0.5012F, 30.4F, 1.21F, 1.0024F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -15.8F, 2.7489F, -1.5708F, 0.0F));
        rod_b.addOrReplaceChild("r1090", CubeListBuilder.create()
            .texOffs(0, 226).addBox(-15.2F, -1.21F, -0.5012F, 30.4F, 1.21F, 1.0024F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -15.8F, -2.7489F, -1.5708F, 0.0F));
        rod_b.addOrReplaceChild("r1091", CubeListBuilder.create()
            .texOffs(63, 226).addBox(-15.2F, -1.21F, -0.5012F, 30.4F, 1.21F, 1.0024F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -15.8F, -1.9635F, -1.5708F, 0.0F));
        rod_b.addOrReplaceChild("r1092", CubeListBuilder.create()
            .texOffs(126, 226).addBox(-15.2F, -1.21F, -0.5012F, 30.4F, 1.21F, 1.0024F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -15.8F, -1.1781F, -1.5708F, 0.0F));
        rod_b.addOrReplaceChild("r1093", CubeListBuilder.create()
            .texOffs(189, 226).addBox(-15.2F, -1.21F, -0.5012F, 30.4F, 1.21F, 1.0024F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -15.8F, -0.3927F, -1.5708F, 0.0F));
        rod_b.addOrReplaceChild("r1094", CubeListBuilder.create()
            .texOffs(316, 255).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 0.0F, -0.6F, 3.1416F, 0.0F, 3.1416F));
        rod_b.addOrReplaceChild("r1095", CubeListBuilder.create()
            .texOffs(174, 214).addBox(-1.98F, -1.87F, -0.7745F, 3.96F, 1.87F, 1.5492F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.7489F, 0.0F, 3.1416F));
        rod_b.addOrReplaceChild("r1096", CubeListBuilder.create()
            .texOffs(186, 214).addBox(-1.98F, -1.87F, -0.7745F, 3.96F, 1.87F, 1.5492F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.9635F, 0.0F, 3.1416F));
        rod_b.addOrReplaceChild("r1097", CubeListBuilder.create()
            .texOffs(198, 214).addBox(-1.98F, -1.87F, -0.7745F, 3.96F, 1.87F, 1.5492F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.1781F, 0.0F, 3.1416F));
        rod_b.addOrReplaceChild("r1098", CubeListBuilder.create()
            .texOffs(210, 214).addBox(-1.98F, -1.87F, -0.7745F, 3.96F, 1.87F, 1.5492F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3927F, 0.0F, 3.1416F));
        rod_b.addOrReplaceChild("r1099", CubeListBuilder.create()
            .texOffs(222, 214).addBox(-1.98F, -1.87F, -0.7745F, 3.96F, 1.87F, 1.5492F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3927F, 0.0F, -3.1416F));
        rod_b.addOrReplaceChild("r1100", CubeListBuilder.create()
            .texOffs(234, 214).addBox(-1.98F, -1.87F, -0.7745F, 3.96F, 1.87F, 1.5492F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.1781F, 0.0F, -3.1416F));
        rod_b.addOrReplaceChild("r1101", CubeListBuilder.create()
            .texOffs(246, 214).addBox(-1.98F, -1.87F, -0.7745F, 3.96F, 1.87F, 1.5492F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.9635F, 0.0F, -3.1416F));
        rod_b.addOrReplaceChild("r1102", CubeListBuilder.create()
            .texOffs(258, 214).addBox(-1.98F, -1.87F, -0.7745F, 3.96F, 1.87F, 1.5492F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.7489F, 0.0F, -3.1416F));
        rod_b.addOrReplaceChild("r1103", CubeListBuilder.create()
            .texOffs(475, 218).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(1.98F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        rod_b.addOrReplaceChild("r1104", CubeListBuilder.create()
            .texOffs(483, 218).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-1.98F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
    }

    private static void cylC(PartDefinition root) {
        PartDefinition cyl_c = root.addOrReplaceChild("cyl_c", CubeListBuilder.create()
            .texOffs(499, 218).addBox(-2.0F, -2.0F, -34.0F, 4.0F, 4.0F, 0.0F, N)
            .texOffs(275, 173).addBox(-2.5F, -2.5F, -34.2F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -50.0233F, -81.1272F, 1.5254F, 0.0F, 0.0F));
        cyl_c.addOrReplaceChild("r1105", CubeListBuilder.create()
            .texOffs(37, 178).addBox(-17.0F, -1.9F, -0.6173F, 34.0F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -17.0F, 0.3142F, -1.5708F, 0.0F));
        cyl_c.addOrReplaceChild("r1106", CubeListBuilder.create()
            .texOffs(108, 178).addBox(-17.0F, -1.9F, -0.6173F, 34.0F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -17.0F, 0.9425F, -1.5708F, 0.0F));
        cyl_c.addOrReplaceChild("r1107", CubeListBuilder.create()
            .texOffs(179, 178).addBox(-17.0F, -1.9F, -0.6173F, 34.0F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -17.0F, 1.5708F, -1.5708F, 0.0F));
        cyl_c.addOrReplaceChild("r1108", CubeListBuilder.create()
            .texOffs(250, 178).addBox(-17.0F, -1.9F, -0.6173F, 34.0F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -17.0F, 2.1991F, -1.5708F, 0.0F));
        cyl_c.addOrReplaceChild("r1109", CubeListBuilder.create()
            .texOffs(321, 178).addBox(-17.0F, -1.9F, -0.6173F, 34.0F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -17.0F, 2.8274F, -1.5708F, 0.0F));
        cyl_c.addOrReplaceChild("r1110", CubeListBuilder.create()
            .texOffs(37, 182).addBox(-17.0F, -1.9F, -0.6173F, 34.0F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -17.0F, -2.8274F, -1.5708F, 0.0F));
        cyl_c.addOrReplaceChild("r1111", CubeListBuilder.create()
            .texOffs(108, 182).addBox(-17.0F, -1.9F, -0.6173F, 34.0F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -17.0F, -2.1991F, -1.5708F, 0.0F));
        cyl_c.addOrReplaceChild("r1112", CubeListBuilder.create()
            .texOffs(179, 182).addBox(-17.0F, -1.9F, -0.6173F, 34.0F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -17.0F, -1.5708F, -1.5708F, 0.0F));
        cyl_c.addOrReplaceChild("r1113", CubeListBuilder.create()
            .texOffs(250, 182).addBox(-17.0F, -1.9F, -0.6173F, 34.0F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -17.0F, -0.9425F, -1.5708F, 0.0F));
        cyl_c.addOrReplaceChild("r1114", CubeListBuilder.create()
            .texOffs(321, 182).addBox(-17.0F, -1.9F, -0.6173F, 34.0F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -17.0F, -0.3142F, -1.5708F, 0.0F));
        cyl_c.addOrReplaceChild("r1115", CubeListBuilder.create()
            .texOffs(491, 218).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.0F, 3.1416F));
        cyl_c.addOrReplaceChild("r1116", CubeListBuilder.create()
            .texOffs(198, 222).addBox(-0.7311F, -2.25F, -0.8F, 1.4621F, 2.25F, 1.6F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -33.4F, 0.0F, 0.0F, 0.3142F));
        cyl_c.addOrReplaceChild("r1117", CubeListBuilder.create()
            .texOffs(205, 222).addBox(-0.7311F, -2.25F, -0.8F, 1.4621F, 2.25F, 1.6F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -33.4F, 0.0F, 0.0F, 0.9425F));
        cyl_c.addOrReplaceChild("r1118", CubeListBuilder.create()
            .texOffs(212, 222).addBox(-0.7311F, -2.25F, -0.8F, 1.4621F, 2.25F, 1.6F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -33.4F, 0.0F, 0.0F, 1.5708F));
        cyl_c.addOrReplaceChild("r1119", CubeListBuilder.create()
            .texOffs(219, 222).addBox(-0.7311F, -2.25F, -0.8F, 1.4621F, 2.25F, 1.6F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -33.4F, 0.0F, 0.0F, 2.1991F));
        cyl_c.addOrReplaceChild("r1120", CubeListBuilder.create()
            .texOffs(226, 222).addBox(-0.7311F, -2.25F, -0.8F, 1.4621F, 2.25F, 1.6F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -33.4F, 0.0F, 0.0F, 2.8274F));
        cyl_c.addOrReplaceChild("r1121", CubeListBuilder.create()
            .texOffs(233, 222).addBox(-0.7311F, -2.25F, -0.8F, 1.4621F, 2.25F, 1.6F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -33.4F, 0.0F, 0.0F, -2.8274F));
        cyl_c.addOrReplaceChild("r1122", CubeListBuilder.create()
            .texOffs(240, 222).addBox(-0.7311F, -2.25F, -0.8F, 1.4621F, 2.25F, 1.6F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -33.4F, 0.0F, 0.0F, -2.1991F));
        cyl_c.addOrReplaceChild("r1123", CubeListBuilder.create()
            .texOffs(247, 222).addBox(-0.7311F, -2.25F, -0.8F, 1.4621F, 2.25F, 1.6F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -33.4F, 0.0F, 0.0F, -1.5708F));
        cyl_c.addOrReplaceChild("r1124", CubeListBuilder.create()
            .texOffs(254, 222).addBox(-0.7311F, -2.25F, -0.8F, 1.4621F, 2.25F, 1.6F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -33.4F, 0.0F, 0.0F, -0.9425F));
        cyl_c.addOrReplaceChild("r1125", CubeListBuilder.create()
            .texOffs(261, 222).addBox(-0.7311F, -2.25F, -0.8F, 1.4621F, 2.25F, 1.6F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -33.4F, 0.0F, 0.0F, -0.3142F));
        cyl_c.addOrReplaceChild("r1126", CubeListBuilder.create()
            .texOffs(265, 173).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 0.0F, -32.6F, 3.1416F, 0.0F, 3.1416F));
        cyl_c.addOrReplaceChild("r1127", CubeListBuilder.create()
            .texOffs(121, 218).addBox(-1.71F, -1.805F, -0.7476F, 3.42F, 1.805F, 1.4953F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.7489F, 0.0F, 3.1416F));
        cyl_c.addOrReplaceChild("r1128", CubeListBuilder.create()
            .texOffs(131, 218).addBox(-1.71F, -1.805F, -0.7476F, 3.42F, 1.805F, 1.4953F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.9635F, 0.0F, 3.1416F));
        cyl_c.addOrReplaceChild("r1129", CubeListBuilder.create()
            .texOffs(141, 218).addBox(-1.71F, -1.805F, -0.7476F, 3.42F, 1.805F, 1.4953F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.1781F, 0.0F, 3.1416F));
        cyl_c.addOrReplaceChild("r1130", CubeListBuilder.create()
            .texOffs(151, 218).addBox(-1.71F, -1.805F, -0.7476F, 3.42F, 1.805F, 1.4953F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3927F, 0.0F, 3.1416F));
        cyl_c.addOrReplaceChild("r1131", CubeListBuilder.create()
            .texOffs(161, 218).addBox(-1.71F, -1.805F, -0.7476F, 3.42F, 1.805F, 1.4953F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3927F, 0.0F, -3.1416F));
        cyl_c.addOrReplaceChild("r1132", CubeListBuilder.create()
            .texOffs(181, 218).addBox(-1.71F, -1.805F, -0.7476F, 3.42F, 1.805F, 1.4953F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.9635F, 0.0F, -3.1416F));
        cyl_c.addOrReplaceChild("r1133", CubeListBuilder.create()
            .texOffs(191, 218).addBox(-1.71F, -1.805F, -0.7476F, 3.42F, 1.805F, 1.4953F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.7489F, 0.0F, -3.1416F));
        cyl_c.addOrReplaceChild("r1134", CubeListBuilder.create()
            .texOffs(0, 222).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(1.71F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        cyl_c.addOrReplaceChild("r1135", CubeListBuilder.create()
            .texOffs(8, 222).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-1.71F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        cyl_c.addOrReplaceChild("r1136", CubeListBuilder.create()
            .texOffs(258, 260).addBox(-15.0F, -0.28F, -0.28F, 30.0F, 0.56F, 0.56F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -2.4F, -17.0F, 0.0F, -1.5708F, 0.0F));
    }

    private static void rodC(PartDefinition root) {
        PartDefinition rod_c = root.addOrReplaceChild("rod_c", CubeListBuilder.create()
            .texOffs(331, 255).addBox(-1.25F, -1.25F, -33.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -0.3395F, -83.3861F, -1.6162F, 0.0F, 0.0F));
        rod_c.addOrReplaceChild("r1137", CubeListBuilder.create()
            .texOffs(76, 258).addBox(-16.2F, -1.045F, -0.4329F, 32.4F, 1.045F, 0.8657F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -16.8F, 0.3927F, -1.5708F, 0.0F));
        rod_c.addOrReplaceChild("r1138", CubeListBuilder.create()
            .texOffs(143, 258).addBox(-16.2F, -1.045F, -0.4329F, 32.4F, 1.045F, 0.8657F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -16.8F, 1.1781F, -1.5708F, 0.0F));
        rod_c.addOrReplaceChild("r1139", CubeListBuilder.create()
            .texOffs(210, 258).addBox(-16.2F, -1.045F, -0.4329F, 32.4F, 1.045F, 0.8657F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -16.8F, 1.9635F, -1.5708F, 0.0F));
        rod_c.addOrReplaceChild("r1140", CubeListBuilder.create()
            .texOffs(277, 258).addBox(-16.2F, -1.045F, -0.4329F, 32.4F, 1.045F, 0.8657F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -16.8F, 2.7489F, -1.5708F, 0.0F));
        rod_c.addOrReplaceChild("r1141", CubeListBuilder.create()
            .texOffs(344, 259).addBox(-16.2F, -1.045F, -0.4329F, 32.4F, 1.045F, 0.8657F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -16.8F, -2.7489F, -1.5708F, 0.0F));
        rod_c.addOrReplaceChild("r1142", CubeListBuilder.create()
            .texOffs(411, 259).addBox(-16.2F, -1.045F, -0.4329F, 32.4F, 1.045F, 0.8657F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -16.8F, -1.9635F, -1.5708F, 0.0F));
        rod_c.addOrReplaceChild("r1143", CubeListBuilder.create()
            .texOffs(0, 260).addBox(-16.2F, -1.045F, -0.4329F, 32.4F, 1.045F, 0.8657F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -16.8F, -1.1781F, -1.5708F, 0.0F));
        rod_c.addOrReplaceChild("r1144", CubeListBuilder.create()
            .texOffs(67, 260).addBox(-16.2F, -1.045F, -0.4329F, 32.4F, 1.045F, 0.8657F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -16.8F, -0.3927F, -1.5708F, 0.0F));
        rod_c.addOrReplaceChild("r1145", CubeListBuilder.create()
            .texOffs(326, 255).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 0.0F, -0.6F, 3.1416F, 0.0F, 3.1416F));
        rod_c.addOrReplaceChild("r1146", CubeListBuilder.create()
            .texOffs(163, 250).addBox(-1.71F, -1.615F, -0.669F, 3.42F, 1.615F, 1.3379F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.7489F, 0.0F, 3.1416F));
        rod_c.addOrReplaceChild("r1147", CubeListBuilder.create()
            .texOffs(173, 250).addBox(-1.71F, -1.615F, -0.669F, 3.42F, 1.615F, 1.3379F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.9635F, 0.0F, 3.1416F));
        rod_c.addOrReplaceChild("r1148", CubeListBuilder.create()
            .texOffs(183, 250).addBox(-1.71F, -1.615F, -0.669F, 3.42F, 1.615F, 1.3379F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.1781F, 0.0F, 3.1416F));
        rod_c.addOrReplaceChild("r1149", CubeListBuilder.create()
            .texOffs(193, 252).addBox(-1.71F, -1.615F, -0.669F, 3.42F, 1.615F, 1.3379F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3927F, 0.0F, 3.1416F));
        rod_c.addOrReplaceChild("r1150", CubeListBuilder.create()
            .texOffs(203, 252).addBox(-1.71F, -1.615F, -0.669F, 3.42F, 1.615F, 1.3379F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3927F, 0.0F, -3.1416F));
        rod_c.addOrReplaceChild("r1151", CubeListBuilder.create()
            .texOffs(213, 252).addBox(-1.71F, -1.615F, -0.669F, 3.42F, 1.615F, 1.3379F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.1781F, 0.0F, -3.1416F));
        rod_c.addOrReplaceChild("r1152", CubeListBuilder.create()
            .texOffs(223, 252).addBox(-1.71F, -1.615F, -0.669F, 3.42F, 1.615F, 1.3379F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.9635F, 0.0F, -3.1416F));
        rod_c.addOrReplaceChild("r1153", CubeListBuilder.create()
            .texOffs(233, 252).addBox(-1.71F, -1.615F, -0.669F, 3.42F, 1.615F, 1.3379F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.7489F, 0.0F, -3.1416F));
        rod_c.addOrReplaceChild("r1154", CubeListBuilder.create()
            .texOffs(268, 222).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(1.71F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        rod_c.addOrReplaceChild("r1155", CubeListBuilder.create()
            .texOffs(275, 222).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(-1.71F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
    }
}
