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
 * Road Paver: the same model as {@code blockbench/road_paver.bbmodel}. Both are written, with the texture
 * {@code textures/entity/car/road_paver.png}, by {@code tools/models/build.py road_paver}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link CarModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class RoadPaverModel {
    private static final Set<Direction> D = EnumSet.of(Direction.DOWN);
    private static final Set<Direction> N = EnumSet.of(Direction.NORTH);
    private static final Set<Direction> NDU = EnumSet.of(Direction.NORTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NE = EnumSet.of(Direction.NORTH, Direction.EAST);
    private static final Set<Direction> NEDU = EnumSet.of(Direction.NORTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NEU = EnumSet.of(Direction.NORTH, Direction.EAST, Direction.UP);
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
    private static final Set<Direction> NW = EnumSet.of(Direction.NORTH, Direction.WEST);
    private static final Set<Direction> NWDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWED = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NWEDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWEU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> NWU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.UP);
    private static final Set<Direction> SD = EnumSet.of(Direction.SOUTH, Direction.DOWN);
    private static final Set<Direction> SDU = EnumSet.of(Direction.SOUTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SE = EnumSet.of(Direction.SOUTH, Direction.EAST);
    private static final Set<Direction> SEDU = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SEU = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.UP);
    private static final Set<Direction> SU = EnumSet.of(Direction.SOUTH, Direction.UP);
    private static final Set<Direction> SW = EnumSet.of(Direction.SOUTH, Direction.WEST);
    private static final Set<Direction> SWDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWED = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> SWEDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.UP);

    private RoadPaverModel() {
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
        beaconA(root);
        beaconB(root);
        wheelFl(root);
        wheelFr(root);
        wheelRl(root);
        wheelRr(root);
        screed(root);
        return LayerDefinition.create(mesh, 512, 256);
    }

    private static void body(PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(474, 83).addBox(0.0F, -15.6F, -39.6F, 17.0F, 5.0F, 1.0F, NSEU)
            .texOffs(107, 85).addBox(-17.0F, -15.6F, -39.6F, 17.0F, 5.0F, 1.0F, NSWU)
            .texOffs(218, 19).addBox(0.0F, -24.4F, -17.6F, 17.0F, 13.4F, 1.4F, NSEDU)
            .texOffs(255, 19).addBox(-17.0F, -24.4F, -17.6F, 17.0F, 13.4F, 1.4F, NSWDU)
            .texOffs(292, 19).addBox(-14.0F, -24.6F, -16.4F, 28.0F, 13.2F, 0.0F, N)
            .texOffs(217, 99).addBox(-14.0F, -27.2F, -16.4F, 28.0F, 2.6F, 0.0F, N)
            .texOffs(438, 0).addBox(0.0F, -18.0F, 2.6F, 14.0F, 8.0F, 9.9F, NEU)
            .texOffs(146, 0).addBox(0.0F, -18.0F, 12.5F, 14.0F, 8.0F, 10.1F, SEU)
            .texOffs(342, 0).addBox(0.0F, -26.2F, 2.6F, 14.0F, 8.2F, 9.9F, NE)
            .texOffs(195, 0).addBox(0.0F, -26.2F, 12.5F, 14.0F, 8.2F, 10.1F, SE)
            .texOffs(438, 18).addBox(-14.0F, -18.0F, 2.6F, 14.0F, 8.0F, 9.9F, NWU)
            .texOffs(244, 0).addBox(-14.0F, -18.0F, 12.5F, 14.0F, 8.0F, 10.1F, SWU)
            .texOffs(390, 0).addBox(-14.0F, -26.2F, 2.6F, 14.0F, 8.2F, 9.9F, NW)
            .texOffs(293, 0).addBox(-14.0F, -26.2F, 12.5F, 14.0F, 8.2F, 10.1F, SW), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(418, 36).addBox(-11.45F, -6.3348F, 0.0F, 22.6F, 12.6696F, 0.0F, N), PartPose.offsetAndRotation(18.3F, -17.2F, -28.15F, 0.2067F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(46, 37).addBox(-11.15F, -6.3348F, 0.0F, 22.6F, 12.6696F, 0.0F, N), PartPose.offsetAndRotation(-18.3F, -17.2F, -28.15F, 0.2067F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(364, 119).addBox(-4.75F, -0.7616F, 0.0F, 9.5F, 1.5232F, 0.0F, N), PartPose.offsetAndRotation(-13.7F, -10.7F, -11.65F, 0.4049F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(383, 119).addBox(-4.75F, -0.7616F, 0.0F, 9.5F, 1.5232F, 0.0F, N), PartPose.offsetAndRotation(13.7F, -10.7F, -11.65F, 0.4049F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(0, 56).addBox(-6.6F, -4.75F, 0.0F, 13.2F, 9.5F, 0.0F, N), PartPose.offsetAndRotation(-14.0F, -18.0F, -11.65F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(370, 59).addBox(-6.6F, -4.75F, 0.0F, 13.2F, 9.5F, 0.0F, N), PartPose.offsetAndRotation(14.0F, -18.0F, -11.65F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(25, 106).addBox(-4.75F, -1.4765F, 0.0F, 9.5F, 2.953F, 0.0F, N), PartPose.offsetAndRotation(-13.3F, -25.9F, -11.65F, -0.4939F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(44, 106).addBox(-4.75F, -1.4765F, 0.0F, 9.5F, 2.953F, 0.0F, N), PartPose.offsetAndRotation(13.3F, -25.9F, -11.65F, -0.4939F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(27, 61).addBox(-6.3097F, -4.75F, 0.0F, 12.6194F, 9.5F, 0.0F, N), PartPose.offsetAndRotation(-6.3F, -27.55F, -11.65F, -1.5708F, 0.0F, -0.0555F));
        body.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(397, 61).addBox(-6.3097F, -4.75F, 0.0F, 12.6194F, 9.5F, 0.0F, N), PartPose.offsetAndRotation(6.3F, -27.55F, -11.65F, -1.5708F, 0.0F, 0.0555F));
        body.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(402, 119).addBox(-4.75F, -0.7616F, 0.0F, 9.5F, 1.5232F, 0.0F, N), PartPose.offsetAndRotation(-13.7F, -10.7F, -2.15F, 0.4049F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(421, 119).addBox(-4.75F, -0.7616F, 0.0F, 9.5F, 1.5232F, 0.0F, N), PartPose.offsetAndRotation(13.7F, -10.7F, -2.15F, 0.4049F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(212, 60).addBox(-6.6F, -4.75F, 0.0F, 13.2F, 9.5F, 0.0F, N), PartPose.offsetAndRotation(-14.0F, -18.0F, -2.15F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(239, 60).addBox(-6.6F, -4.75F, 0.0F, 13.2F, 9.5F, 0.0F, N), PartPose.offsetAndRotation(14.0F, -18.0F, -2.15F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(63, 106).addBox(-4.75F, -1.4765F, 0.0F, 9.5F, 2.953F, 0.0F, N), PartPose.offsetAndRotation(-13.3F, -25.9F, -2.15F, -0.4939F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(82, 106).addBox(-4.75F, -1.4765F, 0.0F, 9.5F, 2.953F, 0.0F, N), PartPose.offsetAndRotation(13.3F, -25.9F, -2.15F, -0.4939F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(423, 61).addBox(-6.3097F, -4.75F, 0.0F, 12.6194F, 9.5F, 0.0F, N), PartPose.offsetAndRotation(-6.3F, -27.55F, -2.15F, -1.5708F, 0.0F, -0.0555F));
        body.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(449, 65).addBox(-6.3097F, -4.75F, 0.0F, 12.6194F, 9.5F, 0.0F, N), PartPose.offsetAndRotation(6.3F, -27.55F, -2.15F, -1.5708F, 0.0F, 0.0555F));
        body.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(486, 0).addBox(14.0F, -10.0F, -20.0F, 7.0F, 11.6F, 1.4F, NSEU)
            .texOffs(486, 14).addBox(14.0F, -21.6F, -20.0F, 7.0F, 11.6F, 1.4F, NSED)
            .texOffs(118, 23).addBox(-21.0F, -10.0F, -20.0F, 7.0F, 11.6F, 1.4F, NSWU)
            .texOffs(486, 28).addBox(-21.0F, -21.6F, -20.0F, 7.0F, 11.6F, 1.4F, NSWD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(77, 79).addBox(-3.5F, -3.2608F, 0.0F, 7.0F, 6.5215F, 0.06F, NS), PartPose.offsetAndRotation(17.5F, -17.25F, -3.5F, -0.622F, 0.0F, 0.0F));
        body.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(92, 79).addBox(-3.5F, -3.2608F, 0.0F, 7.0F, 6.5215F, 0.06F, NS), PartPose.offsetAndRotation(-17.5F, -17.25F, -3.5F, -0.622F, 0.0F, 0.0F));
        body.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(90, 109).addBox(-1.834F, -1.0435F, 0.0F, 3.668F, 2.087F, 0.0F, N), PartPose.offsetAndRotation(-16.4F, -51.25F, -0.5F, -0.479F, 0.8754F, 0.5124F));
        body.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(98, 109).addBox(-1.834F, -1.0435F, 0.0F, 3.668F, 2.087F, 0.0F, N), PartPose.offsetAndRotation(16.4F, -51.25F, -0.5F, -0.479F, -0.8754F, -0.5124F));
        body.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(0, 103).addBox(-8.4886F, -1.1941F, 0.0F, 16.2111F, 2.3996F, 0.0F, N), PartPose.offsetAndRotation(-7.7F, -52.05F, -0.5F, -1.1707F, 0.0007F, -0.0387F));
        body.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(33, 103).addBox(-7.7225F, -1.1941F, 0.0F, 16.2111F, 2.3996F, 0.0F, N), PartPose.offsetAndRotation(7.7F, -52.05F, -0.5F, -1.1707F, -0.0007F, 0.0387F));
        body.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(435, 105).addBox(-6.25F, -1.118F, 0.0F, 12.5F, 2.2361F, 0.0F, N), PartPose.offsetAndRotation(-17.2F, -51.7F, 6.85F, -1.1071F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(460, 105).addBox(-6.25F, -1.118F, 0.0F, 12.5F, 2.2361F, 0.0F, N), PartPose.offsetAndRotation(17.2F, -51.7F, 6.85F, -1.1071F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(257, 34).addBox(-8.1056F, -6.25F, 0.0F, 16.2111F, 12.5F, 0.0F, N), PartPose.offsetAndRotation(-8.1F, -52.5F, 6.85F, -1.5708F, 0.0F, -0.037F));
        body.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(182, 37).addBox(-8.1056F, -6.25F, 0.0F, 16.2111F, 12.5F, 0.0F, N), PartPose.offsetAndRotation(8.1F, -52.5F, 6.85F, -1.5708F, 0.0F, 0.037F));
        body.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(485, 105).addBox(-6.25F, -1.118F, 0.0F, 12.5F, 2.2361F, 0.0F, N), PartPose.offsetAndRotation(-17.2F, -51.7F, 19.35F, -1.1071F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(0, 106).addBox(-6.25F, -1.118F, 0.0F, 12.5F, 2.2361F, 0.0F, N), PartPose.offsetAndRotation(17.2F, -51.7F, 19.35F, -1.1071F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(464, 42).addBox(-8.1056F, -6.25F, 0.0F, 16.2111F, 12.5F, 0.0F, N), PartPose.offsetAndRotation(-8.1F, -52.5F, 19.35F, -1.5708F, 0.0F, -0.037F));
        body.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(0, 43).addBox(-8.1056F, -6.25F, 0.0F, 16.2111F, 12.5F, 0.0F, N), PartPose.offsetAndRotation(8.1F, -52.5F, 19.35F, -1.5708F, 0.0F, 0.037F));
        body.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(106, 109).addBox(-1.834F, -1.0435F, 0.0F, 3.668F, 2.087F, 0.0F, N), PartPose.offsetAndRotation(-16.4F, -51.25F, 26.7F, 2.6625F, 0.8754F, -2.6292F));
        body.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(114, 109).addBox(-1.834F, -1.0435F, 0.0F, 3.668F, 2.087F, 0.0F, N), PartPose.offsetAndRotation(16.4F, -51.25F, 26.7F, 2.6625F, -0.8754F, 2.6292F));
        body.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(66, 103).addBox(-7.7225F, -1.1941F, 0.0F, 16.2111F, 2.3996F, 0.0F, N), PartPose.offsetAndRotation(-7.7F, -52.05F, 26.7F, 1.9709F, 0.0007F, 3.1029F));
        body.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(99, 103).addBox(-8.4886F, -1.1941F, 0.0F, 16.2111F, 2.3996F, 0.0F, N), PartPose.offsetAndRotation(7.7F, -52.05F, 26.7F, 1.9709F, -0.0007F, -3.1029F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(447, 111).addBox(-14.0F, -11.4F, -16.4F, 28.0F, 1.4F, 0.0F, N)
            .texOffs(0, 125).addBox(-12.6F, -27.9F, -16.4F, 25.2F, 0.7F, 0.0F, N)
            .texOffs(307, 123).addBox(-16.8F, -49.9F, -1.6F, 33.6F, 0.7F, 0.0F, N)
            .texOffs(375, 123).addBox(-16.8F, -50.3F, -1.6F, 33.6F, 0.4F, 0.0F, N)
            .texOffs(68, 124).addBox(-16.6F, -51.3F, -1.6F, 33.2F, 1.0F, 0.0F, N)
            .texOffs(374, 124).addBox(-14.6F, -51.9F, -1.6F, 29.2F, 0.6F, 0.0F, N), PartPose.ZERO);
        body_detail.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(51, 125).addBox(-6.4137F, -0.3426F, 0.0F, 12.8273F, 0.6851F, 0.0F, N), PartPose.offsetAndRotation(17.95F, -17.2F, -39.3F, 0.0099F, 0.0473F, -1.3641F));
        body_detail.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(77, 125).addBox(-6.4137F, -0.3426F, 0.0F, 12.8273F, 0.6851F, 0.0F, N), PartPose.offsetAndRotation(-17.95F, -17.2F, -39.3F, 0.0099F, -0.0473F, 1.3641F));
        body_detail.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(110, 125).addBox(-1.5954F, -0.4766F, 0.0F, 3.1908F, 0.9532F, 0.0F, N), PartPose.offsetAndRotation(-17.2F, -49.55F, -0.5F, 2.3955F, -0.942F, 3.1416F));
        body_detail.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(117, 125).addBox(-1.5954F, -0.4766F, 0.0F, 3.1908F, 0.9532F, 0.0F, N), PartPose.offsetAndRotation(17.2F, -49.55F, -0.5F, 2.3955F, 0.942F, -3.1416F));
        body_detail.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(213, 123).addBox(-1.5097F, -0.4296F, 0.0F, 2.8805F, 1.2793F, 0.0F, N), PartPose.offsetAndRotation(-17.5F, -50.325F, -0.5F, 0.2315F, 0.9034F, 0.5227F));
        body_detail.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(219, 123).addBox(-1.3707F, -0.4296F, 0.0F, 2.8805F, 1.2793F, 0.0F, N), PartPose.offsetAndRotation(17.5F, -50.325F, -0.5F, 0.2315F, -0.9034F, -0.5227F));
        body_detail.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(116, 116).addBox(-6.25F, -0.5315F, 0.0F, 12.5F, 1.063F, 0.0F, N), PartPose.offsetAndRotation(-18.0F, -49.55F, 6.85F, -0.852F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(141, 116).addBox(-6.25F, -0.5315F, 0.0F, 12.5F, 1.063F, 0.0F, N), PartPose.offsetAndRotation(18.0F, -49.55F, 6.85F, -0.852F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(166, 117).addBox(-6.25F, -0.6576F, 0.0F, 12.5F, 1.3153F, 0.0F, N), PartPose.offsetAndRotation(-18.3F, -50.55F, 6.85F, -0.1526F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(191, 117).addBox(-6.25F, -0.6576F, 0.0F, 12.5F, 1.3153F, 0.0F, N), PartPose.offsetAndRotation(18.3F, -50.55F, 6.85F, -0.1526F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(216, 117).addBox(-6.25F, -0.5315F, 0.0F, 12.5F, 1.063F, 0.0F, N), PartPose.offsetAndRotation(-18.0F, -49.55F, 19.35F, -0.852F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(241, 117).addBox(-6.25F, -0.5315F, 0.0F, 12.5F, 1.063F, 0.0F, N), PartPose.offsetAndRotation(18.0F, -49.55F, 19.35F, -0.852F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(266, 117).addBox(-6.25F, -0.6576F, 0.0F, 12.5F, 1.3153F, 0.0F, N), PartPose.offsetAndRotation(-18.3F, -50.55F, 19.35F, -0.1526F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(291, 117).addBox(-6.25F, -0.6576F, 0.0F, 12.5F, 1.3153F, 0.0F, N), PartPose.offsetAndRotation(18.3F, -50.55F, 19.35F, -0.1526F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(124, 125).addBox(-1.5954F, -0.4766F, 0.0F, 3.1908F, 0.9532F, 0.0F, N), PartPose.offsetAndRotation(-17.2F, -49.55F, 26.7F, -0.7461F, -0.942F, 0.0F));
        body_detail.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(131, 125).addBox(-1.5954F, -0.4766F, 0.0F, 3.1908F, 0.9532F, 0.0F, N), PartPose.offsetAndRotation(17.2F, -49.55F, 26.7F, -0.7461F, 0.942F, 0.0F));
        body_detail.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(225, 123).addBox(-1.3707F, -0.4296F, 0.0F, 2.8805F, 1.2793F, 0.0F, N), PartPose.offsetAndRotation(-17.5F, -50.325F, 26.7F, -2.9101F, 0.9034F, -2.6189F));
        body_detail.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(231, 123).addBox(-1.5097F, -0.4296F, 0.0F, 2.8805F, 1.2793F, 0.0F, N), PartPose.offsetAndRotation(17.5F, -50.325F, 26.7F, -2.9101F, -0.9034F, 2.6189F));
        body_detail.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(443, 123).addBox(-16.8F, -0.35F, 0.0F, 33.6F, 0.7F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -49.55F, 27.8F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(0, 124).addBox(-16.8F, -0.2F, 0.0F, 33.6F, 0.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -50.1F, 27.8F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(307, 124).addBox(-16.6F, -0.5F, 0.0F, 33.2F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -50.8F, 27.8F, -3.1416F, 0.0F, -3.1416F));
        body_detail.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(433, 124).addBox(-14.6F, -0.4F, 0.0F, 29.2F, 0.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -51.5F, 27.8F, 3.1416F, 0.0F, 3.1416F));
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(339, 85).addBox(-10.0F, -7.4F, -40.4F, 20.0F, 2.6F, 2.0F, CubeDeformation.NONE)
            .texOffs(358, 102).addBox(0.0F, -16.0F, -40.0F, 16.6F, 1.2F, 1.8F, NSEDU)
            .texOffs(395, 102).addBox(-16.6F, -16.0F, -40.0F, 16.6F, 1.2F, 1.8F, NSWDU)
            .texOffs(432, 102).addBox(0.0F, -24.2F, -17.9F, 17.0F, 1.6F, 0.4F, NEDU)
            .texOffs(467, 102).addBox(-17.0F, -24.2F, -17.9F, 17.0F, 1.6F, 0.4F, NWDU)
            .texOffs(281, 79).addBox(1.0F, -13.8F, -19.4F, 6.6F, 2.8F, 3.0F, NWED)
            .texOffs(0, 83).addBox(-7.6F, -13.8F, -19.4F, 6.6F, 2.8F, 3.0F, NWED)
            .texOffs(380, 98).addBox(-3.4F, -14.8F, -39.9F, 6.8F, 3.6F, 0.3F, NWEU)
            .texOffs(438, 98).addBox(-3.0F, -14.4F, -40.1F, 6.0F, 2.8F, 0.4F, NWEDU)
            .texOffs(260, 86).addBox(10.3F, -49.4F, -2.1F, 4.6F, 2.6F, 1.4F, CubeDeformation.NONE)
            .texOffs(0, 89).addBox(10.3F, -49.4F, 26.7F, 4.6F, 2.6F, 1.4F, CubeDeformation.NONE)
            .texOffs(459, 89).addBox(8.4F, -27.9F, -17.2F, 4.8F, 3.4F, 1.4F, CubeDeformation.NONE)
            .texOffs(498, 72).addBox(8.6F, -23.4F, 22.2F, 4.8F, 6.8F, 1.0F, SWEDU)
            .texOffs(0, 99).addBox(8.8F, -19.4F, 22.7F, 4.4F, 2.6F, 0.8F, SWEDU)
            .texOffs(472, 89).addBox(-14.9F, -49.4F, -2.1F, 4.6F, 2.6F, 1.4F, CubeDeformation.NONE)
            .texOffs(485, 89).addBox(-14.9F, -49.4F, 26.7F, 4.6F, 2.6F, 1.4F, CubeDeformation.NONE)
            .texOffs(498, 89).addBox(-13.2F, -27.9F, -17.2F, 4.8F, 3.4F, 1.4F, CubeDeformation.NONE)
            .texOffs(472, 75).addBox(-13.4F, -23.4F, 22.2F, 4.8F, 6.8F, 1.0F, SWEDU)
            .texOffs(22, 99).addBox(-13.2F, -19.4F, 22.7F, 4.4F, 2.6F, 0.8F, SWEDU)
            .texOffs(395, 98).addBox(-3.4F, -22.3F, 22.8F, 6.8F, 3.6F, 0.3F, SWEDU)
            .texOffs(451, 98).addBox(-3.0F, -21.9F, 22.9F, 6.0F, 2.8F, 0.4F, SWEDU)
            .texOffs(239, 78).addBox(-6.0F, -17.6F, 22.4F, 12.0F, 6.0F, 0.6F, SWEDU)
            .texOffs(432, 75).addBox(-2.6F, -30.4F, 11.6F, 5.2F, 2.4F, 5.0F, NSWED)
            .texOffs(374, 90).addBox(-10.4F, -5.9F, -24.9F, 20.8F, 1.8F, 1.8F, CubeDeformation.NONE)
            .texOffs(288, 85).addBox(-11.4F, -10.2F, 8.8F, 22.8F, 2.4F, 2.4F, NSWEU), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(92, 37).addBox(-11.0F, -6.3348F, 0.0F, 22.2F, 12.6696F, 0.0F, N), PartPose.offsetAndRotation(17.6F, -17.2F, -28.0F, -0.2067F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(388, 79).addBox(-10.7F, -2.7057F, 0.0F, 21.4F, 5.4113F, 0.0F, N), PartPose.offsetAndRotation(14.3F, -12.375F, -27.7F, -1.0161F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(503, 0).addBox(18.4F, 28.25F, -24.2F, 2.0F, 11.75F, 1.2F, NSWEU)
            .texOffs(503, 13).addBox(18.4F, 16.6F, -24.2F, 2.0F, 11.65F, 1.2F, NSWED)
            .texOffs(503, 26).addBox(-20.4F, 28.25F, -24.2F, 2.0F, 11.75F, 1.2F, NSWEU)
            .texOffs(503, 39).addBox(-20.4F, 16.6F, -24.2F, 2.0F, 11.65F, 1.2F, NSWED)
            .texOffs(276, 47).addBox(0.0F, 27.75F, -11.0F, 16.8F, 10.85F, 0.8F, NSEU)
            .texOffs(312, 47).addBox(0.0F, 17.0F, -11.0F, 16.8F, 10.75F, 0.8F, NSED)
            .texOffs(348, 47).addBox(-16.8F, 27.75F, -11.0F, 16.8F, 10.85F, 0.8F, NSWU)
            .texOffs(215, 48).addBox(-16.8F, 17.0F, -11.0F, 16.8F, 10.75F, 0.8F, NSWD)
            .texOffs(301, 90).addBox(17.4F, -26.4F, -21.4F, 4.6F, 4.0F, 1.0F, CubeDeformation.NONE)
            .texOffs(313, 90).addBox(-22.0F, -26.4F, -21.4F, 4.6F, 4.0F, 1.0F, CubeDeformation.NONE)
            .texOffs(394, 19).addBox(0.0F, -14.0F, -28.0F, 19.0F, 12.0F, 1.8F, NSEU)
            .texOffs(292, 33).addBox(0.0F, -26.0F, -28.0F, 19.0F, 12.0F, 1.8F, NSED)
            .texOffs(334, 33).addBox(-19.0F, -14.0F, -28.0F, 19.0F, 12.0F, 1.8F, NSWU)
            .texOffs(376, 33).addBox(-19.0F, -26.0F, -28.0F, 19.0F, 12.0F, 1.8F, NSWD)
            .texOffs(42, 79).addBox(-3.9F, -15.7F, -31.4F, 7.8F, 5.2F, 1.0F, SWEDU)
            .texOffs(238, 85).addBox(9.0F, -12.0F, -53.4F, 4.0F, 4.0F, 1.2F, NWEDU)
            .texOffs(249, 85).addBox(-13.0F, -12.0F, -53.4F, 4.0F, 4.0F, 1.2F, NWEDU)
            .texOffs(72, 0).addBox(-7.0F, 2.0F, -10.0F, 14.0F, 18.0F, 4.2F, SU)
            .texOffs(109, 0).addBox(-7.0F, -16.0F, -10.0F, 14.0F, 18.0F, 4.2F, SD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(13, 91).addBox(-6.6F, -1.5297F, 0.0F, 13.2F, 3.0594F, 0.0F, N), PartPose.offsetAndRotation(18.48F, -17.7F, -27.8F, 0.1974F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(267, 91).addBox(-3.8794F, -0.8F, -0.8F, 7.7589F, 1.6F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(16.2F, -11.4F, -28.9F, 2.7726F, 0.2875F, 2.2035F));
        trim.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(143, 85).addBox(-42.0F, -8.0F, -13.6F, 7.0F, 3.6F, 2.0F, CubeDeformation.NONE)
            .texOffs(161, 85).addBox(-42.0F, -8.0F, 11.6F, 7.0F, 3.6F, 2.0F, NSEDU)
            .texOffs(372, 69).addBox(-14.8F, -21.6F, -14.25F, 7.4F, 8.0F, 0.55F, CubeDeformation.NONE)
            .texOffs(84, 70).addBox(-4.6F, -21.6F, -14.25F, 5.8F, 8.0F, 0.55F, CubeDeformation.NONE)
            .texOffs(68, 70).addBox(-14.8F, -21.6F, 13.75F, 7.4F, 8.0F, 0.55F, CubeDeformation.NONE)
            .texOffs(97, 70).addBox(-4.6F, -21.6F, 13.75F, 5.8F, 8.0F, 0.55F, CubeDeformation.NONE)
            .texOffs(231, 105).addBox(2.0F, -27.9F, -19.5F, 12.0F, 1.5F, 0.6F, NWDU)
            .texOffs(257, 105).addBox(14.0F, -27.9F, -19.5F, 12.0F, 1.5F, 0.6F, NEDU)
            .texOffs(283, 105).addBox(2.0F, -27.9F, 18.9F, 12.0F, 1.5F, 0.6F, SWDU)
            .texOffs(309, 105).addBox(14.0F, -27.9F, 18.9F, 12.0F, 1.5F, 0.6F, SEDU)
            .texOffs(475, 65).addBox(9.6F, -34.4F, -11.0F, 8.0F, 6.4F, 3.4F, NSWED)
            .texOffs(0, 66).addBox(9.6F, -34.4F, 7.6F, 8.0F, 6.4F, 3.4F, NSWED)
            .texOffs(410, 98).addBox(9.8F, -33.55F, -4.2F, 5.9F, 2.35F, 1.0F, CubeDeformation.NONE)
            .texOffs(424, 98).addBox(9.8F, -33.55F, 3.2F, 5.9F, 2.35F, 1.0F, CubeDeformation.NONE)
            .texOffs(454, 55).addBox(-36.0F, -10.4F, -11.0F, 19.25F, 5.4F, 4.0F, NSWU)
            .texOffs(276, 59).addBox(-16.75F, -10.4F, -11.0F, 19.5F, 5.4F, 4.0F, NSU)
            .texOffs(323, 59).addBox(2.75F, -10.4F, -11.0F, 19.25F, 5.4F, 4.0F, NSEU)
            .texOffs(71, 60).addBox(-36.0F, -10.4F, 7.0F, 19.25F, 5.4F, 4.0F, NSWU)
            .texOffs(118, 60).addBox(-16.75F, -10.4F, 7.0F, 19.5F, 5.4F, 4.0F, NSU)
            .texOffs(165, 60).addBox(2.75F, -10.4F, 7.0F, 19.25F, 5.4F, 4.0F, NSEU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(374, 94).addBox(-3.9F, -2.5F, -0.6699F, 7.8F, 2.5F, 1.3397F, D), PartPose.offsetAndRotation(12.5F, -5.6F, -42.6F, -2.8798F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(393, 94).addBox(-3.9F, -2.5F, -0.6699F, 7.8F, 2.5F, 1.3397F, D), PartPose.offsetAndRotation(12.5F, -5.6F, -42.6F, -2.3562F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(412, 94).addBox(-3.9F, -2.5F, -0.6699F, 7.8F, 2.5F, 1.3397F, D), PartPose.offsetAndRotation(12.5F, -5.6F, -42.6F, -1.8326F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(431, 94).addBox(-3.9F, -2.5F, -0.6699F, 7.8F, 2.5F, 1.3397F, D), PartPose.offsetAndRotation(12.5F, -5.6F, -42.6F, -1.309F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(450, 94).addBox(-3.9F, -2.5F, -0.6699F, 7.8F, 2.5F, 1.3397F, D), PartPose.offsetAndRotation(12.5F, -5.6F, -42.6F, -0.7854F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(469, 94).addBox(-3.9F, -2.5F, -0.6699F, 7.8F, 2.5F, 1.3397F, D), PartPose.offsetAndRotation(12.5F, -5.6F, -42.6F, -0.2618F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(488, 94).addBox(-3.9F, -2.5F, -0.6699F, 7.8F, 2.5F, 1.3397F, D), PartPose.offsetAndRotation(12.5F, -5.6F, -42.6F, 0.2618F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(0, 95).addBox(-3.9F, -2.5F, -0.6699F, 7.8F, 2.5F, 1.3397F, D), PartPose.offsetAndRotation(12.5F, -5.6F, -42.6F, 0.7854F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(19, 95).addBox(-3.9F, -2.5F, -0.6699F, 7.8F, 2.5F, 1.3397F, D), PartPose.offsetAndRotation(12.5F, -5.6F, -42.6F, 1.309F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(38, 95).addBox(-3.9F, -2.5F, -0.6699F, 7.8F, 2.5F, 1.3397F, D), PartPose.offsetAndRotation(12.5F, -5.6F, -42.6F, 1.8326F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(57, 95).addBox(-3.9F, -2.5F, -0.6699F, 7.8F, 2.5F, 1.3397F, D), PartPose.offsetAndRotation(12.5F, -5.6F, -42.6F, 2.3562F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(76, 95).addBox(-3.9F, -2.5F, -0.6699F, 7.8F, 2.5F, 1.3397F, D), PartPose.offsetAndRotation(12.5F, -5.6F, -42.6F, 2.8798F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(194, 85).addBox(-2.75F, -2.75F, 0.0F, 5.5F, 5.5F, 0.0F, N), PartPose.offsetAndRotation(8.6F, -5.6F, -42.6F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(205, 85).addBox(-2.75F, -2.75F, 0.0F, 5.5F, 5.5F, 0.0F, N), PartPose.offsetAndRotation(16.4F, -5.6F, -42.6F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(247, 123).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(8.2F, -5.6F, -42.6F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(251, 123).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(16.8F, -5.6F, -42.6F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(137, 37).addBox(-11.2F, -6.3348F, 0.0F, 22.2F, 12.6696F, 0.0F, N), PartPose.offsetAndRotation(-17.6F, -17.2F, -28.0F, -0.2067F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(431, 83).addBox(-10.7F, -2.7057F, 0.0F, 21.4F, 5.4113F, 0.0F, N), PartPose.offsetAndRotation(-14.3F, -12.375F, -27.7F, -1.0161F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(40, 91).addBox(-6.6F, -1.5297F, 0.0F, 13.2F, 3.0594F, 0.0F, N), PartPose.offsetAndRotation(-18.48F, -17.7F, -27.8F, 0.1974F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(95, 95).addBox(-3.8794F, -0.8F, -0.8F, 7.7589F, 1.6F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-16.2F, -11.4F, -28.9F, 0.3689F, 0.2875F, 0.938F));
        trim.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(114, 95).addBox(-3.9F, -2.5F, -0.6699F, 7.8F, 2.5F, 1.3397F, D), PartPose.offsetAndRotation(-12.5F, -5.6F, -42.6F, -2.8798F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(133, 95).addBox(-3.9F, -2.5F, -0.6699F, 7.8F, 2.5F, 1.3397F, D), PartPose.offsetAndRotation(-12.5F, -5.6F, -42.6F, -2.3562F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(152, 95).addBox(-3.9F, -2.5F, -0.6699F, 7.8F, 2.5F, 1.3397F, D), PartPose.offsetAndRotation(-12.5F, -5.6F, -42.6F, -1.8326F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(171, 95).addBox(-3.9F, -2.5F, -0.6699F, 7.8F, 2.5F, 1.3397F, D), PartPose.offsetAndRotation(-12.5F, -5.6F, -42.6F, -1.309F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(190, 95).addBox(-3.9F, -2.5F, -0.6699F, 7.8F, 2.5F, 1.3397F, D), PartPose.offsetAndRotation(-12.5F, -5.6F, -42.6F, -0.7854F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(209, 95).addBox(-3.9F, -2.5F, -0.6699F, 7.8F, 2.5F, 1.3397F, D), PartPose.offsetAndRotation(-12.5F, -5.6F, -42.6F, -0.2618F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(228, 95).addBox(-3.9F, -2.5F, -0.6699F, 7.8F, 2.5F, 1.3397F, D), PartPose.offsetAndRotation(-12.5F, -5.6F, -42.6F, 0.2618F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(247, 95).addBox(-3.9F, -2.5F, -0.6699F, 7.8F, 2.5F, 1.3397F, D), PartPose.offsetAndRotation(-12.5F, -5.6F, -42.6F, 0.7854F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(266, 95).addBox(-3.9F, -2.5F, -0.6699F, 7.8F, 2.5F, 1.3397F, D), PartPose.offsetAndRotation(-12.5F, -5.6F, -42.6F, 1.309F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(285, 95).addBox(-3.9F, -2.5F, -0.6699F, 7.8F, 2.5F, 1.3397F, D), PartPose.offsetAndRotation(-12.5F, -5.6F, -42.6F, 1.8326F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(304, 95).addBox(-3.9F, -2.5F, -0.6699F, 7.8F, 2.5F, 1.3397F, D), PartPose.offsetAndRotation(-12.5F, -5.6F, -42.6F, 2.3562F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(323, 95).addBox(-3.9F, -2.5F, -0.6699F, 7.8F, 2.5F, 1.3397F, D), PartPose.offsetAndRotation(-12.5F, -5.6F, -42.6F, 2.8798F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(216, 85).addBox(-2.75F, -2.75F, 0.0F, 5.5F, 5.5F, 0.0F, N), PartPose.offsetAndRotation(-8.6F, -5.6F, -42.6F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(227, 85).addBox(-2.75F, -2.75F, 0.0F, 5.5F, 5.5F, 0.0F, N), PartPose.offsetAndRotation(-16.4F, -5.6F, -42.6F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(255, 123).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-8.2F, -5.6F, -42.6F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(259, 123).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-16.8F, -5.6F, -42.6F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(306, 69).addBox(-5.6472F, -4.0938F, 0.0F, 11.2944F, 8.1876F, 0.0F, N), PartPose.offsetAndRotation(13.0F, -16.0F, -29.3F, 0.5908F, -1.4395F, -1.5708F));
        trim.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(23, 79).addBox(-5.2025F, -2.5389F, 0.0F, 9.3813F, 6.4636F, 0.0F, N), PartPose.offsetAndRotation(13.0F, -13.25F, -36.5F, -0.765F, 0.1354F, 0.4659F));
        trim.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(453, 75).addBox(-5.2596F, -3.4917F, 0.0F, 9.2489F, 7.4386F, 0.0F, N), PartPose.offsetAndRotation(13.0F, -14.65F, -20.8F, -2.7771F, -0.9821F, 1.4669F));
        trim.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(0, 76).addBox(-5.5293F, -3.3965F, 0.0F, 11.0587F, 6.7931F, 0.0F, N), PartPose.offsetAndRotation(6.5F, -16.9F, -29.3F, 0.421F, 1.4395F, 1.5708F));
        trim.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(371, 78).addBox(-3.9361F, -2.9639F, 0.0F, 8.3484F, 6.9421F, 0.0F, N), PartPose.offsetAndRotation(6.5F, -13.7F, -36.5F, -0.6556F, -0.0982F, -0.3489F));
        trim.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(55, 50).addBox(-3.8666F, -5.5135F, 0.0F, 7.7333F, 10.1437F, 0.0F, N), PartPose.offsetAndRotation(6.5F, -15.1F, -20.8F, 2.2536F, 0.2814F, 3.1416F));
        trim.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(329, 78).addBox(-5.3853F, -3.413F, 0.0F, 10.7706F, 6.826F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -15.8F, -29.3F, -0.0873F, 1.4395F, 1.5708F));
        trim.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(179, 85).addBox(-3.5831F, -2.7172F, 0.0F, 7.1462F, 5.6484F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -13.15F, -36.5F, -0.7727F, 0.022F, 0.0666F));
        trim.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(52, 71).addBox(-3.5655F, -3.7434F, 0.0F, 7.1479F, 7.6423F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -14.55F, -20.8F, 2.1178F, 0.0195F, -3.0856F));
        trim.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(306, 78).addBox(-5.5293F, -3.488F, 0.0F, 11.0587F, 6.9761F, 0.0F, N), PartPose.offsetAndRotation(-6.6F, -17.5F, -29.3F, 0.4092F, -1.4395F, -1.5708F));
        trim.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(60, 79).addBox(-3.4219F, -3.2168F, 0.0F, 8.0034F, 6.5154F, 0.0F, N), PartPose.offsetAndRotation(-6.6F, -14.0F, -36.5F, 0.1303F, -0.5947F, -1.5853F));
        trim.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(351, 78).addBox(-5.2335F, -3.2342F, 0.0F, 9.5422F, 6.6227F, 0.0F, N), PartPose.offsetAndRotation(-6.6F, -15.4F, -20.8F, -2.9581F, -0.8488F, 1.5437F));
        trim.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(329, 69).addBox(-5.6865F, -4.1874F, 0.0F, 11.3729F, 8.3747F, 0.0F, N), PartPose.offsetAndRotation(-13.1F, -16.3F, -29.3F, 0.6631F, 1.4395F, 1.5708F));
        trim.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(53, 61).addBox(-3.7361F, -5.5274F, 0.0F, 7.4722F, 9.0419F, 0.0F, N), PartPose.offsetAndRotation(-13.1F, -13.4F, -36.5F, -0.6854F, 0.3279F, 0.0F));
        trim.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(436, 49).addBox(-4.4542F, -6.4431F, 0.0F, 8.9084F, 11.2714F, 0.0F, N), PartPose.offsetAndRotation(-13.1F, -14.8F, -20.8F, 2.2409F, 0.5203F, -3.1416F));
        trim.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(67, 91).addBox(-4.3F, -2.0F, -0.6498F, 8.6F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(9.4F, -31.7F, -10.4F, -1.2566F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(87, 91).addBox(-4.3F, -2.0F, -0.6498F, 8.6F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(9.4F, -31.7F, -10.4F, -0.6283F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(107, 91).addBox(-4.3F, -2.0F, -0.6498F, 8.6F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(9.4F, -31.7F, -10.4F, 0.0F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(127, 91).addBox(-4.3F, -2.0F, -0.6498F, 8.6F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(9.4F, -31.7F, -10.4F, 0.6283F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(147, 91).addBox(-4.3F, -2.0F, -0.6498F, 8.6F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(9.4F, -31.7F, -10.4F, 1.2566F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(167, 91).addBox(-4.3F, -2.0F, -0.6498F, 8.6F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(9.4F, -31.7F, -10.4F, 1.885F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(187, 91).addBox(-4.3F, -2.0F, -0.6498F, 8.6F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(9.4F, -31.7F, -10.4F, 2.5133F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(207, 91).addBox(-4.3F, -2.0F, -0.6498F, 8.6F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(9.4F, -31.7F, -10.4F, 3.1416F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(227, 91).addBox(-4.3F, -2.0F, -0.6498F, 8.6F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(9.4F, -31.7F, -10.4F, -2.5133F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(247, 91).addBox(-4.3F, -2.0F, -0.6498F, 8.6F, 2.0F, 1.2997F, D), PartPose.offsetAndRotation(9.4F, -31.7F, -10.4F, -1.885F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(356, 90).addBox(-2.25F, -2.25F, 0.0F, 4.5F, 4.5F, 0.0F, N), PartPose.offsetAndRotation(9.4F, -27.4F, -10.4F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(365, 90).addBox(-2.25F, -2.25F, 0.0F, 4.5F, 4.5F, 0.0F, N), PartPose.offsetAndRotation(9.4F, -36.0F, -10.4F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(263, 123).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(9.4F, -36.0F, -10.4F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(267, 123).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(9.4F, -44.4F, -10.4F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(130, 109).addBox(-1.1F, -0.1F, -0.4F, 2.2F, 2.5F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(9.4F, -44.2F, -9.4F, -1.0821F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(178, 109).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-9.0F, -27.4F, -10.4F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(183, 111).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-9.0F, -33.0F, -10.4F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(33, 99).addBox(-1.5F, -2.2F, -0.7148F, 3.0F, 2.2F, 1.4296F, D), PartPose.offsetAndRotation(-9.0F, -34.5F, -10.4F, -1.2566F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(42, 99).addBox(-1.5F, -2.2F, -0.7148F, 3.0F, 2.2F, 1.4296F, D), PartPose.offsetAndRotation(-9.0F, -34.5F, -10.4F, -0.6283F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(51, 99).addBox(-1.5F, -2.2F, -0.7148F, 3.0F, 2.2F, 1.4296F, D), PartPose.offsetAndRotation(-9.0F, -34.5F, -10.4F, 0.0F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(60, 99).addBox(-1.5F, -2.2F, -0.7148F, 3.0F, 2.2F, 1.4296F, D), PartPose.offsetAndRotation(-9.0F, -34.5F, -10.4F, 0.6283F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(69, 99).addBox(-1.5F, -2.2F, -0.7148F, 3.0F, 2.2F, 1.4296F, D), PartPose.offsetAndRotation(-9.0F, -34.5F, -10.4F, 1.2566F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(78, 99).addBox(-1.5F, -2.2F, -0.7148F, 3.0F, 2.2F, 1.4296F, D), PartPose.offsetAndRotation(-9.0F, -34.5F, -10.4F, 1.885F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(87, 99).addBox(-1.5F, -2.2F, -0.7148F, 3.0F, 2.2F, 1.4296F, D), PartPose.offsetAndRotation(-9.0F, -34.5F, -10.4F, 2.5133F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(96, 99).addBox(-1.5F, -2.2F, -0.7148F, 3.0F, 2.2F, 1.4296F, D), PartPose.offsetAndRotation(-9.0F, -34.5F, -10.4F, 3.1416F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(105, 99).addBox(-1.5F, -2.2F, -0.7148F, 3.0F, 2.2F, 1.4296F, D), PartPose.offsetAndRotation(-9.0F, -34.5F, -10.4F, -2.5133F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(114, 99).addBox(-1.5F, -2.2F, -0.7148F, 3.0F, 2.2F, 1.4296F, D), PartPose.offsetAndRotation(-9.0F, -34.5F, -10.4F, -1.885F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(336, 90).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(-9.0F, -33.0F, -10.4F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(346, 90).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(-9.0F, -36.0F, -10.4F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(218, 34).addBox(-7.4F, -36.4F, 3.0F, 14.8F, 8.8F, 4.6F, CubeDeformation.NONE)
            .texOffs(23, 71).addBox(-7.0F, -35.8F, 7.4F, 14.0F, 7.2F, 0.5F, SWEDU), PartPose.offsetAndRotation(0.0F, 0.2935F, 7.9115F, 0.2793F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(136, 109).addBox(-1.0F, -38.8F, 10.65F, 2.0F, 1.6F, 0.75F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -1.8196F, 26.9994F, 0.6981F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(352, 69).addBox(-4.1F, -3.35F, -0.7F, 8.2F, 6.7F, 1.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -32.1F, 12.85F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(257, 47).addBox(-4.0F, -43.0F, 15.3F, 8.0F, 10.6F, 1.4F, CubeDeformation.NONE)
            .texOffs(501, 52).addBox(3.2F, -41.0F, 14.5F, 1.0F, 7.4F, 2.0F, CubeDeformation.NONE)
            .texOffs(501, 62).addBox(-4.2F, -41.0F, 14.5F, 1.0F, 7.4F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -3.993F, -6.3911F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-17.8F, -14.5F, 0.0F, 35.6F, 29.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -49.3F, 13.1F, 1.5708F, 0.0F, 0.0F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(273, 79).addBox(17.4F, -26.4F, 22.8F, 0.8F, 6.0F, 0.8F, NSWEU)
            .texOffs(144, 123).addBox(8.6F, -25.4F, -17.5F, 4.4F, 0.8F, 0.9F, NWEDU)
            .texOffs(277, 79).addBox(-18.2F, -26.4F, 22.8F, 0.8F, 6.0F, 0.8F, NSWEU)
            .texOffs(155, 123).addBox(-13.0F, -25.4F, -17.5F, 4.4F, 0.8F, 0.9F, NWEDU), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(316, 117).addBox(-5.4512F, -0.6F, 0.0F, 10.9024F, 1.2F, 0.0F, N), PartPose.offsetAndRotation(18.775F, -17.3F, -35.4F, -1.5708F, 0.0F, 1.8069F));
        trim_detail.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(338, 117).addBox(-5.4512F, -0.6F, 0.0F, 10.9024F, 1.2F, 0.0F, N), PartPose.offsetAndRotation(18.775F, -17.3F, -27.8F, -1.5708F, 0.0F, 1.8069F));
        trim_detail.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(360, 117).addBox(-5.4512F, -0.6F, 0.0F, 10.9024F, 1.2F, 0.0F, N), PartPose.offsetAndRotation(18.775F, -17.3F, -20.2F, -1.5708F, 0.0F, 1.8069F));
        trim_detail.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(166, 123).addBox(-1.7378F, -0.45F, -0.45F, 3.4756F, 0.9F, 0.9F, NSWDU), PartPose.offsetAndRotation(17.9F, -14.0F, -27.9F, 2.7208F, 0.2918F, 2.1421F));
        trim_detail.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(60, 118).addBox(-4.3F, -0.8F, -0.3314F, 8.6F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(12.5F, -5.6F, -42.6F, -2.7489F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(117, 118).addBox(-4.3F, -0.8F, -0.3314F, 8.6F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(12.5F, -5.6F, -42.6F, -0.3927F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(136, 118).addBox(-4.3F, -0.8F, -0.3314F, 8.6F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(12.5F, -5.6F, -42.6F, 0.3927F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(155, 119).addBox(-4.3F, -0.8F, -0.3314F, 8.6F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(12.5F, -5.6F, -42.6F, 1.1781F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(174, 119).addBox(-4.3F, -0.8F, -0.3314F, 8.6F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(12.5F, -5.6F, -42.6F, 1.9635F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(193, 119).addBox(-4.3F, -0.8F, -0.3314F, 8.6F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(12.5F, -5.6F, -42.6F, 2.7489F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(382, 117).addBox(-5.4512F, -0.6F, 0.0F, 10.9024F, 1.2F, 0.0F, N), PartPose.offsetAndRotation(-18.775F, -17.3F, -35.4F, 1.5708F, 0.0F, 1.3347F));
        trim_detail.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(404, 117).addBox(-5.4512F, -0.6F, 0.0F, 10.9024F, 1.2F, 0.0F, N), PartPose.offsetAndRotation(-18.775F, -17.3F, -27.8F, 1.5708F, 0.0F, 1.3347F));
        trim_detail.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(426, 117).addBox(-5.4512F, -0.6F, 0.0F, 10.9024F, 1.2F, 0.0F, N), PartPose.offsetAndRotation(-18.775F, -17.3F, -20.2F, 1.5708F, 0.0F, 1.3347F));
        trim_detail.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(175, 123).addBox(-1.7378F, -0.45F, -0.45F, 3.4756F, 0.9F, 0.9F, NSWDU), PartPose.offsetAndRotation(-17.9F, -14.0F, -27.9F, 0.4208F, 0.2918F, 0.9995F));
        trim_detail.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(212, 119).addBox(-4.3F, -0.8F, -0.3314F, 8.6F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(-12.5F, -5.6F, -42.6F, -2.7489F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(269, 119).addBox(-4.3F, -0.8F, -0.3314F, 8.6F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(-12.5F, -5.6F, -42.6F, -0.3927F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(288, 119).addBox(-4.3F, -0.8F, -0.3314F, 8.6F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(-12.5F, -5.6F, -42.6F, 0.3927F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(307, 119).addBox(-4.3F, -0.8F, -0.3314F, 8.6F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(-12.5F, -5.6F, -42.6F, 1.1781F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(326, 119).addBox(-4.3F, -0.8F, -0.3314F, 8.6F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(-12.5F, -5.6F, -42.6F, 1.9635F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(345, 119).addBox(-4.3F, -0.8F, -0.3314F, 8.6F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(-12.5F, -5.6F, -42.6F, 2.7489F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(192, 123).addBox(-7.4F, -25.6F, -14.2F, 2.4F, 1.0F, 0.8F, CubeDeformation.NONE)
            .texOffs(199, 123).addBox(-7.4F, -25.6F, 13.8F, 2.4F, 1.0F, 0.8F, CubeDeformation.NONE)
            .texOffs(335, 105).addBox(-1.4F, -18.8F, -21.1F, 11.4F, 1.4F, 1.0F, NSWU)
            .texOffs(360, 105).addBox(10.0F, -18.8F, -21.1F, 11.4F, 1.4F, 1.0F, NSEU)
            .texOffs(385, 105).addBox(-1.4F, -18.8F, 20.1F, 11.4F, 1.4F, 1.0F, NSWU)
            .texOffs(410, 105).addBox(10.0F, -18.8F, 20.1F, 11.4F, 1.4F, 1.0F, NSEU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(440, 119).addBox(-4.2F, -0.95F, -0.3935F, 8.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(9.4F, -40.2F, -10.4F, -1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(459, 119).addBox(-4.2F, -0.95F, -0.3935F, 8.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(9.4F, -40.2F, -10.4F, -0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(478, 119).addBox(-4.2F, -0.95F, -0.3935F, 8.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(9.4F, -40.2F, -10.4F, 0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(0, 120).addBox(-4.2F, -0.95F, -0.3935F, 8.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(9.4F, -40.2F, -10.4F, 1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(19, 120).addBox(-4.2F, -0.95F, -0.3935F, 8.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(9.4F, -40.2F, -10.4F, 1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(38, 120).addBox(-4.2F, -0.95F, -0.3935F, 8.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(9.4F, -40.2F, -10.4F, 2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(57, 120).addBox(-4.2F, -0.95F, -0.3935F, 8.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(9.4F, -40.2F, -10.4F, -2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(76, 120).addBox(-4.2F, -0.95F, -0.3935F, 8.4F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(9.4F, -40.2F, -10.4F, -1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(101, 106).addBox(-2.8F, -1.1F, -0.4556F, 5.6F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-9.0F, -30.2F, -10.4F, -1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(115, 106).addBox(-2.8F, -1.1F, -0.4556F, 5.6F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-9.0F, -30.2F, -10.4F, -0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(129, 106).addBox(-2.8F, -1.1F, -0.4556F, 5.6F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-9.0F, -30.2F, -10.4F, 0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(143, 106).addBox(-2.8F, -1.1F, -0.4556F, 5.6F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-9.0F, -30.2F, -10.4F, 1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(157, 106).addBox(-2.8F, -1.1F, -0.4556F, 5.6F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-9.0F, -30.2F, -10.4F, 1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(171, 106).addBox(-2.8F, -1.1F, -0.4556F, 5.6F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-9.0F, -30.2F, -10.4F, 2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(185, 108).addBox(-2.8F, -1.1F, -0.4556F, 5.6F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-9.0F, -30.2F, -10.4F, -2.7489F, 0.0F, 1.5708F));
    }

    private static void trim2(PartDefinition root) {
        PartDefinition trim_detail = root.getChild("trim").getChild("detail");
        trim_detail.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(199, 108).addBox(-2.8F, -1.1F, -0.4556F, 5.6F, 1.1F, 0.9113F, D), PartPose.offsetAndRotation(-9.0F, -30.2F, -10.4F, -1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(448, 117).addBox(-4.5F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F, NSDU), PartPose.offsetAndRotation(18.4F, -32.5F, 3.4F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(468, 117).addBox(-4.5F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F, NSDU), PartPose.offsetAndRotation(18.4F, -32.5F, 13.6F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(488, 117).addBox(-4.5F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F, NSDU), PartPose.offsetAndRotation(18.4F, -32.5F, 24.4F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(435, 113).addBox(-10.9F, -0.45F, -0.45F, 21.8F, 0.9F, 0.9F, NSDU), PartPose.offsetAndRotation(18.4F, -32.6F, 13.9F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(364, 115).addBox(-10.9F, -0.45F, -0.45F, 21.8F, 0.9F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(18.4F, -37.0F, 13.9F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(273, 99).addBox(-11.0F, -0.7F, -0.7F, 22.0F, 1.4F, 1.4F, NSEDU), PartPose.offsetAndRotation(16.4F, -39.0F, 2.6F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(217, 102).addBox(-11.0F, -0.7F, -0.7F, 22.0F, 1.4F, 1.4F, NSDU), PartPose.offsetAndRotation(16.4F, -39.0F, 25.4F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(95, 120).addBox(-4.1725F, -0.4F, -0.4F, 8.3451F, 0.8F, 0.8F, NSDU), PartPose.offsetAndRotation(16.4F, -46.9F, 5.8F, 1.5708F, 0.8023F, 1.5708F));
        trim_detail.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(114, 120).addBox(-4.1725F, -0.4F, -0.4F, 8.3451F, 0.8F, 0.8F, NSDU), PartPose.offsetAndRotation(16.4F, -46.9F, 22.2F, -1.5708F, -0.8023F, 1.5708F));
        trim_detail.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(0, 118).addBox(-4.5F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F, NSDU), PartPose.offsetAndRotation(-18.4F, -32.5F, 3.4F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(20, 118).addBox(-4.5F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F, NSDU), PartPose.offsetAndRotation(-18.4F, -32.5F, 13.6F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(40, 118).addBox(-4.5F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F, NSDU), PartPose.offsetAndRotation(-18.4F, -32.5F, 24.4F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(410, 115).addBox(-10.9F, -0.45F, -0.45F, 21.8F, 0.9F, 0.9F, NSDU), PartPose.offsetAndRotation(-18.4F, -32.6F, 13.9F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(456, 115).addBox(-10.9F, -0.45F, -0.45F, 21.8F, 0.9F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(-18.4F, -37.0F, 13.9F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(264, 102).addBox(-11.0F, -0.7F, -0.7F, 22.0F, 1.4F, 1.4F, NSEDU), PartPose.offsetAndRotation(-16.4F, -39.0F, 2.6F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(311, 102).addBox(-11.0F, -0.7F, -0.7F, 22.0F, 1.4F, 1.4F, NSDU), PartPose.offsetAndRotation(-16.4F, -39.0F, 25.4F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(133, 120).addBox(-4.1725F, -0.4F, -0.4F, 8.3451F, 0.8F, 0.8F, NSDU), PartPose.offsetAndRotation(-16.4F, -46.9F, 5.8F, 1.5708F, 0.8023F, 1.5708F));
        trim_detail.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(152, 121).addBox(-4.1725F, -0.4F, -0.4F, 8.3451F, 0.8F, 0.8F, NSDU), PartPose.offsetAndRotation(-16.4F, -46.9F, 22.2F, -1.5708F, -0.8023F, 1.5708F));
        trim_detail.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(271, 123).addBox(4.6F, -30.4F, 7.8F, 1.2F, 1.2F, 0.5F, SWEDU)
            .texOffs(275, 123).addBox(2.5F, -30.4F, 7.8F, 1.2F, 1.2F, 0.5F, SWEDU)
            .texOffs(279, 123).addBox(0.4F, -30.4F, 7.8F, 1.2F, 1.2F, 0.5F, SWED)
            .texOffs(283, 123).addBox(-1.7F, -30.4F, 7.8F, 1.2F, 1.2F, 0.5F, SWEDU)
            .texOffs(287, 123).addBox(-3.8F, -30.4F, 7.8F, 1.2F, 1.2F, 0.5F, SWEDU)
            .texOffs(291, 123).addBox(-5.9F, -30.4F, 7.8F, 1.2F, 1.2F, 0.5F, SWEDU), PartPose.offsetAndRotation(0.0F, 0.2935F, 7.9115F, 0.2793F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(206, 123).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(0.0F, -38.0F, 11.0F, 0.6735F, -0.2F, 0.2439F));
        trim_detail.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(206, 123).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(0.0F, -38.0F, 11.0F, 0.4582F, -0.5469F, 0.8119F));
        trim_detail.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(206, 123).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(0.0F, -38.0F, 11.0F, 0.0F, -0.6981F, 1.5708F));
        trim_detail.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(206, 123).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(0.0F, -38.0F, 11.0F, -0.4582F, -0.5469F, 2.3297F));
        trim_detail.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(206, 123).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(0.0F, -38.0F, 11.0F, -0.6735F, -0.2F, 2.8976F));
        trim_detail.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(206, 123).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(0.0F, -38.0F, 11.0F, -0.6735F, 0.2F, -2.8976F));
        trim_detail.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(206, 123).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(0.0F, -38.0F, 11.0F, -0.4582F, 0.5469F, -2.3297F));
        trim_detail.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(206, 123).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(0.0F, -38.0F, 11.0F, 0.0F, 0.6981F, -1.5708F));
        trim_detail.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(206, 123).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(0.0F, -38.0F, 11.0F, 0.4582F, 0.5469F, -0.8119F));
        trim_detail.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(206, 123).addBox(-1.2347F, -3.8F, -0.28F, 2.4694F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(0.0F, -38.0F, 11.0F, 0.6735F, 0.2F, -0.2439F));
        trim_detail.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(215, 99).addBox(-0.35F, -41.5F, 10.88F, 0.7F, 3.1F, 0.24F, NSWE), PartPose.offsetAndRotation(-38.0F, -30.9293F, 2.5735F, 0.0F, -0.6981F, 1.5708F));
        trim_detail.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(215, 99).addBox(-0.35F, -41.5F, 10.88F, 0.7F, 3.1F, 0.24F, NSWE), PartPose.offsetAndRotation(38.0F, -30.9293F, 2.5735F, 0.0F, 0.6981F, -1.5708F));
        trim_detail.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(215, 99).addBox(-0.35F, -41.5F, 10.88F, 0.7F, 3.1F, 0.24F, NSWE), PartPose.offsetAndRotation(0.0F, -60.039F, -21.8524F, -0.6981F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(255, 121).addBox(5.8F, -38.5F, -0.5F, 4.9F, 1.0F, 1.0F, NSWDU), PartPose.offsetAndRotation(0.0F, -1.8196F, 26.9994F, 1.5708F, -0.8727F, -1.5708F));
        trim_detail.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(138, 125).addBox(0.4F, -38.15F, 9.4F, 2.0F, 0.25F, 0.3F, NSEDU)
            .texOffs(143, 125).addBox(-2.4F, -38.15F, 9.4F, 2.0F, 0.25F, 0.3F, NSWDU), PartPose.offsetAndRotation(0.0F, -1.8196F, 26.9994F, 0.6981F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(233, 111).addBox(8.6F, -12.5F, -34.8F, 1.4F, 1.8F, 0.4F, NWEDU)
            .texOffs(237, 111).addBox(8.6F, -15.3F, -34.8F, 1.4F, 1.8F, 0.4F, NWEDU)
            .texOffs(241, 111).addBox(-10.0F, -12.5F, -34.8F, 1.4F, 1.8F, 0.4F, NWEDU)
            .texOffs(245, 111).addBox(-10.0F, -15.3F, -34.8F, 1.4F, 1.8F, 0.4F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(135, 124).addBox(-1.8F, -0.25F, -0.25F, 3.6F, 0.5F, 0.5F, NSDU), PartPose.offsetAndRotation(9.3F, -36.1825F, 11.3495F, -1.5708F, -0.1396F, 1.5708F));
        trim_detail.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(142, 109).addBox(8.6F, -39.3F, 10.9F, 1.4F, 1.5F, 1.4F, CubeDeformation.NONE)
            .texOffs(154, 109).addBox(-10.0F, -39.3F, 10.9F, 1.4F, 1.5F, 1.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 1.2796F, 4.9004F, 0.1396F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(501, 124).addBox(-1.5F, -0.25F, -0.25F, 3.0F, 0.5F, 0.5F, NSDU), PartPose.offsetAndRotation(9.3F, -35.8854F, 14.1912F, -1.5708F, -0.1396F, 1.5708F));
        trim_detail.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(148, 109).addBox(8.6F, -38.7F, 13.7F, 1.4F, 1.5F, 1.4F, CubeDeformation.NONE)
            .texOffs(160, 109).addBox(-10.0F, -38.7F, 13.7F, 1.4F, 1.5F, 1.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 1.6693F, 4.9277F, 0.1396F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(492, 124).addBox(-1.8F, -0.25F, -0.25F, 3.6F, 0.5F, 0.5F, NSDU), PartPose.offsetAndRotation(-9.3F, -36.1825F, 11.3495F, -1.5708F, -0.1396F, 1.5708F));
        trim_detail.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(103, 125).addBox(-1.5F, -0.25F, -0.25F, 3.0F, 0.5F, 0.5F, NSDU), PartPose.offsetAndRotation(-9.3F, -35.8854F, 14.1912F, -1.5708F, -0.1396F, 1.5708F));
        trim_detail.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(497, 119).addBox(-3.2F, -43.7F, 15.5F, 6.4F, 0.7F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, -3.993F, -6.3911F, -0.2094F, 0.0F, 0.0F));
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create()
            .texOffs(237, 108).addBox(10.6F, -49.1F, -2.25F, 4.0F, 2.0F, 0.7F, NWEDU)
            .texOffs(247, 108).addBox(10.6F, -49.1F, 27.55F, 4.0F, 2.0F, 0.7F, SWEDU)
            .texOffs(501, 98).addBox(8.6F, -27.7F, -17.5F, 4.4F, 2.1F, 0.9F, NWEDU)
            .texOffs(96, 86).addBox(8.8F, -23.2F, 22.7F, 4.4F, 3.4F, 0.8F, SWEDU)
            .texOffs(257, 108).addBox(-14.6F, -49.1F, -2.25F, 4.0F, 2.0F, 0.7F, NWEDU)
            .texOffs(267, 108).addBox(-14.6F, -49.1F, 27.55F, 4.0F, 2.0F, 0.7F, SWEDU)
            .texOffs(11, 99).addBox(-13.0F, -27.7F, -17.5F, 4.4F, 2.1F, 0.9F, NWEDU)
            .texOffs(325, 90).addBox(-13.2F, -23.2F, 22.7F, 4.4F, 3.4F, 0.8F, SWEDU), PartPose.offset(0.0F, 24.0F, 0.0F));
        lights.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(288, 90).addBox(0.6F, -35.2F, 7.7F, 5.8F, 3.8F, 0.45F, SWEDU)
            .texOffs(464, 98).addBox(-6.4F, -35.2F, 7.7F, 6.0F, 3.4F, 0.45F, SWEDU), PartPose.offsetAndRotation(0.0F, 0.2935F, 7.9115F, 0.2793F, 0.0F, 0.0F));
    }

    private static void signalL(PartDefinition root) {
        root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(213, 108).addBox(8.47F, -25.53F, -17.63F, 4.66F, 1.06F, 1.16F, CubeDeformation.NONE)
            .texOffs(477, 98).addBox(8.67F, -19.53F, 22.57F, 4.66F, 2.86F, 1.06F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void signalR(PartDefinition root) {
        root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(225, 108).addBox(-13.13F, -25.53F, -17.63F, 4.66F, 1.06F, 1.16F, CubeDeformation.NONE)
            .texOffs(489, 98).addBox(-13.33F, -19.53F, 22.57F, 4.66F, 2.86F, 1.06F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void beaconA(PartDefinition root) {
        PartDefinition beacon_a = root.addOrReplaceChild("beacon_a", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        beacon_a.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(277, 108).addBox(-1.6F, -1.5F, -0.6213F, 3.2F, 1.5F, 1.2426F, D), PartPose.offsetAndRotation(11.0F, -55.0F, 10.0F, -1.1781F, 0.0F, 1.5708F));
        beacon_a.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(286, 108).addBox(-1.6F, -1.5F, -0.6213F, 3.2F, 1.5F, 1.2426F, D), PartPose.offsetAndRotation(11.0F, -55.0F, 10.0F, -0.3927F, 0.0F, 1.5708F));
        beacon_a.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(295, 108).addBox(-1.6F, -1.5F, -0.6213F, 3.2F, 1.5F, 1.2426F, D), PartPose.offsetAndRotation(11.0F, -55.0F, 10.0F, 0.3927F, 0.0F, 1.5708F));
        beacon_a.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(304, 108).addBox(-1.6F, -1.5F, -0.6213F, 3.2F, 1.5F, 1.2426F, D), PartPose.offsetAndRotation(11.0F, -55.0F, 10.0F, 1.1781F, 0.0F, 1.5708F));
        beacon_a.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(313, 108).addBox(-1.6F, -1.5F, -0.6213F, 3.2F, 1.5F, 1.2426F, D), PartPose.offsetAndRotation(11.0F, -55.0F, 10.0F, 1.9635F, 0.0F, 1.5708F));
        beacon_a.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(322, 108).addBox(-1.6F, -1.5F, -0.6213F, 3.2F, 1.5F, 1.2426F, D), PartPose.offsetAndRotation(11.0F, -55.0F, 10.0F, 2.7489F, 0.0F, 1.5708F));
        beacon_a.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(331, 108).addBox(-1.6F, -1.5F, -0.6213F, 3.2F, 1.5F, 1.2426F, D), PartPose.offsetAndRotation(11.0F, -55.0F, 10.0F, -2.7489F, 0.0F, 1.5708F));
        beacon_a.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(340, 108).addBox(-1.6F, -1.5F, -0.6213F, 3.2F, 1.5F, 1.2426F, D), PartPose.offsetAndRotation(11.0F, -55.0F, 10.0F, -1.9635F, 0.0F, 1.5708F));
        beacon_a.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(155, 99).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(11.0F, -53.4F, 10.0F, 1.5708F, 0.0F, 0.0F));
        beacon_a.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(162, 99).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(11.0F, -56.6F, 10.0F, -1.5708F, 0.0F, 0.0F));
    }

    private static void beaconB(PartDefinition root) {
        PartDefinition beacon_b = root.addOrReplaceChild("beacon_b", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        beacon_b.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(349, 108).addBox(-1.6F, -1.5F, -0.6213F, 3.2F, 1.5F, 1.2426F, D), PartPose.offsetAndRotation(-11.0F, -55.0F, 10.0F, -1.1781F, 0.0F, 1.5708F));
        beacon_b.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(358, 108).addBox(-1.6F, -1.5F, -0.6213F, 3.2F, 1.5F, 1.2426F, D), PartPose.offsetAndRotation(-11.0F, -55.0F, 10.0F, -0.3927F, 0.0F, 1.5708F));
        beacon_b.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(367, 108).addBox(-1.6F, -1.5F, -0.6213F, 3.2F, 1.5F, 1.2426F, D), PartPose.offsetAndRotation(-11.0F, -55.0F, 10.0F, 0.3927F, 0.0F, 1.5708F));
        beacon_b.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(376, 108).addBox(-1.6F, -1.5F, -0.6213F, 3.2F, 1.5F, 1.2426F, D), PartPose.offsetAndRotation(-11.0F, -55.0F, 10.0F, 1.1781F, 0.0F, 1.5708F));
        beacon_b.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(385, 108).addBox(-1.6F, -1.5F, -0.6213F, 3.2F, 1.5F, 1.2426F, D), PartPose.offsetAndRotation(-11.0F, -55.0F, 10.0F, 1.9635F, 0.0F, 1.5708F));
        beacon_b.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(394, 108).addBox(-1.6F, -1.5F, -0.6213F, 3.2F, 1.5F, 1.2426F, D), PartPose.offsetAndRotation(-11.0F, -55.0F, 10.0F, 2.7489F, 0.0F, 1.5708F));
        beacon_b.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(403, 108).addBox(-1.6F, -1.5F, -0.6213F, 3.2F, 1.5F, 1.2426F, D), PartPose.offsetAndRotation(-11.0F, -55.0F, 10.0F, -2.7489F, 0.0F, 1.5708F));
        beacon_b.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(412, 108).addBox(-1.6F, -1.5F, -0.6213F, 3.2F, 1.5F, 1.2426F, D), PartPose.offsetAndRotation(-11.0F, -55.0F, 10.0F, -1.9635F, 0.0F, 1.5708F));
        beacon_b.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(169, 99).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(-11.0F, -53.4F, 10.0F, 1.5708F, 0.0F, 0.0F));
        beacon_b.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(176, 99).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(-11.0F, -56.6F, 10.0F, -1.5708F, 0.0F, 0.0F));
    }

    private static void wheelFl(PartDefinition root) {
        PartDefinition wheel_fl = root.addOrReplaceChild("wheel_fl", CubeListBuilder.create()
            .texOffs(249, 111).addBox(1.6F, -0.62F, -0.62F, 0.48F, 1.24F, 1.24F, NSEDU)
            .texOffs(508, 124).addBox(1.75F, -1.1465F, 0.378F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(508, 124).addBox(1.75F, -0.18F, 0.936F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(508, 124).addBox(1.75F, 0.7865F, 0.378F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(508, 124).addBox(1.75F, 0.7865F, -0.738F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(508, 124).addBox(1.75F, -0.18F, -1.296F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(508, 124).addBox(1.75F, -1.1465F, -0.738F, 0.26F, 0.36F, 0.36F, NSEDU), PartPose.offset(12.6F, 19.0F, -24.0F));
        wheel_fl.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(281, 85).addBox(-1.1412F, -2.0F, -5.0F, 2.2824F, 4.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3464F, 1.5708F));
        wheel_fl.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(281, 85).addBox(-1.1412F, -2.0F, -5.0F, 2.2824F, 4.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.8976F, 1.5708F));
        wheel_fl.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(281, 85).addBox(-1.1412F, -2.0F, -5.0F, 2.2824F, 4.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.4488F, 1.5708F));
        wheel_fl.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(281, 85).addBox(-1.1412F, -2.0F, -5.0F, 2.2824F, 4.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 1.5708F));
        wheel_fl.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(281, 85).addBox(-1.1412F, -2.0F, -5.0F, 2.2824F, 4.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.4488F, 1.5708F));
        wheel_fl.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(281, 85).addBox(-1.1412F, -2.0F, -5.0F, 2.2824F, 4.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.8976F, 1.5708F));
        wheel_fl.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(281, 85).addBox(-1.1412F, -2.0F, -5.0F, 2.2824F, 4.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3464F, 1.5708F));
        wheel_fl.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(281, 85).addBox(-1.1412F, -2.0F, -5.0F, 2.2824F, 4.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3464F, -1.5708F));
        wheel_fl.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(281, 85).addBox(-1.1412F, -2.0F, -5.0F, 2.2824F, 4.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.8976F, -1.5708F));
        wheel_fl.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(281, 85).addBox(-1.1412F, -2.0F, -5.0F, 2.2824F, 4.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4488F, -1.5708F));
        wheel_fl.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(281, 85).addBox(-1.1412F, -2.0F, -5.0F, 2.2824F, 4.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.5708F));
        wheel_fl.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(281, 85).addBox(-1.1412F, -2.0F, -5.0F, 2.2824F, 4.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4488F, -1.5708F));
        wheel_fl.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(281, 85).addBox(-1.1412F, -2.0F, -5.0F, 2.2824F, 4.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.8976F, -1.5708F));
        wheel_fl.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(281, 85).addBox(-1.1412F, -2.0F, -5.0F, 2.2824F, 4.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3464F, -1.5708F));
        wheel_fl.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(266, 69).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(2.3F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(286, 69).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-2.3F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(188, 111).addBox(-0.844F, -0.85F, -3.15F, 1.6881F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(1.57F, 0.0F, 0.0F, -3.1416F, -1.309F, 1.5708F));
        wheel_fl.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(188, 111).addBox(-0.844F, -0.85F, -3.15F, 1.6881F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(1.57F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(188, 111).addBox(-0.844F, -0.85F, -3.15F, 1.6881F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(1.57F, 0.0F, 0.0F, -3.1416F, -0.2618F, 1.5708F));
        wheel_fl.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(188, 111).addBox(-0.844F, -0.85F, -3.15F, 1.6881F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(1.57F, 0.0F, 0.0F, -3.1416F, 0.2618F, 1.5708F));
        wheel_fl.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(188, 111).addBox(-0.844F, -0.85F, -3.15F, 1.6881F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(1.57F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(188, 111).addBox(-0.844F, -0.85F, -3.15F, 1.6881F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(1.57F, 0.0F, 0.0F, -3.1416F, 1.309F, 1.5708F));
        wheel_fl.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(188, 111).addBox(-0.844F, -0.85F, -3.15F, 1.6881F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(1.57F, 0.0F, 0.0F, 0.0F, 1.309F, -1.5708F));
        wheel_fl.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(188, 111).addBox(-0.844F, -0.85F, -3.15F, 1.6881F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(1.57F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(188, 111).addBox(-0.844F, -0.85F, -3.15F, 1.6881F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(1.57F, 0.0F, 0.0F, 0.0F, 0.2618F, -1.5708F));
        wheel_fl.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(188, 111).addBox(-0.844F, -0.85F, -3.15F, 1.6881F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(1.57F, 0.0F, 0.0F, 0.0F, -0.2618F, -1.5708F));
        wheel_fl.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(188, 111).addBox(-0.844F, -0.85F, -3.15F, 1.6881F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(1.57F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(188, 111).addBox(-0.844F, -0.85F, -3.15F, 1.6881F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(1.57F, 0.0F, 0.0F, 0.0F, -1.309F, -1.5708F));
        wheel_fl.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(484, 75).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(295, 123).addBox(-0.38F, -0.434F, -0.434F, 0.4F, 0.868F, 0.868F, NSEDU), PartPose.offsetAndRotation(2.08F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelFr(PartDefinition root) {
        PartDefinition wheel_fr = root.addOrReplaceChild("wheel_fr", CubeListBuilder.create(), PartPose.offset(-12.6F, 19.0F, -24.0F));
        wheel_fr.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(281, 85).addBox(-1.1412F, -2.0F, -5.0F, 2.2824F, 4.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3464F, 1.5708F));
        wheel_fr.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(281, 85).addBox(-1.1412F, -2.0F, -5.0F, 2.2824F, 4.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.8976F, 1.5708F));
        wheel_fr.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(281, 85).addBox(-1.1412F, -2.0F, -5.0F, 2.2824F, 4.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4488F, 1.5708F));
        wheel_fr.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(281, 85).addBox(-1.1412F, -2.0F, -5.0F, 2.2824F, 4.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.5708F));
        wheel_fr.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(281, 85).addBox(-1.1412F, -2.0F, -5.0F, 2.2824F, 4.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4488F, 1.5708F));
        wheel_fr.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(281, 85).addBox(-1.1412F, -2.0F, -5.0F, 2.2824F, 4.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.8976F, 1.5708F));
        wheel_fr.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(281, 85).addBox(-1.1412F, -2.0F, -5.0F, 2.2824F, 4.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3464F, 1.5708F));
        wheel_fr.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(281, 85).addBox(-1.1412F, -2.0F, -5.0F, 2.2824F, 4.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.3464F, -1.5708F));
        wheel_fr.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(281, 85).addBox(-1.1412F, -2.0F, -5.0F, 2.2824F, 4.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.8976F, -1.5708F));
        wheel_fr.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(281, 85).addBox(-1.1412F, -2.0F, -5.0F, 2.2824F, 4.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.4488F, -1.5708F));
        wheel_fr.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(281, 85).addBox(-1.1412F, -2.0F, -5.0F, 2.2824F, 4.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.0F, -1.5708F));
        wheel_fr.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(281, 85).addBox(-1.1412F, -2.0F, -5.0F, 2.2824F, 4.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.4488F, -1.5708F));
        wheel_fr.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(281, 85).addBox(-1.1412F, -2.0F, -5.0F, 2.2824F, 4.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.8976F, -1.5708F));
        wheel_fr.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(281, 85).addBox(-1.1412F, -2.0F, -5.0F, 2.2824F, 4.0F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.3464F, -1.5708F));
        wheel_fr.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(266, 69).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-2.3F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(286, 69).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(2.3F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(188, 111).addBox(-0.844F, -0.85F, -3.15F, 1.6881F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.57F, 0.0F, 0.0F, 0.0F, 1.309F, 1.5708F));
        wheel_fr.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(188, 111).addBox(-0.844F, -0.85F, -3.15F, 1.6881F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.57F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(188, 111).addBox(-0.844F, -0.85F, -3.15F, 1.6881F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.57F, 0.0F, 0.0F, 0.0F, 0.2618F, 1.5708F));
        wheel_fr.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(188, 111).addBox(-0.844F, -0.85F, -3.15F, 1.6881F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.57F, 0.0F, 0.0F, 0.0F, -0.2618F, 1.5708F));
        wheel_fr.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(188, 111).addBox(-0.844F, -0.85F, -3.15F, 1.6881F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.57F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(188, 111).addBox(-0.844F, -0.85F, -3.15F, 1.6881F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.57F, 0.0F, 0.0F, 0.0F, -1.309F, 1.5708F));
        wheel_fr.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(188, 111).addBox(-0.844F, -0.85F, -3.15F, 1.6881F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.57F, 0.0F, 0.0F, 3.1416F, -1.309F, -1.5708F));
        wheel_fr.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(188, 111).addBox(-0.844F, -0.85F, -3.15F, 1.6881F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.57F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(188, 111).addBox(-0.844F, -0.85F, -3.15F, 1.6881F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.57F, 0.0F, 0.0F, 3.1416F, -0.2618F, -1.5708F));
        wheel_fr.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(188, 111).addBox(-0.844F, -0.85F, -3.15F, 1.6881F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.57F, 0.0F, 0.0F, 3.1416F, 0.2618F, -1.5708F));
        wheel_fr.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(188, 111).addBox(-0.844F, -0.85F, -3.15F, 1.6881F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.57F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(188, 111).addBox(-0.844F, -0.85F, -3.15F, 1.6881F, 1.7F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.57F, 0.0F, 0.0F, 3.1416F, 1.309F, -1.5708F));
        wheel_fr.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(484, 75).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(249, 111).addBox(1.6F, -0.62F, -0.62F, 0.48F, 1.24F, 1.24F, NSEDU)
            .texOffs(508, 124).addBox(1.75F, -1.1465F, 0.378F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(508, 124).addBox(1.75F, -0.18F, 0.936F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(508, 124).addBox(1.75F, 0.7865F, 0.378F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(508, 124).addBox(1.75F, 0.7865F, -0.738F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(508, 124).addBox(1.75F, -0.18F, -1.296F, 0.26F, 0.36F, 0.36F, NSEDU)
            .texOffs(508, 124).addBox(1.75F, -1.1465F, -0.738F, 0.26F, 0.36F, 0.36F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(295, 123).addBox(-0.38F, -0.434F, -0.434F, 0.4F, 0.868F, 0.868F, NSEDU), PartPose.offsetAndRotation(-2.08F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
    }

    private static void wheelRl(PartDefinition root) {
        PartDefinition wheel_rl = root.addOrReplaceChild("wheel_rl", CubeListBuilder.create()
            .texOffs(184, 123).addBox(0.48F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(184, 123).addBox(-3.04F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(298, 123).addBox(2.3955F, -2.12F, 0.4199F, 0.388F, 0.648F, 0.648F, NSEDU)
            .texOffs(298, 123).addBox(2.3955F, -1.0679F, 1.472F, 0.388F, 0.648F, 0.648F, NSEDU)
            .texOffs(298, 123).addBox(2.3955F, 0.4199F, 1.472F, 0.388F, 0.648F, 0.648F, NSEDU)
            .texOffs(298, 123).addBox(2.3955F, 1.472F, 0.4199F, 0.388F, 0.648F, 0.648F, NSEDU)
            .texOffs(298, 123).addBox(2.3955F, 1.472F, -1.0679F, 0.388F, 0.648F, 0.648F, NSEDU)
            .texOffs(298, 123).addBox(2.3955F, 0.4199F, -2.12F, 0.388F, 0.648F, 0.648F, NSEDU)
            .texOffs(298, 123).addBox(2.3955F, -1.0679F, -2.12F, 0.388F, 0.648F, 0.648F, NSEDU)
            .texOffs(298, 123).addBox(2.3955F, -2.12F, -1.0679F, 0.388F, 0.648F, 0.648F, NSEDU), PartPose.offset(14.8F, 15.0F, 10.0F));
        wheel_rl.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(265, 79).addBox(-1.4255F, -2.9F, -9.0F, 2.8509F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(265, 79).addBox(-1.4255F, -2.9F, -9.0F, 2.8509F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(265, 79).addBox(-1.4255F, -2.9F, -9.0F, 2.8509F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(265, 79).addBox(-1.4255F, -2.9F, -9.0F, 2.8509F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(265, 79).addBox(-1.4255F, -2.9F, -9.0F, 2.8509F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(265, 79).addBox(-1.4255F, -2.9F, -9.0F, 2.8509F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(265, 79).addBox(-1.4255F, -2.9F, -9.0F, 2.8509F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(265, 79).addBox(-1.4255F, -2.9F, -9.0F, 2.8509F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(265, 79).addBox(-1.4255F, -2.9F, -9.0F, 2.8509F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(265, 79).addBox(-1.4255F, -2.9F, -9.0F, 2.8509F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(265, 79).addBox(-1.4255F, -2.9F, -9.0F, 2.8509F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(265, 79).addBox(-1.4255F, -2.9F, -9.0F, 2.8509F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(265, 79).addBox(-1.4255F, -2.9F, -9.0F, 2.8509F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(265, 79).addBox(-1.4255F, -2.9F, -9.0F, 2.8509F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(265, 79).addBox(-1.4255F, -2.9F, -9.0F, 2.8509F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(265, 79).addBox(-1.4255F, -2.9F, -9.0F, 2.8509F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(265, 79).addBox(-1.4255F, -2.9F, -9.0F, 2.8509F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(265, 79).addBox(-1.4255F, -2.9F, -9.0F, 2.8509F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(265, 79).addBox(-1.4255F, -2.9F, -9.0F, 2.8509F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(265, 79).addBox(-1.4255F, -2.9F, -9.0F, 2.8509F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(184, 123).addBox(0.48F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(184, 123).addBox(-3.04F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3142F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(184, 123).addBox(0.48F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(184, 123).addBox(-3.04F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6283F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(184, 123).addBox(0.48F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(184, 123).addBox(-3.04F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.9425F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(184, 123).addBox(0.48F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(184, 123).addBox(-3.04F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.2566F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(184, 123).addBox(0.48F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(184, 123).addBox(-3.04F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(184, 123).addBox(0.48F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(184, 123).addBox(-3.04F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.885F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(184, 123).addBox(0.48F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(184, 123).addBox(-3.04F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.1991F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(184, 123).addBox(0.48F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(184, 123).addBox(-3.04F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.5133F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(184, 123).addBox(0.48F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(184, 123).addBox(-3.04F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.8274F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(184, 123).addBox(0.48F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(184, 123).addBox(-3.04F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(184, 123).addBox(0.48F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(184, 123).addBox(-3.04F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.8274F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(184, 123).addBox(0.48F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(184, 123).addBox(-3.04F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.5133F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(184, 123).addBox(0.48F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(184, 123).addBox(-3.04F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.1991F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(184, 123).addBox(0.48F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(184, 123).addBox(-3.04F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.885F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(184, 123).addBox(0.48F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(184, 123).addBox(-3.04F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(184, 123).addBox(0.48F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(184, 123).addBox(-3.04F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.2566F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(184, 123).addBox(0.48F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(184, 123).addBox(-3.04F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.9425F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(184, 123).addBox(0.48F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(184, 123).addBox(-3.04F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.6283F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(184, 123).addBox(0.48F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(184, 123).addBox(-3.04F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3142F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(146, 19).addBox(-9.0F, -9.0F, 0.0F, 18.0F, 18.0F, 0.0F, N), PartPose.offsetAndRotation(3.2F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(182, 19).addBox(-9.0F, -9.0F, 0.0F, 18.0F, 18.0F, 0.0F, N), PartPose.offsetAndRotation(-3.2F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(166, 109).addBox(-1.084F, -0.9773F, -5.45F, 2.1681F, 1.9545F, 0.4F, NSWU), PartPose.offsetAndRotation(2.3427F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(166, 109).addBox(-1.084F, -0.9773F, -5.45F, 2.1681F, 1.9545F, 0.4F, NSWU), PartPose.offsetAndRotation(2.3427F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(166, 109).addBox(-1.084F, -0.9773F, -5.45F, 2.1681F, 1.9545F, 0.4F, NSWU), PartPose.offsetAndRotation(2.3427F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(166, 109).addBox(-1.084F, -0.9773F, -5.45F, 2.1681F, 1.9545F, 0.4F, NSWU), PartPose.offsetAndRotation(2.3427F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(166, 109).addBox(-1.084F, -0.9773F, -5.45F, 2.1681F, 1.9545F, 0.4F, NSWU), PartPose.offsetAndRotation(2.3427F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(166, 109).addBox(-1.084F, -0.9773F, -5.45F, 2.1681F, 1.9545F, 0.4F, NSWU), PartPose.offsetAndRotation(2.3427F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(166, 109).addBox(-1.084F, -0.9773F, -5.45F, 2.1681F, 1.9545F, 0.4F, NSWU), PartPose.offsetAndRotation(2.3427F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(166, 109).addBox(-1.084F, -0.9773F, -5.45F, 2.1681F, 1.9545F, 0.4F, NSWU), PartPose.offsetAndRotation(2.3427F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(166, 109).addBox(-1.084F, -0.9773F, -5.45F, 2.1681F, 1.9545F, 0.4F, NSWU), PartPose.offsetAndRotation(2.3427F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(166, 109).addBox(-1.084F, -0.9773F, -5.45F, 2.1681F, 1.9545F, 0.4F, NSWU), PartPose.offsetAndRotation(2.3427F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(166, 109).addBox(-1.084F, -0.9773F, -5.45F, 2.1681F, 1.9545F, 0.4F, NSWU), PartPose.offsetAndRotation(2.3427F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(166, 109).addBox(-1.084F, -0.9773F, -5.45F, 2.1681F, 1.9545F, 0.4F, NSWU), PartPose.offsetAndRotation(2.3427F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(166, 109).addBox(-1.084F, -0.9773F, -5.45F, 2.1681F, 1.9545F, 0.4F, NSWU), PartPose.offsetAndRotation(2.3427F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(166, 109).addBox(-1.084F, -0.9773F, -5.45F, 2.1681F, 1.9545F, 0.4F, NSWU), PartPose.offsetAndRotation(2.3427F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(166, 109).addBox(-1.084F, -0.9773F, -5.45F, 2.1681F, 1.9545F, 0.4F, NSWU), PartPose.offsetAndRotation(2.3427F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(166, 109).addBox(-1.084F, -0.9773F, -5.45F, 2.1681F, 1.9545F, 0.4F, NSWU), PartPose.offsetAndRotation(2.3427F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(33, 50).addBox(-5.5F, -5.5F, 0.0F, 11.0F, 11.0F, 0.0F, N), PartPose.offsetAndRotation(2.4455F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(172, 109).addBox(8.92F, -10.08F, -17.5255F, 2.16F, 2.16F, 0.48F, NWEDU), PartPose.offsetAndRotation(-14.8F, 9.0F, -10.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(211, 99).addBox(-0.38F, -0.756F, -0.756F, 0.4F, 1.512F, 1.512F, NSEDU), PartPose.offsetAndRotation(2.7255F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelRr(PartDefinition root) {
        PartDefinition wheel_rr = root.addOrReplaceChild("wheel_rr", CubeListBuilder.create(), PartPose.offset(-14.8F, 15.0F, 10.0F));
        wheel_rr.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(265, 79).addBox(-1.4255F, -2.9F, -9.0F, 2.8509F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(265, 79).addBox(-1.4255F, -2.9F, -9.0F, 2.8509F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(265, 79).addBox(-1.4255F, -2.9F, -9.0F, 2.8509F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(265, 79).addBox(-1.4255F, -2.9F, -9.0F, 2.8509F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(265, 79).addBox(-1.4255F, -2.9F, -9.0F, 2.8509F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(265, 79).addBox(-1.4255F, -2.9F, -9.0F, 2.8509F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(265, 79).addBox(-1.4255F, -2.9F, -9.0F, 2.8509F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(265, 79).addBox(-1.4255F, -2.9F, -9.0F, 2.8509F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(265, 79).addBox(-1.4255F, -2.9F, -9.0F, 2.8509F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(265, 79).addBox(-1.4255F, -2.9F, -9.0F, 2.8509F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(265, 79).addBox(-1.4255F, -2.9F, -9.0F, 2.8509F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(265, 79).addBox(-1.4255F, -2.9F, -9.0F, 2.8509F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(265, 79).addBox(-1.4255F, -2.9F, -9.0F, 2.8509F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(265, 79).addBox(-1.4255F, -2.9F, -9.0F, 2.8509F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(265, 79).addBox(-1.4255F, -2.9F, -9.0F, 2.8509F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(265, 79).addBox(-1.4255F, -2.9F, -9.0F, 2.8509F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(265, 79).addBox(-1.4255F, -2.9F, -9.0F, 2.8509F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(265, 79).addBox(-1.4255F, -2.9F, -9.0F, 2.8509F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(265, 79).addBox(-1.4255F, -2.9F, -9.0F, 2.8509F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(265, 79).addBox(-1.4255F, -2.9F, -9.0F, 2.8509F, 5.8F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(184, 123).addBox(0.48F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(184, 123).addBox(-3.04F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(298, 123).addBox(2.3955F, -2.12F, 0.4199F, 0.388F, 0.648F, 0.648F, NSEDU)
            .texOffs(298, 123).addBox(2.3955F, -1.0679F, 1.472F, 0.388F, 0.648F, 0.648F, NSEDU)
            .texOffs(298, 123).addBox(2.3955F, 0.4199F, 1.472F, 0.388F, 0.648F, 0.648F, NSEDU)
            .texOffs(298, 123).addBox(2.3955F, 1.472F, 0.4199F, 0.388F, 0.648F, 0.648F, NSEDU)
            .texOffs(298, 123).addBox(2.3955F, 1.472F, -1.0679F, 0.388F, 0.648F, 0.648F, NSEDU)
            .texOffs(298, 123).addBox(2.3955F, 0.4199F, -2.12F, 0.388F, 0.648F, 0.648F, NSEDU)
            .texOffs(298, 123).addBox(2.3955F, -1.0679F, -2.12F, 0.388F, 0.648F, 0.648F, NSEDU)
            .texOffs(298, 123).addBox(2.3955F, -2.12F, -1.0679F, 0.388F, 0.648F, 0.648F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(184, 123).addBox(0.48F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(184, 123).addBox(-3.04F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.8274F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r394", CubeListBuilder.create()
            .texOffs(184, 123).addBox(0.48F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(184, 123).addBox(-3.04F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.5133F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r395", CubeListBuilder.create()
            .texOffs(184, 123).addBox(0.48F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(184, 123).addBox(-3.04F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.1991F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r396", CubeListBuilder.create()
            .texOffs(184, 123).addBox(0.48F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(184, 123).addBox(-3.04F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.885F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r397", CubeListBuilder.create()
            .texOffs(184, 123).addBox(0.48F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(184, 123).addBox(-3.04F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r398", CubeListBuilder.create()
            .texOffs(184, 123).addBox(0.48F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(184, 123).addBox(-3.04F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.2566F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r399", CubeListBuilder.create()
            .texOffs(184, 123).addBox(0.48F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(184, 123).addBox(-3.04F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.9425F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r400", CubeListBuilder.create()
            .texOffs(184, 123).addBox(0.48F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(184, 123).addBox(-3.04F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.6283F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r401", CubeListBuilder.create()
            .texOffs(184, 123).addBox(0.48F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(184, 123).addBox(-3.04F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3142F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r402", CubeListBuilder.create()
            .texOffs(184, 123).addBox(0.48F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(184, 123).addBox(-3.04F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r403", CubeListBuilder.create()
            .texOffs(184, 123).addBox(0.48F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(184, 123).addBox(-3.04F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3142F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r404", CubeListBuilder.create()
            .texOffs(184, 123).addBox(0.48F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(184, 123).addBox(-3.04F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6283F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r405", CubeListBuilder.create()
            .texOffs(184, 123).addBox(0.48F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(184, 123).addBox(-3.04F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.9425F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r406", CubeListBuilder.create()
            .texOffs(184, 123).addBox(0.48F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(184, 123).addBox(-3.04F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.2566F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r407", CubeListBuilder.create()
            .texOffs(184, 123).addBox(0.48F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(184, 123).addBox(-3.04F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r408", CubeListBuilder.create()
            .texOffs(184, 123).addBox(0.48F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(184, 123).addBox(-3.04F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.885F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r409", CubeListBuilder.create()
            .texOffs(184, 123).addBox(0.48F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(184, 123).addBox(-3.04F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.1991F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r410", CubeListBuilder.create()
            .texOffs(184, 123).addBox(0.48F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(184, 123).addBox(-3.04F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.5133F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r411", CubeListBuilder.create()
            .texOffs(184, 123).addBox(0.48F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, NSWED)
            .texOffs(184, 123).addBox(-3.04F, -9.35F, -0.55F, 2.56F, 0.45F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.8274F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r412", CubeListBuilder.create()
            .texOffs(146, 19).addBox(-9.0F, -9.0F, 0.0F, 18.0F, 18.0F, 0.0F, N), PartPose.offsetAndRotation(-3.2F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r413", CubeListBuilder.create()
            .texOffs(182, 19).addBox(-9.0F, -9.0F, 0.0F, 18.0F, 18.0F, 0.0F, N), PartPose.offsetAndRotation(3.2F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r414", CubeListBuilder.create()
            .texOffs(166, 109).addBox(-1.0841F, -0.9773F, -5.45F, 2.1681F, 1.9545F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.3427F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r415", CubeListBuilder.create()
            .texOffs(166, 109).addBox(-1.0841F, -0.9773F, -5.45F, 2.1681F, 1.9545F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.3427F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r416", CubeListBuilder.create()
            .texOffs(166, 109).addBox(-1.0841F, -0.9773F, -5.45F, 2.1681F, 1.9545F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.3427F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r417", CubeListBuilder.create()
            .texOffs(166, 109).addBox(-1.0841F, -0.9773F, -5.45F, 2.1681F, 1.9545F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.3427F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r418", CubeListBuilder.create()
            .texOffs(166, 109).addBox(-1.0841F, -0.9773F, -5.45F, 2.1681F, 1.9545F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.3427F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r419", CubeListBuilder.create()
            .texOffs(166, 109).addBox(-1.0841F, -0.9773F, -5.45F, 2.1681F, 1.9545F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.3427F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r420", CubeListBuilder.create()
            .texOffs(166, 109).addBox(-1.0841F, -0.9773F, -5.45F, 2.1681F, 1.9545F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.3427F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r421", CubeListBuilder.create()
            .texOffs(166, 109).addBox(-1.0841F, -0.9773F, -5.45F, 2.1681F, 1.9545F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.3427F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r422", CubeListBuilder.create()
            .texOffs(166, 109).addBox(-1.0841F, -0.9773F, -5.45F, 2.1681F, 1.9545F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.3427F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r423", CubeListBuilder.create()
            .texOffs(166, 109).addBox(-1.0841F, -0.9773F, -5.45F, 2.1681F, 1.9545F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.3427F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r424", CubeListBuilder.create()
            .texOffs(166, 109).addBox(-1.0841F, -0.9773F, -5.45F, 2.1681F, 1.9545F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.3427F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r425", CubeListBuilder.create()
            .texOffs(166, 109).addBox(-1.0841F, -0.9773F, -5.45F, 2.1681F, 1.9545F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.3427F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r426", CubeListBuilder.create()
            .texOffs(166, 109).addBox(-1.0841F, -0.9773F, -5.45F, 2.1681F, 1.9545F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.3427F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r427", CubeListBuilder.create()
            .texOffs(166, 109).addBox(-1.0841F, -0.9773F, -5.45F, 2.1681F, 1.9545F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.3427F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r428", CubeListBuilder.create()
            .texOffs(166, 109).addBox(-1.0841F, -0.9773F, -5.45F, 2.1681F, 1.9545F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.3427F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r429", CubeListBuilder.create()
            .texOffs(166, 109).addBox(-1.0841F, -0.9773F, -5.45F, 2.1681F, 1.9545F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.3427F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r430", CubeListBuilder.create()
            .texOffs(33, 50).addBox(-5.5F, -5.5F, 0.0F, 11.0F, 11.0F, 0.0F, N), PartPose.offsetAndRotation(-2.4455F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r431", CubeListBuilder.create()
            .texOffs(172, 109).addBox(-1.08F, -1.08F, -2.7255F, 2.16F, 2.16F, 0.48F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r432", CubeListBuilder.create()
            .texOffs(211, 99).addBox(-0.38F, -0.756F, -0.756F, 0.4F, 1.512F, 1.512F, NSEDU), PartPose.offsetAndRotation(-2.7255F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
    }

    private static void screed(PartDefinition root) {
        PartDefinition screed = root.addOrReplaceChild("screed", CubeListBuilder.create()
            .texOffs(110, 70).addBox(7.75F, 2.8F, 4.8F, 15.65F, 1.8F, 5.4F, NEDU)
            .texOffs(196, 70).addBox(-7.75F, 2.8F, 4.8F, 15.5F, 1.8F, 5.4F, NDU)
            .texOffs(153, 70).addBox(-23.4F, 2.8F, 4.8F, 15.65F, 1.8F, 5.4F, NWDU)
            .texOffs(71, 50).addBox(8.0F, 8.0F, 10.0F, 16.0F, 2.0F, 8.0F, NSDU)
            .texOffs(119, 50).addBox(-8.0F, 8.0F, 10.0F, 16.0F, 2.0F, 8.0F, NSDU)
            .texOffs(167, 50).addBox(-24.0F, 8.0F, 10.0F, 16.0F, 2.0F, 8.0F, NSDU)
            .texOffs(348, 19).addBox(8.0F, 1.0F, 10.2F, 16.0F, 7.0F, 6.6F, NSD)
            .texOffs(72, 23).addBox(-8.0F, 1.0F, 10.2F, 16.0F, 7.0F, 6.6F, NSD)
            .texOffs(0, 29).addBox(-24.0F, 1.0F, 10.2F, 16.0F, 7.0F, 6.6F, NSD)
            .texOffs(132, 103).addBox(8.0F, 3.2F, 16.7F, 15.8F, 2.2F, 0.4F, SDU)
            .texOffs(165, 103).addBox(-8.0F, 3.2F, 16.7F, 16.0F, 2.2F, 0.4F, SDU)
            .texOffs(198, 105).addBox(-23.8F, 3.2F, 16.7F, 15.8F, 2.2F, 0.4F, SDU)
            .texOffs(110, 78).addBox(8.0F, -0.2F, 16.0F, 16.0F, 1.2F, 5.4F, NSEDU)
            .texOffs(153, 78).addBox(-8.0F, -0.2F, 16.0F, 16.0F, 1.2F, 5.4F, NSDU)
            .texOffs(196, 78).addBox(-24.0F, -0.2F, 16.0F, 16.0F, 1.2F, 5.4F, NSWDU)
            .texOffs(238, 70).addBox(12.0F, -1.4F, 10.8F, 6.0F, 2.4F, 4.8F, NSWED)
            .texOffs(388, 71).addBox(-3.0F, -1.4F, 10.8F, 6.0F, 2.4F, 4.8F, NSWED)
            .texOffs(410, 71).addBox(-18.0F, -1.4F, 10.8F, 6.0F, 2.4F, 4.8F, NSWED), PartPose.offset(0.0F, 14.0F, 18.0F));
        screed.addOrReplaceChild("r433", CubeListBuilder.create()
            .texOffs(383, 85).addBox(-4.0F, -10.0F, -20.2F, 17.0F, 3.0F, 1.8F, NSWDU)
            .texOffs(20, 86).addBox(13.0F, -10.0F, -20.2F, 17.0F, 3.0F, 1.8F, NSEDU)
            .texOffs(384, 47).addBox(25.6F, -11.0F, -25.0F, 11.8F, 11.0F, 1.0F, CubeDeformation.NONE)
            .texOffs(342, 95).addBox(27.0F, -9.8F, -25.1F, 9.0F, 3.4F, 0.25F, N)
            .texOffs(58, 86).addBox(-4.0F, -10.0F, 18.4F, 17.0F, 3.0F, 1.8F, NSWDU)
            .texOffs(421, 89).addBox(13.0F, -10.0F, 18.4F, 17.0F, 3.0F, 1.8F, NSEDU)
            .texOffs(410, 49).addBox(25.6F, -11.0F, 24.0F, 11.8F, 11.0F, 1.0F, CubeDeformation.NONE)
            .texOffs(361, 98).addBox(27.0F, -9.8F, 24.9F, 9.0F, 3.4F, 0.25F, SWEDU), PartPose.offsetAndRotation(0.0F, 10.0F, -18.0F, 0.0F, -1.5708F, 0.0F));
        screed.addOrReplaceChild("r434", CubeListBuilder.create()
            .texOffs(421, 108).addBox(-1.7F, -1.6F, -0.5199F, 3.4F, 1.6F, 1.0397F, D), PartPose.offsetAndRotation(19.3F, 1.5F, -20.6F, -2.8274F, 0.0F, 3.1416F));
        screed.addOrReplaceChild("r435", CubeListBuilder.create()
            .texOffs(430, 108).addBox(-1.7F, -1.6F, -0.5199F, 3.4F, 1.6F, 1.0397F, D), PartPose.offsetAndRotation(19.3F, 1.5F, -20.6F, -2.1991F, 0.0F, 3.1416F));
        screed.addOrReplaceChild("r436", CubeListBuilder.create()
            .texOffs(439, 108).addBox(-1.7F, -1.6F, -0.5199F, 3.4F, 1.6F, 1.0397F, D), PartPose.offsetAndRotation(19.3F, 1.5F, -20.6F, -1.5708F, 0.0F, 3.1416F));
        screed.addOrReplaceChild("r437", CubeListBuilder.create()
            .texOffs(448, 108).addBox(-1.7F, -1.6F, -0.5199F, 3.4F, 1.6F, 1.0397F, D), PartPose.offsetAndRotation(19.3F, 1.5F, -20.6F, -0.9425F, 0.0F, 3.1416F));
        screed.addOrReplaceChild("r438", CubeListBuilder.create()
            .texOffs(457, 108).addBox(-1.7F, -1.6F, -0.5199F, 3.4F, 1.6F, 1.0397F, D), PartPose.offsetAndRotation(19.3F, 1.5F, -20.6F, -0.3142F, 0.0F, 3.1416F));
        screed.addOrReplaceChild("r439", CubeListBuilder.create()
            .texOffs(466, 108).addBox(-1.7F, -1.6F, -0.5199F, 3.4F, 1.6F, 1.0397F, D), PartPose.offsetAndRotation(19.3F, 1.5F, -20.6F, 0.3142F, 0.0F, -3.1416F));
        screed.addOrReplaceChild("r440", CubeListBuilder.create()
            .texOffs(475, 108).addBox(-1.7F, -1.6F, -0.5199F, 3.4F, 1.6F, 1.0397F, D), PartPose.offsetAndRotation(19.3F, 1.5F, -20.6F, 0.9425F, 0.0F, -3.1416F));
        screed.addOrReplaceChild("r441", CubeListBuilder.create()
            .texOffs(484, 108).addBox(-1.7F, -1.6F, -0.5199F, 3.4F, 1.6F, 1.0397F, D), PartPose.offsetAndRotation(19.3F, 1.5F, -20.6F, 1.5708F, 0.0F, -3.1416F));
        screed.addOrReplaceChild("r442", CubeListBuilder.create()
            .texOffs(493, 108).addBox(-1.7F, -1.6F, -0.5199F, 3.4F, 1.6F, 1.0397F, D), PartPose.offsetAndRotation(19.3F, 1.5F, -20.6F, 2.1991F, 0.0F, -3.1416F));
        screed.addOrReplaceChild("r443", CubeListBuilder.create()
            .texOffs(502, 108).addBox(-1.7F, -1.6F, -0.5199F, 3.4F, 1.6F, 1.0397F, D), PartPose.offsetAndRotation(19.3F, 1.5F, -20.6F, 2.8274F, 0.0F, -3.1416F));
        screed.addOrReplaceChild("r444", CubeListBuilder.create()
            .texOffs(183, 99).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(17.6F, 1.5F, -20.6F, 0.0F, 1.5708F, 0.0F));
        screed.addOrReplaceChild("r445", CubeListBuilder.create()
            .texOffs(190, 99).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(21.0F, 1.5F, -20.6F, 0.0F, -1.5708F, 0.0F));
        screed.addOrReplaceChild("r446", CubeListBuilder.create()
            .texOffs(123, 99).addBox(6.6F, -32.8F, -14.6F, 2.8F, 2.8F, 1.0F, CubeDeformation.NONE)
            .texOffs(131, 99).addBox(18.6F, -32.8F, -14.6F, 2.8F, 2.8F, 1.0F, CubeDeformation.NONE)
            .texOffs(139, 99).addBox(-9.4F, -32.8F, -14.6F, 2.8F, 2.8F, 1.0F, CubeDeformation.NONE)
            .texOffs(147, 99).addBox(-21.4F, -32.8F, -14.6F, 2.8F, 2.8F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 10.0F, -18.0F, -1.5708F, 0.0F, 0.0F));
        screed.addOrReplaceChild("r447", CubeListBuilder.create()
            .texOffs(0, 109).addBox(-1.7F, -1.6F, -0.5199F, 3.4F, 1.6F, 1.0397F, D), PartPose.offsetAndRotation(-19.3F, 1.5F, -20.6F, -2.8274F, 0.0F, 3.1416F));
        screed.addOrReplaceChild("r448", CubeListBuilder.create()
            .texOffs(9, 109).addBox(-1.7F, -1.6F, -0.5199F, 3.4F, 1.6F, 1.0397F, D), PartPose.offsetAndRotation(-19.3F, 1.5F, -20.6F, -2.1991F, 0.0F, 3.1416F));
        screed.addOrReplaceChild("r449", CubeListBuilder.create()
            .texOffs(18, 109).addBox(-1.7F, -1.6F, -0.5199F, 3.4F, 1.6F, 1.0397F, D), PartPose.offsetAndRotation(-19.3F, 1.5F, -20.6F, -1.5708F, 0.0F, 3.1416F));
        screed.addOrReplaceChild("r450", CubeListBuilder.create()
            .texOffs(27, 109).addBox(-1.7F, -1.6F, -0.5199F, 3.4F, 1.6F, 1.0397F, D), PartPose.offsetAndRotation(-19.3F, 1.5F, -20.6F, -0.9425F, 0.0F, 3.1416F));
        screed.addOrReplaceChild("r451", CubeListBuilder.create()
            .texOffs(36, 109).addBox(-1.7F, -1.6F, -0.5199F, 3.4F, 1.6F, 1.0397F, D), PartPose.offsetAndRotation(-19.3F, 1.5F, -20.6F, -0.3142F, 0.0F, 3.1416F));
        screed.addOrReplaceChild("r452", CubeListBuilder.create()
            .texOffs(45, 109).addBox(-1.7F, -1.6F, -0.5199F, 3.4F, 1.6F, 1.0397F, D), PartPose.offsetAndRotation(-19.3F, 1.5F, -20.6F, 0.3142F, 0.0F, -3.1416F));
        screed.addOrReplaceChild("r453", CubeListBuilder.create()
            .texOffs(54, 109).addBox(-1.7F, -1.6F, -0.5199F, 3.4F, 1.6F, 1.0397F, D), PartPose.offsetAndRotation(-19.3F, 1.5F, -20.6F, 0.9425F, 0.0F, -3.1416F));
        screed.addOrReplaceChild("r454", CubeListBuilder.create()
            .texOffs(63, 109).addBox(-1.7F, -1.6F, -0.5199F, 3.4F, 1.6F, 1.0397F, D), PartPose.offsetAndRotation(-19.3F, 1.5F, -20.6F, 1.5708F, 0.0F, -3.1416F));
        screed.addOrReplaceChild("r455", CubeListBuilder.create()
            .texOffs(72, 109).addBox(-1.7F, -1.6F, -0.5199F, 3.4F, 1.6F, 1.0397F, D), PartPose.offsetAndRotation(-19.3F, 1.5F, -20.6F, 2.1991F, 0.0F, -3.1416F));
        screed.addOrReplaceChild("r456", CubeListBuilder.create()
            .texOffs(81, 109).addBox(-1.7F, -1.6F, -0.5199F, 3.4F, 1.6F, 1.0397F, D), PartPose.offsetAndRotation(-19.3F, 1.5F, -20.6F, 2.8274F, 0.0F, -3.1416F));
        screed.addOrReplaceChild("r457", CubeListBuilder.create()
            .texOffs(197, 99).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(-17.6F, 1.5F, -20.6F, 0.0F, -1.5708F, 0.0F));
        screed.addOrReplaceChild("r458", CubeListBuilder.create()
            .texOffs(204, 99).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(-21.0F, 1.5F, -20.6F, 0.0F, 1.5708F, 0.0F));
        screed.addOrReplaceChild("r459", CubeListBuilder.create()
            .texOffs(301, 123).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(22.4F, 6.2F, 7.6F, 0.0F, -1.5708F, 0.0F));
        screed.addOrReplaceChild("r460", CubeListBuilder.create()
            .texOffs(304, 123).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-22.4F, 6.2F, 7.6F, 0.0F, 1.5708F, 0.0F));
        screed.addOrReplaceChild("r461", CubeListBuilder.create()
            .texOffs(122, 109).addBox(-1.6F, -1.15F, -0.25F, 3.2F, 2.3F, 0.5F, NSWU), PartPose.offsetAndRotation(21.6F, 4.55F, 7.6F, 0.2443F, -1.5708F, 0.0F));
        screed.addOrReplaceChild("r462", CubeListBuilder.create()
            .texOffs(122, 109).addBox(-1.6F, -1.15F, -0.25F, 3.2F, 2.3F, 0.5F, NSEU), PartPose.offsetAndRotation(19.872F, 5.375F, 9.0289F, -1.3265F, -0.5236F, 1.5708F));
        screed.addOrReplaceChild("r463", CubeListBuilder.create()
            .texOffs(122, 109).addBox(-1.6F, -1.15F, -0.25F, 3.2F, 2.3F, 0.5F, NSEDU), PartPose.offsetAndRotation(18.144F, 7.025F, 9.0289F, -1.3265F, 0.5236F, 1.5708F));
        screed.addOrReplaceChild("r464", CubeListBuilder.create()
            .texOffs(122, 109).addBox(-1.6F, -1.15F, -0.25F, 3.2F, 2.3F, 0.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(16.416F, 7.85F, 7.6F, -2.8972F, 1.5708F, 0.0F));
        screed.addOrReplaceChild("r465", CubeListBuilder.create()
            .texOffs(122, 109).addBox(-1.6F, -1.15F, -0.25F, 3.2F, 2.3F, 0.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.688F, 7.025F, 6.1711F, 1.8151F, 0.5236F, -1.5708F));
        screed.addOrReplaceChild("r466", CubeListBuilder.create()
            .texOffs(122, 109).addBox(-1.6F, -1.15F, -0.25F, 3.2F, 2.3F, 0.5F, NSWDU), PartPose.offsetAndRotation(12.96F, 5.375F, 6.1711F, 1.8151F, -0.5236F, -1.5708F));
        screed.addOrReplaceChild("r467", CubeListBuilder.create()
            .texOffs(122, 109).addBox(-1.6F, -1.15F, -0.25F, 3.2F, 2.3F, 0.5F, NSWU), PartPose.offsetAndRotation(11.232F, 4.55F, 7.6F, 0.2443F, -1.5708F, 0.0F));
        screed.addOrReplaceChild("r468", CubeListBuilder.create()
            .texOffs(122, 109).addBox(-1.6F, -1.15F, -0.25F, 3.2F, 2.3F, 0.5F, NSEU), PartPose.offsetAndRotation(9.504F, 5.375F, 9.0289F, -1.3265F, -0.5236F, 1.5708F));
        screed.addOrReplaceChild("r469", CubeListBuilder.create()
            .texOffs(122, 109).addBox(-1.6F, -1.15F, -0.25F, 3.2F, 2.3F, 0.5F, NSEDU), PartPose.offsetAndRotation(7.776F, 7.025F, 9.0289F, -1.3265F, 0.5236F, 1.5708F));
        screed.addOrReplaceChild("r470", CubeListBuilder.create()
            .texOffs(122, 109).addBox(-1.6F, -1.15F, -0.25F, 3.2F, 2.3F, 0.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(6.048F, 7.85F, 7.6F, -2.8972F, 1.5708F, 0.0F));
        screed.addOrReplaceChild("r471", CubeListBuilder.create()
            .texOffs(122, 109).addBox(-1.6F, -1.15F, -0.25F, 3.2F, 2.3F, 0.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(4.32F, 7.025F, 6.1711F, 1.8151F, 0.5236F, -1.5708F));
        screed.addOrReplaceChild("r472", CubeListBuilder.create()
            .texOffs(122, 109).addBox(-1.6F, -1.15F, -0.25F, 3.2F, 2.3F, 0.5F, NSWDU), PartPose.offsetAndRotation(2.592F, 5.375F, 6.1711F, 1.8151F, -0.5236F, -1.5708F));
        screed.addOrReplaceChild("r473", CubeListBuilder.create()
            .texOffs(122, 109).addBox(-1.6F, -1.15F, -0.25F, 3.2F, 2.3F, 0.5F, NSWU), PartPose.offsetAndRotation(0.864F, 4.55F, 7.6F, 0.2443F, -1.5708F, 0.0F));
        screed.addOrReplaceChild("r474", CubeListBuilder.create()
            .texOffs(122, 109).addBox(-1.6F, -1.15F, -0.25F, 3.2F, 2.3F, 0.5F, NSWDU), PartPose.offsetAndRotation(-0.864F, 5.375F, 6.1711F, 1.3265F, -0.5236F, -1.5708F));
        screed.addOrReplaceChild("r475", CubeListBuilder.create()
            .texOffs(122, 109).addBox(-1.6F, -1.15F, -0.25F, 3.2F, 2.3F, 0.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(-2.592F, 7.025F, 6.1711F, 1.3265F, 0.5236F, -1.5708F));
        screed.addOrReplaceChild("r476", CubeListBuilder.create()
            .texOffs(122, 109).addBox(-1.6F, -1.15F, -0.25F, 3.2F, 2.3F, 0.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(-4.32F, 7.85F, 7.6F, 2.8972F, 1.5708F, 0.0F));
        screed.addOrReplaceChild("r477", CubeListBuilder.create()
            .texOffs(122, 109).addBox(-1.6F, -1.15F, -0.25F, 3.2F, 2.3F, 0.5F, NSEDU), PartPose.offsetAndRotation(-6.048F, 7.025F, 9.0289F, -1.8151F, 0.5236F, 1.5708F));
        screed.addOrReplaceChild("r478", CubeListBuilder.create()
            .texOffs(122, 109).addBox(-1.6F, -1.15F, -0.25F, 3.2F, 2.3F, 0.5F, NSEU), PartPose.offsetAndRotation(-7.776F, 5.375F, 9.0289F, -1.8151F, -0.5236F, 1.5708F));
        screed.addOrReplaceChild("r479", CubeListBuilder.create()
            .texOffs(122, 109).addBox(-1.6F, -1.15F, -0.25F, 3.2F, 2.3F, 0.5F, NSWU), PartPose.offsetAndRotation(-9.504F, 4.55F, 7.6F, -0.2443F, -1.5708F, 0.0F));
        screed.addOrReplaceChild("r480", CubeListBuilder.create()
            .texOffs(122, 109).addBox(-1.6F, -1.15F, -0.25F, 3.2F, 2.3F, 0.5F, NSWDU), PartPose.offsetAndRotation(-11.232F, 5.375F, 6.1711F, 1.3265F, -0.5236F, -1.5708F));
        screed.addOrReplaceChild("r481", CubeListBuilder.create()
            .texOffs(122, 109).addBox(-1.6F, -1.15F, -0.25F, 3.2F, 2.3F, 0.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(-12.96F, 7.025F, 6.1711F, 1.3265F, 0.5236F, -1.5708F));
        screed.addOrReplaceChild("r482", CubeListBuilder.create()
            .texOffs(122, 109).addBox(-1.6F, -1.15F, -0.25F, 3.2F, 2.3F, 0.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.688F, 7.85F, 7.6F, 2.8972F, 1.5708F, 0.0F));
        screed.addOrReplaceChild("r483", CubeListBuilder.create()
            .texOffs(122, 109).addBox(-1.6F, -1.15F, -0.25F, 3.2F, 2.3F, 0.5F, NSEDU), PartPose.offsetAndRotation(-16.416F, 7.025F, 9.0289F, -1.8151F, 0.5236F, 1.5708F));
        screed.addOrReplaceChild("r484", CubeListBuilder.create()
            .texOffs(122, 109).addBox(-1.6F, -1.15F, -0.25F, 3.2F, 2.3F, 0.5F, NSEU), PartPose.offsetAndRotation(-18.144F, 5.375F, 9.0289F, -1.8151F, -0.5236F, 1.5708F));
        screed.addOrReplaceChild("r485", CubeListBuilder.create()
            .texOffs(122, 109).addBox(-1.6F, -1.15F, -0.25F, 3.2F, 2.3F, 0.5F, NSWU), PartPose.offsetAndRotation(-19.872F, 4.55F, 7.6F, -0.2443F, -1.5708F, 0.0F));
        screed.addOrReplaceChild("r486", CubeListBuilder.create()
            .texOffs(122, 109).addBox(-1.6F, -1.15F, -0.25F, 3.2F, 2.3F, 0.5F, NSWDU), PartPose.offsetAndRotation(-21.6F, 5.375F, 6.1711F, 1.3265F, -0.5236F, -1.5708F));
        PartDefinition screed_detail = screed.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(253, 111).addBox(-23.8F, -4.6F, 20.2F, 47.6F, 0.8F, 0.8F, CubeDeformation.NONE)
            .texOffs(350, 111).addBox(-23.8F, -8.8F, 20.2F, 47.6F, 0.8F, 0.8F, CubeDeformation.NONE)
            .texOffs(507, 121).addBox(14.0F, -0.8F, 15.5F, 2.0F, 1.0F, 0.3F, SWED)
            .texOffs(237, 123).addBox(-1.0F, -0.8F, 15.5F, 2.0F, 1.0F, 0.3F, SWED)
            .texOffs(242, 123).addBox(-16.0F, -0.8F, 15.5F, 2.0F, 1.0F, 0.3F, SWED), PartPose.ZERO);
        screed_detail.addOrReplaceChild("r487", CubeListBuilder.create()
            .texOffs(0, 116).addBox(0.0F, -9.2F, -20.4F, 14.0F, 1.4F, 0.35F, NWDU)
            .texOffs(29, 116).addBox(14.0F, -9.2F, -20.4F, 14.0F, 1.4F, 0.35F, NEDU)
            .texOffs(58, 116).addBox(0.0F, -9.2F, 20.0F, 14.0F, 1.4F, 0.35F, SWDU)
            .texOffs(87, 116).addBox(14.0F, -9.2F, 20.0F, 14.0F, 1.4F, 0.35F, SEDU), PartPose.offsetAndRotation(0.0F, 10.0F, -18.0F, 0.0F, -1.5708F, 0.0F));
        screed_detail.addOrReplaceChild("r488", CubeListBuilder.create()
            .texOffs(267, 121).addBox(-2.5F, -1.0F, -0.4142F, 5.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(8.0F, -1.5F, 13.4F, -1.1781F, 0.0F, 1.5708F));
        screed_detail.addOrReplaceChild("r489", CubeListBuilder.create()
            .texOffs(279, 121).addBox(-2.5F, -1.0F, -0.4142F, 5.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(8.0F, -1.5F, 13.4F, -0.3927F, 0.0F, 1.5708F));
        screed_detail.addOrReplaceChild("r490", CubeListBuilder.create()
            .texOffs(291, 121).addBox(-2.5F, -1.0F, -0.4142F, 5.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(8.0F, -1.5F, 13.4F, 0.3927F, 0.0F, 1.5708F));
        screed_detail.addOrReplaceChild("r491", CubeListBuilder.create()
            .texOffs(303, 121).addBox(-2.5F, -1.0F, -0.4142F, 5.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(8.0F, -1.5F, 13.4F, 1.1781F, 0.0F, 1.5708F));
        screed_detail.addOrReplaceChild("r492", CubeListBuilder.create()
            .texOffs(315, 121).addBox(-2.5F, -1.0F, -0.4142F, 5.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(8.0F, -1.5F, 13.4F, 1.9635F, 0.0F, 1.5708F));
        screed_detail.addOrReplaceChild("r493", CubeListBuilder.create()
            .texOffs(327, 121).addBox(-2.5F, -1.0F, -0.4142F, 5.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(8.0F, -1.5F, 13.4F, 2.7489F, 0.0F, 1.5708F));
        screed_detail.addOrReplaceChild("r494", CubeListBuilder.create()
            .texOffs(339, 121).addBox(-2.5F, -1.0F, -0.4142F, 5.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(8.0F, -1.5F, 13.4F, -2.7489F, 0.0F, 1.5708F));
        screed_detail.addOrReplaceChild("r495", CubeListBuilder.create()
            .texOffs(351, 121).addBox(-2.5F, -1.0F, -0.4142F, 5.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(8.0F, -1.5F, 13.4F, -1.9635F, 0.0F, 1.5708F));
        screed_detail.addOrReplaceChild("r496", CubeListBuilder.create()
            .texOffs(363, 121).addBox(-2.5F, -1.0F, -0.4142F, 5.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(20.0F, -1.5F, 13.4F, -1.1781F, 0.0F, 1.5708F));
        screed_detail.addOrReplaceChild("r497", CubeListBuilder.create()
            .texOffs(375, 121).addBox(-2.5F, -1.0F, -0.4142F, 5.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(20.0F, -1.5F, 13.4F, -0.3927F, 0.0F, 1.5708F));
        screed_detail.addOrReplaceChild("r498", CubeListBuilder.create()
            .texOffs(387, 121).addBox(-2.5F, -1.0F, -0.4142F, 5.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(20.0F, -1.5F, 13.4F, 0.3927F, 0.0F, 1.5708F));
        screed_detail.addOrReplaceChild("r499", CubeListBuilder.create()
            .texOffs(399, 121).addBox(-2.5F, -1.0F, -0.4142F, 5.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(20.0F, -1.5F, 13.4F, 1.1781F, 0.0F, 1.5708F));
        screed_detail.addOrReplaceChild("r500", CubeListBuilder.create()
            .texOffs(411, 121).addBox(-2.5F, -1.0F, -0.4142F, 5.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(20.0F, -1.5F, 13.4F, 1.9635F, 0.0F, 1.5708F));
        screed_detail.addOrReplaceChild("r501", CubeListBuilder.create()
            .texOffs(423, 121).addBox(-2.5F, -1.0F, -0.4142F, 5.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(20.0F, -1.5F, 13.4F, 2.7489F, 0.0F, 1.5708F));
        screed_detail.addOrReplaceChild("r502", CubeListBuilder.create()
            .texOffs(435, 121).addBox(-2.5F, -1.0F, -0.4142F, 5.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(20.0F, -1.5F, 13.4F, -2.7489F, 0.0F, 1.5708F));
        screed_detail.addOrReplaceChild("r503", CubeListBuilder.create()
            .texOffs(447, 121).addBox(-2.5F, -1.0F, -0.4142F, 5.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(20.0F, -1.5F, 13.4F, -1.9635F, 0.0F, 1.5708F));
        screed_detail.addOrReplaceChild("r504", CubeListBuilder.create()
            .texOffs(171, 121).addBox(-4.0F, -0.4F, -0.4F, 8.0F, 0.8F, 0.8F, NSEDU), PartPose.offsetAndRotation(12.0F, -4.4F, 20.6F, -1.5708F, 0.0F, 1.5708F));
        screed_detail.addOrReplaceChild("r505", CubeListBuilder.create()
            .texOffs(189, 121).addBox(-4.0F, -0.4F, -0.4F, 8.0F, 0.8F, 0.8F, NSEDU), PartPose.offsetAndRotation(23.4F, -4.4F, 20.6F, -1.5708F, 0.0F, 1.5708F));
        screed_detail.addOrReplaceChild("r506", CubeListBuilder.create()
            .texOffs(459, 121).addBox(-2.5F, -1.0F, -0.4142F, 5.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-8.0F, -1.5F, 13.4F, -1.1781F, 0.0F, 1.5708F));
        screed_detail.addOrReplaceChild("r507", CubeListBuilder.create()
            .texOffs(471, 121).addBox(-2.5F, -1.0F, -0.4142F, 5.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-8.0F, -1.5F, 13.4F, -0.3927F, 0.0F, 1.5708F));
        screed_detail.addOrReplaceChild("r508", CubeListBuilder.create()
            .texOffs(483, 121).addBox(-2.5F, -1.0F, -0.4142F, 5.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-8.0F, -1.5F, 13.4F, 0.3927F, 0.0F, 1.5708F));
        screed_detail.addOrReplaceChild("r509", CubeListBuilder.create()
            .texOffs(495, 121).addBox(-2.5F, -1.0F, -0.4142F, 5.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-8.0F, -1.5F, 13.4F, 1.1781F, 0.0F, 1.5708F));
        screed_detail.addOrReplaceChild("r510", CubeListBuilder.create()
            .texOffs(0, 122).addBox(-2.5F, -1.0F, -0.4142F, 5.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-8.0F, -1.5F, 13.4F, 1.9635F, 0.0F, 1.5708F));
        screed_detail.addOrReplaceChild("r511", CubeListBuilder.create()
            .texOffs(12, 122).addBox(-2.5F, -1.0F, -0.4142F, 5.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-8.0F, -1.5F, 13.4F, 2.7489F, 0.0F, 1.5708F));
        screed_detail.addOrReplaceChild("r512", CubeListBuilder.create()
            .texOffs(24, 122).addBox(-2.5F, -1.0F, -0.4142F, 5.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-8.0F, -1.5F, 13.4F, -2.7489F, 0.0F, 1.5708F));
        screed_detail.addOrReplaceChild("r513", CubeListBuilder.create()
            .texOffs(36, 122).addBox(-2.5F, -1.0F, -0.4142F, 5.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-8.0F, -1.5F, 13.4F, -1.9635F, 0.0F, 1.5708F));
        screed_detail.addOrReplaceChild("r514", CubeListBuilder.create()
            .texOffs(48, 122).addBox(-2.5F, -1.0F, -0.4142F, 5.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-20.0F, -1.5F, 13.4F, -1.1781F, 0.0F, 1.5708F));
        screed_detail.addOrReplaceChild("r515", CubeListBuilder.create()
            .texOffs(60, 122).addBox(-2.5F, -1.0F, -0.4142F, 5.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-20.0F, -1.5F, 13.4F, -0.3927F, 0.0F, 1.5708F));
        screed_detail.addOrReplaceChild("r516", CubeListBuilder.create()
            .texOffs(72, 122).addBox(-2.5F, -1.0F, -0.4142F, 5.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-20.0F, -1.5F, 13.4F, 0.3927F, 0.0F, 1.5708F));
        screed_detail.addOrReplaceChild("r517", CubeListBuilder.create()
            .texOffs(84, 122).addBox(-2.5F, -1.0F, -0.4142F, 5.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-20.0F, -1.5F, 13.4F, 1.1781F, 0.0F, 1.5708F));
        screed_detail.addOrReplaceChild("r518", CubeListBuilder.create()
            .texOffs(96, 122).addBox(-2.5F, -1.0F, -0.4142F, 5.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-20.0F, -1.5F, 13.4F, 1.9635F, 0.0F, 1.5708F));
        screed_detail.addOrReplaceChild("r519", CubeListBuilder.create()
            .texOffs(108, 122).addBox(-2.5F, -1.0F, -0.4142F, 5.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-20.0F, -1.5F, 13.4F, 2.7489F, 0.0F, 1.5708F));
        screed_detail.addOrReplaceChild("r520", CubeListBuilder.create()
            .texOffs(120, 122).addBox(-2.5F, -1.0F, -0.4142F, 5.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-20.0F, -1.5F, 13.4F, -2.7489F, 0.0F, 1.5708F));
        screed_detail.addOrReplaceChild("r521", CubeListBuilder.create()
            .texOffs(132, 122).addBox(-2.5F, -1.0F, -0.4142F, 5.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-20.0F, -1.5F, 13.4F, -1.9635F, 0.0F, 1.5708F));
        screed_detail.addOrReplaceChild("r522", CubeListBuilder.create()
            .texOffs(207, 121).addBox(-4.0F, -0.4F, -0.4F, 8.0F, 0.8F, 0.8F, NSEDU), PartPose.offsetAndRotation(-12.0F, -4.4F, 20.6F, -1.5708F, 0.0F, 1.5708F));
        screed_detail.addOrReplaceChild("r523", CubeListBuilder.create()
            .texOffs(225, 121).addBox(-4.0F, -0.4F, -0.4F, 8.0F, 0.8F, 0.8F, NSEDU), PartPose.offsetAndRotation(-23.4F, -4.4F, 20.6F, -1.5708F, 0.0F, 1.5708F));
        screed_detail.addOrReplaceChild("r524", CubeListBuilder.create()
            .texOffs(0, 112).addBox(-22.4F, -0.7F, -0.2899F, 44.8F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(0.0F, 6.2F, 7.6F, -2.7489F, 0.0F, 3.1416F));
        screed_detail.addOrReplaceChild("r525", CubeListBuilder.create()
            .texOffs(253, 113).addBox(-22.4F, -0.7F, -0.2899F, 44.8F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(0.0F, 6.2F, 7.6F, -1.1781F, 0.0F, 3.1416F));
        screed_detail.addOrReplaceChild("r526", CubeListBuilder.create()
            .texOffs(344, 113).addBox(-22.4F, -0.7F, -0.2899F, 44.8F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(0.0F, 6.2F, 7.6F, -0.3927F, 0.0F, 3.1416F));
        screed_detail.addOrReplaceChild("r527", CubeListBuilder.create()
            .texOffs(0, 114).addBox(-22.4F, -0.7F, -0.2899F, 44.8F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(0.0F, 6.2F, 7.6F, 0.3927F, 0.0F, -3.1416F));
        screed_detail.addOrReplaceChild("r528", CubeListBuilder.create()
            .texOffs(91, 114).addBox(-22.4F, -0.7F, -0.2899F, 44.8F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(0.0F, 6.2F, 7.6F, 1.1781F, 0.0F, -3.1416F));
        screed_detail.addOrReplaceChild("r529", CubeListBuilder.create()
            .texOffs(182, 115).addBox(-22.4F, -0.7F, -0.2899F, 44.8F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(0.0F, 6.2F, 7.6F, 1.9635F, 0.0F, -3.1416F));
        screed_detail.addOrReplaceChild("r530", CubeListBuilder.create()
            .texOffs(273, 115).addBox(-22.4F, -0.7F, -0.2899F, 44.8F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(0.0F, 6.2F, 7.6F, 2.7489F, 0.0F, -3.1416F));
    }
}
