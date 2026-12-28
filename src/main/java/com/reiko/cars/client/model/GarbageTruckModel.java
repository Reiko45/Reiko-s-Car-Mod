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
 * Garbage Truck: the same model as {@code blockbench/garbage_truck.bbmodel}. Both are written, with the texture
 * {@code textures/entity/car/garbage_truck.png}, by {@code tools/models/build.py garbage_truck}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link CarModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class GarbageTruckModel {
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
    private static final Set<Direction> SWU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.UP);
    private static final Set<Direction> WEDU = EnumSet.of(Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);

    private GarbageTruckModel() {
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        body(root);
        body2(root);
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
            .texOffs(0, 156).addBox(-15.4F, -12.8F, -53.6F, 30.8F, 2.4F, 0.0F, N)
            .texOffs(213, 118).addBox(-15.4F, -18.4F, -53.6F, 30.8F, 5.6F, 0.0F, N)
            .texOffs(404, 172).addBox(-15.4F, -20.2F, -53.6F, 30.8F, 1.8F, 0.0F, N)
            .texOffs(275, 118).addBox(-12.2F, -26.4F, -53.6F, 24.4F, 5.3F, 0.0F, N)
            .texOffs(276, 172).addBox(-16.0F, -15.4F, -31.4F, 32.0F, 2.0F, 0.0F, N)
            .texOffs(54, 85).addBox(-16.0F, -24.0F, -31.4F, 32.0F, 8.6F, 0.0F, N)
            .texOffs(210, 111).addBox(-16.0F, -30.8F, -31.4F, 32.0F, 6.8F, 0.0F, N)
            .texOffs(78, 172).addBox(-17.0F, -13.8F, -6.0F, 34.0F, 1.6F, 0.0F, N)
            .texOffs(364, 0).addBox(-17.0F, -30.0F, -6.0F, 34.0F, 16.2F, 0.0F, N)
            .texOffs(65, 47).addBox(-17.0F, -43.0F, -6.0F, 34.0F, 13.0F, 0.0F, N)
            .texOffs(361, 155).addBox(-17.0F, -46.0F, -6.0F, 34.0F, 3.0F, 0.0F, N)
            .texOffs(146, 172).addBox(-16.2F, -47.8F, -6.0F, 32.4F, 1.8F, 0.0F, N)
            .texOffs(260, 143).addBox(0.0F, -29.0F, 62.8F, 16.8F, 2.4F, 1.4F, SDU)
            .texOffs(297, 143).addBox(-16.8F, -29.0F, 62.8F, 16.8F, 2.4F, 1.4F, NSWDU)
            .texOffs(0, 0).addBox(14.4F, -28.0F, 62.6F, 2.6F, 17.4F, 1.8F, CubeDeformation.NONE)
            .texOffs(9, 0).addBox(-17.0F, -28.0F, 62.6F, 2.6F, 17.4F, 1.8F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(249, 167).addBox(-1.5145F, -1.2354F, 0.0F, 3.0291F, 2.4708F, 0.0F, N), PartPose.offsetAndRotation(-16.0F, -11.3F, -52.5F, -0.0582F, 0.8591F, -0.3217F));
        body.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(256, 167).addBox(-1.5145F, -1.2354F, 0.0F, 3.0291F, 2.4708F, 0.0F, N), PartPose.offsetAndRotation(16.0F, -11.3F, -52.5F, -0.0582F, -0.8591F, 0.3217F));
        body.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(332, 164).addBox(-3.7F, -1.4213F, 0.0F, 8.0F, 2.8425F, 0.0F, N), PartPose.offsetAndRotation(-16.3F, -15.9F, -52.5F, -0.8851F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(348, 164).addBox(-3.7F, -1.4213F, 0.0F, 8.0F, 2.8425F, 0.0F, N), PartPose.offsetAndRotation(16.3F, -15.9F, -52.5F, 0.8851F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(217, 167).addBox(-1.7625F, -1.1688F, 0.0F, 3.525F, 2.3376F, 0.0F, N), PartPose.offsetAndRotation(-15.55F, -20.2F, -52.5F, 0.0594F, 0.7127F, 0.7854F));
        body.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(225, 167).addBox(-1.7625F, -1.1688F, 0.0F, 3.525F, 2.3376F, 0.0F, N), PartPose.offsetAndRotation(15.55F, -20.2F, -52.5F, 0.0594F, -0.7127F, -0.7854F));
        body.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(111, 152).addBox(-1.9215F, -1.4923F, 0.0F, 3.3188F, 3.1233F, 0.0F, N), PartPose.offsetAndRotation(-13.575F, -21.55F, -52.5F, -0.8196F, 0.0389F, -0.3158F));
        body.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(118, 152).addBox(-1.3972F, -1.4923F, 0.0F, 3.3188F, 3.1233F, 0.0F, N), PartPose.offsetAndRotation(13.575F, -21.55F, -52.5F, -0.8196F, -0.0389F, 0.3158F));
        body.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(15, 165).addBox(-3.3472F, -1.1374F, 0.0F, 6.2985F, 2.2634F, 0.0F, N), PartPose.offsetAndRotation(-12.0F, -24.45F, -52.5F, -1.3495F, -0.0023F, -1.4294F));
        body.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(28, 165).addBox(-2.9512F, -1.1374F, 0.0F, 6.2985F, 2.2634F, 0.0F, N), PartPose.offsetAndRotation(12.0F, -24.45F, -52.5F, -1.3495F, 0.0023F, 1.4294F));
        body.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(263, 167).addBox(-1.6167F, -1.187F, 0.0F, 3.2333F, 2.3739F, 0.0F, N), PartPose.offsetAndRotation(-10.75F, -27.9F, -52.5F, -1.1856F, 0.0F, -0.838F));
        body.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(270, 167).addBox(-1.6167F, -1.187F, 0.0F, 3.2333F, 2.3739F, 0.0F, N), PartPose.offsetAndRotation(10.75F, -27.9F, -52.5F, -1.1856F, 0.0F, 0.838F));
        body.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(152, 164).addBox(-5.0521F, -1.21F, 0.0F, 10.0245F, 2.4243F, 0.0F, N), PartPose.offsetAndRotation(-4.925F, -29.25F, -52.5F, -1.1411F, 0.0004F, -0.0708F));
        body.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(173, 164).addBox(-4.9723F, -1.21F, 0.0F, 10.0245F, 2.4243F, 0.0F, N), PartPose.offsetAndRotation(4.925F, -29.25F, -52.5F, -1.1411F, -0.0004F, 0.0708F));
        body.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(181, 167).addBox(-2.2383F, -1.2369F, 0.0F, 4.4766F, 2.4739F, 0.0F, N), PartPose.offsetAndRotation(-17.3F, -10.9F, -49.2F, 0.0F, 1.3855F, -0.245F));
        body.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(190, 167).addBox(-2.2383F, -1.2369F, 0.0F, 4.4766F, 2.4739F, 0.0F, N), PartPose.offsetAndRotation(17.3F, -10.9F, -49.2F, 0.0F, -1.3855F, 0.245F));
        body.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(362, 134).addBox(-4.45F, -2.2361F, 0.0F, 9.4F, 4.4721F, 0.0F, N), PartPose.offsetAndRotation(-17.6F, -16.45F, -49.2F, -1.3909F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(381, 134).addBox(-4.45F, -2.2361F, 0.0F, 9.4F, 4.4721F, 0.0F, N), PartPose.offsetAndRotation(17.6F, -16.45F, -49.2F, 1.3909F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(141, 165).addBox(-2.4188F, -1.1669F, 0.0F, 4.8377F, 2.3339F, 0.0F, N), PartPose.offsetAndRotation(-16.85F, -21.7F, -49.2F, 0.2745F, 1.2541F, 0.9828F));
        body.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(151, 167).addBox(-2.4188F, -1.1669F, 0.0F, 4.8377F, 2.3339F, 0.0F, N), PartPose.offsetAndRotation(16.85F, -21.7F, -49.2F, 0.2745F, -1.2541F, -0.9828F));
        body.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(59, 152).addBox(-2.5006F, -2.0842F, 0.0F, 4.9506F, 3.8816F, 0.0F, N), PartPose.offsetAndRotation(-14.35F, -23.05F, -49.2F, -0.338F, 1.2687F, 0.9663F));
        body.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(69, 152).addBox(-2.4499F, -2.0842F, 0.0F, 4.9506F, 3.8816F, 0.0F, N), PartPose.offsetAndRotation(14.35F, -23.05F, -49.2F, -0.338F, -1.2687F, -0.9663F));
        body.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(486, 134).addBox(-2.7212F, -2.3693F, 0.0F, 5.5338F, 4.4057F, 0.0F, N), PartPose.offsetAndRotation(-12.25F, -25.575F, -49.2F, 1.2744F, 1.305F, 1.4513F));
        body.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(498, 134).addBox(-2.8125F, -2.3693F, 0.0F, 5.5338F, 4.4057F, 0.0F, N), PartPose.offsetAndRotation(12.25F, -25.575F, -49.2F, 1.2744F, -1.305F, -1.4513F));
        body.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(161, 167).addBox(-2.2886F, -1.3434F, 0.0F, 4.5772F, 2.6868F, 0.0F, N), PartPose.offsetAndRotation(-11.0F, -28.65F, -49.2F, 0.4545F, 1.449F, 1.1903F));
        body.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(171, 167).addBox(-2.2886F, -1.3434F, 0.0F, 4.5772F, 2.6868F, 0.0F, N), PartPose.offsetAndRotation(11.0F, -28.65F, -49.2F, 0.4545F, -1.449F, -1.1903F));
        body.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(300, 134).addBox(-5.1448F, -2.2145F, 0.0F, 10.224F, 4.4297F, 0.0F, N), PartPose.offsetAndRotation(-5.05F, -30.0F, -49.2F, -1.4564F, 0.0001F, -0.0692F));
        body.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(321, 134).addBox(-5.0792F, -2.2145F, 0.0F, 10.224F, 4.4297F, 0.0F, N), PartPose.offsetAndRotation(5.05F, -30.0F, -49.2F, -1.4564F, -0.0001F, 0.0692F));
        body.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(364, 164).addBox(-3.95F, -1.2369F, 0.0F, 7.9F, 2.4739F, 0.0F, N), PartPose.offsetAndRotation(-17.7F, -10.8F, -43.05F, 0.245F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(380, 164).addBox(-3.95F, -1.2369F, 0.0F, 7.9F, 2.4739F, 0.0F, N), PartPose.offsetAndRotation(17.7F, -10.8F, -43.05F, 0.245F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(240, 103).addBox(-4.775F, -3.95F, 0.0F, 9.7F, 7.9F, 0.0F, N), PartPose.offsetAndRotation(-18.0F, -16.775F, -43.05F, -1.5708F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(260, 103).addBox(-4.775F, -3.95F, 0.0F, 9.7F, 7.9F, 0.0F, N), PartPose.offsetAndRotation(18.0F, -16.775F, -43.05F, 1.5708F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(396, 164).addBox(-3.987F, -1.171F, 0.0F, 7.974F, 2.3421F, 0.0F, N), PartPose.offsetAndRotation(-17.25F, -22.45F, -43.05F, 0.8757F, 1.5328F, 1.5708F));
        body.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(412, 164).addBox(-3.987F, -1.171F, 0.0F, 7.974F, 2.3421F, 0.0F, N), PartPose.offsetAndRotation(17.25F, -22.45F, -43.05F, 0.8757F, -1.5328F, -1.5708F));
        body.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(300, 151).addBox(-4.0023F, -1.8789F, 0.0F, 8.0101F, 3.9034F, 0.0F, N), PartPose.offsetAndRotation(-14.675F, -23.8F, -43.05F, -0.5901F, 1.521F, 0.7383F));
        body.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(317, 151).addBox(-4.0078F, -1.8789F, 0.0F, 8.0101F, 3.9034F, 0.0F, N), PartPose.offsetAndRotation(14.675F, -23.8F, -43.05F, -0.5901F, -1.521F, -0.7383F));
        body.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(418, 134).addBox(-4.1474F, -2.035F, 0.0F, 8.2737F, 4.2908F, 0.0F, N), PartPose.offsetAndRotation(-12.5F, -26.2625F, -43.05F, 1.0575F, 1.4714F, 1.2318F));
        body.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(435, 134).addBox(-4.1263F, -2.035F, 0.0F, 8.2737F, 4.2908F, 0.0F, N), PartPose.offsetAndRotation(12.5F, -26.2625F, -43.05F, 1.0575F, -1.4714F, -1.2318F));
        body.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(230, 164).addBox(-4.031F, -1.344F, 0.0F, 8.0621F, 2.688F, 0.0F, N), PartPose.offsetAndRotation(-11.25F, -29.275F, -43.05F, 0.4554F, 1.4689F, 1.1903F));
        body.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(247, 164).addBox(-4.031F, -1.344F, 0.0F, 8.0621F, 2.688F, 0.0F, N), PartPose.offsetAndRotation(11.25F, -29.275F, -43.05F, 0.4554F, -1.4689F, -1.1903F));
        body.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(157, 95).addBox(-5.3115F, -3.9682F, 0.0F, 10.5233F, 7.9373F, 0.0F, N), PartPose.offsetAndRotation(-5.175F, -30.625F, -43.05F, -1.4751F, 0.0001F, -0.0675F));
        body.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(86, 103).addBox(-5.2118F, -3.9682F, 0.0F, 10.5233F, 7.9373F, 0.0F, N), PartPose.offsetAndRotation(5.175F, -30.625F, -43.05F, -1.4751F, -0.0001F, 0.0675F));
        body.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(280, 103).addBox(-4.925F, -3.95F, 0.0F, 10.0F, 7.9F, 0.0F, N), PartPose.offsetAndRotation(-18.0F, -16.925F, -35.15F, -1.5708F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(300, 103).addBox(-4.925F, -3.95F, 0.0F, 10.0F, 7.9F, 0.0F, N), PartPose.offsetAndRotation(18.0F, -16.925F, -35.15F, 1.5708F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(460, 164).addBox(-3.987F, -1.171F, 0.0F, 7.974F, 2.3421F, 0.0F, N), PartPose.offsetAndRotation(-17.25F, -22.75F, -35.15F, 0.8757F, 1.5328F, 1.5708F));
        body.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(476, 164).addBox(-3.987F, -1.171F, 0.0F, 7.974F, 2.3421F, 0.0F, N), PartPose.offsetAndRotation(17.25F, -22.75F, -35.15F, 0.8757F, -1.5328F, -1.5708F));
        body.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(496, 147).addBox(-3.9966F, -1.7338F, 0.0F, 7.9987F, 3.6123F, 0.0F, N), PartPose.offsetAndRotation(-14.825F, -24.1F, -35.15F, -0.572F, 1.5213F, 0.7358F));
        body.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(402, 151).addBox(-4.0021F, -1.7338F, 0.0F, 7.9987F, 3.6123F, 0.0F, N), PartPose.offsetAndRotation(14.825F, -24.1F, -35.15F, -0.572F, -1.5213F, -0.7358F));
        body.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(452, 134).addBox(-4.1687F, -2.256F, 0.0F, 8.3162F, 4.7334F, 0.0F, N), PartPose.offsetAndRotation(-12.8F, -26.7875F, -35.15F, 1.0708F, 1.4711F, 1.228F));
        body.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(469, 134).addBox(-4.1476F, -2.256F, 0.0F, 8.3162F, 4.7334F, 0.0F, N), PartPose.offsetAndRotation(12.8F, -26.7875F, -35.15F, 1.0708F, -1.4711F, -1.228F));
        body.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(264, 164).addBox(-4.031F, -1.344F, 0.0F, 8.0621F, 2.688F, 0.0F, N), PartPose.offsetAndRotation(-11.55F, -30.025F, -35.15F, 0.4554F, 1.4689F, 1.1903F));
        body.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(281, 164).addBox(-4.031F, -1.344F, 0.0F, 8.0621F, 2.688F, 0.0F, N), PartPose.offsetAndRotation(11.55F, -30.025F, -35.15F, 0.4554F, -1.4689F, -1.1903F));
        body.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(108, 103).addBox(-5.4619F, -3.9681F, 0.0F, 10.8227F, 7.9372F, 0.0F, N), PartPose.offsetAndRotation(-5.325F, -31.375F, -35.15F, -1.4751F, 0.0001F, -0.0656F));
        body.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(130, 103).addBox(-5.3607F, -3.9681F, 0.0F, 10.8227F, 7.9372F, 0.0F, N), PartPose.offsetAndRotation(5.325F, -31.375F, -35.15F, -1.4751F, -0.0001F, 0.0656F));
        body.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(41, 165).addBox(-3.0419F, -1.1265F, 0.0F, 6.0839F, 2.2531F, 0.0F, N), PartPose.offsetAndRotation(17.05F, -9.9F, -28.3F, -2.9242F, -1.3339F, 3.1416F));
        body.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(216, 124).addBox(-6.85F, -2.9833F, 0.0F, 11.2F, 5.9666F, 0.0F, N), PartPose.offsetAndRotation(17.3F, -15.35F, -28.3F, -1.8076F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(148, 178).addBox(-4.2802F, -0.9897F, 0.0F, 8.5605F, 1.9794F, 0.0F, N), PartPose.offsetAndRotation(16.6F, -20.5F, -28.3F, -2.6884F, -0.8406F, 1.8438F));
        body.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(54, 165).addBox(-3.0419F, -1.1265F, 0.0F, 6.0839F, 2.2531F, 0.0F, N), PartPose.offsetAndRotation(-17.05F, -9.9F, -28.3F, -2.9242F, 1.3339F, -3.1416F));
        body.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(239, 124).addBox(-6.85F, -2.9833F, 0.0F, 11.2F, 5.9666F, 0.0F, N), PartPose.offsetAndRotation(-17.3F, -15.35F, -28.3F, 1.8076F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(166, 178).addBox(-4.2802F, -0.9897F, 0.0F, 8.5605F, 1.9794F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -20.5F, -28.3F, -2.6884F, 0.8406F, -1.8438F));
        body.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(56, 162).addBox(-5.8F, -1.044F, 0.0F, 11.6F, 2.0881F, 0.0F, N), PartPose.offsetAndRotation(-15.7F, -14.4F, -25.6F, 0.2915F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(80, 162).addBox(-5.8F, -1.044F, 0.0F, 11.6F, 2.0881F, 0.0F, N), PartPose.offsetAndRotation(15.7F, -14.4F, -25.6F, 0.2915F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(133, 94).addBox(-5.8F, -4.3F, 0.0F, 11.6F, 8.6F, 0.0F, N), PartPose.offsetAndRotation(-16.0F, -19.7F, -25.6F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(180, 94).addBox(-5.8F, -4.3F, 0.0F, 11.6F, 8.6F, 0.0F, N), PartPose.offsetAndRotation(16.0F, -19.7F, -25.6F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(328, 111).addBox(-5.8F, -3.4004F, 0.0F, 11.6F, 6.8007F, 0.0F, N), PartPose.offsetAndRotation(-15.95F, -27.4F, -25.6F, -0.0147F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(352, 111).addBox(-5.8F, -3.4004F, 0.0F, 11.6F, 6.8007F, 0.0F, N), PartPose.offsetAndRotation(15.95F, -27.4F, -25.6F, -0.0147F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(104, 162).addBox(-5.8F, -1.044F, 0.0F, 11.6F, 2.0881F, 0.0F, N), PartPose.offsetAndRotation(-15.7F, -14.4F, -14.0F, 0.2915F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(128, 162).addBox(-5.8F, -1.044F, 0.0F, 11.6F, 2.0881F, 0.0F, N), PartPose.offsetAndRotation(15.7F, -14.4F, -14.0F, 0.2915F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(204, 94).addBox(-5.8F, -4.3F, 0.0F, 11.6F, 8.6F, 0.0F, N), PartPose.offsetAndRotation(-16.0F, -19.7F, -14.0F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(228, 94).addBox(-5.8F, -4.3F, 0.0F, 11.6F, 8.6F, 0.0F, N), PartPose.offsetAndRotation(16.0F, -19.7F, -14.0F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(376, 111).addBox(-5.8F, -3.4004F, 0.0F, 11.6F, 6.8007F, 0.0F, N), PartPose.offsetAndRotation(-15.95F, -27.4F, -14.0F, -0.0147F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(400, 111).addBox(-5.8F, -3.4004F, 0.0F, 11.6F, 6.8007F, 0.0F, N), PartPose.offsetAndRotation(15.95F, -27.4F, -14.0F, -0.0147F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(8, 61).addBox(-5.9966F, -5.28F, 0.0F, 14.44F, 11.7F, 0.0F, N), PartPose.offsetAndRotation(15.2433F, -36.78F, -26.32F, 1.5708F, 0.0F, -1.6453F));
        body.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(8, 73).addBox(-8.4434F, -5.28F, 0.0F, 14.44F, 11.7F, 0.0F, N), PartPose.offsetAndRotation(-15.2433F, -36.78F, -26.32F, 1.5708F, 0.0F, 1.6453F));
        body.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(37, 73).addBox(-8.3632F, -4.88F, 0.0F, 14.3398F, 11.7F, 0.0F, N), PartPose.offsetAndRotation(15.2373F, -36.86F, -13.08F, -1.5708F, 0.0F, 1.4963F));
        body.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(66, 73).addBox(-5.9766F, -4.88F, 0.0F, 14.3398F, 11.7F, 0.0F, N), PartPose.offsetAndRotation(-15.2373F, -36.86F, -13.08F, -1.5708F, 0.0F, -1.4963F));
        body.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(114, 176).addBox(-6.8447F, -1.0F, 0.0F, 13.6894F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(14.6149F, -38.5F, -30.2F, 0.0F, 0.206F, 1.5708F));
        body.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(142, 176).addBox(-6.8447F, -1.0F, 0.0F, 13.6894F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-14.6149F, -38.5F, -30.2F, 0.0F, 0.206F, 1.5708F));
        body.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(450, 176).addBox(-6.6121F, -0.9925F, 0.0F, 13.2242F, 1.9851F, 0.0F, N), PartPose.offsetAndRotation(14.6075F, -38.6F, -8.6F, -3.1416F, -0.0605F, 1.5708F));
        body.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(477, 176).addBox(-6.6121F, -0.9925F, 0.0F, 13.2242F, 1.9851F, 0.0F, N), PartPose.offsetAndRotation(-14.6075F, -38.6F, -8.6F, -3.1416F, -0.0605F, 1.5708F));
        body.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(184, 178).addBox(-4.15F, -0.9724F, 0.0F, 8.3F, 1.9449F, 0.0F, N), PartPose.offsetAndRotation(-13.9F, -46.075F, -23.05F, -0.8036F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(201, 178).addBox(-4.15F, -0.9724F, 0.0F, 8.3F, 1.9449F, 0.0F, N), PartPose.offsetAndRotation(13.9F, -46.075F, -23.05F, -0.8036F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(334, 151).addBox(-4.15F, -1.5168F, 0.0F, 8.3F, 3.0336F, 0.0F, N), PartPose.offsetAndRotation(-11.7F, -46.975F, -23.05F, -1.4219F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(351, 151).addBox(-4.15F, -1.5168F, 0.0F, 8.3F, 3.0336F, 0.0F, N), PartPose.offsetAndRotation(11.7F, -46.975F, -23.05F, -1.7197F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(118, 85).addBox(-10.2F, -4.15F, 0.0F, 20.4F, 8.3F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -47.2F, -23.05F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(218, 178).addBox(-4.15F, -0.9724F, 0.0F, 8.3F, 1.9449F, 0.0F, N), PartPose.offsetAndRotation(-13.9F, -46.075F, -14.75F, -0.8036F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(235, 178).addBox(-4.15F, -0.9724F, 0.0F, 8.3F, 1.9449F, 0.0F, N), PartPose.offsetAndRotation(13.9F, -46.075F, -14.75F, -0.8036F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(368, 151).addBox(-4.15F, -1.5168F, 0.0F, 8.3F, 3.0336F, 0.0F, N), PartPose.offsetAndRotation(-11.7F, -46.975F, -14.75F, -1.4219F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(385, 151).addBox(-4.15F, -1.5168F, 0.0F, 8.3F, 3.0336F, 0.0F, N), PartPose.offsetAndRotation(11.7F, -46.975F, -14.75F, -1.7197F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(54, 94).addBox(-10.2F, -4.15F, 0.0F, 20.4F, 8.3F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -47.2F, -14.75F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(62, 156).addBox(-14.6F, -1.2806F, 0.0F, 29.2F, 2.5612F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -46.2F, -28.0F, -0.6747F, 0.0F, 0.0F));
        body.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(121, 156).addBox(-14.6F, -1.2806F, 0.0F, 29.2F, 2.5612F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -46.2F, -9.8F, 2.4669F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(18, 19).addBox(-15.6F, -6.6121F, 0.0F, 31.2F, 13.2242F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -38.6F, -8.6F, 3.0811F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(18, 0).addBox(-15.6F, -9.3F, 0.0F, 31.2F, 18.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -22.9F, -8.2F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(226, 176).addBox(-7.0F, -0.8944F, 0.0F, 14.0F, 1.7889F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -13.0F, 1.0F, 0.4636F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(254, 176).addBox(-7.0F, -0.8944F, 0.0F, 14.0F, 1.7889F, 0.0F, N), PartPose.offsetAndRotation(16.6F, -13.0F, 1.0F, 0.4636F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(437, 32).addBox(-8.1F, -7.0F, 0.0F, 16.2F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -21.9F, 1.0F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(470, 32).addBox(-8.1F, -7.0F, 0.0F, 16.2F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -21.9F, 1.0F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(161, 60).addBox(-7.0F, -6.5F, 0.0F, 14.0F, 13.0F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -36.5F, 1.0F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(189, 60).addBox(-7.0F, -6.5F, 0.0F, 14.0F, 13.0F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -36.5F, 1.0F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(160, 144).addBox(-7.0F, -1.5524F, 0.0F, 14.0F, 3.1048F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -44.5F, 1.0F, -0.2606F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(188, 144).addBox(-7.0F, -1.5524F, 0.0F, 14.0F, 3.1048F, 0.0F, N), PartPose.offsetAndRotation(16.6F, -44.5F, 1.0F, -0.2606F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(216, 147).addBox(-7.0F, -1.6643F, 0.0F, 14.0F, 3.3287F, 0.0F, N), PartPose.offsetAndRotation(-14.8F, -46.9F, 1.0F, -0.9995F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(244, 147).addBox(-7.0F, -1.6643F, 0.0F, 14.0F, 3.3287F, 0.0F, N), PartPose.offsetAndRotation(14.8F, -46.9F, 1.0F, -0.9995F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(310, 33).addBox(-6.7067F, -7.0F, 0.0F, 13.4134F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-6.7F, -48.1F, 1.0F, -1.5708F, 0.0F, -0.0447F));
        body.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(337, 33).addBox(-6.7067F, -7.0F, 0.0F, 13.4134F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(6.7F, -48.1F, 1.0F, -1.5708F, 0.0F, 0.0447F));
        body.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(282, 176).addBox(-7.0F, -0.8944F, 0.0F, 14.0F, 1.7889F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -13.0F, 15.0F, 0.4636F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(310, 176).addBox(-7.0F, -0.8944F, 0.0F, 14.0F, 1.7889F, 0.0F, N), PartPose.offsetAndRotation(16.6F, -13.0F, 15.0F, 0.4636F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(0, 33).addBox(-8.1F, -7.0F, 0.0F, 16.2F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -21.9F, 15.0F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(33, 33).addBox(-8.1F, -7.0F, 0.0F, 16.2F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -21.9F, 15.0F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(217, 60).addBox(-7.0F, -6.5F, 0.0F, 14.0F, 13.0F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -36.5F, 15.0F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(245, 60).addBox(-7.0F, -6.5F, 0.0F, 14.0F, 13.0F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -36.5F, 15.0F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(272, 147).addBox(-7.0F, -1.5524F, 0.0F, 14.0F, 3.1048F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -44.5F, 15.0F, -0.2606F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(300, 147).addBox(-7.0F, -1.5524F, 0.0F, 14.0F, 3.1048F, 0.0F, N), PartPose.offsetAndRotation(16.6F, -44.5F, 15.0F, -0.2606F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(328, 147).addBox(-7.0F, -1.6643F, 0.0F, 14.0F, 3.3287F, 0.0F, N), PartPose.offsetAndRotation(-14.8F, -46.9F, 15.0F, -0.9995F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(356, 147).addBox(-7.0F, -1.6643F, 0.0F, 14.0F, 3.3287F, 0.0F, N), PartPose.offsetAndRotation(14.8F, -46.9F, 15.0F, -0.9995F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(376, 33).addBox(-6.7067F, -7.0F, 0.0F, 13.4134F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-6.7F, -48.1F, 15.0F, -1.5708F, 0.0F, -0.0447F));
        body.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(403, 33).addBox(-6.7067F, -7.0F, 0.0F, 13.4134F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(6.7F, -48.1F, 15.0F, -1.5708F, 0.0F, 0.0447F));
        body.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(338, 176).addBox(-7.0F, -0.8944F, 0.0F, 14.0F, 1.7889F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -13.0F, 29.0F, 0.4636F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(366, 176).addBox(-7.0F, -0.8944F, 0.0F, 14.0F, 1.7889F, 0.0F, N), PartPose.offsetAndRotation(16.6F, -13.0F, 29.0F, 0.4636F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(66, 33).addBox(-8.1F, -7.0F, 0.0F, 16.2F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -21.9F, 29.0F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(99, 33).addBox(-8.1F, -7.0F, 0.0F, 16.2F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -21.9F, 29.0F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(273, 60).addBox(-7.0F, -6.5F, 0.0F, 14.0F, 13.0F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -36.5F, 29.0F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(301, 60).addBox(-7.0F, -6.5F, 0.0F, 14.0F, 13.0F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -36.5F, 29.0F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(384, 147).addBox(-7.0F, -1.5524F, 0.0F, 14.0F, 3.1048F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -44.5F, 29.0F, -0.2606F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(412, 147).addBox(-7.0F, -1.5524F, 0.0F, 14.0F, 3.1048F, 0.0F, N), PartPose.offsetAndRotation(16.6F, -44.5F, 29.0F, -0.2606F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(440, 147).addBox(-7.0F, -1.6643F, 0.0F, 14.0F, 3.3287F, 0.0F, N), PartPose.offsetAndRotation(-14.8F, -46.9F, 29.0F, -0.9995F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(468, 147).addBox(-7.0F, -1.6643F, 0.0F, 14.0F, 3.3287F, 0.0F, N), PartPose.offsetAndRotation(14.8F, -46.9F, 29.0F, -0.9995F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(430, 46).addBox(-6.7067F, -7.0F, 0.0F, 13.4134F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-6.7F, -48.1F, 29.0F, -1.5708F, 0.0F, -0.0447F));
        body.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(457, 46).addBox(-6.7067F, -7.0F, 0.0F, 13.4134F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(6.7F, -48.1F, 29.0F, -1.5708F, 0.0F, 0.0447F));
        body.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(394, 176).addBox(-7.0F, -0.8944F, 0.0F, 14.0F, 1.7889F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -13.0F, 43.0F, 0.4636F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(422, 176).addBox(-7.0F, -0.8944F, 0.0F, 14.0F, 1.7889F, 0.0F, N), PartPose.offsetAndRotation(16.6F, -13.0F, 43.0F, 0.4636F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(132, 33).addBox(-8.1F, -7.0F, 0.0F, 16.2F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -21.9F, 43.0F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(165, 33).addBox(-8.1F, -7.0F, 0.0F, 16.2F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -21.9F, 43.0F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(329, 60).addBox(-7.0F, -6.5F, 0.0F, 14.0F, 13.0F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -36.5F, 43.0F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(357, 60).addBox(-7.0F, -6.5F, 0.0F, 14.0F, 13.0F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -36.5F, 43.0F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(0, 148).addBox(-7.0F, -1.5524F, 0.0F, 14.0F, 3.1048F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -44.5F, 43.0F, -0.2606F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(28, 148).addBox(-7.0F, -1.5524F, 0.0F, 14.0F, 3.1048F, 0.0F, N), PartPose.offsetAndRotation(16.6F, -44.5F, 43.0F, -0.2606F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(56, 148).addBox(-7.0F, -1.6643F, 0.0F, 14.0F, 3.3287F, 0.0F, N), PartPose.offsetAndRotation(-14.8F, -46.9F, 43.0F, -0.9995F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(84, 148).addBox(-7.0F, -1.6643F, 0.0F, 14.0F, 3.3287F, 0.0F, N), PartPose.offsetAndRotation(14.8F, -46.9F, 43.0F, -0.9995F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(484, 46).addBox(-6.7067F, -7.0F, 0.0F, 13.4134F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-6.7F, -48.1F, 43.0F, -1.5708F, 0.0F, -0.0447F));
        body.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(0, 47).addBox(-6.7067F, -7.0F, 0.0F, 13.4134F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(6.7F, -48.1F, 43.0F, -1.5708F, 0.0F, 0.0447F));
        body.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(133, 47).addBox(-17.0F, -6.5F, 0.0F, 34.0F, 13.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -36.5F, 50.0F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(429, 155).addBox(-17.0F, -1.5F, 0.0F, 34.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -44.5F, 50.0F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(211, 172).addBox(-16.2F, -0.9F, 0.0F, 32.4F, 1.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -46.9F, 50.0F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(294, 124).addBox(-16.4F, -2.4083F, 0.0F, 32.8F, 4.8166F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -45.0F, 51.8F, 2.2974F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(223, 139).addBox(-18.3F, -1.8F, 0.0F, 35.0F, 3.6F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -27.7F, 51.8F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(293, 139).addBox(-18.3F, -1.8F, 0.0F, 35.0F, 3.6F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -27.7F, 51.8F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(78, 111).addBox(-16.4F, -3.467F, 0.0F, 32.8F, 6.934F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -40.5F, 55.5F, 2.5616F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(427, 139).addBox(-17.35F, -1.9F, 0.0F, 31.8F, 3.8F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -25.45F, 55.5F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(0, 140).addBox(-17.35F, -1.9F, 0.0F, 31.8F, 3.8F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -25.45F, 55.5F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(144, 111).addBox(-16.4F, -3.0806F, 0.0F, 32.8F, 6.1612F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -35.1F, 59.2F, 2.5176F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(64, 140).addBox(-14.25F, -1.8F, 0.0F, 26.0F, 3.6F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -22.75F, 59.2F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(116, 140).addBox(-14.25F, -1.8F, 0.0F, 26.0F, 3.6F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -22.75F, 59.2F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(147, 118).addBox(-16.4F, -2.5239F, 0.0F, 32.8F, 5.0478F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -30.5F, 62.4F, 2.5536F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(180, 158).addBox(-11.55F, -1.4F, 0.0F, 21.0F, 2.8F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -20.45F, 62.4F, -1.5708F, 0.0F, 1.5708F));
    }

    private static void body2(PartDefinition root) {
        PartDefinition body = root.getChild("body");
        body.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(222, 158).addBox(-11.55F, -1.4F, 0.0F, 21.0F, 2.8F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -20.45F, 62.4F, 1.5708F, 0.0F, 1.5708F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(404, 180).addBox(-13.9F, -21.1F, -53.6F, 27.8F, 0.9F, 0.0F, N)
            .texOffs(340, 172).addBox(-15.9F, -32.0F, -31.4F, 31.8F, 1.2F, 0.0F, N)
            .texOffs(282, 180).addBox(-15.4F, -32.3F, -31.4F, 30.8F, 0.3F, 0.0F, N)
            .texOffs(282, 181).addBox(-13.4F, -48.4F, -6.0F, 26.8F, 0.6F, 0.0F, N), PartPose.ZERO);
        body_detail.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(286, 178).addBox(-3.8617F, -0.9051F, 0.0F, 7.8336F, 1.2142F, 0.0F, N), PartPose.offsetAndRotation(15.65F, -21.5F, -28.3F, -2.806F, -0.8832F, 1.8216F));
        body_detail.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(302, 178).addBox(-3.9719F, -0.9051F, 0.0F, 7.8336F, 1.2142F, 0.0F, N), PartPose.offsetAndRotation(-15.65F, -21.5F, -28.3F, -2.806F, 0.8832F, -1.8216F));
        body_detail.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(52, 178).addBox(-5.8F, -0.65F, 0.0F, 11.6F, 1.3F, 0.0F, N), PartPose.offsetAndRotation(-15.65F, -31.4F, -25.6F, -0.3948F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(76, 178).addBox(-5.8F, -0.65F, 0.0F, 11.6F, 1.3F, 0.0F, N), PartPose.offsetAndRotation(15.65F, -31.4F, -25.6F, -0.3948F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(100, 178).addBox(-5.8F, -0.65F, 0.0F, 11.6F, 1.3F, 0.0F, N), PartPose.offsetAndRotation(-15.65F, -31.4F, -14.0F, -0.3948F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(124, 178).addBox(-5.8F, -0.65F, 0.0F, 11.6F, 1.3F, 0.0F, N), PartPose.offsetAndRotation(15.65F, -31.4F, -14.0F, -0.3948F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(391, 174).addBox(-6.8629F, -0.3F, -0.3F, 13.7259F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.9349F, -38.5F, -30.2F, -1.5708F, 0.2054F, 1.4963F));
        body_detail.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(420, 174).addBox(-6.863F, -0.3F, -0.3F, 13.7259F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.9349F, -38.5F, -30.2F, -1.5708F, 0.2054F, 1.6453F));
        body_detail.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(170, 176).addBox(-6.6305F, -0.3F, -0.3F, 13.2609F, 0.6F, 0.6F, NWEDU), PartPose.offsetAndRotation(14.9275F, -38.6F, -8.6F, -1.5708F, -0.0604F, 1.4963F));
        body_detail.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(198, 176).addBox(-6.6304F, -0.3F, -0.3F, 13.2609F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.9275F, -38.6F, -8.6F, -1.5708F, -0.0604F, 1.6453F));
        body_detail.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(144, 180).addBox(-1.2406F, -0.3959F, 0.0F, 2.6311F, 1.1875F, 0.0F, N), PartPose.offsetAndRotation(14.1333F, -45.7833F, -27.7333F, 1.4577F, -0.6537F, -2.3054F));
        body_detail.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(348, 178).addBox(-2.6203F, -0.8253F, 0.0F, 5.0912F, 1.2379F, 0.0F, N), PartPose.offsetAndRotation(12.6667F, -46.3833F, -27.7333F, -0.834F, 0.3197F, 0.4266F));
        body_detail.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(150, 180).addBox(-1.3905F, -0.3959F, 0.0F, 2.6311F, 1.1875F, 0.0F, N), PartPose.offsetAndRotation(-14.1333F, -45.7833F, -27.7333F, 1.4577F, 0.6537F, 2.3054F));
        body_detail.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(359, 178).addBox(-2.4709F, -0.8253F, 0.0F, 5.0912F, 1.2379F, 0.0F, N), PartPose.offsetAndRotation(-12.6667F, -46.3833F, -27.7333F, -0.834F, -0.3197F, -0.4266F));
        body_detail.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(156, 180).addBox(-1.3904F, -0.3959F, 0.0F, 2.6311F, 1.1875F, 0.0F, N), PartPose.offsetAndRotation(14.1333F, -45.7833F, -10.0667F, -1.6839F, -0.6537F, 0.8362F));
        body_detail.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(370, 178).addBox(-2.471F, -0.8253F, 0.0F, 5.0912F, 1.2379F, 0.0F, N), PartPose.offsetAndRotation(12.6667F, -46.3833F, -10.0667F, 2.3076F, 0.3197F, -2.715F));
        body_detail.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(162, 180).addBox(-1.2407F, -0.3959F, 0.0F, 2.6311F, 1.1875F, 0.0F, N), PartPose.offsetAndRotation(-14.1333F, -45.7833F, -10.0667F, -1.6839F, 0.6537F, -0.8362F));
        body_detail.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(381, 178).addBox(-2.6202F, -0.8253F, 0.0F, 5.0912F, 1.2379F, 0.0F, N), PartPose.offsetAndRotation(-12.6667F, -46.3833F, -10.0667F, 2.3076F, -0.3197F, 2.715F));
        body_detail.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(336, 181).addBox(-13.4F, -0.4F, 0.0F, 26.8F, 0.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -48.0F, 50.0F, 3.1416F, 0.0F, 3.1416F));
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(436, 84).addBox(0.0F, -21.0F, -55.0F, 11.4F, 8.0F, 1.6F, NSEU)
            .texOffs(462, 84).addBox(0.0F, -29.2F, -55.0F, 11.4F, 8.2F, 1.6F, NSE)
            .texOffs(0, 85).addBox(-11.4F, -21.0F, -55.0F, 11.4F, 8.0F, 1.6F, NSWU)
            .texOffs(26, 85).addBox(-11.4F, -29.2F, -55.0F, 11.4F, 8.2F, 1.6F, NSW)
            .texOffs(152, 103).addBox(0.0F, -21.0F, -55.3F, 10.4F, 7.0F, 0.5F, NEU)
            .texOffs(174, 103).addBox(0.0F, -28.0F, -55.3F, 10.4F, 7.0F, 0.5F, NED)
            .texOffs(196, 103).addBox(-10.4F, -21.0F, -55.3F, 10.4F, 7.0F, 0.5F, NWU)
            .texOffs(218, 103).addBox(-10.4F, -28.0F, -55.3F, 10.4F, 7.0F, 0.5F, NWD)
            .texOffs(102, 144).addBox(0.0F, -30.0F, -55.4F, 11.8F, 1.4F, 2.4F, NSEDU)
            .texOffs(131, 144).addBox(-11.8F, -30.0F, -55.4F, 11.8F, 1.4F, 2.4F, NSWDU)
            .texOffs(457, 73).addBox(12.4F, -20.2F, -53.8F, 4.6F, 8.0F, 2.2F, CubeDeformation.NONE)
            .texOffs(199, 167).addBox(12.8F, -14.8F, -54.05F, 3.8F, 2.2F, 0.65F, NWEDU)
            .texOffs(125, 152).addBox(11.0F, -24.6F, -33.6F, 1.6F, 1.8F, 1.4F, NWEDU)
            .texOffs(44, 135).addBox(16.1F, -29.8F, -47.2F, 2.6F, 2.8F, 1.2F, CubeDeformation.NONE)
            .texOffs(405, 167).addBox(16.35F, -29.6F, -46.05F, 2.1F, 2.4F, 0.15F, SE)
            .texOffs(471, 73).addBox(-17.0F, -20.2F, -53.8F, 4.6F, 8.0F, 2.2F, CubeDeformation.NONE)
            .texOffs(208, 167).addBox(-16.6F, -14.8F, -54.05F, 3.8F, 2.2F, 0.65F, NWEDU)
            .texOffs(132, 152).addBox(-13.0F, -24.6F, -33.6F, 1.6F, 1.8F, 1.4F, NEU)
            .texOffs(52, 135).addBox(-18.7F, -29.8F, -47.2F, 2.6F, 2.8F, 1.2F, CubeDeformation.NONE)
            .texOffs(415, 167).addBox(-18.45F, -29.6F, -46.05F, 2.1F, 2.4F, 0.15F, SE)
            .texOffs(180, 84).addBox(0.0F, -12.8F, -58.4F, 15.8F, 6.8F, 3.0F, NSEDU)
            .texOffs(218, 84).addBox(-15.8F, -12.8F, -58.4F, 15.8F, 6.8F, 3.0F, NSWDU)
            .texOffs(425, 124).addBox(0.0F, -6.0F, -56.6F, 14.0F, 1.4F, 3.6F, NSEDU)
            .texOffs(461, 124).addBox(-14.0F, -6.0F, -56.6F, 14.0F, 1.4F, 3.6F, NSWDU)
            .texOffs(418, 151).addBox(-3.4F, -10.0F, -58.6F, 6.8F, 3.6F, 0.3F, NWEDU)
            .texOffs(0, 152).addBox(-3.0F, -9.6F, -58.8F, 6.0F, 2.8F, 0.4F, NWEDU)
            .texOffs(502, 60).addBox(19.4F, -40.0F, -29.0F, 2.2F, 11.0F, 1.4F, CubeDeformation.NONE)
            .texOffs(62, 111).addBox(19.6F, -39.7F, -27.65F, 1.8F, 6.96F, 0.15F, SE)
            .texOffs(172, 152).addBox(19.6F, -32.3F, -27.65F, 1.8F, 3.0F, 0.15F, SE)
            .texOffs(0, 61).addBox(-21.6F, -40.0F, -29.0F, 2.2F, 11.0F, 1.4F, CubeDeformation.NONE)
            .texOffs(66, 111).addBox(-21.4F, -39.7F, -27.65F, 1.8F, 6.96F, 0.15F, SE)
            .texOffs(176, 152).addBox(-21.4F, -32.3F, -27.65F, 1.8F, 3.0F, 0.15F, SE)
            .texOffs(324, 118).addBox(0.0F, -51.15F, -21.4F, 12.5F, 0.35F, 4.8F, NSEDU)
            .texOffs(359, 118).addBox(-12.5F, -51.15F, -21.4F, 12.5F, 0.35F, 4.8F, NSWDU)
            .texOffs(342, 134).addBox(-17.4F, -12.8F, -6.8F, 7.8F, 2.4F, 2.0F, CubeDeformation.NONE)
            .texOffs(334, 143).addBox(-8.0F, -11.5F, -51.5F, 16.0F, 2.9F, 1.0F, NSDU)
            .texOffs(368, 143).addBox(-8.0F, -11.5F, -36.3571F, 16.0F, 2.9F, 1.0F, NSDU)
            .texOffs(402, 143).addBox(-8.0F, -11.5F, -21.2143F, 16.0F, 2.9F, 1.0F, NSU)
            .texOffs(436, 143).addBox(-8.0F, -11.5F, -6.0714F, 16.0F, 2.9F, 1.0F, NSDU)
            .texOffs(470, 143).addBox(-8.0F, -11.5F, 9.0714F, 16.0F, 2.9F, 1.0F, NSU)
            .texOffs(0, 144).addBox(-8.0F, -11.5F, 24.2143F, 16.0F, 2.9F, 1.0F, NSU)
            .texOffs(34, 144).addBox(-8.0F, -11.5F, 39.3571F, 16.0F, 2.9F, 1.0F, NSU)
            .texOffs(68, 144).addBox(-8.0F, -11.5F, 54.5F, 16.0F, 2.9F, 1.0F, NSU)
            .texOffs(168, 140).addBox(-11.5F, -7.9F, -38.9F, 23.0F, 1.8F, 1.8F, NSU)
            .texOffs(396, 103).addBox(9.85F, -13.95F, -9.4F, 7.5F, 7.5F, 0.0F, N)
            .texOffs(426, 103).addBox(9.85F, -13.95F, -6.95F, 7.5F, 7.5F, 0.0F, N)
            .texOffs(456, 103).addBox(9.85F, -13.95F, -1.25F, 7.5F, 7.5F, 0.0F, N)
            .texOffs(441, 60).addBox(-17.2F, -13.2F, -3.6F, 6.2F, 6.2F, 6.0F, CubeDeformation.NONE)
            .texOffs(376, 17).addBox(-14.8F, -32.0F, -31.0F, 29.6F, 15.0F, 0.6F, SDU)
            .texOffs(78, 118).addBox(-14.8F, -33.6F, -31.4F, 29.6F, 1.2F, 4.4F, CubeDeformation.NONE)
            .texOffs(360, 124).addBox(-14.8F, -32.4F, -30.2F, 29.6F, 2.2F, 2.8F, NS)
            .texOffs(363, 139).addBox(-14.8F, -30.2F, -30.2F, 29.6F, 1.6F, 2.0F, S)
            .texOffs(400, 134).addBox(5.0F, -34.6F, -29.4F, 6.0F, 1.6F, 2.7F, NSWED)
            .texOffs(399, 47).addBox(-3.6F, -23.0F, -30.0F, 7.2F, 6.0F, 7.0F, SWED)
            .texOffs(34, 103).addBox(4.3F, -24.4F, -20.5F, 7.4F, 2.4F, 5.2F, NSW)
            .texOffs(122, 73).addBox(5.6F, -22.6F, -19.4F, 4.8F, 5.6F, 5.4F, NSWD)
            .texOffs(60, 103).addBox(-11.7F, -24.4F, -20.5F, 7.4F, 2.4F, 5.2F, NSWE)
            .texOffs(143, 73).addBox(-10.4F, -22.6F, -19.4F, 4.8F, 5.6F, 5.4F, NED)
            .texOffs(256, 84).addBox(0.0F, -25.75F, -10.6F, 14.8F, 8.75F, 0.6F, NSEU)
            .texOffs(287, 84).addBox(0.0F, -34.4F, -10.6F, 14.8F, 8.65F, 0.6F, NSD)
            .texOffs(318, 84).addBox(-14.8F, -25.75F, -10.6F, 14.8F, 8.75F, 0.6F, NSU)
            .texOffs(349, 84).addBox(-14.8F, -34.4F, -10.6F, 14.8F, 8.65F, 0.6F, NSD)
            .texOffs(218, 143).addBox(-9.4F, -8.0F, 29.0F, 18.8F, 2.0F, 2.0F, CubeDeformation.NONE)
            .texOffs(436, 73).addBox(-2.6F, -9.4F, 27.4F, 5.2F, 4.8F, 5.2F, NSWEU)
            .texOffs(480, 158).addBox(0.0F, -47.6F, -7.0F, 14.0F, 1.2F, 1.6F, NSEDU)
            .texOffs(0, 159).addBox(-14.0F, -47.6F, -7.0F, 14.0F, 1.2F, 1.6F, NSWDU)
            .texOffs(0, 125).addBox(0.0F, -13.4F, 63.2F, 14.6F, 2.4F, 2.6F, SEDU)
            .texOffs(294, 129).addBox(-14.6F, -13.4F, 63.2F, 14.6F, 2.4F, 2.6F, SWDU)
            .texOffs(381, 167).addBox(14.7F, -23.6F, 64.2F, 2.0F, 2.2F, 0.7F, SWEDU)
            .texOffs(393, 167).addBox(-16.7F, -23.6F, 64.2F, 2.0F, 2.2F, 0.7F, SWEDU)
            .texOffs(433, 151).addBox(-3.4F, -10.7F, 65.6F, 6.8F, 3.4F, 0.3F, CubeDeformation.NONE)
            .texOffs(13, 152).addBox(-3.0F, -10.3F, 65.7F, 6.0F, 2.6F, 0.4F, SWEDU)
            .texOffs(466, 60).addBox(9.6F, -13.6F, 40.4F, 8.2F, 11.6F, 0.5F, NSWEU)
            .texOffs(484, 60).addBox(-17.8F, -13.6F, 40.4F, 8.2F, 11.6F, 0.5F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(437, 17).addBox(-12.0696F, -9.3058F, 0.0F, 23.4009F, 14.4168F, 0.0F, N), PartPose.offsetAndRotation(14.8527F, -35.9665F, -19.5667F, 1.5708F, -1.5621F, -1.6453F));
        trim.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(214, 18).addBox(-11.3313F, -9.3058F, 0.0F, 23.4009F, 14.4168F, 0.0F, N), PartPose.offsetAndRotation(-14.8527F, -35.9665F, -19.5667F, 1.5708F, 1.5621F, 1.6453F));
        trim.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(252, 73).addBox(-6.8F, -5.2145F, 0.0F, 13.6F, 10.4289F, 0.0F, N), PartPose.offsetAndRotation(14.908F, -38.5851F, -20.2F, -0.0745F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(280, 73).addBox(-6.8F, -5.2145F, 0.0F, 13.6F, 10.4289F, 0.0F, N), PartPose.offsetAndRotation(-14.908F, -38.5851F, -20.2F, -0.0745F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(81, 19).addBox(-14.8149F, -6.8447F, 0.0F, 29.6299F, 13.6894F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -38.4755F, -30.0825F, -0.206F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(141, 19).addBox(-14.8F, -6.6122F, 0.0F, 29.6F, 13.2242F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -38.5927F, -8.7198F, 3.0811F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(81, 0).addBox(-14.1F, -9.2F, 0.0F, 28.2F, 18.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -45.05F, -18.9F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(95, 94).addBox(-9.4F, -4.4085F, 0.0F, 18.8F, 8.8172F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -38.9938F, -8.7748F, 3.0792F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(367, 47).addBox(0.0F, 19.75F, -14.0F, 15.0F, 11.25F, 0.8F, SEU)
            .texOffs(65, 60).addBox(0.0F, 8.4F, -14.0F, 15.0F, 11.35F, 0.8F, NSED)
            .texOffs(97, 60).addBox(-15.0F, 19.75F, -14.0F, 15.0F, 11.25F, 0.8F, SWU)
            .texOffs(129, 60).addBox(-15.0F, 8.4F, -14.0F, 15.0F, 11.35F, 0.8F, NSWD)
            .texOffs(432, 0).addBox(13.6F, 13.0F, -8.5F, 4.6F, 15.4F, 0.9F, CubeDeformation.NONE)
            .texOffs(456, 0).addBox(13.6F, 13.0F, -12.3F, 3.8F, 15.4F, 0.9F, CubeDeformation.NONE)
            .texOffs(444, 0).addBox(-18.2F, 13.0F, -8.5F, 4.6F, 15.4F, 0.9F, CubeDeformation.NONE)
            .texOffs(466, 0).addBox(-17.4F, 13.0F, -12.3F, 3.8F, 15.4F, 0.9F, CubeDeformation.NONE)
            .texOffs(333, 167).addBox(8.9F, 26.0F, -47.2F, 2.2F, 2.2F, 0.8F, NSWEU)
            .texOffs(339, 167).addBox(3.9F, 26.0F, -47.2F, 2.2F, 2.2F, 0.8F, NSWEU)
            .texOffs(345, 167).addBox(-1.1F, 26.0F, -47.2F, 2.2F, 2.2F, 0.8F, NSWEU)
            .texOffs(351, 167).addBox(-6.1F, 26.0F, -47.2F, 2.2F, 2.2F, 0.8F, NSWEU)
            .texOffs(357, 167).addBox(-11.1F, 26.0F, -47.2F, 2.2F, 2.2F, 0.8F, CubeDeformation.NONE)
            .texOffs(274, 111).addBox(0.0F, 16.2F, -48.6F, 12.6F, 5.6F, 0.8F, NSEDU)
            .texOffs(301, 111).addBox(-12.6F, 16.2F, -48.6F, 12.6F, 5.6F, 0.8F, NSWDU)
            .texOffs(352, 73).addBox(5.0F, 20.5F, -17.0F, 9.8F, 9.9F, 0.6F, NSU)
            .texOffs(373, 73).addBox(5.0F, 10.4F, -17.0F, 9.8F, 10.1F, 0.6F, NSD)
            .texOffs(308, 73).addBox(-5.0F, 20.5F, -17.0F, 10.0F, 9.9F, 0.6F, NSU)
            .texOffs(330, 73).addBox(-5.0F, 10.4F, -17.0F, 10.0F, 10.1F, 0.6F, N)
            .texOffs(394, 73).addBox(-14.8F, 20.5F, -17.0F, 9.8F, 9.9F, 0.6F, NSU)
            .texOffs(415, 73).addBox(-14.8F, 10.4F, -17.0F, 9.8F, 10.1F, 0.6F, NSD)
            .texOffs(485, 73).addBox(-1.8F, -33.4F, -8.6F, 3.6F, 6.8F, 3.2F, SWEDU)
            .texOffs(331, 18).addBox(7.0F, -37.0F, -8.5F, 2.0F, 14.0F, 0.5F, CubeDeformation.NONE)
            .texOffs(170, 84).addBox(7.0F, -35.2F, -9.1F, 2.0F, 10.4F, 0.5F, CubeDeformation.NONE)
            .texOffs(52, 111).addBox(7.0F, -33.4F, -9.7F, 2.0F, 6.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(336, 18).addBox(-9.0F, -37.0F, -8.5F, 2.0F, 14.0F, 0.5F, CubeDeformation.NONE)
            .texOffs(175, 84).addBox(-9.0F, -35.2F, -9.1F, 2.0F, 10.4F, 0.5F, CubeDeformation.NONE)
            .texOffs(57, 111).addBox(-9.0F, -33.4F, -9.7F, 2.0F, 6.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(95, 73).addBox(-6.0F, -18.0F, -49.2F, 12.0F, 10.0F, 1.2F, CubeDeformation.NONE)
            .texOffs(261, 18).addBox(0.0F, -64.0F, -11.4F, 16.6F, 13.6F, 0.8F, NSEDU)
            .texOffs(296, 18).addBox(-16.6F, -64.0F, -11.4F, 16.6F, 13.6F, 0.8F, NSWDU)
            .texOffs(262, 124).addBox(11.0F, -67.4F, -8.6F, 6.8F, 5.0F, 1.0F, CubeDeformation.NONE)
            .texOffs(24, 135).addBox(11.1F, -50.1F, -47.6F, 3.8F, 3.8F, 1.0F, CubeDeformation.NONE)
            .texOffs(278, 124).addBox(-17.8F, -67.4F, -8.6F, 6.8F, 5.0F, 1.0F, CubeDeformation.NONE)
            .texOffs(34, 135).addBox(-14.9F, -50.1F, -47.6F, 3.8F, 3.8F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(488, 84).addBox(-1.4F, -3.4F, -1.2F, 2.8F, 6.8F, 2.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(17.0F, -9.4F, -55.8F, 0.0F, -0.3142F, 0.0F));
        trim.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(262, 151).addBox(-45.0F, -28.0F, -12.6F, 9.0F, 3.4F, 0.5F, CubeDeformation.NONE)
            .texOffs(0, 95).addBox(-28.6F, -14.0F, -14.6F, 15.8F, 7.2F, 0.8F, NSEU)
            .texOffs(281, 151).addBox(-45.0F, -28.0F, 12.1F, 9.0F, 3.4F, 0.5F, NSWDU)
            .texOffs(0, 103).addBox(-28.6F, -14.0F, 13.8F, 15.8F, 7.2F, 0.8F, NSWEU)
            .texOffs(329, 129).addBox(-52.0F, -11.8F, -8.7F, 13.5F, 3.4F, 1.4F, NSWDU)
            .texOffs(359, 129).addBox(-38.5F, -11.8F, -8.7F, 13.5F, 3.4F, 1.4F, NSDU)
            .texOffs(389, 129).addBox(-25.0F, -11.8F, -8.7F, 13.5F, 3.4F, 1.4F, NSU)
            .texOffs(419, 129).addBox(-11.5F, -11.8F, -8.7F, 13.5F, 3.4F, 1.4F, NSDU)
            .texOffs(449, 129).addBox(2.0F, -11.8F, -8.7F, 13.5F, 3.4F, 1.4F, NSU)
            .texOffs(479, 129).addBox(15.5F, -11.8F, -8.7F, 13.5F, 3.4F, 1.4F, NSDU)
            .texOffs(0, 130).addBox(29.0F, -11.8F, -8.7F, 13.5F, 3.4F, 1.4F, NSDU)
            .texOffs(30, 130).addBox(42.5F, -11.8F, -8.7F, 13.5F, 3.4F, 1.4F, NSEU)
            .texOffs(60, 130).addBox(-52.0F, -11.8F, 7.3F, 13.5F, 3.4F, 1.4F, NSWU)
            .texOffs(90, 130).addBox(-38.5F, -11.8F, 7.3F, 13.5F, 3.4F, 1.4F, NSDU)
            .texOffs(120, 130).addBox(-25.0F, -11.8F, 7.3F, 13.5F, 3.4F, 1.4F, NSU)
            .texOffs(150, 130).addBox(-11.5F, -11.8F, 7.3F, 13.5F, 3.4F, 1.4F, NSDU)
            .texOffs(180, 130).addBox(2.0F, -11.8F, 7.3F, 13.5F, 3.4F, 1.4F, NSU)
            .texOffs(210, 130).addBox(15.5F, -11.8F, 7.3F, 13.5F, 3.4F, 1.4F, NSU)
            .texOffs(240, 130).addBox(29.0F, -11.8F, 7.3F, 13.5F, 3.4F, 1.4F, NSU)
            .texOffs(270, 134).addBox(42.5F, -11.8F, 7.3F, 13.5F, 3.4F, 1.4F, NSEU)
            .texOffs(448, 151).addBox(-21.2F, -26.55F, -12.0F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(462, 151).addBox(-21.2F, -26.55F, -5.0F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(476, 151).addBox(-21.2F, -26.55F, 4.0F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(490, 151).addBox(-21.2F, -26.55F, 11.0F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(343, 94).addBox(-28.0F, -25.0F, 14.5F, 7.75F, 7.6F, 0.5F, N)
            .texOffs(360, 94).addBox(-20.25F, -25.0F, 14.5F, 7.85F, 7.6F, 0.5F, NEU)
            .texOffs(377, 94).addBox(-28.0F, -32.6F, 14.5F, 7.75F, 7.6F, 0.5F, NSD)
            .texOffs(394, 94).addBox(-20.25F, -32.6F, 14.5F, 7.85F, 7.6F, 0.5F, NED)
            .texOffs(411, 94).addBox(-28.0F, -25.0F, -15.0F, 7.75F, 7.6F, 0.5F, S)
            .texOffs(428, 94).addBox(-20.25F, -25.0F, -15.0F, 7.85F, 7.6F, 0.5F, SU)
            .texOffs(445, 94).addBox(-28.0F, -32.6F, -15.0F, 7.75F, 7.6F, 0.5F, NSD)
            .texOffs(462, 94).addBox(-20.25F, -32.6F, -15.0F, 7.85F, 7.6F, 0.5F, NSED)
            .texOffs(369, 167).addBox(-26.8F, -20.6F, 14.3F, 2.4F, 2.4F, 0.3F, NED)
            .texOffs(375, 167).addBox(-26.8F, -20.6F, -14.6F, 2.4F, 2.4F, 0.3F, SED)
            .texOffs(264, 158).addBox(-4.0F, -20.2F, 16.8F, 17.25F, 2.2F, 0.45F, NSDU)
            .texOffs(300, 158).addBox(13.25F, -20.2F, 16.8F, 17.5F, 2.2F, 0.45F, NSDU)
            .texOffs(336, 158).addBox(30.75F, -20.2F, 16.8F, 17.25F, 2.2F, 0.45F, NSDU)
            .texOffs(372, 158).addBox(-4.0F, -20.2F, -17.25F, 17.25F, 2.2F, 0.45F, NSDU)
            .texOffs(408, 158).addBox(13.25F, -20.2F, -17.25F, 17.5F, 2.2F, 0.45F, NSDU)
            .texOffs(444, 158).addBox(30.75F, -20.2F, -17.25F, 17.25F, 2.2F, 0.45F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(252, 180).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(5.0F, -48.2F, -14.0F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(499, 84).addBox(-1.4F, -3.4F, -1.2F, 2.8F, 6.8F, 2.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(-17.0F, -9.4F, -55.8F, 0.0F, 0.3142F, 0.0F));
        trim.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(258, 180).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-5.0F, -48.2F, -14.0F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(430, 167).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -13.0F, -5.8F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(435, 167).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -51.0F, -5.8F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(96, 159).addBox(-7.0F, -1.6F, -0.6627F, 14.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-16.6F, -38.0F, -5.8F, -1.1781F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(127, 159).addBox(-7.0F, -1.6F, -0.6627F, 14.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-16.6F, -38.0F, -5.8F, -0.3927F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(158, 161).addBox(-7.0F, -1.6F, -0.6627F, 14.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-16.6F, -38.0F, -5.8F, 0.3927F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(189, 161).addBox(-7.0F, -1.6F, -0.6627F, 14.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-16.6F, -38.0F, -5.8F, 1.1781F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(220, 161).addBox(-7.0F, -1.6F, -0.6627F, 14.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-16.6F, -38.0F, -5.8F, 1.9635F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(251, 161).addBox(-7.0F, -1.6F, -0.6627F, 14.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-16.6F, -38.0F, -5.8F, 2.7489F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(282, 161).addBox(-7.0F, -1.6F, -0.6627F, 14.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-16.6F, -38.0F, -5.8F, -2.7489F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(313, 161).addBox(-7.0F, -1.6F, -0.6627F, 14.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-16.6F, -38.0F, -5.8F, -1.9635F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(139, 152).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -31.0F, -5.8F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(146, 152).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -45.0F, -5.8F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(440, 167).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -50.8059F, -5.8484F, 1.3265F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(445, 167).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -52.9406F, -5.3162F, -1.8151F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(450, 111).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSWDU), PartPose.offsetAndRotation(14.6F, -7.0F, -38.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(450, 111).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(14.6F, -7.0F, -38.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(450, 111).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(14.6F, -7.0F, -38.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(450, 111).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, SDU), PartPose.offsetAndRotation(14.6F, -7.0F, -38.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(450, 111).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, SDU), PartPose.offsetAndRotation(14.6F, -7.0F, -38.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(450, 111).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(14.6F, -7.0F, -38.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(450, 111).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(14.6F, -7.0F, -38.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(450, 111).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSEDU), PartPose.offsetAndRotation(14.6F, -7.0F, -38.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(280, 0).addBox(-8.9F, -8.9F, 0.0F, 17.8F, 17.8F, 0.0F, N), PartPose.offsetAndRotation(11.6F, -7.0F, -38.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(450, 111).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSWDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -38.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(450, 111).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -38.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(450, 111).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -38.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(450, 111).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, SDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -38.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(450, 111).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -38.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(450, 111).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -38.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(450, 111).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -38.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(450, 111).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSEDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -38.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(316, 0).addBox(-8.9F, -8.9F, 0.0F, 17.8F, 17.8F, 0.0F, N), PartPose.offsetAndRotation(-11.6F, -7.0F, -38.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(394, 118).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, 0.2618F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(421, 118).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, 0.7854F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(448, 118).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, 1.309F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(475, 118).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, 1.8326F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(0, 119).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, 2.3562F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(27, 119).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, 2.8798F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(54, 124).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, -2.8798F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(81, 124).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, -2.3562F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(108, 124).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, -1.8326F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(135, 124).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, -1.309F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(162, 124).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, -0.7854F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(189, 124).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, -0.2618F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(411, 103).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(13.6F, -10.2F, 2.0F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(67, 135).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, 0.2618F));
        trim.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(73, 135).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, 0.7854F));
        trim.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(79, 135).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, 1.309F));
        trim.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(85, 135).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, 1.8326F));
        trim.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(91, 135).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, 2.3562F));
        trim.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(97, 135).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, 2.8798F));
        trim.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(103, 135).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, -2.8798F));
        trim.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(109, 135).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, -2.3562F));
        trim.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(115, 135).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, -1.8326F));
        trim.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(121, 135).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, -1.309F));
        trim.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(127, 135).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, -0.7854F));
        trim.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(133, 135).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, -0.2618F));
        trim.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(441, 103).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(13.6F, -10.2F, -6.15F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(145, 135).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, 0.7854F));
        trim.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(151, 135).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, 1.309F));
        trim.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(157, 135).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, 1.8326F));
        trim.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(163, 135).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, 2.3562F));
        trim.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(169, 135).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, 2.8798F));
        trim.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(175, 135).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, -2.8798F));
        trim.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(181, 135).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, -2.3562F));
        trim.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(187, 135).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, -1.8326F));
        trim.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(193, 135).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, -1.309F));
        trim.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(199, 135).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, -0.7854F));
        trim.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(471, 103).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(13.6F, -10.2F, -0.45F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(245, 180).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(13.6F, -14.2F, -7.4F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(363, 167).addBox(7.0F, -31.4F, -24.35F, 2.0F, 1.6F, 0.75F, NSWED), PartPose.offsetAndRotation(0.0F, -13.0098F, 10.6835F, 0.4363F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(252, 94).addBox(-3.9F, -3.35F, -0.7F, 7.8F, 6.7F, 1.4F, NWU), PartPose.offsetAndRotation(8.0F, -25.1F, -18.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(27, 47).addBox(4.2F, -37.0F, -15.7F, 7.6F, 11.6F, 1.4F, NWED)
            .texOffs(499, 73).addBox(11.0F, -35.0F, -16.5F, 1.0F, 8.4F, 2.0F, NWED)
            .texOffs(505, 73).addBox(4.0F, -35.0F, -16.5F, 1.0F, 8.4F, 2.0F, NWED)
            .texOffs(0, 135).addBox(5.9F, -41.3F, -15.9F, 4.2F, 2.7F, 1.5F, NWEDU)
            .texOffs(46, 47).addBox(-11.8F, -37.0F, -15.7F, 7.6F, 11.6F, 1.4F, NWED)
            .texOffs(0, 74).addBox(-5.0F, -35.0F, -16.5F, 1.0F, 8.4F, 2.0F, NWED)
            .texOffs(164, 84).addBox(-12.0F, -35.0F, -16.5F, 1.0F, 8.4F, 2.0F, NWED)
            .texOffs(12, 135).addBox(-10.1F, -41.3F, -15.9F, 4.2F, 2.7F, 1.5F, NWEDU), PartPose.offsetAndRotation(0.0F, 2.6052F, -5.6131F, -0.2094F, 0.0F, 0.0F));
    }

    private static void trim2(PartDefinition root) {
        PartDefinition trim = root.getChild("trim");
        trim.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(218, 151).addBox(-3.8F, -0.2F, -1.6F, 7.6F, 0.4F, 3.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(7.0F, -43.0F, -26.4F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(271, 94).addBox(-3.9F, -3.35F, -0.7F, 7.8F, 6.7F, 1.4F, NWEU), PartPose.offsetAndRotation(-8.0F, -25.1F, -18.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(240, 151).addBox(-3.8F, -0.2F, -1.6F, 7.6F, 0.4F, 3.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(-7.0F, -43.0F, -26.4F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(496, 94).addBox(-2.1061F, -4.1F, -9.5F, 4.2122F, 8.2F, 0.2F, NSWDU), PartPose.offsetAndRotation(12.7F, -7.0F, 30.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(496, 94).addBox(-2.1061F, -4.1F, -9.5F, 4.2122F, 8.2F, 0.2F, NSD), PartPose.offsetAndRotation(12.7F, -7.0F, 30.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(496, 94).addBox(-2.1061F, -4.1F, -9.5F, 4.2122F, 8.2F, 0.2F, NSD), PartPose.offsetAndRotation(12.7F, -7.0F, 30.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(496, 94).addBox(-2.1061F, -4.1F, -9.5F, 4.2122F, 8.2F, 0.2F, SD), PartPose.offsetAndRotation(12.7F, -7.0F, 30.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(496, 94).addBox(-2.1061F, -4.1F, -9.5F, 4.2122F, 8.2F, 0.2F, SD), PartPose.offsetAndRotation(12.7F, -7.0F, 30.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(496, 94).addBox(-2.1061F, -4.1F, -9.5F, 4.2122F, 8.2F, 0.2F, NSD), PartPose.offsetAndRotation(12.7F, -7.0F, 30.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(496, 94).addBox(-2.1061F, -4.1F, -9.5F, 4.2122F, 8.2F, 0.2F, NSD), PartPose.offsetAndRotation(12.7F, -7.0F, 30.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(496, 94).addBox(-2.1061F, -4.1F, -9.5F, 4.2122F, 8.2F, 0.2F, NSEDU), PartPose.offsetAndRotation(12.7F, -7.0F, 30.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(138, 0).addBox(-9.3F, -9.3F, 0.0F, 18.6F, 18.6F, 0.0F, N), PartPose.offsetAndRotation(8.6F, -7.0F, 30.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(496, 94).addBox(-2.1061F, -4.1F, -9.5F, 4.2122F, 8.2F, 0.2F, NSWDU), PartPose.offsetAndRotation(-12.7F, -7.0F, 30.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(496, 94).addBox(-2.1061F, -4.1F, -9.5F, 4.2122F, 8.2F, 0.2F, NSU), PartPose.offsetAndRotation(-12.7F, -7.0F, 30.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(496, 94).addBox(-2.1061F, -4.1F, -9.5F, 4.2122F, 8.2F, 0.2F, NSU), PartPose.offsetAndRotation(-12.7F, -7.0F, 30.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(496, 94).addBox(-2.1061F, -4.1F, -9.5F, 4.2122F, 8.2F, 0.2F, SU), PartPose.offsetAndRotation(-12.7F, -7.0F, 30.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(496, 94).addBox(-2.1061F, -4.1F, -9.5F, 4.2122F, 8.2F, 0.2F, SU), PartPose.offsetAndRotation(-12.7F, -7.0F, 30.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(496, 94).addBox(-2.1061F, -4.1F, -9.5F, 4.2122F, 8.2F, 0.2F, NSU), PartPose.offsetAndRotation(-12.7F, -7.0F, 30.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(496, 94).addBox(-2.1061F, -4.1F, -9.5F, 4.2122F, 8.2F, 0.2F, NSU), PartPose.offsetAndRotation(-12.7F, -7.0F, 30.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(496, 94).addBox(-2.1061F, -4.1F, -9.5F, 4.2122F, 8.2F, 0.2F, NSEDU), PartPose.offsetAndRotation(-12.7F, -7.0F, 30.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(176, 0).addBox(-9.3F, -9.3F, 0.0F, 18.6F, 18.6F, 0.0F, N), PartPose.offsetAndRotation(-8.6F, -7.0F, 30.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(385, 60).addBox(-6.8F, -6.2F, 0.0F, 13.6F, 12.4F, 0.0F, N), PartPose.offsetAndRotation(17.12F, -36.8F, 3.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(289, 47).addBox(-8.1F, -6.2F, 0.0F, 16.2F, 12.4F, 0.0F, N), PartPose.offsetAndRotation(17.12F, -36.8F, 17.9F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(201, 47).addBox(-10.95F, -6.2F, 0.0F, 21.9F, 12.4F, 0.0F, N), PartPose.offsetAndRotation(17.12F, -36.8F, 36.95F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(413, 60).addBox(-6.8F, -6.2F, 0.0F, 13.6F, 12.4F, 0.0F, N), PartPose.offsetAndRotation(-17.12F, -36.8F, 3.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(322, 47).addBox(-8.1F, -6.2F, 0.0F, 16.2F, 12.4F, 0.0F, N), PartPose.offsetAndRotation(-17.12F, -36.8F, 17.9F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(245, 47).addBox(-10.95F, -6.2F, 0.0F, 21.9F, 12.4F, 0.0F, N), PartPose.offsetAndRotation(-17.12F, -36.8F, 36.95F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(214, 0).addBox(-16.4F, -8.9067F, 0.0F, 32.8F, 17.8135F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -19.2F, 57.3F, 2.6378F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(164, 73).addBox(0.0F, -1.4F, -3.7F, 14.4F, 2.8F, 7.4F, NSEU)
            .texOffs(208, 73).addBox(-14.4F, -1.4F, -3.7F, 14.4F, 2.8F, 7.4F, NSWU), PartPose.offsetAndRotation(0.0F, -24.0F, 57.7F, 0.4887F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(320, 103).addBox(-2.6F, -1.9F, -2.0F, 5.2F, 3.8F, 4.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(9.0F, -13.3F, 60.6F, -0.1745F, -0.3491F, 0.0F));
        trim.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(339, 103).addBox(-2.6F, -1.9F, -2.0F, 5.2F, 3.8F, 4.0F, NSWED), PartPose.offsetAndRotation(3.0F, -13.1F, 61.0F, 0.2443F, 0.4887F, 0.0F));
        trim.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(358, 103).addBox(-2.6F, -1.9F, -2.0F, 5.2F, 3.8F, 4.0F, NSWED), PartPose.offsetAndRotation(-4.0F, -13.5F, 60.4F, -0.4189F, -0.8378F, 0.0F));
        trim.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(377, 103).addBox(-2.6F, -1.9F, -2.0F, 5.2F, 3.8F, 4.0F, NSWED), PartPose.offsetAndRotation(-10.0F, -13.1F, 61.0F, -0.1047F, -0.2094F, 0.0F));
        trim.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(380, 84).addBox(-7.0F, -5.0F, 0.0F, 14.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(17.12F, -19.0F, 57.0F, -1.5708F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(112, 148).addBox(-5.5218F, -1.0F, -1.0F, 11.0436F, 2.0F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(17.8F, -32.5F, 57.2F, -1.5708F, -0.6181F, 1.5708F));
        trim.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(166, 148).addBox(-5.4818F, -1.0F, -1.0F, 10.9636F, 2.0F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(17.8F, -32.5F, 57.2F, -2.3562F, -0.6181F, 1.5708F));
        trim.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(408, 84).addBox(-7.0F, -5.0F, 0.0F, 14.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-17.12F, -19.0F, 57.0F, 1.5708F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(139, 148).addBox(-5.5218F, -1.0F, -1.0F, 11.0436F, 2.0F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-17.8F, -32.5F, 57.2F, -1.5708F, -0.6181F, 1.5708F));
        trim.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(192, 151).addBox(-5.4818F, -1.0F, -1.0F, 10.9636F, 2.0F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-17.8F, -32.5F, 57.2F, -2.3562F, -0.6181F, 1.5708F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(93, 165).addBox(-2.2F, -31.2F, -55.0F, 4.4F, 1.2F, 1.4F, NSWED)
            .texOffs(507, 164).addBox(9.3F, -7.0F, -59.2F, 1.0F, 0.8F, 1.4F, NWEDU)
            .texOffs(201, 180).addBox(9.3F, -6.2F, -59.2F, 1.0F, 0.8F, 0.6F, NSWEU)
            .texOffs(410, 167).addBox(-10.3F, -7.0F, -59.2F, 1.0F, 0.8F, 1.4F, NWEDU)
            .texOffs(205, 180).addBox(-10.3F, -6.2F, -59.2F, 1.0F, 0.8F, 0.6F, NSWEU)
            .texOffs(0, 182).addBox(0.0F, -11.7F, -58.6F, 9.0F, 0.7F, 0.3F, NEDU)
            .texOffs(19, 182).addBox(-9.0F, -11.7F, -58.6F, 9.0F, 0.7F, 0.3F, NWDU)
            .texOffs(0, 174).addBox(-13.4F, -32.2F, -32.4F, 26.8F, 0.45F, 1.2F, NWEDU)
            .texOffs(344, 180).addBox(-14.8F, -32.0F, -27.5F, 29.6F, 0.4F, 0.22F, SD)
            .texOffs(168, 180).addBox(12.3F, -31.75F, -27.5F, 2.2F, 1.1F, 0.35F, SWD)
            .texOffs(174, 180).addBox(-14.5F, -31.75F, -27.5F, 2.2F, 1.1F, 0.35F, SED)
            .texOffs(180, 180).addBox(-4.7F, -31.75F, -27.5F, 2.2F, 1.1F, 0.35F, SWED)
            .texOffs(392, 178).addBox(-10.6F, -30.1F, -28.3F, 5.2F, 1.2F, 0.3F, SWE)
            .texOffs(460, 167).addBox(-4.0F, -30.0F, -22.4F, 1.2F, 1.4F, 1.2F, NSWED)
            .texOffs(465, 167).addBox(-14.6F, -24.5F, -23.6F, 0.5F, 0.5F, 1.6F, NSED)
            .texOffs(470, 167).addBox(14.1F, -24.5F, -23.6F, 0.5F, 0.5F, 1.6F, SWD)
            .texOffs(476, 0).addBox(-17.7F, -28.5F, -5.4F, 1.1F, 15.1F, 1.4F, NSWEU)
            .texOffs(482, 0).addBox(-17.7F, -43.4F, -5.4F, 1.1F, 14.9F, 1.4F, NSWED)
            .texOffs(488, 0).addBox(16.6F, -28.5F, -5.4F, 1.1F, 15.1F, 1.4F, NSWEU)
            .texOffs(494, 0).addBox(16.6F, -43.4F, -5.4F, 1.1F, 14.9F, 1.4F, NSWED)
            .texOffs(500, 0).addBox(-17.7F, -28.5F, 48.0F, 1.1F, 15.1F, 1.4F, NSWEU)
            .texOffs(506, 0).addBox(-17.7F, -43.4F, 48.0F, 1.1F, 14.9F, 1.4F, NSWED)
            .texOffs(364, 17).addBox(16.6F, -28.5F, 48.0F, 1.1F, 15.1F, 1.4F, NSWEU)
            .texOffs(370, 17).addBox(16.6F, -43.4F, 48.0F, 1.1F, 14.9F, 1.4F, NSWED)
            .texOffs(352, 0).addBox(-17.7F, -29.4F, 7.0F, 1.1F, 16.0F, 1.4F, NSWEU)
            .texOffs(358, 0).addBox(16.6F, -29.4F, 7.0F, 1.1F, 16.0F, 1.4F, CubeDeformation.NONE)
            .texOffs(484, 17).addBox(-17.7F, -29.4F, 18.6F, 1.1F, 12.6F, 1.4F, NSWEU)
            .texOffs(490, 17).addBox(16.6F, -29.4F, 18.6F, 1.1F, 12.6F, 1.4F, CubeDeformation.NONE)
            .texOffs(496, 17).addBox(-17.7F, -29.4F, 40.0F, 1.1F, 12.6F, 1.4F, NSWEU)
            .texOffs(502, 17).addBox(16.6F, -29.4F, 40.0F, 1.1F, 12.6F, 1.4F, CubeDeformation.NONE)
            .texOffs(0, 176).addBox(0.0F, -13.2F, 65.7F, 14.0F, 1.2F, 0.3F, SEDU)
            .texOffs(29, 176).addBox(-14.0F, -13.2F, 65.7F, 14.0F, 1.2F, 0.3F, SWDU)
            .texOffs(252, 178).addBox(9.6F, -3.4F, 40.85F, 8.2F, 1.4F, 0.25F, SWEDU)
            .texOffs(269, 178).addBox(-17.8F, -3.4F, 40.85F, 8.2F, 1.4F, 0.25F, SWEDU), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(333, 174).addBox(-6.863F, -0.42F, -0.3F, 13.7259F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.5166F, -38.4553F, -29.85F, -1.5708F, 0.2054F, 1.4963F));
        trim_detail.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(362, 174).addBox(-6.8629F, -0.42F, -0.3F, 13.7259F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.5166F, -38.4553F, -29.85F, -1.5708F, 0.2054F, 1.6453F));
        trim_detail.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(58, 176).addBox(-6.6304F, -0.42F, -0.3F, 13.2609F, 0.84F, 0.6F, SEDU), PartPose.offsetAndRotation(14.5091F, -38.5553F, -8.95F, -1.5708F, -0.0604F, 1.4963F));
        trim_detail.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(86, 176).addBox(-6.6305F, -0.42F, -0.3F, 13.2609F, 0.84F, 0.6F, NEDU), PartPose.offsetAndRotation(-14.5091F, -38.5553F, -8.95F, -1.5708F, -0.0604F, 1.6453F));
        trim_detail.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(213, 174).addBox(-6.8629F, -0.24F, -0.5F, 13.7259F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(13.9149F, -38.5F, -30.2F, -1.5708F, 0.2054F, 1.4963F));
        trim_detail.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(243, 174).addBox(-6.863F, -0.24F, -0.5F, 13.7259F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-13.9149F, -38.5F, -30.2F, -1.5708F, 0.2054F, 1.6453F));
        trim_detail.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(449, 174).addBox(-6.6305F, -0.24F, -0.5F, 13.2609F, 0.48F, 1.0F, SWEDU), PartPose.offsetAndRotation(13.9075F, -38.6F, -8.6F, -1.5708F, -0.0604F, 1.4963F));
        trim_detail.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(478, 174).addBox(-6.6304F, -0.24F, -0.5F, 13.2609F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-13.9075F, -38.6F, -8.6F, -1.5708F, -0.0604F, 1.6453F));
        trim_detail.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(460, 180).addBox(-10.3F, -0.25F, -0.25F, 20.6F, 0.5F, 0.5F, SWEDU), PartPose.offsetAndRotation(15.6475F, -32.7074F, -19.7F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(390, 181).addBox(-10.3F, -0.25F, -0.25F, 20.6F, 0.5F, 0.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(-15.6475F, -32.7074F, -19.7F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(57, 174).addBox(-9.7F, -0.3F, -0.3F, 19.4F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.8293F, -45.0149F, -18.9F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(97, 174).addBox(-9.7F, -0.3F, -0.3F, 19.4F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.8293F, -45.0149F, -18.9F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(364, 34).addBox(-0.4F, -13.2F, -0.3F, 0.8F, 12.6F, 0.6F, NSWED), PartPose.offsetAndRotation(0.0F, -31.8F, -31.6F, 0.2059F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(56, 182).addBox(-2.0785F, -0.22F, -0.22F, 4.1569F, 0.44F, 0.44F, NSEDU), PartPose.offsetAndRotation(17.0F, -25.4F, -46.0F, -1.5708F, -0.1937F, 1.7682F));
        trim_detail.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(137, 174).addBox(-9.0022F, -0.3F, -0.3F, 18.0044F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(16.7F, -28.0F, -30.2F, -1.5708F, 0.0222F, 1.5708F));
        trim_detail.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(0, 178).addBox(-6.0F, -0.3F, -0.3F, 12.0F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(16.6F, -24.0F, -10.4F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(459, 111).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, 0.5236F));
        trim_detail.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(462, 111).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(465, 111).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, 2.618F));
        trim_detail.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(468, 111).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, -2.618F));
        trim_detail.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(471, 111).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(474, 111).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, -0.5236F));
        trim_detail.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(66, 182).addBox(-2.0785F, -0.22F, -0.22F, 4.1569F, 0.44F, 0.44F, NSEDU), PartPose.offsetAndRotation(-17.0F, -25.4F, -46.0F, -1.5708F, -0.1937F, 1.3734F));
        trim_detail.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(175, 174).addBox(-9.0022F, -0.3F, -0.3F, 18.0044F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-16.7F, -28.0F, -30.2F, -1.5708F, 0.0222F, 1.5708F));
        trim_detail.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(26, 178).addBox(-6.0F, -0.3F, -0.3F, 12.0F, 0.6F, 0.6F, SWEDU), PartPose.offsetAndRotation(-16.6F, -24.0F, -10.4F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(477, 111).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(-5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, 0.5236F));
        trim_detail.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(480, 111).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(-5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(483, 111).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(-5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, 2.618F));
        trim_detail.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(486, 111).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(-5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, -2.618F));
        trim_detail.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(489, 111).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(-5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(492, 111).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(-5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, -0.5236F));
        trim_detail.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(186, 180).addBox(-15.8F, -29.15F, -15.87F, 2.2F, 1.1F, 0.08F, N)
            .texOffs(76, 182).addBox(-16.0F, -29.05F, -16.4F, 2.8F, 0.5F, 0.45F, NWEDU)
            .texOffs(191, 180).addBox(-15.8F, -29.15F, 15.83F, 2.2F, 1.1F, 0.08F, SU)
            .texOffs(83, 182).addBox(-16.0F, -29.05F, 15.95F, 2.8F, 0.5F, 0.45F, SWEDU)
            .texOffs(344, 161).addBox(-4.0F, -30.4F, 16.6F, 13.0F, 1.2F, 1.0F, NSDU)
            .texOffs(372, 161).addBox(9.0F, -30.4F, 16.6F, 13.0F, 1.2F, 1.0F, NSDU)
            .texOffs(400, 161).addBox(22.0F, -30.4F, 16.6F, 13.0F, 1.2F, 1.0F, NSDU)
            .texOffs(428, 161).addBox(35.0F, -30.4F, 16.6F, 13.0F, 1.2F, 1.0F, NSDU)
            .texOffs(456, 161).addBox(-4.0F, -30.4F, -17.6F, 13.0F, 1.2F, 1.0F, NSDU)
            .texOffs(484, 161).addBox(9.0F, -30.4F, -17.6F, 13.0F, 1.2F, 1.0F, NSDU)
            .texOffs(0, 162).addBox(22.0F, -30.4F, -17.6F, 13.0F, 1.2F, 1.0F, NSDU)
            .texOffs(28, 162).addBox(35.0F, -30.4F, -17.6F, 13.0F, 1.2F, 1.0F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(413, 178).addBox(-1.8248F, -0.3F, -0.3F, 3.6497F, 0.6F, 0.6F, NSDU), PartPose.offsetAndRotation(17.6F, -30.54F, -27.9F, -3.1416F, -0.1651F, 3.1416F));
        trim_detail.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(422, 178).addBox(-1.8248F, -0.3F, -0.3F, 3.6497F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(17.6F, -37.8F, -27.9F, -3.1416F, -0.1651F, 3.1416F));
        trim_detail.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(431, 178).addBox(-1.8248F, -0.3F, -0.3F, 3.6497F, 0.6F, 0.6F, NSDU), PartPose.offsetAndRotation(-17.6F, -30.54F, -27.9F, 0.0F, -0.1651F, 0.0F));
        trim_detail.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(440, 178).addBox(-1.8248F, -0.3F, -0.3F, 3.6497F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(-17.6F, -37.8F, -27.9F, 0.0F, -0.1651F, 0.0F));
        trim_detail.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(420, 167).addBox(-11.4F, 18.0F, -47.8F, 1.4F, 2.0F, 1.0F, WEDU)
            .texOffs(425, 167).addBox(10.0F, 18.0F, -47.8F, 1.4F, 2.0F, 1.0F, WEDU)
            .texOffs(70, 111).addBox(-14.6F, 17.2F, -22.8F, 1.2F, 6.6F, 0.8F, NEU)
            .texOffs(74, 111).addBox(13.4F, 17.2F, -22.8F, 1.2F, 6.6F, 0.8F, NW), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(472, 181).addBox(-5.8138F, -0.18F, -0.18F, 11.6276F, 0.36F, 0.36F, NSWDU), PartPose.offsetAndRotation(-13.4F, -52.2F, -11.0F, -1.5708F, 0.0689F, 1.5708F));
        trim_detail.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(38, 182).addBox(-4.3186F, -0.18F, -0.18F, 8.6371F, 0.36F, 0.36F, NSWDU), PartPose.offsetAndRotation(13.4F, -50.7F, -11.0F, -1.5708F, 0.0928F, 1.5708F));
        trim_detail.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(0, 168).addBox(-19.0F, -1.0F, -0.4142F, 38.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-16.6F, -32.0F, -5.8F, -1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(0, 170).addBox(-19.0F, -1.0F, -0.4142F, 38.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-16.6F, -32.0F, -5.8F, -0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(78, 170).addBox(-19.0F, -1.0F, -0.4142F, 38.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-16.6F, -32.0F, -5.8F, 0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(156, 170).addBox(-19.0F, -1.0F, -0.4142F, 38.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-16.6F, -32.0F, -5.8F, 1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(234, 170).addBox(-19.0F, -1.0F, -0.4142F, 38.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-16.6F, -32.0F, -5.8F, 1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(312, 170).addBox(-19.0F, -1.0F, -0.4142F, 38.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-16.6F, -32.0F, -5.8F, 2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(390, 170).addBox(-19.0F, -1.0F, -0.4142F, 38.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-16.6F, -32.0F, -5.8F, -2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(0, 172).addBox(-19.0F, -1.0F, -0.4142F, 38.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-16.6F, -32.0F, -5.8F, -1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(277, 167).addBox(-1.1F, -1.1F, -0.4556F, 2.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-16.6F, -51.8733F, -5.5823F, -1.1781F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(284, 167).addBox(-1.1F, -1.1F, -0.4556F, 2.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-16.6F, -51.8733F, -5.5823F, -0.3927F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(291, 167).addBox(-1.1F, -1.1F, -0.4556F, 2.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-16.6F, -51.8733F, -5.5823F, 0.3927F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(298, 167).addBox(-1.1F, -1.1F, -0.4556F, 2.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-16.6F, -51.8733F, -5.5823F, 1.1781F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(305, 167).addBox(-1.1F, -1.1F, -0.4556F, 2.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-16.6F, -51.8733F, -5.5823F, 1.9635F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(312, 167).addBox(-1.1F, -1.1F, -0.4556F, 2.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-16.6F, -51.8733F, -5.5823F, 2.7489F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(319, 167).addBox(-1.1F, -1.1F, -0.4556F, 2.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-16.6F, -51.8733F, -5.5823F, -2.7489F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(326, 167).addBox(-1.1F, -1.1F, -0.4556F, 2.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-16.6F, -51.8733F, -5.5823F, -1.9635F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(196, 180).addBox(-17.2F, -53.08F, -6.4F, 1.2F, 0.28F, 1.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -0.1118F, -12.5103F, -0.2443F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(182, 155).addBox(-44.0F, -0.55F, -0.55F, 88.0F, 1.1F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -9.0F, 2.0F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(209, 180).addBox(-0.3728F, -0.9F, -0.4F, 0.7456F, 0.9F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -13.8F, -7.4F, -1.5708F, 0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(213, 180).addBox(-0.3728F, -0.9F, -0.4F, 0.7456F, 0.9F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -13.8F, -7.4F, -1.5708F, 1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(217, 180).addBox(-0.3728F, -0.9F, -0.4F, 0.7456F, 0.9F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -13.8F, -7.4F, 1.5708F, 1.1781F, 3.1416F));
        trim_detail.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(221, 180).addBox(-0.3728F, -0.9F, -0.4F, 0.7456F, 0.9F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -13.8F, -7.4F, 1.5708F, 0.3927F, 3.1416F));
        trim_detail.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(225, 180).addBox(-0.3728F, -0.9F, -0.4F, 0.7456F, 0.9F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -13.8F, -7.4F, 1.5708F, -0.3927F, -3.1416F));
        trim_detail.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(229, 180).addBox(-0.3728F, -0.9F, -0.4F, 0.7456F, 0.9F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -13.8F, -7.4F, 1.5708F, -1.1781F, -3.1416F));
        trim_detail.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(233, 180).addBox(-0.3728F, -0.9F, -0.4F, 0.7456F, 0.9F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -13.8F, -7.4F, -1.5708F, -1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(237, 180).addBox(-0.3728F, -0.9F, -0.4F, 0.7456F, 0.9F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -13.8F, -7.4F, -1.5708F, -0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(505, 178).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, 0.4174F, -0.131F, 0.2864F));
        trim_detail.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(505, 178).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, 0.2675F, -0.3489F, 0.8951F));
        trim_detail.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(505, 178).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(505, 178).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, -0.2675F, -0.3489F, 2.2465F));
        trim_detail.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(505, 178).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, SU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, -0.4174F, -0.131F, 2.8552F));
        trim_detail.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(505, 178).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, -0.4174F, 0.131F, -2.8552F));
        trim_detail.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(505, 178).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, -0.2675F, 0.3489F, -2.2465F));
        trim_detail.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(505, 178).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(505, 178).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, 0.2675F, 0.3489F, -0.8951F));
        trim_detail.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(505, 178).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, 0.4174F, 0.131F, -0.2864F));
        trim_detail.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(180, 152).addBox(7.65F, -34.1F, -24.12F, 0.7F, 3.1F, 0.24F, NSW), PartPose.offsetAndRotation(-22.6F, -47.9933F, -5.6296F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(180, 152).addBox(7.65F, -34.1F, -24.12F, 0.7F, 3.1F, 0.24F, NSE), PartPose.offsetAndRotation(38.6F, -33.4924F, 1.1323F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(180, 152).addBox(7.65F, -34.1F, -24.12F, 0.7F, 3.1F, 0.24F, SWE), PartPose.offsetAndRotation(16.0F, -68.4759F, -15.1807F, -0.4363F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(403, 178).addBox(-28.0F, -31.1F, -8.5F, 3.7F, 1.0F, 1.0F, NSD), PartPose.offsetAndRotation(0.0F, -13.0098F, 10.6835F, 1.5708F, -1.1345F, -1.5708F));
        trim_detail.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(90, 182).addBox(8.4F, -30.75F, -25.6F, 2.0F, 0.25F, 0.3F, SED)
            .texOffs(95, 182).addBox(5.6F, -30.75F, -25.6F, 2.0F, 0.25F, 0.3F, SWD), PartPose.offsetAndRotation(0.0F, -13.0098F, 10.6835F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(261, 180).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(9.6F, -18.4F, -29.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(264, 180).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWD), PartPose.offsetAndRotation(8.0F, -18.4F, -29.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(267, 180).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SED), PartPose.offsetAndRotation(6.4F, -18.4F, -29.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(496, 181).addBox(-3.6069F, -0.25F, -0.25F, 7.2139F, 0.5F, 0.5F, NSDU), PartPose.offsetAndRotation(-3.0F, -25.9F, -23.6F, 1.3178F, 0.5225F, 1.4425F));
        trim_detail.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(318, 178).addBox(5.0F, -37.7F, -15.5F, 6.0F, 0.7F, 1.1F, NWED)
            .texOffs(272, 180).addBox(8.9F, -39.0F, -15.1F, 0.4F, 1.4F, 0.4F, NWE)
            .texOffs(274, 180).addBox(6.7F, -39.0F, -15.1F, 0.4F, 1.4F, 0.4F, NWE)
            .texOffs(510, 84).addBox(11.7F, -37.5F, -14.3F, 0.8F, 9.5F, 0.15F, NWED)
            .texOffs(333, 178).addBox(-11.0F, -37.7F, -15.5F, 6.0F, 0.7F, 1.1F, NWED)
            .texOffs(276, 180).addBox(-7.1F, -39.0F, -15.1F, 0.4F, 1.4F, 0.4F, NWE)
            .texOffs(278, 180).addBox(-9.3F, -39.0F, -15.1F, 0.4F, 1.4F, 0.4F, NWE)
            .texOffs(52, 85).addBox(-12.5F, -37.5F, -14.3F, 0.8F, 9.5F, 0.15F, NWED), PartPose.offsetAndRotation(0.0F, 2.6052F, -5.6131F, -0.2094F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(457, 178).addBox(-1.2178F, -9.8F, -0.6F, 2.4355F, 0.75F, 1.2F, NSWDU), PartPose.offsetAndRotation(17.0F, -7.0F, 30.0F, 1.5708F, -0.2109F, -1.5708F));
        trim_detail.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(465, 178).addBox(-1.2178F, -9.8F, -0.6F, 2.4355F, 0.75F, 1.2F, NSDU), PartPose.offsetAndRotation(17.0F, -7.0F, 30.0F, 1.5708F, -0.4581F, -1.5708F));
        trim_detail.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(473, 178).addBox(-1.2178F, -9.8F, -0.6F, 2.4355F, 0.75F, 1.2F, NSDU), PartPose.offsetAndRotation(17.0F, -7.0F, 30.0F, 1.5708F, -0.7054F, -1.5708F));
        trim_detail.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(481, 178).addBox(-1.2178F, -9.8F, -0.6F, 2.4355F, 0.75F, 1.2F, NSDU), PartPose.offsetAndRotation(17.0F, -7.0F, 30.0F, 1.5708F, -0.9527F, -1.5708F));
        trim_detail.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(489, 178).addBox(-1.2178F, -9.8F, -0.6F, 2.4355F, 0.75F, 1.2F, NSDU), PartPose.offsetAndRotation(17.0F, -7.0F, 30.0F, 1.5708F, -1.1999F, -1.5708F));
        trim_detail.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(497, 178).addBox(-1.2178F, -9.8F, -0.6F, 2.4355F, 0.75F, 1.2F, NSDU), PartPose.offsetAndRotation(17.0F, -7.0F, 30.0F, 1.5708F, -1.4472F, -1.5708F));
        trim_detail.addOrReplaceChild("r394", CubeListBuilder.create()
            .texOffs(0, 180).addBox(-1.2178F, -9.8F, -0.6F, 2.4355F, 0.75F, 1.2F, NSDU), PartPose.offsetAndRotation(17.0F, -7.0F, 30.0F, -1.5708F, -1.4472F, 1.5708F));
        trim_detail.addOrReplaceChild("r395", CubeListBuilder.create()
            .texOffs(8, 180).addBox(-1.2178F, -9.8F, -0.6F, 2.4355F, 0.75F, 1.2F, NSDU), PartPose.offsetAndRotation(17.0F, -7.0F, 30.0F, -1.5708F, -1.1999F, 1.5708F));
        trim_detail.addOrReplaceChild("r396", CubeListBuilder.create()
            .texOffs(16, 180).addBox(-1.2178F, -9.8F, -0.6F, 2.4355F, 0.75F, 1.2F, NSDU), PartPose.offsetAndRotation(17.0F, -7.0F, 30.0F, -1.5708F, -0.9527F, 1.5708F));
        trim_detail.addOrReplaceChild("r397", CubeListBuilder.create()
            .texOffs(24, 180).addBox(-1.2178F, -9.8F, -0.6F, 2.4355F, 0.75F, 1.2F, NSDU), PartPose.offsetAndRotation(17.0F, -7.0F, 30.0F, -1.5708F, -0.7054F, 1.5708F));
        trim_detail.addOrReplaceChild("r398", CubeListBuilder.create()
            .texOffs(32, 180).addBox(-1.2178F, -9.8F, -0.6F, 2.4355F, 0.75F, 1.2F, NSDU), PartPose.offsetAndRotation(17.0F, -7.0F, 30.0F, -1.5708F, -0.4581F, 1.5708F));
        trim_detail.addOrReplaceChild("r399", CubeListBuilder.create()
            .texOffs(40, 180).addBox(-1.2178F, -9.8F, -0.6F, 2.4355F, 0.75F, 1.2F, NSEDU), PartPose.offsetAndRotation(17.0F, -7.0F, 30.0F, -1.5708F, -0.2109F, 1.5708F));
    }

    private static void trim3(PartDefinition root) {
        PartDefinition trim_detail = root.getChild("trim").getChild("detail");
        trim_detail.addOrReplaceChild("r400", CubeListBuilder.create()
            .texOffs(48, 180).addBox(-1.2178F, -9.8F, -0.6F, 2.4355F, 0.75F, 1.2F, NSWDU), PartPose.offsetAndRotation(-17.0F, -7.0F, 30.0F, 1.5708F, -0.2109F, -1.5708F));
        trim_detail.addOrReplaceChild("r401", CubeListBuilder.create()
            .texOffs(56, 180).addBox(-1.2178F, -9.8F, -0.6F, 2.4355F, 0.75F, 1.2F, NSDU), PartPose.offsetAndRotation(-17.0F, -7.0F, 30.0F, 1.5708F, -0.4581F, -1.5708F));
        trim_detail.addOrReplaceChild("r402", CubeListBuilder.create()
            .texOffs(64, 180).addBox(-1.2178F, -9.8F, -0.6F, 2.4355F, 0.75F, 1.2F, NSDU), PartPose.offsetAndRotation(-17.0F, -7.0F, 30.0F, 1.5708F, -0.7054F, -1.5708F));
        trim_detail.addOrReplaceChild("r403", CubeListBuilder.create()
            .texOffs(72, 180).addBox(-1.2178F, -9.8F, -0.6F, 2.4355F, 0.75F, 1.2F, NSDU), PartPose.offsetAndRotation(-17.0F, -7.0F, 30.0F, 1.5708F, -0.9527F, -1.5708F));
        trim_detail.addOrReplaceChild("r404", CubeListBuilder.create()
            .texOffs(80, 180).addBox(-1.2178F, -9.8F, -0.6F, 2.4355F, 0.75F, 1.2F, NSDU), PartPose.offsetAndRotation(-17.0F, -7.0F, 30.0F, 1.5708F, -1.1999F, -1.5708F));
        trim_detail.addOrReplaceChild("r405", CubeListBuilder.create()
            .texOffs(88, 180).addBox(-1.2178F, -9.8F, -0.6F, 2.4355F, 0.75F, 1.2F, NSDU), PartPose.offsetAndRotation(-17.0F, -7.0F, 30.0F, 1.5708F, -1.4472F, -1.5708F));
        trim_detail.addOrReplaceChild("r406", CubeListBuilder.create()
            .texOffs(96, 180).addBox(-1.2178F, -9.8F, -0.6F, 2.4355F, 0.75F, 1.2F, NSDU), PartPose.offsetAndRotation(-17.0F, -7.0F, 30.0F, -1.5708F, -1.4472F, 1.5708F));
        trim_detail.addOrReplaceChild("r407", CubeListBuilder.create()
            .texOffs(104, 180).addBox(-1.2178F, -9.8F, -0.6F, 2.4355F, 0.75F, 1.2F, NSDU), PartPose.offsetAndRotation(-17.0F, -7.0F, 30.0F, -1.5708F, -1.1999F, 1.5708F));
        trim_detail.addOrReplaceChild("r408", CubeListBuilder.create()
            .texOffs(112, 180).addBox(-1.2178F, -9.8F, -0.6F, 2.4355F, 0.75F, 1.2F, NSDU), PartPose.offsetAndRotation(-17.0F, -7.0F, 30.0F, -1.5708F, -0.9527F, 1.5708F));
        trim_detail.addOrReplaceChild("r409", CubeListBuilder.create()
            .texOffs(120, 180).addBox(-1.2178F, -9.8F, -0.6F, 2.4355F, 0.75F, 1.2F, NSDU), PartPose.offsetAndRotation(-17.0F, -7.0F, 30.0F, -1.5708F, -0.7054F, 1.5708F));
        trim_detail.addOrReplaceChild("r410", CubeListBuilder.create()
            .texOffs(128, 180).addBox(-1.2178F, -9.8F, -0.6F, 2.4355F, 0.75F, 1.2F, NSDU), PartPose.offsetAndRotation(-17.0F, -7.0F, 30.0F, -1.5708F, -0.4581F, 1.5708F));
        trim_detail.addOrReplaceChild("r411", CubeListBuilder.create()
            .texOffs(136, 180).addBox(-1.2178F, -9.8F, -0.6F, 2.4355F, 0.75F, 1.2F, NSEDU), PartPose.offsetAndRotation(-17.0F, -7.0F, 30.0F, -1.5708F, -0.2109F, 1.5708F));
        trim_detail.addOrReplaceChild("r412", CubeListBuilder.create()
            .texOffs(117, 165).addBox(-2.4083F, -0.55F, -0.55F, 4.8166F, 1.1F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(16.8F, -44.8F, 51.8F, -1.5708F, 0.8442F, -1.5708F));
        trim_detail.addOrReplaceChild("r413", CubeListBuilder.create()
            .texOffs(129, 165).addBox(-2.4083F, -0.55F, -0.55F, 4.8166F, 1.1F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(-16.8F, -44.8F, 51.8F, -1.5708F, 0.8442F, -1.5708F));
        trim_detail.addOrReplaceChild("r414", CubeListBuilder.create()
            .texOffs(298, 164).addBox(-3.467F, -0.55F, -0.55F, 6.934F, 1.1F, 1.1F, NSEDU), PartPose.offsetAndRotation(16.8F, -40.3F, 55.5F, -1.5708F, 0.58F, -1.5708F));
        trim_detail.addOrReplaceChild("r415", CubeListBuilder.create()
            .texOffs(315, 164).addBox(-3.467F, -0.55F, -0.55F, 6.934F, 1.1F, 1.1F, NSEDU), PartPose.offsetAndRotation(-16.8F, -40.3F, 55.5F, -1.5708F, 0.58F, -1.5708F));
        trim_detail.addOrReplaceChild("r416", CubeListBuilder.create()
            .texOffs(492, 164).addBox(-3.0806F, -0.55F, -0.55F, 6.1612F, 1.1F, 1.1F, NSDU), PartPose.offsetAndRotation(16.8F, -34.9F, 59.2F, -1.5708F, 0.624F, -1.5708F));
        trim_detail.addOrReplaceChild("r417", CubeListBuilder.create()
            .texOffs(0, 165).addBox(-3.0806F, -0.55F, -0.55F, 6.1612F, 1.1F, 1.1F, NSDU), PartPose.offsetAndRotation(-16.8F, -34.9F, 59.2F, -1.5708F, 0.624F, -1.5708F));
        trim_detail.addOrReplaceChild("r418", CubeListBuilder.create()
            .texOffs(67, 165).addBox(-2.5239F, -0.55F, -0.55F, 5.0478F, 1.1F, 1.1F, NSWDU), PartPose.offsetAndRotation(16.8F, -30.3F, 62.4F, -1.5708F, 0.588F, -1.5708F));
        trim_detail.addOrReplaceChild("r419", CubeListBuilder.create()
            .texOffs(80, 165).addBox(-2.5239F, -0.55F, -0.55F, 5.0478F, 1.1F, 1.1F, NSWDU), PartPose.offsetAndRotation(-16.8F, -30.3F, 62.4F, -1.5708F, 0.588F, -1.5708F));
        trim_detail.addOrReplaceChild("r420", CubeListBuilder.create()
            .texOffs(32, 159).addBox(0.0F, -0.5F, -0.6F, 14.4F, 1.0F, 1.2F, NSEDU)
            .texOffs(64, 159).addBox(-14.4F, -0.5F, -0.6F, 14.4F, 1.0F, 1.2F, SWDU), PartPose.offsetAndRotation(0.0F, -22.3F, 61.0F, 0.4887F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r421", CubeListBuilder.create()
            .texOffs(480, 167).addBox(-0.6F, -2.8F, -0.6F, 1.2F, 1.0F, 1.2F, SWED), PartPose.offsetAndRotation(9.0F, -13.2F, 60.6F, -0.1745F, -0.3491F, 0.0F));
        trim_detail.addOrReplaceChild("r422", CubeListBuilder.create()
            .texOffs(485, 167).addBox(-0.6F, -2.8F, -0.6F, 1.2F, 1.0F, 1.2F, SWED), PartPose.offsetAndRotation(3.0F, -13.0F, 61.0F, 0.2443F, 0.4887F, 0.0F));
        trim_detail.addOrReplaceChild("r423", CubeListBuilder.create()
            .texOffs(490, 167).addBox(-0.6F, -2.8F, -0.6F, 1.2F, 1.0F, 1.2F, NSWED), PartPose.offsetAndRotation(-4.0F, -13.4F, 60.4F, -0.4189F, -0.8378F, 0.0F));
        trim_detail.addOrReplaceChild("r424", CubeListBuilder.create()
            .texOffs(495, 167).addBox(-0.6F, -2.8F, -0.6F, 1.2F, 1.0F, 1.2F, SWED), PartPose.offsetAndRotation(-10.0F, -13.0F, 61.0F, -0.1047F, -0.2094F, 0.0F));
        trim_detail.addOrReplaceChild("r425", CubeListBuilder.create()
            .texOffs(194, 164).addBox(-3.8833F, -0.55F, -0.55F, 7.7666F, 1.1F, 1.1F, NWDU), PartPose.offsetAndRotation(17.8F, -40.2F, 51.8F, -1.5708F, -0.6023F, 1.5708F));
        trim_detail.addOrReplaceChild("r426", CubeListBuilder.create()
            .texOffs(273, 174).addBox(-7.0859F, -0.4F, -0.4F, 14.1718F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(17.6F, -29.0F, 63.1F, -1.5708F, -0.1559F, 1.5708F));
        trim_detail.addOrReplaceChild("r427", CubeListBuilder.create()
            .texOffs(212, 164).addBox(-3.8833F, -0.55F, -0.55F, 7.7666F, 1.1F, 1.1F, NSWDU), PartPose.offsetAndRotation(-17.8F, -40.2F, 51.8F, -1.5708F, -0.6023F, 1.5708F));
        trim_detail.addOrReplaceChild("r428", CubeListBuilder.create()
            .texOffs(303, 174).addBox(-7.0859F, -0.4F, -0.4F, 14.1718F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(-17.6F, -29.0F, 63.1F, -1.5708F, -0.1559F, 1.5708F));
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create()
            .texOffs(502, 111).addBox(12.8F, -19.7F, -54.1F, 3.8F, 4.5F, 0.7F, NWEDU)
            .texOffs(233, 167).addBox(10.0F, -10.6F, -58.8F, 3.2F, 2.2F, 0.6F, NWEDU)
            .texOffs(502, 117).addBox(-16.6F, -19.7F, -54.1F, 3.8F, 4.5F, 0.7F, NWEDU)
            .texOffs(241, 167).addBox(-13.2F, -10.6F, -58.8F, 3.2F, 2.2F, 0.6F, NWEDU)
            .texOffs(504, 151).addBox(9.1F, -47.9F, -28.5F, 1.8F, 1.3F, 2.1F, CubeDeformation.NONE)
            .texOffs(79, 152).addBox(4.1F, -47.9F, -28.5F, 1.8F, 1.3F, 2.1F, CubeDeformation.NONE)
            .texOffs(87, 152).addBox(-0.9F, -47.9F, -28.5F, 1.8F, 1.3F, 2.1F, CubeDeformation.NONE)
            .texOffs(95, 152).addBox(-5.9F, -47.9F, -28.5F, 1.8F, 1.3F, 2.1F, CubeDeformation.NONE)
            .texOffs(103, 152).addBox(-10.9F, -47.9F, -28.5F, 1.8F, 1.3F, 2.1F, CubeDeformation.NONE)
            .texOffs(105, 165).addBox(5.4F, -34.3F, -27.05F, 5.2F, 2.4F, 0.4F, SWE)
            .texOffs(48, 152).addBox(-2.3F, -33.9F, -27.4F, 4.6F, 2.9F, 0.5F, NSWED)
            .texOffs(211, 135).addBox(14.7F, -21.0F, 64.2F, 2.0F, 4.0F, 0.7F, SWEDU)
            .texOffs(387, 167).addBox(14.7F, -16.6F, 64.2F, 2.0F, 2.2F, 0.7F, SWEDU)
            .texOffs(424, 111).addBox(11.4F, -50.2F, 46.6F, 3.2F, 2.8F, 3.2F, NSWED)
            .texOffs(217, 135).addBox(-16.7F, -21.0F, 64.2F, 2.0F, 4.0F, 0.7F, SWEDU)
            .texOffs(399, 167).addBox(-16.7F, -16.6F, 64.2F, 2.0F, 2.2F, 0.7F, SWEDU)
            .texOffs(437, 111).addBox(-14.6F, -50.2F, 46.6F, 3.2F, 2.8F, 3.2F, NSWED), PartPose.offset(0.0F, 24.0F, 0.0F));
        lights.addOrReplaceChild("r429", CubeListBuilder.create()
            .texOffs(486, 103).addBox(8.12F, 16.4F, -50.8F, 3.76F, 5.2F, 2.2F, NWEDU)
            .texOffs(499, 103).addBox(4.12F, 16.4F, -50.8F, 3.76F, 5.2F, 2.2F, NWEDU)
            .texOffs(0, 111).addBox(0.12F, 16.4F, -50.8F, 3.76F, 5.2F, 2.2F, NWEDU)
            .texOffs(13, 111).addBox(-3.88F, 16.4F, -50.8F, 3.76F, 5.2F, 2.2F, NWEDU)
            .texOffs(26, 111).addBox(-7.88F, 16.4F, -50.8F, 3.76F, 5.2F, 2.2F, NWEDU)
            .texOffs(39, 111).addBox(-11.88F, 16.4F, -50.8F, 3.76F, 5.2F, 2.2F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        PartDefinition lights_detail = lights.addOrReplaceChild("detail", CubeListBuilder.create(), PartPose.ZERO);
        lights_detail.addOrReplaceChild("r430", CubeListBuilder.create()
            .texOffs(504, 176).addBox(-47.4F, -20.6F, -18.3F, 3.0F, 1.2F, 0.65F, CubeDeformation.NONE)
            .texOffs(449, 178).addBox(-47.4F, -20.6F, 17.7F, 3.0F, 1.2F, 0.65F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
    }

    private static void signalL(PartDefinition root) {
        root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(26, 152).addBox(12.67F, -14.93F, -54.18F, 4.06F, 2.46F, 0.91F, CubeDeformation.NONE)
            .texOffs(153, 152).addBox(14.57F, -23.73F, 64.07F, 2.26F, 2.46F, 0.96F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void signalR(PartDefinition root) {
        root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(37, 152).addBox(-16.73F, -14.93F, -54.18F, 4.06F, 2.46F, 0.91F, CubeDeformation.NONE)
            .texOffs(160, 152).addBox(-16.83F, -23.73F, 64.07F, 2.26F, 2.46F, 0.96F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void wheelFl(PartDefinition root) {
        PartDefinition wheel_fl = root.addOrReplaceChild("wheel_fl", CubeListBuilder.create()
            .texOffs(270, 180).addBox(1.8172F, -1.6955F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(270, 180).addBox(1.8172F, -0.8499F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(270, 180).addBox(1.8172F, 0.3459F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(270, 180).addBox(1.8172F, 1.1915F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(270, 180).addBox(1.8172F, 1.1915F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(270, 180).addBox(1.8172F, 0.3459F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(270, 180).addBox(1.8172F, -0.8499F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(270, 180).addBox(1.8172F, -1.6955F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offset(14.5F, 17.0F, -38.0F));
        wheel_fl.addOrReplaceChild("r431", CubeListBuilder.create()
            .texOffs(502, 123).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_fl.addOrReplaceChild("r432", CubeListBuilder.create()
            .texOffs(502, 123).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_fl.addOrReplaceChild("r433", CubeListBuilder.create()
            .texOffs(502, 123).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r434", CubeListBuilder.create()
            .texOffs(502, 123).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_fl.addOrReplaceChild("r435", CubeListBuilder.create()
            .texOffs(502, 123).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_fl.addOrReplaceChild("r436", CubeListBuilder.create()
            .texOffs(502, 123).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_fl.addOrReplaceChild("r437", CubeListBuilder.create()
            .texOffs(502, 123).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_fl.addOrReplaceChild("r438", CubeListBuilder.create()
            .texOffs(502, 123).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r439", CubeListBuilder.create()
            .texOffs(502, 123).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_fl.addOrReplaceChild("r440", CubeListBuilder.create()
            .texOffs(502, 123).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_fl.addOrReplaceChild("r441", CubeListBuilder.create()
            .texOffs(502, 123).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_fl.addOrReplaceChild("r442", CubeListBuilder.create()
            .texOffs(502, 123).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_fl.addOrReplaceChild("r443", CubeListBuilder.create()
            .texOffs(502, 123).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r444", CubeListBuilder.create()
            .texOffs(502, 123).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_fl.addOrReplaceChild("r445", CubeListBuilder.create()
            .texOffs(502, 123).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_fl.addOrReplaceChild("r446", CubeListBuilder.create()
            .texOffs(502, 123).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_fl.addOrReplaceChild("r447", CubeListBuilder.create()
            .texOffs(502, 123).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_fl.addOrReplaceChild("r448", CubeListBuilder.create()
            .texOffs(502, 123).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r449", CubeListBuilder.create()
            .texOffs(502, 123).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_fl.addOrReplaceChild("r450", CubeListBuilder.create()
            .texOffs(502, 123).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_fl.addOrReplaceChild("r451", CubeListBuilder.create()
            .texOffs(198, 33).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(2.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r452", CubeListBuilder.create()
            .texOffs(226, 33).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-2.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r453", CubeListBuilder.create()
            .texOffs(450, 167).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r454", CubeListBuilder.create()
            .texOffs(450, 167).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r455", CubeListBuilder.create()
            .texOffs(450, 167).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r456", CubeListBuilder.create()
            .texOffs(450, 167).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r457", CubeListBuilder.create()
            .texOffs(450, 167).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r458", CubeListBuilder.create()
            .texOffs(450, 167).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r459", CubeListBuilder.create()
            .texOffs(450, 167).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r460", CubeListBuilder.create()
            .texOffs(450, 167).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r461", CubeListBuilder.create()
            .texOffs(450, 167).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r462", CubeListBuilder.create()
            .texOffs(450, 167).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r463", CubeListBuilder.create()
            .texOffs(450, 167).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r464", CubeListBuilder.create()
            .texOffs(450, 167).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r465", CubeListBuilder.create()
            .texOffs(450, 167).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r466", CubeListBuilder.create()
            .texOffs(450, 167).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r467", CubeListBuilder.create()
            .texOffs(450, 167).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r468", CubeListBuilder.create()
            .texOffs(450, 167).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r469", CubeListBuilder.create()
            .texOffs(290, 94).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(1.8672F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r470", CubeListBuilder.create()
            .texOffs(326, 94).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(0.7672F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r471", CubeListBuilder.create()
            .texOffs(455, 167).addBox(-38.868F, -7.868F, -16.6472F, 1.736F, 1.736F, 0.48F, NWEDU), PartPose.offsetAndRotation(-14.5F, 7.0F, 38.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r472", CubeListBuilder.create()
            .texOffs(500, 167).addBox(-0.38F, -0.6076F, -0.6076F, 0.4F, 1.2152F, 1.2152F, NEDU), PartPose.offsetAndRotation(2.1472F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelFr(PartDefinition root) {
        PartDefinition wheel_fr = root.addOrReplaceChild("wheel_fr", CubeListBuilder.create(), PartPose.offset(-14.5F, 17.0F, -38.0F));
        wheel_fr.addOrReplaceChild("r473", CubeListBuilder.create()
            .texOffs(502, 123).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_fr.addOrReplaceChild("r474", CubeListBuilder.create()
            .texOffs(502, 123).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_fr.addOrReplaceChild("r475", CubeListBuilder.create()
            .texOffs(502, 123).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r476", CubeListBuilder.create()
            .texOffs(502, 123).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_fr.addOrReplaceChild("r477", CubeListBuilder.create()
            .texOffs(502, 123).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_fr.addOrReplaceChild("r478", CubeListBuilder.create()
            .texOffs(502, 123).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_fr.addOrReplaceChild("r479", CubeListBuilder.create()
            .texOffs(502, 123).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_fr.addOrReplaceChild("r480", CubeListBuilder.create()
            .texOffs(502, 123).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r481", CubeListBuilder.create()
            .texOffs(502, 123).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_fr.addOrReplaceChild("r482", CubeListBuilder.create()
            .texOffs(502, 123).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_fr.addOrReplaceChild("r483", CubeListBuilder.create()
            .texOffs(502, 123).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_fr.addOrReplaceChild("r484", CubeListBuilder.create()
            .texOffs(502, 123).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_fr.addOrReplaceChild("r485", CubeListBuilder.create()
            .texOffs(502, 123).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r486", CubeListBuilder.create()
            .texOffs(502, 123).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_fr.addOrReplaceChild("r487", CubeListBuilder.create()
            .texOffs(502, 123).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_fr.addOrReplaceChild("r488", CubeListBuilder.create()
            .texOffs(502, 123).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_fr.addOrReplaceChild("r489", CubeListBuilder.create()
            .texOffs(502, 123).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_fr.addOrReplaceChild("r490", CubeListBuilder.create()
            .texOffs(502, 123).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r491", CubeListBuilder.create()
            .texOffs(502, 123).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_fr.addOrReplaceChild("r492", CubeListBuilder.create()
            .texOffs(502, 123).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_fr.addOrReplaceChild("r493", CubeListBuilder.create()
            .texOffs(198, 33).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-2.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r494", CubeListBuilder.create()
            .texOffs(226, 33).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(2.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r495", CubeListBuilder.create()
            .texOffs(450, 167).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r496", CubeListBuilder.create()
            .texOffs(450, 167).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r497", CubeListBuilder.create()
            .texOffs(450, 167).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r498", CubeListBuilder.create()
            .texOffs(450, 167).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r499", CubeListBuilder.create()
            .texOffs(450, 167).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r500", CubeListBuilder.create()
            .texOffs(450, 167).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r501", CubeListBuilder.create()
            .texOffs(450, 167).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r502", CubeListBuilder.create()
            .texOffs(450, 167).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r503", CubeListBuilder.create()
            .texOffs(450, 167).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r504", CubeListBuilder.create()
            .texOffs(450, 167).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r505", CubeListBuilder.create()
            .texOffs(450, 167).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r506", CubeListBuilder.create()
            .texOffs(450, 167).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r507", CubeListBuilder.create()
            .texOffs(450, 167).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r508", CubeListBuilder.create()
            .texOffs(450, 167).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r509", CubeListBuilder.create()
            .texOffs(450, 167).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r510", CubeListBuilder.create()
            .texOffs(450, 167).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r511", CubeListBuilder.create()
            .texOffs(290, 94).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8672F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r512", CubeListBuilder.create()
            .texOffs(326, 94).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(-0.7672F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r513", CubeListBuilder.create()
            .texOffs(455, 167).addBox(-0.868F, -0.868F, -2.1472F, 1.736F, 1.736F, 0.48F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r514", CubeListBuilder.create()
            .texOffs(500, 167).addBox(-0.38F, -0.6076F, -0.6076F, 0.4F, 1.2152F, 1.2152F, NEDU), PartPose.offsetAndRotation(-2.1472F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r515", CubeListBuilder.create()
            .texOffs(270, 180).addBox(1.8172F, -1.6955F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(270, 180).addBox(1.8172F, -0.8499F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(270, 180).addBox(1.8172F, 0.3459F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(270, 180).addBox(1.8172F, 1.1915F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(270, 180).addBox(1.8172F, 1.1915F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(270, 180).addBox(1.8172F, 0.3459F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(270, 180).addBox(1.8172F, -0.8499F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(270, 180).addBox(1.8172F, -1.6955F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
    }

    private static void wheelRl(PartDefinition root) {
        PartDefinition wheel_rl = root.addOrReplaceChild("wheel_rl", CubeListBuilder.create()
            .texOffs(280, 180).addBox(2.25F, -1.6955F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(280, 180).addBox(2.25F, -0.8499F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(280, 180).addBox(2.25F, 0.3459F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(280, 180).addBox(2.25F, 1.1915F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(280, 180).addBox(2.25F, 1.1915F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(280, 180).addBox(2.25F, 0.3459F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(280, 180).addBox(2.25F, -0.8499F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(280, 180).addBox(2.25F, -1.6955F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offset(13.5F, 17.0F, 30.0F));
        wheel_rl.addOrReplaceChild("r516", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r517", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r518", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r519", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r520", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r521", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r522", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r523", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r524", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r525", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r526", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r527", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r528", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r529", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r530", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r531", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r532", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r533", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r534", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r535", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r536", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r537", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r538", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r539", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r540", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r541", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r542", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r543", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r544", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r545", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r546", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r547", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r548", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r549", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r550", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r551", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r552", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r553", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r554", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r555", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r556", CubeListBuilder.create()
            .texOffs(254, 33).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-0.27F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r557", CubeListBuilder.create()
            .texOffs(254, 33).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(0.27F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r558", CubeListBuilder.create()
            .texOffs(254, 33).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(4.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r559", CubeListBuilder.create()
            .texOffs(282, 33).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-4.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r560", CubeListBuilder.create()
            .texOffs(167, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r561", CubeListBuilder.create()
            .texOffs(167, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r562", CubeListBuilder.create()
            .texOffs(167, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r563", CubeListBuilder.create()
            .texOffs(167, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r564", CubeListBuilder.create()
            .texOffs(167, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r565", CubeListBuilder.create()
            .texOffs(167, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r566", CubeListBuilder.create()
            .texOffs(167, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r567", CubeListBuilder.create()
            .texOffs(167, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r568", CubeListBuilder.create()
            .texOffs(167, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r569", CubeListBuilder.create()
            .texOffs(167, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r570", CubeListBuilder.create()
            .texOffs(167, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r571", CubeListBuilder.create()
            .texOffs(167, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r572", CubeListBuilder.create()
            .texOffs(167, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r573", CubeListBuilder.create()
            .texOffs(167, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r574", CubeListBuilder.create()
            .texOffs(167, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r575", CubeListBuilder.create()
            .texOffs(167, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r576", CubeListBuilder.create()
            .texOffs(308, 94).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(2.3F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r577", CubeListBuilder.create()
            .texOffs(479, 94).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(1.2F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r578", CubeListBuilder.create()
            .texOffs(475, 167).addBox(29.132F, -7.868F, -16.08F, 1.736F, 1.736F, 0.48F, NWEDU), PartPose.offsetAndRotation(-13.5F, 7.0F, -30.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r579", CubeListBuilder.create()
            .texOffs(504, 167).addBox(-0.38F, -0.6076F, -0.6076F, 0.4F, 1.2152F, 1.2152F, NEDU), PartPose.offsetAndRotation(2.58F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelRr(PartDefinition root) {
        PartDefinition wheel_rr = root.addOrReplaceChild("wheel_rr", CubeListBuilder.create(), PartPose.offset(-13.5F, 17.0F, 30.0F));
        wheel_rr.addOrReplaceChild("r580", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r581", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r582", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r583", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r584", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r585", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r586", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r587", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r588", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r589", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r590", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r591", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r592", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r593", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r594", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r595", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r596", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r597", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r598", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r599", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r600", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r601", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r602", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r603", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r604", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r605", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r606", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r607", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r608", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r609", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r610", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r611", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r612", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r613", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r614", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r615", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r616", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r617", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r618", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r619", CubeListBuilder.create()
            .texOffs(60, 135).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r620", CubeListBuilder.create()
            .texOffs(254, 33).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(0.27F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r621", CubeListBuilder.create()
            .texOffs(254, 33).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-0.27F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r622", CubeListBuilder.create()
            .texOffs(254, 33).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-4.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r623", CubeListBuilder.create()
            .texOffs(282, 33).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(4.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r624", CubeListBuilder.create()
            .texOffs(167, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r625", CubeListBuilder.create()
            .texOffs(167, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r626", CubeListBuilder.create()
            .texOffs(167, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r627", CubeListBuilder.create()
            .texOffs(167, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r628", CubeListBuilder.create()
            .texOffs(167, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r629", CubeListBuilder.create()
            .texOffs(167, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r630", CubeListBuilder.create()
            .texOffs(167, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r631", CubeListBuilder.create()
            .texOffs(167, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r632", CubeListBuilder.create()
            .texOffs(167, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r633", CubeListBuilder.create()
            .texOffs(167, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r634", CubeListBuilder.create()
            .texOffs(167, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r635", CubeListBuilder.create()
            .texOffs(167, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r636", CubeListBuilder.create()
            .texOffs(167, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r637", CubeListBuilder.create()
            .texOffs(167, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r638", CubeListBuilder.create()
            .texOffs(167, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r639", CubeListBuilder.create()
            .texOffs(167, 152).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r640", CubeListBuilder.create()
            .texOffs(308, 94).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(-2.3F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r641", CubeListBuilder.create()
            .texOffs(479, 94).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(-1.2F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r642", CubeListBuilder.create()
            .texOffs(475, 167).addBox(-0.868F, -0.868F, -2.58F, 1.736F, 1.736F, 0.48F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r643", CubeListBuilder.create()
            .texOffs(504, 167).addBox(-0.38F, -0.6076F, -0.6076F, 0.4F, 1.2152F, 1.2152F, NEDU), PartPose.offsetAndRotation(-2.58F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r644", CubeListBuilder.create()
            .texOffs(280, 180).addBox(2.25F, -1.6955F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(280, 180).addBox(2.25F, -0.8499F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(280, 180).addBox(2.25F, 0.3459F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(280, 180).addBox(2.25F, 1.1915F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(280, 180).addBox(2.25F, 1.1915F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(280, 180).addBox(2.25F, 0.3459F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(280, 180).addBox(2.25F, -0.8499F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(280, 180).addBox(2.25F, -1.6955F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
    }
}
