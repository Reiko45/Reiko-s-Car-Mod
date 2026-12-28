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
 * Flatbed: the same model as {@code blockbench/flatbed.bbmodel}. Both are written, with the texture
 * {@code textures/entity/car/flatbed.png}, by {@code tools/models/build.py flatbed}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link CarModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class FlatbedModel {
    private static final Set<Direction> D = EnumSet.of(Direction.DOWN);
    private static final Set<Direction> N = EnumSet.of(Direction.NORTH);
    private static final Set<Direction> NDU = EnumSet.of(Direction.NORTH, Direction.DOWN, Direction.UP);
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
    private static final Set<Direction> SWU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.UP);
    private static final Set<Direction> WEDU = EnumSet.of(Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);

    private FlatbedModel() {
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
            .texOffs(427, 136).addBox(-15.4F, -12.8F, -53.6F, 30.8F, 2.4F, 0.0F, N)
            .texOffs(116, 102).addBox(-15.4F, -18.4F, -53.6F, 30.8F, 5.6F, 0.0F, N)
            .texOffs(284, 153).addBox(-15.4F, -20.2F, -53.6F, 30.8F, 1.8F, 0.0F, N)
            .texOffs(178, 102).addBox(-12.2F, -26.4F, -53.6F, 24.4F, 5.3F, 0.0F, N)
            .texOffs(156, 153).addBox(-16.0F, -15.4F, -31.4F, 32.0F, 2.0F, 0.0F, N)
            .texOffs(190, 69).addBox(-16.0F, -24.0F, -31.4F, 32.0F, 8.6F, 0.0F, N)
            .texOffs(47, 95).addBox(-16.0F, -30.8F, -31.4F, 32.0F, 6.8F, 0.0F, N)
            .texOffs(92, 37).addBox(0.0F, -30.0F, -4.2F, 17.8F, 10.0F, 1.2F, NSEU)
            .texOffs(286, 47).addBox(-17.8F, -30.0F, -4.2F, 17.8F, 10.0F, 1.2F, NSWU), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(246, 148).addBox(-1.5145F, -1.2354F, 0.0F, 3.0291F, 2.4708F, 0.0F, N), PartPose.offsetAndRotation(-16.0F, -11.3F, -52.5F, -0.0582F, 0.8591F, -0.3217F));
        body.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(253, 148).addBox(-1.5145F, -1.2354F, 0.0F, 3.0291F, 2.4708F, 0.0F, N), PartPose.offsetAndRotation(16.0F, -11.3F, -52.5F, -0.0582F, -0.8591F, 0.3217F));
        body.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(423, 145).addBox(-3.7F, -1.4213F, 0.0F, 8.0F, 2.8425F, 0.0F, N), PartPose.offsetAndRotation(-16.3F, -15.9F, -52.5F, -0.8851F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(439, 145).addBox(-3.7F, -1.4213F, 0.0F, 8.0F, 2.8425F, 0.0F, N), PartPose.offsetAndRotation(16.3F, -15.9F, -52.5F, 0.8851F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(214, 148).addBox(-1.7625F, -1.1688F, 0.0F, 3.525F, 2.3376F, 0.0F, N), PartPose.offsetAndRotation(-15.55F, -20.2F, -52.5F, 0.0594F, 0.7127F, 0.7854F));
        body.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(222, 148).addBox(-1.7625F, -1.1688F, 0.0F, 3.525F, 2.3376F, 0.0F, N), PartPose.offsetAndRotation(15.55F, -20.2F, -52.5F, 0.0594F, -0.7127F, -0.7854F));
        body.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(109, 136).addBox(-1.9215F, -1.4923F, 0.0F, 3.3188F, 3.1233F, 0.0F, N), PartPose.offsetAndRotation(-13.575F, -21.55F, -52.5F, -0.8196F, 0.0389F, -0.3158F));
        body.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(116, 136).addBox(-1.3972F, -1.4923F, 0.0F, 3.3188F, 3.1233F, 0.0F, N), PartPose.offsetAndRotation(13.575F, -21.55F, -52.5F, -0.8196F, -0.0389F, 0.3158F));
        body.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(80, 146).addBox(-3.3472F, -1.1374F, 0.0F, 6.2985F, 2.2634F, 0.0F, N), PartPose.offsetAndRotation(-12.0F, -24.45F, -52.5F, -1.3495F, -0.0023F, -1.4294F));
        body.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(93, 146).addBox(-2.9512F, -1.1374F, 0.0F, 6.2985F, 2.2634F, 0.0F, N), PartPose.offsetAndRotation(12.0F, -24.45F, -52.5F, -1.3495F, 0.0023F, 1.4294F));
        body.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(260, 148).addBox(-1.6167F, -1.187F, 0.0F, 3.2333F, 2.3739F, 0.0F, N), PartPose.offsetAndRotation(-10.75F, -27.9F, -52.5F, -1.1856F, 0.0F, -0.838F));
        body.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(267, 148).addBox(-1.6167F, -1.187F, 0.0F, 3.2333F, 2.3739F, 0.0F, N), PartPose.offsetAndRotation(10.75F, -27.9F, -52.5F, -1.1856F, 0.0F, 0.838F));
        body.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(313, 145).addBox(-5.0521F, -1.21F, 0.0F, 10.0245F, 2.4243F, 0.0F, N), PartPose.offsetAndRotation(-4.925F, -29.25F, -52.5F, -1.1411F, 0.0004F, -0.0708F));
        body.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(334, 145).addBox(-4.9723F, -1.21F, 0.0F, 10.0245F, 2.4243F, 0.0F, N), PartPose.offsetAndRotation(4.925F, -29.25F, -52.5F, -1.1411F, -0.0004F, 0.0708F));
        body.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(503, 136).addBox(-2.2383F, -1.2369F, 0.0F, 4.4766F, 2.4739F, 0.0F, N), PartPose.offsetAndRotation(-17.3F, -10.9F, -49.2F, 0.0F, 1.3855F, -0.245F));
        body.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(503, 139).addBox(-2.2383F, -1.2369F, 0.0F, 4.4766F, 2.4739F, 0.0F, N), PartPose.offsetAndRotation(17.3F, -10.9F, -49.2F, 0.0F, -1.3855F, 0.245F));
        body.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(191, 119).addBox(-4.45F, -2.2361F, 0.0F, 9.4F, 4.4721F, 0.0F, N), PartPose.offsetAndRotation(-17.6F, -16.45F, -49.2F, -1.3909F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(210, 119).addBox(-4.45F, -2.2361F, 0.0F, 9.4F, 4.4721F, 0.0F, N), PartPose.offsetAndRotation(17.6F, -16.45F, -49.2F, 1.3909F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(156, 146).addBox(-2.4188F, -1.1669F, 0.0F, 4.8377F, 2.3339F, 0.0F, N), PartPose.offsetAndRotation(-16.85F, -21.7F, -49.2F, 0.2745F, 1.2541F, 0.9828F));
        body.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(166, 146).addBox(-2.4188F, -1.1669F, 0.0F, 4.8377F, 2.3339F, 0.0F, N), PartPose.offsetAndRotation(16.85F, -21.7F, -49.2F, 0.2745F, -1.2541F, -0.9828F));
        body.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(502, 132).addBox(-2.5006F, -2.0842F, 0.0F, 4.9506F, 3.8816F, 0.0F, N), PartPose.offsetAndRotation(-14.35F, -23.05F, -49.2F, -0.338F, 1.2687F, 0.9663F));
        body.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(59, 133).addBox(-2.4499F, -2.0842F, 0.0F, 4.9506F, 3.8816F, 0.0F, N), PartPose.offsetAndRotation(14.35F, -23.05F, -49.2F, -0.338F, -1.2687F, -0.9663F));
        body.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(369, 119).addBox(-2.7212F, -2.3693F, 0.0F, 5.5338F, 4.4057F, 0.0F, N), PartPose.offsetAndRotation(-12.25F, -25.575F, -49.2F, 1.2744F, 1.305F, 1.4513F));
        body.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(381, 119).addBox(-2.8125F, -2.3693F, 0.0F, 5.5338F, 4.4057F, 0.0F, N), PartPose.offsetAndRotation(12.25F, -25.575F, -49.2F, 1.2744F, -1.305F, -1.4513F));
        body.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(176, 146).addBox(-2.2886F, -1.3434F, 0.0F, 4.5772F, 2.6868F, 0.0F, N), PartPose.offsetAndRotation(-11.0F, -28.65F, -49.2F, 0.4545F, 1.449F, 1.1903F));
        body.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(186, 146).addBox(-2.2886F, -1.3434F, 0.0F, 4.5772F, 2.6868F, 0.0F, N), PartPose.offsetAndRotation(11.0F, -28.65F, -49.2F, 0.4545F, -1.449F, -1.1903F));
        body.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(487, 114).addBox(-5.1448F, -2.2145F, 0.0F, 10.224F, 4.4297F, 0.0F, N), PartPose.offsetAndRotation(-5.05F, -30.0F, -49.2F, -1.4564F, 0.0001F, -0.0692F));
        body.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(150, 119).addBox(-5.0792F, -2.2145F, 0.0F, 10.224F, 4.4297F, 0.0F, N), PartPose.offsetAndRotation(5.05F, -30.0F, -49.2F, -1.4564F, -0.0001F, 0.0692F));
        body.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(455, 145).addBox(-3.95F, -1.2369F, 0.0F, 7.9F, 2.4739F, 0.0F, N), PartPose.offsetAndRotation(-17.7F, -10.8F, -43.05F, 0.245F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(471, 145).addBox(-3.95F, -1.2369F, 0.0F, 7.9F, 2.4739F, 0.0F, N), PartPose.offsetAndRotation(17.7F, -10.8F, -43.05F, 0.245F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(282, 87).addBox(-4.775F, -3.95F, 0.0F, 9.7F, 7.9F, 0.0F, N), PartPose.offsetAndRotation(-18.0F, -16.775F, -43.05F, -1.5708F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(302, 87).addBox(-4.775F, -3.95F, 0.0F, 9.7F, 7.9F, 0.0F, N), PartPose.offsetAndRotation(18.0F, -16.775F, -43.05F, 1.5708F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(487, 145).addBox(-3.987F, -1.171F, 0.0F, 7.974F, 2.3421F, 0.0F, N), PartPose.offsetAndRotation(-17.25F, -22.45F, -43.05F, 0.8757F, 1.5328F, 1.5708F));
        body.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(0, 146).addBox(-3.987F, -1.171F, 0.0F, 7.974F, 2.3421F, 0.0F, N), PartPose.offsetAndRotation(17.25F, -22.45F, -43.05F, 0.8757F, -1.5328F, -1.5708F));
        body.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(126, 132).addBox(-4.0023F, -1.8789F, 0.0F, 8.0101F, 3.9034F, 0.0F, N), PartPose.offsetAndRotation(-14.675F, -23.8F, -43.05F, -0.5901F, 1.521F, 0.7383F));
        body.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(143, 132).addBox(-4.0078F, -1.8789F, 0.0F, 8.0101F, 3.9034F, 0.0F, N), PartPose.offsetAndRotation(14.675F, -23.8F, -43.05F, -0.5901F, -1.521F, -0.7383F));
        body.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(247, 119).addBox(-4.1474F, -2.035F, 0.0F, 8.2737F, 4.2908F, 0.0F, N), PartPose.offsetAndRotation(-12.5F, -26.2625F, -43.05F, 1.0575F, 1.4714F, 1.2318F));
        body.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(264, 119).addBox(-4.1263F, -2.035F, 0.0F, 8.2737F, 4.2908F, 0.0F, N), PartPose.offsetAndRotation(12.5F, -26.2625F, -43.05F, 1.0575F, -1.4714F, -1.2318F));
        body.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(355, 145).addBox(-4.031F, -1.344F, 0.0F, 8.0621F, 2.688F, 0.0F, N), PartPose.offsetAndRotation(-11.25F, -29.275F, -43.05F, 0.4554F, 1.4689F, 1.1903F));
        body.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(372, 145).addBox(-4.031F, -1.344F, 0.0F, 8.0621F, 2.688F, 0.0F, N), PartPose.offsetAndRotation(11.25F, -29.275F, -43.05F, 0.4554F, -1.4689F, -1.1903F));
        body.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(106, 87).addBox(-5.3115F, -3.9682F, 0.0F, 10.5233F, 7.9373F, 0.0F, N), PartPose.offsetAndRotation(-5.175F, -30.625F, -43.05F, -1.4751F, 0.0001F, -0.0675F));
        body.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(128, 87).addBox(-5.2118F, -3.9682F, 0.0F, 10.5233F, 7.9373F, 0.0F, N), PartPose.offsetAndRotation(5.175F, -30.625F, -43.05F, -1.4751F, -0.0001F, 0.0675F));
        body.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(322, 87).addBox(-4.925F, -3.95F, 0.0F, 10.0F, 7.9F, 0.0F, N), PartPose.offsetAndRotation(-18.0F, -16.925F, -35.15F, -1.5708F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(342, 87).addBox(-4.925F, -3.95F, 0.0F, 10.0F, 7.9F, 0.0F, N), PartPose.offsetAndRotation(18.0F, -16.925F, -35.15F, 1.5708F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(48, 146).addBox(-3.987F, -1.171F, 0.0F, 7.974F, 2.3421F, 0.0F, N), PartPose.offsetAndRotation(-17.25F, -22.75F, -35.15F, 0.8757F, 1.5328F, 1.5708F));
        body.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(64, 146).addBox(-3.987F, -1.171F, 0.0F, 7.974F, 2.3421F, 0.0F, N), PartPose.offsetAndRotation(17.25F, -22.75F, -35.15F, 0.8757F, -1.5328F, -1.5708F));
        body.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(398, 132).addBox(-3.9966F, -1.7338F, 0.0F, 7.9987F, 3.6123F, 0.0F, N), PartPose.offsetAndRotation(-14.825F, -24.1F, -35.15F, -0.572F, 1.5213F, 0.7358F));
        body.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(414, 132).addBox(-4.0021F, -1.7338F, 0.0F, 7.9987F, 3.6123F, 0.0F, N), PartPose.offsetAndRotation(14.825F, -24.1F, -35.15F, -0.572F, -1.5213F, -0.7358F));
        body.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(281, 119).addBox(-4.1687F, -2.256F, 0.0F, 8.3162F, 4.7334F, 0.0F, N), PartPose.offsetAndRotation(-12.8F, -26.7875F, -35.15F, 1.0708F, 1.4711F, 1.228F));
        body.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(298, 119).addBox(-4.1476F, -2.256F, 0.0F, 8.3162F, 4.7334F, 0.0F, N), PartPose.offsetAndRotation(12.8F, -26.7875F, -35.15F, 1.0708F, -1.4711F, -1.228F));
        body.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(389, 145).addBox(-4.031F, -1.344F, 0.0F, 8.0621F, 2.688F, 0.0F, N), PartPose.offsetAndRotation(-11.55F, -30.025F, -35.15F, 0.4554F, 1.4689F, 1.1903F));
        body.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(406, 145).addBox(-4.031F, -1.344F, 0.0F, 8.0621F, 2.688F, 0.0F, N), PartPose.offsetAndRotation(11.55F, -30.025F, -35.15F, 0.4554F, -1.4689F, -1.1903F));
        body.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(150, 87).addBox(-5.4619F, -3.9681F, 0.0F, 10.8227F, 7.9372F, 0.0F, N), PartPose.offsetAndRotation(-5.325F, -31.375F, -35.15F, -1.4751F, 0.0001F, -0.0656F));
        body.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(172, 87).addBox(-5.3607F, -3.9681F, 0.0F, 10.8227F, 7.9372F, 0.0F, N), PartPose.offsetAndRotation(5.325F, -31.375F, -35.15F, -1.4751F, -0.0001F, 0.0656F));
        body.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(106, 146).addBox(-3.0419F, -1.1265F, 0.0F, 6.0839F, 2.2531F, 0.0F, N), PartPose.offsetAndRotation(17.05F, -9.9F, -28.3F, -2.9242F, -1.3339F, 3.1416F));
        body.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(459, 108).addBox(-6.85F, -2.9833F, 0.0F, 11.2F, 5.9666F, 0.0F, N), PartPose.offsetAndRotation(17.3F, -15.35F, -28.3F, -1.8076F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(492, 157).addBox(-4.2802F, -0.9897F, 0.0F, 8.5605F, 1.9794F, 0.0F, N), PartPose.offsetAndRotation(16.6F, -20.5F, -28.3F, -2.6884F, -0.8406F, 1.8438F));
        body.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(119, 146).addBox(-3.0419F, -1.1265F, 0.0F, 6.0839F, 2.2531F, 0.0F, N), PartPose.offsetAndRotation(-17.05F, -9.9F, -28.3F, -2.9242F, 1.3339F, -3.1416F));
        body.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(482, 108).addBox(-6.85F, -2.9833F, 0.0F, 11.2F, 5.9666F, 0.0F, N), PartPose.offsetAndRotation(-17.3F, -15.35F, -28.3F, 1.8076F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(452, 159).addBox(-4.2802F, -0.9897F, 0.0F, 8.5605F, 1.9794F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -20.5F, -28.3F, -2.6884F, 0.8406F, -1.8438F));
        body.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(217, 145).addBox(-5.8F, -1.044F, 0.0F, 11.6F, 2.0881F, 0.0F, N), PartPose.offsetAndRotation(-15.7F, -14.4F, -25.6F, 0.2915F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(241, 145).addBox(-5.8F, -1.044F, 0.0F, 11.6F, 2.0881F, 0.0F, N), PartPose.offsetAndRotation(15.7F, -14.4F, -25.6F, 0.2915F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(374, 69).addBox(-5.8F, -4.3F, 0.0F, 11.6F, 8.6F, 0.0F, N), PartPose.offsetAndRotation(-16.0F, -19.7F, -25.6F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(398, 69).addBox(-5.8F, -4.3F, 0.0F, 11.6F, 8.6F, 0.0F, N), PartPose.offsetAndRotation(16.0F, -19.7F, -25.6F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(165, 95).addBox(-5.8F, -3.4004F, 0.0F, 11.6F, 6.8007F, 0.0F, N), PartPose.offsetAndRotation(-15.95F, -27.4F, -25.6F, -0.0147F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(189, 95).addBox(-5.8F, -3.4004F, 0.0F, 11.6F, 6.8007F, 0.0F, N), PartPose.offsetAndRotation(15.95F, -27.4F, -25.6F, -0.0147F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(265, 145).addBox(-5.8F, -1.044F, 0.0F, 11.6F, 2.0881F, 0.0F, N), PartPose.offsetAndRotation(-15.7F, -14.4F, -14.0F, 0.2915F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(289, 145).addBox(-5.8F, -1.044F, 0.0F, 11.6F, 2.0881F, 0.0F, N), PartPose.offsetAndRotation(15.7F, -14.4F, -14.0F, 0.2915F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(422, 69).addBox(-5.8F, -4.3F, 0.0F, 11.6F, 8.6F, 0.0F, N), PartPose.offsetAndRotation(-16.0F, -19.7F, -14.0F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(70, 70).addBox(-5.8F, -4.3F, 0.0F, 11.6F, 8.6F, 0.0F, N), PartPose.offsetAndRotation(16.0F, -19.7F, -14.0F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(213, 95).addBox(-5.8F, -3.4004F, 0.0F, 11.6F, 6.8007F, 0.0F, N), PartPose.offsetAndRotation(-15.95F, -27.4F, -14.0F, -0.0147F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(237, 95).addBox(-5.8F, -3.4004F, 0.0F, 11.6F, 6.8007F, 0.0F, N), PartPose.offsetAndRotation(15.95F, -27.4F, -14.0F, -0.0147F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(131, 37).addBox(-5.9966F, -5.28F, 0.0F, 14.44F, 11.7F, 0.0F, N), PartPose.offsetAndRotation(15.2433F, -36.78F, -26.32F, 1.5708F, 0.0F, -1.6453F));
        body.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(325, 47).addBox(-8.4434F, -5.28F, 0.0F, 14.44F, 11.7F, 0.0F, N), PartPose.offsetAndRotation(-15.2433F, -36.78F, -26.32F, 1.5708F, 0.0F, 1.6453F));
        body.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(354, 47).addBox(-8.3632F, -4.88F, 0.0F, 14.3398F, 11.7F, 0.0F, N), PartPose.offsetAndRotation(15.2373F, -36.86F, -13.08F, -1.5708F, 0.0F, 1.4963F));
        body.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(383, 47).addBox(-5.9766F, -4.88F, 0.0F, 14.3398F, 11.7F, 0.0F, N), PartPose.offsetAndRotation(-15.2373F, -36.86F, -13.08F, -1.5708F, 0.0F, -1.4963F));
        body.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(380, 157).addBox(-6.8447F, -1.0F, 0.0F, 13.6894F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(14.6149F, -38.5F, -30.2F, 0.0F, 0.206F, 1.5708F));
        body.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(408, 157).addBox(-6.8447F, -1.0F, 0.0F, 13.6894F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-14.6149F, -38.5F, -30.2F, 0.0F, 0.206F, 1.5708F));
        body.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(0, 158).addBox(-6.6121F, -0.9925F, 0.0F, 13.2242F, 1.9851F, 0.0F, N), PartPose.offsetAndRotation(14.6075F, -38.6F, -8.6F, -3.1416F, -0.0605F, 1.5708F));
        body.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(27, 158).addBox(-6.6121F, -0.9925F, 0.0F, 13.2242F, 1.9851F, 0.0F, N), PartPose.offsetAndRotation(-14.6075F, -38.6F, -8.6F, -3.1416F, -0.0605F, 1.5708F));
        body.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(470, 159).addBox(-4.15F, -0.9724F, 0.0F, 8.3F, 1.9449F, 0.0F, N), PartPose.offsetAndRotation(-13.9F, -46.075F, -23.05F, -0.8036F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(487, 159).addBox(-4.15F, -0.9724F, 0.0F, 8.3F, 1.9449F, 0.0F, N), PartPose.offsetAndRotation(13.9F, -46.075F, -23.05F, -0.8036F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(160, 132).addBox(-4.15F, -1.5168F, 0.0F, 8.3F, 3.0336F, 0.0F, N), PartPose.offsetAndRotation(-11.7F, -46.975F, -23.05F, -1.4219F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(177, 132).addBox(-4.15F, -1.5168F, 0.0F, 8.3F, 3.0336F, 0.0F, N), PartPose.offsetAndRotation(11.7F, -46.975F, -23.05F, -1.7197F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(254, 69).addBox(-10.2F, -4.15F, 0.0F, 20.4F, 8.3F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -47.2F, -23.05F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(0, 160).addBox(-4.15F, -0.9724F, 0.0F, 8.3F, 1.9449F, 0.0F, N), PartPose.offsetAndRotation(-13.9F, -46.075F, -14.75F, -0.8036F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(17, 160).addBox(-4.15F, -0.9724F, 0.0F, 8.3F, 1.9449F, 0.0F, N), PartPose.offsetAndRotation(13.9F, -46.075F, -14.75F, -0.8036F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(194, 132).addBox(-4.15F, -1.5168F, 0.0F, 8.3F, 3.0336F, 0.0F, N), PartPose.offsetAndRotation(-11.7F, -46.975F, -14.75F, -1.4219F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(211, 132).addBox(-4.15F, -1.5168F, 0.0F, 8.3F, 3.0336F, 0.0F, N), PartPose.offsetAndRotation(11.7F, -46.975F, -14.75F, -1.7197F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(295, 69).addBox(-10.2F, -4.15F, 0.0F, 20.4F, 8.3F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -47.2F, -14.75F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(0, 137).addBox(-14.6F, -1.2806F, 0.0F, 29.2F, 2.5612F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -46.2F, -28.0F, -0.6747F, 0.0F, 0.0F));
        body.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(248, 139).addBox(-14.6F, -1.2806F, 0.0F, 29.2F, 2.5612F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -46.2F, -9.8F, 2.4669F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(428, 19).addBox(-15.6F, -6.6121F, 0.0F, 31.2F, 13.2242F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -38.6F, -8.6F, 3.0811F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(95, 0).addBox(-15.6F, -9.3F, 0.0F, 31.2F, 18.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -22.9F, -8.2F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(189, 108).addBox(-4.0F, -20.8F, -18.5F, 12.25F, 4.6F, 1.0F, NSWDU)
            .texOffs(216, 108).addBox(8.25F, -20.8F, -18.5F, 12.5F, 4.6F, 1.0F, NSDU)
            .texOffs(243, 108).addBox(20.75F, -20.8F, -18.5F, 12.25F, 4.6F, 1.0F, NSDU)
            .texOffs(270, 108).addBox(33.0F, -20.8F, -18.5F, 12.25F, 4.6F, 1.0F, NSDU)
            .texOffs(297, 108).addBox(45.25F, -20.8F, -18.5F, 12.35F, 4.6F, 1.0F, NSEDU)
            .texOffs(324, 108).addBox(-4.0F, -20.8F, 17.5F, 12.25F, 4.6F, 1.0F, NSWDU)
            .texOffs(351, 108).addBox(8.25F, -20.8F, 17.5F, 12.5F, 4.6F, 1.0F, NSDU)
            .texOffs(378, 108).addBox(20.75F, -20.8F, 17.5F, 12.25F, 4.6F, 1.0F, NSDU)
            .texOffs(405, 108).addBox(33.0F, -20.8F, 17.5F, 12.25F, 4.6F, 1.0F, NSDU)
            .texOffs(432, 108).addBox(45.25F, -20.8F, 17.5F, 12.35F, 4.6F, 1.0F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(84, 163).addBox(-13.9F, -21.1F, -53.6F, 27.8F, 0.9F, 0.0F, N)
            .texOffs(220, 153).addBox(-15.9F, -32.0F, -31.4F, 31.8F, 1.2F, 0.0F, N)
            .texOffs(436, 161).addBox(-15.4F, -32.3F, -31.4F, 30.8F, 0.3F, 0.0F, N), PartPose.ZERO);
        body_detail.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(68, 161).addBox(-3.8617F, -0.9051F, 0.0F, 7.8336F, 1.2142F, 0.0F, N), PartPose.offsetAndRotation(15.65F, -21.5F, -28.3F, -2.806F, -0.8832F, 1.8216F));
        body_detail.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(84, 161).addBox(-3.9719F, -0.9051F, 0.0F, 7.8336F, 1.2142F, 0.0F, N), PartPose.offsetAndRotation(-15.65F, -21.5F, -28.3F, -2.806F, 0.8832F, -1.8216F));
        body_detail.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(356, 159).addBox(-5.8F, -0.65F, 0.0F, 11.6F, 1.3F, 0.0F, N), PartPose.offsetAndRotation(-15.65F, -31.4F, -25.6F, -0.3948F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(380, 159).addBox(-5.8F, -0.65F, 0.0F, 11.6F, 1.3F, 0.0F, N), PartPose.offsetAndRotation(15.65F, -31.4F, -25.6F, -0.3948F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(404, 159).addBox(-5.8F, -0.65F, 0.0F, 11.6F, 1.3F, 0.0F, N), PartPose.offsetAndRotation(-15.65F, -31.4F, -14.0F, -0.3948F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(428, 159).addBox(-5.8F, -0.65F, 0.0F, 11.6F, 1.3F, 0.0F, N), PartPose.offsetAndRotation(15.65F, -31.4F, -14.0F, -0.3948F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(208, 157).addBox(-6.8629F, -0.3F, -0.3F, 13.7259F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.9349F, -38.5F, -30.2F, -1.5708F, 0.2054F, 1.4963F));
        body_detail.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(237, 157).addBox(-6.863F, -0.3F, -0.3F, 13.7259F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.9349F, -38.5F, -30.2F, -1.5708F, 0.2054F, 1.6453F));
        body_detail.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(436, 157).addBox(-6.6305F, -0.3F, -0.3F, 13.2609F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.9275F, -38.6F, -8.6F, -1.5708F, -0.0604F, 1.4963F));
        body_detail.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(464, 157).addBox(-6.6304F, -0.3F, -0.3F, 13.2609F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.9275F, -38.6F, -8.6F, -1.5708F, -0.0604F, 1.6453F));
        body_detail.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(262, 161).addBox(-1.2406F, -0.3959F, 0.0F, 2.6311F, 1.1875F, 0.0F, N), PartPose.offsetAndRotation(14.1333F, -45.7833F, -27.7333F, 1.4577F, -0.6537F, -2.3054F));
        body_detail.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(130, 161).addBox(-2.6203F, -0.8253F, 0.0F, 5.0912F, 1.2379F, 0.0F, N), PartPose.offsetAndRotation(12.6667F, -46.3833F, -27.7333F, -0.834F, 0.3197F, 0.4266F));
        body_detail.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(268, 161).addBox(-1.3905F, -0.3959F, 0.0F, 2.6311F, 1.1875F, 0.0F, N), PartPose.offsetAndRotation(-14.1333F, -45.7833F, -27.7333F, 1.4577F, 0.6537F, 2.3054F));
        body_detail.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(141, 161).addBox(-2.4709F, -0.8253F, 0.0F, 5.0912F, 1.2379F, 0.0F, N), PartPose.offsetAndRotation(-12.6667F, -46.3833F, -27.7333F, -0.834F, -0.3197F, -0.4266F));
        body_detail.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(274, 161).addBox(-1.3904F, -0.3959F, 0.0F, 2.6311F, 1.1875F, 0.0F, N), PartPose.offsetAndRotation(14.1333F, -45.7833F, -10.0667F, -1.6839F, -0.6537F, 0.8362F));
        body_detail.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(152, 161).addBox(-2.471F, -0.8253F, 0.0F, 5.0912F, 1.2379F, 0.0F, N), PartPose.offsetAndRotation(12.6667F, -46.3833F, -10.0667F, 2.3076F, 0.3197F, -2.715F));
        body_detail.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(280, 161).addBox(-1.2407F, -0.3959F, 0.0F, 2.6311F, 1.1875F, 0.0F, N), PartPose.offsetAndRotation(-14.1333F, -45.7833F, -10.0667F, -1.6839F, 0.6537F, -0.8362F));
        body_detail.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(163, 161).addBox(-2.6202F, -0.8253F, 0.0F, 5.0912F, 1.2379F, 0.0F, N), PartPose.offsetAndRotation(-12.6667F, -46.3833F, -10.0667F, 2.3076F, -0.3197F, 2.715F));
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(422, 59).addBox(0.0F, -21.0F, -55.0F, 11.4F, 8.0F, 1.6F, NSEU)
            .texOffs(76, 60).addBox(0.0F, -29.2F, -55.0F, 11.4F, 8.2F, 1.6F, NSE)
            .texOffs(102, 60).addBox(-11.4F, -21.0F, -55.0F, 11.4F, 8.0F, 1.6F, NSWU)
            .texOffs(128, 60).addBox(-11.4F, -29.2F, -55.0F, 11.4F, 8.2F, 1.6F, NSW)
            .texOffs(194, 87).addBox(0.0F, -21.0F, -55.3F, 10.4F, 7.0F, 0.5F, NEU)
            .texOffs(216, 87).addBox(0.0F, -28.0F, -55.3F, 10.4F, 7.0F, 0.5F, NED)
            .texOffs(238, 87).addBox(-10.4F, -21.0F, -55.3F, 10.4F, 7.0F, 0.5F, NWU)
            .texOffs(260, 87).addBox(-10.4F, -28.0F, -55.3F, 10.4F, 7.0F, 0.5F, NWD)
            .texOffs(480, 124).addBox(0.0F, -30.0F, -55.4F, 11.8F, 1.4F, 2.4F, NSEDU)
            .texOffs(386, 128).addBox(-11.8F, -30.0F, -55.4F, 11.8F, 1.4F, 2.4F, NSWDU)
            .texOffs(270, 48).addBox(12.4F, -20.2F, -53.8F, 4.6F, 8.0F, 2.2F, CubeDeformation.NONE)
            .texOffs(503, 142).addBox(12.8F, -14.8F, -54.05F, 3.8F, 2.2F, 0.65F, NWEDU)
            .texOffs(123, 136).addBox(11.0F, -24.6F, -33.6F, 1.6F, 1.8F, 1.4F, NWEDU)
            .texOffs(444, 119).addBox(16.1F, -29.8F, -47.2F, 2.6F, 2.8F, 1.2F, CubeDeformation.NONE)
            .texOffs(473, 148).addBox(16.35F, -29.6F, -46.05F, 2.1F, 2.4F, 0.15F, SE)
            .texOffs(122, 49).addBox(-17.0F, -20.2F, -53.8F, 4.6F, 8.0F, 2.2F, CubeDeformation.NONE)
            .texOffs(503, 145).addBox(-16.6F, -14.8F, -54.05F, 3.8F, 2.2F, 0.65F, NWEDU)
            .texOffs(130, 136).addBox(-13.0F, -24.6F, -33.6F, 1.6F, 1.8F, 1.4F, NEU)
            .texOffs(452, 119).addBox(-18.7F, -29.8F, -47.2F, 2.6F, 2.8F, 1.2F, CubeDeformation.NONE)
            .texOffs(483, 148).addBox(-18.45F, -29.6F, -46.05F, 2.1F, 2.4F, 0.15F, SE)
            .texOffs(0, 59).addBox(0.0F, -12.8F, -58.4F, 15.8F, 6.8F, 3.0F, NSEDU)
            .texOffs(38, 59).addBox(-15.8F, -12.8F, -58.4F, 15.8F, 6.8F, 3.0F, NSWDU)
            .texOffs(85, 114).addBox(0.0F, -6.0F, -56.6F, 14.0F, 1.4F, 3.6F, NSEDU)
            .texOffs(121, 114).addBox(-14.0F, -6.0F, -56.6F, 14.0F, 1.4F, 3.6F, NSWDU)
            .texOffs(430, 132).addBox(-3.4F, -10.0F, -58.6F, 6.8F, 3.6F, 0.3F, NWEDU)
            .texOffs(0, 133).addBox(-3.0F, -9.6F, -58.8F, 6.0F, 2.8F, 0.4F, NWEDU)
            .texOffs(84, 34).addBox(19.4F, -40.0F, -29.0F, 2.2F, 11.0F, 1.4F, CubeDeformation.NONE)
            .texOffs(31, 95).addBox(19.6F, -39.7F, -27.65F, 1.8F, 6.96F, 0.15F, SE)
            .texOffs(214, 136).addBox(19.6F, -32.3F, -27.65F, 1.8F, 3.0F, 0.15F, SE)
            .texOffs(414, 34).addBox(-21.6F, -40.0F, -29.0F, 2.2F, 11.0F, 1.4F, CubeDeformation.NONE)
            .texOffs(35, 95).addBox(-21.4F, -39.7F, -27.65F, 1.8F, 6.96F, 0.15F, SE)
            .texOffs(218, 136).addBox(-21.4F, -32.3F, -27.65F, 1.8F, 3.0F, 0.15F, SE)
            .texOffs(227, 102).addBox(0.0F, -51.15F, -21.4F, 12.5F, 0.35F, 4.8F, NSEDU)
            .texOffs(262, 102).addBox(-12.5F, -51.15F, -21.4F, 12.5F, 0.35F, 4.8F, NSWDU)
            .texOffs(171, 119).addBox(-17.4F, -12.8F, -6.8F, 7.8F, 2.4F, 2.0F, CubeDeformation.NONE)
            .texOffs(114, 128).addBox(-8.0F, -11.5F, -51.5F, 16.0F, 2.9F, 1.0F, NSDU)
            .texOffs(148, 128).addBox(-8.0F, -11.5F, -36.3571F, 16.0F, 2.9F, 1.0F, NSDU)
            .texOffs(182, 128).addBox(-8.0F, -11.5F, -21.2143F, 16.0F, 2.9F, 1.0F, NSU)
            .texOffs(216, 128).addBox(-8.0F, -11.5F, -6.0714F, 16.0F, 2.9F, 1.0F, NSDU)
            .texOffs(250, 128).addBox(-8.0F, -11.5F, 9.0714F, 16.0F, 2.9F, 1.0F, NSU)
            .texOffs(284, 128).addBox(-8.0F, -11.5F, 24.2143F, 16.0F, 2.9F, 1.0F, NSU)
            .texOffs(318, 128).addBox(-8.0F, -11.5F, 39.3571F, 16.0F, 2.9F, 1.0F, NSU)
            .texOffs(352, 128).addBox(-8.0F, -11.5F, 54.5F, 16.0F, 2.9F, 1.0F, NSU)
            .texOffs(388, 124).addBox(-11.5F, -7.9F, -38.9F, 23.0F, 1.8F, 1.8F, NSU)
            .texOffs(362, 87).addBox(9.85F, -13.95F, -9.4F, 7.5F, 7.5F, 0.0F, N)
            .texOffs(392, 94).addBox(9.85F, -13.95F, -6.95F, 7.5F, 7.5F, 0.0F, N)
            .texOffs(422, 94).addBox(9.85F, -13.95F, -1.25F, 7.5F, 7.5F, 0.0F, N)
            .texOffs(216, 35).addBox(-17.2F, -13.2F, -3.6F, 6.2F, 6.2F, 6.0F, CubeDeformation.NONE)
            .texOffs(187, 19).addBox(-14.8F, -32.0F, -31.0F, 29.6F, 15.0F, 0.6F, SDU)
            .texOffs(47, 102).addBox(-14.8F, -33.6F, -31.4F, 29.6F, 1.2F, 4.4F, CubeDeformation.NONE)
            .texOffs(20, 114).addBox(-14.8F, -32.4F, -30.2F, 29.6F, 2.2F, 2.8F, NS)
            .texOffs(262, 124).addBox(-14.8F, -30.2F, -30.2F, 29.6F, 1.6F, 2.0F, S)
            .texOffs(229, 119).addBox(5.0F, -34.6F, -29.4F, 6.0F, 1.6F, 2.7F, NSWED)
            .texOffs(187, 35).addBox(-3.6F, -23.0F, -30.0F, 7.2F, 6.0F, 7.0F, SWED)
            .texOffs(486, 86).addBox(4.3F, -24.4F, -20.5F, 7.4F, 2.4F, 5.2F, NSWE)
            .texOffs(412, 47).addBox(5.6F, -22.6F, -19.4F, 4.8F, 5.6F, 5.4F, NSWD)
            .texOffs(34, 87).addBox(-11.7F, -24.4F, -20.5F, 7.4F, 2.4F, 5.2F, NSWE)
            .texOffs(433, 47).addBox(-10.4F, -22.6F, -19.4F, 4.8F, 5.6F, 5.4F, NED)
            .texOffs(182, 59).addBox(0.0F, -25.75F, -10.6F, 14.8F, 8.75F, 0.6F, NSEU)
            .texOffs(213, 59).addBox(0.0F, -34.4F, -10.6F, 14.8F, 8.65F, 0.6F, NSED)
            .texOffs(244, 59).addBox(-14.8F, -25.75F, -10.6F, 14.8F, 8.75F, 0.6F, NSU)
            .texOffs(275, 59).addBox(-14.8F, -34.4F, -10.6F, 14.8F, 8.65F, 0.6F, NSD)
            .texOffs(438, 124).addBox(-9.4F, -8.0F, 25.0F, 18.8F, 2.0F, 2.0F, CubeDeformation.NONE)
            .texOffs(101, 49).addBox(-2.6F, -9.4F, 23.4F, 5.2F, 4.8F, 5.2F, NSWEU)
            .texOffs(59, 137).addBox(0.0F, -30.8F, -4.4F, 17.9F, 1.0F, 1.6F, NSEDU)
            .texOffs(307, 139).addBox(-17.9F, -30.8F, -4.4F, 17.9F, 1.0F, 1.6F, NSWDU)
            .texOffs(343, 119).addBox(7.7F, -52.6F, -6.6F, 4.6F, 3.0F, 1.8F, CubeDeformation.NONE)
            .texOffs(356, 119).addBox(-12.3F, -52.6F, -6.6F, 4.6F, 3.0F, 1.8F, CubeDeformation.NONE)
            .texOffs(306, 59).addBox(0.0F, -39.5F, -5.6F, 14.0F, 8.9F, 0.4F, NSWDU)
            .texOffs(335, 59).addBox(0.0F, -48.6F, -5.6F, 14.0F, 9.1F, 0.4F, NSWU)
            .texOffs(364, 59).addBox(-14.0F, -39.5F, -5.6F, 14.0F, 8.9F, 0.4F, NSEDU)
            .texOffs(393, 59).addBox(-14.0F, -48.6F, -5.6F, 14.0F, 9.1F, 0.4F, NSEU)
            .texOffs(326, 124).addBox(-14.6F, -49.8F, -6.2F, 29.2F, 1.6F, 1.6F, CubeDeformation.NONE)
            .texOffs(454, 58).addBox(-7.0F, -22.6F, -2.6F, 14.0F, 2.6F, 6.6F, SWED)
            .texOffs(190, 78).addBox(-8.8F, -27.2F, -1.4F, 4.4F, 4.4F, 4.2F, NSWDU)
            .texOffs(435, 119).addBox(-1.0F, -21.6F, 49.2F, 2.0F, 1.6F, 2.4F, NSWED)
            .texOffs(151, 136).addBox(2.25F, -15.75F, 12.0F, 3.5F, 3.5F, 0.0F, N)
            .texOffs(165, 136).addBox(-5.75F, -15.75F, 12.0F, 3.5F, 3.5F, 0.0F, N)
            .texOffs(378, 78).addBox(0.0F, -17.2F, 57.0F, 17.8F, 5.6F, 1.4F, NSEDU)
            .texOffs(417, 78).addBox(-17.8F, -17.2F, 57.0F, 17.8F, 5.6F, 1.4F, NSWDU)
            .texOffs(44, 129).addBox(0.0F, -16.6F, 58.3F, 10.6F, 3.0F, 0.3F, SEDU)
            .texOffs(66, 129).addBox(-10.6F, -16.6F, 58.3F, 10.6F, 3.0F, 0.3F, SWDU)
            .texOffs(315, 119).addBox(11.55F, -16.65F, 58.1F, 5.9F, 3.9F, 0.7F, SWEDU)
            .texOffs(184, 136).addBox(15.52F, -16.4F, 58.5F, 1.56F, 3.4F, 0.5F, SWEDU)
            .texOffs(329, 119).addBox(-17.45F, -16.65F, 58.1F, 5.9F, 3.9F, 0.7F, SWEDU)
            .texOffs(209, 136).addBox(-17.08F, -16.4F, 58.5F, 1.56F, 3.4F, 0.5F, SWEDU)
            .texOffs(445, 132).addBox(-3.4F, -11.8F, 59.1F, 6.8F, 3.6F, 0.3F, NSWED)
            .texOffs(13, 133).addBox(-3.0F, -11.4F, 59.2F, 6.0F, 2.8F, 0.4F, SWEDU)
            .texOffs(297, 102).addBox(0.0F, -8.6F, 57.0F, 11.8F, 2.6F, 2.4F, NSEDU)
            .texOffs(326, 102).addBox(-11.8F, -8.6F, 57.0F, 11.8F, 2.6F, 2.4F, NSWDU)
            .texOffs(448, 68).addBox(9.0F, -13.6F, 58.6F, 2.8F, 7.8F, 1.8F, CubeDeformation.NONE)
            .texOffs(458, 68).addBox(-11.8F, -13.6F, 58.6F, 2.8F, 7.8F, 1.8F, CubeDeformation.NONE)
            .texOffs(488, 34).addBox(9.6F, -13.6F, 36.4F, 8.2F, 11.6F, 0.5F, CubeDeformation.NONE)
            .texOffs(167, 36).addBox(-17.8F, -13.6F, 36.4F, 8.2F, 11.6F, 0.5F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(248, 19).addBox(-12.0696F, -9.3058F, 0.0F, 23.4009F, 14.4168F, 0.0F, N), PartPose.offsetAndRotation(14.8527F, -35.9665F, -19.5667F, 1.5708F, -1.5621F, -1.6453F));
        trim.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(295, 19).addBox(-11.3313F, -9.3058F, 0.0F, 23.4009F, 14.4168F, 0.0F, N), PartPose.offsetAndRotation(-14.8527F, -35.9665F, -19.5667F, 1.5708F, 1.5621F, 1.6453F));
        trim.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(484, 47).addBox(-6.8F, -5.2145F, 0.0F, 13.6F, 10.4289F, 0.0F, N), PartPose.offsetAndRotation(14.908F, -38.5851F, -20.2F, -0.0745F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(30, 48).addBox(-6.8F, -5.2145F, 0.0F, 13.6F, 10.4289F, 0.0F, N), PartPose.offsetAndRotation(-14.908F, -38.5851F, -20.2F, -0.0745F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(0, 20).addBox(-14.8149F, -6.8447F, 0.0F, 29.6299F, 13.6894F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -38.4755F, -30.0825F, -0.206F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(428, 33).addBox(-14.8F, -6.6122F, 0.0F, 29.6F, 13.2242F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -38.5927F, -8.7198F, 3.0811F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(158, 0).addBox(-14.1F, -9.2F, 0.0F, 28.2F, 18.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -45.05F, -18.9F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(336, 69).addBox(-9.4F, -4.4085F, 0.0F, 18.8F, 8.8172F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -38.9938F, -8.7748F, 3.0792F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(286, 34).addBox(0.0F, 19.75F, -14.0F, 15.0F, 11.25F, 0.8F, SEU)
            .texOffs(318, 34).addBox(0.0F, 8.4F, -14.0F, 15.0F, 11.35F, 0.8F, NSED)
            .texOffs(350, 34).addBox(-15.0F, 19.75F, -14.0F, 15.0F, 11.25F, 0.8F, SWU)
            .texOffs(382, 34).addBox(-15.0F, 8.4F, -14.0F, 15.0F, 11.35F, 0.8F, NSWD)
            .texOffs(500, 0).addBox(13.6F, 13.0F, -8.5F, 4.6F, 15.4F, 0.9F, CubeDeformation.NONE)
            .texOffs(167, 19).addBox(13.6F, 13.0F, -12.3F, 3.8F, 15.4F, 0.9F, CubeDeformation.NONE)
            .texOffs(500, 17).addBox(-18.2F, 13.0F, -8.5F, 4.6F, 15.4F, 0.9F, CubeDeformation.NONE)
            .texOffs(177, 19).addBox(-17.4F, 13.0F, -12.3F, 3.8F, 15.4F, 0.9F, CubeDeformation.NONE)
            .texOffs(330, 148).addBox(8.9F, 26.0F, -47.2F, 2.2F, 2.2F, 0.8F, NSWEU)
            .texOffs(336, 148).addBox(3.9F, 26.0F, -47.2F, 2.2F, 2.2F, 0.8F, NSWEU)
            .texOffs(342, 148).addBox(-1.1F, 26.0F, -47.2F, 2.2F, 2.2F, 0.8F, NSWEU)
            .texOffs(348, 148).addBox(-6.1F, 26.0F, -47.2F, 2.2F, 2.2F, 0.8F, NSWEU)
            .texOffs(354, 148).addBox(-11.1F, 26.0F, -47.2F, 2.2F, 2.2F, 0.8F, CubeDeformation.NONE)
            .texOffs(111, 95).addBox(0.0F, 16.2F, -48.6F, 12.6F, 5.6F, 0.8F, NSEDU)
            .texOffs(138, 95).addBox(-12.6F, 16.2F, -48.6F, 12.6F, 5.6F, 0.8F, NSWDU)
            .texOffs(207, 48).addBox(5.0F, 20.5F, -17.0F, 9.8F, 9.9F, 0.6F, NSU)
            .texOffs(228, 48).addBox(5.0F, 10.4F, -17.0F, 9.8F, 10.1F, 0.6F, NSED)
            .texOffs(58, 48).addBox(-5.0F, 20.5F, -17.0F, 10.0F, 9.9F, 0.6F, NSU)
            .texOffs(185, 48).addBox(-5.0F, 10.4F, -17.0F, 10.0F, 10.1F, 0.6F, N)
            .texOffs(249, 48).addBox(-14.8F, 20.5F, -17.0F, 9.8F, 9.9F, 0.6F, NSU)
            .texOffs(80, 49).addBox(-14.8F, 10.4F, -17.0F, 9.8F, 10.1F, 0.6F, NSD)
            .texOffs(136, 49).addBox(-1.8F, -29.4F, -8.6F, 3.6F, 6.8F, 3.2F, SWEDU)
            .texOffs(418, 19).addBox(7.0F, -33.0F, -8.5F, 2.0F, 14.0F, 0.5F, CubeDeformation.NONE)
            .texOffs(172, 49).addBox(7.0F, -31.2F, -9.1F, 2.0F, 10.4F, 0.5F, CubeDeformation.NONE)
            .texOffs(504, 94).addBox(7.0F, -29.4F, -9.7F, 2.0F, 6.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(423, 19).addBox(-9.0F, -33.0F, -8.5F, 2.0F, 14.0F, 0.5F, CubeDeformation.NONE)
            .texOffs(177, 49).addBox(-9.0F, -31.2F, -9.1F, 2.0F, 10.4F, 0.5F, CubeDeformation.NONE)
            .texOffs(26, 95).addBox(-9.0F, -29.4F, -9.7F, 2.0F, 6.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(215, 0).addBox(5.75F, -11.0F, -20.0F, 11.85F, 15.0F, 3.8F, NSU)
            .texOffs(0, 0).addBox(5.75F, -26.25F, -20.0F, 11.85F, 15.25F, 3.8F, NS)
            .texOffs(247, 0).addBox(5.75F, -41.25F, -20.0F, 11.85F, 15.0F, 3.8F, NS)
            .texOffs(279, 0).addBox(5.75F, -56.4F, -20.0F, 11.85F, 15.15F, 3.8F, NSD)
            .texOffs(407, 0).addBox(-5.75F, -11.0F, -20.0F, 11.5F, 15.0F, 3.8F, NSU)
            .texOffs(64, 0).addBox(-5.75F, -26.25F, -20.0F, 11.5F, 15.25F, 3.8F, NS)
            .texOffs(438, 0).addBox(-5.75F, -41.25F, -20.0F, 11.5F, 15.0F, 3.8F, NS)
            .texOffs(469, 0).addBox(-5.75F, -56.4F, -20.0F, 11.5F, 15.15F, 3.8F, NSD)
            .texOffs(311, 0).addBox(-17.6F, -11.0F, -20.0F, 11.85F, 15.0F, 3.8F, NSU)
            .texOffs(32, 0).addBox(-17.6F, -26.25F, -20.0F, 11.85F, 15.25F, 3.8F, NS)
            .texOffs(343, 0).addBox(-17.6F, -41.25F, -20.0F, 11.85F, 15.0F, 3.8F, NS)
            .texOffs(375, 0).addBox(-17.6F, -56.4F, -20.0F, 11.85F, 15.15F, 3.8F, NSD)
            .texOffs(287, 95).addBox(9.4F, -14.2F, -20.2F, 4.8F, 6.4F, 0.25F, NWEDU)
            .texOffs(298, 95).addBox(9.4F, -48.2F, -20.2F, 4.8F, 6.4F, 0.25F, NWEDU)
            .texOffs(309, 95).addBox(-14.2F, -14.2F, -20.2F, 4.8F, 6.4F, 0.25F, NWEDU)
            .texOffs(320, 95).addBox(-14.2F, -48.2F, -20.2F, 4.8F, 6.4F, 0.25F, NWEDU)
            .texOffs(496, 58).addBox(-2.0F, -57.2F, -9.0F, 4.0F, 7.2F, 2.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(154, 60).addBox(-1.4F, -3.4F, -1.2F, 2.8F, 6.8F, 2.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(17.0F, -9.4F, -55.8F, 0.0F, -0.3142F, 0.0F));
        trim.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(88, 129).addBox(-45.0F, -28.0F, -12.6F, 9.0F, 3.4F, 0.5F, CubeDeformation.NONE)
            .texOffs(452, 86).addBox(-28.6F, -14.0F, -14.6F, 15.8F, 7.2F, 0.8F, NSEU)
            .texOffs(107, 132).addBox(-45.0F, -28.0F, 12.1F, 9.0F, 3.4F, 0.5F, NSWDU)
            .texOffs(0, 87).addBox(-28.6F, -14.0F, 13.8F, 15.8F, 7.2F, 0.8F, NSWEU)
            .texOffs(157, 114).addBox(-52.0F, -11.8F, -8.7F, 13.5F, 3.4F, 1.4F, NSWDU)
            .texOffs(187, 114).addBox(-38.5F, -11.8F, -8.7F, 13.5F, 3.4F, 1.4F, NSDU)
            .texOffs(217, 114).addBox(-25.0F, -11.8F, -8.7F, 13.5F, 3.4F, 1.4F, NSU)
            .texOffs(247, 114).addBox(-11.5F, -11.8F, -8.7F, 13.5F, 3.4F, 1.4F, NSDU)
            .texOffs(277, 114).addBox(2.0F, -11.8F, -8.7F, 13.5F, 3.4F, 1.4F, NSU)
            .texOffs(307, 114).addBox(15.5F, -11.8F, -8.7F, 13.5F, 3.4F, 1.4F, NSU)
            .texOffs(337, 114).addBox(29.0F, -11.8F, -8.7F, 13.5F, 3.4F, 1.4F, NSU)
            .texOffs(367, 114).addBox(42.5F, -11.8F, -8.7F, 13.5F, 3.4F, 1.4F, NSEU)
            .texOffs(397, 114).addBox(-52.0F, -11.8F, 7.3F, 13.5F, 3.4F, 1.4F, NSWU)
            .texOffs(427, 114).addBox(-38.5F, -11.8F, 7.3F, 13.5F, 3.4F, 1.4F, NSDU)
            .texOffs(457, 114).addBox(-25.0F, -11.8F, 7.3F, 13.5F, 3.4F, 1.4F, NSU)
            .texOffs(0, 119).addBox(-11.5F, -11.8F, 7.3F, 13.5F, 3.4F, 1.4F, NSDU)
            .texOffs(30, 119).addBox(2.0F, -11.8F, 7.3F, 13.5F, 3.4F, 1.4F, NSU)
            .texOffs(60, 119).addBox(15.5F, -11.8F, 7.3F, 13.5F, 3.4F, 1.4F, NSU)
            .texOffs(90, 119).addBox(29.0F, -11.8F, 7.3F, 13.5F, 3.4F, 1.4F, NSU)
            .texOffs(120, 119).addBox(42.5F, -11.8F, 7.3F, 13.5F, 3.4F, 1.4F, NSEU)
            .texOffs(498, 128).addBox(-21.2F, -26.55F, -12.0F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(460, 132).addBox(-21.2F, -26.55F, -5.0F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(474, 132).addBox(-21.2F, -26.55F, 4.0F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(488, 132).addBox(-21.2F, -26.55F, 11.0F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(225, 78).addBox(-28.0F, -25.0F, 14.5F, 7.75F, 7.6F, 0.5F, N)
            .texOffs(242, 78).addBox(-20.25F, -25.0F, 14.5F, 7.85F, 7.6F, 0.5F, NEU)
            .texOffs(259, 78).addBox(-28.0F, -32.6F, 14.5F, 7.75F, 7.6F, 0.5F, NSD)
            .texOffs(276, 78).addBox(-20.25F, -32.6F, 14.5F, 7.85F, 7.6F, 0.5F, NED)
            .texOffs(293, 78).addBox(-28.0F, -25.0F, -15.0F, 7.75F, 7.6F, 0.5F, S)
            .texOffs(310, 78).addBox(-20.25F, -25.0F, -15.0F, 7.85F, 7.6F, 0.5F, SEU)
            .texOffs(327, 78).addBox(-28.0F, -32.6F, -15.0F, 7.75F, 7.6F, 0.5F, NSD)
            .texOffs(344, 78).addBox(-20.25F, -32.6F, -15.0F, 7.85F, 7.6F, 0.5F, NSED)
            .texOffs(366, 148).addBox(-26.8F, -20.6F, 14.3F, 2.4F, 2.4F, 0.3F, NED)
            .texOffs(372, 148).addBox(-26.8F, -20.6F, -14.6F, 2.4F, 2.4F, 0.3F, SED)
            .texOffs(456, 78).addBox(-4.0F, -16.2F, -9.4F, 15.5F, 4.4F, 2.8F, NSWU)
            .texOffs(0, 79).addBox(11.5F, -16.2F, -9.4F, 15.25F, 4.4F, 2.8F, NSU)
            .texOffs(37, 79).addBox(26.75F, -16.2F, -9.4F, 15.5F, 4.4F, 2.8F, NSU)
            .texOffs(74, 79).addBox(42.25F, -16.2F, -9.4F, 15.35F, 4.4F, 2.8F, NSU)
            .texOffs(378, 148).addBox(-0.1F, -19.4F, -19.05F, 2.2F, 2.2F, 0.7F, NWEDU)
            .texOffs(384, 148).addBox(7.9F, -19.4F, -19.05F, 2.2F, 2.2F, 0.7F, NWEDU)
            .texOffs(390, 148).addBox(15.9F, -19.4F, -19.05F, 2.2F, 2.2F, 0.7F, NWEDU)
            .texOffs(396, 148).addBox(23.9F, -19.4F, -19.05F, 2.2F, 2.2F, 0.7F, NWEDU)
            .texOffs(402, 148).addBox(31.9F, -19.4F, -19.05F, 2.2F, 2.2F, 0.7F, NWEDU)
            .texOffs(408, 148).addBox(39.9F, -19.4F, -19.05F, 2.2F, 2.2F, 0.7F, NWEDU)
            .texOffs(414, 148).addBox(47.9F, -19.4F, -19.05F, 2.2F, 2.2F, 0.7F, NWEDU)
            .texOffs(111, 79).addBox(-4.0F, -16.2F, 6.6F, 15.5F, 4.4F, 2.8F, NSWU)
            .texOffs(148, 79).addBox(11.5F, -16.2F, 6.6F, 15.25F, 4.4F, 2.8F, NSU)
            .texOffs(378, 86).addBox(26.75F, -16.2F, 6.6F, 15.5F, 4.4F, 2.8F, NSU)
            .texOffs(415, 86).addBox(42.25F, -16.2F, 6.6F, 15.35F, 4.4F, 2.8F, NSU)
            .texOffs(420, 148).addBox(-0.1F, -19.4F, 18.35F, 2.2F, 2.2F, 0.7F, SWEDU)
            .texOffs(426, 148).addBox(7.9F, -19.4F, 18.35F, 2.2F, 2.2F, 0.7F, SWEDU)
            .texOffs(432, 148).addBox(15.9F, -19.4F, 18.35F, 2.2F, 2.2F, 0.7F, SWEDU)
            .texOffs(438, 148).addBox(23.9F, -19.4F, 18.35F, 2.2F, 2.2F, 0.7F, SWEDU)
            .texOffs(444, 148).addBox(31.9F, -19.4F, 18.35F, 2.2F, 2.2F, 0.7F, SWEDU)
            .texOffs(450, 148).addBox(39.9F, -19.4F, 18.35F, 2.2F, 2.2F, 0.7F, SWEDU)
            .texOffs(456, 148).addBox(47.9F, -19.4F, 18.35F, 2.2F, 2.2F, 0.7F, SWEDU)
            .texOffs(261, 95).addBox(-2.0F, -28.0F, 3.4F, 5.4F, 6.0F, 1.0F, NSWED)
            .texOffs(274, 95).addBox(-2.0F, -28.0F, -4.4F, 5.4F, 6.0F, 1.0F, NSWED)
            .texOffs(342, 19).addBox(3.2F, -15.8F, -17.6F, 12.4F, 8.4F, 6.2F, CubeDeformation.NONE)
            .texOffs(60, 87).addBox(4.0F, -15.0F, -17.9F, 10.8F, 6.8F, 0.4F, NWEDU)
            .texOffs(380, 19).addBox(3.2F, -15.8F, 11.4F, 12.4F, 8.4F, 6.2F, CubeDeformation.NONE)
            .texOffs(83, 87).addBox(4.0F, -15.0F, 17.5F, 10.8F, 6.8F, 0.4F, SWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(406, 161).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(5.0F, -48.2F, -14.0F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(165, 60).addBox(-1.4F, -3.4F, -1.2F, 2.8F, 6.8F, 2.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(-17.0F, -9.4F, -55.8F, 0.0F, 0.3142F, 0.0F));
        trim.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(412, 161).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-5.0F, -48.2F, -14.0F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(498, 148).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -13.0F, -5.8F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(503, 148).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -51.0F, -5.8F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(468, 142).addBox(-7.0F, -1.6F, -0.6627F, 14.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-16.6F, -38.0F, -5.8F, -1.1781F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(0, 143).addBox(-7.0F, -1.6F, -0.6627F, 14.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-16.6F, -38.0F, -5.8F, -0.3927F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(31, 143).addBox(-7.0F, -1.6F, -0.6627F, 14.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-16.6F, -38.0F, -5.8F, 0.3927F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(62, 143).addBox(-7.0F, -1.6F, -0.6627F, 14.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-16.6F, -38.0F, -5.8F, 1.1781F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(93, 143).addBox(-7.0F, -1.6F, -0.6627F, 14.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-16.6F, -38.0F, -5.8F, 1.9635F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(124, 143).addBox(-7.0F, -1.6F, -0.6627F, 14.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-16.6F, -38.0F, -5.8F, 2.7489F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(155, 143).addBox(-7.0F, -1.6F, -0.6627F, 14.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-16.6F, -38.0F, -5.8F, -2.7489F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(186, 143).addBox(-7.0F, -1.6F, -0.6627F, 14.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-16.6F, -38.0F, -5.8F, -1.9635F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(137, 136).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -31.0F, -5.8F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(144, 136).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -45.0F, -5.8F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(0, 149).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -50.8059F, -5.8484F, 1.3265F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(5, 149).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -52.9406F, -5.3162F, -1.8151F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(331, 95).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSWDU), PartPose.offsetAndRotation(14.6F, -7.0F, -38.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(331, 95).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(14.6F, -7.0F, -38.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(331, 95).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(14.6F, -7.0F, -38.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(331, 95).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, SDU), PartPose.offsetAndRotation(14.6F, -7.0F, -38.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(331, 95).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, SDU), PartPose.offsetAndRotation(14.6F, -7.0F, -38.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(331, 95).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(14.6F, -7.0F, -38.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(331, 95).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(14.6F, -7.0F, -38.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(331, 95).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSEDU), PartPose.offsetAndRotation(14.6F, -7.0F, -38.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(95, 19).addBox(-8.9F, -8.9F, 0.0F, 17.8F, 17.8F, 0.0F, N), PartPose.offsetAndRotation(11.6F, -7.0F, -38.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(331, 95).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSWDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -38.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(331, 95).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -38.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(331, 95).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -38.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(331, 95).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, SDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -38.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(331, 95).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -38.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(331, 95).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -38.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(331, 95).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -38.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(331, 95).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSEDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -38.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(131, 19).addBox(-8.9F, -8.9F, 0.0F, 17.8F, 17.8F, 0.0F, N), PartPose.offsetAndRotation(-11.6F, -7.0F, -38.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(355, 102).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, 0.2618F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(382, 102).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, 0.7854F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(409, 102).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, 1.309F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(436, 102).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, 1.8326F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(463, 102).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, 2.3562F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(0, 103).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, 2.8798F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(27, 108).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, -2.8798F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(54, 108).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, -2.3562F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(81, 108).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, -1.8326F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(108, 108).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, -1.309F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(135, 108).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, -0.7854F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(162, 108).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, -0.2618F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(377, 94).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(13.6F, -10.2F, 2.0F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(467, 119).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, 0.2618F));
        trim.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(473, 119).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, 0.7854F));
        trim.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(479, 119).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, 1.309F));
        trim.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(485, 119).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, 1.8326F));
        trim.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(491, 119).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, 2.3562F));
        trim.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(497, 119).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, 2.8798F));
    }

    private static void trim2(PartDefinition root) {
        PartDefinition trim = root.getChild("trim");
        trim.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(503, 119).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, -2.8798F));
        trim.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(0, 124).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, -2.3562F));
        trim.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(6, 124).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, -1.8326F));
        trim.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(12, 124).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, -1.309F));
        trim.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(18, 124).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, -0.7854F));
        trim.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(24, 124).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, -0.2618F));
        trim.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(407, 94).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(13.6F, -10.2F, -6.15F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(30, 124).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, 0.2618F));
        trim.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(36, 124).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, 0.7854F));
        trim.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(42, 124).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, 1.309F));
        trim.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(48, 124).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, 1.8326F));
        trim.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(54, 124).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, 2.3562F));
        trim.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(60, 124).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, 2.8798F));
        trim.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(66, 124).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, -2.8798F));
        trim.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(72, 124).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, -2.3562F));
        trim.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(78, 124).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, -1.8326F));
        trim.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(84, 124).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, -1.309F));
        trim.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(96, 124).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, -0.2618F));
        trim.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(437, 94).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(13.6F, -10.2F, -0.45F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(383, 161).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(13.6F, -14.2F, -7.4F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(360, 148).addBox(7.0F, -31.4F, -24.35F, 2.0F, 1.6F, 0.75F, NSWED), PartPose.offsetAndRotation(0.0F, -13.0098F, 10.6835F, 0.4363F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(94, 70).addBox(-3.9F, -3.35F, -0.7F, 7.8F, 6.7F, 1.4F, NWU), PartPose.offsetAndRotation(8.0F, -25.1F, -18.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(248, 34).addBox(4.2F, -37.0F, -15.7F, 7.6F, 11.6F, 1.4F, NSWED)
            .texOffs(160, 37).addBox(11.0F, -35.0F, -16.5F, 1.0F, 8.4F, 2.0F, NWED)
            .texOffs(160, 48).addBox(4.0F, -35.0F, -16.5F, 1.0F, 8.4F, 2.0F, NSWED)
            .texOffs(393, 119).addBox(5.9F, -41.3F, -15.9F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE)
            .texOffs(267, 34).addBox(-11.8F, -37.0F, -15.7F, 7.6F, 11.6F, 1.4F, NSWED)
            .texOffs(150, 49).addBox(-5.0F, -35.0F, -16.5F, 1.0F, 8.4F, 2.0F, NSWED)
            .texOffs(166, 49).addBox(-12.0F, -35.0F, -16.5F, 1.0F, 8.4F, 2.0F, NWED)
            .texOffs(405, 119).addBox(-10.1F, -41.3F, -15.9F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 2.6052F, -5.6131F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(0, 129).addBox(-3.8F, -0.2F, -1.6F, 7.6F, 0.4F, 3.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(7.0F, -43.0F, -26.4F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(113, 70).addBox(-3.9F, -3.35F, -0.7F, 7.8F, 6.7F, 1.4F, NWEU), PartPose.offsetAndRotation(-8.0F, -25.1F, -18.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(22, 129).addBox(-3.8F, -0.2F, -1.6F, 7.6F, 0.4F, 3.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(-7.0F, -43.0F, -26.4F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(454, 47).addBox(-7.5F, -5.4F, 0.0F, 15.0F, 10.8F, 0.0F, N), PartPose.offsetAndRotation(16.1F, -22.4F, -20.3F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(0, 48).addBox(-7.5F, -5.4F, 0.0F, 15.0F, 10.8F, 0.0F, N), PartPose.offsetAndRotation(-16.1F, -22.4F, -20.3F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(468, 68).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSWDU), PartPose.offsetAndRotation(13.7F, -7.0F, 26.0F, 0.0F, -0.4072F, -1.5708F));
        trim.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(475, 68).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSU), PartPose.offsetAndRotation(13.7F, -7.0F, 26.0F, 0.0F, -0.6981F, -1.5708F));
        trim.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(482, 68).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSU), PartPose.offsetAndRotation(13.7F, -7.0F, 26.0F, 0.0F, -0.989F, -1.5708F));
        trim.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(489, 68).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSU), PartPose.offsetAndRotation(13.7F, -7.0F, 26.0F, 0.0F, -1.2799F, -1.5708F));
        trim.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(496, 68).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSU), PartPose.offsetAndRotation(13.7F, -7.0F, 26.0F, -1.5708F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(503, 68).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSU), PartPose.offsetAndRotation(13.7F, -7.0F, 26.0F, -3.1416F, -1.2799F, 1.5708F));
        trim.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(0, 69).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSU), PartPose.offsetAndRotation(13.7F, -7.0F, 26.0F, -3.1416F, -0.989F, 1.5708F));
        trim.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(7, 69).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSU), PartPose.offsetAndRotation(13.7F, -7.0F, 26.0F, -3.1416F, -0.6981F, 1.5708F));
        trim.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(14, 69).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSEDU), PartPose.offsetAndRotation(13.7F, -7.0F, 26.0F, -3.1416F, -0.4072F, 1.5708F));
        trim.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(21, 69).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSWDU), PartPose.offsetAndRotation(-13.7F, -7.0F, 26.0F, 0.0F, -0.4072F, -1.5708F));
        trim.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(28, 69).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSD), PartPose.offsetAndRotation(-13.7F, -7.0F, 26.0F, 0.0F, -0.6981F, -1.5708F));
        trim.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(35, 69).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSD), PartPose.offsetAndRotation(-13.7F, -7.0F, 26.0F, 0.0F, -0.989F, -1.5708F));
        trim.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(42, 69).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSD), PartPose.offsetAndRotation(-13.7F, -7.0F, 26.0F, 0.0F, -1.2799F, -1.5708F));
        trim.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(49, 69).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSD), PartPose.offsetAndRotation(-13.7F, -7.0F, 26.0F, -1.5708F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(56, 69).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSD), PartPose.offsetAndRotation(-13.7F, -7.0F, 26.0F, -3.1416F, -1.2799F, 1.5708F));
        trim.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(63, 69).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSD), PartPose.offsetAndRotation(-13.7F, -7.0F, 26.0F, -3.1416F, -0.989F, 1.5708F));
        trim.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(176, 69).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSD), PartPose.offsetAndRotation(-13.7F, -7.0F, 26.0F, -3.1416F, -0.6981F, 1.5708F));
        trim.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(183, 69).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSEDU), PartPose.offsetAndRotation(-13.7F, -7.0F, 26.0F, -3.1416F, -0.4072F, 1.5708F));
        trim.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(415, 128).addBox(5.75F, -1.0F, -1.0F, 11.85F, 2.0F, 2.0F, NSEDU)
            .texOffs(471, 128).addBox(-5.75F, -1.0F, -1.0F, 11.5F, 2.0F, 2.0F, NSDU)
            .texOffs(443, 128).addBox(-17.6F, -1.0F, -1.0F, 11.85F, 2.0F, 2.0F, NSWDU), PartPose.offsetAndRotation(0.0F, -18.6F, 57.4F, -0.0698F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(114, 124).addBox(-17.7F, -0.8F, -0.8F, 35.4F, 1.6F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.0F, -31.7F, -5.4F, -1.5708F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(188, 124).addBox(-17.7F, -0.8F, -0.8F, 35.4F, 1.6F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.0F, -31.7F, -5.4F, -1.5708F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(228, 132).addBox(-3.4F, -2.0F, -0.6498F, 6.8F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(0.0F, -25.0F, 0.7F, -2.8274F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(245, 132).addBox(-3.4F, -2.0F, -0.6498F, 6.8F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(0.0F, -25.0F, 0.7F, -2.1991F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(262, 132).addBox(-3.4F, -2.0F, -0.6498F, 6.8F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(0.0F, -25.0F, 0.7F, -1.5708F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(279, 132).addBox(-3.4F, -2.0F, -0.6498F, 6.8F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(0.0F, -25.0F, 0.7F, -0.9425F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(296, 132).addBox(-3.4F, -2.0F, -0.6498F, 6.8F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(0.0F, -25.0F, 0.7F, -0.3142F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(347, 132).addBox(-3.4F, -2.0F, -0.6498F, 6.8F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(0.0F, -25.0F, 0.7F, 1.5708F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(364, 132).addBox(-3.4F, -2.0F, -0.6498F, 6.8F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(0.0F, -25.0F, 0.7F, 2.1991F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(381, 132).addBox(-3.4F, -2.0F, -0.6498F, 6.8F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(0.0F, -25.0F, 0.7F, 2.8274F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(417, 119).addBox(-2.25F, -2.25F, 0.0F, 4.5F, 4.5F, 0.0F, N), PartPose.offsetAndRotation(3.4F, -25.0F, 0.7F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(385, 139).addBox(-9.0F, -1.6F, -0.6627F, 18.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(4.0F, -14.0F, 21.0F, 1.1781F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(424, 139).addBox(-9.0F, -1.6F, -0.6627F, 18.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(4.0F, -14.0F, 21.0F, 1.9635F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(463, 139).addBox(-9.0F, -1.6F, -0.6627F, 18.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(4.0F, -14.0F, 21.0F, 2.7489F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(0, 140).addBox(-9.0F, -1.6F, -0.6627F, 18.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(4.0F, -14.0F, 21.0F, -2.7489F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(39, 140).addBox(-9.0F, -1.6F, -0.6627F, 18.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(4.0F, -14.0F, 21.0F, -1.9635F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(78, 140).addBox(-9.0F, -1.6F, -0.6627F, 18.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(4.0F, -14.0F, 21.0F, -1.1781F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(158, 136).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(4.0F, -14.0F, 30.0F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(391, 161).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(4.0F, -14.0F, 44.0F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(156, 140).addBox(-9.0F, -1.6F, -0.6627F, 18.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-4.0F, -14.0F, 21.0F, 0.3927F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(195, 140).addBox(-9.0F, -1.6F, -0.6627F, 18.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-4.0F, -14.0F, 21.0F, 1.1781F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(234, 142).addBox(-9.0F, -1.6F, -0.6627F, 18.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-4.0F, -14.0F, 21.0F, 1.9635F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(273, 142).addBox(-9.0F, -1.6F, -0.6627F, 18.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-4.0F, -14.0F, 21.0F, 2.7489F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(312, 142).addBox(-9.0F, -1.6F, -0.6627F, 18.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-4.0F, -14.0F, 21.0F, -2.7489F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(351, 142).addBox(-9.0F, -1.6F, -0.6627F, 18.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-4.0F, -14.0F, 21.0F, -1.9635F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(172, 136).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(-4.0F, -14.0F, 30.0F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(399, 161).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-4.0F, -14.0F, 44.0F, 3.1416F, 0.0F, 3.1416F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(132, 146).addBox(-2.2F, -31.2F, -55.0F, 4.4F, 1.2F, 1.4F, NSWED)
            .texOffs(468, 148).addBox(9.3F, -7.0F, -59.2F, 1.0F, 0.8F, 1.4F, NWEDU)
            .texOffs(339, 161).addBox(9.3F, -6.2F, -59.2F, 1.0F, 0.8F, 0.6F, NSWEU)
            .texOffs(478, 148).addBox(-10.3F, -7.0F, -59.2F, 1.0F, 0.8F, 1.4F, NWEDU)
            .texOffs(343, 161).addBox(-10.3F, -6.2F, -59.2F, 1.0F, 0.8F, 0.6F, NSWEU)
            .texOffs(289, 163).addBox(0.0F, -11.7F, -58.6F, 9.0F, 0.7F, 0.3F, NEDU)
            .texOffs(308, 163).addBox(-9.0F, -11.7F, -58.6F, 9.0F, 0.7F, 0.3F, NWDU)
            .texOffs(346, 153).addBox(-13.4F, -32.2F, -32.4F, 26.8F, 0.45F, 1.2F, NWEDU)
            .texOffs(436, 162).addBox(-14.8F, -32.0F, -27.5F, 29.6F, 0.4F, 0.22F, SD)
            .texOffs(286, 161).addBox(12.3F, -31.75F, -27.5F, 2.2F, 1.1F, 0.35F, SWD)
            .texOffs(292, 161).addBox(-14.5F, -31.75F, -27.5F, 2.2F, 1.1F, 0.35F, SED)
            .texOffs(298, 161).addBox(-4.7F, -31.75F, -27.5F, 2.2F, 1.1F, 0.35F, SWED)
            .texOffs(174, 161).addBox(-10.6F, -30.1F, -28.3F, 5.2F, 1.2F, 0.3F, SWE)
            .texOffs(20, 149).addBox(-4.0F, -30.0F, -22.4F, 1.2F, 1.4F, 1.2F, NSWED)
            .texOffs(25, 149).addBox(-14.6F, -24.5F, -23.6F, 0.5F, 0.5F, 1.6F, NSED)
            .texOffs(30, 149).addBox(14.1F, -24.5F, -23.6F, 0.5F, 0.5F, 1.6F, SWD)
            .texOffs(319, 161).addBox(11.2F, -20.7F, 14.0F, 1.2F, 0.6F, 1.2F, NSWED)
            .texOffs(324, 161).addBox(11.2F, -20.7F, 48.0F, 1.2F, 0.6F, 1.2F, NSWED)
            .texOffs(329, 161).addBox(-12.4F, -20.7F, 14.0F, 1.2F, 0.6F, 1.2F, NSWED)
            .texOffs(334, 161).addBox(-12.4F, -20.7F, 48.0F, 1.2F, 0.6F, 1.2F, NSWED)
            .texOffs(462, 148).addBox(-0.5F, -20.7F, 51.6F, 1.0F, 0.7F, 1.6F, SWED)
            .texOffs(40, 149).addBox(17.2F, -12.2F, 8.6F, 0.8F, 1.2F, 1.6F, NEDU)
            .texOffs(45, 149).addBox(-18.2F, -12.2F, 8.6F, 0.8F, 1.2F, 1.6F, NSWDU)
            .texOffs(239, 161).addBox(8.9F, -9.0F, 60.0F, 3.0F, 1.0F, 0.6F, SWEDU)
            .texOffs(247, 161).addBox(-11.9F, -9.0F, 60.0F, 3.0F, 1.0F, 0.6F, SWEDU)
            .texOffs(34, 160).addBox(9.6F, -3.4F, 36.85F, 8.2F, 1.4F, 0.25F, SWEDU)
            .texOffs(51, 161).addBox(-17.8F, -3.4F, 36.85F, 8.2F, 1.4F, 0.25F, SWEDU), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(150, 157).addBox(-6.863F, -0.42F, -0.3F, 13.7259F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.5166F, -38.4553F, -29.85F, -1.5708F, 0.2054F, 1.4963F));
        trim_detail.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(179, 157).addBox(-6.8629F, -0.42F, -0.3F, 13.7259F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.5166F, -38.4553F, -29.85F, -1.5708F, 0.2054F, 1.6453F));
        trim_detail.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(324, 157).addBox(-6.6304F, -0.42F, -0.3F, 13.2609F, 0.84F, 0.6F, SEDU), PartPose.offsetAndRotation(14.5091F, -38.5553F, -8.95F, -1.5708F, -0.0604F, 1.4963F));
        trim_detail.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(352, 157).addBox(-6.6305F, -0.42F, -0.3F, 13.2609F, 0.84F, 0.6F, NEDU), PartPose.offsetAndRotation(-14.5091F, -38.5553F, -8.95F, -1.5708F, -0.0604F, 1.6453F));
        trim_detail.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(116, 155).addBox(-6.8629F, -0.24F, -0.5F, 13.7259F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(13.9149F, -38.5F, -30.2F, -1.5708F, 0.2054F, 1.4963F));
        trim_detail.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(146, 155).addBox(-6.863F, -0.24F, -0.5F, 13.7259F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-13.9149F, -38.5F, -30.2F, -1.5708F, 0.2054F, 1.6453F));
        trim_detail.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(266, 157).addBox(-6.6305F, -0.24F, -0.5F, 13.2609F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(13.9075F, -38.6F, -8.6F, -1.5708F, -0.0604F, 1.4963F));
        trim_detail.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(295, 157).addBox(-6.6304F, -0.24F, -0.5F, 13.2609F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-13.9075F, -38.6F, -8.6F, -1.5708F, -0.0604F, 1.6453F));
        trim_detail.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(140, 163).addBox(-10.3F, -0.25F, -0.25F, 20.6F, 0.5F, 0.5F, SWEDU), PartPose.offsetAndRotation(15.6475F, -32.7074F, -19.7F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(183, 163).addBox(-10.3F, -0.25F, -0.25F, 20.6F, 0.5F, 0.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(-15.6475F, -32.7074F, -19.7F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(449, 153).addBox(-9.7F, -0.3F, -0.3F, 19.4F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.8293F, -45.0149F, -18.9F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(0, 154).addBox(-9.7F, -0.3F, -0.3F, 19.4F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.8293F, -45.0149F, -18.9F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(491, 19).addBox(-0.4F, -13.2F, -0.3F, 0.8F, 12.6F, 0.6F, NSWED), PartPose.offsetAndRotation(0.0F, -31.8F, -31.6F, 0.2059F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(359, 163).addBox(-2.0785F, -0.22F, -0.22F, 4.1569F, 0.44F, 0.44F, NSEDU), PartPose.offsetAndRotation(17.0F, -25.4F, -46.0F, -1.5708F, -0.1937F, 1.7682F));
        trim_detail.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(40, 154).addBox(-9.0022F, -0.3F, -0.3F, 18.0044F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(16.7F, -28.0F, -30.2F, -1.5708F, 0.0222F, 1.5708F));
        trim_detail.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(54, 159).addBox(-6.0F, -0.3F, -0.3F, 12.0F, 0.6F, 0.6F, NWEDU), PartPose.offsetAndRotation(16.6F, -24.0F, -10.4F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(509, 94).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, 0.5236F));
        trim_detail.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(340, 95).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(343, 95).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, 2.618F));
        trim_detail.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(346, 95).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, -2.618F));
        trim_detail.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(349, 95).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(352, 95).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, -0.5236F));
        trim_detail.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(369, 163).addBox(-2.0785F, -0.22F, -0.22F, 4.1569F, 0.44F, 0.44F, NSEDU), PartPose.offsetAndRotation(-17.0F, -25.4F, -46.0F, -1.5708F, -0.1937F, 1.3734F));
        trim_detail.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(78, 155).addBox(-9.0022F, -0.3F, -0.3F, 18.0044F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-16.7F, -28.0F, -30.2F, -1.5708F, 0.0222F, 1.5708F));
        trim_detail.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(80, 159).addBox(-6.0F, -0.3F, -0.3F, 12.0F, 0.6F, 0.6F, SWEDU), PartPose.offsetAndRotation(-16.6F, -24.0F, -10.4F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(355, 95).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(-5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, 0.5236F));
        trim_detail.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(358, 95).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(-5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(361, 95).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(-5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, 2.618F));
        trim_detail.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(364, 95).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(-5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, -2.618F));
        trim_detail.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(367, 95).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(-5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(370, 95).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(-5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, -0.5236F));
        trim_detail.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(304, 161).addBox(-15.8F, -29.15F, -15.87F, 2.2F, 1.1F, 0.08F, N)
            .texOffs(379, 163).addBox(-16.0F, -29.05F, -16.4F, 2.8F, 0.5F, 0.45F, NWEDU)
            .texOffs(309, 161).addBox(-15.8F, -29.15F, 15.83F, 2.2F, 1.1F, 0.08F, SU)
            .texOffs(386, 163).addBox(-16.0F, -29.05F, 15.95F, 2.8F, 0.5F, 0.45F, SWEDU)
            .texOffs(106, 159).addBox(-3.4F, -17.1F, 18.55F, 12.15F, 0.8F, 0.17F, SWDU)
            .texOffs(131, 159).addBox(8.75F, -17.1F, 18.55F, 12.0F, 0.8F, 0.17F, SDU)
            .texOffs(156, 159).addBox(20.75F, -17.1F, 18.55F, 12.0F, 0.8F, 0.17F, SDU)
            .texOffs(181, 159).addBox(32.75F, -17.1F, 18.55F, 12.25F, 0.8F, 0.17F, SDU)
            .texOffs(206, 159).addBox(45.0F, -17.1F, 18.55F, 12.0F, 0.8F, 0.17F, SEDU)
            .texOffs(231, 159).addBox(-3.4F, -17.1F, -18.72F, 12.15F, 0.8F, 0.17F, NWDU)
            .texOffs(256, 159).addBox(8.75F, -17.1F, -18.72F, 12.0F, 0.8F, 0.17F, NDU)
            .texOffs(281, 159).addBox(20.75F, -17.1F, -18.72F, 12.0F, 0.8F, 0.17F, NDU)
            .texOffs(306, 159).addBox(32.75F, -17.1F, -18.72F, 12.25F, 0.8F, 0.17F, NDU)
            .texOffs(331, 159).addBox(45.0F, -17.1F, -18.72F, 12.0F, 0.8F, 0.17F, NEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(195, 161).addBox(-1.8248F, -0.3F, -0.3F, 3.6497F, 0.6F, 0.6F, NSDU), PartPose.offsetAndRotation(17.6F, -30.54F, -27.9F, -3.1416F, -0.1651F, 3.1416F));
        trim_detail.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(204, 161).addBox(-1.8248F, -0.3F, -0.3F, 3.6497F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(17.6F, -37.8F, -27.9F, -3.1416F, -0.1651F, 3.1416F));
        trim_detail.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(213, 161).addBox(-1.8248F, -0.3F, -0.3F, 3.6497F, 0.6F, 0.6F, NSDU), PartPose.offsetAndRotation(-17.6F, -30.54F, -27.9F, 0.0F, -0.1651F, 0.0F));
        trim_detail.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(222, 161).addBox(-1.8248F, -0.3F, -0.3F, 3.6497F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(-17.6F, -37.8F, -27.9F, 0.0F, -0.1651F, 0.0F));
        trim_detail.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(488, 148).addBox(-11.4F, 18.0F, -47.8F, 1.4F, 2.0F, 1.0F, WEDU)
            .texOffs(493, 148).addBox(10.0F, 18.0F, -47.8F, 1.4F, 2.0F, 1.0F, WEDU)
            .texOffs(39, 95).addBox(-14.6F, 17.2F, -22.8F, 1.2F, 6.6F, 0.8F, NEU)
            .texOffs(43, 95).addBox(13.4F, 17.2F, -22.8F, 1.2F, 6.6F, 0.8F, NW)
            .texOffs(222, 136).addBox(11.3F, -6.6F, -20.08F, 1.0F, 3.2F, 0.18F, NWDU)
            .texOffs(225, 136).addBox(11.3F, -22.6F, -20.08F, 1.0F, 3.2F, 0.18F, NWDU)
            .texOffs(228, 136).addBox(11.3F, -38.6F, -20.08F, 1.0F, 3.2F, 0.18F, NWDU)
            .texOffs(231, 136).addBox(11.3F, -50.6F, -20.08F, 1.0F, 3.2F, 0.18F, NWD)
            .texOffs(234, 136).addBox(-12.3F, -6.6F, -20.08F, 1.0F, 3.2F, 0.18F, NWDU)
            .texOffs(237, 136).addBox(-12.3F, -22.6F, -20.08F, 1.0F, 3.2F, 0.18F, NWDU)
            .texOffs(240, 136).addBox(-12.3F, -38.6F, -20.08F, 1.0F, 3.2F, 0.18F, NWDU)
            .texOffs(243, 136).addBox(-12.3F, -50.6F, -20.08F, 1.0F, 3.2F, 0.18F, NWD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(265, 163).addBox(-5.8138F, -0.18F, -0.18F, 11.6276F, 0.36F, 0.36F, NSWDU), PartPose.offsetAndRotation(-13.4F, -52.2F, -11.0F, -1.5708F, 0.0689F, 1.5708F));
        trim_detail.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(327, 163).addBox(-4.3186F, -0.18F, -0.18F, 8.6371F, 0.36F, 0.36F, NSWDU), PartPose.offsetAndRotation(13.4F, -50.7F, -11.0F, -1.5708F, 0.0928F, 1.5708F));
        trim_detail.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(110, 149).addBox(-19.0F, -1.0F, -0.4142F, 38.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-16.6F, -32.0F, -5.8F, -1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(110, 151).addBox(-19.0F, -1.0F, -0.4142F, 38.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-16.6F, -32.0F, -5.8F, -0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(188, 151).addBox(-19.0F, -1.0F, -0.4142F, 38.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-16.6F, -32.0F, -5.8F, 0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(266, 151).addBox(-19.0F, -1.0F, -0.4142F, 38.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-16.6F, -32.0F, -5.8F, 1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(344, 151).addBox(-19.0F, -1.0F, -0.4142F, 38.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-16.6F, -32.0F, -5.8F, 1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(422, 151).addBox(-19.0F, -1.0F, -0.4142F, 38.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-16.6F, -32.0F, -5.8F, 2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(0, 152).addBox(-19.0F, -1.0F, -0.4142F, 38.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-16.6F, -32.0F, -5.8F, -2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(78, 153).addBox(-19.0F, -1.0F, -0.4142F, 38.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-16.6F, -32.0F, -5.8F, -1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(274, 148).addBox(-1.1F, -1.1F, -0.4556F, 2.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-16.6F, -51.8733F, -5.5823F, -1.1781F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(281, 148).addBox(-1.1F, -1.1F, -0.4556F, 2.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-16.6F, -51.8733F, -5.5823F, -0.3927F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(288, 148).addBox(-1.1F, -1.1F, -0.4556F, 2.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-16.6F, -51.8733F, -5.5823F, 0.3927F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(295, 148).addBox(-1.1F, -1.1F, -0.4556F, 2.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-16.6F, -51.8733F, -5.5823F, 1.1781F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(302, 148).addBox(-1.1F, -1.1F, -0.4556F, 2.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-16.6F, -51.8733F, -5.5823F, 1.9635F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(309, 148).addBox(-1.1F, -1.1F, -0.4556F, 2.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-16.6F, -51.8733F, -5.5823F, 2.7489F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(316, 148).addBox(-1.1F, -1.1F, -0.4556F, 2.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-16.6F, -51.8733F, -5.5823F, -2.7489F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(323, 148).addBox(-1.1F, -1.1F, -0.4556F, 2.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-16.6F, -51.8733F, -5.5823F, -1.9635F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(314, 161).addBox(-17.2F, -53.08F, -6.4F, 1.2F, 0.28F, 1.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -0.1118F, -12.5103F, -0.2443F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(248, 136).addBox(-44.0F, -0.55F, -0.55F, 88.0F, 1.1F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -9.0F, 2.0F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(347, 161).addBox(-0.3728F, -0.9F, -0.4F, 0.7456F, 0.9F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -13.8F, -7.4F, -1.5708F, 0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(351, 161).addBox(-0.3728F, -0.9F, -0.4F, 0.7456F, 0.9F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -13.8F, -7.4F, -1.5708F, 1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(355, 161).addBox(-0.3728F, -0.9F, -0.4F, 0.7456F, 0.9F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -13.8F, -7.4F, 1.5708F, 1.1781F, 3.1416F));
    }

    private static void trim3(PartDefinition root) {
        PartDefinition trim_detail = root.getChild("trim").getChild("detail");
        trim_detail.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(359, 161).addBox(-0.3728F, -0.9F, -0.4F, 0.7456F, 0.9F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -13.8F, -7.4F, 1.5708F, 0.3927F, 3.1416F));
        trim_detail.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(363, 161).addBox(-0.3728F, -0.9F, -0.4F, 0.7456F, 0.9F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -13.8F, -7.4F, 1.5708F, -0.3927F, -3.1416F));
        trim_detail.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(367, 161).addBox(-0.3728F, -0.9F, -0.4F, 0.7456F, 0.9F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -13.8F, -7.4F, 1.5708F, -1.1781F, -3.1416F));
        trim_detail.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(371, 161).addBox(-0.3728F, -0.9F, -0.4F, 0.7456F, 0.9F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -13.8F, -7.4F, -1.5708F, -1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(375, 161).addBox(-0.3728F, -0.9F, -0.4F, 0.7456F, 0.9F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -13.8F, -7.4F, -1.5708F, -0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(255, 161).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, 0.4174F, -0.131F, 0.2864F));
        trim_detail.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(255, 161).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, 0.2675F, -0.3489F, 0.8951F));
        trim_detail.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(255, 161).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(255, 161).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, -0.2675F, -0.3489F, 2.2465F));
        trim_detail.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(255, 161).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, SU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, -0.4174F, -0.131F, 2.8552F));
        trim_detail.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(255, 161).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, -0.4174F, 0.131F, -2.8552F));
        trim_detail.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(255, 161).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, -0.2675F, 0.3489F, -2.2465F));
        trim_detail.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(255, 161).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(255, 161).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, 0.2675F, 0.3489F, -0.8951F));
        trim_detail.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(255, 161).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, 0.4174F, 0.131F, -0.2864F));
        trim_detail.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(246, 136).addBox(7.65F, -34.1F, -24.12F, 0.7F, 3.1F, 0.24F, NSW), PartPose.offsetAndRotation(-22.6F, -47.9933F, -5.6296F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(246, 136).addBox(7.65F, -34.1F, -24.12F, 0.7F, 3.1F, 0.24F, NSE), PartPose.offsetAndRotation(38.6F, -33.4924F, 1.1323F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(246, 136).addBox(7.65F, -34.1F, -24.12F, 0.7F, 3.1F, 0.24F, SWE), PartPose.offsetAndRotation(16.0F, -68.4759F, -15.1807F, -0.4363F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(185, 161).addBox(-28.0F, -31.1F, -8.5F, 3.7F, 1.0F, 1.0F, NSD), PartPose.offsetAndRotation(0.0F, -13.0098F, 10.6835F, 1.5708F, -1.1345F, -1.5708F));
        trim_detail.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(393, 163).addBox(8.4F, -30.75F, -25.6F, 2.0F, 0.25F, 0.3F, SED)
            .texOffs(398, 163).addBox(5.6F, -30.75F, -25.6F, 2.0F, 0.25F, 0.3F, SWD), PartPose.offsetAndRotation(0.0F, -13.0098F, 10.6835F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(415, 161).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(9.6F, -18.4F, -29.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(418, 161).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWD), PartPose.offsetAndRotation(8.0F, -18.4F, -29.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(421, 161).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SED), PartPose.offsetAndRotation(6.4F, -18.4F, -29.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(496, 162).addBox(-3.6069F, -0.25F, -0.25F, 7.2139F, 0.5F, 0.5F, NSDU), PartPose.offsetAndRotation(-3.0F, -25.9F, -23.6F, 1.3178F, 0.5225F, 1.4425F));
        trim_detail.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(100, 161).addBox(5.0F, -37.7F, -15.5F, 6.0F, 0.7F, 1.1F, NSWED)
            .texOffs(426, 161).addBox(8.9F, -39.0F, -15.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(428, 161).addBox(6.7F, -39.0F, -15.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(510, 58).addBox(11.7F, -37.5F, -14.3F, 0.8F, 9.5F, 0.15F, NSWED)
            .texOffs(115, 161).addBox(-11.0F, -37.7F, -15.5F, 6.0F, 0.7F, 1.1F, NSWED)
            .texOffs(430, 161).addBox(-7.1F, -39.0F, -15.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(432, 161).addBox(-9.3F, -39.0F, -15.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(510, 68).addBox(-12.5F, -37.5F, -14.3F, 0.8F, 9.5F, 0.15F, NSWED), PartPose.offsetAndRotation(0.0F, 2.6052F, -5.6131F, -0.2094F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(345, 163).addBox(-3.2423F, -0.2F, -0.2F, 6.4846F, 0.4F, 0.4F, NSWD), PartPose.offsetAndRotation(0.0F, -21.95F, 5.1F, -1.5708F, 1.1071F, -1.5708F));
        trim_detail.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(0, 163).addBox(-20.7F, -0.2F, -0.2F, 41.4F, 0.4F, 0.4F, NSED), PartPose.offsetAndRotation(0.0F, -20.4F, 28.7F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(236, 155).addBox(-7.0F, -0.9F, -0.3728F, 14.0F, 0.9F, 0.7456F, D), PartPose.offsetAndRotation(4.0F, -14.0F, 37.0F, 1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(266, 155).addBox(-7.0F, -0.9F, -0.3728F, 14.0F, 0.9F, 0.7456F, D), PartPose.offsetAndRotation(4.0F, -14.0F, 37.0F, 2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(296, 155).addBox(-7.0F, -0.9F, -0.3728F, 14.0F, 0.9F, 0.7456F, D), PartPose.offsetAndRotation(4.0F, -14.0F, 37.0F, -2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(326, 155).addBox(-7.0F, -0.9F, -0.3728F, 14.0F, 0.9F, 0.7456F, D), PartPose.offsetAndRotation(4.0F, -14.0F, 37.0F, -1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(356, 155).addBox(-7.0F, -0.9F, -0.3728F, 14.0F, 0.9F, 0.7456F, D), PartPose.offsetAndRotation(4.0F, -14.0F, 37.0F, -1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(446, 155).addBox(-7.0F, -0.9F, -0.3728F, 14.0F, 0.9F, 0.7456F, D), PartPose.offsetAndRotation(-4.0F, -14.0F, 37.0F, 1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(476, 155).addBox(-7.0F, -0.9F, -0.3728F, 14.0F, 0.9F, 0.7456F, D), PartPose.offsetAndRotation(-4.0F, -14.0F, 37.0F, 1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(0, 156).addBox(-7.0F, -0.9F, -0.3728F, 14.0F, 0.9F, 0.7456F, D), PartPose.offsetAndRotation(-4.0F, -14.0F, 37.0F, 2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(30, 156).addBox(-7.0F, -0.9F, -0.3728F, 14.0F, 0.9F, 0.7456F, D), PartPose.offsetAndRotation(-4.0F, -14.0F, 37.0F, -2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(60, 157).addBox(-7.0F, -0.9F, -0.3728F, 14.0F, 0.9F, 0.7456F, D), PartPose.offsetAndRotation(-4.0F, -14.0F, 37.0F, -1.9635F, -1.5708F, 0.0F));
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create()
            .texOffs(0, 109).addBox(12.8F, -19.7F, -54.1F, 3.8F, 4.5F, 0.7F, NWEDU)
            .texOffs(230, 148).addBox(10.0F, -10.6F, -58.8F, 3.2F, 2.2F, 0.6F, NWEDU)
            .texOffs(10, 109).addBox(-16.6F, -19.7F, -54.1F, 3.8F, 4.5F, 0.7F, NWEDU)
            .texOffs(238, 148).addBox(-13.2F, -10.6F, -58.8F, 3.2F, 2.2F, 0.6F, NWEDU)
            .texOffs(69, 133).addBox(9.1F, -47.9F, -28.5F, 1.8F, 1.3F, 2.1F, CubeDeformation.NONE)
            .texOffs(77, 133).addBox(4.1F, -47.9F, -28.5F, 1.8F, 1.3F, 2.1F, CubeDeformation.NONE)
            .texOffs(85, 133).addBox(-0.9F, -47.9F, -28.5F, 1.8F, 1.3F, 2.1F, CubeDeformation.NONE)
            .texOffs(93, 133).addBox(-5.9F, -47.9F, -28.5F, 1.8F, 1.3F, 2.1F, CubeDeformation.NONE)
            .texOffs(101, 136).addBox(-10.9F, -47.9F, -28.5F, 1.8F, 1.3F, 2.1F, CubeDeformation.NONE)
            .texOffs(144, 146).addBox(5.4F, -34.3F, -27.05F, 5.2F, 2.4F, 0.4F, SWE)
            .texOffs(48, 133).addBox(-2.3F, -33.9F, -27.4F, 4.6F, 2.9F, 0.5F, NSWED)
            .texOffs(196, 146).addBox(8.0F, -52.3F, -5.0F, 4.0F, 2.4F, 0.45F, SWEDU)
            .texOffs(205, 146).addBox(-12.0F, -52.3F, -5.0F, 4.0F, 2.4F, 0.45F, SWEDU)
            .texOffs(189, 136).addBox(13.72F, -16.4F, 58.5F, 1.56F, 3.4F, 0.5F, SWEDU)
            .texOffs(194, 136).addBox(11.92F, -16.4F, 58.5F, 1.56F, 3.4F, 0.5F, SWEDU)
            .texOffs(199, 136).addBox(-13.48F, -16.4F, 58.5F, 1.56F, 3.4F, 0.5F, SWEDU)
            .texOffs(204, 136).addBox(-15.28F, -16.4F, 58.5F, 1.56F, 3.4F, 0.5F, SWEDU), PartPose.offset(0.0F, 24.0F, 0.0F));
        lights.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(452, 94).addBox(8.12F, 16.4F, -50.8F, 3.76F, 5.2F, 2.2F, NWEDU)
            .texOffs(465, 94).addBox(4.12F, 16.4F, -50.8F, 3.76F, 5.2F, 2.2F, NWEDU)
            .texOffs(478, 94).addBox(0.12F, 16.4F, -50.8F, 3.76F, 5.2F, 2.2F, NWEDU)
            .texOffs(491, 94).addBox(-3.88F, 16.4F, -50.8F, 3.76F, 5.2F, 2.2F, NWEDU)
            .texOffs(0, 95).addBox(-7.88F, 16.4F, -50.8F, 3.76F, 5.2F, 2.2F, NWEDU)
            .texOffs(13, 95).addBox(-11.88F, 16.4F, -50.8F, 3.76F, 5.2F, 2.2F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        PartDefinition lights_detail = lights.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(54, 149).addBox(18.42F, -18.4F, 4.2F, 0.4F, 0.8F, 1.4F, NSEDU)
            .texOffs(58, 149).addBox(18.42F, -18.4F, 12.2F, 0.4F, 0.8F, 1.4F, NSEDU)
            .texOffs(62, 149).addBox(18.42F, -18.4F, 20.2F, 0.4F, 0.8F, 1.4F, NSEDU)
            .texOffs(66, 149).addBox(18.42F, -18.4F, 28.2F, 0.4F, 0.8F, 1.4F, NSEDU)
            .texOffs(70, 149).addBox(18.42F, -18.4F, 36.2F, 0.4F, 0.8F, 1.4F, NSEDU)
            .texOffs(74, 149).addBox(18.42F, -18.4F, 44.2F, 0.4F, 0.8F, 1.4F, NSEDU)
            .texOffs(78, 149).addBox(18.42F, -18.4F, 52.2F, 0.4F, 0.8F, 1.4F, NSEDU)
            .texOffs(82, 149).addBox(-18.82F, -18.4F, 4.2F, 0.4F, 0.8F, 1.4F, NSWDU)
            .texOffs(86, 149).addBox(-18.82F, -18.4F, 12.2F, 0.4F, 0.8F, 1.4F, NSWDU)
            .texOffs(90, 149).addBox(-18.82F, -18.4F, 20.2F, 0.4F, 0.8F, 1.4F, NSWDU)
            .texOffs(94, 149).addBox(-18.82F, -18.4F, 28.2F, 0.4F, 0.8F, 1.4F, NSWDU)
            .texOffs(98, 149).addBox(-18.82F, -18.4F, 36.2F, 0.4F, 0.8F, 1.4F, NSWDU)
            .texOffs(102, 149).addBox(-18.82F, -18.4F, 44.2F, 0.4F, 0.8F, 1.4F, NSWDU)
            .texOffs(106, 149).addBox(-18.82F, -18.4F, 52.2F, 0.4F, 0.8F, 1.4F, NSWDU), PartPose.ZERO);
        lights_detail.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(504, 159).addBox(-47.4F, -20.6F, -18.3F, 3.0F, 1.2F, 0.65F, CubeDeformation.NONE)
            .texOffs(231, 161).addBox(-47.4F, -20.6F, 17.7F, 3.0F, 1.2F, 0.65F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
    }

    private static void signalL(PartDefinition root) {
        root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(26, 133).addBox(12.67F, -14.93F, -54.18F, 4.06F, 2.46F, 0.91F, CubeDeformation.NONE)
            .texOffs(102, 124).addBox(15.39F, -16.53F, 58.37F, 1.82F, 3.66F, 0.76F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void signalR(PartDefinition root) {
        root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(37, 133).addBox(-16.73F, -14.93F, -54.18F, 4.06F, 2.46F, 0.91F, CubeDeformation.NONE)
            .texOffs(108, 124).addBox(-17.21F, -16.53F, 58.37F, 1.82F, 3.66F, 0.76F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void wheelFl(PartDefinition root) {
        PartDefinition wheel_fl = root.addOrReplaceChild("wheel_fl", CubeListBuilder.create()
            .texOffs(424, 161).addBox(1.8172F, -1.6955F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(424, 161).addBox(1.8172F, -0.8499F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(424, 161).addBox(1.8172F, 0.3459F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(424, 161).addBox(1.8172F, 1.1915F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(424, 161).addBox(1.8172F, 1.1915F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(424, 161).addBox(1.8172F, 0.3459F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(424, 161).addBox(1.8172F, -0.8499F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(424, 161).addBox(1.8172F, -1.6955F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offset(14.5F, 17.0F, -38.0F));
        wheel_fl.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(505, 102).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_fl.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(505, 102).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_fl.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(505, 102).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(505, 102).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_fl.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(505, 102).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_fl.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(505, 102).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_fl.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(505, 102).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_fl.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(505, 102).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(505, 102).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_fl.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(505, 102).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_fl.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(505, 102).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_fl.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(505, 102).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_fl.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(505, 102).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(505, 102).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_fl.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(505, 102).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_fl.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(505, 102).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_fl.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(505, 102).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_fl.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(505, 102).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(505, 102).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_fl.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(505, 102).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_fl.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(60, 20).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(2.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(0, 34).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-2.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(10, 149).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(10, 149).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(10, 149).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(10, 149).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(10, 149).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(10, 149).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(10, 149).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(10, 149).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(10, 149).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(10, 149).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(10, 149).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(10, 149).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(10, 149).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(10, 149).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(10, 149).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(10, 149).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(132, 70).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(1.8672F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(208, 78).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(0.7672F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(15, 149).addBox(-38.868F, -7.868F, -16.6472F, 1.736F, 1.736F, 0.48F, NWEDU), PartPose.offsetAndRotation(-14.5F, 7.0F, 38.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(508, 148).addBox(-0.38F, -0.6076F, -0.6076F, 0.4F, 1.2152F, 1.2152F, NEDU), PartPose.offsetAndRotation(2.1472F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelFr(PartDefinition root) {
        PartDefinition wheel_fr = root.addOrReplaceChild("wheel_fr", CubeListBuilder.create(), PartPose.offset(-14.5F, 17.0F, -38.0F));
        wheel_fr.addOrReplaceChild("r394", CubeListBuilder.create()
            .texOffs(505, 102).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_fr.addOrReplaceChild("r395", CubeListBuilder.create()
            .texOffs(505, 102).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_fr.addOrReplaceChild("r396", CubeListBuilder.create()
            .texOffs(505, 102).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r397", CubeListBuilder.create()
            .texOffs(505, 102).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_fr.addOrReplaceChild("r398", CubeListBuilder.create()
            .texOffs(505, 102).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_fr.addOrReplaceChild("r399", CubeListBuilder.create()
            .texOffs(505, 102).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_fr.addOrReplaceChild("r400", CubeListBuilder.create()
            .texOffs(505, 102).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_fr.addOrReplaceChild("r401", CubeListBuilder.create()
            .texOffs(505, 102).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r402", CubeListBuilder.create()
            .texOffs(505, 102).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_fr.addOrReplaceChild("r403", CubeListBuilder.create()
            .texOffs(505, 102).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_fr.addOrReplaceChild("r404", CubeListBuilder.create()
            .texOffs(505, 102).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_fr.addOrReplaceChild("r405", CubeListBuilder.create()
            .texOffs(505, 102).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_fr.addOrReplaceChild("r406", CubeListBuilder.create()
            .texOffs(505, 102).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r407", CubeListBuilder.create()
            .texOffs(505, 102).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_fr.addOrReplaceChild("r408", CubeListBuilder.create()
            .texOffs(505, 102).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_fr.addOrReplaceChild("r409", CubeListBuilder.create()
            .texOffs(505, 102).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_fr.addOrReplaceChild("r410", CubeListBuilder.create()
            .texOffs(505, 102).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_fr.addOrReplaceChild("r411", CubeListBuilder.create()
            .texOffs(505, 102).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r412", CubeListBuilder.create()
            .texOffs(505, 102).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_fr.addOrReplaceChild("r413", CubeListBuilder.create()
            .texOffs(505, 102).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_fr.addOrReplaceChild("r414", CubeListBuilder.create()
            .texOffs(60, 20).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-2.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r415", CubeListBuilder.create()
            .texOffs(0, 34).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(2.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r416", CubeListBuilder.create()
            .texOffs(10, 149).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r417", CubeListBuilder.create()
            .texOffs(10, 149).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r418", CubeListBuilder.create()
            .texOffs(10, 149).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r419", CubeListBuilder.create()
            .texOffs(10, 149).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r420", CubeListBuilder.create()
            .texOffs(10, 149).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r421", CubeListBuilder.create()
            .texOffs(10, 149).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r422", CubeListBuilder.create()
            .texOffs(10, 149).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r423", CubeListBuilder.create()
            .texOffs(10, 149).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r424", CubeListBuilder.create()
            .texOffs(10, 149).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r425", CubeListBuilder.create()
            .texOffs(10, 149).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r426", CubeListBuilder.create()
            .texOffs(10, 149).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r427", CubeListBuilder.create()
            .texOffs(10, 149).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r428", CubeListBuilder.create()
            .texOffs(10, 149).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r429", CubeListBuilder.create()
            .texOffs(10, 149).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r430", CubeListBuilder.create()
            .texOffs(10, 149).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r431", CubeListBuilder.create()
            .texOffs(10, 149).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r432", CubeListBuilder.create()
            .texOffs(132, 70).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8672F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r433", CubeListBuilder.create()
            .texOffs(208, 78).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(-0.7672F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r434", CubeListBuilder.create()
            .texOffs(15, 149).addBox(-0.868F, -0.868F, -2.1472F, 1.736F, 1.736F, 0.48F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r435", CubeListBuilder.create()
            .texOffs(508, 148).addBox(-0.38F, -0.6076F, -0.6076F, 0.4F, 1.2152F, 1.2152F, NEDU), PartPose.offsetAndRotation(-2.1472F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r436", CubeListBuilder.create()
            .texOffs(424, 161).addBox(1.8172F, -1.6955F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(424, 161).addBox(1.8172F, -0.8499F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(424, 161).addBox(1.8172F, 0.3459F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(424, 161).addBox(1.8172F, 1.1915F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(424, 161).addBox(1.8172F, 1.1915F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(424, 161).addBox(1.8172F, 0.3459F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(424, 161).addBox(1.8172F, -0.8499F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(424, 161).addBox(1.8172F, -1.6955F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
    }

    private static void wheelRl(PartDefinition root) {
        PartDefinition wheel_rl = root.addOrReplaceChild("wheel_rl", CubeListBuilder.create()
            .texOffs(434, 161).addBox(2.25F, -1.6955F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(434, 161).addBox(2.25F, -0.8499F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(434, 161).addBox(2.25F, 0.3459F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(434, 161).addBox(2.25F, 1.1915F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(434, 161).addBox(2.25F, 1.1915F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(434, 161).addBox(2.25F, 0.3459F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(434, 161).addBox(2.25F, -0.8499F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(434, 161).addBox(2.25F, -1.6955F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offset(13.5F, 17.0F, 26.0F));
        wheel_rl.addOrReplaceChild("r437", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r438", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r439", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r440", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r441", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r442", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r443", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r444", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r445", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r446", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r447", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r448", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r449", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r450", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r451", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r452", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r453", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r454", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r455", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r456", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r457", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r458", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r459", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r460", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r461", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r462", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r463", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r464", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r465", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r466", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r467", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r468", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r469", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r470", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r471", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r472", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r473", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r474", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r475", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r476", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r477", CubeListBuilder.create()
            .texOffs(28, 34).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-0.27F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r478", CubeListBuilder.create()
            .texOffs(28, 34).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(0.27F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r479", CubeListBuilder.create()
            .texOffs(28, 34).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(4.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r480", CubeListBuilder.create()
            .texOffs(56, 34).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-4.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r481", CubeListBuilder.create()
            .texOffs(179, 136).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r482", CubeListBuilder.create()
            .texOffs(179, 136).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r483", CubeListBuilder.create()
            .texOffs(179, 136).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r484", CubeListBuilder.create()
            .texOffs(179, 136).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r485", CubeListBuilder.create()
            .texOffs(179, 136).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r486", CubeListBuilder.create()
            .texOffs(179, 136).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r487", CubeListBuilder.create()
            .texOffs(179, 136).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r488", CubeListBuilder.create()
            .texOffs(179, 136).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r489", CubeListBuilder.create()
            .texOffs(179, 136).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r490", CubeListBuilder.create()
            .texOffs(179, 136).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r491", CubeListBuilder.create()
            .texOffs(179, 136).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r492", CubeListBuilder.create()
            .texOffs(179, 136).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r493", CubeListBuilder.create()
            .texOffs(179, 136).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r494", CubeListBuilder.create()
            .texOffs(179, 136).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r495", CubeListBuilder.create()
            .texOffs(179, 136).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r496", CubeListBuilder.create()
            .texOffs(179, 136).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r497", CubeListBuilder.create()
            .texOffs(150, 70).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(2.3F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r498", CubeListBuilder.create()
            .texOffs(361, 78).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(1.2F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r499", CubeListBuilder.create()
            .texOffs(35, 149).addBox(25.132F, -7.868F, -16.08F, 1.736F, 1.736F, 0.48F, NWEDU), PartPose.offsetAndRotation(-13.5F, 7.0F, -26.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r500", CubeListBuilder.create()
            .texOffs(50, 149).addBox(-0.38F, -0.6076F, -0.6076F, 0.4F, 1.2152F, 1.2152F, NEDU), PartPose.offsetAndRotation(2.58F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelRr(PartDefinition root) {
        PartDefinition wheel_rr = root.addOrReplaceChild("wheel_rr", CubeListBuilder.create(), PartPose.offset(-13.5F, 17.0F, 26.0F));
        wheel_rr.addOrReplaceChild("r501", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r502", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r503", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r504", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r505", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r506", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r507", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r508", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r509", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r510", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r511", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r512", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r513", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r514", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r515", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r516", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r517", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r518", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r519", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r520", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r521", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r522", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r523", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r524", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r525", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r526", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r527", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r528", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r529", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r530", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r531", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r532", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r533", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r534", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r535", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r536", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r537", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r538", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r539", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r540", CubeListBuilder.create()
            .texOffs(460, 119).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r541", CubeListBuilder.create()
            .texOffs(28, 34).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(0.27F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r542", CubeListBuilder.create()
            .texOffs(28, 34).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-0.27F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r543", CubeListBuilder.create()
            .texOffs(28, 34).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-4.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r544", CubeListBuilder.create()
            .texOffs(56, 34).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(4.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r545", CubeListBuilder.create()
            .texOffs(179, 136).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r546", CubeListBuilder.create()
            .texOffs(179, 136).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r547", CubeListBuilder.create()
            .texOffs(179, 136).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r548", CubeListBuilder.create()
            .texOffs(179, 136).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r549", CubeListBuilder.create()
            .texOffs(179, 136).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r550", CubeListBuilder.create()
            .texOffs(179, 136).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r551", CubeListBuilder.create()
            .texOffs(179, 136).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r552", CubeListBuilder.create()
            .texOffs(179, 136).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r553", CubeListBuilder.create()
            .texOffs(179, 136).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r554", CubeListBuilder.create()
            .texOffs(179, 136).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r555", CubeListBuilder.create()
            .texOffs(179, 136).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r556", CubeListBuilder.create()
            .texOffs(179, 136).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r557", CubeListBuilder.create()
            .texOffs(179, 136).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r558", CubeListBuilder.create()
            .texOffs(179, 136).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r559", CubeListBuilder.create()
            .texOffs(179, 136).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r560", CubeListBuilder.create()
            .texOffs(179, 136).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r561", CubeListBuilder.create()
            .texOffs(150, 70).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(-2.3F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r562", CubeListBuilder.create()
            .texOffs(361, 78).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(-1.2F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r563", CubeListBuilder.create()
            .texOffs(35, 149).addBox(-0.868F, -0.868F, -2.58F, 1.736F, 1.736F, 0.48F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r564", CubeListBuilder.create()
            .texOffs(50, 149).addBox(-0.38F, -0.6076F, -0.6076F, 0.4F, 1.2152F, 1.2152F, NEDU), PartPose.offsetAndRotation(-2.58F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r565", CubeListBuilder.create()
            .texOffs(434, 161).addBox(2.25F, -1.6955F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(434, 161).addBox(2.25F, -0.8499F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(434, 161).addBox(2.25F, 0.3459F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(434, 161).addBox(2.25F, 1.1915F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(434, 161).addBox(2.25F, 1.1915F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(434, 161).addBox(2.25F, 0.3459F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(434, 161).addBox(2.25F, -0.8499F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(434, 161).addBox(2.25F, -1.6955F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
    }
}
