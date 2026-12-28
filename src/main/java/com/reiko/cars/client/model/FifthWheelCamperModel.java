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
 * Fifth-Wheel Camper: the same model as {@code blockbench/fifth_wheel_camper.bbmodel}. Both are written, with the texture
 * {@code textures/entity/trailer/fifth_wheel_camper.png}, by {@code tools/models/build.py fifth_wheel_camper}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link TrailerModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class FifthWheelCamperModel {
    private static final Set<Direction> D = EnumSet.of(Direction.DOWN);
    private static final Set<Direction> N = EnumSet.of(Direction.NORTH);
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
    private static final Set<Direction> NWEDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> S = EnumSet.of(Direction.SOUTH);
    private static final Set<Direction> SDU = EnumSet.of(Direction.SOUTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SEDU = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWE = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> SWEDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWEU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> WEDU = EnumSet.of(Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);

    private FifthWheelCamperModel() {
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        body(root);
        trim(root);
        trim2(root);
        windowGlow(root);
        lights(root);
        slide(root);
        wheelL1(root);
        wheelR1(root);
        wheelL2(root);
        wheelR2(root);
        signalL(root);
        signalR(root);
        awning(root);
        campLights(root);
        steps(root);
        chairs(root);
        jacks(root);
        return LayerDefinition.create(mesh, 512, 256);
    }

    private static void body(PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(438, 177).addBox(-14.4F, -42.0F, -73.0F, 28.8F, 7.8F, 0.0F, N)
            .texOffs(28, 171).addBox(-14.4F, -50.8F, -73.0F, 28.8F, 8.8F, 0.0F, N)
            .texOffs(383, 222).addBox(-14.4F, -52.4F, -73.0F, 28.8F, 1.6F, 0.0F, N)
            .texOffs(328, 167).addBox(-17.0F, -27.0F, -30.0F, 34.0F, 9.8F, 0.0F, N), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(490, 204).addBox(-5.85F, -1.063F, 0.0F, 10.4F, 2.126F, 0.0F, N), PartPose.offsetAndRotation(-15.1F, -37.45F, -72.2F, -0.852F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(106, 205).addBox(-5.85F, -1.063F, 0.0F, 10.4F, 2.126F, 0.0F, N), PartPose.offsetAndRotation(15.1F, -37.45F, -72.2F, 0.852F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(50, 205).addBox(-5.65F, -1.063F, 0.0F, 13.8F, 2.126F, 0.0F, N), PartPose.offsetAndRotation(-15.1F, -47.65F, -72.2F, -0.852F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(78, 205).addBox(-5.65F, -1.063F, 0.0F, 13.8F, 2.126F, 0.0F, N), PartPose.offsetAndRotation(15.1F, -47.65F, -72.2F, 0.852F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(305, 207).addBox(-2.7755F, -1.3329F, 0.0F, 5.551F, 2.6657F, 0.0F, N), PartPose.offsetAndRotation(-12.8F, -55.2F, -72.2F, -0.0136F, 0.2989F, 1.2978F));
        body.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(317, 207).addBox(-2.7755F, -1.3329F, 0.0F, 5.551F, 2.6657F, 0.0F, N), PartPose.offsetAndRotation(12.8F, -55.2F, -72.2F, -0.0136F, -0.2989F, -1.2978F));
        body.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(193, 191).addBox(-6.3712F, -2.6345F, 0.0F, 12.2066F, 5.2909F, 0.0F, N), PartPose.offsetAndRotation(-5.75F, -55.7F, -72.2F, -0.3085F, 0.0006F, -0.033F));
        body.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(218, 191).addBox(-5.8354F, -2.6345F, 0.0F, 12.2066F, 5.2909F, 0.0F, N), PartPose.offsetAndRotation(5.75F, -55.7F, -72.2F, -0.3085F, -0.0006F, 0.033F));
        body.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(35, 201).addBox(-7.3F, -1.7586F, 0.0F, 13.2F, 3.5171F, 0.0F, N), PartPose.offsetAndRotation(-16.25F, -36.1F, -69.7F, -1.312F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(62, 201).addBox(-7.3F, -1.7586F, 0.0F, 13.2F, 3.5171F, 0.0F, N), PartPose.offsetAndRotation(16.25F, -36.1F, -69.7F, 1.312F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(380, 197).addBox(-7.8F, -1.7586F, 0.0F, 17.4F, 3.5171F, 0.0F, N), PartPose.offsetAndRotation(-16.25F, -49.8F, -69.7F, -1.312F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(0, 201).addBox(-7.8F, -1.7586F, 0.0F, 17.4F, 3.5171F, 0.0F, N), PartPose.offsetAndRotation(16.25F, -49.8F, -69.7F, 1.312F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(374, 230).addBox(-2.9993F, -0.8105F, 0.0F, 5.9985F, 1.621F, 0.0F, N), PartPose.offsetAndRotation(-15.75F, -58.4F, -69.7F, 0.5774F, 0.7417F, 1.3258F));
        body.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(386, 230).addBox(-2.9993F, -0.8105F, 0.0F, 5.9985F, 1.621F, 0.0F, N), PartPose.offsetAndRotation(15.75F, -58.4F, -69.7F, 0.5774F, -0.7417F, -1.3258F));
        body.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(341, 207).addBox(-2.5343F, -1.334F, 0.0F, 5.0687F, 2.6681F, 0.0F, N), PartPose.offsetAndRotation(-13.95F, -59.5F, -69.7F, -0.0123F, 0.7417F, 1.3258F));
        body.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(352, 207).addBox(-2.5343F, -1.334F, 0.0F, 5.0687F, 2.6681F, 0.0F, N), PartPose.offsetAndRotation(13.95F, -59.5F, -69.7F, -0.0123F, -0.7417F, -1.3258F));
        body.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(484, 191).addBox(-6.723F, -2.4803F, 0.0F, 13.1061F, 4.9705F, 0.0F, N), PartPose.offsetAndRotation(-6.325F, -60.0F, -69.7F, -0.7551F, 0.0005F, -0.031F));
        body.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(331, 192).addBox(-6.3831F, -2.4803F, 0.0F, 13.1061F, 4.9705F, 0.0F, N), PartPose.offsetAndRotation(6.325F, -60.0F, -69.7F, -0.7551F, -0.0005F, 0.031F));
        body.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(362, 186).addBox(-7.65F, -2.5045F, 0.0F, 14.6F, 5.009F, 0.0F, N), PartPose.offsetAndRotation(-16.85F, -35.05F, -65.5F, -1.5109F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(392, 186).addBox(-7.65F, -2.5045F, 0.0F, 14.6F, 5.009F, 0.0F, N), PartPose.offsetAndRotation(16.85F, -35.05F, -65.5F, 1.5109F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(284, 185).addBox(-9.2F, -2.5045F, 0.0F, 19.4F, 5.009F, 0.0F, N), PartPose.offsetAndRotation(-16.85F, -51.2F, -65.5F, -1.5109F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(323, 186).addBox(-9.2F, -2.5045F, 0.0F, 19.4F, 5.009F, 0.0F, N), PartPose.offsetAndRotation(16.85F, -51.2F, -65.5F, 1.5109F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(398, 230).addBox(-2.9656F, -0.9043F, 0.0F, 5.9312F, 1.8086F, 0.0F, N), PartPose.offsetAndRotation(-16.35F, -61.2F, -65.5F, 0.8257F, 1.1864F, 1.4219F));
        body.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(410, 230).addBox(-2.9656F, -0.9043F, 0.0F, 5.9312F, 1.8086F, 0.0F, N), PartPose.offsetAndRotation(16.35F, -61.2F, -65.5F, 0.8257F, -1.1864F, -1.4219F));
        body.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(363, 207).addBox(-2.7357F, -1.3336F, 0.0F, 5.4714F, 2.6672F, 0.0F, N), PartPose.offsetAndRotation(-14.55F, -62.3F, -65.5F, 0.0722F, 1.1864F, 1.4219F));
        body.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(374, 207).addBox(-2.7357F, -1.3336F, 0.0F, 5.4714F, 2.6672F, 0.0F, N), PartPose.offsetAndRotation(14.55F, -62.3F, -65.5F, 0.0722F, -1.1864F, -1.4219F));
        body.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(139, 191).addBox(-6.7481F, -2.6932F, 0.0F, 13.406F, 5.3882F, 0.0F, N), PartPose.offsetAndRotation(-6.625F, -62.8F, -65.5F, -1.1897F, 0.0001F, -0.0301F));
        body.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(166, 191).addBox(-6.6579F, -2.6932F, 0.0F, 13.406F, 5.3882F, 0.0F, N), PartPose.offsetAndRotation(6.625F, -62.8F, -65.5F, -1.1897F, -0.0001F, 0.0301F));
        body.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(314, 113).addBox(-16.5448F, -7.4499F, 0.0F, 33.0891F, 14.7997F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -34.65F, -46.5F, -1.5708F, 1.5647F, -1.5708F));
        body.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(220, 114).addBox(-16.5442F, -7.4499F, 0.0F, 33.0891F, 14.7997F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -34.65F, -46.5F, -1.5708F, -1.5647F, 1.5708F));
        body.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(68, 81).addBox(-16.62F, -9.7993F, 0.0F, 33.2376F, 19.7985F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -51.8F, -46.5F, 1.5708F, 1.5587F, 1.5708F));
        body.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(247, 94).addBox(-16.6176F, -9.7993F, 0.0F, 33.2376F, 19.7985F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -51.8F, -46.5F, 1.5708F, -1.5587F, -1.5708F));
        body.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(406, 220).addBox(-16.5109F, -0.9433F, 0.0F, 33.0218F, 1.8867F, 0.0F, N), PartPose.offsetAndRotation(-16.5F, -62.4F, -46.5F, 1.0122F, 1.5587F, 1.5708F));
        body.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(0, 221).addBox(-16.5109F, -0.9433F, 0.0F, 33.0218F, 1.8867F, 0.0F, N), PartPose.offsetAndRotation(16.5F, -62.4F, -46.5F, 1.0122F, -1.5587F, -1.5708F));
        body.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(423, 201).addBox(-16.5048F, -1.3342F, 0.0F, 33.0097F, 2.6683F, 0.0F, N), PartPose.offsetAndRotation(-14.7F, -63.5F, -46.5F, 0.2268F, 1.5587F, 1.5708F));
        body.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(423, 204).addBox(-16.5048F, -1.3342F, 0.0F, 33.0097F, 2.6683F, 0.0F, N), PartPose.offsetAndRotation(14.7F, -63.5F, -46.5F, -0.2268F, 1.5587F, 1.5708F));
        body.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(423, 140).addBox(-16.5036F, -6.703F, 0.0F, 33.0073F, 13.406F, 0.0F, N), PartPose.offsetAndRotation(-6.7F, -64.0F, -46.5F, 0.0298F, 1.5587F, 1.5708F));
        body.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(263, 142).addBox(-16.5036F, -6.703F, 0.0F, 33.0073F, 13.406F, 0.0F, N), PartPose.offsetAndRotation(6.7F, -64.0F, -46.5F, -0.0298F, 1.5587F, 1.5708F));
        body.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(295, 0).addBox(-16.7667F, -12.4F, 0.0F, 33.5333F, 24.8F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -29.6F, -13.2333F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(363, 0).addBox(-16.7667F, -12.4F, 0.0F, 33.5333F, 24.8F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -29.6F, -13.2333F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(0, 61).addBox(-16.7667F, -9.9F, 0.0F, 33.5333F, 19.8F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -51.9F, -13.2333F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(249, 74).addBox(-16.7667F, -9.9F, 0.0F, 33.5333F, 19.8F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -51.9F, -13.2333F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(0, 217).addBox(-16.7667F, -0.9434F, 0.0F, 33.5333F, 1.8868F, 0.0F, N), PartPose.offsetAndRotation(-16.5F, -62.6F, -13.2333F, -0.5586F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(68, 217).addBox(-16.7667F, -0.9434F, 0.0F, 33.5333F, 1.8868F, 0.0F, N), PartPose.offsetAndRotation(16.5F, -62.6F, -13.2333F, -0.5586F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(219, 201).addBox(-16.7667F, -1.3342F, 0.0F, 33.5333F, 2.6683F, 0.0F, N), PartPose.offsetAndRotation(-14.7F, -63.7F, -13.2333F, -1.344F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(287, 201).addBox(-16.7667F, -1.3342F, 0.0F, 33.5333F, 2.6683F, 0.0F, N), PartPose.offsetAndRotation(14.7F, -63.7F, -13.2333F, -1.344F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(64, 117).addBox(-16.7667F, -6.703F, 0.0F, 33.5333F, 13.406F, 0.0F, N), PartPose.offsetAndRotation(-6.7F, -64.2F, -13.2333F, -1.541F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(418, 126).addBox(-16.7667F, -6.703F, 0.0F, 33.5333F, 13.406F, 0.0F, N), PartPose.offsetAndRotation(6.7F, -64.2F, -13.2333F, -1.6006F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(431, 0).addBox(-16.7667F, -12.4F, 0.0F, 33.5333F, 24.8F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -29.6F, 20.3F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(295, 25).addBox(-16.7667F, -12.4F, 0.0F, 33.5333F, 24.8F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -29.6F, 20.3F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(317, 74).addBox(-16.7667F, -9.9F, 0.0F, 33.5333F, 19.8F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -51.9F, 20.3F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(385, 74).addBox(-16.7667F, -9.9F, 0.0F, 33.5333F, 19.8F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -51.9F, 20.3F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(272, 218).addBox(-16.7667F, -0.9434F, 0.0F, 33.5333F, 1.8868F, 0.0F, N), PartPose.offsetAndRotation(-16.5F, -62.6F, 20.3F, -0.5586F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(340, 218).addBox(-16.7667F, -0.9434F, 0.0F, 33.5333F, 1.8868F, 0.0F, N), PartPose.offsetAndRotation(16.5F, -62.6F, 20.3F, -0.5586F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(355, 201).addBox(-16.7667F, -1.3342F, 0.0F, 33.5333F, 2.6683F, 0.0F, N), PartPose.offsetAndRotation(-14.7F, -63.7F, 20.3F, -1.344F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(219, 204).addBox(-16.7667F, -1.3342F, 0.0F, 33.5333F, 2.6683F, 0.0F, N), PartPose.offsetAndRotation(14.7F, -63.7F, 20.3F, -1.7976F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(287, 128).addBox(-16.7667F, -6.703F, 0.0F, 33.5333F, 13.406F, 0.0F, N), PartPose.offsetAndRotation(-6.7F, -64.2F, 20.3F, -1.541F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(195, 129).addBox(-16.7667F, -6.703F, 0.0F, 33.5333F, 13.406F, 0.0F, N), PartPose.offsetAndRotation(6.7F, -64.2F, 20.3F, -1.6006F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(363, 25).addBox(-16.7667F, -12.4F, 0.0F, 33.5333F, 24.8F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -29.6F, 53.8333F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(431, 25).addBox(-16.7667F, -12.4F, 0.0F, 33.5333F, 24.8F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -29.6F, 53.8333F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(179, 80).addBox(-16.7667F, -9.9F, 0.0F, 33.5333F, 19.8F, 0.0F, N), PartPose.offsetAndRotation(-17.0F, -51.9F, 53.8333F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(0, 81).addBox(-16.7667F, -9.9F, 0.0F, 33.5333F, 19.8F, 0.0F, N), PartPose.offsetAndRotation(17.0F, -51.9F, 53.8333F, 0.0F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(68, 219).addBox(-16.7667F, -0.9434F, 0.0F, 33.5333F, 1.8868F, 0.0F, N), PartPose.offsetAndRotation(-16.5F, -62.6F, 53.8333F, -0.5586F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(136, 219).addBox(-16.7667F, -0.9434F, 0.0F, 33.5333F, 1.8868F, 0.0F, N), PartPose.offsetAndRotation(16.5F, -62.6F, 53.8333F, -0.5586F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(287, 204).addBox(-16.7667F, -1.3342F, 0.0F, 33.5333F, 2.6683F, 0.0F, N), PartPose.offsetAndRotation(-14.7F, -63.7F, 53.8333F, -1.7976F, -1.5708F, 0.0F));
        body.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(355, 204).addBox(-16.7667F, -1.3342F, 0.0F, 33.5333F, 2.6683F, 0.0F, N), PartPose.offsetAndRotation(14.7F, -63.7F, 53.8333F, -1.7976F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(64, 131).addBox(-16.7667F, -6.703F, 0.0F, 33.5333F, 13.406F, 0.0F, N), PartPose.offsetAndRotation(-6.7F, -64.2F, 53.8333F, -1.541F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(355, 140).addBox(-16.7667F, -6.703F, 0.0F, 33.5333F, 13.406F, 0.0F, N), PartPose.offsetAndRotation(6.7F, -64.2F, 53.8333F, -1.6006F, 1.5708F, 0.0F));
        body.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(255, 226).addBox(-12.25F, -0.7616F, 0.0F, 24.8F, 1.5232F, 0.0F, N), PartPose.offsetAndRotation(-16.7F, -29.75F, 71.3F, 1.9757F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(305, 226).addBox(-12.25F, -0.7616F, 0.0F, 24.8F, 1.5232F, 0.0F, N), PartPose.offsetAndRotation(16.7F, -29.75F, 71.3F, -1.9757F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(355, 226).addBox(-10.15F, -0.7616F, 0.0F, 19.8F, 1.5232F, 0.0F, N), PartPose.offsetAndRotation(-16.7F, -51.65F, 71.3F, 1.9757F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(395, 226).addBox(-10.15F, -0.7616F, 0.0F, 19.8F, 1.5232F, 0.0F, N), PartPose.offsetAndRotation(16.7F, -51.65F, 71.3F, -1.9757F, 0.0F, 1.5708F));
        body.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(54, 233).addBox(-1.1855F, -0.9026F, 0.0F, 2.3709F, 1.8052F, 0.0F, N), PartPose.offsetAndRotation(-16.2F, -62.1F, 71.3F, -2.768F, 0.8763F, -2.1112F));
        body.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(59, 233).addBox(-1.1855F, -0.9026F, 0.0F, 2.3709F, 1.8052F, 0.0F, N), PartPose.offsetAndRotation(16.2F, -62.1F, 71.3F, -2.768F, -0.8763F, 2.1112F));
        body.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(432, 232).addBox(-1.5141F, -0.8931F, 0.0F, 3.0281F, 1.7862F, 0.0F, N), PartPose.offsetAndRotation(-14.4F, -63.2F, 71.3F, 2.2409F, 0.0F, 2.9148F));
        body.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(439, 232).addBox(-1.5141F, -0.8931F, 0.0F, 3.0281F, 1.7862F, 0.0F, N), PartPose.offsetAndRotation(14.4F, -63.2F, 71.3F, 2.2409F, 0.0F, -2.9148F));
        body.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(74, 227).addBox(-6.568F, -0.8627F, 0.0F, 13.406F, 1.7307F, 0.0F, N), PartPose.offsetAndRotation(-6.55F, -63.7F, 71.3F, 2.1951F, 0.0003F, 3.1113F));
        body.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(101, 227).addBox(-6.838F, -0.8627F, 0.0F, 13.406F, 1.7307F, 0.0F, N), PartPose.offsetAndRotation(6.55F, -63.7F, 71.3F, 2.1951F, -0.0003F, -3.1113F));
        body.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(75, 35).addBox(-16.4F, -12.1F, 0.0F, 32.8F, 24.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -29.9F, 72.0F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(314, 94).addBox(-16.4F, -9.4F, 0.0F, 32.8F, 18.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -51.4F, 72.0F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(133, 221).addBox(-16.4F, -0.8F, 0.0F, 32.8F, 1.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -61.6F, 72.0F, 3.1416F, 0.0F, 3.1416F));
        body.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(476, 91).addBox(-27.4F, -36.0F, 16.9F, 10.8F, 18.4F, 0.5F, NSWEU)
            .texOffs(453, 74).addBox(-27.4F, -54.6F, 16.9F, 10.8F, 18.6F, 0.5F, NSWED), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(325, 222).addBox(-14.4F, -34.2F, -73.0F, 28.8F, 1.2F, 0.0F, N)
            .texOffs(439, 234).addBox(-13.4F, -53.0F, -73.0F, 26.8F, 0.6F, 0.0F, N)
            .texOffs(425, 235).addBox(-10.8F, -53.4F, -73.0F, 21.6F, 0.4F, 0.0F, N)
            .texOffs(204, 220).addBox(-17.0F, -17.2F, -30.0F, 34.0F, 1.2F, 0.0F, N), PartPose.ZERO);
        body_detail.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(503, 228).addBox(-1.9562F, -0.697F, 0.0F, 3.9124F, 1.394F, 0.0F, N), PartPose.offsetAndRotation(-14.65F, -32.3F, -72.2F, -0.217F, 0.4965F, -1.0769F));
        body_detail.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(488, 230).addBox(-1.9562F, -0.697F, 0.0F, 3.9124F, 1.394F, 0.0F, N), PartPose.offsetAndRotation(14.65F, -32.3F, -72.2F, -0.217F, -0.4965F, 1.0769F));
        body_detail.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(216, 230).addBox(-3.324F, -0.7219F, 0.0F, 6.648F, 1.4437F, 0.0F, N), PartPose.offsetAndRotation(-14.6F, -54.1F, -72.2F, 0.2623F, 0.2989F, 1.2978F));
        body_detail.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(230, 230).addBox(-3.324F, -0.7219F, 0.0F, 6.648F, 1.4437F, 0.0F, N), PartPose.offsetAndRotation(14.6F, -54.1F, -72.2F, 0.2623F, -0.2989F, -1.2978F));
        body_detail.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(422, 230).addBox(-2.5314F, -0.6943F, 0.0F, 5.0628F, 1.3886F, 0.0F, N), PartPose.offsetAndRotation(-15.8F, -29.6F, -69.7F, -0.4918F, 0.8576F, -1.2598F));
        body_detail.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(433, 230).addBox(-2.5314F, -0.6943F, 0.0F, 5.0628F, 1.3886F, 0.0F, N), PartPose.offsetAndRotation(15.8F, -29.6F, -69.7F, -0.4918F, -0.8576F, 1.2598F));
        body_detail.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(444, 230).addBox(-2.736F, -0.7376F, 0.0F, 5.4721F, 1.4753F, 0.0F, N), PartPose.offsetAndRotation(-16.4F, -27.5F, -65.5F, -0.6967F, 1.2919F, -1.3597F));
        body_detail.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(455, 230).addBox(-2.736F, -0.7376F, 0.0F, 5.4721F, 1.4753F, 0.0F, N), PartPose.offsetAndRotation(16.4F, -27.5F, -65.5F, -0.6967F, -1.2919F, 1.3597F));
        body_detail.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(272, 220).addBox(-16.5039F, -0.75F, 0.0F, 33.0079F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-16.55F, -26.7F, -46.5F, -0.9273F, 1.5647F, -1.5708F));
        body_detail.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(339, 220).addBox(-16.5039F, -0.75F, 0.0F, 33.0079F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(16.55F, -26.7F, -46.5F, -0.9273F, -1.5647F, 1.5708F));
        body_detail.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(362, 216).addBox(-16.7667F, -0.75F, 0.0F, 33.5333F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-16.55F, -16.6F, -13.2333F, 0.6435F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(430, 216).addBox(-16.7667F, -0.75F, 0.0F, 33.5333F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(16.55F, -16.6F, -13.2333F, 0.6435F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(136, 217).addBox(-16.7667F, -0.75F, 0.0F, 33.5333F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-16.55F, -16.6F, 20.3F, 0.6435F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(204, 218).addBox(-16.7667F, -0.75F, 0.0F, 33.5333F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(16.55F, -16.6F, 20.3F, 0.6435F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(408, 218).addBox(-16.7667F, -0.75F, 0.0F, 33.5333F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-16.55F, -16.6F, 53.8333F, 0.6435F, 1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(0, 219).addBox(-16.7667F, -0.75F, 0.0F, 33.5333F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(16.55F, -16.6F, 53.8333F, 0.6435F, -1.5708F, 0.0F));
        body_detail.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(129, 234).addBox(-0.8735F, -0.748F, 0.0F, 1.747F, 1.496F, 0.0F, N), PartPose.offsetAndRotation(-16.25F, -16.9F, 71.3F, 3.02F, 1.0259F, 2.3562F));
        body_detail.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(133, 234).addBox(-0.8735F, -0.748F, 0.0F, 1.747F, 1.496F, 0.0F, N), PartPose.offsetAndRotation(16.25F, -16.9F, 71.3F, 3.02F, -1.0259F, -2.3562F));
        body_detail.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(67, 221).addBox(-16.4F, -0.6F, 0.0F, 32.8F, 1.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -17.2F, 72.0F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(377, 234).addBox(-15.4F, -0.3F, 0.0F, 30.8F, 0.6F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -62.7F, 72.0F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(0, 235).addBox(-12.8F, -0.2667F, 0.0F, 25.6F, 0.4F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -63.1333F, 72.0F, 3.1416F, 0.0F, 3.1416F));
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(499, 0).addBox(11.7F, -26.0F, -36.3F, 2.6F, 21.0F, 2.6F, NSWEU)
            .texOffs(126, 179).addBox(12.1F, -5.4F, -35.9F, 1.8F, 4.4F, 1.8F, NSWE)
            .texOffs(499, 24).addBox(-14.3F, -26.0F, -36.3F, 2.6F, 21.0F, 2.6F, NSWEU)
            .texOffs(134, 179).addBox(-13.9F, -5.4F, -35.9F, 1.8F, 4.4F, 1.8F, NSWE)
            .texOffs(0, 205).addBox(-11.8F, -21.6F, -35.6F, 23.6F, 1.6F, 1.2F, NSDU)
            .texOffs(254, 191).addBox(-12.0F, -24.6F, -37.2F, 3.0F, 4.2F, 1.2F, CubeDeformation.NONE)
            .texOffs(92, 192).addBox(0.0F, -34.6F, -73.5F, 13.8F, 3.6F, 0.9F, NSEDU)
            .texOffs(301, 192).addBox(-13.8F, -34.6F, -73.5F, 13.8F, 3.6F, 0.9F, NSWDU)
            .texOffs(198, 143).addBox(-11.3F, -50.3F, -73.45F, 22.6F, 12.6F, 0.75F, CubeDeformation.NONE)
            .texOffs(399, 154).addBox(-10.6F, -49.6F, -73.52F, 21.2F, 11.2F, 0.0F, N)
            .texOffs(330, 154).addBox(-3.7F, -50.7F, 71.7F, 17.4F, 11.4F, 0.75F, CubeDeformation.NONE)
            .texOffs(76, 229).addBox(-4.4F, -65.76F, -52.0F, 8.8F, 1.96F, 0.0F, N)
            .texOffs(112, 230).addBox(-4.4F, -65.76F, 10.0F, 8.8F, 1.96F, 0.0F, N)
            .texOffs(233, 178).addBox(0.0F, -15.6F, 72.2F, 17.0F, 3.6F, 2.8F, NSEDU)
            .texOffs(273, 178).addBox(-17.0F, -15.6F, 72.2F, 17.0F, 3.6F, 2.8F, NSWDU)
            .texOffs(502, 89).addBox(13.1F, -29.6F, 71.6F, 3.2F, 12.2F, 0.9F, CubeDeformation.NONE)
            .texOffs(458, 196).addBox(13.4F, -24.0F, 72.0F, 2.6F, 3.2F, 0.9F, SWEDU)
            .texOffs(499, 103).addBox(-16.3F, -29.6F, 71.6F, 3.2F, 12.2F, 0.9F, CubeDeformation.NONE)
            .texOffs(466, 196).addBox(-16.0F, -24.0F, 72.0F, 2.6F, 3.2F, 0.9F, SWEDU)
            .texOffs(474, 196).addBox(-19.6F, -61.1F, -11.0F, 2.7F, 3.1F, 0.9F, NSWDU)
            .texOffs(482, 196).addBox(-19.6F, -61.1F, 50.2F, 2.7F, 3.1F, 0.9F, NSWDU), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(477, 50).addBox(0.0F, 49.0F, -26.3F, 16.0F, 19.0F, 1.1F, NSEU)
            .texOffs(179, 59).addBox(0.0F, 30.0F, -26.3F, 16.0F, 19.0F, 1.1F, NSE)
            .texOffs(214, 59).addBox(-16.0F, 49.0F, -26.3F, 16.0F, 19.0F, 1.1F, NSWU)
            .texOffs(68, 60).addBox(-16.0F, 30.0F, -26.3F, 16.0F, 19.0F, 1.1F, NSW)
            .texOffs(75, 0).addBox(-16.0F, -4.25F, -16.2F, 32.0F, 33.85F, 1.0F, SWEU)
            .texOffs(141, 0).addBox(-16.0F, -37.75F, -16.2F, 32.0F, 33.5F, 1.0F, SWE)
            .texOffs(207, 0).addBox(-16.0F, -71.6F, -16.2F, 32.0F, 33.85F, 1.0F, NSWED)
            .texOffs(141, 59).addBox(-6.0F, 48.0F, -26.0F, 12.0F, 16.0F, 7.0F, WEDU)
            .texOffs(380, 94).addBox(-11.6F, 47.0F, -19.0F, 23.2F, 18.0F, 1.0F, CubeDeformation.NONE)
            .texOffs(422, 186).addBox(10.8F, 32.8F, -1.0F, 4.4F, 4.4F, 1.0F, CubeDeformation.NONE)
            .texOffs(243, 191).addBox(-15.2F, 32.8F, -1.0F, 4.4F, 4.4F, 1.0F, CubeDeformation.NONE)
            .texOffs(308, 168).addBox(-4.2F, -48.2F, -65.4F, 8.4F, 8.4F, 1.4F, NWEDU)
            .texOffs(97, 170).addBox(-4.2F, 21.8F, -65.4F, 8.4F, 8.4F, 1.4F, CubeDeformation.NONE)
            .texOffs(313, 156).addBox(9.4F, -49.4F, -8.4F, 1.6F, 10.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(233, 169).addBox(9.4F, -47.9F, -9.0F, 1.6F, 7.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(433, 186).addBox(9.4F, -46.4F, -9.6F, 1.6F, 4.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(318, 156).addBox(-11.0F, -49.4F, -8.4F, 1.6F, 10.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(238, 169).addBox(-11.0F, -47.9F, -9.0F, 1.6F, 7.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(286, 191).addBox(-11.0F, -46.4F, -9.6F, 1.6F, 4.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(323, 156).addBox(9.4F, -63.4F, -8.4F, 1.6F, 10.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(86, 171).addBox(9.4F, -61.9F, -9.0F, 1.6F, 7.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(291, 191).addBox(9.4F, -60.4F, -9.6F, 1.6F, 4.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(92, 159).addBox(-11.0F, -63.4F, -8.4F, 1.6F, 10.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(91, 171).addBox(-11.0F, -61.9F, -9.0F, 1.6F, 7.8F, 0.5F, CubeDeformation.NONE)
            .texOffs(296, 191).addBox(-11.0F, -60.4F, -9.6F, 1.6F, 4.8F, 0.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(97, 159).addBox(-6.0F, -5.3151F, 0.0F, 12.0F, 10.6301F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -22.5F, -44.0F, -2.2896F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(64, 208).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -15.6F, -56.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(70, 208).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -16.4F, -56.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(142, 179).addBox(-29.0F, -15.4F, -12.0F, 33.25F, 3.4F, 2.0F, NSWU)
            .texOffs(28, 180).addBox(4.25F, -15.4F, -12.0F, 33.5F, 3.4F, 2.0F, NSU)
            .texOffs(142, 185).addBox(37.75F, -15.4F, -12.0F, 33.25F, 3.4F, 2.0F, NSEU)
            .texOffs(213, 185).addBox(-29.0F, -15.4F, 10.0F, 33.25F, 3.4F, 2.0F, NSWU)
            .texOffs(438, 185).addBox(4.25F, -15.4F, 10.0F, 33.5F, 3.4F, 2.0F, NSU)
            .texOffs(0, 186).addBox(37.75F, -15.4F, 10.0F, 33.25F, 3.4F, 2.0F, NSEU)
            .texOffs(122, 157).addBox(-61.7F, -53.3F, -17.4F, 15.4F, 11.0F, 0.75F, CubeDeformation.NONE)
            .texOffs(155, 157).addBox(-61.7F, -53.3F, 16.6F, 15.4F, 11.0F, 0.75F, CubeDeformation.NONE)
            .texOffs(35, 117).addBox(-16.7F, -51.7F, -17.4F, 13.4F, 13.4F, 0.75F, CubeDeformation.NONE)
            .texOffs(381, 113).addBox(45.3F, -51.7F, -17.4F, 17.4F, 13.4F, 0.75F, NWEDU)
            .texOffs(120, 102).addBox(4.3F, -51.7F, 16.6F, 18.4F, 13.4F, 0.75F, CubeDeformation.NONE)
            .texOffs(0, 117).addBox(41.3F, -51.7F, 16.6F, 16.4F, 13.4F, 0.75F, CubeDeformation.NONE)
            .texOffs(477, 71).addBox(-28.0F, -36.0F, 16.9F, 12.0F, 19.0F, 0.3F, NSWEU)
            .texOffs(135, 82).addBox(-28.0F, -55.2F, 16.9F, 12.0F, 19.2F, 0.3F, NSWED)
            .texOffs(423, 166).addBox(-26.1F, -52.9F, 16.95F, 8.2F, 9.6F, 0.75F, CubeDeformation.NONE)
            .texOffs(329, 207).addBox(-24.4F, -57.6F, 16.9F, 4.8F, 2.0F, 1.0F, SWEDU)
            .texOffs(155, 201).addBox(36.4F, -32.2F, -17.35F, 3.2F, 3.2F, 0.45F, CubeDeformation.NONE)
            .texOffs(163, 201).addBox(41.4F, -32.2F, -17.35F, 3.2F, 3.2F, 0.45F, CubeDeformation.NONE)
            .texOffs(241, 207).addBox(-48.4F, -66.8F, -6.25F, 7.4F, 2.1F, 0.35F, NSWED)
            .texOffs(257, 207).addBox(-48.4F, -66.8F, 5.95F, 7.4F, 2.1F, 0.35F, CubeDeformation.NONE)
            .texOffs(273, 207).addBox(13.6F, -66.8F, -6.25F, 7.4F, 2.1F, 0.35F, NSWED)
            .texOffs(289, 207).addBox(13.6F, -66.8F, 5.95F, 7.4F, 2.1F, 0.35F, CubeDeformation.NONE)
            .texOffs(36, 208).addBox(-29.45F, -62.05F, -17.3F, 2.9F, 1.9F, 0.4F, CubeDeformation.NONE)
            .texOffs(43, 208).addBox(-29.45F, -62.05F, 16.9F, 2.9F, 1.9F, 0.4F, CubeDeformation.NONE)
            .texOffs(50, 208).addBox(66.55F, -19.05F, -17.3F, 2.9F, 1.9F, 0.4F, CubeDeformation.NONE)
            .texOffs(57, 208).addBox(66.55F, -19.05F, 16.9F, 2.9F, 1.9F, 0.4F, CubeDeformation.NONE)
            .texOffs(438, 191).addBox(-10.6F, -60.8F, 17.0F, 20.35F, 2.5F, 2.2F, SDU)
            .texOffs(0, 192).addBox(9.75F, -60.8F, 17.0F, 20.5F, 2.5F, 2.2F, SDU)
            .texOffs(46, 192).addBox(30.25F, -60.8F, 17.0F, 20.35F, 2.5F, 2.2F, SDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(132, 143).addBox(-16.45F, -6.9997F, 0.0F, 32.9F, 13.9995F, 0.0F, N), PartPose.offsetAndRotation(17.09F, -34.9998F, -46.45F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(0, 145).addBox(-16.45F, -6.9997F, 0.0F, 32.9F, 13.9995F, 0.0F, N), PartPose.offsetAndRotation(-17.09F, -34.9998F, -46.45F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(0, 197).addBox(-16.45F, -1.5002F, 0.0F, 32.9F, 3.0005F, 0.0F, N), PartPose.offsetAndRotation(17.09F, -43.4998F, -46.45F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(66, 197).addBox(-16.45F, -1.5002F, 0.0F, 32.9F, 3.0005F, 0.0F, N), PartPose.offsetAndRotation(-17.09F, -43.4998F, -46.45F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(141, 35).addBox(-17.0F, -12.0F, 0.0F, 34.0F, 24.0F, 0.0F, N), PartPose.offsetAndRotation(17.09F, -30.0F, -13.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(209, 35).addBox(-17.0F, -12.0F, 0.0F, 34.0F, 24.0F, 0.0F, N), PartPose.offsetAndRotation(-17.09F, -30.0F, -13.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(0, 37).addBox(-17.0F, -12.0F, 0.0F, 34.0F, 24.0F, 0.0F, N), PartPose.offsetAndRotation(17.09F, -30.0F, 21.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(277, 50).addBox(-17.0F, -12.0F, 0.0F, 34.0F, 24.0F, 0.0F, N), PartPose.offsetAndRotation(-17.09F, -30.0F, 21.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(345, 50).addBox(-16.3F, -12.0F, 0.0F, 32.6F, 24.0F, 0.0F, N), PartPose.offsetAndRotation(17.09F, -30.0F, 54.3F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(411, 50).addBox(-16.3F, -12.0F, 0.0F, 32.6F, 24.0F, 0.0F, N), PartPose.offsetAndRotation(-17.09F, -30.0F, 54.3F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(132, 197).addBox(-15.95F, -1.8F, 0.0F, 31.9F, 3.6F, 0.0F, N), PartPose.offsetAndRotation(17.1F, -57.6F, -46.95F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(196, 197).addBox(-15.95F, -1.8F, 0.0F, 31.9F, 3.6F, 0.0F, N), PartPose.offsetAndRotation(-17.1F, -57.6F, -46.95F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(244, 168).addBox(-8.0F, -5.0F, 0.0F, 16.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(5.0F, -45.0F, 72.52F, -3.1416F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(121, 169).addBox(-7.0F, -4.8F, 0.0F, 14.0F, 9.6F, 0.0F, N), PartPose.offsetAndRotation(17.42F, -47.8F, -54.0F, 3.1416F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(177, 169).addBox(-7.0F, -4.8F, 0.0F, 14.0F, 9.6F, 0.0F, N), PartPose.offsetAndRotation(-17.42F, -47.8F, -54.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(485, 154).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(17.42F, -45.0F, -10.0F, 3.1416F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(188, 157).addBox(-8.0F, -6.0F, 0.0F, 16.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(17.42F, -45.0F, 54.0F, 3.1416F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(245, 156).addBox(-8.5F, -6.0F, 0.0F, 17.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-17.42F, -45.0F, 13.5F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(32, 159).addBox(-7.5F, -6.0F, 0.0F, 15.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-17.42F, -45.0F, 49.5F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(397, 177).addBox(-3.4F, -4.1F, 0.0F, 6.8F, 8.2F, 0.0F, N), PartPose.offsetAndRotation(-17.77F, -48.1F, -22.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(435, 207).addBox(-2.1084F, -1.1913F, 0.0F, 3.9973F, 2.941F, 0.0F, N), PartPose.offsetAndRotation(-5.2F, -65.08F, -50.7F, 0.5363F, 0.9151F, 0.6435F));
        trim.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(443, 207).addBox(-2.1084F, -1.1913F, 0.0F, 3.9973F, 2.941F, 0.0F, N), PartPose.offsetAndRotation(5.2F, -65.08F, -50.7F, 2.6053F, 0.9151F, 2.4981F));
        trim.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(451, 207).addBox(-1.9096F, -1.0003F, 0.0F, 3.6436F, 2.2704F, 0.0F, N), PartPose.offsetAndRotation(-4.5F, -67.08F, -50.7F, 0.1002F, 0.8503F, 0.9043F));
        trim.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(459, 207).addBox(-1.734F, -1.0003F, 0.0F, 3.6436F, 2.2704F, 0.0F, N), PartPose.offsetAndRotation(4.5F, -67.08F, -50.7F, 0.1002F, -0.8503F, -0.9043F));
        trim.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(415, 197).addBox(-2.6583F, -1.6502F, 0.0F, 4.6042F, 3.3218F, 0.0F, N), PartPose.offsetAndRotation(-1.9F, -67.9F, -50.7F, -0.9057F, 0.0044F, -0.0491F));
        trim.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(125, 201).addBox(-1.9459F, -1.6502F, 0.0F, 4.6042F, 3.3218F, 0.0F, N), PartPose.offsetAndRotation(1.9F, -67.9F, -50.7F, -0.9057F, -0.0044F, 0.0491F));
        trim.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(490, 196).addBox(-4.4235F, -1.6099F, 0.0F, 8.8462F, 3.2797F, 0.0F, N), PartPose.offsetAndRotation(-6.1F, -65.41F, -45.0F, 0.5403F, 1.5443F, 0.5404F));
        trim.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(490, 200).addBox(-4.4235F, -1.6099F, 0.0F, 8.8462F, 3.2797F, 0.0F, N), PartPose.offsetAndRotation(6.1F, -65.41F, -45.0F, 2.6013F, 1.5443F, 2.6012F));
        trim.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(169, 205).addBox(-4.4077F, -1.172F, 0.0F, 8.8146F, 2.3761F, 0.0F, N), PartPose.offsetAndRotation(-5.4F, -67.96F, -45.0F, 0.1586F, 1.5413F, 0.7987F));
        trim.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(187, 205).addBox(-4.4069F, -1.172F, 0.0F, 8.8146F, 2.3761F, 0.0F, N), PartPose.offsetAndRotation(5.4F, -67.96F, -45.0F, 0.1586F, -1.5413F, -0.7987F));
        trim.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(358, 192).addBox(-4.4534F, -2.4515F, 0.0F, 8.9045F, 4.803F, 0.0F, N), PartPose.offsetAndRotation(-2.35F, -69.0F, -45.0F, -0.7529F, 1.539F, 0.7751F));
        trim.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(376, 192).addBox(-4.4511F, -2.4515F, 0.0F, 8.9045F, 4.803F, 0.0F, N), PartPose.offsetAndRotation(2.35F, -69.0F, -45.0F, -0.7529F, -1.539F, -0.7751F));
        trim.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(171, 201).addBox(-1.7139F, -1.4135F, 0.0F, 3.5178F, 3.1756F, 0.0F, N), PartPose.offsetAndRotation(-5.7F, -65.26F, -39.3F, -2.5648F, 1.1282F, -2.5176F));
        trim.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(179, 201).addBox(-1.7139F, -1.4135F, 0.0F, 3.5178F, 3.1756F, 0.0F, N), PartPose.offsetAndRotation(5.7F, -65.26F, -39.3F, -0.5768F, 1.1282F, -0.624F));
        trim.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(8, 208).addBox(-1.5277F, -1.0887F, 0.0F, 3.1444F, 2.3543F, 0.0F, N), PartPose.offsetAndRotation(-5.0F, -67.56F, -39.3F, -2.9686F, 1.0739F, -2.2506F));
        trim.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(15, 208).addBox(-1.6167F, -1.0887F, 0.0F, 3.1444F, 2.3543F, 0.0F, N), PartPose.offsetAndRotation(5.0F, -67.56F, -39.3F, -2.9686F, -1.0739F, 2.2506F));
        trim.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(395, 207).addBox(-2.1773F, -1.436F, 0.0F, 4.8041F, 2.8808F, 0.0F, N), PartPose.offsetAndRotation(-2.15F, -68.5F, -39.3F, 2.0101F, 0.0019F, 3.096F));
        trim.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(405, 207).addBox(-2.6269F, -1.436F, 0.0F, 4.8041F, 2.8808F, 0.0F, N), PartPose.offsetAndRotation(2.15F, -68.5F, -39.3F, 2.0101F, -0.0019F, -3.096F));
        trim.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(127, 205).addBox(-5.2F, -1.28F, 0.0F, 10.4F, 2.56F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -65.08F, -38.0F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(467, 207).addBox(-2.1084F, -1.1913F, 0.0F, 3.9973F, 2.941F, 0.0F, N), PartPose.offsetAndRotation(-5.2F, -65.08F, 11.3F, 0.5363F, 0.9151F, 0.6435F));
        trim.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(475, 207).addBox(-2.1084F, -1.1913F, 0.0F, 3.9973F, 2.941F, 0.0F, N), PartPose.offsetAndRotation(5.2F, -65.08F, 11.3F, 2.6053F, 0.9151F, 2.4981F));
        trim.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(483, 207).addBox(-1.9096F, -1.0003F, 0.0F, 3.6436F, 2.2704F, 0.0F, N), PartPose.offsetAndRotation(-4.5F, -67.08F, 11.3F, 0.1002F, 0.8503F, 0.9043F));
        trim.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(491, 207).addBox(-1.734F, -1.0003F, 0.0F, 3.6436F, 2.2704F, 0.0F, N), PartPose.offsetAndRotation(4.5F, -67.08F, 11.3F, 0.1002F, -0.8503F, -0.9043F));
        trim.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(135, 201).addBox(-2.6583F, -1.6502F, 0.0F, 4.6042F, 3.3218F, 0.0F, N), PartPose.offsetAndRotation(-1.9F, -67.9F, 11.3F, -0.9057F, 0.0044F, -0.0491F));
        trim.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(145, 201).addBox(-1.9459F, -1.6502F, 0.0F, 4.6042F, 3.3218F, 0.0F, N), PartPose.offsetAndRotation(1.9F, -67.9F, 11.3F, -0.9057F, -0.0044F, 0.0491F));
        trim.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(89, 201).addBox(-4.4235F, -1.6099F, 0.0F, 8.8462F, 3.2797F, 0.0F, N), PartPose.offsetAndRotation(-6.1F, -65.41F, 17.0F, 0.5403F, 1.5443F, 0.5404F));
        trim.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(107, 201).addBox(-4.4235F, -1.6099F, 0.0F, 8.8462F, 3.2797F, 0.0F, N), PartPose.offsetAndRotation(6.1F, -65.41F, 17.0F, 2.6013F, 1.5443F, 2.6012F));
        trim.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(205, 207).addBox(-4.4077F, -1.172F, 0.0F, 8.8146F, 2.3761F, 0.0F, N), PartPose.offsetAndRotation(-5.4F, -67.96F, 17.0F, 0.1586F, 1.5413F, 0.7987F));
        trim.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(223, 207).addBox(-4.4069F, -1.172F, 0.0F, 8.8146F, 2.3761F, 0.0F, N), PartPose.offsetAndRotation(5.4F, -67.96F, 17.0F, 0.1586F, -1.5413F, -0.7987F));
        trim.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(394, 192).addBox(-4.4534F, -2.4515F, 0.0F, 8.9045F, 4.803F, 0.0F, N), PartPose.offsetAndRotation(-2.35F, -69.0F, 17.0F, -0.7529F, 1.539F, 0.7751F));
        trim.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(412, 192).addBox(-4.4511F, -2.4515F, 0.0F, 8.9045F, 4.803F, 0.0F, N), PartPose.offsetAndRotation(2.35F, -69.0F, 17.0F, -0.7529F, -1.539F, -0.7751F));
        trim.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(187, 201).addBox(-1.7139F, -1.4135F, 0.0F, 3.5178F, 3.1756F, 0.0F, N), PartPose.offsetAndRotation(-5.7F, -65.26F, 22.7F, -2.5648F, 1.1282F, -2.5176F));
        trim.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(195, 201).addBox(-1.7139F, -1.4135F, 0.0F, 3.5178F, 3.1756F, 0.0F, N), PartPose.offsetAndRotation(5.7F, -65.26F, 22.7F, -0.5768F, 1.1282F, -0.624F));
        trim.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(22, 208).addBox(-1.5277F, -1.0887F, 0.0F, 3.1444F, 2.3543F, 0.0F, N), PartPose.offsetAndRotation(-5.0F, -67.56F, 22.7F, -2.9686F, 1.0739F, -2.2506F));
        trim.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(29, 208).addBox(-1.6167F, -1.0887F, 0.0F, 3.1444F, 2.3543F, 0.0F, N), PartPose.offsetAndRotation(5.0F, -67.56F, 22.7F, -2.9686F, -1.0739F, 2.2506F));
        trim.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(415, 207).addBox(-2.1773F, -1.436F, 0.0F, 4.8041F, 2.8808F, 0.0F, N), PartPose.offsetAndRotation(-2.15F, -68.5F, 22.7F, 2.0101F, 0.0019F, 3.096F));
        trim.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(425, 207).addBox(-2.6269F, -1.436F, 0.0F, 4.8041F, 2.8808F, 0.0F, N), PartPose.offsetAndRotation(2.15F, -68.5F, 22.7F, 2.0101F, -0.0019F, -3.096F));
        trim.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(148, 205).addBox(-5.2F, -1.28F, 0.0F, 10.4F, 2.56F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -65.08F, 24.0F, 3.1416F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(346, 177).addBox(-3.8F, -3.8F, -0.4F, 7.6F, 7.6F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -66.0F, 44.0F, -1.6581F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(363, 177).addBox(-3.8F, -3.8F, -0.4F, 7.6F, 7.6F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -66.0F, -26.0F, -1.6581F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(141, 234).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-8.0F, -67.0F, 34.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(152, 208).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-8.0F, -66.8F, 34.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(157, 208).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-8.0F, -67.5F, 34.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(177, 234).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(8.0F, -63.8F, 58.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(181, 234).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(8.0F, -67.0F, 58.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(162, 208).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(8.0F, -66.8F, 58.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(167, 208).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(8.0F, -67.5F, 58.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(71, 186).addBox(-17.0F, -2.5224F, 0.0F, 34.0F, 5.0448F, 0.0F, N), PartPose.offsetAndRotation(19.35F, -59.6F, 16.0F, -1.811F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(182, 208).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(12.1F, -7.0F, 44.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(187, 208).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-12.1F, -7.0F, 44.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(192, 208).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(12.1F, -7.0F, 58.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(197, 208).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-12.1F, -7.0F, 58.0F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(117, 179).addBox(-1.9731F, -2.95F, -8.9F, 3.9462F, 5.9F, 0.2F, NSWDU), PartPose.offsetAndRotation(13.95F, -7.0F, 44.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(117, 179).addBox(-1.9731F, -2.95F, -8.9F, 3.9462F, 5.9F, 0.2F, NSD), PartPose.offsetAndRotation(13.95F, -7.0F, 44.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(117, 179).addBox(-1.9731F, -2.95F, -8.9F, 3.9462F, 5.9F, 0.2F, NS), PartPose.offsetAndRotation(13.95F, -7.0F, 44.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(117, 179).addBox(-1.9731F, -2.95F, -8.9F, 3.9462F, 5.9F, 0.2F, NS), PartPose.offsetAndRotation(13.95F, -7.0F, 44.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(117, 179).addBox(-1.9731F, -2.95F, -8.9F, 3.9462F, 5.9F, 0.2F, NS), PartPose.offsetAndRotation(13.95F, -7.0F, 44.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(117, 179).addBox(-1.9731F, -2.95F, -8.9F, 3.9462F, 5.9F, 0.2F, NS), PartPose.offsetAndRotation(13.95F, -7.0F, 44.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(117, 179).addBox(-1.9731F, -2.95F, -8.9F, 3.9462F, 5.9F, 0.2F, NSD), PartPose.offsetAndRotation(13.95F, -7.0F, 44.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(117, 179).addBox(-1.9731F, -2.95F, -8.9F, 3.9462F, 5.9F, 0.2F, NSEDU), PartPose.offsetAndRotation(13.95F, -7.0F, 44.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(117, 179).addBox(-1.9731F, -2.95F, -8.9F, 3.9462F, 5.9F, 0.2F, NSWDU), PartPose.offsetAndRotation(-13.95F, -7.0F, 44.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(117, 179).addBox(-1.9731F, -2.95F, -8.9F, 3.9462F, 5.9F, 0.2F, NSU), PartPose.offsetAndRotation(-13.95F, -7.0F, 44.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(117, 179).addBox(-1.9731F, -2.95F, -8.9F, 3.9462F, 5.9F, 0.2F, NS), PartPose.offsetAndRotation(-13.95F, -7.0F, 44.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(117, 179).addBox(-1.9731F, -2.95F, -8.9F, 3.9462F, 5.9F, 0.2F, NS), PartPose.offsetAndRotation(-13.95F, -7.0F, 44.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(117, 179).addBox(-1.9731F, -2.95F, -8.9F, 3.9462F, 5.9F, 0.2F, NS), PartPose.offsetAndRotation(-13.95F, -7.0F, 44.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(117, 179).addBox(-1.9731F, -2.95F, -8.9F, 3.9462F, 5.9F, 0.2F, NS), PartPose.offsetAndRotation(-13.95F, -7.0F, 44.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(117, 179).addBox(-1.9731F, -2.95F, -8.9F, 3.9462F, 5.9F, 0.2F, NSU), PartPose.offsetAndRotation(-13.95F, -7.0F, 44.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(117, 179).addBox(-1.9731F, -2.95F, -8.9F, 3.9462F, 5.9F, 0.2F, NSEDU), PartPose.offsetAndRotation(-13.95F, -7.0F, 44.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(117, 179).addBox(-1.9731F, -2.95F, -8.9F, 3.9462F, 5.9F, 0.2F, NSWDU), PartPose.offsetAndRotation(13.95F, -7.0F, 58.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(117, 179).addBox(-1.9731F, -2.95F, -8.9F, 3.9462F, 5.9F, 0.2F, NSD), PartPose.offsetAndRotation(13.95F, -7.0F, 58.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(117, 179).addBox(-1.9731F, -2.95F, -8.9F, 3.9462F, 5.9F, 0.2F, NS), PartPose.offsetAndRotation(13.95F, -7.0F, 58.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(117, 179).addBox(-1.9731F, -2.95F, -8.9F, 3.9462F, 5.9F, 0.2F, S), PartPose.offsetAndRotation(13.95F, -7.0F, 58.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(117, 179).addBox(-1.9731F, -2.95F, -8.9F, 3.9462F, 5.9F, 0.2F, NS), PartPose.offsetAndRotation(13.95F, -7.0F, 58.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(117, 179).addBox(-1.9731F, -2.95F, -8.9F, 3.9462F, 5.9F, 0.2F, NS), PartPose.offsetAndRotation(13.95F, -7.0F, 58.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(117, 179).addBox(-1.9731F, -2.95F, -8.9F, 3.9462F, 5.9F, 0.2F, NSD), PartPose.offsetAndRotation(13.95F, -7.0F, 58.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(117, 179).addBox(-1.9731F, -2.95F, -8.9F, 3.9462F, 5.9F, 0.2F, NSEDU), PartPose.offsetAndRotation(13.95F, -7.0F, 58.0F, -3.1416F, -0.0436F, 1.5708F));
        trim.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(117, 179).addBox(-1.9731F, -2.95F, -8.9F, 3.9462F, 5.9F, 0.2F, NSWDU), PartPose.offsetAndRotation(-13.95F, -7.0F, 58.0F, 0.0F, -0.0436F, -1.5708F));
        trim.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(117, 179).addBox(-1.9731F, -2.95F, -8.9F, 3.9462F, 5.9F, 0.2F, NSU), PartPose.offsetAndRotation(-13.95F, -7.0F, 58.0F, 0.0F, -0.48F, -1.5708F));
        trim.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(117, 179).addBox(-1.9731F, -2.95F, -8.9F, 3.9462F, 5.9F, 0.2F, NS), PartPose.offsetAndRotation(-13.95F, -7.0F, 58.0F, 0.0F, -0.9163F, -1.5708F));
        trim.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(117, 179).addBox(-1.9731F, -2.95F, -8.9F, 3.9462F, 5.9F, 0.2F, NS), PartPose.offsetAndRotation(-13.95F, -7.0F, 58.0F, 0.0F, -1.3526F, -1.5708F));
        trim.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(117, 179).addBox(-1.9731F, -2.95F, -8.9F, 3.9462F, 5.9F, 0.2F, NS), PartPose.offsetAndRotation(-13.95F, -7.0F, 58.0F, -3.1416F, -1.3526F, 1.5708F));
        trim.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(117, 179).addBox(-1.9731F, -2.95F, -8.9F, 3.9462F, 5.9F, 0.2F, NS), PartPose.offsetAndRotation(-13.95F, -7.0F, 58.0F, -3.1416F, -0.9163F, 1.5708F));
        trim.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(117, 179).addBox(-1.9731F, -2.95F, -8.9F, 3.9462F, 5.9F, 0.2F, NSU), PartPose.offsetAndRotation(-13.95F, -7.0F, 58.0F, -3.1416F, -0.48F, 1.5708F));
        trim.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(117, 179).addBox(-1.9731F, -2.95F, -8.9F, 3.9462F, 5.9F, 0.2F, NSEDU), PartPose.offsetAndRotation(-13.95F, -7.0F, 58.0F, -3.1416F, -0.0436F, 1.5708F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(508, 196).addBox(-18.0F, -31.0F, -26.6F, 0.7F, 2.4F, 1.2F, NSWDU)
            .texOffs(147, 208).addBox(-18.2F, -29.6F, -26.5F, 0.3F, 0.6F, 1.9F, NSWDU)
            .texOffs(506, 232).addBox(-18.6F, -26.1F, -15.5F, 1.7F, 1.0F, 1.0F, CubeDeformation.NONE)
            .texOffs(0, 233).addBox(-18.6F, -36.1F, -15.5F, 1.7F, 1.0F, 1.0F, CubeDeformation.NONE)
            .texOffs(510, 103).addBox(16.92F, -25.0F, -27.0F, 0.35F, 7.4F, 0.4F, CubeDeformation.NONE)
            .texOffs(510, 111).addBox(16.92F, -25.0F, -8.4F, 0.35F, 7.4F, 0.4F, NSEDU)
            .texOffs(510, 119).addBox(-17.32F, -25.0F, -10.0F, 0.35F, 7.4F, 0.4F, CubeDeformation.NONE)
            .texOffs(510, 127).addBox(-17.32F, -25.0F, 5.6F, 0.35F, 7.4F, 0.4F, CubeDeformation.NONE)
            .texOffs(510, 135).addBox(-17.32F, -25.0F, 12.0F, 0.35F, 7.4F, 0.4F, CubeDeformation.NONE)
            .texOffs(510, 143).addBox(-17.32F, -25.0F, 27.6F, 0.35F, 7.4F, 0.4F, CubeDeformation.NONE)
            .texOffs(94, 229).addBox(-4.4F, -66.8F, -52.0F, 8.8F, 1.04F, 0.0F, N)
            .texOffs(203, 236).addBox(-3.0F, -67.0F, -52.0F, 6.0F, 0.2F, 0.0F, N)
            .texOffs(130, 230).addBox(-4.4F, -66.8F, 10.0F, 8.8F, 1.04F, 0.0F, N)
            .texOffs(215, 236).addBox(-3.0F, -67.0F, 10.0F, 6.0F, 0.2F, 0.0F, N)
            .texOffs(475, 226).addBox(0.0F, -14.4F, 74.9F, 16.4F, 1.2F, 0.3F, SEDU)
            .texOffs(40, 227).addBox(-16.4F, -14.4F, 74.9F, 16.4F, 1.2F, 0.3F, SWDU)
            .texOffs(244, 230).addBox(-12.6F, -20.74F, 73.26F, 5.6F, 0.68F, 0.68F, NSDU)
            .texOffs(257, 230).addBox(-12.6F, -24.96F, 73.26F, 5.6F, 0.68F, 0.68F, SDU)
            .texOffs(270, 230).addBox(-12.6F, -29.18F, 73.26F, 5.6F, 0.68F, 0.68F, SDU)
            .texOffs(283, 230).addBox(-12.6F, -33.4F, 73.26F, 5.6F, 0.68F, 0.68F, NSDU)
            .texOffs(296, 230).addBox(-12.6F, -37.62F, 73.26F, 5.6F, 0.68F, 0.68F, NSDU)
            .texOffs(309, 230).addBox(-12.6F, -41.84F, 73.26F, 5.6F, 0.68F, 0.68F, NSDU)
            .texOffs(322, 230).addBox(-12.6F, -46.06F, 73.26F, 5.6F, 0.68F, 0.68F, NSDU)
            .texOffs(335, 230).addBox(-12.6F, -50.28F, 73.26F, 5.6F, 0.68F, 0.68F, NSDU)
            .texOffs(348, 230).addBox(-12.6F, -54.5F, 73.26F, 5.6F, 0.68F, 0.68F, NSDU)
            .texOffs(361, 230).addBox(-12.6F, -58.72F, 73.26F, 5.6F, 0.68F, 0.68F, NSDU)
            .texOffs(6, 233).addBox(11.85F, -61.35F, 71.9F, 2.3F, 1.4F, 0.4F, SWEDU)
            .texOffs(12, 233).addBox(1.25F, -61.35F, 71.9F, 2.3F, 1.4F, 0.4F, SWEDU)
            .texOffs(18, 233).addBox(-1.15F, -61.35F, 71.9F, 2.3F, 1.4F, 0.4F, SWEDU)
            .texOffs(24, 233).addBox(-3.55F, -61.35F, 71.9F, 2.3F, 1.4F, 0.4F, SWEDU), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(446, 232).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, -1.2566F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(452, 232).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, -0.6283F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(458, 232).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, 0.0F, 0.0F, 1.5708F));
    }

    private static void trim2(PartDefinition root) {
        PartDefinition trim_detail = root.getChild("trim").getChild("detail");
        trim_detail.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(464, 232).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, 0.6283F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(470, 232).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, 1.2566F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(476, 232).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, 1.885F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(482, 232).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, 2.5133F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(488, 232).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, 3.1416F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(494, 232).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, -2.5133F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(500, 232).addBox(-1.15F, -1.0F, -0.3249F, 2.3F, 1.0F, 0.6498F, D), PartPose.offsetAndRotation(0.0F, -16.95F, -56.0F, -1.885F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(292, 210).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, -1.5708F, 0.3142F, 0.0F));
        trim_detail.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(296, 210).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, -1.5708F, 0.9425F, 0.0F));
        trim_detail.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(300, 210).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, -1.5708F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(304, 210).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, 1.5708F, 0.9425F, 3.1416F));
        trim_detail.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(308, 210).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, 1.5708F, 0.3142F, 3.1416F));
        trim_detail.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(312, 210).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, 1.5708F, -0.3142F, -3.1416F));
        trim_detail.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(316, 210).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, 1.5708F, -0.9425F, -3.1416F));
        trim_detail.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(320, 210).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, -1.5708F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(324, 210).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, -1.5708F, -0.9425F, 0.0F));
        trim_detail.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(328, 210).addBox(-0.4549F, -1.4F, -0.4F, 0.9098F, 1.4F, 0.8F, D), PartPose.offsetAndRotation(0.0F, -16.0F, -56.0F, -1.5708F, -0.3142F, 0.0F));
        trim_detail.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(0, 213).addBox(-66.5F, -0.3F, -0.3F, 133.0F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(16.4F, -63.3F, 4.5F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(0, 215).addBox(-66.5F, -0.3F, -0.3F, 133.0F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-16.4F, -63.3F, 4.5F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(420, 228).addBox(-5.0F, -0.35F, -0.35F, 10.0F, 0.7F, 0.7F, SWEDU), PartPose.offsetAndRotation(-18.4F, -30.6F, -15.0F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(469, 235).addBox(-27.0F, -18.0F, -17.27F, 19.0F, 0.4F, 0.35F, NWEDU)
            .texOffs(0, 236).addBox(-27.0F, -25.0F, -17.27F, 19.0F, 0.4F, 0.35F, CubeDeformation.NONE)
            .texOffs(64, 233).addBox(-18.5F, -19.8F, -17.22F, 2.0F, 1.2F, 0.45F, NWEDU)
            .texOffs(39, 236).addBox(-10.0F, -18.0F, 16.97F, 16.0F, 0.4F, 0.35F, SWEDU)
            .texOffs(72, 236).addBox(-10.0F, -25.0F, 16.97F, 16.0F, 0.4F, 0.35F, SWEDU)
            .texOffs(69, 233).addBox(-3.0F, -19.8F, 17.02F, 2.0F, 1.2F, 0.45F, CubeDeformation.NONE)
            .texOffs(105, 236).addBox(12.0F, -18.0F, 16.97F, 16.0F, 0.4F, 0.35F, CubeDeformation.NONE)
            .texOffs(138, 236).addBox(12.0F, -25.0F, 16.97F, 16.0F, 0.4F, 0.35F, CubeDeformation.NONE)
            .texOffs(74, 233).addBox(19.0F, -19.8F, 17.02F, 2.0F, 1.2F, 0.45F, SWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(442, 228).addBox(-5.2F, -0.72F, 0.0F, 10.4F, 1.44F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -67.08F, -38.0F, 3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(171, 236).addBox(-3.8F, -0.1333F, 0.0F, 7.6F, 0.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -67.8667F, -38.0F, 3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(463, 228).addBox(-5.2F, -0.72F, 0.0F, 10.4F, 1.44F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -67.08F, 24.0F, 3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(187, 236).addBox(-3.8F, -0.1333F, 0.0F, 7.6F, 0.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -67.8667F, 24.0F, 3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(496, 230).addBox(-1.6F, -0.75F, -0.3107F, 3.2F, 0.75F, 0.6213F, D), PartPose.offsetAndRotation(-8.0F, -65.4F, 34.0F, -1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(504, 230).addBox(-1.6F, -0.75F, -0.3107F, 3.2F, 0.75F, 0.6213F, D), PartPose.offsetAndRotation(-8.0F, -65.4F, 34.0F, -0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(0, 231).addBox(-1.6F, -0.75F, -0.3107F, 3.2F, 0.75F, 0.6213F, D), PartPose.offsetAndRotation(-8.0F, -65.4F, 34.0F, 0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(8, 231).addBox(-1.6F, -0.75F, -0.3107F, 3.2F, 0.75F, 0.6213F, D), PartPose.offsetAndRotation(-8.0F, -65.4F, 34.0F, 1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(16, 231).addBox(-1.6F, -0.75F, -0.3107F, 3.2F, 0.75F, 0.6213F, D), PartPose.offsetAndRotation(-8.0F, -65.4F, 34.0F, 1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(24, 231).addBox(-1.6F, -0.75F, -0.3107F, 3.2F, 0.75F, 0.6213F, D), PartPose.offsetAndRotation(-8.0F, -65.4F, 34.0F, 2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(32, 231).addBox(-1.6F, -0.75F, -0.3107F, 3.2F, 0.75F, 0.6213F, D), PartPose.offsetAndRotation(-8.0F, -65.4F, 34.0F, -2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(40, 231).addBox(-1.6F, -0.75F, -0.3107F, 3.2F, 0.75F, 0.6213F, D), PartPose.offsetAndRotation(-8.0F, -65.4F, 34.0F, -1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(145, 234).addBox(-0.4971F, -1.2F, -0.35F, 0.9941F, 1.2F, 0.7F, D), PartPose.offsetAndRotation(-8.0F, -67.15F, 34.0F, -1.5708F, 0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(149, 234).addBox(-0.4971F, -1.2F, -0.35F, 0.9941F, 1.2F, 0.7F, D), PartPose.offsetAndRotation(-8.0F, -67.15F, 34.0F, -1.5708F, 1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(153, 234).addBox(-0.4971F, -1.2F, -0.35F, 0.9941F, 1.2F, 0.7F, D), PartPose.offsetAndRotation(-8.0F, -67.15F, 34.0F, 1.5708F, 1.1781F, 3.1416F));
        trim_detail.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(157, 234).addBox(-0.4971F, -1.2F, -0.35F, 0.9941F, 1.2F, 0.7F, D), PartPose.offsetAndRotation(-8.0F, -67.15F, 34.0F, 1.5708F, 0.3927F, 3.1416F));
        trim_detail.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(161, 234).addBox(-0.4971F, -1.2F, -0.35F, 0.9941F, 1.2F, 0.7F, D), PartPose.offsetAndRotation(-8.0F, -67.15F, 34.0F, 1.5708F, -0.3927F, -3.1416F));
        trim_detail.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(165, 234).addBox(-0.4971F, -1.2F, -0.35F, 0.9941F, 1.2F, 0.7F, D), PartPose.offsetAndRotation(-8.0F, -67.15F, 34.0F, 1.5708F, -1.1781F, -3.1416F));
        trim_detail.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(169, 234).addBox(-0.4971F, -1.2F, -0.35F, 0.9941F, 1.2F, 0.7F, D), PartPose.offsetAndRotation(-8.0F, -67.15F, 34.0F, -1.5708F, -1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(173, 234).addBox(-0.4971F, -1.2F, -0.35F, 0.9941F, 1.2F, 0.7F, D), PartPose.offsetAndRotation(-8.0F, -67.15F, 34.0F, -1.5708F, -0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(48, 231).addBox(-1.6F, -0.75F, -0.3107F, 3.2F, 0.75F, 0.6213F, D), PartPose.offsetAndRotation(8.0F, -65.4F, 58.0F, -1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(56, 231).addBox(-1.6F, -0.75F, -0.3107F, 3.2F, 0.75F, 0.6213F, D), PartPose.offsetAndRotation(8.0F, -65.4F, 58.0F, -0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(64, 231).addBox(-1.6F, -0.75F, -0.3107F, 3.2F, 0.75F, 0.6213F, D), PartPose.offsetAndRotation(8.0F, -65.4F, 58.0F, 0.3927F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(72, 231).addBox(-1.6F, -0.75F, -0.3107F, 3.2F, 0.75F, 0.6213F, D), PartPose.offsetAndRotation(8.0F, -65.4F, 58.0F, 1.1781F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(80, 231).addBox(-1.6F, -0.75F, -0.3107F, 3.2F, 0.75F, 0.6213F, D), PartPose.offsetAndRotation(8.0F, -65.4F, 58.0F, 1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(88, 231).addBox(-1.6F, -0.75F, -0.3107F, 3.2F, 0.75F, 0.6213F, D), PartPose.offsetAndRotation(8.0F, -65.4F, 58.0F, 2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(96, 231).addBox(-1.6F, -0.75F, -0.3107F, 3.2F, 0.75F, 0.6213F, D), PartPose.offsetAndRotation(8.0F, -65.4F, 58.0F, -2.7489F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(104, 231).addBox(-1.6F, -0.75F, -0.3107F, 3.2F, 0.75F, 0.6213F, D), PartPose.offsetAndRotation(8.0F, -65.4F, 58.0F, -1.9635F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(185, 234).addBox(-0.4971F, -1.2F, -0.35F, 0.9941F, 1.2F, 0.7F, D), PartPose.offsetAndRotation(8.0F, -67.15F, 58.0F, -1.5708F, 0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(189, 234).addBox(-0.4971F, -1.2F, -0.35F, 0.9941F, 1.2F, 0.7F, D), PartPose.offsetAndRotation(8.0F, -67.15F, 58.0F, -1.5708F, 1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(193, 234).addBox(-0.4971F, -1.2F, -0.35F, 0.9941F, 1.2F, 0.7F, D), PartPose.offsetAndRotation(8.0F, -67.15F, 58.0F, 1.5708F, 1.1781F, 3.1416F));
        trim_detail.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(197, 234).addBox(-0.4971F, -1.2F, -0.35F, 0.9941F, 1.2F, 0.7F, D), PartPose.offsetAndRotation(8.0F, -67.15F, 58.0F, 1.5708F, 0.3927F, 3.1416F));
        trim_detail.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(201, 234).addBox(-0.4971F, -1.2F, -0.35F, 0.9941F, 1.2F, 0.7F, D), PartPose.offsetAndRotation(8.0F, -67.15F, 58.0F, 1.5708F, -0.3927F, -3.1416F));
        trim_detail.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(205, 234).addBox(-0.4971F, -1.2F, -0.35F, 0.9941F, 1.2F, 0.7F, D), PartPose.offsetAndRotation(8.0F, -67.15F, 58.0F, 1.5708F, -1.1781F, -3.1416F));
        trim_detail.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(209, 234).addBox(-0.4971F, -1.2F, -0.35F, 0.9941F, 1.2F, 0.7F, D), PartPose.offsetAndRotation(8.0F, -67.15F, 58.0F, -1.5708F, -1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(213, 234).addBox(-0.4971F, -1.2F, -0.35F, 0.9941F, 1.2F, 0.7F, D), PartPose.offsetAndRotation(8.0F, -67.15F, 58.0F, -1.5708F, -0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(71, 0).addBox(21.4F, -33.4F, -59.5F, 0.8F, 34.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(441, 222).addBox(-12.1F, -0.98F, -0.4059F, 24.2F, 0.98F, 0.8119F, D), PartPose.offsetAndRotation(0.0F, -7.0F, 44.0F, -2.7489F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(0, 223).addBox(-12.1F, -0.98F, -0.4059F, 24.2F, 0.98F, 0.8119F, D), PartPose.offsetAndRotation(0.0F, -7.0F, 44.0F, -1.9635F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(51, 223).addBox(-12.1F, -0.98F, -0.4059F, 24.2F, 0.98F, 0.8119F, D), PartPose.offsetAndRotation(0.0F, -7.0F, 44.0F, -1.1781F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(102, 223).addBox(-12.1F, -0.98F, -0.4059F, 24.2F, 0.98F, 0.8119F, D), PartPose.offsetAndRotation(0.0F, -7.0F, 44.0F, -0.3927F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(153, 224).addBox(-12.1F, -0.98F, -0.4059F, 24.2F, 0.98F, 0.8119F, D), PartPose.offsetAndRotation(0.0F, -7.0F, 44.0F, 0.3927F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(204, 224).addBox(-12.1F, -0.98F, -0.4059F, 24.2F, 0.98F, 0.8119F, D), PartPose.offsetAndRotation(0.0F, -7.0F, 44.0F, 1.1781F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(255, 224).addBox(-12.1F, -0.98F, -0.4059F, 24.2F, 0.98F, 0.8119F, D), PartPose.offsetAndRotation(0.0F, -7.0F, 44.0F, 1.9635F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(306, 224).addBox(-12.1F, -0.98F, -0.4059F, 24.2F, 0.98F, 0.8119F, D), PartPose.offsetAndRotation(0.0F, -7.0F, 44.0F, 2.7489F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(357, 224).addBox(-12.1F, -0.98F, -0.4059F, 24.2F, 0.98F, 0.8119F, D), PartPose.offsetAndRotation(0.0F, -7.0F, 58.0F, -2.7489F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(408, 224).addBox(-12.1F, -0.98F, -0.4059F, 24.2F, 0.98F, 0.8119F, D), PartPose.offsetAndRotation(0.0F, -7.0F, 58.0F, -1.9635F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(459, 224).addBox(-12.1F, -0.98F, -0.4059F, 24.2F, 0.98F, 0.8119F, D), PartPose.offsetAndRotation(0.0F, -7.0F, 58.0F, -1.1781F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(0, 225).addBox(-12.1F, -0.98F, -0.4059F, 24.2F, 0.98F, 0.8119F, D), PartPose.offsetAndRotation(0.0F, -7.0F, 58.0F, -0.3927F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(51, 225).addBox(-12.1F, -0.98F, -0.4059F, 24.2F, 0.98F, 0.8119F, D), PartPose.offsetAndRotation(0.0F, -7.0F, 58.0F, 0.3927F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(102, 225).addBox(-12.1F, -0.98F, -0.4059F, 24.2F, 0.98F, 0.8119F, D), PartPose.offsetAndRotation(0.0F, -7.0F, 58.0F, 1.1781F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(153, 226).addBox(-12.1F, -0.98F, -0.4059F, 24.2F, 0.98F, 0.8119F, D), PartPose.offsetAndRotation(0.0F, -7.0F, 58.0F, 1.9635F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(204, 226).addBox(-12.1F, -0.98F, -0.4059F, 24.2F, 0.98F, 0.8119F, D), PartPose.offsetAndRotation(0.0F, -7.0F, 58.0F, 2.7489F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(112, 232).addBox(-1.3194F, -9.1F, -0.6F, 2.6389F, 0.65F, 1.2F, NSWDU), PartPose.offsetAndRotation(16.8F, -7.0F, 44.0F, 1.5708F, -0.2749F, -1.5708F));
        trim_detail.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(120, 232).addBox(-1.3194F, -9.1F, -0.6F, 2.6389F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(16.8F, -7.0F, 44.0F, 1.5708F, -0.5629F, -1.5708F));
        trim_detail.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(128, 232).addBox(-1.3194F, -9.1F, -0.6F, 2.6389F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(16.8F, -7.0F, 44.0F, 1.5708F, -0.8508F, -1.5708F));
        trim_detail.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(136, 232).addBox(-1.3194F, -9.1F, -0.6F, 2.6389F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(16.8F, -7.0F, 44.0F, 1.5708F, -1.1388F, -1.5708F));
        trim_detail.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(144, 232).addBox(-1.3194F, -9.1F, -0.6F, 2.6389F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(16.8F, -7.0F, 44.0F, 1.5708F, -1.4268F, -1.5708F));
        trim_detail.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(152, 232).addBox(-1.3194F, -9.1F, -0.6F, 2.6389F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(16.8F, -7.0F, 44.0F, -1.5708F, -1.4268F, 1.5708F));
        trim_detail.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(160, 232).addBox(-1.3194F, -9.1F, -0.6F, 2.6389F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(16.8F, -7.0F, 44.0F, -1.5708F, -1.1388F, 1.5708F));
        trim_detail.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(168, 232).addBox(-1.3194F, -9.1F, -0.6F, 2.6389F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(16.8F, -7.0F, 44.0F, -1.5708F, -0.8508F, 1.5708F));
        trim_detail.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(176, 232).addBox(-1.3194F, -9.1F, -0.6F, 2.6389F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(16.8F, -7.0F, 44.0F, -1.5708F, -0.5629F, 1.5708F));
        trim_detail.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(184, 232).addBox(-1.3194F, -9.1F, -0.6F, 2.6389F, 0.65F, 1.2F, NSEDU), PartPose.offsetAndRotation(16.8F, -7.0F, 44.0F, -1.5708F, -0.2749F, 1.5708F));
        trim_detail.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(192, 232).addBox(-1.3194F, -9.1F, -0.6F, 2.6389F, 0.65F, 1.2F, NSWDU), PartPose.offsetAndRotation(-16.8F, -7.0F, 44.0F, 1.5708F, -0.2749F, -1.5708F));
        trim_detail.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(200, 232).addBox(-1.3194F, -9.1F, -0.6F, 2.6389F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(-16.8F, -7.0F, 44.0F, 1.5708F, -0.5629F, -1.5708F));
        trim_detail.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(208, 232).addBox(-1.3194F, -9.1F, -0.6F, 2.6389F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(-16.8F, -7.0F, 44.0F, 1.5708F, -0.8508F, -1.5708F));
        trim_detail.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(216, 232).addBox(-1.3194F, -9.1F, -0.6F, 2.6389F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(-16.8F, -7.0F, 44.0F, 1.5708F, -1.1388F, -1.5708F));
        trim_detail.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(224, 232).addBox(-1.3194F, -9.1F, -0.6F, 2.6389F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(-16.8F, -7.0F, 44.0F, 1.5708F, -1.4268F, -1.5708F));
        trim_detail.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(232, 232).addBox(-1.3194F, -9.1F, -0.6F, 2.6389F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(-16.8F, -7.0F, 44.0F, -1.5708F, -1.4268F, 1.5708F));
        trim_detail.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(240, 232).addBox(-1.3194F, -9.1F, -0.6F, 2.6389F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(-16.8F, -7.0F, 44.0F, -1.5708F, -1.1388F, 1.5708F));
        trim_detail.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(248, 232).addBox(-1.3194F, -9.1F, -0.6F, 2.6389F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(-16.8F, -7.0F, 44.0F, -1.5708F, -0.8508F, 1.5708F));
        trim_detail.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(256, 232).addBox(-1.3194F, -9.1F, -0.6F, 2.6389F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(-16.8F, -7.0F, 44.0F, -1.5708F, -0.5629F, 1.5708F));
        trim_detail.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(264, 232).addBox(-1.3194F, -9.1F, -0.6F, 2.6389F, 0.65F, 1.2F, NSEDU), PartPose.offsetAndRotation(-16.8F, -7.0F, 44.0F, -1.5708F, -0.2749F, 1.5708F));
        trim_detail.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(272, 232).addBox(-1.3194F, -9.1F, -0.6F, 2.6389F, 0.65F, 1.2F, NSWDU), PartPose.offsetAndRotation(16.8F, -7.0F, 58.0F, 1.5708F, -0.2749F, -1.5708F));
        trim_detail.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(280, 232).addBox(-1.3194F, -9.1F, -0.6F, 2.6389F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(16.8F, -7.0F, 58.0F, 1.5708F, -0.5629F, -1.5708F));
        trim_detail.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(288, 232).addBox(-1.3194F, -9.1F, -0.6F, 2.6389F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(16.8F, -7.0F, 58.0F, 1.5708F, -0.8508F, -1.5708F));
        trim_detail.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(296, 232).addBox(-1.3194F, -9.1F, -0.6F, 2.6389F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(16.8F, -7.0F, 58.0F, 1.5708F, -1.1388F, -1.5708F));
        trim_detail.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(304, 232).addBox(-1.3194F, -9.1F, -0.6F, 2.6389F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(16.8F, -7.0F, 58.0F, 1.5708F, -1.4268F, -1.5708F));
        trim_detail.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(312, 232).addBox(-1.3194F, -9.1F, -0.6F, 2.6389F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(16.8F, -7.0F, 58.0F, -1.5708F, -1.4268F, 1.5708F));
        trim_detail.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(320, 232).addBox(-1.3194F, -9.1F, -0.6F, 2.6389F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(16.8F, -7.0F, 58.0F, -1.5708F, -1.1388F, 1.5708F));
        trim_detail.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(328, 232).addBox(-1.3194F, -9.1F, -0.6F, 2.6389F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(16.8F, -7.0F, 58.0F, -1.5708F, -0.8508F, 1.5708F));
        trim_detail.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(336, 232).addBox(-1.3194F, -9.1F, -0.6F, 2.6389F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(16.8F, -7.0F, 58.0F, -1.5708F, -0.5629F, 1.5708F));
        trim_detail.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(344, 232).addBox(-1.3194F, -9.1F, -0.6F, 2.6389F, 0.65F, 1.2F, NSEDU), PartPose.offsetAndRotation(16.8F, -7.0F, 58.0F, -1.5708F, -0.2749F, 1.5708F));
        trim_detail.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(352, 232).addBox(-1.3194F, -9.1F, -0.6F, 2.6389F, 0.65F, 1.2F, NSWDU), PartPose.offsetAndRotation(-16.8F, -7.0F, 58.0F, 1.5708F, -0.2749F, -1.5708F));
        trim_detail.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(360, 232).addBox(-1.3194F, -9.1F, -0.6F, 2.6389F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(-16.8F, -7.0F, 58.0F, 1.5708F, -0.5629F, -1.5708F));
        trim_detail.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(368, 232).addBox(-1.3194F, -9.1F, -0.6F, 2.6389F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(-16.8F, -7.0F, 58.0F, 1.5708F, -0.8508F, -1.5708F));
        trim_detail.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(376, 232).addBox(-1.3194F, -9.1F, -0.6F, 2.6389F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(-16.8F, -7.0F, 58.0F, 1.5708F, -1.1388F, -1.5708F));
        trim_detail.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(384, 232).addBox(-1.3194F, -9.1F, -0.6F, 2.6389F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(-16.8F, -7.0F, 58.0F, 1.5708F, -1.4268F, -1.5708F));
        trim_detail.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(392, 232).addBox(-1.3194F, -9.1F, -0.6F, 2.6389F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(-16.8F, -7.0F, 58.0F, -1.5708F, -1.4268F, 1.5708F));
        trim_detail.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(400, 232).addBox(-1.3194F, -9.1F, -0.6F, 2.6389F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(-16.8F, -7.0F, 58.0F, -1.5708F, -1.1388F, 1.5708F));
        trim_detail.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(408, 232).addBox(-1.3194F, -9.1F, -0.6F, 2.6389F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(-16.8F, -7.0F, 58.0F, -1.5708F, -0.8508F, 1.5708F));
        trim_detail.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(416, 232).addBox(-1.3194F, -9.1F, -0.6F, 2.6389F, 0.65F, 1.2F, NSDU), PartPose.offsetAndRotation(-16.8F, -7.0F, 58.0F, -1.5708F, -0.5629F, 1.5708F));
        trim_detail.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(424, 232).addBox(-1.3194F, -9.1F, -0.6F, 2.6389F, 0.65F, 1.2F, NSEDU), PartPose.offsetAndRotation(-16.8F, -7.0F, 58.0F, -1.5708F, -0.2749F, 1.5708F));
        trim_detail.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(387, 214).addBox(-23.0F, -0.4F, -0.4F, 46.0F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(-7.0F, -41.0F, 73.6F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(466, 230).addBox(-2.3F, -0.4F, -0.4F, 4.6F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(-7.0F, -64.0F, 71.3F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(79, 233).addBox(-0.8F, -0.3F, -0.3F, 1.6F, 0.6F, 0.6F, NSDU), PartPose.offsetAndRotation(-7.0F, -20.0F, 72.8F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(84, 233).addBox(-0.8F, -0.3F, -0.3F, 1.6F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(-7.0F, -40.6F, 72.8F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(89, 233).addBox(-0.8F, -0.3F, -0.3F, 1.6F, 0.6F, 0.6F, NSDU), PartPose.offsetAndRotation(-7.0F, -60.2F, 72.8F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(268, 216).addBox(-23.0F, -0.4F, -0.4F, 46.0F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(-12.6F, -41.0F, 73.6F, -1.5708F, 0.0F, 1.5708F));
        trim_detail.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(477, 230).addBox(-2.3F, -0.4F, -0.4F, 4.6F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(-12.6F, -64.0F, 71.3F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(94, 233).addBox(-0.8F, -0.3F, -0.3F, 1.6F, 0.6F, 0.6F, NSDU), PartPose.offsetAndRotation(-12.6F, -20.0F, 72.8F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(99, 233).addBox(-0.8F, -0.3F, -0.3F, 1.6F, 0.6F, 0.6F, NSDU), PartPose.offsetAndRotation(-12.6F, -40.6F, 72.8F, 0.0F, 1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(104, 233).addBox(-0.8F, -0.3F, -0.3F, 1.6F, 0.6F, 0.6F, NSDU), PartPose.offsetAndRotation(-12.6F, -60.2F, 72.8F, 0.0F, 1.5708F, 0.0F));
    }

    private static void windowGlow(PartDefinition root) {
        PartDefinition window_glow = root.addOrReplaceChild("window_glow", CubeListBuilder.create()
            .texOffs(442, 154).addBox(-10.6F, -49.6F, -73.6F, 21.2F, 11.2F, 0.0F, N), PartPose.offset(0.0F, 24.0F, 0.0F));
        window_glow.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(276, 168).addBox(-8.0F, -5.0F, 0.0F, 16.0F, 10.0F, 0.0F, N), PartPose.offsetAndRotation(5.0F, -45.0F, 72.6F, -3.1416F, 0.0F, 0.0F));
        window_glow.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(149, 169).addBox(-7.0F, -4.8F, 0.0F, 14.0F, 9.6F, 0.0F, N), PartPose.offsetAndRotation(17.5F, -47.8F, -54.0F, 3.1416F, 1.5708F, 0.0F));
        window_glow.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(205, 169).addBox(-7.0F, -4.8F, 0.0F, 14.0F, 9.6F, 0.0F, N), PartPose.offsetAndRotation(-17.5F, -47.8F, -54.0F, 0.0F, 1.5708F, 0.0F));
        window_glow.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(220, 157).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(17.5F, -45.0F, -10.0F, 3.1416F, 1.5708F, 0.0F));
        window_glow.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(0, 159).addBox(-8.0F, -6.0F, 0.0F, 16.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(17.5F, -45.0F, 54.0F, 3.1416F, 1.5708F, 0.0F));
        window_glow.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(279, 156).addBox(-8.5F, -6.0F, 0.0F, 17.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-17.5F, -45.0F, 13.5F, 0.0F, 1.5708F, 0.0F));
        window_glow.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(62, 159).addBox(-7.5F, -6.0F, 0.0F, 15.0F, 12.0F, 0.0F, N), PartPose.offsetAndRotation(-17.5F, -45.0F, 49.5F, 0.0F, 1.5708F, 0.0F));
        window_glow.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(411, 177).addBox(-3.4F, -4.1F, 0.0F, 6.8F, 8.2F, 0.0F, N), PartPose.offsetAndRotation(-17.85F, -48.1F, -22.0F, 0.0F, 1.5708F, 0.0F));
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create()
            .texOffs(263, 191).addBox(13.4F, -29.2F, 72.0F, 2.6F, 4.8F, 0.9F, SWEDU)
            .texOffs(203, 201).addBox(13.4F, -20.4F, 72.0F, 2.6F, 2.6F, 0.9F, SWEDU)
            .texOffs(271, 191).addBox(-16.0F, -29.2F, 72.0F, 2.6F, 4.8F, 0.9F, SWEDU)
            .texOffs(211, 201).addBox(-16.0F, -20.4F, 72.0F, 2.6F, 2.6F, 0.9F, SWEDU), PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition lights_detail = lights.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(109, 234).addBox(12.05F, -61.15F, 72.1F, 1.9F, 1.0F, 0.45F, SWEDU)
            .texOffs(114, 234).addBox(1.45F, -61.15F, 72.1F, 1.9F, 1.0F, 0.45F, SWEDU)
            .texOffs(119, 234).addBox(-0.95F, -61.15F, 72.1F, 1.9F, 1.0F, 0.45F, SWEDU)
            .texOffs(124, 234).addBox(-3.35F, -61.15F, 72.1F, 1.9F, 1.0F, 0.45F, SWEDU), PartPose.ZERO);
        lights_detail.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(385, 207).addBox(-24.0F, -57.3F, 17.3F, 4.0F, 1.4F, 1.0F, SWEDU)
            .texOffs(30, 233).addBox(-29.2F, -61.8F, -17.4F, 2.4F, 1.4F, 0.6F, NSWDU)
            .texOffs(36, 233).addBox(-29.2F, -61.8F, 16.8F, 2.4F, 1.4F, 0.6F, NSWE)
            .texOffs(42, 233).addBox(66.8F, -18.8F, -17.4F, 2.4F, 1.4F, 0.6F, NSWDU)
            .texOffs(48, 233).addBox(66.8F, -18.8F, 16.8F, 2.4F, 1.4F, 0.6F, NSE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
    }

    private static void slide(PartDefinition root) {
        PartDefinition slide = root.addOrReplaceChild("slide", CubeListBuilder.create()
            .texOffs(502, 71).addBox(3.6F, -41.5F, 0.0F, 0.7F, 16.3F, 0.8F, NSWE)
            .texOffs(505, 71).addBox(3.6F, -57.8F, 0.0F, 0.7F, 16.3F, 0.8F, NSWE)
            .texOffs(508, 71).addBox(3.6F, -41.5F, 31.2F, 0.7F, 16.3F, 0.8F, NSWE)
            .texOffs(160, 82).addBox(3.6F, -57.8F, 31.2F, 0.7F, 16.3F, 0.8F, NSWE), PartPose.offset(17.0F, 24.0F, 0.0F));
        slide.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(0, 0).addBox(0.4F, -58.0F, -21.0F, 31.2F, 33.0F, 4.0F, NSWE)
            .texOffs(159, 116).addBox(7.4F, -51.2F, -21.3F, 17.2F, 13.8F, 0.5F, NWEDU), PartPose.offsetAndRotation(-17.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        slide.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(273, 0).addBox(17.0F, -32.0F, -25.4F, 4.3F, 32.0F, 1.0F, CubeDeformation.NONE)
            .texOffs(284, 0).addBox(17.0F, -32.0F, -58.6F, 4.3F, 32.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-17.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        slide.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(367, 154).addBox(-8.0F, -6.3F, 0.0F, 16.0F, 12.6F, 0.0F, N), PartPose.offsetAndRotation(4.4F, -44.3F, 16.0F, 3.1416F, 1.5708F, 0.0F));
    }

    private static void wheelL1(PartDefinition root) {
        PartDefinition wheel_l1 = root.addOrReplaceChild("wheel_l1", CubeListBuilder.create()
            .texOffs(375, 234).addBox(1.8172F, -1.6051F, 0.5292F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(375, 234).addBox(1.8172F, -0.252F, 1.3104F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(375, 234).addBox(1.8172F, 1.1011F, 0.5292F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(375, 234).addBox(1.8172F, 1.1011F, -1.0332F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(375, 234).addBox(1.8172F, -0.252F, -1.8144F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(375, 234).addBox(1.8172F, -1.6051F, -1.0332F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offset(14.6F, 17.0F, 44.0F));
        wheel_l1.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_l1.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_l1.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_l1.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_l1.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_l1.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_l1.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_l1.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_l1.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_l1.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_l1.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_l1.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_l1.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_l1.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_l1.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_l1.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_l1.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_l1.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_l1.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_l1.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_l1.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(66, 145).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(2.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l1.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(94, 145).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-2.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l1.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_l1.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_l1.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_l1.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_l1.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_l1.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_l1.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_l1.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_l1.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_l1.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_l1.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_l1.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_l1.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_l1.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_l1.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_l1.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_l1.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(328, 177).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(1.8672F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l1.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(380, 177).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(0.7672F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l1.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(177, 208).addBox(43.132F, -7.868F, -16.7472F, 1.736F, 1.736F, 0.48F, NWEDU), PartPose.offsetAndRotation(-14.6F, 7.0F, -44.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l1.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(332, 210).addBox(-0.38F, -0.6076F, -0.6076F, 0.4F, 1.2152F, 1.2152F, NEDU), PartPose.offsetAndRotation(2.1472F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelR1(PartDefinition root) {
        PartDefinition wheel_r1 = root.addOrReplaceChild("wheel_r1", CubeListBuilder.create(), PartPose.offset(-14.6F, 17.0F, 44.0F));
        wheel_r1.addOrReplaceChild("r394", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_r1.addOrReplaceChild("r395", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_r1.addOrReplaceChild("r396", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_r1.addOrReplaceChild("r397", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_r1.addOrReplaceChild("r398", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_r1.addOrReplaceChild("r399", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_r1.addOrReplaceChild("r400", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_r1.addOrReplaceChild("r401", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_r1.addOrReplaceChild("r402", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_r1.addOrReplaceChild("r403", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_r1.addOrReplaceChild("r404", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_r1.addOrReplaceChild("r405", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_r1.addOrReplaceChild("r406", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_r1.addOrReplaceChild("r407", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_r1.addOrReplaceChild("r408", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_r1.addOrReplaceChild("r409", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_r1.addOrReplaceChild("r410", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_r1.addOrReplaceChild("r411", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_r1.addOrReplaceChild("r412", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_r1.addOrReplaceChild("r413", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_r1.addOrReplaceChild("r414", CubeListBuilder.create()
            .texOffs(66, 145).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-2.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r1.addOrReplaceChild("r415", CubeListBuilder.create()
            .texOffs(94, 145).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(2.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r1.addOrReplaceChild("r416", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_r1.addOrReplaceChild("r417", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_r1.addOrReplaceChild("r418", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_r1.addOrReplaceChild("r419", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_r1.addOrReplaceChild("r420", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_r1.addOrReplaceChild("r421", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_r1.addOrReplaceChild("r422", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_r1.addOrReplaceChild("r423", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_r1.addOrReplaceChild("r424", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_r1.addOrReplaceChild("r425", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_r1.addOrReplaceChild("r426", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_r1.addOrReplaceChild("r427", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_r1.addOrReplaceChild("r428", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_r1.addOrReplaceChild("r429", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_r1.addOrReplaceChild("r430", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_r1.addOrReplaceChild("r431", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_r1.addOrReplaceChild("r432", CubeListBuilder.create()
            .texOffs(328, 177).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8672F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r1.addOrReplaceChild("r433", CubeListBuilder.create()
            .texOffs(380, 177).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(-0.7672F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r1.addOrReplaceChild("r434", CubeListBuilder.create()
            .texOffs(177, 208).addBox(-0.868F, -0.868F, -2.1472F, 1.736F, 1.736F, 0.48F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r1.addOrReplaceChild("r435", CubeListBuilder.create()
            .texOffs(332, 210).addBox(-0.38F, -0.6076F, -0.6076F, 0.4F, 1.2152F, 1.2152F, NEDU), PartPose.offsetAndRotation(-2.1472F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
        wheel_r1.addOrReplaceChild("r436", CubeListBuilder.create()
            .texOffs(375, 234).addBox(1.8172F, -1.6051F, 0.5292F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(375, 234).addBox(1.8172F, -0.252F, 1.3104F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(375, 234).addBox(1.8172F, 1.1011F, 0.5292F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(375, 234).addBox(1.8172F, 1.1011F, -1.0332F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(375, 234).addBox(1.8172F, -0.252F, -1.8144F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(375, 234).addBox(1.8172F, -1.6051F, -1.0332F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
    }

    private static void wheelL2(PartDefinition root) {
        PartDefinition wheel_l2 = root.addOrReplaceChild("wheel_l2", CubeListBuilder.create()
            .texOffs(375, 234).addBox(1.8172F, -1.6051F, 0.5292F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(375, 234).addBox(1.8172F, -0.252F, 1.3104F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(375, 234).addBox(1.8172F, 1.1011F, 0.5292F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(375, 234).addBox(1.8172F, 1.1011F, -1.0332F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(375, 234).addBox(1.8172F, -0.252F, -1.8144F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(375, 234).addBox(1.8172F, -1.6051F, -1.0332F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offset(14.6F, 17.0F, 58.0F));
        wheel_l2.addOrReplaceChild("r437", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.4137F, 1.5708F));
        wheel_l2.addOrReplaceChild("r438", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.0996F, 1.5708F));
        wheel_l2.addOrReplaceChild("r439", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.7854F, 1.5708F));
        wheel_l2.addOrReplaceChild("r440", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.4712F, 1.5708F));
        wheel_l2.addOrReplaceChild("r441", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.1571F, 1.5708F));
        wheel_l2.addOrReplaceChild("r442", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.1571F, 1.5708F));
        wheel_l2.addOrReplaceChild("r443", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.4712F, 1.5708F));
        wheel_l2.addOrReplaceChild("r444", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.7854F, 1.5708F));
        wheel_l2.addOrReplaceChild("r445", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.0996F, 1.5708F));
        wheel_l2.addOrReplaceChild("r446", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.4137F, 1.5708F));
        wheel_l2.addOrReplaceChild("r447", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, -1.5708F));
        wheel_l2.addOrReplaceChild("r448", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, -1.5708F));
        wheel_l2.addOrReplaceChild("r449", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, -1.5708F));
        wheel_l2.addOrReplaceChild("r450", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, -1.5708F));
        wheel_l2.addOrReplaceChild("r451", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, -1.5708F));
        wheel_l2.addOrReplaceChild("r452", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, -1.5708F));
        wheel_l2.addOrReplaceChild("r453", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, -1.5708F));
        wheel_l2.addOrReplaceChild("r454", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, -1.5708F));
        wheel_l2.addOrReplaceChild("r455", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, -1.5708F));
        wheel_l2.addOrReplaceChild("r456", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, -1.5708F));
        wheel_l2.addOrReplaceChild("r457", CubeListBuilder.create()
            .texOffs(66, 145).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(2.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l2.addOrReplaceChild("r458", CubeListBuilder.create()
            .texOffs(94, 145).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-2.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l2.addOrReplaceChild("r459", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, -1.3744F, 1.5708F));
        wheel_l2.addOrReplaceChild("r460", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, -0.9817F, 1.5708F));
        wheel_l2.addOrReplaceChild("r461", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, -0.589F, 1.5708F));
        wheel_l2.addOrReplaceChild("r462", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, -0.1963F, 1.5708F));
        wheel_l2.addOrReplaceChild("r463", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, 0.1963F, 1.5708F));
        wheel_l2.addOrReplaceChild("r464", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, 0.589F, 1.5708F));
        wheel_l2.addOrReplaceChild("r465", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, 0.9817F, 1.5708F));
        wheel_l2.addOrReplaceChild("r466", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, -3.1416F, 1.3744F, 1.5708F));
        wheel_l2.addOrReplaceChild("r467", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, 1.3744F, -1.5708F));
        wheel_l2.addOrReplaceChild("r468", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, 0.9817F, -1.5708F));
        wheel_l2.addOrReplaceChild("r469", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, 0.589F, -1.5708F));
        wheel_l2.addOrReplaceChild("r470", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, 0.1963F, -1.5708F));
        wheel_l2.addOrReplaceChild("r471", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, -0.1963F, -1.5708F));
        wheel_l2.addOrReplaceChild("r472", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWDU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, -0.589F, -1.5708F));
        wheel_l2.addOrReplaceChild("r473", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, -0.9817F, -1.5708F));
        wheel_l2.addOrReplaceChild("r474", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(1.7036F, 0.0F, 0.0F, 0.0F, -1.3744F, -1.5708F));
        wheel_l2.addOrReplaceChild("r475", CubeListBuilder.create()
            .texOffs(328, 177).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(1.8672F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l2.addOrReplaceChild("r476", CubeListBuilder.create()
            .texOffs(380, 177).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(0.7672F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l2.addOrReplaceChild("r477", CubeListBuilder.create()
            .texOffs(177, 208).addBox(57.132F, -7.868F, -16.7472F, 1.736F, 1.736F, 0.48F, NWEDU), PartPose.offsetAndRotation(-14.6F, 7.0F, -58.0F, 0.0F, -1.5708F, 0.0F));
        wheel_l2.addOrReplaceChild("r478", CubeListBuilder.create()
            .texOffs(332, 210).addBox(-0.38F, -0.6076F, -0.6076F, 0.4F, 1.2152F, 1.2152F, NEDU), PartPose.offsetAndRotation(2.1472F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    private static void wheelR2(PartDefinition root) {
        PartDefinition wheel_r2 = root.addOrReplaceChild("wheel_r2", CubeListBuilder.create(), PartPose.offset(-14.6F, 17.0F, 58.0F));
        wheel_r2.addOrReplaceChild("r479", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.4137F, 1.5708F));
        wheel_r2.addOrReplaceChild("r480", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0996F, 1.5708F));
        wheel_r2.addOrReplaceChild("r481", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 1.5708F));
        wheel_r2.addOrReplaceChild("r482", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4712F, 1.5708F));
        wheel_r2.addOrReplaceChild("r483", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, 1.5708F));
        wheel_r2.addOrReplaceChild("r484", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, 1.5708F));
        wheel_r2.addOrReplaceChild("r485", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4712F, 1.5708F));
        wheel_r2.addOrReplaceChild("r486", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 1.5708F));
        wheel_r2.addOrReplaceChild("r487", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0996F, 1.5708F));
        wheel_r2.addOrReplaceChild("r488", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.4137F, 1.5708F));
        wheel_r2.addOrReplaceChild("r489", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.4137F, -1.5708F));
        wheel_r2.addOrReplaceChild("r490", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.0996F, -1.5708F));
        wheel_r2.addOrReplaceChild("r491", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.7854F, -1.5708F));
        wheel_r2.addOrReplaceChild("r492", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.4712F, -1.5708F));
        wheel_r2.addOrReplaceChild("r493", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -0.1571F, -1.5708F));
        wheel_r2.addOrReplaceChild("r494", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.1571F, -1.5708F));
        wheel_r2.addOrReplaceChild("r495", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.4712F, -1.5708F));
        wheel_r2.addOrReplaceChild("r496", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.7854F, -1.5708F));
        wheel_r2.addOrReplaceChild("r497", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.0996F, -1.5708F));
        wheel_r2.addOrReplaceChild("r498", CubeListBuilder.create()
            .texOffs(279, 191).addBox(-1.1087F, -2.2F, -7.0F, 2.2174F, 4.4F, 1.1F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 1.4137F, -1.5708F));
        wheel_r2.addOrReplaceChild("r499", CubeListBuilder.create()
            .texOffs(66, 145).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(-2.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r2.addOrReplaceChild("r500", CubeListBuilder.create()
            .texOffs(94, 145).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, N), PartPose.offsetAndRotation(2.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r2.addOrReplaceChild("r501", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, 1.3744F, 1.5708F));
        wheel_r2.addOrReplaceChild("r502", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, 0.9817F, 1.5708F));
        wheel_r2.addOrReplaceChild("r503", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, 0.589F, 1.5708F));
        wheel_r2.addOrReplaceChild("r504", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, 0.1963F, 1.5708F));
        wheel_r2.addOrReplaceChild("r505", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, -0.1963F, 1.5708F));
        wheel_r2.addOrReplaceChild("r506", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, -0.589F, 1.5708F));
        wheel_r2.addOrReplaceChild("r507", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, -0.9817F, 1.5708F));
        wheel_r2.addOrReplaceChild("r508", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 0.0F, -1.3744F, 1.5708F));
        wheel_r2.addOrReplaceChild("r509", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, -1.3744F, -1.5708F));
        wheel_r2.addOrReplaceChild("r510", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, -0.9817F, -1.5708F));
        wheel_r2.addOrReplaceChild("r511", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, -0.589F, -1.5708F));
        wheel_r2.addOrReplaceChild("r512", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, -0.1963F, -1.5708F));
        wheel_r2.addOrReplaceChild("r513", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, 0.1963F, -1.5708F));
        wheel_r2.addOrReplaceChild("r514", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWDU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, 0.589F, -1.5708F));
        wheel_r2.addOrReplaceChild("r515", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, 0.9817F, -1.5708F));
        wheel_r2.addOrReplaceChild("r516", CubeListBuilder.create()
            .texOffs(172, 208).addBox(-0.8732F, -0.9164F, -4.39F, 1.7465F, 1.8328F, 0.4F, NSWU), PartPose.offsetAndRotation(-1.7036F, 0.0F, 0.0F, 3.1416F, 1.3744F, -1.5708F));
        wheel_r2.addOrReplaceChild("r517", CubeListBuilder.create()
            .texOffs(328, 177).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, N), PartPose.offsetAndRotation(-1.8672F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r2.addOrReplaceChild("r518", CubeListBuilder.create()
            .texOffs(380, 177).addBox(-4.25F, -4.25F, 0.0F, 8.5F, 8.5F, 0.0F, N), PartPose.offsetAndRotation(-0.7672F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r2.addOrReplaceChild("r519", CubeListBuilder.create()
            .texOffs(177, 208).addBox(-0.868F, -0.868F, -2.1472F, 1.736F, 1.736F, 0.48F, NWEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_r2.addOrReplaceChild("r520", CubeListBuilder.create()
            .texOffs(332, 210).addBox(-0.38F, -0.6076F, -0.6076F, 0.4F, 1.2152F, 1.2152F, NEDU), PartPose.offsetAndRotation(-2.1472F, 0.0F, 0.0F, 2.3562F, 0.0F, 3.1416F));
        wheel_r2.addOrReplaceChild("r521", CubeListBuilder.create()
            .texOffs(375, 234).addBox(1.8172F, -1.6051F, 0.5292F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(375, 234).addBox(1.8172F, -0.252F, 1.3104F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(375, 234).addBox(1.8172F, 1.1011F, 0.5292F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(375, 234).addBox(1.8172F, 1.1011F, -1.0332F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(375, 234).addBox(1.8172F, -0.252F, -1.8144F, 0.324F, 0.504F, 0.504F, NSEDU)
            .texOffs(375, 234).addBox(1.8172F, -1.6051F, -1.0332F, 0.324F, 0.504F, 0.504F, NSEDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));
    }

    private static void signalL(PartDefinition root) {
        PartDefinition signal_l = root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(440, 196).addBox(13.27F, -24.13F, 71.87F, 2.86F, 3.46F, 1.16F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        signal_l.addOrReplaceChild("r522", CubeListBuilder.create()
            .texOffs(499, 207).addBox(66.67F, -18.93F, -17.53F, 2.66F, 1.66F, 0.86F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
    }

    private static void signalR(PartDefinition root) {
        PartDefinition signal_r = root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(449, 196).addBox(-16.13F, -24.13F, 71.87F, 2.86F, 3.46F, 1.16F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
        signal_r.addOrReplaceChild("r523", CubeListBuilder.create()
            .texOffs(0, 208).addBox(66.67F, -18.93F, 16.67F, 2.66F, 1.66F, 0.86F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
    }

    private static void awning(PartDefinition root) {
        PartDefinition awning = root.addOrReplaceChild("awning", CubeListBuilder.create(), PartPose.offset(-17.0F, -36.0F, 0.0F));
        awning.addOrReplaceChild("r524", CubeListBuilder.create()
            .texOffs(160, 100).addBox(-15.0F, -7.5634F, 0.0F, 30.0F, 15.1268F, 0.0F, N), PartPose.offsetAndRotation(-7.95F, 0.45F, 5.0F, -1.5113F, 1.5708F, 0.0F));
        awning.addOrReplaceChild("r525", CubeListBuilder.create()
            .texOffs(0, 101).addBox(-15.0F, -7.75F, 0.0F, 30.0F, 15.5F, 0.0F, N), PartPose.offsetAndRotation(-23.25F, 0.9F, 5.0F, -1.5708F, 1.5708F, 0.0F));
        awning.addOrReplaceChild("r526", CubeListBuilder.create()
            .texOffs(260, 197).addBox(-15.0F, -1.55F, 0.0F, 30.0F, 3.1F, 0.0F, N), PartPose.offsetAndRotation(-31.15F, 2.45F, 5.0F, 0.0F, 1.5708F, 0.0F));
        awning.addOrReplaceChild("r527", CubeListBuilder.create()
            .texOffs(60, 101).addBox(-15.0F, -7.5634F, 0.0F, 30.0F, 15.1268F, 0.0F, N), PartPose.offsetAndRotation(-7.95F, 0.45F, 35.0F, -1.5113F, 1.5708F, 0.0F));
        awning.addOrReplaceChild("r528", CubeListBuilder.create()
            .texOffs(429, 110).addBox(-15.0F, -7.75F, 0.0F, 30.0F, 15.5F, 0.0F, N), PartPose.offsetAndRotation(-23.25F, 0.9F, 35.0F, -1.5708F, 1.5708F, 0.0F));
        awning.addOrReplaceChild("r529", CubeListBuilder.create()
            .texOffs(320, 197).addBox(-15.0F, -1.55F, 0.0F, 30.0F, 3.1F, 0.0F, N), PartPose.offsetAndRotation(-31.15F, 2.45F, 35.0F, 0.0F, 1.5708F, 0.0F));
        awning.addOrReplaceChild("r530", CubeListBuilder.create()
            .texOffs(344, 210).addBox(-30.0F, -0.5F, -0.5F, 60.0F, 1.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-30.7F, 1.3F, 20.0F, 0.0F, 1.5708F, 0.0F));
        awning.addOrReplaceChild("r531", CubeListBuilder.create()
            .texOffs(199, 222).addBox(-15.2067F, -0.3F, -0.3F, 30.4133F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(-15.6F, 0.95F, -9.4F, 0.0F, 0.0F, -0.0296F));
        awning.addOrReplaceChild("r532", CubeListBuilder.create()
            .texOffs(344, 212).addBox(-29.2F, -0.42F, -0.42F, 58.4F, 0.84F, 0.84F, NSDU), PartPose.offsetAndRotation(-30.7F, 30.4F, -9.4F, -1.5708F, 0.0F, 1.5708F));
        awning.addOrReplaceChild("r533", CubeListBuilder.create()
            .texOffs(52, 235).addBox(-11.7462F, -0.25F, -0.25F, 23.4923F, 0.5F, 0.5F, NSDU), PartPose.offsetAndRotation(-26.2F, 11.95F, -9.4F, -1.5708F, 0.0F, 1.964F));
        awning.addOrReplaceChild("r534", CubeListBuilder.create()
            .texOffs(76, 208).addBox(-48.9F, 8.4F, -0.5F, 2.4F, 2.0F, 0.5F, CubeDeformation.NONE)
            .texOffs(82, 208).addBox(-48.9F, -50.4F, -0.5F, 2.4F, 2.0F, 0.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(17.0F, 60.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        awning.addOrReplaceChild("r535", CubeListBuilder.create()
            .texOffs(262, 222).addBox(-15.2067F, -0.3F, -0.3F, 30.4133F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(-15.6F, 0.95F, 49.4F, 0.0F, 0.0F, -0.0296F));
        awning.addOrReplaceChild("r536", CubeListBuilder.create()
            .texOffs(268, 214).addBox(-29.2F, -0.42F, -0.42F, 58.4F, 0.84F, 0.84F, NSDU), PartPose.offsetAndRotation(-30.7F, 30.4F, 49.4F, -1.5708F, 0.0F, 1.5708F));
        awning.addOrReplaceChild("r537", CubeListBuilder.create()
            .texOffs(377, 235).addBox(-11.7462F, -0.25F, -0.25F, 23.4923F, 0.5F, 0.5F, NSDU), PartPose.offsetAndRotation(-26.2F, 11.95F, 49.4F, -1.5708F, 0.0F, 1.964F));
    }

    private static void campLights(PartDefinition root) {
        PartDefinition camp_lights = root.addOrReplaceChild("camp_lights", CubeListBuilder.create()
            .texOffs(321, 234).addBox(-30.95F, 4.5F, -8.3557F, 0.7F, 0.5F, 0.7F, NSWED)
            .texOffs(202, 210).addBox(-31.15F, 4.9F, -8.5557F, 1.1F, 1.3F, 1.1F, CubeDeformation.NONE)
            .texOffs(324, 234).addBox(-30.95F, 5.1F, -5.2071F, 0.7F, 0.5F, 0.7F, NSWED)
            .texOffs(207, 210).addBox(-31.15F, 5.5F, -5.4071F, 1.1F, 1.3F, 1.1F, CubeDeformation.NONE)
            .texOffs(327, 234).addBox(-30.95F, 4.5F, -0.07F, 0.7F, 0.5F, 0.7F, NSWED)
            .texOffs(212, 210).addBox(-31.15F, 4.9F, -0.27F, 1.1F, 1.3F, 1.1F, CubeDeformation.NONE)
            .texOffs(330, 234).addBox(-30.95F, 5.1F, 3.0786F, 0.7F, 0.5F, 0.7F, NSWED)
            .texOffs(217, 210).addBox(-31.15F, 5.5F, 2.8786F, 1.1F, 1.3F, 1.1F, CubeDeformation.NONE)
            .texOffs(333, 234).addBox(-30.95F, 4.5F, 8.2157F, 0.7F, 0.5F, 0.7F, NSWED)
            .texOffs(222, 210).addBox(-31.15F, 4.9F, 8.0157F, 1.1F, 1.3F, 1.1F, CubeDeformation.NONE)
            .texOffs(336, 234).addBox(-30.95F, 5.1F, 11.3643F, 0.7F, 0.5F, 0.7F, NSWED)
            .texOffs(227, 210).addBox(-31.15F, 5.5F, 11.1643F, 1.1F, 1.3F, 1.1F, CubeDeformation.NONE)
            .texOffs(339, 234).addBox(-30.95F, 4.5F, 16.5014F, 0.7F, 0.5F, 0.7F, NSWED)
            .texOffs(232, 210).addBox(-31.15F, 4.9F, 16.3014F, 1.1F, 1.3F, 1.1F, CubeDeformation.NONE)
            .texOffs(342, 234).addBox(-30.95F, 5.1F, 19.65F, 0.7F, 0.5F, 0.7F, NSWED)
            .texOffs(237, 210).addBox(-31.15F, 5.5F, 19.45F, 1.1F, 1.3F, 1.1F, CubeDeformation.NONE)
            .texOffs(345, 234).addBox(-30.95F, 4.5F, 24.7871F, 0.7F, 0.5F, 0.7F, NSWED)
            .texOffs(242, 210).addBox(-31.15F, 4.9F, 24.5871F, 1.1F, 1.3F, 1.1F, CubeDeformation.NONE)
            .texOffs(348, 234).addBox(-30.95F, 5.1F, 27.9357F, 0.7F, 0.5F, 0.7F, NSWED)
            .texOffs(247, 210).addBox(-31.15F, 5.5F, 27.7357F, 1.1F, 1.3F, 1.1F, CubeDeformation.NONE)
            .texOffs(351, 234).addBox(-30.95F, 4.5F, 33.0729F, 0.7F, 0.5F, 0.7F, NSWED)
            .texOffs(252, 210).addBox(-31.15F, 4.9F, 32.8729F, 1.1F, 1.3F, 1.1F, CubeDeformation.NONE)
            .texOffs(354, 234).addBox(-30.95F, 5.1F, 36.2214F, 0.7F, 0.5F, 0.7F, NSWED)
            .texOffs(257, 210).addBox(-31.15F, 5.5F, 36.0214F, 1.1F, 1.3F, 1.1F, CubeDeformation.NONE)
            .texOffs(357, 234).addBox(-30.95F, 4.5F, 41.3586F, 0.7F, 0.5F, 0.7F, NSWED)
            .texOffs(262, 210).addBox(-31.15F, 4.9F, 41.1586F, 1.1F, 1.3F, 1.1F, CubeDeformation.NONE)
            .texOffs(360, 234).addBox(-30.95F, 5.1F, 44.5071F, 0.7F, 0.5F, 0.7F, NSWED)
            .texOffs(267, 210).addBox(-31.15F, 5.5F, 44.3071F, 1.1F, 1.3F, 1.1F, CubeDeformation.NONE), PartPose.offset(-17.0F, -36.0F, 0.0F));
        camp_lights.addOrReplaceChild("r538", CubeListBuilder.create()
            .texOffs(227, 236).addBox(-2.1097F, -0.12F, -0.12F, 4.2194F, 0.24F, 0.24F, NSEDU), PartPose.offsetAndRotation(-30.6F, 4.7F, -6.9286F, -1.5708F, 1.38F, -1.5708F));
        camp_lights.addOrReplaceChild("r539", CubeListBuilder.create()
            .texOffs(236, 236).addBox(-2.1097F, -0.12F, -0.12F, 4.2194F, 0.24F, 0.24F, NSDU), PartPose.offsetAndRotation(-30.6F, 4.7F, -2.7857F, 1.5708F, 1.38F, 1.5708F));
        camp_lights.addOrReplaceChild("r540", CubeListBuilder.create()
            .texOffs(245, 236).addBox(-2.1097F, -0.12F, -0.12F, 4.2194F, 0.24F, 0.24F, NSDU), PartPose.offsetAndRotation(-30.6F, 4.7F, 1.3571F, -1.5708F, 1.38F, -1.5708F));
        camp_lights.addOrReplaceChild("r541", CubeListBuilder.create()
            .texOffs(254, 236).addBox(-2.1097F, -0.12F, -0.12F, 4.2194F, 0.24F, 0.24F, NSDU), PartPose.offsetAndRotation(-30.6F, 4.7F, 5.5F, 1.5708F, 1.38F, 1.5708F));
        camp_lights.addOrReplaceChild("r542", CubeListBuilder.create()
            .texOffs(263, 236).addBox(-2.1097F, -0.12F, -0.12F, 4.2194F, 0.24F, 0.24F, NSDU), PartPose.offsetAndRotation(-30.6F, 4.7F, 9.6429F, -1.5708F, 1.38F, -1.5708F));
        camp_lights.addOrReplaceChild("r543", CubeListBuilder.create()
            .texOffs(272, 236).addBox(-2.1097F, -0.12F, -0.12F, 4.2194F, 0.24F, 0.24F, NSDU), PartPose.offsetAndRotation(-30.6F, 4.7F, 13.7857F, 1.5708F, 1.38F, 1.5708F));
        camp_lights.addOrReplaceChild("r544", CubeListBuilder.create()
            .texOffs(281, 236).addBox(-2.1097F, -0.12F, -0.12F, 4.2194F, 0.24F, 0.24F, NSDU), PartPose.offsetAndRotation(-30.6F, 4.7F, 17.9286F, -1.5708F, 1.38F, -1.5708F));
        camp_lights.addOrReplaceChild("r545", CubeListBuilder.create()
            .texOffs(290, 236).addBox(-2.1097F, -0.12F, -0.12F, 4.2194F, 0.24F, 0.24F, NSDU), PartPose.offsetAndRotation(-30.6F, 4.7F, 22.0714F, 1.5708F, 1.38F, 1.5708F));
        camp_lights.addOrReplaceChild("r546", CubeListBuilder.create()
            .texOffs(299, 236).addBox(-2.1097F, -0.12F, -0.12F, 4.2194F, 0.24F, 0.24F, NSDU), PartPose.offsetAndRotation(-30.6F, 4.7F, 26.2143F, -1.5708F, 1.38F, -1.5708F));
        camp_lights.addOrReplaceChild("r547", CubeListBuilder.create()
            .texOffs(308, 236).addBox(-2.1097F, -0.12F, -0.12F, 4.2194F, 0.24F, 0.24F, NSDU), PartPose.offsetAndRotation(-30.6F, 4.7F, 30.3571F, 1.5708F, 1.38F, 1.5708F));
        camp_lights.addOrReplaceChild("r548", CubeListBuilder.create()
            .texOffs(317, 236).addBox(-2.1097F, -0.12F, -0.12F, 4.2194F, 0.24F, 0.24F, NSDU), PartPose.offsetAndRotation(-30.6F, 4.7F, 34.5F, -1.5708F, 1.38F, -1.5708F));
        camp_lights.addOrReplaceChild("r549", CubeListBuilder.create()
            .texOffs(326, 236).addBox(-2.1097F, -0.12F, -0.12F, 4.2194F, 0.24F, 0.24F, NSDU), PartPose.offsetAndRotation(-30.6F, 4.7F, 38.6429F, 1.5708F, 1.38F, 1.5708F));
        camp_lights.addOrReplaceChild("r550", CubeListBuilder.create()
            .texOffs(335, 236).addBox(-2.1097F, -0.12F, -0.12F, 4.2194F, 0.24F, 0.24F, NSDU), PartPose.offsetAndRotation(-30.6F, 4.7F, 42.7857F, -1.5708F, 1.38F, -1.5708F));
        camp_lights.addOrReplaceChild("r551", CubeListBuilder.create()
            .texOffs(344, 236).addBox(-2.1097F, -0.12F, -0.12F, 4.2194F, 0.24F, 0.24F, NSWDU), PartPose.offsetAndRotation(-30.6F, 4.7F, 46.9286F, 1.5708F, 1.38F, 1.5708F));
    }

    private static void steps(PartDefinition root) {
        PartDefinition steps = root.addOrReplaceChild("steps", CubeListBuilder.create(), PartPose.offset(-17.0F, 7.0F, 0.0F));
        steps.addOrReplaceChild("r552", CubeListBuilder.create()
            .texOffs(459, 166).addBox(-21.4F, 17.0F, -12.6941F, 4.4F, 10.0F, 0.8F, CubeDeformation.NONE)
            .texOffs(470, 166).addBox(-25.4F, 17.0F, -7.9882F, 4.4F, 10.0F, 0.8F, CubeDeformation.NONE)
            .texOffs(481, 166).addBox(-29.4F, 17.0F, -3.2824F, 4.4F, 10.0F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(17.0F, 17.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        steps.addOrReplaceChild("r553", CubeListBuilder.create()
            .texOffs(435, 226).addBox(-9.5268F, -0.4F, -0.4F, 19.0536F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(-6.0F, 8.4F, -26.55F, 0.0F, 0.0F, -0.8895F));
        steps.addOrReplaceChild("r554", CubeListBuilder.create()
            .texOffs(0, 227).addBox(-9.5268F, -0.4F, -0.4F, 19.0536F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(-6.0F, 8.4F, -17.45F, 0.0F, 0.0F, -0.8895F));
    }

    private static void chairs(PartDefinition root) {
        PartDefinition chairs = root.addOrReplaceChild("chairs", CubeListBuilder.create()
            .texOffs(148, 230).addBox(-43.2F, -11.2F, -5.8F, 7.4F, 0.6F, 1.0F, CubeDeformation.NONE)
            .texOffs(165, 230).addBox(-43.2F, -11.2F, 0.8F, 7.4F, 0.6F, 1.0F, CubeDeformation.NONE)
            .texOffs(182, 230).addBox(-43.2F, -11.2F, 30.2F, 7.4F, 0.6F, 1.0F, CubeDeformation.NONE)
            .texOffs(199, 230).addBox(-43.2F, -11.2F, 36.8F, 7.4F, 0.6F, 1.0F, CubeDeformation.NONE)
            .texOffs(399, 166).addBox(-29.0F, -4.0F, -12.0F, 5.0F, 4.0F, 7.0F, NSWEU), PartPose.offset(0.0F, 24.0F, 0.0F));
        chairs.addOrReplaceChild("r555", CubeListBuilder.create()
            .texOffs(496, 177).addBox(-43.0F, -1.0F, -7.4F, 6.6F, 6.0F, 0.8F, CubeDeformation.NONE)
            .texOffs(313, 178).addBox(-43.0F, -37.0F, -7.4F, 6.6F, 6.0F, 0.8F, CubeDeformation.NONE)
            .texOffs(441, 166).addBox(-44.0F, -21.0F, -9.7F, 8.0F, 10.0F, 0.7F, CubeDeformation.NONE)
            .texOffs(136, 208).addBox(-43.4F, -20.2F, -10.1F, 2.4F, 2.2F, 0.4F, NWEDU)
            .texOffs(425, 177).addBox(-29.25F, 4.75F, -5.0F, 5.5F, 7.5F, 1.0F, CubeDeformation.NONE)
            .texOffs(340, 210).addBox(-27.2F, 7.4F, -5.5F, 1.4F, 2.2F, 0.5F, NWEDU)
            .texOffs(490, 117).addBox(-37.0F, 16.0F, -0.35F, 7.0F, 12.0F, 0.35F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        chairs.addOrReplaceChild("r556", CubeListBuilder.create()
            .texOffs(0, 171).addBox(-5.0F, -15.6F, 35.9F, 6.0F, 8.6F, 0.7F, CubeDeformation.NONE)
            .texOffs(14, 171).addBox(31.0F, -15.6F, 35.9F, 6.0F, 8.6F, 0.7F, CubeDeformation.NONE), PartPose.offsetAndRotation(-1.7716F, 6.2492F, 0.0F, 0.1745F, -1.5708F, 0.0F));
        chairs.addOrReplaceChild("r557", CubeListBuilder.create()
            .texOffs(328, 228).addBox(-5.2498F, -0.28F, -0.28F, 10.4995F, 0.56F, 0.56F, CubeDeformation.NONE), PartPose.offsetAndRotation(-39.6F, -4.2F, -5.3F, -3.1416F, 0.0F, 2.2753F));
        chairs.addOrReplaceChild("r558", CubeListBuilder.create()
            .texOffs(128, 228).addBox(-6.0415F, -0.28F, -0.28F, 12.083F, 0.56F, 0.56F, NSEDU), PartPose.offsetAndRotation(-39.7F, -5.5F, -5.3F, 0.0F, 0.0F, 1.0701F));
        chairs.addOrReplaceChild("r559", CubeListBuilder.create()
            .texOffs(484, 228).addBox(-4.2755F, -0.28F, -0.28F, 8.551F, 0.56F, 0.56F, CubeDeformation.NONE), PartPose.offsetAndRotation(-35.6F, -11.6F, -5.3F, -1.5708F, 0.0F, 1.759F));
        chairs.addOrReplaceChild("r560", CubeListBuilder.create()
            .texOffs(351, 228).addBox(-5.2498F, -0.28F, -0.28F, 10.4995F, 0.56F, 0.56F, CubeDeformation.NONE), PartPose.offsetAndRotation(-39.6F, -4.2F, 1.3F, -3.1416F, 0.0F, 2.2753F));
        chairs.addOrReplaceChild("r561", CubeListBuilder.create()
            .texOffs(154, 228).addBox(-6.0415F, -0.28F, -0.28F, 12.083F, 0.56F, 0.56F, NSEDU), PartPose.offsetAndRotation(-39.7F, -5.5F, 1.3F, 0.0F, 0.0F, 1.0701F));
        chairs.addOrReplaceChild("r562", CubeListBuilder.create()
            .texOffs(0, 229).addBox(-4.2755F, -0.28F, -0.28F, 8.551F, 0.56F, 0.56F, CubeDeformation.NONE), PartPose.offsetAndRotation(-35.6F, -11.6F, 1.3F, -1.5708F, 0.0F, 1.759F));
        chairs.addOrReplaceChild("r563", CubeListBuilder.create()
            .texOffs(336, 210).addBox(-0.2485F, -0.6F, -0.7F, 0.4971F, 0.6F, 1.4F, D), PartPose.offsetAndRotation(-42.0F, -11.9F, -5.3F, -1.5708F, 0.3927F, 0.0F));
        chairs.addOrReplaceChild("r564", CubeListBuilder.create()
            .texOffs(336, 210).addBox(-0.2485F, -0.6F, -0.7F, 0.4971F, 0.6F, 1.4F, D), PartPose.offsetAndRotation(-42.0F, -11.9F, -5.3F, -1.5708F, 1.1781F, 0.0F));
        chairs.addOrReplaceChild("r565", CubeListBuilder.create()
            .texOffs(336, 210).addBox(-0.2485F, -0.6F, -0.7F, 0.4971F, 0.6F, 1.4F, D), PartPose.offsetAndRotation(-42.0F, -11.9F, -5.3F, 1.5708F, 1.1781F, 3.1416F));
        chairs.addOrReplaceChild("r566", CubeListBuilder.create()
            .texOffs(336, 210).addBox(-0.2485F, -0.6F, -0.7F, 0.4971F, 0.6F, 1.4F, D), PartPose.offsetAndRotation(-42.0F, -11.9F, -5.3F, 1.5708F, 0.3927F, 3.1416F));
        chairs.addOrReplaceChild("r567", CubeListBuilder.create()
            .texOffs(336, 210).addBox(-0.2485F, -0.6F, -0.7F, 0.4971F, 0.6F, 1.4F, D), PartPose.offsetAndRotation(-42.0F, -11.9F, -5.3F, 1.5708F, -0.3927F, -3.1416F));
        chairs.addOrReplaceChild("r568", CubeListBuilder.create()
            .texOffs(336, 210).addBox(-0.2485F, -0.6F, -0.7F, 0.4971F, 0.6F, 1.4F, D), PartPose.offsetAndRotation(-42.0F, -11.9F, -5.3F, 1.5708F, -1.1781F, -3.1416F));
        chairs.addOrReplaceChild("r569", CubeListBuilder.create()
            .texOffs(336, 210).addBox(-0.2485F, -0.6F, -0.7F, 0.4971F, 0.6F, 1.4F, D), PartPose.offsetAndRotation(-42.0F, -11.9F, -5.3F, -1.5708F, -1.1781F, 0.0F));
        chairs.addOrReplaceChild("r570", CubeListBuilder.create()
            .texOffs(336, 210).addBox(-0.2485F, -0.6F, -0.7F, 0.4971F, 0.6F, 1.4F, D), PartPose.offsetAndRotation(-42.0F, -11.9F, -5.3F, -1.5708F, -0.3927F, 0.0F));
        chairs.addOrReplaceChild("r571", CubeListBuilder.create()
            .texOffs(363, 234).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-42.0F, -11.2F, -5.3F, 1.5708F, 0.0F, 0.0F));
        chairs.addOrReplaceChild("r572", CubeListBuilder.create()
            .texOffs(363, 234).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-42.0F, -12.6F, -5.3F, -1.5708F, 0.0F, 0.0F));
        chairs.addOrReplaceChild("r573", CubeListBuilder.create()
            .texOffs(374, 228).addBox(-5.2498F, -0.28F, -0.28F, 10.4995F, 0.56F, 0.56F, CubeDeformation.NONE), PartPose.offsetAndRotation(-39.6F, -4.2F, 30.7F, -3.1416F, 0.0F, 2.2753F));
        chairs.addOrReplaceChild("r574", CubeListBuilder.create()
            .texOffs(180, 228).addBox(-6.0415F, -0.28F, -0.28F, 12.083F, 0.56F, 0.56F, NSEDU), PartPose.offsetAndRotation(-39.7F, -5.5F, 30.7F, 0.0F, 0.0F, 1.0701F));
        chairs.addOrReplaceChild("r575", CubeListBuilder.create()
            .texOffs(19, 229).addBox(-4.2755F, -0.28F, -0.28F, 8.551F, 0.56F, 0.56F, CubeDeformation.NONE), PartPose.offsetAndRotation(-35.6F, -11.6F, 30.7F, -1.5708F, 0.0F, 1.759F));
        chairs.addOrReplaceChild("r576", CubeListBuilder.create()
            .texOffs(397, 228).addBox(-5.2498F, -0.28F, -0.28F, 10.4995F, 0.56F, 0.56F, CubeDeformation.NONE), PartPose.offsetAndRotation(-39.6F, -4.2F, 37.3F, -3.1416F, 0.0F, 2.2753F));
        chairs.addOrReplaceChild("r577", CubeListBuilder.create()
            .texOffs(206, 228).addBox(-6.0415F, -0.28F, -0.28F, 12.083F, 0.56F, 0.56F, NSEDU), PartPose.offsetAndRotation(-39.7F, -5.5F, 37.3F, 0.0F, 0.0F, 1.0701F));
        chairs.addOrReplaceChild("r578", CubeListBuilder.create()
            .texOffs(38, 229).addBox(-4.2755F, -0.28F, -0.28F, 8.551F, 0.56F, 0.56F, CubeDeformation.NONE), PartPose.offsetAndRotation(-35.6F, -11.6F, 37.3F, -1.5708F, 0.0F, 1.759F));
        chairs.addOrReplaceChild("r579", CubeListBuilder.create()
            .texOffs(336, 210).addBox(-0.2485F, -0.6F, -0.7F, 0.4971F, 0.6F, 1.4F, D), PartPose.offsetAndRotation(-42.0F, -11.9F, 30.7F, -1.5708F, 0.3927F, 0.0F));
        chairs.addOrReplaceChild("r580", CubeListBuilder.create()
            .texOffs(336, 210).addBox(-0.2485F, -0.6F, -0.7F, 0.4971F, 0.6F, 1.4F, D), PartPose.offsetAndRotation(-42.0F, -11.9F, 30.7F, -1.5708F, 1.1781F, 0.0F));
        chairs.addOrReplaceChild("r581", CubeListBuilder.create()
            .texOffs(336, 210).addBox(-0.2485F, -0.6F, -0.7F, 0.4971F, 0.6F, 1.4F, D), PartPose.offsetAndRotation(-42.0F, -11.9F, 30.7F, 1.5708F, 1.1781F, 3.1416F));
        chairs.addOrReplaceChild("r582", CubeListBuilder.create()
            .texOffs(336, 210).addBox(-0.2485F, -0.6F, -0.7F, 0.4971F, 0.6F, 1.4F, D), PartPose.offsetAndRotation(-42.0F, -11.9F, 30.7F, 1.5708F, 0.3927F, 3.1416F));
        chairs.addOrReplaceChild("r583", CubeListBuilder.create()
            .texOffs(336, 210).addBox(-0.2485F, -0.6F, -0.7F, 0.4971F, 0.6F, 1.4F, D), PartPose.offsetAndRotation(-42.0F, -11.9F, 30.7F, 1.5708F, -0.3927F, -3.1416F));
        chairs.addOrReplaceChild("r584", CubeListBuilder.create()
            .texOffs(336, 210).addBox(-0.2485F, -0.6F, -0.7F, 0.4971F, 0.6F, 1.4F, D), PartPose.offsetAndRotation(-42.0F, -11.9F, 30.7F, 1.5708F, -1.1781F, -3.1416F));
        chairs.addOrReplaceChild("r585", CubeListBuilder.create()
            .texOffs(336, 210).addBox(-0.2485F, -0.6F, -0.7F, 0.4971F, 0.6F, 1.4F, D), PartPose.offsetAndRotation(-42.0F, -11.9F, 30.7F, -1.5708F, -1.1781F, 0.0F));
        chairs.addOrReplaceChild("r586", CubeListBuilder.create()
            .texOffs(336, 210).addBox(-0.2485F, -0.6F, -0.7F, 0.4971F, 0.6F, 1.4F, D), PartPose.offsetAndRotation(-42.0F, -11.9F, 30.7F, -1.5708F, -0.3927F, 0.0F));
        chairs.addOrReplaceChild("r587", CubeListBuilder.create()
            .texOffs(363, 234).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-42.0F, -11.2F, 30.7F, 1.5708F, 0.0F, 0.0F));
        chairs.addOrReplaceChild("r588", CubeListBuilder.create()
            .texOffs(363, 234).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-42.0F, -12.6F, 30.7F, -1.5708F, 0.0F, 0.0F));
        chairs.addOrReplaceChild("r589", CubeListBuilder.create()
            .texOffs(232, 228).addBox(-5.5606F, -0.3F, -0.3F, 11.1212F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-40.0F, -4.6F, 11.8F, 0.0F, 0.0F, 0.9129F));
        chairs.addOrReplaceChild("r590", CubeListBuilder.create()
            .texOffs(256, 228).addBox(-5.5606F, -0.3F, -0.3F, 11.1212F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-40.0F, -4.6F, 11.8F, -3.1416F, 0.0F, 2.2287F));
        chairs.addOrReplaceChild("r591", CubeListBuilder.create()
            .texOffs(280, 228).addBox(-5.5606F, -0.3F, -0.3F, 11.1212F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-40.0F, -4.6F, 20.2F, 0.0F, 0.0F, 0.9129F));
        chairs.addOrReplaceChild("r592", CubeListBuilder.create()
            .texOffs(304, 228).addBox(-5.5606F, -0.3F, -0.3F, 11.1212F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-40.0F, -4.6F, 20.2F, -3.1416F, 0.0F, 2.2287F));
        chairs.addOrReplaceChild("r593", CubeListBuilder.create()
            .texOffs(217, 234).addBox(-0.4556F, -1.1F, -0.35F, 0.9113F, 1.1F, 0.7F, D), PartPose.offsetAndRotation(-40.0F, -10.05F, 16.0F, -1.5708F, 0.3927F, 0.0F));
        chairs.addOrReplaceChild("r594", CubeListBuilder.create()
            .texOffs(221, 234).addBox(-0.4556F, -1.1F, -0.35F, 0.9113F, 1.1F, 0.7F, D), PartPose.offsetAndRotation(-40.0F, -10.05F, 16.0F, -1.5708F, 1.1781F, 0.0F));
        chairs.addOrReplaceChild("r595", CubeListBuilder.create()
            .texOffs(225, 234).addBox(-0.4556F, -1.1F, -0.35F, 0.9113F, 1.1F, 0.7F, D), PartPose.offsetAndRotation(-40.0F, -10.05F, 16.0F, 1.5708F, 1.1781F, 3.1416F));
        chairs.addOrReplaceChild("r596", CubeListBuilder.create()
            .texOffs(229, 234).addBox(-0.4556F, -1.1F, -0.35F, 0.9113F, 1.1F, 0.7F, D), PartPose.offsetAndRotation(-40.0F, -10.05F, 16.0F, 1.5708F, 0.3927F, 3.1416F));
        chairs.addOrReplaceChild("r597", CubeListBuilder.create()
            .texOffs(233, 234).addBox(-0.4556F, -1.1F, -0.35F, 0.9113F, 1.1F, 0.7F, D), PartPose.offsetAndRotation(-40.0F, -10.05F, 16.0F, 1.5708F, -0.3927F, -3.1416F));
        chairs.addOrReplaceChild("r598", CubeListBuilder.create()
            .texOffs(237, 234).addBox(-0.4556F, -1.1F, -0.35F, 0.9113F, 1.1F, 0.7F, D), PartPose.offsetAndRotation(-40.0F, -10.05F, 16.0F, 1.5708F, -1.1781F, -3.1416F));
        chairs.addOrReplaceChild("r599", CubeListBuilder.create()
            .texOffs(241, 234).addBox(-0.4556F, -1.1F, -0.35F, 0.9113F, 1.1F, 0.7F, D), PartPose.offsetAndRotation(-40.0F, -10.05F, 16.0F, -1.5708F, -1.1781F, 0.0F));
        chairs.addOrReplaceChild("r600", CubeListBuilder.create()
            .texOffs(245, 234).addBox(-0.4556F, -1.1F, -0.35F, 0.9113F, 1.1F, 0.7F, D), PartPose.offsetAndRotation(-40.0F, -10.05F, 16.0F, -1.5708F, -0.3927F, 0.0F));
        chairs.addOrReplaceChild("r601", CubeListBuilder.create()
            .texOffs(272, 210).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-40.0F, -9.7F, 16.0F, 1.5708F, 0.0F, 0.0F));
        chairs.addOrReplaceChild("r602", CubeListBuilder.create()
            .texOffs(277, 210).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-40.0F, -10.4F, 16.0F, -1.5708F, 0.0F, 0.0F));
        chairs.addOrReplaceChild("r603", CubeListBuilder.create()
            .texOffs(88, 208).addBox(-0.3521F, -0.85F, -0.9F, 0.7042F, 0.85F, 1.8F, D), PartPose.offsetAndRotation(-40.0F, -11.3F, 16.0F, -1.5708F, 0.3927F, 0.0F));
        chairs.addOrReplaceChild("r604", CubeListBuilder.create()
            .texOffs(94, 208).addBox(-0.3521F, -0.85F, -0.9F, 0.7042F, 0.85F, 1.8F, D), PartPose.offsetAndRotation(-40.0F, -11.3F, 16.0F, -1.5708F, 1.1781F, 0.0F));
        chairs.addOrReplaceChild("r605", CubeListBuilder.create()
            .texOffs(100, 208).addBox(-0.3521F, -0.85F, -0.9F, 0.7042F, 0.85F, 1.8F, D), PartPose.offsetAndRotation(-40.0F, -11.3F, 16.0F, 1.5708F, 1.1781F, 3.1416F));
        chairs.addOrReplaceChild("r606", CubeListBuilder.create()
            .texOffs(106, 208).addBox(-0.3521F, -0.85F, -0.9F, 0.7042F, 0.85F, 1.8F, D), PartPose.offsetAndRotation(-40.0F, -11.3F, 16.0F, 1.5708F, 0.3927F, 3.1416F));
        chairs.addOrReplaceChild("r607", CubeListBuilder.create()
            .texOffs(112, 208).addBox(-0.3521F, -0.85F, -0.9F, 0.7042F, 0.85F, 1.8F, D), PartPose.offsetAndRotation(-40.0F, -11.3F, 16.0F, 1.5708F, -0.3927F, -3.1416F));
        chairs.addOrReplaceChild("r608", CubeListBuilder.create()
            .texOffs(118, 208).addBox(-0.3521F, -0.85F, -0.9F, 0.7042F, 0.85F, 1.8F, D), PartPose.offsetAndRotation(-40.0F, -11.3F, 16.0F, 1.5708F, -1.1781F, -3.1416F));
        chairs.addOrReplaceChild("r609", CubeListBuilder.create()
            .texOffs(124, 208).addBox(-0.3521F, -0.85F, -0.9F, 0.7042F, 0.85F, 1.8F, D), PartPose.offsetAndRotation(-40.0F, -11.3F, 16.0F, -1.5708F, -1.1781F, 0.0F));
        chairs.addOrReplaceChild("r610", CubeListBuilder.create()
            .texOffs(130, 208).addBox(-0.3521F, -0.85F, -0.9F, 0.7042F, 0.85F, 1.8F, D), PartPose.offsetAndRotation(-40.0F, -11.3F, 16.0F, -1.5708F, -0.3927F, 0.0F));
        chairs.addOrReplaceChild("r611", CubeListBuilder.create()
            .texOffs(249, 234).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-40.0F, -10.4F, 16.0F, 1.5708F, 0.0F, 0.0F));
        chairs.addOrReplaceChild("r612", CubeListBuilder.create()
            .texOffs(253, 234).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-40.0F, -12.2F, 16.0F, -1.5708F, 0.0F, 0.0F));
        chairs.addOrReplaceChild("r613", CubeListBuilder.create()
            .texOffs(257, 234).addBox(-0.4556F, -1.1F, -0.35F, 0.9113F, 1.1F, 0.7F, D), PartPose.offsetAndRotation(-40.0F, -12.55F, 16.0F, -1.5708F, 0.3927F, 0.0F));
        chairs.addOrReplaceChild("r614", CubeListBuilder.create()
            .texOffs(261, 234).addBox(-0.4556F, -1.1F, -0.35F, 0.9113F, 1.1F, 0.7F, D), PartPose.offsetAndRotation(-40.0F, -12.55F, 16.0F, -1.5708F, 1.1781F, 0.0F));
        chairs.addOrReplaceChild("r615", CubeListBuilder.create()
            .texOffs(265, 234).addBox(-0.4556F, -1.1F, -0.35F, 0.9113F, 1.1F, 0.7F, D), PartPose.offsetAndRotation(-40.0F, -12.55F, 16.0F, 1.5708F, 1.1781F, 3.1416F));
        chairs.addOrReplaceChild("r616", CubeListBuilder.create()
            .texOffs(269, 234).addBox(-0.4556F, -1.1F, -0.35F, 0.9113F, 1.1F, 0.7F, D), PartPose.offsetAndRotation(-40.0F, -12.55F, 16.0F, 1.5708F, 0.3927F, 3.1416F));
        chairs.addOrReplaceChild("r617", CubeListBuilder.create()
            .texOffs(273, 234).addBox(-0.4556F, -1.1F, -0.35F, 0.9113F, 1.1F, 0.7F, D), PartPose.offsetAndRotation(-40.0F, -12.55F, 16.0F, 1.5708F, -0.3927F, -3.1416F));
        chairs.addOrReplaceChild("r618", CubeListBuilder.create()
            .texOffs(277, 234).addBox(-0.4556F, -1.1F, -0.35F, 0.9113F, 1.1F, 0.7F, D), PartPose.offsetAndRotation(-40.0F, -12.55F, 16.0F, 1.5708F, -1.1781F, -3.1416F));
        chairs.addOrReplaceChild("r619", CubeListBuilder.create()
            .texOffs(281, 234).addBox(-0.4556F, -1.1F, -0.35F, 0.9113F, 1.1F, 0.7F, D), PartPose.offsetAndRotation(-40.0F, -12.55F, 16.0F, -1.5708F, -1.1781F, 0.0F));
        chairs.addOrReplaceChild("r620", CubeListBuilder.create()
            .texOffs(285, 234).addBox(-0.4556F, -1.1F, -0.35F, 0.9113F, 1.1F, 0.7F, D), PartPose.offsetAndRotation(-40.0F, -12.55F, 16.0F, -1.5708F, -0.3927F, 0.0F));
        chairs.addOrReplaceChild("r621", CubeListBuilder.create()
            .texOffs(282, 210).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-40.0F, -12.2F, 16.0F, 1.5708F, 0.0F, 0.0F));
        chairs.addOrReplaceChild("r622", CubeListBuilder.create()
            .texOffs(287, 210).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-40.0F, -12.9F, 16.0F, -1.5708F, 0.0F, 0.0F));
        chairs.addOrReplaceChild("r623", CubeListBuilder.create()
            .texOffs(289, 234).addBox(-0.2485F, -0.6F, -0.6F, 0.4971F, 0.6F, 1.2F, D), PartPose.offsetAndRotation(-37.6F, -10.3F, 12.8F, -1.5708F, 0.3927F, 0.0F));
        chairs.addOrReplaceChild("r624", CubeListBuilder.create()
            .texOffs(293, 234).addBox(-0.2485F, -0.6F, -0.6F, 0.4971F, 0.6F, 1.2F, D), PartPose.offsetAndRotation(-37.6F, -10.3F, 12.8F, -1.5708F, 1.1781F, 0.0F));
        chairs.addOrReplaceChild("r625", CubeListBuilder.create()
            .texOffs(297, 234).addBox(-0.2485F, -0.6F, -0.6F, 0.4971F, 0.6F, 1.2F, D), PartPose.offsetAndRotation(-37.6F, -10.3F, 12.8F, 1.5708F, 1.1781F, 3.1416F));
        chairs.addOrReplaceChild("r626", CubeListBuilder.create()
            .texOffs(301, 234).addBox(-0.2485F, -0.6F, -0.6F, 0.4971F, 0.6F, 1.2F, D), PartPose.offsetAndRotation(-37.6F, -10.3F, 12.8F, 1.5708F, 0.3927F, 3.1416F));
        chairs.addOrReplaceChild("r627", CubeListBuilder.create()
            .texOffs(305, 234).addBox(-0.2485F, -0.6F, -0.6F, 0.4971F, 0.6F, 1.2F, D), PartPose.offsetAndRotation(-37.6F, -10.3F, 12.8F, 1.5708F, -0.3927F, -3.1416F));
        chairs.addOrReplaceChild("r628", CubeListBuilder.create()
            .texOffs(309, 234).addBox(-0.2485F, -0.6F, -0.6F, 0.4971F, 0.6F, 1.2F, D), PartPose.offsetAndRotation(-37.6F, -10.3F, 12.8F, 1.5708F, -1.1781F, -3.1416F));
        chairs.addOrReplaceChild("r629", CubeListBuilder.create()
            .texOffs(313, 234).addBox(-0.2485F, -0.6F, -0.6F, 0.4971F, 0.6F, 1.2F, D), PartPose.offsetAndRotation(-37.6F, -10.3F, 12.8F, -1.5708F, -1.1781F, 0.0F));
        chairs.addOrReplaceChild("r630", CubeListBuilder.create()
            .texOffs(317, 234).addBox(-0.2485F, -0.6F, -0.6F, 0.4971F, 0.6F, 1.2F, D), PartPose.offsetAndRotation(-37.6F, -10.3F, 12.8F, -1.5708F, -0.3927F, 0.0F));
        chairs.addOrReplaceChild("r631", CubeListBuilder.create()
            .texOffs(366, 234).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-37.6F, -9.7F, 12.8F, 1.5708F, 0.0F, 0.0F));
        chairs.addOrReplaceChild("r632", CubeListBuilder.create()
            .texOffs(369, 234).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-37.6F, -10.9F, 12.8F, -1.5708F, 0.0F, 0.0F));
    }

    private static void jacks(PartDefinition root) {
        PartDefinition jacks = root.addOrReplaceChild("jacks", CubeListBuilder.create()
            .texOffs(492, 166).addBox(10.9F, 0.0F, 64.9F, 2.2F, 8.0F, 2.2F, CubeDeformation.NONE)
            .texOffs(501, 166).addBox(-13.1F, 0.0F, 64.9F, 2.2F, 8.0F, 2.2F, CubeDeformation.NONE), PartPose.offset(0.0F, 8.0F, 0.0F));
        jacks.addOrReplaceChild("r633", CubeListBuilder.create()
            .texOffs(57, 229).addBox(-4.4F, -0.7F, -0.2899F, 8.8F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(12.0F, 10.8F, 66.0F, -1.1781F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r634", CubeListBuilder.create()
            .texOffs(57, 229).addBox(-4.4F, -0.7F, -0.2899F, 8.8F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(12.0F, 10.8F, 66.0F, -0.3927F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r635", CubeListBuilder.create()
            .texOffs(57, 229).addBox(-4.4F, -0.7F, -0.2899F, 8.8F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(12.0F, 10.8F, 66.0F, 0.3927F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r636", CubeListBuilder.create()
            .texOffs(57, 229).addBox(-4.4F, -0.7F, -0.2899F, 8.8F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(12.0F, 10.8F, 66.0F, 1.1781F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r637", CubeListBuilder.create()
            .texOffs(57, 229).addBox(-4.4F, -0.7F, -0.2899F, 8.8F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(12.0F, 10.8F, 66.0F, 1.9635F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r638", CubeListBuilder.create()
            .texOffs(57, 229).addBox(-4.4F, -0.7F, -0.2899F, 8.8F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(12.0F, 10.8F, 66.0F, 2.7489F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r639", CubeListBuilder.create()
            .texOffs(57, 229).addBox(-4.4F, -0.7F, -0.2899F, 8.8F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(12.0F, 10.8F, 66.0F, -2.7489F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r640", CubeListBuilder.create()
            .texOffs(57, 229).addBox(-4.4F, -0.7F, -0.2899F, 8.8F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(12.0F, 10.8F, 66.0F, -1.9635F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r641", CubeListBuilder.create()
            .texOffs(122, 192).addBox(10.0F, -68.0F, -0.9F, 4.0F, 4.0F, 0.9F, CubeDeformation.NONE)
            .texOffs(430, 196).addBox(-14.0F, -68.0F, -0.9F, 4.0F, 4.0F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 16.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        jacks.addOrReplaceChild("r642", CubeListBuilder.create()
            .texOffs(57, 229).addBox(-4.4F, -0.7F, -0.2899F, 8.8F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(-12.0F, 10.8F, 66.0F, -1.1781F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r643", CubeListBuilder.create()
            .texOffs(57, 229).addBox(-4.4F, -0.7F, -0.2899F, 8.8F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(-12.0F, 10.8F, 66.0F, -0.3927F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r644", CubeListBuilder.create()
            .texOffs(57, 229).addBox(-4.4F, -0.7F, -0.2899F, 8.8F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(-12.0F, 10.8F, 66.0F, 0.3927F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r645", CubeListBuilder.create()
            .texOffs(57, 229).addBox(-4.4F, -0.7F, -0.2899F, 8.8F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(-12.0F, 10.8F, 66.0F, 1.1781F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r646", CubeListBuilder.create()
            .texOffs(57, 229).addBox(-4.4F, -0.7F, -0.2899F, 8.8F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(-12.0F, 10.8F, 66.0F, 1.9635F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r647", CubeListBuilder.create()
            .texOffs(57, 229).addBox(-4.4F, -0.7F, -0.2899F, 8.8F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(-12.0F, 10.8F, 66.0F, 2.7489F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r648", CubeListBuilder.create()
            .texOffs(57, 229).addBox(-4.4F, -0.7F, -0.2899F, 8.8F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(-12.0F, 10.8F, 66.0F, -2.7489F, 0.0F, 1.5708F));
        jacks.addOrReplaceChild("r649", CubeListBuilder.create()
            .texOffs(57, 229).addBox(-4.4F, -0.7F, -0.2899F, 8.8F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(-12.0F, 10.8F, 66.0F, -1.9635F, 0.0F, 1.5708F));
    }
}
