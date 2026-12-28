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
 * Crane: the same model as {@code blockbench/crane.bbmodel}. Both are written, with the texture
 * {@code textures/entity/car/crane.png}, by {@code tools/models/build.py crane}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link CarModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class CraneModel {
    private static final Set<Direction> D = EnumSet.of(Direction.DOWN);
    private static final Set<Direction> N = EnumSet.of(Direction.NORTH);
    private static final Set<Direction> NDU = EnumSet.of(Direction.NORTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NEDU = EnumSet.of(Direction.NORTH, Direction.EAST, Direction.DOWN, Direction.UP);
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
    private static final Set<Direction> NWDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWED = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NWEDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWEU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> SEDU = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWE = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> SWEDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> WDU = EnumSet.of(Direction.WEST, Direction.DOWN, Direction.UP);

    private CraneModel() {
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        under(root);
        underPaint(root);
        outriggerL(root);
        jackL(root);
        outriggerR(root);
        jackR(root);
        wheelFl(root);
        wheelFr(root);
        wheelRl(root);
        wheelRr(root);
        trim(root);
        body(root);
        lights(root);
        beaconA(root);
        beaconB(root);
        boom(root);
        boomPaint(root);
        fly1(root);
        fly1Paint(root);
        fly2(root);
        fly2Paint(root);
        fly3(root);
        cylA(root);
        rodA(root);
        cable(root);
        hook(root);
        return LayerDefinition.create(mesh, 512, 512);
    }

    private static void under(PartDefinition root) {
        PartDefinition under = root.addOrReplaceChild("under", CubeListBuilder.create()
            .texOffs(160, 149).addBox(0.0F, -14.4F, -30.6F, 14.0F, 4.8F, 5.2F, NSEDU)
            .texOffs(0, 160).addBox(-14.0F, -14.4F, -30.6F, 14.0F, 4.8F, 5.2F, NSWDU)
            .texOffs(460, 89).addBox(-3.4F, -16.0F, -31.6F, 6.8F, 8.2F, 7.2F, NSWEU)
            .texOffs(102, 160).addBox(0.0F, -14.4F, 25.4F, 14.0F, 4.8F, 5.2F, NSEDU)
            .texOffs(141, 160).addBox(-14.0F, -14.4F, 25.4F, 14.0F, 4.8F, 5.2F, NSWDU)
            .texOffs(87, 90).addBox(-3.4F, -16.0F, 24.4F, 6.8F, 8.2F, 7.2F, NSWEU)
            .texOffs(44, 180).addBox(0.0F, -13.0F, -43.0F, 19.0F, 1.0F, 5.2F, NSEDU)
            .texOffs(44, 187).addBox(-19.0F, -13.0F, -43.0F, 19.0F, 1.0F, 5.2F, NSWDU)
            .texOffs(93, 187).addBox(0.0F, -17.6F, -43.0F, 19.0F, 1.0F, 5.2F, NSEDU)
            .texOffs(142, 187).addBox(-19.0F, -17.6F, -43.0F, 19.0F, 1.0F, 5.2F, NSWDU)
            .texOffs(302, 200).addBox(0.0F, -17.0F, -43.0F, 19.0F, 4.4F, 0.9F, NSE)
            .texOffs(342, 200).addBox(-19.0F, -17.0F, -43.0F, 19.0F, 4.4F, 0.9F, NSW)
            .texOffs(382, 200).addBox(0.0F, -17.0F, -38.7F, 19.0F, 4.4F, 0.9F, NSE)
            .texOffs(422, 200).addBox(-19.0F, -17.0F, -38.7F, 19.0F, 4.4F, 0.9F, NSW)
            .texOffs(191, 187).addBox(0.0F, -13.0F, 38.8F, 19.0F, 1.0F, 5.2F, NSEDU)
            .texOffs(240, 187).addBox(-19.0F, -13.0F, 38.8F, 19.0F, 1.0F, 5.2F, NSWDU)
            .texOffs(289, 187).addBox(0.0F, -17.6F, 38.8F, 19.0F, 1.0F, 5.2F, NSEDU)
            .texOffs(338, 187).addBox(-19.0F, -17.6F, 38.8F, 19.0F, 1.0F, 5.2F, NSWDU)
            .texOffs(462, 200).addBox(0.0F, -17.0F, 38.8F, 19.0F, 4.4F, 0.9F, NSE)
            .texOffs(0, 201).addBox(-19.0F, -17.0F, 38.8F, 19.0F, 4.4F, 0.9F, NSW)
            .texOffs(40, 201).addBox(0.0F, -17.0F, 43.1F, 19.0F, 4.4F, 0.9F, NSE)
            .texOffs(80, 201).addBox(-19.0F, -17.0F, 43.1F, 19.0F, 4.4F, 0.9F, NSW)
            .texOffs(196, 222).addBox(13.7F, -24.2F, -45.6F, 4.6F, 4.0F, 1.0F, CubeDeformation.NONE)
            .texOffs(69, 240).addBox(14.0F, -24.0F, -46.0F, 4.0F, 2.6F, 0.8F, NWEDU)
            .texOffs(208, 222).addBox(13.7F, -24.2F, 45.6F, 4.6F, 4.0F, 1.0F, CubeDeformation.NONE)
            .texOffs(44, 259).addBox(14.0F, -24.0F, 46.2F, 4.0F, 1.6F, 0.8F, SWEDU)
            .texOffs(54, 259).addBox(14.0F, -22.2F, 46.2F, 4.0F, 1.8F, 0.8F, SWEDU)
            .texOffs(220, 222).addBox(-18.3F, -24.2F, -45.6F, 4.6F, 4.0F, 1.0F, CubeDeformation.NONE)
            .texOffs(79, 240).addBox(-18.0F, -24.0F, -46.0F, 4.0F, 2.6F, 0.8F, NWEDU)
            .texOffs(232, 222).addBox(-18.3F, -24.2F, 45.6F, 4.6F, 4.0F, 1.0F, CubeDeformation.NONE)
            .texOffs(64, 259).addBox(-18.0F, -24.0F, 46.2F, 4.0F, 1.6F, 0.8F, SWEDU)
            .texOffs(74, 261).addBox(-18.0F, -22.2F, 46.2F, 4.0F, 1.8F, 0.8F, SWEDU)
            .texOffs(116, 252).addBox(-7.0F, -23.6F, -45.12F, 14.0F, 3.0F, 0.0F, N)
            .texOffs(497, 232).addBox(-3.4F, -23.9F, 46.0F, 6.8F, 3.4F, 0.3F, CubeDeformation.NONE)
            .texOffs(56, 240).addBox(-3.0F, -23.5F, 46.1F, 6.0F, 2.6F, 0.4F, SWEDU), PartPose.offset(0.0F, 24.0F, 0.0F));
        under.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(260, 0).addBox(0.0F, 26.0F, -19.6F, 9.6F, 18.0F, 8.0F, NSEU)
            .texOffs(296, 0).addBox(0.0F, 8.0F, -19.6F, 9.6F, 18.0F, 8.0F, NSE)
            .texOffs(332, 0).addBox(0.0F, -10.0F, -19.6F, 9.6F, 18.0F, 8.0F, NSE)
            .texOffs(368, 0).addBox(0.0F, -28.0F, -19.6F, 9.6F, 18.0F, 8.0F, NSE)
            .texOffs(404, 0).addBox(0.0F, -46.0F, -19.6F, 9.6F, 18.0F, 8.0F, NSED)
            .texOffs(440, 0).addBox(-9.6F, 26.0F, -19.6F, 9.6F, 18.0F, 8.0F, NSWU)
            .texOffs(476, 0).addBox(-9.6F, 8.0F, -19.6F, 9.6F, 18.0F, 8.0F, NSW)
            .texOffs(156, 26).addBox(-9.6F, -10.0F, -19.6F, 9.6F, 18.0F, 8.0F, NSW)
            .texOffs(192, 26).addBox(-9.6F, -28.0F, -19.6F, 9.6F, 18.0F, 8.0F, NSW)
            .texOffs(228, 26).addBox(-9.6F, -46.0F, -19.6F, 9.6F, 18.0F, 8.0F, NSWD)
            .texOffs(491, 105).addBox(11.0F, 29.25F, -25.3F, 8.8F, 13.75F, 0.5F, NSWEU)
            .texOffs(270, 106).addBox(11.0F, 15.6F, -25.3F, 8.8F, 13.65F, 0.5F, NSWED)
            .texOffs(32, 107).addBox(-19.8F, 29.25F, -25.3F, 8.8F, 13.75F, 0.5F, NSWEU)
            .texOffs(51, 107).addBox(-19.8F, 15.6F, -25.3F, 8.8F, 13.65F, 0.5F, NSWED)
            .texOffs(289, 107).addBox(11.0F, -29.75F, -25.3F, 8.8F, 14.15F, 0.5F, NSWEU)
            .texOffs(326, 120).addBox(11.0F, -44.0F, -25.3F, 8.8F, 14.25F, 0.5F, NSWED)
            .texOffs(345, 120).addBox(-19.8F, -29.75F, -25.3F, 8.8F, 14.15F, 0.5F, NSWEU)
            .texOffs(364, 120).addBox(-19.8F, -44.0F, -25.3F, 8.8F, 14.25F, 0.5F, NSWED)
            .texOffs(0, 180).addBox(16.4F, 0.0F, -9.9F, 4.4F, 7.0F, 0.9F, CubeDeformation.NONE)
            .texOffs(11, 180).addBox(16.4F, 0.0F, -15.3F, 4.4F, 7.0F, 0.9F, CubeDeformation.NONE)
            .texOffs(22, 180).addBox(-20.8F, 0.0F, -9.9F, 4.4F, 7.0F, 0.9F, CubeDeformation.NONE)
            .texOffs(33, 180).addBox(-20.8F, 0.0F, -15.3F, 4.4F, 7.0F, 0.9F, CubeDeformation.NONE)
            .texOffs(228, 71).addBox(13.0F, 19.0F, -19.5F, 9.2F, 18.0F, 0.9F, CubeDeformation.NONE)
            .texOffs(0, 72).addBox(-22.2F, 19.0F, -19.5F, 9.2F, 18.0F, 0.9F, CubeDeformation.NONE)
            .texOffs(21, 72).addBox(13.0F, -37.0F, -19.5F, 9.2F, 18.0F, 0.9F, CubeDeformation.NONE)
            .texOffs(298, 72).addBox(-22.2F, -37.0F, -19.5F, 9.2F, 18.0F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        under.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(0, 250).addBox(-43.4F, -21.8F, -20.8F, 13.65F, 1.8F, 0.45F, NSWDU)
            .texOffs(29, 250).addBox(-29.75F, -21.8F, -20.8F, 13.75F, 1.8F, 0.45F, NSEDU)
            .texOffs(432, 252).addBox(16.0F, -21.8F, -20.8F, 9.5F, 1.8F, 0.45F, NSWDU)
            .texOffs(452, 252).addBox(25.5F, -21.8F, -20.8F, 9.5F, 1.8F, 0.45F, NSDU)
            .texOffs(472, 252).addBox(35.0F, -21.8F, -20.8F, 9.4F, 1.8F, 0.45F, NSEDU)
            .texOffs(58, 250).addBox(-43.4F, -21.8F, 20.4F, 13.65F, 1.8F, 0.45F, NSWDU)
            .texOffs(87, 252).addBox(-29.75F, -21.8F, 20.4F, 13.75F, 1.8F, 0.45F, NSEDU)
            .texOffs(492, 252).addBox(16.0F, -21.8F, 20.4F, 9.5F, 1.8F, 0.45F, NSWDU)
            .texOffs(0, 253).addBox(25.5F, -21.8F, 20.4F, 9.5F, 1.8F, 0.45F, NSDU)
            .texOffs(20, 253).addBox(35.0F, -21.8F, 20.4F, 9.4F, 1.8F, 0.45F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        under.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(472, 261).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(19.2F, -16.4F, 8.0F, 0.0F, 1.5708F, 0.0F));
        under.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(477, 261).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(20.4F, -16.4F, 8.0F, 0.0F, -1.5708F, 0.0F));
        under.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(10, 262).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-19.2F, -16.4F, 8.0F, 0.0F, -1.5708F, 0.0F));
        under.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(15, 262).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-20.4F, -16.4F, 8.0F, 0.0F, 1.5708F, 0.0F));
        under.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(489, 89).addBox(-1.8373F, -11.6F, -1.8F, 3.6745F, 11.6F, 3.6F, D), PartPose.offsetAndRotation(0.0F, -24.4F, 0.0F, -1.5708F, 0.1571F, 0.0F));
        under.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(116, 90).addBox(-1.8373F, -11.6F, -1.8F, 3.6745F, 11.6F, 3.6F, D), PartPose.offsetAndRotation(0.0F, -24.4F, 0.0F, -1.5708F, 0.4712F, 0.0F));
        under.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(131, 90).addBox(-1.8373F, -11.6F, -1.8F, 3.6745F, 11.6F, 3.6F, D), PartPose.offsetAndRotation(0.0F, -24.4F, 0.0F, -1.5708F, 0.7854F, 0.0F));
        under.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(146, 90).addBox(-1.8373F, -11.6F, -1.8F, 3.6745F, 11.6F, 3.6F, D), PartPose.offsetAndRotation(0.0F, -24.4F, 0.0F, -1.5708F, 1.0996F, 0.0F));
        under.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(161, 90).addBox(-1.8373F, -11.6F, -1.8F, 3.6745F, 11.6F, 3.6F, D), PartPose.offsetAndRotation(0.0F, -24.4F, 0.0F, -1.5708F, 1.4137F, 0.0F));
        under.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(176, 90).addBox(-1.8373F, -11.6F, -1.8F, 3.6745F, 11.6F, 3.6F, D), PartPose.offsetAndRotation(0.0F, -24.4F, 0.0F, 1.5708F, 1.4137F, 3.1416F));
        under.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(191, 90).addBox(-1.8373F, -11.6F, -1.8F, 3.6745F, 11.6F, 3.6F, D), PartPose.offsetAndRotation(0.0F, -24.4F, 0.0F, 1.5708F, 1.0996F, 3.1416F));
        under.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(206, 90).addBox(-1.8373F, -11.6F, -1.8F, 3.6745F, 11.6F, 3.6F, D), PartPose.offsetAndRotation(0.0F, -24.4F, 0.0F, 1.5708F, 0.7854F, 3.1416F));
        under.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(221, 90).addBox(-1.8373F, -11.6F, -1.8F, 3.6745F, 11.6F, 3.6F, D), PartPose.offsetAndRotation(0.0F, -24.4F, 0.0F, 1.5708F, 0.4712F, 3.1416F));
        under.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(236, 90).addBox(-1.8373F, -11.6F, -1.8F, 3.6745F, 11.6F, 3.6F, D), PartPose.offsetAndRotation(0.0F, -24.4F, 0.0F, 1.5708F, 0.1571F, 3.1416F));
        under.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(251, 90).addBox(-1.8373F, -11.6F, -1.8F, 3.6745F, 11.6F, 3.6F, D), PartPose.offsetAndRotation(0.0F, -24.4F, 0.0F, 1.5708F, -0.1571F, -3.1416F));
        under.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(266, 90).addBox(-1.8373F, -11.6F, -1.8F, 3.6745F, 11.6F, 3.6F, D), PartPose.offsetAndRotation(0.0F, -24.4F, 0.0F, 1.5708F, -0.4712F, -3.1416F));
        under.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(281, 90).addBox(-1.8373F, -11.6F, -1.8F, 3.6745F, 11.6F, 3.6F, D), PartPose.offsetAndRotation(0.0F, -24.4F, 0.0F, 1.5708F, -0.7854F, -3.1416F));
        under.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(0, 91).addBox(-1.8373F, -11.6F, -1.8F, 3.6745F, 11.6F, 3.6F, D), PartPose.offsetAndRotation(0.0F, -24.4F, 0.0F, 1.5708F, -1.0996F, -3.1416F));
        under.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(15, 91).addBox(-1.8373F, -11.6F, -1.8F, 3.6745F, 11.6F, 3.6F, D), PartPose.offsetAndRotation(0.0F, -24.4F, 0.0F, 1.5708F, -1.4137F, -3.1416F));
        under.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(30, 91).addBox(-1.8373F, -11.6F, -1.8F, 3.6745F, 11.6F, 3.6F, D), PartPose.offsetAndRotation(0.0F, -24.4F, 0.0F, -1.5708F, -1.4137F, 0.0F));
        under.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(45, 91).addBox(-1.8373F, -11.6F, -1.8F, 3.6745F, 11.6F, 3.6F, D), PartPose.offsetAndRotation(0.0F, -24.4F, 0.0F, -1.5708F, -1.0996F, 0.0F));
        under.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(60, 91).addBox(-1.8373F, -11.6F, -1.8F, 3.6745F, 11.6F, 3.6F, D), PartPose.offsetAndRotation(0.0F, -24.4F, 0.0F, -1.5708F, -0.7854F, 0.0F));
        under.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(296, 91).addBox(-1.8373F, -11.6F, -1.8F, 3.6745F, 11.6F, 3.6F, D), PartPose.offsetAndRotation(0.0F, -24.4F, 0.0F, -1.5708F, -0.4712F, 0.0F));
        under.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(311, 105).addBox(-1.8373F, -11.6F, -1.8F, 3.6745F, 11.6F, 3.6F, D), PartPose.offsetAndRotation(0.0F, -24.4F, 0.0F, -1.5708F, -0.1571F, 0.0F));
        under.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(264, 26).addBox(-12.0F, -12.0F, 0.0F, 24.0F, 24.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -22.6F, 0.0F, 1.5708F, 0.0F, 0.0F));
        under.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(312, 26).addBox(-12.0F, -12.0F, 0.0F, 24.0F, 24.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -26.2F, 0.0F, -1.5708F, 0.0F, 0.0F));
        under.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(314, 121).addBox(-1.964F, -12.4F, -0.6F, 3.9279F, 12.4F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -24.0F, 0.0F, -1.5708F, 0.1571F, 0.0F));
        under.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(447, 134).addBox(-1.964F, -12.4F, -0.6F, 3.9279F, 12.4F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -24.0F, 0.0F, -1.5708F, 0.4712F, 0.0F));
        under.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(458, 134).addBox(-1.964F, -12.4F, -0.6F, 3.9279F, 12.4F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -24.0F, 0.0F, -1.5708F, 0.7854F, 0.0F));
        under.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(469, 134).addBox(-1.964F, -12.4F, -0.6F, 3.9279F, 12.4F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -24.0F, 0.0F, -1.5708F, 1.0996F, 0.0F));
        under.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(480, 134).addBox(-1.964F, -12.4F, -0.6F, 3.9279F, 12.4F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -24.0F, 0.0F, -1.5708F, 1.4137F, 0.0F));
        under.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(491, 134).addBox(-1.964F, -12.4F, -0.6F, 3.9279F, 12.4F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -24.0F, 0.0F, 1.5708F, 1.4137F, 3.1416F));
        under.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(70, 135).addBox(-1.964F, -12.4F, -0.6F, 3.9279F, 12.4F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -24.0F, 0.0F, 1.5708F, 1.0996F, 3.1416F));
        under.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(81, 135).addBox(-1.964F, -12.4F, -0.6F, 3.9279F, 12.4F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -24.0F, 0.0F, 1.5708F, 0.7854F, 3.1416F));
        under.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(92, 135).addBox(-1.964F, -12.4F, -0.6F, 3.9279F, 12.4F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -24.0F, 0.0F, 1.5708F, 0.4712F, 3.1416F));
        under.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(103, 135).addBox(-1.964F, -12.4F, -0.6F, 3.9279F, 12.4F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -24.0F, 0.0F, 1.5708F, 0.1571F, 3.1416F));
        under.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(114, 135).addBox(-1.964F, -12.4F, -0.6F, 3.9279F, 12.4F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -24.0F, 0.0F, 1.5708F, -0.1571F, -3.1416F));
        under.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(125, 135).addBox(-1.964F, -12.4F, -0.6F, 3.9279F, 12.4F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -24.0F, 0.0F, 1.5708F, -0.4712F, -3.1416F));
        under.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(136, 135).addBox(-1.964F, -12.4F, -0.6F, 3.9279F, 12.4F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -24.0F, 0.0F, 1.5708F, -0.7854F, -3.1416F));
        under.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(147, 135).addBox(-1.964F, -12.4F, -0.6F, 3.9279F, 12.4F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -24.0F, 0.0F, 1.5708F, -1.0996F, -3.1416F));
        under.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(158, 135).addBox(-1.964F, -12.4F, -0.6F, 3.9279F, 12.4F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -24.0F, 0.0F, 1.5708F, -1.4137F, -3.1416F));
        under.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(169, 135).addBox(-1.964F, -12.4F, -0.6F, 3.9279F, 12.4F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -24.0F, 0.0F, -1.5708F, -1.4137F, 0.0F));
        under.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(180, 135).addBox(-1.964F, -12.4F, -0.6F, 3.9279F, 12.4F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -24.0F, 0.0F, -1.5708F, -1.0996F, 0.0F));
        under.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(191, 135).addBox(-1.964F, -12.4F, -0.6F, 3.9279F, 12.4F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -24.0F, 0.0F, -1.5708F, -0.7854F, 0.0F));
        under.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(202, 135).addBox(-1.964F, -12.4F, -0.6F, 3.9279F, 12.4F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -24.0F, 0.0F, -1.5708F, -0.4712F, 0.0F));
        under.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(213, 135).addBox(-1.964F, -12.4F, -0.6F, 3.9279F, 12.4F, 1.2F, D), PartPose.offsetAndRotation(0.0F, -24.0F, 0.0F, -1.5708F, -0.1571F, 0.0F));
        under.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(156, 0).addBox(-13.0F, -13.0F, 0.0F, 26.0F, 26.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -23.4F, 0.0F, 1.5708F, 0.0F, 0.0F));
        under.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(208, 0).addBox(-13.0F, -13.0F, 0.0F, 26.0F, 26.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -24.6F, 0.0F, -1.5708F, 0.0F, 0.0F));
        PartDefinition under_detail = under.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(332, 272).addBox(14.0F, -21.2F, -46.0F, 4.0F, 0.8F, 0.8F, NWEDU)
            .texOffs(342, 272).addBox(-18.0F, -21.2F, -46.0F, 4.0F, 0.8F, 0.8F, NWEDU), PartPose.ZERO);
        under_detail.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(448, 268).addBox(-6.7742F, -0.45F, -0.45F, 13.5484F, 0.9F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(17.6F, -15.3F, -6.6F, -1.5708F, 0.0F, 1.4226F));
        under_detail.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(477, 268).addBox(-6.7742F, -0.45F, -0.45F, 13.5484F, 0.9F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(17.6F, -15.3F, -0.4F, -1.5708F, 0.0F, 1.4226F));
        under_detail.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(432, 261).addBox(-0.4971F, -1.2F, -0.6F, 0.9941F, 1.2F, 1.2F, D), PartPose.offsetAndRotation(19.8F, -16.4F, 8.0F, -1.5708F, -1.1781F, 1.5708F));
        under_detail.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(437, 261).addBox(-0.4971F, -1.2F, -0.6F, 0.9941F, 1.2F, 1.2F, D), PartPose.offsetAndRotation(19.8F, -16.4F, 8.0F, -1.5708F, -0.3927F, 1.5708F));
        under_detail.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(442, 261).addBox(-0.4971F, -1.2F, -0.6F, 0.9941F, 1.2F, 1.2F, D), PartPose.offsetAndRotation(19.8F, -16.4F, 8.0F, -1.5708F, 0.3927F, 1.5708F));
        under_detail.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(447, 261).addBox(-0.4971F, -1.2F, -0.6F, 0.9941F, 1.2F, 1.2F, D), PartPose.offsetAndRotation(19.8F, -16.4F, 8.0F, -1.5708F, 1.1781F, 1.5708F));
        under_detail.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(452, 261).addBox(-0.4971F, -1.2F, -0.6F, 0.9941F, 1.2F, 1.2F, D), PartPose.offsetAndRotation(19.8F, -16.4F, 8.0F, 1.5708F, 1.1781F, -1.5708F));
        under_detail.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(457, 261).addBox(-0.4971F, -1.2F, -0.6F, 0.9941F, 1.2F, 1.2F, D), PartPose.offsetAndRotation(19.8F, -16.4F, 8.0F, 1.5708F, 0.3927F, -1.5708F));
        under_detail.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(462, 261).addBox(-0.4971F, -1.2F, -0.6F, 0.9941F, 1.2F, 1.2F, D), PartPose.offsetAndRotation(19.8F, -16.4F, 8.0F, 1.5708F, -0.3927F, -1.5708F));
        under_detail.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(467, 261).addBox(-0.4971F, -1.2F, -0.6F, 0.9941F, 1.2F, 1.2F, D), PartPose.offsetAndRotation(19.8F, -16.4F, 8.0F, 1.5708F, -1.1781F, -1.5708F));
        under_detail.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(0, 269).addBox(-6.7742F, -0.45F, -0.45F, 13.5484F, 0.9F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(-17.6F, -15.3F, -6.6F, -1.5708F, 0.0F, 1.719F));
        under_detail.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(29, 269).addBox(-6.7742F, -0.45F, -0.45F, 13.5484F, 0.9F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(-17.6F, -15.3F, -0.4F, -1.5708F, 0.0F, 1.719F));
        under_detail.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(482, 261).addBox(-0.4971F, -1.2F, -0.6F, 0.9941F, 1.2F, 1.2F, D), PartPose.offsetAndRotation(-19.8F, -16.4F, 8.0F, -1.5708F, -1.1781F, 1.5708F));
        under_detail.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(487, 261).addBox(-0.4971F, -1.2F, -0.6F, 0.9941F, 1.2F, 1.2F, D), PartPose.offsetAndRotation(-19.8F, -16.4F, 8.0F, -1.5708F, -0.3927F, 1.5708F));
        under_detail.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(492, 261).addBox(-0.4971F, -1.2F, -0.6F, 0.9941F, 1.2F, 1.2F, D), PartPose.offsetAndRotation(-19.8F, -16.4F, 8.0F, -1.5708F, 0.3927F, 1.5708F));
        under_detail.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(497, 261).addBox(-0.4971F, -1.2F, -0.6F, 0.9941F, 1.2F, 1.2F, D), PartPose.offsetAndRotation(-19.8F, -16.4F, 8.0F, -1.5708F, 1.1781F, 1.5708F));
        under_detail.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(502, 261).addBox(-0.4971F, -1.2F, -0.6F, 0.9941F, 1.2F, 1.2F, D), PartPose.offsetAndRotation(-19.8F, -16.4F, 8.0F, 1.5708F, 1.1781F, -1.5708F));
        under_detail.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(507, 261).addBox(-0.4971F, -1.2F, -0.6F, 0.9941F, 1.2F, 1.2F, D), PartPose.offsetAndRotation(-19.8F, -16.4F, 8.0F, 1.5708F, 0.3927F, -1.5708F));
        under_detail.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(0, 262).addBox(-0.4971F, -1.2F, -0.6F, 0.9941F, 1.2F, 1.2F, D), PartPose.offsetAndRotation(-19.8F, -16.4F, 8.0F, 1.5708F, -0.3927F, -1.5708F));
        under_detail.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(5, 262).addBox(-0.4971F, -1.2F, -0.6F, 0.9941F, 1.2F, 1.2F, D), PartPose.offsetAndRotation(-19.8F, -16.4F, 8.0F, 1.5708F, -1.1781F, -1.5708F));
    }

    private static void underPaint(PartDefinition root) {
        PartDefinition under_paint = root.addOrReplaceChild("under_paint", CubeListBuilder.create()
            .texOffs(21, 232).addBox(-19.0F, -23.4F, -45.0F, 38.0F, 4.0F, 0.0F, N)
            .texOffs(173, 232).addBox(-19.0F, -23.4F, 14.0F, 38.0F, 4.0F, 0.0F, N), PartPose.offset(0.0F, 24.0F, 0.0F));
        under_paint.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(173, 240).addBox(-19.0F, -1.0245F, 0.0F, 38.0F, 2.049F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -24.2F, -44.36F, -0.6747F, 0.0F, 0.0F));
        under_paint.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(84, 261).addBox(-2.0F, -1.1314F, 0.0F, 4.0F, 2.2627F, 0.0F, N), PartPose.offsetAndRotation(-19.8F, -21.4F, -44.2F, 0.7854F, 0.0F, 1.5708F));
        under_paint.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(392, 261).addBox(-1.1314F, -1.208F, 0.0F, 2.2627F, 2.4159F, 0.0F, N), PartPose.offsetAndRotation(-19.16F, -24.2F, -43.56F, -0.847F, 0.7854F, 0.0F));
        under_paint.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(441, 232).addBox(-13.9F, -2.0F, 0.0F, 27.8F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-20.6F, -21.4F, -29.5F, 0.0F, 1.5708F, 0.0F));
        under_paint.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(0, 247).addBox(-13.9F, -1.0245F, 0.0F, 27.8F, 2.049F, 0.0F, N), PartPose.offsetAndRotation(-19.96F, -24.2F, -29.5F, -0.6747F, 1.5708F, 0.0F));
        under_paint.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(92, 261).addBox(-2.0F, -1.1314F, 0.0F, 4.0F, 2.2627F, 0.0F, N), PartPose.offsetAndRotation(-19.8F, -21.4F, -14.8F, 2.3562F, 0.0F, 1.5708F));
        under_paint.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(397, 261).addBox(-1.1314F, -1.208F, 0.0F, 2.2627F, 2.4159F, 0.0F, N), PartPose.offsetAndRotation(-19.16F, -24.2F, -15.44F, 2.2946F, 0.7854F, 3.1416F));
        under_paint.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(97, 232).addBox(-19.0F, -2.0F, 0.0F, 38.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -21.4F, -14.0F, -3.1416F, 0.0F, 3.1416F));
        under_paint.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(249, 240).addBox(-19.0F, -1.0245F, 0.0F, 38.0F, 2.049F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -24.2F, -14.64F, 2.4669F, 0.0F, 3.1416F));
        under_paint.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(100, 261).addBox(-2.0F, -1.1314F, 0.0F, 4.0F, 2.2627F, 0.0F, N), PartPose.offsetAndRotation(19.8F, -21.4F, -14.8F, -2.3562F, 0.0F, 1.5708F));
        under_paint.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(402, 261).addBox(-1.1314F, -1.208F, 0.0F, 2.2627F, 2.4159F, 0.0F, N), PartPose.offsetAndRotation(19.16F, -24.2F, -15.44F, 2.2946F, -0.7854F, -3.1416F));
        under_paint.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(21, 236).addBox(-13.9F, -2.0F, 0.0F, 27.8F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(20.6F, -21.4F, -29.5F, 0.0F, -1.5708F, 0.0F));
        under_paint.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(56, 247).addBox(-13.9F, -1.0245F, 0.0F, 27.8F, 2.049F, 0.0F, N), PartPose.offsetAndRotation(19.96F, -24.2F, -29.5F, -0.6747F, -1.5708F, 0.0F));
        under_paint.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(108, 261).addBox(-2.0F, -1.1314F, 0.0F, 4.0F, 2.2627F, 0.0F, N), PartPose.offsetAndRotation(19.8F, -21.4F, -44.2F, -0.7854F, 0.0F, 1.5708F));
        under_paint.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(407, 261).addBox(-1.1314F, -1.208F, 0.0F, 2.2627F, 2.4159F, 0.0F, N), PartPose.offsetAndRotation(19.16F, -24.2F, -43.56F, -0.847F, -0.7854F, 0.0F));
        under_paint.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(78, 0).addBox(-19.32F, -14.22F, 0.0F, 38.64F, 28.44F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -25.0F, -29.5F, -1.5708F, 0.0F, 0.0F));
        under_paint.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(325, 240).addBox(-19.0F, -1.0245F, 0.0F, 38.0F, 2.049F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -24.2F, 14.64F, -0.6747F, 0.0F, 0.0F));
        under_paint.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(116, 261).addBox(-2.0F, -1.1314F, 0.0F, 4.0F, 2.2627F, 0.0F, N), PartPose.offsetAndRotation(-19.8F, -21.4F, 14.8F, 0.7854F, 0.0F, 1.5708F));
        under_paint.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(412, 261).addBox(-1.1314F, -1.208F, 0.0F, 2.2627F, 2.4159F, 0.0F, N), PartPose.offsetAndRotation(-19.16F, -24.2F, 15.44F, -0.847F, 0.7854F, 0.0F));
        under_paint.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(325, 232).addBox(-14.4F, -2.0F, 0.0F, 28.8F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-20.6F, -21.4F, 30.0F, 0.0F, 1.5708F, 0.0F));
        under_paint.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(316, 246).addBox(-14.4F, -1.0245F, 0.0F, 28.8F, 2.049F, 0.0F, N), PartPose.offsetAndRotation(-19.96F, -24.2F, 30.0F, -0.6747F, 1.5708F, 0.0F));
        under_paint.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(124, 261).addBox(-2.0F, -1.1314F, 0.0F, 4.0F, 2.2627F, 0.0F, N), PartPose.offsetAndRotation(-19.8F, -21.4F, 45.2F, 2.3562F, 0.0F, 1.5708F));
        under_paint.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(417, 261).addBox(-1.1314F, -1.208F, 0.0F, 2.2627F, 2.4159F, 0.0F, N), PartPose.offsetAndRotation(-19.16F, -24.2F, 44.56F, 2.2946F, 0.7854F, 3.1416F));
        under_paint.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(249, 232).addBox(-19.0F, -2.0F, 0.0F, 38.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -21.4F, 46.0F, -3.1416F, 0.0F, 3.1416F));
        under_paint.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(401, 240).addBox(-19.0F, -1.0245F, 0.0F, 38.0F, 2.049F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -24.2F, 45.36F, 2.4669F, 0.0F, 3.1416F));
        under_paint.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(132, 261).addBox(-2.0F, -1.1314F, 0.0F, 4.0F, 2.2627F, 0.0F, N), PartPose.offsetAndRotation(19.8F, -21.4F, 45.2F, -2.3562F, 0.0F, 1.5708F));
        under_paint.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(422, 261).addBox(-1.1314F, -1.208F, 0.0F, 2.2627F, 2.4159F, 0.0F, N), PartPose.offsetAndRotation(19.16F, -24.2F, 44.56F, 2.2946F, -0.7854F, -3.1416F));
        under_paint.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(383, 232).addBox(-14.4F, -2.0F, 0.0F, 28.8F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(20.6F, -21.4F, 30.0F, 0.0F, -1.5708F, 0.0F));
        under_paint.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(374, 246).addBox(-14.4F, -1.0245F, 0.0F, 28.8F, 2.049F, 0.0F, N), PartPose.offsetAndRotation(19.96F, -24.2F, 30.0F, -0.6747F, -1.5708F, 0.0F));
        under_paint.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(140, 261).addBox(-2.0F, -1.1314F, 0.0F, 4.0F, 2.2627F, 0.0F, N), PartPose.offsetAndRotation(19.8F, -21.4F, 14.8F, -0.7854F, 0.0F, 1.5708F));
        under_paint.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(427, 261).addBox(-1.1314F, -1.208F, 0.0F, 2.2627F, 2.4159F, 0.0F, N), PartPose.offsetAndRotation(19.16F, -24.2F, 15.44F, -0.847F, -0.7854F, 0.0F));
        under_paint.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-19.32F, -14.72F, 0.0F, 38.64F, 29.44F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -25.0F, 30.0F, -1.5708F, 0.0F, 0.0F));
        under_paint.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(194, 52).addBox(0.0F, 0.0F, -23.0F, 13.0F, 14.6F, 3.6F, NSEU)
            .texOffs(228, 52).addBox(0.0F, -14.6F, -23.0F, 13.0F, 14.6F, 3.6F, NSED)
            .texOffs(0, 53).addBox(-13.0F, 0.0F, -23.0F, 13.0F, 14.6F, 3.6F, NSWU)
            .texOffs(194, 71).addBox(-13.0F, -14.6F, -23.0F, 13.0F, 14.6F, 3.6F, NSWD), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        under_paint.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(212, 201).addBox(-4.2F, -3.0F, 0.0F, 8.4F, 6.0F, 0.0F, N), PartPose.offsetAndRotation(15.2F, -13.2F, 3.0F, 0.0F, 0.0F, 1.5708F));
        under_paint.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(96, 272).addBox(-3.0F, -0.7684F, 0.0F, 6.0F, 1.5367F, 0.0F, N), PartPose.offsetAndRotation(15.2F, -18.0F, 3.48F, -0.6747F, 0.0F, 0.0F));
        under_paint.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(225, 270).addBox(-4.2F, -0.8485F, 0.0F, 8.4F, 1.6971F, 0.0F, N), PartPose.offsetAndRotation(11.6F, -13.2F, 3.6F, 0.7854F, 0.0F, 1.5708F));
        under_paint.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(432, 272).addBox(-0.8485F, -0.906F, 0.0F, 1.6971F, 1.812F, 0.0F, N), PartPose.offsetAndRotation(12.08F, -18.0F, 4.08F, -0.847F, 0.7854F, 0.0F));
        under_paint.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(0, 171).addBox(-3.8F, -4.2F, 0.0F, 7.6F, 8.4F, 0.0F, N), PartPose.offsetAndRotation(11.0F, -13.2F, 8.0F, 0.0F, 1.5708F, 0.0F));
        under_paint.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(361, 270).addBox(-3.8F, -0.7684F, 0.0F, 7.6F, 1.5367F, 0.0F, N), PartPose.offsetAndRotation(11.48F, -18.0F, 8.0F, -0.6747F, 1.5708F, 0.0F));
        under_paint.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(242, 270).addBox(-4.2F, -0.8485F, 0.0F, 8.4F, 1.6971F, 0.0F, N), PartPose.offsetAndRotation(11.6F, -13.2F, 12.4F, 2.3562F, 0.0F, 1.5708F));
        under_paint.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(436, 272).addBox(-0.8485F, -0.906F, 0.0F, 1.6971F, 1.812F, 0.0F, N), PartPose.offsetAndRotation(12.08F, -18.0F, 11.92F, 2.2946F, 0.7854F, -3.1416F));
        under_paint.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(229, 201).addBox(-4.2F, -3.0F, 0.0F, 8.4F, 6.0F, 0.0F, N), PartPose.offsetAndRotation(15.2F, -13.2F, 13.0F, -3.1416F, 0.0F, 1.5708F));
        under_paint.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(108, 272).addBox(-3.0F, -0.7684F, 0.0F, 6.0F, 1.5367F, 0.0F, N), PartPose.offsetAndRotation(15.2F, -18.0F, 12.52F, 2.4669F, 0.0F, 3.1416F));
        under_paint.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(259, 270).addBox(-4.2F, -0.8485F, 0.0F, 8.4F, 1.6971F, 0.0F, N), PartPose.offsetAndRotation(18.8F, -13.2F, 12.4F, -2.3562F, 0.0F, 1.5708F));
        under_paint.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(440, 272).addBox(-0.8485F, -0.906F, 0.0F, 1.6971F, 1.812F, 0.0F, N), PartPose.offsetAndRotation(18.32F, -18.0F, 11.92F, 2.2946F, -0.7854F, -3.1416F));
        under_paint.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(16, 171).addBox(-3.8F, -4.2F, 0.0F, 7.6F, 8.4F, 0.0F, N), PartPose.offsetAndRotation(19.4F, -13.2F, 8.0F, 0.0F, -1.5708F, 0.0F));
        under_paint.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(377, 270).addBox(-3.8F, -0.7684F, 0.0F, 7.6F, 1.5367F, 0.0F, N), PartPose.offsetAndRotation(18.92F, -18.0F, 8.0F, -0.6747F, -1.5708F, 0.0F));
        under_paint.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(276, 270).addBox(-4.2F, -0.8485F, 0.0F, 8.4F, 1.6971F, 0.0F, N), PartPose.offsetAndRotation(18.8F, -13.2F, 3.6F, -0.7854F, 0.0F, 1.5708F));
        under_paint.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(444, 272).addBox(-0.8485F, -0.906F, 0.0F, 1.6971F, 1.812F, 0.0F, N), PartPose.offsetAndRotation(18.32F, -18.0F, 4.08F, -0.847F, -0.7854F, 0.0F));
        under_paint.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(175, 194).addBox(-4.04F, -3.24F, 0.0F, 8.08F, 6.48F, 0.0F, N), PartPose.offsetAndRotation(15.2F, -18.6F, 8.0F, -1.5708F, 1.5708F, 0.0F));
        under_paint.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(360, 170).addBox(-5.0F, -4.2F, 0.0F, 10.0F, 8.4F, 0.0F, N), PartPose.offsetAndRotation(15.2F, -9.0F, 8.0F, 1.5708F, 1.5708F, 0.0F));
        under_paint.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(246, 201).addBox(-4.2F, -3.0F, 0.0F, 8.4F, 6.0F, 0.0F, N), PartPose.offsetAndRotation(-15.2F, -13.2F, 3.0F, 0.0F, 0.0F, 1.5708F));
        under_paint.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(120, 272).addBox(-3.0F, -0.7684F, 0.0F, 6.0F, 1.5367F, 0.0F, N), PartPose.offsetAndRotation(-15.2F, -18.0F, 3.48F, -0.6747F, 0.0F, 0.0F));
        under_paint.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(293, 270).addBox(-4.2F, -0.8485F, 0.0F, 8.4F, 1.6971F, 0.0F, N), PartPose.offsetAndRotation(-18.8F, -13.2F, 3.6F, 0.7854F, 0.0F, 1.5708F));
        under_paint.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(448, 272).addBox(-0.8485F, -0.906F, 0.0F, 1.6971F, 1.812F, 0.0F, N), PartPose.offsetAndRotation(-18.32F, -18.0F, 4.08F, -0.847F, 0.7854F, 0.0F));
        under_paint.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(58, 171).addBox(-3.8F, -4.2F, 0.0F, 7.6F, 8.4F, 0.0F, N), PartPose.offsetAndRotation(-19.4F, -13.2F, 8.0F, 0.0F, 1.5708F, 0.0F));
        under_paint.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(393, 270).addBox(-3.8F, -0.7684F, 0.0F, 7.6F, 1.5367F, 0.0F, N), PartPose.offsetAndRotation(-18.92F, -18.0F, 8.0F, -0.6747F, 1.5708F, 0.0F));
        under_paint.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(310, 270).addBox(-4.2F, -0.8485F, 0.0F, 8.4F, 1.6971F, 0.0F, N), PartPose.offsetAndRotation(-18.8F, -13.2F, 12.4F, 2.3562F, 0.0F, 1.5708F));
        under_paint.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(452, 272).addBox(-0.8485F, -0.906F, 0.0F, 1.6971F, 1.812F, 0.0F, N), PartPose.offsetAndRotation(-18.32F, -18.0F, 11.92F, 2.2946F, 0.7854F, 3.1416F));
        under_paint.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(263, 201).addBox(-4.2F, -3.0F, 0.0F, 8.4F, 6.0F, 0.0F, N), PartPose.offsetAndRotation(-15.2F, -13.2F, 13.0F, -3.1416F, 0.0F, 1.5708F));
        under_paint.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(132, 272).addBox(-3.0F, -0.7684F, 0.0F, 6.0F, 1.5367F, 0.0F, N), PartPose.offsetAndRotation(-15.2F, -18.0F, 12.52F, 2.4669F, 0.0F, 3.1416F));
        under_paint.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(327, 270).addBox(-4.2F, -0.8485F, 0.0F, 8.4F, 1.6971F, 0.0F, N), PartPose.offsetAndRotation(-11.6F, -13.2F, 12.4F, -2.3562F, 0.0F, 1.5708F));
        under_paint.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(456, 272).addBox(-0.8485F, -0.906F, 0.0F, 1.6971F, 1.812F, 0.0F, N), PartPose.offsetAndRotation(-12.08F, -18.0F, 11.92F, 2.2946F, -0.7854F, 3.1416F));
        under_paint.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(74, 171).addBox(-3.8F, -4.2F, 0.0F, 7.6F, 8.4F, 0.0F, N), PartPose.offsetAndRotation(-11.0F, -13.2F, 8.0F, 0.0F, -1.5708F, 0.0F));
        under_paint.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(409, 270).addBox(-3.8F, -0.7684F, 0.0F, 7.6F, 1.5367F, 0.0F, N), PartPose.offsetAndRotation(-11.48F, -18.0F, 8.0F, -0.6747F, -1.5708F, 0.0F));
        under_paint.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(344, 270).addBox(-4.2F, -0.8485F, 0.0F, 8.4F, 1.6971F, 0.0F, N), PartPose.offsetAndRotation(-11.6F, -13.2F, 3.6F, -0.7854F, 0.0F, 1.5708F));
        under_paint.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(460, 272).addBox(-0.8485F, -0.906F, 0.0F, 1.6971F, 1.812F, 0.0F, N), PartPose.offsetAndRotation(-12.08F, -18.0F, 4.08F, -0.847F, -0.7854F, 0.0F));
        under_paint.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(192, 194).addBox(-4.04F, -3.24F, 0.0F, 8.08F, 6.48F, 0.0F, N), PartPose.offsetAndRotation(-15.2F, -18.6F, 8.0F, -1.5708F, 1.5708F, 0.0F));
        under_paint.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(380, 170).addBox(-5.0F, -4.2F, 0.0F, 10.0F, 8.4F, 0.0F, N), PartPose.offsetAndRotation(-15.2F, -9.0F, 8.0F, 1.5708F, 1.5708F, 0.0F));
    }

    private static void outriggerL(PartDefinition root) {
        root.addOrReplaceChild("outrigger_l", CubeListBuilder.create()
            .texOffs(122, 171).addBox(2.0F, -2.6F, -42.1F, 18.0F, 3.6F, 3.4F, NSWDU)
            .texOffs(383, 120).addBox(19.0F, -4.4F, -42.4F, 4.0F, 11.0F, 4.0F, CubeDeformation.NONE)
            .texOffs(502, 134).addBox(22.8F, -3.4F, -42.0F, 0.3F, 9.0F, 3.2F, NEDU)
            .texOffs(122, 179).addBox(2.0F, -2.6F, 39.7F, 18.0F, 3.6F, 3.4F, NSWDU)
            .texOffs(399, 120).addBox(19.0F, -4.4F, 39.4F, 4.0F, 11.0F, 4.0F, CubeDeformation.NONE)
            .texOffs(266, 135).addBox(22.8F, -3.4F, 39.8F, 0.3F, 9.0F, 3.2F, NEDU), PartPose.offset(0.0F, 10.0F, 0.0F));
    }

    private static void jackL(PartDefinition root) {
        PartDefinition jack_l = root.addOrReplaceChild("jack_l", CubeListBuilder.create(), PartPose.offset(0.0F, 10.0F, 0.0F));
        jack_l.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(120, 255).addBox(-4.1F, -1.2F, -0.4971F, 8.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(21.0F, 3.1F, -40.4F, -1.1781F, 0.0F, 1.5708F));
        jack_l.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(139, 255).addBox(-4.1F, -1.2F, -0.4971F, 8.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(21.0F, 3.1F, -40.4F, -0.3927F, 0.0F, 1.5708F));
        jack_l.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(158, 255).addBox(-4.1F, -1.2F, -0.4971F, 8.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(21.0F, 3.1F, -40.4F, 0.3927F, 0.0F, 1.5708F));
        jack_l.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(177, 255).addBox(-4.1F, -1.2F, -0.4971F, 8.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(21.0F, 3.1F, -40.4F, 1.1781F, 0.0F, 1.5708F));
        jack_l.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(196, 255).addBox(-4.1F, -1.2F, -0.4971F, 8.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(21.0F, 3.1F, -40.4F, 1.9635F, 0.0F, 1.5708F));
        jack_l.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(215, 255).addBox(-4.1F, -1.2F, -0.4971F, 8.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(21.0F, 3.1F, -40.4F, 2.7489F, 0.0F, 1.5708F));
        jack_l.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(234, 255).addBox(-4.1F, -1.2F, -0.4971F, 8.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(21.0F, 3.1F, -40.4F, -2.7489F, 0.0F, 1.5708F));
        jack_l.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(253, 255).addBox(-4.1F, -1.2F, -0.4971F, 8.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(21.0F, 3.1F, -40.4F, -1.9635F, 0.0F, 1.5708F));
        jack_l.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(20, 262).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(21.0F, 7.2F, -40.4F, 1.5708F, 0.0F, 0.0F));
        jack_l.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(25, 262).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(21.0F, -1.0F, -40.4F, -1.5708F, 0.0F, 0.0F));
        jack_l.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(193, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(21.0F, 7.4F, -40.4F, -1.5708F, 0.2618F, 0.0F));
        jack_l.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(200, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(21.0F, 7.4F, -40.4F, -1.5708F, 0.7854F, 0.0F));
        jack_l.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(207, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(21.0F, 7.4F, -40.4F, -1.5708F, 1.309F, 0.0F));
        jack_l.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(214, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(21.0F, 7.4F, -40.4F, 1.5708F, 1.309F, 3.1416F));
        jack_l.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(221, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(21.0F, 7.4F, -40.4F, 1.5708F, 0.7854F, 3.1416F));
        jack_l.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(228, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(21.0F, 7.4F, -40.4F, 1.5708F, 0.2618F, 3.1416F));
        jack_l.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(235, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(21.0F, 7.4F, -40.4F, 1.5708F, -0.2618F, -3.1416F));
        jack_l.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(242, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(21.0F, 7.4F, -40.4F, 1.5708F, -0.7854F, -3.1416F));
        jack_l.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(249, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(21.0F, 7.4F, -40.4F, 1.5708F, -1.309F, -3.1416F));
        jack_l.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(256, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(21.0F, 7.4F, -40.4F, -1.5708F, -1.309F, 0.0F));
        jack_l.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(263, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(21.0F, 7.4F, -40.4F, -1.5708F, -0.7854F, 0.0F));
        jack_l.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(270, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(21.0F, 7.4F, -40.4F, -1.5708F, -0.2618F, 0.0F));
        jack_l.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(165, 171).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(21.0F, 8.0F, -40.4F, 1.5708F, 0.0F, 0.0F));
        jack_l.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(165, 179).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(21.0F, 6.8F, -40.4F, -1.5708F, 0.0F, 0.0F));
        jack_l.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(272, 255).addBox(-4.1F, -1.2F, -0.4971F, 8.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(21.0F, 3.1F, 41.4F, -1.1781F, 0.0F, 1.5708F));
        jack_l.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(291, 255).addBox(-4.1F, -1.2F, -0.4971F, 8.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(21.0F, 3.1F, 41.4F, -0.3927F, 0.0F, 1.5708F));
        jack_l.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(310, 255).addBox(-4.1F, -1.2F, -0.4971F, 8.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(21.0F, 3.1F, 41.4F, 0.3927F, 0.0F, 1.5708F));
        jack_l.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(329, 255).addBox(-4.1F, -1.2F, -0.4971F, 8.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(21.0F, 3.1F, 41.4F, 1.1781F, 0.0F, 1.5708F));
        jack_l.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(348, 255).addBox(-4.1F, -1.2F, -0.4971F, 8.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(21.0F, 3.1F, 41.4F, 1.9635F, 0.0F, 1.5708F));
        jack_l.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(367, 255).addBox(-4.1F, -1.2F, -0.4971F, 8.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(21.0F, 3.1F, 41.4F, 2.7489F, 0.0F, 1.5708F));
        jack_l.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(386, 255).addBox(-4.1F, -1.2F, -0.4971F, 8.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(21.0F, 3.1F, 41.4F, -2.7489F, 0.0F, 1.5708F));
        jack_l.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(405, 255).addBox(-4.1F, -1.2F, -0.4971F, 8.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(21.0F, 3.1F, 41.4F, -1.9635F, 0.0F, 1.5708F));
        jack_l.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(30, 262).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(21.0F, 7.2F, 41.4F, 1.5708F, 0.0F, 0.0F));
        jack_l.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(35, 262).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(21.0F, -1.0F, 41.4F, -1.5708F, 0.0F, 0.0F));
        jack_l.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(277, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(21.0F, 7.4F, 41.4F, -1.5708F, 0.2618F, 0.0F));
        jack_l.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(284, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(21.0F, 7.4F, 41.4F, -1.5708F, 0.7854F, 0.0F));
        jack_l.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(291, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(21.0F, 7.4F, 41.4F, -1.5708F, 1.309F, 0.0F));
        jack_l.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(298, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(21.0F, 7.4F, 41.4F, 1.5708F, 1.309F, 3.1416F));
        jack_l.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(305, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(21.0F, 7.4F, 41.4F, 1.5708F, 0.7854F, 3.1416F));
        jack_l.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(312, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(21.0F, 7.4F, 41.4F, 1.5708F, 0.2618F, 3.1416F));
        jack_l.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(319, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(21.0F, 7.4F, 41.4F, 1.5708F, -0.2618F, -3.1416F));
        jack_l.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(326, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(21.0F, 7.4F, 41.4F, 1.5708F, -0.7854F, -3.1416F));
        jack_l.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(333, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(21.0F, 7.4F, 41.4F, 1.5708F, -1.309F, -3.1416F));
        jack_l.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(340, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(21.0F, 7.4F, 41.4F, -1.5708F, -1.309F, 0.0F));
        jack_l.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(347, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(21.0F, 7.4F, 41.4F, -1.5708F, -0.7854F, 0.0F));
        jack_l.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(354, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(21.0F, 7.4F, 41.4F, -1.5708F, -0.2618F, 0.0F));
        jack_l.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(400, 179).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(21.0F, 8.0F, 41.4F, 1.5708F, 0.0F, 0.0F));
        jack_l.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(415, 179).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(21.0F, 6.8F, 41.4F, -1.5708F, 0.0F, 0.0F));
    }

    private static void outriggerR(PartDefinition root) {
        root.addOrReplaceChild("outrigger_r", CubeListBuilder.create()
            .texOffs(196, 179).addBox(-20.0F, -2.6F, -42.1F, 18.0F, 3.6F, 3.4F, NSEDU)
            .texOffs(415, 120).addBox(-23.0F, -4.4F, -42.4F, 4.0F, 11.0F, 4.0F, CubeDeformation.NONE)
            .texOffs(274, 135).addBox(-23.2F, -3.4F, -42.0F, 0.3F, 9.0F, 3.2F, NSWDU)
            .texOffs(239, 179).addBox(-20.0F, -2.6F, 39.7F, 18.0F, 3.6F, 3.4F, NSEDU)
            .texOffs(431, 120).addBox(-23.0F, -4.4F, 39.4F, 4.0F, 11.0F, 4.0F, CubeDeformation.NONE)
            .texOffs(434, 135).addBox(-23.2F, -3.4F, 39.8F, 0.3F, 9.0F, 3.2F, NSWDU), PartPose.offset(0.0F, 10.0F, 0.0F));
    }

    private static void jackR(PartDefinition root) {
        PartDefinition jack_r = root.addOrReplaceChild("jack_r", CubeListBuilder.create(), PartPose.offset(0.0F, 10.0F, 0.0F));
        jack_r.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(424, 255).addBox(-4.1F, -1.2F, -0.4971F, 8.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(-21.0F, 3.1F, -40.4F, -1.1781F, 0.0F, 1.5708F));
        jack_r.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(443, 255).addBox(-4.1F, -1.2F, -0.4971F, 8.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(-21.0F, 3.1F, -40.4F, -0.3927F, 0.0F, 1.5708F));
        jack_r.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(462, 255).addBox(-4.1F, -1.2F, -0.4971F, 8.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(-21.0F, 3.1F, -40.4F, 0.3927F, 0.0F, 1.5708F));
        jack_r.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(481, 255).addBox(-4.1F, -1.2F, -0.4971F, 8.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(-21.0F, 3.1F, -40.4F, 1.1781F, 0.0F, 1.5708F));
        jack_r.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(0, 256).addBox(-4.1F, -1.2F, -0.4971F, 8.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(-21.0F, 3.1F, -40.4F, 1.9635F, 0.0F, 1.5708F));
        jack_r.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(19, 256).addBox(-4.1F, -1.2F, -0.4971F, 8.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(-21.0F, 3.1F, -40.4F, 2.7489F, 0.0F, 1.5708F));
        jack_r.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(38, 256).addBox(-4.1F, -1.2F, -0.4971F, 8.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(-21.0F, 3.1F, -40.4F, -2.7489F, 0.0F, 1.5708F));
        jack_r.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(57, 256).addBox(-4.1F, -1.2F, -0.4971F, 8.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(-21.0F, 3.1F, -40.4F, -1.9635F, 0.0F, 1.5708F));
        jack_r.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(40, 262).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-21.0F, 7.2F, -40.4F, 1.5708F, 0.0F, 0.0F));
        jack_r.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(45, 262).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-21.0F, -1.0F, -40.4F, -1.5708F, 0.0F, 0.0F));
        jack_r.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(361, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(-21.0F, 7.4F, -40.4F, -1.5708F, 0.2618F, 0.0F));
        jack_r.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(368, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(-21.0F, 7.4F, -40.4F, -1.5708F, 0.7854F, 0.0F));
        jack_r.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(375, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(-21.0F, 7.4F, -40.4F, -1.5708F, 1.309F, 0.0F));
        jack_r.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(382, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(-21.0F, 7.4F, -40.4F, 1.5708F, 1.309F, 3.1416F));
        jack_r.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(389, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(-21.0F, 7.4F, -40.4F, 1.5708F, 0.7854F, 3.1416F));
        jack_r.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(396, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(-21.0F, 7.4F, -40.4F, 1.5708F, 0.2618F, 3.1416F));
        jack_r.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(403, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(-21.0F, 7.4F, -40.4F, 1.5708F, -0.2618F, -3.1416F));
        jack_r.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(410, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(-21.0F, 7.4F, -40.4F, 1.5708F, -0.7854F, -3.1416F));
        jack_r.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(417, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(-21.0F, 7.4F, -40.4F, 1.5708F, -1.309F, -3.1416F));
        jack_r.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(424, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(-21.0F, 7.4F, -40.4F, -1.5708F, -1.309F, 0.0F));
        jack_r.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(431, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(-21.0F, 7.4F, -40.4F, -1.5708F, -0.7854F, 0.0F));
        jack_r.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(438, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(-21.0F, 7.4F, -40.4F, -1.5708F, -0.2618F, 0.0F));
        jack_r.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(430, 179).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(-21.0F, 8.0F, -40.4F, 1.5708F, 0.0F, 0.0F));
        jack_r.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(445, 179).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(-21.0F, 6.8F, -40.4F, -1.5708F, 0.0F, 0.0F));
        jack_r.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(76, 258).addBox(-4.1F, -1.2F, -0.4971F, 8.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(-21.0F, 3.1F, 41.4F, -1.1781F, 0.0F, 1.5708F));
        jack_r.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(95, 258).addBox(-4.1F, -1.2F, -0.4971F, 8.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(-21.0F, 3.1F, 41.4F, -0.3927F, 0.0F, 1.5708F));
        jack_r.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(114, 258).addBox(-4.1F, -1.2F, -0.4971F, 8.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(-21.0F, 3.1F, 41.4F, 0.3927F, 0.0F, 1.5708F));
        jack_r.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(133, 258).addBox(-4.1F, -1.2F, -0.4971F, 8.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(-21.0F, 3.1F, 41.4F, 1.1781F, 0.0F, 1.5708F));
        jack_r.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(152, 258).addBox(-4.1F, -1.2F, -0.4971F, 8.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(-21.0F, 3.1F, 41.4F, 1.9635F, 0.0F, 1.5708F));
        jack_r.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(171, 258).addBox(-4.1F, -1.2F, -0.4971F, 8.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(-21.0F, 3.1F, 41.4F, 2.7489F, 0.0F, 1.5708F));
        jack_r.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(190, 258).addBox(-4.1F, -1.2F, -0.4971F, 8.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(-21.0F, 3.1F, 41.4F, -2.7489F, 0.0F, 1.5708F));
        jack_r.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(209, 258).addBox(-4.1F, -1.2F, -0.4971F, 8.2F, 1.2F, 0.9941F, D), PartPose.offsetAndRotation(-21.0F, 3.1F, 41.4F, -1.9635F, 0.0F, 1.5708F));
        jack_r.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(50, 262).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-21.0F, 7.2F, 41.4F, 1.5708F, 0.0F, 0.0F));
        jack_r.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(55, 262).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-21.0F, -1.0F, 41.4F, -1.5708F, 0.0F, 0.0F));
        jack_r.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(445, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(-21.0F, 7.4F, 41.4F, -1.5708F, 0.2618F, 0.0F));
        jack_r.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(452, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(-21.0F, 7.4F, 41.4F, -1.5708F, 0.7854F, 0.0F));
        jack_r.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(459, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(-21.0F, 7.4F, 41.4F, -1.5708F, 1.309F, 0.0F));
        jack_r.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(466, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(-21.0F, 7.4F, 41.4F, 1.5708F, 1.309F, 3.1416F));
        jack_r.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(473, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(-21.0F, 7.4F, 41.4F, 1.5708F, 0.7854F, 3.1416F));
        jack_r.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(480, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(-21.0F, 7.4F, 41.4F, 1.5708F, 0.2618F, 3.1416F));
        jack_r.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(487, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(-21.0F, 7.4F, 41.4F, 1.5708F, -0.2618F, -3.1416F));
        jack_r.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(494, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(-21.0F, 7.4F, 41.4F, 1.5708F, -0.7854F, -3.1416F));
        jack_r.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(501, 227).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(-21.0F, 7.4F, 41.4F, 1.5708F, -1.309F, -3.1416F));
        jack_r.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(0, 232).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(-21.0F, 7.4F, 41.4F, -1.5708F, -1.309F, 0.0F));
        jack_r.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(7, 232).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(-21.0F, 7.4F, 41.4F, -1.5708F, -0.7854F, 0.0F));
        jack_r.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(14, 232).addBox(-0.9646F, -3.6F, -0.6F, 1.9292F, 3.6F, 1.2F, D), PartPose.offsetAndRotation(-21.0F, 7.4F, 41.4F, -1.5708F, -0.2618F, 0.0F));
        jack_r.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(460, 179).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(-21.0F, 8.0F, 41.4F, 1.5708F, 0.0F, 0.0F));
        jack_r.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(475, 179).addBox(-3.75F, -3.75F, 0.0F, 7.5F, 7.5F, 0.0F, N), PartPose.offsetAndRotation(-21.0F, 6.8F, 41.4F, -1.5708F, 0.0F, 0.0F));
    }

    private static void wheelFl(PartDefinition root) {
        PartDefinition wheel_fl = root.addOrReplaceChild("wheel_fl", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED)
            .texOffs(509, 264).addBox(3.5817F, -2.518F, 0.4829F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(509, 264).addBox(3.5817F, -1.2749F, 1.726F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(509, 264).addBox(3.5817F, 0.4829F, 1.726F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(509, 264).addBox(3.5817F, 1.726F, 0.4829F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(509, 264).addBox(3.5817F, 1.726F, -1.2749F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(509, 264).addBox(3.5817F, 0.4829F, -2.518F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(509, 264).addBox(3.5817F, -1.2749F, -2.518F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(509, 264).addBox(3.5817F, -2.518F, -1.2749F, 0.452F, 0.792F, 0.792F, NSEDU), PartPose.offset(17.6F, 13.0F, -28.0F));
        wheel_fl.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_fl.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_fl.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_fl.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_fl.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_fl.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_fl.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_fl.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_fl.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_fl.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_fl.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_fl.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_fl.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_fl.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_fl.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_fl.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_fl.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3142F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6283F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.9425F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.2566F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.885F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.1991F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.5133F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.8274F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.8274F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.5133F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.1991F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.885F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.2566F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.9425F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.6283F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3142F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(106, 52).addBox(-11.0F, -11.0F, 0.0F, 22.0F, 22.0F, 0.0F, N), PartPose.offsetAndRotation(4.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(150, 52).addBox(-11.0F, -11.0F, 0.0F, 22.0F, 22.0F, 0.0F, N), PartPose.offsetAndRotation(-4.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.2791F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(3.5859F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.2791F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(3.5859F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.2791F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(3.5859F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.2791F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(3.5859F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.2791F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(3.5859F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.2791F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(3.5859F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.2791F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(3.5859F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.2791F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(3.5859F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.2791F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(3.5859F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.2791F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(3.5859F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.2791F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(3.5859F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.2791F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(3.5859F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.2791F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(3.5859F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.2791F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(3.5859F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.2791F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(3.5859F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.2791F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(3.5859F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(384, 135).addBox(-6.5F, -6.5F, 0.0F, 13.0F, 13.0F, 0.0F, N), PartPose.offsetAndRotation(3.6317F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(121, 240).addBox(-29.276F, -12.276F, -21.5117F, 2.552F, 2.552F, 0.48F, NWEDU), PartPose.offsetAndRotation(-17.6F, 11.0F, 28.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(60, 262).addBox(-0.8932F, -0.8932F, -0.02F, 1.7864F, 1.7864F, 0.4F, NWDU), PartPose.offsetAndRotation(3.9117F, 0.0F, 0.0F, -1.5708F, -0.7854F, 1.5708F));
    }

    private static void wheelFr(PartDefinition root) {
        PartDefinition wheel_fr = root.addOrReplaceChild("wheel_fr", CubeListBuilder.create(), PartPose.offset(-17.6F, 13.0F, -28.0F));
        wheel_fr.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_fr.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_fr.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_fr.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_fr.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_fr.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_fr.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_fr.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_fr.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_fr.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_fr.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_fr.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_fr.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_fr.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_fr.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_fr.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_fr.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED)
            .texOffs(509, 264).addBox(3.5817F, -2.518F, 0.4829F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(509, 264).addBox(3.5817F, -1.2749F, 1.726F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(509, 264).addBox(3.5817F, 0.4829F, 1.726F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(509, 264).addBox(3.5817F, 1.726F, 0.4829F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(509, 264).addBox(3.5817F, 1.726F, -1.2749F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(509, 264).addBox(3.5817F, 0.4829F, -2.518F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(509, 264).addBox(3.5817F, -1.2749F, -2.518F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(509, 264).addBox(3.5817F, -2.518F, -1.2749F, 0.452F, 0.792F, 0.792F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.8274F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.5133F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.1991F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.885F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.2566F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.9425F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.6283F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3142F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3142F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6283F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.9425F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.2566F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.885F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.1991F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.5133F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.8274F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(106, 52).addBox(-11.0F, -11.0F, 0.0F, 22.0F, 22.0F, 0.0F, N), PartPose.offsetAndRotation(-4.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(150, 52).addBox(-11.0F, -11.0F, 0.0F, 22.0F, 22.0F, 0.0F, N), PartPose.offsetAndRotation(4.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.279F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.5859F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.279F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.5859F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.279F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.5859F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.279F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.5859F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.279F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.5859F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.279F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.5859F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.279F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.5859F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.279F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.5859F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.279F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.5859F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.279F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.5859F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.279F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.5859F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.279F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.5859F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.279F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.5859F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.279F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.5859F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.279F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.5859F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.279F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.5859F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(384, 135).addBox(-6.5F, -6.5F, 0.0F, 13.0F, 13.0F, 0.0F, N), PartPose.offsetAndRotation(-3.6317F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(121, 240).addBox(-1.276F, -1.276F, -3.9117F, 2.552F, 2.552F, 0.48F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(60, 262).addBox(-0.8932F, -0.8932F, -0.02F, 1.7864F, 1.7864F, 0.4F, NWDU), PartPose.offsetAndRotation(-3.9117F, 0.0F, 0.0F, 1.5708F, 0.7854F, 1.5708F));
    }

    private static void wheelRl(PartDefinition root) {
        PartDefinition wheel_rl = root.addOrReplaceChild("wheel_rl", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED)
            .texOffs(509, 264).addBox(3.5817F, -2.518F, 0.4829F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(509, 264).addBox(3.5817F, -1.2749F, 1.726F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(509, 264).addBox(3.5817F, 0.4829F, 1.726F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(509, 264).addBox(3.5817F, 1.726F, 0.4829F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(509, 264).addBox(3.5817F, 1.726F, -1.2749F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(509, 264).addBox(3.5817F, 0.4829F, -2.518F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(509, 264).addBox(3.5817F, -1.2749F, -2.518F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(509, 264).addBox(3.5817F, -2.518F, -1.2749F, 0.452F, 0.792F, 0.792F, NSEDU), PartPose.offset(17.6F, 13.0F, 28.0F));
        wheel_rl.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_rl.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_rl.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_rl.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_rl.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_rl.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_rl.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_rl.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_rl.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3142F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6283F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.9425F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.2566F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.885F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.1991F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.5133F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.8274F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.8274F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.5133F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.1991F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.885F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.2566F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.9425F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r394", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.6283F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r395", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3142F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r396", CubeListBuilder.create()
            .texOffs(106, 52).addBox(-11.0F, -11.0F, 0.0F, 22.0F, 22.0F, 0.0F, N), PartPose.offsetAndRotation(4.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r397", CubeListBuilder.create()
            .texOffs(150, 52).addBox(-11.0F, -11.0F, 0.0F, 22.0F, 22.0F, 0.0F, N), PartPose.offsetAndRotation(-4.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r398", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.2791F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(3.5859F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r399", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.2791F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(3.5859F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r400", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.2791F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(3.5859F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r401", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.2791F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(3.5859F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r402", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.2791F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(3.5859F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r403", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.2791F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(3.5859F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r404", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.2791F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(3.5859F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r405", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.2791F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(3.5859F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r406", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.2791F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(3.5859F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r407", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.2791F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(3.5859F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r408", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.2791F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(3.5859F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r409", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.2791F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(3.5859F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r410", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.2791F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(3.5859F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r411", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.2791F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(3.5859F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r412", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.2791F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(3.5859F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r413", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.2791F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(3.5859F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r414", CubeListBuilder.create()
            .texOffs(384, 135).addBox(-6.5F, -6.5F, 0.0F, 13.0F, 13.0F, 0.0F, N), PartPose.offsetAndRotation(3.6317F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r415", CubeListBuilder.create()
            .texOffs(121, 240).addBox(26.724F, -12.276F, -21.5117F, 2.552F, 2.552F, 0.48F, NWEDU), PartPose.offsetAndRotation(-17.6F, 11.0F, -28.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r416", CubeListBuilder.create()
            .texOffs(60, 262).addBox(-0.8932F, -0.8932F, -0.02F, 1.7864F, 1.7864F, 0.4F, NWDU), PartPose.offsetAndRotation(3.9117F, 0.0F, 0.0F, -1.5708F, -0.7854F, 1.5708F));
    }

    private static void wheelRr(PartDefinition root) {
        PartDefinition wheel_rr = root.addOrReplaceChild("wheel_rr", CubeListBuilder.create(), PartPose.offset(-17.6F, 13.0F, 28.0F));
        wheel_rr.addOrReplaceChild("r417", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r418", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r419", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r420", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r421", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r422", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_rr.addOrReplaceChild("r423", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_rr.addOrReplaceChild("r424", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r425", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_rr.addOrReplaceChild("r426", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_rr.addOrReplaceChild("r427", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r428", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r429", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r430", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r431", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r432", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_rr.addOrReplaceChild("r433", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_rr.addOrReplaceChild("r434", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r435", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_rr.addOrReplaceChild("r436", CubeListBuilder.create()
            .texOffs(180, 170).addBox(-1.7422F, -4.2F, -11.0F, 3.4845F, 8.4F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_rr.addOrReplaceChild("r437", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED)
            .texOffs(509, 264).addBox(3.5817F, -2.518F, 0.4829F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(509, 264).addBox(3.5817F, -1.2749F, 1.726F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(509, 264).addBox(3.5817F, 0.4829F, 1.726F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(509, 264).addBox(3.5817F, 1.726F, 0.4829F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(509, 264).addBox(3.5817F, 1.726F, -1.2749F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(509, 264).addBox(3.5817F, 0.4829F, -2.518F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(509, 264).addBox(3.5817F, -1.2749F, -2.518F, 0.452F, 0.792F, 0.792F, NSEDU)
            .texOffs(509, 264).addBox(3.5817F, -2.518F, -1.2749F, 0.452F, 0.792F, 0.792F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r438", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.8274F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r439", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.5133F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r440", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.1991F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r441", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.885F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r442", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r443", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.2566F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r444", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.9425F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r445", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.6283F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r446", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3142F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r447", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r448", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3142F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r449", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6283F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r450", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.9425F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r451", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.2566F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r452", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r453", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.885F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r454", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.1991F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r455", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.5133F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r456", CubeListBuilder.create()
            .texOffs(352, 272).addBox(0.675F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, CubeDeformation.NONE)
            .texOffs(352, 272).addBox(-4.275F, -11.35F, -0.55F, 3.6F, 0.45F, 1.1F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.8274F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r457", CubeListBuilder.create()
            .texOffs(106, 52).addBox(-11.0F, -11.0F, 0.0F, 22.0F, 22.0F, 0.0F, N), PartPose.offsetAndRotation(-4.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r458", CubeListBuilder.create()
            .texOffs(150, 52).addBox(-11.0F, -11.0F, 0.0F, 22.0F, 22.0F, 0.0F, N), PartPose.offsetAndRotation(4.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r459", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.279F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.5859F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r460", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.279F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.5859F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r461", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.279F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.5859F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r462", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.279F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.5859F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r463", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.279F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.5859F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r464", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.279F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.5859F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r465", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.279F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.5859F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r466", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.279F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.5859F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r467", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.279F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.5859F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r468", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.279F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.5859F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r469", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.279F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.5859F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r470", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.279F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.5859F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r471", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.279F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.5859F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r472", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.279F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.5859F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r473", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.279F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.5859F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r474", CubeListBuilder.create()
            .texOffs(308, 261).addBox(-1.279F, -1.0341F, -6.43F, 2.558F, 2.0683F, 0.4F, NSWU), PartPose.offsetAndRotation(-3.5859F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r475", CubeListBuilder.create()
            .texOffs(384, 135).addBox(-6.5F, -6.5F, 0.0F, 13.0F, 13.0F, 0.0F, N), PartPose.offsetAndRotation(-3.6317F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r476", CubeListBuilder.create()
            .texOffs(121, 240).addBox(-1.276F, -1.276F, -3.9117F, 2.552F, 2.552F, 0.48F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r477", CubeListBuilder.create()
            .texOffs(60, 262).addBox(-0.8932F, -0.8932F, -0.02F, 1.7864F, 1.7864F, 0.4F, NWDU), PartPose.offsetAndRotation(-3.9117F, 0.0F, 0.0F, 1.5708F, 0.7854F, 1.5708F));
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(77, 236).addBox(-12.0F, -30.4F, 37.4F, 24.0F, 2.8F, 0.6F, CubeDeformation.NONE)
            .texOffs(502, 200).addBox(14.3F, -38.6F, 35.6F, 3.4F, 4.2F, 1.0F, CubeDeformation.NONE)
            .texOffs(362, 206).addBox(-17.7F, -38.6F, 35.6F, 3.4F, 4.2F, 1.0F, CubeDeformation.NONE)
            .texOffs(256, 222).addBox(16.7F, -59.0F, -21.9F, 3.6F, 2.8F, 1.4F, CubeDeformation.NONE)
            .texOffs(267, 222).addBox(16.7F, -59.0F, 4.1F, 3.6F, 2.8F, 1.4F, CubeDeformation.NONE)
            .texOffs(278, 222).addBox(7.7F, -59.0F, -21.9F, 3.6F, 2.8F, 1.4F, CubeDeformation.NONE)
            .texOffs(289, 222).addBox(7.7F, -59.0F, 4.1F, 3.6F, 2.8F, 1.4F, CubeDeformation.NONE)
            .texOffs(39, 160).addBox(10.2F, -33.8F, -8.6F, 5.6F, 4.4F, 5.0F, NSWED), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r478", CubeListBuilder.create()
            .texOffs(326, 105).addBox(6.75F, 7.5F, -28.6F, 13.85F, 12.5F, 2.4F, NSEU)
            .texOffs(359, 105).addBox(6.75F, -5.0F, -28.6F, 13.85F, 12.5F, 2.4F, NSE)
            .texOffs(392, 105).addBox(6.75F, -17.5F, -28.6F, 13.85F, 12.5F, 2.4F, NSE)
            .texOffs(425, 105).addBox(6.75F, -30.0F, -28.6F, 13.85F, 12.5F, 2.4F, NSED)
            .texOffs(174, 106).addBox(-6.75F, 7.5F, -28.6F, 13.5F, 12.5F, 2.4F, NSU)
            .texOffs(206, 106).addBox(-6.75F, -5.0F, -28.6F, 13.5F, 12.5F, 2.4F, NS)
            .texOffs(238, 106).addBox(-6.75F, -17.5F, -28.6F, 13.5F, 12.5F, 2.4F, NS)
            .texOffs(0, 107).addBox(-6.75F, -30.0F, -28.6F, 13.5F, 12.5F, 2.4F, NSD)
            .texOffs(458, 105).addBox(-20.6F, 7.5F, -28.6F, 13.85F, 12.5F, 2.4F, NSWU)
            .texOffs(75, 106).addBox(-20.6F, -5.0F, -28.6F, 13.85F, 12.5F, 2.4F, NSW)
            .texOffs(108, 106).addBox(-20.6F, -17.5F, -28.6F, 13.85F, 12.5F, 2.4F, NSW)
            .texOffs(141, 106).addBox(-20.6F, -30.0F, -28.6F, 13.85F, 12.5F, 2.4F, NSWD)
            .texOffs(199, 149).addBox(-18.4F, 0.0F, -42.5F, 9.4F, 10.0F, 0.7F, NWEDU)
            .texOffs(483, 222).addBox(16.3F, -1.6F, -57.7F, 3.2F, 3.2F, 1.1F, CubeDeformation.NONE)
            .texOffs(492, 222).addBox(8.5F, -1.6F, -57.7F, 3.2F, 3.2F, 1.1F, CubeDeformation.NONE)
            .texOffs(356, 135).addBox(7.4F, 8.0F, -29.4F, 13.2F, 12.4F, 0.6F, NSWEU)
            .texOffs(286, 122).addBox(7.4F, -4.6F, -29.4F, 13.2F, 12.6F, 0.6F, NSE)
            .texOffs(280, 201).addBox(9.5F, 4.3F, -34.4F, 7.0F, 5.2F, 0.8F, WDU)
            .texOffs(504, 169).addBox(17.2F, 2.8F, -39.3F, 2.2F, 8.8F, 0.7F, CubeDeformation.NONE)
            .texOffs(190, 170).addBox(6.6F, 2.8F, -39.3F, 2.2F, 8.8F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r479", CubeListBuilder.create()
            .texOffs(264, 170).addBox(-9.6F, -39.0F, 20.1F, 12.2F, 8.0F, 0.6F, SWE)
            .texOffs(290, 170).addBox(7.4F, -39.0F, 20.1F, 11.2F, 8.0F, 0.6F, SWEDU)
            .texOffs(237, 194).addBox(25.6F, -47.6F, -6.8F, 4.8F, 5.0F, 1.2F, CubeDeformation.NONE)
            .texOffs(250, 194).addBox(25.6F, -47.6F, 5.6F, 4.8F, 5.0F, 1.2F, CubeDeformation.NONE)
            .texOffs(28, 240).addBox(-10.2F, -36.55F, -16.8F, 5.9F, 2.35F, 1.0F, NSWED)
            .texOffs(42, 240).addBox(-10.2F, -36.55F, -10.2F, 5.9F, 2.35F, 1.0F, NWED)
            .texOffs(62, 149).addBox(-11.0F, -38.6F, -19.3F, 8.0F, 9.2F, 2.0F, NSWE)
            .texOffs(82, 149).addBox(-11.0F, -38.6F, -8.7F, 8.0F, 9.2F, 2.0F, NSWE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r480", CubeListBuilder.create()
            .texOffs(391, 236).addBox(-2.85F, -1.9F, -0.6173F, 5.7F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(-16.4F, -43.95F, 13.0F, -1.2566F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r481", CubeListBuilder.create()
            .texOffs(405, 236).addBox(-2.85F, -1.9F, -0.6173F, 5.7F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(-16.4F, -43.95F, 13.0F, -0.6283F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r482", CubeListBuilder.create()
            .texOffs(419, 236).addBox(-2.85F, -1.9F, -0.6173F, 5.7F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(-16.4F, -43.95F, 13.0F, 0.0F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r483", CubeListBuilder.create()
            .texOffs(433, 236).addBox(-2.85F, -1.9F, -0.6173F, 5.7F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(-16.4F, -43.95F, 13.0F, 0.6283F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r484", CubeListBuilder.create()
            .texOffs(447, 236).addBox(-2.85F, -1.9F, -0.6173F, 5.7F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(-16.4F, -43.95F, 13.0F, 1.2566F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r485", CubeListBuilder.create()
            .texOffs(461, 236).addBox(-2.85F, -1.9F, -0.6173F, 5.7F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(-16.4F, -43.95F, 13.0F, 1.885F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r486", CubeListBuilder.create()
            .texOffs(475, 236).addBox(-2.85F, -1.9F, -0.6173F, 5.7F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(-16.4F, -43.95F, 13.0F, 2.5133F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r487", CubeListBuilder.create()
            .texOffs(489, 236).addBox(-2.85F, -1.9F, -0.6173F, 5.7F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(-16.4F, -43.95F, 13.0F, 3.1416F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r488", CubeListBuilder.create()
            .texOffs(0, 237).addBox(-2.85F, -1.9F, -0.6173F, 5.7F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(-16.4F, -43.95F, 13.0F, -2.5133F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r489", CubeListBuilder.create()
            .texOffs(14, 240).addBox(-2.85F, -1.9F, -0.6173F, 5.7F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(-16.4F, -43.95F, 13.0F, -1.885F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r490", CubeListBuilder.create()
            .texOffs(97, 240).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-16.4F, -46.8F, 13.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r491", CubeListBuilder.create()
            .texOffs(464, 272).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-16.4F, -46.8F, 13.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r492", CubeListBuilder.create()
            .texOffs(468, 272).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-16.4F, -52.0F, 13.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r493", CubeListBuilder.create()
            .texOffs(314, 261).addBox(-1.1F, -0.1F, -0.2F, 2.2F, 2.4F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(-16.4F, -52.0F, 14.0F, -1.0821F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r494", CubeListBuilder.create()
            .texOffs(120, 201).addBox(-9.0F, -3.0F, 0.0F, 18.0F, 6.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -35.6F, 37.72F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r495", CubeListBuilder.create()
            .texOffs(112, 249).addBox(-7.4F, -1.7F, -0.4555F, 14.8F, 1.7F, 0.911F, D), PartPose.offsetAndRotation(0.0F, -46.0F, 16.0F, -2.8798F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r496", CubeListBuilder.create()
            .texOffs(144, 249).addBox(-7.4F, -1.7F, -0.4555F, 14.8F, 1.7F, 0.911F, D), PartPose.offsetAndRotation(0.0F, -46.0F, 16.0F, -2.3562F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r497", CubeListBuilder.create()
            .texOffs(176, 249).addBox(-7.4F, -1.7F, -0.4555F, 14.8F, 1.7F, 0.911F, D), PartPose.offsetAndRotation(0.0F, -46.0F, 16.0F, -1.8326F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r498", CubeListBuilder.create()
            .texOffs(208, 249).addBox(-7.4F, -1.7F, -0.4555F, 14.8F, 1.7F, 0.911F, D), PartPose.offsetAndRotation(0.0F, -46.0F, 16.0F, -1.309F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r499", CubeListBuilder.create()
            .texOffs(240, 249).addBox(-7.4F, -1.7F, -0.4555F, 14.8F, 1.7F, 0.911F, D), PartPose.offsetAndRotation(0.0F, -46.0F, 16.0F, -0.7854F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r500", CubeListBuilder.create()
            .texOffs(272, 249).addBox(-7.4F, -1.7F, -0.4555F, 14.8F, 1.7F, 0.911F, D), PartPose.offsetAndRotation(0.0F, -46.0F, 16.0F, -0.2618F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r501", CubeListBuilder.create()
            .texOffs(304, 249).addBox(-7.4F, -1.7F, -0.4555F, 14.8F, 1.7F, 0.911F, D), PartPose.offsetAndRotation(0.0F, -46.0F, 16.0F, 0.2618F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r502", CubeListBuilder.create()
            .texOffs(336, 249).addBox(-7.4F, -1.7F, -0.4555F, 14.8F, 1.7F, 0.911F, D), PartPose.offsetAndRotation(0.0F, -46.0F, 16.0F, 0.7854F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r503", CubeListBuilder.create()
            .texOffs(368, 249).addBox(-7.4F, -1.7F, -0.4555F, 14.8F, 1.7F, 0.911F, D), PartPose.offsetAndRotation(0.0F, -46.0F, 16.0F, 1.309F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r504", CubeListBuilder.create()
            .texOffs(400, 249).addBox(-7.4F, -1.7F, -0.4555F, 14.8F, 1.7F, 0.911F, D), PartPose.offsetAndRotation(0.0F, -46.0F, 16.0F, 1.8326F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r505", CubeListBuilder.create()
            .texOffs(432, 249).addBox(-7.4F, -1.7F, -0.4555F, 14.8F, 1.7F, 0.911F, D), PartPose.offsetAndRotation(0.0F, -46.0F, 16.0F, 2.3562F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r506", CubeListBuilder.create()
            .texOffs(464, 249).addBox(-7.4F, -1.7F, -0.4555F, 14.8F, 1.7F, 0.911F, D), PartPose.offsetAndRotation(0.0F, -46.0F, 16.0F, 2.8798F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r507", CubeListBuilder.create()
            .texOffs(105, 240).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(7.4F, -46.0F, 16.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r508", CubeListBuilder.create()
            .texOffs(113, 240).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-7.4F, -46.0F, 16.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r509", CubeListBuilder.create()
            .texOffs(320, 261).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(5.4F, -27.6F, 2.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r510", CubeListBuilder.create()
            .texOffs(326, 261).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-5.4F, -27.6F, 2.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r511", CubeListBuilder.create()
            .texOffs(487, 212).addBox(-4.6F, -3.2F, -0.8574F, 9.2F, 3.2F, 1.7149F, D), PartPose.offsetAndRotation(0.0F, -46.6F, 28.0F, -2.8798F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r512", CubeListBuilder.create()
            .texOffs(242, 217).addBox(-4.6F, -3.2F, -0.8574F, 9.2F, 3.2F, 1.7149F, D), PartPose.offsetAndRotation(0.0F, -46.6F, 28.0F, -2.3562F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r513", CubeListBuilder.create()
            .texOffs(264, 217).addBox(-4.6F, -3.2F, -0.8574F, 9.2F, 3.2F, 1.7149F, D), PartPose.offsetAndRotation(0.0F, -46.6F, 28.0F, -1.8326F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r514", CubeListBuilder.create()
            .texOffs(286, 217).addBox(-4.6F, -3.2F, -0.8574F, 9.2F, 3.2F, 1.7149F, D), PartPose.offsetAndRotation(0.0F, -46.6F, 28.0F, -1.309F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r515", CubeListBuilder.create()
            .texOffs(308, 217).addBox(-4.6F, -3.2F, -0.8574F, 9.2F, 3.2F, 1.7149F, D), PartPose.offsetAndRotation(0.0F, -46.6F, 28.0F, -0.7854F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r516", CubeListBuilder.create()
            .texOffs(330, 217).addBox(-4.6F, -3.2F, -0.8574F, 9.2F, 3.2F, 1.7149F, D), PartPose.offsetAndRotation(0.0F, -46.6F, 28.0F, -0.2618F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r517", CubeListBuilder.create()
            .texOffs(352, 217).addBox(-4.6F, -3.2F, -0.8574F, 9.2F, 3.2F, 1.7149F, D), PartPose.offsetAndRotation(0.0F, -46.6F, 28.0F, 0.2618F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r518", CubeListBuilder.create()
            .texOffs(374, 217).addBox(-4.6F, -3.2F, -0.8574F, 9.2F, 3.2F, 1.7149F, D), PartPose.offsetAndRotation(0.0F, -46.6F, 28.0F, 0.7854F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r519", CubeListBuilder.create()
            .texOffs(396, 217).addBox(-4.6F, -3.2F, -0.8574F, 9.2F, 3.2F, 1.7149F, D), PartPose.offsetAndRotation(0.0F, -46.6F, 28.0F, 1.309F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r520", CubeListBuilder.create()
            .texOffs(418, 217).addBox(-4.6F, -3.2F, -0.8574F, 9.2F, 3.2F, 1.7149F, D), PartPose.offsetAndRotation(0.0F, -46.6F, 28.0F, 1.8326F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r521", CubeListBuilder.create()
            .texOffs(440, 217).addBox(-4.6F, -3.2F, -0.8574F, 9.2F, 3.2F, 1.7149F, D), PartPose.offsetAndRotation(0.0F, -46.6F, 28.0F, 2.3562F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r522", CubeListBuilder.create()
            .texOffs(462, 217).addBox(-4.6F, -3.2F, -0.8574F, 9.2F, 3.2F, 1.7149F, D), PartPose.offsetAndRotation(0.0F, -46.6F, 28.0F, 2.8798F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r523", CubeListBuilder.create()
            .texOffs(209, 194).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(4.6F, -46.6F, 28.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r524", CubeListBuilder.create()
            .texOffs(223, 194).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, N), PartPose.offsetAndRotation(-4.6F, -46.6F, 28.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r525", CubeListBuilder.create()
            .texOffs(371, 206).addBox(-1.1254F, -4.2F, -0.5F, 2.2508F, 4.2F, 1.0F, D), PartPose.offsetAndRotation(5.1F, -46.6F, 28.0F, -1.5708F, -1.309F, 1.5708F));
        trim.addOrReplaceChild("r526", CubeListBuilder.create()
            .texOffs(378, 206).addBox(-1.1254F, -4.2F, -0.5F, 2.2508F, 4.2F, 1.0F, D), PartPose.offsetAndRotation(5.1F, -46.6F, 28.0F, -1.5708F, -0.7854F, 1.5708F));
        trim.addOrReplaceChild("r527", CubeListBuilder.create()
            .texOffs(385, 206).addBox(-1.1254F, -4.2F, -0.5F, 2.2508F, 4.2F, 1.0F, D), PartPose.offsetAndRotation(5.1F, -46.6F, 28.0F, -1.5708F, -0.2618F, 1.5708F));
        trim.addOrReplaceChild("r528", CubeListBuilder.create()
            .texOffs(392, 206).addBox(-1.1254F, -4.2F, -0.5F, 2.2508F, 4.2F, 1.0F, D), PartPose.offsetAndRotation(5.1F, -46.6F, 28.0F, -1.5708F, 0.2618F, 1.5708F));
        trim.addOrReplaceChild("r529", CubeListBuilder.create()
            .texOffs(399, 206).addBox(-1.1254F, -4.2F, -0.5F, 2.2508F, 4.2F, 1.0F, D), PartPose.offsetAndRotation(5.1F, -46.6F, 28.0F, -1.5708F, 0.7854F, 1.5708F));
        trim.addOrReplaceChild("r530", CubeListBuilder.create()
            .texOffs(406, 206).addBox(-1.1254F, -4.2F, -0.5F, 2.2508F, 4.2F, 1.0F, D), PartPose.offsetAndRotation(5.1F, -46.6F, 28.0F, -1.5708F, 1.309F, 1.5708F));
        trim.addOrReplaceChild("r531", CubeListBuilder.create()
            .texOffs(413, 206).addBox(-1.1254F, -4.2F, -0.5F, 2.2508F, 4.2F, 1.0F, D), PartPose.offsetAndRotation(5.1F, -46.6F, 28.0F, 1.5708F, 1.309F, -1.5708F));
        trim.addOrReplaceChild("r532", CubeListBuilder.create()
            .texOffs(420, 206).addBox(-1.1254F, -4.2F, -0.5F, 2.2508F, 4.2F, 1.0F, D), PartPose.offsetAndRotation(5.1F, -46.6F, 28.0F, 1.5708F, 0.7854F, -1.5708F));
        trim.addOrReplaceChild("r533", CubeListBuilder.create()
            .texOffs(427, 206).addBox(-1.1254F, -4.2F, -0.5F, 2.2508F, 4.2F, 1.0F, D), PartPose.offsetAndRotation(5.1F, -46.6F, 28.0F, 1.5708F, 0.2618F, -1.5708F));
        trim.addOrReplaceChild("r534", CubeListBuilder.create()
            .texOffs(434, 206).addBox(-1.1254F, -4.2F, -0.5F, 2.2508F, 4.2F, 1.0F, D), PartPose.offsetAndRotation(5.1F, -46.6F, 28.0F, 1.5708F, -0.2618F, -1.5708F));
        trim.addOrReplaceChild("r535", CubeListBuilder.create()
            .texOffs(441, 206).addBox(-1.1254F, -4.2F, -0.5F, 2.2508F, 4.2F, 1.0F, D), PartPose.offsetAndRotation(5.1F, -46.6F, 28.0F, 1.5708F, -0.7854F, -1.5708F));
        trim.addOrReplaceChild("r536", CubeListBuilder.create()
            .texOffs(448, 206).addBox(-1.1254F, -4.2F, -0.5F, 2.2508F, 4.2F, 1.0F, D), PartPose.offsetAndRotation(5.1F, -46.6F, 28.0F, 1.5708F, -1.309F, -1.5708F));
        trim.addOrReplaceChild("r537", CubeListBuilder.create()
            .texOffs(400, 170).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(4.6F, -46.6F, 28.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r538", CubeListBuilder.create()
            .texOffs(418, 170).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(5.6F, -46.6F, 28.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r539", CubeListBuilder.create()
            .texOffs(455, 206).addBox(-1.1254F, -4.2F, -0.5F, 2.2508F, 4.2F, 1.0F, D), PartPose.offsetAndRotation(-5.1F, -46.6F, 28.0F, -1.5708F, -1.309F, 1.5708F));
        trim.addOrReplaceChild("r540", CubeListBuilder.create()
            .texOffs(462, 206).addBox(-1.1254F, -4.2F, -0.5F, 2.2508F, 4.2F, 1.0F, D), PartPose.offsetAndRotation(-5.1F, -46.6F, 28.0F, -1.5708F, -0.7854F, 1.5708F));
        trim.addOrReplaceChild("r541", CubeListBuilder.create()
            .texOffs(469, 206).addBox(-1.1254F, -4.2F, -0.5F, 2.2508F, 4.2F, 1.0F, D), PartPose.offsetAndRotation(-5.1F, -46.6F, 28.0F, -1.5708F, -0.2618F, 1.5708F));
        trim.addOrReplaceChild("r542", CubeListBuilder.create()
            .texOffs(476, 206).addBox(-1.1254F, -4.2F, -0.5F, 2.2508F, 4.2F, 1.0F, D), PartPose.offsetAndRotation(-5.1F, -46.6F, 28.0F, -1.5708F, 0.2618F, 1.5708F));
        trim.addOrReplaceChild("r543", CubeListBuilder.create()
            .texOffs(483, 206).addBox(-1.1254F, -4.2F, -0.5F, 2.2508F, 4.2F, 1.0F, D), PartPose.offsetAndRotation(-5.1F, -46.6F, 28.0F, -1.5708F, 0.7854F, 1.5708F));
        trim.addOrReplaceChild("r544", CubeListBuilder.create()
            .texOffs(490, 206).addBox(-1.1254F, -4.2F, -0.5F, 2.2508F, 4.2F, 1.0F, D), PartPose.offsetAndRotation(-5.1F, -46.6F, 28.0F, -1.5708F, 1.309F, 1.5708F));
        trim.addOrReplaceChild("r545", CubeListBuilder.create()
            .texOffs(497, 206).addBox(-1.1254F, -4.2F, -0.5F, 2.2508F, 4.2F, 1.0F, D), PartPose.offsetAndRotation(-5.1F, -46.6F, 28.0F, 1.5708F, 1.309F, -1.5708F));
        trim.addOrReplaceChild("r546", CubeListBuilder.create()
            .texOffs(504, 206).addBox(-1.1254F, -4.2F, -0.5F, 2.2508F, 4.2F, 1.0F, D), PartPose.offsetAndRotation(-5.1F, -46.6F, 28.0F, 1.5708F, 0.7854F, -1.5708F));
        trim.addOrReplaceChild("r547", CubeListBuilder.create()
            .texOffs(0, 207).addBox(-1.1254F, -4.2F, -0.5F, 2.2508F, 4.2F, 1.0F, D), PartPose.offsetAndRotation(-5.1F, -46.6F, 28.0F, 1.5708F, 0.2618F, -1.5708F));
        trim.addOrReplaceChild("r548", CubeListBuilder.create()
            .texOffs(7, 207).addBox(-1.1254F, -4.2F, -0.5F, 2.2508F, 4.2F, 1.0F, D), PartPose.offsetAndRotation(-5.1F, -46.6F, 28.0F, 1.5708F, -0.2618F, -1.5708F));
        trim.addOrReplaceChild("r549", CubeListBuilder.create()
            .texOffs(14, 207).addBox(-1.1254F, -4.2F, -0.5F, 2.2508F, 4.2F, 1.0F, D), PartPose.offsetAndRotation(-5.1F, -46.6F, 28.0F, 1.5708F, -0.7854F, -1.5708F));
        trim.addOrReplaceChild("r550", CubeListBuilder.create()
            .texOffs(21, 207).addBox(-1.1254F, -4.2F, -0.5F, 2.2508F, 4.2F, 1.0F, D), PartPose.offsetAndRotation(-5.1F, -46.6F, 28.0F, 1.5708F, -1.309F, -1.5708F));
        trim.addOrReplaceChild("r551", CubeListBuilder.create()
            .texOffs(436, 170).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(-4.6F, -46.6F, 28.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r552", CubeListBuilder.create()
            .texOffs(454, 170).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(-5.6F, -46.6F, 28.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r553", CubeListBuilder.create()
            .texOffs(298, 50).addBox(-13.4834F, -14.0708F, 0.0F, 26.6F, 21.6064F, 0.0F, N), PartPose.offsetAndRotation(20.2916F, -40.5224F, -8.1167F, -0.0243F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r554", CubeListBuilder.create()
            .texOffs(52, 52).addBox(-13.1166F, -14.0708F, 0.0F, 26.6F, 21.6064F, 0.0F, N), PartPose.offsetAndRotation(7.7084F, -40.5224F, -8.1167F, -0.0243F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r555", CubeListBuilder.create()
            .texOffs(0, 122).addBox(-8.5571F, -6.5208F, 0.0F, 17.0528F, 13.7389F, 0.0F, N), PartPose.offsetAndRotation(20.4343F, -44.9451F, -12.454F, 1.5708F, -0.0878F, -1.5951F));
        trim.addOrReplaceChild("r556", CubeListBuilder.create()
            .texOffs(35, 122).addBox(-8.4957F, -6.5208F, 0.0F, 17.0528F, 13.7389F, 0.0F, N), PartPose.offsetAndRotation(7.5657F, -44.9451F, -12.454F, 1.5708F, 0.0878F, 1.5951F));
        trim.addOrReplaceChild("r557", CubeListBuilder.create()
            .texOffs(282, 179).addBox(-7.822F, -3.6784F, 0.0F, 15.6469F, 7.5066F, 0.0F, N), PartPose.offsetAndRotation(20.4294F, -45.1451F, -0.629F, -1.5708F, -0.0193F, 1.5465F));
        trim.addOrReplaceChild("r558", CubeListBuilder.create()
            .texOffs(314, 179).addBox(-7.8249F, -3.6784F, 0.0F, 15.6469F, 7.5066F, 0.0F, N), PartPose.offsetAndRotation(7.5706F, -45.1451F, -0.629F, -1.5708F, 0.0193F, -1.5465F));
        trim.addOrReplaceChild("r559", CubeListBuilder.create()
            .texOffs(382, 268).addBox(-8.1524F, -0.8F, 0.0F, 16.3048F, 1.6F, 0.0F, N), PartPose.offsetAndRotation(20.7542F, -44.9529F, -5.108F, -1.5708F, 0.0F, 1.5465F));
        trim.addOrReplaceChild("r560", CubeListBuilder.create()
            .texOffs(415, 268).addBox(-8.1524F, -0.8F, 0.0F, 16.3048F, 1.6F, 0.0F, N), PartPose.offsetAndRotation(7.2458F, -44.9529F, -5.108F, 1.5708F, 0.0F, 1.5951F));
        trim.addOrReplaceChild("r561", CubeListBuilder.create()
            .texOffs(224, 135).addBox(-10.4756F, -5.8483F, 0.0F, 20.939F, 12.1964F, 0.0F, N), PartPose.offsetAndRotation(14.0F, -44.2907F, -20.6804F, -0.0019F, -0.0775F, -1.5465F));
        trim.addOrReplaceChild("r562", CubeListBuilder.create()
            .texOffs(314, 135).addBox(-10.4358F, -5.8483F, 0.0F, 20.8838F, 12.1964F, 0.0F, N), PartPose.offsetAndRotation(14.0F, -44.2971F, 4.63F, 3.141F, -0.0243F, 1.5951F));
        trim.addOrReplaceChild("r563", CubeListBuilder.create()
            .texOffs(224, 148).addBox(-11.55F, -5.9F, 0.0F, 23.1F, 11.8F, 0.0F, N), PartPose.offsetAndRotation(14.0F, -54.25F, -7.75F, 1.5708F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r564", CubeListBuilder.create()
            .texOffs(454, 212).addBox(-6.1F, -0.45F, -2.0F, 12.2F, 0.9F, 4.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.0F, -55.65F, -21.2F, 0.1047F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r565", CubeListBuilder.create()
            .texOffs(28, 207).addBox(-1.2F, -2.5F, -0.5F, 2.4F, 5.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(23.6F, -46.7F, -22.3F, 0.0F, -0.1396F, 0.0F));
        trim.addOrReplaceChild("r566", CubeListBuilder.create()
            .texOffs(35, 207).addBox(-1.2F, -2.5F, -0.5F, 2.4F, 5.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(4.4F, -46.7F, -22.3F, 0.0F, 0.1396F, 0.0F));
        trim.addOrReplaceChild("r567", CubeListBuilder.create()
            .texOffs(472, 170).addBox(-3.7F, -3.35F, -0.7F, 7.4F, 6.7F, 1.4F, NDU), PartPose.offsetAndRotation(13.0F, -35.1F, -7.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r568", CubeListBuilder.create()
            .texOffs(491, 120).addBox(9.4F, -47.0F, -4.7F, 7.2F, 11.6F, 1.4F, NSWE)
            .texOffs(506, 147).addBox(15.8F, -45.0F, -5.5F, 1.0F, 8.4F, 2.0F, NSWED)
            .texOffs(506, 158).addBox(9.2F, -45.0F, -5.5F, 1.0F, 8.4F, 2.0F, NSWED)
            .texOffs(244, 222).addBox(10.9F, -51.3F, -4.9F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0997F, -7.4519F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r569", CubeListBuilder.create()
            .texOffs(156, 240).addBox(-1.0F, -1.7F, -0.3F, 2.0F, 3.4F, 0.6F, NWEDU), PartPose.offsetAndRotation(14.9F, -30.3F, -17.3F, -1.9897F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r570", CubeListBuilder.create()
            .texOffs(162, 240).addBox(-1.0F, -1.7F, -0.3F, 2.0F, 3.4F, 0.6F, NWEU), PartPose.offsetAndRotation(11.1F, -30.3F, -17.3F, -1.9897F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r571", CubeListBuilder.create()
            .texOffs(300, 222).addBox(6.8F, -43.6F, -17.9F, 4.4F, 3.6F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(13.1433F, -4.5355F, 9.563F, 0.2094F, 0.4887F, 0.0F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(42, 207).addBox(20.82F, -34.8F, -20.58F, 0.2F, 5.6F, 0.36F, CubeDeformation.NONE)
            .texOffs(44, 207).addBox(20.82F, -34.8F, -5.388F, 0.2F, 5.6F, 0.36F, CubeDeformation.NONE)
            .texOffs(95, 264).addBox(20.75F, -32.3F, -5.508F, 0.7F, 1.8F, 1.0F, CubeDeformation.NONE)
            .texOffs(99, 264).addBox(20.75F, -51.5F, -5.508F, 0.7F, 1.8F, 1.0F, CubeDeformation.NONE)
            .texOffs(427, 272).addBox(9.405F, -35.2F, -22.1F, 1.6F, 1.2F, 0.6F, CubeDeformation.NONE), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r572", CubeListBuilder.create()
            .texOffs(144, 272).addBox(-2.6F, -0.95F, -0.3935F, 5.2F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-16.4F, -49.4F, 13.0F, -1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r573", CubeListBuilder.create()
            .texOffs(156, 272).addBox(-2.6F, -0.95F, -0.3935F, 5.2F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-16.4F, -49.4F, 13.0F, -0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r574", CubeListBuilder.create()
            .texOffs(168, 272).addBox(-2.6F, -0.95F, -0.3935F, 5.2F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-16.4F, -49.4F, 13.0F, 0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r575", CubeListBuilder.create()
            .texOffs(180, 272).addBox(-2.6F, -0.95F, -0.3935F, 5.2F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-16.4F, -49.4F, 13.0F, 1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r576", CubeListBuilder.create()
            .texOffs(192, 272).addBox(-2.6F, -0.95F, -0.3935F, 5.2F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-16.4F, -49.4F, 13.0F, 1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r577", CubeListBuilder.create()
            .texOffs(204, 272).addBox(-2.6F, -0.95F, -0.3935F, 5.2F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-16.4F, -49.4F, 13.0F, 2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r578", CubeListBuilder.create()
            .texOffs(216, 272).addBox(-2.6F, -0.95F, -0.3935F, 5.2F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-16.4F, -49.4F, 13.0F, -2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r579", CubeListBuilder.create()
            .texOffs(228, 272).addBox(-2.6F, -0.95F, -0.3935F, 5.2F, 0.95F, 0.787F, D), PartPose.offsetAndRotation(-16.4F, -49.4F, 13.0F, -1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r580", CubeListBuilder.create()
            .texOffs(144, 252).addBox(-5.4F, -1.4F, -0.4549F, 10.8F, 1.4F, 0.9098F, D), PartPose.offsetAndRotation(0.0F, -27.6F, 2.0F, -2.8274F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r581", CubeListBuilder.create()
            .texOffs(168, 252).addBox(-5.4F, -1.4F, -0.4549F, 10.8F, 1.4F, 0.9098F, D), PartPose.offsetAndRotation(0.0F, -27.6F, 2.0F, -2.1991F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r582", CubeListBuilder.create()
            .texOffs(240, 252).addBox(-5.4F, -1.4F, -0.4549F, 10.8F, 1.4F, 0.9098F, D), PartPose.offsetAndRotation(0.0F, -27.6F, 2.0F, -0.3142F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r583", CubeListBuilder.create()
            .texOffs(264, 252).addBox(-5.4F, -1.4F, -0.4549F, 10.8F, 1.4F, 0.9098F, D), PartPose.offsetAndRotation(0.0F, -27.6F, 2.0F, 0.3142F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r584", CubeListBuilder.create()
            .texOffs(336, 252).addBox(-5.4F, -1.4F, -0.4549F, 10.8F, 1.4F, 0.9098F, D), PartPose.offsetAndRotation(0.0F, -27.6F, 2.0F, 2.1991F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r585", CubeListBuilder.create()
            .texOffs(360, 252).addBox(-5.4F, -1.4F, -0.4549F, 10.8F, 1.4F, 0.9098F, D), PartPose.offsetAndRotation(0.0F, -27.6F, 2.0F, 2.8274F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r586", CubeListBuilder.create()
            .texOffs(58, 270).addBox(-6.8F, -0.42F, -0.42F, 13.6F, 0.84F, 0.84F, NSWDU), PartPose.offsetAndRotation(19.8F, -35.2F, 10.0F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r587", CubeListBuilder.create()
            .texOffs(87, 270).addBox(-6.8F, -0.42F, -0.42F, 13.6F, 0.84F, 0.84F, NSWDU), PartPose.offsetAndRotation(19.8F, -35.2F, 21.6F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r588", CubeListBuilder.create()
            .texOffs(116, 270).addBox(-5.8F, -0.38F, -0.38F, 11.6F, 0.76F, 0.76F, NSDU), PartPose.offsetAndRotation(19.8F, -35.2F, 15.8F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r589", CubeListBuilder.create()
            .texOffs(141, 270).addBox(-5.8F, -0.38F, -0.38F, 11.6F, 0.76F, 0.76F, CubeDeformation.NONE), PartPose.offsetAndRotation(19.8F, -42.0F, 15.8F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r590", CubeListBuilder.create()
            .texOffs(248, 268).addBox(-7.9831F, -0.56F, -0.36F, 15.9662F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(20.4151F, -44.9113F, -18.6215F, -1.5708F, 0.0878F, 1.5465F));
        trim_detail.addOrReplaceChild("r591", CubeListBuilder.create()
            .texOffs(282, 268).addBox(-7.9831F, -0.56F, -0.36F, 15.9662F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(7.5849F, -44.9113F, -18.6215F, -1.5708F, 0.0878F, 1.5951F));
        trim_detail.addOrReplaceChild("r592", CubeListBuilder.create()
            .texOffs(316, 268).addBox(-7.7537F, -0.56F, -0.36F, 15.5075F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(20.4096F, -45.1373F, 2.6701F, -1.5708F, 0.0193F, -1.5951F));
        trim_detail.addOrReplaceChild("r593", CubeListBuilder.create()
            .texOffs(349, 268).addBox(-7.7537F, -0.56F, -0.36F, 15.5075F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(7.5904F, -45.1373F, 2.6701F, -1.5708F, 0.0193F, -1.5465F));
        trim_detail.addOrReplaceChild("r594", CubeListBuilder.create()
            .texOffs(199, 266).addBox(-10.3341F, -0.42F, -0.3F, 20.6681F, 0.84F, 0.6F, SWEDU), PartPose.offsetAndRotation(20.0502F, -44.2854F, -20.45F, -1.5708F, 0.0775F, 1.5465F));
        trim_detail.addOrReplaceChild("r595", CubeListBuilder.create()
            .texOffs(242, 266).addBox(-10.334F, -0.42F, -0.3F, 20.6681F, 0.84F, 0.6F, NWDU), PartPose.offsetAndRotation(7.9498F, -44.2854F, -20.45F, -1.5708F, 0.0775F, 1.5951F));
        trim_detail.addOrReplaceChild("r596", CubeListBuilder.create()
            .texOffs(285, 266).addBox(-10.3061F, -0.42F, -0.3F, 20.6121F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(20.0502F, -44.2854F, 4.4F, -1.5708F, -0.0243F, 1.5465F));
        trim_detail.addOrReplaceChild("r597", CubeListBuilder.create()
            .texOffs(328, 266).addBox(-10.306F, -0.42F, -0.3F, 20.6121F, 0.84F, 0.6F, NWDU), PartPose.offsetAndRotation(7.9498F, -44.2854F, 4.4F, -1.5708F, -0.0243F, 1.5951F));
        trim_detail.addOrReplaceChild("r598", CubeListBuilder.create()
            .texOffs(453, 264).addBox(-10.334F, -0.24F, -0.5F, 20.6681F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(19.45F, -44.3F, -20.8F, -1.5708F, 0.0775F, 1.5465F));
        trim_detail.addOrReplaceChild("r599", CubeListBuilder.create()
            .texOffs(0, 265).addBox(-10.334F, -0.24F, -0.5F, 20.6681F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(8.55F, -44.3F, -20.8F, -1.5708F, 0.0775F, 1.5951F));
        trim_detail.addOrReplaceChild("r600", CubeListBuilder.create()
            .texOffs(111, 266).addBox(-10.3061F, -0.24F, -0.5F, 20.6121F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(19.45F, -44.3F, 4.75F, -1.5708F, -0.0243F, 1.5465F));
        trim_detail.addOrReplaceChild("r601", CubeListBuilder.create()
            .texOffs(155, 266).addBox(-10.3061F, -0.24F, -0.5F, 20.6121F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(8.55F, -44.3F, 4.75F, -1.5708F, -0.0243F, 1.5951F));
        trim_detail.addOrReplaceChild("r602", CubeListBuilder.create()
            .texOffs(410, 272).addBox(-8.308F, -33.1F, -21.55F, 2.3F, 1.1F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r603", CubeListBuilder.create()
            .texOffs(211, 268).addBox(-8.8026F, -0.4F, -0.4F, 17.6051F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(21.95F, -39.8F, -18.85F, -1.5708F, 0.017F, 1.5538F));
        trim_detail.addOrReplaceChild("r604", CubeListBuilder.create()
            .texOffs(417, 272).addBox(-0.7F, -0.35F, -0.35F, 1.4F, 0.7F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(21.4F, -31.0F, -18.9F, -3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r605", CubeListBuilder.create()
            .texOffs(422, 272).addBox(-0.7F, -0.35F, -0.35F, 1.4F, 0.7F, 0.7F, NSWDU), PartPose.offsetAndRotation(21.4F, -48.6F, -18.9F, -3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r606", CubeListBuilder.create()
            .texOffs(480, 272).addBox(-3.0057F, -0.22F, -0.22F, 6.0115F, 0.44F, 0.44F, NSWDU), PartPose.offsetAndRotation(12.4475F, -36.6F, -21.775F, 3.1193F, 0.025F, 2.4133F));
        trim_detail.addOrReplaceChild("r607", CubeListBuilder.create()
            .texOffs(394, 272).addBox(-1.4765F, -0.3F, -0.3F, 2.953F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(22.1F, -49.1F, -21.5F, 2.9466F, -0.4939F, -2.7468F));
        trim_detail.addOrReplaceChild("r608", CubeListBuilder.create()
            .texOffs(402, 272).addBox(-1.4765F, -0.3F, -0.3F, 2.953F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(5.9F, -49.1F, -21.5F, 0.195F, -0.4939F, -0.3948F));
        trim_detail.addOrReplaceChild("r609", CubeListBuilder.create()
            .texOffs(453, 270).addBox(10.2F, -47.7F, -4.5F, 5.6F, 0.7F, 1.1F, NSWED)
            .texOffs(509, 266).addBox(13.9F, -49.0F, -4.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(509, 268).addBox(11.7F, -49.0F, -4.1F, 0.4F, 1.4F, 0.4F, NSWE)
            .texOffs(99, 161).addBox(16.5F, -47.5F, -3.3F, 0.8F, 9.5F, 0.15F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0997F, -7.4519F, -0.2094F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r610", CubeListBuilder.create()
            .texOffs(103, 264).addBox(17.6F, 9.7F, -39.6F, 1.4F, 1.8F, 0.4F, NWEDU)
            .texOffs(107, 264).addBox(7.0F, 9.7F, -39.6F, 1.4F, 1.8F, 0.4F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r611", CubeListBuilder.create()
            .texOffs(235, 274).addBox(-1.3F, -0.25F, -0.25F, 2.6F, 0.5F, 0.5F, NSDU), PartPose.offsetAndRotation(18.3F, -40.4803F, -10.3743F, -1.5708F, 0.1745F, 1.5708F));
        trim_detail.addOrReplaceChild("r612", CubeListBuilder.create()
            .texOffs(356, 261).addBox(17.6F, -43.1F, -11.3F, 1.4F, 1.5F, 1.4F, CubeDeformation.NONE)
            .texOffs(362, 261).addBox(7.0F, -43.1F, -11.3F, 1.4F, 1.5F, 1.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 1.2451F, -6.968F, -0.1745F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r613", CubeListBuilder.create()
            .texOffs(242, 274).addBox(-1.3F, -0.25F, -0.25F, 2.6F, 0.5F, 0.5F, NSDU), PartPose.offsetAndRotation(7.7F, -40.4803F, -10.3743F, -1.5708F, 0.1745F, 1.5708F));
        trim_detail.addOrReplaceChild("r614", CubeListBuilder.create()
            .texOffs(166, 270).addBox(-4.8F, -0.4F, -0.4F, 9.6F, 0.8F, 0.8F, NWDU), PartPose.offsetAndRotation(9.0F, -35.2F, -17.6F, -1.5708F, 0.0F, 1.5708F));
    }

    private static void body(PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(70, 121).addBox(-20.8F, -40.4F, 22.0F, 41.6F, 13.6F, 0.0F, N)
            .texOffs(195, 264).addBox(-20.8F, -42.2F, 22.0F, 41.6F, 1.8F, 0.0F, N), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r615", CubeListBuilder.create()
            .texOffs(314, 170).addBox(-5.7F, -4.5F, 0.0F, 11.4F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(-13.7F, -34.1F, -13.0F, 0.0F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r616", CubeListBuilder.create()
            .texOffs(304, 258).addBox(-4.5F, -1.4087F, 0.0F, 9.0F, 2.8174F, 0.0F, N), PartPose.offsetAndRotation(-13.7F, -40.9F, -12.12F, -0.6747F, 0.0F, 0.0F));
        body.addOrReplaceChild("r617", CubeListBuilder.create()
            .texOffs(179, 236).addBox(-5.7F, -1.5556F, 0.0F, 11.4F, 3.1113F, 0.0F, N), PartPose.offsetAndRotation(-19.3F, -34.1F, -11.9F, 0.7854F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r618", CubeListBuilder.create()
            .texOffs(128, 240).addBox(-1.5556F, -1.661F, 0.0F, 3.1113F, 3.3219F, 0.0F, N), PartPose.offsetAndRotation(-18.42F, -40.9F, -11.02F, -0.847F, 0.7854F, 0.0F));
        body.addOrReplaceChild("r619", CubeListBuilder.create()
            .texOffs(0, 136).addBox(-15.3F, -5.7F, 0.0F, 30.6F, 11.4F, 0.0F, N), PartPose.offsetAndRotation(-20.4F, -34.1F, 4.5F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r620", CubeListBuilder.create()
            .texOffs(192, 246).addBox(-15.3F, -1.4087F, 0.0F, 30.6F, 2.8174F, 0.0F, N), PartPose.offsetAndRotation(-19.52F, -40.9F, 4.5F, -0.6747F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r621", CubeListBuilder.create()
            .texOffs(202, 236).addBox(-5.7F, -1.5556F, 0.0F, 11.4F, 3.1113F, 0.0F, N), PartPose.offsetAndRotation(-19.3F, -34.1F, 20.9F, 2.3562F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r622", CubeListBuilder.create()
            .texOffs(135, 240).addBox(-1.5556F, -1.661F, 0.0F, 3.1113F, 3.3219F, 0.0F, N), PartPose.offsetAndRotation(-18.42F, -40.9F, 20.02F, 2.2946F, 0.7854F, -3.1416F));
        body.addOrReplaceChild("r623", CubeListBuilder.create()
            .texOffs(337, 170).addBox(-5.7F, -4.5F, 0.0F, 11.4F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(-13.7F, -34.1F, 22.0F, -3.1416F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r624", CubeListBuilder.create()
            .texOffs(322, 258).addBox(-4.5F, -1.4087F, 0.0F, 9.0F, 2.8174F, 0.0F, N), PartPose.offsetAndRotation(-13.7F, -40.9F, 21.12F, 2.4669F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r625", CubeListBuilder.create()
            .texOffs(225, 236).addBox(-5.7F, -1.5556F, 0.0F, 11.4F, 3.1113F, 0.0F, N), PartPose.offsetAndRotation(-8.1F, -34.1F, 20.9F, -2.3562F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r626", CubeListBuilder.create()
            .texOffs(142, 240).addBox(-1.5556F, -1.661F, 0.0F, 3.1113F, 3.3219F, 0.0F, N), PartPose.offsetAndRotation(-8.98F, -40.9F, 20.02F, 2.2946F, -0.7854F, -3.1416F));
        body.addOrReplaceChild("r627", CubeListBuilder.create()
            .texOffs(0, 148).addBox(-15.3F, -5.7F, 0.0F, 30.6F, 11.4F, 0.0F, N), PartPose.offsetAndRotation(-7.0F, -34.1F, 4.5F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r628", CubeListBuilder.create()
            .texOffs(254, 246).addBox(-15.3F, -1.4087F, 0.0F, 30.6F, 2.8174F, 0.0F, N), PartPose.offsetAndRotation(-7.88F, -40.9F, 4.5F, -0.6747F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r629", CubeListBuilder.create()
            .texOffs(248, 236).addBox(-5.7F, -1.5556F, 0.0F, 11.4F, 3.1113F, 0.0F, N), PartPose.offsetAndRotation(-8.1F, -34.1F, -11.9F, -0.7854F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r630", CubeListBuilder.create()
            .texOffs(149, 240).addBox(-1.5556F, -1.661F, 0.0F, 3.1113F, 3.3219F, 0.0F, N), PartPose.offsetAndRotation(-8.98F, -40.9F, -11.02F, -0.847F, -0.7854F, 0.0F));
        body.addOrReplaceChild("r631", CubeListBuilder.create()
            .texOffs(180, 160).addBox(-15.74F, -4.94F, 0.0F, 31.48F, 9.88F, 0.0F, N), PartPose.offsetAndRotation(-13.7F, -42.0F, 4.5F, -1.5708F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r632", CubeListBuilder.create()
            .texOffs(187, 270).addBox(-4.5266F, -0.7807F, 0.0F, 9.0533F, 1.5614F, 0.0F, N), PartPose.offsetAndRotation(-20.1F, -26.2F, 26.5F, -2.4473F, 1.5264F, -3.1416F));
        body.addOrReplaceChild("r633", CubeListBuilder.create()
            .texOffs(206, 270).addBox(-4.5266F, -0.7807F, 0.0F, 9.0533F, 1.5614F, 0.0F, N), PartPose.offsetAndRotation(20.1F, -26.2F, 26.5F, -2.4473F, -1.5264F, 3.1416F));
        body.addOrReplaceChild("r634", CubeListBuilder.create()
            .texOffs(448, 160).addBox(-6.8F, -4.5044F, 0.0F, 13.6F, 9.0089F, 0.0F, N), PartPose.offsetAndRotation(-20.6F, -33.6F, 26.5F, 1.6152F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r635", CubeListBuilder.create()
            .texOffs(476, 160).addBox(-6.8F, -4.5044F, 0.0F, 13.6F, 9.0089F, 0.0F, N), PartPose.offsetAndRotation(20.6F, -33.6F, 26.5F, -1.6152F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r636", CubeListBuilder.create()
            .texOffs(228, 258).addBox(-4.54F, -1.2036F, 0.0F, 9.0799F, 2.4073F, 0.0F, N), PartPose.offsetAndRotation(-19.8F, -41.3F, 26.5F, 2.4154F, 1.5264F, -3.1416F));
        body.addOrReplaceChild("r637", CubeListBuilder.create()
            .texOffs(247, 258).addBox(-4.54F, -1.2036F, 0.0F, 9.0799F, 2.4073F, 0.0F, N), PartPose.offsetAndRotation(19.8F, -41.3F, 26.5F, 2.4154F, -1.5264F, 3.1416F));
        body.addOrReplaceChild("r638", CubeListBuilder.create()
            .texOffs(266, 258).addBox(-4.5577F, -1.2638F, 0.0F, 9.1154F, 2.5276F, 0.0F, N), PartPose.offsetAndRotation(-17.8F, -42.6F, 26.5F, -1.8928F, -1.5264F, 0.0F));
        body.addOrReplaceChild("r639", CubeListBuilder.create()
            .texOffs(285, 258).addBox(-4.5577F, -1.2638F, 0.0F, 9.1154F, 2.5276F, 0.0F, N), PartPose.offsetAndRotation(17.8F, -42.6F, 26.5F, -1.8928F, 1.5264F, 0.0F));
        body.addOrReplaceChild("r640", CubeListBuilder.create()
            .texOffs(196, 170).addBox(-16.8F, -4.5F, 0.0F, 33.6F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -43.0F, 26.5F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r641", CubeListBuilder.create()
            .texOffs(288, 272).addBox(-2.642F, -0.7613F, 0.0F, 5.2841F, 1.5227F, 0.0F, N), PartPose.offsetAndRotation(-18.8F, -26.4F, 33.2F, -2.6744F, 1.1006F, 2.9617F));
        body.addOrReplaceChild("r642", CubeListBuilder.create()
            .texOffs(299, 272).addBox(-2.642F, -0.7613F, 0.0F, 5.2841F, 1.5227F, 0.0F, N), PartPose.offsetAndRotation(18.8F, -26.4F, 33.2F, -2.6744F, -1.1006F, -2.9617F));
        body.addOrReplaceChild("r643", CubeListBuilder.create()
            .texOffs(134, 217).addBox(-6.85F, -2.4597F, 0.0F, 13.6F, 4.9193F, 0.0F, N), PartPose.offsetAndRotation(-19.3F, -33.55F, 33.2F, 2.0344F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r644", CubeListBuilder.create()
            .texOffs(162, 217).addBox(-6.85F, -2.4597F, 0.0F, 13.6F, 4.9193F, 0.0F, N), PartPose.offsetAndRotation(19.3F, -33.55F, 33.2F, -2.0344F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r645", CubeListBuilder.create()
            .texOffs(0, 259).addBox(-2.7241F, -1.1787F, 0.0F, 5.4482F, 2.3575F, 0.0F, N), PartPose.offsetAndRotation(-18.5F, -41.0F, 33.2F, 2.7268F, 1.0926F, -2.8753F));
        body.addOrReplaceChild("r646", CubeListBuilder.create()
            .texOffs(11, 259).addBox(-2.7241F, -1.1787F, 0.0F, 5.4482F, 2.3575F, 0.0F, N), PartPose.offsetAndRotation(18.5F, -41.0F, 33.2F, 2.7268F, -1.0926F, 2.8753F));
        body.addOrReplaceChild("r647", CubeListBuilder.create()
            .texOffs(500, 255).addBox(-2.9622F, -1.1685F, 0.0F, 5.9244F, 2.3371F, 0.0F, N), PartPose.offsetAndRotation(-16.5F, -42.3F, 33.2F, 2.2149F, 1.0926F, -2.8753F));
        body.addOrReplaceChild("r648", CubeListBuilder.create()
            .texOffs(500, 258).addBox(-2.9622F, -1.1685F, 0.0F, 5.9244F, 2.3371F, 0.0F, N), PartPose.offsetAndRotation(16.5F, -42.3F, 33.2F, 2.2149F, -1.0926F, 2.8753F));
        body.addOrReplaceChild("r649", CubeListBuilder.create()
            .texOffs(68, 217).addBox(-16.4F, -2.2204F, 0.0F, 32.8F, 4.4407F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -42.7F, 33.2F, -1.7063F, 0.0F, 0.0F));
        body.addOrReplaceChild("r650", CubeListBuilder.create()
            .texOffs(190, 217).addBox(-6.35F, -2.1954F, 0.0F, 12.6F, 4.3909F, 0.0F, N), PartPose.offsetAndRotation(-16.3F, -33.45F, 36.5F, 2.6168F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r651", CubeListBuilder.create()
            .texOffs(216, 217).addBox(-6.35F, -2.1954F, 0.0F, 12.6F, 4.3909F, 0.0F, N), PartPose.offsetAndRotation(16.3F, -33.45F, 36.5F, -2.6168F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r652", CubeListBuilder.create()
            .texOffs(22, 259).addBox(-2.7269F, -1.1064F, 0.0F, 5.4537F, 2.2129F, 0.0F, N), PartPose.offsetAndRotation(-15.5F, -40.2F, 36.5F, 2.8987F, 0.5104F, -2.8843F));
        body.addOrReplaceChild("r653", CubeListBuilder.create()
            .texOffs(33, 259).addBox(-2.7269F, -1.1064F, 0.0F, 5.4537F, 2.2129F, 0.0F, N), PartPose.offsetAndRotation(15.5F, -40.2F, 36.5F, 2.8987F, -0.5104F, 2.8843F));
        body.addOrReplaceChild("r654", CubeListBuilder.create()
            .texOffs(70, 272).addBox(-3.1754F, -0.8641F, 0.0F, 6.3509F, 1.7282F, 0.0F, N), PartPose.offsetAndRotation(-13.5F, -41.5F, 36.5F, 2.4999F, 0.5104F, -2.8843F));
        body.addOrReplaceChild("r655", CubeListBuilder.create()
            .texOffs(83, 272).addBox(-3.1754F, -0.8641F, 0.0F, 6.3509F, 1.7282F, 0.0F, N), PartPose.offsetAndRotation(13.5F, -41.5F, 36.5F, 2.4999F, -0.5104F, 2.8843F));
        body.addOrReplaceChild("r656", CubeListBuilder.create()
            .texOffs(432, 246).addBox(-14.2F, -1.2083F, 0.0F, 28.4F, 2.4166F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -41.9F, 36.5F, 1.9974F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r657", CubeListBuilder.create()
            .texOffs(102, 149).addBox(-14.4F, -5.4F, 0.0F, 28.8F, 10.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -33.4F, 37.6F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r658", CubeListBuilder.create()
            .texOffs(337, 264).addBox(-14.4F, -0.9F, 0.0F, 28.8F, 1.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -39.7F, 37.6F, -3.1416F, 0.0F, -3.1416F));
        body.addOrReplaceChild("r659", CubeListBuilder.create()
            .texOffs(360, 26).addBox(-14.3333F, -10.7F, 0.0F, 26.0F, 22.2F, 0.0F, N), PartPose.offsetAndRotation(6.2F, -39.9F, 10.3333F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r660", CubeListBuilder.create()
            .texOffs(412, 26).addBox(-11.6667F, -10.7F, 0.0F, 26.0F, 22.2F, 0.0F, N), PartPose.offsetAndRotation(5.4F, -39.9F, 10.3333F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r661", CubeListBuilder.create()
            .texOffs(78, 29).addBox(-11.6667F, -10.7F, 0.0F, 26.0F, 22.2F, 0.0F, N), PartPose.offsetAndRotation(-6.2F, -39.9F, 10.3333F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r662", CubeListBuilder.create()
            .texOffs(0, 30).addBox(-14.3333F, -10.7F, 0.0F, 26.0F, 22.2F, 0.0F, N), PartPose.offsetAndRotation(-5.4F, -39.9F, 10.3333F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r663", CubeListBuilder.create()
            .texOffs(302, 194).addBox(-13.15F, -2.85F, 0.0F, 26.0F, 5.7F, 0.0F, N), PartPose.offsetAndRotation(20.9F, -31.25F, -7.85F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r664", CubeListBuilder.create()
            .texOffs(354, 194).addBox(-12.85F, -2.85F, 0.0F, 26.0F, 5.7F, 0.0F, N), PartPose.offsetAndRotation(7.1F, -31.25F, -7.85F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r665", CubeListBuilder.create()
            .texOffs(156, 201).addBox(-6.9F, -2.8935F, 0.0F, 13.8F, 5.7871F, 0.0F, N), PartPose.offsetAndRotation(14.0F, -31.25F, -21.1F, 0.1737F, 0.0F, 0.0F));
        body.addOrReplaceChild("r666", CubeListBuilder.create()
            .texOffs(184, 201).addBox(-6.9F, -2.85F, 0.0F, 13.8F, 5.7F, 0.0F, N), PartPose.offsetAndRotation(14.0F, -31.25F, 5.0F, -3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r667", CubeListBuilder.create()
            .texOffs(447, 120).addBox(-8.8426F, -5.68F, 0.0F, 21.6064F, 13.3F, 0.0F, N), PartPose.offsetAndRotation(20.7097F, -41.84F, -15.92F, 1.5708F, 0.0F, -1.5951F));
        body.addOrReplaceChild("r668", CubeListBuilder.create()
            .texOffs(154, 121).addBox(-8.8426F, -7.62F, 0.0F, 21.6064F, 13.3F, 0.0F, N), PartPose.offsetAndRotation(7.2903F, -41.84F, -15.92F, -1.5708F, 0.0F, -1.5465F));
        body.addOrReplaceChild("r669", CubeListBuilder.create()
            .texOffs(198, 121).addBox(-12.7637F, -5.46F, 0.0F, 21.6064F, 13.3F, 0.0F, N), PartPose.offsetAndRotation(20.7097F, -41.84F, -0.46F, -1.5708F, 0.0F, 1.5465F));
        body.addOrReplaceChild("r670", CubeListBuilder.create()
            .texOffs(242, 121).addBox(-12.7638F, -7.84F, 0.0F, 21.6064F, 13.3F, 0.0F, N), PartPose.offsetAndRotation(7.2903F, -41.84F, -0.46F, 1.5708F, 0.0F, 1.5951F));
        body.addOrReplaceChild("r671", CubeListBuilder.create()
            .texOffs(43, 267).addBox(-10.331F, -0.75F, 0.0F, 20.662F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(20.15F, -44.3F, -20.8F, 0.0F, 0.0775F, 1.5708F));
        body.addOrReplaceChild("r672", CubeListBuilder.create()
            .texOffs(85, 268).addBox(-10.331F, -0.75F, 0.0F, 20.662F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(7.85F, -44.3F, -20.8F, 0.0F, 0.0775F, 1.5708F));
        body.addOrReplaceChild("r673", CubeListBuilder.create()
            .texOffs(127, 268).addBox(-10.303F, -0.75F, 0.0F, 20.6061F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(20.15F, -44.3F, 4.75F, -3.1416F, -0.0243F, 1.5708F));
        body.addOrReplaceChild("r674", CubeListBuilder.create()
            .texOffs(169, 268).addBox(-10.303F, -0.75F, 0.0F, 20.6061F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(7.85F, -44.3F, 4.75F, -3.1416F, -0.0243F, 1.5708F));
        body.addOrReplaceChild("r675", CubeListBuilder.create()
            .texOffs(40, 253).addBox(-4.825F, -1.2728F, 0.0F, 9.65F, 2.5456F, 0.0F, N), PartPose.offsetAndRotation(8.5F, -55.5F, -12.575F, -0.7854F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r676", CubeListBuilder.create()
            .texOffs(60, 253).addBox(-4.825F, -1.2728F, 0.0F, 9.65F, 2.5456F, 0.0F, N), PartPose.offsetAndRotation(19.5F, -55.5F, -12.575F, -0.7854F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r677", CubeListBuilder.create()
            .texOffs(271, 236).addBox(-4.825F, -1.5297F, 0.0F, 9.65F, 3.0594F, 0.0F, N), PartPose.offsetAndRotation(10.9F, -56.7F, -12.575F, -1.3734F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r678", CubeListBuilder.create()
            .texOffs(291, 236).addBox(-4.825F, -1.5297F, 0.0F, 9.65F, 3.0594F, 0.0F, N), PartPose.offsetAndRotation(17.1F, -56.7F, -12.575F, -1.7682F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r679", CubeListBuilder.create()
            .texOffs(311, 236).addBox(-4.825F, -1.6F, 0.0F, 9.65F, 3.2F, 0.0F, N), PartPose.offsetAndRotation(14.0F, -57.0F, -12.575F, -1.5708F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r680", CubeListBuilder.create()
            .texOffs(80, 255).addBox(-4.825F, -1.2728F, 0.0F, 9.65F, 2.5456F, 0.0F, N), PartPose.offsetAndRotation(8.5F, -55.5F, -2.925F, -0.7854F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r681", CubeListBuilder.create()
            .texOffs(100, 255).addBox(-4.825F, -1.2728F, 0.0F, 9.65F, 2.5456F, 0.0F, N), PartPose.offsetAndRotation(19.5F, -55.5F, -2.925F, -0.7854F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r682", CubeListBuilder.create()
            .texOffs(331, 236).addBox(-4.825F, -1.5297F, 0.0F, 9.65F, 3.0594F, 0.0F, N), PartPose.offsetAndRotation(10.9F, -56.7F, -2.925F, -1.3734F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r683", CubeListBuilder.create()
            .texOffs(351, 236).addBox(-4.825F, -1.5297F, 0.0F, 9.65F, 3.0594F, 0.0F, N), PartPose.offsetAndRotation(17.1F, -56.7F, -2.925F, -1.7682F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r684", CubeListBuilder.create()
            .texOffs(371, 236).addBox(-4.825F, -1.6F, 0.0F, 9.65F, 3.2F, 0.0F, N), PartPose.offsetAndRotation(14.0F, -57.0F, -2.925F, -1.5708F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r685", CubeListBuilder.create()
            .texOffs(127, 236).addBox(-6.4F, -1.7692F, 0.0F, 12.8F, 3.5384F, 0.0F, N), PartPose.offsetAndRotation(14.0F, -55.8F, -18.7F, -0.8254F, 0.0F, 0.0F));
        body.addOrReplaceChild("r686", CubeListBuilder.create()
            .texOffs(362, 272).addBox(-1.8322F, -0.6063F, 0.0F, 3.6387F, 1.8189F, 0.0F, N), PartPose.offsetAndRotation(19.8F, -55.2F, -18.2667F, 1.5708F, -0.796F, -2.3562F));
        body.addOrReplaceChild("r687", CubeListBuilder.create()
            .texOffs(240, 272).addBox(-2.8732F, -1.012F, 0.0F, 5.9632F, 1.5179F, 0.0F, N), PartPose.offsetAndRotation(18.2F, -56.0F, -18.2667F, -1.0118F, 0.4512F, 0.4636F));
        body.addOrReplaceChild("r688", CubeListBuilder.create()
            .texOffs(370, 272).addBox(-1.8065F, -0.6063F, 0.0F, 3.6387F, 1.8189F, 0.0F, N), PartPose.offsetAndRotation(8.2F, -55.2F, -18.2667F, 1.5708F, 0.796F, 2.3562F));
        body.addOrReplaceChild("r689", CubeListBuilder.create()
            .texOffs(252, 272).addBox(-3.0901F, -1.012F, 0.0F, 5.9632F, 1.5179F, 0.0F, N), PartPose.offsetAndRotation(9.8F, -56.0F, -18.2667F, -1.0118F, -0.4512F, -0.4636F));
        body.addOrReplaceChild("r690", CubeListBuilder.create()
            .texOffs(153, 236).addBox(-6.4F, -1.7692F, 0.0F, 12.8F, 3.5384F, 0.0F, N), PartPose.offsetAndRotation(14.0F, -55.8F, 3.2F, 2.3162F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r691", CubeListBuilder.create()
            .texOffs(378, 272).addBox(-1.8065F, -0.6063F, 0.0F, 3.6387F, 1.8189F, 0.0F, N), PartPose.offsetAndRotation(19.8F, -55.2F, 2.7667F, -1.5708F, -0.796F, 0.7854F));
        body.addOrReplaceChild("r692", CubeListBuilder.create()
            .texOffs(264, 272).addBox(-3.0901F, -1.012F, 0.0F, 5.9632F, 1.5179F, 0.0F, N), PartPose.offsetAndRotation(18.2F, -56.0F, 2.7667F, 2.1298F, 0.4512F, -2.6779F));
        body.addOrReplaceChild("r693", CubeListBuilder.create()
            .texOffs(386, 272).addBox(-1.8322F, -0.6063F, 0.0F, 3.6387F, 1.8189F, 0.0F, N), PartPose.offsetAndRotation(8.2F, -55.2F, 2.7667F, -1.5708F, 0.796F, -0.7854F));
        body.addOrReplaceChild("r694", CubeListBuilder.create()
            .texOffs(276, 272).addBox(-2.8732F, -1.012F, 0.0F, 5.9632F, 1.5179F, 0.0F, N), PartPose.offsetAndRotation(9.8F, -56.0F, 2.7667F, 2.1298F, -0.4512F, 2.6779F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(111, 264).addBox(-20.8F, -26.8F, 22.0F, 41.6F, 1.2F, 0.0F, N)
            .texOffs(0, 274).addBox(-19.2F, -43.0F, 22.0F, 38.4F, 0.8F, 0.0F, N), PartPose.ZERO);
        body_detail.addOrReplaceChild("r695", CubeListBuilder.create()
            .texOffs(310, 272).addBox(-2.5497F, -0.7133F, 0.0F, 5.0995F, 1.4266F, 0.0F, N), PartPose.offsetAndRotation(-15.8F, -27.0F, 36.5F, -2.8861F, 0.5154F, 2.9341F));
        body_detail.addOrReplaceChild("r696", CubeListBuilder.create()
            .texOffs(321, 272).addBox(-2.5497F, -0.7133F, 0.0F, 5.0995F, 1.4266F, 0.0F, N), PartPose.offsetAndRotation(15.8F, -27.0F, 36.5F, -2.8861F, -0.5154F, -2.9341F));
        body_detail.addOrReplaceChild("r697", CubeListBuilder.create()
            .texOffs(279, 264).addBox(-14.4F, -0.6F, 0.0F, 28.8F, 1.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -27.4F, 37.6F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r698", CubeListBuilder.create()
            .texOffs(77, 274).addBox(-12.8F, -0.4F, 0.0F, 25.6F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -41.0F, 37.6F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r699", CubeListBuilder.create()
            .texOffs(492, 273).addBox(-2.1541F, -0.4F, 0.0F, 4.3081F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(5.8F, -49.8F, 18.0F, -3.1416F, -1.1903F, 1.5708F));
        body_detail.addOrReplaceChild("r700", CubeListBuilder.create()
            .texOffs(501, 273).addBox(-2.1541F, -0.4F, 0.0F, 4.3081F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(5.8F, -49.8F, 14.0F, 0.0F, -1.1903F, -1.5708F));
        body_detail.addOrReplaceChild("r701", CubeListBuilder.create()
            .texOffs(129, 274).addBox(-10.9659F, -0.4F, 0.0F, 21.9317F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(5.8F, -41.5F, 4.0F, 0.0F, -0.8176F, -1.5708F));
        body_detail.addOrReplaceChild("r702", CubeListBuilder.create()
            .texOffs(494, 272).addBox(-2.8F, -0.4F, 0.0F, 5.6F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(5.8F, -31.2F, -4.0F, 0.0F, 0.0F, -1.5708F));
        body_detail.addOrReplaceChild("r703", CubeListBuilder.create()
            .texOffs(217, 274).addBox(-2.1541F, -0.4F, 0.0F, 4.3081F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(-5.8F, -49.8F, 18.0F, -3.1416F, -1.1903F, 1.5708F));
        body_detail.addOrReplaceChild("r704", CubeListBuilder.create()
            .texOffs(226, 274).addBox(-2.1541F, -0.4F, 0.0F, 4.3081F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(-5.8F, -49.8F, 14.0F, 0.0F, -1.1903F, -1.5708F));
        body_detail.addOrReplaceChild("r705", CubeListBuilder.create()
            .texOffs(173, 274).addBox(-10.9659F, -0.4F, 0.0F, 21.9317F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(-5.8F, -41.5F, 4.0F, 0.0F, -0.8176F, -1.5708F));
        body_detail.addOrReplaceChild("r706", CubeListBuilder.create()
            .texOffs(480, 273).addBox(-2.8F, -0.4F, 0.0F, 5.6F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(-5.8F, -31.2F, -4.0F, 0.0F, 0.0F, -1.5708F));
        body_detail.addOrReplaceChild("r707", CubeListBuilder.create()
            .texOffs(425, 270).addBox(-2.809F, -0.5F, -0.5F, 5.6181F, 1.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(20.55F, -31.2F, -21.025F, -1.5708F, -0.0802F, 1.5708F));
        body_detail.addOrReplaceChild("r708", CubeListBuilder.create()
            .texOffs(439, 270).addBox(-2.809F, -0.5F, -0.5F, 5.6181F, 1.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(7.45F, -31.2F, -21.025F, -1.5708F, -0.0802F, 1.5708F));
        body_detail.addOrReplaceChild("r709", CubeListBuilder.create()
            .texOffs(371, 266).addBox(-10.334F, -0.3F, -0.3F, 20.6681F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(20.47F, -44.3F, -20.8F, -1.5708F, 0.0775F, 1.5465F));
        body_detail.addOrReplaceChild("r710", CubeListBuilder.create()
            .texOffs(414, 266).addBox(-10.334F, -0.3F, -0.3F, 20.6681F, 0.6F, 0.6F, NSWEU), PartPose.offsetAndRotation(7.53F, -44.3F, -20.8F, -1.5708F, 0.0775F, 1.5951F));
        body_detail.addOrReplaceChild("r711", CubeListBuilder.create()
            .texOffs(457, 266).addBox(-10.3061F, -0.3F, -0.3F, 20.6121F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(20.47F, -44.3F, 4.75F, -1.5708F, -0.0243F, 1.5465F));
        body_detail.addOrReplaceChild("r712", CubeListBuilder.create()
            .texOffs(0, 267).addBox(-10.3061F, -0.3F, -0.3F, 20.6121F, 0.6F, 0.6F, NSWDU), PartPose.offsetAndRotation(7.53F, -44.3F, 4.75F, -1.5708F, -0.0243F, 1.5951F));
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create()
            .texOffs(81, 227).addBox(14.6F, -38.2F, 36.2F, 2.8F, 3.4F, 0.8F, SWEDU)
            .texOffs(89, 227).addBox(-17.4F, -38.2F, 36.2F, 2.8F, 3.4F, 0.8F, SWEDU)
            .texOffs(148, 261).addBox(17.0F, -58.7F, -22.05F, 3.0F, 2.2F, 0.7F, NWEDU)
            .texOffs(156, 261).addBox(17.0F, -58.7F, 4.95F, 3.0F, 2.2F, 0.7F, SWEDU)
            .texOffs(164, 261).addBox(8.0F, -58.7F, -22.05F, 3.0F, 2.2F, 0.7F, NWEDU)
            .texOffs(172, 261).addBox(8.0F, -58.7F, 4.95F, 3.0F, 2.2F, 0.7F, SWEDU), PartPose.offset(0.0F, 24.0F, 0.0F));
        lights.addOrReplaceChild("r713", CubeListBuilder.create()
            .texOffs(503, 236).addBox(7.1F, -43.3F, -17.4F, 3.8F, 3.0F, 0.4F, SEDU), PartPose.offsetAndRotation(13.1433F, -4.5355F, 9.563F, 0.2094F, 0.4887F, 0.0F));
    }

    private static void beaconA(PartDefinition root) {
        PartDefinition beacon_a = root.addOrReplaceChild("beacon_a", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        beacon_a.addOrReplaceChild("r714", CubeListBuilder.create()
            .texOffs(180, 261).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(17.9F, -59.05F, 0.0F, -1.1781F, 0.0F, 1.5708F));
        beacon_a.addOrReplaceChild("r715", CubeListBuilder.create()
            .texOffs(188, 261).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(17.9F, -59.05F, 0.0F, -0.3927F, 0.0F, 1.5708F));
        beacon_a.addOrReplaceChild("r716", CubeListBuilder.create()
            .texOffs(196, 261).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(17.9F, -59.05F, 0.0F, 0.3927F, 0.0F, 1.5708F));
        beacon_a.addOrReplaceChild("r717", CubeListBuilder.create()
            .texOffs(204, 261).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(17.9F, -59.05F, 0.0F, 1.1781F, 0.0F, 1.5708F));
        beacon_a.addOrReplaceChild("r718", CubeListBuilder.create()
            .texOffs(212, 261).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(17.9F, -59.05F, 0.0F, 1.9635F, 0.0F, 1.5708F));
        beacon_a.addOrReplaceChild("r719", CubeListBuilder.create()
            .texOffs(220, 261).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(17.9F, -59.05F, 0.0F, 2.7489F, 0.0F, 1.5708F));
        beacon_a.addOrReplaceChild("r720", CubeListBuilder.create()
            .texOffs(228, 261).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(17.9F, -59.05F, 0.0F, -2.7489F, 0.0F, 1.5708F));
        beacon_a.addOrReplaceChild("r721", CubeListBuilder.create()
            .texOffs(236, 261).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(17.9F, -59.05F, 0.0F, -1.9635F, 0.0F, 1.5708F));
        beacon_a.addOrReplaceChild("r722", CubeListBuilder.create()
            .texOffs(332, 261).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(17.9F, -57.7F, 0.0F, 1.5708F, 0.0F, 0.0F));
        beacon_a.addOrReplaceChild("r723", CubeListBuilder.create()
            .texOffs(338, 261).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(17.9F, -60.4F, 0.0F, -1.5708F, 0.0F, 0.0F));
    }

    private static void beaconB(PartDefinition root) {
        PartDefinition beacon_b = root.addOrReplaceChild("beacon_b", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        beacon_b.addOrReplaceChild("r724", CubeListBuilder.create()
            .texOffs(244, 261).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(10.1F, -59.05F, 0.0F, -1.1781F, 0.0F, 1.5708F));
        beacon_b.addOrReplaceChild("r725", CubeListBuilder.create()
            .texOffs(252, 261).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(10.1F, -59.05F, 0.0F, -0.3927F, 0.0F, 1.5708F));
        beacon_b.addOrReplaceChild("r726", CubeListBuilder.create()
            .texOffs(260, 261).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(10.1F, -59.05F, 0.0F, 0.3927F, 0.0F, 1.5708F));
        beacon_b.addOrReplaceChild("r727", CubeListBuilder.create()
            .texOffs(268, 261).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(10.1F, -59.05F, 0.0F, 1.1781F, 0.0F, 1.5708F));
        beacon_b.addOrReplaceChild("r728", CubeListBuilder.create()
            .texOffs(276, 261).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(10.1F, -59.05F, 0.0F, 1.9635F, 0.0F, 1.5708F));
        beacon_b.addOrReplaceChild("r729", CubeListBuilder.create()
            .texOffs(284, 261).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(10.1F, -59.05F, 0.0F, 2.7489F, 0.0F, 1.5708F));
        beacon_b.addOrReplaceChild("r730", CubeListBuilder.create()
            .texOffs(292, 261).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(10.1F, -59.05F, 0.0F, -2.7489F, 0.0F, 1.5708F));
        beacon_b.addOrReplaceChild("r731", CubeListBuilder.create()
            .texOffs(300, 261).addBox(-1.35F, -1.3F, -0.5385F, 2.7F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(10.1F, -59.05F, 0.0F, -1.9635F, 0.0F, 1.5708F));
        beacon_b.addOrReplaceChild("r732", CubeListBuilder.create()
            .texOffs(344, 261).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(10.1F, -57.7F, 0.0F, 1.5708F, 0.0F, 0.0F));
        beacon_b.addOrReplaceChild("r733", CubeListBuilder.create()
            .texOffs(350, 261).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(10.1F, -60.4F, 0.0F, -1.5708F, 0.0F, 0.0F));
    }

    private static void boom(PartDefinition root) {
        PartDefinition boom = root.addOrReplaceChild("boom", CubeListBuilder.create()
            .texOffs(410, 135).addBox(-5.0F, -5.2F, -88.4F, 10.0F, 10.2F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -22.0F, 16.0F, -0.1349F, 0.0F, 0.0F));
        boom.addOrReplaceChild("r734", CubeListBuilder.create()
            .texOffs(406, 194).addBox(-13.0F, -2.7F, 0.0F, 26.0F, 5.4F, 0.0F, N), PartPose.offsetAndRotation(4.68F, -0.1F, -33.0F, 0.0F, -1.5708F, 0.0F));
        boom.addOrReplaceChild("r735", CubeListBuilder.create()
            .texOffs(346, 179).addBox(-70.6F, -49.8F, -4.9F, 8.6F, 7.4F, 0.4F, NSEDU)
            .texOffs(365, 179).addBox(-70.6F, -49.8F, 4.5F, 8.6F, 7.4F, 0.4F, NSEDU), PartPose.offsetAndRotation(0.0F, 46.0F, -16.0F, 0.0F, -1.5708F, 0.0F));
        boom.addOrReplaceChild("r736", CubeListBuilder.create()
            .texOffs(458, 194).addBox(-13.0F, -2.7F, 0.0F, 26.0F, 5.4F, 0.0F, N), PartPose.offsetAndRotation(-4.68F, -0.1F, -33.0F, 0.0F, 1.5708F, 0.0F));
        boom.addOrReplaceChild("r737", CubeListBuilder.create()
            .texOffs(368, 261).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(3.4F, 4.6F, -44.0F, 0.0F, -1.5708F, 0.0F));
        boom.addOrReplaceChild("r738", CubeListBuilder.create()
            .texOffs(374, 261).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-3.4F, 4.6F, -44.0F, 0.0F, 1.5708F, 0.0F));
        PartDefinition boom_detail = boom.addOrReplaceChild("detail", CubeListBuilder.create(), PartPose.ZERO);
        boom_detail.addOrReplaceChild("r739", CubeListBuilder.create()
            .texOffs(340, 258).addBox(-3.4F, -1.3F, -0.4224F, 6.8F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, 4.6F, -44.0F, -2.8274F, 0.0F, 3.1416F));
        boom_detail.addOrReplaceChild("r740", CubeListBuilder.create()
            .texOffs(356, 258).addBox(-3.4F, -1.3F, -0.4224F, 6.8F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, 4.6F, -44.0F, -2.1991F, 0.0F, 3.1416F));
        boom_detail.addOrReplaceChild("r741", CubeListBuilder.create()
            .texOffs(372, 258).addBox(-3.4F, -1.3F, -0.4224F, 6.8F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, 4.6F, -44.0F, -1.5708F, 0.0F, 3.1416F));
        boom_detail.addOrReplaceChild("r742", CubeListBuilder.create()
            .texOffs(388, 258).addBox(-3.4F, -1.3F, -0.4224F, 6.8F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, 4.6F, -44.0F, -0.9425F, 0.0F, 3.1416F));
        boom_detail.addOrReplaceChild("r743", CubeListBuilder.create()
            .texOffs(404, 258).addBox(-3.4F, -1.3F, -0.4224F, 6.8F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, 4.6F, -44.0F, -0.3142F, 0.0F, 3.1416F));
        boom_detail.addOrReplaceChild("r744", CubeListBuilder.create()
            .texOffs(420, 258).addBox(-3.4F, -1.3F, -0.4224F, 6.8F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, 4.6F, -44.0F, 0.3142F, 0.0F, -3.1416F));
        boom_detail.addOrReplaceChild("r745", CubeListBuilder.create()
            .texOffs(436, 258).addBox(-3.4F, -1.3F, -0.4224F, 6.8F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, 4.6F, -44.0F, 0.9425F, 0.0F, -3.1416F));
        boom_detail.addOrReplaceChild("r746", CubeListBuilder.create()
            .texOffs(452, 258).addBox(-3.4F, -1.3F, -0.4224F, 6.8F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, 4.6F, -44.0F, 1.5708F, 0.0F, -3.1416F));
        boom_detail.addOrReplaceChild("r747", CubeListBuilder.create()
            .texOffs(468, 258).addBox(-3.4F, -1.3F, -0.4224F, 6.8F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, 4.6F, -44.0F, 2.1991F, 0.0F, -3.1416F));
        boom_detail.addOrReplaceChild("r748", CubeListBuilder.create()
            .texOffs(484, 258).addBox(-3.4F, -1.3F, -0.4224F, 6.8F, 1.3F, 0.8448F, D), PartPose.offsetAndRotation(0.0F, 4.6F, -44.0F, 2.8274F, 0.0F, -3.1416F));
    }

    private static void boomPaint(PartDefinition root) {
        PartDefinition boom_paint = root.addOrReplaceChild("boom_paint", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -22.0F, 16.0F, -0.1349F, 0.0F, 0.0F));
        boom_paint.addOrReplaceChild("r749", CubeListBuilder.create()
            .texOffs(464, 26).addBox(-4.6F, 56.75F, -49.8F, 9.2F, 15.25F, 7.4F, NSWEU)
            .texOffs(360, 49).addBox(-4.6F, 41.25F, -49.8F, 9.2F, 15.5F, 7.4F, NSWE)
            .texOffs(394, 49).addBox(-4.6F, 26.0F, -49.8F, 9.2F, 15.25F, 7.4F, NSWE)
            .texOffs(428, 49).addBox(-4.6F, 10.75F, -49.8F, 9.2F, 15.25F, 7.4F, NSWE)
            .texOffs(462, 49).addBox(-4.6F, -4.75F, -49.8F, 9.2F, 15.5F, 7.4F, NSWE)
            .texOffs(264, 50).addBox(-4.6F, -20.0F, -49.8F, 9.2F, 15.25F, 7.4F, NSWED), PartPose.offsetAndRotation(0.0F, 46.0F, -16.0F, -1.5708F, 0.0F, 0.0F));
        boom_paint.addOrReplaceChild("r750", CubeListBuilder.create()
            .texOffs(411, 72).addBox(-72.0F, -50.8F, -3.6F, 15.25F, 9.4F, 7.2F, NSWDU)
            .texOffs(319, 72).addBox(-56.75F, -50.8F, -3.6F, 15.5F, 9.4F, 7.2F, NSDU)
            .texOffs(456, 72).addBox(-41.25F, -50.8F, -3.6F, 15.25F, 9.4F, 7.2F, NSDU)
            .texOffs(249, 73).addBox(-26.0F, -50.8F, -3.6F, 15.25F, 9.4F, 7.2F, NSDU)
            .texOffs(365, 72).addBox(-10.75F, -50.8F, -3.6F, 15.5F, 9.4F, 7.2F, NSDU)
            .texOffs(42, 74).addBox(4.75F, -50.8F, -3.6F, 15.25F, 9.4F, 7.2F, NSEDU), PartPose.offsetAndRotation(0.0F, 46.0F, -16.0F, 0.0F, -1.5708F, 0.0F));
        boom_paint.addOrReplaceChild("r751", CubeListBuilder.create()
            .texOffs(387, 187).addBox(-5.0F, -4.4F, -1.179F, 10.0F, 4.4F, 2.358F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.8798F, 0.0F, 3.1416F));
        boom_paint.addOrReplaceChild("r752", CubeListBuilder.create()
            .texOffs(412, 187).addBox(-5.0F, -4.4F, -1.179F, 10.0F, 4.4F, 2.358F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.3562F, 0.0F, 3.1416F));
        boom_paint.addOrReplaceChild("r753", CubeListBuilder.create()
            .texOffs(437, 187).addBox(-5.0F, -4.4F, -1.179F, 10.0F, 4.4F, 2.358F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.8326F, 0.0F, 3.1416F));
        boom_paint.addOrReplaceChild("r754", CubeListBuilder.create()
            .texOffs(462, 187).addBox(-5.0F, -4.4F, -1.179F, 10.0F, 4.4F, 2.358F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.309F, 0.0F, 3.1416F));
        boom_paint.addOrReplaceChild("r755", CubeListBuilder.create()
            .texOffs(487, 187).addBox(-5.0F, -4.4F, -1.179F, 10.0F, 4.4F, 2.358F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.7854F, 0.0F, 3.1416F));
        boom_paint.addOrReplaceChild("r756", CubeListBuilder.create()
            .texOffs(0, 188).addBox(-5.0F, -4.4F, -1.179F, 10.0F, 4.4F, 2.358F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.2618F, 0.0F, 3.1416F));
        boom_paint.addOrReplaceChild("r757", CubeListBuilder.create()
            .texOffs(25, 194).addBox(-5.0F, -4.4F, -1.179F, 10.0F, 4.4F, 2.358F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.2618F, 0.0F, -3.1416F));
        boom_paint.addOrReplaceChild("r758", CubeListBuilder.create()
            .texOffs(50, 194).addBox(-5.0F, -4.4F, -1.179F, 10.0F, 4.4F, 2.358F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, -3.1416F));
        boom_paint.addOrReplaceChild("r759", CubeListBuilder.create()
            .texOffs(75, 194).addBox(-5.0F, -4.4F, -1.179F, 10.0F, 4.4F, 2.358F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.309F, 0.0F, -3.1416F));
        boom_paint.addOrReplaceChild("r760", CubeListBuilder.create()
            .texOffs(100, 194).addBox(-5.0F, -4.4F, -1.179F, 10.0F, 4.4F, 2.358F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.8326F, 0.0F, -3.1416F));
        boom_paint.addOrReplaceChild("r761", CubeListBuilder.create()
            .texOffs(125, 194).addBox(-5.0F, -4.4F, -1.179F, 10.0F, 4.4F, 2.358F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.3562F, 0.0F, -3.1416F));
        boom_paint.addOrReplaceChild("r762", CubeListBuilder.create()
            .texOffs(150, 194).addBox(-5.0F, -4.4F, -1.179F, 10.0F, 4.4F, 2.358F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.8798F, 0.0F, -3.1416F));
        boom_paint.addOrReplaceChild("r763", CubeListBuilder.create()
            .texOffs(61, 161).addBox(-4.75F, -4.75F, 0.0F, 9.5F, 9.5F, 0.0F, N), PartPose.offsetAndRotation(5.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        boom_paint.addOrReplaceChild("r764", CubeListBuilder.create()
            .texOffs(80, 161).addBox(-4.75F, -4.75F, 0.0F, 9.5F, 9.5F, 0.0F, N), PartPose.offsetAndRotation(-5.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        boom_paint.addOrReplaceChild("r765", CubeListBuilder.create()
            .texOffs(384, 252).addBox(-6.0F, -1.3F, 0.0F, 12.0F, 2.6F, 0.0F, N), PartPose.offsetAndRotation(2.6F, 5.3F, -44.0F, 0.0F, -1.5708F, 0.0F));
        boom_paint.addOrReplaceChild("r766", CubeListBuilder.create()
            .texOffs(408, 252).addBox(-6.0F, -1.3F, 0.0F, 12.0F, 2.6F, 0.0F, N), PartPose.offsetAndRotation(-2.6F, 5.3F, -44.0F, 0.0F, 1.5708F, 0.0F));
    }

    private static void fly1(PartDefinition root) {
        root.addOrReplaceChild("fly1", CubeListBuilder.create()
            .texOffs(39, 170).addBox(-4.05F, -4.25F, -89.6F, 8.1F, 8.3F, 1.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -22.0F, 16.0F, -0.1349F, 0.0F, 0.0F));
    }

    private static void fly1Paint(PartDefinition root) {
        PartDefinition fly1_paint = root.addOrReplaceChild("fly1_paint", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -22.0F, 16.0F, -0.1349F, 0.0F, 0.0F));
        fly1_paint.addOrReplaceChild("r767", CubeListBuilder.create()
            .texOffs(87, 74).addBox(-73.6F, -49.9F, -3.7F, 15.85F, 7.6F, 7.4F, NSWDU)
            .texOffs(134, 74).addBox(-57.75F, -49.9F, -3.7F, 16.0F, 7.6F, 7.4F, NSDU)
            .texOffs(319, 89).addBox(-41.75F, -49.9F, -3.7F, 16.0F, 7.6F, 7.4F, NSDU)
            .texOffs(366, 89).addBox(-25.75F, -49.9F, -3.7F, 15.75F, 7.6F, 7.4F, NSDU)
            .texOffs(413, 89).addBox(-10.0F, -49.9F, -3.7F, 16.0F, 7.6F, 7.4F, NSEDU), PartPose.offsetAndRotation(0.0F, 46.0F, -16.0F, 0.0F, -1.5708F, 0.0F));
    }

    private static void fly2(PartDefinition root) {
        root.addOrReplaceChild("fly2", CubeListBuilder.create()
            .texOffs(384, 179).addBox(-3.25F, -3.45F, -91.2F, 6.5F, 6.7F, 1.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -22.0F, 16.0F, -0.1349F, 0.0F, 0.0F));
    }

    private static void fly2Paint(PartDefinition root) {
        PartDefinition fly2_paint = root.addOrReplaceChild("fly2_paint", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -22.0F, 16.0F, -0.1349F, 0.0F, 0.0F));
        fly2_paint.addOrReplaceChild("r768", CubeListBuilder.create()
            .texOffs(311, 148).addBox(-75.2F, -49.1F, -2.9F, 13.45F, 6.0F, 5.8F, NSWDU)
            .texOffs(350, 148).addBox(-61.75F, -49.1F, -2.9F, 13.5F, 6.0F, 5.8F, NSDU)
            .texOffs(271, 148).addBox(-48.25F, -49.1F, -2.9F, 13.75F, 6.0F, 5.8F, NSDU)
            .texOffs(389, 148).addBox(-34.5F, -49.1F, -2.9F, 13.5F, 6.0F, 5.8F, NSDU)
            .texOffs(428, 148).addBox(-21.0F, -49.1F, -2.9F, 13.5F, 6.0F, 5.8F, NSDU)
            .texOffs(467, 148).addBox(-7.5F, -49.1F, -2.9F, 13.5F, 6.0F, 5.8F, NSEDU), PartPose.offsetAndRotation(0.0F, 46.0F, -16.0F, 0.0F, -1.5708F, 0.0F));
    }

    private static void fly3(PartDefinition root) {
        PartDefinition fly3 = root.addOrReplaceChild("fly3", CubeListBuilder.create()
            .texOffs(263, 194).addBox(-2.55F, -2.75F, -89.0F, 5.1F, 5.3F, 1.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -22.0F, 16.0F, -0.1349F, 0.0F, 0.0F));
        fly3.addOrReplaceChild("r769", CubeListBuilder.create()
            .texOffs(243, 160).addBox(-73.0F, -48.4F, -2.2F, 15.75F, 4.6F, 4.4F, NSWDU)
            .texOffs(284, 160).addBox(-57.25F, -48.4F, -2.2F, 15.75F, 4.6F, 4.4F, NSDU)
            .texOffs(325, 160).addBox(-41.5F, -48.4F, -2.2F, 16.0F, 4.6F, 4.4F, NSDU)
            .texOffs(366, 160).addBox(-25.5F, -48.4F, -2.2F, 15.75F, 4.6F, 4.4F, NSDU)
            .texOffs(407, 160).addBox(-9.75F, -48.4F, -2.2F, 15.75F, 4.6F, 4.4F, NSEDU), PartPose.offsetAndRotation(0.0F, 46.0F, -16.0F, 0.0F, -1.5708F, 0.0F));
        fly3.addOrReplaceChild("r770", CubeListBuilder.create()
            .texOffs(90, 171).addBox(-3.8439F, -3.7654F, 0.0F, 7.6485F, 8.433F, 0.0F, N), PartPose.offsetAndRotation(2.5F, -0.4F, -88.2F, -1.5708F, -1.3734F, 1.5708F));
        fly3.addOrReplaceChild("r771", CubeListBuilder.create()
            .texOffs(106, 171).addBox(-3.8047F, -3.7654F, 0.0F, 7.6485F, 8.433F, 0.0F, N), PartPose.offsetAndRotation(-2.5F, -0.4F, -88.2F, -1.5708F, 1.3734F, -1.5708F));
        fly3.addOrReplaceChild("r772", CubeListBuilder.create()
            .texOffs(311, 222).addBox(-2.0F, -2.6F, -0.6967F, 4.0F, 2.6F, 1.3933F, D), PartPose.offsetAndRotation(0.0F, -1.6F, -88.0F, -2.8798F, 0.0F, 3.1416F));
        fly3.addOrReplaceChild("r773", CubeListBuilder.create()
            .texOffs(322, 222).addBox(-2.0F, -2.6F, -0.6967F, 4.0F, 2.6F, 1.3933F, D), PartPose.offsetAndRotation(0.0F, -1.6F, -88.0F, -2.3562F, 0.0F, 3.1416F));
        fly3.addOrReplaceChild("r774", CubeListBuilder.create()
            .texOffs(333, 222).addBox(-2.0F, -2.6F, -0.6967F, 4.0F, 2.6F, 1.3933F, D), PartPose.offsetAndRotation(0.0F, -1.6F, -88.0F, -1.8326F, 0.0F, 3.1416F));
        fly3.addOrReplaceChild("r775", CubeListBuilder.create()
            .texOffs(377, 222).addBox(-2.0F, -2.6F, -0.6967F, 4.0F, 2.6F, 1.3933F, D), PartPose.offsetAndRotation(0.0F, -1.6F, -88.0F, 0.2618F, 0.0F, -3.1416F));
        fly3.addOrReplaceChild("r776", CubeListBuilder.create()
            .texOffs(388, 222).addBox(-2.0F, -2.6F, -0.6967F, 4.0F, 2.6F, 1.3933F, D), PartPose.offsetAndRotation(0.0F, -1.6F, -88.0F, 0.7854F, 0.0F, -3.1416F));
        fly3.addOrReplaceChild("r777", CubeListBuilder.create()
            .texOffs(399, 222).addBox(-2.0F, -2.6F, -0.6967F, 4.0F, 2.6F, 1.3933F, D), PartPose.offsetAndRotation(0.0F, -1.6F, -88.0F, 1.309F, 0.0F, -3.1416F));
        fly3.addOrReplaceChild("r778", CubeListBuilder.create()
            .texOffs(410, 222).addBox(-2.0F, -2.6F, -0.6967F, 4.0F, 2.6F, 1.3933F, D), PartPose.offsetAndRotation(0.0F, -1.6F, -88.0F, 1.8326F, 0.0F, -3.1416F));
        fly3.addOrReplaceChild("r779", CubeListBuilder.create()
            .texOffs(421, 222).addBox(-2.0F, -2.6F, -0.6967F, 4.0F, 2.6F, 1.3933F, D), PartPose.offsetAndRotation(0.0F, -1.6F, -88.0F, 2.3562F, 0.0F, -3.1416F));
        fly3.addOrReplaceChild("r780", CubeListBuilder.create()
            .texOffs(432, 222).addBox(-2.0F, -2.6F, -0.6967F, 4.0F, 2.6F, 1.3933F, D), PartPose.offsetAndRotation(0.0F, -1.6F, -88.0F, 2.8798F, 0.0F, -3.1416F));
        fly3.addOrReplaceChild("r781", CubeListBuilder.create()
            .texOffs(296, 206).addBox(-2.75F, -2.75F, 0.0F, 5.5F, 5.5F, 0.0F, N), PartPose.offsetAndRotation(2.0F, -1.6F, -88.0F, 0.0F, -1.5708F, 0.0F));
        fly3.addOrReplaceChild("r782", CubeListBuilder.create()
            .texOffs(307, 206).addBox(-2.75F, -2.75F, 0.0F, 5.5F, 5.5F, 0.0F, N), PartPose.offsetAndRotation(-2.0F, -1.6F, -88.0F, 0.0F, 1.5708F, 0.0F));
        fly3.addOrReplaceChild("r783", CubeListBuilder.create()
            .texOffs(467, 270).addBox(-2.9F, -0.8F, -0.3314F, 5.8F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(0.0F, -1.6F, -88.0F, -2.7489F, 0.0F, 3.1416F));
        fly3.addOrReplaceChild("r784", CubeListBuilder.create()
            .texOffs(481, 270).addBox(-2.9F, -0.8F, -0.3314F, 5.8F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(0.0F, -1.6F, -88.0F, -1.9635F, 0.0F, 3.1416F));
        fly3.addOrReplaceChild("r785", CubeListBuilder.create()
            .texOffs(495, 270).addBox(-2.9F, -0.8F, -0.3314F, 5.8F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(0.0F, -1.6F, -88.0F, -1.1781F, 0.0F, 3.1416F));
        fly3.addOrReplaceChild("r786", CubeListBuilder.create()
            .texOffs(0, 271).addBox(-2.9F, -0.8F, -0.3314F, 5.8F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(0.0F, -1.6F, -88.0F, -0.3927F, 0.0F, 3.1416F));
        fly3.addOrReplaceChild("r787", CubeListBuilder.create()
            .texOffs(14, 271).addBox(-2.9F, -0.8F, -0.3314F, 5.8F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(0.0F, -1.6F, -88.0F, 0.3927F, 0.0F, -3.1416F));
        fly3.addOrReplaceChild("r788", CubeListBuilder.create()
            .texOffs(28, 271).addBox(-2.9F, -0.8F, -0.3314F, 5.8F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(0.0F, -1.6F, -88.0F, 1.1781F, 0.0F, -3.1416F));
        fly3.addOrReplaceChild("r789", CubeListBuilder.create()
            .texOffs(42, 271).addBox(-2.9F, -0.8F, -0.3314F, 5.8F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(0.0F, -1.6F, -88.0F, 1.9635F, 0.0F, -3.1416F));
        fly3.addOrReplaceChild("r790", CubeListBuilder.create()
            .texOffs(56, 272).addBox(-2.9F, -0.8F, -0.3314F, 5.8F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(0.0F, -1.6F, -88.0F, 2.7489F, 0.0F, -3.1416F));
        fly3.addOrReplaceChild("r791", CubeListBuilder.create()
            .texOffs(472, 272).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(2.9F, -1.6F, -88.0F, 0.0F, -1.5708F, 0.0F));
        fly3.addOrReplaceChild("r792", CubeListBuilder.create()
            .texOffs(476, 272).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-2.9F, -1.6F, -88.0F, 0.0F, 1.5708F, 0.0F));
    }

    private static void cylA(PartDefinition root) {
        PartDefinition cyl_a = root.addOrReplaceChild("cyl_a", CubeListBuilder.create()
            .texOffs(329, 206).addBox(-2.75F, -2.75F, -32.0F, 5.5F, 5.5F, 0.0F, N)
            .texOffs(289, 194).addBox(-3.25F, -3.25F, -32.2F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -3.0F, 2.0F, -0.6076F, 0.0F, 0.0F));
        cyl_a.addOrReplaceChild("r793", CubeListBuilder.create()
            .texOffs(46, 207).addBox(-16.0F, -2.6F, -0.8448F, 32.0F, 2.6F, 1.6896F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -16.0F, 0.3142F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r794", CubeListBuilder.create()
            .texOffs(114, 207).addBox(-16.0F, -2.6F, -0.8448F, 32.0F, 2.6F, 1.6896F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -16.0F, 0.9425F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r795", CubeListBuilder.create()
            .texOffs(182, 207).addBox(-16.0F, -2.6F, -0.8448F, 32.0F, 2.6F, 1.6896F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -16.0F, 1.5708F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r796", CubeListBuilder.create()
            .texOffs(46, 212).addBox(-16.0F, -2.6F, -0.8448F, 32.0F, 2.6F, 1.6896F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -16.0F, 2.1991F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r797", CubeListBuilder.create()
            .texOffs(114, 212).addBox(-16.0F, -2.6F, -0.8448F, 32.0F, 2.6F, 1.6896F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -16.0F, 2.8274F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r798", CubeListBuilder.create()
            .texOffs(182, 212).addBox(-16.0F, -2.6F, -0.8448F, 32.0F, 2.6F, 1.6896F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -16.0F, -2.8274F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r799", CubeListBuilder.create()
            .texOffs(250, 212).addBox(-16.0F, -2.6F, -0.8448F, 32.0F, 2.6F, 1.6896F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -16.0F, -2.1991F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r800", CubeListBuilder.create()
            .texOffs(318, 212).addBox(-16.0F, -2.6F, -0.8448F, 32.0F, 2.6F, 1.6896F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -16.0F, -1.5708F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r801", CubeListBuilder.create()
            .texOffs(386, 212).addBox(-16.0F, -2.6F, -0.8448F, 32.0F, 2.6F, 1.6896F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -16.0F, -0.9425F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r802", CubeListBuilder.create()
            .texOffs(0, 217).addBox(-16.0F, -2.6F, -0.8448F, 32.0F, 2.6F, 1.6896F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -16.0F, -0.3142F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r803", CubeListBuilder.create()
            .texOffs(318, 206).addBox(-2.75F, -2.75F, 0.0F, 5.5F, 5.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.0F, 3.1416F));
        cyl_a.addOrReplaceChild("r804", CubeListBuilder.create()
            .texOffs(97, 227).addBox(-0.9585F, -2.95F, -0.8F, 1.917F, 2.95F, 1.6F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -31.4F, 0.0F, 0.0F, 0.3142F));
        cyl_a.addOrReplaceChild("r805", CubeListBuilder.create()
            .texOffs(105, 227).addBox(-0.9585F, -2.95F, -0.8F, 1.917F, 2.95F, 1.6F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -31.4F, 0.0F, 0.0F, 0.9425F));
        cyl_a.addOrReplaceChild("r806", CubeListBuilder.create()
            .texOffs(113, 227).addBox(-0.9585F, -2.95F, -0.8F, 1.917F, 2.95F, 1.6F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -31.4F, 0.0F, 0.0F, 1.5708F));
        cyl_a.addOrReplaceChild("r807", CubeListBuilder.create()
            .texOffs(121, 227).addBox(-0.9585F, -2.95F, -0.8F, 1.917F, 2.95F, 1.6F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -31.4F, 0.0F, 0.0F, 2.1991F));
        cyl_a.addOrReplaceChild("r808", CubeListBuilder.create()
            .texOffs(129, 227).addBox(-0.9585F, -2.95F, -0.8F, 1.917F, 2.95F, 1.6F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -31.4F, 0.0F, 0.0F, 2.8274F));
        cyl_a.addOrReplaceChild("r809", CubeListBuilder.create()
            .texOffs(137, 227).addBox(-0.9585F, -2.95F, -0.8F, 1.917F, 2.95F, 1.6F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -31.4F, 0.0F, 0.0F, -2.8274F));
        cyl_a.addOrReplaceChild("r810", CubeListBuilder.create()
            .texOffs(145, 227).addBox(-0.9585F, -2.95F, -0.8F, 1.917F, 2.95F, 1.6F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -31.4F, 0.0F, 0.0F, -2.1991F));
        cyl_a.addOrReplaceChild("r811", CubeListBuilder.create()
            .texOffs(153, 227).addBox(-0.9585F, -2.95F, -0.8F, 1.917F, 2.95F, 1.6F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -31.4F, 0.0F, 0.0F, -1.5708F));
        cyl_a.addOrReplaceChild("r812", CubeListBuilder.create()
            .texOffs(161, 227).addBox(-0.9585F, -2.95F, -0.8F, 1.917F, 2.95F, 1.6F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -31.4F, 0.0F, 0.0F, -0.9425F));
        cyl_a.addOrReplaceChild("r813", CubeListBuilder.create()
            .texOffs(169, 227).addBox(-0.9585F, -2.95F, -0.8F, 1.917F, 2.95F, 1.6F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -31.4F, 0.0F, 0.0F, -0.3142F));
        cyl_a.addOrReplaceChild("r814", CubeListBuilder.create()
            .texOffs(276, 194).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 0.0F, -30.6F, 3.1416F, 0.0F, 3.1416F));
        cyl_a.addOrReplaceChild("r815", CubeListBuilder.create()
            .texOffs(484, 217).addBox(-2.34F, -2.47F, -1.0231F, 4.68F, 2.47F, 2.0462F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.7489F, 0.0F, 3.1416F));
        cyl_a.addOrReplaceChild("r816", CubeListBuilder.create()
            .texOffs(498, 217).addBox(-2.34F, -2.47F, -1.0231F, 4.68F, 2.47F, 2.0462F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.9635F, 0.0F, 3.1416F));
        cyl_a.addOrReplaceChild("r817", CubeListBuilder.create()
            .texOffs(0, 222).addBox(-2.34F, -2.47F, -1.0231F, 4.68F, 2.47F, 2.0462F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.1781F, 0.0F, 3.1416F));
        cyl_a.addOrReplaceChild("r818", CubeListBuilder.create()
            .texOffs(14, 222).addBox(-2.34F, -2.47F, -1.0231F, 4.68F, 2.47F, 2.0462F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3927F, 0.0F, 3.1416F));
        cyl_a.addOrReplaceChild("r819", CubeListBuilder.create()
            .texOffs(28, 222).addBox(-2.34F, -2.47F, -1.0231F, 4.68F, 2.47F, 2.0462F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3927F, 0.0F, -3.1416F));
        cyl_a.addOrReplaceChild("r820", CubeListBuilder.create()
            .texOffs(56, 222).addBox(-2.34F, -2.47F, -1.0231F, 4.68F, 2.47F, 2.0462F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.9635F, 0.0F, -3.1416F));
        cyl_a.addOrReplaceChild("r821", CubeListBuilder.create()
            .texOffs(70, 222).addBox(-2.34F, -2.47F, -1.0231F, 4.68F, 2.47F, 2.0462F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.7489F, 0.0F, -3.1416F));
        cyl_a.addOrReplaceChild("r822", CubeListBuilder.create()
            .texOffs(340, 206).addBox(-2.75F, -2.75F, 0.0F, 5.5F, 5.5F, 0.0F, N), PartPose.offsetAndRotation(2.34F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r823", CubeListBuilder.create()
            .texOffs(351, 206).addBox(-2.75F, -2.75F, 0.0F, 5.5F, 5.5F, 0.0F, N), PartPose.offsetAndRotation(-2.34F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        cyl_a.addOrReplaceChild("r824", CubeListBuilder.create()
            .texOffs(395, 264).addBox(-14.0F, -0.28F, -0.28F, 28.0F, 0.56F, 0.56F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -3.1F, -16.0F, 0.0F, -1.5708F, 0.0F));
    }

    private static void rodA(PartDefinition root) {
        PartDefinition rod_a = root.addOrReplaceChild("rod_a", CubeListBuilder.create()
            .texOffs(386, 261).addBox(-1.5F, -1.5F, -31.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -23.9558F, -28.1381F, -3.7492F, 0.0F, 0.0F));
        rod_a.addOrReplaceChild("r825", CubeListBuilder.create()
            .texOffs(173, 243).addBox(-15.2F, -1.43F, -0.5924F, 30.4F, 1.43F, 1.1847F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -15.8F, 0.3927F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r826", CubeListBuilder.create()
            .texOffs(237, 243).addBox(-15.2F, -1.43F, -0.5924F, 30.4F, 1.43F, 1.1847F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -15.8F, 1.1781F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r827", CubeListBuilder.create()
            .texOffs(301, 243).addBox(-15.2F, -1.43F, -0.5924F, 30.4F, 1.43F, 1.1847F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -15.8F, 1.9635F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r828", CubeListBuilder.create()
            .texOffs(365, 243).addBox(-15.2F, -1.43F, -0.5924F, 30.4F, 1.43F, 1.1847F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -15.8F, 2.7489F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r829", CubeListBuilder.create()
            .texOffs(429, 243).addBox(-15.2F, -1.43F, -0.5924F, 30.4F, 1.43F, 1.1847F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -15.8F, -2.7489F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r830", CubeListBuilder.create()
            .texOffs(0, 244).addBox(-15.2F, -1.43F, -0.5924F, 30.4F, 1.43F, 1.1847F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -15.8F, -1.9635F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r831", CubeListBuilder.create()
            .texOffs(64, 244).addBox(-15.2F, -1.43F, -0.5924F, 30.4F, 1.43F, 1.1847F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -15.8F, -1.1781F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r832", CubeListBuilder.create()
            .texOffs(128, 246).addBox(-15.2F, -1.43F, -0.5924F, 30.4F, 1.43F, 1.1847F, D), PartPose.offsetAndRotation(0.0F, 0.0F, -15.8F, -0.3927F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r833", CubeListBuilder.create()
            .texOffs(380, 261).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, 0.0F, -0.6F, 3.1416F, 0.0F, 3.1416F));
        rod_a.addOrReplaceChild("r834", CubeListBuilder.create()
            .texOffs(84, 222).addBox(-2.34F, -2.21F, -0.9154F, 4.68F, 2.21F, 1.8308F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.7489F, 0.0F, 3.1416F));
        rod_a.addOrReplaceChild("r835", CubeListBuilder.create()
            .texOffs(98, 222).addBox(-2.34F, -2.21F, -0.9154F, 4.68F, 2.21F, 1.8308F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.9635F, 0.0F, 3.1416F));
        rod_a.addOrReplaceChild("r836", CubeListBuilder.create()
            .texOffs(112, 222).addBox(-2.34F, -2.21F, -0.9154F, 4.68F, 2.21F, 1.8308F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.1781F, 0.0F, 3.1416F));
        rod_a.addOrReplaceChild("r837", CubeListBuilder.create()
            .texOffs(126, 222).addBox(-2.34F, -2.21F, -0.9154F, 4.68F, 2.21F, 1.8308F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3927F, 0.0F, 3.1416F));
        rod_a.addOrReplaceChild("r838", CubeListBuilder.create()
            .texOffs(140, 222).addBox(-2.34F, -2.21F, -0.9154F, 4.68F, 2.21F, 1.8308F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3927F, 0.0F, -3.1416F));
        rod_a.addOrReplaceChild("r839", CubeListBuilder.create()
            .texOffs(154, 222).addBox(-2.34F, -2.21F, -0.9154F, 4.68F, 2.21F, 1.8308F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.1781F, 0.0F, -3.1416F));
        rod_a.addOrReplaceChild("r840", CubeListBuilder.create()
            .texOffs(168, 222).addBox(-2.34F, -2.21F, -0.9154F, 4.68F, 2.21F, 1.8308F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.9635F, 0.0F, -3.1416F));
        rod_a.addOrReplaceChild("r841", CubeListBuilder.create()
            .texOffs(182, 222).addBox(-2.34F, -2.21F, -0.9154F, 4.68F, 2.21F, 1.8308F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.7489F, 0.0F, -3.1416F));
        rod_a.addOrReplaceChild("r842", CubeListBuilder.create()
            .texOffs(443, 222).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(2.34F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        rod_a.addOrReplaceChild("r843", CubeListBuilder.create()
            .texOffs(453, 222).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(-2.34F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
    }

    private static void cable(PartDefinition root) {
        root.addOrReplaceChild("cable", CubeListBuilder.create()
            .texOffs(501, 26).addBox(0.65F, 0.0F, -0.25F, 0.5F, 16.0F, 0.5F, CubeDeformation.NONE)
            .texOffs(503, 26).addBox(-1.15F, 0.0F, -0.25F, 0.5F, 16.0F, 0.5F, CubeDeformation.NONE), PartPose.offset(0.0F, -33.8389F, -71.2F));
    }

    private static void hook(PartDefinition root) {
        PartDefinition hook = root.addOrReplaceChild("hook", CubeListBuilder.create(), PartPose.offset(0.0F, -16.8F, -71.2F));
        hook.addOrReplaceChild("r844", CubeListBuilder.create()
            .texOffs(490, 170).addBox(-73.8F, -50.0F, -2.7F, 5.2F, 5.8F, 1.4F, CubeDeformation.NONE)
            .texOffs(177, 227).addBox(-73.0F, -49.0F, -2.85F, 3.6F, 3.8F, 0.2F, NWEDU)
            .texOffs(490, 178).addBox(-73.8F, -50.0F, 1.3F, 5.2F, 5.8F, 1.4F, CubeDeformation.NONE)
            .texOffs(185, 227).addBox(-73.0F, -49.0F, 2.65F, 3.6F, 3.8F, 0.2F, SWEDU), PartPose.offsetAndRotation(0.0F, 40.8F, 71.2F, 0.0F, -1.5708F, 0.0F));
        hook.addOrReplaceChild("r845", CubeListBuilder.create()
            .texOffs(501, 222).addBox(-0.7148F, -2.2F, -1.3F, 1.4296F, 2.2F, 2.6F, D), PartPose.offsetAndRotation(0.0F, -6.6F, 0.0F, -1.5708F, -1.2566F, 1.5708F));
        hook.addOrReplaceChild("r846", CubeListBuilder.create()
            .texOffs(0, 227).addBox(-0.7148F, -2.2F, -1.3F, 1.4296F, 2.2F, 2.6F, D), PartPose.offsetAndRotation(0.0F, -6.6F, 0.0F, -1.5708F, -0.6283F, 1.5708F));
        hook.addOrReplaceChild("r847", CubeListBuilder.create()
            .texOffs(9, 227).addBox(-0.7148F, -2.2F, -1.3F, 1.4296F, 2.2F, 2.6F, D), PartPose.offsetAndRotation(0.0F, -6.6F, 0.0F, -1.5708F, 0.0F, 1.5708F));
        hook.addOrReplaceChild("r848", CubeListBuilder.create()
            .texOffs(18, 227).addBox(-0.7148F, -2.2F, -1.3F, 1.4296F, 2.2F, 2.6F, D), PartPose.offsetAndRotation(0.0F, -6.6F, 0.0F, -1.5708F, 0.6283F, 1.5708F));
        hook.addOrReplaceChild("r849", CubeListBuilder.create()
            .texOffs(27, 227).addBox(-0.7148F, -2.2F, -1.3F, 1.4296F, 2.2F, 2.6F, D), PartPose.offsetAndRotation(0.0F, -6.6F, 0.0F, -1.5708F, 1.2566F, 1.5708F));
        hook.addOrReplaceChild("r850", CubeListBuilder.create()
            .texOffs(36, 227).addBox(-0.7148F, -2.2F, -1.3F, 1.4296F, 2.2F, 2.6F, D), PartPose.offsetAndRotation(0.0F, -6.6F, 0.0F, 1.5708F, 1.2566F, -1.5708F));
        hook.addOrReplaceChild("r851", CubeListBuilder.create()
            .texOffs(45, 227).addBox(-0.7148F, -2.2F, -1.3F, 1.4296F, 2.2F, 2.6F, D), PartPose.offsetAndRotation(0.0F, -6.6F, 0.0F, 1.5708F, 0.6283F, -1.5708F));
        hook.addOrReplaceChild("r852", CubeListBuilder.create()
            .texOffs(54, 227).addBox(-0.7148F, -2.2F, -1.3F, 1.4296F, 2.2F, 2.6F, D), PartPose.offsetAndRotation(0.0F, -6.6F, 0.0F, 1.5708F, 0.0F, -1.5708F));
        hook.addOrReplaceChild("r853", CubeListBuilder.create()
            .texOffs(63, 227).addBox(-0.7148F, -2.2F, -1.3F, 1.4296F, 2.2F, 2.6F, D), PartPose.offsetAndRotation(0.0F, -6.6F, 0.0F, 1.5708F, -0.6283F, -1.5708F));
        hook.addOrReplaceChild("r854", CubeListBuilder.create()
            .texOffs(72, 227).addBox(-0.7148F, -2.2F, -1.3F, 1.4296F, 2.2F, 2.6F, D), PartPose.offsetAndRotation(0.0F, -6.6F, 0.0F, 1.5708F, -1.2566F, -1.5708F));
        hook.addOrReplaceChild("r855", CubeListBuilder.create()
            .texOffs(463, 222).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(1.3F, -6.6F, 0.0F, 0.0F, -1.5708F, 0.0F));
        hook.addOrReplaceChild("r856", CubeListBuilder.create()
            .texOffs(473, 222).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(-1.3F, -6.6F, 0.0F, 0.0F, 1.5708F, 0.0F));
        PartDefinition hook_detail = hook.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(168, 240).addBox(-0.6F, -4.0F, -0.6F, 1.2F, 2.2F, 1.2F, CubeDeformation.NONE), PartPose.ZERO);
        hook_detail.addOrReplaceChild("r857", CubeListBuilder.create()
            .texOffs(65, 262).addBox(-0.574F, -0.55F, -0.55F, 1.1481F, 1.1F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -1.753F, -0.2999F, 1.5708F, -1.3526F, -1.5708F));
        hook_detail.addOrReplaceChild("r858", CubeListBuilder.create()
            .texOffs(70, 264).addBox(-0.574F, -0.55F, -0.55F, 1.1481F, 1.1F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -1.1446F, -1.1688F, 1.5708F, -0.5672F, -1.5708F));
        hook_detail.addOrReplaceChild("r859", CubeListBuilder.create()
            .texOffs(75, 264).addBox(-0.574F, -0.55F, -0.55F, 1.1481F, 1.1F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -0.1001F, -1.353F, -1.5708F, 0.2182F, -1.5708F));
        hook_detail.addOrReplaceChild("r860", CubeListBuilder.create()
            .texOffs(80, 264).addBox(-0.574F, -0.55F, -0.55F, 1.1481F, 1.1F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.7688F, -0.7446F, -1.5708F, 1.0036F, -1.5708F));
        hook_detail.addOrReplaceChild("r861", CubeListBuilder.create()
            .texOffs(85, 264).addBox(-0.574F, -0.55F, -0.55F, 1.1481F, 1.1F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.953F, 0.2999F, 1.5708F, 1.3526F, 1.5708F));
        hook_detail.addOrReplaceChild("r862", CubeListBuilder.create()
            .texOffs(90, 264).addBox(-0.574F, -0.55F, -0.55F, 1.1481F, 1.1F, 1.1F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.3446F, 1.1688F, 1.5708F, 0.5672F, 1.5708F));
    }
}
