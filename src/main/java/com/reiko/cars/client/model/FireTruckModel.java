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
 * Fire Truck: the same model as {@code blockbench/fire_truck.bbmodel}. Both are written, with the texture
 * {@code textures/entity/car/fire_truck.png}, by {@code tools/models/build.py fire_truck}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link CarModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class FireTruckModel {
    private static final Set<Direction> D = EnumSet.of(Direction.DOWN);
    private static final Set<Direction> EU = EnumSet.of(Direction.EAST, Direction.UP);
    private static final Set<Direction> N = EnumSet.of(Direction.NORTH);
    private static final Set<Direction> NED = EnumSet.of(Direction.NORTH, Direction.EAST, Direction.DOWN);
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
    private static final Set<Direction> NWD = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.DOWN);
    private static final Set<Direction> NWDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWE = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> NWED = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NWEDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWEU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> NWU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.UP);
    private static final Set<Direction> S = EnumSet.of(Direction.SOUTH);
    private static final Set<Direction> SD = EnumSet.of(Direction.SOUTH, Direction.DOWN);
    private static final Set<Direction> SDU = EnumSet.of(Direction.SOUTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SE = EnumSet.of(Direction.SOUTH, Direction.EAST);
    private static final Set<Direction> SED = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> SEDU = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SEU = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.UP);
    private static final Set<Direction> SU = EnumSet.of(Direction.SOUTH, Direction.UP);
    private static final Set<Direction> SWD = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN);
    private static final Set<Direction> SWDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWE = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> SWED = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> SWEDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWEU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> SWU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.UP);
    private static final Set<Direction> WED = EnumSet.of(Direction.WEST, Direction.EAST, Direction.DOWN);

    private FireTruckModel() {
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        body(root);
        trim(root);
        trim2(root);
        trim3(root);
        trim4(root);
        trim5(root);
        lights(root);
        signalL(root);
        beaconA(root);
        signalR(root);
        beaconB(root);
        wheelFl(root);
        wheelFr(root);
        wheelRl(root);
        wheelRr(root);
        wheelRl2(root);
        wheelRr2(root);
        ladder(root);
        return LayerDefinition.create(mesh, 512, 512);
    }

    private static void body(PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(230, 163).addBox(-15.4F, -20.0F, -60.6F, 30.8F, 8.8F, 0.0F, N)
            .texOffs(445, 171).addBox(-15.4F, -28.4F, -60.6F, 30.8F, 8.4F, 0.0F, N)
            .texOffs(350, 269).addBox(-15.4F, -30.4F, -60.6F, 30.8F, 2.0F, 0.0F, N)
            .texOffs(387, 94).addBox(-18.0F, -26.0F, -4.0F, 36.0F, 14.8F, 0.0F, N)
            .texOffs(89, 66).addBox(-18.0F, -43.0F, -4.0F, 36.0F, 17.0F, 0.0F, N), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(96, 287).addBox(-1.5423F, -0.9388F, 0.0F, 3.0846F, 1.8775F, 0.0F, N), PartPose.offsetAndRotation(-15.9F, -10.3F, -59.9F, 0.2883F, 0.635F, 0.0F));
        body.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(103, 287).addBox(-1.5423F, -0.9388F, 0.0F, 3.0846F, 1.8775F, 0.0F, N), PartPose.offsetAndRotation(15.9F, -10.3F, -59.9F, 0.2883F, -0.635F, 0.0F));
        body.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(42, 258).addBox(-4.4F, -1.18F, 0.0F, 8.8F, 2.3601F, 0.0F, N), PartPose.offsetAndRotation(-16.35F, -15.6F, -59.9F, 0.635F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(60, 258).addBox(-4.4F, -1.18F, 0.0F, 8.8F, 2.3601F, 0.0F, N), PartPose.offsetAndRotation(16.35F, -15.6F, -59.9F, -0.635F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(132, 258).addBox(-4.2F, -1.18F, 0.0F, 8.4F, 2.3601F, 0.0F, N), PartPose.offsetAndRotation(-16.35F, -24.2F, -59.9F, 0.635F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(149, 258).addBox(-4.2F, -1.18F, 0.0F, 8.4F, 2.3601F, 0.0F, N), PartPose.offsetAndRotation(16.35F, -24.2F, -59.9F, -0.635F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(234, 258).addBox(-1.3411F, -1.007F, 0.0F, 2.6821F, 2.014F, 0.0F, N), PartPose.offsetAndRotation(-16.15F, -29.4F, -59.9F, -0.1181F, 0.635F, 0.0F));
        body.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(240, 258).addBox(-1.3411F, -1.007F, 0.0F, 2.6821F, 2.014F, 0.0F, N), PartPose.offsetAndRotation(16.15F, -29.4F, -59.9F, -0.1181F, -0.635F, 0.0F));
        body.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(327, 288).addBox(-1.4633F, -0.9994F, 0.0F, 2.9266F, 1.9988F, 0.0F, N), PartPose.offsetAndRotation(-17.2F, -10.3F, -57.9F, 0.4498F, 1.3078F, 0.0F));
        body.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(333, 288).addBox(-1.4633F, -0.9994F, 0.0F, 2.9266F, 1.9988F, 0.0F, N), PartPose.offsetAndRotation(17.2F, -10.3F, -57.9F, 0.4498F, -1.3078F, 0.0F));
        body.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(78, 258).addBox(-4.4F, -1.3463F, 0.0F, 8.8F, 2.6926F, 0.0F, N), PartPose.offsetAndRotation(-17.65F, -15.6F, -57.9F, 1.3078F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(96, 258).addBox(-4.4F, -1.3463F, 0.0F, 8.8F, 2.6926F, 0.0F, N), PartPose.offsetAndRotation(17.65F, -15.6F, -57.9F, -1.3078F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(166, 258).addBox(-4.2F, -1.3463F, 0.0F, 8.4F, 2.6926F, 0.0F, N), PartPose.offsetAndRotation(-17.65F, -24.2F, -57.9F, 1.3078F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(183, 258).addBox(-4.2F, -1.3463F, 0.0F, 8.4F, 2.6926F, 0.0F, N), PartPose.offsetAndRotation(17.65F, -24.2F, -57.9F, -1.3078F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(246, 258).addBox(-1.3983F, -1.0185F, 0.0F, 2.7966F, 2.037F, 0.0F, N), PartPose.offsetAndRotation(-17.45F, -29.4F, -57.9F, -0.1908F, 1.3078F, 0.0F));
        body.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(252, 258).addBox(-1.3983F, -1.0185F, 0.0F, 2.7966F, 2.037F, 0.0F, N), PartPose.offsetAndRotation(17.45F, -29.4F, -57.9F, -0.1908F, -1.3078F, 0.0F));
        body.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(207, 255).addBox(-5.075F, -1.0062F, 0.0F, 10.15F, 2.0125F, 0.0F, N), PartPose.offsetAndRotation(-17.55F, -10.3F, -51.525F, 0.4636F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(228, 255).addBox(-5.075F, -1.0062F, 0.0F, 10.15F, 2.0125F, 0.0F, N), PartPose.offsetAndRotation(17.55F, -10.3F, -51.525F, 0.4636F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(0, 167).addBox(-5.075F, -4.4F, 0.0F, 10.15F, 8.8F, 0.0F, N), PartPose.offsetAndRotation(-18.0F, -15.6F, -51.525F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(362, 172).addBox(-5.075F, -4.4F, 0.0F, 10.15F, 8.8F, 0.0F, N), PartPose.offsetAndRotation(18.0F, -15.6F, -51.525F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(383, 172).addBox(-5.075F, -4.2F, 0.0F, 10.15F, 8.4F, 0.0F, N), PartPose.offsetAndRotation(-18.0F, -24.2F, -51.525F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(404, 172).addBox(-5.075F, -4.2F, 0.0F, 10.15F, 8.4F, 0.0F, N), PartPose.offsetAndRotation(18.0F, -24.2F, -51.525F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(249, 255).addBox(-5.075F, -1.0198F, 0.0F, 10.15F, 2.0396F, 0.0F, N), PartPose.offsetAndRotation(-17.8F, -29.4F, -51.525F, -0.1974F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(270, 255).addBox(-5.075F, -1.0198F, 0.0F, 10.15F, 2.0396F, 0.0F, N), PartPose.offsetAndRotation(17.8F, -29.4F, -51.525F, -0.1974F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(21, 173).addBox(-5.075F, -4.4F, 0.0F, 10.15F, 8.8F, 0.0F, N), PartPose.offsetAndRotation(-18.0F, -15.6F, -41.375F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(42, 173).addBox(-5.075F, -4.4F, 0.0F, 10.15F, 8.8F, 0.0F, N), PartPose.offsetAndRotation(18.0F, -15.6F, -41.375F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(63, 173).addBox(-5.075F, -4.2F, 0.0F, 10.15F, 8.4F, 0.0F, N), PartPose.offsetAndRotation(-18.0F, -24.2F, -41.375F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(84, 173).addBox(-5.075F, -4.2F, 0.0F, 10.15F, 8.4F, 0.0F, N), PartPose.offsetAndRotation(18.0F, -24.2F, -41.375F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(333, 255).addBox(-5.075F, -1.0198F, 0.0F, 10.15F, 2.0396F, 0.0F, N), PartPose.offsetAndRotation(-17.8F, -29.4F, -41.375F, -0.1974F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(354, 255).addBox(-5.075F, -1.0198F, 0.0F, 10.15F, 2.0396F, 0.0F, N), PartPose.offsetAndRotation(17.8F, -29.4F, -41.375F, -0.1974F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(375, 255).addBox(-5.075F, -1.0062F, 0.0F, 10.15F, 2.0125F, 0.0F, N), PartPose.offsetAndRotation(-17.55F, -10.3F, -31.225F, 0.4636F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(396, 255).addBox(-5.075F, -1.0062F, 0.0F, 10.15F, 2.0125F, 0.0F, N), PartPose.offsetAndRotation(17.55F, -10.3F, -31.225F, 0.4636F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(105, 173).addBox(-5.075F, -4.4F, 0.0F, 10.15F, 8.8F, 0.0F, N), PartPose.offsetAndRotation(-18.0F, -15.6F, -31.225F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(126, 173).addBox(-5.075F, -4.4F, 0.0F, 10.15F, 8.8F, 0.0F, N), PartPose.offsetAndRotation(18.0F, -15.6F, -31.225F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(147, 173).addBox(-5.075F, -4.2F, 0.0F, 10.15F, 8.4F, 0.0F, N), PartPose.offsetAndRotation(-18.0F, -24.2F, -31.225F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(168, 173).addBox(-5.075F, -4.2F, 0.0F, 10.15F, 8.4F, 0.0F, N), PartPose.offsetAndRotation(18.0F, -24.2F, -31.225F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(417, 255).addBox(-5.075F, -1.0198F, 0.0F, 10.15F, 2.0396F, 0.0F, N), PartPose.offsetAndRotation(-17.8F, -29.4F, -31.225F, -0.1974F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(438, 257).addBox(-5.075F, -1.0198F, 0.0F, 10.15F, 2.0396F, 0.0F, N), PartPose.offsetAndRotation(17.8F, -29.4F, -31.225F, -0.1974F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(459, 257).addBox(-5.075F, -1.0062F, 0.0F, 10.15F, 2.0125F, 0.0F, N), PartPose.offsetAndRotation(-17.55F, -10.3F, -21.075F, 0.4636F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(480, 257).addBox(-5.075F, -1.0062F, 0.0F, 10.15F, 2.0125F, 0.0F, N), PartPose.offsetAndRotation(17.55F, -10.3F, -21.075F, 0.4636F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(189, 173).addBox(-5.075F, -4.4F, 0.0F, 10.15F, 8.8F, 0.0F, N), PartPose.offsetAndRotation(-18.0F, -15.6F, -21.075F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(0, 176).addBox(-5.075F, -4.4F, 0.0F, 10.15F, 8.8F, 0.0F, N), PartPose.offsetAndRotation(18.0F, -15.6F, -21.075F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(425, 180).addBox(-5.075F, -4.2F, 0.0F, 10.15F, 8.4F, 0.0F, N), PartPose.offsetAndRotation(-18.0F, -24.2F, -21.075F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(446, 180).addBox(-5.075F, -4.2F, 0.0F, 10.15F, 8.4F, 0.0F, N), PartPose.offsetAndRotation(18.0F, -24.2F, -21.075F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(0, 258).addBox(-5.075F, -1.0198F, 0.0F, 10.15F, 2.0396F, 0.0F, N), PartPose.offsetAndRotation(-17.8F, -29.4F, -21.075F, -0.1974F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(21, 258).addBox(-5.075F, -1.0198F, 0.0F, 10.15F, 2.0396F, 0.0F, N), PartPose.offsetAndRotation(17.8F, -29.4F, -21.075F, -0.1974F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(0, 269).addBox(-18.0F, -0.9F, 0.0F, 36.0F, 1.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -10.3F, -16.0F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(30, 164).addBox(-18.0F, -4.4F, 0.0F, 36.0F, 8.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -15.6F, -16.0F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(102, 164).addBox(-18.0F, -4.2F, 0.0F, 36.0F, 8.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -24.2F, -16.0F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(72, 269).addBox(-18.0F, -1.0F, 0.0F, 36.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -29.4F, -16.0F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(143, 140).addBox(-11.206F, -6.23F, 0.0F, 19.0101F, 11.05F, 0.0F, N), PartPose.offsetAndRotation(17.3783F, -37.0F, -55.38F, -1.5708F, 0.0F, 1.5382F));
        body.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(182, 140).addBox(-7.8041F, -6.23F, 0.0F, 19.0101F, 11.05F, 0.0F, N), PartPose.offsetAndRotation(-17.3783F, -37.0F, -55.38F, -1.5708F, 0.0F, -1.5382F));
        body.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(221, 140).addBox(-9.505F, -5.525F, 0.0F, 19.0101F, 11.05F, 0.0F, N), PartPose.offsetAndRotation(17.3228F, -38.7F, -43.625F, 1.5708F, 0.0F, -1.6034F));
        body.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(30, 141).addBox(-9.5051F, -5.525F, 0.0F, 19.0101F, 11.05F, 0.0F, N), PartPose.offsetAndRotation(-17.3228F, -38.7F, -43.625F, -1.5708F, 0.0F, -1.5382F));
        body.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(69, 141).addBox(-9.505F, -5.525F, 0.0F, 19.0101F, 11.05F, 0.0F, N), PartPose.offsetAndRotation(17.3228F, -38.7F, -32.575F, 1.5708F, 0.0F, -1.6034F));
        body.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(454, 149).addBox(-9.5051F, -5.525F, 0.0F, 19.0101F, 11.05F, 0.0F, N), PartPose.offsetAndRotation(-17.3228F, -38.7F, -32.575F, -1.5708F, 0.0F, -1.5382F));
        body.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(302, 150).addBox(-7.8042F, -6.47F, 0.0F, 19.0101F, 11.05F, 0.0F, N), PartPose.offsetAndRotation(17.3783F, -37.0F, -20.58F, 1.5708F, 0.0F, -1.6034F));
        body.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(341, 150).addBox(-11.2059F, -6.47F, 0.0F, 19.0101F, 11.05F, 0.0F, N), PartPose.offsetAndRotation(-17.3783F, -37.0F, -20.58F, 1.5708F, 0.0F, 1.6034F));
        body.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(380, 271).addBox(-9.0449F, -0.7935F, 0.0F, 18.0898F, 1.587F, 0.0F, N), PartPose.offsetAndRotation(16.8065F, -39.2F, -59.3F, 0.0F, 0.0997F, 1.5708F));
        body.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(417, 272).addBox(-9.0449F, -0.7935F, 0.0F, 18.0898F, 1.587F, 0.0F, N), PartPose.offsetAndRotation(-16.8065F, -39.2F, -59.3F, 0.0F, 0.0997F, 1.5708F));
        body.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(0, 273).addBox(-9.005F, -0.7935F, 0.0F, 18.01F, 1.587F, 0.0F, N), PartPose.offsetAndRotation(-16.8065F, -39.2F, -16.3F, -3.1416F, -0.0333F, 1.5708F));
        body.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(232, 226).addBox(-4.575F, -2.1633F, 0.0F, 9.15F, 4.3267F, 0.0F, N), PartPose.offsetAndRotation(-15.8F, -50.4F, -51.225F, -0.588F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(251, 226).addBox(-4.575F, -2.1633F, 0.0F, 9.15F, 4.3267F, 0.0F, N), PartPose.offsetAndRotation(15.8F, -50.4F, -51.225F, -0.588F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(310, 244).addBox(-4.575F, -1.6155F, 0.0F, 9.15F, 3.2311F, 0.0F, N), PartPose.offsetAndRotation(-13.1F, -52.8F, -51.225F, -1.1903F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(329, 247).addBox(-4.575F, -1.6155F, 0.0F, 9.15F, 3.2311F, 0.0F, N), PartPose.offsetAndRotation(13.1F, -52.8F, -51.225F, -1.1903F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(452, 161).addBox(-11.6F, -4.575F, 0.0F, 23.2F, 9.15F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -53.4F, -51.225F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(270, 226).addBox(-4.575F, -2.1633F, 0.0F, 9.15F, 4.3267F, 0.0F, N), PartPose.offsetAndRotation(-15.8F, -50.4F, -42.075F, -0.588F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(289, 226).addBox(-4.575F, -2.1633F, 0.0F, 9.15F, 4.3267F, 0.0F, N), PartPose.offsetAndRotation(15.8F, -50.4F, -42.075F, -0.588F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(348, 247).addBox(-4.575F, -1.6155F, 0.0F, 9.15F, 3.2311F, 0.0F, N), PartPose.offsetAndRotation(-13.1F, -52.8F, -42.075F, -1.1903F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(367, 247).addBox(-4.575F, -1.6155F, 0.0F, 9.15F, 3.2311F, 0.0F, N), PartPose.offsetAndRotation(13.1F, -52.8F, -42.075F, -1.1903F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(295, 162).addBox(-11.6F, -4.575F, 0.0F, 23.2F, 9.15F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -53.4F, -42.075F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(308, 226).addBox(-4.575F, -2.1633F, 0.0F, 9.15F, 4.3267F, 0.0F, N), PartPose.offsetAndRotation(-15.8F, -50.4F, -32.925F, -0.588F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(327, 226).addBox(-4.575F, -2.1633F, 0.0F, 9.15F, 4.3267F, 0.0F, N), PartPose.offsetAndRotation(15.8F, -50.4F, -32.925F, -0.588F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(386, 247).addBox(-4.575F, -1.6155F, 0.0F, 9.15F, 3.2311F, 0.0F, N), PartPose.offsetAndRotation(-13.1F, -52.8F, -32.925F, -1.1903F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(405, 247).addBox(-4.575F, -1.6155F, 0.0F, 9.15F, 3.2311F, 0.0F, N), PartPose.offsetAndRotation(13.1F, -52.8F, -32.925F, -1.1903F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(342, 162).addBox(-11.6F, -4.575F, 0.0F, 23.2F, 9.15F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -53.4F, -32.925F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(346, 226).addBox(-4.575F, -2.1633F, 0.0F, 9.15F, 4.3267F, 0.0F, N), PartPose.offsetAndRotation(-15.8F, -50.4F, -23.775F, -0.588F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(365, 226).addBox(-4.575F, -2.1633F, 0.0F, 9.15F, 4.3267F, 0.0F, N), PartPose.offsetAndRotation(15.8F, -50.4F, -23.775F, -0.588F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(424, 247).addBox(-4.575F, -1.6155F, 0.0F, 9.15F, 3.2311F, 0.0F, N), PartPose.offsetAndRotation(-13.1F, -52.8F, -23.775F, -1.1903F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(443, 247).addBox(-4.575F, -1.6155F, 0.0F, 9.15F, 3.2311F, 0.0F, N), PartPose.offsetAndRotation(13.1F, -52.8F, -23.775F, -1.1903F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(389, 162).addBox(-11.6F, -4.575F, 0.0F, 23.2F, 9.15F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -53.4F, -23.775F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(344, 198).addBox(-17.0F, -2.9069F, 0.0F, 34.0F, 5.8138F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -50.8F, -57.1F, -0.4636F, 0.0F, 0.0F));
        body.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(501, 254).addBox(-2.3019F, -0.7047F, 0.0F, 5.3404F, 2.1141F, 0.0F, N), PartPose.offsetAndRotation(16.2F, -49.6667F, -56.6667F, 1.4733F, -0.5085F, -2.1112F));
        body.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(17, 285).addBox(-3.5876F, -1.0418F, 0.0F, 7.9347F, 1.5627F, 0.0F, N), PartPose.offsetAndRotation(14.4F, -51.2667F, -56.6667F, -0.6785F, 0.3338F, 0.7665F));
        body.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(501, 257).addBox(-3.0385F, -0.7047F, 0.0F, 5.3404F, 2.1141F, 0.0F, N), PartPose.offsetAndRotation(-16.2F, -49.6667F, -56.6667F, 1.4733F, 0.5085F, 2.1112F));
        body.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(33, 285).addBox(-4.3471F, -1.0418F, 0.0F, 7.9347F, 1.5627F, 0.0F, N), PartPose.offsetAndRotation(-14.4F, -51.2667F, -56.6667F, -0.6785F, -0.3338F, -0.7665F));
        body.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(14, 199).addBox(-17.0F, -2.9069F, 0.0F, 34.0F, 5.8138F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -50.8F, -17.9F, 2.6779F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(212, 258).addBox(-3.0385F, -0.7047F, 0.0F, 5.3404F, 2.1141F, 0.0F, N), PartPose.offsetAndRotation(16.2F, -49.6667F, -18.3333F, -1.6683F, -0.5085F, 1.0304F));
        body.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(49, 285).addBox(-4.3471F, -1.0418F, 0.0F, 7.9347F, 1.5627F, 0.0F, N), PartPose.offsetAndRotation(14.4F, -51.2667F, -18.3333F, 2.4631F, 0.3338F, -2.3751F));
        body.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(223, 258).addBox(-2.3019F, -0.7047F, 0.0F, 5.3404F, 2.1141F, 0.0F, N), PartPose.offsetAndRotation(-16.2F, -49.6667F, -18.3333F, -1.6683F, 0.5085F, -1.0304F));
        body.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(65, 285).addBox(-3.5876F, -1.0418F, 0.0F, 7.9347F, 1.5627F, 0.0F, N), PartPose.offsetAndRotation(-14.4F, -51.2667F, -18.3333F, 2.4631F, -0.3338F, 2.3751F));
        body.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(89, 29).addBox(-17.6F, -9.005F, 0.0F, 35.2F, 18.01F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -39.2F, -16.3F, 3.1083F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(212, 127).addBox(-7.4F, -6.04F, 0.0F, 14.8F, 12.08F, 0.0F, N), PartPose.offsetAndRotation(-18.0F, -18.6F, 2.04F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(242, 127).addBox(-7.4F, -6.04F, 0.0F, 14.8F, 12.08F, 0.0F, N), PartPose.offsetAndRotation(18.0F, -18.6F, 2.04F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(232, 114).addBox(-8.5F, -6.04F, 0.0F, 17.0F, 12.08F, 0.0F, N), PartPose.offsetAndRotation(-18.0F, -34.5F, 2.04F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(266, 114).addBox(-8.5F, -6.04F, 0.0F, 17.0F, 12.08F, 0.0F, N), PartPose.offsetAndRotation(18.0F, -34.5F, 2.04F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(34, 128).addBox(-7.4F, -6.04F, 0.0F, 14.8F, 12.08F, 0.0F, N), PartPose.offsetAndRotation(-18.0F, -18.6F, 14.12F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(64, 128).addBox(-7.4F, -6.04F, 0.0F, 14.8F, 12.08F, 0.0F, N), PartPose.offsetAndRotation(18.0F, -18.6F, 14.12F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(0, 118).addBox(-8.5F, -6.04F, 0.0F, 17.0F, 12.08F, 0.0F, N), PartPose.offsetAndRotation(-18.0F, -34.5F, 14.12F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(478, 123).addBox(-8.5F, -6.04F, 0.0F, 17.0F, 12.08F, 0.0F, N), PartPose.offsetAndRotation(18.0F, -34.5F, 14.12F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(94, 128).addBox(-7.4F, -6.04F, 0.0F, 14.8F, 12.08F, 0.0F, N), PartPose.offsetAndRotation(-18.0F, -18.6F, 26.2F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(0, 131).addBox(-7.4F, -6.04F, 0.0F, 14.8F, 12.08F, 0.0F, N), PartPose.offsetAndRotation(18.0F, -18.6F, 26.2F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(355, 124).addBox(-8.5F, -6.04F, 0.0F, 17.0F, 12.08F, 0.0F, N), PartPose.offsetAndRotation(-18.0F, -34.5F, 26.2F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(389, 124).addBox(-8.5F, -6.04F, 0.0F, 17.0F, 12.08F, 0.0F, N), PartPose.offsetAndRotation(18.0F, -34.5F, 26.2F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(457, 136).addBox(-7.4F, -6.04F, 0.0F, 14.8F, 12.08F, 0.0F, N), PartPose.offsetAndRotation(-18.0F, -18.6F, 38.28F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(334, 137).addBox(-7.4F, -6.04F, 0.0F, 14.8F, 12.08F, 0.0F, N), PartPose.offsetAndRotation(18.0F, -18.6F, 38.28F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(423, 124).addBox(-8.5F, -6.04F, 0.0F, 17.0F, 12.08F, 0.0F, N), PartPose.offsetAndRotation(-18.0F, -34.5F, 38.28F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(300, 125).addBox(-8.5F, -6.04F, 0.0F, 17.0F, 12.08F, 0.0F, N), PartPose.offsetAndRotation(18.0F, -34.5F, 38.28F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(364, 137).addBox(-7.4F, -6.04F, 0.0F, 14.8F, 12.08F, 0.0F, N), PartPose.offsetAndRotation(-18.0F, -18.6F, 50.36F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(394, 137).addBox(-7.4F, -6.04F, 0.0F, 14.8F, 12.08F, 0.0F, N), PartPose.offsetAndRotation(18.0F, -18.6F, 50.36F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(144, 127).addBox(-8.5F, -6.04F, 0.0F, 17.0F, 12.08F, 0.0F, N), PartPose.offsetAndRotation(-18.0F, -34.5F, 50.36F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(178, 127).addBox(-8.5F, -6.04F, 0.0F, 17.0F, 12.08F, 0.0F, N), PartPose.offsetAndRotation(18.0F, -34.5F, 50.36F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(322, 63).addBox(0.0F, -11.0F, -44.0F, 17.4F, 15.0F, 1.4F, NSEU)
            .texOffs(233, 66).addBox(0.0F, -26.25F, -44.0F, 17.4F, 15.25F, 1.4F, NSE)
            .texOffs(271, 66).addBox(0.0F, -41.25F, -44.0F, 17.4F, 15.0F, 1.4F, NSE)
            .texOffs(0, 70).addBox(0.0F, -56.4F, -44.0F, 17.4F, 15.15F, 1.4F, NSED)
            .texOffs(38, 70).addBox(-17.4F, -11.0F, -44.0F, 17.4F, 15.0F, 1.4F, NSWU)
            .texOffs(360, 77).addBox(-17.4F, -26.25F, -44.0F, 17.4F, 15.25F, 1.4F, NSW)
            .texOffs(398, 77).addBox(-17.4F, -41.25F, -44.0F, 17.4F, 15.0F, 1.4F, NSW)
            .texOffs(436, 77).addBox(-17.4F, -56.4F, -44.0F, 17.4F, 15.15F, 1.4F, NSWD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(63, 99).addBox(-18.0F, -7.4F, 0.0F, 36.0F, 14.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -18.6F, 56.4F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(161, 66).addBox(-18.0F, -8.5F, 0.0F, 36.0F, 17.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -34.5F, 56.4F, 3.1416F, 0.0F, 3.1416F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(144, 269).addBox(-18.0F, -11.2F, -4.0F, 36.0F, 1.2F, 0.0F, N)
            .texOffs(439, 290).addBox(-18.0F, -44.0F, -4.0F, 36.0F, 1.0F, 0.0F, N), PartPose.ZERO);
        body_detail.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(152, 271).addBox(-9.0496F, -0.3F, -0.3F, 18.0993F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(17.1265F, -39.2F, -59.3F, -1.5708F, 0.0996F, 1.5382F));
        body_detail.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(190, 271).addBox(-9.0497F, -0.3F, -0.3F, 18.0993F, 0.6F, 0.6F, NSWEU), PartPose.offsetAndRotation(-17.1265F, -39.2F, -59.3F, -1.5708F, 0.0996F, 1.6034F));
        body_detail.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(228, 271).addBox(-9.0098F, -0.3F, -0.3F, 18.0196F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(17.1265F, -39.2F, -16.3F, -1.5708F, -0.0333F, 1.5382F));
        body_detail.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(266, 271).addBox(-9.0098F, -0.3F, -0.3F, 18.0196F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-17.1265F, -39.2F, -16.3F, -1.5708F, -0.0333F, 1.6034F));
        body_detail.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(217, 277).addBox(-6.04F, -0.6708F, 0.0F, 12.08F, 1.3416F, 0.0F, N), PartPose.offsetAndRotation(-17.7F, -10.6F, 2.04F, 0.4636F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(242, 277).addBox(-6.04F, -0.6708F, 0.0F, 12.08F, 1.3416F, 0.0F, N), PartPose.offsetAndRotation(17.7F, -10.6F, 2.04F, 0.4636F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(267, 277).addBox(-6.04F, -0.6403F, 0.0F, 12.08F, 1.2806F, 0.0F, N), PartPose.offsetAndRotation(-17.6F, -43.5F, 2.04F, -0.6747F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(292, 277).addBox(-6.04F, -0.6403F, 0.0F, 12.08F, 1.2806F, 0.0F, N), PartPose.offsetAndRotation(17.6F, -43.5F, 2.04F, -0.6747F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(317, 277).addBox(-6.04F, -0.6708F, 0.0F, 12.08F, 1.3416F, 0.0F, N), PartPose.offsetAndRotation(-17.7F, -10.6F, 14.12F, 0.4636F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(342, 277).addBox(-6.04F, -0.6708F, 0.0F, 12.08F, 1.3416F, 0.0F, N), PartPose.offsetAndRotation(17.7F, -10.6F, 14.12F, 0.4636F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(367, 278).addBox(-6.04F, -0.6403F, 0.0F, 12.08F, 1.2806F, 0.0F, N), PartPose.offsetAndRotation(-17.6F, -43.5F, 14.12F, -0.6747F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(392, 278).addBox(-6.04F, -0.6403F, 0.0F, 12.08F, 1.2806F, 0.0F, N), PartPose.offsetAndRotation(17.6F, -43.5F, 14.12F, -0.6747F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(467, 278).addBox(-6.04F, -0.6403F, 0.0F, 12.08F, 1.2806F, 0.0F, N), PartPose.offsetAndRotation(-17.6F, -43.5F, 26.2F, -0.6747F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(0, 279).addBox(-6.04F, -0.6403F, 0.0F, 12.08F, 1.2806F, 0.0F, N), PartPose.offsetAndRotation(17.6F, -43.5F, 26.2F, -0.6747F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(75, 279).addBox(-6.04F, -0.6403F, 0.0F, 12.08F, 1.2806F, 0.0F, N), PartPose.offsetAndRotation(-17.6F, -43.5F, 38.28F, -0.6747F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(100, 279).addBox(-6.04F, -0.6403F, 0.0F, 12.08F, 1.2806F, 0.0F, N), PartPose.offsetAndRotation(17.6F, -43.5F, 38.28F, -0.6747F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(125, 279).addBox(-6.04F, -0.6708F, 0.0F, 12.08F, 1.3416F, 0.0F, N), PartPose.offsetAndRotation(-17.7F, -10.6F, 50.36F, 0.4636F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(150, 279).addBox(-6.04F, -0.6708F, 0.0F, 12.08F, 1.3416F, 0.0F, N), PartPose.offsetAndRotation(17.7F, -10.6F, 50.36F, 0.4636F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(175, 279).addBox(-6.04F, -0.6403F, 0.0F, 12.08F, 1.2806F, 0.0F, N), PartPose.offsetAndRotation(-17.6F, -43.5F, 50.36F, -0.6747F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(200, 279).addBox(-6.04F, -0.6403F, 0.0F, 12.08F, 1.2806F, 0.0F, N), PartPose.offsetAndRotation(17.6F, -43.5F, 50.36F, -0.6747F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(216, 269).addBox(-18.0F, -0.6F, 0.0F, 36.0F, 1.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -10.6F, 56.4F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(208, 291).addBox(-18.0F, -0.5F, 0.0F, 36.0F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -43.5F, 56.4F, -3.1416F, 0.0F, -3.1416F));
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(202, 182).addBox(0.0F, -18.75F, -61.6F, 10.8F, 5.95F, 1.4F, NSEU)
            .texOffs(486, 189).addBox(0.0F, -24.6F, -61.6F, 10.8F, 5.85F, 1.4F, NED)
            .texOffs(202, 190).addBox(-10.8F, -18.75F, -61.6F, 10.8F, 5.95F, 1.4F, NSWU)
            .texOffs(227, 190).addBox(-10.8F, -24.6F, -61.6F, 10.8F, 5.85F, 1.4F, NWD)
            .texOffs(50, 211).addBox(0.0F, -18.75F, -61.95F, 9.8F, 5.15F, 0.55F, NEU)
            .texOffs(71, 211).addBox(0.0F, -23.8F, -61.95F, 9.8F, 5.05F, 0.55F, NED)
            .texOffs(92, 211).addBox(-9.8F, -18.75F, -61.95F, 9.8F, 5.15F, 0.55F, NWU)
            .texOffs(154, 211).addBox(-9.8F, -23.8F, -61.95F, 9.8F, 5.05F, 0.55F, NWD)
            .texOffs(24, 227).addBox(-2.4F, -20.6F, -62.3F, 4.8F, 3.6F, 0.5F, NWEDU)
            .texOffs(41, 217).addBox(-10.0F, -29.2F, -60.75F, 20.0F, 4.2F, 0.0F, N)
            .texOffs(118, 114).addBox(11.2F, -24.4F, -61.3F, 4.6F, 11.4F, 1.7F, CubeDeformation.NONE)
            .texOffs(288, 248).addBox(11.4F, -20.6F, -61.6F, 4.2F, 2.0F, 1.2F, NWEDU)
            .texOffs(131, 114).addBox(-15.8F, -24.4F, -61.3F, 4.6F, 11.4F, 1.7F, CubeDeformation.NONE)
            .texOffs(299, 248).addBox(-15.6F, -20.6F, -61.6F, 4.2F, 2.0F, 1.2F, NWEDU)
            .texOffs(144, 114).addBox(0.0F, -11.8F, -65.6F, 16.2F, 7.0F, 5.4F, NSEDU)
            .texOffs(188, 114).addBox(-16.2F, -11.8F, -65.6F, 16.2F, 7.0F, 5.4F, NSWDU)
            .texOffs(393, 205).addBox(0.0F, -12.3F, -65.0F, 16.0F, 0.6F, 4.6F, NSED)
            .texOffs(435, 205).addBox(-16.0F, -12.3F, -65.0F, 16.0F, 0.6F, 4.6F, NSWD)
            .texOffs(46, 248).addBox(-3.4F, -10.2F, -65.8F, 6.8F, 3.6F, 0.3F, NWEDU)
            .texOffs(214, 248).addBox(-3.0F, -9.8F, -66.0F, 6.0F, 2.8F, 0.4F, NWEDU)
            .texOffs(223, 211).addBox(6.85F, -11.35F, -67.4F, 5.5F, 5.5F, 0.0F, N)
            .texOffs(88, 227).addBox(7.35F, -10.85F, -67.9F, 4.5F, 4.5F, 0.0F, N)
            .texOffs(365, 288).addBox(8.6F, -9.6F, -68.3F, 2.0F, 2.0F, 0.0F, N)
            .texOffs(378, 210).addBox(-12.4F, -11.0F, -65.9F, 5.4F, 5.0F, 0.5F, NWEDU)
            .texOffs(135, 128).addBox(19.6F, -43.0F, -59.8F, 2.4F, 11.0F, 1.4F, CubeDeformation.NONE)
            .texOffs(9, 193).addBox(19.8F, -42.7F, -58.45F, 2.0F, 6.96F, 0.15F, SE)
            .texOffs(421, 251).addBox(19.8F, -35.3F, -58.45F, 2.0F, 3.0F, 0.15F, SE)
            .texOffs(498, 136).addBox(-22.0F, -43.0F, -59.8F, 2.4F, 11.0F, 1.4F, CubeDeformation.NONE)
            .texOffs(507, 197).addBox(-21.8F, -42.7F, -58.45F, 2.0F, 6.96F, 0.15F, SE)
            .texOffs(426, 251).addBox(-21.8F, -35.3F, -58.45F, 2.0F, 3.0F, 0.15F, SE)
            .texOffs(170, 205).addBox(0.0F, -57.4F, -55.6F, 15.8F, 0.4F, 5.2F, NSEDU)
            .texOffs(213, 205).addBox(-15.8F, -57.4F, -55.6F, 15.8F, 0.4F, 5.2F, NSWDU)
            .texOffs(397, 288).addBox(5.25F, -55.55F, -46.0F, 1.5F, 1.5F, 0.0F, N)
            .texOffs(384, 261).addBox(4.75F, -56.05F, -47.4F, 2.5F, 2.5F, 0.0F, N)
            .texOffs(403, 288).addBox(-6.75F, -55.55F, -46.0F, 1.5F, 1.5F, 0.0F, N)
            .texOffs(434, 263).addBox(-7.25F, -56.05F, -47.4F, 2.5F, 2.5F, 0.0F, N)
            .texOffs(81, 0).addBox(0.0F, -26.75F, -15.8F, 17.0F, 16.75F, 11.6F, EU)
            .texOffs(139, 0).addBox(0.0F, -43.6F, -15.8F, 17.0F, 16.85F, 11.6F, NSED)
            .texOffs(197, 0).addBox(-17.0F, -26.75F, -15.8F, 17.0F, 16.75F, 11.6F, SWU)
            .texOffs(255, 0).addBox(-17.0F, -43.6F, -15.8F, 17.0F, 16.85F, 11.6F, NSWD)
            .texOffs(0, 240).addBox(0.0F, -45.4F, -14.8F, 16.8F, 1.8F, 1.7F, NSED)
            .texOffs(38, 240).addBox(-16.8F, -45.4F, -14.8F, 16.8F, 1.8F, 1.7F, NSWD)
            .texOffs(503, 180).addBox(16.8F, -45.0F, -14.8F, 1.6F, 6.4F, 1.7F, NSEDU)
            .texOffs(415, 181).addBox(-18.4F, -45.0F, -14.8F, 1.6F, 6.4F, 1.7F, NSWDU)
            .texOffs(76, 240).addBox(0.0F, -45.8F, -12.8F, 16.8F, 2.2F, 1.7F, NSED)
            .texOffs(114, 240).addBox(-16.8F, -45.8F, -12.8F, 16.8F, 2.2F, 1.7F, NSWD)
            .texOffs(82, 182).addBox(16.8F, -45.0F, -12.8F, 1.6F, 6.4F, 1.7F, NSEDU)
            .texOffs(89, 182).addBox(-18.4F, -45.0F, -12.8F, 1.6F, 6.4F, 1.7F, NSWDU)
            .texOffs(152, 240).addBox(0.0F, -45.4F, -10.8F, 16.8F, 1.8F, 1.7F, NSED)
            .texOffs(190, 240).addBox(-16.8F, -45.4F, -10.8F, 16.8F, 1.8F, 1.7F, NSWD)
            .texOffs(96, 182).addBox(16.8F, -45.0F, -10.8F, 1.6F, 6.4F, 1.7F, NSEDU)
            .texOffs(103, 182).addBox(-18.4F, -45.0F, -10.8F, 1.6F, 6.4F, 1.7F, NSWDU)
            .texOffs(228, 240).addBox(0.0F, -45.8F, -8.8F, 16.8F, 2.2F, 1.7F, NSED)
            .texOffs(266, 240).addBox(-16.8F, -45.8F, -8.8F, 16.8F, 2.2F, 1.7F, NSWD)
            .texOffs(110, 182).addBox(16.8F, -45.0F, -8.8F, 1.6F, 6.4F, 1.7F, NSEDU)
            .texOffs(117, 182).addBox(-18.4F, -45.0F, -8.8F, 1.6F, 6.4F, 1.7F, NSWDU)
            .texOffs(304, 240).addBox(0.0F, -45.4F, -6.8F, 16.8F, 1.8F, 1.7F, NSED)
            .texOffs(342, 243).addBox(-16.8F, -45.4F, -6.8F, 16.8F, 1.8F, 1.7F, NSWD)
            .texOffs(124, 182).addBox(16.8F, -45.0F, -6.8F, 1.6F, 6.4F, 1.7F, NSEDU)
            .texOffs(131, 182).addBox(-18.4F, -45.0F, -6.8F, 1.6F, 6.4F, 1.7F, NSWDU)
            .texOffs(230, 172).addBox(0.0F, -8.0F, 56.0F, 17.6F, 2.4F, 6.6F, NSEDU)
            .texOffs(279, 172).addBox(-17.6F, -8.0F, 56.0F, 17.6F, 2.4F, 6.6F, NSWDU)
            .texOffs(105, 275).addBox(0.0F, -7.6F, 62.5F, 16.8F, 1.6F, 0.3F, SEDU)
            .texOffs(140, 275).addBox(-16.8F, -7.6F, 62.5F, 16.8F, 1.6F, 0.3F, SWDU)
            .texOffs(444, 109).addBox(12.4F, -25.4F, 56.4F, 4.8F, 13.2F, 0.9F, CubeDeformation.NONE)
            .texOffs(310, 248).addBox(12.6F, -18.6F, 56.8F, 4.4F, 3.0F, 0.8F, SWEDU)
            .texOffs(182, 198).addBox(12.3F, -42.6F, 56.3F, 5.0F, 5.6F, 0.7F, CubeDeformation.NONE)
            .texOffs(456, 109).addBox(-17.2F, -25.4F, 56.4F, 4.8F, 13.2F, 0.9F, CubeDeformation.NONE)
            .texOffs(332, 251).addBox(-17.0F, -18.6F, 56.8F, 4.4F, 3.0F, 0.8F, SWEDU)
            .texOffs(206, 198).addBox(-17.3F, -42.6F, 56.3F, 5.0F, 5.6F, 0.7F, CubeDeformation.NONE)
            .texOffs(61, 248).addBox(-3.4F, -11.6F, 56.9F, 6.8F, 3.4F, 0.3F, NSWED)
            .texOffs(227, 248).addBox(-3.0F, -11.2F, 57.0F, 6.0F, 2.6F, 0.4F, SWED)
            .texOffs(282, 181).addBox(9.4F, -10.2F, 50.6F, 8.0F, 8.2F, 0.5F, NSWEU)
            .texOffs(299, 181).addBox(-17.4F, -10.2F, 50.6F, 8.0F, 8.2F, 0.5F, NSWEU)
            .texOffs(380, 243).addBox(-7.4F, -11.3F, -59.5F, 14.8F, 2.7F, 1.0F, SU)
            .texOffs(412, 243).addBox(-7.4F, -11.3F, -45.375F, 14.8F, 2.7F, 1.0F, NSU)
            .texOffs(444, 243).addBox(-7.4F, -11.3F, -31.25F, 14.8F, 2.7F, 1.0F, NSU)
            .texOffs(476, 243).addBox(-7.4F, -11.3F, -17.125F, 14.8F, 2.7F, 1.0F, NSU)
            .texOffs(0, 244).addBox(-7.4F, -11.3F, -3.0F, 14.8F, 2.7F, 1.0F, NSU)
            .texOffs(32, 244).addBox(-7.4F, -11.3F, 11.125F, 14.8F, 2.7F, 1.0F, NSU)
            .texOffs(64, 244).addBox(-7.4F, -11.3F, 25.25F, 14.8F, 2.7F, 1.0F, NSU)
            .texOffs(96, 244).addBox(-7.4F, -11.3F, 39.375F, 14.8F, 2.7F, 1.0F, NSU)
            .texOffs(128, 244).addBox(-7.4F, -11.3F, 53.5F, 14.8F, 2.7F, 1.0F, NSU)
            .texOffs(442, 231).addBox(-12.0F, -7.9F, -40.9F, 24.0F, 1.8F, 1.8F, CubeDeformation.NONE)
            .texOffs(414, 235).addBox(-9.4F, -8.0F, 25.0F, 18.8F, 2.0F, 2.0F, CubeDeformation.NONE)
            .texOffs(30, 153).addBox(-2.6F, -9.4F, 23.4F, 5.2F, 4.8F, 5.2F, NSWEU)
            .texOffs(456, 235).addBox(-9.4F, -8.0F, 40.0F, 18.8F, 2.0F, 2.0F, CubeDeformation.NONE)
            .texOffs(51, 153).addBox(-2.6F, -9.4F, 38.4F, 5.2F, 4.8F, 5.2F, NSWEU)
            .texOffs(135, 99).addBox(-16.4F, -30.8F, -59.6F, 32.8F, 13.8F, 0.6F, NSWDU)
            .texOffs(269, 198).addBox(-16.4F, -32.4F, -59.6F, 32.8F, 1.2F, 4.4F, CubeDeformation.NONE)
            .texOffs(399, 211).addBox(-16.4F, -31.2F, -58.4F, 32.8F, 2.2F, 2.8F, NSWE)
            .texOffs(372, 231).addBox(-16.4F, -29.0F, -58.4F, 32.8F, 1.6F, 2.0F, S)
            .texOffs(384, 226).addBox(5.0F, -33.4F, -57.6F, 6.0F, 1.6F, 2.7F, NSWED)
            .texOffs(402, 0).addBox(-5.0F, -25.4F, -58.0F, 10.0F, 8.4F, 12.0F, WED)
            .texOffs(446, 0).addBox(-5.0F, -25.4F, -46.0F, 10.0F, 8.4F, 12.0F, SWED)
            .texOffs(252, 190).addBox(5.6F, -24.4F, -43.5F, 6.8F, 2.4F, 5.2F, NSE)
            .texOffs(72, 153).addBox(6.4F, -22.6F, -42.4F, 5.2F, 5.6F, 5.0F, NSED)
            .texOffs(277, 190).addBox(4.6F, -24.4F, -27.5F, 6.8F, 2.4F, 5.2F, NWE)
            .texOffs(424, 137).addBox(4.0F, -22.6F, -27.0F, 8.0F, 5.6F, 6.6F, NWED)
            .texOffs(402, 226).addBox(4.0F, -42.6F, -20.2F, 4.0F, 2.4F, 2.6F, NWED)
            .texOffs(302, 190).addBox(-12.4F, -24.4F, -43.5F, 6.8F, 2.4F, 5.2F, NSW)
            .texOffs(93, 153).addBox(-11.6F, -22.6F, -42.4F, 5.2F, 5.6F, 5.0F, NSWD)
            .texOffs(327, 190).addBox(-11.4F, -24.4F, -27.5F, 6.8F, 2.4F, 5.2F, NWE)
            .texOffs(272, 138).addBox(-12.0F, -22.6F, -27.0F, 8.0F, 5.6F, 6.6F, NWED)
            .texOffs(416, 226).addBox(-8.0F, -42.6F, -20.2F, 4.0F, 2.4F, 2.6F, NWED)
            .texOffs(116, 206).addBox(0.0F, -39.8F, -21.6F, 14.0F, 0.8F, 5.0F, NEDU)
            .texOffs(256, 210).addBox(-14.0F, -39.8F, -21.6F, 14.0F, 0.8F, 5.0F, NWDU)
            .texOffs(197, 83).addBox(0.0F, -32.5F, -17.0F, 16.6F, 15.5F, 0.5F, NU)
            .texOffs(232, 83).addBox(0.0F, -48.0F, -17.0F, 16.6F, 15.5F, 0.5F, NS)
            .texOffs(267, 83).addBox(-16.6F, -32.5F, -17.0F, 16.6F, 15.5F, 0.5F, NU)
            .texOffs(0, 87).addBox(-16.6F, -48.0F, -17.0F, 16.6F, 15.5F, 0.5F, NS), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(402, 21).addBox(-22.3F, -12.3399F, 0.0F, 44.2F, 19.0101F, 0.0F, N), PartPose.offsetAndRotation(16.9655F, -35.852F, -37.9F, -0.0326F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(313, 25).addBox(-21.9F, -12.3399F, 0.0F, 44.2F, 19.0101F, 0.0F, N), PartPose.offsetAndRotation(-16.9655F, -35.852F, -37.9F, -0.0326F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(35, 87).addBox(-7.1F, -7.604F, 0.0F, 13.8F, 15.2081F, 0.0F, N), PartPose.offsetAndRotation(17.1001F, -39.3935F, -49.7F, -0.0326F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(359, 94).addBox(-6.7F, -7.604F, 0.0F, 13.8F, 15.2081F, 0.0F, N), PartPose.offsetAndRotation(-17.1001F, -39.3935F, -49.7F, -0.0326F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(322, 80).addBox(-9.1F, -7.604F, 0.0F, 18.2F, 15.2081F, 0.0F, N), PartPose.offsetAndRotation(17.1001F, -39.3935F, -29.5F, -0.0326F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(88, 83).addBox(-9.1F, -7.604F, 0.0F, 18.2F, 15.2081F, 0.0F, N), PartPose.offsetAndRotation(-17.1001F, -39.3935F, -29.5F, -0.0326F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(160, 29).addBox(-16.8F, -9.0448F, 0.0F, 33.6F, 18.0898F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -39.1881F, -59.1806F, -0.0997F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-20.2F, -16.5F, 0.0F, 40.4F, 33.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -48.25F, -37.5F, 1.5708F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(380, 150).addBox(0.0F, 49.2F, -10.2F, 16.6F, 10.6F, 1.0F, SEDU)
            .texOffs(416, 150).addBox(-16.6F, 49.2F, -10.2F, 16.6F, 10.6F, 1.0F, SWDU)
            .texOffs(125, 83).addBox(0.0F, 16.4F, -10.2F, 16.6F, 14.6F, 1.0F, NSEDU)
            .texOffs(161, 83).addBox(-16.6F, 16.4F, -10.2F, 16.6F, 14.6F, 1.0F, SWDU)
            .texOffs(60, 182).addBox(14.8F, 50.0F, -7.6F, 4.1F, 8.0F, 1.0F, CubeDeformation.NONE)
            .texOffs(124, 128).addBox(14.8F, 18.6F, -7.6F, 4.1F, 11.8F, 1.0F, CubeDeformation.NONE)
            .texOffs(71, 182).addBox(-18.9F, 50.0F, -7.6F, 4.1F, 8.0F, 1.0F, CubeDeformation.NONE)
            .texOffs(487, 136).addBox(-18.9F, 18.6F, -7.6F, 4.1F, 11.8F, 1.0F, CubeDeformation.NONE)
            .texOffs(174, 164).addBox(0.0F, 49.4F, -54.4F, 16.0F, 7.2F, 1.0F, NSEDU)
            .texOffs(328, 172).addBox(-16.0F, 49.4F, -54.4F, 16.0F, 7.2F, 1.0F, NSWDU)
            .texOffs(459, 94).addBox(-7.0F, 21.0F, -55.4F, 14.0F, 12.0F, 2.2F, CubeDeformation.NONE)
            .texOffs(76, 67).addBox(14.6F, 0.0F, -9.8F, 4.4F, 15.6F, 1.2F, NSWEU)
            .texOffs(474, 77).addBox(14.6F, -15.4F, -9.8F, 4.4F, 15.4F, 1.2F, NSWED)
            .texOffs(486, 77).addBox(-19.0F, 0.0F, -9.8F, 4.4F, 15.6F, 1.2F, NSWEU)
            .texOffs(498, 77).addBox(-19.0F, -15.4F, -9.8F, 4.4F, 15.4F, 1.2F, NSWED)
            .texOffs(257, 48).addBox(-7.0F, -15.25F, -44.4F, 14.0F, 17.25F, 0.4F, NWEU)
            .texOffs(57, 49).addBox(-7.0F, -32.75F, -44.4F, 14.0F, 17.5F, 0.4F, NWE)
            .texOffs(0, 52).addBox(-7.0F, -50.0F, -44.4F, 14.0F, 17.25F, 0.4F, NWED)
            .texOffs(0, 156).addBox(-1.8F, -29.4F, -8.6F, 3.6F, 6.8F, 3.2F, SWEDU)
            .texOffs(350, 96).addBox(7.0F, -33.0F, -8.5F, 2.0F, 14.0F, 0.5F, CubeDeformation.NONE)
            .texOffs(499, 149).addBox(7.0F, -31.2F, -9.1F, 2.0F, 10.4F, 0.5F, NSEU)
            .texOffs(142, 198).addBox(7.0F, -29.4F, -9.7F, 2.0F, 6.8F, 0.5F, NSEDU)
            .texOffs(295, 99).addBox(-9.0F, -33.0F, -8.5F, 2.0F, 14.0F, 0.5F, CubeDeformation.NONE)
            .texOffs(295, 151).addBox(-9.0F, -31.2F, -9.1F, 2.0F, 10.4F, 0.5F, NSWU)
            .texOffs(147, 198).addBox(-9.0F, -29.4F, -9.7F, 2.0F, 6.8F, 0.5F, NSWDU)
            .texOffs(14, 156).addBox(-1.8F, -44.4F, -8.6F, 3.6F, 6.8F, 3.2F, SWEDU)
            .texOffs(468, 109).addBox(7.0F, -48.0F, -8.5F, 2.0F, 14.0F, 0.5F, CubeDeformation.NONE)
            .texOffs(499, 160).addBox(7.0F, -46.2F, -9.1F, 2.0F, 10.4F, 0.5F, NSED)
            .texOffs(152, 198).addBox(7.0F, -44.4F, -9.7F, 2.0F, 6.8F, 0.5F, NSEDU)
            .texOffs(473, 109).addBox(-9.0F, -48.0F, -8.5F, 2.0F, 14.0F, 0.5F, CubeDeformation.NONE)
            .texOffs(504, 160).addBox(-9.0F, -46.2F, -9.1F, 2.0F, 10.4F, 0.5F, NSWD)
            .texOffs(157, 198).addBox(-9.0F, -44.4F, -9.7F, 2.0F, 6.8F, 0.5F, NSWDU)
            .texOffs(226, 99).addBox(5.5F, 45.0F, -17.0F, 10.9F, 14.0F, 0.6F, NS)
            .texOffs(249, 99).addBox(5.5F, 31.0F, -17.0F, 10.9F, 14.0F, 0.6F, NS)
            .texOffs(272, 99).addBox(5.5F, 17.0F, -17.0F, 10.9F, 14.0F, 0.6F, NSE)
            .texOffs(302, 96).addBox(-5.5F, 45.0F, -17.0F, 11.0F, 14.0F, 0.6F, NS)
            .texOffs(326, 96).addBox(-5.5F, 31.0F, -17.0F, 11.0F, 14.0F, 0.6F, NS)
            .texOffs(202, 99).addBox(-5.5F, 17.0F, -17.0F, 11.0F, 14.0F, 0.6F, NS)
            .texOffs(0, 103).addBox(-16.4F, 45.0F, -17.0F, 10.9F, 14.0F, 0.6F, NS)
            .texOffs(23, 103).addBox(-16.4F, 31.0F, -17.0F, 10.9F, 14.0F, 0.6F, NSW)
            .texOffs(387, 109).addBox(-16.4F, 17.0F, -17.0F, 10.9F, 14.0F, 0.6F, NS)
            .texOffs(213, 163).addBox(-3.4F, 44.0F, -27.0F, 6.8F, 8.0F, 1.6F, NWEDU)
            .texOffs(478, 226).addBox(3.3F, 17.0F, -40.4F, 5.4F, 4.4F, 0.6F, NWEU)
            .texOffs(12, 227).addBox(-8.7F, 17.0F, -40.4F, 5.4F, 4.4F, 0.6F, NWEU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(477, 205).addBox(-7.0F, -2.9F, 0.0F, 14.0F, 5.8F, 0.0F, N), PartPose.offsetAndRotation(18.1F, -25.5F, -49.6F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(294, 210).addBox(-7.0F, -2.9F, 0.0F, 14.0F, 5.8F, 0.0F, N), PartPose.offsetAndRotation(-18.1F, -25.5F, -49.6F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(322, 210).addBox(-7.0F, -2.9F, 0.0F, 14.0F, 5.8F, 0.0F, N), PartPose.offsetAndRotation(18.1F, -25.5F, -35.6F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(350, 210).addBox(-7.0F, -2.9F, 0.0F, 14.0F, 5.8F, 0.0F, N), PartPose.offsetAndRotation(-18.1F, -25.5F, -35.6F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(0, 211).addBox(-6.2F, -2.9F, 0.0F, 12.4F, 5.8F, 0.0F, N), PartPose.offsetAndRotation(18.1F, -25.5F, -22.4F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(25, 211).addBox(-6.2F, -2.9F, 0.0F, 12.4F, 5.8F, 0.0F, N), PartPose.offsetAndRotation(-18.1F, -25.5F, -22.4F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(160, 244).addBox(-6.6919F, -1.7745F, 0.0F, 13.3871F, 3.6991F, 0.0F, N), PartPose.offsetAndRotation(17.4701F, -37.2533F, -18.225F, -1.5708F, -0.0225F, 1.5382F));
        trim.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(187, 244).addBox(-6.6952F, -1.7745F, 0.0F, 13.3871F, 3.6991F, 0.0F, N), PartPose.offsetAndRotation(-17.4701F, -37.2533F, -18.225F, -1.5708F, 0.0225F, -1.5382F));
        trim.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(213, 152).addBox(-5.3F, -5.1F, 0.0F, 10.6F, 10.2F, 0.0F, N), PartPose.offsetAndRotation(18.12F, -17.1F, -25.3F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(235, 152).addBox(-5.3F, -5.1F, 0.0F, 10.6F, 10.2F, 0.0F, N), PartPose.offsetAndRotation(-18.12F, -17.1F, -25.3F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(114, 153).addBox(-1.6F, -3.5F, -1.7F, 3.2F, 7.0F, 3.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(17.4F, -8.3F, -62.3F, 0.0F, -0.384F, 0.0F));
        trim.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(462, 247).addBox(-57.6F, -10.0F, -15.3F, 7.2F, 2.6F, 0.6F, NSWE)
            .texOffs(214, 244).addBox(-30.0F, -10.0F, -15.3F, 11.0F, 2.6F, 0.6F, NSE)
            .texOffs(188, 248).addBox(-31.4F, -51.8F, -17.5F, 5.4F, 3.0F, 1.0F, CubeDeformation.NONE)
            .texOffs(478, 247).addBox(-49.0F, -51.8F, -17.4F, 7.0F, 3.0F, 0.8F, CubeDeformation.NONE)
            .texOffs(494, 247).addBox(-57.6F, -10.0F, 14.7F, 7.2F, 2.6F, 0.6F, NSWEU)
            .texOffs(238, 244).addBox(-30.0F, -10.0F, 14.7F, 11.0F, 2.6F, 0.6F, NSWEU)
            .texOffs(201, 248).addBox(-31.4F, -51.8F, 16.5F, 5.4F, 3.0F, 1.0F, CubeDeformation.NONE)
            .texOffs(0, 248).addBox(-49.0F, -51.8F, 16.6F, 7.0F, 3.0F, 0.8F, CubeDeformation.NONE)
            .texOffs(286, 48).addBox(-15.6F, -27.0F, -17.7F, 11.2F, 16.6F, 0.8F, NWEU)
            .texOffs(29, 52).addBox(-15.6F, -43.4F, -17.7F, 11.2F, 16.4F, 0.8F, NWED)
            .texOffs(383, 59).addBox(-15.6F, -27.0F, 16.9F, 11.2F, 16.6F, 0.8F, SWEU)
            .texOffs(407, 59).addBox(-15.6F, -43.4F, 16.9F, 11.2F, 16.4F, 0.8F, SWED)
            .texOffs(108, 141).addBox(-2.6F, -24.0F, -18.25F, 16.8F, 11.0F, 0.4F, NS)
            .texOffs(260, 151).addBox(-2.6F, -35.0F, -18.25F, 16.8F, 11.0F, 0.4F, NS)
            .texOffs(125, 48).addBox(16.4F, -35.0F, -18.25F, 16.0F, 16.6F, 0.4F, NS)
            .texOffs(158, 48).addBox(34.4F, -35.0F, -18.25F, 15.6F, 16.6F, 0.4F, NS)
            .texOffs(240, 198).addBox(51.2F, -33.4F, -18.3F, 4.2F, 5.8F, 0.65F, CubeDeformation.NONE)
            .texOffs(0, 232).addBox(-3.6F, -46.6F, -17.9F, 19.85F, 2.6F, 1.0F, NSWDU)
            .texOffs(42, 232).addBox(16.25F, -46.6F, -17.9F, 20.0F, 2.6F, 1.0F, NSDU)
            .texOffs(84, 232).addBox(36.25F, -46.6F, -17.9F, 19.75F, 2.6F, 1.0F, NSEDU)
            .texOffs(143, 152).addBox(-2.6F, -24.0F, 17.85F, 16.8F, 11.0F, 0.4F, NS)
            .texOffs(178, 152).addBox(-2.6F, -35.0F, 17.85F, 16.8F, 11.0F, 0.4F, NS)
            .texOffs(191, 48).addBox(16.4F, -35.0F, 17.85F, 16.0F, 16.6F, 0.4F, NS)
            .texOffs(224, 48).addBox(34.4F, -35.0F, 17.85F, 15.6F, 16.6F, 0.4F, NS)
            .texOffs(250, 198).addBox(51.2F, -33.4F, 17.7F, 4.2F, 5.8F, 0.65F, CubeDeformation.NONE)
            .texOffs(126, 232).addBox(-3.6F, -46.6F, 16.9F, 19.85F, 2.6F, 1.0F, NSWDU)
            .texOffs(168, 232).addBox(16.25F, -46.6F, 16.9F, 20.0F, 2.6F, 1.0F, NSDU)
            .texOffs(372, 235).addBox(36.25F, -46.6F, 16.9F, 19.75F, 2.6F, 1.0F, NSEDU)
            .texOffs(0, 236).addBox(-2.6F, -46.0F, -10.45F, 18.35F, 2.0F, 1.7F, NSWD)
            .texOffs(328, 236).addBox(15.75F, -46.0F, -10.45F, 18.25F, 2.0F, 1.7F, NSD)
            .texOffs(41, 236).addBox(34.0F, -46.0F, -10.45F, 18.4F, 2.0F, 1.7F, NSD)
            .texOffs(471, 211).addBox(-2.6F, -46.4F, -12.35F, 18.35F, 2.4F, 1.7F, NSWD)
            .texOffs(81, 217).addBox(15.75F, -46.4F, -12.35F, 18.25F, 2.4F, 1.7F, NSD)
            .texOffs(113, 212).addBox(34.0F, -46.4F, -12.35F, 18.4F, 2.4F, 1.7F, NSD)
            .texOffs(82, 236).addBox(-2.6F, -46.0F, -14.25F, 18.35F, 2.0F, 1.7F, NSWD)
            .texOffs(368, 239).addBox(15.75F, -46.0F, -14.25F, 18.25F, 2.0F, 1.7F, NSD)
            .texOffs(123, 236).addBox(34.0F, -46.0F, -14.25F, 18.4F, 2.0F, 1.7F, NSD)
            .texOffs(254, 216).addBox(-2.6F, -46.4F, -16.15F, 18.35F, 2.4F, 1.7F, NSWD)
            .texOffs(121, 217).addBox(15.75F, -46.4F, -16.15F, 18.25F, 2.4F, 1.7F, NSD)
            .texOffs(295, 216).addBox(34.0F, -46.4F, -16.15F, 18.4F, 2.4F, 1.7F, NSD)
            .texOffs(164, 236).addBox(-2.6F, -46.0F, 8.75F, 18.35F, 2.0F, 1.7F, NSWD)
            .texOffs(408, 239).addBox(15.75F, -46.0F, 8.75F, 18.25F, 2.0F, 1.7F, NSD)
            .texOffs(205, 236).addBox(34.0F, -46.0F, 8.75F, 18.4F, 2.0F, 1.7F, NSD)
            .texOffs(336, 216).addBox(-2.6F, -46.4F, 10.65F, 18.35F, 2.4F, 1.7F, NSWD)
            .texOffs(161, 217).addBox(15.75F, -46.4F, 10.65F, 18.25F, 2.4F, 1.7F, NSD)
            .texOffs(399, 216).addBox(34.0F, -46.4F, 10.65F, 18.4F, 2.4F, 1.7F, NSD)
            .texOffs(246, 236).addBox(-2.6F, -46.0F, 12.55F, 18.35F, 2.0F, 1.7F, NSWD)
            .texOffs(448, 239).addBox(15.75F, -46.0F, 12.55F, 18.25F, 2.0F, 1.7F, NSD)
            .texOffs(287, 236).addBox(34.0F, -46.0F, 12.55F, 18.4F, 2.0F, 1.7F, NSD)
            .texOffs(440, 216).addBox(-2.6F, -46.4F, 14.45F, 18.35F, 2.4F, 1.7F, NSWD)
            .texOffs(201, 217).addBox(15.75F, -46.4F, 14.45F, 18.25F, 2.4F, 1.7F, NSD)
            .texOffs(0, 217).addBox(34.0F, -46.4F, 14.45F, 18.4F, 2.4F, 1.7F, NSD)
            .texOffs(481, 216).addBox(-60.0F, -11.6F, -8.1F, 12.75F, 3.2F, 1.4F, NSU)
            .texOffs(241, 221).addBox(-47.25F, -11.6F, -8.1F, 12.75F, 3.2F, 1.4F, NSU)
            .texOffs(270, 221).addBox(-34.5F, -11.6F, -8.1F, 12.75F, 3.2F, 1.4F, NSU)
            .texOffs(299, 221).addBox(-21.75F, -11.6F, -8.1F, 12.75F, 3.2F, 1.4F, NSU)
            .texOffs(328, 221).addBox(-9.0F, -11.6F, -8.1F, 13.0F, 3.2F, 1.4F, NSDU)
            .texOffs(357, 221).addBox(4.0F, -11.6F, -8.1F, 12.75F, 3.2F, 1.4F, NSU)
            .texOffs(386, 221).addBox(16.75F, -11.6F, -8.1F, 12.75F, 3.2F, 1.4F, NSU)
            .texOffs(415, 221).addBox(29.5F, -11.6F, -8.1F, 12.75F, 3.2F, 1.4F, SU)
            .texOffs(444, 221).addBox(42.25F, -11.6F, -8.1F, 12.75F, 3.2F, 1.4F, NSEU)
            .texOffs(473, 221).addBox(-60.0F, -11.6F, 6.7F, 12.75F, 3.2F, 1.4F, NSU)
            .texOffs(0, 222).addBox(-47.25F, -11.6F, 6.7F, 12.75F, 3.2F, 1.4F, NSU)
            .texOffs(29, 222).addBox(-34.5F, -11.6F, 6.7F, 12.75F, 3.2F, 1.4F, NSU)
            .texOffs(58, 222).addBox(-21.75F, -11.6F, 6.7F, 12.75F, 3.2F, 1.4F, NSU)
            .texOffs(87, 222).addBox(-9.0F, -11.6F, 6.7F, 13.0F, 3.2F, 1.4F, NSU)
            .texOffs(116, 222).addBox(4.0F, -11.6F, 6.7F, 12.75F, 3.2F, 1.4F, NSU)
            .texOffs(145, 222).addBox(16.75F, -11.6F, 6.7F, 12.75F, 3.2F, 1.4F, NSU)
            .texOffs(174, 222).addBox(29.5F, -11.6F, 6.7F, 12.75F, 3.2F, 1.4F, NU)
            .texOffs(203, 222).addBox(42.25F, -11.6F, 6.7F, 12.75F, 3.2F, 1.4F, NSEU)
            .texOffs(76, 248).addBox(-44.2F, -26.55F, -12.7F, 5.9F, 2.35F, 1.0F, NSWED)
            .texOffs(90, 248).addBox(-44.2F, -26.55F, -6.3F, 5.9F, 2.35F, 1.0F, NSWED)
            .texOffs(104, 248).addBox(-28.2F, -26.55F, -11.7F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(118, 248).addBox(-28.2F, -26.55F, -5.3F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(132, 248).addBox(-44.2F, -26.55F, 5.3F, 5.9F, 2.35F, 1.0F, NSWED)
            .texOffs(146, 248).addBox(-44.2F, -26.55F, 11.7F, 5.9F, 2.35F, 1.0F, NSWED)
            .texOffs(160, 248).addBox(-28.2F, -26.55F, 4.3F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(174, 248).addBox(-28.2F, -26.55F, 10.7F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(51, 191).addBox(-57.4F, -24.25F, 16.5F, 7.4F, 6.85F, 0.5F, N)
            .texOffs(0, 185).addBox(-50.0F, -24.25F, 16.5F, 7.6F, 6.85F, 0.5F, NEU)
            .texOffs(67, 191).addBox(-57.4F, -31.0F, 16.5F, 7.4F, 6.75F, 0.5F, NSD)
            .texOffs(400, 190).addBox(-50.0F, -31.0F, 16.5F, 7.6F, 6.75F, 0.5F, NSED)
            .texOffs(83, 191).addBox(-57.4F, -24.25F, -17.0F, 7.4F, 6.85F, 0.5F, S)
            .texOffs(17, 191).addBox(-50.0F, -24.25F, -17.0F, 7.6F, 6.85F, 0.5F, SEU)
            .texOffs(99, 191).addBox(-57.4F, -31.0F, -17.0F, 7.4F, 6.75F, 0.5F, NSD)
            .texOffs(34, 191).addBox(-50.0F, -31.0F, -17.0F, 7.6F, 6.75F, 0.5F, NSED)
            .texOffs(282, 261).addBox(-56.2F, -20.6F, 16.3F, 2.4F, 2.4F, 0.3F, NED)
            .texOffs(288, 261).addBox(-56.2F, -20.6F, -16.6F, 2.4F, 2.4F, 0.3F, SED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(128, 153).addBox(-1.6F, -3.5F, -1.7F, 3.2F, 7.0F, 3.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(-17.4F, -8.3F, -62.3F, 0.0F, 0.384F, 0.0F));
        trim.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(106, 227).addBox(-0.6967F, -2.6F, -1.0F, 1.3933F, 2.6F, 2.0F, D), PartPose.offsetAndRotation(9.6F, -8.6F, -66.4F, 0.0F, 0.0F, 0.2618F));
        trim.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(113, 227).addBox(-0.6967F, -2.6F, -1.0F, 1.3933F, 2.6F, 2.0F, D), PartPose.offsetAndRotation(9.6F, -8.6F, -66.4F, 0.0F, 0.0F, 0.7854F));
        trim.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(120, 227).addBox(-0.6967F, -2.6F, -1.0F, 1.3933F, 2.6F, 2.0F, D), PartPose.offsetAndRotation(9.6F, -8.6F, -66.4F, 0.0F, 0.0F, 1.309F));
        trim.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(127, 227).addBox(-0.6967F, -2.6F, -1.0F, 1.3933F, 2.6F, 2.0F, D), PartPose.offsetAndRotation(9.6F, -8.6F, -66.4F, 0.0F, 0.0F, 1.8326F));
        trim.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(134, 227).addBox(-0.6967F, -2.6F, -1.0F, 1.3933F, 2.6F, 2.0F, D), PartPose.offsetAndRotation(9.6F, -8.6F, -66.4F, 0.0F, 0.0F, 2.3562F));
        trim.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(141, 227).addBox(-0.6967F, -2.6F, -1.0F, 1.3933F, 2.6F, 2.0F, D), PartPose.offsetAndRotation(9.6F, -8.6F, -66.4F, 0.0F, 0.0F, 2.8798F));
        trim.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(148, 227).addBox(-0.6967F, -2.6F, -1.0F, 1.3933F, 2.6F, 2.0F, D), PartPose.offsetAndRotation(9.6F, -8.6F, -66.4F, 0.0F, 0.0F, -2.8798F));
        trim.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(155, 227).addBox(-0.6967F, -2.6F, -1.0F, 1.3933F, 2.6F, 2.0F, D), PartPose.offsetAndRotation(9.6F, -8.6F, -66.4F, 0.0F, 0.0F, -2.3562F));
        trim.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(162, 227).addBox(-0.6967F, -2.6F, -1.0F, 1.3933F, 2.6F, 2.0F, D), PartPose.offsetAndRotation(9.6F, -8.6F, -66.4F, 0.0F, 0.0F, -1.8326F));
        trim.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(169, 227).addBox(-0.6967F, -2.6F, -1.0F, 1.3933F, 2.6F, 2.0F, D), PartPose.offsetAndRotation(9.6F, -8.6F, -66.4F, 0.0F, 0.0F, -1.309F));
        trim.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(176, 227).addBox(-0.6967F, -2.6F, -1.0F, 1.3933F, 2.6F, 2.0F, D), PartPose.offsetAndRotation(9.6F, -8.6F, -66.4F, 0.0F, 0.0F, -0.7854F));
        trim.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(183, 227).addBox(-0.6967F, -2.6F, -1.0F, 1.3933F, 2.6F, 2.0F, D), PartPose.offsetAndRotation(9.6F, -8.6F, -66.4F, 0.0F, 0.0F, -0.2618F));
        trim.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(400, 288).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(6.0F, -54.8F, -38.0F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(389, 261).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(6.0F, -54.8F, -46.0F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(406, 288).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-6.0F, -54.8F, -38.0F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(439, 263).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-6.0F, -54.8F, -46.0F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(365, 251).addBox(-1.7F, -1.7F, 0.0F, 3.4F, 3.4F, 0.0F, N), PartPose.offsetAndRotation(17.85F, -32.4F, -12.6F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(372, 251).addBox(-1.7F, -1.7F, 0.0F, 3.4F, 3.4F, 0.0F, N), PartPose.offsetAndRotation(17.85F, -32.4F, -8.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(444, 263).addBox(-1.2F, -1.2F, 0.0F, 2.4F, 2.4F, 0.0F, N), PartPose.offsetAndRotation(17.85F, -28.2F, -13.4F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(449, 263).addBox(-1.2F, -1.2F, 0.0F, 2.4F, 2.4F, 0.0F, N), PartPose.offsetAndRotation(17.85F, -28.2F, -10.2F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(454, 263).addBox(-1.2F, -1.2F, 0.0F, 2.4F, 2.4F, 0.0F, N), PartPose.offsetAndRotation(17.85F, -28.2F, -7.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(264, 258).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(18.9F, -20.4F, -13.0F, 0.0F, -1.5708F, 0.0F));
    }

    private static void trim2(PartDefinition root) {
        PartDefinition trim = root.getChild("trim");
        trim.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(0, 264).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(18.9F, -20.4F, -13.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(5, 264).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(19.4F, -20.4F, -13.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(276, 258).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(18.9F, -20.4F, -7.6F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(60, 264).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(18.9F, -20.4F, -7.6F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(65, 264).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(19.4F, -20.4F, -7.6F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(204, 227).addBox(-0.6619F, -2.9F, -0.8F, 1.3238F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(18.2F, -14.6F, -9.8F, -1.5708F, -1.3464F, 1.5708F));
        trim.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(210, 227).addBox(-0.6619F, -2.9F, -0.8F, 1.3238F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(18.2F, -14.6F, -9.8F, -1.5708F, -0.8976F, 1.5708F));
        trim.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(216, 227).addBox(-0.6619F, -2.9F, -0.8F, 1.3238F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(18.2F, -14.6F, -9.8F, -1.5708F, -0.4488F, 1.5708F));
        trim.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(222, 227).addBox(-0.6619F, -2.9F, -0.8F, 1.3238F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(18.2F, -14.6F, -9.8F, -1.5708F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(228, 231).addBox(-0.6619F, -2.9F, -0.8F, 1.3238F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(18.2F, -14.6F, -9.8F, -1.5708F, 0.4488F, 1.5708F));
        trim.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(234, 231).addBox(-0.6619F, -2.9F, -0.8F, 1.3238F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(18.2F, -14.6F, -9.8F, -1.5708F, 0.8976F, 1.5708F));
        trim.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(240, 231).addBox(-0.6619F, -2.9F, -0.8F, 1.3238F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(18.2F, -14.6F, -9.8F, -1.5708F, 1.3464F, 1.5708F));
        trim.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(246, 231).addBox(-0.6619F, -2.9F, -0.8F, 1.3238F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(18.2F, -14.6F, -9.8F, 1.5708F, 1.3464F, -1.5708F));
        trim.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(252, 231).addBox(-0.6619F, -2.9F, -0.8F, 1.3238F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(18.2F, -14.6F, -9.8F, 1.5708F, 0.8976F, -1.5708F));
        trim.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(258, 231).addBox(-0.6619F, -2.9F, -0.8F, 1.3238F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(18.2F, -14.6F, -9.8F, 1.5708F, 0.4488F, -1.5708F));
        trim.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(264, 231).addBox(-0.6619F, -2.9F, -0.8F, 1.3238F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(18.2F, -14.6F, -9.8F, 1.5708F, 0.0F, -1.5708F));
        trim.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(270, 231).addBox(-0.6619F, -2.9F, -0.8F, 1.3238F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(18.2F, -14.6F, -9.8F, 1.5708F, -0.4488F, -1.5708F));
        trim.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(276, 231).addBox(-0.6619F, -2.9F, -0.8F, 1.3238F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(18.2F, -14.6F, -9.8F, 1.5708F, -0.8976F, -1.5708F));
        trim.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(282, 231).addBox(-0.6619F, -2.9F, -0.8F, 1.3238F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(18.2F, -14.6F, -9.8F, 1.5708F, -1.3464F, -1.5708F));
        trim.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(187, 211).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 0.0F, N), PartPose.offsetAndRotation(19.0F, -14.6F, -9.8F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(502, 221).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(19.0F, -14.6F, -9.8F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(502, 226).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(19.5F, -14.6F, -9.8F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(379, 251).addBox(-1.7F, -1.7F, 0.0F, 3.4F, 3.4F, 0.0F, N), PartPose.offsetAndRotation(-17.85F, -32.4F, -12.6F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(386, 251).addBox(-1.7F, -1.7F, 0.0F, 3.4F, 3.4F, 0.0F, N), PartPose.offsetAndRotation(-17.85F, -32.4F, -8.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(70, 264).addBox(-1.2F, -1.2F, 0.0F, 2.4F, 2.4F, 0.0F, N), PartPose.offsetAndRotation(-17.85F, -28.2F, -13.4F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(75, 264).addBox(-1.2F, -1.2F, 0.0F, 2.4F, 2.4F, 0.0F, N), PartPose.offsetAndRotation(-17.85F, -28.2F, -10.2F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(80, 264).addBox(-1.2F, -1.2F, 0.0F, 2.4F, 2.4F, 0.0F, N), PartPose.offsetAndRotation(-17.85F, -28.2F, -7.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(288, 258).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-18.9F, -20.4F, -13.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(135, 264).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-18.9F, -20.4F, -13.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(140, 264).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-19.4F, -20.4F, -13.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(300, 258).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-18.9F, -20.4F, -7.6F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(195, 264).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-18.9F, -20.4F, -7.6F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(200, 264).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-19.4F, -20.4F, -7.6F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(288, 231).addBox(-0.6619F, -2.9F, -0.8F, 1.3238F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(-18.2F, -14.6F, -9.8F, -1.5708F, -1.3464F, 1.5708F));
        trim.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(294, 231).addBox(-0.6619F, -2.9F, -0.8F, 1.3238F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(-18.2F, -14.6F, -9.8F, -1.5708F, -0.8976F, 1.5708F));
        trim.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(300, 231).addBox(-0.6619F, -2.9F, -0.8F, 1.3238F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(-18.2F, -14.6F, -9.8F, -1.5708F, -0.4488F, 1.5708F));
        trim.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(306, 231).addBox(-0.6619F, -2.9F, -0.8F, 1.3238F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(-18.2F, -14.6F, -9.8F, -1.5708F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(312, 231).addBox(-0.6619F, -2.9F, -0.8F, 1.3238F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(-18.2F, -14.6F, -9.8F, -1.5708F, 0.4488F, 1.5708F));
        trim.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(318, 231).addBox(-0.6619F, -2.9F, -0.8F, 1.3238F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(-18.2F, -14.6F, -9.8F, -1.5708F, 0.8976F, 1.5708F));
        trim.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(324, 231).addBox(-0.6619F, -2.9F, -0.8F, 1.3238F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(-18.2F, -14.6F, -9.8F, -1.5708F, 1.3464F, 1.5708F));
        trim.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(330, 231).addBox(-0.6619F, -2.9F, -0.8F, 1.3238F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(-18.2F, -14.6F, -9.8F, 1.5708F, 1.3464F, -1.5708F));
        trim.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(336, 231).addBox(-0.6619F, -2.9F, -0.8F, 1.3238F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(-18.2F, -14.6F, -9.8F, 1.5708F, 0.8976F, -1.5708F));
        trim.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(342, 231).addBox(-0.6619F, -2.9F, -0.8F, 1.3238F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(-18.2F, -14.6F, -9.8F, 1.5708F, 0.4488F, -1.5708F));
        trim.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(348, 231).addBox(-0.6619F, -2.9F, -0.8F, 1.3238F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(-18.2F, -14.6F, -9.8F, 1.5708F, 0.0F, -1.5708F));
        trim.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(354, 231).addBox(-0.6619F, -2.9F, -0.8F, 1.3238F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(-18.2F, -14.6F, -9.8F, 1.5708F, -0.4488F, -1.5708F));
        trim.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(360, 231).addBox(-0.6619F, -2.9F, -0.8F, 1.3238F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(-18.2F, -14.6F, -9.8F, 1.5708F, -0.8976F, -1.5708F));
        trim.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(366, 231).addBox(-0.6619F, -2.9F, -0.8F, 1.3238F, 2.9F, 1.6F, D), PartPose.offsetAndRotation(-18.2F, -14.6F, -9.8F, 1.5708F, -1.3464F, -1.5708F));
        trim.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(211, 211).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 0.0F, N), PartPose.offsetAndRotation(-19.0F, -14.6F, -9.8F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(68, 227).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(-19.0F, -14.6F, -9.8F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(78, 227).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(-19.5F, -14.6F, -9.8F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(138, 182).addBox(-8.0F, -3.55F, 0.0F, 16.0F, 7.1F, 0.0F, N), PartPose.offsetAndRotation(18.1F, -39.45F, 4.2F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(170, 182).addBox(-8.0F, -3.55F, 0.0F, 16.0F, 7.1F, 0.0F, N), PartPose.offsetAndRotation(-18.1F, -39.45F, 4.2F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(422, 189).addBox(-8.0F, -3.55F, 0.0F, 16.0F, 7.1F, 0.0F, N), PartPose.offsetAndRotation(18.1F, -39.45F, 20.2F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(454, 189).addBox(-8.0F, -3.55F, 0.0F, 16.0F, 7.1F, 0.0F, N), PartPose.offsetAndRotation(-18.1F, -39.45F, 20.2F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(138, 190).addBox(-8.0F, -3.55F, 0.0F, 16.0F, 7.1F, 0.0F, N), PartPose.offsetAndRotation(18.1F, -39.45F, 36.2F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(170, 190).addBox(-8.0F, -3.55F, 0.0F, 16.0F, 7.1F, 0.0F, N), PartPose.offsetAndRotation(-18.1F, -39.45F, 36.2F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(352, 190).addBox(-6.0F, -3.55F, 0.0F, 12.0F, 7.1F, 0.0F, N), PartPose.offsetAndRotation(18.1F, -39.45F, 50.2F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(376, 190).addBox(-6.0F, -3.55F, 0.0F, 12.0F, 7.1F, 0.0F, N), PartPose.offsetAndRotation(-18.1F, -39.45F, 50.2F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(0, 205).addBox(-14.3F, -3.0F, 0.0F, 28.6F, 6.0F, 0.0F, N), PartPose.offsetAndRotation(18.14F, -39.9F, 10.5F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(269, 204).addBox(-15.5F, -3.0F, 0.0F, 31.0F, 6.0F, 0.0F, N), PartPose.offsetAndRotation(18.14F, -39.9F, 40.3F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(58, 205).addBox(-14.3F, -3.0F, 0.0F, 28.6F, 6.0F, 0.0F, N), PartPose.offsetAndRotation(-18.14F, -39.9F, 10.5F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(331, 204).addBox(-15.5F, -3.0F, 0.0F, 31.0F, 6.0F, 0.0F, N), PartPose.offsetAndRotation(-18.14F, -39.9F, 40.3F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(260, 198).addBox(-2.0174F, -3.1F, -9.1F, 4.0348F, 6.2F, 0.2F, NSWDU), PartPose.offsetAndRotation(14.7F, -7.0F, -40.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(260, 198).addBox(-2.0174F, -3.1F, -9.1F, 4.0348F, 6.2F, 0.2F, NSD), PartPose.offsetAndRotation(14.7F, -7.0F, -40.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(260, 198).addBox(-2.0174F, -3.1F, -9.1F, 4.0348F, 6.2F, 0.2F, SD), PartPose.offsetAndRotation(14.7F, -7.0F, -40.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(260, 198).addBox(-2.0174F, -3.1F, -9.1F, 4.0348F, 6.2F, 0.2F, NSD), PartPose.offsetAndRotation(14.7F, -7.0F, -40.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(260, 198).addBox(-2.0174F, -3.1F, -9.1F, 4.0348F, 6.2F, 0.2F, NSD), PartPose.offsetAndRotation(14.7F, -7.0F, -40.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(260, 198).addBox(-2.0174F, -3.1F, -9.1F, 4.0348F, 6.2F, 0.2F, NSD), PartPose.offsetAndRotation(14.7F, -7.0F, -40.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(260, 198).addBox(-2.0174F, -3.1F, -9.1F, 4.0348F, 6.2F, 0.2F, NSD), PartPose.offsetAndRotation(14.7F, -7.0F, -40.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(260, 198).addBox(-2.0174F, -3.1F, -9.1F, 4.0348F, 6.2F, 0.2F, NSEDU), PartPose.offsetAndRotation(14.7F, -7.0F, -40.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(402, 41).addBox(-8.9F, -8.9F, 0.0F, 17.8F, 17.8F, 0.0F, N), PartPose.offsetAndRotation(11.6F, -7.0F, -40.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(260, 198).addBox(-2.0174F, -3.1F, -9.1F, 4.0348F, 6.2F, 0.2F, NSWDU), PartPose.offsetAndRotation(-14.7F, -7.0F, -40.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(260, 198).addBox(-2.0174F, -3.1F, -9.1F, 4.0348F, 6.2F, 0.2F, NSU), PartPose.offsetAndRotation(-14.7F, -7.0F, -40.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(260, 198).addBox(-2.0174F, -3.1F, -9.1F, 4.0348F, 6.2F, 0.2F, NSU), PartPose.offsetAndRotation(-14.7F, -7.0F, -40.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(260, 198).addBox(-2.0174F, -3.1F, -9.1F, 4.0348F, 6.2F, 0.2F, NSU), PartPose.offsetAndRotation(-14.7F, -7.0F, -40.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(260, 198).addBox(-2.0174F, -3.1F, -9.1F, 4.0348F, 6.2F, 0.2F, NSU), PartPose.offsetAndRotation(-14.7F, -7.0F, -40.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(260, 198).addBox(-2.0174F, -3.1F, -9.1F, 4.0348F, 6.2F, 0.2F, NSU), PartPose.offsetAndRotation(-14.7F, -7.0F, -40.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(260, 198).addBox(-2.0174F, -3.1F, -9.1F, 4.0348F, 6.2F, 0.2F, NSU), PartPose.offsetAndRotation(-14.7F, -7.0F, -40.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(260, 198).addBox(-2.0174F, -3.1F, -9.1F, 4.0348F, 6.2F, 0.2F, NSEDU), PartPose.offsetAndRotation(-14.7F, -7.0F, -40.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(438, 41).addBox(-8.9F, -8.9F, 0.0F, 17.8F, 17.8F, 0.0F, N), PartPose.offsetAndRotation(-11.6F, -7.0F, -40.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(436, 162).addBox(-2.0174F, -4.5F, -9.1F, 4.0348F, 9.0F, 0.2F, NSWDU), PartPose.offsetAndRotation(13.3F, -7.0F, 26.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(436, 162).addBox(-2.0174F, -4.5F, -9.1F, 4.0348F, 9.0F, 0.2F, NSD), PartPose.offsetAndRotation(13.3F, -7.0F, 26.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(436, 162).addBox(-2.0174F, -4.5F, -9.1F, 4.0348F, 9.0F, 0.2F, NSD), PartPose.offsetAndRotation(13.3F, -7.0F, 26.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(436, 162).addBox(-2.0174F, -4.5F, -9.1F, 4.0348F, 9.0F, 0.2F, SD), PartPose.offsetAndRotation(13.3F, -7.0F, 26.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(436, 162).addBox(-2.0174F, -4.5F, -9.1F, 4.0348F, 9.0F, 0.2F, SD), PartPose.offsetAndRotation(13.3F, -7.0F, 26.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(436, 162).addBox(-2.0174F, -4.5F, -9.1F, 4.0348F, 9.0F, 0.2F, SD), PartPose.offsetAndRotation(13.3F, -7.0F, 26.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(436, 162).addBox(-2.0174F, -4.5F, -9.1F, 4.0348F, 9.0F, 0.2F, NSD), PartPose.offsetAndRotation(13.3F, -7.0F, 26.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(436, 162).addBox(-2.0174F, -4.5F, -9.1F, 4.0348F, 9.0F, 0.2F, NSEDU), PartPose.offsetAndRotation(13.3F, -7.0F, 26.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(474, 41).addBox(-8.9F, -8.9F, 0.0F, 17.8F, 17.8F, 0.0F, N), PartPose.offsetAndRotation(8.8F, -7.0F, 26.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(436, 162).addBox(-2.0174F, -4.5F, -9.1F, 4.0348F, 9.0F, 0.2F, NSWDU), PartPose.offsetAndRotation(-13.3F, -7.0F, 26.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(436, 162).addBox(-2.0174F, -4.5F, -9.1F, 4.0348F, 9.0F, 0.2F, NSU), PartPose.offsetAndRotation(-13.3F, -7.0F, 26.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(436, 162).addBox(-2.0174F, -4.5F, -9.1F, 4.0348F, 9.0F, 0.2F, NSU), PartPose.offsetAndRotation(-13.3F, -7.0F, 26.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(436, 162).addBox(-2.0174F, -4.5F, -9.1F, 4.0348F, 9.0F, 0.2F, SU), PartPose.offsetAndRotation(-13.3F, -7.0F, 26.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(436, 162).addBox(-2.0174F, -4.5F, -9.1F, 4.0348F, 9.0F, 0.2F, SU), PartPose.offsetAndRotation(-13.3F, -7.0F, 26.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(436, 162).addBox(-2.0174F, -4.5F, -9.1F, 4.0348F, 9.0F, 0.2F, SU), PartPose.offsetAndRotation(-13.3F, -7.0F, 26.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(436, 162).addBox(-2.0174F, -4.5F, -9.1F, 4.0348F, 9.0F, 0.2F, NSU), PartPose.offsetAndRotation(-13.3F, -7.0F, 26.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(436, 162).addBox(-2.0174F, -4.5F, -9.1F, 4.0348F, 9.0F, 0.2F, NSEDU), PartPose.offsetAndRotation(-13.3F, -7.0F, 26.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(311, 45).addBox(-8.9F, -8.9F, 0.0F, 17.8F, 17.8F, 0.0F, N), PartPose.offsetAndRotation(-8.8F, -7.0F, 26.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(436, 162).addBox(-2.0174F, -4.5F, -9.1F, 4.0348F, 9.0F, 0.2F, NSWDU), PartPose.offsetAndRotation(13.3F, -7.0F, 41.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(436, 162).addBox(-2.0174F, -4.5F, -9.1F, 4.0348F, 9.0F, 0.2F, NSD), PartPose.offsetAndRotation(13.3F, -7.0F, 41.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(436, 162).addBox(-2.0174F, -4.5F, -9.1F, 4.0348F, 9.0F, 0.2F, NSD), PartPose.offsetAndRotation(13.3F, -7.0F, 41.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(436, 162).addBox(-2.0174F, -4.5F, -9.1F, 4.0348F, 9.0F, 0.2F, SD), PartPose.offsetAndRotation(13.3F, -7.0F, 41.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(436, 162).addBox(-2.0174F, -4.5F, -9.1F, 4.0348F, 9.0F, 0.2F, SD), PartPose.offsetAndRotation(13.3F, -7.0F, 41.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(436, 162).addBox(-2.0174F, -4.5F, -9.1F, 4.0348F, 9.0F, 0.2F, SD), PartPose.offsetAndRotation(13.3F, -7.0F, 41.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(436, 162).addBox(-2.0174F, -4.5F, -9.1F, 4.0348F, 9.0F, 0.2F, NSD), PartPose.offsetAndRotation(13.3F, -7.0F, 41.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(436, 162).addBox(-2.0174F, -4.5F, -9.1F, 4.0348F, 9.0F, 0.2F, NSEDU), PartPose.offsetAndRotation(13.3F, -7.0F, 41.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(347, 45).addBox(-8.9F, -8.9F, 0.0F, 17.8F, 17.8F, 0.0F, N), PartPose.offsetAndRotation(8.8F, -7.0F, 41.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(436, 162).addBox(-2.0174F, -4.5F, -9.1F, 4.0348F, 9.0F, 0.2F, NSWDU), PartPose.offsetAndRotation(-13.3F, -7.0F, 41.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(436, 162).addBox(-2.0174F, -4.5F, -9.1F, 4.0348F, 9.0F, 0.2F, NSU), PartPose.offsetAndRotation(-13.3F, -7.0F, 41.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(436, 162).addBox(-2.0174F, -4.5F, -9.1F, 4.0348F, 9.0F, 0.2F, NSU), PartPose.offsetAndRotation(-13.3F, -7.0F, 41.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(436, 162).addBox(-2.0174F, -4.5F, -9.1F, 4.0348F, 9.0F, 0.2F, SU), PartPose.offsetAndRotation(-13.3F, -7.0F, 41.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(436, 162).addBox(-2.0174F, -4.5F, -9.1F, 4.0348F, 9.0F, 0.2F, SU), PartPose.offsetAndRotation(-13.3F, -7.0F, 41.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(436, 162).addBox(-2.0174F, -4.5F, -9.1F, 4.0348F, 9.0F, 0.2F, SU), PartPose.offsetAndRotation(-13.3F, -7.0F, 41.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(436, 162).addBox(-2.0174F, -4.5F, -9.1F, 4.0348F, 9.0F, 0.2F, NSU), PartPose.offsetAndRotation(-13.3F, -7.0F, 41.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(436, 162).addBox(-2.0174F, -4.5F, -9.1F, 4.0348F, 9.0F, 0.2F, NSEDU), PartPose.offsetAndRotation(-13.3F, -7.0F, 41.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(89, 48).addBox(-8.9F, -8.9F, 0.0F, 17.8F, 17.8F, 0.0F, N), PartPose.offsetAndRotation(-8.8F, -7.0F, 41.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(354, 258).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(10.4F, -45.0F, 53.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(360, 258).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(8.8F, -45.0F, 53.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(414, 258).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(12.3F, -45.0F, 53.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(420, 258).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(10.7F, -45.0F, 53.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(474, 260).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(14.2F, -45.0F, 53.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(480, 260).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(12.6F, -45.0F, 53.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(24, 261).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(16.1F, -45.0F, 53.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(30, 261).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(14.5F, -45.0F, 53.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(84, 261).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-8.8F, -45.0F, 53.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(90, 261).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-10.4F, -45.0F, 53.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(144, 261).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-10.7F, -45.0F, 53.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(150, 261).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-12.3F, -45.0F, 53.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(204, 261).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-12.6F, -45.0F, 53.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(210, 261).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-14.2F, -45.0F, 53.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(264, 261).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-14.5F, -45.0F, 53.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(270, 261).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-16.1F, -45.0F, 53.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(321, 0).addBox(-17.2F, -12.0F, 0.0F, 34.4F, 24.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -24.0F, 56.6F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(276, 261).addBox(7.0F, -30.4F, -50.75F, 2.0F, 1.6F, 0.75F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -24.0732F, 7.7874F, 0.4363F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(485, 180).addBox(-3.6F, -3.35F, -0.7F, 7.2F, 6.7F, 1.4F, NWEDU), PartPose.offsetAndRotation(9.0F, -25.1F, -41.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(492, 94).addBox(5.5F, -38.0F, -38.7F, 7.0F, 12.6F, 1.4F, NSWED)
            .texOffs(506, 136).addBox(11.7F, -36.0F, -39.5F, 1.0F, 9.4F, 2.0F, NSWED)
            .texOffs(0, 144).addBox(5.3F, -36.0F, -39.5F, 1.0F, 9.4F, 2.0F, NSWED)
            .texOffs(454, 226).addBox(6.9F, -42.3F, -38.9F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE)
            .texOffs(410, 109).addBox(-12.5F, -38.0F, -38.7F, 7.0F, 12.6F, 1.4F, NSWED)
            .texOffs(18, 144).addBox(-6.3F, -36.0F, -39.5F, 1.0F, 9.4F, 2.0F, NSWED)
            .texOffs(24, 144).addBox(-12.7F, -36.0F, -39.5F, 1.0F, 9.4F, 2.0F, NSWED)
            .texOffs(490, 226).addBox(-11.1F, -42.3F, -38.9F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 7.3872F, -6.1157F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(228, 181).addBox(-3.6F, -3.35F, -0.7F, 7.2F, 6.7F, 1.4F, NWEU), PartPose.offsetAndRotation(8.0F, -25.1F, -25.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(46, 103).addBox(4.5F, -38.0F, -22.7F, 7.0F, 12.6F, 1.4F, NWED)
            .texOffs(6, 144).addBox(10.7F, -36.0F, -23.5F, 1.0F, 9.4F, 2.0F, NWED)
            .texOffs(12, 144).addBox(4.3F, -36.0F, -23.5F, 1.0F, 9.4F, 2.0F, NWED)
            .texOffs(466, 226).addBox(5.9F, -42.3F, -22.9F, 4.2F, 2.7F, 1.5F, NED)
            .texOffs(427, 109).addBox(-11.5F, -38.0F, -22.7F, 7.0F, 12.6F, 1.4F, NWED)
            .texOffs(506, 148).addBox(-5.3F, -36.0F, -23.5F, 1.0F, 9.4F, 2.0F, NWED)
            .texOffs(493, 149).addBox(-11.7F, -36.0F, -23.5F, 1.0F, 9.4F, 2.0F, NWED)
            .texOffs(0, 227).addBox(-10.1F, -42.3F, -22.9F, 4.2F, 2.7F, 1.5F, NWD), PartPose.offsetAndRotation(0.0F, 4.0606F, -5.7661F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(193, 252).addBox(-5.0F, -1.5F, -0.6213F, 10.0F, 1.5F, 1.2426F, D), PartPose.offsetAndRotation(14.6F, -32.0F, -20.0F, -1.1781F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(216, 252).addBox(-5.0F, -1.5F, -0.6213F, 10.0F, 1.5F, 1.2426F, D), PartPose.offsetAndRotation(14.6F, -32.0F, -20.0F, -0.3927F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(239, 252).addBox(-5.0F, -1.5F, -0.6213F, 10.0F, 1.5F, 1.2426F, D), PartPose.offsetAndRotation(14.6F, -32.0F, -20.0F, 0.3927F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(262, 252).addBox(-5.0F, -1.5F, -0.6213F, 10.0F, 1.5F, 1.2426F, D), PartPose.offsetAndRotation(14.6F, -32.0F, -20.0F, 1.1781F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(285, 252).addBox(-5.0F, -1.5F, -0.6213F, 10.0F, 1.5F, 1.2426F, D), PartPose.offsetAndRotation(14.6F, -32.0F, -20.0F, 1.9635F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(446, 254).addBox(-5.0F, -1.5F, -0.6213F, 10.0F, 1.5F, 1.2426F, D), PartPose.offsetAndRotation(14.6F, -32.0F, -20.0F, 2.7489F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(469, 254).addBox(-5.0F, -1.5F, -0.6213F, 10.0F, 1.5F, 1.2426F, D), PartPose.offsetAndRotation(14.6F, -32.0F, -20.0F, -2.7489F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(0, 255).addBox(-5.0F, -1.5F, -0.6213F, 10.0F, 1.5F, 1.2426F, D), PartPose.offsetAndRotation(14.6F, -32.0F, -20.0F, -1.9635F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(393, 251).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(14.6F, -27.0F, -20.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(400, 251).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(14.6F, -37.0F, -20.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(262, 244).addBox(-4.2F, -0.2F, -1.7F, 8.4F, 0.4F, 3.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(8.0F, -46.6F, -56.5F, -0.1396F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(246, 181).addBox(-3.6F, -3.35F, -0.7F, 7.2F, 6.7F, 1.4F, NWEDU), PartPose.offsetAndRotation(-9.0F, -25.1F, -41.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(264, 181).addBox(-3.6F, -3.35F, -0.7F, 7.2F, 6.7F, 1.4F, NWEU), PartPose.offsetAndRotation(-8.0F, -25.1F, -25.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(46, 255).addBox(-5.0F, -1.5F, -0.6213F, 10.0F, 1.5F, 1.2426F, D), PartPose.offsetAndRotation(-14.6F, -32.0F, -20.0F, -0.3927F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(69, 255).addBox(-5.0F, -1.5F, -0.6213F, 10.0F, 1.5F, 1.2426F, D), PartPose.offsetAndRotation(-14.6F, -32.0F, -20.0F, 0.3927F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(92, 255).addBox(-5.0F, -1.5F, -0.6213F, 10.0F, 1.5F, 1.2426F, D), PartPose.offsetAndRotation(-14.6F, -32.0F, -20.0F, 1.1781F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(115, 255).addBox(-5.0F, -1.5F, -0.6213F, 10.0F, 1.5F, 1.2426F, D), PartPose.offsetAndRotation(-14.6F, -32.0F, -20.0F, 1.9635F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(138, 255).addBox(-5.0F, -1.5F, -0.6213F, 10.0F, 1.5F, 1.2426F, D), PartPose.offsetAndRotation(-14.6F, -32.0F, -20.0F, 2.7489F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(161, 255).addBox(-5.0F, -1.5F, -0.6213F, 10.0F, 1.5F, 1.2426F, D), PartPose.offsetAndRotation(-14.6F, -32.0F, -20.0F, -2.7489F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(407, 251).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(-14.6F, -27.0F, -20.0F, 1.5708F, 0.0F, 0.0F));
    }

    private static void trim3(PartDefinition root) {
        PartDefinition trim = root.getChild("trim");
        trim.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(414, 251).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(-14.6F, -37.0F, -20.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(286, 244).addBox(-4.2F, -0.2F, -1.7F, 8.4F, 0.4F, 3.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(-8.0F, -46.6F, -56.5F, -0.1396F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(115, 191).addBox(-1.4608F, -6.4F, -0.6F, 2.9215F, 6.4F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -44.4F, 50.6F, -1.5708F, 0.2244F, 0.0F));
        trim.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(124, 191).addBox(-1.4608F, -6.4F, -0.6F, 2.9215F, 6.4F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -44.4F, 50.6F, -1.5708F, 0.6732F, 0.0F));
        trim.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(0, 193).addBox(-1.4608F, -6.4F, -0.6F, 2.9215F, 6.4F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -44.4F, 50.6F, -1.5708F, 1.122F, 0.0F));
        trim.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(417, 197).addBox(-1.4608F, -6.4F, -0.6F, 2.9215F, 6.4F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -44.4F, 50.6F, -1.5708F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(426, 197).addBox(-1.4608F, -6.4F, -0.6F, 2.9215F, 6.4F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -44.4F, 50.6F, 1.5708F, 1.122F, 3.1416F));
        trim.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(435, 197).addBox(-1.4608F, -6.4F, -0.6F, 2.9215F, 6.4F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -44.4F, 50.6F, 1.5708F, 0.6732F, 3.1416F));
        trim.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(444, 197).addBox(-1.4608F, -6.4F, -0.6F, 2.9215F, 6.4F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -44.4F, 50.6F, 1.5708F, 0.2244F, 3.1416F));
        trim.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(453, 197).addBox(-1.4608F, -6.4F, -0.6F, 2.9215F, 6.4F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -44.4F, 50.6F, 1.5708F, -0.2244F, -3.1416F));
        trim.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(462, 197).addBox(-1.4608F, -6.4F, -0.6F, 2.9215F, 6.4F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -44.4F, 50.6F, 1.5708F, -0.6732F, -3.1416F));
        trim.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(471, 197).addBox(-1.4608F, -6.4F, -0.6F, 2.9215F, 6.4F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -44.4F, 50.6F, 1.5708F, -1.122F, -3.1416F));
        trim.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(480, 197).addBox(-1.4608F, -6.4F, -0.6F, 2.9215F, 6.4F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -44.4F, 50.6F, -1.5708F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(489, 197).addBox(-1.4608F, -6.4F, -0.6F, 2.9215F, 6.4F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -44.4F, 50.6F, -1.5708F, -1.122F, 0.0F));
        trim.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(498, 197).addBox(-1.4608F, -6.4F, -0.6F, 2.9215F, 6.4F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -44.4F, 50.6F, -1.5708F, -0.6732F, 0.0F));
        trim.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(133, 198).addBox(-1.4608F, -6.4F, -0.6F, 2.9215F, 6.4F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -44.4F, 50.6F, -1.5708F, -0.2244F, 0.0F));
        trim.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(91, 114).addBox(-6.75F, -6.75F, 0.0F, 13.5F, 13.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -45.0F, 50.6F, -1.5708F, 0.0F, 0.0F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(314, 261).addBox(9.1F, -5.2F, -66.6F, 1.0F, 0.8F, 1.4F, CubeDeformation.NONE)
            .texOffs(357, 288).addBox(9.1F, -4.4F, -66.6F, 1.0F, 0.8F, 0.6F, NSWEU)
            .texOffs(339, 261).addBox(-10.1F, -5.2F, -66.6F, 1.0F, 0.8F, 1.4F, CubeDeformation.NONE)
            .texOffs(361, 288).addBox(-10.1F, -4.4F, -66.6F, 1.0F, 0.8F, 0.6F, NSWEU)
            .texOffs(446, 251).addBox(0.0F, -30.3F, -61.0F, 14.6F, 1.1F, 1.0F, NSEDU)
            .texOffs(478, 251).addBox(-14.6F, -30.3F, -61.0F, 14.6F, 1.1F, 1.0F, NSWDU)
            .texOffs(318, 264).addBox(5.6F, -54.6F, -42.4F, 0.8F, 1.4F, 1.0F, NSWEU)
            .texOffs(322, 264).addBox(-6.4F, -54.6F, -42.4F, 0.8F, 1.4F, 1.0F, NSWEU)
            .texOffs(192, 277).addBox(-6.0F, -55.0F, -33.2F, 12.0F, 1.2F, 0.4F, NWED)
            .texOffs(326, 264).addBox(18.45F, -25.2F, -14.75F, 0.9F, 1.2F, 1.1F, NSEDU)
            .texOffs(330, 264).addBox(18.45F, -25.2F, -12.65F, 0.9F, 1.2F, 1.1F, NSEDU)
            .texOffs(334, 264).addBox(18.45F, -25.2F, -10.55F, 0.9F, 1.2F, 1.1F, NSEDU)
            .texOffs(338, 264).addBox(18.45F, -25.2F, -8.45F, 0.9F, 1.2F, 1.1F, NSEDU)
            .texOffs(342, 264).addBox(18.45F, -25.2F, -6.35F, 0.9F, 1.2F, 1.1F, NSEDU)
            .texOffs(394, 264).addBox(-19.35F, -25.2F, -14.75F, 0.9F, 1.2F, 1.1F, NSWDU)
            .texOffs(398, 264).addBox(-19.35F, -25.2F, -12.65F, 0.9F, 1.2F, 1.1F, NSWDU)
            .texOffs(402, 264).addBox(-19.35F, -25.2F, -10.55F, 0.9F, 1.2F, 1.1F, NSWDU)
            .texOffs(406, 264).addBox(-19.35F, -25.2F, -8.45F, 0.9F, 1.2F, 1.1F, NSWDU)
            .texOffs(410, 264).addBox(-19.35F, -25.2F, -6.35F, 0.9F, 1.2F, 1.1F, NSWDU)
            .texOffs(390, 0).addBox(17.6F, -35.4F, -3.1F, 0.65F, 22.8F, 0.8F, NSWE)
            .texOffs(393, 0).addBox(17.6F, -35.4F, 13.9F, 0.65F, 22.8F, 0.8F, NSWE)
            .texOffs(296, 29).addBox(17.6F, -35.4F, 15.9F, 0.65F, 17.4F, 0.8F, NSWE)
            .texOffs(299, 29).addBox(17.6F, -35.4F, 32.1F, 0.65F, 17.4F, 0.8F, NSWE)
            .texOffs(302, 29).addBox(17.6F, -35.4F, 33.9F, 0.65F, 17.4F, 0.8F, NSWE)
            .texOffs(305, 29).addBox(17.6F, -35.4F, 49.7F, 0.65F, 17.4F, 0.8F, NSWE)
            .texOffs(396, 0).addBox(-18.5F, -35.4F, -3.1F, 0.65F, 22.8F, 0.8F, NSWE)
            .texOffs(399, 0).addBox(-18.5F, -35.4F, 13.9F, 0.65F, 22.8F, 0.8F, NSWE)
            .texOffs(308, 29).addBox(-18.5F, -35.4F, 15.9F, 0.65F, 17.4F, 0.8F, NSWE)
            .texOffs(0, 33).addBox(-18.5F, -35.4F, 32.1F, 0.65F, 17.4F, 0.8F, NSWE)
            .texOffs(3, 33).addBox(-18.5F, -35.4F, 33.9F, 0.65F, 17.4F, 0.8F, NSWE)
            .texOffs(6, 33).addBox(-18.5F, -35.4F, 49.7F, 0.65F, 17.4F, 0.8F, NSWE)
            .texOffs(374, 284).addBox(-3.8F, -11.95F, 57.65F, 7.6F, 0.7F, 0.7F, NSDU)
            .texOffs(391, 284).addBox(-3.8F, -15.95F, 57.65F, 7.6F, 0.7F, 0.7F, SDU)
            .texOffs(408, 284).addBox(-3.8F, -19.95F, 57.65F, 7.6F, 0.7F, 0.7F, SDU)
            .texOffs(425, 284).addBox(-3.8F, -23.95F, 57.65F, 7.6F, 0.7F, 0.7F, SDU)
            .texOffs(442, 284).addBox(-3.8F, -27.95F, 57.65F, 7.6F, 0.7F, 0.7F, SDU)
            .texOffs(459, 284).addBox(-3.8F, -31.95F, 57.65F, 7.6F, 0.7F, 0.7F, NSDU)
            .texOffs(476, 284).addBox(-3.8F, -35.95F, 57.65F, 7.6F, 0.7F, 0.7F, NSDU)
            .texOffs(493, 284).addBox(-3.8F, -39.95F, 57.65F, 7.6F, 0.7F, 0.7F, NSDU)
            .texOffs(0, 285).addBox(-3.8F, -43.95F, 57.65F, 7.6F, 0.7F, 0.7F, NSDU)
            .texOffs(280, 291).addBox(-16.4F, -30.8F, -55.7F, 32.8F, 0.4F, 0.22F, SWD)
            .texOffs(339, 288).addBox(13.9F, -30.55F, -55.7F, 2.2F, 1.1F, 0.35F, SWED)
            .texOffs(345, 288).addBox(-16.1F, -30.55F, -55.7F, 2.2F, 1.1F, 0.35F, SWED)
            .texOffs(351, 288).addBox(-4.7F, -30.55F, -55.7F, 2.2F, 1.1F, 0.35F, SWED)
            .texOffs(233, 285).addBox(-10.6F, -28.9F, -56.5F, 5.2F, 1.2F, 0.3F, SWE)
            .texOffs(220, 264).addBox(-16.6F, -24.5F, -53.3F, 0.5F, 0.5F, 1.6F, SED)
            .texOffs(225, 264).addBox(16.1F, -24.5F, -53.3F, 0.5F, 0.5F, 1.6F, SWD), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(175, 275).addBox(-7.6146F, -0.56F, -0.36F, 15.2291F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(17.0808F, -39.3729F, -56.0205F, -1.5708F, 0.0526F, 1.5382F));
        trim_detail.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(207, 275).addBox(-7.6145F, -0.56F, -0.36F, 15.2291F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(-17.0808F, -39.3729F, -56.0205F, -1.5708F, 0.0526F, 1.6034F));
        trim_detail.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(0, 271).addBox(-9.0496F, -0.42F, -0.3F, 18.0993F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(16.7068F, -39.1804F, -58.95F, -1.5708F, 0.0996F, 1.5382F));
        trim_detail.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(38, 271).addBox(-9.0497F, -0.42F, -0.3F, 18.0993F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-16.7068F, -39.1804F, -58.95F, -1.5708F, 0.0996F, 1.6034F));
        trim_detail.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(76, 271).addBox(-9.0097F, -0.42F, -0.3F, 18.0196F, 0.84F, 0.6F, NSWDU), PartPose.offsetAndRotation(16.7068F, -39.1804F, -16.65F, -1.5708F, -0.0333F, 1.5382F));
        trim_detail.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(114, 271).addBox(-9.0098F, -0.42F, -0.3F, 18.0196F, 0.84F, 0.6F, NEDU), PartPose.offsetAndRotation(-16.7068F, -39.1804F, -16.65F, -1.5708F, -0.0333F, 1.6034F));
        trim_detail.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(470, 266).addBox(-9.0496F, -0.24F, -0.5F, 18.0993F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(16.1065F, -39.2F, -59.3F, -1.5708F, 0.0996F, 1.5382F));
        trim_detail.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(470, 268).addBox(-9.0497F, -0.24F, -0.5F, 18.0993F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-16.1065F, -39.2F, -59.3F, -1.5708F, 0.0996F, 1.6034F));
        trim_detail.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(412, 269).addBox(-9.0098F, -0.24F, -0.5F, 18.0196F, 0.48F, 1.0F, NSWED), PartPose.offsetAndRotation(16.1065F, -39.2F, -16.3F, -1.5708F, -0.0333F, 1.5382F));
        trim_detail.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(451, 270).addBox(-9.0098F, -0.24F, -0.5F, 18.0196F, 0.48F, 1.0F, NSWED), PartPose.offsetAndRotation(-16.1065F, -39.2F, -16.3F, -1.5708F, -0.0333F, 1.6034F));
        trim_detail.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(86, 49).addBox(-0.45F, -17.8F, -0.3F, 0.9F, 17.4F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -30.2F, -60.2F, 0.0995F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(403, 274).addBox(-8.3F, -0.32F, -0.32F, 16.6F, 0.64F, 0.64F, CubeDeformation.NONE), PartPose.offsetAndRotation(18.5F, -22.3F, -57.4F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(140, 277).addBox(-6.0F, -0.32F, -0.32F, 12.0F, 0.64F, 0.64F, NWEDU), PartPose.offsetAndRotation(18.5F, -24.0F, -40.6F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(110, 287).addBox(-44.8F, -22.8F, -18.1F, 2.8F, 1.4F, 0.6F, CubeDeformation.NONE)
            .texOffs(117, 287).addBox(-21.8F, -22.8F, -18.1F, 2.8F, 1.4F, 0.6F, CubeDeformation.NONE)
            .texOffs(124, 287).addBox(-44.8F, -22.8F, 17.9F, 2.8F, 1.4F, 0.6F, CubeDeformation.NONE)
            .texOffs(131, 287).addBox(-21.8F, -22.8F, 17.9F, 2.8F, 1.4F, 0.6F, CubeDeformation.NONE)
            .texOffs(37, 273).addBox(-3.1F, -35.8F, -18.25F, 17.8F, 1.0F, 0.65F, CubeDeformation.NONE)
            .texOffs(74, 273).addBox(-3.1F, -13.4F, -18.25F, 17.8F, 1.0F, 0.65F, NSWEU)
            .texOffs(81, 285).addBox(2.8F, -14.9F, -18.75F, 6.0F, 0.7F, 0.5F, NWEDU)
            .texOffs(259, 273).addBox(15.9F, -35.8F, -18.25F, 17.0F, 1.0F, 0.65F, CubeDeformation.NONE)
            .texOffs(295, 273).addBox(15.9F, -18.8F, -18.25F, 17.0F, 1.0F, 0.65F, NSWEU)
            .texOffs(94, 285).addBox(21.4F, -20.3F, -18.75F, 6.0F, 0.7F, 0.5F, NWEDU)
            .texOffs(473, 274).addBox(33.9F, -35.8F, -18.25F, 16.6F, 1.0F, 0.65F, CubeDeformation.NONE)
            .texOffs(0, 275).addBox(33.9F, -18.8F, -18.25F, 16.6F, 1.0F, 0.65F, NSWEU)
            .texOffs(107, 285).addBox(39.2F, -20.3F, -18.75F, 6.0F, 0.7F, 0.5F, NWEDU)
            .texOffs(111, 273).addBox(-3.6F, -11.8F, -18.1F, 18.2F, 1.2F, 0.25F, NSWEU)
            .texOffs(148, 273).addBox(-3.1F, -35.8F, 17.85F, 17.8F, 1.0F, 0.65F, CubeDeformation.NONE)
            .texOffs(185, 273).addBox(-3.1F, -13.4F, 17.85F, 17.8F, 1.0F, 0.65F, CubeDeformation.NONE)
            .texOffs(120, 285).addBox(2.8F, -14.9F, 18.25F, 6.0F, 0.7F, 0.5F, SWEDU)
            .texOffs(331, 273).addBox(15.9F, -35.8F, 17.85F, 17.0F, 1.0F, 0.65F, CubeDeformation.NONE)
            .texOffs(367, 273).addBox(15.9F, -18.8F, 17.85F, 17.0F, 1.0F, 0.65F, CubeDeformation.NONE)
            .texOffs(133, 285).addBox(21.4F, -20.3F, 18.25F, 6.0F, 0.7F, 0.5F, SWEDU)
            .texOffs(35, 275).addBox(33.9F, -35.8F, 17.85F, 16.6F, 1.0F, 0.65F, CubeDeformation.NONE)
            .texOffs(70, 275).addBox(33.9F, -18.8F, 17.85F, 16.6F, 1.0F, 0.65F, CubeDeformation.NONE)
            .texOffs(146, 285).addBox(39.2F, -20.3F, 18.25F, 6.0F, 0.7F, 0.5F, SWEDU)
            .texOffs(222, 273).addBox(-3.6F, -11.8F, 17.9F, 18.2F, 1.2F, 0.25F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(438, 274).addBox(-8.3F, -0.32F, -0.32F, 16.6F, 0.64F, 0.64F, CubeDeformation.NONE), PartPose.offsetAndRotation(-18.5F, -22.3F, -57.4F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(166, 277).addBox(-6.0F, -0.32F, -0.32F, 12.0F, 0.64F, 0.64F, SWEDU), PartPose.offsetAndRotation(-18.5F, -24.0F, -40.6F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(270, 264).addBox(-0.5359F, -2.0F, -0.3F, 1.0718F, 2.0F, 0.6F, D), PartPose.offsetAndRotation(9.6F, -8.6F, -67.6F, 0.0F, 0.0F, 0.2618F));
        trim_detail.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(274, 264).addBox(-0.5359F, -2.0F, -0.3F, 1.0718F, 2.0F, 0.6F, D), PartPose.offsetAndRotation(9.6F, -8.6F, -67.6F, 0.0F, 0.0F, 0.7854F));
        trim_detail.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(278, 264).addBox(-0.5359F, -2.0F, -0.3F, 1.0718F, 2.0F, 0.6F, D), PartPose.offsetAndRotation(9.6F, -8.6F, -67.6F, 0.0F, 0.0F, 1.309F));
        trim_detail.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(282, 264).addBox(-0.5359F, -2.0F, -0.3F, 1.0718F, 2.0F, 0.6F, D), PartPose.offsetAndRotation(9.6F, -8.6F, -67.6F, 0.0F, 0.0F, 1.8326F));
        trim_detail.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(286, 264).addBox(-0.5359F, -2.0F, -0.3F, 1.0718F, 2.0F, 0.6F, D), PartPose.offsetAndRotation(9.6F, -8.6F, -67.6F, 0.0F, 0.0F, 2.3562F));
        trim_detail.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(290, 264).addBox(-0.5359F, -2.0F, -0.3F, 1.0718F, 2.0F, 0.6F, D), PartPose.offsetAndRotation(9.6F, -8.6F, -67.6F, 0.0F, 0.0F, 2.8798F));
        trim_detail.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(294, 264).addBox(-0.5359F, -2.0F, -0.3F, 1.0718F, 2.0F, 0.6F, D), PartPose.offsetAndRotation(9.6F, -8.6F, -67.6F, 0.0F, 0.0F, -2.8798F));
        trim_detail.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(298, 264).addBox(-0.5359F, -2.0F, -0.3F, 1.0718F, 2.0F, 0.6F, D), PartPose.offsetAndRotation(9.6F, -8.6F, -67.6F, 0.0F, 0.0F, -2.3562F));
        trim_detail.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(302, 264).addBox(-0.5359F, -2.0F, -0.3F, 1.0718F, 2.0F, 0.6F, D), PartPose.offsetAndRotation(9.6F, -8.6F, -67.6F, 0.0F, 0.0F, -1.8326F));
        trim_detail.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(306, 264).addBox(-0.5359F, -2.0F, -0.3F, 1.0718F, 2.0F, 0.6F, D), PartPose.offsetAndRotation(9.6F, -8.6F, -67.6F, 0.0F, 0.0F, -1.309F));
        trim_detail.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(310, 264).addBox(-0.5359F, -2.0F, -0.3F, 1.0718F, 2.0F, 0.6F, D), PartPose.offsetAndRotation(9.6F, -8.6F, -67.6F, 0.0F, 0.0F, -0.7854F));
        trim_detail.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(314, 264).addBox(-0.5359F, -2.0F, -0.3F, 1.0718F, 2.0F, 0.6F, D), PartPose.offsetAndRotation(9.6F, -8.6F, -67.6F, 0.0F, 0.0F, -0.2618F));
        trim_detail.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(373, 288).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(9.6F, -8.6F, -68.05F, 0.0F, 0.0F, 0.3927F));
        trim_detail.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(376, 288).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(9.6F, -8.6F, -68.05F, 0.0F, 0.0F, 1.1781F));
        trim_detail.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(379, 288).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(9.6F, -8.6F, -68.05F, 0.0F, 0.0F, 1.9635F));
        trim_detail.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(382, 288).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(9.6F, -8.6F, -68.05F, 0.0F, 0.0F, 2.7489F));
        trim_detail.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(385, 288).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(9.6F, -8.6F, -68.05F, 0.0F, 0.0F, -2.7489F));
        trim_detail.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(388, 288).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(9.6F, -8.6F, -68.05F, 0.0F, 0.0F, -1.9635F));
        trim_detail.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(391, 288).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(9.6F, -8.6F, -68.05F, 0.0F, 0.0F, -1.1781F));
        trim_detail.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(394, 288).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(9.6F, -8.6F, -68.05F, 0.0F, 0.0F, -0.3927F));
        trim_detail.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(254, 285).addBox(-1.5297F, -0.3F, -0.3F, 3.0594F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(18.1F, -33.54F, -58.7F, -3.1416F, -0.1974F, 3.1416F));
        trim_detail.addOrReplaceChild("r394", CubeListBuilder.create()
            .texOffs(262, 285).addBox(-1.5297F, -0.3F, -0.3F, 3.0594F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(18.1F, -40.8F, -58.7F, -3.1416F, -0.1974F, 3.1416F));
        trim_detail.addOrReplaceChild("r395", CubeListBuilder.create()
            .texOffs(270, 285).addBox(-1.5297F, -0.3F, -0.3F, 3.0594F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(-18.1F, -33.54F, -58.7F, 0.0F, -0.1974F, 0.0F));
        trim_detail.addOrReplaceChild("r396", CubeListBuilder.create()
            .texOffs(278, 285).addBox(-1.5297F, -0.3F, -0.3F, 3.0594F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(-18.1F, -40.8F, -58.7F, 0.0F, -0.1974F, 0.0F));
        trim_detail.addOrReplaceChild("r397", CubeListBuilder.create()
            .texOffs(374, 291).addBox(-4.0F, -0.5F, -0.2071F, 8.0F, 0.5F, 0.4142F, D), PartPose.offsetAndRotation(6.0F, -54.8F, -42.0F, 0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r398", CubeListBuilder.create()
            .texOffs(391, 291).addBox(-4.0F, -0.5F, -0.2071F, 8.0F, 0.5F, 0.4142F, D), PartPose.offsetAndRotation(6.0F, -54.8F, -42.0F, 1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r399", CubeListBuilder.create()
            .texOffs(408, 291).addBox(-4.0F, -0.5F, -0.2071F, 8.0F, 0.5F, 0.4142F, D), PartPose.offsetAndRotation(6.0F, -54.8F, -42.0F, 1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r400", CubeListBuilder.create()
            .texOffs(425, 291).addBox(-4.0F, -0.5F, -0.2071F, 8.0F, 0.5F, 0.4142F, D), PartPose.offsetAndRotation(6.0F, -54.8F, -42.0F, 2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r401", CubeListBuilder.create()
            .texOffs(442, 291).addBox(-4.0F, -0.5F, -0.2071F, 8.0F, 0.5F, 0.4142F, D), PartPose.offsetAndRotation(6.0F, -54.8F, -42.0F, -2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r402", CubeListBuilder.create()
            .texOffs(459, 291).addBox(-4.0F, -0.5F, -0.2071F, 8.0F, 0.5F, 0.4142F, D), PartPose.offsetAndRotation(6.0F, -54.8F, -42.0F, -1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r403", CubeListBuilder.create()
            .texOffs(476, 291).addBox(-4.0F, -0.5F, -0.2071F, 8.0F, 0.5F, 0.4142F, D), PartPose.offsetAndRotation(6.0F, -54.8F, -42.0F, -1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r404", CubeListBuilder.create()
            .texOffs(493, 291).addBox(-4.0F, -0.5F, -0.2071F, 8.0F, 0.5F, 0.4142F, D), PartPose.offsetAndRotation(6.0F, -54.8F, -42.0F, -0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r405", CubeListBuilder.create()
            .texOffs(344, 261).addBox(-0.4556F, -1.1F, -0.7F, 0.9113F, 1.1F, 1.4F, D), PartPose.offsetAndRotation(6.0F, -54.8F, -46.7F, 0.0F, 0.0F, 0.3927F));
        trim_detail.addOrReplaceChild("r406", CubeListBuilder.create()
            .texOffs(349, 261).addBox(-0.4556F, -1.1F, -0.7F, 0.9113F, 1.1F, 1.4F, D), PartPose.offsetAndRotation(6.0F, -54.8F, -46.7F, 0.0F, 0.0F, 1.1781F));
        trim_detail.addOrReplaceChild("r407", CubeListBuilder.create()
            .texOffs(354, 261).addBox(-0.4556F, -1.1F, -0.7F, 0.9113F, 1.1F, 1.4F, D), PartPose.offsetAndRotation(6.0F, -54.8F, -46.7F, 0.0F, 0.0F, 1.9635F));
        trim_detail.addOrReplaceChild("r408", CubeListBuilder.create()
            .texOffs(359, 261).addBox(-0.4556F, -1.1F, -0.7F, 0.9113F, 1.1F, 1.4F, D), PartPose.offsetAndRotation(6.0F, -54.8F, -46.7F, 0.0F, 0.0F, 2.7489F));
        trim_detail.addOrReplaceChild("r409", CubeListBuilder.create()
            .texOffs(364, 261).addBox(-0.4556F, -1.1F, -0.7F, 0.9113F, 1.1F, 1.4F, D), PartPose.offsetAndRotation(6.0F, -54.8F, -46.7F, 0.0F, 0.0F, -2.7489F));
        trim_detail.addOrReplaceChild("r410", CubeListBuilder.create()
            .texOffs(369, 261).addBox(-0.4556F, -1.1F, -0.7F, 0.9113F, 1.1F, 1.4F, D), PartPose.offsetAndRotation(6.0F, -54.8F, -46.7F, 0.0F, 0.0F, -1.9635F));
        trim_detail.addOrReplaceChild("r411", CubeListBuilder.create()
            .texOffs(374, 261).addBox(-0.4556F, -1.1F, -0.7F, 0.9113F, 1.1F, 1.4F, D), PartPose.offsetAndRotation(6.0F, -54.8F, -46.7F, 0.0F, 0.0F, -1.1781F));
        trim_detail.addOrReplaceChild("r412", CubeListBuilder.create()
            .texOffs(379, 261).addBox(-0.4556F, -1.1F, -0.7F, 0.9113F, 1.1F, 1.4F, D), PartPose.offsetAndRotation(6.0F, -54.8F, -46.7F, 0.0F, 0.0F, -0.3927F));
        trim_detail.addOrReplaceChild("r413", CubeListBuilder.create()
            .texOffs(313, 0).addBox(12.4F, 20.0F, -53.8F, 1.2F, 24.0F, 0.6F, CubeDeformation.NONE)
            .texOffs(317, 0).addBox(-13.6F, 20.0F, -53.8F, 1.2F, 24.0F, 0.6F, CubeDeformation.NONE)
            .texOffs(162, 198).addBox(-16.6F, 46.9F, -22.8F, 1.2F, 6.6F, 0.8F, NED)
            .texOffs(166, 198).addBox(15.4F, 46.9F, -22.8F, 1.2F, 6.6F, 0.8F, NWD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r414", CubeListBuilder.create()
            .texOffs(0, 292).addBox(-4.0F, -0.5F, -0.2071F, 8.0F, 0.5F, 0.4142F, D), PartPose.offsetAndRotation(-6.0F, -54.8F, -42.0F, 0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r415", CubeListBuilder.create()
            .texOffs(17, 292).addBox(-4.0F, -0.5F, -0.2071F, 8.0F, 0.5F, 0.4142F, D), PartPose.offsetAndRotation(-6.0F, -54.8F, -42.0F, 1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r416", CubeListBuilder.create()
            .texOffs(34, 292).addBox(-4.0F, -0.5F, -0.2071F, 8.0F, 0.5F, 0.4142F, D), PartPose.offsetAndRotation(-6.0F, -54.8F, -42.0F, 1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r417", CubeListBuilder.create()
            .texOffs(51, 292).addBox(-4.0F, -0.5F, -0.2071F, 8.0F, 0.5F, 0.4142F, D), PartPose.offsetAndRotation(-6.0F, -54.8F, -42.0F, 2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r418", CubeListBuilder.create()
            .texOffs(68, 292).addBox(-4.0F, -0.5F, -0.2071F, 8.0F, 0.5F, 0.4142F, D), PartPose.offsetAndRotation(-6.0F, -54.8F, -42.0F, -2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r419", CubeListBuilder.create()
            .texOffs(85, 292).addBox(-4.0F, -0.5F, -0.2071F, 8.0F, 0.5F, 0.4142F, D), PartPose.offsetAndRotation(-6.0F, -54.8F, -42.0F, -1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r420", CubeListBuilder.create()
            .texOffs(102, 292).addBox(-4.0F, -0.5F, -0.2071F, 8.0F, 0.5F, 0.4142F, D), PartPose.offsetAndRotation(-6.0F, -54.8F, -42.0F, -1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r421", CubeListBuilder.create()
            .texOffs(119, 292).addBox(-4.0F, -0.5F, -0.2071F, 8.0F, 0.5F, 0.4142F, D), PartPose.offsetAndRotation(-6.0F, -54.8F, -42.0F, -0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r422", CubeListBuilder.create()
            .texOffs(394, 261).addBox(-0.4556F, -1.1F, -0.7F, 0.9113F, 1.1F, 1.4F, D), PartPose.offsetAndRotation(-6.0F, -54.8F, -46.7F, 0.0F, 0.0F, 0.3927F));
        trim_detail.addOrReplaceChild("r423", CubeListBuilder.create()
            .texOffs(399, 261).addBox(-0.4556F, -1.1F, -0.7F, 0.9113F, 1.1F, 1.4F, D), PartPose.offsetAndRotation(-6.0F, -54.8F, -46.7F, 0.0F, 0.0F, 1.1781F));
        trim_detail.addOrReplaceChild("r424", CubeListBuilder.create()
            .texOffs(404, 261).addBox(-0.4556F, -1.1F, -0.7F, 0.9113F, 1.1F, 1.4F, D), PartPose.offsetAndRotation(-6.0F, -54.8F, -46.7F, 0.0F, 0.0F, 1.9635F));
        trim_detail.addOrReplaceChild("r425", CubeListBuilder.create()
            .texOffs(409, 261).addBox(-0.4556F, -1.1F, -0.7F, 0.9113F, 1.1F, 1.4F, D), PartPose.offsetAndRotation(-6.0F, -54.8F, -46.7F, 0.0F, 0.0F, 2.7489F));
        trim_detail.addOrReplaceChild("r426", CubeListBuilder.create()
            .texOffs(414, 261).addBox(-0.4556F, -1.1F, -0.7F, 0.9113F, 1.1F, 1.4F, D), PartPose.offsetAndRotation(-6.0F, -54.8F, -46.7F, 0.0F, 0.0F, -2.7489F));
        trim_detail.addOrReplaceChild("r427", CubeListBuilder.create()
            .texOffs(419, 261).addBox(-0.4556F, -1.1F, -0.7F, 0.9113F, 1.1F, 1.4F, D), PartPose.offsetAndRotation(-6.0F, -54.8F, -46.7F, 0.0F, 0.0F, -1.9635F));
        trim_detail.addOrReplaceChild("r428", CubeListBuilder.create()
            .texOffs(424, 261).addBox(-0.4556F, -1.1F, -0.7F, 0.9113F, 1.1F, 1.4F, D), PartPose.offsetAndRotation(-6.0F, -54.8F, -46.7F, 0.0F, 0.0F, -1.1781F));
        trim_detail.addOrReplaceChild("r429", CubeListBuilder.create()
            .texOffs(429, 261).addBox(-0.4556F, -1.1F, -0.7F, 0.9113F, 1.1F, 1.4F, D), PartPose.offsetAndRotation(-6.0F, -54.8F, -46.7F, 0.0F, 0.0F, -0.3927F));
        trim_detail.addOrReplaceChild("r430", CubeListBuilder.create()
            .texOffs(347, 291).addBox(-6.549F, -0.18F, -0.18F, 13.0981F, 0.36F, 0.36F, CubeDeformation.NONE), PartPose.offsetAndRotation(-15.0F, -59.5F, -17.8F, -1.5708F, 0.1225F, 1.5708F));
        trim_detail.addOrReplaceChild("r431", CubeListBuilder.create()
            .texOffs(146, 292).addBox(-0.6325F, -0.22F, -0.22F, 1.2649F, 0.44F, 0.44F, NSDU), PartPose.offsetAndRotation(18.2F, -24.8F, -14.2F, -3.1416F, 0.0F, -2.8198F));
        trim_detail.addOrReplaceChild("r432", CubeListBuilder.create()
            .texOffs(150, 292).addBox(-0.6325F, -0.22F, -0.22F, 1.2649F, 0.44F, 0.44F, NSDU), PartPose.offsetAndRotation(18.2F, -24.8F, -12.1F, -3.1416F, 0.0F, -2.8198F));
        trim_detail.addOrReplaceChild("r433", CubeListBuilder.create()
            .texOffs(154, 292).addBox(-0.6325F, -0.22F, -0.22F, 1.2649F, 0.44F, 0.44F, NSDU), PartPose.offsetAndRotation(18.2F, -24.8F, -10.0F, -3.1416F, 0.0F, -2.8198F));
        trim_detail.addOrReplaceChild("r434", CubeListBuilder.create()
            .texOffs(158, 292).addBox(-0.6325F, -0.22F, -0.22F, 1.2649F, 0.44F, 0.44F, NSDU), PartPose.offsetAndRotation(18.2F, -24.8F, -7.9F, -3.1416F, 0.0F, -2.8198F));
        trim_detail.addOrReplaceChild("r435", CubeListBuilder.create()
            .texOffs(162, 292).addBox(-0.6325F, -0.22F, -0.22F, 1.2649F, 0.44F, 0.44F, NSDU), PartPose.offsetAndRotation(18.2F, -24.8F, -5.8F, -3.1416F, 0.0F, -2.8198F));
        trim_detail.addOrReplaceChild("r436", CubeListBuilder.create()
            .texOffs(459, 263).addBox(-0.4549F, -1.4F, -0.75F, 0.9098F, 1.4F, 1.5F, D), PartPose.offsetAndRotation(18.15F, -20.4F, -13.0F, -1.5708F, -1.2566F, 1.5708F));
        trim_detail.addOrReplaceChild("r437", CubeListBuilder.create()
            .texOffs(464, 263).addBox(-0.4549F, -1.4F, -0.75F, 0.9098F, 1.4F, 1.5F, D), PartPose.offsetAndRotation(18.15F, -20.4F, -13.0F, -1.5708F, -0.6283F, 1.5708F));
        trim_detail.addOrReplaceChild("r438", CubeListBuilder.create()
            .texOffs(469, 263).addBox(-0.4549F, -1.4F, -0.75F, 0.9098F, 1.4F, 1.5F, D), PartPose.offsetAndRotation(18.15F, -20.4F, -13.0F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r439", CubeListBuilder.create()
            .texOffs(474, 263).addBox(-0.4549F, -1.4F, -0.75F, 0.9098F, 1.4F, 1.5F, D), PartPose.offsetAndRotation(18.15F, -20.4F, -13.0F, -1.5708F, 0.6283F, 1.5708F));
        trim_detail.addOrReplaceChild("r440", CubeListBuilder.create()
            .texOffs(479, 263).addBox(-0.4549F, -1.4F, -0.75F, 0.9098F, 1.4F, 1.5F, D), PartPose.offsetAndRotation(18.15F, -20.4F, -13.0F, -1.5708F, 1.2566F, 1.5708F));
        trim_detail.addOrReplaceChild("r441", CubeListBuilder.create()
            .texOffs(484, 263).addBox(-0.4549F, -1.4F, -0.75F, 0.9098F, 1.4F, 1.5F, D), PartPose.offsetAndRotation(18.15F, -20.4F, -13.0F, 1.5708F, 1.2566F, -1.5708F));
        trim_detail.addOrReplaceChild("r442", CubeListBuilder.create()
            .texOffs(489, 263).addBox(-0.4549F, -1.4F, -0.75F, 0.9098F, 1.4F, 1.5F, D), PartPose.offsetAndRotation(18.15F, -20.4F, -13.0F, 1.5708F, 0.6283F, -1.5708F));
        trim_detail.addOrReplaceChild("r443", CubeListBuilder.create()
            .texOffs(494, 263).addBox(-0.4549F, -1.4F, -0.75F, 0.9098F, 1.4F, 1.5F, D), PartPose.offsetAndRotation(18.15F, -20.4F, -13.0F, 1.5708F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r444", CubeListBuilder.create()
            .texOffs(499, 263).addBox(-0.4549F, -1.4F, -0.75F, 0.9098F, 1.4F, 1.5F, D), PartPose.offsetAndRotation(18.15F, -20.4F, -13.0F, 1.5708F, -0.6283F, -1.5708F));
        trim_detail.addOrReplaceChild("r445", CubeListBuilder.create()
            .texOffs(504, 263).addBox(-0.4549F, -1.4F, -0.75F, 0.9098F, 1.4F, 1.5F, D), PartPose.offsetAndRotation(18.15F, -20.4F, -13.0F, 1.5708F, -1.2566F, -1.5708F));
        trim_detail.addOrReplaceChild("r446", CubeListBuilder.create()
            .texOffs(409, 288).addBox(-0.4142F, -1.0F, -0.25F, 0.8284F, 1.0F, 0.5F, D), PartPose.offsetAndRotation(19.15F, -20.4F, -13.0F, -1.5708F, -1.1781F, 1.5708F));
        trim_detail.addOrReplaceChild("r447", CubeListBuilder.create()
            .texOffs(412, 288).addBox(-0.4142F, -1.0F, -0.25F, 0.8284F, 1.0F, 0.5F, D), PartPose.offsetAndRotation(19.15F, -20.4F, -13.0F, -1.5708F, -0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r448", CubeListBuilder.create()
            .texOffs(415, 288).addBox(-0.4142F, -1.0F, -0.25F, 0.8284F, 1.0F, 0.5F, D), PartPose.offsetAndRotation(19.15F, -20.4F, -13.0F, -1.5708F, 0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r449", CubeListBuilder.create()
            .texOffs(418, 288).addBox(-0.4142F, -1.0F, -0.25F, 0.8284F, 1.0F, 0.5F, D), PartPose.offsetAndRotation(19.15F, -20.4F, -13.0F, -1.5708F, 1.1781F, 1.5708F));
        trim_detail.addOrReplaceChild("r450", CubeListBuilder.create()
            .texOffs(421, 288).addBox(-0.4142F, -1.0F, -0.25F, 0.8284F, 1.0F, 0.5F, D), PartPose.offsetAndRotation(19.15F, -20.4F, -13.0F, 1.5708F, 1.1781F, -1.5708F));
        trim_detail.addOrReplaceChild("r451", CubeListBuilder.create()
            .texOffs(424, 288).addBox(-0.4142F, -1.0F, -0.25F, 0.8284F, 1.0F, 0.5F, D), PartPose.offsetAndRotation(19.15F, -20.4F, -13.0F, 1.5708F, 0.3927F, -1.5708F));
        trim_detail.addOrReplaceChild("r452", CubeListBuilder.create()
            .texOffs(427, 288).addBox(-0.4142F, -1.0F, -0.25F, 0.8284F, 1.0F, 0.5F, D), PartPose.offsetAndRotation(19.15F, -20.4F, -13.0F, 1.5708F, -0.3927F, -1.5708F));
        trim_detail.addOrReplaceChild("r453", CubeListBuilder.create()
            .texOffs(430, 288).addBox(-0.4142F, -1.0F, -0.25F, 0.8284F, 1.0F, 0.5F, D), PartPose.offsetAndRotation(19.15F, -20.4F, -13.0F, 1.5708F, -1.1781F, -1.5708F));
        trim_detail.addOrReplaceChild("r454", CubeListBuilder.create()
            .texOffs(10, 264).addBox(-0.4549F, -1.4F, -0.75F, 0.9098F, 1.4F, 1.5F, D), PartPose.offsetAndRotation(18.15F, -20.4F, -7.6F, -1.5708F, -1.2566F, 1.5708F));
        trim_detail.addOrReplaceChild("r455", CubeListBuilder.create()
            .texOffs(15, 264).addBox(-0.4549F, -1.4F, -0.75F, 0.9098F, 1.4F, 1.5F, D), PartPose.offsetAndRotation(18.15F, -20.4F, -7.6F, -1.5708F, -0.6283F, 1.5708F));
        trim_detail.addOrReplaceChild("r456", CubeListBuilder.create()
            .texOffs(20, 264).addBox(-0.4549F, -1.4F, -0.75F, 0.9098F, 1.4F, 1.5F, D), PartPose.offsetAndRotation(18.15F, -20.4F, -7.6F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r457", CubeListBuilder.create()
            .texOffs(25, 264).addBox(-0.4549F, -1.4F, -0.75F, 0.9098F, 1.4F, 1.5F, D), PartPose.offsetAndRotation(18.15F, -20.4F, -7.6F, -1.5708F, 0.6283F, 1.5708F));
        trim_detail.addOrReplaceChild("r458", CubeListBuilder.create()
            .texOffs(30, 264).addBox(-0.4549F, -1.4F, -0.75F, 0.9098F, 1.4F, 1.5F, D), PartPose.offsetAndRotation(18.15F, -20.4F, -7.6F, -1.5708F, 1.2566F, 1.5708F));
        trim_detail.addOrReplaceChild("r459", CubeListBuilder.create()
            .texOffs(35, 264).addBox(-0.4549F, -1.4F, -0.75F, 0.9098F, 1.4F, 1.5F, D), PartPose.offsetAndRotation(18.15F, -20.4F, -7.6F, 1.5708F, 1.2566F, -1.5708F));
        trim_detail.addOrReplaceChild("r460", CubeListBuilder.create()
            .texOffs(40, 264).addBox(-0.4549F, -1.4F, -0.75F, 0.9098F, 1.4F, 1.5F, D), PartPose.offsetAndRotation(18.15F, -20.4F, -7.6F, 1.5708F, 0.6283F, -1.5708F));
        trim_detail.addOrReplaceChild("r461", CubeListBuilder.create()
            .texOffs(45, 264).addBox(-0.4549F, -1.4F, -0.75F, 0.9098F, 1.4F, 1.5F, D), PartPose.offsetAndRotation(18.15F, -20.4F, -7.6F, 1.5708F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r462", CubeListBuilder.create()
            .texOffs(50, 264).addBox(-0.4549F, -1.4F, -0.75F, 0.9098F, 1.4F, 1.5F, D), PartPose.offsetAndRotation(18.15F, -20.4F, -7.6F, 1.5708F, -0.6283F, -1.5708F));
        trim_detail.addOrReplaceChild("r463", CubeListBuilder.create()
            .texOffs(55, 264).addBox(-0.4549F, -1.4F, -0.75F, 0.9098F, 1.4F, 1.5F, D), PartPose.offsetAndRotation(18.15F, -20.4F, -7.6F, 1.5708F, -1.2566F, -1.5708F));
        trim_detail.addOrReplaceChild("r464", CubeListBuilder.create()
            .texOffs(433, 288).addBox(-0.4142F, -1.0F, -0.25F, 0.8284F, 1.0F, 0.5F, D), PartPose.offsetAndRotation(19.15F, -20.4F, -7.6F, -1.5708F, -1.1781F, 1.5708F));
        trim_detail.addOrReplaceChild("r465", CubeListBuilder.create()
            .texOffs(436, 288).addBox(-0.4142F, -1.0F, -0.25F, 0.8284F, 1.0F, 0.5F, D), PartPose.offsetAndRotation(19.15F, -20.4F, -7.6F, -1.5708F, -0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r466", CubeListBuilder.create()
            .texOffs(439, 288).addBox(-0.4142F, -1.0F, -0.25F, 0.8284F, 1.0F, 0.5F, D), PartPose.offsetAndRotation(19.15F, -20.4F, -7.6F, -1.5708F, 0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r467", CubeListBuilder.create()
            .texOffs(442, 288).addBox(-0.4142F, -1.0F, -0.25F, 0.8284F, 1.0F, 0.5F, D), PartPose.offsetAndRotation(19.15F, -20.4F, -7.6F, -1.5708F, 1.1781F, 1.5708F));
    }

    private static void trim4(PartDefinition root) {
        PartDefinition trim_detail = root.getChild("trim").getChild("detail");
        trim_detail.addOrReplaceChild("r468", CubeListBuilder.create()
            .texOffs(445, 288).addBox(-0.4142F, -1.0F, -0.25F, 0.8284F, 1.0F, 0.5F, D), PartPose.offsetAndRotation(19.15F, -20.4F, -7.6F, 1.5708F, 1.1781F, -1.5708F));
        trim_detail.addOrReplaceChild("r469", CubeListBuilder.create()
            .texOffs(448, 288).addBox(-0.4142F, -1.0F, -0.25F, 0.8284F, 1.0F, 0.5F, D), PartPose.offsetAndRotation(19.15F, -20.4F, -7.6F, 1.5708F, 0.3927F, -1.5708F));
        trim_detail.addOrReplaceChild("r470", CubeListBuilder.create()
            .texOffs(451, 288).addBox(-0.4142F, -1.0F, -0.25F, 0.8284F, 1.0F, 0.5F, D), PartPose.offsetAndRotation(19.15F, -20.4F, -7.6F, 1.5708F, -0.3927F, -1.5708F));
        trim_detail.addOrReplaceChild("r471", CubeListBuilder.create()
            .texOffs(454, 288).addBox(-0.4142F, -1.0F, -0.25F, 0.8284F, 1.0F, 0.5F, D), PartPose.offsetAndRotation(19.15F, -20.4F, -7.6F, 1.5708F, -1.1781F, -1.5708F));
        trim_detail.addOrReplaceChild("r472", CubeListBuilder.create()
            .texOffs(346, 264).addBox(-0.5895F, -2.2F, -0.25F, 1.179F, 2.2F, 0.5F, D), PartPose.offsetAndRotation(19.25F, -14.6F, -9.8F, -1.5708F, -1.309F, 1.5708F));
        trim_detail.addOrReplaceChild("r473", CubeListBuilder.create()
            .texOffs(350, 264).addBox(-0.5895F, -2.2F, -0.25F, 1.179F, 2.2F, 0.5F, D), PartPose.offsetAndRotation(19.25F, -14.6F, -9.8F, -1.5708F, -0.7854F, 1.5708F));
        trim_detail.addOrReplaceChild("r474", CubeListBuilder.create()
            .texOffs(354, 264).addBox(-0.5895F, -2.2F, -0.25F, 1.179F, 2.2F, 0.5F, D), PartPose.offsetAndRotation(19.25F, -14.6F, -9.8F, -1.5708F, -0.2618F, 1.5708F));
        trim_detail.addOrReplaceChild("r475", CubeListBuilder.create()
            .texOffs(358, 264).addBox(-0.5895F, -2.2F, -0.25F, 1.179F, 2.2F, 0.5F, D), PartPose.offsetAndRotation(19.25F, -14.6F, -9.8F, -1.5708F, 0.2618F, 1.5708F));
        trim_detail.addOrReplaceChild("r476", CubeListBuilder.create()
            .texOffs(362, 264).addBox(-0.5895F, -2.2F, -0.25F, 1.179F, 2.2F, 0.5F, D), PartPose.offsetAndRotation(19.25F, -14.6F, -9.8F, -1.5708F, 0.7854F, 1.5708F));
        trim_detail.addOrReplaceChild("r477", CubeListBuilder.create()
            .texOffs(366, 264).addBox(-0.5895F, -2.2F, -0.25F, 1.179F, 2.2F, 0.5F, D), PartPose.offsetAndRotation(19.25F, -14.6F, -9.8F, -1.5708F, 1.309F, 1.5708F));
        trim_detail.addOrReplaceChild("r478", CubeListBuilder.create()
            .texOffs(370, 264).addBox(-0.5895F, -2.2F, -0.25F, 1.179F, 2.2F, 0.5F, D), PartPose.offsetAndRotation(19.25F, -14.6F, -9.8F, 1.5708F, 1.309F, -1.5708F));
        trim_detail.addOrReplaceChild("r479", CubeListBuilder.create()
            .texOffs(374, 264).addBox(-0.5895F, -2.2F, -0.25F, 1.179F, 2.2F, 0.5F, D), PartPose.offsetAndRotation(19.25F, -14.6F, -9.8F, 1.5708F, 0.7854F, -1.5708F));
        trim_detail.addOrReplaceChild("r480", CubeListBuilder.create()
            .texOffs(378, 264).addBox(-0.5895F, -2.2F, -0.25F, 1.179F, 2.2F, 0.5F, D), PartPose.offsetAndRotation(19.25F, -14.6F, -9.8F, 1.5708F, 0.2618F, -1.5708F));
        trim_detail.addOrReplaceChild("r481", CubeListBuilder.create()
            .texOffs(382, 264).addBox(-0.5895F, -2.2F, -0.25F, 1.179F, 2.2F, 0.5F, D), PartPose.offsetAndRotation(19.25F, -14.6F, -9.8F, 1.5708F, -0.2618F, -1.5708F));
        trim_detail.addOrReplaceChild("r482", CubeListBuilder.create()
            .texOffs(386, 264).addBox(-0.5895F, -2.2F, -0.25F, 1.179F, 2.2F, 0.5F, D), PartPose.offsetAndRotation(19.25F, -14.6F, -9.8F, 1.5708F, -0.7854F, -1.5708F));
        trim_detail.addOrReplaceChild("r483", CubeListBuilder.create()
            .texOffs(390, 264).addBox(-0.5895F, -2.2F, -0.25F, 1.179F, 2.2F, 0.5F, D), PartPose.offsetAndRotation(19.25F, -14.6F, -9.8F, 1.5708F, -1.309F, -1.5708F));
        trim_detail.addOrReplaceChild("r484", CubeListBuilder.create()
            .texOffs(166, 292).addBox(-0.6325F, -0.22F, -0.22F, 1.2649F, 0.44F, 0.44F, NSDU), PartPose.offsetAndRotation(-18.2F, -24.8F, -14.2F, 0.0F, 0.0F, -0.3217F));
        trim_detail.addOrReplaceChild("r485", CubeListBuilder.create()
            .texOffs(170, 292).addBox(-0.6325F, -0.22F, -0.22F, 1.2649F, 0.44F, 0.44F, NSDU), PartPose.offsetAndRotation(-18.2F, -24.8F, -12.1F, 0.0F, 0.0F, -0.3217F));
        trim_detail.addOrReplaceChild("r486", CubeListBuilder.create()
            .texOffs(174, 292).addBox(-0.6325F, -0.22F, -0.22F, 1.2649F, 0.44F, 0.44F, NSDU), PartPose.offsetAndRotation(-18.2F, -24.8F, -10.0F, 0.0F, 0.0F, -0.3217F));
        trim_detail.addOrReplaceChild("r487", CubeListBuilder.create()
            .texOffs(178, 292).addBox(-0.6325F, -0.22F, -0.22F, 1.2649F, 0.44F, 0.44F, NSDU), PartPose.offsetAndRotation(-18.2F, -24.8F, -7.9F, 0.0F, 0.0F, -0.3217F));
        trim_detail.addOrReplaceChild("r488", CubeListBuilder.create()
            .texOffs(182, 292).addBox(-0.6325F, -0.22F, -0.22F, 1.2649F, 0.44F, 0.44F, NSDU), PartPose.offsetAndRotation(-18.2F, -24.8F, -5.8F, 0.0F, 0.0F, -0.3217F));
        trim_detail.addOrReplaceChild("r489", CubeListBuilder.create()
            .texOffs(85, 264).addBox(-0.4549F, -1.4F, -0.75F, 0.9098F, 1.4F, 1.5F, D), PartPose.offsetAndRotation(-18.15F, -20.4F, -13.0F, -1.5708F, -1.2566F, 1.5708F));
        trim_detail.addOrReplaceChild("r490", CubeListBuilder.create()
            .texOffs(90, 264).addBox(-0.4549F, -1.4F, -0.75F, 0.9098F, 1.4F, 1.5F, D), PartPose.offsetAndRotation(-18.15F, -20.4F, -13.0F, -1.5708F, -0.6283F, 1.5708F));
        trim_detail.addOrReplaceChild("r491", CubeListBuilder.create()
            .texOffs(95, 264).addBox(-0.4549F, -1.4F, -0.75F, 0.9098F, 1.4F, 1.5F, D), PartPose.offsetAndRotation(-18.15F, -20.4F, -13.0F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r492", CubeListBuilder.create()
            .texOffs(100, 264).addBox(-0.4549F, -1.4F, -0.75F, 0.9098F, 1.4F, 1.5F, D), PartPose.offsetAndRotation(-18.15F, -20.4F, -13.0F, -1.5708F, 0.6283F, 1.5708F));
        trim_detail.addOrReplaceChild("r493", CubeListBuilder.create()
            .texOffs(105, 264).addBox(-0.4549F, -1.4F, -0.75F, 0.9098F, 1.4F, 1.5F, D), PartPose.offsetAndRotation(-18.15F, -20.4F, -13.0F, -1.5708F, 1.2566F, 1.5708F));
        trim_detail.addOrReplaceChild("r494", CubeListBuilder.create()
            .texOffs(110, 264).addBox(-0.4549F, -1.4F, -0.75F, 0.9098F, 1.4F, 1.5F, D), PartPose.offsetAndRotation(-18.15F, -20.4F, -13.0F, 1.5708F, 1.2566F, -1.5708F));
        trim_detail.addOrReplaceChild("r495", CubeListBuilder.create()
            .texOffs(115, 264).addBox(-0.4549F, -1.4F, -0.75F, 0.9098F, 1.4F, 1.5F, D), PartPose.offsetAndRotation(-18.15F, -20.4F, -13.0F, 1.5708F, 0.6283F, -1.5708F));
        trim_detail.addOrReplaceChild("r496", CubeListBuilder.create()
            .texOffs(120, 264).addBox(-0.4549F, -1.4F, -0.75F, 0.9098F, 1.4F, 1.5F, D), PartPose.offsetAndRotation(-18.15F, -20.4F, -13.0F, 1.5708F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r497", CubeListBuilder.create()
            .texOffs(125, 264).addBox(-0.4549F, -1.4F, -0.75F, 0.9098F, 1.4F, 1.5F, D), PartPose.offsetAndRotation(-18.15F, -20.4F, -13.0F, 1.5708F, -0.6283F, -1.5708F));
        trim_detail.addOrReplaceChild("r498", CubeListBuilder.create()
            .texOffs(130, 264).addBox(-0.4549F, -1.4F, -0.75F, 0.9098F, 1.4F, 1.5F, D), PartPose.offsetAndRotation(-18.15F, -20.4F, -13.0F, 1.5708F, -1.2566F, -1.5708F));
        trim_detail.addOrReplaceChild("r499", CubeListBuilder.create()
            .texOffs(457, 288).addBox(-0.4142F, -1.0F, -0.25F, 0.8284F, 1.0F, 0.5F, D), PartPose.offsetAndRotation(-19.15F, -20.4F, -13.0F, -1.5708F, -1.1781F, 1.5708F));
        trim_detail.addOrReplaceChild("r500", CubeListBuilder.create()
            .texOffs(460, 288).addBox(-0.4142F, -1.0F, -0.25F, 0.8284F, 1.0F, 0.5F, D), PartPose.offsetAndRotation(-19.15F, -20.4F, -13.0F, -1.5708F, -0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r501", CubeListBuilder.create()
            .texOffs(463, 288).addBox(-0.4142F, -1.0F, -0.25F, 0.8284F, 1.0F, 0.5F, D), PartPose.offsetAndRotation(-19.15F, -20.4F, -13.0F, -1.5708F, 0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r502", CubeListBuilder.create()
            .texOffs(466, 288).addBox(-0.4142F, -1.0F, -0.25F, 0.8284F, 1.0F, 0.5F, D), PartPose.offsetAndRotation(-19.15F, -20.4F, -13.0F, -1.5708F, 1.1781F, 1.5708F));
        trim_detail.addOrReplaceChild("r503", CubeListBuilder.create()
            .texOffs(469, 288).addBox(-0.4142F, -1.0F, -0.25F, 0.8284F, 1.0F, 0.5F, D), PartPose.offsetAndRotation(-19.15F, -20.4F, -13.0F, 1.5708F, 1.1781F, -1.5708F));
        trim_detail.addOrReplaceChild("r504", CubeListBuilder.create()
            .texOffs(472, 288).addBox(-0.4142F, -1.0F, -0.25F, 0.8284F, 1.0F, 0.5F, D), PartPose.offsetAndRotation(-19.15F, -20.4F, -13.0F, 1.5708F, 0.3927F, -1.5708F));
        trim_detail.addOrReplaceChild("r505", CubeListBuilder.create()
            .texOffs(475, 288).addBox(-0.4142F, -1.0F, -0.25F, 0.8284F, 1.0F, 0.5F, D), PartPose.offsetAndRotation(-19.15F, -20.4F, -13.0F, 1.5708F, -0.3927F, -1.5708F));
        trim_detail.addOrReplaceChild("r506", CubeListBuilder.create()
            .texOffs(478, 288).addBox(-0.4142F, -1.0F, -0.25F, 0.8284F, 1.0F, 0.5F, D), PartPose.offsetAndRotation(-19.15F, -20.4F, -13.0F, 1.5708F, -1.1781F, -1.5708F));
        trim_detail.addOrReplaceChild("r507", CubeListBuilder.create()
            .texOffs(145, 264).addBox(-0.4549F, -1.4F, -0.75F, 0.9098F, 1.4F, 1.5F, D), PartPose.offsetAndRotation(-18.15F, -20.4F, -7.6F, -1.5708F, -1.2566F, 1.5708F));
        trim_detail.addOrReplaceChild("r508", CubeListBuilder.create()
            .texOffs(150, 264).addBox(-0.4549F, -1.4F, -0.75F, 0.9098F, 1.4F, 1.5F, D), PartPose.offsetAndRotation(-18.15F, -20.4F, -7.6F, -1.5708F, -0.6283F, 1.5708F));
        trim_detail.addOrReplaceChild("r509", CubeListBuilder.create()
            .texOffs(155, 264).addBox(-0.4549F, -1.4F, -0.75F, 0.9098F, 1.4F, 1.5F, D), PartPose.offsetAndRotation(-18.15F, -20.4F, -7.6F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r510", CubeListBuilder.create()
            .texOffs(160, 264).addBox(-0.4549F, -1.4F, -0.75F, 0.9098F, 1.4F, 1.5F, D), PartPose.offsetAndRotation(-18.15F, -20.4F, -7.6F, -1.5708F, 0.6283F, 1.5708F));
        trim_detail.addOrReplaceChild("r511", CubeListBuilder.create()
            .texOffs(165, 264).addBox(-0.4549F, -1.4F, -0.75F, 0.9098F, 1.4F, 1.5F, D), PartPose.offsetAndRotation(-18.15F, -20.4F, -7.6F, -1.5708F, 1.2566F, 1.5708F));
        trim_detail.addOrReplaceChild("r512", CubeListBuilder.create()
            .texOffs(170, 264).addBox(-0.4549F, -1.4F, -0.75F, 0.9098F, 1.4F, 1.5F, D), PartPose.offsetAndRotation(-18.15F, -20.4F, -7.6F, 1.5708F, 1.2566F, -1.5708F));
        trim_detail.addOrReplaceChild("r513", CubeListBuilder.create()
            .texOffs(175, 264).addBox(-0.4549F, -1.4F, -0.75F, 0.9098F, 1.4F, 1.5F, D), PartPose.offsetAndRotation(-18.15F, -20.4F, -7.6F, 1.5708F, 0.6283F, -1.5708F));
        trim_detail.addOrReplaceChild("r514", CubeListBuilder.create()
            .texOffs(180, 264).addBox(-0.4549F, -1.4F, -0.75F, 0.9098F, 1.4F, 1.5F, D), PartPose.offsetAndRotation(-18.15F, -20.4F, -7.6F, 1.5708F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r515", CubeListBuilder.create()
            .texOffs(185, 264).addBox(-0.4549F, -1.4F, -0.75F, 0.9098F, 1.4F, 1.5F, D), PartPose.offsetAndRotation(-18.15F, -20.4F, -7.6F, 1.5708F, -0.6283F, -1.5708F));
        trim_detail.addOrReplaceChild("r516", CubeListBuilder.create()
            .texOffs(190, 264).addBox(-0.4549F, -1.4F, -0.75F, 0.9098F, 1.4F, 1.5F, D), PartPose.offsetAndRotation(-18.15F, -20.4F, -7.6F, 1.5708F, -1.2566F, -1.5708F));
        trim_detail.addOrReplaceChild("r517", CubeListBuilder.create()
            .texOffs(481, 288).addBox(-0.4142F, -1.0F, -0.25F, 0.8284F, 1.0F, 0.5F, D), PartPose.offsetAndRotation(-19.15F, -20.4F, -7.6F, -1.5708F, -1.1781F, 1.5708F));
        trim_detail.addOrReplaceChild("r518", CubeListBuilder.create()
            .texOffs(484, 288).addBox(-0.4142F, -1.0F, -0.25F, 0.8284F, 1.0F, 0.5F, D), PartPose.offsetAndRotation(-19.15F, -20.4F, -7.6F, -1.5708F, -0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r519", CubeListBuilder.create()
            .texOffs(487, 288).addBox(-0.4142F, -1.0F, -0.25F, 0.8284F, 1.0F, 0.5F, D), PartPose.offsetAndRotation(-19.15F, -20.4F, -7.6F, -1.5708F, 0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r520", CubeListBuilder.create()
            .texOffs(490, 288).addBox(-0.4142F, -1.0F, -0.25F, 0.8284F, 1.0F, 0.5F, D), PartPose.offsetAndRotation(-19.15F, -20.4F, -7.6F, -1.5708F, 1.1781F, 1.5708F));
        trim_detail.addOrReplaceChild("r521", CubeListBuilder.create()
            .texOffs(493, 288).addBox(-0.4142F, -1.0F, -0.25F, 0.8284F, 1.0F, 0.5F, D), PartPose.offsetAndRotation(-19.15F, -20.4F, -7.6F, 1.5708F, 1.1781F, -1.5708F));
        trim_detail.addOrReplaceChild("r522", CubeListBuilder.create()
            .texOffs(496, 288).addBox(-0.4142F, -1.0F, -0.25F, 0.8284F, 1.0F, 0.5F, D), PartPose.offsetAndRotation(-19.15F, -20.4F, -7.6F, 1.5708F, 0.3927F, -1.5708F));
        trim_detail.addOrReplaceChild("r523", CubeListBuilder.create()
            .texOffs(499, 288).addBox(-0.4142F, -1.0F, -0.25F, 0.8284F, 1.0F, 0.5F, D), PartPose.offsetAndRotation(-19.15F, -20.4F, -7.6F, 1.5708F, -0.3927F, -1.5708F));
        trim_detail.addOrReplaceChild("r524", CubeListBuilder.create()
            .texOffs(502, 288).addBox(-0.4142F, -1.0F, -0.25F, 0.8284F, 1.0F, 0.5F, D), PartPose.offsetAndRotation(-19.15F, -20.4F, -7.6F, 1.5708F, -1.1781F, -1.5708F));
        trim_detail.addOrReplaceChild("r525", CubeListBuilder.create()
            .texOffs(414, 264).addBox(-0.5895F, -2.2F, -0.25F, 1.179F, 2.2F, 0.5F, D), PartPose.offsetAndRotation(-19.25F, -14.6F, -9.8F, -1.5708F, -1.309F, 1.5708F));
        trim_detail.addOrReplaceChild("r526", CubeListBuilder.create()
            .texOffs(418, 264).addBox(-0.5895F, -2.2F, -0.25F, 1.179F, 2.2F, 0.5F, D), PartPose.offsetAndRotation(-19.25F, -14.6F, -9.8F, -1.5708F, -0.7854F, 1.5708F));
        trim_detail.addOrReplaceChild("r527", CubeListBuilder.create()
            .texOffs(422, 264).addBox(-0.5895F, -2.2F, -0.25F, 1.179F, 2.2F, 0.5F, D), PartPose.offsetAndRotation(-19.25F, -14.6F, -9.8F, -1.5708F, -0.2618F, 1.5708F));
        trim_detail.addOrReplaceChild("r528", CubeListBuilder.create()
            .texOffs(426, 264).addBox(-0.5895F, -2.2F, -0.25F, 1.179F, 2.2F, 0.5F, D), PartPose.offsetAndRotation(-19.25F, -14.6F, -9.8F, -1.5708F, 0.2618F, 1.5708F));
        trim_detail.addOrReplaceChild("r529", CubeListBuilder.create()
            .texOffs(430, 264).addBox(-0.5895F, -2.2F, -0.25F, 1.179F, 2.2F, 0.5F, D), PartPose.offsetAndRotation(-19.25F, -14.6F, -9.8F, -1.5708F, 0.7854F, 1.5708F));
        trim_detail.addOrReplaceChild("r530", CubeListBuilder.create()
            .texOffs(434, 266).addBox(-0.5895F, -2.2F, -0.25F, 1.179F, 2.2F, 0.5F, D), PartPose.offsetAndRotation(-19.25F, -14.6F, -9.8F, -1.5708F, 1.309F, 1.5708F));
        trim_detail.addOrReplaceChild("r531", CubeListBuilder.create()
            .texOffs(438, 266).addBox(-0.5895F, -2.2F, -0.25F, 1.179F, 2.2F, 0.5F, D), PartPose.offsetAndRotation(-19.25F, -14.6F, -9.8F, 1.5708F, 1.309F, -1.5708F));
        trim_detail.addOrReplaceChild("r532", CubeListBuilder.create()
            .texOffs(442, 266).addBox(-0.5895F, -2.2F, -0.25F, 1.179F, 2.2F, 0.5F, D), PartPose.offsetAndRotation(-19.25F, -14.6F, -9.8F, 1.5708F, 0.7854F, -1.5708F));
        trim_detail.addOrReplaceChild("r533", CubeListBuilder.create()
            .texOffs(446, 266).addBox(-0.5895F, -2.2F, -0.25F, 1.179F, 2.2F, 0.5F, D), PartPose.offsetAndRotation(-19.25F, -14.6F, -9.8F, 1.5708F, 0.2618F, -1.5708F));
        trim_detail.addOrReplaceChild("r534", CubeListBuilder.create()
            .texOffs(450, 266).addBox(-0.5895F, -2.2F, -0.25F, 1.179F, 2.2F, 0.5F, D), PartPose.offsetAndRotation(-19.25F, -14.6F, -9.8F, 1.5708F, -0.2618F, -1.5708F));
        trim_detail.addOrReplaceChild("r535", CubeListBuilder.create()
            .texOffs(454, 266).addBox(-0.5895F, -2.2F, -0.25F, 1.179F, 2.2F, 0.5F, D), PartPose.offsetAndRotation(-19.25F, -14.6F, -9.8F, 1.5708F, -0.7854F, -1.5708F));
        trim_detail.addOrReplaceChild("r536", CubeListBuilder.create()
            .texOffs(458, 266).addBox(-0.5895F, -2.2F, -0.25F, 1.179F, 2.2F, 0.5F, D), PartPose.offsetAndRotation(-19.25F, -14.6F, -9.8F, 1.5708F, -1.309F, -1.5708F));
        trim_detail.addOrReplaceChild("r537", CubeListBuilder.create()
            .texOffs(286, 285).addBox(-1.3629F, -9.4F, -0.4F, 2.7259F, 0.75F, 0.8F, NSWDU), PartPose.offsetAndRotation(18.0F, -7.0F, 26.0F, 1.5708F, -0.2749F, -1.5708F));
        trim_detail.addOrReplaceChild("r538", CubeListBuilder.create()
            .texOffs(294, 285).addBox(-1.3629F, -9.4F, -0.4F, 2.7259F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(18.0F, -7.0F, 26.0F, 1.5708F, -0.5629F, -1.5708F));
        trim_detail.addOrReplaceChild("r539", CubeListBuilder.create()
            .texOffs(302, 285).addBox(-1.3629F, -9.4F, -0.4F, 2.7259F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(18.0F, -7.0F, 26.0F, 1.5708F, -0.8508F, -1.5708F));
        trim_detail.addOrReplaceChild("r540", CubeListBuilder.create()
            .texOffs(310, 285).addBox(-1.3629F, -9.4F, -0.4F, 2.7259F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(18.0F, -7.0F, 26.0F, 1.5708F, -1.1388F, -1.5708F));
        trim_detail.addOrReplaceChild("r541", CubeListBuilder.create()
            .texOffs(318, 286).addBox(-1.3629F, -9.4F, -0.4F, 2.7259F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(18.0F, -7.0F, 26.0F, 1.5708F, -1.4268F, -1.5708F));
        trim_detail.addOrReplaceChild("r542", CubeListBuilder.create()
            .texOffs(326, 286).addBox(-1.3629F, -9.4F, -0.4F, 2.7259F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(18.0F, -7.0F, 26.0F, -1.5708F, -1.4268F, 1.5708F));
        trim_detail.addOrReplaceChild("r543", CubeListBuilder.create()
            .texOffs(334, 286).addBox(-1.3629F, -9.4F, -0.4F, 2.7259F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(18.0F, -7.0F, 26.0F, -1.5708F, -1.1388F, 1.5708F));
        trim_detail.addOrReplaceChild("r544", CubeListBuilder.create()
            .texOffs(342, 286).addBox(-1.3629F, -9.4F, -0.4F, 2.7259F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(18.0F, -7.0F, 26.0F, -1.5708F, -0.8508F, 1.5708F));
        trim_detail.addOrReplaceChild("r545", CubeListBuilder.create()
            .texOffs(350, 286).addBox(-1.3629F, -9.4F, -0.4F, 2.7259F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(18.0F, -7.0F, 26.0F, -1.5708F, -0.5629F, 1.5708F));
        trim_detail.addOrReplaceChild("r546", CubeListBuilder.create()
            .texOffs(358, 286).addBox(-1.3629F, -9.4F, -0.4F, 2.7259F, 0.75F, 0.8F, NSEDU), PartPose.offsetAndRotation(18.0F, -7.0F, 26.0F, -1.5708F, -0.2749F, 1.5708F));
        trim_detail.addOrReplaceChild("r547", CubeListBuilder.create()
            .texOffs(366, 286).addBox(-1.3629F, -9.4F, -0.4F, 2.7259F, 0.75F, 0.8F, NSWDU), PartPose.offsetAndRotation(-18.0F, -7.0F, 26.0F, 1.5708F, -0.2749F, -1.5708F));
        trim_detail.addOrReplaceChild("r548", CubeListBuilder.create()
            .texOffs(374, 286).addBox(-1.3629F, -9.4F, -0.4F, 2.7259F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(-18.0F, -7.0F, 26.0F, 1.5708F, -0.5629F, -1.5708F));
        trim_detail.addOrReplaceChild("r549", CubeListBuilder.create()
            .texOffs(382, 286).addBox(-1.3629F, -9.4F, -0.4F, 2.7259F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(-18.0F, -7.0F, 26.0F, 1.5708F, -0.8508F, -1.5708F));
        trim_detail.addOrReplaceChild("r550", CubeListBuilder.create()
            .texOffs(390, 286).addBox(-1.3629F, -9.4F, -0.4F, 2.7259F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(-18.0F, -7.0F, 26.0F, 1.5708F, -1.1388F, -1.5708F));
        trim_detail.addOrReplaceChild("r551", CubeListBuilder.create()
            .texOffs(398, 286).addBox(-1.3629F, -9.4F, -0.4F, 2.7259F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(-18.0F, -7.0F, 26.0F, 1.5708F, -1.4268F, -1.5708F));
        trim_detail.addOrReplaceChild("r552", CubeListBuilder.create()
            .texOffs(406, 286).addBox(-1.3629F, -9.4F, -0.4F, 2.7259F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(-18.0F, -7.0F, 26.0F, -1.5708F, -1.4268F, 1.5708F));
        trim_detail.addOrReplaceChild("r553", CubeListBuilder.create()
            .texOffs(414, 286).addBox(-1.3629F, -9.4F, -0.4F, 2.7259F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(-18.0F, -7.0F, 26.0F, -1.5708F, -1.1388F, 1.5708F));
        trim_detail.addOrReplaceChild("r554", CubeListBuilder.create()
            .texOffs(422, 286).addBox(-1.3629F, -9.4F, -0.4F, 2.7259F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(-18.0F, -7.0F, 26.0F, -1.5708F, -0.8508F, 1.5708F));
        trim_detail.addOrReplaceChild("r555", CubeListBuilder.create()
            .texOffs(430, 286).addBox(-1.3629F, -9.4F, -0.4F, 2.7259F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(-18.0F, -7.0F, 26.0F, -1.5708F, -0.5629F, 1.5708F));
        trim_detail.addOrReplaceChild("r556", CubeListBuilder.create()
            .texOffs(438, 286).addBox(-1.3629F, -9.4F, -0.4F, 2.7259F, 0.75F, 0.8F, NSEDU), PartPose.offsetAndRotation(-18.0F, -7.0F, 26.0F, -1.5708F, -0.2749F, 1.5708F));
        trim_detail.addOrReplaceChild("r557", CubeListBuilder.create()
            .texOffs(446, 286).addBox(-1.3629F, -9.4F, -0.4F, 2.7259F, 0.75F, 0.8F, NSWDU), PartPose.offsetAndRotation(18.0F, -7.0F, 41.0F, 1.5708F, -0.2749F, -1.5708F));
        trim_detail.addOrReplaceChild("r558", CubeListBuilder.create()
            .texOffs(454, 286).addBox(-1.3629F, -9.4F, -0.4F, 2.7259F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(18.0F, -7.0F, 41.0F, 1.5708F, -0.5629F, -1.5708F));
        trim_detail.addOrReplaceChild("r559", CubeListBuilder.create()
            .texOffs(462, 286).addBox(-1.3629F, -9.4F, -0.4F, 2.7259F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(18.0F, -7.0F, 41.0F, 1.5708F, -0.8508F, -1.5708F));
        trim_detail.addOrReplaceChild("r560", CubeListBuilder.create()
            .texOffs(470, 286).addBox(-1.3629F, -9.4F, -0.4F, 2.7259F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(18.0F, -7.0F, 41.0F, 1.5708F, -1.1388F, -1.5708F));
        trim_detail.addOrReplaceChild("r561", CubeListBuilder.create()
            .texOffs(478, 286).addBox(-1.3629F, -9.4F, -0.4F, 2.7259F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(18.0F, -7.0F, 41.0F, 1.5708F, -1.4268F, -1.5708F));
        trim_detail.addOrReplaceChild("r562", CubeListBuilder.create()
            .texOffs(486, 286).addBox(-1.3629F, -9.4F, -0.4F, 2.7259F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(18.0F, -7.0F, 41.0F, -1.5708F, -1.4268F, 1.5708F));
        trim_detail.addOrReplaceChild("r563", CubeListBuilder.create()
            .texOffs(494, 286).addBox(-1.3629F, -9.4F, -0.4F, 2.7259F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(18.0F, -7.0F, 41.0F, -1.5708F, -1.1388F, 1.5708F));
        trim_detail.addOrReplaceChild("r564", CubeListBuilder.create()
            .texOffs(502, 286).addBox(-1.3629F, -9.4F, -0.4F, 2.7259F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(18.0F, -7.0F, 41.0F, -1.5708F, -0.8508F, 1.5708F));
        trim_detail.addOrReplaceChild("r565", CubeListBuilder.create()
            .texOffs(0, 287).addBox(-1.3629F, -9.4F, -0.4F, 2.7259F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(18.0F, -7.0F, 41.0F, -1.5708F, -0.5629F, 1.5708F));
        trim_detail.addOrReplaceChild("r566", CubeListBuilder.create()
            .texOffs(8, 287).addBox(-1.3629F, -9.4F, -0.4F, 2.7259F, 0.75F, 0.8F, NSEDU), PartPose.offsetAndRotation(18.0F, -7.0F, 41.0F, -1.5708F, -0.2749F, 1.5708F));
        trim_detail.addOrReplaceChild("r567", CubeListBuilder.create()
            .texOffs(16, 287).addBox(-1.3629F, -9.4F, -0.4F, 2.7259F, 0.75F, 0.8F, NSWDU), PartPose.offsetAndRotation(-18.0F, -7.0F, 41.0F, 1.5708F, -0.2749F, -1.5708F));
        trim_detail.addOrReplaceChild("r568", CubeListBuilder.create()
            .texOffs(24, 287).addBox(-1.3629F, -9.4F, -0.4F, 2.7259F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(-18.0F, -7.0F, 41.0F, 1.5708F, -0.5629F, -1.5708F));
        trim_detail.addOrReplaceChild("r569", CubeListBuilder.create()
            .texOffs(32, 287).addBox(-1.3629F, -9.4F, -0.4F, 2.7259F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(-18.0F, -7.0F, 41.0F, 1.5708F, -0.8508F, -1.5708F));
        trim_detail.addOrReplaceChild("r570", CubeListBuilder.create()
            .texOffs(40, 287).addBox(-1.3629F, -9.4F, -0.4F, 2.7259F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(-18.0F, -7.0F, 41.0F, 1.5708F, -1.1388F, -1.5708F));
        trim_detail.addOrReplaceChild("r571", CubeListBuilder.create()
            .texOffs(48, 287).addBox(-1.3629F, -9.4F, -0.4F, 2.7259F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(-18.0F, -7.0F, 41.0F, 1.5708F, -1.4268F, -1.5708F));
        trim_detail.addOrReplaceChild("r572", CubeListBuilder.create()
            .texOffs(56, 287).addBox(-1.3629F, -9.4F, -0.4F, 2.7259F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(-18.0F, -7.0F, 41.0F, -1.5708F, -1.4268F, 1.5708F));
        trim_detail.addOrReplaceChild("r573", CubeListBuilder.create()
            .texOffs(64, 287).addBox(-1.3629F, -9.4F, -0.4F, 2.7259F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(-18.0F, -7.0F, 41.0F, -1.5708F, -1.1388F, 1.5708F));
        trim_detail.addOrReplaceChild("r574", CubeListBuilder.create()
            .texOffs(72, 287).addBox(-1.3629F, -9.4F, -0.4F, 2.7259F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(-18.0F, -7.0F, 41.0F, -1.5708F, -0.8508F, 1.5708F));
        trim_detail.addOrReplaceChild("r575", CubeListBuilder.create()
            .texOffs(80, 287).addBox(-1.3629F, -9.4F, -0.4F, 2.7259F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(-18.0F, -7.0F, 41.0F, -1.5708F, -0.5629F, 1.5708F));
        trim_detail.addOrReplaceChild("r576", CubeListBuilder.create()
            .texOffs(88, 287).addBox(-1.3629F, -9.4F, -0.4F, 2.7259F, 0.75F, 0.8F, NSEDU), PartPose.offsetAndRotation(-18.0F, -7.0F, 41.0F, -1.5708F, -0.2749F, 1.5708F));
        trim_detail.addOrReplaceChild("r577", CubeListBuilder.create()
            .texOffs(152, 287).addBox(-1.2375F, -9.4F, -0.4F, 2.4751F, 0.75F, 0.8F, NSWDU), PartPose.offsetAndRotation(18.0F, -7.0F, -40.0F, 1.5708F, -0.1309F, -1.5708F));
        trim_detail.addOrReplaceChild("r578", CubeListBuilder.create()
            .texOffs(159, 287).addBox(-1.2375F, -9.4F, -0.4F, 2.4751F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(18.0F, -7.0F, -40.0F, 1.5708F, -0.3927F, -1.5708F));
        trim_detail.addOrReplaceChild("r579", CubeListBuilder.create()
            .texOffs(166, 287).addBox(-1.2375F, -9.4F, -0.4F, 2.4751F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(18.0F, -7.0F, -40.0F, 1.5708F, -0.6545F, -1.5708F));
        trim_detail.addOrReplaceChild("r580", CubeListBuilder.create()
            .texOffs(173, 287).addBox(-1.2375F, -9.4F, -0.4F, 2.4751F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(18.0F, -7.0F, -40.0F, 1.5708F, -0.9163F, -1.5708F));
        trim_detail.addOrReplaceChild("r581", CubeListBuilder.create()
            .texOffs(180, 287).addBox(-1.2375F, -9.4F, -0.4F, 2.4751F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(18.0F, -7.0F, -40.0F, 1.5708F, -1.1781F, -1.5708F));
        trim_detail.addOrReplaceChild("r582", CubeListBuilder.create()
            .texOffs(187, 287).addBox(-1.2375F, -9.4F, -0.4F, 2.4751F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(18.0F, -7.0F, -40.0F, 1.5708F, -1.4399F, -1.5708F));
        trim_detail.addOrReplaceChild("r583", CubeListBuilder.create()
            .texOffs(194, 287).addBox(-1.2375F, -9.4F, -0.4F, 2.4751F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(18.0F, -7.0F, -40.0F, -1.5708F, -1.4399F, 1.5708F));
        trim_detail.addOrReplaceChild("r584", CubeListBuilder.create()
            .texOffs(201, 287).addBox(-1.2375F, -9.4F, -0.4F, 2.4751F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(18.0F, -7.0F, -40.0F, -1.5708F, -1.1781F, 1.5708F));
        trim_detail.addOrReplaceChild("r585", CubeListBuilder.create()
            .texOffs(208, 287).addBox(-1.2375F, -9.4F, -0.4F, 2.4751F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(18.0F, -7.0F, -40.0F, -1.5708F, -0.9163F, 1.5708F));
        trim_detail.addOrReplaceChild("r586", CubeListBuilder.create()
            .texOffs(215, 287).addBox(-1.2375F, -9.4F, -0.4F, 2.4751F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(18.0F, -7.0F, -40.0F, -1.5708F, -0.6545F, 1.5708F));
        trim_detail.addOrReplaceChild("r587", CubeListBuilder.create()
            .texOffs(222, 287).addBox(-1.2375F, -9.4F, -0.4F, 2.4751F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(18.0F, -7.0F, -40.0F, -1.5708F, -0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r588", CubeListBuilder.create()
            .texOffs(229, 287).addBox(-1.2375F, -9.4F, -0.4F, 2.4751F, 0.75F, 0.8F, NSEDU), PartPose.offsetAndRotation(18.0F, -7.0F, -40.0F, -1.5708F, -0.1309F, 1.5708F));
        trim_detail.addOrReplaceChild("r589", CubeListBuilder.create()
            .texOffs(236, 287).addBox(-1.2375F, -9.4F, -0.4F, 2.4751F, 0.75F, 0.8F, NSWDU), PartPose.offsetAndRotation(-18.0F, -7.0F, -40.0F, 1.5708F, -0.1309F, -1.5708F));
        trim_detail.addOrReplaceChild("r590", CubeListBuilder.create()
            .texOffs(243, 287).addBox(-1.2375F, -9.4F, -0.4F, 2.4751F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(-18.0F, -7.0F, -40.0F, 1.5708F, -0.3927F, -1.5708F));
        trim_detail.addOrReplaceChild("r591", CubeListBuilder.create()
            .texOffs(250, 287).addBox(-1.2375F, -9.4F, -0.4F, 2.4751F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(-18.0F, -7.0F, -40.0F, 1.5708F, -0.6545F, -1.5708F));
        trim_detail.addOrReplaceChild("r592", CubeListBuilder.create()
            .texOffs(257, 287).addBox(-1.2375F, -9.4F, -0.4F, 2.4751F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(-18.0F, -7.0F, -40.0F, 1.5708F, -0.9163F, -1.5708F));
        trim_detail.addOrReplaceChild("r593", CubeListBuilder.create()
            .texOffs(264, 287).addBox(-1.2375F, -9.4F, -0.4F, 2.4751F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(-18.0F, -7.0F, -40.0F, 1.5708F, -1.1781F, -1.5708F));
        trim_detail.addOrReplaceChild("r594", CubeListBuilder.create()
            .texOffs(271, 287).addBox(-1.2375F, -9.4F, -0.4F, 2.4751F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(-18.0F, -7.0F, -40.0F, 1.5708F, -1.4399F, -1.5708F));
        trim_detail.addOrReplaceChild("r595", CubeListBuilder.create()
            .texOffs(278, 287).addBox(-1.2375F, -9.4F, -0.4F, 2.4751F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(-18.0F, -7.0F, -40.0F, -1.5708F, -1.4399F, 1.5708F));
        trim_detail.addOrReplaceChild("r596", CubeListBuilder.create()
            .texOffs(285, 287).addBox(-1.2375F, -9.4F, -0.4F, 2.4751F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(-18.0F, -7.0F, -40.0F, -1.5708F, -1.1781F, 1.5708F));
        trim_detail.addOrReplaceChild("r597", CubeListBuilder.create()
            .texOffs(292, 287).addBox(-1.2375F, -9.4F, -0.4F, 2.4751F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(-18.0F, -7.0F, -40.0F, -1.5708F, -0.9163F, 1.5708F));
        trim_detail.addOrReplaceChild("r598", CubeListBuilder.create()
            .texOffs(299, 287).addBox(-1.2375F, -9.4F, -0.4F, 2.4751F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(-18.0F, -7.0F, -40.0F, -1.5708F, -0.6545F, 1.5708F));
        trim_detail.addOrReplaceChild("r599", CubeListBuilder.create()
            .texOffs(306, 287).addBox(-1.2375F, -9.4F, -0.4F, 2.4751F, 0.75F, 0.8F, NSDU), PartPose.offsetAndRotation(-18.0F, -7.0F, -40.0F, -1.5708F, -0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r600", CubeListBuilder.create()
            .texOffs(313, 288).addBox(-1.2375F, -9.4F, -0.4F, 2.4751F, 0.75F, 0.8F, NSEDU), PartPose.offsetAndRotation(-18.0F, -7.0F, -40.0F, -1.5708F, -0.1309F, 1.5708F));
        trim_detail.addOrReplaceChild("r601", CubeListBuilder.create()
            .texOffs(306, 258).addBox(-0.5799F, -1.4F, -0.8F, 1.1598F, 1.4F, 1.6F, D), PartPose.offsetAndRotation(9.6F, -45.0F, 53.0F, -1.5708F, -1.1781F, 1.5708F));
        trim_detail.addOrReplaceChild("r602", CubeListBuilder.create()
            .texOffs(312, 258).addBox(-0.5799F, -1.4F, -0.8F, 1.1598F, 1.4F, 1.6F, D), PartPose.offsetAndRotation(9.6F, -45.0F, 53.0F, -1.5708F, -0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r603", CubeListBuilder.create()
            .texOffs(318, 258).addBox(-0.5799F, -1.4F, -0.8F, 1.1598F, 1.4F, 1.6F, D), PartPose.offsetAndRotation(9.6F, -45.0F, 53.0F, -1.5708F, 0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r604", CubeListBuilder.create()
            .texOffs(342, 258).addBox(-0.5799F, -1.4F, -0.8F, 1.1598F, 1.4F, 1.6F, D), PartPose.offsetAndRotation(9.6F, -45.0F, 53.0F, 1.5708F, -0.3927F, -1.5708F));
        trim_detail.addOrReplaceChild("r605", CubeListBuilder.create()
            .texOffs(348, 258).addBox(-0.5799F, -1.4F, -0.8F, 1.1598F, 1.4F, 1.6F, D), PartPose.offsetAndRotation(9.6F, -45.0F, 53.0F, 1.5708F, -1.1781F, -1.5708F));
        trim_detail.addOrReplaceChild("r606", CubeListBuilder.create()
            .texOffs(366, 258).addBox(-0.5799F, -1.4F, -0.8F, 1.1598F, 1.4F, 1.6F, D), PartPose.offsetAndRotation(11.5F, -45.0F, 53.0F, -1.5708F, -1.1781F, 1.5708F));
        trim_detail.addOrReplaceChild("r607", CubeListBuilder.create()
            .texOffs(372, 258).addBox(-0.5799F, -1.4F, -0.8F, 1.1598F, 1.4F, 1.6F, D), PartPose.offsetAndRotation(11.5F, -45.0F, 53.0F, -1.5708F, -0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r608", CubeListBuilder.create()
            .texOffs(378, 258).addBox(-0.5799F, -1.4F, -0.8F, 1.1598F, 1.4F, 1.6F, D), PartPose.offsetAndRotation(11.5F, -45.0F, 53.0F, -1.5708F, 0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r609", CubeListBuilder.create()
            .texOffs(408, 258).addBox(-0.5799F, -1.4F, -0.8F, 1.1598F, 1.4F, 1.6F, D), PartPose.offsetAndRotation(11.5F, -45.0F, 53.0F, 1.5708F, -1.1781F, -1.5708F));
        trim_detail.addOrReplaceChild("r610", CubeListBuilder.create()
            .texOffs(426, 258).addBox(-0.5799F, -1.4F, -0.8F, 1.1598F, 1.4F, 1.6F, D), PartPose.offsetAndRotation(13.4F, -45.0F, 53.0F, -1.5708F, -1.1781F, 1.5708F));
        trim_detail.addOrReplaceChild("r611", CubeListBuilder.create()
            .texOffs(432, 258).addBox(-0.5799F, -1.4F, -0.8F, 1.1598F, 1.4F, 1.6F, D), PartPose.offsetAndRotation(13.4F, -45.0F, 53.0F, -1.5708F, -0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r612", CubeListBuilder.create()
            .texOffs(438, 260).addBox(-0.5799F, -1.4F, -0.8F, 1.1598F, 1.4F, 1.6F, D), PartPose.offsetAndRotation(13.4F, -45.0F, 53.0F, -1.5708F, 0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r613", CubeListBuilder.create()
            .texOffs(462, 260).addBox(-0.5799F, -1.4F, -0.8F, 1.1598F, 1.4F, 1.6F, D), PartPose.offsetAndRotation(13.4F, -45.0F, 53.0F, 1.5708F, -0.3927F, -1.5708F));
        trim_detail.addOrReplaceChild("r614", CubeListBuilder.create()
            .texOffs(468, 260).addBox(-0.5799F, -1.4F, -0.8F, 1.1598F, 1.4F, 1.6F, D), PartPose.offsetAndRotation(13.4F, -45.0F, 53.0F, 1.5708F, -1.1781F, -1.5708F));
        trim_detail.addOrReplaceChild("r615", CubeListBuilder.create()
            .texOffs(486, 260).addBox(-0.5799F, -1.4F, -0.8F, 1.1598F, 1.4F, 1.6F, D), PartPose.offsetAndRotation(15.3F, -45.0F, 53.0F, -1.5708F, -1.1781F, 1.5708F));
        trim_detail.addOrReplaceChild("r616", CubeListBuilder.create()
            .texOffs(492, 260).addBox(-0.5799F, -1.4F, -0.8F, 1.1598F, 1.4F, 1.6F, D), PartPose.offsetAndRotation(15.3F, -45.0F, 53.0F, -1.5708F, -0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r617", CubeListBuilder.create()
            .texOffs(498, 260).addBox(-0.5799F, -1.4F, -0.8F, 1.1598F, 1.4F, 1.6F, D), PartPose.offsetAndRotation(15.3F, -45.0F, 53.0F, -1.5708F, 0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r618", CubeListBuilder.create()
            .texOffs(18, 261).addBox(-0.5799F, -1.4F, -0.8F, 1.1598F, 1.4F, 1.6F, D), PartPose.offsetAndRotation(15.3F, -45.0F, 53.0F, 1.5708F, -1.1781F, -1.5708F));
        trim_detail.addOrReplaceChild("r619", CubeListBuilder.create()
            .texOffs(36, 261).addBox(-0.5799F, -1.4F, -0.8F, 1.1598F, 1.4F, 1.6F, D), PartPose.offsetAndRotation(-9.6F, -45.0F, 53.0F, -1.5708F, -1.1781F, 1.5708F));
        trim_detail.addOrReplaceChild("r620", CubeListBuilder.create()
            .texOffs(42, 261).addBox(-0.5799F, -1.4F, -0.8F, 1.1598F, 1.4F, 1.6F, D), PartPose.offsetAndRotation(-9.6F, -45.0F, 53.0F, -1.5708F, -0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r621", CubeListBuilder.create()
            .texOffs(48, 261).addBox(-0.5799F, -1.4F, -0.8F, 1.1598F, 1.4F, 1.6F, D), PartPose.offsetAndRotation(-9.6F, -45.0F, 53.0F, -1.5708F, 0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r622", CubeListBuilder.create()
            .texOffs(72, 261).addBox(-0.5799F, -1.4F, -0.8F, 1.1598F, 1.4F, 1.6F, D), PartPose.offsetAndRotation(-9.6F, -45.0F, 53.0F, 1.5708F, -0.3927F, -1.5708F));
        trim_detail.addOrReplaceChild("r623", CubeListBuilder.create()
            .texOffs(78, 261).addBox(-0.5799F, -1.4F, -0.8F, 1.1598F, 1.4F, 1.6F, D), PartPose.offsetAndRotation(-9.6F, -45.0F, 53.0F, 1.5708F, -1.1781F, -1.5708F));
        trim_detail.addOrReplaceChild("r624", CubeListBuilder.create()
            .texOffs(96, 261).addBox(-0.5799F, -1.4F, -0.8F, 1.1598F, 1.4F, 1.6F, D), PartPose.offsetAndRotation(-11.5F, -45.0F, 53.0F, -1.5708F, -1.1781F, 1.5708F));
        trim_detail.addOrReplaceChild("r625", CubeListBuilder.create()
            .texOffs(102, 261).addBox(-0.5799F, -1.4F, -0.8F, 1.1598F, 1.4F, 1.6F, D), PartPose.offsetAndRotation(-11.5F, -45.0F, 53.0F, -1.5708F, -0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r626", CubeListBuilder.create()
            .texOffs(108, 261).addBox(-0.5799F, -1.4F, -0.8F, 1.1598F, 1.4F, 1.6F, D), PartPose.offsetAndRotation(-11.5F, -45.0F, 53.0F, -1.5708F, 0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r627", CubeListBuilder.create()
            .texOffs(138, 261).addBox(-0.5799F, -1.4F, -0.8F, 1.1598F, 1.4F, 1.6F, D), PartPose.offsetAndRotation(-11.5F, -45.0F, 53.0F, 1.5708F, -1.1781F, -1.5708F));
        trim_detail.addOrReplaceChild("r628", CubeListBuilder.create()
            .texOffs(156, 261).addBox(-0.5799F, -1.4F, -0.8F, 1.1598F, 1.4F, 1.6F, D), PartPose.offsetAndRotation(-13.4F, -45.0F, 53.0F, -1.5708F, -1.1781F, 1.5708F));
        trim_detail.addOrReplaceChild("r629", CubeListBuilder.create()
            .texOffs(162, 261).addBox(-0.5799F, -1.4F, -0.8F, 1.1598F, 1.4F, 1.6F, D), PartPose.offsetAndRotation(-13.4F, -45.0F, 53.0F, -1.5708F, -0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r630", CubeListBuilder.create()
            .texOffs(168, 261).addBox(-0.5799F, -1.4F, -0.8F, 1.1598F, 1.4F, 1.6F, D), PartPose.offsetAndRotation(-13.4F, -45.0F, 53.0F, -1.5708F, 0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r631", CubeListBuilder.create()
            .texOffs(192, 261).addBox(-0.5799F, -1.4F, -0.8F, 1.1598F, 1.4F, 1.6F, D), PartPose.offsetAndRotation(-13.4F, -45.0F, 53.0F, 1.5708F, -0.3927F, -1.5708F));
        trim_detail.addOrReplaceChild("r632", CubeListBuilder.create()
            .texOffs(198, 261).addBox(-0.5799F, -1.4F, -0.8F, 1.1598F, 1.4F, 1.6F, D), PartPose.offsetAndRotation(-13.4F, -45.0F, 53.0F, 1.5708F, -1.1781F, -1.5708F));
    }

    private static void trim5(PartDefinition root) {
        PartDefinition trim_detail = root.getChild("trim").getChild("detail");
        trim_detail.addOrReplaceChild("r633", CubeListBuilder.create()
            .texOffs(216, 261).addBox(-0.5799F, -1.4F, -0.8F, 1.1598F, 1.4F, 1.6F, D), PartPose.offsetAndRotation(-15.3F, -45.0F, 53.0F, -1.5708F, -1.1781F, 1.5708F));
        trim_detail.addOrReplaceChild("r634", CubeListBuilder.create()
            .texOffs(222, 261).addBox(-0.5799F, -1.4F, -0.8F, 1.1598F, 1.4F, 1.6F, D), PartPose.offsetAndRotation(-15.3F, -45.0F, 53.0F, -1.5708F, -0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r635", CubeListBuilder.create()
            .texOffs(228, 261).addBox(-0.5799F, -1.4F, -0.8F, 1.1598F, 1.4F, 1.6F, D), PartPose.offsetAndRotation(-15.3F, -45.0F, 53.0F, -1.5708F, 0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r636", CubeListBuilder.create()
            .texOffs(258, 261).addBox(-0.5799F, -1.4F, -0.8F, 1.1598F, 1.4F, 1.6F, D), PartPose.offsetAndRotation(-15.3F, -45.0F, 53.0F, 1.5708F, -1.1781F, -1.5708F));
        trim_detail.addOrReplaceChild("r637", CubeListBuilder.create()
            .texOffs(304, 271).addBox(-9.0F, -0.4F, -0.4F, 18.0F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.4F, -21.0F, 58.4F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r638", CubeListBuilder.create()
            .texOffs(224, 267).addBox(-19.8F, -0.4F, -0.4F, 39.6F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(3.8F, -28.8F, 58.0F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r639", CubeListBuilder.create()
            .texOffs(211, 285).addBox(-2.3F, -0.4F, -0.4F, 4.6F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(3.8F, -48.6F, 55.7F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r640", CubeListBuilder.create()
            .texOffs(342, 271).addBox(-9.0F, -0.4F, -0.4F, 18.0F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(-11.4F, -21.0F, 58.4F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r641", CubeListBuilder.create()
            .texOffs(305, 267).addBox(-19.8F, -0.4F, -0.4F, 39.6F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(-3.8F, -28.8F, 58.0F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r642", CubeListBuilder.create()
            .texOffs(222, 285).addBox(-2.3F, -0.4F, -0.4F, 4.6F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(-3.8F, -48.6F, 55.7F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r643", CubeListBuilder.create()
            .texOffs(0, 252).addBox(-47.5F, -0.55F, -0.55F, 95.0F, 1.1F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -9.0F, -2.5F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r644", CubeListBuilder.create()
            .texOffs(320, 288).addBox(-1.2997F, -4.0F, -0.28F, 2.5994F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -29.6F, -50.4F, 0.4174F, -0.131F, 0.2864F));
        trim_detail.addOrReplaceChild("r645", CubeListBuilder.create()
            .texOffs(320, 288).addBox(-1.2997F, -4.0F, -0.28F, 2.5994F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -29.6F, -50.4F, 0.2675F, -0.3489F, 0.8951F));
        trim_detail.addOrReplaceChild("r646", CubeListBuilder.create()
            .texOffs(320, 288).addBox(-1.2997F, -4.0F, -0.28F, 2.5994F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -29.6F, -50.4F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r647", CubeListBuilder.create()
            .texOffs(320, 288).addBox(-1.2997F, -4.0F, -0.28F, 2.5994F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -29.6F, -50.4F, -0.2675F, -0.3489F, 2.2465F));
        trim_detail.addOrReplaceChild("r648", CubeListBuilder.create()
            .texOffs(320, 288).addBox(-1.2997F, -4.0F, -0.28F, 2.5994F, 0.45F, 0.56F, NSU), PartPose.offsetAndRotation(8.0F, -29.6F, -50.4F, -0.4174F, -0.131F, 2.8552F));
        trim_detail.addOrReplaceChild("r649", CubeListBuilder.create()
            .texOffs(320, 288).addBox(-1.2997F, -4.0F, -0.28F, 2.5994F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -29.6F, -50.4F, -0.4174F, 0.131F, -2.8552F));
        trim_detail.addOrReplaceChild("r650", CubeListBuilder.create()
            .texOffs(320, 288).addBox(-1.2997F, -4.0F, -0.28F, 2.5994F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -29.6F, -50.4F, -0.2675F, 0.3489F, -2.2465F));
        trim_detail.addOrReplaceChild("r651", CubeListBuilder.create()
            .texOffs(320, 288).addBox(-1.2997F, -4.0F, -0.28F, 2.5994F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -29.6F, -50.4F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r652", CubeListBuilder.create()
            .texOffs(320, 288).addBox(-1.2997F, -4.0F, -0.28F, 2.5994F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -29.6F, -50.4F, 0.2675F, 0.3489F, -0.8951F));
        trim_detail.addOrReplaceChild("r653", CubeListBuilder.create()
            .texOffs(320, 288).addBox(-1.2997F, -4.0F, -0.28F, 2.5994F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -29.6F, -50.4F, 0.4174F, 0.131F, -0.2864F));
        trim_detail.addOrReplaceChild("r654", CubeListBuilder.create()
            .texOffs(510, 231).addBox(7.65F, -33.3F, -50.52F, 0.7F, 3.3F, 0.24F, NSWE), PartPose.offsetAndRotation(-21.6F, -58.1504F, -8.103F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r655", CubeListBuilder.create()
            .texOffs(510, 231).addBox(7.65F, -33.3F, -50.52F, 0.7F, 3.3F, 0.24F, NSWE), PartPose.offsetAndRotation(37.6F, -43.6495F, -1.3411F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r656", CubeListBuilder.create()
            .texOffs(510, 231).addBox(7.65F, -33.3F, -50.52F, 0.7F, 3.3F, 0.24F, NSWE), PartPose.offsetAndRotation(16.0F, -77.7267F, -17.2316F, -0.4363F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r657", CubeListBuilder.create()
            .texOffs(244, 285).addBox(-54.4F, -30.1F, -8.5F, 3.7F, 1.0F, 1.0F, NSDU), PartPose.offsetAndRotation(0.0F, -24.0732F, 7.7874F, 1.5708F, -1.1345F, -1.5708F));
        trim_detail.addOrReplaceChild("r658", CubeListBuilder.create()
            .texOffs(136, 292).addBox(8.4F, -29.75F, -52.0F, 2.0F, 0.25F, 0.3F, NSED)
            .texOffs(141, 292).addBox(5.6F, -29.75F, -52.0F, 2.0F, 0.25F, 0.3F, NSWD), PartPose.offsetAndRotation(0.0F, -24.0732F, 7.7874F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r659", CubeListBuilder.create()
            .texOffs(505, 288).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(9.6F, -18.4F, -58.25F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r660", CubeListBuilder.create()
            .texOffs(508, 288).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SED), PartPose.offsetAndRotation(8.0F, -18.4F, -58.25F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r661", CubeListBuilder.create()
            .texOffs(0, 289).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SED), PartPose.offsetAndRotation(6.4F, -18.4F, -58.25F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r662", CubeListBuilder.create()
            .texOffs(159, 285).addBox(6.3F, -38.7F, -38.5F, 5.4F, 0.7F, 1.1F, NSWED)
            .texOffs(7, 289).addBox(9.9F, -40.0F, -38.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(9, 289).addBox(7.7F, -40.0F, -38.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(452, 150).addBox(12.4F, -38.5F, -37.3F, 0.8F, 10.5F, 0.15F, NSWED)
            .texOffs(185, 285).addBox(-11.7F, -38.7F, -38.5F, 5.4F, 0.7F, 1.1F, NSWED)
            .texOffs(15, 289).addBox(-8.1F, -40.0F, -38.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(17, 289).addBox(-10.3F, -40.0F, -38.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(257, 152).addBox(-13.2F, -38.5F, -37.3F, 0.8F, 10.5F, 0.15F, NSWED), PartPose.offsetAndRotation(0.0F, 7.3872F, -6.1157F, -0.2094F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r663", CubeListBuilder.create()
            .texOffs(172, 285).addBox(5.3F, -38.7F, -22.5F, 5.4F, 0.7F, 1.1F, NWE)
            .texOffs(11, 289).addBox(8.9F, -40.0F, -22.1F, 0.4F, 1.4F, 0.4F, NWE)
            .texOffs(13, 289).addBox(6.7F, -40.0F, -22.1F, 0.4F, 1.4F, 0.4F, NWE)
            .texOffs(300, 151).addBox(11.4F, -38.5F, -21.3F, 0.8F, 10.5F, 0.15F, NED)
            .texOffs(198, 285).addBox(-10.7F, -38.7F, -22.5F, 5.4F, 0.7F, 1.1F, NWE)
            .texOffs(19, 289).addBox(-7.1F, -40.0F, -22.1F, 0.4F, 1.4F, 0.4F, NWE)
            .texOffs(21, 289).addBox(-9.3F, -40.0F, -22.1F, 0.4F, 1.4F, 0.4F, NWE)
            .texOffs(28, 156).addBox(-12.2F, -38.5F, -21.3F, 0.8F, 10.5F, 0.15F, NWD), PartPose.offsetAndRotation(0.0F, 4.0606F, -5.7661F, -0.2094F, 0.0F, 0.0F));
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create()
            .texOffs(294, 261).addBox(13.55F, -15.7F, -61.45F, 2.1F, 2.1F, 0.0F, N)
            .texOffs(299, 261).addBox(13.55F, -18.1F, -61.45F, 2.1F, 2.1F, 0.0F, N)
            .texOffs(304, 261).addBox(11.35F, -15.7F, -61.45F, 2.1F, 2.1F, 0.0F, N)
            .texOffs(309, 261).addBox(11.35F, -18.1F, -61.45F, 2.1F, 2.1F, 0.0F, N)
            .texOffs(319, 261).addBox(-13.45F, -15.7F, -61.45F, 2.1F, 2.1F, 0.0F, N)
            .texOffs(324, 261).addBox(-13.45F, -18.1F, -61.45F, 2.1F, 2.1F, 0.0F, N)
            .texOffs(329, 261).addBox(-15.65F, -15.7F, -61.45F, 2.1F, 2.1F, 0.0F, N)
            .texOffs(334, 261).addBox(-15.65F, -18.1F, -61.45F, 2.1F, 2.1F, 0.0F, N)
            .texOffs(218, 198).addBox(12.6F, -25.0F, 56.8F, 4.4F, 6.0F, 0.8F, SWEDU)
            .texOffs(321, 251).addBox(12.6F, -15.2F, 56.8F, 4.4F, 2.6F, 0.8F, SWEDU)
            .texOffs(229, 198).addBox(-17.0F, -25.0F, 56.8F, 4.4F, 6.0F, 0.8F, SWEDU)
            .texOffs(343, 251).addBox(-17.0F, -15.2F, 56.8F, 4.4F, 2.6F, 0.8F, SWEDU)
            .texOffs(200, 258).addBox(5.4F, -33.1F, -55.25F, 5.2F, 2.4F, 0.4F, SWE)
            .texOffs(354, 251).addBox(-2.3F, -32.7F, -55.6F, 4.6F, 2.9F, 0.5F, NSWED), PartPose.offset(0.0F, 24.0F, 0.0F));
        lights.addOrReplaceChild("r664", CubeListBuilder.create()
            .texOffs(16, 248).addBox(-48.6F, -51.4F, -17.7F, 6.2F, 2.2F, 0.9F, NWEDU)
            .texOffs(31, 248).addBox(-48.6F, -51.4F, 16.9F, 6.2F, 2.2F, 0.9F, SWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        lights.addOrReplaceChild("r665", CubeListBuilder.create()
            .texOffs(57, 227).addBox(-2.6F, 47.0F, -27.15F, 5.2F, 4.0F, 0.2F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        PartDefinition lights_detail = lights.addOrReplaceChild("detail", CubeListBuilder.create(), PartPose.ZERO);
        lights_detail.addOrReplaceChild("r666", CubeListBuilder.create()
            .texOffs(336, 282).addBox(-14.8F, -35.6F, -18.0F, 9.6F, 0.8F, 0.5F, NWEDU)
            .texOffs(357, 282).addBox(-14.8F, -35.6F, 17.6F, 9.6F, 0.8F, 0.5F, SWEDU)
            .texOffs(138, 287).addBox(52.0F, -15.8F, -18.2F, 2.6F, 1.4F, 0.6F, CubeDeformation.NONE)
            .texOffs(145, 287).addBox(52.0F, -15.8F, 17.8F, 2.6F, 1.4F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
    }

    private static void signalL(PartDefinition root) {
        root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(240, 248).addBox(11.27F, -20.73F, -61.73F, 4.46F, 2.26F, 1.46F, CubeDeformation.NONE)
            .texOffs(430, 226).addBox(12.47F, -18.73F, 56.67F, 4.66F, 3.26F, 1.06F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void beaconA(PartDefinition root) {
        PartDefinition beacon_a = root.addOrReplaceChild("beacon_a", CubeListBuilder.create()
            .texOffs(35, 227).addBox(11.4F, -23.9F, -61.65F, 4.2F, 2.9F, 1.25F, CubeDeformation.NONE)
            .texOffs(170, 198).addBox(12.6F, -42.2F, 56.4F, 4.4F, 4.8F, 1.3F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        beacon_a.addOrReplaceChild("r667", CubeListBuilder.create()
            .texOffs(252, 248).addBox(-31.0F, -51.4F, -17.8F, 4.6F, 2.2F, 1.2F, CubeDeformation.NONE)
            .texOffs(390, 211).addBox(51.6F, -33.0F, 17.7F, 3.4F, 5.0F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        beacon_a.addOrReplaceChild("r668", CubeListBuilder.create()
            .texOffs(350, 181).addBox(0.4F, 50.0F, -57.0F, 3.6F, 6.0F, 2.6F, CubeDeformation.NONE)
            .texOffs(376, 181).addBox(4.25F, 50.0F, -57.0F, 3.6F, 6.0F, 2.6F, CubeDeformation.NONE)
            .texOffs(402, 181).addBox(8.1F, 50.0F, -57.0F, 3.6F, 6.0F, 2.6F, CubeDeformation.NONE)
            .texOffs(34, 182).addBox(11.95F, 50.0F, -57.0F, 3.6F, 6.0F, 2.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
    }

    private static void signalR(PartDefinition root) {
        root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(264, 248).addBox(-15.73F, -20.73F, -61.73F, 4.46F, 2.26F, 1.46F, CubeDeformation.NONE)
            .texOffs(442, 226).addBox(-17.13F, -18.73F, 56.67F, 4.66F, 3.26F, 1.06F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void beaconB(PartDefinition root) {
        PartDefinition beacon_b = root.addOrReplaceChild("beacon_b", CubeListBuilder.create()
            .texOffs(46, 227).addBox(-15.6F, -23.9F, -61.65F, 4.2F, 2.9F, 1.25F, CubeDeformation.NONE)
            .texOffs(194, 198).addBox(-17.0F, -42.2F, 56.4F, 4.4F, 4.8F, 1.3F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        beacon_b.addOrReplaceChild("r669", CubeListBuilder.create()
            .texOffs(276, 248).addBox(-31.0F, -51.4F, 16.6F, 4.6F, 2.2F, 1.2F, CubeDeformation.NONE)
            .texOffs(245, 211).addBox(51.6F, -33.0F, -18.3F, 3.4F, 5.0F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        beacon_b.addOrReplaceChild("r670", CubeListBuilder.create()
            .texOffs(363, 181).addBox(-4.0F, 50.0F, -57.0F, 3.6F, 6.0F, 2.6F, CubeDeformation.NONE)
            .texOffs(389, 181).addBox(-7.85F, 50.0F, -57.0F, 3.6F, 6.0F, 2.6F, CubeDeformation.NONE)
            .texOffs(21, 182).addBox(-11.7F, 50.0F, -57.0F, 3.6F, 6.0F, 2.6F, CubeDeformation.NONE)
            .texOffs(47, 182).addBox(-15.55F, 50.0F, -57.0F, 3.6F, 6.0F, 2.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
    }

    private static void wheelFl(PartDefinition root) {
        PartDefinition wheel_fl = root.addOrReplaceChild("wheel_fl", CubeListBuilder.create()
            .texOffs(3, 289).addBox(1.8172F, -1.7379F, 0.2308F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(3, 289).addBox(1.8172F, -1.1704F, 1.012F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(3, 289).addBox(1.8172F, -0.252F, 1.3104F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(3, 289).addBox(1.8172F, 0.6664F, 1.012F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(3, 289).addBox(1.8172F, 1.2339F, 0.2308F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(3, 289).addBox(1.8172F, 1.2339F, -0.7348F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(3, 289).addBox(1.8172F, 0.6664F, -1.516F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(3, 289).addBox(1.8172F, -0.252F, -1.8144F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(3, 289).addBox(1.8172F, -1.1704F, -1.516F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(3, 289).addBox(1.8172F, -1.7379F, -0.7348F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offset(14.9F, 17.0F, -40.0F));
        wheel_fl.addOrReplaceChild("r671", CubeListBuilder.create()
            .texOffs(505, 205).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_fl.addOrReplaceChild("r672", CubeListBuilder.create()
            .texOffs(505, 205).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_fl.addOrReplaceChild("r673", CubeListBuilder.create()
            .texOffs(505, 205).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r674", CubeListBuilder.create()
            .texOffs(505, 205).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_fl.addOrReplaceChild("r675", CubeListBuilder.create()
            .texOffs(505, 205).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_fl.addOrReplaceChild("r676", CubeListBuilder.create()
            .texOffs(505, 205).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_fl.addOrReplaceChild("r677", CubeListBuilder.create()
            .texOffs(505, 205).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_fl.addOrReplaceChild("r678", CubeListBuilder.create()
            .texOffs(505, 205).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r679", CubeListBuilder.create()
            .texOffs(505, 205).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_fl.addOrReplaceChild("r680", CubeListBuilder.create()
            .texOffs(505, 205).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_fl.addOrReplaceChild("r681", CubeListBuilder.create()
            .texOffs(505, 205).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_fl.addOrReplaceChild("r682", CubeListBuilder.create()
            .texOffs(505, 205).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_fl.addOrReplaceChild("r683", CubeListBuilder.create()
            .texOffs(505, 205).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r684", CubeListBuilder.create()
            .texOffs(505, 205).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_fl.addOrReplaceChild("r685", CubeListBuilder.create()
            .texOffs(505, 205).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_fl.addOrReplaceChild("r686", CubeListBuilder.create()
            .texOffs(505, 205).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_fl.addOrReplaceChild("r687", CubeListBuilder.create()
            .texOffs(505, 205).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_fl.addOrReplaceChild("r688", CubeListBuilder.create()
            .texOffs(505, 205).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r689", CubeListBuilder.create()
            .texOffs(505, 205).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_fl.addOrReplaceChild("r690", CubeListBuilder.create()
            .texOffs(505, 205).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_fl.addOrReplaceChild("r691", CubeListBuilder.create()
            .texOffs(478, 109).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(2.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r692", CubeListBuilder.create()
            .texOffs(355, 110).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-2.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r693", CubeListBuilder.create()
            .texOffs(205, 264).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r694", CubeListBuilder.create()
            .texOffs(205, 264).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r695", CubeListBuilder.create()
            .texOffs(205, 264).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r696", CubeListBuilder.create()
            .texOffs(205, 264).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r697", CubeListBuilder.create()
            .texOffs(205, 264).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r698", CubeListBuilder.create()
            .texOffs(205, 264).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r699", CubeListBuilder.create()
            .texOffs(205, 264).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r700", CubeListBuilder.create()
            .texOffs(205, 264).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r701", CubeListBuilder.create()
            .texOffs(205, 264).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r702", CubeListBuilder.create()
            .texOffs(205, 264).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r703", CubeListBuilder.create()
            .texOffs(205, 264).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r704", CubeListBuilder.create()
            .texOffs(205, 264).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r705", CubeListBuilder.create()
            .texOffs(205, 264).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r706", CubeListBuilder.create()
            .texOffs(205, 264).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r707", CubeListBuilder.create()
            .texOffs(205, 264).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r708", CubeListBuilder.create()
            .texOffs(205, 264).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r709", CubeListBuilder.create()
            .texOffs(210, 173).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(1.8672F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r710", CubeListBuilder.create()
            .texOffs(316, 181).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(0.7672F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r711", CubeListBuilder.create()
            .texOffs(210, 264).addBox(-40.868F, -7.868F, -17.0472F, 1.736F, 1.736F, 0.48F, NWEDU), PartPose.offsetAndRotation(-14.9F, 7.0F, 40.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r712", CubeListBuilder.create()
            .texOffs(462, 266).addBox(-0.38F, -0.6076F, -0.6076F, 0.4F, 1.2152F, 1.2152F, NEDU), PartPose.offsetAndRotation(2.1472F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelFr(PartDefinition root) {
        PartDefinition wheel_fr = root.addOrReplaceChild("wheel_fr", CubeListBuilder.create(), PartPose.offset(-14.9F, 17.0F, -40.0F));
        wheel_fr.addOrReplaceChild("r713", CubeListBuilder.create()
            .texOffs(505, 205).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_fr.addOrReplaceChild("r714", CubeListBuilder.create()
            .texOffs(505, 205).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_fr.addOrReplaceChild("r715", CubeListBuilder.create()
            .texOffs(505, 205).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r716", CubeListBuilder.create()
            .texOffs(505, 205).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_fr.addOrReplaceChild("r717", CubeListBuilder.create()
            .texOffs(505, 205).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_fr.addOrReplaceChild("r718", CubeListBuilder.create()
            .texOffs(505, 205).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_fr.addOrReplaceChild("r719", CubeListBuilder.create()
            .texOffs(505, 205).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_fr.addOrReplaceChild("r720", CubeListBuilder.create()
            .texOffs(505, 205).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r721", CubeListBuilder.create()
            .texOffs(505, 205).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_fr.addOrReplaceChild("r722", CubeListBuilder.create()
            .texOffs(505, 205).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_fr.addOrReplaceChild("r723", CubeListBuilder.create()
            .texOffs(505, 205).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_fr.addOrReplaceChild("r724", CubeListBuilder.create()
            .texOffs(505, 205).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_fr.addOrReplaceChild("r725", CubeListBuilder.create()
            .texOffs(505, 205).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r726", CubeListBuilder.create()
            .texOffs(505, 205).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_fr.addOrReplaceChild("r727", CubeListBuilder.create()
            .texOffs(505, 205).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_fr.addOrReplaceChild("r728", CubeListBuilder.create()
            .texOffs(505, 205).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_fr.addOrReplaceChild("r729", CubeListBuilder.create()
            .texOffs(505, 205).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_fr.addOrReplaceChild("r730", CubeListBuilder.create()
            .texOffs(505, 205).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r731", CubeListBuilder.create()
            .texOffs(505, 205).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_fr.addOrReplaceChild("r732", CubeListBuilder.create()
            .texOffs(505, 205).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_fr.addOrReplaceChild("r733", CubeListBuilder.create()
            .texOffs(478, 109).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-2.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r734", CubeListBuilder.create()
            .texOffs(355, 110).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(2.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r735", CubeListBuilder.create()
            .texOffs(205, 264).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r736", CubeListBuilder.create()
            .texOffs(205, 264).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r737", CubeListBuilder.create()
            .texOffs(205, 264).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r738", CubeListBuilder.create()
            .texOffs(205, 264).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r739", CubeListBuilder.create()
            .texOffs(205, 264).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r740", CubeListBuilder.create()
            .texOffs(205, 264).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r741", CubeListBuilder.create()
            .texOffs(205, 264).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r742", CubeListBuilder.create()
            .texOffs(205, 264).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r743", CubeListBuilder.create()
            .texOffs(205, 264).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r744", CubeListBuilder.create()
            .texOffs(205, 264).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r745", CubeListBuilder.create()
            .texOffs(205, 264).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r746", CubeListBuilder.create()
            .texOffs(205, 264).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r747", CubeListBuilder.create()
            .texOffs(205, 264).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r748", CubeListBuilder.create()
            .texOffs(205, 264).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r749", CubeListBuilder.create()
            .texOffs(205, 264).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r750", CubeListBuilder.create()
            .texOffs(205, 264).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r751", CubeListBuilder.create()
            .texOffs(210, 173).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8672F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r752", CubeListBuilder.create()
            .texOffs(316, 181).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(-0.7672F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r753", CubeListBuilder.create()
            .texOffs(210, 264).addBox(-0.868F, -0.868F, -2.1472F, 1.736F, 1.736F, 0.48F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r754", CubeListBuilder.create()
            .texOffs(462, 266).addBox(-0.38F, -0.6076F, -0.6076F, 0.4F, 1.2152F, 1.2152F, NEDU), PartPose.offsetAndRotation(-2.1472F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r755", CubeListBuilder.create()
            .texOffs(3, 289).addBox(1.8172F, -1.7379F, 0.2308F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(3, 289).addBox(1.8172F, -1.1704F, 1.012F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(3, 289).addBox(1.8172F, -0.252F, 1.3104F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(3, 289).addBox(1.8172F, 0.6664F, 1.012F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(3, 289).addBox(1.8172F, 1.2339F, 0.2308F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(3, 289).addBox(1.8172F, 1.2339F, -0.7348F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(3, 289).addBox(1.8172F, 0.6664F, -1.516F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(3, 289).addBox(1.8172F, -0.252F, -1.8144F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(3, 289).addBox(1.8172F, -1.1704F, -1.516F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(3, 289).addBox(1.8172F, -1.7379F, -0.7348F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
    }

    private static void wheelRl(PartDefinition root) {
        PartDefinition wheel_rl = root.addOrReplaceChild("wheel_rl", CubeListBuilder.create()
            .texOffs(5, 289).addBox(2.05F, -1.6955F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(5, 289).addBox(2.05F, -0.8499F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(5, 289).addBox(2.05F, 0.3459F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(5, 289).addBox(2.05F, 1.1915F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(5, 289).addBox(2.05F, 1.1915F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(5, 289).addBox(2.05F, 0.3459F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(5, 289).addBox(2.05F, -0.8499F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(5, 289).addBox(2.05F, -1.6955F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offset(13.3F, 17.0F, 26.0F));
        wheel_rl.addOrReplaceChild("r756", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r757", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r758", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r759", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r760", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r761", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r762", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r763", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r764", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r765", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r766", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r767", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r768", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r769", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r770", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r771", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r772", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r773", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r774", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r775", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r776", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r777", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r778", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r779", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r780", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r781", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r782", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r783", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r784", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r785", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r786", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r787", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r788", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r789", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r790", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r791", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r792", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r793", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r794", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r795", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r796", CubeListBuilder.create()
            .texOffs(300, 111).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-0.27F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r797", CubeListBuilder.create()
            .texOffs(300, 111).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(0.27F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r798", CubeListBuilder.create()
            .texOffs(300, 111).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(4.3F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r799", CubeListBuilder.create()
            .texOffs(63, 114).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-4.3F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r800", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.72F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r801", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.72F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r802", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.72F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r803", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.72F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r804", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.72F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r805", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.72F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r806", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.72F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r807", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.72F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r808", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.72F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r809", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.72F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r810", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.72F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r811", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.72F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r812", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.72F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r813", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.72F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r814", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.72F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r815", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.72F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r816", CubeListBuilder.create()
            .texOffs(467, 180).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(2.1F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r817", CubeListBuilder.create()
            .texOffs(333, 181).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(1.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r818", CubeListBuilder.create()
            .texOffs(215, 264).addBox(25.132F, -7.868F, -15.68F, 1.736F, 1.736F, 0.48F, NWEDU), PartPose.offsetAndRotation(-13.3F, 7.0F, -26.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r819", CubeListBuilder.create()
            .texOffs(466, 266).addBox(-0.38F, -0.6076F, -0.6076F, 0.4F, 1.2152F, 1.2152F, NEDU), PartPose.offsetAndRotation(2.38F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelRr(PartDefinition root) {
        PartDefinition wheel_rr = root.addOrReplaceChild("wheel_rr", CubeListBuilder.create(), PartPose.offset(-13.3F, 17.0F, 26.0F));
        wheel_rr.addOrReplaceChild("r820", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r821", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r822", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r823", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r824", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r825", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r826", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r827", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r828", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r829", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r830", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r831", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r832", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r833", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r834", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r835", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r836", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r837", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r838", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r839", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r840", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r841", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r842", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r843", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r844", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r845", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r846", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r847", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r848", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r849", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r850", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r851", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r852", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r853", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r854", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r855", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r856", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r857", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r858", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r859", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r860", CubeListBuilder.create()
            .texOffs(300, 111).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(0.27F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r861", CubeListBuilder.create()
            .texOffs(300, 111).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-0.27F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r862", CubeListBuilder.create()
            .texOffs(300, 111).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-4.3F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r863", CubeListBuilder.create()
            .texOffs(63, 114).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(4.3F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r864", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.72F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r865", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.72F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r866", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.72F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r867", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.72F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r868", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.72F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r869", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.72F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r870", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.72F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r871", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.72F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r872", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.72F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r873", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.72F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r874", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.72F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r875", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.72F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r876", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.72F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r877", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.72F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r878", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.72F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r879", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.72F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r880", CubeListBuilder.create()
            .texOffs(467, 180).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(-2.1F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r881", CubeListBuilder.create()
            .texOffs(333, 181).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(-1.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r882", CubeListBuilder.create()
            .texOffs(215, 264).addBox(-0.868F, -0.868F, -2.38F, 1.736F, 1.736F, 0.48F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r883", CubeListBuilder.create()
            .texOffs(466, 266).addBox(-0.38F, -0.6076F, -0.6076F, 0.4F, 1.2152F, 1.2152F, NEDU), PartPose.offsetAndRotation(-2.38F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r884", CubeListBuilder.create()
            .texOffs(5, 289).addBox(2.05F, -1.6955F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(5, 289).addBox(2.05F, -0.8499F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(5, 289).addBox(2.05F, 0.3459F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(5, 289).addBox(2.05F, 1.1915F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(5, 289).addBox(2.05F, 1.1915F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(5, 289).addBox(2.05F, 0.3459F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(5, 289).addBox(2.05F, -0.8499F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(5, 289).addBox(2.05F, -1.6955F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
    }

    private static void wheelRl2(PartDefinition root) {
        PartDefinition wheel_rl2 = root.addOrReplaceChild("wheel_rl2", CubeListBuilder.create()
            .texOffs(5, 289).addBox(2.05F, -1.6955F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(5, 289).addBox(2.05F, -0.8499F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(5, 289).addBox(2.05F, 0.3459F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(5, 289).addBox(2.05F, 1.1915F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(5, 289).addBox(2.05F, 1.1915F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(5, 289).addBox(2.05F, 0.3459F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(5, 289).addBox(2.05F, -0.8499F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(5, 289).addBox(2.05F, -1.6955F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offset(13.3F, 17.0F, 41.0F));
        wheel_rl2.addOrReplaceChild("r885", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r886", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r887", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r888", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r889", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r890", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r891", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r892", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r893", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r894", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r895", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r896", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r897", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r898", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r899", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r900", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r901", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r902", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r903", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r904", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r905", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r906", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r907", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r908", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r909", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r910", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r911", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r912", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r913", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r914", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r915", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r916", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r917", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r918", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r919", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r920", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r921", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r922", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r923", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r924", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r925", CubeListBuilder.create()
            .texOffs(300, 111).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-0.27F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl2.addOrReplaceChild("r926", CubeListBuilder.create()
            .texOffs(300, 111).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(0.27F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl2.addOrReplaceChild("r927", CubeListBuilder.create()
            .texOffs(300, 111).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(4.3F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl2.addOrReplaceChild("r928", CubeListBuilder.create()
            .texOffs(63, 114).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-4.3F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl2.addOrReplaceChild("r929", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.72F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r930", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.72F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r931", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.72F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r932", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.72F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r933", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.72F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r934", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.72F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r935", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.72F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r936", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.72F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r937", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.72F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r938", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.72F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r939", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.72F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r940", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.72F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r941", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.72F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r942", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.72F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r943", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.72F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r944", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.72F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r945", CubeListBuilder.create()
            .texOffs(467, 180).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(2.1F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl2.addOrReplaceChild("r946", CubeListBuilder.create()
            .texOffs(333, 181).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(1.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl2.addOrReplaceChild("r947", CubeListBuilder.create()
            .texOffs(215, 264).addBox(40.132F, -7.868F, -15.68F, 1.736F, 1.736F, 0.48F, NWEDU), PartPose.offsetAndRotation(-13.3F, 7.0F, -41.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl2.addOrReplaceChild("r948", CubeListBuilder.create()
            .texOffs(466, 266).addBox(-0.38F, -0.6076F, -0.6076F, 0.4F, 1.2152F, 1.2152F, NEDU), PartPose.offsetAndRotation(2.38F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelRr2(PartDefinition root) {
        PartDefinition wheel_rr2 = root.addOrReplaceChild("wheel_rr2", CubeListBuilder.create(), PartPose.offset(-13.3F, 17.0F, 41.0F));
        wheel_rr2.addOrReplaceChild("r949", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r950", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r951", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r952", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r953", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r954", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r955", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r956", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r957", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r958", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r959", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r960", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r961", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r962", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r963", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r964", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r965", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r966", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r967", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r968", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.275F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r969", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r970", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r971", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r972", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r973", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r974", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r975", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r976", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r977", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r978", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r979", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r980", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r981", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r982", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r983", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r984", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r985", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r986", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r987", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r988", CubeListBuilder.create()
            .texOffs(190, 227).addBox(-1.1087F, -1.725F, -7.0F, 2.2174F, 3.45F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.275F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r989", CubeListBuilder.create()
            .texOffs(300, 111).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(0.27F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr2.addOrReplaceChild("r990", CubeListBuilder.create()
            .texOffs(300, 111).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-0.27F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr2.addOrReplaceChild("r991", CubeListBuilder.create()
            .texOffs(300, 111).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-4.3F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr2.addOrReplaceChild("r992", CubeListBuilder.create()
            .texOffs(63, 114).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(4.3F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr2.addOrReplaceChild("r993", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.72F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r994", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.72F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r995", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.72F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r996", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.72F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r997", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.72F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r998", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.72F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r999", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.72F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r1000", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.72F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r1001", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.72F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r1002", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.72F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r1003", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.72F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r1004", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.72F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r1005", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.72F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r1006", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.72F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r1007", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.72F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r1008", CubeListBuilder.create()
            .texOffs(431, 251).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.72F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r1009", CubeListBuilder.create()
            .texOffs(467, 180).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(-2.1F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr2.addOrReplaceChild("r1010", CubeListBuilder.create()
            .texOffs(333, 181).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(-1.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr2.addOrReplaceChild("r1011", CubeListBuilder.create()
            .texOffs(215, 264).addBox(-0.868F, -0.868F, -2.38F, 1.736F, 1.736F, 0.48F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr2.addOrReplaceChild("r1012", CubeListBuilder.create()
            .texOffs(466, 266).addBox(-0.38F, -0.6076F, -0.6076F, 0.4F, 1.2152F, 1.2152F, NEDU), PartPose.offsetAndRotation(-2.38F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
        wheel_rr2.addOrReplaceChild("r1013", CubeListBuilder.create()
            .texOffs(5, 289).addBox(2.05F, -1.6955F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(5, 289).addBox(2.05F, -0.8499F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(5, 289).addBox(2.05F, 0.3459F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(5, 289).addBox(2.05F, 1.1915F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(5, 289).addBox(2.05F, 1.1915F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(5, 289).addBox(2.05F, 0.3459F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(5, 289).addBox(2.05F, -0.8499F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(5, 289).addBox(2.05F, -1.6955F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
    }

    private static void ladder(PartDefinition root) {
        PartDefinition ladder = root.addOrReplaceChild("ladder", CubeListBuilder.create(), PartPose.offset(0.0F, -21.0F, 55.0F));
        ladder.addOrReplaceChild("r1014", CubeListBuilder.create()
            .texOffs(0, 267).addBox(-28.0F, -0.75F, 0.0F, 56.0F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(7.3F, -1.25F, -28.0F, 0.0F, -1.5708F, 0.0F));
        ladder.addOrReplaceChild("r1015", CubeListBuilder.create()
            .texOffs(112, 267).addBox(-28.0F, -0.75F, 0.0F, 56.0F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-7.3F, -1.25F, -28.0F, 0.0F, 1.5708F, 0.0F));
        PartDefinition ladder_detail = ladder.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(239, 275).addBox(-6.6F, -0.9F, -54.4F, 13.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(267, 275).addBox(-6.6F, -0.9F, -50.4F, 13.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(295, 275).addBox(-6.6F, -0.9F, -46.4F, 13.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(323, 275).addBox(-6.6F, -0.9F, -42.4F, 13.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(351, 275).addBox(-6.6F, -0.9F, -38.4F, 13.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(379, 276).addBox(-6.6F, -0.9F, -34.4F, 13.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(407, 276).addBox(-6.6F, -0.9F, -30.4F, 13.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(435, 276).addBox(-6.6F, -0.9F, -26.4F, 13.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(463, 276).addBox(-6.6F, -0.9F, -22.4F, 13.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(0, 277).addBox(-6.6F, -0.9F, -18.4F, 13.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(28, 277).addBox(-6.6F, -0.9F, -14.4F, 13.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(56, 277).addBox(-6.6F, -0.9F, -10.4F, 13.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(84, 277).addBox(-6.6F, -0.9F, -6.4F, 13.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(112, 277).addBox(-6.6F, -0.9F, -2.4F, 13.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(436, 251).addBox(6.5F, -2.5F, -56.4F, 1.2F, 2.5F, 1.0F, CubeDeformation.NONE)
            .texOffs(441, 251).addBox(-7.7F, -2.5F, -56.4F, 1.2F, 2.5F, 1.0F, CubeDeformation.NONE), PartPose.ZERO);
        ladder_detail.addOrReplaceChild("r1016", CubeListBuilder.create()
            .texOffs(491, 0).addBox(6.6F, -17.75F, -45.6F, 1.0F, 18.75F, 0.6F, NSWE)
            .texOffs(495, 0).addBox(6.6F, -36.25F, -45.6F, 1.0F, 18.5F, 0.6F, NSWE)
            .texOffs(499, 0).addBox(6.6F, -55.0F, -45.6F, 1.0F, 18.75F, 0.6F, NSWED)
            .texOffs(503, 0).addBox(6.6F, -17.75F, -47.5F, 1.0F, 18.75F, 0.6F, NSWE)
            .texOffs(507, 0).addBox(6.6F, -36.25F, -47.5F, 1.0F, 18.5F, 0.6F, NSWE)
            .texOffs(491, 20).addBox(6.6F, -55.0F, -47.5F, 1.0F, 18.75F, 0.6F, NSWED)
            .texOffs(495, 20).addBox(-7.6F, -17.75F, -45.6F, 1.0F, 18.75F, 0.6F, NSWE)
            .texOffs(499, 20).addBox(-7.6F, -36.25F, -45.6F, 1.0F, 18.5F, 0.6F, NSWE)
            .texOffs(503, 20).addBox(-7.6F, -55.0F, -45.6F, 1.0F, 18.75F, 0.6F, NSWED)
            .texOffs(507, 20).addBox(-7.6F, -17.75F, -47.5F, 1.0F, 18.75F, 0.6F, NSWE)
            .texOffs(81, 29).addBox(-7.6F, -36.25F, -47.5F, 1.0F, 18.5F, 0.6F, NSWE)
            .texOffs(85, 29).addBox(-7.6F, -55.0F, -47.5F, 1.0F, 18.75F, 0.6F, NSWED), PartPose.offsetAndRotation(0.0F, 45.0F, -55.0F, -1.5708F, 0.0F, 0.0F));
        PartDefinition ladder_fly1 = ladder.addOrReplaceChild("ladder_fly1", CubeListBuilder.create(), PartPose.offset(0.0F, -2.5F, 0.0F));
        PartDefinition ladder_fly1_detail = ladder_fly1.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(225, 279).addBox(-5.7F, -0.9F, -52.4F, 11.4F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(250, 279).addBox(-5.7F, -0.9F, -48.4F, 11.4F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(275, 279).addBox(-5.7F, -0.9F, -44.4F, 11.4F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(300, 279).addBox(-5.7F, -0.9F, -40.4F, 11.4F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(325, 279).addBox(-5.7F, -0.9F, -36.4F, 11.4F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(350, 280).addBox(-5.7F, -0.9F, -32.4F, 11.4F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(375, 280).addBox(-5.7F, -0.9F, -28.4F, 11.4F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(400, 280).addBox(-5.7F, -0.9F, -24.4F, 11.4F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(425, 280).addBox(-5.7F, -0.9F, -20.4F, 11.4F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(450, 280).addBox(-5.7F, -0.9F, -16.4F, 11.4F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(475, 280).addBox(-5.7F, -0.9F, -12.4F, 11.4F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(0, 281).addBox(-5.7F, -0.9F, -8.4F, 11.4F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(25, 281).addBox(-5.7F, -0.9F, -4.4F, 11.4F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(230, 264).addBox(5.55F, -2.0F, -54.4F, 1.2F, 2.0F, 1.0F, CubeDeformation.NONE)
            .texOffs(235, 264).addBox(-6.75F, -2.0F, -54.4F, 1.2F, 2.0F, 1.0F, CubeDeformation.NONE), PartPose.ZERO);
        ladder_fly1_detail.addOrReplaceChild("r1017", CubeListBuilder.create()
            .texOffs(53, 52).addBox(5.7F, -18.25F, -48.1F, 0.9F, 17.25F, 0.6F, NSWE)
            .texOffs(9, 33).addBox(5.7F, -35.75F, -48.1F, 0.9F, 17.5F, 0.6F, NSWE)
            .texOffs(431, 59).addBox(5.7F, -53.0F, -48.1F, 0.9F, 17.25F, 0.6F, NSWED)
            .texOffs(434, 59).addBox(5.7F, -18.25F, -49.5F, 0.9F, 17.25F, 0.6F, NSWE)
            .texOffs(12, 33).addBox(5.7F, -35.75F, -49.5F, 0.9F, 17.5F, 0.6F, NSWE)
            .texOffs(437, 59).addBox(5.7F, -53.0F, -49.5F, 0.9F, 17.25F, 0.6F, NSWED)
            .texOffs(440, 59).addBox(-6.6F, -18.25F, -48.1F, 0.9F, 17.25F, 0.6F, NSWE)
            .texOffs(15, 33).addBox(-6.6F, -35.75F, -48.1F, 0.9F, 17.5F, 0.6F, NSWE)
            .texOffs(443, 59).addBox(-6.6F, -53.0F, -48.1F, 0.9F, 17.25F, 0.6F, NSWED)
            .texOffs(446, 59).addBox(-6.6F, -18.25F, -49.5F, 0.9F, 17.25F, 0.6F, NSWE)
            .texOffs(18, 33).addBox(-6.6F, -35.75F, -49.5F, 0.9F, 17.5F, 0.6F, NSWE)
            .texOffs(449, 59).addBox(-6.6F, -53.0F, -49.5F, 0.9F, 17.25F, 0.6F, NSWED), PartPose.offsetAndRotation(0.0F, 47.5F, -55.0F, -1.5708F, 0.0F, 0.0F));
        ladder_fly1_detail.addOrReplaceChild("r1018", CubeListBuilder.create()
            .texOffs(23, 289).addBox(-26.0F, -0.5F, 0.0F, 52.0F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(6.35F, -1.0F, -28.0F, 0.0F, -1.5708F, 0.0F));
        ladder_fly1_detail.addOrReplaceChild("r1019", CubeListBuilder.create()
            .texOffs(127, 289).addBox(-26.0F, -0.5F, 0.0F, 52.0F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(-6.35F, -1.0F, -28.0F, 0.0F, 1.5708F, 0.0F));
        PartDefinition ladder_fly2 = ladder.addOrReplaceChild("ladder_fly2", CubeListBuilder.create(), PartPose.offset(0.0F, -4.5F, 0.0F));
        PartDefinition ladder_fly2_detail = ladder_fly2.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(50, 281).addBox(-5.1F, -0.9F, -53.4F, 10.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(72, 281).addBox(-5.1F, -0.9F, -49.4F, 10.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(94, 281).addBox(-5.1F, -0.9F, -45.4F, 10.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(116, 281).addBox(-5.1F, -0.9F, -41.4F, 10.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(138, 281).addBox(-5.1F, -0.9F, -37.4F, 10.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(160, 281).addBox(-5.1F, -0.9F, -33.4F, 10.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(182, 281).addBox(-5.1F, -0.9F, -29.4F, 10.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(204, 281).addBox(-5.1F, -0.9F, -25.4F, 10.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(226, 281).addBox(-5.1F, -0.9F, -21.4F, 10.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(248, 281).addBox(-5.1F, -0.9F, -17.4F, 10.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(270, 281).addBox(-5.1F, -0.9F, -13.4F, 10.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(292, 281).addBox(-5.1F, -0.9F, -9.4F, 10.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(314, 281).addBox(-5.1F, -0.9F, -5.4F, 10.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(240, 264).addBox(4.9F, -2.0F, -55.4F, 1.2F, 2.0F, 1.0F, CubeDeformation.NONE)
            .texOffs(245, 264).addBox(-6.1F, -2.0F, -55.4F, 1.2F, 2.0F, 1.0F, CubeDeformation.NONE), PartPose.ZERO);
        ladder_fly2_detail.addOrReplaceChild("r1020", CubeListBuilder.create()
            .texOffs(452, 59).addBox(5.1F, -17.25F, -50.1F, 0.8F, 17.25F, 0.6F, NSWE)
            .texOffs(21, 33).addBox(5.1F, -34.75F, -50.1F, 0.8F, 17.5F, 0.6F, NSWE)
            .texOffs(455, 59).addBox(5.1F, -52.0F, -50.1F, 0.8F, 17.25F, 0.6F, NSWED)
            .texOffs(458, 59).addBox(5.1F, -17.25F, -51.5F, 0.8F, 17.25F, 0.6F, NSWE)
            .texOffs(24, 33).addBox(5.1F, -34.75F, -51.5F, 0.8F, 17.5F, 0.6F, NSWE)
            .texOffs(461, 59).addBox(5.1F, -52.0F, -51.5F, 0.8F, 17.25F, 0.6F, NSWED)
            .texOffs(464, 59).addBox(-5.9F, -17.25F, -50.1F, 0.8F, 17.25F, 0.6F, NSWE)
            .texOffs(27, 33).addBox(-5.9F, -34.75F, -50.1F, 0.8F, 17.5F, 0.6F, NSWE)
            .texOffs(467, 59).addBox(-5.9F, -52.0F, -50.1F, 0.8F, 17.25F, 0.6F, NSWED)
            .texOffs(470, 59).addBox(-5.9F, -17.25F, -51.5F, 0.8F, 17.25F, 0.6F, NSWE)
            .texOffs(30, 33).addBox(-5.9F, -34.75F, -51.5F, 0.8F, 17.5F, 0.6F, NSWE)
            .texOffs(473, 59).addBox(-5.9F, -52.0F, -51.5F, 0.8F, 17.25F, 0.6F, NSWED), PartPose.offsetAndRotation(0.0F, 49.5F, -55.0F, -1.5708F, 0.0F, 0.0F));
        ladder_fly2_detail.addOrReplaceChild("r1021", CubeListBuilder.create()
            .texOffs(23, 290).addBox(-26.0F, -0.5F, 0.0F, 52.0F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(5.7F, -1.0F, -29.0F, 0.0F, -1.5708F, 0.0F));
        ladder_fly2_detail.addOrReplaceChild("r1022", CubeListBuilder.create()
            .texOffs(127, 290).addBox(-26.0F, -0.5F, 0.0F, 52.0F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(-5.7F, -1.0F, -29.0F, 0.0F, 1.5708F, 0.0F));
        PartDefinition ladder_fly3 = ladder.addOrReplaceChild("ladder_fly3", CubeListBuilder.create(), PartPose.offset(0.0F, -6.5F, 0.0F));
        PartDefinition ladder_fly3_detail = ladder_fly3.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(378, 282).addBox(-4.6F, -0.9F, -54.4F, 9.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(398, 282).addBox(-4.6F, -0.9F, -50.4F, 9.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(418, 282).addBox(-4.6F, -0.9F, -46.4F, 9.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(438, 282).addBox(-4.6F, -0.9F, -42.4F, 9.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(458, 282).addBox(-4.6F, -0.9F, -38.4F, 9.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(478, 282).addBox(-4.6F, -0.9F, -34.4F, 9.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(0, 283).addBox(-4.6F, -0.9F, -30.4F, 9.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(20, 283).addBox(-4.6F, -0.9F, -26.4F, 9.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(40, 283).addBox(-4.6F, -0.9F, -22.4F, 9.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(60, 283).addBox(-4.6F, -0.9F, -18.4F, 9.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(80, 283).addBox(-4.6F, -0.9F, -14.4F, 9.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(100, 283).addBox(-4.6F, -0.9F, -10.4F, 9.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(120, 283).addBox(-4.6F, -0.9F, -6.4F, 9.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(250, 264).addBox(4.35F, -2.0F, -56.4F, 1.2F, 2.0F, 1.0F, CubeDeformation.NONE)
            .texOffs(255, 264).addBox(-5.55F, -2.0F, -56.4F, 1.2F, 2.0F, 1.0F, CubeDeformation.NONE), PartPose.ZERO);
        ladder_fly3_detail.addOrReplaceChild("r1023", CubeListBuilder.create()
            .texOffs(476, 59).addBox(4.6F, -16.25F, -52.1F, 0.7F, 17.25F, 0.6F, NSWE)
            .texOffs(33, 33).addBox(4.6F, -33.75F, -52.1F, 0.7F, 17.5F, 0.6F, NSWE)
            .texOffs(479, 59).addBox(4.6F, -51.0F, -52.1F, 0.7F, 17.25F, 0.6F, NSWED)
            .texOffs(482, 59).addBox(4.6F, -16.25F, -53.5F, 0.7F, 17.25F, 0.6F, NSWE)
            .texOffs(36, 33).addBox(4.6F, -33.75F, -53.5F, 0.7F, 17.5F, 0.6F, NSWE)
            .texOffs(485, 59).addBox(4.6F, -51.0F, -53.5F, 0.7F, 17.25F, 0.6F, NSWED)
            .texOffs(488, 59).addBox(-5.3F, -16.25F, -52.1F, 0.7F, 17.25F, 0.6F, NSWE)
            .texOffs(39, 33).addBox(-5.3F, -33.75F, -52.1F, 0.7F, 17.5F, 0.6F, NSWE)
            .texOffs(491, 59).addBox(-5.3F, -51.0F, -52.1F, 0.7F, 17.25F, 0.6F, NSWED)
            .texOffs(494, 59).addBox(-5.3F, -16.25F, -53.5F, 0.7F, 17.25F, 0.6F, NSWE)
            .texOffs(42, 33).addBox(-5.3F, -33.75F, -53.5F, 0.7F, 17.5F, 0.6F, NSWE)
            .texOffs(497, 59).addBox(-5.3F, -51.0F, -53.5F, 0.7F, 17.25F, 0.6F, NSWED), PartPose.offsetAndRotation(0.0F, 51.5F, -55.0F, -1.5708F, 0.0F, 0.0F));
        ladder_fly3_detail.addOrReplaceChild("r1024", CubeListBuilder.create()
            .texOffs(231, 290).addBox(-26.0F, -0.5F, 0.0F, 52.0F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(5.15F, -1.0F, -30.0F, 0.0F, -1.5708F, 0.0F));
        ladder_fly3_detail.addOrReplaceChild("r1025", CubeListBuilder.create()
            .texOffs(335, 290).addBox(-26.0F, -0.5F, 0.0F, 52.0F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(-5.15F, -1.0F, -30.0F, 0.0F, 1.5708F, 0.0F));
        PartDefinition ladder_fly4 = ladder.addOrReplaceChild("ladder_fly4", CubeListBuilder.create()
            .texOffs(114, 258).addBox(-3.6F, -1.3F, -58.2F, 7.2F, 1.4F, 1.6F, CubeDeformation.NONE), PartPose.offset(0.0F, -8.5F, 0.0F));
        ladder_fly4.addOrReplaceChild("r1026", CubeListBuilder.create()
            .texOffs(197, 227).addBox(-1.0F, 1.8F, -56.0F, 2.0F, 3.0F, 1.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 53.5F, -55.0F, -1.5708F, 0.0F, 0.0F));
        PartDefinition ladder_fly4_detail = ladder_fly4.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(140, 283).addBox(-4.1F, -0.9F, -55.4F, 8.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(158, 283).addBox(-4.1F, -0.9F, -51.4F, 8.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(176, 283).addBox(-4.1F, -0.9F, -47.4F, 8.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(194, 283).addBox(-4.1F, -0.9F, -43.4F, 8.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(212, 283).addBox(-4.1F, -0.9F, -39.4F, 8.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(230, 283).addBox(-4.1F, -0.9F, -35.4F, 8.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(248, 283).addBox(-4.1F, -0.9F, -31.4F, 8.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(266, 283).addBox(-4.1F, -0.9F, -27.4F, 8.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(284, 283).addBox(-4.1F, -0.9F, -23.4F, 8.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(302, 283).addBox(-4.1F, -0.9F, -19.4F, 8.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(320, 284).addBox(-4.1F, -0.9F, -15.4F, 8.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(338, 284).addBox(-4.1F, -0.9F, -11.4F, 8.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(356, 284).addBox(-4.1F, -0.9F, -7.4F, 8.2F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(260, 264).addBox(3.85F, -2.0F, -57.4F, 1.2F, 2.0F, 1.0F, CubeDeformation.NONE)
            .texOffs(265, 264).addBox(-5.05F, -2.0F, -57.4F, 1.2F, 2.0F, 1.0F, CubeDeformation.NONE), PartPose.ZERO);
        ladder_fly4_detail.addOrReplaceChild("r1027", CubeListBuilder.create()
            .texOffs(500, 59).addBox(4.1F, -15.25F, -54.1F, 0.7F, 17.25F, 0.6F, NSWE)
            .texOffs(45, 33).addBox(4.1F, -32.75F, -54.1F, 0.7F, 17.5F, 0.6F, NSWE)
            .texOffs(503, 59).addBox(4.1F, -50.0F, -54.1F, 0.7F, 17.25F, 0.6F, NSWED)
            .texOffs(506, 59).addBox(4.1F, -15.25F, -55.5F, 0.7F, 17.25F, 0.6F, NSWE)
            .texOffs(48, 33).addBox(4.1F, -32.75F, -55.5F, 0.7F, 17.5F, 0.6F, NSWE)
            .texOffs(509, 59).addBox(4.1F, -50.0F, -55.5F, 0.7F, 17.25F, 0.6F, NSWED)
            .texOffs(310, 63).addBox(-4.8F, -15.25F, -54.1F, 0.7F, 17.25F, 0.6F, NSWE)
            .texOffs(51, 33).addBox(-4.8F, -32.75F, -54.1F, 0.7F, 17.5F, 0.6F, NSWE)
            .texOffs(313, 63).addBox(-4.8F, -50.0F, -54.1F, 0.7F, 17.25F, 0.6F, NSWED)
            .texOffs(316, 63).addBox(-4.8F, -15.25F, -55.5F, 0.7F, 17.25F, 0.6F, NSWE)
            .texOffs(54, 33).addBox(-4.8F, -32.75F, -55.5F, 0.7F, 17.5F, 0.6F, NSWE)
            .texOffs(319, 63).addBox(-4.8F, -50.0F, -55.5F, 0.7F, 17.25F, 0.6F, NSWED), PartPose.offsetAndRotation(0.0F, 53.5F, -55.0F, -1.5708F, 0.0F, 0.0F));
        ladder_fly4_detail.addOrReplaceChild("r1028", CubeListBuilder.create()
            .texOffs(0, 291).addBox(-26.0F, -0.5F, 0.0F, 52.0F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(4.65F, -1.0F, -31.0F, 0.0F, -1.5708F, 0.0F));
        ladder_fly4_detail.addOrReplaceChild("r1029", CubeListBuilder.create()
            .texOffs(104, 291).addBox(-26.0F, -0.5F, 0.0F, 52.0F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(-4.65F, -1.0F, -31.0F, 0.0F, 1.5708F, 0.0F));
    }
}
