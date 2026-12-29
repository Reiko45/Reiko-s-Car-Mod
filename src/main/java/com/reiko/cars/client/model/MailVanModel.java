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
 * Mail Van: the same model as {@code blockbench/mail_van.bbmodel}. Both are written, with the texture
 * {@code textures/entity/car/mail_van.png}, by {@code tools/models/build.py mail_van}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link CarModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class MailVanModel {
    private static final Set<Direction> D = EnumSet.of(Direction.DOWN);
    private static final Set<Direction> N = EnumSet.of(Direction.NORTH);
    private static final Set<Direction> NDU = EnumSet.of(Direction.NORTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NE = EnumSet.of(Direction.NORTH, Direction.EAST);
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
    private static final Set<Direction> SW = EnumSet.of(Direction.SOUTH, Direction.WEST);
    private static final Set<Direction> SWD = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN);
    private static final Set<Direction> SWE = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> SWED = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> SWEDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);

    private MailVanModel() {
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        body(root);
        body2(root);
        trim(root);
        trim2(root);
        wheelFl(root);
        wheelFr(root);
        wheelRl(root);
        wheelRr(root);
        lights(root);
        signalL(root);
        signalR(root);
        return LayerDefinition.create(mesh, 512, 256);
    }

    private static void body(PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(213, 92).addBox(-13.4F, -12.0F, -36.2F, 26.8F, 4.2F, 0.0F, N)
            .texOffs(329, 92).addBox(-13.4F, -16.6F, -36.2F, 26.8F, 4.6F, 0.0F, N), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(308, 119).addBox(-1.389F, -0.8939F, 0.0F, 2.8913F, 1.755F, 0.0F, N), PartPose.offsetAndRotation(-13.175F, -6.95F, -35.3F, 0.2742F, 0.8244F, -0.1986F));
        body.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(314, 119).addBox(-1.5023F, -0.8939F, 0.0F, 2.8913F, 1.755F, 0.0F, N), PartPose.offsetAndRotation(13.175F, -6.95F, -35.3F, 0.2742F, -0.8244F, 0.1986F));
        body.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(476, 108).addBox(-2.4978F, -1.2097F, 0.0F, 4.8083F, 2.3472F, 0.0F, N), PartPose.offsetAndRotation(-13.85F, -9.95F, -35.3F, 0.9147F, -0.0127F, 1.4919F));
        body.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(486, 108).addBox(-2.3106F, -1.2097F, 0.0F, 4.8083F, 2.3472F, 0.0F, N), PartPose.offsetAndRotation(13.85F, -9.95F, -35.3F, 0.9147F, 0.0127F, -1.4919F));
        body.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(123, 106).addBox(-2.8216F, -1.126F, 0.0F, 6.3422F, 2.2731F, 0.0F, N), PartPose.offsetAndRotation(-13.9F, -14.85F, -35.3F, -0.9237F, -0.0032F, -1.5166F));
        body.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(451, 108).addBox(-3.5206F, -1.126F, 0.0F, 6.3422F, 2.2731F, 0.0F, N), PartPose.offsetAndRotation(13.9F, -14.85F, -35.3F, -0.9237F, 0.0032F, 1.5166F));
        body.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(462, 117).addBox(-1.7304F, -0.7405F, 0.0F, 3.4298F, 1.618F, 0.0F, N), PartPose.offsetAndRotation(-13.3F, -18.15F, -35.3F, 0.2959F, 0.6623F, 1.0658F));
        body.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(469, 117).addBox(-1.6995F, -0.7405F, 0.0F, 3.4298F, 1.618F, 0.0F, N), PartPose.offsetAndRotation(13.3F, -18.15F, -35.3F, 0.2959F, -0.6623F, -1.0658F));
        body.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(414, 117).addBox(-1.9928F, -0.9245F, 0.0F, 3.9491F, 1.7676F, 0.0F, N), PartPose.offsetAndRotation(-14.2875F, -6.4F, -32.6F, -0.5163F, 1.3151F, -0.8757F));
        body.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(422, 117).addBox(-1.9563F, -0.9245F, 0.0F, 3.9491F, 1.7676F, 0.0F, N), PartPose.offsetAndRotation(14.2875F, -6.4F, -32.6F, -0.5163F, -1.3151F, 0.8757F));
        body.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(266, 105).addBox(-2.6965F, -1.8121F, 0.0F, 5.5913F, 3.6207F, 0.0F, N), PartPose.offsetAndRotation(-14.7125F, -9.7F, -32.6F, 1.4718F, -0.0007F, 1.5159F));
        body.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(278, 105).addBox(-2.8948F, -1.8121F, 0.0F, 5.5913F, 3.6207F, 0.0F, N), PartPose.offsetAndRotation(14.7125F, -9.7F, -32.6F, 1.4718F, 0.0007F, -1.5159F));
        body.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(120, 102).addBox(-3.7599F, -1.8064F, 0.0F, 8.2074F, 3.6147F, 0.0F, N), PartPose.offsetAndRotation(-14.6875F, -15.75F, -32.6F, -1.4858F, -0.0003F, -1.5251F));
        body.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(137, 105).addBox(-4.4475F, -1.8064F, 0.0F, 8.2074F, 3.6147F, 0.0F, N), PartPose.offsetAndRotation(14.6875F, -15.75F, -32.6F, -1.4858F, 0.0003F, 1.5251F));
        body.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(357, 117).addBox(-2.2486F, -0.901F, 0.0F, 4.5291F, 1.624F, 0.0F, N), PartPose.offsetAndRotation(-14.1125F, -19.95F, -32.6F, 0.7725F, 1.0878F, 1.3987F));
        body.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(367, 117).addBox(-2.2805F, -0.901F, 0.0F, 4.5291F, 1.624F, 0.0F, N), PartPose.offsetAndRotation(14.1125F, -19.95F, -32.6F, 0.7725F, -1.0878F, -1.3987F));
        body.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(413, 119).addBox(-0.9F, -0.8189F, 0.0F, 1.8F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(-14.575F, -6.0F, -29.9F, 0.2154F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(417, 119).addBox(-0.9F, -0.8189F, 0.0F, 1.8F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(14.575F, -6.0F, -29.9F, 0.2154F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(324, 117).addBox(-2.603F, -0.9F, 0.0F, 5.206F, 1.8F, 0.0F, N), PartPose.offsetAndRotation(-14.875F, -9.4F, -29.9F, 1.5708F, 0.0F, 1.5228F));
        body.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(335, 117).addBox(-2.603F, -0.9F, 0.0F, 5.206F, 1.8F, 0.0F, N), PartPose.offsetAndRotation(14.875F, -9.4F, -29.9F, -1.5708F, 0.0F, 1.6188F));
        body.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(494, 115).addBox(-4.2036F, -0.9F, 0.0F, 8.6071F, 1.8001F, 0.0F, N), PartPose.offsetAndRotation(-14.825F, -16.2F, -29.9F, -1.5662F, 0.0F, -1.5292F));
        body.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(228, 117).addBox(-4.4035F, -0.9F, 0.0F, 8.6071F, 1.8001F, 0.0F, N), PartPose.offsetAndRotation(14.825F, -16.2F, -29.9F, -1.5662F, 0.0F, 1.5292F));
        body.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(245, 86).addBox(-6.47F, -2.603F, 0.0F, 12.94F, 5.206F, 0.0F, N), PartPose.offsetAndRotation(-14.875F, -9.4F, -22.43F, 0.048F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(349, 86).addBox(-6.47F, -2.603F, 0.0F, 12.94F, 5.206F, 0.0F, N), PartPose.offsetAndRotation(14.875F, -9.4F, -22.43F, 0.048F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(441, 70).addBox(-6.47F, -4.4035F, 0.0F, 12.94F, 8.807F, 0.0F, N), PartPose.offsetAndRotation(-14.825F, -16.4F, -22.43F, -0.0398F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(467, 70).addBox(-6.47F, -4.4035F, 0.0F, 12.94F, 8.807F, 0.0F, N), PartPose.offsetAndRotation(14.825F, -16.4F, -22.43F, -0.0398F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(52, 114).addBox(-6.47F, -0.8189F, 0.0F, 12.94F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(-14.575F, -6.0F, -9.49F, 0.2154F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(78, 115).addBox(-6.47F, -0.8189F, 0.0F, 12.94F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(14.575F, -6.0F, -9.49F, 0.2154F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(375, 86).addBox(-6.47F, -2.603F, 0.0F, 12.94F, 5.206F, 0.0F, N), PartPose.offsetAndRotation(-14.875F, -9.4F, -9.49F, 0.048F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(401, 86).addBox(-6.47F, -2.603F, 0.0F, 12.94F, 5.206F, 0.0F, N), PartPose.offsetAndRotation(14.875F, -9.4F, -9.49F, 0.048F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(353, 77).addBox(-6.47F, -4.4035F, 0.0F, 12.94F, 8.807F, 0.0F, N), PartPose.offsetAndRotation(-14.825F, -16.4F, -9.49F, -0.0398F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(379, 77).addBox(-6.47F, -4.4035F, 0.0F, 12.94F, 8.807F, 0.0F, N), PartPose.offsetAndRotation(14.825F, -16.4F, -9.49F, -0.0398F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(156, 115).addBox(-6.47F, -0.8189F, 0.0F, 12.94F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(-14.575F, -6.0F, 3.45F, 0.2154F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(182, 115).addBox(-6.47F, -0.8189F, 0.0F, 12.94F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(14.575F, -6.0F, 3.45F, 0.2154F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(427, 86).addBox(-6.47F, -2.603F, 0.0F, 12.94F, 5.206F, 0.0F, N), PartPose.offsetAndRotation(-14.875F, -9.4F, 3.45F, 0.048F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(453, 86).addBox(-6.47F, -2.603F, 0.0F, 12.94F, 5.206F, 0.0F, N), PartPose.offsetAndRotation(14.875F, -9.4F, 3.45F, 0.048F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(405, 77).addBox(-6.47F, -4.4035F, 0.0F, 12.94F, 8.807F, 0.0F, N), PartPose.offsetAndRotation(-14.825F, -16.4F, 3.45F, -0.0398F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(280, 78).addBox(-6.47F, -4.4035F, 0.0F, 12.94F, 8.807F, 0.0F, N), PartPose.offsetAndRotation(14.825F, -16.4F, 3.45F, -0.0398F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(260, 115).addBox(-6.47F, -0.8189F, 0.0F, 12.94F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(-14.575F, -6.0F, 16.39F, 0.2154F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(286, 115).addBox(-6.47F, -0.8189F, 0.0F, 12.94F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(14.575F, -6.0F, 16.39F, 0.2154F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(479, 86).addBox(-6.47F, -2.603F, 0.0F, 12.94F, 5.206F, 0.0F, N), PartPose.offsetAndRotation(-14.875F, -9.4F, 16.39F, 0.048F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(78, 87).addBox(-6.47F, -2.603F, 0.0F, 12.94F, 5.206F, 0.0F, N), PartPose.offsetAndRotation(14.875F, -9.4F, 16.39F, 0.048F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(306, 78).addBox(-6.47F, -4.4035F, 0.0F, 12.94F, 8.807F, 0.0F, N), PartPose.offsetAndRotation(-14.825F, -16.4F, 16.39F, -0.0398F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(0, 79).addBox(-6.47F, -4.4035F, 0.0F, 12.94F, 8.807F, 0.0F, N), PartPose.offsetAndRotation(14.825F, -16.4F, 16.39F, -0.0398F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(364, 115).addBox(-6.47F, -0.8189F, 0.0F, 12.94F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(-14.575F, -6.0F, 29.33F, 0.2154F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(390, 115).addBox(-6.47F, -0.8189F, 0.0F, 12.94F, 1.6378F, 0.0F, N), PartPose.offsetAndRotation(14.575F, -6.0F, 29.33F, 0.2154F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(104, 87).addBox(-6.47F, -2.603F, 0.0F, 12.94F, 5.206F, 0.0F, N), PartPose.offsetAndRotation(-14.875F, -9.4F, 29.33F, 0.048F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(130, 87).addBox(-6.47F, -2.603F, 0.0F, 12.94F, 5.206F, 0.0F, N), PartPose.offsetAndRotation(14.875F, -9.4F, 29.33F, 0.048F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(26, 79).addBox(-6.47F, -4.4035F, 0.0F, 12.94F, 8.807F, 0.0F, N), PartPose.offsetAndRotation(-14.825F, -16.4F, 29.33F, -0.0398F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(52, 79).addBox(-6.47F, -4.4035F, 0.0F, 12.94F, 8.807F, 0.0F, N), PartPose.offsetAndRotation(14.825F, -16.4F, 29.33F, -0.0398F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(356, 38).addBox(-9.1624F, -5.984F, 0.0F, 22.406F, 13.26F, 0.0F, N), PartPose.offsetAndRotation(14.5111F, -29.76F, -24.416F, 1.5708F, 0.0F, -1.5939F));
        body.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(401, 38).addBox(-13.2436F, -5.984F, 0.0F, 22.406F, 13.26F, 0.0F, N), PartPose.offsetAndRotation(-14.5111F, -29.76F, -24.416F, 1.5708F, 0.0F, 1.5939F));
        body.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(122, 42).addBox(-11.203F, -6.63F, 0.0F, 22.406F, 13.26F, 0.0F, N), PartPose.offsetAndRotation(14.4639F, -31.8F, -10.51F, 1.5708F, 0.0F, -1.5939F));
        body.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(167, 42).addBox(-11.203F, -6.63F, 0.0F, 22.406F, 13.26F, 0.0F, N), PartPose.offsetAndRotation(-14.4639F, -31.8F, -10.51F, -1.5708F, 0.0F, -1.5477F));
        body.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(212, 42).addBox(-11.203F, -6.63F, 0.0F, 22.406F, 13.26F, 0.0F, N), PartPose.offsetAndRotation(14.4639F, -31.8F, 2.75F, 1.5708F, 0.0F, -1.5939F));
        body.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(257, 42).addBox(-11.203F, -6.63F, 0.0F, 22.406F, 13.26F, 0.0F, N), PartPose.offsetAndRotation(-14.4639F, -31.8F, 2.75F, -1.5708F, 0.0F, -1.5477F));
        body.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(0, 43).addBox(-11.203F, -6.63F, 0.0F, 22.406F, 13.26F, 0.0F, N), PartPose.offsetAndRotation(14.4639F, -31.8F, 16.01F, 1.5708F, 0.0F, -1.5939F));
        body.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(45, 43).addBox(-11.203F, -6.63F, 0.0F, 22.406F, 13.26F, 0.0F, N), PartPose.offsetAndRotation(-14.4639F, -31.8F, 16.01F, -1.5708F, 0.0F, -1.5477F));
        body.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(446, 44).addBox(-13.2435F, -5.404F, 0.0F, 22.406F, 13.26F, 0.0F, N), PartPose.offsetAndRotation(14.5111F, -29.76F, 30.496F, -1.5708F, 0.0F, 1.5477F));
        body.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(302, 52).addBox(-9.1625F, -5.404F, 0.0F, 22.406F, 13.26F, 0.0F, N), PartPose.offsetAndRotation(-14.5111F, -29.76F, 30.496F, -1.5708F, 0.0F, -1.5477F));
        body.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(149, 101).addBox(-5.8F, -1.5207F, 0.0F, 11.6F, 3.0414F, 0.0F, N), PartPose.offsetAndRotation(-13.1F, -44.25F, -19.0F, -0.8086F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(173, 101).addBox(-5.8F, -1.5207F, 0.0F, 11.6F, 3.0414F, 0.0F, N), PartPose.offsetAndRotation(13.1F, -44.25F, -19.0F, -0.8086F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(197, 101).addBox(-5.8F, -1.5403F, 0.0F, 11.6F, 3.0806F, 0.0F, N), PartPose.offsetAndRotation(-10.5F, -45.65F, -19.0F, -1.3416F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(221, 101).addBox(-5.8F, -1.5403F, 0.0F, 11.6F, 3.0806F, 0.0F, N), PartPose.offsetAndRotation(10.5F, -45.65F, -19.0F, -1.8F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(259, 56).addBox(-9.0F, -5.8F, 0.0F, 18.0F, 11.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -46.0F, -19.0F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(245, 101).addBox(-5.8F, -1.5207F, 0.0F, 11.6F, 3.0414F, 0.0F, N), PartPose.offsetAndRotation(-13.1F, -44.25F, -7.4F, -0.8086F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(269, 101).addBox(-5.8F, -1.5207F, 0.0F, 11.6F, 3.0414F, 0.0F, N), PartPose.offsetAndRotation(13.1F, -44.25F, -7.4F, -0.8086F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(293, 101).addBox(-5.8F, -1.5403F, 0.0F, 11.6F, 3.0806F, 0.0F, N), PartPose.offsetAndRotation(-10.5F, -45.65F, -7.4F, -1.3416F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(317, 101).addBox(-5.8F, -1.5403F, 0.0F, 11.6F, 3.0806F, 0.0F, N), PartPose.offsetAndRotation(10.5F, -45.65F, -7.4F, -1.8F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(0, 57).addBox(-9.0F, -5.8F, 0.0F, 18.0F, 11.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -46.0F, -7.4F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(341, 101).addBox(-5.8F, -1.5207F, 0.0F, 11.6F, 3.0414F, 0.0F, N), PartPose.offsetAndRotation(-13.1F, -44.25F, 4.2F, -0.8086F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(365, 101).addBox(-5.8F, -1.5207F, 0.0F, 11.6F, 3.0414F, 0.0F, N), PartPose.offsetAndRotation(13.1F, -44.25F, 4.2F, -0.8086F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(389, 101).addBox(-5.8F, -1.5403F, 0.0F, 11.6F, 3.0806F, 0.0F, N), PartPose.offsetAndRotation(-10.5F, -45.65F, 4.2F, -1.3416F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(413, 101).addBox(-5.8F, -1.5403F, 0.0F, 11.6F, 3.0806F, 0.0F, N), PartPose.offsetAndRotation(10.5F, -45.65F, 4.2F, -1.8F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(36, 57).addBox(-9.0F, -5.8F, 0.0F, 18.0F, 11.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -46.0F, 4.2F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(437, 101).addBox(-5.8F, -1.5207F, 0.0F, 11.6F, 3.0414F, 0.0F, N), PartPose.offsetAndRotation(-13.1F, -44.25F, 15.8F, -0.8086F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(461, 101).addBox(-5.8F, -1.5207F, 0.0F, 11.6F, 3.0414F, 0.0F, N), PartPose.offsetAndRotation(13.1F, -44.25F, 15.8F, -0.8086F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(485, 101).addBox(-5.8F, -1.5403F, 0.0F, 11.6F, 3.0806F, 0.0F, N), PartPose.offsetAndRotation(-10.5F, -45.65F, 15.8F, -1.3416F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(0, 102).addBox(-5.8F, -1.5403F, 0.0F, 11.6F, 3.0806F, 0.0F, N), PartPose.offsetAndRotation(10.5F, -45.65F, 15.8F, -1.8F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(72, 57).addBox(-9.0F, -5.8F, 0.0F, 18.0F, 11.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -46.0F, 15.8F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(24, 102).addBox(-5.8F, -1.5207F, 0.0F, 11.6F, 3.0414F, 0.0F, N), PartPose.offsetAndRotation(-13.1F, -44.25F, 27.4F, -0.8086F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(48, 102).addBox(-5.8F, -1.5207F, 0.0F, 11.6F, 3.0414F, 0.0F, N), PartPose.offsetAndRotation(13.1F, -44.25F, 27.4F, -0.8086F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(72, 102).addBox(-5.8F, -1.5403F, 0.0F, 11.6F, 3.0806F, 0.0F, N), PartPose.offsetAndRotation(-10.5F, -45.65F, 27.4F, -1.3416F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(96, 102).addBox(-5.8F, -1.5403F, 0.0F, 11.6F, 3.0806F, 0.0F, N), PartPose.offsetAndRotation(10.5F, -45.65F, 27.4F, -1.8F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(444, 58).addBox(-9.0F, -5.8F, 0.0F, 18.0F, 11.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -46.0F, 27.4F, -1.5708F, 0.0F, 0.0F));
        body.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(199, 97).addBox(-14.2F, -1.9209F, 0.0F, 28.4F, 3.8419F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -44.5F, -26.0F, -0.6747F, 0.0F, 0.0F));
        body.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(430, 117).addBox(-1.8489F, -0.6115F, 0.0F, 3.9862F, 1.8345F, 0.0F, N), PartPose.offsetAndRotation(13.4667F, -43.8333F, -25.6F, 1.4954F, -0.6461F, -2.334F));
        body.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(438, 117).addBox(-2.1373F, -0.6115F, 0.0F, 3.9862F, 1.8345F, 0.0F, N), PartPose.offsetAndRotation(-13.4667F, -43.8333F, -25.6F, 1.4954F, 0.6461F, 2.334F));
        body.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(256, 97).addBox(-14.2F, -1.9209F, 0.0F, 28.4F, 3.8419F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -44.5F, 34.4F, 2.4669F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(446, 117).addBox(-2.1374F, -0.6115F, 0.0F, 3.9862F, 1.8345F, 0.0F, N), PartPose.offsetAndRotation(13.4667F, -43.8333F, 34.0F, -1.6462F, -0.6461F, 0.8076F));
        body.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(454, 117).addBox(-1.8488F, -0.6115F, 0.0F, 3.9862F, 1.8345F, 0.0F, N), PartPose.offsetAndRotation(-13.4667F, -43.8333F, 34.0F, -1.6462F, 0.6461F, -0.8076F));
        body.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(391, 0).addBox(-14.9F, -11.1005F, 0.0F, 29.8F, 22.2009F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -32.1F, 35.7F, 3.1326F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(307, 23).addBox(-14.9F, -7.5F, 0.0F, 29.8F, 15.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -13.9F, 35.8F, 3.1416F, 0.0F, 3.1416F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(233, 109).addBox(-12.9F, -7.8F, -36.2F, 25.8F, 1.4F, 0.0F, N)
            .texOffs(180, 109).addBox(-13.1F, -17.8F, -36.2F, 26.2F, 1.2F, 0.0F, N)
            .texOffs(0, 121).addBox(-12.3F, -18.4F, -36.2F, 24.6F, 0.6F, 0.0F, N), PartPose.ZERO);
        body_detail.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(398, 119).addBox(-1.0521F, -0.6698F, 0.0F, 2.1042F, 1.3397F, 0.0F, N), PartPose.offsetAndRotation(-14.325F, -21.0F, -29.9F, 1.0642F, 1.3521F, 1.5708F));
        body_detail.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(403, 119).addBox(-1.0521F, -0.6698F, 0.0F, 2.1042F, 1.3397F, 0.0F, N), PartPose.offsetAndRotation(14.325F, -21.0F, -29.9F, 1.0642F, -1.3521F, -1.5708F));
        body_detail.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(500, 119).addBox(-2.603F, -0.05F, 0.0F, 5.206F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(-14.875F, -9.4F, -28.95F, 1.5708F, 0.0F, 1.5228F));
        body_detail.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(500, 120).addBox(-2.603F, -0.05F, 0.0F, 5.206F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(14.875F, -9.4F, -28.95F, -1.5708F, 0.0F, 1.6188F));
        body_detail.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(252, 121).addBox(-4.3535F, -0.05F, 0.0F, 8.807F, 0.1002F, 0.0F, N), PartPose.offsetAndRotation(-14.825F, -16.35F, -28.95F, -1.5306F, 0.0F, -1.5306F));
        body_detail.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(270, 121).addBox(-4.4534F, -0.05F, 0.0F, 8.807F, 0.1002F, 0.0F, N), PartPose.offsetAndRotation(14.825F, -16.35F, -28.95F, -1.5306F, 0.0F, 1.5306F));
        body_detail.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(410, 121).addBox(-0.7703F, -0.0691F, 0.0F, 1.5406F, 0.1381F, 0.0F, N), PartPose.offsetAndRotation(-14.325F, -21.3F, -28.95F, -0.8097F, 0.0F, -1.0744F));
        body_detail.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(414, 121).addBox(-0.7703F, -0.0691F, 0.0F, 1.5406F, 0.1381F, 0.0F, N), PartPose.offsetAndRotation(14.325F, -21.3F, -28.95F, -0.8097F, 0.0F, 1.0744F));
        body_detail.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(0, 114).addBox(-6.47F, -0.6824F, 0.0F, 12.94F, 1.3647F, 0.0F, N), PartPose.offsetAndRotation(-14.325F, -21.4F, -22.43F, -0.4964F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(26, 114).addBox(-6.47F, -0.6824F, 0.0F, 12.94F, 1.3647F, 0.0F, N), PartPose.offsetAndRotation(14.325F, -21.4F, -22.43F, -0.4964F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(104, 115).addBox(-6.47F, -0.6824F, 0.0F, 12.94F, 1.3647F, 0.0F, N), PartPose.offsetAndRotation(-14.325F, -21.4F, -9.49F, -0.4964F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(130, 115).addBox(-6.47F, -0.6824F, 0.0F, 12.94F, 1.3647F, 0.0F, N), PartPose.offsetAndRotation(14.325F, -21.4F, -9.49F, -0.4964F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(208, 115).addBox(-6.47F, -0.6824F, 0.0F, 12.94F, 1.3647F, 0.0F, N), PartPose.offsetAndRotation(-14.325F, -21.4F, 3.45F, -0.4964F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(234, 115).addBox(-6.47F, -0.6824F, 0.0F, 12.94F, 1.3647F, 0.0F, N), PartPose.offsetAndRotation(14.325F, -21.4F, 3.45F, -0.4964F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(312, 115).addBox(-6.47F, -0.6824F, 0.0F, 12.94F, 1.3647F, 0.0F, N), PartPose.offsetAndRotation(-14.325F, -21.4F, 16.39F, -0.4964F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(338, 115).addBox(-6.47F, -0.6824F, 0.0F, 12.94F, 1.3647F, 0.0F, N), PartPose.offsetAndRotation(14.325F, -21.4F, 16.39F, -0.4964F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(416, 115).addBox(-6.47F, -0.6824F, 0.0F, 12.94F, 1.3647F, 0.0F, N), PartPose.offsetAndRotation(-14.325F, -21.4F, 29.33F, -0.4964F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(442, 115).addBox(-6.47F, -0.6824F, 0.0F, 12.94F, 1.3647F, 0.0F, N), PartPose.offsetAndRotation(14.325F, -21.4F, 29.33F, -0.4964F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(45, 112).addBox(-10.819F, -0.7477F, 0.0F, 21.6379F, 1.4954F, 0.0F, N), PartPose.offsetAndRotation(13.9523F, -32.3F, -28.8F, 0.0F, 0.1484F, 1.5708F));
        body_detail.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(259, 111).addBox(-10.8218F, -0.3F, -0.3F, 21.6436F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.2723F, -32.3F, -28.8F, -1.5708F, 0.1484F, 1.5477F));
        body_detail.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(89, 113).addBox(-10.819F, -0.7477F, 0.0F, 21.6379F, 1.4954F, 0.0F, N), PartPose.offsetAndRotation(-13.9523F, -32.3F, -28.8F, 0.0F, 0.1484F, 1.5708F));
        body_detail.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(304, 111).addBox(-10.8218F, -0.3F, -0.3F, 21.6436F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.2723F, -32.3F, -28.8F, -1.5708F, 0.1484F, 1.5939F));
        body_detail.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(133, 113).addBox(-10.701F, -0.7477F, 0.0F, 21.4021F, 1.4954F, 0.0F, N), PartPose.offsetAndRotation(13.9523F, -32.3F, 35.75F, -3.1416F, -0.014F, 1.5708F));
        body_detail.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(394, 111).addBox(-10.7039F, -0.3F, -0.3F, 21.4078F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.2723F, -32.3F, 35.75F, -1.5708F, -0.014F, 1.5477F));
        body_detail.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(176, 113).addBox(-10.7011F, -0.7477F, 0.0F, 21.4021F, 1.4954F, 0.0F, N), PartPose.offsetAndRotation(-13.9523F, -32.3F, 35.75F, -3.1416F, -0.014F, 1.5708F));
        body_detail.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(0, 112).addBox(-10.7039F, -0.3F, -0.3F, 21.4078F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.2723F, -32.3F, 35.75F, -1.5708F, -0.014F, 1.5939F));
        body_detail.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(246, 117).addBox(-3.0676F, -0.9416F, 0.0F, 6.4653F, 1.4125F, 0.0F, N), PartPose.offsetAndRotation(11.7333F, -44.7667F, -25.6F, -0.8865F, 0.3803F, 0.5233F));
        body_detail.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(259, 117).addBox(-3.3977F, -0.9416F, 0.0F, 6.4653F, 1.4125F, 0.0F, N), PartPose.offsetAndRotation(-11.7333F, -44.7667F, -25.6F, -0.8865F, -0.3803F, -0.5233F));
        body_detail.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(272, 117).addBox(-3.3976F, -0.9416F, 0.0F, 6.4653F, 1.4125F, 0.0F, N), PartPose.offsetAndRotation(11.7333F, -44.7667F, 34.0F, 2.2551F, 0.3803F, -2.6183F));
        body_detail.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(285, 117).addBox(-3.0677F, -0.9416F, 0.0F, 6.4653F, 1.4125F, 0.0F, N), PartPose.offsetAndRotation(-11.7333F, -44.7667F, 34.0F, 2.2551F, -0.3803F, 2.6183F));
        body_detail.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(476, 117).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSWDU), PartPose.offsetAndRotation(14.7F, -6.0F, -23.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(483, 117).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, -23.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(490, 117).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, -23.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(497, 117).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, -23.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(504, 117).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NDU), PartPose.offsetAndRotation(14.7F, -6.0F, -23.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(0, 118).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NDU), PartPose.offsetAndRotation(14.7F, -6.0F, -23.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(7, 118).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NDU), PartPose.offsetAndRotation(14.7F, -6.0F, -23.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(14, 118).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, -23.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(21, 118).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, -23.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(28, 118).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, -23.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(35, 118).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSEDU), PartPose.offsetAndRotation(14.7F, -6.0F, -23.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(42, 118).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSWDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -23.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(49, 118).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -23.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(56, 118).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -23.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(63, 118).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -23.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(70, 118).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, SDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -23.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(77, 119).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, SDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -23.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(84, 119).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, SDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -23.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(91, 119).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -23.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(98, 119).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -23.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(105, 119).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -23.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(112, 119).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSEDU), PartPose.offsetAndRotation(-14.7F, -6.0F, -23.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(126, 119).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSWDU), PartPose.offsetAndRotation(14.7F, -6.0F, 23.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(133, 119).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, 23.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(140, 119).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, 23.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(147, 119).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, 23.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(154, 119).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, 23.0F, 1.5708F, -1.2598F, -1.5708F));
        body_detail.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(161, 119).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, 23.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(168, 119).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, 23.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(175, 119).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, 23.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(182, 119).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, 23.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(189, 119).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(14.7F, -6.0F, 23.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(196, 119).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSEDU), PartPose.offsetAndRotation(14.7F, -6.0F, 23.0F, -1.5708F, -0.0159F, 1.5708F));
        body_detail.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(203, 119).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSWDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 23.0F, 1.5708F, -0.0159F, -1.5708F));
        body_detail.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(210, 119).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 23.0F, 1.5708F, -0.3269F, -1.5708F));
        body_detail.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(217, 119).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 23.0F, 1.5708F, -0.6378F, -1.5708F));
        body_detail.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(224, 119).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 23.0F, 1.5708F, -0.9488F, -1.5708F));
        body_detail.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(231, 119).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 23.0F, 1.5708F, -1.2598F, -1.5708F));
    }

    private static void body2(PartDefinition root) {
        PartDefinition body = root.getChild("body");
        PartDefinition body_detail = root.getChild("body").getChild("detail");
        body_detail.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(238, 119).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 23.0F, 0.0F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(245, 119).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 23.0F, -1.5708F, -1.2598F, 1.5708F));
        body_detail.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(252, 119).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 23.0F, -1.5708F, -0.9488F, 1.5708F));
        body_detail.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(259, 119).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 23.0F, -1.5708F, -0.6378F, 1.5708F));
        body_detail.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(266, 119).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 23.0F, -1.5708F, -0.3269F, 1.5708F));
        body_detail.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(273, 119).addBox(-1.1914F, -7.6F, -0.45F, 2.3827F, 0.55F, 0.9F, NSEDU), PartPose.offsetAndRotation(-14.7F, -6.0F, 23.0F, -1.5708F, -0.0159F, 1.5708F));
        PartDefinition hood = body.addOrReplaceChild("hood", CubeListBuilder.create(), PartPose.offset(0.0F, -22.15F, -29.0F));
        hood.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(43, 106).addBox(-6.9367F, -1.3538F, 0.0F, 13.4134F, 2.7259F, 0.0F, N), PartPose.offsetAndRotation(-6.425F, 3.05F, -6.3F, -0.727F, 0.0009F, -0.0456F));
        hood.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(70, 106).addBox(-6.4767F, -1.3538F, 0.0F, 13.4134F, 2.7259F, 0.0F, N), PartPose.offsetAndRotation(6.425F, 3.05F, -6.3F, -0.727F, -0.0009F, 0.0456F));
        hood.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(153, 97).addBox(-7.1334F, -1.9466F, 0.0F, 14.0038F, 3.9436F, 0.0F, N), PartPose.offsetAndRotation(-6.85F, 1.3125F, -3.6F, -1.1797F, 0.0034F, -0.0333F));
        hood.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(120, 98).addBox(-6.8704F, -1.9466F, 0.0F, 14.0038F, 3.9436F, 0.0F, N), PartPose.offsetAndRotation(6.85F, 1.3125F, -3.6F, -1.1797F, -0.0034F, 0.0333F));
        hood.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(419, 113).addBox(-7.0072F, -0.9219F, 0.0F, 14.0144F, 1.8439F, 0.0F, N), PartPose.offsetAndRotation(-7.0F, 0.375F, -0.9F, -1.3522F, 0.0F, -0.025F));
        hood.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(448, 113).addBox(-7.0072F, -0.9219F, 0.0F, 14.0144F, 1.8439F, 0.0F, N), PartPose.offsetAndRotation(7.0F, 0.375F, -0.9F, -1.3522F, 0.0F, 0.025F));
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(156, 79).addBox(-7.4F, -15.4F, -36.6F, 14.8F, 5.4F, 1.0F, NS)
            .texOffs(9, 109).addBox(-1.6F, -13.6F, -36.95F, 3.2F, 2.0F, 0.55F, NWEDU)
            .texOffs(156, 86).addBox(0.0F, -9.0F, -38.6F, 13.4F, 3.8F, 2.0F, NSEDU)
            .texOffs(214, 86).addBox(-13.4F, -9.0F, -38.6F, 13.4F, 3.8F, 2.0F, NSWDU)
            .texOffs(154, 105).addBox(-3.4F, -8.7F, -38.75F, 6.8F, 3.4F, 0.3F, NWEDU)
            .texOffs(240, 105).addBox(-3.0F, -8.3F, -38.95F, 6.0F, 2.6F, 0.4F, NWEDU)
            .texOffs(421, 65).addBox(17.4F, -34.0F, -28.4F, 2.0F, 8.0F, 1.4F, CubeDeformation.NONE)
            .texOffs(505, 79).addBox(17.6F, -33.7F, -27.05F, 1.6F, 4.98F, 0.15F, SE)
            .texOffs(101, 109).addBox(17.6F, -28.4F, -27.05F, 1.6F, 2.1F, 0.15F, SE)
            .texOffs(428, 65).addBox(-19.4F, -34.0F, -28.4F, 2.0F, 8.0F, 1.4F, CubeDeformation.NONE)
            .texOffs(505, 85).addBox(-19.2F, -33.7F, -27.05F, 1.6F, 4.98F, 0.15F, SE)
            .texOffs(105, 109).addBox(-19.2F, -28.4F, -27.05F, 1.6F, 2.1F, 0.15F, SE)
            .texOffs(435, 65).addBox(-15.0F, -19.7F, 35.8F, 2.3F, 8.6F, 0.58F, CubeDeformation.NONE)
            .texOffs(353, 66).addBox(12.7F, -19.7F, 35.8F, 2.3F, 8.6F, 0.58F, CubeDeformation.NONE)
            .texOffs(441, 79).addBox(4.75F, -7.6F, 35.6F, 9.65F, 3.0F, 3.2F, NSEDU)
            .texOffs(467, 79).addBox(-4.75F, -7.6F, 35.6F, 9.5F, 3.0F, 3.2F, NSDU)
            .texOffs(188, 80).addBox(-14.4F, -7.6F, 35.6F, 9.65F, 3.0F, 3.2F, NSWDU)
            .texOffs(169, 105).addBox(-3.4F, -7.8F, 38.65F, 6.8F, 3.4F, 0.3F, CubeDeformation.NONE)
            .texOffs(253, 105).addBox(-3.0F, -7.4F, 38.75F, 6.0F, 2.6F, 0.4F, SWEDU)
            .texOffs(203, 56).addBox(-13.6F, -20.8F, -30.0F, 27.2F, 11.2F, 0.6F, NSWU)
            .texOffs(214, 80).addBox(-13.6F, -22.4F, -30.6F, 27.2F, 1.2F, 4.4F, CubeDeformation.NONE)
            .texOffs(0, 88).addBox(-13.6F, -21.2F, -29.4F, 27.2F, 2.2F, 2.8F, SW)
            .texOffs(267, 93).addBox(-13.6F, -19.0F, -29.4F, 27.2F, 1.6F, 2.0F, S)
            .texOffs(101, 93).addBox(-10.0F, -23.4F, -28.6F, 6.0F, 1.6F, 2.7F, NSWED)
            .texOffs(116, 69).addBox(3.8F, -13.4F, -19.5F, 6.4F, 3.8F, 5.2F, NWE)
            .texOffs(140, 69).addBox(-10.2F, -13.4F, -19.5F, 6.4F, 3.8F, 5.2F, NWE)
            .texOffs(480, 58).addBox(0.0F, -20.75F, -11.2F, 13.6F, 11.15F, 0.6F, NSU)
            .texOffs(363, 65).addBox(0.0F, -31.75F, -11.2F, 13.6F, 11.0F, 0.6F, NSE)
            .texOffs(392, 65).addBox(0.0F, -42.8F, -11.2F, 13.6F, 11.05F, 0.6F, NSED)
            .texOffs(295, 66).addBox(-13.6F, -20.75F, -11.2F, 13.6F, 11.15F, 0.6F, NSU)
            .texOffs(324, 66).addBox(-13.6F, -31.75F, -11.2F, 13.6F, 11.0F, 0.6F, NSW)
            .texOffs(203, 68).addBox(-13.6F, -42.8F, -11.2F, 13.6F, 11.05F, 0.6F, NSWD)
            .texOffs(487, 105).addBox(2.2F, -24.0F, -11.5F, 9.6F, 1.0F, 1.5F, CubeDeformation.NONE)
            .texOffs(143, 93).addBox(8.4F, -26.4F, -13.2F, 2.6F, 2.4F, 2.2F, NWED)
            .texOffs(311, 87).addBox(5.0F, -27.4F, -13.2F, 2.6F, 3.4F, 2.2F, NWED)
            .texOffs(182, 93).addBox(2.0F, -25.8F, -13.2F, 2.6F, 1.8F, 2.2F, NWED), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(125, 0).addBox(-33.6333F, -14.6039F, 0.0F, 66.3F, 22.406F, 0.0F, N), PartPose.offsetAndRotation(14.0927F, -28.3896F, 3.2333F, -0.0231F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(258, 0).addBox(-32.6667F, -14.6039F, 0.0F, 66.3F, 22.406F, 0.0F, N), PartPose.offsetAndRotation(-14.0927F, -28.3896F, 3.2333F, -0.0231F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(367, 23).addBox(-9.1585F, -6.6121F, 0.0F, 18.2213F, 14.1192F, 0.0F, N), PartPose.offsetAndRotation(14.2639F, -31.7954F, -19.25F, 1.5708F, -0.1067F, -1.5939F));
        trim.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(404, 23).addBox(-9.0628F, -6.6121F, 0.0F, 18.2213F, 14.1192F, 0.0F, N), PartPose.offsetAndRotation(-14.2639F, -31.7954F, -19.25F, 1.5708F, 0.1067F, 1.5939F));
        trim.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(451, 0).addBox(-13.9F, -10.8189F, 0.0F, 27.8F, 21.6379F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -32.2823F, -28.6813F, -0.1484F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(451, 22).addBox(-13.9F, -10.7011F, 0.0F, 27.8F, 21.4021F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -32.3F, 35.63F, 3.1276F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(2, 0).addBox(-30.7F, -13.7F, 0.0F, 61.4F, 27.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -42.85F, 4.2F, 1.5708F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(363, 52).addBox(-15.8F, -6.125F, 0.0F, 31.6F, 12.25F, 0.0F, N), PartPose.offsetAndRotation(6.275F, -24.8F, 36.0F, -3.1416F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(110, 79).addBox(-3.7F, -4.0F, 0.0F, 7.4F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(6.7F, -33.0F, 35.85F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(122, 56).addBox(-15.8F, -6.125F, 0.0F, 31.6F, 12.25F, 0.0F, N), PartPose.offsetAndRotation(-6.275F, -24.8F, 36.0F, -3.1416F, 0.0F, 1.5708F));
        trim.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(125, 79).addBox(-3.7F, -4.0F, 0.0F, 7.4F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-6.7F, -33.0F, 35.85F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(321, 87).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSWDU), PartPose.offsetAndRotation(12.15F, -6.0F, -23.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(321, 87).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSD), PartPose.offsetAndRotation(12.15F, -6.0F, -23.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(321, 87).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSD), PartPose.offsetAndRotation(12.15F, -6.0F, -23.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(321, 87).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSD), PartPose.offsetAndRotation(12.15F, -6.0F, -23.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(321, 87).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSD), PartPose.offsetAndRotation(12.15F, -6.0F, -23.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(321, 87).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NS), PartPose.offsetAndRotation(12.15F, -6.0F, -23.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(321, 87).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSD), PartPose.offsetAndRotation(12.15F, -6.0F, -23.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(321, 87).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSEDU), PartPose.offsetAndRotation(12.15F, -6.0F, -23.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(2, 28).addBox(-7.3F, -7.3F, 0.0F, 14.6F, 14.6F, 0.0F, N), PartPose.offsetAndRotation(9.6F, -6.0F, -23.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(321, 87).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSWDU), PartPose.offsetAndRotation(-12.15F, -6.0F, -23.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(321, 87).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSU), PartPose.offsetAndRotation(-12.15F, -6.0F, -23.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(321, 87).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSU), PartPose.offsetAndRotation(-12.15F, -6.0F, -23.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(321, 87).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSU), PartPose.offsetAndRotation(-12.15F, -6.0F, -23.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(321, 87).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSU), PartPose.offsetAndRotation(-12.15F, -6.0F, -23.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(321, 87).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NS), PartPose.offsetAndRotation(-12.15F, -6.0F, -23.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(321, 87).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSU), PartPose.offsetAndRotation(-12.15F, -6.0F, -23.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(321, 87).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSEDU), PartPose.offsetAndRotation(-12.15F, -6.0F, -23.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(32, 28).addBox(-7.3F, -7.3F, 0.0F, 14.6F, 14.6F, 0.0F, N), PartPose.offsetAndRotation(-9.6F, -6.0F, -23.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(321, 87).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSWDU), PartPose.offsetAndRotation(12.15F, -6.0F, 23.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(321, 87).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSD), PartPose.offsetAndRotation(12.15F, -6.0F, 23.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(321, 87).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSD), PartPose.offsetAndRotation(12.15F, -6.0F, 23.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(321, 87).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSD), PartPose.offsetAndRotation(12.15F, -6.0F, 23.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(321, 87).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSD), PartPose.offsetAndRotation(12.15F, -6.0F, 23.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(321, 87).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSD), PartPose.offsetAndRotation(12.15F, -6.0F, 23.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(321, 87).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSD), PartPose.offsetAndRotation(12.15F, -6.0F, 23.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(321, 87).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSEDU), PartPose.offsetAndRotation(12.15F, -6.0F, 23.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(62, 28).addBox(-7.3F, -7.3F, 0.0F, 14.6F, 14.6F, 0.0F, N), PartPose.offsetAndRotation(9.6F, -6.0F, 23.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(321, 87).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSWDU), PartPose.offsetAndRotation(-12.15F, -6.0F, 23.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(321, 87).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSU), PartPose.offsetAndRotation(-12.15F, -6.0F, 23.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(321, 87).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSU), PartPose.offsetAndRotation(-12.15F, -6.0F, 23.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(321, 87).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSU), PartPose.offsetAndRotation(-12.15F, -6.0F, 23.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(321, 87).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSU), PartPose.offsetAndRotation(-12.15F, -6.0F, 23.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(321, 87).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSU), PartPose.offsetAndRotation(-12.15F, -6.0F, 23.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(321, 87).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSU), PartPose.offsetAndRotation(-12.15F, -6.0F, 23.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(321, 87).addBox(-1.6627F, -2.55F, -7.5F, 3.3254F, 5.1F, 0.2F, NSEDU), PartPose.offsetAndRotation(-12.15F, -6.0F, 23.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(92, 28).addBox(-7.3F, -7.3F, 0.0F, 14.6F, 14.6F, 0.0F, N), PartPose.offsetAndRotation(-9.6F, -6.0F, 23.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(313, 97).addBox(-33.0F, -7.0F, -6.7F, 13.5F, 1.8F, 1.4F, NSWU)
            .texOffs(343, 97).addBox(-19.5F, -7.0F, -6.7F, 13.25F, 1.8F, 1.4F, NSDU)
            .texOffs(373, 97).addBox(-6.25F, -7.0F, -6.7F, 13.5F, 1.8F, 1.4F, NSDU)
            .texOffs(403, 97).addBox(7.25F, -7.0F, -6.7F, 13.25F, 1.8F, 1.4F, NSDU)
            .texOffs(433, 97).addBox(20.5F, -7.0F, -6.7F, 13.5F, 1.8F, 1.4F, NSEDU)
            .texOffs(463, 97).addBox(-33.0F, -7.0F, 5.3F, 13.5F, 1.8F, 1.4F, NSWU)
            .texOffs(0, 98).addBox(-19.5F, -7.0F, 5.3F, 13.25F, 1.8F, 1.4F, NSDU)
            .texOffs(30, 98).addBox(-6.25F, -7.0F, 5.3F, 13.5F, 1.8F, 1.4F, NSDU)
            .texOffs(60, 98).addBox(7.25F, -7.0F, 5.3F, 13.25F, 1.8F, 1.4F, NSDU)
            .texOffs(90, 98).addBox(20.5F, -7.0F, 5.3F, 13.5F, 1.8F, 1.4F, NSEDU)
            .texOffs(184, 105).addBox(-20.2F, -15.55F, -10.5F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(198, 105).addBox(-20.2F, -15.55F, -4.5F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(212, 105).addBox(-20.2F, -15.55F, 3.5F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(226, 105).addBox(-20.2F, -15.55F, 9.5F, 5.9F, 2.35F, 1.0F, NSWD)
            .texOffs(90, 43).addBox(-26.4F, -22.8F, 13.4F, 7.15F, 12.6F, 0.5F, NSWDU)
            .texOffs(106, 43).addBox(-19.25F, -22.8F, 13.4F, 7.05F, 12.6F, 0.5F, NSEDU)
            .texOffs(491, 44).addBox(-26.4F, -22.8F, -13.9F, 7.15F, 12.6F, 0.5F, NSWDU)
            .texOffs(347, 52).addBox(-19.25F, -22.8F, -13.9F, 7.05F, 12.6F, 0.5F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(271, 87).addBox(-1.3F, -1.9F, -1.0F, 2.6F, 3.8F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.2F, -7.1F, -36.8F, 0.0F, -0.3491F, 0.0F));
        trim.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(281, 87).addBox(-1.3F, -1.9F, -1.0F, 2.6F, 3.8F, 2.0F, NSWDU), PartPose.offsetAndRotation(-14.2F, -7.1F, -36.8F, 0.0F, 0.3491F, 0.0F));
        trim.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(140, 79).addBox(14.0F, 8.0F, -5.6F, 1.8F, 7.0F, 1.0F, CubeDeformation.NONE)
            .texOffs(146, 79).addBox(-15.2F, 8.0F, -5.6F, 1.8F, 7.0F, 1.0F, CubeDeformation.NONE)
            .texOffs(0, 69).addBox(0.0F, 20.25F, -9.6F, 13.6F, 9.15F, 0.6F, NSEU)
            .texOffs(29, 69).addBox(0.0F, 11.0F, -9.6F, 13.6F, 9.25F, 0.6F, NSED)
            .texOffs(58, 69).addBox(-13.6F, 20.25F, -9.6F, 13.6F, 9.15F, 0.6F, NSWU)
            .texOffs(87, 69).addBox(-13.6F, 11.0F, -9.6F, 13.6F, 9.25F, 0.6F, NSWD)
            .texOffs(325, 105).addBox(-1.2F, 20.6F, -46.6F, 2.4F, 2.4F, 0.8F, CubeDeformation.NONE)
            .texOffs(164, 69).addBox(-5.0F, -14.0F, -47.4F, 10.0F, 8.0F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(81, 109).addBox(-8.0F, -20.8F, -21.15F, 2.0F, 1.6F, 0.75F, NSWED), PartPose.offsetAndRotation(0.0F, -10.6643F, 6.5036F, 0.4363F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(493, 70).addBox(-3.4F, -3.35F, -0.7F, 6.8F, 6.7F, 1.4F, NWU), PartPose.offsetAndRotation(7.0F, -14.1F, -17.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(427, 52).addBox(3.7F, -25.5F, -14.7F, 6.6F, 11.1F, 1.4F, NWE)
            .texOffs(280, 68).addBox(9.5F, -23.5F, -15.5F, 1.0F, 7.9F, 2.0F, NWED)
            .texOffs(286, 68).addBox(3.5F, -23.5F, -15.5F, 1.0F, 7.9F, 2.0F, NWED)
            .texOffs(119, 93).addBox(4.9F, -29.8F, -14.9F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE)
            .texOffs(186, 56).addBox(-10.3F, -25.5F, -14.7F, 6.6F, 11.1F, 1.4F, NWED)
            .texOffs(188, 69).addBox(-4.5F, -23.5F, -15.5F, 1.0F, 7.9F, 2.0F, NWED)
            .texOffs(194, 69).addBox(-10.5F, -23.5F, -15.5F, 1.0F, 7.9F, 2.0F, NWED)
            .texOffs(131, 93).addBox(-9.1F, -29.8F, -14.9F, 4.2F, 2.7F, 1.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 2.6377F, -3.3042F, -0.2094F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(332, 78).addBox(-3.4F, -3.35F, -0.7F, 6.8F, 6.7F, 1.4F, NWEU), PartPose.offsetAndRotation(-7.0F, -14.1F, -17.15F, -1.6232F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(396, 117).addBox(-2.0023F, -0.8F, 0.0F, 4.0047F, 1.6F, 0.0F, N), PartPose.offsetAndRotation(15.0037F, -9.9952F, -29.8F, 1.5708F, 0.0F, -1.5228F));
        trim.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(405, 117).addBox(-2.0024F, -0.8F, 0.0F, 4.0047F, 1.6F, 0.0F, N), PartPose.offsetAndRotation(-15.0037F, -9.9952F, -29.8F, 1.5708F, 0.0F, 1.5228F));
        trim.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(487, 92).addBox(-5.65F, -2.0023F, 0.0F, 11.3F, 4.0047F, 0.0F, N), PartPose.offsetAndRotation(15.0037F, -9.9952F, -23.25F, 0.048F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(78, 93).addBox(-5.65F, -2.0023F, 0.0F, 11.3F, 4.0047F, 0.0F, N), PartPose.offsetAndRotation(-15.0037F, -9.9952F, -23.25F, 0.048F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(156, 92).addBox(-6.5F, -2.0023F, 0.0F, 13.0F, 4.0047F, 0.0F, N), PartPose.offsetAndRotation(15.0037F, -9.9952F, -11.1F, 0.048F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(383, 92).addBox(-6.5F, -2.0023F, 0.0F, 13.0F, 4.0047F, 0.0F, N), PartPose.offsetAndRotation(-15.0037F, -9.9952F, -11.1F, 0.048F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(409, 92).addBox(-6.5F, -2.0023F, 0.0F, 13.0F, 4.0047F, 0.0F, N), PartPose.offsetAndRotation(15.0037F, -9.9952F, 1.9F, 0.048F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(435, 92).addBox(-6.5F, -2.0023F, 0.0F, 13.0F, 4.0047F, 0.0F, N), PartPose.offsetAndRotation(-15.0037F, -9.9952F, 1.9F, 0.048F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(461, 92).addBox(-6.5F, -2.0023F, 0.0F, 13.0F, 4.0047F, 0.0F, N), PartPose.offsetAndRotation(15.0037F, -9.9952F, 14.9F, 0.048F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(0, 93).addBox(-6.5F, -2.0023F, 0.0F, 13.0F, 4.0047F, 0.0F, N), PartPose.offsetAndRotation(-15.0037F, -9.9952F, 14.9F, 0.048F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(26, 93).addBox(-6.5F, -2.0023F, 0.0F, 13.0F, 4.0047F, 0.0F, N), PartPose.offsetAndRotation(15.0037F, -9.9952F, 27.9F, 0.048F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(52, 93).addBox(-6.5F, -2.0023F, 0.0F, 13.0F, 4.0047F, 0.0F, N), PartPose.offsetAndRotation(-15.0037F, -9.9952F, 27.9F, 0.048F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(125, 23).addBox(-11.4F, -9.1025F, 0.0F, 22.8F, 18.2049F, 0.0F, N), PartPose.offsetAndRotation(14.6108F, -31.5032F, 0.8F, -0.0231F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(217, 23).addBox(-11.2F, -9.1025F, 0.0F, 22.4F, 18.2049F, 0.0F, N), PartPose.offsetAndRotation(14.6108F, -31.5032F, 23.4F, -0.0231F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(171, 23).addBox(-11.4F, -9.1025F, 0.0F, 22.8F, 18.2049F, 0.0F, N), PartPose.offsetAndRotation(-14.6108F, -31.5032F, 0.8F, -0.0231F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(262, 23).addBox(-11.2F, -9.1025F, 0.0F, 22.4F, 18.2049F, 0.0F, N), PartPose.offsetAndRotation(-14.6108F, -31.5032F, 23.4F, -0.0231F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(307, 38).addBox(-12.2F, -7.0F, 0.0F, 24.4F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -17.0F, 36.12F, 3.1416F, 0.0F, 3.1416F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(288, 121).addBox(2.7F, -29.15F, 35.9F, 8.0F, 0.45F, 0.25F, CubeDeformation.NONE)
            .texOffs(305, 121).addBox(2.7F, -37.3F, 35.9F, 8.0F, 0.45F, 0.25F, CubeDeformation.NONE)
            .texOffs(510, 20).addBox(10.25F, -37.0F, 35.9F, 0.45F, 8.0F, 0.25F, NSWE)
            .texOffs(510, 29).addBox(2.7F, -37.0F, 35.9F, 0.45F, 8.0F, 0.25F, NSWE)
            .texOffs(421, 119).addBox(11.9F, -11.8F, 35.9F, 1.4F, 0.8F, 0.45F, CubeDeformation.NONE)
            .texOffs(425, 119).addBox(11.9F, -25.2F, 35.9F, 1.4F, 0.8F, 0.45F, CubeDeformation.NONE)
            .texOffs(429, 119).addBox(11.9F, -38.6F, 35.9F, 1.4F, 0.8F, 0.45F, CubeDeformation.NONE)
            .texOffs(509, 97).addBox(0.95F, -25.2F, 36.0F, 0.7F, 3.4F, 0.5F, CubeDeformation.NONE)
            .texOffs(322, 121).addBox(-10.7F, -29.15F, 35.9F, 8.0F, 0.45F, 0.25F, CubeDeformation.NONE)
            .texOffs(339, 121).addBox(-10.7F, -37.3F, 35.9F, 8.0F, 0.45F, 0.25F, CubeDeformation.NONE)
            .texOffs(510, 38).addBox(-3.15F, -37.0F, 35.9F, 0.45F, 8.0F, 0.25F, NSWE)
            .texOffs(510, 47).addBox(-10.7F, -37.0F, 35.9F, 0.45F, 8.0F, 0.25F, NSWE)
            .texOffs(433, 119).addBox(-12.9F, -11.8F, 35.9F, 1.4F, 0.8F, 0.45F, CubeDeformation.NONE)
            .texOffs(437, 119).addBox(-12.9F, -25.2F, 35.9F, 1.4F, 0.8F, 0.45F, CubeDeformation.NONE)
            .texOffs(441, 119).addBox(-12.9F, -38.6F, 35.9F, 1.4F, 0.8F, 0.45F, CubeDeformation.NONE)
            .texOffs(509, 101).addBox(-1.65F, -25.2F, 36.0F, 0.7F, 3.4F, 0.5F, CubeDeformation.NONE)
            .texOffs(0, 0).addBox(-0.18F, -40.6F, 35.8F, 0.36F, 31.6F, 0.32F, CubeDeformation.NONE)
            .texOffs(97, 106).addBox(-6.0F, -6.7F, -32.5F, 12.0F, 1.3F, 1.0F, NSDU)
            .texOffs(347, 108).addBox(-6.0F, -6.7F, -16.25F, 12.0F, 1.3F, 1.0F, NSU)
            .texOffs(373, 108).addBox(-6.0F, -6.7F, 0.0F, 12.0F, 1.3F, 1.0F, NSDU)
            .texOffs(399, 108).addBox(-6.0F, -6.7F, 16.25F, 12.0F, 1.3F, 1.0F, NSDU)
            .texOffs(425, 108).addBox(-6.0F, -6.7F, 32.5F, 12.0F, 1.3F, 1.0F, NSDU)
            .texOffs(291, 113).addBox(-7.8F, -10.2F, -36.8F, 15.6F, 0.5F, 1.2F, CubeDeformation.NONE)
            .texOffs(325, 113).addBox(-7.8F, -15.8F, -36.8F, 15.6F, 0.5F, 1.2F, CubeDeformation.NONE)
            .texOffs(349, 78).addBox(-7.8F, -15.8F, -36.8F, 0.5F, 6.1F, 1.2F, CubeDeformation.NONE)
            .texOffs(152, 79).addBox(7.3F, -15.8F, -36.8F, 0.5F, 6.1F, 1.2F, CubeDeformation.NONE)
            .texOffs(17, 109).addBox(8.9F, -10.8F, -36.7F, 3.0F, 1.4F, 0.9F, CubeDeformation.NONE)
            .texOffs(25, 109).addBox(-11.9F, -10.8F, -36.7F, 3.0F, 1.4F, 0.9F, CubeDeformation.NONE)
            .texOffs(123, 109).addBox(-13.4F, -21.8F, -30.7F, 26.8F, 0.45F, 1.4F, NWDU)
            .texOffs(505, 108).addBox(11.3F, -44.05F, -27.7F, 2.2F, 1.05F, 0.9F, CubeDeformation.NONE)
            .texOffs(33, 109).addBox(-13.5F, -44.05F, -27.7F, 2.2F, 1.05F, 0.9F, CubeDeformation.NONE)
            .texOffs(509, 79).addBox(14.2F, -29.6F, -13.4F, 0.7F, 5.0F, 0.6F, CubeDeformation.NONE)
            .texOffs(509, 85).addBox(-15.2F, -29.6F, -13.4F, 0.7F, 5.0F, 0.6F, CubeDeformation.NONE)
            .texOffs(40, 109).addBox(1.9F, -42.45F, 35.6F, 2.2F, 1.05F, 0.9F, CubeDeformation.NONE)
            .texOffs(47, 109).addBox(-1.1F, -42.45F, 35.6F, 2.2F, 1.05F, 0.9F, CubeDeformation.NONE)
            .texOffs(54, 109).addBox(-4.1F, -42.45F, 35.6F, 2.2F, 1.05F, 0.9F, CubeDeformation.NONE)
            .texOffs(61, 109).addBox(11.5F, -42.45F, 35.6F, 2.2F, 1.05F, 0.9F, CubeDeformation.NONE)
            .texOffs(68, 109).addBox(-13.7F, -42.45F, 35.6F, 2.2F, 1.05F, 0.9F, CubeDeformation.NONE)
            .texOffs(362, 119).addBox(-13.8F, -6.55F, 38.7F, 2.6F, 0.9F, 0.3F, SWEDU)
            .texOffs(368, 119).addBox(11.2F, -6.55F, 38.7F, 2.6F, 0.9F, 0.3F, SWEDU)
            .texOffs(0, 120).addBox(-13.6F, -20.8F, -26.7F, 27.2F, 0.4F, 0.22F, SD)
            .texOffs(374, 119).addBox(11.1F, -20.55F, -26.7F, 2.2F, 1.1F, 0.35F, SWD)
            .texOffs(380, 119).addBox(-13.3F, -20.55F, -26.7F, 2.2F, 1.1F, 0.35F, SED)
            .texOffs(386, 119).addBox(2.5F, -20.55F, -26.7F, 2.2F, 1.1F, 0.35F, SWED)
            .texOffs(346, 117).addBox(4.4F, -18.9F, -27.5F, 5.2F, 1.2F, 0.3F, SWE), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(219, 113).addBox(-8.4503F, -0.56F, -0.36F, 16.9006F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(14.2449F, -31.7544F, -25.5222F, -1.5708F, 0.1067F, 1.5477F));
        trim_detail.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(255, 113).addBox(-8.4503F, -0.56F, -0.36F, 16.9006F, 1.12F, 0.72F, CubeDeformation.NONE), PartPose.offsetAndRotation(-14.2449F, -31.7544F, -25.5222F, -1.5708F, 0.1067F, 1.5939F));
        trim_detail.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(169, 111).addBox(-10.8218F, -0.42F, -0.3F, 21.6436F, 0.84F, 0.6F, SWEDU), PartPose.offsetAndRotation(13.8525F, -32.2861F, -28.45F, -1.5708F, 0.1484F, 1.5477F));
        trim_detail.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(214, 111).addBox(-10.8218F, -0.42F, -0.3F, 21.6436F, 0.84F, 0.6F, NWEDU), PartPose.offsetAndRotation(-13.8525F, -32.2861F, -28.45F, -1.5708F, 0.1484F, 1.5939F));
        trim_detail.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(285, 109).addBox(-10.8218F, -0.24F, -0.5F, 21.6436F, 0.48F, 1.0F, NSEDU), PartPose.offsetAndRotation(13.2523F, -32.3F, -28.8F, -1.5708F, 0.1484F, 1.5477F));
        trim_detail.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(123, 111).addBox(-10.8218F, -0.24F, -0.5F, 21.6436F, 0.48F, 1.0F, NSEDU), PartPose.offsetAndRotation(-13.2523F, -32.3F, -28.8F, -1.5708F, 0.1484F, 1.5939F));
        trim_detail.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(349, 111).addBox(-10.7039F, -0.24F, -0.5F, 21.4078F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(13.2523F, -32.3F, 35.75F, -1.5708F, -0.014F, 1.5477F));
        trim_detail.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(439, 111).addBox(-10.7039F, -0.24F, -0.5F, 21.4078F, 0.48F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-13.2523F, -32.3F, 35.75F, -1.5708F, -0.014F, 1.5939F));
        trim_detail.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(347, 105).addBox(-23.5F, -0.55F, -0.55F, 47.0F, 1.1F, 1.1F, NSDU), PartPose.offsetAndRotation(0.0F, -5.8F, 0.5F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(408, 119).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(10.4F, -13.4F, -36.4F, 0.0F, 0.0F, 0.2618F));
        trim_detail.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(408, 119).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(10.4F, -13.4F, -36.4F, 0.0F, 0.0F, 0.7854F));
        trim_detail.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(408, 119).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(10.4F, -13.4F, -36.4F, 0.0F, 0.0F, 1.309F));
        trim_detail.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(408, 119).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(10.4F, -13.4F, -36.4F, 0.0F, 0.0F, 1.8326F));
        trim_detail.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(408, 119).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(10.4F, -13.4F, -36.4F, 0.0F, 0.0F, 2.3562F));
        trim_detail.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(408, 119).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(10.4F, -13.4F, -36.4F, 0.0F, 0.0F, 2.8798F));
        trim_detail.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(408, 119).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(10.4F, -13.4F, -36.4F, 0.0F, 0.0F, -2.8798F));
        trim_detail.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(408, 119).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(10.4F, -13.4F, -36.4F, 0.0F, 0.0F, -2.3562F));
        trim_detail.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(408, 119).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(10.4F, -13.4F, -36.4F, 0.0F, 0.0F, -1.8326F));
        trim_detail.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(408, 119).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(10.4F, -13.4F, -36.4F, 0.0F, 0.0F, -1.309F));
        trim_detail.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(408, 119).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(10.4F, -13.4F, -36.4F, 0.0F, 0.0F, -0.7854F));
        trim_detail.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(408, 119).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(10.4F, -13.4F, -36.4F, 0.0F, 0.0F, -0.2618F));
        trim_detail.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(408, 119).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(-10.4F, -13.4F, -36.4F, 0.0F, 0.0F, 0.2618F));
        trim_detail.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(408, 119).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(-10.4F, -13.4F, -36.4F, 0.0F, 0.0F, 0.7854F));
        trim_detail.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(408, 119).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(-10.4F, -13.4F, -36.4F, 0.0F, 0.0F, 1.309F));
        trim_detail.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(408, 119).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(-10.4F, -13.4F, -36.4F, 0.0F, 0.0F, 1.8326F));
        trim_detail.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(408, 119).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(-10.4F, -13.4F, -36.4F, 0.0F, 0.0F, 2.3562F));
        trim_detail.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(408, 119).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(-10.4F, -13.4F, -36.4F, 0.0F, 0.0F, 2.8798F));
        trim_detail.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(408, 119).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(-10.4F, -13.4F, -36.4F, 0.0F, 0.0F, -2.8798F));
        trim_detail.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(408, 119).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(-10.4F, -13.4F, -36.4F, 0.0F, 0.0F, -2.3562F));
        trim_detail.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(408, 119).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(-10.4F, -13.4F, -36.4F, 0.0F, 0.0F, -1.8326F));
        trim_detail.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(408, 119).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(-10.4F, -13.4F, -36.4F, 0.0F, 0.0F, -1.309F));
        trim_detail.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(408, 119).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(-10.4F, -13.4F, -36.4F, 0.0F, 0.0F, -0.7854F));
        trim_detail.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(408, 119).addBox(-0.5761F, -2.15F, -0.45F, 1.1522F, 0.45F, 0.9F, NSDU), PartPose.offsetAndRotation(-10.4F, -13.4F, -36.4F, 0.0F, 0.0F, -0.2618F));
        trim_detail.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(359, 113).addBox(-7.2F, -0.3F, -0.3F, 14.4F, 0.6F, 0.6F, SWEDU), PartPose.offsetAndRotation(14.3416F, -41.4023F, -5.2F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(389, 113).addBox(-7.2F, -0.3F, -0.3F, 14.4F, 0.6F, 0.6F, NWEDU), PartPose.offsetAndRotation(-14.3416F, -41.4023F, -5.2F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(280, 119).addBox(-1.3342F, -0.3F, -0.3F, 2.6683F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(16.1F, -27.12F, -27.3F, -3.1416F, -0.2268F, 3.1416F));
    }

    private static void trim2(PartDefinition root) {
        PartDefinition trim_detail = root.getChild("trim").getChild("detail");
        PartDefinition trim = root.getChild("trim");
        trim_detail.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(287, 119).addBox(-1.3342F, -0.3F, -0.3F, 2.6683F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(16.1F, -32.4F, -27.3F, -3.1416F, -0.2268F, 3.1416F));
        trim_detail.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(294, 119).addBox(-1.3342F, -0.3F, -0.3F, 2.6683F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-16.1F, -27.12F, -27.3F, 0.0F, -0.2268F, 0.0F));
        trim_detail.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(301, 119).addBox(-1.3342F, -0.3F, -0.3F, 2.6683F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-16.1F, -32.4F, -27.3F, 0.0F, -0.2268F, 0.0F));
        trim_detail.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(392, 119).addBox(-1.1047F, -3.4F, -0.28F, 2.2095F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(-7.0F, -20.0F, -20.8F, 0.4174F, -0.131F, 0.2864F));
        trim_detail.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(392, 119).addBox(-1.1047F, -3.4F, -0.28F, 2.2095F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(-7.0F, -20.0F, -20.8F, 0.2675F, -0.3489F, 0.8951F));
        trim_detail.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(392, 119).addBox(-1.1047F, -3.4F, -0.28F, 2.2095F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(-7.0F, -20.0F, -20.8F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(392, 119).addBox(-1.1047F, -3.4F, -0.28F, 2.2095F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(-7.0F, -20.0F, -20.8F, -0.2675F, -0.3489F, 2.2465F));
        trim_detail.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(392, 119).addBox(-1.1047F, -3.4F, -0.28F, 2.2095F, 0.45F, 0.56F, NSU), PartPose.offsetAndRotation(-7.0F, -20.0F, -20.8F, -0.4174F, -0.131F, 2.8552F));
        trim_detail.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(392, 119).addBox(-1.1047F, -3.4F, -0.28F, 2.2095F, 0.45F, 0.56F, NSU), PartPose.offsetAndRotation(-7.0F, -20.0F, -20.8F, -0.4174F, 0.131F, -2.8552F));
        trim_detail.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(392, 119).addBox(-1.1047F, -3.4F, -0.28F, 2.2095F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(-7.0F, -20.0F, -20.8F, -0.2675F, 0.3489F, -2.2465F));
        trim_detail.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(392, 119).addBox(-1.1047F, -3.4F, -0.28F, 2.2095F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(-7.0F, -20.0F, -20.8F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(392, 119).addBox(-1.1047F, -3.4F, -0.28F, 2.2095F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(-7.0F, -20.0F, -20.8F, 0.2675F, 0.3489F, -0.8951F));
        trim_detail.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(392, 119).addBox(-1.1047F, -3.4F, -0.28F, 2.2095F, 0.45F, 0.56F, NSDU), PartPose.offsetAndRotation(-7.0F, -20.0F, -20.8F, 0.4174F, 0.131F, -0.2864F));
        trim_detail.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(121, 109).addBox(-7.35F, -23.1F, -20.92F, 0.7F, 2.7F, 0.24F, NSW), PartPose.offsetAndRotation(-27.0F, -22.4463F, 1.0095F, 0.0F, -0.4363F, 1.5708F));
        trim_detail.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(121, 109).addBox(-7.35F, -23.1F, -20.92F, 0.7F, 2.7F, 0.24F, NSE), PartPose.offsetAndRotation(13.0F, -35.1346F, -4.9071F, 0.0F, 0.4363F, -1.5708F));
        trim_detail.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(121, 109).addBox(-7.35F, -23.1F, -20.92F, 0.7F, 2.7F, 0.24F, NSWE), PartPose.offsetAndRotation(-14.0F, -46.9166F, -10.4012F, -0.4363F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(377, 117).addBox(-24.8F, -20.5F, 6.5F, 3.7F, 1.0F, 1.0F, NSD), PartPose.offsetAndRotation(0.0F, -10.6643F, 6.5036F, 1.5708F, -1.1345F, -1.5708F));
        trim_detail.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(392, 121).addBox(-6.6F, -20.15F, -22.4F, 2.0F, 0.25F, 0.3F, NSED)
            .texOffs(397, 121).addBox(-9.4F, -20.15F, -22.4F, 2.0F, 0.25F, 0.3F, NSWD), PartPose.offsetAndRotation(0.0F, -10.6643F, 6.5036F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(453, 119).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(-5.4F, -11.0F, -28.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(456, 119).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SWED), PartPose.offsetAndRotation(-7.0F, -11.0F, -28.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(459, 119).addBox(-0.5F, -0.8F, -0.15F, 1.0F, 1.6F, 0.3F, SED), PartPose.offsetAndRotation(-8.6F, -11.0F, -28.65F, 0.4363F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(298, 117).addBox(4.5F, -26.2F, -14.5F, 5.0F, 0.7F, 1.1F, NWD)
            .texOffs(462, 119).addBox(7.9F, -27.5F, -14.1F, 0.4F, 1.4F, 0.4F, NE)
            .texOffs(509, 0).addBox(10.2F, -26.0F, -13.3F, 0.8F, 9.0F, 0.15F, NE)
            .texOffs(311, 117).addBox(-9.5F, -26.2F, -14.5F, 5.0F, 0.7F, 1.1F, NWED)
            .texOffs(466, 119).addBox(-6.1F, -27.5F, -14.1F, 0.4F, 1.4F, 0.4F, NWE)
            .texOffs(468, 119).addBox(-8.3F, -27.5F, -14.1F, 0.4F, 1.4F, 0.4F, NWE)
            .texOffs(509, 10).addBox(-11.0F, -26.0F, -13.3F, 0.8F, 9.0F, 0.15F, NW), PartPose.offsetAndRotation(0.0F, 2.6377F, -3.3042F, -0.2094F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(387, 117).addBox(-2.0F, -0.65F, -0.2F, 4.0F, 1.3F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -40.6F, -26.2F, 0.1396F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(418, 121).addBox(-0.8F, -0.2001F, 0.0F, 1.6F, 0.4003F, 0.0F, N), PartPose.offsetAndRotation(15.0916F, -12.2042F, -29.8F, -0.0416F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(422, 121).addBox(-0.8F, -0.2001F, 0.0F, 1.6F, 0.4003F, 0.0F, N), PartPose.offsetAndRotation(-15.0916F, -12.2042F, -29.8F, -0.0416F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(356, 121).addBox(-2.0023F, -0.05F, 0.0F, 4.0047F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(15.0037F, -9.9952F, -28.95F, 1.5708F, 0.0F, -1.5228F));
        trim_detail.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(365, 121).addBox(-2.0024F, -0.05F, 0.0F, 4.0047F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(-15.0037F, -9.9952F, -28.95F, 1.5708F, 0.0F, 1.5228F));
        trim_detail.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(511, 117).addBox(-0.2002F, -0.05F, 0.0F, 0.4003F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(15.0919F, -12.204F, -28.9502F, -1.5689F, 0.0F, 1.5306F));
        trim_detail.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(511, 118).addBox(-0.2001F, -0.05F, 0.0F, 0.4003F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(-15.0919F, -12.204F, -28.9502F, -1.5689F, 0.0F, -1.5306F));
        trim_detail.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(206, 121).addBox(-5.65F, -0.2001F, 0.0F, 11.3F, 0.4003F, 0.0F, N), PartPose.offsetAndRotation(15.092F, -12.204F, -23.25F, -0.0398F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(229, 121).addBox(-5.65F, -0.2001F, 0.0F, 11.3F, 0.4003F, 0.0F, N), PartPose.offsetAndRotation(-15.092F, -12.204F, -23.25F, -0.0398F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(474, 119).addBox(-6.5F, -0.2001F, 0.0F, 13.0F, 0.4003F, 0.0F, N), PartPose.offsetAndRotation(15.092F, -12.204F, -11.1F, -0.0398F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(474, 120).addBox(-6.5F, -0.2001F, 0.0F, 13.0F, 0.4003F, 0.0F, N), PartPose.offsetAndRotation(-15.092F, -12.204F, -11.1F, -0.0398F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(50, 121).addBox(-6.5F, -0.2001F, 0.0F, 13.0F, 0.4003F, 0.0F, N), PartPose.offsetAndRotation(15.092F, -12.204F, 1.9F, -0.0398F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(76, 121).addBox(-6.5F, -0.2001F, 0.0F, 13.0F, 0.4003F, 0.0F, N), PartPose.offsetAndRotation(-15.092F, -12.204F, 1.9F, -0.0398F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(102, 121).addBox(-6.5F, -0.2001F, 0.0F, 13.0F, 0.4003F, 0.0F, N), PartPose.offsetAndRotation(15.092F, -12.204F, 14.9F, -0.0398F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(128, 121).addBox(-6.5F, -0.2001F, 0.0F, 13.0F, 0.4003F, 0.0F, N), PartPose.offsetAndRotation(-15.092F, -12.204F, 14.9F, -0.0398F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(154, 121).addBox(-6.5F, -0.2001F, 0.0F, 13.0F, 0.4003F, 0.0F, N), PartPose.offsetAndRotation(15.092F, -12.204F, 27.9F, -0.0398F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(180, 121).addBox(-6.5F, -0.2001F, 0.0F, 13.0F, 0.4003F, 0.0F, N), PartPose.offsetAndRotation(-15.092F, -12.204F, 27.9F, -0.0398F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(374, 121).addBox(-2.0023F, -0.5F, 0.0F, 4.0047F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(15.0037F, -9.9952F, 34.9F, -1.5708F, 0.0F, 1.6188F));
        trim_detail.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(383, 121).addBox(-2.0024F, -0.5F, 0.0F, 4.0047F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(-15.0037F, -9.9952F, 34.9F, 1.5708F, 0.0F, 1.5228F));
        trim_detail.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(434, 121).addBox(-0.5F, -0.2001F, 0.0F, 1.0F, 0.4003F, 0.0F, N), PartPose.offsetAndRotation(15.092F, -12.204F, 34.9F, -0.0398F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(436, 121).addBox(-0.5F, -0.2001F, 0.0F, 1.0F, 0.4003F, 0.0F, N), PartPose.offsetAndRotation(-15.092F, -12.204F, 34.9F, -0.0398F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(445, 119).addBox(-0.8F, -0.5004F, 0.0F, 1.6001F, 1.0009F, 0.0F, N), PartPose.offsetAndRotation(15.05F, -13.2042F, -29.8001F, -0.0416F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(449, 119).addBox(-0.8001F, -0.5004F, 0.0F, 1.6001F, 1.0009F, 0.0F, N), PartPose.offsetAndRotation(-15.05F, -13.2042F, -29.8001F, -0.0416F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(426, 121).addBox(-0.5004F, -0.05F, 0.0F, 1.0009F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(15.0516F, -13.204F, -28.9511F, -1.5597F, 0.0F, 1.5306F));
        trim_detail.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(429, 121).addBox(-0.5004F, -0.05F, 0.0F, 1.0009F, 0.1F, 0.0F, N), PartPose.offsetAndRotation(-15.0516F, -13.204F, -28.9511F, -1.5597F, 0.0F, -1.5306F));
        trim_detail.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(182, 117).addBox(-5.65F, -0.5004F, 0.0F, 11.3F, 1.0008F, 0.0F, N), PartPose.offsetAndRotation(15.0522F, -13.204F, -23.25F, -0.0398F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(205, 117).addBox(-5.65F, -0.5004F, 0.0F, 11.3F, 1.0008F, 0.0F, N), PartPose.offsetAndRotation(-15.0522F, -13.204F, -23.25F, -0.0398F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(468, 115).addBox(-6.5F, -0.5004F, 0.0F, 13.0F, 1.0008F, 0.0F, N), PartPose.offsetAndRotation(15.0522F, -13.204F, -11.1F, -0.0398F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(0, 116).addBox(-6.5F, -0.5004F, 0.0F, 13.0F, 1.0008F, 0.0F, N), PartPose.offsetAndRotation(-15.0522F, -13.204F, -11.1F, -0.0398F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(26, 116).addBox(-6.5F, -0.5004F, 0.0F, 13.0F, 1.0008F, 0.0F, N), PartPose.offsetAndRotation(15.0522F, -13.204F, 1.9F, -0.0398F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(52, 116).addBox(-6.5F, -0.5004F, 0.0F, 13.0F, 1.0008F, 0.0F, N), PartPose.offsetAndRotation(-15.0522F, -13.204F, 1.9F, -0.0398F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(78, 117).addBox(-6.5F, -0.5004F, 0.0F, 13.0F, 1.0008F, 0.0F, N), PartPose.offsetAndRotation(15.0522F, -13.204F, 14.9F, -0.0398F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(104, 117).addBox(-6.5F, -0.5004F, 0.0F, 13.0F, 1.0008F, 0.0F, N), PartPose.offsetAndRotation(-15.0522F, -13.204F, 14.9F, -0.0398F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(130, 117).addBox(-6.5F, -0.5004F, 0.0F, 13.0F, 1.0008F, 0.0F, N), PartPose.offsetAndRotation(15.0522F, -13.204F, 27.9F, -0.0398F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(156, 117).addBox(-6.5F, -0.5004F, 0.0F, 13.0F, 1.0008F, 0.0F, N), PartPose.offsetAndRotation(-15.0522F, -13.204F, 27.9F, -0.0398F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(470, 119).addBox(-0.5F, -0.5004F, 0.0F, 1.0F, 1.0008F, 0.0F, N), PartPose.offsetAndRotation(15.0522F, -13.204F, 34.9F, -0.0398F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(472, 119).addBox(-0.5F, -0.5004F, 0.0F, 1.0F, 1.0008F, 0.0F, N), PartPose.offsetAndRotation(-15.0522F, -13.204F, 34.9F, -0.0398F, 1.5708F, 0.0F));
        PartDefinition axle_front = trim.addOrReplaceChild("axle_front", CubeListBuilder.create()
            .texOffs(187, 87).addBox(-1.6F, -7.5F, -24.5F, 3.2F, 3.0F, 3.0F, NSWEU)
            .texOffs(119, 119).addBox(7.7F, -7.0F, -23.8F, 1.6F, 0.4F, 1.6F, NSWU)
            .texOffs(119, 119).addBox(-9.3F, -7.0F, -23.8F, 1.6F, 0.4F, 1.6F, NSEU), PartPose.offset(0.0F, 0.0F, 0.0F));
        axle_front.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(119, 119).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(8.5F, -7.7F, -23.0F, 0.0F, -0.3491F, 0.0F));
        axle_front.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(119, 119).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(8.5F, -8.6F, -23.0F, 0.0F, -0.6981F, 0.0F));
        axle_front.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(119, 119).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, D), PartPose.offsetAndRotation(8.5F, -9.5F, -23.0F, 0.0F, -1.0472F, 0.0F));
        axle_front.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(119, 119).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-8.5F, -7.7F, -23.0F, 0.0F, -0.3491F, 0.0F));
        axle_front.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(119, 119).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, NSWEU), PartPose.offsetAndRotation(-8.5F, -8.6F, -23.0F, 0.0F, -0.6981F, 0.0F));
        axle_front.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(119, 119).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, D), PartPose.offsetAndRotation(-8.5F, -9.5F, -23.0F, 0.0F, -1.0472F, 0.0F));
        axle_front.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(444, 105).addBox(-10.0F, -6.6F, -23.6F, 20.0F, 1.2F, 1.2F, CubeDeformation.NONE), PartPose.ZERO);
        PartDefinition axle_rear = trim.addOrReplaceChild("axle_rear", CubeListBuilder.create()
            .texOffs(200, 87).addBox(-1.6F, -7.5F, 21.5F, 3.2F, 3.0F, 3.0F, CubeDeformation.NONE)
            .texOffs(119, 119).addBox(7.7F, -7.0F, 22.2F, 1.6F, 0.4F, 1.6F, NSWDU)
            .texOffs(119, 119).addBox(-9.3F, -7.0F, 22.2F, 1.6F, 0.4F, 1.6F, NSEDU), PartPose.offset(0.0F, 0.0F, 0.0F));
        axle_rear.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(119, 119).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(8.5F, -7.7F, 23.0F, 0.0F, -0.3491F, 0.0F));
        axle_rear.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(119, 119).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(8.5F, -8.6F, 23.0F, 0.0F, -0.6981F, 0.0F));
        axle_rear.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(119, 119).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(8.5F, -9.5F, 23.0F, 0.0F, -1.0472F, 0.0F));
        axle_rear.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(119, 119).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-8.5F, -7.7F, 23.0F, 0.0F, -0.3491F, 0.0F));
        axle_rear.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(119, 119).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-8.5F, -8.6F, 23.0F, 0.0F, -0.6981F, 0.0F));
        axle_rear.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(119, 119).addBox(-0.8F, -0.2F, -0.8F, 1.6F, 0.4F, 1.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-8.5F, -9.5F, 23.0F, 0.0F, -1.0472F, 0.0F));
        axle_rear.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(0, 106).addBox(-10.0F, -6.6F, 22.4F, 20.0F, 1.2F, 1.2F, CubeDeformation.NONE), PartPose.ZERO);
    }

    private static void wheelFl(PartDefinition root) {
        PartDefinition wheel_fl = root.addOrReplaceChild("wheel_fl", CubeListBuilder.create()
            .texOffs(332, 105).addBox(1.4319F, -0.792F, -0.792F, 0.48F, 1.584F, 1.584F, NSEDU)
            .texOffs(432, 121).addBox(1.5819F, -1.3693F, 0.6219F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(432, 121).addBox(1.5819F, 0.2245F, 1.1398F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(432, 121).addBox(1.5819F, 1.2096F, -0.216F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(432, 121).addBox(1.5819F, 0.2245F, -1.5718F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(432, 121).addBox(1.5819F, -1.3693F, -1.0539F, 0.292F, 0.432F, 0.432F, NSEDU), PartPose.offset(12.5F, 18.0F, -23.0F));
        wheel_fl.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_fl.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_fl.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_fl.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_fl.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_fl.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_fl.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(232, 68).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(2.2F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(256, 68).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-2.2F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, -1.309F, 1.5708F));
        wheel_fl.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, -0.2618F, 1.5708F));
        wheel_fl.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, 0.2618F, 1.5708F));
        wheel_fl.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_fl.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, 1.309F, 1.5708F));
        wheel_fl.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, 1.309F, -1.5708F));
        wheel_fl.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, 0.2618F, -1.5708F));
        wheel_fl.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, -0.2618F, -1.5708F));
        wheel_fl.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_fl.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, -1.309F, -1.5708F));
        wheel_fl.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(78, 79).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(1.6319F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(94, 79).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(0.5319F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(97, 109).addBox(-0.38F, -0.5544F, -0.5544F, 0.4F, 1.1088F, 1.1088F, NSEDU), PartPose.offsetAndRotation(1.9119F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelFr(PartDefinition root) {
        PartDefinition wheel_fr = root.addOrReplaceChild("wheel_fr", CubeListBuilder.create(), PartPose.offset(-12.5F, 18.0F, -23.0F));
        wheel_fr.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_fr.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_fr.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_fr.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_fr.addOrReplaceChild("r394", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r395", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r396", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r397", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r398", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_fr.addOrReplaceChild("r399", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_fr.addOrReplaceChild("r400", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_fr.addOrReplaceChild("r401", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_fr.addOrReplaceChild("r402", CubeListBuilder.create()
            .texOffs(232, 68).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-2.2F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r403", CubeListBuilder.create()
            .texOffs(256, 68).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(2.2F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r404", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, 1.309F, 1.5708F));
        wheel_fr.addOrReplaceChild("r405", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r406", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, 0.2618F, 1.5708F));
        wheel_fr.addOrReplaceChild("r407", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, -0.2618F, 1.5708F));
        wheel_fr.addOrReplaceChild("r408", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_fr.addOrReplaceChild("r409", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, -1.309F, 1.5708F));
        wheel_fr.addOrReplaceChild("r410", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, -1.309F, -1.5708F));
        wheel_fr.addOrReplaceChild("r411", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r412", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, -0.2618F, -1.5708F));
        wheel_fr.addOrReplaceChild("r413", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, 0.2618F, -1.5708F));
        wheel_fr.addOrReplaceChild("r414", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_fr.addOrReplaceChild("r415", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, 1.309F, -1.5708F));
        wheel_fr.addOrReplaceChild("r416", CubeListBuilder.create()
            .texOffs(78, 79).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-1.6319F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r417", CubeListBuilder.create()
            .texOffs(94, 79).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-0.5319F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fr.addOrReplaceChild("r418", CubeListBuilder.create()
            .texOffs(332, 105).addBox(1.4319F, -0.792F, -0.792F, 0.48F, 1.584F, 1.584F, NSEDU)
            .texOffs(432, 121).addBox(1.5819F, -1.3693F, 0.6219F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(432, 121).addBox(1.5819F, 0.2245F, 1.1398F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(432, 121).addBox(1.5819F, 1.2096F, -0.216F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(432, 121).addBox(1.5819F, 0.2245F, -1.5718F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(432, 121).addBox(1.5819F, -1.3693F, -1.0539F, 0.292F, 0.432F, 0.432F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_fr.addOrReplaceChild("r419", CubeListBuilder.create()
            .texOffs(97, 109).addBox(-0.38F, -0.5544F, -0.5544F, 0.4F, 1.1088F, 1.1088F, NSEDU), PartPose.offsetAndRotation(-1.9119F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
    }

    private static void wheelRl(PartDefinition root) {
        PartDefinition wheel_rl = root.addOrReplaceChild("wheel_rl", CubeListBuilder.create()
            .texOffs(332, 105).addBox(1.4319F, -0.792F, -0.792F, 0.48F, 1.584F, 1.584F, NSEDU)
            .texOffs(432, 121).addBox(1.5819F, -1.3693F, 0.6219F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(432, 121).addBox(1.5819F, 0.2245F, 1.1398F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(432, 121).addBox(1.5819F, 1.2096F, -0.216F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(432, 121).addBox(1.5819F, 0.2245F, -1.5718F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(432, 121).addBox(1.5819F, -1.3693F, -1.0539F, 0.292F, 0.432F, 0.432F, NSEDU), PartPose.offset(12.5F, 18.0F, 23.0F));
        wheel_rl.addOrReplaceChild("r420", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r421", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r422", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r423", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r424", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r425", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_rl.addOrReplaceChild("r426", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_rl.addOrReplaceChild("r427", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_rl.addOrReplaceChild("r428", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r429", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r430", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r431", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r432", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r433", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_rl.addOrReplaceChild("r434", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_rl.addOrReplaceChild("r435", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_rl.addOrReplaceChild("r436", CubeListBuilder.create()
            .texOffs(232, 68).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(2.2F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r437", CubeListBuilder.create()
            .texOffs(256, 68).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-2.2F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r438", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, -1.309F, 1.5708F));
        wheel_rl.addOrReplaceChild("r439", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r440", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, -0.2618F, 1.5708F));
        wheel_rl.addOrReplaceChild("r441", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, 0.2618F, 1.5708F));
        wheel_rl.addOrReplaceChild("r442", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_rl.addOrReplaceChild("r443", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, -3.1416F, 1.309F, 1.5708F));
        wheel_rl.addOrReplaceChild("r444", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, 1.309F, -1.5708F));
        wheel_rl.addOrReplaceChild("r445", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r446", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, 0.2618F, -1.5708F));
        wheel_rl.addOrReplaceChild("r447", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, -0.2618F, -1.5708F));
        wheel_rl.addOrReplaceChild("r448", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_rl.addOrReplaceChild("r449", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0745F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(1.436F, 0.0F, 0.0F, 0.0F, -1.309F, -1.5708F));
        wheel_rl.addOrReplaceChild("r450", CubeListBuilder.create()
            .texOffs(78, 79).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(1.6319F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r451", CubeListBuilder.create()
            .texOffs(94, 79).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(0.5319F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r452", CubeListBuilder.create()
            .texOffs(97, 109).addBox(-0.38F, -0.5544F, -0.5544F, 0.4F, 1.1088F, 1.1088F, NSEDU), PartPose.offsetAndRotation(1.9119F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelRr(PartDefinition root) {
        PartDefinition wheel_rr = root.addOrReplaceChild("wheel_rr", CubeListBuilder.create(), PartPose.offset(-12.5F, 18.0F, 23.0F));
        wheel_rr.addOrReplaceChild("r453", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r454", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r455", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r456", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r457", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_rr.addOrReplaceChild("r458", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_rr.addOrReplaceChild("r459", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_rr.addOrReplaceChild("r460", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_rr.addOrReplaceChild("r461", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r462", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r463", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r464", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r465", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_rr.addOrReplaceChild("r466", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_rr.addOrReplaceChild("r467", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_rr.addOrReplaceChild("r468", CubeListBuilder.create()
            .texOffs(192, 93).addBox(-1.1935F, -1.9F, -6.0F, 2.3869F, 3.8F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_rr.addOrReplaceChild("r469", CubeListBuilder.create()
            .texOffs(232, 68).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-2.2F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r470", CubeListBuilder.create()
            .texOffs(256, 68).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(2.2F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r471", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, 1.309F, 1.5708F));
        wheel_rr.addOrReplaceChild("r472", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r473", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, 0.2618F, 1.5708F));
        wheel_rr.addOrReplaceChild("r474", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, -0.2618F, 1.5708F));
        wheel_rr.addOrReplaceChild("r475", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_rr.addOrReplaceChild("r476", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 0.0F, -1.309F, 1.5708F));
        wheel_rr.addOrReplaceChild("r477", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, -1.309F, -1.5708F));
        wheel_rr.addOrReplaceChild("r478", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r479", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, -0.2618F, -1.5708F));
        wheel_rr.addOrReplaceChild("r480", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, 0.2618F, -1.5708F));
        wheel_rr.addOrReplaceChild("r481", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_rr.addOrReplaceChild("r482", CubeListBuilder.create()
            .texOffs(75, 109).addBox(-1.0744F, -0.884F, -4.01F, 2.149F, 1.7681F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.436F, 0.0F, 0.0F, 3.1416F, 1.309F, -1.5708F));
        wheel_rr.addOrReplaceChild("r483", CubeListBuilder.create()
            .texOffs(78, 79).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-1.6319F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r484", CubeListBuilder.create()
            .texOffs(94, 79).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, N), PartPose.offsetAndRotation(-0.5319F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rr.addOrReplaceChild("r485", CubeListBuilder.create()
            .texOffs(332, 105).addBox(1.4319F, -0.792F, -0.792F, 0.48F, 1.584F, 1.584F, NSEDU)
            .texOffs(432, 121).addBox(1.5819F, -1.3693F, 0.6219F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(432, 121).addBox(1.5819F, 0.2245F, 1.1398F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(432, 121).addBox(1.5819F, 1.2096F, -0.216F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(432, 121).addBox(1.5819F, 0.2245F, -1.5718F, 0.292F, 0.432F, 0.432F, NSEDU)
            .texOffs(432, 121).addBox(1.5819F, -1.3693F, -1.0539F, 0.292F, 0.432F, 0.432F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
        wheel_rr.addOrReplaceChild("r486", CubeListBuilder.create()
            .texOffs(97, 109).addBox(-0.38F, -0.5544F, -0.5544F, 0.4F, 1.1088F, 1.1088F, NSEDU), PartPose.offsetAndRotation(-1.9119F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create()
            .texOffs(301, 105).addBox(8.6F, -15.2F, -36.6F, 3.6F, 3.6F, 0.0F, N)
            .texOffs(87, 109).addBox(11.3F, -8.4F, -39.0F, 1.8F, 1.6F, 0.6F, NWEDU)
            .texOffs(309, 105).addBox(-12.2F, -15.2F, -36.6F, 3.6F, 3.6F, 0.0F, N)
            .texOffs(92, 109).addBox(-13.1F, -8.4F, -39.0F, 1.8F, 1.6F, 0.6F, NWEDU)
            .texOffs(431, 75).addBox(-14.7F, -19.4F, 35.8F, 1.7F, 8.0F, 0.7F, CubeDeformation.NONE)
            .texOffs(436, 75).addBox(13.0F, -19.4F, 35.8F, 1.7F, 8.0F, 0.7F, CubeDeformation.NONE)
            .texOffs(464, 108).addBox(-9.6F, -23.1F, -26.25F, 5.2F, 2.4F, 0.4F, SWE)
            .texOffs(290, 105).addBox(-2.3F, -22.7F, -26.6F, 4.6F, 2.9F, 0.5F, NSWED)
            .texOffs(317, 105).addBox(-0.9F, -48.6F, -22.7F, 1.8F, 2.0F, 1.8F, NSWED), PartPose.offset(0.0F, 24.0F, 0.0F));
        lights.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(320, 119).addBox(11.5F, -44.2F, -27.8F, 1.8F, 1.05F, 0.8F, CubeDeformation.NONE)
            .texOffs(326, 119).addBox(-13.3F, -44.2F, -27.8F, 1.8F, 1.05F, 0.8F, CubeDeformation.NONE)
            .texOffs(109, 109).addBox(-14.45F, -19.08F, 36.3F, 1.2F, 2.4F, 0.3F, SE)
            .texOffs(112, 109).addBox(13.25F, -19.08F, 36.3F, 1.2F, 2.4F, 0.3F, SE)
            .texOffs(115, 109).addBox(-14.45F, -13.8F, 36.3F, 1.2F, 2.08F, 0.3F, SE)
            .texOffs(118, 109).addBox(13.25F, -13.8F, 36.3F, 1.2F, 2.08F, 0.3F, SE)
            .texOffs(332, 119).addBox(2.1F, -42.6F, 35.5F, 1.8F, 1.05F, 0.8F, CubeDeformation.NONE)
            .texOffs(338, 119).addBox(-0.9F, -42.6F, 35.5F, 1.8F, 1.05F, 0.8F, CubeDeformation.NONE)
            .texOffs(344, 119).addBox(-3.9F, -42.6F, 35.5F, 1.8F, 1.05F, 0.8F, CubeDeformation.NONE)
            .texOffs(350, 119).addBox(11.7F, -42.6F, 35.5F, 1.8F, 1.05F, 0.8F, CubeDeformation.NONE)
            .texOffs(356, 119).addBox(-13.5F, -42.6F, 35.5F, 1.8F, 1.05F, 0.8F, CubeDeformation.NONE), PartPose.ZERO);
    }

    private static void signalL(PartDefinition root) {
        root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(496, 108).addBox(8.77F, -10.93F, -36.83F, 3.26F, 1.66F, 1.16F, CubeDeformation.NONE)
            .texOffs(342, 105).addBox(13.12F, -19.21F, 36.17F, 1.46F, 2.66F, 0.56F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void signalR(PartDefinition root) {
        root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(0, 109).addBox(-12.03F, -10.93F, -36.83F, 3.26F, 1.66F, 1.16F, CubeDeformation.NONE)
            .texOffs(337, 105).addBox(-14.58F, -19.21F, 36.17F, 1.46F, 2.66F, 0.56F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }
}
