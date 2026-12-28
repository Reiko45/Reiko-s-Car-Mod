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
 * Wrecker: the same model as {@code blockbench/wrecker.bbmodel}. Both are written, with the texture
 * {@code textures/entity/car/wrecker.png}, by {@code tools/models/build.py wrecker}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link CarModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class WreckerModel {
    private static final Set<Direction> D = EnumSet.of(Direction.DOWN);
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
    private static final Set<Direction> NW = EnumSet.of(Direction.NORTH, Direction.WEST);
    private static final Set<Direction> NWD = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.DOWN);
    private static final Set<Direction> NWDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.DOWN, Direction.UP);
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
    private static final Set<Direction> WEDU = EnumSet.of(Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);

    private WreckerModel() {
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        body(root);
        trim(root);
        trim2(root);
        trim3(root);
        lights(root);
        signalL(root);
        signalR(root);
        wheelFl(root);
        wheelFr(root);
        wheelRl(root);
        wheelRr(root);
        return LayerDefinition.create(mesh, 512, 256);
    }

    private static void body(PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(179, 156).addBox(-15.4F, -12.8F, -53.6F, 30.8F, 2.4F, 0.0F, N)
            .texOffs(310, 117).addBox(-15.4F, -18.4F, -53.6F, 30.8F, 5.6F, 0.0F, N)
            .texOffs(440, 169).addBox(-15.4F, -20.2F, -53.6F, 30.8F, 1.8F, 0.0F, N)
            .texOffs(372, 117).addBox(-12.2F, -26.4F, -53.6F, 24.4F, 5.3F, 0.0F, N)
            .texOffs(312, 169).addBox(-16.0F, -15.4F, -31.4F, 32.0F, 2.0F, 0.0F, N)
            .texOffs(305, 84).addBox(-16.0F, -24.0F, -31.4F, 32.0F, 8.6F, 0.0F, N)
            .texOffs(140, 110).addBox(-16.0F, -30.8F, -31.4F, 32.0F, 6.8F, 0.0F, N)
            .texOffs(318, 0).addBox(0.0F, -30.0F, -5.8F, 17.6F, 17.0F, 1.2F, NSEU)
            .texOffs(356, 0).addBox(-17.6F, -30.0F, -5.8F, 17.6F, 17.0F, 1.2F, NSWU), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(16, 165).addBox(-1.5145F, -1.2354F, 0.0F, 3.0291F, 2.4708F, 0.0F, N), PartPose.offsetAndRotation(-16.0F, -11.3F, -52.5F, -0.0582F, 0.8591F, -0.3217F));
        body.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(23, 165).addBox(-1.5145F, -1.2354F, 0.0F, 3.0291F, 2.4708F, 0.0F, N), PartPose.offsetAndRotation(16.0F, -11.3F, -52.5F, -0.0582F, -0.8591F, 0.3217F));
        body.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(110, 162).addBox(-3.7F, -1.4213F, 0.0F, 8.0F, 2.8425F, 0.0F, N), PartPose.offsetAndRotation(-16.3F, -15.9F, -52.5F, -0.8851F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(126, 162).addBox(-3.7F, -1.4213F, 0.0F, 8.0F, 2.8425F, 0.0F, N), PartPose.offsetAndRotation(16.3F, -15.9F, -52.5F, 0.8851F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(448, 162).addBox(-1.7625F, -1.1688F, 0.0F, 3.525F, 2.3376F, 0.0F, N), PartPose.offsetAndRotation(-15.55F, -20.2F, -52.5F, 0.0594F, 0.7127F, 0.7854F));
        body.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(456, 162).addBox(-1.7625F, -1.1688F, 0.0F, 3.525F, 2.3376F, 0.0F, N), PartPose.offsetAndRotation(15.55F, -20.2F, -52.5F, 0.0594F, -0.7127F, -0.7854F));
        body.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(329, 151).addBox(-1.9215F, -1.4923F, 0.0F, 3.3188F, 3.1233F, 0.0F, N), PartPose.offsetAndRotation(-13.575F, -21.55F, -52.5F, -0.8196F, 0.0389F, -0.3158F));
        body.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(336, 151).addBox(-1.3972F, -1.4923F, 0.0F, 3.3188F, 3.1233F, 0.0F, N), PartPose.offsetAndRotation(13.575F, -21.55F, -52.5F, -0.8196F, -0.0389F, 0.3158F));
        body.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(270, 162).addBox(-3.3472F, -1.1374F, 0.0F, 6.2985F, 2.2634F, 0.0F, N), PartPose.offsetAndRotation(-12.0F, -24.45F, -52.5F, -1.3495F, -0.0023F, -1.4294F));
        body.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(283, 162).addBox(-2.9512F, -1.1374F, 0.0F, 6.2985F, 2.2634F, 0.0F, N), PartPose.offsetAndRotation(12.0F, -24.45F, -52.5F, -1.3495F, 0.0023F, 1.4294F));
        body.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(30, 165).addBox(-1.6167F, -1.187F, 0.0F, 3.2333F, 2.3739F, 0.0F, N), PartPose.offsetAndRotation(-10.75F, -27.9F, -52.5F, -1.1856F, 0.0F, -0.838F));
        body.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(37, 165).addBox(-1.6167F, -1.187F, 0.0F, 3.2333F, 2.3739F, 0.0F, N), PartPose.offsetAndRotation(10.75F, -27.9F, -52.5F, -1.1856F, 0.0F, 0.838F));
        body.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(0, 162).addBox(-5.0521F, -1.21F, 0.0F, 10.0245F, 2.4243F, 0.0F, N), PartPose.offsetAndRotation(-4.925F, -29.25F, -52.5F, -1.1411F, 0.0004F, -0.0708F));
        body.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(21, 162).addBox(-4.9723F, -1.21F, 0.0F, 10.0245F, 2.4243F, 0.0F, N), PartPose.offsetAndRotation(4.925F, -29.25F, -52.5F, -1.1411F, -0.0004F, 0.0708F));
        body.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(412, 162).addBox(-2.2383F, -1.2369F, 0.0F, 4.4766F, 2.4739F, 0.0F, N), PartPose.offsetAndRotation(-17.3F, -10.9F, -49.2F, 0.0F, 1.3855F, -0.245F));
        body.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(421, 162).addBox(-2.2383F, -1.2369F, 0.0F, 4.4766F, 2.4739F, 0.0F, N), PartPose.offsetAndRotation(17.3F, -10.9F, -49.2F, 0.0F, -1.3855F, 0.245F));
        body.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(242, 134).addBox(-4.45F, -2.2361F, 0.0F, 9.4F, 4.4721F, 0.0F, N), PartPose.offsetAndRotation(-17.6F, -16.45F, -49.2F, -1.3909F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(261, 134).addBox(-4.45F, -2.2361F, 0.0F, 9.4F, 4.4721F, 0.0F, N), PartPose.offsetAndRotation(17.6F, -16.45F, -49.2F, 1.3909F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(372, 162).addBox(-2.4188F, -1.1669F, 0.0F, 4.8377F, 2.3339F, 0.0F, N), PartPose.offsetAndRotation(-16.85F, -21.7F, -49.2F, 0.2745F, 1.2541F, 0.9828F));
        body.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(382, 162).addBox(-2.4188F, -1.1669F, 0.0F, 4.8377F, 2.3339F, 0.0F, N), PartPose.offsetAndRotation(16.85F, -21.7F, -49.2F, 0.2745F, -1.2541F, -0.9828F));
        body.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(494, 148).addBox(-2.5006F, -2.0842F, 0.0F, 4.9506F, 3.8816F, 0.0F, N), PartPose.offsetAndRotation(-14.35F, -23.05F, -49.2F, -0.338F, 1.2687F, 0.9663F));
        body.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(251, 151).addBox(-2.4499F, -2.0842F, 0.0F, 4.9506F, 3.8816F, 0.0F, N), PartPose.offsetAndRotation(14.35F, -23.05F, -49.2F, -0.338F, -1.2687F, -0.9663F));
        body.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(411, 134).addBox(-2.7212F, -2.3693F, 0.0F, 5.5338F, 4.4057F, 0.0F, N), PartPose.offsetAndRotation(-12.25F, -25.575F, -49.2F, 1.2744F, 1.305F, 1.4513F));
        body.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(15, 135).addBox(-2.8125F, -2.3693F, 0.0F, 5.5338F, 4.4057F, 0.0F, N), PartPose.offsetAndRotation(12.25F, -25.575F, -49.2F, 1.2744F, -1.305F, -1.4513F));
        body.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(392, 162).addBox(-2.2886F, -1.3434F, 0.0F, 4.5772F, 2.6868F, 0.0F, N), PartPose.offsetAndRotation(-11.0F, -28.65F, -49.2F, 0.4545F, 1.449F, 1.1903F));
        body.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(402, 162).addBox(-2.2886F, -1.3434F, 0.0F, 4.5772F, 2.6868F, 0.0F, N), PartPose.offsetAndRotation(11.0F, -28.65F, -49.2F, 0.4545F, -1.449F, -1.1903F));
        body.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(489, 125).addBox(-5.1448F, -2.2145F, 0.0F, 10.224F, 4.4297F, 0.0F, N), PartPose.offsetAndRotation(-5.05F, -30.0F, -49.2F, -1.4564F, 0.0001F, -0.0692F));
        body.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(485, 130).addBox(-5.0792F, -2.2145F, 0.0F, 10.224F, 4.4297F, 0.0F, N), PartPose.offsetAndRotation(5.05F, -30.0F, -49.2F, -1.4564F, -0.0001F, 0.0692F));
        body.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(142, 162).addBox(-3.95F, -1.2369F, 0.0F, 7.9F, 2.4739F, 0.0F, N), PartPose.offsetAndRotation(-17.7F, -10.8F, -43.05F, 0.245F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(158, 162).addBox(-3.95F, -1.2369F, 0.0F, 7.9F, 2.4739F, 0.0F, N), PartPose.offsetAndRotation(17.7F, -10.8F, -43.05F, 0.245F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(368, 102).addBox(-4.775F, -3.95F, 0.0F, 9.7F, 7.9F, 0.0F, N), PartPose.offsetAndRotation(-18.0F, -16.775F, -43.05F, -1.5708F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(388, 102).addBox(-4.775F, -3.95F, 0.0F, 9.7F, 7.9F, 0.0F, N), PartPose.offsetAndRotation(18.0F, -16.775F, -43.05F, 1.5708F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(174, 162).addBox(-3.987F, -1.171F, 0.0F, 7.974F, 2.3421F, 0.0F, N), PartPose.offsetAndRotation(-17.25F, -22.45F, -43.05F, 0.8757F, 1.5328F, 1.5708F));
        body.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(190, 162).addBox(-3.987F, -1.171F, 0.0F, 7.974F, 2.3421F, 0.0F, N), PartPose.offsetAndRotation(17.25F, -22.45F, -43.05F, 0.8757F, -1.5328F, -1.5708F));
        body.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(483, 144).addBox(-4.0023F, -1.8789F, 0.0F, 8.0101F, 3.9034F, 0.0F, N), PartPose.offsetAndRotation(-14.675F, -23.8F, -43.05F, -0.5901F, 1.521F, 0.7383F));
        body.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(255, 147).addBox(-4.0078F, -1.8789F, 0.0F, 8.0101F, 3.9034F, 0.0F, N), PartPose.offsetAndRotation(14.675F, -23.8F, -43.05F, -0.5901F, -1.521F, -0.7383F));
        body.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(298, 134).addBox(-4.1474F, -2.035F, 0.0F, 8.2737F, 4.2908F, 0.0F, N), PartPose.offsetAndRotation(-12.5F, -26.2625F, -43.05F, 1.0575F, 1.4714F, 1.2318F));
        body.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(315, 134).addBox(-4.1263F, -2.035F, 0.0F, 8.2737F, 4.2908F, 0.0F, N), PartPose.offsetAndRotation(12.5F, -26.2625F, -43.05F, 1.0575F, -1.4714F, -1.2318F));
        body.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(42, 162).addBox(-4.031F, -1.344F, 0.0F, 8.0621F, 2.688F, 0.0F, N), PartPose.offsetAndRotation(-11.25F, -29.275F, -43.05F, 0.4554F, 1.4689F, 1.1903F));
        body.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(59, 162).addBox(-4.031F, -1.344F, 0.0F, 8.0621F, 2.688F, 0.0F, N), PartPose.offsetAndRotation(11.25F, -29.275F, -43.05F, 0.4554F, -1.4689F, -1.1903F));
        body.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(192, 102).addBox(-5.3115F, -3.9682F, 0.0F, 10.5233F, 7.9373F, 0.0F, N), PartPose.offsetAndRotation(-5.175F, -30.625F, -43.05F, -1.4751F, 0.0001F, -0.0675F));
        body.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(214, 102).addBox(-5.2118F, -3.9682F, 0.0F, 10.5233F, 7.9373F, 0.0F, N), PartPose.offsetAndRotation(5.175F, -30.625F, -43.05F, -1.4751F, -0.0001F, 0.0675F));
        body.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(408, 102).addBox(-4.925F, -3.95F, 0.0F, 10.0F, 7.9F, 0.0F, N), PartPose.offsetAndRotation(-18.0F, -16.925F, -35.15F, -1.5708F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(428, 102).addBox(-4.925F, -3.95F, 0.0F, 10.0F, 7.9F, 0.0F, N), PartPose.offsetAndRotation(18.0F, -16.925F, -35.15F, 1.5708F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(238, 162).addBox(-3.987F, -1.171F, 0.0F, 7.974F, 2.3421F, 0.0F, N), PartPose.offsetAndRotation(-17.25F, -22.75F, -35.15F, 0.8757F, 1.5328F, 1.5708F));
        body.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(254, 162).addBox(-3.987F, -1.171F, 0.0F, 7.974F, 2.3421F, 0.0F, N), PartPose.offsetAndRotation(17.25F, -22.75F, -35.15F, 0.8757F, -1.5328F, -1.5708F));
        body.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(340, 147).addBox(-3.9966F, -1.7338F, 0.0F, 7.9987F, 3.6123F, 0.0F, N), PartPose.offsetAndRotation(-14.825F, -24.1F, -35.15F, -0.572F, 1.5213F, 0.7358F));
        body.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(356, 147).addBox(-4.0021F, -1.7338F, 0.0F, 7.9987F, 3.6123F, 0.0F, N), PartPose.offsetAndRotation(14.825F, -24.1F, -35.15F, -0.572F, -1.5213F, -0.7358F));
        body.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(332, 134).addBox(-4.1687F, -2.256F, 0.0F, 8.3162F, 4.7334F, 0.0F, N), PartPose.offsetAndRotation(-12.8F, -26.7875F, -35.15F, 1.0708F, 1.4711F, 1.228F));
        body.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(349, 134).addBox(-4.1476F, -2.256F, 0.0F, 8.3162F, 4.7334F, 0.0F, N), PartPose.offsetAndRotation(12.8F, -26.7875F, -35.15F, 1.0708F, -1.4711F, -1.228F));
        body.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(76, 162).addBox(-4.031F, -1.344F, 0.0F, 8.0621F, 2.688F, 0.0F, N), PartPose.offsetAndRotation(-11.55F, -30.025F, -35.15F, 0.4554F, 1.4689F, 1.1903F));
        body.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(93, 162).addBox(-4.031F, -1.344F, 0.0F, 8.0621F, 2.688F, 0.0F, N), PartPose.offsetAndRotation(11.55F, -30.025F, -35.15F, 0.4554F, -1.4689F, -1.1903F));
        body.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(236, 102).addBox(-5.4619F, -3.9681F, 0.0F, 10.8227F, 7.9372F, 0.0F, N), PartPose.offsetAndRotation(-5.325F, -31.375F, -35.15F, -1.4751F, 0.0001F, -0.0656F));
        body.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(258, 102).addBox(-5.3607F, -3.9681F, 0.0F, 10.8227F, 7.9372F, 0.0F, N), PartPose.offsetAndRotation(5.325F, -31.375F, -35.15F, -1.4751F, -0.0001F, 0.0656F));
        body.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(296, 162).addBox(-3.0419F, -1.1265F, 0.0F, 6.0839F, 2.2531F, 0.0F, N), PartPose.offsetAndRotation(17.05F, -9.9F, -28.3F, -2.9242F, -1.3339F, 3.1416F));
        body.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(430, 123).addBox(-6.85F, -2.9833F, 0.0F, 11.2F, 5.9666F, 0.0F, N), PartPose.offsetAndRotation(17.3F, -15.35F, -28.3F, -1.8076F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(466, 175).addBox(-4.2802F, -0.9897F, 0.0F, 8.5605F, 1.9794F, 0.0F, N), PartPose.offsetAndRotation(16.6F, -20.5F, -28.3F, -2.6884F, -0.8406F, 1.8438F));
        body.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(309, 162).addBox(-3.0419F, -1.1265F, 0.0F, 6.0839F, 2.2531F, 0.0F, N), PartPose.offsetAndRotation(-17.05F, -9.9F, -28.3F, -2.9242F, 1.3339F, -3.1416F));
        body.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(27, 124).addBox(-6.85F, -2.9833F, 0.0F, 11.2F, 5.9666F, 0.0F, N), PartPose.offsetAndRotation(-17.3F, -15.35F, -28.3F, 1.8076F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(484, 175).addBox(-4.2802F, -0.9897F, 0.0F, 8.5605F, 1.9794F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -20.5F, -28.3F, -2.6884F, 0.8406F, -1.8438F));
        body.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(415, 159).addBox(-5.8F, -1.044F, 0.0F, 11.6F, 2.0881F, 0.0F, N), PartPose.offsetAndRotation(-15.7F, -14.4F, -25.6F, 0.2915F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(439, 159).addBox(-5.8F, -1.044F, 0.0F, 11.6F, 2.0881F, 0.0F, N), PartPose.offsetAndRotation(15.7F, -14.4F, -25.6F, 0.2915F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(48, 85).addBox(-5.8F, -4.3F, 0.0F, 11.6F, 8.6F, 0.0F, N), PartPose.offsetAndRotation(-16.0F, -19.7F, -25.6F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(237, 85).addBox(-5.8F, -4.3F, 0.0F, 11.6F, 8.6F, 0.0F, N), PartPose.offsetAndRotation(16.0F, -19.7F, -25.6F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(326, 110).addBox(-5.8F, -3.4004F, 0.0F, 11.6F, 6.8007F, 0.0F, N), PartPose.offsetAndRotation(-15.95F, -27.4F, -25.6F, -0.0147F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(350, 110).addBox(-5.8F, -3.4004F, 0.0F, 11.6F, 6.8007F, 0.0F, N), PartPose.offsetAndRotation(15.95F, -27.4F, -25.6F, -0.0147F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(463, 159).addBox(-5.8F, -1.044F, 0.0F, 11.6F, 2.0881F, 0.0F, N), PartPose.offsetAndRotation(-15.7F, -14.4F, -14.0F, 0.2915F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(487, 159).addBox(-5.8F, -1.044F, 0.0F, 11.6F, 2.0881F, 0.0F, N), PartPose.offsetAndRotation(15.7F, -14.4F, -14.0F, 0.2915F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(305, 93).addBox(-5.8F, -4.3F, 0.0F, 11.6F, 8.6F, 0.0F, N), PartPose.offsetAndRotation(-16.0F, -19.7F, -14.0F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(329, 93).addBox(-5.8F, -4.3F, 0.0F, 11.6F, 8.6F, 0.0F, N), PartPose.offsetAndRotation(16.0F, -19.7F, -14.0F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(374, 110).addBox(-5.8F, -3.4004F, 0.0F, 11.6F, 6.8007F, 0.0F, N), PartPose.offsetAndRotation(-15.95F, -27.4F, -14.0F, -0.0147F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(398, 110).addBox(-5.8F, -3.4004F, 0.0F, 11.6F, 6.8007F, 0.0F, N), PartPose.offsetAndRotation(15.95F, -27.4F, -14.0F, -0.0147F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(86, 51).addBox(-5.9966F, -5.28F, 0.0F, 14.44F, 11.7F, 0.0F, N), PartPose.offsetAndRotation(15.2433F, -36.78F, -26.32F, 1.5708F, 0.0F, -1.6453F));
        body.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(174, 51).addBox(-8.4434F, -5.28F, 0.0F, 14.44F, 11.7F, 0.0F, N), PartPose.offsetAndRotation(-15.2433F, -36.78F, -26.32F, 1.5708F, 0.0F, 1.6453F));
        body.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(203, 51).addBox(-8.3632F, -4.88F, 0.0F, 14.3398F, 11.7F, 0.0F, N), PartPose.offsetAndRotation(15.2373F, -36.86F, -13.08F, -1.5708F, 0.0F, 1.4963F));
        body.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(0, 54).addBox(-5.9766F, -4.88F, 0.0F, 14.3398F, 11.7F, 0.0F, N), PartPose.offsetAndRotation(-15.2373F, -36.86F, -13.08F, -1.5708F, 0.0F, -1.4963F));
        body.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(56, 172).addBox(-6.8447F, -1.0F, 0.0F, 13.6894F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(14.6149F, -38.5F, -30.2F, 0.0F, 0.206F, 1.5708F));
        body.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(84, 172).addBox(-6.8447F, -1.0F, 0.0F, 13.6894F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-14.6149F, -38.5F, -30.2F, 0.0F, 0.206F, 1.5708F));
        body.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(168, 172).addBox(-6.6121F, -0.9925F, 0.0F, 13.2242F, 1.9851F, 0.0F, N), PartPose.offsetAndRotation(14.6075F, -38.6F, -8.6F, -3.1416F, -0.0605F, 1.5708F));
        body.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(195, 172).addBox(-6.6121F, -0.9925F, 0.0F, 13.2242F, 1.9851F, 0.0F, N), PartPose.offsetAndRotation(-14.6075F, -38.6F, -8.6F, -3.1416F, -0.0605F, 1.5708F));
        body.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(0, 176).addBox(-4.15F, -0.9724F, 0.0F, 8.3F, 1.9449F, 0.0F, N), PartPose.offsetAndRotation(-13.9F, -46.075F, -23.05F, -0.8036F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(17, 176).addBox(-4.15F, -0.9724F, 0.0F, 8.3F, 1.9449F, 0.0F, N), PartPose.offsetAndRotation(13.9F, -46.075F, -23.05F, -0.8036F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(272, 147).addBox(-4.15F, -1.5168F, 0.0F, 8.3F, 3.0336F, 0.0F, N), PartPose.offsetAndRotation(-11.7F, -46.975F, -23.05F, -1.4219F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(289, 147).addBox(-4.15F, -1.5168F, 0.0F, 8.3F, 3.0336F, 0.0F, N), PartPose.offsetAndRotation(11.7F, -46.975F, -23.05F, -1.7197F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(369, 84).addBox(-10.2F, -4.15F, 0.0F, 20.4F, 8.3F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -47.2F, -23.05F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(34, 176).addBox(-4.15F, -0.9724F, 0.0F, 8.3F, 1.9449F, 0.0F, N), PartPose.offsetAndRotation(-13.9F, -46.075F, -14.75F, -0.8036F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(51, 176).addBox(-4.15F, -0.9724F, 0.0F, 8.3F, 1.9449F, 0.0F, N), PartPose.offsetAndRotation(13.9F, -46.075F, -14.75F, -0.8036F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(306, 147).addBox(-4.15F, -1.5168F, 0.0F, 8.3F, 3.0336F, 0.0F, N), PartPose.offsetAndRotation(-11.7F, -46.975F, -14.75F, -1.4219F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(323, 147).addBox(-4.15F, -1.5168F, 0.0F, 8.3F, 3.0336F, 0.0F, N), PartPose.offsetAndRotation(11.7F, -46.975F, -14.75F, -1.7197F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(410, 84).addBox(-10.2F, -4.15F, 0.0F, 20.4F, 8.3F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -47.2F, -14.75F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(343, 156).addBox(-14.6F, -1.2806F, 0.0F, 29.2F, 2.5612F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -46.2F, -28.0F, -0.6747F, 0.0F, 0.0F));
        body.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(402, 156).addBox(-14.6F, -1.2806F, 0.0F, 29.2F, 2.5612F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -46.2F, -9.8F, 2.4669F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(118, 36).addBox(-15.6F, -6.6121F, 0.0F, 31.2F, 13.2242F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -38.6F, -8.6F, 3.0811F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(198, 0).addBox(-15.6F, -9.3F, 0.0F, 31.2F, 18.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -22.9F, -8.2F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(370, 173).addBox(-5.65F, -0.7616F, 0.0F, 11.3F, 1.5232F, 0.0F, N), PartPose.offsetAndRotation(-17.7F, -9.9F, 1.05F, 0.4049F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(393, 173).addBox(-5.65F, -0.7616F, 0.0F, 11.3F, 1.5232F, 0.0F, N), PartPose.offsetAndRotation(17.7F, -9.9F, 1.05F, 0.4049F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(112, 75).addBox(-5.65F, -4.7F, 0.0F, 11.3F, 9.4F, 0.0F, N), PartPose.offsetAndRotation(-18.0F, -15.3F, 1.05F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(135, 75).addBox(-5.65F, -4.7F, 0.0F, 11.3F, 9.4F, 0.0F, N), PartPose.offsetAndRotation(18.0F, -15.3F, 1.05F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(422, 110).addBox(-5.65F, -3.5F, 0.0F, 11.3F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(-18.0F, -23.5F, 1.05F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(445, 110).addBox(-5.65F, -3.5F, 0.0F, 11.3F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(18.0F, -23.5F, 1.05F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(462, 173).addBox(-5.65F, -0.7616F, 0.0F, 11.3F, 1.5232F, 0.0F, N), PartPose.offsetAndRotation(-17.7F, -9.9F, 12.35F, 0.4049F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(485, 173).addBox(-5.65F, -0.7616F, 0.0F, 11.3F, 1.5232F, 0.0F, N), PartPose.offsetAndRotation(17.7F, -9.9F, 12.35F, 0.4049F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(240, 75).addBox(-5.65F, -4.7F, 0.0F, 11.3F, 9.4F, 0.0F, N), PartPose.offsetAndRotation(-18.0F, -15.3F, 12.35F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(0, 77).addBox(-5.65F, -4.7F, 0.0F, 11.3F, 9.4F, 0.0F, N), PartPose.offsetAndRotation(18.0F, -15.3F, 12.35F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(31, 111).addBox(-5.65F, -3.5F, 0.0F, 11.3F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(-18.0F, -23.5F, 12.35F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(54, 111).addBox(-5.65F, -3.5F, 0.0F, 11.3F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(18.0F, -23.5F, 12.35F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(46, 174).addBox(-5.65F, -0.7616F, 0.0F, 11.3F, 1.5232F, 0.0F, N), PartPose.offsetAndRotation(-17.7F, -9.9F, 23.65F, 0.4049F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(69, 174).addBox(-5.65F, -0.7616F, 0.0F, 11.3F, 1.5232F, 0.0F, N), PartPose.offsetAndRotation(17.7F, -9.9F, 23.65F, 0.4049F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(23, 77).addBox(-5.65F, -4.7F, 0.0F, 11.3F, 9.4F, 0.0F, N), PartPose.offsetAndRotation(-18.0F, -15.3F, 23.65F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(74, 84).addBox(-5.65F, -4.7F, 0.0F, 11.3F, 9.4F, 0.0F, N), PartPose.offsetAndRotation(18.0F, -15.3F, 23.65F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(77, 111).addBox(-5.65F, -3.5F, 0.0F, 11.3F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(-18.0F, -23.5F, 23.65F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(100, 111).addBox(-5.65F, -3.5F, 0.0F, 11.3F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(18.0F, -23.5F, 23.65F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(138, 174).addBox(-5.65F, -0.7616F, 0.0F, 11.3F, 1.5232F, 0.0F, N), PartPose.offsetAndRotation(-17.7F, -9.9F, 34.95F, 0.4049F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(161, 174).addBox(-5.65F, -0.7616F, 0.0F, 11.3F, 1.5232F, 0.0F, N), PartPose.offsetAndRotation(17.7F, -9.9F, 34.95F, 0.4049F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(158, 84).addBox(-5.65F, -4.7F, 0.0F, 11.3F, 9.4F, 0.0F, N), PartPose.offsetAndRotation(-18.0F, -15.3F, 34.95F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(181, 84).addBox(-5.65F, -4.7F, 0.0F, 11.3F, 9.4F, 0.0F, N), PartPose.offsetAndRotation(18.0F, -15.3F, 34.95F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(0, 112).addBox(-5.65F, -3.5F, 0.0F, 11.3F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(-18.0F, -23.5F, 34.95F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(468, 112).addBox(-5.65F, -3.5F, 0.0F, 11.3F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(18.0F, -23.5F, 34.95F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(390, 36).addBox(-4.6F, -28.2F, -10.4F, 15.1F, 12.6F, 0.6F, NSU)
            .texOffs(422, 36).addBox(10.5F, -28.2F, -10.4F, 15.0F, 12.6F, 0.6F, NSU)
            .texOffs(454, 36).addBox(25.5F, -28.2F, -10.4F, 15.1F, 12.6F, 0.6F, NSU)
            .texOffs(270, 19).addBox(-3.4F, -26.8F, -18.35F, 12.8F, 16.2F, 0.5F, CubeDeformation.NONE)
            .texOffs(451, 84).addBox(10.8F, -26.8F, -18.35F, 18.6F, 8.4F, 0.5F, CubeDeformation.NONE)
            .texOffs(324, 19).addBox(30.8F, -26.8F, -18.35F, 8.8F, 16.2F, 0.5F, CubeDeformation.NONE)
            .texOffs(181, 37).addBox(-4.6F, -28.2F, 9.8F, 15.1F, 12.6F, 0.6F, NSU)
            .texOffs(213, 37).addBox(10.5F, -28.2F, 9.8F, 15.0F, 12.6F, 0.6F, NSU)
            .texOffs(0, 40).addBox(25.5F, -28.2F, 9.8F, 15.1F, 12.6F, 0.6F, NSU)
            .texOffs(297, 19).addBox(-3.4F, -26.8F, 17.85F, 12.8F, 16.2F, 0.5F, CubeDeformation.NONE)
            .texOffs(111, 85).addBox(10.8F, -26.8F, 17.85F, 18.6F, 8.4F, 0.5F, CubeDeformation.NONE)
            .texOffs(381, 19).addBox(30.8F, -26.8F, 17.85F, 8.8F, 16.2F, 0.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(140, 94).addBox(-9.3F, -3.8F, 0.0F, 18.6F, 7.6F, 0.0F, N), PartPose.offsetAndRotation(13.8F, -18.7F, -4.6F, 0.0F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(216, 94).addBox(-9.3F, -3.8F, 0.0F, 18.6F, 7.6F, 0.0F, N), PartPose.offsetAndRotation(-13.8F, -18.7F, -4.6F, 0.0F, 0.0F, 1.5708F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(60, 180).addBox(-13.9F, -21.1F, -53.6F, 27.8F, 0.9F, 0.0F, N)
            .texOffs(376, 169).addBox(-15.9F, -32.0F, -31.4F, 31.8F, 1.2F, 0.0F, N)
            .texOffs(402, 179).addBox(-15.4F, -32.3F, -31.4F, 30.8F, 0.3F, 0.0F, N), PartPose.ZERO);
        body_detail.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(102, 176).addBox(-3.8617F, -0.9051F, 0.0F, 7.8336F, 1.2142F, 0.0F, N), PartPose.offsetAndRotation(15.65F, -21.5F, -28.3F, -2.806F, -0.8832F, 1.8216F));
        body_detail.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(118, 176).addBox(-3.9719F, -0.9051F, 0.0F, 7.8336F, 1.2142F, 0.0F, N), PartPose.offsetAndRotation(-15.65F, -21.5F, -28.3F, -2.806F, 0.8832F, -1.8216F));
        body_detail.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(274, 173).addBox(-5.8F, -0.65F, 0.0F, 11.6F, 1.3F, 0.0F, N), PartPose.offsetAndRotation(-15.65F, -31.4F, -25.6F, -0.3948F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(298, 173).addBox(-5.8F, -0.65F, 0.0F, 11.6F, 1.3F, 0.0F, N), PartPose.offsetAndRotation(15.65F, -31.4F, -25.6F, -0.3948F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(322, 173).addBox(-5.8F, -0.65F, 0.0F, 11.6F, 1.3F, 0.0F, N), PartPose.offsetAndRotation(-15.65F, -31.4F, -14.0F, -0.3948F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(346, 173).addBox(-5.8F, -0.65F, 0.0F, 11.6F, 1.3F, 0.0F, N), PartPose.offsetAndRotation(15.65F, -31.4F, -14.0F, -0.3948F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(377, 171).addBox(-6.8629F, -0.3F, -0.3F, 13.7259F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.9349F, -38.5F, -30.2F, -1.5708F, 0.2054F, 1.4963F));
        body_detail.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(406, 171).addBox(-6.863F, -0.3F, -0.3F, 13.7259F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.9349F, -38.5F, -30.2F, -1.5708F, 0.2054F, 1.6453F));
        body_detail.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(112, 172).addBox(-6.6305F, -0.3F, -0.3F, 13.2609F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.9275F, -38.6F, -8.6F, -1.5708F, -0.0604F, 1.4963F));
        body_detail.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(140, 172).addBox(-6.6304F, -0.3F, -0.3F, 13.2609F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.9275F, -38.6F, -8.6F, -1.5708F, -0.0604F, 1.6453F));
        body_detail.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(103, 178).addBox(-1.2406F, -0.3959F, 0.0F, 2.6311F, 1.1875F, 0.0F, N), PartPose.offsetAndRotation(14.1333F, -45.7833F, -27.7333F, 1.4577F, -0.6537F, -2.3054F));
        body_detail.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(306, 177).addBox(-2.6203F, -0.8253F, 0.0F, 5.0912F, 1.2379F, 0.0F, N), PartPose.offsetAndRotation(12.6667F, -46.3833F, -27.7333F, -0.834F, 0.3197F, 0.4266F));
        body_detail.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(109, 178).addBox(-1.3905F, -0.3959F, 0.0F, 2.6311F, 1.1875F, 0.0F, N), PartPose.offsetAndRotation(-14.1333F, -45.7833F, -27.7333F, 1.4577F, 0.6537F, 2.3054F));
        body_detail.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(317, 177).addBox(-2.4709F, -0.8253F, 0.0F, 5.0912F, 1.2379F, 0.0F, N), PartPose.offsetAndRotation(-12.6667F, -46.3833F, -27.7333F, -0.834F, -0.3197F, -0.4266F));
        body_detail.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(115, 178).addBox(-1.3904F, -0.3959F, 0.0F, 2.6311F, 1.1875F, 0.0F, N), PartPose.offsetAndRotation(14.1333F, -45.7833F, -10.0667F, -1.6839F, -0.6537F, 0.8362F));
        body_detail.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(328, 177).addBox(-2.471F, -0.8253F, 0.0F, 5.0912F, 1.2379F, 0.0F, N), PartPose.offsetAndRotation(12.6667F, -46.3833F, -10.0667F, 2.3076F, 0.3197F, -2.715F));
        body_detail.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(121, 178).addBox(-1.2407F, -0.3959F, 0.0F, 2.6311F, 1.1875F, 0.0F, N), PartPose.offsetAndRotation(-14.1333F, -45.7833F, -10.0667F, -1.6839F, 0.6537F, -0.8362F));
        body_detail.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(339, 177).addBox(-2.6202F, -0.8253F, 0.0F, 5.0912F, 1.2379F, 0.0F, N), PartPose.offsetAndRotation(-12.6667F, -46.3833F, -10.0667F, 2.3076F, -0.3197F, 2.715F));
        body_detail.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(416, 173).addBox(-5.65F, -0.7211F, 0.0F, 11.3F, 1.4422F, 0.0F, N), PartPose.offsetAndRotation(-17.6F, -27.6F, 1.05F, -0.588F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(439, 173).addBox(-5.65F, -0.7211F, 0.0F, 11.3F, 1.4422F, 0.0F, N), PartPose.offsetAndRotation(17.6F, -27.6F, 1.05F, -0.588F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(0, 174).addBox(-5.65F, -0.7211F, 0.0F, 11.3F, 1.4422F, 0.0F, N), PartPose.offsetAndRotation(-17.6F, -27.6F, 12.35F, -0.588F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(23, 174).addBox(-5.65F, -0.7211F, 0.0F, 11.3F, 1.4422F, 0.0F, N), PartPose.offsetAndRotation(17.6F, -27.6F, 12.35F, -0.588F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(92, 174).addBox(-5.65F, -0.7211F, 0.0F, 11.3F, 1.4422F, 0.0F, N), PartPose.offsetAndRotation(-17.6F, -27.6F, 23.65F, -0.588F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(115, 174).addBox(-5.65F, -0.7211F, 0.0F, 11.3F, 1.4422F, 0.0F, N), PartPose.offsetAndRotation(17.6F, -27.6F, 23.65F, -0.588F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(184, 174).addBox(-5.65F, -0.7211F, 0.0F, 11.3F, 1.4422F, 0.0F, N), PartPose.offsetAndRotation(-17.6F, -27.6F, 34.95F, -0.588F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(207, 174).addBox(-5.65F, -0.7211F, 0.0F, 11.3F, 1.4422F, 0.0F, N), PartPose.offsetAndRotation(17.6F, -27.6F, 34.95F, -0.588F, -1.5708F, 0.0F));
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(86, 74).addBox(0.0F, -21.0F, -55.0F, 11.4F, 8.0F, 1.6F, NSEU)
            .texOffs(214, 74).addBox(0.0F, -29.2F, -55.0F, 11.4F, 8.2F, 1.6F, NSE)
            .texOffs(469, 74).addBox(-11.4F, -21.0F, -55.0F, 11.4F, 8.0F, 1.6F, NSWU)
            .texOffs(48, 75).addBox(-11.4F, -29.2F, -55.0F, 11.4F, 8.2F, 1.6F, NSW)
            .texOffs(280, 102).addBox(0.0F, -21.0F, -55.3F, 10.4F, 7.0F, 0.5F, NEU)
            .texOffs(302, 102).addBox(0.0F, -28.0F, -55.3F, 10.4F, 7.0F, 0.5F, NED)
            .texOffs(324, 102).addBox(-10.4F, -21.0F, -55.3F, 10.4F, 7.0F, 0.5F, NWU)
            .texOffs(346, 102).addBox(-10.4F, -28.0F, -55.3F, 10.4F, 7.0F, 0.5F, NWD)
            .texOffs(372, 143).addBox(0.0F, -30.0F, -55.4F, 11.8F, 1.4F, 2.4F, NSEDU)
            .texOffs(0, 144).addBox(-11.8F, -30.0F, -55.4F, 11.8F, 1.4F, 2.4F, NSWDU)
            .texOffs(465, 63).addBox(12.4F, -20.2F, -53.8F, 4.6F, 8.0F, 2.2F, CubeDeformation.NONE)
            .texOffs(430, 162).addBox(12.8F, -14.8F, -54.05F, 3.8F, 2.2F, 0.65F, NWEDU)
            .texOffs(343, 151).addBox(11.0F, -24.6F, -33.6F, 1.6F, 1.8F, 1.4F, NWEDU)
            .texOffs(473, 135).addBox(16.1F, -29.8F, -47.2F, 2.6F, 2.8F, 1.2F, CubeDeformation.NONE)
            .texOffs(167, 165).addBox(16.35F, -29.6F, -46.05F, 2.1F, 2.4F, 0.15F, SE)
            .texOffs(72, 64).addBox(-17.0F, -20.2F, -53.8F, 4.6F, 8.0F, 2.2F, CubeDeformation.NONE)
            .texOffs(439, 162).addBox(-16.6F, -14.8F, -54.05F, 3.8F, 2.2F, 0.65F, NWEDU)
            .texOffs(350, 151).addBox(-13.0F, -24.6F, -33.6F, 1.6F, 1.8F, 1.4F, NEU)
            .texOffs(481, 135).addBox(-18.7F, -29.8F, -47.2F, 2.6F, 2.8F, 1.2F, CubeDeformation.NONE)
            .texOffs(177, 165).addBox(-18.45F, -29.6F, -46.05F, 2.1F, 2.4F, 0.15F, SE)
            .texOffs(269, 74).addBox(0.0F, -12.8F, -58.4F, 15.8F, 6.8F, 3.0F, NSEDU)
            .texOffs(307, 74).addBox(-15.8F, -12.8F, -58.4F, 15.8F, 6.8F, 3.0F, NSWDU)
            .texOffs(453, 125).addBox(0.0F, -6.0F, -56.6F, 14.0F, 1.4F, 3.6F, NSEDU)
            .texOffs(149, 129).addBox(-14.0F, -6.0F, -56.6F, 14.0F, 1.4F, 3.6F, NSWDU)
            .texOffs(372, 147).addBox(-3.4F, -10.0F, -58.6F, 6.8F, 3.6F, 0.3F, NWEDU)
            .texOffs(57, 148).addBox(-3.0F, -9.6F, -58.8F, 6.0F, 2.8F, 0.4F, NWEDU)
            .texOffs(473, 50).addBox(19.4F, -40.0F, -29.0F, 2.2F, 11.0F, 1.4F, CubeDeformation.NONE)
            .texOffs(489, 104).addBox(19.6F, -39.7F, -27.65F, 1.8F, 6.96F, 0.15F, SE)
            .texOffs(327, 155).addBox(19.6F, -32.3F, -27.65F, 1.8F, 3.0F, 0.15F, SE)
            .texOffs(78, 51).addBox(-21.6F, -40.0F, -29.0F, 2.2F, 11.0F, 1.4F, CubeDeformation.NONE)
            .texOffs(493, 104).addBox(-21.4F, -39.7F, -27.65F, 1.8F, 6.96F, 0.15F, SE)
            .texOffs(331, 155).addBox(-21.4F, -32.3F, -27.65F, 1.8F, 3.0F, 0.15F, SE)
            .texOffs(421, 117).addBox(0.0F, -51.15F, -21.4F, 12.5F, 0.35F, 4.8F, NSEDU)
            .texOffs(29, 118).addBox(-12.5F, -51.15F, -21.4F, 12.5F, 0.35F, 4.8F, NSWDU)
            .texOffs(222, 134).addBox(-17.4F, -12.8F, -6.8F, 7.8F, 2.4F, 2.0F, CubeDeformation.NONE)
            .texOffs(384, 139).addBox(-8.0F, -11.5F, -51.5F, 16.0F, 2.9F, 1.0F, NSDU)
            .texOffs(42, 140).addBox(-8.0F, -11.5F, -36.3571F, 16.0F, 2.9F, 1.0F, NSDU)
            .texOffs(76, 140).addBox(-8.0F, -11.5F, -21.2143F, 16.0F, 2.9F, 1.0F, NSU)
            .texOffs(418, 140).addBox(-8.0F, -11.5F, -6.0714F, 16.0F, 2.9F, 1.0F, NSDU)
            .texOffs(452, 140).addBox(-8.0F, -11.5F, 9.0714F, 16.0F, 2.9F, 1.0F, NSU)
            .texOffs(270, 143).addBox(-8.0F, -11.5F, 24.2143F, 16.0F, 2.9F, 1.0F, NSU)
            .texOffs(304, 143).addBox(-8.0F, -11.5F, 39.3571F, 16.0F, 2.9F, 1.0F, NSU)
            .texOffs(338, 143).addBox(-8.0F, -11.5F, 54.5F, 16.0F, 2.9F, 1.0F, NSDU)
            .texOffs(334, 139).addBox(-11.5F, -7.9F, -38.9F, 23.0F, 1.8F, 1.8F, NSU)
            .texOffs(448, 102).addBox(9.85F, -13.95F, -9.4F, 7.5F, 7.5F, 0.0F, N)
            .texOffs(49, 103).addBox(9.85F, -13.95F, -6.95F, 7.5F, 7.5F, 0.0F, N)
            .texOffs(79, 103).addBox(9.85F, -13.95F, -1.25F, 7.5F, 7.5F, 0.0F, N)
            .texOffs(430, 50).addBox(-17.2F, -13.2F, -3.6F, 6.2F, 6.2F, 6.0F, CubeDeformation.NONE)
            .texOffs(86, 20).addBox(-14.8F, -32.0F, -31.0F, 29.6F, 15.0F, 0.6F, SDU)
            .texOffs(241, 117).addBox(-14.8F, -33.6F, -31.4F, 29.6F, 1.2F, 4.4F, CubeDeformation.NONE)
            .texOffs(149, 124).addBox(-14.8F, -32.4F, -30.2F, 29.6F, 2.2F, 2.8F, NS)
            .texOffs(270, 139).addBox(-14.8F, -30.2F, -30.2F, 29.6F, 1.6F, 2.0F, S)
            .texOffs(280, 134).addBox(5.0F, -34.6F, -29.4F, 6.0F, 1.6F, 2.7F, NSWED)
            .texOffs(401, 50).addBox(-3.6F, -23.0F, -30.0F, 7.2F, 6.0F, 7.0F, SWED)
            .texOffs(140, 102).addBox(4.3F, -24.4F, -20.5F, 7.4F, 2.4F, 5.2F, NSWE)
            .texOffs(29, 54).addBox(5.6F, -22.6F, -19.4F, 4.8F, 5.6F, 5.4F, NSWD)
            .texOffs(166, 102).addBox(-11.7F, -24.4F, -20.5F, 7.4F, 2.4F, 5.2F, NSWE)
            .texOffs(481, 62).addBox(-10.4F, -22.6F, -19.4F, 4.8F, 5.6F, 5.4F, NED)
            .texOffs(345, 74).addBox(0.0F, -25.75F, -10.6F, 14.8F, 8.75F, 0.6F, NSU)
            .texOffs(376, 74).addBox(0.0F, -34.4F, -10.6F, 14.8F, 8.65F, 0.6F, NSED)
            .texOffs(407, 74).addBox(-14.8F, -25.75F, -10.6F, 14.8F, 8.75F, 0.6F, NSU)
            .texOffs(438, 74).addBox(-14.8F, -34.4F, -10.6F, 14.8F, 8.65F, 0.6F, NSD)
            .texOffs(0, 140).addBox(-9.4F, -8.0F, 19.0F, 18.8F, 2.0F, 2.0F, CubeDeformation.NONE)
            .texOffs(21, 66).addBox(-2.6F, -9.4F, 17.4F, 5.2F, 4.8F, 5.2F, NSWEU)
            .texOffs(461, 156).addBox(0.0F, -30.8F, -6.0F, 17.8F, 1.0F, 1.6F, NSEDU)
            .texOffs(0, 159).addBox(-17.8F, -30.8F, -6.0F, 17.8F, 1.0F, 1.6F, NSWDU)
            .texOffs(24, 0).addBox(-6.0F, -31.0F, -3.0F, 12.0F, 15.0F, 9.4F, NSWED)
            .texOffs(116, 124).addBox(0.6F, -29.8F, 39.9F, 2.0F, 3.4F, 1.8F, CubeDeformation.NONE)
            .texOffs(124, 124).addBox(-2.6F, -29.8F, 39.9F, 2.0F, 3.4F, 1.8F, CubeDeformation.NONE)
            .texOffs(51, 135).addBox(-8.5F, -18.6F, 31.9F, 2.6F, 1.8F, 2.6F, N)
            .texOffs(62, 135).addBox(-8.5F, -20.1F, 31.9F, 2.6F, 1.8F, 2.6F, NSWE)
            .texOffs(73, 135).addBox(-8.5F, -21.6F, 31.9F, 2.6F, 1.8F, 2.6F, NSWED)
            .texOffs(496, 135).addBox(-8.0F, -24.4F, 32.4F, 1.6F, 3.4F, 1.6F, NSWED)
            .texOffs(174, 63).addBox(0.0F, -18.5F, 40.4F, 17.8F, 9.5F, 0.8F, NSEU)
            .texOffs(273, 63).addBox(0.0F, -28.2F, 40.4F, 17.8F, 9.7F, 0.8F, NSED)
            .texOffs(311, 63).addBox(-17.8F, -18.5F, 40.4F, 17.8F, 9.5F, 0.8F, NSWU)
            .texOffs(349, 63).addBox(-17.8F, -28.2F, 40.4F, 17.8F, 9.7F, 0.8F, NSWD)
            .texOffs(401, 144).addBox(0.0F, -15.6F, 41.1F, 10.4F, 3.0F, 0.4F, SEDU)
            .texOffs(423, 144).addBox(-10.4F, -15.6F, 41.1F, 10.4F, 3.0F, 0.4F, SWDU)
            .texOffs(118, 118).addBox(11.95F, -21.65F, 40.9F, 5.5F, 4.9F, 0.7F, SWEDU)
            .texOffs(50, 124).addBox(-17.45F, -21.65F, 40.9F, 5.5F, 4.9F, 0.7F, SWEDU)
            .texOffs(180, 134).addBox(10.0F, -9.0F, 40.8F, 7.2F, 1.0F, 3.2F, CubeDeformation.NONE)
            .texOffs(201, 134).addBox(-17.2F, -9.0F, 40.8F, 7.2F, 1.0F, 3.2F, CubeDeformation.NONE)
            .texOffs(252, 165).addBox(5.6F, -24.4F, 41.1F, 1.8F, 1.8F, 0.6F, SWEDU)
            .texOffs(257, 165).addBox(1.2F, -24.4F, 41.1F, 1.8F, 1.8F, 0.6F, SWEDU)
            .texOffs(262, 165).addBox(-3.2F, -24.4F, 41.1F, 1.8F, 1.8F, 0.6F, SWEDU)
            .texOffs(267, 165).addBox(-7.6F, -24.4F, 41.1F, 1.8F, 1.8F, 0.6F, SWEDU)
            .texOffs(0, 148).addBox(-3.4F, -12.8F, 41.4F, 6.8F, 3.6F, 0.3F, CubeDeformation.NONE)
            .texOffs(70, 148).addBox(-3.0F, -12.4F, 41.5F, 6.0F, 2.8F, 0.4F, SWEDU)
            .texOffs(204, 110).addBox(0.0F, -7.2F, 55.0F, 14.0F, 3.2F, 3.0F, NSEDU)
            .texOffs(238, 110).addBox(-14.0F, -7.2F, 55.0F, 14.0F, 3.2F, 3.0F, NSWDU)
            .texOffs(455, 50).addBox(9.6F, -13.6F, 30.4F, 8.2F, 11.6F, 0.5F, CubeDeformation.NONE)
            .texOffs(60, 51).addBox(-17.8F, -13.6F, 30.4F, 8.2F, 11.6F, 0.5F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(24, 25).addBox(-12.0696F, -9.3058F, 0.0F, 23.4009F, 14.4168F, 0.0F, N), PartPose.offsetAndRotation(14.8527F, -35.9665F, -19.5667F, 1.5708F, -1.5621F, -1.6453F));
        trim.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(71, 36).addBox(-11.3313F, -9.3058F, 0.0F, 23.4009F, 14.4168F, 0.0F, N), PartPose.offsetAndRotation(-14.8527F, -35.9665F, -19.5667F, 1.5708F, 1.5621F, 1.6453F));
        trim.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(387, 63).addBox(-6.8F, -5.2145F, 0.0F, 13.6F, 10.4289F, 0.0F, N), PartPose.offsetAndRotation(14.908F, -38.5851F, -20.2F, -0.0745F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(415, 63).addBox(-6.8F, -5.2145F, 0.0F, 13.6F, 10.4289F, 0.0F, N), PartPose.offsetAndRotation(-14.908F, -38.5851F, -20.2F, -0.0745F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(270, 36).addBox(-14.8149F, -6.8447F, 0.0F, 29.6299F, 13.6894F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -38.4755F, -30.0825F, -0.206F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(330, 36).addBox(-14.8F, -6.6122F, 0.0F, 29.6F, 13.2242F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -38.5927F, -8.7198F, 3.0811F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(261, 0).addBox(-14.1F, -9.2F, 0.0F, 28.2F, 18.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -45.05F, -18.9F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(0, 87).addBox(-9.4F, -4.4085F, 0.0F, 18.8F, 8.8172F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -38.9938F, -8.7748F, 3.0792F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(273, 50).addBox(0.0F, 19.75F, -14.0F, 15.0F, 11.25F, 0.8F, SEU)
            .texOffs(305, 50).addBox(0.0F, 8.4F, -14.0F, 15.0F, 11.35F, 0.8F, NSED)
            .texOffs(337, 50).addBox(-15.0F, 19.75F, -14.0F, 15.0F, 11.25F, 0.8F, SWU)
            .texOffs(369, 50).addBox(-15.0F, 8.4F, -14.0F, 15.0F, 11.35F, 0.8F, NSWD)
            .texOffs(400, 19).addBox(13.6F, 13.0F, -8.5F, 4.6F, 15.4F, 0.9F, CubeDeformation.NONE)
            .texOffs(424, 19).addBox(13.6F, 13.0F, -12.3F, 3.8F, 15.4F, 0.9F, CubeDeformation.NONE)
            .texOffs(412, 19).addBox(-18.2F, 13.0F, -8.5F, 4.6F, 15.4F, 0.9F, CubeDeformation.NONE)
            .texOffs(434, 19).addBox(-17.4F, 13.0F, -12.3F, 3.8F, 15.4F, 0.9F, CubeDeformation.NONE)
            .texOffs(114, 165).addBox(8.9F, 26.0F, -47.2F, 2.2F, 2.2F, 0.8F, NSWEU)
            .texOffs(120, 165).addBox(3.9F, 26.0F, -47.2F, 2.2F, 2.2F, 0.8F, NSWEU)
            .texOffs(126, 165).addBox(-1.1F, 26.0F, -47.2F, 2.2F, 2.2F, 0.8F, NSWEU)
            .texOffs(132, 165).addBox(-6.1F, 26.0F, -47.2F, 2.2F, 2.2F, 0.8F, NSWEU)
            .texOffs(138, 165).addBox(-11.1F, 26.0F, -47.2F, 2.2F, 2.2F, 0.8F, CubeDeformation.NONE)
            .texOffs(272, 110).addBox(0.0F, 16.2F, -48.6F, 12.6F, 5.6F, 0.8F, NSEDU)
            .texOffs(299, 110).addBox(-12.6F, 16.2F, -48.6F, 12.6F, 5.6F, 0.8F, NSWDU)
            .texOffs(116, 64).addBox(5.0F, 20.5F, -17.0F, 9.8F, 9.9F, 0.6F, NSU)
            .texOffs(137, 64).addBox(5.0F, 10.4F, -17.0F, 9.8F, 10.1F, 0.6F, NSD)
            .texOffs(443, 63).addBox(-5.0F, 20.5F, -17.0F, 10.0F, 9.9F, 0.6F, NSU)
            .texOffs(50, 64).addBox(-5.0F, 10.4F, -17.0F, 10.0F, 10.1F, 0.6F, N)
            .texOffs(242, 64).addBox(-14.8F, 20.5F, -17.0F, 9.8F, 9.9F, 0.6F, NSU)
            .texOffs(0, 66).addBox(-14.8F, 10.4F, -17.0F, 9.8F, 10.1F, 0.6F, NSD)
            .texOffs(158, 64).addBox(-1.8F, -23.4F, -8.6F, 3.6F, 6.8F, 3.2F, SWEDU)
            .texOffs(505, 0).addBox(7.0F, -27.0F, -8.5F, 2.0F, 14.0F, 0.5F, CubeDeformation.NONE)
            .texOffs(502, 66).addBox(7.0F, -25.2F, -9.1F, 2.0F, 10.4F, 0.5F, CubeDeformation.NONE)
            .texOffs(135, 103).addBox(7.0F, -23.4F, -9.7F, 2.0F, 6.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(505, 15).addBox(-9.0F, -27.0F, -8.5F, 2.0F, 14.0F, 0.5F, CubeDeformation.NONE)
            .texOffs(507, 66).addBox(-9.0F, -25.2F, -9.1F, 2.0F, 10.4F, 0.5F, CubeDeformation.NONE)
            .texOffs(26, 104).addBox(-9.0F, -23.4F, -9.7F, 2.0F, 6.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(486, 0).addBox(9.8F, -10.5F, -29.2F, 8.5F, 15.3F, 1.0F, NSWEU)
            .texOffs(147, 20).addBox(9.8F, -25.5F, -29.2F, 8.5F, 15.0F, 1.0F, NSWE)
            .texOffs(486, 17).addBox(9.8F, -40.8F, -29.2F, 8.5F, 15.3F, 1.0F, NSWED)
            .texOffs(343, 19).addBox(-18.3F, -10.5F, -29.2F, 8.5F, 15.3F, 1.0F, NSWE)
            .texOffs(166, 20).addBox(-18.3F, -25.5F, -29.2F, 8.5F, 15.0F, 1.0F, NSWE)
            .texOffs(362, 19).addBox(-18.3F, -40.8F, -29.2F, 8.5F, 15.3F, 1.0F, NSWED)
            .texOffs(86, 0).addBox(0.0F, -10.5F, -16.0F, 9.8F, 15.1F, 4.0F, NSEU)
            .texOffs(394, 0).addBox(0.0F, -25.5F, -16.0F, 9.8F, 15.0F, 4.0F, NSE)
            .texOffs(114, 0).addBox(0.0F, -40.6F, -16.0F, 9.8F, 15.1F, 4.0F, NSE)
            .texOffs(142, 0).addBox(-9.8F, -10.5F, -16.0F, 9.8F, 15.1F, 4.0F, NSWU)
            .texOffs(422, 0).addBox(-9.8F, -25.5F, -16.0F, 9.8F, 15.0F, 4.0F, NSW)
            .texOffs(170, 0).addBox(-9.8F, -40.6F, -16.0F, 9.8F, 15.1F, 4.0F, NSW)
            .texOffs(63, 124).addBox(-9.4F, -35.4F, -16.8F, 4.4F, 4.4F, 0.8F, NEDU)
            .texOffs(74, 124).addBox(-9.4F, -35.4F, -18.3F, 4.4F, 4.4F, 0.8F, NEDU)
            .texOffs(85, 124).addBox(-9.4F, -35.4F, -19.8F, 4.4F, 4.4F, 0.8F, NEDU)
            .texOffs(67, 0).addBox(-3.0F, -56.0F, -8.2F, 6.0F, 18.0F, 3.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(226, 84).addBox(-1.4F, -3.4F, -1.2F, 2.8F, 6.8F, 2.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(17.0F, -9.4F, -55.8F, 0.0F, -0.3142F, 0.0F));
        trim.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(445, 144).addBox(-45.0F, -28.0F, -12.6F, 9.0F, 3.4F, 0.5F, CubeDeformation.NONE)
            .texOffs(0, 96).addBox(-28.6F, -14.0F, -14.6F, 15.8F, 7.2F, 0.8F, NSEU)
            .texOffs(464, 144).addBox(-45.0F, -28.0F, 12.1F, 9.0F, 3.4F, 0.5F, NSWDU)
            .texOffs(476, 96).addBox(-28.6F, -14.0F, 13.8F, 15.8F, 7.2F, 0.8F, NSWEU)
            .texOffs(185, 129).addBox(-52.0F, -11.8F, -8.7F, 13.5F, 3.4F, 1.4F, NSWDU)
            .texOffs(215, 129).addBox(-38.5F, -11.8F, -8.7F, 13.5F, 3.4F, 1.4F, NSDU)
            .texOffs(245, 129).addBox(-25.0F, -11.8F, -8.7F, 13.5F, 3.4F, 1.4F, NSU)
            .texOffs(275, 129).addBox(-11.5F, -11.8F, -8.7F, 13.5F, 3.4F, 1.4F, NSDU)
            .texOffs(305, 129).addBox(2.0F, -11.8F, -8.7F, 13.5F, 3.4F, 1.4F, NSU)
            .texOffs(335, 129).addBox(15.5F, -11.8F, -8.7F, 13.5F, 3.4F, 1.4F, NSU)
            .texOffs(365, 129).addBox(29.0F, -11.8F, -8.7F, 13.5F, 3.4F, 1.4F, NSDU)
            .texOffs(395, 129).addBox(42.5F, -11.8F, -8.7F, 13.5F, 3.4F, 1.4F, NSEDU)
            .texOffs(0, 130).addBox(-52.0F, -11.8F, 7.3F, 13.5F, 3.4F, 1.4F, NSWU)
            .texOffs(30, 130).addBox(-38.5F, -11.8F, 7.3F, 13.5F, 3.4F, 1.4F, NSDU)
            .texOffs(60, 130).addBox(-25.0F, -11.8F, 7.3F, 13.5F, 3.4F, 1.4F, NSU)
            .texOffs(90, 130).addBox(-11.5F, -11.8F, 7.3F, 13.5F, 3.4F, 1.4F, NSDU)
            .texOffs(425, 130).addBox(2.0F, -11.8F, 7.3F, 13.5F, 3.4F, 1.4F, NSU)
            .texOffs(455, 130).addBox(15.5F, -11.8F, 7.3F, 13.5F, 3.4F, 1.4F, NSU)
            .texOffs(120, 134).addBox(29.0F, -11.8F, 7.3F, 13.5F, 3.4F, 1.4F, NSDU)
            .texOffs(150, 134).addBox(42.5F, -11.8F, 7.3F, 13.5F, 3.4F, 1.4F, NSEDU)
            .texOffs(387, 147).addBox(-21.2F, -26.55F, -12.0F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(15, 148).addBox(-21.2F, -26.55F, -5.0F, 5.9F, 2.35F, 1.0F, NSWED)
            .texOffs(29, 148).addBox(-21.2F, -26.55F, 4.0F, 5.9F, 2.35F, 1.0F, NSWED)
            .texOffs(43, 148).addBox(-21.2F, -26.55F, 11.0F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(425, 93).addBox(-28.0F, -25.0F, 14.5F, 7.75F, 7.6F, 0.5F, N)
            .texOffs(442, 93).addBox(-20.25F, -25.0F, 14.5F, 7.85F, 7.6F, 0.5F, NEU)
            .texOffs(459, 93).addBox(-28.0F, -32.6F, 14.5F, 7.75F, 7.6F, 0.5F, NSD)
            .texOffs(38, 94).addBox(-20.25F, -32.6F, 14.5F, 7.85F, 7.6F, 0.5F, NED)
            .texOffs(55, 94).addBox(-28.0F, -25.0F, -15.0F, 7.75F, 7.6F, 0.5F, S)
            .texOffs(72, 94).addBox(-20.25F, -25.0F, -15.0F, 7.85F, 7.6F, 0.5F, SEU)
            .texOffs(89, 94).addBox(-28.0F, -32.6F, -15.0F, 7.75F, 7.6F, 0.5F, NSD)
            .texOffs(106, 94).addBox(-20.25F, -32.6F, -15.0F, 7.85F, 7.6F, 0.5F, NSED)
            .texOffs(150, 165).addBox(-26.8F, -20.6F, 14.3F, 2.4F, 2.4F, 0.3F, NED)
            .texOffs(156, 165).addBox(-26.8F, -20.6F, -14.6F, 2.4F, 2.4F, 0.3F, SED)
            .texOffs(204, 84).addBox(-3.4F, -34.6F, 5.6F, 10.2F, 8.6F, 0.8F, NSWED)
            .texOffs(263, 84).addBox(-3.4F, -34.6F, -6.4F, 10.2F, 8.6F, 0.8F, NSWED)
            .texOffs(361, 159).addBox(41.0F, -7.4F, 2.9F, 13.0F, 1.8F, 0.3F, SWEDU)
            .texOffs(388, 159).addBox(41.0F, -7.4F, -3.2F, 13.0F, 1.8F, 0.3F, NWEDU)
            .texOffs(366, 134).addBox(58.0F, -7.0F, -9.0F, 6.2F, 3.0F, 1.2F, NSEDU)
            .texOffs(381, 134).addBox(58.0F, -7.0F, -13.2F, 6.2F, 3.0F, 1.2F, NSEDU)
            .texOffs(396, 134).addBox(58.0F, -7.0F, 7.8F, 6.2F, 3.0F, 1.2F, NSEDU)
            .texOffs(0, 135).addBox(58.0F, -7.0F, 12.0F, 6.2F, 3.0F, 1.2F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(220, 178).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(5.0F, -48.2F, -14.0F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(285, 84).addBox(-1.4F, -3.4F, -1.2F, 2.8F, 6.8F, 2.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(-17.0F, -9.4F, -55.8F, 0.0F, 0.3142F, 0.0F));
        trim.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(226, 178).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-5.0F, -48.2F, -14.0F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(192, 165).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -13.0F, -5.8F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(197, 165).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -51.0F, -5.8F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(113, 159).addBox(-7.0F, -1.6F, -0.6627F, 14.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-16.6F, -38.0F, -5.8F, -1.1781F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(144, 159).addBox(-7.0F, -1.6F, -0.6627F, 14.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-16.6F, -38.0F, -5.8F, -0.3927F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(175, 159).addBox(-7.0F, -1.6F, -0.6627F, 14.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-16.6F, -38.0F, -5.8F, 0.3927F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(206, 159).addBox(-7.0F, -1.6F, -0.6627F, 14.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-16.6F, -38.0F, -5.8F, 1.1781F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(237, 159).addBox(-7.0F, -1.6F, -0.6627F, 14.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-16.6F, -38.0F, -5.8F, 1.9635F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(268, 159).addBox(-7.0F, -1.6F, -0.6627F, 14.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-16.6F, -38.0F, -5.8F, 2.7489F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(299, 159).addBox(-7.0F, -1.6F, -0.6627F, 14.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-16.6F, -38.0F, -5.8F, -2.7489F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(330, 159).addBox(-7.0F, -1.6F, -0.6627F, 14.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-16.6F, -38.0F, -5.8F, -1.9635F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(357, 151).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -31.0F, -5.8F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(364, 151).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -45.0F, -5.8F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(202, 165).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -50.8059F, -5.8484F, 1.3265F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(207, 165).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -52.9406F, -5.3162F, -1.8151F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(214, 117).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSWDU), PartPose.offsetAndRotation(14.6F, -7.0F, -38.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(214, 117).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(14.6F, -7.0F, -38.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(214, 117).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(14.6F, -7.0F, -38.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(214, 117).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, SDU), PartPose.offsetAndRotation(14.6F, -7.0F, -38.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(214, 117).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, SDU), PartPose.offsetAndRotation(14.6F, -7.0F, -38.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(214, 117).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(14.6F, -7.0F, -38.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(214, 117).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(14.6F, -7.0F, -38.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(214, 117).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSEDU), PartPose.offsetAndRotation(14.6F, -7.0F, -38.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(450, 0).addBox(-8.9F, -8.9F, 0.0F, 17.8F, 17.8F, 0.0F, N), PartPose.offsetAndRotation(11.6F, -7.0F, -38.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(214, 117).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSWDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -38.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(214, 117).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -38.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(214, 117).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -38.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(214, 117).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, SDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -38.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(214, 117).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -38.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(214, 117).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -38.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(214, 117).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -38.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(214, 117).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSEDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -38.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(450, 18).addBox(-8.9F, -8.9F, 0.0F, 17.8F, 17.8F, 0.0F, N), PartPose.offsetAndRotation(-11.6F, -7.0F, -38.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(64, 118).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, 0.2618F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(91, 118).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, 0.7854F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(0, 119).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, 1.309F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(456, 119).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, 1.8326F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(483, 119).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, 2.3562F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(241, 123).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, 2.8798F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(268, 123).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, -2.8798F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(295, 123).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, -2.3562F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(322, 123).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, -1.8326F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(349, 123).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, -1.309F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(376, 123).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, -0.7854F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(403, 123).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, -0.2618F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(34, 103).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(13.6F, -10.2F, 2.0F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(506, 130).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, 0.2618F));
        trim.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(114, 135).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, 0.7854F));
        trim.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(503, 135).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, 1.309F));
        trim.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(120, 139).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, 1.8326F));
        trim.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(126, 139).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, 2.3562F));
        trim.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(132, 139).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, 2.8798F));
        trim.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(138, 139).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, -2.8798F));
        trim.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(144, 139).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, -2.3562F));
        trim.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(150, 139).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, -1.8326F));
        trim.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(156, 139).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, -1.309F));
        trim.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(162, 139).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, -0.7854F));
        trim.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(168, 139).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, -0.2618F));
        trim.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(64, 103).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(13.6F, -10.2F, -6.15F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(174, 139).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, 0.2618F));
        trim.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(180, 139).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, 0.7854F));
        trim.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(186, 139).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, 1.309F));
        trim.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(192, 139).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, 1.8326F));
    }

    private static void trim2(PartDefinition root) {
        PartDefinition trim = root.getChild("trim");
        trim.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(198, 139).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, 2.3562F));
        trim.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(204, 139).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, 2.8798F));
        trim.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(210, 139).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, -2.8798F));
        trim.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(216, 139).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, -2.3562F));
        trim.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(222, 139).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, -1.8326F));
        trim.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(228, 139).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, -1.309F));
        trim.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(240, 139).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, -0.2618F));
        trim.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(94, 103).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(13.6F, -10.2F, -0.45F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(216, 178).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(13.6F, -14.2F, -7.4F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(144, 165).addBox(7.0F, -31.4F, -24.35F, 2.0F, 1.6F, 0.75F, NSWED), PartPose.offsetAndRotation(0.0F, -13.0098F, 10.6835F, 0.4363F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(490, 87).addBox(-3.9F, -3.35F, -0.7F, 7.8F, 6.7F, 1.4F, NWU), PartPose.offsetAndRotation(8.0F, -25.1F, -18.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(486, 34).addBox(4.2F, -37.0F, -15.7F, 7.6F, 11.6F, 1.4F, NSWED)
            .texOffs(505, 44).addBox(11.0F, -35.0F, -16.5F, 1.0F, 8.4F, 2.0F, NWED)
            .texOffs(505, 55).addBox(4.0F, -35.0F, -16.5F, 1.0F, 8.4F, 2.0F, NSWED)
            .texOffs(27, 135).addBox(5.9F, -41.3F, -15.9F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE)
            .texOffs(486, 48).addBox(-11.8F, -37.0F, -15.7F, 7.6F, 11.6F, 1.4F, NSWED)
            .texOffs(263, 64).addBox(-5.0F, -35.0F, -16.5F, 1.0F, 8.4F, 2.0F, NSWED)
            .texOffs(42, 66).addBox(-12.0F, -35.0F, -16.5F, 1.0F, 8.4F, 2.0F, NWED)
            .texOffs(39, 135).addBox(-10.1F, -41.3F, -15.9F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 2.6052F, -5.6131F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(211, 144).addBox(-3.8F, -0.2F, -1.6F, 7.6F, 0.4F, 3.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(7.0F, -43.0F, -26.4F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(353, 93).addBox(-3.9F, -3.35F, -0.7F, 7.8F, 6.7F, 1.4F, NWEU), PartPose.offsetAndRotation(-8.0F, -25.1F, -18.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(233, 144).addBox(-3.8F, -0.2F, -1.6F, 7.6F, 0.4F, 3.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(-7.0F, -43.0F, -26.4F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(86, 63).addBox(-7.5F, -5.4F, 0.0F, 15.0F, 10.8F, 0.0F, N), PartPose.offsetAndRotation(16.1F, -22.4F, -20.3F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(212, 63).addBox(-7.5F, -5.4F, 0.0F, 15.0F, 10.8F, 0.0F, N), PartPose.offsetAndRotation(-16.1F, -22.4F, -20.3F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(296, 84).addBox(-2.0396F, -4.6F, -9.2F, 4.0792F, 9.2F, 0.2F, NSWDU), PartPose.offsetAndRotation(13.2F, -7.0F, 20.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(296, 84).addBox(-2.0396F, -4.6F, -9.2F, 4.0792F, 9.2F, 0.2F, NS), PartPose.offsetAndRotation(13.2F, -7.0F, 20.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(296, 84).addBox(-2.0396F, -4.6F, -9.2F, 4.0792F, 9.2F, 0.2F, NS), PartPose.offsetAndRotation(13.2F, -7.0F, 20.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(296, 84).addBox(-2.0396F, -4.6F, -9.2F, 4.0792F, 9.2F, 0.2F, NSD), PartPose.offsetAndRotation(13.2F, -7.0F, 20.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(296, 84).addBox(-2.0396F, -4.6F, -9.2F, 4.0792F, 9.2F, 0.2F, NSD), PartPose.offsetAndRotation(13.2F, -7.0F, 20.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(296, 84).addBox(-2.0396F, -4.6F, -9.2F, 4.0792F, 9.2F, 0.2F, NS), PartPose.offsetAndRotation(13.2F, -7.0F, 20.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(296, 84).addBox(-2.0396F, -4.6F, -9.2F, 4.0792F, 9.2F, 0.2F, NS), PartPose.offsetAndRotation(13.2F, -7.0F, 20.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(296, 84).addBox(-2.0396F, -4.6F, -9.2F, 4.0792F, 9.2F, 0.2F, NSEDU), PartPose.offsetAndRotation(13.2F, -7.0F, 20.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(198, 19).addBox(-9.0F, -9.0F, 0.0F, 18.0F, 18.0F, 0.0F, N), PartPose.offsetAndRotation(8.6F, -7.0F, 20.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(296, 84).addBox(-2.0396F, -4.6F, -9.2F, 4.0792F, 9.2F, 0.2F, NSWDU), PartPose.offsetAndRotation(-13.2F, -7.0F, 20.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(296, 84).addBox(-2.0396F, -4.6F, -9.2F, 4.0792F, 9.2F, 0.2F, NS), PartPose.offsetAndRotation(-13.2F, -7.0F, 20.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(296, 84).addBox(-2.0396F, -4.6F, -9.2F, 4.0792F, 9.2F, 0.2F, NS), PartPose.offsetAndRotation(-13.2F, -7.0F, 20.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(296, 84).addBox(-2.0396F, -4.6F, -9.2F, 4.0792F, 9.2F, 0.2F, NSU), PartPose.offsetAndRotation(-13.2F, -7.0F, 20.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(296, 84).addBox(-2.0396F, -4.6F, -9.2F, 4.0792F, 9.2F, 0.2F, NSU), PartPose.offsetAndRotation(-13.2F, -7.0F, 20.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(296, 84).addBox(-2.0396F, -4.6F, -9.2F, 4.0792F, 9.2F, 0.2F, NS), PartPose.offsetAndRotation(-13.2F, -7.0F, 20.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(296, 84).addBox(-2.0396F, -4.6F, -9.2F, 4.0792F, 9.2F, 0.2F, NS), PartPose.offsetAndRotation(-13.2F, -7.0F, 20.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(296, 84).addBox(-2.0396F, -4.6F, -9.2F, 4.0792F, 9.2F, 0.2F, NSEDU), PartPose.offsetAndRotation(-13.2F, -7.0F, 20.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(234, 19).addBox(-9.0F, -9.0F, 0.0F, 18.0F, 18.0F, 0.0F, N), PartPose.offsetAndRotation(-8.6F, -7.0F, 20.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(500, 144).addBox(-2.1F, -2.3F, -0.7473F, 4.2F, 2.3F, 1.4946F, D), PartPose.offsetAndRotation(3.3F, -33.4F, 1.0F, -2.8274F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(83, 148).addBox(-2.1F, -2.3F, -0.7473F, 4.2F, 2.3F, 1.4946F, D), PartPose.offsetAndRotation(3.3F, -33.4F, 1.0F, -2.1991F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(95, 148).addBox(-2.1F, -2.3F, -0.7473F, 4.2F, 2.3F, 1.4946F, D), PartPose.offsetAndRotation(3.3F, -33.4F, 1.0F, -1.5708F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(107, 148).addBox(-2.1F, -2.3F, -0.7473F, 4.2F, 2.3F, 1.4946F, D), PartPose.offsetAndRotation(3.3F, -33.4F, 1.0F, -0.9425F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(119, 148).addBox(-2.1F, -2.3F, -0.7473F, 4.2F, 2.3F, 1.4946F, D), PartPose.offsetAndRotation(3.3F, -33.4F, 1.0F, -0.3142F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(143, 148).addBox(-2.1F, -2.3F, -0.7473F, 4.2F, 2.3F, 1.4946F, D), PartPose.offsetAndRotation(3.3F, -33.4F, 1.0F, 0.9425F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(155, 148).addBox(-2.1F, -2.3F, -0.7473F, 4.2F, 2.3F, 1.4946F, D), PartPose.offsetAndRotation(3.3F, -33.4F, 1.0F, 1.5708F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(167, 148).addBox(-2.1F, -2.3F, -0.7473F, 4.2F, 2.3F, 1.4946F, D), PartPose.offsetAndRotation(3.3F, -33.4F, 1.0F, 2.1991F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(179, 148).addBox(-2.1F, -2.3F, -0.7473F, 4.2F, 2.3F, 1.4946F, D), PartPose.offsetAndRotation(3.3F, -33.4F, 1.0F, 2.8274F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(237, 152).addBox(-0.9748F, -3.0F, -0.2F, 1.9495F, 3.0F, 0.4F, D), PartPose.offsetAndRotation(5.4F, -33.4F, 1.0F, -1.5708F, -1.2566F, 1.5708F));
        trim.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(242, 152).addBox(-0.9748F, -3.0F, -0.2F, 1.9495F, 3.0F, 0.4F, D), PartPose.offsetAndRotation(5.4F, -33.4F, 1.0F, -1.5708F, -0.6283F, 1.5708F));
        trim.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(399, 152).addBox(-0.9748F, -3.0F, -0.2F, 1.9495F, 3.0F, 0.4F, D), PartPose.offsetAndRotation(5.4F, -33.4F, 1.0F, -1.5708F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(404, 152).addBox(-0.9748F, -3.0F, -0.2F, 1.9495F, 3.0F, 0.4F, D), PartPose.offsetAndRotation(5.4F, -33.4F, 1.0F, -1.5708F, 0.6283F, 1.5708F));
        trim.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(419, 152).addBox(-0.9748F, -3.0F, -0.2F, 1.9495F, 3.0F, 0.4F, D), PartPose.offsetAndRotation(5.4F, -33.4F, 1.0F, 1.5708F, 0.6283F, -1.5708F));
        trim.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(424, 152).addBox(-0.9748F, -3.0F, -0.2F, 1.9495F, 3.0F, 0.4F, D), PartPose.offsetAndRotation(5.4F, -33.4F, 1.0F, 1.5708F, 0.0F, -1.5708F));
        trim.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(429, 152).addBox(-0.9748F, -3.0F, -0.2F, 1.9495F, 3.0F, 0.4F, D), PartPose.offsetAndRotation(5.4F, -33.4F, 1.0F, 1.5708F, -0.6283F, -1.5708F));
        trim.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(434, 152).addBox(-0.9748F, -3.0F, -0.2F, 1.9495F, 3.0F, 0.4F, D), PartPose.offsetAndRotation(5.4F, -33.4F, 1.0F, 1.5708F, -1.2566F, -1.5708F));
        trim.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(123, 111).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(5.2F, -33.4F, 1.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(491, 112).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(5.6F, -33.4F, 1.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(439, 152).addBox(-0.9748F, -3.0F, -0.15F, 1.9495F, 3.0F, 0.3F, D), PartPose.offsetAndRotation(1.15F, -33.4F, 1.0F, -1.5708F, -1.2566F, 1.5708F));
        trim.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(444, 152).addBox(-0.9748F, -3.0F, -0.15F, 1.9495F, 3.0F, 0.3F, D), PartPose.offsetAndRotation(1.15F, -33.4F, 1.0F, -1.5708F, -0.6283F, 1.5708F));
        trim.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(469, 152).addBox(-0.9748F, -3.0F, -0.15F, 1.9495F, 3.0F, 0.3F, D), PartPose.offsetAndRotation(1.15F, -33.4F, 1.0F, 1.5708F, 0.6283F, -1.5708F));
        trim.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(474, 152).addBox(-0.9748F, -3.0F, -0.15F, 1.9495F, 3.0F, 0.3F, D), PartPose.offsetAndRotation(1.15F, -33.4F, 1.0F, 1.5708F, 0.0F, -1.5708F));
        trim.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(479, 152).addBox(-0.9748F, -3.0F, -0.15F, 1.9495F, 3.0F, 0.3F, D), PartPose.offsetAndRotation(1.15F, -33.4F, 1.0F, 1.5708F, -0.6283F, -1.5708F));
        trim.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(484, 152).addBox(-0.9748F, -3.0F, -0.15F, 1.9495F, 3.0F, 0.3F, D), PartPose.offsetAndRotation(1.15F, -33.4F, 1.0F, 1.5708F, -1.2566F, -1.5708F));
        trim.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(136, 117).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(1.0F, -33.4F, 1.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(149, 117).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(1.3F, -33.4F, 1.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(371, 151).addBox(-0.6627F, -1.6F, -1.0F, 1.3255F, 1.6F, 2.0F, D), PartPose.offsetAndRotation(7.4F, -31.0F, 1.0F, -1.5708F, -1.1781F, 1.5708F));
        trim.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(378, 151).addBox(-0.6627F, -1.6F, -1.0F, 1.3255F, 1.6F, 2.0F, D), PartPose.offsetAndRotation(7.4F, -31.0F, 1.0F, -1.5708F, -0.3927F, 1.5708F));
        trim.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(385, 151).addBox(-0.6627F, -1.6F, -1.0F, 1.3255F, 1.6F, 2.0F, D), PartPose.offsetAndRotation(7.4F, -31.0F, 1.0F, -1.5708F, 0.3927F, 1.5708F));
        trim.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(392, 151).addBox(-0.6627F, -1.6F, -1.0F, 1.3255F, 1.6F, 2.0F, D), PartPose.offsetAndRotation(7.4F, -31.0F, 1.0F, -1.5708F, 1.1781F, 1.5708F));
        trim.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(7, 152).addBox(-0.6627F, -1.6F, -1.0F, 1.3255F, 1.6F, 2.0F, D), PartPose.offsetAndRotation(7.4F, -31.0F, 1.0F, 1.5708F, 0.3927F, -1.5708F));
        trim.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(14, 152).addBox(-0.6627F, -1.6F, -1.0F, 1.3255F, 1.6F, 2.0F, D), PartPose.offsetAndRotation(7.4F, -31.0F, 1.0F, 1.5708F, -0.3927F, -1.5708F));
        trim.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(21, 152).addBox(-0.6627F, -1.6F, -1.0F, 1.3255F, 1.6F, 2.0F, D), PartPose.offsetAndRotation(7.4F, -31.0F, 1.0F, 1.5708F, -1.1781F, -1.5708F));
        trim.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(28, 152).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(6.4F, -31.0F, 1.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(35, 152).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(8.4F, -31.0F, 1.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(191, 148).addBox(-2.1F, -2.3F, -0.7473F, 4.2F, 2.3F, 1.4946F, D), PartPose.offsetAndRotation(-3.3F, -33.4F, 1.0F, -2.8274F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(203, 148).addBox(-2.1F, -2.3F, -0.7473F, 4.2F, 2.3F, 1.4946F, D), PartPose.offsetAndRotation(-3.3F, -33.4F, 1.0F, -2.1991F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(215, 148).addBox(-2.1F, -2.3F, -0.7473F, 4.2F, 2.3F, 1.4946F, D), PartPose.offsetAndRotation(-3.3F, -33.4F, 1.0F, -1.5708F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(227, 148).addBox(-2.1F, -2.3F, -0.7473F, 4.2F, 2.3F, 1.4946F, D), PartPose.offsetAndRotation(-3.3F, -33.4F, 1.0F, -0.9425F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(239, 148).addBox(-2.1F, -2.3F, -0.7473F, 4.2F, 2.3F, 1.4946F, D), PartPose.offsetAndRotation(-3.3F, -33.4F, 1.0F, -0.3142F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(413, 148).addBox(-2.1F, -2.3F, -0.7473F, 4.2F, 2.3F, 1.4946F, D), PartPose.offsetAndRotation(-3.3F, -33.4F, 1.0F, 0.9425F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(425, 148).addBox(-2.1F, -2.3F, -0.7473F, 4.2F, 2.3F, 1.4946F, D), PartPose.offsetAndRotation(-3.3F, -33.4F, 1.0F, 1.5708F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(437, 148).addBox(-2.1F, -2.3F, -0.7473F, 4.2F, 2.3F, 1.4946F, D), PartPose.offsetAndRotation(-3.3F, -33.4F, 1.0F, 2.1991F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(449, 148).addBox(-2.1F, -2.3F, -0.7473F, 4.2F, 2.3F, 1.4946F, D), PartPose.offsetAndRotation(-3.3F, -33.4F, 1.0F, 2.8274F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(489, 152).addBox(-0.9748F, -3.0F, -0.2F, 1.9495F, 3.0F, 0.4F, D), PartPose.offsetAndRotation(-5.4F, -33.4F, 1.0F, -1.5708F, -1.2566F, 1.5708F));
        trim.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(494, 152).addBox(-0.9748F, -3.0F, -0.2F, 1.9495F, 3.0F, 0.4F, D), PartPose.offsetAndRotation(-5.4F, -33.4F, 1.0F, -1.5708F, -0.6283F, 1.5708F));
        trim.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(499, 152).addBox(-0.9748F, -3.0F, -0.2F, 1.9495F, 3.0F, 0.4F, D), PartPose.offsetAndRotation(-5.4F, -33.4F, 1.0F, -1.5708F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(504, 152).addBox(-0.9748F, -3.0F, -0.2F, 1.9495F, 3.0F, 0.4F, D), PartPose.offsetAndRotation(-5.4F, -33.4F, 1.0F, -1.5708F, 0.6283F, 1.5708F));
        trim.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(257, 155).addBox(-0.9748F, -3.0F, -0.2F, 1.9495F, 3.0F, 0.4F, D), PartPose.offsetAndRotation(-5.4F, -33.4F, 1.0F, 1.5708F, 0.6283F, -1.5708F));
        trim.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(262, 155).addBox(-0.9748F, -3.0F, -0.2F, 1.9495F, 3.0F, 0.4F, D), PartPose.offsetAndRotation(-5.4F, -33.4F, 1.0F, 1.5708F, 0.0F, -1.5708F));
        trim.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(267, 155).addBox(-0.9748F, -3.0F, -0.2F, 1.9495F, 3.0F, 0.4F, D), PartPose.offsetAndRotation(-5.4F, -33.4F, 1.0F, 1.5708F, -0.6283F, -1.5708F));
        trim.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(272, 155).addBox(-0.9748F, -3.0F, -0.2F, 1.9495F, 3.0F, 0.4F, D), PartPose.offsetAndRotation(-5.4F, -33.4F, 1.0F, 1.5708F, -1.2566F, -1.5708F));
        trim.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(162, 117).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(-5.2F, -33.4F, 1.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(175, 117).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(-5.6F, -33.4F, 1.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(277, 155).addBox(-0.9748F, -3.0F, -0.15F, 1.9495F, 3.0F, 0.3F, D), PartPose.offsetAndRotation(-1.15F, -33.4F, 1.0F, -1.5708F, -1.2566F, 1.5708F));
        trim.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(282, 155).addBox(-0.9748F, -3.0F, -0.15F, 1.9495F, 3.0F, 0.3F, D), PartPose.offsetAndRotation(-1.15F, -33.4F, 1.0F, -1.5708F, -0.6283F, 1.5708F));
        trim.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(307, 155).addBox(-0.9748F, -3.0F, -0.15F, 1.9495F, 3.0F, 0.3F, D), PartPose.offsetAndRotation(-1.15F, -33.4F, 1.0F, 1.5708F, 0.6283F, -1.5708F));
        trim.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(312, 155).addBox(-0.9748F, -3.0F, -0.15F, 1.9495F, 3.0F, 0.3F, D), PartPose.offsetAndRotation(-1.15F, -33.4F, 1.0F, 1.5708F, 0.0F, -1.5708F));
        trim.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(317, 155).addBox(-0.9748F, -3.0F, -0.15F, 1.9495F, 3.0F, 0.3F, D), PartPose.offsetAndRotation(-1.15F, -33.4F, 1.0F, 1.5708F, -0.6283F, -1.5708F));
        trim.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(322, 155).addBox(-0.9748F, -3.0F, -0.15F, 1.9495F, 3.0F, 0.3F, D), PartPose.offsetAndRotation(-1.15F, -33.4F, 1.0F, 1.5708F, -1.2566F, -1.5708F));
        trim.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(188, 117).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(-1.0F, -33.4F, 1.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(201, 117).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(-1.3F, -33.4F, 1.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(42, 152).addBox(-0.6627F, -1.6F, -1.0F, 1.3255F, 1.6F, 2.0F, D), PartPose.offsetAndRotation(-7.4F, -31.0F, 1.0F, -1.5708F, -1.1781F, 1.5708F));
        trim.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(49, 152).addBox(-0.6627F, -1.6F, -1.0F, 1.3255F, 1.6F, 2.0F, D), PartPose.offsetAndRotation(-7.4F, -31.0F, 1.0F, -1.5708F, -0.3927F, 1.5708F));
        trim.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(56, 152).addBox(-0.6627F, -1.6F, -1.0F, 1.3255F, 1.6F, 2.0F, D), PartPose.offsetAndRotation(-7.4F, -31.0F, 1.0F, -1.5708F, 0.3927F, 1.5708F));
        trim.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(63, 152).addBox(-0.6627F, -1.6F, -1.0F, 1.3255F, 1.6F, 2.0F, D), PartPose.offsetAndRotation(-7.4F, -31.0F, 1.0F, -1.5708F, 1.1781F, 1.5708F));
        trim.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(70, 152).addBox(-0.6627F, -1.6F, -1.0F, 1.3255F, 1.6F, 2.0F, D), PartPose.offsetAndRotation(-7.4F, -31.0F, 1.0F, 1.5708F, 1.1781F, -1.5708F));
        trim.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(77, 152).addBox(-0.6627F, -1.6F, -1.0F, 1.3255F, 1.6F, 2.0F, D), PartPose.offsetAndRotation(-7.4F, -31.0F, 1.0F, 1.5708F, 0.3927F, -1.5708F));
        trim.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(84, 152).addBox(-0.6627F, -1.6F, -1.0F, 1.3255F, 1.6F, 2.0F, D), PartPose.offsetAndRotation(-7.4F, -31.0F, 1.0F, 1.5708F, -0.3927F, -1.5708F));
        trim.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(91, 152).addBox(-0.6627F, -1.6F, -1.0F, 1.3255F, 1.6F, 2.0F, D), PartPose.offsetAndRotation(-7.4F, -31.0F, 1.0F, 1.5708F, -1.1781F, -1.5708F));
        trim.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(98, 152).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(-6.4F, -31.0F, 1.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(105, 152).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(-8.4F, -31.0F, 1.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-3.0F, -24.0F, -34.0F, 6.0F, 22.0F, 6.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -1.7802F, 12.375F, -1.1519F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(172, 74).addBox(24.0F, -33.4F, -2.4F, 16.0F, 4.8F, 4.8F, NSEDU)
            .texOffs(39, 159).addBox(4.0F, -32.0F, -3.17F, 18.0F, 2.0F, 0.24F, NEDU)
            .texOffs(495, 77).addBox(38.0F, -34.6F, -3.3F, 6.0F, 8.6F, 0.8F, CubeDeformation.NONE)
            .texOffs(76, 159).addBox(4.0F, -32.0F, 2.93F, 18.0F, 2.0F, 0.24F, SEDU)
            .texOffs(97, 84).addBox(38.0F, -34.6F, 2.5F, 6.0F, 8.6F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -1.7802F, 12.375F, 1.5708F, -1.1519F, -1.5708F));
        trim.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(433, 135).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(2.2F, -45.1119F, 38.4004F, 1.5708F, -1.1519F, -1.5708F));
        trim.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(443, 135).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(1.0F, -45.1119F, 38.4004F, 1.5708F, 1.1519F, 1.5708F));
        trim.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(453, 135).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(-1.0F, -45.1119F, 38.4004F, 1.5708F, -1.1519F, -1.5708F));
        trim.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(463, 135).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(-2.2F, -45.1119F, 38.4004F, 1.5708F, 1.1519F, 1.5708F));
        trim.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(486, 140).addBox(-5.7F, -1.9F, -0.787F, 11.4F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(0.0F, -21.3562F, 13.9495F, -1.1781F, 0.3491F, 1.5708F));
        trim.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(29, 144).addBox(-5.7F, -1.9F, -0.787F, 11.4F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(0.0F, -21.3562F, 13.9495F, -0.3927F, 0.3491F, 1.5708F));
        trim.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(55, 144).addBox(-5.7F, -1.9F, -0.787F, 11.4F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(0.0F, -21.3562F, 13.9495F, 0.3927F, 0.3491F, 1.5708F));
        trim.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(81, 144).addBox(-5.7F, -1.9F, -0.787F, 11.4F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(0.0F, -21.3562F, 13.9495F, 1.1781F, 0.3491F, 1.5708F));
        trim.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(107, 144).addBox(-5.7F, -1.9F, -0.787F, 11.4F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(0.0F, -21.3562F, 13.9495F, 1.9635F, 0.3491F, 1.5708F));
        trim.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(133, 144).addBox(-5.7F, -1.9F, -0.787F, 11.4F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(0.0F, -21.3562F, 13.9495F, 2.7489F, 0.3491F, 1.5708F));
        trim.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(159, 144).addBox(-5.7F, -1.9F, -0.787F, 11.4F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(0.0F, -21.3562F, 13.9495F, -2.7489F, 0.3491F, 1.5708F));
        trim.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(185, 144).addBox(-5.7F, -1.9F, -0.787F, 11.4F, 1.9F, 1.574F, D), PartPose.offsetAndRotation(0.0F, -21.3562F, 13.9495F, -1.9635F, 0.3491F, 1.5708F));
        trim.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(313, 151).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -16.0F, 12.0F, 1.2217F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(321, 151).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -26.7125F, 15.899F, -1.9199F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(247, 165).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -34.7939F, 18.8404F, -1.9199F, 0.0F, 0.0F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(348, 162).addBox(-2.2F, -31.2F, -55.0F, 4.4F, 1.2F, 1.4F, NSWED)
            .texOffs(162, 165).addBox(9.3F, -7.0F, -59.2F, 1.0F, 0.8F, 1.4F, NWEDU)
            .texOffs(172, 178).addBox(9.3F, -6.2F, -59.2F, 1.0F, 0.8F, 0.6F, NSWEU)
            .texOffs(172, 165).addBox(-10.3F, -7.0F, -59.2F, 1.0F, 0.8F, 1.4F, NWEDU)
            .texOffs(176, 178).addBox(-10.3F, -6.2F, -59.2F, 1.0F, 0.8F, 0.6F, NSWEU)
            .texOffs(280, 180).addBox(0.0F, -11.7F, -58.6F, 9.0F, 0.7F, 0.3F, NEDU)
            .texOffs(299, 180).addBox(-9.0F, -11.7F, -58.6F, 9.0F, 0.7F, 0.3F, NWDU)
            .texOffs(0, 170).addBox(-13.4F, -32.2F, -32.4F, 26.8F, 0.45F, 1.2F, NWEDU)
            .texOffs(0, 180).addBox(-14.8F, -32.0F, -27.5F, 29.6F, 0.4F, 0.22F, SD)
            .texOffs(127, 178).addBox(12.3F, -31.75F, -27.5F, 2.2F, 1.1F, 0.35F, SWD)
            .texOffs(133, 178).addBox(-14.5F, -31.75F, -27.5F, 2.2F, 1.1F, 0.35F, SED)
            .texOffs(139, 178).addBox(-4.7F, -31.75F, -27.5F, 2.2F, 1.1F, 0.35F, SWED)
            .texOffs(350, 177).addBox(-10.6F, -30.1F, -28.3F, 5.2F, 1.2F, 0.3F, SWE)
            .texOffs(222, 165).addBox(-4.0F, -30.0F, -22.4F, 1.2F, 1.4F, 1.2F, NSWED)
            .texOffs(227, 165).addBox(-14.6F, -24.5F, -23.6F, 0.5F, 0.5F, 1.6F, NSED)
            .texOffs(232, 165).addBox(14.1F, -24.5F, -23.6F, 0.5F, 0.5F, 1.6F, SWD)
            .texOffs(290, 165).addBox(17.65F, -22.6F, -3.0F, 0.75F, 1.6F, 0.8F, CubeDeformation.NONE)
            .texOffs(294, 165).addBox(17.65F, -22.6F, 8.2F, 0.75F, 1.6F, 0.8F, NWEU)
            .texOffs(298, 165).addBox(17.65F, -22.6F, 11.2F, 0.75F, 1.6F, 0.8F, NWEU)
            .texOffs(302, 165).addBox(17.65F, -22.6F, 28.2F, 0.75F, 1.6F, 0.8F, SWEU)
            .texOffs(306, 165).addBox(17.65F, -22.6F, 31.2F, 0.75F, 1.6F, 0.8F, SWEU)
            .texOffs(310, 165).addBox(17.65F, -22.6F, 38.4F, 0.75F, 1.6F, 0.8F, SWEDU)
            .texOffs(314, 165).addBox(-18.55F, -22.6F, -3.0F, 0.75F, 1.6F, 0.8F, CubeDeformation.NONE)
            .texOffs(318, 165).addBox(-18.55F, -22.6F, 8.2F, 0.75F, 1.6F, 0.8F, CubeDeformation.NONE)
            .texOffs(322, 165).addBox(-18.55F, -22.6F, 11.2F, 0.75F, 1.6F, 0.8F, CubeDeformation.NONE)
            .texOffs(326, 165).addBox(-18.55F, -22.6F, 28.2F, 0.75F, 1.6F, 0.8F, CubeDeformation.NONE)
            .texOffs(330, 165).addBox(-18.55F, -22.6F, 31.2F, 0.75F, 1.6F, 0.8F, CubeDeformation.NONE)
            .texOffs(334, 165).addBox(-18.55F, -22.6F, 38.4F, 0.75F, 1.6F, 0.8F, CubeDeformation.NONE)
            .texOffs(335, 155).addBox(1.2F, -26.4F, 40.4F, 0.8F, 2.6F, 0.8F, NS)
            .texOffs(339, 155).addBox(-2.0F, -26.4F, 40.4F, 0.8F, 2.6F, 0.8F, NS)
            .texOffs(246, 139).addBox(15.6533F, -21.4F, 41.3F, 1.4267F, 4.4F, 0.5F, SWEDU)
            .texOffs(266, 139).addBox(-17.08F, -21.4F, 41.3F, 1.4267F, 4.4F, 0.5F, SWEDU)
            .texOffs(322, 162).addBox(7.9F, -5.2F, 63.4F, 5.2F, 1.2F, 1.2F, CubeDeformation.NONE)
            .texOffs(335, 162).addBox(-13.1F, -5.2F, 63.4F, 5.2F, 1.2F, 1.2F, CubeDeformation.NONE)
            .texOffs(68, 176).addBox(9.6F, -3.4F, 30.85F, 8.2F, 1.4F, 0.25F, SWEDU)
            .texOffs(85, 176).addBox(-17.8F, -3.4F, 30.85F, 8.2F, 1.4F, 0.25F, SWEDU), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(319, 171).addBox(-6.863F, -0.42F, -0.3F, 13.7259F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.5166F, -38.4553F, -29.85F, -1.5708F, 0.2054F, 1.4963F));
        trim_detail.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(348, 171).addBox(-6.8629F, -0.42F, -0.3F, 13.7259F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.5166F, -38.4553F, -29.85F, -1.5708F, 0.2054F, 1.6453F));
        trim_detail.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(0, 172).addBox(-6.6304F, -0.42F, -0.3F, 13.2609F, 0.84F, 0.6F, SEDU), PartPose.offsetAndRotation(14.5091F, -38.5553F, -8.95F, -1.5708F, -0.0604F, 1.4963F));
        trim_detail.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(28, 172).addBox(-6.6305F, -0.42F, -0.3F, 13.2609F, 0.84F, 0.6F, NEDU), PartPose.offsetAndRotation(-14.5091F, -38.5553F, -8.95F, -1.5708F, -0.0604F, 1.6453F));
        trim_detail.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(259, 170).addBox(-6.8629F, -0.24F, -0.5F, 13.7259F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(13.9149F, -38.5F, -30.2F, -1.5708F, 0.2054F, 1.4963F));
        trim_detail.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(289, 171).addBox(-6.863F, -0.24F, -0.5F, 13.7259F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-13.9149F, -38.5F, -30.2F, -1.5708F, 0.2054F, 1.6453F));
        trim_detail.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(435, 171).addBox(-6.6305F, -0.24F, -0.5F, 13.2609F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(13.9075F, -38.6F, -8.6F, -1.5708F, -0.0604F, 1.4963F));
        trim_detail.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(464, 171).addBox(-6.6304F, -0.24F, -0.5F, 13.2609F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-13.9075F, -38.6F, -8.6F, -1.5708F, -0.0604F, 1.6453F));
        trim_detail.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(464, 179).addBox(-10.3F, -0.25F, -0.25F, 20.6F, 0.5F, 0.5F, SWEDU), PartPose.offsetAndRotation(15.6475F, -32.7074F, -19.7F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(116, 180).addBox(-10.3F, -0.25F, -0.25F, 20.6F, 0.5F, 0.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(-15.6475F, -32.7074F, -19.7F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(103, 170).addBox(-9.7F, -0.3F, -0.3F, 19.4F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.8293F, -45.0149F, -18.9F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(143, 170).addBox(-9.7F, -0.3F, -0.3F, 19.4F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.8293F, -45.0149F, -18.9F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(505, 30).addBox(-0.4F, -13.2F, -0.3F, 0.8F, 12.6F, 0.6F, NSWED), PartPose.offsetAndRotation(0.0F, -31.8F, -31.6F, 0.2059F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(352, 180).addBox(-2.0785F, -0.22F, -0.22F, 4.1569F, 0.44F, 0.44F, NSEDU), PartPose.offsetAndRotation(17.0F, -25.4F, -46.0F, -1.5708F, -0.1937F, 1.7682F));
        trim_detail.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(183, 170).addBox(-9.0022F, -0.3F, -0.3F, 18.0044F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(16.7F, -28.0F, -30.2F, -1.5708F, 0.0222F, 1.5708F));
        trim_detail.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(222, 172).addBox(-6.0F, -0.3F, -0.3F, 12.0F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(16.6F, -24.0F, -10.4F, -1.5708F, 0.0F, 1.5708F));
    }

    private static void trim3(PartDefinition root) {
        PartDefinition trim_detail = root.getChild("trim").getChild("detail");
        trim_detail.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(505, 104).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, 0.5236F));
        trim_detail.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(508, 104).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(505, 111).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, 2.618F));
        trim_detail.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(508, 111).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, -2.618F));
        trim_detail.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(23, 112).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(26, 112).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, -0.5236F));
        trim_detail.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(362, 180).addBox(-2.0785F, -0.22F, -0.22F, 4.1569F, 0.44F, 0.44F, NSEDU), PartPose.offsetAndRotation(-17.0F, -25.4F, -46.0F, -1.5708F, -0.1937F, 1.3734F));
        trim_detail.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(221, 170).addBox(-9.0022F, -0.3F, -0.3F, 18.0044F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-16.7F, -28.0F, -30.2F, -1.5708F, 0.0222F, 1.5708F));
        trim_detail.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(248, 172).addBox(-6.0F, -0.3F, -0.3F, 12.0F, 0.6F, 0.6F, SWEDU), PartPose.offsetAndRotation(-16.6F, -24.0F, -10.4F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(223, 117).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(-5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, 0.5236F));
        trim_detail.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(226, 117).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(-5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(229, 117).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(-5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, 2.618F));
        trim_detail.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(232, 117).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(-5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, -2.618F));
        trim_detail.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(235, 117).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(-5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(238, 117).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(-5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, -0.5236F));
        trim_detail.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(157, 178).addBox(-15.8F, -29.15F, -15.87F, 2.2F, 1.1F, 0.08F, N)
            .texOffs(372, 180).addBox(-16.0F, -29.05F, -16.4F, 2.8F, 0.5F, 0.45F, NWEDU)
            .texOffs(162, 178).addBox(-15.8F, -29.15F, 15.83F, 2.2F, 1.1F, 0.08F, SU)
            .texOffs(379, 180).addBox(-16.0F, -29.05F, 15.95F, 2.8F, 0.5F, 0.45F, SWEDU)
            .texOffs(480, 162).addBox(1.6F, -25.4F, -18.4F, 2.8F, 1.2F, 0.9F, CubeDeformation.NONE)
            .texOffs(488, 162).addBox(18.7F, -25.4F, -18.4F, 2.8F, 1.2F, 0.9F, CubeDeformation.NONE)
            .texOffs(496, 162).addBox(33.8F, -25.4F, -18.4F, 2.8F, 1.2F, 0.9F, CubeDeformation.NONE)
            .texOffs(504, 162).addBox(1.6F, -25.4F, 17.8F, 2.8F, 1.2F, 0.9F, CubeDeformation.NONE)
            .texOffs(0, 165).addBox(18.7F, -25.4F, 17.8F, 2.8F, 1.2F, 0.9F, CubeDeformation.NONE)
            .texOffs(8, 165).addBox(33.8F, -25.4F, 17.8F, 2.8F, 1.2F, 0.9F, CubeDeformation.NONE)
            .texOffs(276, 177).addBox(-4.0F, -10.5F, 18.0F, 7.25F, 0.9F, 0.17F, NSWDU)
            .texOffs(134, 176).addBox(3.25F, -10.5F, 18.0F, 7.35F, 0.9F, 0.17F, NSEDU)
            .texOffs(291, 177).addBox(-4.0F, -10.5F, -18.17F, 7.25F, 0.9F, 0.17F, NSWU)
            .texOffs(150, 176).addBox(3.25F, -10.5F, -18.17F, 7.35F, 0.9F, 0.17F, NSEDU)
            .texOffs(230, 174).addBox(29.6F, -10.5F, 18.0F, 10.4F, 0.9F, 0.17F, CubeDeformation.NONE)
            .texOffs(252, 174).addBox(29.6F, -10.5F, -18.17F, 10.4F, 0.9F, 0.17F, CubeDeformation.NONE)
            .texOffs(145, 178).addBox(40.6F, -24.2F, -2.0F, 2.0F, 0.8F, 0.8F, NSEDU)
            .texOffs(151, 178).addBox(40.6F, -24.2F, 1.2F, 2.0F, 0.8F, 0.8F, NSEDU)
            .texOffs(166, 176).addBox(30.0F, -16.8F, -8.6F, 7.0F, 0.8F, 0.7F, NSWD)
            .texOffs(214, 176).addBox(31.0F, -16.8F, -5.6F, 7.0F, 0.8F, 0.7F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(361, 177).addBox(-1.8248F, -0.3F, -0.3F, 3.6497F, 0.6F, 0.6F, NSDU), PartPose.offsetAndRotation(17.6F, -30.54F, -27.9F, -3.1416F, -0.1651F, 3.1416F));
        trim_detail.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(370, 177).addBox(-1.8248F, -0.3F, -0.3F, 3.6497F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(17.6F, -37.8F, -27.9F, -3.1416F, -0.1651F, 3.1416F));
        trim_detail.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(379, 177).addBox(-1.8248F, -0.3F, -0.3F, 3.6497F, 0.6F, 0.6F, NSDU), PartPose.offsetAndRotation(-17.6F, -30.54F, -27.9F, 0.0F, -0.1651F, 0.0F));
        trim_detail.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(388, 177).addBox(-1.8248F, -0.3F, -0.3F, 3.6497F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(-17.6F, -37.8F, -27.9F, 0.0F, -0.1651F, 0.0F));
        trim_detail.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(182, 165).addBox(-11.4F, 18.0F, -47.8F, 1.4F, 2.0F, 1.0F, WEDU)
            .texOffs(187, 165).addBox(10.0F, 18.0F, -47.8F, 1.4F, 2.0F, 1.0F, WEDU)
            .texOffs(497, 104).addBox(-14.6F, 17.2F, -22.8F, 1.2F, 6.6F, 0.8F, NEU)
            .texOffs(501, 104).addBox(13.4F, 17.2F, -22.8F, 1.2F, 6.6F, 0.8F, NW), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(256, 180).addBox(-5.8138F, -0.18F, -0.18F, 11.6276F, 0.36F, 0.36F, NSWDU), PartPose.offsetAndRotation(-13.4F, -52.2F, -11.0F, -1.5708F, 0.0689F, 1.5708F));
        trim_detail.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(318, 180).addBox(-4.3186F, -0.18F, -0.18F, 8.6371F, 0.36F, 0.36F, NSWDU), PartPose.offsetAndRotation(13.4F, -50.7F, -11.0F, -1.5708F, 0.0928F, 1.5708F));
        trim_detail.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(338, 165).addBox(-19.0F, -1.0F, -0.4142F, 38.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-16.6F, -32.0F, -5.8F, -1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(416, 165).addBox(-19.0F, -1.0F, -0.4142F, 38.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-16.6F, -32.0F, -5.8F, -0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(338, 167).addBox(-19.0F, -1.0F, -0.4142F, 38.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-16.6F, -32.0F, -5.8F, 0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(416, 167).addBox(-19.0F, -1.0F, -0.4142F, 38.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-16.6F, -32.0F, -5.8F, 1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(0, 168).addBox(-19.0F, -1.0F, -0.4142F, 38.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-16.6F, -32.0F, -5.8F, 1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(78, 168).addBox(-19.0F, -1.0F, -0.4142F, 38.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-16.6F, -32.0F, -5.8F, 2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r394", CubeListBuilder.create()
            .texOffs(156, 168).addBox(-19.0F, -1.0F, -0.4142F, 38.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-16.6F, -32.0F, -5.8F, -2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r395", CubeListBuilder.create()
            .texOffs(234, 168).addBox(-19.0F, -1.0F, -0.4142F, 38.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-16.6F, -32.0F, -5.8F, -1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r396", CubeListBuilder.create()
            .texOffs(44, 165).addBox(-1.1F, -1.1F, -0.4556F, 2.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-16.6F, -51.8733F, -5.5823F, -1.1781F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r397", CubeListBuilder.create()
            .texOffs(51, 165).addBox(-1.1F, -1.1F, -0.4556F, 2.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-16.6F, -51.8733F, -5.5823F, -0.3927F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r398", CubeListBuilder.create()
            .texOffs(58, 165).addBox(-1.1F, -1.1F, -0.4556F, 2.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-16.6F, -51.8733F, -5.5823F, 0.3927F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r399", CubeListBuilder.create()
            .texOffs(65, 165).addBox(-1.1F, -1.1F, -0.4556F, 2.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-16.6F, -51.8733F, -5.5823F, 1.1781F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r400", CubeListBuilder.create()
            .texOffs(72, 165).addBox(-1.1F, -1.1F, -0.4556F, 2.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-16.6F, -51.8733F, -5.5823F, 1.9635F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r401", CubeListBuilder.create()
            .texOffs(79, 165).addBox(-1.1F, -1.1F, -0.4556F, 2.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-16.6F, -51.8733F, -5.5823F, 2.7489F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r402", CubeListBuilder.create()
            .texOffs(86, 165).addBox(-1.1F, -1.1F, -0.4556F, 2.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-16.6F, -51.8733F, -5.5823F, -2.7489F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r403", CubeListBuilder.create()
            .texOffs(93, 165).addBox(-1.1F, -1.1F, -0.4556F, 2.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-16.6F, -51.8733F, -5.5823F, -1.9635F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r404", CubeListBuilder.create()
            .texOffs(167, 178).addBox(-17.2F, -53.08F, -6.4F, 1.2F, 0.28F, 1.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -0.1118F, -12.5103F, -0.2443F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r405", CubeListBuilder.create()
            .texOffs(0, 156).addBox(-44.0F, -0.55F, -0.55F, 88.0F, 1.1F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -9.0F, 2.0F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r406", CubeListBuilder.create()
            .texOffs(180, 178).addBox(-0.3728F, -0.9F, -0.4F, 0.7456F, 0.9F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -13.8F, -7.4F, -1.5708F, 0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r407", CubeListBuilder.create()
            .texOffs(184, 178).addBox(-0.3728F, -0.9F, -0.4F, 0.7456F, 0.9F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -13.8F, -7.4F, -1.5708F, 1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r408", CubeListBuilder.create()
            .texOffs(188, 178).addBox(-0.3728F, -0.9F, -0.4F, 0.7456F, 0.9F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -13.8F, -7.4F, 1.5708F, 1.1781F, 3.1416F));
        trim_detail.addOrReplaceChild("r409", CubeListBuilder.create()
            .texOffs(192, 178).addBox(-0.3728F, -0.9F, -0.4F, 0.7456F, 0.9F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -13.8F, -7.4F, 1.5708F, 0.3927F, 3.1416F));
        trim_detail.addOrReplaceChild("r410", CubeListBuilder.create()
            .texOffs(196, 178).addBox(-0.3728F, -0.9F, -0.4F, 0.7456F, 0.9F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -13.8F, -7.4F, 1.5708F, -0.3927F, -3.1416F));
        trim_detail.addOrReplaceChild("r411", CubeListBuilder.create()
            .texOffs(200, 178).addBox(-0.3728F, -0.9F, -0.4F, 0.7456F, 0.9F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -13.8F, -7.4F, 1.5708F, -1.1781F, -3.1416F));
        trim_detail.addOrReplaceChild("r412", CubeListBuilder.create()
            .texOffs(204, 178).addBox(-0.3728F, -0.9F, -0.4F, 0.7456F, 0.9F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -13.8F, -7.4F, -1.5708F, -1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r413", CubeListBuilder.create()
            .texOffs(208, 178).addBox(-0.3728F, -0.9F, -0.4F, 0.7456F, 0.9F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -13.8F, -7.4F, -1.5708F, -0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r414", CubeListBuilder.create()
            .texOffs(96, 178).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, 0.4174F, -0.131F, 0.2864F));
        trim_detail.addOrReplaceChild("r415", CubeListBuilder.create()
            .texOffs(96, 178).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, 0.2675F, -0.3489F, 0.8951F));
        trim_detail.addOrReplaceChild("r416", CubeListBuilder.create()
            .texOffs(96, 178).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r417", CubeListBuilder.create()
            .texOffs(96, 178).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, -0.2675F, -0.3489F, 2.2465F));
        trim_detail.addOrReplaceChild("r418", CubeListBuilder.create()
            .texOffs(96, 178).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, SU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, -0.4174F, -0.131F, 2.8552F));
        trim_detail.addOrReplaceChild("r419", CubeListBuilder.create()
            .texOffs(96, 178).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, -0.4174F, 0.131F, -2.8552F));
        trim_detail.addOrReplaceChild("r420", CubeListBuilder.create()
            .texOffs(96, 178).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, -0.2675F, 0.3489F, -2.2465F));
        trim_detail.addOrReplaceChild("r421", CubeListBuilder.create()
            .texOffs(96, 178).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r422", CubeListBuilder.create()
            .texOffs(96, 178).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, 0.2675F, 0.3489F, -0.8951F));
        trim_detail.addOrReplaceChild("r423", CubeListBuilder.create()
            .texOffs(96, 178).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, 0.4174F, 0.131F, -0.2864F));
        trim_detail.addOrReplaceChild("r424", CubeListBuilder.create()
            .texOffs(509, 152).addBox(7.65F, -34.1F, -24.12F, 0.7F, 3.1F, 0.24F, NSW), PartPose.offsetAndRotation(-22.6F, -47.9933F, -5.6296F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r425", CubeListBuilder.create()
            .texOffs(509, 152).addBox(7.65F, -34.1F, -24.12F, 0.7F, 3.1F, 0.24F, NSE), PartPose.offsetAndRotation(38.6F, -33.4924F, 1.1323F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r426", CubeListBuilder.create()
            .texOffs(509, 152).addBox(7.65F, -34.1F, -24.12F, 0.7F, 3.1F, 0.24F, SWE), PartPose.offsetAndRotation(16.0F, -68.4759F, -15.1807F, -0.4363F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r427", CubeListBuilder.create()
            .texOffs(502, 175).addBox(-28.0F, -31.1F, -8.5F, 3.7F, 1.0F, 1.0F, NSD), PartPose.offsetAndRotation(0.0F, -13.0098F, 10.6835F, 1.5708F, -1.1345F, -1.5708F));
        trim_detail.addOrReplaceChild("r428", CubeListBuilder.create()
            .texOffs(507, 179).addBox(8.4F, -30.75F, -25.6F, 2.0F, 0.25F, 0.3F, SED)
            .texOffs(386, 180).addBox(5.6F, -30.75F, -25.6F, 2.0F, 0.25F, 0.3F, SWD), PartPose.offsetAndRotation(0.0F, -13.0098F, 10.6835F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r429", CubeListBuilder.create()
            .texOffs(229, 178).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(9.6F, -18.4F, -29.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r430", CubeListBuilder.create()
            .texOffs(232, 178).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWD), PartPose.offsetAndRotation(8.0F, -18.4F, -29.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r431", CubeListBuilder.create()
            .texOffs(235, 178).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(6.4F, -18.4F, -29.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r432", CubeListBuilder.create()
            .texOffs(336, 180).addBox(-3.6069F, -0.25F, -0.25F, 7.2139F, 0.5F, 0.5F, NSDU), PartPose.offsetAndRotation(-3.0F, -25.9F, -23.6F, 1.3178F, 0.5225F, 1.4425F));
        trim_detail.addOrReplaceChild("r433", CubeListBuilder.create()
            .texOffs(246, 176).addBox(5.0F, -37.7F, -15.5F, 6.0F, 0.7F, 1.1F, NSWED)
            .texOffs(240, 178).addBox(8.9F, -39.0F, -15.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(242, 178).addBox(6.7F, -39.0F, -15.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(46, 77).addBox(11.7F, -37.5F, -14.3F, 0.8F, 9.5F, 0.15F, NSWED)
            .texOffs(261, 177).addBox(-11.0F, -37.7F, -15.5F, 6.0F, 0.7F, 1.1F, NSWED)
            .texOffs(244, 178).addBox(-7.1F, -39.0F, -15.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(246, 178).addBox(-9.3F, -39.0F, -15.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(509, 77).addBox(-12.5F, -37.5F, -14.3F, 0.8F, 9.5F, 0.15F, NSWED), PartPose.offsetAndRotation(0.0F, 2.6052F, -5.6131F, -0.2094F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r434", CubeListBuilder.create()
            .texOffs(413, 177).addBox(-1.2507F, -9.5F, -0.5F, 2.5014F, 0.75F, 1.0F, NSWDU), PartPose.offsetAndRotation(17.9F, -7.0F, 20.0F, 1.5708F, -0.1309F, -1.5708F));
        trim_detail.addOrReplaceChild("r435", CubeListBuilder.create()
            .texOffs(421, 177).addBox(-1.2507F, -9.5F, -0.5F, 2.5014F, 0.75F, 1.0F, NSDU), PartPose.offsetAndRotation(17.9F, -7.0F, 20.0F, 1.5708F, -0.3927F, -1.5708F));
        trim_detail.addOrReplaceChild("r436", CubeListBuilder.create()
            .texOffs(429, 177).addBox(-1.2507F, -9.5F, -0.5F, 2.5014F, 0.75F, 1.0F, NSDU), PartPose.offsetAndRotation(17.9F, -7.0F, 20.0F, 1.5708F, -0.6545F, -1.5708F));
        trim_detail.addOrReplaceChild("r437", CubeListBuilder.create()
            .texOffs(437, 177).addBox(-1.2507F, -9.5F, -0.5F, 2.5014F, 0.75F, 1.0F, NSDU), PartPose.offsetAndRotation(17.9F, -7.0F, 20.0F, 1.5708F, -0.9163F, -1.5708F));
        trim_detail.addOrReplaceChild("r438", CubeListBuilder.create()
            .texOffs(445, 177).addBox(-1.2507F, -9.5F, -0.5F, 2.5014F, 0.75F, 1.0F, NSDU), PartPose.offsetAndRotation(17.9F, -7.0F, 20.0F, 1.5708F, -1.1781F, -1.5708F));
        trim_detail.addOrReplaceChild("r439", CubeListBuilder.create()
            .texOffs(453, 177).addBox(-1.2507F, -9.5F, -0.5F, 2.5014F, 0.75F, 1.0F, NSDU), PartPose.offsetAndRotation(17.9F, -7.0F, 20.0F, 1.5708F, -1.4399F, -1.5708F));
        trim_detail.addOrReplaceChild("r440", CubeListBuilder.create()
            .texOffs(461, 177).addBox(-1.2507F, -9.5F, -0.5F, 2.5014F, 0.75F, 1.0F, NSDU), PartPose.offsetAndRotation(17.9F, -7.0F, 20.0F, -1.5708F, -1.4399F, 1.5708F));
        trim_detail.addOrReplaceChild("r441", CubeListBuilder.create()
            .texOffs(469, 177).addBox(-1.2507F, -9.5F, -0.5F, 2.5014F, 0.75F, 1.0F, NSDU), PartPose.offsetAndRotation(17.9F, -7.0F, 20.0F, -1.5708F, -1.1781F, 1.5708F));
        trim_detail.addOrReplaceChild("r442", CubeListBuilder.create()
            .texOffs(477, 177).addBox(-1.2507F, -9.5F, -0.5F, 2.5014F, 0.75F, 1.0F, NSDU), PartPose.offsetAndRotation(17.9F, -7.0F, 20.0F, -1.5708F, -0.9163F, 1.5708F));
        trim_detail.addOrReplaceChild("r443", CubeListBuilder.create()
            .texOffs(485, 177).addBox(-1.2507F, -9.5F, -0.5F, 2.5014F, 0.75F, 1.0F, NSDU), PartPose.offsetAndRotation(17.9F, -7.0F, 20.0F, -1.5708F, -0.6545F, 1.5708F));
        trim_detail.addOrReplaceChild("r444", CubeListBuilder.create()
            .texOffs(493, 177).addBox(-1.2507F, -9.5F, -0.5F, 2.5014F, 0.75F, 1.0F, NSDU), PartPose.offsetAndRotation(17.9F, -7.0F, 20.0F, -1.5708F, -0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r445", CubeListBuilder.create()
            .texOffs(501, 177).addBox(-1.2507F, -9.5F, -0.5F, 2.5014F, 0.75F, 1.0F, NSEDU), PartPose.offsetAndRotation(17.9F, -7.0F, 20.0F, -1.5708F, -0.1309F, 1.5708F));
        trim_detail.addOrReplaceChild("r446", CubeListBuilder.create()
            .texOffs(0, 178).addBox(-1.2507F, -9.5F, -0.5F, 2.5014F, 0.75F, 1.0F, NSWDU), PartPose.offsetAndRotation(-17.9F, -7.0F, 20.0F, 1.5708F, -0.1309F, -1.5708F));
        trim_detail.addOrReplaceChild("r447", CubeListBuilder.create()
            .texOffs(8, 178).addBox(-1.2507F, -9.5F, -0.5F, 2.5014F, 0.75F, 1.0F, NSDU), PartPose.offsetAndRotation(-17.9F, -7.0F, 20.0F, 1.5708F, -0.3927F, -1.5708F));
        trim_detail.addOrReplaceChild("r448", CubeListBuilder.create()
            .texOffs(16, 178).addBox(-1.2507F, -9.5F, -0.5F, 2.5014F, 0.75F, 1.0F, NSDU), PartPose.offsetAndRotation(-17.9F, -7.0F, 20.0F, 1.5708F, -0.6545F, -1.5708F));
        trim_detail.addOrReplaceChild("r449", CubeListBuilder.create()
            .texOffs(24, 178).addBox(-1.2507F, -9.5F, -0.5F, 2.5014F, 0.75F, 1.0F, NSDU), PartPose.offsetAndRotation(-17.9F, -7.0F, 20.0F, 1.5708F, -0.9163F, -1.5708F));
        trim_detail.addOrReplaceChild("r450", CubeListBuilder.create()
            .texOffs(32, 178).addBox(-1.2507F, -9.5F, -0.5F, 2.5014F, 0.75F, 1.0F, NSDU), PartPose.offsetAndRotation(-17.9F, -7.0F, 20.0F, 1.5708F, -1.1781F, -1.5708F));
        trim_detail.addOrReplaceChild("r451", CubeListBuilder.create()
            .texOffs(40, 178).addBox(-1.2507F, -9.5F, -0.5F, 2.5014F, 0.75F, 1.0F, NSDU), PartPose.offsetAndRotation(-17.9F, -7.0F, 20.0F, 1.5708F, -1.4399F, -1.5708F));
        trim_detail.addOrReplaceChild("r452", CubeListBuilder.create()
            .texOffs(48, 178).addBox(-1.2507F, -9.5F, -0.5F, 2.5014F, 0.75F, 1.0F, NSDU), PartPose.offsetAndRotation(-17.9F, -7.0F, 20.0F, -1.5708F, -1.4399F, 1.5708F));
        trim_detail.addOrReplaceChild("r453", CubeListBuilder.create()
            .texOffs(56, 178).addBox(-1.2507F, -9.5F, -0.5F, 2.5014F, 0.75F, 1.0F, NSDU), PartPose.offsetAndRotation(-17.9F, -7.0F, 20.0F, -1.5708F, -1.1781F, 1.5708F));
        trim_detail.addOrReplaceChild("r454", CubeListBuilder.create()
            .texOffs(64, 178).addBox(-1.2507F, -9.5F, -0.5F, 2.5014F, 0.75F, 1.0F, NSDU), PartPose.offsetAndRotation(-17.9F, -7.0F, 20.0F, -1.5708F, -0.9163F, 1.5708F));
        trim_detail.addOrReplaceChild("r455", CubeListBuilder.create()
            .texOffs(72, 178).addBox(-1.2507F, -9.5F, -0.5F, 2.5014F, 0.75F, 1.0F, NSDU), PartPose.offsetAndRotation(-17.9F, -7.0F, 20.0F, -1.5708F, -0.6545F, 1.5708F));
        trim_detail.addOrReplaceChild("r456", CubeListBuilder.create()
            .texOffs(80, 178).addBox(-1.2507F, -9.5F, -0.5F, 2.5014F, 0.75F, 1.0F, NSDU), PartPose.offsetAndRotation(-17.9F, -7.0F, 20.0F, -1.5708F, -0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r457", CubeListBuilder.create()
            .texOffs(88, 178).addBox(-1.2507F, -9.5F, -0.5F, 2.5014F, 0.75F, 1.0F, NSEDU), PartPose.offsetAndRotation(-17.9F, -7.0F, 20.0F, -1.5708F, -0.1309F, 1.5708F));
        trim_detail.addOrReplaceChild("r458", CubeListBuilder.create()
            .texOffs(112, 152).addBox(-0.7148F, -2.2F, -0.6F, 1.4296F, 2.2F, 1.2F, D), PartPose.offsetAndRotation(1.6F, -45.1119F, 38.4004F, 1.5708F, -1.4661F, -1.5708F));
        trim_detail.addOrReplaceChild("r459", CubeListBuilder.create()
            .texOffs(118, 152).addBox(-0.7148F, -2.2F, -0.6F, 1.4296F, 2.2F, 1.2F, D), PartPose.offsetAndRotation(1.6F, -45.1119F, 38.4004F, -1.5708F, -1.0472F, 1.5708F));
        trim_detail.addOrReplaceChild("r460", CubeListBuilder.create()
            .texOffs(124, 152).addBox(-0.7148F, -2.2F, -0.6F, 1.4296F, 2.2F, 1.2F, D), PartPose.offsetAndRotation(1.6F, -45.1119F, 38.4004F, -1.5708F, -0.4189F, 1.5708F));
        trim_detail.addOrReplaceChild("r461", CubeListBuilder.create()
            .texOffs(130, 152).addBox(-0.7148F, -2.2F, -0.6F, 1.4296F, 2.2F, 1.2F, D), PartPose.offsetAndRotation(1.6F, -45.1119F, 38.4004F, -1.5708F, 0.2094F, 1.5708F));
        trim_detail.addOrReplaceChild("r462", CubeListBuilder.create()
            .texOffs(136, 152).addBox(-0.7148F, -2.2F, -0.6F, 1.4296F, 2.2F, 1.2F, D), PartPose.offsetAndRotation(1.6F, -45.1119F, 38.4004F, -1.5708F, 0.8378F, 1.5708F));
        trim_detail.addOrReplaceChild("r463", CubeListBuilder.create()
            .texOffs(142, 152).addBox(-0.7148F, -2.2F, -0.6F, 1.4296F, 2.2F, 1.2F, D), PartPose.offsetAndRotation(1.6F, -45.1119F, 38.4004F, -1.5708F, 1.4661F, 1.5708F));
        trim_detail.addOrReplaceChild("r464", CubeListBuilder.create()
            .texOffs(148, 152).addBox(-0.7148F, -2.2F, -0.6F, 1.4296F, 2.2F, 1.2F, D), PartPose.offsetAndRotation(1.6F, -45.1119F, 38.4004F, 1.5708F, 1.0472F, -1.5708F));
        trim_detail.addOrReplaceChild("r465", CubeListBuilder.create()
            .texOffs(154, 152).addBox(-0.7148F, -2.2F, -0.6F, 1.4296F, 2.2F, 1.2F, D), PartPose.offsetAndRotation(1.6F, -45.1119F, 38.4004F, 1.5708F, 0.4189F, -1.5708F));
        trim_detail.addOrReplaceChild("r466", CubeListBuilder.create()
            .texOffs(166, 152).addBox(-0.7148F, -2.2F, -0.6F, 1.4296F, 2.2F, 1.2F, D), PartPose.offsetAndRotation(1.6F, -45.1119F, 38.4004F, 1.5708F, -0.8378F, -1.5708F));
        trim_detail.addOrReplaceChild("r467", CubeListBuilder.create()
            .texOffs(250, 179).addBox(-18.7867F, -0.16F, -0.16F, 37.5734F, 0.32F, 0.32F, NSWDU), PartPose.offsetAndRotation(1.5F, -41.3428F, 19.6088F, 1.5862F, 1.2478F, 1.5876F));
        trim_detail.addOrReplaceChild("r468", CubeListBuilder.create()
            .texOffs(172, 152).addBox(-0.7148F, -2.2F, -0.6F, 1.4296F, 2.2F, 1.2F, D), PartPose.offsetAndRotation(-1.6F, -45.1119F, 38.4004F, 1.5708F, -1.4661F, -1.5708F));
        trim_detail.addOrReplaceChild("r469", CubeListBuilder.create()
            .texOffs(178, 152).addBox(-0.7148F, -2.2F, -0.6F, 1.4296F, 2.2F, 1.2F, D), PartPose.offsetAndRotation(-1.6F, -45.1119F, 38.4004F, -1.5708F, -1.0472F, 1.5708F));
        trim_detail.addOrReplaceChild("r470", CubeListBuilder.create()
            .texOffs(184, 152).addBox(-0.7148F, -2.2F, -0.6F, 1.4296F, 2.2F, 1.2F, D), PartPose.offsetAndRotation(-1.6F, -45.1119F, 38.4004F, -1.5708F, -0.4189F, 1.5708F));
        trim_detail.addOrReplaceChild("r471", CubeListBuilder.create()
            .texOffs(190, 152).addBox(-0.7148F, -2.2F, -0.6F, 1.4296F, 2.2F, 1.2F, D), PartPose.offsetAndRotation(-1.6F, -45.1119F, 38.4004F, -1.5708F, 0.2094F, 1.5708F));
        trim_detail.addOrReplaceChild("r472", CubeListBuilder.create()
            .texOffs(196, 152).addBox(-0.7148F, -2.2F, -0.6F, 1.4296F, 2.2F, 1.2F, D), PartPose.offsetAndRotation(-1.6F, -45.1119F, 38.4004F, -1.5708F, 0.8378F, 1.5708F));
        trim_detail.addOrReplaceChild("r473", CubeListBuilder.create()
            .texOffs(202, 152).addBox(-0.7148F, -2.2F, -0.6F, 1.4296F, 2.2F, 1.2F, D), PartPose.offsetAndRotation(-1.6F, -45.1119F, 38.4004F, -1.5708F, 1.4661F, 1.5708F));
        trim_detail.addOrReplaceChild("r474", CubeListBuilder.create()
            .texOffs(208, 152).addBox(-0.7148F, -2.2F, -0.6F, 1.4296F, 2.2F, 1.2F, D), PartPose.offsetAndRotation(-1.6F, -45.1119F, 38.4004F, 1.5708F, 1.0472F, -1.5708F));
        trim_detail.addOrReplaceChild("r475", CubeListBuilder.create()
            .texOffs(214, 152).addBox(-0.7148F, -2.2F, -0.6F, 1.4296F, 2.2F, 1.2F, D), PartPose.offsetAndRotation(-1.6F, -45.1119F, 38.4004F, 1.5708F, 0.4189F, -1.5708F));
        trim_detail.addOrReplaceChild("r476", CubeListBuilder.create()
            .texOffs(226, 152).addBox(-0.7148F, -2.2F, -0.6F, 1.4296F, 2.2F, 1.2F, D), PartPose.offsetAndRotation(-1.6F, -45.1119F, 38.4004F, 1.5708F, -0.8378F, -1.5708F));
        trim_detail.addOrReplaceChild("r477", CubeListBuilder.create()
            .texOffs(326, 179).addBox(-18.7867F, -0.16F, -0.16F, 37.5734F, 0.32F, 0.32F, NSWDU), PartPose.offsetAndRotation(-1.5F, -41.3428F, 19.6088F, 1.5554F, 1.2478F, 1.554F));
        trim_detail.addOrReplaceChild("r478", CubeListBuilder.create()
            .texOffs(314, 175).addBox(-4.3F, -1.0F, -0.4142F, 8.6F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(0.0F, -30.7532F, 17.3697F, -1.1781F, 0.3491F, 1.5708F));
        trim_detail.addOrReplaceChild("r479", CubeListBuilder.create()
            .texOffs(333, 175).addBox(-4.3F, -1.0F, -0.4142F, 8.6F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(0.0F, -30.7532F, 17.3697F, -0.3927F, 0.3491F, 1.5708F));
        trim_detail.addOrReplaceChild("r480", CubeListBuilder.create()
            .texOffs(352, 175).addBox(-4.3F, -1.0F, -0.4142F, 8.6F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(0.0F, -30.7532F, 17.3697F, 0.3927F, 0.3491F, 1.5708F));
        trim_detail.addOrReplaceChild("r481", CubeListBuilder.create()
            .texOffs(371, 175).addBox(-4.3F, -1.0F, -0.4142F, 8.6F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(0.0F, -30.7532F, 17.3697F, 1.1781F, 0.3491F, 1.5708F));
        trim_detail.addOrReplaceChild("r482", CubeListBuilder.create()
            .texOffs(390, 175).addBox(-4.3F, -1.0F, -0.4142F, 8.6F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(0.0F, -30.7532F, 17.3697F, 1.9635F, 0.3491F, 1.5708F));
        trim_detail.addOrReplaceChild("r483", CubeListBuilder.create()
            .texOffs(409, 175).addBox(-4.3F, -1.0F, -0.4142F, 8.6F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(0.0F, -30.7532F, 17.3697F, 2.7489F, 0.3491F, 1.5708F));
        trim_detail.addOrReplaceChild("r484", CubeListBuilder.create()
            .texOffs(428, 175).addBox(-4.3F, -1.0F, -0.4142F, 8.6F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(0.0F, -30.7532F, 17.3697F, -2.7489F, 0.3491F, 1.5708F));
        trim_detail.addOrReplaceChild("r485", CubeListBuilder.create()
            .texOffs(447, 175).addBox(-4.3F, -1.0F, -0.4142F, 8.6F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(0.0F, -30.7532F, 17.3697F, -1.9635F, 0.3491F, 1.5708F));
        trim_detail.addOrReplaceChild("r486", CubeListBuilder.create()
            .texOffs(198, 180).addBox(-7.0F, -0.16F, -0.16F, 14.0F, 0.32F, 0.32F, NSEDU), PartPose.offsetAndRotation(1.6F, -36.6F, 40.8F, -1.5708F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r487", CubeListBuilder.create()
            .texOffs(227, 180).addBox(-7.0F, -0.16F, -0.16F, 14.0F, 0.32F, 0.32F, NSEDU), PartPose.offsetAndRotation(-1.6F, -36.6F, 40.8F, -1.5708F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r488", CubeListBuilder.create()
            .texOffs(182, 176).addBox(-3.5F, -0.4F, -0.35F, 7.0F, 0.8F, 0.7F, NSWED), PartPose.offsetAndRotation(7.25F, -16.4F, 34.5F, -3.1416F, -1.4312F, 3.1416F));
        trim_detail.addOrReplaceChild("r489", CubeListBuilder.create()
            .texOffs(198, 176).addBox(-3.5F, -0.4F, -0.35F, 7.0F, 0.8F, 0.7F, NSWD), PartPose.offsetAndRotation(6.25F, -16.4F, 33.5F, -3.1416F, -1.2915F, 3.1416F));
        trim_detail.addOrReplaceChild("r490", CubeListBuilder.create()
            .texOffs(230, 176).addBox(-3.5F, -0.4F, -0.35F, 7.0F, 0.8F, 0.7F, NSWED), PartPose.offsetAndRotation(4.25F, -16.4F, 33.5F, -3.1416F, -1.4312F, 3.1416F));
        trim_detail.addOrReplaceChild("r491", CubeListBuilder.create()
            .texOffs(274, 175).addBox(-4.6F, -0.4F, -0.4F, 9.2F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.0F, -22.0F, 42.6F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r492", CubeListBuilder.create()
            .texOffs(294, 175).addBox(-4.6F, -0.4F, -0.4F, 9.2F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(-11.0F, -22.0F, 42.6F, -1.5708F, 0.0F, 1.5708F));
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create()
            .texOffs(96, 124).addBox(12.8F, -19.7F, -54.1F, 3.8F, 4.5F, 0.7F, NWEDU)
            .texOffs(464, 162).addBox(10.0F, -10.6F, -58.8F, 3.2F, 2.2F, 0.6F, NWEDU)
            .texOffs(106, 124).addBox(-16.6F, -19.7F, -54.1F, 3.8F, 4.5F, 0.7F, NWEDU)
            .texOffs(472, 162).addBox(-13.2F, -10.6F, -58.8F, 3.2F, 2.2F, 0.6F, NWEDU)
            .texOffs(504, 148).addBox(9.1F, -47.9F, -28.5F, 1.8F, 1.3F, 2.1F, CubeDeformation.NONE)
            .texOffs(281, 151).addBox(4.1F, -47.9F, -28.5F, 1.8F, 1.3F, 2.1F, CubeDeformation.NONE)
            .texOffs(289, 151).addBox(-0.9F, -47.9F, -28.5F, 1.8F, 1.3F, 2.1F, CubeDeformation.NONE)
            .texOffs(297, 151).addBox(-5.9F, -47.9F, -28.5F, 1.8F, 1.3F, 2.1F, CubeDeformation.NONE)
            .texOffs(305, 151).addBox(-10.9F, -47.9F, -28.5F, 1.8F, 1.3F, 2.1F, CubeDeformation.NONE)
            .texOffs(360, 162).addBox(5.4F, -34.3F, -27.05F, 5.2F, 2.4F, 0.4F, SWE)
            .texOffs(483, 148).addBox(-2.3F, -33.9F, -27.4F, 4.6F, 2.9F, 0.5F, NSWED)
            .texOffs(261, 151).addBox(13.0F, -27.2F, 40.9F, 4.0F, 2.6F, 0.8F, SWEDU)
            .texOffs(271, 151).addBox(-17.0F, -27.2F, 40.9F, 4.0F, 2.6F, 0.8F, SWEDU), PartPose.offset(0.0F, 24.0F, 0.0F));
        lights.addOrReplaceChild("r493", CubeListBuilder.create()
            .texOffs(463, 102).addBox(8.12F, 16.4F, -50.8F, 3.76F, 5.2F, 2.2F, NWEDU)
            .texOffs(109, 103).addBox(4.12F, 16.4F, -50.8F, 3.76F, 5.2F, 2.2F, NWEDU)
            .texOffs(122, 103).addBox(0.12F, 16.4F, -50.8F, 3.76F, 5.2F, 2.2F, NWEDU)
            .texOffs(0, 104).addBox(-3.88F, 16.4F, -50.8F, 3.76F, 5.2F, 2.2F, NWEDU)
            .texOffs(13, 104).addBox(-7.88F, 16.4F, -50.8F, 3.76F, 5.2F, 2.2F, NWEDU)
            .texOffs(476, 104).addBox(-11.88F, 16.4F, -50.8F, 3.76F, 5.2F, 2.2F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        lights.addOrReplaceChild("r494", CubeListBuilder.create()
            .texOffs(100, 165).addBox(39.0F, -33.6F, -3.7F, 2.6F, 2.0F, 0.6F, NWEDU)
            .texOffs(107, 165).addBox(39.0F, -33.6F, 3.1F, 2.6F, 2.0F, 0.6F, SWEDU), PartPose.offsetAndRotation(0.0F, -1.7802F, 12.375F, 1.5708F, -1.1519F, -1.5708F));
        lights.addOrReplaceChild("r495", CubeListBuilder.create()
            .texOffs(272, 165).addBox(55.6F, -6.4F, -14.2F, 1.8F, 1.6F, 0.65F, NWEDU)
            .texOffs(277, 165).addBox(55.6F, -6.4F, 13.8F, 1.8F, 1.6F, 0.65F, SWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        PartDefinition lights_detail = lights.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(250, 139).addBox(13.9867F, -21.4F, 41.3F, 1.4267F, 4.4F, 0.5F, SWEDU)
            .texOffs(254, 139).addBox(12.32F, -21.4F, 41.3F, 1.4267F, 4.4F, 0.5F, SWEDU)
            .texOffs(258, 139).addBox(-13.7467F, -21.4F, 41.3F, 1.4267F, 4.4F, 0.5F, SWEDU)
            .texOffs(262, 139).addBox(-15.4133F, -21.4F, 41.3F, 1.4267F, 4.4F, 0.5F, SWEDU), PartPose.ZERO);
        lights_detail.addOrReplaceChild("r496", CubeListBuilder.create()
            .texOffs(397, 177).addBox(-47.4F, -20.6F, -18.3F, 3.0F, 1.2F, 0.65F, CubeDeformation.NONE)
            .texOffs(405, 177).addBox(-47.4F, -20.6F, 17.7F, 3.0F, 1.2F, 0.65F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
    }

    private static void signalL(PartDefinition root) {
        root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(461, 148).addBox(12.67F, -14.93F, -54.18F, 4.06F, 2.46F, 0.91F, CubeDeformation.NONE)
            .texOffs(139, 124).addBox(15.5233F, -21.53F, 41.17F, 1.6867F, 4.66F, 0.76F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void signalR(PartDefinition root) {
        root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(472, 148).addBox(-16.73F, -14.93F, -54.18F, 4.06F, 2.46F, 0.91F, CubeDeformation.NONE)
            .texOffs(144, 124).addBox(-17.21F, -21.53F, 41.17F, 1.6867F, 4.66F, 0.76F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void wheelFl(PartDefinition root) {
        PartDefinition wheel_fl = root.addOrReplaceChild("wheel_fl", CubeListBuilder.create()
            .texOffs(238, 178).addBox(1.8172F, -1.6955F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(238, 178).addBox(1.8172F, -0.8499F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(238, 178).addBox(1.8172F, 0.3459F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(238, 178).addBox(1.8172F, 1.1915F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(238, 178).addBox(1.8172F, 1.1915F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(238, 178).addBox(1.8172F, 0.3459F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(238, 178).addBox(1.8172F, -0.8499F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(238, 178).addBox(1.8172F, -1.6955F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offset(14.5F, 17.0F, -38.0F));
        wheel_fl.addOrReplaceChild("r497", CubeListBuilder.create()
            .texOffs(132, 124).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_fl.addOrReplaceChild("r498", CubeListBuilder.create()
            .texOffs(132, 124).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_fl.addOrReplaceChild("r499", CubeListBuilder.create()
            .texOffs(132, 124).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r500", CubeListBuilder.create()
            .texOffs(132, 124).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_fl.addOrReplaceChild("r501", CubeListBuilder.create()
            .texOffs(132, 124).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_fl.addOrReplaceChild("r502", CubeListBuilder.create()
            .texOffs(132, 124).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_fl.addOrReplaceChild("r503", CubeListBuilder.create()
            .texOffs(132, 124).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_fl.addOrReplaceChild("r504", CubeListBuilder.create()
            .texOffs(132, 124).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r505", CubeListBuilder.create()
            .texOffs(132, 124).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_fl.addOrReplaceChild("r506", CubeListBuilder.create()
            .texOffs(132, 124).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_fl.addOrReplaceChild("r507", CubeListBuilder.create()
            .texOffs(132, 124).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_fl.addOrReplaceChild("r508", CubeListBuilder.create()
            .texOffs(132, 124).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_fl.addOrReplaceChild("r509", CubeListBuilder.create()
            .texOffs(132, 124).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r510", CubeListBuilder.create()
            .texOffs(132, 124).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_fl.addOrReplaceChild("r511", CubeListBuilder.create()
            .texOffs(132, 124).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_fl.addOrReplaceChild("r512", CubeListBuilder.create()
            .texOffs(132, 124).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_fl.addOrReplaceChild("r513", CubeListBuilder.create()
            .texOffs(132, 124).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_fl.addOrReplaceChild("r514", CubeListBuilder.create()
            .texOffs(132, 124).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r515", CubeListBuilder.create()
            .texOffs(132, 124).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_fl.addOrReplaceChild("r516", CubeListBuilder.create()
            .texOffs(132, 124).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_fl.addOrReplaceChild("r517", CubeListBuilder.create()
            .texOffs(32, 40).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(2.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r518", CubeListBuilder.create()
            .texOffs(118, 50).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-2.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r519", CubeListBuilder.create()
            .texOffs(212, 165).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r520", CubeListBuilder.create()
            .texOffs(212, 165).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r521", CubeListBuilder.create()
            .texOffs(212, 165).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r522", CubeListBuilder.create()
            .texOffs(212, 165).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r523", CubeListBuilder.create()
            .texOffs(212, 165).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r524", CubeListBuilder.create()
            .texOffs(212, 165).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r525", CubeListBuilder.create()
            .texOffs(212, 165).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r526", CubeListBuilder.create()
            .texOffs(212, 165).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r527", CubeListBuilder.create()
            .texOffs(212, 165).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r528", CubeListBuilder.create()
            .texOffs(212, 165).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r529", CubeListBuilder.create()
            .texOffs(212, 165).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r530", CubeListBuilder.create()
            .texOffs(212, 165).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r531", CubeListBuilder.create()
            .texOffs(212, 165).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r532", CubeListBuilder.create()
            .texOffs(212, 165).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r533", CubeListBuilder.create()
            .texOffs(212, 165).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r534", CubeListBuilder.create()
            .texOffs(212, 165).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r535", CubeListBuilder.create()
            .texOffs(372, 93).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(1.8672F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r536", CubeListBuilder.create()
            .texOffs(408, 93).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(0.7672F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r537", CubeListBuilder.create()
            .texOffs(217, 165).addBox(-38.868F, -7.868F, -16.6472F, 1.736F, 1.736F, 0.48F, NWEDU), PartPose.offsetAndRotation(-14.5F, 7.0F, 38.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r538", CubeListBuilder.create()
            .texOffs(282, 165).addBox(-0.38F, -0.6076F, -0.6076F, 0.4F, 1.2152F, 1.2152F, NEDU), PartPose.offsetAndRotation(2.1472F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelFr(PartDefinition root) {
        PartDefinition wheel_fr = root.addOrReplaceChild("wheel_fr", CubeListBuilder.create(), PartPose.offset(-14.5F, 17.0F, -38.0F));
        wheel_fr.addOrReplaceChild("r539", CubeListBuilder.create()
            .texOffs(132, 124).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_fr.addOrReplaceChild("r540", CubeListBuilder.create()
            .texOffs(132, 124).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_fr.addOrReplaceChild("r541", CubeListBuilder.create()
            .texOffs(132, 124).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r542", CubeListBuilder.create()
            .texOffs(132, 124).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_fr.addOrReplaceChild("r543", CubeListBuilder.create()
            .texOffs(132, 124).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_fr.addOrReplaceChild("r544", CubeListBuilder.create()
            .texOffs(132, 124).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_fr.addOrReplaceChild("r545", CubeListBuilder.create()
            .texOffs(132, 124).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_fr.addOrReplaceChild("r546", CubeListBuilder.create()
            .texOffs(132, 124).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r547", CubeListBuilder.create()
            .texOffs(132, 124).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_fr.addOrReplaceChild("r548", CubeListBuilder.create()
            .texOffs(132, 124).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_fr.addOrReplaceChild("r549", CubeListBuilder.create()
            .texOffs(132, 124).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_fr.addOrReplaceChild("r550", CubeListBuilder.create()
            .texOffs(132, 124).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_fr.addOrReplaceChild("r551", CubeListBuilder.create()
            .texOffs(132, 124).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r552", CubeListBuilder.create()
            .texOffs(132, 124).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_fr.addOrReplaceChild("r553", CubeListBuilder.create()
            .texOffs(132, 124).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_fr.addOrReplaceChild("r554", CubeListBuilder.create()
            .texOffs(132, 124).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_fr.addOrReplaceChild("r555", CubeListBuilder.create()
            .texOffs(132, 124).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_fr.addOrReplaceChild("r556", CubeListBuilder.create()
            .texOffs(132, 124).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r557", CubeListBuilder.create()
            .texOffs(132, 124).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_fr.addOrReplaceChild("r558", CubeListBuilder.create()
            .texOffs(132, 124).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_fr.addOrReplaceChild("r559", CubeListBuilder.create()
            .texOffs(32, 40).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-2.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r560", CubeListBuilder.create()
            .texOffs(118, 50).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(2.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r561", CubeListBuilder.create()
            .texOffs(212, 165).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r562", CubeListBuilder.create()
            .texOffs(212, 165).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r563", CubeListBuilder.create()
            .texOffs(212, 165).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r564", CubeListBuilder.create()
            .texOffs(212, 165).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r565", CubeListBuilder.create()
            .texOffs(212, 165).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r566", CubeListBuilder.create()
            .texOffs(212, 165).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r567", CubeListBuilder.create()
            .texOffs(212, 165).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r568", CubeListBuilder.create()
            .texOffs(212, 165).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r569", CubeListBuilder.create()
            .texOffs(212, 165).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r570", CubeListBuilder.create()
            .texOffs(212, 165).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r571", CubeListBuilder.create()
            .texOffs(212, 165).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r572", CubeListBuilder.create()
            .texOffs(212, 165).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r573", CubeListBuilder.create()
            .texOffs(212, 165).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r574", CubeListBuilder.create()
            .texOffs(212, 165).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r575", CubeListBuilder.create()
            .texOffs(212, 165).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r576", CubeListBuilder.create()
            .texOffs(212, 165).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r577", CubeListBuilder.create()
            .texOffs(372, 93).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8672F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r578", CubeListBuilder.create()
            .texOffs(408, 93).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(-0.7672F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r579", CubeListBuilder.create()
            .texOffs(217, 165).addBox(-0.868F, -0.868F, -2.1472F, 1.736F, 1.736F, 0.48F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r580", CubeListBuilder.create()
            .texOffs(282, 165).addBox(-0.38F, -0.6076F, -0.6076F, 0.4F, 1.2152F, 1.2152F, NEDU), PartPose.offsetAndRotation(-2.1472F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r581", CubeListBuilder.create()
            .texOffs(238, 178).addBox(1.8172F, -1.6955F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(238, 178).addBox(1.8172F, -0.8499F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(238, 178).addBox(1.8172F, 0.3459F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(238, 178).addBox(1.8172F, 1.1915F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(238, 178).addBox(1.8172F, 1.1915F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(238, 178).addBox(1.8172F, 0.3459F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(238, 178).addBox(1.8172F, -0.8499F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(238, 178).addBox(1.8172F, -1.6955F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
    }

    private static void wheelRl(PartDefinition root) {
        PartDefinition wheel_rl = root.addOrReplaceChild("wheel_rl", CubeListBuilder.create()
            .texOffs(248, 178).addBox(2.25F, -1.6955F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(248, 178).addBox(2.25F, -0.8499F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(248, 178).addBox(2.25F, 0.3459F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(248, 178).addBox(2.25F, 1.1915F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(248, 178).addBox(2.25F, 1.1915F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(248, 178).addBox(2.25F, 0.3459F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(248, 178).addBox(2.25F, -0.8499F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(248, 178).addBox(2.25F, -1.6955F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offset(13.5F, 17.0F, 20.0F));
        wheel_rl.addOrReplaceChild("r582", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r583", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r584", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r585", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r586", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r587", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r588", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r589", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r590", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r591", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r592", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r593", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r594", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r595", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r596", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r597", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r598", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r599", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r600", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r601", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r602", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r603", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r604", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r605", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r606", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r607", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r608", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r609", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r610", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r611", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r612", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r613", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r614", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r615", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r616", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r617", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r618", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r619", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r620", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r621", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r622", CubeListBuilder.create()
            .texOffs(146, 50).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-0.27F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r623", CubeListBuilder.create()
            .texOffs(146, 50).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(0.27F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r624", CubeListBuilder.create()
            .texOffs(146, 50).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(4.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r625", CubeListBuilder.create()
            .texOffs(245, 50).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-4.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r626", CubeListBuilder.create()
            .texOffs(232, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r627", CubeListBuilder.create()
            .texOffs(232, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r628", CubeListBuilder.create()
            .texOffs(232, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r629", CubeListBuilder.create()
            .texOffs(232, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r630", CubeListBuilder.create()
            .texOffs(232, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r631", CubeListBuilder.create()
            .texOffs(232, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r632", CubeListBuilder.create()
            .texOffs(232, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r633", CubeListBuilder.create()
            .texOffs(232, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r634", CubeListBuilder.create()
            .texOffs(232, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r635", CubeListBuilder.create()
            .texOffs(232, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r636", CubeListBuilder.create()
            .texOffs(232, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r637", CubeListBuilder.create()
            .texOffs(232, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r638", CubeListBuilder.create()
            .texOffs(232, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r639", CubeListBuilder.create()
            .texOffs(232, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r640", CubeListBuilder.create()
            .texOffs(232, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r641", CubeListBuilder.create()
            .texOffs(232, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r642", CubeListBuilder.create()
            .texOffs(390, 93).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(2.3F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r643", CubeListBuilder.create()
            .texOffs(123, 94).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(1.2F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r644", CubeListBuilder.create()
            .texOffs(237, 165).addBox(19.132F, -7.868F, -16.08F, 1.736F, 1.736F, 0.48F, NWEDU), PartPose.offsetAndRotation(-13.5F, 7.0F, -20.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r645", CubeListBuilder.create()
            .texOffs(286, 165).addBox(-0.38F, -0.6076F, -0.6076F, 0.4F, 1.2152F, 1.2152F, NEDU), PartPose.offsetAndRotation(2.58F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelRr(PartDefinition root) {
        PartDefinition wheel_rr = root.addOrReplaceChild("wheel_rr", CubeListBuilder.create(), PartPose.offset(-13.5F, 17.0F, 20.0F));
        wheel_rr.addOrReplaceChild("r646", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r647", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r648", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r649", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r650", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r651", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r652", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r653", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r654", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r655", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r656", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r657", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r658", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r659", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r660", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r661", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r662", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r663", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r664", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r665", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r666", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r667", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r668", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r669", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r670", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r671", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r672", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r673", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r674", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r675", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r676", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r677", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r678", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r679", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r680", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r681", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r682", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r683", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r684", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r685", CubeListBuilder.create()
            .texOffs(489, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r686", CubeListBuilder.create()
            .texOffs(146, 50).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(0.27F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r687", CubeListBuilder.create()
            .texOffs(146, 50).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-0.27F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r688", CubeListBuilder.create()
            .texOffs(146, 50).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-4.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r689", CubeListBuilder.create()
            .texOffs(245, 50).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(4.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r690", CubeListBuilder.create()
            .texOffs(232, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r691", CubeListBuilder.create()
            .texOffs(232, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r692", CubeListBuilder.create()
            .texOffs(232, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r693", CubeListBuilder.create()
            .texOffs(232, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r694", CubeListBuilder.create()
            .texOffs(232, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r695", CubeListBuilder.create()
            .texOffs(232, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r696", CubeListBuilder.create()
            .texOffs(232, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r697", CubeListBuilder.create()
            .texOffs(232, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r698", CubeListBuilder.create()
            .texOffs(232, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r699", CubeListBuilder.create()
            .texOffs(232, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r700", CubeListBuilder.create()
            .texOffs(232, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r701", CubeListBuilder.create()
            .texOffs(232, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r702", CubeListBuilder.create()
            .texOffs(232, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r703", CubeListBuilder.create()
            .texOffs(232, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r704", CubeListBuilder.create()
            .texOffs(232, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r705", CubeListBuilder.create()
            .texOffs(232, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r706", CubeListBuilder.create()
            .texOffs(390, 93).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(-2.3F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r707", CubeListBuilder.create()
            .texOffs(123, 94).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(-1.2F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r708", CubeListBuilder.create()
            .texOffs(237, 165).addBox(-0.868F, -0.868F, -2.58F, 1.736F, 1.736F, 0.48F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r709", CubeListBuilder.create()
            .texOffs(286, 165).addBox(-0.38F, -0.6076F, -0.6076F, 0.4F, 1.2152F, 1.2152F, NEDU), PartPose.offsetAndRotation(-2.58F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r710", CubeListBuilder.create()
            .texOffs(248, 178).addBox(2.25F, -1.6955F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(248, 178).addBox(2.25F, -0.8499F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(248, 178).addBox(2.25F, 0.3459F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(248, 178).addBox(2.25F, 1.1915F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(248, 178).addBox(2.25F, 1.1915F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(248, 178).addBox(2.25F, 0.3459F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(248, 178).addBox(2.25F, -0.8499F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(248, 178).addBox(2.25F, -1.6955F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
    }
}
