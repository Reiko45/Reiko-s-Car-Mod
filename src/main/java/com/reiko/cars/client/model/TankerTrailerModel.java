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
 * Tanker Trailer: the same model as {@code blockbench/tanker_trailer.bbmodel}. Both are written, with the texture
 * {@code textures/entity/trailer/tanker_trailer.png}, by {@code tools/models/build.py tanker_trailer}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link TrailerModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class TankerTrailerModel {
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
    private static final Set<Direction> NU = EnumSet.of(Direction.NORTH, Direction.UP);
    private static final Set<Direction> NWDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWEDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SDU = EnumSet.of(Direction.SOUTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SE = EnumSet.of(Direction.SOUTH, Direction.EAST);
    private static final Set<Direction> SEDU = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SU = EnumSet.of(Direction.SOUTH, Direction.UP);
    private static final Set<Direction> SWDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWEDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);

    private TankerTrailerModel() {
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        trim(root);
        trim2(root);
        trim3(root);
        trim4(root);
        wheelL1(root);
        wheelR1(root);
        wheelL2(root);
        wheelR2(root);
        body(root);
        body2(root);
        lights(root);
        signalL(root);
        signalR(root);
        return LayerDefinition.create(mesh, 512, 256);
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(334, 0).addBox(11.7F, -19.0F, -38.3F, 2.6F, 14.0F, 2.6F, CubeDeformation.NONE)
            .texOffs(263, 45).addBox(12.1F, -5.4F, -37.9F, 1.8F, 4.2F, 1.8F, NSWE)
            .texOffs(502, 24).addBox(8.2F, -13.2F, 35.7F, 2.4F, 3.8F, 2.6F, CubeDeformation.NONE)
            .texOffs(433, 31).addBox(8.2F, -13.2F, 49.7F, 2.4F, 3.8F, 2.6F, CubeDeformation.NONE)
            .texOffs(443, 31).addBox(8.2F, -13.2F, 63.7F, 2.4F, 3.8F, 2.6F, CubeDeformation.NONE)
            .texOffs(351, 17).addBox(9.8F, -14.4F, 67.2F, 8.0F, 12.4F, 0.5F, NSWEU)
            .texOffs(356, 0).addBox(10.0F, -22.0F, 70.0F, 2.0F, 14.6F, 1.6F, NSWEU)
            .texOffs(345, 0).addBox(-14.3F, -19.0F, -38.3F, 2.6F, 14.0F, 2.6F, CubeDeformation.NONE)
            .texOffs(271, 45).addBox(-13.9F, -5.4F, -37.9F, 1.8F, 4.2F, 1.8F, NSWE)
            .texOffs(453, 31).addBox(-10.6F, -13.2F, 35.7F, 2.4F, 3.8F, 2.6F, CubeDeformation.NONE)
            .texOffs(502, 31).addBox(-10.6F, -13.2F, 49.7F, 2.4F, 3.8F, 2.6F, CubeDeformation.NONE)
            .texOffs(392, 32).addBox(-10.6F, -13.2F, 63.7F, 2.4F, 3.8F, 2.6F, CubeDeformation.NONE)
            .texOffs(239, 22).addBox(-17.8F, -14.4F, 67.2F, 8.0F, 12.4F, 0.5F, NSWEU)
            .texOffs(364, 0).addBox(-12.0F, -22.0F, 70.0F, 2.0F, 14.6F, 1.6F, NSWEU)
            .texOffs(0, 136).addBox(-7.8F, -17.6F, -40.0F, 15.6F, 3.0F, 1.0F, NSDU)
            .texOffs(34, 136).addBox(-7.8F, -17.6F, -25.0F, 15.6F, 3.0F, 1.0F, NSDU)
            .texOffs(68, 136).addBox(-7.8F, -17.6F, -10.0F, 15.6F, 3.0F, 1.0F, NSDU)
            .texOffs(254, 137).addBox(-7.8F, -17.6F, 5.0F, 15.6F, 3.0F, 1.0F, NSDU)
            .texOffs(288, 137).addBox(-7.8F, -17.6F, 20.0F, 15.6F, 3.0F, 1.0F, NSDU)
            .texOffs(322, 137).addBox(-7.8F, -17.6F, 35.0F, 15.6F, 3.0F, 1.0F, NSDU)
            .texOffs(356, 137).addBox(0.0F, -8.2F, 70.4F, 15.2F, 2.2F, 1.5F, NSEDU)
            .texOffs(390, 137).addBox(-15.2F, -8.2F, 70.4F, 15.2F, 2.2F, 1.5F, NSWDU)
            .texOffs(430, 152).addBox(3.5F, -11.1F, 39.4F, 3.0F, 3.0F, 0.0F, N)
            .texOffs(430, 152).addBox(-6.5F, -11.1F, 39.4F, 3.0F, 3.0F, 0.0F, N)
            .texOffs(430, 152).addBox(3.5F, -11.1F, 53.4F, 3.0F, 3.0F, 0.0F, N)
            .texOffs(430, 152).addBox(-6.5F, -11.1F, 53.4F, 3.0F, 3.0F, 0.0F, N)
            .texOffs(466, 16).addBox(0.0F, -29.4F, -57.2F, 13.0F, 10.4F, 2.4F, NSEDU)
            .texOffs(258, 17).addBox(-13.0F, -29.4F, -57.2F, 13.0F, 10.4F, 2.4F, NSWDU)
            .texOffs(289, 17).addBox(0.0F, -29.4F, -21.2F, 13.0F, 10.4F, 2.4F, NSEDU)
            .texOffs(320, 17).addBox(-13.0F, -29.4F, -21.2F, 13.0F, 10.4F, 2.4F, NSWDU)
            .texOffs(208, 22).addBox(0.0F, -29.4F, 14.8F, 13.0F, 10.4F, 2.4F, NSEDU)
            .texOffs(128, 27).addBox(-13.0F, -29.4F, 14.8F, 13.0F, 10.4F, 2.4F, NSWDU)
            .texOffs(159, 27).addBox(0.0F, -29.4F, 38.8F, 13.0F, 10.4F, 2.4F, NSEDU)
            .texOffs(466, 29).addBox(-13.0F, -29.4F, 38.8F, 13.0F, 10.4F, 2.4F, NSWDU)
            .texOffs(0, 30).addBox(0.0F, -29.4F, 58.8F, 13.0F, 10.4F, 2.4F, NSEDU)
            .texOffs(31, 30).addBox(-13.0F, -29.4F, 58.8F, 13.0F, 10.4F, 2.4F, NSWDU)
            .texOffs(246, 113).addBox(12.95F, -23.65F, -50.5F, 4.5F, 4.5F, 0.0F, N)
            .texOffs(264, 113).addBox(12.95F, -23.65F, 11.5F, 4.5F, 4.5F, 0.0F, N)
            .texOffs(436, 152).addBox(12.8F, -22.2F, -36.6F, 1.6F, 1.6F, 1.2F, NWDU)
            .texOffs(442, 152).addBox(12.8F, -22.2F, -4.6F, 1.6F, 1.6F, 1.2F, NWDU)
            .texOffs(25, 154).addBox(8.75F, -18.65F, 32.4F, 2.5F, 2.5F, 0.0F, N)
            .texOffs(56, 167).addBox(9.0F, -18.4F, 34.4F, 2.0F, 2.0F, 0.0F, N)
            .texOffs(25, 154).addBox(11.35F, -18.65F, 32.4F, 2.5F, 2.5F, 0.0F, N)
            .texOffs(60, 167).addBox(11.6F, -18.4F, 34.4F, 2.0F, 2.0F, 0.0F, N)
            .texOffs(25, 154).addBox(13.95F, -18.65F, 32.4F, 2.5F, 2.5F, 0.0F, N)
            .texOffs(64, 167).addBox(14.2F, -18.4F, 34.4F, 2.0F, 2.0F, 0.0F, N)
            .texOffs(282, 113).addBox(-17.45F, -23.65F, -50.5F, 4.5F, 4.5F, 0.0F, N)
            .texOffs(300, 113).addBox(-17.45F, -23.65F, 11.5F, 4.5F, 4.5F, 0.0F, N)
            .texOffs(448, 152).addBox(-14.4F, -22.2F, -36.6F, 1.6F, 1.6F, 1.2F, SEDU)
            .texOffs(454, 152).addBox(-14.4F, -22.2F, -4.6F, 1.6F, 1.6F, 1.2F, SEDU)
            .texOffs(25, 154).addBox(-11.25F, -18.65F, 32.4F, 2.5F, 2.5F, 0.0F, N)
            .texOffs(56, 167).addBox(-11.0F, -18.4F, 34.4F, 2.0F, 2.0F, 0.0F, N)
            .texOffs(25, 154).addBox(-13.85F, -18.65F, 32.4F, 2.5F, 2.5F, 0.0F, N)
            .texOffs(60, 167).addBox(-13.6F, -18.4F, 34.4F, 2.0F, 2.0F, 0.0F, N)
            .texOffs(25, 154).addBox(-16.45F, -18.65F, 32.4F, 2.5F, 2.5F, 0.0F, N)
            .texOffs(64, 167).addBox(-16.2F, -18.4F, 34.4F, 2.0F, 2.0F, 0.0F, N)
            .texOffs(353, 32).addBox(0.0F, -23.8F, 69.8F, 17.0F, 5.2F, 2.4F, NSEDU)
            .texOffs(190, 35).addBox(-17.0F, -23.8F, 69.8F, 17.0F, 5.2F, 2.4F, NSWDU)
            .texOffs(256, 30).addBox(0.0F, -24.6F, -71.4F, 14.4F, 5.6F, 2.4F, NSEDU)
            .texOffs(290, 30).addBox(-14.4F, -24.6F, -71.4F, 14.4F, 5.6F, 2.4F, NSWDU)
            .texOffs(292, 108).addBox(-5.6F, -23.6F, -71.65F, 11.2F, 4.2F, 0.25F, NWEDU)
            .texOffs(484, 152).addBox(2.8F, -22.4F, -72.15F, 2.0F, 2.0F, 0.55F, NWEDU)
            .texOffs(490, 152).addBox(-4.8F, -22.4F, -72.15F, 2.0F, 2.0F, 0.55F, NWEDU)
            .texOffs(369, 152).addBox(-1.3F, -22.6F, -72.15F, 2.6F, 2.4F, 0.55F, NWEDU)
            .texOffs(315, 108).addBox(11.75F, -22.65F, 71.6F, 4.9F, 3.5F, 0.7F, SE)
            .texOffs(327, 108).addBox(-16.65F, -22.65F, 71.6F, 4.9F, 3.5F, 0.7F, SE), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(244, 39).addBox(-46.0F, -18.4F, -8.35F, 28.75F, 5.0F, 0.7F, NSW)
            .texOffs(62, 40).addBox(-17.25F, -18.4F, -8.35F, 28.75F, 5.0F, 0.7F, NS)
            .texOffs(121, 40).addBox(11.5F, -18.4F, -8.35F, 28.75F, 5.0F, 0.7F, NS)
            .texOffs(303, 40).addBox(40.25F, -18.4F, -8.35F, 28.75F, 5.0F, 0.7F, NSE)
            .texOffs(362, 40).addBox(-46.0F, -18.4F, 7.65F, 28.75F, 5.0F, 0.7F, NSW)
            .texOffs(421, 42).addBox(-17.25F, -18.4F, 7.65F, 28.75F, 5.0F, 0.7F, NS)
            .texOffs(0, 43).addBox(11.5F, -18.4F, 7.65F, 28.75F, 5.0F, 0.7F, NS)
            .texOffs(180, 43).addBox(40.25F, -18.4F, 7.65F, 28.75F, 5.0F, 0.7F, NSE)
            .texOffs(434, 68).addBox(-70.0F, -21.6F, -13.4F, 35.25F, 2.6F, 2.0F, NSDU)
            .texOffs(432, 73).addBox(-34.75F, -21.6F, -13.4F, 35.5F, 2.6F, 2.0F, NSDU)
            .texOffs(430, 78).addBox(0.75F, -21.6F, -13.4F, 35.25F, 2.6F, 2.0F, NSDU)
            .texOffs(430, 83).addBox(36.0F, -21.6F, -13.4F, 35.4F, 2.6F, 2.0F, NSDU)
            .texOffs(372, 0).addBox(16.6F, -26.0F, -17.0F, 15.8F, 9.6F, 6.0F, CubeDeformation.NONE)
            .texOffs(324, 30).addBox(17.6F, -25.2F, -17.25F, 13.8F, 8.0F, 0.35F, NWEDU)
            .texOffs(430, 88).addBox(-70.0F, -21.6F, 11.4F, 35.25F, 2.6F, 2.0F, NSDU)
            .texOffs(430, 93).addBox(-34.75F, -21.6F, 11.4F, 35.5F, 2.6F, 2.0F, NSDU)
            .texOffs(430, 98).addBox(0.75F, -21.6F, 11.4F, 35.25F, 2.6F, 2.0F, NSDU)
            .texOffs(430, 103).addBox(36.0F, -21.6F, 11.4F, 35.4F, 2.6F, 2.0F, NSDU)
            .texOffs(416, 0).addBox(16.6F, -26.0F, 11.0F, 15.8F, 9.6F, 6.0F, CubeDeformation.NONE)
            .texOffs(404, 31).addBox(17.6F, -25.2F, 16.95F, 13.8F, 8.0F, 0.35F, SWEDU)
            .texOffs(376, 152).addBox(-61.45F, -23.65F, -13.8F, 2.9F, 1.9F, 0.4F, CubeDeformation.NONE)
            .texOffs(383, 152).addBox(56.55F, -23.65F, -13.8F, 2.9F, 1.9F, 0.4F, CubeDeformation.NONE)
            .texOffs(390, 152).addBox(-61.45F, -23.65F, 13.4F, 2.9F, 1.9F, 0.4F, CubeDeformation.NONE)
            .texOffs(397, 152).addBox(56.55F, -23.65F, 13.4F, 2.9F, 1.9F, 0.4F, CubeDeformation.NONE)
            .texOffs(404, 152).addBox(23.05F, -27.85F, -17.3F, 2.9F, 1.9F, 0.4F, CubeDeformation.NONE)
            .texOffs(411, 152).addBox(23.05F, -27.85F, 16.9F, 2.9F, 1.9F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(0, 0).addBox(6.4F, 17.25F, -13.5F, 3.2F, 28.75F, 0.7F, NSWEU)
            .texOffs(8, 0).addBox(6.4F, -11.5F, -13.5F, 3.2F, 28.75F, 0.7F, NSWE)
            .texOffs(16, 0).addBox(6.4F, -40.25F, -13.5F, 3.2F, 28.75F, 0.7F, NSWE)
            .texOffs(24, 0).addBox(6.4F, -69.0F, -13.5F, 3.2F, 28.75F, 0.7F, NSWED)
            .texOffs(32, 0).addBox(6.4F, 17.25F, -19.0F, 3.2F, 28.75F, 0.7F, NSWE)
            .texOffs(40, 0).addBox(6.4F, -11.5F, -19.0F, 3.2F, 28.75F, 0.7F, NSWE)
            .texOffs(48, 0).addBox(6.4F, -40.25F, -19.0F, 3.2F, 28.75F, 0.7F, NSWE)
            .texOffs(56, 0).addBox(6.4F, -69.0F, -19.0F, 3.2F, 28.75F, 0.7F, NSWED)
            .texOffs(497, 41).addBox(10.7F, 34.7F, -1.0F, 4.6F, 4.6F, 1.0F, CubeDeformation.NONE)
            .texOffs(170, 146).addBox(11.9F, 35.9F, -1.9F, 2.2F, 2.2F, 1.0F, NWEDU)
            .texOffs(492, 0).addBox(8.5F, -50.4F, -9.6F, 1.8F, 12.8F, 0.6F, CubeDeformation.NONE)
            .texOffs(497, 14).addBox(8.5F, -48.7F, -10.3F, 1.8F, 9.4F, 0.6F, CubeDeformation.NONE)
            .texOffs(497, 34).addBox(8.5F, -47.0F, -11.0F, 1.8F, 6.0F, 0.6F, CubeDeformation.NONE)
            .texOffs(497, 0).addBox(8.5F, -64.4F, -9.6F, 1.8F, 12.8F, 0.6F, CubeDeformation.NONE)
            .texOffs(502, 14).addBox(8.5F, -62.7F, -10.3F, 1.8F, 9.4F, 0.6F, CubeDeformation.NONE)
            .texOffs(229, 35).addBox(8.5F, -61.0F, -11.0F, 1.8F, 6.0F, 0.6F, CubeDeformation.NONE)
            .texOffs(64, 0).addBox(-9.6F, 17.25F, -13.5F, 3.2F, 28.75F, 0.7F, NSWEU)
            .texOffs(72, 0).addBox(-9.6F, -11.5F, -13.5F, 3.2F, 28.75F, 0.7F, NSWE)
            .texOffs(80, 0).addBox(-9.6F, -40.25F, -13.5F, 3.2F, 28.75F, 0.7F, NSWE)
            .texOffs(88, 0).addBox(-9.6F, -69.0F, -13.5F, 3.2F, 28.75F, 0.7F, NSWED)
            .texOffs(96, 0).addBox(-9.6F, 17.25F, -19.0F, 3.2F, 28.75F, 0.7F, NSWE)
            .texOffs(104, 0).addBox(-9.6F, -11.5F, -19.0F, 3.2F, 28.75F, 0.7F, NSWE)
            .texOffs(112, 0).addBox(-9.6F, -40.25F, -19.0F, 3.2F, 28.75F, 0.7F, NSWE)
            .texOffs(120, 0).addBox(-9.6F, -69.0F, -19.0F, 3.2F, 28.75F, 0.7F, NSWED)
            .texOffs(480, 42).addBox(-15.3F, 34.7F, -1.0F, 4.6F, 4.6F, 1.0F, CubeDeformation.NONE)
            .texOffs(177, 146).addBox(-14.1F, 35.9F, -1.9F, 2.2F, 2.2F, 1.0F, NWEDU)
            .texOffs(502, 0).addBox(-10.3F, -50.4F, -9.6F, 1.8F, 12.8F, 0.6F, CubeDeformation.NONE)
            .texOffs(507, 14).addBox(-10.3F, -48.7F, -10.3F, 1.8F, 9.4F, 0.6F, CubeDeformation.NONE)
            .texOffs(234, 35).addBox(-10.3F, -47.0F, -11.0F, 1.8F, 6.0F, 0.6F, CubeDeformation.NONE)
            .texOffs(507, 0).addBox(-10.3F, -64.4F, -9.6F, 1.8F, 12.8F, 0.6F, CubeDeformation.NONE)
            .texOffs(497, 24).addBox(-10.3F, -62.7F, -10.3F, 1.8F, 9.4F, 0.6F, CubeDeformation.NONE)
            .texOffs(239, 35).addBox(-10.3F, -61.0F, -11.0F, 1.8F, 6.0F, 0.6F, CubeDeformation.NONE)
            .texOffs(208, 0).addBox(-12.0F, 45.0F, -19.0F, 24.0F, 21.0F, 1.0F, CubeDeformation.NONE)
            .texOffs(258, 0).addBox(9.8F, -51.0F, -18.6F, 8.4F, 15.4F, 1.0F, NSEU)
            .texOffs(277, 0).addBox(9.8F, -66.4F, -18.6F, 8.4F, 15.4F, 1.0F, NSWED)
            .texOffs(296, 0).addBox(-18.2F, -51.0F, -18.6F, 8.4F, 15.4F, 1.0F, NSWU)
            .texOffs(315, 0).addBox(-18.2F, -66.4F, -18.6F, 8.4F, 15.4F, 1.0F, NSWED)
            .texOffs(128, 0).addBox(-4.6F, 26.0F, -57.0F, 9.2F, 26.0F, 0.8F, NSWEU)
            .texOffs(148, 0).addBox(-4.6F, 0.0F, -57.0F, 9.2F, 26.0F, 0.8F, NSWE)
            .texOffs(168, 0).addBox(-4.6F, -26.0F, -57.0F, 9.2F, 26.0F, 0.8F, NSWE)
            .texOffs(188, 0).addBox(-4.6F, -52.0F, -57.0F, 9.2F, 26.0F, 0.8F, NSWED)
            .texOffs(404, 16).addBox(0.0F, 58.0F, -26.0F, 14.0F, 12.8F, 1.4F, NSEDU)
            .texOffs(435, 16).addBox(-14.0F, 58.0F, -26.0F, 14.0F, 12.8F, 1.4F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(418, 152).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -15.6F, -56.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(424, 152).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -16.4F, -56.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(509, 165).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-16.2F, -8.6F, -37.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(68, 167).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-17.8F, -8.6F, -37.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(114, 153).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(9.9F, -8.0F, 44.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(119, 153).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-9.9F, -8.0F, 44.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(124, 153).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(9.9F, -8.0F, 58.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(129, 153).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-9.9F, -8.0F, 58.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(430, 152).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(5.0F, -9.6F, 41.8F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(430, 152).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-5.0F, -9.6F, 41.8F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(430, 152).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(5.0F, -9.6F, 55.8F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(430, 152).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-5.0F, -9.6F, 55.8F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(424, 137).addBox(-6.4F, -1.8F, -0.5849F, 12.8F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 30.0F, -2.8274F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(453, 137).addBox(-6.4F, -1.8F, -0.5849F, 12.8F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 30.0F, -2.1991F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(482, 137).addBox(-6.4F, -1.8F, -0.5849F, 12.8F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 30.0F, -1.5708F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(102, 138).addBox(-6.4F, -1.8F, -0.5849F, 12.8F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 30.0F, -0.9425F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(131, 138).addBox(-6.4F, -1.8F, -0.5849F, 12.8F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 30.0F, -0.3142F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(160, 138).addBox(-6.4F, -1.8F, -0.5849F, 12.8F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 30.0F, 0.3142F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(189, 138).addBox(-6.4F, -1.8F, -0.5849F, 12.8F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 30.0F, 0.9425F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(218, 138).addBox(-6.4F, -1.8F, -0.5849F, 12.8F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 30.0F, 1.5708F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(0, 140).addBox(-6.4F, -1.8F, -0.5849F, 12.8F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 30.0F, 2.1991F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(29, 140).addBox(-6.4F, -1.8F, -0.5849F, 12.8F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 30.0F, 2.8274F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(504, 145).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(6.4F, -11.0F, 30.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(130, 146).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-6.4F, -11.0F, 30.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(338, 113).addBox(-31.0F, -1.8F, -0.5849F, 62.0F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(15.2F, -21.4F, -19.0F, 0.3142F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(0, 116).addBox(-31.0F, -1.8F, -0.5849F, 62.0F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(15.2F, -21.4F, -19.0F, 0.9425F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(338, 117).addBox(-31.0F, -1.8F, -0.5849F, 62.0F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(15.2F, -21.4F, -19.0F, 1.5708F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(127, 118).addBox(-31.0F, -1.8F, -0.5849F, 62.0F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(15.2F, -21.4F, -19.0F, 2.1991F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(0, 120).addBox(-31.0F, -1.8F, -0.5849F, 62.0F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(15.2F, -21.4F, -19.0F, 2.8274F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(254, 121).addBox(-31.0F, -1.8F, -0.5849F, 62.0F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(15.2F, -21.4F, -19.0F, -2.8274F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(381, 121).addBox(-31.0F, -1.8F, -0.5849F, 62.0F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(15.2F, -21.4F, -19.0F, -2.1991F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(127, 122).addBox(-31.0F, -1.8F, -0.5849F, 62.0F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(15.2F, -21.4F, -19.0F, -1.5708F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(0, 124).addBox(-31.0F, -1.8F, -0.5849F, 62.0F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(15.2F, -21.4F, -19.0F, -0.9425F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(254, 125).addBox(-31.0F, -1.8F, -0.5849F, 62.0F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(15.2F, -21.4F, -19.0F, -0.3142F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(255, 113).addBox(-2.25F, -2.25F, 0.0F, 4.5F, 4.5F, 0.0F, N), PartPose.offsetAndRotation(15.2F, -21.4F, -49.5F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(273, 113).addBox(-2.25F, -2.25F, 0.0F, 4.5F, 4.5F, 0.0F, N), PartPose.offsetAndRotation(15.2F, -21.4F, 12.5F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(25, 154).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(10.0F, -17.4F, 34.4F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(56, 167).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(10.0F, -17.4F, 34.9F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(25, 154).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(12.6F, -17.4F, 34.4F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(60, 167).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(12.6F, -17.4F, 34.9F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(25, 154).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(15.2F, -17.4F, 34.4F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(64, 167).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(15.2F, -17.4F, 34.9F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(239, 45).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 0.0F, N), PartPose.offsetAndRotation(16.18F, -36.4F, 47.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(381, 125).addBox(-31.0F, -1.8F, -0.5849F, 62.0F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(-15.2F, -21.4F, -19.0F, 0.3142F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(127, 126).addBox(-31.0F, -1.8F, -0.5849F, 62.0F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(-15.2F, -21.4F, -19.0F, 0.9425F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(0, 128).addBox(-31.0F, -1.8F, -0.5849F, 62.0F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(-15.2F, -21.4F, -19.0F, 1.5708F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(254, 129).addBox(-31.0F, -1.8F, -0.5849F, 62.0F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(-15.2F, -21.4F, -19.0F, 2.1991F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(381, 129).addBox(-31.0F, -1.8F, -0.5849F, 62.0F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(-15.2F, -21.4F, -19.0F, 2.8274F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(127, 130).addBox(-31.0F, -1.8F, -0.5849F, 62.0F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(-15.2F, -21.4F, -19.0F, -2.8274F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(0, 132).addBox(-31.0F, -1.8F, -0.5849F, 62.0F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(-15.2F, -21.4F, -19.0F, -2.1991F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(254, 133).addBox(-31.0F, -1.8F, -0.5849F, 62.0F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(-15.2F, -21.4F, -19.0F, -1.5708F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(381, 133).addBox(-31.0F, -1.8F, -0.5849F, 62.0F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(-15.2F, -21.4F, -19.0F, -0.9425F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(127, 134).addBox(-31.0F, -1.8F, -0.5849F, 62.0F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(-15.2F, -21.4F, -19.0F, -0.3142F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(291, 113).addBox(-2.25F, -2.25F, 0.0F, 4.5F, 4.5F, 0.0F, N), PartPose.offsetAndRotation(-15.2F, -21.4F, -49.5F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(309, 113).addBox(-2.25F, -2.25F, 0.0F, 4.5F, 4.5F, 0.0F, N), PartPose.offsetAndRotation(-15.2F, -21.4F, 12.5F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(25, 154).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-10.0F, -17.4F, 34.4F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(56, 167).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-10.0F, -17.4F, 34.9F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(25, 154).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-12.6F, -17.4F, 34.4F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(60, 167).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-12.6F, -17.4F, 34.9F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(25, 154).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-15.2F, -17.4F, 34.4F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(64, 167).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-15.2F, -17.4F, 34.9F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(251, 45).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 0.0F, N), PartPose.offsetAndRotation(-16.18F, -36.4F, 47.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(102, 30).addBox(-3.2F, -3.2388F, 0.0F, 6.4F, 6.4777F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -33.2F, 71.4F, -2.9866F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(172, 106).addBox(-15.0F, -2.1F, 0.0F, 30.0F, 4.2F, 0.0F, N), PartPose.offsetAndRotation(15.72F, -41.0F, -16.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(232, 108).addBox(-15.0F, -2.1F, 0.0F, 30.0F, 4.2F, 0.0F, N), PartPose.offsetAndRotation(-15.72F, -41.0F, -16.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, -38.0F, -1.5708F, 0.2618F, 0.0F));
        trim.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, -38.0F, -1.5708F, 0.7854F, 0.0F));
        trim.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, -38.0F, -1.5708F, 1.309F, 0.0F));
        trim.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, -38.0F, 1.5708F, 1.309F, 3.1416F));
        trim.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, -38.0F, 1.5708F, 0.7854F, 3.1416F));
        trim.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, -38.0F, 1.5708F, 0.2618F, 3.1416F));
        trim.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, -38.0F, 1.5708F, -0.2618F, -3.1416F));
        trim.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, -38.0F, 1.5708F, -0.7854F, -3.1416F));
        trim.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, -38.0F, 1.5708F, -1.309F, -3.1416F));
        trim.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, -38.0F, -1.5708F, -1.309F, 0.0F));
        trim.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, -38.0F, -1.5708F, -0.7854F, 0.0F));
        trim.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, -38.0F, -1.5708F, -0.2618F, 0.0F));
        trim.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(115, 30).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -58.4F, -38.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(236, 113).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -58.4F, -38.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(236, 113).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -59.2F, -38.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, -13.0F, -1.5708F, 0.2618F, 0.0F));
        trim.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, -13.0F, -1.5708F, 0.7854F, 0.0F));
        trim.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, -13.0F, -1.5708F, 1.309F, 0.0F));
        trim.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, -13.0F, 1.5708F, 1.309F, 3.1416F));
        trim.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, -13.0F, 1.5708F, 0.7854F, 3.1416F));
        trim.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, -13.0F, 1.5708F, 0.2618F, 3.1416F));
        trim.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, -13.0F, 1.5708F, -0.2618F, -3.1416F));
        trim.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, -13.0F, 1.5708F, -0.7854F, -3.1416F));
        trim.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, -13.0F, 1.5708F, -1.309F, -3.1416F));
        trim.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, -13.0F, -1.5708F, -1.309F, 0.0F));
        trim.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, -13.0F, -1.5708F, -0.7854F, 0.0F));
        trim.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, -13.0F, -1.5708F, -0.2618F, 0.0F));
        trim.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(115, 30).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -58.4F, -13.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(236, 113).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -58.4F, -13.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(236, 113).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -59.2F, -13.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, 13.0F, -1.5708F, 0.2618F, 0.0F));
    }

    private static void trim2(PartDefinition root) {
        PartDefinition trim = root.getChild("trim");
        trim.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, 13.0F, -1.5708F, 0.7854F, 0.0F));
        trim.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, 13.0F, -1.5708F, 1.309F, 0.0F));
        trim.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, 13.0F, 1.5708F, 1.309F, 3.1416F));
        trim.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, 13.0F, 1.5708F, 0.7854F, 3.1416F));
        trim.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, 13.0F, 1.5708F, 0.2618F, 3.1416F));
        trim.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, 13.0F, 1.5708F, -0.2618F, -3.1416F));
        trim.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, 13.0F, 1.5708F, -0.7854F, -3.1416F));
        trim.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, 13.0F, 1.5708F, -1.309F, -3.1416F));
        trim.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, 13.0F, -1.5708F, -1.309F, 0.0F));
        trim.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, 13.0F, -1.5708F, -0.7854F, 0.0F));
        trim.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, 13.0F, -1.5708F, -0.2618F, 0.0F));
        trim.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(115, 30).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -58.4F, 13.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(236, 113).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -58.4F, 13.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(236, 113).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -59.2F, 13.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, 38.0F, -1.5708F, 0.2618F, 0.0F));
        trim.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, 38.0F, -1.5708F, 0.7854F, 0.0F));
        trim.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, 38.0F, -1.5708F, 1.309F, 0.0F));
        trim.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, 38.0F, 1.5708F, 1.309F, 3.1416F));
        trim.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, 38.0F, 1.5708F, 0.7854F, 3.1416F));
        trim.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, 38.0F, 1.5708F, 0.2618F, 3.1416F));
        trim.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, 38.0F, 1.5708F, -0.2618F, -3.1416F));
        trim.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, 38.0F, 1.5708F, -0.7854F, -3.1416F));
        trim.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, 38.0F, 1.5708F, -1.309F, -3.1416F));
        trim.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, 38.0F, -1.5708F, -1.309F, 0.0F));
        trim.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, 38.0F, -1.5708F, -0.7854F, 0.0F));
        trim.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(326, 113).addBox(-0.8038F, -3.0F, -0.8F, 1.6077F, 3.0F, 1.6F, D), PartPose.offsetAndRotation(0.0F, -57.6F, 38.0F, -1.5708F, -0.2618F, 0.0F));
        trim.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(115, 30).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -58.4F, 38.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(236, 113).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -58.4F, 38.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(236, 113).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -59.2F, 38.0F, -1.5708F, 0.0F, 0.0F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(56, 163).addBox(9.8F, -3.4F, 67.6F, 8.0F, 1.4F, 0.35F, SWEDU)
            .texOffs(294, 152).addBox(9.8F, -15.2F, 66.9F, 8.0F, 1.0F, 1.1F, CubeDeformation.NONE)
            .texOffs(73, 163).addBox(-17.8F, -3.4F, 67.6F, 8.0F, 1.4F, 0.35F, SWEDU)
            .texOffs(313, 152).addBox(-17.8F, -15.2F, 66.9F, 8.0F, 1.0F, 1.1F, CubeDeformation.NONE)
            .texOffs(466, 165).addBox(-16.6F, -12.95F, -37.35F, 2.4F, 0.7F, 0.7F, NSWDU)
            .texOffs(90, 163).addBox(-3.4F, -58.9F, -38.4F, 6.8F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(460, 152).addBox(-3.8F, -58.4F, -34.6F, 1.2F, 1.4F, 1.4F, NSWED)
            .texOffs(106, 163).addBox(-3.4F, -58.9F, -13.4F, 6.8F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(466, 152).addBox(-3.8F, -58.4F, -9.6F, 1.2F, 1.4F, 1.4F, NSWED)
            .texOffs(122, 163).addBox(-3.4F, -58.9F, 12.6F, 6.8F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(472, 152).addBox(-3.8F, -58.4F, 16.4F, 1.2F, 1.4F, 1.4F, NSWED)
            .texOffs(138, 163).addBox(-3.4F, -58.9F, 37.6F, 6.8F, 0.7F, 0.8F, CubeDeformation.NONE)
            .texOffs(478, 152).addBox(-3.8F, -58.4F, 41.4F, 1.2F, 1.4F, 1.4F, NSWED)
            .texOffs(154, 163).addBox(5.4F, -23.76F, 72.14F, 7.2F, 0.72F, 0.72F, SDU)
            .texOffs(170, 163).addBox(5.4F, -27.76F, 72.14F, 7.2F, 0.72F, 0.72F, NSDU)
            .texOffs(186, 163).addBox(5.4F, -31.76F, 72.14F, 7.2F, 0.72F, 0.72F, NSDU)
            .texOffs(246, 163).addBox(5.4F, -35.76F, 72.14F, 7.2F, 0.72F, 0.72F, NSDU)
            .texOffs(262, 163).addBox(5.4F, -39.76F, 72.14F, 7.2F, 0.72F, 0.72F, NSDU)
            .texOffs(278, 163).addBox(5.4F, -43.76F, 72.14F, 7.2F, 0.72F, 0.72F, CubeDeformation.NONE)
            .texOffs(294, 163).addBox(5.4F, -47.76F, 72.14F, 7.2F, 0.72F, 0.72F, CubeDeformation.NONE)
            .texOffs(310, 163).addBox(5.4F, -51.76F, 72.14F, 7.2F, 0.72F, 0.72F, CubeDeformation.NONE)
            .texOffs(484, 161).addBox(0.0F, -23.0F, 72.1F, 11.0F, 1.2F, 0.3F, SEDU)
            .texOffs(204, 162).addBox(-11.0F, -23.0F, 72.1F, 11.0F, 1.2F, 0.3F, SWDU)
            .texOffs(80, 167).addBox(3.4F, -20.6F, -72.2F, 0.8F, 0.8F, 0.6F, NWEDU)
            .texOffs(83, 167).addBox(-4.2F, -20.6F, -72.2F, 0.8F, 0.8F, 0.6F, NWEDU)
            .texOffs(226, 166).addBox(10.85F, -24.15F, -71.7F, 2.3F, 1.4F, 0.4F, NWEDU)
            .texOffs(232, 166).addBox(-13.15F, -24.15F, -71.7F, 2.3F, 1.4F, 0.4F, NWEDU)
            .texOffs(194, 146).addBox(15.0333F, -22.4F, 72.0F, 1.2667F, 3.0F, 0.52F, SWEDU)
            .texOffs(214, 146).addBox(-16.3F, -22.4F, 72.0F, 1.2667F, 3.0F, 0.52F, SWEDU), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(180, 161).addBox(-5.5F, -0.5F, -0.5F, 11.0F, 1.0F, 1.0F, NSWDU), PartPose.offsetAndRotation(10.8F, -10.6F, -31.5F, 0.8685F, 0.9582F, 0.9653F));
        trim_detail.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(471, 159).addBox(-7.0491F, -0.45F, -0.45F, 14.0982F, 0.9F, 0.9F, NSWDU), PartPose.offsetAndRotation(6.0F, -12.3F, -37.0F, 0.0F, 0.0F, 0.5526F));
        trim_detail.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(227, 162).addBox(-4.2059F, -0.45F, -0.45F, 8.4119F, 0.9F, 0.9F, NSWDU), PartPose.offsetAndRotation(9.7F, -11.0F, 67.2F, -0.9521F, -0.8646F, 1.0744F));
        trim_detail.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(460, 161).addBox(-5.5F, -0.5F, -0.5F, 11.0F, 1.0F, 1.0F, NSWDU), PartPose.offsetAndRotation(-10.8F, -10.6F, -31.5F, 2.2731F, 0.9582F, 2.1763F));
        trim_detail.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(429, 161).addBox(-7.0491F, -0.45F, -0.45F, 14.0982F, 0.9F, 0.9F, NSWDU), PartPose.offsetAndRotation(-6.0F, -12.3F, -37.0F, -3.1416F, 0.0F, 2.589F));
        trim_detail.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(0, 163).addBox(-4.2059F, -0.45F, -0.45F, 8.4119F, 0.9F, 0.9F, NSWDU), PartPose.offsetAndRotation(-9.7F, -11.0F, 67.2F, -2.1895F, -0.8646F, 2.0672F));
        trim_detail.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(506, 163).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, -1.2566F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(473, 165).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, -0.6283F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(479, 165).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, 0.0F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(485, 165).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, 0.6283F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(491, 165).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, 1.2566F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(497, 165).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, 1.885F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(503, 165).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, 2.5133F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(202, 166).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, 3.1416F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(208, 166).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, -2.5133F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(214, 166).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, -1.885F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(80, 154).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, -1.5708F, 0.3142F, 0.0F));
        trim_detail.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(259, 155).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, -1.5708F, 0.9425F, 0.0F));
        trim_detail.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(263, 155).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, -1.5708F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(267, 155).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, 1.5708F, 0.9425F, 3.1416F));
        trim_detail.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(271, 155).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, 1.5708F, 0.3142F, 3.1416F));
        trim_detail.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(275, 155).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, 1.5708F, -0.3142F, -3.1416F));
        trim_detail.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(279, 155).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, 1.5708F, -0.9425F, -3.1416F));
        trim_detail.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(283, 155).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, -1.5708F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(287, 155).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, -1.5708F, -0.9425F, 0.0F));
        trim_detail.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(291, 155).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, -1.5708F, -0.3142F, 0.0F));
        trim_detail.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(192, 165).addBox(-2.0F, -0.35F, -0.35F, 4.0F, 0.7F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(-16.6F, -10.6F, -37.0F, -1.5708F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(506, 152).addBox(-0.2887F, -0.5F, -0.8F, 0.5774F, 0.5F, 1.6F, D), PartPose.offsetAndRotation(-17.0F, -8.6F, -37.0F, -1.5708F, -1.0472F, 1.5708F));
        trim_detail.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(84, 153).addBox(-0.2887F, -0.5F, -0.8F, 0.5774F, 0.5F, 1.6F, D), PartPose.offsetAndRotation(-17.0F, -8.6F, -37.0F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(89, 153).addBox(-0.2887F, -0.5F, -0.8F, 0.5774F, 0.5F, 1.6F, D), PartPose.offsetAndRotation(-17.0F, -8.6F, -37.0F, -1.5708F, 1.0472F, 1.5708F));
        trim_detail.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(94, 153).addBox(-0.2887F, -0.5F, -0.8F, 0.5774F, 0.5F, 1.6F, D), PartPose.offsetAndRotation(-17.0F, -8.6F, -37.0F, 1.5708F, 1.0472F, -1.5708F));
        trim_detail.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(99, 153).addBox(-0.2887F, -0.5F, -0.8F, 0.5774F, 0.5F, 1.6F, D), PartPose.offsetAndRotation(-17.0F, -8.6F, -37.0F, 1.5708F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(104, 153).addBox(-0.2887F, -0.5F, -0.8F, 0.5774F, 0.5F, 1.6F, D), PartPose.offsetAndRotation(-17.0F, -8.6F, -37.0F, 1.5708F, -1.0472F, -1.5708F));
        trim_detail.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(0, 148).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 44.0F, -2.7489F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(42, 148).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 44.0F, -1.9635F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(218, 149).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 44.0F, -1.1781F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(260, 149).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 44.0F, -0.3927F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(302, 149).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 44.0F, 0.3927F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(344, 149).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 44.0F, 1.1781F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(386, 149).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 44.0F, 1.9635F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(428, 149).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 44.0F, 2.7489F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(470, 149).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 58.0F, -2.7489F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(84, 150).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 58.0F, -1.9635F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(126, 150).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 58.0F, -1.1781F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(168, 150).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 58.0F, -0.3927F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(0, 151).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 58.0F, 0.3927F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(42, 151).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 58.0F, 1.1781F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(210, 152).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 58.0F, 1.9635F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(252, 152).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 58.0F, 2.7489F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(362, 152).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 40.6F, 0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(362, 152).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 40.6F, 1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(362, 152).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 40.6F, 1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(362, 152).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 40.6F, 2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(362, 152).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 40.6F, -2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(362, 152).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 40.6F, -1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(362, 152).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 40.6F, -1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(362, 152).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 40.6F, -0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(362, 152).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 40.6F, 0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(362, 152).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 40.6F, 1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(362, 152).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 40.6F, 1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(362, 152).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 40.6F, 2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(362, 152).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 40.6F, -2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(362, 152).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 40.6F, -1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(362, 152).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 40.6F, -1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(362, 152).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 40.6F, -0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(362, 152).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 54.6F, 0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(362, 152).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 54.6F, 1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(362, 152).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 54.6F, 1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(362, 152).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 54.6F, 2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(362, 152).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 54.6F, -2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(362, 152).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 54.6F, -1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(362, 152).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 54.6F, -1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(362, 152).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 54.6F, -0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(362, 152).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 54.6F, 0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(362, 152).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 54.6F, 1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(362, 152).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 54.6F, 1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(362, 152).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 54.6F, 2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(362, 152).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 54.6F, -2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(362, 152).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 54.6F, -1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(362, 152).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 54.6F, -1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(362, 152).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 54.6F, -0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSDU), PartPose.offsetAndRotation(0.0F, -41.0F, -64.0F, 0.0F, 0.0F, 0.1571F));
        trim_detail.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSDU), PartPose.offsetAndRotation(0.0F, -41.0F, -64.0F, 0.0F, 0.0F, 0.4712F));
        trim_detail.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSDU), PartPose.offsetAndRotation(0.0F, -41.0F, -64.0F, 0.0F, 0.0F, 0.7854F));
        trim_detail.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSDU), PartPose.offsetAndRotation(0.0F, -41.0F, -64.0F, 0.0F, 0.0F, 1.0996F));
        trim_detail.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSDU), PartPose.offsetAndRotation(0.0F, -41.0F, -64.0F, 0.0F, 0.0F, 1.4137F));
        trim_detail.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSDU), PartPose.offsetAndRotation(0.0F, -41.0F, -64.0F, 0.0F, 0.0F, 1.7279F));
        trim_detail.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSDU), PartPose.offsetAndRotation(0.0F, -41.0F, -64.0F, 0.0F, 0.0F, 2.042F));
        trim_detail.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSDU), PartPose.offsetAndRotation(0.0F, -41.0F, -64.0F, 0.0F, 0.0F, 2.3562F));
        trim_detail.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSDU), PartPose.offsetAndRotation(0.0F, -41.0F, -64.0F, 0.0F, 0.0F, 2.6704F));
        trim_detail.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSU), PartPose.offsetAndRotation(0.0F, -41.0F, -64.0F, 0.0F, 0.0F, 2.9845F));
        trim_detail.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSU), PartPose.offsetAndRotation(0.0F, -41.0F, -64.0F, 0.0F, 0.0F, -2.9845F));
        trim_detail.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSDU), PartPose.offsetAndRotation(0.0F, -41.0F, -64.0F, 0.0F, 0.0F, -2.6704F));
        trim_detail.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSDU), PartPose.offsetAndRotation(0.0F, -41.0F, -64.0F, 0.0F, 0.0F, -2.3562F));
        trim_detail.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSDU), PartPose.offsetAndRotation(0.0F, -41.0F, -64.0F, 0.0F, 0.0F, -2.042F));
        trim_detail.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSDU), PartPose.offsetAndRotation(0.0F, -41.0F, -64.0F, 0.0F, 0.0F, -1.7279F));
        trim_detail.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSDU), PartPose.offsetAndRotation(0.0F, -41.0F, -64.0F, 0.0F, 0.0F, -1.4137F));
        trim_detail.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSDU), PartPose.offsetAndRotation(0.0F, -41.0F, -64.0F, 0.0F, 0.0F, -1.0996F));
        trim_detail.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSDU), PartPose.offsetAndRotation(0.0F, -41.0F, -64.0F, 0.0F, 0.0F, -0.7854F));
        trim_detail.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSDU), PartPose.offsetAndRotation(0.0F, -41.0F, -64.0F, 0.0F, 0.0F, -0.4712F));
        trim_detail.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSDU), PartPose.offsetAndRotation(0.0F, -41.0F, -64.0F, 0.0F, 0.0F, -0.1571F));
        trim_detail.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, -32.0F, 0.0F, 0.0F, 0.1571F));
        trim_detail.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, -32.0F, 0.0F, 0.0F, 0.4712F));
        trim_detail.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, -32.0F, 0.0F, 0.0F, 0.7854F));
        trim_detail.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, -32.0F, 0.0F, 0.0F, 1.0996F));
        trim_detail.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, -32.0F, 0.0F, 0.0F, 1.4137F));
        trim_detail.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, -32.0F, 0.0F, 0.0F, 1.7279F));
        trim_detail.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, -32.0F, 0.0F, 0.0F, 2.042F));
        trim_detail.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, -32.0F, 0.0F, 0.0F, 2.3562F));
        trim_detail.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, -32.0F, 0.0F, 0.0F, 2.6704F));
        trim_detail.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, -32.0F, 0.0F, 0.0F, 2.9845F));
        trim_detail.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, -32.0F, 0.0F, 0.0F, -2.9845F));
        trim_detail.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, -32.0F, 0.0F, 0.0F, -2.6704F));
        trim_detail.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, -32.0F, 0.0F, 0.0F, -2.3562F));
        trim_detail.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, -32.0F, 0.0F, 0.0F, -2.042F));
        trim_detail.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, -32.0F, 0.0F, 0.0F, -1.7279F));
        trim_detail.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, -32.0F, 0.0F, 0.0F, -1.4137F));
        trim_detail.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, -32.0F, 0.0F, 0.0F, -1.0996F));
        trim_detail.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, -32.0F, 0.0F, 0.0F, -0.7854F));
        trim_detail.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, -32.0F, 0.0F, 0.0F, -0.4712F));
        trim_detail.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, -32.0F, 0.0F, 0.0F, -0.1571F));
    }

    private static void trim3(PartDefinition root) {
        PartDefinition trim_detail = root.getChild("trim").getChild("detail");
        trim_detail.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, 0.0F, 0.0F, 0.0F, 0.1571F));
        trim_detail.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, 0.0F, 0.0F, 0.0F, 0.4712F));
        trim_detail.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
        trim_detail.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, 0.0F, 0.0F, 0.0F, 1.0996F));
        trim_detail.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, 0.0F, 0.0F, 0.0F, 1.4137F));
        trim_detail.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, 0.0F, 0.0F, 0.0F, 1.7279F));
        trim_detail.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, 0.0F, 0.0F, 0.0F, 2.042F));
        trim_detail.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, 0.0F, 0.0F, 0.0F, 2.3562F));
        trim_detail.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, 0.0F, 0.0F, 0.0F, 2.6704F));
        trim_detail.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, 0.0F, 0.0F, 0.0F, 2.9845F));
        trim_detail.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, 0.0F, 0.0F, 0.0F, -2.9845F));
        trim_detail.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, 0.0F, 0.0F, 0.0F, -2.6704F));
        trim_detail.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, 0.0F, 0.0F, 0.0F, -2.3562F));
        trim_detail.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, 0.0F, 0.0F, 0.0F, -2.042F));
        trim_detail.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, 0.0F, 0.0F, 0.0F, -1.7279F));
        trim_detail.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, 0.0F, 0.0F, 0.0F, -1.4137F));
        trim_detail.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, 0.0F, 0.0F, 0.0F, -1.0996F));
        trim_detail.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, 0.0F, 0.0F, 0.0F, -0.7854F));
        trim_detail.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, 0.0F, 0.0F, 0.0F, -0.4712F));
        trim_detail.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, 0.0F, 0.0F, 0.0F, -0.1571F));
        trim_detail.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, 32.0F, 0.0F, 0.0F, 0.1571F));
        trim_detail.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, 32.0F, 0.0F, 0.0F, 0.4712F));
        trim_detail.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSDU), PartPose.offsetAndRotation(0.0F, -41.0F, 32.0F, 0.0F, 0.0F, 0.7854F));
        trim_detail.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, 32.0F, 0.0F, 0.0F, 1.0996F));
        trim_detail.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, 32.0F, 0.0F, 0.0F, 1.4137F));
        trim_detail.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, 32.0F, 0.0F, 0.0F, 1.7279F));
        trim_detail.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, 32.0F, 0.0F, 0.0F, 2.042F));
        trim_detail.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, 32.0F, 0.0F, 0.0F, 2.3562F));
        trim_detail.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, 32.0F, 0.0F, 0.0F, 2.6704F));
        trim_detail.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, 32.0F, 0.0F, 0.0F, 2.9845F));
        trim_detail.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, 32.0F, 0.0F, 0.0F, -2.9845F));
        trim_detail.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, 32.0F, 0.0F, 0.0F, -2.6704F));
        trim_detail.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, 32.0F, 0.0F, 0.0F, -2.3562F));
        trim_detail.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, 32.0F, 0.0F, 0.0F, -2.042F));
        trim_detail.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, 32.0F, 0.0F, 0.0F, -1.7279F));
        trim_detail.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, 32.0F, 0.0F, 0.0F, -1.4137F));
        trim_detail.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, 32.0F, 0.0F, 0.0F, -1.0996F));
        trim_detail.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, 32.0F, 0.0F, 0.0F, -0.7854F));
        trim_detail.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, 32.0F, 0.0F, 0.0F, -0.4712F));
        trim_detail.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSD), PartPose.offsetAndRotation(0.0F, -41.0F, 32.0F, 0.0F, 0.0F, -0.1571F));
        trim_detail.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSDU), PartPose.offsetAndRotation(0.0F, -41.0F, 64.0F, 0.0F, 0.0F, 0.1571F));
        trim_detail.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSDU), PartPose.offsetAndRotation(0.0F, -41.0F, 64.0F, 0.0F, 0.0F, 0.4712F));
        trim_detail.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSDU), PartPose.offsetAndRotation(0.0F, -41.0F, 64.0F, 0.0F, 0.0F, 0.7854F));
        trim_detail.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSDU), PartPose.offsetAndRotation(0.0F, -41.0F, 64.0F, 0.0F, 0.0F, 1.0996F));
        trim_detail.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSDU), PartPose.offsetAndRotation(0.0F, -41.0F, 64.0F, 0.0F, 0.0F, 1.4137F));
        trim_detail.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSDU), PartPose.offsetAndRotation(0.0F, -41.0F, 64.0F, 0.0F, 0.0F, 1.7279F));
        trim_detail.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSDU), PartPose.offsetAndRotation(0.0F, -41.0F, 64.0F, 0.0F, 0.0F, 2.042F));
        trim_detail.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSDU), PartPose.offsetAndRotation(0.0F, -41.0F, 64.0F, 0.0F, 0.0F, 2.3562F));
        trim_detail.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSDU), PartPose.offsetAndRotation(0.0F, -41.0F, 64.0F, 0.0F, 0.0F, 2.6704F));
        trim_detail.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSDU), PartPose.offsetAndRotation(0.0F, -41.0F, 64.0F, 0.0F, 0.0F, 2.9845F));
        trim_detail.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSDU), PartPose.offsetAndRotation(0.0F, -41.0F, 64.0F, 0.0F, 0.0F, -2.9845F));
        trim_detail.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSDU), PartPose.offsetAndRotation(0.0F, -41.0F, 64.0F, 0.0F, 0.0F, -2.6704F));
        trim_detail.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSDU), PartPose.offsetAndRotation(0.0F, -41.0F, 64.0F, 0.0F, 0.0F, -2.3562F));
        trim_detail.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSDU), PartPose.offsetAndRotation(0.0F, -41.0F, 64.0F, 0.0F, 0.0F, -2.042F));
        trim_detail.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSDU), PartPose.offsetAndRotation(0.0F, -41.0F, 64.0F, 0.0F, 0.0F, -1.7279F));
        trim_detail.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSDU), PartPose.offsetAndRotation(0.0F, -41.0F, 64.0F, 0.0F, 0.0F, -1.4137F));
        trim_detail.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSDU), PartPose.offsetAndRotation(0.0F, -41.0F, 64.0F, 0.0F, 0.0F, -1.0996F));
        trim_detail.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSDU), PartPose.offsetAndRotation(0.0F, -41.0F, 64.0F, 0.0F, 0.0F, -0.7854F));
        trim_detail.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSDU), PartPose.offsetAndRotation(0.0F, -41.0F, 64.0F, 0.0F, 0.0F, -0.4712F));
        trim_detail.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(332, 152).addBox(-2.55F, -16.1F, -0.7F, 5.1F, 0.7F, 1.4F, NSDU), PartPose.offsetAndRotation(0.0F, -41.0F, 64.0F, 0.0F, 0.0F, -0.1571F));
        trim_detail.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(134, 153).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(15.2F, -21.4F, -50.0F, 0.0F, 0.0F, 0.3142F));
        trim_detail.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(139, 153).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(15.2F, -21.4F, -50.0F, 0.0F, 0.0F, 0.9425F));
        trim_detail.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(144, 153).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(15.2F, -21.4F, -50.0F, 0.0F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(149, 153).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(15.2F, -21.4F, -50.0F, 0.0F, 0.0F, 2.1991F));
        trim_detail.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(154, 153).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(15.2F, -21.4F, -50.0F, 0.0F, 0.0F, 2.8274F));
        trim_detail.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(159, 153).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(15.2F, -21.4F, -50.0F, 0.0F, 0.0F, -2.8274F));
        trim_detail.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(164, 153).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(15.2F, -21.4F, -50.0F, 0.0F, 0.0F, -2.1991F));
        trim_detail.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(169, 153).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(15.2F, -21.4F, -50.0F, 0.0F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(174, 153).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(15.2F, -21.4F, -50.0F, 0.0F, 0.0F, -0.9425F));
        trim_detail.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(179, 153).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(15.2F, -21.4F, -50.0F, 0.0F, 0.0F, -0.3142F));
        trim_detail.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(184, 153).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(15.2F, -21.4F, 12.0F, 0.0F, 0.0F, 0.3142F));
        trim_detail.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(189, 153).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(15.2F, -21.4F, 12.0F, 0.0F, 0.0F, 0.9425F));
        trim_detail.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(194, 153).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(15.2F, -21.4F, 12.0F, 0.0F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(199, 153).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(15.2F, -21.4F, 12.0F, 0.0F, 0.0F, 2.1991F));
        trim_detail.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(204, 153).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(15.2F, -21.4F, 12.0F, 0.0F, 0.0F, 2.8274F));
        trim_detail.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(0, 154).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(15.2F, -21.4F, 12.0F, 0.0F, 0.0F, -2.8274F));
        trim_detail.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(5, 154).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(15.2F, -21.4F, 12.0F, 0.0F, 0.0F, -2.1991F));
        trim_detail.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(10, 154).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(15.2F, -21.4F, 12.0F, 0.0F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(15, 154).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(15.2F, -21.4F, 12.0F, 0.0F, 0.0F, -0.9425F));
        trim_detail.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(20, 154).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(15.2F, -21.4F, 12.0F, 0.0F, 0.0F, -0.3142F));
        trim_detail.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(36, 167).addBox(23.6F, -21.8F, -17.4F, 2.0F, 1.2F, 0.45F, NWEDU)
            .texOffs(41, 167).addBox(23.6F, -21.8F, 17.2F, 2.0F, 1.2F, 0.45F, SWEDU)
            .texOffs(336, 159).addBox(-66.0F, -20.9F, 13.55F, 22.0F, 0.9F, 0.19F, SWDU)
            .texOffs(381, 159).addBox(-44.0F, -20.9F, 13.55F, 22.0F, 0.9F, 0.19F, SU)
            .texOffs(426, 159).addBox(-22.0F, -20.9F, 13.55F, 22.0F, 0.9F, 0.19F, SU)
            .texOffs(204, 160).addBox(0.0F, -20.9F, 13.55F, 22.0F, 0.9F, 0.19F, SDU)
            .texOffs(0, 161).addBox(22.0F, -20.9F, 13.55F, 22.0F, 0.9F, 0.19F, SDU)
            .texOffs(45, 161).addBox(44.0F, -20.9F, 13.55F, 22.0F, 0.9F, 0.19F, SEDU)
            .texOffs(90, 161).addBox(-66.0F, -20.9F, -13.74F, 22.0F, 0.9F, 0.19F, NWDU)
            .texOffs(135, 161).addBox(-44.0F, -20.9F, -13.74F, 22.0F, 0.9F, 0.19F, NU)
            .texOffs(249, 161).addBox(-22.0F, -20.9F, -13.74F, 22.0F, 0.9F, 0.19F, NU)
            .texOffs(294, 161).addBox(0.0F, -20.9F, -13.74F, 22.0F, 0.9F, 0.19F, NDU)
            .texOffs(339, 161).addBox(22.0F, -20.9F, -13.74F, 22.0F, 0.9F, 0.19F, NDU)
            .texOffs(384, 161).addBox(44.0F, -20.9F, -13.74F, 22.0F, 0.9F, 0.19F, NEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(10.0F, -17.4F, 33.4F, 0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(10.0F, -17.4F, 33.4F, 1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(10.0F, -17.4F, 33.4F, 1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(10.0F, -17.4F, 33.4F, 2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(10.0F, -17.4F, 33.4F, -2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(10.0F, -17.4F, 33.4F, -1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(10.0F, -17.4F, 33.4F, -1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(10.0F, -17.4F, 33.4F, -0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(71, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(10.0F, -17.4F, 34.65F, 0.0F, 0.0F, 0.3927F));
        trim_detail.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(71, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(10.0F, -17.4F, 34.65F, 0.0F, 0.0F, 1.1781F));
        trim_detail.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(71, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(10.0F, -17.4F, 34.65F, 0.0F, 0.0F, 1.9635F));
        trim_detail.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(71, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(10.0F, -17.4F, 34.65F, 0.0F, 0.0F, 2.7489F));
        trim_detail.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(71, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(10.0F, -17.4F, 34.65F, 0.0F, 0.0F, -2.7489F));
        trim_detail.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(71, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(10.0F, -17.4F, 34.65F, 0.0F, 0.0F, -1.9635F));
        trim_detail.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(71, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(10.0F, -17.4F, 34.65F, 0.0F, 0.0F, -1.1781F));
        trim_detail.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(71, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(10.0F, -17.4F, 34.65F, 0.0F, 0.0F, -0.3927F));
        trim_detail.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(12.6F, -17.4F, 33.4F, 0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(12.6F, -17.4F, 33.4F, 1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(12.6F, -17.4F, 33.4F, 1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(12.6F, -17.4F, 33.4F, 2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(12.6F, -17.4F, 33.4F, -2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(12.6F, -17.4F, 33.4F, -1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(12.6F, -17.4F, 33.4F, -1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(12.6F, -17.4F, 33.4F, -0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(74, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(12.6F, -17.4F, 34.65F, 0.0F, 0.0F, 0.3927F));
        trim_detail.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(74, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(12.6F, -17.4F, 34.65F, 0.0F, 0.0F, 1.1781F));
        trim_detail.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(74, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(12.6F, -17.4F, 34.65F, 0.0F, 0.0F, 1.9635F));
        trim_detail.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(74, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(12.6F, -17.4F, 34.65F, 0.0F, 0.0F, 2.7489F));
        trim_detail.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(74, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(12.6F, -17.4F, 34.65F, 0.0F, 0.0F, -2.7489F));
        trim_detail.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(74, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(12.6F, -17.4F, 34.65F, 0.0F, 0.0F, -1.9635F));
        trim_detail.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(74, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(12.6F, -17.4F, 34.65F, 0.0F, 0.0F, -1.1781F));
        trim_detail.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(74, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(12.6F, -17.4F, 34.65F, 0.0F, 0.0F, -0.3927F));
        trim_detail.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(15.2F, -17.4F, 33.4F, 0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(15.2F, -17.4F, 33.4F, 1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(15.2F, -17.4F, 33.4F, 1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(15.2F, -17.4F, 33.4F, 2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(15.2F, -17.4F, 33.4F, -2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(15.2F, -17.4F, 33.4F, -1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(15.2F, -17.4F, 33.4F, -1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(15.2F, -17.4F, 33.4F, -0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(77, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(15.2F, -17.4F, 34.65F, 0.0F, 0.0F, 0.3927F));
        trim_detail.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(77, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(15.2F, -17.4F, 34.65F, 0.0F, 0.0F, 1.1781F));
        trim_detail.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(77, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(15.2F, -17.4F, 34.65F, 0.0F, 0.0F, 1.9635F));
        trim_detail.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(77, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(15.2F, -17.4F, 34.65F, 0.0F, 0.0F, 2.7489F));
        trim_detail.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(77, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(15.2F, -17.4F, 34.65F, 0.0F, 0.0F, -2.7489F));
        trim_detail.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(77, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(15.2F, -17.4F, 34.65F, 0.0F, 0.0F, -1.9635F));
        trim_detail.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(77, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(15.2F, -17.4F, 34.65F, 0.0F, 0.0F, -1.1781F));
        trim_detail.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(77, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(15.2F, -17.4F, 34.65F, 0.0F, 0.0F, -0.3927F));
        trim_detail.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(30, 154).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(-15.2F, -21.4F, -50.0F, 0.0F, 0.0F, 0.3142F));
        trim_detail.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(35, 154).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(-15.2F, -21.4F, -50.0F, 0.0F, 0.0F, 0.9425F));
        trim_detail.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(40, 154).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(-15.2F, -21.4F, -50.0F, 0.0F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(45, 154).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(-15.2F, -21.4F, -50.0F, 0.0F, 0.0F, 2.1991F));
        trim_detail.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(50, 154).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(-15.2F, -21.4F, -50.0F, 0.0F, 0.0F, 2.8274F));
        trim_detail.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(55, 154).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(-15.2F, -21.4F, -50.0F, 0.0F, 0.0F, -2.8274F));
        trim_detail.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(60, 154).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(-15.2F, -21.4F, -50.0F, 0.0F, 0.0F, -2.1991F));
        trim_detail.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(65, 154).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(-15.2F, -21.4F, -50.0F, 0.0F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(70, 154).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(-15.2F, -21.4F, -50.0F, 0.0F, 0.0F, -0.9425F));
        trim_detail.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(75, 154).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(-15.2F, -21.4F, -50.0F, 0.0F, 0.0F, -0.3142F));
        trim_detail.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(209, 155).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(-15.2F, -21.4F, 12.0F, 0.0F, 0.0F, 0.3142F));
        trim_detail.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(214, 155).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(-15.2F, -21.4F, 12.0F, 0.0F, 0.0F, 0.9425F));
        trim_detail.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(219, 155).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(-15.2F, -21.4F, 12.0F, 0.0F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(224, 155).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(-15.2F, -21.4F, 12.0F, 0.0F, 0.0F, 2.1991F));
        trim_detail.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(229, 155).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(-15.2F, -21.4F, 12.0F, 0.0F, 0.0F, 2.8274F));
        trim_detail.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(234, 155).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(-15.2F, -21.4F, 12.0F, 0.0F, 0.0F, -2.8274F));
        trim_detail.addOrReplaceChild("r394", CubeListBuilder.create()
            .texOffs(239, 155).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(-15.2F, -21.4F, 12.0F, 0.0F, 0.0F, -2.1991F));
        trim_detail.addOrReplaceChild("r395", CubeListBuilder.create()
            .texOffs(244, 155).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(-15.2F, -21.4F, 12.0F, 0.0F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r396", CubeListBuilder.create()
            .texOffs(249, 155).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(-15.2F, -21.4F, 12.0F, 0.0F, 0.0F, -0.9425F));
        trim_detail.addOrReplaceChild("r397", CubeListBuilder.create()
            .texOffs(254, 155).addBox(-0.6498F, -2.0F, -0.5F, 1.2997F, 2.0F, 1.0F, D), PartPose.offsetAndRotation(-15.2F, -21.4F, 12.0F, 0.0F, 0.0F, -0.3142F));
        trim_detail.addOrReplaceChild("r398", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-10.0F, -17.4F, 33.4F, 0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r399", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-10.0F, -17.4F, 33.4F, 1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r400", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-10.0F, -17.4F, 33.4F, 1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r401", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-10.0F, -17.4F, 33.4F, 2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r402", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-10.0F, -17.4F, 33.4F, -2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r403", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-10.0F, -17.4F, 33.4F, -1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r404", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-10.0F, -17.4F, 33.4F, -1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r405", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-10.0F, -17.4F, 33.4F, -0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r406", CubeListBuilder.create()
            .texOffs(71, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(-10.0F, -17.4F, 34.65F, 0.0F, 0.0F, 0.3927F));
    }

    private static void trim4(PartDefinition root) {
        PartDefinition trim_detail = root.getChild("trim").getChild("detail");
        trim_detail.addOrReplaceChild("r407", CubeListBuilder.create()
            .texOffs(71, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(-10.0F, -17.4F, 34.65F, 0.0F, 0.0F, 1.1781F));
        trim_detail.addOrReplaceChild("r408", CubeListBuilder.create()
            .texOffs(71, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(-10.0F, -17.4F, 34.65F, 0.0F, 0.0F, 1.9635F));
        trim_detail.addOrReplaceChild("r409", CubeListBuilder.create()
            .texOffs(71, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(-10.0F, -17.4F, 34.65F, 0.0F, 0.0F, 2.7489F));
        trim_detail.addOrReplaceChild("r410", CubeListBuilder.create()
            .texOffs(71, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(-10.0F, -17.4F, 34.65F, 0.0F, 0.0F, -2.7489F));
        trim_detail.addOrReplaceChild("r411", CubeListBuilder.create()
            .texOffs(71, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(-10.0F, -17.4F, 34.65F, 0.0F, 0.0F, -1.9635F));
        trim_detail.addOrReplaceChild("r412", CubeListBuilder.create()
            .texOffs(71, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(-10.0F, -17.4F, 34.65F, 0.0F, 0.0F, -1.1781F));
        trim_detail.addOrReplaceChild("r413", CubeListBuilder.create()
            .texOffs(71, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(-10.0F, -17.4F, 34.65F, 0.0F, 0.0F, -0.3927F));
        trim_detail.addOrReplaceChild("r414", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-12.6F, -17.4F, 33.4F, 0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r415", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-12.6F, -17.4F, 33.4F, 1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r416", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-12.6F, -17.4F, 33.4F, 1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r417", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-12.6F, -17.4F, 33.4F, 2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r418", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-12.6F, -17.4F, 33.4F, -2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r419", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-12.6F, -17.4F, 33.4F, -1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r420", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-12.6F, -17.4F, 33.4F, -1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r421", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-12.6F, -17.4F, 33.4F, -0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r422", CubeListBuilder.create()
            .texOffs(74, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(-12.6F, -17.4F, 34.65F, 0.0F, 0.0F, 0.3927F));
        trim_detail.addOrReplaceChild("r423", CubeListBuilder.create()
            .texOffs(74, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(-12.6F, -17.4F, 34.65F, 0.0F, 0.0F, 1.1781F));
        trim_detail.addOrReplaceChild("r424", CubeListBuilder.create()
            .texOffs(74, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(-12.6F, -17.4F, 34.65F, 0.0F, 0.0F, 1.9635F));
        trim_detail.addOrReplaceChild("r425", CubeListBuilder.create()
            .texOffs(74, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(-12.6F, -17.4F, 34.65F, 0.0F, 0.0F, 2.7489F));
        trim_detail.addOrReplaceChild("r426", CubeListBuilder.create()
            .texOffs(74, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(-12.6F, -17.4F, 34.65F, 0.0F, 0.0F, -2.7489F));
        trim_detail.addOrReplaceChild("r427", CubeListBuilder.create()
            .texOffs(74, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(-12.6F, -17.4F, 34.65F, 0.0F, 0.0F, -1.9635F));
        trim_detail.addOrReplaceChild("r428", CubeListBuilder.create()
            .texOffs(74, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(-12.6F, -17.4F, 34.65F, 0.0F, 0.0F, -1.1781F));
        trim_detail.addOrReplaceChild("r429", CubeListBuilder.create()
            .texOffs(74, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(-12.6F, -17.4F, 34.65F, 0.0F, 0.0F, -0.3927F));
        trim_detail.addOrReplaceChild("r430", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-15.2F, -17.4F, 33.4F, 0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r431", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-15.2F, -17.4F, 33.4F, 1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r432", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-15.2F, -17.4F, 33.4F, 1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r433", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-15.2F, -17.4F, 33.4F, 2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r434", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-15.2F, -17.4F, 33.4F, -2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r435", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-15.2F, -17.4F, 33.4F, -1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r436", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-15.2F, -17.4F, 33.4F, -1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r437", CubeListBuilder.create()
            .texOffs(220, 166).addBox(-1.0F, -1.0F, -0.4142F, 2.0F, 1.0F, 0.8284F, D), PartPose.offsetAndRotation(-15.2F, -17.4F, 33.4F, -0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r438", CubeListBuilder.create()
            .texOffs(77, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(-15.2F, -17.4F, 34.65F, 0.0F, 0.0F, 0.3927F));
        trim_detail.addOrReplaceChild("r439", CubeListBuilder.create()
            .texOffs(77, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(-15.2F, -17.4F, 34.65F, 0.0F, 0.0F, 1.1781F));
        trim_detail.addOrReplaceChild("r440", CubeListBuilder.create()
            .texOffs(77, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(-15.2F, -17.4F, 34.65F, 0.0F, 0.0F, 1.9635F));
        trim_detail.addOrReplaceChild("r441", CubeListBuilder.create()
            .texOffs(77, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(-15.2F, -17.4F, 34.65F, 0.0F, 0.0F, 2.7489F));
        trim_detail.addOrReplaceChild("r442", CubeListBuilder.create()
            .texOffs(77, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(-15.2F, -17.4F, 34.65F, 0.0F, 0.0F, -2.7489F));
        trim_detail.addOrReplaceChild("r443", CubeListBuilder.create()
            .texOffs(77, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(-15.2F, -17.4F, 34.65F, 0.0F, 0.0F, -1.9635F));
        trim_detail.addOrReplaceChild("r444", CubeListBuilder.create()
            .texOffs(77, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(-15.2F, -17.4F, 34.65F, 0.0F, 0.0F, -1.1781F));
        trim_detail.addOrReplaceChild("r445", CubeListBuilder.create()
            .texOffs(77, 167).addBox(-0.3314F, -0.8F, -0.25F, 0.6627F, 0.8F, 0.5F, D), PartPose.offsetAndRotation(-15.2F, -17.4F, 34.65F, 0.0F, 0.0F, -0.3927F));
        trim_detail.addOrReplaceChild("r446", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, -38.0F, -1.5708F, 0.2618F, 0.0F));
        trim_detail.addOrReplaceChild("r447", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, -38.0F, -1.5708F, 0.7854F, 0.0F));
        trim_detail.addOrReplaceChild("r448", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, -38.0F, -1.5708F, 1.309F, 0.0F));
        trim_detail.addOrReplaceChild("r449", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, -38.0F, 1.5708F, 1.309F, 3.1416F));
        trim_detail.addOrReplaceChild("r450", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, -38.0F, 1.5708F, 0.7854F, 3.1416F));
        trim_detail.addOrReplaceChild("r451", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, -38.0F, 1.5708F, 0.2618F, 3.1416F));
        trim_detail.addOrReplaceChild("r452", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, -38.0F, 1.5708F, -0.2618F, -3.1416F));
        trim_detail.addOrReplaceChild("r453", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, -38.0F, 1.5708F, -0.7854F, -3.1416F));
        trim_detail.addOrReplaceChild("r454", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, -38.0F, 1.5708F, -1.309F, -3.1416F));
        trim_detail.addOrReplaceChild("r455", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, -38.0F, -1.5708F, -1.309F, 0.0F));
        trim_detail.addOrReplaceChild("r456", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, -38.0F, -1.5708F, -0.7854F, 0.0F));
        trim_detail.addOrReplaceChild("r457", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, -38.0F, -1.5708F, -0.2618F, 0.0F));
        trim_detail.addOrReplaceChild("r458", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, -13.0F, -1.5708F, 0.2618F, 0.0F));
        trim_detail.addOrReplaceChild("r459", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, -13.0F, -1.5708F, 0.7854F, 0.0F));
        trim_detail.addOrReplaceChild("r460", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, -13.0F, -1.5708F, 1.309F, 0.0F));
        trim_detail.addOrReplaceChild("r461", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, -13.0F, 1.5708F, 1.309F, 3.1416F));
        trim_detail.addOrReplaceChild("r462", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, -13.0F, 1.5708F, 0.7854F, 3.1416F));
        trim_detail.addOrReplaceChild("r463", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, -13.0F, 1.5708F, 0.2618F, 3.1416F));
        trim_detail.addOrReplaceChild("r464", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, -13.0F, 1.5708F, -0.2618F, -3.1416F));
        trim_detail.addOrReplaceChild("r465", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, -13.0F, 1.5708F, -0.7854F, -3.1416F));
        trim_detail.addOrReplaceChild("r466", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, -13.0F, 1.5708F, -1.309F, -3.1416F));
        trim_detail.addOrReplaceChild("r467", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, -13.0F, -1.5708F, -1.309F, 0.0F));
        trim_detail.addOrReplaceChild("r468", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, -13.0F, -1.5708F, -0.7854F, 0.0F));
        trim_detail.addOrReplaceChild("r469", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, -13.0F, -1.5708F, -0.2618F, 0.0F));
        trim_detail.addOrReplaceChild("r470", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, 13.0F, -1.5708F, 0.2618F, 0.0F));
        trim_detail.addOrReplaceChild("r471", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, 13.0F, -1.5708F, 0.7854F, 0.0F));
        trim_detail.addOrReplaceChild("r472", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, 13.0F, -1.5708F, 1.309F, 0.0F));
        trim_detail.addOrReplaceChild("r473", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, 13.0F, 1.5708F, 1.309F, 3.1416F));
        trim_detail.addOrReplaceChild("r474", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, 13.0F, 1.5708F, 0.7854F, 3.1416F));
        trim_detail.addOrReplaceChild("r475", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, 13.0F, 1.5708F, 0.2618F, 3.1416F));
        trim_detail.addOrReplaceChild("r476", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, 13.0F, 1.5708F, -0.2618F, -3.1416F));
        trim_detail.addOrReplaceChild("r477", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, 13.0F, 1.5708F, -0.7854F, -3.1416F));
        trim_detail.addOrReplaceChild("r478", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, 13.0F, 1.5708F, -1.309F, -3.1416F));
        trim_detail.addOrReplaceChild("r479", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, 13.0F, -1.5708F, -1.309F, 0.0F));
        trim_detail.addOrReplaceChild("r480", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, 13.0F, -1.5708F, -0.7854F, 0.0F));
        trim_detail.addOrReplaceChild("r481", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, 13.0F, -1.5708F, -0.2618F, 0.0F));
        trim_detail.addOrReplaceChild("r482", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, 38.0F, -1.5708F, 0.2618F, 0.0F));
        trim_detail.addOrReplaceChild("r483", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, 38.0F, -1.5708F, 0.7854F, 0.0F));
        trim_detail.addOrReplaceChild("r484", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, 38.0F, -1.5708F, 1.309F, 0.0F));
        trim_detail.addOrReplaceChild("r485", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, 38.0F, 1.5708F, 1.309F, 3.1416F));
        trim_detail.addOrReplaceChild("r486", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, 38.0F, 1.5708F, 0.7854F, 3.1416F));
        trim_detail.addOrReplaceChild("r487", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, 38.0F, 1.5708F, 0.2618F, 3.1416F));
        trim_detail.addOrReplaceChild("r488", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, 38.0F, 1.5708F, -0.2618F, -3.1416F));
        trim_detail.addOrReplaceChild("r489", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, 38.0F, 1.5708F, -0.7854F, -3.1416F));
        trim_detail.addOrReplaceChild("r490", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, 38.0F, 1.5708F, -1.309F, -3.1416F));
        trim_detail.addOrReplaceChild("r491", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, 38.0F, -1.5708F, -1.309F, 0.0F));
        trim_detail.addOrReplaceChild("r492", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, 38.0F, -1.5708F, -0.7854F, 0.0F));
        trim_detail.addOrReplaceChild("r493", CubeListBuilder.create()
            .texOffs(189, 146).addBox(-0.6431F, -2.4F, -0.4F, 1.2862F, 2.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -58.8F, 38.0F, -1.5708F, -0.2618F, 0.0F));
        trim_detail.addOrReplaceChild("r494", CubeListBuilder.create()
            .texOffs(326, 163).addBox(-2.8F, -0.4F, -0.4F, 5.6F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(5.6F, -58.2F, -50.0F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r495", CubeListBuilder.create()
            .texOffs(339, 163).addBox(-2.8F, -0.4F, -0.4F, 5.6F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(5.6F, -58.2F, -30.0F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r496", CubeListBuilder.create()
            .texOffs(352, 163).addBox(-2.8F, -0.4F, -0.4F, 5.6F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(5.6F, -58.2F, -10.0F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r497", CubeListBuilder.create()
            .texOffs(365, 163).addBox(-2.8F, -0.4F, -0.4F, 5.6F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(5.6F, -58.2F, 10.0F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r498", CubeListBuilder.create()
            .texOffs(378, 163).addBox(-2.8F, -0.4F, -0.4F, 5.6F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(5.6F, -58.2F, 30.0F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r499", CubeListBuilder.create()
            .texOffs(391, 163).addBox(-2.8F, -0.4F, -0.4F, 5.6F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(5.6F, -58.2F, 50.0F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r500", CubeListBuilder.create()
            .texOffs(299, 155).addBox(-50.4F, -0.38F, -0.38F, 100.8F, 0.76F, 0.76F, CubeDeformation.NONE), PartPose.offsetAndRotation(5.6F, -58.6F, 0.0F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r501", CubeListBuilder.create()
            .texOffs(0, 157).addBox(-50.4F, -0.38F, -0.38F, 100.8F, 0.76F, 0.76F, CubeDeformation.NONE), PartPose.offsetAndRotation(5.6F, -61.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r502", CubeListBuilder.create()
            .texOffs(204, 158).addBox(-16.0012F, -0.42F, -0.42F, 32.0025F, 0.84F, 0.84F, CubeDeformation.NONE), PartPose.offsetAndRotation(12.6F, -37.0F, 72.4F, -1.5708F, -0.0125F, 1.5708F));
        trim_detail.addOrReplaceChild("r503", CubeListBuilder.create()
            .texOffs(19, 163).addBox(-4.1049F, -0.42F, -0.42F, 8.2098F, 0.84F, 0.84F, CubeDeformation.NONE), PartPose.offsetAndRotation(10.8F, -55.0F, 69.1F, -0.6981F, -0.856F, 0.838F));
        trim_detail.addOrReplaceChild("r504", CubeListBuilder.create()
            .texOffs(404, 163).addBox(-2.8F, -0.4F, -0.4F, 5.6F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(-5.6F, -58.2F, -50.0F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r505", CubeListBuilder.create()
            .texOffs(417, 163).addBox(-2.8F, -0.4F, -0.4F, 5.6F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(-5.6F, -58.2F, -30.0F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r506", CubeListBuilder.create()
            .texOffs(430, 163).addBox(-2.8F, -0.4F, -0.4F, 5.6F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(-5.6F, -58.2F, -10.0F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r507", CubeListBuilder.create()
            .texOffs(443, 163).addBox(-2.8F, -0.4F, -0.4F, 5.6F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(-5.6F, -58.2F, 10.0F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r508", CubeListBuilder.create()
            .texOffs(456, 163).addBox(-2.8F, -0.4F, -0.4F, 5.6F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(-5.6F, -58.2F, 30.0F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r509", CubeListBuilder.create()
            .texOffs(469, 163).addBox(-2.8F, -0.4F, -0.4F, 5.6F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(-5.6F, -58.2F, 50.0F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r510", CubeListBuilder.create()
            .texOffs(299, 157).addBox(-50.4F, -0.38F, -0.38F, 100.8F, 0.76F, 0.76F, CubeDeformation.NONE), PartPose.offsetAndRotation(-5.6F, -58.6F, 0.0F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r511", CubeListBuilder.create()
            .texOffs(0, 159).addBox(-50.4F, -0.38F, -0.38F, 100.8F, 0.76F, 0.76F, CubeDeformation.NONE), PartPose.offsetAndRotation(-5.6F, -61.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r512", CubeListBuilder.create()
            .texOffs(270, 159).addBox(-16.0012F, -0.42F, -0.42F, 32.0025F, 0.84F, 0.84F, CubeDeformation.NONE), PartPose.offsetAndRotation(5.4F, -37.0F, 72.4F, -1.5708F, -0.0125F, 1.5708F));
        trim_detail.addOrReplaceChild("r513", CubeListBuilder.create()
            .texOffs(38, 163).addBox(-3.8794F, -0.42F, -0.42F, 7.7589F, 0.84F, 0.84F, CubeDeformation.NONE), PartPose.offsetAndRotation(4.2F, -55.0F, 69.1F, -0.9267F, -0.9258F, 1.0304F));
    }

    private static void wheelL1(PartDefinition root) {
        PartDefinition wheel_l1 = root.addOrReplaceChild("wheel_l1", CubeListBuilder.create()
            .texOffs(86, 167).addBox(1.75F, -1.9862F, 0.2638F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(86, 167).addBox(1.75F, -1.3375F, 1.1566F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(86, 167).addBox(1.75F, -0.288F, 1.4976F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(86, 167).addBox(1.75F, 0.7615F, 1.1566F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(86, 167).addBox(1.75F, 1.4102F, 0.2638F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(86, 167).addBox(1.75F, 1.4102F, -0.8398F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(86, 167).addBox(1.75F, 0.7615F, -1.7326F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(86, 167).addBox(1.75F, -0.288F, -2.0736F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(86, 167).addBox(1.75F, -1.3375F, -1.7326F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(86, 167).addBox(1.75F, -1.9862F, -0.8398F, 0.356F, 0.576F, 0.576F, NSEDU), PartPose.offset(13.9F, 16.0F, 44.0F));
        wheel_l1.addOrReplaceChild("r514", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_l1.addOrReplaceChild("r515", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_l1.addOrReplaceChild("r516", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_l1.addOrReplaceChild("r517", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_l1.addOrReplaceChild("r518", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_l1.addOrReplaceChild("r519", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_l1.addOrReplaceChild("r520", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_l1.addOrReplaceChild("r521", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_l1.addOrReplaceChild("r522", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_l1.addOrReplaceChild("r523", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_l1.addOrReplaceChild("r524", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_l1.addOrReplaceChild("r525", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_l1.addOrReplaceChild("r526", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_l1.addOrReplaceChild("r527", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_l1.addOrReplaceChild("r528", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_l1.addOrReplaceChild("r529", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_l1.addOrReplaceChild("r530", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_l1.addOrReplaceChild("r531", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_l1.addOrReplaceChild("r532", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_l1.addOrReplaceChild("r533", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_l1.addOrReplaceChild("r534", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_l1.addOrReplaceChild("r535", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_l1.addOrReplaceChild("r536", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_l1.addOrReplaceChild("r537", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_l1.addOrReplaceChild("r538", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_l1.addOrReplaceChild("r539", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_l1.addOrReplaceChild("r540", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_l1.addOrReplaceChild("r541", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_l1.addOrReplaceChild("r542", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_l1.addOrReplaceChild("r543", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_l1.addOrReplaceChild("r544", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_l1.addOrReplaceChild("r545", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_l1.addOrReplaceChild("r546", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_l1.addOrReplaceChild("r547", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_l1.addOrReplaceChild("r548", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_l1.addOrReplaceChild("r549", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_l1.addOrReplaceChild("r550", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_l1.addOrReplaceChild("r551", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_l1.addOrReplaceChild("r552", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_l1.addOrReplaceChild("r553", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_l1.addOrReplaceChild("r554", CubeListBuilder.create()
            .texOffs(460, 0).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-0.27F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l1.addOrReplaceChild("r555", CubeListBuilder.create()
            .texOffs(460, 0).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(0.27F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l1.addOrReplaceChild("r556", CubeListBuilder.create()
            .texOffs(460, 0).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(4.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l1.addOrReplaceChild("r557", CubeListBuilder.create()
            .texOffs(372, 16).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-4.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l1.addOrReplaceChild("r558", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_l1.addOrReplaceChild("r559", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_l1.addOrReplaceChild("r560", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_l1.addOrReplaceChild("r561", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_l1.addOrReplaceChild("r562", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_l1.addOrReplaceChild("r563", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_l1.addOrReplaceChild("r564", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_l1.addOrReplaceChild("r565", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_l1.addOrReplaceChild("r566", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_l1.addOrReplaceChild("r567", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_l1.addOrReplaceChild("r568", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_l1.addOrReplaceChild("r569", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_l1.addOrReplaceChild("r570", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_l1.addOrReplaceChild("r571", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_l1.addOrReplaceChild("r572", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_l1.addOrReplaceChild("r573", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_l1.addOrReplaceChild("r574", CubeListBuilder.create()
            .texOffs(62, 30).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l1.addOrReplaceChild("r575", CubeListBuilder.create()
            .texOffs(82, 30).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(0.7F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l1.addOrReplaceChild("r576", CubeListBuilder.create()
            .texOffs(109, 153).addBox(43.008F, -8.992F, -15.98F, 1.984F, 1.984F, 0.48F, NWEDU), PartPose.offsetAndRotation(-13.9F, 8.0F, -44.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l1.addOrReplaceChild("r577", CubeListBuilder.create()
            .texOffs(295, 155).addBox(-0.38F, -0.6944F, -0.6944F, 0.4F, 1.3888F, 1.3888F, NSEDU), PartPose.offsetAndRotation(2.08F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelR1(PartDefinition root) {
        PartDefinition wheel_r1 = root.addOrReplaceChild("wheel_r1", CubeListBuilder.create(), PartPose.offset(-13.9F, 16.0F, 44.0F));
        wheel_r1.addOrReplaceChild("r578", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_r1.addOrReplaceChild("r579", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_r1.addOrReplaceChild("r580", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_r1.addOrReplaceChild("r581", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_r1.addOrReplaceChild("r582", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_r1.addOrReplaceChild("r583", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_r1.addOrReplaceChild("r584", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_r1.addOrReplaceChild("r585", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_r1.addOrReplaceChild("r586", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_r1.addOrReplaceChild("r587", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_r1.addOrReplaceChild("r588", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_r1.addOrReplaceChild("r589", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_r1.addOrReplaceChild("r590", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_r1.addOrReplaceChild("r591", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_r1.addOrReplaceChild("r592", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_r1.addOrReplaceChild("r593", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_r1.addOrReplaceChild("r594", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_r1.addOrReplaceChild("r595", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_r1.addOrReplaceChild("r596", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_r1.addOrReplaceChild("r597", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_r1.addOrReplaceChild("r598", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_r1.addOrReplaceChild("r599", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_r1.addOrReplaceChild("r600", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_r1.addOrReplaceChild("r601", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_r1.addOrReplaceChild("r602", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_r1.addOrReplaceChild("r603", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_r1.addOrReplaceChild("r604", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_r1.addOrReplaceChild("r605", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_r1.addOrReplaceChild("r606", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_r1.addOrReplaceChild("r607", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_r1.addOrReplaceChild("r608", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_r1.addOrReplaceChild("r609", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_r1.addOrReplaceChild("r610", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_r1.addOrReplaceChild("r611", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_r1.addOrReplaceChild("r612", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_r1.addOrReplaceChild("r613", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_r1.addOrReplaceChild("r614", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_r1.addOrReplaceChild("r615", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_r1.addOrReplaceChild("r616", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_r1.addOrReplaceChild("r617", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_r1.addOrReplaceChild("r618", CubeListBuilder.create()
            .texOffs(460, 0).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(0.27F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r1.addOrReplaceChild("r619", CubeListBuilder.create()
            .texOffs(460, 0).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-0.27F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r1.addOrReplaceChild("r620", CubeListBuilder.create()
            .texOffs(460, 0).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-4.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r1.addOrReplaceChild("r621", CubeListBuilder.create()
            .texOffs(372, 16).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(4.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r1.addOrReplaceChild("r622", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_r1.addOrReplaceChild("r623", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_r1.addOrReplaceChild("r624", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_r1.addOrReplaceChild("r625", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_r1.addOrReplaceChild("r626", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_r1.addOrReplaceChild("r627", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_r1.addOrReplaceChild("r628", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_r1.addOrReplaceChild("r629", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_r1.addOrReplaceChild("r630", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_r1.addOrReplaceChild("r631", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_r1.addOrReplaceChild("r632", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_r1.addOrReplaceChild("r633", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_r1.addOrReplaceChild("r634", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_r1.addOrReplaceChild("r635", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_r1.addOrReplaceChild("r636", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_r1.addOrReplaceChild("r637", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_r1.addOrReplaceChild("r638", CubeListBuilder.create()
            .texOffs(62, 30).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r1.addOrReplaceChild("r639", CubeListBuilder.create()
            .texOffs(82, 30).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-0.7F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r1.addOrReplaceChild("r640", CubeListBuilder.create()
            .texOffs(109, 153).addBox(-0.992F, -0.992F, -2.08F, 1.984F, 1.984F, 0.48F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r1.addOrReplaceChild("r641", CubeListBuilder.create()
            .texOffs(295, 155).addBox(-0.38F, -0.6944F, -0.6944F, 0.4F, 1.3888F, 1.3888F, NSEDU), PartPose.offsetAndRotation(-2.08F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
        wheel_r1.addOrReplaceChild("r642", CubeListBuilder.create()
            .texOffs(86, 167).addBox(1.75F, -1.9862F, 0.2638F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(86, 167).addBox(1.75F, -1.3375F, 1.1566F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(86, 167).addBox(1.75F, -0.288F, 1.4976F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(86, 167).addBox(1.75F, 0.7615F, 1.1566F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(86, 167).addBox(1.75F, 1.4102F, 0.2638F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(86, 167).addBox(1.75F, 1.4102F, -0.8398F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(86, 167).addBox(1.75F, 0.7615F, -1.7326F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(86, 167).addBox(1.75F, -0.288F, -2.0736F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(86, 167).addBox(1.75F, -1.3375F, -1.7326F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(86, 167).addBox(1.75F, -1.9862F, -0.8398F, 0.356F, 0.576F, 0.576F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
    }

    private static void wheelL2(PartDefinition root) {
        PartDefinition wheel_l2 = root.addOrReplaceChild("wheel_l2", CubeListBuilder.create()
            .texOffs(86, 167).addBox(1.75F, -1.9862F, 0.2638F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(86, 167).addBox(1.75F, -1.3375F, 1.1566F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(86, 167).addBox(1.75F, -0.288F, 1.4976F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(86, 167).addBox(1.75F, 0.7615F, 1.1566F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(86, 167).addBox(1.75F, 1.4102F, 0.2638F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(86, 167).addBox(1.75F, 1.4102F, -0.8398F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(86, 167).addBox(1.75F, 0.7615F, -1.7326F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(86, 167).addBox(1.75F, -0.288F, -2.0736F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(86, 167).addBox(1.75F, -1.3375F, -1.7326F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(86, 167).addBox(1.75F, -1.9862F, -0.8398F, 0.356F, 0.576F, 0.576F, NSEDU), PartPose.offset(13.9F, 16.0F, 58.0F));
        wheel_l2.addOrReplaceChild("r643", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_l2.addOrReplaceChild("r644", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_l2.addOrReplaceChild("r645", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_l2.addOrReplaceChild("r646", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_l2.addOrReplaceChild("r647", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_l2.addOrReplaceChild("r648", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_l2.addOrReplaceChild("r649", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_l2.addOrReplaceChild("r650", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_l2.addOrReplaceChild("r651", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_l2.addOrReplaceChild("r652", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_l2.addOrReplaceChild("r653", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_l2.addOrReplaceChild("r654", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_l2.addOrReplaceChild("r655", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_l2.addOrReplaceChild("r656", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_l2.addOrReplaceChild("r657", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_l2.addOrReplaceChild("r658", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_l2.addOrReplaceChild("r659", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_l2.addOrReplaceChild("r660", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_l2.addOrReplaceChild("r661", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_l2.addOrReplaceChild("r662", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_l2.addOrReplaceChild("r663", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_l2.addOrReplaceChild("r664", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_l2.addOrReplaceChild("r665", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_l2.addOrReplaceChild("r666", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_l2.addOrReplaceChild("r667", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_l2.addOrReplaceChild("r668", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_l2.addOrReplaceChild("r669", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_l2.addOrReplaceChild("r670", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_l2.addOrReplaceChild("r671", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_l2.addOrReplaceChild("r672", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_l2.addOrReplaceChild("r673", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_l2.addOrReplaceChild("r674", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_l2.addOrReplaceChild("r675", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_l2.addOrReplaceChild("r676", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_l2.addOrReplaceChild("r677", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_l2.addOrReplaceChild("r678", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_l2.addOrReplaceChild("r679", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_l2.addOrReplaceChild("r680", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_l2.addOrReplaceChild("r681", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_l2.addOrReplaceChild("r682", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_l2.addOrReplaceChild("r683", CubeListBuilder.create()
            .texOffs(460, 0).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-0.27F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l2.addOrReplaceChild("r684", CubeListBuilder.create()
            .texOffs(460, 0).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(0.27F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l2.addOrReplaceChild("r685", CubeListBuilder.create()
            .texOffs(460, 0).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(4.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l2.addOrReplaceChild("r686", CubeListBuilder.create()
            .texOffs(372, 16).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-4.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l2.addOrReplaceChild("r687", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_l2.addOrReplaceChild("r688", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_l2.addOrReplaceChild("r689", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_l2.addOrReplaceChild("r690", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_l2.addOrReplaceChild("r691", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_l2.addOrReplaceChild("r692", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_l2.addOrReplaceChild("r693", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_l2.addOrReplaceChild("r694", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_l2.addOrReplaceChild("r695", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_l2.addOrReplaceChild("r696", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_l2.addOrReplaceChild("r697", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_l2.addOrReplaceChild("r698", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_l2.addOrReplaceChild("r699", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_l2.addOrReplaceChild("r700", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_l2.addOrReplaceChild("r701", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_l2.addOrReplaceChild("r702", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_l2.addOrReplaceChild("r703", CubeListBuilder.create()
            .texOffs(62, 30).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l2.addOrReplaceChild("r704", CubeListBuilder.create()
            .texOffs(82, 30).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(0.7F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l2.addOrReplaceChild("r705", CubeListBuilder.create()
            .texOffs(109, 153).addBox(57.008F, -8.992F, -15.98F, 1.984F, 1.984F, 0.48F, NWEDU), PartPose.offsetAndRotation(-13.9F, 8.0F, -58.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l2.addOrReplaceChild("r706", CubeListBuilder.create()
            .texOffs(295, 155).addBox(-0.38F, -0.6944F, -0.6944F, 0.4F, 1.3888F, 1.3888F, NSEDU), PartPose.offsetAndRotation(2.08F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelR2(PartDefinition root) {
        PartDefinition wheel_r2 = root.addOrReplaceChild("wheel_r2", CubeListBuilder.create(), PartPose.offset(-13.9F, 16.0F, 58.0F));
        wheel_r2.addOrReplaceChild("r707", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_r2.addOrReplaceChild("r708", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_r2.addOrReplaceChild("r709", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_r2.addOrReplaceChild("r710", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_r2.addOrReplaceChild("r711", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_r2.addOrReplaceChild("r712", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_r2.addOrReplaceChild("r713", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_r2.addOrReplaceChild("r714", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_r2.addOrReplaceChild("r715", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_r2.addOrReplaceChild("r716", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_r2.addOrReplaceChild("r717", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_r2.addOrReplaceChild("r718", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_r2.addOrReplaceChild("r719", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_r2.addOrReplaceChild("r720", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_r2.addOrReplaceChild("r721", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_r2.addOrReplaceChild("r722", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_r2.addOrReplaceChild("r723", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_r2.addOrReplaceChild("r724", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_r2.addOrReplaceChild("r725", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_r2.addOrReplaceChild("r726", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_r2.addOrReplaceChild("r727", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_r2.addOrReplaceChild("r728", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_r2.addOrReplaceChild("r729", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_r2.addOrReplaceChild("r730", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_r2.addOrReplaceChild("r731", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_r2.addOrReplaceChild("r732", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_r2.addOrReplaceChild("r733", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_r2.addOrReplaceChild("r734", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_r2.addOrReplaceChild("r735", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_r2.addOrReplaceChild("r736", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_r2.addOrReplaceChild("r737", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_r2.addOrReplaceChild("r738", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_r2.addOrReplaceChild("r739", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_r2.addOrReplaceChild("r740", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_r2.addOrReplaceChild("r741", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_r2.addOrReplaceChild("r742", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_r2.addOrReplaceChild("r743", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_r2.addOrReplaceChild("r744", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_r2.addOrReplaceChild("r745", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_r2.addOrReplaceChild("r746", CubeListBuilder.create()
            .texOffs(318, 113).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_r2.addOrReplaceChild("r747", CubeListBuilder.create()
            .texOffs(460, 0).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(0.27F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r2.addOrReplaceChild("r748", CubeListBuilder.create()
            .texOffs(460, 0).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-0.27F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r2.addOrReplaceChild("r749", CubeListBuilder.create()
            .texOffs(460, 0).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-4.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r2.addOrReplaceChild("r750", CubeListBuilder.create()
            .texOffs(372, 16).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(4.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r2.addOrReplaceChild("r751", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_r2.addOrReplaceChild("r752", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_r2.addOrReplaceChild("r753", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_r2.addOrReplaceChild("r754", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_r2.addOrReplaceChild("r755", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_r2.addOrReplaceChild("r756", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_r2.addOrReplaceChild("r757", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_r2.addOrReplaceChild("r758", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_r2.addOrReplaceChild("r759", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_r2.addOrReplaceChild("r760", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_r2.addOrReplaceChild("r761", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_r2.addOrReplaceChild("r762", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_r2.addOrReplaceChild("r763", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_r2.addOrReplaceChild("r764", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_r2.addOrReplaceChild("r765", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_r2.addOrReplaceChild("r766", CubeListBuilder.create()
            .texOffs(184, 146).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_r2.addOrReplaceChild("r767", CubeListBuilder.create()
            .texOffs(62, 30).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r2.addOrReplaceChild("r768", CubeListBuilder.create()
            .texOffs(82, 30).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-0.7F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r2.addOrReplaceChild("r769", CubeListBuilder.create()
            .texOffs(109, 153).addBox(-0.992F, -0.992F, -2.08F, 1.984F, 1.984F, 0.48F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r2.addOrReplaceChild("r770", CubeListBuilder.create()
            .texOffs(295, 155).addBox(-0.38F, -0.6944F, -0.6944F, 0.4F, 1.3888F, 1.3888F, NSEDU), PartPose.offsetAndRotation(-2.08F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
        wheel_r2.addOrReplaceChild("r771", CubeListBuilder.create()
            .texOffs(86, 167).addBox(1.75F, -1.9862F, 0.2638F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(86, 167).addBox(1.75F, -1.3375F, 1.1566F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(86, 167).addBox(1.75F, -0.288F, 1.4976F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(86, 167).addBox(1.75F, 0.7615F, 1.1566F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(86, 167).addBox(1.75F, 1.4102F, 0.2638F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(86, 167).addBox(1.75F, 1.4102F, -0.8398F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(86, 167).addBox(1.75F, 0.7615F, -1.7326F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(86, 167).addBox(1.75F, -0.288F, -2.0736F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(86, 167).addBox(1.75F, -1.3375F, -1.7326F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(86, 167).addBox(1.75F, -1.9862F, -0.8398F, 0.356F, 0.576F, 0.576F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
    }

    private static void body(PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r772", CubeListBuilder.create()
            .texOffs(482, 163).addBox(-3.9021F, -1.2361F, 0.0F, 6.0F, 1.8541F, 0.0F, N), PartPose.offsetAndRotation(-3.7574F, -42.2208F, -71.6F, -3.1416F, 0.0F, -2.9845F));
        body.addOrReplaceChild("r773", CubeListBuilder.create()
            .texOffs(58, 140).addBox(-2.7732F, -2.0873F, 0.0F, 5.4275F, 3.4015F, 0.0F, N), PartPose.offsetAndRotation(-7.9845F, -43.5943F, -71.0F, -0.0369F, 0.2355F, 0.1571F));
        body.addOrReplaceChild("r774", CubeListBuilder.create()
            .texOffs(339, 108).addBox(-2.3348F, -2.4979F, 0.0F, 4.6016F, 4.4684F, 0.0F, N), PartPose.offsetAndRotation(-11.9297F, -44.8762F, -69.2F, -0.0911F, 0.6147F, 0.1571F));
        body.addOrReplaceChild("r775", CubeListBuilder.create()
            .texOffs(234, 142).addBox(-2.4404F, -1.8003F, 0.0F, 4.8808F, 3.6007F, 0.0F, N), PartPose.offsetAndRotation(-14.0902F, -45.5782F, -66.3F, -1.2354F, 0.0F, -1.2566F));
        body.addOrReplaceChild("r776", CubeListBuilder.create()
            .texOffs(176, 66).addBox(-21.3F, -2.4404F, 0.0F, 42.6F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(-14.6538F, -45.7613F, -43.3F, -0.3142F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r777", CubeListBuilder.create()
            .texOffs(59, 46).addBox(-22.0F, -2.4404F, 0.0F, 44.0F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(-14.6538F, -45.7613F, 0.0F, -0.3142F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r778", CubeListBuilder.create()
            .texOffs(262, 68).addBox(-21.3F, -2.4404F, 0.0F, 42.6F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(-14.6538F, -45.7613F, 43.3F, -0.3142F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r779", CubeListBuilder.create()
            .texOffs(0, 144).addBox(-2.4404F, -1.8003F, 0.0F, 4.8808F, 3.6007F, 0.0F, N), PartPose.offsetAndRotation(-14.0902F, -45.5782F, 66.3F, 1.9062F, 0.0F, 1.885F));
        body.addOrReplaceChild("r780", CubeListBuilder.create()
            .texOffs(349, 108).addBox(-2.2668F, -2.4979F, 0.0F, 4.6016F, 4.4684F, 0.0F, N), PartPose.offsetAndRotation(-11.9297F, -44.8762F, 69.2F, 3.0505F, 0.6147F, -2.9845F));
        body.addOrReplaceChild("r781", CubeListBuilder.create()
            .texOffs(69, 140).addBox(-2.6542F, -2.0873F, 0.0F, 5.4275F, 3.4015F, 0.0F, N), PartPose.offsetAndRotation(-7.9845F, -43.5943F, 71.0F, 3.1046F, 0.2355F, -2.9845F));
        body.addOrReplaceChild("r782", CubeListBuilder.create()
            .texOffs(494, 163).addBox(-2.0979F, -1.2361F, 0.0F, 6.0F, 1.8541F, 0.0F, N), PartPose.offsetAndRotation(-3.7574F, -42.2208F, 71.6F, 0.0F, 0.0F, 0.1571F));
        body.addOrReplaceChild("r783", CubeListBuilder.create()
            .texOffs(202, 164).addBox(-3.9021F, -1.2361F, 0.0F, 6.0F, 1.8541F, 0.0F, N), PartPose.offsetAndRotation(-3.1962F, -43.3222F, -71.6F, -3.1416F, 0.0F, -2.6704F));
        body.addOrReplaceChild("r784", CubeListBuilder.create()
            .texOffs(80, 140).addBox(-2.7732F, -2.0873F, 0.0F, 5.4275F, 3.4015F, 0.0F, N), PartPose.offsetAndRotation(-6.792F, -45.9347F, -71.0F, -0.0369F, 0.2355F, 0.4712F));
        body.addOrReplaceChild("r785", CubeListBuilder.create()
            .texOffs(359, 108).addBox(-2.2527F, -2.0638F, 0.0F, 4.5053F, 4.1276F, 0.0F, N), PartPose.offsetAndRotation(-10.148F, -48.373F, -69.2F, -0.6205F, 0.0F, -0.9425F));
        body.addOrReplaceChild("r786", CubeListBuilder.create()
            .texOffs(10, 144).addBox(-2.4404F, -1.8004F, 0.0F, 4.8808F, 3.6007F, 0.0F, N), PartPose.offsetAndRotation(-11.9858F, -49.7082F, -66.3F, -1.2354F, 0.0F, -0.9425F));
        body.addOrReplaceChild("r787", CubeListBuilder.create()
            .texOffs(348, 68).addBox(-21.3F, -2.4403F, 0.0F, 42.6F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(-12.4653F, -50.0566F, -43.3F, -0.6283F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r788", CubeListBuilder.create()
            .texOffs(279, 46).addBox(-22.0F, -2.4403F, 0.0F, 44.0F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(-12.4653F, -50.0566F, 0.0F, -0.6283F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r789", CubeListBuilder.create()
            .texOffs(88, 69).addBox(-21.3F, -2.4403F, 0.0F, 42.6F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(-12.4653F, -50.0566F, 43.3F, -0.6283F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r790", CubeListBuilder.create()
            .texOffs(20, 144).addBox(-2.4404F, -1.8004F, 0.0F, 4.8808F, 3.6007F, 0.0F, N), PartPose.offsetAndRotation(-11.9858F, -49.7082F, 66.3F, 1.9062F, 0.0F, 2.1991F));
        body.addOrReplaceChild("r791", CubeListBuilder.create()
            .texOffs(369, 108).addBox(-2.2527F, -2.0638F, 0.0F, 4.5053F, 4.1276F, 0.0F, N), PartPose.offsetAndRotation(-10.148F, -48.373F, 69.2F, 2.5211F, 0.0F, 2.1991F));
        body.addOrReplaceChild("r792", CubeListBuilder.create()
            .texOffs(91, 140).addBox(-2.6543F, -2.0873F, 0.0F, 5.4275F, 3.4015F, 0.0F, N), PartPose.offsetAndRotation(-6.792F, -45.9347F, 71.0F, 3.1046F, 0.2355F, -2.6704F));
        body.addOrReplaceChild("r793", CubeListBuilder.create()
            .texOffs(214, 164).addBox(-2.0979F, -1.2361F, 0.0F, 6.0F, 1.8541F, 0.0F, N), PartPose.offsetAndRotation(-3.1962F, -43.3222F, 71.6F, 0.0F, 0.0F, 0.4712F));
        body.addOrReplaceChild("r794", CubeListBuilder.create()
            .texOffs(226, 164).addBox(-3.9021F, -1.2361F, 0.0F, 6.0F, 1.8541F, 0.0F, N), PartPose.offsetAndRotation(-2.3222F, -44.1962F, -71.6F, -3.1416F, 0.0F, -2.3562F));
        body.addOrReplaceChild("r795", CubeListBuilder.create()
            .texOffs(247, 141).addBox(-2.7732F, -2.0873F, 0.0F, 5.4275F, 3.4015F, 0.0F, N), PartPose.offsetAndRotation(-4.9347F, -47.792F, -71.0F, -0.0369F, 0.2355F, 0.7854F));
        body.addOrReplaceChild("r796", CubeListBuilder.create()
            .texOffs(379, 108).addBox(-2.2526F, -2.0638F, 0.0F, 4.5053F, 4.1276F, 0.0F, N), PartPose.offsetAndRotation(-7.373F, -51.148F, -69.2F, -0.6205F, 0.0F, -0.6283F));
        body.addOrReplaceChild("r797", CubeListBuilder.create()
            .texOffs(30, 144).addBox(-2.4404F, -1.8004F, 0.0F, 4.8808F, 3.6007F, 0.0F, N), PartPose.offsetAndRotation(-8.7082F, -52.9858F, -66.3F, -1.2354F, 0.0F, -0.6283F));
        body.addOrReplaceChild("r798", CubeListBuilder.create()
            .texOffs(0, 71).addBox(-21.3F, -2.4404F, 0.0F, 42.6F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(-9.0566F, -53.4653F, -43.3F, -0.9425F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r799", CubeListBuilder.create()
            .texOffs(367, 48).addBox(-22.0F, -2.4404F, 0.0F, 44.0F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(-9.0566F, -53.4653F, 0.0F, -0.9425F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r800", CubeListBuilder.create()
            .texOffs(174, 71).addBox(-21.3F, -2.4404F, 0.0F, 42.6F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(-9.0566F, -53.4653F, 43.3F, -0.9425F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r801", CubeListBuilder.create()
            .texOffs(40, 144).addBox(-2.4404F, -1.8004F, 0.0F, 4.8808F, 3.6007F, 0.0F, N), PartPose.offsetAndRotation(-8.7082F, -52.9858F, 66.3F, 1.9062F, 0.0F, 2.5133F));
        body.addOrReplaceChild("r802", CubeListBuilder.create()
            .texOffs(389, 108).addBox(-2.2526F, -2.0638F, 0.0F, 4.5053F, 4.1276F, 0.0F, N), PartPose.offsetAndRotation(-7.373F, -51.148F, 69.2F, 2.5211F, 0.0F, 2.5133F));
        body.addOrReplaceChild("r803", CubeListBuilder.create()
            .texOffs(258, 141).addBox(-2.6542F, -2.0873F, 0.0F, 5.4275F, 3.4015F, 0.0F, N), PartPose.offsetAndRotation(-4.9347F, -47.792F, 71.0F, 3.1046F, 0.2355F, -2.3562F));
        body.addOrReplaceChild("r804", CubeListBuilder.create()
            .texOffs(0, 165).addBox(-2.0979F, -1.2361F, 0.0F, 6.0F, 1.8541F, 0.0F, N), PartPose.offsetAndRotation(-2.3222F, -44.1962F, 71.6F, 0.0F, 0.0F, 0.7854F));
        body.addOrReplaceChild("r805", CubeListBuilder.create()
            .texOffs(12, 165).addBox(-3.9022F, -1.2361F, 0.0F, 6.0F, 1.8541F, 0.0F, N), PartPose.offsetAndRotation(-1.2208F, -44.7574F, -71.6F, -3.1416F, 0.0F, -2.042F));
        body.addOrReplaceChild("r806", CubeListBuilder.create()
            .texOffs(269, 141).addBox(-2.7733F, -2.0872F, 0.0F, 5.4275F, 3.4015F, 0.0F, N), PartPose.offsetAndRotation(-2.5943F, -48.9845F, -71.0F, -0.0369F, 0.2355F, 1.0996F));
        body.addOrReplaceChild("r807", CubeListBuilder.create()
            .texOffs(399, 108).addBox(-2.2527F, -2.0638F, 0.0F, 4.5053F, 4.1276F, 0.0F, N), PartPose.offsetAndRotation(-3.8762F, -52.9297F, -69.2F, -0.6205F, 0.0F, -0.3142F));
        body.addOrReplaceChild("r808", CubeListBuilder.create()
            .texOffs(50, 144).addBox(-2.4404F, -1.8003F, 0.0F, 4.8808F, 3.6007F, 0.0F, N), PartPose.offsetAndRotation(-4.5782F, -55.0902F, -66.3F, -1.2354F, 0.0F, -0.3142F));
        body.addOrReplaceChild("r809", CubeListBuilder.create()
            .texOffs(260, 73).addBox(-21.3F, -2.4404F, 0.0F, 42.6F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(-4.7613F, -55.6538F, -43.3F, -1.2566F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r810", CubeListBuilder.create()
            .texOffs(147, 49).addBox(-22.0F, -2.4404F, 0.0F, 44.0F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(-4.7613F, -55.6538F, 0.0F, -1.2566F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r811", CubeListBuilder.create()
            .texOffs(346, 73).addBox(-21.3F, -2.4404F, 0.0F, 42.6F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(-4.7613F, -55.6538F, 43.3F, -1.2566F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r812", CubeListBuilder.create()
            .texOffs(60, 144).addBox(-2.4404F, -1.8003F, 0.0F, 4.8808F, 3.6007F, 0.0F, N), PartPose.offsetAndRotation(-4.5782F, -55.0902F, 66.3F, 1.9062F, 0.0F, 2.8274F));
        body.addOrReplaceChild("r813", CubeListBuilder.create()
            .texOffs(409, 108).addBox(-2.2527F, -2.0638F, 0.0F, 4.5053F, 4.1276F, 0.0F, N), PartPose.offsetAndRotation(-3.8762F, -52.9297F, 69.2F, 2.5211F, 0.0F, 2.8274F));
        body.addOrReplaceChild("r814", CubeListBuilder.create()
            .texOffs(280, 141).addBox(-2.6543F, -2.0872F, 0.0F, 5.4275F, 3.4015F, 0.0F, N), PartPose.offsetAndRotation(-2.5943F, -48.9845F, 71.0F, 3.1046F, 0.2355F, -2.042F));
        body.addOrReplaceChild("r815", CubeListBuilder.create()
            .texOffs(24, 165).addBox(-2.0979F, -1.2361F, 0.0F, 6.0F, 1.8541F, 0.0F, N), PartPose.offsetAndRotation(-1.2208F, -44.7574F, 71.6F, 0.0F, 0.0F, 1.0996F));
        body.addOrReplaceChild("r816", CubeListBuilder.create()
            .texOffs(36, 165).addBox(-2.0979F, -1.236F, 0.0F, 6.0F, 1.8541F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -44.9508F, -71.6F, -3.1416F, 0.0F, 1.7279F));
        body.addOrReplaceChild("r817", CubeListBuilder.create()
            .texOffs(291, 141).addBox(-2.6543F, -2.0872F, 0.0F, 5.4275F, 3.4015F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -49.3954F, -71.0F, -0.0369F, -0.2355F, -1.4137F));
        body.addOrReplaceChild("r818", CubeListBuilder.create()
            .texOffs(419, 108).addBox(-2.2527F, -2.0638F, 0.0F, 4.5053F, 4.1276F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -53.5436F, -69.2F, -0.6205F, 0.0F, 0.0F));
        body.addOrReplaceChild("r819", CubeListBuilder.create()
            .texOffs(70, 144).addBox(-2.4404F, -1.8004F, 0.0F, 4.8808F, 3.6007F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -55.8153F, -66.3F, -1.2354F, 0.0F, 0.0F));
        body.addOrReplaceChild("r820", CubeListBuilder.create()
            .texOffs(86, 74).addBox(-21.3F, -2.4404F, 0.0F, 42.6F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -56.4079F, -43.3F, -1.5708F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r821", CubeListBuilder.create()
            .texOffs(0, 76).addBox(-21.3F, -2.4404F, 0.0F, 42.6F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -56.4079F, 43.3F, -1.5708F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r822", CubeListBuilder.create()
            .texOffs(80, 144).addBox(-2.4404F, -1.8004F, 0.0F, 4.8808F, 3.6007F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -55.8153F, 66.3F, -1.9062F, 0.0F, 0.0F));
        body.addOrReplaceChild("r823", CubeListBuilder.create()
            .texOffs(429, 108).addBox(-2.2527F, -2.0638F, 0.0F, 4.5053F, 4.1276F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -53.5436F, 69.2F, 2.5211F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r824", CubeListBuilder.create()
            .texOffs(302, 141).addBox(-2.7733F, -2.0872F, 0.0F, 5.4275F, 3.4015F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -49.3954F, 71.0F, 3.1046F, -0.2355F, 1.7279F));
        body.addOrReplaceChild("r825", CubeListBuilder.create()
            .texOffs(48, 165).addBox(-3.9021F, -1.236F, 0.0F, 6.0F, 1.8541F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -44.9508F, 71.6F, 0.0F, 0.0F, -1.4137F));
        body.addOrReplaceChild("r826", CubeListBuilder.create()
            .texOffs(60, 165).addBox(-2.0978F, -1.2361F, 0.0F, 6.0F, 1.8541F, 0.0F, N), PartPose.offsetAndRotation(1.2208F, -44.7574F, -71.6F, -3.1416F, 0.0F, 2.042F));
        body.addOrReplaceChild("r827", CubeListBuilder.create()
            .texOffs(313, 141).addBox(-2.6543F, -2.0872F, 0.0F, 5.4275F, 3.4015F, 0.0F, N), PartPose.offsetAndRotation(2.5943F, -48.9845F, -71.0F, -0.0369F, -0.2355F, -1.0996F));
        body.addOrReplaceChild("r828", CubeListBuilder.create()
            .texOffs(439, 108).addBox(-2.2527F, -2.0638F, 0.0F, 4.5053F, 4.1276F, 0.0F, N), PartPose.offsetAndRotation(3.8762F, -52.9297F, -69.2F, -0.6205F, 0.0F, 0.3142F));
        body.addOrReplaceChild("r829", CubeListBuilder.create()
            .texOffs(90, 144).addBox(-2.4404F, -1.8003F, 0.0F, 4.8808F, 3.6007F, 0.0F, N), PartPose.offsetAndRotation(4.5782F, -55.0902F, -66.3F, -1.2354F, 0.0F, 0.3142F));
        body.addOrReplaceChild("r830", CubeListBuilder.create()
            .texOffs(172, 76).addBox(-21.3F, -2.4404F, 0.0F, 42.6F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(4.7613F, -55.6538F, -43.3F, -1.885F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r831", CubeListBuilder.create()
            .texOffs(235, 51).addBox(-22.0F, -2.4404F, 0.0F, 44.0F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(4.7613F, -55.6538F, 0.0F, -1.885F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r832", CubeListBuilder.create()
            .texOffs(258, 78).addBox(-21.3F, -2.4404F, 0.0F, 42.6F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(4.7613F, -55.6538F, 43.3F, -1.885F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r833", CubeListBuilder.create()
            .texOffs(244, 145).addBox(-2.4404F, -1.8003F, 0.0F, 4.8808F, 3.6007F, 0.0F, N), PartPose.offsetAndRotation(4.5782F, -55.0902F, 66.3F, 1.9062F, 0.0F, -2.8274F));
        body.addOrReplaceChild("r834", CubeListBuilder.create()
            .texOffs(449, 108).addBox(-2.2527F, -2.0638F, 0.0F, 4.5053F, 4.1276F, 0.0F, N), PartPose.offsetAndRotation(3.8762F, -52.9297F, 69.2F, 2.5211F, 0.0F, -2.8274F));
        body.addOrReplaceChild("r835", CubeListBuilder.create()
            .texOffs(324, 141).addBox(-2.7733F, -2.0872F, 0.0F, 5.4275F, 3.4015F, 0.0F, N), PartPose.offsetAndRotation(2.5943F, -48.9845F, 71.0F, 3.1046F, -0.2355F, 2.042F));
        body.addOrReplaceChild("r836", CubeListBuilder.create()
            .texOffs(72, 165).addBox(-3.9021F, -1.2361F, 0.0F, 6.0F, 1.8541F, 0.0F, N), PartPose.offsetAndRotation(1.2208F, -44.7574F, 71.6F, 0.0F, 0.0F, -1.0996F));
        body.addOrReplaceChild("r837", CubeListBuilder.create()
            .texOffs(84, 165).addBox(-2.0979F, -1.2361F, 0.0F, 6.0F, 1.8541F, 0.0F, N), PartPose.offsetAndRotation(2.3222F, -44.1962F, -71.6F, -3.1416F, 0.0F, 2.3562F));
        body.addOrReplaceChild("r838", CubeListBuilder.create()
            .texOffs(335, 141).addBox(-2.6543F, -2.0873F, 0.0F, 5.4275F, 3.4015F, 0.0F, N), PartPose.offsetAndRotation(4.9347F, -47.792F, -71.0F, -0.0369F, -0.2355F, -0.7854F));
        body.addOrReplaceChild("r839", CubeListBuilder.create()
            .texOffs(459, 108).addBox(-2.2527F, -2.0638F, 0.0F, 4.5053F, 4.1276F, 0.0F, N), PartPose.offsetAndRotation(7.373F, -51.148F, -69.2F, -0.6205F, 0.0F, 0.6283F));
        body.addOrReplaceChild("r840", CubeListBuilder.create()
            .texOffs(254, 145).addBox(-2.4403F, -1.8004F, 0.0F, 4.8808F, 3.6007F, 0.0F, N), PartPose.offsetAndRotation(8.7082F, -52.9858F, -66.3F, -1.2354F, 0.0F, 0.6283F));
        body.addOrReplaceChild("r841", CubeListBuilder.create()
            .texOffs(344, 78).addBox(-21.3F, -2.4404F, 0.0F, 42.6F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(9.0566F, -53.4653F, -43.3F, -0.9425F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r842", CubeListBuilder.create()
            .texOffs(323, 53).addBox(-22.0F, -2.4404F, 0.0F, 44.0F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(9.0566F, -53.4653F, 0.0F, -0.9425F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r843", CubeListBuilder.create()
            .texOffs(86, 79).addBox(-21.3F, -2.4404F, 0.0F, 42.6F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(9.0566F, -53.4653F, 43.3F, -0.9425F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r844", CubeListBuilder.create()
            .texOffs(264, 145).addBox(-2.4403F, -1.8004F, 0.0F, 4.8808F, 3.6007F, 0.0F, N), PartPose.offsetAndRotation(8.7082F, -52.9858F, 66.3F, 1.9062F, 0.0F, -2.5133F));
        body.addOrReplaceChild("r845", CubeListBuilder.create()
            .texOffs(469, 108).addBox(-2.2527F, -2.0638F, 0.0F, 4.5053F, 4.1276F, 0.0F, N), PartPose.offsetAndRotation(7.373F, -51.148F, 69.2F, 2.5211F, 0.0F, -2.5133F));
        body.addOrReplaceChild("r846", CubeListBuilder.create()
            .texOffs(346, 141).addBox(-2.7733F, -2.0873F, 0.0F, 5.4275F, 3.4015F, 0.0F, N), PartPose.offsetAndRotation(4.9347F, -47.792F, 71.0F, 3.1046F, -0.2355F, 2.3562F));
        body.addOrReplaceChild("r847", CubeListBuilder.create()
            .texOffs(96, 165).addBox(-3.9021F, -1.2361F, 0.0F, 6.0F, 1.8541F, 0.0F, N), PartPose.offsetAndRotation(2.3222F, -44.1962F, 71.6F, 0.0F, 0.0F, -0.7854F));
        body.addOrReplaceChild("r848", CubeListBuilder.create()
            .texOffs(108, 165).addBox(-2.0979F, -1.2361F, 0.0F, 6.0F, 1.8541F, 0.0F, N), PartPose.offsetAndRotation(3.1962F, -43.3222F, -71.6F, -3.1416F, 0.0F, 2.6704F));
        body.addOrReplaceChild("r849", CubeListBuilder.create()
            .texOffs(357, 141).addBox(-2.6543F, -2.0873F, 0.0F, 5.4275F, 3.4015F, 0.0F, N), PartPose.offsetAndRotation(6.792F, -45.9347F, -71.0F, -0.0369F, -0.2355F, -0.4712F));
        body.addOrReplaceChild("r850", CubeListBuilder.create()
            .texOffs(479, 108).addBox(-2.2526F, -2.0638F, 0.0F, 4.5053F, 4.1276F, 0.0F, N), PartPose.offsetAndRotation(10.148F, -48.373F, -69.2F, -0.6205F, 0.0F, 0.9425F));
        body.addOrReplaceChild("r851", CubeListBuilder.create()
            .texOffs(274, 145).addBox(-2.4403F, -1.8004F, 0.0F, 4.8808F, 3.6007F, 0.0F, N), PartPose.offsetAndRotation(11.9858F, -49.7082F, -66.3F, -1.2354F, 0.0F, 0.9425F));
        body.addOrReplaceChild("r852", CubeListBuilder.create()
            .texOffs(0, 81).addBox(-21.3F, -2.4403F, 0.0F, 42.6F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(12.4653F, -50.0566F, -43.3F, -0.6283F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r853", CubeListBuilder.create()
            .texOffs(411, 53).addBox(-22.0F, -2.4403F, 0.0F, 44.0F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(12.4653F, -50.0566F, 0.0F, -0.6283F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r854", CubeListBuilder.create()
            .texOffs(172, 81).addBox(-21.3F, -2.4403F, 0.0F, 42.6F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(12.4653F, -50.0566F, 43.3F, -0.6283F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r855", CubeListBuilder.create()
            .texOffs(284, 145).addBox(-2.4403F, -1.8004F, 0.0F, 4.8808F, 3.6007F, 0.0F, N), PartPose.offsetAndRotation(11.9858F, -49.7082F, 66.3F, 1.9062F, 0.0F, -2.1991F));
        body.addOrReplaceChild("r856", CubeListBuilder.create()
            .texOffs(489, 108).addBox(-2.2526F, -2.0638F, 0.0F, 4.5053F, 4.1276F, 0.0F, N), PartPose.offsetAndRotation(10.148F, -48.373F, 69.2F, 2.5211F, 0.0F, -2.1991F));
        body.addOrReplaceChild("r857", CubeListBuilder.create()
            .texOffs(368, 141).addBox(-2.7733F, -2.0873F, 0.0F, 5.4275F, 3.4015F, 0.0F, N), PartPose.offsetAndRotation(6.792F, -45.9347F, 71.0F, 3.1046F, -0.2355F, 2.6704F));
        body.addOrReplaceChild("r858", CubeListBuilder.create()
            .texOffs(120, 165).addBox(-3.9021F, -1.2361F, 0.0F, 6.0F, 1.8541F, 0.0F, N), PartPose.offsetAndRotation(3.1962F, -43.3222F, 71.6F, 0.0F, 0.0F, -0.4712F));
        body.addOrReplaceChild("r859", CubeListBuilder.create()
            .texOffs(132, 165).addBox(-2.0979F, -1.2361F, 0.0F, 6.0F, 1.8541F, 0.0F, N), PartPose.offsetAndRotation(3.7574F, -42.2208F, -71.6F, -3.1416F, 0.0F, 2.9845F));
        body.addOrReplaceChild("r860", CubeListBuilder.create()
            .texOffs(379, 141).addBox(-2.6543F, -2.0873F, 0.0F, 5.4275F, 3.4015F, 0.0F, N), PartPose.offsetAndRotation(7.9845F, -43.5943F, -71.0F, -0.0369F, -0.2355F, -0.1571F));
        body.addOrReplaceChild("r861", CubeListBuilder.create()
            .texOffs(499, 108).addBox(-2.2668F, -2.4979F, 0.0F, 4.6016F, 4.4684F, 0.0F, N), PartPose.offsetAndRotation(11.9297F, -44.8762F, -69.2F, -0.0911F, -0.6147F, -0.1571F));
        body.addOrReplaceChild("r862", CubeListBuilder.create()
            .texOffs(294, 145).addBox(-2.4404F, -1.8003F, 0.0F, 4.8808F, 3.6007F, 0.0F, N), PartPose.offsetAndRotation(14.0902F, -45.5782F, -66.3F, -1.2354F, 0.0F, 1.2566F));
        body.addOrReplaceChild("r863", CubeListBuilder.create()
            .texOffs(258, 83).addBox(-21.3F, -2.4404F, 0.0F, 42.6F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(14.6538F, -45.7613F, -43.3F, -0.3142F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r864", CubeListBuilder.create()
            .texOffs(88, 54).addBox(-22.0F, -2.4404F, 0.0F, 44.0F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(14.6538F, -45.7613F, 0.0F, -0.3142F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r865", CubeListBuilder.create()
            .texOffs(344, 83).addBox(-21.3F, -2.4404F, 0.0F, 42.6F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(14.6538F, -45.7613F, 43.3F, -0.3142F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r866", CubeListBuilder.create()
            .texOffs(304, 145).addBox(-2.4404F, -1.8003F, 0.0F, 4.8808F, 3.6007F, 0.0F, N), PartPose.offsetAndRotation(14.0902F, -45.5782F, 66.3F, 1.9062F, 0.0F, -1.885F));
        body.addOrReplaceChild("r867", CubeListBuilder.create()
            .texOffs(86, 109).addBox(-2.3348F, -2.4979F, 0.0F, 4.6016F, 4.4684F, 0.0F, N), PartPose.offsetAndRotation(11.9297F, -44.8762F, 69.2F, 3.0505F, -0.6147F, 2.9845F));
        body.addOrReplaceChild("r868", CubeListBuilder.create()
            .texOffs(390, 141).addBox(-2.7733F, -2.0873F, 0.0F, 5.4275F, 3.4015F, 0.0F, N), PartPose.offsetAndRotation(7.9845F, -43.5943F, 71.0F, 3.1046F, -0.2355F, 2.9845F));
        body.addOrReplaceChild("r869", CubeListBuilder.create()
            .texOffs(144, 165).addBox(-3.9021F, -1.2361F, 0.0F, 6.0F, 1.8541F, 0.0F, N), PartPose.offsetAndRotation(3.7574F, -42.2208F, 71.6F, 0.0F, 0.0F, -0.1571F));
        body.addOrReplaceChild("r870", CubeListBuilder.create()
            .texOffs(156, 165).addBox(-2.0979F, -1.2361F, 0.0F, 6.0F, 1.8541F, 0.0F, N), PartPose.offsetAndRotation(3.9508F, -41.0F, -71.6F, -3.1416F, 0.0F, -2.9845F));
        body.addOrReplaceChild("r871", CubeListBuilder.create()
            .texOffs(401, 141).addBox(-2.6543F, -1.3142F, 0.0F, 5.4275F, 3.4015F, 0.0F, N), PartPose.offsetAndRotation(8.3954F, -41.0F, -71.0F, 0.0369F, -0.2355F, -0.1571F));
        body.addOrReplaceChild("r872", CubeListBuilder.create()
            .texOffs(96, 109).addBox(-2.2668F, -2.4979F, 0.0F, 4.6016F, 4.4684F, 0.0F, N), PartPose.offsetAndRotation(12.5436F, -41.0F, -69.2F, -0.0911F, -0.6147F, 0.1571F));
        body.addOrReplaceChild("r873", CubeListBuilder.create()
            .texOffs(314, 145).addBox(-2.4404F, -1.8003F, 0.0F, 4.8808F, 3.6007F, 0.0F, N), PartPose.offsetAndRotation(14.8153F, -41.0F, -66.3F, -1.2354F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r874", CubeListBuilder.create()
            .texOffs(86, 84).addBox(-21.3F, -2.4404F, 0.0F, 42.6F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(15.4079F, -41.0F, -43.3F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r875", CubeListBuilder.create()
            .texOffs(0, 56).addBox(-22.0F, -2.4404F, 0.0F, 44.0F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(15.4079F, -41.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r876", CubeListBuilder.create()
            .texOffs(0, 86).addBox(-21.3F, -2.4404F, 0.0F, 42.6F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(15.4079F, -41.0F, 43.3F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r877", CubeListBuilder.create()
            .texOffs(324, 145).addBox(-2.4404F, -1.8003F, 0.0F, 4.8808F, 3.6007F, 0.0F, N), PartPose.offsetAndRotation(14.8153F, -41.0F, 66.3F, 1.9062F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r878", CubeListBuilder.create()
            .texOffs(106, 109).addBox(-2.3347F, -2.4979F, 0.0F, 4.6016F, 4.4684F, 0.0F, N), PartPose.offsetAndRotation(12.5436F, -41.0F, 69.2F, 3.0505F, -0.6147F, -2.9845F));
        body.addOrReplaceChild("r879", CubeListBuilder.create()
            .texOffs(412, 141).addBox(-2.7733F, -1.3142F, 0.0F, 5.4275F, 3.4015F, 0.0F, N), PartPose.offsetAndRotation(8.3954F, -41.0F, 71.0F, -3.1046F, -0.2355F, 2.9845F));
        body.addOrReplaceChild("r880", CubeListBuilder.create()
            .texOffs(168, 165).addBox(-3.9022F, -1.2361F, 0.0F, 6.0F, 1.8541F, 0.0F, N), PartPose.offsetAndRotation(3.9508F, -41.0F, 71.6F, 0.0F, 0.0F, 0.1571F));
        body.addOrReplaceChild("r881", CubeListBuilder.create()
            .texOffs(180, 165).addBox(-2.0979F, -0.618F, 0.0F, 6.0F, 1.8541F, 0.0F, N), PartPose.offsetAndRotation(3.7574F, -39.7792F, -71.6F, -3.1416F, 0.0F, -2.9845F));
        body.addOrReplaceChild("r882", CubeListBuilder.create()
            .texOffs(423, 141).addBox(-2.6543F, -1.3142F, 0.0F, 5.4275F, 3.4015F, 0.0F, N), PartPose.offsetAndRotation(7.9845F, -38.4057F, -71.0F, 0.0369F, -0.2355F, 0.1571F));
        body.addOrReplaceChild("r883", CubeListBuilder.create()
            .texOffs(116, 109).addBox(-2.2668F, -1.9704F, 0.0F, 4.6016F, 4.4684F, 0.0F, N), PartPose.offsetAndRotation(11.9297F, -37.1238F, -69.2F, 0.0911F, -0.6147F, 0.1571F));
        body.addOrReplaceChild("r884", CubeListBuilder.create()
            .texOffs(334, 145).addBox(-2.4404F, -1.8003F, 0.0F, 4.8808F, 3.6007F, 0.0F, N), PartPose.offsetAndRotation(14.0902F, -36.4218F, -66.3F, 1.2354F, 0.0F, -1.2566F));
        body.addOrReplaceChild("r885", CubeListBuilder.create()
            .texOffs(172, 86).addBox(-21.3F, -2.4404F, 0.0F, 42.6F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(14.6538F, -36.2387F, -43.3F, 0.3142F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r886", CubeListBuilder.create()
            .texOffs(176, 56).addBox(-22.0F, -2.4404F, 0.0F, 44.0F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(14.6538F, -36.2387F, 0.0F, 0.3142F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r887", CubeListBuilder.create()
            .texOffs(258, 88).addBox(-21.3F, -2.4404F, 0.0F, 42.6F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(14.6538F, -36.2387F, 43.3F, 0.3142F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r888", CubeListBuilder.create()
            .texOffs(344, 145).addBox(-2.4404F, -1.8003F, 0.0F, 4.8808F, 3.6007F, 0.0F, N), PartPose.offsetAndRotation(14.0902F, -36.4218F, 66.3F, -1.9062F, 0.0F, 1.885F));
        body.addOrReplaceChild("r889", CubeListBuilder.create()
            .texOffs(126, 109).addBox(-2.3348F, -1.9704F, 0.0F, 4.6016F, 4.4684F, 0.0F, N), PartPose.offsetAndRotation(11.9297F, -37.1238F, 69.2F, -3.0505F, -0.6147F, -2.9845F));
        body.addOrReplaceChild("r890", CubeListBuilder.create()
            .texOffs(434, 141).addBox(-2.7733F, -1.3142F, 0.0F, 5.4275F, 3.4015F, 0.0F, N), PartPose.offsetAndRotation(7.9845F, -38.4057F, 71.0F, -3.1046F, -0.2355F, -2.9845F));
        body.addOrReplaceChild("r891", CubeListBuilder.create()
            .texOffs(238, 165).addBox(-3.9021F, -0.618F, 0.0F, 6.0F, 1.8541F, 0.0F, N), PartPose.offsetAndRotation(3.7574F, -39.7792F, 71.6F, 0.0F, 0.0F, 0.1571F));
        body.addOrReplaceChild("r892", CubeListBuilder.create()
            .texOffs(250, 165).addBox(-2.0979F, -0.618F, 0.0F, 6.0F, 1.8541F, 0.0F, N), PartPose.offsetAndRotation(3.1962F, -38.6778F, -71.6F, -3.1416F, 0.0F, -2.6704F));
        body.addOrReplaceChild("r893", CubeListBuilder.create()
            .texOffs(445, 141).addBox(-2.6543F, -1.3143F, 0.0F, 5.4275F, 3.4015F, 0.0F, N), PartPose.offsetAndRotation(6.792F, -36.0653F, -71.0F, 0.0369F, -0.2355F, 0.4712F));
        body.addOrReplaceChild("r894", CubeListBuilder.create()
            .texOffs(136, 109).addBox(-2.2526F, -2.0638F, 0.0F, 4.5053F, 4.1276F, 0.0F, N), PartPose.offsetAndRotation(10.148F, -33.627F, -69.2F, 0.6205F, 0.0F, -0.9425F));
        body.addOrReplaceChild("r895", CubeListBuilder.create()
            .texOffs(354, 145).addBox(-2.4403F, -1.8003F, 0.0F, 4.8808F, 3.6007F, 0.0F, N), PartPose.offsetAndRotation(11.9858F, -32.2918F, -66.3F, 1.2354F, 0.0F, -0.9425F));
        body.addOrReplaceChild("r896", CubeListBuilder.create()
            .texOffs(344, 88).addBox(-21.3F, -2.4404F, 0.0F, 42.6F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(12.4653F, -31.9434F, -43.3F, 0.6283F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r897", CubeListBuilder.create()
            .texOffs(264, 58).addBox(-22.0F, -2.4404F, 0.0F, 44.0F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(12.4653F, -31.9434F, 0.0F, 0.6283F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r898", CubeListBuilder.create()
            .texOffs(86, 89).addBox(-21.3F, -2.4404F, 0.0F, 42.6F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(12.4653F, -31.9434F, 43.3F, 0.6283F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r899", CubeListBuilder.create()
            .texOffs(364, 145).addBox(-2.4403F, -1.8003F, 0.0F, 4.8808F, 3.6007F, 0.0F, N), PartPose.offsetAndRotation(11.9858F, -32.2918F, 66.3F, -1.9062F, 0.0F, 2.1991F));
        body.addOrReplaceChild("r900", CubeListBuilder.create()
            .texOffs(146, 109).addBox(-2.2526F, -2.0638F, 0.0F, 4.5053F, 4.1276F, 0.0F, N), PartPose.offsetAndRotation(10.148F, -33.627F, 69.2F, -2.5211F, 0.0F, 2.1991F));
        body.addOrReplaceChild("r901", CubeListBuilder.create()
            .texOffs(456, 141).addBox(-2.7733F, -1.3143F, 0.0F, 5.4275F, 3.4015F, 0.0F, N), PartPose.offsetAndRotation(6.792F, -36.0653F, 71.0F, -3.1046F, -0.2355F, -2.6704F));
        body.addOrReplaceChild("r902", CubeListBuilder.create()
            .texOffs(262, 165).addBox(-3.9021F, -0.618F, 0.0F, 6.0F, 1.8541F, 0.0F, N), PartPose.offsetAndRotation(3.1962F, -38.6778F, 71.6F, 0.0F, 0.0F, 0.4712F));
        body.addOrReplaceChild("r903", CubeListBuilder.create()
            .texOffs(274, 165).addBox(-2.0979F, -0.618F, 0.0F, 6.0F, 1.8541F, 0.0F, N), PartPose.offsetAndRotation(2.3222F, -37.8038F, -71.6F, -3.1416F, 0.0F, -2.3562F));
        body.addOrReplaceChild("r904", CubeListBuilder.create()
            .texOffs(467, 141).addBox(-2.6543F, -1.3142F, 0.0F, 5.4275F, 3.4015F, 0.0F, N), PartPose.offsetAndRotation(4.9347F, -34.208F, -71.0F, 0.0369F, -0.2355F, 0.7854F));
        body.addOrReplaceChild("r905", CubeListBuilder.create()
            .texOffs(156, 109).addBox(-2.2527F, -2.0638F, 0.0F, 4.5053F, 4.1276F, 0.0F, N), PartPose.offsetAndRotation(7.373F, -30.852F, -69.2F, 0.6205F, 0.0F, -0.6283F));
        body.addOrReplaceChild("r906", CubeListBuilder.create()
            .texOffs(374, 145).addBox(-2.4403F, -1.8003F, 0.0F, 4.8808F, 3.6007F, 0.0F, N), PartPose.offsetAndRotation(8.7082F, -29.0142F, -66.3F, 1.2354F, 0.0F, -0.6283F));
        body.addOrReplaceChild("r907", CubeListBuilder.create()
            .texOffs(0, 91).addBox(-21.3F, -2.4404F, 0.0F, 42.6F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(9.0566F, -28.5347F, -43.3F, 0.9425F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r908", CubeListBuilder.create()
            .texOffs(352, 58).addBox(-22.0F, -2.4404F, 0.0F, 44.0F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(9.0566F, -28.5347F, 0.0F, 0.9425F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r909", CubeListBuilder.create()
            .texOffs(172, 91).addBox(-21.3F, -2.4404F, 0.0F, 42.6F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(9.0566F, -28.5347F, 43.3F, 0.9425F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r910", CubeListBuilder.create()
            .texOffs(384, 145).addBox(-2.4403F, -1.8003F, 0.0F, 4.8808F, 3.6007F, 0.0F, N), PartPose.offsetAndRotation(8.7082F, -29.0142F, 66.3F, -1.9062F, 0.0F, 2.5133F));
        body.addOrReplaceChild("r911", CubeListBuilder.create()
            .texOffs(0, 111).addBox(-2.2527F, -2.0638F, 0.0F, 4.5053F, 4.1276F, 0.0F, N), PartPose.offsetAndRotation(7.373F, -30.852F, 69.2F, -2.5211F, 0.0F, 2.5133F));
        body.addOrReplaceChild("r912", CubeListBuilder.create()
            .texOffs(478, 141).addBox(-2.7733F, -1.3142F, 0.0F, 5.4275F, 3.4015F, 0.0F, N), PartPose.offsetAndRotation(4.9347F, -34.208F, 71.0F, -3.1046F, -0.2355F, -2.3562F));
        body.addOrReplaceChild("r913", CubeListBuilder.create()
            .texOffs(286, 165).addBox(-3.9021F, -0.618F, 0.0F, 6.0F, 1.8541F, 0.0F, N), PartPose.offsetAndRotation(2.3222F, -37.8038F, 71.6F, 0.0F, 0.0F, 0.7854F));
        body.addOrReplaceChild("r914", CubeListBuilder.create()
            .texOffs(298, 165).addBox(-2.0978F, -0.618F, 0.0F, 6.0F, 1.8541F, 0.0F, N), PartPose.offsetAndRotation(1.2208F, -37.2426F, -71.6F, -3.1416F, 0.0F, -2.042F));
        body.addOrReplaceChild("r915", CubeListBuilder.create()
            .texOffs(489, 141).addBox(-2.6543F, -1.3143F, 0.0F, 5.4275F, 3.4015F, 0.0F, N), PartPose.offsetAndRotation(2.5943F, -33.0155F, -71.0F, 0.0369F, -0.2355F, 1.0996F));
        body.addOrReplaceChild("r916", CubeListBuilder.create()
            .texOffs(10, 111).addBox(-2.2527F, -2.0638F, 0.0F, 4.5053F, 4.1276F, 0.0F, N), PartPose.offsetAndRotation(3.8762F, -29.0703F, -69.2F, 0.6205F, 0.0F, -0.3142F));
        body.addOrReplaceChild("r917", CubeListBuilder.create()
            .texOffs(394, 145).addBox(-2.4404F, -1.8003F, 0.0F, 4.8808F, 3.6007F, 0.0F, N), PartPose.offsetAndRotation(4.5782F, -26.9098F, -66.3F, 1.2354F, 0.0F, -0.3142F));
        body.addOrReplaceChild("r918", CubeListBuilder.create()
            .texOffs(258, 93).addBox(-21.3F, -2.4404F, 0.0F, 42.6F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(4.7613F, -26.3462F, -43.3F, 1.885F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r919", CubeListBuilder.create()
            .texOffs(88, 59).addBox(-22.0F, -2.4404F, 0.0F, 44.0F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(4.7613F, -26.3462F, 0.0F, 1.885F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r920", CubeListBuilder.create()
            .texOffs(344, 93).addBox(-21.3F, -2.4404F, 0.0F, 42.6F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(4.7613F, -26.3462F, 43.3F, 1.885F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r921", CubeListBuilder.create()
            .texOffs(404, 145).addBox(-2.4404F, -1.8003F, 0.0F, 4.8808F, 3.6007F, 0.0F, N), PartPose.offsetAndRotation(4.5782F, -26.9098F, 66.3F, -1.9062F, 0.0F, 2.8274F));
        body.addOrReplaceChild("r922", CubeListBuilder.create()
            .texOffs(20, 111).addBox(-2.2527F, -2.0638F, 0.0F, 4.5053F, 4.1276F, 0.0F, N), PartPose.offsetAndRotation(3.8762F, -29.0703F, 69.2F, -2.5211F, 0.0F, 2.8274F));
        body.addOrReplaceChild("r923", CubeListBuilder.create()
            .texOffs(500, 141).addBox(-2.7733F, -1.3143F, 0.0F, 5.4275F, 3.4015F, 0.0F, N), PartPose.offsetAndRotation(2.5943F, -33.0155F, 71.0F, -3.1046F, -0.2355F, -2.042F));
        body.addOrReplaceChild("r924", CubeListBuilder.create()
            .texOffs(310, 165).addBox(-3.9021F, -0.618F, 0.0F, 6.0F, 1.8541F, 0.0F, N), PartPose.offsetAndRotation(1.2208F, -37.2426F, 71.6F, 0.0F, 0.0F, 1.0996F));
        body.addOrReplaceChild("r925", CubeListBuilder.create()
            .texOffs(322, 165).addBox(-3.9021F, -0.6181F, 0.0F, 6.0F, 1.8541F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -37.0492F, -71.6F, -3.1416F, 0.0F, 1.7279F));
        body.addOrReplaceChild("r926", CubeListBuilder.create()
            .texOffs(102, 142).addBox(-2.6543F, -1.3143F, 0.0F, 5.4275F, 3.4015F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -32.6046F, -71.0F, 0.0369F, -0.2355F, 1.4137F));
        body.addOrReplaceChild("r927", CubeListBuilder.create()
            .texOffs(30, 111).addBox(-2.2527F, -2.0638F, 0.0F, 4.5053F, 4.1276F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -28.4564F, -69.2F, 0.6205F, 0.0F, 0.0F));
        body.addOrReplaceChild("r928", CubeListBuilder.create()
            .texOffs(414, 145).addBox(-2.4404F, -1.8003F, 0.0F, 4.8808F, 3.6007F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -26.1847F, -66.3F, 1.2354F, 0.0F, 0.0F));
        body.addOrReplaceChild("r929", CubeListBuilder.create()
            .texOffs(86, 94).addBox(-21.3F, -2.4403F, 0.0F, 42.6F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -25.5921F, -43.3F, 1.5708F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r930", CubeListBuilder.create()
            .texOffs(0, 61).addBox(-22.0F, -2.4403F, 0.0F, 44.0F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -25.5921F, 0.0F, 1.5708F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r931", CubeListBuilder.create()
            .texOffs(0, 96).addBox(-21.3F, -2.4403F, 0.0F, 42.6F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -25.5921F, 43.3F, 1.5708F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r932", CubeListBuilder.create()
            .texOffs(424, 145).addBox(-2.4404F, -1.8003F, 0.0F, 4.8808F, 3.6007F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -26.1847F, 66.3F, 1.9062F, 0.0F, 0.0F));
        body.addOrReplaceChild("r933", CubeListBuilder.create()
            .texOffs(40, 111).addBox(-2.2527F, -2.0638F, 0.0F, 4.5053F, 4.1276F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -28.4564F, 69.2F, -2.5211F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r934", CubeListBuilder.create()
            .texOffs(113, 142).addBox(-2.7733F, -1.3143F, 0.0F, 5.4275F, 3.4015F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -32.6046F, 71.0F, -3.1046F, -0.2355F, -1.7279F));
        body.addOrReplaceChild("r935", CubeListBuilder.create()
            .texOffs(334, 165).addBox(-2.0979F, -0.6181F, 0.0F, 6.0F, 1.8541F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -37.0492F, 71.6F, 0.0F, 0.0F, -1.4137F));
    }

    private static void body2(PartDefinition root) {
        PartDefinition body = root.getChild("body");
        body.addOrReplaceChild("r936", CubeListBuilder.create()
            .texOffs(346, 165).addBox(-3.9022F, -0.618F, 0.0F, 6.0F, 1.8541F, 0.0F, N), PartPose.offsetAndRotation(-1.2208F, -37.2426F, -71.6F, -3.1416F, 0.0F, 2.042F));
        body.addOrReplaceChild("r937", CubeListBuilder.create()
            .texOffs(124, 142).addBox(-2.7733F, -1.3143F, 0.0F, 5.4275F, 3.4015F, 0.0F, N), PartPose.offsetAndRotation(-2.5943F, -33.0155F, -71.0F, 0.0369F, 0.2355F, -1.0996F));
        body.addOrReplaceChild("r938", CubeListBuilder.create()
            .texOffs(50, 111).addBox(-2.2527F, -2.0638F, 0.0F, 4.5053F, 4.1276F, 0.0F, N), PartPose.offsetAndRotation(-3.8762F, -29.0703F, -69.2F, 0.6205F, 0.0F, 0.3142F));
        body.addOrReplaceChild("r939", CubeListBuilder.create()
            .texOffs(434, 145).addBox(-2.4404F, -1.8003F, 0.0F, 4.8808F, 3.6007F, 0.0F, N), PartPose.offsetAndRotation(-4.5782F, -26.9098F, -66.3F, 1.2354F, 0.0F, 0.3142F));
        body.addOrReplaceChild("r940", CubeListBuilder.create()
            .texOffs(172, 96).addBox(-21.3F, -2.4404F, 0.0F, 42.6F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(-4.7613F, -26.3462F, -43.3F, 1.2566F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r941", CubeListBuilder.create()
            .texOffs(176, 61).addBox(-22.0F, -2.4404F, 0.0F, 44.0F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(-4.7613F, -26.3462F, 0.0F, 1.2566F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r942", CubeListBuilder.create()
            .texOffs(258, 98).addBox(-21.3F, -2.4404F, 0.0F, 42.6F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(-4.7613F, -26.3462F, 43.3F, 1.2566F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r943", CubeListBuilder.create()
            .texOffs(444, 145).addBox(-2.4404F, -1.8003F, 0.0F, 4.8808F, 3.6007F, 0.0F, N), PartPose.offsetAndRotation(-4.5782F, -26.9098F, 66.3F, -1.9062F, 0.0F, -2.8274F));
        body.addOrReplaceChild("r944", CubeListBuilder.create()
            .texOffs(60, 111).addBox(-2.2527F, -2.0638F, 0.0F, 4.5053F, 4.1276F, 0.0F, N), PartPose.offsetAndRotation(-3.8762F, -29.0703F, 69.2F, -2.5211F, 0.0F, -2.8274F));
        body.addOrReplaceChild("r945", CubeListBuilder.create()
            .texOffs(135, 142).addBox(-2.6543F, -1.3143F, 0.0F, 5.4275F, 3.4015F, 0.0F, N), PartPose.offsetAndRotation(-2.5943F, -33.0155F, 71.0F, -3.1046F, 0.2355F, 2.042F));
        body.addOrReplaceChild("r946", CubeListBuilder.create()
            .texOffs(358, 165).addBox(-2.0979F, -0.618F, 0.0F, 6.0F, 1.8541F, 0.0F, N), PartPose.offsetAndRotation(-1.2208F, -37.2426F, 71.6F, 0.0F, 0.0F, -1.0996F));
        body.addOrReplaceChild("r947", CubeListBuilder.create()
            .texOffs(370, 165).addBox(-3.9021F, -0.618F, 0.0F, 6.0F, 1.8541F, 0.0F, N), PartPose.offsetAndRotation(-2.3222F, -37.8038F, -71.6F, -3.1416F, 0.0F, 2.3562F));
        body.addOrReplaceChild("r948", CubeListBuilder.create()
            .texOffs(146, 142).addBox(-2.7732F, -1.3142F, 0.0F, 5.4275F, 3.4015F, 0.0F, N), PartPose.offsetAndRotation(-4.9347F, -34.208F, -71.0F, 0.0369F, 0.2355F, -0.7854F));
        body.addOrReplaceChild("r949", CubeListBuilder.create()
            .texOffs(70, 111).addBox(-2.2526F, -2.0638F, 0.0F, 4.5053F, 4.1276F, 0.0F, N), PartPose.offsetAndRotation(-7.373F, -30.852F, -69.2F, 0.6205F, 0.0F, 0.6283F));
        body.addOrReplaceChild("r950", CubeListBuilder.create()
            .texOffs(454, 145).addBox(-2.4404F, -1.8003F, 0.0F, 4.8808F, 3.6007F, 0.0F, N), PartPose.offsetAndRotation(-8.7082F, -29.0142F, -66.3F, 1.2354F, 0.0F, 0.6283F));
        body.addOrReplaceChild("r951", CubeListBuilder.create()
            .texOffs(344, 98).addBox(-21.3F, -2.4404F, 0.0F, 42.6F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(-9.0566F, -28.5347F, -43.3F, 0.9425F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r952", CubeListBuilder.create()
            .texOffs(264, 63).addBox(-22.0F, -2.4404F, 0.0F, 44.0F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(-9.0566F, -28.5347F, 0.0F, 0.9425F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r953", CubeListBuilder.create()
            .texOffs(86, 99).addBox(-21.3F, -2.4404F, 0.0F, 42.6F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(-9.0566F, -28.5347F, 43.3F, 0.9425F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r954", CubeListBuilder.create()
            .texOffs(464, 145).addBox(-2.4404F, -1.8003F, 0.0F, 4.8808F, 3.6007F, 0.0F, N), PartPose.offsetAndRotation(-8.7082F, -29.0142F, 66.3F, -1.9062F, 0.0F, -2.5133F));
        body.addOrReplaceChild("r955", CubeListBuilder.create()
            .texOffs(166, 111).addBox(-2.2526F, -2.0638F, 0.0F, 4.5053F, 4.1276F, 0.0F, N), PartPose.offsetAndRotation(-7.373F, -30.852F, 69.2F, -2.5211F, 0.0F, -2.5133F));
        body.addOrReplaceChild("r956", CubeListBuilder.create()
            .texOffs(157, 142).addBox(-2.6542F, -1.3142F, 0.0F, 5.4275F, 3.4015F, 0.0F, N), PartPose.offsetAndRotation(-4.9347F, -34.208F, 71.0F, -3.1046F, 0.2355F, 2.3562F));
        body.addOrReplaceChild("r957", CubeListBuilder.create()
            .texOffs(382, 165).addBox(-2.0979F, -0.618F, 0.0F, 6.0F, 1.8541F, 0.0F, N), PartPose.offsetAndRotation(-2.3222F, -37.8038F, 71.6F, 0.0F, 0.0F, -0.7854F));
        body.addOrReplaceChild("r958", CubeListBuilder.create()
            .texOffs(394, 165).addBox(-3.9021F, -0.618F, 0.0F, 6.0F, 1.8541F, 0.0F, N), PartPose.offsetAndRotation(-3.1962F, -38.6778F, -71.6F, -3.1416F, 0.0F, 2.6704F));
        body.addOrReplaceChild("r959", CubeListBuilder.create()
            .texOffs(168, 142).addBox(-2.7732F, -1.3143F, 0.0F, 5.4275F, 3.4015F, 0.0F, N), PartPose.offsetAndRotation(-6.792F, -36.0653F, -71.0F, 0.0369F, 0.2355F, -0.4712F));
        body.addOrReplaceChild("r960", CubeListBuilder.create()
            .texOffs(176, 111).addBox(-2.2527F, -2.0638F, 0.0F, 4.5053F, 4.1276F, 0.0F, N), PartPose.offsetAndRotation(-10.148F, -33.627F, -69.2F, 0.6205F, 0.0F, 0.9425F));
        body.addOrReplaceChild("r961", CubeListBuilder.create()
            .texOffs(474, 145).addBox(-2.4404F, -1.8003F, 0.0F, 4.8808F, 3.6007F, 0.0F, N), PartPose.offsetAndRotation(-11.9858F, -32.2918F, -66.3F, 1.2354F, 0.0F, 0.9425F));
        body.addOrReplaceChild("r962", CubeListBuilder.create()
            .texOffs(0, 101).addBox(-21.3F, -2.4404F, 0.0F, 42.6F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(-12.4653F, -31.9434F, -43.3F, 0.6283F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r963", CubeListBuilder.create()
            .texOffs(352, 63).addBox(-22.0F, -2.4404F, 0.0F, 44.0F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(-12.4653F, -31.9434F, 0.0F, 0.6283F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r964", CubeListBuilder.create()
            .texOffs(172, 101).addBox(-21.3F, -2.4404F, 0.0F, 42.6F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(-12.4653F, -31.9434F, 43.3F, 0.6283F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r965", CubeListBuilder.create()
            .texOffs(484, 145).addBox(-2.4404F, -1.8003F, 0.0F, 4.8808F, 3.6007F, 0.0F, N), PartPose.offsetAndRotation(-11.9858F, -32.2918F, 66.3F, -1.9062F, 0.0F, -2.1991F));
        body.addOrReplaceChild("r966", CubeListBuilder.create()
            .texOffs(186, 111).addBox(-2.2527F, -2.0638F, 0.0F, 4.5053F, 4.1276F, 0.0F, N), PartPose.offsetAndRotation(-10.148F, -33.627F, 69.2F, -2.5211F, 0.0F, -2.1991F));
        body.addOrReplaceChild("r967", CubeListBuilder.create()
            .texOffs(179, 142).addBox(-2.6543F, -1.3143F, 0.0F, 5.4275F, 3.4015F, 0.0F, N), PartPose.offsetAndRotation(-6.792F, -36.0653F, 71.0F, -3.1046F, 0.2355F, 2.6704F));
        body.addOrReplaceChild("r968", CubeListBuilder.create()
            .texOffs(406, 165).addBox(-2.0979F, -0.618F, 0.0F, 6.0F, 1.8541F, 0.0F, N), PartPose.offsetAndRotation(-3.1962F, -38.6778F, 71.6F, 0.0F, 0.0F, -0.4712F));
        body.addOrReplaceChild("r969", CubeListBuilder.create()
            .texOffs(418, 165).addBox(-3.9021F, -0.618F, 0.0F, 6.0F, 1.8541F, 0.0F, N), PartPose.offsetAndRotation(-3.7574F, -39.7792F, -71.6F, -3.1416F, 0.0F, 2.9845F));
        body.addOrReplaceChild("r970", CubeListBuilder.create()
            .texOffs(190, 142).addBox(-2.7732F, -1.3142F, 0.0F, 5.4275F, 3.4015F, 0.0F, N), PartPose.offsetAndRotation(-7.9845F, -38.4057F, -71.0F, 0.0369F, 0.2355F, -0.1571F));
        body.addOrReplaceChild("r971", CubeListBuilder.create()
            .texOffs(196, 111).addBox(-2.3348F, -1.9704F, 0.0F, 4.6016F, 4.4684F, 0.0F, N), PartPose.offsetAndRotation(-11.9297F, -37.1238F, -69.2F, 0.0911F, 0.6147F, -0.1571F));
        body.addOrReplaceChild("r972", CubeListBuilder.create()
            .texOffs(494, 145).addBox(-2.4404F, -1.8003F, 0.0F, 4.8808F, 3.6007F, 0.0F, N), PartPose.offsetAndRotation(-14.0902F, -36.4218F, -66.3F, 1.2354F, 0.0F, 1.2566F));
        body.addOrReplaceChild("r973", CubeListBuilder.create()
            .texOffs(258, 103).addBox(-21.3F, -2.4404F, 0.0F, 42.6F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(-14.6538F, -36.2387F, -43.3F, 0.3142F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r974", CubeListBuilder.create()
            .texOffs(88, 64).addBox(-22.0F, -2.4404F, 0.0F, 44.0F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(-14.6538F, -36.2387F, 0.0F, 0.3142F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r975", CubeListBuilder.create()
            .texOffs(344, 103).addBox(-21.3F, -2.4404F, 0.0F, 42.6F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(-14.6538F, -36.2387F, 43.3F, 0.3142F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r976", CubeListBuilder.create()
            .texOffs(100, 146).addBox(-2.4404F, -1.8003F, 0.0F, 4.8808F, 3.6007F, 0.0F, N), PartPose.offsetAndRotation(-14.0902F, -36.4218F, 66.3F, -1.9062F, 0.0F, -1.885F));
        body.addOrReplaceChild("r977", CubeListBuilder.create()
            .texOffs(206, 111).addBox(-2.2668F, -1.9704F, 0.0F, 4.6016F, 4.4684F, 0.0F, N), PartPose.offsetAndRotation(-11.9297F, -37.1238F, 69.2F, -3.0505F, 0.6147F, 2.9845F));
        body.addOrReplaceChild("r978", CubeListBuilder.create()
            .texOffs(201, 142).addBox(-2.6542F, -1.3142F, 0.0F, 5.4275F, 3.4015F, 0.0F, N), PartPose.offsetAndRotation(-7.9845F, -38.4057F, 71.0F, -3.1046F, 0.2355F, 2.9845F));
        body.addOrReplaceChild("r979", CubeListBuilder.create()
            .texOffs(430, 165).addBox(-2.0979F, -0.618F, 0.0F, 6.0F, 1.8541F, 0.0F, N), PartPose.offsetAndRotation(-3.7574F, -39.7792F, 71.6F, 0.0F, 0.0F, -0.1571F));
        body.addOrReplaceChild("r980", CubeListBuilder.create()
            .texOffs(442, 165).addBox(-3.9021F, -0.618F, 0.0F, 6.0F, 1.8541F, 0.0F, N), PartPose.offsetAndRotation(-3.9508F, -41.0F, -71.6F, -3.1416F, 0.0F, -2.9845F));
        body.addOrReplaceChild("r981", CubeListBuilder.create()
            .texOffs(212, 142).addBox(-2.7732F, -2.0873F, 0.0F, 5.4275F, 3.4015F, 0.0F, N), PartPose.offsetAndRotation(-8.3954F, -41.0F, -71.0F, -0.0369F, 0.2355F, -0.1571F));
        body.addOrReplaceChild("r982", CubeListBuilder.create()
            .texOffs(216, 111).addBox(-2.3348F, -1.9704F, 0.0F, 4.6016F, 4.4684F, 0.0F, N), PartPose.offsetAndRotation(-12.5436F, -41.0F, -69.2F, 0.0911F, 0.6147F, 0.1571F));
        body.addOrReplaceChild("r983", CubeListBuilder.create()
            .texOffs(110, 146).addBox(-2.4404F, -1.8003F, 0.0F, 4.8808F, 3.6007F, 0.0F, N), PartPose.offsetAndRotation(-14.8153F, -41.0F, -66.3F, 1.2354F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r984", CubeListBuilder.create()
            .texOffs(86, 104).addBox(-21.3F, -2.4404F, 0.0F, 42.6F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(-15.4079F, -41.0F, -43.3F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r985", CubeListBuilder.create()
            .texOffs(0, 66).addBox(-22.0F, -2.4404F, 0.0F, 44.0F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(-15.4079F, -41.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r986", CubeListBuilder.create()
            .texOffs(0, 106).addBox(-21.3F, -2.4404F, 0.0F, 42.6F, 4.8808F, 0.0F, N), PartPose.offsetAndRotation(-15.4079F, -41.0F, 43.3F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r987", CubeListBuilder.create()
            .texOffs(120, 146).addBox(-2.4404F, -1.8003F, 0.0F, 4.8808F, 3.6007F, 0.0F, N), PartPose.offsetAndRotation(-14.8153F, -41.0F, 66.3F, -1.9062F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r988", CubeListBuilder.create()
            .texOffs(226, 113).addBox(-2.2668F, -1.9704F, 0.0F, 4.6016F, 4.4684F, 0.0F, N), PartPose.offsetAndRotation(-12.5436F, -41.0F, 69.2F, -3.0505F, 0.6147F, -2.9845F));
        body.addOrReplaceChild("r989", CubeListBuilder.create()
            .texOffs(223, 142).addBox(-2.6542F, -2.0873F, 0.0F, 5.4275F, 3.4015F, 0.0F, N), PartPose.offsetAndRotation(-8.3954F, -41.0F, 71.0F, 3.1046F, 0.2355F, 2.9845F));
        body.addOrReplaceChild("r990", CubeListBuilder.create()
            .texOffs(454, 165).addBox(-2.0978F, -0.618F, 0.0F, 6.0F, 1.8541F, 0.0F, N), PartPose.offsetAndRotation(-3.9508F, -41.0F, 71.6F, 0.0F, 0.0F, 0.1571F));
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition lights_detail = lights.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(46, 167).addBox(11.05F, -23.95F, -71.95F, 1.9F, 1.0F, 0.45F, NWEDU)
            .texOffs(51, 167).addBox(-12.95F, -23.95F, -71.95F, 1.9F, 1.0F, 0.45F, NWEDU)
            .texOffs(198, 146).addBox(13.5667F, -22.4F, 72.0F, 1.2667F, 3.0F, 0.52F, SWEDU)
            .texOffs(202, 146).addBox(12.1F, -22.4F, 72.0F, 1.2667F, 3.0F, 0.52F, SWEDU)
            .texOffs(206, 146).addBox(-13.3667F, -22.4F, 72.0F, 1.2667F, 3.0F, 0.52F, SWEDU)
            .texOffs(210, 146).addBox(-14.8333F, -22.4F, 72.0F, 1.2667F, 3.0F, 0.52F, SWEDU), PartPose.ZERO);
        lights_detail.addOrReplaceChild("r991", CubeListBuilder.create()
            .texOffs(0, 167).addBox(-61.2F, -23.4F, -13.9F, 2.4F, 1.4F, 0.6F, CubeDeformation.NONE)
            .texOffs(6, 167).addBox(56.8F, -23.4F, -13.9F, 2.4F, 1.4F, 0.6F, CubeDeformation.NONE)
            .texOffs(12, 167).addBox(-61.2F, -23.4F, 13.3F, 2.4F, 1.4F, 0.6F, CubeDeformation.NONE)
            .texOffs(18, 167).addBox(56.8F, -23.4F, 13.3F, 2.4F, 1.4F, 0.6F, NSWED)
            .texOffs(24, 167).addBox(23.3F, -27.6F, -17.4F, 2.4F, 1.4F, 0.6F, CubeDeformation.NONE)
            .texOffs(30, 167).addBox(23.3F, -27.6F, 16.8F, 2.4F, 1.4F, 0.6F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
    }

    private static void signalL(PartDefinition root) {
        PartDefinition signal_l = root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(80, 111).addBox(14.9033F, -22.53F, 71.87F, 1.5267F, 3.26F, 0.78F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        signal_l.addOrReplaceChild("r992", CubeListBuilder.create()
            .texOffs(346, 152).addBox(23.17F, -27.73F, -17.53F, 2.66F, 1.66F, 0.86F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
    }

    private static void signalR(PartDefinition root) {
        PartDefinition signal_r = root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(333, 113).addBox(-16.43F, -22.53F, 71.87F, 1.5267F, 3.26F, 0.78F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        signal_r.addOrReplaceChild("r993", CubeListBuilder.create()
            .texOffs(354, 152).addBox(23.17F, -27.73F, 16.67F, 2.66F, 1.66F, 0.86F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
    }
}
