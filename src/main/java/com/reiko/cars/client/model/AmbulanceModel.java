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
 * Ambulance: the same model as {@code blockbench/ambulance.bbmodel}. Both are written, with the texture
 * {@code textures/entity/car/ambulance.png}, by {@code tools/models/build.py ambulance}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link CarModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class AmbulanceModel {
    private static final Set<Direction> E = EnumSet.of(Direction.EAST);
    private static final Set<Direction> ED = EnumSet.of(Direction.EAST, Direction.DOWN);
    private static final Set<Direction> EDU = EnumSet.of(Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> N = EnumSet.of(Direction.NORTH);
    private static final Set<Direction> ND = EnumSet.of(Direction.NORTH, Direction.DOWN);
    private static final Set<Direction> NDU = EnumSet.of(Direction.NORTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NED = EnumSet.of(Direction.NORTH, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NEDU = EnumSet.of(Direction.NORTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NEU = EnumSet.of(Direction.NORTH, Direction.EAST, Direction.UP);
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
    private static final Set<Direction> NU = EnumSet.of(Direction.NORTH, Direction.UP);
    private static final Set<Direction> NW = EnumSet.of(Direction.NORTH, Direction.WEST);
    private static final Set<Direction> NWD = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.DOWN);
    private static final Set<Direction> NWDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWE = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> NWED = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NWEDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWEU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> NWU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.UP);
    private static final Set<Direction> S = EnumSet.of(Direction.SOUTH);
    private static final Set<Direction> SD = EnumSet.of(Direction.SOUTH, Direction.DOWN);
    private static final Set<Direction> SDU = EnumSet.of(Direction.SOUTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SE = EnumSet.of(Direction.SOUTH, Direction.EAST);
    private static final Set<Direction> SED = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> SEU = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.UP);
    private static final Set<Direction> SU = EnumSet.of(Direction.SOUTH, Direction.UP);
    private static final Set<Direction> SWD = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN);
    private static final Set<Direction> SWE = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> SWED = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> SWEDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWEU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> W = EnumSet.of(Direction.WEST);
    private static final Set<Direction> WDU = EnumSet.of(Direction.WEST, Direction.DOWN, Direction.UP);

    private AmbulanceModel() {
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
        beaconA(root);
        beaconB(root);
        return LayerDefinition.create(mesh, 512, 256);
    }

    private static void body(PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(0, 116).addBox(-13.3F, -13.0F, -35.2F, 26.6F, 4.0F, 0.0F, N)
            .texOffs(425, 110).addBox(-13.3F, -17.4F, -35.2F, 26.6F, 4.4F, 0.0F, N)
            .texOffs(166, 28).addBox(-15.5F, -24.9F, -9.6F, 31.0F, 16.3F, 0.0F, N)
            .texOffs(77, 30).addBox(-15.5F, -39.9F, -9.6F, 31.0F, 15.0F, 0.0F, N)
            .texOffs(366, 91).addBox(0.0F, -41.2F, -12.6F, 14.6F, 4.8F, 3.2F, NEDU)
            .texOffs(84, 94).addBox(-14.6F, -41.2F, -12.6F, 14.6F, 4.8F, 3.2F, NWDU), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(324, 135).addBox(-1.2481F, -0.908F, 0.0F, 2.5789F, 1.7633F, 0.0F, N), PartPose.offsetAndRotation(-13.05F, -8.15F, -34.4F, 0.2283F, 0.8135F, -0.231F));
        body.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(330, 135).addBox(-1.3307F, -0.908F, 0.0F, 2.5789F, 1.7633F, 0.0F, N), PartPose.offsetAndRotation(13.05F, -8.15F, -34.4F, 0.2283F, -0.8135F, 0.231F));
        body.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(480, 126).addBox(-2.1014F, -1.0995F, 0.0F, 4.2098F, 2.1315F, 0.0F, N), PartPose.offsetAndRotation(-13.7F, -10.95F, -34.4F, 0.8871F, -0.0127F, 1.4839F));
        body.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(489, 126).addBox(-2.1085F, -1.0995F, 0.0F, 4.2098F, 2.1315F, 0.0F, N), PartPose.offsetAndRotation(13.7F, -10.95F, -34.4F, 0.8871F, 0.0127F, -1.4839F));
        body.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(438, 124).addBox(-2.5234F, -1.0062F, 0.0F, 5.6035F, 2.0255F, 0.0F, N), PartPose.offsetAndRotation(-13.8F, -15.5F, -34.4F, -0.9181F, -0.0021F, -1.5324F));
        body.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(372, 126).addBox(-3.0802F, -1.0062F, 0.0F, 5.6035F, 2.0255F, 0.0F, N), PartPose.offsetAndRotation(13.8F, -15.5F, -34.4F, -0.9181F, 0.0021F, 1.5324F));
        body.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(336, 135).addBox(-1.2571F, -0.9393F, 0.0F, 2.5388F, 1.7072F, 0.0F, N), PartPose.offsetAndRotation(-13.275F, -18.65F, -34.4F, 0.1489F, 0.7773F, 0.7898F));
        body.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(342, 135).addBox(-1.2817F, -0.9393F, 0.0F, 2.5388F, 1.7072F, 0.0F, N), PartPose.offsetAndRotation(13.275F, -18.65F, -34.4F, 0.1489F, -0.7773F, -0.7898F));
        body.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(94, 134).addBox(-2.1192F, -0.9051F, 0.0F, 4.234F, 1.7786F, 0.0F, N), PartPose.offsetAndRotation(-13.9125F, -7.7F, -31.6F, -0.7444F, 1.4173F, -1.1758F));
        body.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(103, 134).addBox(-2.1148F, -0.9051F, 0.0F, 4.234F, 1.7786F, 0.0F, N), PartPose.offsetAndRotation(13.9125F, -7.7F, -31.6F, -0.7444F, -1.4173F, 1.1758F));
        body.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(414, 114).addBox(-2.2566F, -2.0027F, 0.0F, 4.8063F, 4.0039F, 0.0F, N), PartPose.offsetAndRotation(-14.4125F, -10.75F, -31.6F, 1.535F, -0.0003F, 1.5098F));
        body.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(333, 115).addBox(-2.5497F, -2.0027F, 0.0F, 4.8063F, 4.0039F, 0.0F, N), PartPose.offsetAndRotation(14.4125F, -10.75F, -31.6F, 1.535F, 0.0003F, -1.5098F));
        body.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(131, 111).addBox(-3.1054F, -2.0002F, 0.0F, 6.8088F, 4.001F, 0.0F, N), PartPose.offsetAndRotation(-14.4125F, -16.1F, -31.6F, -1.5579F, 0.0001F, -1.5265F));
        body.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(269, 115).addBox(-3.7034F, -2.0002F, 0.0F, 6.8088F, 4.001F, 0.0F, N), PartPose.offsetAndRotation(14.4125F, -16.1F, -31.6F, -1.5579F, -0.0001F, 1.5265F));
        body.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(24, 134).addBox(-2.2785F, -0.8172F, 0.0F, 4.556F, 1.677F, 0.0F, N), PartPose.offsetAndRotation(-13.8125F, -19.9F, -31.6F, 0.9253F, 1.2875F, 1.5286F));
        body.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(34, 134).addBox(-2.2776F, -0.8172F, 0.0F, 4.556F, 1.677F, 0.0F, N), PartPose.offsetAndRotation(13.8125F, -19.9F, -31.6F, 0.9253F, -1.2875F, -1.5286F));
        body.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(396, 126).addBox(-2.4033F, -1.45F, 0.0F, 4.8065F, 2.9F, 0.0F, N), PartPose.offsetAndRotation(-14.475F, -10.6F, -28.15F, 1.5708F, 0.0F, 1.5188F));
        body.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(450, 126).addBox(-2.4033F, -1.45F, 0.0F, 4.8065F, 2.9F, 0.0F, N), PartPose.offsetAndRotation(14.475F, -10.6F, -28.15F, -1.5708F, 0.0F, 1.6228F));
        body.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(340, 124).addBox(-3.6043F, -1.45F, 0.0F, 7.6081F, 2.9002F, 0.0F, N), PartPose.offsetAndRotation(-14.425F, -16.6F, -28.15F, -1.5641F, 0.0F, -1.5222F));
        body.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(356, 126).addBox(-4.0038F, -1.45F, 0.0F, 7.6081F, 2.9002F, 0.0F, N), PartPose.offsetAndRotation(14.425F, -16.6F, -28.15F, -1.5641F, 0.0F, 1.5222F));
        body.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(121, 134).addBox(-1.6903F, -0.7975F, 0.0F, 3.3806F, 1.595F, 0.0F, N), PartPose.offsetAndRotation(-13.825F, -20.9F, -28.15F, 1.0087F, 1.3016F, 1.5708F));
        body.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(128, 134).addBox(-1.6903F, -0.7975F, 0.0F, 3.3806F, 1.595F, 0.0F, N), PartPose.offsetAndRotation(13.825F, -20.9F, -28.15F, 1.0087F, -1.3016F, -1.5708F));
        body.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(262, 110).addBox(-5.3F, -2.4033F, 0.0F, 10.6F, 4.8065F, 0.0F, N), PartPose.offsetAndRotation(-14.475F, -10.6F, -21.3F, 0.052F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(479, 110).addBox(-5.3F, -2.4033F, 0.0F, 10.6F, 4.8065F, 0.0F, N), PartPose.offsetAndRotation(14.475F, -10.6F, -21.3F, 0.052F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(148, 94).addBox(-5.3755F, -3.9532F, 0.0F, 10.749F, 8.0062F, 0.0F, N), PartPose.offsetAndRotation(-14.425F, -16.95F, -21.3F, 1.5486F, 1.5519F, 1.5929F));
        body.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(170, 94).addBox(-5.3736F, -3.9532F, 0.0F, 10.749F, 8.0062F, 0.0F, N), PartPose.offsetAndRotation(14.425F, -16.95F, -21.3F, 1.5486F, -1.5519F, -1.5929F));
        body.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(468, 131).addBox(-5.3141F, -0.8188F, 0.0F, 10.6283F, 1.6376F, 0.0F, N), PartPose.offsetAndRotation(-13.825F, -21.6F, -21.3F, 1.0251F, 1.5519F, 1.5708F));
        body.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(490, 131).addBox(-5.3141F, -0.8188F, 0.0F, 10.6283F, 1.6376F, 0.0F, N), PartPose.offsetAndRotation(13.825F, -21.6F, -21.3F, 1.0251F, -1.5519F, -1.5708F));
        body.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(442, 133).addBox(-3.2F, -0.8635F, 0.0F, 6.4F, 1.727F, 0.0F, N), PartPose.offsetAndRotation(-14.025F, -7.4F, -12.8F, 0.3859F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(455, 133).addBox(-3.2F, -0.8635F, 0.0F, 6.4F, 1.727F, 0.0F, N), PartPose.offsetAndRotation(14.025F, -7.4F, -12.8F, 0.3859F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(283, 115).addBox(-3.2F, -2.4033F, 0.0F, 6.4F, 4.8065F, 0.0F, N), PartPose.offsetAndRotation(-14.475F, -10.6F, -12.8F, 0.052F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(296, 115).addBox(-3.2F, -2.4033F, 0.0F, 6.4F, 4.8065F, 0.0F, N), PartPose.offsetAndRotation(14.475F, -10.6F, -12.8F, 0.052F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(0, 104).addBox(-4.0038F, -3.2F, 0.0F, 8.0077F, 6.4F, 0.0F, N), PartPose.offsetAndRotation(-14.425F, -17.0F, -12.8F, 1.5708F, 0.0F, 1.6145F));
        body.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(17, 104).addBox(-4.0038F, -3.2F, 0.0F, 8.0077F, 6.4F, 0.0F, N), PartPose.offsetAndRotation(14.425F, -17.0F, -12.8F, -1.5708F, 0.0F, 1.5271F));
        body.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(468, 133).addBox(-3.2F, -0.8189F, 0.0F, 6.4F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(-13.825F, -21.7F, -12.8F, -0.5457F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(481, 133).addBox(-3.2F, -0.8189F, 0.0F, 6.4F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(13.825F, -21.7F, -12.8F, -0.5457F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(411, 85).addBox(-7.6438F, -2.7091F, 0.0F, 17.7864F, 9.1115F, 0.0F, N), PartPose.offsetAndRotation(13.4098F, -27.26F, -23.38F, 1.5708F, -0.3417F, -1.6259F));
        body.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(447, 85).addBox(-10.1426F, -2.7091F, 0.0F, 17.7864F, 9.1115F, 0.0F, N), PartPose.offsetAndRotation(-13.4098F, -27.26F, -23.38F, 1.5708F, 0.3417F, 1.6259F));
        body.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(290, 91).addBox(-9.0738F, -3.8F, 0.0F, 15.5236F, 9.35F, 0.0F, N), PartPose.offsetAndRotation(13.4054F, -27.34F, -13.3F, -1.5708F, 0.0F, 1.5157F));
        body.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(322, 91).addBox(-9.0738F, -5.55F, 0.0F, 15.5236F, 9.35F, 0.0F, N), PartPose.offsetAndRotation(-13.4054F, -27.34F, -13.3F, 1.5708F, 0.0F, 1.6259F));
        body.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(0, 130).addBox(-7.7492F, -0.9028F, 0.0F, 15.4984F, 1.8055F, 0.0F, N), PartPose.offsetAndRotation(12.8083F, -29.1F, -25.6F, 0.0F, 0.3422F, 1.5708F));
        body.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(31, 130).addBox(-7.7492F, -0.9028F, 0.0F, 15.4984F, 1.8055F, 0.0F, N), PartPose.offsetAndRotation(-12.8083F, -29.1F, -25.6F, 0.0F, 0.3422F, 1.5708F));
        body.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(186, 131).addBox(-7.2002F, -0.8972F, 0.0F, 14.4003F, 1.7945F, 0.0F, N), PartPose.offsetAndRotation(12.8028F, -29.2F, -9.55F, -3.1416F, -0.0069F, 1.5708F));
        body.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(215, 131).addBox(-7.2001F, -0.8972F, 0.0F, 14.4003F, 1.7945F, 0.0F, N), PartPose.offsetAndRotation(-12.8028F, -29.2F, -9.55F, -3.1416F, -0.0069F, 1.5708F));
        body.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(0, 132).addBox(-5.3F, -0.898F, 0.0F, 10.6F, 1.796F, 0.0F, N), PartPose.offsetAndRotation(-12.2F, -37.0625F, -16.3F, -0.8939F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(22, 132).addBox(-5.3F, -0.898F, 0.0F, 10.6F, 1.796F, 0.0F, N), PartPose.offsetAndRotation(12.2F, -37.0625F, -16.3F, -0.8939F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(113, 120).addBox(-5.3F, -1.5117F, 0.0F, 10.6F, 3.0233F, 0.0F, N), PartPose.offsetAndRotation(-10.0F, -37.8125F, -16.3F, -1.4464F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(135, 120).addBox(-5.3F, -1.5117F, 0.0F, 10.6F, 3.0233F, 0.0F, N), PartPose.offsetAndRotation(10.0F, -37.8125F, -16.3F, -1.6952F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(256, 82).addBox(-8.5F, -5.3F, 0.0F, 17.0F, 10.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -38.0F, -16.3F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(360, 123).addBox(-12.9F, -1.063F, 0.0F, 25.8F, 2.126F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -37.2F, -22.3F, -0.7188F, 0.0F, 0.0F));
        body.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(452, 123).addBox(-12.9F, -1.063F, 0.0F, 25.8F, 2.126F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -37.2F, -10.3F, 2.4228F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(332, 55).addBox(-8.15F, -5.575F, 0.0F, 16.3F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(-15.5F, -16.75F, -4.025F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(365, 55).addBox(-8.15F, -5.575F, 0.0F, 16.3F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(15.5F, -16.75F, -4.025F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(0, 60).addBox(-7.5F, -5.575F, 0.0F, 15.0F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(-15.5F, -32.4F, -4.025F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(30, 60).addBox(-7.5F, -5.575F, 0.0F, 15.0F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(15.5F, -32.4F, -4.025F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(398, 55).addBox(-8.15F, -5.575F, 0.0F, 16.3F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(-15.5F, -16.75F, 7.125F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(119, 58).addBox(-8.15F, -5.575F, 0.0F, 16.3F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(15.5F, -16.75F, 7.125F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(60, 60).addBox(-7.5F, -5.575F, 0.0F, 15.0F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(-15.5F, -32.4F, 7.125F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(431, 61).addBox(-7.5F, -5.575F, 0.0F, 15.0F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(15.5F, -32.4F, 7.125F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(152, 58).addBox(-8.15F, -5.575F, 0.0F, 16.3F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(-15.5F, -16.75F, 18.275F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(185, 58).addBox(-8.15F, -5.575F, 0.0F, 16.3F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(15.5F, -16.75F, 18.275F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(461, 61).addBox(-7.5F, -5.575F, 0.0F, 15.0F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(-15.5F, -32.4F, 18.275F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(305, 67).addBox(-7.5F, -5.575F, 0.0F, 15.0F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(15.5F, -32.4F, 18.275F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(272, 58).addBox(-8.15F, -5.575F, 0.0F, 16.3F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(-15.5F, -16.75F, 29.425F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(218, 59).addBox(-8.15F, -5.575F, 0.0F, 16.3F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(15.5F, -16.75F, 29.425F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(335, 67).addBox(-7.5F, -5.575F, 0.0F, 15.0F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(-15.5F, -32.4F, 29.425F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(365, 67).addBox(-7.5F, -5.575F, 0.0F, 15.0F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(15.5F, -32.4F, 29.425F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(90, 60).addBox(-7.1011F, -5.575F, 0.0F, 14.2022F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(7.1F, -41.325F, -4.025F, -1.5708F, 0.0F, 0.0176F));
        body.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(395, 67).addBox(-7.1011F, -5.575F, 0.0F, 14.2022F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(-7.1F, -41.325F, -4.025F, -1.5708F, 0.0F, -0.0176F));
        body.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(119, 70).addBox(-7.1011F, -5.575F, 0.0F, 14.2022F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(7.1F, -41.325F, 7.125F, -1.5708F, 0.0F, 0.0176F));
        body.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(148, 70).addBox(-7.1011F, -5.575F, 0.0F, 14.2022F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(-7.1F, -41.325F, 7.125F, -1.5708F, 0.0F, -0.0176F));
        body.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(177, 70).addBox(-7.1011F, -5.575F, 0.0F, 14.2022F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(7.1F, -41.325F, 18.275F, -1.5708F, 0.0F, 0.0176F));
        body.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(251, 70).addBox(-7.1011F, -5.575F, 0.0F, 14.2022F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(-7.1F, -41.325F, 18.275F, -1.5708F, 0.0F, -0.0176F));
        body.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(206, 71).addBox(-7.1011F, -5.575F, 0.0F, 14.2022F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(7.1F, -41.325F, 29.425F, -1.5708F, 0.0F, 0.0176F));
        body.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(0, 72).addBox(-7.1011F, -5.575F, 0.0F, 14.2022F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(-7.1F, -41.325F, 29.425F, -1.5708F, 0.0F, -0.0176F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(272, 129).addBox(-12.8F, -9.0F, -35.2F, 25.6F, 1.4F, 0.0F, N)
            .texOffs(219, 129).addBox(-13.1F, -18.6F, -35.2F, 26.2F, 1.2F, 0.0F, N)
            .texOffs(328, 137).addBox(-12.4F, -19.1F, -35.2F, 24.8F, 0.5F, 0.0F, N)
            .texOffs(95, 137).addBox(-15.5F, -40.745F, -9.6F, 31.0F, 0.845F, 0.0F, N)
            .texOffs(157, 137).addBox(-15.045F, -41.2F, -9.6F, 30.09F, 0.455F, 0.0F, N), PartPose.ZERO);
        body_detail.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(486, 138).addBox(-2.4033F, -0.05F, 0.0F, 4.8065F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(14.475F, -10.6F, -26.65F, -1.5708F, 0.0F, 1.6228F));
        body_detail.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(444, 138).addBox(-3.854F, -0.0501F, 0.0F, 7.8078F, 0.1003F, 0.0F, N), PartPose.offsetAndRotation(-14.425F, -16.85F, -26.65F, -1.5254F, 0.0F, -1.5254F));
        body_detail.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(460, 138).addBox(-3.9539F, -0.0501F, 0.0F, 7.8078F, 0.1003F, 0.0F, N), PartPose.offsetAndRotation(14.425F, -16.85F, -26.65F, -1.5254F, 0.0F, 1.5254F));
        body_detail.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(18, 139).addBox(-0.9044F, -0.0721F, 0.0F, 1.8088F, 0.1441F, 0.0F, N), PartPose.offsetAndRotation(-13.825F, -21.4F, -26.65F, -0.7668F, 0.0F, -1.0251F));
        body_detail.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(22, 139).addBox(-0.9044F, -0.0721F, 0.0F, 1.8088F, 0.1441F, 0.0F, N), PartPose.offsetAndRotation(13.825F, -21.4F, -26.65F, -0.7668F, 0.0F, 1.0251F));
        body_detail.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(424, 129).addBox(-7.7597F, -0.3F, -0.3F, 15.5193F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(13.1283F, -29.1F, -25.6F, -1.5708F, 0.3417F, 1.5157F));
        body_detail.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(457, 129).addBox(-7.7596F, -0.3F, -0.3F, 15.5193F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-13.1283F, -29.1F, -25.6F, -1.5708F, 0.3417F, 1.6259F));
        body_detail.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(93, 130).addBox(-7.2112F, -0.3F, -0.3F, 14.4222F, 0.6F, 0.6F, NSEU), PartPose.offsetAndRotation(13.1228F, -29.2F, -9.55F, -1.5708F, -0.0069F, 1.5157F));
        body_detail.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(155, 131).addBox(-7.2111F, -0.3F, -0.3F, 14.4222F, 0.6F, 0.6F, NSEU), PartPose.offsetAndRotation(-13.1228F, -29.2F, -9.55F, -1.5708F, -0.0069F, 1.6259F));
        body_detail.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(30, 136).addBox(-1.0742F, -0.3605F, 0.0F, 2.3282F, 1.0816F, 0.0F, N), PartPose.offsetAndRotation(12.4333F, -36.8417F, -22.0667F, 1.5012F, -0.6451F, -2.4228F));
        body_detail.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(44, 134).addBox(-2.5703F, -0.7198F, 0.0F, 4.8867F, 1.0797F, 0.0F, N), PartPose.offsetAndRotation(10.9667F, -37.3417F, -22.0667F, -0.898F, 0.2906F, 0.3488F));
        body_detail.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(35, 136).addBox(-1.254F, -0.3605F, 0.0F, 2.3282F, 1.0816F, 0.0F, N), PartPose.offsetAndRotation(-12.4333F, -36.8417F, -22.0667F, 1.5012F, 0.6451F, 2.4228F));
        body_detail.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(54, 134).addBox(-2.3165F, -0.7198F, 0.0F, 4.8867F, 1.0797F, 0.0F, N), PartPose.offsetAndRotation(-10.9667F, -37.3417F, -22.0667F, -0.898F, -0.2906F, -0.3488F));
        body_detail.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(40, 136).addBox(-1.254F, -0.3605F, 0.0F, 2.3282F, 1.0816F, 0.0F, N), PartPose.offsetAndRotation(12.4333F, -36.8417F, -10.5333F, -1.6404F, -0.6451F, 0.7188F));
        body_detail.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(45, 136).addBox(-1.0743F, -0.3605F, 0.0F, 2.3282F, 1.0816F, 0.0F, N), PartPose.offsetAndRotation(-12.4333F, -36.8417F, -10.5333F, -1.6404F, 0.6451F, -0.7188F));
        body_detail.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(163, 135).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSWDU), PartPose.offsetAndRotation(14.3F, -6.0F, -23.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(170, 135).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.3F, -6.0F, -23.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(177, 135).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.3F, -6.0F, -23.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(184, 135).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.3F, -6.0F, -23.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(191, 135).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.3F, -6.0F, -23.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(198, 135).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.3F, -6.0F, -23.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(205, 135).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.3F, -6.0F, -23.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(212, 135).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.3F, -6.0F, -23.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(219, 135).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.3F, -6.0F, -23.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(226, 135).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.3F, -6.0F, -23.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(233, 135).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSEDU), PartPose.offsetAndRotation(14.3F, -6.0F, -23.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(240, 135).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSWDU), PartPose.offsetAndRotation(-14.3F, -6.0F, -23.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(247, 135).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.3F, -6.0F, -23.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(254, 135).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.3F, -6.0F, -23.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(261, 135).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.3F, -6.0F, -23.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(268, 135).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.3F, -6.0F, -23.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(275, 135).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.3F, -6.0F, -23.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(282, 135).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.3F, -6.0F, -23.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(289, 135).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.3F, -6.0F, -23.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(296, 135).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.3F, -6.0F, -23.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(303, 135).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.3F, -6.0F, -23.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(310, 135).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSEDU), PartPose.offsetAndRotation(-14.3F, -6.0F, -23.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(25, 138).addBox(-5.575F, -0.4799F, 0.0F, 11.15F, 0.9597F, 0.0F, N), PartPose.offsetAndRotation(-15.2725F, -40.3225F, -4.025F, -0.4939F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(48, 138).addBox(-5.575F, -0.4799F, 0.0F, 11.15F, 0.9597F, 0.0F, N), PartPose.offsetAndRotation(15.2725F, -40.3225F, -4.025F, -0.4939F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(71, 138).addBox(-5.575F, -0.4799F, 0.0F, 11.15F, 0.9597F, 0.0F, N), PartPose.offsetAndRotation(-14.6225F, -40.9725F, -4.025F, -1.0769F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(94, 138).addBox(-5.575F, -0.4799F, 0.0F, 11.15F, 0.9597F, 0.0F, N), PartPose.offsetAndRotation(14.6225F, -40.9725F, -4.025F, -1.0769F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(117, 138).addBox(-5.575F, -0.4799F, 0.0F, 11.15F, 0.9597F, 0.0F, N), PartPose.offsetAndRotation(-15.2725F, -40.3225F, 7.125F, -0.4939F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(140, 138).addBox(-5.575F, -0.4799F, 0.0F, 11.15F, 0.9597F, 0.0F, N), PartPose.offsetAndRotation(15.2725F, -40.3225F, 7.125F, -0.4939F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(163, 138).addBox(-5.575F, -0.4799F, 0.0F, 11.15F, 0.9597F, 0.0F, N), PartPose.offsetAndRotation(-14.6225F, -40.9725F, 7.125F, -1.0769F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(186, 138).addBox(-5.575F, -0.4799F, 0.0F, 11.15F, 0.9597F, 0.0F, N), PartPose.offsetAndRotation(14.6225F, -40.9725F, 7.125F, -1.0769F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(209, 138).addBox(-5.575F, -0.4799F, 0.0F, 11.15F, 0.9597F, 0.0F, N), PartPose.offsetAndRotation(-15.2725F, -40.3225F, 18.275F, -0.4939F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(232, 138).addBox(-5.575F, -0.4799F, 0.0F, 11.15F, 0.9597F, 0.0F, N), PartPose.offsetAndRotation(15.2725F, -40.3225F, 18.275F, -0.4939F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(255, 138).addBox(-5.575F, -0.4799F, 0.0F, 11.15F, 0.9597F, 0.0F, N), PartPose.offsetAndRotation(-14.6225F, -40.9725F, 18.275F, -1.0769F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(278, 138).addBox(-5.575F, -0.4799F, 0.0F, 11.15F, 0.9597F, 0.0F, N), PartPose.offsetAndRotation(14.6225F, -40.9725F, 18.275F, -1.0769F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(301, 138).addBox(-5.575F, -0.4799F, 0.0F, 11.15F, 0.9597F, 0.0F, N), PartPose.offsetAndRotation(-15.2725F, -40.3225F, 29.425F, -0.4939F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(324, 138).addBox(-5.575F, -0.4799F, 0.0F, 11.15F, 0.9597F, 0.0F, N), PartPose.offsetAndRotation(15.2725F, -40.3225F, 29.425F, -0.4939F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(347, 138).addBox(-5.575F, -0.4799F, 0.0F, 11.15F, 0.9597F, 0.0F, N), PartPose.offsetAndRotation(-14.6225F, -40.9725F, 29.425F, -1.0769F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(370, 138).addBox(-5.575F, -0.4799F, 0.0F, 11.15F, 0.9597F, 0.0F, N), PartPose.offsetAndRotation(14.6225F, -40.9725F, 29.425F, -1.0769F, -1.5708F, 0.0F));
        PartDefinition hood = body.addOrReplaceChild("hood", CubeListBuilder.create(), PartPose.offset(0.0F, -22.35F, -26.7F));
        hood.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(182, 124).addBox(-6.8532F, -1.0683F, 0.0F, 13.3094F, 2.1477F, 0.0F, N), PartPose.offsetAndRotation(-6.425F, 2.8F, -7.7F, -0.8462F, 0.0007F, -0.0383F));
        hood.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(209, 124).addBox(-6.4562F, -1.0683F, 0.0F, 13.3094F, 2.1477F, 0.0F, N), PartPose.offsetAndRotation(6.425F, 2.8F, -7.7F, -0.8462F, -0.0007F, 0.0383F));
        hood.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(235, 110).addBox(-6.7125F, -2.0777F, 0.0F, 13.4044F, 4.1761F, 0.0F, N), PartPose.offsetAndRotation(-6.675F, 1.5375F, -4.9F, -1.2964F, 0.0015F, -0.0314F));
        hood.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(0, 111).addBox(-6.6919F, -2.0777F, 0.0F, 13.4044F, 4.1761F, 0.0F, N), PartPose.offsetAndRotation(6.675F, 1.5375F, -4.9F, -1.2964F, -0.0015F, 0.0314F));
        hood.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(59, 120).addBox(-6.7127F, -1.5041F, 0.0F, 13.4255F, 3.0082F, 0.0F, N), PartPose.offsetAndRotation(-6.7F, 0.575F, -1.45F, -1.3017F, 0.0F, -0.0261F));
        hood.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(86, 120).addBox(-6.7127F, -1.5041F, 0.0F, 13.4255F, 3.0082F, 0.0F, N), PartPose.offsetAndRotation(6.7F, 0.575F, -1.45F, -1.3017F, 0.0F, 0.0261F));
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(192, 94).addBox(0.0F, -17.4F, -35.7F, 9.8F, 7.2F, 1.1F, NSEDU)
            .texOffs(214, 94).addBox(-9.8F, -17.4F, -35.7F, 9.8F, 7.2F, 1.1F, NSWDU)
            .texOffs(498, 126).addBox(-1.9F, -14.7F, -36.1F, 3.8F, 1.8F, 0.6F, NWEDU)
            .texOffs(222, 83).addBox(10.0F, -17.6F, -35.6F, 3.0F, 7.8F, 1.2F, CubeDeformation.NONE)
            .texOffs(340, 120).addBox(10.25F, -12.8F, -35.82F, 2.5F, 2.6F, 0.62F, NWEDU)
            .texOffs(84, 84).addBox(-13.0F, -17.6F, -35.6F, 3.0F, 7.8F, 1.2F, CubeDeformation.NONE)
            .texOffs(347, 120).addBox(-12.75F, -12.8F, -35.82F, 2.5F, 2.6F, 0.62F, NWEDU)
            .texOffs(50, 104).addBox(0.0F, -9.0F, -37.0F, 12.8F, 4.0F, 1.8F, NSEDU)
            .texOffs(286, 109).addBox(-12.8F, -9.0F, -37.0F, 12.8F, 4.0F, 1.8F, NSWDU)
            .texOffs(189, 120).addBox(-3.4F, -8.1F, -37.05F, 6.8F, 3.4F, 0.3F, NSWEU)
            .texOffs(275, 120).addBox(-3.0F, -7.7F, -37.25F, 6.0F, 2.6F, 0.4F, NWEDU)
            .texOffs(93, 84).addBox(17.0F, -32.6F, -24.2F, 2.0F, 8.0F, 1.4F, CubeDeformation.NONE)
            .texOffs(169, 110).addBox(17.2F, -32.3F, -22.85F, 1.6F, 4.98F, 0.15F, SE)
            .texOffs(135, 127).addBox(17.2F, -27.0F, -22.85F, 1.6F, 2.1F, 0.15F, SE)
            .texOffs(100, 84).addBox(-19.0F, -32.6F, -24.2F, 2.0F, 8.0F, 1.4F, CubeDeformation.NONE)
            .texOffs(173, 110).addBox(-18.8F, -32.3F, -22.85F, 1.6F, 4.98F, 0.15F, SE)
            .texOffs(139, 127).addBox(-18.8F, -27.0F, -22.85F, 1.6F, 2.1F, 0.15F, SE)
            .texOffs(0, 84).addBox(-13.0F, -22.0F, -26.0F, 26.0F, 9.6F, 0.6F, NSU)
            .texOffs(364, 108).addBox(-13.0F, -23.6F, -28.2F, 26.0F, 1.2F, 4.4F, CubeDeformation.NONE)
            .texOffs(177, 110).addBox(-13.0F, -22.4F, -27.0F, 26.0F, 2.2F, 2.8F, NS)
            .texOffs(453, 115).addBox(-13.0F, -20.2F, -27.0F, 26.0F, 1.6F, 2.0F, NSWU)
            .texOffs(251, 115).addBox(4.0F, -24.6F, -26.2F, 6.0F, 1.6F, 2.7F, NSWED)
            .texOffs(29, 72).addBox(-3.2F, -17.0F, -25.0F, 6.4F, 4.6F, 7.0F, SWED)
            .texOffs(74, 95).addBox(-15.4F, -20.3F, 35.0F, 2.5F, 8.2F, 0.58F, SWEDU)
            .texOffs(419, 95).addBox(12.9F, -20.3F, 35.0F, 2.5F, 8.2F, 0.58F, SWEDU)
            .texOffs(148, 103).addBox(4.75F, -8.0F, 34.6F, 9.65F, 3.0F, 3.4F, NSEDU)
            .texOffs(202, 103).addBox(-4.75F, -8.0F, 34.6F, 9.5F, 3.0F, 3.4F, NSDU)
            .texOffs(175, 103).addBox(-14.4F, -8.0F, 34.6F, 9.65F, 3.0F, 3.4F, NSWDU)
            .texOffs(204, 120).addBox(-3.4F, -8.2F, 37.85F, 6.8F, 3.4F, 0.3F, CubeDeformation.NONE)
            .texOffs(288, 120).addBox(-3.0F, -7.8F, 37.95F, 6.0F, 2.6F, 0.4F, SWEDU)
            .texOffs(124, 103).addBox(10.0F, -8.4F, 30.4F, 5.2F, 6.6F, 0.5F, CubeDeformation.NONE)
            .texOffs(136, 103).addBox(-15.2F, -8.4F, 30.4F, 5.2F, 6.6F, 0.5F, NSWEU)
            .texOffs(16, 32).addBox(0.0F, -26.25F, -9.4F, 14.7F, 13.85F, 0.6F, SU)
            .texOffs(470, 34).addBox(0.0F, -40.2F, -9.4F, 14.7F, 13.95F, 0.6F, S)
            .texOffs(332, 37).addBox(-14.7F, -26.25F, -9.4F, 14.7F, 13.85F, 0.6F, SU)
            .texOffs(363, 40).addBox(-14.7F, -40.2F, -9.4F, 14.7F, 13.95F, 0.6F, S)
            .texOffs(340, 0).addBox(-14.4F, -27.6F, -7.6F, 4.6F, 15.2F, 5.8F, SED)
            .texOffs(77, 45).addBox(-14.4F, -38.6F, -7.6F, 4.5F, 9.2F, 5.8F, SE)
            .texOffs(361, 0).addBox(-14.4F, -27.6F, -1.4F, 4.6F, 15.2F, 5.8F, SED)
            .texOffs(98, 45).addBox(-14.4F, -38.6F, -1.4F, 4.5F, 9.2F, 5.8F, SE)
            .texOffs(425, 104).addBox(9.6F, -36.4F, 5.2F, 1.6F, 4.0F, 1.2F, NSWU), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(470, 18).addBox(-10.2498F, -10.0693F, 0.0F, 18.7589F, 15.5681F, 0.0F, N), PartPose.offsetAndRotation(13.0079F, -26.3752F, -18.0F, 1.5708F, -1.5599F, -1.6259F));
        trim.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(340, 21).addBox(-8.5091F, -10.0693F, 0.0F, 18.7589F, 15.5681F, 0.0F, N), PartPose.offsetAndRotation(-13.0079F, -26.3752F, -18.0F, 1.5708F, 1.5599F, 1.6259F));
        trim.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(56, 72).addBox(-5.72F, -6.3296F, 0.0F, 12.8F, 11.6176F, 0.0F, N), PartPose.offsetAndRotation(13.1318F, -28.669F, -19.48F, -0.0551F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(82, 72).addBox(-7.08F, -6.3296F, 0.0F, 12.8F, 11.6176F, 0.0F, N), PartPose.offsetAndRotation(-13.1318F, -28.669F, -19.48F, -0.0551F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(228, 28).addBox(-12.911F, -7.7492F, 0.0F, 25.8221F, 15.4984F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -29.0597F, -25.487F, -0.3422F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(454, 49).addBox(-12.4F, -6.0F, 0.0F, 24.8F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -36.15F, -16.3F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(502, 103).addBox(-1.4F, -2.0F, -0.8F, 2.8F, 4.0F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.0F, -7.0F, -35.6F, 0.0F, -0.3491F, 0.0F));
        trim.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(483, 85).addBox(13.4F, 12.0F, -8.2F, 1.7F, 9.0F, 1.0F, CubeDeformation.NONE)
            .texOffs(489, 85).addBox(-15.2F, 12.0F, -8.2F, 1.7F, 9.0F, 1.0F, CubeDeformation.NONE)
            .texOffs(432, 95).addBox(0.0F, 18.0F, -12.4F, 13.0F, 7.4F, 0.6F, NSEU)
            .texOffs(256, 93).addBox(0.0F, 10.4F, -12.4F, 13.0F, 7.6F, 0.6F, NSE)
            .texOffs(460, 95).addBox(-13.0F, 18.0F, -12.4F, 13.0F, 7.4F, 0.6F, NSWU)
            .texOffs(120, 94).addBox(-13.0F, 10.4F, -12.4F, 13.0F, 7.6F, 0.6F, NS)
            .texOffs(488, 95).addBox(3.7F, 13.3F, -14.4F, 6.6F, 5.2F, 2.0F, W)
            .texOffs(330, 101).addBox(-10.3F, 13.3F, -14.4F, 6.6F, 5.2F, 2.0F, E)
            .texOffs(316, 109).addBox(0.0F, 14.4F, -38.6F, 10.6F, 5.2F, 0.8F, NSEDU)
            .texOffs(339, 109).addBox(-10.6F, 14.4F, -38.6F, 10.6F, 5.2F, 0.8F, NSWDU)
            .texOffs(27, 111).addBox(0.0F, 14.8F, -41.3F, 10.5F, 4.4F, 0.3F, NSEDU)
            .texOffs(229, 115).addBox(-10.5F, 14.8F, -41.3F, 10.5F, 4.4F, 0.3F, NSWDU)
            .texOffs(348, 79).addBox(5.0F, -1.75F, -12.4F, 9.7F, 10.95F, 0.8F, NS)
            .texOffs(369, 79).addBox(5.0F, -12.5F, -12.4F, 9.7F, 10.75F, 0.8F, NS)
            .texOffs(390, 79).addBox(5.0F, -23.5F, -12.4F, 9.7F, 11.0F, 0.8F, NSE)
            .texOffs(108, 82).addBox(5.0F, -34.4F, -12.4F, 9.7F, 10.9F, 0.8F, NSED)
            .texOffs(448, 73).addBox(-5.0F, -1.75F, -12.4F, 10.0F, 10.95F, 0.8F, NS)
            .texOffs(470, 73).addBox(-5.0F, -12.5F, -12.4F, 10.0F, 10.75F, 0.8F, NS)
            .texOffs(304, 79).addBox(-5.0F, -23.5F, -12.4F, 10.0F, 11.0F, 0.8F, NS)
            .texOffs(326, 79).addBox(-5.0F, -34.4F, -12.4F, 10.0F, 10.9F, 0.8F, NS)
            .texOffs(129, 82).addBox(-14.7F, -1.75F, -12.4F, 9.7F, 10.95F, 0.8F, NS)
            .texOffs(150, 82).addBox(-14.7F, -12.5F, -12.4F, 9.7F, 10.75F, 0.8F, NS)
            .texOffs(171, 82).addBox(-14.7F, -23.5F, -12.4F, 9.7F, 11.0F, 0.8F, NSW)
            .texOffs(235, 82).addBox(-14.7F, -34.4F, -12.4F, 9.7F, 10.9F, 0.8F, NSW)
            .texOffs(139, 30).addBox(3.0F, -16.0F, -13.4F, 10.0F, 13.4F, 1.0F, NW)
            .texOffs(310, 43).addBox(3.0F, -29.6F, -13.4F, 10.0F, 13.6F, 1.0F, NWD)
            .texOffs(228, 44).addBox(3.4F, -16.0F, -15.8F, 9.0F, 13.0F, 1.8F, NW)
            .texOffs(250, 44).addBox(3.4F, -29.0F, -15.8F, 9.0F, 13.0F, 1.8F, NSWD)
            .texOffs(34, 104).addBox(4.8F, -28.4F, -17.4F, 6.2F, 5.0F, 1.6F, NWDU)
            .texOffs(236, 94).addBox(-13.1F, -8.2F, -14.6F, 7.2F, 5.9F, 2.2F, ED)
            .texOffs(0, 95).addBox(-13.28F, -8.2F, -16.0F, 7.56F, 6.7F, 1.6F, NED)
            .texOffs(19, 95).addBox(-13.1F, -20.2F, -14.6F, 7.2F, 5.9F, 2.2F, EDU)
            .texOffs(38, 95).addBox(-13.28F, -20.2F, -16.0F, 7.56F, 6.7F, 1.6F, NEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(502, 109).addBox(-1.4F, -2.0F, -0.8F, 2.8F, 4.0F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.0F, -7.0F, -35.6F, 0.0F, 0.3491F, 0.0F));
        trim.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(424, 115).addBox(-1.6849F, -2.25F, -7.6F, 3.3698F, 4.5F, 0.2F, NSWDU), PartPose.offsetAndRotation(12.05F, -6.0F, -23.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(424, 115).addBox(-1.6849F, -2.25F, -7.6F, 3.3698F, 4.5F, 0.2F, NSD), PartPose.offsetAndRotation(12.05F, -6.0F, -23.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(424, 115).addBox(-1.6849F, -2.25F, -7.6F, 3.3698F, 4.5F, 0.2F, NSD), PartPose.offsetAndRotation(12.05F, -6.0F, -23.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(424, 115).addBox(-1.6849F, -2.25F, -7.6F, 3.3698F, 4.5F, 0.2F, NSD), PartPose.offsetAndRotation(12.05F, -6.0F, -23.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(424, 115).addBox(-1.6849F, -2.25F, -7.6F, 3.3698F, 4.5F, 0.2F, NSD), PartPose.offsetAndRotation(12.05F, -6.0F, -23.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(424, 115).addBox(-1.6849F, -2.25F, -7.6F, 3.3698F, 4.5F, 0.2F, NSD), PartPose.offsetAndRotation(12.05F, -6.0F, -23.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(424, 115).addBox(-1.6849F, -2.25F, -7.6F, 3.3698F, 4.5F, 0.2F, NSD), PartPose.offsetAndRotation(12.05F, -6.0F, -23.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(424, 115).addBox(-1.6849F, -2.25F, -7.6F, 3.3698F, 4.5F, 0.2F, NSEDU), PartPose.offsetAndRotation(12.05F, -6.0F, -23.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(47, 32).addBox(-7.4F, -7.4F, 0.0F, 14.8F, 14.8F, 0.0F, N), PartPose.offsetAndRotation(9.8F, -6.0F, -23.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(424, 115).addBox(-1.6849F, -2.25F, -7.6F, 3.3698F, 4.5F, 0.2F, NSWDU), PartPose.offsetAndRotation(-12.05F, -6.0F, -23.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(424, 115).addBox(-1.6849F, -2.25F, -7.6F, 3.3698F, 4.5F, 0.2F, NSU), PartPose.offsetAndRotation(-12.05F, -6.0F, -23.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(424, 115).addBox(-1.6849F, -2.25F, -7.6F, 3.3698F, 4.5F, 0.2F, NSU), PartPose.offsetAndRotation(-12.05F, -6.0F, -23.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(424, 115).addBox(-1.6849F, -2.25F, -7.6F, 3.3698F, 4.5F, 0.2F, NSU), PartPose.offsetAndRotation(-12.05F, -6.0F, -23.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(424, 115).addBox(-1.6849F, -2.25F, -7.6F, 3.3698F, 4.5F, 0.2F, NSU), PartPose.offsetAndRotation(-12.05F, -6.0F, -23.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(424, 115).addBox(-1.6849F, -2.25F, -7.6F, 3.3698F, 4.5F, 0.2F, NSU), PartPose.offsetAndRotation(-12.05F, -6.0F, -23.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(424, 115).addBox(-1.6849F, -2.25F, -7.6F, 3.3698F, 4.5F, 0.2F, NSU), PartPose.offsetAndRotation(-12.05F, -6.0F, -23.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(424, 115).addBox(-1.6849F, -2.25F, -7.6F, 3.3698F, 4.5F, 0.2F, NSEDU), PartPose.offsetAndRotation(-12.05F, -6.0F, -23.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(394, 40).addBox(-7.4F, -7.4F, 0.0F, 14.8F, 14.8F, 0.0F, N), PartPose.offsetAndRotation(-9.8F, -6.0F, -23.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(54, 116).addBox(-32.0F, -8.0F, -6.7F, 13.25F, 1.8F, 1.4F, NSWDU)
            .texOffs(84, 116).addBox(-18.75F, -8.0F, -6.7F, 13.25F, 1.8F, 1.4F, NSU)
            .texOffs(483, 119).addBox(-5.5F, -8.0F, -6.7F, 13.0F, 1.8F, 1.4F, NSU)
            .texOffs(114, 116).addBox(7.5F, -8.0F, -6.7F, 13.25F, 1.8F, 1.4F, NSU)
            .texOffs(144, 116).addBox(20.75F, -8.0F, -6.7F, 13.25F, 1.8F, 1.4F, NSEDU)
            .texOffs(361, 119).addBox(-32.0F, -8.0F, 5.3F, 13.25F, 1.8F, 1.4F, NSWDU)
            .texOffs(391, 119).addBox(-18.75F, -8.0F, 5.3F, 13.25F, 1.8F, 1.4F, NSU)
            .texOffs(30, 120).addBox(-5.5F, -8.0F, 5.3F, 13.0F, 1.8F, 1.4F, NSU)
            .texOffs(453, 119).addBox(7.5F, -8.0F, 5.3F, 13.25F, 1.8F, 1.4F, NSU)
            .texOffs(0, 120).addBox(20.75F, -8.0F, 5.3F, 13.25F, 1.8F, 1.4F, NSEDU)
            .texOffs(219, 120).addBox(-19.2F, -16.55F, -10.6F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(233, 120).addBox(-19.2F, -16.55F, -4.4F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(247, 120).addBox(-19.2F, -16.55F, 3.4F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(261, 120).addBox(-19.2F, -16.55F, 9.6F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(192, 83).addBox(-24.8F, -22.8F, 12.8F, 6.55F, 9.8F, 0.5F, NSWDU)
            .texOffs(207, 83).addBox(-18.25F, -22.8F, 12.8F, 6.65F, 9.8F, 0.5F, NEDU)
            .texOffs(54, 84).addBox(-24.8F, -22.8F, -13.3F, 6.55F, 9.8F, 0.5F, NSWDU)
            .texOffs(69, 84).addBox(-18.25F, -22.8F, -13.3F, 6.65F, 9.8F, 0.5F, NSEDU)
            .texOffs(123, 127).addBox(-23.6F, -16.2F, 12.6F, 2.4F, 2.4F, 0.3F, NED)
            .texOffs(129, 127).addBox(-23.6F, -16.2F, -12.9F, 2.4F, 2.4F, 0.3F, SED)
            .texOffs(228, 103).addBox(7.0F, -32.8F, -15.77F, 11.4F, 6.4F, 0.3F, NWEDU)
            .texOffs(456, 103).addBox(7.4F, -32.4F, -15.82F, 10.6F, 5.6F, 0.42F, NWDU)
            .texOffs(432, 103).addBox(7.0F, -32.8F, 15.47F, 11.4F, 6.4F, 0.3F, SWEDU)
            .texOffs(479, 103).addBox(7.4F, -32.4F, 15.42F, 10.6F, 5.6F, 0.42F, SEU)
            .texOffs(301, 120).addBox(-19.0F, -40.8F, -0.9F, 4.0F, 2.2F, 1.8F, NSWED)
            .texOffs(366, 100).addBox(20.0F, -38.4F, -14.4F, 10.0F, 4.8F, 3.0F, SWEU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(117, 127).addBox(6.0F, -21.8F, -19.95F, 2.0F, 1.6F, 0.75F, NSWED), PartPose.offsetAndRotation(0.0F, -10.2509F, 7.0386F, 0.4363F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(57, 95).addBox(-3.5F, -3.35F, -0.7F, 7.0F, 6.7F, 1.4F, NWU), PartPose.offsetAndRotation(7.0F, -15.1F, -16.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(175, 45).addBox(3.6F, -26.5F, -13.7F, 6.8F, 11.1F, 1.4F, NSWED)
            .texOffs(495, 85).addBox(9.6F, -24.5F, -14.5F, 1.0F, 7.9F, 2.0F, NWED)
            .texOffs(501, 85).addBox(3.4F, -24.5F, -14.5F, 1.0F, 7.9F, 2.0F, NWED)
            .texOffs(309, 115).addBox(4.9F, -30.8F, -13.9F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE)
            .texOffs(192, 45).addBox(-10.4F, -26.5F, -13.7F, 6.8F, 11.1F, 1.4F, NSWED)
            .texOffs(354, 91).addBox(-4.4F, -24.5F, -14.5F, 1.0F, 7.9F, 2.0F, NWED)
            .texOffs(360, 91).addBox(-10.6F, -24.5F, -14.5F, 1.0F, 7.9F, 2.0F, NWED)
            .texOffs(321, 115).addBox(-9.1F, -30.8F, -13.9F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 2.4079F, -3.4903F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(402, 95).addBox(-3.5F, -3.35F, -0.7F, 7.0F, 6.7F, 1.4F, NWEU), PartPose.offsetAndRotation(-7.0F, -15.1F, -16.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(157, 120).addBox(-3.6F, -1.6F, -0.2F, 7.2F, 3.2F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(6.0F, -33.8F, -20.4F, -1.8151F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(173, 120).addBox(-3.6F, -1.6F, -0.2F, 7.2F, 3.2F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(-6.0F, -33.8F, -20.4F, -1.8151F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(161, 110).addBox(-1.707F, -2.875F, -7.7F, 3.4141F, 5.75F, 0.2F, NSWDU), PartPose.offsetAndRotation(12.425F, -6.0F, 22.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(161, 110).addBox(-1.707F, -2.875F, -7.7F, 3.4141F, 5.75F, 0.2F, NSD), PartPose.offsetAndRotation(12.425F, -6.0F, 22.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(161, 110).addBox(-1.707F, -2.875F, -7.7F, 3.4141F, 5.75F, 0.2F, NSD), PartPose.offsetAndRotation(12.425F, -6.0F, 22.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(161, 110).addBox(-1.707F, -2.875F, -7.7F, 3.4141F, 5.75F, 0.2F, N), PartPose.offsetAndRotation(12.425F, -6.0F, 22.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(161, 110).addBox(-1.707F, -2.875F, -7.7F, 3.4141F, 5.75F, 0.2F, N), PartPose.offsetAndRotation(12.425F, -6.0F, 22.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(161, 110).addBox(-1.707F, -2.875F, -7.7F, 3.4141F, 5.75F, 0.2F, NSD), PartPose.offsetAndRotation(12.425F, -6.0F, 22.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(161, 110).addBox(-1.707F, -2.875F, -7.7F, 3.4141F, 5.75F, 0.2F, NSD), PartPose.offsetAndRotation(12.425F, -6.0F, 22.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(161, 110).addBox(-1.707F, -2.875F, -7.7F, 3.4141F, 5.75F, 0.2F, NSEDU), PartPose.offsetAndRotation(12.425F, -6.0F, 22.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(424, 40).addBox(-7.5F, -7.5F, 0.0F, 15.0F, 15.0F, 0.0F, N), PartPose.offsetAndRotation(9.55F, -6.0F, 22.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(161, 110).addBox(-1.707F, -2.875F, -7.7F, 3.4141F, 5.75F, 0.2F, NSWDU), PartPose.offsetAndRotation(-12.425F, -6.0F, 22.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(161, 110).addBox(-1.707F, -2.875F, -7.7F, 3.4141F, 5.75F, 0.2F, NSU), PartPose.offsetAndRotation(-12.425F, -6.0F, 22.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(161, 110).addBox(-1.707F, -2.875F, -7.7F, 3.4141F, 5.75F, 0.2F, NSU), PartPose.offsetAndRotation(-12.425F, -6.0F, 22.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(161, 110).addBox(-1.707F, -2.875F, -7.7F, 3.4141F, 5.75F, 0.2F, NU), PartPose.offsetAndRotation(-12.425F, -6.0F, 22.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(161, 110).addBox(-1.707F, -2.875F, -7.7F, 3.4141F, 5.75F, 0.2F, NU), PartPose.offsetAndRotation(-12.425F, -6.0F, 22.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(161, 110).addBox(-1.707F, -2.875F, -7.7F, 3.4141F, 5.75F, 0.2F, NSU), PartPose.offsetAndRotation(-12.425F, -6.0F, 22.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(161, 110).addBox(-1.707F, -2.875F, -7.7F, 3.4141F, 5.75F, 0.2F, NSU), PartPose.offsetAndRotation(-12.425F, -6.0F, 22.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(161, 110).addBox(-1.707F, -2.875F, -7.7F, 3.4141F, 5.75F, 0.2F, NSEDU), PartPose.offsetAndRotation(-12.425F, -6.0F, 22.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(280, 43).addBox(-7.5F, -7.5F, 0.0F, 15.0F, 15.0F, 0.0F, N), PartPose.offsetAndRotation(-9.55F, -6.0F, 22.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(79, 111).addBox(-6.5F, -2.5F, 0.0F, 13.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(15.6F, -16.5F, -2.5F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(105, 111).addBox(-6.5F, -2.5F, 0.0F, 13.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(-15.6F, -16.5F, -2.5F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(362, 114).addBox(-6.5F, -2.5F, 0.0F, 13.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(15.6F, -16.5F, 10.5F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(388, 114).addBox(-6.5F, -2.5F, 0.0F, 13.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(-15.6F, -16.5F, 10.5F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(177, 115).addBox(-6.5F, -2.5F, 0.0F, 13.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(15.6F, -16.5F, 23.5F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(203, 115).addBox(-6.5F, -2.5F, 0.0F, 13.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(-15.6F, -16.5F, 23.5F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(343, 115).addBox(-2.2F, -2.5F, 0.0F, 4.4F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(15.6F, -16.5F, 32.2F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(352, 115).addBox(-2.2F, -2.5F, 0.0F, 4.4F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(-15.6F, -16.5F, 32.2F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(382, 0).addBox(-10.85F, -9.8F, 0.0F, 21.7F, 19.6F, 0.0F, N), PartPose.offsetAndRotation(15.62F, -29.8F, 1.85F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(426, 0).addBox(-10.85F, -9.8F, 0.0F, 21.7F, 19.6F, 0.0F, N), PartPose.offsetAndRotation(15.62F, -29.8F, 23.55F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(382, 20).addBox(-10.85F, -9.8F, 0.0F, 21.7F, 19.6F, 0.0F, N), PartPose.offsetAndRotation(-15.62F, -29.8F, 1.85F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(426, 20).addBox(-10.85F, -9.8F, 0.0F, 21.7F, 19.6F, 0.0F, N), PartPose.offsetAndRotation(-15.62F, -29.8F, 23.55F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(16, 0).addBox(-15.2F, -16.0F, 0.0F, 30.4F, 32.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -24.6F, 34.9F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(119, 45).addBox(-13.9F, -6.125F, 0.0F, 27.8F, 12.25F, 0.0F, N), PartPose.offsetAndRotation(6.275F, -23.3F, 35.05F, -3.1416F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(271, 102).addBox(-3.7F, -3.9F, 0.0F, 7.4F, 7.8F, 0.0F, N), PartPose.offsetAndRotation(6.7F, -31.5F, 34.9F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(0, 47).addBox(-13.9F, -6.125F, 0.0F, 27.8F, 12.25F, 0.0F, N), PartPose.offsetAndRotation(-6.275F, -23.3F, 35.05F, -3.1416F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(81, 103).addBox(-3.7F, -3.9F, 0.0F, 7.4F, 7.8F, 0.0F, N), PartPose.offsetAndRotation(-6.7F, -31.5F, 34.9F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(354, 120).addBox(-0.8448F, -2.6F, -0.5F, 1.6896F, 2.6F, 1.0F, ND), PartPose.offsetAndRotation(0.0F, -42.0F, 10.0F, -1.5708F, 0.3142F, 0.0F));
        trim.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(354, 120).addBox(-0.8448F, -2.6F, -0.5F, 1.6896F, 2.6F, 1.0F, ND), PartPose.offsetAndRotation(0.0F, -42.0F, 10.0F, -1.5708F, 0.9425F, 0.0F));
        trim.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(354, 120).addBox(-0.8448F, -2.6F, -0.5F, 1.6896F, 2.6F, 1.0F, ND), PartPose.offsetAndRotation(0.0F, -42.0F, 10.0F, -1.5708F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(354, 120).addBox(-0.8448F, -2.6F, -0.5F, 1.6896F, 2.6F, 1.0F, ND), PartPose.offsetAndRotation(0.0F, -42.0F, 10.0F, 1.5708F, 0.9425F, 3.1416F));
        trim.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(354, 120).addBox(-0.8448F, -2.6F, -0.5F, 1.6896F, 2.6F, 1.0F, ND), PartPose.offsetAndRotation(0.0F, -42.0F, 10.0F, 1.5708F, 0.3142F, 3.1416F));
        trim.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(354, 120).addBox(-0.8448F, -2.6F, -0.5F, 1.6896F, 2.6F, 1.0F, ND), PartPose.offsetAndRotation(0.0F, -42.0F, 10.0F, 1.5708F, -0.3142F, -3.1416F));
        trim.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(354, 120).addBox(-0.8448F, -2.6F, -0.5F, 1.6896F, 2.6F, 1.0F, ND), PartPose.offsetAndRotation(0.0F, -42.0F, 10.0F, 1.5708F, -0.9425F, -3.1416F));
        trim.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(354, 120).addBox(-0.8448F, -2.6F, -0.5F, 1.6896F, 2.6F, 1.0F, ND), PartPose.offsetAndRotation(0.0F, -42.0F, 10.0F, -1.5708F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(354, 120).addBox(-0.8448F, -2.6F, -0.5F, 1.6896F, 2.6F, 1.0F, ND), PartPose.offsetAndRotation(0.0F, -42.0F, 10.0F, -1.5708F, -0.9425F, 0.0F));
        trim.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(354, 120).addBox(-0.8448F, -2.6F, -0.5F, 1.6896F, 2.6F, 1.0F, ND), PartPose.offsetAndRotation(0.0F, -42.0F, 10.0F, -1.5708F, -0.3142F, 0.0F));
        trim.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(166, 0).addBox(-21.7F, -13.8F, 0.0F, 43.4F, 27.6F, 0.0F, N), PartPose.offsetAndRotation(14.7F, -26.2F, 12.7F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(253, 0).addBox(-21.7F, -13.8F, 0.0F, 43.4F, 27.6F, 0.0F, N), PartPose.offsetAndRotation(-14.7F, -26.2F, 12.7F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(77, 0).addBox(-21.7F, -14.7F, 0.0F, 43.4F, 29.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -40.2F, 12.7F, 1.5708F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(492, 61).addBox(-13.28F, -25.0F, 7.2F, 7.56F, 9.6F, 1.5F, NSED), PartPose.offsetAndRotation(0.0F, -1.9582F, -3.0314F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(492, 73).addBox(-13.28F, -25.0F, 19.2F, 7.56F, 9.6F, 1.5F, NSED), PartPose.offsetAndRotation(0.0F, -4.4532F, -2.7692F, -0.2094F, 0.0F, 0.0F));
    }

    private static void trim2(PartDefinition root) {
        PartDefinition trim = root.getChild("trim");
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(254, 133).addBox(0.0F, -11.8F, -35.95F, 9.3F, 0.8F, 0.55F, NEDU)
            .texOffs(274, 133).addBox(-9.3F, -11.8F, -35.95F, 9.3F, 0.8F, 0.55F, NWDU)
            .texOffs(294, 133).addBox(0.0F, -13.4F, -35.95F, 9.3F, 0.8F, 0.55F, NEDU)
            .texOffs(314, 133).addBox(-9.3F, -13.4F, -35.95F, 9.3F, 0.8F, 0.55F, NWDU)
            .texOffs(334, 133).addBox(0.0F, -15.0F, -35.95F, 9.3F, 0.8F, 0.55F, NEDU)
            .texOffs(354, 133).addBox(-9.3F, -15.0F, -35.95F, 9.3F, 0.8F, 0.55F, NWDU)
            .texOffs(374, 133).addBox(0.0F, -16.6F, -35.95F, 9.3F, 0.8F, 0.55F, NEDU)
            .texOffs(394, 133).addBox(-9.3F, -16.6F, -35.95F, 9.3F, 0.8F, 0.55F, NWDU)
            .texOffs(440, 137).addBox(0.0F, -8.2F, -37.15F, 12.4F, 0.6F, 0.25F, NEDU)
            .texOffs(466, 137).addBox(-12.4F, -8.2F, -37.15F, 12.4F, 0.6F, 0.25F, NWDU)
            .texOffs(165, 129).addBox(-12.6F, -22.0F, -28.1F, 25.2F, 0.45F, 1.4F, NDU)
            .texOffs(52, 127).addBox(7.9F, -38.35F, -22.0F, 2.2F, 1.05F, 1.1F, CubeDeformation.NONE)
            .texOffs(59, 127).addBox(3.4F, -38.35F, -22.0F, 2.2F, 1.05F, 1.1F, CubeDeformation.NONE)
            .texOffs(66, 127).addBox(-1.1F, -38.35F, -22.0F, 2.2F, 1.05F, 1.1F, CubeDeformation.NONE)
            .texOffs(73, 127).addBox(-5.6F, -38.35F, -22.0F, 2.2F, 1.05F, 1.1F, CubeDeformation.NONE)
            .texOffs(80, 127).addBox(-10.1F, -38.35F, -22.0F, 2.2F, 1.05F, 1.1F, CubeDeformation.NONE)
            .texOffs(421, 120).addBox(14.29F, -19.55F, -14.7F, 0.08F, 1.1F, 2.0F, NSED)
            .texOffs(426, 120).addBox(-14.41F, -19.55F, -14.7F, 0.08F, 1.1F, 2.0F, NSWDU)
            .texOffs(236, 124).addBox(-6.0F, -7.7F, -31.5F, 12.0F, 1.3F, 1.0F, NSU)
            .texOffs(262, 124).addBox(-6.0F, -7.7F, -15.5F, 12.0F, 1.3F, 1.0F, NSU)
            .texOffs(288, 124).addBox(-6.0F, -7.7F, 0.5F, 12.0F, 1.3F, 1.0F, NSU)
            .texOffs(314, 124).addBox(-6.0F, -7.7F, 16.5F, 12.0F, 1.3F, 1.0F, NSU)
            .texOffs(412, 124).addBox(-6.0F, -7.7F, 32.5F, 12.0F, 1.3F, 1.0F, NSDU)
            .texOffs(275, 137).addBox(-13.0F, -22.0F, -24.3F, 26.0F, 0.4F, 0.22F, SD)
            .texOffs(360, 135).addBox(10.5F, -21.75F, -24.3F, 2.2F, 1.1F, 0.35F, SWD)
            .texOffs(366, 135).addBox(-12.7F, -21.75F, -24.3F, 2.2F, 1.1F, 0.35F, SED)
            .texOffs(372, 135).addBox(-4.7F, -21.75F, -24.3F, 2.2F, 1.1F, 0.35F, SWED)
            .texOffs(13, 134).addBox(-9.6F, -20.1F, -25.1F, 5.2F, 1.2F, 0.3F, SWE)
            .texOffs(507, 123).addBox(-12.9F, -20.1F, -21.6F, 0.5F, 0.5F, 1.6F, NSED)
            .texOffs(507, 126).addBox(12.4F, -20.1F, -21.6F, 0.5F, 0.5F, 1.6F, NSWD)
            .texOffs(0, 0).addBox(14.8F, -39.9F, -10.05F, 0.9F, 31.3F, 0.9F, CubeDeformation.NONE)
            .texOffs(4, 0).addBox(14.8F, -39.9F, 34.55F, 0.9F, 31.3F, 0.9F, CubeDeformation.NONE)
            .texOffs(8, 0).addBox(-15.7F, -39.9F, -10.05F, 0.9F, 31.3F, 0.9F, CubeDeformation.NONE)
            .texOffs(12, 0).addBox(-15.7F, -39.9F, 34.55F, 0.9F, 31.3F, 0.9F, CubeDeformation.NONE)
            .texOffs(88, 132).addBox(4.75F, -41.6F, -10.0F, 9.45F, 0.8F, 0.8F, NSED)
            .texOffs(109, 132).addBox(-4.75F, -41.6F, -10.0F, 9.5F, 0.8F, 0.8F, NSD)
            .texOffs(130, 132).addBox(-14.2F, -41.6F, -10.0F, 9.45F, 0.8F, 0.8F, NSWD)
            .texOffs(151, 133).addBox(4.75F, -41.6F, 34.6F, 9.45F, 0.8F, 0.8F, NSEDU)
            .texOffs(172, 133).addBox(-4.75F, -41.6F, 34.6F, 9.5F, 0.8F, 0.8F, NSDU)
            .texOffs(193, 133).addBox(-14.2F, -41.6F, 34.6F, 9.45F, 0.8F, 0.8F, NSWDU)
            .texOffs(400, 100).addBox(15.32F, -32.4F, 12.5F, 0.5F, 5.6F, 0.4F, E)
            .texOffs(364, 101).addBox(-15.92F, -32.4F, 12.5F, 0.5F, 5.6F, 0.4F, WDU)
            .texOffs(492, 137).addBox(2.7F, -27.75F, 34.95F, 8.0F, 0.45F, 0.25F, CubeDeformation.NONE)
            .texOffs(393, 138).addBox(2.7F, -35.7F, 34.95F, 8.0F, 0.45F, 0.25F, CubeDeformation.NONE)
            .texOffs(507, 85).addBox(10.25F, -35.4F, 34.95F, 0.45F, 7.8F, 0.25F, NSWE)
            .texOffs(509, 85).addBox(2.7F, -35.4F, 34.95F, 0.45F, 7.8F, 0.25F, NSWE)
            .texOffs(58, 136).addBox(11.9F, -12.2F, 34.95F, 1.4F, 0.8F, 0.45F, CubeDeformation.NONE)
            .texOffs(62, 136).addBox(11.9F, -23.7F, 34.95F, 1.4F, 0.8F, 0.45F, CubeDeformation.NONE)
            .texOffs(66, 136).addBox(11.9F, -35.2F, 34.95F, 1.4F, 0.8F, 0.45F, CubeDeformation.NONE)
            .texOffs(446, 120).addBox(0.95F, -23.7F, 35.05F, 0.7F, 3.4F, 0.5F, CubeDeformation.NONE)
            .texOffs(410, 138).addBox(-10.7F, -27.75F, 34.95F, 8.0F, 0.45F, 0.25F, CubeDeformation.NONE)
            .texOffs(427, 138).addBox(-10.7F, -35.7F, 34.95F, 8.0F, 0.45F, 0.25F, CubeDeformation.NONE)
            .texOffs(507, 94).addBox(-3.15F, -35.4F, 34.95F, 0.45F, 7.8F, 0.25F, NSWE)
            .texOffs(509, 94).addBox(-10.7F, -35.4F, 34.95F, 0.45F, 7.8F, 0.25F, NSWE)
            .texOffs(70, 136).addBox(-12.9F, -12.2F, 34.95F, 1.4F, 0.8F, 0.45F, CubeDeformation.NONE)
            .texOffs(74, 136).addBox(-12.9F, -23.7F, 34.95F, 1.4F, 0.8F, 0.45F, CubeDeformation.NONE)
            .texOffs(78, 136).addBox(-12.9F, -35.2F, 34.95F, 1.4F, 0.8F, 0.45F, CubeDeformation.NONE)
            .texOffs(449, 120).addBox(-1.65F, -23.7F, 35.05F, 0.7F, 3.4F, 0.5F, CubeDeformation.NONE)
            .texOffs(164, 0).addBox(-0.18F, -37.2F, 34.85F, 0.36F, 27.8F, 0.32F, CubeDeformation.NONE)
            .texOffs(18, 136).addBox(-13.8F, -6.95F, 37.9F, 2.6F, 0.9F, 0.3F, SWEDU)
            .texOffs(24, 136).addBox(11.2F, -6.95F, 37.9F, 2.6F, 0.9F, 0.3F, SWEDU)
            .texOffs(44, 132).addBox(3.2F, -16.0F, 8.0F, 9.4F, 0.3F, 1.2F, NSWD)
            .texOffs(66, 132).addBox(3.2F, -16.0F, 16.0F, 9.4F, 0.3F, 1.2F, NSWD), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(214, 133).addBox(-4.4659F, -0.56F, -0.36F, 8.9317F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(13.0019F, -30.6601F, -23.3421F, -1.5708F, 0.3425F, 1.5157F));
        trim_detail.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(234, 133).addBox(-4.4658F, -0.56F, -0.36F, 8.9317F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(-13.0019F, -30.6601F, -23.3421F, -1.5708F, 0.3425F, 1.6259F));
        trim_detail.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(358, 129).addBox(-7.7597F, -0.42F, -0.3F, 15.5193F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(12.7092F, -29.0669F, -25.25F, -1.5708F, 0.3417F, 1.5157F));
        trim_detail.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(391, 129).addBox(-7.7596F, -0.42F, -0.3F, 15.5193F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-12.7092F, -29.0669F, -25.25F, -1.5708F, 0.3417F, 1.6259F));
        trim_detail.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(412, 127).addBox(-7.7597F, -0.24F, -0.5F, 15.5193F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(12.1083F, -29.1F, -25.6F, -1.5708F, 0.3417F, 1.5157F));
        trim_detail.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(324, 129).addBox(-7.7596F, -0.24F, -0.5F, 15.5193F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-12.1083F, -29.1F, -25.6F, -1.5708F, 0.3417F, 1.6259F));
        trim_detail.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(62, 130).addBox(-7.2112F, -0.24F, -0.5F, 14.4222F, 0.48F, 1.0F, SEU), PartPose.offsetAndRotation(12.1028F, -29.2F, -9.55F, -1.5708F, -0.0069F, 1.5157F));
        trim_detail.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(124, 130).addBox(-7.2111F, -0.24F, -0.5F, 14.4222F, 0.48F, 1.0F, NEU), PartPose.offsetAndRotation(-12.1028F, -29.2F, -9.55F, -1.5708F, -0.0069F, 1.6259F));
        trim_detail.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(378, 137).addBox(-7.5F, -0.22F, -0.22F, 15.0F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(13.7502F, -22.9055F, -18.9F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(409, 137).addBox(-7.5F, -0.22F, -0.22F, 15.0F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(-13.7502F, -22.9055F, -18.9F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(510, 137).addBox(-0.3872F, -0.2006F, 0.0F, 0.772F, 0.401F, 0.0F, N), PartPose.offsetAndRotation(14.402F, -12.7884F, -34.0084F, 0.065F, -0.9231F, -0.0004F));
        trim_detail.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(510, 138).addBox(-0.3849F, -0.2006F, 0.0F, 0.772F, 0.401F, 0.0F, N), PartPose.offsetAndRotation(-14.402F, -12.7884F, -34.0084F, 0.065F, 0.9231F, 0.0004F));
        trim_detail.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(34, 139).addBox(-0.6093F, -0.3765F, 0.0F, 1.2184F, 0.752F, 0.0F, N), PartPose.offsetAndRotation(14.3964F, -13.6054F, -34.0082F, -0.9256F, -0.0007F, 1.533F));
        trim_detail.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(37, 139).addBox(-0.6091F, -0.3765F, 0.0F, 1.2184F, 0.752F, 0.0F, N), PartPose.offsetAndRotation(-14.3964F, -13.6054F, -34.0082F, -0.9256F, 0.0007F, -1.533F));
        trim_detail.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(26, 139).addBox(-0.9007F, -0.2006F, 0.0F, 1.8013F, 0.401F, 0.0F, N), PartPose.offsetAndRotation(14.6887F, -12.788F, -32.7047F, 0.0693F, -1.5448F, -0.0026F));
        trim_detail.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(30, 139).addBox(-0.9006F, -0.2006F, 0.0F, 1.8013F, 0.401F, 0.0F, N), PartPose.offsetAndRotation(-14.6887F, -12.788F, -32.7047F, 0.0693F, 1.5448F, 0.0026F));
        trim_detail.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(50, 136).addBox(-0.9007F, -0.6007F, 0.0F, 1.8016F, 1.2011F, 0.0F, N), PartPose.offsetAndRotation(14.6785F, -13.6071F, -32.704F, -0.0442F, -1.5484F, 0.0046F));
        trim_detail.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(54, 136).addBox(-0.9009F, -0.6007F, 0.0F, 1.8016F, 1.2011F, 0.0F, N), PartPose.offsetAndRotation(-14.6785F, -13.6071F, -32.704F, -0.0442F, 1.5484F, -0.0046F));
        trim_detail.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(496, 138).addBox(-14.9F, -19.45F, -14.9F, 2.6F, 0.5F, 0.45F, NWEDU)
            .texOffs(503, 138).addBox(-14.9F, -19.45F, 14.45F, 2.6F, 0.5F, 0.45F, CubeDeformation.NONE)
            .texOffs(244, 131).addBox(-9.6F, -9.3F, -15.85F, 12.35F, 1.1F, 0.7F, NSWDU)
            .texOffs(298, 131).addBox(2.75F, -9.3F, -15.85F, 12.15F, 1.1F, 0.7F, NSDU)
            .texOffs(414, 133).addBox(29.1F, -9.3F, -15.85F, 5.9F, 1.1F, 0.7F, CubeDeformation.NONE)
            .texOffs(271, 131).addBox(-9.6F, -9.3F, 15.15F, 12.35F, 1.1F, 0.7F, NSWDU)
            .texOffs(324, 131).addBox(2.75F, -9.3F, 15.15F, 12.15F, 1.1F, 0.7F, NSEU)
            .texOffs(428, 133).addBox(29.1F, -9.3F, 15.15F, 5.9F, 1.1F, 0.7F, NSEDU)
            .texOffs(350, 131).addBox(-9.0F, -10.8F, 15.4F, 11.25F, 1.2F, 0.5F, NSWDU)
            .texOffs(374, 131).addBox(2.25F, -10.8F, 15.4F, 11.15F, 1.2F, 0.5F, NSEDU)
            .texOffs(398, 131).addBox(-9.0F, -10.8F, -15.9F, 11.25F, 1.2F, 0.5F, NSWDU)
            .texOffs(422, 131).addBox(2.25F, -10.8F, -15.9F, 11.15F, 1.2F, 0.5F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(135, 134).addBox(-1.3342F, -0.3F, -0.3F, 2.6683F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(15.7F, -25.72F, -23.1F, -3.1416F, -0.2268F, 3.1416F));
        trim_detail.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(142, 134).addBox(-1.3342F, -0.3F, -0.3F, 2.6683F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(15.7F, -31.0F, -23.1F, -3.1416F, -0.2268F, 3.1416F));
        trim_detail.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(149, 135).addBox(-1.3342F, -0.3F, -0.3F, 2.6683F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-15.7F, -25.72F, -23.1F, 0.0F, -0.2268F, 0.0F));
        trim_detail.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(156, 135).addBox(-1.3342F, -0.3F, -0.3F, 2.6683F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-15.7F, -31.0F, -23.1F, 0.0F, -0.2268F, 0.0F));
        trim_detail.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(0, 124).addBox(-23.0F, -0.55F, -0.55F, 46.0F, 1.1F, 1.1F, NSWU), PartPose.offsetAndRotation(0.0F, -6.8F, 1.0F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(378, 135).addBox(-1.1047F, -3.4F, -0.28F, 2.2095F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(7.0F, -21.0F, -19.6F, 0.4174F, -0.131F, 0.2864F));
        trim_detail.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(378, 135).addBox(-1.1047F, -3.4F, -0.28F, 2.2095F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(7.0F, -21.0F, -19.6F, 0.2675F, -0.3489F, 0.8951F));
        trim_detail.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(378, 135).addBox(-1.1047F, -3.4F, -0.28F, 2.2095F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(7.0F, -21.0F, -19.6F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(378, 135).addBox(-1.1047F, -3.4F, -0.28F, 2.2095F, 0.45F, 0.56F, NSU), PartPose.offsetAndRotation(7.0F, -21.0F, -19.6F, -0.2675F, -0.3489F, 2.2465F));
        trim_detail.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(378, 135).addBox(-1.1047F, -3.4F, -0.28F, 2.2095F, 0.45F, 0.56F, NSU), PartPose.offsetAndRotation(7.0F, -21.0F, -19.6F, -0.4174F, -0.131F, 2.8552F));
        trim_detail.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(378, 135).addBox(-1.1047F, -3.4F, -0.28F, 2.2095F, 0.45F, 0.56F, NSU), PartPose.offsetAndRotation(7.0F, -21.0F, -19.6F, -0.4174F, 0.131F, -2.8552F));
        trim_detail.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(378, 135).addBox(-1.1047F, -3.4F, -0.28F, 2.2095F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(7.0F, -21.0F, -19.6F, -0.2675F, 0.3489F, -2.2465F));
        trim_detail.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(378, 135).addBox(-1.1047F, -3.4F, -0.28F, 2.2095F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(7.0F, -21.0F, -19.6F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(378, 135).addBox(-1.1047F, -3.4F, -0.28F, 2.2095F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(7.0F, -21.0F, -19.6F, 0.2675F, 0.3489F, -0.8951F));
        trim_detail.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(378, 135).addBox(-1.1047F, -3.4F, -0.28F, 2.2095F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(7.0F, -21.0F, -19.6F, 0.4174F, 0.131F, -0.2864F));
        trim_detail.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(163, 127).addBox(6.65F, -24.1F, -19.72F, 0.7F, 2.7F, 0.24F, NSW), PartPose.offsetAndRotation(-14.0F, -35.6275F, -4.7947F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(163, 127).addBox(6.65F, -24.1F, -19.72F, 0.7F, 2.7F, 0.24F, NSE), PartPose.offsetAndRotation(28.0F, -22.9392F, 1.122F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(163, 127).addBox(6.65F, -24.1F, -19.72F, 0.7F, 2.7F, 0.24F, NSWE), PartPose.offsetAndRotation(14.0F, -48.3158F, -10.7114F, -0.4363F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(84, 134).addBox(-23.6F, -21.5F, -7.5F, 3.7F, 1.0F, 1.0F, NSD), PartPose.offsetAndRotation(0.0F, -10.2509F, 7.0386F, 1.5708F, -1.1345F, -1.5708F));
        trim_detail.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(0, 139).addBox(7.4F, -21.15F, -21.2F, 2.0F, 0.25F, 0.3F, NSED)
            .texOffs(5, 139).addBox(4.6F, -21.15F, -21.2F, 2.0F, 0.25F, 0.3F, NSWD), PartPose.offsetAndRotation(0.0F, -10.2509F, 7.0386F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(82, 136).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(8.6F, -13.8F, -24.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(85, 136).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(7.0F, -13.8F, -24.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(88, 136).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SED), PartPose.offsetAndRotation(5.4F, -13.8F, -24.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(494, 133).addBox(4.4F, -27.2F, -13.5F, 5.2F, 0.7F, 1.1F, NSWED)
            .texOffs(510, 133).addBox(7.9F, -28.5F, -13.1F, 0.4F, 1.4F, 0.4F, NWE)
            .texOffs(510, 135).addBox(5.7F, -28.5F, -13.1F, 0.4F, 1.4F, 0.4F, NWE)
            .texOffs(231, 83).addBox(10.3F, -27.0F, -12.3F, 0.8F, 9.0F, 0.15F, NSWED)
            .texOffs(0, 134).addBox(-9.6F, -27.2F, -13.5F, 5.2F, 0.7F, 1.1F, NSWED)
            .texOffs(91, 136).addBox(-6.1F, -28.5F, -13.1F, 0.4F, 1.4F, 0.4F, NWE)
            .texOffs(93, 136).addBox(-8.3F, -28.5F, -13.1F, 0.4F, 1.4F, 0.4F, NWE)
            .texOffs(233, 83).addBox(-11.1F, -27.0F, -12.3F, 0.8F, 9.0F, 0.15F, NSWED), PartPose.offsetAndRotation(0.0F, 2.4079F, -3.4903F, -0.2094F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(392, 100).addBox(-12.9F, 15.2F, -18.4F, 1.2F, 6.6F, 0.8F, NEU)
            .texOffs(396, 100).addBox(11.7F, 15.2F, -18.4F, 1.2F, 6.6F, 0.8F, NWU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(165, 127).addBox(-22.3F, -0.45F, -0.45F, 44.6F, 0.9F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(15.11F, -40.81F, 12.7F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(257, 127).addBox(-22.3F, -0.45F, -0.45F, 44.6F, 0.9F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(-15.11F, -40.81F, 12.7F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(384, 135).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NSWDU), PartPose.offsetAndRotation(15.3F, -6.0F, 22.0F, 1.5708F, -0.2109F, -1.5708F));
        trim_detail.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(390, 135).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(15.3F, -6.0F, 22.0F, 1.5708F, -0.4581F, -1.5708F));
        trim_detail.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(396, 135).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(15.3F, -6.0F, 22.0F, 1.5708F, -0.7054F, -1.5708F));
        trim_detail.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(402, 135).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(15.3F, -6.0F, 22.0F, 1.5708F, -0.9527F, -1.5708F));
        trim_detail.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(408, 135).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NDU), PartPose.offsetAndRotation(15.3F, -6.0F, 22.0F, 1.5708F, -1.1999F, -1.5708F));
        trim_detail.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(414, 135).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NDU), PartPose.offsetAndRotation(15.3F, -6.0F, 22.0F, 1.5708F, -1.4472F, -1.5708F));
        trim_detail.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(420, 135).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NDU), PartPose.offsetAndRotation(15.3F, -6.0F, 22.0F, -1.5708F, -1.4472F, 1.5708F));
        trim_detail.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(426, 135).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NDU), PartPose.offsetAndRotation(15.3F, -6.0F, 22.0F, -1.5708F, -1.1999F, 1.5708F));
        trim_detail.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(432, 135).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(15.3F, -6.0F, 22.0F, -1.5708F, -0.9527F, 1.5708F));
        trim_detail.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(438, 135).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(15.3F, -6.0F, 22.0F, -1.5708F, -0.7054F, 1.5708F));
        trim_detail.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(444, 135).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(15.3F, -6.0F, 22.0F, -1.5708F, -0.4581F, 1.5708F));
        trim_detail.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(450, 135).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NSEDU), PartPose.offsetAndRotation(15.3F, -6.0F, 22.0F, -1.5708F, -0.2109F, 1.5708F));
        trim_detail.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(456, 135).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NSWDU), PartPose.offsetAndRotation(-15.3F, -6.0F, 22.0F, 1.5708F, -0.2109F, -1.5708F));
        trim_detail.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(462, 135).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(-15.3F, -6.0F, 22.0F, 1.5708F, -0.4581F, -1.5708F));
        trim_detail.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(468, 135).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(-15.3F, -6.0F, 22.0F, 1.5708F, -0.7054F, -1.5708F));
        trim_detail.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(474, 135).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(-15.3F, -6.0F, 22.0F, 1.5708F, -0.9527F, -1.5708F));
        trim_detail.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(480, 135).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, SDU), PartPose.offsetAndRotation(-15.3F, -6.0F, 22.0F, 1.5708F, -1.1999F, -1.5708F));
        trim_detail.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(486, 135).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, SDU), PartPose.offsetAndRotation(-15.3F, -6.0F, 22.0F, 1.5708F, -1.4472F, -1.5708F));
        trim_detail.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(492, 135).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, SDU), PartPose.offsetAndRotation(-15.3F, -6.0F, 22.0F, -1.5708F, -1.4472F, 1.5708F));
        trim_detail.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(498, 135).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, SDU), PartPose.offsetAndRotation(-15.3F, -6.0F, 22.0F, -1.5708F, -1.1999F, 1.5708F));
        trim_detail.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(504, 135).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(-15.3F, -6.0F, 22.0F, -1.5708F, -0.9527F, 1.5708F));
        trim_detail.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(0, 136).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(-15.3F, -6.0F, 22.0F, -1.5708F, -0.7054F, 1.5708F));
        trim_detail.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(6, 136).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(-15.3F, -6.0F, 22.0F, -1.5708F, -0.4581F, 1.5708F));
        trim_detail.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(12, 136).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NSEDU), PartPose.offsetAndRotation(-15.3F, -6.0F, 22.0F, -1.5708F, -0.2109F, 1.5708F));
        trim_detail.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(0, 138).addBox(-6.0F, -0.25F, -0.25F, 12.0F, 0.5F, 0.5F, NEU), PartPose.offsetAndRotation(13.0F, -38.6F, 12.0F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(112, 134).addBox(-2.0F, -0.65F, -0.2F, 4.0F, 1.3F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -34.6F, -24.0F, 0.1396F, 0.0F, 0.0F));
        PartDefinition axle_front = trim.addOrReplaceChild("axle_front", CubeListBuilder.create()
            .texOffs(66, 110).addBox(-1.6F, -7.5F, -24.5F, 3.2F, 3.0F, 3.0F, NSWEU)
            .texOffs(317, 135).addBox(7.7F, -7.0F, -23.8F, 1.6F, 0.4F, 1.6F, NSWU)
            .texOffs(317, 135).addBox(-9.3F, -7.0F, -23.8F, 1.6F, 0.4F, 1.6F, NSEU), PartPose.offset(0.0F, 0.0F, 0.0F));
        axle_front.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(317, 135).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(8.5F, -7.7F, -23.0F, 0.0F, -0.3491F, 0.0F));
        axle_front.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(317, 135).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(8.5F, -8.6F, -23.0F, 0.0F, -0.6981F, 0.0F));
        axle_front.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(317, 135).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(8.5F, -9.5F, -23.0F, 0.0F, -1.0472F, 0.0F));
        axle_front.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(317, 135).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-8.5F, -7.7F, -23.0F, 0.0F, -0.3491F, 0.0F));
        axle_front.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(317, 135).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-8.5F, -8.6F, -23.0F, 0.0F, -0.6981F, 0.0F));
        axle_front.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(317, 135).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-8.5F, -9.5F, -23.0F, 0.0F, -1.0472F, 0.0F));
        axle_front.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(139, 124).addBox(-10.0F, -6.6F, -23.6F, 20.0F, 1.2F, 1.2F, NSWEU), PartPose.ZERO);
        PartDefinition axle_rear = trim.addOrReplaceChild("axle_rear", CubeListBuilder.create()
            .texOffs(148, 110).addBox(-1.6F, -7.5F, 20.5F, 3.2F, 3.0F, 3.0F, NSWEU)
            .texOffs(317, 135).addBox(7.85F, -7.0F, 21.2F, 1.6F, 0.4F, 1.6F, NSWU)
            .texOffs(317, 135).addBox(-9.45F, -7.0F, 21.2F, 1.6F, 0.4F, 1.6F, NSEU), PartPose.offset(0.0F, 0.0F, 0.0F));
        axle_rear.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(317, 135).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(8.65F, -7.7F, 22.0F, 0.0F, -0.3491F, 0.0F));
        axle_rear.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(317, 135).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(8.65F, -8.6F, 22.0F, 0.0F, -0.6981F, 0.0F));
        axle_rear.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(317, 135).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(8.65F, -9.5F, 22.0F, 0.0F, -1.0472F, 0.0F));
        axle_rear.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(317, 135).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-8.65F, -7.7F, 22.0F, 0.0F, -0.3491F, 0.0F));
        axle_rear.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(317, 135).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-8.65F, -8.6F, 22.0F, 0.0F, -0.6981F, 0.0F));
        axle_rear.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(317, 135).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-8.65F, -9.5F, 22.0F, 0.0F, -1.0472F, 0.0F));
        axle_rear.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(95, 124).addBox(-10.15F, -6.6F, 21.4F, 20.3F, 1.2F, 1.2F, CubeDeformation.NONE), PartPose.ZERO);
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create()
            .texOffs(432, 115).addBox(10.25F, -17.2F, -35.85F, 2.5F, 4.0F, 0.65F, NWEDU)
            .texOffs(439, 115).addBox(-12.75F, -17.2F, -35.85F, 2.5F, 4.0F, 0.65F, NWEDU)
            .texOffs(384, 126).addBox(4.4F, -24.3F, -23.85F, 5.2F, 2.4F, 0.4F, SWE)
            .texOffs(313, 120).addBox(-2.3F, -23.9F, -24.2F, 4.6F, 2.9F, 0.5F, NSWED)
            .texOffs(284, 93).addBox(-15.1F, -20.0F, 35.0F, 1.9F, 7.6F, 0.7F, SWEDU)
            .texOffs(426, 95).addBox(13.2F, -20.0F, 35.0F, 1.9F, 7.6F, 0.7F, SWEDU), PartPose.offset(0.0F, 24.0F, 0.0F));
        lights.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(470, 0).addBox(-1.4F, -13.0F, -40.1F, 2.8F, 17.0F, 0.4F, SWE)
            .texOffs(477, 0).addBox(-1.4F, -30.0F, -40.1F, 2.8F, 17.0F, 0.4F, SWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        lights.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(50, 110).addBox(-5.0F, -32.0F, -14.4F, 7.0F, 5.0F, 0.8F, SE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        lights.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(406, 126).addBox(8.1F, -38.5F, -22.1F, 1.8F, 1.05F, 1.0F, NSWED)
            .texOffs(87, 127).addBox(3.6F, -38.5F, -22.1F, 1.8F, 1.05F, 1.0F, NSWED)
            .texOffs(93, 127).addBox(-0.9F, -38.5F, -22.1F, 1.8F, 1.05F, 1.0F, NSWED)
            .texOffs(99, 127).addBox(-5.4F, -38.5F, -22.1F, 1.8F, 1.05F, 1.0F, NSWED)
            .texOffs(105, 127).addBox(-9.9F, -38.5F, -22.1F, 1.8F, 1.05F, 1.0F, NSWED)
            .texOffs(147, 127).addBox(-14.85F, -19.696F, 35.5F, 1.4F, 2.28F, 0.3F, SE)
            .texOffs(151, 127).addBox(13.45F, -19.696F, 35.5F, 1.4F, 2.28F, 0.3F, SE)
            .texOffs(155, 127).addBox(-14.85F, -14.68F, 35.5F, 1.4F, 1.976F, 0.3F, SE)
            .texOffs(159, 127).addBox(13.45F, -14.68F, 35.5F, 1.4F, 1.976F, 0.3F, SE), PartPose.ZERO);
    }

    private static void signalL(PartDefinition root) {
        root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(324, 120).addBox(10.12F, -12.93F, -35.95F, 2.76F, 2.86F, 0.88F, CubeDeformation.NONE)
            .texOffs(441, 120).addBox(13.32F, -19.826F, 35.37F, 1.66F, 2.54F, 0.56F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void signalR(PartDefinition root) {
        root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(332, 120).addBox(-12.88F, -12.93F, -35.95F, 2.76F, 2.86F, 0.88F, CubeDeformation.NONE)
            .texOffs(436, 120).addBox(-14.98F, -19.826F, 35.37F, 1.66F, 2.54F, 0.56F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void wheelFl(PartDefinition root) {
        PartDefinition wheel_fl = root.addOrReplaceChild("wheel_fl", CubeListBuilder.create()
            .texOffs(431, 120).addBox(1.4319F, -0.792F, -0.792F, 0.48F, 1.584F, 1.584F, NSEDU)
            .texOffs(40, 139).addBox(1.5819F, -1.3693F, 0.6219F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(40, 139).addBox(1.5819F, 0.2245F, 1.1398F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(40, 139).addBox(1.5819F, 1.2096F, -0.216F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(40, 139).addBox(1.5819F, 0.2245F, -1.5718F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(40, 139).addBox(1.5819F, -1.3693F, -1.0539F, 0.292F, 0.432F, 0.432F, NSEDU), PartPose.offset(12.75F, 18.0F, -23.0F));
        wheel_fl.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(280, 70).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(2.2F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(424, 73).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-2.2F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, -1.309F, 1.5708F));
        wheel_fl.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, -0.2618F, 1.5708F));
        wheel_fl.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, 0.2618F, 1.5708F));
        wheel_fl.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, 1.309F, 1.5708F));
        wheel_fl.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, 1.309F, -1.5708F));
        wheel_fl.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, 0.2618F, -1.5708F));
        wheel_fl.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, -0.2618F, -1.5708F));
        wheel_fl.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, -1.309F, -1.5708F));
        wheel_fl.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(348, 101).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(1.6319F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(255, 102).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(0.5319F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(143, 127).addBox(-0.38F, -0.5544F, -0.5544F, 0.4F, 1.1088F, 1.1088F, NSEDU), PartPose.offsetAndRotation(1.9119F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelFr(PartDefinition root) {
        PartDefinition wheel_fr = root.addOrReplaceChild("wheel_fr", CubeListBuilder.create(), PartPose.offset(-12.75F, 18.0F, -23.0F));
        wheel_fr.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(280, 70).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-2.2F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(424, 73).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(2.2F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, 1.309F, 1.5708F));
        wheel_fr.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, 0.2618F, 1.5708F));
        wheel_fr.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, -0.2618F, 1.5708F));
        wheel_fr.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, -1.309F, 1.5708F));
        wheel_fr.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, -1.309F, -1.5708F));
        wheel_fr.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, -0.2618F, -1.5708F));
        wheel_fr.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, 0.2618F, -1.5708F));
        wheel_fr.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, 1.309F, -1.5708F));
        wheel_fr.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(348, 101).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-1.6319F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(255, 102).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-0.5319F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(431, 120).addBox(1.4319F, -0.792F, -0.792F, 0.48F, 1.584F, 1.584F, NSEDU)
            .texOffs(40, 139).addBox(1.5819F, -1.3693F, 0.6219F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(40, 139).addBox(1.5819F, 0.2245F, 1.1398F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(40, 139).addBox(1.5819F, 1.2096F, -0.216F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(40, 139).addBox(1.5819F, 0.2245F, -1.5718F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(40, 139).addBox(1.5819F, -1.3693F, -1.0539F, 0.292F, 0.432F, 0.432F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(143, 127).addBox(-0.38F, -0.5544F, -0.5544F, 0.4F, 1.1088F, 1.1088F, NSEDU), PartPose.offsetAndRotation(-1.9119F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
    }

    private static void wheelRl(PartDefinition root) {
        PartDefinition wheel_rl = root.addOrReplaceChild("wheel_rl", CubeListBuilder.create()
            .texOffs(431, 120).addBox(1.4319F, -0.792F, -0.792F, 0.48F, 1.584F, 1.584F, NSEDU)
            .texOffs(40, 139).addBox(1.5819F, -1.3693F, 0.6219F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(40, 139).addBox(1.5819F, 0.2245F, 1.1398F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(40, 139).addBox(1.5819F, 1.2096F, -0.216F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(40, 139).addBox(1.5819F, 0.2245F, -1.5718F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(40, 139).addBox(1.5819F, -1.3693F, -1.0539F, 0.292F, 0.432F, 0.432F, NSEDU), PartPose.offset(12.75F, 18.0F, 22.0F));
        wheel_rl.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(280, 70).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(2.2F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(424, 73).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-2.2F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, -1.309F, 1.5708F));
        wheel_rl.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, -0.2618F, 1.5708F));
        wheel_rl.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, 0.2618F, 1.5708F));
        wheel_rl.addOrReplaceChild("r394", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r395", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, 1.309F, 1.5708F));
        wheel_rl.addOrReplaceChild("r396", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, 1.309F, -1.5708F));
        wheel_rl.addOrReplaceChild("r397", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r398", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, 0.2618F, -1.5708F));
        wheel_rl.addOrReplaceChild("r399", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, -0.2618F, -1.5708F));
        wheel_rl.addOrReplaceChild("r400", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r401", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, -1.309F, -1.5708F));
        wheel_rl.addOrReplaceChild("r402", CubeListBuilder.create()
            .texOffs(348, 101).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(1.6319F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r403", CubeListBuilder.create()
            .texOffs(255, 102).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(0.5319F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r404", CubeListBuilder.create()
            .texOffs(143, 127).addBox(-0.38F, -0.5544F, -0.5544F, 0.4F, 1.1088F, 1.1088F, NSEDU), PartPose.offsetAndRotation(1.9119F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelRr(PartDefinition root) {
        PartDefinition wheel_rr = root.addOrReplaceChild("wheel_rr", CubeListBuilder.create(), PartPose.offset(-12.75F, 18.0F, 22.0F));
        wheel_rr.addOrReplaceChild("r405", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r406", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r407", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r408", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r409", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r410", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r411", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r412", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r413", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r414", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r415", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r416", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r417", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r418", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r419", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r420", CubeListBuilder.create()
            .texOffs(446, 115).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r421", CubeListBuilder.create()
            .texOffs(280, 70).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-2.2F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r422", CubeListBuilder.create()
            .texOffs(424, 73).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(2.2F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r423", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, 1.309F, 1.5708F));
        wheel_rr.addOrReplaceChild("r424", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r425", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, 0.2618F, 1.5708F));
        wheel_rr.addOrReplaceChild("r426", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, -0.2618F, 1.5708F));
        wheel_rr.addOrReplaceChild("r427", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r428", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, -1.309F, 1.5708F));
        wheel_rr.addOrReplaceChild("r429", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, -1.309F, -1.5708F));
        wheel_rr.addOrReplaceChild("r430", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r431", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, -0.2618F, -1.5708F));
        wheel_rr.addOrReplaceChild("r432", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, 0.2618F, -1.5708F));
        wheel_rr.addOrReplaceChild("r433", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r434", CubeListBuilder.create()
            .texOffs(111, 127).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, 1.309F, -1.5708F));
        wheel_rr.addOrReplaceChild("r435", CubeListBuilder.create()
            .texOffs(348, 101).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-1.6319F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r436", CubeListBuilder.create()
            .texOffs(255, 102).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-0.5319F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r437", CubeListBuilder.create()
            .texOffs(431, 120).addBox(1.4319F, -0.792F, -0.792F, 0.48F, 1.584F, 1.584F, NSEDU)
            .texOffs(40, 139).addBox(1.5819F, -1.3693F, 0.6219F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(40, 139).addBox(1.5819F, 0.2245F, 1.1398F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(40, 139).addBox(1.5819F, 1.2096F, -0.216F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(40, 139).addBox(1.5819F, 0.2245F, -1.5718F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(40, 139).addBox(1.5819F, -1.3693F, -1.0539F, 0.292F, 0.432F, 0.432F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r438", CubeListBuilder.create()
            .texOffs(143, 127).addBox(-0.38F, -0.5544F, -0.5544F, 0.4F, 1.1088F, 1.1088F, NSEDU), PartPose.offsetAndRotation(-1.9119F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
    }

    private static void beaconA(PartDefinition root) {
        PartDefinition beacon_a = root.addOrReplaceChild("beacon_a", CubeListBuilder.create()
            .texOffs(290, 101).addBox(5.6F, -41.0F, -19.4F, 4.8F, 2.4F, 4.8F, CubeDeformation.NONE)
            .texOffs(460, 126).addBox(10.4F, -40.0F, 34.9F, 4.0F, 2.0F, 0.8F, CubeDeformation.NONE)
            .texOffs(44, 127).addBox(-6.8F, -11.6F, -36.5F, 3.2F, 1.6F, 0.7F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        beacon_a.addOrReplaceChild("r439", CubeListBuilder.create()
            .texOffs(110, 103).addBox(-5.4F, 14.6F, -41.0F, 4.4F, 4.8F, 2.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        beacon_a.addOrReplaceChild("r440", CubeListBuilder.create()
            .texOffs(0, 127).addBox(-8.5F, -39.9F, -15.7F, 3.4F, 1.7F, 0.7F, CubeDeformation.NONE)
            .texOffs(27, 127).addBox(30.1F, -39.9F, 15.3F, 3.4F, 1.7F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
    }

    private static void beaconB(PartDefinition root) {
        PartDefinition beacon_b = root.addOrReplaceChild("beacon_b", CubeListBuilder.create()
            .texOffs(310, 101).addBox(-10.4F, -41.0F, -19.4F, 4.8F, 2.4F, 4.8F, CubeDeformation.NONE)
            .texOffs(36, 127).addBox(3.6F, -11.6F, -36.5F, 3.2F, 1.6F, 0.7F, CubeDeformation.NONE)
            .texOffs(470, 126).addBox(-14.4F, -40.0F, 34.9F, 4.0F, 2.0F, 0.8F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        beacon_b.addOrReplaceChild("r441", CubeListBuilder.create()
            .texOffs(96, 103).addBox(1.0F, 14.6F, -41.0F, 4.4F, 4.8F, 2.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        beacon_b.addOrReplaceChild("r442", CubeListBuilder.create()
            .texOffs(9, 127).addBox(30.1F, -39.9F, -15.7F, 3.4F, 1.7F, 0.7F, CubeDeformation.NONE)
            .texOffs(18, 127).addBox(-8.5F, -39.9F, 15.3F, 3.4F, 1.7F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
    }
}
