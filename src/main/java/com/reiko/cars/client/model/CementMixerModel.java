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
 * Cement Mixer: the same model as {@code blockbench/cement_mixer.bbmodel}. Both are written, with the texture
 * {@code textures/entity/car/cement_mixer.png}, by {@code tools/models/build.py cement_mixer}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link CarModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class CementMixerModel {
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
    private static final Set<Direction> SDU = EnumSet.of(Direction.SOUTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SE = EnumSet.of(Direction.SOUTH, Direction.EAST);
    private static final Set<Direction> SED = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> SEDU = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SEU = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.UP);
    private static final Set<Direction> SU = EnumSet.of(Direction.SOUTH, Direction.UP);
    private static final Set<Direction> SW = EnumSet.of(Direction.SOUTH, Direction.WEST);
    private static final Set<Direction> SWD = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN);
    private static final Set<Direction> SWE = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> SWED = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> SWEDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.UP);
    private static final Set<Direction> WEDU = EnumSet.of(Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);

    private CementMixerModel() {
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
        wheelRl2(root);
        wheelRr2(root);
        drumMount(root);
        drumMount2(root);
        return LayerDefinition.create(mesh, 512, 256);
    }

    private static void body(PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(265, 145).addBox(-15.4F, -12.8F, -53.6F, 30.8F, 2.4F, 0.0F, N)
            .texOffs(369, 85).addBox(-15.4F, -18.4F, -53.6F, 30.8F, 5.6F, 0.0F, N)
            .texOffs(428, 159).addBox(-15.4F, -20.2F, -53.6F, 30.8F, 1.8F, 0.0F, N)
            .texOffs(431, 85).addBox(-12.2F, -26.4F, -53.6F, 24.4F, 5.3F, 0.0F, N)
            .texOffs(300, 159).addBox(-16.0F, -15.4F, -31.4F, 32.0F, 2.0F, 0.0F, N)
            .texOffs(277, 52).addBox(-16.0F, -24.0F, -31.4F, 32.0F, 8.6F, 0.0F, N)
            .texOffs(0, 78).addBox(-16.0F, -30.8F, -31.4F, 32.0F, 6.8F, 0.0F, N), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(152, 154).addBox(-1.5145F, -1.2354F, 0.0F, 3.0291F, 2.4708F, 0.0F, N), PartPose.offsetAndRotation(-16.0F, -11.3F, -52.5F, -0.0582F, 0.8591F, -0.3217F));
        body.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(159, 154).addBox(-1.5145F, -1.2354F, 0.0F, 3.0291F, 2.4708F, 0.0F, N), PartPose.offsetAndRotation(16.0F, -11.3F, -52.5F, -0.0582F, -0.8591F, 0.3217F));
        body.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(473, 148).addBox(-3.7F, -1.4213F, 0.0F, 8.0F, 2.8425F, 0.0F, N), PartPose.offsetAndRotation(-16.3F, -15.9F, -52.5F, -0.8851F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(489, 148).addBox(-3.7F, -1.4213F, 0.0F, 8.0F, 2.8425F, 0.0F, N), PartPose.offsetAndRotation(16.3F, -15.9F, -52.5F, 0.8851F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(466, 151).addBox(-1.7625F, -1.1688F, 0.0F, 3.525F, 2.3376F, 0.0F, N), PartPose.offsetAndRotation(-15.55F, -20.2F, -52.5F, 0.0594F, 0.7127F, 0.7854F));
        body.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(474, 151).addBox(-1.7625F, -1.1688F, 0.0F, 3.525F, 2.3376F, 0.0F, N), PartPose.offsetAndRotation(15.55F, -20.2F, -52.5F, 0.0594F, -0.7127F, -0.7854F));
        body.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(461, 141).addBox(-1.9215F, -1.4923F, 0.0F, 3.3188F, 3.1233F, 0.0F, N), PartPose.offsetAndRotation(-13.575F, -21.55F, -52.5F, -0.8196F, 0.0389F, -0.3158F));
        body.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(468, 141).addBox(-1.3972F, -1.4923F, 0.0F, 3.3188F, 3.1233F, 0.0F, N), PartPose.offsetAndRotation(13.575F, -21.55F, -52.5F, -0.8196F, -0.0389F, 0.3158F));
        body.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(128, 151).addBox(-3.3472F, -1.1374F, 0.0F, 6.2985F, 2.2634F, 0.0F, N), PartPose.offsetAndRotation(-12.0F, -24.45F, -52.5F, -1.3495F, -0.0023F, -1.4294F));
        body.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(141, 151).addBox(-2.9512F, -1.1374F, 0.0F, 6.2985F, 2.2634F, 0.0F, N), PartPose.offsetAndRotation(12.0F, -24.45F, -52.5F, -1.3495F, 0.0023F, 1.4294F));
        body.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(166, 154).addBox(-1.6167F, -1.187F, 0.0F, 3.2333F, 2.3739F, 0.0F, N), PartPose.offsetAndRotation(-10.75F, -27.9F, -52.5F, -1.1856F, 0.0F, -0.838F));
        body.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(173, 154).addBox(-1.6167F, -1.187F, 0.0F, 3.2333F, 2.3739F, 0.0F, N), PartPose.offsetAndRotation(10.75F, -27.9F, -52.5F, -1.1856F, 0.0F, 0.838F));
        body.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(344, 148).addBox(-5.0521F, -1.21F, 0.0F, 10.0245F, 2.4243F, 0.0F, N), PartPose.offsetAndRotation(-4.925F, -29.25F, -52.5F, -1.1411F, 0.0004F, -0.0708F));
        body.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(365, 148).addBox(-4.9723F, -1.21F, 0.0F, 10.0245F, 2.4243F, 0.0F, N), PartPose.offsetAndRotation(4.925F, -29.25F, -52.5F, -1.1411F, -0.0004F, 0.0708F));
        body.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(430, 151).addBox(-2.2383F, -1.2369F, 0.0F, 4.4766F, 2.4739F, 0.0F, N), PartPose.offsetAndRotation(-17.3F, -10.9F, -49.2F, 0.0F, 1.3855F, -0.245F));
        body.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(439, 151).addBox(-2.2383F, -1.2369F, 0.0F, 4.4766F, 2.4739F, 0.0F, N), PartPose.offsetAndRotation(17.3F, -10.9F, -49.2F, 0.0F, -1.3855F, 0.245F));
        body.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(296, 119).addBox(-4.45F, -2.2361F, 0.0F, 9.4F, 4.4721F, 0.0F, N), PartPose.offsetAndRotation(-17.6F, -16.45F, -49.2F, -1.3909F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(315, 123).addBox(-4.45F, -2.2361F, 0.0F, 9.4F, 4.4721F, 0.0F, N), PartPose.offsetAndRotation(17.6F, -16.45F, -49.2F, 1.3909F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(380, 151).addBox(-2.4188F, -1.1669F, 0.0F, 4.8377F, 2.3339F, 0.0F, N), PartPose.offsetAndRotation(-16.85F, -21.7F, -49.2F, 0.2745F, 1.2541F, 0.9828F));
        body.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(390, 151).addBox(-2.4188F, -1.1669F, 0.0F, 4.8377F, 2.3339F, 0.0F, N), PartPose.offsetAndRotation(16.85F, -21.7F, -49.2F, 0.2745F, -1.2541F, -0.9828F));
        body.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(369, 141).addBox(-2.5006F, -2.0842F, 0.0F, 4.9506F, 3.8816F, 0.0F, N), PartPose.offsetAndRotation(-14.35F, -23.05F, -49.2F, -0.338F, 1.2687F, 0.9663F));
        body.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(379, 141).addBox(-2.4499F, -2.0842F, 0.0F, 4.9506F, 3.8816F, 0.0F, N), PartPose.offsetAndRotation(14.35F, -23.05F, -49.2F, -0.338F, -1.2687F, -0.9663F));
        body.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(226, 124).addBox(-2.7212F, -2.3693F, 0.0F, 5.5338F, 4.4057F, 0.0F, N), PartPose.offsetAndRotation(-12.25F, -25.575F, -49.2F, 1.2744F, 1.305F, 1.4513F));
        body.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(238, 124).addBox(-2.8125F, -2.3693F, 0.0F, 5.5338F, 4.4057F, 0.0F, N), PartPose.offsetAndRotation(12.25F, -25.575F, -49.2F, 1.2744F, -1.305F, -1.4513F));
        body.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(400, 151).addBox(-2.2886F, -1.3434F, 0.0F, 4.5772F, 2.6868F, 0.0F, N), PartPose.offsetAndRotation(-11.0F, -28.65F, -49.2F, 0.4545F, 1.449F, 1.1903F));
        body.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(410, 151).addBox(-2.2886F, -1.3434F, 0.0F, 4.5772F, 2.6868F, 0.0F, N), PartPose.offsetAndRotation(11.0F, -28.65F, -49.2F, 0.4545F, -1.449F, -1.1903F));
        body.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(234, 119).addBox(-5.1448F, -2.2145F, 0.0F, 10.224F, 4.4297F, 0.0F, N), PartPose.offsetAndRotation(-5.05F, -30.0F, -49.2F, -1.4564F, 0.0001F, -0.0692F));
        body.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(255, 119).addBox(-5.0792F, -2.2145F, 0.0F, 10.224F, 4.4297F, 0.0F, N), PartPose.offsetAndRotation(5.05F, -30.0F, -49.2F, -1.4564F, -0.0001F, 0.0692F));
        body.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(0, 149).addBox(-3.95F, -1.2369F, 0.0F, 7.9F, 2.4739F, 0.0F, N), PartPose.offsetAndRotation(-17.7F, -10.8F, -43.05F, 0.245F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(16, 149).addBox(-3.95F, -1.2369F, 0.0F, 7.9F, 2.4739F, 0.0F, N), PartPose.offsetAndRotation(17.7F, -10.8F, -43.05F, 0.245F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(100, 70).addBox(-4.775F, -3.95F, 0.0F, 9.7F, 7.9F, 0.0F, N), PartPose.offsetAndRotation(-18.0F, -16.775F, -43.05F, -1.5708F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(120, 70).addBox(-4.775F, -3.95F, 0.0F, 9.7F, 7.9F, 0.0F, N), PartPose.offsetAndRotation(18.0F, -16.775F, -43.05F, 1.5708F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(32, 149).addBox(-3.987F, -1.171F, 0.0F, 7.974F, 2.3421F, 0.0F, N), PartPose.offsetAndRotation(-17.25F, -22.45F, -43.05F, 0.8757F, 1.5328F, 1.5708F));
        body.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(48, 151).addBox(-3.987F, -1.171F, 0.0F, 7.974F, 2.3421F, 0.0F, N), PartPose.offsetAndRotation(17.25F, -22.45F, -43.05F, 0.8757F, -1.5328F, -1.5708F));
        body.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(405, 137).addBox(-4.0023F, -1.8789F, 0.0F, 8.0101F, 3.9034F, 0.0F, N), PartPose.offsetAndRotation(-14.675F, -23.8F, -43.05F, -0.5901F, 1.521F, 0.7383F));
        body.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(422, 137).addBox(-4.0078F, -1.8789F, 0.0F, 8.0101F, 3.9034F, 0.0F, N), PartPose.offsetAndRotation(14.675F, -23.8F, -43.05F, -0.5901F, -1.521F, -0.7383F));
        body.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(144, 124).addBox(-4.1474F, -2.035F, 0.0F, 8.2737F, 4.2908F, 0.0F, N), PartPose.offsetAndRotation(-12.5F, -26.2625F, -43.05F, 1.0575F, 1.4714F, 1.2318F));
        body.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(161, 124).addBox(-4.1263F, -2.035F, 0.0F, 8.2737F, 4.2908F, 0.0F, N), PartPose.offsetAndRotation(12.5F, -26.2625F, -43.05F, 1.0575F, -1.4714F, -1.2318F));
        body.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(405, 148).addBox(-4.031F, -1.344F, 0.0F, 8.0621F, 2.688F, 0.0F, N), PartPose.offsetAndRotation(-11.25F, -29.275F, -43.05F, 0.4554F, 1.4689F, 1.1903F));
        body.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(422, 148).addBox(-4.031F, -1.344F, 0.0F, 8.0621F, 2.688F, 0.0F, N), PartPose.offsetAndRotation(11.25F, -29.275F, -43.05F, 0.4554F, -1.4689F, -1.1903F));
        body.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(154, 62).addBox(-5.3115F, -3.9682F, 0.0F, 10.5233F, 7.9373F, 0.0F, N), PartPose.offsetAndRotation(-5.175F, -30.625F, -43.05F, -1.4751F, 0.0001F, -0.0675F));
        body.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(176, 62).addBox(-5.2118F, -3.9682F, 0.0F, 10.5233F, 7.9373F, 0.0F, N), PartPose.offsetAndRotation(5.175F, -30.625F, -43.05F, -1.4751F, -0.0001F, 0.0675F));
        body.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(140, 70).addBox(-4.925F, -3.95F, 0.0F, 10.0F, 7.9F, 0.0F, N), PartPose.offsetAndRotation(-18.0F, -16.925F, -35.15F, -1.5708F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(160, 70).addBox(-4.925F, -3.95F, 0.0F, 10.0F, 7.9F, 0.0F, N), PartPose.offsetAndRotation(18.0F, -16.925F, -35.15F, 1.5708F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(96, 151).addBox(-3.987F, -1.171F, 0.0F, 7.974F, 2.3421F, 0.0F, N), PartPose.offsetAndRotation(-17.25F, -22.75F, -35.15F, 0.8757F, 1.5328F, 1.5708F));
        body.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(112, 151).addBox(-3.987F, -1.171F, 0.0F, 7.974F, 2.3421F, 0.0F, N), PartPose.offsetAndRotation(17.25F, -22.75F, -35.15F, 0.8757F, -1.5328F, -1.5708F));
        body.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(0, 138).addBox(-3.9966F, -1.7338F, 0.0F, 7.9987F, 3.6123F, 0.0F, N), PartPose.offsetAndRotation(-14.825F, -24.1F, -35.15F, -0.572F, 1.5213F, 0.7358F));
        body.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(16, 138).addBox(-4.0021F, -1.7338F, 0.0F, 7.9987F, 3.6123F, 0.0F, N), PartPose.offsetAndRotation(14.825F, -24.1F, -35.15F, -0.572F, -1.5213F, -0.7358F));
        body.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(178, 124).addBox(-4.1687F, -2.256F, 0.0F, 8.3162F, 4.7334F, 0.0F, N), PartPose.offsetAndRotation(-12.8F, -26.7875F, -35.15F, 1.0708F, 1.4711F, 1.228F));
        body.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(195, 124).addBox(-4.1476F, -2.256F, 0.0F, 8.3162F, 4.7334F, 0.0F, N), PartPose.offsetAndRotation(12.8F, -26.7875F, -35.15F, 1.0708F, -1.4711F, -1.228F));
        body.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(439, 148).addBox(-4.031F, -1.344F, 0.0F, 8.0621F, 2.688F, 0.0F, N), PartPose.offsetAndRotation(-11.55F, -30.025F, -35.15F, 0.4554F, 1.4689F, 1.1903F));
        body.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(456, 148).addBox(-4.031F, -1.344F, 0.0F, 8.0621F, 2.688F, 0.0F, N), PartPose.offsetAndRotation(11.55F, -30.025F, -35.15F, 0.4554F, -1.4689F, -1.1903F));
        body.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(198, 62).addBox(-5.4619F, -3.9681F, 0.0F, 10.8227F, 7.9372F, 0.0F, N), PartPose.offsetAndRotation(-5.325F, -31.375F, -35.15F, -1.4751F, 0.0001F, -0.0656F));
        body.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(220, 62).addBox(-5.3607F, -3.9681F, 0.0F, 10.8227F, 7.9372F, 0.0F, N), PartPose.offsetAndRotation(5.325F, -31.375F, -35.15F, -1.4751F, -0.0001F, 0.0656F));
        body.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(154, 151).addBox(-3.0419F, -1.1265F, 0.0F, 6.0839F, 2.2531F, 0.0F, N), PartPose.offsetAndRotation(17.05F, -9.9F, -28.3F, -2.9242F, -1.3339F, 3.1416F));
        body.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(270, 103).addBox(-6.85F, -2.9833F, 0.0F, 11.2F, 5.9666F, 0.0F, N), PartPose.offsetAndRotation(17.3F, -15.35F, -28.3F, -1.8076F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(493, 161).addBox(-4.2802F, -0.9897F, 0.0F, 8.5605F, 1.9794F, 0.0F, N), PartPose.offsetAndRotation(16.6F, -20.5F, -28.3F, -2.6884F, -0.8406F, 1.8438F));
        body.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(167, 151).addBox(-3.0419F, -1.1265F, 0.0F, 6.0839F, 2.2531F, 0.0F, N), PartPose.offsetAndRotation(-17.05F, -9.9F, -28.3F, -2.9242F, 1.3339F, -3.1416F));
        body.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(293, 103).addBox(-6.85F, -2.9833F, 0.0F, 11.2F, 5.9666F, 0.0F, N), PartPose.offsetAndRotation(-17.3F, -15.35F, -28.3F, 1.8076F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(462, 163).addBox(-4.2802F, -0.9897F, 0.0F, 8.5605F, 1.9794F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -20.5F, -28.3F, -2.6884F, 0.8406F, -1.8438F));
        body.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(248, 148).addBox(-5.8F, -1.044F, 0.0F, 11.6F, 2.0881F, 0.0F, N), PartPose.offsetAndRotation(-15.7F, -14.4F, -25.6F, 0.2915F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(272, 148).addBox(-5.8F, -1.044F, 0.0F, 11.6F, 2.0881F, 0.0F, N), PartPose.offsetAndRotation(15.7F, -14.4F, -25.6F, 0.2915F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(382, 52).addBox(-5.8F, -4.3F, 0.0F, 11.6F, 8.6F, 0.0F, N), PartPose.offsetAndRotation(-16.0F, -19.7F, -25.6F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(79, 53).addBox(-5.8F, -4.3F, 0.0F, 11.6F, 8.6F, 0.0F, N), PartPose.offsetAndRotation(16.0F, -19.7F, -25.6F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(488, 73).addBox(-5.8F, -3.4004F, 0.0F, 11.6F, 6.8007F, 0.0F, N), PartPose.offsetAndRotation(-15.95F, -27.4F, -25.6F, -0.0147F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(487, 80).addBox(-5.8F, -3.4004F, 0.0F, 11.6F, 6.8007F, 0.0F, N), PartPose.offsetAndRotation(15.95F, -27.4F, -25.6F, -0.0147F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(296, 148).addBox(-5.8F, -1.044F, 0.0F, 11.6F, 2.0881F, 0.0F, N), PartPose.offsetAndRotation(-15.7F, -14.4F, -14.0F, 0.2915F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(320, 148).addBox(-5.8F, -1.044F, 0.0F, 11.6F, 2.0881F, 0.0F, N), PartPose.offsetAndRotation(15.7F, -14.4F, -14.0F, 0.2915F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(103, 53).addBox(-5.8F, -4.3F, 0.0F, 11.6F, 8.6F, 0.0F, N), PartPose.offsetAndRotation(-16.0F, -19.7F, -14.0F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(127, 53).addBox(-5.8F, -4.3F, 0.0F, 11.6F, 8.6F, 0.0F, N), PartPose.offsetAndRotation(16.0F, -19.7F, -14.0F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(27, 85).addBox(-5.8F, -3.4004F, 0.0F, 11.6F, 6.8007F, 0.0F, N), PartPose.offsetAndRotation(-15.95F, -27.4F, -14.0F, -0.0147F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(51, 85).addBox(-5.8F, -3.4004F, 0.0F, 11.6F, 6.8007F, 0.0F, N), PartPose.offsetAndRotation(15.95F, -27.4F, -14.0F, -0.0147F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(390, 29).addBox(-5.9966F, -5.28F, 0.0F, 14.44F, 11.7F, 0.0F, N), PartPose.offsetAndRotation(15.2433F, -36.78F, -26.32F, 1.5708F, 0.0F, -1.6453F));
        body.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(419, 29).addBox(-8.4434F, -5.28F, 0.0F, 14.44F, 11.7F, 0.0F, N), PartPose.offsetAndRotation(-15.2433F, -36.78F, -26.32F, 1.5708F, 0.0F, 1.6453F));
        body.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(448, 29).addBox(-8.3632F, -4.88F, 0.0F, 14.3398F, 11.7F, 0.0F, N), PartPose.offsetAndRotation(15.2373F, -36.86F, -13.08F, -1.5708F, 0.0F, 1.4963F));
        body.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(278, 30).addBox(-5.9766F, -4.88F, 0.0F, 14.3398F, 11.7F, 0.0F, N), PartPose.offsetAndRotation(-15.2373F, -36.86F, -13.08F, -1.5708F, 0.0F, -1.4963F));
        body.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(56, 163).addBox(-6.8447F, -1.0F, 0.0F, 13.6894F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(14.6149F, -38.5F, -30.2F, 0.0F, 0.206F, 1.5708F));
        body.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(84, 163).addBox(-6.8447F, -1.0F, 0.0F, 13.6894F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-14.6149F, -38.5F, -30.2F, 0.0F, 0.206F, 1.5708F));
        body.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(168, 163).addBox(-6.6121F, -0.9925F, 0.0F, 13.2242F, 1.9851F, 0.0F, N), PartPose.offsetAndRotation(14.6075F, -38.6F, -8.6F, -3.1416F, -0.0605F, 1.5708F));
        body.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(195, 163).addBox(-6.6121F, -0.9925F, 0.0F, 13.2242F, 1.9851F, 0.0F, N), PartPose.offsetAndRotation(-14.6075F, -38.6F, -8.6F, -3.1416F, -0.0605F, 1.5708F));
        body.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(480, 163).addBox(-4.15F, -0.9724F, 0.0F, 8.3F, 1.9449F, 0.0F, N), PartPose.offsetAndRotation(-13.9F, -46.075F, -23.05F, -0.8036F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(0, 165).addBox(-4.15F, -0.9724F, 0.0F, 8.3F, 1.9449F, 0.0F, N), PartPose.offsetAndRotation(13.9F, -46.075F, -23.05F, -0.8036F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(439, 137).addBox(-4.15F, -1.5168F, 0.0F, 8.3F, 3.0336F, 0.0F, N), PartPose.offsetAndRotation(-11.7F, -46.975F, -23.05F, -1.4219F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(456, 137).addBox(-4.15F, -1.5168F, 0.0F, 8.3F, 3.0336F, 0.0F, N), PartPose.offsetAndRotation(11.7F, -46.975F, -23.05F, -1.7197F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(341, 52).addBox(-10.2F, -4.15F, 0.0F, 20.4F, 8.3F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -47.2F, -23.05F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(17, 165).addBox(-4.15F, -0.9724F, 0.0F, 8.3F, 1.9449F, 0.0F, N), PartPose.offsetAndRotation(-13.9F, -46.075F, -14.75F, -0.8036F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(34, 165).addBox(-4.15F, -0.9724F, 0.0F, 8.3F, 1.9449F, 0.0F, N), PartPose.offsetAndRotation(13.9F, -46.075F, -14.75F, -0.8036F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(473, 137).addBox(-4.15F, -1.5168F, 0.0F, 8.3F, 3.0336F, 0.0F, N), PartPose.offsetAndRotation(-11.7F, -46.975F, -14.75F, -1.4219F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(490, 137).addBox(-4.15F, -1.5168F, 0.0F, 8.3F, 3.0336F, 0.0F, N), PartPose.offsetAndRotation(11.7F, -46.975F, -14.75F, -1.7197F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(0, 53).addBox(-10.2F, -4.15F, 0.0F, 20.4F, 8.3F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -47.2F, -14.75F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(327, 145).addBox(-14.6F, -1.2806F, 0.0F, 29.2F, 2.5612F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -46.2F, -28.0F, -0.6747F, 0.0F, 0.0F));
        body.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(386, 145).addBox(-14.6F, -1.2806F, 0.0F, 29.2F, 2.5612F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -46.2F, -9.8F, 2.4669F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(355, 15).addBox(-15.6F, -6.6121F, 0.0F, 31.2F, 13.2242F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -38.6F, -8.6F, 3.0811F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-15.6F, -9.3F, 0.0F, 31.2F, 18.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -22.9F, -8.2F, 3.1416F, 0.0F, 3.1416F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(406, 167).addBox(-13.9F, -21.1F, -53.6F, 27.8F, 0.9F, 0.0F, N)
            .texOffs(364, 159).addBox(-15.9F, -32.0F, -31.4F, 31.8F, 1.2F, 0.0F, N)
            .texOffs(284, 167).addBox(-15.4F, -32.3F, -31.4F, 30.8F, 0.3F, 0.0F, N), PartPose.ZERO);
        body_detail.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(85, 165).addBox(-3.8617F, -0.9051F, 0.0F, 7.8336F, 1.2142F, 0.0F, N), PartPose.offsetAndRotation(15.65F, -21.5F, -28.3F, -2.806F, -0.8832F, 1.8216F));
        body_detail.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(101, 165).addBox(-3.9719F, -0.9051F, 0.0F, 7.8336F, 1.2142F, 0.0F, N), PartPose.offsetAndRotation(-15.65F, -21.5F, -28.3F, -2.806F, 0.8832F, -1.8216F));
        body_detail.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(274, 163).addBox(-5.8F, -0.65F, 0.0F, 11.6F, 1.3F, 0.0F, N), PartPose.offsetAndRotation(-15.65F, -31.4F, -25.6F, -0.3948F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(298, 163).addBox(-5.8F, -0.65F, 0.0F, 11.6F, 1.3F, 0.0F, N), PartPose.offsetAndRotation(15.65F, -31.4F, -25.6F, -0.3948F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(322, 163).addBox(-5.8F, -0.65F, 0.0F, 11.6F, 1.3F, 0.0F, N), PartPose.offsetAndRotation(-15.65F, -31.4F, -14.0F, -0.3948F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(346, 163).addBox(-5.8F, -0.65F, 0.0F, 11.6F, 1.3F, 0.0F, N), PartPose.offsetAndRotation(15.65F, -31.4F, -14.0F, -0.3948F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(377, 161).addBox(-6.8629F, -0.3F, -0.3F, 13.7259F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.9349F, -38.5F, -30.2F, -1.5708F, 0.2054F, 1.4963F));
        body_detail.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(406, 161).addBox(-6.863F, -0.3F, -0.3F, 13.7259F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.9349F, -38.5F, -30.2F, -1.5708F, 0.2054F, 1.6453F));
        body_detail.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(112, 163).addBox(-6.6305F, -0.3F, -0.3F, 13.2609F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.9275F, -38.6F, -8.6F, -1.5708F, -0.0604F, 1.4963F));
        body_detail.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(140, 163).addBox(-6.6304F, -0.3F, -0.3F, 13.2609F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.9275F, -38.6F, -8.6F, -1.5708F, -0.0604F, 1.6453F));
        body_detail.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(498, 165).addBox(-1.2406F, -0.3959F, 0.0F, 2.6311F, 1.1875F, 0.0F, N), PartPose.offsetAndRotation(14.1333F, -45.7833F, -27.7333F, 1.4577F, -0.6537F, -2.3054F));
        body_detail.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(164, 165).addBox(-2.6203F, -0.8253F, 0.0F, 5.0912F, 1.2379F, 0.0F, N), PartPose.offsetAndRotation(12.6667F, -46.3833F, -27.7333F, -0.834F, 0.3197F, 0.4266F));
        body_detail.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(504, 165).addBox(-1.3905F, -0.3959F, 0.0F, 2.6311F, 1.1875F, 0.0F, N), PartPose.offsetAndRotation(-14.1333F, -45.7833F, -27.7333F, 1.4577F, 0.6537F, 2.3054F));
        body_detail.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(175, 165).addBox(-2.4709F, -0.8253F, 0.0F, 5.0912F, 1.2379F, 0.0F, N), PartPose.offsetAndRotation(-12.6667F, -46.3833F, -27.7333F, -0.834F, -0.3197F, -0.4266F));
        body_detail.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(0, 167).addBox(-1.3904F, -0.3959F, 0.0F, 2.6311F, 1.1875F, 0.0F, N), PartPose.offsetAndRotation(14.1333F, -45.7833F, -10.0667F, -1.6839F, -0.6537F, 0.8362F));
        body_detail.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(186, 165).addBox(-2.471F, -0.8253F, 0.0F, 5.0912F, 1.2379F, 0.0F, N), PartPose.offsetAndRotation(12.6667F, -46.3833F, -10.0667F, 2.3076F, 0.3197F, -2.715F));
        body_detail.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(6, 167).addBox(-1.2407F, -0.3959F, 0.0F, 2.6311F, 1.1875F, 0.0F, N), PartPose.offsetAndRotation(-14.1333F, -45.7833F, -10.0667F, -1.6839F, 0.6537F, -0.8362F));
        body_detail.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(197, 165).addBox(-2.6202F, -0.8253F, 0.0F, 5.0912F, 1.2379F, 0.0F, N), PartPose.offsetAndRotation(-12.6667F, -46.3833F, -10.0667F, 2.3076F, -0.3197F, 2.715F));
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(321, 42).addBox(0.0F, -21.0F, -55.0F, 11.4F, 8.0F, 1.6F, NSEU)
            .texOffs(354, 42).addBox(0.0F, -29.2F, -55.0F, 11.4F, 8.2F, 1.6F, NSE)
            .texOffs(0, 43).addBox(-11.4F, -21.0F, -55.0F, 11.4F, 8.0F, 1.6F, NSWU)
            .texOffs(26, 43).addBox(-11.4F, -29.2F, -55.0F, 11.4F, 8.2F, 1.6F, NSW)
            .texOffs(242, 62).addBox(0.0F, -21.0F, -55.3F, 10.4F, 7.0F, 0.5F, NEU)
            .texOffs(34, 70).addBox(0.0F, -28.0F, -55.3F, 10.4F, 7.0F, 0.5F, NED)
            .texOffs(56, 70).addBox(-10.4F, -21.0F, -55.3F, 10.4F, 7.0F, 0.5F, NWU)
            .texOffs(78, 70).addBox(-10.4F, -28.0F, -55.3F, 10.4F, 7.0F, 0.5F, NWD)
            .texOffs(456, 133).addBox(0.0F, -30.0F, -55.4F, 11.8F, 1.4F, 2.4F, NSEDU)
            .texOffs(0, 134).addBox(-11.8F, -30.0F, -55.4F, 11.8F, 1.4F, 2.4F, NSWDU)
            .texOffs(149, 32).addBox(12.4F, -20.2F, -53.8F, 4.6F, 8.0F, 2.2F, CubeDeformation.NONE)
            .texOffs(448, 151).addBox(12.8F, -14.8F, -54.05F, 3.8F, 2.2F, 0.65F, NWEDU)
            .texOffs(475, 141).addBox(11.0F, -24.6F, -33.6F, 1.6F, 1.8F, 1.4F, NWEDU)
            .texOffs(294, 124).addBox(16.1F, -29.8F, -47.2F, 2.6F, 2.8F, 1.2F, CubeDeformation.NONE)
            .texOffs(380, 154).addBox(16.35F, -29.6F, -46.05F, 2.1F, 2.4F, 0.15F, SE)
            .texOffs(163, 32).addBox(-17.0F, -20.2F, -53.8F, 4.6F, 8.0F, 2.2F, CubeDeformation.NONE)
            .texOffs(457, 151).addBox(-16.6F, -14.8F, -54.05F, 3.8F, 2.2F, 0.65F, NWEDU)
            .texOffs(482, 141).addBox(-13.0F, -24.6F, -33.6F, 1.6F, 1.8F, 1.4F, NEU)
            .texOffs(302, 124).addBox(-18.7F, -29.8F, -47.2F, 2.6F, 2.8F, 1.2F, CubeDeformation.NONE)
            .texOffs(390, 154).addBox(-18.45F, -29.6F, -46.05F, 2.1F, 2.4F, 0.15F, SE)
            .texOffs(414, 41).addBox(0.0F, -12.8F, -58.4F, 15.8F, 6.8F, 3.0F, NSEDU)
            .texOffs(452, 41).addBox(-15.8F, -12.8F, -58.4F, 15.8F, 6.8F, 3.0F, NSWDU)
            .texOffs(474, 103).addBox(0.0F, -6.0F, -56.6F, 14.0F, 1.4F, 3.6F, NSEDU)
            .texOffs(182, 104).addBox(-14.0F, -6.0F, -56.6F, 14.0F, 1.4F, 3.6F, NSWDU)
            .texOffs(32, 138).addBox(-3.4F, -10.0F, -58.6F, 6.8F, 3.6F, 0.3F, NWEDU)
            .texOffs(118, 141).addBox(-3.0F, -9.6F, -58.8F, 6.0F, 2.8F, 0.4F, NWEDU)
            .texOffs(278, 17).addBox(19.4F, -40.0F, -29.0F, 2.2F, 11.0F, 1.4F, CubeDeformation.NONE)
            .texOffs(472, 70).addBox(19.6F, -39.7F, -27.65F, 1.8F, 6.96F, 0.15F, SE)
            .texOffs(508, 141).addBox(19.6F, -32.3F, -27.65F, 1.8F, 3.0F, 0.15F, SE)
            .texOffs(286, 17).addBox(-21.6F, -40.0F, -29.0F, 2.2F, 11.0F, 1.4F, CubeDeformation.NONE)
            .texOffs(476, 70).addBox(-21.4F, -39.7F, -27.65F, 1.8F, 6.96F, 0.15F, SE)
            .texOffs(80, 142).addBox(-21.4F, -32.3F, -27.65F, 1.8F, 3.0F, 0.15F, SE)
            .texOffs(384, 97).addBox(0.0F, -51.15F, -21.4F, 12.5F, 0.35F, 4.8F, NSEDU)
            .texOffs(419, 97).addBox(-12.5F, -51.15F, -21.4F, 12.5F, 0.35F, 4.8F, NSWDU)
            .texOffs(276, 119).addBox(-17.4F, -12.8F, -6.8F, 7.8F, 2.4F, 2.0F, CubeDeformation.NONE)
            .texOffs(184, 133).addBox(-8.0F, -11.5F, -51.5F, 16.0F, 2.9F, 1.0F, NSDU)
            .texOffs(218, 133).addBox(-8.0F, -11.5F, -36.3571F, 16.0F, 2.9F, 1.0F, NSDU)
            .texOffs(252, 133).addBox(-8.0F, -11.5F, -21.2143F, 16.0F, 2.9F, 1.0F, NSU)
            .texOffs(286, 133).addBox(-8.0F, -11.5F, -6.0714F, 16.0F, 2.9F, 1.0F, NSDU)
            .texOffs(320, 133).addBox(-8.0F, -11.5F, 9.0714F, 16.0F, 2.9F, 1.0F, NSDU)
            .texOffs(354, 133).addBox(-8.0F, -11.5F, 24.2143F, 16.0F, 2.9F, 1.0F, NSDU)
            .texOffs(388, 133).addBox(-8.0F, -11.5F, 39.3571F, 16.0F, 2.9F, 1.0F, NSDU)
            .texOffs(422, 133).addBox(-8.0F, -11.5F, 54.5F, 16.0F, 2.9F, 1.0F, NSDU)
            .texOffs(172, 129).addBox(-11.5F, -7.9F, -38.9F, 23.0F, 1.8F, 1.8F, NSU)
            .texOffs(244, 70).addBox(9.85F, -13.95F, -9.4F, 7.5F, 7.5F, 0.0F, N)
            .texOffs(274, 70).addBox(9.85F, -13.95F, -6.95F, 7.5F, 7.5F, 0.0F, N)
            .texOffs(304, 70).addBox(9.85F, -13.95F, -1.25F, 7.5F, 7.5F, 0.0F, N)
            .texOffs(478, 28).addBox(-17.2F, -13.2F, -3.6F, 6.2F, 6.2F, 6.0F, CubeDeformation.NONE)
            .texOffs(294, 0).addBox(-14.8F, -32.0F, -31.0F, 29.6F, 15.0F, 0.6F, SDU)
            .texOffs(300, 85).addBox(-14.8F, -33.6F, -31.4F, 29.6F, 1.2F, 4.4F, CubeDeformation.NONE)
            .texOffs(363, 103).addBox(-14.8F, -32.4F, -30.2F, 29.6F, 2.2F, 2.8F, NS)
            .texOffs(108, 129).addBox(-14.8F, -30.2F, -30.2F, 29.6F, 1.6F, 2.0F, S)
            .texOffs(334, 123).addBox(5.0F, -34.6F, -29.4F, 6.0F, 1.6F, 2.7F, NSWED)
            .texOffs(96, 19).addBox(-3.6F, -23.0F, -30.0F, 7.2F, 6.0F, 7.0F, SWED)
            .texOffs(102, 62).addBox(4.3F, -24.4F, -20.5F, 7.4F, 2.4F, 5.2F, NSWE)
            .texOffs(307, 30).addBox(5.6F, -22.6F, -19.4F, 4.8F, 5.6F, 5.4F, NSWD)
            .texOffs(128, 62).addBox(-11.7F, -24.4F, -20.5F, 7.4F, 2.4F, 5.2F, NSWE)
            .texOffs(328, 30).addBox(-10.4F, -22.6F, -19.4F, 4.8F, 5.6F, 5.4F, NED)
            .texOffs(197, 42).addBox(0.0F, -25.75F, -10.6F, 14.8F, 8.75F, 0.6F, NSEU)
            .texOffs(228, 42).addBox(0.0F, -34.4F, -10.6F, 14.8F, 8.65F, 0.6F, NSED)
            .texOffs(259, 42).addBox(-14.8F, -25.75F, -10.6F, 14.8F, 8.75F, 0.6F, NSU)
            .texOffs(290, 42).addBox(-14.8F, -34.4F, -10.6F, 14.8F, 8.65F, 0.6F, NSD)
            .texOffs(222, 129).addBox(-9.4F, -8.0F, 25.0F, 18.8F, 2.0F, 2.0F, CubeDeformation.NONE)
            .texOffs(107, 32).addBox(-2.6F, -9.4F, 23.4F, 5.2F, 4.8F, 5.2F, CubeDeformation.NONE)
            .texOffs(264, 129).addBox(-9.4F, -8.0F, 41.0F, 18.8F, 2.0F, 2.0F, CubeDeformation.NONE)
            .texOffs(128, 32).addBox(-2.6F, -9.4F, 39.4F, 5.2F, 4.8F, 5.2F, CubeDeformation.NONE)
            .texOffs(64, 78).addBox(0.0F, -16.2F, 58.4F, 17.4F, 5.2F, 1.4F, NSEDU)
            .texOffs(102, 78).addBox(-17.4F, -16.2F, 58.4F, 17.4F, 5.2F, 1.4F, NSWDU)
            .texOffs(496, 123).addBox(11.55F, -15.65F, 59.6F, 5.9F, 3.9F, 0.7F, SWEDU)
            .texOffs(507, 137).addBox(15.52F, -15.4F, 60.0F, 1.56F, 3.4F, 0.5F, SWEDU)
            .texOffs(212, 124).addBox(-17.45F, -15.65F, 59.6F, 5.9F, 3.9F, 0.7F, SWEDU)
            .texOffs(15, 142).addBox(-17.08F, -15.4F, 60.0F, 1.56F, 3.4F, 0.5F, SWEDU)
            .texOffs(47, 138).addBox(-3.4F, -11.2F, 60.4F, 6.8F, 3.6F, 0.3F, CubeDeformation.NONE)
            .texOffs(131, 141).addBox(-3.0F, -10.8F, 60.5F, 6.0F, 2.8F, 0.4F, SWEDU)
            .texOffs(354, 29).addBox(9.6F, -13.6F, 52.2F, 8.2F, 11.6F, 0.5F, CubeDeformation.NONE)
            .texOffs(372, 29).addBox(-17.8F, -13.6F, 52.2F, 8.2F, 11.6F, 0.5F, CubeDeformation.NONE)
            .texOffs(135, 0).addBox(-7.4F, -27.0F, -6.4F, 14.8F, 11.0F, 6.4F, CubeDeformation.NONE)
            .texOffs(0, 62).addBox(-4.25F, -36.25F, -5.4F, 8.5F, 8.5F, 0.0F, N)
            .texOffs(429, 141).addBox(4.2F, -36.4F, 46.4F, 4.0F, 4.0F, 0.0F, N)
            .texOffs(334, 70).addBox(5.6F, -35.2F, 45.6F, 2.8F, 2.8F, 4.4F, CubeDeformation.NONE)
            .texOffs(445, 141).addBox(-8.2F, -36.4F, 46.4F, 4.0F, 4.0F, 0.0F, N)
            .texOffs(349, 70).addBox(-8.4F, -35.2F, 45.6F, 2.8F, 2.8F, 4.4F, CubeDeformation.NONE)
            .texOffs(138, 104).addBox(-9.6F, -26.0F, 46.4F, 19.2F, 1.8F, 2.6F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(355, 0).addBox(-12.0696F, -9.3058F, 0.0F, 23.4009F, 14.4168F, 0.0F, N), PartPose.offsetAndRotation(14.8527F, -35.9665F, -19.5667F, 1.5708F, -1.5621F, -1.6453F));
        trim.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(402, 0).addBox(-11.3313F, -9.3058F, 0.0F, 23.4009F, 14.4168F, 0.0F, N), PartPose.offsetAndRotation(-14.8527F, -35.9665F, -19.5667F, 1.5708F, 1.5621F, 1.6453F));
        trim.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(201, 31).addBox(-6.8F, -5.2145F, 0.0F, 13.6F, 10.4289F, 0.0F, N), PartPose.offsetAndRotation(14.908F, -38.5851F, -20.2F, -0.0745F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(229, 31).addBox(-6.8F, -5.2145F, 0.0F, 13.6F, 10.4289F, 0.0F, N), PartPose.offsetAndRotation(-14.908F, -38.5851F, -20.2F, -0.0745F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(418, 15).addBox(-14.8149F, -6.8447F, 0.0F, 29.6299F, 13.6894F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -38.4755F, -30.0825F, -0.206F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(294, 16).addBox(-14.8F, -6.6122F, 0.0F, 29.6F, 13.2242F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -38.5927F, -8.7198F, 3.0811F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(63, 0).addBox(-14.1F, -9.2F, 0.0F, 28.2F, 18.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -45.05F, -18.9F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(41, 53).addBox(-9.4F, -4.4085F, 0.0F, 18.8F, 8.8172F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -38.9938F, -8.7748F, 3.0792F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(201, 18).addBox(0.0F, 19.75F, -14.0F, 15.0F, 11.25F, 0.8F, SEU)
            .texOffs(0, 19).addBox(0.0F, 8.4F, -14.0F, 15.0F, 11.35F, 0.8F, NSED)
            .texOffs(32, 19).addBox(-15.0F, 19.75F, -14.0F, 15.0F, 11.25F, 0.8F, SWU)
            .texOffs(64, 19).addBox(-15.0F, 8.4F, -14.0F, 15.0F, 11.35F, 0.8F, NSWD)
            .texOffs(250, 0).addBox(13.6F, 13.0F, -8.5F, 4.6F, 15.4F, 0.9F, CubeDeformation.NONE)
            .texOffs(274, 0).addBox(13.6F, 13.0F, -12.3F, 3.8F, 15.4F, 0.9F, CubeDeformation.NONE)
            .texOffs(262, 0).addBox(-18.2F, 13.0F, -8.5F, 4.6F, 15.4F, 0.9F, CubeDeformation.NONE)
            .texOffs(284, 0).addBox(-17.4F, 13.0F, -12.3F, 3.8F, 15.4F, 0.9F, CubeDeformation.NONE)
            .texOffs(506, 148).addBox(8.9F, 26.0F, -47.2F, 2.2F, 2.2F, 0.8F, NSWEU)
            .texOffs(506, 151).addBox(3.9F, 26.0F, -47.2F, 2.2F, 2.2F, 0.8F, NSWEU)
            .texOffs(243, 154).addBox(-1.1F, 26.0F, -47.2F, 2.2F, 2.2F, 0.8F, NSWEU)
            .texOffs(249, 154).addBox(-6.1F, 26.0F, -47.2F, 2.2F, 2.2F, 0.8F, NSWEU)
            .texOffs(255, 154).addBox(-11.1F, 26.0F, -47.2F, 2.2F, 2.2F, 0.8F, CubeDeformation.NONE)
            .texOffs(460, 78).addBox(0.0F, 16.2F, -48.6F, 12.6F, 5.6F, 0.8F, NSEDU)
            .texOffs(0, 85).addBox(-12.6F, 16.2F, -48.6F, 12.6F, 5.6F, 0.8F, NSWDU)
            .texOffs(257, 31).addBox(5.0F, 20.5F, -17.0F, 9.8F, 9.9F, 0.6F, NSU)
            .texOffs(44, 32).addBox(5.0F, 10.4F, -17.0F, 9.8F, 10.1F, 0.6F, NSED)
            .texOffs(0, 32).addBox(-5.0F, 20.5F, -17.0F, 10.0F, 9.9F, 0.6F, NSU)
            .texOffs(22, 32).addBox(-5.0F, 10.4F, -17.0F, 10.0F, 10.1F, 0.6F, N)
            .texOffs(65, 32).addBox(-14.8F, 20.5F, -17.0F, 9.8F, 9.9F, 0.6F, NSU)
            .texOffs(86, 32).addBox(-14.8F, 10.4F, -17.0F, 9.8F, 10.1F, 0.6F, NSD)
            .texOffs(177, 32).addBox(-1.8F, -29.4F, -8.6F, 3.6F, 6.8F, 3.2F, CubeDeformation.NONE)
            .texOffs(449, 0).addBox(7.0F, -33.0F, -8.5F, 2.0F, 14.0F, 0.5F, CubeDeformation.NONE)
            .texOffs(349, 30).addBox(7.0F, -31.2F, -9.1F, 2.0F, 10.4F, 0.5F, CubeDeformation.NONE)
            .texOffs(502, 57).addBox(7.0F, -29.4F, -9.7F, 2.0F, 6.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(454, 0).addBox(-9.0F, -33.0F, -8.5F, 2.0F, 14.0F, 0.5F, CubeDeformation.NONE)
            .texOffs(349, 41).addBox(-9.0F, -31.2F, -9.1F, 2.0F, 10.4F, 0.5F, CubeDeformation.NONE)
            .texOffs(507, 57).addBox(-9.0F, -29.4F, -9.7F, 2.0F, 6.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(390, 41).addBox(-1.8F, -45.4F, -8.6F, 3.6F, 6.8F, 3.2F, CubeDeformation.NONE)
            .texOffs(459, 0).addBox(7.0F, -49.0F, -8.5F, 2.0F, 14.0F, 0.5F, CubeDeformation.NONE)
            .texOffs(404, 41).addBox(7.0F, -47.2F, -9.1F, 2.0F, 10.4F, 0.5F, CubeDeformation.NONE)
            .texOffs(502, 65).addBox(7.0F, -45.4F, -9.7F, 2.0F, 6.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(464, 0).addBox(-9.0F, -49.0F, -8.5F, 2.0F, 14.0F, 0.5F, CubeDeformation.NONE)
            .texOffs(409, 41).addBox(-9.0F, -47.2F, -9.1F, 2.0F, 10.4F, 0.5F, CubeDeformation.NONE)
            .texOffs(507, 65).addBox(-9.0F, -45.4F, -9.7F, 2.0F, 6.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(316, 103).addBox(-17.8F, -53.2F, -46.4F, 8.8F, 4.6F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(490, 41).addBox(-1.4F, -3.4F, -1.2F, 2.8F, 6.8F, 2.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(17.0F, -9.4F, -55.8F, 0.0F, -0.3142F, 0.0F));
        trim.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(79, 134).addBox(-45.0F, -28.0F, -12.6F, 9.0F, 3.4F, 0.5F, CubeDeformation.NONE)
            .texOffs(34, 62).addBox(-28.6F, -14.0F, -14.6F, 15.8F, 7.2F, 0.8F, NSEU)
            .texOffs(98, 137).addBox(-45.0F, -28.0F, 12.1F, 9.0F, 3.4F, 0.5F, NSWDU)
            .texOffs(68, 62).addBox(-28.6F, -14.0F, 13.8F, 15.8F, 7.2F, 0.8F, NSWEU)
            .texOffs(341, 113).addBox(-52.0F, -11.8F, -8.7F, 13.5F, 3.4F, 1.4F, NSWDU)
            .texOffs(371, 113).addBox(-38.5F, -11.8F, -8.7F, 13.5F, 3.4F, 1.4F, NSDU)
            .texOffs(401, 113).addBox(-25.0F, -11.8F, -8.7F, 13.5F, 3.4F, 1.4F, NSU)
            .texOffs(431, 113).addBox(-11.5F, -11.8F, -8.7F, 13.5F, 3.4F, 1.4F, NSDU)
            .texOffs(461, 113).addBox(2.0F, -11.8F, -8.7F, 13.5F, 3.4F, 1.4F, NSU)
            .texOffs(0, 114).addBox(15.5F, -11.8F, -8.7F, 13.5F, 3.4F, 1.4F, NSU)
            .texOffs(30, 114).addBox(29.0F, -11.8F, -8.7F, 13.5F, 3.4F, 1.4F, NSU)
            .texOffs(60, 114).addBox(42.5F, -11.8F, -8.7F, 13.5F, 3.4F, 1.4F, NSEU)
            .texOffs(90, 114).addBox(-52.0F, -11.8F, 7.3F, 13.5F, 3.4F, 1.4F, NSWU)
            .texOffs(120, 114).addBox(-38.5F, -11.8F, 7.3F, 13.5F, 3.4F, 1.4F, NSDU)
            .texOffs(150, 114).addBox(-25.0F, -11.8F, 7.3F, 13.5F, 3.4F, 1.4F, NSU)
            .texOffs(180, 114).addBox(-11.5F, -11.8F, 7.3F, 13.5F, 3.4F, 1.4F, NSDU)
            .texOffs(210, 114).addBox(2.0F, -11.8F, 7.3F, 13.5F, 3.4F, 1.4F, NSU)
            .texOffs(240, 114).addBox(15.5F, -11.8F, 7.3F, 13.5F, 3.4F, 1.4F, NSU)
            .texOffs(270, 114).addBox(29.0F, -11.8F, 7.3F, 13.5F, 3.4F, 1.4F, NSU)
            .texOffs(300, 114).addBox(42.5F, -11.8F, 7.3F, 13.5F, 3.4F, 1.4F, NSEU)
            .texOffs(62, 138).addBox(-21.2F, -26.55F, -12.0F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(76, 138).addBox(-21.2F, -26.55F, -5.0F, 5.9F, 2.35F, 1.0F, NSWED)
            .texOffs(90, 141).addBox(-21.2F, -26.55F, 4.0F, 5.9F, 2.35F, 1.0F, NSWED)
            .texOffs(104, 141).addBox(-21.2F, -26.55F, 11.0F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(349, 61).addBox(-28.0F, -25.0F, 14.5F, 7.75F, 7.6F, 0.5F, N)
            .texOffs(366, 61).addBox(-20.25F, -25.0F, 14.5F, 7.85F, 7.6F, 0.5F, NEU)
            .texOffs(383, 61).addBox(-28.0F, -32.6F, 14.5F, 7.75F, 7.6F, 0.5F, NSD)
            .texOffs(400, 61).addBox(-20.25F, -32.6F, 14.5F, 7.85F, 7.6F, 0.5F, NED)
            .texOffs(417, 61).addBox(-28.0F, -25.0F, -15.0F, 7.75F, 7.6F, 0.5F, S)
            .texOffs(434, 61).addBox(-20.25F, -25.0F, -15.0F, 7.85F, 7.6F, 0.5F, NSEU)
            .texOffs(451, 61).addBox(-28.0F, -32.6F, -15.0F, 7.75F, 7.6F, 0.5F, NSD)
            .texOffs(468, 61).addBox(-20.25F, -32.6F, -15.0F, 7.85F, 7.6F, 0.5F, NSED)
            .texOffs(267, 154).addBox(-26.8F, -20.6F, 14.3F, 2.4F, 2.4F, 0.3F, NED)
            .texOffs(273, 154).addBox(-26.8F, -20.6F, -14.6F, 2.4F, 2.4F, 0.3F, SED)
            .texOffs(140, 78).addBox(-6.0F, -16.0F, -9.4F, 13.0F, 4.2F, 2.8F, NSWDU)
            .texOffs(172, 78).addBox(7.0F, -16.0F, -9.4F, 13.0F, 4.2F, 2.8F, NSDU)
            .texOffs(204, 78).addBox(20.0F, -16.0F, -9.4F, 13.0F, 4.2F, 2.8F, NSDU)
            .texOffs(236, 78).addBox(33.0F, -16.0F, -9.4F, 13.0F, 4.2F, 2.8F, NSDU)
            .texOffs(268, 78).addBox(46.0F, -16.0F, -9.4F, 13.0F, 4.2F, 2.8F, NSDU)
            .texOffs(300, 78).addBox(-6.0F, -16.0F, 6.6F, 13.0F, 4.2F, 2.8F, NSWDU)
            .texOffs(332, 78).addBox(7.0F, -16.0F, 6.6F, 13.0F, 4.2F, 2.8F, NSDU)
            .texOffs(364, 78).addBox(20.0F, -16.0F, 6.6F, 13.0F, 4.2F, 2.8F, NSDU)
            .texOffs(396, 78).addBox(33.0F, -16.0F, 6.6F, 13.0F, 4.2F, 2.8F, NSDU)
            .texOffs(428, 78).addBox(46.0F, -16.0F, 6.6F, 13.0F, 4.2F, 2.8F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(256, 167).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(5.0F, -48.2F, -14.0F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(112, 43).addBox(-1.4F, -3.4F, -1.2F, 2.8F, 6.8F, 2.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(-17.0F, -9.4F, -55.8F, 0.0F, 0.3142F, 0.0F));
        trim.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(262, 167).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-5.0F, -48.2F, -14.0F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(405, 154).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -13.0F, -5.8F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(410, 154).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -51.0F, -5.8F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(0, 146).addBox(-7.0F, -1.6F, -0.6627F, 14.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-16.6F, -38.0F, -5.8F, -1.1781F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(31, 146).addBox(-7.0F, -1.6F, -0.6627F, 14.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-16.6F, -38.0F, -5.8F, -0.3927F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(62, 148).addBox(-7.0F, -1.6F, -0.6627F, 14.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-16.6F, -38.0F, -5.8F, 0.3927F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(93, 148).addBox(-7.0F, -1.6F, -0.6627F, 14.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-16.6F, -38.0F, -5.8F, 1.1781F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(124, 148).addBox(-7.0F, -1.6F, -0.6627F, 14.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-16.6F, -38.0F, -5.8F, 1.9635F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(155, 148).addBox(-7.0F, -1.6F, -0.6627F, 14.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-16.6F, -38.0F, -5.8F, 2.7489F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(186, 148).addBox(-7.0F, -1.6F, -0.6627F, 14.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-16.6F, -38.0F, -5.8F, -2.7489F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(217, 148).addBox(-7.0F, -1.6F, -0.6627F, 14.0F, 1.6F, 1.3255F, D), PartPose.offsetAndRotation(-16.6F, -38.0F, -5.8F, -1.9635F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(489, 141).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -31.0F, -5.8F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(496, 141).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -45.0F, -5.8F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(415, 154).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -50.8059F, -5.8484F, 1.3265F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(420, 154).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -52.9406F, -5.3162F, -1.8151F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(255, 85).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSWDU), PartPose.offsetAndRotation(14.6F, -7.0F, -38.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(255, 85).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(14.6F, -7.0F, -38.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(255, 85).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(14.6F, -7.0F, -38.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(255, 85).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, SDU), PartPose.offsetAndRotation(14.6F, -7.0F, -38.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(255, 85).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(14.6F, -7.0F, -38.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(255, 85).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(14.6F, -7.0F, -38.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(255, 85).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(14.6F, -7.0F, -38.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(255, 85).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSEDU), PartPose.offsetAndRotation(14.6F, -7.0F, -38.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(178, 0).addBox(-8.9F, -8.9F, 0.0F, 17.8F, 17.8F, 0.0F, N), PartPose.offsetAndRotation(11.6F, -7.0F, -38.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(255, 85).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSWDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -38.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(255, 85).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -38.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(255, 85).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -38.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(255, 85).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, SDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -38.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(255, 85).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -38.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(255, 85).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -38.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(255, 85).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -38.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(255, 85).addBox(-2.0174F, -3.0F, -9.1F, 4.0348F, 6.0F, 0.2F, NSEDU), PartPose.offsetAndRotation(-14.6F, -7.0F, -38.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(214, 0).addBox(-8.9F, -8.9F, 0.0F, 17.8F, 17.8F, 0.0F, N), PartPose.offsetAndRotation(-11.6F, -7.0F, -38.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(454, 97).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, 0.2618F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(481, 97).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, 0.7854F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(0, 98).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, 1.309F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(27, 98).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, 1.8326F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(54, 98).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, 2.3562F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(81, 98).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, 2.8798F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(108, 98).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, -2.8798F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(135, 98).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, -2.3562F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(162, 98).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, -1.8326F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(189, 98).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, -1.309F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(216, 98).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, -0.7854F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(243, 98).addBox(-5.7F, -3.4F, -0.911F, 11.4F, 3.4F, 1.8221F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -3.7F, -0.2618F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(259, 70).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(13.6F, -10.2F, 2.0F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(317, 128).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, 0.2618F));
        trim.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(323, 128).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, 0.7854F));
        trim.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(329, 128).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, 1.309F));
        trim.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(335, 128).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, 1.8326F));
        trim.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(341, 128).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, 2.3562F));
        trim.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(347, 128).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, 2.8798F));
        trim.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(353, 128).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, -2.8798F));
        trim.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(359, 128).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, -2.3562F));
        trim.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(365, 128).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, -1.8326F));
        trim.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(371, 128).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, -1.309F));
        trim.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(377, 128).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, -0.7854F));
        trim.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(383, 128).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -6.55F, 0.0F, 0.0F, -0.2618F));
        trim.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(289, 70).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(13.6F, -10.2F, -6.15F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(389, 128).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, 0.2618F));
        trim.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(395, 128).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, 0.7854F));
        trim.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(401, 128).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, 1.309F));
        trim.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(407, 128).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, 1.8326F));
        trim.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(413, 128).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, 2.3562F));
        trim.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(419, 128).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, 2.8798F));
        trim.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(425, 128).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, -2.8798F));
        trim.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(431, 128).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, -2.3562F));
        trim.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(437, 128).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, -1.8326F));
        trim.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(443, 128).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, -1.309F));
        trim.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(449, 128).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, -0.7854F));
        trim.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(455, 128).addBox(-0.9512F, -3.55F, -0.4F, 1.9024F, 3.55F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -10.2F, -0.85F, 0.0F, 0.0F, -0.2618F));
    }

    private static void trim2(PartDefinition root) {
        PartDefinition trim = root.getChild("trim");
        trim.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(319, 70).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(13.6F, -10.2F, -0.45F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(185, 167).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(13.6F, -14.2F, -7.4F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(261, 154).addBox(7.0F, -31.4F, -24.35F, 2.0F, 1.6F, 0.75F, NSWED), PartPose.offsetAndRotation(0.0F, -13.0098F, 10.6835F, 0.4363F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(173, 53).addBox(-3.9F, -3.35F, -0.7F, 7.8F, 6.7F, 1.4F, NWU), PartPose.offsetAndRotation(8.0F, -25.1F, -18.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(163, 18).addBox(4.2F, -37.0F, -15.7F, 7.6F, 11.6F, 1.4F, NSWED)
            .texOffs(506, 14).addBox(11.0F, -35.0F, -16.5F, 1.0F, 8.4F, 2.0F, NWED)
            .texOffs(506, 25).addBox(4.0F, -35.0F, -16.5F, 1.0F, 8.4F, 2.0F, NSWED)
            .texOffs(250, 124).addBox(5.9F, -41.3F, -15.9F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE)
            .texOffs(182, 18).addBox(-11.8F, -37.0F, -15.7F, 7.6F, 11.6F, 1.4F, NSWED)
            .texOffs(191, 32).addBox(-5.0F, -35.0F, -16.5F, 1.0F, 8.4F, 2.0F, NSWED)
            .texOffs(503, 36).addBox(-12.0F, -35.0F, -16.5F, 1.0F, 8.4F, 2.0F, NWED)
            .texOffs(262, 124).addBox(-10.1F, -41.3F, -15.9F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 2.6052F, -5.6131F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(485, 133).addBox(-3.8F, -0.2F, -1.6F, 7.6F, 0.4F, 3.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(7.0F, -43.0F, -26.4F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(277, 61).addBox(-3.9F, -3.35F, -0.7F, 7.8F, 6.7F, 1.4F, NWEU), PartPose.offsetAndRotation(-8.0F, -25.1F, -18.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(57, 134).addBox(-3.8F, -0.2F, -1.6F, 7.6F, 0.4F, 3.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(-7.0F, -43.0F, -26.4F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(380, 42).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSWDU), PartPose.offsetAndRotation(13.7F, -7.0F, 26.0F, 0.0F, -0.4072F, -1.5708F));
        trim.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(123, 43).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSU), PartPose.offsetAndRotation(13.7F, -7.0F, 26.0F, 0.0F, -0.6981F, -1.5708F));
        trim.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(130, 43).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSU), PartPose.offsetAndRotation(13.7F, -7.0F, 26.0F, 0.0F, -0.989F, -1.5708F));
        trim.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(137, 43).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSU), PartPose.offsetAndRotation(13.7F, -7.0F, 26.0F, 0.0F, -1.2799F, -1.5708F));
        trim.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(144, 43).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSU), PartPose.offsetAndRotation(13.7F, -7.0F, 26.0F, -1.5708F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(151, 43).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSU), PartPose.offsetAndRotation(13.7F, -7.0F, 26.0F, -3.1416F, -1.2799F, 1.5708F));
        trim.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(158, 43).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSU), PartPose.offsetAndRotation(13.7F, -7.0F, 26.0F, -3.1416F, -0.989F, 1.5708F));
        trim.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(165, 43).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSU), PartPose.offsetAndRotation(13.7F, -7.0F, 26.0F, -3.1416F, -0.6981F, 1.5708F));
        trim.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(172, 43).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSEDU), PartPose.offsetAndRotation(13.7F, -7.0F, 26.0F, -3.1416F, -0.4072F, 1.5708F));
        trim.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(179, 43).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSWDU), PartPose.offsetAndRotation(-13.7F, -7.0F, 26.0F, 0.0F, -0.4072F, -1.5708F));
        trim.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(186, 43).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSD), PartPose.offsetAndRotation(-13.7F, -7.0F, 26.0F, 0.0F, -0.6981F, -1.5708F));
        trim.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(501, 47).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSD), PartPose.offsetAndRotation(-13.7F, -7.0F, 26.0F, 0.0F, -0.989F, -1.5708F));
        trim.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(414, 51).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSD), PartPose.offsetAndRotation(-13.7F, -7.0F, 26.0F, 0.0F, -1.2799F, -1.5708F));
        trim.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(421, 51).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSD), PartPose.offsetAndRotation(-13.7F, -7.0F, 26.0F, -1.5708F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(428, 51).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSD), PartPose.offsetAndRotation(-13.7F, -7.0F, 26.0F, -3.1416F, -1.2799F, 1.5708F));
        trim.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(435, 51).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSD), PartPose.offsetAndRotation(-13.7F, -7.0F, 26.0F, -3.1416F, -0.989F, 1.5708F));
        trim.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(442, 51).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSD), PartPose.offsetAndRotation(-13.7F, -7.0F, 26.0F, -3.1416F, -0.6981F, 1.5708F));
        trim.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(449, 51).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSEDU), PartPose.offsetAndRotation(-13.7F, -7.0F, 26.0F, -3.1416F, -0.4072F, 1.5708F));
        trim.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(456, 51).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSWDU), PartPose.offsetAndRotation(13.7F, -7.0F, 42.0F, 0.0F, -0.4072F, -1.5708F));
        trim.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(463, 51).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSU), PartPose.offsetAndRotation(13.7F, -7.0F, 42.0F, 0.0F, -0.6981F, -1.5708F));
        trim.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(470, 51).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSU), PartPose.offsetAndRotation(13.7F, -7.0F, 42.0F, 0.0F, -0.989F, -1.5708F));
        trim.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(477, 51).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSU), PartPose.offsetAndRotation(13.7F, -7.0F, 42.0F, 0.0F, -1.2799F, -1.5708F));
        trim.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(484, 51).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSU), PartPose.offsetAndRotation(13.7F, -7.0F, 42.0F, -1.5708F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(491, 51).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSU), PartPose.offsetAndRotation(13.7F, -7.0F, 42.0F, -3.1416F, -1.2799F, 1.5708F));
        trim.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(193, 52).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSU), PartPose.offsetAndRotation(13.7F, -7.0F, 42.0F, -3.1416F, -0.989F, 1.5708F));
        trim.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(200, 52).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSU), PartPose.offsetAndRotation(13.7F, -7.0F, 42.0F, -3.1416F, -0.6981F, 1.5708F));
        trim.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(207, 52).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSEDU), PartPose.offsetAndRotation(13.7F, -7.0F, 42.0F, -3.1416F, -0.4072F, 1.5708F));
        trim.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(214, 52).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSWDU), PartPose.offsetAndRotation(-13.7F, -7.0F, 42.0F, 0.0F, -0.4072F, -1.5708F));
        trim.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(221, 52).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSD), PartPose.offsetAndRotation(-13.7F, -7.0F, 42.0F, 0.0F, -0.6981F, -1.5708F));
        trim.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(228, 52).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSD), PartPose.offsetAndRotation(-13.7F, -7.0F, 42.0F, 0.0F, -0.989F, -1.5708F));
        trim.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(235, 52).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSD), PartPose.offsetAndRotation(-13.7F, -7.0F, 42.0F, 0.0F, -1.2799F, -1.5708F));
        trim.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(242, 52).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSD), PartPose.offsetAndRotation(-13.7F, -7.0F, 42.0F, -1.5708F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(249, 52).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSD), PartPose.offsetAndRotation(-13.7F, -7.0F, 42.0F, -3.1416F, -1.2799F, 1.5708F));
        trim.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(256, 52).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSD), PartPose.offsetAndRotation(-13.7F, -7.0F, 42.0F, -3.1416F, -0.989F, 1.5708F));
        trim.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(263, 52).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSD), PartPose.offsetAndRotation(-13.7F, -7.0F, 42.0F, -3.1416F, -0.6981F, 1.5708F));
        trim.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(270, 52).addBox(-1.2963F, -4.4F, -8.85F, 2.5927F, 8.8F, 0.5F, NSEDU), PartPose.offsetAndRotation(-13.7F, -7.0F, 42.0F, -3.1416F, -0.4072F, 1.5708F));
        trim.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(75, 85).addBox(-3.0F, -4.0F, -1.2997F, 6.0F, 4.0F, 2.5994F, D), PartPose.offsetAndRotation(0.0F, -32.0F, -2.4F, 0.3142F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(93, 85).addBox(-3.0F, -4.0F, -1.2997F, 6.0F, 4.0F, 2.5994F, D), PartPose.offsetAndRotation(0.0F, -32.0F, -2.4F, 0.9425F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(111, 85).addBox(-3.0F, -4.0F, -1.2997F, 6.0F, 4.0F, 2.5994F, D), PartPose.offsetAndRotation(0.0F, -32.0F, -2.4F, 1.5708F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(129, 85).addBox(-3.0F, -4.0F, -1.2997F, 6.0F, 4.0F, 2.5994F, D), PartPose.offsetAndRotation(0.0F, -32.0F, -2.4F, 2.1991F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(147, 85).addBox(-3.0F, -4.0F, -1.2997F, 6.0F, 4.0F, 2.5994F, D), PartPose.offsetAndRotation(0.0F, -32.0F, -2.4F, 2.8274F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(165, 85).addBox(-3.0F, -4.0F, -1.2997F, 6.0F, 4.0F, 2.5994F, D), PartPose.offsetAndRotation(0.0F, -32.0F, -2.4F, -2.8274F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(183, 85).addBox(-3.0F, -4.0F, -1.2997F, 6.0F, 4.0F, 2.5994F, D), PartPose.offsetAndRotation(0.0F, -32.0F, -2.4F, -2.1991F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(201, 85).addBox(-3.0F, -4.0F, -1.2997F, 6.0F, 4.0F, 2.5994F, D), PartPose.offsetAndRotation(0.0F, -32.0F, -2.4F, -1.5708F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(219, 85).addBox(-3.0F, -4.0F, -1.2997F, 6.0F, 4.0F, 2.5994F, D), PartPose.offsetAndRotation(0.0F, -32.0F, -2.4F, -0.9425F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(237, 85).addBox(-3.0F, -4.0F, -1.2997F, 6.0F, 4.0F, 2.5994F, D), PartPose.offsetAndRotation(0.0F, -32.0F, -2.4F, -0.3142F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(17, 62).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -32.0F, 0.6F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(428, 103).addBox(-10.3058F, -1.1F, -1.1F, 20.6116F, 2.2F, 2.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(9.0F, -25.5F, 44.2F, -1.5708F, 0.2751F, 1.5103F));
        trim.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(0, 104).addBox(-10.2284F, -1.1F, -1.1F, 20.4568F, 2.2F, 2.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(9.0F, -25.5F, 50.9F, -1.5708F, -0.2469F, 1.5103F));
        trim.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(498, 151).addBox(-1.4F, -1.7F, -0.5524F, 2.8F, 1.7F, 1.1047F, D), PartPose.offsetAndRotation(6.2F, -34.4F, 47.8F, 0.3142F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(0, 152).addBox(-1.4F, -1.7F, -0.5524F, 2.8F, 1.7F, 1.1047F, D), PartPose.offsetAndRotation(6.2F, -34.4F, 47.8F, 0.9425F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(32, 152).addBox(-1.4F, -1.7F, -0.5524F, 2.8F, 1.7F, 1.1047F, D), PartPose.offsetAndRotation(6.2F, -34.4F, 47.8F, -2.8274F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(40, 152).addBox(-1.4F, -1.7F, -0.5524F, 2.8F, 1.7F, 1.1047F, D), PartPose.offsetAndRotation(6.2F, -34.4F, 47.8F, -2.1991F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(48, 154).addBox(-1.4F, -1.7F, -0.5524F, 2.8F, 1.7F, 1.1047F, D), PartPose.offsetAndRotation(6.2F, -34.4F, 47.8F, -1.5708F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(56, 154).addBox(-1.4F, -1.7F, -0.5524F, 2.8F, 1.7F, 1.1047F, D), PartPose.offsetAndRotation(6.2F, -34.4F, 47.8F, -0.9425F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(64, 154).addBox(-1.4F, -1.7F, -0.5524F, 2.8F, 1.7F, 1.1047F, D), PartPose.offsetAndRotation(6.2F, -34.4F, 47.8F, -0.3142F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(437, 141).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(6.2F, -34.4F, 49.2F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(46, 104).addBox(-10.3058F, -1.1F, -1.1F, 20.6116F, 2.2F, 2.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(-9.0F, -25.5F, 44.2F, -1.5708F, 0.2751F, 1.6313F));
        trim.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(92, 104).addBox(-10.2284F, -1.1F, -1.1F, 20.4568F, 2.2F, 2.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(-9.0F, -25.5F, 50.9F, -1.5708F, -0.2469F, 1.6313F));
        trim.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(72, 154).addBox(-1.4F, -1.7F, -0.5524F, 2.8F, 1.7F, 1.1047F, D), PartPose.offsetAndRotation(-6.2F, -34.4F, 47.8F, 0.3142F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(80, 154).addBox(-1.4F, -1.7F, -0.5524F, 2.8F, 1.7F, 1.1047F, D), PartPose.offsetAndRotation(-6.2F, -34.4F, 47.8F, 0.9425F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(88, 154).addBox(-1.4F, -1.7F, -0.5524F, 2.8F, 1.7F, 1.1047F, D), PartPose.offsetAndRotation(-6.2F, -34.4F, 47.8F, 1.5708F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(96, 154).addBox(-1.4F, -1.7F, -0.5524F, 2.8F, 1.7F, 1.1047F, D), PartPose.offsetAndRotation(-6.2F, -34.4F, 47.8F, 2.1991F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(104, 154).addBox(-1.4F, -1.7F, -0.5524F, 2.8F, 1.7F, 1.1047F, D), PartPose.offsetAndRotation(-6.2F, -34.4F, 47.8F, 2.8274F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(136, 154).addBox(-1.4F, -1.7F, -0.5524F, 2.8F, 1.7F, 1.1047F, D), PartPose.offsetAndRotation(-6.2F, -34.4F, 47.8F, -0.9425F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(144, 154).addBox(-1.4F, -1.7F, -0.5524F, 2.8F, 1.7F, 1.1047F, D), PartPose.offsetAndRotation(-6.2F, -34.4F, 47.8F, -0.3142F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(453, 141).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-6.2F, -34.4F, 49.2F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(74, 43).addBox(-4.8F, -4.5222F, 0.0F, 9.4F, 9.0443F, 0.0F, N), PartPose.offsetAndRotation(4.0F, -49.3F, 52.4F, 0.3148F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(93, 43).addBox(-4.6F, -4.5222F, 0.0F, 9.4F, 9.0443F, 0.0F, N), PartPose.offsetAndRotation(-4.0F, -49.3F, 52.4F, 0.3148F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(151, 53).addBox(-5.4F, -4.4643F, 0.0F, 10.8F, 8.9286F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -49.3F, 55.8F, -2.8694F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(52, 43).addBox(-5.4F, -4.5222F, 0.0F, 10.8F, 9.0443F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -49.3F, 49.0F, 0.3148F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(120, 0).addBox(-3.4F, -71.0F, -31.6F, 6.8F, 18.0F, 0.6F, NSDU), PartPose.offsetAndRotation(0.0F, -24.3236F, -8.4335F, -1.9897F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(108, 133).addBox(53.0F, -33.6F, 3.2F, 18.0F, 2.6F, 0.6F, CubeDeformation.NONE)
            .texOffs(146, 133).addBox(53.0F, -33.6F, -3.8F, 18.0F, 2.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -24.3236F, -8.4335F, -1.5708F, -1.1519F, 1.5708F));
        trim.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(29, 134).addBox(-6.0407F, -0.9F, -0.9F, 12.0814F, 1.8F, 1.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -22.7F, 59.6F, -1.5708F, 0.3375F, 1.5708F));
        trim.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(300, 91).addBox(-11.0F, -3.6F, -0.9646F, 22.0F, 3.6F, 1.9292F, D), PartPose.offsetAndRotation(13.0F, -27.4F, -2.6F, -1.309F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(348, 91).addBox(-11.0F, -3.6F, -0.9646F, 22.0F, 3.6F, 1.9292F, D), PartPose.offsetAndRotation(13.0F, -27.4F, -2.6F, -0.7854F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(396, 91).addBox(-11.0F, -3.6F, -0.9646F, 22.0F, 3.6F, 1.9292F, D), PartPose.offsetAndRotation(13.0F, -27.4F, -2.6F, -0.2618F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(444, 91).addBox(-11.0F, -3.6F, -0.9646F, 22.0F, 3.6F, 1.9292F, D), PartPose.offsetAndRotation(13.0F, -27.4F, -2.6F, 0.2618F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(0, 92).addBox(-11.0F, -3.6F, -0.9646F, 22.0F, 3.6F, 1.9292F, D), PartPose.offsetAndRotation(13.0F, -27.4F, -2.6F, 0.7854F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(48, 92).addBox(-11.0F, -3.6F, -0.9646F, 22.0F, 3.6F, 1.9292F, D), PartPose.offsetAndRotation(13.0F, -27.4F, -2.6F, 1.309F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(96, 92).addBox(-11.0F, -3.6F, -0.9646F, 22.0F, 3.6F, 1.9292F, D), PartPose.offsetAndRotation(13.0F, -27.4F, -2.6F, 1.8326F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(144, 92).addBox(-11.0F, -3.6F, -0.9646F, 22.0F, 3.6F, 1.9292F, D), PartPose.offsetAndRotation(13.0F, -27.4F, -2.6F, 2.3562F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(192, 92).addBox(-11.0F, -3.6F, -0.9646F, 22.0F, 3.6F, 1.9292F, D), PartPose.offsetAndRotation(13.0F, -27.4F, -2.6F, 2.8798F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(240, 92).addBox(-11.0F, -3.6F, -0.9646F, 22.0F, 3.6F, 1.9292F, D), PartPose.offsetAndRotation(13.0F, -27.4F, -2.6F, -2.8798F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(288, 97).addBox(-11.0F, -3.6F, -0.9646F, 22.0F, 3.6F, 1.9292F, D), PartPose.offsetAndRotation(13.0F, -27.4F, -2.6F, -2.3562F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(336, 97).addBox(-11.0F, -3.6F, -0.9646F, 22.0F, 3.6F, 1.9292F, D), PartPose.offsetAndRotation(13.0F, -27.4F, -2.6F, -1.8326F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(364, 70).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(13.0F, -16.4F, -2.6F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(379, 70).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(13.0F, -38.4F, -2.6F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(274, 124).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(13.0F, -38.4F, -2.6F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(284, 124).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(13.0F, -39.4F, -2.6F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(473, 128).addBox(-1.0048F, -3.75F, -0.4F, 2.0096F, 3.75F, 0.8F, D), PartPose.offsetAndRotation(13.0F, -21.4F, -2.6F, -1.5708F, 0.2618F, 0.0F));
        trim.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(479, 128).addBox(-1.0048F, -3.75F, -0.4F, 2.0096F, 3.75F, 0.8F, D), PartPose.offsetAndRotation(13.0F, -21.4F, -2.6F, -1.5708F, 0.7854F, 0.0F));
        trim.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(485, 128).addBox(-1.0048F, -3.75F, -0.4F, 2.0096F, 3.75F, 0.8F, D), PartPose.offsetAndRotation(13.0F, -21.4F, -2.6F, -1.5708F, 1.309F, 0.0F));
        trim.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(491, 128).addBox(-1.0048F, -3.75F, -0.4F, 2.0096F, 3.75F, 0.8F, D), PartPose.offsetAndRotation(13.0F, -21.4F, -2.6F, 1.5708F, 1.309F, 3.1416F));
        trim.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(497, 128).addBox(-1.0048F, -3.75F, -0.4F, 2.0096F, 3.75F, 0.8F, D), PartPose.offsetAndRotation(13.0F, -21.4F, -2.6F, 1.5708F, 0.7854F, 3.1416F));
        trim.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(503, 128).addBox(-1.0048F, -3.75F, -0.4F, 2.0096F, 3.75F, 0.8F, D), PartPose.offsetAndRotation(13.0F, -21.4F, -2.6F, 1.5708F, 0.2618F, 3.1416F));
        trim.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(0, 129).addBox(-1.0048F, -3.75F, -0.4F, 2.0096F, 3.75F, 0.8F, D), PartPose.offsetAndRotation(13.0F, -21.4F, -2.6F, 1.5708F, -0.2618F, -3.1416F));
        trim.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(6, 129).addBox(-1.0048F, -3.75F, -0.4F, 2.0096F, 3.75F, 0.8F, D), PartPose.offsetAndRotation(13.0F, -21.4F, -2.6F, 1.5708F, -0.7854F, -3.1416F));
        trim.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(12, 129).addBox(-1.0048F, -3.75F, -0.4F, 2.0096F, 3.75F, 0.8F, D), PartPose.offsetAndRotation(13.0F, -21.4F, -2.6F, 1.5708F, -1.309F, -3.1416F));
        trim.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(18, 129).addBox(-1.0048F, -3.75F, -0.4F, 2.0096F, 3.75F, 0.8F, D), PartPose.offsetAndRotation(13.0F, -21.4F, -2.6F, -1.5708F, -1.309F, 0.0F));
        trim.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(24, 129).addBox(-1.0048F, -3.75F, -0.4F, 2.0096F, 3.75F, 0.8F, D), PartPose.offsetAndRotation(13.0F, -21.4F, -2.6F, -1.5708F, -0.7854F, 0.0F));
        trim.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(30, 129).addBox(-1.0048F, -3.75F, -0.4F, 2.0096F, 3.75F, 0.8F, D), PartPose.offsetAndRotation(13.0F, -21.4F, -2.6F, -1.5708F, -0.2618F, 0.0F));
        trim.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(180, 70).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(13.0F, -21.0F, -2.6F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(196, 70).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(13.0F, -21.8F, -2.6F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(36, 129).addBox(-1.0048F, -3.75F, -0.4F, 2.0096F, 3.75F, 0.8F, D), PartPose.offsetAndRotation(13.0F, -33.4F, -2.6F, -1.5708F, 0.2618F, 0.0F));
        trim.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(42, 129).addBox(-1.0048F, -3.75F, -0.4F, 2.0096F, 3.75F, 0.8F, D), PartPose.offsetAndRotation(13.0F, -33.4F, -2.6F, -1.5708F, 0.7854F, 0.0F));
        trim.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(48, 129).addBox(-1.0048F, -3.75F, -0.4F, 2.0096F, 3.75F, 0.8F, D), PartPose.offsetAndRotation(13.0F, -33.4F, -2.6F, -1.5708F, 1.309F, 0.0F));
        trim.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(54, 129).addBox(-1.0048F, -3.75F, -0.4F, 2.0096F, 3.75F, 0.8F, D), PartPose.offsetAndRotation(13.0F, -33.4F, -2.6F, 1.5708F, 1.309F, 3.1416F));
        trim.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(60, 129).addBox(-1.0048F, -3.75F, -0.4F, 2.0096F, 3.75F, 0.8F, D), PartPose.offsetAndRotation(13.0F, -33.4F, -2.6F, 1.5708F, 0.7854F, 3.1416F));
        trim.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(66, 129).addBox(-1.0048F, -3.75F, -0.4F, 2.0096F, 3.75F, 0.8F, D), PartPose.offsetAndRotation(13.0F, -33.4F, -2.6F, 1.5708F, 0.2618F, 3.1416F));
        trim.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(72, 129).addBox(-1.0048F, -3.75F, -0.4F, 2.0096F, 3.75F, 0.8F, D), PartPose.offsetAndRotation(13.0F, -33.4F, -2.6F, 1.5708F, -0.2618F, -3.1416F));
        trim.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(78, 129).addBox(-1.0048F, -3.75F, -0.4F, 2.0096F, 3.75F, 0.8F, D), PartPose.offsetAndRotation(13.0F, -33.4F, -2.6F, 1.5708F, -0.7854F, -3.1416F));
        trim.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(84, 129).addBox(-1.0048F, -3.75F, -0.4F, 2.0096F, 3.75F, 0.8F, D), PartPose.offsetAndRotation(13.0F, -33.4F, -2.6F, 1.5708F, -1.309F, -3.1416F));
        trim.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(90, 129).addBox(-1.0048F, -3.75F, -0.4F, 2.0096F, 3.75F, 0.8F, D), PartPose.offsetAndRotation(13.0F, -33.4F, -2.6F, -1.5708F, -1.309F, 0.0F));
        trim.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(96, 129).addBox(-1.0048F, -3.75F, -0.4F, 2.0096F, 3.75F, 0.8F, D), PartPose.offsetAndRotation(13.0F, -33.4F, -2.6F, -1.5708F, -0.7854F, 0.0F));
        trim.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(102, 129).addBox(-1.0048F, -3.75F, -0.4F, 2.0096F, 3.75F, 0.8F, D), PartPose.offsetAndRotation(13.0F, -33.4F, -2.6F, -1.5708F, -0.2618F, 0.0F));
        trim.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(212, 70).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(13.0F, -33.0F, -2.6F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(228, 70).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(13.0F, -33.8F, -2.6F, -1.5708F, 0.0F, 0.0F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(180, 151).addBox(-2.2F, -31.2F, -55.0F, 4.4F, 1.2F, 1.4F, NSWED)
            .texOffs(375, 154).addBox(9.3F, -7.0F, -59.2F, 1.0F, 0.8F, 1.4F, NWEDU)
            .texOffs(141, 167).addBox(9.3F, -6.2F, -59.2F, 1.0F, 0.8F, 0.6F, NSWEU)
            .texOffs(385, 154).addBox(-10.3F, -7.0F, -59.2F, 1.0F, 0.8F, 1.4F, NWEDU)
            .texOffs(145, 167).addBox(-10.3F, -6.2F, -59.2F, 1.0F, 0.8F, 0.6F, NSWEU)
            .texOffs(390, 168).addBox(0.0F, -11.7F, -58.6F, 9.0F, 0.7F, 0.3F, NEDU)
            .texOffs(409, 168).addBox(-9.0F, -11.7F, -58.6F, 9.0F, 0.7F, 0.3F, NWDU)
            .texOffs(0, 161).addBox(-13.4F, -32.2F, -32.4F, 26.8F, 0.45F, 1.2F, NWEDU)
            .texOffs(346, 167).addBox(-14.8F, -32.0F, -27.5F, 29.6F, 0.4F, 0.22F, SDU)
            .texOffs(12, 167).addBox(12.3F, -31.75F, -27.5F, 2.2F, 1.1F, 0.35F, SWD)
            .texOffs(18, 167).addBox(-14.5F, -31.75F, -27.5F, 2.2F, 1.1F, 0.35F, SED)
            .texOffs(24, 167).addBox(-4.7F, -31.75F, -27.5F, 2.2F, 1.1F, 0.35F, SWED)
            .texOffs(208, 165).addBox(-10.6F, -30.1F, -28.3F, 5.2F, 1.2F, 0.3F, SWE)
            .texOffs(435, 154).addBox(-4.0F, -30.0F, -22.4F, 1.2F, 1.4F, 1.2F, NSWED)
            .texOffs(440, 154).addBox(-14.6F, -24.5F, -23.6F, 0.5F, 0.5F, 1.6F, NSED)
            .texOffs(445, 154).addBox(14.1F, -24.5F, -23.6F, 0.5F, 0.5F, 1.6F, SWD)
            .texOffs(51, 165).addBox(9.6F, -3.4F, 52.65F, 8.2F, 1.4F, 0.25F, SWEDU)
            .texOffs(68, 165).addBox(-17.8F, -3.4F, 52.65F, 8.2F, 1.4F, 0.25F, SWEDU)
            .texOffs(370, 163).addBox(-5.6F, -54.1F, 47.05F, 11.2F, 0.9F, 0.7F, CubeDeformation.NONE)
            .texOffs(394, 163).addBox(-5.6F, -54.1F, 56.85F, 11.2F, 0.9F, 0.7F, CubeDeformation.NONE)
            .texOffs(219, 165).addBox(-17.2F, -18.7F, 52.1F, 4.6F, 0.6F, 0.6F, NSDU)
            .texOffs(230, 165).addBox(-17.2F, -22.7F, 52.1F, 4.6F, 0.6F, 0.6F, NSDU)
            .texOffs(241, 165).addBox(-17.2F, -26.7F, 52.1F, 4.6F, 0.6F, 0.6F, NSDU)
            .texOffs(252, 165).addBox(-17.2F, -30.7F, 52.1F, 4.6F, 0.6F, 0.6F, NSDU)
            .texOffs(263, 165).addBox(-17.2F, -34.7F, 52.1F, 4.6F, 0.6F, 0.6F, NSDU)
            .texOffs(274, 165).addBox(-17.2F, -38.7F, 52.1F, 4.6F, 0.6F, 0.6F, NSDU)
            .texOffs(285, 165).addBox(-17.2F, -42.7F, 52.1F, 4.6F, 0.6F, 0.6F, NSDU)
            .texOffs(296, 165).addBox(-17.2F, -46.7F, 52.1F, 4.6F, 0.6F, 0.6F, NSD), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(319, 161).addBox(-6.863F, -0.42F, -0.3F, 13.7259F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.5166F, -38.4553F, -29.85F, -1.5708F, 0.2054F, 1.4963F));
        trim_detail.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(348, 161).addBox(-6.8629F, -0.42F, -0.3F, 13.7259F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.5166F, -38.4553F, -29.85F, -1.5708F, 0.2054F, 1.6453F));
        trim_detail.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(0, 163).addBox(-6.6304F, -0.42F, -0.3F, 13.2609F, 0.84F, 0.6F, SEDU), PartPose.offsetAndRotation(14.5091F, -38.5553F, -8.95F, -1.5708F, -0.0604F, 1.4963F));
        trim_detail.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(28, 163).addBox(-6.6305F, -0.42F, -0.3F, 13.2609F, 0.84F, 0.6F, NEDU), PartPose.offsetAndRotation(-14.5091F, -38.5553F, -8.95F, -1.5708F, -0.0604F, 1.6453F));
        trim_detail.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(259, 161).addBox(-6.8629F, -0.24F, -0.5F, 13.7259F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(13.9149F, -38.5F, -30.2F, -1.5708F, 0.2054F, 1.4963F));
        trim_detail.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(289, 161).addBox(-6.863F, -0.24F, -0.5F, 13.7259F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-13.9149F, -38.5F, -30.2F, -1.5708F, 0.2054F, 1.6453F));
        trim_detail.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(435, 161).addBox(-6.6305F, -0.24F, -0.5F, 13.2609F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(13.9075F, -38.6F, -8.6F, -1.5708F, -0.0604F, 1.4963F));
        trim_detail.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(464, 161).addBox(-6.6304F, -0.24F, -0.5F, 13.2609F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-13.9075F, -38.6F, -8.6F, -1.5708F, -0.0604F, 1.6453F));
        trim_detail.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(462, 167).addBox(-10.3F, -0.25F, -0.25F, 20.6F, 0.5F, 0.5F, SWEDU), PartPose.offsetAndRotation(15.6475F, -32.7074F, -19.7F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(284, 168).addBox(-10.3F, -0.25F, -0.25F, 20.6F, 0.5F, 0.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(-15.6475F, -32.7074F, -19.7F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(103, 161).addBox(-9.7F, -0.3F, -0.3F, 19.4F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.8293F, -45.0149F, -18.9F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(143, 161).addBox(-9.7F, -0.3F, -0.3F, 19.4F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.8293F, -45.0149F, -18.9F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(506, 0).addBox(-0.4F, -13.2F, -0.3F, 0.8F, 12.6F, 0.6F, NSWED), PartPose.offsetAndRotation(0.0F, -31.8F, -31.6F, 0.2059F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(462, 168).addBox(-2.0785F, -0.22F, -0.22F, 4.1569F, 0.44F, 0.44F, NSEDU), PartPose.offsetAndRotation(17.0F, -25.4F, -46.0F, -1.5708F, -0.1937F, 1.7682F));
        trim_detail.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(183, 161).addBox(-9.0022F, -0.3F, -0.3F, 18.0044F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(16.7F, -28.0F, -30.2F, -1.5708F, 0.0222F, 1.5708F));
        trim_detail.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(222, 163).addBox(-6.0F, -0.3F, -0.3F, 12.0F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(16.6F, -24.0F, -10.4F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(264, 85).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, 0.5236F));
        trim_detail.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(267, 85).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(270, 85).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, 2.618F));
        trim_detail.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(273, 85).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, -2.618F));
    }

    private static void trim3(PartDefinition root) {
        PartDefinition trim_detail = root.getChild("trim").getChild("detail");
        trim_detail.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(276, 85).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(279, 85).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, -0.5236F));
        trim_detail.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(472, 168).addBox(-2.0785F, -0.22F, -0.22F, 4.1569F, 0.44F, 0.44F, NSEDU), PartPose.offsetAndRotation(-17.0F, -25.4F, -46.0F, -1.5708F, -0.1937F, 1.3734F));
        trim_detail.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(221, 161).addBox(-9.0022F, -0.3F, -0.3F, 18.0044F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-16.7F, -28.0F, -30.2F, -1.5708F, 0.0222F, 1.5708F));
        trim_detail.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(248, 163).addBox(-6.0F, -0.3F, -0.3F, 12.0F, 0.6F, 0.6F, SWEDU), PartPose.offsetAndRotation(-16.6F, -24.0F, -10.4F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(282, 85).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(-5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, 0.5236F));
        trim_detail.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(285, 85).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(-5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(288, 85).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(-5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, 2.618F));
        trim_detail.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(291, 85).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(-5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, -2.618F));
        trim_detail.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(294, 85).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(-5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(297, 85).addBox(-0.3175F, -3.0F, -0.55F, 0.6351F, 6.0F, 0.55F, N), PartPose.offsetAndRotation(-5.0F, -48.2F, -17.0F, -1.5708F, 0.0F, -0.5236F));
        trim_detail.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(126, 167).addBox(-15.8F, -29.15F, -15.87F, 2.2F, 1.1F, 0.08F, N)
            .texOffs(505, 167).addBox(-16.0F, -29.05F, -16.4F, 2.8F, 0.5F, 0.45F, NWEDU)
            .texOffs(131, 167).addBox(-15.8F, -29.15F, 15.83F, 2.2F, 1.1F, 0.08F, SU)
            .texOffs(482, 168).addBox(-16.0F, -29.05F, 15.95F, 2.8F, 0.5F, 0.45F, SWEDU)
            .texOffs(418, 163).addBox(47.2F, -54.1F, -5.75F, 10.2F, 0.9F, 0.7F, CubeDeformation.NONE)
            .texOffs(440, 163).addBox(47.2F, -54.1F, 5.05F, 10.2F, 0.9F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(327, 165).addBox(-1.8248F, -0.3F, -0.3F, 3.6497F, 0.6F, 0.6F, NSDU), PartPose.offsetAndRotation(17.6F, -30.54F, -27.9F, -3.1416F, -0.1651F, 3.1416F));
        trim_detail.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(336, 165).addBox(-1.8248F, -0.3F, -0.3F, 3.6497F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(17.6F, -37.8F, -27.9F, -3.1416F, -0.1651F, 3.1416F));
        trim_detail.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(345, 165).addBox(-1.8248F, -0.3F, -0.3F, 3.6497F, 0.6F, 0.6F, NSDU), PartPose.offsetAndRotation(-17.6F, -30.54F, -27.9F, 0.0F, -0.1651F, 0.0F));
        trim_detail.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(354, 165).addBox(-1.8248F, -0.3F, -0.3F, 3.6497F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(-17.6F, -37.8F, -27.9F, 0.0F, -0.1651F, 0.0F));
        trim_detail.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(395, 154).addBox(-11.4F, 18.0F, -47.8F, 1.4F, 2.0F, 1.0F, WEDU)
            .texOffs(400, 154).addBox(10.0F, 18.0F, -47.8F, 1.4F, 2.0F, 1.0F, WEDU)
            .texOffs(480, 70).addBox(-14.6F, 17.2F, -22.8F, 1.2F, 6.6F, 0.8F, NEU)
            .texOffs(484, 70).addBox(13.4F, 17.2F, -22.8F, 1.2F, 6.6F, 0.8F, NW), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(366, 168).addBox(-5.8138F, -0.18F, -0.18F, 11.6276F, 0.36F, 0.36F, NSWDU), PartPose.offsetAndRotation(-13.4F, -52.2F, -11.0F, -1.5708F, 0.0689F, 1.5708F));
        trim_detail.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(428, 168).addBox(-4.3186F, -0.18F, -0.18F, 8.6371F, 0.36F, 0.36F, NSWDU), PartPose.offsetAndRotation(13.4F, -50.7F, -11.0F, -1.5708F, 0.0928F, 1.5708F));
        trim_detail.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(33, 157).addBox(-19.0F, -1.0F, -0.4142F, 38.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-16.6F, -32.0F, -5.8F, -1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(111, 157).addBox(-19.0F, -1.0F, -0.4142F, 38.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-16.6F, -32.0F, -5.8F, -0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(189, 157).addBox(-19.0F, -1.0F, -0.4142F, 38.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-16.6F, -32.0F, -5.8F, 0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(267, 157).addBox(-19.0F, -1.0F, -0.4142F, 38.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-16.6F, -32.0F, -5.8F, 1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(345, 157).addBox(-19.0F, -1.0F, -0.4142F, 38.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-16.6F, -32.0F, -5.8F, 1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(423, 157).addBox(-19.0F, -1.0F, -0.4142F, 38.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-16.6F, -32.0F, -5.8F, 2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(0, 159).addBox(-19.0F, -1.0F, -0.4142F, 38.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-16.6F, -32.0F, -5.8F, -2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(78, 159).addBox(-19.0F, -1.0F, -0.4142F, 38.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-16.6F, -32.0F, -5.8F, -1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(180, 154).addBox(-1.1F, -1.1F, -0.4556F, 2.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-16.6F, -51.8733F, -5.5823F, -1.1781F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(187, 154).addBox(-1.1F, -1.1F, -0.4556F, 2.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-16.6F, -51.8733F, -5.5823F, -0.3927F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(194, 154).addBox(-1.1F, -1.1F, -0.4556F, 2.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-16.6F, -51.8733F, -5.5823F, 0.3927F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(201, 154).addBox(-1.1F, -1.1F, -0.4556F, 2.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-16.6F, -51.8733F, -5.5823F, 1.1781F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(208, 154).addBox(-1.1F, -1.1F, -0.4556F, 2.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-16.6F, -51.8733F, -5.5823F, 1.9635F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(215, 154).addBox(-1.1F, -1.1F, -0.4556F, 2.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-16.6F, -51.8733F, -5.5823F, 2.7489F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(222, 154).addBox(-1.1F, -1.1F, -0.4556F, 2.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-16.6F, -51.8733F, -5.5823F, -2.7489F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(229, 154).addBox(-1.1F, -1.1F, -0.4556F, 2.2F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-16.6F, -51.8733F, -5.5823F, -1.9635F, 0.2443F, 1.5708F));
        trim_detail.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(136, 167).addBox(-17.2F, -53.08F, -6.4F, 1.2F, 0.28F, 1.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -0.1118F, -12.5103F, -0.2443F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(86, 145).addBox(-44.0F, -0.55F, -0.55F, 88.0F, 1.1F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -9.0F, 2.0F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(149, 167).addBox(-0.3728F, -0.9F, -0.4F, 0.7456F, 0.9F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -13.8F, -7.4F, -1.5708F, 0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(153, 167).addBox(-0.3728F, -0.9F, -0.4F, 0.7456F, 0.9F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -13.8F, -7.4F, -1.5708F, 1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(157, 167).addBox(-0.3728F, -0.9F, -0.4F, 0.7456F, 0.9F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -13.8F, -7.4F, 1.5708F, 1.1781F, 3.1416F));
        trim_detail.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(161, 167).addBox(-0.3728F, -0.9F, -0.4F, 0.7456F, 0.9F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -13.8F, -7.4F, 1.5708F, 0.3927F, 3.1416F));
        trim_detail.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(165, 167).addBox(-0.3728F, -0.9F, -0.4F, 0.7456F, 0.9F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -13.8F, -7.4F, 1.5708F, -0.3927F, -3.1416F));
        trim_detail.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(169, 167).addBox(-0.3728F, -0.9F, -0.4F, 0.7456F, 0.9F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -13.8F, -7.4F, 1.5708F, -1.1781F, -3.1416F));
        trim_detail.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(173, 167).addBox(-0.3728F, -0.9F, -0.4F, 0.7456F, 0.9F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -13.8F, -7.4F, -1.5708F, -1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(177, 167).addBox(-0.3728F, -0.9F, -0.4F, 0.7456F, 0.9F, 0.8F, D), PartPose.offsetAndRotation(13.6F, -13.8F, -7.4F, -1.5708F, -0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(379, 165).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, 0.4174F, -0.131F, 0.2864F));
        trim_detail.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(379, 165).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, 0.2675F, -0.3489F, 0.8951F));
        trim_detail.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(379, 165).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(379, 165).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, -0.2675F, -0.3489F, 2.2465F));
        trim_detail.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(379, 165).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, SU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, -0.4174F, -0.131F, 2.8552F));
        trim_detail.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(379, 165).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, -0.4174F, 0.131F, -2.8552F));
        trim_detail.addOrReplaceChild("r394", CubeListBuilder.create()
            .texOffs(379, 165).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, -0.2675F, 0.3489F, -2.2465F));
        trim_detail.addOrReplaceChild("r395", CubeListBuilder.create()
            .texOffs(379, 165).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r396", CubeListBuilder.create()
            .texOffs(379, 165).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, 0.2675F, 0.3489F, -0.8951F));
        trim_detail.addOrReplaceChild("r397", CubeListBuilder.create()
            .texOffs(379, 165).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(8.0F, -30.6F, -24.0F, 0.4174F, 0.131F, -0.2864F));
        trim_detail.addOrReplaceChild("r398", CubeListBuilder.create()
            .texOffs(84, 142).addBox(7.65F, -34.1F, -24.12F, 0.7F, 3.1F, 0.24F, NSWE), PartPose.offsetAndRotation(-22.6F, -47.9933F, -5.6296F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r399", CubeListBuilder.create()
            .texOffs(84, 142).addBox(7.65F, -34.1F, -24.12F, 0.7F, 3.1F, 0.24F, NSE), PartPose.offsetAndRotation(38.6F, -33.4924F, 1.1323F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r400", CubeListBuilder.create()
            .texOffs(84, 142).addBox(7.65F, -34.1F, -24.12F, 0.7F, 3.1F, 0.24F, SWE), PartPose.offsetAndRotation(16.0F, -68.4759F, -15.1807F, -0.4363F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r401", CubeListBuilder.create()
            .texOffs(307, 165).addBox(-28.0F, -31.1F, -8.5F, 3.7F, 1.0F, 1.0F, NSD), PartPose.offsetAndRotation(0.0F, -13.0098F, 10.6835F, 1.5708F, -1.1345F, -1.5708F));
        trim_detail.addOrReplaceChild("r402", CubeListBuilder.create()
            .texOffs(507, 168).addBox(8.4F, -30.75F, -25.6F, 2.0F, 0.25F, 0.3F, SED)
            .texOffs(78, 169).addBox(5.6F, -30.75F, -25.6F, 2.0F, 0.25F, 0.3F, SWD), PartPose.offsetAndRotation(0.0F, -13.0098F, 10.6835F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r403", CubeListBuilder.create()
            .texOffs(265, 167).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(9.6F, -18.4F, -29.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r404", CubeListBuilder.create()
            .texOffs(268, 167).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWD), PartPose.offsetAndRotation(8.0F, -18.4F, -29.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r405", CubeListBuilder.create()
            .texOffs(271, 167).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(6.4F, -18.4F, -29.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r406", CubeListBuilder.create()
            .texOffs(446, 168).addBox(-3.6069F, -0.25F, -0.25F, 7.2139F, 0.5F, 0.5F, NSDU), PartPose.offsetAndRotation(-3.0F, -25.9F, -23.6F, 1.3178F, 0.5225F, 1.4425F));
        trim_detail.addOrReplaceChild("r407", CubeListBuilder.create()
            .texOffs(497, 163).addBox(5.0F, -37.7F, -15.5F, 6.0F, 0.7F, 1.1F, NSWED)
            .texOffs(274, 167).addBox(8.9F, -39.0F, -15.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(276, 167).addBox(6.7F, -39.0F, -15.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(509, 36).addBox(11.7F, -37.5F, -14.3F, 0.8F, 9.5F, 0.15F, NSWED)
            .texOffs(149, 165).addBox(-11.0F, -37.7F, -15.5F, 6.0F, 0.7F, 1.1F, NSWED)
            .texOffs(278, 167).addBox(-7.1F, -39.0F, -15.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(280, 167).addBox(-9.3F, -39.0F, -15.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(347, 42).addBox(-12.5F, -37.5F, -14.3F, 0.8F, 9.5F, 0.15F, NSWED), PartPose.offsetAndRotation(0.0F, 2.6052F, -5.6131F, -0.2094F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r408", CubeListBuilder.create()
            .texOffs(445, 145).addBox(-7.4993F, -0.6F, -0.6F, 14.9987F, 1.2F, 1.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(6.8F, -42.4F, 50.4F, -1.5708F, 0.27F, 1.3191F));
        trim_detail.addOrReplaceChild("r409", CubeListBuilder.create()
            .texOffs(478, 145).addBox(-7.4993F, -0.6F, -0.6F, 14.9987F, 1.2F, 1.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(-6.8F, -42.4F, 50.4F, -1.5708F, 0.27F, 1.8225F));
        trim_detail.addOrReplaceChild("r410", CubeListBuilder.create()
            .texOffs(493, 159).addBox(-4.0F, -31.0F, 60.0F, 8.0F, 0.6F, 1.2F, CubeDeformation.NONE)
            .texOffs(386, 148).addBox(-4.0F, -31.0F, 69.8F, 8.0F, 0.6F, 1.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -24.3236F, -8.4335F, -0.4189F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r411", CubeListBuilder.create()
            .texOffs(420, 151).addBox(-1.9313F, -0.55F, -0.55F, 3.8626F, 1.1F, 1.1F, SW), PartPose.offsetAndRotation(0.0F, -26.8F, 61.1F, -1.5708F, 0.3709F, 1.5708F));
        trim_detail.addOrReplaceChild("r412", CubeListBuilder.create()
            .texOffs(156, 159).addBox(-17.4F, -0.35F, -0.35F, 34.8F, 0.7F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(-12.6F, -33.0F, 52.4F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r413", CubeListBuilder.create()
            .texOffs(228, 159).addBox(-17.4F, -0.35F, -0.35F, 34.8F, 0.7F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(-17.2F, -33.0F, 52.4F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r414", CubeListBuilder.create()
            .texOffs(117, 165).addBox(-3.5F, -0.3F, -0.3F, 7.0F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-17.4F, -49.9F, 48.8F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r415", CubeListBuilder.create()
            .texOffs(133, 165).addBox(-3.5F, -0.3F, -0.3F, 7.0F, 0.6F, 0.6F, NSWDU), PartPose.offsetAndRotation(-17.4F, -49.9F, 53.0F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r416", CubeListBuilder.create()
            .texOffs(317, 165).addBox(-2.1F, -0.3F, -0.3F, 4.2F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-17.4F, -53.4F, 50.9F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r417", CubeListBuilder.create()
            .texOffs(20, 142).addBox(-0.6431F, -2.4F, -0.5F, 1.2862F, 2.4F, 1.0F, D), PartPose.offsetAndRotation(13.0F, -38.9F, -2.6F, -1.5708F, 0.2618F, 0.0F));
        trim_detail.addOrReplaceChild("r418", CubeListBuilder.create()
            .texOffs(25, 142).addBox(-0.6431F, -2.4F, -0.5F, 1.2862F, 2.4F, 1.0F, D), PartPose.offsetAndRotation(13.0F, -38.9F, -2.6F, -1.5708F, 0.7854F, 0.0F));
        trim_detail.addOrReplaceChild("r419", CubeListBuilder.create()
            .texOffs(30, 142).addBox(-0.6431F, -2.4F, -0.5F, 1.2862F, 2.4F, 1.0F, D), PartPose.offsetAndRotation(13.0F, -38.9F, -2.6F, -1.5708F, 1.309F, 0.0F));
        trim_detail.addOrReplaceChild("r420", CubeListBuilder.create()
            .texOffs(35, 142).addBox(-0.6431F, -2.4F, -0.5F, 1.2862F, 2.4F, 1.0F, D), PartPose.offsetAndRotation(13.0F, -38.9F, -2.6F, 1.5708F, 1.309F, 3.1416F));
        trim_detail.addOrReplaceChild("r421", CubeListBuilder.create()
            .texOffs(40, 142).addBox(-0.6431F, -2.4F, -0.5F, 1.2862F, 2.4F, 1.0F, D), PartPose.offsetAndRotation(13.0F, -38.9F, -2.6F, 1.5708F, 0.7854F, 3.1416F));
        trim_detail.addOrReplaceChild("r422", CubeListBuilder.create()
            .texOffs(45, 142).addBox(-0.6431F, -2.4F, -0.5F, 1.2862F, 2.4F, 1.0F, D), PartPose.offsetAndRotation(13.0F, -38.9F, -2.6F, 1.5708F, 0.2618F, 3.1416F));
        trim_detail.addOrReplaceChild("r423", CubeListBuilder.create()
            .texOffs(50, 142).addBox(-0.6431F, -2.4F, -0.5F, 1.2862F, 2.4F, 1.0F, D), PartPose.offsetAndRotation(13.0F, -38.9F, -2.6F, 1.5708F, -0.2618F, -3.1416F));
        trim_detail.addOrReplaceChild("r424", CubeListBuilder.create()
            .texOffs(55, 142).addBox(-0.6431F, -2.4F, -0.5F, 1.2862F, 2.4F, 1.0F, D), PartPose.offsetAndRotation(13.0F, -38.9F, -2.6F, 1.5708F, -0.7854F, -3.1416F));
        trim_detail.addOrReplaceChild("r425", CubeListBuilder.create()
            .texOffs(60, 142).addBox(-0.6431F, -2.4F, -0.5F, 1.2862F, 2.4F, 1.0F, D), PartPose.offsetAndRotation(13.0F, -38.9F, -2.6F, 1.5708F, -1.309F, -3.1416F));
        trim_detail.addOrReplaceChild("r426", CubeListBuilder.create()
            .texOffs(65, 142).addBox(-0.6431F, -2.4F, -0.5F, 1.2862F, 2.4F, 1.0F, D), PartPose.offsetAndRotation(13.0F, -38.9F, -2.6F, -1.5708F, -1.309F, 0.0F));
        trim_detail.addOrReplaceChild("r427", CubeListBuilder.create()
            .texOffs(70, 142).addBox(-0.6431F, -2.4F, -0.5F, 1.2862F, 2.4F, 1.0F, D), PartPose.offsetAndRotation(13.0F, -38.9F, -2.6F, -1.5708F, -0.7854F, 0.0F));
        trim_detail.addOrReplaceChild("r428", CubeListBuilder.create()
            .texOffs(75, 142).addBox(-0.6431F, -2.4F, -0.5F, 1.2862F, 2.4F, 1.0F, D), PartPose.offsetAndRotation(13.0F, -38.9F, -2.6F, -1.5708F, -0.2618F, 0.0F));
        trim_detail.addOrReplaceChild("r429", CubeListBuilder.create()
            .texOffs(236, 154).addBox(-0.9098F, -2.8F, -0.7F, 1.8196F, 1.2F, 1.4F, NSDU), PartPose.offsetAndRotation(17.2F, -27.4F, -2.6F, -1.5708F, -1.2566F, 1.5708F));
        trim_detail.addOrReplaceChild("r430", CubeListBuilder.create()
            .texOffs(236, 154).addBox(-0.9098F, -2.8F, -0.7F, 1.8196F, 1.2F, 1.4F, NSDU), PartPose.offsetAndRotation(17.2F, -27.4F, -2.6F, -1.5708F, -0.6283F, 1.5708F));
        trim_detail.addOrReplaceChild("r431", CubeListBuilder.create()
            .texOffs(236, 154).addBox(-0.9098F, -2.8F, -0.7F, 1.8196F, 1.2F, 1.4F, NSDU), PartPose.offsetAndRotation(17.2F, -27.4F, -2.6F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r432", CubeListBuilder.create()
            .texOffs(236, 154).addBox(-0.9098F, -2.8F, -0.7F, 1.8196F, 1.2F, 1.4F, NSDU), PartPose.offsetAndRotation(17.2F, -27.4F, -2.6F, -1.5708F, 0.6283F, 1.5708F));
        trim_detail.addOrReplaceChild("r433", CubeListBuilder.create()
            .texOffs(236, 154).addBox(-0.9098F, -2.8F, -0.7F, 1.8196F, 1.2F, 1.4F, NSDU), PartPose.offsetAndRotation(17.2F, -27.4F, -2.6F, -1.5708F, 1.2566F, 1.5708F));
        trim_detail.addOrReplaceChild("r434", CubeListBuilder.create()
            .texOffs(236, 154).addBox(-0.9098F, -2.8F, -0.7F, 1.8196F, 1.2F, 1.4F, NDU), PartPose.offsetAndRotation(17.2F, -27.4F, -2.6F, 1.5708F, 1.2566F, -1.5708F));
        trim_detail.addOrReplaceChild("r435", CubeListBuilder.create()
            .texOffs(236, 154).addBox(-0.9098F, -2.8F, -0.7F, 1.8196F, 1.2F, 1.4F, NDU), PartPose.offsetAndRotation(17.2F, -27.4F, -2.6F, 1.5708F, 0.6283F, -1.5708F));
        trim_detail.addOrReplaceChild("r436", CubeListBuilder.create()
            .texOffs(236, 154).addBox(-0.9098F, -2.8F, -0.7F, 1.8196F, 1.2F, 1.4F, NDU), PartPose.offsetAndRotation(17.2F, -27.4F, -2.6F, 1.5708F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r437", CubeListBuilder.create()
            .texOffs(236, 154).addBox(-0.9098F, -2.8F, -0.7F, 1.8196F, 1.2F, 1.4F, NDU), PartPose.offsetAndRotation(17.2F, -27.4F, -2.6F, 1.5708F, -0.6283F, -1.5708F));
        trim_detail.addOrReplaceChild("r438", CubeListBuilder.create()
            .texOffs(236, 154).addBox(-0.9098F, -2.8F, -0.7F, 1.8196F, 1.2F, 1.4F, NDU), PartPose.offsetAndRotation(17.2F, -27.4F, -2.6F, 1.5708F, -1.2566F, -1.5708F));
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create()
            .texOffs(336, 103).addBox(12.8F, -19.7F, -54.1F, 3.8F, 4.5F, 0.7F, NWEDU)
            .texOffs(482, 151).addBox(10.0F, -10.6F, -58.8F, 3.2F, 2.2F, 0.6F, NWEDU)
            .texOffs(346, 103).addBox(-16.6F, -19.7F, -54.1F, 3.8F, 4.5F, 0.7F, NWEDU)
            .texOffs(490, 151).addBox(-13.2F, -10.6F, -58.8F, 3.2F, 2.2F, 0.6F, NWEDU)
            .texOffs(389, 141).addBox(9.1F, -47.9F, -28.5F, 1.8F, 1.3F, 2.1F, CubeDeformation.NONE)
            .texOffs(397, 141).addBox(4.1F, -47.9F, -28.5F, 1.8F, 1.3F, 2.1F, CubeDeformation.NONE)
            .texOffs(405, 141).addBox(-0.9F, -47.9F, -28.5F, 1.8F, 1.3F, 2.1F, CubeDeformation.NONE)
            .texOffs(413, 141).addBox(-5.9F, -47.9F, -28.5F, 1.8F, 1.3F, 2.1F, CubeDeformation.NONE)
            .texOffs(421, 141).addBox(-10.9F, -47.9F, -28.5F, 1.8F, 1.3F, 2.1F, CubeDeformation.NONE)
            .texOffs(192, 151).addBox(5.4F, -34.3F, -27.05F, 5.2F, 2.4F, 0.4F, SWE)
            .texOffs(358, 141).addBox(-2.3F, -33.9F, -27.4F, 4.6F, 2.9F, 0.5F, NSWED)
            .texOffs(503, 141).addBox(13.72F, -15.4F, 60.0F, 1.56F, 3.4F, 0.5F, SWEDU)
            .texOffs(0, 142).addBox(11.92F, -15.4F, 60.0F, 1.56F, 3.4F, 0.5F, SWEDU)
            .texOffs(5, 142).addBox(-13.48F, -15.4F, 60.0F, 1.56F, 3.4F, 0.5F, SWEDU)
            .texOffs(10, 142).addBox(-15.28F, -15.4F, 60.0F, 1.56F, 3.4F, 0.5F, SWEDU), PartPose.offset(0.0F, 24.0F, 0.0F));
        lights.addOrReplaceChild("r439", CubeListBuilder.create()
            .texOffs(394, 70).addBox(8.12F, 16.4F, -50.8F, 3.76F, 5.2F, 2.2F, NWEDU)
            .texOffs(407, 70).addBox(4.12F, 16.4F, -50.8F, 3.76F, 5.2F, 2.2F, NWEDU)
            .texOffs(420, 70).addBox(0.12F, 16.4F, -50.8F, 3.76F, 5.2F, 2.2F, NWEDU)
            .texOffs(433, 70).addBox(-3.88F, 16.4F, -50.8F, 3.76F, 5.2F, 2.2F, NWEDU)
            .texOffs(446, 70).addBox(-7.88F, 16.4F, -50.8F, 3.76F, 5.2F, 2.2F, NWEDU)
            .texOffs(459, 70).addBox(-11.88F, 16.4F, -50.8F, 3.76F, 5.2F, 2.2F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        PartDefinition lights_detail = lights.addOrReplaceChild("detail", CubeListBuilder.create(), PartPose.ZERO);
        lights_detail.addOrReplaceChild("r440", CubeListBuilder.create()
            .texOffs(363, 165).addBox(-47.4F, -20.6F, -18.3F, 3.0F, 1.2F, 0.65F, CubeDeformation.NONE)
            .texOffs(371, 165).addBox(-47.4F, -20.6F, 17.7F, 3.0F, 1.2F, 0.65F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
    }

    private static void signalL(PartDefinition root) {
        root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(336, 141).addBox(12.67F, -14.93F, -54.18F, 4.06F, 2.46F, 0.91F, CubeDeformation.NONE)
            .texOffs(461, 128).addBox(15.39F, -15.53F, 59.87F, 1.82F, 3.66F, 0.76F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void signalR(PartDefinition root) {
        root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(347, 141).addBox(-16.73F, -14.93F, -54.18F, 4.06F, 2.46F, 0.91F, CubeDeformation.NONE)
            .texOffs(467, 128).addBox(-17.21F, -15.53F, 59.87F, 1.82F, 3.66F, 0.76F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void wheelFl(PartDefinition root) {
        PartDefinition wheel_fl = root.addOrReplaceChild("wheel_fl", CubeListBuilder.create()
            .texOffs(510, 165).addBox(1.8172F, -1.6955F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(510, 165).addBox(1.8172F, -0.8499F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(510, 165).addBox(1.8172F, 0.3459F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(510, 165).addBox(1.8172F, 1.1915F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(510, 165).addBox(1.8172F, 1.1915F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(510, 165).addBox(1.8172F, 0.3459F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(510, 165).addBox(1.8172F, -0.8499F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(510, 165).addBox(1.8172F, -1.6955F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offset(14.5F, 17.0F, -38.0F));
        wheel_fl.addOrReplaceChild("r441", CubeListBuilder.create()
            .texOffs(356, 103).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_fl.addOrReplaceChild("r442", CubeListBuilder.create()
            .texOffs(356, 103).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_fl.addOrReplaceChild("r443", CubeListBuilder.create()
            .texOffs(356, 103).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r444", CubeListBuilder.create()
            .texOffs(356, 103).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_fl.addOrReplaceChild("r445", CubeListBuilder.create()
            .texOffs(356, 103).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_fl.addOrReplaceChild("r446", CubeListBuilder.create()
            .texOffs(356, 103).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_fl.addOrReplaceChild("r447", CubeListBuilder.create()
            .texOffs(356, 103).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_fl.addOrReplaceChild("r448", CubeListBuilder.create()
            .texOffs(356, 103).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r449", CubeListBuilder.create()
            .texOffs(356, 103).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_fl.addOrReplaceChild("r450", CubeListBuilder.create()
            .texOffs(356, 103).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_fl.addOrReplaceChild("r451", CubeListBuilder.create()
            .texOffs(356, 103).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_fl.addOrReplaceChild("r452", CubeListBuilder.create()
            .texOffs(356, 103).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_fl.addOrReplaceChild("r453", CubeListBuilder.create()
            .texOffs(356, 103).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r454", CubeListBuilder.create()
            .texOffs(356, 103).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_fl.addOrReplaceChild("r455", CubeListBuilder.create()
            .texOffs(356, 103).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_fl.addOrReplaceChild("r456", CubeListBuilder.create()
            .texOffs(356, 103).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_fl.addOrReplaceChild("r457", CubeListBuilder.create()
            .texOffs(356, 103).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_fl.addOrReplaceChild("r458", CubeListBuilder.create()
            .texOffs(356, 103).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r459", CubeListBuilder.create()
            .texOffs(356, 103).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_fl.addOrReplaceChild("r460", CubeListBuilder.create()
            .texOffs(356, 103).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_fl.addOrReplaceChild("r461", CubeListBuilder.create()
            .texOffs(478, 0).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(2.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r462", CubeListBuilder.create()
            .texOffs(478, 14).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-2.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r463", CubeListBuilder.create()
            .texOffs(425, 154).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r464", CubeListBuilder.create()
            .texOffs(425, 154).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r465", CubeListBuilder.create()
            .texOffs(425, 154).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r466", CubeListBuilder.create()
            .texOffs(425, 154).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r467", CubeListBuilder.create()
            .texOffs(425, 154).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r468", CubeListBuilder.create()
            .texOffs(425, 154).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r469", CubeListBuilder.create()
            .texOffs(425, 154).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r470", CubeListBuilder.create()
            .texOffs(425, 154).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r471", CubeListBuilder.create()
            .texOffs(425, 154).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r472", CubeListBuilder.create()
            .texOffs(425, 154).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r473", CubeListBuilder.create()
            .texOffs(425, 154).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r474", CubeListBuilder.create()
            .texOffs(425, 154).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r475", CubeListBuilder.create()
            .texOffs(425, 154).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r476", CubeListBuilder.create()
            .texOffs(425, 154).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r477", CubeListBuilder.create()
            .texOffs(425, 154).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r478", CubeListBuilder.create()
            .texOffs(425, 154).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r479", CubeListBuilder.create()
            .texOffs(296, 61).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(1.8672F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r480", CubeListBuilder.create()
            .texOffs(332, 61).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(0.7672F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r481", CubeListBuilder.create()
            .texOffs(430, 154).addBox(-38.868F, -7.868F, -16.6472F, 1.736F, 1.736F, 0.48F, NWEDU), PartPose.offsetAndRotation(-14.5F, 7.0F, 38.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r482", CubeListBuilder.create()
            .texOffs(25, 155).addBox(-0.38F, -0.6076F, -0.6076F, 0.4F, 1.2152F, 1.2152F, NEDU), PartPose.offsetAndRotation(2.1472F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelFr(PartDefinition root) {
        PartDefinition wheel_fr = root.addOrReplaceChild("wheel_fr", CubeListBuilder.create(), PartPose.offset(-14.5F, 17.0F, -38.0F));
        wheel_fr.addOrReplaceChild("r483", CubeListBuilder.create()
            .texOffs(356, 103).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_fr.addOrReplaceChild("r484", CubeListBuilder.create()
            .texOffs(356, 103).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_fr.addOrReplaceChild("r485", CubeListBuilder.create()
            .texOffs(356, 103).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r486", CubeListBuilder.create()
            .texOffs(356, 103).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_fr.addOrReplaceChild("r487", CubeListBuilder.create()
            .texOffs(356, 103).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_fr.addOrReplaceChild("r488", CubeListBuilder.create()
            .texOffs(356, 103).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_fr.addOrReplaceChild("r489", CubeListBuilder.create()
            .texOffs(356, 103).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_fr.addOrReplaceChild("r490", CubeListBuilder.create()
            .texOffs(356, 103).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r491", CubeListBuilder.create()
            .texOffs(356, 103).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_fr.addOrReplaceChild("r492", CubeListBuilder.create()
            .texOffs(356, 103).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_fr.addOrReplaceChild("r493", CubeListBuilder.create()
            .texOffs(356, 103).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_fr.addOrReplaceChild("r494", CubeListBuilder.create()
            .texOffs(356, 103).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_fr.addOrReplaceChild("r495", CubeListBuilder.create()
            .texOffs(356, 103).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r496", CubeListBuilder.create()
            .texOffs(356, 103).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_fr.addOrReplaceChild("r497", CubeListBuilder.create()
            .texOffs(356, 103).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_fr.addOrReplaceChild("r498", CubeListBuilder.create()
            .texOffs(356, 103).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_fr.addOrReplaceChild("r499", CubeListBuilder.create()
            .texOffs(356, 103).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_fr.addOrReplaceChild("r500", CubeListBuilder.create()
            .texOffs(356, 103).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r501", CubeListBuilder.create()
            .texOffs(356, 103).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_fr.addOrReplaceChild("r502", CubeListBuilder.create()
            .texOffs(356, 103).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_fr.addOrReplaceChild("r503", CubeListBuilder.create()
            .texOffs(478, 0).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-2.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r504", CubeListBuilder.create()
            .texOffs(478, 14).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(2.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r505", CubeListBuilder.create()
            .texOffs(425, 154).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r506", CubeListBuilder.create()
            .texOffs(425, 154).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r507", CubeListBuilder.create()
            .texOffs(425, 154).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r508", CubeListBuilder.create()
            .texOffs(425, 154).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r509", CubeListBuilder.create()
            .texOffs(425, 154).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r510", CubeListBuilder.create()
            .texOffs(425, 154).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r511", CubeListBuilder.create()
            .texOffs(425, 154).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r512", CubeListBuilder.create()
            .texOffs(425, 154).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r513", CubeListBuilder.create()
            .texOffs(425, 154).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r514", CubeListBuilder.create()
            .texOffs(425, 154).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r515", CubeListBuilder.create()
            .texOffs(425, 154).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r516", CubeListBuilder.create()
            .texOffs(425, 154).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r517", CubeListBuilder.create()
            .texOffs(425, 154).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r518", CubeListBuilder.create()
            .texOffs(425, 154).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r519", CubeListBuilder.create()
            .texOffs(425, 154).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r520", CubeListBuilder.create()
            .texOffs(425, 154).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r521", CubeListBuilder.create()
            .texOffs(296, 61).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8672F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r522", CubeListBuilder.create()
            .texOffs(332, 61).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(-0.7672F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r523", CubeListBuilder.create()
            .texOffs(430, 154).addBox(-0.868F, -0.868F, -2.1472F, 1.736F, 1.736F, 0.48F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r524", CubeListBuilder.create()
            .texOffs(25, 155).addBox(-0.38F, -0.6076F, -0.6076F, 0.4F, 1.2152F, 1.2152F, NEDU), PartPose.offsetAndRotation(-2.1472F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r525", CubeListBuilder.create()
            .texOffs(510, 165).addBox(1.8172F, -1.6955F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(510, 165).addBox(1.8172F, -0.8499F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(510, 165).addBox(1.8172F, 0.3459F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(510, 165).addBox(1.8172F, 1.1915F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(510, 165).addBox(1.8172F, 1.1915F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(510, 165).addBox(1.8172F, 0.3459F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(510, 165).addBox(1.8172F, -0.8499F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(510, 165).addBox(1.8172F, -1.6955F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
    }

    private static void wheelRl(PartDefinition root) {
        PartDefinition wheel_rl = root.addOrReplaceChild("wheel_rl", CubeListBuilder.create()
            .texOffs(282, 167).addBox(2.25F, -1.6955F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(282, 167).addBox(2.25F, -0.8499F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(282, 167).addBox(2.25F, 0.3459F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(282, 167).addBox(2.25F, 1.1915F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(282, 167).addBox(2.25F, 1.1915F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(282, 167).addBox(2.25F, 0.3459F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(282, 167).addBox(2.25F, -0.8499F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(282, 167).addBox(2.25F, -1.6955F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offset(13.5F, 17.0F, 26.0F));
        wheel_rl.addOrReplaceChild("r526", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r527", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r528", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r529", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r530", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r531", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r532", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r533", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r534", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r535", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r536", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r537", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r538", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r539", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r540", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r541", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r542", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r543", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r544", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r545", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r546", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r547", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r548", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r549", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r550", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r551", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r552", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r553", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r554", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r555", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r556", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r557", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r558", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r559", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r560", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r561", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r562", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r563", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r564", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r565", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r566", CubeListBuilder.create()
            .texOffs(250, 17).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-0.27F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r567", CubeListBuilder.create()
            .texOffs(250, 17).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(0.27F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r568", CubeListBuilder.create()
            .texOffs(250, 17).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(4.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r569", CubeListBuilder.create()
            .texOffs(135, 18).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-4.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r570", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r571", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r572", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r573", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r574", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r575", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r576", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r577", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r578", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r579", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r580", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r581", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r582", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r583", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r584", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r585", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r586", CubeListBuilder.create()
            .texOffs(314, 61).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(2.3F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r587", CubeListBuilder.create()
            .texOffs(485, 61).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(1.2F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r588", CubeListBuilder.create()
            .texOffs(450, 154).addBox(25.132F, -7.868F, -16.08F, 1.736F, 1.736F, 0.48F, NWEDU), PartPose.offsetAndRotation(-13.5F, 7.0F, -26.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r589", CubeListBuilder.create()
            .texOffs(29, 155).addBox(-0.38F, -0.6076F, -0.6076F, 0.4F, 1.2152F, 1.2152F, NEDU), PartPose.offsetAndRotation(2.58F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelRr(PartDefinition root) {
        PartDefinition wheel_rr = root.addOrReplaceChild("wheel_rr", CubeListBuilder.create(), PartPose.offset(-13.5F, 17.0F, 26.0F));
        wheel_rr.addOrReplaceChild("r590", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r591", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r592", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r593", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r594", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r595", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r596", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r597", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r598", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r599", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r600", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r601", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r602", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r603", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r604", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r605", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r606", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r607", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r608", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r609", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r610", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r611", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r612", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r613", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r614", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r615", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r616", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r617", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r618", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r619", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r620", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r621", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r622", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r623", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r624", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r625", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r626", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r627", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r628", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r629", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r630", CubeListBuilder.create()
            .texOffs(250, 17).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(0.27F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r631", CubeListBuilder.create()
            .texOffs(250, 17).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-0.27F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r632", CubeListBuilder.create()
            .texOffs(250, 17).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-4.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r633", CubeListBuilder.create()
            .texOffs(135, 18).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(4.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r634", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r635", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r636", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r637", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r638", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r639", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r640", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r641", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r642", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r643", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r644", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r645", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r646", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r647", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r648", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r649", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r650", CubeListBuilder.create()
            .texOffs(314, 61).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(-2.3F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r651", CubeListBuilder.create()
            .texOffs(485, 61).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(-1.2F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r652", CubeListBuilder.create()
            .texOffs(450, 154).addBox(-0.868F, -0.868F, -2.58F, 1.736F, 1.736F, 0.48F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r653", CubeListBuilder.create()
            .texOffs(29, 155).addBox(-0.38F, -0.6076F, -0.6076F, 0.4F, 1.2152F, 1.2152F, NEDU), PartPose.offsetAndRotation(-2.58F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r654", CubeListBuilder.create()
            .texOffs(282, 167).addBox(2.25F, -1.6955F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(282, 167).addBox(2.25F, -0.8499F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(282, 167).addBox(2.25F, 0.3459F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(282, 167).addBox(2.25F, 1.1915F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(282, 167).addBox(2.25F, 1.1915F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(282, 167).addBox(2.25F, 0.3459F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(282, 167).addBox(2.25F, -0.8499F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(282, 167).addBox(2.25F, -1.6955F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
    }

    private static void wheelRl2(PartDefinition root) {
        PartDefinition wheel_rl2 = root.addOrReplaceChild("wheel_rl2", CubeListBuilder.create()
            .texOffs(282, 167).addBox(2.25F, -1.6955F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(282, 167).addBox(2.25F, -0.8499F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(282, 167).addBox(2.25F, 0.3459F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(282, 167).addBox(2.25F, 1.1915F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(282, 167).addBox(2.25F, 1.1915F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(282, 167).addBox(2.25F, 0.3459F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(282, 167).addBox(2.25F, -0.8499F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(282, 167).addBox(2.25F, -1.6955F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offset(13.5F, 17.0F, 42.0F));
        wheel_rl2.addOrReplaceChild("r655", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r656", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r657", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r658", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r659", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r660", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r661", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r662", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r663", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r664", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r665", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r666", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r667", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r668", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r669", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r670", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r671", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r672", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r673", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r674", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r675", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r676", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r677", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r678", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r679", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r680", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r681", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r682", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r683", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r684", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r685", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r686", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r687", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r688", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r689", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r690", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r691", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r692", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r693", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r694", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r695", CubeListBuilder.create()
            .texOffs(250, 17).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-0.27F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl2.addOrReplaceChild("r696", CubeListBuilder.create()
            .texOffs(250, 17).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(0.27F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl2.addOrReplaceChild("r697", CubeListBuilder.create()
            .texOffs(250, 17).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(4.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl2.addOrReplaceChild("r698", CubeListBuilder.create()
            .texOffs(135, 18).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-4.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl2.addOrReplaceChild("r699", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r700", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r701", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r702", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r703", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r704", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r705", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r706", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_rl2.addOrReplaceChild("r707", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r708", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r709", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r710", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r711", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r712", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r713", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r714", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.92F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_rl2.addOrReplaceChild("r715", CubeListBuilder.create()
            .texOffs(314, 61).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(2.3F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl2.addOrReplaceChild("r716", CubeListBuilder.create()
            .texOffs(485, 61).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(1.2F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl2.addOrReplaceChild("r717", CubeListBuilder.create()
            .texOffs(450, 154).addBox(41.132F, -7.868F, -16.08F, 1.736F, 1.736F, 0.48F, NWEDU), PartPose.offsetAndRotation(-13.5F, 7.0F, -42.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl2.addOrReplaceChild("r718", CubeListBuilder.create()
            .texOffs(29, 155).addBox(-0.38F, -0.6076F, -0.6076F, 0.4F, 1.2152F, 1.2152F, NEDU), PartPose.offsetAndRotation(2.58F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelRr2(PartDefinition root) {
        PartDefinition wheel_rr2 = root.addOrReplaceChild("wheel_rr2", CubeListBuilder.create(), PartPose.offset(-13.5F, 17.0F, 42.0F));
        wheel_rr2.addOrReplaceChild("r719", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r720", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r721", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r722", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r723", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r724", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r725", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r726", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r727", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r728", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r729", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r730", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r731", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r732", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r733", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r734", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r735", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r736", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r737", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r738", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.375F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r739", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r740", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r741", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r742", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r743", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r744", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r745", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r746", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r747", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r748", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r749", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r750", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r751", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r752", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r753", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r754", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r755", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r756", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r757", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r758", CubeListBuilder.create()
            .texOffs(310, 128).addBox(-1.1087F, -1.825F, -7.0F, 2.2174F, 3.65F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.375F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r759", CubeListBuilder.create()
            .texOffs(250, 17).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(0.27F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr2.addOrReplaceChild("r760", CubeListBuilder.create()
            .texOffs(250, 17).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-0.27F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr2.addOrReplaceChild("r761", CubeListBuilder.create()
            .texOffs(250, 17).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-4.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr2.addOrReplaceChild("r762", CubeListBuilder.create()
            .texOffs(135, 18).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(4.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr2.addOrReplaceChild("r763", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r764", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r765", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r766", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r767", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r768", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r769", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r770", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_rr2.addOrReplaceChild("r771", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r772", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r773", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r774", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r775", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r776", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r777", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r778", CubeListBuilder.create()
            .texOffs(507, 133).addBox(-0.8732F, -1.7F, -4.39F, 1.7465F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.92F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_rr2.addOrReplaceChild("r779", CubeListBuilder.create()
            .texOffs(314, 61).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(-2.3F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr2.addOrReplaceChild("r780", CubeListBuilder.create()
            .texOffs(485, 61).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(-1.2F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr2.addOrReplaceChild("r781", CubeListBuilder.create()
            .texOffs(450, 154).addBox(-0.868F, -0.868F, -2.58F, 1.736F, 1.736F, 0.48F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr2.addOrReplaceChild("r782", CubeListBuilder.create()
            .texOffs(29, 155).addBox(-0.38F, -0.6076F, -0.6076F, 0.4F, 1.2152F, 1.2152F, NEDU), PartPose.offsetAndRotation(-2.58F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
        wheel_rr2.addOrReplaceChild("r783", CubeListBuilder.create()
            .texOffs(282, 167).addBox(2.25F, -1.6955F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(282, 167).addBox(2.25F, -0.8499F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(282, 167).addBox(2.25F, 0.3459F, 1.1915F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(282, 167).addBox(2.25F, 1.1915F, 0.3459F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(282, 167).addBox(2.25F, 1.1915F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(282, 167).addBox(2.25F, 0.3459F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(282, 167).addBox(2.25F, -0.8499F, -1.6955F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(282, 167).addBox(2.25F, -1.6955F, -0.8499F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
    }

    private static void drumMount(PartDefinition root) {
        PartDefinition drum_mount = root.addOrReplaceChild("drum_mount", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -11.0F, 24.0F, 0.1714F, 0.0F, 0.0F));
        PartDefinition drum = drum_mount.addOrReplaceChild("drum", CubeListBuilder.create()
            .texOffs(201, 167).addBox(-0.9755F, -4.9039F, 27.4F, 1.9509F, 1.5693F, 0.0F, N)
            .texOffs(233, 167).addBox(-0.9755F, 3.3347F, 27.4F, 1.9509F, 1.5693F, 0.0F, N), PartPose.offset(0.0F, 0.0F, 0.0F));
        drum.addOrReplaceChild("r784", CubeListBuilder.create()
            .texOffs(204, 151).addBox(-3.4629F, -1.3776F, 0.0F, 5.4F, 2.0665F, 0.0F, N), PartPose.offsetAndRotation(-3.2621F, -1.3512F, -25.6F, -3.1416F, 0.0F, -2.9452F));
        drum.addOrReplaceChild("r785", CubeListBuilder.create()
            .texOffs(144, 141).addBox(-2.9539F, -1.9775F, 0.0F, 5.8383F, 3.3347F, 0.0F, N), PartPose.offsetAndRotation(-6.3429F, -2.6273F, -23.3F, -0.1619F, 0.963F, 0.1963F));
        drum.addOrReplaceChild("r786", CubeListBuilder.create()
            .texOffs(352, 123).addBox(-4.3636F, -2.492F, 0.0F, 8.6921F, 4.4388F, 0.0F, N), PartPose.offsetAndRotation(-9.0613F, -3.7533F, -17.0F, -0.1856F, 1.2341F, 0.1963F));
        drum.addOrReplaceChild("r787", CubeListBuilder.create()
            .texOffs(218, 104).addBox(-7.5144F, -2.3411F, 0.0F, 15.0285F, 4.6041F, 0.0F, N), PartPose.offsetAndRotation(-10.5111F, -4.3538F, -5.5F, -0.1963F, 1.5441F, 0.1963F));
        drum.addOrReplaceChild("r788", CubeListBuilder.create()
            .texOffs(330, 118).addBox(-6.2783F, -2.6109F, 0.0F, 12.588F, 4.5983F, 0.0F, N), PartPose.offsetAndRotation(-9.2425F, -3.8284F, 8.0F, 2.9517F, 1.3102F, -2.9452F));
        drum.addOrReplaceChild("r789", CubeListBuilder.create()
            .texOffs(117, 137).addBox(-4.2933F, -1.9468F, 0.0F, 8.6217F, 3.3486F, 0.0F, N), PartPose.offsetAndRotation(-6.5241F, -2.7024F, 18.0F, 2.956F, 1.2341F, -2.9452F));
        drum.addOrReplaceChild("r790", CubeListBuilder.create()
            .texOffs(215, 151).addBox(-3.463F, -1.3776F, 0.0F, 5.4F, 2.0665F, 0.0F, N), PartPose.offsetAndRotation(-2.4967F, -2.4967F, -25.6F, -3.1416F, 0.0F, -2.5525F));
        drum.addOrReplaceChild("r791", CubeListBuilder.create()
            .texOffs(156, 141).addBox(-2.954F, -1.9776F, 0.0F, 5.8383F, 3.3347F, 0.0F, N), PartPose.offsetAndRotation(-4.8546F, -4.8546F, -23.3F, -0.1619F, 0.963F, 0.589F));
        drum.addOrReplaceChild("r792", CubeListBuilder.create()
            .texOffs(370, 123).addBox(-4.3637F, -2.492F, 0.0F, 8.6921F, 4.4388F, 0.0F, N), PartPose.offsetAndRotation(-6.9352F, -6.9352F, -17.0F, -0.1856F, 1.2341F, 0.589F));
        drum.addOrReplaceChild("r793", CubeListBuilder.create()
            .texOffs(363, 108).addBox(-7.5145F, -2.3411F, 0.0F, 15.0285F, 4.6041F, 0.0F, N), PartPose.offsetAndRotation(-8.0448F, -8.0448F, -5.5F, -0.1963F, 1.5441F, 0.589F));
        drum.addOrReplaceChild("r794", CubeListBuilder.create()
            .texOffs(356, 118).addBox(-6.2783F, -2.6109F, 0.0F, 12.588F, 4.5983F, 0.0F, N), PartPose.offsetAndRotation(-7.0739F, -7.0739F, 8.0F, 2.9517F, 1.3102F, -2.5525F));
        drum.addOrReplaceChild("r795", CubeListBuilder.create()
            .texOffs(135, 137).addBox(-4.2933F, -1.9469F, 0.0F, 8.6217F, 3.3486F, 0.0F, N), PartPose.offsetAndRotation(-4.9933F, -4.9933F, 18.0F, 2.956F, 1.2341F, -2.5525F));
        drum.addOrReplaceChild("r796", CubeListBuilder.create()
            .texOffs(226, 151).addBox(-3.463F, -1.3776F, 0.0F, 5.4F, 2.0665F, 0.0F, N), PartPose.offsetAndRotation(-1.3512F, -3.2621F, -25.6F, -3.1416F, 0.0F, -2.1598F));
        drum.addOrReplaceChild("r797", CubeListBuilder.create()
            .texOffs(168, 141).addBox(-2.9539F, -1.9775F, 0.0F, 5.8383F, 3.3347F, 0.0F, N), PartPose.offsetAndRotation(-2.6273F, -6.3429F, -23.3F, -0.1619F, 0.963F, 0.9817F));
        drum.addOrReplaceChild("r798", CubeListBuilder.create()
            .texOffs(388, 123).addBox(-4.3637F, -2.4919F, 0.0F, 8.6921F, 4.4388F, 0.0F, N), PartPose.offsetAndRotation(-3.7533F, -9.0613F, -17.0F, -0.1856F, 1.2341F, 0.9817F));
        drum.addOrReplaceChild("r799", CubeListBuilder.create()
            .texOffs(394, 108).addBox(-7.5145F, -2.341F, 0.0F, 15.0285F, 4.6041F, 0.0F, N), PartPose.offsetAndRotation(-4.3538F, -10.5111F, -5.5F, -0.1963F, 1.5441F, 0.9817F));
        drum.addOrReplaceChild("r800", CubeListBuilder.create()
            .texOffs(382, 118).addBox(-6.2783F, -2.6109F, 0.0F, 12.588F, 4.5983F, 0.0F, N), PartPose.offsetAndRotation(-3.8284F, -9.2425F, 8.0F, 2.9517F, 1.3102F, -2.1598F));
        drum.addOrReplaceChild("r801", CubeListBuilder.create()
            .texOffs(153, 137).addBox(-4.2932F, -1.9469F, 0.0F, 8.6217F, 3.3486F, 0.0F, N), PartPose.offsetAndRotation(-2.7024F, -6.5241F, 18.0F, 2.956F, 1.2341F, -2.1598F));
        drum.addOrReplaceChild("r802", CubeListBuilder.create()
            .texOffs(237, 151).addBox(-1.937F, -1.3777F, 0.0F, 5.4F, 2.0665F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -3.5308F, -25.6F, 3.1416F, 0.0F, 1.7671F));
        drum.addOrReplaceChild("r803", CubeListBuilder.create()
            .texOffs(180, 141).addBox(-2.8844F, -1.9775F, 0.0F, 5.8383F, 3.3347F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -6.8655F, -23.3F, -0.1619F, -0.963F, -1.3744F));
        drum.addOrReplaceChild("r804", CubeListBuilder.create()
            .texOffs(406, 123).addBox(-4.3285F, -2.4919F, 0.0F, 8.6921F, 4.4388F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -9.8079F, -17.0F, -0.1856F, -1.2341F, -1.3744F));
        drum.addOrReplaceChild("r805", CubeListBuilder.create()
            .texOffs(425, 108).addBox(-7.514F, -2.3411F, 0.0F, 15.0285F, 4.6041F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -11.3771F, -5.5F, -0.1963F, -1.5441F, -1.3744F));
        drum.addOrReplaceChild("r806", CubeListBuilder.create()
            .texOffs(408, 118).addBox(-6.2783F, -1.9874F, 0.0F, 12.588F, 4.5983F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -10.004F, 8.0F, -2.9517F, 1.3102F, -1.3744F));
        drum.addOrReplaceChild("r807", CubeListBuilder.create()
            .texOffs(171, 137).addBox(-4.2932F, -1.4017F, 0.0F, 8.6217F, 3.3486F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -7.0617F, 18.0F, -2.956F, 1.2341F, -1.3744F));
        drum.addOrReplaceChild("r808", CubeListBuilder.create()
            .texOffs(248, 151).addBox(-1.937F, -1.3776F, 0.0F, 5.4F, 2.0665F, 0.0F, N), PartPose.offsetAndRotation(1.3512F, -3.2621F, -25.6F, -3.1416F, 0.0F, 2.1598F));
        drum.addOrReplaceChild("r809", CubeListBuilder.create()
            .texOffs(192, 141).addBox(-2.8844F, -1.9775F, 0.0F, 5.8383F, 3.3347F, 0.0F, N), PartPose.offsetAndRotation(2.6273F, -6.3429F, -23.3F, -0.1619F, -0.963F, -0.9817F));
        drum.addOrReplaceChild("r810", CubeListBuilder.create()
            .texOffs(424, 123).addBox(-4.3284F, -2.4919F, 0.0F, 8.6921F, 4.4388F, 0.0F, N), PartPose.offsetAndRotation(3.7533F, -9.0613F, -17.0F, -0.1856F, -1.2341F, -0.9817F));
        drum.addOrReplaceChild("r811", CubeListBuilder.create()
            .texOffs(456, 108).addBox(-7.514F, -2.341F, 0.0F, 15.0285F, 4.6041F, 0.0F, N), PartPose.offsetAndRotation(4.3538F, -10.5111F, -5.5F, -0.1963F, -1.5441F, -0.9817F));
        drum.addOrReplaceChild("r812", CubeListBuilder.create()
            .texOffs(434, 118).addBox(-6.3097F, -2.6109F, 0.0F, 12.588F, 4.5983F, 0.0F, N), PartPose.offsetAndRotation(3.8284F, -9.2425F, 8.0F, 2.9517F, -1.3102F, 2.1598F));
        drum.addOrReplaceChild("r813", CubeListBuilder.create()
            .texOffs(189, 137).addBox(-4.3285F, -1.9469F, 0.0F, 8.6217F, 3.3486F, 0.0F, N), PartPose.offsetAndRotation(2.7024F, -6.5241F, 18.0F, 2.956F, -1.2341F, 2.1598F));
        drum.addOrReplaceChild("r814", CubeListBuilder.create()
            .texOffs(259, 151).addBox(-1.937F, -1.3776F, 0.0F, 5.4F, 2.0665F, 0.0F, N), PartPose.offsetAndRotation(2.4967F, -2.4967F, -25.6F, -3.1416F, 0.0F, 2.5525F));
        drum.addOrReplaceChild("r815", CubeListBuilder.create()
            .texOffs(204, 141).addBox(-2.8843F, -1.9776F, 0.0F, 5.8383F, 3.3347F, 0.0F, N), PartPose.offsetAndRotation(4.8546F, -4.8546F, -23.3F, -0.1619F, -0.963F, -0.589F));
        drum.addOrReplaceChild("r816", CubeListBuilder.create()
            .texOffs(442, 123).addBox(-4.3285F, -2.492F, 0.0F, 8.6921F, 4.4388F, 0.0F, N), PartPose.offsetAndRotation(6.9352F, -6.9352F, -17.0F, -0.1856F, -1.2341F, -0.589F));
        drum.addOrReplaceChild("r817", CubeListBuilder.create()
            .texOffs(0, 109).addBox(-7.514F, -2.3411F, 0.0F, 15.0285F, 4.6041F, 0.0F, N), PartPose.offsetAndRotation(8.0448F, -8.0448F, -5.5F, -0.1963F, -1.5441F, -0.589F));
        drum.addOrReplaceChild("r818", CubeListBuilder.create()
            .texOffs(460, 118).addBox(-6.3097F, -2.6109F, 0.0F, 12.588F, 4.5983F, 0.0F, N), PartPose.offsetAndRotation(7.0739F, -7.0739F, 8.0F, 2.9517F, -1.3102F, 2.5525F));
        drum.addOrReplaceChild("r819", CubeListBuilder.create()
            .texOffs(207, 137).addBox(-4.3284F, -1.9469F, 0.0F, 8.6217F, 3.3486F, 0.0F, N), PartPose.offsetAndRotation(4.9933F, -4.9933F, 18.0F, 2.956F, -1.2341F, 2.5525F));
        drum.addOrReplaceChild("r820", CubeListBuilder.create()
            .texOffs(270, 151).addBox(-1.9371F, -1.3776F, 0.0F, 5.4F, 2.0665F, 0.0F, N), PartPose.offsetAndRotation(3.2621F, -1.3512F, -25.6F, -3.1416F, 0.0F, 2.9452F));
        drum.addOrReplaceChild("r821", CubeListBuilder.create()
            .texOffs(216, 141).addBox(-2.8844F, -1.9775F, 0.0F, 5.8383F, 3.3347F, 0.0F, N), PartPose.offsetAndRotation(6.3429F, -2.6273F, -23.3F, -0.1619F, -0.963F, -0.1963F));
        drum.addOrReplaceChild("r822", CubeListBuilder.create()
            .texOffs(460, 123).addBox(-4.3285F, -2.492F, 0.0F, 8.6921F, 4.4388F, 0.0F, N), PartPose.offsetAndRotation(9.0613F, -3.7533F, -17.0F, -0.1856F, -1.2341F, -0.1963F));
        drum.addOrReplaceChild("r823", CubeListBuilder.create()
            .texOffs(31, 109).addBox(-7.5141F, -2.3411F, 0.0F, 15.0285F, 4.6041F, 0.0F, N), PartPose.offsetAndRotation(10.5111F, -4.3538F, -5.5F, -0.1963F, -1.5441F, -0.1963F));
        drum.addOrReplaceChild("r824", CubeListBuilder.create()
            .texOffs(486, 118).addBox(-6.3097F, -2.6109F, 0.0F, 12.588F, 4.5983F, 0.0F, N), PartPose.offsetAndRotation(9.2425F, -3.8284F, 8.0F, 2.9517F, -1.3102F, 2.9452F));
        drum.addOrReplaceChild("r825", CubeListBuilder.create()
            .texOffs(225, 137).addBox(-4.3284F, -1.9468F, 0.0F, 8.6217F, 3.3486F, 0.0F, N), PartPose.offsetAndRotation(6.5241F, -2.7024F, 18.0F, 2.956F, -1.2341F, 2.9452F));
        drum.addOrReplaceChild("r826", CubeListBuilder.create()
            .texOffs(281, 151).addBox(-1.937F, -1.3777F, 0.0F, 5.4F, 2.0665F, 0.0F, N), PartPose.offsetAndRotation(3.5308F, 0.0F, -25.6F, -3.1416F, 0.0F, -2.9452F));
        drum.addOrReplaceChild("r827", CubeListBuilder.create()
            .texOffs(228, 141).addBox(-2.8844F, -1.9775F, 0.0F, 5.8383F, 3.3347F, 0.0F, N), PartPose.offsetAndRotation(6.8655F, 0.0F, -23.3F, -0.1619F, -0.963F, 0.1963F));
        drum.addOrReplaceChild("r828", CubeListBuilder.create()
            .texOffs(478, 123).addBox(-4.3285F, -2.492F, 0.0F, 8.6921F, 4.4388F, 0.0F, N), PartPose.offsetAndRotation(9.8079F, 0.0F, -17.0F, -0.1856F, -1.2341F, 0.1963F));
        drum.addOrReplaceChild("r829", CubeListBuilder.create()
            .texOffs(62, 109).addBox(-7.514F, -2.3411F, 0.0F, 15.0285F, 4.6041F, 0.0F, N), PartPose.offsetAndRotation(11.3771F, 0.0F, -5.5F, -0.1963F, -1.5441F, 0.1963F));
        drum.addOrReplaceChild("r830", CubeListBuilder.create()
            .texOffs(0, 119).addBox(-6.3097F, -2.6109F, 0.0F, 12.588F, 4.5983F, 0.0F, N), PartPose.offsetAndRotation(10.004F, 0.0F, 8.0F, 2.9517F, -1.3102F, -2.9452F));
        drum.addOrReplaceChild("r831", CubeListBuilder.create()
            .texOffs(243, 137).addBox(-4.3285F, -1.9468F, 0.0F, 8.6217F, 3.3486F, 0.0F, N), PartPose.offsetAndRotation(7.0617F, 0.0F, 18.0F, 2.956F, -1.2341F, -2.9452F));
        drum.addOrReplaceChild("r832", CubeListBuilder.create()
            .texOffs(292, 151).addBox(-1.9371F, -0.6888F, 0.0F, 5.4F, 2.0665F, 0.0F, N), PartPose.offsetAndRotation(3.2621F, 1.3512F, -25.6F, -3.1416F, 0.0F, -2.9452F));
        drum.addOrReplaceChild("r833", CubeListBuilder.create()
            .texOffs(240, 141).addBox(-2.8844F, -1.3571F, 0.0F, 5.8383F, 3.3347F, 0.0F, N), PartPose.offsetAndRotation(6.3429F, 2.6273F, -23.3F, 0.1619F, -0.963F, 0.1963F));
        drum.addOrReplaceChild("r834", CubeListBuilder.create()
            .texOffs(0, 124).addBox(-4.3285F, -1.9468F, 0.0F, 8.6921F, 4.4388F, 0.0F, N), PartPose.offsetAndRotation(9.0613F, 3.7533F, -17.0F, 0.1856F, -1.2341F, 0.1963F));
        drum.addOrReplaceChild("r835", CubeListBuilder.create()
            .texOffs(93, 109).addBox(-7.5141F, -2.263F, 0.0F, 15.0285F, 4.6041F, 0.0F, N), PartPose.offsetAndRotation(10.5111F, 4.3538F, -5.5F, 0.1963F, -1.5441F, 0.1963F));
        drum.addOrReplaceChild("r836", CubeListBuilder.create()
            .texOffs(26, 119).addBox(-6.3097F, -1.9874F, 0.0F, 12.588F, 4.5983F, 0.0F, N), PartPose.offsetAndRotation(9.2425F, 3.8284F, 8.0F, -2.9517F, -1.3102F, -2.9452F));
        drum.addOrReplaceChild("r837", CubeListBuilder.create()
            .texOffs(261, 137).addBox(-4.3284F, -1.4018F, 0.0F, 8.6217F, 3.3486F, 0.0F, N), PartPose.offsetAndRotation(6.5241F, 2.7024F, 18.0F, -2.956F, -1.2341F, -2.9452F));
        drum.addOrReplaceChild("r838", CubeListBuilder.create()
            .texOffs(303, 151).addBox(-1.937F, -0.6889F, 0.0F, 5.4F, 2.0665F, 0.0F, N), PartPose.offsetAndRotation(2.4967F, 2.4967F, -25.6F, -3.1416F, 0.0F, -2.5525F));
        drum.addOrReplaceChild("r839", CubeListBuilder.create()
            .texOffs(252, 141).addBox(-2.8843F, -1.3571F, 0.0F, 5.8383F, 3.3347F, 0.0F, N), PartPose.offsetAndRotation(4.8546F, 4.8546F, -23.3F, 0.1619F, -0.963F, 0.589F));
        drum.addOrReplaceChild("r840", CubeListBuilder.create()
            .texOffs(18, 124).addBox(-4.3285F, -1.9468F, 0.0F, 8.6921F, 4.4388F, 0.0F, N), PartPose.offsetAndRotation(6.9352F, 6.9352F, -17.0F, 0.1856F, -1.2341F, 0.589F));
        drum.addOrReplaceChild("r841", CubeListBuilder.create()
            .texOffs(124, 109).addBox(-7.514F, -2.263F, 0.0F, 15.0285F, 4.6041F, 0.0F, N), PartPose.offsetAndRotation(8.0448F, 8.0448F, -5.5F, 0.1963F, -1.5441F, 0.589F));
        drum.addOrReplaceChild("r842", CubeListBuilder.create()
            .texOffs(52, 119).addBox(-6.3097F, -1.9874F, 0.0F, 12.588F, 4.5983F, 0.0F, N), PartPose.offsetAndRotation(7.0739F, 7.0739F, 8.0F, -2.9517F, -1.3102F, -2.5525F));
        drum.addOrReplaceChild("r843", CubeListBuilder.create()
            .texOffs(279, 137).addBox(-4.3284F, -1.4017F, 0.0F, 8.6217F, 3.3486F, 0.0F, N), PartPose.offsetAndRotation(4.9933F, 4.9933F, 18.0F, -2.956F, -1.2341F, -2.5525F));
        drum.addOrReplaceChild("r844", CubeListBuilder.create()
            .texOffs(314, 151).addBox(-1.937F, -0.6889F, 0.0F, 5.4F, 2.0665F, 0.0F, N), PartPose.offsetAndRotation(1.3512F, 3.2621F, -25.6F, -3.1416F, 0.0F, -2.1598F));
        drum.addOrReplaceChild("r845", CubeListBuilder.create()
            .texOffs(264, 141).addBox(-2.8844F, -1.3571F, 0.0F, 5.8383F, 3.3347F, 0.0F, N), PartPose.offsetAndRotation(2.6273F, 6.3429F, -23.3F, 0.1619F, -0.963F, 0.9817F));
        drum.addOrReplaceChild("r846", CubeListBuilder.create()
            .texOffs(36, 124).addBox(-4.3284F, -1.9469F, 0.0F, 8.6921F, 4.4388F, 0.0F, N), PartPose.offsetAndRotation(3.7533F, 9.0613F, -17.0F, 0.1856F, -1.2341F, 0.9817F));
        drum.addOrReplaceChild("r847", CubeListBuilder.create()
            .texOffs(155, 109).addBox(-7.514F, -2.263F, 0.0F, 15.0285F, 4.6041F, 0.0F, N), PartPose.offsetAndRotation(4.3538F, 10.5111F, -5.5F, 0.1963F, -1.5441F, 0.9817F));
        drum.addOrReplaceChild("r848", CubeListBuilder.create()
            .texOffs(78, 119).addBox(-6.3097F, -1.9874F, 0.0F, 12.588F, 4.5983F, 0.0F, N), PartPose.offsetAndRotation(3.8284F, 9.2425F, 8.0F, -2.9517F, -1.3102F, -2.1598F));
        drum.addOrReplaceChild("r849", CubeListBuilder.create()
            .texOffs(297, 137).addBox(-4.3285F, -1.4017F, 0.0F, 8.6217F, 3.3486F, 0.0F, N), PartPose.offsetAndRotation(2.7024F, 6.5241F, 18.0F, -2.956F, -1.2341F, -2.1598F));
        drum.addOrReplaceChild("r850", CubeListBuilder.create()
            .texOffs(325, 151).addBox(-3.463F, -0.6888F, 0.0F, 5.4F, 2.0665F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 3.5308F, -25.6F, 3.1416F, 0.0F, 1.7671F));
        drum.addOrReplaceChild("r851", CubeListBuilder.create()
            .texOffs(276, 141).addBox(-2.9539F, -1.3571F, 0.0F, 5.8383F, 3.3347F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 6.8655F, -23.3F, 0.1619F, 0.963F, -1.3744F));
        drum.addOrReplaceChild("r852", CubeListBuilder.create()
            .texOffs(54, 124).addBox(-4.3637F, -1.9469F, 0.0F, 8.6921F, 4.4388F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 9.8079F, -17.0F, 0.1856F, 1.2341F, -1.3744F));
        drum.addOrReplaceChild("r853", CubeListBuilder.create()
            .texOffs(186, 109).addBox(-7.5144F, -2.263F, 0.0F, 15.0285F, 4.6041F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 11.3771F, -5.5F, 0.1963F, 1.5441F, -1.3744F));
        drum.addOrReplaceChild("r854", CubeListBuilder.create()
            .texOffs(104, 119).addBox(-6.2783F, -2.6109F, 0.0F, 12.588F, 4.5983F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 10.004F, 8.0F, 2.9517F, 1.3102F, 1.3744F));
        drum.addOrReplaceChild("r855", CubeListBuilder.create()
            .texOffs(315, 137).addBox(-4.3285F, -1.9469F, 0.0F, 8.6217F, 3.3486F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 7.0617F, 18.0F, 2.956F, -1.2341F, -1.3744F));
        drum.addOrReplaceChild("r856", CubeListBuilder.create()
            .texOffs(336, 151).addBox(-3.463F, -0.6889F, 0.0F, 5.4F, 2.0665F, 0.0F, N), PartPose.offsetAndRotation(-1.3512F, 3.2621F, -25.6F, -3.1416F, 0.0F, 2.1598F));
        drum.addOrReplaceChild("r857", CubeListBuilder.create()
            .texOffs(288, 141).addBox(-2.9539F, -1.3571F, 0.0F, 5.8383F, 3.3347F, 0.0F, N), PartPose.offsetAndRotation(-2.6273F, 6.3429F, -23.3F, 0.1619F, 0.963F, -0.9817F));
        drum.addOrReplaceChild("r858", CubeListBuilder.create()
            .texOffs(72, 124).addBox(-4.3637F, -1.9469F, 0.0F, 8.6921F, 4.4388F, 0.0F, N), PartPose.offsetAndRotation(-3.7533F, 9.0613F, -17.0F, 0.1856F, 1.2341F, -0.9817F));
        drum.addOrReplaceChild("r859", CubeListBuilder.create()
            .texOffs(217, 109).addBox(-7.5145F, -2.263F, 0.0F, 15.0285F, 4.6041F, 0.0F, N), PartPose.offsetAndRotation(-4.3538F, 10.5111F, -5.5F, 0.1963F, 1.5441F, -0.9817F));
        drum.addOrReplaceChild("r860", CubeListBuilder.create()
            .texOffs(130, 119).addBox(-6.2783F, -1.9874F, 0.0F, 12.588F, 4.5983F, 0.0F, N), PartPose.offsetAndRotation(-3.8284F, 9.2425F, 8.0F, -2.9517F, 1.3102F, 2.1598F));
        drum.addOrReplaceChild("r861", CubeListBuilder.create()
            .texOffs(333, 137).addBox(-4.2932F, -1.4017F, 0.0F, 8.6217F, 3.3486F, 0.0F, N), PartPose.offsetAndRotation(-2.7024F, 6.5241F, 18.0F, -2.956F, 1.2341F, 2.1598F));
        drum.addOrReplaceChild("r862", CubeListBuilder.create()
            .texOffs(347, 151).addBox(-3.463F, -0.6889F, 0.0F, 5.4F, 2.0665F, 0.0F, N), PartPose.offsetAndRotation(-2.4967F, 2.4967F, -25.6F, -3.1416F, 0.0F, 2.5525F));
        drum.addOrReplaceChild("r863", CubeListBuilder.create()
            .texOffs(300, 141).addBox(-2.954F, -1.3571F, 0.0F, 5.8383F, 3.3347F, 0.0F, N), PartPose.offsetAndRotation(-4.8546F, 4.8546F, -23.3F, 0.1619F, 0.963F, -0.589F));
        drum.addOrReplaceChild("r864", CubeListBuilder.create()
            .texOffs(90, 124).addBox(-4.3637F, -1.9468F, 0.0F, 8.6921F, 4.4388F, 0.0F, N), PartPose.offsetAndRotation(-6.9352F, 6.9352F, -17.0F, 0.1856F, 1.2341F, -0.589F));
        drum.addOrReplaceChild("r865", CubeListBuilder.create()
            .texOffs(248, 109).addBox(-7.5145F, -2.263F, 0.0F, 15.0285F, 4.6041F, 0.0F, N), PartPose.offsetAndRotation(-8.0448F, 8.0448F, -5.5F, 0.1963F, 1.5441F, -0.589F));
        drum.addOrReplaceChild("r866", CubeListBuilder.create()
            .texOffs(156, 119).addBox(-6.2783F, -1.9874F, 0.0F, 12.588F, 4.5983F, 0.0F, N), PartPose.offsetAndRotation(-7.0739F, 7.0739F, 8.0F, -2.9517F, 1.3102F, 2.5525F));
        drum.addOrReplaceChild("r867", CubeListBuilder.create()
            .texOffs(351, 137).addBox(-4.2933F, -1.4017F, 0.0F, 8.6217F, 3.3486F, 0.0F, N), PartPose.offsetAndRotation(-4.9933F, 4.9933F, 18.0F, -2.956F, 1.2341F, 2.5525F));
        drum.addOrReplaceChild("r868", CubeListBuilder.create()
            .texOffs(358, 151).addBox(-3.4629F, -0.6888F, 0.0F, 5.4F, 2.0665F, 0.0F, N), PartPose.offsetAndRotation(-3.2621F, 1.3512F, -25.6F, -3.1416F, 0.0F, 2.9452F));
        drum.addOrReplaceChild("r869", CubeListBuilder.create()
            .texOffs(312, 141).addBox(-2.9539F, -1.3571F, 0.0F, 5.8383F, 3.3347F, 0.0F, N), PartPose.offsetAndRotation(-6.3429F, 2.6273F, -23.3F, 0.1619F, 0.963F, -0.1963F));
        drum.addOrReplaceChild("r870", CubeListBuilder.create()
            .texOffs(108, 124).addBox(-4.3636F, -1.9468F, 0.0F, 8.6921F, 4.4388F, 0.0F, N), PartPose.offsetAndRotation(-9.0613F, 3.7533F, -17.0F, 0.1856F, 1.2341F, -0.1963F));
        drum.addOrReplaceChild("r871", CubeListBuilder.create()
            .texOffs(279, 109).addBox(-7.5144F, -2.263F, 0.0F, 15.0285F, 4.6041F, 0.0F, N), PartPose.offsetAndRotation(-10.5111F, 4.3538F, -5.5F, 0.1963F, 1.5441F, -0.1963F));
        drum.addOrReplaceChild("r872", CubeListBuilder.create()
            .texOffs(182, 119).addBox(-6.2783F, -1.9874F, 0.0F, 12.588F, 4.5983F, 0.0F, N), PartPose.offsetAndRotation(-9.2425F, 3.8284F, 8.0F, -2.9517F, 1.3102F, 2.9452F));
        drum.addOrReplaceChild("r873", CubeListBuilder.create()
            .texOffs(369, 137).addBox(-4.2933F, -1.4018F, 0.0F, 8.6217F, 3.3486F, 0.0F, N), PartPose.offsetAndRotation(-6.5241F, 2.7024F, 18.0F, -2.956F, 1.2341F, 2.9452F));
        drum.addOrReplaceChild("r874", CubeListBuilder.create()
            .texOffs(369, 151).addBox(-3.463F, -0.6888F, 0.0F, 5.4F, 2.0665F, 0.0F, N), PartPose.offsetAndRotation(-3.5308F, 0.0F, -25.6F, -3.1416F, 0.0F, -2.9452F));
        drum.addOrReplaceChild("r875", CubeListBuilder.create()
            .texOffs(324, 141).addBox(-2.9539F, -1.3571F, 0.0F, 5.8383F, 3.3347F, 0.0F, N), PartPose.offsetAndRotation(-6.8655F, 0.0F, -23.3F, 0.1619F, 0.963F, 0.1963F));
        drum.addOrReplaceChild("r876", CubeListBuilder.create()
            .texOffs(126, 124).addBox(-4.3636F, -1.9468F, 0.0F, 8.6921F, 4.4388F, 0.0F, N), PartPose.offsetAndRotation(-9.8079F, 0.0F, -17.0F, 0.1856F, 1.2341F, 0.1963F));
        drum.addOrReplaceChild("r877", CubeListBuilder.create()
            .texOffs(310, 109).addBox(-7.5144F, -2.263F, 0.0F, 15.0285F, 4.6041F, 0.0F, N), PartPose.offsetAndRotation(-11.3771F, 0.0F, -5.5F, 0.1963F, 1.5441F, 0.1963F));
        drum.addOrReplaceChild("r878", CubeListBuilder.create()
            .texOffs(208, 119).addBox(-6.2783F, -1.9874F, 0.0F, 12.588F, 4.5983F, 0.0F, N), PartPose.offsetAndRotation(-10.004F, 0.0F, 8.0F, -2.9517F, 1.3102F, -2.9452F));
        drum.addOrReplaceChild("r879", CubeListBuilder.create()
            .texOffs(387, 137).addBox(-4.2932F, -1.4017F, 0.0F, 8.6217F, 3.3486F, 0.0F, N), PartPose.offsetAndRotation(-7.0617F, 0.0F, 18.0F, -2.956F, 1.2341F, -2.9452F));
        drum.addOrReplaceChild("r880", CubeListBuilder.create()
            .texOffs(279, 154).addBox(-1.5F, -1.2876F, 0.0F, 3.0F, 2.5752F, 0.0F, N), PartPose.offsetAndRotation(-5.9804F, -2.4772F, 23.5F, -0.3927F, 1.5708F, 0.0F));
        drum.addOrReplaceChild("r881", CubeListBuilder.create()
            .texOffs(285, 154).addBox(-1.5F, -1.2876F, 0.0F, 3.0F, 2.5752F, 0.0F, N), PartPose.offsetAndRotation(-4.5772F, -4.5772F, 23.5F, -0.7854F, 1.5708F, 0.0F));
        drum.addOrReplaceChild("r882", CubeListBuilder.create()
            .texOffs(291, 154).addBox(-1.5F, -1.2876F, 0.0F, 3.0F, 2.5752F, 0.0F, N), PartPose.offsetAndRotation(-2.4772F, -5.9804F, 23.5F, -1.1781F, 1.5708F, 0.0F));
        drum.addOrReplaceChild("r883", CubeListBuilder.create()
            .texOffs(297, 154).addBox(-1.5F, -1.2876F, 0.0F, 3.0F, 2.5752F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -6.4732F, 23.5F, -1.5708F, 1.5708F, 0.0F));
        drum.addOrReplaceChild("r884", CubeListBuilder.create()
            .texOffs(303, 154).addBox(-1.5F, -1.2876F, 0.0F, 3.0F, 2.5752F, 0.0F, N), PartPose.offsetAndRotation(2.4772F, -5.9804F, 23.5F, -1.1781F, -1.5708F, 0.0F));
        drum.addOrReplaceChild("r885", CubeListBuilder.create()
            .texOffs(309, 154).addBox(-1.5F, -1.2876F, 0.0F, 3.0F, 2.5752F, 0.0F, N), PartPose.offsetAndRotation(4.5772F, -4.5772F, 23.5F, -0.7854F, -1.5708F, 0.0F));
        drum.addOrReplaceChild("r886", CubeListBuilder.create()
            .texOffs(315, 154).addBox(-1.5F, -1.2876F, 0.0F, 3.0F, 2.5752F, 0.0F, N), PartPose.offsetAndRotation(5.9804F, -2.4772F, 23.5F, -0.3927F, -1.5708F, 0.0F));
        drum.addOrReplaceChild("r887", CubeListBuilder.create()
            .texOffs(321, 154).addBox(-1.5F, -1.2876F, 0.0F, 3.0F, 2.5752F, 0.0F, N), PartPose.offsetAndRotation(6.4732F, 0.0F, 23.5F, 0.0F, -1.5708F, 0.0F));
        drum.addOrReplaceChild("r888", CubeListBuilder.create()
            .texOffs(327, 154).addBox(-1.5F, -1.2876F, 0.0F, 3.0F, 2.5752F, 0.0F, N), PartPose.offsetAndRotation(5.9804F, 2.4772F, 23.5F, 0.3927F, -1.5708F, 0.0F));
        drum.addOrReplaceChild("r889", CubeListBuilder.create()
            .texOffs(333, 154).addBox(-1.5F, -1.2876F, 0.0F, 3.0F, 2.5752F, 0.0F, N), PartPose.offsetAndRotation(4.5772F, 4.5772F, 23.5F, 0.7854F, -1.5708F, 0.0F));
        drum.addOrReplaceChild("r890", CubeListBuilder.create()
            .texOffs(339, 154).addBox(-1.5F, -1.2876F, 0.0F, 3.0F, 2.5752F, 0.0F, N), PartPose.offsetAndRotation(2.4772F, 5.9804F, 23.5F, 1.1781F, -1.5708F, 0.0F));
        drum.addOrReplaceChild("r891", CubeListBuilder.create()
            .texOffs(345, 154).addBox(-1.5F, -1.2876F, 0.0F, 3.0F, 2.5752F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 6.4732F, 23.5F, 1.5708F, 1.5708F, 0.0F));
        drum.addOrReplaceChild("r892", CubeListBuilder.create()
            .texOffs(351, 154).addBox(-1.5F, -1.2876F, 0.0F, 3.0F, 2.5752F, 0.0F, N), PartPose.offsetAndRotation(-2.4772F, 5.9804F, 23.5F, 1.1781F, 1.5708F, 0.0F));
        drum.addOrReplaceChild("r893", CubeListBuilder.create()
            .texOffs(357, 154).addBox(-1.5F, -1.2876F, 0.0F, 3.0F, 2.5752F, 0.0F, N), PartPose.offsetAndRotation(-4.5772F, 4.5772F, 23.5F, 0.7854F, 1.5708F, 0.0F));
        drum.addOrReplaceChild("r894", CubeListBuilder.create()
            .texOffs(363, 154).addBox(-1.5F, -1.2876F, 0.0F, 3.0F, 2.5752F, 0.0F, N), PartPose.offsetAndRotation(-5.9804F, 2.4772F, 23.5F, 0.3927F, 1.5708F, 0.0F));
        drum.addOrReplaceChild("r895", CubeListBuilder.create()
            .texOffs(369, 154).addBox(-1.5F, -1.2876F, 0.0F, 3.0F, 2.5752F, 0.0F, N), PartPose.offsetAndRotation(-6.4732F, 0.0F, 23.5F, 0.0F, 1.5708F, 0.0F));
        drum.addOrReplaceChild("r896", CubeListBuilder.create()
            .texOffs(455, 154).addBox(-1.2197F, -1.0338F, 0.0F, 2.4399F, 2.0287F, 0.0F, N), PartPose.offsetAndRotation(-4.6212F, -1.9142F, 26.2F, 2.9459F, 1.4877F, -2.9452F));
        drum.addOrReplaceChild("r897", CubeListBuilder.create()
            .texOffs(189, 167).addBox(-0.9755F, -0.7846F, 0.0F, 1.9509F, 1.5693F, 0.0F, N), PartPose.offsetAndRotation(-3.8057F, -1.5764F, 27.4F, 0.0F, 0.0F, -1.1781F));
        drum.addOrReplaceChild("r898", CubeListBuilder.create()
            .texOffs(460, 154).addBox(-1.2196F, -1.0338F, 0.0F, 2.4399F, 2.0287F, 0.0F, N), PartPose.offsetAndRotation(-3.537F, -3.537F, 26.2F, 2.9459F, 1.4877F, -2.5525F));
        drum.addOrReplaceChild("r899", CubeListBuilder.create()
            .texOffs(193, 167).addBox(-0.9754F, -0.7846F, 0.0F, 1.9509F, 1.5693F, 0.0F, N), PartPose.offsetAndRotation(-2.9128F, -2.9128F, 27.4F, 0.0F, 0.0F, -0.7854F));
        drum.addOrReplaceChild("r900", CubeListBuilder.create()
            .texOffs(465, 154).addBox(-1.2196F, -1.0339F, 0.0F, 2.4399F, 2.0287F, 0.0F, N), PartPose.offsetAndRotation(-1.9142F, -4.6212F, 26.2F, 2.9459F, 1.4877F, -2.1598F));
        drum.addOrReplaceChild("r901", CubeListBuilder.create()
            .texOffs(197, 167).addBox(-0.9754F, -0.7847F, 0.0F, 1.9509F, 1.5693F, 0.0F, N), PartPose.offsetAndRotation(-1.5764F, -3.8057F, 27.4F, 0.0F, 0.0F, -0.3927F));
        drum.addOrReplaceChild("r902", CubeListBuilder.create()
            .texOffs(470, 154).addBox(-1.2196F, -0.9948F, 0.0F, 2.4399F, 2.0287F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -5.002F, 26.2F, -2.9459F, 1.4877F, -1.3744F));
        drum.addOrReplaceChild("r903", CubeListBuilder.create()
            .texOffs(475, 154).addBox(-1.2203F, -1.0339F, 0.0F, 2.4399F, 2.0287F, 0.0F, N), PartPose.offsetAndRotation(1.9142F, -4.6212F, 26.2F, 2.9459F, -1.4877F, 2.1598F));
        drum.addOrReplaceChild("r904", CubeListBuilder.create()
            .texOffs(205, 167).addBox(-0.9755F, -0.7847F, 0.0F, 1.9509F, 1.5693F, 0.0F, N), PartPose.offsetAndRotation(1.5764F, -3.8057F, 27.4F, 0.0F, 0.0F, 0.3927F));
        drum.addOrReplaceChild("r905", CubeListBuilder.create()
            .texOffs(480, 154).addBox(-1.2203F, -1.0338F, 0.0F, 2.4399F, 2.0287F, 0.0F, N), PartPose.offsetAndRotation(3.537F, -3.537F, 26.2F, 2.9459F, -1.4877F, 2.5525F));
        drum.addOrReplaceChild("r906", CubeListBuilder.create()
            .texOffs(209, 167).addBox(-0.9755F, -0.7846F, 0.0F, 1.9509F, 1.5693F, 0.0F, N), PartPose.offsetAndRotation(2.9128F, -2.9128F, 27.4F, 0.0F, 0.0F, 0.7854F));
        drum.addOrReplaceChild("r907", CubeListBuilder.create()
            .texOffs(485, 154).addBox(-1.2202F, -1.0338F, 0.0F, 2.4399F, 2.0287F, 0.0F, N), PartPose.offsetAndRotation(4.6212F, -1.9142F, 26.2F, 2.9459F, -1.4877F, 2.9452F));
        drum.addOrReplaceChild("r908", CubeListBuilder.create()
            .texOffs(213, 167).addBox(-0.9754F, -0.7846F, 0.0F, 1.9509F, 1.5693F, 0.0F, N), PartPose.offsetAndRotation(3.8057F, -1.5764F, 27.4F, 0.0F, 0.0F, 1.1781F));
        drum.addOrReplaceChild("r909", CubeListBuilder.create()
            .texOffs(490, 154).addBox(-1.2203F, -1.0338F, 0.0F, 2.4399F, 2.0287F, 0.0F, N), PartPose.offsetAndRotation(5.002F, 0.0F, 26.2F, 2.9459F, -1.4877F, -2.9452F));
        drum.addOrReplaceChild("r910", CubeListBuilder.create()
            .texOffs(217, 167).addBox(-0.9755F, -0.7846F, 0.0F, 1.9509F, 1.5693F, 0.0F, N), PartPose.offsetAndRotation(4.1193F, 0.0F, 27.4F, 0.0F, 0.0F, -1.5708F));
        drum.addOrReplaceChild("r911", CubeListBuilder.create()
            .texOffs(495, 154).addBox(-1.2202F, -0.9948F, 0.0F, 2.4399F, 2.0287F, 0.0F, N), PartPose.offsetAndRotation(4.6212F, 1.9142F, 26.2F, -2.9459F, -1.4877F, -2.9452F));
        drum.addOrReplaceChild("r912", CubeListBuilder.create()
            .texOffs(221, 167).addBox(-0.9754F, -0.7846F, 0.0F, 1.9509F, 1.5693F, 0.0F, N), PartPose.offsetAndRotation(3.8057F, 1.5764F, 27.4F, 0.0F, 0.0F, -1.1781F));
        drum.addOrReplaceChild("r913", CubeListBuilder.create()
            .texOffs(500, 154).addBox(-1.2203F, -0.9949F, 0.0F, 2.4399F, 2.0287F, 0.0F, N), PartPose.offsetAndRotation(3.537F, 3.537F, 26.2F, -2.9459F, -1.4877F, -2.5525F));
        drum.addOrReplaceChild("r914", CubeListBuilder.create()
            .texOffs(225, 167).addBox(-0.9755F, -0.7846F, 0.0F, 1.9509F, 1.5693F, 0.0F, N), PartPose.offsetAndRotation(2.9128F, 2.9128F, 27.4F, 0.0F, 0.0F, -0.7854F));
        drum.addOrReplaceChild("r915", CubeListBuilder.create()
            .texOffs(505, 154).addBox(-1.2203F, -0.9948F, 0.0F, 2.4399F, 2.0287F, 0.0F, N), PartPose.offsetAndRotation(1.9142F, 4.6212F, 26.2F, -2.9459F, -1.4877F, -2.1598F));
        drum.addOrReplaceChild("r916", CubeListBuilder.create()
            .texOffs(229, 167).addBox(-0.9755F, -0.7846F, 0.0F, 1.9509F, 1.5693F, 0.0F, N), PartPose.offsetAndRotation(1.5764F, 3.8057F, 27.4F, 0.0F, 0.0F, -0.3927F));
        drum.addOrReplaceChild("r917", CubeListBuilder.create()
            .texOffs(0, 155).addBox(-1.2196F, -1.0338F, 0.0F, 2.4399F, 2.0287F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 5.002F, 26.2F, 2.9459F, 1.4877F, 1.3744F));
        drum.addOrReplaceChild("r918", CubeListBuilder.create()
            .texOffs(5, 155).addBox(-1.2196F, -0.9948F, 0.0F, 2.4399F, 2.0287F, 0.0F, N), PartPose.offsetAndRotation(-1.9142F, 4.6212F, 26.2F, -2.9459F, 1.4877F, 2.1598F));
        drum.addOrReplaceChild("r919", CubeListBuilder.create()
            .texOffs(237, 167).addBox(-0.9754F, -0.7846F, 0.0F, 1.9509F, 1.5693F, 0.0F, N), PartPose.offsetAndRotation(-1.5764F, 3.8057F, 27.4F, 0.0F, 0.0F, 0.3927F));
        drum.addOrReplaceChild("r920", CubeListBuilder.create()
            .texOffs(10, 155).addBox(-1.2196F, -0.9949F, 0.0F, 2.4399F, 2.0287F, 0.0F, N), PartPose.offsetAndRotation(-3.537F, 3.537F, 26.2F, -2.9459F, 1.4877F, 2.5525F));
        drum.addOrReplaceChild("r921", CubeListBuilder.create()
            .texOffs(241, 167).addBox(-0.9754F, -0.7846F, 0.0F, 1.9509F, 1.5693F, 0.0F, N), PartPose.offsetAndRotation(-2.9128F, 2.9128F, 27.4F, 0.0F, 0.0F, 0.7854F));
        drum.addOrReplaceChild("r922", CubeListBuilder.create()
            .texOffs(15, 155).addBox(-1.2197F, -0.9948F, 0.0F, 2.4399F, 2.0287F, 0.0F, N), PartPose.offsetAndRotation(-4.6212F, 1.9142F, 26.2F, -2.9459F, 1.4877F, 2.9452F));
        drum.addOrReplaceChild("r923", CubeListBuilder.create()
            .texOffs(245, 167).addBox(-0.9755F, -0.7846F, 0.0F, 1.9509F, 1.5693F, 0.0F, N), PartPose.offsetAndRotation(-3.8057F, 1.5764F, 27.4F, 0.0F, 0.0F, 1.1781F));
        drum.addOrReplaceChild("r924", CubeListBuilder.create()
            .texOffs(20, 155).addBox(-1.2197F, -0.9948F, 0.0F, 2.4399F, 2.0287F, 0.0F, N), PartPose.offsetAndRotation(-5.002F, 0.0F, 26.2F, -2.9459F, 1.4877F, -2.9452F));
        drum.addOrReplaceChild("r925", CubeListBuilder.create()
            .texOffs(249, 167).addBox(-0.9754F, -0.7846F, 0.0F, 1.9509F, 1.5693F, 0.0F, N), PartPose.offsetAndRotation(-4.1193F, 0.0F, 27.4F, 0.0F, 0.0F, 1.5708F));
        PartDefinition drum_detail = drum.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(48, 167).addBox(-1.2876F, -6.4732F, 25.0F, 2.5752F, 1.3731F, 0.0F, N)
            .texOffs(96, 167).addBox(-1.2876F, 5.1001F, 25.0F, 2.5752F, 1.3731F, 0.0F, N), PartPose.ZERO);
        drum_detail.addOrReplaceChild("r926", CubeListBuilder.create()
            .texOffs(489, 168).addBox(-1.2876F, -0.3924F, 0.0F, 2.5752F, 0.7846F, 0.0F, N), PartPose.offsetAndRotation(-5.618F, -2.327F, 22.0F, -3.1416F, 0.0F, 1.9635F));
        drum_detail.addOrReplaceChild("r927", CubeListBuilder.create()
            .texOffs(495, 168).addBox(-1.2876F, -0.3923F, 0.0F, 2.5752F, 0.7846F, 0.0F, N), PartPose.offsetAndRotation(-4.2998F, -4.2998F, 22.0F, -3.1416F, 0.0F, 2.3562F));
        drum_detail.addOrReplaceChild("r928", CubeListBuilder.create()
            .texOffs(501, 168).addBox(-1.2876F, -0.3923F, 0.0F, 2.5752F, 0.7846F, 0.0F, N), PartPose.offsetAndRotation(-2.327F, -5.618F, 22.0F, -3.1416F, 0.0F, 2.7489F));
        drum_detail.addOrReplaceChild("r929", CubeListBuilder.create()
            .texOffs(0, 169).addBox(-1.2876F, -0.3923F, 0.0F, 2.5752F, 0.7846F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -6.0809F, 22.0F, -3.1416F, 0.0F, -3.1416F));
        drum_detail.addOrReplaceChild("r930", CubeListBuilder.create()
            .texOffs(6, 169).addBox(-1.2875F, -0.3923F, 0.0F, 2.5752F, 0.7846F, 0.0F, N), PartPose.offsetAndRotation(2.327F, -5.618F, 22.0F, -3.1416F, 0.0F, -2.7489F));
        drum_detail.addOrReplaceChild("r931", CubeListBuilder.create()
            .texOffs(12, 169).addBox(-1.2876F, -0.3923F, 0.0F, 2.5752F, 0.7846F, 0.0F, N), PartPose.offsetAndRotation(4.2998F, -4.2998F, 22.0F, -3.1416F, 0.0F, -2.3562F));
        drum_detail.addOrReplaceChild("r932", CubeListBuilder.create()
            .texOffs(18, 169).addBox(-1.2876F, -0.3924F, 0.0F, 2.5752F, 0.7846F, 0.0F, N), PartPose.offsetAndRotation(5.618F, -2.327F, 22.0F, -3.1416F, 0.0F, -1.9635F));
        drum_detail.addOrReplaceChild("r933", CubeListBuilder.create()
            .texOffs(24, 169).addBox(-1.2876F, -0.3923F, 0.0F, 2.5752F, 0.7846F, 0.0F, N), PartPose.offsetAndRotation(6.0809F, 0.0F, 22.0F, -3.1416F, 0.0F, 1.5708F));
        drum_detail.addOrReplaceChild("r934", CubeListBuilder.create()
            .texOffs(30, 169).addBox(-1.2876F, -0.3923F, 0.0F, 2.5752F, 0.7846F, 0.0F, N), PartPose.offsetAndRotation(5.618F, 2.327F, 22.0F, -3.1416F, 0.0F, 1.9635F));
        drum_detail.addOrReplaceChild("r935", CubeListBuilder.create()
            .texOffs(36, 169).addBox(-1.2876F, -0.3923F, 0.0F, 2.5752F, 0.7846F, 0.0F, N), PartPose.offsetAndRotation(4.2998F, 4.2998F, 22.0F, -3.1416F, 0.0F, 2.3562F));
        drum_detail.addOrReplaceChild("r936", CubeListBuilder.create()
            .texOffs(42, 169).addBox(-1.2875F, -0.3923F, 0.0F, 2.5752F, 0.7846F, 0.0F, N), PartPose.offsetAndRotation(2.327F, 5.618F, 22.0F, 3.1416F, 0.0F, 2.7489F));
        drum_detail.addOrReplaceChild("r937", CubeListBuilder.create()
            .texOffs(48, 169).addBox(-1.2876F, -0.3923F, 0.0F, 2.5752F, 0.7846F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 6.0809F, 22.0F, -3.1416F, 0.0F, 3.1416F));
        drum_detail.addOrReplaceChild("r938", CubeListBuilder.create()
            .texOffs(54, 169).addBox(-1.2876F, -0.3923F, 0.0F, 2.5752F, 0.7846F, 0.0F, N), PartPose.offsetAndRotation(-2.327F, 5.618F, 22.0F, 3.1416F, 0.0F, -2.7489F));
        drum_detail.addOrReplaceChild("r939", CubeListBuilder.create()
            .texOffs(60, 169).addBox(-1.2876F, -0.3923F, 0.0F, 2.5752F, 0.7846F, 0.0F, N), PartPose.offsetAndRotation(-4.2998F, 4.2998F, 22.0F, -3.1416F, 0.0F, -2.3562F));
        drum_detail.addOrReplaceChild("r940", CubeListBuilder.create()
            .texOffs(66, 169).addBox(-1.2876F, -0.3923F, 0.0F, 2.5752F, 0.7846F, 0.0F, N), PartPose.offsetAndRotation(-5.618F, 2.327F, 22.0F, -3.1416F, 0.0F, -1.9635F));
        drum_detail.addOrReplaceChild("r941", CubeListBuilder.create()
            .texOffs(72, 169).addBox(-1.2876F, -0.3923F, 0.0F, 2.5752F, 0.7846F, 0.0F, N), PartPose.offsetAndRotation(-6.0809F, 0.0F, 22.0F, -3.1416F, 0.0F, -1.5708F));
        drum_detail.addOrReplaceChild("r942", CubeListBuilder.create()
            .texOffs(30, 167).addBox(-1.2875F, -0.6866F, 0.0F, 2.5752F, 1.3731F, 0.0F, N), PartPose.offsetAndRotation(-5.3462F, -2.2144F, 25.0F, 0.0F, 0.0F, -1.1781F));
        drum_detail.addOrReplaceChild("r943", CubeListBuilder.create()
            .texOffs(36, 167).addBox(-1.2876F, -0.6865F, 0.0F, 2.5752F, 1.3731F, 0.0F, N), PartPose.offsetAndRotation(-4.0918F, -4.0918F, 25.0F, 0.0F, 0.0F, -0.7854F));
        drum_detail.addOrReplaceChild("r944", CubeListBuilder.create()
            .texOffs(42, 167).addBox(-1.2876F, -0.6865F, 0.0F, 2.5752F, 1.3731F, 0.0F, N), PartPose.offsetAndRotation(-2.2144F, -5.3462F, 25.0F, 0.0F, 0.0F, -0.3927F));
    }

    private static void drumMount2(PartDefinition root) {
        PartDefinition drum_detail = root.getChild("drum_mount").getChild("drum").getChild("detail");
        drum_detail.addOrReplaceChild("r945", CubeListBuilder.create()
            .texOffs(54, 167).addBox(-1.2875F, -0.6865F, 0.0F, 2.5752F, 1.3731F, 0.0F, N), PartPose.offsetAndRotation(2.2144F, -5.3462F, 25.0F, 0.0F, 0.0F, 0.3927F));
        drum_detail.addOrReplaceChild("r946", CubeListBuilder.create()
            .texOffs(60, 167).addBox(-1.2876F, -0.6865F, 0.0F, 2.5752F, 1.3731F, 0.0F, N), PartPose.offsetAndRotation(4.0918F, -4.0918F, 25.0F, 0.0F, 0.0F, 0.7854F));
        drum_detail.addOrReplaceChild("r947", CubeListBuilder.create()
            .texOffs(66, 167).addBox(-1.2876F, -0.6866F, 0.0F, 2.5752F, 1.3731F, 0.0F, N), PartPose.offsetAndRotation(5.3462F, -2.2144F, 25.0F, 0.0F, 0.0F, 1.1781F));
        drum_detail.addOrReplaceChild("r948", CubeListBuilder.create()
            .texOffs(72, 167).addBox(-1.2876F, -0.6865F, 0.0F, 2.5752F, 1.3731F, 0.0F, N), PartPose.offsetAndRotation(5.7866F, 0.0F, 25.0F, 0.0F, 0.0F, -1.5708F));
        drum_detail.addOrReplaceChild("r949", CubeListBuilder.create()
            .texOffs(78, 167).addBox(-1.2876F, -0.6865F, 0.0F, 2.5752F, 1.3731F, 0.0F, N), PartPose.offsetAndRotation(5.3462F, 2.2144F, 25.0F, 0.0F, 0.0F, -1.1781F));
        drum_detail.addOrReplaceChild("r950", CubeListBuilder.create()
            .texOffs(84, 167).addBox(-1.2876F, -0.6866F, 0.0F, 2.5752F, 1.3731F, 0.0F, N), PartPose.offsetAndRotation(4.0918F, 4.0918F, 25.0F, 0.0F, 0.0F, -0.7854F));
        drum_detail.addOrReplaceChild("r951", CubeListBuilder.create()
            .texOffs(90, 167).addBox(-1.2875F, -0.6866F, 0.0F, 2.5752F, 1.3731F, 0.0F, N), PartPose.offsetAndRotation(2.2144F, 5.3462F, 25.0F, 0.0F, 0.0F, -0.3927F));
        drum_detail.addOrReplaceChild("r952", CubeListBuilder.create()
            .texOffs(102, 167).addBox(-1.2876F, -0.6866F, 0.0F, 2.5752F, 1.3731F, 0.0F, N), PartPose.offsetAndRotation(-2.2144F, 5.3462F, 25.0F, 0.0F, 0.0F, 0.3927F));
        drum_detail.addOrReplaceChild("r953", CubeListBuilder.create()
            .texOffs(108, 167).addBox(-1.2876F, -0.6866F, 0.0F, 2.5752F, 1.3731F, 0.0F, N), PartPose.offsetAndRotation(-4.0918F, 4.0918F, 25.0F, 0.0F, 0.0F, 0.7854F));
        drum_detail.addOrReplaceChild("r954", CubeListBuilder.create()
            .texOffs(114, 167).addBox(-1.2875F, -0.6865F, 0.0F, 2.5752F, 1.3731F, 0.0F, N), PartPose.offsetAndRotation(-5.3462F, 2.2144F, 25.0F, 0.0F, 0.0F, 1.1781F));
        drum_detail.addOrReplaceChild("r955", CubeListBuilder.create()
            .texOffs(120, 167).addBox(-1.2876F, -0.6865F, 0.0F, 2.5752F, 1.3731F, 0.0F, N), PartPose.offsetAndRotation(-5.7866F, 0.0F, 25.0F, 0.0F, 0.0F, 1.5708F));
        drum_detail.addOrReplaceChild("r956", CubeListBuilder.create()
            .texOffs(386, 165).addBox(-1.2196F, -0.8675F, 0.0F, 3.4F, 1.3011F, 0.0F, N), PartPose.offsetAndRotation(-2.0539F, -0.8507F, 25.6F, 0.0F, 0.0F, 0.1963F));
        drum_detail.addOrReplaceChild("r957", CubeListBuilder.create()
            .texOffs(393, 165).addBox(-1.2196F, -0.8674F, 0.0F, 3.4F, 1.3011F, 0.0F, N), PartPose.offsetAndRotation(-1.572F, -1.572F, 25.6F, 0.0F, 0.0F, 0.589F));
        drum_detail.addOrReplaceChild("r958", CubeListBuilder.create()
            .texOffs(400, 165).addBox(-1.2197F, -0.8674F, 0.0F, 3.4F, 1.3011F, 0.0F, N), PartPose.offsetAndRotation(-0.8507F, -2.0539F, 25.6F, 0.0F, 0.0F, 0.9817F));
        drum_detail.addOrReplaceChild("r959", CubeListBuilder.create()
            .texOffs(407, 165).addBox(-2.1804F, -0.8674F, 0.0F, 3.4F, 1.3011F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -2.2231F, 25.6F, 0.0F, 0.0F, -1.3744F));
        drum_detail.addOrReplaceChild("r960", CubeListBuilder.create()
            .texOffs(414, 165).addBox(-2.1803F, -0.8674F, 0.0F, 3.4F, 1.3011F, 0.0F, N), PartPose.offsetAndRotation(0.8507F, -2.0539F, 25.6F, 0.0F, 0.0F, -0.9817F));
        drum_detail.addOrReplaceChild("r961", CubeListBuilder.create()
            .texOffs(421, 165).addBox(-2.1804F, -0.8674F, 0.0F, 3.4F, 1.3011F, 0.0F, N), PartPose.offsetAndRotation(1.572F, -1.572F, 25.6F, 0.0F, 0.0F, -0.589F));
        drum_detail.addOrReplaceChild("r962", CubeListBuilder.create()
            .texOffs(428, 165).addBox(-2.1804F, -0.8675F, 0.0F, 3.4F, 1.3011F, 0.0F, N), PartPose.offsetAndRotation(2.0539F, -0.8507F, 25.6F, 0.0F, 0.0F, -0.1963F));
        drum_detail.addOrReplaceChild("r963", CubeListBuilder.create()
            .texOffs(435, 165).addBox(-2.1804F, -0.8674F, 0.0F, 3.4F, 1.3011F, 0.0F, N), PartPose.offsetAndRotation(2.2231F, 0.0F, 25.6F, 0.0F, 0.0F, 0.1963F));
        drum_detail.addOrReplaceChild("r964", CubeListBuilder.create()
            .texOffs(442, 165).addBox(-2.1804F, -0.4337F, 0.0F, 3.4F, 1.3011F, 0.0F, N), PartPose.offsetAndRotation(2.0539F, 0.8507F, 25.6F, 0.0F, 0.0F, 0.1963F));
        drum_detail.addOrReplaceChild("r965", CubeListBuilder.create()
            .texOffs(449, 165).addBox(-2.1804F, -0.4337F, 0.0F, 3.4F, 1.3011F, 0.0F, N), PartPose.offsetAndRotation(1.572F, 1.572F, 25.6F, 0.0F, 0.0F, 0.589F));
        drum_detail.addOrReplaceChild("r966", CubeListBuilder.create()
            .texOffs(456, 165).addBox(-2.1803F, -0.4337F, 0.0F, 3.4F, 1.3011F, 0.0F, N), PartPose.offsetAndRotation(0.8507F, 2.0539F, 25.6F, 0.0F, 0.0F, 0.9817F));
        drum_detail.addOrReplaceChild("r967", CubeListBuilder.create()
            .texOffs(463, 165).addBox(-2.1804F, -0.4337F, 0.0F, 3.4F, 1.3011F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 2.2231F, 25.6F, 0.0F, 0.0F, 1.3744F));
        drum_detail.addOrReplaceChild("r968", CubeListBuilder.create()
            .texOffs(470, 165).addBox(-1.2197F, -0.4337F, 0.0F, 3.4F, 1.3011F, 0.0F, N), PartPose.offsetAndRotation(-0.8507F, 2.0539F, 25.6F, 0.0F, 0.0F, -0.9817F));
        drum_detail.addOrReplaceChild("r969", CubeListBuilder.create()
            .texOffs(477, 165).addBox(-1.2196F, -0.4337F, 0.0F, 3.4F, 1.3011F, 0.0F, N), PartPose.offsetAndRotation(-1.572F, 1.572F, 25.6F, 0.0F, 0.0F, -0.589F));
        drum_detail.addOrReplaceChild("r970", CubeListBuilder.create()
            .texOffs(484, 165).addBox(-1.2196F, -0.4337F, 0.0F, 3.4F, 1.3011F, 0.0F, N), PartPose.offsetAndRotation(-2.0539F, 0.8507F, 25.6F, 0.0F, 0.0F, -0.1963F));
        drum_detail.addOrReplaceChild("r971", CubeListBuilder.create()
            .texOffs(491, 165).addBox(-1.2196F, -0.4337F, 0.0F, 3.4F, 1.3011F, 0.0F, N), PartPose.offsetAndRotation(-2.2231F, 0.0F, 25.6F, 0.0F, 0.0F, 0.1963F));
    }
}
