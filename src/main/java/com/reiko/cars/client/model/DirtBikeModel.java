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
 * Dirt Bike: the same model as {@code blockbench/dirt_bike.bbmodel}. Both are written, with the texture
 * {@code textures/entity/car/dirt_bike.png}, by {@code tools/models/build.py dirt_bike}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link CarModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class DirtBikeModel {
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
    private static final Set<Direction> NSWED = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NWEDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SDU = EnumSet.of(Direction.SOUTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWEDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);

    private DirtBikeModel() {
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        body(root);
        trim(root);
        trim2(root);
        signalL(root);
        signalR(root);
        lights(root);
        fork(root);
        fork2(root);
        wheelRl(root);
        return LayerDefinition.create(mesh, 128, 128);
    }

    private static void body(PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(0, 61).addBox(-2.4F, -17.2F, -7.6F, 4.8F, 1.6F, 0.0F, N), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(45, 64).addBox(-1.8517F, -0.8856F, 0.0F, 3.7327F, 1.606F, 0.0F, N), PartPose.offsetAndRotation(-2.3F, -14.9F, -5.8F, -2.9206F, -1.3681F, 2.3281F));
        body.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(53, 64).addBox(-1.881F, -0.8856F, 0.0F, 3.7327F, 1.606F, 0.0F, N), PartPose.offsetAndRotation(2.3F, -14.9F, -5.8F, -2.9206F, 1.3681F, -2.3281F));
        body.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(45, 38).addBox(-1.9012F, -1.1217F, 0.0F, 3.7761F, 2.0311F, 0.0F, N), PartPose.offsetAndRotation(-2.55F, -16.4F, -5.8F, -0.5338F, 1.4125F, -0.3742F));
        body.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(53, 38).addBox(-1.875F, -1.1217F, 0.0F, 3.7761F, 2.0311F, 0.0F, N), PartPose.offsetAndRotation(2.55F, -16.4F, -5.8F, -0.5338F, -1.4125F, 0.3742F));
        body.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(61, 64).addBox(-1.8466F, -0.8162F, 0.0F, 3.6834F, 1.5588F, 0.0F, N), PartPose.offsetAndRotation(-1.85F, -17.8F, -5.8F, -0.4296F, 1.4642F, 0.4013F));
        body.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(69, 64).addBox(-1.8368F, -0.8162F, 0.0F, 3.6834F, 1.5588F, 0.0F, N), PartPose.offsetAndRotation(1.85F, -17.8F, -5.8F, -0.4296F, -1.4642F, -0.4013F));
        body.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(90, 62).addBox(-2.1182F, -0.677F, 0.0F, 4.2012F, 1.5988F, 0.0F, N), PartPose.offsetAndRotation(-2.325F, -14.7F, -2.0F, -0.8031F, -1.3971F, 0.3143F));
        body.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(99, 62).addBox(-2.0829F, -0.677F, 0.0F, 4.2012F, 1.5988F, 0.0F, N), PartPose.offsetAndRotation(2.325F, -14.7F, -2.0F, -0.8031F, 1.3971F, -0.3143F));
        body.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(91, 35).addBox(-2.1501F, -0.8565F, 0.0F, 4.3511F, 2.0127F, 0.0F, N), PartPose.offsetAndRotation(-2.475F, -16.15F, -2.0F, -2.4247F, 1.3279F, -2.2069F));
        body.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(100, 35).addBox(-2.201F, -0.8565F, 0.0F, 4.3511F, 2.0127F, 0.0F, N), PartPose.offsetAndRotation(2.475F, -16.15F, -2.0F, -2.4247F, -1.3279F, 2.2069F));
        body.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(108, 62).addBox(-2.0759F, -0.8883F, 0.0F, 4.1429F, 1.5608F, 0.0F, N), PartPose.offsetAndRotation(-1.8F, -17.45F, -2.0F, -3.0495F, 1.3398F, -2.209F));
        body.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(117, 62).addBox(-2.067F, -0.8883F, 0.0F, 4.1429F, 1.5608F, 0.0F, N), PartPose.offsetAndRotation(1.8F, -17.45F, -2.0F, -3.0495F, -1.3398F, 2.209F));
        body.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(98, 11).addBox(-4.2185F, -2.8654F, 0.0F, 9.1564F, 6.126F, 0.06F, NS), PartPose.offsetAndRotation(3.68F, -14.64F, -5.48F, -3.1136F, -1.3732F, 3.0077F));
        body.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(12, 14).addBox(-3.7796F, -2.5008F, 0.0F, 8.6145F, 5.1217F, 0.06F, NS), PartPose.offsetAndRotation(2.6F, -14.1F, 6.3F, 2.0318F, -1.5142F, -2.1663F));
        body.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(54, 13).addBox(-4.9378F, -2.8654F, 0.0F, 9.1564F, 6.126F, 0.06F, NS), PartPose.offsetAndRotation(-3.68F, -14.64F, -5.48F, -3.1136F, 1.3732F, -3.0077F));
        body.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(30, 14).addBox(-4.8348F, -2.5008F, 0.0F, 8.6145F, 5.1217F, 0.06F, NS), PartPose.offsetAndRotation(-2.6F, -14.1F, 6.3F, 2.0318F, 1.5142F, 2.1663F));
        body.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(32, 59).addBox(-3.2575F, -0.8872F, 0.0F, 6.5141F, 1.8236F, 0.0F, N), PartPose.offsetAndRotation(-0.875F, -17.55F, 11.8F, -0.289F, -1.4442F, -1.4494F));
        body.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(46, 60).addBox(-3.2567F, -0.8872F, 0.0F, 6.5141F, 1.8236F, 0.0F, N), PartPose.offsetAndRotation(0.875F, -17.55F, 11.8F, -0.289F, 1.4442F, 1.4494F));
        body.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(60, 60).addBox(-3.3584F, -0.6508F, 0.0F, 6.6526F, 1.707F, 0.0F, N), PartPose.offsetAndRotation(-0.65F, -18.4F, 18.2F, -0.84F, -1.3772F, -0.8741F));
        body.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(74, 60).addBox(-3.2942F, -0.6508F, 0.0F, 6.6526F, 1.707F, 0.0F, N), PartPose.offsetAndRotation(0.65F, -18.4F, 18.2F, -0.84F, 1.3772F, 0.8741F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(26, 71).addBox(-2.4F, -15.6F, -7.6F, 4.8F, 1.0F, 0.0F, N)
            .texOffs(106, 71).addBox(-2.2F, -18.2F, -7.6F, 4.4F, 1.0F, 0.0F, N)
            .texOffs(113, 72).addBox(-1.2F, -18.4F, -7.6F, 2.4F, 0.2F, 0.0F, N)
            .texOffs(115, 71).addBox(-2.1F, -16.6F, 8.6F, 4.2F, 0.6F, 0.0F, N)
            .texOffs(0, 72).addBox(-2.1F, -17.0F, 8.6F, 4.2F, 0.4F, 0.0F, N)
            .texOffs(35, 72).addBox(-1.8F, -17.3F, 8.6F, 3.6F, 0.3F, 0.0F, N), PartPose.ZERO);
        body_detail.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(77, 64).addBox(-1.836F, -0.7556F, 0.0F, 3.6665F, 1.4126F, 0.0F, N), PartPose.offsetAndRotation(-0.65F, -18.4F, -5.8F, -0.6645F, 1.4957F, 0.7523F));
        body_detail.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(85, 64).addBox(-1.8305F, -0.7556F, 0.0F, 3.6665F, 1.4126F, 0.0F, N), PartPose.offsetAndRotation(0.65F, -18.4F, -5.8F, -0.6645F, -1.4957F, -0.7523F));
        body_detail.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(0, 63).addBox(-2.0772F, -0.6542F, 0.0F, 4.162F, 1.4136F, 0.0F, N), PartPose.offsetAndRotation(-0.65F, -17.975F, -2.0F, -3.0645F, -1.3122F, 1.3762F));
        body_detail.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(9, 63).addBox(-2.0848F, -0.6542F, 0.0F, 4.162F, 1.4136F, 0.0F, N), PartPose.offsetAndRotation(0.65F, -17.975F, -2.0F, -3.0645F, 1.3122F, -1.3762F));
        body_detail.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(36, 71).addBox(-2.3F, -0.5F, 0.0F, 4.6F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -14.7F, 0.0F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(10, 61).addBox(-2.3F, -0.7F, 0.0F, 4.6F, 1.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -15.9F, 0.0F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(27, 72).addBox(-2.0F, -0.4F, 0.0F, 4.0F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -17.0F, 0.0F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(118, 72).addBox(-1.2F, -0.0667F, 0.0F, 2.4F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -17.4333F, 0.0F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(104, 69).addBox(-3.2678F, -0.3546F, 0.0F, 6.5288F, 0.6657F, 0.0F, N), PartPose.offsetAndRotation(-1.9F, -16.725F, 11.8F, 0.9782F, -1.4323F, -1.482F));
        body_detail.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(0, 70).addBox(-3.2609F, -0.3546F, 0.0F, 6.5288F, 0.6657F, 0.0F, N), PartPose.offsetAndRotation(1.9F, -16.725F, 11.8F, 0.9782F, 1.4323F, 1.482F));
        body_detail.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(14, 70).addBox(-3.2524F, -0.2485F, 0.0F, 6.5048F, 0.497F, 0.0F, N), PartPose.offsetAndRotation(-1.9F, -17.2F, 11.8F, 1.0483F, 1.4455F, 1.6952F));
        body_detail.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(28, 70).addBox(-3.2524F, -0.2485F, 0.0F, 6.5048F, 0.497F, 0.0F, N), PartPose.offsetAndRotation(1.9F, -17.2F, 11.8F, 1.0483F, -1.4455F, -1.6952F));
        body_detail.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(42, 70).addBox(-3.3141F, -0.3451F, 0.0F, 6.6145F, 0.5797F, 0.0F, N), PartPose.offsetAndRotation(-1.425F, -17.75F, 18.2F, 0.4527F, -1.3381F, -1.0221F));
        body_detail.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(56, 70).addBox(-3.3004F, -0.3451F, 0.0F, 6.6145F, 0.5797F, 0.0F, N), PartPose.offsetAndRotation(1.425F, -17.75F, 18.2F, 0.4527F, 1.3381F, 1.0221F));
        body_detail.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(70, 70).addBox(-3.3092F, -0.278F, 0.0F, 6.6337F, 0.488F, 0.0F, N), PartPose.offsetAndRotation(-1.425F, -18.125F, 18.2F, 1.6295F, 1.3524F, 2.2484F));
        body_detail.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(84, 70).addBox(-3.3245F, -0.278F, 0.0F, 6.6337F, 0.488F, 0.0F, N), PartPose.offsetAndRotation(1.425F, -18.125F, 18.2F, 1.6295F, -1.3524F, -2.2484F));
        body_detail.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(5, 73).addBox(-1.1F, -0.15F, 0.0F, 2.2F, 0.3F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -18.35F, 21.4F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(10, 73).addBox(-1.1F, -0.15F, 0.0F, 2.2F, 0.3F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -18.65F, 21.4F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(35, 73).addBox(-0.9F, -0.0667F, 0.0F, 1.8F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -18.8333F, 21.4F, 3.1416F, 0.0F, 3.1416F));
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(117, 15).addBox(1.5F, -16.0F, -7.8F, 2.4F, 4.6F, 1.0F, CubeDeformation.NONE)
            .texOffs(109, 35).addBox(2.3F, -7.8F, 0.6F, 2.6F, 0.6F, 1.6F, NSEDU)
            .texOffs(110, 18).addBox(-3.9F, -16.0F, -7.8F, 2.4F, 4.6F, 1.0F, CubeDeformation.NONE)
            .texOffs(118, 35).addBox(-4.9F, -7.8F, 0.6F, 2.6F, 0.6F, 1.6F, NSWDU)
            .texOffs(54, 0).addBox(-2.3F, -9.6F, -5.6F, 4.6F, 5.0F, 7.8F, CubeDeformation.NONE)
            .texOffs(12, 20).addBox(-1.8F, -14.7F, -16.3F, 3.6F, 2.6F, 1.7F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(62, 66).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -18.2F, -4.6F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(66, 66).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -19.3F, -4.6F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(21, 35).addBox(-3.4371F, -0.9903F, 0.0F, 6.5904F, 2.957F, 0.0F, N), PartPose.offsetAndRotation(3.895F, -14.9F, -5.7F, -2.8006F, -1.3755F, 2.6431F));
        trim.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(0, 21).addBox(-2.6461F, -1.9606F, 0.0F, 5.4013F, 3.9218F, 0.0F, N), PartPose.offsetAndRotation(2.865F, -13.85F, 6.25F, 3.0427F, -1.5474F, 3.1364F));
        trim.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(85, 38).addBox(10.4F, -7.9F, -2.4F, 2.2F, 1.7F, 1.0F, CubeDeformation.NONE)
            .texOffs(92, 38).addBox(10.4F, -7.9F, 1.4F, 2.2F, 1.7F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(35, 35).addBox(-3.1533F, -0.9903F, 0.0F, 6.5904F, 2.957F, 0.0F, N), PartPose.offsetAndRotation(-3.895F, -14.9F, -5.7F, -2.8006F, 1.3755F, -2.6431F));
        trim.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(117, 21).addBox(-2.7552F, -1.9606F, 0.0F, 5.4013F, 3.9218F, 0.0F, N), PartPose.offsetAndRotation(-2.865F, -13.85F, 6.25F, 3.0427F, 1.5474F, -3.1364F));
        trim.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(51, 20).addBox(-6.4091F, -2.2443F, 0.0F, 12.7541F, 3.5908F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -17.1F, 15.0F, 2.7596F, -1.3814F, -1.1825F));
        trim.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(40, 62).addBox(-2.4413F, -0.9942F, 0.0F, 4.8446F, 1.6938F, 0.0F, N), PartPose.offsetAndRotation(-0.7F, -18.4F, -2.3F, -2.2613F, 1.3828F, -0.8237F));
        trim.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(50, 62).addBox(-2.4032F, -0.9942F, 0.0F, 4.8446F, 1.6938F, 0.0F, N), PartPose.offsetAndRotation(0.7F, -18.4F, -2.3F, -2.2613F, -1.3828F, 0.8237F));
        trim.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(38, 55).addBox(-4.5033F, -0.8559F, 0.0F, 9.0067F, 1.7117F, 0.0F, N), PartPose.offsetAndRotation(-0.85F, -18.2F, 4.5F, 0.1171F, 1.5486F, 1.5708F));
        trim.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(57, 56).addBox(-4.5033F, -0.8559F, 0.0F, 9.0067F, 1.7117F, 0.0F, N), PartPose.offsetAndRotation(0.85F, -18.2F, 4.5F, -0.1171F, 1.5486F, 1.5708F));
        trim.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(107, 64).addBox(-1.6123F, -0.7472F, 0.0F, 3.1985F, 1.6967F, 0.0F, N), PartPose.offsetAndRotation(-0.75F, -18.275F, 10.5F, -1.7455F, -1.4369F, 0.0735F));
        trim.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(114, 64).addBox(-1.5862F, -0.7472F, 0.0F, 3.1985F, 1.6967F, 0.0F, N), PartPose.offsetAndRotation(0.75F, -18.275F, 10.5F, -1.7455F, 1.4369F, -0.0735F));
        trim.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(42, 20).addBox(-2.25F, -2.25F, 0.0F, 4.5F, 4.5F, 0.0F, N), PartPose.offsetAndRotation(-3.1F, -6.8F, -1.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(69, 24).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(3.0F, -6.8F, -2.6F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(112, 0).addBox(-1.9F, -13.0F, -5.4F, 3.8F, 3.8F, 3.6F, NSWE), PartPose.offsetAndRotation(0.0F, -0.5886F, 1.2175F, 0.1396F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(98, 18).addBox(-2.1F, 1.6F, -14.6F, 4.2F, 4.0F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -0.5886F, 1.2175F, -1.4312F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(100, 0).addBox(-2.4F, -2.6F, -3.8F, 4.8F, 9.6F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(0, 25).addBox(-2.4F, -1.7F, -0.3F, 4.8F, 3.4F, 0.6F, NSWED), PartPose.offsetAndRotation(0.0F, -4.9F, -7.1F, 0.2443F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(25, 44).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-3.7F, -12.9168F, 2.6087F, 0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(30, 44).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-3.7F, -15.1623F, 13.1727F, 2.9322F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(3, 67).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-3.7F, -15.287F, 13.7596F, 2.9322F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(35, 44).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -8.4F, 4.1F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(35, 44).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -8.8F, 4.1F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(35, 44).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -9.3F, 3.82F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(35, 44).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -9.7F, 3.82F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(35, 44).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -10.2F, 3.54F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(35, 44).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -10.6F, 3.54F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(35, 44).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -11.1F, 3.26F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(35, 44).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -11.5F, 3.26F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(35, 44).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -12.0F, 2.98F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(35, 44).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -12.4F, 2.98F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(35, 44).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -12.9F, 2.7F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(35, 44).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -13.3F, 2.7F, -1.5708F, 0.0F, 0.0F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(120, 38).addBox(2.0F, -16.35F, 18.4F, 1.5F, 1.1F, 1.2F, CubeDeformation.NONE)
            .texOffs(0, 73).addBox(-2.2F, -16.0F, 18.8F, 1.6F, 0.4F, 0.4F, NSEDU)
            .texOffs(0, 41).addBox(-3.5F, -16.35F, 18.4F, 1.5F, 1.1F, 1.2F, CubeDeformation.NONE)
            .texOffs(95, 72).addBox(-1.5F, -17.8F, -4.6F, 3.0F, 0.8F, 0.0F, N)
            .texOffs(101, 72).addBox(-1.5F, -18.6F, -4.6F, 3.0F, 0.8F, 0.0F, N)
            .texOffs(15, 73).addBox(-1.1F, -18.8F, -4.6F, 2.2F, 0.2F, 0.0F, N)
            .texOffs(6, 41).addBox(2.8F, -13.95F, -16.0F, 1.5F, 1.1F, 1.2F, CubeDeformation.NONE)
            .texOffs(43, 73).addBox(-3.0F, -13.6F, -15.6F, 1.4F, 0.4F, 0.4F, NSDU)
            .texOffs(12, 41).addBox(-4.3F, -13.95F, -16.0F, 1.5F, 1.1F, 1.2F, CubeDeformation.NONE), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(30, 65).addBox(-0.3314F, -0.8F, -0.55F, 0.6627F, 0.8F, 1.1F, D), PartPose.offsetAndRotation(0.0F, -18.75F, -4.6F, -1.5708F, 0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(34, 66).addBox(-0.3314F, -0.8F, -0.55F, 0.6627F, 0.8F, 1.1F, D), PartPose.offsetAndRotation(0.0F, -18.75F, -4.6F, -1.5708F, 1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(38, 66).addBox(-0.3314F, -0.8F, -0.55F, 0.6627F, 0.8F, 1.1F, D), PartPose.offsetAndRotation(0.0F, -18.75F, -4.6F, 1.5708F, 1.1781F, 3.1416F));
        trim_detail.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(42, 66).addBox(-0.3314F, -0.8F, -0.55F, 0.6627F, 0.8F, 1.1F, D), PartPose.offsetAndRotation(0.0F, -18.75F, -4.6F, 1.5708F, 0.3927F, 3.1416F));
        trim_detail.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(46, 66).addBox(-0.3314F, -0.8F, -0.55F, 0.6627F, 0.8F, 1.1F, D), PartPose.offsetAndRotation(0.0F, -18.75F, -4.6F, 1.5708F, -0.3927F, -3.1416F));
        trim_detail.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(50, 66).addBox(-0.3314F, -0.8F, -0.55F, 0.6627F, 0.8F, 1.1F, D), PartPose.offsetAndRotation(0.0F, -18.75F, -4.6F, 1.5708F, -1.1781F, -3.1416F));
        trim_detail.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(54, 66).addBox(-0.3314F, -0.8F, -0.55F, 0.6627F, 0.8F, 1.1F, D), PartPose.offsetAndRotation(0.0F, -18.75F, -4.6F, -1.5708F, -1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(58, 66).addBox(-0.3314F, -0.8F, -0.55F, 0.6627F, 0.8F, 1.1F, D), PartPose.offsetAndRotation(0.0F, -18.75F, -4.6F, -1.5708F, -0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(70, 44).addBox(-6.2642F, -0.45F, -0.45F, 12.5284F, 0.9F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(1.2F, -11.2F, -7.8F, -1.5708F, 0.1281F, -1.6352F));
        trim_detail.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(46, 47).addBox(-4.8135F, -0.45F, -0.45F, 9.627F, 0.9F, 0.9F, NSWDU), PartPose.offsetAndRotation(1.8F, -4.7F, -2.2F, -2.1601F, 1.4958F, -2.1588F));
        trim_detail.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(0, 47).addBox(-5.1247F, -0.5F, -0.5F, 10.2494F, 1.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(1.95F, -9.5F, 3.1F, -1.5708F, 0.0977F, 1.561F));
        trim_detail.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(70, 46).addBox(-5.4408F, -0.35F, -0.35F, 10.8816F, 0.7F, 0.7F, NSWDU), PartPose.offsetAndRotation(1.65F, -14.6F, 8.8F, 1.5381F, 1.2722F, 1.5396F));
        trim_detail.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(96, 32).addBox(-4.6043F, -0.7F, -0.4F, 9.2087F, 1.4F, 0.8F, NSDU), PartPose.offsetAndRotation(1.9F, -7.2F, 7.2F, -1.5708F, 1.5273F, -1.5708F));
        trim_detail.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(123, 72).addBox(-0.8F, -0.2F, -0.2F, 1.6F, 0.4F, 0.4F, NSEDU), PartPose.offsetAndRotation(1.4F, -15.8F, 19.0F, -3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(97, 44).addBox(-6.2642F, -0.45F, -0.45F, 12.5284F, 0.9F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(-1.2F, -11.2F, -7.8F, -1.5708F, 0.1281F, -1.5064F));
        trim_detail.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(68, 48).addBox(-4.8135F, -0.45F, -0.45F, 9.627F, 0.9F, 0.9F, NSWDU), PartPose.offsetAndRotation(-1.8F, -4.7F, -2.2F, -0.9815F, 1.4958F, -0.9828F));
        trim_detail.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(23, 47).addBox(-5.1247F, -0.5F, -0.5F, 10.2494F, 1.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-1.95F, -9.5F, 3.1F, -1.5708F, 0.0977F, 1.5806F));
        trim_detail.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(94, 46).addBox(-5.4408F, -0.35F, -0.35F, 10.8816F, 0.7F, 0.7F, NSWDU), PartPose.offsetAndRotation(-1.65F, -14.6F, 8.8F, 1.6035F, 1.2722F, 1.602F));
        trim_detail.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(0, 35).addBox(-4.6043F, -0.7F, -0.4F, 9.2087F, 1.4F, 0.8F, NSDU), PartPose.offsetAndRotation(-1.9F, -7.2F, 7.2F, -1.5708F, 1.5273F, -1.5708F));
        trim_detail.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(46, 71).addBox(-2.3898F, -0.4581F, 0.0F, 4.7798F, 0.9817F, 0.0F, N), PartPose.offsetAndRotation(-1.675F, -17.025F, -2.3F, -2.7441F, -1.3641F, 2.3458F));
        trim_detail.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(56, 71).addBox(-2.39F, -0.4581F, 0.0F, 4.7798F, 0.9817F, 0.0F, N), PartPose.offsetAndRotation(1.675F, -17.025F, -2.3F, -2.7441F, 1.3641F, -2.3458F));
        trim_detail.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(20, 61).addBox(-2.4493F, -0.537F, 0.0F, 4.8839F, 1.0081F, 0.0F, N), PartPose.offsetAndRotation(-1.625F, -17.875F, -2.3F, -1.2865F, 1.3601F, -0.8055F));
        trim_detail.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(30, 61).addBox(-2.4345F, -0.537F, 0.0F, 4.8839F, 1.0081F, 0.0F, N), PartPose.offsetAndRotation(1.625F, -17.875F, -2.3F, -1.2865F, -1.3601F, 0.8055F));
        trim_detail.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(87, 68).addBox(-4.5111F, -0.4923F, 0.0F, 9.0222F, 0.9847F, 0.0F, N), PartPose.offsetAndRotation(-2.0F, -16.75F, 4.5F, 1.1525F, -1.5486F, -1.5708F));
        trim_detail.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(106, 68).addBox(-4.5111F, -0.4923F, 0.0F, 9.0222F, 0.9847F, 0.0F, N), PartPose.offsetAndRotation(2.0F, -16.75F, 4.5F, 1.1525F, 1.5486F, 1.5708F));
        trim_detail.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(0, 55).addBox(-4.5111F, -0.5147F, 0.0F, 9.0222F, 1.0294F, 0.0F, N), PartPose.offsetAndRotation(-1.95F, -17.65F, 4.5F, 1.0636F, 1.5486F, 1.5708F));
        trim_detail.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(19, 55).addBox(-4.5111F, -0.5147F, 0.0F, 9.0222F, 1.0294F, 0.0F, N), PartPose.offsetAndRotation(1.95F, -17.65F, 4.5F, 1.0636F, -1.5486F, -1.5708F));
        trim_detail.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(67, 72).addBox(-1.5929F, -0.5662F, 0.0F, 3.1633F, 0.977F, 0.0F, N), PartPose.offsetAndRotation(-1.775F, -17.075F, 10.5F, 0.547F, -1.3398F, -0.9956F));
        trim_detail.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(74, 72).addBox(-1.5704F, -0.5662F, 0.0F, 3.1633F, 0.977F, 0.0F, N), PartPose.offsetAndRotation(1.775F, -17.075F, 10.5F, 0.547F, 1.3398F, 0.9956F));
        trim_detail.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(93, 64).addBox(-1.5791F, -0.5838F, 0.0F, 3.1807F, 1.0149F, 0.0F, N), PartPose.offsetAndRotation(-1.725F, -17.825F, 10.5F, 2.1194F, 1.3732F, 2.6511F));
        trim_detail.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(100, 64).addBox(-1.6016F, -0.5838F, 0.0F, 3.1807F, 1.0149F, 0.0F, N), PartPose.offsetAndRotation(1.725F, -17.825F, 10.5F, 2.1194F, -1.3732F, -2.6511F));
        trim_detail.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(81, 72).addBox(-1.7F, -0.3F, 0.0F, 3.4F, 0.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -17.3F, 12.0F, 3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(88, 72).addBox(-1.7F, -0.3F, 0.0F, 3.4F, 0.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -17.9F, 12.0F, 3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(107, 72).addBox(-1.3F, -0.0667F, 0.0F, 2.6F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -18.2333F, 12.0F, 3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(52, 41).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(-2.6F, -6.8F, -1.0F, -1.5708F, -1.2566F, 1.5708F));
        trim_detail.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(57, 41).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(-2.6F, -6.8F, -1.0F, -1.5708F, -0.6283F, 1.5708F));
        trim_detail.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(62, 41).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(-2.6F, -6.8F, -1.0F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(67, 41).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(-2.6F, -6.8F, -1.0F, -1.5708F, 0.6283F, 1.5708F));
        trim_detail.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(72, 41).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(-2.6F, -6.8F, -1.0F, -1.5708F, 1.2566F, 1.5708F));
        trim_detail.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(77, 41).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(-2.6F, -6.8F, -1.0F, 1.5708F, 1.2566F, -1.5708F));
        trim_detail.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(82, 41).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(-2.6F, -6.8F, -1.0F, 1.5708F, 0.6283F, -1.5708F));
        trim_detail.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(87, 41).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(-2.6F, -6.8F, -1.0F, 1.5708F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(92, 41).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(-2.6F, -6.8F, -1.0F, 1.5708F, -0.6283F, -1.5708F));
        trim_detail.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(97, 41).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(-2.6F, -6.8F, -1.0F, 1.5708F, -1.2566F, -1.5708F));
        trim_detail.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(102, 41).addBox(-0.5524F, -1.7F, -0.45F, 1.1047F, 1.7F, 0.9F, D), PartPose.offsetAndRotation(2.55F, -6.8F, -2.6F, -1.5708F, -1.2566F, 1.5708F));
        trim_detail.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(107, 41).addBox(-0.5524F, -1.7F, -0.45F, 1.1047F, 1.7F, 0.9F, D), PartPose.offsetAndRotation(2.55F, -6.8F, -2.6F, -1.5708F, -0.6283F, 1.5708F));
        trim_detail.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(112, 41).addBox(-0.5524F, -1.7F, -0.45F, 1.1047F, 1.7F, 0.9F, D), PartPose.offsetAndRotation(2.55F, -6.8F, -2.6F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(117, 41).addBox(-0.5524F, -1.7F, -0.45F, 1.1047F, 1.7F, 0.9F, D), PartPose.offsetAndRotation(2.55F, -6.8F, -2.6F, -1.5708F, 0.6283F, 1.5708F));
        trim_detail.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(122, 41).addBox(-0.5524F, -1.7F, -0.45F, 1.1047F, 1.7F, 0.9F, D), PartPose.offsetAndRotation(2.55F, -6.8F, -2.6F, -1.5708F, 1.2566F, 1.5708F));
        trim_detail.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(0, 44).addBox(-0.5524F, -1.7F, -0.45F, 1.1047F, 1.7F, 0.9F, D), PartPose.offsetAndRotation(2.55F, -6.8F, -2.6F, 1.5708F, 1.2566F, -1.5708F));
        trim_detail.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(5, 44).addBox(-0.5524F, -1.7F, -0.45F, 1.1047F, 1.7F, 0.9F, D), PartPose.offsetAndRotation(2.55F, -6.8F, -2.6F, 1.5708F, 0.6283F, -1.5708F));
        trim_detail.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(10, 44).addBox(-0.5524F, -1.7F, -0.45F, 1.1047F, 1.7F, 0.9F, D), PartPose.offsetAndRotation(2.55F, -6.8F, -2.6F, 1.5708F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(15, 44).addBox(-0.5524F, -1.7F, -0.45F, 1.1047F, 1.7F, 0.9F, D), PartPose.offsetAndRotation(2.55F, -6.8F, -2.6F, 1.5708F, -0.6283F, -1.5708F));
        trim_detail.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(20, 44).addBox(-0.5524F, -1.7F, -0.45F, 1.1047F, 1.7F, 0.9F, D), PartPose.offsetAndRotation(2.55F, -6.8F, -2.6F, 1.5708F, -1.2566F, -1.5708F));
        trim_detail.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(70, 66).addBox(-0.5F, -15.4F, -4.2F, 1.0F, 1.0F, 1.0F, NS), PartPose.offsetAndRotation(0.0F, -0.5886F, 1.2175F, 0.1396F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(0, 38).addBox(-1.6125F, -0.55F, -0.55F, 3.2249F, 1.1F, 1.1F, NSWDU), PartPose.offsetAndRotation(-1.4F, -12.0F, -6.4F, 1.0776F, -0.8393F, -1.1903F));
        trim_detail.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(9, 38).addBox(-1.5725F, -0.55F, -0.55F, 3.1449F, 1.1F, 1.1F, NSWDU), PartPose.offsetAndRotation(-1.4F, -12.0F, -6.4F, 0.2922F, -0.8393F, -1.1903F));
        trim_detail.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(99, 38).addBox(-1.0392F, -0.55F, -0.55F, 2.0785F, 1.1F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(-2.4F, -10.4F, -7.0F, -0.5236F, 0.6155F, -0.7854F));
        trim_detail.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(106, 38).addBox(-0.9992F, -0.55F, -0.55F, 1.9985F, 1.1F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(-2.4F, -10.4F, -7.0F, -1.309F, 0.6155F, -0.7854F));
        trim_detail.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(49, 35).addBox(-2.7532F, -0.55F, -0.55F, 5.5064F, 1.1F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(-3.2F, -10.3F, -3.7F, 1.1835F, 1.3739F, 1.1903F));
        trim_detail.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(63, 35).addBox(-2.7132F, -0.55F, -0.55F, 5.4264F, 1.1F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(-3.2F, -10.3F, -3.7F, 0.3981F, 1.3739F, 1.1903F));
        trim_detail.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(117, 29).addBox(-2.0131F, -0.55F, -0.55F, 4.0262F, 1.1F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(-3.35F, -11.7F, 0.8F, 1.6328F, 1.1065F, 1.6263F));
        trim_detail.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(117, 32).addBox(-1.9731F, -0.55F, -0.55F, 3.9462F, 1.1F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(-3.35F, -11.7F, 0.8F, 0.8474F, 1.1065F, 1.6263F));
        trim_detail.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(0, 29).addBox(-5.4F, -1.15F, -0.4763F, 10.8F, 1.15F, 0.9527F, D), PartPose.offsetAndRotation(-3.7F, -14.0396F, 7.8907F, 1.9635F, -1.3614F, -1.5708F));
        trim_detail.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(24, 29).addBox(-5.4F, -1.15F, -0.4763F, 10.8F, 1.15F, 0.9527F, D), PartPose.offsetAndRotation(-3.7F, -14.0396F, 7.8907F, 2.7489F, -1.3614F, -1.5708F));
        trim_detail.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(61, 29).addBox(-5.4F, -1.15F, -0.4763F, 10.8F, 1.15F, 0.9527F, D), PartPose.offsetAndRotation(-3.7F, -14.0396F, 7.8907F, -2.7489F, -1.3614F, -1.5708F));
        trim_detail.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(85, 29).addBox(-5.4F, -1.15F, -0.4763F, 10.8F, 1.15F, 0.9527F, D), PartPose.offsetAndRotation(-3.7F, -14.0396F, 7.8907F, -1.9635F, -1.3614F, -1.5708F));
        trim_detail.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(0, 32).addBox(-5.4F, -1.15F, -0.4763F, 10.8F, 1.15F, 0.9527F, D), PartPose.offsetAndRotation(-3.7F, -14.0396F, 7.8907F, -1.1781F, -1.3614F, -1.5708F));
        trim_detail.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(24, 32).addBox(-5.4F, -1.15F, -0.4763F, 10.8F, 1.15F, 0.9527F, D), PartPose.offsetAndRotation(-3.7F, -14.0396F, 7.8907F, -0.3927F, -1.3614F, -1.5708F));
        trim_detail.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(48, 32).addBox(-5.4F, -1.15F, -0.4763F, 10.8F, 1.15F, 0.9527F, D), PartPose.offsetAndRotation(-3.7F, -14.0396F, 7.8907F, 0.3927F, -1.3614F, -1.5708F));
        trim_detail.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(72, 32).addBox(-5.4F, -1.15F, -0.4763F, 10.8F, 1.15F, 0.9527F, D), PartPose.offsetAndRotation(-3.7F, -14.0396F, 7.8907F, 1.1781F, -1.3614F, -1.5708F));
        trim_detail.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(102, 66).addBox(-0.2899F, -0.7F, -0.4F, 0.5799F, 0.7F, 0.8F, D), PartPose.offsetAndRotation(-3.7F, -15.2039F, 13.3684F, 0.1939F, -0.0796F, 0.3849F));
        trim_detail.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(105, 66).addBox(-0.2899F, -0.7F, -0.4F, 0.5799F, 0.7F, 0.8F, D), PartPose.offsetAndRotation(-3.7F, -15.2039F, 13.3684F, 0.0812F, -0.1933F, 1.1702F));
        trim_detail.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(108, 66).addBox(-0.2899F, -0.7F, -0.4F, 0.5799F, 0.7F, 0.8F, D), PartPose.offsetAndRotation(-3.7F, -15.2039F, 13.3684F, -0.0812F, -0.1933F, 1.9714F));
        trim_detail.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(111, 66).addBox(-0.2899F, -0.7F, -0.4F, 0.5799F, 0.7F, 0.8F, D), PartPose.offsetAndRotation(-3.7F, -15.2039F, 13.3684F, -0.1939F, -0.0796F, 2.7566F));
        trim_detail.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(114, 66).addBox(-0.2899F, -0.7F, -0.4F, 0.5799F, 0.7F, 0.8F, D), PartPose.offsetAndRotation(-3.7F, -15.2039F, 13.3684F, -0.1939F, 0.0796F, -2.7566F));
        trim_detail.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(117, 66).addBox(-0.2899F, -0.7F, -0.4F, 0.5799F, 0.7F, 0.8F, D), PartPose.offsetAndRotation(-3.7F, -15.2039F, 13.3684F, -0.0812F, 0.1933F, -1.9714F));
        trim_detail.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(120, 66).addBox(-0.2899F, -0.7F, -0.4F, 0.5799F, 0.7F, 0.8F, D), PartPose.offsetAndRotation(-3.7F, -15.2039F, 13.3684F, 0.0812F, 0.1933F, -1.1702F));
        trim_detail.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(123, 66).addBox(-0.2899F, -0.7F, -0.4F, 0.5799F, 0.7F, 0.8F, D), PartPose.offsetAndRotation(-3.7F, -15.2039F, 13.3684F, 0.1939F, 0.0796F, -0.3849F));
        trim_detail.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(60, 62).addBox(5.6F, -13.6F, 4.75F, 4.6F, 1.2F, 0.2F, SWEDU), PartPose.offsetAndRotation(0.0F, 0.3397F, 2.7684F, 1.5708F, -1.3614F, -1.5708F));
        trim_detail.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(112, 48).addBox(-3.4482F, -0.45F, -0.45F, 6.8964F, 0.9F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -10.9F, 3.4F, -1.5708F, -0.2942F, 1.5708F));
        trim_detail.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -8.6F, 4.1F, -1.5708F, 0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -8.6F, 4.1F, -1.5708F, 1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -8.6F, 4.1F, 1.5708F, 1.1781F, 3.1416F));
        trim_detail.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -8.6F, 4.1F, 1.5708F, 0.3927F, 3.1416F));
        trim_detail.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -8.6F, 4.1F, 1.5708F, -0.3927F, -3.1416F));
        trim_detail.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -8.6F, 4.1F, 1.5708F, -1.1781F, -3.1416F));
        trim_detail.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -8.6F, 4.1F, -1.5708F, -1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -8.6F, 4.1F, -1.5708F, -0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -9.5F, 3.82F, -1.5708F, 0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -9.5F, 3.82F, -1.5708F, 1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -9.5F, 3.82F, 1.5708F, 1.1781F, 3.1416F));
        trim_detail.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -9.5F, 3.82F, 1.5708F, 0.3927F, 3.1416F));
        trim_detail.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -9.5F, 3.82F, 1.5708F, -0.3927F, -3.1416F));
        trim_detail.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -9.5F, 3.82F, 1.5708F, -1.1781F, -3.1416F));
        trim_detail.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -9.5F, 3.82F, -1.5708F, -1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -9.5F, 3.82F, -1.5708F, -0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -10.4F, 3.54F, -1.5708F, 0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -10.4F, 3.54F, -1.5708F, 1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -10.4F, 3.54F, 1.5708F, 1.1781F, 3.1416F));
        trim_detail.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -10.4F, 3.54F, 1.5708F, 0.3927F, 3.1416F));
        trim_detail.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -10.4F, 3.54F, 1.5708F, -0.3927F, -3.1416F));
        trim_detail.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -10.4F, 3.54F, 1.5708F, -1.1781F, -3.1416F));
        trim_detail.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -10.4F, 3.54F, -1.5708F, -1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -10.4F, 3.54F, -1.5708F, -0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -11.3F, 3.26F, -1.5708F, 0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -11.3F, 3.26F, -1.5708F, 1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -11.3F, 3.26F, 1.5708F, 1.1781F, 3.1416F));
        trim_detail.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -11.3F, 3.26F, 1.5708F, 0.3927F, 3.1416F));
        trim_detail.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -11.3F, 3.26F, 1.5708F, -0.3927F, -3.1416F));
        trim_detail.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -11.3F, 3.26F, 1.5708F, -1.1781F, -3.1416F));
        trim_detail.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -11.3F, 3.26F, -1.5708F, -1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -11.3F, 3.26F, -1.5708F, -0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -12.2F, 2.98F, -1.5708F, 0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -12.2F, 2.98F, -1.5708F, 1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -12.2F, 2.98F, 1.5708F, 1.1781F, 3.1416F));
        trim_detail.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -12.2F, 2.98F, 1.5708F, 0.3927F, 3.1416F));
        trim_detail.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -12.2F, 2.98F, 1.5708F, -0.3927F, -3.1416F));
        trim_detail.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -12.2F, 2.98F, 1.5708F, -1.1781F, -3.1416F));
        trim_detail.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -12.2F, 2.98F, -1.5708F, -1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -12.2F, 2.98F, -1.5708F, -0.3927F, 0.0F));
    }

    private static void trim2(PartDefinition root) {
        PartDefinition trim_detail = root.getChild("trim").getChild("detail");
        trim_detail.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -13.1F, 2.7F, -1.5708F, 0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -13.1F, 2.7F, -1.5708F, 1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -13.1F, 2.7F, 1.5708F, 1.1781F, 3.1416F));
        trim_detail.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -13.1F, 2.7F, 1.5708F, 0.3927F, 3.1416F));
        trim_detail.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -13.1F, 2.7F, 1.5708F, -0.3927F, -3.1416F));
        trim_detail.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -13.1F, 2.7F, 1.5708F, -1.1781F, -3.1416F));
        trim_detail.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -13.1F, 2.7F, -1.5708F, -1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(6, 67).addBox(-0.4142F, -1.0F, -0.2F, 0.8284F, 1.0F, 0.4F, D), PartPose.offsetAndRotation(0.0F, -13.1F, 2.7F, -1.5708F, -0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(0, 69).addBox(2.8F, -8.2F, -2.5F, 8.2F, 0.6F, 0.24F, NSEDU)
            .texOffs(87, 69).addBox(2.8F, -6.3F, -2.5F, 8.2F, 0.6F, 0.24F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(20, 73).addBox(-0.9434F, -0.25F, -0.25F, 1.8868F, 0.5F, 0.5F, NSWDU), PartPose.offsetAndRotation(3.1F, -7.0F, -4.2F, -3.1416F, -1.0122F, 3.1416F));
        trim_detail.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(18, 63).addBox(-1.9105F, -0.3F, -0.3F, 3.821F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-3.2F, -11.6F, 0.9F, -1.5708F, 0.2648F, 1.3521F));
        trim_detail.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(88, 60).addBox(-3.0676F, -0.4F, -0.4F, 6.1351F, 0.8F, 0.8F, NSWDU), PartPose.offsetAndRotation(0.0F, -14.6F, -11.9F, 1.5708F, 1.2387F, 1.5708F));
        trim_detail.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(39, 73).addBox(-0.7F, -0.2F, -0.2F, 1.4F, 0.4F, 0.4F, NSDU), PartPose.offsetAndRotation(2.3F, -13.4F, -15.4F, -3.1416F, 0.0F, 3.1416F));
    }

    private static void signalL(PartDefinition root) {
        root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(42, 41).addBox(1.97F, -16.38F, 18.87F, 1.56F, 1.16F, 0.88F, CubeDeformation.NONE)
            .texOffs(50, 44).addBox(2.77F, -13.98F, -16.15F, 1.56F, 1.16F, 0.88F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void signalR(PartDefinition root) {
        root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(47, 41).addBox(-3.53F, -16.38F, 18.87F, 1.56F, 1.16F, 0.88F, CubeDeformation.NONE)
            .texOffs(55, 44).addBox(-4.33F, -13.98F, -16.15F, 1.56F, 1.16F, 0.88F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create()
            .texOffs(61, 38).addBox(-1.5F, -14.4F, -16.6F, 3.0F, 2.0F, 1.0F, NWEDU), PartPose.offset(0.0F, 24.0F, 0.0F));
        lights.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(14, 65).addBox(-0.9F, -18.4F, 20.8F, 1.8F, 1.0F, 0.8F, CubeDeformation.NONE), PartPose.ZERO);
    }

    private static void fork(PartDefinition root) {
        PartDefinition fork = root.addOrReplaceChild("fork", CubeListBuilder.create(), PartPose.offset(0.0F, 17.0F, -12.0F));
        fork.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(117, 8).addBox(1.3F, -11.4F, -14.0F, 1.8F, 6.0F, 0.6F, CubeDeformation.NONE)
            .texOffs(29, 25).addBox(1.4F, -6.8F, -13.8F, 1.6F, 1.8F, 1.6F, CubeDeformation.NONE)
            .texOffs(122, 8).addBox(-3.1F, -11.4F, -14.0F, 1.8F, 6.0F, 0.6F, CubeDeformation.NONE)
            .texOffs(36, 25).addBox(-3.0F, -6.8F, -13.8F, 1.6F, 1.8F, 1.6F, CubeDeformation.NONE)
            .texOffs(77, 21).addBox(-3.2F, -19.6F, -14.2F, 6.4F, 1.0F, 2.4F, CubeDeformation.NONE)
            .texOffs(51, 24).addBox(-3.2F, -23.1F, -14.2F, 6.4F, 0.9F, 2.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 11.9904F, 7.6157F, -0.4538F, 0.0F, 0.0F));
        fork.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(74, 66).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(2.2F, -5.0332F, 1.4549F, 1.117F, 0.0F, 0.0F));
        fork.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(18, 38).addBox(-2.0F, -1.0F, -0.25F, 4.0F, 2.0F, 0.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(7.4F, -17.4409F, 5.6707F, -0.4658F, -0.2192F, 0.1089F));
        fork.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(82, 66).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-2.2F, -5.0332F, 1.4549F, 1.117F, 0.0F, 0.0F));
        fork.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(27, 38).addBox(-2.0F, -1.0F, -0.25F, 4.0F, 2.0F, 0.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(-7.4F, -17.4409F, 5.6707F, -0.4658F, 0.2192F, -0.1089F));
        fork.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(21, 67).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(7.0F, -16.1871F, 7.7851F, -1.5708F, 1.117F, -1.5708F));
        fork.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(24, 67).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(9.6F, -16.1871F, 7.7851F, -1.5708F, -1.117F, 1.5708F));
        fork.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(45, 68).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(9.6F, -16.1871F, 7.7851F, -1.5708F, 1.117F, -1.5708F));
        fork.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(48, 68).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(10.0F, -16.1871F, 7.7851F, -1.5708F, -1.117F, 1.5708F));
        fork.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(51, 68).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-7.0F, -16.1871F, 7.7851F, -1.5708F, -1.117F, 1.5708F));
        fork.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(54, 68).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-9.6F, -16.1871F, 7.7851F, -1.5708F, 1.117F, -1.5708F));
        fork.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(75, 68).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-9.6F, -16.1871F, 7.7851F, -1.5708F, -1.117F, 1.5708F));
        fork.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(78, 68).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-10.0F, -16.1871F, 7.7851F, -1.5708F, 1.117F, -1.5708F));
        fork.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(0, 14).addBox(-2.9F, -3.8667F, 0.0F, 5.8F, 6.8F, 0.06F, NS), PartPose.offsetAndRotation(0.0F, -12.9089F, 3.4047F, -0.4538F, 0.0F, 0.0F));
        fork.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(70, 62).addBox(-2.4901F, -1.1239F, 0.0F, 4.9049F, 1.8025F, 0.0F, N), PartPose.offsetAndRotation(-0.675F, -9.675F, -7.3F, -0.5999F, 1.3064F, 0.7712F));
        fork.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(80, 62).addBox(-2.4149F, -1.1239F, 0.0F, 4.9049F, 1.8025F, 0.0F, N), PartPose.offsetAndRotation(0.675F, -9.675F, -7.3F, -0.5999F, -1.3064F, -0.7712F));
        fork.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(102, 60).addBox(-3.2156F, -0.9124F, 0.0F, 6.4312F, 1.8247F, 0.0F, N), PartPose.offsetAndRotation(-0.9F, -9.95F, -1.8F, -2.9768F, 1.5084F, -1.5708F));
        fork.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(115, 60).addBox(-3.2156F, -0.9124F, 0.0F, 6.4312F, 1.8247F, 0.0F, N), PartPose.offsetAndRotation(0.9F, -9.95F, -1.8F, 2.9768F, 1.5084F, -1.5708F));
        fork.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(11, 25).addBox(-2.4689F, -1.181F, 0.0F, 4.7959F, 3.1493F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -8.8F, -7.2F, 2.2264F, 1.3473F, 0.6435F));
        fork.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(95, 24).addBox(-3.1334F, -1.6498F, 0.0F, 6.2652F, 3.3996F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -8.9F, -1.9F, 0.2445F, 1.5044F, -1.3258F));
        PartDefinition fork_detail = fork.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(25, 73).addBox(-1.1F, -8.8F, -9.6F, 2.2F, 0.3F, 0.0F, N)
            .texOffs(30, 73).addBox(-1.1F, -9.1F, -9.6F, 2.2F, 0.3F, 0.0F, N)
            .texOffs(47, 73).addBox(-0.9F, -9.3F, -9.6F, 1.8F, 0.2F, 0.0F, N), PartPose.ZERO);
        fork_detail.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(110, 50).addBox(-3.6F, -0.65F, -0.2692F, 7.2F, 0.65F, 0.5385F, D), PartPose.offsetAndRotation(2.2F, -2.1571F, 0.0521F, -1.1781F, 0.4538F, 1.5708F));
        fork_detail.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(110, 52).addBox(-3.6F, -0.65F, -0.2692F, 7.2F, 0.65F, 0.5385F, D), PartPose.offsetAndRotation(2.2F, -2.1571F, 0.0521F, -0.3927F, 0.4538F, 1.5708F));
        fork_detail.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(110, 54).addBox(-3.6F, -0.65F, -0.2692F, 7.2F, 0.65F, 0.5385F, D), PartPose.offsetAndRotation(2.2F, -2.1571F, 0.0521F, 0.3927F, 0.4538F, 1.5708F));
        fork_detail.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(76, 56).addBox(-3.6F, -0.65F, -0.2692F, 7.2F, 0.65F, 0.5385F, D), PartPose.offsetAndRotation(2.2F, -2.1571F, 0.0521F, 1.1781F, 0.4538F, 1.5708F));
        fork_detail.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(92, 56).addBox(-3.6F, -0.65F, -0.2692F, 7.2F, 0.65F, 0.5385F, D), PartPose.offsetAndRotation(2.2F, -2.1571F, 0.0521F, 1.9635F, 0.4538F, 1.5708F));
        fork_detail.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(108, 56).addBox(-3.6F, -0.65F, -0.2692F, 7.2F, 0.65F, 0.5385F, D), PartPose.offsetAndRotation(2.2F, -2.1571F, 0.0521F, 2.7489F, 0.4538F, 1.5708F));
        fork_detail.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(0, 57).addBox(-3.6F, -0.65F, -0.2692F, 7.2F, 0.65F, 0.5385F, D), PartPose.offsetAndRotation(2.2F, -2.1571F, 0.0521F, -2.7489F, 0.4538F, 1.5708F));
        fork_detail.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(16, 57).addBox(-3.6F, -0.65F, -0.2692F, 7.2F, 0.65F, 0.5385F, D), PartPose.offsetAndRotation(2.2F, -2.1571F, 0.0521F, -1.9635F, 0.4538F, 1.5708F));
        fork_detail.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(90, 48).addBox(-5.0F, -0.95F, -0.3935F, 10.0F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(2.2F, -9.5272F, 3.6467F, -1.1781F, 0.4538F, 1.5708F));
        fork_detail.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(0, 49).addBox(-5.0F, -0.95F, -0.3935F, 10.0F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(2.2F, -9.5272F, 3.6467F, -0.3927F, 0.4538F, 1.5708F));
        fork_detail.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(22, 49).addBox(-5.0F, -0.95F, -0.3935F, 10.0F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(2.2F, -9.5272F, 3.6467F, 0.3927F, 0.4538F, 1.5708F));
        fork_detail.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(44, 49).addBox(-5.0F, -0.95F, -0.3935F, 10.0F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(2.2F, -9.5272F, 3.6467F, 1.1781F, 0.4538F, 1.5708F));
        fork_detail.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(66, 50).addBox(-5.0F, -0.95F, -0.3935F, 10.0F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(2.2F, -9.5272F, 3.6467F, 1.9635F, 0.4538F, 1.5708F));
        fork_detail.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(88, 50).addBox(-5.0F, -0.95F, -0.3935F, 10.0F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(2.2F, -9.5272F, 3.6467F, 2.7489F, 0.4538F, 1.5708F));
        fork_detail.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(0, 51).addBox(-5.0F, -0.95F, -0.3935F, 10.0F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(2.2F, -9.5272F, 3.6467F, -2.7489F, 0.4538F, 1.5708F));
        fork_detail.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(22, 51).addBox(-5.0F, -0.95F, -0.3935F, 10.0F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(2.2F, -9.5272F, 3.6467F, -1.9635F, 0.4538F, 1.5708F));
        fork_detail.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(27, 63).addBox(-1.7088F, -0.4F, -0.4F, 3.4176F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(2.8F, -15.9985F, 6.803F, -2.7132F, 0.1545F, 2.8165F));
        fork_detail.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(121, 64).addBox(-1.3342F, -0.4F, -0.4F, 2.6683F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(5.7F, -16.4063F, 7.3357F, -2.6775F, 0.2035F, -3.0408F));
        fork_detail.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(32, 57).addBox(-3.6F, -0.65F, -0.2692F, 7.2F, 0.65F, 0.5385F, D), PartPose.offsetAndRotation(-2.2F, -2.1571F, 0.0521F, -1.1781F, 0.4538F, 1.5708F));
        fork_detail.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(48, 58).addBox(-3.6F, -0.65F, -0.2692F, 7.2F, 0.65F, 0.5385F, D), PartPose.offsetAndRotation(-2.2F, -2.1571F, 0.0521F, -0.3927F, 0.4538F, 1.5708F));
        fork_detail.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(64, 58).addBox(-3.6F, -0.65F, -0.2692F, 7.2F, 0.65F, 0.5385F, D), PartPose.offsetAndRotation(-2.2F, -2.1571F, 0.0521F, 0.3927F, 0.4538F, 1.5708F));
        fork_detail.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(80, 58).addBox(-3.6F, -0.65F, -0.2692F, 7.2F, 0.65F, 0.5385F, D), PartPose.offsetAndRotation(-2.2F, -2.1571F, 0.0521F, 1.1781F, 0.4538F, 1.5708F));
        fork_detail.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(96, 58).addBox(-3.6F, -0.65F, -0.2692F, 7.2F, 0.65F, 0.5385F, D), PartPose.offsetAndRotation(-2.2F, -2.1571F, 0.0521F, 1.9635F, 0.4538F, 1.5708F));
        fork_detail.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(112, 58).addBox(-3.6F, -0.65F, -0.2692F, 7.2F, 0.65F, 0.5385F, D), PartPose.offsetAndRotation(-2.2F, -2.1571F, 0.0521F, 2.7489F, 0.4538F, 1.5708F));
        fork_detail.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(0, 59).addBox(-3.6F, -0.65F, -0.2692F, 7.2F, 0.65F, 0.5385F, D), PartPose.offsetAndRotation(-2.2F, -2.1571F, 0.0521F, -2.7489F, 0.4538F, 1.5708F));
        fork_detail.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(16, 59).addBox(-3.6F, -0.65F, -0.2692F, 7.2F, 0.65F, 0.5385F, D), PartPose.offsetAndRotation(-2.2F, -2.1571F, 0.0521F, -1.9635F, 0.4538F, 1.5708F));
        fork_detail.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(44, 51).addBox(-5.0F, -0.95F, -0.3935F, 10.0F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-2.2F, -9.5272F, 3.6467F, -1.1781F, 0.4538F, 1.5708F));
        fork_detail.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(66, 52).addBox(-5.0F, -0.95F, -0.3935F, 10.0F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-2.2F, -9.5272F, 3.6467F, -0.3927F, 0.4538F, 1.5708F));
        fork_detail.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(88, 52).addBox(-5.0F, -0.95F, -0.3935F, 10.0F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-2.2F, -9.5272F, 3.6467F, 0.3927F, 0.4538F, 1.5708F));
        fork_detail.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(0, 53).addBox(-5.0F, -0.95F, -0.3935F, 10.0F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-2.2F, -9.5272F, 3.6467F, 1.1781F, 0.4538F, 1.5708F));
        fork_detail.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(22, 53).addBox(-5.0F, -0.95F, -0.3935F, 10.0F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-2.2F, -9.5272F, 3.6467F, 1.9635F, 0.4538F, 1.5708F));
        fork_detail.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(44, 53).addBox(-5.0F, -0.95F, -0.3935F, 10.0F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-2.2F, -9.5272F, 3.6467F, 2.7489F, 0.4538F, 1.5708F));
        fork_detail.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(66, 54).addBox(-5.0F, -0.95F, -0.3935F, 10.0F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-2.2F, -9.5272F, 3.6467F, -2.7489F, 0.4538F, 1.5708F));
        fork_detail.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(88, 54).addBox(-5.0F, -0.95F, -0.3935F, 10.0F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-2.2F, -9.5272F, 3.6467F, -1.9635F, 0.4538F, 1.5708F));
        fork_detail.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(36, 64).addBox(-1.7088F, -0.4F, -0.4F, 3.4176F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(-2.8F, -15.9985F, 6.803F, -0.4284F, 0.1545F, 0.3251F));
        fork_detail.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(0, 65).addBox(-1.3342F, -0.4F, -0.4F, 2.6683F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(-5.7F, -16.4063F, 7.3357F, -0.4641F, 0.2035F, -0.1008F));
        fork_detail.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(36, 38).addBox(-1.6F, -24.4F, -13.6F, 3.2F, 1.4F, 1.2F, NSWED)
            .texOffs(77, 35).addBox(-2.6F, -26.8F, -13.7F, 5.2F, 1.4F, 1.4F, CubeDeformation.NONE)
            .texOffs(40, 44).addBox(5.8F, -26.0F, -12.9F, 1.2F, 1.2F, 1.3F, CubeDeformation.NONE)
            .texOffs(45, 44).addBox(-7.0F, -26.0F, -12.9F, 1.2F, 1.2F, 1.3F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 11.9904F, 7.6157F, -0.4538F, 0.0F, 0.0F));
        fork_detail.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(17, 69).addBox(-3.6F, -0.25F, -0.25F, 7.2F, 0.5F, 0.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -17.0771F, 7.3291F, -0.4538F, 0.0F, 0.0F));
        fork_detail.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(77, 25).addBox(-0.3753F, -1.3F, -0.65F, 0.7506F, 2.6F, 0.65F, N), PartPose.offsetAndRotation(8.3F, -16.1871F, 7.7851F, -3.1416F, -0.5934F, 1.5708F));
        fork_detail.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(80, 25).addBox(-0.3753F, -1.3F, -0.65F, 0.7506F, 2.6F, 0.65F, N), PartPose.offsetAndRotation(8.3F, -16.1871F, 7.7851F, -3.1416F, 0.4538F, 1.5708F));
        fork_detail.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(83, 25).addBox(-0.3753F, -1.3F, -0.65F, 0.7506F, 2.6F, 0.65F, N), PartPose.offsetAndRotation(8.3F, -16.1871F, 7.7851F, -3.1416F, 1.501F, 1.5708F));
        fork_detail.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(86, 25).addBox(-0.3753F, -1.3F, -0.65F, 0.7506F, 2.6F, 0.65F, N), PartPose.offsetAndRotation(8.3F, -16.1871F, 7.7851F, 0.0F, 0.5934F, -1.5708F));
        fork_detail.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(89, 25).addBox(-0.3753F, -1.3F, -0.65F, 0.7506F, 2.6F, 0.65F, N), PartPose.offsetAndRotation(8.3F, -16.1871F, 7.7851F, 0.0F, -0.4538F, -1.5708F));
        fork_detail.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(92, 25).addBox(-0.3753F, -1.3F, -0.65F, 0.7506F, 2.6F, 0.65F, N), PartPose.offsetAndRotation(8.3F, -16.1871F, 7.7851F, 0.0F, -1.501F, -1.5708F));
        fork_detail.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(27, 67).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(9.8F, -16.1871F, 7.7851F, -1.5708F, -0.5934F, 1.5708F));
        fork_detail.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(30, 67).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(9.8F, -16.1871F, 7.7851F, -1.5708F, 0.4538F, 1.5708F));
        fork_detail.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(33, 68).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(9.8F, -16.1871F, 7.7851F, -1.5708F, 1.501F, 1.5708F));
        fork_detail.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(36, 68).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(9.8F, -16.1871F, 7.7851F, 1.5708F, 0.5934F, -1.5708F));
        fork_detail.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(39, 68).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(9.8F, -16.1871F, 7.7851F, 1.5708F, -0.4538F, -1.5708F));
        fork_detail.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(42, 68).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(9.8F, -16.1871F, 7.7851F, 1.5708F, -1.501F, -1.5708F));
        fork_detail.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(43, 72).addBox(-1.6386F, -0.2F, -0.2F, 3.2772F, 0.4F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(7.8F, -16.5564F, 6.6857F, -2.6841F, -0.2068F, 3.0739F));
        fork_detail.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(116, 25).addBox(-0.3753F, -1.3F, -0.65F, 0.7506F, 2.6F, 0.65F, N), PartPose.offsetAndRotation(-8.3F, -16.1871F, 7.7851F, -3.1416F, -0.5934F, 1.5708F));
        fork_detail.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(119, 25).addBox(-0.3753F, -1.3F, -0.65F, 0.7506F, 2.6F, 0.65F, N), PartPose.offsetAndRotation(-8.3F, -16.1871F, 7.7851F, -3.1416F, 0.4538F, 1.5708F));
        fork_detail.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(122, 25).addBox(-0.3753F, -1.3F, -0.65F, 0.7506F, 2.6F, 0.65F, N), PartPose.offsetAndRotation(-8.3F, -16.1871F, 7.7851F, -3.1416F, 1.501F, 1.5708F));
        fork_detail.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(125, 25).addBox(-0.3753F, -1.3F, -0.65F, 0.7506F, 2.6F, 0.65F, N), PartPose.offsetAndRotation(-8.3F, -16.1871F, 7.7851F, 0.0F, 0.5934F, -1.5708F));
        fork_detail.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(49, 28).addBox(-0.3753F, -1.3F, -0.65F, 0.7506F, 2.6F, 0.65F, N), PartPose.offsetAndRotation(-8.3F, -16.1871F, 7.7851F, 0.0F, -0.4538F, -1.5708F));
        fork_detail.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(52, 28).addBox(-0.3753F, -1.3F, -0.65F, 0.7506F, 2.6F, 0.65F, N), PartPose.offsetAndRotation(-8.3F, -16.1871F, 7.7851F, 0.0F, -1.501F, -1.5708F));
        fork_detail.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(57, 68).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(-9.8F, -16.1871F, 7.7851F, -1.5708F, -0.5934F, 1.5708F));
        fork_detail.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(60, 68).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(-9.8F, -16.1871F, 7.7851F, -1.5708F, 0.4538F, 1.5708F));
        fork_detail.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(63, 68).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(-9.8F, -16.1871F, 7.7851F, -1.5708F, 1.501F, 1.5708F));
        fork_detail.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(66, 68).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(-9.8F, -16.1871F, 7.7851F, 1.5708F, 0.5934F, -1.5708F));
        fork_detail.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(69, 68).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(-9.8F, -16.1871F, 7.7851F, 1.5708F, -0.4538F, -1.5708F));
        fork_detail.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(72, 68).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(-9.8F, -16.1871F, 7.7851F, 1.5708F, -1.501F, -1.5708F));
        fork_detail.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(51, 72).addBox(-1.6386F, -0.2F, -0.2F, 3.2772F, 0.4F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(-7.8F, -16.5564F, 6.6857F, -0.4575F, -0.2068F, 0.0677F));
        fork_detail.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(66, 71).addBox(-2.4191F, -0.257F, 0.0F, 4.8664F, 0.6184F, 0.0F, N), PartPose.offsetAndRotation(-1.4F, -8.975F, -7.3F, 1.6588F, -1.312F, -2.5078F));
        fork_detail.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(76, 71).addBox(-2.4473F, -0.257F, 0.0F, 4.8664F, 0.6184F, 0.0F, N), PartPose.offsetAndRotation(1.4F, -8.975F, -7.3F, 1.6588F, 1.312F, 2.5078F));
        fork_detail.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(86, 71).addBox(-2.4006F, -0.2354F, 0.0F, 4.7917F, 0.5818F, 0.0F, N), PartPose.offsetAndRotation(-1.475F, -9.35F, -7.3F, 0.2207F, 1.3029F, 0.7872F));
        fork_detail.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(96, 71).addBox(-2.3912F, -0.2354F, 0.0F, 4.7917F, 0.5818F, 0.0F, N), PartPose.offsetAndRotation(1.475F, -9.35F, -7.3F, 0.2207F, -1.3029F, -0.7872F));
        fork_detail.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(98, 70).addBox(-3.2149F, -0.3383F, 0.0F, 6.4305F, 0.6392F, 0.0F, N), PartPose.offsetAndRotation(-1.875F, -9.1F, -1.8F, -2.6206F, -1.511F, 1.7757F));
        fork_detail.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(111, 70).addBox(-3.2156F, -0.3383F, 0.0F, 6.4305F, 0.6392F, 0.0F, N), PartPose.offsetAndRotation(1.875F, -9.1F, -1.8F, -2.6206F, 1.511F, -1.7757F));
        fork_detail.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(0, 71).addBox(-3.2218F, -0.2911F, 0.0F, 6.4437F, 0.5823F, 0.0F, N), PartPose.offsetAndRotation(-1.95F, -9.55F, -1.8F, -2.1121F, 1.5084F, -1.5708F));
        fork_detail.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(13, 71).addBox(-3.2218F, -0.2911F, 0.0F, 6.4437F, 0.5823F, 0.0F, N), PartPose.offsetAndRotation(1.95F, -9.55F, -1.8F, -2.1121F, -1.5084F, 1.5708F));
        fork_detail.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(9, 72).addBox(-2.1F, -0.2F, 0.0F, 4.2F, 0.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -8.9F, 1.4F, 3.1416F, 0.0F, 3.1416F));
        fork_detail.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(18, 72).addBox(-2.1F, -0.25F, 0.0F, 4.2F, 0.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -9.35F, 1.4F, -3.1416F, 0.0F, -3.1416F));
        fork_detail.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(59, 72).addBox(-1.8F, -0.2F, 0.0F, 3.6F, 0.3F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -9.7F, 1.4F, 3.1416F, 0.0F, 3.1416F));
        PartDefinition wheel_fl = fork.addOrReplaceChild("wheel_fl", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(18, 41).addBox(-1.058F, -1.1F, -6.68F, 2.116F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_fl.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(18, 41).addBox(-1.058F, -1.1F, -6.68F, 2.116F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_fl.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(18, 41).addBox(-1.058F, -1.1F, -6.68F, 2.116F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(18, 41).addBox(-1.058F, -1.1F, -6.68F, 2.116F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_fl.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(18, 41).addBox(-1.058F, -1.1F, -6.68F, 2.116F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_fl.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(18, 41).addBox(-1.058F, -1.1F, -6.68F, 2.116F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_fl.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(18, 41).addBox(-1.058F, -1.1F, -6.68F, 2.116F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_fl.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(18, 41).addBox(-1.058F, -1.1F, -6.68F, 2.116F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(18, 41).addBox(-1.058F, -1.1F, -6.68F, 2.116F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_fl.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(18, 41).addBox(-1.058F, -1.1F, -6.68F, 2.116F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_fl.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(18, 41).addBox(-1.058F, -1.1F, -6.68F, 2.116F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_fl.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(18, 41).addBox(-1.058F, -1.1F, -6.68F, 2.116F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_fl.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(18, 41).addBox(-1.058F, -1.1F, -6.68F, 2.116F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(18, 41).addBox(-1.058F, -1.1F, -6.68F, 2.116F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_fl.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(18, 41).addBox(-1.058F, -1.1F, -6.68F, 2.116F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_fl.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(18, 41).addBox(-1.058F, -1.1F, -6.68F, 2.116F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_fl.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(18, 41).addBox(-1.058F, -1.1F, -6.68F, 2.116F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_fl.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(18, 41).addBox(-1.058F, -1.1F, -6.68F, 2.116F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(18, 41).addBox(-1.058F, -1.1F, -6.68F, 2.116F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_fl.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(18, 41).addBox(-1.058F, -1.1F, -6.68F, 2.116F, 2.2F, 0.78F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_fl.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(24, 41).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(0.99F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(24, 41).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-0.99F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(81, 68).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(1.45F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(81, 68).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-1.45F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-6.75F, -6.75F, 0.0F, 13.5F, 13.5F, 0.0F, N), PartPose.offsetAndRotation(1.12F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(79, 0).addBox(-5.25F, -5.25F, 0.0F, 10.5F, 10.5F, 0.0F, N), PartPose.offsetAndRotation(0.396F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(23, 20).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(0.946F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-6.75F, -6.75F, 0.0F, 13.5F, 13.5F, 0.0F, N), PartPose.offsetAndRotation(-1.12F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(79, 0).addBox(-5.25F, -5.25F, 0.0F, 10.5F, 10.5F, 0.0F, N), PartPose.offsetAndRotation(-0.396F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        PartDefinition wheel_fl_detail = wheel_fl.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(90, 66).addBox(-0.495F, -7.4F, -0.45F, 0.99F, 0.6F, 0.9F, NSWED), PartPose.ZERO);
        wheel_fl_detail.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(7, 65).addBox(-1.1087F, -7.0F, -0.638F, 2.2174F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -1.4137F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(7, 65).addBox(-1.1087F, -7.0F, -0.638F, 2.2174F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -1.0996F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(7, 65).addBox(-1.1087F, -7.0F, -0.638F, 2.2174F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -0.7854F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(7, 65).addBox(-1.1087F, -7.0F, -0.638F, 2.2174F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -0.4712F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(7, 65).addBox(-1.1087F, -7.0F, -0.638F, 2.2174F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -0.1571F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(7, 65).addBox(-1.1087F, -7.0F, -0.638F, 2.2174F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.1571F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(7, 65).addBox(-1.1087F, -7.0F, -0.638F, 2.2174F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.4712F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(7, 65).addBox(-1.1087F, -7.0F, -0.638F, 2.2174F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.7854F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(7, 65).addBox(-1.1087F, -7.0F, -0.638F, 2.2174F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 1.0996F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(7, 65).addBox(-1.1087F, -7.0F, -0.638F, 2.2174F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 1.4137F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(7, 65).addBox(-1.1087F, -7.0F, -0.638F, 2.2174F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 1.4137F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(7, 65).addBox(-1.1087F, -7.0F, -0.638F, 2.2174F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 1.0996F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(7, 65).addBox(-1.1087F, -7.0F, -0.638F, 2.2174F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.7854F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(7, 65).addBox(-1.1087F, -7.0F, -0.638F, 2.2174F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.4712F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(7, 65).addBox(-1.1087F, -7.0F, -0.638F, 2.2174F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.1571F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(7, 65).addBox(-1.1087F, -7.0F, -0.638F, 2.2174F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -0.1571F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(7, 65).addBox(-1.1087F, -7.0F, -0.638F, 2.2174F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -0.4712F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(7, 65).addBox(-1.1087F, -7.0F, -0.638F, 2.2174F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -0.7854F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(7, 65).addBox(-1.1087F, -7.0F, -0.638F, 2.2174F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -1.0996F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(7, 65).addBox(-1.1087F, -7.0F, -0.638F, 2.2174F, 0.5F, 1.276F, NSD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -1.4137F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(69, 38).addBox(-1.2371F, -5.42F, -0.682F, 2.4742F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -1.3464F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(69, 38).addBox(-1.2371F, -5.42F, -0.682F, 2.4742F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -0.8976F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(69, 38).addBox(-1.2371F, -5.42F, -0.682F, 2.4742F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, -0.4488F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(69, 38).addBox(-1.2371F, -5.42F, -0.682F, 2.4742F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(69, 38).addBox(-1.2371F, -5.42F, -0.682F, 2.4742F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.4488F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(69, 38).addBox(-1.2371F, -5.42F, -0.682F, 2.4742F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.8976F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(69, 38).addBox(-1.2371F, -5.42F, -0.682F, 2.4742F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 1.3464F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(69, 38).addBox(-1.2371F, -5.42F, -0.682F, 2.4742F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 1.3464F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(69, 38).addBox(-1.2371F, -5.42F, -0.682F, 2.4742F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.8976F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(69, 38).addBox(-1.2371F, -5.42F, -0.682F, 2.4742F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.4488F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(69, 38).addBox(-1.2371F, -5.42F, -0.682F, 2.4742F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(69, 38).addBox(-1.2371F, -5.42F, -0.682F, 2.4742F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -0.4488F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(69, 38).addBox(-1.2371F, -5.42F, -0.682F, 2.4742F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -0.8976F, -1.5708F));
    }

    private static void fork2(PartDefinition root) {
        PartDefinition wheel_fl_detail = root.getChild("fork").getChild("wheel_fl").getChild("detail");
        wheel_fl_detail.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(69, 38).addBox(-1.2371F, -5.42F, -0.682F, 2.4742F, 0.65F, 1.364F, NSU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, -1.3464F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(113, 38).addBox(-0.99F, -1.2768F, -0.5289F, 1.98F, 1.2768F, 1.0577F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.7489F, 0.0F, 3.1416F));
        wheel_fl_detail.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(113, 38).addBox(-0.99F, -1.2768F, -0.5289F, 1.98F, 1.2768F, 1.0577F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.9635F, 0.0F, 3.1416F));
        wheel_fl_detail.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(113, 38).addBox(-0.99F, -1.2768F, -0.5289F, 1.98F, 1.2768F, 1.0577F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.1781F, 0.0F, 3.1416F));
        wheel_fl_detail.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(113, 38).addBox(-0.99F, -1.2768F, -0.5289F, 1.98F, 1.2768F, 1.0577F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3927F, 0.0F, 3.1416F));
        wheel_fl_detail.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(113, 38).addBox(-0.99F, -1.2768F, -0.5289F, 1.98F, 1.2768F, 1.0577F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3927F, 0.0F, -3.1416F));
        wheel_fl_detail.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(113, 38).addBox(-0.99F, -1.2768F, -0.5289F, 1.98F, 1.2768F, 1.0577F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.1781F, 0.0F, -3.1416F));
        wheel_fl_detail.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(113, 38).addBox(-0.99F, -1.2768F, -0.5289F, 1.98F, 1.2768F, 1.0577F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.9635F, 0.0F, -3.1416F));
        wheel_fl_detail.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(113, 38).addBox(-0.99F, -1.2768F, -0.5289F, 1.98F, 1.2768F, 1.0577F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.7489F, 0.0F, -3.1416F));
        wheel_fl_detail.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(55, 28).addBox(-0.3072F, -1.45F, -0.532F, 0.6143F, 2.9F, 0.532F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.0472F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(55, 28).addBox(-0.3072F, -1.45F, -0.532F, 0.6143F, 2.9F, 0.532F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(55, 28).addBox(-0.3072F, -1.45F, -0.532F, 0.6143F, 2.9F, 0.532F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.0472F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(55, 28).addBox(-0.3072F, -1.45F, -0.532F, 0.6143F, 2.9F, 0.532F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0472F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(55, 28).addBox(-0.3072F, -1.45F, -0.532F, 0.6143F, 2.9F, 0.532F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(55, 28).addBox(-0.3072F, -1.45F, -0.532F, 0.6143F, 2.9F, 0.532F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0472F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(94, 66).addBox(0.055F, -7.4F, -0.45F, 0.88F, 0.6F, 0.9F, CubeDeformation.NONE)
            .texOffs(94, 66).addBox(-0.935F, -7.4F, -0.45F, 0.88F, 0.6F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3142F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(90, 66).addBox(-0.495F, -7.4F, -0.45F, 0.99F, 0.6F, 0.9F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.6283F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(94, 66).addBox(0.055F, -7.4F, -0.45F, 0.88F, 0.6F, 0.9F, CubeDeformation.NONE)
            .texOffs(94, 66).addBox(-0.935F, -7.4F, -0.45F, 0.88F, 0.6F, 0.9F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.9425F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(90, 66).addBox(-0.495F, -7.4F, -0.45F, 0.99F, 0.6F, 0.9F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.2566F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(94, 66).addBox(0.055F, -7.4F, -0.45F, 0.88F, 0.6F, 0.9F, NSWED)
            .texOffs(94, 66).addBox(-0.935F, -7.4F, -0.45F, 0.88F, 0.6F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(90, 66).addBox(-0.495F, -7.4F, -0.45F, 0.99F, 0.6F, 0.9F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.885F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(94, 66).addBox(0.055F, -7.4F, -0.45F, 0.88F, 0.6F, 0.9F, CubeDeformation.NONE)
            .texOffs(94, 66).addBox(-0.935F, -7.4F, -0.45F, 0.88F, 0.6F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.1991F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(90, 66).addBox(-0.495F, -7.4F, -0.45F, 0.99F, 0.6F, 0.9F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.5133F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(94, 66).addBox(0.055F, -7.4F, -0.45F, 0.88F, 0.6F, 0.9F, CubeDeformation.NONE)
            .texOffs(94, 66).addBox(-0.935F, -7.4F, -0.45F, 0.88F, 0.6F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.8274F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(90, 66).addBox(-0.495F, -7.4F, -0.45F, 0.99F, 0.6F, 0.9F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(94, 66).addBox(0.055F, -7.4F, -0.45F, 0.88F, 0.6F, 0.9F, CubeDeformation.NONE)
            .texOffs(94, 66).addBox(-0.935F, -7.4F, -0.45F, 0.88F, 0.6F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.8274F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(90, 66).addBox(-0.495F, -7.4F, -0.45F, 0.99F, 0.6F, 0.9F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.5133F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(94, 66).addBox(0.055F, -7.4F, -0.45F, 0.88F, 0.6F, 0.9F, CubeDeformation.NONE)
            .texOffs(94, 66).addBox(-0.935F, -7.4F, -0.45F, 0.88F, 0.6F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.1991F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r394", CubeListBuilder.create()
            .texOffs(90, 66).addBox(-0.495F, -7.4F, -0.45F, 0.99F, 0.6F, 0.9F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.885F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r395", CubeListBuilder.create()
            .texOffs(94, 66).addBox(0.055F, -7.4F, -0.45F, 0.88F, 0.6F, 0.9F, CubeDeformation.NONE)
            .texOffs(94, 66).addBox(-0.935F, -7.4F, -0.45F, 0.88F, 0.6F, 0.9F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r396", CubeListBuilder.create()
            .texOffs(90, 66).addBox(-0.495F, -7.4F, -0.45F, 0.99F, 0.6F, 0.9F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.2566F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r397", CubeListBuilder.create()
            .texOffs(94, 66).addBox(0.055F, -7.4F, -0.45F, 0.88F, 0.6F, 0.9F, CubeDeformation.NONE)
            .texOffs(94, 66).addBox(-0.935F, -7.4F, -0.45F, 0.88F, 0.6F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.9425F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r398", CubeListBuilder.create()
            .texOffs(90, 66).addBox(-0.495F, -7.4F, -0.45F, 0.99F, 0.6F, 0.9F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6283F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r399", CubeListBuilder.create()
            .texOffs(94, 66).addBox(0.055F, -7.4F, -0.45F, 0.88F, 0.6F, 0.9F, CubeDeformation.NONE)
            .texOffs(94, 66).addBox(-0.935F, -7.4F, -0.45F, 0.88F, 0.6F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3142F, 0.0F, 0.0F));
    }

    private static void wheelRl(PartDefinition root) {
        PartDefinition wheel_rl = root.addOrReplaceChild("wheel_rl", CubeListBuilder.create()
            .texOffs(20, 65).addBox(-0.63F, -7.4F, -0.45F, 1.26F, 0.6F, 0.9F, NSWED), PartPose.offset(0.0F, 17.0F, 11.0F));
        wheel_rl.addOrReplaceChild("r400", CubeListBuilder.create()
            .texOffs(43, 25).addBox(-1.058F, -1.4F, -6.68F, 2.116F, 2.8F, 0.78F, NSWDU)
            .texOffs(30, 41).addBox(-1.1087F, -0.812F, -7.0F, 2.2174F, 1.624F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r401", CubeListBuilder.create()
            .texOffs(43, 25).addBox(-1.058F, -1.4F, -6.68F, 2.116F, 2.8F, 0.78F, NSWDU)
            .texOffs(30, 41).addBox(-1.1087F, -0.812F, -7.0F, 2.2174F, 1.624F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r402", CubeListBuilder.create()
            .texOffs(43, 25).addBox(-1.058F, -1.4F, -6.68F, 2.116F, 2.8F, 0.78F, NSWDU)
            .texOffs(30, 41).addBox(-1.1087F, -0.812F, -7.0F, 2.2174F, 1.624F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r403", CubeListBuilder.create()
            .texOffs(43, 25).addBox(-1.058F, -1.4F, -6.68F, 2.116F, 2.8F, 0.78F, NSWDU)
            .texOffs(30, 41).addBox(-1.1087F, -0.812F, -7.0F, 2.2174F, 1.624F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r404", CubeListBuilder.create()
            .texOffs(43, 25).addBox(-1.058F, -1.4F, -6.68F, 2.116F, 2.8F, 0.78F, NSWDU)
            .texOffs(30, 41).addBox(-1.1087F, -0.812F, -7.0F, 2.2174F, 1.624F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r405", CubeListBuilder.create()
            .texOffs(43, 25).addBox(-1.058F, -1.4F, -6.68F, 2.116F, 2.8F, 0.78F, NSWDU)
            .texOffs(30, 41).addBox(-1.1087F, -0.812F, -7.0F, 2.2174F, 1.624F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r406", CubeListBuilder.create()
            .texOffs(43, 25).addBox(-1.058F, -1.4F, -6.68F, 2.116F, 2.8F, 0.78F, NSWDU)
            .texOffs(30, 41).addBox(-1.1087F, -0.812F, -7.0F, 2.2174F, 1.624F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r407", CubeListBuilder.create()
            .texOffs(43, 25).addBox(-1.058F, -1.4F, -6.68F, 2.116F, 2.8F, 0.78F, NSWDU)
            .texOffs(30, 41).addBox(-1.1087F, -0.812F, -7.0F, 2.2174F, 1.624F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r408", CubeListBuilder.create()
            .texOffs(43, 25).addBox(-1.058F, -1.4F, -6.68F, 2.116F, 2.8F, 0.78F, NSWDU)
            .texOffs(30, 41).addBox(-1.1087F, -0.812F, -7.0F, 2.2174F, 1.624F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r409", CubeListBuilder.create()
            .texOffs(43, 25).addBox(-1.058F, -1.4F, -6.68F, 2.116F, 2.8F, 0.78F, NSWDU)
            .texOffs(30, 41).addBox(-1.1087F, -0.812F, -7.0F, 2.2174F, 1.624F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r410", CubeListBuilder.create()
            .texOffs(43, 25).addBox(-1.058F, -1.4F, -6.68F, 2.116F, 2.8F, 0.78F, NSWDU)
            .texOffs(30, 41).addBox(-1.1087F, -0.812F, -7.0F, 2.2174F, 1.624F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r411", CubeListBuilder.create()
            .texOffs(43, 25).addBox(-1.058F, -1.4F, -6.68F, 2.116F, 2.8F, 0.78F, NSWDU)
            .texOffs(30, 41).addBox(-1.1087F, -0.812F, -7.0F, 2.2174F, 1.624F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r412", CubeListBuilder.create()
            .texOffs(43, 25).addBox(-1.058F, -1.4F, -6.68F, 2.116F, 2.8F, 0.78F, NSWDU)
            .texOffs(30, 41).addBox(-1.1087F, -0.812F, -7.0F, 2.2174F, 1.624F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r413", CubeListBuilder.create()
            .texOffs(43, 25).addBox(-1.058F, -1.4F, -6.68F, 2.116F, 2.8F, 0.78F, NSWDU)
            .texOffs(30, 41).addBox(-1.1087F, -0.812F, -7.0F, 2.2174F, 1.624F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r414", CubeListBuilder.create()
            .texOffs(43, 25).addBox(-1.058F, -1.4F, -6.68F, 2.116F, 2.8F, 0.78F, NSWDU)
            .texOffs(30, 41).addBox(-1.1087F, -0.812F, -7.0F, 2.2174F, 1.624F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r415", CubeListBuilder.create()
            .texOffs(43, 25).addBox(-1.058F, -1.4F, -6.68F, 2.116F, 2.8F, 0.78F, NSWDU)
            .texOffs(30, 41).addBox(-1.1087F, -0.812F, -7.0F, 2.2174F, 1.624F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r416", CubeListBuilder.create()
            .texOffs(43, 25).addBox(-1.058F, -1.4F, -6.68F, 2.116F, 2.8F, 0.78F, NSWDU)
            .texOffs(30, 41).addBox(-1.1087F, -0.812F, -7.0F, 2.2174F, 1.624F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r417", CubeListBuilder.create()
            .texOffs(43, 25).addBox(-1.058F, -1.4F, -6.68F, 2.116F, 2.8F, 0.78F, NSWDU)
            .texOffs(30, 41).addBox(-1.1087F, -0.812F, -7.0F, 2.2174F, 1.624F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r418", CubeListBuilder.create()
            .texOffs(43, 25).addBox(-1.058F, -1.4F, -6.68F, 2.116F, 2.8F, 0.78F, NSWDU)
            .texOffs(30, 41).addBox(-1.1087F, -0.812F, -7.0F, 2.2174F, 1.624F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r419", CubeListBuilder.create()
            .texOffs(43, 25).addBox(-1.058F, -1.4F, -6.68F, 2.116F, 2.8F, 0.78F, NSWDU)
            .texOffs(30, 41).addBox(-1.1087F, -0.812F, -7.0F, 2.2174F, 1.624F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r420", CubeListBuilder.create()
            .texOffs(36, 41).addBox(-1.1412F, -0.868F, -5.0F, 2.2824F, 1.736F, 0.65F, SDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3464F, 1.5708F));
        wheel_rl.addOrReplaceChild("r421", CubeListBuilder.create()
            .texOffs(36, 41).addBox(-1.1412F, -0.868F, -5.0F, 2.2824F, 1.736F, 0.65F, SDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.8976F, 1.5708F));
        wheel_rl.addOrReplaceChild("r422", CubeListBuilder.create()
            .texOffs(36, 41).addBox(-1.1412F, -0.868F, -5.0F, 2.2824F, 1.736F, 0.65F, SDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.4488F, 1.5708F));
        wheel_rl.addOrReplaceChild("r423", CubeListBuilder.create()
            .texOffs(36, 41).addBox(-1.1412F, -0.868F, -5.0F, 2.2824F, 1.736F, 0.65F, SDU)
            .texOffs(58, 28).addBox(-0.2829F, -1.75F, -0.49F, 0.5658F, 3.5F, 0.49F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 1.5708F));
        wheel_rl.addOrReplaceChild("r424", CubeListBuilder.create()
            .texOffs(36, 41).addBox(-1.1412F, -0.868F, -5.0F, 2.2824F, 1.736F, 0.65F, SDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.4488F, 1.5708F));
        wheel_rl.addOrReplaceChild("r425", CubeListBuilder.create()
            .texOffs(36, 41).addBox(-1.1412F, -0.868F, -5.0F, 2.2824F, 1.736F, 0.65F, SDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.8976F, 1.5708F));
        wheel_rl.addOrReplaceChild("r426", CubeListBuilder.create()
            .texOffs(36, 41).addBox(-1.1412F, -0.868F, -5.0F, 2.2824F, 1.736F, 0.65F, SWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3464F, 1.5708F));
        wheel_rl.addOrReplaceChild("r427", CubeListBuilder.create()
            .texOffs(36, 41).addBox(-1.1412F, -0.868F, -5.0F, 2.2824F, 1.736F, 0.65F, SDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3464F, -1.5708F));
        wheel_rl.addOrReplaceChild("r428", CubeListBuilder.create()
            .texOffs(36, 41).addBox(-1.1412F, -0.868F, -5.0F, 2.2824F, 1.736F, 0.65F, SDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.8976F, -1.5708F));
        wheel_rl.addOrReplaceChild("r429", CubeListBuilder.create()
            .texOffs(36, 41).addBox(-1.1412F, -0.868F, -5.0F, 2.2824F, 1.736F, 0.65F, SDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4488F, -1.5708F));
        wheel_rl.addOrReplaceChild("r430", CubeListBuilder.create()
            .texOffs(36, 41).addBox(-1.1412F, -0.868F, -5.0F, 2.2824F, 1.736F, 0.65F, SDU)
            .texOffs(58, 28).addBox(-0.2829F, -1.75F, -0.49F, 0.5658F, 3.5F, 0.49F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.5708F));
        wheel_rl.addOrReplaceChild("r431", CubeListBuilder.create()
            .texOffs(36, 41).addBox(-1.1412F, -0.868F, -5.0F, 2.2824F, 1.736F, 0.65F, SDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4488F, -1.5708F));
        wheel_rl.addOrReplaceChild("r432", CubeListBuilder.create()
            .texOffs(36, 41).addBox(-1.1412F, -0.868F, -5.0F, 2.2824F, 1.736F, 0.65F, SDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.8976F, -1.5708F));
        wheel_rl.addOrReplaceChild("r433", CubeListBuilder.create()
            .texOffs(36, 41).addBox(-1.1412F, -0.868F, -5.0F, 2.2824F, 1.736F, 0.65F, SDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3464F, -1.5708F));
        wheel_rl.addOrReplaceChild("r434", CubeListBuilder.create()
            .texOffs(77, 38).addBox(-1.26F, -1.176F, -0.4871F, 2.52F, 1.176F, 0.9742F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.7489F, 0.0F, 3.1416F));
        wheel_rl.addOrReplaceChild("r435", CubeListBuilder.create()
            .texOffs(77, 38).addBox(-1.26F, -1.176F, -0.4871F, 2.52F, 1.176F, 0.9742F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.9635F, 0.0F, 3.1416F));
        wheel_rl.addOrReplaceChild("r436", CubeListBuilder.create()
            .texOffs(77, 38).addBox(-1.26F, -1.176F, -0.4871F, 2.52F, 1.176F, 0.9742F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.1781F, 0.0F, 3.1416F));
        wheel_rl.addOrReplaceChild("r437", CubeListBuilder.create()
            .texOffs(77, 38).addBox(-1.26F, -1.176F, -0.4871F, 2.52F, 1.176F, 0.9742F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3927F, 0.0F, 3.1416F));
        wheel_rl.addOrReplaceChild("r438", CubeListBuilder.create()
            .texOffs(77, 38).addBox(-1.26F, -1.176F, -0.4871F, 2.52F, 1.176F, 0.9742F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3927F, 0.0F, -3.1416F));
        wheel_rl.addOrReplaceChild("r439", CubeListBuilder.create()
            .texOffs(77, 38).addBox(-1.26F, -1.176F, -0.4871F, 2.52F, 1.176F, 0.9742F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.1781F, 0.0F, -3.1416F));
        wheel_rl.addOrReplaceChild("r440", CubeListBuilder.create()
            .texOffs(77, 38).addBox(-1.26F, -1.176F, -0.4871F, 2.52F, 1.176F, 0.9742F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.9635F, 0.0F, -3.1416F));
        wheel_rl.addOrReplaceChild("r441", CubeListBuilder.create()
            .texOffs(77, 38).addBox(-1.26F, -1.176F, -0.4871F, 2.52F, 1.176F, 0.9742F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.7489F, 0.0F, -3.1416F));
        wheel_rl.addOrReplaceChild("r442", CubeListBuilder.create()
            .texOffs(65, 44).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(1.26F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r443", CubeListBuilder.create()
            .texOffs(65, 44).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-1.26F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r444", CubeListBuilder.create()
            .texOffs(58, 28).addBox(-0.2829F, -1.75F, -0.49F, 0.5658F, 3.5F, 0.49F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.0472F, 1.5708F));
        wheel_rl.addOrReplaceChild("r445", CubeListBuilder.create()
            .texOffs(58, 28).addBox(-0.2829F, -1.75F, -0.49F, 0.5658F, 3.5F, 0.49F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.0472F, 1.5708F));
        wheel_rl.addOrReplaceChild("r446", CubeListBuilder.create()
            .texOffs(58, 28).addBox(-0.2829F, -1.75F, -0.49F, 0.5658F, 3.5F, 0.49F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0472F, -1.5708F));
        wheel_rl.addOrReplaceChild("r447", CubeListBuilder.create()
            .texOffs(58, 28).addBox(-0.2829F, -1.75F, -0.49F, 0.5658F, 3.5F, 0.49F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0472F, -1.5708F));
        wheel_rl.addOrReplaceChild("r448", CubeListBuilder.create()
            .texOffs(84, 68).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(1.75F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r449", CubeListBuilder.create()
            .texOffs(84, 68).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-1.75F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r450", CubeListBuilder.create()
            .texOffs(25, 65).addBox(0.07F, -7.4F, -0.45F, 1.12F, 0.6F, 0.9F, CubeDeformation.NONE)
            .texOffs(25, 65).addBox(-1.19F, -7.4F, -0.45F, 1.12F, 0.6F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3142F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r451", CubeListBuilder.create()
            .texOffs(20, 65).addBox(-0.63F, -7.4F, -0.45F, 1.26F, 0.6F, 0.9F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.6283F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r452", CubeListBuilder.create()
            .texOffs(25, 65).addBox(0.07F, -7.4F, -0.45F, 1.12F, 0.6F, 0.9F, CubeDeformation.NONE)
            .texOffs(25, 65).addBox(-1.19F, -7.4F, -0.45F, 1.12F, 0.6F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.9425F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r453", CubeListBuilder.create()
            .texOffs(20, 65).addBox(-0.63F, -7.4F, -0.45F, 1.26F, 0.6F, 0.9F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.2566F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r454", CubeListBuilder.create()
            .texOffs(25, 65).addBox(0.07F, -7.4F, -0.45F, 1.12F, 0.6F, 0.9F, NSWED)
            .texOffs(25, 65).addBox(-1.19F, -7.4F, -0.45F, 1.12F, 0.6F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r455", CubeListBuilder.create()
            .texOffs(20, 65).addBox(-0.63F, -7.4F, -0.45F, 1.26F, 0.6F, 0.9F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.885F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r456", CubeListBuilder.create()
            .texOffs(25, 65).addBox(0.07F, -7.4F, -0.45F, 1.12F, 0.6F, 0.9F, CubeDeformation.NONE)
            .texOffs(25, 65).addBox(-1.19F, -7.4F, -0.45F, 1.12F, 0.6F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.1991F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r457", CubeListBuilder.create()
            .texOffs(20, 65).addBox(-0.63F, -7.4F, -0.45F, 1.26F, 0.6F, 0.9F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.5133F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r458", CubeListBuilder.create()
            .texOffs(25, 65).addBox(0.07F, -7.4F, -0.45F, 1.12F, 0.6F, 0.9F, CubeDeformation.NONE)
            .texOffs(25, 65).addBox(-1.19F, -7.4F, -0.45F, 1.12F, 0.6F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.8274F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r459", CubeListBuilder.create()
            .texOffs(20, 65).addBox(-0.63F, -7.4F, -0.45F, 1.26F, 0.6F, 0.9F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r460", CubeListBuilder.create()
            .texOffs(25, 65).addBox(0.07F, -7.4F, -0.45F, 1.12F, 0.6F, 0.9F, CubeDeformation.NONE)
            .texOffs(25, 65).addBox(-1.19F, -7.4F, -0.45F, 1.12F, 0.6F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.8274F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r461", CubeListBuilder.create()
            .texOffs(20, 65).addBox(-0.63F, -7.4F, -0.45F, 1.26F, 0.6F, 0.9F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.5133F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r462", CubeListBuilder.create()
            .texOffs(25, 65).addBox(0.07F, -7.4F, -0.45F, 1.12F, 0.6F, 0.9F, CubeDeformation.NONE)
            .texOffs(25, 65).addBox(-1.19F, -7.4F, -0.45F, 1.12F, 0.6F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.1991F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r463", CubeListBuilder.create()
            .texOffs(20, 65).addBox(-0.63F, -7.4F, -0.45F, 1.26F, 0.6F, 0.9F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.885F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r464", CubeListBuilder.create()
            .texOffs(25, 65).addBox(0.07F, -7.4F, -0.45F, 1.12F, 0.6F, 0.9F, CubeDeformation.NONE)
            .texOffs(25, 65).addBox(-1.19F, -7.4F, -0.45F, 1.12F, 0.6F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r465", CubeListBuilder.create()
            .texOffs(20, 65).addBox(-0.63F, -7.4F, -0.45F, 1.26F, 0.6F, 0.9F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.2566F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r466", CubeListBuilder.create()
            .texOffs(25, 65).addBox(0.07F, -7.4F, -0.45F, 1.12F, 0.6F, 0.9F, CubeDeformation.NONE)
            .texOffs(25, 65).addBox(-1.19F, -7.4F, -0.45F, 1.12F, 0.6F, 0.9F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.9425F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r467", CubeListBuilder.create()
            .texOffs(20, 65).addBox(-0.63F, -7.4F, -0.45F, 1.26F, 0.6F, 0.9F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6283F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r468", CubeListBuilder.create()
            .texOffs(25, 65).addBox(0.07F, -7.4F, -0.45F, 1.12F, 0.6F, 0.9F, CubeDeformation.NONE)
            .texOffs(25, 65).addBox(-1.19F, -7.4F, -0.45F, 1.12F, 0.6F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3142F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r469", CubeListBuilder.create()
            .texOffs(27, 0).addBox(-6.75F, -6.75F, 0.0F, 13.5F, 13.5F, 0.0F, N), PartPose.offsetAndRotation(1.42F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r470", CubeListBuilder.create()
            .texOffs(79, 11).addBox(-4.75F, -4.75F, 0.0F, 9.5F, 9.5F, 0.0F, N), PartPose.offsetAndRotation(0.504F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r471", CubeListBuilder.create()
            .texOffs(21, 25).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(1.204F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r472", CubeListBuilder.create()
            .texOffs(98, 66).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(1.144F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r473", CubeListBuilder.create()
            .texOffs(27, 0).addBox(-6.75F, -6.75F, 0.0F, 13.5F, 13.5F, 0.0F, N), PartPose.offsetAndRotation(-1.42F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r474", CubeListBuilder.create()
            .texOffs(79, 11).addBox(-4.75F, -4.75F, 0.0F, 9.5F, 9.5F, 0.0F, N), PartPose.offsetAndRotation(-0.504F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
    }
}
