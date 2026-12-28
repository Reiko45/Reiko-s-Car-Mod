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
 * Camper: the same model as {@code blockbench/camper.bbmodel}. Both are written, with the texture
 * {@code textures/entity/trailer/camper.png}, by {@code tools/models/build.py camper}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link TrailerModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class CamperModel {
    private static final Set<Direction> D = EnumSet.of(Direction.DOWN);
    private static final Set<Direction> N = EnumSet.of(Direction.NORTH);
    private static final Set<Direction> NDU = EnumSet.of(Direction.NORTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NEDU = EnumSet.of(Direction.NORTH, Direction.EAST, Direction.DOWN, Direction.UP);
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
    private static final Set<Direction> NSWED = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NSWEU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> NSWU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.UP);
    private static final Set<Direction> NWEDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> S = EnumSet.of(Direction.SOUTH);
    private static final Set<Direction> SD = EnumSet.of(Direction.SOUTH, Direction.DOWN);
    private static final Set<Direction> SDU = EnumSet.of(Direction.SOUTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SE = EnumSet.of(Direction.SOUTH, Direction.EAST);
    private static final Set<Direction> SEDU = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SU = EnumSet.of(Direction.SOUTH, Direction.UP);
    private static final Set<Direction> SWDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWEDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWEU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP);

    private CamperModel() {
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        body(root);
        trim(root);
        trim2(root);
        trim3(root);
        windowGlow(root);
        lights(root);
        ballMount(root);
        wheelL1(root);
        wheelR1(root);
        wheelL2(root);
        wheelR2(root);
        signalL(root);
        signalR(root);
        awning(root);
        campLights(root);
        steps(root);
        chairs(root);
        jacks(root);
        return LayerDefinition.create(mesh, 512, 256);
    }

    private static void body(PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(89, 46).addBox(-15.2F, -30.0F, -44.6F, 30.4F, 13.2F, 0.0F, N)
            .texOffs(440, 105).addBox(-15.2F, -34.4F, -44.6F, 30.4F, 4.4F, 0.0F, N)
            .texOffs(127, 134).addBox(-15.2F, -35.9F, -44.6F, 30.4F, 1.5F, 0.0F, N), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(459, 142).addBox(-8.1F, -0.781F, 0.0F, 15.2F, 1.562F, 0.0F, N), PartPose.offsetAndRotation(-15.7F, -22.9F, -44.0F, -0.8761F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(0, 144).addBox(-8.1F, -0.781F, 0.0F, 15.2F, 1.562F, 0.0F, N), PartPose.offsetAndRotation(15.7F, -22.9F, -44.0F, 0.8761F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(494, 144).addBox(-3.35F, -0.781F, 0.0F, 9.0F, 1.562F, 0.0F, N), PartPose.offsetAndRotation(-15.7F, -33.35F, -44.0F, -0.8761F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(19, 146).addBox(-3.35F, -0.781F, 0.0F, 9.0F, 1.562F, 0.0F, N), PartPose.offsetAndRotation(15.7F, -33.35F, -44.0F, 0.8761F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(190, 126).addBox(-2.4393F, -1.2257F, 0.0F, 4.8786F, 2.4514F, 0.0F, N), PartPose.offsetAndRotation(-13.5F, -38.45F, -44.0F, -0.0021F, 0.2496F, 1.3567F));
        body.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(200, 126).addBox(-2.4393F, -1.2257F, 0.0F, 4.8786F, 2.4514F, 0.0F, N), PartPose.offsetAndRotation(13.5F, -38.45F, -44.0F, -0.0021F, -0.2496F, -1.3567F));
        body.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(138, 115).addBox(-6.5812F, -2.3834F, 0.0F, 12.8062F, 4.782F, 0.0F, N), PartPose.offsetAndRotation(-6.15F, -38.9F, -44.0F, -0.2544F, 0.0003F, -0.0313F));
        body.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(288, 115).addBox(-6.2251F, -2.3834F, 0.0F, 12.8062F, 4.782F, 0.0F, N), PartPose.offsetAndRotation(6.15F, -38.9F, -44.0F, -0.2544F, -0.0003F, 0.0313F));
        body.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(466, 123).addBox(-8.5F, -1.2369F, 0.0F, 16.4F, 2.4739F, 0.0F, N), PartPose.offsetAndRotation(-16.5F, -22.1F, -42.2F, -1.3258F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(276, 124).addBox(-8.5F, -1.2369F, 0.0F, 16.4F, 2.4739F, 0.0F, N), PartPose.offsetAndRotation(16.5F, -22.1F, -42.2F, 1.3258F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(309, 124).addBox(-5.4F, -1.2369F, 0.0F, 12.6F, 2.4739F, 0.0F, N), PartPose.offsetAndRotation(-16.5F, -35.4F, -42.2F, -1.3258F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(335, 124).addBox(-5.4F, -1.2369F, 0.0F, 12.6F, 2.4739F, 0.0F, N), PartPose.offsetAndRotation(16.5F, -35.4F, -42.2F, 1.3258F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(401, 126).addBox(-2.2252F, -1.2251F, 0.0F, 4.4505F, 2.4501F, 0.0F, N), PartPose.offsetAndRotation(-14.3F, -42.55F, -42.2F, 0.0221F, 0.5817F, 1.4056F));
        body.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(464, 126).addBox(-2.2252F, -1.2251F, 0.0F, 4.4505F, 2.4501F, 0.0F, N), PartPose.offsetAndRotation(14.3F, -42.55F, -42.2F, 0.0221F, -0.5817F, -1.4056F));
        body.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(84, 115).addBox(-6.7992F, -2.1664F, 0.0F, 13.406F, 4.3402F, 0.0F, N), PartPose.offsetAndRotation(-6.55F, -43.0F, -42.2F, -0.587F, 0.0003F, -0.0301F));
        body.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(111, 115).addBox(-6.6068F, -2.1664F, 0.0F, 13.406F, 4.3402F, 0.0F, N), PartPose.offsetAndRotation(6.55F, -43.0F, -42.2F, -0.587F, -0.0003F, 0.0301F));
        body.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(273, 109).addBox(-8.5F, -2.0025F, 0.0F, 16.8F, 4.005F, 0.0F, N), PartPose.offsetAndRotation(-16.9F, -21.7F, -39.0F, -1.5208F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(307, 110).addBox(-8.5F, -2.0025F, 0.0F, 16.8F, 4.005F, 0.0F, N), PartPose.offsetAndRotation(16.9F, -21.7F, -39.0F, 1.5208F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(478, 110).addBox(-6.9F, -2.0025F, 0.0F, 15.0F, 4.005F, 0.0F, N), PartPose.offsetAndRotation(-16.9F, -36.9F, -39.0F, -1.5208F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(174, 114).addBox(-6.9F, -2.0025F, 0.0F, 15.0F, 4.005F, 0.0F, N), PartPose.offsetAndRotation(16.9F, -36.9F, -39.0F, 1.5208F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(273, 146).addBox(-2.6986F, -0.8246F, 0.0F, 5.3972F, 1.6492F, 0.0F, N), PartPose.offsetAndRotation(-16.4F, -44.55F, -39.0F, 0.8233F, 1.0288F, 1.4877F));
        body.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(284, 146).addBox(-2.6986F, -0.8246F, 0.0F, 5.3972F, 1.6492F, 0.0F, N), PartPose.offsetAndRotation(16.4F, -44.55F, -39.0F, 0.8233F, -1.0288F, -1.4877F));
        body.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(210, 126).addBox(-2.4116F, -1.2233F, 0.0F, 4.8233F, 2.4467F, 0.0F, N), PartPose.offsetAndRotation(-14.7F, -45.55F, -39.0F, 0.1049F, 1.0288F, 1.4877F));
        body.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(361, 126).addBox(-2.4116F, -1.2233F, 0.0F, 4.8233F, 2.4467F, 0.0F, N), PartPose.offsetAndRotation(14.7F, -45.55F, -39.0F, 0.1049F, -1.0288F, -1.4877F));
        body.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(341, 110).addBox(-6.8176F, -2.3329F, 0.0F, 13.6059F, 4.6673F, 0.0F, N), PartPose.offsetAndRotation(-6.75F, -46.0F, -39.0F, -1.03F, 0.0001F, -0.0296F));
        body.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(204, 114).addBox(-6.7882F, -2.3329F, 0.0F, 13.6059F, 4.6673F, 0.0F, N), PartPose.offsetAndRotation(6.75F, -46.0F, -39.0F, -1.03F, -0.0001F, 0.0296F));
        body.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(392, 146).addBox(-2.0F, -0.75F, 0.0F, 4.0F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-16.55F, -12.6F, -35.0F, 0.6435F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(400, 146).addBox(-2.0F, -0.75F, 0.0F, 4.0F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(16.55F, -12.6F, -35.0F, 0.6435F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(234, 119).addBox(-8.4F, -2.0F, 0.0F, 16.8F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -21.6F, -35.0F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(362, 119).addBox(-8.4F, -2.0F, 0.0F, 16.8F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -21.6F, -35.0F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(60, 120).addBox(-7.65F, -2.0F, 0.0F, 15.6F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -37.65F, -35.0F, -1.5708F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(92, 120).addBox(-7.65F, -2.0F, 0.0F, 15.6F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -37.65F, -35.0F, 1.5708F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(356, 146).addBox(-2.1336F, -0.8945F, 0.0F, 4.2673F, 1.789F, 0.0F, N), PartPose.offsetAndRotation(-16.5F, -46.05F, -35.0F, 0.9776F, 1.4219F, 1.5708F));
        body.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(365, 146).addBox(-2.1336F, -0.8945F, 0.0F, 4.2673F, 1.789F, 0.0F, N), PartPose.offsetAndRotation(16.5F, -46.05F, -35.0F, 0.9776F, -1.4219F, -1.5708F));
        body.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(473, 126).addBox(-2.0595F, -1.2252F, 0.0F, 4.1189F, 2.4504F, 0.0F, N), PartPose.offsetAndRotation(-14.8F, -47.05F, -35.0F, 0.2032F, 1.4219F, 1.5708F));
        body.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(482, 126).addBox(-2.0595F, -1.2252F, 0.0F, 4.1189F, 2.4504F, 0.0F, N), PartPose.offsetAndRotation(14.8F, -47.05F, -35.0F, -0.2032F, 1.4219F, 1.5708F));
        body.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(232, 114).addBox(-6.8118F, -2.0224F, 0.0F, 13.6235F, 4.0447F, 0.0F, N), PartPose.offsetAndRotation(-6.8F, -47.5F, -35.0F, -1.422F, 0.0F, -0.0294F));
        body.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(260, 114).addBox(-6.8118F, -2.0224F, 0.0F, 13.6235F, 4.0447F, 0.0F, N), PartPose.offsetAndRotation(6.8F, -47.5F, -35.0F, -1.422F, 0.0F, 0.0294F));
        body.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(461, 132).addBox(-12.6F, -0.75F, 0.0F, 25.2F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-16.55F, -12.6F, -20.4F, 0.6435F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(302, 134).addBox(-12.6F, -0.75F, 0.0F, 25.2F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(16.55F, -12.6F, -20.4F, 0.6435F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(270, 0).addBox(-12.6F, -8.4F, 0.0F, 25.2F, 16.8F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -21.6F, -20.4F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(321, 0).addBox(-12.6F, -8.4F, 0.0F, 25.2F, 16.8F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -21.6F, -20.4F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(52, 30).addBox(-12.6F, -7.8F, 0.0F, 25.2F, 15.6F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -37.8F, -20.4F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(103, 30).addBox(-12.6F, -7.8F, 0.0F, 25.2F, 15.6F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -37.8F, -20.4F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(353, 134).addBox(-12.6F, -0.9014F, 0.0F, 25.2F, 1.8028F, 0.0F, N), PartPose.offsetAndRotation(-16.5F, -46.35F, -20.4F, -0.588F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(404, 134).addBox(-12.6F, -0.9014F, 0.0F, 25.2F, 1.8028F, 0.0F, N), PartPose.offsetAndRotation(16.5F, -46.35F, -20.4F, -0.588F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(174, 123).addBox(-12.6F, -1.2258F, 0.0F, 25.2F, 2.4515F, 0.0F, N), PartPose.offsetAndRotation(-14.8F, -47.35F, -20.4F, -1.3654F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(361, 123).addBox(-12.6F, -1.2258F, 0.0F, 25.2F, 2.4515F, 0.0F, N), PartPose.offsetAndRotation(14.8F, -47.35F, -20.4F, -1.3654F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(314, 63).addBox(-12.6F, -6.8029F, 0.0F, 25.2F, 13.6059F, 0.0F, N), PartPose.offsetAndRotation(-6.8F, -47.8F, -20.4F, -1.5414F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(365, 63).addBox(-12.6F, -6.8029F, 0.0F, 25.2F, 13.6059F, 0.0F, N), PartPose.offsetAndRotation(6.8F, -47.8F, -20.4F, -1.6002F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(455, 134).addBox(-12.6F, -0.75F, 0.0F, 25.2F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-16.55F, -12.6F, 4.8F, 0.6435F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(0, 136).addBox(-12.6F, -0.75F, 0.0F, 25.2F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(16.55F, -12.6F, 4.8F, 0.6435F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(372, 0).addBox(-12.6F, -8.4F, 0.0F, 25.2F, 16.8F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -21.6F, 4.8F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(423, 0).addBox(-12.6F, -8.4F, 0.0F, 25.2F, 16.8F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -21.6F, 4.8F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(306, 33).addBox(-12.6F, -7.8F, 0.0F, 25.2F, 15.6F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -37.8F, 4.8F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(357, 33).addBox(-12.6F, -7.8F, 0.0F, 25.2F, 15.6F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -37.8F, 4.8F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(51, 136).addBox(-12.6F, -0.9014F, 0.0F, 25.2F, 1.8028F, 0.0F, N), PartPose.offsetAndRotation(-16.5F, -46.35F, 4.8F, -0.588F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(102, 136).addBox(-12.6F, -0.9014F, 0.0F, 25.2F, 1.8028F, 0.0F, N), PartPose.offsetAndRotation(16.5F, -46.35F, 4.8F, -0.588F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(0, 124).addBox(-12.6F, -1.2258F, 0.0F, 25.2F, 2.4515F, 0.0F, N), PartPose.offsetAndRotation(-14.8F, -47.35F, 4.8F, -1.3654F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(51, 124).addBox(-12.6F, -1.2258F, 0.0F, 25.2F, 2.4515F, 0.0F, N), PartPose.offsetAndRotation(14.8F, -47.35F, 4.8F, -1.7762F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(416, 63).addBox(-12.6F, -6.8029F, 0.0F, 25.2F, 13.6059F, 0.0F, N), PartPose.offsetAndRotation(-6.8F, -47.8F, 4.8F, -1.5414F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(141, 64).addBox(-12.6F, -6.8029F, 0.0F, 25.2F, 13.6059F, 0.0F, N), PartPose.offsetAndRotation(6.8F, -47.8F, 4.8F, -1.6002F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(153, 136).addBox(-12.6F, -0.75F, 0.0F, 25.2F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-16.55F, -12.6F, 30.0F, 0.6435F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(204, 136).addBox(-12.6F, -0.75F, 0.0F, 25.2F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(16.55F, -12.6F, 30.0F, 0.6435F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(204, 17).addBox(-12.6F, -8.4F, 0.0F, 25.2F, 16.8F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -21.6F, 30.0F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(255, 17).addBox(-12.6F, -8.4F, 0.0F, 25.2F, 16.8F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -21.6F, 30.0F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(408, 33).addBox(-12.6F, -7.8F, 0.0F, 25.2F, 15.6F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -37.8F, 30.0F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(459, 33).addBox(-12.6F, -7.8F, 0.0F, 25.2F, 15.6F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -37.8F, 30.0F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(255, 136).addBox(-12.6F, -0.9014F, 0.0F, 25.2F, 1.8028F, 0.0F, N), PartPose.offsetAndRotation(-16.5F, -46.35F, 30.0F, -0.588F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(306, 136).addBox(-12.6F, -0.9014F, 0.0F, 25.2F, 1.8028F, 0.0F, N), PartPose.offsetAndRotation(16.5F, -46.35F, 30.0F, -0.588F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(102, 124).addBox(-12.6F, -1.2258F, 0.0F, 25.2F, 2.4515F, 0.0F, N), PartPose.offsetAndRotation(-14.8F, -47.35F, 30.0F, -1.7762F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(225, 124).addBox(-12.6F, -1.2258F, 0.0F, 25.2F, 2.4515F, 0.0F, N), PartPose.offsetAndRotation(14.8F, -47.35F, 30.0F, -1.7762F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(192, 64).addBox(-12.6F, -6.8029F, 0.0F, 25.2F, 13.6059F, 0.0F, N), PartPose.offsetAndRotation(-6.8F, -47.8F, 30.0F, -1.5414F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(52, 74).addBox(-12.6F, -6.8029F, 0.0F, 25.2F, 13.6059F, 0.0F, N), PartPose.offsetAndRotation(6.8F, -47.8F, 30.0F, -1.6002F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(259, 142).addBox(-8.25F, -0.7616F, 0.0F, 16.8F, 1.5232F, 0.0F, N), PartPose.offsetAndRotation(-16.7F, -21.75F, 43.3F, 1.9757F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(293, 142).addBox(-8.25F, -0.7616F, 0.0F, 16.8F, 1.5232F, 0.0F, N), PartPose.offsetAndRotation(16.7F, -21.75F, 43.3F, -1.9757F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(395, 142).addBox(-8.05F, -0.7616F, 0.0F, 15.6F, 1.5232F, 0.0F, N), PartPose.offsetAndRotation(-16.7F, -37.55F, 43.3F, 1.9757F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(427, 142).addBox(-8.05F, -0.7616F, 0.0F, 15.6F, 1.5232F, 0.0F, N), PartPose.offsetAndRotation(16.7F, -37.55F, 43.3F, -1.9757F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(442, 148).addBox(-1.158F, -0.8669F, 0.0F, 2.316F, 1.7338F, 0.0F, N), PartPose.offsetAndRotation(-16.2F, -45.85F, 43.3F, -2.7925F, 0.8763F, -2.1112F));
        body.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(447, 148).addBox(-1.158F, -0.8669F, 0.0F, 2.316F, 1.7338F, 0.0F, N), PartPose.offsetAndRotation(16.2F, -45.85F, 43.3F, -2.7925F, -0.8763F, 2.1112F));
        body.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(340, 148).addBox(-1.4175F, -0.8906F, 0.0F, 2.835F, 1.7813F, 0.0F, N), PartPose.offsetAndRotation(-14.5F, -46.85F, 43.3F, 2.2374F, 0.0F, 2.9362F));
        body.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(346, 148).addBox(-1.4175F, -0.8906F, 0.0F, 2.835F, 1.7813F, 0.0F, N), PartPose.offsetAndRotation(14.5F, -46.85F, 43.3F, 2.2374F, 0.0F, -2.9362F));
        body.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(89, 144).addBox(-6.6677F, -0.8627F, 0.0F, 13.6059F, 1.7305F, 0.0F, N), PartPose.offsetAndRotation(-6.65F, -47.3F, 43.3F, 2.1951F, 0.0003F, 3.1118F));
        body.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(117, 144).addBox(-6.9382F, -0.8627F, 0.0F, 13.6059F, 1.7305F, 0.0F, N), PartPose.offsetAndRotation(6.65F, -47.3F, 43.3F, 2.1951F, -0.0003F, -3.1118F));
        body.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(204, 0).addBox(-16.4F, -8.1F, 0.0F, 32.8F, 16.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -21.9F, 44.0F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(0, 46).addBox(-16.4F, -7.3F, 0.0F, 32.8F, 14.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -37.3F, 44.0F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(0, 134).addBox(-16.4F, -0.75F, 0.0F, 32.8F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -45.35F, 44.0F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(276, 34).addBox(-11.4F, -28.0F, 16.9F, 10.8F, 14.6F, 0.5F, NSWEU)
            .texOffs(66, 46).addBox(-11.4F, -42.4F, 16.9F, 10.8F, 14.4F, 0.5F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(66, 134).addBox(-15.2F, -16.8F, -44.6F, 30.4F, 1.2F, 0.0F, N)
            .texOffs(337, 150).addBox(-14.2F, -36.4F, -44.6F, 28.4F, 0.5F, 0.0F, N)
            .texOffs(431, 151).addBox(-11.8F, -36.8F, -44.6F, 23.6F, 0.4F, 0.0F, N), PartPose.ZERO);
        body_detail.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(32, 148).addBox(-1.5644F, -0.6893F, 0.0F, 3.1288F, 1.3786F, 0.0F, N), PartPose.offsetAndRotation(-15.25F, -15.2F, -44.0F, -0.2322F, 0.4925F, -1.1071F));
        body_detail.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(39, 148).addBox(-1.5644F, -0.6893F, 0.0F, 3.1288F, 1.3786F, 0.0F, N), PartPose.offsetAndRotation(15.25F, -15.2F, -44.0F, -0.2322F, -0.4925F, 1.1071F));
        body_detail.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(141, 146).addBox(-3.0362F, -0.6661F, 0.0F, 6.0725F, 1.3323F, 0.0F, N), PartPose.offsetAndRotation(-15.2F, -37.45F, -44.0F, 0.2345F, 0.2496F, 1.3567F));
        body_detail.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(154, 146).addBox(-3.0362F, -0.6661F, 0.0F, 6.0725F, 1.3323F, 0.0F, N), PartPose.offsetAndRotation(15.2F, -37.45F, -44.0F, 0.2345F, -0.2496F, -1.3567F));
        body_detail.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(46, 148).addBox(-1.5384F, -0.7319F, 0.0F, 3.0769F, 1.4639F, 0.0F, N), PartPose.offsetAndRotation(-16.05F, -13.6F, -42.2F, -0.4115F, 1.0611F, -1.1071F));
        body_detail.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(53, 148).addBox(-1.5384F, -0.7319F, 0.0F, 3.0769F, 1.4639F, 0.0F, N), PartPose.offsetAndRotation(16.05F, -13.6F, -42.2F, -0.4115F, -1.0611F, 1.1071F));
        body_detail.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(251, 146).addBox(-2.7335F, -0.7146F, 0.0F, 5.467F, 1.4291F, 0.0F, N), PartPose.offsetAndRotation(-16.0F, -41.55F, -42.2F, 0.5301F, 0.5817F, 1.4056F));
        body_detail.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(262, 146).addBox(-2.7335F, -0.7146F, 0.0F, 5.467F, 1.4291F, 0.0F, N), PartPose.offsetAndRotation(16.0F, -41.55F, -42.2F, 0.5301F, -0.5817F, -1.4056F));
        body_detail.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(338, 146).addBox(-2.0497F, -0.7491F, 0.0F, 4.0995F, 1.4981F, 0.0F, N), PartPose.offsetAndRotation(-16.45F, -12.8F, -39.0F, -0.4612F, 1.4595F, -1.1071F));
        body_detail.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(347, 146).addBox(-2.0497F, -0.7491F, 0.0F, 4.0995F, 1.4981F, 0.0F, N), PartPose.offsetAndRotation(16.45F, -12.8F, -39.0F, -0.4612F, -1.4595F, 1.1071F));
        body_detail.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(25, 150).addBox(-0.8735F, -0.748F, 0.0F, 1.747F, 1.496F, 0.0F, N), PartPose.offsetAndRotation(-16.25F, -12.9F, 43.3F, 3.02F, 1.0259F, 2.3562F));
        body_detail.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(29, 150).addBox(-0.8735F, -0.748F, 0.0F, 1.747F, 1.496F, 0.0F, N), PartPose.offsetAndRotation(16.25F, -12.9F, 43.3F, 3.02F, -1.0259F, -2.3562F));
        body_detail.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(395, 132).addBox(-16.4F, -0.6F, 0.0F, 32.8F, 1.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -13.2F, 44.0F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(275, 150).addBox(-15.4F, -0.25F, 0.0F, 30.8F, 0.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -46.35F, 44.0F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(394, 150).addBox(-13.0F, -0.2667F, 0.0F, 26.0F, 0.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -46.7333F, 44.0F, 3.1416F, 0.0F, 3.1416F));
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(233, 89).addBox(-15.0F, -25.0F, -44.75F, 30.0F, 8.4F, 0.0F, N)
            .texOffs(124, 120).addBox(0.0F, -16.6F, -45.1F, 14.8F, 2.8F, 0.9F, NSEDU)
            .texOffs(268, 120).addBox(-14.8F, -16.6F, -45.1F, 14.8F, 2.8F, 0.9F, NSWDU)
            .texOffs(157, 78).addBox(-11.7F, -35.3F, -45.05F, 23.4F, 8.6F, 0.75F, CubeDeformation.NONE)
            .texOffs(308, 89).addBox(-11.0F, -34.6F, -45.12F, 22.0F, 7.2F, 0.0F, N)
            .texOffs(390, 77).addBox(-13.3F, -40.3F, 43.7F, 13.6F, 9.4F, 0.75F, CubeDeformation.NONE)
            .texOffs(37, 146).addBox(-4.4F, -49.36F, -6.0F, 8.8F, 1.96F, 0.0F, N)
            .texOffs(446, 98).addBox(-1.5F, -23.4F, -59.6F, 3.0F, 2.0F, 3.2F, CubeDeformation.NONE)
            .texOffs(491, 126).addBox(2.1F, -23.4F, -51.0F, 3.4F, 2.2F, 0.8F, NSWED)
            .texOffs(500, 126).addBox(-5.5F, -23.4F, -51.0F, 3.4F, 2.2F, 0.8F, NSWED)
            .texOffs(284, 98).addBox(-3.0F, -16.0F, -47.4F, 6.0F, 4.0F, 2.0F, CubeDeformation.NONE)
            .texOffs(140, 98).addBox(0.0F, -11.2F, 44.2F, 17.0F, 3.2F, 2.8F, NSEDU)
            .texOffs(180, 98).addBox(-17.0F, -11.2F, 44.2F, 17.0F, 3.2F, 2.8F, NSWDU)
            .texOffs(139, 78).addBox(12.9F, -22.4F, 43.6F, 3.4F, 9.6F, 0.9F, CubeDeformation.NONE)
            .texOffs(430, 120).addBox(13.2F, -18.2F, 44.0F, 2.8F, 2.6F, 0.9F, SWEDU)
            .texOffs(148, 78).addBox(-16.3F, -22.4F, 43.6F, 3.4F, 9.6F, 0.9F, CubeDeformation.NONE)
            .texOffs(446, 120).addBox(-16.0F, -18.2F, 44.0F, 2.8F, 2.6F, 0.9F, SWEDU)
            .texOffs(478, 115).addBox(-19.6F, -47.1F, -31.0F, 2.7F, 3.1F, 0.9F, CubeDeformation.NONE)
            .texOffs(486, 115).addBox(-19.6F, -47.1F, 30.2F, 2.7F, 3.1F, 0.9F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(0, 0).addBox(0.0F, 13.5F, -12.2F, 16.0F, 28.5F, 1.0F, NSEU)
            .texOffs(34, 0).addBox(0.0F, -15.0F, -12.2F, 16.0F, 28.5F, 1.0F, SE)
            .texOffs(68, 0).addBox(0.0F, -43.4F, -12.2F, 16.0F, 28.4F, 1.0F, NSED)
            .texOffs(102, 0).addBox(-16.0F, 13.5F, -12.2F, 16.0F, 28.5F, 1.0F, NSWU)
            .texOffs(136, 0).addBox(-16.0F, -15.0F, -12.2F, 16.0F, 28.5F, 1.0F, NSW)
            .texOffs(170, 0).addBox(-16.0F, -43.4F, -12.2F, 16.0F, 28.4F, 1.0F, NSWD)
            .texOffs(390, 88).addBox(-4.2F, -28.2F, -49.0F, 8.4F, 8.4F, 1.4F, CubeDeformation.NONE)
            .texOffs(452, 88).addBox(-1.7F, 55.6F, -11.6F, 3.4F, 6.6F, 3.0F, NSWED)
            .texOffs(410, 88).addBox(-2.0F, 60.0F, -12.4F, 4.0F, 7.0F, 2.6F, CubeDeformation.NONE)
            .texOffs(377, 97).addBox(-2.3F, 61.6F, -10.2F, 4.6F, 4.8F, 1.4F, CubeDeformation.NONE)
            .texOffs(140, 104).addBox(-2.2F, 55.8F, -0.8F, 4.4F, 4.4F, 0.8F, CubeDeformation.NONE)
            .texOffs(352, 89).addBox(-7.4F, 47.4F, -12.2F, 14.8F, 6.4F, 0.8F, CubeDeformation.NONE)
            .texOffs(503, 63).addBox(9.4F, -9.4F, -7.4F, 1.6F, 10.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(496, 88).addBox(9.4F, -7.9F, -8.0F, 1.6F, 7.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(459, 98).addBox(9.4F, -6.4F, -8.6F, 1.6F, 4.8F, 0.5F, SWEDU)
            .texOffs(41, 75).addBox(-11.0F, -9.4F, -7.4F, 1.6F, 10.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(293, 89).addBox(-11.0F, -7.9F, -8.0F, 1.6F, 7.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(162, 104).addBox(-11.0F, -6.4F, -8.6F, 1.6F, 4.8F, 0.5F, SWEDU)
            .texOffs(46, 75).addBox(9.4F, -23.4F, -7.4F, 1.6F, 10.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(298, 89).addBox(9.4F, -21.9F, -8.0F, 1.6F, 7.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(167, 104).addBox(9.4F, -20.4F, -8.6F, 1.6F, 4.8F, 0.5F, SWEDU)
            .texOffs(503, 75).addBox(-11.0F, -23.4F, -7.4F, 1.6F, 10.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(303, 89).addBox(-11.0F, -21.9F, -8.0F, 1.6F, 7.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(172, 104).addBox(-11.0F, -20.4F, -8.6F, 1.6F, 4.8F, 0.5F, SWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(181, 104).addBox(-44.0F, -11.4F, -13.0F, 29.25F, 2.8F, 2.0F, NSWDU)
            .texOffs(244, 104).addBox(-14.75F, -11.4F, -13.0F, 29.5F, 2.8F, 2.0F, NSU)
            .texOffs(377, 104).addBox(14.75F, -11.4F, -13.0F, 29.25F, 2.8F, 2.0F, NSEU)
            .texOffs(0, 105).addBox(-44.0F, -11.4F, 11.0F, 29.25F, 2.8F, 2.0F, NSWDU)
            .texOffs(63, 105).addBox(-14.75F, -11.4F, 11.0F, 29.5F, 2.8F, 2.0F, NSU)
            .texOffs(307, 105).addBox(14.75F, -11.4F, 11.0F, 29.25F, 2.8F, 2.0F, NSEU)
            .texOffs(280, 77).addBox(-34.7F, -41.7F, -17.4F, 15.4F, 11.0F, 0.75F, CubeDeformation.NONE)
            .texOffs(0, 75).addBox(5.3F, -41.7F, -17.4F, 19.4F, 11.0F, 0.75F, CubeDeformation.NONE)
            .texOffs(313, 77).addBox(-34.7F, -41.7F, 16.6F, 13.4F, 11.0F, 0.75F, CubeDeformation.NONE)
            .texOffs(243, 77).addBox(9.3F, -41.7F, 16.6F, 17.4F, 11.0F, 0.75F, CubeDeformation.NONE)
            .texOffs(226, 34).addBox(-12.0F, -28.0F, 16.9F, 12.0F, 15.2F, 0.3F, NSWEU)
            .texOffs(251, 34).addBox(-12.0F, -43.0F, 16.9F, 12.0F, 15.0F, 0.3F, NSWED)
            .texOffs(443, 77).addBox(-10.1F, -40.7F, 16.95F, 8.2F, 9.6F, 0.75F, CubeDeformation.NONE)
            .texOffs(499, 123).addBox(-8.4F, -45.4F, 16.9F, 4.8F, 2.0F, 1.0F, NSWEU)
            .texOffs(504, 119).addBox(-7.6F, -27.8F, -17.35F, 3.2F, 3.2F, 0.45F, NWEDU)
            .texOffs(166, 120).addBox(-2.6F, -27.8F, -17.35F, 3.2F, 3.2F, 0.45F, NWEDU)
            .texOffs(25, 98).addBox(29.0F, -32.0F, -17.3F, 9.0F, 6.0F, 0.4F, NWEDU)
            .texOffs(448, 124).addBox(-2.4F, -50.4F, -6.25F, 7.4F, 2.1F, 0.35F, NSWED)
            .texOffs(174, 126).addBox(-2.4F, -50.4F, 5.95F, 7.4F, 2.1F, 0.35F, CubeDeformation.NONE)
            .texOffs(116, 127).addBox(-37.45F, -45.65F, -17.3F, 2.9F, 1.9F, 0.4F, CubeDeformation.NONE)
            .texOffs(123, 127).addBox(-37.45F, -45.65F, 16.9F, 2.9F, 1.9F, 0.4F, CubeDeformation.NONE)
            .texOffs(130, 127).addBox(-40.85F, -15.85F, -17.3F, 2.9F, 1.9F, 0.4F, CubeDeformation.NONE)
            .texOffs(137, 127).addBox(39.95F, -15.85F, -17.3F, 2.9F, 1.9F, 0.4F, CubeDeformation.NONE)
            .texOffs(144, 127).addBox(-40.85F, -15.85F, 16.9F, 2.9F, 1.9F, 0.4F, CubeDeformation.NONE)
            .texOffs(151, 127).addBox(39.95F, -15.85F, 16.9F, 2.9F, 1.9F, 0.4F, SEDU)
            .texOffs(181, 109).addBox(-30.6F, -46.8F, 17.0F, 20.35F, 2.5F, 2.2F, NSDU)
            .texOffs(227, 109).addBox(-10.25F, -46.8F, 17.0F, 20.5F, 2.5F, 2.2F, NSDU)
            .texOffs(370, 109).addBox(10.25F, -46.8F, 17.0F, 20.35F, 2.5F, 2.2F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(369, 114).addBox(-6.8006F, -2.0025F, 0.0F, 13.6012F, 4.005F, 0.0F, N), PartPose.offsetAndRotation(16.9899F, -23.2006F, -39.0045F, -1.5208F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(0, 115).addBox(-6.8006F, -2.0025F, 0.0F, 13.6012F, 4.005F, 0.0F, N), PartPose.offsetAndRotation(-16.9899F, -23.2006F, -39.0045F, 1.5208F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(300, 120).addBox(-6.8006F, -2.0F, 0.0F, 13.6012F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(17.09F, -23.2006F, -35.0F, -1.5708F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(328, 120).addBox(-6.8006F, -2.0F, 0.0F, 13.6012F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-17.09F, -23.2006F, -35.0F, 1.5708F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(467, 63).addBox(-9.0F, -6.8006F, 0.0F, 18.0F, 13.6012F, 0.0F, N), PartPose.offsetAndRotation(17.09F, -23.2006F, -24.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(103, 74).addBox(-9.0F, -6.8006F, 0.0F, 18.0F, 13.6012F, 0.0F, N), PartPose.offsetAndRotation(-17.09F, -23.2006F, -24.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(210, 50).addBox(-13.0F, -6.8006F, 0.0F, 26.0F, 13.6012F, 0.0F, N), PartPose.offsetAndRotation(17.09F, -23.2006F, -2.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(89, 60).addBox(-13.0F, -6.8006F, 0.0F, 26.0F, 13.6012F, 0.0F, N), PartPose.offsetAndRotation(-17.09F, -23.2006F, -2.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(0, 61).addBox(-13.0F, -6.8006F, 0.0F, 26.0F, 13.6012F, 0.0F, N), PartPose.offsetAndRotation(17.09F, -23.2006F, 24.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(262, 63).addBox(-13.0F, -6.8006F, 0.0F, 26.0F, 13.6012F, 0.0F, N), PartPose.offsetAndRotation(-17.09F, -23.2006F, 24.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(410, 17).addBox(-13.0F, -7.7996F, 0.0F, 26.0F, 15.5992F, 0.0F, N), PartPose.offsetAndRotation(17.0899F, -37.8008F, 24.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(0, 30).addBox(-13.0F, -7.7996F, 0.0F, 26.0F, 15.5992F, 0.0F, N), PartPose.offsetAndRotation(-17.0899F, -37.8008F, 24.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(220, 98).addBox(-7.7996F, -2.8F, 0.0F, 15.5992F, 5.6F, 0.0F, N), PartPose.offsetAndRotation(17.0899F, -37.8008F, 39.8F, -1.5708F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(252, 98).addBox(-7.7996F, -2.8F, 0.0F, 15.5992F, 5.6F, 0.0F, N), PartPose.offsetAndRotation(-17.0899F, -37.8008F, 39.8F, 1.5708F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(0, 110).addBox(-11.0F, -2.1F, 0.0F, 22.0F, 4.2F, 0.0F, N), PartPose.offsetAndRotation(17.1F, -28.1F, -29.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(44, 110).addBox(-11.0F, -2.1F, 0.0F, 22.0F, 4.2F, 0.0F, N), PartPose.offsetAndRotation(-17.1F, -28.1F, -29.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(0, 97).addBox(-6.1F, -4.0F, 0.0F, 12.2F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-6.5F, -35.6F, 44.52F, -3.1416F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(100, 88).addBox(-7.0F, -4.8F, 0.0F, 14.0F, 9.6F, 0.0F, N), PartPose.offsetAndRotation(17.42F, -36.2F, -27.0F, 3.1416F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(206, 78).addBox(-9.0F, -4.8F, 0.0F, 18.0F, 9.6F, 0.0F, N), PartPose.offsetAndRotation(17.42F, -36.2F, 15.0F, 3.1416F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(185, 88).addBox(-6.0F, -4.8F, 0.0F, 12.0F, 9.6F, 0.0F, N), PartPose.offsetAndRotation(-17.42F, -36.2F, -28.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(36, 88).addBox(-8.0F, -4.8F, 0.0F, 16.0F, 9.6F, 0.0F, N), PartPose.offsetAndRotation(-17.42F, -36.2F, 18.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(482, 88).addBox(-3.4F, -4.1F, 0.0F, 6.8F, 8.2F, 0.0F, N), PartPose.offsetAndRotation(-17.77F, -35.9F, -6.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(0, 127).addBox(-2.1084F, -1.1913F, 0.0F, 3.9973F, 2.941F, 0.0F, N), PartPose.offsetAndRotation(-5.2F, -48.68F, -4.7F, 0.5363F, 0.9151F, 0.6435F));
        trim.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(8, 127).addBox(-2.1084F, -1.1913F, 0.0F, 3.9973F, 2.941F, 0.0F, N), PartPose.offsetAndRotation(5.2F, -48.68F, -4.7F, 2.6053F, 0.9151F, 2.4981F));
        trim.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(16, 127).addBox(-1.9096F, -1.0003F, 0.0F, 3.6436F, 2.2704F, 0.0F, N), PartPose.offsetAndRotation(-4.5F, -50.68F, -4.7F, 0.1002F, 0.8503F, 0.9043F));
        trim.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(24, 127).addBox(-1.734F, -1.0003F, 0.0F, 3.6436F, 2.2704F, 0.0F, N), PartPose.offsetAndRotation(4.5F, -50.68F, -4.7F, 0.1002F, -0.8503F, -0.9043F));
        trim.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(494, 119).addBox(-2.6583F, -1.6502F, 0.0F, 4.6042F, 3.3218F, 0.0F, N), PartPose.offsetAndRotation(-1.9F, -51.5F, -4.7F, -0.9057F, 0.0044F, -0.0491F));
        trim.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(156, 120).addBox(-1.9459F, -1.6502F, 0.0F, 4.6042F, 3.3218F, 0.0F, N), PartPose.offsetAndRotation(1.9F, -51.5F, -4.7F, -0.9057F, -0.0044F, 0.0491F));
        trim.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(494, 115).addBox(-4.4235F, -1.6099F, 0.0F, 8.8462F, 3.2797F, 0.0F, N), PartPose.offsetAndRotation(-6.1F, -49.01F, 1.0F, 0.5403F, 1.5443F, 0.5404F));
        trim.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(396, 119).addBox(-4.4235F, -1.6099F, 0.0F, 8.8462F, 3.2797F, 0.0F, N), PartPose.offsetAndRotation(6.1F, -49.01F, 1.0F, 2.6013F, 1.5443F, 2.6012F));
        trim.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(412, 124).addBox(-4.4077F, -1.172F, 0.0F, 8.8146F, 2.3761F, 0.0F, N), PartPose.offsetAndRotation(-5.4F, -51.56F, 1.0F, 0.1586F, 1.5413F, 0.7987F));
        trim.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(430, 124).addBox(-4.4069F, -1.172F, 0.0F, 8.8146F, 2.3761F, 0.0F, N), PartPose.offsetAndRotation(5.4F, -51.56F, 1.0F, 0.1586F, -1.5413F, -0.7987F));
        trim.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(397, 114).addBox(-4.4534F, -2.4515F, 0.0F, 8.9045F, 4.803F, 0.0F, N), PartPose.offsetAndRotation(-2.35F, -52.6F, 1.0F, -0.7529F, 1.539F, 0.7751F));
        trim.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(334, 115).addBox(-4.4511F, -2.4515F, 0.0F, 8.9045F, 4.803F, 0.0F, N), PartPose.offsetAndRotation(2.35F, -52.6F, 1.0F, -0.7529F, -1.539F, -0.7751F));
        trim.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(414, 120).addBox(-1.7139F, -1.4135F, 0.0F, 3.5178F, 3.1756F, 0.0F, N), PartPose.offsetAndRotation(-5.7F, -48.86F, 6.7F, -2.5648F, 1.1282F, -2.5176F));
        trim.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(422, 120).addBox(-1.7139F, -1.4135F, 0.0F, 3.5178F, 3.1756F, 0.0F, N), PartPose.offsetAndRotation(5.7F, -48.86F, 6.7F, -0.5768F, 1.1282F, -0.624F));
        trim.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(32, 127).addBox(-1.5277F, -1.0887F, 0.0F, 3.1444F, 2.3543F, 0.0F, N), PartPose.offsetAndRotation(-5.0F, -51.16F, 6.7F, -2.9686F, 1.0739F, -2.2506F));
        trim.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(39, 127).addBox(-1.6167F, -1.0887F, 0.0F, 3.1444F, 2.3543F, 0.0F, N), PartPose.offsetAndRotation(5.0F, -51.16F, 6.7F, -2.9686F, -1.0739F, 2.2506F));
        trim.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(381, 126).addBox(-2.1773F, -1.436F, 0.0F, 4.8041F, 2.8808F, 0.0F, N), PartPose.offsetAndRotation(-2.15F, -52.1F, 6.7F, 2.0101F, 0.0019F, 3.096F));
        trim.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(391, 126).addBox(-2.6269F, -1.436F, 0.0F, 4.8041F, 2.8808F, 0.0F, N), PartPose.offsetAndRotation(2.15F, -52.1F, 6.7F, 2.0101F, -0.0019F, -3.096F));
        trim.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(153, 124).addBox(-5.2F, -1.28F, 0.0F, 10.4F, 2.56F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -48.68F, 8.0F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(465, 88).addBox(-3.8F, -3.8F, -0.4F, 7.6F, 7.6F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -49.6F, 24.0F, -1.6581F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(37, 150).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(8.0F, -50.6F, 12.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(297, 127).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(8.0F, -50.4F, 12.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(302, 127).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(8.0F, -51.1F, 12.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(88, 110).addBox(-9.6385F, -1.5F, -0.9F, 19.2769F, 3.0F, 1.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(6.1F, -10.0F, -50.3F, 0.0F, -1.0375F, 0.0F));
        trim.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(131, 110).addBox(-9.6385F, -1.5F, -0.9F, 19.2769F, 3.0F, 1.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(-6.1F, -10.0F, -50.3F, -3.1416F, -1.0375F, 3.1416F));
        trim.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(307, 127).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -4.0F, -58.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(73, 150).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -1.0F, -58.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(209, 150).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -23.0F, -54.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(212, 150).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -25.2F, -54.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(314, 115).addBox(-4.0F, -3.0F, -0.8038F, 8.0F, 3.0F, 1.6077F, D), PartPose.offsetAndRotation(3.8F, -16.0F, -50.6F, -1.309F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(314, 115).addBox(-4.0F, -3.0F, -0.8038F, 8.0F, 3.0F, 1.6077F, D), PartPose.offsetAndRotation(3.8F, -16.0F, -50.6F, -0.7854F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(314, 115).addBox(-4.0F, -3.0F, -0.8038F, 8.0F, 3.0F, 1.6077F, D), PartPose.offsetAndRotation(3.8F, -16.0F, -50.6F, -0.2618F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(314, 115).addBox(-4.0F, -3.0F, -0.8038F, 8.0F, 3.0F, 1.6077F, D), PartPose.offsetAndRotation(3.8F, -16.0F, -50.6F, 0.2618F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(314, 115).addBox(-4.0F, -3.0F, -0.8038F, 8.0F, 3.0F, 1.6077F, D), PartPose.offsetAndRotation(3.8F, -16.0F, -50.6F, 0.7854F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(314, 115).addBox(-4.0F, -3.0F, -0.8038F, 8.0F, 3.0F, 1.6077F, D), PartPose.offsetAndRotation(3.8F, -16.0F, -50.6F, 1.309F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(314, 115).addBox(-4.0F, -3.0F, -0.8038F, 8.0F, 3.0F, 1.6077F, D), PartPose.offsetAndRotation(3.8F, -16.0F, -50.6F, 1.8326F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(314, 115).addBox(-4.0F, -3.0F, -0.8038F, 8.0F, 3.0F, 1.6077F, D), PartPose.offsetAndRotation(3.8F, -16.0F, -50.6F, 2.3562F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(314, 115).addBox(-4.0F, -3.0F, -0.8038F, 8.0F, 3.0F, 1.6077F, D), PartPose.offsetAndRotation(3.8F, -16.0F, -50.6F, 2.8798F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(314, 115).addBox(-4.0F, -3.0F, -0.8038F, 8.0F, 3.0F, 1.6077F, D), PartPose.offsetAndRotation(3.8F, -16.0F, -50.6F, -2.8798F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(314, 115).addBox(-4.0F, -3.0F, -0.8038F, 8.0F, 3.0F, 1.6077F, D), PartPose.offsetAndRotation(3.8F, -16.0F, -50.6F, -2.3562F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(314, 115).addBox(-4.0F, -3.0F, -0.8038F, 8.0F, 3.0F, 1.6077F, D), PartPose.offsetAndRotation(3.8F, -16.0F, -50.6F, -1.8326F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(73, 98).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(3.8F, -20.0F, -50.6F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(435, 115).addBox(-2.25F, -2.25F, 0.0F, 4.5F, 4.5F, 0.0F, N), PartPose.offsetAndRotation(3.8F, -20.0F, -50.6F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(435, 115).addBox(-2.25F, -2.25F, 0.0F, 4.5F, 4.5F, 0.0F, N), PartPose.offsetAndRotation(3.8F, -21.2F, -50.6F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(215, 150).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(3.8F, -21.2F, -50.6F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(215, 150).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(3.8F, -22.8F, -50.6F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(314, 115).addBox(-4.0F, -3.0F, -0.8038F, 8.0F, 3.0F, 1.6077F, D), PartPose.offsetAndRotation(-3.8F, -16.0F, -50.6F, -1.309F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(314, 115).addBox(-4.0F, -3.0F, -0.8038F, 8.0F, 3.0F, 1.6077F, D), PartPose.offsetAndRotation(-3.8F, -16.0F, -50.6F, -0.7854F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(314, 115).addBox(-4.0F, -3.0F, -0.8038F, 8.0F, 3.0F, 1.6077F, D), PartPose.offsetAndRotation(-3.8F, -16.0F, -50.6F, -0.2618F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(314, 115).addBox(-4.0F, -3.0F, -0.8038F, 8.0F, 3.0F, 1.6077F, D), PartPose.offsetAndRotation(-3.8F, -16.0F, -50.6F, 0.2618F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(314, 115).addBox(-4.0F, -3.0F, -0.8038F, 8.0F, 3.0F, 1.6077F, D), PartPose.offsetAndRotation(-3.8F, -16.0F, -50.6F, 0.7854F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(314, 115).addBox(-4.0F, -3.0F, -0.8038F, 8.0F, 3.0F, 1.6077F, D), PartPose.offsetAndRotation(-3.8F, -16.0F, -50.6F, 1.309F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(314, 115).addBox(-4.0F, -3.0F, -0.8038F, 8.0F, 3.0F, 1.6077F, D), PartPose.offsetAndRotation(-3.8F, -16.0F, -50.6F, 1.8326F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(314, 115).addBox(-4.0F, -3.0F, -0.8038F, 8.0F, 3.0F, 1.6077F, D), PartPose.offsetAndRotation(-3.8F, -16.0F, -50.6F, 2.3562F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(314, 115).addBox(-4.0F, -3.0F, -0.8038F, 8.0F, 3.0F, 1.6077F, D), PartPose.offsetAndRotation(-3.8F, -16.0F, -50.6F, 2.8798F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(314, 115).addBox(-4.0F, -3.0F, -0.8038F, 8.0F, 3.0F, 1.6077F, D), PartPose.offsetAndRotation(-3.8F, -16.0F, -50.6F, -2.8798F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(314, 115).addBox(-4.0F, -3.0F, -0.8038F, 8.0F, 3.0F, 1.6077F, D), PartPose.offsetAndRotation(-3.8F, -16.0F, -50.6F, -2.3562F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(314, 115).addBox(-4.0F, -3.0F, -0.8038F, 8.0F, 3.0F, 1.6077F, D), PartPose.offsetAndRotation(-3.8F, -16.0F, -50.6F, -1.8326F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(73, 98).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(-3.8F, -20.0F, -50.6F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(435, 115).addBox(-2.25F, -2.25F, 0.0F, 4.5F, 4.5F, 0.0F, N), PartPose.offsetAndRotation(-3.8F, -20.0F, -50.6F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(435, 115).addBox(-2.25F, -2.25F, 0.0F, 4.5F, 4.5F, 0.0F, N), PartPose.offsetAndRotation(-3.8F, -21.2F, -50.6F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(215, 150).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-3.8F, -21.2F, -50.6F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(215, 150).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-3.8F, -22.8F, -50.6F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(89, 150).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(11.9F, -6.0F, 4.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(93, 150).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-11.9F, -6.0F, 4.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(97, 150).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(11.9F, -6.0F, 18.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(101, 150).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-11.9F, -6.0F, 18.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(132, 98).addBox(-1.6627F, -2.95F, -7.5F, 3.3254F, 5.9F, 0.2F, NSWDU), PartPose.offsetAndRotation(13.95F, -6.0F, 4.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(132, 98).addBox(-1.6627F, -2.95F, -7.5F, 3.3254F, 5.9F, 0.2F, NSD), PartPose.offsetAndRotation(13.95F, -6.0F, 4.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(132, 98).addBox(-1.6627F, -2.95F, -7.5F, 3.3254F, 5.9F, 0.2F, NSD), PartPose.offsetAndRotation(13.95F, -6.0F, 4.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(132, 98).addBox(-1.6627F, -2.95F, -7.5F, 3.3254F, 5.9F, 0.2F, SD), PartPose.offsetAndRotation(13.95F, -6.0F, 4.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(132, 98).addBox(-1.6627F, -2.95F, -7.5F, 3.3254F, 5.9F, 0.2F, SD), PartPose.offsetAndRotation(13.95F, -6.0F, 4.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(132, 98).addBox(-1.6627F, -2.95F, -7.5F, 3.3254F, 5.9F, 0.2F, NSD), PartPose.offsetAndRotation(13.95F, -6.0F, 4.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(132, 98).addBox(-1.6627F, -2.95F, -7.5F, 3.3254F, 5.9F, 0.2F, NSD), PartPose.offsetAndRotation(13.95F, -6.0F, 4.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(132, 98).addBox(-1.6627F, -2.95F, -7.5F, 3.3254F, 5.9F, 0.2F, NSEDU), PartPose.offsetAndRotation(13.95F, -6.0F, 4.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(132, 98).addBox(-1.6627F, -2.95F, -7.5F, 3.3254F, 5.9F, 0.2F, NSWDU), PartPose.offsetAndRotation(-13.95F, -6.0F, 4.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(132, 98).addBox(-1.6627F, -2.95F, -7.5F, 3.3254F, 5.9F, 0.2F, NSU), PartPose.offsetAndRotation(-13.95F, -6.0F, 4.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(132, 98).addBox(-1.6627F, -2.95F, -7.5F, 3.3254F, 5.9F, 0.2F, NSU), PartPose.offsetAndRotation(-13.95F, -6.0F, 4.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(132, 98).addBox(-1.6627F, -2.95F, -7.5F, 3.3254F, 5.9F, 0.2F, SU), PartPose.offsetAndRotation(-13.95F, -6.0F, 4.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(132, 98).addBox(-1.6627F, -2.95F, -7.5F, 3.3254F, 5.9F, 0.2F, SU), PartPose.offsetAndRotation(-13.95F, -6.0F, 4.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(132, 98).addBox(-1.6627F, -2.95F, -7.5F, 3.3254F, 5.9F, 0.2F, NSU), PartPose.offsetAndRotation(-13.95F, -6.0F, 4.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(132, 98).addBox(-1.6627F, -2.95F, -7.5F, 3.3254F, 5.9F, 0.2F, NSU), PartPose.offsetAndRotation(-13.95F, -6.0F, 4.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(132, 98).addBox(-1.6627F, -2.95F, -7.5F, 3.3254F, 5.9F, 0.2F, NSEDU), PartPose.offsetAndRotation(-13.95F, -6.0F, 4.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(132, 98).addBox(-1.6627F, -2.95F, -7.5F, 3.3254F, 5.9F, 0.2F, NSWDU), PartPose.offsetAndRotation(13.95F, -6.0F, 18.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(132, 98).addBox(-1.6627F, -2.95F, -7.5F, 3.3254F, 5.9F, 0.2F, NSD), PartPose.offsetAndRotation(13.95F, -6.0F, 18.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(132, 98).addBox(-1.6627F, -2.95F, -7.5F, 3.3254F, 5.9F, 0.2F, NSD), PartPose.offsetAndRotation(13.95F, -6.0F, 18.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(132, 98).addBox(-1.6627F, -2.95F, -7.5F, 3.3254F, 5.9F, 0.2F, S), PartPose.offsetAndRotation(13.95F, -6.0F, 18.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(132, 98).addBox(-1.6627F, -2.95F, -7.5F, 3.3254F, 5.9F, 0.2F, SD), PartPose.offsetAndRotation(13.95F, -6.0F, 18.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(132, 98).addBox(-1.6627F, -2.95F, -7.5F, 3.3254F, 5.9F, 0.2F, NSD), PartPose.offsetAndRotation(13.95F, -6.0F, 18.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(132, 98).addBox(-1.6627F, -2.95F, -7.5F, 3.3254F, 5.9F, 0.2F, NSD), PartPose.offsetAndRotation(13.95F, -6.0F, 18.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(132, 98).addBox(-1.6627F, -2.95F, -7.5F, 3.3254F, 5.9F, 0.2F, NSEDU), PartPose.offsetAndRotation(13.95F, -6.0F, 18.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(132, 98).addBox(-1.6627F, -2.95F, -7.5F, 3.3254F, 5.9F, 0.2F, NSWDU), PartPose.offsetAndRotation(-13.95F, -6.0F, 18.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(132, 98).addBox(-1.6627F, -2.95F, -7.5F, 3.3254F, 5.9F, 0.2F, NSU), PartPose.offsetAndRotation(-13.95F, -6.0F, 18.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(132, 98).addBox(-1.6627F, -2.95F, -7.5F, 3.3254F, 5.9F, 0.2F, NSU), PartPose.offsetAndRotation(-13.95F, -6.0F, 18.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(132, 98).addBox(-1.6627F, -2.95F, -7.5F, 3.3254F, 5.9F, 0.2F, SU), PartPose.offsetAndRotation(-13.95F, -6.0F, 18.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(132, 98).addBox(-1.6627F, -2.95F, -7.5F, 3.3254F, 5.9F, 0.2F, SU), PartPose.offsetAndRotation(-13.95F, -6.0F, 18.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(132, 98).addBox(-1.6627F, -2.95F, -7.5F, 3.3254F, 5.9F, 0.2F, NSU), PartPose.offsetAndRotation(-13.95F, -6.0F, 18.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(132, 98).addBox(-1.6627F, -2.95F, -7.5F, 3.3254F, 5.9F, 0.2F, NSU), PartPose.offsetAndRotation(-13.95F, -6.0F, 18.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(132, 98).addBox(-1.6627F, -2.95F, -7.5F, 3.3254F, 5.9F, 0.2F, NSEDU), PartPose.offsetAndRotation(-13.95F, -6.0F, 18.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(151, 104).addBox(-1.1139F, -5.6F, -1.5F, 2.2278F, 2.24F, 3.0F, NSDU), PartPose.offsetAndRotation(-5.0F, -21.4F, 45.5F, 0.0F, 0.0F, 0.1963F));
        trim.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(151, 104).addBox(-1.1139F, -5.6F, -1.5F, 2.2278F, 2.24F, 3.0F, NSDU), PartPose.offsetAndRotation(-5.0F, -21.4F, 45.5F, 0.0F, 0.0F, 0.589F));
        trim.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(151, 104).addBox(-1.1139F, -5.6F, -1.5F, 2.2278F, 2.24F, 3.0F, NSDU), PartPose.offsetAndRotation(-5.0F, -21.4F, 45.5F, 0.0F, 0.0F, 0.9817F));
        trim.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(151, 104).addBox(-1.1139F, -5.6F, -1.5F, 2.2278F, 2.24F, 3.0F, SDU), PartPose.offsetAndRotation(-5.0F, -21.4F, 45.5F, 0.0F, 0.0F, 1.3744F));
        trim.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(151, 104).addBox(-1.1139F, -5.6F, -1.5F, 2.2278F, 2.24F, 3.0F, SDU), PartPose.offsetAndRotation(-5.0F, -21.4F, 45.5F, 0.0F, 0.0F, 1.7671F));
        trim.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(151, 104).addBox(-1.1139F, -5.6F, -1.5F, 2.2278F, 2.24F, 3.0F, SDU), PartPose.offsetAndRotation(-5.0F, -21.4F, 45.5F, 0.0F, 0.0F, 2.1598F));
        trim.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(151, 104).addBox(-1.1139F, -5.6F, -1.5F, 2.2278F, 2.24F, 3.0F, SDU), PartPose.offsetAndRotation(-5.0F, -21.4F, 45.5F, 0.0F, 0.0F, 2.5525F));
    }

    private static void trim2(PartDefinition root) {
        PartDefinition trim = root.getChild("trim");
        trim.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(151, 104).addBox(-1.1139F, -5.6F, -1.5F, 2.2278F, 2.24F, 3.0F, SDU), PartPose.offsetAndRotation(-5.0F, -21.4F, 45.5F, 0.0F, 0.0F, 2.9452F));
        trim.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(151, 104).addBox(-1.1139F, -5.6F, -1.5F, 2.2278F, 2.24F, 3.0F, SDU), PartPose.offsetAndRotation(-5.0F, -21.4F, 45.5F, 0.0F, 0.0F, -2.9452F));
        trim.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(151, 104).addBox(-1.1139F, -5.6F, -1.5F, 2.2278F, 2.24F, 3.0F, SDU), PartPose.offsetAndRotation(-5.0F, -21.4F, 45.5F, 0.0F, 0.0F, -2.5525F));
        trim.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(151, 104).addBox(-1.1139F, -5.6F, -1.5F, 2.2278F, 2.24F, 3.0F, SDU), PartPose.offsetAndRotation(-5.0F, -21.4F, 45.5F, 0.0F, 0.0F, -2.1598F));
        trim.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(151, 104).addBox(-1.1139F, -5.6F, -1.5F, 2.2278F, 2.24F, 3.0F, SDU), PartPose.offsetAndRotation(-5.0F, -21.4F, 45.5F, 0.0F, 0.0F, -1.7671F));
        trim.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(151, 104).addBox(-1.1139F, -5.6F, -1.5F, 2.2278F, 2.24F, 3.0F, SDU), PartPose.offsetAndRotation(-5.0F, -21.4F, 45.5F, 0.0F, 0.0F, -1.3744F));
        trim.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(151, 104).addBox(-1.1139F, -5.6F, -1.5F, 2.2278F, 2.24F, 3.0F, NSDU), PartPose.offsetAndRotation(-5.0F, -21.4F, 45.5F, 0.0F, 0.0F, -0.9817F));
        trim.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(151, 104).addBox(-1.1139F, -5.6F, -1.5F, 2.2278F, 2.24F, 3.0F, NSDU), PartPose.offsetAndRotation(-5.0F, -21.4F, 45.5F, 0.0F, 0.0F, -0.589F));
        trim.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(151, 104).addBox(-1.1139F, -5.6F, -1.5F, 2.2278F, 2.24F, 3.0F, NSDU), PartPose.offsetAndRotation(-5.0F, -21.4F, 45.5F, 0.0F, 0.0F, -0.1963F));
        trim.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(59, 98).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(-5.0F, -21.4F, 46.2F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(220, 127).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-5.0F, -21.4F, 46.32F, 3.1416F, 0.0F, 3.1416F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(462, 120).addBox(-18.0F, -26.8F, -10.6F, 0.7F, 2.4F, 1.2F, NSWDU)
            .texOffs(292, 127).addBox(-18.2F, -25.4F, -10.5F, 0.3F, 0.6F, 1.9F, NSWDU)
            .texOffs(352, 148).addBox(-18.6F, -21.9F, 0.5F, 1.7F, 1.0F, 1.0F, NSWDU)
            .texOffs(358, 148).addBox(-18.6F, -31.9F, 0.5F, 1.7F, 1.0F, 1.0F, NSWDU)
            .texOffs(510, 0).addBox(16.85F, -22.4F, -37.0F, 0.35F, 8.8F, 0.4F, CubeDeformation.NONE)
            .texOffs(510, 10).addBox(16.85F, -22.4F, -21.4F, 0.35F, 8.8F, 0.4F, CubeDeformation.NONE)
            .texOffs(510, 20).addBox(-17.25F, -22.4F, -37.0F, 0.35F, 8.8F, 0.4F, CubeDeformation.NONE)
            .texOffs(510, 30).addBox(-17.25F, -22.4F, -21.4F, 0.35F, 8.8F, 0.4F, CubeDeformation.NONE)
            .texOffs(510, 40).addBox(-17.25F, -22.4F, 28.6F, 0.35F, 8.8F, 0.4F, CubeDeformation.NONE)
            .texOffs(509, 50).addBox(-17.25F, -22.4F, 39.6F, 0.35F, 8.8F, 0.4F, CubeDeformation.NONE)
            .texOffs(509, 60).addBox(16.85F, -22.4F, 28.6F, 0.35F, 8.8F, 0.4F, CubeDeformation.NONE)
            .texOffs(509, 70).addBox(16.85F, -22.4F, 39.6F, 0.35F, 8.8F, 0.4F, CubeDeformation.NONE)
            .texOffs(55, 146).addBox(-4.4F, -50.4F, -6.0F, 8.8F, 1.04F, 0.0F, N)
            .texOffs(409, 152).addBox(-3.0F, -50.6F, -6.0F, 6.0F, 0.2F, 0.0F, N)
            .texOffs(503, 49).addBox(-0.7F, -24.4F, -51.0F, 1.4F, 12.4F, 0.8F, NSWED)
            .texOffs(327, 142).addBox(0.0F, -10.2F, 46.9F, 16.4F, 1.2F, 0.3F, SEDU)
            .texOffs(361, 142).addBox(-16.4F, -10.2F, 46.9F, 16.4F, 1.2F, 0.3F, SWDU)
            .texOffs(218, 150).addBox(-7.5F, -21.7F, 46.0F, 0.6F, 0.6F, 0.6F, SWEDU)
            .texOffs(218, 150).addBox(-5.9798F, -23.7923F, 46.0F, 0.6F, 0.6F, 0.6F, SWEDU)
            .texOffs(218, 150).addBox(-3.5202F, -22.9931F, 46.0F, 0.6F, 0.6F, 0.6F, SWEDU)
            .texOffs(218, 150).addBox(-3.5202F, -20.4069F, 46.0F, 0.6F, 0.6F, 0.6F, SWEDU)
            .texOffs(218, 150).addBox(-5.9798F, -19.6077F, 46.0F, 0.6F, 0.6F, 0.6F, SWEDU)
            .texOffs(167, 146).addBox(8.0F, -15.74F, 45.26F, 5.0F, 0.68F, 0.68F, NSDU)
            .texOffs(179, 146).addBox(8.0F, -20.1686F, 45.26F, 5.0F, 0.68F, 0.68F, SDU)
            .texOffs(191, 146).addBox(8.0F, -24.5971F, 45.26F, 5.0F, 0.68F, 0.68F, NSDU)
            .texOffs(203, 146).addBox(8.0F, -29.0257F, 45.26F, 5.0F, 0.68F, 0.68F, NSDU)
            .texOffs(215, 146).addBox(8.0F, -33.4543F, 45.26F, 5.0F, 0.68F, 0.68F, NSDU)
            .texOffs(227, 146).addBox(8.0F, -37.8829F, 45.26F, 5.0F, 0.68F, 0.68F, NSDU)
            .texOffs(239, 146).addBox(8.0F, -42.3114F, 45.26F, 5.0F, 0.68F, 0.68F, NSDU)
            .texOffs(364, 148).addBox(11.85F, -45.15F, 43.9F, 2.3F, 1.4F, 0.4F, SWEDU)
            .texOffs(370, 148).addBox(1.25F, -45.15F, 43.9F, 2.3F, 1.4F, 0.4F, SWEDU)
            .texOffs(376, 148).addBox(-1.15F, -45.15F, 43.9F, 2.3F, 1.4F, 0.4F, SWEDU)
            .texOffs(382, 148).addBox(-3.55F, -45.15F, 43.9F, 2.3F, 1.4F, 0.4F, SWEDU)
            .texOffs(388, 148).addBox(-14.15F, -45.15F, 43.9F, 2.3F, 1.4F, 0.4F, CubeDeformation.NONE)
            .texOffs(394, 148).addBox(8.85F, -39.75F, -43.8F, 2.3F, 1.4F, 0.4F, NEDU)
            .texOffs(400, 148).addBox(-11.15F, -39.75F, -43.8F, 2.3F, 1.4F, 0.4F, NWEDU), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(0, 130).addBox(-39.5F, -0.3F, -0.3F, 79.0F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(16.4F, -47.0F, 3.5F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(150, 140).addBox(-40.0F, -12.4F, -17.3F, 18.25F, 1.0F, 0.65F, NSWDU)
            .texOffs(188, 140).addBox(-21.75F, -12.4F, -17.3F, 18.15F, 1.0F, 0.65F, NSEDU)
            .texOffs(302, 140).addBox(25.6F, -12.4F, -17.3F, 17.4F, 1.0F, 0.65F, CubeDeformation.NONE)
            .texOffs(226, 140).addBox(-40.0F, -12.4F, 16.5F, 18.25F, 1.0F, 0.65F, NSWDU)
            .texOffs(264, 140).addBox(-21.75F, -12.4F, 16.5F, 18.15F, 1.0F, 0.65F, NSEDU)
            .texOffs(339, 140).addBox(25.6F, -12.4F, 16.5F, 17.4F, 1.0F, 0.65F, CubeDeformation.NONE)
            .texOffs(479, 151).addBox(-37.0F, -14.0F, -17.2F, 16.0F, 0.4F, 0.35F, CubeDeformation.NONE)
            .texOffs(148, 152).addBox(-37.0F, -22.4F, -17.2F, 16.0F, 0.4F, 0.35F, CubeDeformation.NONE)
            .texOffs(452, 148).addBox(-30.0F, -15.8F, -17.15F, 2.0F, 1.2F, 0.45F, CubeDeformation.NONE)
            .texOffs(181, 152).addBox(-37.0F, -14.0F, 16.9F, 16.0F, 0.4F, 0.35F, CubeDeformation.NONE)
            .texOffs(214, 152).addBox(-37.0F, -22.4F, 16.9F, 16.0F, 0.4F, 0.35F, CubeDeformation.NONE)
            .texOffs(457, 148).addBox(-30.0F, -15.8F, 16.95F, 2.0F, 1.2F, 0.45F, CubeDeformation.NONE)
            .texOffs(247, 152).addBox(28.6F, -14.0F, 16.9F, 11.4F, 0.4F, 0.35F, CubeDeformation.NONE)
            .texOffs(271, 152).addBox(28.6F, -22.4F, 16.9F, 11.4F, 0.4F, 0.35F, SWEDU)
            .texOffs(462, 148).addBox(33.3F, -15.8F, 16.95F, 2.0F, 1.2F, 0.45F, CubeDeformation.NONE)
            .texOffs(295, 152).addBox(28.6F, -14.0F, -17.2F, 11.4F, 0.4F, 0.35F, CubeDeformation.NONE)
            .texOffs(319, 152).addBox(28.6F, -22.4F, -17.2F, 11.4F, 0.4F, 0.35F, NWEDU)
            .texOffs(467, 148).addBox(33.3F, -15.8F, -17.15F, 2.0F, 1.2F, 0.45F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(0, 132).addBox(-39.5F, -0.3F, -0.3F, 79.0F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-16.4F, -47.0F, 3.5F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(490, 140).addBox(-5.0F, -0.35F, -0.35F, 10.0F, 0.7F, 0.7F, SWEDU), PartPose.offsetAndRotation(-18.4F, -26.4F, 1.0F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(490, 142).addBox(-5.2F, -0.72F, 0.0F, 10.4F, 1.44F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -50.68F, 8.0F, 3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(343, 152).addBox(-3.8F, -0.1333F, 0.0F, 7.6F, 0.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -51.4667F, 8.0F, 3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(408, 146).addBox(-1.6F, -0.75F, -0.3107F, 3.2F, 0.75F, 0.6213F, D), PartPose.offsetAndRotation(8.0F, -49.0F, 12.0F, -1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(416, 146).addBox(-1.6F, -0.75F, -0.3107F, 3.2F, 0.75F, 0.6213F, D), PartPose.offsetAndRotation(8.0F, -49.0F, 12.0F, -0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(424, 146).addBox(-1.6F, -0.75F, -0.3107F, 3.2F, 0.75F, 0.6213F, D), PartPose.offsetAndRotation(8.0F, -49.0F, 12.0F, 0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(432, 146).addBox(-1.6F, -0.75F, -0.3107F, 3.2F, 0.75F, 0.6213F, D), PartPose.offsetAndRotation(8.0F, -49.0F, 12.0F, 1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(440, 146).addBox(-1.6F, -0.75F, -0.3107F, 3.2F, 0.75F, 0.6213F, D), PartPose.offsetAndRotation(8.0F, -49.0F, 12.0F, 1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(448, 146).addBox(-1.6F, -0.75F, -0.3107F, 3.2F, 0.75F, 0.6213F, D), PartPose.offsetAndRotation(8.0F, -49.0F, 12.0F, 2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(456, 146).addBox(-1.6F, -0.75F, -0.3107F, 3.2F, 0.75F, 0.6213F, D), PartPose.offsetAndRotation(8.0F, -49.0F, 12.0F, -2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(464, 146).addBox(-1.6F, -0.75F, -0.3107F, 3.2F, 0.75F, 0.6213F, D), PartPose.offsetAndRotation(8.0F, -49.0F, 12.0F, -1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(41, 150).addBox(-0.4971F, -1.2F, -0.35F, 0.9941F, 1.2F, 0.7F, D), PartPose.offsetAndRotation(8.0F, -50.75F, 12.0F, -1.5708F, 0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(45, 150).addBox(-0.4971F, -1.2F, -0.35F, 0.9941F, 1.2F, 0.7F, D), PartPose.offsetAndRotation(8.0F, -50.75F, 12.0F, -1.5708F, 1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(49, 150).addBox(-0.4971F, -1.2F, -0.35F, 0.9941F, 1.2F, 0.7F, D), PartPose.offsetAndRotation(8.0F, -50.75F, 12.0F, 1.5708F, 1.1781F, 3.1416F));
        trim_detail.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(53, 150).addBox(-0.4971F, -1.2F, -0.35F, 0.9941F, 1.2F, 0.7F, D), PartPose.offsetAndRotation(8.0F, -50.75F, 12.0F, 1.5708F, 0.3927F, 3.1416F));
        trim_detail.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(57, 150).addBox(-0.4971F, -1.2F, -0.35F, 0.9941F, 1.2F, 0.7F, D), PartPose.offsetAndRotation(8.0F, -50.75F, 12.0F, 1.5708F, -0.3927F, -3.1416F));
        trim_detail.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(61, 150).addBox(-0.4971F, -1.2F, -0.35F, 0.9941F, 1.2F, 0.7F, D), PartPose.offsetAndRotation(8.0F, -50.75F, 12.0F, 1.5708F, -1.1781F, -3.1416F));
        trim_detail.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(65, 150).addBox(-0.4971F, -1.2F, -0.35F, 0.9941F, 1.2F, 0.7F, D), PartPose.offsetAndRotation(8.0F, -50.75F, 12.0F, -1.5708F, -1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(69, 150).addBox(-0.4971F, -1.2F, -0.35F, 0.9941F, 1.2F, 0.7F, D), PartPose.offsetAndRotation(8.0F, -50.75F, 12.0F, -1.5708F, -0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(359, 152).addBox(-2.839F, -0.22F, -0.22F, 5.678F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(2.1F, -7.5F, -59.6F, 1.8602F, -1.1575F, -1.837F));
        trim_detail.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(421, 152).addBox(-2.0273F, -0.22F, -0.22F, 4.0546F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(1.9F, -6.9F, -64.1F, -0.753F, -1.2145F, 0.7854F));
        trim_detail.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(372, 152).addBox(-2.839F, -0.22F, -0.22F, 5.678F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(-2.1F, -7.5F, -59.6F, 1.2814F, -1.1575F, -1.3045F));
        trim_detail.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(431, 152).addBox(-2.0273F, -0.22F, -0.22F, 4.0546F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(-1.9F, -6.9F, -64.1F, -2.3886F, -1.2145F, 2.3562F));
        trim_detail.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(177, 104).addBox(-0.5F, -2.2F, -0.4F, 1.0F, 4.4F, 0.8F, NWEDU), PartPose.offsetAndRotation(0.0F, -12.6F, -62.8F, -1.3963F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(376, 140).addBox(-8.8F, -1.2F, -0.3899F, 17.6F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -12.8F, -58.0F, -1.2566F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(413, 140).addBox(-8.8F, -1.2F, -0.3899F, 17.6F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -12.8F, -58.0F, -0.6283F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(450, 140).addBox(-8.8F, -1.2F, -0.3899F, 17.6F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -12.8F, -58.0F, 0.0F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(0, 142).addBox(-8.8F, -1.2F, -0.3899F, 17.6F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -12.8F, -58.0F, 0.6283F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(37, 142).addBox(-8.8F, -1.2F, -0.3899F, 17.6F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -12.8F, -58.0F, 1.2566F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(74, 142).addBox(-8.8F, -1.2F, -0.3899F, 17.6F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -12.8F, -58.0F, 1.885F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(111, 142).addBox(-8.8F, -1.2F, -0.3899F, 17.6F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -12.8F, -58.0F, 2.5133F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(148, 142).addBox(-8.8F, -1.2F, -0.3899F, 17.6F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -12.8F, -58.0F, 3.1416F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(185, 142).addBox(-8.8F, -1.2F, -0.3899F, 17.6F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -12.8F, -58.0F, -2.5133F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(222, 142).addBox(-8.8F, -1.2F, -0.3899F, 17.6F, 1.2F, 0.7798F, D), PartPose.offsetAndRotation(0.0F, -12.8F, -58.0F, -1.885F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(472, 146).addBox(-1.6F, -0.8F, -0.3314F, 3.2F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(0.0F, -2.6F, -58.0F, -1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(480, 146).addBox(-1.6F, -0.8F, -0.3314F, 3.2F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(0.0F, -2.6F, -58.0F, -0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(488, 146).addBox(-1.6F, -0.8F, -0.3314F, 3.2F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(0.0F, -2.6F, -58.0F, 0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(496, 146).addBox(-1.6F, -0.8F, -0.3314F, 3.2F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(0.0F, -2.6F, -58.0F, 1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(504, 146).addBox(-1.6F, -0.8F, -0.3314F, 3.2F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(0.0F, -2.6F, -58.0F, 1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(0, 148).addBox(-1.6F, -0.8F, -0.3314F, 3.2F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(0.0F, -2.6F, -58.0F, 2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(8, 148).addBox(-1.6F, -0.8F, -0.3314F, 3.2F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(0.0F, -2.6F, -58.0F, -2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(16, 148).addBox(-1.6F, -0.8F, -0.3314F, 3.2F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(0.0F, -2.6F, -58.0F, -1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(24, 148).addBox(-1.5F, -0.3F, -0.3F, 3.0F, 0.6F, 0.6F, NSWDU), PartPose.offsetAndRotation(0.0F, -23.0F, -55.1F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(509, 126).addBox(-0.3175F, -1.1F, -0.55F, 0.6351F, 2.2F, 0.55F, N), PartPose.offsetAndRotation(0.0F, -24.1F, -54.0F, -3.1416F, 0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(365, 129).addBox(-0.3175F, -1.1F, -0.55F, 0.6351F, 2.2F, 0.55F, N), PartPose.offsetAndRotation(0.0F, -24.1F, -54.0F, -3.1416F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(368, 129).addBox(-0.3175F, -1.1F, -0.55F, 0.6351F, 2.2F, 0.55F, N), PartPose.offsetAndRotation(0.0F, -24.1F, -54.0F, 0.0F, 0.5236F, 3.1416F));
        trim_detail.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(371, 129).addBox(-0.3175F, -1.1F, -0.55F, 0.6351F, 2.2F, 0.55F, N), PartPose.offsetAndRotation(0.0F, -24.1F, -54.0F, 0.0F, -0.5236F, -3.1416F));
        trim_detail.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(374, 129).addBox(-0.3175F, -1.1F, -0.55F, 0.6351F, 2.2F, 0.55F, N), PartPose.offsetAndRotation(0.0F, -24.1F, -54.0F, -3.1416F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(377, 129).addBox(-0.3175F, -1.1F, -0.55F, 0.6351F, 2.2F, 0.55F, N), PartPose.offsetAndRotation(0.0F, -24.1F, -54.0F, -3.1416F, -0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(356, 120).addBox(-0.5627F, -2.1F, -0.6F, 1.1254F, 2.1F, 1.2F, D), PartPose.offsetAndRotation(3.8F, -20.6F, -50.6F, -1.5708F, 0.2618F, 0.0F));
        trim_detail.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(356, 120).addBox(-0.5627F, -2.1F, -0.6F, 1.1254F, 2.1F, 1.2F, D), PartPose.offsetAndRotation(3.8F, -20.6F, -50.6F, -1.5708F, 0.7854F, 0.0F));
        trim_detail.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(356, 120).addBox(-0.5627F, -2.1F, -0.6F, 1.1254F, 2.1F, 1.2F, D), PartPose.offsetAndRotation(3.8F, -20.6F, -50.6F, -1.5708F, 1.309F, 0.0F));
        trim_detail.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(356, 120).addBox(-0.5627F, -2.1F, -0.6F, 1.1254F, 2.1F, 1.2F, D), PartPose.offsetAndRotation(3.8F, -20.6F, -50.6F, 1.5708F, 1.309F, 3.1416F));
        trim_detail.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(356, 120).addBox(-0.5627F, -2.1F, -0.6F, 1.1254F, 2.1F, 1.2F, D), PartPose.offsetAndRotation(3.8F, -20.6F, -50.6F, 1.5708F, 0.7854F, 3.1416F));
        trim_detail.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(356, 120).addBox(-0.5627F, -2.1F, -0.6F, 1.1254F, 2.1F, 1.2F, D), PartPose.offsetAndRotation(3.8F, -20.6F, -50.6F, 1.5708F, 0.2618F, 3.1416F));
        trim_detail.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(356, 120).addBox(-0.5627F, -2.1F, -0.6F, 1.1254F, 2.1F, 1.2F, D), PartPose.offsetAndRotation(3.8F, -20.6F, -50.6F, 1.5708F, -0.2618F, -3.1416F));
        trim_detail.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(356, 120).addBox(-0.5627F, -2.1F, -0.6F, 1.1254F, 2.1F, 1.2F, D), PartPose.offsetAndRotation(3.8F, -20.6F, -50.6F, 1.5708F, -0.7854F, -3.1416F));
        trim_detail.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(356, 120).addBox(-0.5627F, -2.1F, -0.6F, 1.1254F, 2.1F, 1.2F, D), PartPose.offsetAndRotation(3.8F, -20.6F, -50.6F, 1.5708F, -1.309F, -3.1416F));
        trim_detail.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(356, 120).addBox(-0.5627F, -2.1F, -0.6F, 1.1254F, 2.1F, 1.2F, D), PartPose.offsetAndRotation(3.8F, -20.6F, -50.6F, -1.5708F, -1.309F, 0.0F));
        trim_detail.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(356, 120).addBox(-0.5627F, -2.1F, -0.6F, 1.1254F, 2.1F, 1.2F, D), PartPose.offsetAndRotation(3.8F, -20.6F, -50.6F, -1.5708F, -0.7854F, 0.0F));
        trim_detail.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(356, 120).addBox(-0.5627F, -2.1F, -0.6F, 1.1254F, 2.1F, 1.2F, D), PartPose.offsetAndRotation(3.8F, -20.6F, -50.6F, -1.5708F, -0.2618F, 0.0F));
        trim_detail.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(410, 127).addBox(-0.2899F, -0.7F, -0.8F, 0.5799F, 0.7F, 1.6F, D), PartPose.offsetAndRotation(3.8F, -22.0F, -50.6F, -1.5708F, 0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(410, 127).addBox(-0.2899F, -0.7F, -0.8F, 0.5799F, 0.7F, 1.6F, D), PartPose.offsetAndRotation(3.8F, -22.0F, -50.6F, -1.5708F, 1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(410, 127).addBox(-0.2899F, -0.7F, -0.8F, 0.5799F, 0.7F, 1.6F, D), PartPose.offsetAndRotation(3.8F, -22.0F, -50.6F, 1.5708F, 1.1781F, 3.1416F));
        trim_detail.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(410, 127).addBox(-0.2899F, -0.7F, -0.8F, 0.5799F, 0.7F, 1.6F, D), PartPose.offsetAndRotation(3.8F, -22.0F, -50.6F, 1.5708F, 0.3927F, 3.1416F));
        trim_detail.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(410, 127).addBox(-0.2899F, -0.7F, -0.8F, 0.5799F, 0.7F, 1.6F, D), PartPose.offsetAndRotation(3.8F, -22.0F, -50.6F, 1.5708F, -0.3927F, -3.1416F));
        trim_detail.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(410, 127).addBox(-0.2899F, -0.7F, -0.8F, 0.5799F, 0.7F, 1.6F, D), PartPose.offsetAndRotation(3.8F, -22.0F, -50.6F, 1.5708F, -1.1781F, -3.1416F));
        trim_detail.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(410, 127).addBox(-0.2899F, -0.7F, -0.8F, 0.5799F, 0.7F, 1.6F, D), PartPose.offsetAndRotation(3.8F, -22.0F, -50.6F, -1.5708F, -1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(410, 127).addBox(-0.2899F, -0.7F, -0.8F, 0.5799F, 0.7F, 1.6F, D), PartPose.offsetAndRotation(3.8F, -22.0F, -50.6F, -1.5708F, -0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(356, 120).addBox(-0.5627F, -2.1F, -0.6F, 1.1254F, 2.1F, 1.2F, D), PartPose.offsetAndRotation(-3.8F, -20.6F, -50.6F, -1.5708F, 0.2618F, 0.0F));
        trim_detail.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(356, 120).addBox(-0.5627F, -2.1F, -0.6F, 1.1254F, 2.1F, 1.2F, D), PartPose.offsetAndRotation(-3.8F, -20.6F, -50.6F, -1.5708F, 0.7854F, 0.0F));
        trim_detail.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(356, 120).addBox(-0.5627F, -2.1F, -0.6F, 1.1254F, 2.1F, 1.2F, D), PartPose.offsetAndRotation(-3.8F, -20.6F, -50.6F, -1.5708F, 1.309F, 0.0F));
        trim_detail.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(356, 120).addBox(-0.5627F, -2.1F, -0.6F, 1.1254F, 2.1F, 1.2F, D), PartPose.offsetAndRotation(-3.8F, -20.6F, -50.6F, 1.5708F, 1.309F, 3.1416F));
        trim_detail.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(356, 120).addBox(-0.5627F, -2.1F, -0.6F, 1.1254F, 2.1F, 1.2F, D), PartPose.offsetAndRotation(-3.8F, -20.6F, -50.6F, 1.5708F, 0.7854F, 3.1416F));
        trim_detail.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(356, 120).addBox(-0.5627F, -2.1F, -0.6F, 1.1254F, 2.1F, 1.2F, D), PartPose.offsetAndRotation(-3.8F, -20.6F, -50.6F, 1.5708F, 0.2618F, 3.1416F));
        trim_detail.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(356, 120).addBox(-0.5627F, -2.1F, -0.6F, 1.1254F, 2.1F, 1.2F, D), PartPose.offsetAndRotation(-3.8F, -20.6F, -50.6F, 1.5708F, -0.2618F, -3.1416F));
        trim_detail.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(356, 120).addBox(-0.5627F, -2.1F, -0.6F, 1.1254F, 2.1F, 1.2F, D), PartPose.offsetAndRotation(-3.8F, -20.6F, -50.6F, 1.5708F, -0.7854F, -3.1416F));
        trim_detail.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(356, 120).addBox(-0.5627F, -2.1F, -0.6F, 1.1254F, 2.1F, 1.2F, D), PartPose.offsetAndRotation(-3.8F, -20.6F, -50.6F, 1.5708F, -1.309F, -3.1416F));
        trim_detail.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(356, 120).addBox(-0.5627F, -2.1F, -0.6F, 1.1254F, 2.1F, 1.2F, D), PartPose.offsetAndRotation(-3.8F, -20.6F, -50.6F, -1.5708F, -1.309F, 0.0F));
        trim_detail.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(356, 120).addBox(-0.5627F, -2.1F, -0.6F, 1.1254F, 2.1F, 1.2F, D), PartPose.offsetAndRotation(-3.8F, -20.6F, -50.6F, -1.5708F, -0.7854F, 0.0F));
        trim_detail.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(356, 120).addBox(-0.5627F, -2.1F, -0.6F, 1.1254F, 2.1F, 1.2F, D), PartPose.offsetAndRotation(-3.8F, -20.6F, -50.6F, -1.5708F, -0.2618F, 0.0F));
        trim_detail.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(410, 127).addBox(-0.2899F, -0.7F, -0.8F, 0.5799F, 0.7F, 1.6F, D), PartPose.offsetAndRotation(-3.8F, -22.0F, -50.6F, -1.5708F, 0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(410, 127).addBox(-0.2899F, -0.7F, -0.8F, 0.5799F, 0.7F, 1.6F, D), PartPose.offsetAndRotation(-3.8F, -22.0F, -50.6F, -1.5708F, 1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(410, 127).addBox(-0.2899F, -0.7F, -0.8F, 0.5799F, 0.7F, 1.6F, D), PartPose.offsetAndRotation(-3.8F, -22.0F, -50.6F, 1.5708F, 1.1781F, 3.1416F));
        trim_detail.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(410, 127).addBox(-0.2899F, -0.7F, -0.8F, 0.5799F, 0.7F, 1.6F, D), PartPose.offsetAndRotation(-3.8F, -22.0F, -50.6F, 1.5708F, 0.3927F, 3.1416F));
        trim_detail.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(410, 127).addBox(-0.2899F, -0.7F, -0.8F, 0.5799F, 0.7F, 1.6F, D), PartPose.offsetAndRotation(-3.8F, -22.0F, -50.6F, 1.5708F, -0.3927F, -3.1416F));
        trim_detail.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(410, 127).addBox(-0.2899F, -0.7F, -0.8F, 0.5799F, 0.7F, 1.6F, D), PartPose.offsetAndRotation(-3.8F, -22.0F, -50.6F, 1.5708F, -1.1781F, -3.1416F));
        trim_detail.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(410, 127).addBox(-0.2899F, -0.7F, -0.8F, 0.5799F, 0.7F, 1.6F, D), PartPose.offsetAndRotation(-3.8F, -22.0F, -50.6F, -1.5708F, -1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(410, 127).addBox(-0.2899F, -0.7F, -0.8F, 0.5799F, 0.7F, 1.6F, D), PartPose.offsetAndRotation(-3.8F, -22.0F, -50.6F, -1.5708F, -0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(357, 136).addBox(-11.9F, -0.84F, -0.3479F, 23.8F, 0.84F, 0.6959F, D), PartPose.offsetAndRotation(0.0F, -6.0F, 4.0F, -2.7489F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(407, 136).addBox(-11.9F, -0.84F, -0.3479F, 23.8F, 0.84F, 0.6959F, D), PartPose.offsetAndRotation(0.0F, -6.0F, 4.0F, -1.9635F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(457, 136).addBox(-11.9F, -0.84F, -0.3479F, 23.8F, 0.84F, 0.6959F, D), PartPose.offsetAndRotation(0.0F, -6.0F, 4.0F, -1.1781F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(0, 138).addBox(-11.9F, -0.84F, -0.3479F, 23.8F, 0.84F, 0.6959F, D), PartPose.offsetAndRotation(0.0F, -6.0F, 4.0F, -0.3927F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(50, 138).addBox(-11.9F, -0.84F, -0.3479F, 23.8F, 0.84F, 0.6959F, D), PartPose.offsetAndRotation(0.0F, -6.0F, 4.0F, 0.3927F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(100, 138).addBox(-11.9F, -0.84F, -0.3479F, 23.8F, 0.84F, 0.6959F, D), PartPose.offsetAndRotation(0.0F, -6.0F, 4.0F, 1.1781F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(150, 138).addBox(-11.9F, -0.84F, -0.3479F, 23.8F, 0.84F, 0.6959F, D), PartPose.offsetAndRotation(0.0F, -6.0F, 4.0F, 1.9635F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(200, 138).addBox(-11.9F, -0.84F, -0.3479F, 23.8F, 0.84F, 0.6959F, D), PartPose.offsetAndRotation(0.0F, -6.0F, 4.0F, 2.7489F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(250, 138).addBox(-11.9F, -0.84F, -0.3479F, 23.8F, 0.84F, 0.6959F, D), PartPose.offsetAndRotation(0.0F, -6.0F, 18.0F, -2.7489F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(300, 138).addBox(-11.9F, -0.84F, -0.3479F, 23.8F, 0.84F, 0.6959F, D), PartPose.offsetAndRotation(0.0F, -6.0F, 18.0F, -1.9635F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(350, 138).addBox(-11.9F, -0.84F, -0.3479F, 23.8F, 0.84F, 0.6959F, D), PartPose.offsetAndRotation(0.0F, -6.0F, 18.0F, -1.1781F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(400, 138).addBox(-11.9F, -0.84F, -0.3479F, 23.8F, 0.84F, 0.6959F, D), PartPose.offsetAndRotation(0.0F, -6.0F, 18.0F, -0.3927F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(450, 138).addBox(-11.9F, -0.84F, -0.3479F, 23.8F, 0.84F, 0.6959F, D), PartPose.offsetAndRotation(0.0F, -6.0F, 18.0F, 0.3927F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(0, 140).addBox(-11.9F, -0.84F, -0.3479F, 23.8F, 0.84F, 0.6959F, D), PartPose.offsetAndRotation(0.0F, -6.0F, 18.0F, 1.1781F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(50, 140).addBox(-11.9F, -0.84F, -0.3479F, 23.8F, 0.84F, 0.6959F, D), PartPose.offsetAndRotation(0.0F, -6.0F, 18.0F, 1.9635F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(100, 140).addBox(-11.9F, -0.84F, -0.3479F, 23.8F, 0.84F, 0.6959F, D), PartPose.offsetAndRotation(0.0F, -6.0F, 18.0F, 2.7489F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(60, 148).addBox(-1.1164F, -7.7F, -0.6F, 2.2329F, 0.65F, 1.2F, NSWDU), PartPose.offsetAndRotation(16.8F, -6.0F, 4.0F, 1.5708F, -0.2749F, -1.5708F));
        trim_detail.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(67, 148).addBox(-1.1164F, -7.7F, -0.6F, 2.2329F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(16.8F, -6.0F, 4.0F, 1.5708F, -0.5629F, -1.5708F));
        trim_detail.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(74, 148).addBox(-1.1164F, -7.7F, -0.6F, 2.2329F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(16.8F, -6.0F, 4.0F, 1.5708F, -0.8508F, -1.5708F));
        trim_detail.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(81, 148).addBox(-1.1164F, -7.7F, -0.6F, 2.2329F, 0.65F, 1.2F, NDU), PartPose.offsetAndRotation(16.8F, -6.0F, 4.0F, 1.5708F, -1.1388F, -1.5708F));
        trim_detail.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(88, 148).addBox(-1.1164F, -7.7F, -0.6F, 2.2329F, 0.65F, 1.2F, NDU), PartPose.offsetAndRotation(16.8F, -6.0F, 4.0F, 1.5708F, -1.4268F, -1.5708F));
        trim_detail.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(95, 148).addBox(-1.1164F, -7.7F, -0.6F, 2.2329F, 0.65F, 1.2F, NDU), PartPose.offsetAndRotation(16.8F, -6.0F, 4.0F, -1.5708F, -1.4268F, 1.5708F));
        trim_detail.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(102, 148).addBox(-1.1164F, -7.7F, -0.6F, 2.2329F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(16.8F, -6.0F, 4.0F, -1.5708F, -1.1388F, 1.5708F));
        trim_detail.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(109, 148).addBox(-1.1164F, -7.7F, -0.6F, 2.2329F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(16.8F, -6.0F, 4.0F, -1.5708F, -0.8508F, 1.5708F));
        trim_detail.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(116, 148).addBox(-1.1164F, -7.7F, -0.6F, 2.2329F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(16.8F, -6.0F, 4.0F, -1.5708F, -0.5629F, 1.5708F));
        trim_detail.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(123, 148).addBox(-1.1164F, -7.7F, -0.6F, 2.2329F, 0.65F, 1.2F, NSEDU), PartPose.offsetAndRotation(16.8F, -6.0F, 4.0F, -1.5708F, -0.2749F, 1.5708F));
        trim_detail.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(130, 148).addBox(-1.1164F, -7.7F, -0.6F, 2.2329F, 0.65F, 1.2F, NSWDU), PartPose.offsetAndRotation(-16.8F, -6.0F, 4.0F, 1.5708F, -0.2749F, -1.5708F));
        trim_detail.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(137, 148).addBox(-1.1164F, -7.7F, -0.6F, 2.2329F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(-16.8F, -6.0F, 4.0F, 1.5708F, -0.5629F, -1.5708F));
        trim_detail.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(144, 148).addBox(-1.1164F, -7.7F, -0.6F, 2.2329F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(-16.8F, -6.0F, 4.0F, 1.5708F, -0.8508F, -1.5708F));
        trim_detail.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(151, 148).addBox(-1.1164F, -7.7F, -0.6F, 2.2329F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(-16.8F, -6.0F, 4.0F, 1.5708F, -1.1388F, -1.5708F));
        trim_detail.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(158, 148).addBox(-1.1164F, -7.7F, -0.6F, 2.2329F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(-16.8F, -6.0F, 4.0F, 1.5708F, -1.4268F, -1.5708F));
        trim_detail.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(165, 148).addBox(-1.1164F, -7.7F, -0.6F, 2.2329F, 0.65F, 1.2F, SDU), PartPose.offsetAndRotation(-16.8F, -6.0F, 4.0F, -1.5708F, -1.4268F, 1.5708F));
        trim_detail.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(172, 148).addBox(-1.1164F, -7.7F, -0.6F, 2.2329F, 0.65F, 1.2F, SDU), PartPose.offsetAndRotation(-16.8F, -6.0F, 4.0F, -1.5708F, -1.1388F, 1.5708F));
        trim_detail.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(179, 148).addBox(-1.1164F, -7.7F, -0.6F, 2.2329F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(-16.8F, -6.0F, 4.0F, -1.5708F, -0.8508F, 1.5708F));
        trim_detail.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(186, 148).addBox(-1.1164F, -7.7F, -0.6F, 2.2329F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(-16.8F, -6.0F, 4.0F, -1.5708F, -0.5629F, 1.5708F));
    }

    private static void trim3(PartDefinition root) {
        PartDefinition trim_detail = root.getChild("trim").getChild("detail");
        trim_detail.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(193, 148).addBox(-1.1164F, -7.7F, -0.6F, 2.2329F, 0.65F, 1.2F, NSEDU), PartPose.offsetAndRotation(-16.8F, -6.0F, 4.0F, -1.5708F, -0.2749F, 1.5708F));
        trim_detail.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(200, 148).addBox(-1.1164F, -7.7F, -0.6F, 2.2329F, 0.65F, 1.2F, NSWDU), PartPose.offsetAndRotation(16.8F, -6.0F, 18.0F, 1.5708F, -0.2749F, -1.5708F));
        trim_detail.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(207, 148).addBox(-1.1164F, -7.7F, -0.6F, 2.2329F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(16.8F, -6.0F, 18.0F, 1.5708F, -0.5629F, -1.5708F));
        trim_detail.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(214, 148).addBox(-1.1164F, -7.7F, -0.6F, 2.2329F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(16.8F, -6.0F, 18.0F, 1.5708F, -0.8508F, -1.5708F));
        trim_detail.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(221, 148).addBox(-1.1164F, -7.7F, -0.6F, 2.2329F, 0.65F, 1.2F, NDU), PartPose.offsetAndRotation(16.8F, -6.0F, 18.0F, 1.5708F, -1.1388F, -1.5708F));
        trim_detail.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(228, 148).addBox(-1.1164F, -7.7F, -0.6F, 2.2329F, 0.65F, 1.2F, NDU), PartPose.offsetAndRotation(16.8F, -6.0F, 18.0F, 1.5708F, -1.4268F, -1.5708F));
        trim_detail.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(235, 148).addBox(-1.1164F, -7.7F, -0.6F, 2.2329F, 0.65F, 1.2F, NDU), PartPose.offsetAndRotation(16.8F, -6.0F, 18.0F, -1.5708F, -1.4268F, 1.5708F));
        trim_detail.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(242, 148).addBox(-1.1164F, -7.7F, -0.6F, 2.2329F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(16.8F, -6.0F, 18.0F, -1.5708F, -1.1388F, 1.5708F));
        trim_detail.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(249, 148).addBox(-1.1164F, -7.7F, -0.6F, 2.2329F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(16.8F, -6.0F, 18.0F, -1.5708F, -0.8508F, 1.5708F));
        trim_detail.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(256, 148).addBox(-1.1164F, -7.7F, -0.6F, 2.2329F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(16.8F, -6.0F, 18.0F, -1.5708F, -0.5629F, 1.5708F));
        trim_detail.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(263, 148).addBox(-1.1164F, -7.7F, -0.6F, 2.2329F, 0.65F, 1.2F, NSEDU), PartPose.offsetAndRotation(16.8F, -6.0F, 18.0F, -1.5708F, -0.2749F, 1.5708F));
        trim_detail.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(270, 148).addBox(-1.1164F, -7.7F, -0.6F, 2.2329F, 0.65F, 1.2F, NSWDU), PartPose.offsetAndRotation(-16.8F, -6.0F, 18.0F, 1.5708F, -0.2749F, -1.5708F));
        trim_detail.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(277, 148).addBox(-1.1164F, -7.7F, -0.6F, 2.2329F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(-16.8F, -6.0F, 18.0F, 1.5708F, -0.5629F, -1.5708F));
        trim_detail.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(284, 148).addBox(-1.1164F, -7.7F, -0.6F, 2.2329F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(-16.8F, -6.0F, 18.0F, 1.5708F, -0.8508F, -1.5708F));
        trim_detail.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(291, 148).addBox(-1.1164F, -7.7F, -0.6F, 2.2329F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(-16.8F, -6.0F, 18.0F, 1.5708F, -1.1388F, -1.5708F));
        trim_detail.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(298, 148).addBox(-1.1164F, -7.7F, -0.6F, 2.2329F, 0.65F, 1.2F, SDU), PartPose.offsetAndRotation(-16.8F, -6.0F, 18.0F, 1.5708F, -1.4268F, -1.5708F));
        trim_detail.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(305, 148).addBox(-1.1164F, -7.7F, -0.6F, 2.2329F, 0.65F, 1.2F, SDU), PartPose.offsetAndRotation(-16.8F, -6.0F, 18.0F, -1.5708F, -1.4268F, 1.5708F));
        trim_detail.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(312, 148).addBox(-1.1164F, -7.7F, -0.6F, 2.2329F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(-16.8F, -6.0F, 18.0F, -1.5708F, -1.1388F, 1.5708F));
        trim_detail.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(319, 148).addBox(-1.1164F, -7.7F, -0.6F, 2.2329F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(-16.8F, -6.0F, 18.0F, -1.5708F, -0.8508F, 1.5708F));
        trim_detail.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(326, 148).addBox(-1.1164F, -7.7F, -0.6F, 2.2329F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(-16.8F, -6.0F, 18.0F, -1.5708F, -0.5629F, 1.5708F));
        trim_detail.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(333, 148).addBox(-1.1164F, -7.7F, -0.6F, 2.2329F, 0.65F, 1.2F, NSEDU), PartPose.offsetAndRotation(-16.8F, -6.0F, 18.0F, -1.5708F, -0.2749F, 1.5708F));
        trim_detail.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(251, 132).addBox(-17.4F, -0.4F, -0.4F, 34.8F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(13.0F, -30.4F, 45.6F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r394", CubeListBuilder.create()
            .texOffs(295, 146).addBox(-2.3F, -0.4F, -0.4F, 4.6F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(13.0F, -47.8F, 43.3F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r395", CubeListBuilder.create()
            .texOffs(472, 148).addBox(-0.8F, -0.3F, -0.3F, 1.6F, 0.6F, 0.6F, NSDU), PartPose.offsetAndRotation(13.0F, -15.0F, 44.8F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r396", CubeListBuilder.create()
            .texOffs(477, 148).addBox(-0.8F, -0.3F, -0.3F, 1.6F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(13.0F, -30.0F, 44.8F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r397", CubeListBuilder.create()
            .texOffs(482, 148).addBox(-0.8F, -0.3F, -0.3F, 1.6F, 0.6F, 0.6F, NSDU), PartPose.offsetAndRotation(13.0F, -44.0F, 44.8F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r398", CubeListBuilder.create()
            .texOffs(323, 132).addBox(-17.4F, -0.4F, -0.4F, 34.8F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(8.0F, -30.4F, 45.6F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r399", CubeListBuilder.create()
            .texOffs(306, 146).addBox(-2.3F, -0.4F, -0.4F, 4.6F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(8.0F, -47.8F, 43.3F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r400", CubeListBuilder.create()
            .texOffs(487, 148).addBox(-0.8F, -0.3F, -0.3F, 1.6F, 0.6F, 0.6F, NSDU), PartPose.offsetAndRotation(8.0F, -15.0F, 44.8F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r401", CubeListBuilder.create()
            .texOffs(492, 148).addBox(-0.8F, -0.3F, -0.3F, 1.6F, 0.6F, 0.6F, NSDU), PartPose.offsetAndRotation(8.0F, -30.0F, 44.8F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r402", CubeListBuilder.create()
            .texOffs(497, 148).addBox(-0.8F, -0.3F, -0.3F, 1.6F, 0.6F, 0.6F, NSDU), PartPose.offsetAndRotation(8.0F, -44.0F, 44.8F, 0.0F, 1.5708F, 0.0F));
    }

    private static void windowGlow(PartDefinition root) {
        PartDefinition window_glow = root.addOrReplaceChild("window_glow", CubeListBuilder.create()
            .texOffs(308, 97).addBox(-11.0F, -34.6F, -45.2F, 22.0F, 7.2F, 0.0F, N), PartPose.offset(0.0F, 24.0F, 0.0F));
        window_glow.addOrReplaceChild("r403", CubeListBuilder.create()
            .texOffs(352, 97).addBox(-6.1F, -4.0F, 0.0F, 12.2F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-6.5F, -35.6F, 44.6F, -3.1416F, 0.0F, 0.0F));
        window_glow.addOrReplaceChild("r404", CubeListBuilder.create()
            .texOffs(157, 88).addBox(-7.0F, -4.8F, 0.0F, 14.0F, 9.6F, 0.0F, N), PartPose.offsetAndRotation(17.5F, -36.2F, -27.0F, 3.1416F, 1.5708F, 0.0F));
        window_glow.addOrReplaceChild("r405", CubeListBuilder.create()
            .texOffs(0, 87).addBox(-9.0F, -4.8F, 0.0F, 18.0F, 9.6F, 0.0F, N), PartPose.offsetAndRotation(17.5F, -36.2F, 15.0F, 3.1416F, 1.5708F, 0.0F));
        window_glow.addOrReplaceChild("r406", CubeListBuilder.create()
            .texOffs(209, 88).addBox(-6.0F, -4.8F, 0.0F, 12.0F, 9.6F, 0.0F, N), PartPose.offsetAndRotation(-17.5F, -36.2F, -28.0F, 0.0F, 1.5708F, 0.0F));
        window_glow.addOrReplaceChild("r407", CubeListBuilder.create()
            .texOffs(68, 88).addBox(-8.0F, -4.8F, 0.0F, 16.0F, 9.6F, 0.0F, N), PartPose.offsetAndRotation(-17.5F, -36.2F, 18.0F, 0.0F, 1.5708F, 0.0F));
        window_glow.addOrReplaceChild("r408", CubeListBuilder.create()
            .texOffs(128, 89).addBox(-3.4F, -4.1F, 0.0F, 6.8F, 8.2F, 0.0F, N), PartPose.offsetAndRotation(-17.85F, -35.9F, -6.0F, 0.0F, 1.5708F, 0.0F));
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create()
            .texOffs(462, 115).addBox(13.2F, -22.0F, 44.0F, 2.8F, 3.4F, 0.9F, SWEDU)
            .texOffs(438, 120).addBox(13.2F, -15.2F, 44.0F, 2.8F, 2.1F, 0.9F, SWEDU)
            .texOffs(470, 115).addBox(-16.0F, -22.0F, 44.0F, 2.8F, 3.4F, 0.9F, SWEDU)
            .texOffs(454, 120).addBox(-16.0F, -15.2F, 44.0F, 2.8F, 2.1F, 0.9F, SWEDU), PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition lights_detail = lights.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(502, 148).addBox(12.05F, -44.95F, 44.1F, 1.9F, 1.0F, 0.45F, SWEDU)
            .texOffs(507, 148).addBox(1.45F, -44.95F, 44.1F, 1.9F, 1.0F, 0.45F, SWEDU)
            .texOffs(0, 150).addBox(-0.95F, -44.95F, 44.1F, 1.9F, 1.0F, 0.45F, SWEDU)
            .texOffs(5, 150).addBox(-3.35F, -44.95F, 44.1F, 1.9F, 1.0F, 0.45F, SWEDU)
            .texOffs(10, 150).addBox(-13.95F, -44.95F, 44.1F, 1.9F, 1.0F, 0.45F, SWEDU)
            .texOffs(15, 150).addBox(9.05F, -39.55F, -44.05F, 1.9F, 1.0F, 0.45F, NWEDU)
            .texOffs(20, 150).addBox(-10.95F, -39.55F, -44.05F, 1.9F, 1.0F, 0.45F, NWEDU), PartPose.ZERO);
        lights_detail.addOrReplaceChild("r409", CubeListBuilder.create()
            .texOffs(371, 126).addBox(-8.0F, -45.1F, 17.3F, 4.0F, 1.4F, 1.0F, SWEU)
            .texOffs(406, 148).addBox(-37.2F, -45.4F, -17.4F, 2.4F, 1.4F, 0.6F, NSWDU)
            .texOffs(412, 148).addBox(-37.2F, -45.4F, 16.8F, 2.4F, 1.4F, 0.6F, NSWED)
            .texOffs(418, 148).addBox(-40.6F, -15.6F, -17.4F, 2.4F, 1.4F, 0.6F, NSWDU)
            .texOffs(424, 148).addBox(40.2F, -15.6F, -17.4F, 2.4F, 1.4F, 0.6F, NSWDU)
            .texOffs(430, 148).addBox(-40.6F, -15.6F, 16.8F, 2.4F, 1.4F, 0.6F, NSWEU)
            .texOffs(436, 148).addBox(40.2F, -15.6F, 16.8F, 2.4F, 1.4F, 0.6F, NSE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
    }

    private static void ballMount(PartDefinition root) {
        PartDefinition ball_mount = root.addOrReplaceChild("ball_mount", CubeListBuilder.create()
            .texOffs(328, 146).addBox(-2.0F, 2.85F, -7.95F, 4.0F, 0.7F, 0.7F, CubeDeformation.NONE), PartPose.offset(0.0F, 14.0F, -64.0F));
        ball_mount.addOrReplaceChild("r410", CubeListBuilder.create()
            .texOffs(46, 127).addBox(-1.1F, -1.35F, -0.4386F, 2.2F, 1.35F, 0.8773F, D), PartPose.offsetAndRotation(0.0F, 0.3F, 0.0F, -1.2566F, 0.0F, 1.5708F));
        ball_mount.addOrReplaceChild("r411", CubeListBuilder.create()
            .texOffs(53, 127).addBox(-1.1F, -1.35F, -0.4386F, 2.2F, 1.35F, 0.8773F, D), PartPose.offsetAndRotation(0.0F, 0.3F, 0.0F, -0.6283F, 0.0F, 1.5708F));
        ball_mount.addOrReplaceChild("r412", CubeListBuilder.create()
            .texOffs(60, 127).addBox(-1.1F, -1.35F, -0.4386F, 2.2F, 1.35F, 0.8773F, D), PartPose.offsetAndRotation(0.0F, 0.3F, 0.0F, 0.0F, 0.0F, 1.5708F));
        ball_mount.addOrReplaceChild("r413", CubeListBuilder.create()
            .texOffs(67, 127).addBox(-1.1F, -1.35F, -0.4386F, 2.2F, 1.35F, 0.8773F, D), PartPose.offsetAndRotation(0.0F, 0.3F, 0.0F, 0.6283F, 0.0F, 1.5708F));
        ball_mount.addOrReplaceChild("r414", CubeListBuilder.create()
            .texOffs(74, 127).addBox(-1.1F, -1.35F, -0.4386F, 2.2F, 1.35F, 0.8773F, D), PartPose.offsetAndRotation(0.0F, 0.3F, 0.0F, 1.2566F, 0.0F, 1.5708F));
        ball_mount.addOrReplaceChild("r415", CubeListBuilder.create()
            .texOffs(81, 127).addBox(-1.1F, -1.35F, -0.4386F, 2.2F, 1.35F, 0.8773F, D), PartPose.offsetAndRotation(0.0F, 0.3F, 0.0F, 1.885F, 0.0F, 1.5708F));
        ball_mount.addOrReplaceChild("r416", CubeListBuilder.create()
            .texOffs(88, 127).addBox(-1.1F, -1.35F, -0.4386F, 2.2F, 1.35F, 0.8773F, D), PartPose.offsetAndRotation(0.0F, 0.3F, 0.0F, 2.5133F, 0.0F, 1.5708F));
        ball_mount.addOrReplaceChild("r417", CubeListBuilder.create()
            .texOffs(95, 127).addBox(-1.1F, -1.35F, -0.4386F, 2.2F, 1.35F, 0.8773F, D), PartPose.offsetAndRotation(0.0F, 0.3F, 0.0F, 3.1416F, 0.0F, 1.5708F));
        ball_mount.addOrReplaceChild("r418", CubeListBuilder.create()
            .texOffs(102, 127).addBox(-1.1F, -1.35F, -0.4386F, 2.2F, 1.35F, 0.8773F, D), PartPose.offsetAndRotation(0.0F, 0.3F, 0.0F, -2.5133F, 0.0F, 1.5708F));
        ball_mount.addOrReplaceChild("r419", CubeListBuilder.create()
            .texOffs(109, 127).addBox(-1.1F, -1.35F, -0.4386F, 2.2F, 1.35F, 0.8773F, D), PartPose.offsetAndRotation(0.0F, 0.3F, 0.0F, -1.885F, 0.0F, 1.5708F));
        ball_mount.addOrReplaceChild("r420", CubeListBuilder.create()
            .texOffs(158, 127).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 1.4F, 0.0F, 1.5708F, 0.0F, 0.0F));
        ball_mount.addOrReplaceChild("r421", CubeListBuilder.create()
            .texOffs(164, 127).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -0.8F, 0.0F, -1.5708F, 0.0F, 0.0F));
        ball_mount.addOrReplaceChild("r422", CubeListBuilder.create()
            .texOffs(317, 127).addBox(-0.3314F, -0.8F, -0.7F, 0.6627F, 0.8F, 1.4F, D), PartPose.offsetAndRotation(0.0F, 1.9F, 0.0F, -1.5708F, 0.3927F, 0.0F));
        ball_mount.addOrReplaceChild("r423", CubeListBuilder.create()
            .texOffs(322, 127).addBox(-0.3314F, -0.8F, -0.7F, 0.6627F, 0.8F, 1.4F, D), PartPose.offsetAndRotation(0.0F, 1.9F, 0.0F, -1.5708F, 1.1781F, 0.0F));
        ball_mount.addOrReplaceChild("r424", CubeListBuilder.create()
            .texOffs(327, 127).addBox(-0.3314F, -0.8F, -0.7F, 0.6627F, 0.8F, 1.4F, D), PartPose.offsetAndRotation(0.0F, 1.9F, 0.0F, 1.5708F, 1.1781F, 3.1416F));
        ball_mount.addOrReplaceChild("r425", CubeListBuilder.create()
            .texOffs(332, 127).addBox(-0.3314F, -0.8F, -0.7F, 0.6627F, 0.8F, 1.4F, D), PartPose.offsetAndRotation(0.0F, 1.9F, 0.0F, 1.5708F, 0.3927F, 3.1416F));
        ball_mount.addOrReplaceChild("r426", CubeListBuilder.create()
            .texOffs(337, 127).addBox(-0.3314F, -0.8F, -0.7F, 0.6627F, 0.8F, 1.4F, D), PartPose.offsetAndRotation(0.0F, 1.9F, 0.0F, 1.5708F, -0.3927F, -3.1416F));
        ball_mount.addOrReplaceChild("r427", CubeListBuilder.create()
            .texOffs(342, 127).addBox(-0.3314F, -0.8F, -0.7F, 0.6627F, 0.8F, 1.4F, D), PartPose.offsetAndRotation(0.0F, 1.9F, 0.0F, 1.5708F, -1.1781F, -3.1416F));
        ball_mount.addOrReplaceChild("r428", CubeListBuilder.create()
            .texOffs(347, 127).addBox(-0.3314F, -0.8F, -0.7F, 0.6627F, 0.8F, 1.4F, D), PartPose.offsetAndRotation(0.0F, 1.9F, 0.0F, -1.5708F, -1.1781F, 0.0F));
        ball_mount.addOrReplaceChild("r429", CubeListBuilder.create()
            .texOffs(352, 127).addBox(-0.3314F, -0.8F, -0.7F, 0.6627F, 0.8F, 1.4F, D), PartPose.offsetAndRotation(0.0F, 1.9F, 0.0F, -1.5708F, -0.3927F, 0.0F));
        ball_mount.addOrReplaceChild("r430", CubeListBuilder.create()
            .texOffs(85, 150).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 1.2F, 0.0F, -1.5708F, 0.0F, 0.0F));
        ball_mount.addOrReplaceChild("r431", CubeListBuilder.create()
            .texOffs(86, 98).addBox(-1.6F, 62.0F, -7.6F, 3.2F, 5.0F, 1.6F, CubeDeformation.NONE)
            .texOffs(501, 87).addBox(-1.0F, 66.8F, -7.6F, 2.0F, 8.2F, 1.6F, NSWEU), PartPose.offsetAndRotation(0.0F, 10.0F, 64.0F, -1.5708F, 0.0F, 0.0F));
    }

    private static void wheelL1(PartDefinition root) {
        PartDefinition wheel_l1 = root.addOrReplaceChild("wheel_l1", CubeListBuilder.create()
            .texOffs(357, 127).addBox(1.7319F, -0.744F, -0.744F, 0.48F, 1.488F, 1.488F, NSEDU)
            .texOffs(504, 152).addBox(1.8819F, -1.3758F, 0.4536F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(504, 152).addBox(1.8819F, -0.216F, 1.1232F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(504, 152).addBox(1.8819F, 0.9438F, 0.4536F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(504, 152).addBox(1.8819F, 0.9438F, -0.8856F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(504, 152).addBox(1.8819F, -0.216F, -1.5552F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(504, 152).addBox(1.8819F, -1.3758F, -0.8856F, 0.292F, 0.432F, 0.432F, NSEDU), PartPose.offset(14.4F, 18.0F, 4.0F));
        wheel_l1.addOrReplaceChild("r432", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_l1.addOrReplaceChild("r433", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_l1.addOrReplaceChild("r434", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_l1.addOrReplaceChild("r435", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_l1.addOrReplaceChild("r436", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_l1.addOrReplaceChild("r437", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_l1.addOrReplaceChild("r438", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_l1.addOrReplaceChild("r439", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_l1.addOrReplaceChild("r440", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_l1.addOrReplaceChild("r441", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_l1.addOrReplaceChild("r442", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_l1.addOrReplaceChild("r443", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_l1.addOrReplaceChild("r444", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_l1.addOrReplaceChild("r445", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_l1.addOrReplaceChild("r446", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_l1.addOrReplaceChild("r447", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_l1.addOrReplaceChild("r448", CubeListBuilder.create()
            .texOffs(342, 77).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(2.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l1.addOrReplaceChild("r449", CubeListBuilder.create()
            .texOffs(366, 77).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-2.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l1.addOrReplaceChild("r450", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.736F, 0.0F, 0.0F, -3.1416F, -1.309F, 1.5708F));
        wheel_l1.addOrReplaceChild("r451", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.736F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_l1.addOrReplaceChild("r452", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.736F, 0.0F, 0.0F, -3.1416F, -0.2618F, 1.5708F));
        wheel_l1.addOrReplaceChild("r453", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.736F, 0.0F, 0.0F, -3.1416F, 0.2618F, 1.5708F));
        wheel_l1.addOrReplaceChild("r454", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.736F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_l1.addOrReplaceChild("r455", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.736F, 0.0F, 0.0F, -3.1416F, 1.309F, 1.5708F));
        wheel_l1.addOrReplaceChild("r456", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.736F, 0.0F, 0.0F, 0.0F, 1.309F, -1.5708F));
        wheel_l1.addOrReplaceChild("r457", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.736F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_l1.addOrReplaceChild("r458", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.736F, 0.0F, 0.0F, 0.0F, 0.2618F, -1.5708F));
        wheel_l1.addOrReplaceChild("r459", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.736F, 0.0F, 0.0F, 0.0F, -0.2618F, -1.5708F));
        wheel_l1.addOrReplaceChild("r460", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.736F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_l1.addOrReplaceChild("r461", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.736F, 0.0F, 0.0F, 0.0F, -1.309F, -1.5708F));
        wheel_l1.addOrReplaceChild("r462", CubeListBuilder.create()
            .texOffs(465, 97).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(1.9319F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l1.addOrReplaceChild("r463", CubeListBuilder.create()
            .texOffs(480, 97).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(0.8319F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l1.addOrReplaceChild("r464", CubeListBuilder.create()
            .texOffs(380, 129).addBox(-0.38F, -0.5208F, -0.5208F, 0.4F, 1.0416F, 1.0416F, NSEDU), PartPose.offsetAndRotation(2.2119F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelR1(PartDefinition root) {
        PartDefinition wheel_r1 = root.addOrReplaceChild("wheel_r1", CubeListBuilder.create(), PartPose.offset(-14.4F, 18.0F, 4.0F));
        wheel_r1.addOrReplaceChild("r465", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_r1.addOrReplaceChild("r466", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_r1.addOrReplaceChild("r467", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_r1.addOrReplaceChild("r468", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_r1.addOrReplaceChild("r469", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_r1.addOrReplaceChild("r470", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_r1.addOrReplaceChild("r471", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_r1.addOrReplaceChild("r472", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_r1.addOrReplaceChild("r473", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_r1.addOrReplaceChild("r474", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_r1.addOrReplaceChild("r475", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_r1.addOrReplaceChild("r476", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_r1.addOrReplaceChild("r477", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_r1.addOrReplaceChild("r478", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_r1.addOrReplaceChild("r479", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_r1.addOrReplaceChild("r480", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_r1.addOrReplaceChild("r481", CubeListBuilder.create()
            .texOffs(342, 77).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-2.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r1.addOrReplaceChild("r482", CubeListBuilder.create()
            .texOffs(366, 77).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(2.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r1.addOrReplaceChild("r483", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.736F, 0.0F, 0.0F, 0.0F, 1.309F, 1.5708F));
        wheel_r1.addOrReplaceChild("r484", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.736F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_r1.addOrReplaceChild("r485", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.736F, 0.0F, 0.0F, 0.0F, 0.2618F, 1.5708F));
        wheel_r1.addOrReplaceChild("r486", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.736F, 0.0F, 0.0F, 0.0F, -0.2618F, 1.5708F));
        wheel_r1.addOrReplaceChild("r487", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.736F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_r1.addOrReplaceChild("r488", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.736F, 0.0F, 0.0F, 0.0F, -1.309F, 1.5708F));
        wheel_r1.addOrReplaceChild("r489", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.736F, 0.0F, 0.0F, 3.1416F, -1.309F, -1.5708F));
        wheel_r1.addOrReplaceChild("r490", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.736F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_r1.addOrReplaceChild("r491", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.736F, 0.0F, 0.0F, 3.1416F, -0.2618F, -1.5708F));
        wheel_r1.addOrReplaceChild("r492", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.736F, 0.0F, 0.0F, 3.1416F, 0.2618F, -1.5708F));
        wheel_r1.addOrReplaceChild("r493", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.736F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_r1.addOrReplaceChild("r494", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.736F, 0.0F, 0.0F, 3.1416F, 1.309F, -1.5708F));
        wheel_r1.addOrReplaceChild("r495", CubeListBuilder.create()
            .texOffs(465, 97).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(-1.9319F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r1.addOrReplaceChild("r496", CubeListBuilder.create()
            .texOffs(480, 97).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(-0.8319F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r1.addOrReplaceChild("r497", CubeListBuilder.create()
            .texOffs(357, 127).addBox(1.7319F, -0.744F, -0.744F, 0.48F, 1.488F, 1.488F, NSEDU)
            .texOffs(504, 152).addBox(1.8819F, -1.3758F, 0.4536F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(504, 152).addBox(1.8819F, -0.216F, 1.1232F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(504, 152).addBox(1.8819F, 0.9438F, 0.4536F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(504, 152).addBox(1.8819F, 0.9438F, -0.8856F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(504, 152).addBox(1.8819F, -0.216F, -1.5552F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(504, 152).addBox(1.8819F, -1.3758F, -0.8856F, 0.292F, 0.432F, 0.432F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_r1.addOrReplaceChild("r498", CubeListBuilder.create()
            .texOffs(380, 129).addBox(-0.38F, -0.5208F, -0.5208F, 0.4F, 1.0416F, 1.0416F, NSEDU), PartPose.offsetAndRotation(-2.2119F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
    }

    private static void wheelL2(PartDefinition root) {
        PartDefinition wheel_l2 = root.addOrReplaceChild("wheel_l2", CubeListBuilder.create()
            .texOffs(357, 127).addBox(1.7319F, -0.744F, -0.744F, 0.48F, 1.488F, 1.488F, NSEDU)
            .texOffs(504, 152).addBox(1.8819F, -1.3758F, 0.4536F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(504, 152).addBox(1.8819F, -0.216F, 1.1232F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(504, 152).addBox(1.8819F, 0.9438F, 0.4536F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(504, 152).addBox(1.8819F, 0.9438F, -0.8856F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(504, 152).addBox(1.8819F, -0.216F, -1.5552F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(504, 152).addBox(1.8819F, -1.3758F, -0.8856F, 0.292F, 0.432F, 0.432F, NSEDU), PartPose.offset(14.4F, 18.0F, 18.0F));
        wheel_l2.addOrReplaceChild("r499", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_l2.addOrReplaceChild("r500", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_l2.addOrReplaceChild("r501", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_l2.addOrReplaceChild("r502", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_l2.addOrReplaceChild("r503", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_l2.addOrReplaceChild("r504", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_l2.addOrReplaceChild("r505", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_l2.addOrReplaceChild("r506", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_l2.addOrReplaceChild("r507", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_l2.addOrReplaceChild("r508", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_l2.addOrReplaceChild("r509", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_l2.addOrReplaceChild("r510", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_l2.addOrReplaceChild("r511", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_l2.addOrReplaceChild("r512", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_l2.addOrReplaceChild("r513", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_l2.addOrReplaceChild("r514", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_l2.addOrReplaceChild("r515", CubeListBuilder.create()
            .texOffs(342, 77).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(2.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l2.addOrReplaceChild("r516", CubeListBuilder.create()
            .texOffs(366, 77).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-2.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l2.addOrReplaceChild("r517", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.736F, 0.0F, 0.0F, -3.1416F, -1.309F, 1.5708F));
        wheel_l2.addOrReplaceChild("r518", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.736F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_l2.addOrReplaceChild("r519", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.736F, 0.0F, 0.0F, -3.1416F, -0.2618F, 1.5708F));
        wheel_l2.addOrReplaceChild("r520", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.736F, 0.0F, 0.0F, -3.1416F, 0.2618F, 1.5708F));
        wheel_l2.addOrReplaceChild("r521", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.736F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_l2.addOrReplaceChild("r522", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.736F, 0.0F, 0.0F, -3.1416F, 1.309F, 1.5708F));
        wheel_l2.addOrReplaceChild("r523", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.736F, 0.0F, 0.0F, 0.0F, 1.309F, -1.5708F));
        wheel_l2.addOrReplaceChild("r524", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.736F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_l2.addOrReplaceChild("r525", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.736F, 0.0F, 0.0F, 0.0F, 0.2618F, -1.5708F));
        wheel_l2.addOrReplaceChild("r526", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.736F, 0.0F, 0.0F, 0.0F, -0.2618F, -1.5708F));
        wheel_l2.addOrReplaceChild("r527", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.736F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_l2.addOrReplaceChild("r528", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0102F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.736F, 0.0F, 0.0F, 0.0F, -1.309F, -1.5708F));
        wheel_l2.addOrReplaceChild("r529", CubeListBuilder.create()
            .texOffs(465, 97).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(1.9319F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l2.addOrReplaceChild("r530", CubeListBuilder.create()
            .texOffs(480, 97).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(0.8319F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l2.addOrReplaceChild("r531", CubeListBuilder.create()
            .texOffs(380, 129).addBox(-0.38F, -0.5208F, -0.5208F, 0.4F, 1.0416F, 1.0416F, NSEDU), PartPose.offsetAndRotation(2.2119F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelR2(PartDefinition root) {
        PartDefinition wheel_r2 = root.addOrReplaceChild("wheel_r2", CubeListBuilder.create(), PartPose.offset(-14.4F, 18.0F, 18.0F));
        wheel_r2.addOrReplaceChild("r532", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_r2.addOrReplaceChild("r533", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_r2.addOrReplaceChild("r534", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_r2.addOrReplaceChild("r535", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_r2.addOrReplaceChild("r536", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_r2.addOrReplaceChild("r537", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_r2.addOrReplaceChild("r538", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_r2.addOrReplaceChild("r539", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_r2.addOrReplaceChild("r540", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_r2.addOrReplaceChild("r541", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_r2.addOrReplaceChild("r542", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_r2.addOrReplaceChild("r543", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_r2.addOrReplaceChild("r544", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_r2.addOrReplaceChild("r545", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_r2.addOrReplaceChild("r546", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_r2.addOrReplaceChild("r547", CubeListBuilder.create()
            .texOffs(300, 98).addBox(-1.1935F, -2.2F, -6.0F, 2.3869F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_r2.addOrReplaceChild("r548", CubeListBuilder.create()
            .texOffs(342, 77).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-2.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r2.addOrReplaceChild("r549", CubeListBuilder.create()
            .texOffs(366, 77).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(2.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r2.addOrReplaceChild("r550", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.736F, 0.0F, 0.0F, 0.0F, 1.309F, 1.5708F));
        wheel_r2.addOrReplaceChild("r551", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.736F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_r2.addOrReplaceChild("r552", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.736F, 0.0F, 0.0F, 0.0F, 0.2618F, 1.5708F));
        wheel_r2.addOrReplaceChild("r553", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.736F, 0.0F, 0.0F, 0.0F, -0.2618F, 1.5708F));
        wheel_r2.addOrReplaceChild("r554", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.736F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_r2.addOrReplaceChild("r555", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.736F, 0.0F, 0.0F, 0.0F, -1.309F, 1.5708F));
        wheel_r2.addOrReplaceChild("r556", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.736F, 0.0F, 0.0F, 3.1416F, -1.309F, -1.5708F));
        wheel_r2.addOrReplaceChild("r557", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.736F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_r2.addOrReplaceChild("r558", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.736F, 0.0F, 0.0F, 3.1416F, -0.2618F, -1.5708F));
        wheel_r2.addOrReplaceChild("r559", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.736F, 0.0F, 0.0F, 3.1416F, 0.2618F, -1.5708F));
        wheel_r2.addOrReplaceChild("r560", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.736F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_r2.addOrReplaceChild("r561", CubeListBuilder.create()
            .texOffs(415, 127).addBox(-1.0101F, -0.884F, -3.77F, 2.0203F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.736F, 0.0F, 0.0F, 3.1416F, 1.309F, -1.5708F));
        wheel_r2.addOrReplaceChild("r562", CubeListBuilder.create()
            .texOffs(465, 97).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(-1.9319F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r2.addOrReplaceChild("r563", CubeListBuilder.create()
            .texOffs(480, 97).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(-0.8319F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r2.addOrReplaceChild("r564", CubeListBuilder.create()
            .texOffs(357, 127).addBox(1.7319F, -0.744F, -0.744F, 0.48F, 1.488F, 1.488F, NSEDU)
            .texOffs(504, 152).addBox(1.8819F, -1.3758F, 0.4536F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(504, 152).addBox(1.8819F, -0.216F, 1.1232F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(504, 152).addBox(1.8819F, 0.9438F, 0.4536F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(504, 152).addBox(1.8819F, 0.9438F, -0.8856F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(504, 152).addBox(1.8819F, -0.216F, -1.5552F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(504, 152).addBox(1.8819F, -1.3758F, -0.8856F, 0.292F, 0.432F, 0.432F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_r2.addOrReplaceChild("r565", CubeListBuilder.create()
            .texOffs(380, 129).addBox(-0.38F, -0.5208F, -0.5208F, 0.4F, 1.0416F, 1.0416F, NSEDU), PartPose.offsetAndRotation(-2.2119F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
    }

    private static void signalL(PartDefinition root) {
        root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(444, 115).addBox(13.07F, -18.33F, 43.87F, 3.06F, 2.86F, 1.16F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void signalR(PartDefinition root) {
        root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(453, 115).addBox(-16.13F, -18.33F, 43.87F, 3.06F, 2.86F, 1.16F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void awning(PartDefinition root) {
        PartDefinition awning = root.addOrReplaceChild("awning", CubeListBuilder.create(), PartPose.offset(-17.0F, -22.0F, 0.0F));
        awning.addOrReplaceChild("r566", CubeListBuilder.create()
            .texOffs(299, 49).addBox(-15.0F, -6.8149F, 0.0F, 30.0F, 13.6297F, 0.0F, N), PartPose.offsetAndRotation(-7.2F, 0.45F, -15.0F, -1.5047F, 1.5708F, 0.0F));
        awning.addOrReplaceChild("r567", CubeListBuilder.create()
            .texOffs(359, 49).addBox(-15.0F, -7.0F, 0.0F, 30.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-21.0F, 0.9F, -15.0F, -1.5708F, 1.5708F, 0.0F));
        awning.addOrReplaceChild("r568", CubeListBuilder.create()
            .texOffs(174, 119).addBox(-15.0F, -1.55F, 0.0F, 30.0F, 3.1F, 0.0F, N), PartPose.offsetAndRotation(-28.15F, 2.45F, -15.0F, 0.0F, 1.5708F, 0.0F));
        awning.addOrReplaceChild("r569", CubeListBuilder.create()
            .texOffs(419, 49).addBox(-15.0F, -6.8149F, 0.0F, 30.0F, 13.6297F, 0.0F, N), PartPose.offsetAndRotation(-7.2F, 0.45F, 15.0F, -1.5047F, 1.5708F, 0.0F));
        awning.addOrReplaceChild("r570", CubeListBuilder.create()
            .texOffs(150, 50).addBox(-15.0F, -7.0F, 0.0F, 30.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-21.0F, 0.9F, 15.0F, -1.5708F, 1.5708F, 0.0F));
        awning.addOrReplaceChild("r571", CubeListBuilder.create()
            .texOffs(0, 120).addBox(-15.0F, -1.55F, 0.0F, 30.0F, 3.1F, 0.0F, N), PartPose.offsetAndRotation(-28.15F, 2.45F, 15.0F, 0.0F, 1.5708F, 0.0F));
        awning.addOrReplaceChild("r572", CubeListBuilder.create()
            .texOffs(220, 130).addBox(-30.0F, -0.5F, -0.5F, 60.0F, 1.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-27.7F, 1.3F, 0.0F, 0.0F, 1.5708F, 0.0F));
        awning.addOrReplaceChild("r573", CubeListBuilder.create()
            .texOffs(188, 134).addBox(-13.7074F, -0.3F, -0.3F, 27.4148F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(-14.1F, 0.95F, -29.4F, 0.0F, 0.0F, -0.0328F));
        awning.addOrReplaceChild("r574", CubeListBuilder.create()
            .texOffs(383, 130).addBox(-22.2F, -0.42F, -0.42F, 44.4F, 0.84F, 0.84F, NSDU), PartPose.offsetAndRotation(-27.7F, 23.4F, -29.4F, -1.5708F, 0.0F, 1.5708F));
        awning.addOrReplaceChild("r575", CubeListBuilder.create()
            .texOffs(0, 152).addBox(-9.1367F, -0.25F, -0.25F, 18.2733F, 0.5F, 0.5F, NSDU), PartPose.offsetAndRotation(-23.65F, 9.29F, -29.4F, -3.1416F, 0.0F, 2.03F));
        awning.addOrReplaceChild("r576", CubeListBuilder.create()
            .texOffs(226, 127).addBox(-45.9F, 28.4F, -0.5F, 2.4F, 2.0F, 0.5F, CubeDeformation.NONE)
            .texOffs(232, 127).addBox(-45.9F, -30.4F, -0.5F, 2.4F, 2.0F, 0.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(17.0F, 46.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        awning.addOrReplaceChild("r577", CubeListBuilder.create()
            .texOffs(245, 134).addBox(-13.7074F, -0.3F, -0.3F, 27.4148F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(-14.1F, 0.95F, 29.4F, 0.0F, 0.0F, -0.0328F));
        awning.addOrReplaceChild("r578", CubeListBuilder.create()
            .texOffs(160, 132).addBox(-22.2F, -0.42F, -0.42F, 44.4F, 0.84F, 0.84F, NSDU), PartPose.offsetAndRotation(-27.7F, 23.4F, 29.4F, -1.5708F, 0.0F, 1.5708F));
        awning.addOrReplaceChild("r579", CubeListBuilder.create()
            .texOffs(38, 152).addBox(-9.1367F, -0.25F, -0.25F, 18.2733F, 0.5F, 0.5F, NSDU), PartPose.offsetAndRotation(-23.65F, 9.29F, 29.4F, -3.1416F, 0.0F, 2.03F));
    }

    private static void campLights(PartDefinition root) {
        PartDefinition camp_lights = root.addOrReplaceChild("camp_lights", CubeListBuilder.create()
            .texOffs(221, 150).addBox(-27.95F, 4.5F, -28.3557F, 0.7F, 0.5F, 0.7F, NSWED)
            .texOffs(420, 127).addBox(-28.15F, 4.9F, -28.5557F, 1.1F, 1.3F, 1.1F, CubeDeformation.NONE)
            .texOffs(224, 150).addBox(-27.95F, 5.1F, -25.2071F, 0.7F, 0.5F, 0.7F, NSWED)
            .texOffs(425, 127).addBox(-28.15F, 5.5F, -25.4071F, 1.1F, 1.3F, 1.1F, CubeDeformation.NONE)
            .texOffs(227, 150).addBox(-27.95F, 4.5F, -20.07F, 0.7F, 0.5F, 0.7F, NSWED)
            .texOffs(430, 127).addBox(-28.15F, 4.9F, -20.27F, 1.1F, 1.3F, 1.1F, CubeDeformation.NONE)
            .texOffs(230, 150).addBox(-27.95F, 5.1F, -16.9214F, 0.7F, 0.5F, 0.7F, NSWED)
            .texOffs(435, 127).addBox(-28.15F, 5.5F, -17.1214F, 1.1F, 1.3F, 1.1F, CubeDeformation.NONE)
            .texOffs(233, 150).addBox(-27.95F, 4.5F, -11.7843F, 0.7F, 0.5F, 0.7F, NSWED)
            .texOffs(440, 127).addBox(-28.15F, 4.9F, -11.9843F, 1.1F, 1.3F, 1.1F, CubeDeformation.NONE)
            .texOffs(236, 150).addBox(-27.95F, 5.1F, -8.6357F, 0.7F, 0.5F, 0.7F, NSWED)
            .texOffs(445, 127).addBox(-28.15F, 5.5F, -8.8357F, 1.1F, 1.3F, 1.1F, CubeDeformation.NONE)
            .texOffs(239, 150).addBox(-27.95F, 4.5F, -3.4986F, 0.7F, 0.5F, 0.7F, NSWED)
            .texOffs(450, 127).addBox(-28.15F, 4.9F, -3.6986F, 1.1F, 1.3F, 1.1F, CubeDeformation.NONE)
            .texOffs(242, 150).addBox(-27.95F, 5.1F, -0.35F, 0.7F, 0.5F, 0.7F, NSWED)
            .texOffs(455, 127).addBox(-28.15F, 5.5F, -0.55F, 1.1F, 1.3F, 1.1F, CubeDeformation.NONE)
            .texOffs(245, 150).addBox(-27.95F, 4.5F, 4.7871F, 0.7F, 0.5F, 0.7F, NSWED)
            .texOffs(170, 129).addBox(-28.15F, 4.9F, 4.5871F, 1.1F, 1.3F, 1.1F, CubeDeformation.NONE)
            .texOffs(248, 150).addBox(-27.95F, 5.1F, 7.9357F, 0.7F, 0.5F, 0.7F, NSWED)
            .texOffs(175, 129).addBox(-28.15F, 5.5F, 7.7357F, 1.1F, 1.3F, 1.1F, CubeDeformation.NONE)
            .texOffs(251, 150).addBox(-27.95F, 4.5F, 13.0729F, 0.7F, 0.5F, 0.7F, NSWED)
            .texOffs(180, 129).addBox(-28.15F, 4.9F, 12.8729F, 1.1F, 1.3F, 1.1F, CubeDeformation.NONE)
            .texOffs(254, 150).addBox(-27.95F, 5.1F, 16.2214F, 0.7F, 0.5F, 0.7F, NSWED)
            .texOffs(185, 129).addBox(-28.15F, 5.5F, 16.0214F, 1.1F, 1.3F, 1.1F, CubeDeformation.NONE)
            .texOffs(257, 150).addBox(-27.95F, 4.5F, 21.3586F, 0.7F, 0.5F, 0.7F, NSWED)
            .texOffs(190, 129).addBox(-28.15F, 4.9F, 21.1586F, 1.1F, 1.3F, 1.1F, CubeDeformation.NONE)
            .texOffs(260, 150).addBox(-27.95F, 5.1F, 24.5071F, 0.7F, 0.5F, 0.7F, NSWED)
            .texOffs(195, 129).addBox(-28.15F, 5.5F, 24.3071F, 1.1F, 1.3F, 1.1F, CubeDeformation.NONE), PartPose.offset(-17.0F, -22.0F, 0.0F));
        camp_lights.addOrReplaceChild("r580", CubeListBuilder.create()
            .texOffs(477, 152).addBox(-2.1097F, -0.12F, -0.12F, 4.2194F, 0.24F, 0.24F, NSEDU), PartPose.offsetAndRotation(-27.6F, 4.7F, -26.9286F, -1.5708F, 1.38F, -1.5708F));
        camp_lights.addOrReplaceChild("r581", CubeListBuilder.create()
            .texOffs(486, 152).addBox(-2.1097F, -0.12F, -0.12F, 4.2194F, 0.24F, 0.24F, NSDU), PartPose.offsetAndRotation(-27.6F, 4.7F, -22.7857F, 1.5708F, 1.38F, 1.5708F));
        camp_lights.addOrReplaceChild("r582", CubeListBuilder.create()
            .texOffs(495, 152).addBox(-2.1097F, -0.12F, -0.12F, 4.2194F, 0.24F, 0.24F, NSDU), PartPose.offsetAndRotation(-27.6F, 4.7F, -18.6429F, -1.5708F, 1.38F, -1.5708F));
        camp_lights.addOrReplaceChild("r583", CubeListBuilder.create()
            .texOffs(0, 153).addBox(-2.1097F, -0.12F, -0.12F, 4.2194F, 0.24F, 0.24F, NSDU), PartPose.offsetAndRotation(-27.6F, 4.7F, -14.5F, 1.5708F, 1.38F, 1.5708F));
        camp_lights.addOrReplaceChild("r584", CubeListBuilder.create()
            .texOffs(9, 153).addBox(-2.1097F, -0.12F, -0.12F, 4.2194F, 0.24F, 0.24F, NSDU), PartPose.offsetAndRotation(-27.6F, 4.7F, -10.3571F, -1.5708F, 1.38F, -1.5708F));
        camp_lights.addOrReplaceChild("r585", CubeListBuilder.create()
            .texOffs(18, 153).addBox(-2.1097F, -0.12F, -0.12F, 4.2194F, 0.24F, 0.24F, NSDU), PartPose.offsetAndRotation(-27.6F, 4.7F, -6.2143F, 1.5708F, 1.38F, 1.5708F));
        camp_lights.addOrReplaceChild("r586", CubeListBuilder.create()
            .texOffs(27, 153).addBox(-2.1097F, -0.12F, -0.12F, 4.2194F, 0.24F, 0.24F, NSDU), PartPose.offsetAndRotation(-27.6F, 4.7F, -2.0714F, -1.5708F, 1.38F, -1.5708F));
        camp_lights.addOrReplaceChild("r587", CubeListBuilder.create()
            .texOffs(36, 153).addBox(-2.1097F, -0.12F, -0.12F, 4.2194F, 0.24F, 0.24F, NSDU), PartPose.offsetAndRotation(-27.6F, 4.7F, 2.0714F, 1.5708F, 1.38F, 1.5708F));
        camp_lights.addOrReplaceChild("r588", CubeListBuilder.create()
            .texOffs(45, 153).addBox(-2.1097F, -0.12F, -0.12F, 4.2194F, 0.24F, 0.24F, NSDU), PartPose.offsetAndRotation(-27.6F, 4.7F, 6.2143F, -1.5708F, 1.38F, -1.5708F));
        camp_lights.addOrReplaceChild("r589", CubeListBuilder.create()
            .texOffs(54, 153).addBox(-2.1097F, -0.12F, -0.12F, 4.2194F, 0.24F, 0.24F, NSDU), PartPose.offsetAndRotation(-27.6F, 4.7F, 10.3571F, 1.5708F, 1.38F, 1.5708F));
        camp_lights.addOrReplaceChild("r590", CubeListBuilder.create()
            .texOffs(63, 153).addBox(-2.1097F, -0.12F, -0.12F, 4.2194F, 0.24F, 0.24F, NSDU), PartPose.offsetAndRotation(-27.6F, 4.7F, 14.5F, -1.5708F, 1.38F, -1.5708F));
        camp_lights.addOrReplaceChild("r591", CubeListBuilder.create()
            .texOffs(72, 153).addBox(-2.1097F, -0.12F, -0.12F, 4.2194F, 0.24F, 0.24F, NSDU), PartPose.offsetAndRotation(-27.6F, 4.7F, 18.6429F, 1.5708F, 1.38F, 1.5708F));
        camp_lights.addOrReplaceChild("r592", CubeListBuilder.create()
            .texOffs(81, 153).addBox(-2.1097F, -0.12F, -0.12F, 4.2194F, 0.24F, 0.24F, NSDU), PartPose.offsetAndRotation(-27.6F, 4.7F, 22.7857F, -1.5708F, 1.38F, -1.5708F));
        camp_lights.addOrReplaceChild("r593", CubeListBuilder.create()
            .texOffs(90, 153).addBox(-2.1097F, -0.12F, -0.12F, 4.2194F, 0.24F, 0.24F, NSWDU), PartPose.offsetAndRotation(-27.6F, 4.7F, 26.9286F, 1.5708F, 1.38F, 1.5708F));
    }

    private static void steps(PartDefinition root) {
        PartDefinition steps = root.addOrReplaceChild("steps", CubeListBuilder.create(), PartPose.offset(-17.0F, 11.0F, 0.0F));
        steps.addOrReplaceChild("r594", CubeListBuilder.create()
            .texOffs(479, 77).addBox(-21.4F, 1.0F, -8.4F, 4.4F, 10.0F, 0.8F, CubeDeformation.NONE)
            .texOffs(490, 77).addBox(-25.4F, 1.0F, -3.4F, 4.4F, 10.0F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(17.0F, 13.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        steps.addOrReplaceChild("r595", CubeListBuilder.create()
            .texOffs(31, 144).addBox(-6.7201F, -0.4F, -0.4F, 13.4402F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(-4.0F, 6.4F, -10.55F, 0.0F, 0.0F, -0.9332F));
        steps.addOrReplaceChild("r596", CubeListBuilder.create()
            .texOffs(60, 144).addBox(-6.7201F, -0.4F, -0.4F, 13.4402F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(-4.0F, 6.4F, -1.45F, 0.0F, 0.0F, -0.9332F));
    }

    private static void chairs(PartDefinition root) {
        PartDefinition chairs = root.addOrReplaceChild("chairs", CubeListBuilder.create()
            .texOffs(73, 146).addBox(-39.2F, -11.2F, -25.8F, 7.4F, 0.6F, 1.0F, CubeDeformation.NONE)
            .texOffs(90, 146).addBox(-39.2F, -11.2F, -19.2F, 7.4F, 0.6F, 1.0F, CubeDeformation.NONE)
            .texOffs(107, 146).addBox(-39.2F, -11.2F, 10.2F, 7.4F, 0.6F, 1.0F, CubeDeformation.NONE)
            .texOffs(124, 146).addBox(-39.2F, -11.2F, 16.8F, 7.4F, 0.6F, 1.0F, CubeDeformation.NONE)
            .texOffs(419, 77).addBox(-29.0F, -4.0F, 4.0F, 5.0F, 4.0F, 7.0F, NSWEU), PartPose.offset(0.0F, 24.0F, 0.0F));
        chairs.addOrReplaceChild("r597", CubeListBuilder.create()
            .texOffs(495, 97).addBox(-39.0F, 19.0F, -7.4F, 6.6F, 6.0F, 0.8F, CubeDeformation.NONE)
            .texOffs(44, 98).addBox(-39.0F, -17.0F, -7.4F, 6.6F, 6.0F, 0.8F, CubeDeformation.NONE)
            .texOffs(461, 77).addBox(-40.0F, -1.0F, -9.7F, 8.0F, 10.0F, 0.7F, CubeDeformation.NONE)
            .texOffs(286, 127).addBox(-39.4F, -0.2F, -10.1F, 2.4F, 2.2F, 0.4F, NWEDU)
            .texOffs(142, 89).addBox(-29.25F, -11.25F, -5.0F, 5.5F, 7.5F, 1.0F, CubeDeformation.NONE)
            .texOffs(361, 129).addBox(-27.2F, -8.6F, -5.5F, 1.4F, 2.2F, 0.5F, NWEDU)
            .texOffs(243, 64).addBox(-33.0F, 0.0F, -0.35F, 7.0F, 12.0F, 0.35F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        chairs.addOrReplaceChild("r598", CubeListBuilder.create()
            .texOffs(424, 88).addBox(-25.0F, -15.6F, 31.9F, 6.0F, 8.6F, 0.7F, CubeDeformation.NONE)
            .texOffs(438, 88).addBox(11.0F, -15.6F, 31.9F, 6.0F, 8.6F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(-1.7108F, 5.5546F, 0.0F, 0.1745F, -1.5708F, 0.0F));
        chairs.addOrReplaceChild("r599", CubeListBuilder.create()
            .texOffs(345, 144).addBox(-5.2498F, -0.28F, -0.28F, 10.4995F, 0.56F, 0.56F, CubeDeformation.NONE), PartPose.offsetAndRotation(-35.6F, -4.2F, -25.3F, -3.1416F, 0.0F, 2.2753F));
        chairs.addOrReplaceChild("r600", CubeListBuilder.create()
            .texOffs(145, 144).addBox(-6.0415F, -0.28F, -0.28F, 12.083F, 0.56F, 0.56F, NSEDU), PartPose.offsetAndRotation(-35.7F, -5.5F, -25.3F, 0.0F, 0.0F, 1.0701F));
        chairs.addOrReplaceChild("r601", CubeListBuilder.create()
            .texOffs(437, 144).addBox(-4.2755F, -0.28F, -0.28F, 8.551F, 0.56F, 0.56F, CubeDeformation.NONE), PartPose.offsetAndRotation(-31.6F, -11.6F, -25.3F, -1.5708F, 0.0F, 1.759F));
        chairs.addOrReplaceChild("r602", CubeListBuilder.create()
            .texOffs(368, 144).addBox(-5.2498F, -0.28F, -0.28F, 10.4995F, 0.56F, 0.56F, CubeDeformation.NONE), PartPose.offsetAndRotation(-35.6F, -4.2F, -18.7F, -3.1416F, 0.0F, 2.2753F));
        chairs.addOrReplaceChild("r603", CubeListBuilder.create()
            .texOffs(171, 144).addBox(-6.0415F, -0.28F, -0.28F, 12.083F, 0.56F, 0.56F, NSEDU), PartPose.offsetAndRotation(-35.7F, -5.5F, -18.7F, 0.0F, 0.0F, 1.0701F));
        chairs.addOrReplaceChild("r604", CubeListBuilder.create()
            .texOffs(456, 144).addBox(-4.2755F, -0.28F, -0.28F, 8.551F, 0.56F, 0.56F, CubeDeformation.NONE), PartPose.offsetAndRotation(-31.6F, -11.6F, -18.7F, -1.5708F, 0.0F, 1.759F));
        chairs.addOrReplaceChild("r605", CubeListBuilder.create()
            .texOffs(460, 127).addBox(-0.2485F, -0.6F, -0.7F, 0.4971F, 0.6F, 1.4F, D), PartPose.offsetAndRotation(-38.0F, -11.9F, -25.3F, -1.5708F, 0.3927F, 0.0F));
        chairs.addOrReplaceChild("r606", CubeListBuilder.create()
            .texOffs(460, 127).addBox(-0.2485F, -0.6F, -0.7F, 0.4971F, 0.6F, 1.4F, D), PartPose.offsetAndRotation(-38.0F, -11.9F, -25.3F, -1.5708F, 1.1781F, 0.0F));
        chairs.addOrReplaceChild("r607", CubeListBuilder.create()
            .texOffs(460, 127).addBox(-0.2485F, -0.6F, -0.7F, 0.4971F, 0.6F, 1.4F, D), PartPose.offsetAndRotation(-38.0F, -11.9F, -25.3F, 1.5708F, 1.1781F, 3.1416F));
        chairs.addOrReplaceChild("r608", CubeListBuilder.create()
            .texOffs(460, 127).addBox(-0.2485F, -0.6F, -0.7F, 0.4971F, 0.6F, 1.4F, D), PartPose.offsetAndRotation(-38.0F, -11.9F, -25.3F, 1.5708F, 0.3927F, 3.1416F));
        chairs.addOrReplaceChild("r609", CubeListBuilder.create()
            .texOffs(460, 127).addBox(-0.2485F, -0.6F, -0.7F, 0.4971F, 0.6F, 1.4F, D), PartPose.offsetAndRotation(-38.0F, -11.9F, -25.3F, 1.5708F, -0.3927F, -3.1416F));
        chairs.addOrReplaceChild("r610", CubeListBuilder.create()
            .texOffs(460, 127).addBox(-0.2485F, -0.6F, -0.7F, 0.4971F, 0.6F, 1.4F, D), PartPose.offsetAndRotation(-38.0F, -11.9F, -25.3F, 1.5708F, -1.1781F, -3.1416F));
        chairs.addOrReplaceChild("r611", CubeListBuilder.create()
            .texOffs(460, 127).addBox(-0.2485F, -0.6F, -0.7F, 0.4971F, 0.6F, 1.4F, D), PartPose.offsetAndRotation(-38.0F, -11.9F, -25.3F, -1.5708F, -1.1781F, 0.0F));
        chairs.addOrReplaceChild("r612", CubeListBuilder.create()
            .texOffs(460, 127).addBox(-0.2485F, -0.6F, -0.7F, 0.4971F, 0.6F, 1.4F, D), PartPose.offsetAndRotation(-38.0F, -11.9F, -25.3F, -1.5708F, -0.3927F, 0.0F));
        chairs.addOrReplaceChild("r613", CubeListBuilder.create()
            .texOffs(263, 150).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-38.0F, -11.2F, -25.3F, 1.5708F, 0.0F, 0.0F));
        chairs.addOrReplaceChild("r614", CubeListBuilder.create()
            .texOffs(263, 150).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-38.0F, -12.6F, -25.3F, -1.5708F, 0.0F, 0.0F));
        chairs.addOrReplaceChild("r615", CubeListBuilder.create()
            .texOffs(391, 144).addBox(-5.2498F, -0.28F, -0.28F, 10.4995F, 0.56F, 0.56F, CubeDeformation.NONE), PartPose.offsetAndRotation(-35.6F, -4.2F, 10.7F, -3.1416F, 0.0F, 2.2753F));
        chairs.addOrReplaceChild("r616", CubeListBuilder.create()
            .texOffs(197, 144).addBox(-6.0415F, -0.28F, -0.28F, 12.083F, 0.56F, 0.56F, NSEDU), PartPose.offsetAndRotation(-35.7F, -5.5F, 10.7F, 0.0F, 0.0F, 1.0701F));
        chairs.addOrReplaceChild("r617", CubeListBuilder.create()
            .texOffs(475, 144).addBox(-4.2755F, -0.28F, -0.28F, 8.551F, 0.56F, 0.56F, CubeDeformation.NONE), PartPose.offsetAndRotation(-31.6F, -11.6F, 10.7F, -1.5708F, 0.0F, 1.759F));
        chairs.addOrReplaceChild("r618", CubeListBuilder.create()
            .texOffs(414, 144).addBox(-5.2498F, -0.28F, -0.28F, 10.4995F, 0.56F, 0.56F, CubeDeformation.NONE), PartPose.offsetAndRotation(-35.6F, -4.2F, 17.3F, -3.1416F, 0.0F, 2.2753F));
        chairs.addOrReplaceChild("r619", CubeListBuilder.create()
            .texOffs(223, 144).addBox(-6.0415F, -0.28F, -0.28F, 12.083F, 0.56F, 0.56F, NSEDU), PartPose.offsetAndRotation(-35.7F, -5.5F, 17.3F, 0.0F, 0.0F, 1.0701F));
        chairs.addOrReplaceChild("r620", CubeListBuilder.create()
            .texOffs(0, 146).addBox(-4.2755F, -0.28F, -0.28F, 8.551F, 0.56F, 0.56F, CubeDeformation.NONE), PartPose.offsetAndRotation(-31.6F, -11.6F, 17.3F, -1.5708F, 0.0F, 1.759F));
        chairs.addOrReplaceChild("r621", CubeListBuilder.create()
            .texOffs(460, 127).addBox(-0.2485F, -0.6F, -0.7F, 0.4971F, 0.6F, 1.4F, D), PartPose.offsetAndRotation(-38.0F, -11.9F, 10.7F, -1.5708F, 0.3927F, 0.0F));
        chairs.addOrReplaceChild("r622", CubeListBuilder.create()
            .texOffs(460, 127).addBox(-0.2485F, -0.6F, -0.7F, 0.4971F, 0.6F, 1.4F, D), PartPose.offsetAndRotation(-38.0F, -11.9F, 10.7F, -1.5708F, 1.1781F, 0.0F));
        chairs.addOrReplaceChild("r623", CubeListBuilder.create()
            .texOffs(460, 127).addBox(-0.2485F, -0.6F, -0.7F, 0.4971F, 0.6F, 1.4F, D), PartPose.offsetAndRotation(-38.0F, -11.9F, 10.7F, 1.5708F, 1.1781F, 3.1416F));
        chairs.addOrReplaceChild("r624", CubeListBuilder.create()
            .texOffs(460, 127).addBox(-0.2485F, -0.6F, -0.7F, 0.4971F, 0.6F, 1.4F, D), PartPose.offsetAndRotation(-38.0F, -11.9F, 10.7F, 1.5708F, 0.3927F, 3.1416F));
        chairs.addOrReplaceChild("r625", CubeListBuilder.create()
            .texOffs(460, 127).addBox(-0.2485F, -0.6F, -0.7F, 0.4971F, 0.6F, 1.4F, D), PartPose.offsetAndRotation(-38.0F, -11.9F, 10.7F, 1.5708F, -0.3927F, -3.1416F));
        chairs.addOrReplaceChild("r626", CubeListBuilder.create()
            .texOffs(460, 127).addBox(-0.2485F, -0.6F, -0.7F, 0.4971F, 0.6F, 1.4F, D), PartPose.offsetAndRotation(-38.0F, -11.9F, 10.7F, 1.5708F, -1.1781F, -3.1416F));
        chairs.addOrReplaceChild("r627", CubeListBuilder.create()
            .texOffs(460, 127).addBox(-0.2485F, -0.6F, -0.7F, 0.4971F, 0.6F, 1.4F, D), PartPose.offsetAndRotation(-38.0F, -11.9F, 10.7F, -1.5708F, -1.1781F, 0.0F));
        chairs.addOrReplaceChild("r628", CubeListBuilder.create()
            .texOffs(460, 127).addBox(-0.2485F, -0.6F, -0.7F, 0.4971F, 0.6F, 1.4F, D), PartPose.offsetAndRotation(-38.0F, -11.9F, 10.7F, -1.5708F, -0.3927F, 0.0F));
        chairs.addOrReplaceChild("r629", CubeListBuilder.create()
            .texOffs(263, 150).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-38.0F, -11.2F, 10.7F, 1.5708F, 0.0F, 0.0F));
        chairs.addOrReplaceChild("r630", CubeListBuilder.create()
            .texOffs(263, 150).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-38.0F, -12.6F, 10.7F, -1.5708F, 0.0F, 0.0F));
        chairs.addOrReplaceChild("r631", CubeListBuilder.create()
            .texOffs(249, 144).addBox(-5.5606F, -0.3F, -0.3F, 11.1212F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-36.0F, -4.6F, -8.2F, 0.0F, 0.0F, 0.9129F));
        chairs.addOrReplaceChild("r632", CubeListBuilder.create()
            .texOffs(273, 144).addBox(-5.5606F, -0.3F, -0.3F, 11.1212F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-36.0F, -4.6F, -8.2F, -3.1416F, 0.0F, 2.2287F));
        chairs.addOrReplaceChild("r633", CubeListBuilder.create()
            .texOffs(297, 144).addBox(-5.5606F, -0.3F, -0.3F, 11.1212F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-36.0F, -4.6F, 0.2F, 0.0F, 0.0F, 0.9129F));
        chairs.addOrReplaceChild("r634", CubeListBuilder.create()
            .texOffs(321, 144).addBox(-5.5606F, -0.3F, -0.3F, 11.1212F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-36.0F, -4.6F, 0.2F, -3.1416F, 0.0F, 2.2287F));
        chairs.addOrReplaceChild("r635", CubeListBuilder.create()
            .texOffs(105, 150).addBox(-0.4556F, -1.1F, -0.35F, 0.9113F, 1.1F, 0.7F, D), PartPose.offsetAndRotation(-36.0F, -10.05F, -4.0F, -1.5708F, 0.3927F, 0.0F));
        chairs.addOrReplaceChild("r636", CubeListBuilder.create()
            .texOffs(109, 150).addBox(-0.4556F, -1.1F, -0.35F, 0.9113F, 1.1F, 0.7F, D), PartPose.offsetAndRotation(-36.0F, -10.05F, -4.0F, -1.5708F, 1.1781F, 0.0F));
        chairs.addOrReplaceChild("r637", CubeListBuilder.create()
            .texOffs(113, 150).addBox(-0.4556F, -1.1F, -0.35F, 0.9113F, 1.1F, 0.7F, D), PartPose.offsetAndRotation(-36.0F, -10.05F, -4.0F, 1.5708F, 1.1781F, 3.1416F));
        chairs.addOrReplaceChild("r638", CubeListBuilder.create()
            .texOffs(117, 150).addBox(-0.4556F, -1.1F, -0.35F, 0.9113F, 1.1F, 0.7F, D), PartPose.offsetAndRotation(-36.0F, -10.05F, -4.0F, 1.5708F, 0.3927F, 3.1416F));
        chairs.addOrReplaceChild("r639", CubeListBuilder.create()
            .texOffs(121, 150).addBox(-0.4556F, -1.1F, -0.35F, 0.9113F, 1.1F, 0.7F, D), PartPose.offsetAndRotation(-36.0F, -10.05F, -4.0F, 1.5708F, -0.3927F, -3.1416F));
        chairs.addOrReplaceChild("r640", CubeListBuilder.create()
            .texOffs(125, 150).addBox(-0.4556F, -1.1F, -0.35F, 0.9113F, 1.1F, 0.7F, D), PartPose.offsetAndRotation(-36.0F, -10.05F, -4.0F, 1.5708F, -1.1781F, -3.1416F));
        chairs.addOrReplaceChild("r641", CubeListBuilder.create()
            .texOffs(129, 150).addBox(-0.4556F, -1.1F, -0.35F, 0.9113F, 1.1F, 0.7F, D), PartPose.offsetAndRotation(-36.0F, -10.05F, -4.0F, -1.5708F, -1.1781F, 0.0F));
        chairs.addOrReplaceChild("r642", CubeListBuilder.create()
            .texOffs(133, 150).addBox(-0.4556F, -1.1F, -0.35F, 0.9113F, 1.1F, 0.7F, D), PartPose.offsetAndRotation(-36.0F, -10.05F, -4.0F, -1.5708F, -0.3927F, 0.0F));
        chairs.addOrReplaceChild("r643", CubeListBuilder.create()
            .texOffs(200, 129).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-36.0F, -9.7F, -4.0F, 1.5708F, 0.0F, 0.0F));
        chairs.addOrReplaceChild("r644", CubeListBuilder.create()
            .texOffs(205, 129).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-36.0F, -10.4F, -4.0F, -1.5708F, 0.0F, 0.0F));
        chairs.addOrReplaceChild("r645", CubeListBuilder.create()
            .texOffs(238, 127).addBox(-0.3521F, -0.85F, -0.9F, 0.7042F, 0.85F, 1.8F, D), PartPose.offsetAndRotation(-36.0F, -11.3F, -4.0F, -1.5708F, 0.3927F, 0.0F));
        chairs.addOrReplaceChild("r646", CubeListBuilder.create()
            .texOffs(244, 127).addBox(-0.3521F, -0.85F, -0.9F, 0.7042F, 0.85F, 1.8F, D), PartPose.offsetAndRotation(-36.0F, -11.3F, -4.0F, -1.5708F, 1.1781F, 0.0F));
        chairs.addOrReplaceChild("r647", CubeListBuilder.create()
            .texOffs(250, 127).addBox(-0.3521F, -0.85F, -0.9F, 0.7042F, 0.85F, 1.8F, D), PartPose.offsetAndRotation(-36.0F, -11.3F, -4.0F, 1.5708F, 1.1781F, 3.1416F));
        chairs.addOrReplaceChild("r648", CubeListBuilder.create()
            .texOffs(256, 127).addBox(-0.3521F, -0.85F, -0.9F, 0.7042F, 0.85F, 1.8F, D), PartPose.offsetAndRotation(-36.0F, -11.3F, -4.0F, 1.5708F, 0.3927F, 3.1416F));
        chairs.addOrReplaceChild("r649", CubeListBuilder.create()
            .texOffs(262, 127).addBox(-0.3521F, -0.85F, -0.9F, 0.7042F, 0.85F, 1.8F, D), PartPose.offsetAndRotation(-36.0F, -11.3F, -4.0F, 1.5708F, -0.3927F, -3.1416F));
        chairs.addOrReplaceChild("r650", CubeListBuilder.create()
            .texOffs(268, 127).addBox(-0.3521F, -0.85F, -0.9F, 0.7042F, 0.85F, 1.8F, D), PartPose.offsetAndRotation(-36.0F, -11.3F, -4.0F, 1.5708F, -1.1781F, -3.1416F));
        chairs.addOrReplaceChild("r651", CubeListBuilder.create()
            .texOffs(274, 127).addBox(-0.3521F, -0.85F, -0.9F, 0.7042F, 0.85F, 1.8F, D), PartPose.offsetAndRotation(-36.0F, -11.3F, -4.0F, -1.5708F, -1.1781F, 0.0F));
        chairs.addOrReplaceChild("r652", CubeListBuilder.create()
            .texOffs(280, 127).addBox(-0.3521F, -0.85F, -0.9F, 0.7042F, 0.85F, 1.8F, D), PartPose.offsetAndRotation(-36.0F, -11.3F, -4.0F, -1.5708F, -0.3927F, 0.0F));
        chairs.addOrReplaceChild("r653", CubeListBuilder.create()
            .texOffs(137, 150).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-36.0F, -10.4F, -4.0F, 1.5708F, 0.0F, 0.0F));
        chairs.addOrReplaceChild("r654", CubeListBuilder.create()
            .texOffs(141, 150).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-36.0F, -12.2F, -4.0F, -1.5708F, 0.0F, 0.0F));
        chairs.addOrReplaceChild("r655", CubeListBuilder.create()
            .texOffs(145, 150).addBox(-0.4556F, -1.1F, -0.35F, 0.9113F, 1.1F, 0.7F, D), PartPose.offsetAndRotation(-36.0F, -12.55F, -4.0F, -1.5708F, 0.3927F, 0.0F));
        chairs.addOrReplaceChild("r656", CubeListBuilder.create()
            .texOffs(149, 150).addBox(-0.4556F, -1.1F, -0.35F, 0.9113F, 1.1F, 0.7F, D), PartPose.offsetAndRotation(-36.0F, -12.55F, -4.0F, -1.5708F, 1.1781F, 0.0F));
        chairs.addOrReplaceChild("r657", CubeListBuilder.create()
            .texOffs(153, 150).addBox(-0.4556F, -1.1F, -0.35F, 0.9113F, 1.1F, 0.7F, D), PartPose.offsetAndRotation(-36.0F, -12.55F, -4.0F, 1.5708F, 1.1781F, 3.1416F));
        chairs.addOrReplaceChild("r658", CubeListBuilder.create()
            .texOffs(157, 150).addBox(-0.4556F, -1.1F, -0.35F, 0.9113F, 1.1F, 0.7F, D), PartPose.offsetAndRotation(-36.0F, -12.55F, -4.0F, 1.5708F, 0.3927F, 3.1416F));
        chairs.addOrReplaceChild("r659", CubeListBuilder.create()
            .texOffs(161, 150).addBox(-0.4556F, -1.1F, -0.35F, 0.9113F, 1.1F, 0.7F, D), PartPose.offsetAndRotation(-36.0F, -12.55F, -4.0F, 1.5708F, -0.3927F, -3.1416F));
        chairs.addOrReplaceChild("r660", CubeListBuilder.create()
            .texOffs(165, 150).addBox(-0.4556F, -1.1F, -0.35F, 0.9113F, 1.1F, 0.7F, D), PartPose.offsetAndRotation(-36.0F, -12.55F, -4.0F, 1.5708F, -1.1781F, -3.1416F));
        chairs.addOrReplaceChild("r661", CubeListBuilder.create()
            .texOffs(169, 150).addBox(-0.4556F, -1.1F, -0.35F, 0.9113F, 1.1F, 0.7F, D), PartPose.offsetAndRotation(-36.0F, -12.55F, -4.0F, -1.5708F, -1.1781F, 0.0F));
        chairs.addOrReplaceChild("r662", CubeListBuilder.create()
            .texOffs(173, 150).addBox(-0.4556F, -1.1F, -0.35F, 0.9113F, 1.1F, 0.7F, D), PartPose.offsetAndRotation(-36.0F, -12.55F, -4.0F, -1.5708F, -0.3927F, 0.0F));
        chairs.addOrReplaceChild("r663", CubeListBuilder.create()
            .texOffs(210, 129).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-36.0F, -12.2F, -4.0F, 1.5708F, 0.0F, 0.0F));
        chairs.addOrReplaceChild("r664", CubeListBuilder.create()
            .texOffs(215, 129).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-36.0F, -12.9F, -4.0F, -1.5708F, 0.0F, 0.0F));
        chairs.addOrReplaceChild("r665", CubeListBuilder.create()
            .texOffs(177, 150).addBox(-0.2485F, -0.6F, -0.6F, 0.4971F, 0.6F, 1.2F, D), PartPose.offsetAndRotation(-33.6F, -10.3F, -7.2F, -1.5708F, 0.3927F, 0.0F));
        chairs.addOrReplaceChild("r666", CubeListBuilder.create()
            .texOffs(181, 150).addBox(-0.2485F, -0.6F, -0.6F, 0.4971F, 0.6F, 1.2F, D), PartPose.offsetAndRotation(-33.6F, -10.3F, -7.2F, -1.5708F, 1.1781F, 0.0F));
        chairs.addOrReplaceChild("r667", CubeListBuilder.create()
            .texOffs(185, 150).addBox(-0.2485F, -0.6F, -0.6F, 0.4971F, 0.6F, 1.2F, D), PartPose.offsetAndRotation(-33.6F, -10.3F, -7.2F, 1.5708F, 1.1781F, 3.1416F));
        chairs.addOrReplaceChild("r668", CubeListBuilder.create()
            .texOffs(189, 150).addBox(-0.2485F, -0.6F, -0.6F, 0.4971F, 0.6F, 1.2F, D), PartPose.offsetAndRotation(-33.6F, -10.3F, -7.2F, 1.5708F, 0.3927F, 3.1416F));
        chairs.addOrReplaceChild("r669", CubeListBuilder.create()
            .texOffs(193, 150).addBox(-0.2485F, -0.6F, -0.6F, 0.4971F, 0.6F, 1.2F, D), PartPose.offsetAndRotation(-33.6F, -10.3F, -7.2F, 1.5708F, -0.3927F, -3.1416F));
        chairs.addOrReplaceChild("r670", CubeListBuilder.create()
            .texOffs(197, 150).addBox(-0.2485F, -0.6F, -0.6F, 0.4971F, 0.6F, 1.2F, D), PartPose.offsetAndRotation(-33.6F, -10.3F, -7.2F, 1.5708F, -1.1781F, -3.1416F));
        chairs.addOrReplaceChild("r671", CubeListBuilder.create()
            .texOffs(201, 150).addBox(-0.2485F, -0.6F, -0.6F, 0.4971F, 0.6F, 1.2F, D), PartPose.offsetAndRotation(-33.6F, -10.3F, -7.2F, -1.5708F, -1.1781F, 0.0F));
        chairs.addOrReplaceChild("r672", CubeListBuilder.create()
            .texOffs(205, 150).addBox(-0.2485F, -0.6F, -0.6F, 0.4971F, 0.6F, 1.2F, D), PartPose.offsetAndRotation(-33.6F, -10.3F, -7.2F, -1.5708F, -0.3927F, 0.0F));
        chairs.addOrReplaceChild("r673", CubeListBuilder.create()
            .texOffs(266, 150).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-33.6F, -9.7F, -7.2F, 1.5708F, 0.0F, 0.0F));
        chairs.addOrReplaceChild("r674", CubeListBuilder.create()
            .texOffs(269, 150).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-33.6F, -10.9F, -7.2F, -1.5708F, 0.0F, 0.0F));
    }

    private static void jacks(PartDefinition root) {
        PartDefinition jacks = root.addOrReplaceChild("jacks", CubeListBuilder.create()
            .texOffs(96, 98).addBox(10.9F, 0.0F, -41.1F, 2.2F, 4.5F, 2.2F, CubeDeformation.NONE)
            .texOffs(105, 98).addBox(-13.1F, 0.0F, -41.1F, 2.2F, 4.5F, 2.2F, CubeDeformation.NONE)
            .texOffs(114, 98).addBox(10.9F, 0.0F, 36.9F, 2.2F, 4.5F, 2.2F, CubeDeformation.NONE)
            .texOffs(123, 98).addBox(-13.1F, 0.0F, 36.9F, 2.2F, 4.5F, 2.2F, CubeDeformation.NONE), PartPose.offset(0.0F, 15.0F, 0.0F));
        jacks.addOrReplaceChild("r675", CubeListBuilder.create()
            .texOffs(317, 146).addBox(-2.3F, -0.7F, -0.2899F, 4.6F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(12.0F, 5.9F, -40.0F, -1.1781F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r676", CubeListBuilder.create()
            .texOffs(317, 146).addBox(-2.3F, -0.7F, -0.2899F, 4.6F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(12.0F, 5.9F, -40.0F, -0.3927F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r677", CubeListBuilder.create()
            .texOffs(317, 146).addBox(-2.3F, -0.7F, -0.2899F, 4.6F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(12.0F, 5.9F, -40.0F, 0.3927F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r678", CubeListBuilder.create()
            .texOffs(317, 146).addBox(-2.3F, -0.7F, -0.2899F, 4.6F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(12.0F, 5.9F, -40.0F, 1.1781F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r679", CubeListBuilder.create()
            .texOffs(317, 146).addBox(-2.3F, -0.7F, -0.2899F, 4.6F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(12.0F, 5.9F, -40.0F, 1.9635F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r680", CubeListBuilder.create()
            .texOffs(317, 146).addBox(-2.3F, -0.7F, -0.2899F, 4.6F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(12.0F, 5.9F, -40.0F, 2.7489F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r681", CubeListBuilder.create()
            .texOffs(317, 146).addBox(-2.3F, -0.7F, -0.2899F, 4.6F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(12.0F, 5.9F, -40.0F, -2.7489F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r682", CubeListBuilder.create()
            .texOffs(317, 146).addBox(-2.3F, -0.7F, -0.2899F, 4.6F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(12.0F, 5.9F, -40.0F, -1.9635F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r683", CubeListBuilder.create()
            .texOffs(164, 115).addBox(10.0F, 38.0F, -0.9F, 4.0F, 4.0F, 0.9F, CubeDeformation.NONE)
            .texOffs(352, 115).addBox(-14.0F, 38.0F, -0.9F, 4.0F, 4.0F, 0.9F, CubeDeformation.NONE)
            .texOffs(415, 115).addBox(10.0F, -40.0F, -0.9F, 4.0F, 4.0F, 0.9F, CubeDeformation.NONE)
            .texOffs(425, 115).addBox(-14.0F, -40.0F, -0.9F, 4.0F, 4.0F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        jacks.addOrReplaceChild("r684", CubeListBuilder.create()
            .texOffs(317, 146).addBox(-2.3F, -0.7F, -0.2899F, 4.6F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(-12.0F, 5.9F, -40.0F, -1.1781F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r685", CubeListBuilder.create()
            .texOffs(317, 146).addBox(-2.3F, -0.7F, -0.2899F, 4.6F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(-12.0F, 5.9F, -40.0F, -0.3927F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r686", CubeListBuilder.create()
            .texOffs(317, 146).addBox(-2.3F, -0.7F, -0.2899F, 4.6F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(-12.0F, 5.9F, -40.0F, 0.3927F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r687", CubeListBuilder.create()
            .texOffs(317, 146).addBox(-2.3F, -0.7F, -0.2899F, 4.6F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(-12.0F, 5.9F, -40.0F, 1.1781F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r688", CubeListBuilder.create()
            .texOffs(317, 146).addBox(-2.3F, -0.7F, -0.2899F, 4.6F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(-12.0F, 5.9F, -40.0F, 1.9635F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r689", CubeListBuilder.create()
            .texOffs(317, 146).addBox(-2.3F, -0.7F, -0.2899F, 4.6F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(-12.0F, 5.9F, -40.0F, 2.7489F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r690", CubeListBuilder.create()
            .texOffs(317, 146).addBox(-2.3F, -0.7F, -0.2899F, 4.6F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(-12.0F, 5.9F, -40.0F, -2.7489F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r691", CubeListBuilder.create()
            .texOffs(317, 146).addBox(-2.3F, -0.7F, -0.2899F, 4.6F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(-12.0F, 5.9F, -40.0F, -1.9635F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r692", CubeListBuilder.create()
            .texOffs(317, 146).addBox(-2.3F, -0.7F, -0.2899F, 4.6F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(12.0F, 5.9F, 38.0F, -1.1781F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r693", CubeListBuilder.create()
            .texOffs(317, 146).addBox(-2.3F, -0.7F, -0.2899F, 4.6F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(12.0F, 5.9F, 38.0F, -0.3927F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r694", CubeListBuilder.create()
            .texOffs(317, 146).addBox(-2.3F, -0.7F, -0.2899F, 4.6F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(12.0F, 5.9F, 38.0F, 0.3927F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r695", CubeListBuilder.create()
            .texOffs(317, 146).addBox(-2.3F, -0.7F, -0.2899F, 4.6F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(12.0F, 5.9F, 38.0F, 1.1781F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r696", CubeListBuilder.create()
            .texOffs(317, 146).addBox(-2.3F, -0.7F, -0.2899F, 4.6F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(12.0F, 5.9F, 38.0F, 1.9635F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r697", CubeListBuilder.create()
            .texOffs(317, 146).addBox(-2.3F, -0.7F, -0.2899F, 4.6F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(12.0F, 5.9F, 38.0F, 2.7489F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r698", CubeListBuilder.create()
            .texOffs(317, 146).addBox(-2.3F, -0.7F, -0.2899F, 4.6F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(12.0F, 5.9F, 38.0F, -2.7489F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r699", CubeListBuilder.create()
            .texOffs(317, 146).addBox(-2.3F, -0.7F, -0.2899F, 4.6F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(12.0F, 5.9F, 38.0F, -1.9635F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r700", CubeListBuilder.create()
            .texOffs(317, 146).addBox(-2.3F, -0.7F, -0.2899F, 4.6F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(-12.0F, 5.9F, 38.0F, -1.1781F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r701", CubeListBuilder.create()
            .texOffs(317, 146).addBox(-2.3F, -0.7F, -0.2899F, 4.6F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(-12.0F, 5.9F, 38.0F, -0.3927F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r702", CubeListBuilder.create()
            .texOffs(317, 146).addBox(-2.3F, -0.7F, -0.2899F, 4.6F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(-12.0F, 5.9F, 38.0F, 0.3927F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r703", CubeListBuilder.create()
            .texOffs(317, 146).addBox(-2.3F, -0.7F, -0.2899F, 4.6F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(-12.0F, 5.9F, 38.0F, 1.1781F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r704", CubeListBuilder.create()
            .texOffs(317, 146).addBox(-2.3F, -0.7F, -0.2899F, 4.6F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(-12.0F, 5.9F, 38.0F, 1.9635F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r705", CubeListBuilder.create()
            .texOffs(317, 146).addBox(-2.3F, -0.7F, -0.2899F, 4.6F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(-12.0F, 5.9F, 38.0F, 2.7489F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r706", CubeListBuilder.create()
            .texOffs(317, 146).addBox(-2.3F, -0.7F, -0.2899F, 4.6F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(-12.0F, 5.9F, 38.0F, -2.7489F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r707", CubeListBuilder.create()
            .texOffs(317, 146).addBox(-2.3F, -0.7F, -0.2899F, 4.6F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(-12.0F, 5.9F, 38.0F, -1.9635F, 0.0F, 1.5708F));
    }
}
