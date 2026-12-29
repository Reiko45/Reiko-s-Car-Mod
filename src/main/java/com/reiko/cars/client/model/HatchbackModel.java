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
 * Hatchback: the same model as {@code blockbench/hatchback.bbmodel}. Both are written, with the texture
 * {@code textures/entity/car/hatchback.png}, by {@code tools/models/build.py hatchback}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link CarModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class HatchbackModel {
    private static final Set<Direction> D = EnumSet.of(Direction.DOWN);
    private static final Set<Direction> E = EnumSet.of(Direction.EAST);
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
    private static final Set<Direction> NSWD = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.DOWN);
    private static final Set<Direction> NSWDU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NSWE = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> NSWED = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NSWEU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> NSWU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.UP);
    private static final Set<Direction> NWDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWED = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NWEDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWEU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> S = EnumSet.of(Direction.SOUTH);
    private static final Set<Direction> SD = EnumSet.of(Direction.SOUTH, Direction.DOWN);
    private static final Set<Direction> SDU = EnumSet.of(Direction.SOUTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SE = EnumSet.of(Direction.SOUTH, Direction.EAST);
    private static final Set<Direction> SED = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> SEDU = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SU = EnumSet.of(Direction.SOUTH, Direction.UP);
    private static final Set<Direction> SWD = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN);
    private static final Set<Direction> SWDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWE = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> SWED = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> SWEDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWEU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> W = EnumSet.of(Direction.WEST);
    private static final Set<Direction> WD = EnumSet.of(Direction.WEST, Direction.DOWN);
    private static final Set<Direction> WE = EnumSet.of(Direction.WEST, Direction.EAST);

    private HatchbackModel() {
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
        return LayerDefinition.create(mesh, 256, 128);
    }

    private static void body(PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(206, 98).addBox(-10.8F, -6.4F, -25.2F, 21.6F, 2.4F, 0.0F, N)
            .texOffs(0, 99).addBox(-10.8F, -8.6F, -25.2F, 21.6F, 2.2F, 0.0F, N), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(219, 119).addBox(-1.3878F, -0.7836F, 0.0F, 2.8547F, 1.5035F, 0.0F, N), PartPose.offsetAndRotation(-10.75F, -3.4F, -24.5F, 0.3924F, 0.7003F, -0.0346F));
        body.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(225, 119).addBox(-1.4669F, -0.7836F, 0.0F, 2.8547F, 1.5035F, 0.0F, N), PartPose.offsetAndRotation(10.75F, -3.4F, -24.5F, 0.3924F, -0.7003F, 0.0346F));
        body.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(134, 102).addBox(-2.0312F, -1.0737F, 0.0F, 3.6163F, 2.1078F, 0.0F, N), PartPose.offsetAndRotation(-11.4F, -5.475F, -24.5F, 0.7482F, -0.0094F, 1.4415F));
        body.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(142, 102).addBox(-1.585F, -1.0737F, 0.0F, 3.6163F, 2.1078F, 0.0F, N), PartPose.offsetAndRotation(11.4F, -5.475F, -24.5F, 0.7482F, 0.0094F, -1.4415F));
        body.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(150, 102).addBox(-1.722F, -1.075F, 0.0F, 3.8512F, 2.195F, 0.0F, N), PartPose.offsetAndRotation(-11.5F, -8.2F, -24.5F, -0.7178F, 0.0113F, -1.481F));
        body.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(158, 102).addBox(-2.1293F, -1.075F, 0.0F, 3.8512F, 2.195F, 0.0F, N), PartPose.offsetAndRotation(11.5F, -8.2F, -24.5F, -0.7178F, -0.0113F, 1.481F));
        body.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(134, 119).addBox(-1.749F, -0.9199F, 0.0F, 3.5052F, 1.7617F, 0.0F, N), PartPose.offsetAndRotation(-11.9625F, -3.4F, -22.15F, 0.3689F, 1.3639F, -0.1007F));
        body.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(142, 119).addBox(-1.7562F, -0.9199F, 0.0F, 3.5052F, 1.7617F, 0.0F, N), PartPose.offsetAndRotation(11.9625F, -3.4F, -22.15F, 0.3689F, -1.3639F, 0.1007F));
        body.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(166, 95).addBox(-2.2474F, -1.6935F, 0.0F, 4.1527F, 3.3701F, 0.0F, N), PartPose.offsetAndRotation(-12.5125F, -5.975F, -22.15F, 1.396F, -0.0045F, 1.4828F));
        body.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(175, 95).addBox(-1.9053F, -1.6935F, 0.0F, 4.1527F, 3.3701F, 0.0F, N), PartPose.offsetAndRotation(12.5125F, -5.975F, -22.15F, 1.396F, 0.0045F, -1.4828F));
        body.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(98, 102).addBox(-2.0389F, -1.4774F, 0.0F, 4.0817F, 2.9512F, 0.0F, N), PartPose.offsetAndRotation(-12.5125F, -9.3F, -22.15F, 0.8599F, 1.2894F, 0.9876F));
        body.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(107, 102).addBox(-2.0428F, -1.4774F, 0.0F, 4.0817F, 2.9512F, 0.0F, N), PartPose.offsetAndRotation(12.5125F, -9.3F, -22.15F, 0.8599F, -1.2894F, -0.9876F));
        body.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(89, 95).addBox(-2.9821F, -1.671F, 0.0F, 5.9203F, 3.6873F, 0.0F, N), PartPose.offsetAndRotation(-12.8F, -9.875F, -17.75F, 1.4458F, 1.4449F, 1.5509F));
        body.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(101, 95).addBox(-2.9382F, -1.671F, 0.0F, 5.9203F, 3.6873F, 0.0F, N), PartPose.offsetAndRotation(12.8F, -9.875F, -17.75F, 1.4458F, -1.4449F, -1.5509F));
        body.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(89, 119).addBox(-1.933F, -0.85F, 0.0F, 4.0153F, 1.7002F, 0.0F, N), PartPose.offsetAndRotation(-12.825F, -10.125F, -14.15F, -1.5628F, 0.0F, -1.4801F));
        body.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(98, 119).addBox(-2.0823F, -0.85F, 0.0F, 4.0153F, 1.7002F, 0.0F, N), PartPose.offsetAndRotation(12.825F, -10.125F, -14.15F, -1.5628F, 0.0F, 1.4801F));
        body.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(190, 111).addBox(-5.8F, -0.8835F, 0.0F, 11.6F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(-12.375F, -3.4F, -7.4F, 0.4383F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(214, 111).addBox(-5.8F, -0.8835F, 0.0F, 11.6F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(12.375F, -3.4F, -7.4F, 0.4383F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(217, 75).addBox(-5.8F, -2.0039F, 0.0F, 11.6F, 4.0078F, 0.0F, N), PartPose.offsetAndRotation(-12.875F, -6.2F, -7.4F, 0.0624F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(91, 77).addBox(-5.8F, -2.0039F, 0.0F, 11.6F, 4.0078F, 0.0F, N), PartPose.offsetAndRotation(12.875F, -6.2F, -7.4F, 0.0624F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(115, 77).addBox(-5.8479F, -2.1691F, 0.0F, 11.6932F, 4.4627F, 0.0F, N), PartPose.offsetAndRotation(-12.825F, -10.3625F, -7.4F, 1.5303F, 1.5493F, 1.6111F));
        body.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(217, 80).addBox(-5.8453F, -2.1691F, 0.0F, 11.6932F, 4.4627F, 0.0F, N), PartPose.offsetAndRotation(12.825F, -10.3625F, -7.4F, 1.5303F, -1.5493F, -1.6111F));
        body.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(48, 113).addBox(-5.8F, -0.8835F, 0.0F, 11.6F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(-12.375F, -3.4F, 4.2F, 0.4383F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(72, 113).addBox(-5.8F, -0.8835F, 0.0F, 11.6F, 1.7671F, 0.0F, N), PartPose.offsetAndRotation(12.375F, -3.4F, 4.2F, 0.4383F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(139, 81).addBox(-5.8F, -2.0039F, 0.0F, 11.6F, 4.0078F, 0.0F, N), PartPose.offsetAndRotation(-12.875F, -6.2F, 4.2F, 0.0624F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(163, 81).addBox(-5.8F, -2.0039F, 0.0F, 11.6F, 4.0078F, 0.0F, N), PartPose.offsetAndRotation(12.875F, -6.2F, 4.2F, 0.0624F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(187, 81).addBox(-5.8506F, -2.2937F, 0.0F, 11.6986F, 4.7119F, 0.0F, N), PartPose.offsetAndRotation(-12.825F, -10.4875F, 4.2F, 1.5326F, 1.5493F, 1.6089F));
        body.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(0, 82).addBox(-5.8479F, -2.2937F, 0.0F, 11.6986F, 4.7119F, 0.0F, N), PartPose.offsetAndRotation(12.825F, -10.4875F, 4.2F, 1.5326F, -1.5493F, -1.6089F));
        body.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(104, 70).addBox(-4.7687F, -2.4689F, 0.0F, 9.5126F, 5.186F, 0.0F, N), PartPose.offsetAndRotation(-12.825F, -10.875F, 14.5F, 1.5195F, 1.4712F, 1.5904F));
        body.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(72, 71).addBox(-4.7439F, -2.4689F, 0.0F, 9.5126F, 5.186F, 0.0F, N), PartPose.offsetAndRotation(12.825F, -10.875F, 14.5F, 1.5195F, -1.4712F, -1.5904F));
        body.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(246, 117).addBox(-2.3536F, -0.8678F, 0.0F, 4.6994F, 1.765F, 0.0F, N), PartPose.offsetAndRotation(-12.1375F, -3.6F, 21.3F, 2.889F, 1.4383F, 2.4876F));
        body.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(11, 118).addBox(-2.3458F, -0.8678F, 0.0F, 4.6994F, 1.765F, 0.0F, N), PartPose.offsetAndRotation(12.1375F, -3.6F, 21.3F, 2.889F, -1.4383F, -2.4876F));
        body.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(0, 87).addBox(-2.4673F, -2.2395F, 0.0F, 4.9542F, 4.3915F, 0.0F, N), PartPose.offsetAndRotation(-12.6625F, -6.55F, 21.3F, 2.484F, 1.4476F, 2.3934F));
        body.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(10, 87).addBox(-2.4869F, -2.2395F, 0.0F, 4.9542F, 4.3915F, 0.0F, N), PartPose.offsetAndRotation(12.6625F, -6.55F, 21.3F, 2.484F, -1.4476F, -2.3934F));
        body.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(92, 71).addBox(-2.4115F, -2.7045F, 0.0F, 4.8356F, 5.2055F, 0.0F, N), PartPose.offsetAndRotation(-12.7125F, -11.2F, 21.3F, 2.3769F, 1.5031F, 2.4307F));
        body.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(137, 71).addBox(-2.4241F, -2.7045F, 0.0F, 4.8356F, 5.2055F, 0.0F, N), PartPose.offsetAndRotation(12.7125F, -11.2F, 21.3F, 2.3769F, -1.5031F, -2.4307F));
        body.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(21, 118).addBox(-2.31F, -0.7142F, 0.0F, 4.618F, 1.5014F, 0.0F, N), PartPose.offsetAndRotation(-12.1875F, -14.3F, 21.3F, 1.2314F, 1.5571F, 1.8049F));
        body.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(31, 119).addBox(-2.3079F, -0.7142F, 0.0F, 4.618F, 1.5014F, 0.0F, N), PartPose.offsetAndRotation(12.1875F, -14.3F, 21.3F, 1.2314F, -1.5571F, -1.8049F));
        body.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(156, 123).addBox(-0.9751F, -0.9009F, 0.0F, 1.9294F, 1.708F, 0.0F, N), PartPose.offsetAndRotation(-11.3F, -3.95F, 24.3F, -3.0966F, 0.8508F, 2.8208F));
        body.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(160, 123).addBox(-0.9543F, -0.9009F, 0.0F, 1.9294F, 1.708F, 0.0F, N), PartPose.offsetAndRotation(11.3F, -3.95F, 24.3F, -3.0966F, -0.8508F, -2.8208F));
        body.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(107, 119).addBox(-2.0935F, -0.9308F, 0.0F, 4.2296F, 1.8538F, 0.0F, N), PartPose.offsetAndRotation(-11.85F, -6.75F, 24.3F, -2.2808F, -0.0014F, -1.6909F));
        body.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(116, 119).addBox(-2.1361F, -0.9308F, 0.0F, 4.2296F, 1.8538F, 0.0F, N), PartPose.offsetAndRotation(11.85F, -6.75F, 24.3F, -2.2808F, 0.0014F, 1.6909F));
        body.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(41, 119).addBox(-2.4271F, -0.923F, 0.0F, 4.8042F, 1.8487F, 0.0F, N), PartPose.offsetAndRotation(-12.0F, -11.15F, 24.3F, 2.2807F, -0.0004F, 1.6129F));
        body.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(51, 119).addBox(-2.3771F, -0.923F, 0.0F, 4.8042F, 1.8487F, 0.0F, N), PartPose.offsetAndRotation(12.0F, -11.15F, 24.3F, 2.2807F, 0.0004F, -1.6129F));
        body.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(54, 123).addBox(-0.998F, -0.7592F, 0.0F, 2.0276F, 1.5042F, 0.0F, N), PartPose.offsetAndRotation(-11.625F, -14.2F, 24.3F, 2.9763F, 0.8746F, -2.9813F));
        body.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(59, 123).addBox(-1.0296F, -0.7592F, 0.0F, 2.0276F, 1.5042F, 0.0F, N), PartPose.offsetAndRotation(11.625F, -14.2F, 24.3F, 2.9763F, -0.8746F, 2.9813F));
        body.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(24, 82).addBox(-5.9997F, -2.3017F, 0.0F, 11.9037F, 4.6045F, 0.0F, N), PartPose.offsetAndRotation(-5.9F, -15.0625F, 21.3F, -1.5322F, 0.0001F, -0.0275F));
        body.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(48, 82).addBox(-5.9041F, -2.3017F, 0.0F, 11.9037F, 4.6045F, 0.0F, N), PartPose.offsetAndRotation(5.9F, -15.0625F, 21.3F, -1.5322F, -0.0001F, 0.0275F));
        body.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(20, 91).addBox(-11.5F, -2.0F, 0.0F, 23.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -6.8F, 25.0F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(0, 77).addBox(-11.5F, -2.3F, 0.0F, 23.0F, 4.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -11.1F, 25.0F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(61, 30).addBox(-8.1845F, -3.355F, 0.0F, 18.3481F, 11.1178F, 0.0F, N), PartPose.offsetAndRotation(11.3738F, -18.3926F, -7.96F, 1.5708F, -0.4532F, -1.7212F));
        body.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(0, 33).addBox(-10.1636F, -3.355F, 0.0F, 18.3481F, 11.1178F, 0.0F, N), PartPose.offsetAndRotation(-11.3738F, -18.3926F, -7.96F, 1.5708F, 0.4532F, 1.7212F));
        body.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(108, 15).addBox(-6.4876F, -7.1062F, 0.0F, 12.9562F, 13.8722F, 0.0F, N), PartPose.offsetAndRotation(11.1303F, -20.0F, 4.1F, 1.5708F, -1.515F, -1.7212F));
        body.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(134, 15).addBox(-6.4686F, -7.1062F, 0.0F, 12.9562F, 13.8722F, 0.0F, N), PartPose.offsetAndRotation(-11.1303F, -20.0F, 4.1F, 1.5708F, 1.515F, 1.7212F));
        body.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(160, 15).addBox(-6.5114F, -7.791F, 0.0F, 12.2748F, 13.1915F, 0.0F, N), PartPose.offsetAndRotation(11.2322F, -19.3274F, 16.4F, 1.5708F, -1.515F, -1.7212F));
        body.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(185, 15).addBox(-5.7634F, -7.791F, 0.0F, 12.2748F, 13.1915F, 0.0F, N), PartPose.offsetAndRotation(-11.2322F, -19.3274F, 16.4F, 1.5708F, 1.515F, 1.7212F));
        body.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(66, 91).addBox(-7.4686F, -1.5152F, 0.0F, 14.9372F, 3.0303F, 0.0F, N), PartPose.offsetAndRotation(10.6303F, -20.0F, -10.9F, 0.0F, 0.4577F, 1.5708F));
        body.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(96, 91).addBox(-7.4686F, -1.5152F, 0.0F, 14.9372F, 3.0303F, 0.0F, N), PartPose.offsetAndRotation(-10.6303F, -20.0F, -10.9F, 0.0F, 0.4577F, 1.5708F));
        body.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(0, 102).addBox(-6.3072F, -1.3636F, 0.0F, 12.6143F, 2.7273F, 0.0F, N), PartPose.offsetAndRotation(10.4788F, -21.0F, 19.7F, -3.1416F, -0.4424F, 1.5708F));
        body.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(26, 102).addBox(-6.3071F, -1.3636F, 0.0F, 12.6143F, 2.7273F, 0.0F, N), PartPose.offsetAndRotation(-10.4788F, -21.0F, 19.7F, -3.1416F, -0.4424F, 1.5708F));
        body.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(136, 115).addBox(-5.05F, -0.9724F, 0.0F, 10.1F, 1.9449F, 0.0F, N), PartPose.offsetAndRotation(-9.4F, -27.475F, -0.35F, -0.8036F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(157, 115).addBox(-5.05F, -0.9724F, 0.0F, 10.1F, 1.9449F, 0.0F, N), PartPose.offsetAndRotation(9.4F, -27.475F, -0.35F, -0.8036F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(174, 91).addBox(-5.05F, -1.5168F, 0.0F, 10.1F, 3.0336F, 0.0F, N), PartPose.offsetAndRotation(-7.2F, -28.375F, -0.35F, -1.4219F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(195, 94).addBox(-5.05F, -1.5168F, 0.0F, 10.1F, 3.0336F, 0.0F, N), PartPose.offsetAndRotation(7.2F, -28.375F, -0.35F, -1.7197F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(88, 42).addBox(-5.7F, -5.05F, 0.0F, 11.4F, 10.1F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -28.6F, -0.35F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(178, 115).addBox(-5.05F, -0.9724F, 0.0F, 10.1F, 1.9449F, 0.0F, N), PartPose.offsetAndRotation(-9.4F, -27.475F, 9.75F, -0.8036F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(199, 115).addBox(-5.05F, -0.9724F, 0.0F, 10.1F, 1.9449F, 0.0F, N), PartPose.offsetAndRotation(9.4F, -27.475F, 9.75F, -0.8036F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(216, 94).addBox(-5.05F, -1.5168F, 0.0F, 10.1F, 3.0336F, 0.0F, N), PartPose.offsetAndRotation(-7.2F, -28.375F, 9.75F, -1.4219F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(0, 95).addBox(-5.05F, -1.5168F, 0.0F, 10.1F, 3.0336F, 0.0F, N), PartPose.offsetAndRotation(7.2F, -28.375F, 9.75F, -1.7197F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(111, 42).addBox(-5.7F, -5.05F, 0.0F, 11.4F, 10.1F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -28.6F, 9.75F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(44, 99).addBox(-10.1F, -1.4534F, 0.0F, 20.2F, 2.9069F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -27.65F, -6.5F, -0.8584F, 0.0F, 0.0F));
        body.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(85, 99).addBox(-10.1F, -1.4534F, 0.0F, 20.2F, 2.9069F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -27.65F, 15.9F, 2.2832F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(0, 71).addBox(-9.7F, -0.45F, -2.3F, 19.4F, 0.9F, 4.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -27.35F, 17.9F, -0.0873F, 0.0F, 0.0F));
        body.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(184, 95).addBox(-1.4F, -1.0F, -0.7F, 2.8F, 2.0F, 1.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(15.1F, -14.7F, -10.9F, 0.0F, -0.1571F, 0.0F));
        body.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(193, 98).addBox(-1.4F, -1.0F, -0.7F, 2.8F, 2.0F, 1.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(-15.1F, -14.7F, -10.9F, 0.0F, 0.1571F, 0.0F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(122, 107).addBox(-10.4F, -4.0F, -25.2F, 20.8F, 1.2F, 0.0F, N)
            .texOffs(195, 125).addBox(-10.7F, -9.6F, -25.2F, 21.4F, 1.0F, 0.0F, N), PartPose.ZERO);
        body_detail.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(231, 119).addBox(-1.4911F, -0.5908F, 0.0F, 2.9823F, 1.1816F, 0.0F, N), PartPose.offsetAndRotation(-11.05F, -10.0F, -24.5F, 0.1599F, 0.5506F, 0.9098F));
        body_detail.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(237, 119).addBox(-1.4911F, -0.5908F, 0.0F, 2.9823F, 1.1816F, 0.0F, N), PartPose.offsetAndRotation(11.05F, -10.0F, -24.5F, 0.1599F, -0.5506F, -0.9098F));
        body_detail.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(150, 119).addBox(-1.7563F, -0.727F, 0.0F, 3.5282F, 1.3727F, 0.0F, N), PartPose.offsetAndRotation(-11.9375F, -11.3F, -22.15F, 0.3457F, 1.3182F, 1.0459F));
        body_detail.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(158, 119).addBox(-1.7719F, -0.727F, 0.0F, 3.5282F, 1.3727F, 0.0F, N), PartPose.offsetAndRotation(11.9375F, -11.3F, -22.15F, 0.3457F, -1.3182F, -1.0459F));
        body_detail.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(118, 117).addBox(-2.8311F, -0.6871F, 0.0F, 5.6623F, 1.3743F, 0.0F, N), PartPose.offsetAndRotation(-12.15F, -12.05F, -17.75F, 0.7357F, 1.4439F, 1.4995F));
        body_detail.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(130, 117).addBox(-2.8311F, -0.6871F, 0.0F, 5.6623F, 1.3743F, 0.0F, N), PartPose.offsetAndRotation(12.15F, -12.05F, -17.75F, 0.7357F, -1.4439F, -1.4995F));
        body_detail.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(148, 123).addBox(-0.95F, -0.6842F, 0.0F, 1.9001F, 1.3683F, 0.0F, N), PartPose.offsetAndRotation(-12.175F, -12.55F, -14.15F, 0.8034F, 1.3961F, 1.5708F));
        body_detail.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(152, 123).addBox(-0.95F, -0.6842F, 0.0F, 1.9001F, 1.3683F, 0.0F, N), PartPose.offsetAndRotation(12.175F, -12.55F, -14.15F, 0.8034F, -1.3961F, -1.5708F));
        body_detail.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(140, 126).addBox(-2.0575F, -0.0502F, 0.0F, 4.2146F, 0.101F, 0.0F, N), PartPose.offsetAndRotation(-12.825F, -10.25F, -13.25F, -1.4859F, -0.0002F, -1.4857F));
        body_detail.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(149, 126).addBox(-2.1571F, -0.0502F, 0.0F, 4.2146F, 0.101F, 0.0F, N), PartPose.offsetAndRotation(12.825F, -10.25F, -13.25F, -1.4859F, 0.0002F, 1.4857F));
        body_detail.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(204, 126).addBox(-0.7622F, -0.0851F, 0.0F, 1.5243F, 0.1702F, 0.0F, N), PartPose.offsetAndRotation(-12.175F, -12.8F, -13.25F, -0.6279F, 0.0F, -0.811F));
        body_detail.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(208, 126).addBox(-0.7622F, -0.0851F, 0.0F, 1.5243F, 0.1702F, 0.0F, N), PartPose.offsetAndRotation(12.175F, -12.8F, -13.25F, -0.6279F, 0.0F, 0.811F));
        body_detail.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(0, 112).addBox(-5.8121F, -0.6896F, 0.0F, 11.6242F, 1.3791F, 0.0F, N), PartPose.offsetAndRotation(-12.175F, -13.025F, -7.4F, 0.8109F, 1.5492F, 1.5708F));
        body_detail.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(24, 112).addBox(-5.8121F, -0.6896F, 0.0F, 11.6242F, 1.3791F, 0.0F, N), PartPose.offsetAndRotation(12.175F, -13.025F, -7.4F, 0.8109F, -1.5492F, -1.5708F));
        body_detail.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(96, 113).addBox(-5.8121F, -0.6896F, 0.0F, 11.6242F, 1.3791F, 0.0F, N), PartPose.offsetAndRotation(-12.175F, -13.275F, 4.2F, 0.8109F, 1.5492F, 1.5708F));
        body_detail.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(120, 113).addBox(-5.8121F, -0.6896F, 0.0F, 11.6242F, 1.3791F, 0.0F, N), PartPose.offsetAndRotation(12.175F, -13.275F, 4.2F, 0.8109F, -1.5492F, -1.5708F));
        body_detail.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(20, 116).addBox(-4.5722F, -0.6879F, 0.0F, 9.1444F, 1.3757F, 0.0F, N), PartPose.offsetAndRotation(-12.175F, -13.85F, 14.5F, 0.8085F, 1.4711F, 1.5708F));
        body_detail.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(39, 117).addBox(-4.5722F, -0.6879F, 0.0F, 9.1444F, 1.3757F, 0.0F, N), PartPose.offsetAndRotation(12.175F, -13.85F, 14.5F, 0.8085F, -1.4711F, -1.5708F));
        body_detail.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(192, 113).addBox(-6.2236F, -0.719F, 0.0F, 11.9037F, 1.4313F, 0.0F, N), PartPose.offsetAndRotation(-5.675F, -15.025F, 24.3F, -1.7558F, 0.0006F, -0.0221F));
        body_detail.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(216, 113).addBox(-5.6801F, -0.719F, 0.0F, 11.9037F, 1.4313F, 0.0F, N), PartPose.offsetAndRotation(5.675F, -15.025F, 24.3F, -1.7558F, -0.0006F, 0.0221F));
        body_detail.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(78, 107).addBox(-11.0F, -0.7F, 0.0F, 22.0F, 1.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -4.1F, 25.0F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(125, 105).addBox(-11.3F, -0.7F, 0.0F, 22.6F, 1.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -14.1F, 25.0F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(151, 125).addBox(-10.8F, -0.1333F, 0.0F, 21.6F, 0.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -14.8667F, 25.0F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(130, 109).addBox(-7.5373F, -0.3F, -0.3F, 15.0746F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(10.9503F, -20.0F, -10.9F, 1.2376F, 0.4532F, 1.4204F));
        body_detail.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(162, 109).addBox(-7.5373F, -0.3F, -0.3F, 15.0746F, 0.6F, 0.6F, NSWED), PartPose.offsetAndRotation(-10.9503F, -20.0F, -10.9F, 1.904F, 0.4532F, 1.7212F));
        body_detail.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(136, 111).addBox(-6.366F, -0.3F, -0.3F, 12.732F, 0.6F, 0.6F, NSWED), PartPose.offsetAndRotation(10.7988F, -21.0F, 19.7F, -1.2277F, -0.438F, 1.4204F));
        body_detail.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(163, 111).addBox(-6.366F, -0.3F, -0.3F, 12.732F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.7988F, -21.0F, 19.7F, -1.9139F, -0.438F, 1.7212F));
        body_detail.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(243, 119).addBox(-1.5514F, -0.4782F, 0.0F, 2.9837F, 1.4348F, 0.0F, N), PartPose.offsetAndRotation(9.6333F, -27.2167F, -6.1333F, 1.5224F, -0.8291F, -2.3387F));
        body_detail.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(202, 117).addBox(-2.6463F, -0.9659F, 0.0F, 5.2735F, 1.4489F, 0.0F, N), PartPose.offsetAndRotation(8.1667F, -27.8167F, -6.1333F, -1.0054F, 0.4303F, 0.4076F));
        body_detail.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(249, 119).addBox(-1.4323F, -0.4782F, 0.0F, 2.9837F, 1.4348F, 0.0F, N), PartPose.offsetAndRotation(-9.6333F, -27.2167F, -6.1333F, 1.5224F, 0.8291F, 2.3387F));
        body_detail.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(213, 117).addBox(-2.6272F, -0.9659F, 0.0F, 5.2735F, 1.4489F, 0.0F, N), PartPose.offsetAndRotation(-8.1667F, -27.8167F, -6.1333F, -1.0054F, -0.4303F, -0.4076F));
        body_detail.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(0, 120).addBox(-1.4322F, -0.4782F, 0.0F, 2.9837F, 1.4348F, 0.0F, N), PartPose.offsetAndRotation(9.6333F, -27.2167F, 15.5333F, -1.6192F, -0.8291F, 0.8029F));
        body_detail.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(224, 117).addBox(-2.6273F, -0.9659F, 0.0F, 5.2735F, 1.4489F, 0.0F, N), PartPose.offsetAndRotation(8.1667F, -27.8167F, 15.5333F, 2.1362F, 0.4303F, -2.734F));
        body_detail.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(6, 120).addBox(-1.5515F, -0.4782F, 0.0F, 2.9837F, 1.4348F, 0.0F, N), PartPose.offsetAndRotation(-9.6333F, -27.2167F, 15.5333F, -1.6192F, 0.8291F, -0.8029F));
        body_detail.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(235, 117).addBox(-2.6462F, -0.9659F, 0.0F, 5.2735F, 1.4489F, 0.0F, N), PartPose.offsetAndRotation(-8.1667F, -27.8167F, 15.5333F, 2.1362F, -0.4303F, 2.734F));
        body_detail.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(12, 120).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSWDU), PartPose.offsetAndRotation(12.7F, -5.0F, -15.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(18, 120).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, -15.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(24, 120).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, -15.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(30, 121).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, -15.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(36, 121).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, -15.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(42, 121).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, -15.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(48, 121).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, -15.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(54, 121).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, -15.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(60, 121).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, -15.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(66, 121).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, -15.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(72, 121).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSEDU), PartPose.offsetAndRotation(12.7F, -5.0F, -15.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(78, 121).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSWDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -15.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(84, 121).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -15.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(90, 121).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -15.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(96, 121).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -15.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(102, 121).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -15.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(108, 121).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -15.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(114, 121).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -15.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(120, 121).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -15.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(126, 121).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -15.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(132, 121).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -15.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(138, 121).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSEDU), PartPose.offsetAndRotation(-12.7F, -5.0F, -15.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(144, 121).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSWDU), PartPose.offsetAndRotation(12.7F, -5.0F, 15.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(150, 121).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, 15.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(156, 121).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, 15.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(162, 121).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NDU), PartPose.offsetAndRotation(12.7F, -5.0F, 15.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(168, 121).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, 15.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(174, 121).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, 15.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(180, 121).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NDU), PartPose.offsetAndRotation(12.7F, -5.0F, 15.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(186, 121).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, 15.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(192, 121).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, 15.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(198, 121).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(12.7F, -5.0F, 15.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(204, 121).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSEDU), PartPose.offsetAndRotation(12.7F, -5.0F, 15.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(210, 121).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSWDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 15.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(216, 121).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 15.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(222, 121).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 15.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(228, 121).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 15.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(234, 121).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 15.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(240, 121).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 15.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(246, 121).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, SDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 15.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(0, 122).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 15.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(6, 122).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 15.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(12, 122).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 15.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(18, 122).addBox(-1.0268F, -6.55F, -0.45F, 2.0535F, 0.6F, 0.9F, NSEDU), PartPose.offsetAndRotation(-12.7F, -5.0F, 15.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(158, 126).addBox(-1.3F, -11.45F, -13.35F, 2.6F, 0.5F, 0.45F, CubeDeformation.NONE)
            .texOffs(165, 126).addBox(-1.3F, -11.45F, 12.9F, 2.6F, 0.5F, 0.45F, CubeDeformation.NONE)
            .texOffs(172, 126).addBox(8.9F, -11.85F, -13.35F, 2.6F, 0.5F, 0.45F, CubeDeformation.NONE)
            .texOffs(179, 126).addBox(8.9F, -11.85F, 12.9F, 2.6F, 0.5F, 0.45F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(24, 122).addBox(-1.1F, -0.75F, -1.1F, 2.2F, 1.45F, 0.4F, NWEDU), PartPose.offsetAndRotation(15.1F, -14.7F, -10.9F, 0.0F, -0.1571F, 0.0F));
        body_detail.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(30, 123).addBox(-1.1F, -0.75F, -1.1F, 2.2F, 1.45F, 0.4F, NWEDU), PartPose.offsetAndRotation(-15.1F, -14.7F, -10.9F, 0.0F, 0.1571F, 0.0F));
        body_detail.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(202, 98).addBox(-0.5F, -14.4F, -29.2F, 1.0F, 2.4F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        PartDefinition hood = body.addOrReplaceChild("hood", CubeListBuilder.create(), PartPose.offset(0.0F, -13.55F, -13.3F));
        hood.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(52, 102).addBox(-6.0209F, -1.1694F, 0.0F, 11.407F, 2.3591F, 0.0F, N), PartPose.offsetAndRotation(-5.35F, 2.875F, -11.2F, -0.6422F, -0.0011F, -0.0342F));
        hood.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(75, 102).addBox(-5.3862F, -1.1694F, 0.0F, 11.407F, 2.3591F, 0.0F, N), PartPose.offsetAndRotation(5.35F, 2.875F, -11.2F, -0.6422F, 0.0011F, 0.0342F));
    }

    private static void body2(PartDefinition root) {
        PartDefinition hood = root.getChild("body").getChild("hood");
        hood.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(126, 91).addBox(-5.8784F, -1.6953F, 0.0F, 11.6552F, 3.3972F, 0.0F, N), PartPose.offsetAndRotation(-5.7625F, 1.5625F, -8.85F, -1.3391F, 0.0006F, -0.0324F));
        hood.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(150, 91).addBox(-5.7768F, -1.6953F, 0.0F, 11.6552F, 3.3972F, 0.0F, N), PartPose.offsetAndRotation(5.7625F, 1.5625F, -8.85F, -1.3391F, -0.0006F, 0.0324F));
        hood.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(214, 69).addBox(-5.8546F, -2.7722F, 0.0F, 11.7052F, 5.5445F, 0.0F, N), PartPose.offsetAndRotation(-5.8375F, 0.825F, -4.45F, -1.4441F, 0.0F, -0.03F));
        hood.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(48, 71).addBox(-5.8506F, -2.7722F, 0.0F, 11.7052F, 5.5445F, 0.0F, N), PartPose.offsetAndRotation(5.8375F, 0.825F, -4.45F, -1.4441F, 0.0F, 0.03F));
        hood.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(144, 113).addBox(-5.8571F, -0.8631F, 0.0F, 11.7142F, 1.7262F, 0.0F, N), PartPose.offsetAndRotation(-5.85F, 0.325F, -0.85F, -1.3962F, 0.0F, -0.0299F));
        hood.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(168, 113).addBox(-5.8571F, -0.8631F, 0.0F, 11.7142F, 1.7262F, 0.0F, N), PartPose.offsetAndRotation(5.85F, 0.325F, -0.85F, -1.3962F, 0.0F, 0.0299F));
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(163, 99).addBox(-6.6F, -9.6F, -25.5F, 13.2F, 1.6F, 0.9F, NSWEU)
            .texOffs(166, 102).addBox(-1.1F, -9.7F, -25.9F, 2.2F, 1.8F, 0.7F, CubeDeformation.NONE)
            .texOffs(211, 90).addBox(-8.2F, -6.2F, -25.5F, 16.4F, 2.6F, 1.1F, CubeDeformation.NONE)
            .texOffs(20, 87).addBox(-10.6F, -2.9F, -25.7F, 21.2F, 0.6F, 2.7F, CubeDeformation.NONE)
            .texOffs(5, 105).addBox(-10.0F, -5.8F, -25.4F, 1.5F, 2.0F, 0.8F, CubeDeformation.NONE)
            .texOffs(10, 105).addBox(8.5F, -5.8F, -25.4F, 1.5F, 2.0F, 0.8F, CubeDeformation.NONE)
            .texOffs(146, 95).addBox(-10.7F, -9.7F, -25.45F, 3.7F, 2.3F, 0.85F, CubeDeformation.NONE)
            .texOffs(156, 95).addBox(7.0F, -9.7F, -25.45F, 3.7F, 2.3F, 0.85F, CubeDeformation.NONE)
            .texOffs(133, 86).addBox(-3.4F, -6.8F, -25.6F, 6.8F, 3.8F, 0.3F, NWEDU)
            .texOffs(63, 95).addBox(-3.0F, -6.4F, -25.8F, 6.0F, 3.0F, 0.4F, NWEDU)
            .texOffs(46, 77).addBox(-10.4F, -5.2F, 24.0F, 20.8F, 2.6F, 1.5F, CubeDeformation.NONE)
            .texOffs(148, 86).addBox(-3.4F, -10.9F, 24.8F, 6.8F, 3.8F, 0.3F, SE)
            .texOffs(76, 95).addBox(-3.0F, -10.5F, 24.9F, 6.0F, 3.0F, 0.4F, SWEDU)
            .texOffs(0, 45).addBox(-10.9F, -13.2F, -12.2F, 21.8F, 9.2F, 0.6F, NSWEU)
            .texOffs(157, 70).addBox(-10.9F, -14.8F, -14.4F, 21.8F, 1.2F, 4.4F, CubeDeformation.NONE)
            .texOffs(154, 76).addBox(-10.9F, -13.6F, -13.2F, 21.8F, 2.2F, 2.8F, NSWE)
            .texOffs(68, 87).addBox(-10.9F, -11.4F, -13.2F, 21.8F, 1.6F, 2.0F, NSWEU)
            .texOffs(230, 85).addBox(3.0F, -15.8F, -12.4F, 6.0F, 1.6F, 2.7F, NSWED)
            .texOffs(51, 63).addBox(-10.1F, -5.6F, 7.3F, 20.2F, 1.6F, 5.9F, NSWE)
            .texOffs(134, 42).addBox(-10.9F, -4.8F, 15.4F, 21.8F, 0.8F, 8.6F, CubeDeformation.NONE)
            .texOffs(157, 62).addBox(-10.8F, -15.3F, 15.8F, 21.6F, 0.7F, 6.4F, NSEDU), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(62, 0).addBox(-18.7421F, -9.3485F, 0.0F, 36.6558F, 14.1846F, 0.0F, N), PartPose.offsetAndRotation(10.9733F, -18.0326F, 4.3F, 1.5708F, -1.515F, -1.7212F));
        trim.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(136, 0).addBox(-17.9138F, -9.3485F, 0.0F, 36.6558F, 14.1846F, 0.0F, N), PartPose.offsetAndRotation(-10.9733F, -18.0326F, 4.3F, 1.5708F, 1.515F, 1.7212F));
        trim.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(224, 29).addBox(-8.175F, -5.5628F, 0.0F, 13.7F, 11.1255F, 0.0F, N), PartPose.offsetAndRotation(10.9477F, -19.87F, -4.125F, -0.1504F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(224, 41).addBox(-5.525F, -5.5628F, 0.0F, 13.7F, 11.1255F, 0.0F, N), PartPose.offsetAndRotation(-10.9477F, -19.87F, -4.125F, -0.1504F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(220, 53).addBox(-5.664F, -4.5F, 0.0F, 11.1255F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(10.9326F, -19.97F, 7.5F, 1.5708F, 0.0F, -1.7212F));
        trim.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(51, 54).addBox(-5.4616F, -4.5F, 0.0F, 11.1255F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(-10.9326F, -19.97F, 7.5F, 1.5708F, 0.0F, 1.7212F));
        trim.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(72, 82).addBox(-4.9762F, -2.36F, 0.0F, 10.1141F, 4.8F, 0.0F, N), PartPose.offsetAndRotation(10.9144F, -20.09F, 15.76F, 1.5708F, 0.0F, -1.7212F));
        trim.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(93, 82).addBox(-5.138F, -2.36F, 0.0F, 10.1141F, 4.8F, 0.0F, N), PartPose.offsetAndRotation(-10.9144F, -20.09F, 15.76F, 1.5708F, 0.0F, 1.7212F));
        trim.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(210, 0).addBox(-11.3455F, -7.4686F, 0.0F, 22.6909F, 14.9372F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -19.947F, -10.7923F, -0.4577F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(0, 20).addBox(-11.0424F, -6.3072F, 0.0F, 22.0848F, 12.6143F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -20.9486F, 19.5916F, 2.6992F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-11.6F, -9.6F, 0.0F, 23.2F, 19.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -26.45F, 4.7F, 1.5708F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(248, 75).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSWDU), PartPose.offsetAndRotation(10.65F, -5.0F, -15.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(248, 75).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSD), PartPose.offsetAndRotation(10.65F, -5.0F, -15.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(248, 75).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, SD), PartPose.offsetAndRotation(10.65F, -5.0F, -15.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(248, 75).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSD), PartPose.offsetAndRotation(10.65F, -5.0F, -15.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(248, 75).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSD), PartPose.offsetAndRotation(10.65F, -5.0F, -15.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(248, 75).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSD), PartPose.offsetAndRotation(10.65F, -5.0F, -15.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(248, 75).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSD), PartPose.offsetAndRotation(10.65F, -5.0F, -15.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(248, 75).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSEDU), PartPose.offsetAndRotation(10.65F, -5.0F, -15.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(108, 29).addBox(-6.2F, -6.2F, 0.0F, 12.4F, 12.4F, 0.0F, N), PartPose.offsetAndRotation(8.6F, -5.0F, -15.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(248, 75).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSWDU), PartPose.offsetAndRotation(-10.65F, -5.0F, -15.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(248, 75).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, SU), PartPose.offsetAndRotation(-10.65F, -5.0F, -15.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(248, 75).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, SU), PartPose.offsetAndRotation(-10.65F, -5.0F, -15.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(248, 75).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSU), PartPose.offsetAndRotation(-10.65F, -5.0F, -15.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(248, 75).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSU), PartPose.offsetAndRotation(-10.65F, -5.0F, -15.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(248, 75).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSU), PartPose.offsetAndRotation(-10.65F, -5.0F, -15.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(248, 75).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSU), PartPose.offsetAndRotation(-10.65F, -5.0F, -15.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(248, 75).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSEDU), PartPose.offsetAndRotation(-10.65F, -5.0F, -15.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(133, 29).addBox(-6.2F, -6.2F, 0.0F, 12.4F, 12.4F, 0.0F, N), PartPose.offsetAndRotation(-8.6F, -5.0F, -15.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(248, 75).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSWU), PartPose.offsetAndRotation(10.65F, -5.0F, 15.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(248, 75).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSD), PartPose.offsetAndRotation(10.65F, -5.0F, 15.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(248, 75).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSD), PartPose.offsetAndRotation(10.65F, -5.0F, 15.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(248, 75).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSD), PartPose.offsetAndRotation(10.65F, -5.0F, 15.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(248, 75).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NS), PartPose.offsetAndRotation(10.65F, -5.0F, 15.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(248, 75).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NS), PartPose.offsetAndRotation(10.65F, -5.0F, 15.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(248, 75).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, S), PartPose.offsetAndRotation(10.65F, -5.0F, 15.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(248, 75).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSEDU), PartPose.offsetAndRotation(10.65F, -5.0F, 15.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(158, 29).addBox(-6.2F, -6.2F, 0.0F, 12.4F, 12.4F, 0.0F, N), PartPose.offsetAndRotation(8.6F, -5.0F, 15.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(248, 75).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSWD), PartPose.offsetAndRotation(-10.65F, -5.0F, 15.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(248, 75).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSU), PartPose.offsetAndRotation(-10.65F, -5.0F, 15.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(248, 75).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSU), PartPose.offsetAndRotation(-10.65F, -5.0F, 15.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(248, 75).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSU), PartPose.offsetAndRotation(-10.65F, -5.0F, 15.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(248, 75).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NS), PartPose.offsetAndRotation(-10.65F, -5.0F, 15.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(248, 75).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NS), PartPose.offsetAndRotation(-10.65F, -5.0F, 15.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(248, 75).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, S), PartPose.offsetAndRotation(-10.65F, -5.0F, 15.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(248, 75).addBox(-1.4188F, -2.05F, -6.4F, 2.8377F, 4.1F, 0.2F, NSEDU), PartPose.offsetAndRotation(-10.65F, -5.0F, 15.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(183, 29).addBox(-6.2F, -6.2F, 0.0F, 12.4F, 12.4F, 0.0F, N), PartPose.offsetAndRotation(-8.6F, -5.0F, 15.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(15, 105).addBox(-1.1093F, -1.103F, 0.0F, 2.3834F, 2.2295F, 0.0F, N), PartPose.offsetAndRotation(11.4513F, -8.7084F, -24.5142F, 0.0673F, -0.6372F, -0.3018F));
        trim.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(20, 105).addBox(-1.2741F, -1.103F, 0.0F, 2.3834F, 2.2295F, 0.0F, N), PartPose.offsetAndRotation(-11.4513F, -8.7084F, -24.5142F, 0.0673F, 0.6372F, 0.3018F));
        trim.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(116, 102).addBox(-2.0626F, -1.1292F, 0.0F, 4.1839F, 2.4452F, 0.0F, N), PartPose.offsetAndRotation(12.4816F, -9.5364F, -22.3129F, 1.1767F, -1.1392F, -1.3622F));
        trim.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(125, 102).addBox(-2.1213F, -1.1292F, 0.0F, 4.1839F, 2.4452F, 0.0F, N), PartPose.offsetAndRotation(-12.4816F, -9.5364F, -22.3129F, 1.1767F, 1.1392F, 1.3622F));
        trim.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(114, 123).addBox(-1.15F, -0.75F, 0.7F, 2.3F, 1.5F, 0.12F, SWEDU), PartPose.offsetAndRotation(15.1F, -14.7F, -10.9F, 0.0F, -0.1571F, 0.0F));
        trim.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(119, 123).addBox(-1.15F, -0.75F, 0.7F, 2.3F, 1.5F, 0.12F, SWEDU), PartPose.offsetAndRotation(-15.1F, -14.7F, -10.9F, 0.0F, 0.1571F, 0.0F));
        trim.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(62, 15).addBox(0.0F, -2.0F, -4.0F, 10.9F, 13.6F, 0.6F, NSEU)
            .texOffs(210, 15).addBox(0.0F, -15.4F, -4.0F, 10.9F, 13.4F, 0.6F, NSED)
            .texOffs(85, 15).addBox(-10.9F, -2.0F, -4.0F, 10.9F, 13.6F, 0.6F, NSWU)
            .texOffs(233, 15).addBox(-10.9F, -15.4F, -4.0F, 10.9F, 13.4F, 0.6F, NSWD)
            .texOffs(47, 0).addBox(-1.9F, -4.0F, -7.2F, 3.8F, 12.8F, 3.2F, NWEDU)
            .texOffs(244, 61).addBox(-1.7F, -4.0F, -8.5F, 3.4F, 5.5F, 1.3F, NWEDU)
            .texOffs(35, 105).addBox(-0.9F, 3.8F, -7.5F, 1.8F, 2.0F, 0.4F, NWEDU)
            .texOffs(214, 62).addBox(3.0F, -0.7F, -5.4F, 6.0F, 5.2F, 1.4F, WD)
            .texOffs(229, 62).addBox(-9.0F, -0.7F, -5.4F, 6.0F, 5.2F, 1.4F, WD)
            .texOffs(0, 55).addBox(3.5867F, -13.2F, -7.0F, 6.6933F, 6.7F, 1.6F, CubeDeformation.NONE)
            .texOffs(17, 55).addBox(-3.3467F, -13.2F, -7.0F, 6.6933F, 6.7F, 1.6F, NWEU)
            .texOffs(34, 55).addBox(-10.28F, -13.2F, -7.0F, 6.6933F, 6.7F, 1.6F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(226, 104).addBox(5.0F, -14.2F, -7.95F, 2.0F, 1.6F, 0.75F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -4.4674F, 4.951F, 0.4363F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(125, 62).addBox(-3.2F, -3.35F, -0.7F, 6.4F, 6.7F, 1.4F, NWEDU), PartPose.offsetAndRotation(6.0F, -6.1F, -2.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(237, 94).addBox(-5.2F, -7.55F, -9.3F, 5.9F, 2.35F, 1.0F, NSWED)
            .texOffs(21, 95).addBox(-5.2F, -7.55F, -3.7F, 5.9F, 2.35F, 1.0F, NSWED)
            .texOffs(35, 95).addBox(-5.2F, -7.55F, 2.7F, 5.9F, 2.35F, 1.0F, NSWED)
            .texOffs(49, 95).addBox(-5.2F, -7.55F, 8.3F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(195, 42).addBox(-11.2F, -14.0F, 10.45F, 12.6F, 9.4F, 0.5F, CubeDeformation.NONE)
            .texOffs(134, 52).addBox(-11.2F, -14.0F, -10.95F, 12.6F, 9.4F, 0.5F, CubeDeformation.NONE)
            .texOffs(232, 104).addBox(-10.0F, -7.8F, 10.25F, 2.4F, 2.4F, 0.3F, NED)
            .texOffs(238, 104).addBox(-10.0F, -7.8F, -10.55F, 2.4F, 2.4F, 0.3F, SED)
            .texOffs(201, 52).addBox(3.0F, -14.0F, 10.45F, 9.0F, 9.4F, 0.5F, CubeDeformation.NONE)
            .texOffs(88, 53).addBox(3.0F, -14.0F, -10.95F, 9.0F, 9.4F, 0.5F, CubeDeformation.NONE)
            .texOffs(244, 104).addBox(4.2F, -7.8F, 10.25F, 2.4F, 2.4F, 0.3F, NWED)
            .texOffs(250, 104).addBox(4.2F, -7.8F, -10.55F, 2.4F, 2.4F, 0.3F, SWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(45, 20).addBox(2.9F, -17.5F, 0.3F, 6.2F, 11.1F, 1.4F, NSWED)
            .texOffs(45, 45).addBox(8.3F, -15.5F, -0.5F, 1.0F, 7.9F, 2.0F, NWED)
            .texOffs(107, 53).addBox(2.7F, -15.5F, -0.5F, 1.0F, 7.9F, 2.0F, NSWED)
            .texOffs(187, 86).addBox(3.9F, -21.8F, 0.1F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE)
            .texOffs(208, 29).addBox(-9.1F, -17.5F, 0.3F, 6.2F, 11.1F, 1.4F, NSWED)
            .texOffs(113, 53).addBox(-3.7F, -15.5F, -0.5F, 1.0F, 7.9F, 2.0F, NSWED)
            .texOffs(119, 53).addBox(-9.3F, -15.5F, -0.5F, 1.0F, 7.9F, 2.0F, NWEDU)
            .texOffs(199, 86).addBox(-8.1F, -21.8F, 0.1F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -0.3062F, -1.3132F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(141, 62).addBox(-3.2F, -3.35F, -0.7F, 6.4F, 6.7F, 1.4F, NWEDU), PartPose.offsetAndRotation(-6.0F, -6.1F, -2.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(37, 33).addBox(3.5867F, -16.5F, 12.2F, 6.6933F, 10.1F, 1.5F, NSWED)
            .texOffs(54, 42).addBox(-3.3467F, -16.5F, 12.2F, 6.6933F, 10.1F, 1.5F, NSWED)
            .texOffs(71, 42).addBox(-10.28F, -16.5F, 12.2F, 6.6933F, 10.1F, 1.5F, CubeDeformation.NONE)
            .texOffs(124, 95).addBox(4.3F, -19.1F, 12.3F, 3.8F, 2.6F, 1.2F, NSWED)
            .texOffs(135, 95).addBox(-8.1F, -19.1F, 12.3F, 3.8F, 2.6F, 1.2F, NSWED), PartPose.offsetAndRotation(0.0F, -2.8011F, -1.0509F, -0.2094F, 0.0F, 0.0F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(194, 109).addBox(-6.8F, -9.85F, -25.65F, 13.6F, 0.35F, 1.05F, CubeDeformation.NONE)
            .texOffs(78, 105).addBox(-11.0F, -13.4F, -14.6F, 22.0F, 0.45F, 1.4F, NWEDU)
            .texOffs(94, 123).addBox(-10.0F, -4.2F, 25.1F, 1.8F, 0.6F, 0.55F, SWEDU)
            .texOffs(99, 123).addBox(8.2F, -4.2F, 25.1F, 1.8F, 0.6F, 0.55F, SWEDU)
            .texOffs(220, 104).addBox(6.4F, -4.2F, 24.5F, 1.2F, 1.2F, 1.6F, SWEDU)
            .texOffs(240, 115).addBox(-3.4F, -11.7F, 24.9F, 6.8F, 0.7F, 0.6F, SWEDU)
            .texOffs(104, 123).addBox(-0.8F, -13.8F, 24.9F, 1.6F, 1.2F, 0.5F, SWEDU)
            .texOffs(109, 123).addBox(-0.6F, -16.2F, 22.3F, 1.2F, 1.0F, 0.9F, NSWED)
            .texOffs(251, 85).addBox(12.74F, -11.55F, -1.1F, 0.08F, 1.1F, 2.0F, CubeDeformation.NONE)
            .texOffs(251, 89).addBox(-12.86F, -11.55F, -1.1F, 0.08F, 1.1F, 2.0F, CubeDeformation.NONE)
            .texOffs(251, 93).addBox(12.74F, -11.95F, 9.1F, 0.08F, 1.1F, 2.0F, CubeDeformation.NONE)
            .texOffs(251, 97).addBox(-12.86F, -11.95F, 9.1F, 0.08F, 1.1F, 2.0F, CubeDeformation.NONE)
            .texOffs(106, 125).addBox(-10.9F, -13.2F, -10.5F, 21.8F, 0.4F, 0.22F, SWED)
            .texOffs(36, 123).addBox(8.4F, -12.95F, -10.5F, 2.2F, 1.1F, 0.35F, SWD)
            .texOffs(42, 123).addBox(-10.6F, -12.95F, -10.5F, 2.2F, 1.1F, 0.35F, SED)
            .texOffs(48, 123).addBox(-4.7F, -12.95F, -10.5F, 2.2F, 1.1F, 0.35F, SWED)
            .texOffs(0, 118).addBox(-8.6F, -11.3F, -11.3F, 5.2F, 1.2F, 0.3F, SWE)
            .texOffs(134, 123).addBox(0.2F, -7.32F, -3.4F, 1.2F, 0.14F, 1.2F, NSWED)
            .texOffs(139, 123).addBox(-1.4F, -7.32F, -3.4F, 1.2F, 0.14F, 1.2F, NSWED)
            .texOffs(40, 105).addBox(-10.55F, -11.7F, -8.3F, 0.5F, 0.5F, 1.6F, NSED)
            .texOffs(45, 105).addBox(10.05F, -11.7F, -8.3F, 0.5F, 0.5F, 1.6F, NSWD)
            .texOffs(50, 105).addBox(-10.55F, -11.7F, 4.1F, 0.5F, 0.5F, 1.6F, NSED)
            .texOffs(55, 105).addBox(10.05F, -11.7F, 4.1F, 0.5F, 0.5F, 1.6F, NSWD), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(28, 110).addBox(-6.1617F, -0.56F, -0.36F, 12.3235F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(10.9529F, -19.7021F, -9.3077F, 1.2321F, 0.4446F, 1.4204F));
        trim_detail.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(55, 111).addBox(-6.1618F, -0.56F, -0.36F, 12.3235F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.9529F, -19.7021F, -9.3077F, 1.9095F, 0.4446F, 1.7212F));
        trim_detail.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(220, 115).addBox(-4.5045F, -0.56F, -0.36F, 9.0091F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.6734F, -14.9467F, 7.4831F, 1.7213F, -1.5259F, -1.7212F));
        trim_detail.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(0, 116).addBox(-4.5046F, -0.56F, -0.36F, 9.0091F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(-11.6734F, -14.9467F, 7.4831F, 1.4203F, -1.5259F, -1.4204F));
        trim_detail.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(240, 111).addBox(-3.301F, -0.56F, -0.36F, 6.602F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(10.6326F, -21.816F, 16.5513F, -1.5708F, 0.4048F, -1.7212F));
        trim_detail.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(240, 113).addBox(-3.301F, -0.56F, -0.36F, 6.602F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.6326F, -21.816F, 16.5513F, -1.5708F, 0.4048F, -1.4204F));
        trim_detail.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(142, 117).addBox(-2.4527F, -0.56F, -0.36F, 4.9054F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(11.5079F, -16.0391F, 15.7225F, 1.7244F, -1.3631F, -1.7212F));
        trim_detail.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(154, 117).addBox(-2.4527F, -0.56F, -0.36F, 4.9054F, 1.12F, 0.72F, NSWED), PartPose.offsetAndRotation(-11.5079F, -16.0391F, 15.7225F, 1.4172F, -1.3631F, -1.4204F));
        trim_detail.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(66, 109).addBox(-7.5373F, -0.42F, -0.3F, 15.0746F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(10.5371F, -19.9101F, -10.55F, 1.2376F, 0.4532F, 1.4204F));
        trim_detail.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(98, 109).addBox(-7.5372F, -0.42F, -0.3F, 15.0746F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.5371F, -19.9101F, -10.55F, 1.904F, 0.4532F, 1.7212F));
        trim_detail.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(82, 111).addBox(-6.366F, -0.42F, -0.3F, 12.732F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(10.3856F, -20.9101F, 19.35F, -1.2277F, -0.438F, 1.4204F));
        trim_detail.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(109, 111).addBox(-6.366F, -0.42F, -0.3F, 12.732F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.3856F, -20.9101F, 19.35F, -1.9139F, -0.438F, 1.7212F));
        trim_detail.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(0, 114).addBox(-5.7651F, -0.7F, 0.0F, 11.5301F, 1.4F, 0.0F, N), PartPose.offsetAndRotation(11.2641F, -19.918F, 2.2F, -1.5708F, 0.0F, 1.4204F));
        trim_detail.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(24, 114).addBox(-5.7651F, -0.7F, 0.0F, 11.5301F, 1.4F, 0.0F, N), PartPose.offsetAndRotation(-11.2641F, -19.918F, 2.2F, 1.5708F, 0.0F, 1.7212F));
        trim_detail.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(0, 108).addBox(-7.5373F, -0.24F, -0.5F, 15.0746F, 0.48F, 1.0F, NWEDU), PartPose.offsetAndRotation(9.9303F, -20.0F, -10.9F, 1.2376F, 0.4532F, 1.4204F));
        trim_detail.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(33, 108).addBox(-7.5373F, -0.24F, -0.5F, 15.0746F, 0.48F, 1.0F, SWEDU), PartPose.offsetAndRotation(-9.9303F, -20.0F, -10.9F, 1.904F, 0.4532F, 1.7212F));
        trim_detail.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(224, 109).addBox(-6.366F, -0.24F, -0.5F, 12.732F, 0.48F, 1.0F, SWEDU), PartPose.offsetAndRotation(9.7788F, -21.0F, 19.7F, -1.2277F, -0.438F, 1.4204F));
        trim_detail.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(0, 110).addBox(-6.366F, -0.24F, -0.5F, 12.732F, 0.48F, 1.0F, NWEDU), PartPose.offsetAndRotation(-9.7788F, -21.0F, 19.7F, -1.9139F, -0.438F, 1.7212F));
        trim_detail.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(0, 125).addBox(-12.9016F, -0.22F, -0.22F, 25.8032F, 0.44F, 0.44F, NSEDU), PartPose.offsetAndRotation(12.0928F, -14.315F, 0.1F, 1.4204F, 1.5551F, 1.4204F));
        trim_detail.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(238, 124).addBox(-2.8881F, -0.22F, -0.22F, 5.7762F, 0.44F, 0.44F, SWDU), PartPose.offsetAndRotation(11.9564F, -15.215F, 15.8F, 1.4158F, 1.3231F, 1.4204F));
        trim_detail.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(53, 125).addBox(-12.9016F, -0.22F, -0.22F, 25.8032F, 0.44F, 0.44F, NSEDU), PartPose.offsetAndRotation(-12.0928F, -14.315F, 0.1F, 1.7212F, 1.5551F, 1.7212F));
        trim_detail.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(238, 125).addBox(-2.8882F, -0.22F, -0.22F, 5.7762F, 0.44F, 0.44F, NWDU), PartPose.offsetAndRotation(-11.9564F, -15.215F, 15.8F, 1.7258F, 1.3231F, 1.7212F));
        trim_detail.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(72, 105).addBox(-0.3314F, -1.1F, -0.8F, 0.6627F, 2.2F, 0.25F, NSD), PartPose.offsetAndRotation(7.0F, -3.6F, 25.6F, -1.5708F, 0.0F, 0.3927F));
        trim_detail.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(72, 105).addBox(-0.3314F, -1.1F, -0.8F, 0.6627F, 2.2F, 0.25F, NSD), PartPose.offsetAndRotation(7.0F, -3.6F, 25.6F, -1.5708F, 0.0F, 1.1781F));
        trim_detail.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(72, 105).addBox(-0.3314F, -1.1F, -0.8F, 0.6627F, 2.2F, 0.25F, NSD), PartPose.offsetAndRotation(7.0F, -3.6F, 25.6F, -1.5708F, 0.0F, 1.9635F));
        trim_detail.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(72, 105).addBox(-0.3314F, -1.1F, -0.8F, 0.6627F, 2.2F, 0.25F, NSD), PartPose.offsetAndRotation(7.0F, -3.6F, 25.6F, -1.5708F, 0.0F, 2.7489F));
        trim_detail.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(72, 105).addBox(-0.3314F, -1.1F, -0.8F, 0.6627F, 2.2F, 0.25F, NSD), PartPose.offsetAndRotation(7.0F, -3.6F, 25.6F, -1.5708F, 0.0F, -2.7489F));
        trim_detail.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(72, 105).addBox(-0.3314F, -1.1F, -0.8F, 0.6627F, 2.2F, 0.25F, NSD), PartPose.offsetAndRotation(7.0F, -3.6F, 25.6F, -1.5708F, 0.0F, -1.9635F));
        trim_detail.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(72, 105).addBox(-0.3314F, -1.1F, -0.8F, 0.6627F, 2.2F, 0.25F, NSD), PartPose.offsetAndRotation(7.0F, -3.6F, 25.6F, -1.5708F, 0.0F, -1.1781F));
        trim_detail.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(72, 105).addBox(-0.3314F, -1.1F, -0.8F, 0.6627F, 2.2F, 0.25F, NSD), PartPose.offsetAndRotation(7.0F, -3.6F, 25.6F, -1.5708F, 0.0F, -0.3927F));
        trim_detail.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(238, 123).addBox(-3.2653F, -0.2F, -0.2F, 6.5307F, 0.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-3.2F, -16.4F, 22.45F, -0.0144F, -0.0766F, 0.1853F));
        trim_detail.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(164, 107).addBox(-8.6F, -3.5F, 12.55F, 17.2F, 1.1F, 0.6F, CubeDeformation.NONE)
            .texOffs(200, 107).addBox(-8.6F, -3.5F, -13.15F, 17.2F, 1.1F, 0.6F, CubeDeformation.NONE)
            .texOffs(48, 115).addBox(-5.0F, -29.3F, -8.8F, 9.75F, 0.9F, 0.8F, NSWDU)
            .texOffs(70, 115).addBox(4.75F, -29.3F, -8.8F, 9.85F, 0.9F, 0.8F, NSEDU)
            .texOffs(92, 115).addBox(-5.0F, -29.3F, 8.0F, 9.75F, 0.9F, 0.8F, NSWDU)
            .texOffs(114, 115).addBox(4.75F, -29.3F, 8.0F, 9.85F, 0.9F, 0.8F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(40, 126).addBox(-8.8F, -0.2505F, 0.0F, 17.6F, 0.501F, 0.0F, N), PartPose.offsetAndRotation(13.0229F, -6.6425F, 0.0F, 0.0624F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(76, 126).addBox(-8.8F, -0.2505F, 0.0F, 17.6F, 0.501F, 0.0F, N), PartPose.offsetAndRotation(-13.0229F, -6.6425F, 0.0F, 0.0624F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(205, 119).addBox(-1.032F, -0.35F, -0.55F, 2.064F, 0.7F, 1.1F, NSEDU), PartPose.offsetAndRotation(13.0F, -14.05F, -10.85F, 3.1295F, 0.0485F, 2.8966F));
        trim_detail.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(212, 119).addBox(-1.032F, -0.35F, -0.55F, 2.064F, 0.7F, 1.1F, NSEDU), PartPose.offsetAndRotation(-13.0F, -14.05F, -10.85F, 0.0121F, 0.0485F, 0.245F));
        trim_detail.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(112, 126).addBox(-2.2804F, -0.13F, -0.13F, 4.5607F, 0.26F, 0.26F, NSWDU), PartPose.offsetAndRotation(0.0F, -30.8F, 15.0F, 1.5708F, 0.661F, 1.5708F));
        trim_detail.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(124, 123).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -13.4F, -7.6F, 0.4174F, -0.131F, 0.2864F));
        trim_detail.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(124, 123).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -13.4F, -7.6F, 0.2675F, -0.3489F, 0.8951F));
        trim_detail.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(124, 123).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -13.4F, -7.6F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(124, 123).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -13.4F, -7.6F, -0.2675F, -0.3489F, 2.2465F));
        trim_detail.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(124, 123).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSU), PartPose.offsetAndRotation(6.0F, -13.4F, -7.6F, -0.4174F, -0.131F, 2.8552F));
        trim_detail.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(124, 123).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -13.4F, -7.6F, -0.4174F, 0.131F, -2.8552F));
        trim_detail.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(124, 123).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -13.4F, -7.6F, -0.2675F, 0.3489F, -2.2465F));
        trim_detail.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(124, 123).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -13.4F, -7.6F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(124, 123).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -13.4F, -7.6F, 0.2675F, 0.3489F, -0.8951F));
        trim_detail.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(124, 123).addBox(-0.9423F, -2.9F, -0.28F, 1.8845F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(6.0F, -13.4F, -7.6F, 0.4174F, 0.131F, -0.2864F));
        trim_detail.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(74, 105).addBox(5.65F, -16.0F, -7.72F, 0.7F, 2.2F, 0.24F, NSWE), PartPose.offsetAndRotation(-7.4F, -22.0497F, -3.2478F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(74, 105).addBox(5.65F, -16.0F, -7.72F, 0.7F, 2.2F, 0.24F, NSWE), PartPose.offsetAndRotation(19.4F, -11.1741F, 1.8236F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(74, 105).addBox(5.65F, -16.0F, -7.72F, 0.7F, 2.2F, 0.24F, SWE), PartPose.offsetAndRotation(12.0F, -28.7564F, -6.3751F, -0.4363F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(61, 119).addBox(-11.6F, -13.9F, -6.5F, 3.7F, 1.0F, 1.0F, NSDU), PartPose.offsetAndRotation(0.0F, -4.4674F, 4.951F, 1.5708F, -1.1345F, -1.5708F));
        trim_detail.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(186, 126).addBox(6.4F, -13.55F, -9.2F, 2.0F, 0.25F, 0.3F, SEDU)
            .texOffs(191, 126).addBox(3.6F, -13.55F, -9.2F, 2.0F, 0.25F, 0.3F, SWD), PartPose.offsetAndRotation(0.0F, -4.4674F, 4.951F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(199, 123).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWD), PartPose.offsetAndRotation(7.6F, -5.4F, -10.85F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(202, 123).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(6.0F, -5.4F, -10.85F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(205, 123).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(4.4F, -5.4F, -10.85F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(76, 105).addBox(-0.2F, -0.8F, -0.2F, 0.4F, 1.6F, 0.4F, NSWE), PartPose.offsetAndRotation(0.0F, -8.2F, -4.8F, 0.1745F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(129, 123).addBox(-0.55F, -0.5F, -0.5F, 1.1F, 1.0F, 1.0F, NSWED), PartPose.offsetAndRotation(0.0F, -9.3F, -4.9F, 0.1745F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(178, 117).addBox(3.7F, -18.2F, 0.5F, 4.6F, 0.7F, 1.1F, NSWED)
            .texOffs(208, 123).addBox(6.9F, -19.5F, 0.9F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(210, 123).addBox(4.7F, -19.5F, 0.9F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(252, 29).addBox(9.0F, -18.0F, 1.7F, 0.8F, 9.0F, 0.15F, CubeDeformation.NONE)
            .texOffs(190, 117).addBox(-8.3F, -18.2F, 0.5F, 4.6F, 0.7F, 1.1F, NSWED)
            .texOffs(212, 123).addBox(-5.1F, -19.5F, 0.9F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(214, 123).addBox(-7.3F, -19.5F, 0.9F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(254, 29).addBox(-9.8F, -18.0F, 1.7F, 0.8F, 9.0F, 0.15F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -0.3062F, -1.3132F, -0.2094F, 0.0F, 0.0F));
    }

    private static void trim2(PartDefinition root) {
        PartDefinition trim_detail = root.getChild("trim").getChild("detail");
        PartDefinition trim = root.getChild("trim");
        trim_detail.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(252, 39).addBox(-10.55F, 1.9F, -10.0F, 1.2F, 6.6F, 0.8F, NEDU)
            .texOffs(252, 47).addBox(9.35F, 1.9F, -10.0F, 1.2F, 6.6F, 0.8F, NWDU)
            .texOffs(243, 53).addBox(-10.55F, -10.5F, -10.0F, 1.2F, 6.6F, 0.8F, NSEDU)
            .texOffs(247, 53).addBox(9.35F, -10.5F, -10.0F, 1.2F, 6.6F, 0.8F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(125, 119).addBox(-2.0F, -0.65F, -0.2F, 4.0F, 1.3F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -25.2F, -8.2F, 0.1396F, 0.0F, 0.0F));
        PartDefinition axle_front = trim.addOrReplaceChild("axle_front", CubeListBuilder.create()
            .texOffs(238, 69).addBox(-1.6F, -6.5F, -16.5F, 3.2F, 3.0F, 3.0F, NSWEU)
            .texOffs(198, 119).addBox(6.3F, -6.0F, -15.8F, 1.6F, 0.4F, 1.6F, NSWU)
            .texOffs(198, 119).addBox(-7.9F, -6.0F, -15.8F, 1.6F, 0.4F, 1.6F, NSEU), PartPose.offset(0.0F, 0.0F, 0.0F));
        axle_front.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(198, 119).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(7.1F, -6.7F, -15.0F, 0.0F, -0.3491F, 0.0F));
        axle_front.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(198, 119).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(7.1F, -7.6F, -15.0F, 0.0F, -0.6981F, 0.0F));
        axle_front.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(198, 119).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(7.1F, -8.5F, -15.0F, 0.0F, -1.0472F, 0.0F));
        axle_front.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(198, 119).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-7.1F, -6.7F, -15.0F, 0.0F, -0.3491F, 0.0F));
        axle_front.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(198, 119).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-7.1F, -7.6F, -15.0F, 0.0F, -0.6981F, 0.0F));
        axle_front.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(198, 119).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NWEU), PartPose.offsetAndRotation(-7.1F, -8.5F, -15.0F, 0.0F, -1.0472F, 0.0F));
        axle_front.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(126, 99).addBox(-8.6F, -5.6F, -15.6F, 17.2F, 1.2F, 1.2F, NSWEU), PartPose.ZERO);
        PartDefinition axle_rear = trim.addOrReplaceChild("axle_rear", CubeListBuilder.create()
            .texOffs(124, 71).addBox(-1.6F, -6.5F, 13.5F, 3.2F, 3.0F, 3.0F, SWEU), PartPose.offset(0.0F, 0.0F, 0.0F));
        axle_rear.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(198, 119).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, W), PartPose.offsetAndRotation(7.1F, -6.7F, 15.0F, 0.0F, -0.3491F, 0.0F));
        axle_rear.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(198, 119).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, S), PartPose.offsetAndRotation(7.1F, -8.5F, 15.0F, 0.0F, -1.0472F, 0.0F));
        axle_rear.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(198, 119).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, E), PartPose.offsetAndRotation(-7.1F, -7.6F, 15.0F, 0.0F, -0.6981F, 0.0F));
        axle_rear.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(198, 119).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, D), PartPose.offsetAndRotation(-7.1F, -8.5F, 15.0F, 0.0F, -1.0472F, 0.0F));
        axle_rear.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(206, 101).addBox(-8.6F, -5.6F, 14.4F, 17.2F, 1.2F, 1.2F, WE), PartPose.ZERO);
    }

    private static void wheelFl(PartDefinition root) {
        PartDefinition wheel_fl = root.addOrReplaceChild("wheel_fl", CubeListBuilder.create()
            .texOffs(60, 105).addBox(1.05F, -0.66F, -0.66F, 0.48F, 1.32F, 1.32F, NSEDU)
            .texOffs(212, 126).addBox(1.2F, -1.1411F, 0.5183F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(212, 126).addBox(1.2F, 0.1871F, 0.9499F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(212, 126).addBox(1.2F, 1.008F, -0.18F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(212, 126).addBox(1.2F, 0.1871F, -1.3099F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(212, 126).addBox(1.2F, -1.1411F, -0.8783F, 0.26F, 0.36F, 0.36F, NSEDU), PartPose.offset(11.3F, 19.0F, -15.0F));
        wheel_fl.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(161, 52).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(181, 52).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, -3.1416F, -1.309F, 1.5708F));
        wheel_fl.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, -3.1416F, -0.2618F, 1.5708F));
        wheel_fl.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, -3.1416F, 0.2618F, 1.5708F));
        wheel_fl.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, -3.1416F, 1.309F, 1.5708F));
        wheel_fl.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, 0.0F, 1.309F, -1.5708F));
        wheel_fl.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, 0.0F, 0.2618F, -1.5708F));
        wheel_fl.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, 0.0F, -0.2618F, -1.5708F));
        wheel_fl.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, 0.0F, -1.309F, -1.5708F));
        wheel_fl.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(104, 63).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(1.25F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(0, 64).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(0.9F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(14, 64).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(0.15F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(196, 123).addBox(-0.38F, -0.462F, -0.462F, 0.4F, 0.924F, 0.924F, NSEDU), PartPose.offsetAndRotation(1.53F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelFr(PartDefinition root) {
        PartDefinition wheel_fr = root.addOrReplaceChild("wheel_fr", CubeListBuilder.create(), PartPose.offset(-11.3F, 19.0F, -15.0F));
        wheel_fr.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(161, 52).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(181, 52).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 0.0F, 1.309F, 1.5708F));
        wheel_fr.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 0.0F, 0.2618F, 1.5708F));
        wheel_fr.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 0.0F, -0.2618F, 1.5708F));
        wheel_fr.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 0.0F, -1.309F, 1.5708F));
        wheel_fr.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 3.1416F, -1.309F, -1.5708F));
        wheel_fr.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 3.1416F, -0.2618F, -1.5708F));
        wheel_fr.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 3.1416F, 0.2618F, -1.5708F));
        wheel_fr.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 3.1416F, 1.309F, -1.5708F));
        wheel_fr.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(104, 63).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(-1.25F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(0, 64).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(-0.9F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(14, 64).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(-0.15F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(60, 105).addBox(1.05F, -0.66F, -0.66F, 0.48F, 1.32F, 1.32F, NSEDU)
            .texOffs(212, 126).addBox(1.2F, -1.1411F, 0.5183F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(212, 126).addBox(1.2F, 0.1871F, 0.9499F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(212, 126).addBox(1.2F, 1.008F, -0.18F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(212, 126).addBox(1.2F, 0.1871F, -1.3099F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(212, 126).addBox(1.2F, -1.1411F, -0.8783F, 0.26F, 0.36F, 0.36F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(196, 123).addBox(-0.38F, -0.462F, -0.462F, 0.4F, 0.924F, 0.924F, NSEDU), PartPose.offsetAndRotation(-1.53F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
    }

    private static void wheelRl(PartDefinition root) {
        PartDefinition wheel_rl = root.addOrReplaceChild("wheel_rl", CubeListBuilder.create()
            .texOffs(60, 105).addBox(1.05F, -0.66F, -0.66F, 0.48F, 1.32F, 1.32F, NSEDU)
            .texOffs(212, 126).addBox(1.2F, -1.1411F, 0.5183F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(212, 126).addBox(1.2F, 0.1871F, 0.9499F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(212, 126).addBox(1.2F, 1.008F, -0.18F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(212, 126).addBox(1.2F, 0.1871F, -1.3099F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(212, 126).addBox(1.2F, -1.1411F, -0.8783F, 0.26F, 0.36F, 0.36F, NSEDU), PartPose.offset(11.3F, 19.0F, 15.0F));
        wheel_rl.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(161, 52).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(181, 52).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, -3.1416F, -1.309F, 1.5708F));
        wheel_rl.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, -3.1416F, -0.2618F, 1.5708F));
        wheel_rl.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, -3.1416F, 0.2618F, 1.5708F));
        wheel_rl.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, -3.1416F, 1.309F, 1.5708F));
        wheel_rl.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, 0.0F, 1.309F, -1.5708F));
        wheel_rl.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, 0.0F, 0.2618F, -1.5708F));
        wheel_rl.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, 0.0F, -0.2618F, -1.5708F));
        wheel_rl.addOrReplaceChild("r394", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r395", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.045F, 0.0F, 0.0F, 0.0F, -1.309F, -1.5708F));
        wheel_rl.addOrReplaceChild("r396", CubeListBuilder.create()
            .texOffs(104, 63).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(1.25F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r397", CubeListBuilder.create()
            .texOffs(0, 64).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(0.9F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r398", CubeListBuilder.create()
            .texOffs(14, 64).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(0.15F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r399", CubeListBuilder.create()
            .texOffs(196, 123).addBox(-0.38F, -0.462F, -0.462F, 0.4F, 0.924F, 0.924F, NSEDU), PartPose.offsetAndRotation(1.53F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelRr(PartDefinition root) {
        PartDefinition wheel_rr = root.addOrReplaceChild("wheel_rr", CubeListBuilder.create(), PartPose.offset(-11.3F, 19.0F, 15.0F));
        wheel_rr.addOrReplaceChild("r400", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r401", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r402", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r403", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r404", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r405", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r406", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r407", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r408", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r409", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r410", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r411", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r412", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r413", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r414", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r415", CubeListBuilder.create()
            .texOffs(248, 80).addBox(-0.9946F, -1.5F, -5.0F, 1.9891F, 3.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r416", CubeListBuilder.create()
            .texOffs(161, 52).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r417", CubeListBuilder.create()
            .texOffs(181, 52).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r418", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 0.0F, 1.309F, 1.5708F));
        wheel_rr.addOrReplaceChild("r419", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r420", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 0.0F, 0.2618F, 1.5708F));
        wheel_rr.addOrReplaceChild("r421", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 0.0F, -0.2618F, 1.5708F));
        wheel_rr.addOrReplaceChild("r422", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r423", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 0.0F, -1.309F, 1.5708F));
        wheel_rr.addOrReplaceChild("r424", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 3.1416F, -1.309F, -1.5708F));
        wheel_rr.addOrReplaceChild("r425", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r426", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 3.1416F, -0.2618F, -1.5708F));
        wheel_rr.addOrReplaceChild("r427", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 3.1416F, 0.2618F, -1.5708F));
        wheel_rr.addOrReplaceChild("r428", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r429", CubeListBuilder.create()
            .texOffs(0, 105).addBox(-0.8976F, -0.875F, -3.35F, 1.7953F, 1.75F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.045F, 0.0F, 0.0F, 3.1416F, 1.309F, -1.5708F));
        wheel_rr.addOrReplaceChild("r430", CubeListBuilder.create()
            .texOffs(104, 63).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(-1.25F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r431", CubeListBuilder.create()
            .texOffs(0, 64).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(-0.9F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r432", CubeListBuilder.create()
            .texOffs(14, 64).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(-0.15F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r433", CubeListBuilder.create()
            .texOffs(60, 105).addBox(1.05F, -0.66F, -0.66F, 0.48F, 1.32F, 1.32F, NSEDU)
            .texOffs(212, 126).addBox(1.2F, -1.1411F, 0.5183F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(212, 126).addBox(1.2F, 0.1871F, 0.9499F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(212, 126).addBox(1.2F, 1.008F, -0.18F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(212, 126).addBox(1.2F, 0.1871F, -1.3099F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(212, 126).addBox(1.2F, -1.1411F, -0.8783F, 0.26F, 0.36F, 0.36F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r434", CubeListBuilder.create()
            .texOffs(196, 123).addBox(-0.38F, -0.462F, -0.462F, 0.4F, 0.924F, 0.924F, NSEDU), PartPose.offsetAndRotation(-1.53F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create()
            .texOffs(172, 102).addBox(-9.1F, -9.4F, -25.62F, 1.9F, 1.8F, 0.72F, NWEDU)
            .texOffs(178, 102).addBox(7.2F, -9.4F, -25.62F, 1.9F, 1.8F, 0.72F, NWEDU)
            .texOffs(147, 71).addBox(-11.1F, -14.6F, 24.4F, 2.2F, 4.8F, 1.0F, CubeDeformation.NONE)
            .texOffs(210, 75).addBox(8.9F, -14.6F, 24.4F, 2.2F, 4.8F, 1.0F, CubeDeformation.NONE)
            .texOffs(243, 101).addBox(3.4F, -15.5F, -10.05F, 5.2F, 2.4F, 0.4F, SWE)
            .texOffs(113, 95).addBox(-2.3F, -15.1F, -10.4F, 4.6F, 2.9F, 0.5F, NSWED), PartPose.offset(0.0F, 24.0F, 0.0F));
        lights.addOrReplaceChild("r435", CubeListBuilder.create()
            .texOffs(64, 123).addBox(-1.1369F, -0.8613F, 0.0F, 2.3932F, 1.8308F, 0.0F, N), PartPose.offsetAndRotation(11.6254F, -8.8196F, -24.5574F, 0.1832F, -0.6432F, -0.4594F));
        lights.addOrReplaceChild("r436", CubeListBuilder.create()
            .texOffs(69, 123).addBox(-1.2563F, -0.8613F, 0.0F, 2.3932F, 1.8308F, 0.0F, N), PartPose.offsetAndRotation(-11.6254F, -8.8196F, -24.5574F, 0.1832F, 0.6432F, 0.4594F));
        lights.addOrReplaceChild("r437", CubeListBuilder.create()
            .texOffs(184, 102).addBox(-1.4463F, -0.9892F, 0.0F, 2.9031F, 2.0313F, 0.0F, N), PartPose.offsetAndRotation(12.6436F, -9.7479F, -22.2347F, 1.0167F, -1.2344F, -1.1586F));
        lights.addOrReplaceChild("r438", CubeListBuilder.create()
            .texOffs(196, 102).addBox(-1.4568F, -0.9892F, 0.0F, 2.9031F, 2.0313F, 0.0F, N), PartPose.offsetAndRotation(-12.6436F, -9.7479F, -22.2347F, 1.0167F, 1.2344F, 1.1586F));
        lights.addOrReplaceChild("r439", CubeListBuilder.create()
            .texOffs(166, 119).addBox(-1.8724F, -0.8009F, 0.0F, 3.7456F, 1.6025F, 0.0F, N), PartPose.offsetAndRotation(12.7924F, -11.7706F, 22.8082F, 1.6163F, -0.0002F, -1.6171F));
        lights.addOrReplaceChild("r440", CubeListBuilder.create()
            .texOffs(174, 119).addBox(-1.8732F, -0.8009F, 0.0F, 3.7456F, 1.6025F, 0.0F, N), PartPose.offsetAndRotation(-12.7924F, -11.7706F, 22.8082F, 1.6163F, 0.0002F, 1.6171F));
        lights.addOrReplaceChild("r441", CubeListBuilder.create()
            .texOffs(182, 119).addBox(-1.8309F, -0.8598F, 0.0F, 3.6617F, 1.7173F, 0.0F, N), PartPose.offsetAndRotation(12.1577F, -11.6594F, 24.3674F, 2.2813F, -0.0005F, -1.6138F));
        lights.addOrReplaceChild("r442", CubeListBuilder.create()
            .texOffs(190, 119).addBox(-1.8307F, -0.8598F, 0.0F, 3.6617F, 1.7173F, 0.0F, N), PartPose.offsetAndRotation(-12.1577F, -11.6594F, 24.3674F, 2.2813F, 0.0005F, 1.6138F));
        PartDefinition lights_detail = lights.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(164, 123).addBox(-9.8F, -5.2F, -25.55F, 1.0F, 1.0F, 0.75F, NWEDU)
            .texOffs(168, 123).addBox(8.8F, -5.2F, -25.55F, 1.0F, 1.0F, 0.75F, NWEDU)
            .texOffs(64, 105).addBox(-10.5F, -9.2F, -25.58F, 1.25F, 1.6F, 0.68F, NWEDU)
            .texOffs(68, 105).addBox(9.25F, -9.2F, -25.58F, 1.25F, 1.6F, 0.68F, NWEDU)
            .texOffs(74, 123).addBox(-10.9F, -12.8F, 24.9F, 1.8F, 1.2F, 0.6F, SE)
            .texOffs(79, 123).addBox(9.1F, -12.8F, 24.9F, 1.8F, 1.2F, 0.6F, SE)
            .texOffs(84, 123).addBox(-10.9F, -11.3F, 24.9F, 1.8F, 1.1F, 0.6F, SE)
            .texOffs(89, 123).addBox(9.1F, -11.3F, 24.9F, 1.8F, 1.1F, 0.6F, SE)
            .texOffs(166, 117).addBox(-2.4F, -27.1F, 19.6F, 4.8F, 0.5F, 0.7F, NSWEU)
            .texOffs(188, 123).addBox(15.8F, -14.5F, -11.55F, 0.7F, 0.6F, 1.1F, NWEDU)
            .texOffs(192, 123).addBox(-16.5F, -14.5F, -11.55F, 0.7F, 0.6F, 1.1F, NWDU), PartPose.ZERO);
        lights_detail.addOrReplaceChild("r443", CubeListBuilder.create()
            .texOffs(251, 124).addBox(-1.102F, -0.2033F, 0.0F, 2.1535F, 0.4069F, 0.0F, N), PartPose.offsetAndRotation(12.4522F, -9.2198F, -23.6357F, -1.3914F, -0.0002F, 1.4701F));
        lights_detail.addOrReplaceChild("r444", CubeListBuilder.create()
            .texOffs(251, 125).addBox(-1.0515F, -0.2033F, 0.0F, 2.1535F, 0.4069F, 0.0F, N), PartPose.offsetAndRotation(-12.4522F, -9.2198F, -23.6357F, -1.3914F, 0.0002F, -1.4701F));
        lights_detail.addOrReplaceChild("r445", CubeListBuilder.create()
            .texOffs(172, 123).addBox(-0.8501F, -0.5324F, 0.0F, 1.6984F, 1.0968F, 0.0F, N), PartPose.offsetAndRotation(12.4614F, -14.1396F, 22.8029F, -1.7495F, -1.4807F, 1.3045F));
        lights_detail.addOrReplaceChild("r446", CubeListBuilder.create()
            .texOffs(176, 123).addBox(-0.8482F, -0.5324F, 0.0F, 1.6984F, 1.0968F, 0.0F, N), PartPose.offsetAndRotation(-12.4614F, -14.1396F, 22.8029F, -1.7495F, 1.4807F, -1.3045F));
        lights_detail.addOrReplaceChild("r447", CubeListBuilder.create()
            .texOffs(180, 123).addBox(-0.9539F, -0.5198F, 0.0F, 1.8985F, 1.0362F, 0.0F, N), PartPose.offsetAndRotation(11.8892F, -14.0027F, 24.3641F, 2.9241F, -0.8644F, 3.0637F));
        lights_detail.addOrReplaceChild("r448", CubeListBuilder.create()
            .texOffs(184, 123).addBox(-0.9445F, -0.5198F, 0.0F, 1.8985F, 1.0362F, 0.0F, N), PartPose.offsetAndRotation(-11.8892F, -14.0027F, 24.3641F, 2.9241F, 0.8644F, -3.0637F));
    }

    private static void signalL(PartDefinition root) {
        PartDefinition signal_l = root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(214, 104).addBox(8.97F, -12.93F, 24.77F, 2.06F, 1.46F, 0.86F, CubeDeformation.NONE)
            .texOffs(25, 105).addBox(15.67F, -14.63F, -11.68F, 0.96F, 0.86F, 1.36F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        signal_l.addOrReplaceChild("r449", CubeListBuilder.create()
            .texOffs(190, 102).addBox(-1.4463F, -0.9892F, 0.0F, 2.9031F, 2.0313F, 0.0F, N), PartPose.offsetAndRotation(12.7414F, -9.7593F, -22.2521F, 1.0167F, -1.2344F, -1.1586F));
    }

    private static void signalR(PartDefinition root) {
        PartDefinition signal_r = root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(208, 104).addBox(-11.03F, -12.93F, 24.77F, 2.06F, 1.46F, 0.86F, CubeDeformation.NONE)
            .texOffs(30, 105).addBox(-16.63F, -14.63F, -11.68F, 0.96F, 0.86F, 1.36F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        signal_r.addOrReplaceChild("r450", CubeListBuilder.create()
            .texOffs(202, 104).addBox(-1.4569F, -0.9892F, 0.0F, 2.9031F, 2.0313F, 0.0F, N), PartPose.offsetAndRotation(-12.7414F, -9.7593F, -22.2521F, 1.0167F, 1.2344F, 1.1586F));
    }
}
