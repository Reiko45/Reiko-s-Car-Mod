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
 * Farm Tractor: the same model as {@code blockbench/farm_tractor.bbmodel}. Both are written, with the texture
 * {@code textures/entity/car/farm_tractor.png}, by {@code tools/models/build.py farm_tractor}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link CarModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class FarmTractorModel {
    private static final Set<Direction> D = EnumSet.of(Direction.DOWN);
    private static final Set<Direction> N = EnumSet.of(Direction.NORTH);
    private static final Set<Direction> NE = EnumSet.of(Direction.NORTH, Direction.EAST);
    private static final Set<Direction> NED = EnumSet.of(Direction.NORTH, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NEDU = EnumSet.of(Direction.NORTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NS = EnumSet.of(Direction.NORTH, Direction.SOUTH);
    private static final Set<Direction> NSDU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NSEDU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NSWDU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NSWE = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> NSWED = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NSWEU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> NSWU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.UP);
    private static final Set<Direction> NU = EnumSet.of(Direction.NORTH, Direction.UP);
    private static final Set<Direction> NWDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWEDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWEU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> SEDU = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SEU = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.UP);
    private static final Set<Direction> SWDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWEDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWEU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP);

    private FarmTractorModel() {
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
        return LayerDefinition.create(mesh, 256, 128);
    }

    private static void body(PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(77, 74).addBox(-4.6F, -17.6F, -28.6F, 9.2F, 4.2F, 0.0F, N)
            .texOffs(19, 112).addBox(-4.6F, -19.4F, -28.6F, 9.2F, 1.8F, 0.0F, N)
            .texOffs(193, 22).addBox(-6.8F, -24.2F, -5.0F, 13.6F, 11.2F, 5.0F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(175, 117).addBox(-1.1667F, -0.7943F, 0.0F, 2.3829F, 1.5138F, 0.0F, N), PartPose.offsetAndRotation(-4.975F, -12.65F, -27.8F, 0.1558F, 0.83F, -0.2539F));
        body.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(180, 117).addBox(-1.2163F, -0.7943F, 0.0F, 2.3829F, 1.5138F, 0.0F, N), PartPose.offsetAndRotation(4.975F, -12.65F, -27.8F, 0.1558F, -0.83F, 0.2539F));
        body.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(242, 99).addBox(-2.45F, -1.063F, 0.0F, 5.2F, 2.126F, 0.0F, N), PartPose.offsetAndRotation(-5.3F, -15.65F, -27.8F, -0.852F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(18, 100).addBox(-2.45F, -1.063F, 0.0F, 5.2F, 2.126F, 0.0F, N), PartPose.offsetAndRotation(5.3F, -15.65F, -27.8F, 0.852F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(14, 103).addBox(-1.5617F, -1.1306F, 0.0F, 2.9825F, 2.5236F, 0.0F, N), PartPose.offsetAndRotation(-4.775F, -19.05F, -27.8F, 0.2483F, 0.721F, 0.8303F));
        body.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(20, 103).addBox(-1.4207F, -1.1306F, 0.0F, 2.9825F, 2.5236F, 0.0F, N), PartPose.offsetAndRotation(4.775F, -19.05F, -27.8F, 0.2483F, -0.721F, -0.8303F));
        body.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(51, 100).addBox(-2.6905F, -1.1232F, 0.0F, 4.9497F, 2.2514F, 0.0F, N), PartPose.offsetAndRotation(-2.125F, -20.4F, -27.8F, -0.7929F, -0.0008F, -0.1411F));
        body.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(61, 100).addBox(-2.2592F, -1.1232F, 0.0F, 4.9497F, 2.2514F, 0.0F, N), PartPose.offsetAndRotation(2.125F, -20.4F, -27.8F, -0.7929F, 0.0008F, 0.1411F));
        body.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(204, 115).addBox(-2.5319F, -0.7612F, 0.0F, 5.0638F, 1.5224F, 0.0F, N), PartPose.offsetAndRotation(-5.9F, -12.5F, -24.5F, 0.4037F, 1.491F, 0.0F));
        body.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(215, 115).addBox(-2.5319F, -0.7612F, 0.0F, 5.0638F, 1.5224F, 0.0F, N), PartPose.offsetAndRotation(5.9F, -12.5F, -24.5F, 0.4037F, -1.491F, 0.0F));
        body.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(112, 67).addBox(-2.85F, -2.508F, 0.0F, 6.2F, 5.016F, 0.0F, N), PartPose.offsetAndRotation(-6.2F, -16.05F, -24.5F, -1.491F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(175, 68).addBox(-2.85F, -2.508F, 0.0F, 6.2F, 5.016F, 0.0F, N), PartPose.offsetAndRotation(6.2F, -16.05F, -24.5F, 1.491F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(29, 100).addBox(-2.7434F, -1.3394F, 0.0F, 5.4903F, 2.6565F, 0.0F, N), PartPose.offsetAndRotation(-5.625F, -20.1F, -24.5F, 0.7614F, 1.365F, 1.2189F));
        body.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(40, 100).addBox(-2.7469F, -1.3394F, 0.0F, 5.4903F, 2.6565F, 0.0F, N), PartPose.offsetAndRotation(5.625F, -20.1F, -24.5F, 0.7614F, -1.365F, -1.2189F));
        body.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(223, 71).addBox(-2.6311F, -2.5506F, 0.0F, 5.2469F, 5.1052F, 0.0F, N), PartPose.offsetAndRotation(-2.525F, -21.65F, -24.5F, -1.3713F, 0.0008F, -0.1376F));
        body.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(234, 71).addBox(-2.6158F, -2.5506F, 0.0F, 5.2469F, 5.1052F, 0.0F, N), PartPose.offsetAndRotation(2.525F, -21.65F, -24.5F, -1.3713F, -0.0008F, 0.1376F));
        body.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(190, 113).addBox(-4.2582F, -0.7615F, 0.0F, 8.5165F, 1.5231F, 0.0F, N), PartPose.offsetAndRotation(-6.2F, -12.5F, -17.75F, 0.4048F, 1.5473F, 0.0F));
        body.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(208, 113).addBox(-4.2582F, -0.7615F, 0.0F, 8.5165F, 1.5231F, 0.0F, N), PartPose.offsetAndRotation(6.2F, -12.5F, -17.75F, 0.4048F, -1.5473F, 0.0F));
        body.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(218, 64).addBox(-4.5343F, -3.264F, 0.0F, 9.0398F, 6.8767F, 0.0F, N), PartPose.offsetAndRotation(-6.5F, -16.475F, -17.75F, 1.2915F, 1.4854F, 1.2925F));
        body.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(237, 64).addBox(-4.5056F, -3.264F, 0.0F, 9.0398F, 6.8767F, 0.0F, N), PartPose.offsetAndRotation(6.5F, -16.475F, -17.75F, 1.2915F, -1.4854F, -1.2925F));
        body.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(160, 97).addBox(-4.35F, -1.339F, 0.0F, 8.6999F, 2.678F, 0.0F, N), PartPose.offsetAndRotation(-5.9F, -20.95F, -17.75F, 0.827F, 1.4854F, 1.2925F));
        body.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(178, 97).addBox(-4.35F, -1.339F, 0.0F, 8.6999F, 2.678F, 0.0F, N), PartPose.offsetAndRotation(5.9F, -20.95F, -17.75F, 0.827F, -1.4854F, -1.2925F));
        body.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(193, 67).addBox(-4.299F, -2.7719F, 0.0F, 8.5956F, 5.4447F, 0.0F, N), PartPose.offsetAndRotation(-2.65F, -22.5F, -17.75F, -0.1491F, 1.4869F, 1.2898F));
        body.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(0, 68).addBox(-4.2966F, -2.7719F, 0.0F, 8.5956F, 5.4447F, 0.0F, N), PartPose.offsetAndRotation(2.65F, -22.5F, -17.75F, -0.1491F, -1.4869F, -1.2898F));
        body.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(226, 113).addBox(-4.2582F, -0.7615F, 0.0F, 8.5165F, 1.5231F, 0.0F, N), PartPose.offsetAndRotation(-6.4F, -12.5F, -9.25F, 0.4048F, 1.5473F, 0.0F));
        body.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(0, 114).addBox(-4.2582F, -0.7615F, 0.0F, 8.5165F, 1.5231F, 0.0F, N), PartPose.offsetAndRotation(6.4F, -12.5F, -9.25F, 0.4048F, -1.5473F, 0.0F));
        body.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(193, 59).addBox(-4.563F, -3.6128F, 0.0F, 9.0973F, 7.5744F, 0.0F, N), PartPose.offsetAndRotation(-6.7F, -16.825F, -9.25F, 1.2915F, 1.4854F, 1.2925F));
        body.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(146, 64).addBox(-4.5343F, -3.6128F, 0.0F, 9.0973F, 7.5744F, 0.0F, N), PartPose.offsetAndRotation(6.7F, -16.825F, -9.25F, 1.2915F, -1.4854F, -1.2925F));
        body.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(0, 98).addBox(-4.35F, -1.339F, 0.0F, 8.6999F, 2.678F, 0.0F, N), PartPose.offsetAndRotation(-6.1F, -21.65F, -9.25F, 0.827F, 1.4854F, 1.2925F));
        body.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(196, 99).addBox(-4.35F, -1.339F, 0.0F, 8.6999F, 2.678F, 0.0F, N), PartPose.offsetAndRotation(6.1F, -21.65F, -9.25F, 0.827F, -1.4854F, -1.2925F));
        body.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(18, 68).addBox(-4.3013F, -2.8711F, 0.0F, 8.6003F, 5.6431F, 0.0F, N), PartPose.offsetAndRotation(-2.75F, -23.2F, -9.25F, -0.1538F, 1.4868F, 1.2898F));
        body.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(36, 68).addBox(-4.299F, -2.8711F, 0.0F, 8.6003F, 5.6431F, 0.0F, N), PartPose.offsetAndRotation(2.75F, -23.2F, -9.25F, -0.1538F, -1.4868F, -1.2898F));
        body.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(46, 38).addBox(-6.6F, -5.3F, 0.0F, 13.2F, 10.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -17.3F, -5.0F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(219, 55).addBox(-4.8F, -28.2F, -3.2F, 9.6F, 5.2F, 3.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -1.7894F, 8.1482F, 0.3491F, 0.0F, 0.0F));
        body.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(183, 44).addBox(-1.6602F, -4.4F, -12.9F, 3.3203F, 8.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(13.0F, -11.0F, 13.0F, 0.0F, -0.1629F, -1.5708F));
        body.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(237, 45).addBox(-1.6602F, -4.4F, -12.9F, 3.3203F, 8.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(13.0F, -11.0F, 13.0F, 0.0F, -0.4189F, -1.5708F));
        body.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(246, 45).addBox(-1.6602F, -4.4F, -12.9F, 3.3203F, 8.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(13.0F, -11.0F, 13.0F, 0.0F, -0.6749F, -1.5708F));
        body.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(127, 46).addBox(-1.6602F, -4.4F, -12.9F, 3.3203F, 8.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(13.0F, -11.0F, 13.0F, 0.0F, -0.9308F, -1.5708F));
        body.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(73, 48).addBox(-1.6602F, -4.4F, -12.9F, 3.3203F, 8.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(13.0F, -11.0F, 13.0F, 0.0F, -1.1868F, -1.5708F));
        body.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(82, 48).addBox(-1.6602F, -4.4F, -12.9F, 3.3203F, 8.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(13.0F, -11.0F, 13.0F, 0.0F, -1.4428F, -1.5708F));
        body.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(91, 48).addBox(-1.6602F, -4.4F, -12.9F, 3.3203F, 8.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(13.0F, -11.0F, 13.0F, -3.1416F, -1.4428F, 1.5708F));
        body.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(100, 48).addBox(-1.6602F, -4.4F, -12.9F, 3.3203F, 8.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(13.0F, -11.0F, 13.0F, -3.1416F, -1.1868F, 1.5708F));
        body.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(109, 48).addBox(-1.6602F, -4.4F, -12.9F, 3.3203F, 8.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(13.0F, -11.0F, 13.0F, -3.1416F, -0.9308F, 1.5708F));
        body.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(118, 48).addBox(-1.6602F, -4.4F, -12.9F, 3.3203F, 8.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(13.0F, -11.0F, 13.0F, -3.1416F, -0.6749F, 1.5708F));
        body.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(0, 49).addBox(-1.6602F, -4.4F, -12.9F, 3.3203F, 8.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(13.0F, -11.0F, 13.0F, -3.1416F, -0.4189F, 1.5708F));
        body.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(9, 49).addBox(-1.6602F, -4.4F, -12.9F, 3.3203F, 8.8F, 0.85F, CubeDeformation.NONE), PartPose.offsetAndRotation(13.0F, -11.0F, 13.0F, -3.1416F, -0.1629F, 1.5708F));
        body.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(18, 49).addBox(-1.6602F, -4.4F, -12.9F, 3.3203F, 8.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(-13.0F, -11.0F, 13.0F, 0.0F, -0.1629F, -1.5708F));
        body.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(27, 49).addBox(-1.6602F, -4.4F, -12.9F, 3.3203F, 8.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(-13.0F, -11.0F, 13.0F, 0.0F, -0.4189F, -1.5708F));
        body.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(36, 49).addBox(-1.6602F, -4.4F, -12.9F, 3.3203F, 8.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(-13.0F, -11.0F, 13.0F, 0.0F, -0.6749F, -1.5708F));
        body.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(45, 49).addBox(-1.6602F, -4.4F, -12.9F, 3.3203F, 8.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(-13.0F, -11.0F, 13.0F, 0.0F, -0.9308F, -1.5708F));
        body.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(54, 49).addBox(-1.6602F, -4.4F, -12.9F, 3.3203F, 8.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(-13.0F, -11.0F, 13.0F, 0.0F, -1.1868F, -1.5708F));
        body.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(63, 49).addBox(-1.6602F, -4.4F, -12.9F, 3.3203F, 8.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(-13.0F, -11.0F, 13.0F, 0.0F, -1.4428F, -1.5708F));
        body.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(192, 49).addBox(-1.6602F, -4.4F, -12.9F, 3.3203F, 8.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(-13.0F, -11.0F, 13.0F, -3.1416F, -1.4428F, 1.5708F));
        body.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(201, 49).addBox(-1.6602F, -4.4F, -12.9F, 3.3203F, 8.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(-13.0F, -11.0F, 13.0F, -3.1416F, -1.1868F, 1.5708F));
        body.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(210, 49).addBox(-1.6602F, -4.4F, -12.9F, 3.3203F, 8.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(-13.0F, -11.0F, 13.0F, -3.1416F, -0.9308F, 1.5708F));
        body.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(149, 54).addBox(-1.6602F, -4.4F, -12.9F, 3.3203F, 8.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(-13.0F, -11.0F, 13.0F, -3.1416F, -0.6749F, 1.5708F));
        body.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(158, 54).addBox(-1.6602F, -4.4F, -12.9F, 3.3203F, 8.8F, 0.85F, NSWDU), PartPose.offsetAndRotation(-13.0F, -11.0F, 13.0F, -3.1416F, -0.4189F, 1.5708F));
        body.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(167, 54).addBox(-1.6602F, -4.4F, -12.9F, 3.3203F, 8.8F, 0.85F, CubeDeformation.NONE), PartPose.offsetAndRotation(-13.0F, -11.0F, 13.0F, -3.1416F, -0.1629F, 1.5708F));
        body.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(72, 58).addBox(-13.0F, -4.0F, 0.0F, 26.0F, 8.0F, 0.06F, NS), PartPose.offsetAndRotation(9.0F, -20.4F, 13.0F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(0, 59).addBox(-13.0F, -4.0F, 0.0F, 26.0F, 8.0F, 0.06F, NS), PartPose.offsetAndRotation(-9.0F, -20.4F, 13.0F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(111, 117).addBox(-1.6193F, -0.9736F, 0.0F, 3.2386F, 1.9472F, 0.0F, N), PartPose.offsetAndRotation(-11.6F, -46.9F, -4.0F, -0.4406F, 0.8923F, 0.5191F));
        body.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(118, 117).addBox(-1.6193F, -0.9736F, 0.0F, 3.2386F, 1.9472F, 0.0F, N), PartPose.offsetAndRotation(11.6F, -46.9F, -4.0F, -0.4406F, -0.8923F, -0.5191F));
        body.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(227, 93).addBox(-6.0376F, -1.0827F, 0.0F, 11.4109F, 2.1771F, 0.0F, N), PartPose.offsetAndRotation(-5.35F, -47.65F, -4.0F, -1.1767F, 0.001F, -0.0463F));
        body.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(28, 94).addBox(-5.3733F, -1.0827F, 0.0F, 11.4109F, 2.1771F, 0.0F, N), PartPose.offsetAndRotation(5.35F, -47.65F, -4.0F, -1.1767F, -0.001F, 0.0463F));
        body.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(51, 94).addBox(-5.65F, -1.0296F, 0.0F, 11.3F, 2.0591F, 0.0F, N), PartPose.offsetAndRotation(-12.3F, -47.3F, 2.65F, -1.0637F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(74, 94).addBox(-5.65F, -1.0296F, 0.0F, 11.3F, 2.0591F, 0.0F, N), PartPose.offsetAndRotation(12.3F, -47.3F, 2.65F, -1.0637F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(231, 22).addBox(-5.7055F, -5.65F, 0.0F, 11.411F, 11.3F, 0.0F, N), PartPose.offsetAndRotation(-5.7F, -48.05F, 2.65F, -1.5708F, 0.0F, -0.0438F));
        body.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(52, 26).addBox(-5.7055F, -5.65F, 0.0F, 11.411F, 11.3F, 0.0F, N), PartPose.offsetAndRotation(5.7F, -48.05F, 2.65F, -1.5708F, 0.0F, 0.0438F));
        body.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(97, 94).addBox(-5.65F, -1.0296F, 0.0F, 11.3F, 2.0591F, 0.0F, N), PartPose.offsetAndRotation(-12.3F, -47.3F, 13.95F, -1.0637F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(120, 94).addBox(-5.65F, -1.0296F, 0.0F, 11.3F, 2.0591F, 0.0F, N), PartPose.offsetAndRotation(12.3F, -47.3F, 13.95F, -1.0637F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(0, 27).addBox(-5.7055F, -5.65F, 0.0F, 11.411F, 11.3F, 0.0F, N), PartPose.offsetAndRotation(-5.7F, -48.05F, 13.95F, -1.5708F, 0.0F, -0.0438F));
        body.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(23, 27).addBox(-5.7055F, -5.65F, 0.0F, 11.411F, 11.3F, 0.0F, N), PartPose.offsetAndRotation(5.7F, -48.05F, 13.95F, -1.5708F, 0.0F, 0.0438F));
        body.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(125, 117).addBox(-1.6193F, -0.9736F, 0.0F, 3.2386F, 1.9472F, 0.0F, N), PartPose.offsetAndRotation(-11.6F, -46.9F, 20.6F, 2.701F, 0.8923F, -2.6224F));
        body.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(132, 117).addBox(-1.6193F, -0.9736F, 0.0F, 3.2386F, 1.9472F, 0.0F, N), PartPose.offsetAndRotation(11.6F, -46.9F, 20.6F, 2.701F, -0.8923F, 2.6224F));
        body.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(143, 94).addBox(-5.3733F, -1.0827F, 0.0F, 11.4109F, 2.1771F, 0.0F, N), PartPose.offsetAndRotation(-5.35F, -47.65F, 20.6F, 1.9649F, 0.001F, 3.0953F));
        body.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(166, 94).addBox(-6.0376F, -1.0827F, 0.0F, 11.4109F, 2.1771F, 0.0F, N), PartPose.offsetAndRotation(5.35F, -47.65F, 20.6F, 1.9649F, -0.001F, -3.0953F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(0, 112).addBox(-4.6F, -13.4F, -28.6F, 9.2F, 1.2F, 0.0F, N)
            .texOffs(220, 120).addBox(-3.6F, -19.9F, -28.6F, 7.2F, 0.5F, 0.0F, N)
            .texOffs(9, 119).addBox(-12.0F, -45.6F, -5.0F, 24.0F, 0.6F, 0.0F, N)
            .texOffs(57, 119).addBox(-12.0F, -46.0F, -5.0F, 24.0F, 0.4F, 0.0F, N)
            .texOffs(105, 119).addBox(-11.8F, -47.0F, -5.0F, 23.6F, 1.0F, 0.0F, N)
            .texOffs(48, 120).addBox(-10.0F, -47.5F, -5.0F, 20.0F, 0.5F, 0.0F, N), PartPose.ZERO);
        body_detail.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(44, 121).addBox(-1.45F, -0.4443F, 0.0F, 2.9001F, 0.8886F, 0.0F, N), PartPose.offsetAndRotation(-12.3F, -45.3F, -4.0F, 2.3121F, -0.9601F, -3.1416F));
        body_detail.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(50, 121).addBox(-1.45F, -0.4443F, 0.0F, 2.9001F, 0.8886F, 0.0F, N), PartPose.offsetAndRotation(12.3F, -45.3F, -4.0F, 2.3121F, 0.9601F, 3.1416F));
        body_detail.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(145, 117).addBox(-1.354F, -0.4063F, 0.0F, 2.5858F, 1.1853F, 0.0F, N), PartPose.offsetAndRotation(-12.6F, -46.0F, -4.0F, 0.2295F, 0.922F, 0.5302F));
        body_detail.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(151, 117).addBox(-1.2318F, -0.4063F, 0.0F, 2.5858F, 1.1853F, 0.0F, N), PartPose.offsetAndRotation(12.6F, -46.0F, -4.0F, 0.2295F, -0.922F, -0.5302F));
        body_detail.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(128, 120).addBox(-5.65F, -0.5F, 0.0F, 11.3F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(-13.0F, -45.3F, 2.65F, -0.9273F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(151, 120).addBox(-5.65F, -0.5F, 0.0F, 11.3F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(13.0F, -45.3F, 2.65F, -0.9273F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(72, 111).addBox(-5.65F, -0.6083F, 0.0F, 11.3F, 1.2166F, 0.0F, N), PartPose.offsetAndRotation(-13.3F, -46.2F, 2.65F, -0.1651F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(95, 111).addBox(-5.65F, -0.6083F, 0.0F, 11.3F, 1.2166F, 0.0F, N), PartPose.offsetAndRotation(13.3F, -46.2F, 2.65F, -0.1651F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(174, 120).addBox(-5.65F, -0.5F, 0.0F, 11.3F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(-13.0F, -45.3F, 13.95F, -0.9273F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(197, 120).addBox(-5.65F, -0.5F, 0.0F, 11.3F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(13.0F, -45.3F, 13.95F, -0.9273F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(118, 111).addBox(-5.65F, -0.6083F, 0.0F, 11.3F, 1.2166F, 0.0F, N), PartPose.offsetAndRotation(-13.3F, -46.2F, 13.95F, -0.1651F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(141, 111).addBox(-5.65F, -0.6083F, 0.0F, 11.3F, 1.2166F, 0.0F, N), PartPose.offsetAndRotation(13.3F, -46.2F, 13.95F, -0.1651F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(56, 121).addBox(-1.45F, -0.4443F, 0.0F, 2.9001F, 0.8886F, 0.0F, N), PartPose.offsetAndRotation(-12.3F, -45.3F, 20.6F, -0.8295F, -0.9601F, 0.0F));
        body_detail.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(62, 121).addBox(-1.45F, -0.4443F, 0.0F, 2.9001F, 0.8886F, 0.0F, N), PartPose.offsetAndRotation(12.3F, -45.3F, 20.6F, -0.8295F, 0.9601F, 0.0F));
        body_detail.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(157, 117).addBox(-1.2318F, -0.4063F, 0.0F, 2.5858F, 1.1853F, 0.0F, N), PartPose.offsetAndRotation(-12.6F, -46.0F, 20.6F, -2.9121F, 0.922F, -2.6114F));
        body_detail.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(163, 117).addBox(-1.354F, -0.4063F, 0.0F, 2.5858F, 1.1853F, 0.0F, N), PartPose.offsetAndRotation(12.6F, -46.0F, 20.6F, -2.9121F, -0.922F, 2.6114F));
        body_detail.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(153, 119).addBox(-12.0F, -0.3F, 0.0F, 24.0F, 0.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -45.3F, 21.6F, -3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(201, 119).addBox(-12.0F, -0.2F, 0.0F, 24.0F, 0.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -45.8F, 21.6F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(0, 120).addBox(-11.8F, -0.5F, 0.0F, 23.6F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -46.5F, 21.6F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(88, 120).addBox(-10.0F, -0.3333F, 0.0F, 20.0F, 0.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -47.1667F, 21.6F, 3.1416F, 0.0F, 3.1416F));
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(108, 87).addBox(1.75F, -18.4F, -28.9F, 2.9F, 2.4F, 0.7F, CubeDeformation.NONE)
            .texOffs(116, 87).addBox(-4.65F, -18.4F, -28.9F, 2.9F, 2.4F, 0.7F, CubeDeformation.NONE)
            .texOffs(160, 77).addBox(-4.0F, -15.8F, -29.0F, 8.0F, 3.4F, 0.8F, CubeDeformation.NONE)
            .texOffs(7, 101).addBox(-1.3F, -18.2F, -29.0F, 2.6F, 2.0F, 0.6F, CubeDeformation.NONE)
            .texOffs(165, 71).addBox(4.2F, -12.6F, -20.4F, 1.4F, 3.2F, 2.2F, NSEDU)
            .texOffs(136, 72).addBox(4.2F, -12.6F, -17.0F, 1.4F, 3.2F, 2.2F, CubeDeformation.NONE)
            .texOffs(144, 72).addBox(4.2F, -12.6F, -13.6F, 1.4F, 3.2F, 2.2F, NSEDU)
            .texOffs(152, 72).addBox(4.2F, -12.6F, -10.2F, 1.4F, 3.2F, 2.2F, CubeDeformation.NONE)
            .texOffs(112, 73).addBox(-5.6F, -12.6F, -20.4F, 1.4F, 3.2F, 2.2F, NSWDU)
            .texOffs(188, 73).addBox(-5.6F, -12.6F, -17.0F, 1.4F, 3.2F, 2.2F, CubeDeformation.NONE)
            .texOffs(196, 73).addBox(-5.6F, -12.6F, -13.6F, 1.4F, 3.2F, 2.2F, NSWDU)
            .texOffs(0, 74).addBox(-5.6F, -12.6F, -10.2F, 1.4F, 3.2F, 2.2F, NSWDU)
            .texOffs(178, 74).addBox(-2.5F, -12.1F, -28.0F, 5.0F, 5.0F, 0.0F, N)
            .texOffs(76, 83).addBox(-9.0F, -6.2F, -19.0F, 18.0F, 2.0F, 2.0F, CubeDeformation.NONE)
            .texOffs(127, 56).addBox(-2.2F, -8.4F, -20.4F, 4.4F, 3.4F, 4.8F, NSWEU)
            .texOffs(127, 36).addBox(6.4F, -9.0F, -32.6F, 1.6F, 5.65F, 3.8F, CubeDeformation.NONE)
            .texOffs(193, 39).addBox(4.6F, -9.0F, -32.6F, 1.6F, 6.0F, 3.8F, CubeDeformation.NONE)
            .texOffs(204, 39).addBox(2.8F, -9.0F, -32.6F, 1.6F, 6.0F, 3.8F, CubeDeformation.NONE)
            .texOffs(215, 39).addBox(1.0F, -9.0F, -32.6F, 1.6F, 6.0F, 3.8F, CubeDeformation.NONE)
            .texOffs(150, 44).addBox(-0.8F, -9.0F, -32.6F, 1.6F, 6.0F, 3.8F, CubeDeformation.NONE)
            .texOffs(161, 44).addBox(-2.6F, -9.0F, -32.6F, 1.6F, 6.0F, 3.8F, CubeDeformation.NONE)
            .texOffs(172, 44).addBox(-4.4F, -9.0F, -32.6F, 1.6F, 6.0F, 3.8F, CubeDeformation.NONE)
            .texOffs(138, 45).addBox(-6.2F, -9.0F, -32.6F, 1.6F, 6.0F, 3.8F, CubeDeformation.NONE)
            .texOffs(226, 45).addBox(-8.0F, -9.0F, -32.6F, 1.6F, 5.65F, 3.8F, CubeDeformation.NONE)
            .texOffs(8, 74).addBox(-5.0F, -9.4F, -29.2F, 10.0F, 2.6F, 2.2F, CubeDeformation.NONE)
            .texOffs(118, 23).addBox(-3.4F, -18.4F, 0.0F, 6.8F, 5.4F, 7.0F, SWEDU)
            .texOffs(176, 59).addBox(-2.0F, -21.4F, 7.0F, 4.0F, 3.8F, 4.4F, NSWED)
            .texOffs(245, 71).addBox(12.5F, -19.5F, 23.8F, 3.8F, 4.1F, 1.4F, CubeDeformation.NONE)
            .texOffs(232, 86).addBox(12.8F, -17.3F, 24.2F, 3.2F, 1.6F, 1.4F, SWEDU)
            .texOffs(96, 74).addBox(8.5F, -22.6F, 18.0F, 2.6F, 1.6F, 2.8F, CubeDeformation.NONE)
            .texOffs(242, 86).addBox(6.9F, -45.0F, -5.3F, 3.4F, 2.4F, 1.4F, CubeDeformation.NONE)
            .texOffs(30, 87).addBox(6.9F, -45.0F, 20.7F, 3.4F, 2.4F, 1.4F, CubeDeformation.NONE)
            .texOffs(125, 72).addBox(-16.3F, -19.5F, 23.8F, 3.8F, 4.1F, 1.4F, CubeDeformation.NONE)
            .texOffs(50, 87).addBox(-16.0F, -17.3F, 24.2F, 3.2F, 1.6F, 1.4F, SWEDU)
            .texOffs(204, 77).addBox(-11.1F, -22.6F, 18.0F, 2.6F, 1.6F, 2.8F, CubeDeformation.NONE)
            .texOffs(60, 87).addBox(-10.3F, -45.0F, -5.3F, 3.4F, 2.4F, 1.4F, CubeDeformation.NONE)
            .texOffs(70, 87).addBox(-10.3F, -45.0F, 20.7F, 3.4F, 2.4F, 1.4F, CubeDeformation.NONE)
            .texOffs(33, 83).addBox(-9.8F, -45.6F, 18.6F, 19.6F, 1.6F, 1.6F, NSDU)
            .texOffs(75, 37).addBox(-10.0F, -13.2F, 10.0F, 20.0F, 4.4F, 6.0F, CubeDeformation.NONE)
            .texOffs(87, 67).addBox(3.4F, -17.0F, 18.4F, 4.6F, 3.6F, 2.6F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(33, 74).addBox(-21.0F, -17.8F, -6.75F, 10.4F, 3.8F, 0.6F, CubeDeformation.NONE)
            .texOffs(55, 74).addBox(-21.0F, -17.8F, 6.15F, 10.4F, 3.8F, 0.6F, CubeDeformation.NONE)
            .texOffs(227, 90).addBox(-24.0F, -8.4F, -5.0F, 13.0F, 2.0F, 0.8F, NWDU)
            .texOffs(92, 91).addBox(-11.0F, -8.4F, -5.0F, 13.0F, 2.0F, 0.8F, NEDU)
            .texOffs(120, 91).addBox(-24.0F, -8.4F, 4.2F, 13.0F, 2.0F, 0.8F, SWDU)
            .texOffs(0, 92).addBox(-11.0F, -8.4F, 4.2F, 13.0F, 2.0F, 0.8F, SEDU)
            .texOffs(125, 65).addBox(5.0F, -22.0F, 7.0F, 7.0F, 4.4F, 2.0F, NSWED)
            .texOffs(235, 82).addBox(4.8F, -24.55F, -4.0F, 5.9F, 2.35F, 1.0F, CubeDeformation.NONE)
            .texOffs(116, 83).addBox(4.8F, -24.55F, 3.0F, 5.9F, 2.35F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(91, 0).addBox(-4.4F, 11.75F, -12.4F, 8.8F, 15.65F, 6.4F, NSWEU)
            .texOffs(122, 0).addBox(-4.4F, -4.0F, -12.4F, 8.8F, 15.75F, 6.4F, NSWED)
            .texOffs(26, 103).addBox(-1.2F, 32.4F, -5.8F, 2.4F, 2.4F, 0.6F, CubeDeformation.NONE)
            .texOffs(153, 22).addBox(-9.2F, -20.0F, -17.6F, 18.4F, 20.0F, 1.2F, CubeDeformation.NONE)
            .texOffs(54, 68).addBox(-3.7F, -10.7F, -22.4F, 7.4F, 5.2F, 0.8F, SWEDU)
            .texOffs(129, 78).addBox(7.6F, -0.8F, -8.2F, 3.4F, 4.0F, 0.8F, CubeDeformation.NONE)
            .texOffs(138, 78).addBox(7.6F, -0.8F, -12.8F, 3.4F, 4.0F, 0.8F, CubeDeformation.NONE)
            .texOffs(147, 78).addBox(-11.0F, -0.8F, -8.2F, 3.4F, 4.0F, 0.8F, CubeDeformation.NONE)
            .texOffs(8, 79).addBox(-11.0F, -0.8F, -12.8F, 3.4F, 4.0F, 0.8F, CubeDeformation.NONE)
            .texOffs(17, 79).addBox(-1.7F, -10.6F, -49.0F, 3.4F, 3.2F, 1.0F, NWEDU)
            .texOffs(52, 0).addBox(-5.4F, -19.0F, -16.4F, 10.8F, 17.0F, 8.2F, SWEDU)
            .texOffs(80, 87).addBox(-2.2F, -21.4F, -13.0F, 4.4F, 2.6F, 0.6F, NSWED)
            .texOffs(241, 0).addBox(-2.0F, -27.4F, -6.8F, 4.0F, 19.4F, 1.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(132, 103).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(4.4F, -8.4F, -6.6F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(137, 103).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(5.9F, -8.4F, -6.6F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(182, 103).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-4.4F, -8.4F, -6.6F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(0, 104).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-5.9F, -8.4F, -6.6F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(32, 103).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-6.0F, -22.0F, -13.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(38, 103).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-6.0F, -24.4F, -13.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(0, 95).addBox(-4.3F, -1.7F, -0.5524F, 8.6F, 1.7F, 1.1047F, D), PartPose.offsetAndRotation(-6.0F, -28.7F, -13.0F, -1.2566F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(210, 96).addBox(-4.3F, -1.7F, -0.5524F, 8.6F, 1.7F, 1.1047F, D), PartPose.offsetAndRotation(-6.0F, -28.7F, -13.0F, -0.6283F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(230, 96).addBox(-4.3F, -1.7F, -0.5524F, 8.6F, 1.7F, 1.1047F, D), PartPose.offsetAndRotation(-6.0F, -28.7F, -13.0F, 0.0F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(20, 97).addBox(-4.3F, -1.7F, -0.5524F, 8.6F, 1.7F, 1.1047F, D), PartPose.offsetAndRotation(-6.0F, -28.7F, -13.0F, 0.6283F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(40, 97).addBox(-4.3F, -1.7F, -0.5524F, 8.6F, 1.7F, 1.1047F, D), PartPose.offsetAndRotation(-6.0F, -28.7F, -13.0F, 1.2566F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(60, 97).addBox(-4.3F, -1.7F, -0.5524F, 8.6F, 1.7F, 1.1047F, D), PartPose.offsetAndRotation(-6.0F, -28.7F, -13.0F, 1.885F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(80, 97).addBox(-4.3F, -1.7F, -0.5524F, 8.6F, 1.7F, 1.1047F, D), PartPose.offsetAndRotation(-6.0F, -28.7F, -13.0F, 2.5133F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(100, 97).addBox(-4.3F, -1.7F, -0.5524F, 8.6F, 1.7F, 1.1047F, D), PartPose.offsetAndRotation(-6.0F, -28.7F, -13.0F, 3.1416F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(120, 97).addBox(-4.3F, -1.7F, -0.5524F, 8.6F, 1.7F, 1.1047F, D), PartPose.offsetAndRotation(-6.0F, -28.7F, -13.0F, -2.5133F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(140, 97).addBox(-4.3F, -1.7F, -0.5524F, 8.6F, 1.7F, 1.1047F, D), PartPose.offsetAndRotation(-6.0F, -28.7F, -13.0F, -1.885F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(124, 87).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-6.0F, -24.4F, -13.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(132, 87).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-6.0F, -33.0F, -13.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(185, 117).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-6.0F, -33.0F, -13.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(189, 117).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-6.0F, -41.4F, -13.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(227, 105).addBox(-1.0F, 0.0F, -0.4F, 2.0F, 2.2F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(-6.0F, -41.2F, -12.0F, -1.0821F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(232, 105).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(6.0F, -22.0F, -12.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(0, 84).addBox(-1.7F, -2.1F, -0.6823F, 3.4F, 2.1F, 1.3647F, D), PartPose.offsetAndRotation(6.0F, -31.7F, -12.0F, -1.2566F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(10, 84).addBox(-1.7F, -2.1F, -0.6823F, 3.4F, 2.1F, 1.3647F, D), PartPose.offsetAndRotation(6.0F, -31.7F, -12.0F, -0.6283F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(20, 84).addBox(-1.7F, -2.1F, -0.6823F, 3.4F, 2.1F, 1.3647F, D), PartPose.offsetAndRotation(6.0F, -31.7F, -12.0F, 0.0F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(152, 86).addBox(-1.7F, -2.1F, -0.6823F, 3.4F, 2.1F, 1.3647F, D), PartPose.offsetAndRotation(6.0F, -31.7F, -12.0F, 0.6283F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(162, 86).addBox(-1.7F, -2.1F, -0.6823F, 3.4F, 2.1F, 1.3647F, D), PartPose.offsetAndRotation(6.0F, -31.7F, -12.0F, 1.2566F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(172, 86).addBox(-1.7F, -2.1F, -0.6823F, 3.4F, 2.1F, 1.3647F, D), PartPose.offsetAndRotation(6.0F, -31.7F, -12.0F, 1.885F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(182, 86).addBox(-1.7F, -2.1F, -0.6823F, 3.4F, 2.1F, 1.3647F, D), PartPose.offsetAndRotation(6.0F, -31.7F, -12.0F, 2.5133F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(192, 86).addBox(-1.7F, -2.1F, -0.6823F, 3.4F, 2.1F, 1.3647F, D), PartPose.offsetAndRotation(6.0F, -31.7F, -12.0F, 3.1416F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(202, 86).addBox(-1.7F, -2.1F, -0.6823F, 3.4F, 2.1F, 1.3647F, D), PartPose.offsetAndRotation(6.0F, -31.7F, -12.0F, -2.5133F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(212, 86).addBox(-1.7F, -2.1F, -0.6823F, 3.4F, 2.1F, 1.3647F, D), PartPose.offsetAndRotation(6.0F, -31.7F, -12.0F, -1.885F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(245, 77).addBox(-2.25F, -2.25F, 0.0F, 4.5F, 4.5F, 0.0F, N), PartPose.offsetAndRotation(6.0F, -30.0F, -12.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(120, 78).addBox(-2.25F, -2.25F, 0.0F, 4.5F, 4.5F, 0.0F, N), PartPose.offsetAndRotation(6.0F, -33.4F, -12.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(225, 77).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(6.0F, -33.4F, -12.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(235, 77).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(6.0F, -34.2F, -12.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(247, 105).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(4.2F, -25.0F, -3.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(44, 103).addBox(-1.0F, -30.8F, 1.25F, 2.0F, 1.6F, 0.75F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -7.6554F, 21.6818F, 0.7854F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(10, 106).addBox(-0.8F, -1.2F, -0.25F, 1.6F, 2.4F, 0.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(6.6F, -19.8F, 0.05F, 0.4363F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(15, 106).addBox(-0.8F, -1.2F, -0.25F, 1.6F, 2.4F, 0.5F, SWEU), PartPose.offsetAndRotation(4.8F, -19.8F, 0.05F, 0.4363F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(20, 106).addBox(-0.8F, -1.2F, -0.25F, 1.6F, 2.4F, 0.5F, NSWEU), PartPose.offsetAndRotation(-5.8F, -19.8F, 0.05F, 0.4363F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(53, 59).addBox(-3.9F, -3.35F, -0.7F, 7.8F, 6.7F, 1.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -23.1F, 7.85F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(231, 34).addBox(-3.8F, -32.0F, 10.3F, 7.6F, 8.6F, 1.4F, CubeDeformation.NONE)
            .texOffs(246, 55).addBox(3.0F, -30.0F, 9.5F, 1.0F, 5.4F, 2.0F, CubeDeformation.NONE)
            .texOffs(212, 59).addBox(-4.0F, -30.0F, 9.5F, 1.0F, 5.4F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -2.7568F, -4.6291F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(33, 79).addBox(-14.2F, -0.9F, -0.9F, 28.4F, 1.8F, 1.8F, NSEDU), PartPose.offsetAndRotation(9.8F, -31.2F, 19.4F, -1.5708F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(156, 82).addBox(-14.2F, -0.9F, -0.9F, 28.4F, 1.8F, 1.8F, NSEDU), PartPose.offsetAndRotation(-9.8F, -31.2F, 19.4F, -1.5708F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-12.8F, -13.1F, 0.0F, 25.6F, 26.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -45.1F, 8.3F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(65, 106).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(8.1F, -7.0F, 28.8F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(70, 106).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(6.7F, -7.0F, 28.8F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(236, 117).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(2.4F, -14.6F, 20.2F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(185, 108).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-6.7F, -7.0F, 28.8F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(190, 108).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-8.1F, -7.0F, 28.8F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(248, 117).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-2.4F, -14.6F, 20.2F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(0, 118).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-4.3F, -14.6F, 20.2F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(229, 117).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -11.0F, 21.6F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(72, 67).addBox(-3.6F, -3.3F, 0.0F, 7.2F, 6.6F, 0.06F, NS), PartPose.offsetAndRotation(0.0F, -37.7F, 20.5F, 3.1416F, 0.0F, 3.1416F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(40, 109).addBox(6.4F, -14.8F, -7.6F, 0.7F, 1.4F, 1.2F, CubeDeformation.NONE)
            .texOffs(44, 109).addBox(-7.2F, -14.8F, -7.6F, 0.7F, 1.4F, 1.2F, CubeDeformation.NONE)
            .texOffs(144, 109).addBox(-6.4F, -6.55F, -15.95F, 12.8F, 0.7F, 0.7F, CubeDeformation.NONE)
            .texOffs(5, 104).addBox(6.7F, -9.9F, -31.8F, 1.0F, 0.9F, 1.2F, NSWED)
            .texOffs(187, 105).addBox(4.9F, -9.9F, -31.8F, 1.0F, 0.9F, 1.2F, NSWED)
            .texOffs(192, 105).addBox(3.1F, -9.9F, -31.8F, 1.0F, 0.9F, 1.2F, NSWED)
            .texOffs(197, 105).addBox(1.3F, -9.9F, -31.8F, 1.0F, 0.9F, 1.2F, NSWED)
            .texOffs(202, 105).addBox(-0.5F, -9.9F, -31.8F, 1.0F, 0.9F, 1.2F, NSWED)
            .texOffs(207, 105).addBox(-2.3F, -9.9F, -31.8F, 1.0F, 0.9F, 1.2F, NSWED)
            .texOffs(212, 105).addBox(-4.1F, -9.9F, -31.8F, 1.0F, 0.9F, 1.2F, NSWED)
            .texOffs(217, 105).addBox(-5.9F, -9.9F, -31.8F, 1.0F, 0.9F, 1.2F, NSWED)
            .texOffs(222, 105).addBox(-7.7F, -9.9F, -31.8F, 1.0F, 0.9F, 1.2F, NSWED)
            .texOffs(71, 100).addBox(14.4F, -23.8F, 3.6F, 2.4F, 1.4F, 1.2F, CubeDeformation.NONE)
            .texOffs(146, 23).addBox(7.4F, -16.8F, -3.2F, 0.8F, 9.4F, 0.8F, CubeDeformation.NONE)
            .texOffs(95, 100).addBox(-16.8F, -23.8F, 3.6F, 2.4F, 1.4F, 1.2F, CubeDeformation.NONE)
            .texOffs(146, 34).addBox(-8.2F, -16.8F, -3.2F, 0.8F, 9.4F, 0.8F, CubeDeformation.NONE), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(72, 109).addBox(-8.9417F, -0.5488F, 0.0F, 17.9036F, 1.3968F, 0.0F, N), PartPose.offsetAndRotation(6.71F, -19.25F, -17.7F, 1.1195F, -1.4961F, -1.1206F));
        trim_detail.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(108, 109).addBox(-8.9619F, -0.5488F, 0.0F, 17.9036F, 1.3968F, 0.0F, N), PartPose.offsetAndRotation(-6.71F, -19.25F, -17.7F, 1.1195F, 1.4961F, 1.1206F));
        trim_detail.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(92, 103).addBox(-0.4971F, -1.2F, -0.75F, 0.9941F, 1.2F, 1.5F, D), PartPose.offsetAndRotation(5.15F, -8.4F, -6.6F, -1.5708F, -1.1781F, 1.5708F));
        trim_detail.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(97, 103).addBox(-0.4971F, -1.2F, -0.75F, 0.9941F, 1.2F, 1.5F, D), PartPose.offsetAndRotation(5.15F, -8.4F, -6.6F, -1.5708F, -0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(102, 103).addBox(-0.4971F, -1.2F, -0.75F, 0.9941F, 1.2F, 1.5F, D), PartPose.offsetAndRotation(5.15F, -8.4F, -6.6F, -1.5708F, 0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(107, 103).addBox(-0.4971F, -1.2F, -0.75F, 0.9941F, 1.2F, 1.5F, D), PartPose.offsetAndRotation(5.15F, -8.4F, -6.6F, -1.5708F, 1.1781F, 1.5708F));
        trim_detail.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(112, 103).addBox(-0.4971F, -1.2F, -0.75F, 0.9941F, 1.2F, 1.5F, D), PartPose.offsetAndRotation(5.15F, -8.4F, -6.6F, 1.5708F, 1.1781F, -1.5708F));
        trim_detail.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(117, 103).addBox(-0.4971F, -1.2F, -0.75F, 0.9941F, 1.2F, 1.5F, D), PartPose.offsetAndRotation(5.15F, -8.4F, -6.6F, 1.5708F, 0.3927F, -1.5708F));
        trim_detail.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(122, 103).addBox(-0.4971F, -1.2F, -0.75F, 0.9941F, 1.2F, 1.5F, D), PartPose.offsetAndRotation(5.15F, -8.4F, -6.6F, 1.5708F, -0.3927F, -1.5708F));
        trim_detail.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(127, 103).addBox(-0.4971F, -1.2F, -0.75F, 0.9941F, 1.2F, 1.5F, D), PartPose.offsetAndRotation(5.15F, -8.4F, -6.6F, 1.5708F, -1.1781F, -1.5708F));
        trim_detail.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(142, 103).addBox(-0.4971F, -1.2F, -0.75F, 0.9941F, 1.2F, 1.5F, D), PartPose.offsetAndRotation(-5.15F, -8.4F, -6.6F, -1.5708F, -1.1781F, 1.5708F));
        trim_detail.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(147, 103).addBox(-0.4971F, -1.2F, -0.75F, 0.9941F, 1.2F, 1.5F, D), PartPose.offsetAndRotation(-5.15F, -8.4F, -6.6F, -1.5708F, -0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(152, 103).addBox(-0.4971F, -1.2F, -0.75F, 0.9941F, 1.2F, 1.5F, D), PartPose.offsetAndRotation(-5.15F, -8.4F, -6.6F, -1.5708F, 0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(157, 103).addBox(-0.4971F, -1.2F, -0.75F, 0.9941F, 1.2F, 1.5F, D), PartPose.offsetAndRotation(-5.15F, -8.4F, -6.6F, -1.5708F, 1.1781F, 1.5708F));
        trim_detail.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(162, 103).addBox(-0.4971F, -1.2F, -0.75F, 0.9941F, 1.2F, 1.5F, D), PartPose.offsetAndRotation(-5.15F, -8.4F, -6.6F, 1.5708F, 1.1781F, -1.5708F));
        trim_detail.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(167, 103).addBox(-0.4971F, -1.2F, -0.75F, 0.9941F, 1.2F, 1.5F, D), PartPose.offsetAndRotation(-5.15F, -8.4F, -6.6F, 1.5708F, 0.3927F, -1.5708F));
        trim_detail.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(172, 103).addBox(-0.4971F, -1.2F, -0.75F, 0.9941F, 1.2F, 1.5F, D), PartPose.offsetAndRotation(-5.15F, -8.4F, -6.6F, 1.5708F, -0.3927F, -1.5708F));
        trim_detail.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(177, 103).addBox(-0.4971F, -1.2F, -0.75F, 0.9941F, 1.2F, 1.5F, D), PartPose.offsetAndRotation(-5.15F, -8.4F, -6.6F, 1.5708F, -1.1781F, -1.5708F));
        trim_detail.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(147, 87).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -9.6F, -27.6F, 0.0F, 0.0F, 0.2618F));
        trim_detail.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(0, 88).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -9.6F, -27.6F, 0.0F, 0.0F, 0.7854F));
        trim_detail.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(5, 88).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -9.6F, -27.6F, 0.0F, 0.0F, 1.309F));
        trim_detail.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(10, 88).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -9.6F, -27.6F, 0.0F, 0.0F, 1.8326F));
        trim_detail.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(157, 90).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -9.6F, -27.6F, 0.0F, 0.0F, -1.8326F));
        trim_detail.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(162, 90).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -9.6F, -27.6F, 0.0F, 0.0F, -1.309F));
        trim_detail.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(167, 90).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -9.6F, -27.6F, 0.0F, 0.0F, -0.7854F));
        trim_detail.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(172, 90).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -9.6F, -27.6F, 0.0F, 0.0F, -0.2618F));
        trim_detail.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(139, 117).addBox(-0.9F, -0.4F, -0.4F, 1.8F, 0.8F, 0.8F, NSWDU), PartPose.offsetAndRotation(0.0F, -6.5F, -34.0F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(190, 102).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-6.0F, -23.2F, -13.0F, -1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(197, 102).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-6.0F, -23.2F, -13.0F, -0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(204, 102).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-6.0F, -23.2F, -13.0F, 0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(211, 102).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-6.0F, -23.2F, -13.0F, 1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(218, 102).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-6.0F, -23.2F, -13.0F, 1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(225, 102).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-6.0F, -23.2F, -13.0F, 2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(232, 102).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-6.0F, -23.2F, -13.0F, -2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(239, 102).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-6.0F, -23.2F, -13.0F, -1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(38, 112).addBox(-4.2F, -0.85F, -0.3521F, 8.4F, 0.85F, 0.7042F, D), PartPose.offsetAndRotation(-6.0F, -37.2F, -13.0F, -1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(57, 113).addBox(-4.2F, -0.85F, -0.3521F, 8.4F, 0.85F, 0.7042F, D), PartPose.offsetAndRotation(-6.0F, -37.2F, -13.0F, -0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(76, 113).addBox(-4.2F, -0.85F, -0.3521F, 8.4F, 0.85F, 0.7042F, D), PartPose.offsetAndRotation(-6.0F, -37.2F, -13.0F, 0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(95, 113).addBox(-4.2F, -0.85F, -0.3521F, 8.4F, 0.85F, 0.7042F, D), PartPose.offsetAndRotation(-6.0F, -37.2F, -13.0F, 1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(114, 113).addBox(-4.2F, -0.85F, -0.3521F, 8.4F, 0.85F, 0.7042F, D), PartPose.offsetAndRotation(-6.0F, -37.2F, -13.0F, 1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(133, 113).addBox(-4.2F, -0.85F, -0.3521F, 8.4F, 0.85F, 0.7042F, D), PartPose.offsetAndRotation(-6.0F, -37.2F, -13.0F, 2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(152, 113).addBox(-4.2F, -0.85F, -0.3521F, 8.4F, 0.85F, 0.7042F, D), PartPose.offsetAndRotation(-6.0F, -37.2F, -13.0F, -2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(171, 113).addBox(-4.2F, -0.85F, -0.3521F, 8.4F, 0.85F, 0.7042F, D), PartPose.offsetAndRotation(-6.0F, -37.2F, -13.0F, -1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(18, 114).addBox(-4.0F, -1.0F, -0.4142F, 8.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(6.0F, -26.0F, -12.0F, -1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(36, 114).addBox(-4.0F, -1.0F, -0.4142F, 8.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(6.0F, -26.0F, -12.0F, -0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(54, 115).addBox(-4.0F, -1.0F, -0.4142F, 8.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(6.0F, -26.0F, -12.0F, 0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(72, 115).addBox(-4.0F, -1.0F, -0.4142F, 8.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(6.0F, -26.0F, -12.0F, 1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(90, 115).addBox(-4.0F, -1.0F, -0.4142F, 8.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(6.0F, -26.0F, -12.0F, 1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(108, 115).addBox(-4.0F, -1.0F, -0.4142F, 8.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(6.0F, -26.0F, -12.0F, 2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(126, 115).addBox(-4.0F, -1.0F, -0.4142F, 8.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(6.0F, -26.0F, -12.0F, -2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(144, 115).addBox(-4.0F, -1.0F, -0.4142F, 8.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(6.0F, -26.0F, -12.0F, -1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(177, 90).addBox(-0.7473F, -2.3F, -0.4F, 1.4946F, 2.3F, 0.8F, D), PartPose.offsetAndRotation(6.0F, -33.8F, -12.0F, -1.5708F, 0.3142F, 0.0F));
        trim_detail.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(182, 90).addBox(-0.7473F, -2.3F, -0.4F, 1.4946F, 2.3F, 0.8F, D), PartPose.offsetAndRotation(6.0F, -33.8F, -12.0F, -1.5708F, 0.9425F, 0.0F));
        trim_detail.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(187, 90).addBox(-0.7473F, -2.3F, -0.4F, 1.4946F, 2.3F, 0.8F, D), PartPose.offsetAndRotation(6.0F, -33.8F, -12.0F, -1.5708F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(192, 90).addBox(-0.7473F, -2.3F, -0.4F, 1.4946F, 2.3F, 0.8F, D), PartPose.offsetAndRotation(6.0F, -33.8F, -12.0F, 1.5708F, 0.9425F, 3.1416F));
        trim_detail.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(197, 90).addBox(-0.7473F, -2.3F, -0.4F, 1.4946F, 2.3F, 0.8F, D), PartPose.offsetAndRotation(6.0F, -33.8F, -12.0F, 1.5708F, 0.3142F, 3.1416F));
        trim_detail.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(202, 90).addBox(-0.7473F, -2.3F, -0.4F, 1.4946F, 2.3F, 0.8F, D), PartPose.offsetAndRotation(6.0F, -33.8F, -12.0F, 1.5708F, -0.3142F, -3.1416F));
        trim_detail.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(207, 90).addBox(-0.7473F, -2.3F, -0.4F, 1.4946F, 2.3F, 0.8F, D), PartPose.offsetAndRotation(6.0F, -33.8F, -12.0F, 1.5708F, -0.9425F, -3.1416F));
        trim_detail.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(212, 90).addBox(-0.7473F, -2.3F, -0.4F, 1.4946F, 2.3F, 0.8F, D), PartPose.offsetAndRotation(6.0F, -33.8F, -12.0F, -1.5708F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(217, 90).addBox(-0.7473F, -2.3F, -0.4F, 1.4946F, 2.3F, 0.8F, D), PartPose.offsetAndRotation(6.0F, -33.8F, -12.0F, -1.5708F, -0.9425F, 0.0F));
        trim_detail.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(222, 90).addBox(-0.7473F, -2.3F, -0.4F, 1.4946F, 2.3F, 0.8F, D), PartPose.offsetAndRotation(6.0F, -33.8F, -12.0F, -1.5708F, -0.3142F, 0.0F));
        trim_detail.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(193, 117).addBox(-0.4142F, -1.0F, -0.5F, 0.8284F, 1.0F, 1.0F, D), PartPose.offsetAndRotation(4.2F, -24.5F, -3.0F, -1.5708F, 0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(197, 117).addBox(-0.4142F, -1.0F, -0.5F, 0.8284F, 1.0F, 1.0F, D), PartPose.offsetAndRotation(4.2F, -24.5F, -3.0F, -1.5708F, 1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(201, 117).addBox(-0.4142F, -1.0F, -0.5F, 0.8284F, 1.0F, 1.0F, D), PartPose.offsetAndRotation(4.2F, -24.5F, -3.0F, 1.5708F, 1.1781F, 3.1416F));
        trim_detail.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(205, 117).addBox(-0.4142F, -1.0F, -0.5F, 0.8284F, 1.0F, 1.0F, D), PartPose.offsetAndRotation(4.2F, -24.5F, -3.0F, 1.5708F, 0.3927F, 3.1416F));
        trim_detail.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(209, 117).addBox(-0.4142F, -1.0F, -0.5F, 0.8284F, 1.0F, 1.0F, D), PartPose.offsetAndRotation(4.2F, -24.5F, -3.0F, 1.5708F, -0.3927F, -3.1416F));
        trim_detail.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(213, 117).addBox(-0.4142F, -1.0F, -0.5F, 0.8284F, 1.0F, 1.0F, D), PartPose.offsetAndRotation(4.2F, -24.5F, -3.0F, 1.5708F, -1.1781F, -3.1416F));
        trim_detail.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(104, 117).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(0.0F, -30.0F, 1.6F, 0.7603F, -0.2203F, 0.2258F));
    }

    private static void trim2(PartDefinition root) {
        PartDefinition trim_detail = root.getChild("trim").getChild("detail");
        trim_detail.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(104, 117).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(0.0F, -30.0F, 1.6F, 0.5314F, -0.609F, 0.7718F));
        trim_detail.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(104, 117).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(0.0F, -30.0F, 1.6F, 0.0F, -0.7854F, 1.5708F));
        trim_detail.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(104, 117).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(0.0F, -30.0F, 1.6F, -0.5314F, -0.609F, 2.3698F));
        trim_detail.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(104, 117).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(0.0F, -30.0F, 1.6F, -0.7603F, -0.2203F, 2.9158F));
        trim_detail.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(104, 117).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(0.0F, -30.0F, 1.6F, -0.7603F, 0.2203F, -2.9158F));
        trim_detail.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(104, 117).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(0.0F, -30.0F, 1.6F, -0.5314F, 0.609F, -2.3698F));
        trim_detail.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(104, 117).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(0.0F, -30.0F, 1.6F, 0.0F, 0.7854F, -1.5708F));
        trim_detail.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(104, 117).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(0.0F, -30.0F, 1.6F, 0.5314F, 0.609F, -0.7718F));
        trim_detail.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(104, 117).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(0.0F, -30.0F, 1.6F, 0.7603F, 0.2203F, -0.2258F));
        trim_detail.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(254, 77).addBox(-0.35F, -33.5F, 1.48F, 0.7F, 3.1F, 0.24F, NSWE), PartPose.offsetAndRotation(-30.0F, -28.8686F, 0.4686F, 0.0F, -0.7854F, 1.5708F));
        trim_detail.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(254, 77).addBox(-0.35F, -33.5F, 1.48F, 0.7F, 3.1F, 0.24F, NSWE), PartPose.offsetAndRotation(30.0F, -28.8686F, 0.4686F, 0.0F, 0.7854F, -1.5708F));
        trim_detail.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(254, 77).addBox(-0.35F, -33.5F, 1.48F, 0.7F, 3.1F, 0.24F, NSWE), PartPose.offsetAndRotation(0.0F, -50.0818F, -20.7446F, -0.7854F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(162, 115).addBox(-4.8F, -30.5F, -0.5F, 6.1F, 1.0F, 1.0F, NSDU), PartPose.offsetAndRotation(0.0F, -7.6554F, 21.6818F, 1.5708F, -0.7854F, -1.5708F));
        trim_detail.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(68, 121).addBox(0.4F, -30.15F, 0.0F, 2.0F, 0.25F, 0.3F, NSEDU)
            .texOffs(73, 121).addBox(-2.4F, -30.15F, 0.0F, 2.0F, 0.25F, 0.3F, NSWDU), PartPose.offsetAndRotation(0.0F, -7.6554F, 21.6818F, 0.7854F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(249, 119).addBox(-1.063F, -0.22F, -0.22F, 2.126F, 0.44F, 0.44F, NSEDU), PartPose.offsetAndRotation(6.6F, -18.4F, 1.1F, -1.5708F, -0.7188F, 1.5708F));
        trim_detail.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(249, 120).addBox(-1.063F, -0.22F, -0.22F, 2.126F, 0.44F, 0.44F, NSEDU), PartPose.offsetAndRotation(4.8F, -18.4F, 1.1F, -1.5708F, -0.7188F, 1.5708F));
        trim_detail.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(38, 121).addBox(-1.063F, -0.22F, -0.22F, 2.126F, 0.44F, 0.44F, NSEDU), PartPose.offsetAndRotation(-5.8F, -18.4F, 1.1F, -1.5708F, -0.7188F, 1.5708F));
        trim_detail.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(48, 109).addBox(0.9F, -5.3F, -18.8F, 1.4F, 1.8F, 0.4F, NWEDU)
            .texOffs(52, 109).addBox(-2.3F, -5.3F, -18.8F, 1.4F, 1.8F, 0.4F, NWEDU)
            .texOffs(56, 109).addBox(-8.7F, -7.3F, -22.4F, 1.4F, 1.8F, 0.4F, NWEU)
            .texOffs(60, 109).addBox(-8.7F, -9.0F, -22.4F, 1.4F, 1.8F, 0.4F, NE)
            .texOffs(64, 109).addBox(-8.7F, -10.7F, -22.4F, 1.4F, 1.8F, 0.4F, NED)
            .texOffs(102, 67).addBox(4.3F, -11.4F, -28.0F, 1.4F, 6.0F, 1.0F, CubeDeformation.NONE)
            .texOffs(107, 67).addBox(-5.7F, -11.4F, -28.0F, 1.4F, 6.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(235, 120).addBox(-3.2F, -0.25F, -0.25F, 6.4F, 0.5F, 0.5F, NSDU), PartPose.offsetAndRotation(1.6F, -21.5689F, 3.9546F, -1.5708F, -0.1396F, 1.5708F));
        trim_detail.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(50, 103).addBox(0.9F, -26.1F, 3.7F, 1.4F, 1.5F, 1.4F, CubeDeformation.NONE)
            .texOffs(56, 103).addBox(-2.3F, -26.1F, 3.7F, 1.4F, 1.5F, 1.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.4333F, 2.6036F, 0.1396F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(0, 121).addBox(-3.2F, -0.25F, -0.25F, 6.4F, 0.5F, 0.5F, NSDU), PartPose.offsetAndRotation(-1.6F, -21.5689F, 3.9546F, -1.5708F, -0.1396F, 1.5708F));
        trim_detail.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(14, 121).addBox(-1.7F, -0.25F, -0.25F, 3.4F, 0.5F, 0.5F, NSDU), PartPose.offsetAndRotation(-8.0F, -23.6835F, 6.1634F, -1.5708F, -0.1396F, 1.5708F));
        trim_detail.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(62, 103).addBox(-8.7F, -26.7F, 5.7F, 1.4F, 1.5F, 1.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.6766F, 3.1241F, 0.1396F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(22, 121).addBox(-1.7F, -0.25F, -0.25F, 3.4F, 0.5F, 0.5F, NSDU), PartPose.offsetAndRotation(-8.0F, -23.6835F, 7.8634F, -1.5708F, -0.1396F, 1.5708F));
        trim_detail.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(68, 103).addBox(-8.7F, -26.7F, 7.4F, 1.4F, 1.5F, 1.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.9132F, 3.1406F, 0.1396F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(30, 121).addBox(-1.7F, -0.25F, -0.25F, 3.4F, 0.5F, 0.5F, NSDU), PartPose.offsetAndRotation(-8.0F, -23.6835F, 9.5634F, -1.5708F, -0.1396F, 1.5708F));
        trim_detail.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(74, 103).addBox(-8.7F, -26.7F, 9.1F, 1.4F, 1.5F, 1.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 1.1498F, 3.1572F, 0.1396F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(177, 115).addBox(-3.0F, -32.7F, 10.5F, 6.0F, 0.7F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, -2.7568F, -4.6291F, -0.2094F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(0, 116).addBox(-1.9313F, -0.35F, -0.35F, 3.8626F, 0.7F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(10.4F, -25.6F, 9.7F, -1.5708F, 0.3709F, 1.5708F));
        trim_detail.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(244, 113).addBox(-2.6F, -0.35F, -0.35F, 5.2F, 0.7F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(10.4F, -27.4F, 13.0F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(10, 116).addBox(-1.9313F, -0.35F, -0.35F, 3.8626F, 0.7F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(10.4F, -25.6F, 16.3F, -1.5708F, 0.3709F, -1.5708F));
        trim_detail.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(206, 111).addBox(-4.5F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F, NSDU), PartPose.offsetAndRotation(9.8F, -42.7F, 15.6F, -1.5708F, -0.9273F, 1.5708F));
        trim_detail.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(20, 116).addBox(-1.9313F, -0.35F, -0.35F, 3.8626F, 0.7F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.4F, -25.6F, 9.7F, -1.5708F, 0.3709F, 1.5708F));
        trim_detail.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(192, 115).addBox(-2.6F, -0.35F, -0.35F, 5.2F, 0.7F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.4F, -27.4F, 13.0F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(30, 116).addBox(-1.9313F, -0.35F, -0.35F, 3.8626F, 0.7F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(-10.4F, -25.6F, 16.3F, -1.5708F, 0.3709F, -1.5708F));
        trim_detail.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(226, 111).addBox(-4.5F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F, NSDU), PartPose.offsetAndRotation(-9.8F, -42.7F, 15.6F, -1.5708F, -0.9273F, 1.5708F));
        trim_detail.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(30, 91).addBox(-6.8826F, -0.7F, -0.7F, 13.7652F, 1.4F, 1.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(6.7F, -7.8F, 21.8F, -2.2956F, 1.4157F, -2.2896F));
        trim_detail.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(164, 111).addBox(-4.7917F, -0.4F, -0.4F, 9.5833F, 0.8F, 0.8F, NSDU), PartPose.offsetAndRotation(6.0F, -12.2F, 21.2F, -1.5708F, -0.3851F, 1.4353F));
        trim_detail.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(25, 106).addBox(-0.4556F, -1.1F, -0.7F, 0.9113F, 1.1F, 1.4F, D), PartPose.offsetAndRotation(7.4F, -7.0F, 28.8F, -1.5708F, -1.1781F, 1.5708F));
        trim_detail.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(30, 106).addBox(-0.4556F, -1.1F, -0.7F, 0.9113F, 1.1F, 1.4F, D), PartPose.offsetAndRotation(7.4F, -7.0F, 28.8F, -1.5708F, -0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(35, 106).addBox(-0.4556F, -1.1F, -0.7F, 0.9113F, 1.1F, 1.4F, D), PartPose.offsetAndRotation(7.4F, -7.0F, 28.8F, -1.5708F, 0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(40, 106).addBox(-0.4556F, -1.1F, -0.7F, 0.9113F, 1.1F, 1.4F, D), PartPose.offsetAndRotation(7.4F, -7.0F, 28.8F, -1.5708F, 1.1781F, 1.5708F));
        trim_detail.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(45, 106).addBox(-0.4556F, -1.1F, -0.7F, 0.9113F, 1.1F, 1.4F, D), PartPose.offsetAndRotation(7.4F, -7.0F, 28.8F, 1.5708F, 1.1781F, -1.5708F));
        trim_detail.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(50, 106).addBox(-0.4556F, -1.1F, -0.7F, 0.9113F, 1.1F, 1.4F, D), PartPose.offsetAndRotation(7.4F, -7.0F, 28.8F, 1.5708F, 0.3927F, -1.5708F));
        trim_detail.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(55, 106).addBox(-0.4556F, -1.1F, -0.7F, 0.9113F, 1.1F, 1.4F, D), PartPose.offsetAndRotation(7.4F, -7.0F, 28.8F, 1.5708F, -0.3927F, -1.5708F));
        trim_detail.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(60, 106).addBox(-0.4556F, -1.1F, -0.7F, 0.9113F, 1.1F, 1.4F, D), PartPose.offsetAndRotation(7.4F, -7.0F, 28.8F, 1.5708F, -1.1781F, -1.5708F));
        trim_detail.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(214, 99).addBox(-2.7749F, -0.6F, -0.6F, 5.5498F, 1.2F, 1.2F, NU), PartPose.offsetAndRotation(5.0F, -16.1F, 16.7F, 0.8827F, -1.3379F, -0.8961F));
        trim_detail.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(75, 106).addBox(-0.2899F, -0.7F, -0.7F, 0.5799F, 0.7F, 1.4F, D), PartPose.offsetAndRotation(2.4F, -14.6F, 19.5F, 0.0F, 0.0F, 0.3927F));
        trim_detail.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(80, 106).addBox(-0.2899F, -0.7F, -0.7F, 0.5799F, 0.7F, 1.4F, D), PartPose.offsetAndRotation(2.4F, -14.6F, 19.5F, 0.0F, 0.0F, 1.1781F));
        trim_detail.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(85, 106).addBox(-0.2899F, -0.7F, -0.7F, 0.5799F, 0.7F, 1.4F, D), PartPose.offsetAndRotation(2.4F, -14.6F, 19.5F, 0.0F, 0.0F, 1.9635F));
        trim_detail.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(90, 106).addBox(-0.2899F, -0.7F, -0.7F, 0.5799F, 0.7F, 1.4F, D), PartPose.offsetAndRotation(2.4F, -14.6F, 19.5F, 0.0F, 0.0F, 2.7489F));
        trim_detail.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(95, 106).addBox(-0.2899F, -0.7F, -0.7F, 0.5799F, 0.7F, 1.4F, D), PartPose.offsetAndRotation(2.4F, -14.6F, 19.5F, 0.0F, 0.0F, -2.7489F));
        trim_detail.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(100, 106).addBox(-0.2899F, -0.7F, -0.7F, 0.5799F, 0.7F, 1.4F, D), PartPose.offsetAndRotation(2.4F, -14.6F, 19.5F, 0.0F, 0.0F, -1.9635F));
        trim_detail.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(105, 106).addBox(-0.2899F, -0.7F, -0.7F, 0.5799F, 0.7F, 1.4F, D), PartPose.offsetAndRotation(2.4F, -14.6F, 19.5F, 0.0F, 0.0F, -1.1781F));
        trim_detail.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(110, 106).addBox(-0.2899F, -0.7F, -0.7F, 0.5799F, 0.7F, 1.4F, D), PartPose.offsetAndRotation(2.4F, -14.6F, 19.5F, 0.0F, 0.0F, -0.3927F));
        trim_detail.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(61, 91).addBox(-6.8826F, -0.7F, -0.7F, 13.7652F, 1.4F, 1.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(-6.7F, -7.8F, 21.8F, -0.846F, 1.4157F, -0.852F));
        trim_detail.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(185, 111).addBox(-4.7917F, -0.4F, -0.4F, 9.5833F, 0.8F, 0.8F, NSDU), PartPose.offsetAndRotation(-6.0F, -12.2F, 21.2F, -1.5708F, -0.3851F, 1.7063F));
        trim_detail.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(155, 106).addBox(-0.4556F, -1.1F, -0.7F, 0.9113F, 1.1F, 1.4F, D), PartPose.offsetAndRotation(-7.4F, -7.0F, 28.8F, -1.5708F, -1.1781F, 1.5708F));
        trim_detail.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(160, 106).addBox(-0.4556F, -1.1F, -0.7F, 0.9113F, 1.1F, 1.4F, D), PartPose.offsetAndRotation(-7.4F, -7.0F, 28.8F, -1.5708F, -0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(165, 106).addBox(-0.4556F, -1.1F, -0.7F, 0.9113F, 1.1F, 1.4F, D), PartPose.offsetAndRotation(-7.4F, -7.0F, 28.8F, -1.5708F, 0.3927F, 1.5708F));
        trim_detail.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(170, 106).addBox(-0.4556F, -1.1F, -0.7F, 0.9113F, 1.1F, 1.4F, D), PartPose.offsetAndRotation(-7.4F, -7.0F, 28.8F, -1.5708F, 1.1781F, 1.5708F));
        trim_detail.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(175, 106).addBox(-0.4556F, -1.1F, -0.7F, 0.9113F, 1.1F, 1.4F, D), PartPose.offsetAndRotation(-7.4F, -7.0F, 28.8F, 1.5708F, 1.1781F, -1.5708F));
        trim_detail.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(180, 106).addBox(-0.4556F, -1.1F, -0.7F, 0.9113F, 1.1F, 1.4F, D), PartPose.offsetAndRotation(-7.4F, -7.0F, 28.8F, 1.5708F, 0.3927F, -1.5708F));
        trim_detail.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(0, 107).addBox(-0.4556F, -1.1F, -0.7F, 0.9113F, 1.1F, 1.4F, D), PartPose.offsetAndRotation(-7.4F, -7.0F, 28.8F, 1.5708F, -0.3927F, -1.5708F));
        trim_detail.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(5, 107).addBox(-0.4556F, -1.1F, -0.7F, 0.9113F, 1.1F, 1.4F, D), PartPose.offsetAndRotation(-7.4F, -7.0F, 28.8F, 1.5708F, -1.1781F, -1.5708F));
        trim_detail.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(228, 99).addBox(-2.7749F, -0.6F, -0.6F, 5.5498F, 1.2F, 1.2F, SEU), PartPose.offsetAndRotation(-5.0F, -16.1F, 16.7F, 2.2589F, -1.3379F, -2.2455F));
        trim_detail.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(195, 108).addBox(-0.2899F, -0.7F, -0.7F, 0.5799F, 0.7F, 1.4F, D), PartPose.offsetAndRotation(-2.4F, -14.6F, 19.5F, 0.0F, 0.0F, 0.3927F));
        trim_detail.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(200, 108).addBox(-0.2899F, -0.7F, -0.7F, 0.5799F, 0.7F, 1.4F, D), PartPose.offsetAndRotation(-2.4F, -14.6F, 19.5F, 0.0F, 0.0F, 1.1781F));
        trim_detail.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(205, 108).addBox(-0.2899F, -0.7F, -0.7F, 0.5799F, 0.7F, 1.4F, D), PartPose.offsetAndRotation(-2.4F, -14.6F, 19.5F, 0.0F, 0.0F, 1.9635F));
        trim_detail.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(210, 108).addBox(-0.2899F, -0.7F, -0.7F, 0.5799F, 0.7F, 1.4F, D), PartPose.offsetAndRotation(-2.4F, -14.6F, 19.5F, 0.0F, 0.0F, 2.7489F));
        trim_detail.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(215, 108).addBox(-0.2899F, -0.7F, -0.7F, 0.5799F, 0.7F, 1.4F, D), PartPose.offsetAndRotation(-2.4F, -14.6F, 19.5F, 0.0F, 0.0F, -2.7489F));
        trim_detail.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(220, 108).addBox(-0.2899F, -0.7F, -0.7F, 0.5799F, 0.7F, 1.4F, D), PartPose.offsetAndRotation(-2.4F, -14.6F, 19.5F, 0.0F, 0.0F, -1.9635F));
        trim_detail.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(225, 108).addBox(-0.2899F, -0.7F, -0.7F, 0.5799F, 0.7F, 1.4F, D), PartPose.offsetAndRotation(-2.4F, -14.6F, 19.5F, 0.0F, 0.0F, -1.1781F));
        trim_detail.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(230, 108).addBox(-0.2899F, -0.7F, -0.7F, 0.5799F, 0.7F, 1.4F, D), PartPose.offsetAndRotation(-2.4F, -14.6F, 19.5F, 0.0F, 0.0F, -0.3927F));
        trim_detail.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(235, 108).addBox(-0.2899F, -0.7F, -0.7F, 0.5799F, 0.7F, 1.4F, D), PartPose.offsetAndRotation(-4.3F, -14.6F, 19.5F, 0.0F, 0.0F, 0.3927F));
        trim_detail.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(240, 108).addBox(-0.2899F, -0.7F, -0.7F, 0.5799F, 0.7F, 1.4F, D), PartPose.offsetAndRotation(-4.3F, -14.6F, 19.5F, 0.0F, 0.0F, 1.1781F));
        trim_detail.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(245, 108).addBox(-0.2899F, -0.7F, -0.7F, 0.5799F, 0.7F, 1.4F, D), PartPose.offsetAndRotation(-4.3F, -14.6F, 19.5F, 0.0F, 0.0F, 1.9635F));
        trim_detail.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(250, 108).addBox(-0.2899F, -0.7F, -0.7F, 0.5799F, 0.7F, 1.4F, D), PartPose.offsetAndRotation(-4.3F, -14.6F, 19.5F, 0.0F, 0.0F, 2.7489F));
        trim_detail.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(10, 109).addBox(-0.2899F, -0.7F, -0.7F, 0.5799F, 0.7F, 1.4F, D), PartPose.offsetAndRotation(-4.3F, -14.6F, 19.5F, 0.0F, 0.0F, -2.7489F));
        trim_detail.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(15, 109).addBox(-0.2899F, -0.7F, -0.7F, 0.5799F, 0.7F, 1.4F, D), PartPose.offsetAndRotation(-4.3F, -14.6F, 19.5F, 0.0F, 0.0F, -1.9635F));
        trim_detail.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(20, 109).addBox(-0.2899F, -0.7F, -0.7F, 0.5799F, 0.7F, 1.4F, D), PartPose.offsetAndRotation(-4.3F, -14.6F, 19.5F, 0.0F, 0.0F, -1.1781F));
        trim_detail.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(25, 109).addBox(-0.2899F, -0.7F, -0.7F, 0.5799F, 0.7F, 1.4F, D), PartPose.offsetAndRotation(-4.3F, -14.6F, 19.5F, 0.0F, 0.0F, -0.3927F));
        trim_detail.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(189, 94).addBox(-4.5891F, -0.6F, -0.6F, 9.1782F, 1.2F, 1.2F, NSWDU), PartPose.offsetAndRotation(0.0F, -14.7F, 23.1F, -1.5708F, 1.3734F, -1.5708F));
        trim_detail.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(248, 115).addBox(-1.4F, -0.8F, -0.3314F, 2.8F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 20.2F, 0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(40, 116).addBox(-1.4F, -0.8F, -0.3314F, 2.8F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 20.2F, 1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(48, 117).addBox(-1.4F, -0.8F, -0.3314F, 2.8F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 20.2F, 1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(56, 117).addBox(-1.4F, -0.8F, -0.3314F, 2.8F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 20.2F, 2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(64, 117).addBox(-1.4F, -0.8F, -0.3314F, 2.8F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 20.2F, -2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(72, 117).addBox(-1.4F, -0.8F, -0.3314F, 2.8F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 20.2F, -1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(80, 117).addBox(-1.4F, -0.8F, -0.3314F, 2.8F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 20.2F, -1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(88, 117).addBox(-1.4F, -0.8F, -0.3314F, 2.8F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 20.2F, -0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(226, 115).addBox(-2.1F, -0.45F, -0.45F, 4.2F, 0.9F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -6.9F, 26.2F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(237, 115).addBox(-2.3195F, -0.3F, -0.3F, 4.639F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(0.0F, -42.3F, 19.9F, -1.5708F, -0.1297F, 1.5708F));
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create()
            .texOffs(183, 100).addBox(1.95F, -18.2F, -29.05F, 2.5F, 2.0F, 0.55F, NWEDU)
            .texOffs(0, 101).addBox(-4.45F, -18.2F, -29.05F, 2.5F, 2.0F, 0.55F, NWEDU)
            .texOffs(222, 86).addBox(12.8F, -19.2F, 24.2F, 3.2F, 1.6F, 1.4F, SWEDU)
            .texOffs(79, 100).addBox(7.15F, -44.8F, -5.45F, 2.9F, 2.0F, 0.7F, NWEDU)
            .texOffs(87, 100).addBox(7.15F, -44.8F, 21.55F, 2.9F, 2.0F, 0.7F, SWEDU)
            .texOffs(40, 87).addBox(-16.0F, -19.2F, 24.2F, 3.2F, 1.6F, 1.4F, SWEDU)
            .texOffs(103, 100).addBox(-10.05F, -44.8F, -5.45F, 2.9F, 2.0F, 0.7F, NWEDU)
            .texOffs(111, 100).addBox(-10.05F, -44.8F, 21.55F, 2.9F, 2.0F, 0.7F, SWEDU), PartPose.offset(0.0F, 24.0F, 0.0F));
        lights.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(217, 82).addBox(-4.2F, -27.6F, 0.0F, 8.4F, 3.4F, 0.45F, SWEDU), PartPose.offsetAndRotation(0.0F, -1.7894F, 8.1482F, 0.3491F, 0.0F, 0.0F));
        lights.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(80, 103).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -49.0F, 9.0F, 1.5708F, 0.0F, 0.0F));
        lights.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(86, 103).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -51.6F, 9.0F, -1.5708F, 0.0F, 0.0F));
        PartDefinition lights_detail = lights.addOrReplaceChild("detail", CubeListBuilder.create(), PartPose.ZERO);
        lights_detail.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(119, 100).addBox(-1.3F, -1.3F, -0.5385F, 2.6F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(0.0F, -50.3F, 9.0F, -1.1781F, 0.0F, 1.5708F));
        lights_detail.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(127, 100).addBox(-1.3F, -1.3F, -0.5385F, 2.6F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(0.0F, -50.3F, 9.0F, -0.3927F, 0.0F, 1.5708F));
        lights_detail.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(135, 100).addBox(-1.3F, -1.3F, -0.5385F, 2.6F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(0.0F, -50.3F, 9.0F, 0.3927F, 0.0F, 1.5708F));
        lights_detail.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(143, 100).addBox(-1.3F, -1.3F, -0.5385F, 2.6F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(0.0F, -50.3F, 9.0F, 1.1781F, 0.0F, 1.5708F));
        lights_detail.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(151, 100).addBox(-1.3F, -1.3F, -0.5385F, 2.6F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(0.0F, -50.3F, 9.0F, 1.9635F, 0.0F, 1.5708F));
        lights_detail.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(159, 100).addBox(-1.3F, -1.3F, -0.5385F, 2.6F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(0.0F, -50.3F, 9.0F, 2.7489F, 0.0F, 1.5708F));
        lights_detail.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(167, 100).addBox(-1.3F, -1.3F, -0.5385F, 2.6F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(0.0F, -50.3F, 9.0F, -2.7489F, 0.0F, 1.5708F));
        lights_detail.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(175, 100).addBox(-1.3F, -1.3F, -0.5385F, 2.6F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(0.0F, -50.3F, 9.0F, -1.9635F, 0.0F, 1.5708F));
    }

    private static void signalL(PartDefinition root) {
        root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(130, 83).addBox(12.67F, -17.43F, 24.07F, 3.46F, 1.86F, 1.66F, CubeDeformation.NONE)
            .texOffs(90, 87).addBox(14.27F, -23.93F, 3.47F, 2.66F, 1.66F, 1.46F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void signalR(PartDefinition root) {
        root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(141, 83).addBox(-16.13F, -17.43F, 24.07F, 3.46F, 1.86F, 1.66F, CubeDeformation.NONE)
            .texOffs(99, 87).addBox(-16.93F, -23.93F, 3.47F, 2.66F, 1.66F, 1.46F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void wheelFl(PartDefinition root) {
        PartDefinition wheel_fl = root.addOrReplaceChild("wheel_fl", CubeListBuilder.create()
            .texOffs(169, 117).addBox(0.285F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(169, 117).addBox(-1.805F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(68, 109).addBox(1.2F, -0.6F, -0.6F, 0.48F, 1.2F, 1.2F, NSEDU)
            .texOffs(78, 121).addBox(1.35F, -1.1153F, 0.36F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(78, 121).addBox(1.35F, -0.18F, 0.9F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(78, 121).addBox(1.35F, 0.7553F, 0.36F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(78, 121).addBox(1.35F, 0.7553F, -0.72F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(78, 121).addBox(1.35F, -0.18F, -1.26F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(78, 121).addBox(1.35F, -1.1153F, -0.72F, 0.26F, 0.36F, 0.36F, NSEDU), PartPose.offset(9.0F, 19.0F, -18.0F));
        wheel_fl.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(26, 79).addBox(-1.1412F, -1.6F, -5.0F, 2.2824F, 3.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3464F, 1.5708F));
        wheel_fl.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(26, 79).addBox(-1.1412F, -1.6F, -5.0F, 2.2824F, 3.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.8976F, 1.5708F));
        wheel_fl.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(26, 79).addBox(-1.1412F, -1.6F, -5.0F, 2.2824F, 3.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.4488F, 1.5708F));
        wheel_fl.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(26, 79).addBox(-1.1412F, -1.6F, -5.0F, 2.2824F, 3.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 1.5708F));
        wheel_fl.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(26, 79).addBox(-1.1412F, -1.6F, -5.0F, 2.2824F, 3.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.4488F, 1.5708F));
        wheel_fl.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(26, 79).addBox(-1.1412F, -1.6F, -5.0F, 2.2824F, 3.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.8976F, 1.5708F));
        wheel_fl.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(26, 79).addBox(-1.1412F, -1.6F, -5.0F, 2.2824F, 3.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3464F, 1.5708F));
        wheel_fl.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(26, 79).addBox(-1.1412F, -1.6F, -5.0F, 2.2824F, 3.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3464F, -1.5708F));
        wheel_fl.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(26, 79).addBox(-1.1412F, -1.6F, -5.0F, 2.2824F, 3.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.8976F, -1.5708F));
        wheel_fl.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(26, 79).addBox(-1.1412F, -1.6F, -5.0F, 2.2824F, 3.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4488F, -1.5708F));
        wheel_fl.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(26, 79).addBox(-1.1412F, -1.6F, -5.0F, 2.2824F, 3.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.5708F));
        wheel_fl.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(26, 79).addBox(-1.1412F, -1.6F, -5.0F, 2.2824F, 3.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4488F, -1.5708F));
        wheel_fl.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(26, 79).addBox(-1.1412F, -1.6F, -5.0F, 2.2824F, 3.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.8976F, -1.5708F));
        wheel_fl.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(26, 79).addBox(-1.1412F, -1.6F, -5.0F, 2.2824F, 3.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3464F, -1.5708F));
        wheel_fl.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(169, 117).addBox(0.285F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(169, 117).addBox(-1.805F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.4488F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(169, 117).addBox(0.285F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(169, 117).addBox(-1.805F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.8976F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(169, 117).addBox(0.285F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(169, 117).addBox(-1.805F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.3464F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(169, 117).addBox(0.285F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(169, 117).addBox(-1.805F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.7952F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(169, 117).addBox(0.285F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(169, 117).addBox(-1.805F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.244F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(169, 117).addBox(0.285F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(169, 117).addBox(-1.805F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.6928F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(169, 117).addBox(0.285F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(169, 117).addBox(-1.805F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(169, 117).addBox(0.285F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(169, 117).addBox(-1.805F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.6928F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(169, 117).addBox(0.285F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(169, 117).addBox(-1.805F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.244F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(169, 117).addBox(0.285F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(169, 117).addBox(-1.805F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.7952F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(169, 117).addBox(0.285F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(169, 117).addBox(-1.805F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.3464F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(169, 117).addBox(0.285F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(169, 117).addBox(-1.805F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.8976F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(169, 117).addBox(0.285F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(169, 117).addBox(-1.805F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.4488F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(0, 39).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(1.9F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(20, 39).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-1.9F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(30, 109).addBox(-0.8172F, -0.85F, -3.05F, 1.6345F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(1.17F, 0.0F, 0.0F, -3.1416F, -1.309F, 1.5708F));
        wheel_fl.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(30, 109).addBox(-0.8172F, -0.85F, -3.05F, 1.6345F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(1.17F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(30, 109).addBox(-0.8172F, -0.85F, -3.05F, 1.6345F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(1.17F, 0.0F, 0.0F, -3.1416F, -0.2618F, 1.5708F));
        wheel_fl.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(30, 109).addBox(-0.8172F, -0.85F, -3.05F, 1.6345F, 1.7F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.17F, 0.0F, 0.0F, -3.1416F, 0.2618F, 1.5708F));
        wheel_fl.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(30, 109).addBox(-0.8172F, -0.85F, -3.05F, 1.6345F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(1.17F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(30, 109).addBox(-0.8172F, -0.85F, -3.05F, 1.6345F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(1.17F, 0.0F, 0.0F, -3.1416F, 1.309F, 1.5708F));
        wheel_fl.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(30, 109).addBox(-0.8172F, -0.85F, -3.05F, 1.6345F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(1.17F, 0.0F, 0.0F, 0.0F, 1.309F, -1.5708F));
        wheel_fl.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(30, 109).addBox(-0.8172F, -0.85F, -3.05F, 1.6345F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(1.17F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(30, 109).addBox(-0.8172F, -0.85F, -3.05F, 1.6345F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(1.17F, 0.0F, 0.0F, 0.0F, 0.2618F, -1.5708F));
        wheel_fl.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(30, 109).addBox(-0.8172F, -0.85F, -3.05F, 1.6345F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(1.17F, 0.0F, 0.0F, 0.0F, -0.2618F, -1.5708F));
        wheel_fl.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(30, 109).addBox(-0.8172F, -0.85F, -3.05F, 1.6345F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(1.17F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(30, 109).addBox(-0.8172F, -0.85F, -3.05F, 1.6345F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(1.17F, 0.0F, 0.0F, 0.0F, -1.309F, -1.5708F));
        wheel_fl.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(211, 71).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 0.0F, N), PartPose.offsetAndRotation(1.4F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(3, 118).addBox(-0.38F, -0.42F, -0.42F, 0.4F, 0.84F, 0.84F, NSEDU), PartPose.offsetAndRotation(1.68F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelFr(PartDefinition root) {
        PartDefinition wheel_fr = root.addOrReplaceChild("wheel_fr", CubeListBuilder.create(), PartPose.offset(-9.0F, 19.0F, -18.0F));
        wheel_fr.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(26, 79).addBox(-1.1412F, -1.6F, -5.0F, 2.2824F, 3.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3464F, 1.5708F));
        wheel_fr.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(26, 79).addBox(-1.1412F, -1.6F, -5.0F, 2.2824F, 3.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.8976F, 1.5708F));
        wheel_fr.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(26, 79).addBox(-1.1412F, -1.6F, -5.0F, 2.2824F, 3.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4488F, 1.5708F));
        wheel_fr.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(26, 79).addBox(-1.1412F, -1.6F, -5.0F, 2.2824F, 3.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.5708F));
        wheel_fr.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(26, 79).addBox(-1.1412F, -1.6F, -5.0F, 2.2824F, 3.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4488F, 1.5708F));
        wheel_fr.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(26, 79).addBox(-1.1412F, -1.6F, -5.0F, 2.2824F, 3.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.8976F, 1.5708F));
        wheel_fr.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(26, 79).addBox(-1.1412F, -1.6F, -5.0F, 2.2824F, 3.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3464F, 1.5708F));
        wheel_fr.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(26, 79).addBox(-1.1412F, -1.6F, -5.0F, 2.2824F, 3.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.3464F, -1.5708F));
        wheel_fr.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(26, 79).addBox(-1.1412F, -1.6F, -5.0F, 2.2824F, 3.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.8976F, -1.5708F));
        wheel_fr.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(26, 79).addBox(-1.1412F, -1.6F, -5.0F, 2.2824F, 3.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.4488F, -1.5708F));
        wheel_fr.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(26, 79).addBox(-1.1412F, -1.6F, -5.0F, 2.2824F, 3.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.0F, -1.5708F));
        wheel_fr.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(26, 79).addBox(-1.1412F, -1.6F, -5.0F, 2.2824F, 3.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.4488F, -1.5708F));
        wheel_fr.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(26, 79).addBox(-1.1412F, -1.6F, -5.0F, 2.2824F, 3.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.8976F, -1.5708F));
        wheel_fr.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(26, 79).addBox(-1.1412F, -1.6F, -5.0F, 2.2824F, 3.2F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.3464F, -1.5708F));
        wheel_fr.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(169, 117).addBox(0.285F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(169, 117).addBox(-1.805F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(68, 109).addBox(1.2F, -0.6F, -0.6F, 0.48F, 1.2F, 1.2F, NSEDU)
            .texOffs(78, 121).addBox(1.35F, -1.1153F, 0.36F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(78, 121).addBox(1.35F, -0.18F, 0.9F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(78, 121).addBox(1.35F, 0.7553F, 0.36F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(78, 121).addBox(1.35F, 0.7553F, -0.72F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(78, 121).addBox(1.35F, -0.18F, -1.26F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(78, 121).addBox(1.35F, -1.1153F, -0.72F, 0.26F, 0.36F, 0.36F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(169, 117).addBox(0.285F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(169, 117).addBox(-1.805F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.6928F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(169, 117).addBox(0.285F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(169, 117).addBox(-1.805F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.244F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(169, 117).addBox(0.285F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(169, 117).addBox(-1.805F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.7952F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(169, 117).addBox(0.285F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(169, 117).addBox(-1.805F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.3464F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(169, 117).addBox(0.285F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(169, 117).addBox(-1.805F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.8976F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(169, 117).addBox(0.285F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(169, 117).addBox(-1.805F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.4488F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(169, 117).addBox(0.285F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(169, 117).addBox(-1.805F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(169, 117).addBox(0.285F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(169, 117).addBox(-1.805F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.4488F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(169, 117).addBox(0.285F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(169, 117).addBox(-1.805F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.8976F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(169, 117).addBox(0.285F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(169, 117).addBox(-1.805F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.3464F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r394", CubeListBuilder.create()
            .texOffs(169, 117).addBox(0.285F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(169, 117).addBox(-1.805F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.7952F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r395", CubeListBuilder.create()
            .texOffs(169, 117).addBox(0.285F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(169, 117).addBox(-1.805F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.244F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r396", CubeListBuilder.create()
            .texOffs(169, 117).addBox(0.285F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(169, 117).addBox(-1.805F, -5.35F, -0.55F, 1.52F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.6928F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r397", CubeListBuilder.create()
            .texOffs(0, 39).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-1.9F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r398", CubeListBuilder.create()
            .texOffs(20, 39).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(1.9F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r399", CubeListBuilder.create()
            .texOffs(30, 109).addBox(-0.8172F, -0.85F, -3.05F, 1.6345F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.17F, 0.0F, 0.0F, 0.0F, 1.309F, 1.5708F));
        wheel_fr.addOrReplaceChild("r400", CubeListBuilder.create()
            .texOffs(30, 109).addBox(-0.8172F, -0.85F, -3.05F, 1.6345F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.17F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r401", CubeListBuilder.create()
            .texOffs(30, 109).addBox(-0.8172F, -0.85F, -3.05F, 1.6345F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.17F, 0.0F, 0.0F, 0.0F, 0.2618F, 1.5708F));
        wheel_fr.addOrReplaceChild("r402", CubeListBuilder.create()
            .texOffs(30, 109).addBox(-0.8172F, -0.85F, -3.05F, 1.6345F, 1.7F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.17F, 0.0F, 0.0F, 0.0F, -0.2618F, 1.5708F));
        wheel_fr.addOrReplaceChild("r403", CubeListBuilder.create()
            .texOffs(30, 109).addBox(-0.8172F, -0.85F, -3.05F, 1.6345F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.17F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r404", CubeListBuilder.create()
            .texOffs(30, 109).addBox(-0.8172F, -0.85F, -3.05F, 1.6345F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.17F, 0.0F, 0.0F, 0.0F, -1.309F, 1.5708F));
        wheel_fr.addOrReplaceChild("r405", CubeListBuilder.create()
            .texOffs(30, 109).addBox(-0.8172F, -0.85F, -3.05F, 1.6345F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.17F, 0.0F, 0.0F, 3.1416F, -1.309F, -1.5708F));
        wheel_fr.addOrReplaceChild("r406", CubeListBuilder.create()
            .texOffs(30, 109).addBox(-0.8172F, -0.85F, -3.05F, 1.6345F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.17F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r407", CubeListBuilder.create()
            .texOffs(30, 109).addBox(-0.8172F, -0.85F, -3.05F, 1.6345F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.17F, 0.0F, 0.0F, 3.1416F, -0.2618F, -1.5708F));
        wheel_fr.addOrReplaceChild("r408", CubeListBuilder.create()
            .texOffs(30, 109).addBox(-0.8172F, -0.85F, -3.05F, 1.6345F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.17F, 0.0F, 0.0F, 3.1416F, 0.2618F, -1.5708F));
        wheel_fr.addOrReplaceChild("r409", CubeListBuilder.create()
            .texOffs(30, 109).addBox(-0.8172F, -0.85F, -3.05F, 1.6345F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.17F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r410", CubeListBuilder.create()
            .texOffs(30, 109).addBox(-0.8172F, -0.85F, -3.05F, 1.6345F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.17F, 0.0F, 0.0F, 3.1416F, 1.309F, -1.5708F));
        wheel_fr.addOrReplaceChild("r411", CubeListBuilder.create()
            .texOffs(211, 71).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 0.0F, N), PartPose.offsetAndRotation(-1.4F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r412", CubeListBuilder.create()
            .texOffs(3, 118).addBox(-0.38F, -0.42F, -0.42F, 0.4F, 0.84F, 0.84F, NSEDU), PartPose.offsetAndRotation(-1.68F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
    }

    private static void wheelRl(PartDefinition root) {
        PartDefinition wheel_rl = root.addOrReplaceChild("wheel_rl", CubeListBuilder.create()
            .texOffs(96, 117).addBox(0.48F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(96, 117).addBox(-3.04F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(6, 118).addBox(2.2817F, -2.5911F, 0.5133F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(6, 118).addBox(2.2817F, -1.3053F, 1.7991F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(6, 118).addBox(2.2817F, 0.5133F, 1.7991F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(6, 118).addBox(2.2817F, 1.7991F, 0.5133F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(6, 118).addBox(2.2817F, 1.7991F, -1.3053F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(6, 118).addBox(2.2817F, 0.5133F, -2.5911F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(6, 118).addBox(2.2817F, -1.3053F, -2.5911F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(6, 118).addBox(2.2817F, -2.5911F, -1.3053F, 0.452F, 0.792F, 0.792F, NSEDU), PartPose.offset(13.2F, 13.0F, 13.0F));
        wheel_rl.addOrReplaceChild("r413", CubeListBuilder.create()
            .texOffs(165, 64).addBox(-1.7422F, -2.9F, -11.0F, 3.4845F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r414", CubeListBuilder.create()
            .texOffs(165, 64).addBox(-1.7422F, -2.9F, -11.0F, 3.4845F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r415", CubeListBuilder.create()
            .texOffs(165, 64).addBox(-1.7422F, -2.9F, -11.0F, 3.4845F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r416", CubeListBuilder.create()
            .texOffs(165, 64).addBox(-1.7422F, -2.9F, -11.0F, 3.4845F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r417", CubeListBuilder.create()
            .texOffs(165, 64).addBox(-1.7422F, -2.9F, -11.0F, 3.4845F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r418", CubeListBuilder.create()
            .texOffs(165, 64).addBox(-1.7422F, -2.9F, -11.0F, 3.4845F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r419", CubeListBuilder.create()
            .texOffs(165, 64).addBox(-1.7422F, -2.9F, -11.0F, 3.4845F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r420", CubeListBuilder.create()
            .texOffs(165, 64).addBox(-1.7422F, -2.9F, -11.0F, 3.4845F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r421", CubeListBuilder.create()
            .texOffs(165, 64).addBox(-1.7422F, -2.9F, -11.0F, 3.4845F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r422", CubeListBuilder.create()
            .texOffs(165, 64).addBox(-1.7422F, -2.9F, -11.0F, 3.4845F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r423", CubeListBuilder.create()
            .texOffs(165, 64).addBox(-1.7422F, -2.9F, -11.0F, 3.4845F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r424", CubeListBuilder.create()
            .texOffs(165, 64).addBox(-1.7422F, -2.9F, -11.0F, 3.4845F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r425", CubeListBuilder.create()
            .texOffs(165, 64).addBox(-1.7422F, -2.9F, -11.0F, 3.4845F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r426", CubeListBuilder.create()
            .texOffs(165, 64).addBox(-1.7422F, -2.9F, -11.0F, 3.4845F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r427", CubeListBuilder.create()
            .texOffs(165, 64).addBox(-1.7422F, -2.9F, -11.0F, 3.4845F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r428", CubeListBuilder.create()
            .texOffs(165, 64).addBox(-1.7422F, -2.9F, -11.0F, 3.4845F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r429", CubeListBuilder.create()
            .texOffs(165, 64).addBox(-1.7422F, -2.9F, -11.0F, 3.4845F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r430", CubeListBuilder.create()
            .texOffs(165, 64).addBox(-1.7422F, -2.9F, -11.0F, 3.4845F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r431", CubeListBuilder.create()
            .texOffs(165, 64).addBox(-1.7422F, -2.9F, -11.0F, 3.4845F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r432", CubeListBuilder.create()
            .texOffs(165, 64).addBox(-1.7422F, -2.9F, -11.0F, 3.4845F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r433", CubeListBuilder.create()
            .texOffs(96, 117).addBox(0.48F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(96, 117).addBox(-3.04F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3142F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r434", CubeListBuilder.create()
            .texOffs(96, 117).addBox(0.48F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(96, 117).addBox(-3.04F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6283F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r435", CubeListBuilder.create()
            .texOffs(96, 117).addBox(0.48F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(96, 117).addBox(-3.04F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.9425F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r436", CubeListBuilder.create()
            .texOffs(96, 117).addBox(0.48F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(96, 117).addBox(-3.04F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.2566F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r437", CubeListBuilder.create()
            .texOffs(96, 117).addBox(0.48F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(96, 117).addBox(-3.04F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r438", CubeListBuilder.create()
            .texOffs(96, 117).addBox(0.48F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(96, 117).addBox(-3.04F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.885F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r439", CubeListBuilder.create()
            .texOffs(96, 117).addBox(0.48F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(96, 117).addBox(-3.04F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.1991F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r440", CubeListBuilder.create()
            .texOffs(96, 117).addBox(0.48F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(96, 117).addBox(-3.04F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.5133F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r441", CubeListBuilder.create()
            .texOffs(96, 117).addBox(0.48F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(96, 117).addBox(-3.04F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.8274F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r442", CubeListBuilder.create()
            .texOffs(96, 117).addBox(0.48F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(96, 117).addBox(-3.04F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r443", CubeListBuilder.create()
            .texOffs(96, 117).addBox(0.48F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(96, 117).addBox(-3.04F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.8274F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r444", CubeListBuilder.create()
            .texOffs(96, 117).addBox(0.48F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(96, 117).addBox(-3.04F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.5133F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r445", CubeListBuilder.create()
            .texOffs(96, 117).addBox(0.48F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(96, 117).addBox(-3.04F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.1991F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r446", CubeListBuilder.create()
            .texOffs(96, 117).addBox(0.48F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(96, 117).addBox(-3.04F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.885F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r447", CubeListBuilder.create()
            .texOffs(96, 117).addBox(0.48F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(96, 117).addBox(-3.04F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r448", CubeListBuilder.create()
            .texOffs(96, 117).addBox(0.48F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(96, 117).addBox(-3.04F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.2566F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r449", CubeListBuilder.create()
            .texOffs(96, 117).addBox(0.48F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(96, 117).addBox(-3.04F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.9425F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r450", CubeListBuilder.create()
            .texOffs(96, 117).addBox(0.48F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(96, 117).addBox(-3.04F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.6283F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r451", CubeListBuilder.create()
            .texOffs(96, 117).addBox(0.48F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(96, 117).addBox(-3.04F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3142F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r452", CubeListBuilder.create()
            .texOffs(153, 0).addBox(-11.0F, -11.0F, 0.0F, 22.0F, 22.0F, 0.0F, N), PartPose.offsetAndRotation(3.2F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r453", CubeListBuilder.create()
            .texOffs(197, 0).addBox(-11.0F, -11.0F, 0.0F, 22.0F, 22.0F, 0.0F, N), PartPose.offsetAndRotation(-3.2F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r454", CubeListBuilder.create()
            .texOffs(246, 102).addBox(-1.3228F, -1.0341F, -6.65F, 2.6455F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(2.2859F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r455", CubeListBuilder.create()
            .texOffs(246, 102).addBox(-1.3228F, -1.0341F, -6.65F, 2.6455F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(2.2859F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r456", CubeListBuilder.create()
            .texOffs(246, 102).addBox(-1.3228F, -1.0341F, -6.65F, 2.6455F, 2.0683F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.2859F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r457", CubeListBuilder.create()
            .texOffs(246, 102).addBox(-1.3228F, -1.0341F, -6.65F, 2.6455F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(2.2859F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r458", CubeListBuilder.create()
            .texOffs(246, 102).addBox(-1.3228F, -1.0341F, -6.65F, 2.6455F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(2.2859F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r459", CubeListBuilder.create()
            .texOffs(246, 102).addBox(-1.3228F, -1.0341F, -6.65F, 2.6455F, 2.0683F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.2859F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r460", CubeListBuilder.create()
            .texOffs(246, 102).addBox(-1.3228F, -1.0341F, -6.65F, 2.6455F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(2.2859F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r461", CubeListBuilder.create()
            .texOffs(246, 102).addBox(-1.3228F, -1.0341F, -6.65F, 2.6455F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(2.2859F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r462", CubeListBuilder.create()
            .texOffs(246, 102).addBox(-1.3228F, -1.0341F, -6.65F, 2.6455F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(2.2859F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r463", CubeListBuilder.create()
            .texOffs(246, 102).addBox(-1.3228F, -1.0341F, -6.65F, 2.6455F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(2.2859F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r464", CubeListBuilder.create()
            .texOffs(246, 102).addBox(-1.3228F, -1.0341F, -6.65F, 2.6455F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(2.2859F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r465", CubeListBuilder.create()
            .texOffs(246, 102).addBox(-1.3228F, -1.0341F, -6.65F, 2.6455F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(2.2859F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r466", CubeListBuilder.create()
            .texOffs(246, 102).addBox(-1.3228F, -1.0341F, -6.65F, 2.6455F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(2.2859F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r467", CubeListBuilder.create()
            .texOffs(246, 102).addBox(-1.3228F, -1.0341F, -6.65F, 2.6455F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(2.2859F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r468", CubeListBuilder.create()
            .texOffs(246, 102).addBox(-1.3228F, -1.0341F, -6.65F, 2.6455F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(2.2859F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r469", CubeListBuilder.create()
            .texOffs(246, 102).addBox(-1.3228F, -1.0341F, -6.65F, 2.6455F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(2.2859F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r470", CubeListBuilder.create()
            .texOffs(91, 23).addBox(-6.75F, -6.75F, 0.0F, 13.5F, 13.5F, 0.0F, N), PartPose.offsetAndRotation(2.3317F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r471", CubeListBuilder.create()
            .texOffs(140, 87).addBox(11.68F, -12.32F, -15.8117F, 2.64F, 2.64F, 0.48F, NWEDU), PartPose.offsetAndRotation(-13.2F, 11.0F, -13.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r472", CubeListBuilder.create()
            .texOffs(35, 109).addBox(-0.924F, -0.924F, -0.02F, 1.848F, 1.848F, 0.4F, NWDU), PartPose.offsetAndRotation(2.6117F, 0.0F, 0.0F, -1.5708F, -0.7854F, 1.5708F));
    }

    private static void wheelRr(PartDefinition root) {
        PartDefinition wheel_rr = root.addOrReplaceChild("wheel_rr", CubeListBuilder.create(), PartPose.offset(-13.2F, 13.0F, 13.0F));
        wheel_rr.addOrReplaceChild("r473", CubeListBuilder.create()
            .texOffs(165, 64).addBox(-1.7422F, -2.9F, -11.0F, 3.4845F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r474", CubeListBuilder.create()
            .texOffs(165, 64).addBox(-1.7422F, -2.9F, -11.0F, 3.4845F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r475", CubeListBuilder.create()
            .texOffs(165, 64).addBox(-1.7422F, -2.9F, -11.0F, 3.4845F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r476", CubeListBuilder.create()
            .texOffs(165, 64).addBox(-1.7422F, -2.9F, -11.0F, 3.4845F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r477", CubeListBuilder.create()
            .texOffs(165, 64).addBox(-1.7422F, -2.9F, -11.0F, 3.4845F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r478", CubeListBuilder.create()
            .texOffs(165, 64).addBox(-1.7422F, -2.9F, -11.0F, 3.4845F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r479", CubeListBuilder.create()
            .texOffs(165, 64).addBox(-1.7422F, -2.9F, -11.0F, 3.4845F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r480", CubeListBuilder.create()
            .texOffs(165, 64).addBox(-1.7422F, -2.9F, -11.0F, 3.4845F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r481", CubeListBuilder.create()
            .texOffs(165, 64).addBox(-1.7422F, -2.9F, -11.0F, 3.4845F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r482", CubeListBuilder.create()
            .texOffs(165, 64).addBox(-1.7422F, -2.9F, -11.0F, 3.4845F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r483", CubeListBuilder.create()
            .texOffs(165, 64).addBox(-1.7422F, -2.9F, -11.0F, 3.4845F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r484", CubeListBuilder.create()
            .texOffs(165, 64).addBox(-1.7422F, -2.9F, -11.0F, 3.4845F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r485", CubeListBuilder.create()
            .texOffs(165, 64).addBox(-1.7422F, -2.9F, -11.0F, 3.4845F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r486", CubeListBuilder.create()
            .texOffs(165, 64).addBox(-1.7422F, -2.9F, -11.0F, 3.4845F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r487", CubeListBuilder.create()
            .texOffs(165, 64).addBox(-1.7422F, -2.9F, -11.0F, 3.4845F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r488", CubeListBuilder.create()
            .texOffs(165, 64).addBox(-1.7422F, -2.9F, -11.0F, 3.4845F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r489", CubeListBuilder.create()
            .texOffs(165, 64).addBox(-1.7422F, -2.9F, -11.0F, 3.4845F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r490", CubeListBuilder.create()
            .texOffs(165, 64).addBox(-1.7422F, -2.9F, -11.0F, 3.4845F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r491", CubeListBuilder.create()
            .texOffs(165, 64).addBox(-1.7422F, -2.9F, -11.0F, 3.4845F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r492", CubeListBuilder.create()
            .texOffs(165, 64).addBox(-1.7422F, -2.9F, -11.0F, 3.4845F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r493", CubeListBuilder.create()
            .texOffs(96, 117).addBox(0.48F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(96, 117).addBox(-3.04F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(6, 118).addBox(2.2817F, -2.5911F, 0.5133F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(6, 118).addBox(2.2817F, -1.3053F, 1.7991F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(6, 118).addBox(2.2817F, 0.5133F, 1.7991F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(6, 118).addBox(2.2817F, 1.7991F, 0.5133F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(6, 118).addBox(2.2817F, 1.7991F, -1.3053F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(6, 118).addBox(2.2817F, 0.5133F, -2.5911F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(6, 118).addBox(2.2817F, -1.3053F, -2.5911F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(6, 118).addBox(2.2817F, -2.5911F, -1.3053F, 0.452F, 0.792F, 0.792F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r494", CubeListBuilder.create()
            .texOffs(96, 117).addBox(0.48F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(96, 117).addBox(-3.04F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.8274F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r495", CubeListBuilder.create()
            .texOffs(96, 117).addBox(0.48F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(96, 117).addBox(-3.04F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.5133F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r496", CubeListBuilder.create()
            .texOffs(96, 117).addBox(0.48F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(96, 117).addBox(-3.04F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.1991F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r497", CubeListBuilder.create()
            .texOffs(96, 117).addBox(0.48F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(96, 117).addBox(-3.04F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.885F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r498", CubeListBuilder.create()
            .texOffs(96, 117).addBox(0.48F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(96, 117).addBox(-3.04F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r499", CubeListBuilder.create()
            .texOffs(96, 117).addBox(0.48F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(96, 117).addBox(-3.04F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.2566F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r500", CubeListBuilder.create()
            .texOffs(96, 117).addBox(0.48F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(96, 117).addBox(-3.04F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.9425F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r501", CubeListBuilder.create()
            .texOffs(96, 117).addBox(0.48F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(96, 117).addBox(-3.04F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.6283F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r502", CubeListBuilder.create()
            .texOffs(96, 117).addBox(0.48F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(96, 117).addBox(-3.04F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3142F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r503", CubeListBuilder.create()
            .texOffs(96, 117).addBox(0.48F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(96, 117).addBox(-3.04F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r504", CubeListBuilder.create()
            .texOffs(96, 117).addBox(0.48F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(96, 117).addBox(-3.04F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3142F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r505", CubeListBuilder.create()
            .texOffs(96, 117).addBox(0.48F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(96, 117).addBox(-3.04F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6283F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r506", CubeListBuilder.create()
            .texOffs(96, 117).addBox(0.48F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(96, 117).addBox(-3.04F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.9425F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r507", CubeListBuilder.create()
            .texOffs(96, 117).addBox(0.48F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(96, 117).addBox(-3.04F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.2566F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r508", CubeListBuilder.create()
            .texOffs(96, 117).addBox(0.48F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(96, 117).addBox(-3.04F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r509", CubeListBuilder.create()
            .texOffs(96, 117).addBox(0.48F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(96, 117).addBox(-3.04F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.885F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r510", CubeListBuilder.create()
            .texOffs(96, 117).addBox(0.48F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(96, 117).addBox(-3.04F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.1991F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r511", CubeListBuilder.create()
            .texOffs(96, 117).addBox(0.48F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(96, 117).addBox(-3.04F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.5133F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r512", CubeListBuilder.create()
            .texOffs(96, 117).addBox(0.48F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(96, 117).addBox(-3.04F, -11.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.8274F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r513", CubeListBuilder.create()
            .texOffs(153, 0).addBox(-11.0F, -11.0F, 0.0F, 22.0F, 22.0F, 0.0F, N), PartPose.offsetAndRotation(-3.2F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r514", CubeListBuilder.create()
            .texOffs(197, 0).addBox(-11.0F, -11.0F, 0.0F, 22.0F, 22.0F, 0.0F, N), PartPose.offsetAndRotation(3.2F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r515", CubeListBuilder.create()
            .texOffs(246, 102).addBox(-1.3227F, -1.0341F, -6.65F, 2.6455F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.2859F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r516", CubeListBuilder.create()
            .texOffs(246, 102).addBox(-1.3227F, -1.0341F, -6.65F, 2.6455F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.2859F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r517", CubeListBuilder.create()
            .texOffs(246, 102).addBox(-1.3227F, -1.0341F, -6.65F, 2.6455F, 2.0683F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.2859F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r518", CubeListBuilder.create()
            .texOffs(246, 102).addBox(-1.3227F, -1.0341F, -6.65F, 2.6455F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.2859F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r519", CubeListBuilder.create()
            .texOffs(246, 102).addBox(-1.3227F, -1.0341F, -6.65F, 2.6455F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.2859F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r520", CubeListBuilder.create()
            .texOffs(246, 102).addBox(-1.3227F, -1.0341F, -6.65F, 2.6455F, 2.0683F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.2859F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r521", CubeListBuilder.create()
            .texOffs(246, 102).addBox(-1.3227F, -1.0341F, -6.65F, 2.6455F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.2859F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r522", CubeListBuilder.create()
            .texOffs(246, 102).addBox(-1.3227F, -1.0341F, -6.65F, 2.6455F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.2859F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r523", CubeListBuilder.create()
            .texOffs(246, 102).addBox(-1.3227F, -1.0341F, -6.65F, 2.6455F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.2859F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r524", CubeListBuilder.create()
            .texOffs(246, 102).addBox(-1.3227F, -1.0341F, -6.65F, 2.6455F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.2859F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r525", CubeListBuilder.create()
            .texOffs(246, 102).addBox(-1.3227F, -1.0341F, -6.65F, 2.6455F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.2859F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r526", CubeListBuilder.create()
            .texOffs(246, 102).addBox(-1.3227F, -1.0341F, -6.65F, 2.6455F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.2859F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r527", CubeListBuilder.create()
            .texOffs(246, 102).addBox(-1.3227F, -1.0341F, -6.65F, 2.6455F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.2859F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r528", CubeListBuilder.create()
            .texOffs(246, 102).addBox(-1.3227F, -1.0341F, -6.65F, 2.6455F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.2859F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r529", CubeListBuilder.create()
            .texOffs(246, 102).addBox(-1.3227F, -1.0341F, -6.65F, 2.6455F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.2859F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r530", CubeListBuilder.create()
            .texOffs(246, 102).addBox(-1.3227F, -1.0341F, -6.65F, 2.6455F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.2859F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r531", CubeListBuilder.create()
            .texOffs(91, 23).addBox(-6.75F, -6.75F, 0.0F, 13.5F, 13.5F, 0.0F, N), PartPose.offsetAndRotation(-2.3317F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r532", CubeListBuilder.create()
            .texOffs(140, 87).addBox(-1.32F, -1.32F, -2.6117F, 2.64F, 2.64F, 0.48F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r533", CubeListBuilder.create()
            .texOffs(35, 109).addBox(-0.924F, -0.924F, -0.02F, 1.848F, 1.848F, 0.4F, NWDU), PartPose.offsetAndRotation(-2.6117F, 0.0F, 0.0F, 1.5708F, 0.7854F, 1.5708F));
    }
}
