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
 * Wheel Loader: the same model as {@code blockbench/wheel_loader.bbmodel}. Both are written, with the texture
 * {@code textures/entity/car/wheel_loader.png}, by {@code tools/models/build.py wheel_loader}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link CarModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class WheelLoaderModel {
    private static final Set<Direction> D = EnumSet.of(Direction.DOWN);
    private static final Set<Direction> EU = EnumSet.of(Direction.EAST, Direction.UP);
    private static final Set<Direction> N = EnumSet.of(Direction.NORTH);
    private static final Set<Direction> NEDU = EnumSet.of(Direction.NORTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NS = EnumSet.of(Direction.NORTH, Direction.SOUTH);
    private static final Set<Direction> NSDU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NSED = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NSEDU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NSEU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.UP);
    private static final Set<Direction> NSWD = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.DOWN);
    private static final Set<Direction> NSWDU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NSWE = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> NSWED = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NSWEU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> NSWU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.UP);
    private static final Set<Direction> NWDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWED = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NWEDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SEDU = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWEDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);

    private WheelLoaderModel() {
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        body(root);
        trim(root);
        trim2(root);
        lights(root);
        signalL(root);
        signalR(root);
        beaconA(root);
        beaconB(root);
        front(root);
        frontPaint(root);
        arms(root);
        armsPaint(root);
        bucket(root);
        bucketPaint(root);
        cylA(root);
        rodA(root);
        cylB(root);
        rodB(root);
        wheelFl(root);
        wheelFr(root);
        wheelRl(root);
        wheelRr(root);
        return LayerDefinition.create(mesh, 512, 256);
    }

    private static void body(PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(353, 80).addBox(-12.2F, -19.0F, 38.6F, 24.4F, 9.0F, 0.0F, N), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(396, 207).addBox(-4.0F, -0.8602F, 0.0F, 8.0F, 1.7205F, 0.0F, N), PartPose.offsetAndRotation(-12.7F, -20.7F, 18.0F, 0.6202F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(412, 207).addBox(-4.0F, -0.8602F, 0.0F, 8.0F, 1.7205F, 0.0F, N), PartPose.offsetAndRotation(12.7F, -20.7F, 18.0F, 0.6202F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(173, 98).addBox(-8.125F, -4.0F, 0.0F, 16.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-13.2F, -29.275F, 18.0F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(57, 99).addBox(-8.125F, -4.0F, 0.0F, 16.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(13.2F, -29.275F, 18.0F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(179, 164).addBox(-4.1014F, -1.6974F, 0.0F, 8.2027F, 3.3948F, 0.0F, N), PartPose.offsetAndRotation(-12.4F, -38.65F, 18.0F, -2.0616F, 1.5084F, -1.5708F));
        body.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(196, 164).addBox(-4.1014F, -1.6974F, 0.0F, 8.2027F, 3.3948F, 0.0F, N), PartPose.offsetAndRotation(12.4F, -38.65F, 18.0F, -2.0616F, -1.5084F, 1.5708F));
        body.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(213, 164).addBox(-4.0577F, -1.6993F, 0.0F, 8.1154F, 3.3985F, 0.0F, N), PartPose.offsetAndRotation(-10.1F, -40.95F, 18.0F, -2.6524F, 1.5084F, -1.5708F));
        body.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(230, 164).addBox(-4.0577F, -1.6993F, 0.0F, 8.1154F, 3.3985F, 0.0F, N), PartPose.offsetAndRotation(10.1F, -40.95F, 18.0F, -2.6524F, -1.5084F, 1.5708F));
        body.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(432, 86).addBox(-4.3279F, -4.0078F, 0.0F, 8.6557F, 8.0155F, 0.0F, N), PartPose.offsetAndRotation(-4.3F, -42.05F, 18.0F, -1.6331F, 0.0F, -0.0697F));
        body.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(450, 86).addBox(-4.3279F, -4.0078F, 0.0F, 8.6557F, 8.0155F, 0.0F, N), PartPose.offsetAndRotation(4.3F, -42.05F, 18.0F, -1.6331F, 0.0F, 0.0697F));
        body.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(428, 207).addBox(-4.0F, -0.8602F, 0.0F, 8.0F, 1.7205F, 0.0F, N), PartPose.offsetAndRotation(-12.7F, -20.7F, 26.0F, 0.6202F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(444, 207).addBox(-4.0F, -0.8602F, 0.0F, 8.0F, 1.7205F, 0.0F, N), PartPose.offsetAndRotation(12.7F, -20.7F, 26.0F, 0.6202F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(304, 99).addBox(-7.875F, -4.0F, 0.0F, 15.5F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-13.2F, -29.025F, 26.0F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(89, 100).addBox(-7.875F, -4.0F, 0.0F, 15.5F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(13.2F, -29.025F, 26.0F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(247, 164).addBox(-4.1014F, -1.6974F, 0.0F, 8.2027F, 3.3948F, 0.0F, N), PartPose.offsetAndRotation(-12.4F, -38.15F, 26.0F, -2.0616F, 1.5084F, -1.5708F));
        body.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(264, 164).addBox(-4.1014F, -1.6974F, 0.0F, 8.2027F, 3.3948F, 0.0F, N), PartPose.offsetAndRotation(12.4F, -38.15F, 26.0F, -2.0616F, -1.5084F, 1.5708F));
        body.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(281, 164).addBox(-4.0577F, -1.6993F, 0.0F, 8.1154F, 3.3985F, 0.0F, N), PartPose.offsetAndRotation(-10.1F, -40.45F, 26.0F, -2.6524F, 1.5084F, -1.5708F));
        body.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(298, 164).addBox(-4.0577F, -1.6993F, 0.0F, 8.1154F, 3.3985F, 0.0F, N), PartPose.offsetAndRotation(10.1F, -40.45F, 26.0F, -2.6524F, -1.5084F, 1.5708F));
        body.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(0, 88).addBox(-4.3279F, -4.0078F, 0.0F, 8.6557F, 8.0155F, 0.0F, N), PartPose.offsetAndRotation(-4.3F, -41.55F, 26.0F, -1.6331F, 0.0F, -0.0697F));
        body.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(18, 88).addBox(-4.3279F, -4.0078F, 0.0F, 8.6557F, 8.0155F, 0.0F, N), PartPose.offsetAndRotation(4.3F, -41.55F, 26.0F, -1.6331F, 0.0F, 0.0697F));
        body.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(50, 207).addBox(-5.5272F, -0.8602F, 0.0F, 11.0544F, 1.7203F, 0.0F, N), PartPose.offsetAndRotation(-12.4F, -21.0F, 35.5F, 2.9769F, 1.4938F, 2.3562F));
        body.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(73, 207).addBox(-5.5272F, -0.8602F, 0.0F, 11.0544F, 1.7203F, 0.0F, N), PartPose.offsetAndRotation(12.4F, -21.0F, 35.5F, 2.9769F, -1.4938F, -2.3562F));
        body.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(124, 47).addBox(-7.9F, -5.5082F, 0.0F, 15.0F, 11.0164F, 0.0F, N), PartPose.offsetAndRotation(-12.9F, -28.5F, 35.5F, 1.6253F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(40, 55).addBox(-7.9F, -5.5082F, 0.0F, 15.0F, 11.0164F, 0.0F, N), PartPose.offsetAndRotation(12.9F, -28.5F, 35.5F, -1.6253F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(326, 160).addBox(-5.868F, -1.6814F, 0.0F, 11.7359F, 3.3627F, 0.0F, N), PartPose.offsetAndRotation(-12.1F, -36.8F, 35.5F, -2.3375F, 1.3664F, -1.837F));
        body.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(350, 160).addBox(-5.868F, -1.6814F, 0.0F, 11.7359F, 3.3627F, 0.0F, N), PartPose.offsetAndRotation(12.1F, -36.8F, 35.5F, -2.3375F, -1.3664F, 1.837F));
        body.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(470, 160).addBox(-5.6935F, -1.6983F, 0.0F, 11.387F, 3.3966F, 0.0F, N), PartPose.offsetAndRotation(-9.8F, -39.1F, 35.5F, -2.9224F, 1.3664F, -1.837F));
        body.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(0, 161).addBox(-5.6935F, -1.6983F, 0.0F, 11.387F, 3.3966F, 0.0F, N), PartPose.offsetAndRotation(9.8F, -39.1F, 35.5F, -2.9224F, -1.3664F, 1.837F));
        body.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(267, 82).addBox(-5.7798F, -4.1576F, 0.0F, 11.5437F, 8.6141F, 0.0F, N), PartPose.offsetAndRotation(-4.15F, -40.2F, 35.5F, -2.9496F, -1.3682F, 1.3028F));
        body.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(291, 82).addBox(-5.7638F, -4.1576F, 0.0F, 11.5437F, 8.6141F, 0.0F, N), PartPose.offsetAndRotation(4.15F, -40.2F, 35.5F, -2.9496F, 1.3682F, -1.3028F));
        body.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(299, 209).addBox(-1.5495F, -0.8596F, 0.0F, 3.0991F, 1.7192F, 0.0F, N), PartPose.offsetAndRotation(-11.5F, -21.8F, 42.3F, 3.0777F, 1.0298F, 2.4469F));
        body.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(306, 209).addBox(-1.5495F, -0.8596F, 0.0F, 3.0991F, 1.7192F, 0.0F, N), PartPose.offsetAndRotation(11.5F, -21.8F, 42.3F, 3.0777F, -1.0298F, -2.4469F));
        body.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(372, 191).addBox(-6.25F, -1.4318F, 0.0F, 12.2F, 2.8636F, 0.0F, N), PartPose.offsetAndRotation(-12.0F, -27.95F, 42.3F, 2.0032F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(397, 191).addBox(-6.25F, -1.4318F, 0.0F, 12.2F, 2.8636F, 0.0F, N), PartPose.offsetAndRotation(12.0F, -27.95F, 42.3F, -2.0032F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(198, 172).addBox(-2.0791F, -1.6423F, 0.0F, 4.1582F, 3.2847F, 0.0F, N), PartPose.offsetAndRotation(-11.2F, -34.9F, 42.3F, -2.7867F, 0.9151F, -2.2143F));
        body.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(207, 172).addBox(-2.0791F, -1.6423F, 0.0F, 4.1582F, 3.2847F, 0.0F, N), PartPose.offsetAndRotation(11.2F, -34.9F, 42.3F, -2.7867F, -0.9151F, 2.2143F));
        body.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(315, 172).addBox(-1.8529F, -1.633F, 0.0F, 3.7059F, 3.266F, 0.0F, N), PartPose.offsetAndRotation(-8.9F, -37.2F, 42.3F, 2.2208F, 0.0F, 2.6516F));
        body.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(323, 172).addBox(-1.8529F, -1.633F, 0.0F, 3.7059F, 3.266F, 0.0F, N), PartPose.offsetAndRotation(8.9F, -37.2F, 42.3F, 2.2208F, 0.0F, -2.6516F));
        body.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(315, 164).addBox(-3.7772F, -1.5783F, 0.0F, 8.0219F, 3.2158F, 0.0F, N), PartPose.offsetAndRotation(-3.7F, -38.225F, 42.3F, 2.172F, -0.0066F, 3.0763F));
        body.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(332, 164).addBox(-4.2447F, -1.5783F, 0.0F, 8.0219F, 3.2158F, 0.0F, N), PartPose.offsetAndRotation(3.7F, -38.225F, 42.3F, 2.172F, 0.0066F, -3.0763F));
        body.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(69, 71).addBox(-11.4F, -4.8F, 0.0F, 22.8F, 9.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -27.8F, 43.6F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(298, 191).addBox(-11.4F, -1.5F, 0.0F, 22.8F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -34.1F, 43.6F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(472, 201).addBox(-9.8F, -0.8F, 0.0F, 19.6F, 1.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -36.4F, 43.6F, -3.1416F, 0.0F, -3.1416F));
        body.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(300, 156).addBox(-12.2F, -1.5367F, 0.0F, 24.4F, 3.0735F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -20.2F, 39.56F, -0.6747F, 0.0F, 0.0F));
        body.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(493, 144).addBox(-4.5F, -1.6971F, 0.0F, 9.0F, 3.3941F, 0.0F, N), PartPose.offsetAndRotation(-13.4F, -14.5F, 39.8F, 0.7854F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(505, 164).addBox(-1.6971F, -1.812F, 0.0F, 3.3941F, 3.6239F, 0.0F, N), PartPose.offsetAndRotation(-12.44F, -20.2F, 40.76F, -0.847F, 0.7854F, 0.0F));
        body.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(493, 148).addBox(-4.5F, -2.0F, 0.0F, 9.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-14.6F, -14.5F, 43.0F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(331, 172).addBox(-2.0F, -1.5367F, 0.0F, 4.0F, 3.0735F, 0.0F, N), PartPose.offsetAndRotation(-13.64F, -20.2F, 43.0F, -0.6747F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(493, 152).addBox(-4.5F, -1.6971F, 0.0F, 9.0F, 3.3941F, 0.0F, N), PartPose.offsetAndRotation(-13.4F, -14.5F, 46.2F, 2.3562F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(505, 168).addBox(-1.6971F, -1.812F, 0.0F, 3.3941F, 3.6239F, 0.0F, N), PartPose.offsetAndRotation(-12.44F, -20.2F, 45.24F, 2.2946F, 0.7854F, -3.1416F));
        body.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(59, 81).addBox(-12.2F, -4.5F, 0.0F, 24.4F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -14.5F, 47.4F, -3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(349, 156).addBox(-12.2F, -1.5367F, 0.0F, 24.4F, 3.0735F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -20.2F, 46.44F, 2.4669F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(493, 156).addBox(-4.5F, -1.6971F, 0.0F, 9.0F, 3.3941F, 0.0F, N), PartPose.offsetAndRotation(13.4F, -14.5F, 46.2F, -2.3562F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(443, 172).addBox(-1.6971F, -1.812F, 0.0F, 3.3941F, 3.6239F, 0.0F, N), PartPose.offsetAndRotation(12.44F, -20.2F, 45.24F, 2.2946F, -0.7854F, 3.1416F));
        body.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(493, 160).addBox(-4.5F, -2.0F, 0.0F, 9.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(14.6F, -14.5F, 43.0F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(339, 172).addBox(-2.0F, -1.5367F, 0.0F, 4.0F, 3.0735F, 0.0F, N), PartPose.offsetAndRotation(13.64F, -20.2F, 43.0F, -0.6747F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(161, 164).addBox(-4.5F, -1.6971F, 0.0F, 9.0F, 3.3941F, 0.0F, N), PartPose.offsetAndRotation(13.4F, -14.5F, 39.8F, -0.7854F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(450, 172).addBox(-1.6971F, -1.812F, 0.0F, 3.3941F, 3.6239F, 0.0F, N), PartPose.offsetAndRotation(12.44F, -20.2F, 40.76F, -0.847F, -0.7854F, 0.0F));
        body.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(110, 121).addBox(-12.68F, -2.48F, 0.0F, 25.36F, 4.96F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -21.4F, 43.0F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(0, 79).addBox(-14.6F, -4.4F, 0.0F, 29.2F, 8.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -10.0F, 43.0F, 1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(501, 52).addBox(-2.0946F, -5.4F, -14.3F, 4.1893F, 10.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(18.6F, -12.0F, 26.0F, 0.0F, -0.4072F, -1.5708F));
        body.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(224, 58).addBox(-2.0946F, -5.4F, -14.3F, 4.1893F, 10.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(18.6F, -12.0F, 26.0F, 0.0F, -0.6981F, -1.5708F));
        body.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(435, 58).addBox(-2.0946F, -5.4F, -14.3F, 4.1893F, 10.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(18.6F, -12.0F, 26.0F, 0.0F, -0.989F, -1.5708F));
        body.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(95, 59).addBox(-2.0946F, -5.4F, -14.3F, 4.1893F, 10.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(18.6F, -12.0F, 26.0F, 0.0F, -1.2799F, -1.5708F));
        body.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(106, 59).addBox(-2.0946F, -5.4F, -14.3F, 4.1893F, 10.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(18.6F, -12.0F, 26.0F, -1.5708F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(117, 59).addBox(-2.0946F, -5.4F, -14.3F, 4.1893F, 10.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(18.6F, -12.0F, 26.0F, -3.1416F, -1.2799F, 1.5708F));
        body.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(128, 59).addBox(-2.0946F, -5.4F, -14.3F, 4.1893F, 10.8F, 0.85F, NSWU), PartPose.offsetAndRotation(18.6F, -12.0F, 26.0F, -3.1416F, -0.989F, 1.5708F));
        body.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(139, 59).addBox(-2.0946F, -5.4F, -14.3F, 4.1893F, 10.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(18.6F, -12.0F, 26.0F, -3.1416F, -0.6981F, 1.5708F));
        body.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(320, 59).addBox(-2.0946F, -5.4F, -14.3F, 4.1893F, 10.8F, 0.85F, CubeDeformation.NONE), PartPose.offsetAndRotation(18.6F, -12.0F, 26.0F, -3.1416F, -0.4072F, 1.5708F));
        body.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(331, 59).addBox(-2.0946F, -5.4F, -14.3F, 4.1893F, 10.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(-18.6F, -12.0F, 26.0F, 0.0F, -0.4072F, -1.5708F));
        body.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(342, 59).addBox(-2.0946F, -5.4F, -14.3F, 4.1893F, 10.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(-18.6F, -12.0F, 26.0F, 0.0F, -0.6981F, -1.5708F));
        body.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(150, 60).addBox(-2.0946F, -5.4F, -14.3F, 4.1893F, 10.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(-18.6F, -12.0F, 26.0F, 0.0F, -0.989F, -1.5708F));
        body.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(161, 60).addBox(-2.0946F, -5.4F, -14.3F, 4.1893F, 10.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(-18.6F, -12.0F, 26.0F, 0.0F, -1.2799F, -1.5708F));
        body.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(172, 60).addBox(-2.0946F, -5.4F, -14.3F, 4.1893F, 10.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(-18.6F, -12.0F, 26.0F, -1.5708F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(235, 60).addBox(-2.0946F, -5.4F, -14.3F, 4.1893F, 10.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(-18.6F, -12.0F, 26.0F, -3.1416F, -1.2799F, 1.5708F));
        body.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(246, 60).addBox(-2.0946F, -5.4F, -14.3F, 4.1893F, 10.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(-18.6F, -12.0F, 26.0F, -3.1416F, -0.989F, 1.5708F));
        body.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(257, 60).addBox(-2.0946F, -5.4F, -14.3F, 4.1893F, 10.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(-18.6F, -12.0F, 26.0F, -3.1416F, -0.6981F, 1.5708F));
        body.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(268, 60).addBox(-2.0946F, -5.4F, -14.3F, 4.1893F, 10.8F, 0.85F, CubeDeformation.NONE), PartPose.offsetAndRotation(-18.6F, -12.0F, 26.0F, -3.1416F, -0.4072F, 1.5708F));
        body.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(115, 72).addBox(-11.45F, -4.55F, 0.0F, 22.6F, 9.1F, 0.0F, N), PartPose.offsetAndRotation(11.8F, -28.55F, 4.45F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(231, 72).addBox(-11.15F, -4.55F, 0.0F, 22.6F, 9.1F, 0.0F, N), PartPose.offsetAndRotation(-11.8F, -28.55F, 4.45F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(183, 70).addBox(-11.8F, -4.5774F, 0.0F, 23.6F, 9.1548F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -28.55F, -7.1F, 0.1095F, 0.0F, 0.0F));
        body.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(353, 70).addBox(-11.8F, -4.55F, 0.0F, 23.6F, 9.1F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -28.55F, 15.6F, -3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(360, 46).addBox(-9.5624F, -5.16F, 0.0F, 23.4058F, 11.6F, 0.0F, N), PartPose.offsetAndRotation(11.6089F, -41.56F, -2.44F, 1.5708F, 0.0F, -1.5931F));
        body.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(407, 46).addBox(-13.8435F, -5.16F, 0.0F, 23.4058F, 11.6F, 0.0F, N), PartPose.offsetAndRotation(-11.6089F, -41.56F, -2.44F, 1.5708F, 0.0F, 1.5931F));
        body.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(77, 47).addBox(-13.8434F, -4.78F, 0.0F, 23.4058F, 11.6F, 0.0F, N), PartPose.offsetAndRotation(11.6089F, -41.56F, 10.82F, -1.5708F, 0.0F, 1.5485F));
        body.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(454, 52).addBox(-9.5624F, -4.78F, 0.0F, 23.4058F, 11.6F, 0.0F, N), PartPose.offsetAndRotation(-11.6089F, -41.56F, 10.82F, -1.5708F, 0.0F, -1.5485F));
        body.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(140, 203).addBox(-11.2641F, -0.75F, 0.0F, 22.5282F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(11.05F, -44.2F, -6.4F, 0.0F, 0.1067F, 1.5708F));
        body.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(186, 203).addBox(-11.2641F, -0.75F, 0.0F, 22.5282F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-11.05F, -44.2F, -6.4F, 0.0F, 0.1067F, 1.5708F));
        body.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(232, 203).addBox(-11.2028F, -0.75F, 0.0F, 22.4056F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(11.05F, -44.2F, 15.35F, -3.1416F, -0.0223F, 1.5708F));
        body.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(277, 203).addBox(-11.2028F, -0.75F, 0.0F, 22.4056F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-11.05F, -44.2F, 15.35F, -3.1416F, -0.0223F, 1.5708F));
        body.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(438, 191).addBox(-3.775F, -1.2728F, 0.0F, 7.55F, 2.5456F, 0.0F, N), PartPose.offsetAndRotation(-10.4F, -56.3F, 1.175F, -0.7854F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(454, 191).addBox(-3.775F, -1.2728F, 0.0F, 7.55F, 2.5456F, 0.0F, N), PartPose.offsetAndRotation(10.4F, -56.3F, 1.175F, -0.7854F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(17, 165).addBox(-3.775F, -1.5297F, 0.0F, 7.55F, 3.0594F, 0.0F, N), PartPose.offsetAndRotation(-8.0F, -57.5F, 1.175F, -1.3734F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(33, 165).addBox(-3.775F, -1.5297F, 0.0F, 7.55F, 3.0594F, 0.0F, N), PartPose.offsetAndRotation(8.0F, -57.5F, 1.175F, -1.7682F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(398, 98).addBox(-6.5F, -3.775F, 0.0F, 13.0F, 7.55F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -57.8F, 1.175F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(470, 191).addBox(-3.775F, -1.2728F, 0.0F, 7.55F, 2.5456F, 0.0F, N), PartPose.offsetAndRotation(-10.4F, -56.3F, 8.725F, -0.7854F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(486, 191).addBox(-3.775F, -1.2728F, 0.0F, 7.55F, 2.5456F, 0.0F, N), PartPose.offsetAndRotation(10.4F, -56.3F, 8.725F, -0.7854F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(49, 165).addBox(-3.775F, -1.5297F, 0.0F, 7.55F, 3.0594F, 0.0F, N), PartPose.offsetAndRotation(-8.0F, -57.5F, 8.725F, -1.3734F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(65, 165).addBox(-3.775F, -1.5297F, 0.0F, 7.55F, 3.0594F, 0.0F, N), PartPose.offsetAndRotation(8.0F, -57.5F, 8.725F, -1.7682F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(120, 100).addBox(-6.5F, -3.775F, 0.0F, 13.0F, 7.55F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -57.8F, 8.725F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(398, 156).addBox(-11.3F, -1.7692F, 0.0F, 22.6F, 3.5384F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -56.6F, -3.9F, -0.8254F, 0.0F, 0.0F));
        body.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(219, 209).addBox(-1.8322F, -0.6063F, 0.0F, 3.6387F, 1.8189F, 0.0F, N), PartPose.offsetAndRotation(10.7F, -56.0F, -3.4667F, 1.5708F, -0.796F, -2.3562F));
        body.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(150, 209).addBox(-2.8732F, -1.012F, 0.0F, 5.9632F, 1.5179F, 0.0F, N), PartPose.offsetAndRotation(9.1F, -56.8F, -3.4667F, -1.0118F, 0.4512F, 0.4636F));
        body.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(227, 209).addBox(-1.8065F, -0.6063F, 0.0F, 3.6387F, 1.8189F, 0.0F, N), PartPose.offsetAndRotation(-10.7F, -56.0F, -3.4667F, 1.5708F, 0.796F, 2.3562F));
        body.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(162, 209).addBox(-3.0901F, -1.012F, 0.0F, 5.9632F, 1.5179F, 0.0F, N), PartPose.offsetAndRotation(-9.1F, -56.8F, -3.4667F, -1.0118F, -0.4512F, -0.4636F));
        body.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(444, 156).addBox(-11.3F, -1.7692F, 0.0F, 22.6F, 3.5384F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -56.6F, 13.8F, 2.3162F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(235, 209).addBox(-1.8065F, -0.6063F, 0.0F, 3.6387F, 1.8189F, 0.0F, N), PartPose.offsetAndRotation(10.7F, -56.0F, 13.3667F, -1.5708F, -0.796F, 0.7854F));
        body.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(174, 209).addBox(-3.0901F, -1.012F, 0.0F, 5.9632F, 1.5179F, 0.0F, N), PartPose.offsetAndRotation(9.1F, -56.8F, 13.3667F, 2.1298F, 0.4512F, -2.6779F));
        body.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(243, 209).addBox(-1.8322F, -0.6063F, 0.0F, 3.6387F, 1.8189F, 0.0F, N), PartPose.offsetAndRotation(-10.7F, -56.0F, 13.3667F, -1.5708F, 0.796F, -0.7854F));
        body.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(186, 209).addBox(-2.8732F, -1.012F, 0.0F, 5.9632F, 1.5179F, 0.0F, N), PartPose.offsetAndRotation(-9.1F, -56.8F, 13.3667F, 2.1298F, -0.4512F, 2.6779F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create(), PartPose.ZERO);
        body_detail.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(94, 203).addBox(-11.4F, -0.7F, 0.0F, 22.8F, 1.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -22.3F, 43.6F, -3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(348, 209).addBox(-6.8F, -0.2F, 0.0F, 13.6F, 0.3F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -37.3F, 43.6F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(96, 207).addBox(-4.5056F, -0.5F, -0.5F, 9.0112F, 1.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.45F, -28.5F, -7.025F, -1.5708F, -0.05F, 1.5708F));
        body_detail.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(117, 207).addBox(-4.5056F, -0.5F, -0.5F, 9.0112F, 1.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-11.45F, -28.5F, -7.025F, -1.5708F, -0.05F, 1.5708F));
        body_detail.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(284, 201).addBox(-11.2669F, -0.3F, -0.3F, 22.5338F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.37F, -44.2F, -6.4F, -1.5708F, 0.1067F, 1.5485F));
        body_detail.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(331, 201).addBox(-11.2669F, -0.3F, -0.3F, 22.5338F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-11.37F, -44.2F, -6.4F, -1.5708F, 0.1067F, 1.5931F));
        body_detail.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(425, 201).addBox(-11.2056F, -0.3F, -0.3F, 22.4112F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.37F, -44.2F, 15.35F, -1.5708F, -0.0223F, 1.5485F));
        body_detail.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(47, 203).addBox(-11.2056F, -0.3F, -0.3F, 22.4112F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-11.37F, -44.2F, 15.35F, -1.5708F, -0.0223F, 1.5931F));
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(320, 46).addBox(-9.6F, -34.4F, 43.4F, 19.2F, 11.4F, 0.8F, CubeDeformation.NONE)
            .texOffs(81, 165).addBox(-3.4F, -24.7F, 45.9F, 6.8F, 3.4F, 0.3F, CubeDeformation.NONE)
            .texOffs(124, 165).addBox(-3.0F, -24.3F, 46.0F, 6.0F, 2.6F, 0.4F, SWEDU)
            .texOffs(250, 191).addBox(-11.6F, -14.4F, 47.2F, 23.2F, 2.4F, 0.6F, SWEDU)
            .texOffs(322, 135).addBox(-2.2F, -13.2F, 47.0F, 4.4F, 1.2F, 3.0F, SWEDU)
            .texOffs(337, 135).addBox(-2.2F, -18.2F, 47.0F, 4.4F, 1.2F, 3.0F, SWEDU)
            .texOffs(452, 118).addBox(9.5F, -20.5F, 46.8F, 4.2F, 4.4F, 0.9F, CubeDeformation.NONE)
            .texOffs(22, 192).addBox(9.8F, -18.29F, 47.2F, 3.6F, 1.89F, 0.9F, SWEDU)
            .texOffs(463, 118).addBox(-13.7F, -20.5F, 46.8F, 4.2F, 4.4F, 0.9F, CubeDeformation.NONE)
            .texOffs(42, 192).addBox(-13.4F, -18.29F, 47.2F, 3.6F, 1.89F, 0.9F, SWEDU)
            .texOffs(401, 70).addBox(0.0F, -14.6F, 24.0F, 15.0F, 5.2F, 4.0F, NSEDU)
            .texOffs(315, 71).addBox(-15.0F, -14.6F, 24.0F, 15.0F, 5.2F, 4.0F, NSWDU)
            .texOffs(60, 136).addBox(7.6F, -59.8F, -7.9F, 3.6F, 2.8F, 1.4F, CubeDeformation.NONE)
            .texOffs(71, 136).addBox(7.6F, -59.8F, 14.7F, 3.6F, 2.8F, 1.4F, CubeDeformation.NONE)
            .texOffs(82, 136).addBox(-11.2F, -59.8F, -7.9F, 3.6F, 2.8F, 1.4F, CubeDeformation.NONE)
            .texOffs(93, 136).addBox(-11.2F, -59.8F, 14.7F, 3.6F, 2.8F, 1.4F, CubeDeformation.NONE)
            .texOffs(77, 27).addBox(-2.8F, -33.8F, 2.4F, 5.6F, 8.8F, 5.0F, NSWED), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(344, 191).addBox(-7.0F, -1.1F, 0.0F, 14.0F, 2.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -35.8F, 43.75F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(162, 82).addBox(23.6F, -35.0F, -13.5F, 8.6F, 8.0F, 0.6F, CubeDeformation.NONE)
            .texOffs(430, 118).addBox(35.0F, -34.0F, -13.5F, 4.8F, 5.0F, 0.4F, CubeDeformation.NONE)
            .texOffs(479, 85).addBox(23.6F, -35.0F, 12.9F, 8.6F, 8.0F, 0.6F, CubeDeformation.NONE)
            .texOffs(441, 118).addBox(35.0F, -34.0F, 12.9F, 4.8F, 5.0F, 0.4F, CubeDeformation.NONE)
            .texOffs(252, 24).addBox(3.0F, -20.4F, -10.0F, 18.5F, 11.4F, 10.0F, NWDU)
            .texOffs(309, 24).addBox(21.5F, -20.4F, -10.0F, 18.5F, 11.4F, 10.0F, NEDU)
            .texOffs(366, 24).addBox(3.0F, -20.4F, 0.0F, 18.5F, 11.4F, 10.0F, SWDU)
            .texOffs(100, 25).addBox(21.5F, -20.4F, 0.0F, 18.5F, 11.4F, 10.0F, SEDU)
            .texOffs(96, 165).addBox(0.8F, -36.55F, -3.8F, 5.9F, 2.35F, 1.0F, NSWED)
            .texOffs(110, 165).addBox(0.8F, -36.55F, 2.8F, 5.9F, 2.35F, 1.0F, NSWED)
            .texOffs(230, 25).addBox(0.0F, -38.6F, -6.3F, 8.0F, 13.6F, 2.0F, NSWE)
            .texOffs(0, 27).addBox(0.0F, -38.6F, 4.3F, 8.0F, 13.6F, 2.0F, NSWE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(349, 164).addBox(-3.4F, -1.9F, -0.6173F, 6.8F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(-7.5F, -44.3F, 24.0F, -1.2566F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(366, 164).addBox(-3.4F, -1.9F, -0.6173F, 6.8F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(-7.5F, -44.3F, 24.0F, -0.6283F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(383, 164).addBox(-3.4F, -1.9F, -0.6173F, 6.8F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(-7.5F, -44.3F, 24.0F, 0.0F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(400, 164).addBox(-3.4F, -1.9F, -0.6173F, 6.8F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(-7.5F, -44.3F, 24.0F, 0.6283F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(417, 164).addBox(-3.4F, -1.9F, -0.6173F, 6.8F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(-7.5F, -44.3F, 24.0F, 1.2566F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(434, 164).addBox(-3.4F, -1.9F, -0.6173F, 6.8F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(-7.5F, -44.3F, 24.0F, 1.885F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(451, 164).addBox(-3.4F, -1.9F, -0.6173F, 6.8F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(-7.5F, -44.3F, 24.0F, 2.5133F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(468, 164).addBox(-3.4F, -1.9F, -0.6173F, 6.8F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(-7.5F, -44.3F, 24.0F, 3.1416F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(485, 164).addBox(-3.4F, -1.9F, -0.6173F, 6.8F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(-7.5F, -44.3F, 24.0F, -2.5133F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(0, 165).addBox(-3.4F, -1.9F, -0.6173F, 6.8F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(-7.5F, -44.3F, 24.0F, -1.885F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(347, 172).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-7.5F, -40.9F, 24.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(355, 172).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-7.5F, -47.7F, 24.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(508, 205).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-7.5F, -47.7F, 24.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(508, 207).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-7.5F, -54.0F, 24.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(291, 194).addBox(-1.1F, -0.1F, -0.2F, 2.2F, 2.4F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(-7.5F, -54.0F, 25.0F, -1.0821F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(351, 194).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(6.4F, -41.4F, 24.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(356, 194).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(6.4F, -44.6F, 24.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(216, 172).addBox(-1.4F, -2.2F, -0.7148F, 2.8F, 2.2F, 1.4296F, D), PartPose.offsetAndRotation(6.4F, -46.0F, 24.0F, -1.2566F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(225, 172).addBox(-1.4F, -2.2F, -0.7148F, 2.8F, 2.2F, 1.4296F, D), PartPose.offsetAndRotation(6.4F, -46.0F, 24.0F, -0.6283F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(234, 172).addBox(-1.4F, -2.2F, -0.7148F, 2.8F, 2.2F, 1.4296F, D), PartPose.offsetAndRotation(6.4F, -46.0F, 24.0F, 0.0F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(243, 172).addBox(-1.4F, -2.2F, -0.7148F, 2.8F, 2.2F, 1.4296F, D), PartPose.offsetAndRotation(6.4F, -46.0F, 24.0F, 0.6283F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(252, 172).addBox(-1.4F, -2.2F, -0.7148F, 2.8F, 2.2F, 1.4296F, D), PartPose.offsetAndRotation(6.4F, -46.0F, 24.0F, 1.2566F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(261, 172).addBox(-1.4F, -2.2F, -0.7148F, 2.8F, 2.2F, 1.4296F, D), PartPose.offsetAndRotation(6.4F, -46.0F, 24.0F, 1.885F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(270, 172).addBox(-1.4F, -2.2F, -0.7148F, 2.8F, 2.2F, 1.4296F, D), PartPose.offsetAndRotation(6.4F, -46.0F, 24.0F, 2.5133F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(279, 172).addBox(-1.4F, -2.2F, -0.7148F, 2.8F, 2.2F, 1.4296F, D), PartPose.offsetAndRotation(6.4F, -46.0F, 24.0F, 3.1416F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(288, 172).addBox(-1.4F, -2.2F, -0.7148F, 2.8F, 2.2F, 1.4296F, D), PartPose.offsetAndRotation(6.4F, -46.0F, 24.0F, -2.5133F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(297, 172).addBox(-1.4F, -2.2F, -0.7148F, 2.8F, 2.2F, 1.4296F, D), PartPose.offsetAndRotation(6.4F, -46.0F, 24.0F, -1.885F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(376, 135).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(6.4F, -44.6F, 24.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(137, 136).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(6.4F, -47.4F, 24.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(80, 126).addBox(-7.5F, -3.2F, -0.8574F, 15.0F, 3.2F, 1.7149F, D), PartPose.offsetAndRotation(0.0F, -16.5F, 2.0F, -1.309F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(114, 126).addBox(-7.5F, -3.2F, -0.8574F, 15.0F, 3.2F, 1.7149F, D), PartPose.offsetAndRotation(0.0F, -16.5F, 2.0F, -0.7854F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(148, 126).addBox(-7.5F, -3.2F, -0.8574F, 15.0F, 3.2F, 1.7149F, D), PartPose.offsetAndRotation(0.0F, -16.5F, 2.0F, -0.2618F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(182, 126).addBox(-7.5F, -3.2F, -0.8574F, 15.0F, 3.2F, 1.7149F, D), PartPose.offsetAndRotation(0.0F, -16.5F, 2.0F, 0.2618F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(406, 129).addBox(-7.5F, -3.2F, -0.8574F, 15.0F, 3.2F, 1.7149F, D), PartPose.offsetAndRotation(0.0F, -16.5F, 2.0F, 0.7854F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(440, 129).addBox(-7.5F, -3.2F, -0.8574F, 15.0F, 3.2F, 1.7149F, D), PartPose.offsetAndRotation(0.0F, -16.5F, 2.0F, 1.309F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(474, 129).addBox(-7.5F, -3.2F, -0.8574F, 15.0F, 3.2F, 1.7149F, D), PartPose.offsetAndRotation(0.0F, -16.5F, 2.0F, 1.8326F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(216, 130).addBox(-7.5F, -3.2F, -0.8574F, 15.0F, 3.2F, 1.7149F, D), PartPose.offsetAndRotation(0.0F, -16.5F, 2.0F, 2.3562F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(250, 130).addBox(-7.5F, -3.2F, -0.8574F, 15.0F, 3.2F, 1.7149F, D), PartPose.offsetAndRotation(0.0F, -16.5F, 2.0F, 2.8798F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(284, 130).addBox(-7.5F, -3.2F, -0.8574F, 15.0F, 3.2F, 1.7149F, D), PartPose.offsetAndRotation(0.0F, -16.5F, 2.0F, -2.8798F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(318, 130).addBox(-7.5F, -3.2F, -0.8574F, 15.0F, 3.2F, 1.7149F, D), PartPose.offsetAndRotation(0.0F, -16.5F, 2.0F, -2.3562F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(352, 130).addBox(-7.5F, -3.2F, -0.8574F, 15.0F, 3.2F, 1.7149F, D), PartPose.offsetAndRotation(0.0F, -16.5F, 2.0F, -1.8326F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(197, 108).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -9.0F, 2.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(0, 157).addBox(-6.2129F, -1.0F, -1.0F, 12.4258F, 2.0F, 2.0F, NSWDU), PartPose.offsetAndRotation(7.0F, -15.0F, 2.8F, -3.1416F, -1.5064F, 3.1416F));
        trim.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(486, 0).addBox(13.0F, -12.6F, -26.6F, 7.4F, 17.6F, 1.2F, CubeDeformation.NONE)
            .texOffs(352, 135).addBox(15.0F, -7.2F, -10.2F, 5.2F, 3.4F, 0.8F, CubeDeformation.NONE)
            .texOffs(364, 135).addBox(15.0F, -7.8F, -15.4F, 5.2F, 3.4F, 0.8F, CubeDeformation.NONE)
            .texOffs(0, 136).addBox(15.0F, -8.4F, -20.6F, 5.2F, 3.4F, 0.8F, CubeDeformation.NONE)
            .texOffs(486, 19).addBox(-20.4F, -12.6F, -26.6F, 7.4F, 17.6F, 1.2F, CubeDeformation.NONE)
            .texOffs(12, 136).addBox(-20.2F, -7.2F, -10.2F, 5.2F, 3.4F, 0.8F, CubeDeformation.NONE)
            .texOffs(24, 136).addBox(-20.2F, -7.8F, -15.4F, 5.2F, 3.4F, 0.8F, CubeDeformation.NONE)
            .texOffs(36, 136).addBox(-20.2F, -8.4F, -20.6F, 5.2F, 3.4F, 0.8F, CubeDeformation.NONE)
            .texOffs(396, 139).addBox(7.2F, -12.2F, -58.5F, 3.2F, 3.2F, 1.1F, CubeDeformation.NONE)
            .texOffs(405, 139).addBox(-10.4F, -12.2F, -58.5F, 3.2F, 3.2F, 1.1F, CubeDeformation.NONE)
            .texOffs(360, 58).addBox(0.0F, -4.5F, -25.0F, 11.5F, 10.9F, 0.6F, NSEU)
            .texOffs(385, 58).addBox(0.0F, -15.2F, -25.0F, 11.5F, 10.7F, 0.6F, NSED)
            .texOffs(410, 58).addBox(-11.5F, -4.5F, -25.0F, 11.5F, 10.9F, 0.6F, NSWU)
            .texOffs(70, 59).addBox(-11.5F, -15.2F, -25.0F, 11.5F, 10.7F, 0.6F, NSWD)
            .texOffs(478, 111).addBox(-3.5F, -6.7F, -34.4F, 7.0F, 5.2F, 0.8F, EU)
            .texOffs(171, 72).addBox(4.2F, -8.2F, -39.3F, 2.2F, 8.8F, 0.7F, CubeDeformation.NONE)
            .texOffs(177, 72).addBox(-6.4F, -8.2F, -39.3F, 2.2F, 8.8F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(29, 157).addBox(-6.2129F, -1.0F, -1.0F, 12.4258F, 2.0F, 2.0F, NSWDU), PartPose.offsetAndRotation(-7.0F, -15.0F, 2.8F, 0.0F, -1.5064F, 0.0F));
        trim.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(348, 0).addBox(-11.9167F, -15.2705F, 0.0F, 23.2F, 23.4058F, 0.0F, N), PartPose.offsetAndRotation(11.1909F, -40.1233F, 4.3167F, -0.0223F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(395, 0).addBox(-11.2833F, -15.2705F, 0.0F, 23.2F, 23.4058F, 0.0F, N), PartPose.offsetAndRotation(-11.1909F, -40.1233F, 4.3167F, -0.0223F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(0, 55).addBox(-9.8496F, -5.2542F, 0.0F, 19.568F, 11.6005F, 0.0F, N), PartPose.offsetAndRotation(11.3422F, -44.5455F, 0.692F, 1.5708F, -0.1196F, -1.5931F));
        trim.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(184, 58).addBox(-9.7184F, -5.2542F, 0.0F, 19.568F, 11.6005F, 0.0F, N), PartPose.offsetAndRotation(-11.3422F, -44.5455F, 0.692F, 1.5708F, 0.1196F, 1.5931F));
        trim.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(298, 107).addBox(-8.7035F, -3.0326F, 0.0F, 17.4095F, 6.2151F, 0.0F, N), PartPose.offsetAndRotation(11.3311F, -45.0455F, 10.617F, -1.5708F, -0.0173F, 1.5485F));
        trim.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(114, 108).addBox(-8.706F, -3.0326F, 0.0F, 17.4095F, 6.2151F, 0.0F, N), PartPose.offsetAndRotation(-11.3311F, -45.0455F, 10.617F, -1.5708F, 0.0173F, -1.5485F));
        trim.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(441, 203).addBox(-9.3524F, -0.8F, 0.0F, 18.7047F, 1.6F, 0.0F, N), PartPose.offsetAndRotation(11.6622F, -44.5527F, 6.784F, -1.5708F, 0.0F, 1.5485F));
        trim.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(0, 205).addBox(-9.3523F, -0.8F, 0.0F, 18.7047F, 1.6F, 0.0F, N), PartPose.offsetAndRotation(-11.6622F, -44.5527F, 6.784F, 1.5708F, 0.0F, 1.5931F));
        trim.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(442, 0).addBox(-11.0F, -11.2641F, 0.0F, 22.0F, 22.5282F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -44.1872F, -6.2807F, -0.1067F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(442, 23).addBox(-11.0F, -11.2028F, 0.0F, 22.0F, 22.4056F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -44.1973F, 15.23F, 3.1193F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(186, 25).addBox(-10.8F, -9.45F, 0.0F, 21.6F, 18.9F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -55.05F, 4.95F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(251, 114).addBox(-11.0F, -0.45F, -2.4F, 22.0F, 0.9F, 4.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -56.45F, -6.8F, 0.1047F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(504, 117).addBox(-1.2F, -2.5F, -0.5F, 2.4F, 5.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.5F, -47.5F, -8.3F, 0.0F, -0.1396F, 0.0F));
        trim.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(407, 119).addBox(-1.2F, -2.5F, -0.5F, 2.4F, 5.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.5F, -47.5F, -8.3F, 0.0F, 0.1396F, 0.0F));
        trim.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(36, 88).addBox(-3.7F, -3.35F, -0.7F, 7.4F, 6.7F, 1.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -35.1F, 3.85F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(486, 38).addBox(-3.6F, -47.0F, 6.3F, 7.2F, 11.6F, 1.4F, NSWE)
            .texOffs(353, 59).addBox(2.8F, -45.0F, 5.5F, 1.0F, 8.4F, 2.0F, NWED)
            .texOffs(63, 67).addBox(-3.8F, -45.0F, 5.5F, 1.0F, 8.4F, 2.0F, CubeDeformation.NONE)
            .texOffs(48, 136).addBox(-2.1F, -51.3F, 6.1F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -2.1874F, -7.2115F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(506, 172).addBox(-1.0F, -1.7F, -0.3F, 2.0F, 3.4F, 0.6F, NSWEU), PartPose.offsetAndRotation(1.9F, -25.9F, -6.3F, -1.9897F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(112, 173).addBox(-1.0F, -1.7F, -0.3F, 2.0F, 3.4F, 0.6F, NSWEU), PartPose.offsetAndRotation(-1.9F, -25.9F, -6.3F, -1.9897F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(104, 136).addBox(-11.0F, -43.6F, -6.9F, 4.4F, 3.6F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(6.0085F, -2.2484F, 2.7062F, 0.2094F, 0.4887F, 0.0F));
        trim.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(333, 194).addBox(-1.0F, -42.2F, -4.35F, 2.0F, 1.6F, 0.75F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -10.2578F, 23.5704F, 0.6283F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(423, 24).addBox(-1.6F, -7.2F, -1.1F, 3.2F, 14.4F, 2.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -32.2F, -7.1F, 0.1745F, 0.0F, 0.0F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(509, 64).addBox(11.72F, -33.8F, -6.58F, 0.2F, 9.0F, 0.36F, NSWED)
            .texOffs(509, 74).addBox(11.72F, -33.8F, 6.504F, 0.2F, 9.0F, 0.36F, NWEDU)
            .texOffs(466, 194).addBox(11.65F, -31.3F, 6.384F, 0.7F, 1.8F, 1.0F, CubeDeformation.NONE)
            .texOffs(470, 194).addBox(11.65F, -52.3F, 6.384F, 0.7F, 1.8F, 1.0F, CubeDeformation.NONE)
            .texOffs(336, 209).addBox(-7.29F, -34.2F, -8.1F, 1.6F, 1.2F, 0.6F, CubeDeformation.NONE), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(422, 191).addBox(-3.2F, -0.6F, -0.6F, 6.4F, 1.2F, 1.2F, NSED), PartPose.offsetAndRotation(0.0F, -14.8F, 49.0F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(16, 209).addBox(-3.15F, -0.95F, -0.3935F, 6.3F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-7.5F, -50.85F, 24.0F, -1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(31, 209).addBox(-3.15F, -0.95F, -0.3935F, 6.3F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-7.5F, -50.85F, 24.0F, -0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(46, 209).addBox(-3.15F, -0.95F, -0.3935F, 6.3F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-7.5F, -50.85F, 24.0F, 0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(61, 209).addBox(-3.15F, -0.95F, -0.3935F, 6.3F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-7.5F, -50.85F, 24.0F, 1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(76, 209).addBox(-3.15F, -0.95F, -0.3935F, 6.3F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-7.5F, -50.85F, 24.0F, 1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(91, 209).addBox(-3.15F, -0.95F, -0.3935F, 6.3F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-7.5F, -50.85F, 24.0F, 2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(106, 209).addBox(-3.15F, -0.95F, -0.3935F, 6.3F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-7.5F, -50.85F, 24.0F, -2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(121, 209).addBox(-3.15F, -0.95F, -0.3935F, 6.3F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-7.5F, -50.85F, 24.0F, -1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(52, 192).addBox(-1.6F, -1.1F, -0.4556F, 3.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(6.4F, -43.0F, 24.0F, -1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(61, 192).addBox(-1.6F, -1.1F, -0.4556F, 3.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(6.4F, -43.0F, 24.0F, -0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(70, 192).addBox(-1.6F, -1.1F, -0.4556F, 3.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(6.4F, -43.0F, 24.0F, 0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(79, 192).addBox(-1.6F, -1.1F, -0.4556F, 3.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(6.4F, -43.0F, 24.0F, 1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(88, 192).addBox(-1.6F, -1.1F, -0.4556F, 3.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(6.4F, -43.0F, 24.0F, 1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(97, 194).addBox(-1.6F, -1.1F, -0.4556F, 3.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(6.4F, -43.0F, 24.0F, 2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(106, 194).addBox(-1.6F, -1.1F, -0.4556F, 3.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(6.4F, -43.0F, 24.0F, -2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(115, 194).addBox(-1.6F, -1.1F, -0.4556F, 3.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(6.4F, -43.0F, 24.0F, -1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(38, 205).addBox(-8.8284F, -0.4F, -0.4F, 17.6567F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(20.5F, -17.3F, 6.1F, -1.5708F, 0.1707F, 1.5708F));
        trim_detail.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(75, 205).addBox(-8.8284F, -0.4F, -0.4F, 17.6567F, 0.8F, 0.8F, NSEDU), PartPose.offsetAndRotation(14.7F, -17.3F, 6.1F, -1.5708F, 0.1707F, 1.5708F));
        trim_detail.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(447, 205).addBox(-5.8F, -0.42F, -0.42F, 11.6F, 0.84F, 0.84F, NSWDU), PartPose.offsetAndRotation(19.8F, -32.2F, -4.2F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(472, 205).addBox(-5.8F, -0.42F, -0.42F, 11.6F, 0.84F, 0.84F, NSWDU), PartPose.offsetAndRotation(19.8F, -32.2F, 3.0F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(460, 207).addBox(-3.6F, -0.38F, -0.38F, 7.2F, 0.76F, 0.76F, NSDU), PartPose.offsetAndRotation(19.8F, -32.2F, -0.6F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(476, 207).addBox(-3.6F, -0.38F, -0.38F, 7.2F, 0.76F, 0.76F, CubeDeformation.NONE), PartPose.offsetAndRotation(19.8F, -38.0F, -0.6F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(112, 205).addBox(-8.8284F, -0.4F, -0.4F, 17.6567F, 0.8F, 0.8F, NSEDU), PartPose.offsetAndRotation(-14.7F, -17.3F, 6.1F, -1.5708F, 0.1707F, 1.5708F));
        trim_detail.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(149, 205).addBox(-8.8284F, -0.4F, -0.4F, 17.6567F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(-20.5F, -17.3F, 6.1F, -1.5708F, 0.1707F, 1.5708F));
        trim_detail.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(0, 207).addBox(-5.8F, -0.42F, -0.42F, 11.6F, 0.84F, 0.84F, NSWDU), PartPose.offsetAndRotation(-19.8F, -32.2F, -4.2F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(25, 207).addBox(-5.8F, -0.42F, -0.42F, 11.6F, 0.84F, 0.84F, NSWDU), PartPose.offsetAndRotation(-19.8F, -32.2F, 3.0F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(492, 207).addBox(-3.6F, -0.38F, -0.38F, 7.2F, 0.76F, 0.76F, NSDU), PartPose.offsetAndRotation(-19.8F, -32.2F, -0.6F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(0, 209).addBox(-3.6F, -0.38F, -0.38F, 7.2F, 0.76F, 0.76F, CubeDeformation.NONE), PartPose.offsetAndRotation(-19.8F, -38.0F, -0.6F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(363, 203).addBox(-9.2182F, -0.56F, -0.36F, 18.4363F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.3233F, -44.4997F, -4.2227F, -1.5708F, 0.1196F, 1.5485F));
        trim_detail.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(402, 203).addBox(-9.2181F, -0.56F, -0.36F, 18.4363F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(-11.3233F, -44.4997F, -4.2227F, -1.5708F, 0.1196F, 1.5931F));
        trim_detail.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(186, 205).addBox(-8.6534F, -0.56F, -0.36F, 17.3069F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.3112F, -45.0385F, 13.2701F, -1.5708F, 0.0173F, -1.5931F));
        trim_detail.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(223, 205).addBox(-8.6535F, -0.56F, -0.36F, 17.3069F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(-11.3112F, -45.0385F, 13.2701F, -1.5708F, 0.0173F, -1.5485F));
        trim_detail.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(96, 201).addBox(-11.2668F, -0.42F, -0.3F, 22.5338F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(10.9501F, -44.1866F, -6.05F, -1.5708F, 0.1067F, 1.5485F));
        trim_detail.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(143, 201).addBox(-11.2669F, -0.42F, -0.3F, 22.5338F, 0.84F, 0.6F, NSWDU), PartPose.offsetAndRotation(-10.9501F, -44.1866F, -6.05F, -1.5708F, 0.1067F, 1.5931F));
        trim_detail.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(190, 201).addBox(-11.2055F, -0.42F, -0.3F, 22.4112F, 0.84F, 0.6F, SWEDU), PartPose.offsetAndRotation(10.9501F, -44.1866F, 15.0F, -1.5708F, -0.0223F, 1.5485F));
        trim_detail.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(237, 201).addBox(-11.2056F, -0.42F, -0.3F, 22.4112F, 0.84F, 0.6F, NWEDU), PartPose.offsetAndRotation(-10.9501F, -44.1866F, 15.0F, -1.5708F, -0.0223F, 1.5931F));
        trim_detail.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(0, 197).addBox(-11.2669F, -0.24F, -0.5F, 22.5338F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(10.35F, -44.2F, -6.4F, -1.5708F, 0.1067F, 1.5485F));
        trim_detail.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(48, 197).addBox(-11.2669F, -0.24F, -0.5F, 22.5338F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.35F, -44.2F, -6.4F, -1.5708F, 0.1067F, 1.5931F));
        trim_detail.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(378, 201).addBox(-11.2056F, -0.24F, -0.5F, 22.4112F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(10.35F, -44.2F, 15.35F, -1.5708F, -0.0223F, 1.5485F));
        trim_detail.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(0, 203).addBox(-11.2056F, -0.24F, -0.5F, 22.4112F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.35F, -44.2F, 15.35F, -1.5708F, -0.0223F, 1.5931F));
        trim_detail.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(313, 209).addBox(3.584F, -32.1F, -12.45F, 2.3F, 1.1F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(322, 203).addBox(-9.7023F, -0.4F, -0.4F, 19.4046F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(12.85F, -39.7F, -4.85F, -1.5708F, 0.0155F, 1.5553F));
        trim_detail.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(326, 209).addBox(-0.7F, -0.35F, -0.35F, 1.4F, 0.7F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(12.3F, -30.0F, -4.9F, -3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(331, 209).addBox(-0.7F, -0.35F, -0.35F, 1.4F, 0.7F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(12.3F, -49.4F, -4.9F, -3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(376, 209).addBox(-4.3258F, -0.22F, -0.22F, 8.6517F, 0.44F, 0.44F, NSDU), PartPose.offsetAndRotation(-2.655F, -35.6F, -7.775F, 3.1326F, 0.0173F, 2.6609F));
        trim_detail.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(251, 209).addBox(-1.4765F, -0.3F, -0.3F, 2.953F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(13.0F, -49.9F, -7.5F, 2.9466F, -0.4939F, -2.7468F));
        trim_detail.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(259, 209).addBox(-1.4765F, -0.3F, -0.3F, 2.953F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(-13.0F, -49.9F, -7.5F, 0.195F, -0.4939F, -0.3948F));
        trim_detail.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(136, 209).addBox(-2.8F, -47.7F, 6.5F, 5.6F, 0.7F, 1.1F, NSWED)
            .texOffs(344, 209).addBox(0.9F, -49.0F, 6.9F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(346, 209).addBox(-1.3F, -49.0F, 6.9F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(477, 76).addBox(3.5F, -47.5F, 7.7F, 0.8F, 9.5F, 0.15F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -2.1874F, -7.2115F, -0.2094F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(474, 194).addBox(4.6F, -1.3F, -39.6F, 1.4F, 1.8F, 0.4F, NWEDU)
            .texOffs(478, 194).addBox(-6.0F, -1.3F, -39.6F, 1.4F, 1.8F, 0.4F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(395, 209).addBox(-1.3F, -0.25F, -0.25F, 2.6F, 0.5F, 0.5F, NSDU), PartPose.offsetAndRotation(5.3F, -40.4803F, 0.6257F, -1.5708F, 0.1745F, 1.5708F));
        trim_detail.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(321, 194).addBox(4.6F, -43.1F, -0.3F, 1.4F, 1.5F, 1.4F, CubeDeformation.NONE)
            .texOffs(327, 194).addBox(-6.0F, -43.1F, -0.3F, 1.4F, 1.5F, 1.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -0.665F, -6.8009F, -0.1745F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(402, 209).addBox(-1.3F, -0.25F, -0.25F, 2.6F, 0.5F, 0.5F, NSDU), PartPose.offsetAndRotation(-5.3F, -40.4803F, 0.6257F, -1.5708F, 0.1745F, 1.5708F));
        trim_detail.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(359, 205).addBox(-7.0F, -0.4F, -0.4F, 14.0F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(-8.8F, -33.0F, -6.6F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(320, 209).addBox(-1.0397F, -3.2F, -0.28F, 2.0795F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(0.0F, -41.4F, -4.0F, 0.6046F, -0.1826F, 0.2571F));
        trim_detail.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(320, 209).addBox(-1.0397F, -3.2F, -0.28F, 2.0795F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(0.0F, -41.4F, -4.0F, 0.4036F, -0.4956F, 0.8391F));
        trim_detail.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(320, 209).addBox(-1.0397F, -3.2F, -0.28F, 2.0795F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(0.0F, -41.4F, -4.0F, 0.0F, -0.6283F, 1.5708F));
        trim_detail.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(320, 209).addBox(-1.0397F, -3.2F, -0.28F, 2.0795F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(0.0F, -41.4F, -4.0F, -0.4036F, -0.4956F, 2.3025F));
        trim_detail.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(320, 209).addBox(-1.0397F, -3.2F, -0.28F, 2.0795F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(0.0F, -41.4F, -4.0F, -0.6046F, -0.1826F, 2.8845F));
        trim_detail.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(320, 209).addBox(-1.0397F, -3.2F, -0.28F, 2.0795F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(0.0F, -41.4F, -4.0F, -0.6046F, 0.1826F, -2.8845F));
        trim_detail.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(320, 209).addBox(-1.0397F, -3.2F, -0.28F, 2.0795F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(0.0F, -41.4F, -4.0F, -0.4036F, 0.4956F, -2.3025F));
        trim_detail.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(320, 209).addBox(-1.0397F, -3.2F, -0.28F, 2.0795F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(0.0F, -41.4F, -4.0F, 0.0F, 0.6283F, -1.5708F));
        trim_detail.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(320, 209).addBox(-1.0397F, -3.2F, -0.28F, 2.0795F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(0.0F, -41.4F, -4.0F, 0.4036F, 0.4956F, -0.8391F));
        trim_detail.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(320, 209).addBox(-1.0397F, -3.2F, -0.28F, 2.0795F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(0.0F, -41.4F, -4.0F, 0.6046F, 0.1826F, -0.2571F));
        trim_detail.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(482, 194).addBox(-0.35F, -44.3F, -4.12F, 0.7F, 2.5F, 0.24F, NSWE), PartPose.offsetAndRotation(-41.4F, -43.7511F, -0.7639F, 0.0F, -0.6283F, 1.5708F));
        trim_detail.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(482, 194).addBox(-0.35F, -44.3F, -4.12F, 0.7F, 2.5F, 0.24F, NSWE), PartPose.offsetAndRotation(41.4F, -43.7511F, -0.7639F, 0.0F, 0.6283F, -1.5708F));
        trim_detail.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(482, 194).addBox(-0.35F, -44.3F, -4.12F, 0.7F, 2.5F, 0.24F, NSWE), PartPose.offsetAndRotation(0.0F, -77.2444F, -25.0982F, -0.6283F, 0.0F, 3.1416F));
    }

    private static void trim2(PartDefinition root) {
        PartDefinition trim_detail = root.getChild("trim").getChild("detail");
        trim_detail.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(198, 209).addBox(-8.4F, -41.9F, -0.5F, 4.1F, 1.0F, 1.0F, NSDU), PartPose.offsetAndRotation(0.0F, -10.2578F, 23.5704F, 1.5708F, -0.9425F, -1.5708F));
        trim_detail.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(409, 209).addBox(0.4F, -41.55F, -5.6F, 2.0F, 0.25F, 0.3F, NSEDU)
            .texOffs(414, 209).addBox(-2.4F, -41.55F, -5.6F, 2.0F, 0.25F, 0.3F, NSWDU), PartPose.offsetAndRotation(0.0F, -10.2578F, 23.5704F, 0.6283F, 0.0F, 0.0F));
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create()
            .texOffs(502, 191).addBox(9.8F, -20.2F, 47.2F, 3.6F, 1.71F, 0.9F, SWEDU)
            .texOffs(32, 192).addBox(-13.4F, -20.2F, 47.2F, 3.6F, 1.71F, 0.9F, SWEDU)
            .texOffs(124, 194).addBox(7.9F, -59.5F, -8.05F, 3.0F, 2.2F, 0.7F, NWEDU)
            .texOffs(132, 194).addBox(7.9F, -59.5F, 15.55F, 3.0F, 2.2F, 0.7F, SWEDU)
            .texOffs(140, 194).addBox(-10.9F, -59.5F, -8.05F, 3.0F, 2.2F, 0.7F, NWEDU)
            .texOffs(148, 194).addBox(-10.9F, -59.5F, 15.55F, 3.0F, 2.2F, 0.7F, SWEDU), PartPose.offset(0.0F, 24.0F, 0.0F));
        lights.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(306, 172).addBox(-10.7F, -43.3F, -6.4F, 3.8F, 3.0F, 0.4F, SWEDU), PartPose.offsetAndRotation(6.0085F, -2.2484F, 2.7062F, 0.2094F, 0.4887F, 0.0F));
    }

    private static void signalL(PartDefinition root) {
        root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(329, 168).addBox(9.67F, -18.42F, 47.07F, 3.86F, 2.15F, 1.16F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void signalR(PartDefinition root) {
        root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(340, 168).addBox(-13.53F, -18.42F, 47.07F, 3.86F, 2.15F, 1.16F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void beaconA(PartDefinition root) {
        PartDefinition beacon_a = root.addOrReplaceChild("beacon_a", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        beacon_a.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(156, 194).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(8.8F, -59.85F, 10.6F, -1.1781F, 0.0F, 1.5708F));
        beacon_a.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(164, 194).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(8.8F, -59.85F, 10.6F, -0.3927F, 0.0F, 1.5708F));
        beacon_a.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(172, 194).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(8.8F, -59.85F, 10.6F, 0.3927F, 0.0F, 1.5708F));
        beacon_a.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(180, 194).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(8.8F, -59.85F, 10.6F, 1.1781F, 0.0F, 1.5708F));
        beacon_a.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(188, 194).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(8.8F, -59.85F, 10.6F, 1.9635F, 0.0F, 1.5708F));
        beacon_a.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(196, 194).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(8.8F, -59.85F, 10.6F, 2.7489F, 0.0F, 1.5708F));
        beacon_a.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(204, 194).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(8.8F, -59.85F, 10.6F, -2.7489F, 0.0F, 1.5708F));
        beacon_a.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(212, 194).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(8.8F, -59.85F, 10.6F, -1.9635F, 0.0F, 1.5708F));
        beacon_a.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(297, 194).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(8.8F, -58.5F, 10.6F, 1.5708F, 0.0F, 0.0F));
        beacon_a.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(303, 194).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(8.8F, -61.2F, 10.6F, -1.5708F, 0.0F, 0.0F));
    }

    private static void beaconB(PartDefinition root) {
        PartDefinition beacon_b = root.addOrReplaceChild("beacon_b", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        beacon_b.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(220, 194).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-8.8F, -59.85F, 10.6F, -1.1781F, 0.0F, 1.5708F));
        beacon_b.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(228, 194).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-8.8F, -59.85F, 10.6F, -0.3927F, 0.0F, 1.5708F));
        beacon_b.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(236, 194).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-8.8F, -59.85F, 10.6F, 0.3927F, 0.0F, 1.5708F));
        beacon_b.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(244, 194).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-8.8F, -59.85F, 10.6F, 1.1781F, 0.0F, 1.5708F));
        beacon_b.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(252, 194).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-8.8F, -59.85F, 10.6F, 1.9635F, 0.0F, 1.5708F));
        beacon_b.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(260, 194).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-8.8F, -59.85F, 10.6F, 2.7489F, 0.0F, 1.5708F));
        beacon_b.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(268, 194).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-8.8F, -59.85F, 10.6F, -2.7489F, 0.0F, 1.5708F));
        beacon_b.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(276, 194).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-8.8F, -59.85F, 10.6F, -1.9635F, 0.0F, 1.5708F));
        beacon_b.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(309, 194).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-8.8F, -58.5F, 10.6F, 1.5708F, 0.0F, 0.0F));
        beacon_b.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(315, 194).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-8.8F, -61.2F, 10.6F, -1.5708F, 0.0F, 0.0F));
    }

    private static void front(PartDefinition root) {
        PartDefinition front = root.addOrReplaceChild("front", CubeListBuilder.create()
            .texOffs(277, 72).addBox(0.0F, -14.6F, -26.0F, 15.0F, 5.2F, 4.0F, NSEDU)
            .texOffs(439, 76).addBox(-15.0F, -14.6F, -26.0F, 15.0F, 5.2F, 4.0F, NSWDU)
            .texOffs(288, 46).addBox(-5.6F, -21.0F, 0.0F, 11.2F, 9.0F, 4.6F, CubeDeformation.NONE)
            .texOffs(375, 106).addBox(12.3F, -42.3F, -22.2F, 5.0F, 5.6F, 1.8F, CubeDeformation.NONE)
            .texOffs(115, 136).addBox(12.6F, -42.0F, -22.6F, 4.4F, 3.4F, 0.8F, NWEDU)
            .texOffs(389, 106).addBox(-17.3F, -42.3F, -22.2F, 5.0F, 5.6F, 1.8F, CubeDeformation.NONE)
            .texOffs(126, 136).addBox(-17.0F, -42.0F, -22.6F, 4.4F, 3.4F, 0.8F, NWEDU), PartPose.offset(0.0F, 24.0F, 0.0F));
        front.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-8.0F, 16.25F, -18.0F, 16.0F, 17.75F, 8.6F, NSWEU)
            .texOffs(50, 0).addBox(-8.0F, -1.4F, -18.0F, 16.0F, 17.65F, 8.6F, NSWED)
            .texOffs(157, 25).addBox(-4.4F, 9.0F, -23.0F, 8.8F, 15.0F, 5.4F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        front.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(174, 160).addBox(-5.4534F, -0.8F, -0.8F, 10.9069F, 1.6F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(10.1F, -35.0F, -20.3F, -3.0562F, -0.1287F, 2.5536F));
        front.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(374, 160).addBox(-5.0F, -1.0F, -1.0F, 10.0F, 2.0F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.0F, -21.0F, -24.0F, -3.1416F, 0.0F, 2.2143F));
        front.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(200, 160).addBox(-5.4534F, -0.8F, -0.8F, 10.9069F, 1.6F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.1F, -35.0F, -20.3F, -0.0854F, -0.1287F, 0.588F));
        front.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(398, 160).addBox(-5.0F, -1.0F, -1.0F, 10.0F, 2.0F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-11.0F, -21.0F, -24.0F, 0.0F, 0.0F, 0.9273F));
        front.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(116, 185).addBox(-12.4F, -1.6F, -0.5199F, 24.8F, 1.6F, 1.0397F, D), PartPose.offsetAndRotation(0.0F, -38.0F, -14.0F, -2.8274F, 0.0F, 3.1416F));
        front.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(168, 185).addBox(-12.4F, -1.6F, -0.5199F, 24.8F, 1.6F, 1.0397F, D), PartPose.offsetAndRotation(0.0F, -38.0F, -14.0F, -2.1991F, 0.0F, 3.1416F));
        front.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(220, 185).addBox(-12.4F, -1.6F, -0.5199F, 24.8F, 1.6F, 1.0397F, D), PartPose.offsetAndRotation(0.0F, -38.0F, -14.0F, -1.5708F, 0.0F, 3.1416F));
        front.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(272, 185).addBox(-12.4F, -1.6F, -0.5199F, 24.8F, 1.6F, 1.0397F, D), PartPose.offsetAndRotation(0.0F, -38.0F, -14.0F, -0.9425F, 0.0F, 3.1416F));
        front.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(324, 185).addBox(-12.4F, -1.6F, -0.5199F, 24.8F, 1.6F, 1.0397F, D), PartPose.offsetAndRotation(0.0F, -38.0F, -14.0F, -0.3142F, 0.0F, 3.1416F));
        front.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(376, 185).addBox(-12.4F, -1.6F, -0.5199F, 24.8F, 1.6F, 1.0397F, D), PartPose.offsetAndRotation(0.0F, -38.0F, -14.0F, 0.3142F, 0.0F, -3.1416F));
        front.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(428, 185).addBox(-12.4F, -1.6F, -0.5199F, 24.8F, 1.6F, 1.0397F, D), PartPose.offsetAndRotation(0.0F, -38.0F, -14.0F, 0.9425F, 0.0F, -3.1416F));
        front.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(0, 186).addBox(-12.4F, -1.6F, -0.5199F, 24.8F, 1.6F, 1.0397F, D), PartPose.offsetAndRotation(0.0F, -38.0F, -14.0F, 1.5708F, 0.0F, -3.1416F));
        front.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(52, 186).addBox(-12.4F, -1.6F, -0.5199F, 24.8F, 1.6F, 1.0397F, D), PartPose.offsetAndRotation(0.0F, -38.0F, -14.0F, 2.1991F, 0.0F, -3.1416F));
        front.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(104, 188).addBox(-12.4F, -1.6F, -0.5199F, 24.8F, 1.6F, 1.0397F, D), PartPose.offsetAndRotation(0.0F, -38.0F, -14.0F, 2.8274F, 0.0F, -3.1416F));
        front.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(457, 172).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(12.4F, -38.0F, -14.0F, 0.0F, -1.5708F, 0.0F));
        front.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(464, 172).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(-12.4F, -38.0F, -14.0F, 0.0F, 1.5708F, 0.0F));
        front.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(361, 194).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(11.6F, -20.0F, -4.0F, 0.0F, -1.5708F, 0.0F));
        front.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(366, 194).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-11.6F, -20.0F, -4.0F, 0.0F, 1.5708F, 0.0F));
        PartDefinition front_detail = front.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(0, 192).addBox(12.6F, -38.4F, -22.6F, 4.4F, 1.4F, 0.8F, NWEDU)
            .texOffs(11, 192).addBox(-17.0F, -38.4F, -22.6F, 4.4F, 1.4F, 0.8F, NWEDU), PartPose.ZERO);
        front_detail.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(96, 197).addBox(-11.6F, -1.2F, -0.3899F, 23.2F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -20.0F, -4.0F, -2.8274F, 0.0F, 3.1416F));
        front_detail.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(144, 197).addBox(-11.6F, -1.2F, -0.3899F, 23.2F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -20.0F, -4.0F, -2.1991F, 0.0F, 3.1416F));
        front_detail.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(192, 197).addBox(-11.6F, -1.2F, -0.3899F, 23.2F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -20.0F, -4.0F, -1.5708F, 0.0F, 3.1416F));
        front_detail.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(240, 197).addBox(-11.6F, -1.2F, -0.3899F, 23.2F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -20.0F, -4.0F, -0.9425F, 0.0F, 3.1416F));
        front_detail.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(288, 197).addBox(-11.6F, -1.2F, -0.3899F, 23.2F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -20.0F, -4.0F, -0.3142F, 0.0F, 3.1416F));
        front_detail.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(336, 197).addBox(-11.6F, -1.2F, -0.3899F, 23.2F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -20.0F, -4.0F, 0.3142F, 0.0F, -3.1416F));
        front_detail.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(384, 197).addBox(-11.6F, -1.2F, -0.3899F, 23.2F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -20.0F, -4.0F, 0.9425F, 0.0F, -3.1416F));
        front_detail.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(432, 197).addBox(-11.6F, -1.2F, -0.3899F, 23.2F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -20.0F, -4.0F, 1.5708F, 0.0F, -3.1416F));
        front_detail.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(0, 199).addBox(-11.6F, -1.2F, -0.3899F, 23.2F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -20.0F, -4.0F, 2.1991F, 0.0F, -3.1416F));
        front_detail.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(48, 199).addBox(-11.6F, -1.2F, -0.3899F, 23.2F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -20.0F, -4.0F, 2.8274F, 0.0F, -3.1416F));
    }

    private static void frontPaint(PartDefinition root) {
        PartDefinition front_paint = root.addOrReplaceChild("front_paint", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        front_paint.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(100, 0).addBox(-11.4286F, -12.0F, 0.0F, 19.0F, 24.8F, 0.0F, N), PartPose.offsetAndRotation(5.6F, -29.8F, -15.5714F, 0.0F, -1.5708F, 0.0F));
        front_paint.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(138, 0).addBox(-7.5714F, -12.0F, 0.0F, 19.0F, 24.8F, 0.0F, N), PartPose.offsetAndRotation(4.4F, -29.8F, -15.5714F, 0.0F, 1.5708F, 0.0F));
        front_paint.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(176, 0).addBox(-7.5714F, -12.0F, 0.0F, 19.0F, 24.8F, 0.0F, N), PartPose.offsetAndRotation(-5.6F, -29.8F, -15.5714F, 0.0F, 1.5708F, 0.0F));
        front_paint.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(214, 0).addBox(-11.4286F, -12.0F, 0.0F, 19.0F, 24.8F, 0.0F, N), PartPose.offsetAndRotation(-4.4F, -29.8F, -15.5714F, 0.0F, -1.5708F, 0.0F));
        front_paint.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(279, 60).addBox(-1.6714F, -5.4F, -14.3F, 3.3429F, 10.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(18.6F, -12.0F, -24.0F, 0.0F, -0.64F, -1.5708F));
        front_paint.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(288, 60).addBox(-1.6714F, -5.4F, -14.3F, 3.3429F, 10.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(18.6F, -12.0F, -24.0F, 0.0F, -0.8727F, -1.5708F));
        front_paint.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(297, 60).addBox(-1.6714F, -5.4F, -14.3F, 3.3429F, 10.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(18.6F, -12.0F, -24.0F, 0.0F, -1.1054F, -1.5708F));
        front_paint.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(306, 60).addBox(-1.6714F, -5.4F, -14.3F, 3.3429F, 10.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(18.6F, -12.0F, -24.0F, 0.0F, -1.3381F, -1.5708F));
        front_paint.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(446, 64).addBox(-1.6714F, -5.4F, -14.3F, 3.3429F, 10.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(18.6F, -12.0F, -24.0F, -1.5708F, -1.5708F, 0.0F));
        front_paint.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(455, 64).addBox(-1.6714F, -5.4F, -14.3F, 3.3429F, 10.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(18.6F, -12.0F, -24.0F, -3.1416F, -1.3381F, 1.5708F));
        front_paint.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(464, 64).addBox(-1.6714F, -5.4F, -14.3F, 3.3429F, 10.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(18.6F, -12.0F, -24.0F, -3.1416F, -1.1054F, 1.5708F));
        front_paint.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(473, 64).addBox(-1.6714F, -5.4F, -14.3F, 3.3429F, 10.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(18.6F, -12.0F, -24.0F, -3.1416F, -0.8727F, 1.5708F));
        front_paint.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(482, 64).addBox(-1.6714F, -5.4F, -14.3F, 3.3429F, 10.8F, 0.85F, CubeDeformation.NONE), PartPose.offsetAndRotation(18.6F, -12.0F, -24.0F, -3.1416F, -0.64F, 1.5708F));
        front_paint.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(491, 64).addBox(-1.6714F, -5.4F, -14.3F, 3.3429F, 10.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(-18.6F, -12.0F, -24.0F, 0.0F, -0.64F, -1.5708F));
        front_paint.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(500, 64).addBox(-1.6714F, -5.4F, -14.3F, 3.3429F, 10.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(-18.6F, -12.0F, -24.0F, 0.0F, -0.8727F, -1.5708F));
        front_paint.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(0, 67).addBox(-1.6714F, -5.4F, -14.3F, 3.3429F, 10.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(-18.6F, -12.0F, -24.0F, 0.0F, -1.1054F, -1.5708F));
        front_paint.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(9, 67).addBox(-1.6714F, -5.4F, -14.3F, 3.3429F, 10.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(-18.6F, -12.0F, -24.0F, 0.0F, -1.3381F, -1.5708F));
        front_paint.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(18, 67).addBox(-1.6714F, -5.4F, -14.3F, 3.3429F, 10.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(-18.6F, -12.0F, -24.0F, -1.5708F, -1.5708F, 0.0F));
        front_paint.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(27, 67).addBox(-1.6714F, -5.4F, -14.3F, 3.3429F, 10.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(-18.6F, -12.0F, -24.0F, -3.1416F, -1.3381F, 1.5708F));
        front_paint.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(36, 67).addBox(-1.6714F, -5.4F, -14.3F, 3.3429F, 10.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(-18.6F, -12.0F, -24.0F, -3.1416F, -1.1054F, 1.5708F));
        front_paint.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(45, 67).addBox(-1.6714F, -5.4F, -14.3F, 3.3429F, 10.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(-18.6F, -12.0F, -24.0F, -3.1416F, -0.8727F, 1.5708F));
        front_paint.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(54, 67).addBox(-1.6714F, -5.4F, -14.3F, 3.3429F, 10.8F, 0.85F, CubeDeformation.NONE), PartPose.offsetAndRotation(-18.6F, -12.0F, -24.0F, -3.1416F, -0.64F, 1.5708F));
        PartDefinition front_paint_detail = front_paint.addOrReplaceChild("detail", CubeListBuilder.create(), PartPose.ZERO);
        front_paint_detail.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(138, 207).addBox(-4.9244F, -0.6F, 0.0F, 9.8489F, 1.2F, 0.0F, N), PartPose.offsetAndRotation(5.0F, -21.5F, -25.0F, 0.0F, 0.4182F, 1.5708F));
        front_paint_detail.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(479, 203).addBox(-7.7253F, -0.6F, 0.0F, 15.4506F, 1.2F, 0.0F, N), PartPose.offsetAndRotation(5.0F, -33.2F, -20.2F, 0.0F, 0.3709F, 1.5708F));
        front_paint_detail.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(267, 209).addBox(-1.8385F, -0.6F, 0.0F, 3.677F, 1.2F, 0.0F, N), PartPose.offsetAndRotation(5.0F, -41.1F, -15.7F, 0.0F, 1.1802F, 1.5708F));
        front_paint_detail.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(275, 209).addBox(-1.8385F, -0.6F, 0.0F, 3.677F, 1.2F, 0.0F, N), PartPose.offsetAndRotation(5.0F, -41.1F, -12.3F, -3.1416F, 1.1802F, -1.5708F));
        front_paint_detail.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(389, 205).addBox(-7.2443F, -0.6F, 0.0F, 14.4886F, 1.2F, 0.0F, N), PartPose.offsetAndRotation(5.0F, -33.2F, -9.8F, -3.1416F, 0.1107F, -1.5708F));
        front_paint_detail.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(178, 207).addBox(-4.5277F, -0.6F, 0.0F, 9.0554F, 1.2F, 0.0F, N), PartPose.offsetAndRotation(5.0F, -21.5F, -8.5F, -3.1416F, 0.1107F, -1.5708F));
        front_paint_detail.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(158, 207).addBox(-4.9244F, -0.6F, 0.0F, 9.8489F, 1.2F, 0.0F, N), PartPose.offsetAndRotation(-5.0F, -21.5F, -25.0F, 0.0F, 0.4182F, 1.5708F));
        front_paint_detail.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(328, 205).addBox(-7.7253F, -0.6F, 0.0F, 15.4506F, 1.2F, 0.0F, N), PartPose.offsetAndRotation(-5.0F, -33.2F, -20.2F, 0.0F, 0.3709F, 1.5708F));
        front_paint_detail.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(283, 209).addBox(-1.8385F, -0.6F, 0.0F, 3.677F, 1.2F, 0.0F, N), PartPose.offsetAndRotation(-5.0F, -41.1F, -15.7F, 0.0F, 1.1802F, 1.5708F));
        front_paint_detail.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(291, 209).addBox(-1.8385F, -0.6F, 0.0F, 3.677F, 1.2F, 0.0F, N), PartPose.offsetAndRotation(-5.0F, -41.1F, -12.3F, -3.1416F, 1.1802F, -1.5708F));
        front_paint_detail.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(418, 205).addBox(-7.2443F, -0.6F, 0.0F, 14.4886F, 1.2F, 0.0F, N), PartPose.offsetAndRotation(-5.0F, -33.2F, -9.8F, -3.1416F, 0.1107F, -1.5708F));
        front_paint_detail.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(197, 207).addBox(-4.5277F, -0.6F, 0.0F, 9.0554F, 1.2F, 0.0F, N), PartPose.offsetAndRotation(-5.0F, -21.5F, -8.5F, -3.1416F, 0.1107F, -1.5708F));
    }

    private static void arms(PartDefinition root) {
        PartDefinition arms = root.addOrReplaceChild("arms", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -14.0F, -14.0F, 0.6052F, 0.0F, 0.0F));
        arms.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(0, 126).addBox(-10.0F, -2.4F, 0.0F, 20.0F, 4.8F, 0.0F, N), PartPose.offsetAndRotation(11.35F, -1.6F, -22.0F, 0.0F, -1.5708F, 0.0F));
        arms.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(40, 126).addBox(-10.0F, -2.4F, 0.0F, 20.0F, 4.8F, 0.0F, N), PartPose.offsetAndRotation(-11.35F, -1.6F, -22.0F, 0.0F, 1.5708F, 0.0F));
        arms.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(339, 194).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(12.0F, 0.0F, -45.0F, 0.0F, -1.5708F, 0.0F));
        arms.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(345, 194).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-12.0F, 0.0F, -45.0F, 0.0F, 1.5708F, 0.0F));
        arms.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(371, 194).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(11.4F, 2.5F, -30.0F, 0.0F, -1.5708F, 0.0F));
        arms.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(376, 194).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-11.4F, 2.5F, -30.0F, 0.0F, 1.5708F, 0.0F));
        PartDefinition arms_detail = arms.addOrReplaceChild("detail", CubeListBuilder.create(), PartPose.ZERO);
        arms_detail.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(258, 188).addBox(-12.0F, -1.4F, -0.4549F, 24.0F, 1.4F, 0.9098F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -45.0F, -2.8274F, 0.0F, 3.1416F));
        arms_detail.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(308, 188).addBox(-12.0F, -1.4F, -0.4549F, 24.0F, 1.4F, 0.9098F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -45.0F, -2.1991F, 0.0F, 3.1416F));
        arms_detail.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(358, 188).addBox(-12.0F, -1.4F, -0.4549F, 24.0F, 1.4F, 0.9098F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -45.0F, -1.5708F, 0.0F, 3.1416F));
        arms_detail.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(408, 188).addBox(-12.0F, -1.4F, -0.4549F, 24.0F, 1.4F, 0.9098F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -45.0F, -0.9425F, 0.0F, 3.1416F));
        arms_detail.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(458, 188).addBox(-12.0F, -1.4F, -0.4549F, 24.0F, 1.4F, 0.9098F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -45.0F, -0.3142F, 0.0F, 3.1416F));
        arms_detail.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(0, 189).addBox(-12.0F, -1.4F, -0.4549F, 24.0F, 1.4F, 0.9098F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -45.0F, 0.3142F, 0.0F, -3.1416F));
        arms_detail.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(50, 189).addBox(-12.0F, -1.4F, -0.4549F, 24.0F, 1.4F, 0.9098F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -45.0F, 0.9425F, 0.0F, -3.1416F));
        arms_detail.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(100, 191).addBox(-12.0F, -1.4F, -0.4549F, 24.0F, 1.4F, 0.9098F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -45.0F, 1.5708F, 0.0F, -3.1416F));
        arms_detail.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(150, 191).addBox(-12.0F, -1.4F, -0.4549F, 24.0F, 1.4F, 0.9098F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -45.0F, 2.1991F, 0.0F, -3.1416F));
        arms_detail.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(200, 191).addBox(-12.0F, -1.4F, -0.4549F, 24.0F, 1.4F, 0.9098F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -45.0F, 2.8274F, 0.0F, -3.1416F));
        arms_detail.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(96, 199).addBox(-11.4F, -1.2F, -0.3899F, 22.8F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, 2.5F, -30.0F, -2.8274F, 0.0F, 3.1416F));
        arms_detail.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(144, 199).addBox(-11.4F, -1.2F, -0.3899F, 22.8F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, 2.5F, -30.0F, -2.1991F, 0.0F, 3.1416F));
        arms_detail.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(192, 199).addBox(-11.4F, -1.2F, -0.3899F, 22.8F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, 2.5F, -30.0F, -1.5708F, 0.0F, 3.1416F));
        arms_detail.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(240, 199).addBox(-11.4F, -1.2F, -0.3899F, 22.8F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, 2.5F, -30.0F, -0.9425F, 0.0F, 3.1416F));
        arms_detail.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(288, 199).addBox(-11.4F, -1.2F, -0.3899F, 22.8F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, 2.5F, -30.0F, -0.3142F, 0.0F, 3.1416F));
        arms_detail.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(336, 199).addBox(-11.4F, -1.2F, -0.3899F, 22.8F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, 2.5F, -30.0F, 0.3142F, 0.0F, -3.1416F));
        arms_detail.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(384, 199).addBox(-11.4F, -1.2F, -0.3899F, 22.8F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, 2.5F, -30.0F, 0.9425F, 0.0F, -3.1416F));
        arms_detail.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(432, 199).addBox(-11.4F, -1.2F, -0.3899F, 22.8F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, 2.5F, -30.0F, 1.5708F, 0.0F, -3.1416F));
        arms_detail.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(0, 201).addBox(-11.4F, -1.2F, -0.3899F, 22.8F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, 2.5F, -30.0F, 2.1991F, 0.0F, -3.1416F));
        arms_detail.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(48, 201).addBox(-11.4F, -1.2F, -0.3899F, 22.8F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, 2.5F, -30.0F, 2.8274F, 0.0F, -3.1416F));
    }

    private static void armsPaint(PartDefinition root) {
        PartDefinition arms_paint = root.addOrReplaceChild("arms_paint", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -14.0F, -14.0F, 0.6052F, 0.0F, 0.0F));
        arms_paint.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(146, 100).addBox(-6.3321F, -3.5559F, 0.0F, 12.5706F, 7.7046F, 0.0F, N), PartPose.offsetAndRotation(11.2F, -0.9F, -2.3F, -1.5708F, -1.4142F, 1.5708F));
        arms_paint.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(479, 76).addBox(-7.3715F, -4.0352F, 0.0F, 14.7175F, 8.3693F, 0.0F, N), PartPose.offsetAndRotation(11.2F, -1.95F, -15.0F, -1.5708F, -1.4853F, 1.5708F));
        arms_paint.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(108, 82).addBox(-6.5091F, -3.9154F, 0.0F, 13.0842F, 8.3263F, 0.0F, N), PartPose.offsetAndRotation(11.2F, -1.85F, -28.0F, 1.5708F, -1.4382F, -1.5708F));
        arms_paint.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(465, 103).addBox(-6.0698F, -3.1869F, 0.0F, 12.3161F, 7.2563F, 0.0F, N), PartPose.offsetAndRotation(11.2F, -0.65F, -39.5F, 1.5708F, -1.3734F, -1.5708F));
        arms_paint.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(205, 100).addBox(-6.2385F, -3.5559F, 0.0F, 12.5706F, 7.7046F, 0.0F, N), PartPose.offsetAndRotation(7.4F, -0.9F, -2.3F, -1.5708F, 1.4142F, -1.5708F));
        arms_paint.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(183, 80).addBox(-7.3459F, -4.0352F, 0.0F, 14.7175F, 8.3693F, 0.0F, N), PartPose.offsetAndRotation(7.4F, -1.95F, -15.0F, -1.5708F, 1.4853F, -1.5708F));
        arms_paint.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(135, 82).addBox(-6.5751F, -3.9154F, 0.0F, 13.0842F, 8.3263F, 0.0F, N), PartPose.offsetAndRotation(7.4F, -1.85F, -28.0F, 1.5708F, 1.4382F, 1.5708F));
        arms_paint.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(424, 104).addBox(-6.2463F, -3.1869F, 0.0F, 12.3161F, 7.2563F, 0.0F, N), PartPose.offsetAndRotation(7.4F, -0.65F, -39.5F, 1.5708F, 1.3734F, 1.5708F));
        arms_paint.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(422, 160).addBox(-5.7706F, -1.9F, 0.0F, 11.5412F, 3.8F, 0.0F, N), PartPose.offsetAndRotation(9.3F, -4.5F, -2.3F, -3.1416F, -1.4142F, 1.5708F));
        arms_paint.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(58, 157).addBox(-7.0257F, -1.9F, 0.0F, 14.0513F, 3.8F, 0.0F, N), PartPose.offsetAndRotation(9.3F, -6.0F, -15.0F, -3.1416F, -1.4853F, 1.5708F));
        arms_paint.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(226, 160).addBox(-6.0531F, -1.9F, 0.0F, 12.1062F, 3.8F, 0.0F, N), PartPose.offsetAndRotation(9.3F, -5.8F, -28.0F, 0.0F, -1.4382F, -1.5708F));
        arms_paint.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(23, 161).addBox(-5.6089F, -1.9F, 0.0F, 11.2178F, 3.8F, 0.0F, N), PartPose.offsetAndRotation(9.3F, -3.9F, -39.5F, 0.0F, -1.3734F, -1.5708F));
        arms_paint.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(46, 161).addBox(-5.7079F, -1.9F, 0.0F, 11.4158F, 3.8F, 0.0F, N), PartPose.offsetAndRotation(9.3F, 2.7F, -2.3F, 0.0F, -1.5182F, 1.5708F));
        arms_paint.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(87, 157).addBox(-7.0064F, -1.9F, 0.0F, 14.0129F, 3.8F, 0.0F, N), PartPose.offsetAndRotation(9.3F, 2.1F, -15.0F, 0.0F, -1.528F, 1.5708F));
        arms_paint.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(251, 160).addBox(-6.0075F, -1.9F, 0.0F, 12.015F, 3.8F, 0.0F, N), PartPose.offsetAndRotation(9.3F, 2.1F, -28.0F, -3.1416F, -1.5208F, -1.5708F));
        arms_paint.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(69, 161).addBox(-5.5036F, -1.9F, 0.0F, 11.0073F, 3.8F, 0.0F, N), PartPose.offsetAndRotation(9.3F, 2.6F, -39.5F, -3.1416F, -1.5344F, -1.5708F));
        arms_paint.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(498, 85).addBox(-1.0718F, -4.0F, -2.1F, 2.1436F, 4.0F, 4.2F, D), PartPose.offsetAndRotation(9.3F, 0.0F, 0.0F, -1.5708F, -1.309F, 1.5708F));
        arms_paint.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(69, 90).addBox(-1.0718F, -4.0F, -2.1F, 2.1436F, 4.0F, 4.2F, D), PartPose.offsetAndRotation(9.3F, 0.0F, 0.0F, -1.5708F, -0.7854F, 1.5708F));
        arms_paint.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(82, 90).addBox(-1.0718F, -4.0F, -2.1F, 2.1436F, 4.0F, 4.2F, D), PartPose.offsetAndRotation(9.3F, 0.0F, 0.0F, -1.5708F, -0.2618F, 1.5708F));
        arms_paint.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(95, 90).addBox(-1.0718F, -4.0F, -2.1F, 2.1436F, 4.0F, 4.2F, D), PartPose.offsetAndRotation(9.3F, 0.0F, 0.0F, -1.5708F, 0.2618F, 1.5708F));
        arms_paint.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(315, 90).addBox(-1.0718F, -4.0F, -2.1F, 2.1436F, 4.0F, 4.2F, D), PartPose.offsetAndRotation(9.3F, 0.0F, 0.0F, -1.5708F, 0.7854F, 1.5708F));
        arms_paint.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(328, 90).addBox(-1.0718F, -4.0F, -2.1F, 2.1436F, 4.0F, 4.2F, D), PartPose.offsetAndRotation(9.3F, 0.0F, 0.0F, -1.5708F, 1.309F, 1.5708F));
        arms_paint.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(108, 91).addBox(-1.0718F, -4.0F, -2.1F, 2.1436F, 4.0F, 4.2F, D), PartPose.offsetAndRotation(9.3F, 0.0F, 0.0F, 1.5708F, 1.309F, -1.5708F));
        arms_paint.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(121, 91).addBox(-1.0718F, -4.0F, -2.1F, 2.1436F, 4.0F, 4.2F, D), PartPose.offsetAndRotation(9.3F, 0.0F, 0.0F, 1.5708F, 0.7854F, -1.5708F));
        arms_paint.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(134, 91).addBox(-1.0718F, -4.0F, -2.1F, 2.1436F, 4.0F, 4.2F, D), PartPose.offsetAndRotation(9.3F, 0.0F, 0.0F, 1.5708F, 0.2618F, -1.5708F));
        arms_paint.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(147, 91).addBox(-1.0718F, -4.0F, -2.1F, 2.1436F, 4.0F, 4.2F, D), PartPose.offsetAndRotation(9.3F, 0.0F, 0.0F, 1.5708F, -0.2618F, -1.5708F));
        arms_paint.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(160, 91).addBox(-1.0718F, -4.0F, -2.1F, 2.1436F, 4.0F, 4.2F, D), PartPose.offsetAndRotation(9.3F, 0.0F, 0.0F, 1.5708F, -0.7854F, -1.5708F));
        arms_paint.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(213, 91).addBox(-1.0718F, -4.0F, -2.1F, 2.1436F, 4.0F, 4.2F, D), PartPose.offsetAndRotation(9.3F, 0.0F, 0.0F, 1.5708F, -1.309F, -1.5708F));
        arms_paint.addOrReplaceChild("r394", CubeListBuilder.create()
            .texOffs(181, 89).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(7.2F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        arms_paint.addOrReplaceChild("r395", CubeListBuilder.create()
            .texOffs(345, 89).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(11.4F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        arms_paint.addOrReplaceChild("r396", CubeListBuilder.create()
            .texOffs(167, 114).addBox(-2.1F, -3.4F, -0.911F, 4.2F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(9.3F, 0.0F, -45.0F, -2.8798F, 0.0F, 3.1416F));
        arms_paint.addOrReplaceChild("r397", CubeListBuilder.create()
            .texOffs(180, 114).addBox(-2.1F, -3.4F, -0.911F, 4.2F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(9.3F, 0.0F, -45.0F, -2.3562F, 0.0F, 3.1416F));
        arms_paint.addOrReplaceChild("r398", CubeListBuilder.create()
            .texOffs(305, 114).addBox(-2.1F, -3.4F, -0.911F, 4.2F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(9.3F, 0.0F, -45.0F, -1.8326F, 0.0F, 3.1416F));
        arms_paint.addOrReplaceChild("r399", CubeListBuilder.create()
            .texOffs(318, 114).addBox(-2.1F, -3.4F, -0.911F, 4.2F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(9.3F, 0.0F, -45.0F, -1.309F, 0.0F, 3.1416F));
        arms_paint.addOrReplaceChild("r400", CubeListBuilder.create()
            .texOffs(331, 114).addBox(-2.1F, -3.4F, -0.911F, 4.2F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(9.3F, 0.0F, -45.0F, -0.7854F, 0.0F, 3.1416F));
        arms_paint.addOrReplaceChild("r401", CubeListBuilder.create()
            .texOffs(344, 114).addBox(-2.1F, -3.4F, -0.911F, 4.2F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(9.3F, 0.0F, -45.0F, -0.2618F, 0.0F, 3.1416F));
        arms_paint.addOrReplaceChild("r402", CubeListBuilder.create()
            .texOffs(357, 114).addBox(-2.1F, -3.4F, -0.911F, 4.2F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(9.3F, 0.0F, -45.0F, 0.2618F, 0.0F, -3.1416F));
        arms_paint.addOrReplaceChild("r403", CubeListBuilder.create()
            .texOffs(370, 114).addBox(-2.1F, -3.4F, -0.911F, 4.2F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(9.3F, 0.0F, -45.0F, 0.7854F, 0.0F, -3.1416F));
        arms_paint.addOrReplaceChild("r404", CubeListBuilder.create()
            .texOffs(383, 114).addBox(-2.1F, -3.4F, -0.911F, 4.2F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(9.3F, 0.0F, -45.0F, 1.309F, 0.0F, -3.1416F));
        arms_paint.addOrReplaceChild("r405", CubeListBuilder.create()
            .texOffs(57, 115).addBox(-2.1F, -3.4F, -0.911F, 4.2F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(9.3F, 0.0F, -45.0F, 1.8326F, 0.0F, -3.1416F));
        arms_paint.addOrReplaceChild("r406", CubeListBuilder.create()
            .texOffs(70, 115).addBox(-2.1F, -3.4F, -0.911F, 4.2F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(9.3F, 0.0F, -45.0F, 2.3562F, 0.0F, -3.1416F));
        arms_paint.addOrReplaceChild("r407", CubeListBuilder.create()
            .texOffs(83, 115).addBox(-2.1F, -3.4F, -0.911F, 4.2F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(9.3F, 0.0F, -45.0F, 2.8798F, 0.0F, -3.1416F));
        arms_paint.addOrReplaceChild("r408", CubeListBuilder.create()
            .texOffs(283, 100).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(7.2F, 0.0F, -45.0F, 0.0F, 1.5708F, 0.0F));
        arms_paint.addOrReplaceChild("r409", CubeListBuilder.create()
            .texOffs(490, 103).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(11.4F, 0.0F, -45.0F, 0.0F, -1.5708F, 0.0F));
        arms_paint.addOrReplaceChild("r410", CubeListBuilder.create()
            .texOffs(488, 134).addBox(-4.0F, -2.5F, 0.0F, 8.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(9.3F, 2.5F, -30.0F, 0.0F, -1.5708F, 0.0F));
        arms_paint.addOrReplaceChild("r411", CubeListBuilder.create()
            .texOffs(231, 100).addBox(-6.2385F, -3.5559F, 0.0F, 12.5706F, 7.7046F, 0.0F, N), PartPose.offsetAndRotation(-11.2F, -0.9F, -2.3F, -1.5708F, 1.4142F, -1.5708F));
        arms_paint.addOrReplaceChild("r412", CubeListBuilder.create()
            .texOffs(402, 80).addBox(-7.3459F, -4.0352F, 0.0F, 14.7175F, 8.3693F, 0.0F, N), PartPose.offsetAndRotation(-11.2F, -1.95F, -15.0F, -1.5708F, 1.4853F, -1.5708F));
        arms_paint.addOrReplaceChild("r413", CubeListBuilder.create()
            .texOffs(213, 82).addBox(-6.5751F, -3.9154F, 0.0F, 13.0842F, 8.3263F, 0.0F, N), PartPose.offsetAndRotation(-11.2F, -1.85F, -28.0F, 1.5708F, 1.4382F, 1.5708F));
        arms_paint.addOrReplaceChild("r414", CubeListBuilder.create()
            .texOffs(172, 106).addBox(-6.2463F, -3.1869F, 0.0F, 12.3161F, 7.2563F, 0.0F, N), PartPose.offsetAndRotation(-11.2F, -0.65F, -39.5F, 1.5708F, 1.3734F, 1.5708F));
        arms_paint.addOrReplaceChild("r415", CubeListBuilder.create()
            .texOffs(257, 100).addBox(-6.3321F, -3.5559F, 0.0F, 12.5706F, 7.7046F, 0.0F, N), PartPose.offsetAndRotation(-7.4F, -0.9F, -2.3F, -1.5708F, -1.4142F, 1.5708F));
        arms_paint.addOrReplaceChild("r416", CubeListBuilder.create()
            .texOffs(315, 81).addBox(-7.3715F, -4.0352F, 0.0F, 14.7175F, 8.3693F, 0.0F, N), PartPose.offsetAndRotation(-7.4F, -1.95F, -15.0F, -1.5708F, -1.4853F, 1.5708F));
        arms_paint.addOrReplaceChild("r417", CubeListBuilder.create()
            .texOffs(240, 82).addBox(-6.5091F, -3.9154F, 0.0F, 13.0842F, 8.3263F, 0.0F, N), PartPose.offsetAndRotation(-7.4F, -1.85F, -28.0F, 1.5708F, -1.4382F, -1.5708F));
        arms_paint.addOrReplaceChild("r418", CubeListBuilder.create()
            .texOffs(335, 106).addBox(-6.0698F, -3.1869F, 0.0F, 12.3161F, 7.2563F, 0.0F, N), PartPose.offsetAndRotation(-7.4F, -0.65F, -39.5F, 1.5708F, -1.3734F, -1.5708F));
        arms_paint.addOrReplaceChild("r419", CubeListBuilder.create()
            .texOffs(446, 160).addBox(-5.7706F, -1.9F, 0.0F, 11.5412F, 3.8F, 0.0F, N), PartPose.offsetAndRotation(-9.3F, -4.5F, -2.3F, -3.1416F, -1.4142F, 1.5708F));
        arms_paint.addOrReplaceChild("r420", CubeListBuilder.create()
            .texOffs(116, 157).addBox(-7.0257F, -1.9F, 0.0F, 14.0513F, 3.8F, 0.0F, N), PartPose.offsetAndRotation(-9.3F, -6.0F, -15.0F, -3.1416F, -1.4853F, 1.5708F));
        arms_paint.addOrReplaceChild("r421", CubeListBuilder.create()
            .texOffs(276, 160).addBox(-6.0531F, -1.9F, 0.0F, 12.1062F, 3.8F, 0.0F, N), PartPose.offsetAndRotation(-9.3F, -5.8F, -28.0F, 0.0F, -1.4382F, -1.5708F));
        arms_paint.addOrReplaceChild("r422", CubeListBuilder.create()
            .texOffs(92, 161).addBox(-5.6089F, -1.9F, 0.0F, 11.2178F, 3.8F, 0.0F, N), PartPose.offsetAndRotation(-9.3F, -3.9F, -39.5F, 0.0F, -1.3734F, -1.5708F));
        arms_paint.addOrReplaceChild("r423", CubeListBuilder.create()
            .texOffs(115, 161).addBox(-5.7079F, -1.9F, 0.0F, 11.4158F, 3.8F, 0.0F, N), PartPose.offsetAndRotation(-9.3F, 2.7F, -2.3F, 0.0F, -1.5182F, 1.5708F));
        arms_paint.addOrReplaceChild("r424", CubeListBuilder.create()
            .texOffs(145, 157).addBox(-7.0064F, -1.9F, 0.0F, 14.0129F, 3.8F, 0.0F, N), PartPose.offsetAndRotation(-9.3F, 2.1F, -15.0F, 0.0F, -1.528F, 1.5708F));
        arms_paint.addOrReplaceChild("r425", CubeListBuilder.create()
            .texOffs(301, 160).addBox(-6.0075F, -1.9F, 0.0F, 12.015F, 3.8F, 0.0F, N), PartPose.offsetAndRotation(-9.3F, 2.1F, -28.0F, 3.1416F, -1.5208F, -1.5708F));
        arms_paint.addOrReplaceChild("r426", CubeListBuilder.create()
            .texOffs(138, 161).addBox(-5.5036F, -1.9F, 0.0F, 11.0073F, 3.8F, 0.0F, N), PartPose.offsetAndRotation(-9.3F, 2.6F, -39.5F, 3.1416F, -1.5344F, -1.5708F));
        arms_paint.addOrReplaceChild("r427", CubeListBuilder.create()
            .texOffs(226, 91).addBox(-1.0718F, -4.0F, -2.1F, 2.1436F, 4.0F, 4.2F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, 0.0F, -1.5708F, -1.309F, 1.5708F));
        arms_paint.addOrReplaceChild("r428", CubeListBuilder.create()
            .texOffs(239, 91).addBox(-1.0718F, -4.0F, -2.1F, 2.1436F, 4.0F, 4.2F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, 0.0F, -1.5708F, -0.7854F, 1.5708F));
        arms_paint.addOrReplaceChild("r429", CubeListBuilder.create()
            .texOffs(252, 91).addBox(-1.0718F, -4.0F, -2.1F, 2.1436F, 4.0F, 4.2F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, 0.0F, -1.5708F, -0.2618F, 1.5708F));
        arms_paint.addOrReplaceChild("r430", CubeListBuilder.create()
            .texOffs(265, 91).addBox(-1.0718F, -4.0F, -2.1F, 2.1436F, 4.0F, 4.2F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, 0.0F, -1.5708F, 0.2618F, 1.5708F));
        arms_paint.addOrReplaceChild("r431", CubeListBuilder.create()
            .texOffs(278, 91).addBox(-1.0718F, -4.0F, -2.1F, 2.1436F, 4.0F, 4.2F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, 0.0F, -1.5708F, 0.7854F, 1.5708F));
        arms_paint.addOrReplaceChild("r432", CubeListBuilder.create()
            .texOffs(291, 91).addBox(-1.0718F, -4.0F, -2.1F, 2.1436F, 4.0F, 4.2F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, 0.0F, -1.5708F, 1.309F, 1.5708F));
        arms_paint.addOrReplaceChild("r433", CubeListBuilder.create()
            .texOffs(468, 94).addBox(-1.0718F, -4.0F, -2.1F, 2.1436F, 4.0F, 4.2F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, 0.0F, 1.5708F, 1.309F, -1.5708F));
        arms_paint.addOrReplaceChild("r434", CubeListBuilder.create()
            .texOffs(481, 94).addBox(-1.0718F, -4.0F, -2.1F, 2.1436F, 4.0F, 4.2F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, 0.0F, 1.5708F, 0.7854F, -1.5708F));
        arms_paint.addOrReplaceChild("r435", CubeListBuilder.create()
            .texOffs(494, 94).addBox(-1.0718F, -4.0F, -2.1F, 2.1436F, 4.0F, 4.2F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, 0.0F, 1.5708F, 0.2618F, -1.5708F));
        arms_paint.addOrReplaceChild("r436", CubeListBuilder.create()
            .texOffs(426, 95).addBox(-1.0718F, -4.0F, -2.1F, 2.1436F, 4.0F, 4.2F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, 0.0F, 1.5708F, -0.2618F, -1.5708F));
        arms_paint.addOrReplaceChild("r437", CubeListBuilder.create()
            .texOffs(439, 95).addBox(-1.0718F, -4.0F, -2.1F, 2.1436F, 4.0F, 4.2F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, 0.0F, 1.5708F, -0.7854F, -1.5708F));
        arms_paint.addOrReplaceChild("r438", CubeListBuilder.create()
            .texOffs(452, 95).addBox(-1.0718F, -4.0F, -2.1F, 2.1436F, 4.0F, 4.2F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, 0.0F, 1.5708F, -1.309F, -1.5708F));
        arms_paint.addOrReplaceChild("r439", CubeListBuilder.create()
            .texOffs(362, 89).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(-7.2F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        arms_paint.addOrReplaceChild("r440", CubeListBuilder.create()
            .texOffs(379, 89).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(-11.4F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        arms_paint.addOrReplaceChild("r441", CubeListBuilder.create()
            .texOffs(96, 115).addBox(-2.1F, -3.4F, -0.911F, 4.2F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, -45.0F, -2.8798F, 0.0F, 3.1416F));
        arms_paint.addOrReplaceChild("r442", CubeListBuilder.create()
            .texOffs(109, 115).addBox(-2.1F, -3.4F, -0.911F, 4.2F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, -45.0F, -2.3562F, 0.0F, 3.1416F));
        arms_paint.addOrReplaceChild("r443", CubeListBuilder.create()
            .texOffs(122, 115).addBox(-2.1F, -3.4F, -0.911F, 4.2F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, -45.0F, -1.8326F, 0.0F, 3.1416F));
        arms_paint.addOrReplaceChild("r444", CubeListBuilder.create()
            .texOffs(135, 115).addBox(-2.1F, -3.4F, -0.911F, 4.2F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, -45.0F, -1.309F, 0.0F, 3.1416F));
        arms_paint.addOrReplaceChild("r445", CubeListBuilder.create()
            .texOffs(148, 115).addBox(-2.1F, -3.4F, -0.911F, 4.2F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, -45.0F, -0.7854F, 0.0F, 3.1416F));
        arms_paint.addOrReplaceChild("r446", CubeListBuilder.create()
            .texOffs(193, 115).addBox(-2.1F, -3.4F, -0.911F, 4.2F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, -45.0F, -0.2618F, 0.0F, 3.1416F));
        arms_paint.addOrReplaceChild("r447", CubeListBuilder.create()
            .texOffs(206, 115).addBox(-2.1F, -3.4F, -0.911F, 4.2F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, -45.0F, 0.2618F, 0.0F, -3.1416F));
        arms_paint.addOrReplaceChild("r448", CubeListBuilder.create()
            .texOffs(219, 115).addBox(-2.1F, -3.4F, -0.911F, 4.2F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, -45.0F, 0.7854F, 0.0F, -3.1416F));
        arms_paint.addOrReplaceChild("r449", CubeListBuilder.create()
            .texOffs(232, 115).addBox(-2.1F, -3.4F, -0.911F, 4.2F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, -45.0F, 1.309F, 0.0F, -3.1416F));
        arms_paint.addOrReplaceChild("r450", CubeListBuilder.create()
            .texOffs(478, 117).addBox(-2.1F, -3.4F, -0.911F, 4.2F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, -45.0F, 1.8326F, 0.0F, -3.1416F));
        arms_paint.addOrReplaceChild("r451", CubeListBuilder.create()
            .texOffs(491, 117).addBox(-2.1F, -3.4F, -0.911F, 4.2F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, -45.0F, 2.3562F, 0.0F, -3.1416F));
        arms_paint.addOrReplaceChild("r452", CubeListBuilder.create()
            .texOffs(417, 118).addBox(-2.1F, -3.4F, -0.911F, 4.2F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, -45.0F, 2.8798F, 0.0F, -3.1416F));
        arms_paint.addOrReplaceChild("r453", CubeListBuilder.create()
            .texOffs(449, 104).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(-7.2F, 0.0F, -45.0F, 0.0F, -1.5708F, 0.0F));
        arms_paint.addOrReplaceChild("r454", CubeListBuilder.create()
            .texOffs(360, 106).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(-11.4F, 0.0F, -45.0F, 0.0F, 1.5708F, 0.0F));
        arms_paint.addOrReplaceChild("r455", CubeListBuilder.create()
            .texOffs(306, 135).addBox(-4.0F, -2.5F, 0.0F, 8.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(-9.3F, 2.5F, -30.0F, 0.0F, 1.5708F, 0.0F));
        arms_paint.addOrReplaceChild("r456", CubeListBuilder.create()
            .texOffs(0, 131).addBox(-7.6F, -3.0F, -0.8038F, 15.2F, 3.0F, 1.6077F, D), PartPose.offsetAndRotation(0.0F, -2.0F, -27.0F, -2.8798F, 0.0F, 3.1416F));
        arms_paint.addOrReplaceChild("r457", CubeListBuilder.create()
            .texOffs(34, 131).addBox(-7.6F, -3.0F, -0.8038F, 15.2F, 3.0F, 1.6077F, D), PartPose.offsetAndRotation(0.0F, -2.0F, -27.0F, -2.3562F, 0.0F, 3.1416F));
        arms_paint.addOrReplaceChild("r458", CubeListBuilder.create()
            .texOffs(68, 131).addBox(-7.6F, -3.0F, -0.8038F, 15.2F, 3.0F, 1.6077F, D), PartPose.offsetAndRotation(0.0F, -2.0F, -27.0F, -1.8326F, 0.0F, 3.1416F));
        arms_paint.addOrReplaceChild("r459", CubeListBuilder.create()
            .texOffs(102, 131).addBox(-7.6F, -3.0F, -0.8038F, 15.2F, 3.0F, 1.6077F, D), PartPose.offsetAndRotation(0.0F, -2.0F, -27.0F, -1.309F, 0.0F, 3.1416F));
        arms_paint.addOrReplaceChild("r460", CubeListBuilder.create()
            .texOffs(136, 131).addBox(-7.6F, -3.0F, -0.8038F, 15.2F, 3.0F, 1.6077F, D), PartPose.offsetAndRotation(0.0F, -2.0F, -27.0F, -0.7854F, 0.0F, 3.1416F));
        arms_paint.addOrReplaceChild("r461", CubeListBuilder.create()
            .texOffs(170, 131).addBox(-7.6F, -3.0F, -0.8038F, 15.2F, 3.0F, 1.6077F, D), PartPose.offsetAndRotation(0.0F, -2.0F, -27.0F, -0.2618F, 0.0F, 3.1416F));
        arms_paint.addOrReplaceChild("r462", CubeListBuilder.create()
            .texOffs(386, 134).addBox(-7.6F, -3.0F, -0.8038F, 15.2F, 3.0F, 1.6077F, D), PartPose.offsetAndRotation(0.0F, -2.0F, -27.0F, 0.2618F, 0.0F, -3.1416F));
        arms_paint.addOrReplaceChild("r463", CubeListBuilder.create()
            .texOffs(420, 134).addBox(-7.6F, -3.0F, -0.8038F, 15.2F, 3.0F, 1.6077F, D), PartPose.offsetAndRotation(0.0F, -2.0F, -27.0F, 0.7854F, 0.0F, -3.1416F));
        arms_paint.addOrReplaceChild("r464", CubeListBuilder.create()
            .texOffs(454, 134).addBox(-7.6F, -3.0F, -0.8038F, 15.2F, 3.0F, 1.6077F, D), PartPose.offsetAndRotation(0.0F, -2.0F, -27.0F, 1.309F, 0.0F, -3.1416F));
        arms_paint.addOrReplaceChild("r465", CubeListBuilder.create()
            .texOffs(204, 135).addBox(-7.6F, -3.0F, -0.8038F, 15.2F, 3.0F, 1.6077F, D), PartPose.offsetAndRotation(0.0F, -2.0F, -27.0F, 1.8326F, 0.0F, -3.1416F));
        arms_paint.addOrReplaceChild("r466", CubeListBuilder.create()
            .texOffs(238, 135).addBox(-7.6F, -3.0F, -0.8038F, 15.2F, 3.0F, 1.6077F, D), PartPose.offsetAndRotation(0.0F, -2.0F, -27.0F, 2.3562F, 0.0F, -3.1416F));
        arms_paint.addOrReplaceChild("r467", CubeListBuilder.create()
            .texOffs(272, 135).addBox(-7.6F, -3.0F, -0.8038F, 15.2F, 3.0F, 1.6077F, D), PartPose.offsetAndRotation(0.0F, -2.0F, -27.0F, 2.8798F, 0.0F, -3.1416F));
        arms_paint.addOrReplaceChild("r468", CubeListBuilder.create()
            .texOffs(225, 108).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(7.6F, -2.0F, -27.0F, 0.0F, -1.5708F, 0.0F));
        arms_paint.addOrReplaceChild("r469", CubeListBuilder.create()
            .texOffs(238, 108).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(-7.6F, -2.0F, -27.0F, 0.0F, 1.5708F, 0.0F));
    }

    private static void bucket(PartDefinition root) {
        PartDefinition bucket = root.addOrReplaceChild("bucket", CubeListBuilder.create()
            .texOffs(460, 124).addBox(9.5F, 5.4F, -23.0F, 18.8F, 1.0F, 3.6F, NSEDU)
            .texOffs(414, 124).addBox(-9.5F, 5.4F, -23.0F, 19.0F, 1.0F, 3.6F, NSDU)
            .texOffs(232, 125).addBox(-28.3F, 5.4F, -23.0F, 18.8F, 1.0F, 3.6F, NSWDU), PartPose.offsetAndRotation(0.0F, 11.6F, -51.0086F, -0.733F, 0.0F, 0.0F));
        bucket.addOrReplaceChild("r470", CubeListBuilder.create()
            .texOffs(156, 188).addBox(-12.8332F, -0.9737F, 0.0F, 25.0599F, 2.0112F, 0.0F, N), PartPose.offsetAndRotation(28.12F, -4.8F, -15.0F, 1.5708F, -0.4993F, -1.5708F));
        bucket.addOrReplaceChild("r471", CubeListBuilder.create()
            .texOffs(494, 111).addBox(-74.2086F, -10.0F, -28.3F, 5.2F, 3.8F, 1.4F, CubeDeformation.NONE)
            .texOffs(403, 113).addBox(-74.2086F, -10.0F, 26.9F, 5.2F, 3.8F, 1.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 12.4F, 51.0086F, 0.0F, -1.5708F, 0.0F));
        bucket.addOrReplaceChild("r472", CubeListBuilder.create()
            .texOffs(207, 188).addBox(-12.2267F, -0.9737F, 0.0F, 25.0599F, 2.0112F, 0.0F, N), PartPose.offsetAndRotation(-28.12F, -4.8F, -15.0F, 1.5708F, 0.4993F, 1.5708F));
        bucket.addOrReplaceChild("r473", CubeListBuilder.create()
            .texOffs(381, 194).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(4.0F, -11.0F, 1.0F, 0.0F, -1.5708F, 0.0F));
        bucket.addOrReplaceChild("r474", CubeListBuilder.create()
            .texOffs(386, 194).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-4.0F, -11.0F, 1.0F, 0.0F, 1.5708F, 0.0F));
        bucket.addOrReplaceChild("r475", CubeListBuilder.create()
            .texOffs(11, 120).addBox(24.2F, 72.6086F, -7.2F, 2.0F, 3.8F, 1.5F, CubeDeformation.NONE)
            .texOffs(18, 120).addBox(17.0F, 72.6086F, -7.2F, 2.0F, 3.8F, 1.5F, CubeDeformation.NONE)
            .texOffs(25, 120).addBox(9.8F, 72.6086F, -7.2F, 2.0F, 3.8F, 1.5F, CubeDeformation.NONE)
            .texOffs(32, 120).addBox(2.6F, 72.6086F, -7.2F, 2.0F, 3.8F, 1.5F, CubeDeformation.NONE)
            .texOffs(39, 120).addBox(-4.6F, 72.6086F, -7.2F, 2.0F, 3.8F, 1.5F, CubeDeformation.NONE)
            .texOffs(46, 120).addBox(-11.8F, 72.6086F, -7.2F, 2.0F, 3.8F, 1.5F, CubeDeformation.NONE)
            .texOffs(161, 120).addBox(-19.0F, 72.6086F, -7.2F, 2.0F, 3.8F, 1.5F, CubeDeformation.NONE)
            .texOffs(168, 120).addBox(-26.2F, 72.6086F, -7.2F, 2.0F, 3.8F, 1.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 12.4F, 51.0086F, -1.5708F, 0.0F, 0.0F));
        PartDefinition bucket_detail = bucket.addOrReplaceChild("detail", CubeListBuilder.create(), PartPose.ZERO);
        bucket_detail.addOrReplaceChild("r476", CubeListBuilder.create()
            .texOffs(216, 207).addBox(-4.0F, -1.2F, -0.39F, 8.0F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 1.0F, -2.8274F, 0.0F, 3.1416F));
        bucket_detail.addOrReplaceChild("r477", CubeListBuilder.create()
            .texOffs(234, 207).addBox(-4.0F, -1.2F, -0.39F, 8.0F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 1.0F, -2.1991F, 0.0F, 3.1416F));
        bucket_detail.addOrReplaceChild("r478", CubeListBuilder.create()
            .texOffs(252, 207).addBox(-4.0F, -1.2F, -0.39F, 8.0F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 1.0F, -1.5708F, 0.0F, 3.1416F));
        bucket_detail.addOrReplaceChild("r479", CubeListBuilder.create()
            .texOffs(270, 207).addBox(-4.0F, -1.2F, -0.39F, 8.0F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 1.0F, -0.9425F, 0.0F, 3.1416F));
        bucket_detail.addOrReplaceChild("r480", CubeListBuilder.create()
            .texOffs(288, 207).addBox(-4.0F, -1.2F, -0.39F, 8.0F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 1.0F, -0.3142F, 0.0F, 3.1416F));
        bucket_detail.addOrReplaceChild("r481", CubeListBuilder.create()
            .texOffs(306, 207).addBox(-4.0F, -1.2F, -0.39F, 8.0F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 1.0F, 0.3142F, 0.0F, -3.1416F));
        bucket_detail.addOrReplaceChild("r482", CubeListBuilder.create()
            .texOffs(324, 207).addBox(-4.0F, -1.2F, -0.39F, 8.0F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 1.0F, 0.9425F, 0.0F, -3.1416F));
        bucket_detail.addOrReplaceChild("r483", CubeListBuilder.create()
            .texOffs(342, 207).addBox(-4.0F, -1.2F, -0.39F, 8.0F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 1.0F, 1.5708F, 0.0F, -3.1416F));
        bucket_detail.addOrReplaceChild("r484", CubeListBuilder.create()
            .texOffs(360, 207).addBox(-4.0F, -1.2F, -0.39F, 8.0F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 1.0F, 2.1991F, 0.0F, -3.1416F));
        bucket_detail.addOrReplaceChild("r485", CubeListBuilder.create()
            .texOffs(378, 207).addBox(-4.0F, -1.2F, -0.39F, 8.0F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 1.0F, 2.8274F, 0.0F, -3.1416F));
        bucket_detail.addOrReplaceChild("r486", CubeListBuilder.create()
            .texOffs(391, 194).addBox(24.55F, 76.2086F, -6.8F, 1.3F, 1.8F, 0.8F, NSWEU)
            .texOffs(396, 194).addBox(17.35F, 76.2086F, -6.8F, 1.3F, 1.8F, 0.8F, NSWEU)
            .texOffs(401, 194).addBox(10.15F, 76.2086F, -6.8F, 1.3F, 1.8F, 0.8F, NSWEU)
            .texOffs(406, 194).addBox(2.95F, 76.2086F, -6.8F, 1.3F, 1.8F, 0.8F, NSWEU)
            .texOffs(411, 194).addBox(-4.25F, 76.2086F, -6.8F, 1.3F, 1.8F, 0.8F, NSWEU)
            .texOffs(416, 194).addBox(-11.45F, 76.2086F, -6.8F, 1.3F, 1.8F, 0.8F, NSWEU)
            .texOffs(421, 194).addBox(-18.65F, 76.2086F, -6.8F, 1.3F, 1.8F, 0.8F, NSWEU)
            .texOffs(426, 194).addBox(-25.85F, 76.2086F, -6.8F, 1.3F, 1.8F, 0.8F, NSWEU), PartPose.offsetAndRotation(0.0F, 12.4F, 51.0086F, -1.5708F, 0.0F, 0.0F));
    }

    private static void bucketPaint(PartDefinition root) {
        PartDefinition bucket_paint = root.addOrReplaceChild("bucket_paint", CubeListBuilder.create()
            .texOffs(277, 125).addBox(9.25F, -17.0F, -11.6F, 18.75F, 1.8F, 2.6F, NSEDU)
            .texOffs(320, 125).addBox(-9.25F, -17.0F, -11.6F, 18.5F, 1.8F, 2.6F, NSDU)
            .texOffs(363, 125).addBox(-28.0F, -17.0F, -11.6F, 18.75F, 1.8F, 2.6F, NSWDU), PartPose.offsetAndRotation(0.0F, 11.6F, -51.0086F, -0.733F, 0.0F, 0.0F));
        bucket_paint.addOrReplaceChild("r487", CubeListBuilder.create()
            .texOffs(421, 112).addBox(-14.0F, -2.6627F, 0.0F, 28.0F, 5.3254F, 0.06F, NS), PartPose.offsetAndRotation(14.0F, -14.5F, -7.8F, 2.1692F, 0.0F, 3.1416F));
        bucket_paint.addOrReplaceChild("r488", CubeListBuilder.create()
            .texOffs(0, 114).addBox(-14.0F, -2.6627F, 0.0F, 28.0F, 5.3254F, 0.06F, NS), PartPose.offsetAndRotation(-14.0F, -14.5F, -7.8F, 2.1692F, 0.0F, 3.1416F));
        bucket_paint.addOrReplaceChild("r489", CubeListBuilder.create()
            .texOffs(0, 107).addBox(-14.0F, -3.1321F, 0.0F, 28.0F, 6.2642F, 0.06F, NS), PartPose.offsetAndRotation(14.0F, -10.0F, -4.7F, 2.8501F, 0.0F, 3.1416F));
        bucket_paint.addOrReplaceChild("r490", CubeListBuilder.create()
            .texOffs(57, 108).addBox(-14.0F, -3.1321F, 0.0F, 28.0F, 6.2642F, 0.06F, NS), PartPose.offsetAndRotation(-14.0F, -10.0F, -4.7F, 2.8501F, 0.0F, 3.1416F));
        bucket_paint.addOrReplaceChild("r491", CubeListBuilder.create()
            .texOffs(341, 98).addBox(-14.0F, -3.5F, 0.0F, 28.0F, 7.0F, 0.06F, NS), PartPose.offsetAndRotation(14.0F, -3.5F, -3.8F, -3.1416F, 0.0F, -3.1416F));
        bucket_paint.addOrReplaceChild("r492", CubeListBuilder.create()
            .texOffs(0, 99).addBox(-14.0F, -3.5F, 0.0F, 28.0F, 7.0F, 0.06F, NS), PartPose.offsetAndRotation(-14.0F, -3.5F, -3.8F, -3.1416F, 0.0F, -3.1416F));
        bucket_paint.addOrReplaceChild("r493", CubeListBuilder.create()
            .texOffs(245, 120).addBox(-14.0F, -2.2472F, 0.0F, 28.0F, 4.4944F, 0.06F, NS), PartPose.offsetAndRotation(14.0F, 2.1F, -4.6F, -2.7776F, 0.0F, -3.1416F));
        bucket_paint.addOrReplaceChild("r494", CubeListBuilder.create()
            .texOffs(302, 120).addBox(-14.0F, -2.2472F, 0.0F, 28.0F, 4.4944F, 0.06F, NS), PartPose.offsetAndRotation(-14.0F, 2.1F, -4.6F, -2.7776F, 0.0F, -3.1416F));
        bucket_paint.addOrReplaceChild("r495", CubeListBuilder.create()
            .texOffs(53, 121).addBox(-14.0F, -2.0125F, 0.0F, 28.0F, 4.0249F, 0.06F, NS), PartPose.offsetAndRotation(14.0F, 5.1F, -7.2F, -2.0344F, 0.0F, -3.1416F));
        bucket_paint.addOrReplaceChild("r496", CubeListBuilder.create()
            .texOffs(175, 121).addBox(-14.0F, -2.0125F, 0.0F, 28.0F, 4.0249F, 0.06F, NS), PartPose.offsetAndRotation(-14.0F, 5.1F, -7.2F, -2.0344F, 0.0F, -3.1416F));
        bucket_paint.addOrReplaceChild("r497", CubeListBuilder.create()
            .texOffs(20, 27).addBox(-14.0F, -6.5F, 0.0F, 28.0F, 13.0F, 0.06F, NS), PartPose.offsetAndRotation(14.0F, 6.0F, -15.5F, 1.5708F, 0.0F, 0.0F));
        bucket_paint.addOrReplaceChild("r498", CubeListBuilder.create()
            .texOffs(20, 41).addBox(-14.0F, -6.5F, 0.0F, 28.0F, 13.0F, 0.06F, NS), PartPose.offsetAndRotation(-14.0F, 6.0F, -15.5F, 1.5708F, 0.0F, 0.0F));
        bucket_paint.addOrReplaceChild("r499", CubeListBuilder.create()
            .texOffs(186, 44).addBox(-14.2082F, -7.6114F, 0.0F, 25.0599F, 13.7111F, 0.06F, NS), PartPose.offsetAndRotation(28.0F, -2.8286F, -8.5143F, 1.5708F, -0.4993F, -1.5708F));
        bucket_paint.addOrReplaceChild("r500", CubeListBuilder.create()
            .texOffs(198, 89).addBox(-54.8086F, -16.8F, -6.8F, 6.2F, 7.6F, 1.2F, CubeDeformation.NONE)
            .texOffs(396, 89).addBox(-54.8086F, -16.8F, -13.0F, 6.2F, 7.6F, 1.2F, CubeDeformation.NONE)
            .texOffs(403, 106).addBox(-55.3086F, -25.6F, -3.6F, 7.3F, 4.8F, 1.2F, CubeDeformation.NONE)
            .texOffs(411, 89).addBox(-54.8086F, -16.8F, 5.6F, 6.2F, 7.6F, 1.2F, CubeDeformation.NONE)
            .texOffs(54, 90).addBox(-54.8086F, -16.8F, 11.8F, 6.2F, 7.6F, 1.2F, CubeDeformation.NONE)
            .texOffs(149, 108).addBox(-55.3086F, -25.6F, 2.4F, 7.3F, 4.8F, 1.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 12.4F, 51.0086F, 0.0F, -1.5708F, 0.0F));
        bucket_paint.addOrReplaceChild("r501", CubeListBuilder.create()
            .texOffs(237, 46).addBox(-10.8517F, -7.6114F, 0.0F, 25.0599F, 13.7111F, 0.06F, NS), PartPose.offsetAndRotation(-28.0F, -2.8286F, -8.5143F, 1.5708F, 0.4993F, 1.5708F));
    }

    private static void cylA(PartDefinition root) {
        PartDefinition cyl_a = root.addOrReplaceChild("cyl_a", CubeListBuilder.create()
            .texOffs(423, 139).addBox(7.05F, -2.25F, -20.0F, 4.5F, 4.5F, 0.0F, N)
            .texOffs(157, 136).addBox(6.8F, -2.5F, -20.2F, 5.0F, 5.0F, 0.0F, N)
            .texOffs(441, 139).addBox(-11.55F, -2.25F, -20.0F, 4.5F, 4.5F, 0.0F, N)
            .texOffs(177, 136).addBox(-11.8F, -2.5F, -20.2F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 4.0F, -4.0F, 0.0338F, 0.0F, 0.0F));
        cyl_a.addOrReplaceChild("r502", CubeListBuilder.create()
            .texOffs(61, 145).addBox(-14.25F, -2.0F, -0.6498F, 28.5F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(9.3F, 0.0F, -5.75F, 0.3142F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r503", CubeListBuilder.create()
            .texOffs(121, 145).addBox(-14.25F, -2.0F, -0.6498F, 28.5F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(9.3F, 0.0F, -5.75F, 0.9425F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r504", CubeListBuilder.create()
            .texOffs(181, 148).addBox(-14.25F, -2.0F, -0.6498F, 28.5F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(9.3F, 0.0F, -5.75F, 1.5708F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r505", CubeListBuilder.create()
            .texOffs(241, 148).addBox(-14.25F, -2.0F, -0.6498F, 28.5F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(9.3F, 0.0F, -5.75F, 2.1991F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r506", CubeListBuilder.create()
            .texOffs(301, 148).addBox(-14.25F, -2.0F, -0.6498F, 28.5F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(9.3F, 0.0F, -5.75F, 2.8274F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r507", CubeListBuilder.create()
            .texOffs(361, 148).addBox(-14.25F, -2.0F, -0.6498F, 28.5F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(9.3F, 0.0F, -5.75F, -2.8274F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r508", CubeListBuilder.create()
            .texOffs(421, 148).addBox(-14.25F, -2.0F, -0.6498F, 28.5F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(9.3F, 0.0F, -5.75F, -2.1991F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r509", CubeListBuilder.create()
            .texOffs(0, 149).addBox(-14.25F, -2.0F, -0.6498F, 28.5F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(9.3F, 0.0F, -5.75F, -1.5708F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r510", CubeListBuilder.create()
            .texOffs(60, 149).addBox(-14.25F, -2.0F, -0.6498F, 28.5F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(9.3F, 0.0F, -5.75F, -0.9425F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r511", CubeListBuilder.create()
            .texOffs(120, 149).addBox(-14.25F, -2.0F, -0.6498F, 28.5F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(9.3F, 0.0F, -5.75F, -0.3142F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r512", CubeListBuilder.create()
            .texOffs(414, 139).addBox(-2.25F, -2.25F, 0.0F, 4.5F, 4.5F, 0.0F, N), PartPose.offsetAndRotation(9.3F, 0.0F, 8.5F, 3.1416F, 0.0F, 3.1416F));
        cyl_a.addOrReplaceChild("r513", CubeListBuilder.create()
            .texOffs(471, 172).addBox(-0.7636F, -2.35F, -0.8F, 1.5271F, 2.35F, 1.6F, D), PartPose.offsetAndRotation(9.3F, 0.0F, -19.4F, 0.0F, 0.0F, 0.3142F));
        cyl_a.addOrReplaceChild("r514", CubeListBuilder.create()
            .texOffs(478, 172).addBox(-0.7636F, -2.35F, -0.8F, 1.5271F, 2.35F, 1.6F, D), PartPose.offsetAndRotation(9.3F, 0.0F, -19.4F, 0.0F, 0.0F, 0.9425F));
        cyl_a.addOrReplaceChild("r515", CubeListBuilder.create()
            .texOffs(485, 172).addBox(-0.7636F, -2.35F, -0.8F, 1.5271F, 2.35F, 1.6F, D), PartPose.offsetAndRotation(9.3F, 0.0F, -19.4F, 0.0F, 0.0F, 1.5708F));
        cyl_a.addOrReplaceChild("r516", CubeListBuilder.create()
            .texOffs(492, 172).addBox(-0.7636F, -2.35F, -0.8F, 1.5271F, 2.35F, 1.6F, D), PartPose.offsetAndRotation(9.3F, 0.0F, -19.4F, 0.0F, 0.0F, 2.1991F));
        cyl_a.addOrReplaceChild("r517", CubeListBuilder.create()
            .texOffs(499, 172).addBox(-0.7636F, -2.35F, -0.8F, 1.5271F, 2.35F, 1.6F, D), PartPose.offsetAndRotation(9.3F, 0.0F, -19.4F, 0.0F, 0.0F, 2.8274F));
        cyl_a.addOrReplaceChild("r518", CubeListBuilder.create()
            .texOffs(0, 173).addBox(-0.7636F, -2.35F, -0.8F, 1.5271F, 2.35F, 1.6F, D), PartPose.offsetAndRotation(9.3F, 0.0F, -19.4F, 0.0F, 0.0F, -2.8274F));
        cyl_a.addOrReplaceChild("r519", CubeListBuilder.create()
            .texOffs(7, 173).addBox(-0.7636F, -2.35F, -0.8F, 1.5271F, 2.35F, 1.6F, D), PartPose.offsetAndRotation(9.3F, 0.0F, -19.4F, 0.0F, 0.0F, -2.1991F));
        cyl_a.addOrReplaceChild("r520", CubeListBuilder.create()
            .texOffs(14, 173).addBox(-0.7636F, -2.35F, -0.8F, 1.5271F, 2.35F, 1.6F, D), PartPose.offsetAndRotation(9.3F, 0.0F, -19.4F, 0.0F, 0.0F, -1.5708F));
        cyl_a.addOrReplaceChild("r521", CubeListBuilder.create()
            .texOffs(21, 173).addBox(-0.7636F, -2.35F, -0.8F, 1.5271F, 2.35F, 1.6F, D), PartPose.offsetAndRotation(9.3F, 0.0F, -19.4F, 0.0F, 0.0F, -0.9425F));
        cyl_a.addOrReplaceChild("r522", CubeListBuilder.create()
            .texOffs(28, 173).addBox(-0.7636F, -2.35F, -0.8F, 1.5271F, 2.35F, 1.6F, D), PartPose.offsetAndRotation(9.3F, 0.0F, -19.4F, 0.0F, 0.0F, -0.3142F));
        cyl_a.addOrReplaceChild("r523", CubeListBuilder.create()
            .texOffs(147, 136).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(9.3F, 0.0F, -18.6F, 3.1416F, 0.0F, 3.1416F));
        cyl_a.addOrReplaceChild("r524", CubeListBuilder.create()
            .texOffs(351, 168).addBox(-1.8F, -1.9F, -0.787F, 3.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(9.3F, 0.0F, 0.0F, -2.7489F, 0.0F, 3.1416F));
        cyl_a.addOrReplaceChild("r525", CubeListBuilder.create()
            .texOffs(362, 168).addBox(-1.8F, -1.9F, -0.787F, 3.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(9.3F, 0.0F, 0.0F, -1.9635F, 0.0F, 3.1416F));
        cyl_a.addOrReplaceChild("r526", CubeListBuilder.create()
            .texOffs(373, 168).addBox(-1.8F, -1.9F, -0.787F, 3.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(9.3F, 0.0F, 0.0F, -1.1781F, 0.0F, 3.1416F));
        cyl_a.addOrReplaceChild("r527", CubeListBuilder.create()
            .texOffs(384, 168).addBox(-1.8F, -1.9F, -0.787F, 3.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(9.3F, 0.0F, 0.0F, -0.3927F, 0.0F, 3.1416F));
        cyl_a.addOrReplaceChild("r528", CubeListBuilder.create()
            .texOffs(395, 168).addBox(-1.8F, -1.9F, -0.787F, 3.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(9.3F, 0.0F, 0.0F, 0.3927F, 0.0F, -3.1416F));
        cyl_a.addOrReplaceChild("r529", CubeListBuilder.create()
            .texOffs(406, 168).addBox(-1.8F, -1.9F, -0.787F, 3.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(9.3F, 0.0F, 0.0F, 1.1781F, 0.0F, -3.1416F));
        cyl_a.addOrReplaceChild("r530", CubeListBuilder.create()
            .texOffs(417, 168).addBox(-1.8F, -1.9F, -0.787F, 3.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(9.3F, 0.0F, 0.0F, 1.9635F, 0.0F, -3.1416F));
        cyl_a.addOrReplaceChild("r531", CubeListBuilder.create()
            .texOffs(428, 168).addBox(-1.8F, -1.9F, -0.787F, 3.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(9.3F, 0.0F, 0.0F, 2.7489F, 0.0F, -3.1416F));
        cyl_a.addOrReplaceChild("r532", CubeListBuilder.create()
            .texOffs(363, 172).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(11.1F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r533", CubeListBuilder.create()
            .texOffs(371, 172).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(7.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r534", CubeListBuilder.create()
            .texOffs(260, 205).addBox(-8.0F, -0.28F, -0.28F, 16.0F, 0.56F, 0.56F, CubeDeformation.NONE), PartPose.offsetAndRotation(9.3F, -2.5F, -10.0F, 0.0F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r535", CubeListBuilder.create()
            .texOffs(180, 152).addBox(-14.25F, -2.0F, -0.6498F, 28.5F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, -5.75F, 0.3142F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r536", CubeListBuilder.create()
            .texOffs(240, 152).addBox(-14.25F, -2.0F, -0.6498F, 28.5F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, -5.75F, 0.9425F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r537", CubeListBuilder.create()
            .texOffs(300, 152).addBox(-14.25F, -2.0F, -0.6498F, 28.5F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, -5.75F, 1.5708F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r538", CubeListBuilder.create()
            .texOffs(360, 152).addBox(-14.25F, -2.0F, -0.6498F, 28.5F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, -5.75F, 2.1991F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r539", CubeListBuilder.create()
            .texOffs(420, 152).addBox(-14.25F, -2.0F, -0.6498F, 28.5F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, -5.75F, 2.8274F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r540", CubeListBuilder.create()
            .texOffs(0, 153).addBox(-14.25F, -2.0F, -0.6498F, 28.5F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, -5.75F, -2.8274F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r541", CubeListBuilder.create()
            .texOffs(60, 153).addBox(-14.25F, -2.0F, -0.6498F, 28.5F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, -5.75F, -2.1991F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r542", CubeListBuilder.create()
            .texOffs(120, 153).addBox(-14.25F, -2.0F, -0.6498F, 28.5F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, -5.75F, -1.5708F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r543", CubeListBuilder.create()
            .texOffs(180, 156).addBox(-14.25F, -2.0F, -0.6498F, 28.5F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, -5.75F, -0.9425F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r544", CubeListBuilder.create()
            .texOffs(240, 156).addBox(-14.25F, -2.0F, -0.6498F, 28.5F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, -5.75F, -0.3142F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r545", CubeListBuilder.create()
            .texOffs(432, 139).addBox(-2.25F, -2.25F, 0.0F, 4.5F, 4.5F, 0.0F, N), PartPose.offsetAndRotation(-9.3F, 0.0F, 8.5F, 3.1416F, 0.0F, 3.1416F));
        cyl_a.addOrReplaceChild("r546", CubeListBuilder.create()
            .texOffs(35, 173).addBox(-0.7636F, -2.35F, -0.8F, 1.5271F, 2.35F, 1.6F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, -19.4F, 0.0F, 0.0F, 0.3142F));
        cyl_a.addOrReplaceChild("r547", CubeListBuilder.create()
            .texOffs(42, 173).addBox(-0.7636F, -2.35F, -0.8F, 1.5271F, 2.35F, 1.6F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, -19.4F, 0.0F, 0.0F, 0.9425F));
        cyl_a.addOrReplaceChild("r548", CubeListBuilder.create()
            .texOffs(49, 173).addBox(-0.7636F, -2.35F, -0.8F, 1.5271F, 2.35F, 1.6F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, -19.4F, 0.0F, 0.0F, 1.5708F));
        cyl_a.addOrReplaceChild("r549", CubeListBuilder.create()
            .texOffs(56, 173).addBox(-0.7636F, -2.35F, -0.8F, 1.5271F, 2.35F, 1.6F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, -19.4F, 0.0F, 0.0F, 2.1991F));
        cyl_a.addOrReplaceChild("r550", CubeListBuilder.create()
            .texOffs(63, 173).addBox(-0.7636F, -2.35F, -0.8F, 1.5271F, 2.35F, 1.6F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, -19.4F, 0.0F, 0.0F, 2.8274F));
        cyl_a.addOrReplaceChild("r551", CubeListBuilder.create()
            .texOffs(70, 173).addBox(-0.7636F, -2.35F, -0.8F, 1.5271F, 2.35F, 1.6F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, -19.4F, 0.0F, 0.0F, -2.8274F));
        cyl_a.addOrReplaceChild("r552", CubeListBuilder.create()
            .texOffs(77, 173).addBox(-0.7636F, -2.35F, -0.8F, 1.5271F, 2.35F, 1.6F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, -19.4F, 0.0F, 0.0F, -2.1991F));
        cyl_a.addOrReplaceChild("r553", CubeListBuilder.create()
            .texOffs(84, 173).addBox(-0.7636F, -2.35F, -0.8F, 1.5271F, 2.35F, 1.6F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, -19.4F, 0.0F, 0.0F, -1.5708F));
        cyl_a.addOrReplaceChild("r554", CubeListBuilder.create()
            .texOffs(91, 173).addBox(-0.7636F, -2.35F, -0.8F, 1.5271F, 2.35F, 1.6F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, -19.4F, 0.0F, 0.0F, -0.9425F));
        cyl_a.addOrReplaceChild("r555", CubeListBuilder.create()
            .texOffs(98, 173).addBox(-0.7636F, -2.35F, -0.8F, 1.5271F, 2.35F, 1.6F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, -19.4F, 0.0F, 0.0F, -0.3142F));
        cyl_a.addOrReplaceChild("r556", CubeListBuilder.create()
            .texOffs(167, 136).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(-9.3F, 0.0F, -18.6F, 3.1416F, 0.0F, 3.1416F));
        cyl_a.addOrReplaceChild("r557", CubeListBuilder.create()
            .texOffs(22, 169).addBox(-1.8F, -1.9F, -0.787F, 3.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, 0.0F, -2.7489F, 0.0F, 3.1416F));
        cyl_a.addOrReplaceChild("r558", CubeListBuilder.create()
            .texOffs(33, 169).addBox(-1.8F, -1.9F, -0.787F, 3.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, 0.0F, -1.9635F, 0.0F, 3.1416F));
        cyl_a.addOrReplaceChild("r559", CubeListBuilder.create()
            .texOffs(44, 169).addBox(-1.8F, -1.9F, -0.787F, 3.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, 0.0F, -1.1781F, 0.0F, 3.1416F));
        cyl_a.addOrReplaceChild("r560", CubeListBuilder.create()
            .texOffs(55, 169).addBox(-1.8F, -1.9F, -0.787F, 3.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, 0.0F, -0.3927F, 0.0F, 3.1416F));
        cyl_a.addOrReplaceChild("r561", CubeListBuilder.create()
            .texOffs(66, 169).addBox(-1.8F, -1.9F, -0.787F, 3.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, 0.0F, 0.3927F, 0.0F, -3.1416F));
        cyl_a.addOrReplaceChild("r562", CubeListBuilder.create()
            .texOffs(77, 169).addBox(-1.8F, -1.9F, -0.787F, 3.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, 0.0F, 1.1781F, 0.0F, -3.1416F));
        cyl_a.addOrReplaceChild("r563", CubeListBuilder.create()
            .texOffs(88, 169).addBox(-1.8F, -1.9F, -0.787F, 3.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, 0.0F, 1.9635F, 0.0F, -3.1416F));
        cyl_a.addOrReplaceChild("r564", CubeListBuilder.create()
            .texOffs(99, 169).addBox(-1.8F, -1.9F, -0.787F, 3.6F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, 0.0F, 2.7489F, 0.0F, -3.1416F));
        cyl_a.addOrReplaceChild("r565", CubeListBuilder.create()
            .texOffs(395, 172).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-7.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r566", CubeListBuilder.create()
            .texOffs(403, 172).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-11.1F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r567", CubeListBuilder.create()
            .texOffs(294, 205).addBox(-8.0F, -0.28F, -0.28F, 16.0F, 0.56F, 0.56F, CubeDeformation.NONE), PartPose.offsetAndRotation(-9.3F, -2.5F, -10.0F, 0.0F, -1.5708F, 0.0F));
    }

    private static void rodA(PartDefinition root) {
        PartDefinition rod_a = root.addOrReplaceChild("rod_a", CubeListBuilder.create()
            .texOffs(436, 194).addBox(8.05F, -1.25F, -28.5F, 2.5F, 2.5F, 0.0F, N)
            .texOffs(446, 194).addBox(-10.55F, -1.25F, -28.5F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 5.1227F, -37.2502F, -3.1078F, 0.0F, 0.0F));
        rod_a.addOrReplaceChild("r568", CubeListBuilder.create()
            .texOffs(118, 179).addBox(-13.95F, -1.1F, -0.4556F, 27.9F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(9.3F, 0.0F, -14.55F, 0.3927F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r569", CubeListBuilder.create()
            .texOffs(176, 179).addBox(-13.95F, -1.1F, -0.4556F, 27.9F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(9.3F, 0.0F, -14.55F, 1.1781F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r570", CubeListBuilder.create()
            .texOffs(234, 179).addBox(-13.95F, -1.1F, -0.4556F, 27.9F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(9.3F, 0.0F, -14.55F, 1.9635F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r571", CubeListBuilder.create()
            .texOffs(292, 179).addBox(-13.95F, -1.1F, -0.4556F, 27.9F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(9.3F, 0.0F, -14.55F, 2.7489F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r572", CubeListBuilder.create()
            .texOffs(350, 179).addBox(-13.95F, -1.1F, -0.4556F, 27.9F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(9.3F, 0.0F, -14.55F, -2.7489F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r573", CubeListBuilder.create()
            .texOffs(408, 179).addBox(-13.95F, -1.1F, -0.4556F, 27.9F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(9.3F, 0.0F, -14.55F, -1.9635F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r574", CubeListBuilder.create()
            .texOffs(0, 180).addBox(-13.95F, -1.1F, -0.4556F, 27.9F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(9.3F, 0.0F, -14.55F, -1.1781F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r575", CubeListBuilder.create()
            .texOffs(58, 180).addBox(-13.95F, -1.1F, -0.4556F, 27.9F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(9.3F, 0.0F, -14.55F, -0.3927F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r576", CubeListBuilder.create()
            .texOffs(431, 194).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(9.3F, 0.0F, -0.6F, 3.1416F, 0.0F, 3.1416F));
        rod_a.addOrReplaceChild("r577", CubeListBuilder.create()
            .texOffs(439, 168).addBox(-1.8F, -1.7F, -0.7042F, 3.6F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(9.3F, 0.0F, 0.0F, -2.7489F, 0.0F, 3.1416F));
        rod_a.addOrReplaceChild("r578", CubeListBuilder.create()
            .texOffs(450, 168).addBox(-1.8F, -1.7F, -0.7042F, 3.6F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(9.3F, 0.0F, 0.0F, -1.9635F, 0.0F, 3.1416F));
        rod_a.addOrReplaceChild("r579", CubeListBuilder.create()
            .texOffs(461, 168).addBox(-1.8F, -1.7F, -0.7042F, 3.6F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(9.3F, 0.0F, 0.0F, -1.1781F, 0.0F, 3.1416F));
        rod_a.addOrReplaceChild("r580", CubeListBuilder.create()
            .texOffs(472, 168).addBox(-1.8F, -1.7F, -0.7042F, 3.6F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(9.3F, 0.0F, 0.0F, -0.3927F, 0.0F, 3.1416F));
        rod_a.addOrReplaceChild("r581", CubeListBuilder.create()
            .texOffs(483, 168).addBox(-1.8F, -1.7F, -0.7042F, 3.6F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(9.3F, 0.0F, 0.0F, 0.3927F, 0.0F, -3.1416F));
        rod_a.addOrReplaceChild("r582", CubeListBuilder.create()
            .texOffs(494, 168).addBox(-1.8F, -1.7F, -0.7042F, 3.6F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(9.3F, 0.0F, 0.0F, 1.1781F, 0.0F, -3.1416F));
        rod_a.addOrReplaceChild("r583", CubeListBuilder.create()
            .texOffs(0, 169).addBox(-1.8F, -1.7F, -0.7042F, 3.6F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(9.3F, 0.0F, 0.0F, 1.9635F, 0.0F, -3.1416F));
        rod_a.addOrReplaceChild("r584", CubeListBuilder.create()
            .texOffs(11, 169).addBox(-1.8F, -1.7F, -0.7042F, 3.6F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(9.3F, 0.0F, 0.0F, 2.7489F, 0.0F, -3.1416F));
        rod_a.addOrReplaceChild("r585", CubeListBuilder.create()
            .texOffs(379, 172).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(11.1F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r586", CubeListBuilder.create()
            .texOffs(387, 172).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(7.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r587", CubeListBuilder.create()
            .texOffs(116, 182).addBox(-13.95F, -1.1F, -0.4556F, 27.9F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, -14.55F, 0.3927F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r588", CubeListBuilder.create()
            .texOffs(174, 182).addBox(-13.95F, -1.1F, -0.4556F, 27.9F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, -14.55F, 1.1781F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r589", CubeListBuilder.create()
            .texOffs(232, 182).addBox(-13.95F, -1.1F, -0.4556F, 27.9F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, -14.55F, 1.9635F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r590", CubeListBuilder.create()
            .texOffs(290, 182).addBox(-13.95F, -1.1F, -0.4556F, 27.9F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, -14.55F, 2.7489F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r591", CubeListBuilder.create()
            .texOffs(348, 182).addBox(-13.95F, -1.1F, -0.4556F, 27.9F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, -14.55F, -2.7489F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r592", CubeListBuilder.create()
            .texOffs(406, 182).addBox(-13.95F, -1.1F, -0.4556F, 27.9F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, -14.55F, -1.9635F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r593", CubeListBuilder.create()
            .texOffs(0, 183).addBox(-13.95F, -1.1F, -0.4556F, 27.9F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, -14.55F, -1.1781F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r594", CubeListBuilder.create()
            .texOffs(58, 183).addBox(-13.95F, -1.1F, -0.4556F, 27.9F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, -14.55F, -0.3927F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r595", CubeListBuilder.create()
            .texOffs(441, 194).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-9.3F, 0.0F, -0.6F, 3.1416F, 0.0F, 3.1416F));
        rod_a.addOrReplaceChild("r596", CubeListBuilder.create()
            .texOffs(110, 169).addBox(-1.8F, -1.7F, -0.7042F, 3.6F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, 0.0F, -2.7489F, 0.0F, 3.1416F));
        rod_a.addOrReplaceChild("r597", CubeListBuilder.create()
            .texOffs(121, 169).addBox(-1.8F, -1.7F, -0.7042F, 3.6F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, 0.0F, -1.9635F, 0.0F, 3.1416F));
        rod_a.addOrReplaceChild("r598", CubeListBuilder.create()
            .texOffs(132, 169).addBox(-1.8F, -1.7F, -0.7042F, 3.6F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, 0.0F, -1.1781F, 0.0F, 3.1416F));
        rod_a.addOrReplaceChild("r599", CubeListBuilder.create()
            .texOffs(143, 169).addBox(-1.8F, -1.7F, -0.7042F, 3.6F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, 0.0F, -0.3927F, 0.0F, 3.1416F));
        rod_a.addOrReplaceChild("r600", CubeListBuilder.create()
            .texOffs(154, 172).addBox(-1.8F, -1.7F, -0.7042F, 3.6F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, 0.0F, 0.3927F, 0.0F, -3.1416F));
        rod_a.addOrReplaceChild("r601", CubeListBuilder.create()
            .texOffs(165, 172).addBox(-1.8F, -1.7F, -0.7042F, 3.6F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, 0.0F, 1.1781F, 0.0F, -3.1416F));
        rod_a.addOrReplaceChild("r602", CubeListBuilder.create()
            .texOffs(176, 172).addBox(-1.8F, -1.7F, -0.7042F, 3.6F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, 0.0F, 1.9635F, 0.0F, -3.1416F));
        rod_a.addOrReplaceChild("r603", CubeListBuilder.create()
            .texOffs(187, 172).addBox(-1.8F, -1.7F, -0.7042F, 3.6F, 1.7F, 1.4083F, D), PartPose.offsetAndRotation(-9.3F, 0.0F, 0.0F, 2.7489F, 0.0F, -3.1416F));
        rod_a.addOrReplaceChild("r604", CubeListBuilder.create()
            .texOffs(411, 172).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-7.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r605", CubeListBuilder.create()
            .texOffs(419, 172).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-11.1F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
    }

    private static void cylB(PartDefinition root) {
        PartDefinition cyl_b = root.addOrReplaceChild("cyl_b", CubeListBuilder.create()
            .texOffs(0, 120).addBox(-2.75F, -2.75F, -29.2F, 5.5F, 5.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -18.0F, -20.0F, 0.7674F, 0.0F, 0.0F));
        cyl_b.addOrReplaceChild("r606", CubeListBuilder.create()
            .texOffs(218, 140).addBox(-14.5F, -2.2F, -0.7148F, 29.0F, 2.2F, 1.4296F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -14.5F, 0.3142F, -1.5708F, 0.0F));
        cyl_b.addOrReplaceChild("r607", CubeListBuilder.create()
            .texOffs(279, 140).addBox(-14.5F, -2.2F, -0.7148F, 29.0F, 2.2F, 1.4296F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -14.5F, 0.9425F, -1.5708F, 0.0F));
        cyl_b.addOrReplaceChild("r608", CubeListBuilder.create()
            .texOffs(0, 141).addBox(-14.5F, -2.2F, -0.7148F, 29.0F, 2.2F, 1.4296F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -14.5F, 1.5708F, -1.5708F, 0.0F));
        cyl_b.addOrReplaceChild("r609", CubeListBuilder.create()
            .texOffs(61, 141).addBox(-14.5F, -2.2F, -0.7148F, 29.0F, 2.2F, 1.4296F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -14.5F, 2.1991F, -1.5708F, 0.0F));
        cyl_b.addOrReplaceChild("r610", CubeListBuilder.create()
            .texOffs(122, 141).addBox(-14.5F, -2.2F, -0.7148F, 29.0F, 2.2F, 1.4296F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -14.5F, 2.8274F, -1.5708F, 0.0F));
        cyl_b.addOrReplaceChild("r611", CubeListBuilder.create()
            .texOffs(218, 144).addBox(-14.5F, -2.2F, -0.7148F, 29.0F, 2.2F, 1.4296F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -14.5F, -2.8274F, -1.5708F, 0.0F));
        cyl_b.addOrReplaceChild("r612", CubeListBuilder.create()
            .texOffs(279, 144).addBox(-14.5F, -2.2F, -0.7148F, 29.0F, 2.2F, 1.4296F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -14.5F, -2.1991F, -1.5708F, 0.0F));
        cyl_b.addOrReplaceChild("r613", CubeListBuilder.create()
            .texOffs(340, 144).addBox(-14.5F, -2.2F, -0.7148F, 29.0F, 2.2F, 1.4296F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -14.5F, -1.5708F, -1.5708F, 0.0F));
        cyl_b.addOrReplaceChild("r614", CubeListBuilder.create()
            .texOffs(401, 144).addBox(-14.5F, -2.2F, -0.7148F, 29.0F, 2.2F, 1.4296F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -14.5F, -0.9425F, -1.5708F, 0.0F));
        cyl_b.addOrReplaceChild("r615", CubeListBuilder.create()
            .texOffs(0, 145).addBox(-14.5F, -2.2F, -0.7148F, 29.0F, 2.2F, 1.4296F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -14.5F, -0.3142F, -1.5708F, 0.0F));
        cyl_b.addOrReplaceChild("r616", CubeListBuilder.create()
            .texOffs(187, 136).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.0F, 3.1416F));
        cyl_b.addOrReplaceChild("r617", CubeListBuilder.create()
            .texOffs(504, 134).addBox(-0.8285F, -2.55F, -0.8F, 1.6571F, 2.55F, 1.6F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -28.4F, 0.0F, 0.0F, 0.3142F));
        cyl_b.addOrReplaceChild("r618", CubeListBuilder.create()
            .texOffs(197, 136).addBox(-0.8285F, -2.55F, -0.8F, 1.6571F, 2.55F, 1.6F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -28.4F, 0.0F, 0.0F, 0.9425F));
        cyl_b.addOrReplaceChild("r619", CubeListBuilder.create()
            .texOffs(468, 139).addBox(-0.8285F, -2.55F, -0.8F, 1.6571F, 2.55F, 1.6F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -28.4F, 0.0F, 0.0F, 1.5708F));
        cyl_b.addOrReplaceChild("r620", CubeListBuilder.create()
            .texOffs(475, 139).addBox(-0.8285F, -2.55F, -0.8F, 1.6571F, 2.55F, 1.6F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -28.4F, 0.0F, 0.0F, 2.1991F));
        cyl_b.addOrReplaceChild("r621", CubeListBuilder.create()
            .texOffs(482, 139).addBox(-0.8285F, -2.55F, -0.8F, 1.6571F, 2.55F, 1.6F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -28.4F, 0.0F, 0.0F, 2.8274F));
        cyl_b.addOrReplaceChild("r622", CubeListBuilder.create()
            .texOffs(489, 139).addBox(-0.8285F, -2.55F, -0.8F, 1.6571F, 2.55F, 1.6F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -28.4F, 0.0F, 0.0F, -2.8274F));
        cyl_b.addOrReplaceChild("r623", CubeListBuilder.create()
            .texOffs(496, 139).addBox(-0.8285F, -2.55F, -0.8F, 1.6571F, 2.55F, 1.6F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -28.4F, 0.0F, 0.0F, -2.1991F));
        cyl_b.addOrReplaceChild("r624", CubeListBuilder.create()
            .texOffs(503, 139).addBox(-0.8285F, -2.55F, -0.8F, 1.6571F, 2.55F, 1.6F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -28.4F, 0.0F, 0.0F, -1.5708F));
        cyl_b.addOrReplaceChild("r625", CubeListBuilder.create()
            .texOffs(204, 140).addBox(-0.8285F, -2.55F, -0.8F, 1.6571F, 2.55F, 1.6F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -28.4F, 0.0F, 0.0F, -0.9425F));
        cyl_b.addOrReplaceChild("r626", CubeListBuilder.create()
            .texOffs(211, 140).addBox(-0.8285F, -2.55F, -0.8F, 1.6571F, 2.55F, 1.6F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -28.4F, 0.0F, 0.0F, -0.3142F));
        cyl_b.addOrReplaceChild("r627", CubeListBuilder.create()
            .texOffs(396, 119).addBox(-2.75F, -2.75F, 0.0F, 5.5F, 5.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 0.0F, -27.6F, 3.1416F, 0.0F, 3.1416F));
        cyl_b.addOrReplaceChild("r628", CubeListBuilder.create()
            .texOffs(137, 165).addBox(-1.98F, -2.09F, -0.8657F, 3.96F, 2.09F, 1.7314F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.7489F, 0.0F, 3.1416F));
        cyl_b.addOrReplaceChild("r629", CubeListBuilder.create()
            .texOffs(149, 165).addBox(-1.98F, -2.09F, -0.8657F, 3.96F, 2.09F, 1.7314F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.9635F, 0.0F, 3.1416F));
        cyl_b.addOrReplaceChild("r630", CubeListBuilder.create()
            .texOffs(161, 168).addBox(-1.98F, -2.09F, -0.8657F, 3.96F, 2.09F, 1.7314F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.1781F, 0.0F, 3.1416F));
        cyl_b.addOrReplaceChild("r631", CubeListBuilder.create()
            .texOffs(173, 168).addBox(-1.98F, -2.09F, -0.8657F, 3.96F, 2.09F, 1.7314F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3927F, 0.0F, 3.1416F));
        cyl_b.addOrReplaceChild("r632", CubeListBuilder.create()
            .texOffs(185, 168).addBox(-1.98F, -2.09F, -0.8657F, 3.96F, 2.09F, 1.7314F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3927F, 0.0F, -3.1416F));
        cyl_b.addOrReplaceChild("r633", CubeListBuilder.create()
            .texOffs(197, 168).addBox(-1.98F, -2.09F, -0.8657F, 3.96F, 2.09F, 1.7314F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.1781F, 0.0F, -3.1416F));
        cyl_b.addOrReplaceChild("r634", CubeListBuilder.create()
            .texOffs(209, 168).addBox(-1.98F, -2.09F, -0.8657F, 3.96F, 2.09F, 1.7314F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.9635F, 0.0F, -3.1416F));
        cyl_b.addOrReplaceChild("r635", CubeListBuilder.create()
            .texOffs(221, 168).addBox(-1.98F, -2.09F, -0.8657F, 3.96F, 2.09F, 1.7314F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.7489F, 0.0F, -3.1416F));
        cyl_b.addOrReplaceChild("r636", CubeListBuilder.create()
            .texOffs(450, 139).addBox(-2.25F, -2.25F, 0.0F, 4.5F, 4.5F, 0.0F, N), PartPose.offsetAndRotation(1.98F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        cyl_b.addOrReplaceChild("r637", CubeListBuilder.create()
            .texOffs(459, 139).addBox(-2.25F, -2.25F, 0.0F, 4.5F, 4.5F, 0.0F, N), PartPose.offsetAndRotation(-1.98F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        cyl_b.addOrReplaceChild("r638", CubeListBuilder.create()
            .texOffs(0, 195).addBox(-12.5F, -0.28F, -0.28F, 25.0F, 0.56F, 0.56F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -2.7F, -14.5F, 0.0F, -1.5708F, 0.0F));
    }

    private static void rodB(PartDefinition root) {
        PartDefinition rod_b = root.addOrReplaceChild("rod_b", CubeListBuilder.create()
            .texOffs(456, 194).addBox(-1.25F, -1.25F, -29.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 4.0945F, -42.9051F, -2.3742F, 0.0F, 0.0F));
        rod_b.addOrReplaceChild("r639", CubeListBuilder.create()
            .texOffs(118, 176).addBox(-14.2F, -1.21F, -0.5012F, 28.4F, 1.21F, 1.0024F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -14.8F, 0.3927F, -1.5708F, 0.0F));
        rod_b.addOrReplaceChild("r640", CubeListBuilder.create()
            .texOffs(177, 176).addBox(-14.2F, -1.21F, -0.5012F, 28.4F, 1.21F, 1.0024F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -14.8F, 1.1781F, -1.5708F, 0.0F));
        rod_b.addOrReplaceChild("r641", CubeListBuilder.create()
            .texOffs(236, 176).addBox(-14.2F, -1.21F, -0.5012F, 28.4F, 1.21F, 1.0024F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -14.8F, 1.9635F, -1.5708F, 0.0F));
        rod_b.addOrReplaceChild("r642", CubeListBuilder.create()
            .texOffs(295, 176).addBox(-14.2F, -1.21F, -0.5012F, 28.4F, 1.21F, 1.0024F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -14.8F, 2.7489F, -1.5708F, 0.0F));
        rod_b.addOrReplaceChild("r643", CubeListBuilder.create()
            .texOffs(354, 176).addBox(-14.2F, -1.21F, -0.5012F, 28.4F, 1.21F, 1.0024F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -14.8F, -2.7489F, -1.5708F, 0.0F));
        rod_b.addOrReplaceChild("r644", CubeListBuilder.create()
            .texOffs(413, 176).addBox(-14.2F, -1.21F, -0.5012F, 28.4F, 1.21F, 1.0024F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -14.8F, -1.9635F, -1.5708F, 0.0F));
        rod_b.addOrReplaceChild("r645", CubeListBuilder.create()
            .texOffs(0, 177).addBox(-14.2F, -1.21F, -0.5012F, 28.4F, 1.21F, 1.0024F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -14.8F, -1.1781F, -1.5708F, 0.0F));
        rod_b.addOrReplaceChild("r646", CubeListBuilder.create()
            .texOffs(59, 177).addBox(-14.2F, -1.21F, -0.5012F, 28.4F, 1.21F, 1.0024F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -14.8F, -0.3927F, -1.5708F, 0.0F));
        rod_b.addOrReplaceChild("r647", CubeListBuilder.create()
            .texOffs(451, 194).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 0.0F, -0.6F, 3.1416F, 0.0F, 3.1416F));
        rod_b.addOrReplaceChild("r648", CubeListBuilder.create()
            .texOffs(233, 168).addBox(-1.98F, -1.87F, -0.7745F, 3.96F, 1.87F, 1.5492F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.7489F, 0.0F, 3.1416F));
        rod_b.addOrReplaceChild("r649", CubeListBuilder.create()
            .texOffs(245, 168).addBox(-1.98F, -1.87F, -0.7745F, 3.96F, 1.87F, 1.5492F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.9635F, 0.0F, 3.1416F));
        rod_b.addOrReplaceChild("r650", CubeListBuilder.create()
            .texOffs(257, 168).addBox(-1.98F, -1.87F, -0.7745F, 3.96F, 1.87F, 1.5492F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.1781F, 0.0F, 3.1416F));
        rod_b.addOrReplaceChild("r651", CubeListBuilder.create()
            .texOffs(269, 168).addBox(-1.98F, -1.87F, -0.7745F, 3.96F, 1.87F, 1.5492F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3927F, 0.0F, 3.1416F));
        rod_b.addOrReplaceChild("r652", CubeListBuilder.create()
            .texOffs(281, 168).addBox(-1.98F, -1.87F, -0.7745F, 3.96F, 1.87F, 1.5492F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3927F, 0.0F, -3.1416F));
        rod_b.addOrReplaceChild("r653", CubeListBuilder.create()
            .texOffs(293, 168).addBox(-1.98F, -1.87F, -0.7745F, 3.96F, 1.87F, 1.5492F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.1781F, 0.0F, -3.1416F));
        rod_b.addOrReplaceChild("r654", CubeListBuilder.create()
            .texOffs(305, 168).addBox(-1.98F, -1.87F, -0.7745F, 3.96F, 1.87F, 1.5492F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.9635F, 0.0F, -3.1416F));
        rod_b.addOrReplaceChild("r655", CubeListBuilder.create()
            .texOffs(317, 168).addBox(-1.98F, -1.87F, -0.7745F, 3.96F, 1.87F, 1.5492F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.7489F, 0.0F, -3.1416F));
        rod_b.addOrReplaceChild("r656", CubeListBuilder.create()
            .texOffs(427, 172).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(1.98F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        rod_b.addOrReplaceChild("r657", CubeListBuilder.create()
            .texOffs(435, 172).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-1.98F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
    }

    private static void wheelFl(PartDefinition root) {
        PartDefinition wheel_fl = root.addOrReplaceChild("wheel_fl", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED)
            .texOffs(341, 209).addBox(3.7272F, -2.667F, 0.4938F, 0.484F, 0.864F, 0.864F, NSEDU)
            .texOffs(341, 209).addBox(3.7272F, -1.3578F, 1.803F, 0.484F, 0.864F, 0.864F, NSEDU)
            .texOffs(341, 209).addBox(3.7272F, 0.4938F, 1.803F, 0.484F, 0.864F, 0.864F, NSEDU)
            .texOffs(341, 209).addBox(3.7272F, 1.803F, 0.4938F, 0.484F, 0.864F, 0.864F, NSEDU)
            .texOffs(341, 209).addBox(3.7272F, 1.803F, -1.3578F, 0.484F, 0.864F, 0.864F, NSEDU)
            .texOffs(341, 209).addBox(3.7272F, 0.4938F, -2.667F, 0.484F, 0.864F, 0.864F, NSEDU)
            .texOffs(341, 209).addBox(3.7272F, -1.3578F, -2.667F, 0.484F, 0.864F, 0.864F, NSEDU)
            .texOffs(341, 209).addBox(3.7272F, -2.667F, -1.3578F, 0.484F, 0.864F, 0.864F, NSEDU), PartPose.offset(18.6F, 12.0F, -24.0F));
        wheel_fl.addOrReplaceChild("r658", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_fl.addOrReplaceChild("r659", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_fl.addOrReplaceChild("r660", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r661", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_fl.addOrReplaceChild("r662", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_fl.addOrReplaceChild("r663", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_fl.addOrReplaceChild("r664", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_fl.addOrReplaceChild("r665", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r666", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_fl.addOrReplaceChild("r667", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_fl.addOrReplaceChild("r668", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_fl.addOrReplaceChild("r669", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_fl.addOrReplaceChild("r670", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r671", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_fl.addOrReplaceChild("r672", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_fl.addOrReplaceChild("r673", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_fl.addOrReplaceChild("r674", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_fl.addOrReplaceChild("r675", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r676", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_fl.addOrReplaceChild("r677", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_fl.addOrReplaceChild("r678", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3142F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r679", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6283F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r680", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.9425F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r681", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.2566F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r682", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r683", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.885F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r684", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.1991F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r685", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.5133F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r686", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.8274F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r687", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r688", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.8274F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r689", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.5133F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r690", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.1991F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r691", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.885F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r692", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r693", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.2566F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r694", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.9425F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r695", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.6283F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r696", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3142F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r697", CubeListBuilder.create()
            .texOffs(252, 0).addBox(-12.0F, -12.0F, 0.0F, 24.0F, 24.0F, 0.0F, N), PartPose.offsetAndRotation(4.7F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r698", CubeListBuilder.create()
            .texOffs(300, 0).addBox(-12.0F, -12.0F, 0.0F, 24.0F, 24.0F, 0.0F, N), PartPose.offsetAndRotation(-4.7F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r699", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(3.7586F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r700", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(3.7586F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r701", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(3.7586F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r702", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(3.7586F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r703", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(3.7586F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r704", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(3.7586F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r705", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(3.7586F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r706", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(3.7586F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r707", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(3.7586F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r708", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(3.7586F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r709", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(3.7586F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r710", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(3.7586F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r711", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(3.7586F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r712", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(3.7586F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r713", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(3.7586F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r714", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(3.7586F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r715", CubeListBuilder.create()
            .texOffs(157, 46).addBox(-6.75F, -6.75F, 0.0F, 13.5F, 13.5F, 0.0F, N), PartPose.offsetAndRotation(3.7772F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r716", CubeListBuilder.create()
            .texOffs(105, 173).addBox(-25.344F, -13.344F, -22.6572F, 2.688F, 2.688F, 0.48F, NWEDU), PartPose.offsetAndRotation(-18.6F, 12.0F, 24.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r717", CubeListBuilder.create()
            .texOffs(461, 194).addBox(-0.9408F, -0.9408F, -0.02F, 1.8816F, 1.8816F, 0.4F, NWDU), PartPose.offsetAndRotation(4.0572F, 0.0F, 0.0F, -1.5708F, -0.7854F, 1.5708F));
    }

    private static void wheelFr(PartDefinition root) {
        PartDefinition wheel_fr = root.addOrReplaceChild("wheel_fr", CubeListBuilder.create(), PartPose.offset(-18.6F, 12.0F, -24.0F));
        wheel_fr.addOrReplaceChild("r718", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_fr.addOrReplaceChild("r719", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_fr.addOrReplaceChild("r720", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r721", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_fr.addOrReplaceChild("r722", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_fr.addOrReplaceChild("r723", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_fr.addOrReplaceChild("r724", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_fr.addOrReplaceChild("r725", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r726", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_fr.addOrReplaceChild("r727", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_fr.addOrReplaceChild("r728", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_fr.addOrReplaceChild("r729", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_fr.addOrReplaceChild("r730", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r731", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_fr.addOrReplaceChild("r732", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_fr.addOrReplaceChild("r733", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_fr.addOrReplaceChild("r734", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_fr.addOrReplaceChild("r735", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r736", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_fr.addOrReplaceChild("r737", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_fr.addOrReplaceChild("r738", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED)
            .texOffs(341, 209).addBox(3.7272F, -2.667F, 0.4938F, 0.484F, 0.864F, 0.864F, NSEDU)
            .texOffs(341, 209).addBox(3.7272F, -1.3578F, 1.803F, 0.484F, 0.864F, 0.864F, NSEDU)
            .texOffs(341, 209).addBox(3.7272F, 0.4938F, 1.803F, 0.484F, 0.864F, 0.864F, NSEDU)
            .texOffs(341, 209).addBox(3.7272F, 1.803F, 0.4938F, 0.484F, 0.864F, 0.864F, NSEDU)
            .texOffs(341, 209).addBox(3.7272F, 1.803F, -1.3578F, 0.484F, 0.864F, 0.864F, NSEDU)
            .texOffs(341, 209).addBox(3.7272F, 0.4938F, -2.667F, 0.484F, 0.864F, 0.864F, NSEDU)
            .texOffs(341, 209).addBox(3.7272F, -1.3578F, -2.667F, 0.484F, 0.864F, 0.864F, NSEDU)
            .texOffs(341, 209).addBox(3.7272F, -2.667F, -1.3578F, 0.484F, 0.864F, 0.864F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r739", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.8274F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r740", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.5133F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r741", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.1991F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r742", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.885F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r743", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r744", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.2566F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r745", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.9425F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r746", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.6283F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r747", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3142F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r748", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r749", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3142F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r750", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6283F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r751", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.9425F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r752", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.2566F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r753", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r754", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.885F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r755", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.1991F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r756", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.5133F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r757", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.8274F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r758", CubeListBuilder.create()
            .texOffs(252, 0).addBox(-12.0F, -12.0F, 0.0F, 24.0F, 24.0F, 0.0F, N), PartPose.offsetAndRotation(-4.7F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r759", CubeListBuilder.create()
            .texOffs(300, 0).addBox(-12.0F, -12.0F, 0.0F, 24.0F, 24.0F, 0.0F, N), PartPose.offsetAndRotation(4.7F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r760", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.7586F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r761", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.7586F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r762", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.7586F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r763", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.7586F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r764", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.7586F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r765", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.7586F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r766", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.7586F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r767", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.7586F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r768", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.7586F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r769", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.7586F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r770", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.7586F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r771", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.7586F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r772", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.7586F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r773", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.7586F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r774", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.7586F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r775", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.7586F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r776", CubeListBuilder.create()
            .texOffs(157, 46).addBox(-6.75F, -6.75F, 0.0F, 13.5F, 13.5F, 0.0F, N), PartPose.offsetAndRotation(-3.7772F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r777", CubeListBuilder.create()
            .texOffs(105, 173).addBox(-1.344F, -1.344F, -4.0572F, 2.688F, 2.688F, 0.48F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r778", CubeListBuilder.create()
            .texOffs(461, 194).addBox(-0.9408F, -0.9408F, -0.02F, 1.8816F, 1.8816F, 0.4F, NWDU), PartPose.offsetAndRotation(-4.0572F, 0.0F, 0.0F, 1.5708F, 0.7854F, 1.5708F));
    }

    private static void wheelRl(PartDefinition root) {
        PartDefinition wheel_rl = root.addOrReplaceChild("wheel_rl", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED)
            .texOffs(341, 209).addBox(3.7272F, -2.667F, 0.4938F, 0.484F, 0.864F, 0.864F, NSEDU)
            .texOffs(341, 209).addBox(3.7272F, -1.3578F, 1.803F, 0.484F, 0.864F, 0.864F, NSEDU)
            .texOffs(341, 209).addBox(3.7272F, 0.4938F, 1.803F, 0.484F, 0.864F, 0.864F, NSEDU)
            .texOffs(341, 209).addBox(3.7272F, 1.803F, 0.4938F, 0.484F, 0.864F, 0.864F, NSEDU)
            .texOffs(341, 209).addBox(3.7272F, 1.803F, -1.3578F, 0.484F, 0.864F, 0.864F, NSEDU)
            .texOffs(341, 209).addBox(3.7272F, 0.4938F, -2.667F, 0.484F, 0.864F, 0.864F, NSEDU)
            .texOffs(341, 209).addBox(3.7272F, -1.3578F, -2.667F, 0.484F, 0.864F, 0.864F, NSEDU)
            .texOffs(341, 209).addBox(3.7272F, -2.667F, -1.3578F, 0.484F, 0.864F, 0.864F, NSEDU), PartPose.offset(18.6F, 12.0F, 26.0F));
        wheel_rl.addOrReplaceChild("r779", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r780", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r781", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r782", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r783", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r784", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r785", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r786", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r787", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r788", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r789", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r790", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r791", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r792", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r793", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r794", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r795", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r796", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r797", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r798", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r799", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3142F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r800", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6283F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r801", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.9425F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r802", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.2566F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r803", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r804", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.885F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r805", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.1991F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r806", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.5133F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r807", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.8274F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r808", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r809", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.8274F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r810", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.5133F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r811", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.1991F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r812", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.885F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r813", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r814", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.2566F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r815", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.9425F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r816", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.6283F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r817", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3142F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r818", CubeListBuilder.create()
            .texOffs(252, 0).addBox(-12.0F, -12.0F, 0.0F, 24.0F, 24.0F, 0.0F, N), PartPose.offsetAndRotation(4.7F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r819", CubeListBuilder.create()
            .texOffs(300, 0).addBox(-12.0F, -12.0F, 0.0F, 24.0F, 24.0F, 0.0F, N), PartPose.offsetAndRotation(-4.7F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r820", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(3.7586F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r821", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(3.7586F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r822", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(3.7586F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r823", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(3.7586F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r824", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(3.7586F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r825", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(3.7586F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r826", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(3.7586F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r827", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(3.7586F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r828", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(3.7586F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r829", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(3.7586F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r830", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(3.7586F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r831", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(3.7586F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r832", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(3.7586F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r833", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(3.7586F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r834", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(3.7586F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r835", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(3.7586F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r836", CubeListBuilder.create()
            .texOffs(157, 46).addBox(-6.75F, -6.75F, 0.0F, 13.5F, 13.5F, 0.0F, N), PartPose.offsetAndRotation(3.7772F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r837", CubeListBuilder.create()
            .texOffs(105, 173).addBox(24.656F, -13.344F, -22.6572F, 2.688F, 2.688F, 0.48F, NWEDU), PartPose.offsetAndRotation(-18.6F, 12.0F, -26.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r838", CubeListBuilder.create()
            .texOffs(461, 194).addBox(-0.9408F, -0.9408F, -0.02F, 1.8816F, 1.8816F, 0.4F, NWDU), PartPose.offsetAndRotation(4.0572F, 0.0F, 0.0F, -1.5708F, -0.7854F, 1.5708F));
    }

    private static void wheelRr(PartDefinition root) {
        PartDefinition wheel_rr = root.addOrReplaceChild("wheel_rr", CubeListBuilder.create(), PartPose.offset(-18.6F, 12.0F, 26.0F));
        wheel_rr.addOrReplaceChild("r839", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r840", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r841", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r842", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r843", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r844", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r845", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r846", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r847", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r848", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r849", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r850", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r851", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r852", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r853", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r854", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r855", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r856", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r857", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r858", CubeListBuilder.create()
            .texOffs(161, 72).addBox(-1.9006F, -4.4F, -12.0F, 3.8012F, 8.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r859", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED)
            .texOffs(341, 209).addBox(3.7272F, -2.667F, 0.4938F, 0.484F, 0.864F, 0.864F, NSEDU)
            .texOffs(341, 209).addBox(3.7272F, -1.3578F, 1.803F, 0.484F, 0.864F, 0.864F, NSEDU)
            .texOffs(341, 209).addBox(3.7272F, 0.4938F, 1.803F, 0.484F, 0.864F, 0.864F, NSEDU)
            .texOffs(341, 209).addBox(3.7272F, 1.803F, 0.4938F, 0.484F, 0.864F, 0.864F, NSEDU)
            .texOffs(341, 209).addBox(3.7272F, 1.803F, -1.3578F, 0.484F, 0.864F, 0.864F, NSEDU)
            .texOffs(341, 209).addBox(3.7272F, 0.4938F, -2.667F, 0.484F, 0.864F, 0.864F, NSEDU)
            .texOffs(341, 209).addBox(3.7272F, -1.3578F, -2.667F, 0.484F, 0.864F, 0.864F, NSEDU)
            .texOffs(341, 209).addBox(3.7272F, -2.667F, -1.3578F, 0.484F, 0.864F, 0.864F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r860", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.8274F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r861", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.5133F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r862", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.1991F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r863", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.885F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r864", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r865", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.2566F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r866", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.9425F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r867", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.6283F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r868", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3142F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r869", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r870", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3142F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r871", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6283F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r872", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.9425F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r873", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.2566F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r874", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r875", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.885F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r876", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.1991F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r877", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.5133F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r878", CubeListBuilder.create()
            .texOffs(209, 209).addBox(0.705F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED)
            .texOffs(209, 209).addBox(-4.465F, -12.35F, -0.55F, 3.76F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.8274F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r879", CubeListBuilder.create()
            .texOffs(252, 0).addBox(-12.0F, -12.0F, 0.0F, 24.0F, 24.0F, 0.0F, N), PartPose.offsetAndRotation(-4.7F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r880", CubeListBuilder.create()
            .texOffs(300, 0).addBox(-12.0F, -12.0F, 0.0F, 24.0F, 24.0F, 0.0F, N), PartPose.offsetAndRotation(4.7F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r881", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.7586F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r882", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.7586F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r883", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.7586F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r884", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.7586F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r885", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.7586F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r886", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.7586F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r887", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.7586F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r888", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.7586F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r889", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.7586F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r890", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.7586F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r891", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.7586F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r892", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.7586F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r893", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.7586F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r894", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.7586F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r895", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.7586F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r896", CubeListBuilder.create()
            .texOffs(284, 194).addBox(-1.3466F, -1.0614F, -6.77F, 2.6933F, 2.1228F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.7586F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r897", CubeListBuilder.create()
            .texOffs(157, 46).addBox(-6.75F, -6.75F, 0.0F, 13.5F, 13.5F, 0.0F, N), PartPose.offsetAndRotation(-3.7772F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r898", CubeListBuilder.create()
            .texOffs(105, 173).addBox(-1.344F, -1.344F, -4.0572F, 2.688F, 2.688F, 0.48F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r899", CubeListBuilder.create()
            .texOffs(461, 194).addBox(-0.9408F, -0.9408F, -0.02F, 1.8816F, 1.8816F, 0.4F, NWDU), PartPose.offsetAndRotation(-4.0572F, 0.0F, 0.0F, 1.5708F, 0.7854F, 1.5708F));
    }
}
