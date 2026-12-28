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
 * Electric Moped: the same model as {@code blockbench/electric_moped.bbmodel}. Both are written, with the texture
 * {@code textures/entity/car/electric_moped.png}, by {@code tools/models/build.py electric_moped}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link CarModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class ElectricMopedModel {
    private static final Set<Direction> D = EnumSet.of(Direction.DOWN);
    private static final Set<Direction> N = EnumSet.of(Direction.NORTH);
    private static final Set<Direction> NDU = EnumSet.of(Direction.NORTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NS = EnumSet.of(Direction.NORTH, Direction.SOUTH);
    private static final Set<Direction> NSD = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.DOWN);
    private static final Set<Direction> NSDU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NSEDU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NSU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.UP);
    private static final Set<Direction> NSWDU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NSWE = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> NSWEU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> NWEDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SE = EnumSet.of(Direction.SOUTH, Direction.EAST);
    private static final Set<Direction> SWEDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);

    private ElectricMopedModel() {
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        body(root);
        trim(root);
        lights(root);
        signalL(root);
        signalR(root);
        fork(root);
        fork2(root);
        wheelRl(root);
        return LayerDefinition.create(mesh, 128, 64);
    }

    private static void body(PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(110, 7).addBox(-4.0F, -9.6F, 1.8F, 8.0F, 4.0F, 0.0F, N)
            .texOffs(17, 21).addBox(-4.0F, -11.8F, 1.8F, 8.0F, 2.2F, 0.0F, N), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(16, 9).addBox(-6.3538F, -1.6129F, 0.0F, 13.2015F, 3.4252F, 0.06F, NS), PartPose.offsetAndRotation(1.6F, -11.2129F, -8.8184F, 0.1264F, -0.1883F, -1.5706F));
        body.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(76, 17).addBox(-5.849F, -1.3602F, 0.0F, 12.2074F, 2.7818F, 0.06F, NS), PartPose.offsetAndRotation(4.05F, -10.4541F, -7.6829F, 0.8849F, -0.1978F, -1.5461F));
        body.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(0, 13).addBox(-6.8477F, -1.6129F, 0.0F, 13.2015F, 3.4252F, 0.06F, NS), PartPose.offsetAndRotation(-1.6F, -11.2129F, -8.8184F, 0.1264F, 0.1883F, 1.5706F));
        body.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(101, 19).addBox(-6.3585F, -1.3602F, 0.0F, 12.2074F, 2.7818F, 0.06F, NS), PartPose.offsetAndRotation(-4.05F, -10.4541F, -7.6829F, 0.8849F, 0.1978F, 1.5461F));
        body.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(45, 8).addBox(-6.0F, -2.2001F, 0.0F, 12.0F, 4.4003F, 0.0F, N), PartPose.offsetAndRotation(-2.2F, -5.025F, -3.0F, 1.5822F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(69, 8).addBox(-6.0F, -2.2001F, 0.0F, 12.0F, 4.4003F, 0.0F, N), PartPose.offsetAndRotation(2.2F, -5.025F, -3.0F, 1.5594F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(33, 42).addBox(-2.4286F, -0.7887F, 0.0F, 4.7913F, 1.7678F, 0.0F, N), PartPose.offsetAndRotation(-3.45F, -5.7F, 3.9F, 1.9719F, 1.2708F, 1.0406F));
        body.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(0, 43).addBox(-2.3627F, -0.7887F, 0.0F, 4.7913F, 1.7678F, 0.0F, N), PartPose.offsetAndRotation(3.45F, -5.7F, 3.9F, 1.9719F, -1.2708F, -1.0406F));
        body.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(75, 13).addBox(-2.5892F, -2.1156F, 0.0F, 5.2938F, 3.8463F, 0.0F, N), PartPose.offsetAndRotation(-4.175F, -8.0F, 3.9F, 1.154F, 1.2647F, 1.1297F));
        body.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(86, 13).addBox(-2.7046F, -2.1156F, 0.0F, 5.2938F, 3.8463F, 0.0F, N), PartPose.offsetAndRotation(4.175F, -8.0F, 3.9F, 1.154F, -1.2647F, -1.1297F));
        body.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(118, 22).addBox(-2.1457F, -1.1802F, 0.0F, 4.3111F, 2.3319F, 0.0F, N), PartPose.offsetAndRotation(-3.775F, -10.85F, 3.9F, 0.3403F, 1.4594F, 0.7671F));
        body.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(22, 24).addBox(-2.1654F, -1.1802F, 0.0F, 4.3111F, 2.3319F, 0.0F, N), PartPose.offsetAndRotation(3.775F, -10.85F, 3.9F, 0.3403F, -1.4594F, -0.7671F));
        body.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(119, 15).addBox(-2.1784F, -1.7511F, 0.0F, 4.3521F, 3.4025F, 0.0F, N), PartPose.offsetAndRotation(-1.65F, -12.0F, 3.9F, -0.7382F, 1.5046F, 0.771F));
        body.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(20, 17).addBox(-2.1737F, -1.7511F, 0.0F, 4.3521F, 3.4025F, 0.0F, N), PartPose.offsetAndRotation(1.65F, -12.0F, 3.9F, -0.7382F, -1.5046F, -0.771F));
        body.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(113, 37).addBox(-2.7935F, -0.9931F, 0.0F, 5.6151F, 1.8096F, 0.0F, N), PartPose.offsetAndRotation(-3.525F, -7.05F, 8.5F, 2.5666F, 1.2197F, 1.6884F));
        body.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(17, 38).addBox(-2.8216F, -0.9931F, 0.0F, 5.6151F, 1.8096F, 0.0F, N), PartPose.offsetAndRotation(3.525F, -7.05F, 8.5F, 2.5666F, -1.2197F, -1.6884F));
        body.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(27, 13).addBox(-2.8973F, -1.7663F, 0.0F, 5.9412F, 3.0536F, 0.0F, N), PartPose.offsetAndRotation(-4.175F, -8.95F, 8.5F, 1.9323F, 1.2447F, 1.8963F));
        body.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(39, 13).addBox(-3.0439F, -1.7663F, 0.0F, 5.9412F, 3.0536F, 0.0F, N), PartPose.offsetAndRotation(4.175F, -8.95F, 8.5F, 1.9323F, -1.2447F, -1.8963F));
        body.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(0, 24).addBox(-2.6659F, -1.2367F, 0.0F, 5.3673F, 2.2529F, 0.0F, N), PartPose.offsetAndRotation(-3.7F, -11.2F, 8.5F, 1.864F, 1.4021F, 2.3671F));
        body.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(11, 24).addBox(-2.7014F, -1.2367F, 0.0F, 5.3673F, 2.2529F, 0.0F, N), PartPose.offsetAndRotation(3.7F, -11.2F, 8.5F, 1.864F, -1.4021F, -2.3671F));
        body.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(97, 13).addBox(-2.6414F, -1.5977F, 0.0F, 5.267F, 3.3944F, 0.0F, N), PartPose.offsetAndRotation(-1.6F, -12.2F, 8.5F, -1.1427F, -1.4806F, -0.489F));
        body.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(108, 15).addBox(-2.6255F, -1.5977F, 0.0F, 5.267F, 3.3944F, 0.0F, N), PartPose.offsetAndRotation(1.6F, -12.2F, 8.5F, -1.1427F, 1.4806F, 0.489F));
        body.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(47, 21).addBox(-3.0044F, -1.3329F, 0.0F, 6.1922F, 2.0946F, 0.0F, N), PartPose.offsetAndRotation(-3.15F, -10.1F, 13.7F, 2.3082F, 1.1614F, 2.2655F));
        body.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(60, 21).addBox(-3.1878F, -1.3329F, 0.0F, 6.1922F, 2.0946F, 0.0F, N), PartPose.offsetAndRotation(3.15F, -10.1F, 13.7F, 2.3082F, -1.1614F, -2.2655F));
        body.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(0, 39).addBox(-2.9154F, -1.0582F, 0.0F, 5.9026F, 1.7893F, 0.0F, N), PartPose.offsetAndRotation(-2.775F, -11.55F, 13.7F, 2.2685F, 1.2779F, 2.7704F));
        body.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(53, 39).addBox(-2.9872F, -1.0582F, 0.0F, 5.9026F, 1.7893F, 0.0F, N), PartPose.offsetAndRotation(2.775F, -11.55F, 13.7F, 2.2685F, -1.2779F, -2.7704F));
        body.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(106, 22).addBox(-3.0261F, -1.1757F, 0.0F, 5.9224F, 2.9351F, 0.0F, N), PartPose.offsetAndRotation(-1.2F, -12.3F, 13.7F, -1.6135F, -1.3527F, -0.0415F));
        body.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(73, 23).addBox(-2.8964F, -1.1757F, 0.0F, 5.9224F, 2.9351F, 0.0F, N), PartPose.offsetAndRotation(1.2F, -12.3F, 13.7F, -1.6135F, 1.3527F, 0.0415F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(68, 47).addBox(-4.4F, -4.2F, -9.0F, 8.8F, 0.6F, 0.0F, N)
            .texOffs(86, 47).addBox(-4.4F, -5.0F, -9.0F, 8.8F, 0.8F, 0.0F, N)
            .texOffs(52, 48).addBox(-3.8F, -5.6F, 1.8F, 7.6F, 0.8F, 0.0F, N)
            .texOffs(68, 48).addBox(-3.2F, -12.0F, 1.8F, 6.4F, 0.2F, 0.0F, N), PartPose.ZERO);
        body_detail.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(36, 30).addBox(-6.0F, -0.5831F, 0.0F, 12.0F, 1.1662F, 0.0F, N), PartPose.offsetAndRotation(-3.9F, -3.9F, -3.0F, 1.0304F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(89, 31).addBox(-6.0F, -0.5831F, 0.0F, 12.0F, 1.1662F, 0.0F, N), PartPose.offsetAndRotation(3.9F, -3.9F, -3.0F, 1.0304F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(20, 47).addBox(-6.0F, -0.4F, 0.0F, 12.0F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(-4.4F, -4.6F, -3.0F, 0.0F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(44, 47).addBox(-6.0F, -0.4F, 0.0F, 12.0F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(4.4F, -4.6F, -3.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(104, 47).addBox(-4.4F, -0.3F, 0.0F, 8.8F, 0.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -3.9F, 3.0F, -3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(0, 48).addBox(-4.4F, -0.4F, 0.0F, 8.8F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -4.6F, 3.0F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(29, 38).addBox(-2.9572F, -0.5835F, 0.0F, 5.912F, 1.4862F, 0.0F, N), PartPose.offsetAndRotation(-2.725F, -8.9F, 13.7F, 3.0856F, 1.1654F, 2.265F));
        body_detail.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(41, 38).addBox(-2.9548F, -0.5835F, 0.0F, 5.912F, 1.4862F, 0.0F, N), PartPose.offsetAndRotation(2.725F, -8.9F, 13.7F, 3.0856F, -1.1654F, -2.265F));
        body_detail.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(103, 48).addBox(-2.4F, -0.3F, 0.0F, 4.8F, 0.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -9.9F, 16.4F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(113, 48).addBox(-2.4F, -0.5F, 0.0F, 4.8F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -10.7F, 16.4F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(0, 49).addBox(-2.4F, -0.5F, 0.0F, 4.8F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -11.7F, 16.4F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(39, 49).addBox(-1.8F, -0.1333F, 0.0F, 3.6F, 0.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -12.2667F, 16.4F, 3.1416F, 0.0F, 3.1416F));
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(0, 17).addBox(-1.6F, -10.2F, 14.6F, 3.2F, 2.2F, 1.8F, NSWEU)
            .texOffs(117, 0).addBox(-2.4F, -9.5F, 16.2F, 4.8F, 3.8F, 0.3F, CubeDeformation.NONE)
            .texOffs(29, 17).addBox(-2.0F, -9.1F, 16.3F, 4.0F, 3.0F, 0.4F, SWEDU)
            .texOffs(45, 0).addBox(-2.4F, -20.2F, -10.8F, 4.8F, 3.4F, 3.8F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(36, 0).addBox(-1.6F, -12.6F, -10.6F, 3.2F, 7.6F, 1.0F, CubeDeformation.NONE)
            .texOffs(16, 0).addBox(-3.4F, -13.0F, -9.4F, 6.8F, 6.0F, 2.8F, CubeDeformation.NONE)
            .texOffs(95, 28).addBox(-0.8F, -15.4F, -10.5F, 1.6F, 1.6F, 0.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 1.4869F, -1.005F, -0.1745F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(93, 0).addBox(-5.9F, -3.4F, 0.0F, 11.8F, 6.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -3.6F, -2.9F, 1.5708F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-3.6F, -2.4F, -5.4F, 7.2F, 10.4F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(51, 13).addBox(-2.8371F, -1.9127F, 0.0F, 5.5752F, 3.3348F, 0.0F, N), PartPose.offsetAndRotation(4.3875F, -8.35F, 5.5F, 1.4077F, -1.37F, -1.3851F));
        trim.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(53, 45).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(2.3F, -5.8F, 10.1F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(53, 45).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(2.3F, -6.2F, 10.1F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(53, 45).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(2.3F, -6.7F, 9.74F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(53, 45).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(2.3F, -7.1F, 9.74F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(53, 45).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(2.3F, -7.6F, 9.38F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(53, 45).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(2.3F, -8.0F, 9.38F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(53, 45).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(2.3F, -8.5F, 9.02F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(53, 45).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(2.3F, -8.9F, 9.02F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(63, 13).addBox(-2.7381F, -1.9127F, 0.0F, 5.5752F, 3.3348F, 0.0F, N), PartPose.offsetAndRotation(-4.3875F, -8.35F, 5.5F, 1.4077F, 1.37F, 1.3851F));
        trim.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(53, 45).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-2.3F, -5.8F, 10.1F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(53, 45).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-2.3F, -6.2F, 10.1F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(53, 45).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-2.3F, -6.7F, 9.74F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(53, 45).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-2.3F, -7.1F, 9.74F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(53, 45).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-2.3F, -7.6F, 9.38F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(53, 45).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-2.3F, -8.0F, 9.38F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(53, 45).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-2.3F, -8.5F, 9.02F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(53, 45).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-2.3F, -8.9F, 9.02F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(85, 23).addBox(-1.9674F, -1.5153F, 0.0F, 3.8112F, 2.5991F, 0.0F, N), PartPose.offsetAndRotation(-1.125F, -13.125F, 3.0F, -1.387F, 1.2941F, 0.1547F));
        trim.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(49, 24).addBox(-1.8438F, -1.5153F, 0.0F, 3.8112F, 2.5991F, 0.0F, N), PartPose.offsetAndRotation(1.125F, -13.125F, 3.0F, -1.387F, -1.2941F, -0.1547F));
        trim.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(31, 24).addBox(-2.0488F, -1.3509F, 0.0F, 4.0804F, 2.7054F, 0.0F, N), PartPose.offsetAndRotation(-1.35F, -13.55F, 6.6F, 0.0415F, 1.3975F, 1.5759F));
        trim.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(40, 24).addBox(-2.0488F, -1.3545F, 0.0F, 4.0804F, 2.7054F, 0.0F, N), PartPose.offsetAndRotation(1.35F, -13.55F, 6.6F, -0.0415F, 1.3975F, 1.5657F));
        trim.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(76, 20).addBox(-4.2F, -1.2009F, 0.0F, 8.3782F, 2.6999F, 0.0F, N), PartPose.offsetAndRotation(-1.2F, -13.95F, 12.7F, -1.4478F, -1.4964F, -0.2058F));
        trim.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(0, 21).addBox(-4.1782F, -1.2009F, 0.0F, 8.3782F, 2.6999F, 0.0F, N), PartPose.offsetAndRotation(1.2F, -13.95F, 12.7F, -1.4478F, 1.4964F, 0.2058F));
        trim.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(110, 11).addBox(1.2F, -6.4F, -1.0F, 4.2F, 2.0F, 2.0F, NSWEU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(48, 27).addBox(3.0F, -10.35F, 15.0F, 1.5F, 1.1F, 1.2F, CubeDeformation.NONE)
            .texOffs(124, 48).addBox(-3.2F, -10.0F, 15.4F, 1.4F, 0.4F, 0.4F, NSDU)
            .texOffs(54, 27).addBox(-4.5F, -10.35F, 15.0F, 1.5F, 1.1F, 1.2F, CubeDeformation.NONE)
            .texOffs(113, 31).addBox(-3.2F, -14.1F, 17.1F, 6.4F, 0.6F, 0.6F, CubeDeformation.NONE)
            .texOffs(10, 49).addBox(-2.3F, -12.4F, 1.4F, 4.6F, 0.6F, 0.0F, N)
            .texOffs(20, 49).addBox(-2.3F, -13.0F, 1.4F, 4.6F, 0.6F, 0.0F, N)
            .texOffs(79, 49).addBox(-1.8F, -13.1F, 1.4F, 3.6F, 0.1F, 0.0F, N)
            .texOffs(60, 27).addBox(3.2F, -18.75F, -10.0F, 1.5F, 1.1F, 1.2F, CubeDeformation.NONE)
            .texOffs(105, 50).addBox(-3.4F, -18.4F, -9.6F, 1.2F, 0.4F, 0.4F, NSDU)
            .texOffs(66, 27).addBox(-4.7F, -18.75F, -10.0F, 1.5F, 1.1F, 1.2F, CubeDeformation.NONE), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(36, 32).addBox(-4.6787F, -0.6098F, 0.0F, 9.4106F, 1.2387F, 0.06F, NS), PartPose.offsetAndRotation(4.8F, -9.8229F, -6.1187F, 1.7295F, -0.2173F, -1.5474F));
        trim_detail.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(55, 32).addBox(-4.7319F, -0.6098F, 0.0F, 9.4106F, 1.2387F, 0.06F, NS), PartPose.offsetAndRotation(-4.8F, -9.8229F, -6.1187F, 1.7295F, 0.2173F, 1.5474F));
        trim_detail.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(122, 39).addBox(-1.044F, -0.3F, -0.3F, 2.0881F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(3.1F, -13.0F, 11.2F, 2.1489F, 0.873F, 2.0344F));
        trim_detail.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(112, 33).addBox(-2.7037F, -0.3F, -0.3F, 5.4074F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(3.3F, -13.7F, 14.7F, 0.7847F, 1.5185F, 0.7854F));
        trim_detail.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(95, 35).addBox(-3.6401F, -0.5F, -0.5F, 7.2801F, 1.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(1.9F, -5.0F, 8.1F, -1.5708F, 1.2925F, -1.5708F));
        trim_detail.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(112, 35).addBox(-2.6926F, -0.35F, -0.35F, 5.3852F, 0.7F, 0.7F, NSEDU), PartPose.offsetAndRotation(2.3F, -7.1F, 9.6F, -1.5708F, -0.3805F, 1.5708F));
        trim_detail.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(2.3F, -6.0F, 10.1F, -1.5708F, 0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(2.3F, -6.0F, 10.1F, -1.5708F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(2.3F, -6.0F, 10.1F, 1.5708F, 0.5236F, 3.1416F));
        trim_detail.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(2.3F, -6.0F, 10.1F, 1.5708F, -0.5236F, -3.1416F));
        trim_detail.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(2.3F, -6.0F, 10.1F, -1.5708F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(2.3F, -6.0F, 10.1F, -1.5708F, -0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(2.3F, -6.9F, 9.74F, -1.5708F, 0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(2.3F, -6.9F, 9.74F, -1.5708F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(2.3F, -6.9F, 9.74F, 1.5708F, 0.5236F, 3.1416F));
        trim_detail.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(2.3F, -6.9F, 9.74F, 1.5708F, -0.5236F, -3.1416F));
        trim_detail.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(2.3F, -6.9F, 9.74F, -1.5708F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(2.3F, -6.9F, 9.74F, -1.5708F, -0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(2.3F, -7.8F, 9.38F, -1.5708F, 0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(2.3F, -7.8F, 9.38F, 1.5708F, 0.5236F, 3.1416F));
        trim_detail.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(2.3F, -7.8F, 9.38F, 1.5708F, -0.5236F, -3.1416F));
        trim_detail.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(2.3F, -7.8F, 9.38F, -1.5708F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(2.3F, -7.8F, 9.38F, -1.5708F, -0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(2.3F, -8.7F, 9.02F, -1.5708F, 0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(2.3F, -8.7F, 9.02F, 1.5708F, 0.5236F, 3.1416F));
        trim_detail.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(2.3F, -8.7F, 9.02F, 1.5708F, -0.5236F, -3.1416F));
        trim_detail.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(2.3F, -8.7F, 9.02F, -1.5708F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(2.3F, -8.7F, 9.02F, -1.5708F, -0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(122, 41).addBox(-1.1225F, -0.3F, -0.3F, 2.245F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(3.7F, -5.7F, 6.8F, 3.1254F, 0.1791F, 3.0509F));
        trim_detail.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(124, 47).addBox(-0.7F, -0.2F, -0.2F, 1.4F, 0.4F, 0.4F, NSEDU), PartPose.offsetAndRotation(2.5F, -9.8F, 15.6F, -3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(109, 43).addBox(-1.044F, -0.3F, -0.3F, 2.0881F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-3.1F, -13.0F, 11.2F, 0.9927F, 0.873F, 1.1071F));
        trim_detail.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(87, 37).addBox(-2.7037F, -0.3F, -0.3F, 5.4074F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-3.3F, -13.7F, 14.7F, 2.3569F, 1.5185F, 2.3562F));
        trim_detail.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(19, 36).addBox(-3.6401F, -0.5F, -0.5F, 7.2801F, 1.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-1.9F, -5.0F, 8.1F, -1.5708F, 1.2925F, -1.5708F));
        trim_detail.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(100, 37).addBox(-2.6926F, -0.35F, -0.35F, 5.3852F, 0.7F, 0.7F, NSEDU), PartPose.offsetAndRotation(-2.3F, -7.1F, 9.6F, -1.5708F, -0.3805F, 1.5708F));
        trim_detail.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(-2.3F, -6.0F, 10.1F, -1.5708F, 0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(-2.3F, -6.0F, 10.1F, -1.5708F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(-2.3F, -6.0F, 10.1F, 1.5708F, 0.5236F, 3.1416F));
        trim_detail.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(-2.3F, -6.0F, 10.1F, 1.5708F, -0.5236F, -3.1416F));
        trim_detail.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(-2.3F, -6.0F, 10.1F, -1.5708F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(-2.3F, -6.0F, 10.1F, -1.5708F, -0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(-2.3F, -6.9F, 9.74F, -1.5708F, 0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(-2.3F, -6.9F, 9.74F, -1.5708F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(-2.3F, -6.9F, 9.74F, 1.5708F, 0.5236F, 3.1416F));
        trim_detail.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(-2.3F, -6.9F, 9.74F, 1.5708F, -0.5236F, -3.1416F));
        trim_detail.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(-2.3F, -6.9F, 9.74F, -1.5708F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(-2.3F, -6.9F, 9.74F, -1.5708F, -0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(-2.3F, -7.8F, 9.38F, -1.5708F, 0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(-2.3F, -7.8F, 9.38F, -1.5708F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(-2.3F, -7.8F, 9.38F, 1.5708F, 0.5236F, 3.1416F));
        trim_detail.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(-2.3F, -7.8F, 9.38F, 1.5708F, -0.5236F, -3.1416F));
        trim_detail.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(-2.3F, -7.8F, 9.38F, -1.5708F, -0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(-2.3F, -8.7F, 9.02F, -1.5708F, 0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(-2.3F, -8.7F, 9.02F, -1.5708F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(-2.3F, -8.7F, 9.02F, 1.5708F, 0.5236F, 3.1416F));
        trim_detail.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(-2.3F, -8.7F, 9.02F, 1.5708F, -0.5236F, -3.1416F));
        trim_detail.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(50, 45).addBox(-0.4041F, -0.7F, -0.2F, 0.8083F, 0.7F, 0.4F, D), PartPose.offsetAndRotation(-2.3F, -8.7F, 9.02F, -1.5708F, -0.5236F, 0.0F));
        trim_detail.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(115, 43).addBox(-1.1225F, -0.3F, -0.3F, 2.245F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-3.7F, -5.7F, 6.8F, 0.0162F, 0.1791F, 0.0907F));
        trim_detail.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(47, 49).addBox(-1.7739F, -0.4141F, 0.0F, 3.5655F, 0.8964F, 0.0F, N), PartPose.offsetAndRotation(-2.575F, -12.125F, 3.0F, 2.373F, -1.2396F, -3.0473F));
        trim_detail.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(55, 49).addBox(-1.7916F, -0.4141F, 0.0F, 3.5655F, 0.8964F, 0.0F, N), PartPose.offsetAndRotation(2.575F, -12.125F, 3.0F, 2.373F, 1.2396F, 3.0473F));
        trim_detail.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(63, 49).addBox(-1.7804F, -0.534F, 0.0F, 3.5302F, 0.9674F, 0.0F, N), PartPose.offsetAndRotation(-2.55F, -12.775F, 3.0F, -0.6499F, 1.2475F, 0.0697F));
        trim_detail.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(71, 49).addBox(-1.7498F, -0.534F, 0.0F, 3.5302F, 0.9674F, 0.0F, N), PartPose.offsetAndRotation(2.55F, -12.775F, 3.0F, -0.6499F, -1.2475F, -0.0697F));
        trim_detail.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(43, 43).addBox(-2.0496F, -0.4984F, 0.0F, 4.0901F, 1.0764F, 0.0F, N), PartPose.offsetAndRotation(-3.1F, -12.3F, 6.6F, 2.0853F, 1.4793F, 1.44F));
        trim_detail.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(52, 43).addBox(-2.0405F, -0.4984F, 0.0F, 4.0901F, 1.0764F, 0.0F, N), PartPose.offsetAndRotation(3.1F, -12.3F, 6.6F, 2.0853F, -1.4793F, -1.44F));
        trim_detail.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(61, 43).addBox(-2.0815F, -0.5282F, 0.0F, 4.1491F, 1.1306F, 0.0F, N), PartPose.offsetAndRotation(-3.05F, -13.1F, 6.6F, 0.9355F, 1.4321F, 1.659F));
        trim_detail.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(70, 43).addBox(-2.0677F, -0.5282F, 0.0F, 4.1491F, 1.1306F, 0.0F, N), PartPose.offsetAndRotation(3.05F, -13.1F, 6.6F, 0.9355F, -1.4321F, -1.659F));
        trim_detail.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(36, 36).addBox(-4.1245F, -0.5272F, 0.0F, 8.253F, 1.0804F, 0.0F, N), PartPose.offsetAndRotation(-2.775F, -12.55F, 12.7F, -2.8558F, 1.4872F, 2.8798F));
        trim_detail.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(0, 37).addBox(-4.1285F, -0.5272F, 0.0F, 8.253F, 1.0804F, 0.0F, N), PartPose.offsetAndRotation(2.775F, -12.55F, 12.7F, -2.8558F, -1.4872F, -2.8798F));
        trim_detail.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(53, 37).addBox(-4.1486F, -0.6036F, 0.0F, 8.3027F, 1.1372F, 0.0F, N), PartPose.offsetAndRotation(-2.725F, -13.425F, 12.7F, 2.2019F, 1.4829F, 2.8529F));
        trim_detail.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(70, 37).addBox(-4.1541F, -0.6036F, 0.0F, 8.3027F, 1.1372F, 0.0F, N), PartPose.offsetAndRotation(2.725F, -13.425F, 12.7F, 2.2019F, -1.4829F, -2.8529F));
        trim_detail.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(81, 48).addBox(-2.7F, -0.45F, 0.0F, 5.4F, 0.9F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -12.65F, 16.8F, 3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(92, 48).addBox(-2.7F, -0.4F, 0.0F, 5.4F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -13.5F, 16.8F, 3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(30, 49).addBox(-2.1F, -0.1333F, 0.0F, 4.2F, 0.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -13.9667F, 16.8F, 3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(66, 17).addBox(-0.6319F, -1.4F, -4.8F, 1.2639F, 2.8F, 0.3F, NSWDU), PartPose.offsetAndRotation(0.0F, -4.0F, 11.0F, 0.0F, -1.5272F, -1.5708F));
        trim_detail.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(66, 17).addBox(-0.6319F, -1.4F, -4.8F, 1.2639F, 2.8F, 0.3F, NSDU), PartPose.offsetAndRotation(0.0F, -4.0F, 11.0F, -3.1416F, -1.3526F, 1.5708F));
        trim_detail.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(66, 17).addBox(-0.6319F, -1.4F, -4.8F, 1.2639F, 2.8F, 0.3F, NSDU), PartPose.offsetAndRotation(0.0F, -4.0F, 11.0F, -3.1416F, -1.0908F, 1.5708F));
        trim_detail.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(66, 17).addBox(-0.6319F, -1.4F, -4.8F, 1.2639F, 2.8F, 0.3F, NSWDU), PartPose.offsetAndRotation(0.0F, -4.0F, 11.0F, -3.1416F, -0.829F, 1.5708F));
        trim_detail.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(66, 17).addBox(-0.6319F, -1.4F, -4.8F, 1.2639F, 2.8F, 0.3F, NSWDU), PartPose.offsetAndRotation(0.0F, -4.0F, 11.0F, -3.1416F, -0.5672F, 1.5708F));
        trim_detail.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(66, 17).addBox(-0.6319F, -1.4F, -4.8F, 1.2639F, 2.8F, 0.3F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -4.0F, 11.0F, -3.1416F, -0.3054F, 1.5708F));
        trim_detail.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(79, 43).addBox(-1.7493F, -0.3F, -0.3F, 3.4986F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(2.5F, -2.6F, 0.9F, -2.5403F, 0.5404F, -2.2143F));
        trim_detail.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(124, 49).addBox(-0.6F, -0.2F, -0.2F, 1.2F, 0.4F, 0.4F, NSDU), PartPose.offsetAndRotation(2.8F, -18.2F, -9.4F, -3.1416F, 0.0F, 3.1416F));
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create()
            .texOffs(10, 17).addBox(-2.0F, -19.8F, -11.2F, 4.0F, 2.6F, 0.7F, NWEDU), PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition lights_detail = lights.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(65, 39).addBox(-2.2F, -11.2F, 16.2F, 4.4F, 1.0F, 0.7F, CubeDeformation.NONE), PartPose.ZERO);
        lights_detail.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(18, 48).addBox(-4.011F, -0.1951F, 0.0F, 8.022F, 0.3902F, 0.0F, N), PartPose.offsetAndRotation(3.475F, -12.0022F, -8.4F, 0.6888F, -0.1994F, -1.5389F));
        lights_detail.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(35, 48).addBox(-4.011F, -0.1951F, 0.0F, 8.022F, 0.3902F, 0.0F, N), PartPose.offsetAndRotation(-3.475F, -12.0022F, -8.4F, 0.6888F, 0.1994F, 1.5389F));
        lights_detail.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(34, 44).addBox(-0.7F, -12.4F, -6.7F, 1.4F, 0.8F, 0.3F, SWEDU), PartPose.offsetAndRotation(0.0F, 1.4869F, -1.005F, -0.1745F, 0.0F, 0.0F));
        lights_detail.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(109, 50).addBox(-0.3994F, -1.75F, -0.2F, 0.7989F, 0.4F, 0.4F, NDU), PartPose.offsetAndRotation(0.0F, -14.6799F, -8.6132F, -0.1702F, 0.0387F, 0.2211F));
        lights_detail.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(109, 50).addBox(-0.3994F, -1.75F, -0.2F, 0.7989F, 0.4F, 0.4F, NSDU), PartPose.offsetAndRotation(0.0F, -14.6799F, -8.6132F, -0.137F, 0.1085F, 0.6657F));
        lights_detail.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(109, 50).addBox(-0.3994F, -1.75F, -0.2F, 0.7989F, 0.4F, 0.4F, NSDU), PartPose.offsetAndRotation(0.0F, -14.6799F, -8.6132F, -0.0764F, 0.1571F, 1.116F));
        lights_detail.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(109, 50).addBox(-0.3994F, -1.75F, -0.2F, 0.7989F, 0.4F, 0.4F, NSDU), PartPose.offsetAndRotation(0.0F, -14.6799F, -8.6132F, 0.0F, 0.1745F, 1.5708F));
        lights_detail.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(109, 50).addBox(-0.3994F, -1.75F, -0.2F, 0.7989F, 0.4F, 0.4F, NSDU), PartPose.offsetAndRotation(0.0F, -14.6799F, -8.6132F, 0.0764F, 0.1571F, 2.0256F));
        lights_detail.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(109, 50).addBox(-0.3994F, -1.75F, -0.2F, 0.7989F, 0.4F, 0.4F, NDU), PartPose.offsetAndRotation(0.0F, -14.6799F, -8.6132F, 0.137F, 0.1085F, 2.4758F));
        lights_detail.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(109, 50).addBox(-0.3994F, -1.75F, -0.2F, 0.7989F, 0.4F, 0.4F, NDU), PartPose.offsetAndRotation(0.0F, -14.6799F, -8.6132F, 0.1702F, 0.0387F, 2.9205F));
        lights_detail.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(109, 50).addBox(-0.3994F, -1.75F, -0.2F, 0.7989F, 0.4F, 0.4F, NDU), PartPose.offsetAndRotation(0.0F, -14.6799F, -8.6132F, 0.1702F, -0.0387F, -2.9205F));
        lights_detail.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(109, 50).addBox(-0.3994F, -1.75F, -0.2F, 0.7989F, 0.4F, 0.4F, NDU), PartPose.offsetAndRotation(0.0F, -14.6799F, -8.6132F, 0.137F, -0.1085F, -2.4758F));
        lights_detail.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(109, 50).addBox(-0.3994F, -1.75F, -0.2F, 0.7989F, 0.4F, 0.4F, NSDU), PartPose.offsetAndRotation(0.0F, -14.6799F, -8.6132F, 0.0764F, -0.1571F, -2.0256F));
        lights_detail.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(109, 50).addBox(-0.3994F, -1.75F, -0.2F, 0.7989F, 0.4F, 0.4F, NSDU), PartPose.offsetAndRotation(0.0F, -14.6799F, -8.6132F, 0.0F, -0.1745F, -1.5708F));
        lights_detail.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(109, 50).addBox(-0.3994F, -1.75F, -0.2F, 0.7989F, 0.4F, 0.4F, NSDU), PartPose.offsetAndRotation(0.0F, -14.6799F, -8.6132F, -0.0764F, -0.1571F, -1.116F));
        lights_detail.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(109, 50).addBox(-0.3994F, -1.75F, -0.2F, 0.7989F, 0.4F, 0.4F, NSDU), PartPose.offsetAndRotation(0.0F, -14.6799F, -8.6132F, -0.137F, -0.1085F, -0.6657F));
        lights_detail.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(109, 50).addBox(-0.3994F, -1.75F, -0.2F, 0.7989F, 0.4F, 0.4F, NDU), PartPose.offsetAndRotation(0.0F, -14.6799F, -8.6132F, -0.1702F, -0.0387F, -0.2211F));
        lights_detail.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(112, 50).addBox(-0.6514F, -0.3509F, 0.0F, 1.3029F, 0.7018F, 0.0F, N), PartPose.offsetAndRotation(4.5F, -8.35F, 3.95F, 1.4995F, 0.0F, -1.5324F));
        lights_detail.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(115, 50).addBox(-0.6514F, -0.3509F, 0.0F, 1.3029F, 0.7018F, 0.0F, N), PartPose.offsetAndRotation(4.5F, -8.35F, 5.0F, 1.4995F, 0.0F, -1.5324F));
        lights_detail.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(118, 50).addBox(-0.6514F, -0.3509F, 0.0F, 1.3029F, 0.7018F, 0.0F, N), PartPose.offsetAndRotation(4.5F, -8.35F, 6.05F, 1.4995F, 0.0F, -1.5324F));
        lights_detail.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(121, 50).addBox(-0.6514F, -0.3509F, 0.0F, 1.3029F, 0.7018F, 0.0F, N), PartPose.offsetAndRotation(4.5F, -8.35F, 7.1F, 1.4995F, 0.0F, -1.5324F));
        lights_detail.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(124, 50).addBox(-0.6514F, -0.3509F, 0.0F, 1.3029F, 0.7018F, 0.0F, N), PartPose.offsetAndRotation(-4.5F, -8.35F, 3.95F, 1.4995F, 0.0F, 1.5324F));
        lights_detail.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(0, 51).addBox(-0.6514F, -0.3509F, 0.0F, 1.3029F, 0.7018F, 0.0F, N), PartPose.offsetAndRotation(-4.5F, -8.35F, 5.0F, 1.4995F, 0.0F, 1.5324F));
        lights_detail.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(3, 51).addBox(-0.6514F, -0.3509F, 0.0F, 1.3029F, 0.7018F, 0.0F, N), PartPose.offsetAndRotation(-4.5F, -8.35F, 6.05F, 1.4995F, 0.0F, 1.5324F));
        lights_detail.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(6, 51).addBox(-0.6514F, -0.3509F, 0.0F, 1.3029F, 0.7018F, 0.0F, N), PartPose.offsetAndRotation(-4.5F, -8.35F, 7.1F, 1.4995F, 0.0F, 1.5324F));
    }

    private static void signalL(PartDefinition root) {
        root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(100, 28).addBox(2.97F, -10.38F, 15.47F, 1.56F, 1.16F, 0.88F, CubeDeformation.NONE)
            .texOffs(120, 28).addBox(3.17F, -18.78F, -10.15F, 1.56F, 1.16F, 0.88F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void signalR(PartDefinition root) {
        root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(105, 28).addBox(-4.53F, -10.38F, 15.47F, 1.56F, 1.16F, 0.88F, CubeDeformation.NONE)
            .texOffs(72, 29).addBox(-4.73F, -18.78F, -10.15F, 1.56F, 1.16F, 0.88F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void fork(PartDefinition root) {
        PartDefinition fork = root.addOrReplaceChild("fork", CubeListBuilder.create()
            .texOffs(93, 22).addBox(-2.2F, -17.2597F, 4.7371F, 4.4F, 0.5F, 2.0F, SWEDU), PartPose.offset(0.0F, 20.0F, -11.0F));
        fork.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(38, 44).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(1.9F, 0.5706F, -0.1854F, 1.2566F, 0.0F, 0.0F));
        fork.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(0, 45).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(1.9F, -3.8042F, 1.2361F, -1.885F, 0.0F, 0.0F));
        fork.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(56, 45).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(1.9F, -3.4238F, 1.1125F, 1.2566F, 0.0F, 0.0F));
        fork.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(57, 24).addBox(4.4F, -25.4F, -11.1F, 2.8F, 1.6F, 0.7F, CubeDeformation.NONE)
            .texOffs(65, 24).addBox(-7.2F, -25.4F, -11.1F, 2.8F, 1.6F, 0.7F, CubeDeformation.NONE)
            .texOffs(33, 21).addBox(-2.6F, -11.4F, -11.8F, 5.2F, 1.2F, 1.6F, CubeDeformation.NONE)
            .texOffs(93, 7).addBox(-2.8F, -21.8F, -12.4F, 5.6F, 2.6F, 2.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 7.2034F, 9.2256F, -0.3142F, 0.0F, 0.0F));
        fork.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(4, 45).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-1.9F, 0.5706F, -0.1854F, 1.2566F, 0.0F, 0.0F));
        fork.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(42, 45).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-1.9F, -3.8042F, 1.2361F, -1.885F, 0.0F, 0.0F));
        fork.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(62, 45).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-1.9F, -3.4238F, 1.1125F, 1.2566F, 0.0F, 0.0F));
        fork.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(74, 45).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(5.0F, -16.0135F, 5.7288F, -1.5708F, 1.2566F, -1.5708F));
        fork.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(77, 45).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(7.2F, -16.0135F, 5.7288F, -1.5708F, -1.2566F, 1.5708F));
        fork.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(98, 45).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(7.2F, -16.0135F, 5.7288F, -1.5708F, 1.2566F, -1.5708F));
        fork.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(101, 45).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(7.6F, -16.0135F, 5.7288F, -1.5708F, -1.2566F, 1.5708F));
        fork.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(104, 45).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-5.0F, -16.0135F, 5.7288F, -1.5708F, -1.2566F, 1.5708F));
        fork.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(107, 45).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-7.2F, -16.0135F, 5.7288F, -1.5708F, 1.2566F, -1.5708F));
        fork.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(8, 46).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-7.2F, -16.0135F, 5.7288F, -1.5708F, -1.2566F, 1.5708F));
        fork.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(11, 46).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-7.6F, -16.0135F, 5.7288F, -1.5708F, 1.2566F, -1.5708F));
        PartDefinition fork_detail = fork.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(22, 42).addBox(-1.9F, -17.3597F, 5.0371F, 3.8F, 0.2F, 1.4F, D), PartPose.ZERO);
        fork_detail.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(76, 39).addBox(-2.3F, -0.75F, -0.3106F, 4.6F, 0.75F, 0.6213F, D), PartPose.offsetAndRotation(1.9F, -1.6168F, 0.5253F, -1.1781F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(87, 39).addBox(-2.3F, -0.75F, -0.3106F, 4.6F, 0.75F, 0.6213F, D), PartPose.offsetAndRotation(1.9F, -1.6168F, 0.5253F, -0.3927F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(98, 39).addBox(-2.3F, -0.75F, -0.3106F, 4.6F, 0.75F, 0.6213F, D), PartPose.offsetAndRotation(1.9F, -1.6168F, 0.5253F, 0.3927F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(109, 39).addBox(-2.3F, -0.75F, -0.3106F, 4.6F, 0.75F, 0.6213F, D), PartPose.offsetAndRotation(1.9F, -1.6168F, 0.5253F, 1.1781F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(12, 40).addBox(-2.3F, -0.75F, -0.3106F, 4.6F, 0.75F, 0.6213F, D), PartPose.offsetAndRotation(1.9F, -1.6168F, 0.5253F, 1.9635F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(23, 40).addBox(-2.3F, -0.75F, -0.3106F, 4.6F, 0.75F, 0.6213F, D), PartPose.offsetAndRotation(1.9F, -1.6168F, 0.5253F, 2.7489F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(34, 40).addBox(-2.3F, -0.75F, -0.3106F, 4.6F, 0.75F, 0.6213F, D), PartPose.offsetAndRotation(1.9F, -1.6168F, 0.5253F, -2.7489F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(0, 41).addBox(-2.3F, -0.75F, -0.3106F, 4.6F, 0.75F, 0.6213F, D), PartPose.offsetAndRotation(1.9F, -1.6168F, 0.5253F, -1.9635F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(103, 49).addBox(-1.4F, -0.5F, -0.2071F, 2.8F, 0.5F, 0.4142F, D), PartPose.offsetAndRotation(1.9F, -4.7553F, 1.5451F, -1.1781F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(110, 49).addBox(-1.4F, -0.5F, -0.2071F, 2.8F, 0.5F, 0.4142F, D), PartPose.offsetAndRotation(1.9F, -4.7553F, 1.5451F, -0.3927F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(117, 49).addBox(-1.4F, -0.5F, -0.2071F, 2.8F, 0.5F, 0.4142F, D), PartPose.offsetAndRotation(1.9F, -4.7553F, 1.5451F, 0.3927F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(0, 50).addBox(-1.4F, -0.5F, -0.2071F, 2.8F, 0.5F, 0.4142F, D), PartPose.offsetAndRotation(1.9F, -4.7553F, 1.5451F, 1.1781F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(7, 50).addBox(-1.4F, -0.5F, -0.2071F, 2.8F, 0.5F, 0.4142F, D), PartPose.offsetAndRotation(1.9F, -4.7553F, 1.5451F, 1.9635F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(14, 50).addBox(-1.4F, -0.5F, -0.2071F, 2.8F, 0.5F, 0.4142F, D), PartPose.offsetAndRotation(1.9F, -4.7553F, 1.5451F, 2.7489F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(21, 50).addBox(-1.4F, -0.5F, -0.2071F, 2.8F, 0.5F, 0.4142F, D), PartPose.offsetAndRotation(1.9F, -4.7553F, 1.5451F, -2.7489F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(28, 50).addBox(-1.4F, -0.5F, -0.2071F, 2.8F, 0.5F, 0.4142F, D), PartPose.offsetAndRotation(1.9F, -4.7553F, 1.5451F, -1.9635F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(88, 43).addBox(-1.2329F, -0.45F, -0.45F, 2.4658F, 0.9F, 0.9F, NSDU), PartPose.offsetAndRotation(3.6F, -15.9159F, 5.3817F, -2.852F, 0.2059F, 3.035F));
        fork_detail.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(87, 49).addBox(-1.6583F, -0.2F, -0.2F, 3.3166F, 0.4F, 0.4F, NSDU), PartPose.offsetAndRotation(4.7F, -17.5018F, 6.0021F, -1.4316F, 0.3436F, 2.0357F));
        fork_detail.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(121, 43).addBox(4.6F, -25.2F, -10.45F, 2.4F, 1.2F, 0.15F, SE)
            .texOffs(10, 44).addBox(-7.0F, -25.2F, -10.45F, 2.4F, 1.2F, 0.15F, SE)
            .texOffs(110, 28).addBox(3.8F, -21.6F, -11.2F, 1.2F, 1.2F, 1.3F, CubeDeformation.NONE)
            .texOffs(115, 28).addBox(-5.0F, -21.6F, -11.2F, 1.2F, 1.2F, 1.3F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 7.2034F, 9.2256F, -0.3142F, 0.0F, 0.0F));
        fork_detail.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(45, 41).addBox(-2.3F, -0.75F, -0.3106F, 4.6F, 0.75F, 0.6213F, D), PartPose.offsetAndRotation(-1.9F, -1.6168F, 0.5253F, -1.1781F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(56, 41).addBox(-2.3F, -0.75F, -0.3106F, 4.6F, 0.75F, 0.6213F, D), PartPose.offsetAndRotation(-1.9F, -1.6168F, 0.5253F, -0.3927F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(67, 41).addBox(-2.3F, -0.75F, -0.3106F, 4.6F, 0.75F, 0.6213F, D), PartPose.offsetAndRotation(-1.9F, -1.6168F, 0.5253F, 0.3927F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(78, 41).addBox(-2.3F, -0.75F, -0.3106F, 4.6F, 0.75F, 0.6213F, D), PartPose.offsetAndRotation(-1.9F, -1.6168F, 0.5253F, 1.1781F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(89, 41).addBox(-2.3F, -0.75F, -0.3106F, 4.6F, 0.75F, 0.6213F, D), PartPose.offsetAndRotation(-1.9F, -1.6168F, 0.5253F, 1.9635F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(100, 41).addBox(-2.3F, -0.75F, -0.3106F, 4.6F, 0.75F, 0.6213F, D), PartPose.offsetAndRotation(-1.9F, -1.6168F, 0.5253F, 2.7489F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(111, 41).addBox(-2.3F, -0.75F, -0.3106F, 4.6F, 0.75F, 0.6213F, D), PartPose.offsetAndRotation(-1.9F, -1.6168F, 0.5253F, -2.7489F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(11, 42).addBox(-2.3F, -0.75F, -0.3106F, 4.6F, 0.75F, 0.6213F, D), PartPose.offsetAndRotation(-1.9F, -1.6168F, 0.5253F, -1.9635F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(35, 50).addBox(-1.4F, -0.5F, -0.2071F, 2.8F, 0.5F, 0.4142F, D), PartPose.offsetAndRotation(-1.9F, -4.7553F, 1.5451F, -1.1781F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(42, 50).addBox(-1.4F, -0.5F, -0.2071F, 2.8F, 0.5F, 0.4142F, D), PartPose.offsetAndRotation(-1.9F, -4.7553F, 1.5451F, -0.3927F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(49, 50).addBox(-1.4F, -0.5F, -0.2071F, 2.8F, 0.5F, 0.4142F, D), PartPose.offsetAndRotation(-1.9F, -4.7553F, 1.5451F, 0.3927F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(56, 50).addBox(-1.4F, -0.5F, -0.2071F, 2.8F, 0.5F, 0.4142F, D), PartPose.offsetAndRotation(-1.9F, -4.7553F, 1.5451F, 1.1781F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(63, 50).addBox(-1.4F, -0.5F, -0.2071F, 2.8F, 0.5F, 0.4142F, D), PartPose.offsetAndRotation(-1.9F, -4.7553F, 1.5451F, 1.9635F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(70, 50).addBox(-1.4F, -0.5F, -0.2071F, 2.8F, 0.5F, 0.4142F, D), PartPose.offsetAndRotation(-1.9F, -4.7553F, 1.5451F, 2.7489F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(77, 50).addBox(-1.4F, -0.5F, -0.2071F, 2.8F, 0.5F, 0.4142F, D), PartPose.offsetAndRotation(-1.9F, -4.7553F, 1.5451F, -2.7489F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(84, 50).addBox(-1.4F, -0.5F, -0.2071F, 2.8F, 0.5F, 0.4142F, D), PartPose.offsetAndRotation(-1.9F, -4.7553F, 1.5451F, -1.9635F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(95, 43).addBox(-1.2329F, -0.45F, -0.45F, 2.4658F, 0.9F, 0.9F, NSDU), PartPose.offsetAndRotation(-3.6F, -15.9159F, 5.3817F, -0.2896F, 0.2059F, 0.1066F));
        fork_detail.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(95, 49).addBox(-1.6583F, -0.2F, -0.2F, 3.3166F, 0.4F, 0.4F, NSDU), PartPose.offsetAndRotation(-4.7F, -17.5018F, 6.0021F, -1.71F, 0.3436F, 1.1059F));
        fork_detail.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(0, 33).addBox(-4.3F, -0.7F, -0.29F, 8.6F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(0.0F, -10.7469F, 3.4919F, -1.1781F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(74, 33).addBox(-4.3F, -0.7F, -0.29F, 8.6F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(0.0F, -10.7469F, 3.4919F, -0.3927F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(93, 33).addBox(-4.3F, -0.7F, -0.29F, 8.6F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(0.0F, -10.7469F, 3.4919F, 0.3927F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(19, 34).addBox(-4.3F, -0.7F, -0.29F, 8.6F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(0.0F, -10.7469F, 3.4919F, 1.1781F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(38, 34).addBox(-4.3F, -0.7F, -0.29F, 8.6F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(0.0F, -10.7469F, 3.4919F, 1.9635F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(0, 35).addBox(-4.3F, -0.7F, -0.29F, 8.6F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(0.0F, -10.7469F, 3.4919F, 2.7489F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(57, 35).addBox(-4.3F, -0.7F, -0.29F, 8.6F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(0.0F, -10.7469F, 3.4919F, -2.7489F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(76, 35).addBox(-4.3F, -0.7F, -0.29F, 8.6F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(0.0F, -10.7469F, 3.4919F, -1.9635F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(125, 25).addBox(-0.3753F, -1.1F, -0.65F, 0.7506F, 2.2F, 0.65F, N), PartPose.offsetAndRotation(6.1F, -16.0135F, 5.7288F, -3.1416F, -0.733F, 1.5708F));
        fork_detail.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(125, 28).addBox(-0.3753F, -1.1F, -0.65F, 0.7506F, 2.2F, 0.65F, N), PartPose.offsetAndRotation(6.1F, -16.0135F, 5.7288F, -3.1416F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(0, 30).addBox(-0.3753F, -1.1F, -0.65F, 0.7506F, 2.2F, 0.65F, N), PartPose.offsetAndRotation(6.1F, -16.0135F, 5.7288F, -3.1416F, 1.3614F, 1.5708F));
        fork_detail.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(3, 30).addBox(-0.3753F, -1.1F, -0.65F, 0.7506F, 2.2F, 0.65F, N), PartPose.offsetAndRotation(6.1F, -16.0135F, 5.7288F, 0.0F, 0.733F, -1.5708F));
        fork_detail.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(6, 30).addBox(-0.3753F, -1.1F, -0.65F, 0.7506F, 2.2F, 0.65F, N), PartPose.offsetAndRotation(6.1F, -16.0135F, 5.7288F, 0.0F, -0.3142F, -1.5708F));
        fork_detail.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(9, 30).addBox(-0.3753F, -1.1F, -0.65F, 0.7506F, 2.2F, 0.65F, N), PartPose.offsetAndRotation(6.1F, -16.0135F, 5.7288F, 0.0F, -1.3614F, -1.5708F));
        fork_detail.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(80, 45).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(7.4F, -16.0135F, 5.7288F, -1.5708F, -0.733F, 1.5708F));
        fork_detail.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(83, 45).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(7.4F, -16.0135F, 5.7288F, -1.5708F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(86, 45).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(7.4F, -16.0135F, 5.7288F, -1.5708F, 1.3614F, 1.5708F));
        fork_detail.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(89, 45).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(7.4F, -16.0135F, 5.7288F, 1.5708F, 0.733F, -1.5708F));
        fork_detail.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(92, 45).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(7.4F, -16.0135F, 5.7288F, 1.5708F, -0.3142F, -1.5708F));
        fork_detail.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(95, 45).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(7.4F, -16.0135F, 5.7288F, 1.5708F, -1.3614F, -1.5708F));
        fork_detail.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(91, 50).addBox(-1.444F, -0.2F, -0.2F, 2.8879F, 0.4F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(5.6F, -16.2262F, 4.5887F, -2.8264F, -0.2436F, 3.0983F));
        fork_detail.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(12, 30).addBox(-0.3753F, -1.1F, -0.65F, 0.7506F, 2.2F, 0.65F, N), PartPose.offsetAndRotation(-6.1F, -16.0135F, 5.7288F, -3.1416F, -0.733F, 1.5708F));
        fork_detail.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(15, 30).addBox(-0.3753F, -1.1F, -0.65F, 0.7506F, 2.2F, 0.65F, N), PartPose.offsetAndRotation(-6.1F, -16.0135F, 5.7288F, -3.1416F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(18, 30).addBox(-0.3753F, -1.1F, -0.65F, 0.7506F, 2.2F, 0.65F, N), PartPose.offsetAndRotation(-6.1F, -16.0135F, 5.7288F, -3.1416F, 1.3614F, 1.5708F));
        fork_detail.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(21, 30).addBox(-0.3753F, -1.1F, -0.65F, 0.7506F, 2.2F, 0.65F, N), PartPose.offsetAndRotation(-6.1F, -16.0135F, 5.7288F, 0.0F, 0.733F, -1.5708F));
        fork_detail.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(24, 30).addBox(-0.3753F, -1.1F, -0.65F, 0.7506F, 2.2F, 0.65F, N), PartPose.offsetAndRotation(-6.1F, -16.0135F, 5.7288F, 0.0F, -0.3142F, -1.5708F));
        fork_detail.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(27, 30).addBox(-0.3753F, -1.1F, -0.65F, 0.7506F, 2.2F, 0.65F, N), PartPose.offsetAndRotation(-6.1F, -16.0135F, 5.7288F, 0.0F, -1.3614F, -1.5708F));
        fork_detail.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(110, 45).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(-7.4F, -16.0135F, 5.7288F, -1.5708F, -0.733F, 1.5708F));
        fork_detail.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(113, 45).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(-7.4F, -16.0135F, 5.7288F, -1.5708F, 0.3142F, 1.5708F));
        fork_detail.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(116, 45).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(-7.4F, -16.0135F, 5.7288F, -1.5708F, 1.3614F, 1.5708F));
        fork_detail.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(119, 45).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(-7.4F, -16.0135F, 5.7288F, 1.5708F, 0.733F, -1.5708F));
        fork_detail.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(122, 45).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(-7.4F, -16.0135F, 5.7288F, 1.5708F, -0.3142F, -1.5708F));
        fork_detail.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(125, 45).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(-7.4F, -16.0135F, 5.7288F, 1.5708F, -1.3614F, -1.5708F));
        fork_detail.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(98, 50).addBox(-1.444F, -0.2F, -0.2F, 2.8879F, 0.4F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(-5.6F, -16.2262F, 4.5887F, -0.3152F, -0.2436F, 0.0433F));
        fork_detail.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(70, 17).addBox(-0.6924F, -1.6F, -4.85F, 1.3848F, 3.2F, 0.35F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4909F, -1.5708F));
        fork_detail.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(70, 17).addBox(-0.6924F, -1.6F, -4.85F, 1.3848F, 3.2F, 0.35F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7745F, -1.5708F));
        fork_detail.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(70, 17).addBox(-0.6924F, -1.6F, -4.85F, 1.3848F, 3.2F, 0.35F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0581F, -1.5708F));
        fork_detail.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(70, 17).addBox(-0.6924F, -1.6F, -4.85F, 1.3848F, 3.2F, 0.35F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3417F, -1.5708F));
        fork_detail.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(70, 17).addBox(-0.6924F, -1.6F, -4.85F, 1.3848F, 3.2F, 0.35F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.5163F, 1.5708F));
        fork_detail.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(70, 17).addBox(-0.6924F, -1.6F, -4.85F, 1.3848F, 3.2F, 0.35F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.2326F, 1.5708F));
        fork_detail.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(70, 17).addBox(-0.6924F, -1.6F, -4.85F, 1.3848F, 3.2F, 0.35F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.949F, 1.5708F));
        fork_detail.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(70, 17).addBox(-0.6924F, -1.6F, -4.85F, 1.3848F, 3.2F, 0.35F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.6654F, 1.5708F));
        PartDefinition wheel_fl = fork.addOrReplaceChild("wheel_fl", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(14, 46).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(0.9F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(14, 46).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-0.9F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(63, 0).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(1.02F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(54, 17).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(0.86F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(46, 45).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(0.8F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(63, 0).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(-1.02F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(54, 17).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(-0.86F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(46, 45).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-0.8F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        PartDefinition wheel_fl_detail = wheel_fl.addOrReplaceChild("detail", CubeListBuilder.create(), PartPose.ZERO);
        wheel_fl_detail.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(77, 29).addBox(-0.732F, -1.0F, -3.68F, 1.464F, 2.0F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(77, 29).addBox(-0.732F, -1.0F, -3.68F, 1.464F, 2.0F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(77, 29).addBox(-0.732F, -1.0F, -3.68F, 1.464F, 2.0F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(77, 29).addBox(-0.732F, -1.0F, -3.68F, 1.464F, 2.0F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(77, 29).addBox(-0.732F, -1.0F, -3.68F, 1.464F, 2.0F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(77, 29).addBox(-0.732F, -1.0F, -3.68F, 1.464F, 2.0F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(77, 29).addBox(-0.732F, -1.0F, -3.68F, 1.464F, 2.0F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(77, 29).addBox(-0.732F, -1.0F, -3.68F, 1.464F, 2.0F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(77, 29).addBox(-0.732F, -1.0F, -3.68F, 1.464F, 2.0F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(77, 29).addBox(-0.732F, -1.0F, -3.68F, 1.464F, 2.0F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(77, 29).addBox(-0.732F, -1.0F, -3.68F, 1.464F, 2.0F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(77, 29).addBox(-0.732F, -1.0F, -3.68F, 1.464F, 2.0F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(77, 29).addBox(-0.732F, -1.0F, -3.68F, 1.464F, 2.0F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(77, 29).addBox(-0.732F, -1.0F, -3.68F, 1.464F, 2.0F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(77, 29).addBox(-0.732F, -1.0F, -3.68F, 1.464F, 2.0F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(77, 29).addBox(-0.732F, -1.0F, -3.68F, 1.464F, 2.0F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(16, 44).addBox(-0.7956F, -4.0F, -0.58F, 1.5913F, 0.5F, 1.16F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -1.3744F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(16, 44).addBox(-0.7956F, -4.0F, -0.58F, 1.5913F, 0.5F, 1.16F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -0.9817F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(16, 44).addBox(-0.7956F, -4.0F, -0.58F, 1.5913F, 0.5F, 1.16F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -0.589F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(16, 44).addBox(-0.7956F, -4.0F, -0.58F, 1.5913F, 0.5F, 1.16F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -0.1963F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(16, 44).addBox(-0.7956F, -4.0F, -0.58F, 1.5913F, 0.5F, 1.16F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.1963F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(16, 44).addBox(-0.7956F, -4.0F, -0.58F, 1.5913F, 0.5F, 1.16F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.589F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(16, 44).addBox(-0.7956F, -4.0F, -0.58F, 1.5913F, 0.5F, 1.16F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.9817F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(16, 44).addBox(-0.7956F, -4.0F, -0.58F, 1.5913F, 0.5F, 1.16F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 1.3744F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(16, 44).addBox(-0.7956F, -4.0F, -0.58F, 1.5913F, 0.5F, 1.16F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 1.3744F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(16, 44).addBox(-0.7956F, -4.0F, -0.58F, 1.5913F, 0.5F, 1.16F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.9817F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(16, 44).addBox(-0.7956F, -4.0F, -0.58F, 1.5913F, 0.5F, 1.16F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.589F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(16, 44).addBox(-0.7956F, -4.0F, -0.58F, 1.5913F, 0.5F, 1.16F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.1963F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(16, 44).addBox(-0.7956F, -4.0F, -0.58F, 1.5913F, 0.5F, 1.16F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -0.1963F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(16, 44).addBox(-0.7956F, -4.0F, -0.58F, 1.5913F, 0.5F, 1.16F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -0.589F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(16, 44).addBox(-0.7956F, -4.0F, -0.58F, 1.5913F, 0.5F, 1.16F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -0.9817F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(16, 44).addBox(-0.7956F, -4.0F, -0.58F, 1.5913F, 0.5F, 1.16F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -1.3744F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(22, 44).addBox(-0.6436F, -2.82F, -0.62F, 1.2873F, 0.65F, 1.24F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -1.3464F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(22, 44).addBox(-0.6436F, -2.82F, -0.62F, 1.2873F, 0.65F, 1.24F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -0.8976F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(22, 44).addBox(-0.6436F, -2.82F, -0.62F, 1.2873F, 0.65F, 1.24F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -0.4488F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(22, 44).addBox(-0.6436F, -2.82F, -0.62F, 1.2873F, 0.65F, 1.24F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(22, 44).addBox(-0.6436F, -2.82F, -0.62F, 1.2873F, 0.65F, 1.24F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.4488F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(22, 44).addBox(-0.6436F, -2.82F, -0.62F, 1.2873F, 0.65F, 1.24F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.8976F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(22, 44).addBox(-0.6436F, -2.82F, -0.62F, 1.2873F, 0.65F, 1.24F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 1.3464F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(22, 44).addBox(-0.6436F, -2.82F, -0.62F, 1.2873F, 0.65F, 1.24F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 1.3464F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(22, 44).addBox(-0.6436F, -2.82F, -0.62F, 1.2873F, 0.65F, 1.24F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.8976F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(22, 44).addBox(-0.6436F, -2.82F, -0.62F, 1.2873F, 0.65F, 1.24F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.4488F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(22, 44).addBox(-0.6436F, -2.82F, -0.62F, 1.2873F, 0.65F, 1.24F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(22, 44).addBox(-0.6436F, -2.82F, -0.62F, 1.2873F, 0.65F, 1.24F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -0.4488F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(22, 44).addBox(-0.6436F, -2.82F, -0.62F, 1.2873F, 0.65F, 1.24F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -0.8976F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(22, 44).addBox(-0.6436F, -2.82F, -0.62F, 1.2873F, 0.65F, 1.24F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -1.3464F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(82, 29).addBox(-0.2704F, -0.6528F, -0.9F, 0.5408F, 0.6528F, 1.8F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -1.1781F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(82, 29).addBox(-0.2704F, -0.6528F, -0.9F, 0.5408F, 0.6528F, 1.8F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -0.3927F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(82, 29).addBox(-0.2704F, -0.6528F, -0.9F, 0.5408F, 0.6528F, 1.8F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.3927F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(82, 29).addBox(-0.2704F, -0.6528F, -0.9F, 0.5408F, 0.6528F, 1.8F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 1.1781F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(82, 29).addBox(-0.2704F, -0.6528F, -0.9F, 0.5408F, 0.6528F, 1.8F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 1.1781F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(82, 29).addBox(-0.2704F, -0.6528F, -0.9F, 0.5408F, 0.6528F, 1.8F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.3927F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(82, 29).addBox(-0.2704F, -0.6528F, -0.9F, 0.5408F, 0.6528F, 1.8F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -0.3927F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(82, 29).addBox(-0.2704F, -0.6528F, -0.9F, 0.5408F, 0.6528F, 1.8F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -1.1781F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(87, 29).addBox(-0.157F, -1.35F, -0.272F, 0.3141F, 2.7F, 0.272F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.0472F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(87, 29).addBox(-0.157F, -1.35F, -0.272F, 0.3141F, 2.7F, 0.272F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(87, 29).addBox(-0.157F, -1.35F, -0.272F, 0.3141F, 2.7F, 0.272F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.0472F, 1.5708F));
    }

    private static void fork2(PartDefinition root) {
        PartDefinition wheel_fl_detail = root.getChild("fork").getChild("wheel_fl").getChild("detail");
        wheel_fl_detail.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(87, 29).addBox(-0.157F, -1.35F, -0.272F, 0.3141F, 2.7F, 0.272F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0472F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(87, 29).addBox(-0.157F, -1.35F, -0.272F, 0.3141F, 2.7F, 0.272F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(87, 29).addBox(-0.157F, -1.35F, -0.272F, 0.3141F, 2.7F, 0.272F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0472F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(9, 51).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(-1.35F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(30, 30).addBox(-0.34F, -2.148F, -0.204F, 0.68F, 1.9848F, 0.408F, NSWE), PartPose.offsetAndRotation(0.0F, -0.272F, 0.0F, 0.2269F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(30, 30).addBox(-0.34F, -2.148F, -0.204F, 0.68F, 1.9848F, 0.408F, NSWE), PartPose.offsetAndRotation(0.0F, -0.272F, 0.0F, -0.2269F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(30, 30).addBox(-0.34F, -2.148F, -0.204F, 0.68F, 1.9848F, 0.408F, NSWE), PartPose.offsetAndRotation(0.0F, -0.0841F, 0.2587F, -1.0297F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(30, 30).addBox(-0.34F, -2.148F, -0.204F, 0.68F, 1.9848F, 0.408F, NSWE), PartPose.offsetAndRotation(0.0F, -0.0841F, 0.2587F, -1.4835F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(30, 30).addBox(-0.34F, -2.148F, -0.204F, 0.68F, 1.9848F, 0.408F, NSWE), PartPose.offsetAndRotation(0.0F, 0.2201F, 0.1599F, -2.2864F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(30, 30).addBox(-0.34F, -2.148F, -0.204F, 0.68F, 1.9848F, 0.408F, NSWE), PartPose.offsetAndRotation(0.0F, 0.2201F, 0.1599F, -2.7402F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(30, 30).addBox(-0.34F, -2.148F, -0.204F, 0.68F, 1.9848F, 0.408F, NSWE), PartPose.offsetAndRotation(0.0F, 0.2201F, -0.1599F, 2.7402F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(30, 30).addBox(-0.34F, -2.148F, -0.204F, 0.68F, 1.9848F, 0.408F, NSWE), PartPose.offsetAndRotation(0.0F, 0.2201F, -0.1599F, 2.2864F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(30, 30).addBox(-0.34F, -2.148F, -0.204F, 0.68F, 1.9848F, 0.408F, NSWE), PartPose.offsetAndRotation(0.0F, -0.0841F, -0.2587F, 1.4835F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(30, 30).addBox(-0.34F, -2.148F, -0.204F, 0.68F, 1.9848F, 0.408F, NSWE), PartPose.offsetAndRotation(0.0F, -0.0841F, -0.2587F, 1.0297F, 0.0F, 0.0F));
    }

    private static void wheelRl(PartDefinition root) {
        PartDefinition wheel_rl = root.addOrReplaceChild("wheel_rl", CubeListBuilder.create(), PartPose.offset(0.0F, 20.0F, 11.0F));
        wheel_rl.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(61, 17).addBox(-0.732F, -1.2F, -3.68F, 1.464F, 2.4F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(61, 17).addBox(-0.732F, -1.2F, -3.68F, 1.464F, 2.4F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(61, 17).addBox(-0.732F, -1.2F, -3.68F, 1.464F, 2.4F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(61, 17).addBox(-0.732F, -1.2F, -3.68F, 1.464F, 2.4F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(61, 17).addBox(-0.732F, -1.2F, -3.68F, 1.464F, 2.4F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(61, 17).addBox(-0.732F, -1.2F, -3.68F, 1.464F, 2.4F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(61, 17).addBox(-0.732F, -1.2F, -3.68F, 1.464F, 2.4F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(61, 17).addBox(-0.732F, -1.2F, -3.68F, 1.464F, 2.4F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(61, 17).addBox(-0.732F, -1.2F, -3.68F, 1.464F, 2.4F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(61, 17).addBox(-0.732F, -1.2F, -3.68F, 1.464F, 2.4F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(61, 17).addBox(-0.732F, -1.2F, -3.68F, 1.464F, 2.4F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(61, 17).addBox(-0.732F, -1.2F, -3.68F, 1.464F, 2.4F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(61, 17).addBox(-0.732F, -1.2F, -3.68F, 1.464F, 2.4F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(61, 17).addBox(-0.732F, -1.2F, -3.68F, 1.464F, 2.4F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(61, 17).addBox(-0.732F, -1.2F, -3.68F, 1.464F, 2.4F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(61, 17).addBox(-0.732F, -1.2F, -3.68F, 1.464F, 2.4F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(102, 43).addBox(-0.7956F, -4.0F, -0.696F, 1.5913F, 0.5F, 1.392F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(102, 43).addBox(-0.7956F, -4.0F, -0.696F, 1.5913F, 0.5F, 1.392F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(102, 43).addBox(-0.7956F, -4.0F, -0.696F, 1.5913F, 0.5F, 1.392F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(102, 43).addBox(-0.7956F, -4.0F, -0.696F, 1.5913F, 0.5F, 1.392F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(102, 43).addBox(-0.7956F, -4.0F, -0.696F, 1.5913F, 0.5F, 1.392F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(102, 43).addBox(-0.7956F, -4.0F, -0.696F, 1.5913F, 0.5F, 1.392F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(102, 43).addBox(-0.7956F, -4.0F, -0.696F, 1.5913F, 0.5F, 1.392F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(102, 43).addBox(-0.7956F, -4.0F, -0.696F, 1.5913F, 0.5F, 1.392F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(102, 43).addBox(-0.7956F, -4.0F, -0.696F, 1.5913F, 0.5F, 1.392F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(102, 43).addBox(-0.7956F, -4.0F, -0.696F, 1.5913F, 0.5F, 1.392F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(102, 43).addBox(-0.7956F, -4.0F, -0.696F, 1.5913F, 0.5F, 1.392F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(102, 43).addBox(-0.7956F, -4.0F, -0.696F, 1.5913F, 0.5F, 1.392F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(102, 43).addBox(-0.7956F, -4.0F, -0.696F, 1.5913F, 0.5F, 1.392F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(102, 43).addBox(-0.7956F, -4.0F, -0.696F, 1.5913F, 0.5F, 1.392F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(102, 43).addBox(-0.7956F, -4.0F, -0.696F, 1.5913F, 0.5F, 1.392F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(102, 43).addBox(-0.7956F, -4.0F, -0.696F, 1.5913F, 0.5F, 1.392F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(89, 28).addBox(-0.6436F, -2.82F, -0.744F, 1.2873F, 0.65F, 1.488F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -1.3464F, 1.5708F));
        wheel_rl.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(89, 28).addBox(-0.6436F, -2.82F, -0.744F, 1.2873F, 0.65F, 1.488F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -0.8976F, 1.5708F));
        wheel_rl.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(89, 28).addBox(-0.6436F, -2.82F, -0.744F, 1.2873F, 0.65F, 1.488F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -0.4488F, 1.5708F));
        wheel_rl.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(89, 28).addBox(-0.6436F, -2.82F, -0.744F, 1.2873F, 0.65F, 1.488F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 1.5708F));
        wheel_rl.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(89, 28).addBox(-0.6436F, -2.82F, -0.744F, 1.2873F, 0.65F, 1.488F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.4488F, 1.5708F));
        wheel_rl.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(89, 28).addBox(-0.6436F, -2.82F, -0.744F, 1.2873F, 0.65F, 1.488F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.8976F, 1.5708F));
        wheel_rl.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(89, 28).addBox(-0.6436F, -2.82F, -0.744F, 1.2873F, 0.65F, 1.488F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 1.3464F, 1.5708F));
        wheel_rl.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(89, 28).addBox(-0.6436F, -2.82F, -0.744F, 1.2873F, 0.65F, 1.488F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 1.3464F, -1.5708F));
        wheel_rl.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(89, 28).addBox(-0.6436F, -2.82F, -0.744F, 1.2873F, 0.65F, 1.488F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.8976F, -1.5708F));
        wheel_rl.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(89, 28).addBox(-0.6436F, -2.82F, -0.744F, 1.2873F, 0.65F, 1.488F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.4488F, -1.5708F));
        wheel_rl.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(89, 28).addBox(-0.6436F, -2.82F, -0.744F, 1.2873F, 0.65F, 1.488F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, -1.5708F));
        wheel_rl.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(89, 28).addBox(-0.6436F, -2.82F, -0.744F, 1.2873F, 0.65F, 1.488F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -0.4488F, -1.5708F));
        wheel_rl.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(89, 28).addBox(-0.6436F, -2.82F, -0.744F, 1.2873F, 0.65F, 1.488F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -0.8976F, -1.5708F));
        wheel_rl.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(89, 28).addBox(-0.6436F, -2.82F, -0.744F, 1.2873F, 0.65F, 1.488F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -1.3464F, -1.5708F));
        wheel_rl.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(28, 44).addBox(-1.08F, -0.6528F, -0.2704F, 2.16F, 0.6528F, 0.5408F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.7489F, 0.0F, 3.1416F));
        wheel_rl.addOrReplaceChild("r394", CubeListBuilder.create()
            .texOffs(28, 44).addBox(-1.08F, -0.6528F, -0.2704F, 2.16F, 0.6528F, 0.5408F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.1781F, 0.0F, 3.1416F));
        wheel_rl.addOrReplaceChild("r395", CubeListBuilder.create()
            .texOffs(28, 44).addBox(-1.08F, -0.6528F, -0.2704F, 2.16F, 0.6528F, 0.5408F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3927F, 0.0F, 3.1416F));
        wheel_rl.addOrReplaceChild("r396", CubeListBuilder.create()
            .texOffs(28, 44).addBox(-1.08F, -0.6528F, -0.2704F, 2.16F, 0.6528F, 0.5408F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3927F, 0.0F, -3.1416F));
        wheel_rl.addOrReplaceChild("r397", CubeListBuilder.create()
            .texOffs(28, 44).addBox(-1.08F, -0.6528F, -0.2704F, 2.16F, 0.6528F, 0.5408F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.1781F, 0.0F, -3.1416F));
        wheel_rl.addOrReplaceChild("r398", CubeListBuilder.create()
            .texOffs(28, 44).addBox(-1.08F, -0.6528F, -0.2704F, 2.16F, 0.6528F, 0.5408F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.9635F, 0.0F, -3.1416F));
        wheel_rl.addOrReplaceChild("r399", CubeListBuilder.create()
            .texOffs(28, 44).addBox(-1.08F, -0.6528F, -0.2704F, 2.16F, 0.6528F, 0.5408F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.7489F, 0.0F, -3.1416F));
        wheel_rl.addOrReplaceChild("r400", CubeListBuilder.create()
            .texOffs(74, 17).addBox(-0.157F, -1.55F, -0.272F, 0.3141F, 3.1F, 0.272F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.0472F, 1.5708F));
        wheel_rl.addOrReplaceChild("r401", CubeListBuilder.create()
            .texOffs(74, 17).addBox(-0.157F, -1.55F, -0.272F, 0.3141F, 3.1F, 0.272F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 1.5708F));
        wheel_rl.addOrReplaceChild("r402", CubeListBuilder.create()
            .texOffs(74, 17).addBox(-0.157F, -1.55F, -0.272F, 0.3141F, 3.1F, 0.272F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.0472F, 1.5708F));
        wheel_rl.addOrReplaceChild("r403", CubeListBuilder.create()
            .texOffs(74, 17).addBox(-0.157F, -1.55F, -0.272F, 0.3141F, 3.1F, 0.272F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0472F, -1.5708F));
        wheel_rl.addOrReplaceChild("r404", CubeListBuilder.create()
            .texOffs(74, 17).addBox(-0.157F, -1.55F, -0.272F, 0.3141F, 3.1F, 0.272F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.5708F));
        wheel_rl.addOrReplaceChild("r405", CubeListBuilder.create()
            .texOffs(74, 17).addBox(-0.157F, -1.55F, -0.272F, 0.3141F, 3.1F, 0.272F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0472F, -1.5708F));
        wheel_rl.addOrReplaceChild("r406", CubeListBuilder.create()
            .texOffs(11, 51).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(1.55F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r407", CubeListBuilder.create()
            .texOffs(11, 51).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(-1.55F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r408", CubeListBuilder.create()
            .texOffs(33, 30).addBox(-0.408F, -2.148F, -0.204F, 0.816F, 1.9848F, 0.408F, NSWE), PartPose.offsetAndRotation(0.0F, -0.272F, 0.0F, 0.2269F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r409", CubeListBuilder.create()
            .texOffs(33, 30).addBox(-0.408F, -2.148F, -0.204F, 0.816F, 1.9848F, 0.408F, NSWE), PartPose.offsetAndRotation(0.0F, -0.272F, 0.0F, -0.2269F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r410", CubeListBuilder.create()
            .texOffs(33, 30).addBox(-0.408F, -2.148F, -0.204F, 0.816F, 1.9848F, 0.408F, NSWE), PartPose.offsetAndRotation(0.0F, -0.0841F, 0.2587F, -1.0297F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r411", CubeListBuilder.create()
            .texOffs(33, 30).addBox(-0.408F, -2.148F, -0.204F, 0.816F, 1.9848F, 0.408F, NSWE), PartPose.offsetAndRotation(0.0F, -0.0841F, 0.2587F, -1.4835F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r412", CubeListBuilder.create()
            .texOffs(33, 30).addBox(-0.408F, -2.148F, -0.204F, 0.816F, 1.9848F, 0.408F, NSWE), PartPose.offsetAndRotation(0.0F, 0.2201F, 0.1599F, -2.2864F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r413", CubeListBuilder.create()
            .texOffs(33, 30).addBox(-0.408F, -2.148F, -0.204F, 0.816F, 1.9848F, 0.408F, NSWE), PartPose.offsetAndRotation(0.0F, 0.2201F, 0.1599F, -2.7402F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r414", CubeListBuilder.create()
            .texOffs(33, 30).addBox(-0.408F, -2.148F, -0.204F, 0.816F, 1.9848F, 0.408F, NSWE), PartPose.offsetAndRotation(0.0F, 0.2201F, -0.1599F, 2.7402F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r415", CubeListBuilder.create()
            .texOffs(33, 30).addBox(-0.408F, -2.148F, -0.204F, 0.816F, 1.9848F, 0.408F, NSWE), PartPose.offsetAndRotation(0.0F, 0.2201F, -0.1599F, 2.2864F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r416", CubeListBuilder.create()
            .texOffs(33, 30).addBox(-0.408F, -2.148F, -0.204F, 0.816F, 1.9848F, 0.408F, NSWE), PartPose.offsetAndRotation(0.0F, -0.0841F, -0.2587F, 1.4835F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r417", CubeListBuilder.create()
            .texOffs(33, 30).addBox(-0.408F, -2.148F, -0.204F, 0.816F, 1.9848F, 0.408F, NSWE), PartPose.offsetAndRotation(0.0F, -0.0841F, -0.2587F, 1.0297F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r418", CubeListBuilder.create()
            .texOffs(78, 0).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(1.22F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r419", CubeListBuilder.create()
            .texOffs(78, 0).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(-1.22F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r420", CubeListBuilder.create()
            .texOffs(93, 25).addBox(-1.3F, -1.7F, -0.4555F, 2.6F, 1.7F, 0.911F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.8798F, 0.0F, 3.1416F));
        wheel_rl.addOrReplaceChild("r421", CubeListBuilder.create()
            .texOffs(101, 25).addBox(-1.3F, -1.7F, -0.4555F, 2.6F, 1.7F, 0.911F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.3562F, 0.0F, 3.1416F));
        wheel_rl.addOrReplaceChild("r422", CubeListBuilder.create()
            .texOffs(109, 25).addBox(-1.3F, -1.7F, -0.4555F, 2.6F, 1.7F, 0.911F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.8326F, 0.0F, 3.1416F));
        wheel_rl.addOrReplaceChild("r423", CubeListBuilder.create()
            .texOffs(117, 25).addBox(-1.3F, -1.7F, -0.4555F, 2.6F, 1.7F, 0.911F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.309F, 0.0F, 3.1416F));
        wheel_rl.addOrReplaceChild("r424", CubeListBuilder.create()
            .texOffs(73, 26).addBox(-1.3F, -1.7F, -0.4555F, 2.6F, 1.7F, 0.911F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.7854F, 0.0F, 3.1416F));
        wheel_rl.addOrReplaceChild("r425", CubeListBuilder.create()
            .texOffs(81, 26).addBox(-1.3F, -1.7F, -0.4555F, 2.6F, 1.7F, 0.911F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.2618F, 0.0F, 3.1416F));
        wheel_rl.addOrReplaceChild("r426", CubeListBuilder.create()
            .texOffs(0, 27).addBox(-1.3F, -1.7F, -0.4555F, 2.6F, 1.7F, 0.911F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.2618F, 0.0F, -3.1416F));
        wheel_rl.addOrReplaceChild("r427", CubeListBuilder.create()
            .texOffs(8, 27).addBox(-1.3F, -1.7F, -0.4555F, 2.6F, 1.7F, 0.911F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, -3.1416F));
        wheel_rl.addOrReplaceChild("r428", CubeListBuilder.create()
            .texOffs(16, 27).addBox(-1.3F, -1.7F, -0.4555F, 2.6F, 1.7F, 0.911F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.309F, 0.0F, -3.1416F));
        wheel_rl.addOrReplaceChild("r429", CubeListBuilder.create()
            .texOffs(24, 27).addBox(-1.3F, -1.7F, -0.4555F, 2.6F, 1.7F, 0.911F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.8326F, 0.0F, -3.1416F));
        wheel_rl.addOrReplaceChild("r430", CubeListBuilder.create()
            .texOffs(32, 27).addBox(-1.3F, -1.7F, -0.4555F, 2.6F, 1.7F, 0.911F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.3562F, 0.0F, -3.1416F));
        wheel_rl.addOrReplaceChild("r431", CubeListBuilder.create()
            .texOffs(40, 27).addBox(-1.3F, -1.7F, -0.4555F, 2.6F, 1.7F, 0.911F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.8798F, 0.0F, -3.1416F));
        wheel_rl.addOrReplaceChild("r432", CubeListBuilder.create()
            .texOffs(38, 17).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(1.3F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r433", CubeListBuilder.create()
            .texOffs(46, 17).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-1.3F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
    }
}
