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
 * Livestock Trailer: the same model as {@code blockbench/livestock_trailer.bbmodel}. Both are written, with the texture
 * {@code textures/entity/trailer/livestock_trailer.png}, by {@code tools/models/build.py livestock_trailer}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link TrailerModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class LivestockTrailerModel {
    private static final Set<Direction> D = EnumSet.of(Direction.DOWN);
    private static final Set<Direction> N = EnumSet.of(Direction.NORTH);
    private static final Set<Direction> NEDU = EnumSet.of(Direction.NORTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NSD = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.DOWN);
    private static final Set<Direction> NSDU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NSE = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.EAST);
    private static final Set<Direction> NSEDU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NSEU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.UP);
    private static final Set<Direction> NSU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.UP);
    private static final Set<Direction> NSW = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST);
    private static final Set<Direction> NSWDU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NSWE = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> NSWED = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NSWEU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> NSWU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.UP);
    private static final Set<Direction> NWDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWEDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SDU = EnumSet.of(Direction.SOUTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SE = EnumSet.of(Direction.SOUTH, Direction.EAST);
    private static final Set<Direction> SEDU = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWE = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> SWEDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWEU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> WEU = EnumSet.of(Direction.WEST, Direction.EAST, Direction.UP);

    private LivestockTrailerModel() {
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        body(root);
        trim(root);
        ballMount(root);
        wheelL1(root);
        wheelR1(root);
        wheelL2(root);
        wheelR2(root);
        lights(root);
        signalL(root);
        signalR(root);
        ramp(root);
        return LayerDefinition.create(mesh, 256, 256);
    }

    private static void body(PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(213, 114).addBox(-10.6F, -27.0F, -45.0F, 21.2F, 11.6F, 0.0F, N)
            .texOffs(155, 126).addBox(-10.6F, -37.4F, -45.0F, 21.2F, 10.4F, 0.0F, N)
            .texOffs(50, 218).addBox(-10.6F, -39.0F, -45.0F, 21.2F, 1.6F, 0.0F, N)
            .texOffs(175, 0).addBox(15.6F, -42.6F, -37.3F, 1.2F, 30.6F, 1.8F, CubeDeformation.NONE)
            .texOffs(181, 0).addBox(15.6F, -42.6F, -22.3F, 1.2F, 30.6F, 1.8F, CubeDeformation.NONE)
            .texOffs(187, 0).addBox(15.6F, -42.6F, -7.3F, 1.2F, 30.6F, 1.8F, CubeDeformation.NONE)
            .texOffs(193, 0).addBox(15.6F, -42.6F, 7.7F, 1.2F, 30.6F, 1.8F, CubeDeformation.NONE)
            .texOffs(199, 0).addBox(15.6F, -42.6F, 22.7F, 1.2F, 30.6F, 1.8F, CubeDeformation.NONE)
            .texOffs(205, 0).addBox(15.6F, -42.6F, 37.5F, 1.2F, 30.6F, 1.8F, NWEDU)
            .texOffs(211, 0).addBox(-16.8F, -42.6F, -37.3F, 1.2F, 30.6F, 1.8F, CubeDeformation.NONE)
            .texOffs(217, 0).addBox(-16.8F, -42.6F, -22.3F, 1.2F, 30.6F, 1.8F, CubeDeformation.NONE)
            .texOffs(223, 0).addBox(-16.8F, -42.6F, -7.3F, 1.2F, 30.6F, 1.8F, CubeDeformation.NONE)
            .texOffs(229, 0).addBox(-16.8F, -42.6F, 7.7F, 1.2F, 30.6F, 1.8F, CubeDeformation.NONE)
            .texOffs(235, 0).addBox(-16.8F, -42.6F, 22.7F, 1.2F, 30.6F, 1.8F, CubeDeformation.NONE)
            .texOffs(241, 0).addBox(-16.8F, -42.6F, 37.5F, 1.2F, 30.6F, 1.8F, CubeDeformation.NONE)
            .texOffs(0, 0).addBox(15.0F, -43.4F, 39.4F, 2.0F, 31.4F, 1.8F, CubeDeformation.NONE)
            .texOffs(8, 0).addBox(-17.0F, -43.4F, 39.4F, 2.0F, 31.4F, 1.8F, CubeDeformation.NONE)
            .texOffs(36, 155).addBox(-15.0F, -43.4F, 39.4F, 30.0F, 2.8F, 1.8F, NSU), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(28, 206).addBox(-7.0F, -1.4318F, 0.0F, 13.2F, 2.8636F, 0.0F, N), PartPose.offsetAndRotation(-11.9F, -20.8F, -44.4F, -0.4324F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(55, 206).addBox(-7.0F, -1.4318F, 0.0F, 13.2F, 2.8636F, 0.0F, N), PartPose.offsetAndRotation(11.9F, -20.8F, -44.4F, 0.4324F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(231, 203).addBox(-5.7F, -1.4318F, 0.0F, 12.4F, 2.8636F, 0.0F, N), PartPose.offsetAndRotation(-11.9F, -32.7F, -44.4F, -0.4324F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(82, 206).addBox(-5.7F, -1.4318F, 0.0F, 12.4F, 2.8636F, 0.0F, N), PartPose.offsetAndRotation(11.9F, -32.7F, -44.4F, 0.4324F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(173, 206).addBox(-1.9583F, -1.1854F, 0.0F, 3.9166F, 2.3708F, 0.0F, N), PartPose.offsetAndRotation(-11.0F, -39.2F, -44.4F, -0.0654F, 0.3507F, 0.6557F));
        body.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(181, 206).addBox(-1.9583F, -1.1854F, 0.0F, 3.9166F, 2.3708F, 0.0F, N), PartPose.offsetAndRotation(11.0F, -39.2F, -44.4F, -0.0654F, -0.3507F, -0.6557F));
        body.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(107, 206).addBox(-6.318F, -1.1853F, 0.0F, 11.407F, 2.4099F, 0.0F, N), PartPose.offsetAndRotation(-5.05F, -40.2F, -44.4F, -0.5296F, 0.002F, -0.0362F));
        body.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(130, 206).addBox(-5.089F, -1.1853F, 0.0F, 11.407F, 2.4099F, 0.0F, N), PartPose.offsetAndRotation(5.05F, -40.2F, -44.4F, -0.5296F, -0.002F, 0.0362F));
        body.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(213, 182).addBox(-7.2F, -1.5556F, 0.0F, 14.0F, 3.1113F, 0.0F, N), PartPose.offsetAndRotation(-14.3F, -20.2F, -42.7F, -0.7854F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(212, 186).addBox(-7.2F, -1.5556F, 0.0F, 14.0F, 3.1113F, 0.0F, N), PartPose.offsetAndRotation(14.3F, -20.2F, -42.7F, 0.7854F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(159, 190).addBox(-6.55F, -1.5556F, 0.0F, 13.8F, 3.1113F, 0.0F, N), PartPose.offsetAndRotation(-14.3F, -33.55F, -42.7F, -0.7854F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(187, 190).addBox(-6.55F, -1.5556F, 0.0F, 13.8F, 3.1113F, 0.0F, N), PartPose.offsetAndRotation(14.3F, -33.55F, -42.7F, 0.7854F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(189, 206).addBox(-1.9579F, -1.1775F, 0.0F, 3.9159F, 2.355F, 0.0F, N), PartPose.offsetAndRotation(-13.4F, -40.9F, -42.7F, -0.1816F, 0.7008F, 0.5667F));
        body.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(197, 206).addBox(-1.9579F, -1.1775F, 0.0F, 3.9159F, 2.355F, 0.0F, N), PartPose.offsetAndRotation(13.4F, -40.9F, -42.7F, -0.1816F, -0.7008F, -0.5667F));
        body.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(203, 203).addBox(-7.3321F, -1.3124F, 0.0F, 13.6058F, 2.6425F, 0.0F, N), PartPose.offsetAndRotation(-6.25F, -41.9F, -42.7F, -0.993F, 0.0012F, -0.0312F));
        body.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(0, 206).addBox(-6.2737F, -1.3124F, 0.0F, 13.6058F, 2.6425F, 0.0F, N), PartPose.offsetAndRotation(6.25F, -41.9F, -42.7F, -0.993F, -0.0012F, 0.0312F));
        body.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(100, 200).addBox(-7.15F, -1.1402F, 0.0F, 14.2F, 2.2804F, 0.0F, N), PartPose.offsetAndRotation(-15.7F, -19.95F, -40.5F, -1.3045F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(129, 200).addBox(-7.15F, -1.1402F, 0.0F, 14.2F, 2.2804F, 0.0F, N), PartPose.offsetAndRotation(15.7F, -19.95F, -40.5F, 1.3045F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(158, 200).addBox(-7.05F, -1.1402F, 0.0F, 14.4F, 2.2804F, 0.0F, N), PartPose.offsetAndRotation(-15.7F, -34.05F, -40.5F, -1.3045F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(187, 200).addBox(-7.05F, -1.1402F, 0.0F, 14.4F, 2.2804F, 0.0F, N), PartPose.offsetAndRotation(15.7F, -34.05F, -40.5F, 1.3045F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(73, 209).addBox(-1.2044F, -1.2039F, 0.0F, 2.4089F, 2.4078F, 0.0F, N), PartPose.offsetAndRotation(-14.8F, -41.9F, -40.5F, -0.0548F, 1.2027F, 0.7854F));
        body.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(78, 209).addBox(-1.2044F, -1.2039F, 0.0F, 2.4089F, 2.4078F, 0.0F, N), PartPose.offsetAndRotation(14.8F, -41.9F, -40.5F, -0.0548F, -1.2027F, -0.7854F));
        body.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(216, 200).addBox(-7.2443F, -1.1413F, 0.0F, 14.2056F, 2.2848F, 0.0F, N), PartPose.offsetAndRotation(-6.95F, -42.9F, -40.5F, -1.301F, 0.0002F, -0.0287F));
        body.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(0, 203).addBox(-6.9613F, -1.1413F, 0.0F, 14.2056F, 2.2848F, 0.0F, N), PartPose.offsetAndRotation(6.95F, -42.9F, -40.5F, -1.301F, -0.0002F, 0.0287F));
        body.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(29, 203).addBox(-7.1F, -1.4F, 0.0F, 14.2F, 2.8F, 0.0F, N), PartPose.offsetAndRotation(-16.0F, -19.9F, -38.0F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(58, 203).addBox(-7.1F, -1.4F, 0.0F, 14.2F, 2.8F, 0.0F, N), PartPose.offsetAndRotation(16.0F, -19.9F, -38.0F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(87, 203).addBox(-7.2F, -1.4F, 0.0F, 14.4F, 2.8F, 0.0F, N), PartPose.offsetAndRotation(-16.0F, -34.2F, -38.0F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(116, 203).addBox(-7.2F, -1.4F, 0.0F, 14.4F, 2.8F, 0.0F, N), PartPose.offsetAndRotation(16.0F, -34.2F, -38.0F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(49, 209).addBox(-1.4F, -1.2042F, 0.0F, 2.8F, 2.4083F, 0.0F, N), PartPose.offsetAndRotation(-15.1F, -42.2F, -38.0F, -0.8442F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(55, 209).addBox(-1.4F, -1.2042F, 0.0F, 2.8F, 2.4083F, 0.0F, N), PartPose.offsetAndRotation(15.1F, -42.2F, -38.0F, -0.8442F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(145, 203).addBox(-7.1028F, -1.4F, 0.0F, 14.2056F, 2.8F, 0.0F, N), PartPose.offsetAndRotation(-7.1F, -43.2F, -38.0F, -1.5708F, 0.0F, -0.0282F));
        body.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(174, 203).addBox(-7.1028F, -1.4F, 0.0F, 14.2056F, 2.8F, 0.0F, N), PartPose.offsetAndRotation(7.1F, -43.2F, -38.0F, -1.5708F, 0.0F, 0.0282F));
        body.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(54, 104).addBox(-36.8F, -23.0F, -16.0F, 25.55F, 11.0F, 0.9F, NSWDU)
            .texOffs(200, 102).addBox(-11.25F, -23.0F, -16.0F, 25.75F, 11.0F, 0.9F, NSDU)
            .texOffs(107, 104).addBox(14.5F, -23.0F, -16.0F, 25.5F, 11.0F, 0.9F, NSDU)
            .texOffs(202, 178).addBox(-36.8F, -27.8F, -16.0F, 25.55F, 2.2F, 0.9F, NSDU)
            .texOffs(184, 170).addBox(-11.25F, -27.8F, -16.0F, 25.75F, 2.2F, 0.9F, NSDU)
            .texOffs(54, 179).addBox(14.5F, -27.8F, -16.0F, 25.5F, 2.2F, 0.9F, NSDU)
            .texOffs(0, 182).addBox(-36.8F, -32.4F, -16.0F, 25.55F, 2.2F, 0.9F, NSDU)
            .texOffs(40, 174).addBox(-11.25F, -32.4F, -16.0F, 25.75F, 2.2F, 0.9F, NSDU)
            .texOffs(107, 182).addBox(14.5F, -32.4F, -16.0F, 25.5F, 2.2F, 0.9F, NSDU)
            .texOffs(160, 182).addBox(-36.8F, -37.0F, -16.0F, 25.55F, 2.2F, 0.9F, NSDU)
            .texOffs(184, 174).addBox(-11.25F, -37.0F, -16.0F, 25.75F, 2.2F, 0.9F, NSDU)
            .texOffs(53, 183).addBox(14.5F, -37.0F, -16.0F, 25.5F, 2.2F, 0.9F, NSDU)
            .texOffs(100, 159).addBox(-36.8F, -42.6F, -16.0F, 25.55F, 3.2F, 0.9F, NSWU)
            .texOffs(125, 154).addBox(-11.25F, -42.6F, -16.0F, 25.75F, 3.2F, 0.9F, NSU)
            .texOffs(0, 160).addBox(14.5F, -42.6F, -16.0F, 25.5F, 3.2F, 0.9F, NSU)
            .texOffs(160, 114).addBox(-36.8F, -23.0F, 15.1F, 25.55F, 11.0F, 0.9F, NSDU)
            .texOffs(0, 104).addBox(-11.25F, -23.0F, 15.1F, 25.75F, 11.0F, 0.9F, NSDU)
            .texOffs(0, 116).addBox(14.5F, -23.0F, 15.1F, 25.5F, 11.0F, 0.9F, NSDU)
            .texOffs(0, 186).addBox(-36.8F, -27.8F, 15.1F, 25.55F, 2.2F, 0.9F, NSDU)
            .texOffs(94, 175).addBox(-11.25F, -27.8F, 15.1F, 25.75F, 2.2F, 0.9F, NSDU)
            .texOffs(106, 186).addBox(14.5F, -27.8F, 15.1F, 25.5F, 2.2F, 0.9F, NSDU)
            .texOffs(159, 186).addBox(-36.8F, -32.4F, 15.1F, 25.55F, 2.2F, 0.9F, NSWDU)
            .texOffs(0, 178).addBox(-11.25F, -32.4F, 15.1F, 25.75F, 2.2F, 0.9F, NSDU)
            .texOffs(53, 187).addBox(14.5F, -32.4F, 15.1F, 25.5F, 2.2F, 0.9F, NSDU)
            .texOffs(0, 190).addBox(-36.8F, -37.0F, 15.1F, 25.55F, 2.2F, 0.9F, NSWDU)
            .texOffs(148, 178).addBox(-11.25F, -37.0F, 15.1F, 25.75F, 2.2F, 0.9F, NSDU)
            .texOffs(106, 190).addBox(14.5F, -37.0F, 15.1F, 25.5F, 2.2F, 0.9F, NSDU)
            .texOffs(153, 160).addBox(-36.8F, -42.6F, 15.1F, 25.55F, 3.2F, 0.9F, NSWU)
            .texOffs(179, 155).addBox(-11.25F, -42.6F, 15.1F, 25.75F, 3.2F, 0.9F, NSU)
            .texOffs(53, 164).addBox(14.5F, -42.6F, 15.1F, 25.5F, 3.2F, 0.9F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(206, 160).addBox(-9.95F, -2.4042F, 0.0F, 19.9F, 4.8083F, 0.0F, N), PartPose.offsetAndRotation(-14.3F, -43.9F, -28.45F, -1.2754F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(106, 164).addBox(-9.95F, -2.4042F, 0.0F, 19.9F, 4.8083F, 0.0F, N), PartPose.offsetAndRotation(14.3F, -43.9F, -28.45F, -1.8662F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(205, 76).addBox(-9.95F, -6.0075F, 0.0F, 19.9F, 12.015F, 0.0F, N), PartPose.offsetAndRotation(-6.0F, -44.9F, -28.45F, -1.5208F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(0, 78).addBox(-9.95F, -6.0075F, 0.0F, 19.9F, 12.015F, 0.0F, N), PartPose.offsetAndRotation(6.0F, -44.9F, -28.45F, -1.6208F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(0, 165).addBox(-9.95F, -2.4042F, 0.0F, 19.9F, 4.8083F, 0.0F, N), PartPose.offsetAndRotation(-14.3F, -43.9F, -8.55F, -1.2754F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(146, 165).addBox(-9.95F, -2.4042F, 0.0F, 19.9F, 4.8083F, 0.0F, N), PartPose.offsetAndRotation(14.3F, -43.9F, -8.55F, -1.8662F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(205, 89).addBox(-9.95F, -6.0075F, 0.0F, 19.9F, 12.015F, 0.0F, N), PartPose.offsetAndRotation(-6.0F, -44.9F, -8.55F, -1.5208F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(0, 91).addBox(-9.95F, -6.0075F, 0.0F, 19.9F, 12.015F, 0.0F, N), PartPose.offsetAndRotation(6.0F, -44.9F, -8.55F, -1.6208F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(186, 165).addBox(-9.95F, -2.4042F, 0.0F, 19.9F, 4.8083F, 0.0F, N), PartPose.offsetAndRotation(-14.3F, -43.9F, 11.35F, -1.2754F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(40, 169).addBox(-9.95F, -2.4042F, 0.0F, 19.9F, 4.8083F, 0.0F, N), PartPose.offsetAndRotation(14.3F, -43.9F, 11.35F, -1.8662F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(40, 91).addBox(-9.95F, -6.0075F, 0.0F, 19.9F, 12.015F, 0.0F, N), PartPose.offsetAndRotation(-6.0F, -44.9F, 11.35F, -1.5208F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(80, 91).addBox(-9.95F, -6.0075F, 0.0F, 19.9F, 12.015F, 0.0F, N), PartPose.offsetAndRotation(6.0F, -44.9F, 11.35F, -1.6208F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(80, 169).addBox(-9.95F, -2.4042F, 0.0F, 19.9F, 4.8083F, 0.0F, N), PartPose.offsetAndRotation(-14.3F, -43.9F, 31.25F, -1.2754F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(0, 170).addBox(-9.95F, -2.4042F, 0.0F, 19.9F, 4.8083F, 0.0F, N), PartPose.offsetAndRotation(14.3F, -43.9F, 31.25F, -1.8662F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(120, 91).addBox(-9.95F, -6.0075F, 0.0F, 19.9F, 12.015F, 0.0F, N), PartPose.offsetAndRotation(-6.0F, -44.9F, 31.25F, -1.5208F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(160, 91).addBox(-9.95F, -6.0075F, 0.0F, 19.9F, 12.015F, 0.0F, N), PartPose.offsetAndRotation(6.0F, -44.9F, 31.25F, -1.6208F, 1.5708F, 0.0F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(48, 229).addBox(-10.6F, -15.4F, -45.0F, 21.2F, 0.8F, 0.0F, N)
            .texOffs(120, 230).addBox(-8.8F, -39.4F, -45.0F, 17.6F, 0.4F, 0.0F, N)
            .texOffs(166, 227).addBox(-16.6F, -43.2F, -38.4F, 33.2F, 0.8F, 0.0F, N)
            .texOffs(188, 209).addBox(-16.6F, -44.6F, -38.4F, 33.2F, 1.4F, 0.0F, N)
            .texOffs(166, 228).addBox(-12.0F, -45.2F, -38.4F, 24.0F, 0.6F, 0.0F, N)
            .texOffs(104, 197).addBox(-12.0F, -45.5F, -30.5F, 24.0F, 1.1F, 1.0F, NSWED)
            .texOffs(154, 197).addBox(-12.0F, -45.5F, -16.5F, 24.0F, 1.1F, 1.0F, NSWED)
            .texOffs(204, 197).addBox(-12.0F, -45.5F, -2.5F, 24.0F, 1.1F, 1.0F, NSWED)
            .texOffs(0, 200).addBox(-12.0F, -45.5F, 11.5F, 24.0F, 1.1F, 1.0F, NSWED)
            .texOffs(50, 200).addBox(-12.0F, -45.5F, 25.5F, 24.0F, 1.1F, 1.0F, NSWED), PartPose.ZERO);
        body_detail.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(86, 231).addBox(-1.6828F, -0.4982F, 0.0F, 3.3656F, 0.9964F, 0.0F, N), PartPose.offsetAndRotation(-11.6F, -14.2F, -44.4F, 0.0337F, 0.3745F, -0.5517F));
        body_detail.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(93, 231).addBox(-1.6828F, -0.4982F, 0.0F, 3.3656F, 0.9964F, 0.0F, N), PartPose.offsetAndRotation(11.6F, -14.2F, -44.4F, 0.0337F, -0.3745F, 0.5517F));
        body_detail.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(100, 231).addBox(-1.7121F, -0.4887F, 0.0F, 3.4242F, 0.9773F, 0.0F, N), PartPose.offsetAndRotation(-14.0F, -13.0F, -42.7F, 0.205F, 0.7544F, -0.3488F));
        body_detail.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(107, 231).addBox(-1.7121F, -0.4887F, 0.0F, 3.4242F, 0.9773F, 0.0F, N), PartPose.offsetAndRotation(14.0F, -13.0F, -42.7F, 0.205F, -0.7544F, 0.3488F));
        body_detail.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(120, 231).addBox(-1.1882F, -0.4981F, 0.0F, 2.3765F, 0.9962F, 0.0F, N), PartPose.offsetAndRotation(-15.4F, -12.5F, -40.5F, 0.31F, 1.2909F, -0.3217F));
        body_detail.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(125, 231).addBox(-1.1882F, -0.4981F, 0.0F, 2.3765F, 0.9962F, 0.0F, N), PartPose.offsetAndRotation(15.4F, -12.5F, -40.5F, 0.31F, -1.2909F, 0.3217F));
        body_detail.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(250, 230).addBox(-1.4F, -0.5F, 0.0F, 2.8F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(-15.7F, -12.4F, -38.0F, 0.6435F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(114, 231).addBox(-1.4F, -0.5F, 0.0F, 2.8F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(15.7F, -12.4F, -38.0F, 0.6435F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(214, 228).addBox(-9.95F, -0.4F, 0.0F, 19.9F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -42.8F, -28.45F, 0.0F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(91, 229).addBox(-9.95F, -0.4F, 0.0F, 19.9F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(16.6F, -42.8F, -28.45F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(131, 229).addBox(-9.95F, -0.4F, 0.0F, 19.9F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -42.8F, -8.55F, 0.0F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(171, 229).addBox(-9.95F, -0.4F, 0.0F, 19.9F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(16.6F, -42.8F, -8.55F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(211, 229).addBox(-9.95F, -0.4F, 0.0F, 19.9F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -42.8F, 11.35F, 0.0F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(0, 230).addBox(-9.95F, -0.4F, 0.0F, 19.9F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(16.6F, -42.8F, 11.35F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(40, 230).addBox(-9.95F, -0.4F, 0.0F, 19.9F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -42.8F, 31.25F, 0.0F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(80, 230).addBox(-9.95F, -0.4F, 0.0F, 19.9F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(16.6F, -42.8F, 31.25F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(0, 228).addBox(-16.6F, -0.4F, 0.0F, 33.2F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -42.8F, 41.2F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(188, 211).addBox(-16.6F, -0.7F, 0.0F, 33.2F, 1.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -43.9F, 41.2F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(0, 229).addBox(-12.0F, -0.4F, 0.0F, 24.0F, 0.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -44.8F, 41.2F, 3.1416F, 0.0F, 3.1416F));
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(141, 128).addBox(2.8F, -36.6F, -45.4F, 6.0F, 5.6F, 0.6F, CubeDeformation.NONE)
            .texOffs(141, 135).addBox(-8.8F, -36.6F, -45.4F, 6.0F, 5.6F, 0.6F, CubeDeformation.NONE)
            .texOffs(186, 149).addBox(0.0F, -19.0F, -45.5F, 10.4F, 4.2F, 0.9F, NSEDU)
            .texOffs(209, 149).addBox(-10.4F, -19.0F, -45.5F, 10.4F, 4.2F, 0.9F, NSWDU)
            .texOffs(53, 116).addBox(-5.6F, -17.4F, -51.0F, 11.2F, 5.8F, 5.4F, NSWEU)
            .texOffs(93, 209).addBox(-0.9F, -17.6F, -51.5F, 1.8F, 1.6F, 0.5F, WEU)
            .texOffs(95, 128).addBox(-4.0F, -29.0F, -45.12F, 8.0F, 8.0F, 0.0F, N)
            .texOffs(232, 149).addBox(-1.5F, -23.4F, -53.6F, 3.0F, 2.0F, 3.2F, CubeDeformation.NONE)
            .texOffs(198, 126).addBox(15.4F, -24.4F, 41.1F, 1.8F, 9.8F, 0.4F, CubeDeformation.NONE)
            .texOffs(203, 126).addBox(-17.2F, -24.4F, 41.1F, 1.8F, 9.8F, 0.4F, CubeDeformation.NONE)
            .texOffs(0, 138).addBox(-15.4F, -14.0F, 39.4F, 30.8F, 3.4F, 2.0F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(66, 33).addBox(-15.4F, -14.4F, 0.0F, 30.8F, 28.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -28.2F, -36.6F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(236, 33).addBox(14.4F, -20.6F, -13.6F, 3.4F, 23.2F, 1.0F, NSEDU)
            .texOffs(0, 34).addBox(-17.8F, -20.6F, -13.6F, 3.4F, 23.2F, 1.0F, NSWDU)
            .texOffs(208, 126).addBox(-4.0F, 12.0F, -46.6F, 8.0F, 8.0F, 1.6F, NWEDU)
            .texOffs(0, 128).addBox(-4.0F, -16.0F, -46.6F, 8.0F, 8.0F, 1.6F, NWEDU)
            .texOffs(128, 33).addBox(0.0F, 13.5F, -14.0F, 15.4F, 26.5F, 2.2F, NSEU)
            .texOffs(164, 33).addBox(0.0F, -13.25F, -14.0F, 15.4F, 26.75F, 2.2F, NSE)
            .texOffs(200, 33).addBox(0.0F, -39.8F, -14.0F, 15.4F, 26.55F, 2.2F, NSE)
            .texOffs(66, 62).addBox(-15.4F, 13.5F, -14.0F, 15.4F, 26.5F, 2.2F, NSWU)
            .texOffs(102, 62).addBox(-15.4F, -13.25F, -14.0F, 15.4F, 26.75F, 2.2F, NSW)
            .texOffs(138, 62).addBox(-15.4F, -39.8F, -14.0F, 15.4F, 26.55F, 2.2F, NSW)
            .texOffs(95, 136).addBox(-5.9F, 45.5F, -18.2F, 11.8F, 5.8F, 0.9F, NSWEU)
            .texOffs(54, 128).addBox(-1.7F, 49.6F, -11.6F, 3.4F, 6.6F, 3.0F, NSWED)
            .texOffs(40, 128).addBox(-2.0F, 54.0F, -12.4F, 4.0F, 7.0F, 2.6F, CubeDeformation.NONE)
            .texOffs(121, 136).addBox(-2.3F, 55.6F, -10.2F, 4.6F, 4.8F, 1.4F, CubeDeformation.NONE)
            .texOffs(245, 149).addBox(-2.2F, 49.8F, -0.8F, 4.4F, 4.4F, 0.8F, CubeDeformation.NONE)
            .texOffs(135, 116).addBox(9.4F, -7.4F, -7.4F, 1.6F, 10.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(67, 128).addBox(9.4F, -5.9F, -8.0F, 1.6F, 7.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(120, 149).addBox(9.4F, -4.4F, -8.6F, 1.6F, 4.8F, 0.5F, SWEDU)
            .texOffs(140, 116).addBox(-11.0F, -7.4F, -7.4F, 1.6F, 10.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(72, 128).addBox(-11.0F, -5.9F, -8.0F, 1.6F, 7.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(7, 150).addBox(-11.0F, -4.4F, -8.6F, 1.6F, 4.8F, 0.5F, SWEDU)
            .texOffs(145, 116).addBox(9.4F, -21.4F, -7.4F, 1.6F, 10.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(77, 128).addBox(9.4F, -19.9F, -8.0F, 1.6F, 7.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(12, 150).addBox(9.4F, -18.4F, -8.6F, 1.6F, 4.8F, 0.5F, SWEDU)
            .texOffs(150, 116).addBox(-11.0F, -21.4F, -7.4F, 1.6F, 10.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(82, 128).addBox(-11.0F, -19.9F, -8.0F, 1.6F, 7.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(17, 150).addBox(-11.0F, -18.4F, -8.6F, 1.6F, 4.8F, 0.5F, SWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(241, 182).addBox(-3.6682F, -1.7F, 0.0F, 7.3364F, 3.4F, 0.0F, N), PartPose.offsetAndRotation(16.1F, -10.475F, -4.6F, 0.0F, -0.5767F, -1.5708F));
        trim.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(240, 186).addBox(-3.6682F, -1.7F, 0.0F, 7.3364F, 3.4F, 0.0F, N), PartPose.offsetAndRotation(16.1F, -10.475F, 22.6F, -3.1416F, 0.5767F, -1.5708F));
        trim.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(134, 142).addBox(-44.0F, -11.8F, -12.6F, 28.0F, 3.2F, 2.0F, NSWDU)
            .texOffs(66, 143).addBox(-16.0F, -11.8F, -12.6F, 28.0F, 3.2F, 2.0F, NSU)
            .texOffs(194, 143).addBox(12.0F, -11.8F, -12.6F, 28.0F, 3.2F, 2.0F, NSEU)
            .texOffs(0, 144).addBox(-44.0F, -11.8F, 10.6F, 28.0F, 3.2F, 2.0F, NSWDU)
            .texOffs(126, 148).addBox(-16.0F, -11.8F, 10.6F, 28.0F, 3.2F, 2.0F, NSU)
            .texOffs(60, 149).addBox(12.0F, -11.8F, 10.6F, 28.0F, 3.2F, 2.0F, NSEU)
            .texOffs(21, 209).addBox(-34.45F, -41.85F, -16.4F, 2.9F, 1.9F, 0.4F, NWEDU)
            .texOffs(28, 209).addBox(32.55F, -41.85F, -16.4F, 2.9F, 1.9F, 0.4F, NWEDU)
            .texOffs(35, 209).addBox(-34.45F, -41.85F, 16.0F, 2.9F, 1.9F, 0.4F, SWEDU)
            .texOffs(42, 209).addBox(32.55F, -41.85F, 16.0F, 2.9F, 1.9F, 0.4F, SWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(215, 190).addBox(-3.6682F, -1.7F, 0.0F, 7.3364F, 3.4F, 0.0F, N), PartPose.offsetAndRotation(-16.1F, -10.475F, -4.6F, 0.0F, -0.5767F, -1.5708F));
        trim.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(230, 190).addBox(-3.6682F, -1.7F, 0.0F, 7.3364F, 3.4F, 0.0F, N), PartPose.offsetAndRotation(-16.1F, -10.475F, 22.6F, -3.1416F, 0.5767F, -1.5708F));
        trim.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(16, 0).addBox(-39.6F, -16.2F, 0.0F, 79.2F, 32.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -42.4F, 1.4F, 1.5708F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(228, 126).addBox(-4.6F, -4.6F, -0.35F, 9.2F, 9.2F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -47.15F, -16.0F, -1.6406F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(20, 128).addBox(-4.6F, -4.6F, -0.35F, 9.2F, 9.2F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -47.15F, 12.0F, -1.6406F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(120, 170).addBox(-7.0838F, -1.5F, -0.9F, 14.1676F, 3.0F, 1.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(5.9F, -10.0F, -47.3F, 0.0F, -0.8453F, 0.0F));
        trim.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(152, 170).addBox(-7.0838F, -1.5F, -0.9F, 14.1676F, 3.0F, 1.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(-5.9F, -10.0F, -47.3F, -3.1416F, -0.8453F, 3.1416F));
        trim.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(98, 209).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -4.0F, -52.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(124, 227).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -1.0F, -52.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(160, 227).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -23.0F, -48.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(163, 227).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -25.2F, -48.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(140, 227).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(12.0F, -6.0F, 2.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(144, 227).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-12.0F, -6.0F, 2.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(148, 227).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(12.0F, -6.0F, 16.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(152, 227).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-12.0F, -6.0F, 16.0F, 0.0F, 1.5708F, 0.0F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(247, 0).addBox(14.7F, -42.6F, -37.1F, 0.6F, 28.6F, 1.4F, NSWE)
            .texOffs(247, 31).addBox(14.7F, -42.6F, -22.1F, 0.6F, 28.6F, 1.4F, NSWE)
            .texOffs(16, 33).addBox(14.7F, -42.6F, -7.1F, 0.6F, 28.6F, 1.4F, NSWE)
            .texOffs(21, 33).addBox(14.7F, -42.6F, 7.9F, 0.6F, 28.6F, 1.4F, NSWE)
            .texOffs(26, 33).addBox(14.7F, -42.6F, 22.9F, 0.6F, 28.6F, 1.4F, NSWE)
            .texOffs(31, 33).addBox(14.7F, -42.6F, 37.7F, 0.6F, 28.6F, 1.4F, NSWE)
            .texOffs(87, 128).addBox(15.9F, -21.5F, -20.4F, 0.3F, 8.5F, 0.5F, SEDU)
            .texOffs(89, 128).addBox(15.9F, -21.5F, -8.1F, 0.3F, 8.5F, 0.5F, NSEDU)
            .texOffs(83, 209).addBox(15.8F, -17.8F, -10.2F, 0.6F, 1.0F, 1.6F, NSEDU)
            .texOffs(36, 33).addBox(-15.3F, -42.6F, -37.1F, 0.6F, 28.6F, 1.4F, NSWE)
            .texOffs(41, 33).addBox(-15.3F, -42.6F, -22.1F, 0.6F, 28.6F, 1.4F, NSWE)
            .texOffs(46, 33).addBox(-15.3F, -42.6F, -7.1F, 0.6F, 28.6F, 1.4F, NSWE)
            .texOffs(51, 33).addBox(-15.3F, -42.6F, 7.9F, 0.6F, 28.6F, 1.4F, NSWE)
            .texOffs(56, 33).addBox(-15.3F, -42.6F, 22.9F, 0.6F, 28.6F, 1.4F, NSWE)
            .texOffs(61, 33).addBox(-15.3F, -42.6F, 37.7F, 0.6F, 28.6F, 1.4F, NSWE)
            .texOffs(91, 128).addBox(-16.2F, -21.5F, -20.4F, 0.3F, 8.5F, 0.5F, SWDU)
            .texOffs(93, 128).addBox(-16.2F, -21.5F, -8.1F, 0.3F, 8.5F, 0.5F, NSWDU)
            .texOffs(88, 209).addBox(-16.6F, -17.8F, -10.2F, 0.6F, 1.0F, 1.6F, NSWDU)
            .texOffs(251, 190).addBox(15.6F, -19.3F, 41.2F, 1.4F, 2.5F, 0.7F, SWEDU)
            .texOffs(59, 191).addBox(-17.0F, -19.3F, 41.2F, 1.4F, 2.5F, 0.7F, SWEDU)
            .texOffs(160, 223).addBox(0.0F, -12.6F, 41.3F, 14.0F, 1.2F, 0.3F, SEDU)
            .texOffs(189, 223).addBox(-14.0F, -12.6F, 41.3F, 14.0F, 1.2F, 0.3F, SWDU)
            .texOffs(72, 226).addBox(1.25F, -42.55F, 41.0F, 2.3F, 1.4F, 0.4F, SWEDU)
            .texOffs(78, 227).addBox(-1.15F, -42.55F, 41.0F, 2.3F, 1.4F, 0.4F, SWEDU)
            .texOffs(84, 227).addBox(-3.55F, -42.55F, 41.0F, 2.3F, 1.4F, 0.4F, SWEDU), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(0, 194).addBox(-36.4F, -23.2F, -16.5F, 25.15F, 1.4F, 0.9F, NSDU)
            .texOffs(0, 197).addBox(-11.25F, -23.2F, -16.5F, 25.0F, 1.4F, 0.9F, NSDU)
            .texOffs(72, 194).addBox(13.75F, -23.2F, -16.5F, 25.25F, 1.4F, 0.9F, NSDU)
            .texOffs(156, 230).addBox(-20.4F, -13.5F, -16.2F, 12.8F, 0.5F, 0.3F, NEDU)
            .texOffs(183, 230).addBox(-20.4F, -21.5F, -16.2F, 12.8F, 0.5F, 0.3F, NEDU)
            .texOffs(237, 230).addBox(6.0F, -13.4F, -17.8F, 6.0F, 0.7F, 0.3F, N)
            .texOffs(125, 194).addBox(-36.4F, -23.2F, 15.7F, 25.15F, 1.4F, 0.9F, NSDU)
            .texOffs(52, 197).addBox(-11.25F, -23.2F, 15.7F, 25.0F, 1.4F, 0.9F, NSDU)
            .texOffs(178, 194).addBox(13.75F, -23.2F, 15.7F, 25.25F, 1.4F, 0.9F, NSDU)
            .texOffs(210, 230).addBox(-20.4F, -13.5F, 15.9F, 12.8F, 0.5F, 0.3F, SEDU)
            .texOffs(0, 231).addBox(-20.4F, -21.5F, 15.9F, 12.8F, 0.5F, 0.3F, SEDU)
            .texOffs(27, 231).addBox(6.0F, -13.4F, 17.6F, 6.0F, 0.7F, 0.3F, SE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(40, 231).addBox(-2.839F, -0.22F, -0.22F, 5.678F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(2.1F, -7.5F, -53.6F, 1.8602F, -1.1575F, -1.837F));
        trim_detail.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(66, 231).addBox(-2.0273F, -0.22F, -0.22F, 4.0546F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(1.9F, -6.9F, -58.1F, -0.753F, -1.2145F, 0.7854F));
        trim_detail.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(53, 231).addBox(-2.839F, -0.22F, -0.22F, 5.678F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(-2.1F, -7.5F, -53.6F, 1.2814F, -1.1575F, -1.3045F));
        trim_detail.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(76, 231).addBox(-2.0273F, -0.22F, -0.22F, 4.0546F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(-1.9F, -6.9F, -58.1F, -2.3886F, -1.2145F, 2.3562F));
        trim_detail.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(32, 150).addBox(-0.5F, -2.2F, -0.4F, 1.0F, 4.4F, 0.8F, NWEDU), PartPose.offsetAndRotation(0.0F, -12.6F, -56.8F, -1.3963F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(93, 218).addBox(-8.8F, -1.2F, -0.3899F, 17.6F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -12.8F, -52.0F, -1.2566F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(130, 219).addBox(-8.8F, -1.2F, -0.3899F, 17.6F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -12.8F, -52.0F, -0.6283F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(167, 219).addBox(-8.8F, -1.2F, -0.3899F, 17.6F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -12.8F, -52.0F, 0.0F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(204, 219).addBox(-8.8F, -1.2F, -0.3899F, 17.6F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -12.8F, -52.0F, 0.6283F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(0, 220).addBox(-8.8F, -1.2F, -0.3899F, 17.6F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -12.8F, -52.0F, 1.2566F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(37, 220).addBox(-8.8F, -1.2F, -0.3899F, 17.6F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -12.8F, -52.0F, 1.885F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(74, 220).addBox(-8.8F, -1.2F, -0.3899F, 17.6F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -12.8F, -52.0F, 2.5133F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(111, 221).addBox(-8.8F, -1.2F, -0.3899F, 17.6F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -12.8F, -52.0F, 3.1416F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(148, 221).addBox(-8.8F, -1.2F, -0.3899F, 17.6F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -12.8F, -52.0F, -2.5133F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(185, 221).addBox(-8.8F, -1.2F, -0.3899F, 17.6F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -12.8F, -52.0F, -1.885F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(243, 225).addBox(-1.6F, -0.8F, -0.3314F, 3.2F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(0.0F, -2.6F, -52.0F, -1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(0, 226).addBox(-1.6F, -0.8F, -0.3314F, 3.2F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(0.0F, -2.6F, -52.0F, -0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(8, 226).addBox(-1.6F, -0.8F, -0.3314F, 3.2F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(0.0F, -2.6F, -52.0F, 0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(16, 226).addBox(-1.6F, -0.8F, -0.3314F, 3.2F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(0.0F, -2.6F, -52.0F, 1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(24, 226).addBox(-1.6F, -0.8F, -0.3314F, 3.2F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(0.0F, -2.6F, -52.0F, 1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(32, 226).addBox(-1.6F, -0.8F, -0.3314F, 3.2F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(0.0F, -2.6F, -52.0F, 2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(40, 226).addBox(-1.6F, -0.8F, -0.3314F, 3.2F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(0.0F, -2.6F, -52.0F, -2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(48, 226).addBox(-1.6F, -0.8F, -0.3314F, 3.2F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(0.0F, -2.6F, -52.0F, -1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(56, 226).addBox(-1.5F, -0.3F, -0.3F, 3.0F, 0.6F, 0.6F, NSWDU), PartPose.offsetAndRotation(0.0F, -23.0F, -49.1F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(167, 209).addBox(-0.3175F, -1.1F, -0.55F, 0.6351F, 2.2F, 0.55F, N), PartPose.offsetAndRotation(0.0F, -24.1F, -48.0F, -3.1416F, 0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(170, 209).addBox(-0.3175F, -1.1F, -0.55F, 0.6351F, 2.2F, 0.55F, N), PartPose.offsetAndRotation(0.0F, -24.1F, -48.0F, -3.1416F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(173, 209).addBox(-0.3175F, -1.1F, -0.55F, 0.6351F, 2.2F, 0.55F, N), PartPose.offsetAndRotation(0.0F, -24.1F, -48.0F, 0.0F, 0.5236F, 3.1416F));
        trim_detail.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(176, 209).addBox(-0.3175F, -1.1F, -0.55F, 0.6351F, 2.2F, 0.55F, N), PartPose.offsetAndRotation(0.0F, -24.1F, -48.0F, 0.0F, -0.5236F, -3.1416F));
        trim_detail.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(179, 209).addBox(-0.3175F, -1.1F, -0.55F, 0.6351F, 2.2F, 0.55F, N), PartPose.offsetAndRotation(0.0F, -24.1F, -48.0F, -3.1416F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(182, 209).addBox(-0.3175F, -1.1F, -0.55F, 0.6351F, 2.2F, 0.55F, N), PartPose.offsetAndRotation(0.0F, -24.1F, -48.0F, -3.1416F, -0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(0, 212).addBox(-12.0F, -0.84F, -0.3479F, 24.0F, 0.84F, 0.6959F, D), PartPose.offsetAndRotation(0.0F, -6.0F, 2.0F, -2.7489F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(50, 212).addBox(-12.0F, -0.84F, -0.3479F, 24.0F, 0.84F, 0.6959F, D), PartPose.offsetAndRotation(0.0F, -6.0F, 2.0F, -1.9635F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(100, 212).addBox(-12.0F, -0.84F, -0.3479F, 24.0F, 0.84F, 0.6959F, D), PartPose.offsetAndRotation(0.0F, -6.0F, 2.0F, -1.1781F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(150, 213).addBox(-12.0F, -0.84F, -0.3479F, 24.0F, 0.84F, 0.6959F, D), PartPose.offsetAndRotation(0.0F, -6.0F, 2.0F, -0.3927F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(200, 213).addBox(-12.0F, -0.84F, -0.3479F, 24.0F, 0.84F, 0.6959F, D), PartPose.offsetAndRotation(0.0F, -6.0F, 2.0F, 0.3927F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(0, 214).addBox(-12.0F, -0.84F, -0.3479F, 24.0F, 0.84F, 0.6959F, D), PartPose.offsetAndRotation(0.0F, -6.0F, 2.0F, 1.1781F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(50, 214).addBox(-12.0F, -0.84F, -0.3479F, 24.0F, 0.84F, 0.6959F, D), PartPose.offsetAndRotation(0.0F, -6.0F, 2.0F, 1.9635F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(100, 214).addBox(-12.0F, -0.84F, -0.3479F, 24.0F, 0.84F, 0.6959F, D), PartPose.offsetAndRotation(0.0F, -6.0F, 2.0F, 2.7489F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(150, 215).addBox(-12.0F, -0.84F, -0.3479F, 24.0F, 0.84F, 0.6959F, D), PartPose.offsetAndRotation(0.0F, -6.0F, 16.0F, -2.7489F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(200, 215).addBox(-12.0F, -0.84F, -0.3479F, 24.0F, 0.84F, 0.6959F, D), PartPose.offsetAndRotation(0.0F, -6.0F, 16.0F, -1.9635F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(0, 216).addBox(-12.0F, -0.84F, -0.3479F, 24.0F, 0.84F, 0.6959F, D), PartPose.offsetAndRotation(0.0F, -6.0F, 16.0F, -1.1781F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(50, 216).addBox(-12.0F, -0.84F, -0.3479F, 24.0F, 0.84F, 0.6959F, D), PartPose.offsetAndRotation(0.0F, -6.0F, 16.0F, -0.3927F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(100, 216).addBox(-12.0F, -0.84F, -0.3479F, 24.0F, 0.84F, 0.6959F, D), PartPose.offsetAndRotation(0.0F, -6.0F, 16.0F, 0.3927F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(150, 217).addBox(-12.0F, -0.84F, -0.3479F, 24.0F, 0.84F, 0.6959F, D), PartPose.offsetAndRotation(0.0F, -6.0F, 16.0F, 1.1781F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(200, 217).addBox(-12.0F, -0.84F, -0.3479F, 24.0F, 0.84F, 0.6959F, D), PartPose.offsetAndRotation(0.0F, -6.0F, 16.0F, 1.9635F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(0, 218).addBox(-12.0F, -0.84F, -0.3479F, 24.0F, 0.84F, 0.6959F, D), PartPose.offsetAndRotation(0.0F, -6.0F, 16.0F, 2.7489F, 0.0F, -3.1416F));
    }

    private static void ballMount(PartDefinition root) {
        PartDefinition ball_mount = root.addOrReplaceChild("ball_mount", CubeListBuilder.create()
            .texOffs(245, 223).addBox(-2.0F, 2.85F, -7.95F, 4.0F, 0.7F, 0.7F, CubeDeformation.NONE), PartPose.offset(0.0F, 14.0F, -58.0F));
        ball_mount.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(205, 206).addBox(-1.1F, -1.35F, -0.4386F, 2.2F, 1.35F, 0.8773F, D), PartPose.offsetAndRotation(0.0F, 0.3F, 0.0F, -1.2566F, 0.0F, 1.5708F));
        ball_mount.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(212, 206).addBox(-1.1F, -1.35F, -0.4386F, 2.2F, 1.35F, 0.8773F, D), PartPose.offsetAndRotation(0.0F, 0.3F, 0.0F, -0.6283F, 0.0F, 1.5708F));
        ball_mount.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(219, 206).addBox(-1.1F, -1.35F, -0.4386F, 2.2F, 1.35F, 0.8773F, D), PartPose.offsetAndRotation(0.0F, 0.3F, 0.0F, 0.0F, 0.0F, 1.5708F));
        ball_mount.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(226, 206).addBox(-1.1F, -1.35F, -0.4386F, 2.2F, 1.35F, 0.8773F, D), PartPose.offsetAndRotation(0.0F, 0.3F, 0.0F, 0.6283F, 0.0F, 1.5708F));
        ball_mount.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(233, 206).addBox(-1.1F, -1.35F, -0.4386F, 2.2F, 1.35F, 0.8773F, D), PartPose.offsetAndRotation(0.0F, 0.3F, 0.0F, 1.2566F, 0.0F, 1.5708F));
        ball_mount.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(240, 206).addBox(-1.1F, -1.35F, -0.4386F, 2.2F, 1.35F, 0.8773F, D), PartPose.offsetAndRotation(0.0F, 0.3F, 0.0F, 1.885F, 0.0F, 1.5708F));
        ball_mount.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(247, 206).addBox(-1.1F, -1.35F, -0.4386F, 2.2F, 1.35F, 0.8773F, D), PartPose.offsetAndRotation(0.0F, 0.3F, 0.0F, 2.5133F, 0.0F, 1.5708F));
        ball_mount.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(0, 209).addBox(-1.1F, -1.35F, -0.4386F, 2.2F, 1.35F, 0.8773F, D), PartPose.offsetAndRotation(0.0F, 0.3F, 0.0F, 3.1416F, 0.0F, 1.5708F));
        ball_mount.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(7, 209).addBox(-1.1F, -1.35F, -0.4386F, 2.2F, 1.35F, 0.8773F, D), PartPose.offsetAndRotation(0.0F, 0.3F, 0.0F, -2.5133F, 0.0F, 1.5708F));
        ball_mount.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(14, 209).addBox(-1.1F, -1.35F, -0.4386F, 2.2F, 1.35F, 0.8773F, D), PartPose.offsetAndRotation(0.0F, 0.3F, 0.0F, -1.885F, 0.0F, 1.5708F));
        ball_mount.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(61, 209).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 1.5708F, 0.0F, 0.0F));
        ball_mount.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(67, 209).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -0.8F, 0.0F, -1.5708F, 0.0F, 0.0F));
        ball_mount.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(108, 209).addBox(-0.3314F, -0.8F, -0.7F, 0.6627F, 0.8F, 1.4F, D), PartPose.offsetAndRotation(0.0F, 1.9F, 0.0F, -1.5708F, 0.3927F, 0.0F));
        ball_mount.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(113, 209).addBox(-0.3314F, -0.8F, -0.7F, 0.6627F, 0.8F, 1.4F, D), PartPose.offsetAndRotation(0.0F, 1.9F, 0.0F, -1.5708F, 1.1781F, 0.0F));
        ball_mount.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(118, 209).addBox(-0.3314F, -0.8F, -0.7F, 0.6627F, 0.8F, 1.4F, D), PartPose.offsetAndRotation(0.0F, 1.9F, 0.0F, 1.5708F, 1.1781F, 3.1416F));
        ball_mount.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(123, 209).addBox(-0.3314F, -0.8F, -0.7F, 0.6627F, 0.8F, 1.4F, D), PartPose.offsetAndRotation(0.0F, 1.9F, 0.0F, 1.5708F, 0.3927F, 3.1416F));
        ball_mount.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(128, 209).addBox(-0.3314F, -0.8F, -0.7F, 0.6627F, 0.8F, 1.4F, D), PartPose.offsetAndRotation(0.0F, 1.9F, 0.0F, 1.5708F, -0.3927F, -3.1416F));
        ball_mount.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(133, 209).addBox(-0.3314F, -0.8F, -0.7F, 0.6627F, 0.8F, 1.4F, D), PartPose.offsetAndRotation(0.0F, 1.9F, 0.0F, 1.5708F, -1.1781F, -3.1416F));
        ball_mount.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(138, 209).addBox(-0.3314F, -0.8F, -0.7F, 0.6627F, 0.8F, 1.4F, D), PartPose.offsetAndRotation(0.0F, 1.9F, 0.0F, -1.5708F, -1.1781F, 0.0F));
        ball_mount.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(143, 209).addBox(-0.3314F, -0.8F, -0.7F, 0.6627F, 0.8F, 1.4F, D), PartPose.offsetAndRotation(0.0F, 1.9F, 0.0F, -1.5708F, -0.3927F, 0.0F));
        ball_mount.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(136, 227).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 1.2F, 0.0F, -1.5708F, 0.0F, 0.0F));
        ball_mount.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(208, 136).addBox(-1.6F, 56.0F, -7.6F, 3.2F, 5.0F, 1.6F, CubeDeformation.NONE)
            .texOffs(248, 126).addBox(-1.0F, 60.8F, -7.6F, 2.0F, 8.2F, 1.6F, NSWEU), PartPose.offsetAndRotation(0.0F, 10.0F, 58.0F, -1.5708F, 0.0F, 0.0F));
    }

    private static void wheelL1(PartDefinition root) {
        PartDefinition wheel_l1 = root.addOrReplaceChild("wheel_l1", CubeListBuilder.create()
            .texOffs(163, 209).addBox(1.6319F, -0.744F, -0.744F, 0.48F, 1.488F, 1.488F, NSEDU)
            .texOffs(130, 231).addBox(1.7819F, -1.3758F, 0.4536F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(130, 231).addBox(1.7819F, -0.216F, 1.1232F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(130, 231).addBox(1.7819F, 0.9438F, 0.4536F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(130, 231).addBox(1.7819F, 0.9438F, -0.8856F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(130, 231).addBox(1.7819F, -0.216F, -1.5552F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(130, 231).addBox(1.7819F, -1.3758F, -0.8856F, 0.292F, 0.432F, 0.432F, NSEDU), PartPose.offset(14.4F, 18.0F, 2.0F));
        wheel_l1.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_l1.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_l1.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_l1.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_l1.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_l1.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_l1.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_l1.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_l1.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_l1.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_l1.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_l1.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_l1.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_l1.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_l1.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_l1.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_l1.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(87, 116).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(2.4F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l1.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(111, 116).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-2.4F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l1.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.636F, 0.0F, 0.0F, -3.1416F, -1.309F, 1.5708F));
        wheel_l1.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.636F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_l1.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.636F, 0.0F, 0.0F, -3.1416F, -0.2618F, 1.5708F));
        wheel_l1.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.636F, 0.0F, 0.0F, -3.1416F, 0.2618F, 1.5708F));
        wheel_l1.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.636F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_l1.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.636F, 0.0F, 0.0F, -3.1416F, 1.309F, 1.5708F));
        wheel_l1.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.636F, 0.0F, 0.0F, 0.0F, 1.309F, -1.5708F));
        wheel_l1.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.636F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_l1.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.636F, 0.0F, 0.0F, 0.0F, 0.2618F, -1.5708F));
        wheel_l1.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.636F, 0.0F, 0.0F, 0.0F, -0.2618F, -1.5708F));
        wheel_l1.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.636F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_l1.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.636F, 0.0F, 0.0F, 0.0F, -1.309F, -1.5708F));
        wheel_l1.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(111, 128).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(1.8319F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l1.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(126, 128).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(0.7319F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l1.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(185, 209).addBox(-0.38F, -0.5208F, -0.5208F, 0.4F, 1.0416F, 1.0416F, NSEDU), PartPose.offsetAndRotation(2.1119F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelR1(PartDefinition root) {
        PartDefinition wheel_r1 = root.addOrReplaceChild("wheel_r1", CubeListBuilder.create(), PartPose.offset(-14.4F, 18.0F, 2.0F));
        wheel_r1.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_r1.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_r1.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_r1.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_r1.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_r1.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_r1.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_r1.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_r1.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_r1.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_r1.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_r1.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_r1.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_r1.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_r1.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_r1.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_r1.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(87, 116).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-2.4F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r1.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(111, 116).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(2.4F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r1.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.636F, 0.0F, 0.0F, 0.0F, 1.309F, 1.5708F));
        wheel_r1.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.636F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_r1.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.636F, 0.0F, 0.0F, 0.0F, 0.2618F, 1.5708F));
        wheel_r1.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.636F, 0.0F, 0.0F, 0.0F, -0.2618F, 1.5708F));
        wheel_r1.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.636F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_r1.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.636F, 0.0F, 0.0F, 0.0F, -1.309F, 1.5708F));
        wheel_r1.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.636F, 0.0F, 0.0F, 3.1416F, -1.309F, -1.5708F));
        wheel_r1.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.636F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_r1.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.636F, 0.0F, 0.0F, 3.1416F, -0.2618F, -1.5708F));
        wheel_r1.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.636F, 0.0F, 0.0F, 3.1416F, 0.2618F, -1.5708F));
        wheel_r1.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.636F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_r1.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.636F, 0.0F, 0.0F, 3.1416F, 1.309F, -1.5708F));
        wheel_r1.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(111, 128).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(-1.8319F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r1.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(126, 128).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(-0.7319F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r1.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(163, 209).addBox(1.6319F, -0.744F, -0.744F, 0.48F, 1.488F, 1.488F, NSEDU)
            .texOffs(130, 231).addBox(1.7819F, -1.3758F, 0.4536F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(130, 231).addBox(1.7819F, -0.216F, 1.1232F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(130, 231).addBox(1.7819F, 0.9438F, 0.4536F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(130, 231).addBox(1.7819F, 0.9438F, -0.8856F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(130, 231).addBox(1.7819F, -0.216F, -1.5552F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(130, 231).addBox(1.7819F, -1.3758F, -0.8856F, 0.292F, 0.432F, 0.432F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_r1.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(185, 209).addBox(-0.38F, -0.5208F, -0.5208F, 0.4F, 1.0416F, 1.0416F, NSEDU), PartPose.offsetAndRotation(-2.1119F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
    }

    private static void wheelL2(PartDefinition root) {
        PartDefinition wheel_l2 = root.addOrReplaceChild("wheel_l2", CubeListBuilder.create()
            .texOffs(163, 209).addBox(1.6319F, -0.744F, -0.744F, 0.48F, 1.488F, 1.488F, NSEDU)
            .texOffs(130, 231).addBox(1.7819F, -1.3758F, 0.4536F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(130, 231).addBox(1.7819F, -0.216F, 1.1232F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(130, 231).addBox(1.7819F, 0.9438F, 0.4536F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(130, 231).addBox(1.7819F, 0.9438F, -0.8856F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(130, 231).addBox(1.7819F, -0.216F, -1.5552F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(130, 231).addBox(1.7819F, -1.3758F, -0.8856F, 0.292F, 0.432F, 0.432F, NSEDU), PartPose.offset(14.4F, 18.0F, 16.0F));
        wheel_l2.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_l2.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_l2.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_l2.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_l2.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_l2.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_l2.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_l2.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_l2.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_l2.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_l2.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_l2.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_l2.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_l2.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_l2.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_l2.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_l2.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(87, 116).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(2.4F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l2.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(111, 116).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-2.4F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l2.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.636F, 0.0F, 0.0F, -3.1416F, -1.309F, 1.5708F));
        wheel_l2.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.636F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_l2.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.636F, 0.0F, 0.0F, -3.1416F, -0.2618F, 1.5708F));
        wheel_l2.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.636F, 0.0F, 0.0F, -3.1416F, 0.2618F, 1.5708F));
        wheel_l2.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.636F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_l2.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.636F, 0.0F, 0.0F, -3.1416F, 1.309F, 1.5708F));
        wheel_l2.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.636F, 0.0F, 0.0F, 0.0F, 1.309F, -1.5708F));
        wheel_l2.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.636F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_l2.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.636F, 0.0F, 0.0F, 0.0F, 0.2618F, -1.5708F));
        wheel_l2.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.636F, 0.0F, 0.0F, 0.0F, -0.2618F, -1.5708F));
        wheel_l2.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.636F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_l2.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.636F, 0.0F, 0.0F, 0.0F, -1.309F, -1.5708F));
        wheel_l2.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(111, 128).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(1.8319F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l2.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(126, 128).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(0.7319F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l2.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(185, 209).addBox(-0.38F, -0.5208F, -0.5208F, 0.4F, 1.0416F, 1.0416F, NSEDU), PartPose.offsetAndRotation(2.1119F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelR2(PartDefinition root) {
        PartDefinition wheel_r2 = root.addOrReplaceChild("wheel_r2", CubeListBuilder.create(), PartPose.offset(-14.4F, 18.0F, 16.0F));
        wheel_r2.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_r2.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_r2.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_r2.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_r2.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_r2.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_r2.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_r2.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_r2.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_r2.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_r2.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_r2.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_r2.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_r2.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_r2.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_r2.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-1.1935F, -2.1F, -6.0F, 2.3869F, 4.2F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_r2.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(87, 116).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-2.4F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r2.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(111, 116).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(2.4F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r2.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.636F, 0.0F, 0.0F, 0.0F, 1.309F, 1.5708F));
        wheel_r2.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.636F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_r2.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.636F, 0.0F, 0.0F, 0.0F, 0.2618F, 1.5708F));
        wheel_r2.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.636F, 0.0F, 0.0F, 0.0F, -0.2618F, 1.5708F));
        wheel_r2.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.636F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_r2.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.636F, 0.0F, 0.0F, 0.0F, -1.309F, 1.5708F));
        wheel_r2.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.636F, 0.0F, 0.0F, 3.1416F, -1.309F, -1.5708F));
        wheel_r2.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.636F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_r2.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.636F, 0.0F, 0.0F, 3.1416F, -0.2618F, -1.5708F));
        wheel_r2.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.636F, 0.0F, 0.0F, 3.1416F, 0.2618F, -1.5708F));
        wheel_r2.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.636F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_r2.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(148, 209).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.636F, 0.0F, 0.0F, 3.1416F, 1.309F, -1.5708F));
        wheel_r2.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(111, 128).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(-1.8319F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r2.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(126, 128).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(-0.7319F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r2.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(163, 209).addBox(1.6319F, -0.744F, -0.744F, 0.48F, 1.488F, 1.488F, NSEDU)
            .texOffs(130, 231).addBox(1.7819F, -1.3758F, 0.4536F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(130, 231).addBox(1.7819F, -0.216F, 1.1232F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(130, 231).addBox(1.7819F, 0.9438F, 0.4536F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(130, 231).addBox(1.7819F, 0.9438F, -0.8856F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(130, 231).addBox(1.7819F, -0.216F, -1.5552F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(130, 231).addBox(1.7819F, -1.3758F, -0.8856F, 0.292F, 0.432F, 0.432F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_r2.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(185, 209).addBox(-0.38F, -0.5208F, -0.5208F, 0.4F, 1.0416F, 1.0416F, NSEDU), PartPose.offsetAndRotation(-2.1119F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition lights_detail = lights.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(22, 150).addBox(15.6F, -24.0F, 41.2F, 1.4F, 4.4F, 0.7F, SWEDU)
            .texOffs(153, 209).addBox(15.6F, -16.5F, 41.2F, 1.4F, 1.5F, 0.7F, SWEDU)
            .texOffs(27, 150).addBox(-17.0F, -24.0F, 41.2F, 1.4F, 4.4F, 0.7F, SWEDU)
            .texOffs(158, 209).addBox(-17.0F, -16.5F, 41.2F, 1.4F, 1.5F, 0.7F, SWEDU)
            .texOffs(251, 225).addBox(1.45F, -42.35F, 41.2F, 1.9F, 1.0F, 0.45F, SWEDU)
            .texOffs(114, 227).addBox(-0.95F, -42.35F, 41.2F, 1.9F, 1.0F, 0.45F, SWEDU)
            .texOffs(119, 227).addBox(-3.35F, -42.35F, 41.2F, 1.9F, 1.0F, 0.45F, SWEDU), PartPose.ZERO);
        lights_detail.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(90, 227).addBox(-34.2F, -41.6F, -16.5F, 2.4F, 1.4F, 0.6F, NWDU)
            .texOffs(96, 227).addBox(32.8F, -41.6F, -16.5F, 2.4F, 1.4F, 0.6F, NWDU)
            .texOffs(102, 227).addBox(-34.2F, -41.6F, 15.9F, 2.4F, 1.4F, 0.6F, SE)
            .texOffs(108, 227).addBox(32.8F, -41.6F, 15.9F, 2.4F, 1.4F, 0.6F, SE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
    }

    private static void signalL(PartDefinition root) {
        root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(245, 190).addBox(15.47F, -19.43F, 41.07F, 1.66F, 2.76F, 0.96F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void signalR(PartDefinition root) {
        root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(53, 191).addBox(-17.13F, -19.43F, 41.07F, 1.66F, 2.76F, 0.96F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void ramp(PartDefinition root) {
        PartDefinition ramp = root.addOrReplaceChild("ramp", CubeListBuilder.create()
            .texOffs(174, 62).addBox(0.0F, -13.0F, 0.0F, 14.6F, 13.0F, 0.8F, NSU)
            .texOffs(205, 62).addBox(0.0F, -26.2F, 0.0F, 14.6F, 13.2F, 0.8F, NSD)
            .texOffs(16, 64).addBox(-14.6F, -13.0F, 0.0F, 14.6F, 13.0F, 0.8F, NSU)
            .texOffs(174, 76).addBox(-14.6F, -26.2F, 0.0F, 14.6F, 13.2F, 0.8F, NSD)
            .texOffs(236, 58).addBox(14.0F, -13.0F, -0.1F, 1.2F, 13.0F, 1.9F, NSWEU)
            .texOffs(9, 34).addBox(14.0F, -26.2F, -0.1F, 1.2F, 13.2F, 1.9F, NSWED)
            .texOffs(252, 0).addBox(4.318F, -13.0F, 0.7F, 1.0F, 12.6F, 0.8F, SWEU)
            .texOffs(252, 14).addBox(4.318F, -25.8F, 0.7F, 1.0F, 12.8F, 0.8F, SWE)
            .texOffs(153, 206).addBox(9.8F, -23.8F, 1.4F, 3.6F, 1.2F, 0.9F, SWEDU)
            .texOffs(64, 191).addBox(11.1F, -23.8F, 1.2F, 1.0F, 2.6F, 0.9F, SWEDU)
            .texOffs(218, 223).addBox(0.6F, -3.7F, -0.45F, 12.6F, 0.7F, 0.5F, NWEDU)
            .texOffs(0, 224).addBox(0.6F, -8.14F, -0.45F, 12.6F, 0.7F, 0.5F, NWEDU)
            .texOffs(27, 224).addBox(0.6F, -12.58F, -0.45F, 12.6F, 0.7F, 0.5F, NWEDU)
            .texOffs(54, 224).addBox(0.6F, -17.02F, -0.45F, 12.6F, 0.7F, 0.5F, NWEDU)
            .texOffs(81, 225).addBox(0.6F, -21.46F, -0.45F, 12.6F, 0.7F, 0.5F, NWEDU)
            .texOffs(0, 59).addBox(-15.2F, -13.0F, -0.1F, 1.2F, 13.0F, 1.9F, NSWEU)
            .texOffs(9, 50).addBox(-15.2F, -26.2F, -0.1F, 1.2F, 13.2F, 1.9F, NSWED)
            .texOffs(252, 28).addBox(-5.318F, -13.0F, 0.7F, 1.0F, 12.6F, 0.8F, SWEU)
            .texOffs(252, 42).addBox(-5.318F, -25.8F, 0.7F, 1.0F, 12.8F, 0.8F, SWE)
            .texOffs(163, 206).addBox(-13.4F, -23.8F, 1.4F, 3.6F, 1.2F, 0.9F, SWEDU)
            .texOffs(68, 191).addBox(-12.1F, -23.8F, 1.2F, 1.0F, 2.6F, 0.9F, SWEDU)
            .texOffs(108, 225).addBox(-13.2F, -3.7F, -0.45F, 12.6F, 0.7F, 0.5F, NWEDU)
            .texOffs(135, 225).addBox(-13.2F, -8.14F, -0.45F, 12.6F, 0.7F, 0.5F, NWEDU)
            .texOffs(162, 225).addBox(-13.2F, -12.58F, -0.45F, 12.6F, 0.7F, 0.5F, NWEDU)
            .texOffs(189, 225).addBox(-13.2F, -17.02F, -0.45F, 12.6F, 0.7F, 0.5F, NWEDU)
            .texOffs(216, 225).addBox(-13.2F, -21.46F, -0.45F, 12.6F, 0.7F, 0.5F, NWEDU)
            .texOffs(222, 221).addBox(0.0F, -1.4F, 0.7F, 14.6F, 1.0F, 0.9F, SDU)
            .texOffs(0, 222).addBox(-14.6F, -1.4F, 0.7F, 14.6F, 1.0F, 0.9F, SDU)
            .texOffs(32, 222).addBox(0.0F, -13.8F, 0.7F, 14.6F, 1.0F, 0.9F, SDU)
            .texOffs(64, 222).addBox(-14.6F, -13.8F, 0.7F, 14.6F, 1.0F, 0.9F, SDU)
            .texOffs(96, 223).addBox(0.0F, -26.2F, 0.7F, 14.6F, 1.0F, 0.9F, SDU)
            .texOffs(128, 223).addBox(-14.6F, -26.2F, 0.7F, 14.6F, 1.0F, 0.9F, SDU), PartPose.offset(0.0F, 10.0F, 40.0F));
        ramp.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(64, 226).addBox(-1.5F, -0.8F, -0.3314F, 3.0F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(12.1F, -0.2F, 0.6F, -1.9635F, 0.0F, 3.1416F));
        ramp.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(64, 226).addBox(-1.5F, -0.8F, -0.3314F, 3.0F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(12.1F, -0.2F, 0.6F, -1.1781F, 0.0F, 3.1416F));
        ramp.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(64, 226).addBox(-1.5F, -0.8F, -0.3314F, 3.0F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(12.1F, -0.2F, 0.6F, -0.3927F, 0.0F, 3.1416F));
        ramp.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(64, 226).addBox(-1.5F, -0.8F, -0.3314F, 3.0F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(12.1F, -0.2F, 0.6F, 0.3927F, 0.0F, -3.1416F));
        ramp.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(64, 226).addBox(-1.5F, -0.8F, -0.3314F, 3.0F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(12.1F, -0.2F, 0.6F, 1.1781F, 0.0F, -3.1416F));
        ramp.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(64, 226).addBox(-1.5F, -0.8F, -0.3314F, 3.0F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(12.1F, -0.2F, 0.6F, 1.9635F, 0.0F, -3.1416F));
        ramp.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(156, 227).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(10.6F, -0.2F, 0.6F, 0.0F, 1.5708F, 0.0F));
        ramp.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(156, 227).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(13.6F, -0.2F, 0.6F, 0.0F, -1.5708F, 0.0F));
        ramp.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(64, 226).addBox(-1.5F, -0.8F, -0.3314F, 3.0F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(-12.1F, -0.2F, 0.6F, -1.9635F, 0.0F, 3.1416F));
        ramp.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(64, 226).addBox(-1.5F, -0.8F, -0.3314F, 3.0F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(-12.1F, -0.2F, 0.6F, -1.1781F, 0.0F, 3.1416F));
        ramp.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(64, 226).addBox(-1.5F, -0.8F, -0.3314F, 3.0F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(-12.1F, -0.2F, 0.6F, -0.3927F, 0.0F, 3.1416F));
        ramp.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(64, 226).addBox(-1.5F, -0.8F, -0.3314F, 3.0F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(-12.1F, -0.2F, 0.6F, 0.3927F, 0.0F, -3.1416F));
        ramp.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(64, 226).addBox(-1.5F, -0.8F, -0.3314F, 3.0F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(-12.1F, -0.2F, 0.6F, 1.1781F, 0.0F, -3.1416F));
        ramp.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(64, 226).addBox(-1.5F, -0.8F, -0.3314F, 3.0F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(-12.1F, -0.2F, 0.6F, 1.9635F, 0.0F, -3.1416F));
        ramp.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(156, 227).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-10.6F, -0.2F, 0.6F, 0.0F, -1.5708F, 0.0F));
        ramp.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(156, 227).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-13.6F, -0.2F, 0.6F, 0.0F, 1.5708F, 0.0F));
    }
}
