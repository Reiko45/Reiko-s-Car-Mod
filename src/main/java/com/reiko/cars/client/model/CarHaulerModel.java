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
 * Car Hauler: the same model as {@code blockbench/car_hauler.bbmodel}. Both are written, with the texture
 * {@code textures/entity/trailer/car_hauler.png}, by {@code tools/models/build.py car_hauler}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link TrailerModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class CarHaulerModel {
    private static final Set<Direction> D = EnumSet.of(Direction.DOWN);
    private static final Set<Direction> N = EnumSet.of(Direction.NORTH);
    private static final Set<Direction> NDU = EnumSet.of(Direction.NORTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NEDU = EnumSet.of(Direction.NORTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NS = EnumSet.of(Direction.NORTH, Direction.SOUTH);
    private static final Set<Direction> NSD = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.DOWN);
    private static final Set<Direction> NSDU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NSE = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.EAST);
    private static final Set<Direction> NSEDU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NSEU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.UP);
    private static final Set<Direction> NSU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.UP);
    private static final Set<Direction> NSW = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST);
    private static final Set<Direction> NSWDU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NSWE = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> NSWED = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NSWEU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> NSWU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.UP);
    private static final Set<Direction> NWDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWE = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> NWEDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWEU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> SDU = EnumSet.of(Direction.SOUTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SE = EnumSet.of(Direction.SOUTH, Direction.EAST);
    private static final Set<Direction> SEDU = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SEU = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.UP);
    private static final Set<Direction> SW = EnumSet.of(Direction.SOUTH, Direction.WEST);
    private static final Set<Direction> SWDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWE = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> SWED = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> SWEDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWEU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> SWU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.UP);

    private CarHaulerModel() {
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        trim(root);
        trim2(root);
        wheelL1(root);
        wheelR1(root);
        wheelL2(root);
        wheelR2(root);
        body(root);
        lights(root);
        signalL(root);
        signalR(root);
        return LayerDefinition.create(mesh, 256, 256);
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(207, 64).addBox(11.7F, -18.0F, -38.3F, 2.6F, 13.0F, 2.6F, NSWEU)
            .texOffs(246, 155).addBox(12.1F, -5.4F, -37.9F, 1.8F, 4.2F, 1.8F, NSWE)
            .texOffs(197, 148).addBox(8.2F, -13.2F, 35.7F, 2.4F, 3.8F, 2.6F, NSWEU)
            .texOffs(207, 148).addBox(8.2F, -13.2F, 49.7F, 2.4F, 3.8F, 2.6F, NSWEU)
            .texOffs(217, 148).addBox(8.2F, -13.2F, 63.7F, 2.4F, 3.8F, 2.6F, NSWEU)
            .texOffs(238, 93).addBox(9.8F, -14.4F, 67.2F, 8.0F, 12.4F, 0.5F, NSWEU)
            .texOffs(244, 62).addBox(10.0F, -22.0F, 70.0F, 2.0F, 14.6F, 1.6F, CubeDeformation.NONE)
            .texOffs(78, 65).addBox(-14.3F, -18.0F, -38.3F, 2.6F, 13.0F, 2.6F, NSWEU)
            .texOffs(50, 157).addBox(-13.9F, -5.4F, -37.9F, 1.8F, 4.2F, 1.8F, NSWE)
            .texOffs(227, 148).addBox(-10.6F, -13.2F, 35.7F, 2.4F, 3.8F, 2.6F, CubeDeformation.NONE)
            .texOffs(237, 148).addBox(-10.6F, -13.2F, 49.7F, 2.4F, 3.8F, 2.6F, CubeDeformation.NONE)
            .texOffs(0, 151).addBox(-10.6F, -13.2F, 63.7F, 2.4F, 3.8F, 2.6F, CubeDeformation.NONE)
            .texOffs(172, 97).addBox(-17.8F, -14.4F, 67.2F, 8.0F, 12.4F, 0.5F, NSWEU)
            .texOffs(199, 64).addBox(-12.0F, -22.0F, 70.0F, 2.0F, 14.6F, 1.6F, CubeDeformation.NONE)
            .texOffs(208, 181).addBox(-7.8F, -17.6F, -40.0F, 15.6F, 3.0F, 1.0F, NSU)
            .texOffs(128, 182).addBox(-7.8F, -17.6F, -25.0F, 15.6F, 3.0F, 1.0F, NSU)
            .texOffs(0, 183).addBox(-7.8F, -17.6F, -10.0F, 15.6F, 3.0F, 1.0F, NSU)
            .texOffs(34, 183).addBox(-7.8F, -17.6F, 5.0F, 15.6F, 3.0F, 1.0F, NSU)
            .texOffs(68, 183).addBox(-7.8F, -17.6F, 20.0F, 15.6F, 3.0F, 1.0F, NSU)
            .texOffs(162, 185).addBox(-7.8F, -17.6F, 35.0F, 15.6F, 3.0F, 1.0F, NSU)
            .texOffs(196, 185).addBox(0.0F, -8.2F, 70.4F, 15.2F, 2.2F, 1.5F, NSEDU)
            .texOffs(102, 186).addBox(-15.2F, -8.2F, 70.4F, 15.2F, 2.2F, 1.5F, NSWDU)
            .texOffs(138, 219).addBox(3.5F, -11.1F, 39.4F, 3.0F, 3.0F, 0.0F, N)
            .texOffs(138, 219).addBox(-6.5F, -11.1F, 39.4F, 3.0F, 3.0F, 0.0F, N)
            .texOffs(138, 219).addBox(3.5F, -11.1F, 53.4F, 3.0F, 3.0F, 0.0F, N)
            .texOffs(138, 219).addBox(-6.5F, -11.1F, 53.4F, 3.0F, 3.0F, 0.0F, N)
            .texOffs(0, 110).addBox(0.0F, -41.6F, -52.2F, 12.4F, 8.2F, 2.0F, NSEDU)
            .texOffs(134, 110).addBox(-12.4F, -41.6F, -52.2F, 12.4F, 8.2F, 2.0F, NSWDU)
            .texOffs(128, 178).addBox(0.0F, -45.0F, -52.3F, 17.3F, 1.2F, 2.2F, NSEDU)
            .texOffs(168, 181).addBox(-17.3F, -45.0F, -52.3F, 17.3F, 1.2F, 2.2F, NSWDU)
            .texOffs(251, 176).addBox(16.75F, -21.6F, -44.9F, 0.6F, 3.0F, 1.8F, NSEDU)
            .texOffs(23, 178).addBox(16.75F, -21.6F, -32.9F, 0.6F, 3.0F, 1.8F, NSEDU)
            .texOffs(28, 178).addBox(16.75F, -21.6F, -20.9F, 0.6F, 3.0F, 1.8F, NSEDU)
            .texOffs(33, 178).addBox(16.75F, -21.6F, -8.9F, 0.6F, 3.0F, 1.8F, NSEDU)
            .texOffs(38, 178).addBox(16.75F, -21.6F, 3.1F, 0.6F, 3.0F, 1.8F, NSEDU)
            .texOffs(43, 178).addBox(16.75F, -21.6F, 15.1F, 0.6F, 3.0F, 1.8F, NSEDU)
            .texOffs(48, 178).addBox(16.75F, -21.6F, 27.1F, 0.6F, 3.0F, 1.8F, NSEDU)
            .texOffs(53, 178).addBox(16.75F, -21.6F, 39.1F, 0.6F, 3.0F, 1.8F, NSEDU)
            .texOffs(58, 178).addBox(16.75F, -21.6F, 51.1F, 0.6F, 3.0F, 1.8F, NSEDU)
            .texOffs(63, 178).addBox(16.75F, -21.6F, 63.1F, 0.6F, 3.0F, 1.8F, NSEDU)
            .texOffs(8, 195).addBox(12.8F, -23.6F, -41.0F, 1.6F, 1.2F, 2.0F, NSWED)
            .texOffs(24, 195).addBox(12.8F, -23.6F, -7.0F, 1.6F, 1.2F, 2.0F, NSWED)
            .texOffs(40, 195).addBox(12.8F, -23.6F, 21.0F, 1.6F, 1.2F, 2.0F, NSWED)
            .texOffs(56, 195).addBox(12.8F, -23.6F, 59.0F, 1.6F, 1.2F, 2.0F, NSWED)
            .texOffs(226, 34).addBox(6.1F, -46.0F, 70.2F, 1.0F, 24.0F, 1.8F, CubeDeformation.NONE)
            .texOffs(226, 60).addBox(12.9F, -46.0F, 70.2F, 1.0F, 24.0F, 1.8F, NSWED)
            .texOffs(68, 178).addBox(-17.45F, -21.6F, -44.9F, 0.6F, 3.0F, 1.8F, NSWDU)
            .texOffs(73, 178).addBox(-17.45F, -21.6F, -32.9F, 0.6F, 3.0F, 1.8F, NSWDU)
            .texOffs(78, 178).addBox(-17.45F, -21.6F, -20.9F, 0.6F, 3.0F, 1.8F, NSWDU)
            .texOffs(83, 178).addBox(-17.45F, -21.6F, -8.9F, 0.6F, 3.0F, 1.8F, NSWDU)
            .texOffs(88, 178).addBox(-17.45F, -21.6F, 3.1F, 0.6F, 3.0F, 1.8F, NSWDU)
            .texOffs(93, 178).addBox(-17.45F, -21.6F, 15.1F, 0.6F, 3.0F, 1.8F, NSWDU)
            .texOffs(98, 178).addBox(-17.45F, -21.6F, 27.1F, 0.6F, 3.0F, 1.8F, NSWDU)
            .texOffs(103, 178).addBox(-17.45F, -21.6F, 39.1F, 0.6F, 3.0F, 1.8F, NSWDU)
            .texOffs(108, 178).addBox(-17.45F, -21.6F, 51.1F, 0.6F, 3.0F, 1.8F, NSWDU)
            .texOffs(113, 178).addBox(-17.45F, -21.6F, 63.1F, 0.6F, 3.0F, 1.8F, NSWDU)
            .texOffs(131, 197).addBox(-14.4F, -23.6F, -41.0F, 1.6F, 1.2F, 2.0F, NSWED)
            .texOffs(147, 197).addBox(-14.4F, -23.6F, -7.0F, 1.6F, 1.2F, 2.0F, NSWED)
            .texOffs(163, 197).addBox(-14.4F, -23.6F, 21.0F, 1.6F, 1.2F, 2.0F, NSWED)
            .texOffs(179, 197).addBox(-14.4F, -23.6F, 59.0F, 1.6F, 1.2F, 2.0F, NSWED)
            .texOffs(232, 62).addBox(-7.1F, -46.0F, 70.2F, 1.0F, 24.0F, 1.8F, NSWED)
            .texOffs(238, 62).addBox(-13.9F, -46.0F, 70.2F, 1.0F, 24.0F, 1.8F, CubeDeformation.NONE)
            .texOffs(140, 64).addBox(-9.4F, -36.0F, -69.0F, 18.8F, 5.6F, 10.4F, NSWE)
            .texOffs(0, 178).addBox(-5.6F, -26.6F, -72.3F, 11.2F, 4.2F, 0.25F, NWEDU)
            .texOffs(144, 219).addBox(2.8F, -25.4F, -72.8F, 2.0F, 2.0F, 0.55F, NWEDU)
            .texOffs(150, 219).addBox(-4.8F, -25.4F, -72.8F, 2.0F, 2.0F, 0.55F, NWEDU)
            .texOffs(69, 219).addBox(-1.3F, -25.6F, -72.8F, 2.6F, 2.4F, 0.55F, NWEDU)
            .texOffs(126, 138).addBox(0.0F, -21.8F, 70.2F, 16.9F, 7.8F, 1.6F, NSEDU)
            .texOffs(163, 138).addBox(-16.9F, -21.8F, 70.2F, 16.9F, 7.8F, 1.6F, NSWDU)
            .texOffs(168, 213).addBox(0.0F, -21.4F, 71.7F, 10.8F, 1.8F, 0.3F, SEDU)
            .texOffs(191, 213).addBox(-10.8F, -21.4F, 71.7F, 10.8F, 1.8F, 0.3F, SWDU)
            .texOffs(243, 166).addBox(11.75F, -20.85F, 71.6F, 4.9F, 3.5F, 0.7F, SWEDU)
            .texOffs(243, 171).addBox(-16.65F, -20.85F, 71.6F, 4.9F, 3.5F, 0.7F, SWEDU), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(62, 163).addBox(-46.0F, -17.4F, -8.35F, 28.75F, 4.0F, 0.7F, NSW)
            .texOffs(121, 163).addBox(-17.25F, -17.4F, -8.35F, 28.75F, 4.0F, 0.7F, NS)
            .texOffs(180, 166).addBox(11.5F, -17.4F, -8.35F, 28.75F, 4.0F, 0.7F, NS)
            .texOffs(0, 168).addBox(40.25F, -17.4F, -8.35F, 28.75F, 4.0F, 0.7F, NSE)
            .texOffs(59, 168).addBox(-46.0F, -17.4F, 7.65F, 28.75F, 4.0F, 0.7F, NSW)
            .texOffs(118, 168).addBox(-17.25F, -17.4F, 7.65F, 28.75F, 4.0F, 0.7F, NS)
            .texOffs(177, 171).addBox(11.5F, -17.4F, 7.65F, 28.75F, 4.0F, 0.7F, NS)
            .texOffs(0, 173).addBox(40.25F, -17.4F, 7.65F, 28.75F, 4.0F, 0.7F, NSE)
            .texOffs(0, 84).addBox(-24.0F, -13.8F, -16.8F, 18.0F, 7.2F, 5.8F, CubeDeformation.NONE)
            .texOffs(28, 151).addBox(-23.2F, -13.0F, -17.05F, 16.4F, 5.6F, 0.35F, NWEDU)
            .texOffs(48, 86).addBox(-24.0F, -13.8F, 11.0F, 18.0F, 7.2F, 5.8F, CubeDeformation.NONE)
            .texOffs(62, 151).addBox(-23.2F, -13.0F, 16.75F, 16.4F, 5.6F, 0.35F, SWEDU)
            .texOffs(28, 157).addBox(-57.6F, -35.0F, -5.2F, 4.0F, 4.6F, 1.2F, NSWED)
            .texOffs(39, 157).addBox(-57.6F, -35.0F, 4.0F, 4.0F, 4.6F, 1.2F, NSWED)
            .texOffs(76, 219).addBox(-61.45F, -24.85F, -17.3F, 2.9F, 1.9F, 0.4F, CubeDeformation.NONE)
            .texOffs(83, 219).addBox(-61.45F, -24.85F, 16.9F, 2.9F, 1.9F, 0.4F, CubeDeformation.NONE)
            .texOffs(90, 219).addBox(-21.45F, -18.25F, -17.2F, 2.9F, 1.9F, 0.4F, NWEDU)
            .texOffs(97, 219).addBox(18.55F, -18.25F, -17.2F, 2.9F, 1.9F, 0.4F, NWEDU)
            .texOffs(104, 219).addBox(60.55F, -18.25F, -17.2F, 2.9F, 1.9F, 0.4F, NWEDU)
            .texOffs(111, 219).addBox(-21.45F, -18.25F, 16.8F, 2.9F, 1.9F, 0.4F, SWEDU)
            .texOffs(118, 219).addBox(18.55F, -18.25F, 16.8F, 2.9F, 1.9F, 0.4F, SWEDU)
            .texOffs(125, 219).addBox(60.55F, -18.25F, 16.8F, 2.9F, 1.9F, 0.4F, SWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(90, 34).addBox(6.4F, 17.25F, -13.5F, 3.2F, 28.75F, 0.7F, NSWEU)
            .texOffs(98, 34).addBox(6.4F, -11.5F, -13.5F, 3.2F, 28.75F, 0.7F, SWE)
            .texOffs(106, 34).addBox(6.4F, -40.25F, -13.5F, 3.2F, 28.75F, 0.7F, SWE)
            .texOffs(114, 34).addBox(6.4F, -69.0F, -13.5F, 3.2F, 28.75F, 0.7F, SWED)
            .texOffs(122, 34).addBox(6.4F, 17.25F, -18.0F, 3.2F, 28.75F, 0.7F, SWEU)
            .texOffs(130, 34).addBox(6.4F, -11.5F, -18.0F, 3.2F, 28.75F, 0.7F, SWE)
            .texOffs(138, 34).addBox(6.4F, -40.25F, -18.0F, 3.2F, 28.75F, 0.7F, SWE)
            .texOffs(146, 34).addBox(6.4F, -69.0F, -18.0F, 3.2F, 28.75F, 0.7F, SWE)
            .texOffs(222, 155).addBox(10.7F, 34.7F, -1.0F, 4.6F, 4.6F, 1.0F, CubeDeformation.NONE)
            .texOffs(249, 193).addBox(11.9F, 35.9F, -1.9F, 2.2F, 2.2F, 1.0F, NWEDU)
            .texOffs(218, 64).addBox(8.5F, -50.4F, -9.6F, 1.8F, 12.8F, 0.6F, CubeDeformation.NONE)
            .texOffs(250, 138).addBox(8.5F, -48.7F, -10.3F, 1.8F, 9.4F, 0.6F, CubeDeformation.NONE)
            .texOffs(247, 148).addBox(8.5F, -47.0F, -11.0F, 1.8F, 6.0F, 0.6F, CubeDeformation.NONE)
            .texOffs(218, 78).addBox(8.5F, -64.4F, -9.6F, 1.8F, 12.8F, 0.6F, CubeDeformation.NONE)
            .texOffs(110, 141).addBox(8.5F, -62.7F, -10.3F, 1.8F, 9.4F, 0.6F, CubeDeformation.NONE)
            .texOffs(10, 151).addBox(8.5F, -61.0F, -11.0F, 1.8F, 6.0F, 0.6F, CubeDeformation.NONE)
            .texOffs(154, 34).addBox(-9.6F, 17.25F, -13.5F, 3.2F, 28.75F, 0.7F, NSWEU)
            .texOffs(162, 34).addBox(-9.6F, -11.5F, -13.5F, 3.2F, 28.75F, 0.7F, SWE)
            .texOffs(170, 34).addBox(-9.6F, -40.25F, -13.5F, 3.2F, 28.75F, 0.7F, SWE)
            .texOffs(178, 34).addBox(-9.6F, -69.0F, -13.5F, 3.2F, 28.75F, 0.7F, SWED)
            .texOffs(186, 34).addBox(-9.6F, 17.25F, -18.0F, 3.2F, 28.75F, 0.7F, SWEU)
            .texOffs(194, 34).addBox(-9.6F, -11.5F, -18.0F, 3.2F, 28.75F, 0.7F, SWE)
            .texOffs(202, 34).addBox(-9.6F, -40.25F, -18.0F, 3.2F, 28.75F, 0.7F, SWE)
            .texOffs(210, 34).addBox(-9.6F, -69.0F, -18.0F, 3.2F, 28.75F, 0.7F, SWED)
            .texOffs(234, 155).addBox(-15.3F, 34.7F, -1.0F, 4.6F, 4.6F, 1.0F, CubeDeformation.NONE)
            .texOffs(203, 197).addBox(-14.1F, 35.9F, -1.9F, 2.2F, 2.2F, 1.0F, NWEDU)
            .texOffs(244, 79).addBox(-10.3F, -50.4F, -9.6F, 1.8F, 12.8F, 0.6F, CubeDeformation.NONE)
            .texOffs(115, 141).addBox(-10.3F, -48.7F, -10.3F, 1.8F, 9.4F, 0.6F, CubeDeformation.NONE)
            .texOffs(15, 151).addBox(-10.3F, -47.0F, -11.0F, 1.8F, 6.0F, 0.6F, CubeDeformation.NONE)
            .texOffs(249, 79).addBox(-10.3F, -64.4F, -9.6F, 1.8F, 12.8F, 0.6F, CubeDeformation.NONE)
            .texOffs(120, 141).addBox(-10.3F, -62.7F, -10.3F, 1.8F, 9.4F, 0.6F, CubeDeformation.NONE)
            .texOffs(20, 151).addBox(-10.3F, -61.0F, -11.0F, 1.8F, 6.0F, 0.6F, CubeDeformation.NONE)
            .texOffs(90, 64).addBox(-12.0F, 45.0F, -19.0F, 24.0F, 21.0F, 1.0F, SE)
            .texOffs(204, 92).addBox(0.0F, 59.75F, -18.8F, 16.2F, 11.65F, 0.8F, SEU)
            .texOffs(0, 97).addBox(0.0F, 48.0F, -18.8F, 16.2F, 11.75F, 0.8F, SE)
            .texOffs(138, 97).addBox(-16.2F, 59.75F, -18.8F, 16.2F, 11.65F, 0.8F, SWU)
            .texOffs(34, 99).addBox(-16.2F, 48.0F, -18.8F, 16.2F, 11.75F, 0.8F, SW)
            .texOffs(200, 138).addBox(0.0F, 61.25F, -30.5F, 14.4F, 8.75F, 0.5F, NSEU)
            .texOffs(0, 141).addBox(0.0F, 52.4F, -30.5F, 14.4F, 8.85F, 0.5F, NSE)
            .texOffs(30, 141).addBox(-14.4F, 61.25F, -30.5F, 14.4F, 8.75F, 0.5F, NSWU)
            .texOffs(60, 141).addBox(-14.4F, 52.4F, -30.5F, 14.4F, 8.85F, 0.5F, NSW)
            .texOffs(234, 0).addBox(15.7F, 18.25F, -22.9F, 1.8F, 29.75F, 1.1F, NSWEU)
            .texOffs(240, 0).addBox(15.7F, -11.5F, -22.9F, 1.8F, 29.75F, 1.1F, NSWE)
            .texOffs(246, 0).addBox(15.7F, -41.25F, -22.9F, 1.8F, 29.75F, 1.1F, NSWE)
            .texOffs(234, 31).addBox(15.7F, -71.0F, -22.9F, 1.8F, 29.75F, 1.1F, NSWED)
            .texOffs(0, 195).addBox(11.4F, 38.4F, -22.5F, 3.2F, 3.2F, 0.6F, NWEDU)
            .texOffs(16, 195).addBox(11.4F, 4.4F, -22.5F, 3.2F, 3.2F, 0.6F, NWEDU)
            .texOffs(32, 195).addBox(11.4F, -23.6F, -22.5F, 3.2F, 3.2F, 0.6F, NWEDU)
            .texOffs(48, 195).addBox(11.4F, -61.6F, -22.5F, 3.2F, 3.2F, 0.6F, NWEDU)
            .texOffs(240, 31).addBox(-17.5F, 18.25F, -22.9F, 1.8F, 29.75F, 1.1F, NSWEU)
            .texOffs(246, 31).addBox(-17.5F, -11.5F, -22.9F, 1.8F, 29.75F, 1.1F, NSWE)
            .texOffs(78, 34).addBox(-17.5F, -41.25F, -22.9F, 1.8F, 29.75F, 1.1F, NSWE)
            .texOffs(84, 34).addBox(-17.5F, -71.0F, -22.9F, 1.8F, 29.75F, 1.1F, NSWED)
            .texOffs(64, 195).addBox(-14.6F, 38.4F, -22.5F, 3.2F, 3.2F, 0.6F, NWEDU)
            .texOffs(139, 197).addBox(-14.6F, 4.4F, -22.5F, 3.2F, 3.2F, 0.6F, NWEDU)
            .texOffs(155, 197).addBox(-14.6F, -23.6F, -22.5F, 3.2F, 3.2F, 0.6F, NWEDU)
            .texOffs(171, 197).addBox(-14.6F, -61.6F, -22.5F, 3.2F, 3.2F, 0.6F, NWEDU)
            .texOffs(0, 0).addBox(0.0F, 18.25F, -21.9F, 15.4F, 29.75F, 3.9F, NS)
            .texOffs(39, 0).addBox(0.0F, -11.25F, -21.9F, 15.4F, 29.5F, 3.9F, NS)
            .texOffs(78, 0).addBox(0.0F, -41.0F, -21.9F, 15.4F, 29.75F, 3.9F, NS)
            .texOffs(117, 0).addBox(0.0F, -70.6F, -21.9F, 15.4F, 29.6F, 3.9F, NS)
            .texOffs(156, 0).addBox(-15.4F, 18.25F, -21.9F, 15.4F, 29.75F, 3.9F, NS)
            .texOffs(195, 0).addBox(-15.4F, -11.25F, -21.9F, 15.4F, 29.5F, 3.9F, NS)
            .texOffs(0, 34).addBox(-15.4F, -41.0F, -21.9F, 15.4F, 29.75F, 3.9F, NS)
            .texOffs(39, 34).addBox(-15.4F, -70.6F, -21.9F, 15.4F, 29.6F, 3.9F, NSD)
            .texOffs(96, 86).addBox(-9.8F, 58.2F, -36.8F, 19.6F, 11.2F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(250, 216).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -15.6F, -56.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(132, 219).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -16.4F, -56.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(123, 239).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-16.2F, -8.6F, -37.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(126, 239).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-17.8F, -8.6F, -37.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(201, 219).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(9.9F, -8.0F, 44.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(206, 219).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-9.9F, -8.0F, 44.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(211, 219).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(9.9F, -8.0F, 58.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(216, 219).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-9.9F, -8.0F, 58.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(138, 219).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(5.0F, -9.6F, 41.8F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(138, 219).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-5.0F, -9.6F, 41.8F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(138, 219).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(5.0F, -9.6F, 55.8F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(138, 219).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-5.0F, -9.6F, 55.8F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(0, 187).addBox(-6.4F, -1.8F, -0.5849F, 12.8F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 30.0F, -2.8274F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(29, 187).addBox(-6.4F, -1.8F, -0.5849F, 12.8F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 30.0F, -2.1991F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(58, 187).addBox(-6.4F, -1.8F, -0.5849F, 12.8F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 30.0F, -1.5708F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(136, 189).addBox(-6.4F, -1.8F, -0.5849F, 12.8F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 30.0F, -0.9425F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(165, 189).addBox(-6.4F, -1.8F, -0.5849F, 12.8F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 30.0F, -0.3142F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(194, 189).addBox(-6.4F, -1.8F, -0.5849F, 12.8F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 30.0F, 0.3142F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(223, 189).addBox(-6.4F, -1.8F, -0.5849F, 12.8F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 30.0F, 0.9425F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(87, 190).addBox(-6.4F, -1.8F, -0.5849F, 12.8F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 30.0F, 1.5708F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(0, 191).addBox(-6.4F, -1.8F, -0.5849F, 12.8F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 30.0F, 2.1991F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(29, 191).addBox(-6.4F, -1.8F, -0.5849F, 12.8F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 30.0F, 2.8274F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(115, 194).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(6.4F, -11.0F, 30.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(123, 194).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-6.4F, -11.0F, 30.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(107, 239).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(6.0F, -22.0F, 71.1F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(111, 239).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(14.0F, -22.0F, 71.1F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(115, 239).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-6.0F, -22.0F, 71.1F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(119, 239).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-14.0F, -22.0F, 71.1F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(116, 190).addBox(-4.0F, -1.8F, -0.5849F, 8.0F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -32.6F, -55.6F, -2.8274F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(58, 191).addBox(-4.0F, -1.8F, -0.5849F, 8.0F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -32.6F, -55.6F, -2.1991F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(135, 193).addBox(-4.0F, -1.8F, -0.5849F, 8.0F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -32.6F, -55.6F, -1.5708F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(230, 193).addBox(-4.0F, -1.8F, -0.5849F, 8.0F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -32.6F, -55.6F, 1.5708F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(77, 194).addBox(-4.0F, -1.8F, -0.5849F, 8.0F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -32.6F, -55.6F, 2.1991F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(96, 194).addBox(-4.0F, -1.8F, -0.5849F, 8.0F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -32.6F, -55.6F, 2.8274F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(187, 197).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(4.0F, -32.6F, -55.6F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(195, 197).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-4.0F, -32.6F, -55.6F, 0.0F, 1.5708F, 0.0F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(54, 237).addBox(9.8F, -3.4F, 67.6F, 8.0F, 1.4F, 0.35F, SWEDU)
            .texOffs(214, 213).addBox(9.8F, -15.2F, 66.9F, 8.0F, 1.0F, 1.1F, CubeDeformation.NONE)
            .texOffs(71, 237).addBox(-17.8F, -3.4F, 67.6F, 8.0F, 1.4F, 0.35F, SWEDU)
            .texOffs(233, 213).addBox(-17.8F, -15.2F, 66.9F, 8.0F, 1.0F, 1.1F, CubeDeformation.NONE)
            .texOffs(98, 237).addBox(-16.6F, -12.95F, -37.35F, 2.4F, 0.7F, 0.7F, NSWDU)
            .texOffs(185, 148).addBox(14.25F, -41.0F, -50.3F, 0.7F, 8.0F, 0.5F, SWEDU)
            .texOffs(191, 148).addBox(15.15F, -40.0F, -50.3F, 0.7F, 7.0F, 0.5F, SWEDU)
            .texOffs(252, 148).addBox(16.05F, -39.0F, -50.3F, 0.7F, 6.0F, 0.5F, SWEDU)
            .texOffs(125, 148).addBox(15.85F, -31.0F, -47.15F, 1.1F, 8.4F, 1.1F, NSWE)
            .texOffs(130, 148).addBox(15.85F, -31.0F, -23.75F, 1.1F, 8.4F, 1.1F, NSWE)
            .texOffs(135, 148).addBox(15.85F, -31.0F, -0.35F, 1.1F, 8.4F, 1.1F, NSWE)
            .texOffs(140, 148).addBox(15.85F, -31.0F, 23.05F, 1.1F, 8.4F, 1.1F, NSWE)
            .texOffs(145, 148).addBox(15.85F, -31.0F, 46.45F, 1.1F, 8.4F, 1.1F, NSWE)
            .texOffs(150, 148).addBox(15.85F, -31.0F, 69.05F, 1.1F, 8.4F, 1.1F, NSWE)
            .texOffs(177, 237).addBox(7.3F, -22.3F, -36.5F, 1.8F, 0.35F, 1.0F, NSWED)
            .texOffs(183, 237).addBox(7.3F, -22.3F, -15.5F, 1.8F, 0.35F, 1.0F, NSWED)
            .texOffs(189, 237).addBox(7.3F, -22.3F, 5.5F, 1.8F, 0.35F, 1.0F, NSWED)
            .texOffs(195, 237).addBox(7.3F, -22.3F, 26.5F, 1.8F, 0.35F, 1.0F, NSWED)
            .texOffs(201, 237).addBox(7.3F, -22.3F, 47.5F, 1.8F, 0.35F, 1.0F, NSWED)
            .texOffs(207, 237).addBox(7.3F, -22.3F, 68.5F, 1.8F, 0.35F, 1.0F, NSWED)
            .texOffs(0, 214).addBox(7.0F, -24.4F, 70.6F, 6.0F, 1.0F, 1.1F, NSDU)
            .texOffs(15, 214).addBox(7.0F, -27.3F, 70.6F, 6.0F, 1.0F, 1.1F, NSDU)
            .texOffs(30, 214).addBox(7.0F, -30.2F, 70.6F, 6.0F, 1.0F, 1.1F, NSDU)
            .texOffs(45, 214).addBox(7.0F, -33.1F, 70.6F, 6.0F, 1.0F, 1.1F, NSDU)
            .texOffs(60, 214).addBox(7.0F, -36.0F, 70.6F, 6.0F, 1.0F, 1.1F, NSDU)
            .texOffs(75, 216).addBox(7.0F, -38.9F, 70.6F, 6.0F, 1.0F, 1.1F, NSDU)
            .texOffs(90, 216).addBox(7.0F, -41.8F, 70.6F, 6.0F, 1.0F, 1.1F, NSDU)
            .texOffs(105, 216).addBox(7.0F, -44.7F, 70.6F, 6.0F, 1.0F, 1.1F, NSDU)
            .texOffs(221, 219).addBox(16.7F, -12.4F, -20.2F, 0.5F, 1.2F, 1.6F, NSEDU)
            .texOffs(226, 219).addBox(16.7F, -12.4F, -11.4F, 0.5F, 1.2F, 1.6F, NSEDU)
            .texOffs(188, 148).addBox(-14.95F, -41.0F, -50.3F, 0.7F, 8.0F, 0.5F, SWEDU)
            .texOffs(194, 148).addBox(-15.85F, -40.0F, -50.3F, 0.7F, 7.0F, 0.5F, SWEDU)
            .texOffs(25, 151).addBox(-16.75F, -39.0F, -50.3F, 0.7F, 6.0F, 0.5F, SWEDU)
            .texOffs(155, 148).addBox(-16.95F, -31.0F, -47.15F, 1.1F, 8.4F, 1.1F, NSWE)
            .texOffs(160, 148).addBox(-16.95F, -31.0F, -23.75F, 1.1F, 8.4F, 1.1F, NSWE)
            .texOffs(165, 148).addBox(-16.95F, -31.0F, -0.35F, 1.1F, 8.4F, 1.1F, NSWE)
            .texOffs(170, 148).addBox(-16.95F, -31.0F, 23.05F, 1.1F, 8.4F, 1.1F, NSWE)
            .texOffs(175, 148).addBox(-16.95F, -31.0F, 46.45F, 1.1F, 8.4F, 1.1F, NSWE)
            .texOffs(180, 148).addBox(-16.95F, -31.0F, 69.05F, 1.1F, 8.4F, 1.1F, NSWE)
            .texOffs(213, 237).addBox(-9.1F, -22.3F, -36.5F, 1.8F, 0.35F, 1.0F, NSWED)
            .texOffs(219, 237).addBox(-9.1F, -22.3F, -15.5F, 1.8F, 0.35F, 1.0F, NSWED)
            .texOffs(225, 237).addBox(-9.1F, -22.3F, 5.5F, 1.8F, 0.35F, 1.0F, NSWED)
            .texOffs(231, 237).addBox(-9.1F, -22.3F, 26.5F, 1.8F, 0.35F, 1.0F, NSWED)
            .texOffs(237, 237).addBox(-9.1F, -22.3F, 47.5F, 1.8F, 0.35F, 1.0F, NSWED)
            .texOffs(243, 237).addBox(-9.1F, -22.3F, 68.5F, 1.8F, 0.35F, 1.0F, NSWED)
            .texOffs(120, 216).addBox(-13.0F, -24.4F, 70.6F, 6.0F, 1.0F, 1.1F, NSDU)
            .texOffs(135, 216).addBox(-13.0F, -27.3F, 70.6F, 6.0F, 1.0F, 1.1F, NSDU)
            .texOffs(150, 216).addBox(-13.0F, -30.2F, 70.6F, 6.0F, 1.0F, 1.1F, NSDU)
            .texOffs(165, 216).addBox(-13.0F, -33.1F, 70.6F, 6.0F, 1.0F, 1.1F, NSDU)
            .texOffs(180, 216).addBox(-13.0F, -36.0F, 70.6F, 6.0F, 1.0F, 1.1F, NSDU)
            .texOffs(195, 216).addBox(-13.0F, -38.9F, 70.6F, 6.0F, 1.0F, 1.1F, NSDU)
            .texOffs(210, 216).addBox(-13.0F, -41.8F, 70.6F, 6.0F, 1.0F, 1.1F, NSDU)
            .texOffs(225, 216).addBox(-13.0F, -44.7F, 70.6F, 6.0F, 1.0F, 1.1F, NSDU)
            .texOffs(231, 219).addBox(-17.5F, -12.4F, -20.2F, 0.5F, 1.2F, 1.6F, NSWDU)
            .texOffs(236, 219).addBox(-17.5F, -12.4F, -11.4F, 0.5F, 1.2F, 1.6F, NSWDU)
            .texOffs(72, 239).addBox(4.2F, -36.0F, -58.4F, 1.6F, 1.4F, 0.5F, SWEDU)
            .texOffs(77, 239).addBox(-5.8F, -36.0F, -58.4F, 1.6F, 1.4F, 0.5F, SWEDU)
            .texOffs(129, 239).addBox(3.4F, -23.6F, -72.85F, 0.8F, 0.8F, 0.6F, NWEDU)
            .texOffs(132, 239).addBox(-4.2F, -23.6F, -72.85F, 0.8F, 0.8F, 0.6F, NWEDU)
            .texOffs(249, 237).addBox(14.25F, -46.05F, -52.4F, 2.3F, 1.4F, 0.4F, CubeDeformation.NONE)
            .texOffs(0, 239).addBox(1.25F, -46.05F, -52.4F, 2.3F, 1.4F, 0.4F, CubeDeformation.NONE)
            .texOffs(6, 239).addBox(-1.15F, -46.05F, -52.4F, 2.3F, 1.4F, 0.4F, CubeDeformation.NONE)
            .texOffs(12, 239).addBox(-3.55F, -46.05F, -52.4F, 2.3F, 1.4F, 0.4F, CubeDeformation.NONE)
            .texOffs(18, 239).addBox(-16.55F, -46.05F, -52.4F, 2.3F, 1.4F, 0.4F, CubeDeformation.NONE)
            .texOffs(210, 197).addBox(15.0333F, -20.6F, 72.0F, 1.2667F, 3.0F, 0.52F, SWEDU)
            .texOffs(230, 197).addBox(-16.3F, -20.6F, 72.0F, 1.2667F, 3.0F, 0.52F, SWEDU), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(83, 233).addBox(-5.5F, -0.5F, -0.5F, 11.0F, 1.0F, 1.0F, NSDU), PartPose.offsetAndRotation(10.8F, -10.6F, -31.5F, 0.8685F, 0.9582F, 0.9653F));
        trim_detail.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(207, 231).addBox(-7.0491F, -0.45F, -0.45F, 14.0982F, 0.9F, 0.9F, NSWDU), PartPose.offsetAndRotation(6.0F, -12.3F, -37.0F, 0.0F, 0.0F, 0.5526F));
        trim_detail.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(223, 233).addBox(-4.2059F, -0.45F, -0.45F, 8.4119F, 0.9F, 0.9F, NSWDU), PartPose.offsetAndRotation(9.7F, -11.0F, 67.2F, -0.9521F, -0.8646F, 1.0744F));
        trim_detail.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(107, 233).addBox(-5.5F, -0.5F, -0.5F, 11.0F, 1.0F, 1.0F, NSDU), PartPose.offsetAndRotation(-10.8F, -10.6F, -31.5F, 2.2731F, 0.9582F, 2.1763F));
        trim_detail.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(0, 233).addBox(-7.0491F, -0.45F, -0.45F, 14.0982F, 0.9F, 0.9F, NSWDU), PartPose.offsetAndRotation(-6.0F, -12.3F, -37.0F, -3.1416F, 0.0F, 2.589F));
        trim_detail.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(0, 235).addBox(-4.2059F, -0.45F, -0.45F, 8.4119F, 0.9F, 0.9F, NSWDU), PartPose.offsetAndRotation(-9.7F, -11.0F, 67.2F, -2.1895F, -0.8646F, 2.0672F));
        trim_detail.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(105, 237).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, -1.2566F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(111, 237).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, -0.6283F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(117, 237).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, 0.0F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(123, 237).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, 0.6283F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(129, 237).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, 1.2566F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(135, 237).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, 1.885F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(141, 237).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, 2.5133F, 0.0F, 1.5708F));
    }

    private static void trim2(PartDefinition root) {
        PartDefinition trim_detail = root.getChild("trim").getChild("detail");
        trim_detail.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(147, 237).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, 3.1416F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(153, 237).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, -2.5133F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(159, 237).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, -1.885F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(241, 219).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, -1.5708F, 0.3142F, 0.0F));
        trim_detail.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(245, 219).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, -1.5708F, 0.9425F, 0.0F));
        trim_detail.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(249, 219).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, -1.5708F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(0, 220).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, 1.5708F, 0.9425F, 3.1416F));
        trim_detail.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(4, 220).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, 1.5708F, 0.3142F, 3.1416F));
        trim_detail.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(8, 220).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, 1.5708F, -0.3142F, -3.1416F));
        trim_detail.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(12, 220).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, 1.5708F, -0.9425F, -3.1416F));
        trim_detail.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(16, 220).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, -1.5708F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(20, 220).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, -1.5708F, -0.9425F, 0.0F));
        trim_detail.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(24, 220).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, -1.5708F, -0.3142F, 0.0F));
        trim_detail.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(88, 237).addBox(-2.0F, -0.35F, -0.35F, 4.0F, 0.7F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(-16.6F, -10.6F, -37.0F, -1.5708F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(166, 219).addBox(-0.2887F, -0.5F, -0.8F, 0.5774F, 0.5F, 1.6F, D), PartPose.offsetAndRotation(-17.0F, -8.6F, -37.0F, -1.5708F, -1.0472F, 1.5708F));
        trim_detail.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(171, 219).addBox(-0.2887F, -0.5F, -0.8F, 0.5774F, 0.5F, 1.6F, D), PartPose.offsetAndRotation(-17.0F, -8.6F, -37.0F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(176, 219).addBox(-0.2887F, -0.5F, -0.8F, 0.5774F, 0.5F, 1.6F, D), PartPose.offsetAndRotation(-17.0F, -8.6F, -37.0F, -1.5708F, 1.0472F, 1.5708F));
        trim_detail.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(181, 219).addBox(-0.2887F, -0.5F, -0.8F, 0.5774F, 0.5F, 1.6F, D), PartPose.offsetAndRotation(-17.0F, -8.6F, -37.0F, 1.5708F, 1.0472F, -1.5708F));
        trim_detail.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(186, 219).addBox(-0.2887F, -0.5F, -0.8F, 0.5774F, 0.5F, 1.6F, D), PartPose.offsetAndRotation(-17.0F, -8.6F, -37.0F, 1.5708F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(191, 219).addBox(-0.2887F, -0.5F, -0.8F, 0.5774F, 0.5F, 1.6F, D), PartPose.offsetAndRotation(-17.0F, -8.6F, -37.0F, 1.5708F, -1.0472F, -1.5708F));
        trim_detail.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(0, 205).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 44.0F, -2.7489F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(42, 205).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 44.0F, -1.9635F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(84, 207).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 44.0F, -1.1781F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(126, 207).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 44.0F, -0.3927F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(168, 207).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 44.0F, 0.3927F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(210, 207).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 44.0F, 1.1781F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(0, 208).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 44.0F, 1.9635F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(42, 208).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 44.0F, 2.7489F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(84, 210).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 58.0F, -2.7489F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(126, 210).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 58.0F, -1.9635F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(168, 210).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 58.0F, -1.1781F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(210, 210).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 58.0F, -0.3927F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(0, 211).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 58.0F, 0.3927F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(42, 211).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 58.0F, 1.1781F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(84, 213).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 58.0F, 1.9635F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(126, 213).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 58.0F, 2.7489F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(62, 217).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 40.6F, 0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(62, 217).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 40.6F, 1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(62, 217).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 40.6F, 1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(62, 217).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 40.6F, 2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(62, 217).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 40.6F, -2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(62, 217).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 40.6F, -1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(62, 217).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 40.6F, -1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(62, 217).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 40.6F, -0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(62, 217).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 40.6F, 0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(62, 217).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 40.6F, 1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(62, 217).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 40.6F, 1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(62, 217).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 40.6F, 2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(62, 217).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 40.6F, -2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(62, 217).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 40.6F, -1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(62, 217).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 40.6F, -1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(62, 217).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 40.6F, -0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(62, 217).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 54.6F, 0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(62, 217).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 54.6F, 1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(62, 217).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 54.6F, 1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(62, 217).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 54.6F, 2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(62, 217).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 54.6F, -2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(62, 217).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 54.6F, -1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(62, 217).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 54.6F, -1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(62, 217).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 54.6F, -0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(62, 217).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 54.6F, 0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(62, 217).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 54.6F, 1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(62, 217).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 54.6F, 1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(62, 217).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 54.6F, 2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(62, 217).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 54.6F, -2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(62, 217).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 54.6F, -1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(62, 217).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 54.6F, -1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(62, 217).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 54.6F, -0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(0, 199).addBox(-47.2F, -32.0F, -17.1F, 29.45F, 1.4F, 1.4F, NSWDU)
            .texOffs(62, 199).addBox(-17.75F, -32.0F, -17.1F, 29.25F, 1.4F, 1.4F, NSDU)
            .texOffs(124, 201).addBox(11.5F, -32.0F, -17.1F, 29.25F, 1.4F, 1.4F, NSDU)
            .texOffs(186, 201).addBox(40.75F, -32.0F, -17.1F, 29.45F, 1.4F, 1.4F, NSEDU)
            .texOffs(0, 202).addBox(-47.2F, -32.0F, 15.7F, 29.45F, 1.4F, 1.4F, NSWDU)
            .texOffs(62, 202).addBox(-17.75F, -32.0F, 15.7F, 29.25F, 1.4F, 1.4F, NSDU)
            .texOffs(124, 204).addBox(11.5F, -32.0F, 15.7F, 29.25F, 1.4F, 1.4F, NSDU)
            .texOffs(186, 204).addBox(40.75F, -32.0F, 15.7F, 29.45F, 1.4F, 1.4F, NSEDU)
            .texOffs(130, 227).addBox(-46.0F, -15.9F, 16.95F, 23.25F, 0.9F, 0.19F, SWDU)
            .texOffs(177, 227).addBox(-22.75F, -15.9F, 16.95F, 23.25F, 0.9F, 0.19F, SDU)
            .texOffs(0, 229).addBox(0.5F, -15.9F, 16.95F, 23.0F, 0.9F, 0.19F, SDU)
            .texOffs(47, 229).addBox(23.5F, -15.9F, 16.95F, 23.25F, 0.9F, 0.19F, SDU)
            .texOffs(94, 229).addBox(46.75F, -15.9F, 16.95F, 23.25F, 0.9F, 0.19F, SEDU)
            .texOffs(141, 229).addBox(-46.0F, -15.9F, -17.14F, 23.25F, 0.9F, 0.19F, NWDU)
            .texOffs(188, 229).addBox(-22.75F, -15.9F, -17.14F, 23.25F, 0.9F, 0.19F, NDU)
            .texOffs(0, 231).addBox(0.5F, -15.9F, -17.14F, 23.0F, 0.9F, 0.19F, NDU)
            .texOffs(47, 231).addBox(23.5F, -15.9F, -17.14F, 23.25F, 0.9F, 0.19F, NDU)
            .texOffs(94, 231).addBox(46.75F, -15.9F, -17.14F, 23.25F, 0.9F, 0.19F, NEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(0, 223).addBox(-58.5F, -0.4F, -0.4F, 117.0F, 0.8F, 0.8F, NSDU), PartPose.offsetAndRotation(16.4F, -26.6F, 11.5F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(31, 233).addBox(-5.8034F, -0.5F, -0.5F, 11.6069F, 1.0F, 1.0F, NSWDU), PartPose.offsetAndRotation(10.0F, -28.2F, 69.8F, -1.5708F, -0.0345F, 1.5708F));
        trim_detail.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(19, 235).addBox(-4.0F, -0.8F, -0.3314F, 8.0F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(10.0F, -22.0F, 71.1F, -2.7489F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(37, 235).addBox(-4.0F, -0.8F, -0.3314F, 8.0F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(10.0F, -22.0F, 71.1F, -1.9635F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(55, 235).addBox(-4.0F, -0.8F, -0.3314F, 8.0F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(10.0F, -22.0F, 71.1F, -1.1781F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(109, 235).addBox(-4.0F, -0.8F, -0.3314F, 8.0F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(10.0F, -22.0F, 71.1F, 1.1781F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(127, 235).addBox(-4.0F, -0.8F, -0.3314F, 8.0F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(10.0F, -22.0F, 71.1F, 1.9635F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(145, 235).addBox(-4.0F, -0.8F, -0.3314F, 8.0F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(10.0F, -22.0F, 71.1F, 2.7489F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(0, 225).addBox(-58.5F, -0.4F, -0.4F, 117.0F, 0.8F, 0.8F, NSDU), PartPose.offsetAndRotation(-16.4F, -26.6F, 11.5F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(57, 233).addBox(-5.8034F, -0.5F, -0.5F, 11.6069F, 1.0F, 1.0F, NSWDU), PartPose.offsetAndRotation(-10.0F, -28.2F, 69.8F, -1.5708F, -0.0345F, 1.5708F));
        trim_detail.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(163, 235).addBox(-4.0F, -0.8F, -0.3314F, 8.0F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(-10.0F, -22.0F, 71.1F, -2.7489F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(181, 235).addBox(-4.0F, -0.8F, -0.3314F, 8.0F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(-10.0F, -22.0F, 71.1F, -1.9635F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(199, 235).addBox(-4.0F, -0.8F, -0.3314F, 8.0F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(-10.0F, -22.0F, 71.1F, -1.1781F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(0, 237).addBox(-4.0F, -0.8F, -0.3314F, 8.0F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(-10.0F, -22.0F, 71.1F, 1.1781F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(18, 237).addBox(-4.0F, -0.8F, -0.3314F, 8.0F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(-10.0F, -22.0F, 71.1F, 1.9635F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(36, 237).addBox(-4.0F, -0.8F, -0.3314F, 8.0F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(-10.0F, -22.0F, 71.1F, 2.7489F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(252, 0).addBox(10.7F, 17.75F, -21.98F, 0.6F, 29.25F, 0.08F, NWEU)
            .texOffs(254, 0).addBox(10.7F, -11.5F, -21.98F, 0.6F, 29.25F, 0.08F, NWE)
            .texOffs(252, 30).addBox(10.7F, -40.75F, -21.98F, 0.6F, 29.25F, 0.08F, NWE)
            .texOffs(254, 30).addBox(10.7F, -70.0F, -21.98F, 0.6F, 29.25F, 0.08F, NWE)
            .texOffs(218, 34).addBox(-11.3F, 17.75F, -21.98F, 0.6F, 29.25F, 0.08F, NWEU)
            .texOffs(220, 34).addBox(-11.3F, -11.5F, -21.98F, 0.6F, 29.25F, 0.08F, NWE)
            .texOffs(222, 34).addBox(-11.3F, -40.75F, -21.98F, 0.6F, 29.25F, 0.08F, NWE)
            .texOffs(224, 34).addBox(-11.3F, -70.0F, -21.98F, 0.6F, 29.25F, 0.08F, NWE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
    }

    private static void wheelL1(PartDefinition root) {
        PartDefinition wheel_l1 = root.addOrReplaceChild("wheel_l1", CubeListBuilder.create()
            .texOffs(135, 239).addBox(1.75F, -1.9862F, 0.2638F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(135, 239).addBox(1.75F, -1.3375F, 1.1566F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(135, 239).addBox(1.75F, -0.288F, 1.4976F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(135, 239).addBox(1.75F, 0.7615F, 1.1566F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(135, 239).addBox(1.75F, 1.4102F, 0.2638F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(135, 239).addBox(1.75F, 1.4102F, -0.8398F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(135, 239).addBox(1.75F, 0.7615F, -1.7326F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(135, 239).addBox(1.75F, -0.288F, -2.0736F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(135, 239).addBox(1.75F, -1.3375F, -1.7326F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(135, 239).addBox(1.75F, -1.9862F, -0.8398F, 0.356F, 0.576F, 0.576F, NSEDU), PartPose.offset(13.9F, 16.0F, 44.0F));
        wheel_l1.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_l1.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_l1.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_l1.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_l1.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_l1.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_l1.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_l1.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_l1.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_l1.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_l1.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_l1.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_l1.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_l1.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_l1.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_l1.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_l1.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_l1.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_l1.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_l1.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_l1.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_l1.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_l1.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_l1.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_l1.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_l1.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_l1.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_l1.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_l1.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_l1.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_l1.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_l1.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_l1.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_l1.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_l1.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_l1.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_l1.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_l1.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_l1.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_l1.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_l1.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(140, 81).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-0.27F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l1.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(140, 81).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(0.27F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l1.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(140, 81).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(4.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l1.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(172, 81).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-4.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l1.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_l1.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_l1.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_l1.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_l1.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_l1.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_l1.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_l1.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_l1.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_l1.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_l1.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_l1.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_l1.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_l1.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_l1.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_l1.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_l1.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(230, 138).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l1.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(90, 141).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(0.7F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l1.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(196, 219).addBox(43.008F, -8.992F, -15.98F, 1.984F, 1.984F, 0.48F, NWEDU), PartPose.offsetAndRotation(-13.9F, 8.0F, -44.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l1.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(28, 220).addBox(-0.38F, -0.6944F, -0.6944F, 0.4F, 1.3888F, 1.3888F, NSEDU), PartPose.offsetAndRotation(2.08F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelR1(PartDefinition root) {
        PartDefinition wheel_r1 = root.addOrReplaceChild("wheel_r1", CubeListBuilder.create(), PartPose.offset(-13.9F, 16.0F, 44.0F));
        wheel_r1.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_r1.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_r1.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_r1.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_r1.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_r1.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_r1.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_r1.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_r1.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_r1.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_r1.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_r1.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_r1.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_r1.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_r1.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_r1.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_r1.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_r1.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_r1.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_r1.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_r1.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_r1.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_r1.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_r1.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_r1.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_r1.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_r1.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_r1.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_r1.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_r1.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_r1.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_r1.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_r1.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_r1.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_r1.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_r1.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_r1.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_r1.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_r1.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_r1.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_r1.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(140, 81).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(0.27F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r1.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(140, 81).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-0.27F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r1.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(140, 81).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-4.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r1.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(172, 81).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(4.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r1.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_r1.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_r1.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_r1.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_r1.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_r1.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_r1.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_r1.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_r1.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_r1.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_r1.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_r1.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_r1.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_r1.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_r1.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_r1.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_r1.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(230, 138).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r1.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(90, 141).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-0.7F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r1.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(196, 219).addBox(-0.992F, -0.992F, -2.08F, 1.984F, 1.984F, 0.48F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r1.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(28, 220).addBox(-0.38F, -0.6944F, -0.6944F, 0.4F, 1.3888F, 1.3888F, NSEDU), PartPose.offsetAndRotation(-2.08F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
        wheel_r1.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(135, 239).addBox(1.75F, -1.9862F, 0.2638F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(135, 239).addBox(1.75F, -1.3375F, 1.1566F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(135, 239).addBox(1.75F, -0.288F, 1.4976F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(135, 239).addBox(1.75F, 0.7615F, 1.1566F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(135, 239).addBox(1.75F, 1.4102F, 0.2638F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(135, 239).addBox(1.75F, 1.4102F, -0.8398F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(135, 239).addBox(1.75F, 0.7615F, -1.7326F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(135, 239).addBox(1.75F, -0.288F, -2.0736F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(135, 239).addBox(1.75F, -1.3375F, -1.7326F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(135, 239).addBox(1.75F, -1.9862F, -0.8398F, 0.356F, 0.576F, 0.576F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
    }

    private static void wheelL2(PartDefinition root) {
        PartDefinition wheel_l2 = root.addOrReplaceChild("wheel_l2", CubeListBuilder.create()
            .texOffs(135, 239).addBox(1.75F, -1.9862F, 0.2638F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(135, 239).addBox(1.75F, -1.3375F, 1.1566F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(135, 239).addBox(1.75F, -0.288F, 1.4976F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(135, 239).addBox(1.75F, 0.7615F, 1.1566F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(135, 239).addBox(1.75F, 1.4102F, 0.2638F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(135, 239).addBox(1.75F, 1.4102F, -0.8398F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(135, 239).addBox(1.75F, 0.7615F, -1.7326F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(135, 239).addBox(1.75F, -0.288F, -2.0736F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(135, 239).addBox(1.75F, -1.3375F, -1.7326F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(135, 239).addBox(1.75F, -1.9862F, -0.8398F, 0.356F, 0.576F, 0.576F, NSEDU), PartPose.offset(13.9F, 16.0F, 58.0F));
        wheel_l2.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_l2.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_l2.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_l2.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_l2.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_l2.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_l2.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_l2.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_l2.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_l2.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_l2.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_l2.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_l2.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_l2.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_l2.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_l2.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_l2.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_l2.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_l2.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_l2.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_l2.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_l2.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_l2.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_l2.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_l2.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_l2.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_l2.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_l2.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_l2.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_l2.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_l2.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_l2.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_l2.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_l2.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_l2.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_l2.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_l2.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_l2.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_l2.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_l2.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_l2.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(140, 81).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-0.27F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l2.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(140, 81).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(0.27F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l2.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(140, 81).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(4.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l2.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(172, 81).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-4.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l2.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_l2.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_l2.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_l2.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_l2.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_l2.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_l2.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_l2.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_l2.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_l2.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_l2.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_l2.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_l2.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_l2.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_l2.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_l2.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_l2.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(230, 138).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l2.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(90, 141).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(0.7F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l2.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(196, 219).addBox(57.008F, -8.992F, -15.98F, 1.984F, 1.984F, 0.48F, NWEDU), PartPose.offsetAndRotation(-13.9F, 8.0F, -58.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l2.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(28, 220).addBox(-0.38F, -0.6944F, -0.6944F, 0.4F, 1.3888F, 1.3888F, NSEDU), PartPose.offsetAndRotation(2.08F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelR2(PartDefinition root) {
        PartDefinition wheel_r2 = root.addOrReplaceChild("wheel_r2", CubeListBuilder.create(), PartPose.offset(-13.9F, 16.0F, 58.0F));
        wheel_r2.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_r2.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_r2.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_r2.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_r2.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_r2.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_r2.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_r2.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_r2.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_r2.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_r2.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_r2.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_r2.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_r2.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_r2.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_r2.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_r2.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_r2.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_r2.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_r2.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_r2.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_r2.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_r2.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_r2.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_r2.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_r2.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_r2.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_r2.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_r2.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_r2.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_r2.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_r2.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_r2.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_r2.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_r2.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_r2.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_r2.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_r2.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_r2.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_r2.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(243, 176).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_r2.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(140, 81).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(0.27F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r2.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(140, 81).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-0.27F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r2.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(140, 81).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-4.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r2.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(172, 81).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(4.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r2.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_r2.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_r2.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_r2.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_r2.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_r2.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_r2.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_r2.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_r2.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_r2.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_r2.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_r2.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_r2.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_r2.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_r2.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_r2.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(72, 195).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_r2.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(230, 138).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r2.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(90, 141).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-0.7F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r2.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(196, 219).addBox(-0.992F, -0.992F, -2.08F, 1.984F, 1.984F, 0.48F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r2.addOrReplaceChild("r394", CubeListBuilder.create()
            .texOffs(28, 220).addBox(-0.38F, -0.6944F, -0.6944F, 0.4F, 1.3888F, 1.3888F, NSEDU), PartPose.offsetAndRotation(-2.08F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
        wheel_r2.addOrReplaceChild("r395", CubeListBuilder.create()
            .texOffs(135, 239).addBox(1.75F, -1.9862F, 0.2638F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(135, 239).addBox(1.75F, -1.3375F, 1.1566F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(135, 239).addBox(1.75F, -0.288F, 1.4976F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(135, 239).addBox(1.75F, 0.7615F, 1.1566F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(135, 239).addBox(1.75F, 1.4102F, 0.2638F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(135, 239).addBox(1.75F, 1.4102F, -0.8398F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(135, 239).addBox(1.75F, 0.7615F, -1.7326F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(135, 239).addBox(1.75F, -0.288F, -2.0736F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(135, 239).addBox(1.75F, -1.3375F, -1.7326F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(135, 239).addBox(1.75F, -1.9862F, -0.8398F, 0.356F, 0.576F, 0.576F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
    }

    private static void body(PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(194, 161).addBox(-15.4F, -24.0F, -72.0F, 30.8F, 4.6F, 0.0F, N)
            .texOffs(0, 163).addBox(-15.4F, -28.8F, -72.0F, 30.8F, 4.8F, 0.0F, N)
            .texOffs(0, 68).addBox(0.0F, -44.0F, -52.0F, 17.0F, 14.0F, 1.6F, NSEU)
            .texOffs(38, 68).addBox(-17.0F, -44.0F, -52.0F, 17.0F, 14.0F, 1.6F, NSWU), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r396", CubeListBuilder.create()
            .texOffs(240, 216).addBox(-2.3F, -1.1314F, 0.0F, 4.6F, 2.2627F, 0.0F, N), PartPose.offsetAndRotation(-16.2F, -21.7F, -71.2F, 0.7854F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r397", CubeListBuilder.create()
            .texOffs(0, 217).addBox(-2.3F, -1.1314F, 0.0F, 4.6F, 2.2627F, 0.0F, N), PartPose.offsetAndRotation(16.2F, -21.7F, -71.2F, -0.7854F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r398", CubeListBuilder.create()
            .texOffs(10, 217).addBox(-2.4F, -1.1314F, 0.0F, 4.8F, 2.2627F, 0.0F, N), PartPose.offsetAndRotation(-16.2F, -26.4F, -71.2F, 0.7854F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r399", CubeListBuilder.create()
            .texOffs(20, 217).addBox(-2.4F, -1.1314F, 0.0F, 4.8F, 2.2627F, 0.0F, N), PartPose.offsetAndRotation(16.2F, -26.4F, -71.2F, -0.7854F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r400", CubeListBuilder.create()
            .texOffs(141, 231).addBox(-8.6006F, -0.8F, 0.0F, 16.4012F, 1.6001F, 0.0F, N), PartPose.offsetAndRotation(-7.8F, -30.1F, -71.2F, -1.5644F, 0.0F, -0.0128F));
        body.addOrReplaceChild("r401", CubeListBuilder.create()
            .texOffs(174, 231).addBox(-7.8006F, -0.8F, 0.0F, 16.4012F, 1.6001F, 0.0F, N), PartPose.offsetAndRotation(7.8F, -30.1F, -71.2F, -1.5644F, 0.0F, 0.0128F));
        body.addOrReplaceChild("r402", CubeListBuilder.create()
            .texOffs(59, 173).addBox(-5.6F, -2.3F, 0.0F, 11.2F, 4.6F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -21.7F, -64.8F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r403", CubeListBuilder.create()
            .texOffs(82, 173).addBox(-5.6F, -2.3F, 0.0F, 11.2F, 4.6F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -21.7F, -64.8F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r404", CubeListBuilder.create()
            .texOffs(105, 173).addBox(-5.6F, -2.4F, 0.0F, 11.2F, 4.8F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -26.4F, -64.8F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r405", CubeListBuilder.create()
            .texOffs(128, 173).addBox(-5.6F, -2.4F, 0.0F, 11.2F, 4.8F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -26.4F, -64.8F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r406", CubeListBuilder.create()
            .texOffs(68, 99).addBox(-8.2006F, -5.6F, 0.0F, 16.4012F, 11.2F, 0.0F, N), PartPose.offsetAndRotation(-8.2F, -30.1F, -64.8F, -1.5708F, 0.0F, -0.0122F));
        body.addOrReplaceChild("r407", CubeListBuilder.create()
            .texOffs(101, 99).addBox(-8.2006F, -5.6F, 0.0F, 16.4012F, 11.2F, 0.0F, N), PartPose.offsetAndRotation(8.2F, -30.1F, -64.8F, -1.5708F, 0.0F, 0.0122F));
        body.addOrReplaceChild("r408", CubeListBuilder.create()
            .texOffs(151, 173).addBox(-5.6F, -2.3F, 0.0F, 11.2F, 4.6F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -21.7F, -53.6F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r409", CubeListBuilder.create()
            .texOffs(174, 176).addBox(-5.6F, -2.3F, 0.0F, 11.2F, 4.6F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -21.7F, -53.6F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r410", CubeListBuilder.create()
            .texOffs(197, 176).addBox(-5.6F, -2.4F, 0.0F, 11.2F, 4.8F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -26.4F, -53.6F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r411", CubeListBuilder.create()
            .texOffs(220, 176).addBox(-5.6F, -2.4F, 0.0F, 11.2F, 4.8F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -26.4F, -53.6F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r412", CubeListBuilder.create()
            .texOffs(189, 105).addBox(-8.2006F, -5.6F, 0.0F, 16.4012F, 11.2F, 0.0F, N), PartPose.offsetAndRotation(-8.2F, -30.1F, -53.6F, -1.5708F, 0.0F, -0.0122F));
        body.addOrReplaceChild("r413", CubeListBuilder.create()
            .texOffs(222, 106).addBox(-8.2006F, -5.6F, 0.0F, 16.4012F, 11.2F, 0.0F, N), PartPose.offsetAndRotation(8.2F, -30.1F, -53.6F, -1.5708F, 0.0F, 0.0122F));
        body.addOrReplaceChild("r414", CubeListBuilder.create()
            .texOffs(58, 158).addBox(-17.0F, -2.3F, 0.0F, 34.0F, 4.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -21.7F, -48.0F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r415", CubeListBuilder.create()
            .texOffs(126, 158).addBox(-17.0F, -2.4F, 0.0F, 34.0F, 4.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -26.4F, -48.0F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r416", CubeListBuilder.create()
            .texOffs(96, 151).addBox(-6.7874F, -1.8744F, 0.0F, 12.093F, 5.6231F, 0.0F, N), PartPose.offsetAndRotation(16.6F, -33.3333F, -48.1333F, -1.5708F, -0.5972F, 1.5708F));
        body.addOrReplaceChild("r417", CubeListBuilder.create()
            .texOffs(68, 111).addBox(-48.0F, -22.0F, -17.0F, 29.75F, 8.0F, 1.6F, NSWDU)
            .texOffs(163, 118).addBox(-18.25F, -22.0F, -17.0F, 29.75F, 8.0F, 1.6F, NSDU)
            .texOffs(0, 121).addBox(11.5F, -22.0F, -17.0F, 29.75F, 8.0F, 1.6F, NSDU)
            .texOffs(63, 121).addBox(41.25F, -22.0F, -17.0F, 29.75F, 8.0F, 1.6F, NSEDU)
            .texOffs(126, 128).addBox(-48.0F, -22.0F, 15.4F, 29.75F, 8.0F, 1.6F, NSWDU)
            .texOffs(189, 128).addBox(-18.25F, -22.0F, 15.4F, 29.75F, 8.0F, 1.6F, NSDU)
            .texOffs(0, 131).addBox(11.5F, -22.0F, 15.4F, 29.75F, 8.0F, 1.6F, NSDU)
            .texOffs(63, 131).addBox(41.25F, -22.0F, 15.4F, 29.75F, 8.0F, 1.6F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r418", CubeListBuilder.create()
            .texOffs(197, 155).addBox(-5.3056F, -1.8744F, 0.0F, 12.093F, 5.6231F, 0.0F, N), PartPose.offsetAndRotation(-16.6F, -33.3333F, -48.1333F, -1.5708F, 0.5972F, -1.5708F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(0, 241).addBox(-15.4F, -19.4F, -72.0F, 30.8F, 0.8F, 0.0F, N)
            .texOffs(68, 227).addBox(-15.4F, -30.0F, -72.0F, 30.8F, 1.2F, 0.0F, N)
            .texOffs(62, 241).addBox(-14.8F, -30.2F, -72.0F, 29.6F, 0.2F, 0.0F, N), PartPose.ZERO);
        body_detail.addOrReplaceChild("r419", CubeListBuilder.create()
            .texOffs(249, 240).addBox(-1.3435F, -0.4528F, 0.0F, 2.687F, 0.9055F, 0.0F, N), PartPose.offsetAndRotation(-15.9F, -19.0F, -71.2F, 0.4876F, 0.7854F, 0.0F));
        body_detail.addOrReplaceChild("r420", CubeListBuilder.create()
            .texOffs(122, 241).addBox(-1.3435F, -0.4528F, 0.0F, 2.687F, 0.9055F, 0.0F, N), PartPose.offsetAndRotation(15.9F, -19.0F, -71.2F, 0.4876F, -0.7854F, 0.0F));
        body_detail.addOrReplaceChild("r421", CubeListBuilder.create()
            .texOffs(165, 237).addBox(-1.3435F, -0.6364F, 0.0F, 2.687F, 1.2728F, 0.0F, N), PartPose.offsetAndRotation(-15.9F, -29.4F, -71.2F, -0.3398F, 0.7854F, 0.0F));
        body_detail.addOrReplaceChild("r422", CubeListBuilder.create()
            .texOffs(171, 237).addBox(-1.3435F, -0.6364F, 0.0F, 2.687F, 1.2728F, 0.0F, N), PartPose.offsetAndRotation(15.9F, -29.4F, -71.2F, -0.3398F, -0.7854F, 0.0F));
        body_detail.addOrReplaceChild("r423", CubeListBuilder.create()
            .texOffs(205, 239).addBox(-5.6F, -0.5F, 0.0F, 11.2F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(-16.7F, -19.0F, -64.8F, 0.6435F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r424", CubeListBuilder.create()
            .texOffs(228, 239).addBox(-5.6F, -0.5F, 0.0F, 11.2F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(16.7F, -19.0F, -64.8F, 0.6435F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r425", CubeListBuilder.create()
            .texOffs(131, 233).addBox(-5.6F, -0.6708F, 0.0F, 11.2F, 1.3416F, 0.0F, N), PartPose.offsetAndRotation(-16.7F, -29.4F, -64.8F, -0.4636F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r426", CubeListBuilder.create()
            .texOffs(154, 233).addBox(-5.6F, -0.6708F, 0.0F, 11.2F, 1.3416F, 0.0F, N), PartPose.offsetAndRotation(16.7F, -29.4F, -64.8F, -0.4636F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r427", CubeListBuilder.create()
            .texOffs(203, 240).addBox(-5.6F, -0.5F, 0.0F, 11.2F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(-16.7F, -19.0F, -53.6F, 0.6435F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r428", CubeListBuilder.create()
            .texOffs(226, 240).addBox(-5.6F, -0.5F, 0.0F, 11.2F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(16.7F, -19.0F, -53.6F, 0.6435F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r429", CubeListBuilder.create()
            .texOffs(177, 233).addBox(-5.6F, -0.6708F, 0.0F, 11.2F, 1.3416F, 0.0F, N), PartPose.offsetAndRotation(-16.7F, -29.4F, -53.6F, -0.4636F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r430", CubeListBuilder.create()
            .texOffs(200, 233).addBox(-5.6F, -0.6708F, 0.0F, 11.2F, 1.3416F, 0.0F, N), PartPose.offsetAndRotation(16.7F, -29.4F, -53.6F, -0.4636F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r431", CubeListBuilder.create()
            .texOffs(0, 227).addBox(-17.0F, -0.6F, 0.0F, 34.0F, 1.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -29.4F, -48.0F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r432", CubeListBuilder.create()
            .texOffs(137, 240).addBox(-16.4F, -0.1333F, 0.0F, 32.8F, 0.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -30.0667F, -48.0F, 3.1416F, 0.0F, 3.1416F));
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition lights_detail = lights.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(82, 239).addBox(14.45F, -45.85F, -52.65F, 1.9F, 1.0F, 0.45F, NWEDU)
            .texOffs(87, 239).addBox(1.45F, -45.85F, -52.65F, 1.9F, 1.0F, 0.45F, NWEDU)
            .texOffs(92, 239).addBox(-0.95F, -45.85F, -52.65F, 1.9F, 1.0F, 0.45F, NWEDU)
            .texOffs(97, 239).addBox(-3.35F, -45.85F, -52.65F, 1.9F, 1.0F, 0.45F, NWEDU)
            .texOffs(102, 239).addBox(-16.35F, -45.85F, -52.65F, 1.9F, 1.0F, 0.45F, NWEDU)
            .texOffs(214, 197).addBox(13.5667F, -20.6F, 72.0F, 1.2667F, 3.0F, 0.52F, SWEDU)
            .texOffs(218, 197).addBox(12.1F, -20.6F, 72.0F, 1.2667F, 3.0F, 0.52F, SWEDU)
            .texOffs(222, 197).addBox(-13.3667F, -20.6F, 72.0F, 1.2667F, 3.0F, 0.52F, SWEDU)
            .texOffs(226, 197).addBox(-14.8333F, -20.6F, 72.0F, 1.2667F, 3.0F, 0.52F, SWEDU), PartPose.ZERO);
        lights_detail.addOrReplaceChild("r433", CubeListBuilder.create()
            .texOffs(24, 239).addBox(-61.2F, -24.6F, -17.4F, 2.4F, 1.4F, 0.6F, NWDU)
            .texOffs(30, 239).addBox(-61.2F, -24.6F, 16.8F, 2.4F, 1.4F, 0.6F, SWE)
            .texOffs(36, 239).addBox(-21.2F, -18.0F, -17.3F, 2.4F, 1.4F, 0.6F, NWDU)
            .texOffs(42, 239).addBox(18.8F, -18.0F, -17.3F, 2.4F, 1.4F, 0.6F, NWDU)
            .texOffs(48, 239).addBox(60.8F, -18.0F, -17.3F, 2.4F, 1.4F, 0.6F, NWDU)
            .texOffs(54, 239).addBox(-21.2F, -18.0F, 16.7F, 2.4F, 1.4F, 0.6F, SE)
            .texOffs(60, 239).addBox(18.8F, -18.0F, 16.7F, 2.4F, 1.4F, 0.6F, SE)
            .texOffs(66, 239).addBox(60.8F, -18.0F, 16.7F, 2.4F, 1.4F, 0.6F, SE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
    }

    private static void signalL(PartDefinition root) {
        PartDefinition signal_l = root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(118, 178).addBox(14.9033F, -20.73F, 71.87F, 1.5267F, 3.26F, 0.78F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        signal_l.addOrReplaceChild("r434", CubeListBuilder.create()
            .texOffs(30, 217).addBox(-21.33F, -18.13F, -17.43F, 2.66F, 1.66F, 0.86F, CubeDeformation.NONE)
            .texOffs(38, 217).addBox(18.67F, -18.13F, -17.43F, 2.66F, 1.66F, 0.86F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
    }

    private static void signalR(PartDefinition root) {
        PartDefinition signal_r = root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(123, 178).addBox(-16.43F, -20.73F, 71.87F, 1.5267F, 3.26F, 0.78F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        signal_r.addOrReplaceChild("r435", CubeListBuilder.create()
            .texOffs(46, 217).addBox(-21.33F, -18.13F, 16.57F, 2.66F, 1.66F, 0.86F, CubeDeformation.NONE)
            .texOffs(54, 217).addBox(18.67F, -18.13F, 16.57F, 2.66F, 1.66F, 0.86F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
    }
}
