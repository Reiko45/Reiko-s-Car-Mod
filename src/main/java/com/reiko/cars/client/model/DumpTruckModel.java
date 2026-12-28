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
 * Dump Truck: the same model as {@code blockbench/dump_truck.bbmodel}. Both are written, with the texture
 * {@code textures/entity/car/dump_truck.png}, by {@code tools/models/build.py dump_truck}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link CarModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class DumpTruckModel {
    private static final Set<Direction> D = EnumSet.of(Direction.DOWN);
    private static final Set<Direction> N = EnumSet.of(Direction.NORTH);
    private static final Set<Direction> NDU = EnumSet.of(Direction.NORTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NE = EnumSet.of(Direction.NORTH, Direction.EAST);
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

    private DumpTruckModel() {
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
        wheelFl(root);
        wheelFr(root);
        wheelRl(root);
        wheelRr(root);
        wheelRl2(root);
        wheelRr2(root);
        bed(root);
        return LayerDefinition.create(mesh, 512, 256);
    }

    private static void body(PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(435, 162).addBox(-15.4F, -12.8F, -53.6F, 30.8F, 2.4F, 0.0F, N)
            .texOffs(336, 127).addBox(-15.4F, -18.4F, -53.6F, 30.8F, 5.6F, 0.0F, N)
            .texOffs(418, 175).addBox(-15.4F, -20.2F, -53.6F, 30.8F, 1.8F, 0.0F, N)
            .texOffs(0, 126).addBox(-12.2F, -26.4F, -53.6F, 24.4F, 5.3F, 0.0F, N)
            .texOffs(290, 174).addBox(-16.0F, -15.4F, -31.4F, 32.0F, 2.0F, 0.0F, N)
            .texOffs(89, 95).addBox(-16.0F, -24.0F, -31.4F, 32.0F, 8.6F, 0.0F, N)
            .texOffs(291, 113).addBox(-16.0F, -30.8F, -31.4F, 32.0F, 6.8F, 0.0F, N), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(505, 162).addBox(-1.5145F, -1.2354F, 0.0F, 3.0291F, 2.4708F, 0.0F, N), PartPose.offsetAndRotation(-16.0F, -11.3F, -52.5F, -0.0582F, 0.8591F, -0.3217F));
        body.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(505, 165).addBox(-1.5145F, -1.2354F, 0.0F, 3.0291F, 2.4708F, 0.0F, N), PartPose.offsetAndRotation(16.0F, -11.3F, -52.5F, -0.0582F, -0.8591F, 0.3217F));
        body.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(361, 168).addBox(-3.7F, -1.4213F, 0.0F, 8.0F, 2.8425F, 0.0F, N), PartPose.offsetAndRotation(-16.3F, -15.9F, -52.5F, -0.8851F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(377, 168).addBox(-3.7F, -1.4213F, 0.0F, 8.0F, 2.8425F, 0.0F, N), PartPose.offsetAndRotation(16.3F, -15.9F, -52.5F, 0.8851F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(168, 169).addBox(-1.7625F, -1.1688F, 0.0F, 3.525F, 2.3376F, 0.0F, N), PartPose.offsetAndRotation(-15.55F, -20.2F, -52.5F, 0.0594F, 0.7127F, 0.7854F));
        body.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(176, 169).addBox(-1.7625F, -1.1688F, 0.0F, 3.525F, 2.3376F, 0.0F, N), PartPose.offsetAndRotation(15.55F, -20.2F, -52.5F, 0.0594F, -0.7127F, -0.7854F));
        body.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(293, 156).addBox(-1.9215F, -1.4923F, 0.0F, 3.3188F, 3.1233F, 0.0F, N), PartPose.offsetAndRotation(-13.575F, -21.55F, -52.5F, -0.8196F, 0.0389F, -0.3158F));
        body.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(300, 156).addBox(-1.3972F, -1.4923F, 0.0F, 3.3188F, 3.1233F, 0.0F, N), PartPose.offsetAndRotation(13.575F, -21.55F, -52.5F, -0.8196F, -0.0389F, 0.3158F));
        body.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(16, 169).addBox(-3.3472F, -1.1374F, 0.0F, 6.2985F, 2.2634F, 0.0F, N), PartPose.offsetAndRotation(-12.0F, -24.45F, -52.5F, -1.3495F, -0.0023F, -1.4294F));
        body.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(29, 169).addBox(-2.9512F, -1.1374F, 0.0F, 6.2985F, 2.2634F, 0.0F, N), PartPose.offsetAndRotation(12.0F, -24.45F, -52.5F, -1.3495F, 0.0023F, 1.4294F));
        body.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(505, 168).addBox(-1.6167F, -1.187F, 0.0F, 3.2333F, 2.3739F, 0.0F, N), PartPose.offsetAndRotation(-10.75F, -27.9F, -52.5F, -1.1856F, 0.0F, -0.838F));
        body.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(200, 169).addBox(-1.6167F, -1.187F, 0.0F, 3.2333F, 2.3739F, 0.0F, N), PartPose.offsetAndRotation(10.75F, -27.9F, -52.5F, -1.1856F, 0.0F, 0.838F));
        body.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(251, 166).addBox(-5.0521F, -1.21F, 0.0F, 10.0245F, 2.4243F, 0.0F, N), PartPose.offsetAndRotation(-4.925F, -29.25F, -52.5F, -1.1411F, 0.0004F, -0.0708F));
        body.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(272, 166).addBox(-4.9723F, -1.21F, 0.0F, 10.0245F, 2.4243F, 0.0F, N), PartPose.offsetAndRotation(4.925F, -29.25F, -52.5F, -1.1411F, -0.0004F, 0.0708F));
        body.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(132, 169).addBox(-2.2383F, -1.2369F, 0.0F, 4.4766F, 2.4739F, 0.0F, N), PartPose.offsetAndRotation(-17.3F, -10.9F, -49.2F, 0.0F, 1.3855F, -0.245F));
        body.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(141, 169).addBox(-2.2383F, -1.2369F, 0.0F, 4.4766F, 2.4739F, 0.0F, N), PartPose.offsetAndRotation(17.3F, -10.9F, -49.2F, 0.0F, -1.3855F, 0.245F));
        body.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(251, 139).addBox(-4.45F, -2.2361F, 0.0F, 9.4F, 4.4721F, 0.0F, N), PartPose.offsetAndRotation(-17.6F, -16.45F, -49.2F, -1.3909F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(270, 139).addBox(-4.45F, -2.2361F, 0.0F, 9.4F, 4.4721F, 0.0F, N), PartPose.offsetAndRotation(17.6F, -16.45F, -49.2F, 1.3909F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(92, 169).addBox(-2.4188F, -1.1669F, 0.0F, 4.8377F, 2.3339F, 0.0F, N), PartPose.offsetAndRotation(-16.85F, -21.7F, -49.2F, 0.2745F, 1.2541F, 0.9828F));
        body.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(102, 169).addBox(-2.4188F, -1.1669F, 0.0F, 4.8377F, 2.3339F, 0.0F, N), PartPose.offsetAndRotation(16.85F, -21.7F, -49.2F, 0.2745F, -1.2541F, -0.9828F));
        body.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(502, 152).addBox(-2.5006F, -2.0842F, 0.0F, 4.9506F, 3.8816F, 0.0F, N), PartPose.offsetAndRotation(-14.35F, -23.05F, -49.2F, -0.338F, 1.2687F, 0.9663F));
        body.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(227, 156).addBox(-2.4499F, -2.0842F, 0.0F, 4.9506F, 3.8816F, 0.0F, N), PartPose.offsetAndRotation(14.35F, -23.05F, -49.2F, -0.338F, -1.2687F, -0.9663F));
        body.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(17, 143).addBox(-2.7212F, -2.3693F, 0.0F, 5.5338F, 4.4057F, 0.0F, N), PartPose.offsetAndRotation(-12.25F, -25.575F, -49.2F, 1.2744F, 1.305F, 1.4513F));
        body.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(386, 143).addBox(-2.8125F, -2.3693F, 0.0F, 5.5338F, 4.4057F, 0.0F, N), PartPose.offsetAndRotation(12.25F, -25.575F, -49.2F, 1.2744F, -1.305F, -1.4513F));
        body.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(112, 169).addBox(-2.2886F, -1.3434F, 0.0F, 4.5772F, 2.6868F, 0.0F, N), PartPose.offsetAndRotation(-11.0F, -28.65F, -49.2F, 0.4545F, 1.449F, 1.1903F));
        body.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(122, 169).addBox(-2.2886F, -1.3434F, 0.0F, 4.5772F, 2.6868F, 0.0F, N), PartPose.offsetAndRotation(11.0F, -28.65F, -49.2F, 0.4545F, -1.449F, -1.1903F));
        body.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(485, 138).addBox(-5.1448F, -2.2145F, 0.0F, 10.224F, 4.4297F, 0.0F, N), PartPose.offsetAndRotation(-5.05F, -30.0F, -49.2F, -1.4564F, 0.0001F, -0.0692F));
        body.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(210, 139).addBox(-5.0792F, -2.2145F, 0.0F, 10.224F, 4.4297F, 0.0F, N), PartPose.offsetAndRotation(5.05F, -30.0F, -49.2F, -1.4564F, -0.0001F, 0.0692F));
        body.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(393, 168).addBox(-3.95F, -1.2369F, 0.0F, 7.9F, 2.4739F, 0.0F, N), PartPose.offsetAndRotation(-17.7F, -10.8F, -43.05F, 0.245F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(409, 168).addBox(-3.95F, -1.2369F, 0.0F, 7.9F, 2.4739F, 0.0F, N), PartPose.offsetAndRotation(17.7F, -10.8F, -43.05F, 0.245F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(41, 107).addBox(-4.775F, -3.95F, 0.0F, 9.7F, 7.9F, 0.0F, N), PartPose.offsetAndRotation(-18.0F, -16.775F, -43.05F, -1.5708F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(61, 113).addBox(-4.775F, -3.95F, 0.0F, 9.7F, 7.9F, 0.0F, N), PartPose.offsetAndRotation(18.0F, -16.775F, -43.05F, 1.5708F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(425, 168).addBox(-3.987F, -1.171F, 0.0F, 7.974F, 2.3421F, 0.0F, N), PartPose.offsetAndRotation(-17.25F, -22.45F, -43.05F, 0.8757F, 1.5328F, 1.5708F));
        body.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(441, 168).addBox(-3.987F, -1.171F, 0.0F, 7.974F, 2.3421F, 0.0F, N), PartPose.offsetAndRotation(17.25F, -22.45F, -43.05F, 0.8757F, -1.5328F, -1.5708F));
        body.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(310, 152).addBox(-4.0023F, -1.8789F, 0.0F, 8.0101F, 3.9034F, 0.0F, N), PartPose.offsetAndRotation(-14.675F, -23.8F, -43.05F, -0.5901F, 1.521F, 0.7383F));
        body.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(327, 152).addBox(-4.0078F, -1.8789F, 0.0F, 8.0101F, 3.9034F, 0.0F, N), PartPose.offsetAndRotation(14.675F, -23.8F, -43.05F, -0.5901F, -1.521F, -0.7383F));
        body.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(307, 139).addBox(-4.1474F, -2.035F, 0.0F, 8.2737F, 4.2908F, 0.0F, N), PartPose.offsetAndRotation(-12.5F, -26.2625F, -43.05F, 1.0575F, 1.4714F, 1.2318F));
        body.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(324, 139).addBox(-4.1263F, -2.035F, 0.0F, 8.2737F, 4.2908F, 0.0F, N), PartPose.offsetAndRotation(12.5F, -26.2625F, -43.05F, 1.0575F, -1.4714F, -1.2318F));
        body.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(293, 166).addBox(-4.031F, -1.344F, 0.0F, 8.0621F, 2.688F, 0.0F, N), PartPose.offsetAndRotation(-11.25F, -29.275F, -43.05F, 0.4554F, 1.4689F, 1.1903F));
        body.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(310, 166).addBox(-4.031F, -1.344F, 0.0F, 8.0621F, 2.688F, 0.0F, N), PartPose.offsetAndRotation(11.25F, -29.275F, -43.05F, 0.4554F, -1.4689F, -1.1903F));
        body.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(168, 105).addBox(-5.3115F, -3.9682F, 0.0F, 10.5233F, 7.9373F, 0.0F, N), PartPose.offsetAndRotation(-5.175F, -30.625F, -43.05F, -1.4751F, 0.0001F, -0.0675F));
        body.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(190, 105).addBox(-5.2118F, -3.9682F, 0.0F, 10.5233F, 7.9373F, 0.0F, N), PartPose.offsetAndRotation(5.175F, -30.625F, -43.05F, -1.4751F, -0.0001F, 0.0675F));
        body.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(81, 113).addBox(-4.925F, -3.95F, 0.0F, 10.0F, 7.9F, 0.0F, N), PartPose.offsetAndRotation(-18.0F, -16.925F, -35.15F, -1.5708F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(101, 113).addBox(-4.925F, -3.95F, 0.0F, 10.0F, 7.9F, 0.0F, N), PartPose.offsetAndRotation(18.0F, -16.925F, -35.15F, 1.5708F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(489, 168).addBox(-3.987F, -1.171F, 0.0F, 7.974F, 2.3421F, 0.0F, N), PartPose.offsetAndRotation(-17.25F, -22.75F, -35.15F, 0.8757F, 1.5328F, 1.5708F));
        body.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(0, 169).addBox(-3.987F, -1.171F, 0.0F, 7.974F, 2.3421F, 0.0F, N), PartPose.offsetAndRotation(17.25F, -22.75F, -35.15F, 0.8757F, -1.5328F, -1.5708F));
        body.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(412, 152).addBox(-3.9966F, -1.7338F, 0.0F, 7.9987F, 3.6123F, 0.0F, N), PartPose.offsetAndRotation(-14.825F, -24.1F, -35.15F, -0.572F, 1.5213F, 0.7358F));
        body.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(428, 152).addBox(-4.0021F, -1.7338F, 0.0F, 7.9987F, 3.6123F, 0.0F, N), PartPose.offsetAndRotation(14.825F, -24.1F, -35.15F, -0.572F, -1.5213F, -0.7358F));
        body.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(341, 139).addBox(-4.1687F, -2.256F, 0.0F, 8.3162F, 4.7334F, 0.0F, N), PartPose.offsetAndRotation(-12.8F, -26.7875F, -35.15F, 1.0708F, 1.4711F, 1.228F));
        body.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(0, 143).addBox(-4.1476F, -2.256F, 0.0F, 8.3162F, 4.7334F, 0.0F, N), PartPose.offsetAndRotation(12.8F, -26.7875F, -35.15F, 1.0708F, -1.4711F, -1.228F));
        body.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(327, 166).addBox(-4.031F, -1.344F, 0.0F, 8.0621F, 2.688F, 0.0F, N), PartPose.offsetAndRotation(-11.55F, -30.025F, -35.15F, 0.4554F, 1.4689F, 1.1903F));
        body.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(344, 166).addBox(-4.031F, -1.344F, 0.0F, 8.0621F, 2.688F, 0.0F, N), PartPose.offsetAndRotation(11.55F, -30.025F, -35.15F, 0.4554F, -1.4689F, -1.1903F));
        body.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(212, 105).addBox(-5.4619F, -3.9681F, 0.0F, 10.8227F, 7.9372F, 0.0F, N), PartPose.offsetAndRotation(-5.325F, -31.375F, -35.15F, -1.4751F, 0.0001F, -0.0656F));
        body.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(234, 105).addBox(-5.3607F, -3.9681F, 0.0F, 10.8227F, 7.9372F, 0.0F, N), PartPose.offsetAndRotation(5.325F, -31.375F, -35.15F, -1.4751F, -0.0001F, 0.0656F));
        body.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(42, 169).addBox(-3.0419F, -1.1265F, 0.0F, 6.0839F, 2.2531F, 0.0F, N), PartPose.offsetAndRotation(17.05F, -9.9F, -28.3F, -2.9242F, -1.3339F, 3.1416F));
        body.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(319, 133).addBox(-6.85F, -2.9833F, 0.0F, 11.2F, 5.9666F, 0.0F, N), PartPose.offsetAndRotation(17.3F, -15.35F, -28.3F, -1.8076F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(428, 181).addBox(-4.2802F, -0.9897F, 0.0F, 8.5605F, 1.9794F, 0.0F, N), PartPose.offsetAndRotation(16.6F, -20.5F, -28.3F, -2.6884F, -0.8406F, 1.8438F));
        body.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(55, 169).addBox(-3.0419F, -1.1265F, 0.0F, 6.0839F, 2.2531F, 0.0F, N), PartPose.offsetAndRotation(-17.05F, -9.9F, -28.3F, -2.9242F, 1.3339F, -3.1416F));
        body.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(342, 133).addBox(-6.85F, -2.9833F, 0.0F, 11.2F, 5.9666F, 0.0F, N), PartPose.offsetAndRotation(-17.3F, -15.35F, -28.3F, 1.8076F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(446, 181).addBox(-4.2802F, -0.9897F, 0.0F, 8.5605F, 1.9794F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -20.5F, -28.3F, -2.6884F, 0.8406F, -1.8438F));
        body.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(155, 166).addBox(-5.8F, -1.044F, 0.0F, 11.6F, 2.0881F, 0.0F, N), PartPose.offsetAndRotation(-15.7F, -14.4F, -25.6F, 0.2915F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(179, 166).addBox(-5.8F, -1.044F, 0.0F, 11.6F, 2.0881F, 0.0F, N), PartPose.offsetAndRotation(15.7F, -14.4F, -25.6F, 0.2915F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(189, 96).addBox(-5.8F, -4.3F, 0.0F, 11.6F, 8.6F, 0.0F, N), PartPose.offsetAndRotation(-16.0F, -19.7F, -25.6F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(213, 96).addBox(-5.8F, -4.3F, 0.0F, 11.6F, 8.6F, 0.0F, N), PartPose.offsetAndRotation(16.0F, -19.7F, -25.6F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(147, 121).addBox(-5.8F, -3.4004F, 0.0F, 11.6F, 6.8007F, 0.0F, N), PartPose.offsetAndRotation(-15.95F, -27.4F, -25.6F, -0.0147F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(171, 121).addBox(-5.8F, -3.4004F, 0.0F, 11.6F, 6.8007F, 0.0F, N), PartPose.offsetAndRotation(15.95F, -27.4F, -25.6F, -0.0147F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(203, 166).addBox(-5.8F, -1.044F, 0.0F, 11.6F, 2.0881F, 0.0F, N), PartPose.offsetAndRotation(-15.7F, -14.4F, -14.0F, 0.2915F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(227, 166).addBox(-5.8F, -1.044F, 0.0F, 11.6F, 2.0881F, 0.0F, N), PartPose.offsetAndRotation(15.7F, -14.4F, -14.0F, 0.2915F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(237, 96).addBox(-5.8F, -4.3F, 0.0F, 11.6F, 8.6F, 0.0F, N), PartPose.offsetAndRotation(-16.0F, -19.7F, -14.0F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(21, 98).addBox(-5.8F, -4.3F, 0.0F, 11.6F, 8.6F, 0.0F, N), PartPose.offsetAndRotation(16.0F, -19.7F, -14.0F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(195, 121).addBox(-5.8F, -3.4004F, 0.0F, 11.6F, 6.8007F, 0.0F, N), PartPose.offsetAndRotation(-15.95F, -27.4F, -14.0F, -0.0147F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(219, 121).addBox(-5.8F, -3.4004F, 0.0F, 11.6F, 6.8007F, 0.0F, N), PartPose.offsetAndRotation(15.95F, -27.4F, -14.0F, -0.0147F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(137, 62).addBox(-5.9966F, -5.28F, 0.0F, 14.44F, 11.7F, 0.0F, N), PartPose.offsetAndRotation(15.2433F, -36.78F, -26.32F, 1.5708F, 0.0F, -1.6453F));
        body.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(234, 63).addBox(-8.4434F, -5.28F, 0.0F, 14.44F, 11.7F, 0.0F, N), PartPose.offsetAndRotation(-15.2433F, -36.78F, -26.32F, 1.5708F, 0.0F, 1.6453F));
        body.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(33, 65).addBox(-8.3632F, -4.88F, 0.0F, 14.3398F, 11.7F, 0.0F, N), PartPose.offsetAndRotation(15.2373F, -36.86F, -13.08F, -1.5708F, 0.0F, 1.4963F));
        body.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(0, 69).addBox(-5.9766F, -4.88F, 0.0F, 14.3398F, 11.7F, 0.0F, N), PartPose.offsetAndRotation(-15.2373F, -36.86F, -13.08F, -1.5708F, 0.0F, -1.4963F));
        body.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(114, 180).addBox(-6.8447F, -1.0F, 0.0F, 13.6894F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(14.6149F, -38.5F, -30.2F, 0.0F, 0.206F, 1.5708F));
        body.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(142, 180).addBox(-6.8447F, -1.0F, 0.0F, 13.6894F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-14.6149F, -38.5F, -30.2F, 0.0F, 0.206F, 1.5708F));
        body.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(226, 180).addBox(-6.6121F, -0.9925F, 0.0F, 13.2242F, 1.9851F, 0.0F, N), PartPose.offsetAndRotation(14.6075F, -38.6F, -8.6F, -3.1416F, -0.0605F, 1.5708F));
        body.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(253, 180).addBox(-6.6121F, -0.9925F, 0.0F, 13.2242F, 1.9851F, 0.0F, N), PartPose.offsetAndRotation(-14.6075F, -38.6F, -8.6F, -3.1416F, -0.0605F, 1.5708F));
        body.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(464, 181).addBox(-4.15F, -0.9724F, 0.0F, 8.3F, 1.9449F, 0.0F, N), PartPose.offsetAndRotation(-13.9F, -46.075F, -23.05F, -0.8036F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(481, 181).addBox(-4.15F, -0.9724F, 0.0F, 8.3F, 1.9449F, 0.0F, N), PartPose.offsetAndRotation(13.9F, -46.075F, -23.05F, -0.8036F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(344, 152).addBox(-4.15F, -1.5168F, 0.0F, 8.3F, 3.0336F, 0.0F, N), PartPose.offsetAndRotation(-11.7F, -46.975F, -23.05F, -1.4219F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(361, 152).addBox(-4.15F, -1.5168F, 0.0F, 8.3F, 3.0336F, 0.0F, N), PartPose.offsetAndRotation(11.7F, -46.975F, -23.05F, -1.7197F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(261, 95).addBox(-10.2F, -4.15F, 0.0F, 20.4F, 8.3F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -47.2F, -23.05F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(0, 182).addBox(-4.15F, -0.9724F, 0.0F, 8.3F, 1.9449F, 0.0F, N), PartPose.offsetAndRotation(-13.9F, -46.075F, -14.75F, -0.8036F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(17, 182).addBox(-4.15F, -0.9724F, 0.0F, 8.3F, 1.9449F, 0.0F, N), PartPose.offsetAndRotation(13.9F, -46.075F, -14.75F, -0.8036F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(378, 152).addBox(-4.15F, -1.5168F, 0.0F, 8.3F, 3.0336F, 0.0F, N), PartPose.offsetAndRotation(-11.7F, -46.975F, -14.75F, -1.4219F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(395, 152).addBox(-4.15F, -1.5168F, 0.0F, 8.3F, 3.0336F, 0.0F, N), PartPose.offsetAndRotation(11.7F, -46.975F, -14.75F, -1.7197F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(302, 95).addBox(-10.2F, -4.15F, 0.0F, 20.4F, 8.3F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -47.2F, -14.75F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(0, 163).addBox(-14.6F, -1.2806F, 0.0F, 29.2F, 2.5612F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -46.2F, -28.0F, -0.6747F, 0.0F, 0.0F));
        body.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(59, 163).addBox(-14.6F, -1.2806F, 0.0F, 29.2F, 2.5612F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -46.2F, -9.8F, 2.4669F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(432, 34).addBox(-15.6F, -6.6121F, 0.0F, 31.2F, 13.2242F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -38.6F, -8.6F, 3.0811F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(110, 0).addBox(-15.6F, -9.3F, 0.0F, 31.2F, 18.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -22.9F, -8.2F, 3.1416F, 0.0F, 3.1416F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(122, 184).addBox(-13.9F, -21.1F, -53.6F, 27.8F, 0.9F, 0.0F, N)
            .texOffs(354, 175).addBox(-15.9F, -32.0F, -31.4F, 31.8F, 1.2F, 0.0F, N)
            .texOffs(0, 184).addBox(-15.4F, -32.3F, -31.4F, 30.8F, 0.3F, 0.0F, N), PartPose.ZERO);
        body_detail.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(68, 182).addBox(-3.8617F, -0.9051F, 0.0F, 7.8336F, 1.2142F, 0.0F, N), PartPose.offsetAndRotation(15.65F, -21.5F, -28.3F, -2.806F, -0.8832F, 1.8216F));
        body_detail.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(84, 182).addBox(-3.9719F, -0.9051F, 0.0F, 7.8336F, 1.2142F, 0.0F, N), PartPose.offsetAndRotation(-15.65F, -21.5F, -28.3F, -2.806F, 0.8832F, -1.8216F));
        body_detail.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(332, 181).addBox(-5.8F, -0.65F, 0.0F, 11.6F, 1.3F, 0.0F, N), PartPose.offsetAndRotation(-15.65F, -31.4F, -25.6F, -0.3948F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(356, 181).addBox(-5.8F, -0.65F, 0.0F, 11.6F, 1.3F, 0.0F, N), PartPose.offsetAndRotation(15.65F, -31.4F, -25.6F, -0.3948F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(380, 181).addBox(-5.8F, -0.65F, 0.0F, 11.6F, 1.3F, 0.0F, N), PartPose.offsetAndRotation(-15.65F, -31.4F, -14.0F, -0.3948F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(404, 181).addBox(-5.8F, -0.65F, 0.0F, 11.6F, 1.3F, 0.0F, N), PartPose.offsetAndRotation(15.65F, -31.4F, -14.0F, -0.3948F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(450, 179).addBox(-6.8629F, -0.3F, -0.3F, 13.7259F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.9349F, -38.5F, -30.2F, -1.5708F, 0.2054F, 1.4963F));
        body_detail.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(479, 179).addBox(-6.863F, -0.3F, -0.3F, 13.7259F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.9349F, -38.5F, -30.2F, -1.5708F, 0.2054F, 1.6453F));
        body_detail.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(170, 180).addBox(-6.6305F, -0.3F, -0.3F, 13.2609F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.9275F, -38.6F, -8.6F, -1.5708F, -0.0604F, 1.4963F));
        body_detail.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(198, 180).addBox(-6.6304F, -0.3F, -0.3F, 13.2609F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.9275F, -38.6F, -8.6F, -1.5708F, -0.0604F, 1.6453F));
        body_detail.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(339, 183).addBox(-1.2406F, -0.3959F, 0.0F, 2.6311F, 1.1875F, 0.0F, N), PartPose.offsetAndRotation(14.1333F, -45.7833F, -27.7333F, 1.4577F, -0.6537F, -2.3054F));
        body_detail.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(498, 181).addBox(-2.6203F, -0.8253F, 0.0F, 5.0912F, 1.2379F, 0.0F, N), PartPose.offsetAndRotation(12.6667F, -46.3833F, -27.7333F, -0.834F, 0.3197F, 0.4266F));
        body_detail.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(345, 183).addBox(-1.3905F, -0.3959F, 0.0F, 2.6311F, 1.1875F, 0.0F, N), PartPose.offsetAndRotation(-14.1333F, -45.7833F, -27.7333F, 1.4577F, 0.6537F, 2.3054F));
        body_detail.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(130, 182).addBox(-2.4709F, -0.8253F, 0.0F, 5.0912F, 1.2379F, 0.0F, N), PartPose.offsetAndRotation(-12.6667F, -46.3833F, -27.7333F, -0.834F, -0.3197F, -0.4266F));
        body_detail.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(351, 183).addBox(-1.3904F, -0.3959F, 0.0F, 2.6311F, 1.1875F, 0.0F, N), PartPose.offsetAndRotation(14.1333F, -45.7833F, -10.0667F, -1.6839F, -0.6537F, 0.8362F));
        body_detail.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(141, 182).addBox(-2.471F, -0.8253F, 0.0F, 5.0912F, 1.2379F, 0.0F, N), PartPose.offsetAndRotation(12.6667F, -46.3833F, -10.0667F, 2.3076F, 0.3197F, -2.715F));
        body_detail.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(357, 183).addBox(-1.2407F, -0.3959F, 0.0F, 2.6311F, 1.1875F, 0.0F, N), PartPose.offsetAndRotation(-14.1333F, -45.7833F, -10.0667F, -1.6839F, 0.6537F, -0.8362F));
        body_detail.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(152, 182).addBox(-2.6202F, -0.8253F, 0.0F, 5.0912F, 1.2379F, 0.0F, N), PartPose.offsetAndRotation(-12.6667F, -46.3833F, -10.0667F, 2.3076F, -0.3197F, 2.715F));
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(293, 85).addBox(0.0F, -21.0F, -55.0F, 11.4F, 8.0F, 1.6F, NSEU)
            .texOffs(319, 85).addBox(0.0F, -29.2F, -55.0F, 11.4F, 8.2F, 1.6F, NSE)
            .texOffs(345, 85).addBox(-11.4F, -21.0F, -55.0F, 11.4F, 8.0F, 1.6F, NSWU)
            .texOffs(371, 85).addBox(-11.4F, -29.2F, -55.0F, 11.4F, 8.2F, 1.6F, NSW)
            .texOffs(19, 107).addBox(0.0F, -21.0F, -55.3F, 10.4F, 7.0F, 0.5F, NEU)
            .texOffs(430, 112).addBox(0.0F, -28.0F, -55.3F, 10.4F, 7.0F, 0.5F, NED)
            .texOffs(452, 112).addBox(-10.4F, -21.0F, -55.3F, 10.4F, 7.0F, 0.5F, NWU)
            .texOffs(474, 112).addBox(-10.4F, -28.0F, -55.3F, 10.4F, 7.0F, 0.5F, NWD)
            .texOffs(170, 152).addBox(0.0F, -30.0F, -55.4F, 11.8F, 1.4F, 2.4F, NSEDU)
            .texOffs(199, 152).addBox(-11.8F, -30.0F, -55.4F, 11.8F, 1.4F, 2.4F, NSWDU)
            .texOffs(495, 73).addBox(12.4F, -20.2F, -53.8F, 4.6F, 8.0F, 2.2F, CubeDeformation.NONE)
            .texOffs(150, 169).addBox(12.8F, -14.8F, -54.05F, 3.8F, 2.2F, 0.65F, NWEDU)
            .texOffs(307, 156).addBox(11.0F, -24.6F, -33.6F, 1.6F, 1.8F, 1.4F, NWEDU)
            .texOffs(462, 143).addBox(16.1F, -29.8F, -47.2F, 2.6F, 2.8F, 1.2F, CubeDeformation.NONE)
            .texOffs(328, 169).addBox(16.35F, -29.6F, -46.05F, 2.1F, 2.4F, 0.15F, SE)
            .texOffs(29, 77).addBox(-17.0F, -20.2F, -53.8F, 4.6F, 8.0F, 2.2F, CubeDeformation.NONE)
            .texOffs(159, 169).addBox(-16.6F, -14.8F, -54.05F, 3.8F, 2.2F, 0.65F, NWEDU)
            .texOffs(314, 156).addBox(-13.0F, -24.6F, -33.6F, 1.6F, 1.8F, 1.4F, NEU)
            .texOffs(470, 143).addBox(-18.7F, -29.8F, -47.2F, 2.6F, 2.8F, 1.2F, CubeDeformation.NONE)
            .texOffs(338, 169).addBox(-18.45F, -29.6F, -46.05F, 2.1F, 2.4F, 0.15F, SE)
            .texOffs(438, 84).addBox(0.0F, -12.8F, -58.4F, 15.8F, 6.8F, 3.0F, NSEDU)
            .texOffs(62, 85).addBox(-15.8F, -12.8F, -58.4F, 15.8F, 6.8F, 3.0F, NSWDU)
            .texOffs(430, 133).addBox(0.0F, -6.0F, -56.6F, 14.0F, 1.4F, 3.6F, NSEDU)
            .texOffs(466, 133).addBox(-14.0F, -6.0F, -56.6F, 14.0F, 1.4F, 3.6F, NSWDU)
            .texOffs(444, 152).addBox(-3.4F, -10.0F, -58.6F, 6.8F, 3.6F, 0.3F, NWEDU)
            .texOffs(168, 156).addBox(-3.0F, -9.6F, -58.8F, 6.0F, 2.8F, 0.4F, NWEDU)
            .texOffs(404, 49).addBox(19.4F, -40.0F, -29.0F, 2.2F, 11.0F, 1.4F, CubeDeformation.NONE)
            .texOffs(15, 111).addBox(19.6F, -39.7F, -27.65F, 1.8F, 6.96F, 0.15F, SE)
            .texOffs(370, 156).addBox(19.6F, -32.3F, -27.65F, 1.8F, 3.0F, 0.15F, SE)
            .texOffs(262, 50).addBox(-21.6F, -40.0F, -29.0F, 2.2F, 11.0F, 1.4F, CubeDeformation.NONE)
            .texOffs(279, 113).addBox(-21.4F, -39.7F, -27.65F, 1.8F, 6.96F, 0.15F, SE)
            .texOffs(374, 156).addBox(-21.4F, -32.3F, -27.65F, 1.8F, 3.0F, 0.15F, SE)
            .texOffs(398, 127).addBox(0.0F, -51.15F, -21.4F, 12.5F, 0.35F, 4.8F, NSEDU)
            .texOffs(433, 127).addBox(-12.5F, -51.15F, -21.4F, 12.5F, 0.35F, 4.8F, NSWDU)
            .texOffs(231, 139).addBox(-17.4F, -12.8F, -6.8F, 7.8F, 2.4F, 2.0F, CubeDeformation.NONE)
            .texOffs(407, 148).addBox(-8.0F, -11.5F, -51.5F, 16.0F, 2.9F, 1.0F, NSDU)
            .texOffs(441, 148).addBox(-8.0F, -11.5F, -36.3571F, 16.0F, 2.9F, 1.0F, NSDU)
            .texOffs(475, 148).addBox(-8.0F, -11.5F, -21.2143F, 16.0F, 2.9F, 1.0F, NSU)
            .texOffs(0, 149).addBox(-8.0F, -11.5F, -6.0714F, 16.0F, 2.9F, 1.0F, NSDU)
            .texOffs(34, 149).addBox(-8.0F, -11.5F, 9.0714F, 16.0F, 2.9F, 1.0F, NSDU)
            .texOffs(68, 149).addBox(-8.0F, -11.5F, 24.2143F, 16.0F, 2.9F, 1.0F, NSDU)
            .texOffs(102, 149).addBox(-8.0F, -11.5F, 39.3571F, 16.0F, 2.9F, 1.0F, NSDU)
            .texOffs(136, 152).addBox(-8.0F, -11.5F, 54.5F, 16.0F, 2.9F, 1.0F, NSDU)
            .texOffs(273, 148).addBox(-11.5F, -7.9F, -38.9F, 23.0F, 1.8F, 1.8F, NSU)
            .texOffs(0, 111).addBox(9.85F, -13.95F, -9.4F, 7.5F, 7.5F, 0.0F, N)
            .texOffs(121, 113).addBox(9.85F, -13.95F, -6.95F, 7.5F, 7.5F, 0.0F, N)
            .texOffs(151, 113).addBox(9.85F, -13.95F, -1.25F, 7.5F, 7.5F, 0.0F, N)
            .texOffs(237, 50).addBox(-17.2F, -13.2F, -3.6F, 6.2F, 6.2F, 6.0F, CubeDeformation.NONE)
            .texOffs(432, 18).addBox(-14.8F, -32.0F, -31.0F, 29.6F, 15.0F, 0.6F, SDU)
            .texOffs(267, 127).addBox(-14.8F, -33.6F, -31.4F, 29.6F, 1.2F, 4.4F, CubeDeformation.NONE)
            .texOffs(365, 133).addBox(-14.8F, -32.4F, -30.2F, 29.6F, 2.2F, 2.8F, NS)
            .texOffs(273, 144).addBox(-14.8F, -30.2F, -30.2F, 29.6F, 1.6F, 2.0F, S)
            .texOffs(289, 139).addBox(5.0F, -34.6F, -29.4F, 6.0F, 1.6F, 2.7F, NSWED)
            .texOffs(139, 49).addBox(-3.6F, -23.0F, -30.0F, 7.2F, 6.0F, 7.0F, SWED)
            .texOffs(61, 105).addBox(4.3F, -24.4F, -20.5F, 7.4F, 2.4F, 5.2F, NSWE)
            .texOffs(166, 73).addBox(5.6F, -22.6F, -19.4F, 4.8F, 5.6F, 5.4F, NSWD)
            .texOffs(142, 105).addBox(-11.7F, -24.4F, -20.5F, 7.4F, 2.4F, 5.2F, NSWE)
            .texOffs(402, 73).addBox(-10.4F, -22.6F, -19.4F, 4.8F, 5.6F, 5.4F, NED)
            .texOffs(476, 84).addBox(0.0F, -25.75F, -10.6F, 14.8F, 8.75F, 0.6F, NSEU)
            .texOffs(100, 85).addBox(0.0F, -34.4F, -10.6F, 14.8F, 8.65F, 0.6F, NSED)
            .texOffs(131, 85).addBox(-14.8F, -25.75F, -10.6F, 14.8F, 8.75F, 0.6F, NSU)
            .texOffs(262, 85).addBox(-14.8F, -34.4F, -10.6F, 14.8F, 8.65F, 0.6F, NSD)
            .texOffs(323, 148).addBox(-9.4F, -8.0F, 23.0F, 18.8F, 2.0F, 2.0F, CubeDeformation.NONE)
            .texOffs(208, 75).addBox(-2.6F, -9.4F, 21.4F, 5.2F, 4.8F, 5.2F, CubeDeformation.NONE)
            .texOffs(365, 148).addBox(-9.4F, -8.0F, 39.0F, 18.8F, 2.0F, 2.0F, CubeDeformation.NONE)
            .texOffs(229, 75).addBox(-2.6F, -9.4F, 37.4F, 5.2F, 4.8F, 5.2F, CubeDeformation.NONE)
            .texOffs(45, 98).addBox(6.0F, -18.0F, 55.6F, 4.0F, 5.0F, 3.8F, CubeDeformation.NONE)
            .texOffs(414, 104).addBox(-10.0F, -18.0F, 55.6F, 4.0F, 5.0F, 3.8F, CubeDeformation.NONE)
            .texOffs(358, 143).addBox(11.55F, -15.25F, 58.2F, 5.9F, 3.9F, 0.7F, SWEDU)
            .texOffs(340, 156).addBox(15.52F, -15.0F, 58.6F, 1.56F, 3.4F, 0.5F, SWEDU)
            .texOffs(372, 143).addBox(-17.45F, -15.25F, 58.2F, 5.9F, 3.9F, 0.7F, SWEDU)
            .texOffs(365, 156).addBox(-17.08F, -15.0F, 58.6F, 1.56F, 3.4F, 0.5F, SWEDU)
            .texOffs(355, 113).addBox(0.0F, -15.6F, 57.0F, 17.4F, 4.8F, 1.2F, NSEDU)
            .texOffs(19, 115).addBox(-17.4F, -15.6F, 57.0F, 17.4F, 4.8F, 1.2F, NSWDU)
            .texOffs(459, 152).addBox(-3.4F, -11.2F, 59.1F, 6.8F, 3.6F, 0.3F, CubeDeformation.NONE)
            .texOffs(181, 156).addBox(-3.0F, -10.8F, 59.2F, 6.0F, 2.8F, 0.4F, SWEDU)
            .texOffs(0, 44).addBox(9.6F, -13.6F, 50.2F, 8.2F, 11.6F, 0.5F, CubeDeformation.NONE)
            .texOffs(490, 48).addBox(-17.8F, -13.6F, 50.2F, 8.2F, 11.6F, 0.5F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(110, 19).addBox(-12.0696F, -9.3058F, 0.0F, 23.4009F, 14.4168F, 0.0F, N), PartPose.offsetAndRotation(14.8527F, -35.9665F, -19.5667F, 1.5708F, -1.5621F, -1.6453F));
        trim.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(157, 19).addBox(-11.3313F, -9.3058F, 0.0F, 23.4009F, 14.4168F, 0.0F, N), PartPose.offsetAndRotation(-14.8527F, -35.9665F, -19.5667F, 1.5708F, 1.5621F, 1.6453F));
        trim.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(134, 74).addBox(-6.8F, -5.2145F, 0.0F, 13.6F, 10.4289F, 0.0F, N), PartPose.offsetAndRotation(14.908F, -38.5851F, -20.2F, -0.0745F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(263, 74).addBox(-6.8F, -5.2145F, 0.0F, 13.6F, 10.4289F, 0.0F, N), PartPose.offsetAndRotation(-14.908F, -38.5851F, -20.2F, -0.0745F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(168, 34).addBox(-14.8149F, -6.8447F, 0.0F, 29.6299F, 13.6894F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -38.4755F, -30.0825F, -0.206F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(228, 36).addBox(-14.8F, -6.6122F, 0.0F, 29.6F, 13.2242F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -38.5927F, -8.7198F, 3.0811F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(173, 0).addBox(-14.1F, -9.2F, 0.0F, 28.2F, 18.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -45.05F, -18.9F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(343, 95).addBox(-9.4F, -4.4085F, 0.0F, 18.8F, 8.8172F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -38.9938F, -8.7748F, 3.0792F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(75, 49).addBox(0.0F, 19.75F, -14.0F, 15.0F, 11.25F, 0.8F, SEU)
            .texOffs(107, 49).addBox(0.0F, 8.4F, -14.0F, 15.0F, 11.35F, 0.8F, NSED)
            .texOffs(372, 49).addBox(-15.0F, 19.75F, -14.0F, 15.0F, 11.25F, 0.8F, SWU)
            .texOffs(205, 50).addBox(-15.0F, 8.4F, -14.0F, 15.0F, 11.35F, 0.8F, NSWD)
            .texOffs(388, 18).addBox(13.6F, 13.0F, -8.5F, 4.6F, 15.4F, 0.9F, CubeDeformation.NONE)
            .texOffs(412, 18).addBox(13.6F, 13.0F, -12.3F, 3.8F, 15.4F, 0.9F, CubeDeformation.NONE)
            .texOffs(400, 18).addBox(-18.2F, 13.0F, -8.5F, 4.6F, 15.4F, 0.9F, CubeDeformation.NONE)
            .texOffs(422, 18).addBox(-17.4F, 13.0F, -12.3F, 3.8F, 15.4F, 0.9F, CubeDeformation.NONE)
            .texOffs(263, 169).addBox(8.9F, 26.0F, -47.2F, 2.2F, 2.2F, 0.8F, NSWEU)
            .texOffs(269, 169).addBox(3.9F, 26.0F, -47.2F, 2.2F, 2.2F, 0.8F, NSWEU)
            .texOffs(275, 169).addBox(-1.1F, 26.0F, -47.2F, 2.2F, 2.2F, 0.8F, NSWEU)
            .texOffs(281, 169).addBox(-6.1F, 26.0F, -47.2F, 2.2F, 2.2F, 0.8F, NSWEU)
            .texOffs(287, 169).addBox(-11.1F, 26.0F, -47.2F, 2.2F, 2.2F, 0.8F, CubeDeformation.NONE)
            .texOffs(93, 121).addBox(0.0F, 16.2F, -48.6F, 12.6F, 5.6F, 0.8F, NSEDU)
            .texOffs(120, 121).addBox(-12.6F, 16.2F, -48.6F, 12.6F, 5.6F, 0.8F, NSWDU)
            .texOffs(335, 74).addBox(5.0F, 20.5F, -17.0F, 9.8F, 9.9F, 0.6F, NSU)
            .texOffs(356, 74).addBox(5.0F, 10.4F, -17.0F, 9.8F, 10.1F, 0.6F, NSED)
            .texOffs(291, 74).addBox(-5.0F, 20.5F, -17.0F, 10.0F, 9.9F, 0.6F, NSU)
            .texOffs(313, 74).addBox(-5.0F, 10.4F, -17.0F, 10.0F, 10.1F, 0.6F, N)
            .texOffs(377, 74).addBox(-14.8F, 20.5F, -17.0F, 9.8F, 9.9F, 0.6F, NSU)
            .texOffs(187, 75).addBox(-14.8F, 10.4F, -17.0F, 9.8F, 10.1F, 0.6F, NSD)
            .texOffs(43, 77).addBox(-1.8F, -27.4F, -8.6F, 3.6F, 6.8F, 3.2F, CubeDeformation.NONE)
            .texOffs(493, 18).addBox(7.0F, -31.0F, -8.5F, 2.0F, 14.0F, 0.5F, CubeDeformation.NONE)
            .texOffs(57, 77).addBox(7.0F, -29.2F, -9.1F, 2.0F, 10.4F, 0.5F, CubeDeformation.NONE)
            .texOffs(259, 113).addBox(7.0F, -27.4F, -9.7F, 2.0F, 6.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(498, 18).addBox(-9.0F, -31.0F, -8.5F, 2.0F, 14.0F, 0.5F, CubeDeformation.NONE)
            .texOffs(423, 84).addBox(-9.0F, -29.2F, -9.1F, 2.0F, 10.4F, 0.5F, CubeDeformation.NONE)
            .texOffs(264, 113).addBox(-9.0F, -27.4F, -9.7F, 2.0F, 6.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(0, 81).addBox(-1.8F, -43.4F, -8.6F, 3.6F, 6.8F, 3.2F, CubeDeformation.NONE)
            .texOffs(503, 18).addBox(7.0F, -47.0F, -8.5F, 2.0F, 14.0F, 0.5F, CubeDeformation.NONE)
            .texOffs(428, 84).addBox(7.0F, -45.2F, -9.1F, 2.0F, 10.4F, 0.5F, CubeDeformation.NONE)
            .texOffs(269, 113).addBox(7.0F, -43.4F, -9.7F, 2.0F, 6.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(204, 19).addBox(-9.0F, -47.0F, -8.5F, 2.0F, 14.0F, 0.5F, CubeDeformation.NONE)
            .texOffs(433, 84).addBox(-9.0F, -45.2F, -9.1F, 2.0F, 10.4F, 0.5F, CubeDeformation.NONE)
            .texOffs(274, 113).addBox(-9.0F, -43.4F, -9.7F, 2.0F, 6.8F, 0.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(162, 85).addBox(-1.4F, -3.4F, -1.2F, 2.8F, 6.8F, 2.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(17.0F, -9.4F, -55.8F, 0.0F, -0.3142F, 0.0F));
        trim.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(272, 152).addBox(-45.0F, -28.0F, -12.6F, 9.0F, 3.4F, 0.5F, CubeDeformation.NONE)
            .texOffs(430, 104).addBox(-28.6F, -14.0F, -14.6F, 15.8F, 7.2F, 0.8F, NSEDU)
            .texOffs(291, 152).addBox(-45.0F, -28.0F, 12.1F, 9.0F, 3.4F, 0.5F, NSWDU)
            .texOffs(464, 104).addBox(-28.6F, -14.0F, 13.8F, 15.8F, 7.2F, 0.8F, NSWEU)
            .texOffs(37, 134).addBox(-52.0F, -11.8F, -8.7F, 13.5F, 3.4F, 1.4F, NSWDU)
            .texOffs(67, 134).addBox(-38.5F, -11.8F, -8.7F, 13.5F, 3.4F, 1.4F, NSDU)
            .texOffs(97, 134).addBox(-25.0F, -11.8F, -8.7F, 13.5F, 3.4F, 1.4F, NSU)
            .texOffs(127, 134).addBox(-11.5F, -11.8F, -8.7F, 13.5F, 3.4F, 1.4F, NSDU)
            .texOffs(157, 134).addBox(2.0F, -11.8F, -8.7F, 13.5F, 3.4F, 1.4F, NSU)
            .texOffs(187, 134).addBox(15.5F, -11.8F, -8.7F, 13.5F, 3.4F, 1.4F, NSU)
            .texOffs(217, 134).addBox(29.0F, -11.8F, -8.7F, 13.5F, 3.4F, 1.4F, NSU)
            .texOffs(0, 138).addBox(42.5F, -11.8F, -8.7F, 13.5F, 3.4F, 1.4F, NSEU)
            .texOffs(365, 138).addBox(-52.0F, -11.8F, 7.3F, 13.5F, 3.4F, 1.4F, NSWU)
            .texOffs(395, 138).addBox(-38.5F, -11.8F, 7.3F, 13.5F, 3.4F, 1.4F, NSDU)
            .texOffs(425, 138).addBox(-25.0F, -11.8F, 7.3F, 13.5F, 3.4F, 1.4F, NSU)
            .texOffs(455, 138).addBox(-11.5F, -11.8F, 7.3F, 13.5F, 3.4F, 1.4F, NSDU)
            .texOffs(30, 139).addBox(2.0F, -11.8F, 7.3F, 13.5F, 3.4F, 1.4F, NSU)
            .texOffs(60, 139).addBox(15.5F, -11.8F, 7.3F, 13.5F, 3.4F, 1.4F, NSU)
            .texOffs(90, 139).addBox(29.0F, -11.8F, 7.3F, 13.5F, 3.4F, 1.4F, NSU)
            .texOffs(120, 139).addBox(42.5F, -11.8F, 7.3F, 13.5F, 3.4F, 1.4F, NSEU)
            .texOffs(474, 152).addBox(-21.2F, -26.55F, -12.0F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(488, 152).addBox(-21.2F, -26.55F, -5.0F, 5.9F, 2.35F, 1.0F, NSWED)
            .texOffs(0, 153).addBox(-21.2F, -26.55F, 4.0F, 5.9F, 2.35F, 1.0F, NSWED)
            .texOffs(14, 153).addBox(-21.2F, -26.55F, 11.0F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(261, 104).addBox(-28.0F, -25.0F, 14.5F, 7.75F, 7.6F, 0.5F, N)
            .texOffs(278, 104).addBox(-20.25F, -25.0F, 14.5F, 7.85F, 7.6F, 0.5F, NEU)
            .texOffs(295, 104).addBox(-28.0F, -32.6F, 14.5F, 7.75F, 7.6F, 0.5F, NSD)
            .texOffs(312, 104).addBox(-20.25F, -32.6F, 14.5F, 7.85F, 7.6F, 0.5F, NED)
            .texOffs(329, 104).addBox(-28.0F, -25.0F, -15.0F, 7.75F, 7.6F, 0.5F, S)
            .texOffs(346, 104).addBox(-20.25F, -25.0F, -15.0F, 7.85F, 7.6F, 0.5F, NSEU)
            .texOffs(363, 104).addBox(-28.0F, -32.6F, -15.0F, 7.75F, 7.6F, 0.5F, NSD)
            .texOffs(380, 104).addBox(-20.25F, -32.6F, -15.0F, 7.85F, 7.6F, 0.5F, NSED)
            .texOffs(299, 169).addBox(-26.8F, -20.6F, 14.3F, 2.4F, 2.4F, 0.3F, NED)
            .texOffs(305, 169).addBox(-26.8F, -20.6F, -14.6F, 2.4F, 2.4F, 0.3F, SED)
            .texOffs(328, 120).addBox(-4.0F, -16.0F, -9.4F, 15.0F, 4.2F, 2.8F, NSWDU)
            .texOffs(393, 113).addBox(11.0F, -16.0F, -9.4F, 15.25F, 4.2F, 2.8F, NSDU)
            .texOffs(364, 120).addBox(26.25F, -16.0F, -9.4F, 15.0F, 4.2F, 2.8F, NSDU)
            .texOffs(400, 120).addBox(41.25F, -16.0F, -9.4F, 15.15F, 4.2F, 2.8F, NSEDU)
            .texOffs(436, 120).addBox(-4.0F, -16.0F, 6.6F, 15.0F, 4.2F, 2.8F, NSWDU)
            .texOffs(291, 120).addBox(11.0F, -16.0F, 6.6F, 15.25F, 4.2F, 2.8F, NSDU)
            .texOffs(472, 120).addBox(26.25F, -16.0F, 6.6F, 15.0F, 4.2F, 2.8F, NSDU)
            .texOffs(57, 121).addBox(41.25F, -16.0F, 6.6F, 15.15F, 4.2F, 2.8F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(509, 181).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(5.0F, -48.2F, -14.0F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(173, 85).addBox(-1.4F, -3.4F, -1.2F, 2.8F, 6.8F, 2.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(-17.0F, -9.4F, -55.8F, 0.0F, 0.3142F, 0.0F));
        trim.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(455, 183).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-5.0F, -48.2F, -14.0F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(353, 169).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -13.0F, -5.8F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(358, 171).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -51.0F, -5.8F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(406, 165).addBox(-7.0F, -1.6F, -0.6627F, 14.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-16.6F, -38.0F, -5.8F, -1.1781F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(437, 165).addBox(-7.0F, -1.6F, -0.6627F, 14.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-16.6F, -38.0F, -5.8F, -0.3927F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(468, 165).addBox(-7.0F, -1.6F, -0.6627F, 14.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-16.6F, -38.0F, -5.8F, 0.3927F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(0, 166).addBox(-7.0F, -1.6F, -0.6627F, 14.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-16.6F, -38.0F, -5.8F, 1.1781F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(31, 166).addBox(-7.0F, -1.6F, -0.6627F, 14.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-16.6F, -38.0F, -5.8F, 1.9635F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(62, 166).addBox(-7.0F, -1.6F, -0.6627F, 14.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-16.6F, -38.0F, -5.8F, 2.7489F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(93, 166).addBox(-7.0F, -1.6F, -0.6627F, 14.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-16.6F, -38.0F, -5.8F, -2.7489F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(124, 166).addBox(-7.0F, -1.6F, -0.6627F, 14.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-16.6F, -38.0F, -5.8F, -1.9635F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(321, 156).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -31.0F, -5.8F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(328, 156).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -45.0F, -5.8F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(363, 171).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -50.8059F, -5.8484F, 1.3265F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(368, 171).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -52.9406F, -5.3162F, -1.8151F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(0, 119).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSWDU), PartPose.offsetAndRotation(14.6F, -7.0F, -38.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(0, 119).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(14.6F, -7.0F, -38.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(0, 119).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(14.6F, -7.0F, -38.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(0, 119).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, SDU), PartPose.offsetAndRotation(14.6F, -7.0F, -38.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(0, 119).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(14.6F, -7.0F, -38.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(0, 119).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(14.6F, -7.0F, -38.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(0, 119).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(14.6F, -7.0F, -38.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(0, 119).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSEDU), PartPose.offsetAndRotation(14.6F, -7.0F, -38.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(268, 18).addBox(-8.9F, -8.9F, 0.0F, 17.8F, 17.8F, 0.0F, N), PartPose.offsetAndRotation(11.6F, -7.0F, -38.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(0, 119).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSWDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -38.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(0, 119).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -38.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(0, 119).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -38.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(0, 119).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, SDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -38.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(0, 119).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -38.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(0, 119).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -38.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(0, 119).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -38.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(0, 119).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSEDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -38.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(304, 18).addBox(-8.9F, -8.9F, 0.0F, 17.8F, 17.8F, 0.0F, N), PartPose.offsetAndRotation(-11.6F, -7.0F, -38.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(468, 127).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, 0.2618F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(49, 128).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, 0.7854F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(76, 128).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, 1.309F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(103, 128).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, 1.8326F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(130, 128).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, 2.3562F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(157, 128).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, 2.8798F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(184, 128).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, -2.8798F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(211, 128).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, -2.3562F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(238, 128).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, -1.8326F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(0, 132).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, -1.309F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(265, 133).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, -0.7854F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(292, 133).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, -0.2618F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(496, 112).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(13.6F, -10.2F, 2.0F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(506, 133).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, 0.2618F));
        trim.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(506, 138).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, 0.7854F));
        trim.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(485, 143).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, 1.309F));
        trim.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(491, 143).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, 1.8326F));
        trim.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(497, 143).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, 2.3562F));
        trim.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(503, 143).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, 2.8798F));
        trim.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(29, 144).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, -2.8798F));
        trim.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(35, 144).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, -2.3562F));
        trim.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(41, 144).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, -1.8326F));
        trim.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(47, 144).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, -1.309F));
        trim.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(53, 144).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, -0.7854F));
        trim.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(59, 144).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, -0.2618F));
        trim.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(136, 113).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(13.6F, -10.2F, -6.15F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(65, 144).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, 0.2618F));
        trim.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(71, 144).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, 0.7854F));
        trim.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(77, 144).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, 1.309F));
        trim.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(83, 144).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, 1.8326F));
        trim.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(89, 144).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, 2.3562F));
        trim.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(95, 144).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, 2.8798F));
        trim.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(101, 144).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, -2.8798F));
        trim.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(107, 144).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, -2.3562F));
        trim.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(113, 144).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, -1.8326F));
        trim.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(119, 144).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, -1.309F));
        trim.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(125, 144).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, -0.7854F));
        trim.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(131, 144).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, -0.2618F));
        trim.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(166, 113).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(13.6F, -10.2F, -0.45F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(440, 183).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(13.6F, -14.2F, -7.4F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(293, 169).addBox(7.0F, -31.4F, -24.35F, 2.0F, 1.6F, 0.75F, NSWED), PartPose.offsetAndRotation(0.0F, -13.0098F, 10.6835F, 0.4363F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(417, 95).addBox(-3.9F, -3.35F, -0.7F, 7.8F, 6.7F, 1.4F, NWU), PartPose.offsetAndRotation(8.0F, -25.1F, -18.15F, -1.6232F, 0.0F, 0.0F));
    }

    private static void trim2(PartDefinition root) {
        PartDefinition trim = root.getChild("trim");
        trim.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(0, 30).addBox(4.2F, -37.0F, -15.7F, 7.6F, 11.6F, 1.4F, NSWED)
            .texOffs(250, 75).addBox(11.0F, -35.0F, -16.5F, 1.0F, 8.4F, 2.0F, NWED)
            .texOffs(256, 75).addBox(4.0F, -35.0F, -16.5F, 1.0F, 8.4F, 2.0F, NSWED)
            .texOffs(398, 143).addBox(5.9F, -41.3F, -15.9F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE)
            .texOffs(19, 40).addBox(-11.8F, -37.0F, -15.7F, 7.6F, 11.6F, 1.4F, NSWED)
            .texOffs(14, 81).addBox(-5.0F, -35.0F, -16.5F, 1.0F, 8.4F, 2.0F, NSWED)
            .texOffs(20, 81).addBox(-12.0F, -35.0F, -16.5F, 1.0F, 8.4F, 2.0F, NWED)
            .texOffs(410, 143).addBox(-10.1F, -41.3F, -15.9F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 2.6052F, -5.6131F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(228, 152).addBox(-3.8F, -0.2F, -1.6F, 7.6F, 0.4F, 3.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(7.0F, -43.0F, -26.4F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(0, 102).addBox(-3.9F, -3.35F, -0.7F, 7.8F, 6.7F, 1.4F, NWEU), PartPose.offsetAndRotation(-8.0F, -25.1F, -18.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(250, 152).addBox(-3.8F, -0.2F, -1.6F, 7.6F, 0.4F, 3.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(-7.0F, -43.0F, -26.4F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(397, 85).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSWDU), PartPose.offsetAndRotation(13.7F, -7.0F, 24.0F, 0.0F, -0.4072F, -1.5708F));
        trim.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(404, 85).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSU), PartPose.offsetAndRotation(13.7F, -7.0F, 24.0F, 0.0F, -0.6981F, -1.5708F));
        trim.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(411, 85).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSU), PartPose.offsetAndRotation(13.7F, -7.0F, 24.0F, 0.0F, -0.989F, -1.5708F));
        trim.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(184, 86).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSU), PartPose.offsetAndRotation(13.7F, -7.0F, 24.0F, 0.0F, -1.2799F, -1.5708F));
        trim.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(191, 86).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSU), PartPose.offsetAndRotation(13.7F, -7.0F, 24.0F, -1.5708F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(198, 86).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSU), PartPose.offsetAndRotation(13.7F, -7.0F, 24.0F, -3.1416F, -1.2799F, 1.5708F));
        trim.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(205, 86).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSU), PartPose.offsetAndRotation(13.7F, -7.0F, 24.0F, -3.1416F, -0.989F, 1.5708F));
        trim.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(212, 86).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSU), PartPose.offsetAndRotation(13.7F, -7.0F, 24.0F, -3.1416F, -0.6981F, 1.5708F));
        trim.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(219, 86).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSEDU), PartPose.offsetAndRotation(13.7F, -7.0F, 24.0F, -3.1416F, -0.4072F, 1.5708F));
        trim.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(226, 86).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSWDU), PartPose.offsetAndRotation(-13.7F, -7.0F, 24.0F, 0.0F, -0.4072F, -1.5708F));
        trim.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(233, 86).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSD), PartPose.offsetAndRotation(-13.7F, -7.0F, 24.0F, 0.0F, -0.6981F, -1.5708F));
        trim.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(240, 86).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSD), PartPose.offsetAndRotation(-13.7F, -7.0F, 24.0F, 0.0F, -0.989F, -1.5708F));
        trim.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(247, 86).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSD), PartPose.offsetAndRotation(-13.7F, -7.0F, 24.0F, 0.0F, -1.2799F, -1.5708F));
        trim.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(254, 86).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSD), PartPose.offsetAndRotation(-13.7F, -7.0F, 24.0F, -1.5708F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(26, 88).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSD), PartPose.offsetAndRotation(-13.7F, -7.0F, 24.0F, -3.1416F, -1.2799F, 1.5708F));
        trim.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(33, 88).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSD), PartPose.offsetAndRotation(-13.7F, -7.0F, 24.0F, -3.1416F, -0.989F, 1.5708F));
        trim.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(40, 88).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSD), PartPose.offsetAndRotation(-13.7F, -7.0F, 24.0F, -3.1416F, -0.6981F, 1.5708F));
        trim.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(47, 88).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSEDU), PartPose.offsetAndRotation(-13.7F, -7.0F, 24.0F, -3.1416F, -0.4072F, 1.5708F));
        trim.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(54, 88).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSWDU), PartPose.offsetAndRotation(13.7F, -7.0F, 40.0F, 0.0F, -0.4072F, -1.5708F));
        trim.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(0, 92).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSU), PartPose.offsetAndRotation(13.7F, -7.0F, 40.0F, 0.0F, -0.6981F, -1.5708F));
        trim.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(7, 92).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSU), PartPose.offsetAndRotation(13.7F, -7.0F, 40.0F, 0.0F, -0.989F, -1.5708F));
        trim.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(14, 92).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSU), PartPose.offsetAndRotation(13.7F, -7.0F, 40.0F, 0.0F, -1.2799F, -1.5708F));
        trim.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(438, 94).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSU), PartPose.offsetAndRotation(13.7F, -7.0F, 40.0F, -1.5708F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(445, 94).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSU), PartPose.offsetAndRotation(13.7F, -7.0F, 40.0F, -3.1416F, -1.2799F, 1.5708F));
        trim.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(452, 94).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSU), PartPose.offsetAndRotation(13.7F, -7.0F, 40.0F, -3.1416F, -0.989F, 1.5708F));
        trim.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(459, 94).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSU), PartPose.offsetAndRotation(13.7F, -7.0F, 40.0F, -3.1416F, -0.6981F, 1.5708F));
        trim.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(466, 94).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSEDU), PartPose.offsetAndRotation(13.7F, -7.0F, 40.0F, -3.1416F, -0.4072F, 1.5708F));
        trim.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(473, 94).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSWDU), PartPose.offsetAndRotation(-13.7F, -7.0F, 40.0F, 0.0F, -0.4072F, -1.5708F));
        trim.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(480, 94).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSD), PartPose.offsetAndRotation(-13.7F, -7.0F, 40.0F, 0.0F, -0.6981F, -1.5708F));
        trim.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(487, 94).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSD), PartPose.offsetAndRotation(-13.7F, -7.0F, 40.0F, 0.0F, -0.989F, -1.5708F));
        trim.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(494, 94).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSD), PartPose.offsetAndRotation(-13.7F, -7.0F, 40.0F, 0.0F, -1.2799F, -1.5708F));
        trim.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(501, 94).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSD), PartPose.offsetAndRotation(-13.7F, -7.0F, 40.0F, -1.5708F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(61, 95).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSD), PartPose.offsetAndRotation(-13.7F, -7.0F, 40.0F, -3.1416F, -1.2799F, 1.5708F));
        trim.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(68, 95).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSD), PartPose.offsetAndRotation(-13.7F, -7.0F, 40.0F, -3.1416F, -0.989F, 1.5708F));
        trim.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(75, 95).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSD), PartPose.offsetAndRotation(-13.7F, -7.0F, 40.0F, -3.1416F, -0.6981F, 1.5708F));
        trim.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(82, 95).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSEDU), PartPose.offsetAndRotation(-13.7F, -7.0F, 40.0F, -3.1416F, -0.4072F, 1.5708F));
        trim.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(28, 153).addBox(-2.5F, -2.4F, -0.7798F, 5.0F, 2.4F, 1.5596F, D), PartPose.offsetAndRotation(0.0F, -14.1F, -2.0F, -1.2566F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(42, 153).addBox(-2.5F, -2.4F, -0.7798F, 5.0F, 2.4F, 1.5596F, D), PartPose.offsetAndRotation(0.0F, -14.1F, -2.0F, -0.6283F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(56, 153).addBox(-2.5F, -2.4F, -0.7798F, 5.0F, 2.4F, 1.5596F, D), PartPose.offsetAndRotation(0.0F, -14.1F, -2.0F, 0.0F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(70, 153).addBox(-2.5F, -2.4F, -0.7798F, 5.0F, 2.4F, 1.5596F, D), PartPose.offsetAndRotation(0.0F, -14.1F, -2.0F, 0.6283F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(84, 153).addBox(-2.5F, -2.4F, -0.7798F, 5.0F, 2.4F, 1.5596F, D), PartPose.offsetAndRotation(0.0F, -14.1F, -2.0F, 1.2566F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(98, 153).addBox(-2.5F, -2.4F, -0.7798F, 5.0F, 2.4F, 1.5596F, D), PartPose.offsetAndRotation(0.0F, -14.1F, -2.0F, 1.885F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(112, 153).addBox(-2.5F, -2.4F, -0.7798F, 5.0F, 2.4F, 1.5596F, D), PartPose.offsetAndRotation(0.0F, -14.1F, -2.0F, 2.5133F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(126, 156).addBox(-2.5F, -2.4F, -0.7798F, 5.0F, 2.4F, 1.5596F, D), PartPose.offsetAndRotation(0.0F, -14.1F, -2.0F, 3.1416F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(140, 156).addBox(-2.5F, -2.4F, -0.7798F, 5.0F, 2.4F, 1.5596F, D), PartPose.offsetAndRotation(0.0F, -14.1F, -2.0F, -2.5133F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(154, 156).addBox(-2.5F, -2.4F, -0.7798F, 5.0F, 2.4F, 1.5596F, D), PartPose.offsetAndRotation(0.0F, -14.1F, -2.0F, -1.885F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(422, 143).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -11.6F, -2.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(432, 143).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -16.6F, -2.0F, -1.5708F, 0.0F, 0.0F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(68, 169).addBox(-2.2F, -31.2F, -55.0F, 4.4F, 1.2F, 1.4F, NSWED)
            .texOffs(323, 169).addBox(9.3F, -7.0F, -59.2F, 1.0F, 0.8F, 1.4F, NWEDU)
            .texOffs(396, 183).addBox(9.3F, -6.2F, -59.2F, 1.0F, 0.8F, 0.6F, NSWEU)
            .texOffs(333, 169).addBox(-10.3F, -7.0F, -59.2F, 1.0F, 0.8F, 1.4F, NWEDU)
            .texOffs(400, 183).addBox(-10.3F, -6.2F, -59.2F, 1.0F, 0.8F, 0.6F, NSWEU)
            .texOffs(0, 185).addBox(0.0F, -11.7F, -58.6F, 9.0F, 0.7F, 0.3F, NEDU)
            .texOffs(19, 185).addBox(-9.0F, -11.7F, -58.6F, 9.0F, 0.7F, 0.3F, NWDU)
            .texOffs(0, 176).addBox(-13.4F, -32.2F, -32.4F, 26.8F, 0.45F, 1.2F, NWEDU)
            .texOffs(62, 184).addBox(-14.8F, -32.0F, -27.5F, 29.6F, 0.4F, 0.22F, SDU)
            .texOffs(363, 183).addBox(12.3F, -31.75F, -27.5F, 2.2F, 1.1F, 0.35F, SWD)
            .texOffs(369, 183).addBox(-14.5F, -31.75F, -27.5F, 2.2F, 1.1F, 0.35F, SED)
            .texOffs(375, 183).addBox(-4.7F, -31.75F, -27.5F, 2.2F, 1.1F, 0.35F, SWED)
            .texOffs(163, 182).addBox(-10.6F, -30.1F, -28.3F, 5.2F, 1.2F, 0.3F, SWE)
            .texOffs(383, 171).addBox(-4.0F, -30.0F, -22.4F, 1.2F, 1.4F, 1.2F, NSWED)
            .texOffs(388, 171).addBox(-14.6F, -24.5F, -23.6F, 0.5F, 0.5F, 1.6F, NSED)
            .texOffs(393, 171).addBox(14.1F, -24.5F, -23.6F, 0.5F, 0.5F, 1.6F, SWD)
            .texOffs(34, 182).addBox(9.6F, -3.4F, 50.65F, 8.2F, 1.4F, 0.25F, SWEDU)
            .texOffs(51, 182).addBox(-17.8F, -3.4F, 50.65F, 8.2F, 1.4F, 0.25F, SWEDU), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(392, 179).addBox(-6.863F, -0.42F, -0.3F, 13.7259F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.5166F, -38.4553F, -29.85F, -1.5708F, 0.2054F, 1.4963F));
        trim_detail.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(421, 179).addBox(-6.8629F, -0.42F, -0.3F, 13.7259F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.5166F, -38.4553F, -29.85F, -1.5708F, 0.2054F, 1.6453F));
        trim_detail.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(58, 180).addBox(-6.6304F, -0.42F, -0.3F, 13.2609F, 0.84F, 0.6F, SEDU), PartPose.offsetAndRotation(14.5091F, -38.5553F, -8.95F, -1.5708F, -0.0604F, 1.4963F));
        trim_detail.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(86, 180).addBox(-6.6305F, -0.42F, -0.3F, 13.2609F, 0.84F, 0.6F, NEDU), PartPose.offsetAndRotation(-14.5091F, -38.5553F, -8.95F, -1.5708F, -0.0604F, 1.6453F));
        trim_detail.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(332, 179).addBox(-6.8629F, -0.24F, -0.5F, 13.7259F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(13.9149F, -38.5F, -30.2F, -1.5708F, 0.2054F, 1.4963F));
        trim_detail.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(362, 179).addBox(-6.863F, -0.24F, -0.5F, 13.7259F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-13.9149F, -38.5F, -30.2F, -1.5708F, 0.2054F, 1.6453F));
        trim_detail.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(0, 180).addBox(-6.6305F, -0.24F, -0.5F, 13.2609F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(13.9075F, -38.6F, -8.6F, -1.5708F, -0.0604F, 1.4963F));
        trim_detail.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(29, 180).addBox(-6.6304F, -0.24F, -0.5F, 13.2609F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-13.9075F, -38.6F, -8.6F, -1.5708F, -0.0604F, 1.6453F));
        trim_detail.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(178, 184).addBox(-10.3F, -0.25F, -0.25F, 20.6F, 0.5F, 0.5F, SWEDU), PartPose.offsetAndRotation(15.6475F, -32.7074F, -19.7F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(221, 184).addBox(-10.3F, -0.25F, -0.25F, 20.6F, 0.5F, 0.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(-15.6475F, -32.7074F, -19.7F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(431, 177).addBox(-9.7F, -0.3F, -0.3F, 19.4F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.8293F, -45.0149F, -18.9F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(471, 177).addBox(-9.7F, -0.3F, -0.3F, 19.4F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.8293F, -45.0149F, -18.9F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(508, 18).addBox(-0.4F, -13.2F, -0.3F, 0.8F, 12.6F, 0.6F, NSWED), PartPose.offsetAndRotation(0.0F, -31.8F, -31.6F, 0.2059F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(72, 185).addBox(-2.0785F, -0.22F, -0.22F, 4.1569F, 0.44F, 0.44F, NSEDU), PartPose.offsetAndRotation(17.0F, -25.4F, -46.0F, -1.5708F, -0.1937F, 1.7682F));
        trim_detail.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(0, 178).addBox(-9.0022F, -0.3F, -0.3F, 18.0044F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(16.7F, -28.0F, -30.2F, -1.5708F, 0.0222F, 1.5708F));
        trim_detail.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(280, 180).addBox(-6.0F, -0.3F, -0.3F, 12.0F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(16.6F, -24.0F, -10.4F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(9, 119).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, 0.5236F));
        trim_detail.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(12, 119).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(15, 119).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, 2.618F));
        trim_detail.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(508, 120).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, -2.618F));
        trim_detail.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(243, 121).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(246, 121).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, -0.5236F));
        trim_detail.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(82, 185).addBox(-2.0785F, -0.22F, -0.22F, 4.1569F, 0.44F, 0.44F, NSEDU), PartPose.offsetAndRotation(-17.0F, -25.4F, -46.0F, -1.5708F, -0.1937F, 1.3734F));
        trim_detail.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(38, 178).addBox(-9.0022F, -0.3F, -0.3F, 18.0044F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-16.7F, -28.0F, -30.2F, -1.5708F, 0.0222F, 1.5708F));
        trim_detail.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(306, 180).addBox(-6.0F, -0.3F, -0.3F, 12.0F, 0.6F, 0.6F, SWEDU), PartPose.offsetAndRotation(-16.6F, -24.0F, -10.4F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(249, 121).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(-5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, 0.5236F));
        trim_detail.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(252, 121).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(-5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(255, 121).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(-5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, 2.618F));
        trim_detail.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(258, 121).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(-5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, -2.618F));
        trim_detail.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(261, 121).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(-5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(264, 121).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(-5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, -0.5236F));
        trim_detail.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(381, 183).addBox(-15.8F, -29.15F, -15.87F, 2.2F, 1.1F, 0.08F, NE)
            .texOffs(504, 183).addBox(-16.0F, -29.05F, -16.4F, 2.8F, 0.5F, 0.45F, NWEDU)
            .texOffs(386, 183).addBox(-15.8F, -29.15F, 15.83F, 2.2F, 1.1F, 0.08F, SU)
            .texOffs(503, 184).addBox(-16.0F, -29.05F, 15.95F, 2.8F, 0.5F, 0.45F, SWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(184, 182).addBox(-1.8248F, -0.3F, -0.3F, 3.6497F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(17.6F, -30.54F, -27.9F, -3.1416F, -0.1651F, 3.1416F));
        trim_detail.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(193, 182).addBox(-1.8248F, -0.3F, -0.3F, 3.6497F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(17.6F, -37.8F, -27.9F, -3.1416F, -0.1651F, 3.1416F));
        trim_detail.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(202, 182).addBox(-1.8248F, -0.3F, -0.3F, 3.6497F, 0.6F, 0.6F, NSDU), PartPose.offsetAndRotation(-17.6F, -30.54F, -27.9F, 0.0F, -0.1651F, 0.0F));
        trim_detail.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(211, 182).addBox(-1.8248F, -0.3F, -0.3F, 3.6497F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(-17.6F, -37.8F, -27.9F, 0.0F, -0.1651F, 0.0F));
        trim_detail.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(343, 169).addBox(-11.4F, 18.0F, -47.8F, 1.4F, 2.0F, 1.0F, WEDU)
            .texOffs(348, 169).addBox(10.0F, 18.0F, -47.8F, 1.4F, 2.0F, 1.0F, WEDU)
            .texOffs(283, 113).addBox(-14.6F, 17.2F, -22.8F, 1.2F, 6.6F, 0.8F, NEU)
            .texOffs(287, 113).addBox(13.4F, 17.2F, -22.8F, 1.2F, 6.6F, 0.8F, NW), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(479, 184).addBox(-5.8138F, -0.18F, -0.18F, 11.6276F, 0.36F, 0.36F, NSWDU), PartPose.offsetAndRotation(-13.4F, -52.2F, -11.0F, -1.5708F, 0.0689F, 1.5708F));
        trim_detail.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(38, 185).addBox(-4.3186F, -0.18F, -0.18F, 8.6371F, 0.36F, 0.36F, NSWDU), PartPose.offsetAndRotation(13.4F, -50.7F, -11.0F, -1.5708F, 0.0928F, 1.5708F));
        trim_detail.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(411, 171).addBox(-19.0F, -1.0F, -0.4142F, 38.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-16.6F, -32.0F, -5.8F, -1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(0, 172).addBox(-19.0F, -1.0F, -0.4142F, 38.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-16.6F, -32.0F, -5.8F, -0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(78, 172).addBox(-19.0F, -1.0F, -0.4142F, 38.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-16.6F, -32.0F, -5.8F, 0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(156, 172).addBox(-19.0F, -1.0F, -0.4142F, 38.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-16.6F, -32.0F, -5.8F, 1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(234, 172).addBox(-19.0F, -1.0F, -0.4142F, 38.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-16.6F, -32.0F, -5.8F, 1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(411, 173).addBox(-19.0F, -1.0F, -0.4142F, 38.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-16.6F, -32.0F, -5.8F, 2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(0, 174).addBox(-19.0F, -1.0F, -0.4142F, 38.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-16.6F, -32.0F, -5.8F, -2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(78, 174).addBox(-19.0F, -1.0F, -0.4142F, 38.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-16.6F, -32.0F, -5.8F, -1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(207, 169).addBox(-1.1F, -1.1F, -0.4556F, 2.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-16.6F, -51.8733F, -5.5823F, -1.1781F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(214, 169).addBox(-1.1F, -1.1F, -0.4556F, 2.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-16.6F, -51.8733F, -5.5823F, -0.3927F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(221, 169).addBox(-1.1F, -1.1F, -0.4556F, 2.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-16.6F, -51.8733F, -5.5823F, 0.3927F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(228, 169).addBox(-1.1F, -1.1F, -0.4556F, 2.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-16.6F, -51.8733F, -5.5823F, 1.1781F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(235, 169).addBox(-1.1F, -1.1F, -0.4556F, 2.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-16.6F, -51.8733F, -5.5823F, 1.9635F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(242, 169).addBox(-1.1F, -1.1F, -0.4556F, 2.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-16.6F, -51.8733F, -5.5823F, 2.7489F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(249, 169).addBox(-1.1F, -1.1F, -0.4556F, 2.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-16.6F, -51.8733F, -5.5823F, -2.7489F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(256, 169).addBox(-1.1F, -1.1F, -0.4556F, 2.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-16.6F, -51.8733F, -5.5823F, -1.9635F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(391, 183).addBox(-17.2F, -53.08F, -6.4F, 1.2F, 0.28F, 1.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -0.1118F, -12.5103F, -0.2443F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(0, 160).addBox(-44.0F, -0.55F, -0.55F, 88.0F, 1.1F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -9.0F, 2.0F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(404, 183).addBox(-0.3728F, -0.9F, -0.4F, 0.7456F, 0.9F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -13.8F, -7.4F, -1.5708F, 0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(408, 183).addBox(-0.3728F, -0.9F, -0.4F, 0.7456F, 0.9F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -13.8F, -7.4F, -1.5708F, 1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(412, 183).addBox(-0.3728F, -0.9F, -0.4F, 0.7456F, 0.9F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -13.8F, -7.4F, 1.5708F, 1.1781F, 3.1416F));
        trim_detail.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(416, 183).addBox(-0.3728F, -0.9F, -0.4F, 0.7456F, 0.9F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -13.8F, -7.4F, 1.5708F, 0.3927F, 3.1416F));
        trim_detail.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(420, 183).addBox(-0.3728F, -0.9F, -0.4F, 0.7456F, 0.9F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -13.8F, -7.4F, 1.5708F, -0.3927F, -3.1416F));
        trim_detail.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(424, 183).addBox(-0.3728F, -0.9F, -0.4F, 0.7456F, 0.9F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -13.8F, -7.4F, 1.5708F, -1.1781F, -3.1416F));
        trim_detail.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(428, 183).addBox(-0.3728F, -0.9F, -0.4F, 0.7456F, 0.9F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -13.8F, -7.4F, -1.5708F, -1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(432, 183).addBox(-0.3728F, -0.9F, -0.4F, 0.7456F, 0.9F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -13.8F, -7.4F, -1.5708F, -0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(332, 183).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, 0.4174F, -0.131F, 0.2864F));
        trim_detail.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(332, 183).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, 0.2675F, -0.3489F, 0.8951F));
        trim_detail.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(332, 183).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(332, 183).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, -0.2675F, -0.3489F, 2.2465F));
        trim_detail.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(332, 183).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, SU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, -0.4174F, -0.131F, 2.8552F));
        trim_detail.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(332, 183).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, -0.4174F, 0.131F, -2.8552F));
        trim_detail.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(332, 183).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, -0.2675F, 0.3489F, -2.2465F));
        trim_detail.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(332, 183).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(332, 183).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, 0.2675F, 0.3489F, -0.8951F));
        trim_detail.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(332, 183).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, 0.4174F, 0.131F, -0.2864F));
        trim_detail.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(378, 156).addBox(7.65F, -34.1F, -24.12F, 0.7F, 3.1F, 0.24F, NSWE), PartPose.offsetAndRotation(-22.6F, -47.9933F, -5.6296F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(378, 156).addBox(7.65F, -34.1F, -24.12F, 0.7F, 3.1F, 0.24F, NSE), PartPose.offsetAndRotation(38.6F, -33.4924F, 1.1323F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(378, 156).addBox(7.65F, -34.1F, -24.12F, 0.7F, 3.1F, 0.24F, SWE), PartPose.offsetAndRotation(16.0F, -68.4759F, -15.1807F, -0.4363F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(174, 182).addBox(-28.0F, -31.1F, -8.5F, 3.7F, 1.0F, 1.0F, NSD), PartPose.offsetAndRotation(0.0F, -13.0098F, 10.6835F, 1.5708F, -1.1345F, -1.5708F));
        trim_detail.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(92, 185).addBox(8.4F, -30.75F, -25.6F, 2.0F, 0.25F, 0.3F, SEDU)
            .texOffs(97, 185).addBox(5.6F, -30.75F, -25.6F, 2.0F, 0.25F, 0.3F, SWD), PartPose.offsetAndRotation(0.0F, -13.0098F, 10.6835F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(458, 183).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(9.6F, -18.4F, -29.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(461, 183).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWD), PartPose.offsetAndRotation(8.0F, -18.4F, -29.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(464, 183).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(6.4F, -18.4F, -29.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(56, 185).addBox(-3.6069F, -0.25F, -0.25F, 7.2139F, 0.5F, 0.5F, NSDU), PartPose.offsetAndRotation(-3.0F, -25.9F, -23.6F, 1.3178F, 0.5225F, 1.4425F));
        trim_detail.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(100, 182).addBox(5.0F, -37.7F, -15.5F, 6.0F, 0.7F, 1.1F, NSWED)
            .texOffs(469, 183).addBox(8.9F, -39.0F, -15.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(471, 183).addBox(6.7F, -39.0F, -15.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(509, 73).addBox(11.7F, -37.5F, -14.3F, 0.8F, 9.5F, 0.15F, NSWED)
            .texOffs(115, 182).addBox(-11.0F, -37.7F, -15.5F, 6.0F, 0.7F, 1.1F, NSWED)
            .texOffs(473, 183).addBox(-7.1F, -39.0F, -15.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(475, 183).addBox(-9.3F, -39.0F, -15.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(509, 83).addBox(-12.5F, -37.5F, -14.3F, 0.8F, 9.5F, 0.15F, NSWED), PartPose.offsetAndRotation(0.0F, 2.6052F, -5.6131F, -0.2094F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(103, 176).addBox(-9.8F, -0.8F, -0.3314F, 19.6F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(0.0F, -17.0F, 58.0F, -2.7489F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(144, 176).addBox(-9.8F, -0.8F, -0.3314F, 19.6F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(0.0F, -17.0F, 58.0F, -1.9635F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(185, 176).addBox(-9.8F, -0.8F, -0.3314F, 19.6F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(0.0F, -17.0F, 58.0F, -1.1781F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(226, 176).addBox(-9.8F, -0.8F, -0.3314F, 19.6F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(0.0F, -17.0F, 58.0F, -0.3927F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(267, 176).addBox(-9.8F, -0.8F, -0.3314F, 19.6F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(0.0F, -17.0F, 58.0F, 0.3927F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(308, 176).addBox(-9.8F, -0.8F, -0.3314F, 19.6F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(0.0F, -17.0F, 58.0F, 1.1781F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(349, 177).addBox(-9.8F, -0.8F, -0.3314F, 19.6F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(0.0F, -17.0F, 58.0F, 1.9635F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(390, 177).addBox(-9.8F, -0.8F, -0.3314F, 19.6F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(0.0F, -17.0F, 58.0F, 2.7489F, 0.0F, -3.1416F));
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create()
            .texOffs(495, 127).addBox(12.8F, -19.7F, -54.1F, 3.8F, 4.5F, 0.7F, NWEDU)
            .texOffs(184, 169).addBox(10.0F, -10.6F, -58.8F, 3.2F, 2.2F, 0.6F, NWEDU)
            .texOffs(27, 132).addBox(-16.6F, -19.7F, -54.1F, 3.8F, 4.5F, 0.7F, NWEDU)
            .texOffs(192, 169).addBox(-13.2F, -10.6F, -58.8F, 3.2F, 2.2F, 0.6F, NWEDU)
            .texOffs(237, 156).addBox(9.1F, -47.9F, -28.5F, 1.8F, 1.3F, 2.1F, CubeDeformation.NONE)
            .texOffs(245, 156).addBox(4.1F, -47.9F, -28.5F, 1.8F, 1.3F, 2.1F, CubeDeformation.NONE)
            .texOffs(253, 156).addBox(-0.9F, -47.9F, -28.5F, 1.8F, 1.3F, 2.1F, CubeDeformation.NONE)
            .texOffs(261, 156).addBox(-5.9F, -47.9F, -28.5F, 1.8F, 1.3F, 2.1F, CubeDeformation.NONE)
            .texOffs(269, 156).addBox(-10.9F, -47.9F, -28.5F, 1.8F, 1.3F, 2.1F, CubeDeformation.NONE)
            .texOffs(80, 169).addBox(5.4F, -34.3F, -27.05F, 5.2F, 2.4F, 0.4F, SWE)
            .texOffs(216, 156).addBox(-2.3F, -33.9F, -27.4F, 4.6F, 2.9F, 0.5F, NSWED)
            .texOffs(345, 156).addBox(13.72F, -15.0F, 58.6F, 1.56F, 3.4F, 0.5F, SWEDU)
            .texOffs(350, 156).addBox(11.92F, -15.0F, 58.6F, 1.56F, 3.4F, 0.5F, SWEDU)
            .texOffs(355, 156).addBox(-13.48F, -15.0F, 58.6F, 1.56F, 3.4F, 0.5F, SWEDU)
            .texOffs(360, 156).addBox(-15.28F, -15.0F, 58.6F, 1.56F, 3.4F, 0.5F, SWEDU), PartPose.offset(0.0F, 24.0F, 0.0F));
        lights.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(181, 113).addBox(8.12F, 16.4F, -50.8F, 3.76F, 5.2F, 2.2F, NWEDU)
            .texOffs(194, 113).addBox(4.12F, 16.4F, -50.8F, 3.76F, 5.2F, 2.2F, NWEDU)
            .texOffs(207, 113).addBox(0.12F, 16.4F, -50.8F, 3.76F, 5.2F, 2.2F, NWEDU)
            .texOffs(220, 113).addBox(-3.88F, 16.4F, -50.8F, 3.76F, 5.2F, 2.2F, NWEDU)
            .texOffs(233, 113).addBox(-7.88F, 16.4F, -50.8F, 3.76F, 5.2F, 2.2F, NWEDU)
            .texOffs(246, 113).addBox(-11.88F, 16.4F, -50.8F, 3.76F, 5.2F, 2.2F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        PartDefinition lights_detail = lights.addOrReplaceChild("detail", CubeListBuilder.create(), PartPose.ZERO);
        lights_detail.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(220, 182).addBox(-47.4F, -20.6F, -18.3F, 3.0F, 1.2F, 0.65F, CubeDeformation.NONE)
            .texOffs(228, 182).addBox(-47.4F, -20.6F, 17.7F, 3.0F, 1.2F, 0.65F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
    }

    private static void signalL(PartDefinition root) {
        root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(194, 156).addBox(12.67F, -14.93F, -54.18F, 4.06F, 2.46F, 0.91F, CubeDeformation.NONE)
            .texOffs(137, 144).addBox(15.39F, -15.13F, 58.47F, 1.82F, 3.66F, 0.76F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void signalR(PartDefinition root) {
        root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(205, 156).addBox(-16.73F, -14.93F, -54.18F, 4.06F, 2.46F, 0.91F, CubeDeformation.NONE)
            .texOffs(143, 144).addBox(-17.21F, -15.13F, 58.47F, 1.82F, 3.66F, 0.76F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void wheelFl(PartDefinition root) {
        PartDefinition wheel_fl = root.addOrReplaceChild("wheel_fl", CubeListBuilder.create()
            .texOffs(467, 183).addBox(1.8172F, -1.6955F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(467, 183).addBox(1.8172F, -0.8499F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(467, 183).addBox(1.8172F, 0.3459F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(467, 183).addBox(1.8172F, 1.1915F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(467, 183).addBox(1.8172F, 1.1915F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(467, 183).addBox(1.8172F, 0.3459F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(467, 183).addBox(1.8172F, -0.8499F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(467, 183).addBox(1.8172F, -1.6955F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offset(14.5F, 17.0F, -38.0F));
        wheel_fl.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(505, 127).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_fl.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(505, 127).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_fl.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(505, 127).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(505, 127).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_fl.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(505, 127).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_fl.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(505, 127).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_fl.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(505, 127).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_fl.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(505, 127).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(505, 127).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_fl.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(505, 127).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_fl.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(505, 127).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_fl.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(505, 127).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_fl.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(505, 127).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(505, 127).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_fl.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(505, 127).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_fl.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(505, 127).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_fl.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(505, 127).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_fl.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(505, 127).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(505, 127).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_fl.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(505, 127).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_fl.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(388, 35).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(2.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(288, 36).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-2.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(373, 171).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(373, 171).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(373, 171).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(373, 171).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(373, 171).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(373, 171).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(373, 171).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(373, 171).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(373, 171).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(373, 171).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(373, 171).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(373, 171).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(373, 171).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(373, 171).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(373, 171).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(373, 171).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(89, 104).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(1.8672F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(125, 104).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(0.7672F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(378, 171).addBox(-38.868F, -7.868F, -16.6472F, 1.736F, 1.736F, 0.48F, NWEDU), PartPose.offsetAndRotation(-14.5F, 7.0F, 38.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(403, 171).addBox(-0.38F, -0.6076F, -0.6076F, 0.4F, 1.2152F, 1.2152F, NEDU), PartPose.offsetAndRotation(2.1472F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelFr(PartDefinition root) {
        PartDefinition wheel_fr = root.addOrReplaceChild("wheel_fr", CubeListBuilder.create(), PartPose.offset(-14.5F, 17.0F, -38.0F));
        wheel_fr.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(505, 127).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_fr.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(505, 127).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_fr.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(505, 127).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(505, 127).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_fr.addOrReplaceChild("r394", CubeListBuilder.create()
            .texOffs(505, 127).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_fr.addOrReplaceChild("r395", CubeListBuilder.create()
            .texOffs(505, 127).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_fr.addOrReplaceChild("r396", CubeListBuilder.create()
            .texOffs(505, 127).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_fr.addOrReplaceChild("r397", CubeListBuilder.create()
            .texOffs(505, 127).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r398", CubeListBuilder.create()
            .texOffs(505, 127).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_fr.addOrReplaceChild("r399", CubeListBuilder.create()
            .texOffs(505, 127).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_fr.addOrReplaceChild("r400", CubeListBuilder.create()
            .texOffs(505, 127).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_fr.addOrReplaceChild("r401", CubeListBuilder.create()
            .texOffs(505, 127).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_fr.addOrReplaceChild("r402", CubeListBuilder.create()
            .texOffs(505, 127).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r403", CubeListBuilder.create()
            .texOffs(505, 127).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_fr.addOrReplaceChild("r404", CubeListBuilder.create()
            .texOffs(505, 127).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_fr.addOrReplaceChild("r405", CubeListBuilder.create()
            .texOffs(505, 127).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_fr.addOrReplaceChild("r406", CubeListBuilder.create()
            .texOffs(505, 127).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_fr.addOrReplaceChild("r407", CubeListBuilder.create()
            .texOffs(505, 127).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r408", CubeListBuilder.create()
            .texOffs(505, 127).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_fr.addOrReplaceChild("r409", CubeListBuilder.create()
            .texOffs(505, 127).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_fr.addOrReplaceChild("r410", CubeListBuilder.create()
            .texOffs(388, 35).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-2.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r411", CubeListBuilder.create()
            .texOffs(288, 36).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(2.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r412", CubeListBuilder.create()
            .texOffs(373, 171).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r413", CubeListBuilder.create()
            .texOffs(373, 171).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r414", CubeListBuilder.create()
            .texOffs(373, 171).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r415", CubeListBuilder.create()
            .texOffs(373, 171).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r416", CubeListBuilder.create()
            .texOffs(373, 171).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r417", CubeListBuilder.create()
            .texOffs(373, 171).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r418", CubeListBuilder.create()
            .texOffs(373, 171).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r419", CubeListBuilder.create()
            .texOffs(373, 171).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r420", CubeListBuilder.create()
            .texOffs(373, 171).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r421", CubeListBuilder.create()
            .texOffs(373, 171).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r422", CubeListBuilder.create()
            .texOffs(373, 171).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r423", CubeListBuilder.create()
            .texOffs(373, 171).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r424", CubeListBuilder.create()
            .texOffs(373, 171).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r425", CubeListBuilder.create()
            .texOffs(373, 171).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r426", CubeListBuilder.create()
            .texOffs(373, 171).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r427", CubeListBuilder.create()
            .texOffs(373, 171).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r428", CubeListBuilder.create()
            .texOffs(89, 104).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8672F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r429", CubeListBuilder.create()
            .texOffs(125, 104).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(-0.7672F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r430", CubeListBuilder.create()
            .texOffs(378, 171).addBox(-0.868F, -0.868F, -2.1472F, 1.736F, 1.736F, 0.48F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r431", CubeListBuilder.create()
            .texOffs(403, 171).addBox(-0.38F, -0.6076F, -0.6076F, 0.4F, 1.2152F, 1.2152F, NEDU), PartPose.offsetAndRotation(-2.1472F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r432", CubeListBuilder.create()
            .texOffs(467, 183).addBox(1.8172F, -1.6955F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(467, 183).addBox(1.8172F, -0.8499F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(467, 183).addBox(1.8172F, 0.3459F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(467, 183).addBox(1.8172F, 1.1915F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(467, 183).addBox(1.8172F, 1.1915F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(467, 183).addBox(1.8172F, 0.3459F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(467, 183).addBox(1.8172F, -0.8499F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(467, 183).addBox(1.8172F, -1.6955F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
    }

    private static void wheelRl(PartDefinition root) {
        PartDefinition wheel_rl = root.addOrReplaceChild("wheel_rl", CubeListBuilder.create()
            .texOffs(477, 183).addBox(2.25F, -1.6955F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(477, 183).addBox(2.25F, -0.8499F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(477, 183).addBox(2.25F, 0.3459F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(477, 183).addBox(2.25F, 1.1915F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(477, 183).addBox(2.25F, 1.1915F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(477, 183).addBox(2.25F, 0.3459F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(477, 183).addBox(2.25F, -0.8499F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(477, 183).addBox(2.25F, -1.6955F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offset(13.5F, 17.0F, 24.0F));
        wheel_rl.addOrReplaceChild("r433", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r434", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r435", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r436", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r437", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r438", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r439", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r440", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r441", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r442", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r443", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r444", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r445", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r446", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r447", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r448", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r449", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r450", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r451", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r452", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r453", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r454", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r455", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r456", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r457", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r458", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r459", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r460", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r461", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r462", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r463", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r464", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r465", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r466", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r467", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r468", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r469", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r470", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r471", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r472", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r473", CubeListBuilder.create()
            .texOffs(316, 36).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-0.27F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r474", CubeListBuilder.create()
            .texOffs(316, 36).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(0.27F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r475", CubeListBuilder.create()
            .texOffs(316, 36).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(4.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r476", CubeListBuilder.create()
            .texOffs(344, 36).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-4.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r477", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r478", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r479", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r480", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r481", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r482", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r483", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r484", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r485", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r486", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r487", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r488", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r489", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r490", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r491", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r492", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r493", CubeListBuilder.create()
            .texOffs(107, 104).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(2.3F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r494", CubeListBuilder.create()
            .texOffs(397, 104).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(1.2F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r495", CubeListBuilder.create()
            .texOffs(398, 171).addBox(23.132F, -7.868F, -16.08F, 1.736F, 1.736F, 0.48F, NWEDU), PartPose.offsetAndRotation(-13.5F, 7.0F, -24.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r496", CubeListBuilder.create()
            .texOffs(407, 171).addBox(-0.38F, -0.6076F, -0.6076F, 0.4F, 1.2152F, 1.2152F, NEDU), PartPose.offsetAndRotation(2.58F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelRr(PartDefinition root) {
        PartDefinition wheel_rr = root.addOrReplaceChild("wheel_rr", CubeListBuilder.create(), PartPose.offset(-13.5F, 17.0F, 24.0F));
        wheel_rr.addOrReplaceChild("r497", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r498", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r499", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r500", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r501", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r502", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r503", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r504", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r505", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r506", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r507", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r508", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r509", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r510", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r511", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r512", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r513", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r514", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r515", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r516", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r517", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r518", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r519", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r520", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r521", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r522", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r523", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r524", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r525", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r526", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r527", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r528", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r529", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r530", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r531", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r532", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r533", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r534", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r535", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r536", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r537", CubeListBuilder.create()
            .texOffs(316, 36).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(0.27F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r538", CubeListBuilder.create()
            .texOffs(316, 36).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-0.27F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r539", CubeListBuilder.create()
            .texOffs(316, 36).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-4.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r540", CubeListBuilder.create()
            .texOffs(344, 36).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(4.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r541", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r542", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r543", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r544", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r545", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r546", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r547", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r548", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r549", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r550", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r551", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r552", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r553", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r554", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r555", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r556", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r557", CubeListBuilder.create()
            .texOffs(107, 104).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(-2.3F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r558", CubeListBuilder.create()
            .texOffs(397, 104).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(-1.2F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r559", CubeListBuilder.create()
            .texOffs(398, 171).addBox(-0.868F, -0.868F, -2.58F, 1.736F, 1.736F, 0.48F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r560", CubeListBuilder.create()
            .texOffs(407, 171).addBox(-0.38F, -0.6076F, -0.6076F, 0.4F, 1.2152F, 1.2152F, NEDU), PartPose.offsetAndRotation(-2.58F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r561", CubeListBuilder.create()
            .texOffs(477, 183).addBox(2.25F, -1.6955F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(477, 183).addBox(2.25F, -0.8499F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(477, 183).addBox(2.25F, 0.3459F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(477, 183).addBox(2.25F, 1.1915F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(477, 183).addBox(2.25F, 1.1915F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(477, 183).addBox(2.25F, 0.3459F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(477, 183).addBox(2.25F, -0.8499F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(477, 183).addBox(2.25F, -1.6955F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
    }

    private static void wheelRl2(PartDefinition root) {
        PartDefinition wheel_rl2 = root.addOrReplaceChild("wheel_rl2", CubeListBuilder.create()
            .texOffs(477, 183).addBox(2.25F, -1.6955F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(477, 183).addBox(2.25F, -0.8499F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(477, 183).addBox(2.25F, 0.3459F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(477, 183).addBox(2.25F, 1.1915F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(477, 183).addBox(2.25F, 1.1915F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(477, 183).addBox(2.25F, 0.3459F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(477, 183).addBox(2.25F, -0.8499F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(477, 183).addBox(2.25F, -1.6955F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offset(13.5F, 17.0F, 40.0F));
        wheel_rl2.addOrReplaceChild("r562", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r563", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r564", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r565", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r566", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r567", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r568", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r569", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r570", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r571", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r572", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r573", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r574", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r575", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r576", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r577", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r578", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r579", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r580", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r581", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r582", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r583", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r584", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r585", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r586", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r587", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r588", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r589", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r590", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r591", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r592", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r593", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r594", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r595", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r596", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r597", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r598", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r599", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r600", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r601", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r602", CubeListBuilder.create()
            .texOffs(316, 36).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-0.27F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl2.addOrReplaceChild("r603", CubeListBuilder.create()
            .texOffs(316, 36).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(0.27F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl2.addOrReplaceChild("r604", CubeListBuilder.create()
            .texOffs(316, 36).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(4.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl2.addOrReplaceChild("r605", CubeListBuilder.create()
            .texOffs(344, 36).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-4.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl2.addOrReplaceChild("r606", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r607", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r608", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r609", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r610", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r611", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r612", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r613", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r614", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r615", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r616", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r617", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r618", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r619", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r620", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r621", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r622", CubeListBuilder.create()
            .texOffs(107, 104).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(2.3F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl2.addOrReplaceChild("r623", CubeListBuilder.create()
            .texOffs(397, 104).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(1.2F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl2.addOrReplaceChild("r624", CubeListBuilder.create()
            .texOffs(398, 171).addBox(39.132F, -7.868F, -16.08F, 1.736F, 1.736F, 0.48F, NWEDU), PartPose.offsetAndRotation(-13.5F, 7.0F, -40.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl2.addOrReplaceChild("r625", CubeListBuilder.create()
            .texOffs(407, 171).addBox(-0.38F, -0.6076F, -0.6076F, 0.4F, 1.2152F, 1.2152F, NEDU), PartPose.offsetAndRotation(2.58F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelRr2(PartDefinition root) {
        PartDefinition wheel_rr2 = root.addOrReplaceChild("wheel_rr2", CubeListBuilder.create(), PartPose.offset(-13.5F, 17.0F, 40.0F));
        wheel_rr2.addOrReplaceChild("r626", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r627", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r628", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r629", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r630", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r631", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r632", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r633", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r634", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r635", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r636", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r637", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r638", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r639", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r640", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r641", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r642", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r643", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r644", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r645", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r646", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r647", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r648", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r649", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r650", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r651", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r652", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r653", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r654", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r655", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r656", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r657", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r658", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r659", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r660", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r661", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r662", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r663", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r664", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r665", CubeListBuilder.create()
            .texOffs(478, 143).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r666", CubeListBuilder.create()
            .texOffs(316, 36).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(0.27F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr2.addOrReplaceChild("r667", CubeListBuilder.create()
            .texOffs(316, 36).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-0.27F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr2.addOrReplaceChild("r668", CubeListBuilder.create()
            .texOffs(316, 36).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-4.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr2.addOrReplaceChild("r669", CubeListBuilder.create()
            .texOffs(344, 36).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(4.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr2.addOrReplaceChild("r670", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r671", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r672", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r673", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r674", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r675", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r676", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r677", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r678", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r679", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r680", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r681", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r682", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r683", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r684", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r685", CubeListBuilder.create()
            .texOffs(335, 156).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r686", CubeListBuilder.create()
            .texOffs(107, 104).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(-2.3F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr2.addOrReplaceChild("r687", CubeListBuilder.create()
            .texOffs(397, 104).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(-1.2F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr2.addOrReplaceChild("r688", CubeListBuilder.create()
            .texOffs(398, 171).addBox(-0.868F, -0.868F, -2.58F, 1.736F, 1.736F, 0.48F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr2.addOrReplaceChild("r689", CubeListBuilder.create()
            .texOffs(407, 171).addBox(-0.38F, -0.6076F, -0.6076F, 0.4F, 1.2152F, 1.2152F, NEDU), PartPose.offsetAndRotation(-2.58F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
        wheel_rr2.addOrReplaceChild("r690", CubeListBuilder.create()
            .texOffs(477, 183).addBox(2.25F, -1.6955F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(477, 183).addBox(2.25F, -0.8499F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(477, 183).addBox(2.25F, 0.3459F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(477, 183).addBox(2.25F, 1.1915F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(477, 183).addBox(2.25F, 1.1915F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(477, 183).addBox(2.25F, 0.3459F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(477, 183).addBox(2.25F, -0.8499F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(477, 183).addBox(2.25F, -1.6955F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
    }

    private static void bed(PartDefinition root) {
        PartDefinition bed = root.addOrReplaceChild("bed", CubeListBuilder.create()
            .texOffs(24, 0).addBox(17.0F, -23.0F, -61.8F, 0.9F, 22.8F, 1.6F, NSEU)
            .texOffs(29, 0).addBox(17.0F, -23.0F, -51.6F, 0.9F, 22.8F, 1.6F, NSEU)
            .texOffs(34, 0).addBox(17.0F, -23.0F, -41.4F, 0.9F, 22.8F, 1.6F, NSEU)
            .texOffs(39, 0).addBox(17.0F, -23.0F, -31.2F, 0.9F, 22.8F, 1.6F, NSEU)
            .texOffs(44, 0).addBox(17.0F, -23.0F, -21.0F, 0.9F, 22.8F, 1.6F, NSEU)
            .texOffs(49, 0).addBox(17.0F, -23.0F, -10.8F, 0.9F, 22.8F, 1.6F, NSEU)
            .texOffs(54, 0).addBox(17.0F, -23.0F, -2.0F, 0.9F, 22.8F, 1.6F, NSEU)
            .texOffs(442, 143).addBox(14.0F, -24.0F, 0.0F, 2.8F, 2.8F, 2.0F, CubeDeformation.NONE)
            .texOffs(277, 156).addBox(13.0F, -3.4F, 0.6F, 2.0F, 2.2F, 1.6F, CubeDeformation.NONE)
            .texOffs(59, 0).addBox(-17.9F, -23.0F, -61.8F, 0.9F, 22.8F, 1.6F, NSWU)
            .texOffs(64, 0).addBox(-17.9F, -23.0F, -51.6F, 0.9F, 22.8F, 1.6F, NSWU)
            .texOffs(69, 0).addBox(-17.9F, -23.0F, -41.4F, 0.9F, 22.8F, 1.6F, NSWU)
            .texOffs(74, 0).addBox(-17.9F, -23.0F, -31.2F, 0.9F, 22.8F, 1.6F, NSWU)
            .texOffs(79, 0).addBox(-17.9F, -23.0F, -21.0F, 0.9F, 22.8F, 1.6F, NSWU)
            .texOffs(84, 0).addBox(-17.9F, -23.0F, -10.8F, 0.9F, 22.8F, 1.6F, NSWU)
            .texOffs(89, 0).addBox(-17.9F, -23.0F, -2.0F, 0.9F, 22.8F, 1.6F, NSWU)
            .texOffs(452, 143).addBox(-16.8F, -24.0F, 0.0F, 2.8F, 2.8F, 2.0F, CubeDeformation.NONE)
            .texOffs(285, 156).addBox(-15.0F, -3.4F, 0.6F, 2.0F, 2.2F, 1.6F, CubeDeformation.NONE)
            .texOffs(24, 25).addBox(0.0F, -15.25F, -63.0F, 17.0F, 13.65F, 1.0F, NSEU)
            .texOffs(60, 25).addBox(0.0F, -29.0F, -63.0F, 17.0F, 13.75F, 1.0F, NSE)
            .texOffs(96, 34).addBox(-17.0F, -15.25F, -63.0F, 17.0F, 13.65F, 1.0F, NSWU)
            .texOffs(132, 34).addBox(-17.0F, -29.0F, -63.0F, 17.0F, 13.75F, 1.0F, NSW)
            .texOffs(0, 0).addBox(11.2F, -28.8F, -63.9F, 1.6F, 28.4F, 0.9F, NWEDU)
            .texOffs(6, 0).addBox(3.2F, -28.8F, -63.9F, 1.6F, 28.4F, 0.9F, NWEDU)
            .texOffs(12, 0).addBox(-4.8F, -28.8F, -63.9F, 1.6F, 28.4F, 0.9F, NWEDU)
            .texOffs(18, 0).addBox(-12.8F, -28.8F, -63.9F, 1.6F, 28.4F, 0.9F, NWEDU)
            .texOffs(381, 95).addBox(0.0F, -36.2F, -63.0F, 17.0F, 7.2F, 1.0F, NSE)
            .texOffs(153, 96).addBox(-17.0F, -36.2F, -63.0F, 17.0F, 7.2F, 1.0F, NSW)
            .texOffs(118, 163).addBox(0.0F, -37.2F, -82.6F, 16.8F, 2.2F, 0.8F, NSEDU)
            .texOffs(154, 163).addBox(-16.8F, -37.2F, -82.6F, 16.8F, 2.2F, 0.8F, NSWDU)
            .texOffs(38, 40).addBox(0.0F, -12.75F, -0.6F, 16.8F, 10.95F, 1.2F, NSEU)
            .texOffs(168, 48).addBox(0.0F, -23.6F, -0.6F, 16.8F, 10.85F, 1.2F, NSED)
            .texOffs(416, 48).addBox(-16.8F, -12.75F, -0.6F, 16.8F, 10.95F, 1.2F, NSWU)
            .texOffs(453, 48).addBox(-16.8F, -23.6F, -0.6F, 16.8F, 10.85F, 1.2F, NSWD)
            .texOffs(150, 139).addBox(0.0F, -18.4F, 0.55F, 14.6F, 4.0F, 0.3F, SEDU)
            .texOffs(180, 139).addBox(-14.6F, -18.4F, 0.55F, 14.6F, 4.0F, 0.3F, SWDU), PartPose.offset(0.0F, 7.0F, 58.0F));
        bed.addOrReplaceChild("r691", CubeListBuilder.create()
            .texOffs(230, 0).addBox(0.0F, -11.5F, -18.6F, 17.0F, 15.5F, 1.8F, NSEU)
            .texOffs(268, 0).addBox(0.0F, -27.0F, -18.6F, 17.0F, 15.5F, 1.8F, NSE)
            .texOffs(306, 0).addBox(0.0F, -42.5F, -18.6F, 17.0F, 15.5F, 1.8F, NSE)
            .texOffs(344, 0).addBox(0.0F, -58.0F, -18.6F, 17.0F, 15.5F, 1.8F, NSED)
            .texOffs(382, 0).addBox(-17.0F, -11.5F, -18.6F, 17.0F, 15.5F, 1.8F, NSWU)
            .texOffs(420, 0).addBox(-17.0F, -27.0F, -18.6F, 17.0F, 15.5F, 1.8F, NSW)
            .texOffs(458, 0).addBox(-17.0F, -42.5F, -18.6F, 17.0F, 15.5F, 1.8F, NSW)
            .texOffs(230, 18).addBox(-17.0F, -58.0F, -18.6F, 17.0F, 15.5F, 1.8F, NSWD)
            .texOffs(496, 0).addBox(15.7F, -11.25F, -41.6F, 2.3F, 15.65F, 1.6F, NSWEU)
            .texOffs(504, 0).addBox(15.7F, -27.0F, -41.6F, 2.3F, 15.75F, 1.6F, NSWE)
            .texOffs(340, 18).addBox(15.7F, -42.5F, -41.6F, 2.3F, 15.5F, 1.6F, NSWE)
            .texOffs(348, 18).addBox(15.7F, -58.2F, -41.6F, 2.3F, 15.7F, 1.6F, NSWED)
            .texOffs(356, 18).addBox(-18.0F, -11.25F, -41.6F, 2.3F, 15.65F, 1.6F, NSWEU)
            .texOffs(364, 18).addBox(-18.0F, -27.0F, -41.6F, 2.3F, 15.75F, 1.6F, NSWE)
            .texOffs(372, 18).addBox(-18.0F, -42.5F, -41.6F, 2.3F, 15.5F, 1.6F, NSWE)
            .texOffs(380, 18).addBox(-18.0F, -58.2F, -41.6F, 2.3F, 15.7F, 1.6F, NSWED)
            .texOffs(423, 73).addBox(0.0F, 14.0F, -54.0F, 16.6F, 10.0F, 1.0F, NSE)
            .texOffs(459, 73).addBox(0.0F, 4.0F, -54.0F, 16.6F, 10.0F, 1.0F, NSED)
            .texOffs(62, 74).addBox(-16.6F, 14.0F, -54.0F, 16.6F, 10.0F, 1.0F, NSW)
            .texOffs(98, 74).addBox(-16.6F, 4.0F, -54.0F, 16.6F, 10.0F, 1.0F, NSWD), PartPose.offsetAndRotation(0.0F, 17.0F, -58.0F, -1.5708F, 0.0F, 0.0F));
        bed.addOrReplaceChild("r692", CubeListBuilder.create()
            .texOffs(270, 50).addBox(-4.0F, -29.25F, -17.0F, 15.5F, 10.65F, 0.8F, NS)
            .texOffs(303, 50).addBox(11.5F, -29.25F, -17.0F, 15.5F, 10.65F, 0.8F, NS)
            .texOffs(336, 50).addBox(27.0F, -29.25F, -17.0F, 15.5F, 10.65F, 0.8F, NS)
            .texOffs(38, 53).addBox(42.5F, -29.25F, -17.0F, 15.5F, 10.65F, 0.8F, NSE)
            .texOffs(0, 57).addBox(-4.0F, -40.0F, -17.0F, 15.5F, 10.75F, 0.8F, NS)
            .texOffs(168, 61).addBox(11.5F, -40.0F, -17.0F, 15.5F, 10.75F, 0.8F, NS)
            .texOffs(412, 61).addBox(27.0F, -40.0F, -17.0F, 15.5F, 10.75F, 0.8F, NS)
            .texOffs(445, 61).addBox(42.5F, -40.0F, -17.0F, 15.5F, 10.75F, 0.8F, NSE)
            .texOffs(478, 61).addBox(-4.0F, -29.25F, 16.2F, 15.5F, 10.65F, 0.8F, NS)
            .texOffs(71, 62).addBox(11.5F, -29.25F, 16.2F, 15.5F, 10.65F, 0.8F, NS)
            .texOffs(104, 62).addBox(27.0F, -29.25F, 16.2F, 15.5F, 10.65F, 0.8F, NS)
            .texOffs(270, 62).addBox(42.5F, -29.25F, 16.2F, 15.5F, 10.65F, 0.8F, NSE)
            .texOffs(303, 62).addBox(-4.0F, -40.0F, 16.2F, 15.5F, 10.75F, 0.8F, NS)
            .texOffs(336, 62).addBox(11.5F, -40.0F, 16.2F, 15.5F, 10.75F, 0.8F, NS)
            .texOffs(369, 62).addBox(27.0F, -40.0F, 16.2F, 15.5F, 10.75F, 0.8F, NS)
            .texOffs(201, 63).addBox(42.5F, -40.0F, 16.2F, 15.5F, 10.75F, 0.8F, NSE), PartPose.offsetAndRotation(0.0F, 17.0F, -58.0F, 0.0F, -1.5708F, 0.0F));
        bed.addOrReplaceChild("r693", CubeListBuilder.create()
            .texOffs(149, 144).addBox(-30.8F, -1.8923F, 0.0F, 61.6F, 3.7845F, 0.0F, N), PartPose.offsetAndRotation(14.9F, -3.025F, -31.2F, -0.7574F, 1.5708F, 0.0F));
        bed.addOrReplaceChild("r694", CubeListBuilder.create()
            .texOffs(149, 148).addBox(-30.8F, -1.8923F, 0.0F, 61.6F, 3.7845F, 0.0F, N), PartPose.offsetAndRotation(-14.9F, -3.025F, -31.2F, -0.7574F, -1.5708F, 0.0F));
        bed.addOrReplaceChild("r695", CubeListBuilder.create()
            .texOffs(311, 169).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(15.4F, -30.4F, -62.4F, 0.0F, -1.5708F, 0.0F));
        bed.addOrReplaceChild("r696", CubeListBuilder.create()
            .texOffs(317, 169).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-15.4F, -30.4F, -62.4F, 0.0F, 1.5708F, 0.0F));
        PartDefinition bed_detail = bed.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(190, 163).addBox(0.0F, -4.4F, 0.5F, 16.8F, 1.4F, 0.9F, SEDU)
            .texOffs(226, 163).addBox(-16.8F, -4.4F, 0.5F, 16.8F, 1.4F, 0.9F, SWDU)
            .texOffs(262, 163).addBox(0.0F, -12.0F, 0.5F, 16.8F, 1.4F, 0.9F, SEDU)
            .texOffs(298, 163).addBox(-16.8F, -12.0F, 0.5F, 16.8F, 1.4F, 0.9F, SWDU)
            .texOffs(334, 163).addBox(0.0F, -22.4F, 0.5F, 16.8F, 1.4F, 0.9F, SEDU)
            .texOffs(370, 165).addBox(-16.8F, -22.4F, 0.5F, 16.8F, 1.4F, 0.9F, SWDU), PartPose.ZERO);
        bed_detail.addOrReplaceChild("r697", CubeListBuilder.create()
            .texOffs(76, 178).addBox(-4.0F, -28.8F, -17.85F, 15.5F, 1.0F, 0.5F, NWDU)
            .texOffs(108, 178).addBox(11.5F, -28.8F, -17.85F, 15.25F, 1.0F, 0.5F, NDU)
            .texOffs(140, 178).addBox(26.75F, -28.8F, -17.85F, 15.5F, 1.0F, 0.5F, NDU)
            .texOffs(172, 178).addBox(42.25F, -28.8F, -17.85F, 15.35F, 1.0F, 0.5F, NEDU)
            .texOffs(236, 182).addBox(0.8F, -41.2F, -18.1F, 3.4F, 0.9F, 0.3F, NWDU)
            .texOffs(244, 182).addBox(10.8F, -41.2F, -18.1F, 3.4F, 0.9F, 0.3F, NWDU)
            .texOffs(252, 182).addBox(20.8F, -41.2F, -18.1F, 3.4F, 0.9F, 0.3F, NWDU)
            .texOffs(260, 182).addBox(30.8F, -41.2F, -18.1F, 3.4F, 0.9F, 0.3F, NWDU)
            .texOffs(268, 182).addBox(40.8F, -41.2F, -18.1F, 3.4F, 0.9F, 0.3F, NWDU)
            .texOffs(276, 182).addBox(50.8F, -41.2F, -18.1F, 3.4F, 0.9F, 0.3F, NWDU)
            .texOffs(204, 178).addBox(-4.0F, -28.8F, 17.35F, 15.5F, 1.0F, 0.5F, SWDU)
            .texOffs(236, 178).addBox(11.5F, -28.8F, 17.35F, 15.25F, 1.0F, 0.5F, SDU)
            .texOffs(268, 178).addBox(26.75F, -28.8F, 17.35F, 15.5F, 1.0F, 0.5F, SDU)
            .texOffs(300, 178).addBox(42.25F, -28.8F, 17.35F, 15.35F, 1.0F, 0.5F, SEDU)
            .texOffs(284, 182).addBox(0.8F, -41.2F, 17.9F, 3.4F, 0.9F, 0.3F, SWEDU)
            .texOffs(292, 182).addBox(10.8F, -41.2F, 17.9F, 3.4F, 0.9F, 0.3F, SWEDU)
            .texOffs(300, 182).addBox(20.8F, -41.2F, 17.9F, 3.4F, 0.9F, 0.3F, SWEDU)
            .texOffs(308, 182).addBox(30.8F, -41.2F, 17.9F, 3.4F, 0.9F, 0.3F, SWEDU)
            .texOffs(316, 182).addBox(40.8F, -41.2F, 17.9F, 3.4F, 0.9F, 0.3F, SWEDU)
            .texOffs(324, 182).addBox(50.8F, -41.2F, 17.9F, 3.4F, 0.9F, 0.3F, SWEDU), PartPose.offsetAndRotation(0.0F, 17.0F, -58.0F, 0.0F, -1.5708F, 0.0F));
        bed_detail.addOrReplaceChild("r698", CubeListBuilder.create()
            .texOffs(156, 174).addBox(-16.2339F, -0.4F, -0.4F, 32.4678F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(18.4F, -20.3F, -46.5F, -1.5708F, -1.1044F, 1.5708F));
        bed_detail.addOrReplaceChild("r699", CubeListBuilder.create()
            .texOffs(479, 183).addBox(-5.8215F, -0.22F, -0.22F, 11.643F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(17.4F, -15.8F, 1.1F, -1.5708F, 0.086F, -1.5708F));
        bed_detail.addOrReplaceChild("r700", CubeListBuilder.create()
            .texOffs(223, 174).addBox(-16.2339F, -0.4F, -0.4F, 32.4678F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(-18.4F, -20.3F, -46.5F, -1.5708F, -1.1044F, 1.5708F));
        bed_detail.addOrReplaceChild("r701", CubeListBuilder.create()
            .texOffs(303, 184).addBox(-5.8215F, -0.22F, -0.22F, 11.643F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(-17.4F, -15.8F, 1.1F, -1.5708F, 0.086F, -1.5708F));
        bed_detail.addOrReplaceChild("r702", CubeListBuilder.create()
            .texOffs(94, 0).addBox(13.4F, 4.8F, -53.0F, 1.2F, 18.8F, 0.8F, SWEU)
            .texOffs(98, 0).addBox(4.4F, 4.8F, -53.0F, 1.2F, 18.8F, 0.8F, SWEU)
            .texOffs(102, 0).addBox(-5.6F, 4.8F, -53.0F, 1.2F, 18.8F, 0.8F, SWEU)
            .texOffs(106, 0).addBox(-14.6F, 4.8F, -53.0F, 1.2F, 18.8F, 0.8F, SWEU), PartPose.offsetAndRotation(0.0F, 17.0F, -58.0F, -1.5708F, 0.0F, 0.0F));
        bed_detail.addOrReplaceChild("r703", CubeListBuilder.create()
            .texOffs(380, 156).addBox(-15.4F, -1.3F, -0.5385F, 30.8F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(0.0F, -30.4F, -62.4F, -2.7489F, 0.0F, 3.1416F));
        bed_detail.addOrReplaceChild("r704", CubeListBuilder.create()
            .texOffs(444, 156).addBox(-15.4F, -1.3F, -0.5385F, 30.8F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(0.0F, -30.4F, -62.4F, -1.9635F, 0.0F, 3.1416F));
        bed_detail.addOrReplaceChild("r705", CubeListBuilder.create()
            .texOffs(380, 159).addBox(-15.4F, -1.3F, -0.5385F, 30.8F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(0.0F, -30.4F, -62.4F, -1.1781F, 0.0F, 3.1416F));
        bed_detail.addOrReplaceChild("r706", CubeListBuilder.create()
            .texOffs(444, 159).addBox(-15.4F, -1.3F, -0.5385F, 30.8F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(0.0F, -30.4F, -62.4F, -0.3927F, 0.0F, 3.1416F));
        bed_detail.addOrReplaceChild("r707", CubeListBuilder.create()
            .texOffs(179, 160).addBox(-15.4F, -1.3F, -0.5385F, 30.8F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(0.0F, -30.4F, -62.4F, 0.3927F, 0.0F, -3.1416F));
        bed_detail.addOrReplaceChild("r708", CubeListBuilder.create()
            .texOffs(243, 160).addBox(-15.4F, -1.3F, -0.5385F, 30.8F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(0.0F, -30.4F, -62.4F, 1.1781F, 0.0F, -3.1416F));
        bed_detail.addOrReplaceChild("r709", CubeListBuilder.create()
            .texOffs(307, 160).addBox(-15.4F, -1.3F, -0.5385F, 30.8F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(0.0F, -30.4F, -62.4F, 1.9635F, 0.0F, -3.1416F));
        bed_detail.addOrReplaceChild("r710", CubeListBuilder.create()
            .texOffs(371, 162).addBox(-15.4F, -1.3F, -0.5385F, 30.8F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(0.0F, -30.4F, -62.4F, 2.7489F, 0.0F, -3.1416F));
    }
}
