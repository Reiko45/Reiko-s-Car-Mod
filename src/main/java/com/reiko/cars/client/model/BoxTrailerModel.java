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
 * Box Trailer: the same model as {@code blockbench/box_trailer.bbmodel}. Both are written, with the texture
 * {@code textures/entity/trailer/box_trailer.png}, by {@code tools/models/build.py box_trailer}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link TrailerModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class BoxTrailerModel {
    private static final Set<Direction> D = EnumSet.of(Direction.DOWN);
    private static final Set<Direction> N = EnumSet.of(Direction.NORTH);
    private static final Set<Direction> NDU = EnumSet.of(Direction.NORTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NS = EnumSet.of(Direction.NORTH, Direction.SOUTH);
    private static final Set<Direction> NSDU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NSE = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.EAST);
    private static final Set<Direction> NSEDU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NSU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.UP);
    private static final Set<Direction> NSW = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST);
    private static final Set<Direction> NSWD = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.DOWN);
    private static final Set<Direction> NSWDU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NSWE = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> NSWED = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NSWEU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> NSWU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.UP);
    private static final Set<Direction> NWDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWEDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SDU = EnumSet.of(Direction.SOUTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SEDU = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWE = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> SWED = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> SWEDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWEU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP);

    private BoxTrailerModel() {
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
        return LayerDefinition.create(mesh, 512, 256);
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(498, 82).addBox(11.7F, -19.0F, -38.3F, 2.6F, 14.0F, 2.6F, NSWEU)
            .texOffs(463, 160).addBox(12.1F, -5.4F, -37.9F, 1.8F, 4.2F, 1.8F, NSWE)
            .texOffs(485, 150).addBox(8.2F, -13.2F, 35.7F, 2.4F, 3.8F, 2.6F, CubeDeformation.NONE)
            .texOffs(495, 150).addBox(8.2F, -13.2F, 49.7F, 2.4F, 3.8F, 2.6F, CubeDeformation.NONE)
            .texOffs(246, 153).addBox(8.2F, -13.2F, 63.7F, 2.4F, 3.8F, 2.6F, CubeDeformation.NONE)
            .texOffs(212, 143).addBox(9.8F, -14.4F, 67.2F, 8.0F, 12.4F, 0.5F, NSWEU)
            .texOffs(480, 101).addBox(10.0F, -22.0F, 70.0F, 2.0F, 14.6F, 1.6F, NSWEU)
            .texOffs(498, 99).addBox(-14.3F, -19.0F, -38.3F, 2.6F, 14.0F, 2.6F, NSWEU)
            .texOffs(471, 160).addBox(-13.9F, -5.4F, -37.9F, 1.8F, 4.2F, 1.8F, NSWE)
            .texOffs(256, 153).addBox(-10.6F, -13.2F, 35.7F, 2.4F, 3.8F, 2.6F, CubeDeformation.NONE)
            .texOffs(266, 153).addBox(-10.6F, -13.2F, 49.7F, 2.4F, 3.8F, 2.6F, CubeDeformation.NONE)
            .texOffs(276, 153).addBox(-10.6F, -13.2F, 63.7F, 2.4F, 3.8F, 2.6F, CubeDeformation.NONE)
            .texOffs(229, 143).addBox(-17.8F, -14.4F, 67.2F, 8.0F, 12.4F, 0.5F, NSWEU)
            .texOffs(488, 101).addBox(-12.0F, -22.0F, 70.0F, 2.0F, 14.6F, 1.6F, NSWEU)
            .texOffs(395, 172).addBox(-7.8F, -17.6F, -40.0F, 15.6F, 3.0F, 1.0F, NSU)
            .texOffs(429, 172).addBox(-7.8F, -17.6F, -25.0F, 15.6F, 3.0F, 1.0F, NSU)
            .texOffs(463, 172).addBox(-7.8F, -17.6F, -10.0F, 15.6F, 3.0F, 1.0F, NSU)
            .texOffs(38, 174).addBox(-7.8F, -17.6F, 5.0F, 15.6F, 3.0F, 1.0F, NSU)
            .texOffs(72, 174).addBox(-7.8F, -17.6F, 20.0F, 15.6F, 3.0F, 1.0F, NSU)
            .texOffs(106, 174).addBox(-7.8F, -17.6F, 35.0F, 15.6F, 3.0F, 1.0F, NSU)
            .texOffs(140, 174).addBox(0.0F, -8.2F, 70.4F, 15.2F, 2.2F, 1.5F, NSEDU)
            .texOffs(281, 174).addBox(-15.2F, -8.2F, 70.4F, 15.2F, 2.2F, 1.5F, NSWDU)
            .texOffs(498, 188).addBox(3.5F, -11.1F, 39.4F, 3.0F, 3.0F, 0.0F, N)
            .texOffs(498, 188).addBox(-6.5F, -11.1F, 39.4F, 3.0F, 3.0F, 0.0F, N)
            .texOffs(498, 188).addBox(3.5F, -11.1F, 53.4F, 3.0F, 3.0F, 0.0F, N)
            .texOffs(498, 188).addBox(-6.5F, -11.1F, 53.4F, 3.0F, 3.0F, 0.0F, N)
            .texOffs(404, 186).addBox(0.0F, -60.8F, -72.4F, 17.2F, 1.2F, 1.6F, NSEDU)
            .texOffs(442, 186).addBox(-17.2F, -60.8F, -72.4F, 17.2F, 1.2F, 1.6F, NSWDU)
            .texOffs(321, 162).addBox(-5.6F, -29.6F, -72.3F, 11.2F, 4.2F, 0.25F, NWEDU)
            .texOffs(504, 188).addBox(2.8F, -28.4F, -72.8F, 2.0F, 2.0F, 0.55F, NWEDU)
            .texOffs(164, 189).addBox(-4.8F, -28.4F, -72.8F, 2.0F, 2.0F, 0.55F, NWEDU)
            .texOffs(101, 187).addBox(-1.3F, -28.6F, -72.8F, 2.6F, 2.4F, 0.55F, NWEDU)
            .texOffs(497, 157).addBox(-13.4F, -31.0F, -72.9F, 4.0F, 5.0F, 0.9F, NWEDU)
            .texOffs(295, 41).addBox(15.8F, -42.0F, 71.0F, 1.8F, 18.0F, 1.6F, NSWEU)
            .texOffs(295, 61).addBox(15.8F, -59.8F, 71.0F, 1.8F, 17.8F, 1.6F, NSWED)
            .texOffs(302, 65).addBox(-17.6F, -42.0F, 71.0F, 1.8F, 18.0F, 1.6F, NSWE)
            .texOffs(309, 65).addBox(-17.6F, -59.8F, 71.0F, 1.8F, 17.8F, 1.6F, NSWE)
            .texOffs(357, 170).addBox(0.0F, -60.6F, 71.0F, 17.4F, 2.2F, 1.6F, NSEDU)
            .texOffs(0, 171).addBox(-17.4F, -60.6F, 71.0F, 17.4F, 2.2F, 1.6F, NSWDU)
            .texOffs(59, 165).addBox(0.0F, -25.2F, 71.0F, 17.4F, 3.2F, 1.6F, SEDU)
            .texOffs(97, 165).addBox(-17.4F, -25.2F, 71.0F, 17.4F, 3.2F, 1.6F, SWDU)
            .texOffs(479, 163).addBox(11.75F, -22.85F, 71.9F, 4.9F, 3.3F, 0.7F, NSWEU)
            .texOffs(491, 163).addBox(-16.65F, -22.85F, 71.9F, 4.9F, 3.3F, 0.7F, NSWEU), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(384, 154).addBox(-46.0F, -18.4F, -8.35F, 28.75F, 5.0F, 0.7F, NSW)
            .texOffs(286, 156).addBox(-17.25F, -18.4F, -8.35F, 28.75F, 5.0F, 0.7F, NS)
            .texOffs(144, 160).addBox(11.5F, -18.4F, -8.35F, 28.75F, 5.0F, 0.7F, NS)
            .texOffs(203, 160).addBox(40.25F, -18.4F, -8.35F, 28.75F, 5.0F, 0.7F, NSE)
            .texOffs(345, 160).addBox(-46.0F, -18.4F, 7.65F, 28.75F, 5.0F, 0.7F, NSW)
            .texOffs(404, 160).addBox(-17.25F, -18.4F, 7.65F, 28.75F, 5.0F, 0.7F, NS)
            .texOffs(262, 162).addBox(11.5F, -18.4F, 7.65F, 28.75F, 5.0F, 0.7F, NS)
            .texOffs(0, 165).addBox(40.25F, -18.4F, 7.65F, 28.75F, 5.0F, 0.7F, NSE)
            .texOffs(135, 166).addBox(-72.0F, -25.0F, -17.5F, 36.0F, 3.0F, 0.9F, NSWDU)
            .texOffs(344, 166).addBox(-36.0F, -25.0F, -17.5F, 36.0F, 3.0F, 0.9F, NDU)
            .texOffs(209, 168).addBox(0.0F, -25.0F, -17.5F, 35.75F, 3.0F, 0.9F, NDU)
            .texOffs(418, 168).addBox(35.75F, -25.0F, -17.5F, 36.05F, 3.0F, 0.9F, NDU)
            .texOffs(46, 178).addBox(-72.0F, -60.2F, -17.5F, 36.0F, 1.6F, 0.9F, NSWDU)
            .texOffs(120, 178).addBox(-36.0F, -60.2F, -17.5F, 36.0F, 1.6F, 0.9F, NSDU)
            .texOffs(280, 178).addBox(0.0F, -60.2F, -17.5F, 35.75F, 1.6F, 0.9F, NSDU)
            .texOffs(194, 180).addBox(35.75F, -60.2F, -17.5F, 36.05F, 1.6F, 0.9F, NSDU)
            .texOffs(59, 170).addBox(-72.0F, -25.0F, 16.6F, 36.0F, 3.0F, 0.9F, SWDU)
            .texOffs(133, 170).addBox(-36.0F, -25.0F, 16.6F, 36.0F, 3.0F, 0.9F, SDU)
            .texOffs(283, 170).addBox(0.0F, -25.0F, 16.6F, 35.75F, 3.0F, 0.9F, SDU)
            .texOffs(207, 172).addBox(35.75F, -25.0F, 16.6F, 36.05F, 3.0F, 0.9F, SEDU)
            .texOffs(354, 180).addBox(-72.0F, -60.2F, 16.6F, 36.0F, 1.6F, 0.9F, NSWDU)
            .texOffs(428, 180).addBox(-36.0F, -60.2F, 16.6F, 36.0F, 1.6F, 0.9F, NSDU)
            .texOffs(46, 181).addBox(0.0F, -60.2F, 16.6F, 35.75F, 1.6F, 0.9F, NSDU)
            .texOffs(120, 181).addBox(35.75F, -60.2F, 16.6F, 36.05F, 1.6F, 0.9F, NSEDU)
            .texOffs(292, 187).addBox(-61.45F, -21.85F, -17.6F, 2.9F, 1.9F, 0.4F, CubeDeformation.NONE)
            .texOffs(299, 187).addBox(-21.45F, -21.85F, -17.6F, 2.9F, 1.9F, 0.4F, CubeDeformation.NONE)
            .texOffs(306, 187).addBox(18.55F, -21.85F, -17.6F, 2.9F, 1.9F, 0.4F, CubeDeformation.NONE)
            .texOffs(313, 187).addBox(-61.45F, -21.85F, 17.2F, 2.9F, 1.9F, 0.4F, CubeDeformation.NONE)
            .texOffs(0, 188).addBox(-21.45F, -21.85F, 17.2F, 2.9F, 1.9F, 0.4F, CubeDeformation.NONE)
            .texOffs(7, 188).addBox(18.55F, -21.85F, 17.2F, 2.9F, 1.9F, 0.4F, CubeDeformation.NONE)
            .texOffs(14, 188).addBox(64.55F, -21.85F, -17.6F, 2.9F, 1.9F, 0.4F, CubeDeformation.NONE)
            .texOffs(21, 188).addBox(64.55F, -21.85F, 17.2F, 2.9F, 1.9F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(459, 0).addBox(6.4F, 17.25F, -13.5F, 3.2F, 28.75F, 0.7F, NSWEU)
            .texOffs(467, 0).addBox(6.4F, -11.5F, -13.5F, 3.2F, 28.75F, 0.7F, SWE)
            .texOffs(475, 0).addBox(6.4F, -40.25F, -13.5F, 3.2F, 28.75F, 0.7F, NSWE)
            .texOffs(483, 0).addBox(6.4F, -69.0F, -13.5F, 3.2F, 28.75F, 0.7F, NSWED)
            .texOffs(491, 0).addBox(6.4F, 17.25F, -19.0F, 3.2F, 28.75F, 0.7F, SWE)
            .texOffs(499, 0).addBox(6.4F, -11.5F, -19.0F, 3.2F, 28.75F, 0.7F, SWE)
            .texOffs(459, 30).addBox(6.4F, -40.25F, -19.0F, 3.2F, 28.75F, 0.7F, SWE)
            .texOffs(467, 30).addBox(6.4F, -69.0F, -19.0F, 3.2F, 28.75F, 0.7F, SWED)
            .texOffs(463, 154).addBox(10.7F, 34.7F, -1.0F, 4.6F, 4.6F, 1.0F, CubeDeformation.NONE)
            .texOffs(497, 171).addBox(11.9F, 35.9F, -1.9F, 2.2F, 2.2F, 1.0F, NWEDU)
            .texOffs(192, 143).addBox(8.5F, -50.4F, -9.6F, 1.8F, 12.8F, 0.6F, CubeDeformation.NONE)
            .texOffs(129, 144).addBox(8.5F, -48.7F, -10.3F, 1.8F, 9.4F, 0.6F, CubeDeformation.NONE)
            .texOffs(505, 150).addBox(8.5F, -47.0F, -11.0F, 1.8F, 6.0F, 0.6F, CubeDeformation.NONE)
            .texOffs(197, 143).addBox(8.5F, -64.4F, -9.6F, 1.8F, 12.8F, 0.6F, CubeDeformation.NONE)
            .texOffs(134, 144).addBox(8.5F, -62.7F, -10.3F, 1.8F, 9.4F, 0.6F, CubeDeformation.NONE)
            .texOffs(129, 154).addBox(8.5F, -61.0F, -11.0F, 1.8F, 6.0F, 0.6F, CubeDeformation.NONE)
            .texOffs(475, 30).addBox(-9.6F, 17.25F, -13.5F, 3.2F, 28.75F, 0.7F, NSWEU)
            .texOffs(483, 30).addBox(-9.6F, -11.5F, -13.5F, 3.2F, 28.75F, 0.7F, NSWE)
            .texOffs(491, 30).addBox(-9.6F, -40.25F, -13.5F, 3.2F, 28.75F, 0.7F, NSWE)
            .texOffs(499, 30).addBox(-9.6F, -69.0F, -13.5F, 3.2F, 28.75F, 0.7F, NSWED)
            .texOffs(155, 41).addBox(-9.6F, 17.25F, -19.0F, 3.2F, 28.75F, 0.7F, SWE)
            .texOffs(163, 41).addBox(-9.6F, -11.5F, -19.0F, 3.2F, 28.75F, 0.7F, SWE)
            .texOffs(171, 41).addBox(-9.6F, -40.25F, -19.0F, 3.2F, 28.75F, 0.7F, SWE)
            .texOffs(179, 41).addBox(-9.6F, -69.0F, -19.0F, 3.2F, 28.75F, 0.7F, SWED)
            .texOffs(485, 157).addBox(-15.3F, 34.7F, -1.0F, 4.6F, 4.6F, 1.0F, CubeDeformation.NONE)
            .texOffs(504, 171).addBox(-14.1F, 35.9F, -1.9F, 2.2F, 2.2F, 1.0F, NWEDU)
            .texOffs(202, 143).addBox(-10.3F, -50.4F, -9.6F, 1.8F, 12.8F, 0.6F, CubeDeformation.NONE)
            .texOffs(139, 144).addBox(-10.3F, -48.7F, -10.3F, 1.8F, 9.4F, 0.6F, CubeDeformation.NONE)
            .texOffs(134, 154).addBox(-10.3F, -47.0F, -11.0F, 1.8F, 6.0F, 0.6F, CubeDeformation.NONE)
            .texOffs(207, 143).addBox(-10.3F, -64.4F, -9.6F, 1.8F, 12.8F, 0.6F, CubeDeformation.NONE)
            .texOffs(480, 150).addBox(-10.3F, -62.7F, -10.3F, 1.8F, 9.4F, 0.6F, CubeDeformation.NONE)
            .texOffs(139, 154).addBox(-10.3F, -61.0F, -11.0F, 1.8F, 6.0F, 0.6F, CubeDeformation.NONE)
            .texOffs(459, 60).addBox(-12.0F, 45.0F, -19.0F, 24.0F, 21.0F, 1.0F, SWEDU)
            .texOffs(0, 0).addBox(-16.4F, 36.0F, -23.8F, 32.8F, 35.8F, 4.8F, SWEU)
            .texOffs(76, 0).addBox(-16.4F, 0.0F, -23.8F, 32.8F, 36.0F, 4.8F, SWE)
            .texOffs(152, 0).addBox(-16.4F, -35.75F, -23.8F, 32.8F, 35.75F, 4.8F, SWE)
            .texOffs(228, 0).addBox(-16.4F, -71.6F, -23.8F, 32.8F, 35.85F, 4.8F, SWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(28, 188).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -15.6F, -56.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(34, 188).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -16.4F, -56.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(508, 195).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-16.2F, -8.6F, -37.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(20, 196).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-17.8F, -8.6F, -37.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(215, 189).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(9.9F, -8.0F, 44.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(220, 189).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-9.9F, -8.0F, 44.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(225, 189).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(9.9F, -8.0F, 58.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(230, 189).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-9.9F, -8.0F, 58.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(498, 188).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(5.0F, -9.6F, 41.8F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(498, 188).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-5.0F, -9.6F, 41.8F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(498, 188).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(5.0F, -9.6F, 55.8F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(498, 188).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-5.0F, -9.6F, 55.8F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(174, 174).addBox(-6.4F, -1.8F, -0.5849F, 12.8F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 30.0F, -2.8274F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(315, 174).addBox(-6.4F, -1.8F, -0.5849F, 12.8F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 30.0F, -2.1991F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(344, 174).addBox(-6.4F, -1.8F, -0.5849F, 12.8F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 30.0F, -1.5708F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(0, 175).addBox(-6.4F, -1.8F, -0.5849F, 12.8F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 30.0F, -0.9425F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(203, 176).addBox(-6.4F, -1.8F, -0.5849F, 12.8F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 30.0F, -0.3142F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(232, 176).addBox(-6.4F, -1.8F, -0.5849F, 12.8F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 30.0F, 0.3142F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(373, 176).addBox(-6.4F, -1.8F, -0.5849F, 12.8F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 30.0F, 0.9425F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(402, 176).addBox(-6.4F, -1.8F, -0.5849F, 12.8F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 30.0F, 1.5708F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(431, 176).addBox(-6.4F, -1.8F, -0.5849F, 12.8F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 30.0F, 2.1991F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(460, 176).addBox(-6.4F, -1.8F, -0.5849F, 12.8F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 30.0F, 2.8274F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(503, 163).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(6.4F, -11.0F, 30.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(503, 167).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-6.4F, -11.0F, 30.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(0, 145).addBox(-33.25F, -4.45F, 0.0F, 64.0F, 9.4F, 0.06F, NS), PartPose.offsetAndRotation(16.6F, -14.55F, 3.25F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(0, 155).addBox(-30.75F, -4.45F, 0.0F, 64.0F, 9.4F, 0.06F, NS), PartPose.offsetAndRotation(-16.6F, -14.55F, 3.25F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(304, 34).addBox(-38.6F, -15.5F, 0.0F, 77.2F, 31.0F, 0.0F, N), PartPose.offsetAndRotation(17.1F, -42.5F, -32.2F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(187, 41).addBox(-27.0F, -11.8F, 0.0F, 54.0F, 23.6F, 0.0F, N), PartPose.offsetAndRotation(17.1F, -42.8F, 38.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(0, 41).addBox(-38.6F, -15.5F, 0.0F, 77.2F, 31.0F, 0.0F, N), PartPose.offsetAndRotation(-17.1F, -42.5F, -32.2F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(187, 65).addBox(-27.0F, -11.8F, 0.0F, 54.0F, 23.6F, 0.0F, N), PartPose.offsetAndRotation(-17.1F, -42.8F, 38.0F, 0.0F, 1.5708F, 0.0F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(457, 193).addBox(9.8F, -3.4F, 67.6F, 8.0F, 1.4F, 0.35F, SWEDU)
            .texOffs(480, 183).addBox(9.8F, -15.2F, 66.9F, 8.0F, 1.0F, 1.1F, CubeDeformation.NONE)
            .texOffs(474, 193).addBox(-17.8F, -3.4F, 67.6F, 8.0F, 1.4F, 0.35F, SWEDU)
            .texOffs(210, 186).addBox(-17.8F, -15.2F, 66.9F, 8.0F, 1.0F, 1.1F, CubeDeformation.NONE)
            .texOffs(325, 194).addBox(-16.6F, -12.95F, -37.35F, 2.4F, 0.7F, 0.7F, NSWDU)
            .texOffs(295, 81).addBox(16.2F, -42.0F, -72.4F, 1.4F, 17.0F, 1.4F, NSWEU)
            .texOffs(480, 82).addBox(16.2F, -59.0F, -72.4F, 1.4F, 17.0F, 1.4F, NSWED)
            .texOffs(486, 82).addBox(-17.6F, -42.0F, -72.4F, 1.4F, 17.0F, 1.4F, NSWEU)
            .texOffs(492, 82).addBox(-17.6F, -59.0F, -72.4F, 1.4F, 17.0F, 1.4F, NSWED)
            .texOffs(23, 196).addBox(3.4F, -26.6F, -72.85F, 0.8F, 0.8F, 0.6F, NWEDU)
            .texOffs(26, 196).addBox(-4.2F, -26.6F, -72.85F, 0.8F, 0.8F, 0.6F, NWEDU)
            .texOffs(29, 196).addBox(-12.0F, -30.8F, -73.0F, 1.2F, 0.8F, 0.2F, NWDU)
            .texOffs(392, 195).addBox(13.85F, -58.75F, -72.6F, 2.3F, 1.4F, 0.4F, NWEDU)
            .texOffs(398, 195).addBox(-1.15F, -58.75F, -72.6F, 2.3F, 1.4F, 0.4F, NWEDU)
            .texOffs(404, 195).addBox(-16.15F, -58.75F, -72.6F, 2.3F, 1.4F, 0.4F, NWEDU)
            .texOffs(509, 0).addBox(0.15F, -41.75F, 71.6F, 0.7F, 16.55F, 0.35F, SWE)
            .texOffs(509, 17).addBox(0.15F, -58.2F, 71.6F, 0.7F, 16.45F, 0.35F, SWED)
            .texOffs(108, 187).addBox(3.3F, -26.0F, 71.6F, 1.8F, 1.2F, 1.4F, SWEDU)
            .texOffs(115, 187).addBox(3.3F, -33.6F, 71.6F, 1.8F, 1.2F, 1.4F, SWEDU)
            .texOffs(122, 187).addBox(3.3F, -46.6F, 71.6F, 1.8F, 1.2F, 1.4F, SWEDU)
            .texOffs(129, 187).addBox(3.3F, -58.2F, 71.6F, 1.8F, 1.2F, 1.4F, SWEDU)
            .texOffs(504, 191).addBox(0.8F, -37.4F, 72.7F, 3.4F, 1.0F, 0.5F, SWEDU)
            .texOffs(497, 175).addBox(0.3F, -38.0F, 71.6F, 1.0F, 2.2F, 1.4F, SWEDU)
            .texOffs(136, 187).addBox(10.7F, -26.0F, 71.6F, 1.8F, 1.2F, 1.4F, SWEDU)
            .texOffs(143, 187).addBox(10.7F, -33.6F, 71.6F, 1.8F, 1.2F, 1.4F, SWEDU)
            .texOffs(150, 187).addBox(10.7F, -46.6F, 71.6F, 1.8F, 1.2F, 1.4F, SWEDU)
            .texOffs(157, 187).addBox(10.7F, -58.2F, 71.6F, 1.8F, 1.2F, 1.4F, SWEDU)
            .texOffs(504, 193).addBox(8.2F, -37.4F, 72.7F, 3.4F, 1.0F, 0.5F, SWEDU)
            .texOffs(502, 175).addBox(7.7F, -38.0F, 71.6F, 1.0F, 2.2F, 1.4F, SWEDU)
            .texOffs(502, 179).addBox(14.0F, -28.7F, 71.8F, 3.4F, 1.4F, 1.1F, SWEDU)
            .texOffs(502, 182).addBox(14.0F, -37.7F, 71.8F, 3.4F, 1.4F, 1.1F, SWEDU)
            .texOffs(499, 185).addBox(14.0F, -46.7F, 71.8F, 3.4F, 1.4F, 1.1F, SWEDU)
            .texOffs(480, 186).addBox(14.0F, -55.7F, 71.8F, 3.4F, 1.4F, 1.1F, SWEDU)
            .texOffs(131, 192).addBox(1.0F, -27.0F, 71.6F, 14.6F, 1.0F, 0.25F, SWEDU)
            .texOffs(509, 34).addBox(-0.85F, -41.75F, 71.6F, 0.7F, 16.55F, 0.35F, SWE)
            .texOffs(509, 51).addBox(-0.85F, -58.2F, 71.6F, 0.7F, 16.45F, 0.35F, SWED)
            .texOffs(236, 187).addBox(-5.1F, -26.0F, 71.6F, 1.8F, 1.2F, 1.4F, SWEDU)
            .texOffs(243, 187).addBox(-5.1F, -33.6F, 71.6F, 1.8F, 1.2F, 1.4F, SWEDU)
            .texOffs(250, 187).addBox(-5.1F, -46.6F, 71.6F, 1.8F, 1.2F, 1.4F, SWEDU)
            .texOffs(257, 187).addBox(-5.1F, -58.2F, 71.6F, 1.8F, 1.2F, 1.4F, SWEDU)
            .texOffs(309, 194).addBox(-4.2F, -37.4F, 72.7F, 3.4F, 1.0F, 0.5F, SWEDU)
            .texOffs(507, 175).addBox(-1.3F, -38.0F, 71.6F, 1.0F, 2.2F, 1.4F, SWEDU)
            .texOffs(264, 187).addBox(-12.5F, -26.0F, 71.6F, 1.8F, 1.2F, 1.4F, SWEDU)
            .texOffs(271, 187).addBox(-12.5F, -33.6F, 71.6F, 1.8F, 1.2F, 1.4F, SWEDU)
            .texOffs(278, 187).addBox(-12.5F, -46.6F, 71.6F, 1.8F, 1.2F, 1.4F, SWEDU)
            .texOffs(285, 187).addBox(-12.5F, -58.2F, 71.6F, 1.8F, 1.2F, 1.4F, SWEDU)
            .texOffs(317, 194).addBox(-11.6F, -37.4F, 72.7F, 3.4F, 1.0F, 0.5F, SWEDU)
            .texOffs(261, 176).addBox(-8.7F, -38.0F, 71.6F, 1.0F, 2.2F, 1.4F, SWEDU)
            .texOffs(489, 186).addBox(-17.4F, -28.7F, 71.8F, 3.4F, 1.4F, 1.1F, SWEDU)
            .texOffs(42, 187).addBox(-17.4F, -37.7F, 71.8F, 3.4F, 1.4F, 1.1F, SWEDU)
            .texOffs(51, 187).addBox(-17.4F, -46.7F, 71.8F, 3.4F, 1.4F, 1.1F, SWEDU)
            .texOffs(60, 187).addBox(-17.4F, -55.7F, 71.8F, 3.4F, 1.4F, 1.1F, SWEDU)
            .texOffs(161, 192).addBox(-15.6F, -27.0F, 71.6F, 14.6F, 1.0F, 0.25F, SEDU)
            .texOffs(239, 192).addBox(0.0F, -24.4F, 72.5F, 11.4F, 1.2F, 0.25F, SEDU)
            .texOffs(263, 192).addBox(-11.4F, -24.4F, 72.5F, 11.4F, 1.2F, 0.25F, SWDU)
            .texOffs(410, 195).addBox(13.85F, -60.35F, 72.5F, 2.3F, 1.4F, 0.4F, SWEDU)
            .texOffs(416, 195).addBox(1.25F, -60.35F, 72.5F, 2.3F, 1.4F, 0.4F, SWEDU)
            .texOffs(422, 195).addBox(-1.15F, -60.35F, 72.5F, 2.3F, 1.4F, 0.4F, SWEDU)
            .texOffs(428, 195).addBox(-3.55F, -60.35F, 72.5F, 2.3F, 1.4F, 0.4F, SWEDU)
            .texOffs(434, 195).addBox(-16.15F, -60.35F, 72.5F, 2.3F, 1.4F, 0.4F, SWEDU)
            .texOffs(34, 175).addBox(15.0333F, -22.6F, 72.3F, 1.2667F, 2.8F, 0.52F, SWEDU)
            .texOffs(42, 178).addBox(-16.3F, -22.6F, 72.3F, 1.2667F, 2.8F, 0.52F, SWEDU), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(191, 192).addBox(-5.5F, -0.5F, -0.5F, 11.0F, 1.0F, 1.0F, NSWDU), PartPose.offsetAndRotation(10.8F, -10.6F, -31.5F, 0.8685F, 0.9582F, 0.9653F));
        trim_detail.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(69, 192).addBox(-7.0491F, -0.45F, -0.45F, 14.0982F, 0.9F, 0.9F, NSWDU), PartPose.offsetAndRotation(6.0F, -12.3F, -37.0F, 0.0F, 0.0F, 0.5526F));
        trim_detail.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(419, 193).addBox(-4.2059F, -0.45F, -0.45F, 8.4119F, 0.9F, 0.9F, NSWDU), PartPose.offsetAndRotation(9.7F, -11.0F, 67.2F, -0.9521F, -0.8646F, 1.0744F));
        trim_detail.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(215, 192).addBox(-5.5F, -0.5F, -0.5F, 11.0F, 1.0F, 1.0F, NSDU), PartPose.offsetAndRotation(-10.8F, -10.6F, -31.5F, 2.2731F, 0.9582F, 2.1763F));
        trim_detail.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(100, 192).addBox(-7.0491F, -0.45F, -0.45F, 14.0982F, 0.9F, 0.9F, NSWDU), PartPose.offsetAndRotation(-6.0F, -12.3F, -37.0F, -3.1416F, 0.0F, 2.589F));
        trim_detail.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(438, 193).addBox(-4.2059F, -0.45F, -0.45F, 8.4119F, 0.9F, 0.9F, NSWDU), PartPose.offsetAndRotation(-9.7F, -11.0F, 67.2F, -2.1895F, -0.8646F, 2.0672F));
        trim_detail.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(332, 194).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, -1.2566F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(338, 194).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, -0.6283F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(344, 194).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, 0.0F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(350, 195).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, 0.6283F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(356, 195).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, 1.2566F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(362, 195).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, 1.885F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(368, 195).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, 2.5133F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(374, 195).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, 3.1416F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(380, 195).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, -2.5133F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(386, 195).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, -1.885F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(320, 189).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, -1.5708F, 0.3142F, 0.0F));
        trim_detail.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(324, 189).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, -1.5708F, 0.9425F, 0.0F));
        trim_detail.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(328, 189).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, -1.5708F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(332, 189).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, 1.5708F, 0.9425F, 3.1416F));
        trim_detail.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(336, 189).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, 1.5708F, 0.3142F, 3.1416F));
        trim_detail.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(340, 189).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, 1.5708F, -0.3142F, -3.1416F));
        trim_detail.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(344, 189).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, 1.5708F, -0.9425F, -3.1416F));
        trim_detail.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(348, 189).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, -1.5708F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(352, 189).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, -1.5708F, -0.9425F, 0.0F));
        trim_detail.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(356, 189).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, -1.5708F, -0.3142F, 0.0F));
        trim_detail.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(299, 194).addBox(-2.0F, -0.35F, -0.35F, 4.0F, 0.7F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(-16.6F, -10.6F, -37.0F, -1.5708F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(180, 189).addBox(-0.2887F, -0.5F, -0.8F, 0.5774F, 0.5F, 1.6F, D), PartPose.offsetAndRotation(-17.0F, -8.6F, -37.0F, -1.5708F, -1.0472F, 1.5708F));
        trim_detail.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(185, 189).addBox(-0.2887F, -0.5F, -0.8F, 0.5774F, 0.5F, 1.6F, D), PartPose.offsetAndRotation(-17.0F, -8.6F, -37.0F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(190, 189).addBox(-0.2887F, -0.5F, -0.8F, 0.5774F, 0.5F, 1.6F, D), PartPose.offsetAndRotation(-17.0F, -8.6F, -37.0F, -1.5708F, 1.0472F, 1.5708F));
        trim_detail.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(195, 189).addBox(-0.2887F, -0.5F, -0.8F, 0.5774F, 0.5F, 1.6F, D), PartPose.offsetAndRotation(-17.0F, -8.6F, -37.0F, 1.5708F, 1.0472F, -1.5708F));
        trim_detail.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(200, 189).addBox(-0.2887F, -0.5F, -0.8F, 0.5774F, 0.5F, 1.6F, D), PartPose.offsetAndRotation(-17.0F, -8.6F, -37.0F, 1.5708F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(205, 189).addBox(-0.2887F, -0.5F, -0.8F, 0.5774F, 0.5F, 1.6F, D), PartPose.offsetAndRotation(-17.0F, -8.6F, -37.0F, 1.5708F, -1.0472F, -1.5708F));
        trim_detail.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(268, 181).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 44.0F, -2.7489F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(310, 181).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 44.0F, -1.9635F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(0, 182).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 44.0F, -1.1781F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(194, 183).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 44.0F, -0.3927F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(352, 183).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 44.0F, 0.3927F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(394, 183).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 44.0F, 1.1781F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(436, 183).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 44.0F, 1.9635F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(42, 184).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 44.0F, 2.7489F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(84, 184).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 58.0F, -2.7489F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(126, 184).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 58.0F, -1.9635F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(236, 184).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 58.0F, -1.1781F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(278, 184).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 58.0F, -0.3927F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(0, 185).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 58.0F, 0.3927F, 0.0F, -3.1416F));
    }

    private static void trim2(PartDefinition root) {
        PartDefinition trim_detail = root.getChild("trim").getChild("detail");
        trim_detail.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(168, 186).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 58.0F, 1.1781F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(320, 186).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 58.0F, 1.9635F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(362, 186).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 58.0F, 2.7489F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(229, 186).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 40.6F, 0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(229, 186).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 40.6F, 1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(229, 186).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 40.6F, 1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(229, 186).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 40.6F, 2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(229, 186).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 40.6F, -2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(229, 186).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 40.6F, -1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(229, 186).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 40.6F, -1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(229, 186).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 40.6F, -0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(229, 186).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 40.6F, 0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(229, 186).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 40.6F, 1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(229, 186).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 40.6F, 1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(229, 186).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 40.6F, 2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(229, 186).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 40.6F, -2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(229, 186).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 40.6F, -1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(229, 186).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 40.6F, -1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(229, 186).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 40.6F, -0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(229, 186).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 54.6F, 0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(229, 186).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 54.6F, 1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(229, 186).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 54.6F, 1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(229, 186).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 54.6F, 2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(229, 186).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 54.6F, -2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(229, 186).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 54.6F, -1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(229, 186).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 54.6F, -1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(229, 186).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 54.6F, -0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(229, 186).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 54.6F, 0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(229, 186).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 54.6F, 1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(229, 186).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 54.6F, 1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(229, 186).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 54.6F, 2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(229, 186).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 54.6F, -2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(229, 186).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 54.6F, -1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(229, 186).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 54.6F, -1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(229, 186).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 54.6F, -0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(491, 193).addBox(-69.0F, -24.0F, -17.6F, 6.0F, 1.0F, 0.24F, N)
            .texOffs(0, 194).addBox(-57.0F, -24.0F, -17.6F, 6.0F, 1.0F, 0.24F, N)
            .texOffs(13, 194).addBox(-45.0F, -24.0F, -17.6F, 6.0F, 1.0F, 0.24F, N)
            .texOffs(26, 194).addBox(-33.0F, -24.0F, -17.6F, 6.0F, 1.0F, 0.24F, N)
            .texOffs(39, 194).addBox(-21.0F, -24.0F, -17.6F, 6.0F, 1.0F, 0.24F, N)
            .texOffs(52, 194).addBox(-9.0F, -24.0F, -17.6F, 6.0F, 1.0F, 0.24F, N)
            .texOffs(65, 194).addBox(3.0F, -24.0F, -17.6F, 6.0F, 1.0F, 0.24F, N)
            .texOffs(78, 194).addBox(15.0F, -24.0F, -17.6F, 6.0F, 1.0F, 0.24F, N)
            .texOffs(91, 194).addBox(27.0F, -24.0F, -17.6F, 6.0F, 1.0F, 0.24F, N)
            .texOffs(104, 194).addBox(39.0F, -24.0F, -17.6F, 6.0F, 1.0F, 0.24F, N)
            .texOffs(117, 194).addBox(51.0F, -24.0F, -17.6F, 6.0F, 1.0F, 0.24F, N)
            .texOffs(130, 194).addBox(63.0F, -24.0F, -17.6F, 6.0F, 1.0F, 0.24F, N)
            .texOffs(143, 194).addBox(-69.0F, -24.0F, 17.4F, 6.0F, 1.0F, 0.24F, SWEDU)
            .texOffs(156, 194).addBox(-57.0F, -24.0F, 17.4F, 6.0F, 1.0F, 0.24F, SWEDU)
            .texOffs(169, 194).addBox(-45.0F, -24.0F, 17.4F, 6.0F, 1.0F, 0.24F, SWEDU)
            .texOffs(182, 194).addBox(-33.0F, -24.0F, 17.4F, 6.0F, 1.0F, 0.24F, SWEDU)
            .texOffs(195, 194).addBox(-21.0F, -24.0F, 17.4F, 6.0F, 1.0F, 0.24F, SWEDU)
            .texOffs(208, 194).addBox(-9.0F, -24.0F, 17.4F, 6.0F, 1.0F, 0.24F, SWEDU)
            .texOffs(221, 194).addBox(3.0F, -24.0F, 17.4F, 6.0F, 1.0F, 0.24F, SWEDU)
            .texOffs(234, 194).addBox(15.0F, -24.0F, 17.4F, 6.0F, 1.0F, 0.24F, SWEDU)
            .texOffs(247, 194).addBox(27.0F, -24.0F, 17.4F, 6.0F, 1.0F, 0.24F, SWEDU)
            .texOffs(260, 194).addBox(39.0F, -24.0F, 17.4F, 6.0F, 1.0F, 0.24F, SWEDU)
            .texOffs(273, 194).addBox(51.0F, -24.0F, 17.4F, 6.0F, 1.0F, 0.24F, SWEDU)
            .texOffs(286, 194).addBox(63.0F, -24.0F, 17.4F, 6.0F, 1.0F, 0.24F, SWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(287, 192).addBox(-4.9497F, -0.35F, -0.35F, 9.8995F, 0.7F, 0.7F, NSEDU), PartPose.offsetAndRotation(12.9F, -14.9F, -14.0F, 0.0F, 0.0F, 0.7854F));
        trim_detail.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(309, 192).addBox(-4.9497F, -0.35F, -0.35F, 9.8995F, 0.7F, 0.7F, NSEDU), PartPose.offsetAndRotation(12.9F, -14.9F, 6.0F, 0.0F, 0.0F, 0.7854F));
        trim_detail.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(331, 192).addBox(-4.9497F, -0.35F, -0.35F, 9.8995F, 0.7F, 0.7F, NSEDU), PartPose.offsetAndRotation(12.9F, -14.9F, 24.0F, 0.0F, 0.0F, 0.7854F));
        trim_detail.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(364, 189).addBox(-30.05F, -0.6F, 0.0F, 59.6F, 1.2F, 0.0F, N), PartPose.offsetAndRotation(16.72F, -16.8F, 4.05F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(353, 193).addBox(-4.9497F, -0.35F, -0.35F, 9.8995F, 0.7F, 0.7F, NSEDU), PartPose.offsetAndRotation(-12.9F, -14.9F, -14.0F, -3.1416F, 0.0F, 2.3562F));
        trim_detail.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(375, 193).addBox(-4.9497F, -0.35F, -0.35F, 9.8995F, 0.7F, 0.7F, NSEDU), PartPose.offsetAndRotation(-12.9F, -14.9F, 6.0F, -3.1416F, 0.0F, 2.3562F));
        trim_detail.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(397, 193).addBox(-4.9497F, -0.35F, -0.35F, 9.8995F, 0.7F, 0.7F, NSEDU), PartPose.offsetAndRotation(-12.9F, -14.9F, 24.0F, -3.1416F, 0.0F, 2.3562F));
        trim_detail.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(40, 190).addBox(-29.55F, -0.6F, 0.0F, 59.6F, 1.2F, 0.0F, N), PartPose.offsetAndRotation(-16.72F, -16.8F, 4.05F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(235, 190).addBox(-16.7F, -0.42F, -0.42F, 33.4F, 0.84F, 0.84F, NSWD), PartPose.offsetAndRotation(4.2F, -41.7F, 72.5F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(364, 191).addBox(-16.7F, -0.42F, -0.42F, 33.4F, 0.84F, 0.84F, NSWD), PartPose.offsetAndRotation(11.6F, -41.7F, 72.5F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(433, 191).addBox(-16.7F, -0.42F, -0.42F, 33.4F, 0.84F, 0.84F, NSWD), PartPose.offsetAndRotation(-4.2F, -41.7F, 72.5F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(0, 192).addBox(-16.7F, -0.42F, -0.42F, 33.4F, 0.84F, 0.84F, NSWD), PartPose.offsetAndRotation(-11.6F, -41.7F, 72.5F, -1.5708F, 0.0F, 1.5708F));
    }

    private static void wheelL1(PartDefinition root) {
        PartDefinition wheel_l1 = root.addOrReplaceChild("wheel_l1", CubeListBuilder.create()
            .texOffs(32, 196).addBox(1.75F, -1.9862F, 0.2638F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(32, 196).addBox(1.75F, -1.3375F, 1.1566F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(32, 196).addBox(1.75F, -0.288F, 1.4976F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(32, 196).addBox(1.75F, 0.7615F, 1.1566F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(32, 196).addBox(1.75F, 1.4102F, 0.2638F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(32, 196).addBox(1.75F, 1.4102F, -0.8398F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(32, 196).addBox(1.75F, 0.7615F, -1.7326F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(32, 196).addBox(1.75F, -0.288F, -2.0736F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(32, 196).addBox(1.75F, -1.3375F, -1.7326F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(32, 196).addBox(1.75F, -1.9862F, -0.8398F, 0.356F, 0.576F, 0.576F, NSEDU), PartPose.offset(13.9F, 16.0F, 44.0F));
        wheel_l1.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_l1.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_l1.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_l1.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_l1.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_l1.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_l1.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_l1.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_l1.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_l1.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_l1.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_l1.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_l1.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_l1.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_l1.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_l1.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_l1.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_l1.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_l1.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_l1.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_l1.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_l1.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_l1.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_l1.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_l1.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_l1.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_l1.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_l1.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_l1.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_l1.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_l1.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_l1.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_l1.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_l1.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_l1.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_l1.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_l1.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_l1.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_l1.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_l1.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_l1.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(480, 118).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-0.27F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l1.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(480, 118).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(0.27F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l1.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(480, 118).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(4.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l1.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(480, 134).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-4.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l1.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_l1.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_l1.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_l1.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_l1.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_l1.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_l1.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_l1.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_l1.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_l1.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_l1.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_l1.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_l1.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_l1.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_l1.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_l1.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_l1.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(246, 143).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l1.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(266, 143).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(0.7F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l1.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(210, 189).addBox(43.008F, -8.992F, -15.98F, 1.984F, 1.984F, 0.48F, NWEDU), PartPose.offsetAndRotation(-13.9F, 8.0F, -44.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l1.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(360, 189).addBox(-0.38F, -0.6944F, -0.6944F, 0.4F, 1.3888F, 1.3888F, NSEDU), PartPose.offsetAndRotation(2.08F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelR1(PartDefinition root) {
        PartDefinition wheel_r1 = root.addOrReplaceChild("wheel_r1", CubeListBuilder.create(), PartPose.offset(-13.9F, 16.0F, 44.0F));
        wheel_r1.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_r1.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_r1.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_r1.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_r1.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_r1.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_r1.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_r1.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_r1.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_r1.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_r1.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_r1.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_r1.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_r1.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_r1.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_r1.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_r1.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_r1.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_r1.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_r1.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_r1.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_r1.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_r1.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_r1.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_r1.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_r1.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_r1.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_r1.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_r1.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_r1.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_r1.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_r1.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_r1.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_r1.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_r1.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_r1.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_r1.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_r1.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_r1.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_r1.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_r1.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(480, 118).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(0.27F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r1.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(480, 118).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-0.27F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r1.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(480, 118).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-4.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r1.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(480, 134).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(4.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r1.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_r1.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_r1.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_r1.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_r1.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_r1.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_r1.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_r1.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_r1.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_r1.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_r1.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_r1.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_r1.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_r1.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_r1.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_r1.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_r1.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(246, 143).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r1.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(266, 143).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-0.7F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r1.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(210, 189).addBox(-0.992F, -0.992F, -2.08F, 1.984F, 1.984F, 0.48F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r1.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(360, 189).addBox(-0.38F, -0.6944F, -0.6944F, 0.4F, 1.3888F, 1.3888F, NSEDU), PartPose.offsetAndRotation(-2.08F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
        wheel_r1.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(32, 196).addBox(1.75F, -1.9862F, 0.2638F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(32, 196).addBox(1.75F, -1.3375F, 1.1566F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(32, 196).addBox(1.75F, -0.288F, 1.4976F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(32, 196).addBox(1.75F, 0.7615F, 1.1566F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(32, 196).addBox(1.75F, 1.4102F, 0.2638F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(32, 196).addBox(1.75F, 1.4102F, -0.8398F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(32, 196).addBox(1.75F, 0.7615F, -1.7326F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(32, 196).addBox(1.75F, -0.288F, -2.0736F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(32, 196).addBox(1.75F, -1.3375F, -1.7326F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(32, 196).addBox(1.75F, -1.9862F, -0.8398F, 0.356F, 0.576F, 0.576F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
    }

    private static void wheelL2(PartDefinition root) {
        PartDefinition wheel_l2 = root.addOrReplaceChild("wheel_l2", CubeListBuilder.create()
            .texOffs(32, 196).addBox(1.75F, -1.9862F, 0.2638F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(32, 196).addBox(1.75F, -1.3375F, 1.1566F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(32, 196).addBox(1.75F, -0.288F, 1.4976F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(32, 196).addBox(1.75F, 0.7615F, 1.1566F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(32, 196).addBox(1.75F, 1.4102F, 0.2638F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(32, 196).addBox(1.75F, 1.4102F, -0.8398F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(32, 196).addBox(1.75F, 0.7615F, -1.7326F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(32, 196).addBox(1.75F, -0.288F, -2.0736F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(32, 196).addBox(1.75F, -1.3375F, -1.7326F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(32, 196).addBox(1.75F, -1.9862F, -0.8398F, 0.356F, 0.576F, 0.576F, NSEDU), PartPose.offset(13.9F, 16.0F, 58.0F));
        wheel_l2.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_l2.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_l2.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_l2.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_l2.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_l2.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_l2.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_l2.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_l2.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_l2.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_l2.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_l2.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_l2.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_l2.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_l2.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_l2.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_l2.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_l2.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_l2.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_l2.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_l2.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_l2.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_l2.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_l2.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_l2.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_l2.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_l2.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_l2.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_l2.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_l2.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_l2.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_l2.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_l2.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_l2.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_l2.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_l2.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_l2.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_l2.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_l2.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_l2.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_l2.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(480, 118).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-0.27F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l2.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(480, 118).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(0.27F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l2.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(480, 118).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(4.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l2.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(480, 134).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-4.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l2.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_l2.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_l2.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_l2.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_l2.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_l2.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_l2.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_l2.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_l2.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_l2.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_l2.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_l2.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_l2.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_l2.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_l2.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_l2.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_l2.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(246, 143).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l2.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(266, 143).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(0.7F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l2.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(210, 189).addBox(57.008F, -8.992F, -15.98F, 1.984F, 1.984F, 0.48F, NWEDU), PartPose.offsetAndRotation(-13.9F, 8.0F, -58.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l2.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(360, 189).addBox(-0.38F, -0.6944F, -0.6944F, 0.4F, 1.3888F, 1.3888F, NSEDU), PartPose.offsetAndRotation(2.08F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelR2(PartDefinition root) {
        PartDefinition wheel_r2 = root.addOrReplaceChild("wheel_r2", CubeListBuilder.create(), PartPose.offset(-13.9F, 16.0F, 58.0F));
        wheel_r2.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_r2.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_r2.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_r2.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_r2.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_r2.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_r2.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_r2.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_r2.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_r2.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_r2.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_r2.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_r2.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_r2.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_r2.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_r2.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_r2.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_r2.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_r2.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_r2.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_r2.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_r2.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_r2.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_r2.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_r2.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_r2.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_r2.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_r2.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_r2.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_r2.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_r2.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_r2.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_r2.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_r2.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_r2.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_r2.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_r2.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_r2.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_r2.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_r2.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(135, 161).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_r2.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(480, 118).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(0.27F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r2.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(480, 118).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-0.27F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r2.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(480, 118).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-4.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r2.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(480, 134).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(4.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r2.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_r2.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_r2.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_r2.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_r2.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_r2.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_r2.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_r2.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_r2.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_r2.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_r2.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_r2.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_r2.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_r2.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_r2.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_r2.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(29, 175).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_r2.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(246, 143).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r2.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(266, 143).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-0.7F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r2.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(210, 189).addBox(-0.992F, -0.992F, -2.08F, 1.984F, 1.984F, 0.48F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r2.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(360, 189).addBox(-0.38F, -0.6944F, -0.6944F, 0.4F, 1.3888F, 1.3888F, NSEDU), PartPose.offsetAndRotation(-2.08F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
        wheel_r2.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(32, 196).addBox(1.75F, -1.9862F, 0.2638F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(32, 196).addBox(1.75F, -1.3375F, 1.1566F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(32, 196).addBox(1.75F, -0.288F, 1.4976F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(32, 196).addBox(1.75F, 0.7615F, 1.1566F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(32, 196).addBox(1.75F, 1.4102F, 0.2638F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(32, 196).addBox(1.75F, 1.4102F, -0.8398F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(32, 196).addBox(1.75F, 0.7615F, -1.7326F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(32, 196).addBox(1.75F, -0.288F, -2.0736F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(32, 196).addBox(1.75F, -1.3375F, -1.7326F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(32, 196).addBox(1.75F, -1.9862F, -0.8398F, 0.356F, 0.576F, 0.576F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
    }

    private static void body(PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(316, 65).addBox(-17.0F, -41.8F, -72.0F, 34.0F, 18.2F, 0.0F, N)
            .texOffs(412, 101).addBox(-17.0F, -59.1F, -72.0F, 34.0F, 17.3F, 0.0F, N), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(384, 65).addBox(-11.9667F, -9.1F, 0.0F, 23.9333F, 18.2F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -32.7F, -60.0333F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(0, 72).addBox(-11.9667F, -9.1F, 0.0F, 23.9333F, 18.2F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -32.7F, -60.0333F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(96, 91).addBox(-11.9667F, -8.65F, 0.0F, 23.9333F, 17.3F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -50.45F, -60.0333F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(288, 103).addBox(-11.9667F, -8.65F, 0.0F, 23.9333F, 17.3F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -50.45F, -60.0333F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(48, 72).addBox(-11.9667F, -9.1F, 0.0F, 23.9333F, 18.2F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -32.7F, -36.1F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(96, 72).addBox(-11.9667F, -9.1F, 0.0F, 23.9333F, 18.2F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -32.7F, -36.1F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(336, 103).addBox(-11.9667F, -8.65F, 0.0F, 23.9333F, 17.3F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -50.45F, -36.1F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(144, 108).addBox(-11.9667F, -8.65F, 0.0F, 23.9333F, 17.3F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -50.45F, -36.1F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(432, 82).addBox(-11.9667F, -9.1F, 0.0F, 23.9333F, 18.2F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -32.7F, -12.1667F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r394", CubeListBuilder.create()
            .texOffs(316, 84).addBox(-11.9667F, -9.1F, 0.0F, 23.9333F, 18.2F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -32.7F, -12.1667F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r395", CubeListBuilder.create()
            .texOffs(192, 108).addBox(-11.9667F, -8.65F, 0.0F, 23.9333F, 17.3F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -50.45F, -12.1667F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r396", CubeListBuilder.create()
            .texOffs(240, 108).addBox(-11.9667F, -8.65F, 0.0F, 23.9333F, 17.3F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -50.45F, -12.1667F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r397", CubeListBuilder.create()
            .texOffs(364, 84).addBox(-11.9667F, -9.1F, 0.0F, 23.9333F, 18.2F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -32.7F, 11.7667F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r398", CubeListBuilder.create()
            .texOffs(144, 89).addBox(-11.9667F, -9.1F, 0.0F, 23.9333F, 18.2F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -32.7F, 11.7667F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r399", CubeListBuilder.create()
            .texOffs(96, 109).addBox(-11.9667F, -8.65F, 0.0F, 23.9333F, 17.3F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -50.45F, 11.7667F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r400", CubeListBuilder.create()
            .texOffs(0, 110).addBox(-11.9667F, -8.65F, 0.0F, 23.9333F, 17.3F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -50.45F, 11.7667F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r401", CubeListBuilder.create()
            .texOffs(192, 89).addBox(-11.9667F, -9.1F, 0.0F, 23.9333F, 18.2F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -32.7F, 35.7F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r402", CubeListBuilder.create()
            .texOffs(240, 89).addBox(-11.9667F, -9.1F, 0.0F, 23.9333F, 18.2F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -32.7F, 35.7F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r403", CubeListBuilder.create()
            .texOffs(48, 110).addBox(-11.9667F, -8.65F, 0.0F, 23.9333F, 17.3F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -50.45F, 35.7F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r404", CubeListBuilder.create()
            .texOffs(384, 119).addBox(-11.9667F, -8.65F, 0.0F, 23.9333F, 17.3F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -50.45F, 35.7F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r405", CubeListBuilder.create()
            .texOffs(0, 91).addBox(-11.9667F, -9.1F, 0.0F, 23.9333F, 18.2F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -32.7F, 59.6333F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r406", CubeListBuilder.create()
            .texOffs(48, 91).addBox(-11.9667F, -9.1F, 0.0F, 23.9333F, 18.2F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -32.7F, 59.6333F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r407", CubeListBuilder.create()
            .texOffs(432, 119).addBox(-11.9667F, -8.65F, 0.0F, 23.9333F, 17.3F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -50.45F, 59.6333F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r408", CubeListBuilder.create()
            .texOffs(288, 121).addBox(-11.9667F, -8.65F, 0.0F, 23.9333F, 17.3F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -50.45F, 59.6333F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r409", CubeListBuilder.create()
            .texOffs(336, 121).addBox(-11.9667F, -8.051F, 0.0F, 23.9333F, 16.1019F, 0.0F, N), PartPose.offsetAndRotation(8.05F, -60.125F, -60.0333F, -1.5863F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r410", CubeListBuilder.create()
            .texOffs(144, 126).addBox(-11.9667F, -8.051F, 0.0F, 23.9333F, 16.1019F, 0.0F, N), PartPose.offsetAndRotation(-8.05F, -60.125F, -60.0333F, -1.5553F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r411", CubeListBuilder.create()
            .texOffs(192, 126).addBox(-11.9667F, -8.051F, 0.0F, 23.9333F, 16.1019F, 0.0F, N), PartPose.offsetAndRotation(8.05F, -60.125F, -36.1F, -1.5863F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r412", CubeListBuilder.create()
            .texOffs(240, 126).addBox(-11.9667F, -8.051F, 0.0F, 23.9333F, 16.1019F, 0.0F, N), PartPose.offsetAndRotation(-8.05F, -60.125F, -36.1F, -1.5553F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r413", CubeListBuilder.create()
            .texOffs(96, 127).addBox(-11.9667F, -8.051F, 0.0F, 23.9333F, 16.1019F, 0.0F, N), PartPose.offsetAndRotation(8.05F, -60.125F, -12.1667F, -1.5863F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r414", CubeListBuilder.create()
            .texOffs(0, 128).addBox(-11.9667F, -8.051F, 0.0F, 23.9333F, 16.1019F, 0.0F, N), PartPose.offsetAndRotation(-8.05F, -60.125F, -12.1667F, -1.5553F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r415", CubeListBuilder.create()
            .texOffs(48, 128).addBox(-11.9667F, -8.051F, 0.0F, 23.9333F, 16.1019F, 0.0F, N), PartPose.offsetAndRotation(8.05F, -60.125F, 11.7667F, -1.5863F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r416", CubeListBuilder.create()
            .texOffs(384, 137).addBox(-11.9667F, -8.051F, 0.0F, 23.9333F, 16.1019F, 0.0F, N), PartPose.offsetAndRotation(-8.05F, -60.125F, 11.7667F, -1.5553F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r417", CubeListBuilder.create()
            .texOffs(432, 137).addBox(-11.9667F, -8.051F, 0.0F, 23.9333F, 16.1019F, 0.0F, N), PartPose.offsetAndRotation(8.05F, -60.125F, 35.7F, -1.5863F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r418", CubeListBuilder.create()
            .texOffs(336, 138).addBox(-11.9667F, -8.051F, 0.0F, 23.9333F, 16.1019F, 0.0F, N), PartPose.offsetAndRotation(-8.05F, -60.125F, 35.7F, -1.5553F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r419", CubeListBuilder.create()
            .texOffs(288, 139).addBox(-11.9667F, -8.051F, 0.0F, 23.9333F, 16.1019F, 0.0F, N), PartPose.offsetAndRotation(8.05F, -60.125F, 59.6333F, -1.5863F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r420", CubeListBuilder.create()
            .texOffs(144, 143).addBox(-11.9667F, -8.051F, 0.0F, 23.9333F, 16.1019F, 0.0F, N), PartPose.offsetAndRotation(-8.05F, -60.125F, 59.6333F, -1.5553F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r421", CubeListBuilder.create()
            .texOffs(304, 0).addBox(-16.4F, -16.7F, 0.0F, 32.8F, 33.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -41.7F, 71.6F, 3.1416F, 0.0F, 3.1416F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(34, 196).addBox(-17.0F, -59.685F, -72.0F, 34.0F, 0.585F, 0.0F, N), PartPose.ZERO);
        body_detail.addOrReplaceChild("r422", CubeListBuilder.create()
            .texOffs(34, 197).addBox(-11.9667F, -0.3322F, 0.0F, 23.9333F, 0.6644F, 0.0F, N), PartPose.offsetAndRotation(-16.3925F, -59.8425F, -60.0333F, -1.0769F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r423", CubeListBuilder.create()
            .texOffs(82, 197).addBox(-11.9667F, -0.3322F, 0.0F, 23.9333F, 0.6644F, 0.0F, N), PartPose.offsetAndRotation(16.3925F, -59.8425F, -60.0333F, -1.0769F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r424", CubeListBuilder.create()
            .texOffs(226, 197).addBox(-11.9667F, -0.3322F, 0.0F, 23.9333F, 0.6644F, 0.0F, N), PartPose.offsetAndRotation(-16.3925F, -59.8425F, -36.1F, -1.0769F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r425", CubeListBuilder.create()
            .texOffs(274, 197).addBox(-11.9667F, -0.3322F, 0.0F, 23.9333F, 0.6644F, 0.0F, N), PartPose.offsetAndRotation(16.3925F, -59.8425F, -36.1F, -1.0769F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r426", CubeListBuilder.create()
            .texOffs(418, 197).addBox(-11.9667F, -0.3322F, 0.0F, 23.9333F, 0.6644F, 0.0F, N), PartPose.offsetAndRotation(-16.3925F, -59.8425F, -12.1667F, -1.0769F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r427", CubeListBuilder.create()
            .texOffs(0, 198).addBox(-11.9667F, -0.3322F, 0.0F, 23.9333F, 0.6644F, 0.0F, N), PartPose.offsetAndRotation(16.3925F, -59.8425F, -12.1667F, -1.0769F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r428", CubeListBuilder.create()
            .texOffs(144, 198).addBox(-11.9667F, -0.3322F, 0.0F, 23.9333F, 0.6644F, 0.0F, N), PartPose.offsetAndRotation(-16.3925F, -59.8425F, 11.7667F, -1.0769F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r429", CubeListBuilder.create()
            .texOffs(192, 198).addBox(-11.9667F, -0.3322F, 0.0F, 23.9333F, 0.6644F, 0.0F, N), PartPose.offsetAndRotation(16.3925F, -59.8425F, 11.7667F, -1.0769F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r430", CubeListBuilder.create()
            .texOffs(336, 198).addBox(-11.9667F, -0.3322F, 0.0F, 23.9333F, 0.6644F, 0.0F, N), PartPose.offsetAndRotation(-16.3925F, -59.8425F, 35.7F, -1.0769F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r431", CubeListBuilder.create()
            .texOffs(384, 198).addBox(-11.9667F, -0.3322F, 0.0F, 23.9333F, 0.6644F, 0.0F, N), PartPose.offsetAndRotation(16.3925F, -59.8425F, 35.7F, -1.0769F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r432", CubeListBuilder.create()
            .texOffs(48, 199).addBox(-11.9667F, -0.3322F, 0.0F, 23.9333F, 0.6644F, 0.0F, N), PartPose.offsetAndRotation(-16.3925F, -59.8425F, 59.6333F, -1.0769F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r433", CubeListBuilder.create()
            .texOffs(96, 199).addBox(-11.9667F, -0.3322F, 0.0F, 23.9333F, 0.6644F, 0.0F, N), PartPose.offsetAndRotation(16.3925F, -59.8425F, 59.6333F, -1.0769F, -1.5708F, 0.0F));
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition lights_detail = lights.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(488, 195).addBox(14.05F, -58.55F, -72.85F, 1.9F, 1.0F, 0.45F, NWEDU)
            .texOffs(493, 195).addBox(-0.95F, -58.55F, -72.85F, 1.9F, 1.0F, 0.45F, NWEDU)
            .texOffs(498, 195).addBox(-15.95F, -58.55F, -72.85F, 1.9F, 1.0F, 0.45F, NWEDU)
            .texOffs(503, 195).addBox(14.05F, -60.15F, 72.7F, 1.9F, 1.0F, 0.45F, SWEDU)
            .texOffs(0, 196).addBox(1.45F, -60.15F, 72.7F, 1.9F, 1.0F, 0.45F, SWEDU)
            .texOffs(5, 196).addBox(-0.95F, -60.15F, 72.7F, 1.9F, 1.0F, 0.45F, SWEDU)
            .texOffs(10, 196).addBox(-3.35F, -60.15F, 72.7F, 1.9F, 1.0F, 0.45F, SWEDU)
            .texOffs(15, 196).addBox(-15.95F, -60.15F, 72.7F, 1.9F, 1.0F, 0.45F, SWEDU)
            .texOffs(276, 176).addBox(13.5667F, -22.6F, 72.3F, 1.2667F, 2.8F, 0.52F, SWEDU)
            .texOffs(489, 176).addBox(12.1F, -22.6F, 72.3F, 1.2667F, 2.8F, 0.52F, SWEDU)
            .texOffs(493, 176).addBox(-13.3667F, -22.6F, 72.3F, 1.2667F, 2.8F, 0.52F, SWEDU)
            .texOffs(38, 178).addBox(-14.8333F, -22.6F, 72.3F, 1.2667F, 2.8F, 0.52F, SWEDU), PartPose.ZERO);
        lights_detail.addOrReplaceChild("r434", CubeListBuilder.create()
            .texOffs(440, 195).addBox(-61.2F, -21.6F, -17.7F, 2.4F, 1.4F, 0.6F, CubeDeformation.NONE)
            .texOffs(446, 195).addBox(-21.2F, -21.6F, -17.7F, 2.4F, 1.4F, 0.6F, CubeDeformation.NONE)
            .texOffs(452, 195).addBox(18.8F, -21.6F, -17.7F, 2.4F, 1.4F, 0.6F, CubeDeformation.NONE)
            .texOffs(458, 195).addBox(-61.2F, -21.6F, 17.1F, 2.4F, 1.4F, 0.6F, NSWEU)
            .texOffs(464, 195).addBox(-21.2F, -21.6F, 17.1F, 2.4F, 1.4F, 0.6F, NSWEU)
            .texOffs(470, 195).addBox(18.8F, -21.6F, 17.1F, 2.4F, 1.4F, 0.6F, NSWEU)
            .texOffs(476, 195).addBox(64.8F, -21.6F, -17.7F, 2.4F, 1.4F, 0.6F, CubeDeformation.NONE)
            .texOffs(482, 195).addBox(64.8F, -21.6F, 17.1F, 2.4F, 1.4F, 0.6F, NSWEU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
    }

    private static void signalL(PartDefinition root) {
        PartDefinition signal_l = root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(266, 176).addBox(14.9033F, -22.73F, 72.17F, 1.5267F, 3.06F, 0.78F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        signal_l.addOrReplaceChild("r435", CubeListBuilder.create()
            .texOffs(69, 187).addBox(-21.33F, -21.73F, -17.83F, 2.66F, 1.66F, 0.86F, CubeDeformation.NONE)
            .texOffs(77, 187).addBox(18.67F, -21.73F, -17.83F, 2.66F, 1.66F, 0.86F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
    }

    private static void signalR(PartDefinition root) {
        PartDefinition signal_r = root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(271, 176).addBox(-16.43F, -22.73F, 72.17F, 1.5267F, 3.06F, 0.78F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        signal_r.addOrReplaceChild("r436", CubeListBuilder.create()
            .texOffs(85, 187).addBox(-21.33F, -21.73F, 16.97F, 2.66F, 1.66F, 0.86F, CubeDeformation.NONE)
            .texOffs(93, 187).addBox(18.67F, -21.73F, 16.97F, 2.66F, 1.66F, 0.86F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
    }
}
