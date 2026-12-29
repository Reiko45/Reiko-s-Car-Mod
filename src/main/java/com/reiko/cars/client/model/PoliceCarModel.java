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
 * Police Car: the same model as {@code blockbench/police_car.bbmodel}. Both are written, with the texture
 * {@code textures/entity/car/police_car.png}, by {@code tools/models/build.py police_car}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link CarModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class PoliceCarModel {
    private static final Set<Direction> N = EnumSet.of(Direction.NORTH);
    private static final Set<Direction> NDU = EnumSet.of(Direction.NORTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NED = EnumSet.of(Direction.NORTH, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NEDU = EnumSet.of(Direction.NORTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NS = EnumSet.of(Direction.NORTH, Direction.SOUTH);
    private static final Set<Direction> NSD = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.DOWN);
    private static final Set<Direction> NSDU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.DOWN, Direction.UP);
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
    private static final Set<Direction> NWD = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.DOWN);
    private static final Set<Direction> NWDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWED = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NWEDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWEU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> NWU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.UP);
    private static final Set<Direction> SD = EnumSet.of(Direction.SOUTH, Direction.DOWN);
    private static final Set<Direction> SDU = EnumSet.of(Direction.SOUTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SE = EnumSet.of(Direction.SOUTH, Direction.EAST);
    private static final Set<Direction> SED = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> SEDU = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SU = EnumSet.of(Direction.SOUTH, Direction.UP);
    private static final Set<Direction> SWD = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN);
    private static final Set<Direction> SWE = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> SWED = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> SWEDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWEU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> W = EnumSet.of(Direction.WEST);
    private static final Set<Direction> WEDU = EnumSet.of(Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);

    private PoliceCarModel() {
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
        beaconA(root);
        beaconB(root);
        return LayerDefinition.create(mesh, 256, 256);
    }

    private static void body(PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(179, 107).addBox(-10.0F, -6.4F, -29.2F, 20.0F, 2.2F, 0.0F, N)
            .texOffs(197, 116).addBox(-10.0F, -8.0F, -29.2F, 20.0F, 1.6F, 0.0F, N), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(249, 128).addBox(-1.6627F, -0.806F, 0.0F, 3.4075F, 1.5871F, 0.0F, N), PartPose.offsetAndRotation(-10.2F, -3.475F, -28.4F, 0.3275F, 0.6316F, -0.0334F));
        body.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(95, 130).addBox(-1.7447F, -0.806F, 0.0F, 3.4075F, 1.5871F, 0.0F, N), PartPose.offsetAndRotation(10.2F, -3.475F, -28.4F, 0.3275F, -0.6316F, 0.0334F));
        body.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(201, 113).addBox(-1.9513F, -1.3533F, 0.0F, 3.4109F, 2.6317F, 0.0F, N), PartPose.offsetAndRotation(-10.825F, -5.55F, -28.4F, 0.6823F, -0.0173F, 1.4632F));
        body.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(208, 113).addBox(-1.4596F, -1.3533F, 0.0F, 3.4109F, 2.6317F, 0.0F, N), PartPose.offsetAndRotation(10.825F, -5.55F, -28.4F, 0.6823F, 0.0173F, -1.4632F));
        body.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(248, 110).addBox(-2.0421F, -0.8483F, 0.0F, 3.905F, 2.0661F, 0.0F, N), PartPose.offsetAndRotation(-10.9F, -7.9F, -28.4F, 0.3999F, 0.5498F, 0.7797F));
        body.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(137, 111).addBox(-1.8629F, -0.8483F, 0.0F, 3.905F, 2.0661F, 0.0F, N), PartPose.offsetAndRotation(10.9F, -7.9F, -28.4F, 0.3999F, -0.5498F, -0.7797F));
        body.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(116, 130).addBox(-1.7158F, -0.8959F, 0.0F, 3.4402F, 1.7572F, 0.0F, N), PartPose.offsetAndRotation(-11.7875F, -3.425F, -26.05F, 0.3636F, 1.2697F, -0.0845F));
        body.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(123, 130).addBox(-1.7244F, -0.8959F, 0.0F, 3.4402F, 1.7572F, 0.0F, N), PartPose.offsetAndRotation(11.7875F, -3.425F, -26.05F, 0.3636F, -1.2697F, 0.0845F));
        body.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(106, 104).addBox(-2.2322F, -1.6276F, 0.0F, 4.0674F, 3.2413F, 0.0F, N), PartPose.offsetAndRotation(-12.3125F, -6.0F, -26.05F, 1.2907F, -0.0037F, 1.4956F));
        body.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(115, 104).addBox(-1.8352F, -1.6276F, 0.0F, 4.0674F, 3.2413F, 0.0F, N), PartPose.offsetAndRotation(12.3125F, -6.0F, -26.05F, 1.2907F, 0.0037F, -1.4956F));
        body.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(145, 111).addBox(-1.8829F, -1.2052F, 0.0F, 3.7844F, 2.3671F, 0.0F, N), PartPose.offsetAndRotation(-12.2875F, -8.975F, -26.05F, 0.5717F, 1.208F, 0.7402F));
        body.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(153, 111).addBox(-1.9014F, -1.2052F, 0.0F, 3.7844F, 2.3671F, 0.0F, N), PartPose.offsetAndRotation(12.2875F, -8.975F, -26.05F, 0.5717F, -1.208F, -0.7402F));
        body.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(216, 126).addBox(-3.2562F, -0.8835F, 0.0F, 6.5123F, 1.767F, 0.0F, N), PartPose.offsetAndRotation(-12.325F, -3.4F, -21.25F, 0.4383F, 1.5554F, 0.0F));
        body.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(230, 126).addBox(-3.2562F, -0.8835F, 0.0F, 6.5123F, 1.767F, 0.0F, N), PartPose.offsetAndRotation(12.325F, -3.4F, -21.25F, 0.4383F, -1.5554F, 0.0F));
        body.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(168, 87).addBox(-3.2523F, -2.0039F, 0.0F, 6.5046F, 4.0078F, 0.0F, N), PartPose.offsetAndRotation(-12.825F, -6.2F, -21.25F, 0.0624F, 1.5554F, 0.0F));
        body.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(182, 87).addBox(-3.2523F, -2.0039F, 0.0F, 6.5046F, 4.0078F, 0.0F, N), PartPose.offsetAndRotation(12.825F, -6.2F, -21.25F, 0.0624F, -1.5554F, 0.0F));
        body.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(57, 111).addBox(-3.355F, -1.2834F, 0.0F, 6.6911F, 2.8138F, 0.0F, N), PartPose.offsetAndRotation(-12.775F, -9.475F, -21.25F, 1.3005F, 1.4941F, 1.4377F));
        body.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(71, 111).addBox(-3.336F, -1.2834F, 0.0F, 6.6911F, 2.8138F, 0.0F, N), PartPose.offsetAndRotation(12.775F, -9.475F, -21.25F, 1.3005F, -1.4941F, -1.4377F));
        body.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(46, 104).addBox(-2.475F, -1.5653F, 0.0F, 4.8954F, 3.474F, 0.0F, N), PartPose.offsetAndRotation(-12.825F, -9.775F, -15.8F, 1.5146F, 1.4138F, 1.626F));
        body.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(56, 104).addBox(-2.4204F, -1.5653F, 0.0F, 4.8954F, 3.474F, 0.0F, N), PartPose.offsetAndRotation(12.825F, -9.775F, -15.8F, 1.5146F, -1.4138F, -1.626F));
        body.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(55, 121).addBox(-6.375F, -0.8835F, 0.0F, 12.75F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(-12.375F, -3.4F, -7.125F, 0.4383F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(81, 121).addBox(-6.375F, -0.8835F, 0.0F, 12.75F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(12.375F, -3.4F, -7.125F, 0.4383F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(0, 78).addBox(-6.375F, -2.0039F, 0.0F, 12.75F, 4.0078F, 0.0F, N), PartPose.offsetAndRotation(-12.875F, -6.2F, -7.125F, 0.0624F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(113, 82).addBox(-6.375F, -2.0039F, 0.0F, 12.75F, 4.0078F, 0.0F, N), PartPose.offsetAndRotation(12.875F, -6.2F, -7.125F, 0.0624F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(118, 96).addBox(-6.3903F, -1.9329F, 0.0F, 12.7802F, 3.9156F, 0.0F, N), PartPose.offsetAndRotation(-12.825F, -10.125F, -7.125F, 1.5254F, 1.563F, 1.616F));
        body.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(144, 96).addBox(-6.3899F, -1.9329F, 0.0F, 12.7802F, 3.9156F, 0.0F, N), PartPose.offsetAndRotation(12.825F, -10.125F, -7.125F, 1.5254F, -1.563F, -1.616F));
        body.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(159, 122).addBox(-6.375F, -0.8835F, 0.0F, 12.75F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(-12.375F, -3.4F, 5.625F, 0.4383F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(185, 122).addBox(-6.375F, -0.8835F, 0.0F, 12.75F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(12.375F, -3.4F, 5.625F, 0.4383F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(139, 82).addBox(-6.375F, -2.0039F, 0.0F, 12.75F, 4.0078F, 0.0F, N), PartPose.offsetAndRotation(-12.875F, -6.2F, 5.625F, 0.0624F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(165, 82).addBox(-6.375F, -2.0039F, 0.0F, 12.75F, 4.0078F, 0.0F, N), PartPose.offsetAndRotation(12.875F, -6.2F, 5.625F, 0.0624F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(191, 82).addBox(-6.3907F, -1.9827F, 0.0F, 12.781F, 4.0152F, 0.0F, N), PartPose.offsetAndRotation(-12.825F, -10.175F, 5.625F, 1.5265F, 1.563F, 1.6149F));
        body.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(217, 82).addBox(-6.3903F, -1.9827F, 0.0F, 12.781F, 4.0152F, 0.0F, N), PartPose.offsetAndRotation(12.825F, -10.175F, 5.625F, 1.5265F, -1.563F, -1.6149F));
        body.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(118, 126).addBox(-4.25F, -0.8835F, 0.0F, 8.5F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(-12.375F, -3.4F, 16.25F, 0.4383F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(135, 126).addBox(-4.25F, -0.8835F, 0.0F, 8.5F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(12.375F, -3.4F, 16.25F, 0.4383F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(104, 87).addBox(-4.25F, -2.0039F, 0.0F, 8.5F, 4.0078F, 0.0F, N), PartPose.offsetAndRotation(-12.875F, -6.2F, 16.25F, 0.0624F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(121, 87).addBox(-4.25F, -2.0039F, 0.0F, 8.5F, 4.0078F, 0.0F, N), PartPose.offsetAndRotation(12.875F, -6.2F, 16.25F, 0.0624F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(48, 83).addBox(-4.5422F, -2.2414F, 0.0F, 9.0261F, 4.9779F, 0.0F, N), PartPose.offsetAndRotation(-12.825F, -10.45F, 16.25F, 1.5317F, 1.454F, 1.6095F));
        body.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(67, 83).addBox(-4.4839F, -2.2414F, 0.0F, 9.0261F, 4.9779F, 0.0F, N), PartPose.offsetAndRotation(12.825F, -10.45F, 16.25F, 1.5317F, -1.454F, -1.6095F));
        body.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(78, 127).addBox(-2.517F, -0.8834F, 0.0F, 5.034F, 1.7668F, 0.0F, N), PartPose.offsetAndRotation(-12.275F, -3.4F, 23.0F, -2.7036F, 1.5308F, 3.1416F));
        body.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(89, 127).addBox(-2.517F, -0.8834F, 0.0F, 5.034F, 1.7668F, 0.0F, N), PartPose.offsetAndRotation(12.275F, -3.4F, 23.0F, -2.7036F, -1.5308F, -3.1416F));
        body.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(208, 87).addBox(-2.507F, -2.0039F, 0.0F, 5.014F, 4.0078F, 0.0F, N), PartPose.offsetAndRotation(-12.775F, -6.2F, 23.0F, -3.0792F, 1.5308F, 3.1416F));
        body.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(219, 87).addBox(-2.507F, -2.0039F, 0.0F, 5.014F, 4.0078F, 0.0F, N), PartPose.offsetAndRotation(12.775F, -6.2F, 23.0F, -3.0792F, -1.5308F, -3.1416F));
        body.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(69, 77).addBox(-2.7241F, -2.5971F, 0.0F, 5.4323F, 5.3931F, 0.0F, N), PartPose.offsetAndRotation(-12.725F, -10.8F, 23.0F, 1.9961F, 1.4805F, 2.0618F));
        body.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(80, 77).addBox(-2.7082F, -2.5971F, 0.0F, 5.4323F, 5.3931F, 0.0F, N), PartPose.offsetAndRotation(12.725F, -10.8F, 23.0F, 1.9961F, -1.4805F, -2.0618F));
        body.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(144, 130).addBox(-1.6692F, -0.8719F, 0.0F, 3.3317F, 1.7549F, 0.0F, N), PartPose.offsetAndRotation(-11.7625F, -3.8F, 26.95F, 2.8282F, 1.1946F, 2.3809F));
        body.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(151, 130).addBox(-1.6625F, -0.8719F, 0.0F, 3.3317F, 1.7549F, 0.0F, N), PartPose.offsetAndRotation(11.7625F, -3.8F, 26.95F, 2.8282F, -1.1946F, -2.3809F));
        body.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(66, 104).addBox(-2.363F, -1.5111F, 0.0F, 4.7322F, 3.0429F, 0.0F, N), PartPose.offsetAndRotation(-12.2875F, -6.6F, 26.95F, -1.8519F, 0.005F, -1.6533F));
        body.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(76, 104).addBox(-2.3692F, -1.5111F, 0.0F, 4.7322F, 3.0429F, 0.0F, N), PartPose.offsetAndRotation(12.2875F, -6.6F, 26.95F, -1.8519F, -0.005F, 1.6533F));
        body.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(97, 111).addBox(-2.5856F, -1.4818F, 0.0F, 5.4112F, 2.9711F, 0.0F, N), PartPose.offsetAndRotation(-12.3125F, -11.0F, 26.95F, 1.779F, 0.0015F, 1.6283F));
        body.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(108, 111).addBox(-2.8256F, -1.4818F, 0.0F, 5.4112F, 2.9711F, 0.0F, N), PartPose.offsetAndRotation(12.3125F, -11.0F, 26.95F, 1.779F, -0.0015F, -1.6283F));
        body.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(78, 133).addBox(-1.2234F, -0.7191F, 0.0F, 2.4896F, 1.6388F, 0.0F, N), PartPose.offsetAndRotation(-10.525F, -4.3F, 28.9F, -2.9159F, 0.5215F, 3.1389F));
        body.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(83, 133).addBox(-1.2662F, -0.7191F, 0.0F, 2.4896F, 1.6388F, 0.0F, N), PartPose.offsetAndRotation(10.525F, -4.3F, 28.9F, -2.9159F, -0.5215F, -3.1389F));
        body.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(18, 129).addBox(-2.1179F, -0.9592F, 0.0F, 4.2297F, 1.9609F, 0.0F, N), PartPose.offsetAndRotation(-11.075F, -7.0F, 28.9F, -2.594F, 0.0055F, -1.6918F));
        body.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(27, 129).addBox(-2.1118F, -0.9592F, 0.0F, 4.2297F, 1.9609F, 0.0F, N), PartPose.offsetAndRotation(11.075F, -7.0F, 28.9F, -2.594F, -0.0055F, 1.6918F));
        body.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(36, 129).addBox(-2.2641F, -0.9507F, 0.0F, 4.2047F, 1.9176F, 0.0F, N), PartPose.offsetAndRotation(-11.2F, -10.9F, 28.9F, 2.5882F, -0.0022F, 1.6198F));
        body.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(45, 129).addBox(-1.9407F, -0.9507F, 0.0F, 4.2047F, 1.9176F, 0.0F, N), PartPose.offsetAndRotation(11.2F, -10.9F, 28.9F, 2.5882F, 0.0022F, -1.6198F));
        body.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(98, 71).addBox(-5.9086F, -2.5081F, 0.0F, 11.7172F, 5.016F, 0.0F, N), PartPose.offsetAndRotation(-5.8F, -14.575F, 23.0F, -1.4916F, 0.0F, -0.0302F));
        body.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(122, 71).addBox(-5.8086F, -2.5081F, 0.0F, 11.7172F, 5.016F, 0.0F, N), PartPose.offsetAndRotation(5.8F, -14.575F, 23.0F, -1.4916F, 0.0F, 0.0302F));
        body.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(177, 110).addBox(-5.8219F, -1.4662F, 0.0F, 11.5053F, 2.9285F, 0.0F, N), PartPose.offsetAndRotation(-5.675F, -14.5875F, 26.95F, -1.701F, -0.0003F, -0.033F));
        body.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(201, 110).addBox(-5.6834F, -1.4662F, 0.0F, 11.5053F, 2.9285F, 0.0F, N), PartPose.offsetAndRotation(5.675F, -14.5875F, 26.95F, -1.701F, 0.0003F, 0.033F));
        body.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(80, 92).addBox(-10.5F, -2.0F, 0.0F, 21.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -7.0F, 29.4F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(122, 92).addBox(-10.5F, -1.7F, 0.0F, 21.0F, 3.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -10.7F, 29.4F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(203, 41).addBox(-8.4031F, -2.9946F, 0.0F, 18.6934F, 10.5483F, 0.0F, N), PartPose.offsetAndRotation(11.3037F, -18.2661F, -7.8133F, 1.5708F, -0.4839F, -1.7301F));
        body.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(22, 42).addBox(-10.2902F, -2.9946F, 0.0F, 18.6934F, 10.5483F, 0.0F, N), PartPose.offsetAndRotation(-11.3037F, -18.2661F, -7.8133F, 1.5708F, 0.4839F, 1.7301F));
        body.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(169, 29).addBox(-7.1405F, -5.8333F, 0.0F, 14.5541F, 11.6667F, 0.0F, N), PartPose.offsetAndRotation(11.0491F, -19.85F, 3.5F, -1.5708F, 0.0F, 1.4114F));
        body.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(199, 29).addBox(-7.1405F, -5.8333F, 0.0F, 14.5541F, 11.6667F, 0.0F, N), PartPose.offsetAndRotation(-11.0491F, -19.85F, 3.5F, 1.5708F, 0.0F, 1.7301F));
        body.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(60, 42).addBox(-9.6355F, -2.9391F, 0.0F, 17.5025F, 10.7109F, 0.0F, N), PartPose.offsetAndRotation(11.1835F, -19.0139F, 14.7333F, -1.5708F, -0.5594F, 1.4114F));
        body.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(96, 42).addBox(-7.867F, -2.9391F, 0.0F, 17.5025F, 10.7109F, 0.0F, N), PartPose.offsetAndRotation(-11.1835F, -19.0139F, 14.7333F, -1.5708F, 0.5594F, -1.4114F));
        body.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(206, 92).addBox(-7.8735F, -1.617F, 0.0F, 15.7471F, 3.2339F, 0.0F, N), PartPose.offsetAndRotation(10.533F, -19.95F, -10.3F, 0.0F, 0.4892F, 1.5708F));
        body.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(0, 93).addBox(-7.8736F, -1.617F, 0.0F, 15.7471F, 3.2339F, 0.0F, N), PartPose.offsetAndRotation(-10.533F, -19.95F, -10.3F, 0.0F, 0.4892F, 1.5708F));
        body.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(117, 108).addBox(-7.2824F, -1.4884F, 0.0F, 14.5647F, 2.9768F, 0.0F, N), PartPose.offsetAndRotation(10.4045F, -20.75F, 17.1F, -3.1416F, -0.5651F, 1.5708F));
        body.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(147, 108).addBox(-7.2823F, -1.4884F, 0.0F, 14.5647F, 2.9768F, 0.0F, N), PartPose.offsetAndRotation(-10.4045F, -20.75F, 17.1F, -3.1416F, -0.5651F, 1.5708F));
        body.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(152, 126).addBox(-3.85F, -0.9988F, 0.0F, 7.7F, 1.9977F, 0.0F, N), PartPose.offsetAndRotation(-9.2F, -27.7125F, -0.55F, -0.7765F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(168, 126).addBox(-3.85F, -0.9988F, 0.0F, 7.7F, 1.9977F, 0.0F, N), PartPose.offsetAndRotation(9.2F, -27.7125F, -0.55F, -0.7765F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(120, 100).addBox(-3.85F, -1.5187F, 0.0F, 7.7F, 3.0374F, 0.0F, N), PartPose.offsetAndRotation(-7.0F, -28.6625F, -0.55F, -1.4138F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(136, 100).addBox(-3.85F, -1.5187F, 0.0F, 7.7F, 3.0374F, 0.0F, N), PartPose.offsetAndRotation(7.0F, -28.6625F, -0.55F, -1.7278F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(228, 62).addBox(-5.5F, -3.85F, 0.0F, 11.0F, 7.7F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -28.9F, -0.55F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(184, 126).addBox(-3.85F, -0.9988F, 0.0F, 7.7F, 1.9977F, 0.0F, N), PartPose.offsetAndRotation(-9.2F, -27.7125F, 7.15F, -0.7765F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(200, 126).addBox(-3.85F, -0.9988F, 0.0F, 7.7F, 1.9977F, 0.0F, N), PartPose.offsetAndRotation(9.2F, -27.7125F, 7.15F, -0.7765F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(152, 100).addBox(-3.85F, -1.5187F, 0.0F, 7.7F, 3.0374F, 0.0F, N), PartPose.offsetAndRotation(-7.0F, -28.6625F, 7.15F, -1.4138F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(168, 100).addBox(-3.85F, -1.5187F, 0.0F, 7.7F, 3.0374F, 0.0F, N), PartPose.offsetAndRotation(7.0F, -28.6625F, 7.15F, -1.7278F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(42, 63).addBox(-5.5F, -3.85F, 0.0F, 11.0F, 7.7F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -28.9F, 7.15F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(0, 108).addBox(-9.9F, -1.4866F, 0.0F, 19.8F, 2.9732F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -27.9F, -5.5F, -0.833F, 0.0F, 0.0F));
        body.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(40, 108).addBox(-9.9F, -1.4866F, 0.0F, 19.8F, 2.9732F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -27.9F, 12.1F, 2.3086F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(179, 104).addBox(-9.6F, -0.35F, -0.95F, 19.2F, 0.7F, 1.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -14.55F, 27.95F, 0.1745F, 0.0F, 0.0F));
        body.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(124, 104).addBox(-1.4F, -1.0F, -0.7F, 2.8F, 2.0F, 1.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(-15.1F, -14.3F, -10.8F, 0.0F, 0.1571F, 0.0F));
        body.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(133, 104).addBox(-1.4F, -1.0F, -0.7F, 2.8F, 2.0F, 1.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(15.1F, -14.3F, -10.8F, 0.0F, -0.1571F, 0.0F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(40, 117).addBox(-9.6F, -4.2F, -29.2F, 19.2F, 1.4F, 0.0F, N)
            .texOffs(0, 137).addBox(-9.4F, -9.2F, -29.2F, 18.8F, 0.3F, 0.0F, N), PartPose.ZERO);
        body_detail.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(102, 130).addBox(-1.5338F, -0.5995F, 0.0F, 3.1268F, 1.1329F, 0.0F, N), PartPose.offsetAndRotation(-10.5F, -9.35F, -28.4F, 0.1097F, 0.5763F, 0.7874F));
        body_detail.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(109, 130).addBox(-1.593F, -0.5995F, 0.0F, 3.1268F, 1.1329F, 0.0F, N), PartPose.offsetAndRotation(10.5F, -9.35F, -28.4F, 0.1097F, -0.5763F, -0.7874F));
        body_detail.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(130, 130).addBox(-1.6501F, -0.7486F, 0.0F, 3.2892F, 1.3777F, 0.0F, N), PartPose.offsetAndRotation(-11.7125F, -10.625F, -26.05F, -0.0261F, 1.2472F, 0.6875F));
        body_detail.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(137, 130).addBox(-1.6391F, -0.7486F, 0.0F, 3.2892F, 1.3777F, 0.0F, N), PartPose.offsetAndRotation(11.7125F, -10.625F, -26.05F, -0.0261F, -1.2472F, -0.6875F));
        body_detail.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(0, 127).addBox(-3.291F, -0.689F, 0.0F, 6.5821F, 1.3779F, 0.0F, N), PartPose.offsetAndRotation(-12.125F, -11.25F, -21.25F, 0.6122F, 1.4925F, 1.3734F));
        body_detail.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(14, 127).addBox(-3.291F, -0.689F, 0.0F, 6.5821F, 1.3779F, 0.0F, N), PartPose.offsetAndRotation(12.125F, -11.25F, -21.25F, 0.6122F, -1.4925F, -1.3734F));
        body_detail.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(199, 128).addBox(-2.3062F, -0.6852F, 0.0F, 4.6124F, 1.3703F, 0.0F, N), PartPose.offsetAndRotation(-12.175F, -11.85F, -15.8F, 0.8048F, 1.413F, 1.5708F));
        body_detail.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(209, 128).addBox(-2.3062F, -0.6852F, 0.0F, 4.6124F, 1.3703F, 0.0F, N), PartPose.offsetAndRotation(12.175F, -11.85F, -15.8F, 0.8048F, -1.413F, -1.5708F));
        body_detail.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(18, 138).addBox(-1.8334F, -0.0505F, 0.0F, 3.8161F, 0.1029F, 0.0F, N), PartPose.offsetAndRotation(-12.825F, -10.025F, -13.55F, -1.4286F, -0.0005F, -1.4753F));
        body_detail.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(26, 138).addBox(-1.9827F, -0.0505F, 0.0F, 3.8161F, 0.1029F, 0.0F, N), PartPose.offsetAndRotation(12.825F, -10.025F, -13.55F, -1.4286F, 0.0005F, 1.4753F));
        body_detail.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(124, 138).addBox(-0.7984F, -0.1148F, 0.0F, 1.5968F, 0.2296F, 0.0F, N), PartPose.offsetAndRotation(-12.175F, -12.35F, -13.55F, -0.4507F, 0.0F, -0.811F));
        body_detail.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(128, 138).addBox(-0.7984F, -0.1148F, 0.0F, 1.5968F, 0.2296F, 0.0F, N), PartPose.offsetAndRotation(12.175F, -12.35F, -13.55F, -0.4507F, 0.0F, 0.811F));
        body_detail.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(107, 122).addBox(-6.3791F, -0.6896F, 0.0F, 12.7582F, 1.3793F, 0.0F, N), PartPose.offsetAndRotation(-12.175F, -12.55F, -7.125F, 0.811F, 1.563F, 1.5708F));
        body_detail.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(133, 122).addBox(-6.3791F, -0.6896F, 0.0F, 12.7582F, 1.3793F, 0.0F, N), PartPose.offsetAndRotation(12.175F, -12.55F, -7.125F, 0.811F, -1.563F, -1.5708F));
        body_detail.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(211, 122).addBox(-6.3791F, -0.6896F, 0.0F, 12.7582F, 1.3793F, 0.0F, N), PartPose.offsetAndRotation(-12.175F, -12.65F, 5.625F, 0.811F, 1.563F, 1.5708F));
        body_detail.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(0, 123).addBox(-6.3791F, -0.6896F, 0.0F, 12.7582F, 1.3793F, 0.0F, N), PartPose.offsetAndRotation(12.175F, -12.65F, 5.625F, 0.811F, -1.563F, -1.5708F));
        body_detail.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(46, 125).addBox(-4.3377F, -0.6872F, 0.0F, 8.6755F, 1.3744F, 0.0F, N), PartPose.offsetAndRotation(-12.175F, -13.2F, 16.25F, 0.8076F, 1.4537F, 1.5708F));
        body_detail.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(64, 125).addBox(-4.3377F, -0.6872F, 0.0F, 8.6755F, 1.3744F, 0.0F, N), PartPose.offsetAndRotation(12.175F, -13.2F, 16.25F, 0.8076F, -1.4537F, -1.5708F));
        body_detail.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(100, 128).addBox(-2.5687F, -0.6871F, 0.0F, 5.1375F, 1.3743F, 0.0F, N), PartPose.offsetAndRotation(-12.075F, -13.9F, 23.0F, 1.2736F, 1.4816F, 2.0344F));
        body_detail.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(111, 128).addBox(-2.5687F, -0.6871F, 0.0F, 5.1375F, 1.3743F, 0.0F, N), PartPose.offsetAndRotation(12.075F, -13.9F, 23.0F, 1.2736F, -1.4816F, -2.0344F));
        body_detail.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(235, 130).addBox(-1.4796F, -0.7274F, 0.0F, 2.9772F, 1.3755F, 0.0F, N), PartPose.offsetAndRotation(-11.7625F, -13.9F, 26.95F, 3.0724F, 1.3721F, -2.5224F));
        body_detail.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(241, 130).addBox(-1.4976F, -0.7274F, 0.0F, 2.9772F, 1.3755F, 0.0F, N), PartPose.offsetAndRotation(11.7625F, -13.9F, 26.95F, 3.0724F, -1.3721F, 2.5224F));
        body_detail.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(88, 134).addBox(-1.0443F, -0.6729F, 0.0F, 2.1275F, 1.2106F, 0.0F, N), PartPose.offsetAndRotation(-10.8F, -13.25F, 28.9F, 3.0797F, 0.5164F, -2.6784F));
        body_detail.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(93, 134).addBox(-1.0832F, -0.6729F, 0.0F, 2.1275F, 1.2106F, 0.0F, N), PartPose.offsetAndRotation(10.8F, -13.25F, 28.9F, 3.0797F, -0.5164F, 2.6784F));
        body_detail.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(0, 125).addBox(-5.2716F, -0.7158F, 0.0F, 11.2071F, 1.4494F, 0.0F, N), PartPose.offsetAndRotation(-5.25F, -13.9F, 28.9F, 2.369F, 0.0012F, 3.1047F));
        body_detail.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(23, 125).addBox(-5.9355F, -0.7158F, 0.0F, 11.2071F, 1.4494F, 0.0F, N), PartPose.offsetAndRotation(5.25F, -13.9F, 28.9F, 2.369F, -0.0012F, -3.1047F));
        body_detail.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(102, 136).addBox(-10.3F, -0.4F, 0.0F, 20.6F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -12.8F, 29.4F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(184, 136).addBox(-9.8F, -0.2667F, 0.0F, 19.6F, 0.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -13.3333F, 29.4F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(181, 118).addBox(-7.9523F, -0.3F, -0.3F, 15.9047F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(10.853F, -19.95F, -10.3F, 1.2382F, 0.4839F, 1.4114F));
        body_detail.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(0, 119).addBox(-7.9524F, -0.3F, -0.3F, 15.9047F, 0.6F, 0.6F, NSWED), PartPose.offsetAndRotation(-10.853F, -19.95F, -10.3F, 1.9034F, 0.4839F, 1.7301F));
        body_detail.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(160, 120).addBox(-7.3491F, -0.3F, -0.3F, 14.6982F, 0.6F, 0.6F, NSWED), PartPose.offsetAndRotation(10.7245F, -20.75F, 17.1F, -1.2767F, -0.5594F, 1.4114F));
        body_detail.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(191, 120).addBox(-7.3491F, -0.3F, -0.3F, 14.6982F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.7245F, -20.75F, 17.1F, -1.8649F, -0.5594F, 1.7301F));
        body_detail.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(158, 130).addBox(-1.5578F, -0.4852F, 0.0F, 3.0209F, 1.4556F, 0.0F, N), PartPose.offsetAndRotation(9.4333F, -27.4417F, -5.1333F, 1.5243F, -0.8158F, -2.3135F));
        body_detail.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(122, 128).addBox(-2.6584F, -0.9719F, 0.0F, 5.3104F, 1.4579F, 0.0F, N), PartPose.offsetAndRotation(7.9667F, -28.075F, -5.1333F, -0.9826F, 0.4272F, 0.4266F));
        body_detail.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(165, 130).addBox(-1.4631F, -0.4852F, 0.0F, 3.0209F, 1.4556F, 0.0F, N), PartPose.offsetAndRotation(-9.4333F, -27.4417F, -5.1333F, 1.5243F, 0.8158F, 2.3135F));
        body_detail.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(133, 128).addBox(-2.652F, -0.9719F, 0.0F, 5.3104F, 1.4579F, 0.0F, N), PartPose.offsetAndRotation(-7.9667F, -28.075F, -5.1333F, -0.9826F, -0.4272F, -0.4266F));
        body_detail.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(172, 130).addBox(-1.463F, -0.4852F, 0.0F, 3.0209F, 1.4556F, 0.0F, N), PartPose.offsetAndRotation(9.4333F, -27.4417F, 11.7333F, -1.6173F, -0.8158F, 0.8281F));
        body_detail.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(144, 128).addBox(-2.6521F, -0.9719F, 0.0F, 5.3104F, 1.4579F, 0.0F, N), PartPose.offsetAndRotation(7.9667F, -28.075F, 11.7333F, 2.159F, 0.4272F, -2.715F));
        body_detail.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(179, 130).addBox(-1.5579F, -0.4852F, 0.0F, 3.0209F, 1.4556F, 0.0F, N), PartPose.offsetAndRotation(-9.4333F, -27.4417F, 11.7333F, -1.6173F, 0.8158F, -0.8281F));
        body_detail.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(155, 128).addBox(-2.6583F, -0.9719F, 0.0F, 5.3104F, 1.4579F, 0.0F, N), PartPose.offsetAndRotation(-7.9667F, -28.075F, 11.7333F, 2.159F, -0.4272F, 2.715F));
        body_detail.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(28, 88).addBox(-0.5F, -13.0F, -29.6F, 1.0F, 3.4F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        body_detail.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(247, 130).addBox(-1.1F, -0.55F, -0.4F, 2.2F, 1.1F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -29.95F, 12.1F, 1.5708F, -1.3265F, -1.5708F));
        body_detail.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(0, 131).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSWDU), PartPose.offsetAndRotation(12.7F, -5.0F, -18.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(6, 131).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, -18.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(12, 131).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, -18.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(18, 131).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, -18.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(24, 131).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, -18.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(30, 131).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, -18.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(36, 131).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, -18.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(42, 131).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, -18.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(48, 131).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, -18.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(54, 131).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, -18.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(60, 131).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSEDU), PartPose.offsetAndRotation(12.7F, -5.0F, -18.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(66, 131).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSWDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -18.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(72, 131).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -18.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(78, 131).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -18.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(84, 131).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -18.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(90, 132).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -18.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(96, 132).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -18.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(102, 132).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -18.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(108, 132).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -18.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(114, 132).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -18.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(120, 132).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -18.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(126, 132).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSEDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -18.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(132, 132).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSWDU), PartPose.offsetAndRotation(12.7F, -5.0F, 18.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(138, 132).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, 18.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(144, 132).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, 18.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(150, 132).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, 18.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(156, 132).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, 18.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(162, 132).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, 18.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(168, 132).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, 18.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(174, 132).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, 18.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(180, 132).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, 18.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(186, 132).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, 18.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(192, 132).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSEDU), PartPose.offsetAndRotation(12.7F, -5.0F, 18.0F, -1.5708F, -0.0159F, 1.5708F));
    }

    private static void body2(PartDefinition root) {
        PartDefinition body = root.getChild("body");
        PartDefinition body_detail = root.getChild("body").getChild("detail");
        body_detail.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(198, 132).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSWDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 18.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(204, 132).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 18.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(210, 132).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 18.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(216, 132).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 18.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(222, 132).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 18.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(228, 132).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 18.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(234, 132).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 18.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(240, 132).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 18.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(246, 132).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 18.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(0, 133).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 18.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(6, 133).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSEDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 18.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(66, 138).addBox(-1.1F, -11.05F, -13.35F, 2.6F, 0.5F, 0.45F, CubeDeformation.NONE)
            .texOffs(73, 138).addBox(-1.1F, -11.05F, 12.9F, 2.6F, 0.5F, 0.45F, CubeDeformation.NONE)
            .texOffs(80, 138).addBox(10.1F, -11.25F, -13.35F, 2.6F, 0.5F, 0.45F, CubeDeformation.NONE)
            .texOffs(87, 138).addBox(10.1F, -11.25F, 12.9F, 2.6F, 0.5F, 0.45F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(48, 133).addBox(-1.1F, -0.75F, -1.1F, 2.2F, 1.45F, 0.4F, NWEDU), PartPose.offsetAndRotation(-15.1F, -14.3F, -10.8F, 0.0F, 0.1571F, 0.0F));
        body_detail.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(54, 133).addBox(-1.1F, -0.75F, -1.1F, 2.2F, 1.45F, 0.4F, NWEDU), PartPose.offsetAndRotation(15.1F, -14.3F, -10.8F, 0.0F, -0.1571F, 0.0F));
        PartDefinition hood = body.addOrReplaceChild("hood", CubeListBuilder.create(), PartPose.offset(0.0F, -13.05F, -13.6F));
        hood.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(225, 110).addBox(-5.8698F, -1.2335F, 0.0F, 11.0073F, 2.4829F, 0.0F, N), PartPose.offsetAndRotation(-5.1F, 3.075F, -14.8F, -0.7061F, -0.001F, -0.0355F));
        hood.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(0, 111).addBox(-5.1375F, -1.2335F, 0.0F, 11.0073F, 2.4829F, 0.0F, N), PartPose.offsetAndRotation(5.1F, 3.075F, -14.8F, -0.7061F, 0.001F, 0.0355F));
        hood.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(0, 97).addBox(-5.9409F, -1.5988F, 0.0F, 11.6052F, 3.2059F, 0.0F, N), PartPose.offsetAndRotation(-5.65F, 1.7625F, -12.45F, -1.3229F, 0.0007F, -0.033F));
        hood.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(24, 100).addBox(-5.6644F, -1.5988F, 0.0F, 11.6052F, 3.2059F, 0.0F, N), PartPose.offsetAndRotation(5.65F, 1.7625F, -12.45F, -1.3229F, -0.0007F, 0.033F));
        hood.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(175, 70).addBox(-5.8701F, -3.2597F, 0.0F, 11.7052F, 6.5194F, 0.0F, N), PartPose.offsetAndRotation(-5.825F, 1.125F, -7.65F, -1.4938F, 0.0F, -0.03F));
        hood.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(199, 70).addBox(-5.8351F, -3.2597F, 0.0F, 11.7052F, 6.5194F, 0.0F, N), PartPose.offsetAndRotation(5.825F, 1.125F, -7.65F, -1.4938F, 0.0F, 0.03F));
        hood.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(0, 83).addBox(-5.8631F, -2.2276F, 0.0F, 11.7262F, 4.4553F, 0.0F, N), PartPose.offsetAndRotation(-5.85F, 0.525F, -2.2F, -1.4131F, 0.0F, -0.0299F));
        hood.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(24, 83).addBox(-5.8631F, -2.2276F, 0.0F, 11.7262F, 4.4553F, 0.0F, N), PartPose.offsetAndRotation(5.85F, 0.525F, -2.2F, -1.4131F, 0.0F, 0.0299F));
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(222, 96).addBox(-5.6F, -9.0F, -29.5F, 11.2F, 2.4F, 0.9F, NS)
            .texOffs(32, 96).addBox(-7.4F, -5.6F, -29.55F, 14.8F, 2.0F, 1.15F, CubeDeformation.NONE)
            .texOffs(32, 88).addBox(-10.4F, -2.9F, -29.7F, 20.8F, 0.6F, 2.9F, CubeDeformation.NONE)
            .texOffs(59, 114).addBox(-9.5F, -5.4F, -29.45F, 1.6F, 1.7F, 0.85F, CubeDeformation.NONE)
            .texOffs(64, 114).addBox(7.9F, -5.4F, -29.45F, 1.6F, 1.7F, 0.85F, CubeDeformation.NONE)
            .texOffs(119, 111).addBox(-9.9F, -8.9F, -29.42F, 3.7F, 2.0F, 0.62F, CubeDeformation.NONE)
            .texOffs(128, 111).addBox(6.2F, -8.9F, -29.42F, 3.7F, 2.0F, 0.62F, CubeDeformation.NONE)
            .texOffs(138, 87).addBox(-3.4F, -6.6F, -29.75F, 6.8F, 3.8F, 0.3F, NWEDU)
            .texOffs(240, 100).addBox(-3.0F, -6.2F, -29.95F, 6.0F, 3.0F, 0.4F, NWEDU)
            .texOffs(164, 92).addBox(-9.6F, -5.4F, 28.4F, 19.2F, 2.1F, 1.35F, CubeDeformation.NONE)
            .texOffs(153, 87).addBox(-3.4F, -10.9F, 29.45F, 6.8F, 3.8F, 0.3F, CubeDeformation.NONE)
            .texOffs(0, 101).addBox(-3.0F, -10.5F, 29.55F, 6.0F, 3.0F, 0.4F, SWEDU)
            .texOffs(203, 52).addBox(-10.9F, -13.0F, -12.0F, 21.8F, 9.0F, 0.6F, NSWEU)
            .texOffs(45, 71).addBox(-10.9F, -14.6F, -14.2F, 21.8F, 1.2F, 4.4F, CubeDeformation.NONE)
            .texOffs(113, 77).addBox(-10.9F, -13.4F, -13.0F, 21.8F, 2.2F, 2.8F, NSWE)
            .texOffs(32, 92).addBox(-10.9F, -11.2F, -13.0F, 21.8F, 1.6F, 2.0F, NSU)
            .texOffs(86, 83).addBox(3.0F, -15.6F, -12.2F, 6.0F, 1.6F, 2.7F, NSWED)
            .texOffs(175, 62).addBox(-10.1F, -5.6F, 5.3F, 20.2F, 1.6F, 5.9F, NSWD)
            .texOffs(84, 62).addBox(-10.9F, -14.2F, 13.6F, 21.8F, 1.0F, 7.4F, CubeDeformation.NONE)
            .texOffs(209, 77).addBox(-9.2F, -29.6F, 1.6F, 18.4F, 0.7F, 3.8F, CubeDeformation.NONE)
            .texOffs(163, 77).addBox(-9.5F, -31.7F, 1.6F, 19.0F, 0.3F, 3.8F, CubeDeformation.NONE)
            .texOffs(0, 63).addBox(-10.2F, -13.0F, 2.4F, 20.4F, 7.0F, 0.4F, NSWED)
            .texOffs(38, 16).addBox(-10.2F, -25.0F, 2.4F, 20.4F, 12.0F, 0.3F, NSWED), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(99, 0).addBox(-17.6433F, -9.6424F, 0.0F, 35.0375F, 14.7378F, 0.0F, N), PartPose.offsetAndRotation(10.9289F, -17.7619F, 3.4333F, 1.5708F, -1.524F, -1.7301F));
        trim.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(170, 0).addBox(-17.3942F, -9.6424F, 0.0F, 35.0375F, 14.7378F, 0.0F, N), PartPose.offsetAndRotation(-10.9289F, -17.7619F, 3.4333F, 1.5708F, 1.524F, 1.7301F));
        trim.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(229, 29).addBox(-8.2F, -5.7731F, 0.0F, 13.4F, 11.5463F, 0.0F, N), PartPose.offsetAndRotation(10.8436F, -19.8683F, -3.8F, -0.1594F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(75, 30).addBox(-5.2F, -5.7731F, 0.0F, 13.4F, 11.5463F, 0.0F, N), PartPose.offsetAndRotation(-10.8436F, -19.8683F, -3.8F, -0.1594F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(102, 30).addBox(-6.2F, -5.2667F, 0.0F, 11.0F, 11.5463F, 0.0F, N), PartPose.offsetAndRotation(10.7632F, -20.3683F, 9.2F, -0.1594F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(0, 32).addBox(-4.8F, -5.2667F, 0.0F, 11.0F, 11.5463F, 0.0F, N), PartPose.offsetAndRotation(-10.7632F, -20.3683F, 9.2F, -0.1594F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(38, 0).addBox(-11.35F, -7.8735F, 0.0F, 22.7F, 15.7471F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -19.8936F, -10.1941F, -0.4892F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(99, 15).addBox(-11.0929F, -7.2824F, 0.0F, 22.1857F, 14.5647F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -20.6857F, 16.9987F, 2.5764F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-9.4F, -9.2F, 0.0F, 18.8F, 18.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -26.65F, 3.3F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(249, 87).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSWDU), PartPose.offsetAndRotation(10.65F, -5.0F, -18.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(249, 87).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSD), PartPose.offsetAndRotation(10.65F, -5.0F, -18.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(249, 87).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSD), PartPose.offsetAndRotation(10.65F, -5.0F, -18.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(249, 87).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSD), PartPose.offsetAndRotation(10.65F, -5.0F, -18.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(249, 87).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSD), PartPose.offsetAndRotation(10.65F, -5.0F, -18.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(249, 87).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSD), PartPose.offsetAndRotation(10.65F, -5.0F, -18.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(249, 87).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSD), PartPose.offsetAndRotation(10.65F, -5.0F, -18.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(249, 87).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSEDU), PartPose.offsetAndRotation(10.65F, -5.0F, -18.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(0, 19).addBox(-6.2F, -6.2F, 0.0F, 12.4F, 12.4F, 0.0F, N), PartPose.offsetAndRotation(8.6F, -5.0F, -18.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(249, 87).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSWDU), PartPose.offsetAndRotation(-10.65F, -5.0F, -18.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(249, 87).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, SU), PartPose.offsetAndRotation(-10.65F, -5.0F, -18.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(249, 87).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSU), PartPose.offsetAndRotation(-10.65F, -5.0F, -18.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(249, 87).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSU), PartPose.offsetAndRotation(-10.65F, -5.0F, -18.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(249, 87).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSU), PartPose.offsetAndRotation(-10.65F, -5.0F, -18.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(249, 87).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSU), PartPose.offsetAndRotation(-10.65F, -5.0F, -18.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(249, 87).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSU), PartPose.offsetAndRotation(-10.65F, -5.0F, -18.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(249, 87).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSEDU), PartPose.offsetAndRotation(-10.65F, -5.0F, -18.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(25, 29).addBox(-6.2F, -6.2F, 0.0F, 12.4F, 12.4F, 0.0F, N), PartPose.offsetAndRotation(-8.6F, -5.0F, -18.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(249, 87).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSWDU), PartPose.offsetAndRotation(10.65F, -5.0F, 18.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(249, 87).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSD), PartPose.offsetAndRotation(10.65F, -5.0F, 18.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(249, 87).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSD), PartPose.offsetAndRotation(10.65F, -5.0F, 18.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(249, 87).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSD), PartPose.offsetAndRotation(10.65F, -5.0F, 18.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(249, 87).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSD), PartPose.offsetAndRotation(10.65F, -5.0F, 18.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(249, 87).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, SD), PartPose.offsetAndRotation(10.65F, -5.0F, 18.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(249, 87).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSD), PartPose.offsetAndRotation(10.65F, -5.0F, 18.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(249, 87).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSEDU), PartPose.offsetAndRotation(10.65F, -5.0F, 18.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(50, 29).addBox(-6.2F, -6.2F, 0.0F, 12.4F, 12.4F, 0.0F, N), PartPose.offsetAndRotation(8.6F, -5.0F, 18.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(249, 87).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSWDU), PartPose.offsetAndRotation(-10.65F, -5.0F, 18.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(249, 87).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSU), PartPose.offsetAndRotation(-10.65F, -5.0F, 18.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(249, 87).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSU), PartPose.offsetAndRotation(-10.65F, -5.0F, 18.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(249, 87).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSU), PartPose.offsetAndRotation(-10.65F, -5.0F, 18.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(249, 87).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSU), PartPose.offsetAndRotation(-10.65F, -5.0F, 18.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(249, 87).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, SU), PartPose.offsetAndRotation(-10.65F, -5.0F, 18.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(249, 87).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSU), PartPose.offsetAndRotation(-10.65F, -5.0F, 18.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(249, 87).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSEDU), PartPose.offsetAndRotation(-10.65F, -5.0F, 18.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(144, 29).addBox(-6.2F, -6.2F, 0.0F, 12.4F, 12.4F, 0.0F, N), PartPose.offsetAndRotation(-8.6F, -5.0F, 18.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(16, 88).addBox(-1.0F, -1.85F, -0.3F, 2.0F, 3.7F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-11.0F, -2.6F, -27.35F, -1.5708F, 0.5585F, 0.0F));
        trim.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(22, 88).addBox(-1.0F, -1.85F, -0.3F, 2.0F, 3.7F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.0F, -2.6F, -27.35F, -1.5708F, -0.5585F, 0.0F));
        trim.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(249, 113).addBox(-1.2994F, -0.9875F, 0.0F, 2.6914F, 2.0052F, 0.0F, N), PartPose.offsetAndRotation(10.9302F, -8.0046F, -28.4145F, 0.0569F, -0.6317F, -0.2584F));
        trim.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(0, 114).addBox(-1.3919F, -0.9875F, 0.0F, 2.6914F, 2.0052F, 0.0F, N), PartPose.offsetAndRotation(-10.9302F, -8.0046F, -28.4145F, 0.0569F, 0.6317F, 0.2584F));
        trim.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(193, 130).addBox(-1.6462F, -0.7633F, 0.0F, 3.3096F, 1.5995F, 0.0F, N), PartPose.offsetAndRotation(12.2888F, -8.9423F, -26.3239F, 0.7633F, -1.1455F, -0.946F));
        trim.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(200, 130).addBox(-1.6634F, -0.7633F, 0.0F, 3.3096F, 1.5995F, 0.0F, N), PartPose.offsetAndRotation(-12.2888F, -8.9423F, -26.3239F, 0.7633F, 1.1455F, 0.946F));
        trim.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(79, 114).addBox(28.2F, -4.8F, -3.8F, 1.8F, 1.9F, 0.4F, CubeDeformation.NONE)
            .texOffs(84, 114).addBox(28.2F, -4.8F, -1.4F, 1.8F, 1.9F, 0.4F, CubeDeformation.NONE)
            .texOffs(89, 114).addBox(28.2F, -4.8F, 1.0F, 1.8F, 1.9F, 0.4F, CubeDeformation.NONE)
            .texOffs(94, 114).addBox(28.2F, -4.8F, 3.4F, 1.8F, 1.9F, 0.4F, CubeDeformation.NONE)
            .texOffs(184, 100).addBox(-6.2F, -7.55F, -9.3F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(198, 100).addBox(-6.2F, -7.55F, -3.7F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(212, 100).addBox(-6.2F, -7.55F, 2.7F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(226, 100).addBox(-6.2F, -7.55F, 8.3F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(132, 42).addBox(-11.0F, -13.6F, 10.45F, 12.4F, 9.0F, 0.5F, NSEDU)
            .texOffs(132, 52).addBox(-11.0F, -13.6F, -10.95F, 12.4F, 9.0F, 0.5F, CubeDeformation.NONE)
            .texOffs(12, 114).addBox(-9.8F, -7.8F, 10.25F, 2.4F, 2.4F, 0.3F, NED)
            .texOffs(18, 114).addBox(-9.8F, -7.8F, -10.55F, 2.4F, 2.4F, 0.3F, SED)
            .texOffs(0, 44).addBox(3.0F, -13.6F, 10.45F, 10.4F, 9.0F, 0.5F, CubeDeformation.NONE)
            .texOffs(22, 53).addBox(3.0F, -13.6F, -10.95F, 10.4F, 9.0F, 0.5F, CubeDeformation.NONE)
            .texOffs(24, 114).addBox(4.2F, -7.8F, 10.25F, 2.4F, 2.4F, 0.3F, NWED)
            .texOffs(30, 114).addBox(4.2F, -7.8F, -10.55F, 2.4F, 2.4F, 0.3F, SED)
            .texOffs(36, 114).addBox(2.6F, -29.2F, 8.6F, 1.8F, 1.6F, 0.8F, CubeDeformation.NONE)
            .texOffs(42, 114).addBox(2.6F, -29.2F, -9.4F, 1.8F, 1.6F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(153, 134).addBox(-1.15F, -0.75F, 0.7F, 2.3F, 1.5F, 0.12F, SWEDU), PartPose.offsetAndRotation(-15.1F, -14.3F, -10.8F, 0.0F, 0.1571F, 0.0F));
        trim.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(158, 134).addBox(-1.15F, -0.75F, 0.7F, 2.3F, 1.5F, 0.12F, SWEDU), PartPose.offsetAndRotation(15.1F, -14.3F, -10.8F, 0.0F, -0.1571F, 0.0F));
        trim.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(144, 15).addBox(0.0F, -1.25F, -4.0F, 10.9F, 12.65F, 0.6F, NSEU)
            .texOffs(167, 15).addBox(0.0F, -14.0F, -4.0F, 10.9F, 12.75F, 0.6F, NSED)
            .texOffs(190, 15).addBox(-10.9F, -1.25F, -4.0F, 10.9F, 12.65F, 0.6F, NSWU)
            .texOffs(213, 15).addBox(-10.9F, -14.0F, -4.0F, 10.9F, 12.75F, 0.6F, NSWD)
            .texOffs(84, 0).addBox(-1.9F, -3.0F, -7.2F, 3.8F, 12.5F, 3.2F, NWED)
            .texOffs(27, 71).addBox(-1.7F, -3.0F, -8.5F, 3.4F, 5.5F, 1.3F, NWEDU)
            .texOffs(109, 114).addBox(-0.9F, 4.5F, -7.5F, 1.8F, 2.0F, 0.4F, NWEDU)
            .texOffs(223, 70).addBox(3.0F, 0.3F, -5.4F, 6.0F, 5.2F, 1.4F, W)
            .texOffs(164, 53).addBox(3.5867F, -11.2F, -7.0F, 6.6933F, 6.7F, 1.6F, NWD)
            .texOffs(181, 53).addBox(-3.3467F, -11.2F, -7.0F, 6.6933F, 6.7F, 1.6F, NWED)
            .texOffs(0, 54).addBox(-10.28F, -11.2F, -7.0F, 6.6933F, 6.7F, 1.6F, NEDU)
            .texOffs(230, 87).addBox(-1.7F, -5.2F, -31.2F, 3.4F, 3.4F, 1.6F, NWEDU)
            .texOffs(142, 104).addBox(-4.8F, 4.0F, -12.0F, 3.6F, 2.6F, 0.4F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(6, 114).addBox(5.0F, -14.0F, -8.55F, 2.0F, 1.6F, 0.75F, SWED), PartPose.offsetAndRotation(0.0F, -4.7022F, 4.8103F, 0.4363F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(143, 62).addBox(-3.2F, -3.35F, -0.7F, 6.4F, 6.7F, 1.4F, NWEU), PartPose.offsetAndRotation(6.0F, -6.1F, -3.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(236, 15).addBox(2.9F, -17.5F, -0.7F, 6.2F, 11.1F, 1.4F, NSWED)
            .texOffs(248, 41).addBox(8.3F, -15.5F, -1.5F, 1.0F, 7.9F, 2.0F, NWED)
            .texOffs(158, 42).addBox(2.7F, -15.5F, -1.5F, 1.0F, 7.9F, 2.0F, NSWED)
            .texOffs(243, 82).addBox(3.9F, -21.8F, -0.9F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE)
            .texOffs(80, 16).addBox(-9.1F, -17.5F, -0.7F, 6.2F, 11.1F, 1.4F, NSWED)
            .texOffs(248, 51).addBox(-3.7F, -15.5F, -1.5F, 1.0F, 7.9F, 2.0F, NSWED)
            .texOffs(158, 52).addBox(-9.3F, -15.5F, -1.5F, 1.0F, 7.9F, 2.0F, NWED)
            .texOffs(196, 87).addBox(-8.1F, -21.8F, -0.9F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -0.0983F, -1.335F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(159, 62).addBox(-3.2F, -3.35F, -0.7F, 6.4F, 6.7F, 1.4F, NWEU), PartPose.offsetAndRotation(-6.0F, -6.1F, -3.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(124, 30).addBox(3.5867F, -16.5F, 10.2F, 6.6933F, 10.1F, 1.5F, CubeDeformation.NONE)
            .texOffs(169, 41).addBox(-3.3467F, -16.5F, 10.2F, 6.6933F, 10.1F, 1.5F, CubeDeformation.NONE)
            .texOffs(186, 41).addBox(-10.28F, -16.5F, 10.2F, 6.6933F, 10.1F, 1.5F, NSWED)
            .texOffs(24, 104).addBox(4.3F, -19.1F, 10.3F, 3.8F, 2.6F, 1.2F, NSWED)
            .texOffs(35, 104).addBox(-8.1F, -19.1F, 10.3F, 3.8F, 2.6F, 1.2F, NSWED), PartPose.offsetAndRotation(0.0F, -2.3853F, -1.0946F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(23, 111).addBox(-3.0F, -0.175F, -1.2F, 6.0F, 0.35F, 2.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(-5.6F, -26.375F, -5.8F, -0.1396F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(40, 111).addBox(-3.0F, -0.175F, -1.2F, 6.0F, 0.35F, 2.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(5.6F, -26.375F, -5.8F, -0.1396F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(170, 96).addBox(-6.5F, -1.954F, 0.0F, 13.0F, 3.9079F, 0.0F, N), PartPose.offsetAndRotation(12.948F, -6.2458F, -5.4F, 0.0624F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(196, 96).addBox(-6.5F, -1.954F, 0.0F, 13.0F, 3.9079F, 0.0F, N), PartPose.offsetAndRotation(-12.948F, -6.2458F, -5.4F, 0.0624F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(64, 96).addBox(-6.5001F, -1.8574F, 0.0F, 13.0002F, 3.7152F, 0.0F, N), PartPose.offsetAndRotation(12.9021F, -10.0565F, -5.4F, -0.0904F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(91, 96).addBox(-6.5001F, -1.8574F, 0.0F, 13.0002F, 3.7152F, 0.0F, N), PartPose.offsetAndRotation(-12.9021F, -10.0565F, -5.4F, -0.0904F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(48, 100).addBox(-4.45F, -1.954F, 0.0F, 8.9F, 3.9079F, 0.0F, N), PartPose.offsetAndRotation(12.948F, -6.2458F, 6.55F, 0.0624F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(66, 100).addBox(-4.45F, -1.954F, 0.0F, 8.9F, 3.9079F, 0.0F, N), PartPose.offsetAndRotation(-12.948F, -6.2458F, 6.55F, 0.0624F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(84, 100).addBox(-4.4501F, -1.8571F, 0.0F, 8.9002F, 3.7144F, 0.0F, N), PartPose.offsetAndRotation(12.9061F, -10.0563F, 6.55F, -0.0882F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(102, 100).addBox(-4.4501F, -1.8571F, 0.0F, 8.9002F, 3.7144F, 0.0F, N), PartPose.offsetAndRotation(-12.9061F, -10.0563F, 6.55F, -0.0882F, 1.5708F, 0.0F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(28, 121).addBox(-6.1F, -9.4F, -29.75F, 12.2F, 0.5F, 1.15F, CubeDeformation.NONE)
            .texOffs(26, 123).addBox(-5.9F, -6.65F, -29.7F, 11.8F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(171, 104).addBox(-6.0F, -9.2F, -29.7F, 0.5F, 2.8F, 1.1F, NSW)
            .texOffs(175, 104).addBox(5.5F, -9.2F, -29.7F, 0.5F, 2.8F, 1.1F, NSWE)
            .texOffs(52, 123).addBox(-5.6F, -8.0F, -29.62F, 11.2F, 0.3F, 0.82F, NDU)
            .texOffs(243, 113).addBox(-0.9F, -8.6F, -29.95F, 1.8F, 1.4F, 0.75F, NWEDU)
            .texOffs(234, 134).addBox(-3.2F, -12.75F, -14.9F, 0.6F, 0.55F, 0.6F, CubeDeformation.NONE)
            .texOffs(237, 134).addBox(2.6F, -12.75F, -14.9F, 0.6F, 0.55F, 0.6F, CubeDeformation.NONE)
            .texOffs(150, 116).addBox(-11.0F, -13.05F, -14.6F, 22.0F, 0.45F, 1.4F, NWEDU)
            .texOffs(161, 111).addBox(-8.8F, -4.9F, 29.2F, 3.2F, 1.4F, 0.8F, SWEDU)
            .texOffs(169, 111).addBox(5.6F, -4.9F, 29.2F, 3.2F, 1.4F, 0.8F, SWEDU)
            .texOffs(207, 130).addBox(-8.45F, -4.6F, 29.4F, 2.5F, 0.8F, 0.65F, SE)
            .texOffs(214, 130).addBox(5.95F, -4.6F, 29.4F, 2.5F, 0.8F, 0.65F, SE)
            .texOffs(166, 128).addBox(-10.3F, -9.6F, 28.9F, 4.4F, 0.3F, 0.7F, NSWEU)
            .texOffs(177, 128).addBox(5.9F, -9.6F, 28.9F, 4.4F, 0.3F, 0.7F, NSWEU)
            .texOffs(36, 133).addBox(-9.9F, -11.9F, 29.2F, 1.9F, 1.0F, 0.64F, SWEDU)
            .texOffs(42, 133).addBox(8.0F, -11.9F, 29.2F, 1.9F, 1.0F, 0.64F, SWEDU)
            .texOffs(77, 123).addBox(-5.8F, -12.4F, 29.3F, 11.6F, 0.5F, 0.55F, CubeDeformation.NONE)
            .texOffs(138, 134).addBox(-0.8F, -11.7F, 29.3F, 1.6F, 0.9F, 0.45F, CubeDeformation.NONE)
            .texOffs(151, 104).addBox(12.74F, -11.15F, -0.9F, 0.08F, 1.1F, 2.0F, CubeDeformation.NONE)
            .texOffs(156, 104).addBox(-12.86F, -11.15F, -0.9F, 0.08F, 1.1F, 2.0F, CubeDeformation.NONE)
            .texOffs(161, 104).addBox(12.74F, -11.35F, 10.3F, 0.08F, 1.1F, 2.0F, CubeDeformation.NONE)
            .texOffs(166, 104).addBox(-12.86F, -11.35F, 10.3F, 0.08F, 1.1F, 2.0F, CubeDeformation.NONE)
            .texOffs(57, 136).addBox(-10.9F, -13.0F, -10.3F, 21.8F, 0.4F, 0.22F, SWED)
            .texOffs(60, 133).addBox(8.4F, -12.75F, -10.3F, 2.2F, 1.1F, 0.35F, SD)
            .texOffs(66, 133).addBox(-10.6F, -12.75F, -10.3F, 2.2F, 1.1F, 0.35F, SED)
            .texOffs(72, 133).addBox(-4.7F, -12.75F, -10.3F, 2.2F, 1.1F, 0.35F, SWED)
            .texOffs(188, 128).addBox(-8.6F, -11.1F, -11.1F, 5.2F, 1.2F, 0.3F, SWE)
            .texOffs(173, 134).addBox(0.2F, -7.32F, -4.1F, 1.2F, 0.14F, 1.2F, NSWED)
            .texOffs(178, 134).addBox(-1.4F, -7.32F, -4.1F, 1.2F, 0.14F, 1.2F, NSWED)
            .texOffs(114, 114).addBox(-10.55F, -11.7F, -8.2F, 0.5F, 0.5F, 1.6F, NSED)
            .texOffs(119, 114).addBox(10.05F, -11.7F, -8.2F, 0.5F, 0.5F, 1.6F, NSWD)
            .texOffs(124, 114).addBox(-10.55F, -11.7F, 4.8F, 0.5F, 0.5F, 1.6F, NSED)
            .texOffs(129, 114).addBox(10.05F, -11.7F, 4.8F, 0.5F, 0.5F, 1.6F, NSWD)
            .texOffs(76, 63).addBox(4.1F, -9.8F, -31.6F, 1.0F, 7.0F, 1.0F, CubeDeformation.NONE)
            .texOffs(138, 114).addBox(4.3F, -4.6F, -30.6F, 0.6F, 1.2F, 1.2F, WEDU)
            .texOffs(37, 71).addBox(3.98F, -9.2F, -31.85F, 1.24F, 6.0F, 0.3F, CubeDeformation.NONE)
            .texOffs(80, 63).addBox(-5.1F, -9.8F, -31.6F, 1.0F, 7.0F, 1.0F, CubeDeformation.NONE)
            .texOffs(142, 114).addBox(-4.9F, -4.6F, -30.6F, 0.6F, 1.2F, 1.2F, WEDU)
            .texOffs(41, 71).addBox(-5.22F, -9.2F, -31.85F, 1.24F, 6.0F, 0.3F, CubeDeformation.NONE)
            .texOffs(82, 125).addBox(-4.2F, -4.2F, -31.4F, 8.4F, 0.8F, 0.6F, NSDU)
            .texOffs(100, 126).addBox(-4.2F, -9.4F, -31.4F, 8.4F, 0.8F, 0.6F, NSDU)
            .texOffs(28, 127).addBox(4.8F, -6.6F, -31.3F, 5.8F, 0.7F, 0.6F, NSEDU)
            .texOffs(41, 127).addBox(-10.6F, -6.6F, -31.3F, 5.8F, 0.7F, 0.6F, NSWDU)
            .texOffs(219, 134).addBox(4.6F, -15.1F, 25.0F, 0.8F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(223, 134).addBox(-0.9F, -15.1F, 25.0F, 0.8F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(227, 134).addBox(-6.4F, -15.1F, 25.0F, 0.8F, 0.7F, 0.8F, CubeDeformation.NONE), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(222, 120).addBox(-6.5061F, -0.56F, -0.36F, 13.0122F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(10.8523F, -19.6881F, -8.6637F, 1.2354F, 0.4792F, 1.4114F));
        trim_detail.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(0, 121).addBox(-6.5061F, -0.56F, -0.36F, 13.0122F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.8523F, -19.6881F, -8.6637F, 1.9062F, 0.4792F, 1.7301F));
        trim_detail.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(219, 128).addBox(-1.9042F, -0.56F, -0.36F, 3.8085F, 1.12F, 0.72F, NSWEU), PartPose.offsetAndRotation(10.1973F, -23.7637F, 12.6778F, -1.8678F, 0.5529F, -1.7301F));
        trim_detail.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(229, 128).addBox(-1.9042F, -0.56F, -0.36F, 3.8085F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.1973F, -23.7637F, 12.6778F, -1.2738F, 0.5529F, -1.4114F));
        trim_detail.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(79, 117).addBox(-7.9523F, -0.42F, -0.3F, 15.9047F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(10.4406F, -19.8548F, -9.95F, 1.2382F, 0.4839F, 1.4114F));
        trim_detail.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(113, 117).addBox(-7.9524F, -0.42F, -0.3F, 15.9047F, 0.84F, 0.6F, SWEDU), PartPose.offsetAndRotation(-10.4406F, -19.8548F, -9.95F, 1.9034F, 0.4839F, 1.7301F));
        trim_detail.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(98, 119).addBox(-7.3491F, -0.42F, -0.3F, 14.6982F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(10.3121F, -20.6548F, 16.75F, -1.2767F, -0.5594F, 1.4114F));
        trim_detail.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(129, 120).addBox(-7.3491F, -0.42F, -0.3F, 14.6982F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.3121F, -20.6548F, 16.75F, -1.8649F, -0.5594F, 1.7301F));
        trim_detail.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(202, 124).addBox(-5.9758F, -0.7F, 0.0F, 11.9514F, 1.4F, 0.0F, N), PartPose.offsetAndRotation(11.1596F, -19.919F, 2.2F, -1.5708F, 0.0F, 1.4114F));
        trim_detail.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(226, 124).addBox(-5.9757F, -0.7F, 0.0F, 11.9514F, 1.4F, 0.0F, N), PartPose.offsetAndRotation(-11.1596F, -19.919F, 2.2F, 1.5708F, 0.0F, 1.7301F));
        trim_detail.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(147, 118).addBox(-7.9523F, -0.24F, -0.5F, 15.9047F, 0.48F, 1.0F, NWEDU), PartPose.offsetAndRotation(9.833F, -19.95F, -10.3F, 1.2382F, 0.4839F, 1.4114F));
        trim_detail.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(215, 118).addBox(-7.9524F, -0.24F, -0.5F, 15.9047F, 0.48F, 1.0F, SWEDU), PartPose.offsetAndRotation(-9.833F, -19.95F, -10.3F, 1.9034F, 0.4839F, 1.7301F));
        trim_detail.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(34, 119).addBox(-7.3491F, -0.24F, -0.5F, 14.6982F, 0.48F, 1.0F, SWEDU), PartPose.offsetAndRotation(9.7045F, -20.75F, 17.1F, -1.2767F, -0.5594F, 1.4114F));
        trim_detail.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(66, 119).addBox(-7.3491F, -0.24F, -0.5F, 14.6982F, 0.48F, 1.0F, NWEDU), PartPose.offsetAndRotation(-9.7045F, -20.75F, 17.1F, -1.8649F, -0.5594F, 1.7301F));
        trim_detail.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(2, 135).addBox(-13.5F, -0.22F, -0.22F, 27.0F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(12.1041F, -13.9159F, 0.9F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(2, 136).addBox(-13.5F, -0.22F, -0.22F, 27.0F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(-12.1041F, -13.9159F, 0.9F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(224, 136).addBox(-6.7769F, -0.2F, -0.2F, 13.5539F, 0.4F, 0.4F, SWD), PartPose.offsetAndRotation(11.0824F, -19.9579F, -9.3F, 1.2329F, 0.4751F, 1.4114F));
        trim_detail.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(38, 137).addBox(-9.2F, -0.2F, -0.2F, 18.4F, 0.4F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(10.1262F, -25.9079F, 3.0F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(230, 137).addBox(-2.086F, -0.2F, -0.2F, 4.1721F, 0.4F, 0.4F, SD), PartPose.offsetAndRotation(10.4074F, -24.1579F, 13.3F, -1.8666F, 0.5554F, -1.7301F));
        trim_detail.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(161, 137).addBox(-4.2539F, -0.2F, -0.2F, 8.5078F, 0.4F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.3637F, -18.2079F, 14.4F, -1.5708F, 0.0F, -1.7301F));
        trim_detail.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(114, 137).addBox(-6.7769F, -0.2F, -0.2F, 13.5539F, 0.4F, 0.4F, NWD), PartPose.offsetAndRotation(-11.0824F, -19.9579F, -9.3F, 1.9087F, 0.4751F, 1.7301F));
        trim_detail.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(76, 137).addBox(-9.2F, -0.2F, -0.2F, 18.4F, 0.4F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.1262F, -25.9079F, 3.0F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(240, 137).addBox(-2.0861F, -0.2F, -0.2F, 4.1721F, 0.4F, 0.4F, NSED), PartPose.offsetAndRotation(-10.4074F, -24.1579F, 13.3F, -1.275F, 0.5554F, -1.4114F));
        trim_detail.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(179, 137).addBox(-4.2538F, -0.2F, -0.2F, 8.5078F, 0.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-11.3637F, -18.2079F, 14.4F, -1.5708F, 0.0F, -1.4114F));
        trim_detail.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(250, 137).addBox(-1.4759F, -0.2518F, 0.0F, 2.9535F, 0.5291F, 0.0F, N), PartPose.offsetAndRotation(12.4206F, -7.8862F, -26.3239F, 0.6996F, -1.1705F, -0.8285F));
        trim_detail.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(94, 138).addBox(-1.4776F, -0.2518F, 0.0F, 2.9535F, 0.5291F, 0.0F, N), PartPose.offsetAndRotation(-12.4206F, -7.8862F, -26.3239F, 0.6996F, 1.1705F, 0.8285F));
        trim_detail.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(143, 134).addBox(-0.8F, -0.3F, -0.25F, 1.6F, 0.6F, 0.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.2F, -6.3F, 29.45F, 0.0F, -0.3491F, 0.0F));
        trim_detail.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(148, 134).addBox(-0.8F, -0.3F, -0.25F, 1.6F, 0.6F, 0.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(10.2F, -6.3F, 29.45F, 0.0F, 0.3491F, 0.0F));
        trim_detail.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(102, 124).addBox(-11.6F, -3.5F, 12.55F, 11.6F, 1.1F, 0.6F, NSWDU)
            .texOffs(127, 124).addBox(0.0F, -3.5F, 12.55F, 11.6F, 1.1F, 0.6F, NSEDU)
            .texOffs(152, 124).addBox(-11.6F, -3.5F, -13.15F, 11.6F, 1.1F, 0.6F, NSWDU)
            .texOffs(177, 124).addBox(0.0F, -3.5F, -13.15F, 11.6F, 1.1F, 0.6F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(221, 130).addBox(-1.032F, -0.35F, -0.55F, 2.064F, 0.7F, 1.1F, NSDU), PartPose.offsetAndRotation(-13.0F, -13.65F, -10.75F, 0.0121F, 0.0485F, 0.245F));
        trim_detail.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(228, 130).addBox(-1.032F, -0.35F, -0.55F, 2.064F, 0.7F, 1.1F, NSEDU), PartPose.offsetAndRotation(13.0F, -13.65F, -10.75F, 3.1295F, 0.0485F, 2.8966F));
        trim_detail.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(163, 134).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -13.2F, -8.2F, 0.4174F, -0.131F, 0.2864F));
        trim_detail.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(163, 134).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(6.0F, -13.2F, -8.2F, 0.2675F, -0.3489F, 0.8951F));
        trim_detail.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(163, 134).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(6.0F, -13.2F, -8.2F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(163, 134).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(6.0F, -13.2F, -8.2F, -0.2675F, -0.3489F, 2.2465F));
        trim_detail.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(163, 134).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, SU), PartPose.offsetAndRotation(6.0F, -13.2F, -8.2F, -0.4174F, -0.131F, 2.8552F));
        trim_detail.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(163, 134).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, SDU), PartPose.offsetAndRotation(6.0F, -13.2F, -8.2F, -0.4174F, 0.131F, -2.8552F));
    }

    private static void trim2(PartDefinition root) {
        PartDefinition trim_detail = root.getChild("trim").getChild("detail");
        PartDefinition trim = root.getChild("trim");
        trim_detail.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(163, 134).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -13.2F, -8.2F, -0.2675F, 0.3489F, -2.2465F));
        trim_detail.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(163, 134).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -13.2F, -8.2F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(163, 134).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -13.2F, -8.2F, 0.2675F, 0.3489F, -0.8951F));
        trim_detail.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(163, 134).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -13.2F, -8.2F, 0.4174F, 0.131F, -0.2864F));
        trim_detail.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(146, 114).addBox(5.65F, -15.8F, -8.32F, 0.7F, 2.2F, 0.24F, SWE), PartPose.offsetAndRotation(-7.2F, -22.1033F, -3.304F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(146, 114).addBox(5.65F, -15.8F, -8.32F, 0.7F, 2.2F, 0.24F, SE), PartPose.offsetAndRotation(19.2F, -11.2276F, 1.7674F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(146, 114).addBox(5.65F, -15.8F, -8.32F, 0.7F, 2.2F, 0.24F, NSWE), PartPose.offsetAndRotation(12.0F, -28.6287F, -6.3468F, -0.4363F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(239, 128).addBox(-12.2F, -13.7F, -6.5F, 3.7F, 1.0F, 1.0F, NSD), PartPose.offsetAndRotation(0.0F, -4.7022F, 4.8103F, 1.5708F, -1.1345F, -1.5708F));
        trim_detail.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(106, 138).addBox(6.4F, -13.35F, -9.8F, 2.0F, 0.25F, 0.3F, SEDU)
            .texOffs(111, 138).addBox(3.6F, -13.35F, -9.8F, 2.0F, 0.25F, 0.3F, SWD), PartPose.offsetAndRotation(0.0F, -4.7022F, 4.8103F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(240, 134).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(7.6F, -5.4F, -10.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(243, 134).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(6.0F, -5.4F, -10.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(246, 134).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(4.4F, -5.4F, -10.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(148, 114).addBox(-0.2F, -0.8F, -0.2F, 0.4F, 1.6F, 0.4F, NSWE), PartPose.offsetAndRotation(0.0F, -8.2F, -5.5F, 0.1745F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(168, 134).addBox(-0.55F, -0.5F, -0.5F, 1.1F, 1.0F, 1.0F, NSWED), PartPose.offsetAndRotation(0.0F, -9.3F, -5.6F, 0.1745F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(54, 127).addBox(3.7F, -18.2F, -0.5F, 4.6F, 0.7F, 1.1F, NSWED)
            .texOffs(249, 134).addBox(6.9F, -19.5F, -0.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(251, 134).addBox(4.7F, -19.5F, -0.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(254, 41).addBox(9.0F, -18.0F, 0.7F, 0.8F, 9.0F, 0.15F, CubeDeformation.NONE)
            .texOffs(66, 127).addBox(-8.3F, -18.2F, -0.5F, 4.6F, 0.7F, 1.1F, NSWED)
            .texOffs(253, 134).addBox(-5.1F, -19.5F, -0.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(0, 135).addBox(-7.3F, -19.5F, -0.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(164, 42).addBox(-9.8F, -18.0F, 0.7F, 0.8F, 9.0F, 0.15F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -0.0983F, -1.335F, -0.2094F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(250, 61).addBox(-10.55F, 1.8F, -10.0F, 1.2F, 6.6F, 0.8F, NEDU)
            .texOffs(64, 63).addBox(9.35F, 1.8F, -10.0F, 1.2F, 6.6F, 0.8F, NWDU)
            .texOffs(68, 63).addBox(-10.55F, -11.2F, -10.0F, 1.2F, 6.6F, 0.8F, NSEU)
            .texOffs(72, 63).addBox(9.35F, -11.2F, -10.0F, 1.2F, 6.6F, 0.8F, NWU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(54, 129).addBox(-2.0F, -0.65F, -0.2F, 4.0F, 1.3F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -25.25F, -7.4F, 0.1396F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(34, 138).addBox(-1.954F, -0.4F, 0.0F, 3.9079F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(12.948F, -6.2458F, 1.5F, 1.5708F, 0.0F, -1.5084F));
        trim_detail.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(42, 138).addBox(-1.9539F, -0.4F, 0.0F, 3.9079F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(-12.948F, -6.2458F, 1.5F, 1.5708F, 0.0F, 1.5084F));
        trim_detail.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(50, 138).addBox(-1.8572F, -0.4F, 0.0F, 3.7144F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(12.9044F, -10.0564F, 1.5F, -1.5705F, 0.0F, 1.4817F));
        trim_detail.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(58, 138).addBox(-1.8572F, -0.4F, 0.0F, 3.7144F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(-12.9044F, -10.0564F, 1.5F, -1.5705F, 0.0F, -1.4817F));
        trim_detail.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(140, 138).addBox(-0.7529F, -0.5F, 0.0F, 1.7065F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(12.8114F, -11.1561F, 11.5F, -1.5703F, 0.0F, 1.4834F));
        trim_detail.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(144, 138).addBox(-0.9536F, -0.5F, 0.0F, 1.7065F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(-12.8114F, -11.1561F, 11.5F, -1.5703F, 0.0F, -1.4834F));
        trim_detail.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(183, 134).addBox(-1.2454F, -0.792F, 0.0F, 2.3414F, 1.2113F, 0.0F, N), PartPose.offsetAndRotation(12.7937F, -11.456F, 12.9994F, 1.5491F, -1.1895F, -1.6366F));
        trim_detail.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(188, 134).addBox(-1.0961F, -0.792F, 0.0F, 2.3414F, 1.2113F, 0.0F, N), PartPose.offsetAndRotation(-12.7937F, -11.456F, 12.9994F, 1.5491F, 1.1895F, 1.6366F));
        trim_detail.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(100, 138).addBox(-1.0308F, -0.25F, -0.25F, 2.0616F, 0.5F, 0.5F, NSEDU), PartPose.offsetAndRotation(12.65F, -15.1F, -11.7F, -2.8288F, -0.5064F, 2.5536F));
        trim_detail.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(48, 114).addBox(-0.4971F, -1.2F, -0.8F, 0.9941F, 1.2F, 1.6F, NSD), PartPose.offsetAndRotation(13.8F, -16.2F, -12.6F, 0.0F, 0.0F, 0.3927F));
        trim_detail.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(48, 114).addBox(-0.4971F, -1.2F, -0.8F, 0.9941F, 1.2F, 1.6F, NSD), PartPose.offsetAndRotation(13.8F, -16.2F, -12.6F, 0.0F, 0.0F, 1.1781F));
        trim_detail.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(48, 114).addBox(-0.4971F, -1.2F, -0.8F, 0.9941F, 1.2F, 1.6F, NSD), PartPose.offsetAndRotation(13.8F, -16.2F, -12.6F, 0.0F, 0.0F, 1.9635F));
        trim_detail.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(48, 114).addBox(-0.4971F, -1.2F, -0.8F, 0.9941F, 1.2F, 1.6F, NSD), PartPose.offsetAndRotation(13.8F, -16.2F, -12.6F, 0.0F, 0.0F, 2.7489F));
        trim_detail.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(48, 114).addBox(-0.4971F, -1.2F, -0.8F, 0.9941F, 1.2F, 1.6F, NSD), PartPose.offsetAndRotation(13.8F, -16.2F, -12.6F, 0.0F, 0.0F, -2.7489F));
        trim_detail.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(48, 114).addBox(-0.4971F, -1.2F, -0.8F, 0.9941F, 1.2F, 1.6F, NSD), PartPose.offsetAndRotation(13.8F, -16.2F, -12.6F, 0.0F, 0.0F, -1.9635F));
        trim_detail.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(48, 114).addBox(-0.4971F, -1.2F, -0.8F, 0.9941F, 1.2F, 1.6F, NSD), PartPose.offsetAndRotation(13.8F, -16.2F, -12.6F, 0.0F, 0.0F, -1.1781F));
        trim_detail.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(48, 114).addBox(-0.4971F, -1.2F, -0.8F, 0.9941F, 1.2F, 1.6F, NSD), PartPose.offsetAndRotation(13.8F, -16.2F, -12.6F, 0.0F, 0.0F, -0.3927F));
        trim_detail.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(197, 137).addBox(-4.2921F, -0.12F, -0.12F, 8.5843F, 0.24F, 0.24F, NSWDU), PartPose.offsetAndRotation(5.0F, -18.85F, 26.0F, -1.5708F, 0.1402F, 1.5708F));
        trim_detail.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(215, 137).addBox(-3.625F, -0.12F, -0.12F, 7.25F, 0.24F, 0.24F, NSWDU), PartPose.offsetAndRotation(-0.5F, -18.175F, 26.0F, -1.5708F, 0.1663F, 1.5708F));
        trim_detail.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(142, 137).addBox(-4.4407F, -0.12F, -0.12F, 8.8814F, 0.24F, 0.24F, NSWDU), PartPose.offsetAndRotation(-6.0F, -19.0F, 26.0F, -1.5708F, 0.1355F, 1.5708F));
        PartDefinition axle_front = trim.addOrReplaceChild("axle_front", CubeListBuilder.create()
            .texOffs(146, 71).addBox(-1.6F, -6.5F, -19.5F, 3.2F, 3.0F, 3.0F, NSWEU)
            .texOffs(186, 130).addBox(6.3F, -6.0F, -18.8F, 1.6F, 0.4F, 1.6F, NSWU)
            .texOffs(186, 130).addBox(-7.9F, -6.0F, -18.8F, 1.6F, 0.4F, 1.6F, NSEU), PartPose.offset(0.0F, 0.0F, 0.0F));
        axle_front.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(186, 130).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(7.1F, -6.7F, -18.0F, 0.0F, -0.3491F, 0.0F));
        axle_front.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(186, 130).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(7.1F, -7.6F, -18.0F, 0.0F, -0.6981F, 0.0F));
        axle_front.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(186, 130).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(7.1F, -8.5F, -18.0F, 0.0F, -1.0472F, 0.0F));
        axle_front.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(186, 130).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-7.1F, -6.7F, -18.0F, 0.0F, -0.3491F, 0.0F));
        axle_front.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(186, 130).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-7.1F, -7.6F, -18.0F, 0.0F, -0.6981F, 0.0F));
        axle_front.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(186, 130).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-7.1F, -8.5F, -18.0F, 0.0F, -1.0472F, 0.0F));
        axle_front.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(219, 107).addBox(-8.6F, -5.6F, -18.6F, 17.2F, 1.2F, 1.2F, NSWEU), PartPose.ZERO);
        PartDefinition axle_rear = trim.addOrReplaceChild("axle_rear", CubeListBuilder.create()
            .texOffs(159, 71).addBox(-1.6F, -6.5F, 16.5F, 3.2F, 3.0F, 3.0F, NSWEU)
            .texOffs(186, 130).addBox(6.3F, -6.0F, 17.2F, 1.6F, 0.4F, 1.6F, NSWU)
            .texOffs(186, 130).addBox(-7.9F, -6.0F, 17.2F, 1.6F, 0.4F, 1.6F, NSEU), PartPose.offset(0.0F, 0.0F, 0.0F));
        axle_rear.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(186, 130).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(7.1F, -6.7F, 18.0F, 0.0F, -0.3491F, 0.0F));
        axle_rear.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(186, 130).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(7.1F, -7.6F, 18.0F, 0.0F, -0.6981F, 0.0F));
        axle_rear.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(186, 130).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, SWEU), PartPose.offsetAndRotation(7.1F, -8.5F, 18.0F, 0.0F, -1.0472F, 0.0F));
        axle_rear.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(186, 130).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-7.1F, -6.7F, 18.0F, 0.0F, -0.3491F, 0.0F));
        axle_rear.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(186, 130).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-7.1F, -7.6F, 18.0F, 0.0F, -0.6981F, 0.0F));
        axle_rear.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(186, 130).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-7.1F, -8.5F, 18.0F, 0.0F, -1.0472F, 0.0F));
        axle_rear.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(80, 108).addBox(-8.6F, -5.6F, 17.4F, 17.2F, 1.2F, 1.2F, NSWEU), PartPose.ZERO);
    }

    private static void wheelFl(PartDefinition root) {
        PartDefinition wheel_fl = root.addOrReplaceChild("wheel_fl", CubeListBuilder.create()
            .texOffs(134, 114).addBox(1.1F, -0.66F, -0.66F, 0.48F, 1.32F, 1.32F, NSEDU)
            .texOffs(148, 138).addBox(1.25F, -1.1411F, 0.5183F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(148, 138).addBox(1.25F, 0.1871F, 0.9499F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(148, 138).addBox(1.25F, 1.008F, -0.18F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(148, 138).addBox(1.25F, 0.1871F, -1.3099F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(148, 138).addBox(1.25F, -1.1411F, -0.8783F, 0.26F, 0.36F, 0.36F, NSEDU), PartPose.offset(11.3F, 19.0F, -18.0F));
        wheel_fl.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(44, 53).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(64, 53).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(1.07F, 0.0F, 0.0F, -3.1416F, -1.309F, 1.5708F));
        wheel_fl.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.07F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(1.07F, 0.0F, 0.0F, -3.1416F, -0.2618F, 1.5708F));
        wheel_fl.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(1.07F, 0.0F, 0.0F, -3.1416F, 0.2618F, 1.5708F));
        wheel_fl.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.07F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(1.07F, 0.0F, 0.0F, -3.1416F, 1.309F, 1.5708F));
        wheel_fl.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.07F, 0.0F, 0.0F, 0.0F, 1.309F, -1.5708F));
        wheel_fl.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.07F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(1.07F, 0.0F, 0.0F, 0.0F, 0.2618F, -1.5708F));
        wheel_fl.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(1.07F, 0.0F, 0.0F, 0.0F, -0.2618F, -1.5708F));
        wheel_fl.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(1.07F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(1.07F, 0.0F, 0.0F, 0.0F, -1.309F, -1.5708F));
        wheel_fl.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(0, 71).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(1.3F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(14, 71).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(0.2F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-0.38F, -0.462F, -0.462F, 0.4F, 0.924F, 0.924F, NSEDU), PartPose.offsetAndRotation(1.58F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelFr(PartDefinition root) {
        PartDefinition wheel_fr = root.addOrReplaceChild("wheel_fr", CubeListBuilder.create(), PartPose.offset(-11.3F, 19.0F, -18.0F));
        wheel_fr.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(44, 53).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(64, 53).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.07F, 0.0F, 0.0F, 0.0F, 1.309F, 1.5708F));
        wheel_fr.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.07F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r394", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.07F, 0.0F, 0.0F, 0.0F, 0.2618F, 1.5708F));
        wheel_fr.addOrReplaceChild("r395", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.07F, 0.0F, 0.0F, 0.0F, -0.2618F, 1.5708F));
        wheel_fr.addOrReplaceChild("r396", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.07F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r397", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.07F, 0.0F, 0.0F, 0.0F, -1.309F, 1.5708F));
        wheel_fr.addOrReplaceChild("r398", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.07F, 0.0F, 0.0F, 3.1416F, -1.309F, -1.5708F));
        wheel_fr.addOrReplaceChild("r399", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.07F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r400", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.07F, 0.0F, 0.0F, 3.1416F, -0.2618F, -1.5708F));
        wheel_fr.addOrReplaceChild("r401", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.07F, 0.0F, 0.0F, 3.1416F, 0.2618F, -1.5708F));
        wheel_fr.addOrReplaceChild("r402", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.07F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r403", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.07F, 0.0F, 0.0F, 3.1416F, 1.309F, -1.5708F));
        wheel_fr.addOrReplaceChild("r404", CubeListBuilder.create()
            .texOffs(0, 71).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(-1.3F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r405", CubeListBuilder.create()
            .texOffs(14, 71).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(-0.2F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r406", CubeListBuilder.create()
            .texOffs(134, 114).addBox(1.1F, -0.66F, -0.66F, 0.48F, 1.32F, 1.32F, NSEDU)
            .texOffs(148, 138).addBox(1.25F, -1.1411F, 0.5183F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(148, 138).addBox(1.25F, 0.1871F, 0.9499F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(148, 138).addBox(1.25F, 1.008F, -0.18F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(148, 138).addBox(1.25F, 0.1871F, -1.3099F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(148, 138).addBox(1.25F, -1.1411F, -0.8783F, 0.26F, 0.36F, 0.36F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r407", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-0.38F, -0.462F, -0.462F, 0.4F, 0.924F, 0.924F, NSEDU), PartPose.offsetAndRotation(-1.58F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
    }

    private static void wheelRl(PartDefinition root) {
        PartDefinition wheel_rl = root.addOrReplaceChild("wheel_rl", CubeListBuilder.create()
            .texOffs(134, 114).addBox(1.1F, -0.66F, -0.66F, 0.48F, 1.32F, 1.32F, NSEDU)
            .texOffs(148, 138).addBox(1.25F, -1.1411F, 0.5183F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(148, 138).addBox(1.25F, 0.1871F, 0.9499F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(148, 138).addBox(1.25F, 1.008F, -0.18F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(148, 138).addBox(1.25F, 0.1871F, -1.3099F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(148, 138).addBox(1.25F, -1.1411F, -0.8783F, 0.26F, 0.36F, 0.36F, NSEDU), PartPose.offset(11.3F, 19.0F, 18.0F));
        wheel_rl.addOrReplaceChild("r408", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r409", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r410", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r411", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r412", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r413", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r414", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r415", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r416", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r417", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r418", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r419", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r420", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r421", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r422", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r423", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r424", CubeListBuilder.create()
            .texOffs(44, 53).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r425", CubeListBuilder.create()
            .texOffs(64, 53).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r426", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(1.07F, 0.0F, 0.0F, -3.1416F, -1.309F, 1.5708F));
        wheel_rl.addOrReplaceChild("r427", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.07F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r428", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(1.07F, 0.0F, 0.0F, -3.1416F, -0.2618F, 1.5708F));
        wheel_rl.addOrReplaceChild("r429", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(1.07F, 0.0F, 0.0F, -3.1416F, 0.2618F, 1.5708F));
        wheel_rl.addOrReplaceChild("r430", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.07F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r431", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(1.07F, 0.0F, 0.0F, -3.1416F, 1.309F, 1.5708F));
        wheel_rl.addOrReplaceChild("r432", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.07F, 0.0F, 0.0F, 0.0F, 1.309F, -1.5708F));
        wheel_rl.addOrReplaceChild("r433", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.07F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r434", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(1.07F, 0.0F, 0.0F, 0.0F, 0.2618F, -1.5708F));
        wheel_rl.addOrReplaceChild("r435", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(1.07F, 0.0F, 0.0F, 0.0F, -0.2618F, -1.5708F));
        wheel_rl.addOrReplaceChild("r436", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(1.07F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r437", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(1.07F, 0.0F, 0.0F, 0.0F, -1.309F, -1.5708F));
        wheel_rl.addOrReplaceChild("r438", CubeListBuilder.create()
            .texOffs(0, 71).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(1.3F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r439", CubeListBuilder.create()
            .texOffs(14, 71).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(0.2F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r440", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-0.38F, -0.462F, -0.462F, 0.4F, 0.924F, 0.924F, NSEDU), PartPose.offsetAndRotation(1.58F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelRr(PartDefinition root) {
        PartDefinition wheel_rr = root.addOrReplaceChild("wheel_rr", CubeListBuilder.create(), PartPose.offset(-11.3F, 19.0F, 18.0F));
        wheel_rr.addOrReplaceChild("r441", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r442", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r443", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r444", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r445", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r446", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r447", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r448", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r449", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r450", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r451", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r452", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r453", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r454", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r455", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r456", CubeListBuilder.create()
            .texOffs(9, 88).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r457", CubeListBuilder.create()
            .texOffs(44, 53).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r458", CubeListBuilder.create()
            .texOffs(64, 53).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r459", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.07F, 0.0F, 0.0F, 0.0F, 1.309F, 1.5708F));
        wheel_rr.addOrReplaceChild("r460", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.07F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r461", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.07F, 0.0F, 0.0F, 0.0F, 0.2618F, 1.5708F));
        wheel_rr.addOrReplaceChild("r462", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.07F, 0.0F, 0.0F, 0.0F, -0.2618F, 1.5708F));
        wheel_rr.addOrReplaceChild("r463", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.07F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r464", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.07F, 0.0F, 0.0F, 0.0F, -1.309F, 1.5708F));
        wheel_rr.addOrReplaceChild("r465", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.07F, 0.0F, 0.0F, 3.1416F, -1.309F, -1.5708F));
        wheel_rr.addOrReplaceChild("r466", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.07F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r467", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.07F, 0.0F, 0.0F, 3.1416F, -0.2618F, -1.5708F));
        wheel_rr.addOrReplaceChild("r468", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.07F, 0.0F, 0.0F, 3.1416F, 0.2618F, -1.5708F));
        wheel_rr.addOrReplaceChild("r469", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.07F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r470", CubeListBuilder.create()
            .texOffs(54, 114).addBox(-0.8976F, -0.85F, -3.35F, 1.7953F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.07F, 0.0F, 0.0F, 3.1416F, 1.309F, -1.5708F));
        wheel_rr.addOrReplaceChild("r471", CubeListBuilder.create()
            .texOffs(0, 71).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(-1.3F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r472", CubeListBuilder.create()
            .texOffs(14, 71).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(-0.2F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r473", CubeListBuilder.create()
            .texOffs(134, 114).addBox(1.1F, -0.66F, -0.66F, 0.48F, 1.32F, 1.32F, NSEDU)
            .texOffs(148, 138).addBox(1.25F, -1.1411F, 0.5183F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(148, 138).addBox(1.25F, 0.1871F, 0.9499F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(148, 138).addBox(1.25F, 1.008F, -0.18F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(148, 138).addBox(1.25F, 0.1871F, -1.3099F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(148, 138).addBox(1.25F, -1.1411F, -0.8783F, 0.26F, 0.36F, 0.36F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r474", CubeListBuilder.create()
            .texOffs(231, 134).addBox(-0.38F, -0.462F, -0.462F, 0.4F, 0.924F, 0.924F, NSEDU), PartPose.offsetAndRotation(-1.58F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create()
            .texOffs(69, 114).addBox(-8.0F, -8.6F, -29.62F, 1.6F, 1.6F, 0.62F, NWEU)
            .texOffs(74, 114).addBox(6.4F, -8.6F, -29.62F, 1.6F, 1.6F, 0.62F, NWEU)
            .texOffs(86, 104).addBox(-10.2F, -12.0F, 29.0F, 4.2F, 2.4F, 0.72F, CubeDeformation.NONE)
            .texOffs(96, 104).addBox(6.0F, -12.0F, 29.0F, 4.2F, 2.4F, 0.72F, CubeDeformation.NONE)
            .texOffs(85, 111).addBox(3.4F, -15.3F, -9.85F, 5.2F, 2.4F, 0.4F, SWE)
            .texOffs(13, 101).addBox(-2.3F, -14.9F, -10.2F, 4.6F, 2.9F, 0.5F, NSWED)
            .texOffs(215, 134).addBox(13.0F, -17.0F, -13.5F, 1.6F, 1.6F, 0.15F, NWDU), PartPose.offset(0.0F, 24.0F, 0.0F));
        lights.addOrReplaceChild("r475", CubeListBuilder.create()
            .texOffs(12, 133).addBox(-1.2811F, -0.8148F, 0.0F, 2.6304F, 1.7432F, 0.0F, N), PartPose.offsetAndRotation(11.0827F, -8.1532F, -28.4605F, 0.1213F, -0.6294F, -0.3628F));
        lights.addOrReplaceChild("r476", CubeListBuilder.create()
            .texOffs(18, 133).addBox(-1.3493F, -0.8148F, 0.0F, 2.6304F, 1.7432F, 0.0F, N), PartPose.offsetAndRotation(-11.0827F, -8.1532F, -28.4605F, 0.1213F, 0.6294F, 0.3628F));
        lights.addOrReplaceChild("r477", CubeListBuilder.create()
            .texOffs(108, 134).addBox(-1.2477F, -0.8938F, 0.0F, 2.4911F, 1.7848F, 0.0F, N), PartPose.offsetAndRotation(12.4148F, -8.8758F, -26.3597F, 0.557F, -1.2113F, -0.7225F));
        lights.addOrReplaceChild("r478", CubeListBuilder.create()
            .texOffs(118, 134).addBox(-1.2435F, -0.8938F, 0.0F, 2.4911F, 1.7848F, 0.0F, N), PartPose.offsetAndRotation(-12.4148F, -8.8758F, -26.3597F, 0.557F, 1.2113F, 0.7225F));
        lights.addOrReplaceChild("r479", CubeListBuilder.create()
            .texOffs(215, 113).addBox(-1.7394F, -1.3568F, 0.0F, 3.4358F, 2.9447F, 0.0F, N), PartPose.offsetAndRotation(12.4694F, -11.1155F, 27.0371F, -2.376F, -1.2806F, 2.2981F));
        lights.addOrReplaceChild("r480", CubeListBuilder.create()
            .texOffs(222, 113).addBox(-1.6964F, -1.3568F, 0.0F, 3.4358F, 2.9447F, 0.0F, N), PartPose.offsetAndRotation(-12.4694F, -11.1155F, 27.0371F, -2.376F, 1.2806F, -2.2981F));
        lights.addOrReplaceChild("r481", CubeListBuilder.create()
            .texOffs(24, 133).addBox(-1.2433F, -0.7606F, 0.0F, 2.5362F, 1.53F, 0.0F, N), PartPose.offsetAndRotation(11.4585F, -10.8605F, 28.9531F, 2.5879F, 0.0019F, -1.6195F));
        lights.addOrReplaceChild("r482", CubeListBuilder.create()
            .texOffs(30, 133).addBox(-1.2929F, -0.7606F, 0.0F, 2.5362F, 1.53F, 0.0F, N), PartPose.offsetAndRotation(-11.4585F, -10.8605F, 28.9531F, 2.5879F, -0.0019F, 1.6195F));
        lights.addOrReplaceChild("r483", CubeListBuilder.create()
            .texOffs(193, 113).addBox(-1.8F, -1.2F, -0.15F, 3.6F, 2.4F, 0.3F, NSWED), PartPose.offsetAndRotation(-3.0F, -13.2F, -6.85F, 0.2618F, 0.0F, 0.0F));
        PartDefinition lights_detail = lights.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(252, 132).addBox(-9.2F, -5.0F, -29.6F, 1.0F, 1.0F, 0.8F, NWEDU)
            .texOffs(203, 134).addBox(8.2F, -5.0F, -29.6F, 1.0F, 1.0F, 0.8F, NWEDU)
            .texOffs(98, 134).addBox(-9.6F, -8.4F, -29.58F, 1.45F, 1.4F, 0.58F, NWEDU)
            .texOffs(103, 134).addBox(8.15F, -8.4F, -29.58F, 1.45F, 1.4F, 0.58F, NWEDU)
            .texOffs(63, 129).addBox(-9.7F, -8.85F, -29.66F, 3.3F, 0.3F, 0.66F, NWEDU)
            .texOffs(71, 129).addBox(6.4F, -8.85F, -29.66F, 3.3F, 0.3F, 0.66F, NWEDU)
            .texOffs(79, 129).addBox(-9.6F, -10.6F, 29.1F, 3.2F, 0.5F, 0.7F, SE)
            .texOffs(87, 129).addBox(6.4F, -10.6F, 29.1F, 3.2F, 0.5F, 0.7F, SE)
            .texOffs(128, 134).addBox(-7.7F, -11.8F, 29.1F, 1.5F, 0.8F, 0.7F, SE)
            .texOffs(133, 134).addBox(6.2F, -11.8F, 29.1F, 1.5F, 0.8F, 0.7F, SE)
            .texOffs(244, 126).addBox(-2.4F, -26.6F, 12.4F, 4.8F, 0.4F, 0.9F, CubeDeformation.NONE)
            .texOffs(207, 134).addBox(-16.5F, -14.1F, -11.45F, 0.7F, 0.6F, 1.1F, NWDU)
            .texOffs(211, 134).addBox(15.8F, -14.1F, -11.45F, 0.7F, 0.6F, 1.1F, NWEDU), PartPose.ZERO);
        lights_detail.addOrReplaceChild("r484", CubeListBuilder.create()
            .texOffs(132, 138).addBox(-0.9442F, -0.1048F, 0.0F, 1.8693F, 0.2099F, 0.0F, N), PartPose.offsetAndRotation(12.0884F, -8.4832F, -27.5595F, -1.2687F, -0.0002F, 1.4455F));
        lights_detail.addOrReplaceChild("r485", CubeListBuilder.create()
            .texOffs(136, 138).addBox(-0.9251F, -0.1048F, 0.0F, 1.8693F, 0.2099F, 0.0F, N), PartPose.offsetAndRotation(-12.0884F, -8.4832F, -27.5595F, -1.2687F, 0.0002F, -1.4455F));
    }

    private static void signalL(PartDefinition root) {
        PartDefinition signal_l = root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(236, 113).addBox(7.87F, -12.03F, 29.07F, 2.16F, 1.26F, 0.9F, CubeDeformation.NONE)
            .texOffs(104, 114).addBox(15.67F, -14.23F, -11.58F, 0.96F, 0.86F, 1.36F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        signal_l.addOrReplaceChild("r486", CubeListBuilder.create()
            .texOffs(113, 134).addBox(-1.2476F, -0.8939F, 0.0F, 2.4911F, 1.7848F, 0.0F, N), PartPose.offsetAndRotation(12.5093F, -8.8886F, -26.3896F, 0.557F, -1.2113F, -0.7225F));
    }

    private static void signalR(PartDefinition root) {
        PartDefinition signal_r = root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(229, 113).addBox(-10.03F, -12.03F, 29.07F, 2.16F, 1.26F, 0.9F, CubeDeformation.NONE)
            .texOffs(99, 114).addBox(-16.63F, -14.23F, -11.58F, 0.96F, 0.86F, 1.36F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        signal_r.addOrReplaceChild("r487", CubeListBuilder.create()
            .texOffs(123, 134).addBox(-1.2436F, -0.8939F, 0.0F, 2.4911F, 1.7848F, 0.0F, N), PartPose.offsetAndRotation(-12.5093F, -8.8886F, -26.3896F, 0.557F, 1.2113F, 0.7225F));
    }

    private static void beaconA(PartDefinition root) {
        PartDefinition beacon_a = root.addOrReplaceChild("beacon_a", CubeListBuilder.create()
            .texOffs(193, 134).addBox(2.6F, -8.6F, -30.0F, 2.0F, 0.7F, 0.5F, CubeDeformation.NONE)
            .texOffs(185, 113).addBox(-6.6F, -15.6F, 17.4F, 2.6F, 1.2F, 1.2F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        beacon_a.addOrReplaceChild("r488", CubeListBuilder.create()
            .texOffs(45, 77).addBox(5.6F, -5.6F, -31.4F, 3.8F, 4.2F, 1.8F, CubeDeformation.NONE)
            .texOffs(102, 77).addBox(-5.4F, -5.6F, -31.4F, 3.6F, 4.2F, 1.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
    }

    private static void beaconB(PartDefinition root) {
        PartDefinition beacon_b = root.addOrReplaceChild("beacon_b", CubeListBuilder.create()
            .texOffs(198, 134).addBox(-4.6F, -8.6F, -30.0F, 2.0F, 0.7F, 0.5F, CubeDeformation.NONE)
            .texOffs(177, 113).addBox(4.0F, -15.6F, 17.4F, 2.6F, 1.2F, 1.2F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        beacon_b.addOrReplaceChild("r489", CubeListBuilder.create()
            .texOffs(91, 77).addBox(1.8F, -5.6F, -31.4F, 3.6F, 4.2F, 1.8F, CubeDeformation.NONE)
            .texOffs(57, 77).addBox(-9.4F, -5.6F, -31.4F, 3.8F, 4.2F, 1.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
    }
}
