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
 * Sport Bike: the same model as {@code blockbench/sport_bike.bbmodel}. Both are written, with the texture
 * {@code textures/entity/car/sport_bike.png}, by {@code tools/models/build.py sport_bike}: change the model there and run it again. (An
 * export from Blockbench works here too; this one also leaves out the faces nobody can see.) See {@link CarModel} for what
 * each bone is for; a {@code detail} part holds what's too small to see from far away.
 */
public final class SportBikeModel {
    private static final Set<Direction> D = EnumSet.of(Direction.DOWN);
    private static final Set<Direction> N = EnumSet.of(Direction.NORTH);
    private static final Set<Direction> NDU = EnumSet.of(Direction.NORTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NS = EnumSet.of(Direction.NORTH, Direction.SOUTH);
    private static final Set<Direction> NSDU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NSED = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NSEDU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NSWDU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> NSWE = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST);
    private static final Set<Direction> NSWED = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> NSWEU = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP);
    private static final Set<Direction> NWEDU = EnumSet.of(Direction.NORTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> S = EnumSet.of(Direction.SOUTH);
    private static final Set<Direction> SD = EnumSet.of(Direction.SOUTH, Direction.DOWN);
    private static final Set<Direction> SDU = EnumSet.of(Direction.SOUTH, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SE = EnumSet.of(Direction.SOUTH, Direction.EAST);
    private static final Set<Direction> SED = EnumSet.of(Direction.SOUTH, Direction.EAST, Direction.DOWN);
    private static final Set<Direction> SWDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> SWEDU = EnumSet.of(Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP);
    private static final Set<Direction> W = EnumSet.of(Direction.WEST);

    private SportBikeModel() {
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
        fork(root);
        wheelRl(root);
        return LayerDefinition.create(mesh, 128, 128);
    }

    private static void body(PartDefinition root) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(14, 69).addBox(-3.4F, -14.4F, -7.4F, 6.8F, 1.8F, 0.0F, N)
            .texOffs(0, 44).addBox(-3.4F, -16.8F, -7.4F, 6.8F, 2.4F, 0.0F, N), PartPose.offset(0.0F, 24.0F, 0.0F));
        body.addOrReplaceChild("r1", CubeListBuilder.create()
            .texOffs(24, 81).addBox(-1.5333F, -0.5446F, 0.0F, 3.1918F, 1.5285F, 0.0F, N), PartPose.offsetAndRotation(-1.65F, -12.775F, -16.5F, 2.6762F, -0.8477F, 2.8558F));
        body.addOrReplaceChild("r2", CubeListBuilder.create()
            .texOffs(31, 81).addBox(-1.6585F, -0.5446F, 0.0F, 3.1918F, 1.5285F, 0.0F, N), PartPose.offsetAndRotation(1.65F, -12.775F, -16.5F, 2.6762F, 0.8477F, -2.8558F));
        body.addOrReplaceChild("r3", CubeListBuilder.create()
            .texOffs(38, 81).addBox(-1.6648F, -0.735F, 0.0F, 3.1812F, 1.9551F, 0.0F, N), PartPose.offsetAndRotation(-2.15F, -13.9F, -16.5F, 0.2386F, 0.8341F, 0.2508F));
        body.addOrReplaceChild("r4", CubeListBuilder.create()
            .texOffs(45, 81).addBox(-1.5164F, -0.735F, 0.0F, 3.1812F, 1.9551F, 0.0F, N), PartPose.offsetAndRotation(2.15F, -13.9F, -16.5F, 0.2386F, -0.8341F, -0.2508F));
        body.addOrReplaceChild("r5", CubeListBuilder.create()
            .texOffs(52, 81).addBox(-1.6773F, -1.2948F, 0.0F, 3.2476F, 1.9743F, 0.0F, N), PartPose.offsetAndRotation(-1.8F, -15.225F, -16.5F, -0.2615F, 0.8018F, 0.2513F));
        body.addOrReplaceChild("r6", CubeListBuilder.create()
            .texOffs(59, 81).addBox(-1.5703F, -1.2948F, 0.0F, 3.2476F, 1.9743F, 0.0F, N), PartPose.offsetAndRotation(1.8F, -15.225F, -16.5F, -0.2615F, -0.8018F, -0.2513F));
        body.addOrReplaceChild("r7", CubeListBuilder.create()
            .texOffs(16, 55).addBox(-1.7454F, -1.3906F, 0.0F, 3.2751F, 2.0859F, 0.0F, N), PartPose.offsetAndRotation(-0.7F, -16.0F, -16.5F, -0.3268F, 0.8025F, 0.852F));
        body.addOrReplaceChild("r8", CubeListBuilder.create()
            .texOffs(23, 55).addBox(-1.5297F, -1.3906F, 0.0F, 3.2751F, 2.0859F, 0.0F, N), PartPose.offsetAndRotation(0.7F, -16.0F, -16.5F, -0.3268F, -0.8025F, -0.852F));
        body.addOrReplaceChild("r9", CubeListBuilder.create()
            .texOffs(24, 49).addBox(-2.0389F, -0.9086F, 0.0F, 4.1065F, 2.0673F, 0.0F, N), PartPose.offsetAndRotation(-3.05F, -12.175F, -13.7F, 2.5275F, -1.1583F, 3.031F));
        body.addOrReplaceChild("r10", CubeListBuilder.create()
            .texOffs(33, 49).addBox(-2.0677F, -0.9086F, 0.0F, 4.1065F, 2.0673F, 0.0F, N), PartPose.offsetAndRotation(3.05F, -12.175F, -13.7F, 2.5275F, 1.1583F, -3.031F));
        body.addOrReplaceChild("r11", CubeListBuilder.create()
            .texOffs(42, 49).addBox(-2.1333F, -1.1753F, 0.0F, 4.192F, 2.7425F, 0.0F, N), PartPose.offsetAndRotation(-3.8F, -14.05F, -13.7F, 0.4948F, 1.1321F, 0.4543F));
        body.addOrReplaceChild("r12", CubeListBuilder.create()
            .texOffs(0, 50).addBox(-2.0587F, -1.1753F, 0.0F, 4.192F, 2.7425F, 0.0F, N), PartPose.offsetAndRotation(3.8F, -14.05F, -13.7F, 0.4948F, -1.1321F, -0.4543F));
        body.addOrReplaceChild("r13", CubeListBuilder.create()
            .texOffs(69, 51).addBox(-1.9794F, -1.1077F, 0.0F, 3.9187F, 2.4101F, 0.0F, N), PartPose.offsetAndRotation(-3.325F, -16.2F, -13.7F, 0.1467F, 1.1207F, 0.707F));
        body.addOrReplaceChild("r14", CubeListBuilder.create()
            .texOffs(77, 51).addBox(-1.9394F, -1.1077F, 0.0F, 3.9187F, 2.4101F, 0.0F, N), PartPose.offsetAndRotation(3.325F, -16.2F, -13.7F, 0.1467F, -1.1207F, -0.707F));
        body.addOrReplaceChild("r15", CubeListBuilder.create()
            .texOffs(0, 30).addBox(-2.2769F, -1.9733F, 0.0F, 4.3483F, 3.3352F, 0.0F, N), PartPose.offsetAndRotation(-1.375F, -17.475F, -13.7F, -0.6197F, 1.1269F, 0.67F));
        body.addOrReplaceChild("r16", CubeListBuilder.create()
            .texOffs(9, 30).addBox(-2.0714F, -1.9733F, 0.0F, 4.3483F, 3.3352F, 0.0F, N), PartPose.offsetAndRotation(1.375F, -17.475F, -13.7F, -0.6197F, -1.1269F, -0.67F));
        body.addOrReplaceChild("r17", CubeListBuilder.create()
            .texOffs(63, 48).addBox(-2.4294F, -1.0734F, 0.0F, 4.8083F, 2.1073F, 0.0F, N), PartPose.offsetAndRotation(-4.0F, -11.45F, -9.8F, -0.4137F, 1.297F, -1.0425F));
        body.addOrReplaceChild("r18", CubeListBuilder.create()
            .texOffs(73, 48).addBox(-2.3788F, -1.0734F, 0.0F, 4.8083F, 2.1073F, 0.0F, N), PartPose.offsetAndRotation(4.0F, -11.45F, -9.8F, -0.4137F, -1.297F, 1.0425F));
        body.addOrReplaceChild("r19", CubeListBuilder.create()
            .texOffs(110, 28).addBox(-2.5893F, -1.6578F, 0.0F, 5.1308F, 3.1242F, 0.0F, N), PartPose.offsetAndRotation(-4.675F, -13.8F, -9.8F, -1.182F, 1.336F, -1.2416F));
        body.addOrReplaceChild("r20", CubeListBuilder.create()
            .texOffs(51, 29).addBox(-2.5415F, -1.6578F, 0.0F, 5.1308F, 3.1242F, 0.0F, N), PartPose.offsetAndRotation(4.675F, -13.8F, -9.8F, -1.182F, -1.336F, 1.2416F));
        body.addOrReplaceChild("r21", CubeListBuilder.create()
            .texOffs(117, 45).addBox(-2.4797F, -1.0756F, 0.0F, 5.0082F, 2.3485F, 0.0F, N), PartPose.offsetAndRotation(-4.225F, -16.275F, -9.8F, -1.532F, 1.3306F, -1.0391F));
        body.addOrReplaceChild("r22", CubeListBuilder.create()
            .texOffs(52, 48).addBox(-2.5285F, -1.0756F, 0.0F, 5.0082F, 2.3485F, 0.0F, N), PartPose.offsetAndRotation(4.225F, -16.275F, -9.8F, -1.532F, -1.3306F, 1.0391F));
        body.addOrReplaceChild("r23", CubeListBuilder.create()
            .texOffs(67, 45).addBox(-2.7631F, -1.0523F, 0.0F, 6.0269F, 2.9454F, 0.0F, N), PartPose.offsetAndRotation(-2.5F, -17.575F, -9.8F, -1.7805F, 0.9992F, -0.4416F));
        body.addOrReplaceChild("r24", CubeListBuilder.create()
            .texOffs(80, 45).addBox(-3.2638F, -1.0523F, 0.0F, 6.0269F, 2.9454F, 0.0F, N), PartPose.offsetAndRotation(2.5F, -17.575F, -9.8F, -1.7805F, -0.9992F, 0.4416F));
        body.addOrReplaceChild("r25", CubeListBuilder.create()
            .texOffs(98, 69).addBox(-3.6547F, -1.3044F, 0.0F, 6.4414F, 1.9675F, 0.0F, N), PartPose.offsetAndRotation(-4.625F, -10.125F, -8.0F, -1.2662F, 0.618F, -1.6411F));
        body.addOrReplaceChild("r26", CubeListBuilder.create()
            .texOffs(111, 69).addBox(-2.7867F, -1.3044F, 0.0F, 6.4414F, 1.9675F, 0.0F, N), PartPose.offsetAndRotation(4.625F, -10.125F, -8.0F, -1.2662F, -0.618F, 1.6411F));
        body.addOrReplaceChild("r27", CubeListBuilder.create()
            .texOffs(62, 29).addBox(-2.7889F, -2.1663F, 0.0F, 4.7346F, 3.2121F, 0.0F, N), PartPose.offsetAndRotation(-4.75F, -12.5F, -8.0F, -1.5787F, 0.9259F, -1.4623F));
        body.addOrReplaceChild("r28", CubeListBuilder.create()
            .texOffs(72, 29).addBox(-1.9458F, -2.1663F, 0.0F, 4.7346F, 3.2121F, 0.0F, N), PartPose.offsetAndRotation(4.75F, -12.5F, -8.0F, -1.5787F, -0.9259F, 1.4623F));
        body.addOrReplaceChild("r29", CubeListBuilder.create()
            .texOffs(12, 77).addBox(-2.382F, -0.8827F, 0.0F, 4.716F, 1.6679F, 0.0F, N), PartPose.offsetAndRotation(-3.3F, -5.025F, -5.0F, -0.8238F, 0.8424F, -1.808F));
        body.addOrReplaceChild("r30", CubeListBuilder.create()
            .texOffs(22, 77).addBox(-2.334F, -0.8827F, 0.0F, 4.716F, 1.6679F, 0.0F, N), PartPose.offsetAndRotation(3.3F, -5.025F, -5.0F, -0.8238F, -0.8424F, 1.808F));
        body.addOrReplaceChild("r31", CubeListBuilder.create()
            .texOffs(93, 45).addBox(-2.3839F, -1.4017F, 0.0F, 5.6295F, 2.8022F, 0.0F, N), PartPose.offsetAndRotation(-4.475F, -7.675F, -5.0F, 1.5395F, -0.0003F, 1.3404F));
        body.addOrReplaceChild("r32", CubeListBuilder.create()
            .texOffs(105, 45).addBox(-3.2457F, -1.4017F, 0.0F, 5.6295F, 2.8022F, 0.0F, N), PartPose.offsetAndRotation(4.475F, -7.675F, -5.0F, 1.5395F, 0.0003F, -1.3404F));
        body.addOrReplaceChild("r33", CubeListBuilder.create()
            .texOffs(83, 48).addBox(-2.235F, -1.4243F, 0.0F, 4.589F, 2.8339F, 0.0F, N), PartPose.offsetAndRotation(-4.675F, -11.75F, -5.0F, 1.6826F, 0.0035F, 1.7045F));
        body.addOrReplaceChild("r34", CubeListBuilder.create()
            .texOffs(93, 48).addBox(-2.3541F, -1.4243F, 0.0F, 4.589F, 2.8339F, 0.0F, N), PartPose.offsetAndRotation(4.675F, -11.75F, -5.0F, 1.6826F, -0.0035F, -1.7045F));
        body.addOrReplaceChild("r35", CubeListBuilder.create()
            .texOffs(23, 63).addBox(-3.7641F, -0.9363F, 0.0F, 7.5356F, 1.9802F, 0.0F, N), PartPose.offsetAndRotation(-2.9F, -3.725F, 0.1F, -1.5976F, 1.5036F, -2.4395F));
        body.addOrReplaceChild("r36", CubeListBuilder.create()
            .texOffs(39, 63).addBox(-3.7714F, -0.9363F, 0.0F, 7.5356F, 1.9802F, 0.0F, N), PartPose.offsetAndRotation(2.9F, -3.725F, 0.1F, -1.5976F, -1.5036F, 2.4395F));
        body.addOrReplaceChild("r37", CubeListBuilder.create()
            .texOffs(103, 9).addBox(-3.9914F, -2.3548F, 0.0F, 8.0224F, 4.9818F, 0.0F, N), PartPose.offsetAndRotation(-4.075F, -6.675F, 0.1F, -2.0092F, 1.4341F, -2.2071F));
        body.addOrReplaceChild("r38", CubeListBuilder.create()
            .texOffs(28, 12).addBox(-4.031F, -2.3548F, 0.0F, 8.0224F, 4.9818F, 0.0F, N), PartPose.offsetAndRotation(4.075F, -6.675F, 0.1F, -2.0092F, -1.4341F, 2.2071F));
        body.addOrReplaceChild("r39", CubeListBuilder.create()
            .texOffs(45, 12).addBox(-3.9899F, -2.0562F, 0.0F, 7.9856F, 4.226F, 0.0F, N), PartPose.offsetAndRotation(-4.25F, -11.05F, 0.1F, -2.2446F, 1.4141F, -2.0932F));
        body.addOrReplaceChild("r40", CubeListBuilder.create()
            .texOffs(103, 14).addBox(-3.9956F, -2.0562F, 0.0F, 7.9856F, 4.226F, 0.0F, N), PartPose.offsetAndRotation(4.25F, -11.05F, 0.1F, -2.2446F, -1.4141F, 2.0932F));
        body.addOrReplaceChild("r41", CubeListBuilder.create()
            .texOffs(44, 37).addBox(-5.2F, -1.1F, 0.0F, 9.6F, 2.1F, 0.06F, NS), PartPose.offsetAndRotation(3.1F, -8.2F, 3.8F, 3.1416F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r42", CubeListBuilder.create()
            .texOffs(0, 38).addBox(-5.2F, -1.0F, 0.0F, 9.6F, 2.1F, 0.06F, NS), PartPose.offsetAndRotation(-3.1F, -8.2F, 3.8F, -3.1416F, 0.0F, -1.5708F));
        body.addOrReplaceChild("r43", CubeListBuilder.create()
            .texOffs(0, 15).addBox(-3.7611F, -2.3991F, 0.0F, 7.5168F, 4.5983F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -3.05F, 0.1F, 1.107F, -1.5406F, 0.4636F));
        body.addOrReplaceChild("r44", CubeListBuilder.create()
            .texOffs(98, 28).addBox(-2.9F, -1.8439F, 0.0F, 5.8F, 3.6878F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -4.4F, -5.0F, 0.8622F, 0.0F, 0.0F));
        body.addOrReplaceChild("r45", CubeListBuilder.create()
            .texOffs(101, 51).addBox(-1.8304F, -1.2654F, 0.0F, 3.6816F, 2.3698F, 0.0F, N), PartPose.offsetAndRotation(-3.375F, -13.5F, -5.7F, 0.2706F, 1.314F, -0.1641F));
        body.addOrReplaceChild("r46", CubeListBuilder.create()
            .texOffs(109, 51).addBox(-1.8512F, -1.2654F, 0.0F, 3.6816F, 2.3698F, 0.0F, N), PartPose.offsetAndRotation(3.375F, -13.5F, -5.7F, 0.2706F, -1.314F, 0.1641F));
        body.addOrReplaceChild("r47", CubeListBuilder.create()
            .texOffs(117, 51).addBox(-1.7936F, -1.3604F, 0.0F, 3.594F, 2.616F, 0.0F, N), PartPose.offsetAndRotation(-3.725F, -15.75F, -5.7F, 0.1201F, 1.3169F, 0.2237F));
        body.addOrReplaceChild("r48", CubeListBuilder.create()
            .texOffs(18, 52).addBox(-1.8003F, -1.3604F, 0.0F, 3.594F, 2.616F, 0.0F, N), PartPose.offsetAndRotation(3.725F, -15.75F, -5.7F, 0.1201F, -1.3169F, -0.2237F));
        body.addOrReplaceChild("r49", CubeListBuilder.create()
            .texOffs(26, 52).addBox(-1.8314F, -1.231F, 0.0F, 3.6303F, 2.2543F, 0.0F, N), PartPose.offsetAndRotation(-2.9F, -17.75F, -5.7F, -0.3046F, 1.3343F, 0.4382F));
        body.addOrReplaceChild("r50", CubeListBuilder.create()
            .texOffs(34, 52).addBox(-1.7989F, -1.231F, 0.0F, 3.6303F, 2.2543F, 0.0F, N), PartPose.offsetAndRotation(2.9F, -17.75F, -5.7F, -0.3046F, -1.3343F, -0.4382F));
        body.addOrReplaceChild("r51", CubeListBuilder.create()
            .texOffs(42, 52).addBox(-1.8298F, -1.3098F, 0.0F, 3.6369F, 2.424F, 0.0F, N), PartPose.offsetAndRotation(-1.1F, -18.7F, -5.7F, -0.4205F, 1.3711F, 0.9629F));
        body.addOrReplaceChild("r52", CubeListBuilder.create()
            .texOffs(0, 53).addBox(-1.8071F, -1.3098F, 0.0F, 3.6369F, 2.424F, 0.0F, N), PartPose.offsetAndRotation(1.1F, -18.7F, -5.7F, -0.4205F, -1.3711F, -0.9629F));
        body.addOrReplaceChild("r53", CubeListBuilder.create()
            .texOffs(8, 53).addBox(-1.8268F, -1.0658F, 0.0F, 3.688F, 2.3324F, 0.0F, N), PartPose.offsetAndRotation(-3.525F, -13.4F, -2.4F, -2.2667F, 1.3179F, -2.6527F));
        body.addOrReplaceChild("r54", CubeListBuilder.create()
            .texOffs(50, 54).addBox(-1.8613F, -1.0658F, 0.0F, 3.688F, 2.3324F, 0.0F, N), PartPose.offsetAndRotation(3.525F, -13.4F, -2.4F, -2.2667F, -1.3179F, 2.6527F));
        body.addOrReplaceChild("r55", CubeListBuilder.create()
            .texOffs(58, 54).addBox(-1.9394F, -1.1129F, 0.0F, 3.9579F, 2.5189F, 0.0F, N), PartPose.offsetAndRotation(-3.825F, -15.55F, -2.4F, -2.2616F, 1.2182F, -2.1224F));
        body.addOrReplaceChild("r56", CubeListBuilder.create()
            .texOffs(66, 54).addBox(-2.0186F, -1.1129F, 0.0F, 3.9579F, 2.5189F, 0.0F, N), PartPose.offsetAndRotation(3.825F, -15.55F, -2.4F, -2.2616F, -1.2182F, 2.1224F));
        body.addOrReplaceChild("r57", CubeListBuilder.create()
            .texOffs(74, 54).addBox(-1.7994F, -1.2322F, 0.0F, 3.5946F, 2.2536F, 0.0F, N), PartPose.offsetAndRotation(-3.0F, -17.45F, -2.4F, -2.8595F, 1.2423F, -2.0935F));
        body.addOrReplaceChild("r58", CubeListBuilder.create()
            .texOffs(82, 54).addBox(-1.7952F, -1.2322F, 0.0F, 3.5946F, 2.2536F, 0.0F, N), PartPose.offsetAndRotation(3.0F, -17.45F, -2.4F, -2.8595F, -1.2423F, 2.0935F));
        body.addOrReplaceChild("r59", CubeListBuilder.create()
            .texOffs(44, 57).addBox(-1.7146F, -1.2658F, 0.0F, 3.4235F, 2.4331F, 0.0F, N), PartPose.offsetAndRotation(-1.15F, -18.4F, -2.4F, -3.1349F, 1.2122F, -1.7359F));
        body.addOrReplaceChild("r60", CubeListBuilder.create()
            .texOffs(51, 57).addBox(-1.7089F, -1.2658F, 0.0F, 3.4235F, 2.4331F, 0.0F, N), PartPose.offsetAndRotation(1.15F, -18.4F, -2.4F, -3.1349F, -1.2122F, 1.7359F));
        body.addOrReplaceChild("r61", CubeListBuilder.create()
            .texOffs(108, 81).addBox(-1.5287F, -0.687F, 0.0F, 3.2573F, 1.7734F, 0.0F, N), PartPose.offsetAndRotation(-2.7F, -13.1F, 0.4F, -2.2049F, 1.035F, -2.5396F));
        body.addOrReplaceChild("r62", CubeListBuilder.create()
            .texOffs(115, 81).addBox(-1.7285F, -0.687F, 0.0F, 3.2573F, 1.7734F, 0.0F, N), PartPose.offsetAndRotation(2.7F, -13.1F, 0.4F, -2.2049F, -1.035F, 2.5396F));
        body.addOrReplaceChild("r63", CubeListBuilder.create()
            .texOffs(102, 79).addBox(-1.729F, -0.7156F, 0.0F, 3.6622F, 1.7724F, 0.0F, N), PartPose.offsetAndRotation(-2.9F, -14.6F, 0.4F, -2.4517F, 0.8868F, -2.2005F));
        body.addOrReplaceChild("r64", CubeListBuilder.create()
            .texOffs(110, 79).addBox(-1.9332F, -0.7156F, 0.0F, 3.6622F, 1.7724F, 0.0F, N), PartPose.offsetAndRotation(2.9F, -14.6F, 0.4F, -2.4517F, -0.8868F, 2.2005F));
        body.addOrReplaceChild("r65", CubeListBuilder.create()
            .texOffs(118, 79).addBox(-1.7692F, -0.7029F, 0.0F, 3.687F, 1.7318F, 0.0F, N), PartPose.offsetAndRotation(-2.3F, -15.95F, 0.4F, -2.7727F, 0.8093F, -1.9132F));
        body.addOrReplaceChild("r66", CubeListBuilder.create()
            .texOffs(0, 81).addBox(-1.9178F, -0.7029F, 0.0F, 3.687F, 1.7318F, 0.0F, N), PartPose.offsetAndRotation(2.3F, -15.95F, 0.4F, -2.7727F, -0.8093F, 1.9132F));
        body.addOrReplaceChild("r67", CubeListBuilder.create()
            .texOffs(90, 54).addBox(-1.7629F, -1.3155F, 0.0F, 3.5555F, 2.2205F, 0.0F, N), PartPose.offsetAndRotation(-0.9F, -16.65F, 0.4F, 3.0113F, 0.7909F, -1.9183F));
        body.addOrReplaceChild("r68", CubeListBuilder.create()
            .texOffs(98, 54).addBox(-1.7926F, -1.3155F, 0.0F, 3.5555F, 2.2205F, 0.0F, N), PartPose.offsetAndRotation(0.9F, -16.65F, 0.4F, 3.0113F, -0.7909F, 1.9183F));
        body.addOrReplaceChild("r69", CubeListBuilder.create()
            .texOffs(12, 73).addBox(-2.7644F, -0.7505F, 0.0F, 5.5251F, 1.6007F, 0.0F, N), PartPose.offsetAndRotation(-0.75F, -14.85F, 9.0F, -0.1818F, -1.269F, -1.4472F));
        body.addOrReplaceChild("r70", CubeListBuilder.create()
            .texOffs(24, 73).addBox(-2.7607F, -0.7505F, 0.0F, 5.5251F, 1.6007F, 0.0F, N), PartPose.offsetAndRotation(0.75F, -14.85F, 9.0F, -0.1818F, 1.269F, 1.4472F));
        body.addOrReplaceChild("r71", CubeListBuilder.create()
            .texOffs(106, 54).addBox(-1.4F, -0.8F, -0.5F, 2.8F, 1.6F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(7.2F, -19.4F, -11.7F, 0.0F, -0.1745F, 0.0F));
        body.addOrReplaceChild("r72", CubeListBuilder.create()
            .texOffs(114, 54).addBox(-1.4F, -0.8F, -0.5F, 2.8F, 1.6F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-7.2F, -19.4F, -11.7F, 0.0F, 0.1745F, 0.0F));
        PartDefinition body_detail = body.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(109, 88).addBox(-1.2F, -13.4F, -17.6F, 2.4F, 0.4F, 0.0F, N)
            .texOffs(114, 88).addBox(-1.2F, -14.4F, -17.6F, 2.4F, 1.0F, 0.0F, N)
            .texOffs(119, 88).addBox(-1.2F, -15.0F, -17.6F, 2.4F, 0.6F, 0.0F, N)
            .texOffs(30, 89).addBox(-0.7F, -15.2F, -17.6F, 1.4F, 0.2F, 0.0F, N)
            .texOffs(0, 71).addBox(-3.2F, -18.2F, -7.4F, 6.4F, 1.4F, 0.0F, N)
            .texOffs(106, 87).addBox(-2.0F, -18.6F, -7.4F, 4.0F, 0.4F, 0.0F, N)
            .texOffs(14, 87).addBox(-2.9F, -12.7F, 6.4F, 5.8F, 0.9F, 0.0F, N)
            .texOffs(26, 87).addBox(-2.9F, -13.7F, 6.4F, 5.8F, 1.0F, 0.0F, N)
            .texOffs(38, 87).addBox(-2.6F, -14.0F, 6.4F, 5.2F, 0.3F, 0.0F, N)
            .texOffs(70, 88).addBox(-1.6F, -14.1F, 6.4F, 3.2F, 0.1F, 0.0F, N), PartPose.ZERO);
        body_detail.addOrReplaceChild("r73", CubeListBuilder.create()
            .texOffs(109, 67).addBox(-3.4504F, -0.7777F, 0.0F, 6.6685F, 1.3389F, 0.0F, N), PartPose.offsetAndRotation(-3.8F, -8.575F, -8.0F, -0.5565F, 0.5707F, -1.7142F));
        body_detail.addOrReplaceChild("r74", CubeListBuilder.create()
            .texOffs(0, 69).addBox(-3.2181F, -0.7777F, 0.0F, 6.6685F, 1.3389F, 0.0F, N), PartPose.offsetAndRotation(3.8F, -8.575F, -8.0F, -0.5565F, -0.5707F, 1.7142F));
        body_detail.addOrReplaceChild("r75", CubeListBuilder.create()
            .texOffs(118, 86).addBox(-2.4F, -0.5F, 0.0F, 4.8F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -12.9F, 1.6F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r76", CubeListBuilder.create()
            .texOffs(32, 77).addBox(-2.4F, -0.6F, 0.0F, 4.8F, 1.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -14.0F, 1.6F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r77", CubeListBuilder.create()
            .texOffs(79, 87).addBox(-2.2F, -0.4F, 0.0F, 4.4F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -15.0F, 1.6F, -3.1416F, 0.0F, -3.1416F));
        body_detail.addOrReplaceChild("r78", CubeListBuilder.create()
            .texOffs(122, 87).addBox(-1.4F, -0.1333F, 0.0F, 2.8F, 0.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -15.4667F, 1.6F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r79", CubeListBuilder.create()
            .texOffs(65, 71).addBox(-2.7873F, -0.6299F, 0.0F, 5.5967F, 1.3986F, 0.0F, N), PartPose.offsetAndRotation(-2.4F, -12.9F, 9.0F, 0.7289F, -1.3031F, -1.4217F));
        body_detail.addOrReplaceChild("r80", CubeListBuilder.create()
            .texOffs(77, 71).addBox(-2.8095F, -0.6299F, 0.0F, 5.5967F, 1.3986F, 0.0F, N), PartPose.offsetAndRotation(2.4F, -12.9F, 9.0F, 0.7289F, 1.3031F, 1.4217F));
        body_detail.addOrReplaceChild("r81", CubeListBuilder.create()
            .texOffs(89, 71).addBox(-2.8588F, -0.5247F, 0.0F, 5.7038F, 1.0955F, 0.0F, N), PartPose.offsetAndRotation(-2.65F, -13.925F, 9.0F, 1.4284F, 1.288F, 1.7123F));
        body_detail.addOrReplaceChild("r82", CubeListBuilder.create()
            .texOffs(101, 71).addBox(-2.845F, -0.5247F, 0.0F, 5.7038F, 1.0955F, 0.0F, N), PartPose.offsetAndRotation(2.65F, -13.925F, 9.0F, 1.4284F, -1.288F, -1.7123F));
        body_detail.addOrReplaceChild("r83", CubeListBuilder.create()
            .texOffs(113, 71).addBox(-2.7918F, -0.5251F, 0.0F, 5.5694F, 1.065F, 0.0F, N), PartPose.offsetAndRotation(-2.0F, -14.625F, 9.0F, 0.456F, 1.2776F, 1.7076F));
        body_detail.addOrReplaceChild("r84", CubeListBuilder.create()
            .texOffs(0, 73).addBox(-2.7775F, -0.5251F, 0.0F, 5.5694F, 1.065F, 0.0F, N), PartPose.offsetAndRotation(2.0F, -14.625F, 9.0F, 0.456F, -1.2776F, -1.7076F));
        body_detail.addOrReplaceChild("r85", CubeListBuilder.create()
            .texOffs(28, 69).addBox(-3.3469F, -0.8341F, 0.0F, 6.6475F, 1.391F, 0.0F, N), PartPose.offsetAndRotation(-1.6F, -14.75F, 14.5F, 0.4599F, -1.1133F, -1.1655F));
        body_detail.addOrReplaceChild("r86", CubeListBuilder.create()
            .texOffs(42, 69).addBox(-3.3006F, -0.8341F, 0.0F, 6.6475F, 1.391F, 0.0F, N), PartPose.offsetAndRotation(1.6F, -14.75F, 14.5F, 0.4599F, 1.1133F, 1.1655F));
        body_detail.addOrReplaceChild("r87", CubeListBuilder.create()
            .texOffs(56, 69).addBox(-3.2948F, -0.6187F, 0.0F, 6.6703F, 1.0477F, 0.0F, N), PartPose.offsetAndRotation(-1.825F, -15.65F, 14.5F, 1.9306F, 1.1401F, 2.1711F));
        body_detail.addOrReplaceChild("r88", CubeListBuilder.create()
            .texOffs(70, 69).addBox(-3.3755F, -0.6187F, 0.0F, 6.6703F, 1.0477F, 0.0F, N), PartPose.offsetAndRotation(1.825F, -15.65F, 14.5F, 1.9306F, -1.1401F, -2.1711F));
        body_detail.addOrReplaceChild("r89", CubeListBuilder.create()
            .texOffs(13, 71).addBox(-3.1807F, -0.6291F, 0.0F, 6.4314F, 1.0204F, 0.0F, N), PartPose.offsetAndRotation(-1.325F, -16.275F, 14.5F, 1.0437F, 1.1915F, 2.2093F));
        body_detail.addOrReplaceChild("r90", CubeListBuilder.create()
            .texOffs(26, 71).addBox(-3.2507F, -0.6291F, 0.0F, 6.4314F, 1.0204F, 0.0F, N), PartPose.offsetAndRotation(1.325F, -16.275F, 14.5F, 1.0437F, -1.1915F, -2.2093F));
        body_detail.addOrReplaceChild("r91", CubeListBuilder.create()
            .texOffs(39, 71).addBox(-3.1357F, -0.4696F, 0.0F, 6.1982F, 1.3839F, 0.0F, N), PartPose.offsetAndRotation(-0.475F, -16.4875F, 14.5F, -0.5395F, -1.2491F, -1.0866F));
        body_detail.addOrReplaceChild("r92", CubeListBuilder.create()
            .texOffs(52, 71).addBox(-3.0625F, -0.4696F, 0.0F, 6.1982F, 1.3839F, 0.0F, N), PartPose.offsetAndRotation(0.475F, -16.4875F, 14.5F, -0.5395F, 1.2491F, 1.0866F));
        body_detail.addOrReplaceChild("r93", CubeListBuilder.create()
            .texOffs(0, 89).addBox(-1.2F, -0.35F, 0.0F, 2.4F, 0.7F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -15.95F, 17.4F, -3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r94", CubeListBuilder.create()
            .texOffs(5, 89).addBox(-1.2F, -0.35F, 0.0F, 2.4F, 0.7F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -16.65F, 17.4F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r95", CubeListBuilder.create()
            .texOffs(124, 88).addBox(-1.0F, -0.15F, 0.0F, 2.0F, 0.3F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -17.15F, 17.4F, 3.1416F, 0.0F, 3.1416F));
        body_detail.addOrReplaceChild("r96", CubeListBuilder.create()
            .texOffs(33, 89).addBox(-0.5F, -0.0333F, 0.0F, 1.0F, 0.05F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -17.3167F, 17.4F, 3.1416F, 0.0F, 3.1416F));
    }

    private static void trim(PartDefinition root) {
        PartDefinition trim = root.addOrReplaceChild("trim", CubeListBuilder.create()
            .texOffs(121, 28).addBox(1.6F, -6.9F, 10.4F, 1.2F, 1.7F, 2.0F, CubeDeformation.NONE)
            .texOffs(90, 32).addBox(-2.8F, -6.9F, 10.4F, 1.2F, 1.7F, 2.0F, CubeDeformation.NONE)
            .texOffs(0, 0).addBox(-3.0F, -11.0F, -4.4F, 6.0F, 7.0F, 7.8F, CubeDeformation.NONE)
            .texOffs(91, 16).addBox(-2.4F, -12.7F, 16.7F, 4.8F, 3.8F, 0.3F, CubeDeformation.NONE)
            .texOffs(18, 30).addBox(-2.0F, -12.3F, 16.8F, 4.0F, 3.0F, 0.4F, SWEDU), PartPose.offset(0.0F, 24.0F, 0.0F));
        trim.addOrReplaceChild("r97", CubeListBuilder.create()
            .texOffs(74, 0).addBox(-5.1361F, -3.8754F, 0.0F, 10.9256F, 8.1995F, 0.0F, N), PartPose.offsetAndRotation(3.25F, -8.6F, -1.45F, -0.7071F, 1.4804F, -0.6769F));
        trim.addOrReplaceChild("r98", CubeListBuilder.create()
            .texOffs(96, 0).addBox(-5.7895F, -3.8754F, 0.0F, 10.9256F, 8.1995F, 0.0F, N), PartPose.offsetAndRotation(-3.25F, -8.6F, -1.45F, -0.7071F, -1.4804F, 0.6769F));
        trim.addOrReplaceChild("r99", CubeListBuilder.create()
            .texOffs(30, 55).addBox(-1.7013F, -1.2258F, 0.0F, 3.3009F, 2.3638F, 0.0F, N), PartPose.offsetAndRotation(4.4955F, -9.9981F, -7.9194F, 0.3424F, -1.3101F, -0.1072F));
        trim.addOrReplaceChild("r100", CubeListBuilder.create()
            .texOffs(37, 55).addBox(-1.5996F, -1.2258F, 0.0F, 3.3009F, 2.3638F, 0.0F, N), PartPose.offsetAndRotation(-4.4955F, -9.9981F, -7.9194F, 0.3424F, 1.3101F, 0.1072F));
        trim.addOrReplaceChild("r101", CubeListBuilder.create()
            .texOffs(0, 56).addBox(-1.506F, -1.1417F, 0.0F, 3.0186F, 2.2795F, 0.0F, N), PartPose.offsetAndRotation(4.7528F, -12.2643F, -7.9054F, -0.042F, -1.5037F, 0.0195F));
        trim.addOrReplaceChild("r102", CubeListBuilder.create()
            .texOffs(7, 56).addBox(-1.5125F, -1.1417F, 0.0F, 3.0186F, 2.2795F, 0.0F, N), PartPose.offsetAndRotation(-4.7528F, -12.2643F, -7.9054F, -0.042F, 1.5037F, -0.0195F));
        trim.addOrReplaceChild("r103", CubeListBuilder.create()
            .texOffs(103, 48).addBox(-2.3486F, -1.4189F, 0.0F, 4.5049F, 2.9293F, 0.0F, N), PartPose.offsetAndRotation(4.2714F, -7.6496F, -5.0137F, 1.3986F, -0.0211F, -1.2384F));
        trim.addOrReplaceChild("r104", CubeListBuilder.create()
            .texOffs(113, 48).addBox(-2.1563F, -1.4189F, 0.0F, 4.5049F, 2.9293F, 0.0F, N), PartPose.offsetAndRotation(-4.2714F, -7.6496F, -5.0137F, 1.3986F, 0.0211F, 1.2384F));
        trim.addOrReplaceChild("r105", CubeListBuilder.create()
            .texOffs(85, 51).addBox(-1.8733F, -1.4209F, 0.0F, 3.7674F, 2.8263F, 0.0F, N), PartPose.offsetAndRotation(4.7462F, -11.5594F, -4.9929F, 1.6595F, -0.0041F, -1.6897F));
        trim.addOrReplaceChild("r106", CubeListBuilder.create()
            .texOffs(93, 51).addBox(-1.8942F, -1.4209F, 0.0F, 3.7674F, 2.8263F, 0.0F, N), PartPose.offsetAndRotation(-4.7462F, -11.5594F, -4.9929F, 1.6595F, 0.0041F, 1.6897F));
        trim.addOrReplaceChild("r107", CubeListBuilder.create()
            .texOffs(61, 16).addBox(-3.7053F, -2.3746F, 0.0F, 7.3971F, 4.7947F, 0.0F, N), PartPose.offsetAndRotation(4.0865F, -6.6624F, 0.0545F, -2.8373F, -1.5112F, 3.0392F));
        trim.addOrReplaceChild("r108", CubeListBuilder.create()
            .texOffs(76, 16).addBox(-3.6918F, -2.3746F, 0.0F, 7.3971F, 4.7947F, 0.0F, N), PartPose.offsetAndRotation(-4.0865F, -6.6624F, 0.0545F, -2.8373F, 1.5112F, -3.0392F));
        trim.addOrReplaceChild("r109", CubeListBuilder.create()
            .texOffs(16, 17).addBox(-3.6863F, -2.07F, 0.0F, 7.3694F, 4.1356F, 0.0F, N), PartPose.offsetAndRotation(4.3192F, -11.0655F, 0.0567F, 3.0156F, -1.4869F, -3.1343F));
        trim.addOrReplaceChild("r110", CubeListBuilder.create()
            .texOffs(31, 17).addBox(-3.6831F, -2.07F, 0.0F, 7.3694F, 4.1356F, 0.0F, N), PartPose.offsetAndRotation(-4.3192F, -11.0655F, 0.0567F, 3.0156F, 1.4869F, 3.1343F));
        trim.addOrReplaceChild("r111", CubeListBuilder.create()
            .texOffs(122, 54).addBox(-1.2F, 2.9F, -19.5F, 2.4F, 2.3F, 0.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r112", CubeListBuilder.create()
            .texOffs(102, 20).addBox(-5.7786F, -2.5852F, 0.0F, 11.4293F, 3.9772F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -13.8F, 11.9F, 2.8375F, -1.227F, -1.249F));
        trim.addOrReplaceChild("r113", CubeListBuilder.create()
            .texOffs(32, 58).addBox(-1.3716F, -1.2033F, 0.0F, 2.4066F, 2.4129F, 0.0F, N), PartPose.offsetAndRotation(-1.025F, -14.825F, 1.8F, -1.4913F, 0.003F, -0.1211F));
        trim.addOrReplaceChild("r114", CubeListBuilder.create()
            .texOffs(37, 58).addBox(-1.035F, -1.2033F, 0.0F, 2.4066F, 2.4129F, 0.0F, N), PartPose.offsetAndRotation(1.025F, -14.825F, 1.8F, -1.4913F, -0.003F, 0.1211F));
        trim.addOrReplaceChild("r115", CubeListBuilder.create()
            .texOffs(9, 50).addBox(-2.0521F, -1.1809F, 0.0F, 4.1086F, 2.4064F, 0.0F, N), PartPose.offsetAndRotation(-1.175F, -15.125F, 5.0F, -0.3087F, -1.4552F, -1.3661F));
        trim.addOrReplaceChild("r116", CubeListBuilder.create()
            .texOffs(51, 51).addBox(-2.0565F, -1.1809F, 0.0F, 4.1086F, 2.4064F, 0.0F, N), PartPose.offsetAndRotation(1.175F, -15.125F, 5.0F, -0.3087F, 1.4552F, 1.3661F));
        trim.addOrReplaceChild("r117", CubeListBuilder.create()
            .texOffs(66, 79).addBox(-2.1938F, -0.7547F, 0.0F, 4.383F, 1.6085F, 0.0F, N), PartPose.offsetAndRotation(-0.75F, -16.4F, 10.5F, -0.3654F, -1.3741F, -1.3314F));
        trim.addOrReplaceChild("r118", CubeListBuilder.create()
            .texOffs(75, 79).addBox(-2.1892F, -0.7547F, 0.0F, 4.383F, 1.6085F, 0.0F, N), PartPose.offsetAndRotation(0.75F, -16.4F, 10.5F, -0.3654F, 1.3741F, 1.3314F));
        trim.addOrReplaceChild("r119", CubeListBuilder.create()
            .texOffs(85, 28).addBox(-3.1895F, -1.5482F, 0.0F, 6.3646F, 3.3961F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -19.2F, -13.0F, -0.0481F, -0.7842F, -1.5027F));
        trim.addOrReplaceChild("r120", CubeListBuilder.create()
            .texOffs(14, 44).addBox(-3.8945F, -1.0817F, 0.0F, 6.6715F, 2.6833F, 0.0F, N), PartPose.offsetAndRotation(2.225F, -19.2F, -11.85F, 0.8983F, -0.7785F, -1.6286F));
        trim.addOrReplaceChild("r121", CubeListBuilder.create()
            .texOffs(27, 30).addBox(0.65F, -15.3F, -16.9F, 2.5F, 1.8F, 1.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(-3.9753F, 1.9057F, -3.0936F, 0.0F, -0.5236F, -0.2443F));
        trim.addOrReplaceChild("r122", CubeListBuilder.create()
            .texOffs(53, 45).addBox(-2.777F, -1.0817F, 0.0F, 6.6715F, 2.6833F, 0.0F, N), PartPose.offsetAndRotation(-2.225F, -19.2F, -11.85F, 0.8983F, 0.7785F, 1.6286F));
        trim.addOrReplaceChild("r123", CubeListBuilder.create()
            .texOffs(35, 30).addBox(-3.15F, -15.3F, -16.9F, 2.5F, 1.8F, 1.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(3.9753F, 1.9057F, -3.0936F, 0.0F, 0.5236F, 0.2443F));
        trim.addOrReplaceChild("r124", CubeListBuilder.create()
            .texOffs(60, 51).addBox(-2.0F, -19.2F, -10.0F, 4.0F, 2.2F, 0.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -8.4456F, 8.4242F, 0.5934F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r125", CubeListBuilder.create()
            .texOffs(111, 42).addBox(-3.4843F, -0.75F, -0.75F, 6.9685F, 1.5F, 1.5F, NSWED), PartPose.offsetAndRotation(2.8F, -8.4F, 1.7F, -1.5122F, 0.8866F, -1.5254F));
        trim.addOrReplaceChild("r126", CubeListBuilder.create()
            .texOffs(64, 33).addBox(3.8F, -10.0F, -3.2F, 2.4F, 3.0F, 0.4F, CubeDeformation.NONE)
            .texOffs(70, 33).addBox(3.8F, -10.0F, 2.8F, 2.4F, 3.0F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r127", CubeListBuilder.create()
            .texOffs(36, 43).addBox(-3.4843F, -0.75F, -0.75F, 6.9685F, 1.5F, 1.5F, NSWED), PartPose.offsetAndRotation(-2.8F, -8.4F, 1.7F, -1.6294F, 0.8866F, -1.6162F));
        trim.addOrReplaceChild("r128", CubeListBuilder.create()
            .texOffs(68, 25).addBox(-3.6F, -1.9F, -0.6173F, 7.2F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(0.0F, -6.4F, 0.4F, 1.5708F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r129", CubeListBuilder.create()
            .texOffs(0, 26).addBox(-3.6F, -1.9F, -0.6173F, 7.2F, 1.9F, 1.2347F, D), PartPose.offsetAndRotation(0.0F, -6.4F, 0.4F, 2.1991F, 0.0F, -3.1416F));
        trim.addOrReplaceChild("r130", CubeListBuilder.create()
            .texOffs(43, 30).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(3.6F, -6.4F, 0.4F, 0.0F, -1.5708F, 0.0F));
        trim.addOrReplaceChild("r131", CubeListBuilder.create()
            .texOffs(82, 32).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, N), PartPose.offsetAndRotation(-3.6F, -6.4F, 0.4F, 0.0F, 1.5708F, 0.0F));
        trim.addOrReplaceChild("r132", CubeListBuilder.create()
            .texOffs(74, 9).addBox(-3.4F, -3.0F, -0.5F, 6.8F, 6.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -10.0F, -5.9F, 0.1745F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r133", CubeListBuilder.create()
            .texOffs(84, 83).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -8.2F, 5.6F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r134", CubeListBuilder.create()
            .texOffs(84, 83).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -8.55F, 5.6F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r135", CubeListBuilder.create()
            .texOffs(84, 83).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -9.05F, 5.2F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r136", CubeListBuilder.create()
            .texOffs(84, 83).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -9.4F, 5.2F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r137", CubeListBuilder.create()
            .texOffs(84, 83).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -9.9F, 4.8F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r138", CubeListBuilder.create()
            .texOffs(84, 83).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -10.25F, 4.8F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r139", CubeListBuilder.create()
            .texOffs(84, 83).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -10.75F, 4.4F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r140", CubeListBuilder.create()
            .texOffs(84, 83).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -11.1F, 4.4F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r141", CubeListBuilder.create()
            .texOffs(84, 83).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -11.6F, 4.0F, 1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r142", CubeListBuilder.create()
            .texOffs(84, 83).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -11.95F, 4.0F, -1.5708F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r143", CubeListBuilder.create()
            .texOffs(5, 34).addBox(-0.8349F, -1.6F, -6.8F, 1.6699F, 3.2F, 0.3F, NSWDU), PartPose.offsetAndRotation(0.0F, -6.0F, 11.0F, 0.0F, -0.7854F, -1.5708F));
        trim.addOrReplaceChild("r144", CubeListBuilder.create()
            .texOffs(5, 34).addBox(-0.8349F, -1.6F, -6.8F, 1.6699F, 3.2F, 0.3F, NSWDU), PartPose.offsetAndRotation(0.0F, -6.0F, 11.0F, 0.0F, -1.0297F, -1.5708F));
        trim.addOrReplaceChild("r145", CubeListBuilder.create()
            .texOffs(5, 34).addBox(-0.8349F, -1.6F, -6.8F, 1.6699F, 3.2F, 0.3F, S), PartPose.offsetAndRotation(0.0F, -6.0F, 11.0F, 0.0F, -1.2741F, -1.5708F));
        trim.addOrReplaceChild("r146", CubeListBuilder.create()
            .texOffs(5, 34).addBox(-0.8349F, -1.6F, -6.8F, 1.6699F, 3.2F, 0.3F, NSDU), PartPose.offsetAndRotation(0.0F, -6.0F, 11.0F, 0.0F, -1.5184F, -1.5708F));
        trim.addOrReplaceChild("r147", CubeListBuilder.create()
            .texOffs(5, 34).addBox(-0.8349F, -1.6F, -6.8F, 1.6699F, 3.2F, 0.3F, NSDU), PartPose.offsetAndRotation(0.0F, -6.0F, 11.0F, -3.1416F, -1.3788F, 1.5708F));
        trim.addOrReplaceChild("r148", CubeListBuilder.create()
            .texOffs(5, 34).addBox(-0.8349F, -1.6F, -6.8F, 1.6699F, 3.2F, 0.3F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -6.0F, 11.0F, -3.1416F, -1.1345F, 1.5708F));
        trim.addOrReplaceChild("r149", CubeListBuilder.create()
            .texOffs(11, 85).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-4.4F, -7.2098F, 2.0923F, -0.2269F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r150", CubeListBuilder.create()
            .texOffs(94, 57).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-4.4F, -6.265F, 6.1846F, -0.2269F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r151", CubeListBuilder.create()
            .texOffs(100, 57).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-4.4F, -4.5554F, 13.5898F, -2.9147F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r152", CubeListBuilder.create()
            .texOffs(106, 57).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-4.4F, -4.6004F, 13.395F, -0.2269F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r153", CubeListBuilder.create()
            .texOffs(112, 57).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F, N), PartPose.offsetAndRotation(-4.4F, -4.3305F, 14.5642F, -2.9147F, 0.0F, 3.1416F));
        trim.addOrReplaceChild("r154", CubeListBuilder.create()
            .texOffs(97, 32).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(-4.4F, -5.6802F, 8.718F, -0.2269F, 0.0F, 0.0F));
        trim.addOrReplaceChild("r155", CubeListBuilder.create()
            .texOffs(104, 32).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(-4.4F, -5.5677F, 9.2052F, -2.9147F, 0.0F, 3.1416F));
        PartDefinition trim_detail = trim.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(88, 87).addBox(-2.2F, -13.6F, 0.6F, 4.4F, 1.0F, 0.0F, N)
            .texOffs(97, 87).addBox(-2.2F, -14.6F, 0.6F, 4.4F, 1.0F, 0.0F, N)
            .texOffs(114, 87).addBox(-2.0F, -14.9F, 8.4F, 4.0F, 0.9F, 0.0F, N)
            .texOffs(0, 88).addBox(-2.0F, -15.9F, 8.4F, 4.0F, 1.0F, 0.0F, N)
            .texOffs(84, 88).addBox(-1.6F, -16.1F, 8.4F, 3.2F, 0.2F, 0.0F, N)
            .texOffs(64, 57).addBox(4.2F, -14.95F, -14.8F, 1.5F, 1.1F, 1.2F, CubeDeformation.NONE)
            .texOffs(70, 57).addBox(2.0F, -14.75F, 15.6F, 1.5F, 1.1F, 1.2F, CubeDeformation.NONE)
            .texOffs(20, 89).addBox(-4.4F, -14.6F, -14.4F, 1.8F, 0.4F, 0.4F, NSEDU)
            .texOffs(82, 57).addBox(-5.7F, -14.95F, -14.8F, 1.5F, 1.1F, 1.2F, CubeDeformation.NONE)
            .texOffs(25, 89).addBox(-2.2F, -14.4F, 16.0F, 1.8F, 0.4F, 0.4F, NSDU)
            .texOffs(88, 57).addBox(-3.5F, -14.75F, 15.6F, 1.5F, 1.1F, 1.2F, CubeDeformation.NONE)
            .texOffs(58, 33).addBox(-0.6F, -14.4F, -17.4F, 1.2F, 1.6F, 1.4F, CubeDeformation.NONE), PartPose.ZERO);
        trim_detail.addOrReplaceChild("r156", CubeListBuilder.create()
            .texOffs(66, 81).addBox(-1.5618F, -0.6788F, 0.0F, 3.1236F, 1.3577F, 0.0F, N), PartPose.offsetAndRotation(4.75F, -8.1F, -1.5F, 1.7182F, -0.2977F, -1.494F));
        trim_detail.addOrReplaceChild("r157", CubeListBuilder.create()
            .texOffs(73, 81).addBox(-1.5618F, -0.6788F, 0.0F, 3.1236F, 1.3577F, 0.0F, N), PartPose.offsetAndRotation(4.75F, -8.1F, 1.1F, 1.7182F, -0.2977F, -1.494F));
        trim_detail.addOrReplaceChild("r158", CubeListBuilder.create()
            .texOffs(80, 81).addBox(-1.5618F, -0.6788F, 0.0F, 3.1236F, 1.3577F, 0.0F, N), PartPose.offsetAndRotation(-4.75F, -8.1F, -1.5F, 1.7182F, 0.2977F, 1.494F));
        trim_detail.addOrReplaceChild("r159", CubeListBuilder.create()
            .texOffs(87, 81).addBox(-1.5618F, -0.6788F, 0.0F, 3.1236F, 1.3577F, 0.0F, N), PartPose.offsetAndRotation(-4.75F, -8.1F, 1.1F, 1.7182F, 0.2977F, 1.494F));
        trim_detail.addOrReplaceChild("r160", CubeListBuilder.create()
            .texOffs(56, 88).addBox(-1.5912F, -0.4858F, 0.0F, 3.2224F, 0.9847F, 0.0F, N), PartPose.offsetAndRotation(4.1564F, -8.4171F, -7.9263F, 0.1292F, -1.2335F, -0.0124F));
        trim_detail.addOrReplaceChild("r161", CubeListBuilder.create()
            .texOffs(63, 88).addBox(-1.6312F, -0.4858F, 0.0F, 3.2224F, 0.9847F, 0.0F, N), PartPose.offsetAndRotation(-4.1564F, -8.4171F, -7.9263F, 0.1292F, 1.2335F, 0.0124F));
        trim_detail.addOrReplaceChild("r162", CubeListBuilder.create()
            .texOffs(48, 83).addBox(-1.3438F, -0.599F, 0.0F, 2.6568F, 1.3274F, 0.0F, N), PartPose.offsetAndRotation(-2.35F, -13.05F, 1.8F, 0.4335F, 1.2663F, 0.0251F));
        trim_detail.addOrReplaceChild("r163", CubeListBuilder.create()
            .texOffs(54, 83).addBox(-1.313F, -0.599F, 0.0F, 2.6568F, 1.3274F, 0.0F, N), PartPose.offsetAndRotation(2.35F, -13.05F, 1.8F, 0.4335F, -1.2663F, -0.0251F));
        trim_detail.addOrReplaceChild("r164", CubeListBuilder.create()
            .texOffs(60, 83).addBox(-1.3519F, -0.7194F, 0.0F, 2.6879F, 1.3282F, 0.0F, N), PartPose.offsetAndRotation(-2.325F, -14.15F, 1.8F, -0.4429F, 1.249F, 0.0F));
        trim_detail.addOrReplaceChild("r165", CubeListBuilder.create()
            .texOffs(66, 83).addBox(-1.3361F, -0.7194F, 0.0F, 2.6879F, 1.3282F, 0.0F, N), PartPose.offsetAndRotation(2.325F, -14.15F, 1.8F, -0.4429F, -1.249F, 0.0F));
        trim_detail.addOrReplaceChild("r166", CubeListBuilder.create()
            .texOffs(30, 79).addBox(-2.0592F, -0.6483F, 0.0F, 4.1154F, 1.3353F, 0.0F, N), PartPose.offsetAndRotation(-2.65F, -13.2F, 5.0F, 2.2736F, 1.4756F, 1.8766F));
        trim_detail.addOrReplaceChild("r167", CubeListBuilder.create()
            .texOffs(39, 79).addBox(-2.0563F, -0.6483F, 0.0F, 4.1154F, 1.3353F, 0.0F, N), PartPose.offsetAndRotation(2.65F, -13.2F, 5.0F, 2.2736F, -1.4756F, -1.8766F));
        trim_detail.addOrReplaceChild("r168", CubeListBuilder.create()
            .texOffs(48, 79).addBox(-2.0837F, -0.6767F, 0.0F, 4.1693F, 1.3326F, 0.0F, N), PartPose.offsetAndRotation(-2.625F, -14.4F, 5.0F, 1.5027F, 1.4593F, 1.9329F));
        trim_detail.addOrReplaceChild("r169", CubeListBuilder.create()
            .texOffs(57, 79).addBox(-2.0856F, -0.6767F, 0.0F, 4.1693F, 1.3326F, 0.0F, N), PartPose.offsetAndRotation(2.625F, -14.4F, 5.0F, 1.5027F, -1.4593F, -1.9329F));
        trim_detail.addOrReplaceChild("r170", CubeListBuilder.create()
            .texOffs(48, 73).addBox(-2.8F, -0.6F, 0.0F, 5.6F, 1.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -14.6F, 7.0F, 3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r171", CubeListBuilder.create()
            .texOffs(49, 87).addBox(-2.3F, -0.2F, 0.0F, 4.6F, 0.3F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -15.3F, 7.0F, 3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r172", CubeListBuilder.create()
            .texOffs(59, 87).addBox(-2.2861F, -0.4891F, 0.0F, 4.5845F, 0.9172F, 0.0F, N), PartPose.offsetAndRotation(-1.775F, -15.025F, 10.5F, 1.9802F, 1.2886F, 1.6796F));
        trim_detail.addOrReplaceChild("r173", CubeListBuilder.create()
            .texOffs(69, 87).addBox(-2.2984F, -0.4891F, 0.0F, 4.5845F, 0.9172F, 0.0F, N), PartPose.offsetAndRotation(1.775F, -15.025F, 10.5F, 1.9802F, -1.2886F, -1.6796F));
        trim_detail.addOrReplaceChild("r174", CubeListBuilder.create()
            .texOffs(42, 77).addBox(-2.2526F, -0.5856F, 0.0F, 4.5423F, 1.0405F, 0.0F, N), PartPose.offsetAndRotation(-1.7F, -15.875F, 10.5F, 1.3599F, 1.3141F, 1.8065F));
        trim_detail.addOrReplaceChild("r175", CubeListBuilder.create()
            .texOffs(52, 77).addBox(-2.2897F, -0.5856F, 0.0F, 4.5423F, 1.0405F, 0.0F, N), PartPose.offsetAndRotation(1.7F, -15.875F, 10.5F, 1.3599F, -1.3141F, -1.8065F));
        trim_detail.addOrReplaceChild("r176", CubeListBuilder.create()
            .texOffs(8, 88).addBox(-1.8F, -0.4F, 0.0F, 3.6F, 0.8F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -15.6F, 12.6F, 3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r177", CubeListBuilder.create()
            .texOffs(16, 88).addBox(-1.8F, -0.35F, 0.0F, 3.6F, 0.7F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -16.35F, 12.6F, -3.1416F, 0.0F, -3.1416F));
        trim_detail.addOrReplaceChild("r178", CubeListBuilder.create()
            .texOffs(91, 88).addBox(-1.4F, -0.1333F, 0.0F, 2.8F, 0.2F, 0.0F, N), PartPose.offsetAndRotation(0.0F, -16.7667F, 12.6F, 3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r179", CubeListBuilder.create()
            .texOffs(24, 88).addBox(-1.7493F, -0.25F, -0.25F, 3.4986F, 0.5F, 0.5F, NSEDU), PartPose.offsetAndRotation(5.1F, -18.1F, -12.0F, 2.9505F, 0.2307F, 2.4393F));
        trim_detail.addOrReplaceChild("r180", CubeListBuilder.create()
            .texOffs(72, 83).addBox(-1.2F, -0.6F, 0.45F, 2.4F, 1.2F, 0.15F, SE), PartPose.offsetAndRotation(7.2F, -19.4F, -11.7F, 0.0F, -0.1745F, 0.0F));
        trim_detail.addOrReplaceChild("r181", CubeListBuilder.create()
            .texOffs(10, 89).addBox(-0.9F, -0.2F, -0.2F, 1.8F, 0.4F, 0.4F, NSEDU), PartPose.offsetAndRotation(3.5F, -14.4F, -14.2F, -3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r182", CubeListBuilder.create()
            .texOffs(15, 89).addBox(-0.9F, -0.2F, -0.2F, 1.8F, 0.4F, 0.4F, NSDU), PartPose.offsetAndRotation(1.3F, -14.2F, 16.2F, -3.1416F, 0.0F, 3.1416F));
        trim_detail.addOrReplaceChild("r183", CubeListBuilder.create()
            .texOffs(32, 88).addBox(-1.7493F, -0.25F, -0.25F, 3.4986F, 0.5F, 0.5F, NSEDU), PartPose.offsetAndRotation(-5.1F, -18.1F, -12.0F, 0.1911F, 0.2307F, 0.7023F));
        trim_detail.addOrReplaceChild("r184", CubeListBuilder.create()
            .texOffs(78, 83).addBox(-1.2F, -0.6F, 0.45F, 2.4F, 1.2F, 0.15F, SE), PartPose.offsetAndRotation(-7.2F, -19.4F, -11.7F, 0.0F, 0.1745F, 0.0F));
        trim_detail.addOrReplaceChild("r185", CubeListBuilder.create()
            .texOffs(82, 36).addBox(-4.4463F, -0.7F, -0.7F, 8.8927F, 1.4F, 1.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(2.2F, -12.8F, -4.8F, -1.9272F, 1.0248F, -1.8788F));
        trim_detail.addOrReplaceChild("r186", CubeListBuilder.create()
            .texOffs(10, 61).addBox(-5.1749F, -0.4F, -0.4F, 10.3499F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(2.1F, -12.3F, 8.0F, 1.3363F, 1.31F, 1.344F));
        trim_detail.addOrReplaceChild("r187", CubeListBuilder.create()
            .texOffs(20, 38).addBox(-3.9115F, -0.62F, -0.62F, 7.823F, 1.24F, 1.24F, NSDU), PartPose.offsetAndRotation(2.2F, -6.3F, 7.7F, -1.5708F, 1.494F, -1.5708F));
        trim_detail.addOrReplaceChild("r188", CubeListBuilder.create()
            .texOffs(0, 83).addBox(-1.2207F, -0.3F, -0.3F, 2.4413F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(3.8F, -7.7F, 4.8F, 3.1279F, 0.1646F, 3.0585F));
        trim_detail.addOrReplaceChild("r189", CubeListBuilder.create()
            .texOffs(97, 88).addBox(-1.1225F, -0.25F, -0.25F, 2.245F, 0.5F, 0.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(3.3F, -9.5F, 9.6F, 3.1254F, 0.1791F, 3.0509F));
        trim_detail.addOrReplaceChild("r190", CubeListBuilder.create()
            .texOffs(84, 79).addBox(-1.9033F, -0.3F, -0.3F, 3.8066F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(2.05F, -11.2F, 8.8F, -1.5708F, -0.3207F, 1.4877F));
        trim_detail.addOrReplaceChild("r191", CubeListBuilder.create()
            .texOffs(103, 36).addBox(-4.4463F, -0.7F, -0.7F, 8.8927F, 1.4F, 1.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(-2.2F, -12.8F, -4.8F, -1.2144F, 1.0248F, -1.2627F));
        trim_detail.addOrReplaceChild("r192", CubeListBuilder.create()
            .texOffs(0, 63).addBox(-5.1749F, -0.4F, -0.4F, 10.3499F, 0.8F, 0.8F, CubeDeformation.NONE), PartPose.offsetAndRotation(-2.1F, -12.3F, 8.0F, 1.8052F, 1.31F, 1.7976F));
        trim_detail.addOrReplaceChild("r193", CubeListBuilder.create()
            .texOffs(64, 39).addBox(-3.9115F, -0.62F, -0.62F, 7.823F, 1.24F, 1.24F, NSDU), PartPose.offsetAndRotation(-2.2F, -6.3F, 7.7F, -1.5708F, 1.494F, -1.5708F));
        trim_detail.addOrReplaceChild("r194", CubeListBuilder.create()
            .texOffs(7, 83).addBox(-1.2207F, -0.3F, -0.3F, 2.4413F, 0.6F, 0.6F, CubeDeformation.NONE), PartPose.offsetAndRotation(-3.8F, -7.7F, 4.8F, 0.0137F, 0.1646F, 0.0831F));
        trim_detail.addOrReplaceChild("r195", CubeListBuilder.create()
            .texOffs(103, 88).addBox(-1.1225F, -0.25F, -0.25F, 2.245F, 0.5F, 0.5F, CubeDeformation.NONE), PartPose.offsetAndRotation(-3.3F, -9.5F, 9.6F, 0.0162F, 0.1791F, 0.0907F));
        trim_detail.addOrReplaceChild("r196", CubeListBuilder.create()
            .texOffs(93, 79).addBox(-1.9033F, -0.3F, -0.3F, 3.8066F, 0.6F, 0.6F, NSEDU), PartPose.offsetAndRotation(-2.05F, -11.2F, 8.8F, -1.5708F, -0.3207F, 1.6539F));
        trim_detail.addOrReplaceChild("r197", CubeListBuilder.create()
            .texOffs(94, 67).addBox(4.4F, -6.9F, -2.62F, 6.8F, 0.8F, 0.24F, SD)
            .texOffs(89, 86).addBox(4.4F, -5.5F, -2.62F, 6.8F, 0.6F, 0.24F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        trim_detail.addOrReplaceChild("r198", CubeListBuilder.create()
            .texOffs(84, 69).addBox(-2.8636F, -0.45F, -0.45F, 5.7271F, 0.9F, 0.9F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -10.0F, 4.8F, -1.5708F, -0.4324F, 1.5708F));
        trim_detail.addOrReplaceChild("r199", CubeListBuilder.create()
            .texOffs(8, 85).addBox(-0.3935F, -0.95F, -0.175F, 0.787F, 0.95F, 0.35F, D), PartPose.offsetAndRotation(0.0F, -8.375F, 5.6F, -1.5708F, 0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r200", CubeListBuilder.create()
            .texOffs(8, 85).addBox(-0.3935F, -0.95F, -0.175F, 0.787F, 0.95F, 0.35F, D), PartPose.offsetAndRotation(0.0F, -8.375F, 5.6F, -1.5708F, 1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r201", CubeListBuilder.create()
            .texOffs(8, 85).addBox(-0.3935F, -0.95F, -0.175F, 0.787F, 0.95F, 0.35F, D), PartPose.offsetAndRotation(0.0F, -8.375F, 5.6F, 1.5708F, 1.1781F, 3.1416F));
        trim_detail.addOrReplaceChild("r202", CubeListBuilder.create()
            .texOffs(8, 85).addBox(-0.3935F, -0.95F, -0.175F, 0.787F, 0.95F, 0.35F, D), PartPose.offsetAndRotation(0.0F, -8.375F, 5.6F, 1.5708F, 0.3927F, 3.1416F));
        trim_detail.addOrReplaceChild("r203", CubeListBuilder.create()
            .texOffs(8, 85).addBox(-0.3935F, -0.95F, -0.175F, 0.787F, 0.95F, 0.35F, D), PartPose.offsetAndRotation(0.0F, -8.375F, 5.6F, 1.5708F, -0.3927F, -3.1416F));
        trim_detail.addOrReplaceChild("r204", CubeListBuilder.create()
            .texOffs(8, 85).addBox(-0.3935F, -0.95F, -0.175F, 0.787F, 0.95F, 0.35F, D), PartPose.offsetAndRotation(0.0F, -8.375F, 5.6F, 1.5708F, -1.1781F, -3.1416F));
        trim_detail.addOrReplaceChild("r205", CubeListBuilder.create()
            .texOffs(8, 85).addBox(-0.3935F, -0.95F, -0.175F, 0.787F, 0.95F, 0.35F, D), PartPose.offsetAndRotation(0.0F, -8.375F, 5.6F, -1.5708F, -1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r206", CubeListBuilder.create()
            .texOffs(8, 85).addBox(-0.3935F, -0.95F, -0.175F, 0.787F, 0.95F, 0.35F, D), PartPose.offsetAndRotation(0.0F, -8.375F, 5.6F, -1.5708F, -0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r207", CubeListBuilder.create()
            .texOffs(8, 85).addBox(-0.3935F, -0.95F, -0.175F, 0.787F, 0.95F, 0.35F, D), PartPose.offsetAndRotation(0.0F, -9.225F, 5.2F, -1.5708F, 0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r208", CubeListBuilder.create()
            .texOffs(8, 85).addBox(-0.3935F, -0.95F, -0.175F, 0.787F, 0.95F, 0.35F, D), PartPose.offsetAndRotation(0.0F, -9.225F, 5.2F, -1.5708F, 1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r209", CubeListBuilder.create()
            .texOffs(8, 85).addBox(-0.3935F, -0.95F, -0.175F, 0.787F, 0.95F, 0.35F, D), PartPose.offsetAndRotation(0.0F, -9.225F, 5.2F, 1.5708F, 1.1781F, 3.1416F));
        trim_detail.addOrReplaceChild("r210", CubeListBuilder.create()
            .texOffs(8, 85).addBox(-0.3935F, -0.95F, -0.175F, 0.787F, 0.95F, 0.35F, D), PartPose.offsetAndRotation(0.0F, -9.225F, 5.2F, 1.5708F, 0.3927F, 3.1416F));
        trim_detail.addOrReplaceChild("r211", CubeListBuilder.create()
            .texOffs(8, 85).addBox(-0.3935F, -0.95F, -0.175F, 0.787F, 0.95F, 0.35F, D), PartPose.offsetAndRotation(0.0F, -9.225F, 5.2F, 1.5708F, -0.3927F, -3.1416F));
        trim_detail.addOrReplaceChild("r212", CubeListBuilder.create()
            .texOffs(8, 85).addBox(-0.3935F, -0.95F, -0.175F, 0.787F, 0.95F, 0.35F, D), PartPose.offsetAndRotation(0.0F, -9.225F, 5.2F, 1.5708F, -1.1781F, -3.1416F));
        trim_detail.addOrReplaceChild("r213", CubeListBuilder.create()
            .texOffs(8, 85).addBox(-0.3935F, -0.95F, -0.175F, 0.787F, 0.95F, 0.35F, D), PartPose.offsetAndRotation(0.0F, -9.225F, 5.2F, -1.5708F, -1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r214", CubeListBuilder.create()
            .texOffs(8, 85).addBox(-0.3935F, -0.95F, -0.175F, 0.787F, 0.95F, 0.35F, D), PartPose.offsetAndRotation(0.0F, -9.225F, 5.2F, -1.5708F, -0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r215", CubeListBuilder.create()
            .texOffs(8, 85).addBox(-0.3935F, -0.95F, -0.175F, 0.787F, 0.95F, 0.35F, D), PartPose.offsetAndRotation(0.0F, -10.075F, 4.8F, -1.5708F, 0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r216", CubeListBuilder.create()
            .texOffs(8, 85).addBox(-0.3935F, -0.95F, -0.175F, 0.787F, 0.95F, 0.35F, D), PartPose.offsetAndRotation(0.0F, -10.075F, 4.8F, -1.5708F, 1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r217", CubeListBuilder.create()
            .texOffs(8, 85).addBox(-0.3935F, -0.95F, -0.175F, 0.787F, 0.95F, 0.35F, D), PartPose.offsetAndRotation(0.0F, -10.075F, 4.8F, 1.5708F, 1.1781F, 3.1416F));
        trim_detail.addOrReplaceChild("r218", CubeListBuilder.create()
            .texOffs(8, 85).addBox(-0.3935F, -0.95F, -0.175F, 0.787F, 0.95F, 0.35F, D), PartPose.offsetAndRotation(0.0F, -10.075F, 4.8F, 1.5708F, 0.3927F, 3.1416F));
        trim_detail.addOrReplaceChild("r219", CubeListBuilder.create()
            .texOffs(8, 85).addBox(-0.3935F, -0.95F, -0.175F, 0.787F, 0.95F, 0.35F, D), PartPose.offsetAndRotation(0.0F, -10.075F, 4.8F, 1.5708F, -0.3927F, -3.1416F));
        trim_detail.addOrReplaceChild("r220", CubeListBuilder.create()
            .texOffs(8, 85).addBox(-0.3935F, -0.95F, -0.175F, 0.787F, 0.95F, 0.35F, D), PartPose.offsetAndRotation(0.0F, -10.075F, 4.8F, 1.5708F, -1.1781F, -3.1416F));
        trim_detail.addOrReplaceChild("r221", CubeListBuilder.create()
            .texOffs(8, 85).addBox(-0.3935F, -0.95F, -0.175F, 0.787F, 0.95F, 0.35F, D), PartPose.offsetAndRotation(0.0F, -10.075F, 4.8F, -1.5708F, -1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r222", CubeListBuilder.create()
            .texOffs(8, 85).addBox(-0.3935F, -0.95F, -0.175F, 0.787F, 0.95F, 0.35F, D), PartPose.offsetAndRotation(0.0F, -10.075F, 4.8F, -1.5708F, -0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r223", CubeListBuilder.create()
            .texOffs(8, 85).addBox(-0.3935F, -0.95F, -0.175F, 0.787F, 0.95F, 0.35F, D), PartPose.offsetAndRotation(0.0F, -10.925F, 4.4F, -1.5708F, 0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r224", CubeListBuilder.create()
            .texOffs(8, 85).addBox(-0.3935F, -0.95F, -0.175F, 0.787F, 0.95F, 0.35F, D), PartPose.offsetAndRotation(0.0F, -10.925F, 4.4F, -1.5708F, 1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r225", CubeListBuilder.create()
            .texOffs(8, 85).addBox(-0.3935F, -0.95F, -0.175F, 0.787F, 0.95F, 0.35F, D), PartPose.offsetAndRotation(0.0F, -10.925F, 4.4F, 1.5708F, 1.1781F, 3.1416F));
        trim_detail.addOrReplaceChild("r226", CubeListBuilder.create()
            .texOffs(8, 85).addBox(-0.3935F, -0.95F, -0.175F, 0.787F, 0.95F, 0.35F, D), PartPose.offsetAndRotation(0.0F, -10.925F, 4.4F, 1.5708F, 0.3927F, 3.1416F));
        trim_detail.addOrReplaceChild("r227", CubeListBuilder.create()
            .texOffs(8, 85).addBox(-0.3935F, -0.95F, -0.175F, 0.787F, 0.95F, 0.35F, D), PartPose.offsetAndRotation(0.0F, -10.925F, 4.4F, 1.5708F, -0.3927F, -3.1416F));
        trim_detail.addOrReplaceChild("r228", CubeListBuilder.create()
            .texOffs(8, 85).addBox(-0.3935F, -0.95F, -0.175F, 0.787F, 0.95F, 0.35F, D), PartPose.offsetAndRotation(0.0F, -10.925F, 4.4F, 1.5708F, -1.1781F, -3.1416F));
        trim_detail.addOrReplaceChild("r229", CubeListBuilder.create()
            .texOffs(8, 85).addBox(-0.3935F, -0.95F, -0.175F, 0.787F, 0.95F, 0.35F, D), PartPose.offsetAndRotation(0.0F, -10.925F, 4.4F, -1.5708F, -1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r230", CubeListBuilder.create()
            .texOffs(8, 85).addBox(-0.3935F, -0.95F, -0.175F, 0.787F, 0.95F, 0.35F, D), PartPose.offsetAndRotation(0.0F, -10.925F, 4.4F, -1.5708F, -0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r231", CubeListBuilder.create()
            .texOffs(8, 85).addBox(-0.3935F, -0.95F, -0.175F, 0.787F, 0.95F, 0.35F, D), PartPose.offsetAndRotation(0.0F, -11.775F, 4.0F, -1.5708F, 0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r232", CubeListBuilder.create()
            .texOffs(8, 85).addBox(-0.3935F, -0.95F, -0.175F, 0.787F, 0.95F, 0.35F, D), PartPose.offsetAndRotation(0.0F, -11.775F, 4.0F, -1.5708F, 1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r233", CubeListBuilder.create()
            .texOffs(8, 85).addBox(-0.3935F, -0.95F, -0.175F, 0.787F, 0.95F, 0.35F, D), PartPose.offsetAndRotation(0.0F, -11.775F, 4.0F, 1.5708F, 1.1781F, 3.1416F));
        trim_detail.addOrReplaceChild("r234", CubeListBuilder.create()
            .texOffs(8, 85).addBox(-0.3935F, -0.95F, -0.175F, 0.787F, 0.95F, 0.35F, D), PartPose.offsetAndRotation(0.0F, -11.775F, 4.0F, 1.5708F, 0.3927F, 3.1416F));
        trim_detail.addOrReplaceChild("r235", CubeListBuilder.create()
            .texOffs(8, 85).addBox(-0.3935F, -0.95F, -0.175F, 0.787F, 0.95F, 0.35F, D), PartPose.offsetAndRotation(0.0F, -11.775F, 4.0F, 1.5708F, -0.3927F, -3.1416F));
        trim_detail.addOrReplaceChild("r236", CubeListBuilder.create()
            .texOffs(8, 85).addBox(-0.3935F, -0.95F, -0.175F, 0.787F, 0.95F, 0.35F, D), PartPose.offsetAndRotation(0.0F, -11.775F, 4.0F, 1.5708F, -1.1781F, -3.1416F));
        trim_detail.addOrReplaceChild("r237", CubeListBuilder.create()
            .texOffs(8, 85).addBox(-0.3935F, -0.95F, -0.175F, 0.787F, 0.95F, 0.35F, D), PartPose.offsetAndRotation(0.0F, -11.775F, 4.0F, -1.5708F, -1.1781F, 0.0F));
        trim_detail.addOrReplaceChild("r238", CubeListBuilder.create()
            .texOffs(8, 85).addBox(-0.3935F, -0.95F, -0.175F, 0.787F, 0.95F, 0.35F, D), PartPose.offsetAndRotation(0.0F, -11.775F, 4.0F, -1.5708F, -0.3927F, 0.0F));
        trim_detail.addOrReplaceChild("r239", CubeListBuilder.create()
            .texOffs(62, 77).addBox(-2.2F, -0.7F, -0.29F, 4.4F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(-4.4F, -6.7149F, 4.2359F, -1.1781F, -1.3439F, 1.5708F));
        trim_detail.addOrReplaceChild("r240", CubeListBuilder.create()
            .texOffs(72, 77).addBox(-2.2F, -0.7F, -0.29F, 4.4F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(-4.4F, -6.7149F, 4.2359F, -0.3927F, -1.3439F, 1.5708F));
        trim_detail.addOrReplaceChild("r241", CubeListBuilder.create()
            .texOffs(82, 77).addBox(-2.2F, -0.7F, -0.29F, 4.4F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(-4.4F, -6.7149F, 4.2359F, 0.3927F, -1.3439F, 1.5708F));
        trim_detail.addOrReplaceChild("r242", CubeListBuilder.create()
            .texOffs(92, 77).addBox(-2.2F, -0.7F, -0.29F, 4.4F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(-4.4F, -6.7149F, 4.2359F, 1.1781F, -1.3439F, 1.5708F));
        trim_detail.addOrReplaceChild("r243", CubeListBuilder.create()
            .texOffs(102, 77).addBox(-2.2F, -0.7F, -0.29F, 4.4F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(-4.4F, -6.7149F, 4.2359F, 1.9635F, -1.3439F, 1.5708F));
        trim_detail.addOrReplaceChild("r244", CubeListBuilder.create()
            .texOffs(112, 77).addBox(-2.2F, -0.7F, -0.29F, 4.4F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(-4.4F, -6.7149F, 4.2359F, 2.7489F, -1.3439F, 1.5708F));
        trim_detail.addOrReplaceChild("r245", CubeListBuilder.create()
            .texOffs(0, 79).addBox(-2.2F, -0.7F, -0.29F, 4.4F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(-4.4F, -6.7149F, 4.2359F, -2.7489F, -1.3439F, 1.5708F));
        trim_detail.addOrReplaceChild("r246", CubeListBuilder.create()
            .texOffs(10, 79).addBox(-2.2F, -0.7F, -0.29F, 4.4F, 0.7F, 0.5799F, D), PartPose.offsetAndRotation(-4.4F, -6.7149F, 4.2359F, -1.9635F, -1.3439F, 1.5708F));
        trim_detail.addOrReplaceChild("r247", CubeListBuilder.create()
            .texOffs(83, 39).addBox(-3.8F, -1.35F, -0.5592F, 7.6F, 1.35F, 1.1184F, D), PartPose.offsetAndRotation(-4.4F, -5.4102F, 9.8872F, -1.1781F, -1.3439F, 1.5708F));
        trim_detail.addOrReplaceChild("r248", CubeListBuilder.create()
            .texOffs(101, 39).addBox(-3.8F, -1.35F, -0.5592F, 7.6F, 1.35F, 1.1184F, D), PartPose.offsetAndRotation(-4.4F, -5.4102F, 9.8872F, -0.3927F, -1.3439F, 1.5708F));
        trim_detail.addOrReplaceChild("r249", CubeListBuilder.create()
            .texOffs(39, 40).addBox(-3.8F, -1.35F, -0.5592F, 7.6F, 1.35F, 1.1184F, D), PartPose.offsetAndRotation(-4.4F, -5.4102F, 9.8872F, 0.3927F, -1.3439F, 1.5708F));
        trim_detail.addOrReplaceChild("r250", CubeListBuilder.create()
            .texOffs(0, 41).addBox(-3.8F, -1.35F, -0.5592F, 7.6F, 1.35F, 1.1184F, D), PartPose.offsetAndRotation(-4.4F, -5.4102F, 9.8872F, 1.1781F, -1.3439F, 1.5708F));
    }

    private static void trim2(PartDefinition root) {
        PartDefinition trim_detail = root.getChild("trim").getChild("detail");
        trim_detail.addOrReplaceChild("r251", CubeListBuilder.create()
            .texOffs(18, 41).addBox(-3.8F, -1.35F, -0.5592F, 7.6F, 1.35F, 1.1184F, D), PartPose.offsetAndRotation(-4.4F, -5.4102F, 9.8872F, 1.9635F, -1.3439F, 1.5708F));
        trim_detail.addOrReplaceChild("r252", CubeListBuilder.create()
            .texOffs(57, 42).addBox(-3.8F, -1.35F, -0.5592F, 7.6F, 1.35F, 1.1184F, D), PartPose.offsetAndRotation(-4.4F, -5.4102F, 9.8872F, 2.7489F, -1.3439F, 1.5708F));
        trim_detail.addOrReplaceChild("r253", CubeListBuilder.create()
            .texOffs(75, 42).addBox(-3.8F, -1.35F, -0.5592F, 7.6F, 1.35F, 1.1184F, D), PartPose.offsetAndRotation(-4.4F, -5.4102F, 9.8872F, -2.7489F, -1.3439F, 1.5708F));
        trim_detail.addOrReplaceChild("r254", CubeListBuilder.create()
            .texOffs(93, 42).addBox(-3.8F, -1.35F, -0.5592F, 7.6F, 1.35F, 1.1184F, D), PartPose.offsetAndRotation(-4.4F, -5.4102F, 9.8872F, -1.9635F, -1.3439F, 1.5708F));
        trim_detail.addOrReplaceChild("r255", CubeListBuilder.create()
            .texOffs(52, 60).addBox(-0.6006F, -1.45F, -0.6F, 1.2012F, 1.45F, 1.2F, D), PartPose.offsetAndRotation(-4.4F, -4.4654F, 13.9796F, -0.2101F, 0.0862F, 0.3836F));
        trim_detail.addOrReplaceChild("r256", CubeListBuilder.create()
            .texOffs(57, 60).addBox(-0.6006F, -1.45F, -0.6F, 1.2012F, 1.45F, 1.2F, D), PartPose.offsetAndRotation(-4.4F, -4.4654F, 13.9796F, -0.0881F, 0.2094F, 1.1688F));
        trim_detail.addOrReplaceChild("r257", CubeListBuilder.create()
            .texOffs(62, 60).addBox(-0.6006F, -1.45F, -0.6F, 1.2012F, 1.45F, 1.2F, D), PartPose.offsetAndRotation(-4.4F, -4.4654F, 13.9796F, 0.0881F, 0.2094F, 1.9728F));
        trim_detail.addOrReplaceChild("r258", CubeListBuilder.create()
            .texOffs(67, 60).addBox(-0.6006F, -1.45F, -0.6F, 1.2012F, 1.45F, 1.2F, D), PartPose.offsetAndRotation(-4.4F, -4.4654F, 13.9796F, 0.2101F, 0.0862F, 2.758F));
        trim_detail.addOrReplaceChild("r259", CubeListBuilder.create()
            .texOffs(72, 60).addBox(-0.6006F, -1.45F, -0.6F, 1.2012F, 1.45F, 1.2F, D), PartPose.offsetAndRotation(-4.4F, -4.4654F, 13.9796F, 0.2101F, -0.0862F, -2.758F));
        trim_detail.addOrReplaceChild("r260", CubeListBuilder.create()
            .texOffs(77, 60).addBox(-0.6006F, -1.45F, -0.6F, 1.2012F, 1.45F, 1.2F, D), PartPose.offsetAndRotation(-4.4F, -4.4654F, 13.9796F, 0.0881F, -0.2094F, -1.9728F));
        trim_detail.addOrReplaceChild("r261", CubeListBuilder.create()
            .texOffs(82, 60).addBox(-0.6006F, -1.45F, -0.6F, 1.2012F, 1.45F, 1.2F, D), PartPose.offsetAndRotation(-4.4F, -4.4654F, 13.9796F, -0.0881F, -0.2094F, -1.1688F));
        trim_detail.addOrReplaceChild("r262", CubeListBuilder.create()
            .texOffs(87, 60).addBox(-0.6006F, -1.45F, -0.6F, 1.2012F, 1.45F, 1.2F, D), PartPose.offsetAndRotation(-4.4F, -4.4654F, 13.9796F, -0.2101F, -0.0862F, -0.3836F));
        trim_detail.addOrReplaceChild("r263", CubeListBuilder.create()
            .texOffs(92, 60).addBox(-5.1F, -7.1F, 14.0F, 1.4F, 1.4F, 0.9F, SWEDU), PartPose.offsetAndRotation(0.0F, -1.4238F, -1.2962F, -0.2269F, 0.0F, 0.0F));
        trim_detail.addOrReplaceChild("r264", CubeListBuilder.create()
            .texOffs(88, 83).addBox(-0.6213F, -1.5F, -0.25F, 1.2426F, 1.5F, 0.5F, D), PartPose.offsetAndRotation(-4.4F, -5.6239F, 8.9616F, -0.2101F, 0.0862F, 0.3836F));
        trim_detail.addOrReplaceChild("r265", CubeListBuilder.create()
            .texOffs(92, 83).addBox(-0.6213F, -1.5F, -0.25F, 1.2426F, 1.5F, 0.5F, D), PartPose.offsetAndRotation(-4.4F, -5.6239F, 8.9616F, -0.0881F, 0.2094F, 1.1688F));
        trim_detail.addOrReplaceChild("r266", CubeListBuilder.create()
            .texOffs(96, 83).addBox(-0.6213F, -1.5F, -0.25F, 1.2426F, 1.5F, 0.5F, D), PartPose.offsetAndRotation(-4.4F, -5.6239F, 8.9616F, 0.0881F, 0.2094F, 1.9728F));
        trim_detail.addOrReplaceChild("r267", CubeListBuilder.create()
            .texOffs(100, 83).addBox(-0.6213F, -1.5F, -0.25F, 1.2426F, 1.5F, 0.5F, D), PartPose.offsetAndRotation(-4.4F, -5.6239F, 8.9616F, 0.2101F, 0.0862F, 2.758F));
        trim_detail.addOrReplaceChild("r268", CubeListBuilder.create()
            .texOffs(104, 83).addBox(-0.6213F, -1.5F, -0.25F, 1.2426F, 1.5F, 0.5F, D), PartPose.offsetAndRotation(-4.4F, -5.6239F, 8.9616F, 0.2101F, -0.0862F, -2.758F));
        trim_detail.addOrReplaceChild("r269", CubeListBuilder.create()
            .texOffs(108, 83).addBox(-0.6213F, -1.5F, -0.25F, 1.2426F, 1.5F, 0.5F, D), PartPose.offsetAndRotation(-4.4F, -5.6239F, 8.9616F, 0.0881F, -0.2094F, -1.9728F));
        trim_detail.addOrReplaceChild("r270", CubeListBuilder.create()
            .texOffs(112, 83).addBox(-0.6213F, -1.5F, -0.25F, 1.2426F, 1.5F, 0.5F, D), PartPose.offsetAndRotation(-4.4F, -5.6239F, 8.9616F, -0.0881F, -0.2094F, -1.1688F));
        trim_detail.addOrReplaceChild("r271", CubeListBuilder.create()
            .texOffs(116, 83).addBox(-0.6213F, -1.5F, -0.25F, 1.2426F, 1.5F, 0.5F, D), PartPose.offsetAndRotation(-4.4F, -5.6239F, 8.9616F, -0.2101F, -0.0862F, -0.3836F));
        trim_detail.addOrReplaceChild("r272", CubeListBuilder.create()
            .texOffs(20, 79).addBox(-1.9647F, -0.5F, -0.5F, 3.9294F, 1.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -13.5F, 16.1F, -1.5708F, 0.2573F, -1.5708F));
    }

    private static void lights(PartDefinition root) {
        PartDefinition lights = root.addOrReplaceChild("lights", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        lights.addOrReplaceChild("r273", CubeListBuilder.create()
            .texOffs(8, 81).addBox(-1.7F, -18.9F, -9.6F, 3.4F, 1.6F, 0.25F, SWEDU), PartPose.offsetAndRotation(0.0F, -8.4456F, 8.4242F, 0.5934F, 0.0F, 0.0F));
        PartDefinition lights_detail = lights.addOrReplaceChild("detail", CubeListBuilder.create()
            .texOffs(14, 83).addBox(-1.3F, -16.8F, 16.9F, 2.6F, 1.0F, 0.8F, CubeDeformation.NONE), PartPose.ZERO);
        lights_detail.addOrReplaceChild("r274", CubeListBuilder.create()
            .texOffs(58, 57).addBox(0.85F, -15.1F, -17.05F, 2.1F, 1.4F, 0.65F, NWEDU), PartPose.offsetAndRotation(-3.9753F, 1.9057F, -3.0936F, 0.0F, -0.5236F, -0.2443F));
        lights_detail.addOrReplaceChild("r275", CubeListBuilder.create()
            .texOffs(76, 57).addBox(-2.95F, -15.1F, -17.05F, 2.1F, 1.4F, 0.65F, NWEDU), PartPose.offsetAndRotation(3.9753F, 1.9057F, -3.0936F, 0.0F, 0.5236F, 0.2443F));
    }

    private static void signalL(PartDefinition root) {
        root.addOrReplaceChild("signal_l", CubeListBuilder.create()
            .texOffs(0, 59).addBox(4.17F, -14.98F, -14.95F, 1.56F, 1.16F, 0.88F, CubeDeformation.NONE)
            .texOffs(5, 59).addBox(1.97F, -14.78F, 16.07F, 1.56F, 1.16F, 0.88F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void signalR(PartDefinition root) {
        root.addOrReplaceChild("signal_r", CubeListBuilder.create()
            .texOffs(42, 60).addBox(-5.73F, -14.98F, -14.95F, 1.56F, 1.16F, 0.88F, CubeDeformation.NONE)
            .texOffs(47, 60).addBox(-3.53F, -14.78F, 16.07F, 1.56F, 1.16F, 0.88F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));
    }

    private static void fork(PartDefinition root) {
        PartDefinition fork = root.addOrReplaceChild("fork", CubeListBuilder.create(), PartPose.offset(0.0F, 18.0F, -10.0F));
        fork.addOrReplaceChild("r276", CubeListBuilder.create()
            .texOffs(120, 83).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(2.2F, -4.0196F, 0.7896F, 1.1519F, 0.0F, 0.0F));
        fork.addOrReplaceChild("r277", CubeListBuilder.create()
            .texOffs(124, 83).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(2.2F, -10.4144F, 3.6368F, -1.9897F, 0.0F, 0.0F));
        fork.addOrReplaceChild("r278", CubeListBuilder.create()
            .texOffs(111, 32).addBox(1.4F, -6.8F, -11.8F, 1.6F, 1.9F, 1.6F, NSEDU)
            .texOffs(118, 32).addBox(-3.0F, -6.8F, -11.8F, 1.6F, 1.9F, 1.6F, CubeDeformation.NONE)
            .texOffs(34, 26).addBox(-3.1F, -13.6F, -12.0F, 6.2F, 1.0F, 2.2F, CubeDeformation.NONE)
            .texOffs(58, 21).addBox(-3.1F, -17.4F, -12.0F, 6.2F, 0.8F, 2.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 9.9554F, 6.6086F, -0.4189F, 0.0F, 0.0F));
        fork.addOrReplaceChild("r279", CubeListBuilder.create()
            .texOffs(26, 85).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-2.2F, -4.2023F, 0.871F, -1.9897F, 0.0F, 0.0F));
        fork.addOrReplaceChild("r280", CubeListBuilder.create()
            .texOffs(0, 85).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-2.2F, -4.0196F, 0.7896F, 1.1519F, 0.0F, 0.0F));
        fork.addOrReplaceChild("r281", CubeListBuilder.create()
            .texOffs(4, 85).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, N), PartPose.offsetAndRotation(-2.2F, -10.4144F, 3.6368F, -1.9897F, 0.0F, 0.0F));
        fork.addOrReplaceChild("r282", CubeListBuilder.create()
            .texOffs(0, 34).addBox(-0.8778F, -1.7F, -6.9F, 1.7556F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.5803F, -1.5708F));
        fork.addOrReplaceChild("r283", CubeListBuilder.create()
            .texOffs(0, 34).addBox(-0.8778F, -1.7F, -6.9F, 1.7556F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.8334F, -1.5708F));
        fork.addOrReplaceChild("r284", CubeListBuilder.create()
            .texOffs(0, 34).addBox(-0.8778F, -1.7F, -6.9F, 1.7556F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0865F, -1.5708F));
        fork.addOrReplaceChild("r285", CubeListBuilder.create()
            .texOffs(0, 34).addBox(-0.8778F, -1.7F, -6.9F, 1.7556F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3395F, -1.5708F));
        fork.addOrReplaceChild("r286", CubeListBuilder.create()
            .texOffs(0, 34).addBox(-0.8778F, -1.7F, -6.9F, 1.7556F, 3.4F, 0.4F, NSWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.549F, 1.5708F));
        fork.addOrReplaceChild("r287", CubeListBuilder.create()
            .texOffs(0, 34).addBox(-0.8778F, -1.7F, -6.9F, 1.7556F, 3.4F, 0.4F, W), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.2959F, 1.5708F));
        fork.addOrReplaceChild("r288", CubeListBuilder.create()
            .texOffs(0, 34).addBox(-0.8778F, -1.7F, -6.9F, 1.7556F, 3.4F, 0.4F, NSDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.0428F, 1.5708F));
        fork.addOrReplaceChild("r289", CubeListBuilder.create()
            .texOffs(0, 34).addBox(-0.8778F, -1.7F, -6.9F, 1.7556F, 3.4F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.7898F, 1.5708F));
        PartDefinition fork_detail = fork.addOrReplaceChild("detail", CubeListBuilder.create(), PartPose.ZERO);
        fork_detail.addOrReplaceChild("r290", CubeListBuilder.create()
            .texOffs(60, 73).addBox(-2.6F, -0.62F, -0.2568F, 5.2F, 0.62F, 0.5136F, D), PartPose.offsetAndRotation(2.2F, -1.8271F, -0.1865F, -1.1781F, 0.4189F, 1.5708F));
        fork_detail.addOrReplaceChild("r291", CubeListBuilder.create()
            .texOffs(72, 73).addBox(-2.6F, -0.62F, -0.2568F, 5.2F, 0.62F, 0.5136F, D), PartPose.offsetAndRotation(2.2F, -1.8271F, -0.1865F, -0.3927F, 0.4189F, 1.5708F));
        fork_detail.addOrReplaceChild("r292", CubeListBuilder.create()
            .texOffs(84, 73).addBox(-2.6F, -0.62F, -0.2568F, 5.2F, 0.62F, 0.5136F, D), PartPose.offsetAndRotation(2.2F, -1.8271F, -0.1865F, 0.3927F, 0.4189F, 1.5708F));
        fork_detail.addOrReplaceChild("r293", CubeListBuilder.create()
            .texOffs(96, 73).addBox(-2.6F, -0.62F, -0.2568F, 5.2F, 0.62F, 0.5136F, D), PartPose.offsetAndRotation(2.2F, -1.8271F, -0.1865F, 1.1781F, 0.4189F, 1.5708F));
        fork_detail.addOrReplaceChild("r294", CubeListBuilder.create()
            .texOffs(108, 73).addBox(-2.6F, -0.62F, -0.2568F, 5.2F, 0.62F, 0.5136F, D), PartPose.offsetAndRotation(2.2F, -1.8271F, -0.1865F, 1.9635F, 0.4189F, 1.5708F));
        fork_detail.addOrReplaceChild("r295", CubeListBuilder.create()
            .texOffs(0, 75).addBox(-2.6F, -0.62F, -0.2568F, 5.2F, 0.62F, 0.5136F, D), PartPose.offsetAndRotation(2.2F, -1.8271F, -0.1865F, 2.7489F, 0.4189F, 1.5708F));
        fork_detail.addOrReplaceChild("r296", CubeListBuilder.create()
            .texOffs(12, 75).addBox(-2.6F, -0.62F, -0.2568F, 5.2F, 0.62F, 0.5136F, D), PartPose.offsetAndRotation(2.2F, -1.8271F, -0.1865F, -2.7489F, 0.4189F, 1.5708F));
        fork_detail.addOrReplaceChild("r297", CubeListBuilder.create()
            .texOffs(24, 75).addBox(-2.6F, -0.62F, -0.2568F, 5.2F, 0.62F, 0.5136F, D), PartPose.offsetAndRotation(2.2F, -1.8271F, -0.1865F, -1.9635F, 0.4189F, 1.5708F));
        fork_detail.addOrReplaceChild("r298", CubeListBuilder.create()
            .texOffs(55, 63).addBox(-3.5F, -0.85F, -0.3521F, 7.0F, 0.85F, 0.7042F, D), PartPose.offsetAndRotation(2.2F, -7.217F, 2.2132F, -1.1781F, 0.4189F, 1.5708F));
        fork_detail.addOrReplaceChild("r299", CubeListBuilder.create()
            .texOffs(71, 63).addBox(-3.5F, -0.85F, -0.3521F, 7.0F, 0.85F, 0.7042F, D), PartPose.offsetAndRotation(2.2F, -7.217F, 2.2132F, -0.3927F, 0.4189F, 1.5708F));
        fork_detail.addOrReplaceChild("r300", CubeListBuilder.create()
            .texOffs(87, 63).addBox(-3.5F, -0.85F, -0.3521F, 7.0F, 0.85F, 0.7042F, D), PartPose.offsetAndRotation(2.2F, -7.217F, 2.2132F, 0.3927F, 0.4189F, 1.5708F));
        fork_detail.addOrReplaceChild("r301", CubeListBuilder.create()
            .texOffs(103, 63).addBox(-3.5F, -0.85F, -0.3521F, 7.0F, 0.85F, 0.7042F, D), PartPose.offsetAndRotation(2.2F, -7.217F, 2.2132F, 1.1781F, 0.4189F, 1.5708F));
        fork_detail.addOrReplaceChild("r302", CubeListBuilder.create()
            .texOffs(0, 65).addBox(-3.5F, -0.85F, -0.3521F, 7.0F, 0.85F, 0.7042F, D), PartPose.offsetAndRotation(2.2F, -7.217F, 2.2132F, 1.9635F, 0.4189F, 1.5708F));
        fork_detail.addOrReplaceChild("r303", CubeListBuilder.create()
            .texOffs(16, 65).addBox(-3.5F, -0.85F, -0.3521F, 7.0F, 0.85F, 0.7042F, D), PartPose.offsetAndRotation(2.2F, -7.217F, 2.2132F, 2.7489F, 0.4189F, 1.5708F));
        fork_detail.addOrReplaceChild("r304", CubeListBuilder.create()
            .texOffs(32, 65).addBox(-3.5F, -0.85F, -0.3521F, 7.0F, 0.85F, 0.7042F, D), PartPose.offsetAndRotation(2.2F, -7.217F, 2.2132F, -2.7489F, 0.4189F, 1.5708F));
        fork_detail.addOrReplaceChild("r305", CubeListBuilder.create()
            .texOffs(48, 65).addBox(-3.5F, -0.85F, -0.3521F, 7.0F, 0.85F, 0.7042F, D), PartPose.offsetAndRotation(2.2F, -7.217F, 2.2132F, -1.9635F, 0.4189F, 1.5708F));
        fork_detail.addOrReplaceChild("r306", CubeListBuilder.create()
            .texOffs(120, 5).addBox(1.45F, -9.4F, -9.9F, 1.1F, 2.8F, 1.3F, NSEDU)
            .texOffs(120, 10).addBox(-2.55F, -9.4F, -9.9F, 1.1F, 2.8F, 1.3F, CubeDeformation.NONE)
            .texOffs(97, 60).addBox(-4.0F, -18.2F, -12.4F, 1.2F, 1.2F, 1.2F, CubeDeformation.NONE)
            .texOffs(102, 60).addBox(4.0F, -16.5F, -10.9F, 1.2F, 1.2F, 1.3F, CubeDeformation.NONE)
            .texOffs(107, 60).addBox(-5.2F, -16.5F, -10.9F, 1.2F, 1.2F, 1.3F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 9.9554F, 6.6086F, -0.4189F, 0.0F, 0.0F));
        fork_detail.addOrReplaceChild("r307", CubeListBuilder.create()
            .texOffs(21, 83).addBox(-1.3379F, -0.4F, -0.4F, 2.6758F, 0.8F, 0.8F, NSWDU), PartPose.offsetAndRotation(3.9F, -9.1048F, 3.3821F, -2.6999F, 0.1753F, -2.9789F));
        fork_detail.addOrReplaceChild("r308", CubeListBuilder.create()
            .texOffs(36, 75).addBox(-2.6F, -0.62F, -0.2568F, 5.2F, 0.62F, 0.5136F, D), PartPose.offsetAndRotation(-2.2F, -1.8271F, -0.1865F, -1.1781F, 0.4189F, 1.5708F));
        fork_detail.addOrReplaceChild("r309", CubeListBuilder.create()
            .texOffs(48, 75).addBox(-2.6F, -0.62F, -0.2568F, 5.2F, 0.62F, 0.5136F, D), PartPose.offsetAndRotation(-2.2F, -1.8271F, -0.1865F, -0.3927F, 0.4189F, 1.5708F));
        fork_detail.addOrReplaceChild("r310", CubeListBuilder.create()
            .texOffs(60, 75).addBox(-2.6F, -0.62F, -0.2568F, 5.2F, 0.62F, 0.5136F, D), PartPose.offsetAndRotation(-2.2F, -1.8271F, -0.1865F, 0.3927F, 0.4189F, 1.5708F));
        fork_detail.addOrReplaceChild("r311", CubeListBuilder.create()
            .texOffs(72, 75).addBox(-2.6F, -0.62F, -0.2568F, 5.2F, 0.62F, 0.5136F, D), PartPose.offsetAndRotation(-2.2F, -1.8271F, -0.1865F, 1.1781F, 0.4189F, 1.5708F));
        fork_detail.addOrReplaceChild("r312", CubeListBuilder.create()
            .texOffs(84, 75).addBox(-2.6F, -0.62F, -0.2568F, 5.2F, 0.62F, 0.5136F, D), PartPose.offsetAndRotation(-2.2F, -1.8271F, -0.1865F, 1.9635F, 0.4189F, 1.5708F));
        fork_detail.addOrReplaceChild("r313", CubeListBuilder.create()
            .texOffs(96, 75).addBox(-2.6F, -0.62F, -0.2568F, 5.2F, 0.62F, 0.5136F, D), PartPose.offsetAndRotation(-2.2F, -1.8271F, -0.1865F, 2.7489F, 0.4189F, 1.5708F));
        fork_detail.addOrReplaceChild("r314", CubeListBuilder.create()
            .texOffs(108, 75).addBox(-2.6F, -0.62F, -0.2568F, 5.2F, 0.62F, 0.5136F, D), PartPose.offsetAndRotation(-2.2F, -1.8271F, -0.1865F, -2.7489F, 0.4189F, 1.5708F));
        fork_detail.addOrReplaceChild("r315", CubeListBuilder.create()
            .texOffs(0, 77).addBox(-2.6F, -0.62F, -0.2568F, 5.2F, 0.62F, 0.5136F, D), PartPose.offsetAndRotation(-2.2F, -1.8271F, -0.1865F, -1.9635F, 0.4189F, 1.5708F));
        fork_detail.addOrReplaceChild("r316", CubeListBuilder.create()
            .texOffs(64, 65).addBox(-3.5F, -0.85F, -0.3521F, 7.0F, 0.85F, 0.7042F, D), PartPose.offsetAndRotation(-2.2F, -7.217F, 2.2132F, -1.1781F, 0.4189F, 1.5708F));
        fork_detail.addOrReplaceChild("r317", CubeListBuilder.create()
            .texOffs(80, 65).addBox(-3.5F, -0.85F, -0.3521F, 7.0F, 0.85F, 0.7042F, D), PartPose.offsetAndRotation(-2.2F, -7.217F, 2.2132F, -0.3927F, 0.4189F, 1.5708F));
        fork_detail.addOrReplaceChild("r318", CubeListBuilder.create()
            .texOffs(96, 65).addBox(-3.5F, -0.85F, -0.3521F, 7.0F, 0.85F, 0.7042F, D), PartPose.offsetAndRotation(-2.2F, -7.217F, 2.2132F, 0.3927F, 0.4189F, 1.5708F));
        fork_detail.addOrReplaceChild("r319", CubeListBuilder.create()
            .texOffs(112, 65).addBox(-3.5F, -0.85F, -0.3521F, 7.0F, 0.85F, 0.7042F, D), PartPose.offsetAndRotation(-2.2F, -7.217F, 2.2132F, 1.1781F, 0.4189F, 1.5708F));
        fork_detail.addOrReplaceChild("r320", CubeListBuilder.create()
            .texOffs(0, 67).addBox(-3.5F, -0.85F, -0.3521F, 7.0F, 0.85F, 0.7042F, D), PartPose.offsetAndRotation(-2.2F, -7.217F, 2.2132F, 1.9635F, 0.4189F, 1.5708F));
        fork_detail.addOrReplaceChild("r321", CubeListBuilder.create()
            .texOffs(16, 67).addBox(-3.5F, -0.85F, -0.3521F, 7.0F, 0.85F, 0.7042F, D), PartPose.offsetAndRotation(-2.2F, -7.217F, 2.2132F, 2.7489F, 0.4189F, 1.5708F));
        fork_detail.addOrReplaceChild("r322", CubeListBuilder.create()
            .texOffs(32, 67).addBox(-3.5F, -0.85F, -0.3521F, 7.0F, 0.85F, 0.7042F, D), PartPose.offsetAndRotation(-2.2F, -7.217F, 2.2132F, -2.7489F, 0.4189F, 1.5708F));
        fork_detail.addOrReplaceChild("r323", CubeListBuilder.create()
            .texOffs(48, 67).addBox(-3.5F, -0.85F, -0.3521F, 7.0F, 0.85F, 0.7042F, D), PartPose.offsetAndRotation(-2.2F, -7.217F, 2.2132F, -1.9635F, 0.4189F, 1.5708F));
        fork_detail.addOrReplaceChild("r324", CubeListBuilder.create()
            .texOffs(28, 83).addBox(-1.3379F, -0.4F, -0.4F, 2.6758F, 0.8F, 0.8F, NSWDU), PartPose.offsetAndRotation(-3.9F, -9.1048F, 3.3821F, -0.4417F, 0.1753F, -0.1627F));
        fork_detail.addOrReplaceChild("r325", CubeListBuilder.create()
            .texOffs(125, 32).addBox(-0.3753F, -1.4F, -0.65F, 0.7506F, 2.8F, 0.65F, N), PartPose.offsetAndRotation(6.6F, -8.7187F, 3.7575F, -3.1416F, -0.6283F, 1.5708F));
        fork_detail.addOrReplaceChild("r326", CubeListBuilder.create()
            .texOffs(9, 34).addBox(-0.3753F, -1.4F, -0.65F, 0.7506F, 2.8F, 0.65F, N), PartPose.offsetAndRotation(6.6F, -8.7187F, 3.7575F, -3.1416F, 0.4189F, 1.5708F));
        fork_detail.addOrReplaceChild("r327", CubeListBuilder.create()
            .texOffs(12, 34).addBox(-0.3753F, -1.4F, -0.65F, 0.7506F, 2.8F, 0.65F, N), PartPose.offsetAndRotation(6.6F, -8.7187F, 3.7575F, -3.1416F, 1.4661F, 1.5708F));
        fork_detail.addOrReplaceChild("r328", CubeListBuilder.create()
            .texOffs(15, 34).addBox(-0.3753F, -1.4F, -0.65F, 0.7506F, 2.8F, 0.65F, N), PartPose.offsetAndRotation(6.6F, -8.7187F, 3.7575F, 0.0F, 0.6283F, -1.5708F));
        fork_detail.addOrReplaceChild("r329", CubeListBuilder.create()
            .texOffs(18, 34).addBox(-0.3753F, -1.4F, -0.65F, 0.7506F, 2.8F, 0.65F, N), PartPose.offsetAndRotation(6.6F, -8.7187F, 3.7575F, 0.0F, -0.4189F, -1.5708F));
        fork_detail.addOrReplaceChild("r330", CubeListBuilder.create()
            .texOffs(21, 34).addBox(-0.3753F, -1.4F, -0.65F, 0.7506F, 2.8F, 0.65F, N), PartPose.offsetAndRotation(6.6F, -8.7187F, 3.7575F, 0.0F, -1.4661F, -1.5708F));
        fork_detail.addOrReplaceChild("r331", CubeListBuilder.create()
            .texOffs(29, 85).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(5.2F, -8.7187F, 3.7575F, -1.5708F, 1.1519F, -1.5708F));
        fork_detail.addOrReplaceChild("r332", CubeListBuilder.create()
            .texOffs(32, 85).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(8.0F, -8.7187F, 3.7575F, -1.5708F, -1.1519F, 1.5708F));
        fork_detail.addOrReplaceChild("r333", CubeListBuilder.create()
            .texOffs(35, 85).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(8.2F, -8.7187F, 3.7575F, -1.5708F, -0.6283F, 1.5708F));
        fork_detail.addOrReplaceChild("r334", CubeListBuilder.create()
            .texOffs(38, 85).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(8.2F, -8.7187F, 3.7575F, -1.5708F, 0.4189F, 1.5708F));
        fork_detail.addOrReplaceChild("r335", CubeListBuilder.create()
            .texOffs(41, 85).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(8.2F, -8.7187F, 3.7575F, -1.5708F, 1.4661F, 1.5708F));
        fork_detail.addOrReplaceChild("r336", CubeListBuilder.create()
            .texOffs(44, 85).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(8.2F, -8.7187F, 3.7575F, 1.5708F, 0.6283F, -1.5708F));
        fork_detail.addOrReplaceChild("r337", CubeListBuilder.create()
            .texOffs(47, 85).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(8.2F, -8.7187F, 3.7575F, 1.5708F, -0.4189F, -1.5708F));
        fork_detail.addOrReplaceChild("r338", CubeListBuilder.create()
            .texOffs(50, 85).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(8.2F, -8.7187F, 3.7575F, 1.5708F, -1.4661F, -1.5708F));
        fork_detail.addOrReplaceChild("r339", CubeListBuilder.create()
            .texOffs(53, 85).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(8.0F, -8.7187F, 3.7575F, -1.5708F, 1.1519F, -1.5708F));
        fork_detail.addOrReplaceChild("r340", CubeListBuilder.create()
            .texOffs(56, 85).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(8.4F, -8.7187F, 3.7575F, -1.5708F, -1.1519F, 1.5708F));
        fork_detail.addOrReplaceChild("r341", CubeListBuilder.create()
            .texOffs(40, 88).addBox(-1.7364F, -0.2F, -0.2F, 3.4728F, 0.4F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(6.1F, -9.0494F, 2.6459F, -2.72F, -0.1971F, 3.0848F));
        fork_detail.addOrReplaceChild("r342", CubeListBuilder.create()
            .texOffs(24, 34).addBox(-0.3753F, -1.4F, -0.65F, 0.7506F, 2.8F, 0.65F, N), PartPose.offsetAndRotation(-6.6F, -8.7187F, 3.7575F, -3.1416F, -0.6283F, 1.5708F));
        fork_detail.addOrReplaceChild("r343", CubeListBuilder.create()
            .texOffs(27, 34).addBox(-0.3753F, -1.4F, -0.65F, 0.7506F, 2.8F, 0.65F, N), PartPose.offsetAndRotation(-6.6F, -8.7187F, 3.7575F, -3.1416F, 0.4189F, 1.5708F));
        fork_detail.addOrReplaceChild("r344", CubeListBuilder.create()
            .texOffs(30, 34).addBox(-0.3753F, -1.4F, -0.65F, 0.7506F, 2.8F, 0.65F, N), PartPose.offsetAndRotation(-6.6F, -8.7187F, 3.7575F, -3.1416F, 1.4661F, 1.5708F));
        fork_detail.addOrReplaceChild("r345", CubeListBuilder.create()
            .texOffs(33, 34).addBox(-0.3753F, -1.4F, -0.65F, 0.7506F, 2.8F, 0.65F, N), PartPose.offsetAndRotation(-6.6F, -8.7187F, 3.7575F, 0.0F, 0.6283F, -1.5708F));
        fork_detail.addOrReplaceChild("r346", CubeListBuilder.create()
            .texOffs(36, 34).addBox(-0.3753F, -1.4F, -0.65F, 0.7506F, 2.8F, 0.65F, N), PartPose.offsetAndRotation(-6.6F, -8.7187F, 3.7575F, 0.0F, -0.4189F, -1.5708F));
        fork_detail.addOrReplaceChild("r347", CubeListBuilder.create()
            .texOffs(39, 34).addBox(-0.3753F, -1.4F, -0.65F, 0.7506F, 2.8F, 0.65F, N), PartPose.offsetAndRotation(-6.6F, -8.7187F, 3.7575F, 0.0F, -1.4661F, -1.5708F));
        fork_detail.addOrReplaceChild("r348", CubeListBuilder.create()
            .texOffs(59, 85).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-5.2F, -8.7187F, 3.7575F, -1.5708F, -1.1519F, 1.5708F));
        fork_detail.addOrReplaceChild("r349", CubeListBuilder.create()
            .texOffs(62, 85).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-8.0F, -8.7187F, 3.7575F, -1.5708F, 1.1519F, -1.5708F));
        fork_detail.addOrReplaceChild("r350", CubeListBuilder.create()
            .texOffs(65, 85).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(-8.2F, -8.7187F, 3.7575F, -1.5708F, -0.6283F, 1.5708F));
        fork_detail.addOrReplaceChild("r351", CubeListBuilder.create()
            .texOffs(68, 85).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(-8.2F, -8.7187F, 3.7575F, -1.5708F, 0.4189F, 1.5708F));
        fork_detail.addOrReplaceChild("r352", CubeListBuilder.create()
            .texOffs(71, 85).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(-8.2F, -8.7187F, 3.7575F, -1.5708F, 1.4661F, 1.5708F));
        fork_detail.addOrReplaceChild("r353", CubeListBuilder.create()
            .texOffs(74, 85).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(-8.2F, -8.7187F, 3.7575F, 1.5708F, 0.6283F, -1.5708F));
        fork_detail.addOrReplaceChild("r354", CubeListBuilder.create()
            .texOffs(77, 85).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(-8.2F, -8.7187F, 3.7575F, 1.5708F, -0.4189F, -1.5708F));
        fork_detail.addOrReplaceChild("r355", CubeListBuilder.create()
            .texOffs(80, 85).addBox(-0.3175F, -0.55F, -0.2F, 0.6351F, 0.55F, 0.4F, D), PartPose.offsetAndRotation(-8.2F, -8.7187F, 3.7575F, 1.5708F, -1.4661F, -1.5708F));
        fork_detail.addOrReplaceChild("r356", CubeListBuilder.create()
            .texOffs(83, 85).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-8.0F, -8.7187F, 3.7575F, -1.5708F, -1.1519F, 1.5708F));
        fork_detail.addOrReplaceChild("r357", CubeListBuilder.create()
            .texOffs(86, 85).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 0.0F, N), PartPose.offsetAndRotation(-8.4F, -8.7187F, 3.7575F, -1.5708F, 1.1519F, -1.5708F));
        fork_detail.addOrReplaceChild("r358", CubeListBuilder.create()
            .texOffs(48, 88).addBox(-1.7364F, -0.2F, -0.2F, 3.4728F, 0.4F, 0.4F, CubeDeformation.NONE), PartPose.offsetAndRotation(-6.1F, -9.0494F, 2.6459F, -0.4216F, -0.1971F, 0.0568F));
        fork_detail.addOrReplaceChild("r359", CubeListBuilder.create()
            .texOffs(104, 86).addBox(-3.2202F, -0.25F, -0.25F, 6.4405F, 0.5F, 0.5F, NSED), PartPose.offsetAndRotation(1.8F, -3.1F, 1.4F, -1.5708F, 0.4498F, 1.5708F));
        fork_detail.addOrReplaceChild("r360", CubeListBuilder.create()
            .texOffs(0, 87).addBox(-3.2202F, -0.25F, -0.25F, 6.4405F, 0.5F, 0.5F, SED), PartPose.offsetAndRotation(-1.8F, -3.1F, 1.4F, -1.5708F, 0.4498F, 1.5708F));
        PartDefinition wheel_fl = fork.addOrReplaceChild("wheel_fl", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        wheel_fl.addOrReplaceChild("r361", CubeListBuilder.create()
            .texOffs(76, 33).addBox(-1.0015F, -1.3F, -5.68F, 2.0031F, 2.6F, 0.78F, NSWDU)
            .texOffs(118, 57).addBox(-1.058F, -0.754F, -6.0F, 2.1159F, 1.508F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r362", CubeListBuilder.create()
            .texOffs(76, 33).addBox(-1.0015F, -1.3F, -5.68F, 2.0031F, 2.6F, 0.78F, NSWDU)
            .texOffs(118, 57).addBox(-1.058F, -0.754F, -6.0F, 2.1159F, 1.508F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.0472F, 1.5708F));
        wheel_fl.addOrReplaceChild("r363", CubeListBuilder.create()
            .texOffs(76, 33).addBox(-1.0015F, -1.3F, -5.68F, 2.0031F, 2.6F, 0.78F, NSWDU)
            .texOffs(118, 57).addBox(-1.058F, -0.754F, -6.0F, 2.1159F, 1.508F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.6981F, 1.5708F));
        wheel_fl.addOrReplaceChild("r364", CubeListBuilder.create()
            .texOffs(76, 33).addBox(-1.0015F, -1.3F, -5.68F, 2.0031F, 2.6F, 0.78F, NSWDU)
            .texOffs(118, 57).addBox(-1.058F, -0.754F, -6.0F, 2.1159F, 1.508F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.3491F, 1.5708F));
        wheel_fl.addOrReplaceChild("r365", CubeListBuilder.create()
            .texOffs(76, 33).addBox(-1.0015F, -1.3F, -5.68F, 2.0031F, 2.6F, 0.78F, NSWDU)
            .texOffs(118, 57).addBox(-1.058F, -0.754F, -6.0F, 2.1159F, 1.508F, 0.5F, NDU)
            .texOffs(14, 58).addBox(-1.0088F, -0.806F, -4.42F, 2.0177F, 1.612F, 0.65F, SDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 1.5708F));
        wheel_fl.addOrReplaceChild("r366", CubeListBuilder.create()
            .texOffs(76, 33).addBox(-1.0015F, -1.3F, -5.68F, 2.0031F, 2.6F, 0.78F, NSWDU)
            .texOffs(118, 57).addBox(-1.058F, -0.754F, -6.0F, 2.1159F, 1.508F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.3491F, 1.5708F));
        wheel_fl.addOrReplaceChild("r367", CubeListBuilder.create()
            .texOffs(76, 33).addBox(-1.0015F, -1.3F, -5.68F, 2.0031F, 2.6F, 0.78F, NSWDU)
            .texOffs(118, 57).addBox(-1.058F, -0.754F, -6.0F, 2.1159F, 1.508F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.6981F, 1.5708F));
        wheel_fl.addOrReplaceChild("r368", CubeListBuilder.create()
            .texOffs(76, 33).addBox(-1.0015F, -1.3F, -5.68F, 2.0031F, 2.6F, 0.78F, NSWDU)
            .texOffs(118, 57).addBox(-1.058F, -0.754F, -6.0F, 2.1159F, 1.508F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.0472F, 1.5708F));
        wheel_fl.addOrReplaceChild("r369", CubeListBuilder.create()
            .texOffs(76, 33).addBox(-1.0015F, -1.3F, -5.68F, 2.0031F, 2.6F, 0.78F, NSWDU)
            .texOffs(118, 57).addBox(-1.058F, -0.754F, -6.0F, 2.1159F, 1.508F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3963F, 1.5708F));
        wheel_fl.addOrReplaceChild("r370", CubeListBuilder.create()
            .texOffs(76, 33).addBox(-1.0015F, -1.3F, -5.68F, 2.0031F, 2.6F, 0.78F, NSWDU)
            .texOffs(118, 57).addBox(-1.058F, -0.754F, -6.0F, 2.1159F, 1.508F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r371", CubeListBuilder.create()
            .texOffs(76, 33).addBox(-1.0015F, -1.3F, -5.68F, 2.0031F, 2.6F, 0.78F, NSWDU)
            .texOffs(118, 57).addBox(-1.058F, -0.754F, -6.0F, 2.1159F, 1.508F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0472F, -1.5708F));
        wheel_fl.addOrReplaceChild("r372", CubeListBuilder.create()
            .texOffs(76, 33).addBox(-1.0015F, -1.3F, -5.68F, 2.0031F, 2.6F, 0.78F, NSWDU)
            .texOffs(118, 57).addBox(-1.058F, -0.754F, -6.0F, 2.1159F, 1.508F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.6981F, -1.5708F));
        wheel_fl.addOrReplaceChild("r373", CubeListBuilder.create()
            .texOffs(76, 33).addBox(-1.0015F, -1.3F, -5.68F, 2.0031F, 2.6F, 0.78F, NSWDU)
            .texOffs(118, 57).addBox(-1.058F, -0.754F, -6.0F, 2.1159F, 1.508F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.3491F, -1.5708F));
        wheel_fl.addOrReplaceChild("r374", CubeListBuilder.create()
            .texOffs(76, 33).addBox(-1.0015F, -1.3F, -5.68F, 2.0031F, 2.6F, 0.78F, NSWDU)
            .texOffs(118, 57).addBox(-1.058F, -0.754F, -6.0F, 2.1159F, 1.508F, 0.5F, NDU)
            .texOffs(14, 58).addBox(-1.0088F, -0.806F, -4.42F, 2.0177F, 1.612F, 0.65F, SDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.5708F));
        wheel_fl.addOrReplaceChild("r375", CubeListBuilder.create()
            .texOffs(76, 33).addBox(-1.0015F, -1.3F, -5.68F, 2.0031F, 2.6F, 0.78F, NSWDU)
            .texOffs(118, 57).addBox(-1.058F, -0.754F, -6.0F, 2.1159F, 1.508F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.3491F, -1.5708F));
        wheel_fl.addOrReplaceChild("r376", CubeListBuilder.create()
            .texOffs(76, 33).addBox(-1.0015F, -1.3F, -5.68F, 2.0031F, 2.6F, 0.78F, NSWDU)
            .texOffs(118, 57).addBox(-1.058F, -0.754F, -6.0F, 2.1159F, 1.508F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.6981F, -1.5708F));
        wheel_fl.addOrReplaceChild("r377", CubeListBuilder.create()
            .texOffs(76, 33).addBox(-1.0015F, -1.3F, -5.68F, 2.0031F, 2.6F, 0.78F, NSWDU)
            .texOffs(118, 57).addBox(-1.058F, -0.754F, -6.0F, 2.1159F, 1.508F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0472F, -1.5708F));
        wheel_fl.addOrReplaceChild("r378", CubeListBuilder.create()
            .texOffs(76, 33).addBox(-1.0015F, -1.3F, -5.68F, 2.0031F, 2.6F, 0.78F, NSWDU)
            .texOffs(118, 57).addBox(-1.058F, -0.754F, -6.0F, 2.1159F, 1.508F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3963F, -1.5708F));
        wheel_fl.addOrReplaceChild("r379", CubeListBuilder.create()
            .texOffs(14, 58).addBox(-1.0088F, -0.806F, -4.42F, 2.0177F, 1.612F, 0.65F, SDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3464F, 1.5708F));
        wheel_fl.addOrReplaceChild("r380", CubeListBuilder.create()
            .texOffs(14, 58).addBox(-1.0088F, -0.806F, -4.42F, 2.0177F, 1.612F, 0.65F, SDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.8976F, 1.5708F));
        wheel_fl.addOrReplaceChild("r381", CubeListBuilder.create()
            .texOffs(14, 58).addBox(-1.0088F, -0.806F, -4.42F, 2.0177F, 1.612F, 0.65F, SDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.4488F, 1.5708F));
        wheel_fl.addOrReplaceChild("r382", CubeListBuilder.create()
            .texOffs(14, 58).addBox(-1.0088F, -0.806F, -4.42F, 2.0177F, 1.612F, 0.65F, SDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.4488F, 1.5708F));
        wheel_fl.addOrReplaceChild("r383", CubeListBuilder.create()
            .texOffs(14, 58).addBox(-1.0088F, -0.806F, -4.42F, 2.0177F, 1.612F, 0.65F, SDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.8976F, 1.5708F));
        wheel_fl.addOrReplaceChild("r384", CubeListBuilder.create()
            .texOffs(14, 58).addBox(-1.0088F, -0.806F, -4.42F, 2.0177F, 1.612F, 0.65F, SWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3464F, 1.5708F));
        wheel_fl.addOrReplaceChild("r385", CubeListBuilder.create()
            .texOffs(14, 58).addBox(-1.0088F, -0.806F, -4.42F, 2.0177F, 1.612F, 0.65F, SWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3464F, -1.5708F));
        wheel_fl.addOrReplaceChild("r386", CubeListBuilder.create()
            .texOffs(14, 58).addBox(-1.0088F, -0.806F, -4.42F, 2.0177F, 1.612F, 0.65F, SWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.8976F, -1.5708F));
        wheel_fl.addOrReplaceChild("r387", CubeListBuilder.create()
            .texOffs(14, 58).addBox(-1.0088F, -0.806F, -4.42F, 2.0177F, 1.612F, 0.65F, SDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4488F, -1.5708F));
        wheel_fl.addOrReplaceChild("r388", CubeListBuilder.create()
            .texOffs(14, 58).addBox(-1.0088F, -0.806F, -4.42F, 2.0177F, 1.612F, 0.65F, SDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4488F, -1.5708F));
        wheel_fl.addOrReplaceChild("r389", CubeListBuilder.create()
            .texOffs(14, 58).addBox(-1.0088F, -0.806F, -4.42F, 2.0177F, 1.612F, 0.65F, SWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.8976F, -1.5708F));
        wheel_fl.addOrReplaceChild("r390", CubeListBuilder.create()
            .texOffs(14, 58).addBox(-1.0088F, -0.806F, -4.42F, 2.0177F, 1.612F, 0.65F, SWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3464F, -1.5708F));
        wheel_fl.addOrReplaceChild("r391", CubeListBuilder.create()
            .texOffs(112, 60).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(1.17F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r392", CubeListBuilder.create()
            .texOffs(112, 60).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-1.17F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r393", CubeListBuilder.create()
            .texOffs(28, 0).addBox(-5.75F, -5.75F, 0.0F, 11.5F, 11.5F, 0.0F, N), PartPose.offsetAndRotation(1.32F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r394", CubeListBuilder.create()
            .texOffs(90, 9).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(1.118F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r395", CubeListBuilder.create()
            .texOffs(51, 33).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(1.058F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r396", CubeListBuilder.create()
            .texOffs(28, 0).addBox(-5.75F, -5.75F, 0.0F, 11.5F, 11.5F, 0.0F, N), PartPose.offsetAndRotation(-1.32F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r397", CubeListBuilder.create()
            .texOffs(90, 9).addBox(-3.25F, -3.25F, 0.0F, 6.5F, 6.5F, 0.0F, N), PartPose.offsetAndRotation(-1.118F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fl.addOrReplaceChild("r398", CubeListBuilder.create()
            .texOffs(51, 33).addBox(-1.75F, -1.75F, 0.0F, 3.5F, 3.5F, 0.0F, N), PartPose.offsetAndRotation(-1.058F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        PartDefinition wheel_fl_detail = wheel_fl.addOrReplaceChild("detail", CubeListBuilder.create(), PartPose.ZERO);
        wheel_fl_detail.addOrReplaceChild("r399", CubeListBuilder.create()
            .texOffs(35, 83).addBox(-1.17F, -1.0368F, -0.4295F, 2.34F, 1.0368F, 0.8589F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.7489F, 0.0F, 3.1416F));
        wheel_fl_detail.addOrReplaceChild("r400", CubeListBuilder.create()
            .texOffs(35, 83).addBox(-1.17F, -1.0368F, -0.4295F, 2.34F, 1.0368F, 0.8589F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.9635F, 0.0F, 3.1416F));
        wheel_fl_detail.addOrReplaceChild("r401", CubeListBuilder.create()
            .texOffs(35, 83).addBox(-1.17F, -1.0368F, -0.4295F, 2.34F, 1.0368F, 0.8589F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.1781F, 0.0F, 3.1416F));
        wheel_fl_detail.addOrReplaceChild("r402", CubeListBuilder.create()
            .texOffs(35, 83).addBox(-1.17F, -1.0368F, -0.4295F, 2.34F, 1.0368F, 0.8589F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3927F, 0.0F, 3.1416F));
        wheel_fl_detail.addOrReplaceChild("r403", CubeListBuilder.create()
            .texOffs(35, 83).addBox(-1.17F, -1.0368F, -0.4295F, 2.34F, 1.0368F, 0.8589F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3927F, 0.0F, -3.1416F));
        wheel_fl_detail.addOrReplaceChild("r404", CubeListBuilder.create()
            .texOffs(35, 83).addBox(-1.17F, -1.0368F, -0.4295F, 2.34F, 1.0368F, 0.8589F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.1781F, 0.0F, -3.1416F));
        wheel_fl_detail.addOrReplaceChild("r405", CubeListBuilder.create()
            .texOffs(35, 83).addBox(-1.17F, -1.0368F, -0.4295F, 2.34F, 1.0368F, 0.8589F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.9635F, 0.0F, -3.1416F));
        wheel_fl_detail.addOrReplaceChild("r406", CubeListBuilder.create()
            .texOffs(35, 83).addBox(-1.17F, -1.0368F, -0.4295F, 2.34F, 1.0368F, 0.8589F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.7489F, 0.0F, -3.1416F));
        wheel_fl_detail.addOrReplaceChild("r407", CubeListBuilder.create()
            .texOffs(42, 34).addBox(-0.2494F, -1.65F, -0.432F, 0.4988F, 3.3F, 0.432F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.0472F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r408", CubeListBuilder.create()
            .texOffs(42, 34).addBox(-0.2494F, -1.65F, -0.432F, 0.4988F, 3.3F, 0.432F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r409", CubeListBuilder.create()
            .texOffs(42, 34).addBox(-0.2494F, -1.65F, -0.432F, 0.4988F, 3.3F, 0.432F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.0472F, 1.5708F));
        wheel_fl_detail.addOrReplaceChild("r410", CubeListBuilder.create()
            .texOffs(42, 34).addBox(-0.2494F, -1.65F, -0.432F, 0.4988F, 3.3F, 0.432F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0472F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r411", CubeListBuilder.create()
            .texOffs(42, 34).addBox(-0.2494F, -1.65F, -0.432F, 0.4988F, 3.3F, 0.432F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r412", CubeListBuilder.create()
            .texOffs(42, 34).addBox(-0.2494F, -1.65F, -0.432F, 0.4988F, 3.3F, 0.432F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0472F, -1.5708F));
        wheel_fl_detail.addOrReplaceChild("r413", CubeListBuilder.create()
            .texOffs(35, 89).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(1.65F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r414", CubeListBuilder.create()
            .texOffs(35, 89).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(-1.65F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r415", CubeListBuilder.create()
            .texOffs(119, 15).addBox(-0.442F, -3.588F, -0.324F, 0.884F, 3.3288F, 0.648F, NSWE), PartPose.offsetAndRotation(0.0F, -0.432F, 0.0F, 0.2269F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r416", CubeListBuilder.create()
            .texOffs(119, 15).addBox(-0.442F, -3.588F, -0.324F, 0.884F, 3.3288F, 0.648F, NSWE), PartPose.offsetAndRotation(0.0F, -0.432F, 0.0F, -0.2269F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r417", CubeListBuilder.create()
            .texOffs(119, 15).addBox(-0.442F, -3.588F, -0.324F, 0.884F, 3.3288F, 0.648F, NSWE), PartPose.offsetAndRotation(0.0F, -0.1335F, 0.4109F, -1.0297F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r418", CubeListBuilder.create()
            .texOffs(119, 15).addBox(-0.442F, -3.588F, -0.324F, 0.884F, 3.3288F, 0.648F, NSWE), PartPose.offsetAndRotation(0.0F, -0.1335F, 0.4109F, -1.4835F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r419", CubeListBuilder.create()
            .texOffs(119, 15).addBox(-0.442F, -3.588F, -0.324F, 0.884F, 3.3288F, 0.648F, NSWE), PartPose.offsetAndRotation(0.0F, 0.3495F, 0.2539F, -2.2864F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r420", CubeListBuilder.create()
            .texOffs(119, 15).addBox(-0.442F, -3.588F, -0.324F, 0.884F, 3.3288F, 0.648F, NSWE), PartPose.offsetAndRotation(0.0F, 0.3495F, 0.2539F, -2.7402F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r421", CubeListBuilder.create()
            .texOffs(119, 15).addBox(-0.442F, -3.588F, -0.324F, 0.884F, 3.3288F, 0.648F, NSWE), PartPose.offsetAndRotation(0.0F, 0.3495F, -0.2539F, 2.7402F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r422", CubeListBuilder.create()
            .texOffs(119, 15).addBox(-0.442F, -3.588F, -0.324F, 0.884F, 3.3288F, 0.648F, NSWE), PartPose.offsetAndRotation(0.0F, 0.3495F, -0.2539F, 2.2864F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r423", CubeListBuilder.create()
            .texOffs(119, 15).addBox(-0.442F, -3.588F, -0.324F, 0.884F, 3.3288F, 0.648F, NSWE), PartPose.offsetAndRotation(0.0F, -0.1335F, -0.4109F, 1.4835F, 0.0F, 0.0F));
        wheel_fl_detail.addOrReplaceChild("r424", CubeListBuilder.create()
            .texOffs(119, 15).addBox(-0.442F, -3.588F, -0.324F, 0.884F, 3.3288F, 0.648F, NSWE), PartPose.offsetAndRotation(0.0F, -0.1335F, -0.4109F, 1.0297F, 0.0F, 0.0F));
    }

    private static void wheelRl(PartDefinition root) {
        PartDefinition wheel_rl = root.addOrReplaceChild("wheel_rl", CubeListBuilder.create(), PartPose.offset(0.0F, 18.0F, 11.0F));
        wheel_rl.addOrReplaceChild("r425", CubeListBuilder.create()
            .texOffs(120, 0).addBox(-1.0015F, -1.7F, -5.68F, 2.0031F, 3.4F, 0.78F, NSWDU)
            .texOffs(20, 58).addBox(-1.058F, -0.986F, -6.0F, 2.1159F, 1.972F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r426", CubeListBuilder.create()
            .texOffs(120, 0).addBox(-1.0015F, -1.7F, -5.68F, 2.0031F, 3.4F, 0.78F, NSWDU)
            .texOffs(20, 58).addBox(-1.058F, -0.986F, -6.0F, 2.1159F, 1.972F, 0.5F, NDU)
            .texOffs(56, 17).addBox(-0.2494F, -2.05F, -0.432F, 0.4988F, 4.1F, 0.432F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.0472F, 1.5708F));
        wheel_rl.addOrReplaceChild("r427", CubeListBuilder.create()
            .texOffs(120, 0).addBox(-1.0015F, -1.7F, -5.68F, 2.0031F, 3.4F, 0.78F, NSWDU)
            .texOffs(20, 58).addBox(-1.058F, -0.986F, -6.0F, 2.1159F, 1.972F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.6981F, 1.5708F));
        wheel_rl.addOrReplaceChild("r428", CubeListBuilder.create()
            .texOffs(120, 0).addBox(-1.0015F, -1.7F, -5.68F, 2.0031F, 3.4F, 0.78F, NSWDU)
            .texOffs(20, 58).addBox(-1.058F, -0.986F, -6.0F, 2.1159F, 1.972F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.3491F, 1.5708F));
        wheel_rl.addOrReplaceChild("r429", CubeListBuilder.create()
            .texOffs(120, 0).addBox(-1.0015F, -1.7F, -5.68F, 2.0031F, 3.4F, 0.78F, NSWDU)
            .texOffs(20, 58).addBox(-1.058F, -0.986F, -6.0F, 2.1159F, 1.972F, 0.5F, NDU)
            .texOffs(26, 58).addBox(-1.0088F, -1.054F, -4.42F, 2.0177F, 2.108F, 0.65F, SWDU)
            .texOffs(56, 17).addBox(-0.2494F, -2.05F, -0.432F, 0.4988F, 4.1F, 0.432F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 1.5708F));
        wheel_rl.addOrReplaceChild("r430", CubeListBuilder.create()
            .texOffs(120, 0).addBox(-1.0015F, -1.7F, -5.68F, 2.0031F, 3.4F, 0.78F, NSWDU)
            .texOffs(20, 58).addBox(-1.058F, -0.986F, -6.0F, 2.1159F, 1.972F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.3491F, 1.5708F));
        wheel_rl.addOrReplaceChild("r431", CubeListBuilder.create()
            .texOffs(120, 0).addBox(-1.0015F, -1.7F, -5.68F, 2.0031F, 3.4F, 0.78F, NSWDU)
            .texOffs(20, 58).addBox(-1.058F, -0.986F, -6.0F, 2.1159F, 1.972F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.6981F, 1.5708F));
        wheel_rl.addOrReplaceChild("r432", CubeListBuilder.create()
            .texOffs(120, 0).addBox(-1.0015F, -1.7F, -5.68F, 2.0031F, 3.4F, 0.78F, NSWDU)
            .texOffs(20, 58).addBox(-1.058F, -0.986F, -6.0F, 2.1159F, 1.972F, 0.5F, NDU)
            .texOffs(56, 17).addBox(-0.2494F, -2.05F, -0.432F, 0.4988F, 4.1F, 0.432F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.0472F, 1.5708F));
        wheel_rl.addOrReplaceChild("r433", CubeListBuilder.create()
            .texOffs(120, 0).addBox(-1.0015F, -1.7F, -5.68F, 2.0031F, 3.4F, 0.78F, NSWDU)
            .texOffs(20, 58).addBox(-1.058F, -0.986F, -6.0F, 2.1159F, 1.972F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3963F, 1.5708F));
        wheel_rl.addOrReplaceChild("r434", CubeListBuilder.create()
            .texOffs(120, 0).addBox(-1.0015F, -1.7F, -5.68F, 2.0031F, 3.4F, 0.78F, NSWDU)
            .texOffs(20, 58).addBox(-1.058F, -0.986F, -6.0F, 2.1159F, 1.972F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r435", CubeListBuilder.create()
            .texOffs(120, 0).addBox(-1.0015F, -1.7F, -5.68F, 2.0031F, 3.4F, 0.78F, NSWDU)
            .texOffs(20, 58).addBox(-1.058F, -0.986F, -6.0F, 2.1159F, 1.972F, 0.5F, NDU)
            .texOffs(56, 17).addBox(-0.2494F, -2.05F, -0.432F, 0.4988F, 4.1F, 0.432F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.0472F, -1.5708F));
        wheel_rl.addOrReplaceChild("r436", CubeListBuilder.create()
            .texOffs(120, 0).addBox(-1.0015F, -1.7F, -5.68F, 2.0031F, 3.4F, 0.78F, NSWDU)
            .texOffs(20, 58).addBox(-1.058F, -0.986F, -6.0F, 2.1159F, 1.972F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.6981F, -1.5708F));
        wheel_rl.addOrReplaceChild("r437", CubeListBuilder.create()
            .texOffs(120, 0).addBox(-1.0015F, -1.7F, -5.68F, 2.0031F, 3.4F, 0.78F, NSWDU)
            .texOffs(20, 58).addBox(-1.058F, -0.986F, -6.0F, 2.1159F, 1.972F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.3491F, -1.5708F));
        wheel_rl.addOrReplaceChild("r438", CubeListBuilder.create()
            .texOffs(120, 0).addBox(-1.0015F, -1.7F, -5.68F, 2.0031F, 3.4F, 0.78F, NSWDU)
            .texOffs(20, 58).addBox(-1.058F, -0.986F, -6.0F, 2.1159F, 1.972F, 0.5F, NDU)
            .texOffs(26, 58).addBox(-1.0088F, -1.054F, -4.42F, 2.0177F, 2.108F, 0.65F, SWDU)
            .texOffs(56, 17).addBox(-0.2494F, -2.05F, -0.432F, 0.4988F, 4.1F, 0.432F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.5708F));
        wheel_rl.addOrReplaceChild("r439", CubeListBuilder.create()
            .texOffs(120, 0).addBox(-1.0015F, -1.7F, -5.68F, 2.0031F, 3.4F, 0.78F, NSWDU)
            .texOffs(20, 58).addBox(-1.058F, -0.986F, -6.0F, 2.1159F, 1.972F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.3491F, -1.5708F));
        wheel_rl.addOrReplaceChild("r440", CubeListBuilder.create()
            .texOffs(120, 0).addBox(-1.0015F, -1.7F, -5.68F, 2.0031F, 3.4F, 0.78F, NSWDU)
            .texOffs(20, 58).addBox(-1.058F, -0.986F, -6.0F, 2.1159F, 1.972F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.6981F, -1.5708F));
        wheel_rl.addOrReplaceChild("r441", CubeListBuilder.create()
            .texOffs(120, 0).addBox(-1.0015F, -1.7F, -5.68F, 2.0031F, 3.4F, 0.78F, NSWDU)
            .texOffs(20, 58).addBox(-1.058F, -0.986F, -6.0F, 2.1159F, 1.972F, 0.5F, NDU)
            .texOffs(56, 17).addBox(-0.2494F, -2.05F, -0.432F, 0.4988F, 4.1F, 0.432F, N), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.0472F, -1.5708F));
        wheel_rl.addOrReplaceChild("r442", CubeListBuilder.create()
            .texOffs(120, 0).addBox(-1.0015F, -1.7F, -5.68F, 2.0031F, 3.4F, 0.78F, NSWDU)
            .texOffs(20, 58).addBox(-1.058F, -0.986F, -6.0F, 2.1159F, 1.972F, 0.5F, NDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3963F, -1.5708F));
        wheel_rl.addOrReplaceChild("r443", CubeListBuilder.create()
            .texOffs(26, 58).addBox(-1.0088F, -1.054F, -4.42F, 2.0177F, 2.108F, 0.65F, SDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -1.3464F, 1.5708F));
        wheel_rl.addOrReplaceChild("r444", CubeListBuilder.create()
            .texOffs(26, 58).addBox(-1.0088F, -1.054F, -4.42F, 2.0177F, 2.108F, 0.65F, SWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.8976F, 1.5708F));
        wheel_rl.addOrReplaceChild("r445", CubeListBuilder.create()
            .texOffs(26, 58).addBox(-1.0088F, -1.054F, -4.42F, 2.0177F, 2.108F, 0.65F, SWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, -0.4488F, 1.5708F));
        wheel_rl.addOrReplaceChild("r446", CubeListBuilder.create()
            .texOffs(26, 58).addBox(-1.0088F, -1.054F, -4.42F, 2.0177F, 2.108F, 0.65F, SDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.4488F, 1.5708F));
        wheel_rl.addOrReplaceChild("r447", CubeListBuilder.create()
            .texOffs(26, 58).addBox(-1.0088F, -1.054F, -4.42F, 2.0177F, 2.108F, 0.65F, SWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.8976F, 1.5708F));
        wheel_rl.addOrReplaceChild("r448", CubeListBuilder.create()
            .texOffs(26, 58).addBox(-1.0088F, -1.054F, -4.42F, 2.0177F, 2.108F, 0.65F, SWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.3464F, 1.5708F));
        wheel_rl.addOrReplaceChild("r449", CubeListBuilder.create()
            .texOffs(26, 58).addBox(-1.0088F, -1.054F, -4.42F, 2.0177F, 2.108F, 0.65F, SWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.3464F, -1.5708F));
        wheel_rl.addOrReplaceChild("r450", CubeListBuilder.create()
            .texOffs(26, 58).addBox(-1.0088F, -1.054F, -4.42F, 2.0177F, 2.108F, 0.65F, SWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.8976F, -1.5708F));
        wheel_rl.addOrReplaceChild("r451", CubeListBuilder.create()
            .texOffs(26, 58).addBox(-1.0088F, -1.054F, -4.42F, 2.0177F, 2.108F, 0.65F, SWDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4488F, -1.5708F));
        wheel_rl.addOrReplaceChild("r452", CubeListBuilder.create()
            .texOffs(26, 58).addBox(-1.0088F, -1.054F, -4.42F, 2.0177F, 2.108F, 0.65F, SDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4488F, -1.5708F));
        wheel_rl.addOrReplaceChild("r453", CubeListBuilder.create()
            .texOffs(26, 58).addBox(-1.0088F, -1.054F, -4.42F, 2.0177F, 2.108F, 0.65F, SDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.8976F, -1.5708F));
        wheel_rl.addOrReplaceChild("r454", CubeListBuilder.create()
            .texOffs(26, 58).addBox(-1.0088F, -1.054F, -4.42F, 2.0177F, 2.108F, 0.65F, SDU), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.3464F, -1.5708F));
        wheel_rl.addOrReplaceChild("r455", CubeListBuilder.create()
            .texOffs(16, 81).addBox(-1.53F, -1.0368F, -0.4295F, 3.06F, 1.0368F, 0.8589F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.7489F, 0.0F, 3.1416F));
        wheel_rl.addOrReplaceChild("r456", CubeListBuilder.create()
            .texOffs(16, 81).addBox(-1.53F, -1.0368F, -0.4295F, 3.06F, 1.0368F, 0.8589F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.9635F, 0.0F, 3.1416F));
        wheel_rl.addOrReplaceChild("r457", CubeListBuilder.create()
            .texOffs(16, 81).addBox(-1.53F, -1.0368F, -0.4295F, 3.06F, 1.0368F, 0.8589F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.1781F, 0.0F, 3.1416F));
        wheel_rl.addOrReplaceChild("r458", CubeListBuilder.create()
            .texOffs(16, 81).addBox(-1.53F, -1.0368F, -0.4295F, 3.06F, 1.0368F, 0.8589F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3927F, 0.0F, 3.1416F));
        wheel_rl.addOrReplaceChild("r459", CubeListBuilder.create()
            .texOffs(16, 81).addBox(-1.53F, -1.0368F, -0.4295F, 3.06F, 1.0368F, 0.8589F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3927F, 0.0F, -3.1416F));
        wheel_rl.addOrReplaceChild("r460", CubeListBuilder.create()
            .texOffs(16, 81).addBox(-1.53F, -1.0368F, -0.4295F, 3.06F, 1.0368F, 0.8589F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.1781F, 0.0F, -3.1416F));
        wheel_rl.addOrReplaceChild("r461", CubeListBuilder.create()
            .texOffs(16, 81).addBox(-1.53F, -1.0368F, -0.4295F, 3.06F, 1.0368F, 0.8589F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.9635F, 0.0F, -3.1416F));
        wheel_rl.addOrReplaceChild("r462", CubeListBuilder.create()
            .texOffs(16, 81).addBox(-1.53F, -1.0368F, -0.4295F, 3.06F, 1.0368F, 0.8589F, D), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.7489F, 0.0F, -3.1416F));
        wheel_rl.addOrReplaceChild("r463", CubeListBuilder.create()
            .texOffs(117, 60).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(1.53F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r464", CubeListBuilder.create()
            .texOffs(117, 60).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(-1.53F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r465", CubeListBuilder.create()
            .texOffs(37, 89).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(2.05F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r466", CubeListBuilder.create()
            .texOffs(37, 89).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 0.0F, N), PartPose.offsetAndRotation(-2.05F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r467", CubeListBuilder.create()
            .texOffs(123, 15).addBox(-0.578F, -3.588F, -0.324F, 1.156F, 3.3288F, 0.648F, NSWEU), PartPose.offsetAndRotation(0.0F, -0.432F, 0.0F, 0.2269F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r468", CubeListBuilder.create()
            .texOffs(123, 15).addBox(-0.578F, -3.588F, -0.324F, 1.156F, 3.3288F, 0.648F, NSWE), PartPose.offsetAndRotation(0.0F, -0.432F, 0.0F, -0.2269F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r469", CubeListBuilder.create()
            .texOffs(123, 15).addBox(-0.578F, -3.588F, -0.324F, 1.156F, 3.3288F, 0.648F, NSWE), PartPose.offsetAndRotation(0.0F, -0.1335F, 0.4109F, -1.0297F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r470", CubeListBuilder.create()
            .texOffs(123, 15).addBox(-0.578F, -3.588F, -0.324F, 1.156F, 3.3288F, 0.648F, NSWE), PartPose.offsetAndRotation(0.0F, -0.1335F, 0.4109F, -1.4835F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r471", CubeListBuilder.create()
            .texOffs(123, 15).addBox(-0.578F, -3.588F, -0.324F, 1.156F, 3.3288F, 0.648F, NSWE), PartPose.offsetAndRotation(0.0F, 0.3495F, 0.2539F, -2.2864F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r472", CubeListBuilder.create()
            .texOffs(123, 15).addBox(-0.578F, -3.588F, -0.324F, 1.156F, 3.3288F, 0.648F, NSWEU), PartPose.offsetAndRotation(0.0F, 0.3495F, 0.2539F, -2.7402F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r473", CubeListBuilder.create()
            .texOffs(123, 15).addBox(-0.578F, -3.588F, -0.324F, 1.156F, 3.3288F, 0.648F, NSWEU), PartPose.offsetAndRotation(0.0F, 0.3495F, -0.2539F, 2.7402F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r474", CubeListBuilder.create()
            .texOffs(123, 15).addBox(-0.578F, -3.588F, -0.324F, 1.156F, 3.3288F, 0.648F, NSWE), PartPose.offsetAndRotation(0.0F, 0.3495F, -0.2539F, 2.2864F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r475", CubeListBuilder.create()
            .texOffs(123, 15).addBox(-0.578F, -3.588F, -0.324F, 1.156F, 3.3288F, 0.648F, NSWE), PartPose.offsetAndRotation(0.0F, -0.1335F, -0.4109F, 1.4835F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r476", CubeListBuilder.create()
            .texOffs(123, 15).addBox(-0.578F, -3.588F, -0.324F, 1.156F, 3.3288F, 0.648F, NSWEU), PartPose.offsetAndRotation(0.0F, -0.1335F, -0.4109F, 1.0297F, 0.0F, 0.0F));
        wheel_rl.addOrReplaceChild("r477", CubeListBuilder.create()
            .texOffs(51, 0).addBox(-5.75F, -5.75F, 0.0F, 11.5F, 11.5F, 0.0F, N), PartPose.offsetAndRotation(1.72F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r478", CubeListBuilder.create()
            .texOffs(46, 17).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, N), PartPose.offsetAndRotation(1.462F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r479", CubeListBuilder.create()
            .texOffs(122, 60).addBox(-1.25F, -1.25F, 0.0F, 2.5F, 2.5F, 0.0F, N), PartPose.offsetAndRotation(1.402F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));
        wheel_rl.addOrReplaceChild("r480", CubeListBuilder.create()
            .texOffs(51, 0).addBox(-5.75F, -5.75F, 0.0F, 11.5F, 11.5F, 0.0F, N), PartPose.offsetAndRotation(-1.72F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
    }
}
