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
 * Delivery Van: the same model as {@code blockbench/delivery_van.bbmodel}. Both are written, with the texture
 * {@code textures/entity/car/delivery_van.png}, by {@code tools/models/build.py delivery_van}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link CarModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class DeliveryVanModel {
    private static final Set<Direction> D = EnumSet.of(Direction.DOWN);
    private static final Set<Direction> E = EnumSet.of(Direction.EAST);
    private static final Set<Direction> N = EnumSet.of(Direction.NORTH);
    private static final Set<Direction> NDU = EnumSet.of(Direction.NORTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NE = EnumSet.of(Direction.NORTH, Direction.EAST);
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
    private static final Set<Direction> NWDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWED = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NWEDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NWEU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> NWU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.UP);
    private static final Set<Direction> SD = EnumSet.of(Direction.SOUTH, Direction.DOWN);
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

    private DeliveryVanModel() {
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
        return LayerDefinition.create(mesh, 256, 256);
    }

    private static void body(PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(56, 158).addBox(-13.3F, -13.0F, -35.2F, 26.6F, 4.0F, 0.0F, N)
            .texOffs(195, 152).addBox(-13.3F, -17.4F, -35.2F, 26.6F, 4.4F, 0.0F, N)
            .texOffs(24, 0).addBox(-15.5F, -24.9F, -9.6F, 31.0F, 16.3F, 0.0F, N)
            .texOffs(24, 17).addBox(-15.5F, -39.9F, -9.6F, 31.0F, 15.0F, 0.0F, N)
            .texOffs(182, 130).addBox(0.0F, -40.6F, -12.6F, 13.6F, 4.2F, 3.2F, NSEDU)
            .texOffs(216, 135).addBox(-13.6F, -40.6F, -12.6F, 13.6F, 4.2F, 3.2F, NSWDU), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(147, 196).addBox(-1.2481F, -0.908F, 0.0F, 2.5789F, 1.7633F, 0.0F, N), PartPose.offsetAndRotation(-13.05F, -8.15F, -34.4F, 0.2283F, 0.8135F, -0.231F));
        body.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(153, 197).addBox(-1.3307F, -0.908F, 0.0F, 2.5789F, 1.7633F, 0.0F, N), PartPose.offsetAndRotation(13.05F, -8.15F, -34.4F, 0.2283F, -0.8135F, 0.231F));
        body.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(247, 175).addBox(-2.1014F, -1.0995F, 0.0F, 4.2098F, 2.1315F, 0.0F, N), PartPose.offsetAndRotation(-13.7F, -10.95F, -34.4F, 0.8871F, -0.0127F, 1.4839F));
        body.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(44, 177).addBox(-2.1085F, -1.0995F, 0.0F, 4.2098F, 2.1315F, 0.0F, N), PartPose.offsetAndRotation(13.7F, -10.95F, -34.4F, 0.8871F, 0.0127F, -1.4839F));
        body.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(165, 176).addBox(-2.5234F, -1.0062F, 0.0F, 5.6035F, 2.0255F, 0.0F, N), PartPose.offsetAndRotation(-13.8F, -15.5F, -34.4F, -0.9181F, -0.0021F, -1.5324F));
        body.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(0, 177).addBox(-3.0802F, -1.0062F, 0.0F, 5.6035F, 2.0255F, 0.0F, N), PartPose.offsetAndRotation(13.8F, -15.5F, -34.4F, -0.9181F, 0.0021F, 1.5324F));
        body.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(159, 197).addBox(-1.2571F, -0.9393F, 0.0F, 2.5388F, 1.7072F, 0.0F, N), PartPose.offsetAndRotation(-13.275F, -18.65F, -34.4F, 0.1489F, 0.7773F, 0.7898F));
        body.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(165, 197).addBox(-1.2817F, -0.9393F, 0.0F, 2.5388F, 1.7072F, 0.0F, N), PartPose.offsetAndRotation(13.275F, -18.65F, -34.4F, 0.1489F, -0.7773F, -0.7898F));
        body.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(176, 195).addBox(-2.1192F, -0.9051F, 0.0F, 4.234F, 1.7786F, 0.0F, N), PartPose.offsetAndRotation(-13.9125F, -7.7F, -31.6F, -0.7444F, 1.4173F, -1.1758F));
        body.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(185, 195).addBox(-2.1148F, -0.9051F, 0.0F, 4.234F, 1.7786F, 0.0F, N), PartPose.offsetAndRotation(13.9125F, -7.7F, -31.6F, -0.7444F, -1.4173F, 1.1758F));
        body.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(194, 157).addBox(-2.2566F, -2.0027F, 0.0F, 4.8063F, 4.0039F, 0.0F, N), PartPose.offsetAndRotation(-14.4125F, -10.75F, -31.6F, 1.535F, -0.0003F, 1.5098F));
        body.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(204, 157).addBox(-2.5497F, -2.0027F, 0.0F, 4.8063F, 4.0039F, 0.0F, N), PartPose.offsetAndRotation(14.4125F, -10.75F, -31.6F, 1.535F, 0.0003F, -1.5098F));
        body.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(116, 153).addBox(-3.1054F, -2.0002F, 0.0F, 6.8088F, 4.001F, 0.0F, N), PartPose.offsetAndRotation(-14.4125F, -16.1F, -31.6F, -1.5579F, 0.0001F, -1.5265F));
        body.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(130, 157).addBox(-3.7034F, -2.0002F, 0.0F, 6.8088F, 4.001F, 0.0F, N), PartPose.offsetAndRotation(14.4125F, -16.1F, -31.6F, -1.5579F, -0.0001F, 1.5265F));
        body.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(76, 194).addBox(-2.2785F, -0.8172F, 0.0F, 4.556F, 1.677F, 0.0F, N), PartPose.offsetAndRotation(-13.8125F, -19.9F, -31.6F, 0.9253F, 1.2875F, 1.5286F));
        body.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(86, 194).addBox(-2.2776F, -0.8172F, 0.0F, 4.556F, 1.677F, 0.0F, N), PartPose.offsetAndRotation(13.8125F, -19.9F, -31.6F, 0.9253F, -1.2875F, -1.5286F));
        body.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(24, 177).addBox(-2.4033F, -1.45F, 0.0F, 4.8065F, 2.9F, 0.0F, N), PartPose.offsetAndRotation(-14.475F, -10.6F, -28.15F, 1.5708F, 0.0F, 1.5188F));
        body.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(34, 177).addBox(-2.4033F, -1.45F, 0.0F, 4.8065F, 2.9F, 0.0F, N), PartPose.offsetAndRotation(14.475F, -10.6F, -28.15F, -1.5708F, 0.0F, 1.6228F));
        body.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(231, 175).addBox(-3.6043F, -1.45F, 0.0F, 7.6081F, 2.9002F, 0.0F, N), PartPose.offsetAndRotation(-14.425F, -16.6F, -28.15F, -1.5641F, 0.0F, -1.5222F));
        body.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(149, 176).addBox(-4.0038F, -1.45F, 0.0F, 7.6081F, 2.9002F, 0.0F, N), PartPose.offsetAndRotation(14.425F, -16.6F, -28.15F, -1.5641F, 0.0F, 1.5222F));
        body.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(248, 193).addBox(-1.6903F, -0.7975F, 0.0F, 3.3806F, 1.595F, 0.0F, N), PartPose.offsetAndRotation(-13.825F, -20.9F, -28.15F, 1.0087F, 1.3016F, 1.5708F));
        body.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(203, 195).addBox(-1.6903F, -0.7975F, 0.0F, 3.3806F, 1.595F, 0.0F, N), PartPose.offsetAndRotation(13.825F, -20.9F, -28.15F, 1.0087F, -1.3016F, -1.5708F));
        body.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(54, 153).addBox(-5.3F, -2.4033F, 0.0F, 10.6F, 4.8065F, 0.0F, N), PartPose.offsetAndRotation(-14.475F, -10.6F, -21.3F, 0.052F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(76, 153).addBox(-5.3F, -2.4033F, 0.0F, 10.6F, 4.8065F, 0.0F, N), PartPose.offsetAndRotation(14.475F, -10.6F, -21.3F, 0.052F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(229, 126).addBox(-5.3755F, -3.9532F, 0.0F, 10.749F, 8.0062F, 0.0F, N), PartPose.offsetAndRotation(-14.425F, -16.95F, -21.3F, 1.5486F, 1.5519F, 1.5929F));
        body.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(56, 130).addBox(-5.3736F, -3.9532F, 0.0F, 10.749F, 8.0062F, 0.0F, N), PartPose.offsetAndRotation(14.425F, -16.95F, -21.3F, 1.5486F, -1.5519F, -1.5929F));
        body.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(44, 190).addBox(-5.3141F, -0.8188F, 0.0F, 10.6283F, 1.6376F, 0.0F, N), PartPose.offsetAndRotation(-13.825F, -21.6F, -21.3F, 1.0251F, 1.5519F, 1.5708F));
        body.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(66, 190).addBox(-5.3141F, -0.8188F, 0.0F, 10.6283F, 1.6376F, 0.0F, N), PartPose.offsetAndRotation(13.825F, -21.6F, -21.3F, 1.0251F, -1.5519F, -1.5708F));
        body.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(235, 193).addBox(-3.2F, -0.8635F, 0.0F, 6.4F, 1.727F, 0.0F, N), PartPose.offsetAndRotation(-14.025F, -7.4F, -12.8F, 0.3859F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(0, 194).addBox(-3.2F, -0.8635F, 0.0F, 6.4F, 1.727F, 0.0F, N), PartPose.offsetAndRotation(14.025F, -7.4F, -12.8F, 0.3859F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(144, 157).addBox(-3.2F, -2.4033F, 0.0F, 6.4F, 4.8065F, 0.0F, N), PartPose.offsetAndRotation(-14.475F, -10.6F, -12.8F, 0.052F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(157, 157).addBox(-3.2F, -2.4033F, 0.0F, 6.4F, 4.8065F, 0.0F, N), PartPose.offsetAndRotation(14.475F, -10.6F, -12.8F, 0.052F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(236, 143).addBox(-4.0038F, -3.2F, 0.0F, 8.0077F, 6.4F, 0.0F, N), PartPose.offsetAndRotation(-14.425F, -17.0F, -12.8F, 1.5708F, 0.0F, 1.6145F));
        body.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(120, 146).addBox(-4.0038F, -3.2F, 0.0F, 8.0077F, 6.4F, 0.0F, N), PartPose.offsetAndRotation(14.425F, -17.0F, -12.8F, -1.5708F, 0.0F, 1.5271F));
        body.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(13, 194).addBox(-3.2F, -0.8189F, 0.0F, 6.4F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(-13.825F, -21.7F, -12.8F, -0.5457F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(26, 194).addBox(-3.2F, -0.8189F, 0.0F, 6.4F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(13.825F, -21.7F, -12.8F, -0.5457F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(52, 120).addBox(-7.6438F, -2.7091F, 0.0F, 17.7864F, 9.1115F, 0.0F, N), PartPose.offsetAndRotation(13.4098F, -27.26F, -23.38F, 1.5708F, -0.3417F, -1.6259F));
        body.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(88, 120).addBox(-10.1426F, -2.7091F, 0.0F, 17.7864F, 9.1115F, 0.0F, N), PartPose.offsetAndRotation(-13.4098F, -27.26F, -23.38F, 1.5708F, 0.3417F, 1.6259F));
        body.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(124, 120).addBox(-9.0738F, -3.8F, 0.0F, 15.5236F, 9.35F, 0.0F, N), PartPose.offsetAndRotation(13.4054F, -27.34F, -13.3F, -1.5708F, 0.0F, 1.5157F));
        body.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(156, 120).addBox(-9.0738F, -5.55F, 0.0F, 15.5236F, 9.35F, 0.0F, N), PartPose.offsetAndRotation(-13.4054F, -27.34F, -13.3F, 1.5708F, 0.0F, 1.6259F));
        body.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(0, 186).addBox(-7.7492F, -0.9028F, 0.0F, 15.4984F, 1.8055F, 0.0F, N), PartPose.offsetAndRotation(12.8083F, -29.1F, -25.6F, 0.0F, 0.3422F, 1.5708F));
        body.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(31, 186).addBox(-7.7492F, -0.9028F, 0.0F, 15.4984F, 1.8055F, 0.0F, N), PartPose.offsetAndRotation(-12.8083F, -29.1F, -25.6F, 0.0F, 0.3422F, 1.5708F));
        body.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(186, 187).addBox(-7.2002F, -0.8972F, 0.0F, 14.4003F, 1.7945F, 0.0F, N), PartPose.offsetAndRotation(12.8028F, -29.2F, -9.55F, -3.1416F, -0.0069F, 1.5708F));
        body.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(215, 187).addBox(-7.2001F, -0.8972F, 0.0F, 14.4003F, 1.7945F, 0.0F, N), PartPose.offsetAndRotation(-12.8028F, -29.2F, -9.55F, -3.1416F, -0.0069F, 1.5708F));
        body.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(88, 190).addBox(-5.3F, -0.898F, 0.0F, 10.6F, 1.796F, 0.0F, N), PartPose.offsetAndRotation(-12.2F, -37.0625F, -16.3F, -0.8939F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(110, 190).addBox(-5.3F, -0.898F, 0.0F, 10.6F, 1.796F, 0.0F, N), PartPose.offsetAndRotation(12.2F, -37.0625F, -16.3F, -0.8939F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(112, 166).addBox(-5.3F, -1.5117F, 0.0F, 10.6F, 3.0233F, 0.0F, N), PartPose.offsetAndRotation(-10.0F, -37.8125F, -16.3F, -1.4464F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(134, 166).addBox(-5.3F, -1.5117F, 0.0F, 10.6F, 3.0233F, 0.0F, N), PartPose.offsetAndRotation(10.0F, -37.8125F, -16.3F, -1.6952F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(54, 109).addBox(-8.5F, -5.3F, 0.0F, 17.0F, 10.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -38.0F, -16.3F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(178, 172).addBox(-12.9F, -1.063F, 0.0F, 25.8F, 2.126F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -37.2F, -22.3F, -0.7188F, 0.0F, 0.0F));
        body.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(83, 173).addBox(-12.9F, -1.063F, 0.0F, 25.8F, 2.126F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -37.2F, -10.3F, 2.4228F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(0, 61).addBox(-8.15F, -5.575F, 0.0F, 16.3F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(-15.5F, -16.75F, -4.025F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(33, 61).addBox(-8.15F, -5.575F, 0.0F, 16.3F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(15.5F, -16.75F, -4.025F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(132, 73).addBox(-7.5F, -5.575F, 0.0F, 15.0F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(-15.5F, -32.4F, -4.025F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(162, 73).addBox(-7.5F, -5.575F, 0.0F, 15.0F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(15.5F, -32.4F, -4.025F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(66, 61).addBox(-8.15F, -5.575F, 0.0F, 16.3F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(-15.5F, -16.75F, 7.125F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(200, 72).addBox(-8.15F, -5.575F, 0.0F, 16.3F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(15.5F, -16.75F, 7.125F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(192, 84).addBox(-7.5F, -5.575F, 0.0F, 15.0F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(-15.5F, -32.4F, 7.125F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(222, 84).addBox(-7.5F, -5.575F, 0.0F, 15.0F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(15.5F, -32.4F, 7.125F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(0, 73).addBox(-8.15F, -5.575F, 0.0F, 16.3F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(-15.5F, -16.75F, 18.275F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(33, 73).addBox(-8.15F, -5.575F, 0.0F, 16.3F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(15.5F, -16.75F, 18.275F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(0, 85).addBox(-7.5F, -5.575F, 0.0F, 15.0F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(-15.5F, -32.4F, 18.275F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(30, 85).addBox(-7.5F, -5.575F, 0.0F, 15.0F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(15.5F, -32.4F, 18.275F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(66, 73).addBox(-8.15F, -5.575F, 0.0F, 16.3F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(-15.5F, -16.75F, 29.425F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(99, 73).addBox(-8.15F, -5.575F, 0.0F, 16.3F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(15.5F, -16.75F, 29.425F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(60, 85).addBox(-7.5F, -5.575F, 0.0F, 15.0F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(-15.5F, -32.4F, 29.425F, 1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(90, 85).addBox(-7.5F, -5.575F, 0.0F, 15.0F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(15.5F, -32.4F, 29.425F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(120, 85).addBox(-7.1011F, -5.575F, 0.0F, 14.2022F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(7.1F, -41.325F, -4.025F, -1.5708F, 0.0F, 0.0176F));
        body.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(149, 85).addBox(-7.1011F, -5.575F, 0.0F, 14.2022F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(-7.1F, -41.325F, -4.025F, -1.5708F, 0.0F, -0.0176F));
        body.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(178, 96).addBox(-7.1011F, -5.575F, 0.0F, 14.2022F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(7.1F, -41.325F, 7.125F, -1.5708F, 0.0F, 0.0176F));
        body.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(207, 96).addBox(-7.1011F, -5.575F, 0.0F, 14.2022F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(-7.1F, -41.325F, 7.125F, -1.5708F, 0.0F, -0.0176F));
        body.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(0, 97).addBox(-7.1011F, -5.575F, 0.0F, 14.2022F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(7.1F, -41.325F, 18.275F, -1.5708F, 0.0F, 0.0176F));
        body.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(29, 97).addBox(-7.1011F, -5.575F, 0.0F, 14.2022F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(-7.1F, -41.325F, 18.275F, -1.5708F, 0.0F, -0.0176F));
        body.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(58, 97).addBox(-7.1011F, -5.575F, 0.0F, 14.2022F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(7.1F, -41.325F, 29.425F, -1.5708F, 0.0F, 0.0176F));
        body.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(87, 97).addBox(-7.1011F, -5.575F, 0.0F, 14.2022F, 11.15F, 0.0F, N), PartPose.offsetAndRotation(-7.1F, -41.325F, 29.425F, -1.5708F, 0.0F, -0.0176F));
        body.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(86, 0).addBox(-15.5F, -8.15F, 0.0F, 31.0F, 16.3F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -16.75F, 35.0F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(86, 17).addBox(-15.5F, -7.5F, 0.0F, 31.0F, 15.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -32.4F, 35.0F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(0, 120).addBox(-13.0F, -4.6F, 0.0F, 26.0F, 9.2F, 0.0F, N), PartPose.offsetAndRotation(-15.6F, -25.0F, -3.0F, 1.5708F, 0.0F, 1.5708F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(0, 184).addBox(-12.8F, -9.0F, -35.2F, 25.6F, 1.4F, 0.0F, N)
            .texOffs(187, 183).addBox(-13.1F, -18.6F, -35.2F, 26.2F, 1.2F, 0.0F, N)
            .texOffs(53, 202).addBox(-12.4F, -19.1F, -35.2F, 24.8F, 0.5F, 0.0F, N)
            .texOffs(0, 200).addBox(-15.5F, -40.745F, -9.6F, 31.0F, 0.845F, 0.0F, N)
            .texOffs(0, 201).addBox(-15.045F, -41.2F, -9.6F, 30.09F, 0.455F, 0.0F, N), PartPose.ZERO);
        body_detail.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(134, 204).addBox(-2.4033F, -0.05F, 0.0F, 4.8065F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(14.475F, -10.6F, -26.65F, -1.5708F, 0.0F, 1.6228F));
        body_detail.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(92, 204).addBox(-3.854F, -0.0501F, 0.0F, 7.8078F, 0.1003F, 0.0F, N), PartPose.offsetAndRotation(-14.425F, -16.85F, -26.65F, -1.5254F, 0.0F, -1.5254F));
        body_detail.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(108, 204).addBox(-3.9539F, -0.0501F, 0.0F, 7.8078F, 0.1003F, 0.0F, N), PartPose.offsetAndRotation(14.425F, -16.85F, -26.65F, -1.5254F, 0.0F, 1.5254F));
        body_detail.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(176, 204).addBox(-0.9044F, -0.0721F, 0.0F, 1.8088F, 0.1441F, 0.0F, N), PartPose.offsetAndRotation(-13.825F, -21.4F, -26.65F, -0.7668F, 0.0F, -1.0251F));
        body_detail.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(180, 204).addBox(-0.9044F, -0.0721F, 0.0F, 1.8088F, 0.1441F, 0.0F, N), PartPose.offsetAndRotation(13.825F, -21.4F, -26.65F, -0.7668F, 0.0F, 1.0251F));
        body_detail.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(186, 185).addBox(-7.7597F, -0.3F, -0.3F, 15.5193F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(13.1283F, -29.1F, -25.6F, -1.5708F, 0.3417F, 1.5157F));
        body_detail.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(219, 185).addBox(-7.7596F, -0.3F, -0.3F, 15.5193F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-13.1283F, -29.1F, -25.6F, -1.5708F, 0.3417F, 1.6259F));
        body_detail.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(93, 186).addBox(-7.2112F, -0.3F, -0.3F, 14.4222F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(13.1228F, -29.2F, -9.55F, -1.5708F, -0.0069F, 1.5157F));
        body_detail.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(155, 186).addBox(-7.2111F, -0.3F, -0.3F, 14.4222F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(-13.1228F, -29.2F, -9.55F, -1.5708F, -0.0069F, 1.6259F));
        body_detail.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(150, 199).addBox(-1.0742F, -0.3605F, 0.0F, 2.3282F, 1.0816F, 0.0F, N), PartPose.offsetAndRotation(12.4333F, -36.8417F, -22.0667F, 1.5012F, -0.6451F, -2.4228F));
        body_detail.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(96, 194).addBox(-2.5703F, -0.7198F, 0.0F, 4.8867F, 1.0797F, 0.0F, N), PartPose.offsetAndRotation(10.9667F, -37.3417F, -22.0667F, -0.898F, 0.2906F, 0.3488F));
        body_detail.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(155, 199).addBox(-1.254F, -0.3605F, 0.0F, 2.3282F, 1.0816F, 0.0F, N), PartPose.offsetAndRotation(-12.4333F, -36.8417F, -22.0667F, 1.5012F, 0.6451F, 2.4228F));
        body_detail.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(106, 194).addBox(-2.3165F, -0.7198F, 0.0F, 4.8867F, 1.0797F, 0.0F, N), PartPose.offsetAndRotation(-10.9667F, -37.3417F, -22.0667F, -0.898F, -0.2906F, -0.3488F));
        body_detail.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(160, 199).addBox(-1.254F, -0.3605F, 0.0F, 2.3282F, 1.0816F, 0.0F, N), PartPose.offsetAndRotation(12.4333F, -36.8417F, -10.5333F, -1.6404F, -0.6451F, 0.7188F));
        body_detail.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(165, 199).addBox(-1.0743F, -0.3605F, 0.0F, 2.3282F, 1.0816F, 0.0F, N), PartPose.offsetAndRotation(-12.4333F, -36.8417F, -10.5333F, -1.6404F, 0.6451F, -0.7188F));
        body_detail.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(238, 195).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSWDU), PartPose.offsetAndRotation(14.3F, -6.0F, -23.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(245, 195).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.3F, -6.0F, -23.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(0, 196).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.3F, -6.0F, -23.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(7, 196).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.3F, -6.0F, -23.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(14, 196).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.3F, -6.0F, -23.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(21, 196).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.3F, -6.0F, -23.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(28, 196).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.3F, -6.0F, -23.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(35, 196).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.3F, -6.0F, -23.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(42, 196).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.3F, -6.0F, -23.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(49, 196).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.3F, -6.0F, -23.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(56, 196).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSEDU), PartPose.offsetAndRotation(14.3F, -6.0F, -23.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(63, 196).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSWDU), PartPose.offsetAndRotation(-14.3F, -6.0F, -23.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(70, 196).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.3F, -6.0F, -23.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(77, 196).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.3F, -6.0F, -23.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(84, 196).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.3F, -6.0F, -23.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(91, 196).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.3F, -6.0F, -23.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(98, 196).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.3F, -6.0F, -23.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(105, 196).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.3F, -6.0F, -23.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(112, 196).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.3F, -6.0F, -23.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(119, 196).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.3F, -6.0F, -23.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(126, 196).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.3F, -6.0F, -23.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(133, 196).addBox(-1.207F, -7.7F, -0.45F, 2.4141F, 0.55F, 0.9F, NSEDU), PartPose.offsetAndRotation(-14.3F, -6.0F, -23.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(217, 202).addBox(-5.575F, -0.4799F, 0.0F, 11.15F, 0.9597F, 0.0F, N), PartPose.offsetAndRotation(-15.2725F, -40.3225F, -4.025F, -0.4939F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(0, 203).addBox(-5.575F, -0.4799F, 0.0F, 11.15F, 0.9597F, 0.0F, N), PartPose.offsetAndRotation(15.2725F, -40.3225F, -4.025F, -0.4939F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(23, 203).addBox(-5.575F, -0.4799F, 0.0F, 11.15F, 0.9597F, 0.0F, N), PartPose.offsetAndRotation(-14.6225F, -40.9725F, -4.025F, -1.0769F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(46, 203).addBox(-5.575F, -0.4799F, 0.0F, 11.15F, 0.9597F, 0.0F, N), PartPose.offsetAndRotation(14.6225F, -40.9725F, -4.025F, -1.0769F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(69, 203).addBox(-5.575F, -0.4799F, 0.0F, 11.15F, 0.9597F, 0.0F, N), PartPose.offsetAndRotation(-15.2725F, -40.3225F, 7.125F, -0.4939F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(92, 203).addBox(-5.575F, -0.4799F, 0.0F, 11.15F, 0.9597F, 0.0F, N), PartPose.offsetAndRotation(15.2725F, -40.3225F, 7.125F, -0.4939F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(115, 203).addBox(-5.575F, -0.4799F, 0.0F, 11.15F, 0.9597F, 0.0F, N), PartPose.offsetAndRotation(-14.6225F, -40.9725F, 7.125F, -1.0769F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(138, 203).addBox(-5.575F, -0.4799F, 0.0F, 11.15F, 0.9597F, 0.0F, N), PartPose.offsetAndRotation(14.6225F, -40.9725F, 7.125F, -1.0769F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(161, 203).addBox(-5.575F, -0.4799F, 0.0F, 11.15F, 0.9597F, 0.0F, N), PartPose.offsetAndRotation(-15.2725F, -40.3225F, 18.275F, -0.4939F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(184, 203).addBox(-5.575F, -0.4799F, 0.0F, 11.15F, 0.9597F, 0.0F, N), PartPose.offsetAndRotation(15.2725F, -40.3225F, 18.275F, -0.4939F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(207, 203).addBox(-5.575F, -0.4799F, 0.0F, 11.15F, 0.9597F, 0.0F, N), PartPose.offsetAndRotation(-14.6225F, -40.9725F, 18.275F, -1.0769F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(230, 203).addBox(-5.575F, -0.4799F, 0.0F, 11.15F, 0.9597F, 0.0F, N), PartPose.offsetAndRotation(14.6225F, -40.9725F, 18.275F, -1.0769F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(0, 204).addBox(-5.575F, -0.4799F, 0.0F, 11.15F, 0.9597F, 0.0F, N), PartPose.offsetAndRotation(-15.2725F, -40.3225F, 29.425F, -0.4939F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(23, 204).addBox(-5.575F, -0.4799F, 0.0F, 11.15F, 0.9597F, 0.0F, N), PartPose.offsetAndRotation(15.2725F, -40.3225F, 29.425F, -0.4939F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(46, 204).addBox(-5.575F, -0.4799F, 0.0F, 11.15F, 0.9597F, 0.0F, N), PartPose.offsetAndRotation(-14.6225F, -40.9725F, 29.425F, -1.0769F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(69, 204).addBox(-5.575F, -0.4799F, 0.0F, 11.15F, 0.9597F, 0.0F, N), PartPose.offsetAndRotation(14.6225F, -40.9725F, 29.425F, -1.0769F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(62, 200).addBox(-15.5F, -0.4225F, 0.0F, 31.0F, 0.845F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -40.3225F, 35.0F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(61, 201).addBox(-15.045F, -0.2275F, 0.0F, 30.09F, 0.455F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -40.9725F, 35.0F, 3.1416F, 0.0F, 3.1416F));
        PartDefinition hood = body.addOrReplaceChild("hood", CubeListBuilder.create(), PartPose.offset(0.0F, -22.35F, -26.7F));
        hood.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(44, 174).addBox(-6.8532F, -1.0683F, 0.0F, 13.3094F, 2.1477F, 0.0F, N), PartPose.offsetAndRotation(-6.425F, 2.8F, -7.7F, -0.8462F, 0.0007F, -0.0383F));
        hood.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(178, 175).addBox(-6.4562F, -1.0683F, 0.0F, 13.3094F, 2.1477F, 0.0F, N), PartPose.offsetAndRotation(6.425F, 2.8F, -7.7F, -0.8462F, -0.0007F, 0.0383F));
        hood.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(0, 153).addBox(-6.7125F, -2.0777F, 0.0F, 13.4044F, 4.1761F, 0.0F, N), PartPose.offsetAndRotation(-6.675F, 1.5375F, -4.9F, -1.2964F, 0.0015F, -0.0314F));
        hood.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(27, 153).addBox(-6.6919F, -2.0777F, 0.0F, 13.4044F, 4.1761F, 0.0F, N), PartPose.offsetAndRotation(6.675F, 1.5375F, -4.9F, -1.2964F, -0.0015F, 0.0314F));
        hood.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(58, 166).addBox(-6.7127F, -1.5041F, 0.0F, 13.4255F, 3.0082F, 0.0F, N), PartPose.offsetAndRotation(-6.7F, 0.575F, -1.45F, -1.3017F, 0.0F, -0.0261F));
        hood.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(85, 166).addBox(-6.7127F, -1.5041F, 0.0F, 13.4255F, 3.0082F, 0.0F, N), PartPose.offsetAndRotation(6.7F, 0.575F, -1.45F, -1.3017F, 0.0F, 0.0261F));
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(78, 130).addBox(0.0F, -17.4F, -35.7F, 9.8F, 7.2F, 1.1F, NSEDU)
            .texOffs(100, 130).addBox(-9.8F, -17.4F, -35.7F, 9.8F, 7.2F, 1.1F, NSWDU)
            .texOffs(53, 177).addBox(-1.9F, -14.7F, -36.1F, 3.8F, 1.8F, 0.6F, NWEDU)
            .texOffs(243, 96).addBox(10.0F, -17.6F, -35.6F, 3.0F, 7.8F, 1.2F, CubeDeformation.NONE)
            .texOffs(40, 170).addBox(10.25F, -12.8F, -35.82F, 2.5F, 2.6F, 0.62F, NWEDU)
            .texOffs(243, 106).addBox(-13.0F, -17.6F, -35.6F, 3.0F, 7.8F, 1.2F, CubeDeformation.NONE)
            .texOffs(47, 170).addBox(-12.75F, -12.8F, -35.82F, 2.5F, 2.6F, 0.62F, NWEDU)
            .texOffs(0, 147).addBox(0.0F, -9.0F, -37.0F, 12.8F, 4.0F, 1.8F, NSEDU)
            .texOffs(30, 147).addBox(-12.8F, -9.0F, -37.0F, 12.8F, 4.0F, 1.8F, NSWDU)
            .texOffs(156, 166).addBox(-3.4F, -8.1F, -37.05F, 6.8F, 3.4F, 0.3F, NSWEU)
            .texOffs(242, 168).addBox(-3.0F, -7.7F, -37.25F, 6.0F, 2.6F, 0.4F, NWEDU)
            .texOffs(243, 116).addBox(17.0F, -32.6F, -24.2F, 2.0F, 8.0F, 1.4F, CubeDeformation.NONE)
            .texOffs(103, 147).addBox(17.2F, -32.3F, -22.85F, 1.6F, 4.98F, 0.15F, SE)
            .texOffs(141, 179).addBox(17.2F, -27.0F, -22.85F, 1.6F, 2.1F, 0.15F, SE)
            .texOffs(188, 120).addBox(-19.0F, -32.6F, -24.2F, 2.0F, 8.0F, 1.4F, CubeDeformation.NONE)
            .texOffs(107, 147).addBox(-18.8F, -32.3F, -22.85F, 1.6F, 4.98F, 0.15F, SE)
            .texOffs(145, 179).addBox(-18.8F, -27.0F, -22.85F, 1.6F, 2.1F, 0.15F, SE)
            .texOffs(0, 109).addBox(-13.0F, -22.0F, -26.0F, 26.0F, 9.6F, 0.6F, NSU)
            .texOffs(137, 146).addBox(-13.0F, -23.6F, -28.2F, 26.0F, 1.2F, 4.4F, CubeDeformation.NONE)
            .texOffs(137, 152).addBox(-13.0F, -22.4F, -27.0F, 26.0F, 2.2F, 2.8F, NS)
            .texOffs(0, 158).addBox(-13.0F, -20.2F, -27.0F, 26.0F, 1.6F, 2.0F, NSWU)
            .texOffs(98, 153).addBox(4.0F, -24.6F, -26.2F, 6.0F, 1.6F, 2.7F, NSWED)
            .texOffs(116, 97).addBox(-3.2F, -17.0F, -25.0F, 6.4F, 4.6F, 7.0F, SWED)
            .texOffs(112, 47).addBox(0.0F, -24.25F, -10.6F, 12.8F, 11.85F, 0.6F, NU)
            .texOffs(139, 47).addBox(0.0F, -36.2F, -10.6F, 12.8F, 11.95F, 0.6F, NE)
            .texOffs(112, 60).addBox(-12.8F, -24.25F, -10.6F, 12.8F, 11.85F, 0.6F, NU)
            .texOffs(139, 60).addBox(-12.8F, -36.2F, -10.6F, 12.8F, 11.95F, 0.6F, NW)
            .texOffs(60, 47).addBox(0.0F, -24.0F, 34.9F, 12.2F, 13.4F, 0.6F, NSU)
            .texOffs(128, 32).addBox(0.0F, -37.6F, 34.9F, 12.2F, 13.6F, 0.6F, NS)
            .texOffs(86, 47).addBox(-12.2F, -24.0F, 34.9F, 12.2F, 13.4F, 0.6F, NSWU)
            .texOffs(154, 32).addBox(-12.2F, -37.6F, 34.9F, 12.2F, 13.6F, 0.6F, NS)
            .texOffs(156, 130).addBox(-15.4F, -20.3F, 35.2F, 2.6F, 8.2F, 0.58F, SWDU)
            .texOffs(163, 130).addBox(12.8F, -20.3F, 35.2F, 2.6F, 8.2F, 0.58F, SEDU)
            .texOffs(120, 139).addBox(4.75F, -8.0F, 34.6F, 9.65F, 3.0F, 3.4F, NSEDU)
            .texOffs(210, 143).addBox(-4.75F, -8.0F, 34.6F, 9.5F, 3.0F, 3.4F, NSDU)
            .texOffs(147, 139).addBox(-14.4F, -8.0F, 34.6F, 9.65F, 3.0F, 3.4F, NSWDU)
            .texOffs(171, 166).addBox(-3.4F, -8.2F, 37.85F, 6.8F, 3.4F, 0.3F, CubeDeformation.NONE)
            .texOffs(0, 170).addBox(-3.0F, -7.8F, 37.95F, 6.0F, 2.6F, 0.4F, SWEDU)
            .texOffs(96, 139).addBox(10.0F, -8.4F, 30.4F, 5.2F, 6.6F, 0.5F, NSWEU)
            .texOffs(108, 139).addBox(-15.2F, -8.4F, 30.4F, 5.2F, 6.6F, 0.5F, NSWEU), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(200, 0).addBox(-10.2498F, -10.0693F, 0.0F, 18.7589F, 15.5681F, 0.0F, N), PartPose.offsetAndRotation(13.0079F, -26.3752F, -18.0F, 1.5708F, -1.5599F, -1.6259F));
        trim.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(148, 16).addBox(-8.5091F, -10.0693F, 0.0F, 18.7589F, 15.5681F, 0.0F, N), PartPose.offsetAndRotation(-13.0079F, -26.3752F, -18.0F, 1.5708F, 1.5599F, 1.6259F));
        trim.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(143, 97).addBox(-5.72F, -6.3296F, 0.0F, 12.8F, 11.6176F, 0.0F, N), PartPose.offsetAndRotation(13.1318F, -28.669F, -19.48F, -0.0551F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(169, 108).addBox(-7.08F, -6.3296F, 0.0F, 12.8F, 11.6176F, 0.0F, N), PartPose.offsetAndRotation(-13.1318F, -28.669F, -19.48F, -0.0551F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(148, 0).addBox(-12.911F, -7.7492F, 0.0F, 25.8221F, 15.4984F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -29.0597F, -25.487F, -0.3422F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(16, 32).addBox(-12.9F, -7.2002F, 0.0F, 25.8F, 14.4003F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -29.2F, -9.43F, 0.0069F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(200, 60).addBox(-12.4F, -6.0F, 0.0F, 24.8F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -36.15F, -16.3F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(198, 146).addBox(-1.4F, -2.0F, -0.8F, 2.8F, 4.0F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.0F, -7.0F, -35.6F, 0.0F, -0.3491F, 0.0F));
        trim.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(250, 116).addBox(13.4F, 12.0F, -8.2F, 1.7F, 9.0F, 1.0F, CubeDeformation.NONE)
            .texOffs(195, 120).addBox(-15.2F, 12.0F, -8.2F, 1.7F, 9.0F, 1.0F, CubeDeformation.NONE)
            .texOffs(182, 138).addBox(0.0F, 18.0F, -12.4F, 13.0F, 7.4F, 0.6F, NSEU)
            .texOffs(0, 130).addBox(0.0F, 10.4F, -12.4F, 13.0F, 7.6F, 0.6F, NSE)
            .texOffs(0, 139).addBox(-13.0F, 18.0F, -12.4F, 13.0F, 7.4F, 0.6F, NSWU)
            .texOffs(28, 130).addBox(-13.0F, 10.4F, -12.4F, 13.0F, 7.6F, 0.6F, NS)
            .texOffs(28, 139).addBox(3.7F, 13.3F, -14.4F, 6.6F, 5.2F, 2.0F, W)
            .texOffs(46, 139).addBox(-10.3F, 13.3F, -14.4F, 6.6F, 5.2F, 2.0F, E)
            .texOffs(186, 16).addBox(-14.2F, -8.0F, -9.0F, 6.6F, 12.0F, 3.6F, SWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(86, 147).addBox(-1.4F, -2.0F, -0.8F, 2.8F, 4.0F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.0F, -7.0F, -35.6F, 0.0F, 0.3491F, 0.0F));
        trim.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(214, 157).addBox(-1.6849F, -2.25F, -7.6F, 3.3698F, 4.5F, 0.2F, NSWDU), PartPose.offsetAndRotation(12.05F, -6.0F, -23.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(214, 157).addBox(-1.6849F, -2.25F, -7.6F, 3.3698F, 4.5F, 0.2F, NSD), PartPose.offsetAndRotation(12.05F, -6.0F, -23.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(214, 157).addBox(-1.6849F, -2.25F, -7.6F, 3.3698F, 4.5F, 0.2F, NSD), PartPose.offsetAndRotation(12.05F, -6.0F, -23.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(214, 157).addBox(-1.6849F, -2.25F, -7.6F, 3.3698F, 4.5F, 0.2F, NSD), PartPose.offsetAndRotation(12.05F, -6.0F, -23.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(214, 157).addBox(-1.6849F, -2.25F, -7.6F, 3.3698F, 4.5F, 0.2F, NSD), PartPose.offsetAndRotation(12.05F, -6.0F, -23.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(214, 157).addBox(-1.6849F, -2.25F, -7.6F, 3.3698F, 4.5F, 0.2F, NSD), PartPose.offsetAndRotation(12.05F, -6.0F, -23.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(214, 157).addBox(-1.6849F, -2.25F, -7.6F, 3.3698F, 4.5F, 0.2F, NSD), PartPose.offsetAndRotation(12.05F, -6.0F, -23.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(214, 157).addBox(-1.6849F, -2.25F, -7.6F, 3.3698F, 4.5F, 0.2F, NSEDU), PartPose.offsetAndRotation(12.05F, -6.0F, -23.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(207, 16).addBox(-7.4F, -7.4F, 0.0F, 14.8F, 14.8F, 0.0F, N), PartPose.offsetAndRotation(9.8F, -6.0F, -23.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(214, 157).addBox(-1.6849F, -2.25F, -7.6F, 3.3698F, 4.5F, 0.2F, NSWDU), PartPose.offsetAndRotation(-12.05F, -6.0F, -23.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(214, 157).addBox(-1.6849F, -2.25F, -7.6F, 3.3698F, 4.5F, 0.2F, NSU), PartPose.offsetAndRotation(-12.05F, -6.0F, -23.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(214, 157).addBox(-1.6849F, -2.25F, -7.6F, 3.3698F, 4.5F, 0.2F, NSU), PartPose.offsetAndRotation(-12.05F, -6.0F, -23.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(214, 157).addBox(-1.6849F, -2.25F, -7.6F, 3.3698F, 4.5F, 0.2F, NSU), PartPose.offsetAndRotation(-12.05F, -6.0F, -23.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(214, 157).addBox(-1.6849F, -2.25F, -7.6F, 3.3698F, 4.5F, 0.2F, NSU), PartPose.offsetAndRotation(-12.05F, -6.0F, -23.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(214, 157).addBox(-1.6849F, -2.25F, -7.6F, 3.3698F, 4.5F, 0.2F, NSU), PartPose.offsetAndRotation(-12.05F, -6.0F, -23.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(214, 157).addBox(-1.6849F, -2.25F, -7.6F, 3.3698F, 4.5F, 0.2F, NSU), PartPose.offsetAndRotation(-12.05F, -6.0F, -23.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(214, 157).addBox(-1.6849F, -2.25F, -7.6F, 3.3698F, 4.5F, 0.2F, NSEDU), PartPose.offsetAndRotation(-12.05F, -6.0F, -23.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(207, 31).addBox(-7.4F, -7.4F, 0.0F, 14.8F, 14.8F, 0.0F, N), PartPose.offsetAndRotation(-9.8F, -6.0F, -23.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(0, 162).addBox(-32.0F, -8.0F, -6.7F, 13.25F, 1.8F, 1.4F, NSWDU)
            .texOffs(30, 162).addBox(-18.75F, -8.0F, -6.7F, 13.25F, 1.8F, 1.4F, NSU)
            .texOffs(0, 166).addBox(-5.5F, -8.0F, -6.7F, 13.0F, 1.8F, 1.4F, NSU)
            .texOffs(60, 162).addBox(7.5F, -8.0F, -6.7F, 13.25F, 1.8F, 1.4F, NSU)
            .texOffs(90, 162).addBox(20.75F, -8.0F, -6.7F, 13.25F, 1.8F, 1.4F, NSEDU)
            .texOffs(120, 162).addBox(-32.0F, -8.0F, 5.3F, 13.25F, 1.8F, 1.4F, NSWDU)
            .texOffs(150, 162).addBox(-18.75F, -8.0F, 5.3F, 13.25F, 1.8F, 1.4F, NSU)
            .texOffs(29, 166).addBox(-5.5F, -8.0F, 5.3F, 13.0F, 1.8F, 1.4F, NSU)
            .texOffs(180, 162).addBox(7.5F, -8.0F, 5.3F, 13.25F, 1.8F, 1.4F, NSU)
            .texOffs(210, 162).addBox(20.75F, -8.0F, 5.3F, 13.25F, 1.8F, 1.4F, NSEDU)
            .texOffs(186, 166).addBox(-19.2F, -16.55F, -10.6F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(200, 166).addBox(-19.2F, -16.55F, -4.4F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(214, 166).addBox(-19.2F, -16.55F, 3.4F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(228, 168).addBox(-19.2F, -16.55F, 9.6F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(88, 109).addBox(-24.8F, -22.8F, 12.8F, 6.55F, 9.8F, 0.5F, NSWDU)
            .texOffs(103, 109).addBox(-18.25F, -22.8F, 12.8F, 6.65F, 9.8F, 0.5F, NSEDU)
            .texOffs(118, 109).addBox(-24.8F, -22.8F, -13.3F, 6.55F, 9.8F, 0.5F, NSWDU)
            .texOffs(133, 109).addBox(-18.25F, -22.8F, -13.3F, 6.65F, 9.8F, 0.5F, NSEDU)
            .texOffs(119, 179).addBox(-23.6F, -16.2F, 12.6F, 2.4F, 2.4F, 0.3F, NED)
            .texOffs(125, 179).addBox(-23.6F, -16.2F, -12.9F, 2.4F, 2.4F, 0.3F, SED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(113, 179).addBox(6.0F, -21.8F, -19.95F, 2.0F, 1.6F, 0.75F, NSWED), PartPose.offsetAndRotation(0.0F, -10.2509F, 7.0386F, 0.4363F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(122, 130).addBox(-3.5F, -3.35F, -0.7F, 7.0F, 6.7F, 1.4F, NWU), PartPose.offsetAndRotation(7.0F, -15.1F, -16.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(166, 60).addBox(3.6F, -26.5F, -13.7F, 6.8F, 11.1F, 1.4F, NSWED)
            .texOffs(201, 120).addBox(9.6F, -24.5F, -14.5F, 1.0F, 7.9F, 2.0F, NWED)
            .texOffs(207, 120).addBox(3.4F, -24.5F, -14.5F, 1.0F, 7.9F, 2.0F, NWED)
            .texOffs(170, 157).addBox(4.9F, -30.8F, -13.9F, 4.2F, 2.7F, 1.5F, NSWEU)
            .texOffs(183, 60).addBox(-10.4F, -26.5F, -13.7F, 6.8F, 11.1F, 1.4F, NSWED)
            .texOffs(213, 120).addBox(-4.4F, -24.5F, -14.5F, 1.0F, 7.9F, 2.0F, NWED)
            .texOffs(219, 120).addBox(-10.6F, -24.5F, -14.5F, 1.0F, 7.9F, 2.0F, NWED)
            .texOffs(182, 157).addBox(-9.1F, -30.8F, -13.9F, 4.2F, 2.7F, 1.5F, NSWEU), PartPose.offsetAndRotation(0.0F, 2.4079F, -3.4903F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(139, 130).addBox(-3.5F, -3.35F, -0.7F, 7.0F, 6.7F, 1.4F, NWEU), PartPose.offsetAndRotation(-7.0F, -15.1F, -16.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(240, 160).addBox(-3.6F, -1.6F, -0.2F, 7.2F, 3.2F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(6.0F, -33.8F, -20.4F, -1.8151F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(240, 164).addBox(-3.6F, -1.6F, -0.2F, 7.2F, 3.2F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(-6.0F, -33.8F, -20.4F, -1.8151F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(95, 147).addBox(-1.707F, -2.875F, -7.7F, 3.4141F, 5.75F, 0.2F, NSWDU), PartPose.offsetAndRotation(12.425F, -6.0F, 22.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(95, 147).addBox(-1.707F, -2.875F, -7.7F, 3.4141F, 5.75F, 0.2F, NSD), PartPose.offsetAndRotation(12.425F, -6.0F, 22.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(95, 147).addBox(-1.707F, -2.875F, -7.7F, 3.4141F, 5.75F, 0.2F, NSD), PartPose.offsetAndRotation(12.425F, -6.0F, 22.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(95, 147).addBox(-1.707F, -2.875F, -7.7F, 3.4141F, 5.75F, 0.2F, SD), PartPose.offsetAndRotation(12.425F, -6.0F, 22.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(95, 147).addBox(-1.707F, -2.875F, -7.7F, 3.4141F, 5.75F, 0.2F, SD), PartPose.offsetAndRotation(12.425F, -6.0F, 22.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(95, 147).addBox(-1.707F, -2.875F, -7.7F, 3.4141F, 5.75F, 0.2F, NSD), PartPose.offsetAndRotation(12.425F, -6.0F, 22.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(95, 147).addBox(-1.707F, -2.875F, -7.7F, 3.4141F, 5.75F, 0.2F, NSD), PartPose.offsetAndRotation(12.425F, -6.0F, 22.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(95, 147).addBox(-1.707F, -2.875F, -7.7F, 3.4141F, 5.75F, 0.2F, NSEDU), PartPose.offsetAndRotation(12.425F, -6.0F, 22.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(68, 32).addBox(-7.5F, -7.5F, 0.0F, 15.0F, 15.0F, 0.0F, N), PartPose.offsetAndRotation(9.55F, -6.0F, 22.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(95, 147).addBox(-1.707F, -2.875F, -7.7F, 3.4141F, 5.75F, 0.2F, NSWDU), PartPose.offsetAndRotation(-12.425F, -6.0F, 22.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(95, 147).addBox(-1.707F, -2.875F, -7.7F, 3.4141F, 5.75F, 0.2F, NSU), PartPose.offsetAndRotation(-12.425F, -6.0F, 22.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(95, 147).addBox(-1.707F, -2.875F, -7.7F, 3.4141F, 5.75F, 0.2F, NSU), PartPose.offsetAndRotation(-12.425F, -6.0F, 22.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(95, 147).addBox(-1.707F, -2.875F, -7.7F, 3.4141F, 5.75F, 0.2F, SU), PartPose.offsetAndRotation(-12.425F, -6.0F, 22.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(95, 147).addBox(-1.707F, -2.875F, -7.7F, 3.4141F, 5.75F, 0.2F, SU), PartPose.offsetAndRotation(-12.425F, -6.0F, 22.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(95, 147).addBox(-1.707F, -2.875F, -7.7F, 3.4141F, 5.75F, 0.2F, NSU), PartPose.offsetAndRotation(-12.425F, -6.0F, 22.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(95, 147).addBox(-1.707F, -2.875F, -7.7F, 3.4141F, 5.75F, 0.2F, NSU), PartPose.offsetAndRotation(-12.425F, -6.0F, 22.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(95, 147).addBox(-1.707F, -2.875F, -7.7F, 3.4141F, 5.75F, 0.2F, NSEDU), PartPose.offsetAndRotation(-12.425F, -6.0F, 22.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(98, 32).addBox(-7.5F, -7.5F, 0.0F, 15.0F, 15.0F, 0.0F, N), PartPose.offsetAndRotation(-9.55F, -6.0F, 22.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(180, 46).addBox(-15.0F, -7.0F, 0.0F, 30.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(15.62F, -28.5F, 19.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(0, 47).addBox(-15.0F, -7.0F, 0.0F, 30.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-15.62F, -28.5F, 19.0F, 0.0F, 1.5708F, 0.0F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(61, 192).addBox(0.0F, -11.8F, -35.95F, 9.3F, 0.8F, 0.55F, NEDU)
            .texOffs(81, 192).addBox(-9.3F, -11.8F, -35.95F, 9.3F, 0.8F, 0.55F, NWDU)
            .texOffs(101, 192).addBox(0.0F, -13.4F, -35.95F, 9.3F, 0.8F, 0.55F, NEDU)
            .texOffs(121, 192).addBox(-9.3F, -13.4F, -35.95F, 9.3F, 0.8F, 0.55F, NWDU)
            .texOffs(141, 192).addBox(0.0F, -15.0F, -35.95F, 9.3F, 0.8F, 0.55F, NEDU)
            .texOffs(161, 193).addBox(-9.3F, -15.0F, -35.95F, 9.3F, 0.8F, 0.55F, NWDU)
            .texOffs(181, 193).addBox(0.0F, -16.6F, -35.95F, 9.3F, 0.8F, 0.55F, NEDU)
            .texOffs(201, 193).addBox(-9.3F, -16.6F, -35.95F, 9.3F, 0.8F, 0.55F, NWDU)
            .texOffs(165, 202).addBox(0.0F, -8.2F, -37.15F, 12.4F, 0.6F, 0.25F, NEDU)
            .texOffs(191, 202).addBox(-12.4F, -8.2F, -37.15F, 12.4F, 0.6F, 0.25F, NWDU)
            .texOffs(187, 181).addBox(-12.6F, -22.0F, -28.1F, 25.2F, 0.45F, 1.4F, NDU)
            .texOffs(177, 178).addBox(7.9F, -38.35F, -22.0F, 2.2F, 1.05F, 1.1F, CubeDeformation.NONE)
            .texOffs(184, 178).addBox(3.4F, -38.35F, -22.0F, 2.2F, 1.05F, 1.1F, CubeDeformation.NONE)
            .texOffs(191, 178).addBox(-1.1F, -38.35F, -22.0F, 2.2F, 1.05F, 1.1F, CubeDeformation.NONE)
            .texOffs(198, 178).addBox(-5.6F, -38.35F, -22.0F, 2.2F, 1.05F, 1.1F, CubeDeformation.NONE)
            .texOffs(205, 178).addBox(-10.1F, -38.35F, -22.0F, 2.2F, 1.05F, 1.1F, CubeDeformation.NONE)
            .texOffs(54, 170).addBox(14.29F, -19.55F, -14.7F, 0.08F, 1.1F, 2.0F, NSED)
            .texOffs(59, 170).addBox(-14.41F, -19.55F, -14.7F, 0.08F, 1.1F, 2.0F, NSWDU)
            .texOffs(230, 172).addBox(-6.0F, -7.7F, -31.5F, 12.0F, 1.3F, 1.0F, NSU)
            .texOffs(205, 175).addBox(-6.0F, -7.7F, -15.5F, 12.0F, 1.3F, 1.0F, NSU)
            .texOffs(71, 176).addBox(-6.0F, -7.7F, 0.5F, 12.0F, 1.3F, 1.0F, NSU)
            .texOffs(97, 176).addBox(-6.0F, -7.7F, 16.5F, 12.0F, 1.3F, 1.0F, NSU)
            .texOffs(123, 176).addBox(-6.0F, -7.7F, 32.5F, 12.0F, 1.3F, 1.0F, NSDU)
            .texOffs(0, 202).addBox(-13.0F, -22.0F, -24.3F, 26.0F, 0.4F, 0.22F, SD)
            .texOffs(183, 197).addBox(10.5F, -21.75F, -24.3F, 2.2F, 1.1F, 0.35F, SWD)
            .texOffs(189, 197).addBox(-12.7F, -21.75F, -24.3F, 2.2F, 1.1F, 0.35F, SED)
            .texOffs(195, 197).addBox(-4.7F, -21.75F, -24.3F, 2.2F, 1.1F, 0.35F, SWED)
            .texOffs(65, 194).addBox(-9.6F, -20.1F, -25.1F, 5.2F, 1.2F, 0.3F, SWE)
            .texOffs(131, 179).addBox(-12.9F, -20.1F, -21.6F, 0.5F, 0.5F, 1.6F, NSED)
            .texOffs(136, 179).addBox(12.4F, -20.1F, -21.6F, 0.5F, 0.5F, 1.6F, NSWD)
            .texOffs(0, 0).addBox(14.8F, -39.9F, -10.05F, 0.9F, 31.3F, 0.9F, CubeDeformation.NONE)
            .texOffs(4, 0).addBox(14.8F, -39.9F, 34.55F, 0.9F, 31.3F, 0.9F, CubeDeformation.NONE)
            .texOffs(8, 0).addBox(-15.7F, -39.9F, -10.05F, 0.9F, 31.3F, 0.9F, CubeDeformation.NONE)
            .texOffs(12, 0).addBox(-15.7F, -39.9F, 34.55F, 0.9F, 31.3F, 0.9F, CubeDeformation.NONE)
            .texOffs(132, 190).addBox(4.75F, -41.6F, -10.0F, 9.45F, 0.8F, 0.8F, NSEDU)
            .texOffs(153, 190).addBox(-4.75F, -41.6F, -10.0F, 9.5F, 0.8F, 0.8F, NSDU)
            .texOffs(174, 191).addBox(-14.2F, -41.6F, -10.0F, 9.45F, 0.8F, 0.8F, NSWDU)
            .texOffs(195, 191).addBox(4.75F, -41.6F, 34.6F, 9.45F, 0.8F, 0.8F, NSEDU)
            .texOffs(216, 191).addBox(-4.75F, -41.6F, 34.6F, 9.5F, 0.8F, 0.8F, NSDU)
            .texOffs(0, 192).addBox(-14.2F, -41.6F, 34.6F, 9.45F, 0.8F, 0.8F, NSWDU)
            .texOffs(169, 179).addBox(-16.0F, -26.0F, 0.0F, 0.5F, 2.0F, 1.0F, CubeDeformation.NONE)
            .texOffs(172, 179).addBox(-15.85F, -15.6F, -7.9F, 0.35F, 1.2F, 1.0F, NSWED)
            .texOffs(0, 180).addBox(-15.85F, -35.6F, -7.9F, 0.35F, 1.2F, 1.0F, CubeDeformation.NONE)
            .texOffs(16, 0).addBox(12.1F, -38.4F, 35.0F, 1.0F, 28.2F, 0.85F, CubeDeformation.NONE)
            .texOffs(20, 0).addBox(-13.1F, -38.4F, 35.0F, 1.0F, 28.2F, 0.85F, CubeDeformation.NONE)
            .texOffs(54, 188).addBox(0.0F, -38.5F, 35.0F, 12.6F, 1.0F, 0.85F, NSDU)
            .texOffs(81, 188).addBox(-12.6F, -38.5F, 35.0F, 12.6F, 1.0F, 0.85F, NSDU)
            .texOffs(166, 195).addBox(-2.2F, -12.5F, 35.4F, 4.4F, 0.9F, 0.4F, SWEDU)
            .texOffs(79, 170).addBox(-0.35F, -15.8F, 35.4F, 0.7F, 3.3F, 0.22F, SWED)
            .texOffs(212, 178).addBox(1.9F, -40.25F, 35.1F, 2.2F, 1.05F, 0.9F, SWEDU)
            .texOffs(219, 178).addBox(-1.1F, -40.25F, 35.1F, 2.2F, 1.05F, 0.9F, SWEDU)
            .texOffs(226, 178).addBox(-4.1F, -40.25F, 35.1F, 2.2F, 1.05F, 0.9F, SWEDU)
            .texOffs(233, 178).addBox(12.3F, -40.05F, 35.1F, 2.2F, 1.05F, 0.9F, SWEDU)
            .texOffs(240, 178).addBox(-14.5F, -40.05F, 35.1F, 2.2F, 1.05F, 0.9F, SWEDU)
            .texOffs(247, 178).addBox(11.5F, -40.45F, -10.0F, 2.2F, 1.05F, 0.9F, NSWEU)
            .texOffs(70, 179).addBox(-13.7F, -40.45F, -10.0F, 2.2F, 1.05F, 0.9F, SWEU)
            .texOffs(138, 198).addBox(-13.8F, -6.95F, 37.9F, 2.6F, 0.9F, 0.3F, SWEDU)
            .texOffs(144, 198).addBox(11.2F, -6.95F, 37.9F, 2.6F, 0.9F, 0.3F, SWEDU), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(21, 192).addBox(-4.4659F, -0.56F, -0.36F, 8.9317F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(13.0019F, -30.6601F, -23.3421F, -1.5708F, 0.3425F, 1.5157F));
        trim_detail.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(41, 192).addBox(-4.4658F, -0.56F, -0.36F, 8.9317F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(-13.0019F, -30.6601F, -23.3421F, -1.5708F, 0.3425F, 1.6259F));
        trim_detail.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(120, 184).addBox(-7.7597F, -0.42F, -0.3F, 15.5193F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(12.7092F, -29.0669F, -25.25F, -1.5708F, 0.3417F, 1.5157F));
        trim_detail.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(153, 184).addBox(-7.7596F, -0.42F, -0.3F, 15.5193F, 0.84F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-12.7092F, -29.0669F, -25.25F, -1.5708F, 0.3417F, 1.6259F));
        trim_detail.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(52, 184).addBox(-7.7597F, -0.24F, -0.5F, 15.5193F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(12.1083F, -29.1F, -25.6F, -1.5708F, 0.3417F, 1.5157F));
        trim_detail.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(86, 184).addBox(-7.7596F, -0.24F, -0.5F, 15.5193F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-12.1083F, -29.1F, -25.6F, -1.5708F, 0.3417F, 1.6259F));
        trim_detail.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(62, 186).addBox(-7.2112F, -0.24F, -0.5F, 14.4222F, 0.48F, 1.0F, SEDU), PartPose.offsetAndRotation(12.1028F, -29.2F, -9.55F, -1.5708F, -0.0069F, 1.5157F));
        trim_detail.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(124, 186).addBox(-7.2111F, -0.24F, -0.5F, 14.4222F, 0.48F, 1.0F, NEDU), PartPose.offsetAndRotation(-12.1028F, -29.2F, -9.55F, -1.5708F, -0.0069F, 1.6259F));
        trim_detail.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(103, 202).addBox(-7.5F, -0.22F, -0.22F, 15.0F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(13.7502F, -22.9055F, -18.9F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(134, 202).addBox(-7.5F, -0.22F, -0.22F, 15.0F, 0.44F, 0.44F, CubeDeformation.NONE), PartPose.offsetAndRotation(-13.7502F, -22.9055F, -18.9F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(253, 201).addBox(-0.3872F, -0.2006F, 0.0F, 0.772F, 0.401F, 0.0F, N), PartPose.offsetAndRotation(14.402F, -12.7884F, -34.0084F, 0.065F, -0.9231F, -0.0004F));
        trim_detail.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(253, 202).addBox(-0.3849F, -0.2006F, 0.0F, 0.772F, 0.401F, 0.0F, N), PartPose.offsetAndRotation(-14.402F, -12.7884F, -34.0084F, 0.065F, 0.9231F, 0.0004F));
        trim_detail.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(253, 199).addBox(-0.6093F, -0.3765F, 0.0F, 1.2184F, 0.752F, 0.0F, N), PartPose.offsetAndRotation(14.3964F, -13.6054F, -34.0082F, -0.9256F, -0.0007F, 1.533F));
        trim_detail.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(253, 200).addBox(-0.6091F, -0.3765F, 0.0F, 1.2184F, 0.752F, 0.0F, N), PartPose.offsetAndRotation(-14.3964F, -13.6054F, -34.0082F, -0.9256F, 0.0007F, -1.533F));
        trim_detail.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(184, 204).addBox(-0.9007F, -0.2006F, 0.0F, 1.8013F, 0.401F, 0.0F, N), PartPose.offsetAndRotation(14.6887F, -12.788F, -32.7047F, 0.0693F, -1.5448F, -0.0026F));
        trim_detail.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(188, 204).addBox(-0.9006F, -0.2006F, 0.0F, 1.8013F, 0.401F, 0.0F, N), PartPose.offsetAndRotation(-14.6887F, -12.788F, -32.7047F, 0.0693F, 1.5448F, 0.0026F));
        trim_detail.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(200, 199).addBox(-0.9007F, -0.6007F, 0.0F, 1.8016F, 1.2011F, 0.0F, N), PartPose.offsetAndRotation(14.6785F, -13.6071F, -32.704F, -0.0442F, -1.5484F, 0.0046F));
        trim_detail.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(204, 199).addBox(-0.9009F, -0.6007F, 0.0F, 1.8016F, 1.2011F, 0.0F, N), PartPose.offsetAndRotation(-14.6785F, -13.6071F, -32.704F, -0.0442F, 1.5484F, -0.0046F));
        trim_detail.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(144, 204).addBox(-14.9F, -19.45F, -14.9F, 2.6F, 0.5F, 0.45F, NWEDU)
            .texOffs(151, 204).addBox(-14.9F, -19.45F, 14.45F, 2.6F, 0.5F, 0.45F, CubeDeformation.NONE)
            .texOffs(0, 188).addBox(-9.6F, -9.3F, -15.85F, 12.35F, 1.1F, 0.7F, NSWDU)
            .texOffs(108, 188).addBox(2.75F, -9.3F, -15.85F, 12.15F, 1.1F, 0.7F, NSDU)
            .texOffs(237, 191).addBox(29.1F, -9.3F, -15.85F, 5.9F, 1.1F, 0.7F, CubeDeformation.NONE)
            .texOffs(27, 188).addBox(-9.6F, -9.3F, 15.15F, 12.35F, 1.1F, 0.7F, NSWDU)
            .texOffs(134, 188).addBox(2.75F, -9.3F, 15.15F, 12.15F, 1.1F, 0.7F, NSEU)
            .texOffs(221, 193).addBox(29.1F, -9.3F, 15.15F, 5.9F, 1.1F, 0.7F, NSEDU)
            .texOffs(160, 188).addBox(-9.0F, -14.4F, 15.4F, 11.5F, 1.2F, 0.5F, NSWDU)
            .texOffs(184, 189).addBox(2.5F, -14.4F, 15.4F, 11.3F, 1.2F, 0.5F, NSEDU)
            .texOffs(208, 189).addBox(-9.0F, -14.4F, -15.9F, 11.5F, 1.2F, 0.5F, NSWDU)
            .texOffs(232, 189).addBox(2.5F, -14.4F, -15.9F, 11.3F, 1.2F, 0.5F, NSEDU)
            .texOffs(146, 194).addBox(30.2F, -14.4F, 15.4F, 4.2F, 0.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(156, 195).addBox(30.2F, -14.4F, -15.9F, 4.2F, 0.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(170, 199).addBox(-7.0F, -12.1F, 15.7F, 2.0F, 1.0F, 0.35F, SWEDU)
            .texOffs(175, 199).addBox(-7.0F, -12.1F, -16.05F, 2.0F, 1.0F, 0.35F, NWEDU)
            .texOffs(180, 199).addBox(9.0F, -12.1F, 15.7F, 2.0F, 1.0F, 0.35F, SWEDU)
            .texOffs(185, 199).addBox(9.0F, -12.1F, -16.05F, 2.0F, 1.0F, 0.35F, NWEDU)
            .texOffs(190, 199).addBox(31.0F, -12.1F, 15.7F, 2.0F, 1.0F, 0.35F, SWEDU)
            .texOffs(195, 199).addBox(31.0F, -12.1F, -16.05F, 2.0F, 1.0F, 0.35F, NWEDU)
            .texOffs(62, 177).addBox(32.1F, -5.2F, -9.6F, 2.4F, 1.2F, 1.2F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(210, 195).addBox(-1.3342F, -0.3F, -0.3F, 2.6683F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(15.7F, -25.72F, -23.1F, -3.1416F, -0.2268F, 3.1416F));
        trim_detail.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(217, 195).addBox(-1.3342F, -0.3F, -0.3F, 2.6683F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(15.7F, -31.0F, -23.1F, -3.1416F, -0.2268F, 3.1416F));
        trim_detail.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(224, 195).addBox(-1.3342F, -0.3F, -0.3F, 2.6683F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-15.7F, -25.72F, -23.1F, 0.0F, -0.2268F, 0.0F));
        trim_detail.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(231, 195).addBox(-1.3342F, -0.3F, -0.3F, 2.6683F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-15.7F, -31.0F, -23.1F, 0.0F, -0.2268F, 0.0F));
        trim_detail.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(83, 170).addBox(-23.0F, -0.55F, -0.55F, 46.0F, 1.1F, 1.1F, NSWU), PartPose.offsetAndRotation(0.0F, -6.8F, 1.0F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(201, 197).addBox(-1.1047F, -3.4F, -0.28F, 2.2095F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(7.0F, -21.0F, -19.6F, 0.4174F, -0.131F, 0.2864F));
        trim_detail.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(201, 197).addBox(-1.1047F, -3.4F, -0.28F, 2.2095F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(7.0F, -21.0F, -19.6F, 0.2675F, -0.3489F, 0.8951F));
        trim_detail.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(201, 197).addBox(-1.1047F, -3.4F, -0.28F, 2.2095F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(7.0F, -21.0F, -19.6F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(201, 197).addBox(-1.1047F, -3.4F, -0.28F, 2.2095F, 0.45F, 0.56F, NSU), PartPose.offsetAndRotation(7.0F, -21.0F, -19.6F, -0.2675F, -0.3489F, 2.2465F));
        trim_detail.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(201, 197).addBox(-1.1047F, -3.4F, -0.28F, 2.2095F, 0.45F, 0.56F, NSU), PartPose.offsetAndRotation(7.0F, -21.0F, -19.6F, -0.4174F, -0.131F, 2.8552F));
        trim_detail.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(201, 197).addBox(-1.1047F, -3.4F, -0.28F, 2.2095F, 0.45F, 0.56F, NSU), PartPose.offsetAndRotation(7.0F, -21.0F, -19.6F, -0.4174F, 0.131F, -2.8552F));
        trim_detail.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(201, 197).addBox(-1.1047F, -3.4F, -0.28F, 2.2095F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(7.0F, -21.0F, -19.6F, -0.2675F, 0.3489F, -2.2465F));
        trim_detail.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(201, 197).addBox(-1.1047F, -3.4F, -0.28F, 2.2095F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(7.0F, -21.0F, -19.6F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(201, 197).addBox(-1.1047F, -3.4F, -0.28F, 2.2095F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(7.0F, -21.0F, -19.6F, 0.2675F, 0.3489F, -0.8951F));
    }

    private static void trim2(PartDefinition root) {
        PartDefinition trim_detail = root.getChild("trim").getChild("detail");
        PartDefinition trim = root.getChild("trim");
        trim_detail.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(201, 197).addBox(-1.1047F, -3.4F, -0.28F, 2.2095F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(7.0F, -21.0F, -19.6F, 0.4174F, 0.131F, -0.2864F));
        trim_detail.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(254, 178).addBox(6.65F, -24.1F, -19.72F, 0.7F, 2.7F, 0.24F, NSW), PartPose.offsetAndRotation(-14.0F, -35.6275F, -4.7947F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(254, 178).addBox(6.65F, -24.1F, -19.72F, 0.7F, 2.7F, 0.24F, NSE), PartPose.offsetAndRotation(28.0F, -22.9392F, 1.122F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(254, 178).addBox(6.65F, -24.1F, -19.72F, 0.7F, 2.7F, 0.24F, NSWE), PartPose.offsetAndRotation(14.0F, -48.3158F, -10.7114F, -0.4363F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(136, 194).addBox(-23.6F, -21.5F, -7.5F, 3.7F, 1.0F, 1.0F, NSD), PartPose.offsetAndRotation(0.0F, -10.2509F, 7.0386F, 1.5708F, -1.1345F, -1.5708F));
        trim_detail.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(158, 204).addBox(7.4F, -21.15F, -21.2F, 2.0F, 0.25F, 0.3F, NSED)
            .texOffs(163, 204).addBox(4.6F, -21.15F, -21.2F, 2.0F, 0.25F, 0.3F, NSWD), PartPose.offsetAndRotation(0.0F, -10.2509F, 7.0386F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(208, 199).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(8.6F, -13.8F, -24.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(211, 199).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(7.0F, -13.8F, -24.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(214, 199).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SED), PartPose.offsetAndRotation(5.4F, -13.8F, -24.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(39, 194).addBox(4.4F, -27.2F, -13.5F, 5.2F, 0.7F, 1.1F, NSWED)
            .texOffs(217, 199).addBox(7.9F, -28.5F, -13.1F, 0.4F, 1.4F, 0.4F, N)
            .texOffs(219, 199).addBox(5.7F, -28.5F, -13.1F, 0.4F, 1.4F, 0.4F, N)
            .texOffs(225, 120).addBox(10.3F, -27.0F, -12.3F, 0.8F, 9.0F, 0.15F, NSE)
            .texOffs(52, 194).addBox(-9.6F, -27.2F, -13.5F, 5.2F, 0.7F, 1.1F, NSWED)
            .texOffs(221, 199).addBox(-6.1F, -28.5F, -13.1F, 0.4F, 1.4F, 0.4F, N)
            .texOffs(223, 199).addBox(-8.3F, -28.5F, -13.1F, 0.4F, 1.4F, 0.4F, N)
            .texOffs(227, 120).addBox(-11.1F, -27.0F, -12.3F, 0.8F, 9.0F, 0.15F, NSW), PartPose.offsetAndRotation(0.0F, 2.4079F, -3.4903F, -0.2094F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(251, 126).addBox(-12.9F, 15.2F, -18.4F, 1.2F, 6.6F, 0.8F, NEU)
            .texOffs(251, 134).addBox(11.7F, 15.2F, -18.4F, 1.2F, 6.6F, 0.8F, NWU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(3, 182).addBox(-22.3F, -0.45F, -0.45F, 44.6F, 0.9F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(15.11F, -40.81F, 12.7F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(95, 182).addBox(-22.3F, -0.45F, -0.45F, 44.6F, 0.9F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(-15.11F, -40.81F, 12.7F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(207, 197).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NSWDU), PartPose.offsetAndRotation(15.3F, -6.0F, 22.0F, 1.5708F, -0.2109F, -1.5708F));
        trim_detail.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(213, 197).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(15.3F, -6.0F, 22.0F, 1.5708F, -0.4581F, -1.5708F));
        trim_detail.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(219, 197).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(15.3F, -6.0F, 22.0F, 1.5708F, -0.7054F, -1.5708F));
        trim_detail.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(225, 197).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(15.3F, -6.0F, 22.0F, 1.5708F, -0.9527F, -1.5708F));
        trim_detail.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(231, 197).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(15.3F, -6.0F, 22.0F, 1.5708F, -1.1999F, -1.5708F));
        trim_detail.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(237, 197).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(15.3F, -6.0F, 22.0F, 1.5708F, -1.4472F, -1.5708F));
        trim_detail.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(243, 197).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(15.3F, -6.0F, 22.0F, -1.5708F, -1.4472F, 1.5708F));
        trim_detail.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(249, 197).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(15.3F, -6.0F, 22.0F, -1.5708F, -1.1999F, 1.5708F));
        trim_detail.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(0, 198).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(15.3F, -6.0F, 22.0F, -1.5708F, -0.9527F, 1.5708F));
        trim_detail.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(6, 198).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(15.3F, -6.0F, 22.0F, -1.5708F, -0.7054F, 1.5708F));
        trim_detail.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(12, 198).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(15.3F, -6.0F, 22.0F, -1.5708F, -0.4581F, 1.5708F));
        trim_detail.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(18, 198).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NSEDU), PartPose.offsetAndRotation(15.3F, -6.0F, 22.0F, -1.5708F, -0.2109F, 1.5708F));
        trim_detail.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(24, 198).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NSWDU), PartPose.offsetAndRotation(-15.3F, -6.0F, 22.0F, 1.5708F, -0.2109F, -1.5708F));
        trim_detail.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(30, 198).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(-15.3F, -6.0F, 22.0F, 1.5708F, -0.4581F, -1.5708F));
        trim_detail.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(36, 198).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(-15.3F, -6.0F, 22.0F, 1.5708F, -0.7054F, -1.5708F));
        trim_detail.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(42, 198).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(-15.3F, -6.0F, 22.0F, 1.5708F, -0.9527F, -1.5708F));
        trim_detail.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(48, 198).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(-15.3F, -6.0F, 22.0F, 1.5708F, -1.1999F, -1.5708F));
        trim_detail.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(54, 198).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(-15.3F, -6.0F, 22.0F, 1.5708F, -1.4472F, -1.5708F));
        trim_detail.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(60, 198).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(-15.3F, -6.0F, 22.0F, -1.5708F, -1.4472F, 1.5708F));
        trim_detail.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(66, 198).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(-15.3F, -6.0F, 22.0F, -1.5708F, -1.1999F, 1.5708F));
        trim_detail.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(72, 198).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(-15.3F, -6.0F, 22.0F, -1.5708F, -0.9527F, 1.5708F));
        trim_detail.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(78, 198).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(-15.3F, -6.0F, 22.0F, -1.5708F, -0.7054F, 1.5708F));
        trim_detail.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(84, 198).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NSDU), PartPose.offsetAndRotation(-15.3F, -6.0F, 22.0F, -1.5708F, -0.4581F, 1.5708F));
        trim_detail.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(90, 198).addBox(-0.9817F, -7.9F, -0.45F, 1.9633F, 0.65F, 0.9F, NSEDU), PartPose.offsetAndRotation(-15.3F, -6.0F, 22.0F, -1.5708F, -0.2109F, 1.5708F));
        trim_detail.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(81, 170).addBox(-0.3314F, -1.5F, -0.8F, 0.6627F, 3.0F, 0.25F, NSU), PartPose.offsetAndRotation(9.0F, -4.6F, 33.6F, -1.5708F, 0.0F, 0.3927F));
        trim_detail.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(81, 170).addBox(-0.3314F, -1.5F, -0.8F, 0.6627F, 3.0F, 0.25F, NSDU), PartPose.offsetAndRotation(9.0F, -4.6F, 33.6F, -1.5708F, 0.0F, 1.1781F));
        trim_detail.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(81, 170).addBox(-0.3314F, -1.5F, -0.8F, 0.6627F, 3.0F, 0.25F, NSDU), PartPose.offsetAndRotation(9.0F, -4.6F, 33.6F, -1.5708F, 0.0F, 1.9635F));
        trim_detail.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(81, 170).addBox(-0.3314F, -1.5F, -0.8F, 0.6627F, 3.0F, 0.25F, NSDU), PartPose.offsetAndRotation(9.0F, -4.6F, 33.6F, -1.5708F, 0.0F, 2.7489F));
        trim_detail.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(81, 170).addBox(-0.3314F, -1.5F, -0.8F, 0.6627F, 3.0F, 0.25F, NSDU), PartPose.offsetAndRotation(9.0F, -4.6F, 33.6F, -1.5708F, 0.0F, -2.7489F));
        trim_detail.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(81, 170).addBox(-0.3314F, -1.5F, -0.8F, 0.6627F, 3.0F, 0.25F, NSDU), PartPose.offsetAndRotation(9.0F, -4.6F, 33.6F, -1.5708F, 0.0F, -1.9635F));
        trim_detail.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(81, 170).addBox(-0.3314F, -1.5F, -0.8F, 0.6627F, 3.0F, 0.25F, NSDU), PartPose.offsetAndRotation(9.0F, -4.6F, 33.6F, -1.5708F, 0.0F, -1.1781F));
        trim_detail.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(81, 170).addBox(-0.3314F, -1.5F, -0.8F, 0.6627F, 3.0F, 0.25F, NSU), PartPose.offsetAndRotation(9.0F, -4.6F, 33.6F, -1.5708F, 0.0F, -0.3927F));
        trim_detail.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(194, 195).addBox(-2.0F, -0.65F, -0.2F, 4.0F, 1.3F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -34.6F, -24.0F, 0.1396F, 0.0F, 0.0F));
        PartDefinition axle_front = trim.addOrReplaceChild("axle_front", CubeListBuilder.create()
            .texOffs(60, 147).addBox(-1.6F, -7.5F, -24.5F, 3.2F, 3.0F, 3.0F, NSWEU)
            .texOffs(140, 196).addBox(7.7F, -7.0F, -23.8F, 1.6F, 0.4F, 1.6F, NSWU)
            .texOffs(140, 196).addBox(-9.3F, -7.0F, -23.8F, 1.6F, 0.4F, 1.6F, NSEU), PartPose.offset(0.0F, 0.0F, 0.0F));
        axle_front.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(140, 196).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(8.5F, -7.7F, -23.0F, 0.0F, -0.3491F, 0.0F));
        axle_front.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(140, 196).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(8.5F, -8.6F, -23.0F, 0.0F, -0.6981F, 0.0F));
        axle_front.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(140, 196).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(8.5F, -9.5F, -23.0F, 0.0F, -1.0472F, 0.0F));
        axle_front.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(140, 196).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-8.5F, -7.7F, -23.0F, 0.0F, -0.3491F, 0.0F));
        axle_front.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(140, 196).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-8.5F, -8.6F, -23.0F, 0.0F, -0.6981F, 0.0F));
        axle_front.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(140, 196).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-8.5F, -9.5F, -23.0F, 0.0F, -1.0472F, 0.0F));
        axle_front.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(135, 173).addBox(-10.0F, -6.6F, -23.6F, 20.0F, 1.2F, 1.2F, NSWEU), PartPose.ZERO);
        PartDefinition axle_rear = trim.addOrReplaceChild("axle_rear", CubeListBuilder.create()
            .texOffs(73, 147).addBox(-1.6F, -7.5F, 20.5F, 3.2F, 3.0F, 3.0F, NSWEU)
            .texOffs(140, 196).addBox(7.85F, -7.0F, 21.2F, 1.6F, 0.4F, 1.6F, NSWU)
            .texOffs(140, 196).addBox(-9.45F, -7.0F, 21.2F, 1.6F, 0.4F, 1.6F, NSEU), PartPose.offset(0.0F, 0.0F, 0.0F));
        axle_rear.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(140, 196).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(8.65F, -7.7F, 22.0F, 0.0F, -0.3491F, 0.0F));
        axle_rear.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(140, 196).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(8.65F, -8.6F, 22.0F, 0.0F, -0.6981F, 0.0F));
        axle_rear.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(140, 196).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(8.65F, -9.5F, 22.0F, 0.0F, -1.0472F, 0.0F));
        axle_rear.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(140, 196).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-8.65F, -7.7F, 22.0F, 0.0F, -0.3491F, 0.0F));
        axle_rear.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(140, 196).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-8.65F, -8.6F, 22.0F, 0.0F, -0.6981F, 0.0F));
        axle_rear.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(140, 196).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-8.65F, -9.5F, 22.0F, 0.0F, -1.0472F, 0.0F));
        axle_rear.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(0, 174).addBox(-10.15F, -6.6F, 21.4F, 20.3F, 1.2F, 1.2F, CubeDeformation.NONE), PartPose.ZERO);
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create()
            .texOffs(249, 150).addBox(10.25F, -17.2F, -35.85F, 2.5F, 4.0F, 0.65F, NWEDU)
            .texOffs(249, 155).addBox(-12.75F, -17.2F, -35.85F, 2.5F, 4.0F, 0.65F, NWEDU)
            .texOffs(12, 177).addBox(4.4F, -24.3F, -23.85F, 5.2F, 2.4F, 0.4F, SWE)
            .texOffs(13, 170).addBox(-2.3F, -23.9F, -24.2F, 4.6F, 2.9F, 0.5F, NSWED)
            .texOffs(170, 130).addBox(-15.1F, -20.0F, 35.2F, 2.0F, 7.6F, 0.7F, SWDU)
            .texOffs(176, 130).addBox(13.1F, -20.0F, 35.2F, 2.0F, 7.6F, 0.7F, SEDU)
            .texOffs(153, 179).addBox(-14.85F, -19.696F, 35.7F, 1.5F, 2.28F, 0.3F, SE)
            .texOffs(157, 179).addBox(13.35F, -19.696F, 35.7F, 1.5F, 2.28F, 0.3F, SE)
            .texOffs(161, 179).addBox(-14.85F, -14.68F, 35.7F, 1.5F, 1.976F, 0.3F, SE)
            .texOffs(165, 179).addBox(13.35F, -14.68F, 35.7F, 1.5F, 1.976F, 0.3F, SE), PartPose.offset(0.0F, 24.0F, 0.0F));
        lights.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(77, 179).addBox(8.1F, -38.5F, -22.1F, 1.8F, 1.05F, 1.0F, NSWED)
            .texOffs(83, 179).addBox(3.6F, -38.5F, -22.1F, 1.8F, 1.05F, 1.0F, NSWED)
            .texOffs(89, 179).addBox(-0.9F, -38.5F, -22.1F, 1.8F, 1.05F, 1.0F, NSWED)
            .texOffs(95, 179).addBox(-5.4F, -38.5F, -22.1F, 1.8F, 1.05F, 1.0F, NSWED)
            .texOffs(101, 179).addBox(-9.9F, -38.5F, -22.1F, 1.8F, 1.05F, 1.0F, NSWED)
            .texOffs(96, 198).addBox(2.1F, -40.4F, 35.0F, 1.8F, 1.05F, 0.8F, NSWED)
            .texOffs(102, 198).addBox(-0.9F, -40.4F, 35.0F, 1.8F, 1.05F, 0.8F, NSWED)
            .texOffs(108, 198).addBox(-3.9F, -40.4F, 35.0F, 1.8F, 1.05F, 0.8F, NSWED)
            .texOffs(114, 198).addBox(12.5F, -40.2F, 35.0F, 1.8F, 1.05F, 0.8F, CubeDeformation.NONE)
            .texOffs(120, 198).addBox(-14.3F, -40.2F, 35.0F, 1.8F, 1.05F, 0.8F, CubeDeformation.NONE)
            .texOffs(126, 198).addBox(11.7F, -40.6F, -10.1F, 1.8F, 1.05F, 0.8F, D)
            .texOffs(132, 198).addBox(-13.5F, -40.6F, -10.1F, 1.8F, 1.05F, 0.8F, D), PartPose.ZERO);
    }

    private static void signalL(PartDefinition root) {
        root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(24, 170).addBox(10.12F, -12.93F, -35.95F, 2.76F, 2.86F, 0.88F, CubeDeformation.NONE)
            .texOffs(74, 170).addBox(13.22F, -19.826F, 35.57F, 1.76F, 2.54F, 0.56F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void signalR(PartDefinition root) {
        root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(32, 170).addBox(-12.88F, -12.93F, -35.95F, 2.76F, 2.86F, 0.88F, CubeDeformation.NONE)
            .texOffs(69, 170).addBox(-14.98F, -19.826F, 35.57F, 1.76F, 2.54F, 0.56F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void wheelFl(PartDefinition root) {
        PartDefinition wheel_fl = root.addOrReplaceChild("wheel_fl", CubeListBuilder.create()
            .texOffs(64, 170).addBox(1.4319F, -0.792F, -0.792F, 0.48F, 1.584F, 1.584F, NSEDU)
            .texOffs(253, 203).addBox(1.5819F, -1.3693F, 0.6219F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 203).addBox(1.5819F, 0.2245F, 1.1398F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 203).addBox(1.5819F, 1.2096F, -0.216F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 203).addBox(1.5819F, 0.2245F, -1.5718F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 203).addBox(1.5819F, -1.3693F, -1.0539F, 0.292F, 0.432F, 0.432F, NSEDU), PartPose.offset(12.75F, 18.0F, -23.0F));
        wheel_fl.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(195, 108).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(2.2F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(219, 108).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-2.2F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, -1.309F, 1.5708F));
        wheel_fl.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, -0.2618F, 1.5708F));
        wheel_fl.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, 0.2618F, 1.5708F));
        wheel_fl.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, 1.309F, 1.5708F));
        wheel_fl.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, 1.309F, -1.5708F));
        wheel_fl.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, 0.2618F, -1.5708F));
        wheel_fl.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, -0.2618F, -1.5708F));
        wheel_fl.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, -1.309F, -1.5708F));
        wheel_fl.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(64, 139).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(1.6319F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(80, 139).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(0.5319F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(149, 179).addBox(-0.38F, -0.5544F, -0.5544F, 0.4F, 1.1088F, 1.1088F, NSEDU), PartPose.offsetAndRotation(1.9119F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelFr(PartDefinition root) {
        PartDefinition wheel_fr = root.addOrReplaceChild("wheel_fr", CubeListBuilder.create(), PartPose.offset(-12.75F, 18.0F, -23.0F));
        wheel_fr.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(195, 108).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-2.2F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(219, 108).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(2.2F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, 1.309F, 1.5708F));
        wheel_fr.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, 0.2618F, 1.5708F));
        wheel_fr.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, -0.2618F, 1.5708F));
        wheel_fr.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, -1.309F, 1.5708F));
        wheel_fr.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, -1.309F, -1.5708F));
        wheel_fr.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, -0.2618F, -1.5708F));
        wheel_fr.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, 0.2618F, -1.5708F));
        wheel_fr.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, 1.309F, -1.5708F));
        wheel_fr.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(64, 139).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-1.6319F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(80, 139).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-0.5319F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(64, 170).addBox(1.4319F, -0.792F, -0.792F, 0.48F, 1.584F, 1.584F, NSEDU)
            .texOffs(253, 203).addBox(1.5819F, -1.3693F, 0.6219F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 203).addBox(1.5819F, 0.2245F, 1.1398F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 203).addBox(1.5819F, 1.2096F, -0.216F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 203).addBox(1.5819F, 0.2245F, -1.5718F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 203).addBox(1.5819F, -1.3693F, -1.0539F, 0.292F, 0.432F, 0.432F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(149, 179).addBox(-0.38F, -0.5544F, -0.5544F, 0.4F, 1.1088F, 1.1088F, NSEDU), PartPose.offsetAndRotation(-1.9119F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
    }

    private static void wheelRl(PartDefinition root) {
        PartDefinition wheel_rl = root.addOrReplaceChild("wheel_rl", CubeListBuilder.create()
            .texOffs(64, 170).addBox(1.4319F, -0.792F, -0.792F, 0.48F, 1.584F, 1.584F, NSEDU)
            .texOffs(253, 203).addBox(1.5819F, -1.3693F, 0.6219F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 203).addBox(1.5819F, 0.2245F, 1.1398F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 203).addBox(1.5819F, 1.2096F, -0.216F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 203).addBox(1.5819F, 0.2245F, -1.5718F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 203).addBox(1.5819F, -1.3693F, -1.0539F, 0.292F, 0.432F, 0.432F, NSEDU), PartPose.offset(12.75F, 18.0F, 22.0F));
        wheel_rl.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(195, 108).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(2.2F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(219, 108).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-2.2F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, -1.309F, 1.5708F));
        wheel_rl.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, -0.2618F, 1.5708F));
        wheel_rl.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, 0.2618F, 1.5708F));
        wheel_rl.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, 1.309F, 1.5708F));
        wheel_rl.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, 1.309F, -1.5708F));
        wheel_rl.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, 0.2618F, -1.5708F));
        wheel_rl.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, -0.2618F, -1.5708F));
        wheel_rl.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, -1.309F, -1.5708F));
        wheel_rl.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(64, 139).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(1.6319F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(80, 139).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(0.5319F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(149, 179).addBox(-0.38F, -0.5544F, -0.5544F, 0.4F, 1.1088F, 1.1088F, NSEDU), PartPose.offsetAndRotation(1.9119F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelRr(PartDefinition root) {
        PartDefinition wheel_rr = root.addOrReplaceChild("wheel_rr", CubeListBuilder.create(), PartPose.offset(-12.75F, 18.0F, 22.0F));
        wheel_rr.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r394", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r395", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r396", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r397", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r398", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r399", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r400", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r401", CubeListBuilder.create()
            .texOffs(222, 157).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r402", CubeListBuilder.create()
            .texOffs(195, 108).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-2.2F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r403", CubeListBuilder.create()
            .texOffs(219, 108).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(2.2F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r404", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, 1.309F, 1.5708F));
        wheel_rr.addOrReplaceChild("r405", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r406", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, 0.2618F, 1.5708F));
        wheel_rr.addOrReplaceChild("r407", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, -0.2618F, 1.5708F));
        wheel_rr.addOrReplaceChild("r408", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r409", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, -1.309F, 1.5708F));
        wheel_rr.addOrReplaceChild("r410", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, -1.309F, -1.5708F));
        wheel_rr.addOrReplaceChild("r411", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r412", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, -0.2618F, -1.5708F));
        wheel_rr.addOrReplaceChild("r413", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, 0.2618F, -1.5708F));
        wheel_rr.addOrReplaceChild("r414", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r415", CubeListBuilder.create()
            .texOffs(107, 179).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, 1.309F, -1.5708F));
        wheel_rr.addOrReplaceChild("r416", CubeListBuilder.create()
            .texOffs(64, 139).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-1.6319F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r417", CubeListBuilder.create()
            .texOffs(80, 139).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-0.5319F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r418", CubeListBuilder.create()
            .texOffs(64, 170).addBox(1.4319F, -0.792F, -0.792F, 0.48F, 1.584F, 1.584F, NSEDU)
            .texOffs(253, 203).addBox(1.5819F, -1.3693F, 0.6219F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 203).addBox(1.5819F, 0.2245F, 1.1398F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 203).addBox(1.5819F, 1.2096F, -0.216F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 203).addBox(1.5819F, 0.2245F, -1.5718F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(253, 203).addBox(1.5819F, -1.3693F, -1.0539F, 0.292F, 0.432F, 0.432F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r419", CubeListBuilder.create()
            .texOffs(149, 179).addBox(-0.38F, -0.5544F, -0.5544F, 0.4F, 1.1088F, 1.1088F, NSEDU), PartPose.offsetAndRotation(-1.9119F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
    }
}
