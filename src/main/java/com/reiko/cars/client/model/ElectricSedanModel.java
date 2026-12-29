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
 * Electric Sedan: the same model as {@code blockbench/electric_sedan.bbmodel}. Both are written, with the texture
 * {@code textures/entity/car/electric_sedan.png}, by {@code tools/models/build.py electric_sedan}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link CarModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class ElectricSedanModel {
    private static final Set<Direction> ED = EnumSet.of(Direction.EAST, Direction.DOWN);
    private static final Set<Direction> N = EnumSet.of(Direction.NORTH);
    private static final Set<Direction> NDU = EnumSet.of(Direction.NORTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NED = EnumSet.of(Direction.NORTH, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NEDU = EnumSet.of(Direction.NORTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NSD = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.DOWN);
    private static final Set<Direction> NSDU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NSE = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.EAST);
    private static final Set<Direction> NSED = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NSEDU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NSEU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.UP);
    private static final Set<Direction> NSU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.UP);
    private static final Set<Direction> NSWD = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.DOWN);
    private static final Set<Direction> NSWDU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NSWE = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> NSWED = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NSWEU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> NSWU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.UP);
    private static final Set<Direction> NWD = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.DOWN);
    private static final Set<Direction> NWDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWED = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NWEDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.UP);
    private static final Set<Direction> S = EnumSet.of(Direction.SOUTH);
    private static final Set<Direction> SDU = EnumSet.of(Direction.SOUTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SE = EnumSet.of(Direction.SOUTH, Direction.EAST);
    private static final Set<Direction> SED = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> SEDU = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWD = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN);
    private static final Set<Direction> SWDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWE = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> SWED = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> SWEDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWEU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> WD = EnumSet.of(Direction.WEST, Direction.DOWN);

    private ElectricSedanModel() {
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        body(root);
        body2(root);
        trim(root);
        trim2(root);
        wheelFl(root);
        wheelFr(root);
        wheelRl(root);
        wheelRr(root);
        lights(root);
        signalL(root);
        signalR(root);
        return LayerDefinition.create(mesh, 256, 256);
    }

    private static void body(PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(0, 110).addBox(-10.2F, -6.0F, -30.2F, 20.4F, 1.8F, 0.0F, N)
            .texOffs(41, 110).addBox(-10.2F, -7.6F, -30.2F, 20.4F, 1.6F, 0.0F, N), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(123, 105).addBox(-1.9317F, -1.0816F, 0.0F, 3.7678F, 2.6488F, 0.0F, N), PartPose.offsetAndRotation(-11.075F, -5.25F, -29.2F, 0.3401F, 0.7002F, 0.3512F));
        body.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(131, 105).addBox(-1.8361F, -1.0816F, 0.0F, 3.7678F, 2.6488F, 0.0F, N), PartPose.offsetAndRotation(11.075F, -5.25F, -29.2F, 0.3401F, -0.7002F, -0.3512F));
        body.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(139, 105).addBox(-2.0095F, -0.9395F, 0.0F, 3.8528F, 2.2461F, 0.0F, N), PartPose.offsetAndRotation(-11.075F, -7.4F, -29.2F, 0.3281F, 0.6668F, 0.6764F));
        body.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(147, 105).addBox(-1.8433F, -0.9395F, 0.0F, 3.8528F, 2.2461F, 0.0F, N), PartPose.offsetAndRotation(11.075F, -7.4F, -29.2F, 0.3281F, -0.6668F, -0.6764F));
        body.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(161, 122).addBox(-2.1421F, -0.9427F, 0.0F, 4.2972F, 1.7646F, 0.0F, N), PartPose.offsetAndRotation(-11.9625F, -3.275F, -26.1F, 0.1224F, 1.402F, -0.3667F));
        body.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(170, 122).addBox(-2.1551F, -0.9427F, 0.0F, 4.2972F, 1.7646F, 0.0F, N), PartPose.offsetAndRotation(11.9625F, -3.275F, -26.1F, 0.1224F, -1.402F, 0.3667F));
        body.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(54, 98).addBox(-2.8046F, -1.6611F, 0.0F, 5.3951F, 3.9845F, 0.0F, N), PartPose.offsetAndRotation(-12.4875F, -5.75F, -26.1F, 1.1437F, 1.2117F, 1.0896F));
        body.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(65, 98).addBox(-2.5905F, -1.6611F, 0.0F, 5.3951F, 3.9845F, 0.0F, N), PartPose.offsetAndRotation(12.4875F, -5.75F, -26.1F, 1.1437F, -1.2117F, -1.0896F));
        body.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(245, 104).addBox(-2.5422F, -1.2157F, 0.0F, 5.1121F, 2.3324F, 0.0F, N), PartPose.offsetAndRotation(-12.4375F, -8.65F, -26.1F, 0.9401F, 1.2175F, 1.1317F));
        body.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(90, 105).addBox(-2.5699F, -1.2157F, 0.0F, 5.1121F, 2.3324F, 0.0F, N), PartPose.offsetAndRotation(12.4375F, -8.65F, -26.1F, 0.9401F, -1.2175F, -1.1317F));
        body.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(101, 105).addBox(-2.6994F, -1.275F, 0.0F, 5.3508F, 2.8934F, 0.0F, N), PartPose.offsetAndRotation(-12.8F, -9.475F, -21.5F, 1.4289F, 1.433F, 1.5667F));
        body.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(112, 105).addBox(-2.6514F, -1.275F, 0.0F, 5.3508F, 2.8934F, 0.0F, N), PartPose.offsetAndRotation(12.8F, -9.475F, -21.5F, 1.4289F, -1.433F, -1.5667F));
        body.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(76, 98).addBox(-2.6152F, -1.6168F, 0.0F, 5.1792F, 3.5777F, 0.0F, N), PartPose.offsetAndRotation(-12.825F, -9.825F, -16.65F, 1.5164F, 1.4236F, 1.6243F));
        body.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(87, 101).addBox(-2.564F, -1.6168F, 0.0F, 5.1792F, 3.5777F, 0.0F, N), PartPose.offsetAndRotation(12.825F, -9.825F, -16.65F, 1.5164F, -1.4236F, -1.6243F));
        body.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(83, 118).addBox(-4.55F, -0.8835F, 0.0F, 9.1F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(-12.375F, -3.2F, -9.65F, 0.4383F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(102, 118).addBox(-4.55F, -0.8835F, 0.0F, 9.1F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(12.375F, -3.2F, -9.65F, 0.4383F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(65, 84).addBox(-4.55F, -2.1037F, 0.0F, 9.1F, 4.2074F, 0.0F, N), PartPose.offsetAndRotation(-12.875F, -6.1F, -9.65F, 0.0595F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(84, 84).addBox(-4.55F, -2.1037F, 0.0F, 9.1F, 4.2074F, 0.0F, N), PartPose.offsetAndRotation(12.875F, -6.1F, -9.65F, 0.0595F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(169, 97).addBox(-4.6015F, -1.8202F, 0.0F, 9.1996F, 3.7649F, 0.0F, N), PartPose.offsetAndRotation(-12.825F, -10.0125F, -9.65F, 1.5225F, 1.5434F, 1.6188F));
        body.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(188, 97).addBox(-4.5981F, -1.8202F, 0.0F, 9.1996F, 3.7649F, 0.0F, N), PartPose.offsetAndRotation(12.825F, -10.0125F, -9.65F, 1.5225F, -1.5434F, -1.6188F));
        body.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(159, 118).addBox(-4.55F, -0.8835F, 0.0F, 9.1F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(-12.375F, -3.2F, -0.55F, 0.4383F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(178, 118).addBox(-4.55F, -0.8835F, 0.0F, 9.1F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(12.375F, -3.2F, -0.55F, 0.4383F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(103, 84).addBox(-4.55F, -2.1037F, 0.0F, 9.1F, 4.2074F, 0.0F, N), PartPose.offsetAndRotation(-12.875F, -6.1F, -0.55F, 0.0595F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(122, 84).addBox(-4.55F, -2.1037F, 0.0F, 9.1F, 4.2074F, 0.0F, N), PartPose.offsetAndRotation(12.875F, -6.1F, -0.55F, 0.0595F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(0, 85).addBox(-4.6049F, -1.9447F, 0.0F, 9.2064F, 4.0138F, 0.0F, N), PartPose.offsetAndRotation(-12.825F, -10.1375F, -0.55F, 1.5256F, 1.5434F, 1.6157F));
        body.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(19, 85).addBox(-4.6015F, -1.9447F, 0.0F, 9.2064F, 4.0138F, 0.0F, N), PartPose.offsetAndRotation(12.825F, -10.1375F, -0.55F, 1.5256F, -1.5434F, -1.6157F));
        body.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(43, 118).addBox(-5.0F, -0.8835F, 0.0F, 10.0F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(-12.375F, -3.2F, 9.0F, 0.4383F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(63, 118).addBox(-5.0F, -0.8835F, 0.0F, 10.0F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(12.375F, -3.2F, 9.0F, 0.4383F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(228, 83).addBox(-5.0F, -2.1037F, 0.0F, 10.0F, 4.2074F, 0.0F, N), PartPose.offsetAndRotation(-12.875F, -6.1F, 9.0F, 0.0595F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(45, 84).addBox(-5.0F, -2.1037F, 0.0F, 10.0F, 4.2074F, 0.0F, N), PartPose.offsetAndRotation(12.875F, -6.1F, 9.0F, 0.0595F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(24, 80).addBox(-5.2488F, -2.2457F, 0.0F, 10.448F, 4.9873F, 0.0F, N), PartPose.offsetAndRotation(-12.825F, -10.45F, 9.0F, 1.5317F, 1.4714F, 1.6095F));
        body.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(207, 83).addBox(-5.1992F, -2.2457F, 0.0F, 10.448F, 4.9873F, 0.0F, N), PartPose.offsetAndRotation(12.825F, -10.45F, 9.0F, 1.5317F, -1.4714F, -1.6095F));
        body.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(237, 72).addBox(-4.7435F, -2.546F, 0.0F, 9.4782F, 5.1914F, 0.0F, N), PartPose.offsetAndRotation(-12.825F, -11.05F, 18.5F, 1.5106F, 1.4822F, 1.5793F));
        body.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(0, 74).addBox(-4.7347F, -2.546F, 0.0F, 9.4782F, 5.1914F, 0.0F, N), PartPose.offsetAndRotation(12.825F, -11.05F, 18.5F, 1.5106F, -1.4822F, -1.5793F));
        body.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(104, 120).addBox(-3.0183F, -0.9327F, 0.0F, 6.0272F, 1.9664F, 0.0F, N), PartPose.offsetAndRotation(-11.8875F, -3.75F, 25.9F, 2.8711F, 1.3628F, 2.4378F));
        body.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(117, 120).addBox(-3.0089F, -0.9327F, 0.0F, 6.0272F, 1.9664F, 0.0F, N), PartPose.offsetAndRotation(11.8875F, -3.75F, 25.9F, 2.8711F, -1.3628F, -2.4378F));
        body.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(228, 88).addBox(-3.1784F, -2.4293F, 0.0F, 6.4078F, 4.5693F, 0.0F, N), PartPose.offsetAndRotation(-12.4375F, -6.75F, 25.9F, 2.479F, 1.3729F, 2.394F));
        body.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(241, 88).addBox(-3.2293F, -2.4293F, 0.0F, 6.4078F, 4.5693F, 0.0F, N), PartPose.offsetAndRotation(12.4375F, -6.75F, 25.9F, 2.479F, -1.3729F, -2.394F));
        body.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(19, 74).addBox(-3.0537F, -2.4532F, 0.0F, 6.1311F, 5.2027F, 0.0F, N), PartPose.offsetAndRotation(-12.4125F, -11.35F, 25.9F, -2.7636F, 1.4177F, -2.6832F));
        body.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(32, 74).addBox(-3.0774F, -2.4532F, 0.0F, 6.1311F, 5.2027F, 0.0F, N), PartPose.offsetAndRotation(12.4125F, -11.35F, 25.9F, -2.7636F, -1.4177F, 2.6832F));
        body.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(229, 126).addBox(-1.0104F, -1.0753F, 0.0F, 1.9606F, 1.9688F, 0.0F, N), PartPose.offsetAndRotation(-10.7F, -4.3F, 29.4F, -3.1029F, 0.6969F, 2.7382F));
        body.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(233, 126).addBox(-0.9502F, -1.0753F, 0.0F, 1.9606F, 1.9688F, 0.0F, N), PartPose.offsetAndRotation(10.7F, -4.3F, 29.4F, -3.1029F, -0.6969F, -2.7382F));
        body.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(179, 122).addBox(-1.9925F, -0.949F, 0.0F, 4.0197F, 1.8533F, 0.0F, N), PartPose.offsetAndRotation(-11.325F, -7.05F, 29.4F, -2.4159F, -0.0076F, -1.6772F));
        body.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(188, 122).addBox(-2.0273F, -0.949F, 0.0F, 4.0197F, 1.8533F, 0.0F, N), PartPose.offsetAndRotation(11.325F, -7.05F, 29.4F, -2.4159F, 0.0076F, 1.6772F));
        body.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(71, 122).addBox(-2.352F, -0.8892F, 0.0F, 4.6173F, 1.7911F, 0.0F, N), PartPose.offsetAndRotation(-11.35F, -11.2F, 29.4F, 2.401F, -0.002F, 1.6593F));
        body.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(81, 122).addBox(-2.2654F, -0.8892F, 0.0F, 4.6173F, 1.7911F, 0.0F, N), PartPose.offsetAndRotation(11.35F, -11.2F, 29.4F, 2.401F, 0.002F, -1.6593F));
        body.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(134, 73).addBox(-6.026F, -2.9024F, 0.0F, 11.7076F, 5.8027F, 0.0F, N), PartPose.offsetAndRotation(-5.675F, -15.1375F, 25.9F, -1.5862F, -0.0002F, -0.0418F));
        body.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(158, 73).addBox(-5.6815F, -2.9024F, 0.0F, 11.7076F, 5.8027F, 0.0F, N), PartPose.offsetAndRotation(5.675F, -15.1375F, 25.9F, -1.5862F, 0.0002F, 0.0418F));
        body.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(45, 94).addBox(-10.9F, -1.9F, 0.0F, 21.8F, 3.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -7.1F, 30.0F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(71, 79).addBox(-10.9F, -2.1F, 0.0F, 21.8F, 4.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -11.1F, 30.0F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(0, 45).addBox(-9.3445F, -2.7604F, 0.0F, 19.5864F, 10.6965F, 0.0F, N), PartPose.offsetAndRotation(11.2482F, -17.9258F, -7.9467F, 1.5708F, -0.6529F, -1.742F));
        body.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(94, 53).addBox(-10.242F, -2.7604F, 0.0F, 19.5864F, 10.6965F, 0.0F, N), PartPose.offsetAndRotation(-11.2482F, -17.9258F, -7.9467F, 1.5708F, 0.6529F, 1.742F));
        body.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(197, 14).addBox(-8.1745F, -6.0626F, 0.0F, 14.108F, 13.7441F, 0.0F, N), PartPose.offsetAndRotation(10.7688F, -20.6978F, 5.6F, 1.5708F, -1.5068F, -1.742F));
        body.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(226, 14).addBox(-5.9335F, -6.0626F, 0.0F, 14.108F, 13.7441F, 0.0F, N), PartPose.offsetAndRotation(-10.7688F, -20.6978F, 5.6F, 1.5708F, 1.5068F, 1.742F));
        body.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(40, 45).addBox(-10.1282F, -2.5858F, 0.0F, 17.0082F, 9.4075F, 0.0F, N), PartPose.offsetAndRotation(11.4057F, -17.0149F, 17.8833F, -1.5708F, -0.9354F, 1.3996F));
        body.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(179, 53).addBox(-6.88F, -2.5858F, 0.0F, 17.0082F, 9.4075F, 0.0F, N), PartPose.offsetAndRotation(-11.4057F, -17.0149F, 17.8833F, -1.5708F, 0.9354F, -1.3996F));
        body.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(213, 93).addBox(-8.4811F, -1.6586F, 0.0F, 16.9623F, 3.3173F, 0.0F, N), PartPose.offsetAndRotation(10.4759F, -19.5F, -10.2F, 0.0F, 0.66F, 1.5708F));
        body.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(89, 97).addBox(-8.4812F, -1.6586F, 0.0F, 16.9623F, 3.3173F, 0.0F, N), PartPose.offsetAndRotation(-10.4759F, -19.5F, -10.2F, 0.0F, 0.66F, 1.5708F));
        body.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(0, 102).addBox(-9.2711F, -1.4425F, 0.0F, 18.5421F, 2.885F, 0.0F, N), PartPose.offsetAndRotation(10.2598F, -20.75F, 17.1F, -3.1416F, -0.9424F, 1.5708F));
        body.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(38, 102).addBox(-9.271F, -1.4425F, 0.0F, 18.5421F, 2.885F, 0.0F, N), PartPose.offsetAndRotation(-10.2598F, -20.75F, 17.1F, -3.1416F, -0.9424F, 1.5708F));
        body.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(121, 116).addBox(-5.7F, -0.898F, 0.0F, 11.4F, 1.796F, 0.0F, N), PartPose.offsetAndRotation(-9.1F, -26.8625F, 2.3F, -0.8939F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(144, 116).addBox(-5.7F, -0.898F, 0.0F, 11.4F, 1.796F, 0.0F, N), PartPose.offsetAndRotation(9.1F, -26.8625F, 2.3F, -0.8939F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(123, 97).addBox(-5.7F, -1.5117F, 0.0F, 11.4F, 3.0233F, 0.0F, N), PartPose.offsetAndRotation(-6.9F, -27.6125F, 2.3F, -1.4464F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(146, 97).addBox(-5.7F, -1.5117F, 0.0F, 11.4F, 3.0233F, 0.0F, N), PartPose.offsetAndRotation(6.9F, -27.6125F, 2.3F, -1.6952F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(203, 41).addBox(-5.4F, -5.7F, 0.0F, 10.8F, 11.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -27.8F, 2.3F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(171, 101).addBox(-9.8F, -1.1314F, 0.0F, 19.6F, 2.2627F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -27.0F, -4.2F, -0.7854F, 0.0F, 0.0F));
        body.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(211, 101).addBox(-9.8F, -1.1314F, 0.0F, 19.6F, 2.2627F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -27.0F, 8.8F, 2.3562F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(0, 94).addBox(-9.8F, -0.35F, -1.4F, 19.6F, 0.7F, 2.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -15.25F, 28.8F, 0.2443F, 0.0F, 0.0F));
        body.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(155, 105).addBox(-1.3F, -0.85F, -0.65F, 2.6F, 1.7F, 1.3F, CubeDeformation.NONE), PartPose.offsetAndRotation(15.0F, -14.1F, -10.8F, 0.0F, -0.1571F, 0.0F));
        body.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(163, 105).addBox(-1.3F, -0.85F, -0.65F, 2.6F, 1.7F, 1.3F, CubeDeformation.NONE), PartPose.offsetAndRotation(-15.0F, -14.1F, -10.8F, 0.0F, 0.1571F, 0.0F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(131, 108).addBox(-9.8F, -4.2F, -30.2F, 19.6F, 1.2F, 0.0F, N)
            .texOffs(49, 128).addBox(-9.9F, -8.4F, -30.2F, 19.8F, 0.8F, 0.0F, N)
            .texOffs(129, 128).addBox(-9.0F, -8.8F, -30.2F, 18.0F, 0.4F, 0.0F, N), PartPose.ZERO);
        body_detail.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(248, 120).addBox(-1.7739F, -0.728F, 0.0F, 3.6271F, 1.4437F, 0.0F, N), PartPose.offsetAndRotation(-10.45F, -3.475F, -29.2F, 0.3518F, 0.7142F, -0.1133F));
        body_detail.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(206, 122).addBox(-1.8532F, -0.728F, 0.0F, 3.6271F, 1.4437F, 0.0F, N), PartPose.offsetAndRotation(10.45F, -3.475F, -29.2F, 0.3518F, -0.7142F, 0.1133F));
        body_detail.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(230, 122).addBox(-1.6494F, -0.6537F, 0.0F, 3.3244F, 1.4137F, 0.0F, N), PartPose.offsetAndRotation(-10.425F, -8.85F, -29.2F, -0.0333F, 0.6596F, 0.7581F));
        body_detail.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(237, 122).addBox(-1.675F, -0.6537F, 0.0F, 3.3244F, 1.4137F, 0.0F, N), PartPose.offsetAndRotation(10.425F, -8.85F, -29.2F, -0.0333F, -0.6596F, -0.7581F));
        body_detail.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(11, 122).addBox(-2.2689F, -0.6963F, 0.0F, 4.5336F, 1.4105F, 0.0F, N), PartPose.offsetAndRotation(-11.7625F, -10.3F, -26.1F, 0.2303F, 1.2496F, 1.0149F));
        body_detail.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(21, 122).addBox(-2.2647F, -0.6963F, 0.0F, 4.5336F, 1.4105F, 0.0F, N), PartPose.offsetAndRotation(11.7625F, -10.3F, -26.1F, 0.2303F, -1.2496F, -1.0149F));
        body_detail.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(226, 120).addBox(-2.5891F, -0.6866F, 0.0F, 5.1782F, 1.3732F, 0.0F, N), PartPose.offsetAndRotation(-12.15F, -11.25F, -21.5F, 0.7349F, 1.4313F, 1.4995F));
        body_detail.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(237, 120).addBox(-2.5891F, -0.6866F, 0.0F, 5.1782F, 1.3732F, 0.0F, N), PartPose.offsetAndRotation(12.15F, -11.25F, -21.5F, 0.7349F, -1.4313F, -1.4995F));
        body_detail.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(51, 122).addBox(-2.4496F, -0.6857F, 0.0F, 4.8992F, 1.3714F, 0.0F, N), PartPose.offsetAndRotation(-12.175F, -11.95F, -16.65F, 0.8056F, 1.4229F, 1.5708F));
        body_detail.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(61, 122).addBox(-2.4496F, -0.6857F, 0.0F, 4.8992F, 1.3714F, 0.0F, N), PartPose.offsetAndRotation(12.175F, -11.95F, -16.65F, 0.8056F, -1.4229F, -1.5708F));
        body_detail.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(202, 129).addBox(-1.8334F, -0.0501F, 0.0F, 3.617F, 0.1004F, 0.0F, N), PartPose.offsetAndRotation(-12.825F, -9.975F, -14.25F, 1.6198F, -0.0001F, 1.6691F));
        body_detail.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(210, 129).addBox(-1.7836F, -0.0501F, 0.0F, 3.617F, 0.1004F, 0.0F, N), PartPose.offsetAndRotation(12.825F, -9.975F, -14.25F, 1.6198F, 0.0001F, -1.6691F));
        body_detail.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(40, 130).addBox(-0.7259F, -0.0607F, 0.0F, 1.4518F, 0.1214F, 0.0F, N), PartPose.offsetAndRotation(-12.175F, -12.25F, -14.25F, 2.1739F, 0.0F, 2.3306F));
        body_detail.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(43, 130).addBox(-0.7259F, -0.0607F, 0.0F, 1.4518F, 0.1214F, 0.0F, N), PartPose.offsetAndRotation(12.175F, -12.25F, -14.25F, 2.1739F, 0.0F, -2.3306F));
        body_detail.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(121, 118).addBox(-4.5654F, -0.6895F, 0.0F, 9.1309F, 1.379F, 0.0F, N), PartPose.offsetAndRotation(-12.175F, -12.325F, -9.65F, 0.8108F, 1.5433F, 1.5708F));
        body_detail.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(140, 118).addBox(-4.5654F, -0.6895F, 0.0F, 9.1309F, 1.379F, 0.0F, N), PartPose.offsetAndRotation(12.175F, -12.325F, -9.65F, 0.8108F, -1.5433F, -1.5708F));
        body_detail.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(197, 118).addBox(-4.5654F, -0.6895F, 0.0F, 9.1309F, 1.379F, 0.0F, N), PartPose.offsetAndRotation(-12.175F, -12.575F, -0.55F, 0.8108F, 1.5433F, 1.5708F));
        body_detail.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(216, 118).addBox(-4.5654F, -0.6895F, 0.0F, 9.1309F, 1.379F, 0.0F, N), PartPose.offsetAndRotation(12.175F, -12.575F, -0.55F, 0.8108F, -1.5433F, -1.5708F));
        body_detail.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(235, 116).addBox(-5.0747F, -0.6879F, 0.0F, 10.1494F, 1.3757F, 0.0F, N), PartPose.offsetAndRotation(-12.175F, -13.2F, 9.0F, 0.8085F, 1.4711F, 1.5708F));
        body_detail.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(22, 118).addBox(-5.0747F, -0.6879F, 0.0F, 10.1494F, 1.3757F, 0.0F, N), PartPose.offsetAndRotation(12.175F, -13.2F, 9.0F, 0.8085F, -1.4711F, -1.5708F));
        body_detail.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(19, 120).addBox(-4.562F, -0.6882F, 0.0F, 9.124F, 1.3765F, 0.0F, N), PartPose.offsetAndRotation(-12.175F, -14.1F, 18.5F, 0.8091F, 1.4821F, 1.5708F));
        body_detail.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(38, 120).addBox(-4.562F, -0.6882F, 0.0F, 9.124F, 1.3765F, 0.0F, N), PartPose.offsetAndRotation(12.175F, -14.1F, 18.5F, 0.8091F, -1.4821F, -1.5708F));
        body_detail.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(156, 120).addBox(-2.9478F, -0.7345F, 0.0F, 5.9109F, 1.4368F, 0.0F, N), PartPose.offsetAndRotation(-11.7875F, -14.35F, 25.9F, 2.8788F, 1.43F, -2.7349F));
        body_detail.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(168, 120).addBox(-2.963F, -0.7345F, 0.0F, 5.9109F, 1.4368F, 0.0F, N), PartPose.offsetAndRotation(11.7875F, -14.35F, 25.9F, 2.8788F, -1.43F, 2.7349F));
        body_detail.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(114, 126).addBox(-1.0079F, -0.7143F, 0.0F, 2.0512F, 1.4086F, 0.0F, N), PartPose.offsetAndRotation(-10.775F, -14.0F, 29.4F, 2.9616F, 0.7387F, -2.8469F));
        body_detail.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(119, 126).addBox(-1.0433F, -0.7143F, 0.0F, 2.0512F, 1.4086F, 0.0F, N), PartPose.offsetAndRotation(10.775F, -14.0F, 29.4F, 2.9616F, -0.7387F, 2.8469F));
        body_detail.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(75, 116).addBox(-5.7968F, -0.6488F, 0.0F, 11.0163F, 1.2865F, 0.0F, N), PartPose.offsetAndRotation(-5.2F, -14.9F, 29.4F, -1.9177F, -0.001F, -0.0573F));
        body_detail.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(98, 116).addBox(-5.2195F, -0.6488F, 0.0F, 11.0163F, 1.2865F, 0.0F, N), PartPose.offsetAndRotation(5.2F, -14.9F, 29.4F, -1.9177F, 0.001F, 0.0573F));
        body_detail.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(47, 108).addBox(-10.4F, -0.7F, 0.0F, 20.8F, 1.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -4.5F, 30.0F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(89, 108).addBox(-10.5F, -0.6F, 0.0F, 21.0F, 1.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -13.8F, 30.0F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(89, 128).addBox(-9.8F, -0.4F, 0.0F, 19.6F, 0.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -14.6F, 30.0F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(0, 114).addBox(-8.5599F, -0.3F, -0.3F, 17.1199F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(10.7959F, -19.5F, -10.2F, 1.2935F, 0.6529F, 1.3996F));
        body_detail.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(36, 114).addBox(-8.56F, -0.3F, -0.3F, 17.1199F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.7959F, -19.5F, -10.2F, 1.8481F, 0.6529F, 1.742F));
        body_detail.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(0, 112).addBox(-9.3189F, -0.3F, -0.3F, 18.6377F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(10.5798F, -20.75F, 17.1F, -1.3591F, -0.9354F, 1.3996F));
        body_detail.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(39, 112).addBox(-9.3188F, -0.3F, -0.3F, 18.6377F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.5798F, -20.75F, 17.1F, -1.7824F, -0.9354F, 1.742F));
        body_detail.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(124, 126).addBox(-1.1823F, -0.3908F, 0.0F, 2.4537F, 1.1725F, 0.0F, N), PartPose.offsetAndRotation(9.3333F, -26.6417F, -3.9333F, 1.5066F, -0.7103F, -2.4228F));
        body_detail.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(91, 122).addBox(-2.579F, -0.7778F, 0.0F, 4.9477F, 1.1667F, 0.0F, N), PartPose.offsetAndRotation(7.8667F, -27.1417F, -3.9333F, -0.9561F, 0.3293F, 0.3488F));
        body_detail.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(129, 126).addBox(-1.2714F, -0.3908F, 0.0F, 2.4537F, 1.1725F, 0.0F, N), PartPose.offsetAndRotation(-9.3333F, -26.6417F, -3.9333F, 1.5066F, 0.7103F, 2.4228F));
        body_detail.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(101, 122).addBox(-2.3687F, -0.7778F, 0.0F, 4.9477F, 1.1667F, 0.0F, N), PartPose.offsetAndRotation(-7.8667F, -27.1417F, -3.9333F, -0.9561F, -0.3293F, -0.3488F));
        body_detail.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(134, 126).addBox(-1.2713F, -0.3908F, 0.0F, 2.4537F, 1.1725F, 0.0F, N), PartPose.offsetAndRotation(9.3333F, -26.6417F, 8.5333F, -1.635F, -0.7103F, 0.7188F));
        body_detail.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(111, 122).addBox(-2.3688F, -0.7778F, 0.0F, 4.9477F, 1.1667F, 0.0F, N), PartPose.offsetAndRotation(7.8667F, -27.1417F, 8.5333F, 2.1854F, 0.3293F, -2.7928F));
        body_detail.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(139, 126).addBox(-1.1823F, -0.3908F, 0.0F, 2.4537F, 1.1725F, 0.0F, N), PartPose.offsetAndRotation(-9.3333F, -26.6417F, 8.5333F, -1.635F, 0.7103F, -0.7188F));
        body_detail.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(121, 122).addBox(-2.5789F, -0.7778F, 0.0F, 4.9477F, 1.1667F, 0.0F, N), PartPose.offsetAndRotation(-7.8667F, -27.1417F, 8.5333F, 2.1854F, -0.3293F, 2.7928F));
        body_detail.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(49, 124).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSWDU), PartPose.offsetAndRotation(12.7F, -5.0F, -19.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(55, 124).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, -19.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(61, 124).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, -19.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(67, 124).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, -19.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(73, 124).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, -19.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(79, 124).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, -19.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(85, 124).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, -19.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(91, 124).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, -19.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(97, 124).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, -19.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(103, 124).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, -19.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(109, 124).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSEDU), PartPose.offsetAndRotation(12.7F, -5.0F, -19.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(115, 124).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSWDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -19.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(121, 124).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -19.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(127, 124).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -19.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(133, 124).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -19.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(139, 124).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -19.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(145, 124).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -19.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(151, 124).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -19.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(157, 124).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -19.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(163, 124).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -19.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(169, 124).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -19.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(175, 124).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSEDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -19.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(181, 124).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSWDU), PartPose.offsetAndRotation(12.7F, -5.0F, 19.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(187, 124).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, 19.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(193, 124).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, 19.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(199, 124).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, 19.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(205, 124).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, 19.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(211, 124).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, 19.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(217, 124).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, 19.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(223, 124).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, 19.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(229, 124).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, 19.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(235, 124).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, 19.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(241, 124).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSEDU), PartPose.offsetAndRotation(12.7F, -5.0F, 19.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(247, 124).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSWDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 19.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(0, 126).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 19.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(6, 126).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 19.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(12, 126).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 19.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(18, 126).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 19.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(24, 126).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 19.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(30, 126).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 19.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(36, 126).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 19.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(42, 126).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 19.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(48, 126).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 19.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(54, 126).addBox(-0.9954F, -6.35F, -0.45F, 1.9908F, 0.5F, 0.9F, NSEDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 19.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(189, 126).addBox(-1.0F, -0.6F, -1.05F, 2.0F, 1.15F, 0.4F, NWEDU), PartPose.offsetAndRotation(15.0F, -14.1F, -10.8F, 0.0F, -0.1571F, 0.0F));
        body_detail.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(199, 126).addBox(-1.0F, -0.6F, -1.05F, 2.0F, 1.15F, 0.4F, NWEDU), PartPose.offsetAndRotation(-15.0F, -14.1F, -10.8F, 0.0F, 0.1571F, 0.0F));
        PartDefinition hood = body.addOrReplaceChild("hood", CubeListBuilder.create(), PartPose.offset(0.0F, -13.15F, -14.3F));
        hood.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(34, 105).addBox(-5.8878F, -1.3764F, 0.0F, 10.9115F, 2.7572F, 0.0F, N), PartPose.offsetAndRotation(-4.975F, 3.625F, -14.9F, -0.8134F, -0.0003F, -0.0455F));
        hood.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(56, 105).addBox(-5.0236F, -1.3764F, 0.0F, 10.9115F, 2.7572F, 0.0F, N), PartPose.offsetAndRotation(4.975F, 3.625F, -14.9F, -0.8134F, 0.0003F, 0.0455F));
    }

    private static void body2(PartDefinition root) {
        PartDefinition hood = root.getChild("body").getChild("hood");
        hood.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(232, 78).addBox(-5.998F, -2.1754F, 0.0F, 11.6549F, 4.3734F, 0.0F, N), PartPose.offsetAndRotation(-5.6375F, 2.1375F, -11.8F, -1.3061F, 0.0019F, -0.0372F));
        hood.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(0, 80).addBox(-5.6569F, -2.1754F, 0.0F, 11.6549F, 4.3734F, 0.0F, N), PartPose.offsetAndRotation(5.6375F, 2.1375F, -11.8F, -1.3061F, -0.0019F, 0.0372F));
        hood.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(53, 72).addBox(-5.8546F, -2.5244F, 0.0F, 11.7052F, 5.0489F, 0.0F, N), PartPose.offsetAndRotation(-5.8375F, 1.225F, -7.2F, -1.4316F, 0.0F, -0.03F));
        hood.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(77, 73).addBox(-5.8506F, -2.5244F, 0.0F, 11.7052F, 5.0489F, 0.0F, N), PartPose.offsetAndRotation(5.8375F, 1.225F, -7.2F, -1.4316F, 0.0F, 0.03F));
        hood.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(159, 83).addBox(-5.8631F, -2.3759F, 0.0F, 11.7262F, 4.7518F, 0.0F, N), PartPose.offsetAndRotation(-5.85F, 0.525F, -2.35F, -1.423F, 0.0F, -0.0299F));
        hood.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(183, 83).addBox(-5.8631F, -2.3759F, 0.0F, 11.7262F, 4.7518F, 0.0F, N), PartPose.offsetAndRotation(5.85F, 0.525F, -2.35F, -1.423F, 0.0F, 0.0299F));
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(171, 107).addBox(-0.9F, -7.2F, -30.7F, 1.8F, 1.6F, 0.7F, CubeDeformation.NONE)
            .texOffs(166, 93).addBox(-10.2F, -2.8F, -30.7F, 20.4F, 0.6F, 3.1F, CubeDeformation.NONE)
            .texOffs(207, 97).addBox(-3.4F, -5.8F, -30.55F, 6.8F, 3.4F, 0.3F, NSWED)
            .texOffs(28, 98).addBox(-3.0F, -5.4F, -30.75F, 6.0F, 2.6F, 0.4F, NWEDU)
            .texOffs(115, 79).addBox(-10.0F, -5.4F, 28.8F, 20.0F, 2.6F, 1.6F, CubeDeformation.NONE)
            .texOffs(213, 88).addBox(-3.4F, -10.5F, 29.8F, 6.8F, 3.8F, 0.3F, NSWEU)
            .texOffs(41, 98).addBox(-3.0F, -10.1F, 29.9F, 6.0F, 3.0F, 0.4F, SWEDU)
            .texOffs(134, 53).addBox(-10.9F, -12.6F, -13.6F, 21.8F, 8.6F, 0.6F, NSWEU)
            .texOffs(184, 72).addBox(-10.9F, -14.2F, -15.2F, 21.8F, 1.2F, 4.4F, CubeDeformation.NONE)
            .texOffs(182, 78).addBox(-10.9F, -13.0F, -14.0F, 21.8F, 2.2F, 2.8F, NSWE)
            .texOffs(118, 93).addBox(-10.9F, -10.8F, -14.0F, 21.8F, 1.6F, 2.0F, NSWEU)
            .texOffs(179, 88).addBox(3.0F, -15.2F, -13.2F, 6.0F, 1.6F, 2.7F, NSWED)
            .texOffs(0, 66).addBox(-10.1F, -5.6F, 6.3F, 20.2F, 1.6F, 5.9F, NSWED), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(105, 15).addBox(-19.5163F, -9.1058F, 0.0F, 40.0804F, 13.9317F, 0.0F, N), PartPose.offsetAndRotation(10.8323F, -17.69F, 3.8333F, 1.5708F, -1.5068F, -1.742F));
        trim.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(0, 19).addBox(-20.5641F, -9.1058F, 0.0F, 40.0804F, 13.9317F, 0.0F, N), PartPose.offsetAndRotation(-10.8323F, -17.69F, 3.8333F, 1.5708F, 1.5068F, 1.742F));
        trim.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(0, 33).addBox(-9.55F, -5.5817F, 0.0F, 15.0F, 11.1633F, 0.0F, N), PartPose.offsetAndRotation(10.7962F, -19.3659F, -3.05F, -0.1712F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(30, 33).addBox(-5.45F, -5.5817F, 0.0F, 15.0F, 11.1633F, 0.0F, N), PartPose.offsetAndRotation(-10.7962F, -19.3659F, -3.05F, -0.1712F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(147, 41).addBox(-7.6001F, -6.2044F, 0.0F, 13.5654F, 11.0164F, 0.0F, N), PartPose.offsetAndRotation(10.7962F, -19.3659F, 10.9333F, 1.5708F, -1.4802F, -1.742F));
        trim.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(175, 41).addBox(-5.9653F, -6.2044F, 0.0F, 13.5654F, 11.0164F, 0.0F, N), PartPose.offsetAndRotation(-10.7962F, -19.3659F, 10.9333F, 1.5708F, 1.4802F, 1.742F));
        trim.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(44, 0).addBox(-11.3346F, -8.4812F, 0.0F, 22.6692F, 16.9623F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -19.4264F, -10.1052F, -0.66F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-10.9023F, -9.2711F, 0.0F, 21.8045F, 18.5421F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -20.6529F, 17.0295F, 2.1992F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(197, 0).addBox(-9.3F, -6.6F, 0.0F, 18.6F, 13.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -25.95F, 2.3F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(147, 29).addBox(-7.6F, -5.7F, 0.0F, 15.2F, 11.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -27.68F, 2.5F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(104, 89).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSWDU), PartPose.offsetAndRotation(10.65F, -5.0F, -19.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(104, 89).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSDU), PartPose.offsetAndRotation(10.65F, -5.0F, -19.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(104, 89).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSD), PartPose.offsetAndRotation(10.65F, -5.0F, -19.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(104, 89).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSDU), PartPose.offsetAndRotation(10.65F, -5.0F, -19.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(104, 89).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSDU), PartPose.offsetAndRotation(10.65F, -5.0F, -19.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(104, 89).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSD), PartPose.offsetAndRotation(10.65F, -5.0F, -19.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(104, 89).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSD), PartPose.offsetAndRotation(10.65F, -5.0F, -19.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(104, 89).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSEDU), PartPose.offsetAndRotation(10.65F, -5.0F, -19.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(186, 28).addBox(-6.1F, -6.1F, 0.0F, 12.2F, 12.2F, 0.0F, N), PartPose.offsetAndRotation(8.6F, -5.0F, -19.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(104, 89).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSWDU), PartPose.offsetAndRotation(-10.65F, -5.0F, -19.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(104, 89).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSDU), PartPose.offsetAndRotation(-10.65F, -5.0F, -19.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(104, 89).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSU), PartPose.offsetAndRotation(-10.65F, -5.0F, -19.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(104, 89).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSDU), PartPose.offsetAndRotation(-10.65F, -5.0F, -19.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(104, 89).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSDU), PartPose.offsetAndRotation(-10.65F, -5.0F, -19.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(104, 89).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSU), PartPose.offsetAndRotation(-10.65F, -5.0F, -19.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(104, 89).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSU), PartPose.offsetAndRotation(-10.65F, -5.0F, -19.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(104, 89).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSEDU), PartPose.offsetAndRotation(-10.65F, -5.0F, -19.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(211, 28).addBox(-6.1F, -6.1F, 0.0F, 12.2F, 12.2F, 0.0F, N), PartPose.offsetAndRotation(-8.6F, -5.0F, -19.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(104, 89).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSWDU), PartPose.offsetAndRotation(10.65F, -5.0F, 19.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(104, 89).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSD), PartPose.offsetAndRotation(10.65F, -5.0F, 19.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(104, 89).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSD), PartPose.offsetAndRotation(10.65F, -5.0F, 19.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(104, 89).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSD), PartPose.offsetAndRotation(10.65F, -5.0F, 19.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(104, 89).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSD), PartPose.offsetAndRotation(10.65F, -5.0F, 19.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(104, 89).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSD), PartPose.offsetAndRotation(10.65F, -5.0F, 19.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(104, 89).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSDU), PartPose.offsetAndRotation(10.65F, -5.0F, 19.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(104, 89).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSEDU), PartPose.offsetAndRotation(10.65F, -5.0F, 19.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(81, 29).addBox(-6.1F, -6.1F, 0.0F, 12.2F, 12.2F, 0.0F, N), PartPose.offsetAndRotation(8.6F, -5.0F, 19.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(104, 89).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSWDU), PartPose.offsetAndRotation(-10.65F, -5.0F, 19.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(104, 89).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSU), PartPose.offsetAndRotation(-10.65F, -5.0F, 19.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(104, 89).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSU), PartPose.offsetAndRotation(-10.65F, -5.0F, 19.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(104, 89).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSU), PartPose.offsetAndRotation(-10.65F, -5.0F, 19.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(104, 89).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSU), PartPose.offsetAndRotation(-10.65F, -5.0F, 19.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(104, 89).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSU), PartPose.offsetAndRotation(-10.65F, -5.0F, 19.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(104, 89).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSDU), PartPose.offsetAndRotation(-10.65F, -5.0F, 19.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(104, 89).addBox(-1.3967F, -2.05F, -6.3F, 2.7934F, 4.1F, 0.2F, NSEDU), PartPose.offsetAndRotation(-10.65F, -5.0F, 19.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(106, 29).addBox(-6.1F, -6.1F, 0.0F, 12.2F, 12.2F, 0.0F, N), PartPose.offsetAndRotation(-8.6F, -5.0F, 19.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(250, 93).addBox(28.4F, -4.8F, -6.8F, 2.4F, 2.6F, 0.4F, CubeDeformation.NONE)
            .texOffs(250, 97).addBox(28.4F, -4.8F, -4.2F, 2.4F, 2.6F, 0.4F, CubeDeformation.NONE)
            .texOffs(131, 101).addBox(28.4F, -4.8F, 3.8F, 2.4F, 2.6F, 0.4F, CubeDeformation.NONE)
            .texOffs(137, 101).addBox(28.4F, -4.8F, 6.4F, 2.4F, 2.6F, 0.4F, CubeDeformation.NONE)
            .texOffs(222, 97).addBox(-6.2F, -7.55F, -9.3F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(236, 97).addBox(-6.2F, -7.55F, -3.7F, 5.9F, 2.35F, 1.0F, NSWED)
            .texOffs(0, 98).addBox(-6.2F, -7.55F, 2.7F, 5.9F, 2.35F, 1.0F, NSWED)
            .texOffs(14, 98).addBox(-6.2F, -7.55F, 8.3F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(237, 53).addBox(-12.0F, -13.5F, 10.45F, 7.25F, 8.9F, 0.5F, NSDU)
            .texOffs(20, 56).addBox(-4.75F, -13.5F, 10.45F, 7.15F, 8.9F, 0.5F, NSEDU)
            .texOffs(134, 63).addBox(-12.0F, -13.5F, -10.95F, 7.25F, 8.9F, 0.5F, NSWDU)
            .texOffs(150, 63).addBox(-4.75F, -13.5F, -10.95F, 7.15F, 8.9F, 0.5F, NSEDU)
            .texOffs(183, 107).addBox(-10.8F, -7.8F, 10.25F, 2.4F, 2.4F, 0.3F, NED)
            .texOffs(189, 107).addBox(-10.8F, -7.8F, -10.55F, 2.4F, 2.4F, 0.3F, SED)
            .texOffs(214, 53).addBox(3.8F, -13.5F, 10.45F, 10.8F, 8.9F, 0.5F, CubeDeformation.NONE)
            .texOffs(40, 55).addBox(3.8F, -13.5F, -10.95F, 10.8F, 8.9F, 0.5F, CubeDeformation.NONE)
            .texOffs(195, 107).addBox(5.0F, -7.8F, 10.25F, 2.4F, 2.4F, 0.3F, NWED)
            .texOffs(201, 107).addBox(5.0F, -7.8F, -10.55F, 2.4F, 2.4F, 0.3F, SWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(105, 0).addBox(0.0F, -1.0F, -4.0F, 10.9F, 14.0F, 0.6F, NSEU)
            .texOffs(128, 0).addBox(0.0F, -14.8F, -4.0F, 10.9F, 13.8F, 0.6F, NSED)
            .texOffs(151, 0).addBox(-10.9F, -1.0F, -4.0F, 10.9F, 14.0F, 0.6F, NSWU)
            .texOffs(174, 0).addBox(-10.9F, -14.8F, -4.0F, 10.9F, 13.8F, 0.6F, NSWD)
            .texOffs(90, 0).addBox(-1.9F, -3.0F, -7.2F, 3.8F, 12.5F, 3.2F, NWED)
            .texOffs(124, 71).addBox(-1.7F, -3.0F, -8.5F, 3.4F, 5.5F, 1.3F, NWEDU)
            .texOffs(217, 107).addBox(-0.9F, 4.5F, -7.5F, 1.8F, 2.0F, 0.4F, NWEDU)
            .texOffs(111, 64).addBox(3.0F, 0.3F, -5.4F, 6.0F, 5.2F, 1.4F, WD)
            .texOffs(53, 65).addBox(-9.0F, 0.3F, -5.4F, 6.0F, 5.2F, 1.4F, ED)
            .texOffs(184, 63).addBox(3.5867F, -12.2F, -7.0F, 6.6933F, 6.7F, 1.6F, NWDU)
            .texOffs(201, 63).addBox(-3.3467F, -12.2F, -7.0F, 6.6933F, 6.7F, 1.6F, NWEDU)
            .texOffs(218, 63).addBox(-10.28F, -12.2F, -7.0F, 6.6933F, 6.7F, 1.6F, NEDU)
            .texOffs(94, 42).addBox(-10.9F, -24.0F, -14.6F, 21.8F, 9.4F, 1.0F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(177, 107).addBox(5.0F, -13.6F, -8.55F, 2.0F, 1.6F, 0.75F, NSWED), PartPose.offsetAndRotation(0.0F, -4.6647F, 4.6412F, 0.4363F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(235, 63).addBox(-3.2F, -3.35F, -0.7F, 6.4F, 6.7F, 1.4F, NWEDU), PartPose.offsetAndRotation(6.0F, -6.1F, -3.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(236, 28).addBox(2.9F, -17.5F, -0.7F, 6.2F, 11.1F, 1.4F, NSWED)
            .texOffs(83, 54).addBox(8.3F, -15.5F, -1.5F, 1.0F, 7.9F, 2.0F, NWED)
            .texOffs(166, 63).addBox(2.7F, -15.5F, -1.5F, 1.0F, 7.9F, 2.0F, NSWED)
            .texOffs(38, 89).addBox(3.9F, -21.8F, -0.9F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE)
            .texOffs(131, 29).addBox(-9.1F, -17.5F, -0.7F, 6.2F, 11.1F, 1.4F, NSWED)
            .texOffs(172, 63).addBox(-3.7F, -15.5F, -1.5F, 1.0F, 7.9F, 2.0F, NSWED)
            .texOffs(178, 63).addBox(-9.3F, -15.5F, -1.5F, 1.0F, 7.9F, 2.0F, NWED)
            .texOffs(50, 89).addBox(-8.1F, -21.8F, -0.9F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -0.0983F, -1.335F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(83, 64).addBox(-3.2F, -3.35F, -0.7F, 6.4F, 6.7F, 1.4F, NEDU), PartPose.offsetAndRotation(-6.0F, -6.1F, -3.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(60, 33).addBox(3.5867F, -16.0F, 11.2F, 6.6933F, 9.6F, 1.5F, CubeDeformation.NONE)
            .texOffs(225, 41).addBox(-3.3467F, -16.0F, 11.2F, 6.6933F, 9.6F, 1.5F, CubeDeformation.NONE)
            .texOffs(77, 42).addBox(-10.28F, -16.0F, 11.2F, 6.6933F, 9.6F, 1.5F, NSWED)
            .texOffs(109, 101).addBox(4.3F, -18.6F, 11.3F, 3.8F, 2.6F, 1.2F, NSWED)
            .texOffs(120, 101).addBox(-8.1F, -18.6F, 11.3F, 3.8F, 2.6F, 1.2F, NSWED), PartPose.offsetAndRotation(0.0F, -2.5932F, -1.0728F, -0.2094F, 0.0F, 0.0F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(131, 122).addBox(-9.6F, -8.3F, -30.4F, 4.2F, 1.1F, 0.8F, CubeDeformation.NONE)
            .texOffs(141, 122).addBox(5.4F, -8.3F, -30.4F, 4.2F, 1.1F, 0.8F, CubeDeformation.NONE)
            .texOffs(0, 105).addBox(-7.8F, -4.6F, -30.5F, 15.6F, 1.4F, 1.1F, CubeDeformation.NONE)
            .texOffs(163, 101).addBox(-9.4F, -6.0F, -30.2F, 1.0F, 2.4F, 1.0F, NSWEU)
            .texOffs(167, 101).addBox(8.4F, -6.0F, -30.2F, 1.0F, 2.4F, 1.0F, CubeDeformation.NONE)
            .texOffs(0, 108).addBox(-11.0F, -12.9F, -15.6F, 22.0F, 0.45F, 1.4F, NWEDU)
            .texOffs(174, 126).addBox(-9.8F, -6.3F, 29.8F, 1.6F, 0.5F, 0.55F, CubeDeformation.NONE)
            .texOffs(179, 126).addBox(8.2F, -6.3F, 29.8F, 1.6F, 0.5F, 0.55F, CubeDeformation.NONE)
            .texOffs(89, 120).addBox(-3.4F, -13.6F, 30.0F, 6.8F, 0.6F, 0.4F, CubeDeformation.NONE)
            .texOffs(143, 101).addBox(12.74F, -11.158F, -0.9F, 0.08F, 1.1F, 2.0F, CubeDeformation.NONE)
            .texOffs(148, 101).addBox(-12.86F, -11.158F, -0.9F, 0.08F, 1.1F, 2.0F, CubeDeformation.NONE)
            .texOffs(153, 101).addBox(12.74F, -11.646F, 11.3F, 0.08F, 1.1F, 2.0F, CubeDeformation.NONE)
            .texOffs(158, 101).addBox(-12.86F, -11.646F, 11.3F, 0.08F, 1.1F, 2.0F, CubeDeformation.NONE)
            .texOffs(4, 128).addBox(-10.9F, -12.6F, -11.3F, 21.8F, 0.4F, 0.22F, SED)
            .texOffs(96, 126).addBox(8.4F, -12.35F, -11.3F, 2.2F, 1.1F, 0.35F, SWD)
            .texOffs(102, 126).addBox(-10.6F, -12.35F, -11.3F, 2.2F, 1.1F, 0.35F, SED)
            .texOffs(108, 126).addBox(-4.7F, -12.35F, -11.3F, 2.2F, 1.1F, 0.35F, SWED)
            .texOffs(0, 122).addBox(-8.6F, -10.7F, -12.1F, 5.2F, 1.2F, 0.3F, SWE)
            .texOffs(219, 126).addBox(0.2F, -7.32F, -4.1F, 1.2F, 0.14F, 1.2F, NSWED)
            .texOffs(224, 126).addBox(-1.4F, -7.32F, -4.1F, 1.2F, 0.14F, 1.2F, NSWED)
            .texOffs(222, 107).addBox(-10.55F, -11.7F, -8.2F, 0.5F, 0.5F, 1.6F, NSED)
            .texOffs(227, 107).addBox(10.05F, -11.7F, -8.2F, 0.5F, 0.5F, 1.6F, NSWD)
            .texOffs(232, 107).addBox(-10.55F, -11.7F, 5.8F, 0.5F, 0.5F, 1.6F, NSED)
            .texOffs(237, 107).addBox(10.05F, -11.7F, 5.8F, 0.5F, 0.5F, 1.6F, NSWD), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(224, 112).addBox(-6.9256F, -0.56F, -0.36F, 13.8513F, 1.12F, 0.72F, NSWEU), PartPose.offsetAndRotation(10.8157F, -19.1354F, -8.1953F, 1.2866F, 0.6335F, 1.3996F));
        trim_detail.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(72, 114).addBox(-6.9257F, -0.56F, -0.36F, 13.8513F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.8157F, -19.1354F, -8.1953F, 1.855F, 0.6335F, 1.742F));
        trim_detail.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(57, 120).addBox(-3.4288F, -0.56F, -0.36F, 6.8575F, 1.12F, 0.72F, NSEDU), PartPose.offsetAndRotation(10.2165F, -22.6007F, 11.5828F, -1.7795F, 0.9555F, -1.742F));
        trim_detail.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(73, 120).addBox(-3.4287F, -0.56F, -0.36F, 6.8575F, 1.12F, 0.72F, NSEDU), PartPose.offsetAndRotation(-10.2165F, -22.6007F, 11.5828F, -1.3621F, 0.9555F, -1.3996F));
        trim_detail.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(130, 120).addBox(-2.6717F, -0.56F, -0.36F, 5.3435F, 1.12F, 0.72F, NSWDU), PartPose.offsetAndRotation(10.9298F, -18.4755F, 15.5692F, -1.9123F, 0.5082F, -1.742F));
        trim_detail.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(143, 120).addBox(-2.6718F, -0.56F, -0.36F, 5.3435F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.9298F, -18.4755F, 15.5692F, -1.2293F, 0.5082F, -1.3996F));
        trim_detail.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(102, 114).addBox(-6.7276F, -0.56F, -0.36F, 13.4552F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.5411F, -14.941F, 10.4661F, 1.7427F, -1.4802F, -1.742F));
        trim_detail.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(131, 114).addBox(-6.7276F, -0.56F, -0.36F, 13.4552F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(-11.5411F, -14.941F, 10.4661F, 1.3989F, -1.4802F, -1.3996F));
        trim_detail.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(152, 112).addBox(-8.5599F, -0.42F, -0.3F, 17.1199F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(10.3847F, -19.3978F, -9.85F, 1.2935F, 0.6529F, 1.3996F));
        trim_detail.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(188, 112).addBox(-8.5599F, -0.42F, -0.3F, 17.1199F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.3847F, -19.3978F, -9.85F, 1.8481F, 0.6529F, 1.742F));
        trim_detail.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(162, 110).addBox(-9.3188F, -0.42F, -0.3F, 18.6377F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(10.1685F, -20.6478F, 16.75F, -1.3591F, -0.9354F, 1.3996F));
        trim_detail.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(201, 110).addBox(-9.3189F, -0.42F, -0.3F, 18.6377F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.1685F, -20.6478F, 16.75F, -1.7824F, -0.9354F, 1.742F));
        trim_detail.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(27, 116).addBox(-5.7846F, -0.6F, 0.0F, 11.5692F, 1.2F, 0.0F, N), PartPose.offsetAndRotation(11.1115F, -19.4204F, 3.1F, -1.5708F, 0.0F, 1.3996F));
        trim_detail.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(51, 116).addBox(-5.7846F, -0.6F, 0.0F, 11.5692F, 1.2F, 0.0F, N), PartPose.offsetAndRotation(-11.1115F, -19.4204F, 3.1F, 1.5708F, 0.0F, 1.742F));
        trim_detail.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(78, 112).addBox(-8.5599F, -0.24F, -0.5F, 17.1199F, 0.48F, 1.0F, NWEDU), PartPose.offsetAndRotation(9.7759F, -19.5F, -10.2F, 1.2935F, 0.6529F, 1.3996F));
        trim_detail.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(115, 112).addBox(-8.56F, -0.24F, -0.5F, 17.1199F, 0.48F, 1.0F, SWEDU), PartPose.offsetAndRotation(-9.7759F, -19.5F, -10.2F, 1.8481F, 0.6529F, 1.742F));
        trim_detail.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(82, 110).addBox(-9.3189F, -0.24F, -0.5F, 18.6377F, 0.48F, 1.0F, SWEDU), PartPose.offsetAndRotation(9.5598F, -20.75F, 17.1F, -1.3591F, -0.9354F, 1.3996F));
        trim_detail.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(122, 110).addBox(-9.3188F, -0.24F, -0.5F, 18.6377F, 0.48F, 1.0F, NWEDU), PartPose.offsetAndRotation(-9.5598F, -20.75F, 17.1F, -1.7824F, -0.9354F, 1.742F));
        trim_detail.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(165, 128).addBox(-8.1F, -0.22F, -0.22F, 16.2F, 0.44F, 0.44F, NSEDU), PartPose.offsetAndRotation(12.0948F, -13.617F, -5.1F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(4, 129).addBox(-7.4294F, -0.22F, -0.22F, 14.8587F, 0.44F, 0.44F, SWDU), PartPose.offsetAndRotation(11.9824F, -14.267F, 10.4F, 1.3989F, 1.4819F, 1.3996F));
        trim_detail.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(199, 128).addBox(-8.1F, -0.22F, -0.22F, 16.2F, 0.44F, 0.44F, NSEDU), PartPose.offsetAndRotation(-12.0948F, -13.617F, -5.1F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(35, 129).addBox(-7.4293F, -0.22F, -0.22F, 14.8587F, 0.44F, 0.44F, NSWDU), PartPose.offsetAndRotation(-11.9824F, -14.267F, 10.4F, 1.7427F, 1.4819F, 1.742F));
        trim_detail.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(7, 124).addBox(-1.5755F, -0.6619F, 0.0F, 3.1162F, 1.3715F, 0.0F, N), PartPose.offsetAndRotation(10.9866F, -8.1087F, -29.163F, -0.0206F, -0.6647F, -0.3271F));
        trim_detail.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(14, 124).addBox(-1.5407F, -0.6619F, 0.0F, 3.1162F, 1.3715F, 0.0F, N), PartPose.offsetAndRotation(-10.9866F, -8.1087F, -29.163F, -0.0206F, 0.6647F, 0.3271F));
        trim_detail.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(214, 122).addBox(-1.7968F, -0.6398F, 0.0F, 3.6086F, 1.3868F, 0.0F, N), PartPose.offsetAndRotation(12.2124F, -9.1128F, -26.8157F, 1.1019F, -1.123F, -1.4194F));
        trim_detail.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(222, 122).addBox(-1.8118F, -0.6398F, 0.0F, 3.6086F, 1.3868F, 0.0F, N), PartPose.offsetAndRotation(-12.2124F, -9.1128F, -26.8157F, 1.1019F, 1.123F, 1.4194F));
        trim_detail.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(184, 126).addBox(-1.0304F, -0.7072F, 0.0F, 2.0693F, 1.4214F, 0.0F, N), PartPose.offsetAndRotation(12.4055F, -13.3086F, 25.0101F, 2.9783F, -1.3994F, -3.1215F));
        trim_detail.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(218, 129).addBox(-1.1F, -11.058F, -13.35F, 2.6F, 0.5F, 0.45F, CubeDeformation.NONE)
            .texOffs(225, 129).addBox(-1.1F, -11.058F, 12.9F, 2.6F, 0.5F, 0.45F, CubeDeformation.NONE)
            .texOffs(232, 129).addBox(11.1F, -11.546F, -13.35F, 2.6F, 0.5F, 0.45F, CubeDeformation.NONE)
            .texOffs(239, 129).addBox(11.1F, -11.546F, 12.9F, 2.6F, 0.5F, 0.45F, CubeDeformation.NONE)
            .texOffs(160, 114).addBox(-12.4F, -3.3F, 12.5F, 12.4F, 1.1F, 0.65F, NSWDU)
            .texOffs(187, 114).addBox(0.0F, -3.3F, 12.5F, 12.4F, 1.1F, 0.65F, NSEDU)
            .texOffs(214, 114).addBox(-12.4F, -3.3F, -13.15F, 12.4F, 1.1F, 0.65F, NSWDU)
            .texOffs(0, 116).addBox(0.0F, -3.3F, -13.15F, 12.4F, 1.1F, 0.65F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(126, 129).addBox(-6.8926F, -0.16F, -0.16F, 13.7852F, 0.32F, 0.32F, NSWDU), PartPose.offsetAndRotation(11.0079F, -19.6085F, -8.7F, 1.2742F, 0.6014F, 1.3996F));
        trim_detail.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(66, 129).addBox(-7.1F, -0.16F, -0.16F, 14.2F, 0.32F, 0.32F, CubeDeformation.NONE), PartPose.offsetAndRotation(10.0395F, -25.2085F, 2.3F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(155, 129).addBox(-6.8926F, -0.16F, -0.16F, 13.7852F, 0.32F, 0.32F, NWD), PartPose.offsetAndRotation(-11.0079F, -19.6085F, -8.7F, 1.8674F, 0.6014F, 1.742F));
        trim_detail.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(96, 129).addBox(-7.1F, -0.16F, -0.16F, 14.2F, 0.32F, 0.32F, NSWDU), PartPose.offsetAndRotation(-10.0395F, -25.2085F, 2.3F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(35, 124).addBox(-1.032F, -0.35F, -0.55F, 2.064F, 0.7F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(13.0F, -13.45F, -10.75F, 3.1295F, 0.0485F, 2.8966F));
        trim_detail.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(194, 126).addBox(-1.05F, -0.6F, 0.65F, 2.1F, 1.2F, 0.12F, SWEDU), PartPose.offsetAndRotation(15.0F, -14.1F, -10.8F, 0.0F, -0.1571F, 0.0F));
        trim_detail.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(42, 124).addBox(-1.032F, -0.35F, -0.55F, 2.064F, 0.7F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(-13.0F, -13.45F, -10.75F, 0.0121F, 0.0485F, 0.245F));
        trim_detail.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(204, 126).addBox(-1.05F, -0.6F, 0.65F, 2.1F, 1.2F, 0.12F, SWEDU), PartPose.offsetAndRotation(-15.0F, -14.1F, -10.8F, 0.0F, 0.1571F, 0.0F));
        trim_detail.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(209, 126).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -12.8F, -8.2F, 0.4174F, -0.131F, 0.2864F));
        trim_detail.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(209, 126).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -12.8F, -8.2F, 0.2675F, -0.3489F, 0.8951F));
        trim_detail.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(209, 126).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -12.8F, -8.2F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(209, 126).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -12.8F, -8.2F, -0.2675F, -0.3489F, 2.2465F));
        trim_detail.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(209, 126).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSU), PartPose.offsetAndRotation(6.0F, -12.8F, -8.2F, -0.4174F, -0.131F, 2.8552F));
        trim_detail.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(209, 126).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -12.8F, -8.2F, -0.4174F, 0.131F, -2.8552F));
        trim_detail.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(209, 126).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(6.0F, -12.8F, -8.2F, -0.2675F, 0.3489F, -2.2465F));
        trim_detail.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(209, 126).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -12.8F, -8.2F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(209, 126).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -12.8F, -8.2F, 0.2675F, 0.3489F, -0.8951F));
        trim_detail.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(209, 126).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -12.8F, -8.2F, 0.4174F, 0.131F, -0.2864F));
        trim_detail.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(246, 107).addBox(5.65F, -15.4F, -8.32F, 0.7F, 2.2F, 0.24F, NSWE), PartPose.offsetAndRotation(-6.8F, -21.7033F, -3.304F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(246, 107).addBox(5.65F, -15.4F, -8.32F, 0.7F, 2.2F, 0.24F, NSE), PartPose.offsetAndRotation(18.8F, -10.8276F, 1.7674F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(246, 107).addBox(5.65F, -15.4F, -8.32F, 0.7F, 2.2F, 0.24F, SWE), PartPose.offsetAndRotation(12.0F, -27.8662F, -6.1778F, -0.4363F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(151, 122).addBox(-12.2F, -13.3F, -6.5F, 3.7F, 1.0F, 1.0F, NSD), PartPose.offsetAndRotation(0.0F, -4.6647F, 4.6412F, 1.5708F, -1.1345F, -1.5708F));
        trim_detail.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(18, 130).addBox(6.4F, -12.95F, -9.8F, 2.0F, 0.25F, 0.3F, SEDU)
            .texOffs(23, 130).addBox(3.6F, -12.95F, -9.8F, 2.0F, 0.25F, 0.3F, SWD), PartPose.offsetAndRotation(0.0F, -4.6647F, 4.6412F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(253, 124).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(7.6F, -5.4F, -12.25F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(245, 126).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(6.0F, -5.4F, -12.25F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(248, 126).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(4.4F, -5.4F, -12.25F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(248, 107).addBox(-0.2F, -0.8F, -0.2F, 0.4F, 1.6F, 0.4F, SWE), PartPose.offsetAndRotation(0.0F, -8.2F, -5.5F, 0.1745F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(214, 126).addBox(-0.55F, -0.5F, -0.5F, 1.1F, 1.0F, 1.0F, NSWED), PartPose.offsetAndRotation(0.0F, -9.3F, -5.6F, 0.1745F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(180, 120).addBox(3.7F, -18.2F, -0.5F, 4.6F, 0.7F, 1.1F, NSWED)
            .texOffs(251, 126).addBox(6.9F, -19.5F, -0.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(253, 126).addBox(4.7F, -19.5F, -0.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(253, 28).addBox(9.0F, -18.0F, 0.7F, 0.8F, 9.0F, 0.15F, CubeDeformation.NONE)
            .texOffs(192, 120).addBox(-8.3F, -18.2F, -0.5F, 4.6F, 0.7F, 1.1F, NSWED)
            .texOffs(0, 128).addBox(-5.1F, -19.5F, -0.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(2, 128).addBox(-7.3F, -19.5F, -0.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(253, 38).addBox(-9.8F, -18.0F, 0.7F, 0.8F, 9.0F, 0.15F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -0.0983F, -1.335F, -0.2094F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(251, 63).addBox(-10.55F, 1.8F, -10.0F, 1.2F, 6.6F, 0.8F, NEDU)
            .texOffs(99, 64).addBox(9.35F, 1.8F, -10.0F, 1.2F, 6.6F, 0.8F, NWDU)
            .texOffs(103, 64).addBox(-10.55F, -12.2F, -10.0F, 1.2F, 6.6F, 0.8F, NSEU)
            .texOffs(107, 64).addBox(9.35F, -12.2F, -10.0F, 1.2F, 6.6F, 0.8F, NWU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(197, 122).addBox(-2.0F, -0.65F, -0.2F, 4.0F, 1.3F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -24.6F, -5.6F, 0.1396F, 0.0F, 0.0F));
        PartDefinition axle_front = trim.addOrReplaceChild("axle_front", CubeListBuilder.create()
            .texOffs(45, 78).addBox(-1.6F, -6.5F, -20.5F, 3.2F, 3.0F, 3.0F, NSWEU)
            .texOffs(0, 124).addBox(6.3F, -6.0F, -19.8F, 1.6F, 0.4F, 1.6F, NSWU)
            .texOffs(0, 124).addBox(-7.9F, -6.0F, -19.8F, 1.6F, 0.4F, 1.6F, NSEU), PartPose.offset(0.0F, 0.0F, 0.0F));
        axle_front.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(0, 124).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(7.1F, -6.7F, -19.0F, 0.0F, -0.3491F, 0.0F));
        axle_front.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(0, 124).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(7.1F, -7.6F, -19.0F, 0.0F, -0.6981F, 0.0F));
    }

    private static void trim2(PartDefinition root) {
        PartDefinition axle_front = root.getChild("trim").getChild("axle_front");
        PartDefinition trim = root.getChild("trim");
        axle_front.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(0, 124).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(7.1F, -8.5F, -19.0F, 0.0F, -1.0472F, 0.0F));
        axle_front.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(0, 124).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-7.1F, -6.7F, -19.0F, 0.0F, -0.3491F, 0.0F));
        axle_front.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(0, 124).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-7.1F, -7.6F, -19.0F, 0.0F, -0.6981F, 0.0F));
        axle_front.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(0, 124).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-7.1F, -8.5F, -19.0F, 0.0F, -1.0472F, 0.0F));
        axle_front.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(171, 104).addBox(-8.6F, -5.6F, -19.6F, 17.2F, 1.2F, 1.2F, NSWEU), PartPose.ZERO);
        PartDefinition axle_rear = trim.addOrReplaceChild("axle_rear", CubeListBuilder.create()
            .texOffs(58, 78).addBox(-1.6F, -6.5F, 17.5F, 3.2F, 3.0F, 3.0F, CubeDeformation.NONE)
            .texOffs(0, 124).addBox(6.3F, -6.0F, 18.2F, 1.6F, 0.4F, 1.6F, NSWU)
            .texOffs(0, 124).addBox(-7.9F, -6.0F, 18.2F, 1.6F, 0.4F, 1.6F, NSEU), PartPose.offset(0.0F, 0.0F, 0.0F));
        axle_rear.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(0, 124).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(7.1F, -6.7F, 19.0F, 0.0F, -0.3491F, 0.0F));
        axle_rear.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(0, 124).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(7.1F, -7.6F, 19.0F, 0.0F, -0.6981F, 0.0F));
        axle_rear.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(0, 124).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, SWEU), PartPose.offsetAndRotation(7.1F, -8.5F, 19.0F, 0.0F, -1.0472F, 0.0F));
        axle_rear.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(0, 124).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-7.1F, -6.7F, 19.0F, 0.0F, -0.3491F, 0.0F));
        axle_rear.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(0, 124).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-7.1F, -7.6F, 19.0F, 0.0F, -0.6981F, 0.0F));
        axle_rear.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(0, 124).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-7.1F, -8.5F, 19.0F, 0.0F, -1.0472F, 0.0F));
        axle_rear.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(208, 104).addBox(-8.6F, -5.6F, 18.4F, 17.2F, 1.2F, 1.2F, CubeDeformation.NONE), PartPose.ZERO);
    }

    private static void wheelFl(PartDefinition root) {
        PartDefinition wheel_fl = root.addOrReplaceChild("wheel_fl", CubeListBuilder.create()
            .texOffs(242, 107).addBox(1.35F, -0.66F, -0.66F, 0.48F, 1.32F, 1.32F, NSEDU)
            .texOffs(52, 130).addBox(1.5F, -1.1411F, 0.5183F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(52, 130).addBox(1.5F, 0.1871F, 0.9499F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(52, 130).addBox(1.5F, 1.008F, -0.18F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(52, 130).addBox(1.5F, 0.1871F, -1.3099F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(52, 130).addBox(1.5F, -1.1411F, -0.8783F, 0.26F, 0.36F, 0.36F, NSEDU), PartPose.offset(11.3F, 19.0F, -19.0F));
        wheel_fl.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(63, 55).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(0, 56).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, -1.5708F, -1.309F, 1.5708F));
        wheel_fl.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, -1.5708F, -0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, -1.5708F, -0.2618F, 1.5708F));
        wheel_fl.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NSDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, -1.5708F, 0.2618F, 1.5708F));
        wheel_fl.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, -1.5708F, 0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, -1.5708F, 1.309F, 1.5708F));
        wheel_fl.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, 1.5708F, 1.309F, -1.5708F));
        wheel_fl.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, 1.5708F, 0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, 1.5708F, 0.2618F, -1.5708F));
        wheel_fl.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, 1.5708F, -0.2618F, -1.5708F));
        wheel_fl.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, 1.5708F, -0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, 1.5708F, -1.309F, -1.5708F));
        wheel_fl.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(68, 65).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(1.55F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(111, 71).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(0.45F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(253, 122).addBox(-0.38F, -0.462F, -0.462F, 0.4F, 0.924F, 0.924F, NSEDU), PartPose.offsetAndRotation(1.83F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelFr(PartDefinition root) {
        PartDefinition wheel_fr = root.addOrReplaceChild("wheel_fr", CubeListBuilder.create(), PartPose.offset(-11.3F, 19.0F, -19.0F));
        wheel_fr.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(63, 55).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(0, 56).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, 1.5708F, 1.309F, 1.5708F));
        wheel_fr.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, 1.5708F, 0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, 1.5708F, 0.2618F, 1.5708F));
        wheel_fr.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NSDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, 1.5708F, -0.2618F, 1.5708F));
        wheel_fr.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, 1.5708F, -0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, 1.5708F, -1.309F, 1.5708F));
        wheel_fr.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, -1.5708F, -1.309F, -1.5708F));
        wheel_fr.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, -1.5708F, -0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, -1.5708F, -0.2618F, -1.5708F));
        wheel_fr.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, -1.5708F, 0.2618F, -1.5708F));
        wheel_fr.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, -1.5708F, 0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, -1.5708F, 1.309F, -1.5708F));
        wheel_fr.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(68, 65).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(-1.55F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(111, 71).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(-0.45F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(242, 107).addBox(1.35F, -0.66F, -0.66F, 0.48F, 1.32F, 1.32F, NSEDU)
            .texOffs(52, 130).addBox(1.5F, -1.1411F, 0.5183F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(52, 130).addBox(1.5F, 0.1871F, 0.9499F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(52, 130).addBox(1.5F, 1.008F, -0.18F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(52, 130).addBox(1.5F, 0.1871F, -1.3099F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(52, 130).addBox(1.5F, -1.1411F, -0.8783F, 0.26F, 0.36F, 0.36F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(253, 122).addBox(-0.38F, -0.462F, -0.462F, 0.4F, 0.924F, 0.924F, NSEDU), PartPose.offsetAndRotation(-1.83F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
    }

    private static void wheelRl(PartDefinition root) {
        PartDefinition wheel_rl = root.addOrReplaceChild("wheel_rl", CubeListBuilder.create()
            .texOffs(242, 107).addBox(1.35F, -0.66F, -0.66F, 0.48F, 1.32F, 1.32F, NSEDU)
            .texOffs(52, 130).addBox(1.5F, -1.1411F, 0.5183F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(52, 130).addBox(1.5F, 0.1871F, 0.9499F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(52, 130).addBox(1.5F, 1.008F, -0.18F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(52, 130).addBox(1.5F, 0.1871F, -1.3099F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(52, 130).addBox(1.5F, -1.1411F, -0.8783F, 0.26F, 0.36F, 0.36F, NSEDU), PartPose.offset(11.3F, 19.0F, 19.0F));
        wheel_rl.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(63, 55).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(0, 56).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, -1.5708F, -1.309F, 1.5708F));
        wheel_rl.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, -1.5708F, -0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, -1.5708F, -0.2618F, 1.5708F));
        wheel_rl.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NSDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, -1.5708F, 0.2618F, 1.5708F));
        wheel_rl.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, -1.5708F, 0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, -1.5708F, 1.309F, 1.5708F));
        wheel_rl.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, 1.5708F, 1.309F, -1.5708F));
        wheel_rl.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, 1.5708F, 0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, 1.5708F, 0.2618F, -1.5708F));
        wheel_rl.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, 1.5708F, -0.2618F, -1.5708F));
        wheel_rl.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, 1.5708F, -0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(1.195F, 0.0F, 0.0F, 1.5708F, -1.309F, -1.5708F));
        wheel_rl.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(68, 65).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(1.55F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(111, 71).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(0.45F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(253, 122).addBox(-0.38F, -0.462F, -0.462F, 0.4F, 0.924F, 0.924F, NSEDU), PartPose.offsetAndRotation(1.83F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelRr(PartDefinition root) {
        PartDefinition wheel_rr = root.addOrReplaceChild("wheel_rr", CubeListBuilder.create(), PartPose.offset(-11.3F, 19.0F, 19.0F));
        wheel_rr.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r394", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r395", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r396", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r397", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r398", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r399", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r400", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r401", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r402", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r403", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r404", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r405", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r406", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r407", CubeListBuilder.create()
            .texOffs(111, 89).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r408", CubeListBuilder.create()
            .texOffs(63, 55).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r409", CubeListBuilder.create()
            .texOffs(0, 56).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r410", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, 1.5708F, 1.309F, 1.5708F));
        wheel_rr.addOrReplaceChild("r411", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, 1.5708F, 0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r412", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, 1.5708F, 0.2618F, 1.5708F));
        wheel_rr.addOrReplaceChild("r413", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NSDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, 1.5708F, -0.2618F, 1.5708F));
        wheel_rr.addOrReplaceChild("r414", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, 1.5708F, -0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r415", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, 1.5708F, -1.309F, 1.5708F));
        wheel_rr.addOrReplaceChild("r416", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, -1.5708F, -1.309F, -1.5708F));
        wheel_rr.addOrReplaceChild("r417", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, -1.5708F, -0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r418", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, -1.5708F, -0.2618F, -1.5708F));
        wheel_rr.addOrReplaceChild("r419", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, -1.5708F, 0.2618F, -1.5708F));
        wheel_rr.addOrReplaceChild("r420", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, -1.5708F, 0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r421", CubeListBuilder.create()
            .texOffs(244, 122).addBox(-0.8976F, -3.35F, -0.725F, 1.7953F, 0.4F, 1.45F, NDU), PartPose.offsetAndRotation(-1.195F, 0.0F, 0.0F, -1.5708F, 1.309F, -1.5708F));
        wheel_rr.addOrReplaceChild("r422", CubeListBuilder.create()
            .texOffs(68, 65).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(-1.55F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r423", CubeListBuilder.create()
            .texOffs(111, 71).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(-0.45F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r424", CubeListBuilder.create()
            .texOffs(242, 107).addBox(1.35F, -0.66F, -0.66F, 0.48F, 1.32F, 1.32F, NSEDU)
            .texOffs(52, 130).addBox(1.5F, -1.1411F, 0.5183F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(52, 130).addBox(1.5F, 0.1871F, 0.9499F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(52, 130).addBox(1.5F, 1.008F, -0.18F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(52, 130).addBox(1.5F, 0.1871F, -1.3099F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(52, 130).addBox(1.5F, -1.1411F, -0.8783F, 0.26F, 0.36F, 0.36F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r425", CubeListBuilder.create()
            .texOffs(253, 122).addBox(-0.38F, -0.462F, -0.462F, 0.4F, 0.924F, 0.924F, NSEDU), PartPose.offsetAndRotation(-1.83F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create()
            .texOffs(78, 105).addBox(3.4F, -14.9F, -10.85F, 5.2F, 2.4F, 0.4F, SWE)
            .texOffs(98, 101).addBox(-2.3F, -14.5F, -11.2F, 4.6F, 2.9F, 0.5F, NSWED), PartPose.offset(0.0F, 24.0F, 0.0F));
        lights.addOrReplaceChild("r426", CubeListBuilder.create()
            .texOffs(197, 88).addBox(-3.6F, -2.1F, -0.2F, 7.2F, 4.2F, 0.4F, NSWED), PartPose.offsetAndRotation(0.0F, -15.1F, -10.4F, 0.1047F, 0.0F, 0.0F));
        PartDefinition lights_detail = lights.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(60, 126).addBox(-7.4F, -8.1F, -30.6F, 1.8F, 0.75F, 0.7F, NWEDU)
            .texOffs(66, 126).addBox(5.6F, -8.1F, -30.6F, 1.8F, 0.75F, 0.7F, NWEDU)
            .texOffs(72, 126).addBox(-9.4F, -8.1F, -30.55F, 1.85F, 0.75F, 0.65F, NWEDU)
            .texOffs(78, 126).addBox(7.55F, -8.1F, -30.55F, 1.85F, 0.75F, 0.65F, NWEDU)
            .texOffs(233, 128).addBox(-5.4F, -8.3F, -30.5F, 10.8F, 0.3F, 0.5F, NSDU)
            .texOffs(167, 116).addBox(0.0F, -12.2F, 29.4F, 10.2F, 0.8F, 0.95F, NSEDU)
            .texOffs(190, 116).addBox(-10.2F, -12.2F, 29.4F, 10.2F, 0.8F, 0.95F, NSWDU)
            .texOffs(213, 116).addBox(0.0F, -11.9F, 29.6F, 10.0F, 0.2F, 0.85F, SE)
            .texOffs(0, 118).addBox(-10.0F, -11.9F, 29.6F, 10.0F, 0.2F, 0.85F, S)
            .texOffs(84, 126).addBox(-9.8F, -11.2F, 29.8F, 2.4F, 0.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(90, 126).addBox(7.4F, -11.2F, 29.8F, 2.4F, 0.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(164, 126).addBox(-7.2F, -11.2F, 29.8F, 2.0F, 0.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(169, 126).addBox(5.2F, -11.2F, 29.8F, 2.0F, 0.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(237, 126).addBox(15.6F, -14.05F, -11.45F, 0.7F, 0.6F, 1.1F, NWEDU)
            .texOffs(241, 126).addBox(-16.3F, -14.05F, -11.45F, 0.7F, 0.6F, 1.1F, NWDU), PartPose.ZERO);
        lights_detail.addOrReplaceChild("r427", CubeListBuilder.create()
            .texOffs(246, 129).addBox(-1.3634F, -0.4543F, 0.0F, 2.7615F, 0.9355F, 0.0F, N), PartPose.offsetAndRotation(11.1934F, -8.0781F, -29.2038F, 0.0316F, -0.6928F, -0.3518F));
        lights_detail.addOrReplaceChild("r428", CubeListBuilder.create()
            .texOffs(0, 130).addBox(-1.3981F, -0.4543F, 0.0F, 2.7615F, 0.9355F, 0.0F, N), PartPose.offsetAndRotation(-11.1934F, -8.0781F, -29.2038F, 0.0316F, 0.6928F, 0.3518F));
        lights_detail.addOrReplaceChild("r429", CubeListBuilder.create()
            .texOffs(46, 130).addBox(-0.6551F, -0.4087F, 0.0F, 1.2779F, 0.8175F, 0.0F, N), PartPose.offsetAndRotation(12.2883F, -8.572F, -27.8411F, -1.3639F, 0.0001F, 1.4063F));
        lights_detail.addOrReplaceChild("r430", CubeListBuilder.create()
            .texOffs(49, 130).addBox(-0.6228F, -0.4087F, 0.0F, 1.2779F, 0.8175F, 0.0F, N), PartPose.offsetAndRotation(-12.2883F, -8.572F, -27.8411F, -1.3639F, -0.0001F, -1.4063F));
        lights_detail.addOrReplaceChild("r431", CubeListBuilder.create()
            .texOffs(144, 126).addBox(-1.0749F, -0.4808F, 0.0F, 2.1688F, 1.0275F, 0.0F, N), PartPose.offsetAndRotation(12.4315F, -9.2199F, -26.4879F, 1.1683F, -1.0661F, -1.4449F));
        lights_detail.addOrReplaceChild("r432", CubeListBuilder.create()
            .texOffs(154, 126).addBox(-1.0939F, -0.4808F, 0.0F, 2.1688F, 1.0275F, 0.0F, N), PartPose.offsetAndRotation(-12.4315F, -9.2199F, -26.4879F, 1.1683F, 1.0661F, 1.4449F));
        lights_detail.addOrReplaceChild("r433", CubeListBuilder.create()
            .texOffs(6, 130).addBox(-1.4209F, -0.4334F, 0.0F, 2.8409F, 0.9026F, 0.0F, N), PartPose.offsetAndRotation(12.335F, -11.8466F, 27.4258F, -3.048F, -1.4262F, 2.9655F));
        lights_detail.addOrReplaceChild("r434", CubeListBuilder.create()
            .texOffs(12, 130).addBox(-1.4199F, -0.4334F, 0.0F, 2.8409F, 0.9026F, 0.0F, N), PartPose.offsetAndRotation(-12.335F, -11.8466F, 27.4258F, -3.048F, 1.4262F, -2.9655F));
        lights_detail.addOrReplaceChild("r435", CubeListBuilder.create()
            .texOffs(32, 130).addBox(-0.8377F, -0.4082F, 0.0F, 1.6771F, 0.8304F, 0.0F, N), PartPose.offsetAndRotation(11.4702F, -11.818F, 29.4831F, 3.0963F, -0.7376F, 3.1184F));
        lights_detail.addOrReplaceChild("r436", CubeListBuilder.create()
            .texOffs(36, 130).addBox(-0.8393F, -0.4082F, 0.0F, 1.6771F, 0.8304F, 0.0F, N), PartPose.offsetAndRotation(-11.4702F, -11.818F, 29.4831F, 3.0963F, 0.7376F, -3.1184F));
    }

    private static void signalL(PartDefinition root) {
        PartDefinition signal_l = root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(28, 124).addBox(7.27F, -11.33F, 29.67F, 2.66F, 1.06F, 0.76F, CubeDeformation.NONE)
            .texOffs(207, 107).addBox(15.47F, -14.18F, -11.58F, 0.96F, 0.86F, 1.36F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        signal_l.addOrReplaceChild("r437", CubeListBuilder.create()
            .texOffs(149, 126).addBox(-1.0748F, -0.4808F, 0.0F, 2.1688F, 1.0275F, 0.0F, N), PartPose.offsetAndRotation(12.527F, -9.2424F, -26.5068F, 1.1683F, -1.0661F, -1.4449F));
    }

    private static void signalR(PartDefinition root) {
        PartDefinition signal_r = root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(21, 124).addBox(-9.93F, -11.33F, 29.67F, 2.66F, 1.06F, 0.76F, CubeDeformation.NONE)
            .texOffs(212, 107).addBox(-16.43F, -14.18F, -11.58F, 0.96F, 0.86F, 1.36F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        signal_r.addOrReplaceChild("r438", CubeListBuilder.create()
            .texOffs(159, 126).addBox(-1.0939F, -0.4808F, 0.0F, 2.1688F, 1.0275F, 0.0F, N), PartPose.offsetAndRotation(-12.527F, -9.2424F, -26.5068F, 1.1683F, 1.0661F, 1.4449F));
    }
}
