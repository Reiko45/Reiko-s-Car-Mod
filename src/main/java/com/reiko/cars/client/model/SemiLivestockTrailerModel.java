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
 * Semi Livestock Trailer: the same model as {@code blockbench/semi_livestock_trailer.bbmodel}. Both are written, with the texture
 * {@code textures/entity/trailer/semi_livestock_trailer.png}, by {@code tools/models/build.py semi_livestock_trailer}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link TrailerModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class SemiLivestockTrailerModel {
    private static final Set<Direction> D = EnumSet.of(Direction.DOWN);
    private static final Set<Direction> N = EnumSet.of(Direction.NORTH);
    private static final Set<Direction> NDU = EnumSet.of(Direction.NORTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NEDU = EnumSet.of(Direction.NORTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NEU = EnumSet.of(Direction.NORTH, Direction.EAST, Direction.UP);
    private static final Set<Direction> NS = EnumSet.of(Direction.NORTH, Direction.SOUTH);
    private static final Set<Direction> NSD = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.DOWN);
    private static final Set<Direction> NSE = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.EAST);
    private static final Set<Direction> NSEDU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NSU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.UP);
    private static final Set<Direction> NSW = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST);
    private static final Set<Direction> NSWDU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NSWE = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> NSWED = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NSWEU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> NSWU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.UP);
    private static final Set<Direction> NWDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWEDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.UP);
    private static final Set<Direction> SDU = EnumSet.of(Direction.SOUTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SE = EnumSet.of(Direction.SOUTH, Direction.EAST);
    private static final Set<Direction> SEDU = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SW = EnumSet.of(Direction.SOUTH, Direction.WEST);
    private static final Set<Direction> SWDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWE = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> SWED = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> SWEDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWEU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP);

    private SemiLivestockTrailerModel() {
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
        ramp(root);
        return LayerDefinition.create(mesh, 512, 256);
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(359, 156).addBox(11.7F, -19.0F, -38.3F, 2.6F, 14.0F, 2.6F, NSWEU)
            .texOffs(347, 196).addBox(12.1F, -5.4F, -37.9F, 1.8F, 4.2F, 1.8F, NSWE)
            .texOffs(264, 179).addBox(8.2F, -13.2F, 35.7F, 2.4F, 3.8F, 2.6F, CubeDeformation.NONE)
            .texOffs(274, 179).addBox(8.2F, -13.2F, 49.7F, 2.4F, 3.8F, 2.6F, CubeDeformation.NONE)
            .texOffs(378, 183).addBox(8.2F, -13.2F, 63.7F, 2.4F, 3.8F, 2.6F, CubeDeformation.NONE)
            .texOffs(491, 172).addBox(9.8F, -14.4F, 67.2F, 8.0F, 12.4F, 0.5F, NSWEU)
            .texOffs(381, 156).addBox(10.0F, -22.0F, 70.0F, 2.0F, 14.6F, 1.6F, NSWEU)
            .texOffs(370, 156).addBox(-14.3F, -19.0F, -38.3F, 2.6F, 14.0F, 2.6F, NSWEU)
            .texOffs(355, 196).addBox(-13.9F, -5.4F, -37.9F, 1.8F, 4.2F, 1.8F, NSWE)
            .texOffs(470, 185).addBox(-10.6F, -13.2F, 35.7F, 2.4F, 3.8F, 2.6F, CubeDeformation.NONE)
            .texOffs(480, 185).addBox(-10.6F, -13.2F, 49.7F, 2.4F, 3.8F, 2.6F, CubeDeformation.NONE)
            .texOffs(490, 185).addBox(-10.6F, -13.2F, 63.7F, 2.4F, 3.8F, 2.6F, CubeDeformation.NONE)
            .texOffs(361, 173).addBox(-17.8F, -14.4F, 67.2F, 8.0F, 12.4F, 0.5F, NSWEU)
            .texOffs(389, 156).addBox(-12.0F, -22.0F, 70.0F, 2.0F, 14.6F, 1.6F, NSWEU)
            .texOffs(180, 212).addBox(-7.8F, -17.6F, -40.0F, 15.6F, 3.0F, 1.0F, NSU)
            .texOffs(214, 212).addBox(-7.8F, -17.6F, -25.0F, 15.6F, 3.0F, 1.0F, NSU)
            .texOffs(248, 212).addBox(-7.8F, -17.6F, -10.0F, 15.6F, 3.0F, 1.0F, NSU)
            .texOffs(282, 212).addBox(-7.8F, -17.6F, 5.0F, 15.6F, 3.0F, 1.0F, NSU)
            .texOffs(316, 212).addBox(-7.8F, -17.6F, 20.0F, 15.6F, 3.0F, 1.0F, NSU)
            .texOffs(350, 212).addBox(-7.8F, -17.6F, 35.0F, 15.6F, 3.0F, 1.0F, NSU)
            .texOffs(384, 212).addBox(0.0F, -8.2F, 70.4F, 15.2F, 2.2F, 1.5F, NSEDU)
            .texOffs(418, 212).addBox(-15.2F, -8.2F, 70.4F, 15.2F, 2.2F, 1.5F, NSWDU)
            .texOffs(232, 226).addBox(3.5F, -11.1F, 39.4F, 3.0F, 3.0F, 0.0F, N)
            .texOffs(232, 226).addBox(-6.5F, -11.1F, 39.4F, 3.0F, 3.0F, 0.0F, N)
            .texOffs(232, 226).addBox(3.5F, -11.1F, 53.4F, 3.0F, 3.0F, 0.0F, N)
            .texOffs(232, 226).addBox(-6.5F, -11.1F, 53.4F, 3.0F, 3.0F, 0.0F, N)
            .texOffs(490, 159).addBox(4.0F, -54.0F, -72.4F, 9.6F, 12.0F, 0.6F, NWEDU)
            .texOffs(470, 172).addBox(-13.6F, -54.0F, -72.4F, 9.6F, 12.0F, 0.6F, NWEDU)
            .texOffs(0, 204).addBox(-5.6F, -29.6F, -72.3F, 11.2F, 4.2F, 0.25F, NWEDU)
            .texOffs(238, 226).addBox(2.8F, -28.4F, -72.8F, 2.0F, 2.0F, 0.55F, NWEDU)
            .texOffs(244, 226).addBox(-4.8F, -28.4F, -72.8F, 2.0F, 2.0F, 0.55F, NWEDU)
            .texOffs(157, 226).addBox(-1.3F, -28.6F, -72.8F, 2.6F, 2.4F, 0.55F, NWEDU)
            .texOffs(104, 212).addBox(0.0F, -24.0F, 70.6F, 17.2F, 2.2F, 1.8F, SEDU)
            .texOffs(142, 212).addBox(-17.2F, -24.0F, 70.6F, 17.2F, 2.2F, 1.8F, NSWDU)
            .texOffs(232, 216).addBox(11.75F, -21.65F, 71.9F, 4.9F, 2.9F, 0.7F, CubeDeformation.NONE)
            .texOffs(244, 216).addBox(-16.65F, -21.65F, 71.9F, 4.9F, 2.9F, 0.7F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(393, 186).addBox(-46.0F, -18.4F, -8.35F, 28.75F, 5.0F, 0.7F, NSW)
            .texOffs(269, 187).addBox(-17.25F, -18.4F, -8.35F, 28.75F, 5.0F, 0.7F, NS)
            .texOffs(328, 190).addBox(11.5F, -18.4F, -8.35F, 28.75F, 5.0F, 0.7F, NS)
            .texOffs(387, 192).addBox(40.25F, -18.4F, -8.35F, 28.75F, 5.0F, 0.7F, NSE)
            .texOffs(446, 192).addBox(-46.0F, -18.4F, 7.65F, 28.75F, 5.0F, 0.7F, NSW)
            .texOffs(146, 193).addBox(-17.25F, -18.4F, 7.65F, 28.75F, 5.0F, 0.7F, NS)
            .texOffs(205, 193).addBox(11.5F, -18.4F, 7.65F, 28.75F, 5.0F, 0.7F, NS)
            .texOffs(264, 193).addBox(40.25F, -18.4F, 7.65F, 28.75F, 5.0F, 0.7F, NSE)
            .texOffs(31, 204).addBox(-72.0F, -25.0F, -17.6F, 35.75F, 3.0F, 1.0F, NSWDU)
            .texOffs(105, 204).addBox(-36.25F, -25.0F, -17.6F, 35.75F, 3.0F, 1.0F, NDU)
            .texOffs(179, 204).addBox(-0.5F, -25.0F, -17.6F, 35.75F, 3.0F, 1.0F, NDU)
            .texOffs(31, 208).addBox(35.25F, -25.0F, -17.6F, 35.75F, 3.0F, 1.0F, NEDU)
            .texOffs(309, 219).addBox(-72.0F, -60.2F, -17.6F, 35.75F, 1.6F, 1.0F, NWDU)
            .texOffs(383, 219).addBox(-36.25F, -60.2F, -17.6F, 35.75F, 1.6F, 1.0F, NDU)
            .texOffs(0, 220).addBox(-0.5F, -60.2F, -17.6F, 35.75F, 1.6F, 1.0F, NDU)
            .texOffs(74, 220).addBox(35.25F, -60.2F, -17.6F, 35.75F, 1.6F, 1.0F, NEDU)
            .texOffs(105, 208).addBox(-72.0F, -25.0F, 16.6F, 35.75F, 3.0F, 1.0F, SWDU)
            .texOffs(179, 208).addBox(-36.25F, -25.0F, 16.6F, 35.75F, 3.0F, 1.0F, SDU)
            .texOffs(253, 208).addBox(-0.5F, -25.0F, 16.6F, 35.75F, 3.0F, 1.0F, SDU)
            .texOffs(327, 208).addBox(35.25F, -25.0F, 16.6F, 35.75F, 3.0F, 1.0F, SEDU)
            .texOffs(148, 220).addBox(-72.0F, -60.2F, 16.6F, 35.75F, 1.6F, 1.0F, SWDU)
            .texOffs(222, 220).addBox(-36.25F, -60.2F, 16.6F, 35.75F, 1.6F, 1.0F, SDU)
            .texOffs(296, 222).addBox(-0.5F, -60.2F, 16.6F, 35.75F, 1.6F, 1.0F, SDU)
            .texOffs(370, 222).addBox(35.25F, -60.2F, 16.6F, 35.75F, 1.6F, 1.0F, SEDU)
            .texOffs(401, 208).addBox(-25.0F, -28.1F, -17.62F, 25.0F, 3.1F, 0.62F, NWU)
            .texOffs(453, 208).addBox(0.0F, -28.1F, -17.62F, 25.0F, 3.1F, 0.62F, NEU)
            .texOffs(0, 212).addBox(-25.0F, -28.1F, 17.0F, 25.0F, 3.1F, 0.62F, SW)
            .texOffs(52, 212).addBox(0.0F, -28.1F, 17.0F, 25.0F, 3.1F, 0.62F, SE)
            .texOffs(164, 226).addBox(-61.45F, -21.65F, -17.7F, 2.9F, 1.9F, 0.4F, CubeDeformation.NONE)
            .texOffs(171, 226).addBox(-21.45F, -21.65F, -17.7F, 2.9F, 1.9F, 0.4F, CubeDeformation.NONE)
            .texOffs(178, 226).addBox(18.55F, -21.65F, -17.7F, 2.9F, 1.9F, 0.4F, CubeDeformation.NONE)
            .texOffs(185, 226).addBox(64.55F, -21.65F, -17.7F, 2.9F, 1.9F, 0.4F, CubeDeformation.NONE)
            .texOffs(192, 226).addBox(-61.45F, -21.65F, 17.3F, 2.9F, 1.9F, 0.4F, CubeDeformation.NONE)
            .texOffs(199, 226).addBox(-21.45F, -21.65F, 17.3F, 2.9F, 1.9F, 0.4F, CubeDeformation.NONE)
            .texOffs(206, 226).addBox(18.55F, -21.65F, 17.3F, 2.9F, 1.9F, 0.4F, CubeDeformation.NONE)
            .texOffs(213, 226).addBox(64.55F, -21.65F, 17.3F, 2.9F, 1.9F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(452, 0).addBox(6.4F, 17.25F, -13.5F, 3.2F, 28.75F, 0.7F, NSWEU)
            .texOffs(460, 0).addBox(6.4F, -11.5F, -13.5F, 3.2F, 28.75F, 0.7F, NSWE)
            .texOffs(468, 0).addBox(6.4F, -40.25F, -13.5F, 3.2F, 28.75F, 0.7F, NSWE)
            .texOffs(476, 0).addBox(6.4F, -69.0F, -13.5F, 3.2F, 28.75F, 0.7F, NSWED)
            .texOffs(484, 0).addBox(6.4F, 17.25F, -19.0F, 3.2F, 28.75F, 0.7F, SWE)
            .texOffs(492, 0).addBox(6.4F, -11.5F, -19.0F, 3.2F, 28.75F, 0.7F, SWE)
            .texOffs(500, 0).addBox(6.4F, -40.25F, -19.0F, 3.2F, 28.75F, 0.7F, SWE)
            .texOffs(452, 30).addBox(6.4F, -69.0F, -19.0F, 3.2F, 28.75F, 0.7F, SWED)
            .texOffs(323, 196).addBox(10.7F, 34.7F, -1.0F, 4.6F, 4.6F, 1.0F, CubeDeformation.NONE)
            .texOffs(272, 216).addBox(11.9F, 35.9F, -1.9F, 2.2F, 2.2F, 1.0F, NWEDU)
            .texOffs(470, 156).addBox(8.5F, -50.4F, -9.6F, 1.8F, 12.8F, 0.6F, CubeDeformation.NONE)
            .texOffs(378, 173).addBox(8.5F, -48.7F, -10.3F, 1.8F, 9.4F, 0.6F, CubeDeformation.NONE)
            .texOffs(388, 183).addBox(8.5F, -47.0F, -11.0F, 1.8F, 6.0F, 0.6F, CubeDeformation.NONE)
            .texOffs(475, 156).addBox(8.5F, -64.4F, -9.6F, 1.8F, 12.8F, 0.6F, CubeDeformation.NONE)
            .texOffs(383, 173).addBox(8.5F, -62.7F, -10.3F, 1.8F, 9.4F, 0.6F, CubeDeformation.NONE)
            .texOffs(500, 185).addBox(8.5F, -61.0F, -11.0F, 1.8F, 6.0F, 0.6F, CubeDeformation.NONE)
            .texOffs(460, 30).addBox(-9.6F, 17.25F, -13.5F, 3.2F, 28.75F, 0.7F, NSWEU)
            .texOffs(468, 30).addBox(-9.6F, -11.5F, -13.5F, 3.2F, 28.75F, 0.7F, NSWE)
            .texOffs(476, 30).addBox(-9.6F, -40.25F, -13.5F, 3.2F, 28.75F, 0.7F, NSWE)
            .texOffs(484, 30).addBox(-9.6F, -69.0F, -13.5F, 3.2F, 28.75F, 0.7F, NSWED)
            .texOffs(492, 30).addBox(-9.6F, 17.25F, -19.0F, 3.2F, 28.75F, 0.7F, SWE)
            .texOffs(500, 30).addBox(-9.6F, -11.5F, -19.0F, 3.2F, 28.75F, 0.7F, SWE)
            .texOffs(392, 38).addBox(-9.6F, -40.25F, -19.0F, 3.2F, 28.75F, 0.7F, SWE)
            .texOffs(400, 38).addBox(-9.6F, -69.0F, -19.0F, 3.2F, 28.75F, 0.7F, SWED)
            .texOffs(335, 196).addBox(-15.3F, 34.7F, -1.0F, 4.6F, 4.6F, 1.0F, CubeDeformation.NONE)
            .texOffs(279, 216).addBox(-14.1F, 35.9F, -1.9F, 2.2F, 2.2F, 1.0F, NWEDU)
            .texOffs(480, 156).addBox(-10.3F, -50.4F, -9.6F, 1.8F, 12.8F, 0.6F, CubeDeformation.NONE)
            .texOffs(388, 173).addBox(-10.3F, -48.7F, -10.3F, 1.8F, 9.4F, 0.6F, CubeDeformation.NONE)
            .texOffs(505, 185).addBox(-10.3F, -47.0F, -11.0F, 1.8F, 6.0F, 0.6F, CubeDeformation.NONE)
            .texOffs(485, 156).addBox(-10.3F, -64.4F, -9.6F, 1.8F, 12.8F, 0.6F, CubeDeformation.NONE)
            .texOffs(259, 179).addBox(-10.3F, -62.7F, -10.3F, 1.8F, 9.4F, 0.6F, CubeDeformation.NONE)
            .texOffs(264, 186).addBox(-10.3F, -61.0F, -11.0F, 1.8F, 6.0F, 0.6F, CubeDeformation.NONE)
            .texOffs(144, 147).addBox(-12.0F, 45.0F, -19.0F, 24.0F, 21.0F, 1.0F, SWEDU)
            .texOffs(0, 0).addBox(-16.4F, 36.0F, -24.0F, 32.8F, 35.6F, 5.0F, NSWEU)
            .texOffs(76, 0).addBox(-16.4F, 0.25F, -24.0F, 32.8F, 35.75F, 5.0F, NSWE)
            .texOffs(152, 0).addBox(-16.4F, -35.25F, -24.0F, 32.8F, 35.5F, 5.0F, NSWE)
            .texOffs(228, 0).addBox(-16.4F, -71.0F, -24.0F, 32.8F, 35.75F, 5.0F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(220, 226).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -15.6F, -56.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(226, 226).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -16.4F, -56.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(158, 239).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-16.2F, -8.6F, -37.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(161, 239).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-17.8F, -8.6F, -37.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(295, 228).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(9.9F, -8.0F, 44.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(300, 228).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-9.9F, -8.0F, 44.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(305, 228).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(9.9F, -8.0F, 58.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(310, 228).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-9.9F, -8.0F, 58.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(232, 226).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(5.0F, -9.6F, 41.8F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(232, 226).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-5.0F, -9.6F, 41.8F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(232, 226).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(5.0F, -9.6F, 55.8F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(232, 226).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-5.0F, -9.6F, 55.8F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(452, 212).addBox(-6.4F, -1.8F, -0.5849F, 12.8F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 30.0F, -2.8274F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(481, 212).addBox(-6.4F, -1.8F, -0.5849F, 12.8F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 30.0F, -2.1991F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(0, 216).addBox(-6.4F, -1.8F, -0.5849F, 12.8F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 30.0F, -1.5708F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(29, 216).addBox(-6.4F, -1.8F, -0.5849F, 12.8F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 30.0F, -0.9425F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(58, 216).addBox(-6.4F, -1.8F, -0.5849F, 12.8F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 30.0F, -0.3142F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(87, 216).addBox(-6.4F, -1.8F, -0.5849F, 12.8F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 30.0F, 0.3142F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(116, 216).addBox(-6.4F, -1.8F, -0.5849F, 12.8F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 30.0F, 0.9425F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(145, 216).addBox(-6.4F, -1.8F, -0.5849F, 12.8F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 30.0F, 1.5708F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(174, 216).addBox(-6.4F, -1.8F, -0.5849F, 12.8F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 30.0F, 2.1991F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(203, 216).addBox(-6.4F, -1.8F, -0.5849F, 12.8F, 1.8F, 1.1697F, D), PartPose.offsetAndRotation(0.0F, -11.0F, 30.0F, 2.8274F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(256, 216).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(6.4F, -11.0F, 30.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(264, 216).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-6.4F, -11.0F, 30.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(0, 75).addBox(-17.8F, -11.9167F, 0.0F, 35.6F, 23.8333F, 0.0F, N), PartPose.offsetAndRotation(16.2F, -41.8F, -60.0833F, 1.5708F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(144, 75).addBox(-17.8F, -11.9167F, 0.0F, 35.6F, 23.8333F, 0.0F, N), PartPose.offsetAndRotation(16.2F, -41.8F, -36.25F, 1.5708F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(288, 75).addBox(-17.8F, -11.9167F, 0.0F, 35.6F, 23.8333F, 0.0F, N), PartPose.offsetAndRotation(16.2F, -41.8F, -12.4167F, 1.5708F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(432, 84).addBox(-17.8F, -11.9167F, 0.0F, 35.6F, 23.8333F, 0.0F, N), PartPose.offsetAndRotation(16.2F, -41.8F, 11.4167F, 1.5708F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(72, 99).addBox(-17.8F, -11.9167F, 0.0F, 35.6F, 23.8333F, 0.0F, N), PartPose.offsetAndRotation(16.2F, -41.8F, 35.25F, 1.5708F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(216, 99).addBox(-17.8F, -11.9167F, 0.0F, 35.6F, 23.8333F, 0.0F, N), PartPose.offsetAndRotation(16.2F, -41.8F, 59.0833F, 1.5708F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(360, 108).addBox(-17.8F, -11.9167F, 0.0F, 35.6F, 23.8333F, 0.0F, N), PartPose.offsetAndRotation(-16.2F, -41.8F, -60.0833F, -1.5708F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(0, 123).addBox(-17.8F, -11.9167F, 0.0F, 35.6F, 23.8333F, 0.0F, N), PartPose.offsetAndRotation(-16.2F, -41.8F, -36.25F, -1.5708F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(144, 123).addBox(-17.8F, -11.9167F, 0.0F, 35.6F, 23.8333F, 0.0F, N), PartPose.offsetAndRotation(-16.2F, -41.8F, -12.4167F, -1.5708F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(288, 123).addBox(-17.8F, -11.9167F, 0.0F, 35.6F, 23.8333F, 0.0F, N), PartPose.offsetAndRotation(-16.2F, -41.8F, 11.4167F, -1.5708F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(432, 132).addBox(-17.8F, -11.9167F, 0.0F, 35.6F, 23.8333F, 0.0F, N), PartPose.offsetAndRotation(-16.2F, -41.8F, 35.25F, -1.5708F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(72, 147).addBox(-17.8F, -11.9167F, 0.0F, 35.6F, 23.8333F, 0.0F, N), PartPose.offsetAndRotation(-16.2F, -41.8F, 59.0833F, -1.5708F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(309, 216).addBox(-24.8F, -1.4F, 0.0F, 49.6F, 2.8F, 0.0F, N), PartPose.offsetAndRotation(17.68F, -26.5F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(409, 216).addBox(-24.8F, -1.4F, 0.0F, 49.6F, 2.8F, 0.0F, N), PartPose.offsetAndRotation(-17.68F, -26.5F, 0.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(0, 41).addBox(-72.3F, -16.8F, 0.0F, 144.6F, 33.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -59.6F, 0.3F, 1.5708F, 1.5708F, 0.0F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(110, 237).addBox(9.8F, -3.4F, 67.6F, 8.0F, 1.4F, 0.35F, SWEDU)
            .texOffs(84, 226).addBox(9.8F, -15.2F, 66.9F, 8.0F, 1.0F, 1.1F, CubeDeformation.NONE)
            .texOffs(127, 237).addBox(-17.8F, -3.4F, 67.6F, 8.0F, 1.4F, 0.35F, SWEDU)
            .texOffs(103, 226).addBox(-17.8F, -15.2F, 66.9F, 8.0F, 1.0F, 1.1F, CubeDeformation.NONE)
            .texOffs(461, 238).addBox(-16.6F, -12.95F, -37.35F, 2.4F, 0.7F, 0.7F, NSWDU)
            .texOffs(504, 60).addBox(16.1F, -42.0F, -72.5F, 1.2F, 18.0F, 1.3F, NSWEU)
            .texOffs(504, 80).addBox(16.1F, -60.0F, -72.5F, 1.2F, 18.0F, 1.3F, NSWED)
            .texOffs(504, 100).addBox(-17.3F, -42.0F, -72.5F, 1.2F, 18.0F, 1.3F, NSWEU)
            .texOffs(504, 120).addBox(-17.3F, -60.0F, -72.5F, 1.2F, 18.0F, 1.3F, NSWED)
            .texOffs(164, 239).addBox(3.4F, -26.6F, -72.85F, 0.8F, 0.8F, 0.6F, NWEDU)
            .texOffs(167, 239).addBox(-4.2F, -26.6F, -72.85F, 0.8F, 0.8F, 0.6F, NWEDU)
            .texOffs(18, 239).addBox(13.85F, -58.75F, -72.7F, 2.3F, 1.4F, 0.4F, NWEDU)
            .texOffs(24, 239).addBox(-1.15F, -58.75F, -72.7F, 2.3F, 1.4F, 0.4F, NWEDU)
            .texOffs(30, 239).addBox(-16.15F, -58.75F, -72.7F, 2.3F, 1.4F, 0.4F, NWEDU)
            .texOffs(24, 237).addBox(0.0F, -23.5F, 72.3F, 11.4F, 1.2F, 0.3F, SEDU)
            .texOffs(48, 237).addBox(-11.4F, -23.5F, 72.3F, 11.4F, 1.2F, 0.3F, SWDU)
            .texOffs(36, 239).addBox(14.45F, -59.95F, 72.9F, 2.3F, 1.4F, 0.4F, SWEDU)
            .texOffs(42, 239).addBox(1.25F, -59.95F, 72.9F, 2.3F, 1.4F, 0.4F, SWEDU)
            .texOffs(48, 239).addBox(-1.15F, -59.95F, 72.9F, 2.3F, 1.4F, 0.4F, SWEDU)
            .texOffs(54, 239).addBox(-3.55F, -59.95F, 72.9F, 2.3F, 1.4F, 0.4F, SWEDU)
            .texOffs(60, 239).addBox(-16.75F, -59.95F, 72.9F, 2.3F, 1.4F, 0.4F, SWEDU)
            .texOffs(359, 228).addBox(15.0333F, -21.4F, 72.3F, 1.2667F, 2.4F, 0.52F, SWEDU)
            .texOffs(379, 228).addBox(-16.3F, -21.4F, 72.3F, 1.2667F, 2.4F, 0.52F, SWEDU), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(472, 236).addBox(-5.5F, -0.5F, -0.5F, 11.0F, 1.0F, 1.0F, NSWDU), PartPose.offsetAndRotation(10.8F, -10.6F, -31.5F, 0.8685F, 0.9582F, 0.9653F));
        trim_detail.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(32, 235).addBox(-7.0491F, -0.45F, -0.45F, 14.0982F, 0.9F, 0.9F, NSWDU), PartPose.offsetAndRotation(6.0F, -12.3F, -37.0F, 0.0F, 0.0F, 0.5526F));
        trim_detail.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(72, 237).addBox(-4.2059F, -0.45F, -0.45F, 8.4119F, 0.9F, 0.9F, NSWDU), PartPose.offsetAndRotation(9.7F, -11.0F, 67.2F, -0.9521F, -0.8646F, 1.0744F));
        trim_detail.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(0, 237).addBox(-5.5F, -0.5F, -0.5F, 11.0F, 1.0F, 1.0F, NSWDU), PartPose.offsetAndRotation(-10.8F, -10.6F, -31.5F, 2.2731F, 0.9582F, 2.1763F));
        trim_detail.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(63, 235).addBox(-7.0491F, -0.45F, -0.45F, 14.0982F, 0.9F, 0.9F, NSWDU), PartPose.offsetAndRotation(-6.0F, -12.3F, -37.0F, -3.1416F, 0.0F, 2.589F));
        trim_detail.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(91, 237).addBox(-4.2059F, -0.45F, -0.45F, 8.4119F, 0.9F, 0.9F, NSWDU), PartPose.offsetAndRotation(-9.7F, -11.0F, 67.2F, -2.1895F, -0.8646F, 2.0672F));
        trim_detail.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(468, 238).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, -1.2566F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(474, 238).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, -0.6283F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(480, 238).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, 0.0F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(486, 238).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, 0.6283F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(492, 238).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, 1.2566F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(498, 238).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, 1.885F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(504, 238).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, 2.5133F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(0, 239).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, 3.1416F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(6, 239).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, -2.5133F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(12, 239).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, -1.885F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(315, 228).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, -1.5708F, 0.3142F, 0.0F));
        trim_detail.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(319, 228).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, -1.5708F, 0.9425F, 0.0F));
        trim_detail.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(323, 228).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, -1.5708F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(327, 228).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, 1.5708F, 0.9425F, 3.1416F));
        trim_detail.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(331, 228).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, 1.5708F, 0.3142F, 3.1416F));
        trim_detail.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(335, 228).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, 1.5708F, -0.3142F, -3.1416F));
        trim_detail.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(339, 228).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, 1.5708F, -0.9425F, -3.1416F));
        trim_detail.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(343, 228).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, -1.5708F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(347, 228).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, -1.5708F, -0.9425F, 0.0F));
        trim_detail.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(351, 228).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, -1.5708F, -0.3142F, 0.0F));
        trim_detail.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(443, 238).addBox(-2.0F, -0.35F, -0.35F, 4.0F, 0.7F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(-16.6F, -10.6F, -37.0F, -1.5708F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(260, 226).addBox(-0.2887F, -0.5F, -0.8F, 0.5774F, 0.5F, 1.6F, D), PartPose.offsetAndRotation(-17.0F, -8.6F, -37.0F, -1.5708F, -1.0472F, 1.5708F));
        trim_detail.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(265, 226).addBox(-0.2887F, -0.5F, -0.8F, 0.5774F, 0.5F, 1.6F, D), PartPose.offsetAndRotation(-17.0F, -8.6F, -37.0F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(270, 226).addBox(-0.2887F, -0.5F, -0.8F, 0.5774F, 0.5F, 1.6F, D), PartPose.offsetAndRotation(-17.0F, -8.6F, -37.0F, -1.5708F, 1.0472F, 1.5708F));
        trim_detail.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(275, 226).addBox(-0.2887F, -0.5F, -0.8F, 0.5774F, 0.5F, 1.6F, D), PartPose.offsetAndRotation(-17.0F, -8.6F, -37.0F, 1.5708F, 1.0472F, -1.5708F));
        trim_detail.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(280, 226).addBox(-0.2887F, -0.5F, -0.8F, 0.5774F, 0.5F, 1.6F, D), PartPose.offsetAndRotation(-17.0F, -8.6F, -37.0F, 1.5708F, 0.0F, -1.5708F));
        trim_detail.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(285, 226).addBox(-0.2887F, -0.5F, -0.8F, 0.5774F, 0.5F, 1.6F, D), PartPose.offsetAndRotation(-17.0F, -8.6F, -37.0F, 1.5708F, -1.0472F, -1.5708F));
        trim_detail.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(457, 219).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 44.0F, -2.7489F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(444, 222).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 44.0F, -1.9635F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(0, 223).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 44.0F, -1.1781F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(42, 223).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 44.0F, -0.3927F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(84, 223).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 44.0F, 0.3927F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(126, 223).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 44.0F, 1.1781F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(168, 223).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 44.0F, 1.9635F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(210, 223).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 44.0F, 2.7489F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(252, 223).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 58.0F, -2.7489F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(294, 225).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 58.0F, -1.9635F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(336, 225).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 58.0F, -1.1781F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(378, 225).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 58.0F, -0.3927F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(420, 225).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 58.0F, 0.3927F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(462, 225).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 58.0F, 1.1781F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(0, 226).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 58.0F, 1.9635F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(42, 226).addBox(-9.9F, -1.12F, -0.4639F, 19.8F, 1.12F, 0.9278F, D), PartPose.offsetAndRotation(0.0F, -8.0F, 58.0F, 2.7489F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(150, 226).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 40.6F, 0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(150, 226).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 40.6F, 1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(150, 226).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 40.6F, 1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(150, 226).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 40.6F, 2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(150, 226).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 40.6F, -2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(150, 226).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 40.6F, -1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(150, 226).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 40.6F, -1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(150, 226).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 40.6F, -0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(150, 226).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 40.6F, 0.3927F, -1.5708F, 0.0F));
    }

    private static void trim2(PartDefinition root) {
        PartDefinition trim_detail = root.getChild("trim").getChild("detail");
        trim_detail.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(150, 226).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 40.6F, 1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(150, 226).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 40.6F, 1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(150, 226).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 40.6F, 2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(150, 226).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 40.6F, -2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(150, 226).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 40.6F, -1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(150, 226).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 40.6F, -1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(150, 226).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 40.6F, -0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(150, 226).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 54.6F, 0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(150, 226).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 54.6F, 1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(150, 226).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 54.6F, 1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(150, 226).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 54.6F, 2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(150, 226).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 54.6F, -2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(150, 226).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 54.6F, -1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(150, 226).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 54.6F, -1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(150, 226).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(5.0F, -9.6F, 54.6F, -0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(150, 226).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 54.6F, 0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(150, 226).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 54.6F, 1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(150, 226).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 54.6F, 1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(150, 226).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 54.6F, 2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(150, 226).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 54.6F, -2.7489F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(150, 226).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 54.6F, -1.9635F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(150, 226).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 54.6F, -1.1781F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(150, 226).addBox(-1.2F, -1.3F, -0.5385F, 2.4F, 1.3F, 1.077F, D), PartPose.offsetAndRotation(-5.0F, -9.6F, 54.6F, -0.3927F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(383, 228).addBox(-72.0F, -29.2F, -17.7F, 35.75F, 1.2F, 0.8F, NWDU)
            .texOffs(0, 229).addBox(-36.25F, -29.2F, -17.7F, 35.75F, 1.2F, 0.8F, NDU)
            .texOffs(74, 229).addBox(-0.5F, -29.2F, -17.7F, 35.75F, 1.2F, 0.8F, NDU)
            .texOffs(148, 229).addBox(35.25F, -29.2F, -17.7F, 35.75F, 1.2F, 0.8F, NSEDU)
            .texOffs(496, 236).addBox(-69.0F, -24.0F, -17.7F, 6.0F, 1.0F, 0.24F, N)
            .texOffs(144, 237).addBox(-57.0F, -24.0F, -17.7F, 6.0F, 1.0F, 0.24F, N)
            .texOffs(157, 237).addBox(-45.0F, -24.0F, -17.7F, 6.0F, 1.0F, 0.24F, N)
            .texOffs(170, 237).addBox(-33.0F, -24.0F, -17.7F, 6.0F, 1.0F, 0.24F, N)
            .texOffs(183, 237).addBox(-21.0F, -24.0F, -17.7F, 6.0F, 1.0F, 0.24F, N)
            .texOffs(196, 237).addBox(-9.0F, -24.0F, -17.7F, 6.0F, 1.0F, 0.24F, N)
            .texOffs(209, 237).addBox(3.0F, -24.0F, -17.7F, 6.0F, 1.0F, 0.24F, N)
            .texOffs(222, 237).addBox(15.0F, -24.0F, -17.7F, 6.0F, 1.0F, 0.24F, N)
            .texOffs(235, 237).addBox(27.0F, -24.0F, -17.7F, 6.0F, 1.0F, 0.24F, N)
            .texOffs(248, 237).addBox(39.0F, -24.0F, -17.7F, 6.0F, 1.0F, 0.24F, N)
            .texOffs(261, 237).addBox(51.0F, -24.0F, -17.7F, 6.0F, 1.0F, 0.24F, N)
            .texOffs(274, 237).addBox(63.0F, -24.0F, -17.7F, 6.0F, 1.0F, 0.24F, N)
            .texOffs(383, 230).addBox(-72.0F, -29.2F, 16.9F, 35.75F, 1.2F, 0.8F, SWDU)
            .texOffs(0, 231).addBox(-36.25F, -29.2F, 16.9F, 35.75F, 1.2F, 0.8F, SDU)
            .texOffs(74, 231).addBox(-0.5F, -29.2F, 16.9F, 35.75F, 1.2F, 0.8F, SDU)
            .texOffs(148, 231).addBox(35.25F, -29.2F, 16.9F, 35.75F, 1.2F, 0.8F, NSEDU)
            .texOffs(287, 237).addBox(-69.0F, -24.0F, 17.5F, 6.0F, 1.0F, 0.24F, SWEDU)
            .texOffs(300, 238).addBox(-57.0F, -24.0F, 17.5F, 6.0F, 1.0F, 0.24F, SWEDU)
            .texOffs(313, 238).addBox(-45.0F, -24.0F, 17.5F, 6.0F, 1.0F, 0.24F, SWEDU)
            .texOffs(326, 238).addBox(-33.0F, -24.0F, 17.5F, 6.0F, 1.0F, 0.24F, SWEDU)
            .texOffs(339, 238).addBox(-21.0F, -24.0F, 17.5F, 6.0F, 1.0F, 0.24F, SWEDU)
            .texOffs(352, 238).addBox(-9.0F, -24.0F, 17.5F, 6.0F, 1.0F, 0.24F, SWEDU)
            .texOffs(365, 238).addBox(3.0F, -24.0F, 17.5F, 6.0F, 1.0F, 0.24F, SWEDU)
            .texOffs(378, 238).addBox(15.0F, -24.0F, 17.5F, 6.0F, 1.0F, 0.24F, SWEDU)
            .texOffs(391, 238).addBox(27.0F, -24.0F, 17.5F, 6.0F, 1.0F, 0.24F, SWEDU)
            .texOffs(404, 238).addBox(39.0F, -24.0F, 17.5F, 6.0F, 1.0F, 0.24F, SWEDU)
            .texOffs(417, 238).addBox(51.0F, -24.0F, 17.5F, 6.0F, 1.0F, 0.24F, SWEDU)
            .texOffs(430, 238).addBox(63.0F, -24.0F, 17.5F, 6.0F, 1.0F, 0.24F, SWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
    }

    private static void wheelL1(PartDefinition root) {
        PartDefinition wheel_l1 = root.addOrReplaceChild("wheel_l1", CubeListBuilder.create()
            .texOffs(510, 232).addBox(1.75F, -1.9862F, 0.2638F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(510, 232).addBox(1.75F, -1.3375F, 1.1566F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(510, 232).addBox(1.75F, -0.288F, 1.4976F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(510, 232).addBox(1.75F, 0.7615F, 1.1566F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(510, 232).addBox(1.75F, 1.4102F, 0.2638F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(510, 232).addBox(1.75F, 1.4102F, -0.8398F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(510, 232).addBox(1.75F, 0.7615F, -1.7326F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(510, 232).addBox(1.75F, -0.288F, -2.0736F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(510, 232).addBox(1.75F, -1.3375F, -1.7326F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(510, 232).addBox(1.75F, -1.9862F, -0.8398F, 0.356F, 0.576F, 0.576F, NSEDU), PartPose.offset(13.9F, 16.0F, 44.0F));
        wheel_l1.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_l1.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_l1.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_l1.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_l1.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_l1.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_l1.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_l1.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_l1.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_l1.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_l1.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_l1.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_l1.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_l1.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_l1.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_l1.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_l1.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_l1.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_l1.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_l1.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_l1.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_l1.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_l1.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_l1.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_l1.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_l1.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_l1.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_l1.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_l1.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_l1.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_l1.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_l1.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_l1.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_l1.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_l1.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_l1.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_l1.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_l1.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_l1.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_l1.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_l1.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(397, 156).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-0.27F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l1.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(397, 156).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(0.27F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l1.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(397, 156).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(4.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l1.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(429, 156).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-4.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l1.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_l1.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_l1.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_l1.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_l1.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_l1.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_l1.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_l1.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_l1.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_l1.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_l1.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_l1.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_l1.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_l1.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_l1.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_l1.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_l1.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(219, 179).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l1.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(239, 179).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(0.7F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l1.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(290, 228).addBox(43.008F, -8.992F, -15.98F, 1.984F, 1.984F, 0.48F, NWEDU), PartPose.offsetAndRotation(-13.9F, 8.0F, -44.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l1.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(355, 228).addBox(-0.38F, -0.6944F, -0.6944F, 0.4F, 1.3888F, 1.3888F, NSEDU), PartPose.offsetAndRotation(2.08F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelR1(PartDefinition root) {
        PartDefinition wheel_r1 = root.addOrReplaceChild("wheel_r1", CubeListBuilder.create(), PartPose.offset(-13.9F, 16.0F, 44.0F));
        wheel_r1.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_r1.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_r1.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_r1.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_r1.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_r1.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_r1.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_r1.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_r1.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_r1.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_r1.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_r1.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_r1.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_r1.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_r1.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_r1.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_r1.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_r1.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_r1.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_r1.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_r1.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_r1.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_r1.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_r1.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_r1.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_r1.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_r1.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_r1.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_r1.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_r1.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_r1.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_r1.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_r1.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_r1.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_r1.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_r1.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_r1.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_r1.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_r1.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_r1.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_r1.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(397, 156).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(0.27F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r1.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(397, 156).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-0.27F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r1.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(397, 156).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-4.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r1.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(429, 156).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(4.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r1.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_r1.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_r1.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_r1.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_r1.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_r1.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_r1.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_r1.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_r1.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_r1.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_r1.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_r1.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_r1.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_r1.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_r1.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_r1.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_r1.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(219, 179).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r1.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(239, 179).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-0.7F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r1.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(290, 228).addBox(-0.992F, -0.992F, -2.08F, 1.984F, 1.984F, 0.48F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r1.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(355, 228).addBox(-0.38F, -0.6944F, -0.6944F, 0.4F, 1.3888F, 1.3888F, NSEDU), PartPose.offsetAndRotation(-2.08F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
        wheel_r1.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(510, 232).addBox(1.75F, -1.9862F, 0.2638F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(510, 232).addBox(1.75F, -1.3375F, 1.1566F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(510, 232).addBox(1.75F, -0.288F, 1.4976F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(510, 232).addBox(1.75F, 0.7615F, 1.1566F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(510, 232).addBox(1.75F, 1.4102F, 0.2638F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(510, 232).addBox(1.75F, 1.4102F, -0.8398F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(510, 232).addBox(1.75F, 0.7615F, -1.7326F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(510, 232).addBox(1.75F, -0.288F, -2.0736F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(510, 232).addBox(1.75F, -1.3375F, -1.7326F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(510, 232).addBox(1.75F, -1.9862F, -0.8398F, 0.356F, 0.576F, 0.576F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
    }

    private static void wheelL2(PartDefinition root) {
        PartDefinition wheel_l2 = root.addOrReplaceChild("wheel_l2", CubeListBuilder.create()
            .texOffs(510, 232).addBox(1.75F, -1.9862F, 0.2638F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(510, 232).addBox(1.75F, -1.3375F, 1.1566F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(510, 232).addBox(1.75F, -0.288F, 1.4976F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(510, 232).addBox(1.75F, 0.7615F, 1.1566F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(510, 232).addBox(1.75F, 1.4102F, 0.2638F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(510, 232).addBox(1.75F, 1.4102F, -0.8398F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(510, 232).addBox(1.75F, 0.7615F, -1.7326F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(510, 232).addBox(1.75F, -0.288F, -2.0736F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(510, 232).addBox(1.75F, -1.3375F, -1.7326F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(510, 232).addBox(1.75F, -1.9862F, -0.8398F, 0.356F, 0.576F, 0.576F, NSEDU), PartPose.offset(13.9F, 16.0F, 58.0F));
        wheel_l2.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_l2.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_l2.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_l2.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_l2.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_l2.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_l2.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_l2.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_l2.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_l2.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_l2.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_l2.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_l2.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_l2.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_l2.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_l2.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_l2.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_l2.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_l2.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_l2.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_l2.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_l2.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_l2.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_l2.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_l2.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_l2.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_l2.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_l2.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_l2.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_l2.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_l2.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_l2.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_l2.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_l2.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_l2.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_l2.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_l2.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_l2.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_l2.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_l2.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_l2.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(397, 156).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-0.27F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l2.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(397, 156).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(0.27F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l2.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(397, 156).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(4.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l2.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(429, 156).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-4.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l2.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_l2.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_l2.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_l2.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_l2.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_l2.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_l2.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_l2.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_l2.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_l2.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_l2.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_l2.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_l2.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_l2.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_l2.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_l2.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(2.42F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_l2.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(219, 179).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l2.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(239, 179).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(0.7F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l2.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(290, 228).addBox(57.008F, -8.992F, -15.98F, 1.984F, 1.984F, 0.48F, NWEDU), PartPose.offsetAndRotation(-13.9F, 8.0F, -58.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l2.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(355, 228).addBox(-0.38F, -0.6944F, -0.6944F, 0.4F, 1.3888F, 1.3888F, NSEDU), PartPose.offsetAndRotation(2.08F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelR2(PartDefinition root) {
        PartDefinition wheel_r2 = root.addOrReplaceChild("wheel_r2", CubeListBuilder.create(), PartPose.offset(-13.9F, 16.0F, 58.0F));
        wheel_r2.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_r2.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_r2.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_r2.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_r2.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_r2.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_r2.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_r2.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_r2.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_r2.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_r2.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_r2.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_r2.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_r2.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_r2.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_r2.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_r2.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_r2.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_r2.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_r2.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(-2.125F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_r2.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_r2.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_r2.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_r2.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_r2.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_r2.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_r2.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_r2.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_r2.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_r2.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_r2.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_r2.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_r2.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_r2.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_r2.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_r2.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_r2.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_r2.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_r2.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_r2.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-1.2671F, -1.575F, -8.0F, 2.5342F, 3.15F, 1.1F, NSWDU), PartPose.offsetAndRotation(2.125F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_r2.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(397, 156).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(0.27F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r2.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(397, 156).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-0.27F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r2.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(397, 156).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(-4.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r2.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(429, 156).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, N), PartPose.offsetAndRotation(4.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r2.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_r2.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_r2.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_r2.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_r2.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_r2.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_r2.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_r2.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_r2.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_r2.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_r2.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_r2.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_r2.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_r2.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_r2.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_r2.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(286, 216).addBox(-0.9966F, -1.7F, -5.01F, 1.9931F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(-2.42F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_r2.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(219, 179).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r2.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(239, 179).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(-0.7F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r2.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(290, 228).addBox(-0.992F, -0.992F, -2.08F, 1.984F, 1.984F, 0.48F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r2.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(355, 228).addBox(-0.38F, -0.6944F, -0.6944F, 0.4F, 1.3888F, 1.3888F, NSEDU), PartPose.offsetAndRotation(-2.08F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
        wheel_r2.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(510, 232).addBox(1.75F, -1.9862F, 0.2638F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(510, 232).addBox(1.75F, -1.3375F, 1.1566F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(510, 232).addBox(1.75F, -0.288F, 1.4976F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(510, 232).addBox(1.75F, 0.7615F, 1.1566F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(510, 232).addBox(1.75F, 1.4102F, 0.2638F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(510, 232).addBox(1.75F, 1.4102F, -0.8398F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(510, 232).addBox(1.75F, 0.7615F, -1.7326F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(510, 232).addBox(1.75F, -0.288F, -2.0736F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(510, 232).addBox(1.75F, -1.3375F, -1.7326F, 0.356F, 0.576F, 0.576F, NSEDU)
            .texOffs(510, 232).addBox(1.75F, -1.9862F, -0.8398F, 0.356F, 0.576F, 0.576F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
    }

    private static void body(PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(322, 38).addBox(-17.0F, -60.0F, -72.0F, 34.0F, 36.0F, 0.8F, NSU)
            .texOffs(304, 0).addBox(15.3F, -60.0F, 70.6F, 1.8F, 36.0F, 2.4F, NSWEU)
            .texOffs(313, 0).addBox(-17.1F, -60.0F, 70.6F, 1.8F, 36.0F, 2.4F, NSWEU)
            .texOffs(438, 203).addBox(-15.4F, -60.4F, 70.6F, 30.8F, 2.2F, 2.4F, NSU), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(408, 60).addBox(-17.8F, -11.9167F, 0.0F, 35.6F, 23.8333F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -41.8F, -60.0833F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(72, 75).addBox(-17.8F, -11.9167F, 0.0F, 35.6F, 23.8333F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -41.8F, -36.25F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(216, 75).addBox(-17.8F, -11.9167F, 0.0F, 35.6F, 23.8333F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -41.8F, -12.4167F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(360, 84).addBox(-17.8F, -11.9167F, 0.0F, 35.6F, 23.8333F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -41.8F, 11.4167F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(0, 99).addBox(-17.8F, -11.9167F, 0.0F, 35.6F, 23.8333F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -41.8F, 35.25F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(144, 99).addBox(-17.8F, -11.9167F, 0.0F, 35.6F, 23.8333F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -41.8F, 59.0833F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(288, 99).addBox(-17.8F, -11.9167F, 0.0F, 35.6F, 23.8333F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -41.8F, -60.0833F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(432, 108).addBox(-17.8F, -11.9167F, 0.0F, 35.6F, 23.8333F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -41.8F, -36.25F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(72, 123).addBox(-17.8F, -11.9167F, 0.0F, 35.6F, 23.8333F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -41.8F, -12.4167F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(216, 123).addBox(-17.8F, -11.9167F, 0.0F, 35.6F, 23.8333F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -41.8F, 11.4167F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(360, 132).addBox(-17.8F, -11.9167F, 0.0F, 35.6F, 23.8333F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -41.8F, 35.25F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(0, 147).addBox(-17.8F, -11.9167F, 0.0F, 35.6F, 23.8333F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -41.8F, 59.0833F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r394", CubeListBuilder.create()
            .texOffs(363, 198).addBox(-18.1F, -2.184F, 0.0F, 36.2F, 4.3681F, 0.0F, N), PartPose.offsetAndRotation(-15.1F, -61.0F, -54.3F, -1.2925F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r395", CubeListBuilder.create()
            .texOffs(436, 198).addBox(-18.1F, -2.184F, 0.0F, 36.2F, 4.3681F, 0.0F, N), PartPose.offsetAndRotation(15.1F, -61.0F, -54.3F, -1.8491F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r396", CubeListBuilder.create()
            .texOffs(215, 165).addBox(-18.1F, -6.5031F, 0.0F, 36.2F, 13.0062F, 0.0F, N), PartPose.offsetAndRotation(-6.5F, -61.8F, -54.3F, -1.54F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r397", CubeListBuilder.create()
            .texOffs(0, 171).addBox(-18.1F, -6.5031F, 0.0F, 36.2F, 13.0062F, 0.0F, N), PartPose.offsetAndRotation(6.5F, -61.8F, -54.3F, -1.6016F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r398", CubeListBuilder.create()
            .texOffs(0, 199).addBox(-18.1F, -2.184F, 0.0F, 36.2F, 4.3681F, 0.0F, N), PartPose.offsetAndRotation(-15.1F, -61.0F, -18.1F, -1.2925F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r399", CubeListBuilder.create()
            .texOffs(73, 199).addBox(-18.1F, -2.184F, 0.0F, 36.2F, 4.3681F, 0.0F, N), PartPose.offsetAndRotation(15.1F, -61.0F, -18.1F, -1.8491F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r400", CubeListBuilder.create()
            .texOffs(73, 171).addBox(-18.1F, -6.5031F, 0.0F, 36.2F, 13.0062F, 0.0F, N), PartPose.offsetAndRotation(-6.5F, -61.8F, -18.1F, -1.54F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r401", CubeListBuilder.create()
            .texOffs(397, 172).addBox(-18.1F, -6.5031F, 0.0F, 36.2F, 13.0062F, 0.0F, N), PartPose.offsetAndRotation(6.5F, -61.8F, -18.1F, -1.6016F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r402", CubeListBuilder.create()
            .texOffs(146, 199).addBox(-18.25F, -2.184F, 0.0F, 36.5F, 4.3681F, 0.0F, N), PartPose.offsetAndRotation(-15.1F, -61.0F, 18.25F, -1.2925F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r403", CubeListBuilder.create()
            .texOffs(219, 199).addBox(-18.25F, -2.184F, 0.0F, 36.5F, 4.3681F, 0.0F, N), PartPose.offsetAndRotation(15.1F, -61.0F, 18.25F, -1.8491F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r404", CubeListBuilder.create()
            .texOffs(288, 173).addBox(-18.25F, -6.5031F, 0.0F, 36.5F, 13.0062F, 0.0F, N), PartPose.offsetAndRotation(-6.5F, -61.8F, 18.25F, -1.54F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r405", CubeListBuilder.create()
            .texOffs(146, 179).addBox(-18.25F, -6.5031F, 0.0F, 36.5F, 13.0062F, 0.0F, N), PartPose.offsetAndRotation(6.5F, -61.8F, 18.25F, -1.6016F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r406", CubeListBuilder.create()
            .texOffs(292, 203).addBox(-18.25F, -2.184F, 0.0F, 36.5F, 4.3681F, 0.0F, N), PartPose.offsetAndRotation(-15.1F, -61.0F, 54.75F, -1.2925F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r407", CubeListBuilder.create()
            .texOffs(365, 203).addBox(-18.25F, -2.184F, 0.0F, 36.5F, 4.3681F, 0.0F, N), PartPose.offsetAndRotation(15.1F, -61.0F, 54.75F, -1.8491F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r408", CubeListBuilder.create()
            .texOffs(0, 185).addBox(-18.25F, -6.5031F, 0.0F, 36.5F, 13.0062F, 0.0F, N), PartPose.offsetAndRotation(-6.5F, -61.8F, 54.75F, -1.54F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r409", CubeListBuilder.create()
            .texOffs(73, 185).addBox(-18.25F, -6.5031F, 0.0F, 36.5F, 13.0062F, 0.0F, N), PartPose.offsetAndRotation(6.5F, -61.8F, 54.75F, -1.6016F, 1.5708F, 0.0F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(322, 0).addBox(16.65F, -59.6F, -72.1F, 0.8F, 35.6F, 1.4F, CubeDeformation.NONE)
            .texOffs(327, 0).addBox(16.65F, -59.6F, -60.7F, 0.8F, 35.6F, 1.4F, NSWE)
            .texOffs(332, 0).addBox(16.65F, -59.6F, -48.7F, 0.8F, 35.6F, 1.4F, NSWE)
            .texOffs(337, 0).addBox(16.65F, -59.6F, -36.7F, 0.8F, 35.6F, 1.4F, NSWE)
            .texOffs(342, 0).addBox(16.65F, -59.6F, -24.7F, 0.8F, 35.6F, 1.4F, NSWE)
            .texOffs(347, 0).addBox(16.65F, -59.6F, -12.7F, 0.8F, 35.6F, 1.4F, NSWE)
            .texOffs(352, 0).addBox(16.65F, -59.6F, -0.7F, 0.8F, 35.6F, 1.4F, NSWE)
            .texOffs(357, 0).addBox(16.65F, -59.6F, 11.3F, 0.8F, 35.6F, 1.4F, NSWE)
            .texOffs(362, 0).addBox(16.65F, -59.6F, 23.3F, 0.8F, 35.6F, 1.4F, NSWE)
            .texOffs(367, 0).addBox(16.65F, -59.6F, 35.3F, 0.8F, 35.6F, 1.4F, NSWE)
            .texOffs(372, 0).addBox(16.65F, -59.6F, 47.3F, 0.8F, 35.6F, 1.4F, NSWE)
            .texOffs(377, 0).addBox(16.65F, -59.6F, 59.3F, 0.8F, 35.6F, 1.4F, NSWE)
            .texOffs(382, 0).addBox(16.65F, -59.6F, 69.7F, 0.8F, 35.6F, 1.4F, NSWE)
            .texOffs(387, 0).addBox(-17.55F, -59.6F, -72.1F, 0.8F, 35.6F, 1.4F, NSWEU)
            .texOffs(392, 0).addBox(-17.55F, -59.6F, -60.7F, 0.8F, 35.6F, 1.4F, NSWE)
            .texOffs(397, 0).addBox(-17.55F, -59.6F, -48.7F, 0.8F, 35.6F, 1.4F, NSW)
            .texOffs(402, 0).addBox(-17.55F, -59.6F, -36.7F, 0.8F, 35.6F, 1.4F, NSWE)
            .texOffs(407, 0).addBox(-17.55F, -59.6F, -24.7F, 0.8F, 35.6F, 1.4F, NSWE)
            .texOffs(412, 0).addBox(-17.55F, -59.6F, -12.7F, 0.8F, 35.6F, 1.4F, NSWE)
            .texOffs(417, 0).addBox(-17.55F, -59.6F, -0.7F, 0.8F, 35.6F, 1.4F, NSWE)
            .texOffs(422, 0).addBox(-17.55F, -59.6F, 11.3F, 0.8F, 35.6F, 1.4F, NSWE)
            .texOffs(427, 0).addBox(-17.55F, -59.6F, 23.3F, 0.8F, 35.6F, 1.4F, NSWE)
            .texOffs(432, 0).addBox(-17.55F, -59.6F, 35.3F, 0.8F, 35.6F, 1.4F, NSWE)
            .texOffs(437, 0).addBox(-17.55F, -59.6F, 47.3F, 0.8F, 35.6F, 1.4F, NSWE)
            .texOffs(442, 0).addBox(-17.55F, -59.6F, 59.3F, 0.8F, 35.6F, 1.4F, NSWE)
            .texOffs(447, 0).addBox(-17.55F, -59.6F, 69.7F, 0.8F, 35.6F, 1.4F, NSWE)
            .texOffs(219, 241).addBox(-17.2F, -60.4F, -72.4F, 34.4F, 0.8F, 0.0F, N)
            .texOffs(222, 231).addBox(-17.2F, -61.6F, -72.4F, 34.4F, 1.2F, 0.0F, N)
            .texOffs(357, 241).addBox(-13.0F, -62.0F, -72.4F, 26.0F, 0.4F, 0.0F, N)
            .texOffs(457, 228).addBox(-13.0F, -62.4F, -60.5F, 26.0F, 1.0F, 1.0F, NSWED)
            .texOffs(457, 230).addBox(-13.0F, -62.4F, -48.5F, 26.0F, 1.0F, 1.0F, NSWED)
            .texOffs(360, 232).addBox(-13.0F, -62.4F, -36.5F, 26.0F, 1.0F, 1.0F, NSWED)
            .texOffs(414, 232).addBox(-13.0F, -62.4F, -24.5F, 26.0F, 1.0F, 1.0F, NSWED)
            .texOffs(0, 233).addBox(-13.0F, -62.4F, -12.5F, 26.0F, 1.0F, 1.0F, NSWED)
            .texOffs(54, 233).addBox(-13.0F, -62.4F, -0.5F, 26.0F, 1.0F, 1.0F, NSWED)
            .texOffs(108, 233).addBox(-13.0F, -62.4F, 11.5F, 26.0F, 1.0F, 1.0F, NSWED)
            .texOffs(162, 233).addBox(-13.0F, -62.4F, 23.5F, 26.0F, 1.0F, 1.0F, NSWED)
            .texOffs(216, 233).addBox(-13.0F, -62.4F, 35.5F, 26.0F, 1.0F, 1.0F, NSWED)
            .texOffs(270, 233).addBox(-13.0F, -62.4F, 47.5F, 26.0F, 1.0F, 1.0F, NSWED)
            .texOffs(324, 234).addBox(-13.0F, -62.4F, 59.5F, 26.0F, 1.0F, 1.0F, NSWED), PartPose.ZERO);
        body_detail.addOrReplaceChild("r410", CubeListBuilder.create()
            .texOffs(170, 239).addBox(-18.1F, -0.4F, 0.0F, 36.2F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(-17.2F, -60.0F, -54.3F, 0.0F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r411", CubeListBuilder.create()
            .texOffs(170, 240).addBox(-18.1F, -0.4F, 0.0F, 36.2F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(17.2F, -60.0F, -54.3F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r412", CubeListBuilder.create()
            .texOffs(243, 240).addBox(-18.1F, -0.4F, 0.0F, 36.2F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(-17.2F, -60.0F, -18.1F, 0.0F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r413", CubeListBuilder.create()
            .texOffs(316, 240).addBox(-18.1F, -0.4F, 0.0F, 36.2F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(17.2F, -60.0F, -18.1F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r414", CubeListBuilder.create()
            .texOffs(389, 240).addBox(-18.25F, -0.4F, 0.0F, 36.5F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(-17.2F, -60.0F, 18.25F, 0.0F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r415", CubeListBuilder.create()
            .texOffs(0, 241).addBox(-18.25F, -0.4F, 0.0F, 36.5F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(17.2F, -60.0F, 18.25F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r416", CubeListBuilder.create()
            .texOffs(73, 241).addBox(-18.25F, -0.4F, 0.0F, 36.5F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(-17.2F, -60.0F, 54.75F, 0.0F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r417", CubeListBuilder.create()
            .texOffs(146, 241).addBox(-18.25F, -0.4F, 0.0F, 36.5F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(17.2F, -60.0F, 54.75F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r418", CubeListBuilder.create()
            .texOffs(288, 241).addBox(-17.2F, -0.4F, 0.0F, 34.4F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -60.0F, 73.0F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r419", CubeListBuilder.create()
            .texOffs(291, 231).addBox(-17.2F, -0.6F, 0.0F, 34.4F, 1.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -61.0F, 73.0F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r420", CubeListBuilder.create()
            .texOffs(409, 241).addBox(-13.0F, -0.2667F, 0.0F, 26.0F, 0.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -61.7333F, 73.0F, 3.1416F, 0.0F, 3.1416F));
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition lights_detail = lights.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(114, 239).addBox(14.05F, -58.55F, -72.95F, 1.9F, 1.0F, 0.45F, NWEDU)
            .texOffs(119, 239).addBox(-0.95F, -58.55F, -72.95F, 1.9F, 1.0F, 0.45F, NWEDU)
            .texOffs(124, 239).addBox(-15.95F, -58.55F, -72.95F, 1.9F, 1.0F, 0.45F, NWEDU)
            .texOffs(129, 239).addBox(14.65F, -59.75F, 73.1F, 1.9F, 1.0F, 0.45F, SWEDU)
            .texOffs(134, 239).addBox(1.45F, -59.75F, 73.1F, 1.9F, 1.0F, 0.45F, SWEDU)
            .texOffs(139, 239).addBox(-0.95F, -59.75F, 73.1F, 1.9F, 1.0F, 0.45F, SWEDU)
            .texOffs(144, 239).addBox(-3.35F, -59.75F, 73.1F, 1.9F, 1.0F, 0.45F, SWEDU)
            .texOffs(149, 239).addBox(-16.55F, -59.75F, 73.1F, 1.9F, 1.0F, 0.45F, SWEDU)
            .texOffs(363, 228).addBox(13.5667F, -21.4F, 72.3F, 1.2667F, 2.4F, 0.52F, SWEDU)
            .texOffs(367, 228).addBox(12.1F, -21.4F, 72.3F, 1.2667F, 2.4F, 0.52F, SWEDU)
            .texOffs(371, 228).addBox(-13.3667F, -21.4F, 72.3F, 1.2667F, 2.4F, 0.52F, SWEDU)
            .texOffs(375, 228).addBox(-14.8333F, -21.4F, 72.3F, 1.2667F, 2.4F, 0.52F, SWEDU), PartPose.ZERO);
        lights_detail.addOrReplaceChild("r421", CubeListBuilder.create()
            .texOffs(66, 239).addBox(-61.2F, -21.4F, -17.8F, 2.4F, 1.4F, 0.6F, CubeDeformation.NONE)
            .texOffs(72, 239).addBox(-21.2F, -21.4F, -17.8F, 2.4F, 1.4F, 0.6F, CubeDeformation.NONE)
            .texOffs(78, 239).addBox(18.8F, -21.4F, -17.8F, 2.4F, 1.4F, 0.6F, CubeDeformation.NONE)
            .texOffs(84, 239).addBox(64.8F, -21.4F, -17.8F, 2.4F, 1.4F, 0.6F, CubeDeformation.NONE)
            .texOffs(90, 239).addBox(-61.2F, -21.4F, 17.2F, 2.4F, 1.4F, 0.6F, NSWEU)
            .texOffs(96, 239).addBox(-21.2F, -21.4F, 17.2F, 2.4F, 1.4F, 0.6F, NSWEU)
            .texOffs(102, 239).addBox(18.8F, -21.4F, 17.2F, 2.4F, 1.4F, 0.6F, NSWEU)
            .texOffs(108, 239).addBox(64.8F, -21.4F, 17.2F, 2.4F, 1.4F, 0.6F, NSWEU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
    }

    private static void signalL(PartDefinition root) {
        PartDefinition signal_l = root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(291, 216).addBox(14.9033F, -21.53F, 72.17F, 1.5267F, 2.66F, 0.78F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        signal_l.addOrReplaceChild("r422", CubeListBuilder.create()
            .texOffs(504, 219).addBox(-21.33F, -21.53F, -17.93F, 2.66F, 1.66F, 0.86F, CubeDeformation.NONE)
            .texOffs(504, 222).addBox(18.67F, -21.53F, -17.93F, 2.66F, 1.66F, 0.86F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
    }

    private static void signalR(PartDefinition root) {
        PartDefinition signal_r = root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(296, 216).addBox(-16.43F, -21.53F, 72.17F, 1.5267F, 2.66F, 0.78F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        signal_r.addOrReplaceChild("r423", CubeListBuilder.create()
            .texOffs(504, 225).addBox(-21.33F, -21.53F, 17.07F, 2.66F, 1.66F, 0.86F, CubeDeformation.NONE)
            .texOffs(142, 226).addBox(18.67F, -21.53F, 17.07F, 2.66F, 1.66F, 0.86F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
    }

    private static void ramp(PartDefinition root) {
        PartDefinition ramp = root.addOrReplaceChild("ramp", CubeListBuilder.create()
            .texOffs(215, 147).addBox(0.0F, -17.0F, 0.0F, 15.0F, 17.0F, 0.8F, NSU)
            .texOffs(247, 147).addBox(0.0F, -34.0F, 0.0F, 15.0F, 17.0F, 0.8F, NSD)
            .texOffs(279, 147).addBox(-15.0F, -17.0F, 0.0F, 15.0F, 17.0F, 0.8F, NSU)
            .texOffs(311, 147).addBox(-15.0F, -34.0F, 0.0F, 15.0F, 17.0F, 0.8F, NSD)
            .texOffs(504, 140).addBox(14.4F, -17.0F, -0.1F, 1.2F, 17.0F, 1.9F, NSWEU)
            .texOffs(194, 147).addBox(14.4F, -34.0F, -0.1F, 1.2F, 17.0F, 1.9F, NSWED)
            .texOffs(343, 147).addBox(4.45F, -17.0F, 0.7F, 1.0F, 16.6F, 0.8F, SWEU)
            .texOffs(347, 147).addBox(4.45F, -33.6F, 0.7F, 1.0F, 16.6F, 0.8F, SWE)
            .texOffs(122, 226).addBox(10.2F, -31.6F, 1.4F, 3.6F, 1.2F, 0.9F, SWEDU)
            .texOffs(301, 216).addBox(11.5F, -31.6F, 1.2F, 1.0F, 2.6F, 0.9F, SWEDU)
            .texOffs(94, 235).addBox(0.6F, -3.7F, -0.45F, 13.0F, 0.7F, 0.5F, NWEDU)
            .texOffs(121, 235).addBox(0.6F, -7.9857F, -0.45F, 13.0F, 0.7F, 0.5F, NWEDU)
            .texOffs(148, 235).addBox(0.6F, -12.2714F, -0.45F, 13.0F, 0.7F, 0.5F, NWEDU)
            .texOffs(175, 235).addBox(0.6F, -16.5571F, -0.45F, 13.0F, 0.7F, 0.5F, NWEDU)
            .texOffs(202, 235).addBox(0.6F, -20.8429F, -0.45F, 13.0F, 0.7F, 0.5F, NWEDU)
            .texOffs(229, 235).addBox(0.6F, -25.1286F, -0.45F, 13.0F, 0.7F, 0.5F, NWEDU)
            .texOffs(256, 235).addBox(0.6F, -29.4143F, -0.45F, 13.0F, 0.7F, 0.5F, NWEDU)
            .texOffs(201, 147).addBox(-15.6F, -17.0F, -0.1F, 1.2F, 17.0F, 1.9F, NSWEU)
            .texOffs(208, 147).addBox(-15.6F, -34.0F, -0.1F, 1.2F, 17.0F, 1.9F, NSWED)
            .texOffs(351, 147).addBox(-5.45F, -17.0F, 0.7F, 1.0F, 16.6F, 0.8F, SWEU)
            .texOffs(355, 147).addBox(-5.45F, -33.6F, 0.7F, 1.0F, 16.6F, 0.8F, SWE)
            .texOffs(132, 226).addBox(-13.8F, -31.6F, 1.4F, 3.6F, 1.2F, 0.9F, SWEDU)
            .texOffs(305, 216).addBox(-12.5F, -31.6F, 1.2F, 1.0F, 2.6F, 0.9F, SWEDU)
            .texOffs(283, 235).addBox(-13.6F, -3.7F, -0.45F, 13.0F, 0.7F, 0.5F, NWEDU)
            .texOffs(310, 236).addBox(-13.6F, -7.9857F, -0.45F, 13.0F, 0.7F, 0.5F, NWEDU)
            .texOffs(337, 236).addBox(-13.6F, -12.2714F, -0.45F, 13.0F, 0.7F, 0.5F, NWEDU)
            .texOffs(364, 236).addBox(-13.6F, -16.5571F, -0.45F, 13.0F, 0.7F, 0.5F, NWEDU)
            .texOffs(391, 236).addBox(-13.6F, -20.8429F, -0.45F, 13.0F, 0.7F, 0.5F, NWEDU)
            .texOffs(418, 236).addBox(-13.6F, -25.1286F, -0.45F, 13.0F, 0.7F, 0.5F, NWEDU)
            .texOffs(445, 236).addBox(-13.6F, -29.4143F, -0.45F, 13.0F, 0.7F, 0.5F, NWEDU)
            .texOffs(468, 232).addBox(0.0F, -1.4F, 0.7F, 15.0F, 1.0F, 0.9F, SDU)
            .texOffs(378, 234).addBox(-15.0F, -1.4F, 0.7F, 15.0F, 1.0F, 0.9F, SDU)
            .texOffs(410, 234).addBox(0.0F, -17.7F, 0.7F, 15.0F, 1.0F, 0.9F, SDU)
            .texOffs(442, 234).addBox(-15.0F, -17.7F, 0.7F, 15.0F, 1.0F, 0.9F, SDU)
            .texOffs(474, 234).addBox(0.0F, -34.0F, 0.7F, 15.0F, 1.0F, 0.9F, SDU)
            .texOffs(0, 235).addBox(-15.0F, -34.0F, 0.7F, 15.0F, 1.0F, 0.9F, SDU), PartPose.offset(0.0F, 0.0F, 72.0F));
        ramp.addOrReplaceChild("r424", CubeListBuilder.create()
            .texOffs(453, 238).addBox(-1.5F, -0.8F, -0.3314F, 3.0F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(12.5F, -0.2F, 0.6F, -1.9635F, 0.0F, 3.1416F));
        ramp.addOrReplaceChild("r425", CubeListBuilder.create()
            .texOffs(453, 238).addBox(-1.5F, -0.8F, -0.3314F, 3.0F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(12.5F, -0.2F, 0.6F, -1.1781F, 0.0F, 3.1416F));
        ramp.addOrReplaceChild("r426", CubeListBuilder.create()
            .texOffs(453, 238).addBox(-1.5F, -0.8F, -0.3314F, 3.0F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(12.5F, -0.2F, 0.6F, -0.3927F, 0.0F, 3.1416F));
        ramp.addOrReplaceChild("r427", CubeListBuilder.create()
            .texOffs(453, 238).addBox(-1.5F, -0.8F, -0.3314F, 3.0F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(12.5F, -0.2F, 0.6F, 0.3927F, 0.0F, -3.1416F));
        ramp.addOrReplaceChild("r428", CubeListBuilder.create()
            .texOffs(453, 238).addBox(-1.5F, -0.8F, -0.3314F, 3.0F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(12.5F, -0.2F, 0.6F, 1.1781F, 0.0F, -3.1416F));
        ramp.addOrReplaceChild("r429", CubeListBuilder.create()
            .texOffs(453, 238).addBox(-1.5F, -0.8F, -0.3314F, 3.0F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(12.5F, -0.2F, 0.6F, 1.9635F, 0.0F, -3.1416F));
        ramp.addOrReplaceChild("r430", CubeListBuilder.create()
            .texOffs(154, 239).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(11.0F, -0.2F, 0.6F, 0.0F, 1.5708F, 0.0F));
        ramp.addOrReplaceChild("r431", CubeListBuilder.create()
            .texOffs(154, 239).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(14.0F, -0.2F, 0.6F, 0.0F, -1.5708F, 0.0F));
        ramp.addOrReplaceChild("r432", CubeListBuilder.create()
            .texOffs(453, 238).addBox(-1.5F, -0.8F, -0.3314F, 3.0F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(-12.5F, -0.2F, 0.6F, -1.9635F, 0.0F, 3.1416F));
        ramp.addOrReplaceChild("r433", CubeListBuilder.create()
            .texOffs(453, 238).addBox(-1.5F, -0.8F, -0.3314F, 3.0F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(-12.5F, -0.2F, 0.6F, -1.1781F, 0.0F, 3.1416F));
        ramp.addOrReplaceChild("r434", CubeListBuilder.create()
            .texOffs(453, 238).addBox(-1.5F, -0.8F, -0.3314F, 3.0F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(-12.5F, -0.2F, 0.6F, -0.3927F, 0.0F, 3.1416F));
        ramp.addOrReplaceChild("r435", CubeListBuilder.create()
            .texOffs(453, 238).addBox(-1.5F, -0.8F, -0.3314F, 3.0F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(-12.5F, -0.2F, 0.6F, 0.3927F, 0.0F, -3.1416F));
        ramp.addOrReplaceChild("r436", CubeListBuilder.create()
            .texOffs(453, 238).addBox(-1.5F, -0.8F, -0.3314F, 3.0F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(-12.5F, -0.2F, 0.6F, 1.1781F, 0.0F, -3.1416F));
        ramp.addOrReplaceChild("r437", CubeListBuilder.create()
            .texOffs(453, 238).addBox(-1.5F, -0.8F, -0.3314F, 3.0F, 0.8F, 0.6627F, D), PartPose.offsetAndRotation(-12.5F, -0.2F, 0.6F, 1.9635F, 0.0F, -3.1416F));
        ramp.addOrReplaceChild("r438", CubeListBuilder.create()
            .texOffs(154, 239).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-11.0F, -0.2F, 0.6F, 0.0F, -1.5708F, 0.0F));
        ramp.addOrReplaceChild("r439", CubeListBuilder.create()
            .texOffs(154, 239).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-14.0F, -0.2F, 0.6F, 0.0F, 1.5708F, 0.0F));
    }
}
